package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.Fishmonger;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The ladle traces a circle inside the pot. The pages fold at
 * the thumb and the two runners keep their baskets level. */
final class FishBasket {
    private FishBasket(){}
    private static final int[] CLOTH={0x1b5775,0x873253,0x10595d,0xae4816,0x123978,0xb33357,0x78432b,0x692b97};
    private static double beat(Fishmonger f,double t){return t*2*PI/(37+4*(f.id()%6))+f.id();}
    static double bow(Fishmonger f,double t,double work){
        double q=beat(f,t);
        return work*switch(f.job()){
            case ANGLER,NET->.29+.119*sin(q);
            case KITCHEN,COOK->.136+.045*cos(q);
            case SONG,LOVER->.108+.074*sin(q);
            case SINGER->-.082-.093*f.call(t);
            default->.086+.05*cos(2*q);
        }+f.offer(t)*.186;
    }
    static Quaternionf spine(LampHands h,Fishmonger f){
        double wave=sin(beat(f,h.t()));
        return new Quaternionf().rotationYXZ((float)(.132*h.speed()*sin(h.stride())+.188*wave*h.work()),
            (float)(-.034-.64*h.bow()),(float)(h.work()*.089*wave));
    }
    static double gaze(LampHands h,Fishmonger f){
        double q=beat(f,h.t());
        return h.work()*switch(f.job()){
            case ANGLER,NET->.476+.101*cos(q);
            case SINGER->-.173-.182*f.call(h.t());
            case SONG,COOK->.281+.069*sin(q);
            default->.096+.119*cos(q)-.077*f.offer(h.t());
        };
    }
    static Vector3f hand(LampHands h,Fishmonger f,int s){
        double q=beat(f,h.t()),w=h.work(),reach=f.offer(h.t()),v=sin(q),p=cos(q);
        double x=s*5.11,y=h.lift()+17.71+.21*h.breath(),z=-6.551;
        if(s<0)switch(f.job()){
            case COOK->{x+=w*(5.437+1.1*v);y+=w*(4.652+p);z+=w*(-1.121-.871*p);}
            case SONG->{x+=1.489*w;z-=w*1.624;y+=w*(2.874+v);}
            case KITCHEN,NET->{x-=w*p*.91;y+=w*(1.933+1.397*v);z-=w*2.403;}
            case SINGER->{y+=w*(4.175+2.001*v)+f.call(h.t())*2.331;z-=w*2.104;}
            case BIRD->{x+=2.473*w;y+=w*(4.234+p*2.371);z-=w*(1.426+.417*v);}
            case ANGLER->{x+=w*(1.14+v*1.426);y+=w*(2.42+cos(q*2));z-=w*3.72;}
            case LOVER->{x-=.48*w;y+=w*(5.916+.689*cos(q));z+=w*3.599;}
        }
        else{
            x-=w*(1.49+.63*p);
            z-=w*(.72+.34*v)+reach*3.695;
            y+=w*(f.job()==Fishmonger.Job.COOK?.11:2.085+.69*v)+reach*1.23;
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,Fishmonger f,Vector3f a,Vector3f b,int detail){
        int ink=CLOTH[f.job().ordinal()];
        int hem=f.side()>0?0xff939c:JADE;
        double t=h.t(),q=beat(f,t);
        boolean galley=f.job()==Fishmonger.Job.COOK || f.job()==Fishmonger.Job.KITCHEN;
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,.91,0,9.69,2.617,6.711,ink);
        d.box(0,.062,0,9.72,.608,6.79,hem);
        if(galley){
            d.box(.224,3.04,-3.653,7.26,8.929,.596,SILK);
            for(int dir:SIDE)rod(d,ink,.594,dir*2.696,6.61,-3.979,dir*2.886,11.76,-2.292);
        }else{
            for(int dir:SIDE){
                d.push(0,8.32,-3.542).lean(-dir*.641);
                d.box(dir*1.19,0,0,1.844,8.118,.608,ink);
                d.box(dir*1.91,0,-.336,.343,8.19,.194,hem);
                d.pop();
            }
        }
        d.pop();
        if(detail>0){
            var top=h.spine().transform(new Vector3f(0,11.85F,0));
            d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
            d.box(0,6.73,0,9.97,.928,10.32,ink);
            if(galley){
                d.box(0,8.09,0,9.918,2.33,10.184,SILK);
                for(int i=-1;i<=1;i++)d.box(3.253*i,9.334,0,3.47,3.361-.977*abs(i),10.393,SNOWCAP);
            }else if(f.job()==Fishmonger.Job.ANGLER || f.job()==Fishmonger.Job.NET){
                turn(d,10,COPPER,7.337,7.849,7.636,8.319,10.112,3.811,11.364,.338);
                turn(d,10,GOLD,7,7.768,7.422,8.411,7.856,7.991);
            }else for(int dir:SIDE)
                shard(d,hem,HONEY,4.5,6.763,0,6.509,8.641+dir*1.59,dir*2.557,1.787,.84,detail>1);
            d.pop();
        }
        d.push(a.x,a.y,a.z).lean(.219*cos(q));
        switch(f.job()){
            case COOK->{
                rod(d,RIM,.609,0,.879,0,2.26,-4.176,.285);
                oval(d,COPPER,2.34,-4.362,.282,1.313,.589,1.115,6);
            }
            case SONG,BIRD->{
                rod(d,GOLD,.538,0,-1.34,0,.47,3.9,-.857);
                shard(d,hem,ink,.334,2.011,-.561,1.283,6.317,-1.532,1.531,.811,false);
            }
            case ANGLER,NET->{
                rod(d,COPPER,.484,0,1,0,0,-1.37,-4.496);
                d.push(0,-1.399,-6.553).tip(1.106);
                halo(d,2.566,.382,9);
                for(int i=-1;i<=1;i++){
                    rod(d,SILK,.152,i*1.172,-2.197,0,i*1.172,2.197,0);
                    rod(d,SILK,.14,-2.197,i*1.172,0,2.197,i*1.172,0);
                }
                d.pop();
            }
            case KITCHEN->oval(d,GOLD,0,.61,-.27,1.698,1.269,1.763,6);
            case SINGER->{
                rod(d,GOLD,.467,0,-.728,0,0,3.417,0);
                turn(d,6,BRASS,2.946,1.733,4.488,.742,4.962,0);
            }
            case LOVER->oval(d,GOLD,0,0,0,.411,.452,.421,6);
        }
        d.pop();
        d.push(b.x,b.y,b.z);
        switch(f.job()){
            case COOK,ANGLER,KITCHEN,NET->{
                int r=galley?STEEL:COPPER;
                turn(d,8,r,-1.674,0,-1.37,2.231,1.167,2.734,1.411,2.921,1.427,2.518,.856,2.425);
                turn(d,8,GOLD,.362,2.65,.737,2.752);
                turn(d,8,galley?FIRE:PEACOCK,.921,2.47,.958,0);
                if(!galley && detail>=1){
                    d.push(0,1.311,0).yaw(q*.36).scale(4.321);
                    MoonCarp.model(d,f.side(),1,t,0,0,false);
                    d.pop();
                }
            }
            case BIRD->{
                turn(d,6,ink,-.938,1.797,1.926,1.522,2,0);
                turn(d,6,hem,1.871,1.477,2.037,1.323,2.083,0);
            }
            default->{
                d.tip(.164+.11*cos(q));
                for(int dir:SIDE){
                    d.push(1.349*dir,0,.339).yaw(-dir*.336);
                    d.box(0,0,0,2.76,4.735,.59,ink);
                    d.box(0,0,-.368,2.556,4.339,.178,SILK);
                    for(int j=-1;j<=1;j++)d.box(0,j*.831,-.513,1.878,.235,.176,LEAD);
                    d.pop();
                }
            }
        }
        d.pop();
    }
}
