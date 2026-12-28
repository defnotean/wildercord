package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SunBearer;
import org.joml.Vector3f;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.RoadSilks.*;
import static java.lang.Math.*;

/** A pomegranate with mechanical wings, and a swallow with two strips
 * of silk. The caller plants a foot and lifts the pole from the wrist.
 * The free hand answers, taps the brim and opens to the visitor. */
final class Standards {
    private Standards(){}
    static double bow(SunBearer g,double t,double w){
        return w*(g.dip(t)*(g.lantern()?.51:.67)-.223*g.toss(t)-.086*g.call(t));
    }
    static Vector3f hand(LampHands p,SunBearer g,int s,boolean lead){
        double t=p.t(),w=p.work(),step=cos(p.stride())*p.speed();
        double up=g.toss(t)*w,dip=g.dip(t)*w,call=g.call(t)*w;
        double x,y,z;
        if(lead){
            x=8.993+up*1.389+1.34*dip;
            y=18.674+.289*p.breath()+.891*step+up*6.732-dip*1.841;
            z=-5.976+step*1.06+up*.794-1.327*dip;
        }else{
            x=6.673+up*4.446-call*2.883-3.481*dip;
            y=13.68+1.23*abs(step)+up*7.915+call*11.363+dip*4.218;
            z=-1.428+4.33*s*step-3.728*call-4.636*dip-2.793*up;
        }
        return new Vector3f((float)(s*x),(float)(y+p.lift()),(float)z);
    }

    static void draw(FairPaint d,LampHands p,SunBearer f,Vector3f hi,Vector3f lo,int s,int detail,int light){
        d.preserveFaces();
        uniform(d,p,f,hi,lo,detail);
        if(p.portrait())return;
        double t=p.t(),phase=t*(.193+(f.dish().school%4)*.012)+f.id();
        double dip=f.dip(t)*p.work(),up=f.toss(t)*p.work();
        double sw=p.speed()*sin(p.stride());
        int c=MenuCarving.glaze(f.dish());
        d.push(hi.x,hi.y,hi.z-.221).lean(-s*(.068+.053*sw+.221*dip+.18*up))
            .tip(-.053+.071*sw-.374*dip+.063*up).yaw(PI);
        int n=detail==2?10:detail==1?7:5;
        // A continuous handle. The brass foot rises with the wrist.
        d.box(0,1.041,0,.873,31.733,.873,0x6a362a);
        d.box(0,1.041,.427,.215,31.732,.118,0xb56b39);
        for(double y:new double[]{-14.761,-11.44,2.253,12.821,15.442}){
            double r=y>10?.893:.668;
            if(detail==0)d.box(0,y,0,r*2,1.321,r*2,GOLD);
            else{
                d.push(0,y,0);
                turn(d,n,RIM,-.84,.63,-.52,r,.56,r,.823,.58);
                band(d,-.344,r+.056,.326,r+.056,HONEY,n);
                d.pop();
            }
        }
        d.push(0,16.793,0);
        if(f.lantern())flame(d,c,t,phase,dip,up,detail,light);
        else bird(d,c,t,phase,dip,up,detail);
        d.pop();
        if(detail>0)tassel(d,c,-1.972,15.402,0,6.448,-.14+.254*sin(phase*.47)+dip*.233);
        d.pop();
    }

