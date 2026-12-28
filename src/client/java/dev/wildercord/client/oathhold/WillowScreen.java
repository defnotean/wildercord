package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Four little shadow stages. The second river hangs above the poleman.
 * The film is cut out of planes at different depths, in front of the lit
 * blocks. Plane coordinates run left to right and bottom to top. */
final class WillowScreen {
    private WillowScreen(){}
    private static final int INK=0x271635,SHADE=0x533054,PLUM=0x321636,
        WINE=0x711332,RED=0xc92530,CINNABAR=0xf74028,RAIL=0x411526,
        INDIGO=0x392362,MULBERRY=0x754579,SILK=0xffe4a5;
    static void slip(FairPaint d,int c,double z,double x,double y,double w,double h,double a){
        d.push(x,y,z).lean(a).tip(PI/2);
        d.patch(0,0,0,w,h,c);d.pop();
    }
    static void cut(FairPaint d,int c,double z,double x,double y,double u,double v,double w,double h,double i,double j){
        d.panel(d.pos(x,y,z),d.pos(u,v,z),d.pos(w,h,z),d.pos(i,j,z),c);
    }
    static void disc(FairPaint d,int c,double x,double y,double z,double r,int n){
        var base=d.pos(x,y,z);var edge=d.pos(x+r,y,z);
        for(int i=1;i<=n;i++){
            var next=d.pos(x+r*cos(2*PI*i/n),y+r*sin(2*PI*i/n),z);
            d.panel(base,edge,next,base,c);
            edge=next;
        }
    }

