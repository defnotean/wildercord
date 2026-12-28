package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.PennyPlayer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.ClockworkCast.*;

/** Four trades and four ways of keeping time. The hands pass the
 * balls between them on alternating parabolas. The handle goes to
 * the actual hands after the joints have been solved. */
final class PennyHands {
    private PennyHands(){}
    private static final int[] BOTH={-1,1};
    private static double pulse(PennyPlayer f,double t){
        return sin((t+f.street().phase())*PI/11);
    }
    static double bow(PennyPlayer f,double t){
        return switch(f.role()){
            case CART -> .128+.117*f.travel(t)-.086*f.show(t);
            case FAN -> .014+.233*f.flick(t)+.072*cos(.149*t);
            case TOSS -> -.083+.042*pulse(f,t);
            case DRUM -> .079+.147*abs(pulse(f,t));
        };
    }
    static double gaze(LampHands h,PennyPlayer f){
        double t=h.t();
        return switch(f.role()){
            case CART -> .144+.244*f.show(t)+.095*f.call(t);
            case FAN -> .152-.393*f.flick(t);
            case TOSS -> .388+.115*cos(PI*t/6);
            case DRUM -> -.242+.508*f.call(t);
        };
    }
    static Quaternionf spine(LampHands h,PennyPlayer f){
        double t=h.t(),p=pulse(f,t),lean=.024*sin(.144*t),yaw=.042*cos(t*.134);
        switch(f.role()){
            case CART -> yaw+=.025*h.speed()*cos(h.stride());
            case TOSS -> {lean+=p*.071;yaw+=cos(t*PI/12)*.121;}
            case FAN -> {lean+=.143*sin(t*.114);yaw+=.364*cos(t*.114);}
            case DRUM -> {lean+=p*.046;yaw+=p*.203;}
        }
        return new Quaternionf().rotationYXZ((float)yaw,(float)(-.061-.823*h.bow()),(float)lean);
    }
    static Vector3f hand(LampHands h,PennyPlayer f,int s){
        double x,y,z,t=h.t(),p=pulse(f,t),a=s*p;
        switch(f.role()){
            case CART -> {
                x=5.56;y=15.932+.254*h.breath();z=-7.379-.177*f.travel(t);
            }
            case TOSS -> {
                double throwAt=s*cos(PI*t/12),take=s*sin(PI*t/12);
                x=7.216+1.247*take;y=17.436+2.917*throwAt+1.768*take;
                z=-6.481-.777*throwAt;
            }
            case FAN -> {
                double sweep=s*cos(.114*t);
                x=7.26+2.281*sweep;
                y=20.594+4.986*s*sin(.114*t)-2.183*f.flick(t);
                z=-5.71-1.109*sweep;
            }
            default -> {x=5.72+.518*a;y=17.981+3.3*a;z=-5.928+1.097*a;}
        }
        return new Vector3f((float)(x*s),(float)(y+h.lift()),(float)z);
    }

