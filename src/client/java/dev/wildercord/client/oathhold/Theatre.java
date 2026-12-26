package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Marionettes.*;

/** Two mechanical sets on the same type of frame. Everyone gets an
 * ending. A bell during the lamp cue changes the blocking of both
 * players, the light in the windows and the scenery behind them. */
final class Theatre {
    private Theatre(){}
    private static final int PINK=0xf04c4a,RUBY=0xbc2238,RED=0x731735,BLACK=0x430e29,VELVET=0x184354;
    private static final int BLUE=0x245388,SPRAY=0x8fe4e3;
    static void show(FairPaint d,boolean boat,double t,double answer){
        double open=span(t,0,44,461,510);
        double held=span(t,173,202,315,346);
        double glad=answer<0?0:step(answer,0,21);
        double visit=span(t,57,152,394,484);
        double bow=span(t,409,429,435,458);
        double run=sin(.264*t)*span(t,58,84,155,172);
        double x=-5.217+visit*1.873+glad*.533;
        double y=3.775+.053*sin(t*.116)+.237*abs(run)+.31*max(0,sin(t*.154))*glad;
        backdrop(d,boat,t,glad);
        if(boat){
            double glide=step(t,297,401)*glad;
            double a=5.126-1.814*visit-glide*1.793;
            double h=.192*sin(t*.097+.831);
            waves(d,t,3.094,4.012,.433,0x315580,0x70acbb);
            d.push(a,3.241+h,4.543).lean(.047*cos(t*.097));
            boat(d);
            d.push(0,.353,-.232).lean(.089*sin(t*.097)-.063).tip(.23*bow);
            ferryman(d,t,glad,bow);
            d.pop();d.pop();
            d.push(x,y-.615,4.622).lean(.046*sin(t*.103));
            tub(d);
            d.pop();
        }else{
            d.box(-4.51,3.38,4.311,7.184,.751,1.113,0xc17557);
            d.box(-4.52,3.737,4.381,7.19,.101,1.136,MILK);
            d.box(-4.52,3.621,4.971,7.19,.124,.089,0xf8be83);
            for(int i=0;i<5;i++)d.box(-1.539-i*1.437,3.242,4.947,.39,.493,.228,0x894447);
            double rise=step(t,289,384)*glad;
            d.push(4.929-1.65*visit-rise*2.019,2.446+.145*sin(t*.139)+1.744*rise,4.264)
                .lean(.089*sin(t*.132)+.41*(1-rise));
            brother(d,t,glad,bow);
            d.pop();
            for(int i=0;i<3;i++)d.box(-.387+i*.82,3.572-i*.322,4.624,.867,.387,.637,0xffcc87);
        }
        d.push(x,y,4.255).lean(-run*.093-.061*(1-held)+.082*glad);
        keeper(d,boat,t,glad,held,bow);
        d.pop();

        waves(d,-t*.75,5.46,3.406,.521,0x117d95,SPRAY);
        waves(d,t*.71,5.938,3.158,.378,0x1a497d,0x62b2cb);
        valance(d,boat,t,open);
        woodcuts(d,boat,t);
    }

    private static void boat(FairPaint d){
        d.box(0,.38,0,5.327,.552,1.078,0x6f362c);
        d.box(0,.727,.582,5.674,.611,.166,0xaa5935);
        d.box(0,.497,.68,5.34,.126,.072,0x643333);
        d.box(0,1.001,.662,5.88,.143,.143,HONEY);
        for(int s:BOTH){
            d.box(s*2.621,1.117,.531,.649,.352,.35,0xc5753f);
            d.box(s*2.874,1.313,.542,.435,.217,.421,HONEY);
            d.box(s*3.051,1.488,.54,.211,.28,.258,LIGHT);
            for(int i=0;i<=2;i++)d.box(s*(.52+i*.82),.751,.683,.121,.121,.091,HONEY);
        }
        star(d,0,.779,.787,.266,LIGHT);
    }

    private static void tub(FairPaint d){
        for(int i=-3;i<=3;i++){
            d.box(i*.354,.357,.623,.35,.832,.336,i%2==0?0xbb6241:0x88462e);
        }
        d.box(0,.688,.797,2.53,.146,.073,HONEY);
        d.box(0,.193,.797,2.519,.146,.073,GOLD);
        for(int s:BOTH)d.box(s*1.215,.504,.473,.194,.923,1.39,0x602831);
    }

    private static void waves(FairPaint d,double t,double z,double height,double length,int blue,int froth){
        for(int i=-21;i<=21;i++){
            double a=i*.582+t*.085;
            double y=height+length*(.5+.5*sin(a))+.083*cos(2*a+.673);
            double x=i*.408;
            d.box(x,(y+3)*.5,z,.412,max(.01,y-3),.081,blue);
            d.box(x,y,z,.415,.131,.091,cos(a)>.665?MILK:froth);
            if(sin(a)>.91){
                d.box(x+.257,y+.144,z,.451,.161,.083,MILK);
                d.box(x+.547,y+.224,z,.168,.116,.083,0xfffbe9);
            }
        }
    }

