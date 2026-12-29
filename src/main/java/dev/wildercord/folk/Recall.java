package dev.wildercord.folk;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.HoldGround.Response.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static java.lang.Math.*;

/** Read only experiences with this particular visitor. Neither last
 * night's injury nor a familiar face invents a target, owner or order. */
final class Recall {
    private Recall(){}
    enum Hello {
        PLAIN("recognition"), TURN("looked_back_for_you"), SHELF("the_tip_again"),
        HALT("remembered_your_step"), GATE("back_at_the_gate"), SLOW("the_quiet_hand");
        final String memory;
        Hello(String key){memory=key;}
    }
    private static boolean recent(LifeHistory.Memory m,long now,int age){
        return m!=null && m.when()<=now && now-m.when()<=age;
    }
    static Hello hello(Kindred family,LifeHistory book,UUID who,long now){
        if(!family.companion())return Hello.PLAIN;
        var hit=book.last(who,HARM);
        var room=book.last(who,APOLOGY);
        if(recent(hit,now,24000) && recent(room,now,24000)
                && room.when()>hit.when() && room.subject().equals("gave_space"))return Hello.SLOW;
        var learned=book.last(who,TRAINED);
        if(learned!=null && learned.when()<=now && (hit==null || learned.when()>hit.when())){
            if(family==Kindred.HOUND && learned.subject().equals("waited_at_the_turn"))return Hello.TURN;
            if(family==Kindred.CAT && learned.subject().equals("stalked_the_feather"))return Hello.SHELF;
            if(family==Kindred.MOUNT && learned.subject().equals("steps_in_hand"))return Hello.HALT;
        }
        if(family==Kindred.MOUNT && recent(book.last(who,TRIP),now,72000))return Hello.GATE;
        return Hello.PLAIN;
    }
    static boolean lesson(Hello hello){return hello==Hello.TURN || hello==Hello.HALT || hello==Hello.SHELF;}

    /** Responses to a current injury are brief. In a later encounter
     * only two blows, a serious wound or witnessing a death are salient.
     * The same memory cannot trigger a fresh response after every reload. */
    record Danger(boolean immediate,boolean sawLoss,boolean arrow,int strikes,int cost,
                  boolean learned){
        static final Danger NONE=new Danger(false,false,false,0,0,false);
        HoldGround.Response returnTo(Kindred kind,int courage,int loyalty,int wit,int caution,int fear,
                                     double health,boolean ally){
            if(!learned || !kind.hunts())return STAND;
            if(sawLoss && ally && loyalty>max(46,caution) && health>.4)return GUARD;
            if(health<.36 || courage+wit/5<min(98,caution+fear/2+cost)){
                return ally && (kind==Kindred.PACK || loyalty>57)?REGROUP:BACK_AWAY;
            }
            if(arrow && wit>=38 || wit+courage/2>=73 && (kind==Kindred.PACK || kind==Kindred.HUNTER))
                return CUT_ACROSS;
            return STAND;
        }
    }
    static Danger danger(LifeHistory book,UUID foe,long now,boolean returning){
        var wound=book.last(foe,HARM);
        var shock=book.last(foe,FRIGHT);
        boolean loss=recent(shock,now,48000) && shock.subject().equals("saw_it");
        boolean fresh=recent(wound,now,99) || loss && recent(shock,now,131);
        if(!fresh && (!returning || !loss && !recent(wound,now,48000)))return Danger.NONE;
        int strikes=0,cost=0;
        boolean arrow=false;
        for(var m:book.memories()){
            if(!m.other().equals(foe) || m.what()!=HARM || !recent(m,now,48000))continue;
            strikes++;
            cost=max(cost,min(12,m.cost()));
            if(m.subject().equals("shot"))arrow=true;
        }
        long last=max(loss?shock.when():-1,recent(wound,now,48000)?wound.when():-1);
        var met=book.last(foe,MET);
        boolean used=met!=null && met.when()>=last && met.subject().equals("recognized_threat");
        boolean learned=returning && !fresh && !used && (loss || strikes>=2 || cost>=4);
        return new Danger(fresh,fresh?loss && recent(shock,now,131):loss,arrow,strikes,cost,learned);
    }

    /** A flinch can be answered by backing away and putting the
     * feather down. A little room eases one part of the fear. Real
     * care and time are still needed before a wary animal trusts us. */
    static final class Room {
        final UUID visitor;
        final Vec3 initial;
        final double gap;
        final long began;
        private Vec3 last;
        private int quiet;
        private Room(Mob pet,ServerPlayer p){
            visitor=p.getUUID();initial=last=p.position();gap=pet.distanceTo(p);
            began=pet.level().getGameTime();
        }
        static Room offer(Mob pet,ServerPlayer p){
            if(AnimalDay.busy(pet) || !Everyday.owner(pet).equals(p.getUUID())
                    || !Everyday.close(p,pet) || !YardCompany.feather(p.getMainHandItem())
                    || !pet.hasLineOfSight(p) || p.isPassenger() || p.isSleeping())return null;
            long now=pet.level().getGameTime();
            var book=Life.history(pet);
            var harm=book.last(p.getUUID(),HARM);
            if(!recent(harm,now,48000) || recent(harm,now,130)
                    || recent(book.last(p.getUUID(),APOLOGY),now,2400))return null;
            return new Room(pet,p);
        }
        boolean active(Mob pet,ServerPlayer p,long now){
            return now>=began && now-began<155 && !p.isPassenger() && !p.isSleeping()
                && p.isAlive() && !p.isSpectator() && !p.isRemoved() && !p.isInvisible()
                && pet.level()==p.level() && visitor.equals(p.getUUID()) && visitor.equals(Everyday.owner(pet))
                && p.distanceToSqr(pet)<=100 && pet.hasLineOfSight(p) && p.hasLineOfSight(pet)
                && p.hurtTime==0 && !FolkTalk.inConversation(p);
        }
        static boolean enough(double first,double now,double distance,boolean empty){
            return empty && now>=4 && now>=first+1.55 && distance>=1.8;
        }
        boolean step(Mob pet,ServerPlayer p,long now){
            if(!active(pet,p,now) || p.distanceToSqr(last)>2.2)return true;
            pet.getNavigation().stop();
            pet.getLookControl().setLookAt(p,16,19);
            if(enough(gap,pet.distanceTo(p),p.position().subtract(initial).horizontalDistance(),
                    p.getMainHandItem().isEmpty() && p.getOffhandItem().isEmpty()) && p.distanceToSqr(last)<.01)quiet++;
            else quiet=0;
            last=p.position();
            if(quiet<29)return false;
            if(Life.remember(pet,p,APOLOGY,"gave_space")){
                pet.playAmbientSound();
                Aside.to(p,pet,pet.getName().getString(),"A long breath. The flinching stops. Leave the distance for now.",true);
            }
            return true;
        }
    }
}
