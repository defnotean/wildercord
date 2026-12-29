package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.SillFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

import static dev.wildercord.client.oathhold.WindowDress.*;

/** The pin spans two grips. A thread runs all the way from the reel
 * to the other hand. The same reach-limited wrists drive the line,
 * the pestle, the key and the chisel. Front is negative z. */
final class ShopTools {
    static final int STEEL_BLUE=0x84bbce,CHROME=0xc4e4f7;
    private ShopTools(){}

    static void draw(FairPaint d,LampHands h,SillFolk f,Vector3f a,Vector3f b,int k){
        double t=h.t(),c=f.workTime(t),attend=f.attention(t);
        double size=1-step(attend,.23,.881);
        if(size<=0)return;
        var m=a.lerp(b,.5F,new Vector3f());
        d.push(m.x,m.y,m.z).scale(size).push(-m.x,-m.y,-m.z);
        switch(f.job()){
            case BREAD->pin(d,h,a,b,m,c,k);
            case CLOTH->thread(d,a,b,c,k);
            case TEA->tea(d,a,b,m,c,k);
            case IRON->key(d,a,b,c,k);
            case HORSE->carve(d,a,b,c,k);
            case INK->CounterCurios.map(d,a,b,c,k);
            case FISH->CounterCurios.fish(d,a,b,c,k);
            case CASH->CounterCurios.coin(d,a,b,c,k);
            case MUSIC->CounterCurios.box(d,a,b,c,k);
            default->throw new IllegalArgumentException();
        }
        d.pop();d.pop();
    }
    private static void pin(FairPaint d,LampHands h,Vector3f a,Vector3f b,Vector3f m,double c,int k){
        // The paddle stays on the sill while the pin rolls over it.
        d.push(0,17.759/h.size(),-10.012/h.size());
        d.box(0,.127,-.112,10.018,.281,7.93,SADDLE);
        d.box(0,.346,-.016,9.931,.173,7.819,STRAW);
        double thin=.073*sin(c*2);
        oval(d,LINEN,0,.604,.219,3.739,.662+thin,3.338-thin*3,9);
        d.pop();
        rod(d,SADDLE,.814,a.x-.826,a.y,a.z,b.x+.826,b.y,b.z);
        d.push(m.x,m.y-.236,m.z-.91).tip(1.824*sin(c*2)).lean(-PI*.5);
        turn(d,9,0xd78237,-3.263,0,-3.261,.718,-2.976,1.201,2.976,1.201,3.265,.718,3.266,0);
        if(k>0){
            for(int s:PAIR)rim(d,2.672*s,1.201,.228,.064,STRAW,9);
            d.box(0,0,1.114,.27,4.752,.221,0xffbb79);
        }
        d.pop();
    }
    private static void thread(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        d.push(a.x,a.y+.961,a.z-1.929).lean(-.184);
        turn(d,9,CLARET,-1.25,1.355,2.45,1.355);
        for(double y:new double[]{-1.38,2.423})rim(d,y,1.481,.324,.121,STRAW,9);
        if(k>0)for(int i=0;i<6;i++)rim(d,-.918+i*.574,1.362,.235,.061,GOLD,8);
        d.pop();
        double sx=a.x+.44,sy=a.y+2.737,sz=a.z-3.277;
        double x=b.x-.339,y=b.y+1.48,z=b.z-1.938;
        double base=(sy+y)*.5-.307-(.5-.5*cos(c))*2.79;
        double mx=(x+sx)*.5;
        bend(d,0xffcf40,.224,sx,sy,sz,(sx+mx)*.5,(sy+base)*.5-.32,sz-.416,
            mx,base,sz-.376,(x+mx)*.5,(y+base)*.5-.27,(z+sz)*.5,x,y,z);
        rod(d,CHROME,.204,x-.86,y-.976,z,x+1.151,y+1.033,z);
        if(k>0){
            d.push(x+1.076,y+.996,z).yaw(PI);halo(d,.307,.123,6);d.pop();
        }
    }
    private static void tea(FairPaint d,Vector3f a,Vector3f b,Vector3f m,double c,int k){
        double x=b.x-2.125,y=b.y-.419,z=b.z-1.776;
        d.push(x,y,z);
        // Rita's fluted granite mortar. The foot is narrow enough to
        // sit in her left palm. The leaves tuck under a worn lip.
        int ash=0xab9989,edge=0xd5c4ac,shadow=0x766357;
        turn(d,10,shadow,-2.011,0,-2.004,1.739,-1.621,1.817);
        turn(d,10,ash,-1.655,1.729,-1.326,2.087,.611,2.677,.687,0);
        rim(d,.685,2.698,.411,.237,edge,10);
        turn(d,9,MOSS,.974,2.416,.998,0);
        if(k>0){
            for(int j=0;j<8;j++){
                d.push(0,.974,0).yaw(j*.78);
                plume(d,j%2==0?JADE:0xa4da39,LINEN,0,0,1.11,.433,1.138+.384*cos(c+j),2.619,1.199,.142,false);
                d.pop();
            }
            for(int j=0;j<10;j++){
                d.push(0,-.451,0).yaw(j*PI*.2).tip(-.298);
                d.box(0,0,-2.345,.226,1.86,.243,j%2==0?0x91806e:0x887462);
                d.pop();
            }
            rim(d,-1.298,2.069,.18,.093,shadow,10);
        }
        d.pop();
        var low=new Vector3f((float)(x+.986*sin(c*2)),(float)(y+.941),(float)(z+.928*cos(c*2)));
        var handle=new Vector3f(a).sub(low);
        var top=new Vector3f(a).fma(.508F,handle);
        rod(d,0xb7a590,1.038,low.x,low.y,low.z,top.x,top.y,top.z);
        oval(d,edge,top.x,top.y,top.z,.68,.651,.68,7);
        oval(d,shadow,low.x,low.y,low.z,1.087,.891,1.087,7);
    }
    private static void key(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        double x=b.x+.324,y=b.y+.071,z=b.z-1.878;
        d.push(x,y,z);
        d.box(0,.014,0,.771,6.354,.793,GOLD);
        d.box(-.651,-2.487,0,1.904,.634,.735,GOLD);
        d.box(-.373,-1.511,0,1.458,.392,.613,GOLD);
        for(int j=0;j<3;j++){
            d.push(0,3.873,0).lean(j*2*PI/3).push(0,1.13,0).yaw(PI);
            halo(d,.977,.387,7);d.pop();d.pop();
        }
        d.box(0,3.907,-.129,1.113,1.123,.699,CANDLE);
        d.pop();
        double off=.16+.66*cos(c*3);
        var p=new Vector3f((float)(x+.084),(float)(y+2.092+off),(float)(z-.338));
        var dir=new Vector3f(p).sub(a).normalize();
        var end=new Vector3f(p).fma((float)(3.115+1.313*sin(3*c)),dir);
        var grip=new Vector3f(a).fma(1.074F,dir);
        var tip=new Vector3f(a).fma(-1.929F,dir);
        beam(d,STEEL_BLUE,.988,.533,grip.x,grip.y,grip.z,end.x,end.y,end.z);
        rod(d,SADDLE,.776,tip.x,tip.y,tip.z,grip.x,grip.y,grip.z);
        if(k>0)for(int i=0;i<5;i++){
            var point=grip.lerp(end,.297F+.14F*i,new Vector3f());
            d.box(point.x,point.y,point.z-.389,.206,.667,.301,CHROME);
        }
    }
    private static void carve(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        double x=b.x-.911,y=b.y+.121,z=b.z-2.181;
        d.push(x,y,z).yaw(-.392);
        d.box(0,.066,0,4.744,.508,1.96,SADDLE);
        for(int j:PAIR){
            d.box(j*1.343,.943,0,.632,1.681,1.176,STRAW);
            d.push(j*1.356,1.177,-.381).lean(PI*.25);
            d.box(0,0,-.456,.736,.721,.278,LINEN);d.pop();
        }
        d.box(0,2.123,0,3.662,1.366,1.637,STRAW);
        d.push(1.455,3.008,0).lean(-.341);
        d.box(0,0,0,1.063,2.169,1.398,STRAW);d.pop();
        d.box(2.111,3.876,0,1.996,1.191,1.246,LINEN);
        d.box(1.583,4.684,0,.547,.882,.723,STRAW);
        if(k>0){
            d.box(2.052,4.078,-.639,.311,.321,.217,WALNUT);
            d.box(0,2.569,0,1.198,.732,1.788,CLARET);
            plume(d,SADDLE,GOLD,-1.477,2.491,0,-2.531,1.432,0,.713,.192,false);
        }
        d.pop();
        var p=new Vector3f((float)(x-1.841),(float)(y+1.829+.672*cos(c*2)),(float)(z-.673));
        var tip=a.lerp(p,.927F,new Vector3f());
        var middle=a.lerp(p,.377F,new Vector3f());
        rod(d,WALNUT,.743,a.x-1.239,a.y+.398,a.z,middle.x,middle.y,middle.z);
        beam(d,CHROME,.968,.263,middle.x,middle.y,middle.z,tip.x,tip.y,tip.z);
    }
}
