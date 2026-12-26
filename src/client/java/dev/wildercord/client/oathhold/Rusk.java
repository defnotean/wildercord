package dev.wildercord.client.oathhold;


import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Rusk can be seen from the other side of the pier. His forepaw was
 * injured that winter. He puts the weight on the other one to offer it. */
final class Rusk {
    private Rusk(){}
    static final int COAT=0x272337,HAIR=0x423549,NOSE=0x170e19,CREAM=0xf9dcc0,
        TAN=0xb96f45,EAR=0x743747;
    private static final int[] BOTH={-1,1};

    static void sit(FairPaint d,double t,double age,boolean helped,boolean home){
        d.push(3,3.068,4).yaw(PI);
        d.box(0,.012,0,1.119,.126,.976,RED);
        d.box(0,.04,.49,1.087,.049,.018,GOLD);
        d.box(0,-.59,.542,.872,.783,.092,OXIDE);
        d.box(0,-.59,.597,.796,.695,.023,DEEP);
        d.box(0,-.662,.625,.299,.19,.023,GOLD);
        for(int i=0;i<4;i++)d.box((i-1.5)*.133,-.491+(i==1 || i==2?.087:0),.63,.107,.117,.037,WAX);
        if(home)seated(d,t,age,helped);
        else{
            d.box(0,.079,-.086,.719,.022,.556,0x93212b);
            d.box(.203,.083,.158,.149,.023,.23,0x93212b);
            d.box(-.203,.083,.158,.149,.023,.23,0x93212b);
            d.box(-.174,.102,.231,.061,.011,.131,CREAM);
        }
        d.pop();
    }

    private static void seated(FairPaint d,double t,double age,boolean helped){
        double joy=span(age,0,8,67,103);
        double settle=span(age,1,11,19,31);
        double pat=span(age,17,31,41,54);
        double breath=sin(t*.104)*.01;
        // A crooked white tail tip describes a wave, led by the root.
        d.push(.092,.247,-.238).yaw(-.814);
        for(int i=0;i<7;i++){
            double w=sin(.368*t-i*.522);
            d.yaw(.233+(.049+.24*joy)*w).tip(.049+.074*sin(.331*t-.29*i)+.026*joy);
            d.box(0,0,-.062,.113,.116,.173,i==6?CREAM:i%3==1?HAIR:COAT);
            d.push(0,0,-.121);
        }
        for(int i=0;i<8;i++)d.pop();

        d.box(0,.333,-.134,.53,.409,.516,COAT);
        for(int s:BOTH){
            d.push(s*.219,.277,-.082).lean(-s*.261).tip(.452);
            d.box(0,0,0,.209,.389,.333,HAIR);
            d.pop();
            d.box(s*.274,.143,.075,.161,.136,.291,TAN);
            d.box(s*.277,.139,.18,.156,.132,.123,CREAM);
        }
        d.push(-.043*pat,.306,-.096).tip(.26+breath+.17*settle+.022*joy).lean(.083*pat);
        d.box(0,.343,0,.481,.672,.416,COAT);
        d.box(0,.432,.229,.261,.39,.076,CREAM);
        d.box(0,.249,.233,.145,.19,.072,WAX);
        for(int s:BOTH){
            d.push(s*.183,.408,.106);
            double lift=s==1?pat:0;
            d.tip(-.257-.483*lift);
            d.box(0,-.177,.034,.172,.363,.186,COAT);
            d.push(0,-.255,.041).tip(-.157-1.027*lift);
            d.box(0,-.129,.028,.139,.405,.141,TAN);
            d.box(0,-.284,.063,.142,.121,.193,CREAM);
            if(s==1){
                d.box(0,-.201,.024,.151,.083,.15,0xcd4545);
                d.box(.048,-.171,.1,.065,.073,.062,RED);
            }
            d.pop();d.pop();
        }
        d.push(0,.688,0);
        collar(d,0,breath);
        d.pop();
        double tilt=sin(.069*t)*.186 + joy*.233;
        double nose=sin(.036*t)*.444+.068*sin(.13*t);
        d.push(0,.803,.043).tip(-.32+.093*cos(.094*t)+.278*settle-.16*pat).yaw(nose*(1-joy)).lean(tilt);
        face(d,t,joy,!helped || age<18);
        d.pop();d.pop();
    }

    static void collar(FairPaint d,int trust,double swing){
        d.box(0,0,0,.531,.099,.479,RED);
        if(trust>0){
            d.box(.012,-.082,.266,.039,.181,.053,GOLD);
            d.push(.059,-.166,.292).lean(swing+.059).scale(1.192);
        }else d.push(0,-.012,.274).lean(swing);
        d.box(0,-.033,0,.114,.137,.057,GOLD);
        d.box(.016,-.021,.036,.049,.053,.026,CANDLE);
        if(trust>=7){
            d.box(0,-.027,.035,.038,.103,.023,0xfff3d9);
            d.box(0,-.027,.036,.097,.034,.024,0xfff3d9);
        }
        d.pop();
        for(int n=0;n<trust;n++){
            double x=.049+.064*(n/2);
            d.box((n%2==0?1:-1)*x,.016,.245,.041,.044,.027,WAX);
        }
        if(trust>=3){
            d.push(-.277,.021,.206).yaw(-.643).scale(1.162);
            for(int s:BOTH){
                d.push(s*.071,0,0).lean(.385*s);
                d.box(0,.017,0,.121,.107,.049,0x244c93);
                d.box(0,.052,.026,.126,.033,.028,0x60c2e2);
                d.pop();
                d.push(s*.054,-.069,.024).lean(.28*s+swing);
                d.box(0,-.033,0,.068,.189,.033,0x468ccc);
                d.pop();
            }
            d.box(0,0,.033,.079,.077,.056,GOLD);
            d.pop();
        }
    }

    static void face(FairPaint d,double t,double joy,boolean blanket){
        d.box(0,.132,0,.574,.481,.484,COAT);
        d.box(0,.346,0,.435,.105,.39,HAIR);
        for(int s:BOTH){
            d.push(s*.256,.279,-.036).lean(-s*(.31+.07*sin(t*.157)+.147*joy));
            d.box(0,.057,0,.156,.27,.191,HAIR);
            d.box(0,.221,0,.113,.105,.128,COAT);
            d.box(0,.066,.097,.098,.19,.032,EAR);
            d.pop();
            d.box(s*.143,.271,.237,.106,.051,.064,TAN);
            double open=1-span(t%101,18,20,21,23);
            d.box(s*.142,.172,.247,.119,.136,.058,NOSE);
            if(open>.016){
                d.box(s*.137,.172,.28,.068,.103*open,.013,ASH);
                d.box(s*.133,.169,.29,.046,.083*open,.009,NOSE);
                d.box(s*.133-.016,.204,.303,.037,.041*open,.027,0xfff6db);
            }
            d.box(s*.24,.052,.143,.118,.155,.224,TAN);
        }
        d.box(0,.043,.33,.296,.162,.266,CREAM);
        d.box(0,.104,.464,.185,.088,.09,NOSE);
        d.box(0,.157,.476,.109,.018,.069,HAIR);
        d.box(0,-.049,.31,.223,.097,.241,NOSE);
        if(blanket){
            d.box(0,-.078,.478,.385,.073,.16,WAX);
            d.push(-.108,-.09,.479).lean(-.695);
            d.box(0,-.115,0,.17,.281,.102,CREAM);
            d.box(0,-.179,.053,.186,.049,.029,RED);
            d.pop();
        }else{
            d.box(0,-.113+.021*sin(.381*t),.422,.126,.097,.158,0xf77c7e);
        }
    }
}
