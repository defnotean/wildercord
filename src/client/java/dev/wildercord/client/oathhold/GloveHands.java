package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.CurioHands;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Read the movement of the carriage from the two teachers. The peg
 * driver and chain smith actually bring their tools to the opposite
 * hand. The last two people share a length of loose red silk. */
final class GloveHands {
    private GloveHands(){}
    static double bow(CurioHands f,double t,double duty){
        double w=f.pull(t);
        return duty*(switch(f.job()){
            case FERRY->.373-.499*w;
            case STITCH->.337-.237*w;
            case PEG,FIT->.072+.341*w;
            case WAX->.177+.161*w;
            case BOOM,WHISTLE->.112+.319*f.cue(t);
            case KNOT,CRANE->.093-.183*f.cue(t);
            case GAUGE->-.053+.23*w;
        }-.093*f.call(t));
    }
    static Quaternionf spine(LampHands h,CurioHands f){
        double t=h.t();
        double twist=f.hand()*(.119-.186*f.call(t))+(f.pull(t)-.5)*switch(f.job()){
            case PEG,FIT,BOOM,CRANE,FERRY->.49;
            case STITCH,WHISTLE->-.251;
            case KNOT,WAX,GAUGE->.313;
        };
        return new Quaternionf().rotationYXZ((float)(twist*h.work()+.11*h.speed()*cos(h.stride())),
            (float)(-.056-.771*h.bow()),(float)(.082*sin(t*.106+f.id())*h.work()));
    }
    static double gaze(LampHands h,CurioHands f){
        double t=h.t();
        return h.work()*(switch(f.job()){
            case FERRY->.224-.311*f.pull(t);
            case BOOM,WHISTLE,CRANE,KNOT->.116-.256*f.cue(t);
            case STITCH,PEG,FIT->.366-.134*f.pull(t);
            case WAX,GAUGE->.263+.07*sin(t*.19);
        }-.132*f.call(t));
    }
    static Vector3f hand(LampHands h,CurioHands f,int s){
        double t=h.t(),u=f.pull(t),v=f.cue(t),w=h.work();
        double x=4.32*s,y=16.18+h.lift()+.281*h.breath(),z=-5.23;
        switch(f.job()){
            case STITCH->{
                x+=s<0?w*(2.964-3.148*u):-1.27*w;
                y+=s<0?(1.71+4.189*u)*w:1.523*w;
                z-=s<0?(2.895-u)*w:2.195*w;
            }
            case FERRY->{
                double side=s<0?u:1-u;
                x-=s*w*(1.123+side);
                z-=w*(3.286-4.863*side);
                y+=w*(2.741-1.53*side);
            }
            case PEG,FIT->{
                double hammer=f.job()==CurioHands.Job.FIT?.662:0;
                if(s<0){x+=w*(1.41+2.16*u);y+=w*(8.852-5.776*u-hammer);z-=w*(1.612+.954*u);}
                else{x-=1.83*w;y+=.336*w;z-=2.776*w;}
            }
            case BOOM->{y+=s<0?w*(1.617-1.841*v):w*(5.819-2.442*v);z-=w*(2.538+v);}
            case WHISTLE->{
                if(s<0){x+=w*2.028*v;y+=w*(1.666+5.843*v);z-=w*(1.45-.75*v);}
                else{y+=w*(1.12+5.961*u);z-=w*(2.713-1.51*u);}
            }
            case CRANE->{x+=s*w*(2.689*v-1.205);y+=w*(3.261+5.932*v);z-=w*(2.194-2.64*v);}
            case KNOT->{x-=w*s*(1.395+2.436*u);y+=w*(2.519+s*1.405*u+v*1.821);z-=2.89*w;}
            case GAUGE->{y+=w*(s<0?7.819-2.714*u:2.613+u);z-=w*(2.761-.536*u);}
            case WAX->{x-=w*s*(1.033+2.075*u);y+=w*(s<0?.251+u*2.33:2.692-u);z-=w*(2.291+u*.342);}
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static int dye(CurioHands f){
        return switch(f.job()){
            case FERRY->0x4b3649;
            case STITCH->0xa91644;
            case FIT->0x1f3548;
            case WAX->0xeb7d0b;
            case BOOM->0xcb2b16;
            case WHISTLE->0x901a35;
            case PEG->0xaa5226;
            case CRANE->0x16329d;
            case KNOT->0x5927bb;
            case GAUGE->0x139490;
        };
    }
    static void draw(FairPaint d,LampHands h,CurioHands f,Vector3f a,Vector3f b,int k){
        double u=f.pull(h.t()),t=h.t();
        int coat=dye(f);
        int knot=f.side()<0?FIRE:f.side()>0?JADE:CORAL;
        boolean smith=f.job()==CurioHands.Job.FIT || f.job()==CurioHands.Job.PEG;
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,1.202,0,9.72,2.442,7.163,coat);
        d.box(0,.231,0,9.901,.562,7.216,BRASS);
        if(smith || f.side()==0){
            d.box(-.389,4.661,-3.438,7.225,10.497,.742,coat);
            d.box(-.487,1.464,-3.914,6.871,3.237,.647,OXIDE);
            d.box(-.487,2.774,-4.309,6.573,.414,.364,knot);
            if(k>0)for(int j=0;j<4;j++)
                d.box(-2.578+1.403*j,3.358,-4.165,.528,3.821+1.264*sin(j+f.id()),.479,j%2==0?SILK:BRASS);
            if(f.side()==0){
                d.box(-.316,7.756,-3.872,4.855,2.279,.249,ROPE);
                d.box(-.316,7.756,-4.038,4.573,1.873,.19,knot);
            }
        }else{
            beam(d,coat,2.119,.624,-4.67,10.667,-3.033,3.878,1.06,-3.883);
            for(int s:SIDE){
                d.box(s*4.556,10.294,0,3.277,2.71,6.676,coat);
                d.box(s*4.556,9.418,0,3.592,.534,6.858,knot);
            }
            d.box(-3.916,1.948,.12,4.199,3.467,6.664,OXIDE);
            d.box(-4.142,2.994,-.502,4.541,1.379,6.823,BRASS);
        }
        d.box(2.325,1.203,-4.325,1.64,1.701,.537,HONEY);
        d.pop();
        if(k>0)cap(d,h,f,coat,knot);
        d.push(a.x,a.y,a.z);
        switch(f.job()){
            case FERRY->{
                d.scale(3.747).lean(-.147).tip(.516);
                CurioWindows.gauntlet(d,OXIDE,knot,.47+.42*u,k);
            }
            case STITCH->{
                d.lean(-.606+.389*u);
                d.box(0,.391,-.398,.211,5.389,.183,POLISH);
                d.box(0,3.015,-.398,.427,.71,.327,SILK);
            }
            case PEG,FIT->{
                d.lean(-.329-.325*u).tip(-.262-.33*u);
                d.box(0,1.581,0,.799,8.181,.774,RUSSET);
                d.box(0,4.832,0,4.554,2.217,2.1,f.job()==CurioHands.Job.FIT?STEEL:BRASS);
                d.box(1.698,4.832,0,1.075,2.308,2.158,POLISH);
            }
            case WHISTLE->{
                d.box(0,0,0,2.11,1.911,2.537,GOLD);
                d.box(0,-.179,-1.277,1.539,.845,.39,LEAD);
                d.box(0,.419,1.453,1.349,.741,1.924,SILK);
            }
            case CRANE->{
                d.lean(.25+.126*u);
                d.box(0,3,0,.532,11.63,.628,OXIDE);
                d.box(-1.982,7.516,0,4.111,2.94,.204,CORAL);
                d.box(-2,7.503,-.214,3.82,.693,.146,WHITE);
            }
            case WAX->{
                d.box(0,.318,-1.328,3.107,2.687,2.145,HONEY);
                d.box(0,1.476,-1.34,3.242,.426,2.189,LIGHT);
            }
            case GAUGE->{
                rod(d,HONEY,.174,0,0,-1,.553*sin(t*.13),-6.48,-1.129);
                d.push(.553*sin(t*.13),-6.346,-1.129);
                turn(d,7,GOLD,-3.621,0,-1.55,1.5,-.628,1.159,0,0);
                d.pop();
            }
            default->{}
        }
        d.pop();
        if(f.job()==CurioHands.Job.BOOM){
            var v=new Vector3f(b).sub(a).normalize();
            rod(d,OXIDE,1.074,a.x-7*v.x,a.y-7*v.y,a.z-7*v.z,b.x+5*v.x,b.y+5*v.y,b.z+5*v.z);
            d.push(a.x-7*v.x,a.y-7*v.y,a.z-7*v.z);
            d.lean((float)atan2(v.y,v.x));
            d.box(-2.237,0,0,6.239,2.743,.877,coat);
            d.box(-3.737,0,0,.76,2.848,.879,GOLD);
            d.pop();
        }else if(f.job()==CurioHands.Job.FERRY || f.job()==CurioHands.Job.STITCH ||
                f.job()==CurioHands.Job.WAX || f.job()==CurioHands.Job.KNOT){
            double r=f.job()==CurioHands.Job.FERRY?.498:.164;
            stem(d,r>.3?BRASS:knot,1,5,a.x,a.y,a.z-.71,r,
                (a.x+b.x)*.5,(a.y+b.y)*.5-(1-u)*3.17,(a.z+b.z)*.5-2,r,b.x,b.y,b.z-1.35,r);
            if(r>.3){
                d.push(b.x,b.y,b.z).scale(-3.718,3.718,3.718).tip(.751);
                CurioWindows.gauntlet(d,RIM,knot,.98-u*.318,k);
                d.pop();
            }else if(f.side()==0){
                d.push(b.x,b.y,b.z-1.769).scale(3.879).tip(-.463);
                CurioWindows.gauntlet(d,coat,HONEY,.63,k);
                d.pop();
            }else if(f.job()==CurioHands.Job.KNOT){
                d.push(b.x,b.y,b.z-1.523);
                halo(d,1.831,.486,10);
                d.pop();
            }else d.box(b.x,b.y,b.z-1.17,2.09,2.42,1.461,BRASS);
        }else if(smith){
            d.push(b.x,b.y,b.z-.874);
            d.box(0,.389,0,6.841,1.303,1.376,f.id()==5?RUSSET:STEEL);
            d.box(-2.133,.641,0,.514,1.825,1.617,BRASS);
            d.pop();
        }
    }
    private static final int ROPE=0xc98a45,POLISH=0xc6dce2,WHITE=0xf5ecd0;
    private static void cap(FairPaint d,LampHands h,CurioHands f,int coat,int knot){
        var head=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(head.x,11.4+h.lift()+head.y,head.z).rotate(h.gaze());
        switch(f.job()){
            case FERRY->{
                d.box(0,7,.139,10.721,3.033,10.778,coat);
                d.box(0,6.131,-1.288,11.578,.682,13.862,OXIDE);
                d.box(0,6.734,.106,10.992,.71,10.973,knot);
                d.box(0,6.716,-5.723,1.833,1.553,.669,HONEY);
            }
            case STITCH,KNOT,WHISTLE->{
                d.push(0,7.634,0).lean(-f.hand()*.197);
                oval(d,coat,0,0,0,6.129,1.917,6.231,9);
                d.box(0,1.991,0,.734,1.491,.759,BRASS);
                d.pop();
                plume(d,knot,HONEY,-4.439,6.15,0,-7.294,11.437+.43*sin(h.t()*.142),1.347,2.173,.276,true);
            }
            case FIT,GAUGE->{
                for(int s:SIDE){
                    d.box(2.179*s,4.387,-5.419,3.893,2.991,1.068,BRASS);
                    d.box(2.179*s,4.398,-6.06,2.758,2.226,.367,PEACOCK);
                    d.box(2.179*s+.362,4.883,-6.376,1.479,.701,.231,JADE);
                }
                d.box(0,6.262,.222,10.722,.742,10.481,coat);
            }
            default->{
                d.box(0,6.47,.11,10.726,1.956,10.812,coat);
                d.box(0,6.127,0,10.893,.668,10.887,knot);
                for(int s:SIDE)tassel(d,s<0?knot:GOLD,-5.131,6.329,3.668,5.119+s*.764,.171*sin(h.t()*.142)+s*.137);
            }
        }
        d.pop();
    }
}