package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** A ship's figurehead turned up towards the roofs. Brass cheek pins
 * carry the rocking load of the carved ears. A sun on the collar,
 * another on the bell. Dimensions are blocks from the house centre. */
final class FirstBellSign {
    private FirstBellSign(){}
    private static final int INK=0x181422, COAL=0x292539, FELT=0x373447, HAIR=0x4d4855,
        EAR=0x3b2230, PALE=0xffebce, CREAM=0xffd795, TAN=0xed903d, SOOT=0x100e19,
        IRIS=0x8a401f, ROPE=0xcd2323, STRAND=0xf24025, KNOT=0x8d161c, LENS=0x524c5f,
        OAK=0x5e3031, BLUE=0x185495, RIVER=0x159b90;
    static void show(FairPaint d,double t,double action,int k){
        double listen=span(action,0,13,42,65);
        double air=sin(t*.067)*.042;
        double look=sin(t*.026)*.177+listen*.148;
        d.push(0,8.567,1.872);
        // Keel, shoulders, chest blaze and collar.
        d.box(0,.411,-.347,4.077,1.531,3.2,INK);
        d.box(0,1.179,-.127,3.477,1.734,3.491,COAL);
        d.box(0,1.807,.179,3.201,1.386,3.002,FELT);
        d.box(0,2.844,.698,3.177,1.938,2.221,COAL);
        d.box(0,2.379,1.324,2.076,.938,1.129,PALE);
        for(int s:SIDE){
            d.box(s*1.204,2.578,1.662,.706,1.143,.472,TAN);
            d.box(s*1.556,2.37,1.218,.455,.891,.827,FELT);
        }
        d.box(0,1.361,1.503,1.653,1.787,.411,CREAM);
        d.box(0,.746,1.591,.855,.816,.414,PALE);
        for(int s:SIDE){
            d.box(s*1.661,.963,.26,1.013,1.213,2.538,FELT);
            d.box(s*1.836,.711,.888,.841,1.074,2.318,COAL);
            d.box(s*1.727,.647,1.775,1.032,.951,1.051,TAN);
            paw(d,s,k);
        }
        d.box(0,1.851,1.203,3.469,.493,1.386,KNOT);
        d.box(0,1.93,1.877,3.447,.259,.099,ROPE);
        d.box(0,1.709,1.891,3.493,.038,.106,STRAND);
        if(k>0)for(int s:SIDE){
            d.box(s*.906,1.883,1.938,.347,.511,.156,GOLD);
            d.box(s*.906,1.886,2.037,.244,.272,.074,RUSSET);
            d.box(s*.906,1.954,2.094,.199,.072,.084,HONEY);
            d.box(s*1.414,1.903,1.962,.121,.123,.129,HONEY);
        }
        d.box(0,1.644,2.078,.213,.487,.271,GOLD);
        d.push(0,1.296,2.501).tip(.477).lean(.112*sin(.078*t)+listen*.29);
        if(k>0)sun(d,.719,14);
        else d.box(0,0,0,.624,.624,.157,GOLD);
        d.pop();

        // The closest visitors see the figure from below its chin.
        double pitch=.644+.051*sin(t*.049)+.097*listen;
        d.push(0,4.489+air+listen*.114,2.042).yaw(look).lean(.053*sin(t*.041)-listen*.147).tip(pitch).scale(1.057);
        head(d,t,listen,pitch,k);
        d.pop();
        d.pop();
        d.push(0,6.459,4.642).tip(.235);
        if(k>0)sun(d,.625,12);
        d.pop();
        hardware(d,t,action,k);
        cornice(d,k);
    }

    private static void paw(FairPaint d,int s,int k){
        d.push(1.735*s,.437,2.499).yaw(.143*s);
        d.box(0,.15,-.272,1.205,.839,.818,TAN);
        d.box(0,.055,0,1.356,.685,.831,CREAM);
        d.box(0,.095,.112,1.183,.647,.806,PALE);
        for(int i=-1;i<=1;i++){
            double h=i==0?.04:-.041;
            d.push(i*.438,h,-.057*abs(i));
            d.box(0,-.163,.489,.416,.529,.456,i==s?CREAM:PALE);
            d.box(0,-.193,.737,.358,.379,.119,CREAM);
            if(k>0)d.box(0,-.316,.786,.143,.117,.082,0xc47b44);
            d.pop();
        }
        d.pop();
    }

