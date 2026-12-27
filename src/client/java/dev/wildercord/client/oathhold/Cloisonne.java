package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** A shard cut from sheet glass. The spine is proud of both faces.
 * Diamond cuts along each edge, a brass channel and a long highlight
 * keep even the outer primaries readable against a bright sky. */
final class Cloisonne {
    private Cloisonne(){}
    static final int INDIGO=0x21204f, LEAD=0x25192b, BRASS=0xe9841e, HONEY=0xffcd46,
        LIGHT=0xfff5b1, RIM=0x95421d, SKY=0x2595ff, JADE=0x10e1ea, PLUM=0x862cf7, FIRE=0xff6a1c;
    static final int[] SIDE={-1,1};

    static void shard(FairPaint d,int glass,int edge,double x,double y,double z,double xx,double yy,double zz,
                      double width,double depth,boolean fine){
        double u=xx-x,v=yy-y,w=zz-z;
        d.push(x,y,z).lean(-atan2(u,v)).tip(atan2(w,hypot(u,v))).scale(width,sqrt(u*u+v*v+w*w),depth);
        cut(d,glass,edge,fine);
        d.pop();
    }

    static void cut(FairPaint d,int glass,int edge,boolean fine){
        var root=d.pos(0,-.04,0);
        var tip=d.pos(0,1,0);
        for(int s:SIDE){
            var a=d.pos(s*.44,.27,0);
            var b=d.pos(s*.36,.71,0);
            for(int t:SIDE){
                var gem=d.pos(0,.47,t*.58);
                var p=d.pos(0,.035,t*.16);
                var q=d.pos(s*.368,.294,t*.19);
                var r=d.pos(s*.306,.676,t*.165);
                var h=d.pos(0,.927,t*.087);
                int shade=s==t?1:0;
                int metal=shade==1?edge:tone(edge,192);
                int low=tone(glass,shade==1?199:136);
                int fire=brighten(glass,shade==1?87:25);
                if(s*t>0){
                    d.panel(root,a,q,p,metal);
                    d.panel(a,b,r,q,brighten(metal,42));
                    d.panel(b,tip,h,r,metal);
                    d.panel(p,q,gem,gem,low);
                    d.panel(q,r,gem,gem,glass);
                    d.panel(r,h,gem,gem,fire);
                }else{
                    d.panel(a,root,p,q,metal);
                    d.panel(b,a,q,r,brighten(metal,13));
                    d.panel(tip,b,r,h,metal);
                    d.panel(q,p,gem,gem,low);
                    d.panel(r,q,gem,gem,glass);
                    d.panel(h,r,gem,gem,fire);
                }
            }
        }
        if(fine){
            var a=d.pos(0,.47,.592);
            var b=d.pos(.086,.54,.491);
            var c=d.pos(0,.85,.196);
            var e=d.pos(-.044,.592,.482);
            d.panel(a,b,c,e,brighten(glass,155));
        }
    }

    static void stone(FairPaint d,int glass,double x,double y,double z,double w,double h){
        d.push(x,y,z).scale(1,h/w,1).lean(PI/4);
        double r=.714*w;
        d.box(0,0,0,r,r,.12,LEAD);
        d.box(0,0,.066,r*.934,r*.934,.091,HONEY);
        d.box(0,0,.124,r*.767,r*.767,.067,RIM);
        d.box(0,0,.16,r*.685,r*.685,.063,glass);
        d.box(0,.197*r,.204,r*.635,r*.224,.03,brighten(glass,69));
        d.box(-.238*r,-.028*r,.2,r*.14,r*.233,.032,brighten(glass,115));
        d.box(-.175*r,.175*r,.23,r*.159,r*.159,.04,LIGHT);
        d.pop();
    }

    static void standard(FairPaint d,int cloth,double time,boolean fire,boolean fine){
        d.box(0,0,0,2.7,.129,.13,BRASS);
        d.box(0,.056,0,2.82,.062,.144,LIGHT);
        double last=0;
        for(int i=0;i<12;i++){
            double sway=sin(time*.086-.33*i)*(.02+.077*i/11)+.034;
            d.push(0,-.387*i,last).tip(sway);
            double w=i<9?2.05:2.05-.56*(i-9);
            d.box(0,-.201,0,w,.426,.063,i==0 || i==11?HONEY:cloth);
            for(int s:SIDE){
                d.box(s*(w*.5-.064),-.202,0,.112,.426,.102,HONEY);
                if(fine && i<9)d.box(s*.82,-.202,.041,.028,.423,.033,BRASS);
            }
            d.pop();
            last-=sin(sway)*.39;
        }
        d.push(0,-2.031,.192).tip(.053*sin(time*.1));
        if(fire){
            for(int s:SIDE)shard(d,0xff8b10,HONEY,.16*s,-.601,0,.643*s,.43,0,.456,.088,false);
            shard(d,HONEY,LIGHT,0,-.812,.03,.016,1.212,.04,.634,.096,fine);
            shard(d,cloth,BRASS,0,-.727,.096,.023,.078,.1,.373,.062,false);
        }else sun(d,.793,8);
        d.pop();
        for(int s:SIDE)tassel(d,cloth,1.207*s,-.021,0,1.228,s*.077+sin(time*.124)*.11);
    }
}
