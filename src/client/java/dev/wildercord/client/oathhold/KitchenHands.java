package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.Teahouse;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Work is measured in sixteenths of a block. Table height, the two
 * edges of the dough and the middle of the hand-off are in fixed
 * world units, even when a taller visitor takes the other cup handle. */
final class KitchenHands {
    private KitchenHands(){}
    private static final int BARK=0x6c2722, DARK_WOOD=0x441c21, RICE=0xfff1cf,
        BLACK=0x190e27, WINE=0x932039, TURQUOISE=0x08847f, INDIGO=0x132353, LEMON=0xffca42;
    private static final int[] COATS={0x224677,0xc73f31,0x0e347c,0x4b7b31,0x722161,0xcd6e28,
        0x176476,0x503897,0x547e9c,0x543521,0x067075,0x703754};
    static double bow(Teahouse f,double t,double work,int ready){
        if(f.id()>=11 && ready==0)return work*(f.id()==11?.106:.171+.097*cos(t*.125));
        double a=f.action(t);
        return work*switch(f.part()){
            case ROLL->.096+.112*a;
            case FOLD->.086+.108*a;
            case SKIPPER->.177-.266*a;
            case GUEST->.127+.192*a;
            case TEA->.061+.136*a;
            case SPICE->.066+.116*a;
            case LUTE->.152+.048*a;
            case BEAT->.116+.131*a;
            case COD->.186-.152*a;
            case SELL->.175-.18*a;
            case TASTE->.049+.192*f.pass(t)-.151*span(f.local(t),.481,.532,.561,.622);
            case LIGHT->.093+.166*f.pass(t)-.134*a;
        }-.091*work*f.hear(t)*(1-f.pass(t));
    }
    static Quaternionf spine(LampHands h,Teahouse f){
        double p=h.settlement()==1?f.pass(h.t()):0,v=f.action(h.t()),w=1-p;
        double twist=switch(f.part()){
            case ROLL->.093*(1-2*v);
            case FOLD->-.303+.237*v;
            case COD->.237*sin(h.t()*.062);
            case LUTE->-.362;
            case TEA->.143+.171*v;
            case SELL->-.215*v+.197;
            default->.097*h.breath()-.185*f.hear(h.t());
        };
        return new Quaternionf().rotationYXZ((float)(twist*w*h.work()),
            (float)(-.04-.819*h.bow()),(float)(.061*w*sin(f.local(h.t())*4*PI+f.id())));
    }
    static double gaze(LampHands h,Teahouse f){
        if(f.id()==12 && h.settlement()==0)return -.121;
        return f.hear(h.t())*.152+switch(f.part()){
            case ROLL,FOLD->-.167+.071*f.action(h.t());
            case LUTE->.18*h.breath();
            case GUEST,SKIPPER->-.281+.463*f.action(h.t());
            case LIGHT->.017+.128*f.action(h.t());
            case TASTE->-.013+.076*h.breath();
            case BEAT->.114+.094*f.action(h.t());
            case COD,SPICE->-.263+.257*f.action(h.t());
            default->-.156+.084*h.breath();
        };
    }
    static Vector3f hand(LampHands h,Teahouse f,int s){
        double t=h.t(),v=f.action(t),w=h.breath(),u=f.local(t);
        double x=4.19*s,y=16.281+h.lift()+.21*w,z=-6.61;
        switch(f.part()){
            case ROLL->{
                x=s*5.337+.344*sin(4*PI*u);y=19.51/h.size();z=(-7.84-1.687*v)/h.size();
            }
            case FOLD->{x=s*(1.612+1.057*v);y=19.611/h.size()+.921*v;z-=1.573+.319*w;}
            case SKIPPER->{
                if(s<0){x=-3.251+1.821*v;y+=2.632+4.172*v;z-=1.339-.536*v;}
                else{x=4.756;y-=1.286;z-=.744;}
            }
            case GUEST->{
                if(s<0){x=-2.091;y+=.514;z-=2.095;}
                else{x=5.851-.996*v;y+=.967+3.347*v;z-=.172+1.023*v;}
            }
            case TEA->{
                if(s<0){x=-4.287-.431*v;y+=.487+2.516*v;z-=2.136;}
                else{x=2.713;y+=.412;z-=3.035;}
            }
            case SPICE->{x=s<0?-2.673:3.047-v;y+=s>0?1.05+4.081*v:.517;z-=1.225+.68*v;}
            case LUTE->{
                if(s<0){x=-7.511+1.252*cos(u*6*PI);y+=4.094+.744*w;z-=1.388;}
                else{x=2.958+1.371*v;y+=-.377+2.959*v;z-=2.233;}
            }
            case BEAT->{x=4.238*s;y+=(s>0?v:1-v)*2.128+.425;z-=1.392;}
            case COD->{x=s*4.7;y=18.079/h.size()+3.413*v+.391*w*s;z=-8.355-.762*w;}
            case SELL->{x=s<0?-3.162:4.748;y+=s>0?2.936*v:1.445-.631*v;z-=1.189;}
            case TASTE,LIGHT->{
                double pass=h.settlement()==1?f.pass(t):0;
                double sip=f.id()==12 && h.settlement()==1?v:0;
                double rest=f.id()==11 && h.settlement()==1?span(u,.481,.526,.573,.622):0;
                x=s*(3.517-.241*sip+1.471*rest);
                y+=2.358+4.783*sip-4.018*rest;
                z-=.644-1.219*sip-2.629*rest;
                // The rim extends past the knuckles. Each person grips
                // a separate pair of handles on their own side.
                x+=pass*(s*3.373/h.size()-x);
                y+=pass*(18.631/h.size()-y);
                z+=pass*(-8.491/h.size()-z);
            }
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,Teahouse f,Vector3f a,Vector3f b,int k){
        int coat=COATS[f.id()-1];
        double t=h.t(),v=f.action(t),work=h.work();
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        clothes(d,f,coat,k);d.pop();
        var top=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
        face(d,f,coat,k);d.pop();
        if(work<=.001)return;
        var mid=a.lerp(b,.5F,new Vector3f());
        switch(f.part()){
            case ROLL->{
                rod(d,BARK,.923,a.x-1.572,a.y,a.z,b.x+1.572,b.y,b.z);
                beam(d,0xe39e5b,2.097,2.061,a.x+1.05,a.y-.246,a.z,b.x-1.05,b.y-.246,b.z);
                for(int s:new int[]{-1,1})d.box(mid.x+3.557*s,mid.y-.228,mid.z,.548,2.116,2.106,GOLD);
            }
            case FOLD->{
                d.push(mid.x,mid.y-.558,mid.z).scale(18.375-5.799*v,13.221+4.641*v,14.593);
                BambooWork.bun(d,k);d.pop();
            }
            case SKIPPER->{
                d.push(a.x,a.y-.936,a.z).tip(.729*v);
                cup(d,INDIGO,k);d.pop();
            }
            case GUEST,BEAT->{
                if(f.id()==4){
                    d.push(a.x,a.y-1.046,a.z).scale(9.44);
                    BambooWork.bowl(d,WINE,t,k,false);d.pop();
                    for(int s:new int[]{-1,1})rod(d,DARK_WOOD,.267,
                        b.x+.812,b.y+1.141,b.z+s*.471,b.x-4.346-v,b.y-.616,b.z-1.406+.21*s);
                    if(v>.47){
                        d.push(b.x-4.346-v,b.y-.856,b.z-1.406).scale(8.1);BambooWork.bun(d,1);d.pop();
                    }
                }else{
                    d.push(mid.x,mid.y-3.182,mid.z).scale(8.433);
                    BambooWork.bowl(d,INDIGO,t,k,false);d.pop();
                    for(int s:new int[]{-1,1}){
                        var p=s<0?a:b;
                        rod(d,0xe5ae62,.324,p.x+.51*s,p.y+.453,p.z+.287,p.x-3.396*s,p.y-2.269,p.z-.947);
                    }
                }
            }
            case TEA->{
                d.push(b.x,b.y-.931,b.z);cup(d,WINE,k);d.pop();
                d.push(a.x,a.y-.43,a.z).lean(-.693*v).scale(10.01);
                BambooWork.tea(d,k);d.pop();
            }
            case SPICE->{
                d.push(a.x+1.723,a.y-1.075,a.z);
                turn(d,9,0x54495b,0,1.277,.527,1.803,2.191,2.367,2.191,2.154,1.415,0);
                rim(d,1.923,2.437,.391,.069,COPPER,9);d.pop();
                rod(d,0xc18148,1.206,b.x+.768,b.y+2.057,b.z,b.x-2.763,b.y-1.123,b.z-.177);
            }
            case LUTE->lute(d,a,b,k);
            case COD->fish(d,mid,t,k);
            case SELL->{
                d.push(a.x,a.y,a.z).tip(-.542).scale(8.71);
                FairBindings.volume(d,INDIGO,k);d.pop();
                rod(d,BARK,.481,b.x,b.y,b.z,a.x+1.173,a.y+1.492,a.z-1.51);
            }
            case TASTE,LIGHT->{
                if(f.bowl(t,h.settlement()==1)){
                    double reach=h.settlement()==1?f.pass(t):0;
                    d.push(mid.x,mid.y-1.169/h.size(),mid.z-2.757*reach/h.size())
                        .tip(f.id()==12?.31*v:0).scale(1/h.size());
                    for(int i:new int[]{-1,1}){
                        rod(d,GOLD,.584,i*3.374,1.247,-3.072,i*3.374,1.247,3.072);
                        for(int j:new int[]{-1,1})
                            rod(d,GOLD,.553,i*3.374,1.247,j*2.573,i*1.762,1.406,j*1.342);
                    }
                    d.scale(11.831);
                    BambooWork.bowl(d,INDIGO,t,k,true);d.pop();
                }else if(f.id()==12 && h.settlement()==0){
                    d.push(a.x,a.y+2.416,a.z).scale(5.031);
                    CoralLamp.globe(d,3,t,1);d.pop();
                    rod(d,BARK,.28,b.x+.253,b.y+1.221,b.z,a.x+.828,a.y-.382,a.z-1.03);
                }
            }
        }
    }
    private static void cup(FairPaint d,int c,int k){
        turn(d,k==2?12:7,c,0,0,0,1.222,2.821,1.772,2.81,1.58,2.25,1.56);
        band(d,2.342,1.624,2.342,0,BARK,9);
        rim(d,2.681,1.791,.242,.058,GOLD,9);
        d.box(.047,1.17,-1.532,.781,.424,.281,RICE);
    }
    private static void clothes(FairPaint d,Teahouse f,int c,int k){
        boolean apron=f.id()<=2 || f.id()==6 || f.id()==9 || f.id()==11;
        int belt=apron?RICE:f.id()==3?LEMON:WINE;
        d.box(0,1.332,0,10.123,1.421,7.23,c);
        d.box(0,.753,0,10.379,.321,7.391,belt);
        d.box(3.474,.96,-3.752,1.31,.862,.572,GOLD);
        if(apron){
            d.box(0,4.323,-3.657,8.747,7.247,.572,c);
            d.box(0,-1.585,-3.492,7.821,3.211,.846,c);
            for(int s:new int[]{-1,1}){
                beam(d,c,1.32,.701,s*4.341,10.165,-3.372,s*2.45,7.415,-3.714);
                d.box(2.653*s,6.571,-4.015,.681,.687,.326,GOLD);
            }
            d.box(0,3.431,-4.013,3.964,2.843,.288,RICE);
            d.box(0,3.82,-4.297,3.162,.547,.259,c);
        }else{
            for(int s:new int[]{-1,1}){
                d.box(5.184*s,9.399,0,3.917,1.767,6.842,c);
                beam(d,f.id()==7?TURQUOISE:c,1.813,1.031,s*4.11,9.949,-3.681,s*.522,3.389,-3.72);
                if(k>0)beam(d,LEMON,.449,.344,s*3.501,9.848,-4.184,s*.573,4.374,-4.186);
            }
            if(f.id()==3){
                for(int j=0;j<3;j++)for(int s:new int[]{-1,1})
                    d.box(s*2.753,2.639+j*1.644,-4.148,.611,.622,.514,GOLD);
            }else{
                d.box(0,8.821,-3.237,10.227,2.394,2.796,c);
                d.box(-2,6.518,-4.098,1.855,4.938,1.082,c);
            }
        }
    }
    private static void face(FairPaint d,Teahouse f,int c,int k){
        int id=f.id();
        if(id==1 || id==2){
            d.box(0,8.073,0,10.184,1.978,9.661,RICE);
            if(id==1){
                d.push(0,9.121,.278).lean(-.097);
                turn(d,10,RICE,-.12,4.914,2.63,5.393,3.627,0);
                for(int i=0;i<7;i++){
                    d.push(0,0,0).yaw(i*PI/3.5);
                    oval(d,SNOWCAP,0,2.419,4.193,2.698,2.287,2.636,7);d.pop();
                }
                d.pop();
            }else{
                d.box(0,7.752,0,10.384,.509,9.892,WINE);
                d.box(-4.951,8.357,3.764,3.011,1.883,2.826,BRICK);
                d.push(-5.133,7.726,4.619).lean(.351);
                d.box(0,-1.633,0,.726,4.322,1.274,WINE);d.pop();
            }
        }else if(id==3){
            d.push(0,8.242,0).lean(.091);
            turn(d,10,INDIGO,-.431,5.3,1.19,5.339,2.324,6.603,2.982,5.239,3.261,0);
            d.box(0,-.032,-4.374,8.448,.623,4.026,BLACK);
            d.box(0,.972,-5.447,1.625,1.481,.596,GOLD);d.pop();
            for(int s:new int[]{-1,1}){
                d.box(4.663*s,1.197,0,1.339,4.861,6.937,SILK);
                d.box(3.676*s,.109,-4.593,2.813,1.92,1.191,SNOWCAP);
            }
            d.box(0,-.86,-4.071,7.622,1.577,2.29,SILK);
        }else if(id==6 || id==8){
            d.push(0,8.732,.067).lean(id==8?.163:-.103);
            turn(d,12,0xdd9335,-.413,7.281,.164,7.362,3.517,1.138,3.591,0);
            rim(d,.032,7.594,.571,.118,GOLD,12);
            for(int i=0;i<8;i++){
                d.push(0,0,0).yaw(i*PI/4);
                rod(d,RICE,.171,0,.223,7.311,0,3.614,1.153);d.pop();
            }
            d.pop();
        }else{
            d.box(0,7.884,0,10.234,1.512,9.776,c);
            if(id==7 || id==5 || id==10){
                for(int i=0;i<(id==7?7:2);i++){
                    double a=i*PI*.477;
                    oval(d,id==5?DARK_WOOD:BLACK,3.484*cos(a),8.573+1.283*sin(3*a),3.88*sin(a),2.195,2.416,2.367,7);
                }
                for(int s:new int[]{-1,1})d.box(5.343*s,1.962,-.737,.692,2.078,.651,GOLD);
                d.box(3.759,7.528,-4.684,2.423,2.037,1.174,f.id()==7?CORAL:GOLD);
            }else{
                turn(d,10,c,8.394,5.213,9.971,4.622,10.924,0);
                d.box(-1.288,7.923,-4.923,1.138,.996,.544,CANDLE);
            }
            if(id==12 || id==10){
                for(int s:new int[]{-1,1}){
                    d.push(s*2.14,3.26,-4.427).tip(-PI/2);
                    rim(d,0,1.714,.431,.231,GOLD,9);
                    d.pop();
                }
                d.box(0,3.354,-4.469,1.489,.298,.462,BLACK);
            }
        }
    }
    private static void lute(FairPaint d,Vector3f hand,Vector3f pick,int k){
        // The fretting hand carries the neck. The sounding box stays
        // against the player's hip as the other hand crosses the strings.
        d.push(pick.x*.224+2.219,hand.y-4.324,hand.z+.881);
        double x=hand.x-(pick.x*.224+2.219);
        d.lean(atan2(4.324,x));
        d.scale(1,-1,-1);
        oval(d,BARK,0,0,0,4.652,3.954,2.131,k==2?11:8);
        d.push(0,0,1.281).tip(PI/2);
        turn(d,12,0xe89e4e,0,3.873,.879,3.711,.925,0);
        rim(d,.993,1.106,.243,.166,GOLD,11);
        band(d,.987,.997,.994,0,BLACK,10);d.pop();
        double len=hypot(x,4.324)+2.961;
        d.box(len*.5+.887,0,1.117,len-1.75,1.543,1.427,DARK_WOOD);
        d.box(len-.228,0,1.114,2.714,1.854,1.538,0xdb7a2c);
        for(int s:new int[]{-1,1}){
            d.box(len-1.121,s*1.141,1.012,.61,.648,.847,GOLD);
            d.box(len+.187,s*1.191,1.012,.614,.837,.819,GOLD);
        }
        d.box(-2.174,0,2.291,.431,2.459,.413,DARK_WOOD);
        for(int i=-1;i<=1;i++)rod(d,SILK,.072,-2.181,i*.543,2.611,len-.508,i*.164,2.011);
        d.pop();
    }
    private static void fish(FairPaint d,Vector3f mid,double t,int k){
        d.push(mid.x,mid.y+.54,mid.z).lean(.127*sin(.397*t)).yaw(.172*cos(t*.314));
        oval(d,0x497aad,0,0,0,6.111,1.888,1.613,k==2?12:8);
        oval(d,0xbce1ea,.16,-.842,0,4.947,1.258,1.588,8);
        d.push(-5.156,0,0).yaw(.641*sin(t*.264));
        for(int s:new int[]{-1,1})beam(d,0x127988,.73,1.175,0,0,0,-2.819,1.433*s,0);
        d.pop();
        d.box(4.344,.274,-1.44,.802,.842,.442,BLACK);
        for(int i=-1;i<=1;i++)d.box(i*1.338,.054,-1.686,.461,2.342,.29,TEAL);
        d.pop();
    }
    private static final int BRICK=0xb52424,TEAL=0x27c7bc;
}
