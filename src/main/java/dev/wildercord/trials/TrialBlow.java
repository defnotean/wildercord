package dev.wildercord.trials;

import dev.wildercord.aura.world.OathForm;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.compat.McEntities;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
    private final OathForm.VecMotion bearing;
    private final Set<UUID> struck=new HashSet<>();
    private @Nullable StrikeCue crack;

    TrialBlow(ServerLevel level,Mob boss,TrialStroke form,float yaw,float stride){
        this.form=form;
        this.yaw=yaw;
        this.stride=stride;
        bearing=OathForm.direction(yaw);
        var start=boss.position();
        boolean forge=form==TrialStroke.HAMMER;
        level.playSound(null,boss.blockPosition(),forge?SoundEvents.ANVIL_PLACE:SoundEvents.BELL_BLOCK,
            SoundSource.HOSTILE,1.25F,forge?.61F:.75F);
        // Lift loose material at the feet and under the actual future
        // edge. This is also a bounded vanilla hint over the bridge.
        form.sign.field(level,start,0,1.17,StrikeField.Height.FLOOR,form.light,form.tell,false);
        Vec3 last=start;
        for(int i=0;i<6;i++){
            float future=form.future(form.tell*i/5F);
            double d=bearing.clear(boss,form.travel(future,stride));
            Vec3 tip=form.tip(yaw,future);
            Vec3 p=start.add(bearing.forward().scale(d)).add(tip.x,0,tip.z);
            if(tip.y>2.9 || p.distanceToSqr(last)<.49)continue;
            form.sign.field(level,p,0,forge?.53:.41,StrikeField.Height.FLOOR,form.light,form.tell+i/2,false);
            last=p;
        }
    }

    boolean advance(ServerLevel level,Mob boss,List<ServerPlayer> participants,int age,float power){
        boss.setYRot(yaw);
        boss.setYBodyRot(yaw);
        boss.setYHeadRot(yaw);
        boss.setDeltaMovement(0,boss.getDeltaMovement().y,0);
        if(form.armed(age)){
            Vec3 was=boss.position();
            double step=bearing.clear(boss,form.travel(age,stride)-form.travel(age-1,stride));
            if(step>1.e-6)boss.move(MoverType.SELF,bearing.forward().scale(step));
            Vec3 delta=boss.position().subtract(was);
            var edge=form.sweep(age,yaw,delta);
            if(age==form.tell+3)level.playSound(null,boss.blockPosition(),
                SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.HOSTILE,1.8F,.54F);
            for(var player:participants){
                if(struck.contains(player.getUUID()) || !edge.hits(was,player.getBoundingBox())
                        || !boss.hasLineOfSight(player))continue;
                struck.add(player.getUUID());
                if(!player.hurtServer(level,boss.damageSources().mobAttack(boss),power))continue;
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
                level.playSound(null,boss.blockPosition(),SoundEvents.ANVIL_LAND,SoundSource.HOSTILE,1.75F,.59F);
                crack=new StrikeCue(boss.position(),bearing.forward(),TrialStroke.CRACK);
                crack.show(level,Omen.MAGMA,form.light,KharvokRules.FRACTURE_TELL_TICKS,false);
            }
            if(crack!=null && age==form.through+KharvokRules.FRACTURE_TELL_TICKS){
                crack.show(level,Omen.MAGMA,form.light,8,true);
                level.playSound(null,boss.blockPosition(),SoundEvents.MACE_SMASH_GROUND,
                    SoundSource.HOSTILE,1.1F,.79F);
                for(var player:participants){
                    if(crack.hits(player) && boss.hasLineOfSight(player)
                            && player.hurtServer(level,boss.damageSources().mobAttack(boss),power*.56F)){
                        player.push(0,.54,0);
                        McEntities.syncVelocity(player);
                    }
                }
                crack=null;
            }
        } else if(age==form.through){
            level.playSound(null,boss.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.HOSTILE,1.55F,.94F);
        }
        return age>=form.duration;
    }
}
