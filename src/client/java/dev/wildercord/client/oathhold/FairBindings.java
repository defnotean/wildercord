package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Book bindings, the little hanging lamps and the three canopies.
 * The counter's outside face is positive Z. The road is below Y=1. */
final class FairBindings {
    private FairBindings(){}
    private static final int BARK=0x522534, WINE=0x90213d, PINE=0x00736a, LILAC=0x973c9e,
        GRAPE=0x532258, CORNFLOWER=0x244b98, CURRY=0xe4861d, CREAM=0xffe6a2;
    private static final int[] COLORS={PINE,CURRY,LILAC,WINE,CORNFLOWER,GRAPE};
    static int cloth(int i){return COLORS[floorMod(i,COLORS.length)];}
    static void book(FairPaint d,int dye,double t,int k){
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).lean(.172*s);
            d.box(s*.221,.025,0,.464,.062,.642,dye);
            d.box(s*.217,.088,0,.418,.078,.593,SILK);
            if(k>0){
                d.patch(s*.227,.128,0,.409,.576,SNOWCAP);
                d.patch(s*.258,.133,-.211,.19,.023,WINE);
                for(int j=0;j<5;j++)d.patch(s*.238,.134,-.117+.069*j,j==4?.21:.275,.014,BARK);
                if(s==1)d.patch(.079,.138,.177,.033,.393,WINE);
            }
            d.pop();
        }
        d.box(0,.06,0,.064,.153,.646,dye);
        if(k<1)return;
        double u=t/103.-floor(t/103.);
        if(u<.249){
            double a=.188+2.763*step(u,0,.249);
            d.push(0,.142,0).lean(a);
            d.box(.211,0,0,.404,.012,.556,CREAM);
            d.pop();
        }
    }
    static void volume(FairPaint d,int dye,int k){
        d.box(0,.078,0,.58,.103,.428,SILK);
        d.box(0,.079,.218,.625,.141,.073,dye);
        for(int s:new int[]{-1,1}){
            d.box(0,.077+s*.064,0,.632,.025,.467,dye);
            if(k>0)d.box(s*.211,.081,.258,.033,.138,.024,GOLD);
        }
        if(k>0)d.box(0,.077,.262,.204,.059,.017,CREAM);
    }
    static void pile(FairPaint d,int i,int n,int k,double tilt){
        for(int j=0;j<n;j++){
            d.push(.024*sin(j+i),.155*j,0).yaw(tilt*sin(j*2.710+i));
            volume(d,cloth(i-j*7),k);
            d.pop();
        }
    }
    static void lamp(FairPaint d,double x,double y,double z,double sway,int k){
        d.push(x,y,z).lean(sway);
        d.box(0,-.151,0,.041,.317,.041,COPPER);
        d.box(0,-.537,0,.286,.423,.286,0xffed8b);
        for(int s:new int[]{-1,1}){
            d.box(0,-.532+.253*s,0,.392,.089,.392,GOLD);
            if(k>0)for(int v:new int[]{1,-1})d.box(.151*s,-.527,.151*v,.036,.446,.036,COPPER);
        }
        if(k>0){
            d.push(0,-.277,0).yaw(.785);
            turn(d,4,COPPER,0,.286,.097,.087,.095,.011);
            d.pop();
            d.push(0,-.784,0).lean(.785);
            d.box(0,0,0,.118,.118,.118,GOLD);
            d.pop();
        }
        d.pop();
    }
    static void canopy(FairPaint d,int dye,int second,double w,double length,double t,int k){
        int m=(int)round(w/.512);
        double r=w/m;
        double slope=.373;
        for(int j=0;j<m;j++){
            double x=(j-(m-1)/2.)*r;
            int c=(j&1)==1?second:dye;
            d.push(x,0,0).tip(slope);
            d.box(0,.011,length*.5,r+.002,.103,length,c);
            if(k>0)d.box(0,.066,length*.932,r,.016,.042,CANDLE);
            d.pop();
            double y=-sin(slope)*length;
            d.push(x,y,cos(slope)*length).tip(-.058+.067*sin(.08*t+.532*j));
            d.box(0,-.136,0,r,.332,.066,c);
            d.box(0,-.316,0,r,.043,.076,GOLD);
            if(k>0){
                d.push(0,-.315,0).lean(.785);
                d.box(0,0,0,.127,.126,.094,CANDLE);d.pop();
            }
            d.pop();
        }
    }
    static void booth(FairPaint d,int i,double t,int k){
        int dye=i==0?WINE:i==1?CURRY:GRAPE;
        int silk=i==0?LILAC:i==1?CREAM:0xe55898;
        glow(d);
        d.push(0,4.983,-.561);
        canopy(d,dye,silk,5.26,2.012,t,k);
        d.pop();
        d.box(0,1.538,.541,5.018,.898,.098,dye);
        d.box(0,1.99,.083,5.12,.103,1.176,BARK);
        d.box(0,2.049,.113,5.056,.034,1.143,GOLD);
        d.box(0,1.172,.588,5.073,.086,.047,GOLD);
        for(int j=-1;j<=1;j++){
            if(j==0){
                d.push(0,2.067,.169).scale(.984);
                book(d,cloth(i+4),t,k);
            }else{
                d.push(j*1.257,2.068,.128).yaw(.149*j);
                pile(d,i+(j<0?1:0),j<0?i+2:4-i,k,.247);
            }
            d.pop();
            if(k>0){
                d.push(j*1.548,1.521,.605).lean(PI/4);
                d.box(0,0,0,.373,.373,.031,GOLD);
                d.box(0,0,.031,.232,.232,.025,silk);d.pop();
            }
        }
        for(int s:new int[]{-1,1}){
            int side=i==1?BARK:dye;
            d.box(s*2,3,.181,.211,2.007,.206,side);
            for(double y:new double[]{2.203,3.782})d.box(s*2,y,.184,.258,.116,.255,GOLD);
            if(k>0)lamp(d,1.932*s,4.226,1.029,.091*sin(.086*t+s),k);
        }
    }
}