    private static void flame(FairPaint d,int c,double t,double phase,double dip,double up,int detail,int light){
        d.push(0,3.726,0).yaw(.118*sin(phase)+.527*up);
        int n=detail>0?10:7;
        // Cut orange glass behind ribs of red copper. Only the hot
        // parts are luminous at night.
        glow(d);
        turn(d,n,0xdf3411,-4.268,1.074,-3,3.013,-1.41,4.044);
        turn(d,n,0xff8610,-1.41,4.044,1.553,3.972);
        turn(d,n,0xff4c11,1.553,3.972,3.016,3.21,4.053,1.638);
        if(detail>0)for(int i=0;i<n;i++){
            d.push(0,0,0).yaw(i*2*PI/n);
            d.box(0,.016,3.944,1.937,2.514,.197,i%2==0?0xffc854:0xffaa25);
            d.pop();
        }
        if(detail>1){
            d.box(-.22,.012,4.136,1.258,2.106,.103,0xffed8d);
            glint(d,-.137,.118,4.353,.594+.173*sin(phase),LIGHT);
        }
        d.lit(light);
        if(detail>0)for(int i=0;i<n;i++){
            d.push(0,0,0).yaw((i+.5)*2*PI/n);
            bend(d,0xc74c1b,.244,0,-3.955,1.625,0,-1.44,4.121,0,1.542,4.145,0,4.036,1.718);
            d.pop();
        }
        for(int h:SIDE){
            band(d,h*1.473-.181,4.153,h*1.473+.147,4.167,CLASP,n);
            band(d,h*3.933-.302,2.101,h*3.933+.322,2.101,GOLD,n);
        }
        // Five curled sepals cap the body of the fruit.
        for(int i=0;i<5;i++){
            d.push(0,4.064,0).yaw(2*PI*i/5);
            plume(d,c,0xa62f17,0,-.48,1.175,.314,1.944,2.827,1.748,.126,detail>1);
            d.pop();
        }
        for(int sign:SIDE){
            double open=.249+.23*sin(phase*.73)-dip*.451+up*(.31+.49*sin(phase*1.87));
            d.push(3.286*sign,-.021,0).scale(sign,1,1).lean(open).yaw(.097*sin(t*.133+sign));
            int wing=detail>0?5:3;
            shard(d,0x243f87,GOLD,.361,-.242,0,8.89,3.734,.34,1.779,.698,detail>1);
            for(int j=0;j<wing;j++){
                double u=(double)j/(wing-1);
                double x=10.497-3.107*u,y=3.76-7.841*u;
                d.push(.187,-.094,-.148*j).lean(-u*.107);
                plume(d,j==0?0x395693:j%2==1?IVORY:SNOWCAP,j==0?CLASP:0xc88b37,.395,-.417,.414,
                    x,y,.504,2.891-u*.83,.129,detail==2);
                d.pop();
            }
            oval(d,c,.733,-.111,.973,1.073,1.036,.717,n);
            if(detail>0)oval(d,GOLD,.784,-.162,1.51,.571,.614,.384,6);
            d.pop();
        }
        d.pop();
    }

    private static final int GEM=0x007781,DEEP=0x065477;
    private static void bird(FairPaint d,int c,double t,double phase,double dip,double up,int detail){
        // Facing into the march, side on to the viewer at a halt.
        d.push(0,2.029,0).lean(-.093+.324*dip-.209*up).yaw(.289*sin(phase*.34)+.646*up);
        oval(d,GEM,-3.492,.608,.141,1.842,1.452,1.357,detail>0?9:6);
        shard(d,HONEY,RIM,-4.002,.297,.123,-6.768,.204,.009,.721,.346,detail>0);
        for(int sign:SIDE){
            if(detail>0)oval(d,GOLD,-3.95,1.108,sign*1.398,.413,.424,.264,6);
            oval(d,LEAD,-4.022,1.137,sign*1.59,.233,.251,.164,6);
        }
        shard(d,IVORY,GOLD,-4.419,.023,0,4.733,-3.197,0,3.063,1.918,true);
        shard(d,GEM,HONEY,-4.237,.863,.426,4.609,-1.791,.268,2.845,1.742,true);
        plume(d,DEEP,HONEY,2.044,-1.492,.169,9.137,-5.306,.327,2.346,-.117,detail>0);
        plume(d,GEM,HONEY,1.47,-.839,.158,9.562,-2.313,.317,2.433,.10,detail>0);
        for(int sign:SIDE){
            d.push(-1.114,1.048,.728*sign)
                .tip(sign*(.393+.201*sin(phase)+.449*up*sin(t*.363))).lean(sign>0?.198:-.346);
            shard(d,sign>0?GEM:DEEP,HONEY,-.08,-.867,0,8.336,6.153,.381,3.995,1.131,true);
            shard(d,sign>0?0x098995:GEM,GOLD,.15,-1.32,.105,9.827,3.44,.339,3.643,1.064,detail>0);
            d.pop();
        }
        oval(d,GOLD,7.518,-3.031,.684,.641,.787,.393,6);
        // A strip has a gold edge on all four sides. Delay the tips
        // behind the pole, including during the second visitor's turn.
        for(int s:SIDE){
            double ax=7.548,ay=-3.055,az=.493;
            int pieces=detail==0?5:10;
            for(int i=0;i<pieces;i++){
                double u=(i+1.)/pieces;
                double a=phase*.72-u*6.68;
                double x=7.554+u*12.962;
                double y=-3.151+(2.119*s-1.89)*min(1,u*4)+(.47+.857*u)*sin(a)+u*(2.716*up-2.852*dip);
                double z=.429+u*(1.38*cos(a)+.541*s);
                double h=1.39*min(1,u*4);
                int colour=s>0?GEM:c;
                beam(d,colour,.448,h,ax,ay,az,x,y,z);
                for(int side:SIDE){
                    double o=side*h*.493;
                    rod(d,HONEY,.198,ax,ay+o,az,x,y+o,z);
                }
                ax=x;ay=y;az=z;
            }
        }
        d.pop();
    }
}
