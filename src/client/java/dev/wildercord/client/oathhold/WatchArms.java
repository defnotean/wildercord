package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GateQuarters;
import dev.wildercord.client.oathhold.HighBadges.Silk;
import static dev.wildercord.client.oathhold.WatchCabinet.*;

/** Tools are laid out in order of use. A smith is dressing the fuller
 * on the bench. Across the parapet a bowyer binds a set of flights. */
final class WatchArms {
    private WatchArms(){}
    private static final int EDGE=0xd9f8ff,FLAT=0x7691af,BUFF=0xc78341;

    /** Point toward +y. The guard lies at the origin. */
    static void sword(FairPaint d,Silk m,int lod){
        d.box(0,-.373,0,.114,.768,.115,m.shade());
        for(int i=0;i<=(lod>0?6:1);i++){
            d.push(0,-.074-.106*i,0).lean(-.336);
            d.box(0,0,0,.134,.047,.136,i==0?HONEY:BRASS);
            d.pop();
        }
        oval(d,GOLD,0,-.815,0,.148,.147,.113,7);
        if(lod>0)stone(d,m.stone(),0,-.817,.106,.171,.16);
        d.box(0,1.061,0,.222,2.121,.089,FLAT);
        for(int i:SIDE){
            d.box(.119*i,1.065,0,.046,2.132,.087,i<0?EDGE:SNOWCAP);
            shard(d,HONEY,COPPER,0,.021,.017,.586*i,.148,.024,.16,.111,lod>0);
        }
        shard(d,FLAT,EDGE,0,1.668,0,0,2.627,0,.286,.108,lod>0);
        d.box(0,.93,.046,.042,1.857,.048,PEACOCK);
        d.box(0,.018,0,.262,.299,.154,GOLD);
        stone(d,m.glass(),0,.048,.095,.173,.216);
    }
    static void crest(FairPaint d,GateQuarters q,Silk m,double t,int lod){
        for(int s:SIDE){
            d.push(1.012*s,-1.016,.033*s).lean(s*.739).scale(1.369);
            sword(d,m,lod);
            d.pop();
        }
        // Golden escutcheon with curved shoulders and a pointed foot.
        d.push(0,0,.251);
        for(int i=-8;i<=8;i++){
            double k=abs(i/8.),top=1.284-.247*sin(k*2.18);
            double bottom=-1.737+1.015*k*k+.42*k;
            double depth=.159*(1-k*k);
            d.box(i*.161,(top+bottom)/2,depth,.179,top-bottom,.273,GOLD);
            d.box(i*.161,(top+bottom)/2,depth+.113,.161,top-bottom-.216,.107,k==1?BRASS:m.shade());
            if(lod>0 && i%2==0){
                d.box(i*.161,top-.079,depth+.165,.063,.063,.081,LIGHT);
                d.box(i*.161,bottom+.071,depth+.165,.061,.068,.079,LIGHT);
            }
        }
        d.push(0,-.06,.337);
        if(lod>0)halo(d,.878,.036,20);
        HighBadges.badge(d,q.gate().face(),.783,t,lod);
        d.pop();d.pop();
    }
    static void rack(FairPaint d,Silk m,int seed,int lod){
        d.box(0,2.415,.029,1.943,4.814,.088,WALNUT);
        for(int i:SIDE)d.box(i*.906,2.448,.081,.094,4.943,.348,BEAD);
        for(double y:new double[]{.107,.789,3.147,4.824}){
            d.box(0,y,.11,1.887,.187,.264,BURL);
            d.box(0,y+.026,.222,1.87,.031,.095,GOLD);
        }
        d.push(0,.454,.146);
        drawer(d,1.637,.469,lod);
        d.pop();
        for(int j=-1;j<=1;j++){
            d.push(.543*j,.87,.281);
            if(floorMod(seed,3)==1 && j==0){
                d.push(0,.79,.051).scale(.797);
                sword(d,m,lod);
                d.pop();
            }else{
                double y=2.757+.126*floorMod(seed+2*j,3);
                d.box(0,y*.5,0,.09,y,.092,BUFF);
                shard(d,EDGE,FLAT,0,y-.221,0,0,y+.727,0,.264,.14,lod>1);
                d.box(0,y-.082,0,.183,.223,.178,GOLD);
                d.box(0,y-.226,0,.153,.1,.152,m.dye());
                if(lod>0)tassel(d,m.dye(),-.076,y-.161,.083,.499,.117);
                d.box(0,.167,0,.155,.328,.163,STEEL);
            }
            d.box(0,.019,0,.218,.091,.203,BRASS);
            d.pop();
        }
    }
    static void hammer(FairPaint d,double x,double z,double lean){
        d.push(x,1.173,z).yaw(lean);
        d.box(0,0,0,.673,.082,.091,BUFF);
        d.box(.287,.014,0,.225,.218,.458,STEEL);
        d.box(.289,.012,-.235,.232,.228,.067,FLAT);
        d.box(.29,.13,0,.121,.031,.096,GOLD);
        d.pop();
    }
    static void bench(FairPaint d,Silk m,boolean dark,int lod){
        d.box(0,1.012,0,7.081,.057,1.094,BURL);
        d.box(0,.92,.552,7,.049,.032,BRASS);
        d.box(0,1.06,0,3.783,.045,.872,m.shade());
        d.push(-.843,1.215,.029).tip(-PI/2).lean(-PI/2).scale(.893);
        sword(d,m,lod);
        d.pop();
        if(lod==0)return;
        for(int j=-3;j<=3;j++){
            d.push(j,.463,.511);
            drawer(d,.944,.831,lod);
            d.pop();
        }
        hammer(d,2.067,-.017,-.567);
        WatchOffice.lamp(d,-2.064,1.039,.164,dark,lod);
        for(int i=0;i<3;i++)d.box(-1.867,1.112,-.181-i*.081,.716,.134,.047,i==0?GOLD:FLAT);
    }
    static void bow(FairPaint d,Silk m,int lod){
        for(int s:SIDE){
            stem(d,BUFF,.697,6,0,0,0,.099,-.152,s*.347,0,.088,-.332,s*.983,0,.073,
                -.252,s*1.352,0,.067,.126,s*1.87,0,.028);
            d.line(.124,1.86*s,0,.476,0,0,.023,SILK);
            d.box(.11,1.851*s,0,.096,.119,.134,GOLD);
            if(lod>0)shard(d,m.glass(),GOLD,-.226,.733*s,.043,-.267,1.246*s,.07,.092,.041,false);
        }
        d.box(0,0,0,.23,.332,.173,m.dye());
        for(int s:SIDE)d.box(0,s*.173,0,.248,.051,.208,GOLD);
    }
    static void arrows(FairPaint d,Silk m,int seed,int lod){
        turn(d,9,BURL,0,.332,.96,.401,1.072,.368,1.076,.33,.793,.311);
        for(double y:new double[]{.12,.952})rim(d,y,.398,.071,.016,GOLD,8);
        for(int i=0;i<(lod>0?9:4);i++){
            double a=i*2.39996;
            d.push(0,.762,0).yaw(a).lean(.172+.154*sin(a*4));
            double y=1.167+.213*sin(2.1*(i+seed));
            d.box(0,y*.5,0,.05,y,.047,SILK);
            for(int s:SIDE)shard(d,i%2==0?m.dye():m.silk(),GOLD,0,y-.34,0,s*.129,y+.037,0,.09,.059,false);
            d.pop();
        }
    }
    static void draw(FairPaint d,GateQuarters q,Silk m,int rug,double t,boolean dark,int lod){
        GuardRooms.rug(d,0,1.132,1.315,9.575,rug,lod);
        d.push(0,3.83,-6.87);
        if(q.archive()){
            d.box(0,0,-.263,3.01,4.429,.267,WALNUT);
            for(int s:SIDE){
                d.push(.745*s,0,.035).scale(s,1,1);
                bow(d,m,lod);
                d.pop();
            }
            d.push(0,1.489,.148).scale(.681);
            WatchOffice.pennant(d,q,m,lod,t);
            d.pop();
        }else crest(d,q,m,t,lod);
        d.pop();
        for(int s:SIDE){
            d.push(2*s,5.504,-6.372).scale(.651);
            WatchOffice.pennant(d,q,m,lod,t+s*9);
            d.pop();
            d.push(2*s,0,-.51).yaw(-s*PI/2);
            for(int i=-1;i<=1;i++){
                d.push(i,.446,.529);
                drawer(d,.904,.812,lod);
                d.pop();
            }
            d.pop();
            if(q.archive()){
                d.push(2*s,1,-1.915);
                arrows(d,m,3*s,lod);
                d.pop();
                for(int i=-1;i<=1;i++){
                    d.push(2*s+.201*i,1.154,.11);
                    d.box(0,0,0,.047,.041,2.34,BUFF);
                    shard(d,FLAT,EDGE,0,0,.898,0,0,1.286,.138,.066,false);
                    d.box(0,0,-.991,.148,.052,.318,i==0?CLARET:SILK);
                    d.pop();
                }
            }else{
                d.push(2*s,1.148,-.916).tip(PI/2).scale(.783);
                sword(d,m,lod);
                d.pop();
                d.push(2*s,0,.989).yaw(PI/2);
                hammer(d,0,0,.279);
                d.pop();
            }
        }
        if(!q.archive()){
            glow(d);
            for(int i=-2;i<=2;i++){
                double p=(t*.043+i*.652)%1;
                d.box(.152*i+.06*cos(t*.08+i),1.363+.983*p,-5.856,.059,.177*(1-p),.053,i%2==0?FIRE:LIGHT);
            }
            WatchCabinet.lamplight(d,dark);
        }
    }
}
