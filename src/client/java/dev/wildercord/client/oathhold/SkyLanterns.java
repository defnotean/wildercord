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
            double above=step(up,30,58);
            d.push(-side*(3.414+up*.277)+.437*sin(age*.046),4.251+up,-2.693-21.6*above)
                .scale((.1+step(age,0,22)*1.229)*(1-step(age,463,520)))
                .yaw(.286*sin(age*.013)).lean(.114*sin(age*.067));
            lantern(d,east,t,true,true);
            d.pop();
        }
        if(glow<=0)return;
        for(int i=0;i<39;i++){
            boolean large=i<5;
            double f=((t+(large?i*240:i*1741)+side*201+1200)%1200)/1200.;
            double scale=(large?1.07:.377+(i%7)*.044)*glow*span(f,0,.061,.9,1);
            if(scale<.013)continue;
            // Both launch sites have clear air over their landing.
            // Hold the low lights there until above the 16-block
            // stalls, then over the fair until above the 31-block roofs.
            double height=large?6.946+f*53:21.51+f*54;
            double stalls=step(height,20,45);
            double houses=step(height,35,63);
            double u=large?4.2+stalls*41:3.814+(i*17)%62;
            double v=large?5.1+cos(f*12)*1.15:5.831-(i*5)%11;
            u+=stalls*1.133*sin(f*15+i);
            v+=houses*(3.752*sin(f*6.3+i)-(large?5.52:(i*37)%54));
            d.push(-side*u,height,v).scale(scale).yaw(.53*i+f*2.282).lean(.074*sin(i+f*21));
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
            paper(d,.324,1.963,.488,FIRE);
            paper(d,.834,2.378,.534,LIGHT);
            paper(d,1.27,2.582,.367,border);
            paper(d,2.198,2.841,1.57,east?PAPER:0xffb344);
            paper(d,3.189,2.62,.59,FIRE);
            d.box(0,3.536,0,2.093,.129,2.093,WAX);
            d.box(0,-.114,0,1.23,.622,1.23,WAX);
            for(int s:BOTH){
                d.box(0,2.273,s*1.429,.316,1.082,.074,SEAM);
                d.box(s*1.429,2.273,0,.074,1.082,.316,SEAM);
                d.box(0,2.273,s*1.45,.945,.264,.082,SEAM);
                d.box(s*1.45,2.273,0,.082,.264,.945,SEAM);
            }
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
        d.box(0,-.411,0,1.17,.167,1.17,FIRE);
        d.box(0,-.516,0,.941,.117,.941,WAX);
        d.box(0,-.621,0,.53,.149,.53,0xffffad);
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
