package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.Procession;
import org.joml.Vector3f;

import dev.wildercord.aura.world.SectCast;

/** A pause beside the fire. First turn to the animal, eat between
 * lines, then show the visitor the object or movement in the story.
 * The person who just ate at home still watches the performance. */
record FirelightHands(int id,boolean eat,boolean kept,PlannedSpawn post) implements Procession {
    @Override public String name(){return "Under the Stars";}
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    @Override public double local(double t){return t;}
    @Override public LoftFolk.Step step(double t){
        return new LoftFolk.Step(0,0,post.yaw(),span(t,-1,9,158,169));
    }
    private double show(double t){return kept?span(t,109,127,151,168):0;}
    private double snack(double t){return eat?span(t,63,74,101,112):0;}
    private double sip(double t){return eat?span(t,74,83,90,102):0;}
    double bow(double t){
        return .143*span(t,12,36,51,64)+.133*snack(t)-.051*sip(t)+
            (.109+.105*sin(id*2.13))*show(t)+.117*span(t,132,137,139,148);
    }
    double gaze(double t){
        return -.213*span(t,9,16,57,69)+.146*sip(t)+.043*sin(t*.214)-
            (id==0?.322:.126)*span(t,113,126,136,144)+.117*span(t,138,145,153,164);
    }
    double mouth(double t){
        double talk=span(t,2,6,23,29)+span(t,50,53,64,71)+show(t);
        return max(0,talk*(.098+.072*sin(t*.731)+.059*sin(t*.391))+.148*sip(t));
    }
    Vector3f hand(LampHands p,int side,boolean lead){
        double t=p.t(),s=lead?1:-1,q=sin(.16*t+id),b=sin(.28*t+id);
        double reach=span(t,13,32,45,64);
        double x=5.65-(lead?1.57:1.12)*reach;
        double y=14.23+.25*q+reach*(lead?6.94:3.67);
        double z=-2.81-reach*(lead?4.91:1.74);
        double rise=snack(t),lift=sip(t);
        x=mix(x,3.28,rise);
        y=mix(y,16.677+lift*5.122,rise);
        z=mix(z,-6.68+.434*lift,rise);
        double tell=show(t);
        if(tell>0){
            double a=4.43,h=16.1,d=-5.21;
            switch(SectCast.at(id)){
                case NOVICE->{ // The fist. Lift it and pull it back to the heart.
                    double draw=span(t,137,149,155,165);
                    a=lead?3.87-draw*1.08:5.6;
                    h=lead?21.782+q*.32:15.97;
                    d=lead?-7.12+draw*2.19:-3.4;
                }
                case COPYIST->{a=3.072+.73*sin(t*.263);h=21.6+s*.831*cos(t*.263);d=-7.457;}
                case ORCHARD->{a=lead?6.52:3.041;h=lead?14.22+b*.73:17.812;d=lead?-6.28:-4.314;}
                case SPRINTER->{a=5.13+b*s;h=18.79+2.652*q*s;d=-3.7-4.1*q*s;}
                case VOTARY->{a=5.2+1.418*b;h=lead?23.6:17.05;d=-5.816;}
                case RUNNER->{a=lead?4.23:3.27;h=lead?26.424:16.415;d=lead?-4.621:-5.381;}
                case SLEEPER->{a=lead?6:4;h=lead?24.219:19.071;d=lead?-4.632:-5.12;}
                case DANCER->{a=9.134+2.254*sin(t*.142+s);h=lead?21+2.37*b:18.23-3.61*b;d=-3.74-3.414*q*s;}
                case HERBALIST->{a=lead?2.781:4.923;h=lead?23.01-.61*q:17.63;d=lead?-5.83:-5;}
                case WANDERER->{a=6.43+2.146*b*s;h=lead?17.699:14.21;d=-4.33+2.7*q*s;}
                case ANGLER->{a=lead?4.389:5.171;h=lead?21.34+q*.93:15.88;d=lead?-8.353:-3.835;}
                case READER->{a=3.998+.891*b;h=18.61+q*s;d=-6.452;}
                case INTERMEDIATE->{a=lead?2.71+.771*q:4.06;h=lead?16.41+.82*b:16.115;d=-7.517;}
                case INNER->{a=lead?2.424:5.336;h=lead?20.64+q*.69:15.62;d=lead?-6.771:-4.288;}
                case RINGER->{a=lead?2.19:3.06;h=lead?19.637+.991*b:18.41;d=-6.123;}
                case SENTINEL->{a=lead?2.281:4.15;h=lead?20.371:16.818;d=lead?-4.212:-8.34;}
                case INSTRUCTOR->{a=lead?6.254:3.244;h=lead?13.421:19.3+q;d=lead?-4.665:-4.394;}
                case ELDER->{a=lead?4.868:3.171;h=lead?22.14-.862*b:17.91;d=lead?-4.9:-6.189;}
                case ARCHIVIST->{a=lead?6.135:4.241;h=18.7+.51*q*s;d=-6.818;}
                case SWEEPER->{a=3.13;h=19+1.151*q;d=-6.824;}
                case GARDENER->{a=lead?6.56:3.681;h=lead?20.53+1.524*b:15.25;d=lead?-6.547:-4.233;}
            }
            x=mix(x,a,tell);y=mix(y,h,tell);z=mix(z,d,tell);
        }
        return new Vector3f((float)(side*x),(float)(y+p.lift()+p.breath()*.213),(float)z);
    }
    private static double mix(double a,double b,double m){return a+(b-a)*m;}
    void draw(FairPaint d,LampHands p,Vector3f a,Vector3f b,int s){
        double t=p.t(),meal=snack(t),part=show(t);
        var who=SectCast.at(id);
        if(meal>.04 || who==SectCast.SWEEPER && part>.02){
            var pos=a.lerp(b,.5F,new Vector3f());
            d.push(pos.x,pos.y,pos.z).tip(.532*sip(t)).scale(max(meal,part));
            turn(d,12,LEAD,-1.751,1.86,-.63,2.918,1.034,3.29);
            rim(d,.947,3.27,.21,.284,HONEY,12);
            if(meal>.04){
                turn(d,12,0xc96b35,.853,3.079,.94,0);
                for(int i=-1;i<=1;i++)d.box(i*1.043,1.053,.706*cos(i*6.249),.736,.48,.883,i==0?JADE:SILK);
            }else{
                d.box(0,-1.77,0,1.56,.17,1.69,CORAL);
                d.box(0,-1.89,0,.73,.17,.87,HONEY);
            }
            d.pop();
        }
        if(part<.04)return;
        d.push(a.x,a.y+1.4,a.z).scale(part);
        switch(who){
            case RUNNER,READER,ARCHIVIST,ELDER->{
                d.tip(.356).lean(.42*s);
                d.box(0,0,0,4.94,5.32,.275,SILK);
                for(int j=0;j<4;j++)d.box(.017,1.17-j*.694,-.204,3.49-.22*j,.181,.136,INDIGO);
                d.box(1.2,-1.91,-.212,.761,.733,.138,CORAL);
            }
            case HERBALIST,GARDENER,ORCHARD->{
                rod(d,HONEY,.115,0,-2,0,.6,2.69,0);
                for(int i=0;i<4;i++)plume(d,JADE,LEAD,.232,i*.682,0,(i%2*2-1)*1.83,i*.817+.88,.362,.914,0,false);
            }
            case INNER->{
                d.box(0,1.23,0,1.375,1.073,2.177,RUSSET);
                d.box(0,2.13,.818,.846,1.19,.917,HONEY);
                for(int j:new int[]{-1,1})d.box(j*.443,.649,.419,.44,.993,.524,RUSSET);
            }
            case COPYIST,INTERMEDIATE->d.lean(.42*s).box(0,.39,0,.491,3.97,.462,LEAD);
            default->{}
        }
        d.pop();
    }
}
