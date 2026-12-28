package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.ShoreFolk;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The visitor brings the subject's little enamel sign. Friends at
 * alternate bays meet at the lamp and hold their two signs together. */
final class ShoreKit {
    private ShoreKit(){}
    static double stroke(ShoreFolk f,double t){return 2*PI*t/(23+7*(f.id()%5))+f.id();}
    static double bow(ShoreFolk f,double t,double work){
        return work*switch(f.office()){
            case RELATIVE,PILOT->-.077+.062*sin(stroke(f,t));
            case CLEAN,ARTIST->.209+.145*sin(stroke(f,t));
            case LIGHT,CLERK->.162+.106*cos(stroke(f,t));
            default ->.145+.055*cos(stroke(f,t));
        }+.146*f.offer(t);
    }
    static Quaternionf spine(LampHands h,ShoreFolk f){
        return new Quaternionf().rotationYXZ(
            (float)(h.speed()*.144*cos(h.stride())-.211*h.work()*cos(stroke(f,h.t()))),
            (float)(-.038-.56*h.bow()),(float)(.089*h.work()*sin(stroke(f,h.t()))));
    }
    static double gaze(LampHands h,ShoreFolk f){
        return (.26+.131*cos(.087*h.t()))*h.work()+.059*f.call(h.t())-.118*f.offer(h.t());
    }
    static Vector3f hand(LampHands h,ShoreFolk f,int s){
        double t=h.t(),stroke=stroke(f,t),p=sin(stroke),v=cos(stroke);
        double x=s*4.965,y=17.297+.368*h.breath(),z=-6.914;
        double w=h.work(),offer=f.offer(t);
        if(s<0){
            double wave=sin(3*stroke);
            switch(f.office()){
                case PILOT -> {y+=6.155*w;z+=.966*w;x+=w*.938;}
                case RELATIVE -> {y+=(6.781+.93*p)*w;x+=2.135*v*w;}
                case CLEAN -> {x+=1.621*v*w;y+=4.527*w+1.814*p*w;z-=2.367*w;}
                case CLERK -> {y+=.653*wave*w;x+=2.15*w;}
                case LIGHT -> {y+=(2.47+3.239*p)*w;}
                case ARTIST -> {y+=(6.112+wave)*w;z-=1.04*w;}
                case FLORIST -> {x+=.722*p*w;z-=1.466*v*w;}
            }
            x-=.24*offer;
        }else{
            y+=w*(2.561+.825*v)+1.393*offer;
            x-=1.017*offer;
            z-=offer*4.87;
        }
        return new Vector3f((float)x,(float)(y+h.lift()),(float)z);
    }
    static void draw(FairPaint d,LampHands h,ShoreFolk f,Vector3f a,Vector3f b,int detail){
        int cloth=f.side()>0?CLARET:PEACOCK;
        int trim=f.side()>0?FIRE:JADE;
        double q=stroke(f,h.t());
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,.79,0,9.566,2.179,6.822,cloth);
        d.box(0,.179,0,9.621,.617,6.941,GOLD);
        d.push(0,6.231,-3.597).lean(-.713);
        d.box(0,0,0,1.774,13.267,.514,cloth);
        d.box(.858,0,-.063,.337,13.345,.582,trim);
        d.box(-.858,0,-.063,.337,13.345,.582,GOLD);
        d.pop();d.pop();
        if(detail>0){
            var head=h.spine().transform(new Vector3f(0,11.85F,0));
            d.push(head.x,11.4+h.lift()+head.y,head.z).rotate(h.gaze());
            d.box(0,6.683,0,10.026,.757,10.293,cloth);
            d.box(0,6.483,-5.068,10.114,.411,.399,trim);
            d.push(4.889,6.677,-1.212).tip(.341).lean(.465);
            d.box(0,0,0,1.328,1.757,2.018,CANDLE);
            for(int s:SIDE)rod(d,s>0?trim:GOLD,.667,.21,0,0,2*s,4.537,s*1.109);
            d.pop();d.pop();
        }
        d.push(b.x,b.y,b.z-.94).yaw(PI+.117*sin(q)).lean(.021*cos(q)).scale(4.67);
        HighWaterMarks.emblem(d,f.id(),detail);
        d.pop();
        d.push(a.x,a.y,a.z).lean(.119*sin(q));
        switch(f.office()){
            case CLERK -> {
                d.box(0,.263,-.254,3.262,4.447,.617,SILK);
                for(int i=-2;i<=2;i++)d.box(.176,i*.581,-.625,2.16,.197,.116,INDIGO);
            }
            case CLEAN -> {
                d.box(0,-.688,-.992,3.584,3.644,1.121,SILK);
                d.box(.936,-.64,-1.637,.551,3.693,.267,cloth);
            }
            case LIGHT -> {
                d.box(0,1.177,-.584,1.476,4.934,1.442,WHITE_WAX);
                oval(d,LIGHT,0,4.258,-.583,.547,.883,.578,7);
            }
            case ARTIST -> {
                rod(d,COPPER,.589,0,-2,0,.861,4.331,-.586);
                d.box(.883,4.123,-.63,1.865,1.981,1.1,GOLD);
            }
            case PILOT -> {
                rod(d,DARK,1.761,0,0,.374,0,0,-4.966);
                d.box(0,0,-4.99,2.253,2.253,.524,BRASS);
                d.box(0,0,-5.373,1.815,1.814,.268,JADE);
            }
            case FLORIST -> {
                for(int j=-1;j<=1;j++){
                    rod(d,MOSS,.431,0,0,0,2.163*j,3.61-j*.86,0);
                    oval(d,j==0?LIGHT:CORAL,2.163*j,3.61-j*.86,0,1.441,1.54,1.352,7);
                }
            }
            default -> d.box(0,0,-.529,1.691,2.367,.734,trim);
        }
        d.pop();
    }
    private static final int WHITE_WAX=0xfff1d4;
}
