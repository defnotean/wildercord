package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.GateHours;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;
import org.joml.Vector3f;

/** Different cuts of the gate colours over the citizen's own costume.
 * The scribe carries keys, the porters wear rope braces, and neither
 * takes the place of a civilian's hair, face, cap or skin. */
final class WatchLivery {
    private WatchLivery(){}
    static void dress(FairPaint d,LampHands p,GateHours f,int side,int lod){
        var m=HighBadges.livery(f.gate().face());
        int cloth=f.gate().outer()?m.shade():m.dye();
        int trim=f.gate().outer()?m.glass():HONEY;
        d.preserveFaces();
        d.push(0,11.4+p.lift(),0).rotate(p.spine());
        d.box(0,1.26,0,9.331,1.341,6.912,OXIDE);
        d.box(0,1.161,-3.421,2.143,1.316,.69,GOLD);
        d.box(0,1.16,-3.763,1.111,.842,.333,cloth);
        switch(f.job()){
            case COOK,LINEN,SMITH -> {
                boolean hot=f.job()==SMITH;
                int apron=hot?0x69331b:f.job()==LINEN?0x7fa1af:0xffd890;
                for(int s:SIDE)beam(d,cloth,.779,.446,s*3.489,11.121,-2.731,s*2.086,5.471,-3.763);
                d.box(0,2.406,-3.52,7.809,10.674,.861,apron);
                for(int s:SIDE){
                    d.box(s*3.439,2.407,-3.972,.466,10.714,.211,cloth);
                    d.box(s*1.977,.449,-4.172,2.593,1.989,.693,hot?STEEL:cloth);
                }
                d.box(0,-2.163,-4.011,7.866,.506,.285,cloth);
                d.box(0,1.394,-4.082,8.519,1.138,.637,hot?WatchCabinet.BURL:SNOWCAP);
                if(hot)for(int j=0;j<3;j++)d.box(3.016-j*.924,2.186,-4.29,.454,2.559,.829,j==1?GOLD:ASH);
            }
            case BOW,SWORD,DRUM -> {
                for(int s:SIDE){
                    d.box(4.448*s,10.36,0,2.163,1.74,6.549,cloth);
                    d.box(4.554*s,10.919,.031,2.336,.485,6.968,trim);
                    if(lod>0)for(int i=-2;i<=2;i++)
                        d.box(5.511*s,9.14,i*1.151,.377,1.456+.124*(i%2),.709,GOLD);
                }
                beam(d,cloth,2.252,.904,3.76*side,11.369,-3.331,-3.466*side,1.096,-4.226);
                beam(d,GOLD,.456,.359,3.888*side,11.243,-3.777,-3.21*side,1.46,-4.735);
                if(f.job()==BOW){
                    d.push(-3.636*side,7.821,3.067).lean(-side*.326);
                    d.box(0,-1.599,0,3.059,8.569,3.159,OXIDE);
                    d.box(0,2.221,0,3.418,.962,3.487,trim);
                    for(int j=-1;j<=1;j++){
                        d.push(j*.821,2.076,0).lean(-j*.092);
                        d.box(0,2.841,0,.263,5.681,.316,SILK);
                        d.box(0,4.668,0,.746,2.332,.442,cloth);
                        d.pop();
                    }
                    d.pop();
                }else if(f.job()==DRUM){
                    d.box(-3.958*side,1.772,-3.12,1.673,8.91,2.99,cloth);
                    for(int j=0;j<3;j++)d.box(-3.871*side,2.002+j*1.46,-4.546,1.645,.601,.605,GOLD);
                }
            }
            case ROPE,BRASS -> {
                for(int s:SIDE){
                    beam(d,s>0?WatchCabinet.BEAD:OXIDE,1.041,.927,3.683*s,11.12,-3.456,-3.593*s,1.27,-4.014);
                    d.box(s*3.474,1.004,-3.438,2.774,2.039,2.24,cloth);
                }
                d.push(0,6.173,-4.039).lean(.785);
                d.box(0,0,0,2.879,2.842,.539,GOLD);
                d.box(0,0,-.395,2.059,2.157,.472,cloth);
                d.pop();
                if(lod>0){
                    d.push(side*4.772,1.174,0).yaw(.5*PI);
                    for(int i=-1;i<=1;i++){
                        d.push(0,0,i*.44).scale(2.284);
                        halo(d,1,.184,10);
                        d.pop();
                    }
                    d.pop();
                }
            }
            case SKY,LENS -> {
                d.box(0,10.734,.029,10.219,1.733,6.682,cloth);
                for(int s:SIDE){
                    d.push(s*3.17,8.027,-3.102).lean(s*.194);
                    d.box(0,-2.214,0,2.223,10.874,1.151,cloth);
                    d.box(s*.837,-2.281,-.552,.216,10.786,.267,GOLD);
                    if(lod>0)for(int i=0;i<3;i++)glint(d,0,1.741-3.193*i,-.647,.774,trim);
                    d.pop();
                }
                d.push(0,8.443,-3.67).tip(PI);
                stone(d,m.stone(),0,0,0,2.115,2.431);
                d.pop();
            }
            case LEDGER -> {
                d.box(0,9.845,-3.37,3.374,3.104,.784,SILK);
                for(int j=0;j<5;j++)d.box(0,10.927-j*.973,-3.92,3.543-j*.36,.44,.604,j==4?trim:SNOWCAP);
                d.box(-3.443*side,10.84,0,2.362,1.672,6.753,cloth);
                if(lod>0)for(int i=-1;i<=1;i++){
                    double x=-3.019*side+i*.747;
                    d.box(x,-.497,-3.852,.359,2.976,.48,GOLD);
                    d.box(x+.297,-1.449+i*.286,-3.831,.913,.694,.472,HONEY);
                }
            }
        }
        d.pop();
    }
}
