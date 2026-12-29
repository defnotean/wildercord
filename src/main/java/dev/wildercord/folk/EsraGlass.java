package dev.wildercord.folk;

import dev.wildercord.aura.arts.ArtKit;
import dev.wildercord.cast.Fx;
import dev.wildercord.party.Parties;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.EsraSignal.*;

/** The ordinary spyglass still zooms. Breathing additionally requires
 * the satchel, low air, a released crouch and a deliberate held press.
 * No automatic catch, lift, displacement, status effect or block edit. */
final class EsraGlass {
    private EsraGlass(){}
    private static boolean room(ServerLevel l,BlockPos at){
        return EsraTower.water(l,at) && EsraTower.water(l,at.below());
    }
    private static @Nullable BlockPos column(ServerLevel l,BlockPos at){
        for(int y=1;y<=22;y++){
            var up=at.above(y);
            if(!l.isLoaded(up))return null;
            if(l.getBlockState(up).isAir() && l.getBlockState(up.above()).isAir())return up;
            if(!EsraTower.water(l,up))return null;
        }
        return null;
    }
    /** Look up or along a straight clear channel to an open column.
     * No unseen tunnel around a corner and no air behind solid glass. */
    static @Nullable BlockPos opening(ServerLevel l,BlockPos eye){
        if(!EsraTower.water(l,eye))return null;
        var top=column(l,eye);
        if(top!=null)return top;
        BlockPos best=null;
        int distance=Integer.MAX_VALUE;
        for(var way:Direction.Plane.HORIZONTAL){
            for(int i=1;i<=6;i++){
                var tile=eye.relative(way,i);
                if(!room(l,tile))break;
                var end=column(l,tile);
                if(end==null)continue;
                int steps=i+end.getY()-eye.getY();
                if(steps<distance){best=end;distance=steps;}
                break;
            }
        }
        return best;
    }

    private static void guide(ServerPlayer p){
        var from=BlockPos.containing(p.getEyePosition());
        var surface=opening(p.level(),from);
        if(surface==null){p.sendOverlayMessage(words("ceiling"));return;}
        boolean straight=from.getX()==surface.getX() && from.getZ()==surface.getZ();
        p.sendOverlayMessage(straight?words("up",surface.getY()-from.getY()):
            words("along",surface.getX(),surface.getZ(),surface.getY()));
        Vec3 path=Vec3.atCenterOf(straight?surface:new BlockPos(surface.getX(),from.getY(),surface.getZ()));
        Vec3 d=path.subtract(p.getEyePosition()).normalize();
        for(int i=1;i<=3;i++){
            Vec3 q=p.getEyePosition().add(d.scale(i*.22));
            Fx.sendParticles(p.level(),p,ParticleTypes.BUBBLE,false,false,q.x,q.y,q.z,2,.033,.033,.033,.012);
        }
    }

    private static void spend(ServerPlayer p,EsraLog entry){
        int air=p.getAirSupply(),after=Math.min(p.getMaxAirSupply(),air+entry.call().air);
        if(after<=air || !entry.equals(log(p)))return;
        var company=new ArrayList<ServerPlayer>();
        if(entry.call()==Call.THREE)for(var other:p.level().players()){
            if(other==p || !other.isAlive() || other.isSpectator() || other.distanceToSqr(p)>32*32 ||
                !Parties.sameParty(p,other) || !ArtKit.helpable(p,other))continue;
            company.add(other);
            if(company.size()==8)break;
        }
        var pos=p.blockPosition();
        var next=entry.breathe(pos,air,company.size(),day(p),now(p));
        if(next==entry)return;
        save(p,next);
        p.setAirSupply(after);
        for(var friend:company){
            friend.sendOverlayMessage(words("beacon",p.getDisplayName(),pos.getX(),pos.getY(),pos.getZ()));
            Fx.sendParticles(p.level(),friend,ParticleTypes.BUBBLE,false,false,
                p.getX(),p.getEyeY(),p.getZ(),16,.31,.45,.31,.064);
        }
        Fx.sendParticles(p.level(),p,ParticleTypes.BUBBLE,false,false,
            p.getX(),p.getEyeY(),p.getZ(),12,.25,.34,.25,.054);
        if(entry.call()==Call.THREE)Fx.sound(p.level(),p.position(),SoundEvents.CONDUIT_ACTIVATE,.63F,1.17F);
        p.sendOverlayMessage(words(company.isEmpty()?"alive":"raised",after-air,company.size()));
    }

    static void use(ServerPlayer p,EsraLog book,EsraScope.Meter frame){
        long tick=now(p);
        if(book.full() && !p.isPassenger() && p.getAirSupply()<=120 && p.getAirSupply()<p.getMaxAirSupply()){
            if(frame.arm(p.isShiftKeyDown(),tick)){
                spend(p,book);
                frame.cancel();
            }else if(frame.advise(tick,24))p.sendOverlayMessage(words(frame.offered()?"press":"release"));
            return;
        }
        frame.cancel();
        if(frame.advise(tick,36))guide(p);
    }
}
