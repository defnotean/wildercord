package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.SlippingSteel;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One knight's committed bearing, spell and per-stroke contact history.
 * No further steering is allowed once a player sees the rehearsal. */
final class OathCourse {
    /** Navigation.stop() does not revoke the controller's last request.
     * An idle stroll must not keep moving a foot during a held windup. */
    static final class Stroll extends net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal {
        private final Mob self;
        Stroll(net.minecraft.world.entity.PathfinderMob knight,double speed){super(knight,speed);self=knight;}
        private boolean free(){return !dev.wildercord.world.sites.oathhold.KnightBeat.posted(self) && self.getTarget()==null && ((OathForm.Knight)self).move()==0;}
        @Override public boolean canUse(){return free() && super.canUse();}
        @Override public boolean canContinueToUse(){return free() && super.canContinueToUse();}
    }

    static void plant(Mob knight){
        knight.getNavigation().stop();
        knight.setXxa(0);
        knight.setZza(0);
        knight.getMoveControl().setWantedPosition(knight.getX(),knight.getY(),knight.getZ(),0);
    }

    private final Set<UUID> struck=new HashSet<>();
    private int warned=-1,frame=-1;
    private @Nullable StrikeCue cast;

    void reset(){
        struck.clear();
        warned=frame=-1;
        cast=null;
    }

    /** Inside the guard, plant the feet if there is no safe space
     * behind us. The ordinary deck still supplies the next answer.
     * Return -1 to turn in place, 0 to use the normal deck. */
    static int close(Mob knight,net.minecraft.world.entity.LivingEntity target,float bearing,
                     long now,long[] last,int previous){
        var delta=target.position().subtract(knight.position());
        double d=delta.horizontalDistanceSqr();
        if(d>2.48 || Math.abs(delta.y)>1.1)return 0;
        if(!knight.hasLineOfSight(target))return -1;
        if(d>.012 && Math.abs(net.minecraft.util.Mth.wrapDegrees(bearing-knight.getYRot()))>9)return -1;
        boolean pressed=d<.58;
        if(!pressed && (previous==OathForm.CHECK || previous==OathForm.GIVE_GROUND))return 0;
        if(pressed && previous!=OathForm.GIVE_GROUND && now-last[OathForm.GIVE_GROUND]>=82 && knight.onGround()){
            var path=OathForm.direction(bearing);
            double dBack=path.clear(knight,-.56);
            var landing=knight.getBoundingBox().move(path.forward().scale(dBack));
            if(dBack<-.55 && knight.level().noCollision(knight,landing)
                    && !knight.level().noCollision(knight,landing.move(0,-.24,0)))return OathForm.GIVE_GROUND;
        }
        return now-last[OathForm.CHECK]>=52?OathForm.CHECK:0;
    }