    private static void tower(FairPaint d,double shake){
        d.box(0,1.392,0,2.41,2.79,.14,0xcd8e6a);
        d.box(0,2.809,0,2.79,.184,.229,0xffde97);
        for(int s:BOTH)d.box(s*1.047,3.443,0,.32,1.374,.268,0xffedcd);
        for(int i=0;i<4;i++)d.box(0,4.121+i*.202,0,2.926-i*.74,.211,.199,i==0?HONEY:0x914453);
        d.box(0,4.989,0,.187,.419,.219,HONEY);
        d.push(0,4.091,.12).lean(shake);
        d.box(0,-.332,0,.159,.682,.121,GOLD);
        d.box(0,-.684,0,.651,.591,.18,HONEY);
        d.box(0,-.851,0,.832,.371,.21,HONEY);
        d.box(0,-1.035,0,1,.144,.239,LIGHT);
        d.box(0,-1.238,0,.187,.206,.201,GOLD);
        d.pop();
        for(int i=0;i<4;i++){
            d.box(-.597+i%2*.93,.693+i*.521,.096,.592,.139,.119,0xb06754);
            d.box(.217-i%2*.68,.481+i*.521,.096,.436,.154,.121,0xe7ad79);
        }
    }

    private static void backdrop(FairPaint d,boolean boat,double t,double glad){
        int light=glad>.22?LIGHT:0xcb965b;
        d.box(0,6.452,1.611,17.862,6.911,.189,0x102343);
        d.box(0,5.231,1.721,17.864,3.826,.118,0x193459);
        d.box(0,4.517,1.832,17.864,3.81,.118,0x385681);
        for(int i=0;i<17;i++){
            int x=i-8;
            double h=3.441+floorMod(i*7,5)*.334;
            d.box(x,(3+h)*.5,2.03,1.05,h-3,.22,i%2==0?0x87718a:0x736586);
            d.box(x,h+.076,2.034,1.08,.15,.273,0xffce99);
            d.box(x,h+.27,2.014,.728,.24,.258,0x944853);
            d.box(x,h+.468,2.039,.419,.2,.213,PINK);
            d.box(x-.241,h-.24,2.151,.177,.307,.051,light);
            d.box(x+.241,h-.24,2.151,.177,.307,.051,light);
            if(i%3==1)d.box(x+.32,h+.631,2.075,.143,.741,.126,0xdf966e);
        }
        for(int i=0;i<13;i++){
            double x=i*1.18-7.08,y=6.541+floorMod(i*23,13)*.181;
            double size=(i%3==0?.239:.116)+.049*sin(.093*t+i);
            star(d,x,y,2.201,size,i%3==0?LIGHT:0xf3a061);
            if(i%3==0)d.line(x,y+size,2.204,x,9.941,2.204,.008,0x967171);
        }
        if(!boat){
            d.push(.131,5.36,2.238);
            for(int i=-7;i<=7;i++){
                double top=sqrt(64-i*i)*.246;
                d.box(i*.246,0,0,.248,top*2,.09,i%3==0?HONEY:0xcf723d);
                if(glad>.36)d.box(i*.246,.163,.062,.25,top*1.55,.095,0xffdc87);
            }
            d.pop();
        }
        d.push(-6.147,3.195,2.551).scale(boat?.947:1.107);
        tower(d,glad*.741*sin(t*.211));
        d.pop();
    }

    static void star(FairPaint d,double x,double y,double z,double r,int color){
        d.box(x,y,z,r*.322,r*2,.09,color);
        d.box(x,y,z,r*1.556,r*.352,.098,color);
        d.box(x,y,z,r*.703,r*.798,.118,brighten(color,75));
    }

