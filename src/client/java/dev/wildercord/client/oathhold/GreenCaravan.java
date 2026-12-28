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
            // A penny theatre recessed into each short end.
            d.push(0,0,0).yaw(side<0?PI:0);
            for(int s:new int[]{-1,1}){
                d.box(1.433*s,3.034,4.51,.243,1.925,.212,PINE);
                d.box(1.434*s,3.01,4.641,.071,1.983,.046,GOLD);
                if(k>0)FairBindings.lamp(d,1.292*s,4.702,4.767,.054*sin(t*.113+s),k);
            }
            d.box(0,4.511,4.601,2.988,.719,.122,JADE);
            d.box(0,4.214,4.68,2.921,.067,.076,GOLD);
            d.push(0,3.028,4.547);
            window(d,t,side,k);
            d.pop();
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
    // Seen from the narrow lane on the back of the wagon. Through the
    // green frame, one panel shows the pilot crossing a night sea. In
    // the other his daughter brings the harbour light down the stairs.
    private static void window(FairPaint d,double t,int side,int k){
        int NIGHT=0x171b48, SEA=0x037787, WASH=0x43b4ba, FLAME=0xff7a33;
        double a=t*.047+side;
        d.box(0,0,.01,2.702,1.963,.104,TYRE);
        d.box(0,0,.083,2.619,1.839,.081,GOLD);
        d.box(0,0,.136,2.516,1.747,.074,NIGHT);
        d.box(0,-.602,.171,2.508,.492,.076,SEA);
        for(int i:new int[]{-1,1}){
            d.box(1.246*i,-.097,.197,.088,1.627,.101,JADE);
            d.push(1.066*i,.714,.184).lean(-i*.698);
            d.box(0,0,.031,.588,.232,.07,GOLD);
            d.box(0,.085,.09,.698,.214,.071,PINE);
            d.pop();
        }
        d.box(0,.906,.185,1.978,.171,.102,PINE);
        d.box(0,-.914,.213,2.692,.126,.212,GOLD);
        d.push(0,1.467,.157).lean(.785);
        d.box(0,0,0,.462,.462,.084,GOLD);
        d.box(0,0,.061,.382,.382,.073,BLUE);
        d.box(0,0,.134,.199,.199,.092,CANDLE);
        d.pop();
        for(int s:new int[]{-1,1}){
            d.box(.727*s,1.467,.157,.866,.049,.079,GOLD);
            d.box(.956*s,1.467,.204,.128,.122,.091,CANDLE);
            d.box(1.196*s,-1.46,.052,.352,.789,.127,TYRE);
            d.box(1.196*s,-1.386,.135,.138,.193,.134,GOLD);
        }
        d.box(0,-1.403,.063,1.844,.639,.093,DEEP);
        if(k>=1){
            // Four sliding drawers below the glass.
            for(int j=-3;j<4;j+=2){
                d.box(j*.224,-1.408,.117,.407,.448,.079,JADE);
                d.box(j*.224,-1.352,.178,.192,.087,.072,GOLD);
                d.box(j*.224,-1.378,.211,.104,.059,.045,TYRE);
            }
            for(int i=0;i<8;i++){
                double h=.026+.048*pow(.5+.5*cos(a*1.917+i*2.17),5);
                d.push(-.977+.282*i,.28+.38*abs(sin(i*4.917)),.23).lean(.785);
                d.box(0,0,0,h,h,.032,CANDLE);d.pop();
            }
        }
        // A sliced disc makes a crescent against the blue soundboard.
        d.push(-side*.661,.463+.053*sin(a*.257),.208);
        for(int i=-3;i<=3;i++){
            double r=sqrt(12.9-i*i)*.056;
            d.box(0,i*.056,0,2*r,.058,.031,CANDLE);
            if(i<3)d.box(-.081,i*.056+.035,.027,2*r,.057,.031,NIGHT);
        }
        d.pop();
        if(side>0){
            double x=.111+.591*sin(a*.32);
            d.push(x,-.383+.038*sin(a),.26).lean(.096*sin(a+.231));
            d.box(0,.281,0,.051,.815,.057,GOLD);
            d.box(0,0,.038,.846,.131,.076,SPINE);
            d.box(0,-.079,.036,.669,.081,.083,TYRE);
            d.box(0,.064,.082,.91,.04,.053,GOLD);
            d.box(.102,.651,.073,.22,.091,.035,FLAME);
            for(int i=0;i<6;i++){
                double v=.331-.05*i;
                d.box(-.041-v*.5,.136+i*.08,.037,v,.083,.044,CANDLE);
                if(i<4)d.box(.038+.411*v,.141+i*.08,.023,v*.84,.084,.044,JADE);
            }
            d.pop();
        }else{
            d.box(-.651,-.071,.198,.302,.764,.094,CANDLE);
            d.box(-.651,.115,.261,.346,.116,.053,SPINE);
            d.box(-.651,.416,.23,.306,.34,.078,TYRE);
            d.box(-.651,.425,.281,.234,.207,.046,GOLD);
            d.box(-.651+.064*sin(a),.425,.323,.086,.186,.049,CANDLE);
            for(int j=0;j<4;j++)d.box(-.651,.564+.057*j,.267,.44-.092*j,.061,.108,SPINE);
            for(int i=0;i<7;i++)d.box(-.582+.167*i,-.257-.029*i,.294,.175,.519-.058*i,.094,BLUE);
            int step=(int)(3+3.02*sin(a*.38));
            d.push(-.537+.167*step,.249-.058*step+.024*sin(a*3),.341);
            d.box(0,0,0,.158,.152,.073,TYRE);
            d.box(0,-.171,0,.191,.193,.073,SPINE);
            d.box(.093,-.241,.035,.099,.13,.059,SPINE);
            d.box(.159,-.092,0,.207,.056,.047,CANDLE);
            d.box(.284,-.135,.023,.129,.193,.062,FLAME);
            d.box(.284,-.13,.076,.064,.13,.05,CANDLE);
            d.pop();
        }
        int n=k==0?7:14;
        for(int j=0;j<n;j++){
            double y=-.59+.039*sin(a*1.135+j*1.291);
            d.box((j+.5-n*.5)*2.388/n,y,.398,2.41/n,.133,.06,j%2==0?WASH:SEA);
            if(k>0 && j%2==0)d.box((j+.5-n*.5)*2.388/n,y+.085,.419,.149,.024,.067,CANDLE);
        }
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
