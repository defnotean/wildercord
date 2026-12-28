package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.LanternFamily;
import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.Procession;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/** The lantern is always drawn between the hands until the actual
 * moment of release. At school, keep turning up to follow the wick. */
final class LanternMakers {
    private LanternMakers(){}
    private static final int[] DYES={
        0xba242b,0x762342,0x152455,0x675027,0x99262d,0xc14656,0x712c74,0x5c3062,
        0x095678,0x163350,0x204d47,0x148e96,0x044559,0x076069,0x3d339c,0x282e53
    };
    private static final int[] LINING={
        0xffcc46,0x72efee,0xff8fa8,0xadede1,0xfea555,0xffcc7b,0xffeddb,0xffb9d4,
        0x70ede0,0xffb956,0xfe8176,0x9ce8ff,0xffeb9d,0xfd6e36,0xd5a7fd,0x87f1bd
    };
    record Friend(int id,boolean blue,PlannedSpawn post) implements Procession {
        @Override public String name(){return "Two Windows";}
        @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
        @Override public double local(double t){return t;}
        @Override public LoftFolk.Step step(double t){
            return new LoftFolk.Step(0,0,post.yaw(),span(t,-7,11,135,152));
        }
        double bow(double t){return .288*span(t,0,22,42,69)-.163*span(t,68,88,121,147);}
        double look(double t){return -.243+.33*FairPaint.step(t,21,47)+.401*FairPaint.step(t,83,114);}
        double open(double t){return FairPaint.step(t,16,55);}
        double lift(double t){return span(t,51,91,95,137);}
        double letGo(double t){return FairPaint.step(t,86,105);}
    }
    static double bow(LanternFamily f,double t){
        double k=f.work(t);
        return switch(f.seat()){
            case 0,1 -> .121+.178*k-.339*f.send(t);
            case 2,3 -> .127+.128*k*(1+.397*cos(t*.279));
            case 4,5 -> .073+.121*k;
            default -> .082+.064*cos(t*.143)-.134*f.call(t);
        };
    }
    static Quaternionf spine(LampHands p,LanternFamily f){
        double t=p.t(),side=(f.id()&1)==0?1:-1;
        double turn=(f.seat()<2?.16:.242)*sin(.091*t+f.id())+side*.263*f.call(t);
        double lean=side*(.021+.057*f.work(t))+.044*sin(t*.19);
        return new Quaternionf().rotationYXZ((float)(p.work()*turn),(float)(-.09-.59*p.bow()),(float)(p.work()*lean));
    }
    static Vector3f hand(LampHands h,Friend f,int side){
        double t=h.t(),lift=f.lift(t),a=f.letGo(t),u=f.open(t);
        double x=3.533-.296*u+2.961*a,fold=(1-u)*sin(t*.37+side*.842);
        double y=15.988+1.677*u+7.197*lift+.616*fold-.949*a;
        double z=-6.677-1.017*u+.267*fold;
        return reach(h,side,x,y,z);
    }
    private static Vector3f reach(LampHands h,int side,double x,double y,double z){
        double w=h.work();
        return new Vector3f((float)(side*(6.44+(x-6.44)*w)),(float)(h.lift()+13.42+(y-13.42)*w+.268*h.breath()),
            (float)(-2.357+(z+2.357)*w));
    }
    static Vector3f hand(LampHands h,LanternFamily f,int s,boolean lead){
        double t=h.t(),k=f.work(t),u=sin(.229*t+f.id()),v=cos(.167*t+f.id());
        double x,y,z;
        switch(f.seat()){
            case 0 -> {
                double give=f.send(t);
                x=3.268-.29*give+.828*k*(1-give)*s*u;
                y=16.216+7.045*give+1.129*k*u*s;
                z=-7.267+.416*s*v;
            }
            case 1 -> {
                x=lead?5.64-1.873*k:3.917;
                y=lead?17.629+k*(2.907+2.121*u):17.29+.521*v;
                z=lead?-4.69-2.293*k:-7.346;
            }
            case 2,3 -> {
                x=lead?3.833+1.651*u:4.064;
                y=lead?18.027+k*(1.26+1.393*v):15.877+1.759*k;
                z=lead?-7.387+1.183*v:-6.527;
            }
            case 4,5 -> {
                x=lead?4.267+.356*v:3.781;
                y=lead?16.382+(4.76+.651*v)*k:15.467+1.511*k;
                z=lead?-5.237-1.633*k:-7.946;
            }
            default -> {
                x=lead?6.165:5.49+.669*k;
                y=lead?17.237+3.726*k:14.768+1.719*f.call(t);
                z=lead?-5.621-.923*k:-4.806+1.221*u;
            }
        }
        return reach(h,s,x,y,z);
    }
    static void release(FairPaint d,LampHands h,Friend f,Vector3f a,Vector3f b,int lod){
        double t=h.t();
        if(t>147)return;
        var at=a.lerp(b,.5F,new Vector3f());
        // New height continues from the last shared grip, even as the
        // hands move down and separate. The wick catches first.
        double age=max(0,t-91),rise=age*(.227+.0119*age);
        double x=at.x+(1-cos(age*.082))*2.319;
        double y=at.y+rise+6.44*(1-f.lift(t))*f.letGo(t);
        double z=at.z-.091*age;
        d.push(x,y,z).yaw(.016*t).lean(.09*sin(.183*t)).scale(6.363*(1-step(t,136,147)));
        FestivalLamp.light(d,f.blue,f.open(t),t,lod);
        d.pop();
    }
    static void draw(FairPaint d,LampHands h,LanternFamily f,Vector3f a,Vector3f b,int s,int lod){
        int dye=DYES[f.id()-1],trim=LINING[f.id()-1];
        double t=h.t();
        d.push(0,11.384+h.lift(),0).rotate(h.spine());
        d.box(0,2.371,0,9.396,4.796,6.759,dye);
        d.box(0,1.046,0,9.769,1.35,6.918,trim);
        for(int q:SIDE){
            if(f.seat()%3==0 || q==s)
                beam(d,trim,1.37,.693,q*3.754,10.943,-2.633,-q*2.618,2.004,-3.316);
            d.box(4.706*q,9.767,0,2.068,1.356,6.182,dye);
            if(lod>0)d.box(4.893*q,9.178,0,2.261,.455,6.218,trim);
        }
        d.push(-s*3.069,1.802,-3.583).lean(-.709*s);
        d.box(0,0,0,1.75,1.75,.543,HONEY);
        d.box(0,0,-.36,1.219,1.219,.319,dye);
        d.pop();
        if(lod>0)tassel(d,trim,-s*3.1,1.168,-3.548,5.087,.124*cos(t*.216));
        if(!f.head() && f.seat()<6){
            d.box(0,-2.151,-3.182,5.83,4.848,.549,dye);
            d.box(0,-3.572,-3.499,5.887,.36,.203,trim);
        }else for(int q:SIDE){
            d.push(q*1.183,2.092,3.337).tip(-.277+.138*cos(.113*t+q)).lean(q*.182);
            d.box(0,-3.533,0,1.796,7.745,.518,trim);
            d.box(0,-6.641,0,1.903,.714,.628,GOLD);
            d.pop();
        }
        d.pop();
        if(h.portrait())return;
        double u=f.work(t);
        if(f.head()){
            var at=a.lerp(b,.5F,new Vector3f());
            d.push(at.x,at.y-(f.red()?.68:0),at.z-.287).yaw(.194*sin(.169*t)).lean(.127*cos(t*.238)).scale(f.red()?3.06:6.432);
            if(f.red())RedCrown.fly(d,.33*t,.076*sin(t*.225),0,false);
            else FestivalLamp.light(d,true,.159+.691*u+.148*f.send(t),t,lod);
            d.pop();
        }else if(f.seat()==1){
            d.push(b.x,b.y,b.z).tip(PI*.5).lean(.176*cos(.197*t));
            rim(d,.13,4.188,.36,.082,GOLD,12);
            d.pop();
            d.push(a.x,a.y,a.z).tip(-.528-1.151*u).lean(-.285*s);
            d.box(0,2.71,0,.564,8.752,.574,RUSSET);
            if(f.red())d.box(0,6.346,0,2.235,1.944,1.027,STEEL);
            else oval(d,FIRE,0,6.32,0,1.858,2.431,1.858,8);
            d.pop();
        }else if(f.seat()<6){
            d.push(b.x,b.y,b.z).tip(.253).lean(-.121*s);
            if(f.seat()%2==0){
                turn(d,9,dye,-1.192,0,-.946,1.744,1.861,2.24);
                rim(d,1.839,2.316,.331,.086,trim,9);
                turn(d,9,f.red()?0xfbd185:JADE,1.854,2.164,1.867,0);
            }else{
                d.box(0,.39,0,6,.427,5.63,SILK);
                d.box(0,.64,0,2.219,.126,2.046,dye);
            }
            d.pop();
            d.push(a.x,a.y,a.z).lean(-.236*s).tip(.251+.47*u);
            d.box(0,.513,0,.578,8.873,.592,RUSSET);
            if(f.seat()==5 && f.red()){
                for(int j=-3;j<=3;j++){
                    double k=j*.295;
                    rod(d,j%2==0?SILK:trim,.739,0,2,0,sin(k)*6.91,cos(k)*7.223+2,0);
                }
            }else oval(d,f.seat()==2?LEAD:trim,0,-3.35,0,.567,1.493,.56,6);
            d.pop();
        }else{
            double lift=6.672+1.633*u;
            rod(d,STEEL,.446,a.x,a.y-2.143,a.z,a.x,a.y+lift,a.z);
            rod(d,HONEY,.45,a.x-.678*s,a.y+lift,a.z,a.x+3.155*s,a.y+lift,a.z);
            d.push(a.x+2.796*s,a.y+lift-3.613,a.z).lean(.152*sin(.125*t)).scale(5.816);
            FestivalLamp.light(d,!f.red(),1,t,lod);
            d.pop();
        }
    }
}