    static void draw(FairPaint d,LampHands h,PennyPlayer f,Vector3f a,Vector3f b,int k,int light){
        double t=h.t();
        int n=f.play(),wash=lacquer(n),silk=lining(n),edge=switch(f.street().colour()){
            case 0->GOLD;case 1->CORAL;case 2->JADE;default->SILK;
        };
        d.preserveFaces();
        d.push(0,11.391+h.lift(),0).rotate(h.spine());
        d.box(0,.473,0,9.297,2.339,6.918,wash);
        d.box(0,.022,0,9.388,.419,7.003,GOLD);
        for(int side:BOTH){
            d.box(side*4.68,9.109,0,2.735,1.862,6.009,wash);
            d.box(side*4.686,8.692,0,2.882,.534,6.111,silk);
            d.push(2.111*side,5.314,-3.209).lean(side*.422);
            d.box(0,0,0,1.368,10.144,.479,wash);
            d.box(-side*.348,0,-.274,.273,9.938,.243,edge);
            d.pop();
            d.push(1.68*side,1.904,3.122).tip(-.25-.124*sin(.254*t+side)).lean(side*.164);
            double len=f.role()==PennyPlayer.Role.FAN?11:6;
            d.box(0,-len*.5,0,1.966,len,.38,wash);
            d.box(0,-len+.659,0,2.018,1.174,.536,silk);
            d.pop();
        }
        d.push(0,2.644,-3.801).lean(PI/4);
        d.box(0,0,0,2.192,2.192,.639,GOLD);
        d.box(0,0,-.382,1.49,1.49,.207,edge);
        d.pop();
        d.pop();
        if(f.role()==PennyPlayer.Role.CART)rosette(d,h,f,silk,wash,k);
        if(h.portrait())return;
        switch(f.role()){
            case CART -> {
                // The collector rotates with the citizen. Cancel the
                // neck turn so an interruption can't swing the stage
                // through the shopfront or another player.
                double r=16./h.size(),theta=toRadians(h.yaw()-f.post().yaw());
                for(int s:BOTH){
                    var wrist=s<0?a:b;
                    double x=.399*s,z=-.741;
                    rod(d,OXIDE,.784,wrist.x,wrist.y,wrist.z,r*(cos(theta)*x+sin(theta)*z),
                        r*.891,r*(-sin(theta)*x+cos(theta)*z));
                }
                d.push(0,0,0).scale(r).yaw(theta);
                for(int s:BOTH)rod(d,RUSSET,.056,.399*s,.891,-.741,.399*s,.666,-1.194);
                d.push(0,0,-1.983).yaw(-PI*.5);
                PuppetStage.play(d,f,t,h.settlement(),k,light);
                d.pop();
                d.pop();
            }
            case TOSS -> cascade(d,a,b,t,n,f.flick(t),k,light);
            case FAN -> {
                for(int s:BOTH){
                    var pos=s<0?a:b;
                    double beat=sin(.114*t)*s;
                    d.push(pos.x,pos.y,pos.z).yaw(.364*s*cos(t*.114)).tip(-.28).lean(-s*(.761-.841*beat));
                    pleats(d,s>0?wash:silk,s>0?silk:wash,.413+.587*abs(beat),k);
                    d.pop();
                }
            }
            case DRUM -> {
                d.push(0,11.047+h.lift(),-7.129).tip(-.166);
                turn(d,10,wash,-2.745,3.521,-2.21,4.229,.111,4.45,2.18,4.026);
                turn(d,10,SILK,2.148,4.091,2.338,4.153,2.338,0);
                rim(d,2.16,4.316,.438,.081,BRASS,10);
                rim(d,-2.33,4.149,.442,.086,OXIDE,10);
                if(k>0)for(int i=0;i<10;i++){
                    d.push(0,0,0).yaw(i*PI/5);
                    rod(d,silk,.198,-1.026,-2.108,4.213,1.103,2.14,4.253);
                    d.pop();
                }
                d.pop();
                for(int s:BOTH){
                    var pos=s<0?a:b;
                    double u=1+s*pulse(f,t);
                    double v=13.965+h.lift()+4.147*u,z=-8.101+1.108*u,x=s*(1.857+.471*u);
                    rod(d,RUSSET,.399,pos.x,pos.y,pos.z,x,v,z);
                    oval(d,edge,x,v,z,.729,.669,.663,6);
                }
            }
        }
    }

