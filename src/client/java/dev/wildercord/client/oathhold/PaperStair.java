package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** A book on the end of the stacks. The town folds back between the
 * leaves, the empty sheet turns, and the gate and lantern rise last.
 * The viewer can walk around it and watch the paper hinges. */
final class PaperStair {
    private PaperStair(){}
    private static final int CASE=0x87203a, BACK=0x461731, CREAM=0xffffde, PAPER=0xffdda2,
        EDGE=0xe5a855, GREEN=0x087766, LIGHTGREEN=0x38c48c, SHADE=0x16413c,
        GRASS=0x509539, MINT=0xa6d472, INK=0x2d1934;
    static void show(FairPaint d,double t,int k){
        double a=t%389;
        double close=span(a,236,284,320,381);
        double leaf=span(a,287,317,329,334);
        double door=span(a,203,218,224,253)+span(a,76,88,112,129);
        d.push(0,6.063,-.316);
        d.box(0,.089,0,.454,.414,2.517,BACK);
        d.box(0,.081,1.209,.462,.415,.308,GOLD);
        d.box(0,.242,1.34,.576,.181,.139,BRASS);
        for(int s:SIDE){
            d.push(0,.161,0).lean(s*.09);
            d.box(s*1.417,0,0,2.783,.187,2.606,CASE);
            d.box(s*1.417,.041,0,2.826,.052,2.648,BRASS);
            d.box(s*2.618,.051,1.114,.472,.24,.424,GOLD);
            d.box(s*2.656,.133,-1.173,.424,.114,.341,HONEY);
            for(int j=0;j<10;j++){
                double x=(j+.5)*.26;
                double high=.325+.13*sin(x*1.197);
                d.box(s*x,.096+high*.5,0,.262,high,2.432,PAPER);
                d.box(s*x,high+.097,0,.275,.081,2.47,CREAM);
                if(k==0)continue;
                d.box(s*x,high*.838,1.219,.262,.028,.034,EDGE);
                d.box(s*x,high*.544,1.219,.262,.024,.036,CREAM);
            }
            d.pop();
        }
        d.push(0,.223,1.428).lean(PI*.25);
        d.box(0,0,0,.48,.48,.117,GOLD);
        d.box(0,0,.06,.354,.354,.097,GREEN);
        d.box(0,0,.11,.272,.272,.068,LIGHTGREEN);
        d.pop();
        d.box(0,-.212,1.42,.116,.451,.11,GOLD);
        d.push(0,-.472,1.414).lean(PI*.25);d.box(0,0,0,.159,.159,.174,HONEY);d.pop();
        if(a>287 && a<317){
            d.push(0,.617,0).lean(.14+leaf*(PI-.28));
            for(int j=0;j<10;j++){
                d.push(j*.259+.142,.133*sin((j+.5)*.314),0).lean(.148*cos((j+.5)*.314));
                d.box(0,.009,0,.268,.049,2.363,CREAM);
                if(k>0)for(int i=-2;i<=2;i++)
                    d.box(0,.036,i*.364,.24,.019,.064,i==2?EDGE:0x9b6851);
                d.pop();
            }
            d.pop();
        }
        // Four folded terraces. A mast glued to each rises with it.
        double q=1-close;
        if(q>.005){
            for(int s:SIDE){
                d.push(.038*s,.764,-.309).lean(-s*close*.173);
                d.box(s*1.06,.096*q,0,2.162,.231*q,1.486,MINT);
                d.box(s*1.122,.187*q,0,1.968,.168*q,1.312,GRASS);
                d.box(s*1.124,.613*q,-.259,1.827,.711*q,.52,PAPER);
                d.box(s*.901,.983*q,-.252,1.676,.133*q,.639,HONEY);
                tower(d,s*1.864,.263*q,-.398,1.677,s<0?.862:.947,q,t+39*s,k,false);
                tower(d,s*.849,.242*q,-.727,s<0?2.712:2.293,.758,q,t+71*s,k,true);
                for(int j=0;j<4;j++){
                    d.push(s*(.695+.411*j),.13*q,.554+(j%2)*.269);
                    int c=(j+(s+1)/2)%2;
                    double r=(.767+.198*sin(j*7+s))*.5;
                    d.box(0,.181*q,0,.114,.434*q,.123,OXIDE);
                    d.box(0,.497*q,0,r,.448*q,r,c==0?GREEN:GRASS);
                    d.box(0,.729*q,0,r*.724,.381*q,r*.724,c==0?LIGHTGREEN:MINT);
                    d.pop();
                }
                d.pop();
            }
            tower(d,0,.963*q+.764,.06,2.131,1.16,q,t,k,true);
            // A curling flight from the bookmark into the highest gate.
            int n=k==0?9:24;
            for(int j=0;j<n;j++){
                double f=j/(double)n;
                double ang=.96*sin(2.764*f*PI);
                double x=.595*sin(2.644*f*PI);
                double y=.639+(1.9*f+.123)*q;
                d.push(x,y,1.268-.842*f).lean(-.137*ang).yaw(.461*ang);
                d.box(0,0,0,.579,.164*q,.251,0xd48d41);
                d.box(0,.063*q,0,.597,.062*q,.262,CREAM);
                for(int s:SIDE)d.box(s*.251,.134*q,0,.074,.151*q,.241,GOLD);
                d.pop();
            }
            d.box(0,.675+1.897*q,.481,.43,.609*q,.179,INK);
            for(int s:SIDE){
                d.push(s*.212,.698+1.891*q,.581).yaw(s*door*1.236);
                d.box(-s*.104,0,0,.215,.579*q,.089,GREEN);
                d.box(-s*.152,.029*q,.081,.074,.091*q,.072,HONEY);
                d.pop();
            }
        }
        d.pop();
        if(k==0)return;
        ladder(d,k);
        d.push(1.779,5.103,.68).yaw(.318);
        d.box(0,0,0,.448,.136,.311,OXIDE);
        d.box(-.091,.304,0,.071,.706,.073,GOLD);
        d.pop();
        for(int s:SIDE){
            d.push(s*2.485,4.773,.539);
            d.box(0,0,0,.41,.451,.277,OXIDE);
            d.box(0,.028,.139,.281,.297,.133,GOLD);
            d.pop();
        }
    }

