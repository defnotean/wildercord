package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SwanLine;
import dev.wildercord.world.sites.oathhold.CrossingBook;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.SwanCoach.*;
import static dev.wildercord.client.oathhold.SwanIron.*;

/** The lemon sellers and the four ships in relief at the two
 * crossings. Every inlay faces up from the tread of the street. */
final class SwanLanding {
    private SwanLanding(){}
    private static void citrus(FairPaint d,int v,double x,double y,double z,boolean fine){
        d.push(x,y,z).lean(.36*sin(v*312.073)).yaw(v*5.371);
        int yellow=v%2==0?0xffb70c:0xffde17;
        d.box(0,0,0,.325,.37,.363,yellow);
        d.box(0,-.03,0,.375,.233,.387,yellow);
        d.box(0,-.204,0,.176,.084,.166,0xf59413);
        if(fine){
            d.box(0,.18,0,.229,.072,.198,0xffef62);
            d.box(0,.274,0,.059,.208,.064,OXIDE);
            beam(d,v%2==0?0x3c841f:0x68ab23,.269,.066,0,.341,0,.331,.49,.067);
        }
        d.pop();
    }
    static void tree(FairPaint d,int z,boolean near){
        d.box(0,1.759,1.526,3.059,.171,.132,GOLD);
        d.box(0,3.053,1.522,3.126,.138,.199,DARKSEA);
        for(int s:SIDE){
            d.box(1.273*s,2.41,1.539,.1,1.147,.146,GOLD);
            if(near){
                d.box(1.162*s,2.329,1.557,.166,.177,.107,JADE);
                d.box(.995*s,2.538,1.557,.166,.177,.107,JADE);
                d.push(.964*s,2.374,1.549).lean(PI*.25);
                d.box(0,0,0,.279,.291,.106,DARKSEA);
                d.pop();
            }
        }
        d.push(0,2.404,1.62);
        anchor(d,DARKSEA,.659);
        d.pop();
        int count=near?21:9;
        for(int j=0;j<count;j++){
            double a=(j*.3825+z*.0516)*2*PI;
            double x=sin(a),w=cos(a);
            int h=floorMod(j*43+z*71,5);
            double dist=(h==1 || h==3?2.866:h==2?3.039:1.955);
            citrus(d,j+z,x*dist,4.435+h*.981+sin(a*3)*.273,w*dist,near);
        }
        if(near)for(int k:SIDE)for(int s:SIDE){
            rod(d,0x6d3623,.154,0,3.311,0,.758*s,4.535,1.217*k);
            citrus(d,k+z,.847*s,4.028,1.867*k,true);
        }
    }
    static void cart(FairPaint d,int z,boolean near){
        for(int s:SIDE){
            d.push(1.755*s,1.648,1.665);
            d.push(0,0,0).tip(PI/2);
            rim(d,0,.739,.226,.046,EDGE,12);
            rim(d,.136,.688,.062,.053,GOLD,12);
            d.pop();
            for(int k=0;k<5;k++){
                d.push(0,0,0).lean(k*PI/5.);
                d.box(0,0,0,.091,1.362,.178,COPPER);
                d.pop();
            }
            d.box(0,0,.098,.228,.226,.275,GOLD);
            d.pop();
            d.box(1.756*s,2.493,1.641,.148,1.163,.186,RUSSET);
            d.box(1.756*s,2.773,1.647,.211,.209,.222,GOLD);
        }
        for(int k=-2;k<=2;k++){
            int color=k%2==0?SILK:z<0?JADE:0xf07626;
            d.push(k,4.501,.983).tip(.536);
            d.box(0,0,0,.999,.093,2.554,color);
            d.pop();
            d.box(k,3.767,2.114,.984,.31,.121,color);
            d.box(k,3.563,2.114,.799,.131,.098,color);
            d.box(k,3.739,2.19,1,.057,.066,GOLD);
        }
        d.box(0,2.025,1.048,3.818,.108,1.322,OAK);
        d.box(0,2.227,1.532,3.552,.264,.138,COPPER);
        d.box(0,2.347,1.529,3.619,.048,.183,GOLD);
        for(int i=-3;i<=3;i++)for(int j=0;j<2;j++){
            int k=floorMod(i*71+z*11+j,71);
            double x=i*.406-.042*j,w=1.242-.377*j,h=2.279+j*.194;
            if(i<0 && j==1)h+=.724;
            citrus(d,k,x,h,w,near);
        }
        if(near){
            for(int i=-1;i<=1;i++)citrus(d,z-i,.37*i,2.684,1.299,true);
            d.push(.817,2.892,1.369).lean(.091);
            d.box(0,0,0,1.127,.425,.13,OXIDE);
            d.box(0,0,.044,1.062,.361,.137,DARKSEA);
            d.box(0,-.273,0,.063,.534,.076,EDGE);
            for(int j=0;j<3;j++)d.box((j-1)*.251,0,.121,.171,.092,.063,CANDLE);
            d.pop();
        }
    }
    static void pavement(FairPaint d,double r,boolean near){
        d.push(0,0,0).scale(r);
        int n=near?28:15;
        double h=.021/r;
        turn(d,n,OXIDE,h,1.04,h,.824);
        turn(d,n,GOLD,h*1.26,1.014,h*1.26,.966);
        turn(d,n,CANDLE,h*1.3,.891,h*1.3,.845);
        turn(d,n,DARKSEA,h*.893,.849,h*.893,0);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            double a=i%2==0?.941:.623;
            var end=d.pos(0,h*1.783,a);
            var mid=d.pos(0,h*1.779,0);
            var u=d.pos(.121,h*1.69,.196);
            var v=d.pos(-.121,h*1.69,.196);
            d.panel(mid,v,end,mid,i==0?0xff6f34:CANDLE);
            d.panel(mid,end,u,mid,i==0?0xf85524:GOLD);
            if(near)d.box(0,h*1.69,.98,.037,h*.52,.069,SILK);
            d.pop();
        }
        turn(d,near?12:7,GOLD,h*1.78,.197,h*2.04,.091,h*2.04,0);
        d.pop();
    }

    private static final int[] HORIZON={0xca6b24,0x225870,0x6b4792,0x097574};
    private static final int[] CANVAS={0xffeabe,0xb92d26,0x97ccde,0xffc126};
    static void ship(FairPaint d,int which,double t,boolean near){
        d.push(0,0,1.546);
        int sky=HORIZON[which],cloth=CANVAS[which];
        int dir=which%2==0?1:-1;
        d.box(0,0,0,8.863,11.906,.09,DARKSEA);
        for(int i=0;i<12;i++){
            int deep=i<3?0x085073:brighten(sky,(11-i)*8);
            d.box(0,i-5.5,.091,8.691,.987,.119,deep);
        }
        for(int s:SIDE){
            d.box(4.315*s,0,.188,.158,12.031,.169,GOLD);
            d.box(0,5.855*s,.188,8.814,.167,.166,GOLD);
            d.box(4.141*s,0,.193,.079,11.348,.14,CANDLE);
            if(near){
                for(int j:SIDE){
                    d.push(3.926*s,j*5.458,.29);
                    wheel(d,.335,5,false,OXIDE);
                    d.pop();
                }
            }
            for(int j=0;j<3;j++){
                double x=(2.622+.46*j)*s;
                double y=2.983+.389*j+sin(which+j);
                for(int k:SIDE)rod(d,which==0?INK:SILK,.053,x,y,.281,x+k*.221,y+.131,.28);
            }
        }
        d.push(-dir*2.459,3.22,.205).tip(PI/2);
        turn(d,near?18:10,which==1?SNOW:CANDLE,0,1.168,.104,1.147,.117,0);
        d.pop();
        for(int j=0;j<4;j++){
            double w=2.448+j*.299;
            d.box(0,-3.368+j*.416,.488,w*2,.421,.379,j==1?EDGE:j==3?RUSSET:OAK);
            d.box(0,-3.187+j*.415,.714,w*2,.092,.123,j%2==0?COPPER:GOLD);
        }
        for(int s:SIDE){
            rod(d,COPPER,.279,s*2.391,-3.486,.616,s*3.772,-1.588,.616);
            d.box(s*2.833,-1.792,.621,1.213,.566,.433,DARKSEA);
            d.box(s*2.833,-1.481,.621,1.31,.128,.567,GOLD);
        }
        for(int i=-4;i<=4;i++){
            d.box(.617*i,-2.521,.741,.324,.274,.158,GOLD);
            d.box(.617*i,-2.52,.814,.214,.174,.117,INK);
        }
        int rigs=which==0?3:which==2?1:2;
        for(int j=0;j<rigs;j++){
            double x=(j-(rigs-1)*.5)*(rigs==3?2.091:3.086);
            double h=rigs==1?4.32:3.73+.71*sin(j*2+which);
            int sails=which==3?4:which==2?2:3;
            d.box(x,(h-1.916)*.5,.39,.166,h+2.299,.163,EDGE);
            for(int k:SIDE)d.line(x+k*1.296,-1.969,.336,x,h,.336,.031,SILK);
            d.box(x+dir*.505,h,.52,1.207,.35,.162,which==0?0xce3524:0xffcc3b);
            d.box(x+dir*1.015,h-.151,.526,.651,.24,.145,which==0?0xb62224:0xe78119);
            for(int k=0;k<sails;k++){
                double w=(rigs==3?1.861:rigs==1?4.319:2.782)*(1-.36*k/sails);
                double rise=(h+1.062)/sails;
                double y=-1.383+rise*k;
                d.box(x,y+rise,.493,w+.413,.108,.134,OXIDE);
                int shade=(k+which)%2==0?cloth:SILK;
                for(int a=0;a<5;a++){
                    double m=(a-2)*.199*w;
                    double curve=1-abs(.42*(a-2));
                    d.box(x+m+dir*.092,y+rise*.507-curve*.099,.541+.237*curve,
                        w*.205,rise*.881,.236,brighten(shade,(int)(curve*39)));
                    if(near)d.box(x+m+dir*.092,y+rise*.145-curve*.099,.703+.237*curve,w*.207,.068,.073,COPPER);
                }
            }
        }
        for(int j=0;j<(near?4:2);j++)for(int k=0;k<10;k++){
            double x=-4.021+.802*k,y=-4.966+.55*j;
            double r=.244*sin(2.64*k+j+which),a=.244*sin(2.64*(k+1)+j+which);
            beam(d,j==3 || j==1?PALE:0x2988a2,.174,.341,x,y+r,.753,x+.799,y+a,.76);
            if(near)rod(d,j%2==0?SILK:0x96e9e1,.071,x,y+r+.165,.878,x+.783,y+a+.184,.878);
        }
        d.pop();
    }
}
