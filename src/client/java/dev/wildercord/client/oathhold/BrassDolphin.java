package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** The shipwrights' cutaway at the southern edge of the wharf.
 * The existing wood and cloth remain solid. The billowing canvas fits
 * over the wool and the wave cams turn below the two gunwales. */
final class BrassDolphin {
    private BrassDolphin(){}
    static final int NAVY=0x15366c, RIVER=0x125093, MIST=0xcae6eb, FOAM=0x7adacb,
        CLOTH=0xf9edcf, RED=0xc22535, ROSE=0xf03b2a, OAK=0x7b4225,
        PLANK=0x9c5629, SHADOW=0x432330, LINE=0xa95223, WHITE=0xfffbec;
    static void show(FairPaint d,double t,int k){
        for(int s:SIDE){
            d.push(0,0,0).scale(s,1,s);
            canvas(d,t,k,s);
            d.pop();
            d.push(2.533*s,0,.5).yaw(s*PI*.5);
            side(d,t,k,s);
            d.pop();
            d.push(0,0,0).scale(s,1,1);
            int a=k==0?2:6;
            for(double z:new double[]{-3.714,4.712})
                rod(d,SHADOW,.049,0,11.87,0,1.181,4.455,z);
            if(k>0){
                for(int j=0;j<2;j++){
                    double z=j==0?-3.583:4.407;
                    rod(d,GOLD,.054,2.438,10.48,0,2.119,4.042,z);
                    for(int i=0;i<a;i++){
                        double v=.23+.118*i;
                        double w=1.985-.867*v;
                        double y=10.18-6.384*v;
                        rod(d,0xc27b39,.042,w,y,z*v,2.393-.311*v,y,z*v);
                    }
                    rod(d,0x90653d,.035,2.01,10.304,0,1.103,4.131,z);
                }
            }
            d.pop();
        }
        prow(d,k,t);
        d.push(0,4.632,-4.996).yaw(PI*.847).lean(.12).scale(.896);
        dolphin(d,k,t,true);
        d.pop();
        d.push(0,4.254,-4.187);
        d.box(0,.091,0,.255,.246,1.891,BRASS);
        d.box(0,.237,-.843,.376,.124,.127,HONEY);
        d.pop();
        d.push(0,12.079,0);flag(d,t,k);d.pop();
        d.push(0,8.893,5).yaw(.261).scale(.824);flag(d,t+21,k);d.pop();
        if(k>0){
            d.push(0,5.894,0);
            rim(d,0,.823,.179,.063,OXIDE,10);
            d.pop();
            d.push(0,9.453,5);
            turn(d,12,PLANK,-.06,.516,.294,.745,.309,.611,.061,.516);
            rim(d,.318,.768,.073,.041,GOLD,12);
            d.pop();
        }
    }
    // The dolphin originally read end-on from the gate. Mount it
    // across the bow on a gilded scroll with two rolling breakers.
    private static void prow(FairPaint d,int k,double t){
        d.push(0,0,-4.552).yaw(PI);
        d.box(0,3.392,0,3.014,1.394,.121,SHADOW);
        d.box(0,4.552,0,3.032,.883,.119,PLANK);
        d.box(0,4.897,.073,3.082,.144,.143,BRASS);
        d.box(0,4.918,.146,3.031,.054,.059,HONEY);
        d.box(0,4.067,.108,3.091,.122,.144,GOLD);
        d.box(0,3.722,.054,3.031,.43,.143,NAVY);
        d.box(0,3.488,.114,3.032,.072,.139,BRASS);
        d.box(0,3.247,.093,1.617,.289,.094,OAK);
        for(int s:SIDE){
            d.box(s*1.427,4.219,.137,.236,1.614,.186,OAK);
            for(double y:new double[]{3.532,4.059,4.934})d.box(s*1.425,y,.189,.28,.159,.237,GOLD);
            d.push(1.514*s,0,.013).yaw(s*.78);
            d.box(.673*s,3.416,-.049,1.476,1.568,.221,SHADOW);
            d.box(.672*s,3.677,.076,1.478,.531,.125,0x125389);
            d.box(.708*s,3.413,.169,1.405,.089,.097,BRASS);
            d.box(.713*s,4.033,.123,1.469,.142,.149,BRASS);
            d.box(.727*s,4.105,.134,1.487,.049,.176,HONEY);
            for(int j=0;j<3;j++){
                d.push(s*(.32+j*.387),3.696,.141).lean(.7854);
                d.box(0,0,0,.19,.19,.06,GOLD);
                if(k>0)d.box(0,0,.048,.104,.104,.041,NAVY);
                d.pop();
            }
            d.pop();
            for(int j=0;j<5;j++){
                double u=j/4.,x=s*(1.637-u*1.44);
                double wave=.119*sin(.16*t-3.1*u+s)+.254*cos(u*PI);
                d.push(x,2.846+wave,.19).lean(-.068*s*cos(.119*t-u));
                d.box(0,-.212,0,.426,.46,.178,NAVY);
                d.box(0,.137,0,.413,.559,.219,RIVER);
                d.box(0,.39,.045,.439,.201,.237,FOAM);
                d.box(s*.043,.465,.096,.384,.139,.238,WHITE);
                if(k>0){
                    d.box(-s*.116,.592,.022,.184,.151,.241,MIST);
                    d.box(-.087*s,.592,.061,.154,.141,.224,WHITE);
                }
                d.pop();
            }
        }
        d.push(0,3.654,.197);
        d.box(0,0,0,.641,.491,.127,NAVY);
        d.box(0,0,.117,.088,.603,.071,HONEY);
        d.box(0,.109,.117,.443,.078,.066,HONEY);
        for(int s:SIDE)rod(d,GOLD,.07,0,-.265,.129,.281*s,-.117,.129);
        d.pop();d.pop();
    }
    private static void canvas(FairPaint d,double t,int k,int s){
        int n=k==0?6:14;
        double wave=.071*sin(t*.108+s);
        double w=5.058/n;
        for(int i=0;i<n;i++){
            double x=-2.529+w*(i+.5);
            double z=.565+(.247+wave)*cos(x*.59);
            double curl=.171*sin(x*.594);
            d.push(x,8.008,z).yaw(curl);
            d.box(0,.048,0,w+.024,3.997,.135,CLOTH);
            d.box(0,.876,.063,w+.025,2.037,.044,i%3==1?0xf3e2cd:WHITE);
            double rise=.059*sin(t*.087+x*.66)-.062*cos(x*1.561);
            d.box(0,-.172+rise,.093,w+.027,.997,.052,NAVY);
            d.box(0,-.143+rise,.12,w+.028,.85,.037,i%4==0?0x2550af:0x2e5fc7);
            d.box(0,-1.934+rise,0,w+.027,.175,.231,MIST);
            d.box(0,-1.841+rise,.136,w+.027,.081,.036,WHITE);
            if(k>0 && i%2==1)d.box(w*.387,.114,.096,.018,3.467,.031,0xe9c894);
            d.pop();
        }
        for(int i=-2;i<=2;i++){
            d.box(i,10.071,.539,.118,.514,.173,0xb07c36);
            d.box(i,10.064,.633,.071,.283,.092,HONEY);
        }
        d.push(.116,8.321,.991+wave).scale(.989);
        dolphin(d,k,t,false);
        d.pop();
    }