    static void show(FairPaint d,int scene,double t,int k){
        show(d,scene,t,k,null);
    }
    static void show(FairPaint d,int scene,double t,int k,GuestShadow.Pose guest){
        glow(d);
        d.push(0,3.382,-1.448);
        d.box(0,0,0,6.87,4.426,.119,RAIL);
        int n=k>0?8:3;
        for(int i=0;i<n;i++){
            double y=(i+.5)*3.83/n;
            slip(d,tone(SILK,239+(int)(16*sin(y*.821))),.069,0,y-1.915,6.261,3.851/n,0);
        }
        double phase=t*.02617994;
        double reach=guest!=null && scene==1?guest.raised():0;
        double moon=reach==0?1.693:1.693+reach*(GuestShadow.bodyX(guest,scene)-.311-1.693);
        double sky=1.02+.12*sin(phase)-.073*reach;
        disc(d,0xffb252,moon,sky,.08,.622-.183*reach,18);
        disc(d,0xfffbce,moon,sky,.084,.553-.183*reach,22);
        if(k>0){
            // Clouds drawn in two cuts. A slight double border shows
            // which way the wind blows even in still pictures.
            for(int i=0;i<3;i++){
                double x=i==0?1.95:i==1?-.13:1.34,y=i==0?.697:i==1?1.31:1.169;
                x+=.143*sin(.015*t+i);
                slip(d,0xf6ab53,.088,x,y,1.376,.041,0);
                slip(d,0xf6ab53,.09,x+.1,y+.086,.784,.074,0);
            }
            willow(d,t);
        }
        double roll=.048*sin(phase*3);
        if(scene==1)waves(d,phase*.44,1.53,-1,0x4b3983,k);
        double a=sin(phase+.75*scene);
        if(scene==1 || scene==2)carp(d,-.81+.583*a,.829+roll*3,.113,-.24-.046*a,k);
        if(scene==3){
            slip(d,PLUM,.109,2.171,-.32,.072,2.623,0);
            slip(d,PLUM,.109,1.538,-.33,.073,2.524,0);
            slip(d,PLUM,.111,1.893,.298,1.037,.496,0);
            cut(d,SHADE,.116,1.08,.516,2.683,.516,2.106,.883,1.58,.883);
            for(int j=0;j<3;j++)slip(d,0xff9e3e,.119,1.613+.263*j,.298,.147,.292,0);
            disc(d,CANDLE,1.318,.136,.122,.139,10);
            slip(d,PLUM,.122,1.318,.35,.018,.372,0);
        }
        double ferry=(scene==3?-.728:scene==2?.42:-.154)+.456*a;
        if(guest!=null)ferry=switch(scene){
            case 0,1->-1.148+.198*a;
            case 2->-1.64+1.51*guest.tow();
            default->-.891+.139*a;
        };
        d.push(ferry,-.882+roll,.128).lean(.034*cos(phase*3+1));
        if(guest!=null)d.scale(.794,.942,.472);
        boat(d,phase,scene,guest);
        d.pop();
        if(guest!=null)GuestShadow.draw(d,scene,t,guest,ferry);
        waves(d,phase,-1.214,1,INDIGO,k);
        frame(d,t,k);
        d.pop();
    }
    private static void willow(FairPaint d,double t){
        cut(d,PLUM,.101,-3.136,1.12,-1.482,1.784,-1.301,1.938,-3.136,1.938);
        for(int j=0;j<7;j++){
            double h=j==0?1.806:j==4?1.463:.868+.481*cos(j*2.242);
            double x=-2.931+j*.296,y=1.368+j*.084;
            d.push(x,y,.102).lean(-.192+.132*sin(t*.044+j*.311));
            slip(d,PLUM,.001,0,-.5*h,.027,h,0);
            for(int i=1;i<=5;i++){
                double q=i*.185*h;
                int s=(i+j)%2==0?1:-1;
                slip(d,PLUM,.004,s*.069,-q,.076,.223,.601*s);
            }
            d.pop();
        }
    }
    private static void waves(FairPaint d,double phase,double y,int sign,int ink,int k){
        int m=k==2?46:k==1?31:17;
        for(int j=0;j<(k==0?2:4);j++){
            int c=j==0?ink:j==1?SILK:j==2?MULBERRY:PLUM;
            double v=y-j*sign*(j==2?.129:.119),z=.184+j*.003;
            for(int i=0;i<m;i++){
                double a=-3.166+i*6.332/m,b=-3.166+(i+1)*6.332/m;
                double left=v+sign*(.166*cos(3.715*a-phase+j*.096)+.047*sin(phase*1.1+a));
                double right=v+sign*(.166*cos(3.715*b-phase+j*.096)+.047*sin(phase*1.1+b));
                if(sign>0)cut(d,c,z,a,-1.953,b,-1.953,b,right,a,left);
                else cut(d,c,z,a,left,b,right,b,1.953,a,1.953);
            }
        }
    }
    private static void boat(FairPaint d,double phase,int scene,GuestShadow.Pose guest){
        cut(d,INK,0,-1.141,-.321,1.041,-.321,1.551,.082,-1.46,.082);
        slip(d,INK,.008,.661,.445,.076,.758,0);
        slip(d,INK,.008,1.148,.445,.076,.758,0);
        slip(d,INK,.01,.255,.432,.073,.716,0);
        cut(d,INK,.014,.037,.691,1.395,.691,1.18,.929,.262,.929);
        slip(d,SHADE,.02,.74,.713,1.377,.058,0);
        // Shifting one's weight past the planted end of the pole.
        double lean=sin(phase*2);
        boolean dance=guest!=null && guest.dance();
        double step=dance?guest.stride():0;
        double dip=guest!=null && (guest.hat() || scene==0)?guest.bow():0;
        for(int i=0;i<2;i++)slip(d,INK,.019,-.701+.342*i,.255+(i==0?.142:-.139)*step,
            .112,.591,(i==0?-.08:.428)+.53*step);
        d.push(-.676,.42+.097*abs(step),0).lean(-.193+.179*lean-.446*dip-.357*step);
        slip(d,INK,.019,0,.213,.323,.607,0);
        disc(d,INK,0,.739,.028,.208,9);
        if(guest==null || !guest.hat()){
            d.push(0,.803+.19*dip,0).lean(.319*dip);
            cut(d,INK,.031,-.513,0,.486,0,.048,.297,-.067,.297);
            d.pop();
        }
        slip(d,INK,.036,.231,dance?.528:.311,.551,.133,dance?.829+.181*step:.175*lean);
        slip(d,INK,.039,-.178,dance?.553:.237,.13,.451,dance?.619+.281*step:-.532);
        d.pop();
        if(guest!=null && guest.ending())return;
        double angle=scene==2?.016:.682+.393*lean;
        slip(d,INK,.045,-.236,.534,.055,scene==2?2.136:2.305,-angle);
    }
    private static void carp(FairPaint d,double x,double y,double z,double a,int k){
        d.push(x,y,z).lean(a);
        cut(d,PLUM,0,-.78,-.154,.47,-.216,.836,.038,.109,.279);
        cut(d,PLUM,.006,-.267,-.277,.599,-.103,.384,.114,-.793,.121);
        cut(d,PLUM,.011,-1.114,-.377,-.471,-.112,-.487,.059,-1.113,.324);
        cut(d,PLUM,.018,-.383,.06,.11,.199,-.076,.379,-.652,.37);
        disc(d,0xffbd56,.454,.069,.023,.066,8);
        if(k>0)for(int i=0;i<5;i++)slip(d,SHADE,.033,.304-.14*i,.033,.046,.25,.38);
        d.pop();
    }
    private static void frame(FairPaint d,double t,int k){
        for(int s:new int[]{1,-1}){
            d.box(3.257*s,0,.1,.352,4.635,.336,WINE);
            d.box(3.257*s,0,.274,.223,4.592,.072,RED);
            d.box(3.114*s,0,.231,.059,4.365,.081,GOLD);
            d.box(0,2.069*s,.143,6.551,.351,.283,WINE);
            d.box(0,2.083*s,.284,6.533,.251,.152,RED);
            d.box(0,1.94*s,.314,6.342,.046,.068,CANDLE);
            d.box(0,2.243*s,.234,6.815,.066,.153,RAIL);
            for(int a:new int[]{1,-1}){
                d.box(3.274*s,2.061*a,.314,.446,.426,.167,GOLD);
                d.push(3.272*s,2.061*a,.426).lean(PI/4);
                d.box(0,0,0,.251,.251,.117,CINNABAR);
                d.pop();
                if(k>0){
                    for(int l=0;l<4;l++){
                        d.box(s*(3.058-.143*l),a*(1.682+.058*l),.224,.152,.505-.115*l,.105,WINE);
                        d.box(s*(3.058-.143*l),a*(1.432+.115*l),.278,.154,.056,.081,GOLD);
                    }
                }
            }
            if(k>0){
                tassel(d,CINNABAR,3.257*s,1.847,.452,1.006,.079*sin(t*.056+s));
                for(int i=0;i<8;i++){
                    d.push(s*(.193+i*.383),-2.079,.403).lean(PI/4);
                    d.box(0,0,0,.136,.136,.079,i%2==0?CANDLE:GOLD);
                    d.pop();
                }
            }
        }
        d.push(0,2.224,.382).lean(PI/4);
        d.box(0,0,0,.734,.734,.093,WINE);
        d.box(0,0,.06,.587,.587,.061,GOLD);
        d.box(0,0,.102,.462,.462,.06,CINNABAR);
        d.pop();
        for(int i=-2;i<=2;i++){
            d.push(0,2.08,.555).lean(i*.537);
            d.box(0,.218,0,.096,.261,.063,CANDLE);
            d.pop();
        }
    }
}
