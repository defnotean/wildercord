package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.Visitors;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Use the two wrists after reach limiting. In particular the cart
 * stops on the same frame as its porter, even for a conversation. */
final class Bellhops {
    private Bellhops(){}
    static double bow(Visitors f,double t,double duty){
        return duty*(switch(f.job()){
            case TRUNK->.263-.117*cos(t*.181);
            case DESK->.073+.268*f.work(t);
            case WEAVER->-.127+.141*f.work(t);
            case BRASS->.141+.371*f.work(t);
            case SAIL->.438-.261*f.work(t);
            case BOOK->.093+.221*(1-f.work(t));
            case QUILL->.316+.097*f.work(t);
        }-.129*f.call(t));
    }
    static Quaternionf spine(LampHands h,Visitors f){
        double t=h.t(),u=f.work(t);
        double twist=switch(f.job()){
            case TRUNK->.036*cos(h.stride());
            case WEAVER,BRASS,SAIL->.239-.414*u+.087*sin(t*.156);
            default->-.113+.217*u+.179*f.call(t);
        };
        return new Quaternionf().rotationYXZ((float)(twist*h.work()+.092*h.speed()*cos(h.stride())),
            (float)(-.067-.828*h.bow()),(float)(.071*cos(t*.101+f.id())*h.work()));
    }
    static double gaze(LampHands h,Visitors f){
        return h.work()*(switch(f.job()){
            case TRUNK->.106+.079*sin(h.t()*.112);
            case DESK->.228-.16*f.work(h.t());
            case WEAVER->-.078+.182*f.work(h.t());
            case BRASS->.208+.198*f.work(h.t());
            case SAIL,QUILL->.287+.161*(1-f.work(h.t()));
            case BOOK->.256-.599*f.work(h.t());
        }-.197*f.call(h.t()));
    }
    static Vector3f hand(LampHands h,Visitors f,int s){
        double t=h.t(),u=f.work(t),v=f.call(t),w=h.work();
        double x=s*4.527,y=16.12+h.lift()+.283*h.breath(),z=-5.361;
        switch(f.job()){
            case TRUNK->{x+=s*w*.272;y+=w*(1.713-h.lift()-.224*h.breath());z-=w*3.355;}
            case DESK->{
                y+=w*(s<0?3.707+3.691*u-.747*v:1.411+1.433*v);
                z-=w*(s<0?2.941*u+.941:2.436);
            }
            case WEAVER->{
                if(s<0){x-=w*1.361;y+=w*(6.812+.923*u);z+=1.533*w;}
                else{x+=2.52*w;y+=w*(.327+6.439*v);z-=w*(.749+.736*u);}
            }
            case BRASS->{
                if(s<0){
                    x+=w*(1.294+4.477*u);y+=w*(8.38-6.082*u);z-=w*(1.432+1.695*u);
                }else{x-=w*1.722;y+=w*.423;z-=w*3.117;}
            }
            case SAIL->{
                x-=w*s*(2.76-3.149*u);
                y+=w*(1.979-s*1.961*u+.554*v);
                z-=w*(2.481+.405*s);
            }
            case BOOK->{x-=s*w*(1.413+1.919*(1-u));y+=w*(.542+4.418*u);z-=w*(3.259-u);}
            case QUILL->{
                if(s<0){x+=w*(3.17+2.137*u);y+=w*(4.557+.479*sin(t*.649));z-=w*2.341;}
                else{x-=w*2.901;y+=w*(2.21+1.143*v);z-=w*3.131;}
            }
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,Visitors f,Vector3f a,Vector3f b,int k){
        int coat=switch(f.job()){
            case TRUNK->0xb1122d;case DESK->0x651434;case WEAVER->0x137962;
            case BRASS->0x874523;case SAIL->0x1d5591;case BOOK->0x124c52;case QUILL->0x3f2d83;
        };
        int edge=f.job()==Visitors.Job.BRASS?0x511c17:f.job()==Visitors.Job.WEAVER?0xff9630:GOLD;
        double t=h.t(),u=f.work(t);
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,1.21,0,10.29,2.622,7.242,coat);
        d.box(0,.136,0,10.453,.584,7.393,edge);
        d.box(0,6.724,-3.19,8.361,8.95,1.31,coat);
        if(f.address()==Visitors.LODGE){
            d.box(0,2.761,-3.874,.594,12.328,.391,edge);
            d.box(0,-.21,-3.739,8.842,5.497,.641,coat);
            for(int s:SIDE){
                d.box(s*4.549,10.524,0,4.726,1.271,7.413,edge);
                d.box(s*5.482,9.863,0,2.329,1.298,7.238,coat);
                if(k>0)for(int j=0;j<4;j++)d.box(s*1.577,2.896+j*1.874,-3.929,.617,.616,.44,HONEY);
            }
        }else{
            beam(d,edge,.547,.424,-4.329,10.45,-3.945,0,6.837,-3.992);
            beam(d,edge,.547,.424,4.329,10.45,-3.945,0,6.837,-3.992);
            d.box(-.014,6.311,-4.029,1.649,1.982,.463,HONEY);
            d.box(-.014,6.311,-4.321,.91,1.226,.401,JADE);
            for(int j=0;j<3;j++)d.box(-3.67+j*1.12,2.285,-3.846,.574,3.515+.731*sin(j+t*.086),.533,edge);
        }
        if(f.job()==Visitors.Job.WEAVER)carpet(d,k);
        d.pop();
        if(k>0 || f.address()==Visitors.LODGE)cap(d,h,f,coat);
        switch(f.job()){
            case DESK->{
                d.push(a.x,a.y,a.z-1.776).lean(.212*sin(t*.127)).scale(8.54);
                HotelSign.smallKey(d,1,k);d.pop();
                d.push(b.x,b.y,b.z-1.341).lean(-.278);
                d.box(0,0,0,3.527,4.028,.563,0x661917);d.box(0,0,-.319,2.963,3.526,.212,SILK);
                d.box(.741,-1.039,-.404,.921,.864,.272,CORAL);d.pop();
            }
            case TRUNK->{
                if(h.portrait())break;
                double m=(a.z+b.z)*.5;
                rod(d,OXIDE,.589,a.x-1,a.y,m,b.x+1,b.y,m);
                for(var hand:new Vector3f[]{a,b})
                    rod(d,GOLD,.414,hand.x,hand.y,m,hand.x,4.571,-11.339);
                d.push(0,0,-16.22).scale(15.22);
                HotelSign.trolley(d,-f.roll(t)*9.27,k);d.pop();
            }
            case WEAVER->{
                d.push(b.x,b.y,b.z).lean(.075+.127*u);
                d.box(0,0,0,.473,11.129,.497,OXIDE);
                d.box(0,4.471,0,.728,2.542,.839,BRASS);d.box(0,6.279,0,1.307,1.387,1.29,HONEY);d.pop();
            }
            case BRASS->{
                d.push(a.x,a.y,a.z).lean(-.271+u*1.331);
                d.box(0,1.027,0,.641,4.641,.673,OXIDE);
                d.box(0,3.255,0,2.933,1.455,1.539,STEEL);d.pop();
                d.push(b.x,b.y,b.z-1.123).scale(2.271);sun(d,1,8);d.pop();
            }
            case SAIL->{
                double x=(a.x+b.x)*.5,y=(a.y+b.y)*.5,z=(a.z+b.z)*.5;
                for(int i=0;i<3;i++){
                    stem(d,i==1?coat:SILK,1,5,a.x,a.y-i,a.z-1,.722,x,y-i-2.474+1.41*u,z-1.772,.758,
                        b.x,b.y-i,b.z-1,.718);
                }
                d.box(a.x,a.y,a.z-1.278,.216,4.45,.231,HONEY);
            }
            case QUILL->{
                d.push(b.x,b.y+.336,b.z-.176).tip(.717);
                d.box(0,0,0,5.173,.518,4.067,SILK);d.box(0,0,-2.178,5.367,.932,1.16,0xc58536);
                d.pop();
                d.push(a.x,a.y,a.z).lean(.563);
                rod(d,OXIDE,.278,0,-2.581,0,0,2.938,0);
                plume(d,SILK,GOLD,0,1,0,-1.263,7.01,.08,2.166,.369,k>0);d.pop();
            }
            case BOOK->{
                d.push((a.x+b.x)*.5,(a.y+b.y)*.5+.073,(a.z+b.z)*.5-1.183);
                for(int s:SIDE){
                    d.push(0,0,0).lean(s*(1.22-.978*u));
                    d.box(s*1.862,0,0,3.677,.366,4.751,0x871828);
                    d.box(s*1.831,.331,0,3.411,.327,4.032,SILK);d.pop();
                }
                d.box(0,.471+u*.991,0,1.846,.119+2.129*u,1.491,SILK);
                d.box(0,.659+u*2.115,0,2.31,.672,2.122,coat);d.pop();
            }
        }
    }

