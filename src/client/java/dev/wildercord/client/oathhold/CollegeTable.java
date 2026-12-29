package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;
import static dev.wildercord.client.oathhold.ShopBench.*;

/** The observatory keeps a ground-floor table in the booksellers'
 * street. The sun and each of the four planets have their own axle. */
final class CollegeTable {
    private CollegeTable(){}
    private static final int PLUM=0x682889,PETROL=0x115158;
    static void stall(FairPaint d,int trade,int tint,double t,int k){
        switch(trade){
            case 0 -> codex(d,tint,t,k);
            case 1 -> cures(d,t,k);
            case 2 -> spheres(d,t,k);
            default -> scrolls(d,t,k);
        }
    }
    private static void stack(FairPaint d,int n){
        for(int i=0;i<n;i++){
            int c=i%2==0?PETROL:PLUM;
            d.push(0,.141+.281*i,0).yaw(.237*cos(9*i));
            d.box(0,0,0,.697,.208,.427,PAPER);
            d.box(0,0,.217,.702,.222,.116,c);
            for(int s:PAIR){
                d.box(0,.114*s,0,.755,.061,.554,c);
                d.box(.291*s,0,.278,.033,.239,.033,GOLD);
            }
            jewel(d,0,0,.291,.076,.093,BRIGHT,GOLD);
            d.pop();
        }
    }
    private static void pen(FairPaint d,double t,int k){
        turn(d,8,PETROL,0,.194,.304,.217,.391,.117,.451,.096);
        rim(d,.446,.148,.063,.037,GOLD,8);
        plume(d,SNOWCAP,HEM,0,.392,0,.467+.065*cos(t*.06),1.424,0,.338,.141,k>0);
        rod(d,HEM,.017,0,.354,.041,.412,1.369,.048);
    }
    private static void codex(FairPaint d,int tint,double t,int k){
        d.push(-1.056,0,.041);stack(d,4);d.pop();
        d.push(1.067,0,.099);pen(d,t,k);d.pop();
        d.push(.06,.671,.011).tip(-.437);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1).yaw(-.148);
            d.box(.393,0,-.146,.806,1.296,.104,PLUM);
            d.box(.383,0,0,.743,1.202,.209,HEM);
            d.box(.394,0,.057,.712,1.184,.187,PAPER);
            d.box(.398,.05,.163,.621,.897,.028,tint);
            if(k>0){
                d.push(.37,.133,.197).scale(.81);
                halo(d,.246,.021,12);
                for(int j=0;j<8;j++){
                    d.lean(PI*.25);
                    d.box(0,.182,.023,.021,.361,.026,GOLD);
                }
                d.pop();
                for(int j=0;j<4;j++)d.box(.389,-.194-.051*j,.197,.459-.052*j,.019,.021,LEMON);
            }
            glint(d,.391,.114,.199,.144+.047*cos(t*.081),LEMON);
            d.pop();
        }
        d.box(.01,-.588,.206,.127,.287,.037,CALYPSO);
        d.pop();
    }
    private static void cures(FairPaint d,double t,int k){
        d.box(0,.741,-.131,2.729,.101,.476,TRIM);
        for(int s:PAIR)d.box(s*1.25,.376,-.183,.144,.737,.169,WOOD);
        for(int i=0;i<8;i++){
            int color=switch(i){
                case 0->BLUE;
                case 1->0x09dfca;
                case 2->0xeb28bc;
                case 3->0x71c718;
                case 4->VIOLET;
                case 5->0xdf193c;
                case 6->0x21c052;
                default->0xff9d16;
            };
            double scale=i>3?1.12:.884;
            int n=k>0?7:5;
            d.push(((i%4)-1.5)*.581,i>3?.787:0,i>3?-.118:.197).scale(scale);
            if(i%3==0)turn(d,n,color,0,.193,.071,.241,.324,.218,.431,.086);
            else turn(d,n,color,0,.149,.19,.25,.278,.236,.362,.181,.427,.089);
            turn(d,n,brighten(color,93),.423,.086,.551,.073,.573,.102,.604,0);
            rim(d,.548,.116,.042,.014,GOLD,n);
            d.box(0,.633,0,.155,.099,.146,TRIM);
            if(k>0){
                rod(d,SNOWCAP,.035,-.159,.176,.161,-.086,.349,.143);
                d.box(.111,.201,.219,.067,.055,.056,brighten(color,167));
                glint(d,.104,.167+.209*((t*.016+.376*i)%1),.224,.052,0xfffdeb);
            }
            d.pop();
        }
        d.push(1.231,0,.364);
        turn(d,7,IRON,0,.119,.251,.237,.253,.162,.126,.066);
        rod(d,SILVER,.079,0,.16,.018,.233,.532,-.086);
        d.pop();
    }
    private static void spheres(FairPaint d,double t,int k){
        d.push(-.839,0,-.016);
        turn(d,9,GOLD,0,.409,.062,.409,.153,.124,.304,.083);
        d.push(0,.839,0).lean(-.354);
        halo(d,.629,.052,k>0?15:10);
        d.push(0,0,0).yaw(t*.025);
        oval(d,ROYAL,0,0,0,.569,.569,.569,k>0?12:8);
        rim(d,0,.592,.063,.043,GOLD,13);
        if(k>0)for(int j=0;j<6;j++){
            d.yaw(PI/3);
            halo(d,.568,.018,15);
            glint(d,0,j%2==0?.144:-.155,.561,.089,BRIGHT);
        }
        d.pop();d.pop();d.pop();
        d.push(.281,0,.072);stack(d,1);
        d.push(0,.293,0);
        turn(d,7,COPPER,0,.253,.079,.237,.097,.071,.838,.046,.849,0);
        for(int j=0;j<(k>0?4:2);j++){
            double x=.208+.093*j,h=.26+j*.13;
            d.push(0,0,0).yaw(.9+1.74*j+t*(.048-.008*j));
            bend(d,GOLD,.031,0,h*.42,0,x,h*.42,0,x,h,0);
            oval(d,j%2==0?BLUE:BRIGHT,x,h,0,.097,.103,.097,6);
            d.pop();
        }
        glint(d,0,.961,.015,.306,GOLD);
        oval(d,GOLD,0,.956,.011,.174,.174,.168,7);
        d.pop();d.pop();
        d.push(1.128,0,-.061);
        for(int j=0;j<3;j++){
            d.yaw(PI*2/3);
            rod(d,WOOD,.073,.289,.044,0,0,.921,0);
        }
        d.push(0,.932,0).yaw(.874).tip(1.021);
        scope(d,k);
        d.pop();d.pop();
    }
    static void scope(FairPaint d,int k){
        int n=k>0?8:6;
        turn(d,n,WOOD,-.411,0,-.393,.114,0,.131,.067,.166,.474,.187,.474,0);
        for(int j=0;j<4;j++)rim(d,j*.284-.391,.142+j*.027,.079,.014,GOLD,n);
        turn(d,n,BLUE,.481,.181,.51,.121,.536,0);
    }
    private static void scrolls(FairPaint d,double t,int k){
        for(int i=0;i<3;i++){
            d.push(-.669,.269+(i==2?.453:0),i==0?-.249:i==1?.267:.003).yaw(.22+i*.086).lean(-PI/2);
            turn(d,9,PAPER,-.696,.117,-.696,.256,.706,.256,.706,.165,.569,.165);
            for(int s:PAIR){
                rim(d,.66*s,.261,.031,.013,HEM,9);
                rim(d,.195*s,.265,.134,.018,CLARET,9);
            }
            jewel(d,0,.193,.263,.093,.104,BRIGHT,COPPER);
            d.pop();
        }
        d.push(1.106,0,.021);stack(d,1);
        d.push(0,.283,0).scale(.747);pen(d,t,k);d.pop();d.pop();
        d.push(.401,0,.227);
        turn(d,9,GOLD,0,.198,.064,.206,.114,.097,.196,.061);
        turn(d,7,OXIDE,.187,.068,.476,.142,.571,.094,.589,0);
        d.pop();
        d.push(.341,0,-.196);
        turn(d,8,GOLD,0,.237,.081,.23,.183,.063,.662,.043,.737,.177);
        turn(d,8,SILK,.727,.141,1.183,.149,1.183,0);
        stem(d,BRIGHT,.883,6,0,1.16,0,0,0,1.264,0,.091,.061*sin(t*.221),1.466,0,.003);
        d.pop();
    }
}
