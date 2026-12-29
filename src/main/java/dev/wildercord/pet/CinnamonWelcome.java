package dev.wildercord.pet;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** What Cinnamon asks for depends on what the same owner last did
 * with her. Ordinary sitting, petting and toy use retain their own
 * controls. No movement order, gear, growth, whistle or spell changes. */
final class CinnamonWelcome {
    enum Want { NONE, TOY, QUIET, BLANKET }
    private UUID keeper;
    private long away=-1,opened=-1,close=-1;
    private Vec3 corner,settled;
    private Want wish=Want.NONE;
    static Want remembers(LifeHistory story,UUID who){
        for(int i=story.memories().size()-1;i>=0;i--){
            var m=story.memories().get(i);
            if(!m.other().equals(who))continue;
            if(m.what()==TRAINED && m.subject().equals("cinnamon.toy"))return Want.TOY;
            if(m.what()==SHARED && m.subject().equals("moss.blanket"))return Want.BLANKET;
            if(m.what()==SHARED && m.subject().equals("cinnamon.pet"))return Want.QUIET;
        }
        return Want.NONE;
    }
    static String invitation(Want what){
        return switch(what){
            case TOY->"Cinnamon lifts a paw and watches your hand. She remembers her toy.";
            case BLANKET->"Cinnamon noses a space beside her, like the corner of your camp blanket. Crouch there a moment.";
            case QUIET->"Cinnamon leans towards you. Crouch close and stay a moment.";
            default->"";
        };
    }
    void forget(){
        keeper=null;corner=null;settled=null;away=opened=close=-1;wish=Want.NONE;
    }
    boolean near(UUID owner,Vec3 spot,long now,double range,boolean asleep,boolean visible){
        if(keeper!=null && (!owner.equals(keeper) || corner.distanceToSqr(spot)>1.44 ||
            now<away || opened>=0 && (now-opened>200 || now<opened || range>36)))forget();
        if(range>121){
            if(away<0){away=now;keeper=owner;corner=spot;}
            return false;
        }
        if(away<0 || opened>=0 || range>16)return false;
        if(now-away<180 || !asleep){forget();return false;}
        if(!visible)return false;
        opened=now;
        return true;
    }
    boolean settle(long now,Vec3 at,boolean quiet){
        if(!quiet || close<0 || settled.distanceToSqr(at)>.1){
            close=quiet?now:-1;settled=at;
        }
        return close>=0 && now-close>=40;
    }
    static boolean safe(CinnamonDog dog,ServerPlayer p){
        return dog.isOwnedBy(p) && !dog.isVehicle() && !dog.isPassenger() && !dog.isLeashed() &&
            dog.isAlive() && !dog.isRemoved() && !dog.isExhausted() && !dog.isHitPaused() &&
            !dog.isFlying() && dog.getTarget()==null && dog.hurtTime==0 && !dog.isOnFire() &&
            p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.isSleeping() && !p.isInvisible() &&
            p.level()==dog.level() && p.hurtTime==0 && !p.isOnFire();
    }
    private static void remember(CinnamonDog dog,ServerPlayer p,LifeHistory.Event event,String what){
        Life.remember(dog,p,event,what);
        Life.remember(p,dog,event,what);
    }
    void play(CinnamonDog dog,Player player,boolean toy){
        if(!(player instanceof ServerPlayer p) || !safe(dog,p) || !CinnamonCompanion.active(dog) ||
            p.distanceToSqr(dog)>25 || !p.hasLineOfSight(dog))return;
        long now=p.level().getGameTime();
        boolean answer=toy && wish==Want.TOY && p.getUUID().equals(keeper) && dog.isOrderedToSit() &&
            dog.isInSittingPose() && now>=opened && now-opened<=200 && corner.distanceToSqr(dog.position())<=1.44;
        forget();
        remember(dog,p,toy?TRAINED:SHARED,toy?"cinnamon.toy":"cinnamon.pet");
        if(answer)remember(dog,p,RETURN,"cinnamon.again");
    }
    // The dog's existing canonical-owner tick is the only caller.
    // Return a request bit while awake or GREETING on quiet acceptance.
    int tick(CinnamonDog dog,boolean asleep){
        if(!dog.isOrderedToSit() || !dog.isInSittingPose() || !dog.onGround()){
            if(keeper!=null)forget();
            return 0;
        }
        if((dog.tickCount&3)!=0)return flag();
        var p=CinnamonCompanion.ownerOf(dog);
        if(p==null || !safe(dog,p)){forget();return 0;}
        long now=dog.level().getGameTime();
        double range=dog.distanceToSqr(p);
        boolean visible=range<=16 && p.hasLineOfSight(dog) && dog.hasLineOfSight(p) && !FolkTalk.inConversation(p);
        if(near(p.getUUID(),dog.position(),now,range,asleep,visible)){
            var story=Life.history(dog);
            var last=story.last(p.getUUID(),RETURN);
            wish=remembers(story,p.getUUID());
            if(wish==Want.NONE || last!=null && now-last.when()<1200 || Life.toward(dog,p.getUUID()).fear()>11){
                forget();return 0;
            }
            p.sendOverlayMessage(Component.literal(invitation(wish)));
        }
        if(wish==Want.NONE)return 0;
        if(!visible){forget();return 0;}
        dog.getLookControl().setLookAt(p,26,23);
        if(wish!=Want.TOY && settle(now,p.position(),visible && range<=7 && p.isShiftKeyDown()
                && p.onGround() && !p.isUsingItem())){
            boolean blanket=wish==Want.BLANKET;
            remember(dog,p,RETURN,blanket?"cinnamon.corner":"cinnamon.quiet");
            p.sendOverlayMessage(Component.literal(blanket?
                "No fire today. Cinnamon still leaves you the warm side.":"Cinnamon rests her chin near your knee. The tail goes still."));
            forget();
            return CinnamonDog.GREETING;
        }
        return flag();
    }
    private int flag(){return wish==Want.NONE?0:wish==Want.TOY?CinnamonDog.TOY_WAIT:CinnamonDog.QUIET_WAIT;}
}