    private static void carpet(FairPaint d,int k){
        d.push(0,7.662,5.715).lean(.19).tip(-.151).lean(-PI*.5);
        int n=k>0?14:8;
        turn(d,n,0xa41632,-9,2.12,9,2.12);
        for(int s:SIDE){
            rim(d,s*7.941,2.203,1.133,.073,BRASS,n);
            rim(d,s*3.312,2.301,1.038,.077,OXIDE,n);
            d.push(0,s*9.007,0).tip(s<0?PI:0);
            turn(d,n,0x620f24,0,2.106,.017,0);
            for(int i=0;i<3;i++)rim(d,.066,.38+.653*i,.104,.162,i==2?GOLD:CORAL,n);
            d.pop();
        }
        d.pop();
    }
    private static void cap(FairPaint d,LampHands h,Visitors f,int color){
        var head=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(head.x,11.4+h.lift()+head.y,head.z).rotate(h.gaze());
        switch(f.job()){
            case TRUNK,DESK->{
                d.push(0,7.736,0).lean(f.id()==2?.086:-.127);
                d.box(0,0,0,9.168,3.483,9.141,color);
                d.box(0,-1.16,0,9.361,.452,9.317,HONEY);
                d.box(0,1.523,0,9.269,.307,9.185,BRASS);
                d.box(0,-.174,-4.726,1.214,1.178,.376,GOLD);
                d.pop();
            }
            case WEAVER,BOOK->{
                d.box(0,6.381,0,14.026,.881,12.32,color);
                d.box(0,7.337,0,10.428,2.635,10.335,color);
                d.box(0,7.033,0,10.537,.524,10.487,BRASS);
                plume(d,SILK,HONEY,4.626,7.15,-.229,6.184,12.391,1.751,3.091,.198,true);
            }
            default->{
                d.box(0,6.619,.039,11.681,1.282,11.128,color);
                d.box(0,7.371,.046,11.142,.59,10.68,GOLD);
                d.box(4.859,6.384,1.7,2.229,2.321,2.485,color);
            }
        }
        d.pop();
    }
}
