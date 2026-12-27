package dev.wildercord.world.sites.oathhold;

import java.util.Set;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.Techniques;
import dev.wildercord.aura.world.DuelistDuels;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cast.Mastery;
import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.TwinBook.Friend;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.WingYard.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** No coordinates come from the traveller. The two ends are a city
 * they worked in and a school where a named resident kept their bird.
 * There is no chunk request until the moment of arrival. */
public final class LetterFlight {
    private LetterFlight(){}
    private enum From {SCHOOL, STAND, PRESS, OPEN}
    private record Course(TwinBook book,Friend end,Vec3 from,From route,long began,long day){}
    public static final int DELAY=80;
    private static final class Data {
        static final AttachmentType<Course> TRIP=AttachmentRegistry.create(Wildercord.id("brass_journey"),b->{});
        static final AttachmentType<Long> LIFT=AttachmentRegistry.create(Wildercord.id("wings_out"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var c=p.getAttached(Data.TRIP);
                if(c!=null)step(p,c);
            }
        });
    }
    public static long lift(Player p){return p.getAttachedOrElse(Data.LIFT,0L);}
    public static boolean flying(ServerPlayer p){return p.getAttached(Data.TRIP)!=null;}
    private static boolean quiet(ServerPlayer p){
        int last=max(p.getLastHurtMobTimestamp(),p.getLastHurtByMobTimestamp());
        return p.hurtTime<=0 && (last<=0 || p.tickCount-last>=180) && !Techniques.fighting(p)
            && !Duels.inDuel(p) && !DuelistDuels.inDuel(p);
    }
    private static boolean ready(ServerPlayer p){
        return SeventhPane.valid(p) && !p.isSleeping() && !p.isPassenger() && !p.isVehicle()
            && !p.isFallFlying() && !p.isOnFire() && p.onGround() && !p.isInWater() && !p.isInLava()
            && quiet(p) && !GlassHome.travelling(p) && !LetterRun.flying(p);
    }
    static boolean atStand(ServerPlayer p,BlockPos h,int which){
        var q=plinth(which).offset(h);
        return q.closerToCenterThan(p.position(),5.5) && h.equals(WingForge.city(p))
            && p.level().hasChunkAt(q) && p.level().getBlockState(q).is(LODESTONE)
            && p.level().getBlockState(q.below()).is(RoyalMasonry.COPPER);
    }
    private static boolean nearOffice(ServerPlayer p,BlockPos h){
        if(CourierVoice.count(CourierVoice.ink(p))!=8 || !h.equals(WingForge.city(p)))return false;
        for(var r:PostRoad.ALL){
            var q=h.offset(r.x0(),1,r.z0());
            if(!q.closerToCenterThan(p.position(),5.67))continue;
            var mark=h.offset(r.local(2,0,0));
            if(p.level().hasChunkAt(mark) && p.level().getBlockState(mark).is(GOLD_BLOCK))return true;
        }
        return false;
    }
    private static boolean overland(ServerPlayer p,int k,TwinBook b){
        return gift(k).earned(Postbag.record(p)) && b.flightDay()<TournamentPrizes.day(p)
            && p.level().canSeeSky(p.blockPosition());
    }
    static int visit(ServerPlayer p,int school){
        var book=TwinBook.read(p);
        var friend=book.friend(school);
        if(!book.made()){WingForge.guide(p);return 0;}
        if(friend==null){
            say(p,"The "+WingForge.title(school)+" stand is empty. Find a friend there and let them keep a swallow.");
            return 0;
        }
        if(atStand(p,book.town(),school))return begin(p,friend,From.STAND);
        if(nearOffice(p,book.town()))return begin(p,friend,From.PRESS);
        if(overland(p,school,book))return begin(p,friend,From.OPEN);
        say(p,"Take the bird to its stand at "+plinth(school).offset(book.town()).toShortString()+
            (gift(school).earned(Postbag.record(p))?". Your master's flight needs open sky and renews at dawn.":
            ". A keepsake from this master lets you fly once a day from open ground."));
        return 0;
    }
    static boolean home(ServerPlayer p,SectMember m){
        var friend=TwinBook.read(p).friend(m.school());
        return friend!=null && friend.livesHere(m) && p.distanceToSqr(m)<=36 && begin(p,friend,From.SCHOOL)>0;
    }
    private static int begin(ServerPlayer p,Friend friend,From from){
        if(flying(p))return 0;
        if(!ready(p) || Mastery.inDungeon(p.level(),p.blockPosition())){
            say(p,"Rest on dry ground in the Overworld, clear of combat, dungeons and the watch.");
            return 0;
        }
        long now=p.level().getGameTime();
        p.setAttached(Data.TRIP,new Course(TwinBook.read(p),friend,p.position(),from,now,TournamentPrizes.day(p)));
        p.setAttached(Data.LIFT,((now+1)<<5)|(from==From.SCHOOL?16:0)|friend.school());
        say(p,"Stand still for four seconds. Move to cancel.");
        p.level().playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.PLAYERS,.7F,1.546F);
        return 1;
    }
    private static void clear(ServerPlayer p){
        p.removeAttached(Data.TRIP);
        p.removeAttached(Data.LIFT);
    }
    static int stop(ServerPlayer p){
        if(!flying(p))return 0;
        clear(p);
        if(p.isAlive())say(p,"The birds settle. Your flight is still yours.");
        return 1;
    }
    private static boolean source(ServerPlayer p,Course c){
        return switch(c.route){
            case OPEN -> overland(p,c.end.school(),c.book);
            case STAND -> atStand(p,c.book.town(),c.end.school());
            case PRESS -> nearOffice(p,c.book.town());
            case SCHOOL -> p.level().getEntity(c.end.actor()) instanceof SectMember m && m.isAlive()
                && c.end.livesHere(m) && p.distanceToSqr(m)<12*12;
        };
    }
    static boolean safe(ServerPlayer p,BlockPos goal,BlockPos town,Friend landing){
        var l=p.level();
        var q=goal.below();
        if(!l.getWorldBorder().isWithinBounds(goal) || l.isOutsideBuildHeight(q)
            || l.isOutsideBuildHeight(goal.above(2)))return false;
        l.getChunkAt(goal);
        if(landing!=null){
            var rim=goal.relative(landing.forward(),-2);
            if(!l.getWorldBorder().isWithinBounds(rim))return false;
            l.getChunkAt(rim);
            if(!landing.crest(l))return false;
        }else{
            var city=OathholdLaw.chart(l,goal).orElse(null);
            if(city==null || city.originX()!=town.getX() || city.originZ()!=town.getZ() || city.baseY()!=town.getY()
                || !l.getBlockState(q).is(CHISELED_TUFF_BRICKS))return false;
            var stone=Bench.HAMMER.at.offset(town);
            l.getChunkAt(stone);
            if(!l.getBlockState(stone).is(IRON_BLOCK) || !l.getBlockState(stone.below()).is(GOLD_BLOCK))return false;
        }
        var box=p.getBoundingBox().move(Vec3.atBottomCenterOf(goal).subtract(p.position()));
        if(!l.getBlockState(q).isFaceSturdy(l,q,Direction.UP) || !l.getBlockState(goal).isAir() ||
           !l.getBlockState(goal.above()).isAir() || !l.noCollision(p,box) || l.containsAnyLiquid(box))return false;
        return !Mastery.inDungeon(l,goal);
    }
    private static void step(ServerPlayer p,Course c){
        var l=p.level();
        int school=c.end.school();
        long left=DELAY-(l.getGameTime()-c.began);
        if(left>DELAY || left<0 || !ready(p) || !c.book.equals(TwinBook.read(p))
                || c.from.distanceToSqr(p.position())>.24){
            stop(p);return;
        }
        boolean back=c.route==From.SCHOOL;
        if(left>0){
            if(left%10==0)p.sendOverlayMessage(Component.literal((back?"The Great Forge":c.end.name())+
                "   ·   "+((left+19)/20)+"   ·   Move to cancel"));
            if(left%3==0)for(int s:new int[]{-1,1}){
                double f=left/(double)DELAY,a=left*.144;
                l.sendParticles(ParticleTypes.WAX_OFF,p.getX()+s*(.46+f)*cos(a),p.getY()+2.48-2.06*f,
                    p.getZ()+s*(.46+f)*sin(a),1,.028,.088,.028,.014);
            }
            return;
        }
        var goal=back?arrival().offset(c.book.town()):c.end.landing();
        if(!source(p,c) || Mastery.inDungeon(l,p.blockPosition()) || !safe(p,goal,c.book.town(),back?null:c.end)){
            say(p,"The path is blocked. Check both ends of the flight.");
            stop(p);return;
        }
        var v=Vec3.atBottomCenterOf(goal);
        float yaw=back?180:(float)toDegrees(atan2(-c.end.forward().getStepX(),c.end.forward().getStepZ()));
        if(!p.teleportTo(l,v.x,v.y,v.z,Set.of(),yaw,0,false)){stop(p);return;}
        clear(p);
        if(c.route==From.OPEN)c.book.away(max(c.day,TournamentPrizes.day(p))).write(p);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        l.sendParticles(ParticleTypes.END_ROD,v.x,v.y+1.4,v.z,37,.815,.424,.815,.072);
        l.playSound(null,goal,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.93F,1.219F);
        say(p,back?"The bird knows the sound of the forge.":c.end.name()+" left the gate open at "+WingForge.title(school)+".");
    }
}
