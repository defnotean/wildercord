package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.PostHouse;
import dev.wildercord.world.sites.oathhold.RelayHand;

/** The brass handle falls before the water arrives. Little crowns at
 * the surface are timed to the ends of the individual streams. */
final class OatCart {
    private OatCart(){}
    static void drop(FairPaint d,double r){
        d.push(0,0,0).scale(r);
        turn(d,8,JADE,-.74,0,-.631,.411,-.364,.533,.039,.496,.877,0);
        d.box(-.174,-.188,.521,.092,.281,.071,SNOWCAP);
        d.pop();
    }
    private static void bucket(FairPaint d,double x,double y,double z,double w,boolean full,int lod){
        d.push(x,y,z).scale(w);
        int n=lod==2?10:7;
        turn(d,n,RUSSET,0,.33,.812,.448,.812,.371,.078,.281,.078,0);
        rim(d,.16,.361,.083,.026,STEEL,n);
        rim(d,.769,.454,.091,.027,STEEL,n);
        if(full)band(d,.672,.366,.671,0,SKY,n);
        for(int s:SIDE){
            rod(d,BRASS,.036,.438*s,.692,0,.363*s,.936,.429);
            rod(d,BRASS,.036,.363*s,.936,.429,0,.996,.501);
        }
        d.pop();
    }

    private static void pump(FairPaint d,RelayHand groom,double t,int lod){
        double cycle=groom.pumpBeat(t);
        double arm=groom.handle(t);
        double flow=span(cycle,8,13,21,31);
        d.push(-.751,1.072,1.564).scale(.609);
        turn(d,8,COPPER,0,.254,.09,.249,.168,.124,.9,.118,1,.161,1.144,.172,1.212,0);
        rim(d,.275,.163,.09,.031,GOLD,8);
        rim(d,.881,.151,.067,.022,CANDLE,8);
        d.push(0,1.066,0).lean(arm);
        rod(d,GOLD,.069,-.163,0,0,.543,.094,0);
        rod(d,RUSSET,.118,.5,.087,0,.847,.121,0);
        d.pop();
        d.box(.337,.787,0,.667,.156,.161,BRASS);
        d.box(.619,.732,0,.164,.26,.164,GOLD);
        if(flow>.02){
            double start=.611-.024*(1-flow);
            for(int i=0;i<3;i++){
                double p=i*.039+.601,z=.047*(i-1);
                d.line(p,start,z,p+.019*cos(cycle*.63+i),-.258,z+.573,.014+.02*flow,i==1?LIGHT:JADE);
            }
        }
        for(int j=0;j<5;j++){
            double v=cycle-11-j*3;
            if(v<=0 || v>=13)continue;
            double a=j*2.29;
            d.box(.693+.018*v*cos(a),-.258+.108*v-.008*v*v,.586+.019*v*sin(a),.049,.067,.053,SNOWCAP);
        }
        d.pop();
        bucket(d,.964,1.042,2.137,.807,true,lod);
        bucket(d,-3.05,1.01,-.96,.944,false,lod);
    }

    static void draw(FairPaint d,PostHouse a,int dye,int lod,double t,boolean night){
        for(int k:SIDE){
            d.box(k,1.027,2,1.059,.135,1.105,0xad6541);
            d.box(k,.491,2.534,1.018,.951,.115,dye);
            d.box(k,.958,2.597,1.091,.081,.078,GOLD);
            if(lod>0){
                d.push(k,.534,2.674);
                drop(d,.421);
                d.pop();
            }
        }
        d.box(0,.354,2.567,1,.42,.144,PAIL);
        d.box(0,.876,2.558,1.02,.21,.11,HONEY);
        if(lod>0)pump(d,RelayHand.get(2*a.ordinal()+2),t,lod);
        d.push(3.019,1.477,2.586).scale(.811);
        d.box(0,0,0,1.128,.556,.131,0x694333);
        if(lod>0){
            for(int i=-1;i<2;i++){
                plume(d,i==0?CANDLE:HONEY,BRASS,.169*i,-.179,.097,.309*i,.158,.11,.181,.17*i,true);
            }
        }
        d.pop();
        // A pair of striped horse rugs, hung over a spar to dry.
        d.box(5.513,1.166,2.01,3.504,.121,.15,0x80452d);
        for(int i:SIDE){
            d.push(5.541+.774*i,1.268,2.077).tip(.052*sin(t*.079+i));
            d.box(0,0,0,1.465,.098,.472,dye);
            d.box(0,-.464,.212,1.465,1.012,.064,dye);
            for(int s:SIDE)d.box(.615*s,-.474,.252,.068,.963,.043,GOLD);
            d.box(0,-.823,.26,1.467,.069,.06,HONEY);
            if(lod>0)stone(d,i==1?SKY:JADE,0,-.381,.27,.357,.447);
            d.pop();
        }
        d.stallLight(night);
    }
    private static final int PAIL=0x384857;
}
