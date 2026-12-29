package dev.wildercord.folk;

import dev.wildercord.wildlife.ShrineCat;
import dev.wildercord.wildlife.ShrineCatRules;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerTable.*;

/** Neither a bell nor a substitute pet. Check the same visible body
 * and its current owner at the start and throughout the activity. */
record SaucerHost(UUID body,UUID who,Guest kind) {
    record Consent(UUID teacher,Seat place,long until){}
    private static Vec3 rim(BlockPos place){return Vec3.atBottomCenterOf(place).add(0,.17,0);}
    private static boolean sees(Mob m,BlockPos place){
        return m.level().clip(new ClipContext(m.getEyePosition(),rim(place),ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,m)).getType()==HitResult.Type.MISS;
    }
    private static boolean close(Mob actor,ServerPlayer p,BlockPos place){
        return RoadCompany.near(p,actor) && RoadCompany.free(actor) && Knock.peaceful(actor)
            && !actor.isOnFire() && !actor.isInWater() && !actor.isLeashed() && !actor.isInvisible()
            && !actor.isVehicle() && !actor.isAggressive() && !actor.isInLava()
            && Math.abs(actor.getY()-place.getY())<1.4 && place.closerToCenterThan(actor.position(),4.5)
            && sees(actor,place);
    }
    static @Nullable Guest kind(Mob actor,ServerPlayer p,Seat seat,BlockPos at,@Nullable Consent permit){
        if(!close(actor,p,at))return null;
        if(actor instanceof ShrineCat cat){
            if(!cat.variant().key.equals(seat.id()))return null;
            if(cat.getRole()==ShrineCatRules.ROLE_CLEARED && !cat.isTame())return Guest.GUARDIAN;
            if(cat.getRole()==ShrineCatRules.ROLE_TAMED && cat.isTame() && cat.isOwnedBy(p)
                    && (cat.isOrderedToSit() || cat.isLoafing()))return Guest.OWN;
            return null;
        }
        if(permit==null || !permit.teacher().equals(actor.getUUID()) || permit.place()!=seat
                || permit.until()<=now(p) || !new SaucerTeacher(actor,p).available(seat))return null;
        return Guest.REHEARSAL;
    }
    static @Nullable SaucerHost choose(ServerPlayer p,Seat seat,BlockPos at,@Nullable Consent permit){
        var level=p.level();
        if(permit!=null && level.getEntity(permit.teacher()) instanceof Mob m
                && kind(m,p,seat,at,permit)==Guest.REHEARSAL)
            return new SaucerHost(m.getUUID(),Life.identity(m),Guest.REHEARSAL);
        double best=Double.MAX_VALUE;
        SaucerHost present=null;
        for(var c:level.getEntitiesOfClass(ShrineCat.class,new AABB(at).inflate(4.5,1.5,4.5))){
            var cat=kind(c,p,seat,at,null);
            double d=c.distanceToSqr(rim(at));
            if(cat!=null && d<best){
                best=d;
                present=new SaucerHost(c.getUUID(),Life.identity(c),cat);
            }
        }
        return present;
    }
    @Nullable Mob actor(ServerPlayer p,Seat seat,BlockPos at,@Nullable Consent permit){
        return p.level().getEntity(body) instanceof Mob m && who.equals(Life.identity(m))
                && kind==kind(m,p,seat,at,permit)?m:null;
    }

    static boolean crowded(ServerPlayer p,BlockPos at,@Nullable SaucerHost who){
        for(var other:p.level().getEntitiesOfClass(ServerPlayer.class,new AABB(at).inflate(14,5,14))){
            var cloth=QuiltFire.at(other);
            if(cloth!=null && cloth.hearth().pos().closerThan(at,5))return true;
            if(p==other)continue;
            var tray=SaucerTray.frame(other);
            if(tray!=null && tray.patch().pos().equals(at))return true;
            if(who!=null && SaucerTray.visiting(other,who.body()))return true;
        }
        return false;
    }

    static int facing(ServerPlayer p,BlockPos at){
        var d=p.position().subtract(rim(at));
        return Math.abs(d.x)>Math.abs(d.z)?(d.x>0?1:3):(d.z>0?0:2);
    }
    private static double across(Vec3 delta,int facing){
        return switch(facing){case 0->delta.x;case 1->-delta.z;case 2->-delta.x;default->delta.z;};
    }
    static SaucerGame.Look look(ServerPlayer p,BlockPos at,int facing,@Nullable Mob guest,boolean steady){
        Vec3 eye=p.getEyePosition(),look=p.getViewVector(1),target=rim(at).add(0,SaucerTray.floor(p.level(),at),0);
        double along=look.y<-.01?(target.y-eye.y)/look.y:-1;
        Vec3 offset=eye.add(look.scale(along)).subtract(target);
        boolean tray=along>=0 && along<=5.5 && Math.abs(offset.x)<=.47 && Math.abs(offset.z)<=.47;
        boolean raised=guest==null?look.y>-.04:
            look.dot(guest.getEyePosition().subtract(eye).normalize())>.94;
        return new SaucerGame.Look(p.isShiftKeyDown(),steady,tray,across(offset,facing),
                across(p.position().subtract(target),facing),raised);
    }
}
