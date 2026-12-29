package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;

/** A street-side workbench at waist height. The display is set back
 * so the bench hand has the front edge. Cloth fasteners and braid
 * identify a trade even under the overhang, at the end of the day. */
final class ShopBench {
    private ShopBench(){}
    static final int WOOD=0x794135,TRIM=0xbd7242,HEM=0xe6a449,SLATE=0x393452,
        IRON=0x687089,SILVER=0xc2cddd,PAPER=0xffedba,AZURE=0x263dc4;
    static void bench(FairPaint d,GuildLane l,int i,double t,int k){
        if(k>0)valance(d,l,i,t,k);
        counter(d,l,i,t,k);
    }
    static void counter(FairPaint d,GuildLane l,int i,double t,int k){
        int road=l.road(),m=l.trade(i);
        base(d,road,k);
        d.push(0,2.086,-.076);
        int tint=stripe(l,i);
        t=GuildLane.work(i,t);
        switch(road){
            case 0 -> RoyalNeedle.stall(d,m,tint,t,k);
            case 1 -> HarnessRack.stall(d,m,tint,t,k);
            case 2 -> CollegeTable.stall(d,m,tint,t,k);
            default -> SeaCounter.stall(d,m,tint,t,k);
        }
        d.pop();
    }
    private static void valance(FairPaint d,GuildLane l,int i,double t,int k){
        int ink=backing(l.road()),light=stripe(l,i);
        for(int j=-2;j<=2;j++){
            int tint=j%2==0?light:l.road()==1?ink:SILK;
            d.push(j,4.089,1.522).tip(.035*sin(t*.074+j*.895)).scale(1,Math.abs(j)==2?.78:.481,1);
            d.box(0,-.159,0,.998,.364,.039,tint);
            d.box(0,-.376,0,.754,.173,.048,tint);
            d.box(0,-.47,0,.546,.129,.048,tint);
            d.box(0,-.245,.031,.997,.034,.039,GOLD);
            d.box(0,-.164,.032,.997,.016,.043,BRIGHT);
            if(k>1){
                jewel(d,0,-.351,.047,.094,.133,j%2!=0?light:ink,ROYAL);
                if(Math.abs(j)==2)tassel(d,light,0,-.533,0,.244,.172*sin(t*.082+j));
            }
            d.pop();
        }
        for(int s:PAIR){
            d.box(2*s,3.815,.221,.431,.121,.845,WOOD);
            d.box(2*s,2.737,0,.37,.116,.389,GOLD);
            bend(d,WOOD,.104,2*s,2.753,0,2*s,3.551,.883,2*s,3.96,1.302);
            d.box(2*s,3.668,1.339,.084,.761,.079,COPPER);
        }
    }
    private static void base(FairPaint d,int road,int k){
        int dye=switch(road){
            case 0->0x193895;
            case 1->0x941522;
            case 2->0x612c8e;
            default->0x05647c;
        };
        d.box(0,1.51,0,3.063,.927,1.063,road==1?STEEL:WOOD);
        for(int j=-5;j<=5;j++)d.box(j*.249,1.508,.532,.233,.943,.037,road==1?SLATE:j%2==0?0x65312b:0x522934);
        d.box(0,1.989,0,3.154,.173,1.156,road==1?IRON:TRIM);
        d.box(0,2.058,0,3.181,.057,1.173,road==1?SLATE:WOOD);
        for(int s:PAIR){
            d.box(s*1.413,1.481,.559,.163,.941,.116,WOOD);
            d.box(s*1.413,1.919,.597,.161,.169,.093,COPPER);
            if(k>0)d.box(s*1.413,1.919,.654,.093,.082,.037,GOLD);
            if(k>0 && road!=1)tassel(d,HEM,s*1.274,1.828,.664,.428,.043*s);
        }
        d.box(0,1.791,.598,2.487,.483,.085,dye);
        for(int j=0;j<4;j++){
            double w=2.467-.601*j;
            d.box(0,1.524-.068*j,.619,w,.081,.068,dye);
            if(k>0 && j==3)d.box(0,1.285,.667,w,.035,.034,GOLD);
        }
        if(road==2)d.box(0,1.643,.681,.683,.687,.041,SNOWCAP);
        if(k>0)for(int s:PAIR){
            d.push(0,0,.684).scale(s,1,1);
            rod(d,GOLD,.032,.304,1.281,0,1.228,1.49,0);
            rod(d,HEM,.028,.31,1.323,0,1.22,1.538,0);
            if(road==1 || road==3){
                for(int i=0;i<5;i++){
                    double x=.224+.202*i;
                    bend(d,COPPER,.054,x,1.712,0,x+.096,1.616,.033,x+.208,1.702,0);
                    bend(d,GOLD,.048,x,1.673,.025,x+.096,1.799,0,x+.208,1.672,.04);
                }
            }else{
                rod(d,GOLD,.029,.18,1.564,.029,1.09,1.858,.02);
                for(int j=0;j<3;j++){
                    double x=.281+j*.237,y=1.586+j*.082;
                    plume(d,BRIGHT,GOLD,x,y,.044,x+.063,y+.204,.05,.108,.24,false);
                    plume(d,GOLD,GOLD,x,y,.047,x+.181,y-.087,.05,.103,.09,false);
                }
            }
            d.pop();
        }
        d.push(0,1.685,.724);
        if(road==0){
            for(int j=0;j<7;j++){
                d.lean(PI*2/7);
                d.box(0,.137,.031,.132,.143,.089,j%2==0?CLARET:HIBISCUS);
            }
            jewel(d,0,0,.092,.113,.116,CORAL,CLARET);
        }else if(road==1)jewel(d,0,0,0,.221,.241,0xe01e2c,CLARET);
        else{
            if(road==3)halo(d,.217,.034,k>0?14:7);
            for(int j=0;j<8;j++){
                d.lean(PI*.25);
                plume(d,j%2==0?GOLD:HEM,BRIGHT,0,0,.044,0,j%2==0?.333:.201,.062,.127,0,false);
            }
            jewel(d,0,0,.113,.074,.097,CALYPSO,PINE);
        }
        d.pop();
    }
    static void buckle(FairPaint d,double x,double y,double z,double w,double h){
        d.push(x,y,z).scale(w,h,w);
        for(int s:PAIR){
            d.box(0,.5*s,0,1.134,.135,.121,GOLD);
            d.box(.5*s,0,0,.114,1,.114,GOLD);
        }
        d.box(.33,0,.061,.54,.135,.111,BRIGHT);
        d.pop();
    }
}
