package dev.wildercord.pet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Contact point for the standing pose. The head turns at the neck,
 * not the entity centre. Adult wolves tilt inside that joint. Puppies
 * tilt the whole head after looking up. See GreetingNoseTest for the
 * independent check against the live game's baked model layers. */
public final class GreetingNose {
    private GreetingNose(){}
    public enum Dog {
        WOLF(-1,13.5,7,1,1.499,5),
        PUP(0,18.25,4,0,.76,5),
        CINNAMON(0,12,3,0,1,9);
        private final double socketX,socketY,socketZ,tipX,tipY,tipZ;
        Dog(double x,double y,double forward,double u,double v,double muzzle){
            socketX=x;socketY=y;socketZ=forward;
            tipX=u;tipY=v;tipZ=muzzle;
        }
        // Looking at a palm with the eyes leaves the nose below it.
        // Aim the front of the muzzle once the shoulders have turned.
        public double reachPitch(double height,float tilt,float scale){
            double y=this==WOLF?tipX*sin(tilt)+tipY*cos(tilt):tipY;
            double rise=24.016-socketY-height*16./scale;
            if(this!=WOLF)rise/=cos(tilt);
            double pitch=asin(clamp(rise/hypot(y,tipZ),-1.,1.))-atan2(y,tipZ);
            return clamp(pitch,-.65,.66);
        }

        public Vec3 tip(float body,float head,float pitch,float tilt,float scale){
            double turn=toRadians(Mth.wrapDegrees(head-body)),nod=toRadians(pitch);
            double c=cos(tilt),s=sin(tilt);
            double u=this==WOLF?tipX*c-tipY*s:tipX;
            double v=this==WOLF?tipX*s+tipY*c:tipY;
            double high=v*cos(nod)+tipZ*sin(nod);
            double out=tipZ*cos(nod)-v*sin(nod);
            double x=u*cos(turn)-out*sin(turn);
            double z=u*sin(turn)+out*cos(turn);
            double y=this==WOLF?high:high*c+x*s;
            if(this!=WOLF)x=x*c-high*s;
            return new Vec3(socketX+x,24.016-socketY-y,socketZ+z)
                .scale(scale/16.).yRot((float)-toRadians(body));
        }
    }

    public static double aim(Mob pet,double high,double line){
        double pitch;
        double target=high-pet.getY();
        if(pet instanceof RuskHound){
            pitch=RuskGreeting.pitchForHeight(target);
        }else{
            float tilt=pet instanceof Wolf w?w.getHeadRollAngle(1):0;
            pitch=shape(pet).reachPitch(target,tilt,pet.getScale());
        }
        return pet.getEyeY()-tan(pitch)*line;
    }
    private static Dog shape(Mob pet){
        return pet instanceof CinnamonDog?Dog.CINNAMON:pet.isBaby()?Dog.PUP:Dog.WOLF;
    }
    public static Vec3 point(Mob pet){
        if(pet instanceof RuskHound r)return RuskGreeting.nose(r);
        var shape=shape(pet);
        float tilt=pet instanceof Wolf w?w.getHeadRollAngle(1):0;
        return pet.position().add(shape.tip(pet.yBodyRot,pet.getYHeadRot(),pet.getXRot(),tilt,pet.getScale()));
    }
    /** Height before turning or leaning. Large companions
     * can meet a raised hand. They never have to push through a visitor. */
    public static double height(Mob pet){
        if(pet instanceof RuskHound)return RuskGreeting.nose(0,0,0).y;
        return (pet instanceof CinnamonDog?.69:pet.isBaby()?.419:.59)*pet.getScale();
    }
}
