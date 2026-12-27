package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;

/** Portable counters, measuring rods, stoppered bottles and the
 * moisture-proof cases in which maps are carried. */
final class CraftTable {
    private CraftTable(){}
    static void goods(FairPaint d,boolean hot){
        for(int s:SIDE)for(int k:SIDE){
            int x=s*(hot?11:8),z=hot?(k==1?21:-10):17*k;
            d.push(x,0,z).yaw(-s*PI/2);
            int c=hot?0xaf1531:0x561fb5;
            d.box(0,3.881,1.525,5.561,.303,.241,WOOD);
            d.box(0,3.762,1.656,5.677,.081,.154,BRASS);
            for(int j=-4;j<=4;j++){
                int shade=(j%2!=0 && (k==s || hot))?0xffcf90:c;
                d.box(.613*j,3.519,1.539,.613,.423,.137,shade);
                shard(d,shade,HONEY,.611*j,3.469,1.54,.611*j,3.118,1.535,.717,.181,false);
            }
            d.box(0,1.438,1.016,3.288,.847,.778,WOOD);
            d.box(0,1.946,1.016,3.418,.197,.811,BRASS);
            d.box(0,1.988,1.016,3.506,.146,.866,0xebb570);
            d.box(0,1.433,1.429,2.947,.563,.098,LEAD);
            for(int j=-2;j<=2;j++){
                stone(d,j%2==1?BRASS:c,j*.561,1.424,1.512,.339,.372);
                double u=j*.542;
                d.push(u,2.055,1.013);
                if(hot){
                    int tint=s<0?(j%2==0?FIRE:0xef2527):(j%2==0?0xff9920:0x10cace);
                    if(j%2==0){
                        d.scale(j==0?1.16:.93);
                        turn(d,8,tint,0,.153,.087,.201,.344,.23,.481,.155,.53,.086,.713,.089);
                        rim(d,.638,.105,.062,.022,GOLD,8);
                        turn(d,7,RIM,.661,.078,.783,.086,.791,.001);
                        d.box(-.098,.263,.193,.042,.228,.047,LIGHT);
                    }else{
                        for(int m=0;m<3;m++){
                            d.box(0,.076+m*.164,0,.336-m*.022,.161,.566,tint);
                            d.box(0,.076+m*.164,0,.12,.166,.58,HONEY);
                        }
                    }
                }else if(j==0 || j==1){
                    d.tip(PI*.5);
                    turn(d,7,0xffd493,-.375,.14,.37,.14,.374,.046,.331,.006);
                    rim(d,-.066,.172,.134,.042,c,7);
                }else{
                    for(int m=0;m<3;m++){
                        d.box(0,.092+m*.176,0,.453,.17,.562,(j+m)%2==0?c:SEA);
                        d.box(.016,.092+m*.176,.142,.416,.11,.294,0xffdc93);
                        d.box(-.043,.092+m*.176,0,.068,.181,.602,HONEY);
                    }
                }
                d.pop();
            }
            d.pop();
        }
    }
    private static final int WOOD=0x6c3022, SEA=0x204474;
}
