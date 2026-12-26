package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Marionettes.*;
import static java.lang.Math.*;

/** Paper, cane, oil and cotton. The first light from each table
 * stays tethered. A visitor's own light has a long double tail and
 * the arms of both neighborhoods. The others are the public release. */
final class SkyLanterns {
    private SkyLanterns(){}
    private static final int FIRE=0xff9937,PAPER=0xffe087,SEAM=0xd77426,WAX=0xfffaa3;

    static void draw(FairPaint d,boolean east,double t,long clock,double age){
        int side=east?1:-1;
        double glow=span(clock,11600,12000,22900,23400);
        double sway=sin(t*PI/120);
        d.push(0,3.561,0).yaw(.216*sway);
        for(int s:BOTH)d.line(s*.16,0,0,s*.63+.446*sway,3.32,0,.019,0xe1ab61);
        d.push(.437*sway,3.281,0).lean(-sway*.059).scale(.641);
        lantern(d,east,t,true,false);
        d.pop();d.pop();

        if(age>=0){
            double up=step(age,0,50)*(2.841+age*.112);
            d.push(-side*(2.561+up*.412)+.519*sin(age*.046),4.251+up,-1.954-age*.052)
                .scale((.1+step(age,0,22)*1.229)*(1-step(age,463,520)))
                .yaw(.286*sin(age*.013)).lean(.114*sin(age*.067));
            lantern(d,east,t,true,true);
            d.pop();
        }
        if(glow<=0)return;
        for(int i=0;i<39;i++){
            double f=(((t+i*1741+side*201+1200)%1200)/1200.);
            double x=(i%2==0?1:-1)*(4+i%7*2.461+4.05*sin(26*i+f*6));
            double z=8.985+(i*71)%41;
            double drift=i%4==1?x:3*cos(i+f*7);
            double scale=(i<5?1.021:.427+(i%7)*.031)*glow*span(f,0,.087,.842,1);
            if(scale<.013)continue;
            double height=8.652+f*(i<5?37:58);
            double u=i<5?-side*(4.361+i*5.811+f*8.391):x-21.537*side-f*7;
            double v=i<5?-.94-i*.856-f*6.956:-z-f*16;
            d.push(u+drift*.441,height,v).scale(scale).yaw(.53*i+f*2.282).lean(.074*sin(i+f*21));
            lantern(d,(i&1)==0,t+i*31,i<5,false);
            d.pop();
        }
    }

    private static void paper(FairPaint d,double y,double w,double h,int shade){
        d.box(0,y,0,w*.736,h,w,shade);
        d.box(0,y,0,w,h,w*.736,shade);
        d.box(0,y,0,w*.872,h,w*.872,shade);
    }

    static void lantern(FairPaint d,boolean east,double t,boolean close,boolean wish){
        int border=wish?0xbb2933:east?0x964323:0x3b5981;
        if(!close){
            d.box(0,1.68,0,2.697,2.801,2.697,east?PAPER:0xffb344);
            d.box(0,.441,0,2.438,.694,2.438,FIRE);
            d.box(0,-.114,0,1.23,.622,1.23,WAX);
            d.box(0,3.107,0,2.43,.296,2.43,HONEY);
            return;
        }
        paper(d,.176,1.977,.312,SEAM);
        paper(d,.496,2.102,.381,HONEY);
        paper(d,.782,2.307,.198,FIRE);
        paper(d,1.083,2.481,.435,WAX);
        paper(d,1.421,2.651,.328,PAPER);
        paper(d,2.401,2.818,1.689,0xffca61);
        paper(d,3.091,2.846,.479,HONEY);
        paper(d,3.458,2.636,.272,FIRE);
        paper(d,3.619,2.297,.132,SEAM);
        paper(d,3.718,2.046,.15,PAPER);
        d.box(0,-.08,0,.587,.714,.592,WAX);
        d.box(0,-.145,0,.766,.39,.747,LIGHT);
        d.box(0,-.411,0,1.17,.167,1.17,SEAM);
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/2);
            for(int j=-3;j<=3;j++){
                double z=abs(j)==3?1.171:1.277;
                d.box(j*.259,1.01+.102*(abs(j+1)%3),z,.261,.15,.047,border);
            }
            d.line(.682,.249,.726,.446,-.44,.451,.039,SEAM);
            for(int s:BOTH){
                d.box(s*.951,2.451,1.419,.073,1.669,.063,FIRE);
                d.box(s*1.211,2.463,1.208,.112,1.771,.112,SEAM);
                d.box(s*1.21,3.334,1.207,.197,.213,.197,HONEY);
                d.line(s*1.209,1.626,1.209,s*.863,.116,.864,.052,FIRE);
                if(i%2==0){
                    double length=wish?2.671:.623;
                    double a=.24*sin(t*PI/60+s);
                    d.push(.646*s,.14,.687).lean(a);
                    d.box(0,-length*.255,0,.169,length*.529,.085,border);
                    d.push(0,-length*.52,0).lean(.32*cos(t*PI/60+s));
                    d.box(0,-length*.253,0,.169,length*.513,.084,wish?0xe54534:FIRE);
                    d.box(0,-length*.51,0,.199,.157,.097,LIGHT);
                    d.pop();d.pop();
                }
            }
            d.box(0,1.575,1.409,1.977,.071,.044,LIGHT);
            d.box(0,3.227,1.432,2.021,.086,.045,SEAM);
            d.push(0,2.411,1.462);
            for(int j=0;j<8;j++){
                d.push(0,0,0).lean(j*PI/4);
                d.box(0,.37,.011,.107,j%2==0?.612:.27,.052,SEAM);
                d.pop();
            }
            d.box(0,0,.061,.494,.49,.083,0xe58224);
            d.box(0,0,.102,.284,.283,.053,LIGHT);
            d.pop();d.pop();
        }
    }

}
