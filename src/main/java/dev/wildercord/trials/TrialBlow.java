package dev.wildercord.trials;

import dev.wildercord.world.sites.oathhold.SlippingSteel;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.TrialLandmark;
import dev.wildercord.aura.world.WeaponPath;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.compat.McEntities;
import java.util.ArrayList;
import net.minecraft.world.phys.AABB;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One unsteerable delivery. A weapon can only strike each opponent once,
 * even when several consecutive ticks cross the same body. */
final class TrialBlow {
    private final TrialStroke form;
    private final float yaw;
    private final float stride;
    private final Vec3 start;
    private int limit;
    private final OathForm.VecMotion bearing;
    private final Set<UUID> struck=new HashSet<>();
    private @Nullable StrikeCue crack;
    private boolean landed;

    TrialBlow(ServerLevel level,Mob boss,TrialStroke form,float yaw,float stride){
        this.form=form;
        this.yaw=yaw;
        this.stride=stride;
        bearing=OathForm.direction(yaw);
        start=boss.position();
        limit=form.through;
        inspect(level,boss,0);
        boolean forge=form==TrialStroke.HAMMER;
        (forge?TrialSound.LIFT:TrialSound.BRACE).at(level,boss,TrialLandmark.ready(boss,form,yaw),
            forge?SoundEvents.ANVIL_PLACE:SoundEvents.BELL_BLOCK);
    }

    int limit(){return limit;}

    private void inspect(ServerLevel level,Mob boss,int age){
        if(limit<form.through)return;
        // Broad phase above the surface he is standing on. Only actual
        // collision boxes in the swept mesh can stop the active weapon.
        var volume=new AABB(start.add(-4.8,.15,-4.8),start.add(4.8,5.65,4.8))
            .expandTowards(bearing.forward().scale(stride));
        var boxes=new ArrayList<AABB>();
        for(var shape:level.getBlockCollisions(boss,volume)){
            for(var box:shape.toAabbs())if(box.maxY>start.y+.15)boxes.add(box);
        }
        if(!boxes.isEmpty())limit=form.limit(start,yaw,stride,age,boxes);
    }

    private void warn(ServerLevel level,Mob boss){
        boolean forge=form==TrialStroke.HAMMER;
        // Lift loose material at the feet and under the actual future
        // edge. This is also a bounded vanilla hint over the bridge.
        form.sign.field(level,start,0,1.17,StrikeField.Height.FLOOR,form.light,form.tell-1,false);
        Vec3 last=start;
        for(int i=0;i<6;i++){
            float future=Math.min(limit,form.future(form.tell*i/5F));
            double d=bearing.clear(boss,form.travel(future,stride));
            Vec3 tip=form.tip(yaw,future);
            Vec3 p=start.add(bearing.forward().scale(d)).add(tip.x,0,tip.z);
            if(tip.y>2.9 || p.distanceToSqr(last)<.49)continue;
            form.sign.field(level,p,0,forge?.53:.41,StrikeField.Height.FLOOR,form.light,form.tell-1+i/2,false);
            last=p;
        }
    }

    boolean advance(ServerLevel level,Mob boss,List<ServerPlayer> participants,int age,float power){
        boss.setYRot(yaw);
        boss.setYBodyRot(yaw);
        boss.setYHeadRot(yaw);
        boss.setDeltaMovement(0,boss.getDeltaMovement().y,0);
        if(age==1 || age==form.tell-4 || form.armed(age))inspect(level,boss,age);
        if(age==1)warn(level,boss);
        if(limit<form.through && age>limit){
            if(age==limit+1){
                Vec3 point=boss.position().add(form.tip(yaw,limit));
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                    point.x,point.y,point.z,9,.2,.18,.2,.1);
                TrialSound.OBSTACLE.at(level,boss,point,SoundEvents.SHIELD_BLOCK.value());
            }
            return age>=form.duration;
        }
        if(form.armed(age)){
            Vec3 was=boss.position();
            double step=bearing.clear(boss,form.travel(age,stride)-form.travel(age-1,stride));
            if(step>1.e-6)boss.move(MoverType.SELF,bearing.forward().scale(step));
            Vec3 delta=boss.position().subtract(was);
            var edge=form.sweep(age,yaw,delta);
            if(age==form.tell+3) {
                var air=form==TrialStroke.HAMMER?TrialSound.SWING:TrialSound.CLEAVE;
                air.at(level,boss,boss.position().add(form.tip(yaw,age)),SoundEvents.PLAYER_ATTACK_SWEEP);
            }
            for(var player:participants){
                if(struck.contains(player.getUUID()))continue;
                // Same trace and dodge observation as SlippingSteel.contact.
                // Retain the meeting point without sweeping the weapon twice.
                var touch=WeaponPath.meet(boss,edge,was,player);
                if(!SlippingSteel.observe(boss,edge,was,player,form.through-age,touch!=null)
                        || !boss.hasLineOfSight(player))continue;
                struck.add(player.getUUID());
                if(!player.hurtServer(level,boss.damageSources().mobAttack(boss),power))continue;
                // Several challengers can be struck on the same pass. Confirm
                // only the first admitted contact, never a blocked attempt.
                if(form==TrialStroke.HALBERD && !landed && touch!=null) {
                    landed=true;
                    TrialSound.BITE.at(level,boss,touch.point(),SoundEvents.PLAYER_ATTACK_STRONG);
                }
                Vec3 along=bearing.forward();
                Vec3 drive=form==TrialStroke.HAMMER?along.scale(.33).add(0,.46,0)
                    :along.scale(.29).add(along.z*.68,.2,-along.x*.68);
                player.push(drive.x,drive.y,drive.z);
                McEntities.syncVelocity(player);
                form.sign.field(level,player.position(),0,.66,StrikeField.Height.FLOOR,form.light,6,true);
            }
        }
        if(form==TrialStroke.HAMMER){
            if(age==form.through){
                TrialSound.PLANT.at(level,boss,boss.position().add(form.tip(yaw,age)),SoundEvents.ANVIL_LAND);
                crack=new StrikeCue(boss.position(),bearing.forward(),TrialStroke.CRACK);
                crack.show(level,Omen.MAGMA,form.light,KharvokRules.FRACTURE_TELL_TICKS,false);
            }
            if(crack!=null && age==form.through+KharvokRules.FRACTURE_TELL_TICKS){
                crack.show(level,Omen.MAGMA,form.light,8,true);
                TrialSound.FISSURE.at(level,boss,TrialSound.source(crack),SoundEvents.MACE_SMASH_GROUND);
                for(var player:participants){
                    if(crack.hits(player) && boss.hasLineOfSight(player)
                            && player.hurtServer(level,boss.damageSources().mobAttack(boss),power*.56F)){
                        player.push(0,.54,0);
                        McEntities.syncVelocity(player);
                    }
                }
                crack=null;
            }
        } else if(age==form.through && !landed){
            TrialSound.FOLLOW_THROUGH.at(level,boss,boss.position().add(form.tip(yaw,age)),SoundEvents.BELL_BLOCK);
        }
        return age>=form.duration;
    }
}