    private static void valance(FairPaint d,boolean boat,double t,double open){
        int dark=boat?BLACK:0x121936, shadow=boat?RED:0x18365d;
        int color=boat?RUBY:0x187d8b,lit=boat?PINK:0x42b4ae;
        for(int s:BOTH){
            for(int i=0;i<13;i++){
                double f=i/12.;
                double left=(7.491+sin(f*PI)*.614)*open;
                double x=left+(8.867-left)*f;
                double w=(8.892-left)/12+.091;
                double y=3.174+.115*sin(i*1.147+t*.066);
                double z=6.704+(i%2==0?.139:0);
                d.box(x*s,(y+10.236)*.5,z,w,10.236-y,.099,i%2==0?color:shadow);
                if(i%2==0)d.box((x-w*.25)*s,(y+10.239)*.5,z+.066,w*.187,10.239-y,.053,lit);
                d.box(x*s,y,z,w,.189,.126,i%2==0?HONEY:GOLD);
                if(i==0)d.box((x-w*.5)*s,(y+10.238)*.5,z+.154,.124,10.25-y,.119,HONEY);
            }
            for(int i=0;i<8;i++){
                double x=7.672+i*.16,y=6.226+i*.13;
                d.box(x*s,y,7.041,.224,.411,.26,i%2==0?LIGHT:HONEY);
            }
            d.box(7.979*s,6.219,7.246,.483,.357,.258,HONEY);
            d.line(7.984*s,6.127,7.251,8.109*s,5.579,7.295,.044,LIGHT);
            d.box(s*8.109,5.439,7.292,.287,.323,.262,HONEY);
            for(int i=-2;i<=2;i++){
                d.box(s*(8.119+i*.094),5.038,7.283,.094,.666+cos(i)*.129,.103,i%2==0?GOLD:HONEY);
            }
        }
        for(int i=-40;i<=40;i++){
            double x=i*.221;
            double sag=.573*(.5+.5*cos(x*PI*.594));
            double y=9.313-sag-.757*max(0,abs(x)-5.881);
            double z=7.042+.072*cos(x*6);
            d.box(x,(y+11)*.5,z,.229,11-y,.101,i%5==0?color:i%3==0?dark:shadow);
            d.box(x,y+.233,z+.063,.228,.327,.071,lit);
            d.box(x,y+.171,z+.109,.228,.263,.062,color);
            d.box(x,y,z+.124,.224,.103,.089,i%4==0?LIGHT:HONEY);
            if(i%5==0)d.box(x,y-.142,z+.133,.108,.199,.093,HONEY);
        }
    }

    /** Golden springs of leaves over the arch, two ascending sprays
     * and a cut-out moon. A different crest over the tower play. */
    private static void woodcuts(FairPaint d,boolean boat,double t){
        int panel=boat?VELVET:0x5f2038;
        d.box(0,11.628,8.583,18.513,1.133,.241,0x603638);
        d.box(0,11.459,8.772,18.437,.183,.141,HONEY);
        d.box(0,11.192,8.811,18.437,.074,.169,GOLD);
        d.box(0,12.782,8.673,17.64,1.832,.291,panel);
        for(int s:BOTH){
            d.box(9.971*s,7.135,7.652,2.282,7.67,.285,panel);
            for(double x:new double[]{8.829,11.117}){
                d.box(x*s,7.156,7.714,.131,7.734,.213,0x945023);
                d.box((x-.069)*s,7.156,7.774,.076,7.711,.188,HONEY);
            }
            star(d,9.971*s,3.955,7.925,.441,HONEY);
            d.push(9.985*s,4.584,7.95);
            branch(d,s,6.01);
            d.pop();
            d.push(s*7.516,12.823,8.962).lean(s*1.406).scale(.893);
            branch(d,-s,5.149);
            d.pop();
            d.box(s*8.876,12.859,8.858,.22,2.688,.236,GOLD);
            star(d,8.817*s,13.673,9.031,.488,LIGHT);
            for(int i=0;i<=7;i++){
                d.box(s*(8.514-i),13.684+max(0,i-4)*.538,8.718,1.062,.193,.23,GOLD);
                d.box(s*(8.514-i),13.849+max(0,i-4)*.538,8.718,1.043,.149,.225,HONEY);
                if(i>4)d.box(s*(8.514-i),13.44+(i-4)*.52,8.691,1.065,.544,.256,panel);
            }
        }
        d.box(0,13.619,8.72,3.04,3.448,.285,panel);
        d.box(0,15.397,8.735,2.947,.178,.28,HONEY);
        for(int i=-9;i<=9;i++){
            double y=i*.146;
            double r=sqrt(100-i*i)*.143;
            double edge=boat && abs(i-2)<9?min(r,.457-sqrt(81-(i-2)*(i-2))*.149):r;
            if(edge>-r)d.box((edge-r)/2,13.626+y,8.939,r+edge,.156,.116,i<0?HONEY:LIGHT);
        }
        if(!boat)star(d,0,13.621,9.075,1.099,GOLD);
        for(int s:BOTH){
            star(d,2.148*s,13.445,8.984,.558+.037*sin(t*.151),LIGHT);
            star(d,2.674*s,12.524,8.983,.207,HONEY);
            star(d,1.486*s,12.227,8.991,.238,GOLD);
        }
        if(boat)star(d,.636,13.806,9.072,.392,HONEY);
    }

    private static void branch(FairPaint d,int side,double length){
        for(int i=0;i<24;i++){
            double x=side*.317*sin(i*.344+.314);
            double y=i*length/24;
            d.box(x,y,0,.183,length/21,.128,i%3==0?HONEY:GOLD);
            if(i%3==2){
                int turn=i%2==0?side:-side;
                d.push(x,y,0).lean(-.713*turn);
                d.box(0,.318,0,.207,.724,.177,0xd77e36);
                d.box(-.054,.266,.081,.125,.473,.069,HONEY);
                d.box(0,.721,0,.139,.246,.138,HONEY);
                d.pop();
            }
        }
    }
}
