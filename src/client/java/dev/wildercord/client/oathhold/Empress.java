package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SevenStreets;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;


/** The caravan's lead elephant. The four gilded anklets line up
 * with the roof plinths. Her trunk takes a long breath independent
 * of the swaying ears, the weight of the cloth and the bell ropes. */
final class Empress {
    private Empress(){}
    private static final int[] BOTH={-1,1};
    private static final int GREY=0xb29d96,EAR=0x806677,SAND=0xd6c0ac,
        ASH=0x917f85,TOOTH=0xfff5de,EYE=0x251331,RUBY=0xba0b36,SCARLET=0xfc2143,
        HEM=0x69102f,TEAL=0x158691,BEAD=0x46ffed;

    static void draw(FairPaint d,double t,boolean near,boolean dark,int portions){
        double breath=.204*sin(.039*t);
        for(int s:BOTH)for(int j:BOTH){
            d.push(s*7,17,4*j);
            turn(d,12,ASH,0,.01,.039,2.457,.59,2.557,1.29,2.376,1.9,2.117);
            turn(d,12,GREY,1.86,2.121,3.089,2.112,4.941,2.359,6.73,2.329,10.127,3.35);
            for(int i=-3;i<=3;i++){
                d.push(0,0,0).yaw(i*.667+(s>0?.841:-.841));
                oval(d,TOOTH,0,.549,2.438,.535,.487,.166,7);
                d.pop();
            }
            rim(d,2.285,2.295,.863,.131,GOLD,14);
            for(int i=0;i<12;i++){
                d.push(0,2.285,0).yaw(i*PI/6);
                d.push(0,0,2.337).lean(PI*.25);
                d.box(0,0,0,.494,.494,.071,i%2==0?RUBY:TEAL);
                d.box(0,0,.04,.222,.22,.092,CANDLE);
                d.pop();d.pop();
            }
            d.pop();
        }
        d.push(0,28.38+breath,0);
        oval(d,GREY,1.66,0,0,11.368,7.618,6.595,22);
        oval(d,GREY,-5.351,.23,.237,6.911,6.208,5.518,18);
        for(int s:BOTH)mantle(d,t,s,near);
        howdah(d,t,near,dark);
        head(d,t,near);
        for(int j=0;j<9;j++){
            double u=j/8.;
            double z=1.32*sin(1.9*u+.055*t)*u;
            d.box(12.48+u*2.06,-.201-j*.934,z,.444,1.235,.529,ASH);
            if(j==8)tassel(d,RUBY,14.536,-7.812,z,3.86,.124*cos(.057*t));
        }
        d.pop();
        if(near)balance(d,t,portions);
    }

    private static void mantle(FairPaint d,double t,int s,boolean near){
        // The long edge rises over the hip and the shoulder. Each
        // cut panel has its own border, fringe and pendant.
        for(int j=0;j<21;j++){
            double u=(j-10)*.1;
            double x=2.197+9.136*u;
            double v=sqrt(1-.693*u*u);
            double hem=-5.263+4.793*u*u+.219*cos(j*1.886);
            double till=6.922*v;
            double fall=hem+sin(t*.047+.953*u)*.123;
            d.push(x,0,0);
            int dye=j==0 || j==20?GOLD:j%3==1?0xc31337:RUBY;
            d.box(0,(fall+till)/2,s*6.704*v,1.102,till-fall,.491,dye);
            d.box(0,7.224*v,s*2.065*v,1.116,1.441,5.21*v,dye);
            d.push(0,6.516*v,5.584*s*v).tip(.519*s);
            d.box(0,0,0,1.109,1.182,3.382*v,dye);
            d.pop();
            double z=(6.704*v+.268)*s;
            for(int i=0;i<3;i++)
                d.box(0,fall+.356+i*.382,z,1.076,.263,.188,i==0?GOLD:i==1?HEM:CANDLE);
            if(j%2==0){
                d.push(0,fall+1.861,z).lean(PI/4);
                d.box(0,0,0,1.126,1.126,.322,GOLD);
                d.box(0,0,.201*s,.819,.819,.182,HEM);
                d.box(0,0,.333*s,.331,.331,.192,CANDLE);
                d.pop();
                tassel(d,j%4==0?SCARLET:0xff9b1a,0,fall+.24,z,2.71+.291*cos(j),.172*sin(t*.062+j*.469));
            }
            d.pop();
        }
        for(int j=-1;j<=1;j++){
            double x=2.1+5.226*j;
            d.push(x,1.083+j*j*1.31,s*(7.213-.704*j*j)).yaw(j*s*.423+(s<0?PI:0));
            double scale=j==0?2.929:1.773;
            d.push(0,0,.283).scale(scale);
            for(int k=0;k<8;k++){
                d.push(0,0,.13).lean(k*PI/4);
                d.box(0,.583,0,.156,.641,.105,CANDLE);
                d.push(0,.536,.064).lean(PI*.25);
                d.box(0,0,0,.276,.276,.074,GOLD);
                d.box(0,0,.062,.168,.168,.07,k%2==0?TEAL:HEM);
                d.pop();d.pop();
            }
            sun(d,.481,12);
            d.pop();d.pop();
        }
        for(int i=0;i<=10;i++){
            double q=i*.1;
            double x=-11.339+5.466*q;
            double y=-2.731-2.591*sin(q*PI)+2.605*q;
            double z=s*(3.46+q*2.221);
            oval(d,i%2==0?GOLD:CANDLE,x,y,z,.431,.456,.431,8);
            if(i==4)tassel(d,RUBY,x,y,z,3.61,.138*sin(t*.06));
        }
    }

