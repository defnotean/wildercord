package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.SignMaker.*;

/** Three small machines driven by water, weights and a rocking cradle. */
final class MoneySign {
    private MoneySign(){}
    static void carp(FairPaint d,double t,int k){
        int fish=0xf14014;
        double jump=cos(t*.116);
        d.push(0,.169+.069*jump,0).lean(-.086+.112*jump);
        stem(d,fish,.782,k==0?6:10,-.876,.08,0,.038,-.727,.126,0,.239,-.463,.182,0,.355,
            -.138,.241,0,.388,.121,.229,0,.346,.384,.138,0,.291,.607,-.053,0,.216,
            .668,-.251,0,.134,.679,-.398,0,.097);
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            plume(d,MARIGOLD,SUN,-.324,.013,.219,-.009,-.391,.406,.22,.154,k>0);
            bead(d,-.651,.19,.229,.081,k);
            bend(d,SUN,.047,-.487,-.124,.143,-.331,.035,.313,-.347,.289,.309,-.444,.477,.172);
            if(k>0)for(int j=0;j<4;j++)for(int i=0;i<3;i++){
                double w=-.24+j*.195+(i%2)*.054;
                double h=.06+.135*i-.019*j*j,z=.299-.011*j*j-.019*abs(i-1);
                bend(d,i==2?SUN:0xff9514,.027,w,h+.063,z,w+.074,h+.007,z+.015,w,h-.048,z);
            }
            d.pop();
        }
        ring(d,0,-.829,.088,0,.117,.038,10,GOLD);
        for(int j=0;j<6;j++){
            double x=-.327+j*.142;
            double y=.551-.012*j*j;
            plume(d,j%2==0?MARIGOLD:GOLD,SHELL,x,y,.011,x+.298,y+.297,.011,.191,.241,k>0);
        }
        d.push(.666,-.334,0).lean(.185*jump);
        for(int j=-2;j<=2;j++){
            plume(d,j%2==0?GOLD:MARIGOLD,SHELL,.002,.021,0,.217*j,-.324-.116*abs(j),-.033*j,
                .154+.041*abs(j),-.086*j,k>0);
        }
        d.pop();d.pop();
        for(int i=0;i<2;i++){
            rod(d,TEAL,.05,-.381+.441*i,-.062+.058*jump,.003,-.512+.564*i,-.634,.021);
        }
        for(int j=0;j<2;j++){
            d.push(-.658+.641*j,-.806-.125*j+.065*sin(t*.157+j),.032).scale(j==0?.869:.639);
            stem(d,0x0ccbd5,.576,7,-.342,-.098,0,.008,-.118,.014,0,.189,.038,.271,0,.142,
                .221,.438,0,.107,.427,.443,0,.074,.578,.345,0,.022,.456,.207,0,.007);
            stem(d,SNOWCAP,.847,6,-.306,.189,0,.039,-.267,.44,0,.099,-.074,.627,0,.124,
                .162,.738,0,.108,.443,.673,0,.119,.588,.523,0,.074,.581,.461,0,.009);
            d.pop();
        }
        if(k>0)for(int i=0;i<4;i++){
            double f=.022*t+.36*i,u=f-floor(f);
            dot(d,i%2==0?MINT:SHELL,-.914+.309*i+.127*sin(5*u),-.739+.526*u,.196,.067*sin(PI*u));
        }
    }
    static void scales(FairPaint d,double t,int k){
        double swing=.168*sin(t*.071+.39*sin(.161*t));
        int n=k==0?7:11;
        turn(d,n,COPPER,-.951,0,-.743,.195,-.604,.147,-.523,.083,.336,.052,
            .566,.196,.713,.098,.843,.131,.932,0);
        rim(d,-.611,.317,.093,.047,GOLD,n);
        rim(d,.587,.216,.088,.042,GOLD,n);
        d.push(0,.184,0).lean(swing);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            stem(d,SUN,.907,6,.031,.022,0,.051,.339,.156,0,.081,.522,.151,0,.052,
                .716,.078,0,.047,.904,.142,0,.064,.923,.217,0,.007);
            ring(d,0,.747,.057,0,.093,.026,9,MARIGOLD);
            d.push(.747,.001,0).lean(-s*swing);
            for(int i=0;i<3;i++){
                d.yaw(PI*2/3);
                rod(d,GOLD,.023,0,0,0,0,-.574,.303);
                if(k>0)for(int j=1;j<5;j++)dot(d,SHELL,0,-.112*j,.06*j,.025);
            }
            turn(d,n,GOLD,-.821,0,-.73,.118,-.686,.236,-.567,.333,-.551,.327,-.562,.273,-.637,.188,-.642,0);
            rim(d,-.563,.343,.042,.031,SUN,n);
            for(int j=-1;j<=1;j++){
                double y=-.557;
                int coins=2+(s<0?(j==1?1:2):(j==0?4:0));
                d.push(.131*j,y,.069*abs(j));
                turn(d,7,MARIGOLD,-.05,.061,.041*coins,.066,.041*coins,0);
                for(int i=0;i<coins;i++)d.box(0,.041*i,.006,.138,.023,.123,i%2==0?GOLD:SUN);
                d.pop();
            }
            d.pop();d.pop();
        }
        d.pop();
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            jewel(d,0,.297,.064,.221,.246,MINT,0x046459);
            jewel(d,0,-.622,.257,.136,.167,0x09d4af,TEAL);
            if(k>0)jewel(d,0,.763,.093,.113,.099,SHELL,MARIGOLD);
            d.pop();
        }
    }
    static void moon(FairPaint d,double t,int k){
        double rise=.033*sin(.079*t);
        d.push(0,.054,0).lean(.053*sin(.068*t));
        int lapis=0x2f3cbb;
        int n=k==0?10:22;
        double[] path=new double[(n+1)*4];
        for(int i=0;i<=n;i++){
            double f=1.*i/n,theta=.486+3.986*f;
            path[4*i]=-.777*sin(theta);
            path[4*i+1]=.749*cos(theta);
            path[4*i+3]=.008+.174*sin(PI*f);
        }
        stem(d,lapis,.694,8,path);
        for(int s:PAIR){
            for(int i=0;i<n;i++){
                double u=1.*i/n,v=u+1./n;
                double a=.486+3.986*u,b=.486+3.986*v;
                double r=.778+s*.171*sin(PI*u),p=.778+s*.171*sin(PI*v);
                rod(d,GOLD,.047,-r*sin(a),r*cos(a),0,-p*sin(b),p*cos(b),0);
                if(i%3==1 && k>0)dot(d,SHELL,path[4*i],path[4*i+1],s*.121*sin(PI*u),.046);
            }
        }
        oval(d,SNOWCAP,-.026,-.254,0,.353,.374,.267,8);
        oval(d,SILK,-.397,-.219,0,.136,.132,.12,7);
        for(int s:PAIR){
            d.push(.131,.146+rise,0).scale(1,1,s);
            double q=sin(t*.124+s);
            d.push(-.019,.134,.084).lean(.433+.168*q);
            oval(d,SNOWCAP,0,.213,.036,.098,.307,.079,7);
            oval(d,0xfd9697,0,.198,.096,.062,.201,.034,6);
            d.pop();d.pop();
        }
        oval(d,SNOWCAP,.16,.167+rise,0,.226,.201,.203,8);
        dot(d,CORAL,.397,.14+rise,0,.043);
        for(int s:PAIR){
            bead(d,.253,.182+rise,s*.176,.046,k);
            oval(d,SILK,.138,-.493,s*.12,.188,.079,.111,6);
            rod(d,SHELL,.097,.181,-.124,s*.172,.297,-.36,s*.151);
        }
        drop(d,-.643,-.497,0,.437,t,k);
        drop(d,-.222,-.838,0,.319,t+5,k);
        drop(d,.436,-.679,0,.409,t+17,k);
        d.pop();
        rod(d,GOLD,.039,0,.972,0,-.434,.628,0);
        rod(d,GOLD,.032,0,.972,0,.343,.921,0);
        drop(d,.343,.921,0,.429,t+8,k);
    }
}