    private static void head(FairPaint d,double t,double listen,double pitch,int k){
        d.box(0,0,-.461,3.602,2.664,2.286,INK);
        d.box(0,.098,.002,3.373,2.594,2.343,COAL);
        d.box(0,.351,-.217,2.897,2.567,2.708,FELT);
        d.box(0,1.54,-.184,2.202,.452,2.288,HAIR);
        d.box(0,.765,.913,.436,1.568,.678,PALE);
        d.box(0,1.481,.422,.391,.438,1.307,CREAM);
        d.box(0,-.362,.704,1.233,1.97,1.288,CREAM);
        d.box(0,-.654,.861,2.575,1.377,1.124,TAN);
        for(int s:SIDE){
            d.box(s*1.33,-.269,.76,.651,1.112,.933,FELT);
            d.box(s*1.352,-.563,.91,.561,.883,.782,TAN);
            d.box(s*.947,-.486,1.302,.942,.613,.543,CREAM);
            d.box(s*.448,.408,1.24,.294,.613,.308,PALE);

            d.push(s*.981,.386,1.333).yaw(s*.147).scale(1.109);
            d.box(0,.15,-.122,1.04,.856,.269,INK);
            d.box(0,0,0,.822,.558,.176,SOOT);
            d.box(0,-.083,.077,.617,.542,.148,SOOT);
            d.box(-s*.018,-.037,.154,.612,.373,.042,IRIS);
            double blink=span(t%137,111,113,114,117);
            double open=1-blink;
            d.box(-s*.038,0,.19,.36,.42,.041,SOOT);
            if(k>0){
                d.box(s*.185,-.12,.207,.097,.25,.035,TAN);
                d.box(-s*.132,-.207,.205,.204,.082,.041,COPPER);
            }
            if(open>.1){
                d.box(-.082,.087,.227,.152,.172*open,.062,0xffffff);
                d.box(.11,-.094,.227,.076,.071*open,.048,CANDLE);
            }
            if(blink>.018)d.box(0,.324-.298*blink,.273,.908,.627*blink,.088,INK);
            d.push(-s*.061,.581+.08*listen,.043).lean(s*(-.265+.19*listen));
            d.box(0,0,0,.748,.237,.23,TAN);
            d.box(s*.194,-.072,.028,.372,.259,.237,COPPER);
            d.box(-s*.166,.105,.012,.387,.141,.28,CREAM);
            d.pop();
            d.pop();

            d.push(s*1.592,.693,-.174).tip(-.743*pitch).yaw(.291*s).lean(s*(.321+.064*sin(t*.067+s)+.291*listen));
            d.box(s*.302,-.295,0,.921,1.345,1.627,INK);
            d.box(s*.511,-.922,-.073,1.244,1.908,1.629,COAL);
            d.box(s*.543,-1.261,.612,.978,2.151,.486,FELT);
            d.box(s*.705,-1.947,.099,.962,1.261,1.384,COAL);
            d.box(s*.642,-2.465,.113,.704,.594,1.134,INK);
            d.box(s*.322,-1.765,.838,.224,1.287,.192,EAR);
            if(k>0){
                d.box(s*.827,-1.194,.865,.134,1.539,.066,HAIR);
                d.box(s*.682,-2.067,.793,.261,.243,.037,LENS);
                d.box(s*.261,-.267,.872,.236,.241,.093,OXIDE);
                d.box(s*.265,-.22,.913,.115,.105,.112,GOLD);
            }
            d.pop();
        }
        // Nose bridge, two whisker pads, mouth, jaw and a single thick line.
        d.box(0,-1.117,1.541,1.759,.693,1.379,INK);
        d.box(0,-1.457,1.598,1.427,.479,1.212,CREAM);
        d.box(0,-1.498,1.794,1.209,.373,1.017,PALE);
        d.box(0,-.163,1.623,1.328,.845,1.103,PALE);
        for(int s:SIDE){
            d.box(s*.549,-.58,1.684,1.112,.762,1.097,CREAM);
            d.box(s*.432,-.477,1.831,.871,.827,1.128,PALE);
            d.box(s*.421,-.767,1.911,.768,.513,1.021,CREAM);
            d.box(s*.419,-.697,2.382,.631,.351,.127,PALE);
            if(k>0)for(int i=0;i<3;i++){
                d.box(s*(.512+.12*i),-.656+.078*(i%2),2.454,.05,.043,.032,0xde975e);
            }
        }
        d.box(0,-.149,2.428,1.005,.44,.422,SOOT);
        d.box(0,-.057,2.451,.775,.443,.468,INK);
        d.box(0,-.287,2.357,.65,.421,.437,SOOT);
        d.box(0,.13,2.45,.668,.08,.274,LENS);
        for(int s:SIDE)d.box(s*.323,-.219,2.661,.23,.156,.096,0x090a18);
        d.box(-.158,.057,2.699,.282,.057,.041,0x8c7e76);

        for(int s:SIDE){
            // The standing part of the rope is trapped between the teeth.
            double shake=sin(.097*t+s);
            d.push(0,-1.075,2.008).tip(-pitch);
            for(int i=0;i<(k==0?8:17);i++){
                int n=k==0?8:17;
                double a=(double)i/n,b=(double)(i+1)/n;
                int c=i%3==0?KNOT:i%3==1?ROPE:STRAND;
                beam(d,c,.314,.333,s*(.757+2.682*a),-1.973*pow(a,1.45)+.077*a*shake,-.196*a,
                    s*(.757+2.682*b),-1.973*pow(b,1.45)+.077*b*shake,-.196*b);
            }
            d.push(s*2.877,-1.409+.065*shake,-.156).lean(s*.723);
            d.box(0,0,0,.633,.726,.567,KNOT);
            for(int i=-1;i<2;i++)d.box(.108*i,i*.185,.165,.692,.137,.391,i==0?STRAND:ROPE);
            d.pop();d.pop();
        }
    }