    private static void howdah(FairPaint d,double t,boolean near,boolean dark){
        d.push(2.283,7.34,0).yaw(PI/8);
        turn(d,8,HEM,-.464,.01,-.174,5.28,.839,5.758,1.344,5.269);
        turn(d,8,COPPER,1.317,5.28,1.781,5.728,2.383,5.182);
        turn(d,8,OXIDE,2.348,5.19,7.731,5.163);
        for(int j=0;j<8;j++){
            d.push(0,0,0).yaw(j*PI/4);
            d.box(0,5.23,5.136,.631,6.512,.649,GOLD);
            for(int i=0;i<3;i++)d.box(0,3.479+1.737*i,5.258,.786,.333,.814,CANDLE);
            d.push(0,0,0).yaw(PI/8);
            if(dark)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            d.box(0,4.79,4.907,3.394,4.857,.214,0xe47122);
            for(int i=-1;i<=1;i++){
                d.box(i*.888,4.934,5.069,.763,3.797,.178,CANDLE);
                d.box(i*.888,4.684,5.179,.608,2.706,.086,0xffb52b);
            }
            d.stallLight(dark);
            if(near)sunWindow(d);
            d.pop();
            tassel(d,RUBY,0,7.316,6.634,2.669,.13*sin(t*.059+j));
            d.pop();
        }
        turn(d,8,GOLD,7.351,4.998,7.622,6.793,8.153,6.613,8.692,5.491);
        turn(d,16,RUBY,8.65,5.473,9.79,4.982,10.584,3.873,11.315,2.105,11.549,1.072);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            bend(d,GOLD,.242,0,8.704,5.533,0,9.89,5.016,0,10.69,3.982,0,11.494,2.211,0,11.793,0);
            d.pop();
        }
        turn(d,12,GOLD,11.517,1.063,12,.872,12.414,1.181,12.764,.839,14.322,0);
        d.pop();
    }

    private static void sunWindow(FairPaint d){
        d.push(0,5.261,5.308).lean(.785);
        d.box(0,0,0,1.391,1.391,.131,GOLD);
        d.box(0,0,.095,.822,.822,.132,RUBY);
        d.box(0,0,.163,.456,.456,.214,CANDLE);
        d.pop();
    }

    private static void head(FairPaint d,double t,boolean near){
        d.push(-9.521,1.821,.898).yaw(.244+.051*sin(t*.039)).lean(.032*cos(t*.037));
        oval(d,GREY,0,0,0,5.687,5.387,5.269,20);
        oval(d,ASH,-.392,-2,0,4.537,3.998,4.17,18);
        for(int s:BOTH){
            d.push(1.091,.673,s*4.617).yaw(-s*(.47+.215*sin(t*.057+s))).lean(-.158);
            oval(d,ASH,1.988,0,0,3.831,4.644,1.1,14);
            oval(d,EAR,1.557,-.138,.496*s,3.161,3.968,.89,12);
            oval(d,GREY,1.877,-.273,.682*s,2.632,3.595,.796,14);
            for(int i=0;i<4;i++)
                rod(d,SAND,.105,.741,-2.214+i*.438,1.384*s,2.373,-2.386+i*.435,1.462*s);
            rim(d,-3.512,.249,.174,.062,CANDLE,8);
            tassel(d,RUBY,1.521,-3.731,.391*s,3.219,.141*sin(t*.071));
            d.pop();
            d.push(-3.02,.21,4.369*s).yaw(-s*.562);
            double close=span(t%141,34,37,38,41);
            d.push(0,0,0).scale(1,1-.857*close,1);
            oval(d,SAND,.034,.162,0,1.322,.917,.24,12);
            oval(d,EYE,-.196,.04,.211*s,.906,.748,.32,14);
            oval(d,COPPER,-.321,-.121,.463*s,.56,.456,.14,10);
            oval(d,EYE,-.329,.094,.57*s,.495,.456,.131,10);
            d.box(-.658,.303,.711*s,.293,.31,.146,TOOTH);
            d.box(-.1,-.114,.707*s,.136,.13,.076,CANDLE);
            d.pop();
            bend(d,EAR,.214,-1.498,.674,.146*s,-.531,1.243,.148*s,.418,1.112,.145*s,1.413,.634,.231*s);
            bend(d,EAR,.161,-1.341,-.851,.081*s,-.472,-1.012,.116*s,.767,-.756,.197*s);
            d.pop();
            for(int i=0;i<8;i++){
                double a=PI*.5*i/7;
                oval(d,i%2==0?GOLD:CANDLE,.108,5.114*cos(a)+.224,(5.346*sin(a))*s,.416,.432,.371,7);
            }
            tusk(d,s);
        }
        d.push(0,3.748,0).lean(-.178);
        turn(d,16,HEM,-.361,4.692,.201,4.727,.309,4.291);
        turn(d,16,RUBY,.291,4.346,1.227,3.312,1.791,1.923,1.949,.561);
        rim(d,.264,4.589,.382,.142,GOLD,16);
        turn(d,12,GOLD,1.91,.967,2.382,.67,2.774,.879,3.749,.074);
        d.pop();
        d.push(-4.656,2.668,0).yaw(-PI/2).tip(-.4);
        d.push(0,0,0).lean(PI/4);
        d.box(0,0,0,3.071,3.071,.341,GOLD);
        d.box(0,0,.182,2.789,2.789,.255,RUBY);
        d.pop();
        d.push(0,0,.347);
        sun(d,1.569,10);
        oval(d,TEAL,0,0,.258,.59,.596,.346,10);
        d.pop();d.pop();
        trunk(d,t,near);
        d.pop();
    }

    private static void tusk(FairPaint d,int s){
        d.push(-3.386,-2.133,s*2.364).yaw(.21*s);
        for(int i=0;i<13;i++){
            double a=-.478+i*.128,n=(i+1)/13.;
            double r=.834*(1-pow(n,1.61))+.028;
            d.push(-i*.691,.054*i*(i-9),s*.148*i).lean(1.571-a);
            turn(d,10,i<3?GOLD:TOOTH,-.584,r+.151,.586,r);
            if(i==1)rim(d,0,r+.206,.471,.101,CANDLE,10);
            d.pop();
        }
        d.pop();
    }
    private static void trunk(FairPaint d,double t,boolean near){
        // Articulated from a continuous centre line. Each joint shares
        // its end ring with the next even as the tip uncurls.
        int n=near?34:21;
        double open=sin(t*.036);
        for(int i=0;i<n;i++){
            double f=(double)i/n;
            double a=PI*(.641-1.317*f)+.203*open*f*f;
            double b=PI*(.641-1.317*(f+1./n))+.203*open*pow(f+1./n,2);
            double x=-5.58-5.166*cos(a),y=3.445-5.143*sin(a);
            double u=-5.58-5.166*cos(b),v=3.445-5.143*sin(b);
            double g=.46*sin(t*.039+2.6*f)*f;
            double r=1.097+1.177*pow(1-f,2.29);
            d.push((x+u)/2,(y+v)/2,g).lean(atan2(x-u,v-y));
            double q=hypot(x-u,y-v)*.5;
            turn(d,12,i%2==0?GREY:0xb39b97,-q-r*.281,r*.987,q+r*.218,r);
            if(near && i%2==0)rim(d,0,r+.014,.109,.032,ASH,12);
            if(i+1==n){
                turn(d,12,SAND,q,.974,q+.243,1.233,q+.587,1.286,q+.723,.784);
                turn(d,12,EAR,q+.721,.784,q+.755,.01);
                for(int s:BOTH)d.box(.367*s,q+.78,0,.323,.112,.721,EYE);
            }
            d.pop();
        }
    }

    private static void balance(FairPaint d,double t,int bits){
        double tilt=(bits&SevenStreets.SCALE)==0?.106*sin(.032*t):.034*(7-SevenStreets.weight(bits));
        d.push(0,6.174,-.083).lean(tilt);
        d.box(0,0,0,8.17,.181,.231,GOLD);
        for(int s:BOTH){
            d.push(3.734*s,0,0).lean(-tilt);
            for(int i=0;i<3;i++){
                double a=PI*2*i/3;
                d.line(0,0,0,cos(a)*1.137,-2.821,sin(a)*1.137,.041,GOLD);
            }
            turn(d,12,GOLD,-3.641,0,-3.323,.828,-2.82,1.172,-2.784,.781);
            if(s>0){
                turn(d,12,SCARLET,-2.818,1,-2.197,.039);
                int placed=0;
                for(int i=0;i<3;i++)for(int j=0;j<SevenStreets.portions(bits,i);j++){
                    double a=(placed++)*1.571+.611;
                    d.push(cos(a)*.568,-2.309,sin(a)*.568).yaw(a);
                    if(i==0)oval(d,0xff9912,0,0,0,.393,.397,.381,9);
                    if(i==1)for(int k=-1;k<=1;k++)rod(d,0x8f3123,.137,k*.163,-.17,0,k*.18,.778,.222);
                    if(i==2)turn(d,8,GOLD,-.245,0,-.239,.362,.155,.398,.319,.222,.431,.276,.433,0);
                    d.pop();
                }
            }else for(int i=0;i<6;i++){
                double a=PI*2*i/6;
                oval(d,0xff7618,cos(a)*.638,-2.816,sin(a)*.638,.411,.413,.382,8);
            }
            d.pop();
        }
        d.pop();
        d.push(0,6.20,-.177);
        sun(d,1.03,9);
        d.pop();
    }
}
