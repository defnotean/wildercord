package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import static java.lang.Math.*;

/** A public, impromptu turn when a visitor has heard both sides.
 * The same performer can never be a singer and a standard bearer.
 * Use the performance clock. Its low bit selects lift or dip. */
public final class RoadSalute {
    private RoadSalute(){}
    public static final int LENGTH=142;
    public static double age(long stamp,double now){
        if(stamp<0)return -1;
        double d=now-(stamp>>1);
        return d>=0 && d<LENGTH?d:-1;
    }
    public static double pose(SunBearer role,double age,boolean second){
        return role.walk()-role.offset()+age+(second?role.period()/2:0);
    }
    static void invite(OathholdCitizen who,ServerPlayer p,boolean second){
        var f=who.standard();
        if(f==null || !who.willing(p) || !p.isAlive() || p.isSpectator() || p.level()!=who.level() ||
            who.distanceToSqr(p)>36 || !p.hasLineOfSight(who))return;
        long now=who.level().getGameTime();
        if(age(who.chorusTime(),now)>=0)return;
        var a=f.post();
        var b=f.partner().post();
        var other=who.workplace().offset(b.lx()-a.lx(),0,b.lz()-a.lz());
        for(var actor:who.level().getEntitiesOfClass(OathholdCitizen.class,who.getBoundingBox().inflate(46,2,46))){
            if(!actor.isAlive() || actor.chorus()!=null || age(actor.chorusTime(),now)>=0)continue;
            if(actor!=who && (actor.standard()!=f.partner() || !actor.freeForWork() ||
                !actor.workplace().equals(other)))continue;
            var job=actor.standard();
            if(job==null || !actor.workplace().closerToCenterThan(actor.position(),job.post().tether()))continue;
            actor.salute(p,now*2+(second?1:0));
        }
    }
    /** Shared with the dancers' feet. Finish the turn before the silk drops. */
    public static double turn(double age){return SunBearer.span(age,77,112,142,143);}
    static boolean play(OathholdCitizen actor,SunBearer f,float toward){
        long stamp=actor.chorusTime();
        double age=age(stamp,actor.level().getGameTime());
        if(age<0)return false;
        boolean second=(stamp&1)!=0;
        actor.getNavigation().stop();
        actor.setXxa(0);actor.setZza(0);
        actor.atLamp(true);
        double swing=f.lantern()?1:-1;
        double flourish=second?360*turn(age):0;
        float look=(float)(toward+swing*(flourish+12*sin(age*.06)));
        float a=Mth.rotLerp(.411F,actor.getYRot(),look);
        actor.setYRot(a);actor.setYHeadRot(a);actor.setYBodyRot(a);
        if(actor.level() instanceof ServerLevel level){
            if(age==(f.lantern()!=second?26:70))
                level.playSound(null,actor.blockPosition(),SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                    SoundSource.NEUTRAL,.72F,second?1.21F:.89F);
            if(age==103){
                level.sendParticles(second?ParticleTypes.CHERRY_LEAVES:ParticleTypes.WAX_OFF,
                    actor.getX(),actor.getY()+3.06,actor.getZ(),second?25:16,.59,.23,.59,.12);
                if(f.lantern())level.playSound(null,actor.blockPosition(),SoundEvents.FIREWORK_ROCKET_TWINKLE,
                    SoundSource.NEUTRAL,.67F,second?1.25F:.97F);
            }
        }
        return true;
    }
}