    /** A keepsake on the driver's hair or headband. Travel with
     * the head socket, not the cart's fixed axes. */
    private static void rosette(FairPaint d,LampHands h,PennyPlayer f,int silk,int dye,int k){
        var pivot=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(pivot.x,11.4+h.lift()+pivot.y,pivot.z).rotate(h.gaze());
        double t=h.t();
        d.push(0,7.878,-.271).tip(.054);
        d.box(0,0,0,10.176,1.221,10.132,dye);
        d.box(0,-.525,0,10.242,.272,10.208,GOLD);
        d.box(0,-.04,-5.135,2.069,1.346,.456,silk);
        for(int s:BOTH){
            double side=4.336*s;
            if(k>0)oval(d,GOLD,side,.068,-5.036,.432,.524,.433,6);
            switch(f.play()){
                case 0 -> {
                    buds(d,silk,side,.73,-4.611,1.861);
                    if(k>0)buds(d,SNOWCAP,side*.55,.517,-4.712,1.222);
                }
                case 1 -> {
                    d.box(side,1.361,0,.59,4.212,11.622,dye);
                    if(s>0)plume(d,silk,GOLD,side,1,-3,side*1.663,8.791,.091,1.982,.65,true);
                }
                case 2 -> {
                    rod(d,HONEY,.216,side*.659,-.672,-.351,side*1.721,2.963,1.381);
                    oval(d,silk,side*1.647,2.845,1.203,.854,.896,.854,6);
                }
                case 3 -> {
                    stem(d,BRASS,.812,6,side*.821,.046,-2.719,.647,side*1.183,2.432,-1.684,.438,
                        side*1.611,3.086,-1.032,.278,side*1.842,5.327,.129,0);
                    stem(d,HONEY,.917,6,side*1.31,2.619,-1.557,.351,side*1.177,5.601,-1.403,0);
                }
                case 4 -> {
                    for(int i=0;i<3;i++)
                        plume(d,i%2==0?SNOWCAP:JADE,SKY,side,0,-2+i,side*(1.621-.232*i),2+i*1.26,
                            .434+i,1.421,.17,k>0);
                }
                case 5 -> {
                    d.push(side,.386,-3.516).lean(s*.225);
                    d.box(0,0,0,3.117,1.821,1.268,SILK);
                    d.box(-.613*s,0,-.064,1.325,1.871,1.572,GOLD);
                    d.pop();
                }
                case 6 -> {
                    d.push(side,.174,-3.083).lean(.073*cos(.192*t+s));
                    oval(d,GOLD,0,0,0,1.197,1.108,.954,8);
                    if(k>0)tassel(d,silk,0,-.585,0,4.691,.238*sin(.166*t+s));
                    d.pop();
                }
                default -> {
                    d.push(side*.886,.414,-4.77).lean(.258*s);
                    d.box(0,.644,0,.38,3.491,.379,GOLD);
                    d.box(.259,1.086,0,.946,.378,.448,GOLD);
                    oval(d,silk,0,2.304,0,.756,.756,.539,7);
                    d.pop();
                }
            }
        }
        d.pop();
        d.pop();
    }

    private static void pleats(FairPaint d,int dye,int edge,double open,int k){
        d.box(0,1.209,0,.437,4.913,.468,GOLD);
        int ribs=k>0?11:7;
        double step=2.317*open/(ribs-1);
        for(int j=0;j<ribs;j++){
            d.push(0,0,0).lean(step*(j-(ribs-1)*.5));
            d.box(0,5.06,0,5.95*step,3.886,.177,j%2==0?dye:edge);
            if(k>0)d.box(0,3.619,-.147,.134,6.866,.153,BRASS);
            d.box(0,7.069,-.046,7.298*step,.48,.269,GOLD);
            d.pop();
        }
    }

    private static void cascade(FairPaint d,Vector3f left,Vector3f right,double t,int n,double high,int k,int light){
        // Three balls, one catch every twelve ticks. Reception and
        // release share the same palm, including at the period wrap.
        double q=t-72*floor(t/72);
        int last=(int)floor(q/12);
        for(int i=0;i<3;i++){
            int toss=last-i;
            float u=(float)((q-12*toss)/36);
            var a=(toss&1)==0?right:left;
            var b=(toss&1)==0?left:right;
            var pos=a.lerp(b,u,new Vector3f());
            int ink=switch(floorMod(toss,3)){case 0->GOLD;case 1->lining(n);default->lacquer(n);};
            double y=pos.y+1.697+(19.45+3.782*high)*4*u*(1-u);
            d.push(pos.x,y,pos.z-1.582*sin(PI*u)).lean(t*.281);
            glow(d);
            oval(d,ink,0,0,0,1.484,1.484,1.483,k>0?8:5);
            if(k>0)rim(d,0,1.577,.416,.039,SILK,8);
            d.lit(light);
            d.pop();
        }
    }
}
