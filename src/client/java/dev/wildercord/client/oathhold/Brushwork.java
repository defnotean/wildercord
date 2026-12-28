package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.FieldHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** All tools are carried from the same wrists as the rendered hands.
 * The keeper takes notes, the painter lays colour, a scout sights along
 * the telescope and the two workers behind them cut and mix in turn. */
final class Brushwork {
    private Brushwork(){}
    private static double time(FieldHand f,double t){return f.local(t)*2*PI;}
    static double bow(FieldHand f,double t,double work){
        double stroke=f.stroke(t);
        return work*switch(f.job()){
            case KEEPER->.274-.153*f.call(t);
            case PAINTER->.138+.114*cos(time(f,t)*3);
            case SCOUT->.063-.127*stroke;
            case CUTTER->.145+.243*stroke;
            case ATTENDANT->.23+.165*f.call(t);
            case INK->.27-.061*stroke;
        };
    }
    static Quaternionf spine(LampHands h,FieldHand f){
        double r=time(f,h.t());
        double twist=switch(f.job()){
            case ATTENDANT->.344*cos(3*r);
            case SCOUT->-.39+.207*sin(r);
            case INK->.193*sin(5*r);
            case CUTTER->-.188+.225*f.stroke(h.t());
            case KEEPER->.132*sin(4*r+.43);
            case PAINTER->.259*sin(3*r+.89);
        };
        return new Quaternionf().rotationYXZ((float)(h.work()*twist+h.speed()*.139*cos(h.stride())),
            (float)(-.086-.773*h.bow()),(float)(.072*cos(r*3+.381)*h.work()));
    }
    static double gaze(LampHands h,FieldHand f){
        return h.work()*switch(f.job()){
            case KEEPER,PAINTER->.284-.347*f.call(h.t());
            case ATTENDANT->.137+.137*f.call(h.t());
            case SCOUT->-.123*f.stroke(h.t());
            case CUTTER,INK->.336+.078*cos(4*time(f,h.t()));
        };
    }
    static Vector3f hand(LampHands h,FieldHand f,int s){
        double t=h.t(),r=time(f,t),w=h.work(),u=f.stroke(t);
        double x=4.327*s,y=17.146+h.lift()+.336*h.breath(),z=-6.364;
        if(s>0){
            if(f.job()==FieldHand.Job.SCOUT){
                x-=1.147*w;
                y+=w*(1.51+5.927*u);
                z-=w*(1.25-.46*u);
            }else{
                y+=w*(.831+.593*sin(4*r)+2.486*f.call(t));
                z-=w*1.836;
                x-=w*1.434;
            }
        }else switch(f.job()){
            case KEEPER->{x+=w*(3.417+1.523*sin(8*r));y+=w*(3.353-.893*u);z-=w*2.163;}
            case PAINTER->{x+=w*(1.7+2.668*u);y+=w*(3.517+1.933*cos(3*r));z-=w*(1.151+1.127*u);}
            case CUTTER->{x+=w*(1.091+3.187*u);y+=w*(6.526-4.513*u);z-=w*(1.265+.873*u);}
            case SCOUT->{x+=w*(1.915+.917*u);y+=w*(2.29+6.671*u);z-=w*(1.923-1.682*u);}
            case ATTENDANT->{x+=w*(3.862*u-1.231);y+=w*(.731+2.816*u);z-=w*2.341;}
            case INK->{x+=w*(4.562+1.222*sin(5*r));y+=w*(3.936-.858*u);z-=w*(1.519+1.229*cos(5*r));}
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,FieldHand f,Vector3f a,Vector3f b,int k){
        double t=h.t(),r=time(f,t);
        int ink=switch(f.job()){
            case KEEPER->INDIGO;
            case PAINTER->0xcf322e;
            case SCOUT->0x0a7659;
            case CUTTER->0x8f3719;
            case INK->0x512084;
            case ATTENDANT->0x518821;
        };
        int color=HearthAnimal.color(f.camp());
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,1.214,0,9.813,2.824,6.825,ink);
        d.box(0,.366,0,9.964,.491,7.02,GOLD);
        d.box(1.437,1.148,-3.617,2.373,1.947,.583,BRASS);
        d.box(1.437,1.137,-3.993,1.54,1.209,.294,color);
        if(f.job()==FieldHand.Job.CUTTER || f.job()==FieldHand.Job.INK){
            d.box(0,4.15,-3.498,7.34,11.511,.768,ink);
            d.box(-.537,1.342,-3.94,5.42,3.318,.5,RIM);
            for(int s:SIDE)d.box(s*2.886,9.612,-3.428,.812,3.915,.946,OXIDE);
            if(k>0)for(int j=0;j<6;j++)d.box(-2+j*.836,2.631,-4.223,.491,2.634+.851*sin(j),.399,j%2==0?SILK:BRASS);
        }else{
            beam(d,RIM,1.546,.613,-4.35,10.641,-2.895,3.664,1.938,-3.638);
            d.box(4.338,1,-.971,3.187,4.11,5.791,OXIDE);
            d.box(4.296,2.481,-1.478,3.511,1.741,5.524,ink);
            d.box(5.871,1.912,-1.637,.697,1.148,1.671,HONEY);
            for(int s:SIDE){
                d.box(4.186*s,10.127,0,3.489,1.716,6.977,ink);
                d.box(4.186*s,9.291,0,3.58,.447,7.174,color);
            }
        }
        d.pop();
        if(k>0){
            var at=h.spine().transform(new Vector3f(0,11.85F,0));
            d.push(at.x,11.4+h.lift()+at.y,at.z).rotate(h.gaze());
            boolean field=f.job()==FieldHand.Job.SCOUT || f.job()==FieldHand.Job.KEEPER;
            if(field){
                d.box(0,7.196,.601,10.817,3.142,10.804,ink);
                d.box(0,6.026,-.291,14.474,.939,14.312,OXIDE);
                d.box(0,6.529,0,11.162,.677,11.714,BRASS);
            }else if(f.job()==FieldHand.Job.PAINTER){
                d.push(0,8,.473).lean(.22);
                oval(d,ink,0,0,0,6.729,2.059,6.501,9);
                d.box(0,2.092,0,.673,1.404,.819,OXIDE);
                d.pop();
            }else{
                d.box(0,7.033,0,10.61,1.965,10.621,ink);
                d.box(0,6.488,0,10.794,.58,10.728,color);
            }
            if(f.job()==FieldHand.Job.INK)for(int s:SIDE){
                d.box(2.1*s,4.542,-5.277,3.618,2.531,.661,BRASS);
                d.box(2.1*s,4.542,-5.643,2.829,1.911,.323,PEACOCK);
                d.box(2.1*s+.351,5.025,-5.868,1,.595,.316,JADE);
            }
            plume(d,color,GOLD,-4.7,7.073,-2.2,-6.343,11.739+.37*sin(r*4),.713,1.939,.256,false);
            d.pop();
        }
        double u=f.stroke(t);
        if(f.job()==FieldHand.Job.SCOUT){
            d.push(a.x,a.y,a.z).yaw(-.238+.133*cos(4*r)).tip(-PI/2+.54*(1-u));
            turn(d,8,RIM,-1.114,.751,4.277,1.04);
            turn(d,8,BRASS,2.714,1.191,5.921,1.371);
            rim(d,.226,.923,.451,.167,GOLD,8);
            rim(d,5.741,1.367,.641,.195,GOLD,8);
            turn(d,8,PEACOCK,5.919,1.174,6.178,.667,6.179,0);
            d.pop();
            d.push(b.x,b.y,b.z);
            d.box(0,.23,-1.379,2.974,3.613,.681,BRASS);
            d.box(0,.23,-1.751,2.486,3.194,.152,SILK);
            d.pop();
            return;
        }
        if(f.job()==FieldHand.Job.ATTENDANT || f.job()==FieldHand.Job.INK){
            boolean food=f.job()==FieldHand.Job.ATTENDANT;
            d.push(b.x-1.28,b.y-1.374,b.z);
            turn(d,9,food?COPPER:INDIGO,-1.486,0,-1.362,2.19,1.166,3.022,1.359,2.76,1.154,0);
            rim(d,1.19,2.977,.52,.229,HONEY,9);
            if(food){
                for(int j=0;j<9;j++)
                    oval(d,j%3==1?CORAL:0xa91747,1.629*cos(j*2.35),1.503+.229*cos(j*1.433),1.636*sin(j*2.35),
                        .643,.756,.711,6);
            }else{
                turn(d,9,color,1.233,2.621,1.302,0);
                rod(d,OXIDE,.511,a.x-b.x+1.28,a.y-b.y+3.239,a.z-b.z,.931*sin(5*r),1.264,.919*cos(5*r));
            }
            d.pop();
            if(food){
                oval(d,CORAL,a.x,a.y+.821,a.z,.726,.896,.812,7);
                plume(d,0x8bbb29,HONEY,a.x,a.y+1.283,a.z,a.x-.981,a.y+2.168,a.z,.681,.063,false);
            }
            return;
        }
        boolean carve=f.job()==FieldHand.Job.CUTTER;
        boolean paint=f.job()==FieldHand.Job.PAINTER;
        d.push(b.x-1.741,b.y+.436,b.z-.623).tip(.658).lean(.14);
        d.box(0,0,0,7.118,1.116,5.899,carve?OXIDE:ink);
        d.box(0,.734,0,6.279,.481,5.317,carve?COPPER:SILK);
        d.box(0,1.048,0,.276,.159,5.508,BRASS);
        for(int j=0;j<5;j++)d.patch(1.481,1.011,j*.736-1.674,1.899+.514*cos(5*j),.284,j==0?RIM:LEAD);
        if(k>0)for(int j=0;j<5;j++)d.patch(-1.441+.528*cos(j),1.026,j*.629-1.29,1.487,.657,j%2==0?ink:color);
        d.pop();
        d.push(a.x,a.y,a.z).lean(.637-.392*u).tip(.422);
        d.box(0,.338,0,.527,5.736,.583,carve?OXIDE:BRASS);
        if(carve){
            d.box(0,-2.817,0,1.298,1.778,.511,STEEL);
            d.box(0,-3.693,0,1.497,.299,.573,SNOWCAP);
        }else if(paint){
            turn(d,7,ink,-3.648,0,-2.183,.682,-1.954,.322);
            rim(d,-1.984,.371,.36,.273,GOLD,7);
        }else plume(d,SNOWCAP,GOLD,0,1.02,0,-.936,5.529,.021,1.897,.246,false);
        d.pop();
    }
}
