package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.Procession;
import org.joml.Vector3f;

/** A bound copy for the reading at school. The paper hinge and the
 * wrist targets share a spine. The pupil turns a leaf before the
 * first line, traces the print, then looks up for the answer. */
final class PageHands {
    private PageHands(){}
    record Reader(int id,boolean speaksFirst,PlannedSpawn post) implements Procession {
        @Override public String name(){return "First Post";}
        @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.READER;}
        @Override public double local(double t){return t;}
        @Override public LoftFolk.Step step(double t){
            return new LoftFolk.Step(0,0,post.yaw(),speaksFirst?span(t,-4,14,129,156):span(t,7,31,89,104));
        }
        double talk(double t){
            return speaksFirst?span(t,38,40,94,98):span(t,98,101,148,154);
        }
        double bow(double t){
            return speaksFirst?.18*span(t,3,19,54,68)+.08*span(t,117,122,125,132)-.06*talk(t):
                .21*span(t,20,44,72,94)+.142*span(t,90,96,97,104)-.094*talk(t);
        }
        double gaze(double t){
            return speaksFirst?-.36*span(t,2,17,51,65)+.161*talk(t):
                -.16*span(t,17,29,67,82)+.122*talk(t)-.15*span(t,111,115,116,121);
        }
    }
    static double hinge(double t){return 1.16-1.017*span(t,3,20,133,151);}
    static double turn(double t){return step(t,21,38);}
    private static double pitch(double t){return -.921+.367*span(t,10,26,86,113)-.217*span(t,124,150,156,161);}
    private static double height(LampHands p){
        return p.lift()+15.87+3.288*span(p.t(),0,18,93,122)+.262*p.breath();
    }
    private static double depth(double t){return -6.56-1.19*span(t,7,21,127,151);}
    static Vector3f edge(LampHands p,int s,double yaw,double x,double y,double z){
        return new Vector3f((float)(s*x),(float)y,(float)z).rotateY((float)(s*yaw)).rotateX((float)pitch(p.t()))
            .add(0,(float)height(p),(float)depth(p.t()));
    }
    static Vector3f hand(LampHands p,Reader r,int s,boolean lead){
        double t=p.t(),talk=r.talk(t);
        if(!r.speaksFirst()){
            double nod=span(t,13,26,74,98),reply=lead?span(t,94,109,135,150):span(t,99,122,128,146);
            double x=6.34-2.021*nod+1.127*reply;
            double y=14.056+p.lift()+.28*p.breath()+nod*(lead?6.291:2.962)+
                (lead?7.966:3.388)*reply+talk*(.411+.629*sin(t*.376));
            double z=-2.46-nod*2.668-reply*(lead?3.525:3.324);
            return new Vector3f((float)(x*s),(float)y,(float)z);
        }
        // Only the turning hand follows the leaf. Release the page as
        // it crosses the fold. The other wrist carries the spine.
        var grip=edge(p,s,-hinge(t),4.067,-1.144,-.429);
        if(s>0){
            double flick=span(t,14,22,27,35);
            var target=edge(p,s,-hinge(t)-(PI-2*hinge(t))*turn(t),3.926,1.083,.834);
            grip.lerp(target,(float)flick);
            double trace=span(t,41,52,69,82);
            grip.lerp(edge(p,s,-hinge(t),2.56+.94*sin(.439*t),.978-.073*(t-51),1.266),(float)trace);
        }
        return grip;
    }
    static void book(FairPaint d,LampHands p,Reader r,int lod){
        if(!r.speaksFirst())return;
        double t=p.t(),v=span(t,-4,5,147,156);
        if(v<=0)return;
        double a=hinge(t),b=turn(t);
        boolean detail=lod>=1;
        int ink=INDIGO;
        d.push(0,height(p),depth(t)).tip(pitch(t)).scale(v);
        d.box(0,0,0,.641,6.327,.867,ink);
        for(int s:SIDE){
            d.push(0,0,0).yaw(-s*a);
            d.box(s*2.271,0,-.16,4.551,6.23,.446,ink);
            d.box(s*2.163,0,.282,4.251,5.969,.484,SILK);
            if(detail){
                for(int k:SIDE)d.box(s*2.175,k*2.797,-.424,4.154,.152,.167,HONEY);
                d.box(s*4.17,0,-.424,.165,5.658,.166,HONEY);
                d.box(s*1.672,1.97,.55,2.718,.289,.062,CLARET);
                for(int j=0;j<6;j++)d.box(s*2.069,1.236-.521*j,.55,j==5?2.044:3.234,.099,.059,LEAD);
                if(s>0){
                    d.push(2.29,.446,-.476).lean(PI/4);
                    d.box(0,0,0,2.16,2.16,.19,GOLD);
                    d.box(0,0,-.13,1.824,1.824,.12,CLARET);
                    d.box(0,0,-.244,1.007,1.007,.18,HONEY);
                    d.pop();
                    d.box(2.16,-1.468,-.467,2.931,.368,.184,SNOWCAP);
                }
            }
            d.pop();
        }
        if(detail){
            for(int i=-2;i<=2;i++)d.box(0,1.319*i,-.05,.768,.224,.997,GOLD);
            d.box(.1,-2.904,1,.371,2.117,.138,CORAL);
            if(b>0 && b<1){
                d.push(0,0,.652).yaw(-a-b*(PI-2*a));
                d.box(2.063,0,0,4.105,5.845,.091,SNOWCAP);
                d.box(1.759,1.833,0,2.619,.276,.193,CLARET);
                for(int i=0;i<6;i++)d.box(1.975,1.216-.521*i,0,i==5?1.396:3.089,.092,.144,LEAD);
                d.pop();
            }
        }
        d.pop();
    }
}
