package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;

/** The pilots gave their horse sailcloth fins. Each scale is a span
 * between the two neighbouring brass hoops. Sweep from the withers
 * all the way to the inward turn at the tip, including the back. */
final class BrineHorse {
    private BrineHorse(){}
    private static final int DEEP=0x026786,LAGOON=0x28b7bd,FOAM=0xa1f3e5,REEF=0xff5652;
    private static final double[][] SPINE={
        {-.974,1.183,.17},{-.734,1.391,.403},{-.358,1.482,.496},{.079,1.421,.497},
        {.356,1.171,.466},{.502,.883,.408},{.521,.541,.489},{.404,.128,.643},
        {.172,-.241,.774},{.182,-.641,.759},{.423,-.946,.509},{.571,-1.271,.349},
        {.587,-1.631,.283},{.453,-2.018,.232},{.166,-2.309,.219},{-.251,-2.47,.182},
        {-.72,-2.406,.166},{-1.052,-2.176,.147},{-1.127,-1.824,.129},{-.997,-1.573,.123},
        {-.712,-1.489,.113},{-.47,-1.61,.094},{-.431,-1.863,.077},{-.617,-1.973,.053},
        {-.731,-1.876,.014}
    };
    static void swim(FairPaint d,GuildLane l,double t,int k){
        int color=stripe(l,0);
        double wave=sin(t*.061);
        d.push(-.039,.085,0).lean(.047*wave);
        fin(d,t,k);
        for(int i=0;i<4;i++){
            double a=i*.271;
            plume(d,GOLD,BRIGHT,i==3?.547:.612+.191*sin(a),.238-.519*i,0,1.207+.322*cos(3*a),
                .253-.582*i,-.011,.272,.163,k>1);
        }
        armour(d,k,wave,color);
        mane(d,t,k);
        d.push(-.875,1.181,0).lean(.028*sin(t*.078));
        // Flared trumpet muzzle with a turned brass mouth.
        stem(d,LAGOON,.899,8,.17,.113,0,.324,-.061,-.01,0,.274,-.342,-.271,0,.168,
            -.891,-.6,0,.111,-1.076,-.638,0,.152);
        stem(d,FOAM,.545,6,-.069,.013,.143,.072,-.42,-.227,.121,.048,-1.034,-.591,.109,.018);
        d.push(-1.106,-.637,0).lean(1.896);
        turn(d,9,BRIGHT,-.154,.15,-.037,.238,.114,.184,.114,.117);
        turn(d,9,OXIDE,.114,.12,.065,.077,.051,0);
        rim(d,.054,.223,.054,.015,GOLD,9);
        d.pop();
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            oval(d,color,.391,.122,.13,.492,.454,.341,9);
            oval(d,PINE,.223,.174,.441,.214,.219,.105,8);
            oval(d,GOLD,.211,.16,.512,.184,.181,.078,8);
            oval(d,INK,.191,.177,.561,.136,.134,.044,8);
            oval(d,0xffffff,.152,.223,.602,.042,.047,.016,6);
            stem(d,BRIGHT,.89,5,-.098,.079,.233,.033,.057,.325,.447,.067,.256,.443,.44,.071,
                .73,.483,.351,.066,1.223,.876,.224,0);
            plume(d,FOAM,CANDLE,.409,.379,.331,1.066,.948,.13,.256,.336,true);
            if(k>0){
                plume(d,GOLD,LEMON,.429,.15,.467,.821,-.11,.437,.201,-.24,false);
                jewel(d,.581,.158,.485,.062,.112,REEF,HIBISCUS);
            }
            d.pop();
        }
        d.pop();
        d.pop();
        if(k>0)for(int i=0;i<6;i++){
            double f=(t*.008+i/6.)%1;
            d.push(-2.08-.514*f+.094*sin(6*f+i),.579+1.814*f,.057).yaw(.256);
            double r=.033+.069*sin(PI*f);
            halo(d,r,r*.186,8);
            d.box(-.49*r,.611*r,.013,.43*r,.231*r,.043,0xffffff);
            d.pop();
        }
    }

    private static void armour(FairPaint d,int k,double wave,int color){
        int n=k==0?8:12;
        var prev=new org.joml.Vector3f[n];
        var next=new org.joml.Vector3f[n];
        for(int i=0;i<SPINE.length;i++){
            var c=SPINE[i];
            var last=SPINE[max(0,i-1)];
            var fore=SPINE[min(SPINE.length-1,i+1)];
            double dx=fore[0]-last[0],dy=fore[1]-last[1],len=hypot(dx,dy);
            double a=c[0]+.168*wave*step(i,11,18),b=c[1],r=c[2];
            for(int j=0;j<n;j++){
                double u=2*PI*j/n,v=sin(u)*r;
                next[j]=d.pos(a+v*dy/len,b-v*dx/len,.813*r*cos(u));
            }
            if(i>0)for(int j=0;j<n;j++){
                int f=(j+1)%n;
                double u=2*PI*(j+.5)/n;
                int paint=sin(u)>.764?FOAM:sin(u)>.01?LAGOON:i%2==0?color:DEEP;
                int shade=tone(paint,(int)(179+69*abs(cos(u+.167))));
                d.panel(prev[j],prev[f],next[f],next[j],shade);
                if(k>0 && (j%3==1 || j==0) && i<18)
                    d.thread(prev[j],next[j],i<13?.031:.019,j==0?CANDLE:GOLD);
            }
            if(i>0 && i<SPINE.length-1){
                d.push(a,b,0).lean(-atan2(dx,dy)).scale(1,1,.814);
                double w=min(.085,.041+.189*r);
                rim(d,0,r+.036,w,.028,i<14?GOLD:BRIGHT,n);
                if(k>1 && i<14)rim(d,.021,r+.045,.023,.009,LEMON,n);
                d.pop();
            }
            var swap=prev;prev=next;next=swap;
        }
    }
    private static void mane(FairPaint d,double t,int k){
        for(int i=0;i<7;i++){
            double x=-.601+i*.224,y=1.773-.044*i*i;
            double u=x+.281+.156*i,v=y+.887-.047*i;
            double drift=.055*sin(t*.067-.59*i);
            silk(d,i%2==0?REEF:0xe12d42,.948,k,x-.218,y-.196,0,.148,
                x+.051,y+.126,-.061*i,.163,x+.322,y+.353,-.061*i,.133,
                u-.207,v-.196+drift,-.041*i,.103,u+.104,v-.136+drift,-.081*i,.074,
                u+.141,v+.059+drift,-.057*i,.009);
            if(k>0 && i%2==0){
                silk(d,DAWN,.951,k,x+.166,y+.233,-.055*i,.098,x+.058,y+.348,.071-.055*i,.072,
                    x-.129,y+.519+drift,.063-.037*i,.074,x,.704+y,.064-.049*i,.01);
            }
        }
    }
    static void wheel(FairPaint d,double t,int k){
        d.push(0,0,0).lean(.014*t);
        halo(d,.391,.057,k>0?17:9);
        for(int j=0;j<8;j++){
            d.lean(PI*.25);
            d.box(0,.252,.009,.043,.521,.048,GOLD);
            if(k>0)d.box(0,.462,.016,.077,.085,.069,CANDLE);
        }
        jewel(d,0,0,.025,.142,.142,REEF,HIBISCUS);
        d.pop();
    }
    private static void fin(FairPaint d,double t,int k){
        d.push(.79,.182,.014).yaw(.124*sin(t*.071));
        for(int i=0;i<8;i++){
            double a=-.976+i*.294;
            double u=2.062*cos(a),v=1.916*sin(a);
            plume(d,i%2==0?CHINA:SNOWCAP,GOLD,-.12,0,0,u,v,.064,.941,.103,k>0);
            rod(d,BRIGHT,.048,.06,0,.073,u,v,.089);
            if(k>0)oval(d,GOLD,u,v,.082,.061,.071,.052,6);
        }
        for(int s:PAIR){
            d.push(.109,.008,.394*s).scale(1,1,s);
            wheel(d,t,k);
            d.pop();
        }
        d.pop();
    }
    private static final int CHINA=0xffdabf;
}
