package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

import org.joml.Vector3f;


/** Each crew's oilskin, tools and catch. All endpoints are in arm
 * space, so the rope stays attached even when a diver turns to talk. */
final class PierWork {
    private PierWork(){}
    static boolean show(FairPaint d,DockHand f,Vector3f h,Vector3f l,Vector3f m,
                        double t,int s,int detail,double work,double lift,LampHands frame){
        int c=f.vessel().paint,r=f.vessel().edge,ink=tone(c,136);
        boolean wet=f.job()==DockHand.Job.DIVER || f.job()==DockHand.Job.SHRIMP;
        boolean inScene=WickHands.active(frame) && frame.expression()!=null;
        if(inScene)d.push(0,14.18+lift,0).rotate(frame.spine()).push(0,-.12,0);
        else d.push(0,14.06+lift,0);
        d.box(0,-.161,0,8.741,1.552,5.041,ink);
        d.box(0,.264,0,8.869,.558,5.074,r);
        d.box(s*1.519,-.181,-2.585,1.276,1.373,.508,GOLD);
        d.box(s*1.519,-.181,-2.867,.667,.721,.232,OXIDE);
        for(int k:SIDE){
            rod(d,k==s?r:c,.936,k*3.517,6.721,-2.043,k*1.663,.491,-2.245);
            if(detail>0)rod(d,c,.79,k*3.42,6.671,1.982,-k*1.91,-.582,2.282);
        }
        if(wet){
            d.box(0,-2.672,-2.69,8.221,4.075,.59,c);
            d.box(0,-4.315,-2.97,8.319,.654,.476,r);
        }
        if(detail>0){
            d.box(-3.552*s,-1.328,-2.519,2.57,2.784,1.334,OXIDE);
            d.box(-3.552*s,-.758,-3.191,2.613,1.181,.548,COPPER);
            d.box(-3.552*s,-.992,-3.571,.751,.524,.34,GOLD);
        }
        if(f.job()==DockHand.Job.DIVER && SecondWick.actor(f))WickHands.lining(d,frame.settlement(),detail);
        d.pop();
        if(inScene){
            d.pop();
            WickHands.draw(d,frame,f,l,h,detail);
            return true;
        }
        switch(f.job()){
            case HAUL->{
                d.push(m.x,m.y,m.z).lean(atan2(s*(h.y-l.y),s*(h.x-l.x)));
                d.box(0,0,0,9.679,6.447,6.526,RUSSET);
                for(int i:SIDE){
                    d.box(3.526*i,0,0,.913,6.814,6.817,r);
                    d.box(0,2.521*i,0,9.862,.737,6.642,OXIDE);
                }
                d.box(0,0,-3.319,3.14,3.084,.431,c);
                d.box(0,0,-3.573,1.177,2.007,.294,GOLD);
                d.pop();
            }
            case WINCH->{
                rod(d,OXIDE,.698,h.x,h.y-2.635,h.z,h.x+s*1.627,h.y+4.667,h.z-1.498);
                d.box(h.x+s*1.393,h.y+4.511,h.z-1.413,1.919,2.631,3.94,STEEL);
                d.box(h.x+s*1.393,h.y+4.54,h.z-3.271,2.294,2.919,.682,BRASS);
                d.push(l.x,l.y+.891,l.z-.592).yaw(.332*s);
                WingShop.gear(d,2.698,t*.025,7,COPPER,GOLD,detail>1?1:0);d.pop();
            }
            case DIVER->{
                d.push(m.x,m.y,m.z-.72);
                oval(d,BRASS,0,0,0,3.764,4.146,3.663,detail>0?10:6);
                d.box(0,0,-3.231,4.221,3.991,1.41,GOLD);
                d.box(0,0,-3.777,3.711,3.423,1.149,PEACOCK);
                for(int k:SIDE)d.box(k*.771,0,-4.387,.319,3.513,.249,COPPER);
                d.box(0,-3.49,0,7.192,.997,7.119,OXIDE);d.pop();
            }
            case FRUIT,SHRIMP->{
                d.push(l.x,l.y,l.z-.492).scale(4.119);
                turn(d,8,OXIDE,-.37,0,-.29,.717,.281,1,.39,.991,.391,0);
                rim(d,.17,1,.227,.08,GOLD,8);
                if(f.job()==DockHand.Job.FRUIT){
                    for(int i=-1;i<=1;i++)oval(d,i==0?HONEY:FIRE,i*.409,.44,.131*i,.347,.372,.359,6);
                }else MarketPacks.fish(d,0xf3905e,detail);
                d.pop();
                if(f.job()==DockHand.Job.FRUIT){
                    oval(d,FIRE,h.x,h.y+.618,h.z,1.729,1.817,1.671,7);
                    d.box(h.x+.459,h.y+2.438,h.z,1.614,.614,1.241,MOSS);
                }else{
                    rod(d,COPPER,.417,h.x,h.y+1.349,h.z,h.x-s,h.y-3.881,h.z+.62);
                    d.box(h.x-s,h.y-3.713,h.z+.421,2.263,1.17,1.74,CORAL);
                }
            }
            case SOUND->{
                double x=h.x+sin(.141*t+f.id())*work*2.287;
                bend(d,CANDLE,.296,l.x,l.y,l.z,m.x,m.y-3.819,m.z,h.x,h.y,h.z);
                rod(d,CANDLE,.267,h.x,h.y,h.z,x,h.y-8.969,h.z);
                d.push(x,h.y-9.346,h.z);
                turn(d,7,STEEL,-1.125,0,-1.125,1.319,.49,.87,1.038,0);
                rim(d,-.821,1.246,.497,.072,BRASS,7);d.pop();
            }
            case LENS->{
                bend(d,STEEL,.316,h.x-1.82,h.y-2.384,h.z,h.x,h.y+.147,h.z,h.x+1.953,h.y-2.384,h.z);
                d.box(h.x,h.y-4.371,h.z,3.918,4.328,3.944,LIGHT);
                for(int k:SIDE)d.box(h.x,h.y-4.367+2.343*k,h.z,4.62,.843,4.637,OXIDE);
                rod(d,CANDLE,.42,l.x,l.y-2.267,l.z,l.x+s,l.y+3.459,l.z-.781);
                d.box(l.x+s,l.y+3.565,l.z-.781,.883,1.274,1.43,FIRE);
            }
            case LOAN->{
                d.push(l.x,l.y,l.z).tip(.34).yaw(.26*s);
                d.box(0,0,0,6.452,1,6.51,c);
                d.box(0,.447,0,5.971,.739,5.749,SILK);
                for(int j=-1;j<=1;j++)d.box(0,.845,j,3.741,.14,.346,OXIDE);
                d.pop();
                rod(d,DARK,.324,h.x+1.772*s,h.y+3.46,h.z,h.x-1.132*s,h.y-1.834,h.z);
                d.box(h.x+1.946*s,h.y+3.951,h.z,1.348,2.573,.431,SNOWCAP);
            }
        }
        return true;
    }
}
