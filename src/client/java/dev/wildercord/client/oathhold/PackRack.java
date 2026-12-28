package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.Outfit;
import dev.wildercord.world.sites.oathhold.Outrider;
import org.joml.Vector3f;

/** Small stage props for the team. Sizes are in sixteenths of a block. */
final class PackRack {
    private PackRack(){}
    private static final int OAK=0x9d5231,SALT=0x81b1c2,LEATHER=0x502833,CANVAS=0xfce4b6;

    static void item(FairPaint d,LampHands p,Outrider f,Vector3f a,Vector3f b,int s,int lod){
        var g=f.team();
        double t=p.t(),u=f.gesture(t)*p.work();
        double beat=f.beat(t);
        double r=(span(beat,399,417,422,449)+span(beat,470,486,491,529))*p.work();
        double v=cos(t*.217+f.id());
        boolean fine=lod==2;
        switch(f.kit()){
            case NEEDLE -> {
                d.push(b.x,b.y-.19,b.z-1.331).lean(s*.198).tip(-.37);
                d.box(0,0,0,5.841,3.712,.711,g.light);
                d.box(.715,1.16,0,4.616,.646,.914,g.dye);
                d.pop();
                rod(d,SALT,.245,a.x-s*.55,a.y-.31,a.z-1.473,a.x-s*1.654,a.y+3.296,a.z-1.842);
                bend(d,SILK,.103,a.x-s*1.654,a.y+3.296,a.z-1.842,
                    (a.x+b.x)*.5,14.977+1.611*u,-10.17,b.x+s*1.63,b.y,b.z-1.746);
            }
            case LEAD -> {
                // The depth line runs through the lower hand before the plummet.
                double x=b.x+.796*sin(.14*t+u);
                bend(d,HONEY,.273,a.x,a.y,a.z,b.x,b.y,b.z,x,b.y-5.479,b.z-1);
                d.push(x,b.y-5.342,b.z-1);
                turn(d,7,SALT,-4.037,0,-2.742,1.548,-1.489,1.504,-.123,.371);
                rim(d,-1.44,1.584,.561,.164,GOLD,7);
                d.pop();
            }
            case POLE -> {
                d.push(a.x,a.y,a.z).lean(-s*.093).tip(-.092-.114*u);
                // Measure to the deck from the solved wrist.
                double foot=max(2,(a.y-.36)/.984);
                turn(d,6,OAK,-foot,.353,-foot+2,.637,17.645,.49,18.459,.218);
                rim(d,15.651,.752,1.847,.272,BRASS,6);
                for(int k:SIDE)stem(d,SALT,1,5,0,17.32,0,.733,k*1.137,18.294,0,.486,k*.958,20.715,0,.084);
                if(lod>0)tail(d,g,s,t,15.642,7,10,.22);
                d.pop();
            }
            case CHART -> {
                parchment(d,g,a,b,lod);
            }
            case ROPE -> {
                for(int i=0;i<(fine?4:2);i++){
                    d.push(a.x+1.136*s,a.y-3.411,a.z-.763*i).tip(PI/2).scale(1,1,1.217);
                    ring(d,3.125,.612,12,i%2==0?HONEY:COPPER);
                    d.pop();
                }
                bend(d,CANDLE,.362,a.x,a.y-5.335,a.z-1.851,b.x,b.y,b.z,b.x-1.887*s,b.y-4.115,b.z-1);
                d.push(b.x-1.887*s,b.y-4,b.z-1);
                stem(d,GOLD,.8,6,0,0,0,.481,0,-2,0,.388,s,-2.864,0,.496,s*2.471,-2,0,.286,s*2.814,-1.174,0,.037);
                d.pop();
            }
            case LAMP -> {
                d.push(a.x,a.y,a.z-1.15).lean(.21*v+.17*cos(p.stride())*p.speed());
                lamp(d,g,lod,t);
                d.pop();
            }
            case TAGS -> {
                d.push(b.x,b.y+.818,b.z-1.368).tip(-.228);
                d.box(0,0,0,6.931,.81,5.176,g.shade);
                d.box(.066,.472,-.372,6.143,.152,4.346,SILK);
                if(fine)for(int k=-1;k<=1;k++)d.box(.78*k,.611,k*.987,3.759,.093,.301,LEATHER);
                d.pop();
                d.push(a.x-s*.956,a.y+.374,a.z-1.258).tip(.283*u*v);
                turn(d,8,OAK,-1.735,1.253,-.728,1.271,-.111,.591,1.775,.621,2.491,1.18,2.829,.018);
                rim(d,-1.84,1.391,.646,.113,HONEY,8);
                d.pop();
            }
            case TUTOR,FOIL -> {
                boolean staff=f.kit()==Outrider.Kit.TUTOR;
                d.push(a.x,a.y,a.z-.451).lean(-s*(staff?.185+.16*u:.091+.352*(1-u)))
                    .tip(staff?-.361-.916*u:-.335-.533*u-1.097*r);
                sword(d,staff?.633:1,staff?OAK:SALT,g,lod);
                d.pop();
                if(staff){
                    d.push(b.x,b.y,b.z-1.226).lean(.133*sin(t*.19));
                    d.box(0,-1,0,4.917,5.396,1.445,LEATHER);
                    d.box(0,-.761,-.818,4.137,4.431,.273,SILK);
                    d.box(.639,.33,-1.063,2.497,.583,.614,CLARET);
                    d.pop();
                }
            }
            case BUCKLER -> {
                d.push(a.x,a.y,a.z-2.727).yaw(-s*(.481-.427*r)).tip(-PI*.5+.14*r);
                shield(d,g,lod);
                d.pop();
            }
            case PACK -> {
                for(var q:new Vector3f[]{a,b}){
                    double x=copySign(4.174,q.x);
                    bend(d,DARK,.681,x,21.581+p.lift(),-2.391,q.x,q.y,q.z,x*.982,12.217+p.lift(),-3.728);
                }
            }
            case COLOURS -> {
                // The lower hand braces the shaft at an angle.
                double w=1.138*a.x-.138*b.x;
                double z=a.z-.636;
                bend(d,OXIDE,.718,b.x*.322,b.y-2.553,b.z+.051,b.x,b.y,b.z,a.x,a.y,a.z,w,a.y+17.854,z);
                rod(d,GOLD,.826,w,a.y+13.334,z,w,a.y+17.886,z);
                shard(d,g.dye,LIGHT,w,a.y+17.693,z,w,a.y+22.718,z,2.112,.66,fine);
                d.push(w,a.y,z).yaw(-s*.669);
                tail(d,g,s,t,16.284,13.718,15.157,.685);
                d.pop();
            }
            case JAR -> {
                d.push(b.x,b.y-.5,b.z-1.711);
                jar(d,g,lod);
                d.pop();
                bend(d,LIGHT,.376,a.x,a.y+2.614,a.z,a.x,a.y,a.z,b.x,b.y+1.211,b.z-1.795);
                if(fine)oval(d,JADE,b.x,b.y+1.291,b.z-1.795,.792,.533,.93,6);
            }
            case WRAP -> {
                beam(d,SILK,1.873,.416,a.x,a.y,a.z,b.x,b.y,b.z);
                d.push(b.x,b.y,b.z-1.115).tip(.271);
                turn(d,9,SNOWCAP,-1.798,.42,-1.793,1.685,1.714,1.662,1.716,.43);
                rim(d,-.251,1.786,.468,.126,CLARET,9);
                d.pop();
            }
            case BOW -> {
                d.push(a.x,a.y,a.z).yaw(s*1.236).lean(-.218+.177*u);
                for(int k:SIDE){
                    stem(d,OAK,.889,6,0,0,0,.517,-1.349,k*5.187,0,.671,
                        -.493,k*8.729,0,.484,2.386,k*11.821,0,.336,2.193,k*13.217,0,.092);
                    rod(d,GOLD,.66,-.335,k*7.516,0,.621,k*9.984,0);
                }
                rod(d,SILK,.115,2.269,-12.774,0,2.269,12.774,0);
                d.pop();
            }
            case SLING -> {
                // Sling and bandage remain attached to the injured forearm.
                beam(d,SILK,2.736,2.168,a.x,a.y,a.z,b.x,b.y,b.z);
                var shoulder=p.spine().transform(new Vector3f(-3.37F*s,10.286F,-3.63F)).add(0,11.4F+p.lift(),0);
                beam(d,CANVAS,1.463,.618,shoulder.x,shoulder.y,shoulder.z,a.x,a.y,a.z-1.268);
                d.box(a.x,a.y,a.z-1.464,2.047,1.048,.681,CLARET);
            }
            case BROTH -> {
                d.push((a.x+b.x)/2,(a.y+b.y)*.5-1.197,(a.z+b.z)/2-.673);
                turn(d,9,STEEL,-3.172,.01,-2.98,2.968,-1.348,4.055,.97,3.917);
                rim(d,.59,4.234,.87,.183,GOLD,9);
                turn(d,9,BRASS,.971,3.746,.985,0);
                for(int k:SIDE)d.box(k*4.546,1.211,0,2.433,.82,1.172,OXIDE);
                if(lod>0)steam(d,t,5.357);
                d.pop();
            }
            case CRUTCH -> {
                d.push(a.x,a.y,a.z).tip(-.181+.092*cos(p.stride()));
                double foot=-a.y+.524;
                for(int k:SIDE){
                    rod(d,OAK,.692,k*1.659,6.083,0,k*.358,-7.082,0);
                }
                d.box(0,6.337,0,5.633,1.162,1.254,g.shade);
                d.box(0,0,0,3.862,.69,.671,BRASS);
                rod(d,OAK,1.121,0,-6.961,0,0,foot,0);
                d.box(0,foot,0,1.451,.893,1.461,DARK);
                d.pop();
            }
        }
    }

