package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** On the shadow side of the boughs the flowers open from top to bottom.
 * All the stems move about their attachment at the stone lip. */
final class AfterRain {
    private AfterRain(){}
    private static final int[] MAUVE={0xdfa0ed,0xc474da,0xecaff0,0xb364c8,0xf6cfff,0xcd80f2,0xa75adc};
    private static final int[] VIOLET={0xa875dd,0x772b96,0x9146c5,0x8236b1,0x7735b2,0x5e2684,0xc163cf};
    private static final int[] GREEN={0x699129,0x417926,0x3a762d,0x75a536,0x416425};
    private static final int[] SEED={0xeba624,0xfcb524,0xf1790b,0xe58e12};
    static void branches(FairPaint d,double t,boolean close,boolean night){
        for(var site:BOUGHS){
            if(site.root())continue;
            int x=site.dx(),z=site.dz();
            double gust=.031+.064*sin(site.section()*3.21+t*.049);
            for(int j=-2;j<=2;j++){
                if(!site.open(j))continue;
                int a=site.along(j),b=site.out(j),n=site.length(j);
                int k=site.section()*17+j+5;
                d.push(a,.37,b).yaw(atan2(x,z));
                double arm=x*z==0?.811:1.069;
                d.push(.067,-.33,arm).lean(gust+.036*j).tip(-.051+.065*sin(t*.038+k));
                wisteria(d,n+.513,k,close);
                d.pop();
                if(close && j%2==0){
                    d.push(.395,.151,arm+.083).lean(gust+.153*cos(t*.045+k)).tip(-.208);
                    wisteria(d,n*.757,k+7,false);
                    d.pop();
                }
                for(int m=0;m<3;m++){
                    d.push((m-1)*.45,1.09-m*.369,arm-.142).yaw(.421*m-.523).lean(-.695+.725*m);
                    d.box(0,0,0,.58,.932,.574,GREEN[(m+k)%5]);
                    d.pop();
                }
                d.pop();
            }
        }
        // The porch faces the pond. The shadow under the eave is
        // broken up with shorter braids and ripening apricot sprays.
        for(int j=0;j<9;j++){
            d.push(16.094+.797*j,5.426,3.59).lean(.039*sin(t*.041+j));
            wisteria(d,1.103+abs(2.31*sin(.816*j)),j+1,true);
            d.pop();
        }
        for(int j=0;j<6;j++){
            double x=15.4+j*1.35;
            d.push(x,2.314,1.284).lean(.046*sin(t*.048+j*1.34)).yaw(-.291+.468*sin(j*2.44));
            sunflower(d,.634+.173*cos(j*1.713),close);
            d.pop();
        }
        // Brushwork and mullions of the round window above the porch.
        d.push(15,10,-1.226);
        LaneStock.hoop(d,0,0,0,3.09,.237,OXIDE);
        LaneStock.hoop(d,0,0,.035,2.844,.082,GOLD);
        for(int s:new int[]{-1,1}){
            d.box(s*1.16,0,0,.207,5.089,.307,RUSSET);
            d.box(0,s*.92,0,5.384,.217,.291,RUSSET);
            d.box(s*1.16,.91,.223,.367,.37,.129,GOLD);
            d.box(s*1.16,-.91,.223,.367,.37,.129,GOLD);
        }
        d.pop();
        for(int i=0;i<7;i++){
            d.push(7.39+2.523*i,6.375,2.603);
            d.box(0,0,0,.251,.483,.304,COPPER);
            d.box(0,-.181,.062,.316,.186,.322,GOLD);
            d.pop();
        }
        if(close)birds(d,t,night);
    }
    private static void wisteria(FairPaint d,double length,int id,boolean close){
        int steps=(int)ceil(length*(close?1.94:1.26));
        double unit=length/steps;
        for(int i=0;i<steps;i++){
            double u=i/(double)steps;
            double a=2.39996*i+id;
            int k=(i+3*id)%7;
            double y=-(i+.27)*unit;
            double r=.385*(1-u*u)+.116;
            double x=r*.53*cos(a),z=.171*sin(a);
            d.push(x,y,z).lean(.401*sin(a));
            d.box(0,0,0,1.706*r,unit*1.288,1.65*r,VIOLET[k]);
            d.box(-x*.217,.116,.574*r,1.36*r,unit*.914,1.44*r,MAUVE[k]);
            if(close){
                d.box(-1.11*x,-.345*unit,.981*r,.83*r,.371,.844*r,MAUVE[(k+4)%7]);
                if(i%4==0)d.box(.75*r,.241,.28*r,.193,.417,.171,GREEN[k%5]);
            }
            d.pop();
        }
    }
    private static void sunflower(FairPaint d,double r,boolean close){
        d.push(0,0,0).scale(r);
        double y=1.59;
        d.box(0,.441,0,.127,2.463,.127,GREEN[2]);
        d.push(.42,.428,0).lean(.631);
        d.box(0,0,0,.812,.336,.227,GREEN[1]);
        d.pop();
        d.push(-.337,.842,0).lean(-.515);
        d.box(0,0,0,.691,.29,.351,GREEN[3]);
        d.pop();
        d.push(0,y,0).tip(.183);
        for(int i=0;i<12;i++){
            d.push(0,0,0).lean(i*PI/6);
            d.box(0,.642,.132,.319,.621,.19,SEED[i%4]);
            d.pop();
        }
        oval(d,OXIDE,0,0,.169,.562,.562,.281,9);
        if(close)for(int i=0;i<12;i++){
            double u=i*2.39996,l=.098*sqrt(i);
            d.box(l*cos(u),l*sin(u),.457-.137*l,.082,.082,.078,i%2==0?RUSSET:GOLD);
        }
        d.pop();
        d.pop();
    }
    private static void birds(FairPaint d,double t,boolean night){
        for(int i=0;i<6;i++){
            double a=i*1.832+t*(.0131+.00137*i);
            double b=.174*sin(t*.058+i);
            if(night || i<2)d.push(10.58+i*.586,17.007,-4.019).yaw(.32*sin(t*.069+i));
            else d.push(12+16*sin(a),18.34+4.64*cos(a*.92)+b,-5.67+15*cos(a)).yaw(PI*.5+a).lean(-.316);
            double flap=i<2 || night?-1.22:.91*sin(t*.638+i);
            d.box(0,0,0,.23,.257,.536,0xffefcb);
            d.box(0,.179,.167,.219,.231,.209,night?0xd6bca9:0xffefcb);
            d.box(0,.16,.271,.118,.076,.165,GOLD);
            for(int s:new int[]{-1,1}){
                d.push(.092*s,.054,.013).lean(flap*s);
                d.box(.203*s,0,0,.457,.064,.274,0xffefd8);
                d.box(.486*s,0,-.072,.289,.046,.211,0xf2decc);
                d.pop();
            }
            d.pop();
        }
    }
}
