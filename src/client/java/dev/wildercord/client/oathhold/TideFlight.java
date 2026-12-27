package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Enamel.glow;

/** Two currents of birds. One follows the stern. The other folds
 * its wings and drops almost to the water before the climb. */
final class TideFlight {
    private TideFlight(){}
    private static void gull(FairPaint d,double t,boolean dive){
        d.box(0,.029,.061,.217,.189,.617,PEARL);
        d.box(0,.087,.34,.209,.186,.243,CHALK);
        d.box(0,.082,.527,.057,.067,.146,GOLD);
        d.box(0,.109,.409,.226,.044,.039,INK);
        d.push(0,.061,-.294).tip(.264);
        d.box(0,0,0,.284,.06,.383,PEARL);
        d.pop();
        double f=sin(t*.3);
        double glide=step(sin(.047*t),-.44,.38);
        for(int i:BOTH){
            double k=dive?1.163:glide*.74*f+.192;
            d.push(.077*i,.094,0).lean(i*k);
            var a=d.pos(0,0,.191);
            var b=d.pos(0,0,-.168);
            var c=d.pos(.551*i,.032,-.193);
            var e=d.pos(.62*i,.048,.114);
            d.panel(a,b,c,e,CHALK);
            double v=dive?.611:glide*.49*sin(t*.3-.826)-.29;
            d.push(.582*i,.044,-.04).lean(i*v);
            var g=d.pos(.334*i,-.042,-.064);
            var h=d.pos(.365*i,-.042,.058);
            var p=d.pos(.567*i,-.064,-.192);
            d.panel(e,c,g,h,0xc6dffd);
            d.panel(h,g,p,p,DEEP);
            d.pop();
            d.pop();
        }
    }
    static void birds(FairPaint d,double t,int side){
        for(int j=0;j<7;j++){
            double f=t+j*37+side*67;
            double u=f*.014,v=f*.039;
            boolean swoop=j%3==1;
            double fall=swoop?pow(max(0,cos(v)),4):0;
            double x=19*cos(u)+j;
            double y=(swoop?8.763:17.612)+.941*j+1.618*sin(u*2);
            double z=side*(16*sin(u)+5.131*cos(v*.684));
            double dx=-19*sin(u),dz=side*16*cos(u);
            d.push(x,y*(1-fall)+.375*fall,z).yaw(atan2(dx,dz))
                .tip(-1.24*fall*sin(v)).lean(.349*side*sin(u+.91));
            gull(d,f,fall>.61);
            d.pop();
        }
    }
    static double height(double a){
        // The leap is wholly to the east of the ferry's route.
        return -1.794-1.637*step(-cos(a),.09,.5)+.092*sin(5*a)+4.215*pow(max(0,cos(a-.866)),5);
    }
    static void play(FairPaint d,double t,int side,boolean close,boolean night){
        double a=t*(2*PI/(side>0?306:371.))+.514*side;
        double x=16.712*cos(a),y=height(a),z=6.374*side*sin(a);
        double u=-16.712*sin(a),v=6.374*side*cos(a);
        double pitch=-atan2((height(a+.02)-height(a-.02))/.04,hypot(u,v));
        d.push(x,y,z).yaw(atan2(u,v)).tip(pitch).lean(side*.194+.148*sin(5*a)).scale(1.261);
        SpottedRay.ray(d,t,close,night,side);
        d.pop();
        if(y>-.83 && y<1.271)DivingBell.foam(d,x,z,.754,t,close);
        if(close && y>-.942){
            for(int j=0;j<22;j++){
                double w=(t*.034+j*.611)%1;
                double rad=1.16+w*2.133,b=j*2.991;
                d.box(x+rad*cos(b),4.31*w*(1-w),z+rad*sin(b),.071,.34*(1-w),.077,WAKE);
            }
        }
    }
    static final int WAKE=0xa4f8ff;
    static void pearl(FairPaint d,double t,int s,boolean paid,boolean night){
        int c=s<0?SKY:HOT;
        d.push(0,.091+.337*sin(t*.061),0).yaw(t*.081).scale(paid?.55:.87);
        d.push(0,.71,0).tip(PI/2);
        turn(d,14,GOLD,-.056,.503,-.045,.649,.045,.649,.056,.507,-.056,.503);
        d.pop();
        if(!paid)glow(d);
        oval(d,paid?TEAL:STAR,0,.713,0,.329,.336,.327,8);
        for(int i:BOTH)d.box(i*.61,.71,0,.153,.231,.17,c);
        d.stallLight(night);
        d.pop();
        if(paid)return;
        glow(d);
        for(int i=0;i<14;i++){
            double u=(t*.009+i*.331)%1,r=.247+.351*u;
            double a=t*.077+i*.707;
            d.box(r*sin(a),u*3.3,r*cos(a),.073,.116,.068,i%2==0?SKY:CANDLE);
        }
        d.stallLight(night);
    }
}