    private static void cornice(FairPaint d,int k){
        for(int s:SIDE){
            d.push(s*5.024,9.948,4.035);
            d.box(0,.038,0,.541,.358,.527,0x794324);
            d.box(0,.188,0,.434,.163,.452,GOLD);
            d.box(0,.643,0,.127,.845,.134,GOLD);
            d.push(0,.903,0).lean(PI*.25);
            d.box(0,0,0,.366,.381,.335,HONEY);
            d.pop();d.pop();
            for(int i=0;i<4;i++){
                int x=i+1;
                d.push(s*(x==4?3:3+x),x==4?6.017:x==2?8.013:7.007,4.517);
                d.box(0,.075,0,.947,.135,.099,0xd18245);
                if(k>0){
                    d.box(0,-.19,0,.363,.377,.128,OXIDE);
                    d.box(0,-.143,.056,.28,.295,.121,GOLD);
                    d.box(0,-.112,.123,.14,.117,.061,HONEY);
                }
                d.pop();
            }
            d.push(s*2.171,5.39,3.568);
            d.box(0,.061,0,1.324,.961,.094,OAK);
            d.box(0,.072,.041,1.227,.663,.089,0x82201c);
            d.box(0,.14,.114,.724,.39,.145,ROPE);
            d.box(0,.131,.18,.223,.418,.047,CREAM);
            d.pop();
            if(k>0){
                d.push(s*3,5.008,4.514);
                d.box(0,0,0,.25,.935,.103,COPPER);
                d.box(0,0,.001,.934,.256,.103,COPPER);
                d.box(0,0,.036,.529,.527,.112,HONEY);
                d.box(0,0,.095,.306,.306,.113,GOLD);
                d.pop();
            }
        }
    }