    private static void tower(FairPaint d,double x,double y,double z,double h,double width,
                              double rise,double t,int k,boolean flag){
        d.push(x,y,z).scale(width,rise,width);
        d.box(0,h*.5,0,.703,h,.706,CREAM);
        d.box(0,.14,0,.757,.215,.77,PAPER);
        d.box(0,h-.076,0,.816,.188,.821,GOLD);
        for(int s:SIDE){
            d.box(s*.328,h*.519,.332,.098,h*.842,.096,PAPER);
            d.box(0,h-.418,.359,.129,.293,.052,INK);
            d.box(0,h-.454,.383,.066,.193,.047,HONEY);
            d.box(s*.361,h-.533,0,.036,.25,.093,GREEN);
        }
        d.push(0,h,0);
        for(int j=0;j<4;j++){
            double r=.959-.202*j;
            d.box(0,.086+j*.149,0,r,.198,r,j%2==0?GREEN:SHADE);
            if(k>0)d.box(0,.173+j*.149,0,r,.035,r,LIGHTGREEN);
        }
        d.box(0,.675,0,.134,.414,.135,GOLD);
        d.box(0,.86,0,.169,.136,.165,HONEY);
        if(flag && k>0){
            d.box(0,1.054,0,.043,.447,.043,BRASS);
            for(int j=0;j<6;j++)d.box(.044+.083*j,1.123+.04*sin(t*.148-j*.88),.041*sin(j*.842-t*.17),
                .098,.223-j*.019,.072,j%2==0?GREEN:LIGHTGREEN);
        }
        d.pop();d.pop();
    }
    private static void ladder(FairPaint d,int k){
        d.push(-2.471,2.091,.91).tip(-.091);
        for(int s:SIDE)d.box(s*.359,1.521,0,.122,3.18,.117,OXIDE);
        for(int i=0;i<7;i++){
            d.box(0,.323+i*.443,0,.747,.094,.097,0xa56a39);
            if(k>1)for(int s:SIDE)d.box(s*.353,.323+i*.443,.051,.064,.073,.048,GOLD);
        }
        d.pop();
    }
}
