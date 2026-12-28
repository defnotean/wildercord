package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.FirstPost;
import dev.wildercord.world.sites.oathhold.PostHouse;
import dev.wildercord.world.sites.oathhold.RelayHand;
import net.minecraft.resources.Identifier;

/** Wax buttons below the scale and the selected story hanging from a
 * real axle over the street. Only this reader sees their own edition. */
final class MorningPress {
    private MorningPress(){}
    static final Identifier WAX=Wildercord.id("textures/gui/city_postmarks.png");
    private static void seal(FairPaint d,PostHouse h,int press,boolean paper,int n){
        if(paper){
            int u=h.ordinal()*56,v=(press-1)*56;
            glow(d);
            d.print(2,.146F,(u+.25F)/224,(v+.25F)/168,(u+55.75F)/224,(v+55.75F)/168);
        }else{
            d.push(0,0,0).tip(PI/2);
            turn(d,n,press==1?CLARET:PEACOCK,-.107,0,-.107,.867,.119,.919,.12,0);
            rim(d,.015,.994,.218,.05,GOLD,n);
            d.pop();
        }
    }
    static void show(FairPaint d,PostHouse h,FirstPost book,double t,int lod,boolean paper){
        int active=book.proof(h);
        boolean done=book.printed(h);
        double beat=RelayHand.get(2*h.ordinal()+1).seal(t);
        if(lod>0)for(int side:SIDE){
            int press=side<0?1:2;
            boolean pending=!done && book.ready(h) && active==0;
            boolean live=active==press;
            d.push(1.011*side,.491,2.566+(live?.071:0)).scale(live?.461:.417);
            if(!paper && (pending || live)){
                glow(d);
                glint(d,0,.874,.279,.151+.075*sin(t*.171+side),CANDLE);
            }
            seal(d,h,press,paper,lod==2?14:9);
            d.pop();
        }
        if(active==0)return;
        double sway=.063*sin(t*.053+h.ordinal())+.056*beat;
        d.push(0,4.737,3.537).tip(-.074+sway).lean(.037*sin(t*.077)).yaw(.112*sin(t*.046));
        if(!paper){
            d.box(0,0,-.143,2.979,.107,.417,GOLD);
            for(int s:SIDE){
                double x=s*.52;
                rod(d,BRASS,.042,x,0,0,x,-1.22,0);
                oval(d,HONEY,x,-.521,0,.079,.111,.081,6);
                if(done){
                    double bx=1.171*s;
                    rod(d,GOLD,.028,bx,0,0,bx,-.968,0);
                    tassel(d,active==1?VERMILION:BLUE,bx,-.931,0,.815,s*.091+sway*.64);
                    glint(d,bx,-.915,.093,.154,CANDLE);
                }
            }
        }
        d.push(0,-1.173,0).scale(done?.788:.624);
        seal(d,h,active,paper,lod==2?24:14);
        d.pop();d.pop();
    }
}