    // The cast brass figure on the stem is the solid version of the
    // much thinner device stitched on the square sail.
    private static void dolphin(FairPaint d,int k,double t,boolean bow){
        double kick=.088*sin(t*.171);
        double thick=bow?1:.49;
        int n=k==0?6:10;
        d.push(0,0,0).scale(1,1,thick);
        stem(d,GOLD,.974,n,-1.42,-.958,0,.021,-1.29,-.676,0,.115,-.818,-.048,0,.226,
            -.342,.279,0,.328,.256,.431,0,.426,.743,.396,0,.381,1.04,.298,0,.303,
            1.178,.176,0,.123,1.454,.102,0,.091,1.523,.053,0,.021);
        plume(d,BRASS,HONEY,-.186,.489,-.073,-.695,1.154,-.063,.451,.131,k>0);
        for(int s:SIDE){
            plume(d,HONEY,BRASS,-1.285,-.786,0,-1.392+.546*s,-1.312+s*kick,.068*s,.333,-s*.127,k>0);
        }
        for(int s:SIDE){
            if(s<0 && !bow)continue;
            d.push(0,0,0).scale(1,1,s);
            stem(d,LIGHT,.83,6,-.933,-.276,.098,.006,-.201,.036,.247,.103,
                .468,.163,.283,.137,.934,.123,.192,.041,1.237,.104,.069,.029);
            plume(d,BRASS,HONEY,.535,.265,.309,-.035,-.277,.493,.367,.101,k>0);
            d.box(.841,.392,.371,.169,.163,.072,SHADOW);
            d.box(.889,.434,.423,.058,.051,.027,WHITE);
            if(k>0)stem(d,LIGHT,.67,5,-.296,.541,.176,.012,.059,.748,.153,.038,
                .439,.773,.157,.041,.779,.684,.151,.011);
            d.pop();
        }
        d.pop();
    }

