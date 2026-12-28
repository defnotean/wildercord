package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.WillowFolk;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Every part has its own grip and rhythm. Hard props meet the
 * resolved hands, even if a visitor makes the performer turn. */
final class WillowPlayers {
    private WillowPlayers(){}
    private static final int LACQUER=0x7b1526,SILK=0xf8d8a7,BARK=0x381a25,RIB=0x9b4824,
        SEAL=0xe83128,SLATE=0x251934,PEACOCK=0x144767,SHOAL=0x1d998a;
    static double bow(WillowFolk f,double t,double work){
        double v=f.lift(t),a=f.turn(t);
        return work*(switch(f.part()){
            case CUTTER->.171+.133*v;
            case FERRY->.109+.137*cos(.51*a);
            case MOON->.198-.263*v;
            case SINGER->.136-.149*f.call(t)+.061*cos(a);
            case TIDE->.145+.188*v;
            case DRUM->.147+.092*sin(2*a);
            case POLE->.255-.341*v;
            case COVER->.16+.182*v;
        }-.09*f.hear(t));
    }
    static Quaternionf spine(LampHands h,WillowFolk f){
        double t=h.t(),v=f.lift(t);
        double twist=switch(f.part()){
            case CUTTER->.148-.297*v;
            case FERRY->.25*sin(h.stride());
            case MOON->-.559*v+.18;
            case SINGER->.205*sin(f.turn(t)*.5);
            case TIDE->.453-.961*v;
            case DRUM->.174*cos(2*f.turn(t));
            case POLE->.561*v-.28;
            case COVER->-.273+.25*v;
        };
        return new Quaternionf().rotationYXZ((float)(twist*h.work()+.077*h.speed()*cos(h.stride())),
            (float)(-.069-.815*h.bow()),(float)((f.id()%2*2-1)*.038+.073*h.breath()*h.work()));
    }
    static double gaze(LampHands h,WillowFolk f){
        double t=h.t();
        return .249*f.hear(t)+.161*f.call(t)+switch(f.part()){
            case MOON->-.141+.591*f.lift(t);
            case POLE->-.036+.416*f.lift(t);
            case FERRY,SINGER->.286+.047*sin(t*.127);
            case DRUM->-.179+.132*sin(f.turn(t)*2);
            case TIDE->-.096+.235*f.lift(t);
            default->-.244+.164*f.lift(t);
        };
    }
    static Vector3f hand(LampHands h,WillowFolk f,int s){
        double t=h.t(),v=f.lift(t),a=f.turn(t),talk=f.call(t),w=h.work();
        double x=s*4.792,y=15.739+h.lift()+.186*h.breath(),z=-5.713;
        switch(f.part()){
            case CUTTER->{
                if(s>0){x+=w*(-1.987+2.116*cos(a));y+=w*(1.247+2.116*sin(a));z-=w*2.493;}
                else{x+=w*(3.092+talk);y+=w*(2.736+1.573*v);z-=w*2.459;}
            }
            case FERRY->{
                x+=w*(s<0?1.43:1.752*v);
                y+=w*(s>0?2.52+v*5.38:1.811+.527*sin(a*.5));z-=w*(s>0?2.449*v:1.573);
            }
            case MOON->{
                x+=w*(s<0?-.152+1.763*v:2.198-.687*v);
                y+=w*(s<0?4.11+6.436*v:2.493*talk);
                z-=w*(s<0?2.446-.987*v:2.133*talk);
            }
            case SINGER->{
                x+=w*(s<0?.935:1.114-3.311*v);
                y+=w*(s<0?4.25+1.087*sin(a):1.043+.578*v);
                z-=w*(s<0?1.267:2.058);
            }
            case TIDE->{
                x+=w*(2.361-4.722*v);y+=w*(2.237+s*2.406*(2*v-1));z-=w*1.142;
            }
            case DRUM->{
                double strike=cos(2*a)*s;
                x+=w*(strike-1.138)*s;
                y+=w*(3.149+2.726*strike);z-=w*(.934-.911*strike);
            }
            case POLE->{
                x+=w*(2.719*v-1.356-.749*s);
                y+=w*(s>0?2.262+3.578*v:4.181+5.961*v);z-=w*(2.765-v);
            }
            case COVER->{
                x+=w*(s<0?1.394:v*2.141-4.282);
                y+=w*(s<0?1.645+1.512*talk:3.446+1.812*sin(a*1.5));
                z-=w*(s<0?1.968:2.934);
            }
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,WillowFolk f,Vector3f left,Vector3f right,int k){
        int coat=switch(f.part()){
            case CUTTER->LACQUER;
            case FERRY->PEACOCK;
            case MOON->0xfd9135;
            case SINGER->0x563278;
            case TIDE->SHOAL;
            case DRUM->0xce4131;
            case POLE->0x4c93b4;
            case COVER->0x965451;
        };
        double t=h.t(),v=f.lift(t),a=f.turn(t);
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,1.071,0,10.144,1.91,7.014,coat);
        d.box(0,.229,0,10.438,.37,7.189,GOLD);
        if((f.id()&1)!=0){
            d.box(0,6.029,-3.289,7.127,8.368,1.139,coat);
            for(int s:SIDE){
                beam(d,SILK,.43,.42,s*4.364,10.669,-3.82,0,5.748,-3.889);
                d.box(s*5.161,10.145,0,3.639,1.012,7.285,coat);
                d.box(s*5.463,9.699,0,3.124,.221,7.316,GOLD);
                d.box(2.893*s,-1.237,-3.78,2.189,6.362,.477,coat);
            }
        }else{
            d.box(.59,6.514,-3.58,9.337,8.517,.971,coat);
            beam(d,SILK,.621,.461,-3.827,11.031,-4.168,4.291,3.726,-4.098);
            for(int j=0;j<3;j++)d.box(-2.787,5.697+j*1.041,-4.177,.524,.524,.411,GOLD);
            d.box(-3.663,1.024,-4.089,2.13,2.138,.731,coat);
        }
        d.pop();
        var top=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
        if(f.part()==WillowFolk.Part.FERRY){
            turn(d,12,0xb7772e,7.759,7.688,8.747,6.86,11.737,1.679,11.869,0);
            rim(d,7.788,7.751,.463,.149,SILK,12);
            rim(d,10.575,4.006,.511,.279,PEACOCK,12);
        }else if(f.part()==WillowFolk.Part.CUTTER || f.part()==WillowFolk.Part.SINGER){
            oval(d,BARK,0,9.491,2.321,2.913,2.863,2.954,k>1?10:6);
            rim(d,8.407,4.563,.713,.167,coat,9);
            rod(d,GOLD,.536,-4.713,7.783,2.674,5.601,11.13,2.674);
            if(k>0)tassel(d,SEAL,5.601,11.13,2.674,5.85,.109*sin(t*.073));
        }else if(f.part()==WillowFolk.Part.DRUM){
            d.box(0,6.36,0,9.647,1.824,9.781,coat);
            d.box(0,6.252,-4.997,1.66,1.44,.421,SILK);
            disc(d,0,6.249,-5.242,SEAL,.463);
        }else{
            int side=f.id()%3==1?-1:1;
            d.push(4.46*side,6.61,-3.36).lean(side*.447);
            for(int i=0;i<(k==0?3:6);i++){
                d.lean(PI/3);
                d.box(0,1.029,0,.782,1.759,.568,i%2==1?coat:SILK);
            }
            d.box(0,0,-.38,1.034,1.032,.892,GOLD);
            d.pop();
        }
        d.pop();
        if(h.work()<.01)return;
        switch(f.part()){
            case CUTTER->{
                // Portable shoulder organ. The crank pin is coaxial
                // with the right hand, even during a turn.
                d.push(0,16.061+h.lift(),-6.15);
                d.box(0,0,0,8.81,5.415,3.592,RIB);
                d.box(0,0,-1.884,8.982,4.946,.456,LACQUER);
                for(int s:SIDE)d.box(0,s*2.363,-2.13,9.13,.371,.294,GOLD);
                for(int i=0;i<6;i++){
                    d.box(-3.854+i*.659,0,-2.242,.317,2.531+.686*sin(a+i),.311,CANDLE);
                }
                d.pop();
                double z=right.z-.938;
                d.push(2.747,16.979+h.lift(),z).tip(-PI/2);
                rim(d,0,2.61,.529,.253,GOLD,10);
                turn(d,10,SLATE,.231,2.133,.309,2.133,.329,0);
                d.pop();
                rod(d,CANDLE,.432,2.747,16.979+h.lift(),z-.433,right.x,right.y,z-.433);
                rod(d,BARK,.736,right.x,right.y,z-.479,right.x,right.y,right.z+.719);
            }
            case FERRY->{
                d.push(left.x,left.y,left.z).tip(.19).lean(-.258+.258*v);
                rod(d,RIB,.706,0,-10.63,0,0,8.418,0);
                d.box(0,-10.427,0,2.472,5.751,.785,BARK);
                d.box(0,-12.77,0,2.506,.519,.871,SEAL);
                rim(d,5.74,.753,.829,.248,GOLD,7);
                d.pop();
            }
            case MOON->{
                d.push(left.x,left.y,left.z).lean(.217*sin(a*.5));
                d.box(0,1.866,0,.42,4.793,.513,BARK);
                glow(d);
                turn(d,10,0xffad3b,2.966,1.237,4.866,2.546,6.017,2.364,7.914,1.106);
                rim(d,5.432,2.544,.618,.213,CANDLE,10);
                rim(d,7.856,1.507,.647,.233,GOLD,9);
                if(k>0)tassel(d,SEAL,1.183,3.018,-.749,3.414,.243*sin(.16*t));
                d.pop();
            }
            case SINGER->{
                double cx=3.077,cy=16.247+h.lift(),z=right.z-.341;
                d.push(cx,cy,z).tip(-PI/2);
                rim(d,0,4.127,1.747,.354,RIB,12);
                turn(d,12,SILK,.897,3.638,1.031,3.639,1.031,0);
                d.pop();
                double end=left.x-3.524,up=left.y+2.518;
                rod(d,BARK,1.657,cx,cy,z,left.x,left.y,left.z);
                rod(d,BARK,1.657,left.x,left.y,left.z,end,up,left.z);
                for(int j=-1;j<=1;j++){
                    d.box(end-j*.774,up+j*.542,left.z,2.732,.481,.453,GOLD);
                    d.line(cx,cy+j*.42,z-1.18,end,up+j*.543,left.z-1.027,.063,CANDLE);
                }
            }
            case TIDE->{
                var p=left.lerp(right,.5F,new Vector3f());
                d.push(p.x,p.y,p.z).lean(atan2(right.y-left.y,right.x-left.x));
                d.box(0,.019,-.556,right.distance(left),3.217,2.619,PEACOCK);
                d.box(0,.016,-1.894,right.distance(left),2.772,.255,RIB);
                if(k>0)for(int i=0;i<9;i++){
                    d.push((i-4)*.941,.427*sin(i*1.23+a),-2.146).lean(PI/4);
                    d.box(0,0,0,.609,.61,.311,SILK);d.pop();
                }
                d.pop();
            }
            case DRUM->{
                double base=13.62+h.lift();
                d.push(0,base,-7.582).tip(-.27);
                turn(d,13,LACQUER,-2.842,4.058,-.642,5.186,2.269,4.54);
                rim(d,2.34,4.613,.52,.273,GOLD,13);
                turn(d,13,SILK,2.389,4.351,2.47,4.392,2.47,0);
                d.pop();
                for(int s:SIDE){
                    var hand=s<0?left:right;
                    double up=base+3.328+2.632*(1+s*cos(2*a));
                    rod(d,BARK,.439,hand.x,hand.y,hand.z,s*1.713,up,-8.493);
                    d.box(s*1.713,up,-8.493,1.109,1.456,1.107,SEAL);
                }
            }
            case POLE->{
                double at=left.y+5.472;
                rod(d,RIB,.473,left.x,left.y,left.z,left.x,at,left.z);
                rod(d,GOLD,.313,left.x-4.619,at,left.z,left.x+3.44,at,left.z);
                d.line(left.x-4.619,at,left.z,left.x-4.827,at-5.06,left.z,.076,SILK);
                d.push(left.x-4.827,at-6.317,left.z).lean(.193*sin(a)).yaw(-.226);
                oval(d,SEAL,0,0,0,3.017,1.398,1.159,7);
                d.box(-3.054,0,0,1.624,3.035,.327,GOLD);
                d.box(1.722,.167,-.966,.673,.749,.365,CANDLE);
                d.pop();
            }
            case COVER->{
                d.push(left.x,left.y,left.z+.139).lean(-.216);
                d.box(1.527,1.746,0,6.779,6.342,.791,SLATE);
                d.box(1.527,1.746,-.458,6.13,5.704,.346,SILK);
                for(int j=0;j<4;j++){
                    d.box(1.531+.472*j,2.264-j*.624,-.686,3.447-.633*j,.259,.114,j==0?SEAL:BARK);
                }
                d.pop();
                rod(d,BARK,.419,right.x+2.721,right.y+3.147,right.z,
                    right.x-2.416,right.y-2.479,right.z);
                d.box(right.x-2.74,right.y-2.888,right.z,.662,1.358,.677,SEAL);
            }
        }
    }
    private static void disc(FairPaint d,double x,double y,double z,int c,double r){
        d.push(x,y,z).tip(-PI/2);
        turn(d,7,c,0,r,.123,r,.125,0);
        d.pop();
    }
}
