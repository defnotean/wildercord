package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FiresideLine;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.mixin.FishingHookAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.FlyBook.*;
import static dev.wildercord.world.sites.oathhold.FlyPass.*;

/** Real observation from the low outer parapet. No timers, probabilities,
 * loot, rods or input are modified. A changing hook or a different angler
 * can never supply a catch for the guest who was introduced. */
final class FlyWatch {
    private final OathholdCitizen host;
    private final ServerPlayer guest;
    private final FlyPass pass;
    private final FlyBend route;
    private final ServerLevel level;
    private final FlyVoice voice=new FlyVoice();
    private final long began;
    private long arrived,bite=-1,until;
    private int before,result;
    private @Nullable FishingHook observed;
    private boolean noticed,spoken;
    private FlyWatch(OathholdCitizen a,ServerPlayer p,FlyPass ticket){
        host=a;guest=p;pass=ticket;
        level=p.level();began=level.getGameTime();route=ticket.address();
    }
    static boolean start(OathholdCitizen a,ServerPlayer p,FlyPass pass){
        if(watching(a)!=null || Utterance.speaking(a) || p.fishing!=null || !pass.at(a)
            || !pass.equals(of(p,pass.bend())) || !pass.open(NavePath.day(p.level().getOverworldClockTime()))
            || !FlyInvite.close(a,p) || !a.willing(p))return false;
        a.listenAtWindow(p,false,true);
        watch(a,new FlyWatch(a,p,pass));
        return true;
    }
    static void stop(OathholdCitizen a){
        var current=watching(a);
        if(current!=null)current.end();
    }
    private boolean end(){
        if(watching(host)==this){
            watch(host,null);
            voice.stop();host.verse(-1);
        }
        return false;
    }
    boolean owner(ServerPlayer p){return guest==p;}
    boolean inWater(){return observed!=null;}
    int result(){return result;}

    private int fish(){return guest.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));}
    static int decide(boolean changed,boolean same,boolean gone,boolean wet,boolean touched,
                      long sinceBite,int before,int after){
        if(changed || sinceBite<0)return -1;
        if(!same || gone){
            if(!gone || same)return -1;
            return sinceBite<=3 && after>before?CAUGHT:sinceBite<=3?MISSED:EMPTY;
        }
        if(!wet)return -1;
        return !touched && sinceBite==1?MISSED:PENDING;
    }
    private boolean see(FishingHook hook){
        if(!FiresideLine.wet(level,guest,hook))return false;
        if(route.testing(hook.position()) && host.hasLineOfSight(hook))return true;
        // During the bite the float can plunge below the sightline over
        // the coping. Someone already watching can still see the surface
        // break, but only at the same wet, exposed column of the canal.
        if(hook!=observed)return false;
        var pos=hook.blockPosition();
        if(!level.getFluidState(pos).is(FluidTags.WATER))return false;
        if(level.getFluidState(pos.above()).is(FluidTags.WATER))pos=pos.above();
        if(!level.isEmptyBlock(pos.above()))return false;
        var surface=new Vec3(hook.getX(),pos.getY()+level.getFluidState(pos).getHeight(level,pos),hook.getZ());
        return visibleDip(route,surface,hook.position()) &&
            level.clip(new ClipContext(host.getEyePosition(),surface,ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,host)).getType()==HitResult.Type.MISS;
    }
    static boolean visibleDip(FlyBend route,Vec3 surface,Vec3 hook){
        return route.testing(surface) && surface.x==hook.x && surface.z==hook.z
            && surface.y>hook.y && surface.y-hook.y<=1.5;
    }
    private boolean witness(long now){
        var hook=guest.fishing;
        if(observed==null){
            if(hook==null || !see(hook))return true;
            observed=hook;before=fish();
        }
        var current=observed;
        boolean same=current==hook;
        boolean wet=same && see(current);
        boolean tug=wet && ((FishingHookAccessor)(Object)current).wildercord$nibble()>0;
        if(tug)bite=now;
        var trial=decide(!same && hook!=null,same,current.isRemoved(),wet,tug,
            bite<0?Long.MAX_VALUE:now-bite,before,same?before:fish());
        if(trial<0)return false;
        if(trial==PENDING){
            if(!noticed && !voice.busy()){
                voice.bank(host,guest,FlyBank.Line.LOOK,pass.pattern());
                noticed=true;
            }
            return true;
        }
        var signed=pass.signed(host.getUUID(),trial);
        if(signed==pass || !pass.equals(of(guest,pass.bend())))return false;
        put(guest,pass.bend(),signed);
        result=trial;
        String subject="bank/"+pass.bend()+"/"+pass.pattern();
        Life.remember(host,guest,result==CAUGHT?CATCH:result==MISSED?LOST_FISH:SHARED,subject);
        Life.remember(guest,host,result==CAUGHT?CATCH:SHARED,subject);
        return true;
    }
    boolean tick(){
        long now=level.getGameTime();
        if(!host.freeForWork() || !Knock.peaceful(host) || !Knock.peaceful(guest) ||
            !pass.at(host) || guest.level()!=level || guest.isRemoved() || guest.isInvisible() ||
            guest.isInWater() || guest.distanceToSqr(host)>121 || now-began>=1360)return end();
        voice.tick(level,now);
        if(arrived==0){
            if(now-began>221)return end();
            if(host.distanceToSqr(route.observer())>.00008){
                route.walk(host,route.observer(),false);
                return true;
            }
            arrived=now;
            voice.bank(host,guest,FlyBank.Line.CALL,pass.pattern());
        }
        if(!host.hasLineOfSight(guest) || host.distanceToSqr(route.observer())>.022)return end();
        if(result==0){
            if(!pass.equals(of(guest,pass.bend())) || !pass.open(NavePath.day(level.getOverworldClockTime()))
                || now-arrived>=1110)return end();
            if(route.onBank(guest.position()) && guest.onGround()){
                if(!witness(now))return end();
            }else if(observed!=null || now-arrived>161)return end();
        }
        Vec3 goal=observed!=null && !observed.isRemoved() && result==PENDING?
            observed.position():guest.getEyePosition();
        NavePath.hold(host);host.atLamp(true);NavePath.look(host,goal);
        host.getLookControl().setLookAt(goal.x,goal.y,goal.z,23,17);
        if(result>0 && !voice.busy()){
            if(!spoken){
                spoken=true;
                var line=result==CAUGHT?FlyBank.Line.FISH:result==MISSED?FlyBank.Line.MISSED:FlyBank.Line.EMPTY;
                until=voice.bank(host,guest,line,pass.pattern());
            }else if(now>=until)return end();
        }else if(!voice.busy()){
            long old=host.chorusTime();
            int state=FlyTurn.pose(old,now,0);
            if(FlyTurn.motion(state)!=FlyTurn.OBSERVE)
                host.verse(FlyTurn.cue(now,FlyTurn.OBSERVE,1120,pass.pattern()));
        }
        return true;
    }
}
