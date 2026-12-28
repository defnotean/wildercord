package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.FogHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Two foot braces, a pull across the hips, then feed the rope back.
 * The work follows the wrists. The standing end is pinned to the wall. */
final class Knotwork {
    private Knotwork(){}
    private static final int FLAX=0xf4c488,BROWN=0x672730,PINE=0x953222,SHADOW=0x171e43;
    static double bow(FogHand f,double t,double work){
        if(f.heaves())return work*(.298-.387*f.pull(t));
        if(f.desk()>=0)return work*(.214+.095*cos(f.beat(t)));
        return work*switch(f.job()){
            case CALL -> .053-.176*f.call(t);
            case SINK -> .28-.262*f.call(t);
            case NET -> .19+.101*sin(.257*t);
            default -> .083+.052*sin(.144*t+f.id());
        };
    }
    static double gaze(LampHands h,FogHand f){
        if(f.heaves())return .126+.084*sin(f.beat(h.t()))-.146*f.pull(h.t());
        if(f.desk()>=0)return -.251+.366*f.call(h.t());
        return switch(f.job()){
            case CALL -> .173+.156*f.call(h.t());
            case SINK -> .488-.153*f.call(h.t());
            case NET -> -.28+.094*cos(.213*h.t());
            default -> .035+.157*sin(h.t()*.09+f.id());
        };
    }
    static Quaternionf spine(LampHands h,FogHand f){
        double q=f.beat(h.t()),w=h.work(),pull=f.pull(h.t());
        double twist=f.heaves()?f.side()*(.361*pull-.141):.102*sin(q)+h.speed()*.132*cos(h.stride());
        double roll=f.heaves()?.095*sin(q):.067*h.speed()*sin(h.stride());
        return new Quaternionf().rotationYXZ((float)(twist*w),(float)(-.064-h.bow()*.831),(float)(roll*w));
    }
    static Vector3f hand(LampHands h,FogHand f,int s){
        double t=h.t(),b=f.beat(t),w=h.work(),v=sin(b),u=cos(b),q=f.pull(t),shout=f.call(t);
        double x=s*4.01,y=17.012+.2*h.breath(),z=-7.143;
        if(f.heaves()){
            x=s*(2.407+.417*q)+v*.531;
            y+=w*(5.637-6.216*q+1.258*s);
            z+=w*(-2.716+4.774*q-2.044*s);
        }else if(f.desk()>=0){
            x=s*(3.584+1.37*v);y+=1.273+1.652*s*u;z+=-2.443+s*1.243*v;
        }else switch(f.job()){
            case CALL -> {
                x+=s*(1.427+.897*v);
                y+=s>0?5.712*shout+1.313:4.539*shout+4.741*v;
                z+=s>0?1.141:2.446*u;
            }
            case SINK -> {
                x=s*(2.574+.721*v);
                y+=s>0?5.742-4.141*q:1.371+3.887*q;
                z+=.242*v-1.507;
            }
            case NET -> {x=s*(5.731+1.607*u);y+=s*1.536*v+.246;z+=u*.767;}
            case OIL,WICK -> {x+=s*2.035;y+=s>0?4.618+.642*v:-.166+1.321*u;z+=.577*s*v;}
            case SAIL -> {x+=s*.071;y+=s>0?5.053+1.67*u:-1;z+=s>0?-.764:1.224;}
            default -> {x+=s*1.81*u;y+=2.46+v*s;z+=s*v*1.248;}
        }
        return new Vector3f((float)x,(float)(y+h.lift()),(float)z);
    }
    private static void coil(FairPaint d,int ink,double x,double y,double z,double r){
        d.push(x,y,z).tip(PI*.5).scale(r);
        for(int i=-1;i<=1;i++){
            double a=.233*i;
            turn(d,10,i==0?ink:FLAX,a-.113,.618,a-.124,.971,a+.133,.971,a+.113,.618,a-.113,.618);
        }
        d.pop();
    }
    private static void lantern(FairPaint d,Vector3f at,int shade,double q){
        d.push(at.x,at.y,at.z).tip(.163*sin(q));
        rod(d,BRASS,.361,0,0,0,0,-1.634,0);
        d.box(0,-1.448,0,2.722,.735,2.722,shade);
        d.box(0,-3.343,0,2.214,3.122,2.214,LIGHT);
        for(int a:SIDE)for(int b:SIDE)d.box(a*1.12,-3.27,b*1.12,.339,3.385,.339,GOLD);
        d.box(0,-5.129,0,2.859,.779,2.859,shade);
        d.pop();
    }
    static void draw(FairPaint d,LampHands h,FogHand f,Vector3f a,Vector3f b,int k,int light){
        double t=h.t(),q=f.beat(t);
        int field=f.side()<0?PEACOCK:CLARET,bright=f.side()<0?JADE:FIRE;
        d.preserveFaces();
        d.push(0,11.46+h.lift(),0).rotate(h.spine());
        d.box(0,.718,0,9.311,2.287,6.606,field);
        d.box(0,.396,0,9.432,.474,6.713,GOLD);
        for(int edge:SIDE){
            rod(d,field,1.173,edge*4.114,11.276,-1.994,edge*2.526,8.182,-3.411);
            rod(d,bright,.628,edge*2.654,8.557,-3.591,0,6.926,-3.668);
        }
        d.box(0,6.875,-3.694,1.44,1.35,.951,GOLD);
        d.pop();
        if(k>0 || f.heaves()){
            var head=h.spine().transform(new Vector3f(0,11.85F,0));
            d.push(head.x,11.4+h.lift()+head.y,head.z).rotate(h.gaze());
            boolean hat=f.heaves() || f.job()==FogHand.Job.CALL;
            d.push(0,6.878,0).lean(.057*f.side()).tip(hat?.134:0);
            d.box(0,.402,0,10.12,1.773,10.188,field);
            d.box(0,-.234,0,10.283,.344,10.222,bright);
            if(hat){
                d.box(0,1.491,.142,9.337,1.641,9.49,field);
                d.box(0,.257,-4.139,10.356,.617,5.758,BROWN);
                d.box(0,.311,-6.914,9.653,.689,.313,GOLD);
                d.box(0,.776,-5.102,1.877,1.422,.591,CANDLE);
            }else{
                d.box(4.993,.169,.899,1.627,1.488,2.558,bright);
                for(int n:SIDE)rod(d,n>0?bright:field,.874,5,.483,1,5.344+.73*sin(q+n),-5.443+n,3.638+n);
            }
            d.pop();d.pop();
        }
        if(f.heaves()){
            rod(d,FLAX,.826,a.x,a.y,a.z,b.x,b.y,b.z);
            bend(d,FLAX,.713,a.x,a.y,a.z,a.x-2,a.y-3,a.z-1,a.x-2.41,a.y-8,a.z+1.56);
            if(h.work()>.7 && !h.portrait()){
                var v=f.step(t);
                double scale=16/h.size(),angle=toRadians(180-h.yaw());
                double dx=(.956-v.dx())*scale,dz=((226*f.side()-f.post().lz())*.308-v.dz())*scale;
                var ring=new Vector3f((float)dx,(float)(1.93*scale),(float)dz).rotateY((float)-angle);
                rod(d,FLAX,.89,b.x,b.y,b.z,ring.x,ring.y,ring.z);
            }
            coil(d,bright,a.x-2.44,a.y-7.288,a.z+.754,2.16);
            return;
        }
        if(f.desk()>=0){
            rod(d,FLAX,.526,a.x,a.y,a.z,b.x,b.y,b.z);
            d.push(b.x,b.y,b.z).tip(.1).lean(q*.5);
            rod(d,BROWN,.697,0,-2,0,0,2.417,0);
            d.box(0,0,0,1.337,2.014,1.332,bright);
            d.pop();
            coil(d,field,a.x,a.y-2.24,a.z,2.126);
            return;
        }
        switch(f.job()){
            case CALL -> {
                d.push(b.x,b.y,b.z).tip(-PI*.53+.73*(1-f.call(t)));
                turn(d,9,GOLD,-1.36,.671,.74,.634,3.942,1.746,5.274,2.256,5.275,0);
                rim(d,5.077,2.476,.591,.194,field,9);
                d.box(0,5.357,0,2.873,.124,2.869,BROWN);
                d.pop();
                rod(d,bright,1.07,a.x,a.y-1,a.z,a.x-.811,a.y+4.717,a.z);
            }
            case SINK -> {
                bend(d,FLAX,.71,b.x,b.y,b.z,a.x,a.y,a.z,a.x-1,6,a.z+1);
                oval(d,SHADOW,a.x-1,5.734,a.z+1,2.06,2.845,2.06,8);
            }
            case OIL,WICK -> {glow(d);lantern(d,b,field,q);lantern(d,a,field,q+.9);d.lit(light);}
            case SAIL -> {
                rod(d,BROWN,.612,b.x-.314,b.y-2.238,b.z,b.x+1,b.y+4.873,b.z-.69);
                d.box(b.x+1,b.y+4.329,b.z-.76,1.846,2.441,1.191,bright);
                d.box(a.x,a.y-1.643,a.z,4,4,4,field);
                d.box(a.x,a.y+.387,a.z,4.123,.45,4.117,bright);
            }
            case NET -> {
                rod(d,FLAX,.52,a.x,a.y,a.z,b.x,b.y,b.z);
                for(int i=0;i<6;i++){
                    var p=a.lerp(b,i*.16667F,new Vector3f());
                    var u=a.lerp(b,(i+1)*.16667F,new Vector3f());
                    double y=2.762+.882*sin(i+q);
                    bend(d,i%2==0?FLAX:bright,.366,p.x,p.y,p.z,(p.x+u.x)*.5,p.y-y,p.z,u.x,u.y,u.z);
                }
            }
            default -> {coil(d,field,a.x,a.y-2,a.z,3.125);coil(d,bright,b.x,b.y-2,b.z,2.777);}
        }
    }
}
