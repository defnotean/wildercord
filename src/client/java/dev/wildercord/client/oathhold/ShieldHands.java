package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.TiltFolk;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A hot rivet moves between the smith, the setter and the
 * saddler. The drummer's pair of sticks alternate on the beat. */
final class ShieldHands {
    private ShieldHands(){}
    private static double hit(TiltFolk f,double t){return f.strike(t);}
    private static double rhythm(TiltFolk f,double t){return f.local(t)*PI*2;}
    static double bow(TiltFolk f,double t,double work){
        return work*switch(f.office()){
            case SMITH,HAMMER->.164+.19*hit(f,t);
            case REINS,GROOM->.16-.093*sin(rhythm(f,t)*3);
            case CLERK->.265+.036*cos(rhythm(f,t)*6);
            case CRIER,MASTER->.071-.105*f.call(t);
            case DRUM->.111+.096*hit(f,t);
        };
    }
    static Quaternionf spine(LampHands h,TiltFolk f){
        double r=rhythm(f,h.t());
        return new Quaternionf().rotationYXZ((float)(h.speed()*.161*cos(h.stride())+h.work()*(.245*hit(f,h.t())-.198)),
            (float)(-.065-.77*h.bow()),(float)(.071*sin(4*r+.3)*h.work()));
    }
    static double gaze(LampHands h,TiltFolk f){
        return h.work()*switch(f.office()){
            case SMITH,HAMMER,DRUM->.296-.089*hit(f,h.t());
            case REINS,CLERK,GROOM->.318+.153*cos(5*rhythm(f,h.t()));
            default->-.101*f.call(h.t());
        };
    }
    static Vector3f hand(LampHands h,TiltFolk f,int s){
        double t=h.t(),r=rhythm(f,t),v=sin(4*r),w=h.work();
        double x=s*4.91,y=h.lift()+17.922+.27*h.breath(),z=-6.834;
        if(f.office()==TiltFolk.Office.DRUM){
            double u=sin(8*r+s*PI*.5);
            x-=s*w*(1.2+.61*u);
            y+=w*(3.778-2.391*u);
            z-=w*(1.115+.381*u);
        }else if(s<0){
            double stroke=hit(f,t);
            switch(f.office()){
                case SMITH,HAMMER->{y+=w*(8.114-7.923*stroke);x+=w*(.941+3.815*stroke);z-=w*(2.719*stroke-.031);}
                case GROOM->{y+=w*(2.817+1.327*v);x+=w*1.389;z-=w*(1.669-.717*v);}
                case REINS->{y+=w*(1.923+.917*v);x+=w*(2.289+1.428*v);z-=w;}
                case CLERK->{x+=w*(3.35+1.053*sin(5*r));y+=w*2.781;z-=w*2.388;}
                case MASTER->{y+=w*(4.17+2.991*f.call(t));z-=w*(1.718+1.083*v);}
                case CRIER->{y+=w*(2.992+4.135*f.call(t));x+=w*1.371;z-=w*.283;}
                default->{}
            }
        }else{
            y+=w*(2.04+1.111*v+2.37*f.call(t));
            x-=1.433*w;
            z-=w*(1.891+.574*v);
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,TiltFolk f,Vector3f a,Vector3f b,int k){
        int ink=Trapper.cloth(f.side()),hem=Trapper.crest(f.side());
        boolean forge=f.office()==TiltFolk.Office.SMITH || f.office()==TiltFolk.Office.HAMMER;
        boolean drum=f.office()==TiltFolk.Office.DRUM;
        double t=h.t(),r=rhythm(f,t);
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,1.111,0,9.827,2.71,6.887,ink);
        d.box(0,.296,0,9.956,.667,7.024,hem);
        if(forge){
            d.box(0,3.116,-3.573,7.724,10.575,.737,RIM);
            d.box(-1.513,1.626,-4.132,3.462,2.18,.493,OXIDE);
            for(int dir:SIDE)rod(d,DARK,.643,2.361*dir,7,-4.019,3.284*dir,11.578,-2.351);
        }else for(int dir:SIDE){
            d.push(dir*4.362,10.359,0).lean(dir*-.179);
            d.box(0,0,0,3.036,1.254,6.83,ink);
            d.box(0,-.712,0,3.176,.493,6.99,hem);
            d.pop();
        }
        if(drum){
            d.push(0,4.4,-7.712).tip(-.297);
            turn(d,9,ink,-2.421,3.813,2.511,3.853);
            for(int dir:SIDE)turn(d,9,GOLD,dir*2.159,3.929,dir*2.563,3.942,dir*2.571,3.644);
            turn(d,9,SILK,2.423,3.723,2.549,0);
            for(int j=0;j<8;j++){
                d.push(0,0,0).yaw(j*PI/4);
                rod(d,LIGHT,.138,-.662,-2.17,3.872,.667,2.16,3.884);
                d.pop();
            }
            d.pop();
        }
        d.pop();
        if(k>0){
            var top=h.spine().transform(new Vector3f(0,11.85F,0));
            d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
            d.box(0,7.023,0,10.101,1.293,10.43,ink);
            d.box(0,6.611,0,10.212,.521,10.583,hem);
            if(forge){
                d.box(-3.155,6.643,-5.385,2.456,2.118,.521,STEEL);
                d.box(-3.158,6.694,-5.772,1.611,1.288,.455,JADE);
                d.box(-.56,6.676,-5.491,2.272,2.106,.661,STEEL);
                d.box(-.56,6.614,-5.939,1.598,1.284,.461,JADE);
            }else if(f.office()==TiltFolk.Office.MASTER || drum){
                for(int i=0;i<3;i++)plume(d,i==0?GOLD:i==1?ink:SILK,BRASS,-4.612,7.27,1,
                    -6+i*.81,12.689-i*.738,3.47+i*2.1,1.911,.277,false);
            }else tassel(d,hem,5.079,6.891,0,4.88,.59*cos(2*r));
            d.pop();
        }
        if(drum){
            for(int dir:SIDE){
                var v=dir<0?a:b;
                double hit=sin(8*r+dir*PI*.5);
                double x=v.x-dir*1.256,y=v.y+1.47-2.496*hit,z=v.z-2.031;
                rod(d,COPPER,.51,v.x,v.y,v.z,x,y,z);
                oval(d,LIGHT,x,y,z,.573,.513,.556,6);
            }
            return;
        }
        d.push(a.x,a.y,a.z);
        switch(f.office()){
            case SMITH,HAMMER->{
                d.lean(-1.214*hit(f,t));
                d.box(0,1.291,0,.71,6.125,.726,OXIDE);
                d.box(0,3.414,0,3.082,1.793,2.686,STEEL);
                d.box(0,3.926,0,3.162,.66,2.8,ASH);
            }
            case MASTER->{
                rod(d,GOLD,.526,0,-1.36,0,.071,6.11,0);
                for(int i=0;i<3;i++)d.box(-1.959-i*.979,4.496+.25*sin(r*5+i),.601*i,2.061,2.443,.57,i==1?LIGHT:ink);
            }
            case CRIER->{
                d.tip(-1.429);turn(d,7,BRASS,-1.138,.513,2.828,.719,4.564,1.55);
                turn(d,7,LIGHT,4.49,1.611,4.936,1.741,5,1.582);
            }
            case GROOM->{
                d.box(0,1,0,2.819,1.185,3.68,RIM);
                d.box(0,.16,0,2.77,1.3,3.528,SILK);
            }
            default->rod(d,hem,.42,0,-2,-1.977,-.531,3.791,.829);
        }
        d.pop();
        d.push(b.x,b.y,b.z);
        if(forge || f.office()==TiltFolk.Office.REINS){
            d.yaw(PI+.236*sin(3*r)).tip(.267).scale(2.933);
            Trapper.lion(d,f.side(),t,f.call(t)>.05,0);
        }else{
            d.box(0,.313,0,3.576,4.847,.561,SILK);
            for(int j=-1;j<=1;j++)d.box(.134,.261+j*.866,-.337,2.116,.246,.19,ink);
        }
        d.pop();
    }
}
