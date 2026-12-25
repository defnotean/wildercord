package dev.wildercord.monster;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.monster.TimbermaulRules.RAKE_SWEEP;

/**
 * Blade-like claws are attached to a planted shoulder during the
 * active part of m2 and m15. Yaw splits 33/67 around two co-axial
 * pivots. The static local points only need that single combined yaw.
 */
public final class TimberRake {
    private TimberRake(){}
    public static final float SCALE=.884F;
    static final double PITCH=Math.toRadians(25);
    static final double TURN=20.883525;
    private static final Vec3[][] HAND=new Vec3[5][2];

    static {
        for(int i=-2;i<=2;i++){
            HAND[i+2][0]=paw(17.25+3.33*i,3.31,-27.97+.58*i*i);
            HAND[i+2][1]=paw(17.25+3.72*i,1.49,-34.68+.58*i*i);
        }
    }

    private static Vec3 paw(double x,double y,double z) {
        double dy=y-24.74, dz=z+10.2;
        return new Vec3(x,
            24.74-.7+dy*Math.cos(PITCH)-dz*Math.sin(PITCH),
            -10.2-3+dz*Math.cos(PITCH)+dy*Math.sin(PITCH)).scale(SCALE/16);
    }

    public static float time(float age,int tell) {
        float p=age-tell+1;
        if(p<0)return Math.max(0,.625F*age/Math.max(1,tell-1));
        if(p<=RAKE_SWEEP)return .625F+.75F*p/RAKE_SWEEP;
        return Math.min(2,1.375F+(p-RAKE_SWEEP)*.066F);
    }

    /** claw indexes 0..4, contact time 0..6. */
    static Vec3 point(int side,int claw,int end,double t) {
        var p=HAND[claw][end];
        double a=Math.toRadians(TURN-90+t*180/RAKE_SWEEP);
        return new Vec3(side*(p.x*Math.cos(a)+p.z*Math.sin(a)),p.y,p.x*Math.sin(a)-p.z*Math.cos(a));
    }

    private static Vec3 world(Vec3 origin,Vec3 way,Vec3 p) {
        return origin.add(way.x*p.z-way.z*p.x,p.y,way.z*p.z+way.x*p.x);
    }

    public static Vec3 tip(Vec3 origin,Vec3 way,int side,double t){
        return world(origin,way,point(side,2,1,t));
    }

    /** Sweep each knuckle and nail separately. Five-degree chords
     * overlap even at the tips. Never include earlier parts of a pass. */
    public static boolean clips(Vec3 origin,Vec3 way,int side,int tick,AABB player) {
        if(tick<0 || tick>=RAKE_SWEEP)return false;
        var box=player.inflate(.135,.22,.135);
        for(int claw=0;claw<5;claw++){
            Vec3 previous=null;
            for(int i=0;i<=6;i++){
                double t=tick+i/6.;
                var base=world(origin,way,point(side,claw,0,t));
                var tip=world(origin,way,point(side,claw,1,t));
                if(box.contains(base) || box.contains(tip) || box.clip(base,tip).isPresent()
                    || previous!=null && box.clip(previous,tip).isPresent())return true;
                previous=tip;
            }
        }
        return false;
    }
}