    static void flag(FairPaint d,double t,int k){
        d.box(0,.671,0,.127,1.934,.129,OXIDE);
        d.box(0,1.704,0,.257,.266,.258,HONEY);
        d.box(0,1.892,0,.09,.161,.093,GOLD);
        int n=k==0?5:13;
        for(int i=0;i<n;i++){
            double a=i/(double)n,b=(i+1.)/n;
            double x=.038+2.045*a,u=.038+2.045*b;
            double z=.232*a*sin(10*a-t*.181),w=.232*b*sin(10*b-t*.181);
            double y=1.094+.144*a*cos(5*a-t*.137);
            double v=1.094+.144*b*cos(5*b-t*.137);
            double h=.683-.232*a;
            for(int s:SIDE){
                double cut=max(0,a-.643)*.516;
                beam(d,i%4==0?ROSE:RED,.067,h*.536,x,y+s*(h*.24+cut),z,u,v+s*(h*.24+cut),w);
            }
            if(k>0)rod(d,BRASS,.044,x,y+h*.488,z,u,v+h*.488,w);
        }
    }

    private static void side(FairPaint d,double t,int k,int s){
        d.box(0,3.944,0,8.358,.241,.207,SHADOW);
        d.box(0,4.042,.071,8.351,.105,.182,GOLD);
        d.box(0,2.627,-.021,8.178,.094,.076,PLANK);
        for(int j=-3;j<=3;j++){
            d.box(j*1.127,3.461,.02,.184,.878,.113,0x5f3524);
            if(k>0)d.box(j*1.127,3.321,.096,.087,.081,.132,BRASS);
            double x=j*1.197;
            double cycle=sin(t*.127+x*s);
            d.push(x,2.493,.141).yaw(.029*cycle);
            d.box(0,-.15,0,1.214,.66,.284,NAVY);
            d.box(0,.189,.065,1.203,.124,.192,RIVER);
            double e=.16*cycle+.246;
            d.push(0,e,0).lean(.091*cycle);
            for(int i=-2;i<=2;i++){
                double a=i*.243;
                double h=i<0?.837+.231*i:.828-.467*i+.107*i*i;
                d.box(a,h*.5-.104,0,.272,h,.282,i<0?RIVER:0x18779b);
                d.box(a,h-.066,.041,.267,.144,.346,i==2?FOAM:WHITE);
            }
            d.box(.229,.745,.066,.294,.173,.299,MIST);
            if(k>1)d.box(.287,.647,.114,.157,.107,.207,WHITE);
            d.pop();d.pop();
        }
        for(int end:SIDE){
            d.push(end*2.109,3.694,.263);
            int n=k==0?8:16;
            for(int j=0;j<n;j++){
                d.push(0,0,0).lean(j*PI*2/n);
                d.box(0,.391,0,PI*.918/n+.081,.171,.164,(j*8/n)%2==0?ROSE:CLOTH);
                d.pop();
            }
            d.pop();
            d.push(2.681*end,2.037,.229);
            for(int i:SIDE)rod(d,OAK,.134,i*.519,0,0,0,1.006,-.193);
            if(k>0)d.box(0,.974,-.062,.259,.17,.179,BRASS);
            d.pop();
            d.box(end*4.034,3.842,-.338,1.092,.32,.271,SHADOW);
            d.box(end*4.034,4.012,-.338,1.097,.111,.287,BRASS);
        }
    }
}
