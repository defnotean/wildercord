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

final class Treasures {
    private Treasures(){}
    private static void trout(FairPaint d,int color,int k){
        stem(d,color,.72,6,-.346,.031,0,.013,-.217,.029,0,.107,
            -.018,.026,0,.119,.181,.014,0,.047,.321,0,0,.114);
        bead(d,-.229,.051,.067,.023,k);
        if(k>0){
            for(int i=-1;i<=1;i++)rod(d,SILK,.022,.081*i,.101,.056,.054+.082*i,.017,.081);
            dot(d,GOLD,-.317,.021,.007,.03);
        }
    }
    static void catchOfDay(FairPaint d,double t,int k){
        d.push(-.462,.073,.172).yaw(.19);
        d.box(0,0,0,1.569,.183,.629,JOINT);
        d.box(0,.063,0,1.596,.078,.643,EDGE);
        d.box(0,.116,0,1.542,.039,.59,0x8bb8ce);
        for(int i=0;i<10;i++){
            d.push((i%5-2)*.293,.136,(i/5-.5)*.231).lean(.321*i).yaw(.176*i);
            d.box(0,0,0,.149,.186,.156,i%2==0?0xc9f6ff:0x80ecee);
            d.pop();
        }
        for(int i=-1;i<=1;i++){
            d.push(.454*i,.272,.024).yaw(.71+.11*i).lean(.083*i);
            trout(d,i==-1?0x67cfea:0x627dcc,k);
            d.pop();
        }
        d.pop();
        d.push(.879,0,.213);
        turn(d,9,EDGE,.01,.222,.218,.272,.449,.236,.468,.207,.43,0);
        for(int i:PAIR)rim(d,.229+i*.151,.264,.056,.037,STEEL,9);
        d.pop();
        for(int i=0;i<3;i++){
            d.push(-1.136+.296*i,1.546,.673).lean(.094*sin(.124*t+i));
            d.box(0,-.109,0,.021,.293,.023,EDGE);
            d.push(0,-.479-i*.069,0).lean(PI*.49).yaw(.224*sin(t*.148+2*i)).scale(.919);
            trout(d,i==1?0xf2532e:0x60a2c1,k);
            d.pop();d.pop();
        }
    }
    static void purse(FairPaint d,double t,int k){
        for(int i=0;i<3;i++){
            d.push(-1.011+.33*i,0,i==1?.319:.067).scale(i==0?1:i==1?.732:.9);
            int ink=i==2?OXIDE:0xebb769;
            turn(d,8,ink,0,.147,.101,.212,.271,.196,.388,.072,.477,.171,.51,0);
            rim(d,.381,.106,.061,.029,LACQUER,8);
            if(k>0){
                ring(d,0,0,.175,.203,.094,.021,8,OXIDE);
                dot(d,SUN,0,.177,.209,.064);
            }
            d.pop();
        }
        for(int j=0;j<5;j++){
            double y=.098+.073*abs(j-2)+(j==3?.179:0);
            d.push(.334+j*.196,0,j%2==0?.266:.129);
            turn(d,8,0xf08701,.016,.112,y,.112,y+.001,0);
            for(int i=1;i<=5;i++)rim(d,i*y/5,.123,.031,.02,GOLD,7);
            d.pop();
        }
        d.push(.83,.29,-.192);
        d.box(0,-.13,0,.782,.292,.36,0x561535);
        d.box(0,.023,0,.821,.099,.398,COPPER);
        for(int s:PAIR)d.box(s*.228,.007,0,.073,.272,.427,GOLD);
        jewel(d,0,.013,.216,.096,.128,MINT,TEAL);
        d.push(0,.075,-.159).tip(-.592-.102*cos(.088*t));
        d.box(0,.141,0,.773,.306,.1,0x8a1144);
        d.box(0,.143,.06,.631,.222,.071,0x421338);
        d.pop();d.pop();
    }

    static void music(FairPaint d,double t,int k){
        d.push(-.914,.016,.111);
        turn(d,8,OXIDE,0,.197,.106,.217,.161,.042,.407,.026);
        for(int i=0;i<3;i++){
            d.push(0,.451,0).yaw(.072*t+i*.664).lean(.316+.53*i);
            ring(d,0,0,0,0,.31-.051*i,.023,14,i==2?0x29c1ce:GOLD);
            d.pop();
        }
        oval(d,SUN,0,.444,0,.079,.079,.079,7);
        d.pop();
        d.push(.682,.103,.136);
        d.box(0,0,0,.589,.187,.426,0x52349d);
        for(int s:PAIR)d.box(0,s*.076,0,.638,.044,.461,GOLD);
        jewel(d,0,0,.231,.079,.076,CORAL,CLARET);
        d.push(0,.155,0).yaw(t*.083);
        turn(d,8,COPPER,-.055,.188,.001,.177,.024,.021,.111,.024);
        d.push(0,.154+.057*sin(t*.218),0);
        oval(d,SUN,0,0,0,.168,.126,.119,7);
        oval(d,SUN,.108,.146,0,.082,.094,.073,7);
        d.box(.196,.147,0,.064,.041,.062,MALT);
        for(int s:PAIR){
            dot(d,DUSK,.141,.157,.064*s,.012);
            d.push(-.017,.029,s*.091).tip(-s*(.751+.431*sin(.241*t)));
            plume(d,0xffaa20,SHELL,0,0,0,-.161,.024,.204*s,.146,.067,k>0);
            d.pop();
        }
        d.pop();d.pop();d.pop();
        SmallGoods.bottle(d,0x7a37b3,1.117,.288,.486,t,k);
        d.push(-.351,.021,.193).lean(.047*sin(.167*t));
        d.box(0,.062,0,.162,.124,.146,DUSK);
        d.box(0,.212,0,.169,.197,.133,LACQUER);
        d.box(0,.36,0,.17,.148,.161,SILK);
        d.box(0,.486,0,.183,.163,.179,STEEL);
        d.box(0,.429,.087,.201,.033,.063,SUN);
        for(int s:PAIR){
            d.box(.041*s,.369,.082,.023,.029,.012,DUSK);
            d.box(.112*s,.196,.025,.047,.169,.064,CORAL);
        }
        d.pop();
    }
}
