package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** Bamboo hoops, fluted dough, the copper boiler and fish packed in ice.
 * Times are world ticks. Steam drifts independently above each pot. */
final class BambooWork {
    private BambooWork(){}
    private static final int MALT=0xe59748, HIDE=0xae5126, BAMBOO=0xffcb7e,
        CREAM=0xfff3ce, PEA=0x65902e, PEPPER=0xf73f20, PLATE=0x21497e;
    static void steam(FairPaint d,double t,double base,int k){
        if(k==0)return;
        int n=k==1?3:6;
        for(int j=0;j<n;j++){
            double a=(t*.0187+j/(double)n);
            double u=a-floor(a),v=t*.043+2.49*j;
            double x=.124*cos(v+1.73*u)*u+.068*sin(5.51*u+v);
            double w=(.022+.062*sin(PI*u))*(k==1?1:1.27);
            d.push(x,base+.641*u,.099*sin(v)).lean(.597*sin(v*1.133+u)).yaw(v);
            d.box(0,0,0,w*1.23,w*(j%2==0?2.06:1.39),w,u<.71?SNOWCAP:0xcac0d2);
            d.pop();
        }
    }
    static void bun(FairPaint d,int k){
        int n=k==0?5:k==1?7:10;
        turn(d,n,CREAM,-.027,.044,-.019,.081,.059,.099,.097,.065,.112,.031,.137,0);
        if(k==2)for(int j=0;j<6;j++){
            d.push(0,0,0).yaw(j*PI/3);
            rod(d,SNOWCAP,.021,0,.066,.087,.029,.119,.029);
            d.pop();
        }
    }
    static void stack(FairPaint d,int layers,boolean open,double t,int k){
        int n=k==0?7:k==1?11:15;
        for(int j=0;j<layers;j++){
            double y=.199*j;
            band(d,y,.361,y+.192,.366,j%2==0?MALT:0xf4a557,n);
            band(d,y-.016,.365,y+.038,.373,HIDE,n);
            if(k>0){
                band(d,y+.123,.371,y+.161,.369,BAMBOO,n);
                for(int i=0;i<(k==1?3:8);i++){
                    d.push(0,y+.083,0).yaw(2*PI*i/8+j*2.49);
                    d.box(0,0,.369,.037,.123,.018,(i&1)==0?HIDE:BAMBOO);
                    d.pop();
                }
            }
        }
        band(d,0,0,0,.361,HIDE,n);
        double top=layers*.199;
        rim(d,top,.384,.042,.017,BAMBOO,n);
        if(open){
            band(d,top,.381,top,0,PEA,n);
            for(int j=0;j<6;j++){
                d.push(0,top+.032,0).yaw(j*PI/3);d.push(0,0,.211);
                bun(d,k);d.pop();d.pop();
            }
            d.push(0,top+.117,0).scale(1.26);
            bun(d,k);d.pop();steam(d,t,top+.221,k);
        }else{
            turn(d,n,MALT,top,.369,top+.083,.297,top+.092,0);
            d.box(0,top+.12,0,.212,.063,.061,HIDE);
        }
    }
    static void bowl(FairPaint d,int dye,double t,int k,boolean hot){
        int n=k==0?7:12;
        turn(d,n,dye,0,0,0,.159,.104,.258,.241,.297);
        rim(d,.226,.298,.048,.017,GOLD,n);
        band(d,.232,.284,.212,0,hot?0xeb8d3f:PLATE,n);
        d.push(.086,.251,.077);bun(d,k);d.pop();
        d.push(-.095,.241,-.04).scale(.813);bun(d,k);d.pop();
        if(k>0)for(int j=0;j<6;j++){
            d.push(0,.25,0).yaw(j*1.067);
            d.box(.151,.004,-.078,.068,.034,.043,j==3?PEPPER:PEA);d.pop();
        }
        if(hot)steam(d,t,.381,k);
    }
    static void pantry(FairPaint d,double t,int k,boolean front){
        if(front){
            d.push(-2.31,3.063,.08);stack(d,2,true,t,k);d.pop();
            d.push(1.78,3.064,-.21).scale(.84);stack(d,4,true,t+17,k);d.pop();
            d.push(2.292,3.064,.181).scale(.71);stack(d,2,false,t,k);d.pop();
            d.push(-1.546,3.066,.257).scale(.811);bowl(d,PLATE,t+38,k,true);d.pop();
            d.box(0,3.09,.092,1.762,.073,.769,0xbf6535);
            d.box(.036,3.125,.032,1.651,.012,.668,0xffd390);
            for(int j=0;j<4;j++){
                d.push(.706,3.16,j*.171-.185).scale(.85);
                bun(d,k);d.pop();
            }
            d.push(-.398,3.13,.118).scale(1,.149,1.36);
            if(k>0)oval(d,CREAM,0,0,0,.286,.128,.212,9);
            d.pop();
            d.push(-3,2.019,-1);
            boiler(d,t,k);d.pop();
        }else{
            d.push(-1.254,3.062,-.117).scale(.93);
            stack(d,3,false,t,k);d.pop();
            d.push(.845,3.062,.112);
            bowl(d,PLATE,t+14,k,true);d.pop();
            d.push(.019,3.062,.029).scale(.93);
            bowl(d,0x981832,t+32,k,true);d.pop();
            d.push(-.642,3.065,-.207);tea(d,k);d.pop();
        }
    }
    static void tea(FairPaint d,int k){
        int n=k==2?15:8;
        oval(d,PLATE,0,.172,0,.251,.186,.221,n);
        rim(d,.321,.165,.049,.016,GOLD,n);
        turn(d,n,PEACOCK,.338,.158,.393,.059,.43,.054,.441,0);
        bend(d,GOLD,.034,-.196,.234,0,-.169,.496,0,0,.607,0,.162,.495,0,.206,.241,0);
        bend(d,PLATE,.092,.172,.129,.008,.309,.225,0,.352,.336,0);
    }
    private static void boiler(FairPaint d,double t,int k){
        int n=k==0?7:k==1?11:17;
        d.box(0,2.782,.573,.752,2.286,.239,0xb15327);
        d.box(0,1.265,.715,.894,.652,.202,DARK);
        d.box(0,1.246,.821,.717,.471,.027,0xff5524);
        for(int x=-2;x<=2;x++){
            double h=.211+.177*cos(.284*t+x*.759);
            d.box(x*.122,1.016+h*.5,.839,.113,h,.028,CANDLE);
            d.box(x*.124,1.268,.886,.035,.515,.072,STEEL);
        }
        d.push(0,1.579,.601);
        turn(d,n,RUSSET,-.07,0,-.061,.541,.027,.551,.275,.426,.511,.219,.634,.171);
        rim(d,.019,.571,.094,.036,GOLD,n);
        if(k>0){
            rim(d,.562,.223,.076,.03,COPPER,n);
            for(int i=-3;i<=3;i++){
                d.push(0,0,0).yaw(.312*i);
                d.box(0,.106,.51,.049,.051,.051,CANDLE);d.pop();
            }
        }
        d.pop();
    }
    static void catchBox(FairPaint d,double t,int k){
        d.box(0,2.472,0,1.092,.936,1.042,0x582229);
        d.box(0,2.97,0,1.109,.089,1.088,0x9d5034);
        d.box(0,3.018,0,.935,.02,.926,0x98c3eb);
        for(int i:new int[]{-1,1}){
            d.box(.434*i,2.477,-.542,.091,.83,.042,0xb75635);
            d.box(.434*i,2.828,-.579,.119,.127,.045,GOLD);
        }
        for(int i=-1;i<=1;i++){
            d.push(i*.293,3.057,0).yaw(.056*i+.061).tip(-.126);
            oval(d,i==1?0x25568f:0x4779b2,0,0,.002,.125,.101,.344,7);
            d.box(.079,.051,-.204,.062,.059,.047,INK);
            d.push(0,0,.329).yaw(PI/4);d.box(0,0,0,.185,.058,.185,0x3285a1);d.pop();
            if(k>0)for(int j=0;j<3;j++)d.box(0,.094,.061*j-.082,.138,.027,.031,SILK);
            d.pop();
        }
    }
    private static final int INK=0x160f23;
}
