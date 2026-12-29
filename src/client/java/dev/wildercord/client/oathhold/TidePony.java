package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.LanternPets.*;

/** A sounding line, a compass and a chain of enamel scales.
 * The tail winds from the hip. Two pleated fans work out of phase. */
final class TidePony {
    private TidePony(){}
    private static final int SEA=0x139eb6, SURF=0x23d3cc, WAVE=0x2255a2, DEEP=0x0e3865,
        JADE=0x24bbb1, FOAM=0x74ffee, REEF=0xf84633;
    static void draw(FairPaint d,double t,int k,double greet){
        double bob=t*.121;
        d.push(0,.027*cos(bob),0).yaw(-PI*.5-.293).lean(.044*sin(bob));
        double y=.056*sin(bob+.271);
        stem(d,SEA,1.016,8,-.251,-.468,0,.138,-.174,-.32,0,.186,
            .029,-.201,0,.266,.068,.013,0,.264,-.074,.252,0,.197,
            -.099,.466,0,.194,-.013,.671+y,0,.168,.136,.778+y,0,.193);
        stem(d,0xffb535,.857,6,-.282,-.524,0,.049,-.099,-.377,0,.136,
            .198,-.159,0,.202,.219,.067,0,.167,.061,.274,0,.147,
            .061,.472,0,.122,.133,.654+y,0,.134);
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            bend(d,GOLD,.035,-.108,-.413,.124,.112,-.314,.207,.14,-.132,.269,.14,.121,.244,.024,.323,.186,.027,.568,.177);
            for(int j=0;j<3;j++)rod(d,AMBER,.028,-.198,.139+.161*j,.173,.101,.196+j*.141,.192);
            for(int i=0;i<4;i++){
                double v=.139*i;
                leaf(d,i%2==0?WAVE:DEEP,AMBER,-.194+.114*v,.066+v,.091,
                    -.259-.12*v,.284+v,.132,.184,-.237,k);
                if(k>0)rod(d,GOLD,.023,-.168,.106+v,.146,.023,.161+v,.154);
            }
            d.push(.018,-.15,.2).scale(.115);
            jewel(d,0,0,0,1.189,.954,SURF,DEEP);d.pop();
            d.push(-.092,.04,.115).yaw(.516+.264*cos(2.82*bob)+.053*s);
            fan(d,t,1,s,k);d.pop();
            d.pop();
        }
        d.push(.258,-.047,0).yaw(PI*.5).tip(-.163);
        heart(d,t,.189,k);d.pop();
        head(d,t,greet,k,y);
        coil(d,t,k);
        d.pop();
    }
    private static void head(FairPaint d,double t,double greet,int k,double v){
        d.push(.191,.761+v,0).lean(-.049-.151*greet+.054*cos(t*.137)).yaw(.149*cos(t*.081));
        gem(d,JADE,0,.023,0,.331,.243,.205);
        gem(d,0x71e5cf,.102,-.084,0,.261,.127,.184);
        d.push(.213,-.083,0).lean(-1.736);
        turn(d,7,SURF,-.084,.096,.353,.066,.441,.094);
        rim(d,.441,.116,.061,.021,GOLD,7);
        turn(d,7,DEEP,.458,.079,.473,.071,.474,0);
        d.pop();
        rod(d,AMBER,.027,.297,-.164,.051,.661,-.247,.052);
        for(int side:PAIR){
            d.push(0,0,0).scale(1,1,side);
            d.push(.144,.045,.197).yaw(.313);
            eye(d,t,.096,0x07839c,k);
            d.pop();
            stem(d,SURF,.426,4,.297,.144,.139,.024,.121,.178,.209,.055,-.141,.129,.129,.013);
            leaf(d,SEA,GOLD,-.177,.106,.032,-.403,-.096,.108,.189,.207,k);
            d.pop();
        }
        for(int i=0;i<4;i++){
            d.push(.118-.119*i,.176-.032*i,0).lean(.286*i+.061*cos(.165*t+i));
            double u=.267+.135*sin(i);
            stem(d,i%2==0?0xff5b22:0xff8843,1.11,5,.026,0,0,.066,-.041,.176,0,.065,
                -.138,u,0,.042,-.214,u-.039,0,.016,-.18,u-.101,0,0);
            if(k>0)rod(d,AMBER,.034,.006,.071,.058,-.139,u,.037);
            d.pop();
        }
        d.push(.408,-.16,.022).lean(.129*cos(t*.163));
        for(int i=0;i<4;i++){
            int ink=i%2==0?GOLD:COPPER;
            d.push(.041*i,-.043-.096*i,0).lean(.379).yaw(.962*i);
            for(int s:PAIR)rod(d,ink,.019,.026*s,-.04,0,.026*s,.04,0);
            for(int s:PAIR)rod(d,ink,.019,-.033,.042*s,0,.033,.042*s,0);
            d.pop();
        }
        d.push(.169,-.531,0).yaw(2.367).lean(-.084*sin(.189*t));
        compass(d,t,k);
        d.pop();d.pop();d.pop();
    }

    private static void compass(FairPaint d,double t,int k){
        d.push(0,0,0).tip(PI*.5);
        turn(d,9,RUSSET,-.049,0,-.041,.18,.034,.18,.037,0);d.pop();
        for(int s:PAIR){
            d.push(0,0,.047*s).yaw(s<0?PI:0);
            d.push(0,0,0).tip(.5*PI);
            turn(d,10,SILK,-.017,.168,.021,.161,.021,0);
            d.pop();
            halo(d,.179,.032,10);
            d.push(0,0,.024).lean(.54+.374*cos(t*.072));
            for(int j:PAIR){
                leaf(d,j==1?VERMILION:DEEP,EYE,0,-j*.041,0,0,j*.14,0,.07,0,0);
                if(k>0)for(int i=0;i<4;i++){
                    double a=i*PI/4;
                    rod(d,EYE,.009,.118*cos(a)*j,.118*sin(a)*j,.001,.148*cos(a)*j,.148*sin(a)*j,.001);
                }
            }
            d.pop();d.pop();
        }
    }
    private static void fan(FairPaint d,double t,double size,int s,int k){
        d.push(0,0,0).scale(size);
        for(int i=0;i<5;i++){
            double a=-.733+.31*i+.096*sin(t*.163+i*.79+s*.102);
            double len=.718-.053*i;
            d.push(0,0,0).lean(a);
            leaf(d,i%2==1?JADE:SURF,FOAM,0,0,0,-len,.034,.197,.416,-.311,k);
            rod(d,i%2==0?AMBER:FOAM,.021,0,0,.006,-len,.037,.21);
            d.pop();
        }
        d.pop();
    }
    private static void coil(FairPaint d,double t,int k){
        d.push(-.151,-.339,0).lean(.162*cos(.117*t));
        double q=.039*cos(.152*t);
        stem(d,SEA,.924,6,.022,.073,0,.149,-.129,-.131,0,.124,-.157,-.412,0,.094,
            .011,-.639,0,.087,.286,-.656,0,.081,.493,-.5,0,.072,.497,-.313,0,.062,
            .39,-.222+q,0,.056,.217,-.27+q,0,.044,.162,-.384,0,.041,.241,-.476,0,.036,
            .318,-.404,0,0);
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            bend(d,GOLD,.035,-.193,-.098,.082,-.24,-.423,.039,-.023,-.704,.042,
                .318,-.72,.04,.546,-.523,.04,.558,-.292,.032,.361,-.177+q,.024,
                .186,-.221+q,.02,.137,-.41,.019,.237,-.504,.018);
            bend(d,AMBER,.028,-.02,-.146,.083,-.069,-.412,.052,.04,-.579,.041,.245,-.597,.041,
                .421,-.454,.046,.436,-.34,.045,.382,-.268+q,.04,.261,-.307+q,.033,.216,-.37,.027);
            if(k>0)for(int i=0;i<3;i++)
                rod(d,AMBER,.021,-.213,-.097*i,.083,-.069,-.049-.097*i,.114);
            d.pop();
        }
        d.push(-.137,-.146,0).scale(.518);
        fan(d,t,1,0,k);d.pop();d.pop();
    }
}
