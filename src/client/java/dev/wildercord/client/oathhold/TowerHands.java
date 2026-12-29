package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.GateHours;
import dev.wildercord.world.sites.oathhold.BridgeTurn;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.LEDGER;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.LENS;
import org.joml.Vector3f;

/** Hold the work still in the support hand. The other wrist draws
 * across the object, turns it or strikes it. On the crossing the two
 * sentries lift matching gauge rings before they speak to each other. */
final class TowerHands {
    private TowerHands(){}
    private static double stroke(GateHours f,double t){
        double u=(t+f.offset())%34;
        return span(u,1,16,17,23);
    }
    static double bow(GateHours f,double t,double work,int scene){
        if(scene!=0){
            double lift=BridgeTurn.lift(scene);
            double nod=BridgeTurn.speaking(scene)?-.099*lift:.058*BridgeTurn.gesture(scene);
            return work*(.044+.03*sin(t*.127+f.id())+nod);
        }
        double v=f.visit(t),b=sin(t*.209+f.id());
        double pose=switch(f.job()){
            case LEDGER -> .214+.053*b-.318*v;
            case BOW -> .113+.102*b;
            case SWORD -> .096+.041*b;
            case COOK -> .246+.09*b-.113*v;
            case LINEN -> .171+.072*b;
            case SMITH -> .317-.412*stroke(f,t);
            case SKY,LENS -> -.189+.42*v;
            case ROPE,BRASS -> .167+.093*b-.213*v;
            case DRUM -> -.126+.174*v;
        };
        return work*(pose-.138*f.call(t));
    }
    static double gaze(GateHours f,double t,int scene){
        if(scene!=0){
            double answer=BridgeTurn.gesture(scene);
            return BridgeTurn.speaking(scene)?.092*answer:-(BridgeTurn.test(scene)?.149:.054)*answer;
        }
        double v=f.visit(t);
        if(f.job()==GateHours.Job.SKY || f.job()==LENS)return .335-.702*v;
        if(f.job().crossing())return .251*v-.235;
        return -.273+.451*f.call(t)+(f.job()==LEDGER?.517*v:0);
    }
    static Vector3f hand(LampHands p,GateHours f,int s,boolean lead){
        int scene=p.settlement();
        double w=p.work(),t=p.t(),v=scene==0?f.visit(t):1;
        double b=sin(t*.213+f.id()),c=cos(t*.213+f.id());
        double g=scene==0?f.call(t):BridgeTurn.speaking(scene)?BridgeTurn.gesture(scene):0;
        double x=6.37,y=14.183+.233*p.breath(),z=-2.112+s*p.speed()*cos(p.stride())*3.269;
        double u=4.21,r=19.83,h=-7.163;
        switch(f.job()){
            case LEDGER -> {
                u=lead?1.763+1.529*b:2.92;
                r=lead?21.126+.531*c+4.437*v:18.916+4.402*v;
                h=lead?-7.454-.381*b:-7.094;
            }
            case SWORD -> {
                u=lead?4.103-1.017*c:4.863;
                r=lead?19.053+1.341*b:20.146+.167*p.breath();
                h=lead?-7.384:-7.754;
            }
            case BOW -> {
                u=lead?2.833+1.218*b:3.648;
                r=lead?21.884+.921*c:19.252+1.364*v;
                h=lead?-6.614-1.698*b:-7.828;
            }
            case ROPE,BRASS -> {
                u=lead?4.309+1.476*c-2.098*v:4.912;
                r=lead?22.581+3.064*b*(1-v)+2.916*v:18.447-1.212*b;
                h=lead?-7.764-.641*c:-5.786;
            }
            case COOK -> {
                u=lead?2.552+1.651*c:2.919;
                r=lead?21.632+.901*b-1.256*v:18.252;
                h=lead?-7.261-1.625*b:-7.567;
            }
            case LINEN -> {
                u=3.932+(lead?1:-1)*1.263*b;
                r=20.624+(lead?1:-1)*1.041*c;
                h=-7.353+.834*b;
            }
            case SMITH -> {
                double up=stroke(f,t);
                u=lead?3.876+2.521*up:2.476;
                r=lead?20.054+8.684*up:18.791+.228*b;
                h=lead?-7.313+3.627*up:-7.775;
            }
            case LENS -> {
                u=lead?2.683+.471*c:2.651;
                r=lead?25.393-4.619*v:22.248-2.549*v;
                h=lead?-5.393:-7.969;
            }
            case SKY -> {
                u=lead?5.341+2.861*b:3.281;
                r=lead?25.764+.911*c-3.981*v:19.981-1.163*v;
                h=lead?-7.017:-6.217;
            }
            case DRUM -> {
                u=lead?6.34+1.311*b:2.386;
                r=lead?21.723+2.074*c:19.913;
                h=lead?-6.768:-6.152;
            }
        }
        if(scene!=0 && f.atDrum()){
            // The working hand leads a demonstration. The spare hand
            // keeps the line steady even when the captain turns to look.
            double lift=BridgeTurn.lift(scene),test=BridgeTurn.test(scene)?lift:0;
            boolean boss=f.job()==GateHours.Job.DRUM;
            double sway=sin(t*.072+f.id());
            u=lead?(boss?5.8:3.84)+.33*sway-.76*lift:3.69+.42*test;
            r=lead?(boss?19.41:21.23)+.23*sway+(boss?1.56:3.4)*lift:
                (boss?19.42:17.77)+.16*p.breath()+1.28*test;
            h=lead?-6.29-1.24*lift-.94*test:-5.73-.78*test;
        }
        if(lead){
            if(f.job()!=LENS && !f.job().crossing())r+=2.258*g;
            u+=.674*g;
        }
        return new Vector3f((float)(s*(x+(u-x)*w)),(float)(p.lift()+y+(r-y)*w),(float)(z+(h-z)*w));
    }
    private static void scroll(FairPaint d,Vector3f p,int ink){
        d.push(p.x,p.y+.31,p.z-.502).tip(-PI*.322);
        d.box(0,0,0,5.619,6.134,.218,SILK);
        for(int i=0;i<5;i++)d.box(-.39,.972-i*.669,-.131,3.31-.307*(i%3),.177,.151,WatchCabinet.INK);
        for(int s:SIDE)d.box(0,3.067*s,0,6.211,.499,.501,COPPER);
        d.box(1.43,-1.597,-.26,1.178,1.082,.337,ink);
        d.pop();
    }
    // The cord has two crossed tails and an overhand knot. The sliding
    // weight has a squared shoulder and a hanging brass tongue. Silhouette
    // and motion distinguish the two decisions even without colour.
    private static void measure(FairPaint d,Vector3f hi,int mark,double sway){
        d.push(hi.x,hi.y+2.045,hi.z-1.127).tip(PI);
        if((mark&1)!=0){
            d.box(-1.87,0,.36,.88,.94,.82,0x921e28);
            d.box(-1.85,0,.69,1.048,.363,.322,0xffbd83);
            rod(d,0xb52a39,.28,-1.828,.11,.38,-2.41+sway,3.33,.47);
            rod(d,0xfe704a,.33,-1.73,.16,.58,-.991+sway,2.82,.994);
        }
        if((mark&2)!=0){
            d.box(1.873,0,.361,.711,1.172,.957,BRASS);
            d.box(1.873,.088,.894,.449,.661,.254,0x197677);
            rod(d,GOLD,.222,1.873,.498,.53,1.873+sway,2.446,.612);
            d.box(1.873+sway,2.446,.61,1.227,.667,.844,GOLD);
        }
        d.pop();
    }
    private static void ring(FairPaint d,Vector3f hi,boolean lit){
        d.push(hi.x,hi.y+2.045,hi.z-1.127).tip(PI);
        halo(d,2.251,.497,12);
        d.box(0,0,0,.385,4.451,.439,COPPER);
        d.box(0,0,0,4.417,.314,.438,BRASS);
        if(lit)glint(d,0,0,.343,1.447,LIGHT);
        else stone(d,JADE,0,0,.333,1.257,1.571);
        d.pop();
    }
    static void draw(FairPaint d,LampHands p,GateHours f,Vector3f hi,Vector3f lo,int s,int lod){
        WatchLivery.dress(d,p,f,s,lod);
        if(p.portrait())return;
        var m=HighBadges.livery(f.gate().face());
        double t=p.t(),w=p.work(),v=f.visit(t),b=sin(t*.213+f.id());
        switch(f.job()){
            case LEDGER -> {
                scroll(d,lo,m.dye());
                rod(d,BRASS,.317,hi.x,hi.y,hi.z,hi.x-s*2.124,hi.y-1.327,hi.z-.431);
                plume(d,SNOWCAP,GOLD,hi.x,hi.y,hi.z,hi.x+s*3.524,hi.y+5.016,hi.z,.977,.193,lod>0);
            }
            case SWORD -> {
                d.push(hi.x,hi.y,hi.z).lean(s*(w*1.369+.291)).scale(6.36);
                d.push(0,.372,0);
                WatchArms.sword(d,m,0);
                d.pop();d.pop();
                d.box(lo.x,lo.y,lo.z,2.173,2.151,2.854,0xc24523);
            }
            case BOW -> {
                d.push(lo.x,lo.y,lo.z).lean(-s*1.429);
                d.box(0,4.881,0,.56,16.821,.59,0xe29b47);
                shard(d,SNOWCAP,ASH,0,12.179,0,0,16.295,0,1.114,.76,lod>0);
                d.pop();
                plume(d,m.dye(),HONEY,hi.x,hi.y,hi.z,hi.x-s*2.726,hi.y+3.177,hi.z,.981,.151,lod>1);
            }
            case COOK -> {
                d.push(lo.x,lo.y+.162,lo.z-.781);
                turn(d,8,BRASS,-1.417,0,-1.32,1.886,.493,2.799,.611,2.498,.21,2.29);
                band(d,.276,2.35,.276,0,0xcb5d21,8);
                if(lod>0)for(int i=0;i<4;i++)d.box(cos(t*.195+1.517*i),.453,sin(t*.195+1.517*i),.821,.425,.473,i==0?MOSS:SILK);
                d.pop();
                rod(d,WatchCabinet.BEAD,.521,hi.x,hi.y,hi.z,lo.x+.82*b,lo.y+.425,lo.z-.529);
            }
            case LINEN -> {
                for(int i=0;i<5;i++){
                    double j=i*.2;
                    var a=lo.lerp(hi,(float)j,new Vector3f());
                    var c=lo.lerp(hi,(float)(j+.2),new Vector3f());
                    double fold=sin(PI*(j+.101));
                    beam(d,i==1 || i==4?m.dye():SILK,2.114,.412,a.x,a.y-fold,a.z,c.x,c.y-fold,c.z);
                }
            }
            case SMITH -> {
                d.box(lo.x+s*1.842,lo.y,lo.z,6.338,1.051,1.837,0xff9032);
                d.push(hi.x,hi.y,hi.z).lean(s*(1.477-1.72*stroke(f,t)*w));
                d.box(0,1.433,0,.58,5.642,.635,WatchCabinet.BEAD);
                d.box(0,3.989,0,3.984,1.562,1.942,STEEL);
                d.box(0,4.017,0,1.027,1.73,2.064,BRASS);
                d.pop();
                double a=(t+f.offset())%34;
                if(lod>0 && w>.81 && a>=23 && a<28)glint(d,lo.x+s*3.018,lo.y+1.979,lo.z-1.24,(28-a)*.391,LIGHT);
            }
            case ROPE,BRASS -> {
                int scene=p.settlement();
                ring(d,hi,(scene==0?v>.9:BridgeTurn.lift(scene)>.82) && w>.8);
                if(BridgeTurn.test(scene)){
                    int mark=BridgeTurn.mark(scene);
                    if(mark==3 || (mark==1)==(f.job()==GateHours.Job.ROPE))
                        measure(d,hi,mark,.441*sin(t*.151+f.id())*BridgeTurn.lift(scene));
                }
                d.push(lo.x,lo.y,lo.z);
                for(int i=-1;i<=1;i++){
                    d.push(0,-1.861,i*.431).scale(2.634);
                    halo(d,1,.132,9);
                    d.pop();
                }
                d.pop();
            }
            case SKY -> {
                scroll(d,lo,m.dye());
                rod(d,GOLD,.481,hi.x,hi.y,hi.z,hi.x+s*2.123,hi.y+3.925,hi.z-6.761);
                glint(d,hi.x+s*2.123,hi.y+3.925,hi.z-6.761,1.157,CANDLE);
            }
            case LENS -> {
                d.push(hi.x,hi.y,hi.z).tip(w*(1-v)*-PI*.575);
                turn(d,8,BRASS,-2,1.131,1.153,1.002,1.248,1.375,5.215,1.681);
                rim(d,5.321,1.664,.426,.113,HONEY,8);
                band(d,5.409,1.613,5.41,0,JADE,8);
                d.pop();
            }
            case DRUM -> {
                scroll(d,lo,m.shade());
                int scene=p.settlement();
                d.push(hi.x,hi.y,hi.z).lean(scene==0?w*.462*b:s*(.12+.37*BridgeTurn.lift(scene)));
                d.box(0,1.821,0,.794,10.592,.801,GOLD);
                d.box(0,6.145,0,1.145,2.438,1.098,m.dye());
                if(BridgeTurn.test(scene)){
                    int mark=BridgeTurn.mark(scene);
                    if((mark&1)!=0)d.box(0,4.656,0,1.552,.464,1.524,0xe64131);
                    if((mark&2)!=0)d.box(0,3.972,0,1.559,.491,1.524,0x197677);
                }
                d.pop();
            }
        }
    }
}
