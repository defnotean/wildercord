package dev.wildercord.pet;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** A dog can show you the first few steps. No maps, tickets or searches
 * of far-away chunks. He gives the floor as well as the compass point. */
final class Scent {
    private Scent(){}
    private static final String[] HEADINGS={"south","southwest","west","northwest","north","northeast","east","southeast"};

    static Vec3 lead(Vec3 master,Vec3 target,int trust){
        var v=target.subtract(master);
        double scale=min(1,(4.375+.244*clamp(trust,0,RuskBond.FAMILY))/max(.001,v.horizontalDistance()));
        return master.add(v.x*scale,clamp(v.y*scale,-2,2),v.z*scale);
    }

    static boolean close(Vec3 master,Vec3 target){
        var v=target.subtract(master);
        return abs(v.y)<2.45 && v.horizontalDistanceSqr()<9;
    }

    static String hint(Vec3 master,Vec3 target){
        var v=target.subtract(master);
        int dy=(int)round(v.y);
        String height=abs(dy)<2?"":"   ·   "+abs(dy)+(dy<0?" below":" up");
        if(v.horizontalDistanceSqr()<2.25)return dy<0?"directly below":"overhead";
        int i=floorMod((int)round(4*atan2(-v.x,v.z)/PI),8);
        return HEADINGS[i]+"   ·   "+(int)ceil(v.horizontalDistance())+" m"+height;
    }
}