    private static void ring(FairPaint d,double radius,double w,int n,int ink){
        double half=w*.5;
        turn(d,n,ink,-half,radius-half,-half,radius+half,half,radius+half,half,radius-half,-half,radius-half);
    }
    private static void parchment(FairPaint d,Outfit g,Vector3f a,Vector3f b,int lod){
        var mid=a.lerp(b,.5F,new Vector3f());
        double w=a.distance(b);
        d.push(mid.x,mid.y,mid.z-.957).lean(atan2((a.y-b.y)*signum(a.x-b.x),abs(a.x-b.x))).tip(.721);
        d.box(0,0,0,w,6.718,.332,SILK);
        for(int s:SIDE){
            d.push(s*w*.5,0,0);
            turn(d,7,CANVAS,-3.849,.763,3.849,.763,3.87,.111);
            rim(d,-2.813,.901,.388,.194,GOLD,7);
            d.pop();
        }
        if(lod>0){
            bend(d,g.shade,.488,-4,2.251,-.244,-2.866,-.18,-.244,.761,.614,-.244,2,-1.317,-.244,3.88,-1.463,-.244);
            for(int s:SIDE)rod(d,CLARET,.368,1.383,s*.493-1.213,-.53,2.563,-s*.493-1.213,-.53);
        }
        d.pop();
    }
    static void shield(FairPaint d,Outfit g,int lod){
        int n=lod==2?14:9;
        turn(d,n,g.shade,-.526,0,-.476,4.552,.531,4.337,1.052,1.742,1.16,.036);
        rim(d,-.091,4.653,.743,.193,GOLD,n);
        rim(d,.661,3.649,.237,.108,g.dye,n);
        turn(d,n,GOLD,.973,1.712,1.622,1.11,1.878,0);
        if(lod>0)for(int k=0;k<10;k++){
            d.push(0,0,0).yaw(k*PI*.2);
            shard(d,g.light,HONEY,0,.946,1.403,0,.931,3.364,.953,.362,false);
            d.pop();
        }
    }
    static void sword(FairPaint d,double size,int steel,Outfit g,int lod){
        d.push(0,0,0).scale(size);
        turn(d,8,DARK,-4.73,.491,3.18,.598);
        turn(d,8,GOLD,-5.67,0,-4.318,.962,-3.54,.69,-3.439,.234);
        for(int side:SIDE){
            stem(d,GOLD,1.163,5,0,2.463,0,.788,
                2.771*side,2.651,0,.537,4.318*side,3.723,0,.377,5.141*side,4.02,0,.111);
            shard(d,g.dye,HONEY,.817*side,2.77,0,2.417*side,6.964,0,.797,.423,false);
        }
        shard(d,steel,steel==SALT?SNOWCAP:GOLD,0,2.866,0,0,25.995,0,2.772,.579,lod==2);
        if(lod>0){
            for(int j=0;j<6;j++)rim(d,-3.163+j*.862,.73,.254,.094,BRASS,6);
            rod(d,steel==SALT?INDIGO:LEATHER,.235,0,4.72,-.467,0,17.036,-.531);
        }
        d.pop();
    }
    static void tail(FairPaint d,Outfit g,int s,double t,double top,double run,double h,double wind){
        int n=10;
        double z=0,y=top;
        for(int i=1;i<=n;i++){
            double u=i/(double)n,x=s*run*u;
            double up=top-u*1.361+u*.581*sin(t*.103+u*5);
            double a=u*wind*(2.163*sin(t*.231+u*6)+1.116*cos(t*.117+u*9));
            double x0=s*run*(i-1)/n;
            double deep=h*(1-.395*u*u);
            int ink=i==1 || i==n?g.shade:g.dye;
            // Draw both faces with a narrow embroidered border.
            for(int j=0;j<3;j++){
                double lo=j==0?0:j==1?.077:.891,hi=j==0?.077:j==1?.891:1;
                double depth=h*(1-.395*pow((i-1)/(double)n,2));
                var c=d.pos(x0,y-lo*depth,z);var e=d.pos(x0,y-hi*depth,z);
                var m=d.pos(x,up-hi*deep,a);var p=d.pos(x,up-lo*deep,a);
                int dye=j==0?GOLD:j==1?tone(ink,214+(int)(37*cos(t*.231+u*6))):g.light;
                d.panel(c,e,m,p,dye);d.panel(p,m,e,c,dye);
            }
            z=a;y=up;
        }
    }
    static void lamp(FairPaint d,Outfit g,int lod,double t){
        d.push(0,-1.242,0).tip(PI/2);
        ring(d,1.447,.327,8,BRASS);
        d.pop();
        turn(d,7,GOLD,-9.362,0,-8.272,2.39,-7.686,2.492,-7.542,1.831);
        turn(d,7,g.dye,-7.585,2.031,-3.991,2.052);
        turn(d,7,BRASS,-4.084,2.554,-3.686,2.641,-2.72,1.048,-2.457,.284);
        for(int k=0;k<6;k++){
            d.push(0,-5.836,0).yaw(k*PI/3);
            d.box(0,0,2.168,.388,4.036,.414,DARK);
            if(lod>0)d.box(.792,.176*sin(t*.195),1.739,.94,2.961,.41,CANDLE);
            d.pop();
        }
    }
    static void jar(FairPaint d,Outfit g,int lod){
        turn(d,9,g.shade,-1.644,.977,-1.516,1.863,-.74,2.172,.812,2.133,1.398,1.281);
        rim(d,1.066,1.962,.619,.154,GOLD,9);
        turn(d,9,g.dye,1.384,1.634,1.385,0);
        if(lod>0)for(int j=0;j<6;j++){
            d.push(0,0,0).yaw(j*PI/3);
            d.box(0,-.095,2.037,.765,.648,.427,g.light);
            d.pop();
        }
    }
    static void steam(FairPaint d,double t,double lift){
        for(int i=0;i<4;i++){
            double q=(t+i*11.5)/46;
            q-=floor(q);
            double r=.384*sin(q*PI);
            d.box(.957*sin(i+t*.057),1.214+lift*q,.738*cos(i+t*.116),r,1.433*r,r,SNOWCAP);
        }
    }
}