    /** Returns true when the knight has struck a wall. */
    <T extends Mob & OathForm.Knight> boolean advance(ServerLevel level,T knight,float yaw) {
        OathForm form=knight.form();
        int age=(int)(form.counter()?knight.answer(0):knight.elapsed(0));
        int tell=form.counter()?OathForm.ANSWER_TELL:knight.tell();
        if(!form.damage() || age<0 || age<=frame || age>form.through(tell))return false;
        frame=age;
        int i=form.stroke(age,tell);
        int start=form.start(tell,i);
        var heading=OathForm.direction(yaw);
        Vec3 origin=knight.position();
        var mark=OathGround.sign(form.house());
        int color=form.house().tint;
        if(warned!=i && age<start){
            warn(level,knight,heading,form,age,tell,i,yaw);
        }
        if(age==start && form.bone(i)!=null){
            for(var foe:OathboundCombat.targetsIn(level,knight,origin,7.7))WeaponPath.observe(foe);
        }
        if(age<=start)return false;

        double stride=form.distance(age,tell)-form.distance(age-1,tell);
        double free=heading.clear(knight,stride);
        if(form.move()==OathForm.GIVE_GROUND && (!knight.onGround() ||
                level.noCollision(knight,knight.getBoundingBox().move(heading.forward().scale(free)).move(0,-.24,0))))free=0;
        if(Math.abs(free)>1e-6)knight.move(MoverType.SELF,heading.forward().scale(free));
        Vec3 step=knight.position().subtract(origin);
        boolean blocked=Math.abs(stride-step.dot(heading.forward()))>.06;

        if(age>start+form.span()){
            if(i+1<form.strokes() && warned==i)
                warn(level,knight,heading,form,age,tell,i+1,yaw);
            return blocked;
        }
        if(warned!=i)return blocked;
        boolean castNow=age==form.contact(tell,i);
        if(castNow){
            sound(level,knight,form,false);
            if(knight instanceof OathboundBannerMarshal marshal)marshal.rally(level,form.move());
        }
        if(cast!=null){
            if(castNow){
                cast.show(level,mark,color,8,true);
                for(var foe:OathboundCombat.targetsIn(level,knight,cast.origin(),13)){
                    if(cast.hits(foe) && knight.hasLineOfSight(foe) && struck.add(foe.getUUID()))
                        OathboundCombat.impact(level,knight,foe,form,cast.origin());
                }
            }
            return blocked;
        }

        var rig=OathSteel.forHouse(form.house());
        var nearby=OathboundCombat.targetsIn(level,knight,origin,7.7);
        if(!nearby.isEmpty()){
            var edge=rig.sweep(form,tell,i,age,yaw,step);
            for(var foe:nearby) {
                if(struck.contains(foe.getUUID()))continue;
                var hit=WeaponPath.meet(knight,edge,origin,foe);
                SlippingSteel.observe(knight,edge,origin,foe,start+form.span()-age,hit!=null);
                if(hit==null)continue;
                struck.add(foe.getUUID());
                float before=foe.getHealth()+foe.getAbsorptionAmount();
                OathboundCombat.impact(level,knight,foe,form,origin);
                if(before>foe.getHealth()+foe.getAbsorptionAmount()){
                    Vec3 p=hit.point();
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,p.x,p.y,p.z,
                        6,.05,.04,.05,.035);
                    FenceSound.hit(level,foe,p,form.house()==OathForm.House.BASTION?1.24:.82);
                }
            }
        }
        if(castNow || age==start+form.span()){
            Vec3 tip=rig.leading(form,i,yaw,form.time(age,tell));
            if(tip.y<2.8)mark.field(level,knight.position().add(tip.x,0,tip.z),0,
                form.house()==OathForm.House.BASTION?1.16:.76,StrikeField.Height.FULL,color,6,true);
        }
        return blocked;
    }

    private void warn(ServerLevel level,Mob knight,OathForm.VecMotion heading,
                      OathForm form,int age,int tell,int i,float yaw) {
        struck.clear();
        cast=null;
        warned=i;
        var mark=OathGround.sign(form.house());
        int life=form.contact(tell,i)-age;
        sound(level,knight,form,true);
        if(form.bone(i)==null){
            cast=new StrikeCue(knight.position(),heading.forward(),OathGround.spell(form,i));
            cast.show(level,mark,form.house().tint,life,false);
            return;
        }
        // Weight at the feet, then the wind picks up loose material
        // just under the leading edge of the anticipated contact.
        int c=form.house().tint;
        mark.field(level,knight.position(),.24,.97,StrikeField.Height.FLOOR,c,life,false);
        var rig=OathSteel.forHouse(form.house());
        Vec3 last=knight.position();
        int sites=form.span()>=7?5:3;
        for(int j=0;j<sites;j++){
            float u=(.65F+j)/(sites+.12F);
            float future=form.start(tell,i)+u*form.span();
            double d=heading.clear(knight,form.distance(future,tell)-form.distance(age,tell));
            Vec3 tip=rig.leading(form,i,yaw,form.time(future,tell));
            if(tip.y>2.79)continue;
            Vec3 here=knight.position().add(heading.forward().scale(d)).add(tip.x,0,tip.z);
            if(last.distanceToSqr(here)<.77)continue;
            last=here;
            mark.field(level,here,0,.49+.17*j/sites,StrikeField.Height.FLOOR,c,Math.max(2,life-2+j),false);
        }
    }

    private static void sound(ServerLevel level,Mob knight,OathForm form,boolean load) {
        if(form.bone(0)!=null){
            var cue=switch(form.house()){
                case CHAMPION->load?FenceSound.Cut.LOOSE:FenceSound.Cut.CUT;
                case BASTION->load?FenceSound.Cut.PLATES:FenceSound.Cut.SWING;
                case FALCON->load?FenceSound.Cut.TURN:FenceSound.Cut.THRUST;
                case MARSHAL->load?FenceSound.Cut.DRAW:FenceSound.Cut.RISE;
            };
            double pitch=switch(form.house()){case BASTION->.77;case CHAMPION->.91;case FALCON->1.17;case MARSHAL->1.03;};
            if(form.move()==OathForm.CHECK)cue=load?FenceSound.Cut.GRIP:FenceSound.Cut.TURN;
            FenceSound.at(level,knight.position().add(0,knight.getBbHeight()*.61,0),cue,true,load?.53:.71,pitch);
            return;
        }
        var sound=switch(form.house()){
            case CHAMPION -> load?SoundEvents.ARMOR_EQUIP_IRON.value():SoundEvents.PLAYER_ATTACK_SWEEP;
            case BASTION -> load?SoundEvents.SHIELD_BLOCK.value():SoundEvents.MACE_SMASH_GROUND;
            case FALCON -> load?SoundEvents.TRIDENT_RETURN:SoundEvents.TRIDENT_THROW.value();
            case MARSHAL -> load?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.BELL_BLOCK;
        };
        level.playSound(null,knight.blockPosition(),sound,SoundSource.HOSTILE,load?.83F:1.37F,load?.71F:1.03F);
    }
}