    private static void hardware(FairPaint d,double t,double age,int k){
        int n=k<1?10:k==1?16:20;
        double strike=span(age,-1,3,29,63)*sin(age*.354);
        d.box(0,5.039,3.683,.503,.582,.739,INK);
        d.push(0,4.968,3.85).lean(-.038*sin(t*.11)+.673*strike);
        d.box(0,-.27,0,.188,.772,.224,RUSSET);
        turn(d,n,GOLD,-1.355,.742,-1.222,.675,-1.14,.567,-.842,.485,-.547,.423,-.462,.322,-.357,.168,-.354,0);
        rim(d,-1.3,.746,.104,.045,HONEY,n);
        rim(d,-.991,.568,.076,.018,COPPER,n);
        rim(d,-.603,.471,.071,.026,CANDLE,n);
        d.push(0,-.953,0).lean(.282*strike);
        d.box(0,-.264,0,.154,.633,.154,OXIDE);
        d.box(0,-.631,0,.298,.291,.291,BRASS);
        d.pop();
        tassel(d,ROPE,0,-1.653,0,.636,-.276*strike);
        d.pop();
        d.push(0,1.656,3.814).lean(.065);
        ring(d,n,ROPE,.749,.286);
        d.pop();
        for(int s:SIDE){
            d.box(s*1.819,1.547,3.509,.926,.724,.039,POSTER);
            d.box(s*1.812,1.611,3.553,.671,.558,.068,OAK);
            d.box(s*1.812,1.933,3.577,1.939,.138,.193,COPPER);
            d.box(s*1.812,1.964,3.656,1.89,.036,.066,HONEY);
            if(k==0)continue;
            d.push(s*1.165,2.191,3.484).lean(s*.035);
            d.box(0,0,0,.103,.389,.318,OXIDE);
            d.box(0,.122,0,.157,.155,.316,GOLD);
            d.pop();
            double x=s*4.773;
            // Red, blue and green net floats from the three ferry crews.
            for(int j=0;j<2;j++){
                double fall=1.248+.471*j+.133*s;
                d.push(x+s*(j-.5)*.936,4.903,3.713).lean(.056*sin(t*.052+s*2+j));
                d.box(0,-fall*.5,0,.047,fall,.047,GOLD);
                d.push(0,-fall,0).yaw(t*.008+s);
                floatwood(d,s==1?j==0?BLUE:ROPE:j==0?ROPE:RIVER,k);
                d.pop();d.pop();
            }
            if(k==2)for(int j=0;j<2;j++)bucket(d,s*(3.013+j*2),3.054+j*.19,4.002,j,s);
        }
        if(k==0)return;
        for(int i=0;i<3;i++){
            double a=i-.9;
            d.push(-1.958+a*.31,2.019,-2.021).lean(-.16-a*.064);
            d.box(0,1.143,0,.08,2.209,.091,COPPER);
            d.box(0,1.84,0,.298,.749,.132,ROPE);
            d.box(0,1.81,0,.314,.219,.148,PALE);
            d.pop();
        }
        d.push(1.395,2.947,-2.23).lean(.235);
        ring(d,16,ROPE,.504,.173);d.pop();
        for(int i=0;i<6;i++){
            d.push(1.417,2.041+i*.072,3.035).yaw(i*.345);
            rim(d,0,.356+.037*sin(i),.113,.041,i%2==0?KNOT:ROPE,10);
            d.pop();
        }
        for(int i=0;i<4;i++){
            double a=PI*.5*i+.341;
            print(d,5*sin(a),1.021,7+4*cos(a),i%2==0?0x116e72:BRASS,a);
        }
        for(int i=0;i<6;i++)print(d,.239*(i%2==0?-1:1),1.021,4.037+1.41*i,i%2==0?COPPER:0x137c73,.17*sin(i));
    }
    private static final int POSTER=0x40212c;
    private static void ring(FairPaint d,int n,int color,double r,double w){
        for(int i=0;i<n;i++){
            d.push(0,0,0).lean(i*2*PI/n);
            d.box(0,r,0,2*PI*r/n+.101,w,.263,i%(n/4)==0 || i%(n/4)==1?PALE:color);
            if((i%2)==0)d.box(0,r+w*.465,.091,2*PI*r/n+.04,.046,.067,CREAM);
            d.pop();
        }
    }
    static void print(FairPaint d,double x,double y,double z,int hue,double angle){
        d.push(x,y,z).yaw(angle);
        d.box(0,0,-.033,.304,.015,.113,hue);
        d.box(0,.001,.017,.197,.014,.183,hue);
        for(int s:SIDE){
            d.box(s*.166,0,.122,.077,.016,.098,hue);
            d.box(s*.067,0,.191,.081,.016,.117,hue);
        }
        d.pop();
    }
    private static void floatwood(FairPaint d,int dye,int detail){
        int n=detail>1?10:6;
        turn(d,n,dye,-.496,0,-.303,.298,.017,.424,.241,.364,.394,.11,.409,0);
        rim(d,.32,.241,.078,.058,GOLD,n);
        for(int i=0;i<6;i++){
            d.push(0,0,0).yaw(i*PI/3);
            bend(d,HONEY,.035,0,.504,0,.103,.19,.387,-.088,-.152,.39,0,-.526,.013);
            d.pop();
        }
        d.box(0,-.548,0,.163,.127,.156,COPPER);
    }
    private static void bucket(FairPaint d,double x,double y,double z,int j,int s){
        for(int k=0;k<6;k++){
            d.push(x,y,z).yaw(PI*k/3);
            double h=.151+.097*sin(k*2);
            d.box(0,h,.411,.196,.25,.21,k%2==0?0x368448:0x869936);
            d.push(0,h+.117,.453).lean(.411*k);
            int hue=(k+s+j)%2==0?0xff9436:0xffece3;
            d.box(0,0,0,.185,.063,.135,hue);
            d.box(0,0,.003,.075,.196,.129,hue);
            d.box(0,0,.073,.068,.062,.054,HONEY);
            d.pop();d.pop();
        }
    }
}
