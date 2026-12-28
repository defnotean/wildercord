package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.*;
import static dev.wildercord.world.sites.oathhold.GlassCourts.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** A light at the last atlas visited, not a free coordinate. Save
 * the day's fare on arrival. The journey does not survive logout. */
public final class GlassHome {
    private GlassHome(){}
    private record Light(BlockPos home,Vec3 from,long until,boolean smith){}
    private static final class Data {
        private static final AttachmentType<Long> DAY=AttachmentRegistry.create(Wildercord.id("lamp_home"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        private static final AttachmentType<Light> TRIP=AttachmentRegistry.create(Wildercord.id("glass_thread"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var route=p.getAttached(Data.TRIP);
                if(route!=null)step(p,route);
            }
        });
    }
    public static boolean used(ServerPlayer p){return p.getAttachedOrElse(Data.DAY,Long.MIN_VALUE)==TournamentPrizes.day(p);}
    public static boolean travelling(ServerPlayer p){return p.getAttached(Data.TRIP)!=null;}
    static int delay(int bits){return (bits&TRAVELLER)==0?80:40;}
    private static boolean rested(ServerPlayer p){
        int strike=max(p.getLastHurtMobTimestamp(),p.getLastHurtByMobTimestamp());
        return (strike<=0 || p.tickCount-strike>=180) && p.hurtTime<=0;
    }
    private static boolean ready(ServerPlayer p){
        return !ReedPassage.sailing(p) && valid(p) && rested(p) && !p.isPassenger() && !p.isVehicle() && !p.isSleeping()
            && p.onGround() && !p.isInWater() && !p.isOnFire() && !p.isFallFlying() && !LetterRun.flying(p);
    }
    static int call(ServerPlayer p){
        int bits=ink(p);
        var home=town(p);
        if(count(bits)<6 || home==null || !visited(p))say(p,"Take six roads to the owl in Oathhold first.");
        else if(used(p))say(p,"Your return light will kindle at dawn.");
        else if(travelling(p))say(p,"Your lamp is already lit. Move to put it out.");
        else if(!ready(p))say(p,"Rest on dry ground in the Overworld, clear of combat and the watch.");
        else{
            int wait=delay(bits);
            p.setAttached(Data.TRIP,new Light(home,p.position(),p.level().getGameTime()+wait,(bits&HEARTH)!=0));
            say(p,"Stand still for "+wait/20+" seconds. Move to cancel.");
            return 1;
        }
        return 0;
    }
    private static void cancel(ServerPlayer p){
        p.removeAttached(Data.TRIP);
        if(p.isAlive())say(p,"The light went out. Your return is still yours.");
    }
    private static void step(ServerPlayer p,Light trip){
        var l=p.level();
        long left=trip.until-l.getGameTime();
        if(left<0 || left>80 || !ready(p) || !trip.home.equals(town(p)) || count(ink(p))<6 ||
            used(p) || trip.from.distanceToSqr(p.position())>.33){
            cancel(p);return;
        }
        if(left>0){
            if(left%10==0)p.sendOverlayMessage(Component.literal("Home in "+((left+19)/20)+"   ·   Move to cancel"));
            for(int s=-1;s<=1;s+=2){
                double a=left*.233,r=.42+.81*left/80.;
                l.sendParticles(ParticleTypes.END_ROD,p.getX()+s*cos(a)*r,p.getY()+.445+left%23*.077,
                    p.getZ()+s*sin(a)*r,1,.05,.08,.05,.011);
            }
            return;
        }
        var h=trip.home;
        var goal=arrival(h,trip.smith);
        var spot=Vec3.atBottomCenterOf(goal);
        if(!l.getWorldBorder().isWithinBounds(goal)){cancel(p);return;}
        l.getChunkAt(goal);
        l.getChunkAt(trip.smith?h.offset(KILN_X+3,CHIMNEY,KILN_Z+2):h.offset(ATLAS_X,DOME,ATLAS_Z));
        l.getChunkAt(trip.smith?hammer(h,1):table(h));
        var pad=l.getBlockState(goal.below());
        var bounds=p.getBoundingBox().move(spot.subtract(p.position()));
        var stamp=OathholdLaw.chart(l,goal).orElse(null);
        if(stamp==null || stamp.originX()!=h.getX() || stamp.originZ()!=h.getZ() || stamp.baseY()!=h.getY() ||
            !intact(l,h,trip.smith) || !pad.isFaceSturdy(l,goal.below(),Direction.UP) ||
            pad.is(MAGMA_BLOCK) || pad.is(CAMPFIRE) || pad.is(SOUL_CAMPFIRE) || !pad.getFluidState().isEmpty()
            || !l.getBlockState(goal).isAir() || !l.getBlockState(goal.above()).isAir() || !l.noCollision(p,bounds)){
            cancel(p);return;
        }
        if(!p.teleportTo(l,spot.x,spot.y,spot.z,Set.of(),trip.smith?0:-90,0,false)){cancel(p);return;}
        p.removeAttached(Data.TRIP);
        p.setAttached(Data.DAY,TournamentPrizes.day(p));
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        l.playSound(null,goal,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,1.0F,.948F);
        l.sendParticles(ParticleTypes.END_ROD,spot.x,spot.y+.99,spot.z,38,.572,.874,.572,.056);
        say(p,trip.smith?"Nell has left the little door open.":"Home under the owl's wings.");
    }
}
