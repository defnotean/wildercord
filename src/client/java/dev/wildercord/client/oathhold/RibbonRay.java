package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import org.joml.Vector3f;

/** The cloth is stretched between seven ribs. Each rib travels a
 * little later than the one ahead of it. Give the underside its own
 * piping and star map. Most of the audience stands under the fish. */
final class RibbonRay {
    private RibbonRay(){}
    static final int MIDNIGHT=0x18163e,FJORD=0x123b68,WINE=0x731533,EMBER=0xc02a27,
        LAGOON=0x009cb4,ICING=0x83fff2,APRICOT=0xffbe6a;
    private static double lift(double u,double v,double q){
        return -.052+.105*sin(v*PI)+u*(.13+.635*u*sin(q-u*2.88+v*1.12));
    }
    private static Vector3f edge(FairPaint d,double u,double v,double q,int layer){
        double front=.937-.332*u-.756*u*u,back=-1.295+1.87*u-.758*u*u;
        double z=back+(front-back)*v;
        double y=lift(u,v,q)+layer*(.021+.137*(1-u)*sin(PI*v));
        return d.pos(.145+u*2.213,y,z);
    }
    private static void fin(FairPaint d,boolean cold,double q,int quality){
        int edge=cold?JADE:HONEY,border=cold?ICING:LIGHT;
        int outer=cold?SKY:FIRE,mid=cold?LAGOON:EMBER,under=cold?FJORD:WINE;
        int n=quality==2?12:quality==1?8:5;
        final int slices=8;
        for(int i=0;i<n;i++){
            double x=i/(double)n,r=(i+1.)/n;
            for(int j=0;j<slices;j++){
                double v=j/(double)slices,w=(j+1.)/slices;
                var a=edge(d,x,v,q,1);var b=edge(d,x,w,q,1);
                var c=edge(d,r,w,q,1);var e=edge(d,r,v,q,1);
                var l=edge(d,x,v,q,-1);var m=edge(d,x,w,q,-1);
                var o=edge(d,r,w,q,-1);var p=edge(d,r,v,q,-1);
                boolean lip=j==0 || j==slices-1,band=j==2 || j==6,last=i==n-1;
                int back=lip?edge:last?border:band?under:j==4?outer:mid;
                int belly=lip?border:last?edge:band?outer:j==1?mid:under;
                double ripple=sin(5*r-q+v);
                d.panel(a,b,c,e,tone(back,219+(int)(33*ripple)));
                d.panel(l,p,o,m,tone(belly,232+(int)(21*ripple)));
                if(j==0)d.panel(e,p,l,a,GOLD);
                if(j==slices-1)d.panel(b,m,o,c,border);
                if(last)d.panel(c,o,p,e,edge);
                if(i==0)d.panel(a,l,m,b,under);
            }
        }
        for(int i=1;i<=5;i++){
            double u=i/6.,v=.465+.058*cos(i*PI),size=(6-i)*.012+.022;
            double front=.937-.332*u-.756*u*u,back=-1.295+1.87*u-.758*u*u;
            double y=lift(u,v,q),z=back+(front-back)*v;
            oval(d,i%2==1?border:edge,.145+u*2.213,y,z,size,.083+.138*(1-u),size*1.7,6);
            if(quality==0)continue;
            for(double f:new double[]{.33,.734}){
                var a=edge(d,u-.017,f,q,-1);
                var b=edge(d,u+.017,f,q,-1);
                var c=edge(d,u+.031,.572,q,-1);
                var e=edge(d,u-.031,.572,q,-1);
                float offset=-.032F;
                a.y+=offset;b.y+=offset;c.y+=offset;e.y+=offset;
                d.panel(a,b,c,e,edge);d.panel(e,c,b,a,edge);
            }
        }
    }
    static void swim(FairPaint d,boolean cold,double t,boolean lamp,int quality){
        d.preserveFaces();
        double q=t*.117;
        int skin=cold?FJORD:WINE,blue=cold?LAGOON:EMBER,glow=cold?ICING:APRICOT;
        int jewel=lamp?HONEY:glow;
        glow(d);
        double x=0,y=-.022;
        for(int i=1;i<=9;i++){
            double v=i/9.;
            double u=.525*v*sin(t*.151-5.7*v),w=-.351*v+.238*v*cos(q-5.256*v);
            beam(d,i%3==2?jewel:skin,.258-.212*v,.147-.094*v,x,y,-.794-(i-1)*.207,u,w,-.794-i*.207);
            x=u;y=w;
        }
        oval(d,jewel,x,y,-2.66,.121,.104,.193,7);
        shard(d,glow,GOLD,x,y,-2.64,x+.14*sin(q),y-.103,-2.97,.17,.071,true);
        for(int side:SIDE){
            d.push(0,0,0).scale(side,1,1);
            fin(d,cold,q+side*.084,quality);
            // Rolled cephalic fins, brass rings and a rounded mouth.
            oval(d,blue,.461,0,.579,.232,.177,.378,8);
            double a=.119*cos(q*.52+.191*side);
            bend(d,skin,.163,.343,.024,.804,.422,-.09,1.087,
                .56,-.037+a,1.237,.549,.13+a,1.295,.423,.175+a,1.222);
            rod(d,glow,.177,.391,-.056,1.011,.42,-.09,1.087);
            oval(d,HONEY,.54,.025,.788,.179,.178,.164,9);
            oval(d,MIDNIGHT,.592,.021,.862,.142,.148,.132,8);
            oval(d,SNOWCAP,.656,.067,.955,.057,.063,.049,6);
            if(quality>0){
                for(int j=0;j<3;j++){
                    double z=.126+.184*j;
                    rod(d,skin,.037,.102,-.291,z,.286,-.216,z-.091);
                }
            }
            d.pop();
        }
        oval(d,skin,0,.012,-.076,.562,.361,1.211,12);
        oval(d,blue,0,.155,-.085,.443,.288,.88,10);
        oval(d,cold?0x81d6e6:0xffac6a,0,-.179,.182,.405,.154,.785,10);
        bend(d,MIDNIGHT,.053,-.235,-.129,.906,0,-.121,1.08,.235,-.129,.906);
        for(int i=0;i<4;i++){
            double z=-.676+i*.396;
            d.push(0,.416-.20*z*z,z).lean(.076*sin(q+z)).yaw(PI*.25);
            d.box(0,0,0,.214,.116,.214,jewel);
            d.pop();
        }
        d.push(0,-.311,-.244).tip(PI);
        oval(d,GOLD,0,.023,0,.237,.154,.247,9);
        oval(d,lamp?LIGHT:glow,0,.113,0,.181,.151,.194,9);
        d.pop();
    }
}
