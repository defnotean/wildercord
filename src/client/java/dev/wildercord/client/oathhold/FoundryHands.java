package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BellFoundry;
import org.joml.Vector3f;

/** The tools share the exact wrist targets used by the two-bone rig.
 * Only the moment of contact is fixed in blocks. A shorter founder
 * raises the hammer higher to reach the same bronze crown. */
final class FoundryHands {
    private FoundryHands(){}
    static double gather(BellFoundry f,double t){
        double b=f.beat(t);
        return span(b,169,198,203,216)+span(b,362,380,385,395);
    }
    static double bow(BellFoundry f,double t,double work){
        double listen=f.call(t);
        double sway=sin(.167*t+f.id());
        double lean=switch(f.job()){
            case FOUNDER -> .2+.142*f.tap(t)-.433*gather(f,t);
            case WAX,VELLUM -> .192+.088*sway;
            case WICK,LANTERN -> -.061+.183*f.meet(t);
            case BASKET,NOTE -> .128+.076*sway;
            case TUNER -> .325+.142*sway;
            case TONGS -> .228*f.meet(t)-.151*sway;
            case BUD,MEASURE -> .089*sway;
            case SPOOL -> -.057+.118*cos(.274*t);
        };
        return work*(lean-.156*listen);
    }
    static Vector3f hand(LampHands p,BellFoundry f,int s,boolean lead){
        double t=p.t(),w=p.work(),speak=f.call(t)*w;
        double q=sin(.224*t+f.id()),v=cos(.236*t+f.id());
        double x,y,z;
        switch(f.job()){
            case FOUNDER -> {
                double hit=f.tap(t),up=gather(f,t);
                x=lead?5.296-hit*.992+up*1.188:4.647;
                y=lead?20.397+up*6.931+.536*q+2.571*hit:17.148+.478*v;
                z=lead?-8.932+up*3.371-hit*1.039:-7.081;
            }
            case WAX -> {
                x=lead?2.612+q:4.159;
                y=lead?21.364+v:17.789+.451*p.breath();
                z=lead?-8.519:-7.908;
            }
            case TUNER -> {
                x=4.312+.823*q;
                y=17.932+1.88*max(0,s*v);
                z=-7.527+s*1.116*q;
            }
            case NOTE -> {
                x=3.163+s*q;
                y=lead?24.378+v*.433:18.498;
                z=lead?-6.924:-7.481;
            }
            case VELLUM -> {
                x=lead?4.317+q*1.421:4.019;
                y=lead?21.467+2.776*v:16.902;
                z=lead?-8.896+q*.611:-7.39;
            }
            case BASKET -> {
                x=4.776;
                y=17.351+.751*p.breath()+1.749*f.meet(t);
                z=-8.642;
            }
            case BUD -> {
                x=lead?5.332+1.391*q:3.477;
                y=lead?17.365+2.256*v:16.871;
                z=lead?-8.338:-7.81;
            }
            case TONGS -> {
                x=lead?4.129:5.468;
                y=lead?18.152+1.281*v:17.795;
                z=lead?-7.692+.825*q:-6.44;
            }
            case SPOOL,MEASURE -> {
                x=5.264+1.828*q;
                y=18.671+(lead?2.838:-1.947)*v;
                z=-7.619+s*1.173*q;
            }
            case WICK,LANTERN -> {
                x=lead?6.682:4.091;
                y=lead?18.684+3.378*f.meet(t):16.773+1.133*q;
                z=lead?-7.216:-5.794;
            }
            default -> throw new IllegalStateException("role");
        }
        boolean carry=f.job()==BellFoundry.Role.BASKET;
        double walk=p.speed()*s*cos(p.stride());
        double guard=carry?1:w;
        x=x*guard+(1-guard)*6.806;
        y=y*guard+(1-guard)*(15.407+.523*walk);
        z=z*guard+(1-guard)*(-4.818+walk*2.662);
        if(!carry && !lead){
            x+=.82*speak;
            y+=(3.024+.917*q)*speak;
            z-=speak*.529;
        }
        return new Vector3f((float)(x*s),(float)(y+p.lift()),(float)z);
    }
    static Vector3f impact(LampHands p,BellFoundry f,Vector3f hand,int side){
        double up=gather(f,p.t())*p.work();
        double near=span(f.beat(p.t()),204,216,221,237)+span(f.beat(p.t()),385,395,402,417);
        var point=new Vector3f(hand).add((float)(-2.047*side),(float)(6.592+up*1.385),(float)(-5.876+up*4.31));
        float to=16/p.size();
        return point.lerp(new Vector3f(-.104F*to,1.774F*to+1.067F,-1.078F*to),(float)(near*p.work()));
    }
    private static void smock(FairPaint d,LampHands p,BellFoundry f,int lod){
        int cloth=f.house().dye,edge=f.house().silk;
        int band=brighten(tone(f.first()?cloth:edge,196),16+f.id()%8*6);
        d.push(0,11.4+p.lift(),0).rotate(p.spine());
        d.box(0,.473,0,9.652,1.623,6.933,band);
        d.box(0,.083,-3.413,1.811,1.993,.58,GOLD);
        int k=f.first()?-1:1;
        if(f.job().gallery() || f.job()==BellFoundry.Role.NOTE){
            beam(d,cloth,2.269,1.124,k*3.776,9.963,-3.224,-k*3.275,1.448,-3.639);
            beam(d,edge,.411,.528,k*3.754,10.316,-3.816,-k*3.292,1.574,-4.158);
            d.box(k*4.029,-.829,-3.363,3.783,4.14,2.151,DARK);
            d.box(k*4.042,.012,-4.527,3.861,2.182,.513,band);
        }else{
            d.box(0,4.173,-3.218,6.569,7.133,.929,f.first()?OXIDE:cloth);
            d.box(0,1.893,-3.893,7.747,.634,.56,edge);
            for(int s:SIDE){
                beam(d,band,1.32,.816,3.697*s,10.886,-2.488,2.242*s,6.944,-3.676);
                d.box(s*2.341,7.516,-4.14,.871,.871,.376,GOLD);
            }
        }
        if(lod>=1){
            d.push(-k*1.491,5.608,-4.118).yaw(PI).scale(1.288);
            BellBadge.face(d,f.house(),0);
            d.pop();
        }
        d.pop();
    }
    private static void flower(FairPaint d,int ink,double x,double y,double z,int lod){
        oval(d,ink,x,y,z,.829,.89,.718,6);
        for(int i=0;i<(lod==2?5:3);i++){
            double a=i*PI*.8;
            plume(d,brighten(ink,31),GOLD,x,y,z,x+sin(a)*1.338,y+cos(a)*1.411,z-.31,.936,.15,false);
        }
    }
    private static void bun(FairPaint d,Vector3f a,Vector3f b,int lod){
        var v=a.lerp(b,.5F,new Vector3f());
        d.push(v.x,v.y-.777,v.z);
        turn(d,10,RUSSET,-3.336,0,-3.239,3.556,-.465,4.871,-.183,4.614,-1.953,.041);
        rim(d,-.349,4.974,.482,.167,HONEY,10);
        for(int i=-1;i<=1;i++){
            d.push(i*2.479,.478,.175*i).tip(i*.14).lean(i*.133);
            oval(d,i==0?GOLD:COPPER,0,0,0,1.534,1.364,3.519,8);
            if(lod>=1)for(int k=-1;k<=1;k++)d.box(0,1.199,k*1.284,1.193,.33,.293,SILK);
            d.pop();
        }
        d.pop();
    }
    static void draw(FairPaint d,LampHands p,BellFoundry f,Vector3f a,Vector3f b,int side,int lod){
        smock(d,p,f,lod);
        if(p.portrait())return;
        int cloth=f.house().dye,trim=f.house().silk;
        double t=p.t();
        switch(f.job()){
            case FOUNDER -> {
                var head=impact(p,f,a,side);
                rod(d,RUSSET,.807,a.x,a.y,a.z,head.x,head.y,head.z);
                d.box(head.x,head.y,head.z,3.614,2.134,1.936,STEEL);
                d.box(head.x,head.y,head.z,1.221,2.214,2.106,GOLD);
                for(int s:SIDE)d.box(head.x+1.681*s,head.y,head.z,.589,2.296,2.247,COPPER);
                d.push(b.x,b.y,b.z).tip(-1.211);
                d.box(0,1.636,0,.643,6.804,.641,OXIDE);
                d.box(0,4.735,0,1.132,3.8,.619,ASH);
                d.pop();
                if(lod>0 && f.tap(t)>.954 && p.work()>.9){
                    glow(d);
                    for(int i=0;i<4;i++){
                        double u=(t+.84*i)%3.52;
                        glint(d,head.x+cos(5*i)*u,head.y-.73+u*.764,head.z+sin(5*i)*u,
                            .059+.501*(1-u/3.52),i%2==0?LIGHT:FIRE);
                    }
                }
            }
            case WAX -> {
                d.push(b.x,b.y,b.z-1.292).tip(.127);
                turn(d,8,0xd4434a,-.936,.047,-.89,2.632,.621,2.653,1.582,1.736,2.283,.976,2.284,0);
                rim(d,.046,2.849,.464,.257,CORAL,8);
                d.pop();
                rod(d,HONEY,.457,a.x,a.y,a.z,b.x,b.y+1.62,b.z-1.424);
            }
            case TUNER -> {
                for(var q:new Vector3f[]{a,b}){
                    var x=q.x;var z=q.z;
                    rod(d,OXIDE,.419,x,q.y,z,x,q.y+.849,z-4.854);
                    oval(d,q==a?GOLD:trim,x,q.y+.849,z-4.855,.861,.861,.861,7);
                }
            }
            case NOTE,VELLUM -> {
                d.push(b.x,b.y,b.z-1.083).tip(-.517);
                d.box(0,.541,0,5.777,5.018,.712,DARK);
                d.box(0,.541,-.391,5.514,4.851,.278,SILK);
                for(int j=-1;j<=1;j++)d.box(0,.533+j*1.072,-.562,3.724,.147,.063,PEACOCK);
                d.pop();
                d.push(a.x,a.y,a.z).lean(-.32*side).tip(-.424);
                d.box(0,.512,0,.451,7.387,.433,BRASS);
                if(f.job()==BellFoundry.Role.VELLUM){
                    d.box(0,4.228,0,1.174,1.695,.773,ASH);
                    d.box(0,5.545,0,1.83,1.367,1.062,cloth);
                }else plume(d,SILK,HONEY,0,1.391,0,.4,6.376,-.282,1.221,.821,lod==2);
                d.pop();
            }
            case BUD -> {
                for(int i=-1;i<=1;i++){
                    double x=b.x+i*1.618,y=b.y+4.412-i*i*1.433,z=b.z-.673+i*.287;
                    rod(d,MOSS,.321,b.x,b.y,b.z,x,y,z);
                    flower(d,i<0?CORAL:i>0?HONEY:SNOWCAP,x,y,z,lod);
                }
                rod(d,MOSS,.328,a.x,a.y,a.z,a.x+1.342*side,a.y+3.698,a.z);
                flower(d,trim,a.x+1.342*side,a.y+3.698,a.z,lod);
            }
            case WICK,LANTERN -> {
                d.push(a.x,a.y,a.z-1.483).scale(4.443);
                d.box(0,.056,.228,.083,.089,.538,OXIDE);
                SoundBow.light(d,f.house(),lod,.103*sin(.192*t+side));
                d.pop();
                bend(d,HONEY,.311,b.x,b.y,b.z,b.x,b.y+3.41,b.z-.699,b.x+side*1.83,b.y+4.917,b.z-1.427);
            }
            case BASKET -> bun(d,a,b,lod);
            case TONGS -> {
                for(int i:SIDE){
                    rod(d,STEEL,.629,a.x+i,a.y,a.z,a.x-.712*i,a.y+.278,a.z-5.897);
                    d.box(a.x-.773*i,a.y+.276,a.z-5.687,.743,1.173,1.673,ASH);
                }
                d.box(a.x,a.y+.231,a.z-6.168,.903,.962,3.82,FIRE);
                d.push(b.x,b.y,b.z).tip(-.379);
                halo(d,2.622,.713,8);
                d.pop();
            }
            case MEASURE,SPOOL -> {
                d.push(b.x,b.y,b.z).tip(.283);
                for(int i:SIDE)d.box(0,i*2.183,0,3.328,.482,3.331,HONEY);
                turn(d,8,cloth,-2.037,1.382,2.001,1.382);
                d.pop();
                if(f.job()==BellFoundry.Role.MEASURE)d.box(a.x,a.y,a.z,.355,8.068,.631,BRASS);
                var left=d.pos(a.x,a.y,a.z-1);
                for(int i=1;i<=8;i++){
                    double v=i*.125;
                    var next=d.pos(a.x+(b.x-a.x)*v,a.y+(b.y-a.y)*v-14.411*v*(1-v),a.z+(b.z-a.z)*v-1);
                    d.thread(left,next,.321,i%2==0?trim:cloth);
                    left=next;
                }
            }
        }
    }
}
