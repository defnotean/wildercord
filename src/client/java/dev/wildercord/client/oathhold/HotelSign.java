package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** From the brick street the bow of the key reads as a flower. Up
 * close the five smaller keys rock at different rates below it.
 * All porters' luggage uses the same corner plates and paper tags. */
final class HotelSign {
    private HotelSign(){}
    static final int CLARET=0x8e112c, BLOOM=0xe92540, PINK=0xff798c,
        CREAM=0xffedc6, BROWN=0x643424, EDGE=0x311629, GREEN=0x12392c,
        MOSS=0x459934, IRON=0x222233, TEAL=0x0b7975, AQUA=0x41b7a4;

    static void show(FairPaint d,double t,int k){
        double cycle=t%217;
        // A cut-glass rosette and four teeth in a square ward.
        d.push(0,9.057,3.264).lean(-.278+.019*sin(t*.039)).tip(.337);
        key(d,k);
        double r=span(cycle,81,96,101,128);
        if(r>.01)glint(d,-2.911+.612*r,.762,.297,.419*r,LIGHT);
        r=span(cycle,99,116,121,144);
        if(r>.01)glint(d,2.314+.221*r,.214,.327,.295*r,LIGHT);
        d.pop();
        for(int s:SIDE){
            d.push(s*2.03,7.303,3.342);
            bend(d,RIM,.173,0,0,-1.187,0,.141,0,0,.887,0);
            d.box(0,.203,.01,.229,.287,.24,GOLD);
            d.box(0,.29,.111,.363,.126,.171,HONEY);
            d.pop();
            d.push(s*4,8.518,3);
            turn(d,k==0?6:10,GOLD,-.154,.286,.161,.228,.306,.106,.687,.061,.845,0);
            d.pop();
        }
        // Finish the canopy above the actual stone arch.
        d.box(0,5.649,4.47,10.846,.128,.198,0x12625c);
        d.box(0,5.563,4.507,10.85,.077,.156,HONEY);
        for(int i=-2;i<=2;i++){
            for(int j=-3;j<=3;j++){
                double x=2*i+.284*j;
                double y=5.039+.366*pow(j/3.,2)+sin(t*.087+x*.6)*.019;
                d.push(x,y,4.569).tip(.044*sin(t*.052+x*.55));
                d.box(0,(5.504-y)*.5,0,.292,5.593-y,.114,abs(j)<3?CLARET:0xb11d2c);
                d.box(0,-.179,.004,.293,.415,.101,CREAM);
                d.box(0,-.392,.039,.294,.059,.078,BRASS);
                d.pop();
            }
            if(k==0)continue;
            d.push(i*2,4.36+(i%2==0?.065:0),3.988).lean(.112*sin(t*(.086+i*.0062)+i));
            d.box(0,.191,0,.026,.52,.025,BRASS);
            smallKey(d,abs(i),k);
            d.pop();
        }
        for(int i=-5;i<=5;i+=2){
            d.push(i,5.353,4.642);
            d.box(0,.104,0,.271,.469,.188,BRASS);
            d.push(0,0,.122).tip(PI*.5);
            turn(d,8,GOLD,-.142,.17,.061,.189,.101,.104,.139,0);
            d.pop();
            d.box(-.028,.083,.263,.074,.07,.027,LIGHT);
            d.pop();
            if(i==5 || k==0)continue;
            for(int j=0;j<6;j++){
                double u=i+j/3.,v=u+1./3;
                rod(d,HONEY,.039,u,4.829-.531*sin(PI*j/6),3.98,
                    v,4.829-.531*sin(PI*(j+1)/6),3.98);
            }
        }
        if(k==0)return;
        for(int s:SIDE){
            d.push(4*s,1.011,3);
            pillar(d,k,s);d.pop();
            d.push(5.532*s,3.083,3);
            turn(d,9,GOLD,-.176,.305,.051,.41,.092,.376);
            for(int i=0;i<4;i++){
                double a=i*PI*.5;
                rose(d,.248*cos(a),.206+.113*sin(i+2*s),.287*sin(a),i,s,k);
            }
            d.pop();
        }
        for(int i=0;i<3;i++){
            d.push(-4.865,1.015+i*.608,1.982).yaw(.117+.173*i);
            luggage(d,i==0?CLARET:i==1?TEAL:BROWN,1.655-i*.173,k);
            d.pop();
        }
        d.box(2,2.046,2,.973,.071,1.046,EDGE);
        d.push(2.086,2.104,2.036);
        turn(d,10,BRASS,0,.232,.076,.227,.194,.162,.216,.045);
        d.box(0,.255,0,.11,.097,.109,HONEY);
        d.pop();
    }

