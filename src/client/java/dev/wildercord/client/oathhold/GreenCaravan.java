package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Green Caravan. Local X points east towards the long road. */
final class GreenCaravan {
    private GreenCaravan(){}
    private static final int PINE=0x00564c, JADE=0x059d79, DEEP=0x162d36,
        TYRE=0x512034, BLUE=0x203e8d, SPINE=0x97162d;
    static void show(FairPaint d,double t,int k){
        glow(d);
        d.box(0,1.55,0,3.144,1.06,9.122,PINE);
        d.box(0,1.978,0,3.328,.114,9.162,GOLD);
        d.box(0,4.485,0,3.169,.934,9.183,PINE);
        d.box(0,4.038,0,3.231,.16,9.296,DEEP);
        d.box(0,4.962,0,3.543,.191,9.421,GOLD);
        d.box(0,5.083,0,3.415,.144,9.295,DEEP);
        d.box(0,5.152,0,3.226,.067,9.059,COPPER);
        for(int side:new int[]{-1,1}){
            d.push(0,0,0).yaw(PI*.5*side);
            for(double x:new double[]{-4.367,0,4.367}){
                d.box(x,3,1.561,.265,2.083,.278,PINE);
                d.box(x,3,1.71,.058,2.074,.035,GOLD);
                d.box(x,2.164,1.551,.342,.251,.326,JADE);
            }
            for(int s:new int[]{-1,1}){
                d.push(2.224*s,4.438,1.51);
                FairBindings.canopy(d,PINE,JADE,4.512,1.137,t+side*71,k);
                d.pop();
                if(k>0){
                    FairBindings.lamp(d,3.993*s,4.154,2.321,.129*sin(.086*t+4*side+s),k);
                    d.box(2.18*s,2.02,1.631,3.858,.094,.432,TYRE);
                    d.box(2.18*s,3.01,1.528,4.244,.077,.224,DEEP);
                }
                d.push(2.672*s,1.973,1.576).tip(PI*.5);
                wheel(d,k);
                d.pop();
            }
            d.push(0,3.117,1.714);
            d.box(0,0,.055,.753,1.591,.094,BLUE);
            d.box(0,.694,.135,.854,.086,.081,GOLD);
            d.box(0,-.694,.135,.854,.082,.088,GOLD);
            d.push(0,0,.154).lean(.785);
            d.box(0,0,0,.505,.505,.048,GOLD);
            d.box(0,0,.031,.432,.432,.043,PINE);
            d.pop();
            if(k>0){
                d.push(0,0,.227).tip(PI*.5).scale(.486);
                FairBindings.book(d,SPINE,t+side*21,1);
                d.pop();
            }
            d.pop();
            d.pop();
            // The circular rack unfolds above the bookshop.
            d.push(0,0,0).yaw(side<0?PI:0);
            for(int s:new int[]{-1,1}){
                d.box(1.433*s,3.034,4.51,.243,1.925,.212,PINE);
                d.box(1.434*s,3.01,4.641,.071,1.983,.046,GOLD);
                if(k>0)FairBindings.lamp(d,1.292*s,4.702,4.767,.054*sin(t*.113+s),k);
            }
            d.box(0,4.511,4.601,2.988,.719,.122,JADE);
            d.box(0,4.214,4.68,2.921,.067,.076,GOLD);
            d.pop();
        }
        d.push(0,5.201,0);
        turn(d,18,DEEP,-.059,1.118,.28,1.207,.403,1.186,.473,0);
        rim(d,.163,1.337,.228,.071,GOLD,20);
        for(int i=0;i<12;i++){
            double a=i*PI/6;
            double z=3.591*cos(a),x=1.161*sin(a);
            d.push(x,.08,z).yaw(a);
            d.box(0,0,0,.816,.192,.6,TYRE);
            d.box(0,.106,0,.747,.071,.552,GOLD);
            if(k>0 || i%2==0){
                d.push(0,.323,0).tip(.537).scale(.889);
                d.box(0,-.041,0,.809,.061,.598,DEEP);
                FairBindings.book(d,SPINE,t+i*17,k);
                d.pop();
            }
            d.pop();
        }
        d.push(0,.389,0);
        BookPeacock.show(d,t,k);
        d.pop();
        d.pop();
    }
    private static void wheel(FairPaint d,int k){
        int n=k==0?9:16;
        turn(d,n,TYRE,-.107,.831,-.107,.949,.112,.949,.112,.833,-.107,.831);
        if(k>0)rim(d,.113,.916,.062,.035,GOLD,n);
        for(int i=0;i<10;i++){
            d.push(0,0,0).yaw(PI*i/5);
            d.box(.54,0,0,.691,.142,.083,GOLD);
            if(k>0)d.box(.686,.077,0,.349,.042,.039,CANDLE);
            d.pop();
        }
        turn(d,8,COPPER,-.121,.241,.118,.254,.152,.142);
        turn(d,8,GOLD,.152,.149,.255,.135,.273,0);
    }
}
