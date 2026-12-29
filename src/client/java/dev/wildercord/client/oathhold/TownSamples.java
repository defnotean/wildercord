package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.SignMaker.*;

import static dev.wildercord.client.oathhold.ShopFrame.*;

final class TownSamples {
    private TownSamples(){}
    static void iron(FairPaint d,double t,int k){
        d.push(-.876,.036,.142).yaw(-.269);
        int n=k==0?7:11;
        turn(d,n,MALT,-.04,0,-.04,.227,.316,.259,.316,0);
        for(int j=0;j<2;j++)rim(d,.042+.201*j,.277,.056,.038,STEEL,n);
        d.box(0,.347,0,.346,.063,.235,0x544862);
        d.box(0,.42,0,.237,.141,.184,STEEL);
        d.box(0,.505,0,.429,.087,.247,0x514866);
        stem(d,STEEL,1.577,6,.169,.494,0,.072,.287,.519,0,.053,.451,.555,0,.005);
        d.box(0,.541,0,.409,.032,.263,0xb1abc3);
        d.box(.062,.586,0,.536,.061,.086,0xf13b19);
        d.box(.092,.611,0,.268,.038,.09,SUN);
        d.pop();
        d.push(.963,0,.031);
        d.box(0,.092,0,.658,.166,.439,STEEL);
        d.box(0,.166,0,.672,.061,.452,0x665975);
        d.box(0,.196,0,.586,.049,.389,0xff5304);
        for(int i=0;i<7;i++){
            double x=(i%4-1.5)*.133,y=.221+.039*cos(.172*t+3*i);
            d.push(x,y,(i/4-.5)*.116).yaw(.491*i).lean(.117*i);
            d.box(0,0,0,.164,.14,.133,i%2==0?0x3c1e29:0x581722);
            d.pop();
            if(k>0){
                double f=t*.036+.213*i;
                f-=floor(f);
                dot(d,i%2==0?SHELL:MARIGOLD,x+.072*sin(.218*t+i),.316+f*.422,-.017*i,.033*sin(f*PI));
            }
        }
        d.pop();
        d.push(0,.016,.297).yaw(-.237);
        rod(d,MALT,.066,-.267,.021,.047,.21,.051,.092);
        d.box(-.248,.061,.062,.124,.131,.272,STEEL);
        d.pop();
        if(k>0)for(int s:PAIR){
            d.push(1.139*s,1.524,.529).lean(.091*sin(.083*t+s));
            ring(d,0,0,-.071,0,.072,.019,7,GOLD);
            for(int i:PAIR)
                bend(d,i==1?STEEL:0xa099ae,.029,.066*i,-.133,0,0,-.472,0,.071*i,-.588,0,.046*i,-.654,0);
            dot(d,GOLD,0,-.463,.023,.039);
            d.pop();
        }
    }
    static void toys(FairPaint d,double t,int k){
        int elm=0xf1a34d;
        d.push(-.75,.015,.202).yaw(.238);
        double wave=.231*sin(t*.139);
        d.push(-.411*wave,.079,0).lean(wave);
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            bend(d,EDGE,.054,-.543,.059,.141,-.326,-.009,.141,0,-.063,.141,.343,-.009,.141,.556,.059,.141);
            for(int i:PAIR)rod(d,elm,.074,.152*i,.279,.091,.286*i,-.023,.143);
            d.pop();
        }
        stem(d,elm,.852,6,-.39,.24,0,.019,-.228,.249,0,.11,-.067,.248,0,.126,.14,.279,0,.126,
            .237,.326,0,.123,.259,.478,0,.095,.341,.596,0,.097,.428,.544,0,.078,.513,.512,0,.066);
        d.box(.344,.594,0,.141,.116,.149,elm);
        for(int s:PAIR){
            d.box(.306,.669,s*.067,.057,.127,.041,elm);
            dot(d,DUSK,.386,.598,s*.077,.023);
        }
        bend(d,MALT,.071,.182,.314,0,.179,.493,0,.301,.634,0);
        stem(d,MALT,.889,5,-.227,.284,0,.041,-.353,.253,0,.054,-.483,.144,0,.026,-.517,.204,0,0);
        d.box(-.042,.362,0,.219,.047,.21,LACQUER);
        d.pop();d.pop();
        d.push(.958,0,.017).yaw(-.342);
        turn(d,7,elm,0,.187,.087,.157,.229,.119,.322,.057,.361,0);
        oval(d,elm,0,.381,0,.149,.132,.138,7);
        for(int s:PAIR){
            d.push(s*.061,.417,0).lean(-.284*s);
            oval(d,EDGE,0,.154,0,.057,.178,.047,7);
            d.pop();
            dot(d,DUSK,.08*s,.371,.106,.022);
        }
        d.box(0,.35,.148,.046,.033,.047,0xc64833);
        d.pop();
        d.push(.413,0,.39).lean(.027*sin(t*.096));
        oval(d,elm,0,.092,0,.183,.113,.114,6);
        oval(d,elm,-.104,.222,0,.094,.112,.088,6);
        d.box(-.211,.209,0,.091,.051,.057,COPPER);
        if(k>0)for(int s:PAIR){
            dot(d,DUSK,-.137,.242,.069*s,.018);
            plume(d,0xf9c271,SHELL,-.019,.143,.132*s,.117,.168,.167*s,.106,.083,false);
        }
        d.pop();
    }
    static void paper(FairPaint d,double t,int k){
        d.push(-.794,.332,.071).yaw(.291).tip(-.285);
        d.box(0,0,0,.774,.594,.054,LACE);
        for(int s:PAIR){
            d.box(.38*s,0,.018,.031,.582,.039,MALT);
            d.box(0,.284*s,.017,.824,.071,.083,EDGE);
            d.box(0,.29*s,.051,.773,.052,.04,SHELL);
        }
        d.push(-.096,.017,.04);
        ring(d,0,0,0,0,.181,.014,13,MALT);
        for(int i=0;i<8;i++){
            d.lean(PI/4);
            plume(d,i%2==0?LACQUER:TEAL,MALT,0,0,.013,0,i%2==0?.224:.157,.01,.071,0,false);
        }
        d.pop();
        for(int j=0;j<4;j++)d.box(.213,.12-j*.053,.039,j%2==0?.162:.114,.013,.022,MALT);
        d.pop();
        d.push(.034,.028,.372).tip(.014);
        d.box(0,0,0,.551,.039,.392,LACE);
        d.box(.019,.023,0,.364,.015,.163,0x50caca);
        d.box(-.133,.037,-.02,.153,.019,.072,0x67b44e);
        d.pop();
        SmallGoods.bottle(d,0x293081,.838,.19,.431,t,k);
        d.push(.866,.331,.199).lean(-.42+.068*sin(.109*t));
        plume(d,SNOWCAP,EDGE,0,0,0,.017,.647,0,.183,.217,false);
        rod(d,GOLD,.019,0,-.084,.02,.024,.513,.024);
        d.pop();
        for(int j=0;j<3;j++){
            d.push(.496,j*.15+.083,-.106).tip(PI/2);
            turn(d,8,j%2==0?LACE:SHELL,-.104,0,-.104,.081,.312,.081,.343,.064,.343,.021);
            turn(d,8,COPPER,.342,.022,.341,0);
            rim(d,.045,.087,.046,.021,LACQUER,7);
            d.pop();
        }
    }
}