    private static void key(FairPaint d,int k){
        int n=k==0?8:k==1?12:16;
        d.push(-1.849,0,0);
        d.push(0,0,0).tip(PI*.5);
        turn(d,n,OXIDE,-.169,.419,.058,.443,.172,.358,.214,.318,.215,0);
        d.pop();
        for(int j=0;j<4;j++){
            d.push(0,0,0).lean(j*PI*.5);
            rod(d,HONEY,.185,0,.284,0,0,.693,0);
            d.push(0,.962,0);
            if(k==0){
                for(int i=0;i<8;i++){
                    double a=i*PI*.25,b=a+PI*.25;
                    rod(d,GOLD,.245,.613*cos(a),.613*sin(a),0,.613*cos(b),.613*sin(b),0);
                }
            }else halo(d,.616,.274,n);
            d.pop();
            d.push(.556,.565,.136).lean(PI*.25);
            d.box(0,0,0,.261,.293,.261,BRASS);
            d.box(.047,0,.127,.159,.153,.093,HONEY);
            d.pop();
            if(k>0){
                for(int i=0;i<9;i++){
                    double a=i*.46,b=a+.46;
                    double r=.433-.039*i;
                    rod(d,GOLD,.096,r*cos(a),.998+r*sin(a),.027,
                        (r-.039)*cos(b),.998+(r-.039)*sin(b),.027);
                }
            }
            d.pop();
        }
        d.push(0,0,.177);
        if(k>0)sun(d,.649,12);
        else d.box(0,0,0,.554,.547,.239,HONEY);
        d.pop();
        d.pop();
        d.push(-.537,0,0).lean(-PI*.5);
        turn(d,n,0xe48921,0,.203,.412,.216,.706,.354,3.708,.263,3.914,.332,4.091,.188,4.092,0);
        for(double x:new double[]{.261,.661,.871,1.316,3.633,3.884}){
            rim(d,x,x<.531?.341:.37,.184,.05,GOLD,n);
        }
        d.box(-.174,2.443,.201,.094,2.481,.112,LIGHT);
        d.pop();
        d.box(.635,.081,.321,1.023,.087,.091,HONEY);
        // Brass web with a pair of square openings.
        d.box(2.573,-.317,0,1.503,.326,.362,GOLD);
        d.box(2.558,-.853,.011,1.539,.274,.344,BRASS);
        for(int j=-1;j<=1;j++){
            double x=2.56+.616*j;
            d.box(x,-.681,0,.321,1.346-.217*abs(j),.36,BRASS);
            d.box(x,-.668,.19,.318,1.288-.217*abs(j),.057,HONEY);
            d.box(x-.119,-.64,.237,.064,1.214-.217*abs(j),.049,LIGHT);
        }
        d.box(2.563,-.819,.177,1.389,.132,.053,HONEY);
    }

    static void smallKey(FairPaint d,int n,int k){
        if(k==2)halo(d,.136,.061,8);
        else d.box(0,0,0,.25,.267,.068,HONEY);
        d.box(0,-.317,0,.061,.383,.062,HONEY);
        d.box(.061,-.423,0,.146,.063,.054,GOLD);
        d.box(.058,-.511,0,.147,.059,.055,GOLD);
        if(n==1)d.box(0,-.221,0,.11,.053,.096,LIGHT);
        if(n==2)d.box(0,-.34,0,.097,.049,.09,BRASS);
    }

