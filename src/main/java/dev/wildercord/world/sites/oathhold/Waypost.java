package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** A meeting point belongs to four blocks of houses. Its four feet
 * reuse the positions of the street lights. Never reach past the
 * outermost row of complete blocks or into a landmark reservation. */
public record Waypost(int x,int z,int ward,int cut) {
    private static boolean complete(int x,int z){
        return !OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20);
    }
    public static Waypost at(int x,int z){
        if(x%48!=0 || z%48!=0 || x< -864 || x>864 || z< -864 || z>864)return null;
        if(((x/48+z/48)&1)!=(z<0?1:0))return null;
        if(!complete(x-24,z-24)||!complete(x-24,z+24)||!complete(x+24,z-24)||!complete(x+24,z+24))
            return null;
        int n=OathholdOrigin.hash(x,194,z);
        return new Waypost(x,z,(z<0?0:2)+(x<0?0:1),n%4);
    }
    public static int nearest(int x){return floorDiv(x+24,48)*48;}
    public static Waypost column(int x,int z){
        int u=nearest(x),v=nearest(z);
        return abs(x-u)==3 && abs(z-v)==3?at(u,v):null;
    }
}