    private static void pillar(FairPaint d,int k,int side){
        for(double h:new double[]{.194,1.038,1.815,3.316,3.895}){
            d.box(0,h,0,1.113,.143,1.113,0x965124);
            d.box(0,h+.053,0,1.127,.117,1.132,GOLD);
            if(k>1)d.box(0,h+.109,0,1.136,.036,1.138,HONEY);
        }
        for(int i=0;i<13;i++){
            double a=(i-2)*.362*side;
            d.push(.458*sin(a),.623+i*.192,.493+.134*cos(a)).lean(a);
            d.box(0,0,0,.22,.296,.202,i%2==0?GREEN:MOSS);
            d.pop();
            if(i%2==0 && k>1 || i%6==0)rose(d,.537*sin(a),.648+i*.192,.591+.099*cos(a),i,side,k);
        }
    }
    private static void rose(FairPaint d,double x,double y,double z,int i,int s,int k){
        d.push(x,y,z).lean(.128*i*s).yaw(s*.283);
        d.box(-.064,-.098,-.089,.372,.148,.19,MOSS);
        d.box(0,0,0,.238,.247,.218,0x9b213c);
        for(int j=0;j<4;j++){
            d.push(0,0,0).lean(j*PI*.5);
            d.box(0,.101,.079,.149,.146,.129,(i+j)%3!=0?BLOOM:PINK);
            d.pop();
        }
        if(k>1)d.box(.031,.029,.159,.118,.073,.067,CREAM);
        d.pop();
    }
    static void luggage(FairPaint d,int dye,double width,int k){
        d.push(0,.303,0).scale(width,1,1);
        d.box(0,-.032,0,1,.525,.709,dye);
        d.box(0,.122,0,1.009,.072,.739,0x461b27);
        d.box(0,.21,0,1,.164,.701,dye);
        for(int s:SIDE){
            d.box(s*.293,0,0,.074,.598,.722,BROWN);
            d.box(s*.294,.047,.364,.082,.077,.035,GOLD);
            if(k>0){
                d.box(s*.293,-.176,.361,.024,.205,.022,BRASS);
                for(int j:SIDE){
                    d.box(s*.452,j*.227,0,.091,.132,.747,0xaa581e);
                    d.box(s*.451,j*.226,.367,.098,.147,.036,HONEY);
                    if(k>1)d.box(s*.443,j*.207,.397,.013,.022,.014,BROWN);
                }
            }
        }
        d.box(0,.103,.379,.102,.178,.068,GOLD);
        d.box(0,.106,.417,.027,.072,.014,IRON);
        d.push(-.13,-.119,.381).lean(-.27);
        d.box(0,0,0,.166,.194,.017,CREAM);
        if(k>0){
            d.box(-.036,-.082,.014,.049,.064,.018,BLOOM);
            for(int i=0;i<3;i++)d.box(.011,.059-.043*i,.013,.104-.013*i,.018,.012,0xb6744c);
        }
        d.pop();d.pop();
    }

    // The trolley is drawn relative to the porter. If interrupted or
    // hailed the person and the load stop together.
    static void trolley(FairPaint d,double travel,int k){
        d.box(0,.215,0,1.012,.194,.87,EDGE);
        d.box(0,.269,0,1.063,.079,.894,GOLD);
        for(int s:SIDE){
            for(int j:SIDE){
                d.push(.414*s,.109,j*.314).yaw(PI*.5).lean(travel);
                d.box(0,0,0,.173,.173,.098,IRON);
                d.lean(PI*.25);
                d.box(0,0,0,.171,.176,.096,IRON);
                d.box(0,0,0,.079,.079,.128,GOLD);
                d.pop();
            }
            d.push(s*.476,.254,.028);
            d.box(0,.676,0,.066,1.391,.061,GOLD);
            d.box(0,.506,0,.083,.659,.082,BRASS);
            if(k>0)for(int j=0;j<6;j++){
                double a=j*PI/12,b=a+PI/12;
                rod(d,GOLD,.071,s*.476*(cos(a)-1),1.359+.467*sin(a),0,
                    s*.476*(cos(b)-1),1.359+.467*sin(b),0);
            }
            d.pop();
        }
        d.box(0,2.11,.028,.131,.133,.128,HONEY);
        d.push(.013,.304,0);luggage(d,CLARET,.855,k);d.pop();
        d.push(.048,.901,.002).yaw(.07);luggage(d,TEAL,.716,k);d.pop();
        d.push(-.091,1.502,.026).scale(.78,.51,.76);luggage(d,0x974820,.707,k);d.pop();
    }
}
