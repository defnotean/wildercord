package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import dev.wildercord.world.sites.oathhold.Sounding;
import dev.wildercord.world.sites.oathhold.TideKeys;
import net.minecraft.world.entity.player.Player;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Take a snapshot before queuing any geometry. Clues belong to the
 * visitor. The instrument and the return of Last Light are shared. */
record TideShow(int night,int flags,long lens,long bell,long strike,long crossing) {
    private static final int SKY=0x13245a,ICE=0x7cffee;
    private static final int[] LIGHTS={0xffbc4b,0x66edeb,0xc3a6ff,0xff7d99};
    static TideShow of(Player p){
        return new TideShow(TideKeys.night(p.getUUID()),Sounding.pages(p),Sounding.sky(p),Sounding.bell(p),Sounding.key(p),Sounding.breach(p));
    }

    void draw(FairDay f,FairPaint d,double t,boolean near){
        if(f==FairDay.ORRERY && near)sky(d,t-lens);
        if(f==FairDay.STACKS && near)books(d,t);
        if(f==FairDay.LILY && near)window(d,t);
        if(f==FairDay.ORGAN){
            if(near)keys(d,t);
            theatre(d,t,near);
        }
    }

    private static void glyph(FairPaint d,int i,double size){
        d.push(0,0,0).scale(size);
        int tint=LIGHTS[i];
        if(i==0)sun(d,1.1,9);
        else if(i==1){
            rod(d,CANDLE,.151,-.617,-.788,.051,.881,.571,.047);
            for(int j=0;j<4;j++){
                d.push(.521-.327*j,.589-j*.272,0).lean(.16+.471*j);
                d.box(0,0,0,1.151-.121*j,.277,.184,j%2==0?ICE:tint);
                d.pop();
            }
        }else if(i==2){
            d.push(0,0,0).tip(PI/2);
            turn(d,18,tint,-.079,0,0,.879,.074,0);
            d.push(.397,.084,-.33);
            turn(d,18,SKY,-.077,0,0,.786,.084,0);
            d.pop();
            d.pop();
            d.box(.513,-.107,.182,.186,.189,.168,CANDLE);
        }else{
            for(double a:new double[]{0,PI*.25}){
                d.push(0,0,0).lean(a);
                d.box(0,0,0,.142,a==0?2.23:1.403,.134,tint);
                d.box(0,0,0,a==0?1.936:1.403,.148,.134,tint);
                d.pop();
            }
            d.push(0,0,.057).lean(PI/4);
            d.box(0,0,0,.648,.648,.151,CANDLE);
            d.pop();
        }
        d.pop();
    }

    private static void enamel(FairPaint d,int i,double r){
        d.push(0,0,0).scale(r);
        d.push(0,0,0).tip(PI*.5);
        turn(d,16,SKY,-.107,.01,-.047,1.28,.052,1.28,.07,0);
        rim(d,0,1.31,.184,.116,COPPER,16);
        rim(d,.061,1.24,.113,.061,CANDLE,16);
        d.pop();
        d.push(0,0,.091);
        glyph(d,i,1);
        d.pop();d.pop();
    }

    private static double ease(double a){
        a=max(0,min(1,a));
        return a*a*(3-2*a);
    }

    private void sky(FairPaint d,double age){
        if(age<0 || age>298)return;
        double lift=ease(age/31)*ease((298-age)/25);
        d.push(0,16+4.73*lift,0).scale(lift);
        for(int k=0;k<46;k++){
            double z=sin(k*2.69)*9;
            double x=cos(k*3.412)*9;
            d.box(x,1.781+.396*cos(age*.074+k),z,.11,.121,.156,k%3==0?CANDLE:ICE);
        }
        d.push(.551,.386,-1.584).yaw(-.137+.133*sin(age*.027)).lean(.091).scale(.316);
        LastLight.swim(d,age,.16,true,false,false);
        d.pop();
        d.push(-2.706,-2.431,1.896).tip(.476);
        enamel(d,TideKeys.south(night)?0:3,1.079);
        d.pop();
        d.pop();
    }

    private void books(FairPaint d,double t){
        for(int s=-1;s<=1;s+=2){
            int n=s>0?0:3;
            d.push(0,32.731+.127*cos(t*.048),9*s).yaw(s>0?PI:0);
            enamel(d,n,.758);
            d.pop();
            if(((flags&Sounding.DRAWING)!=0) && (s>0)==TideKeys.south(night)){
                d.push(1.3,30.21,8.681*s).yaw(PI*.5).scale(.42);
                LilyBloom.wing(d,t,8,true);
                d.pop();
            }
        }
    }

    private void window(FairPaint d,double t){
        // A casting and a rope live above the black stone in the rail.
        d.push(0,20.396,-7);
        turn(d,16,GOLD,-.842,.658,-.734,.644,-.593,.471,.196,.382,.294,.224,.33,0);
        rim(d,-.817,.687,.189,.08,CANDLE,16);
        d.box(0,.94,0,.163,1.573,.173,COPPER);
        d.pop();
        double age=t-bell;
        if(age<0 || age>420)return;
        for(int j=0;j<4;j++){
            int mark=TideKeys.hatch(night,j);
            double a=age-41*j;
            if(a<0)break;
            double u=ease(a/46),drop=ease((a-47)/13);
            double x=2.067*(j-1.5);
            double y=22.679+sin(t*.084+j)*.082;
            d.push(x*u+sin(a*.13)*2.311*sin(u*PI),19.798+(y+.96-19.798)*u+
                2.276*sin(u*PI)+.571*(1-drop),-6.494-4.12*u+.541*sin(a*.077)*(1-u)).yaw(.214*sin(a*.158)).tip(-.569).scale(.438);
            LilyBloom.wing(d,t+j*21,7+j,true);
            d.pop();
            if(u>.63){
                d.push(x,y,-10.772).scale(ease((u-.63)/.37));
                enamel(d,mark,.692);
                d.pop();
            }
        }
    }

    private void keys(FairPaint d,double t){
        int hit=(int)(strike&63)-12;
        double elapsed=t-(strike>>6);
        for(int i=0;i<4;i++){
            double x=TideKeys.mark(i);
            boolean ready=(flags&(Sounding.CALLED|Sounding.STAGE))==Sounding.STAGE;
            int count=Sounding.progress(flags);
            boolean next=ready && TideKeys.hatch(night,count)==i;
            d.push(x,2.043,9).tip(-PI*.5);
            enamel(d,i,.369);
            d.pop();
            // The matching crest at eye level can be read across the
            // stage even when another visitor stands on the floor cut.
            d.push(x,10.132,-5.39);
            enamel(d,i,.726);
            d.pop();
            if(next){
                d.push(x,2.86+.164*cos(t*.133),9).yaw(.129*sin(t*.094)).scale(.297);
                LilyBloom.wing(d,t,7+i,true);
                d.pop();
            }
            if(ready)for(int j=0;j<count;j++)if(TideKeys.hatch(night,j)==i){
                d.push(x,2.033,9).tip(PI/2);
                rim(d,0,.601,.044,.056,CANDLE,20);
                d.pop();
            }
        }
        if(elapsed<0 || elapsed>36)return;
        double swell=sin(PI*elapsed/36);
        d.box(hit,2.017,9.205,.959,.018,2.481,elapsed<7?CANDLE:0xdf9663);
        // One column of light follows the key to the corresponding
        // pipe. A rising plug uncovers the reed at its mouth.
        for(int k=0;k<11;k++){
            double v=(elapsed*1.18-k)/30;
            if(v<0 || v>1)continue;
            d.push(hit,2.17+13.14*v+1.126*sin(v*PI),8.555-17.85*v).lean(v*3);
            d.box(0,0,0,.237,.237,.434,k%3==0?CANDLE:ICE);
            d.pop();
        }
        d.push(hit,14.921+swell*.97,-9.472);
        turn(d,12,GOLD,-.47,.301,.241,.382,.415,0);
        d.box(0,-.914,0,.521,.792,.619,CANDLE);
        d.pop();
        double h=21+14*pow(abs(hit)/12.,1.37)+max(0,6-2*abs(hit));
        d.push(hit,h+.31,-9.964);
        rim(d,4.116*swell,.509+.604*swell,.291,.107,CANDLE,16);
        d.pop();
    }

    private void theatre(FairPaint d,double t,boolean near){
        double age=t-(crossing>>1);
        boolean sea=(crossing&1)!=0;
        if(age<0 || age>=503)return;
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        double rise=ease((age-8)/108),turn=ease((age-134)/166),sail=ease((age-327)/167);
        double fly=ease((age-181)/138);
        double size=.016+.931*ease((age-21)/102)*ease((501-age)/104);
        // Follow the first long breath up above the pipes. The two
        // departures fork at the height of the crown.
        double x=-3.6*sin(PI*rise)-6.247*sin(turn*PI)+sail*(sea?43:9);
        double y=15+29.481*rise-8.683*sin(turn*PI)+sail*(sea?-2:37)+sin(age*.048);
        double z=-4.732+5.681*turn+sail*(sea?6:-4);
        double pitch=.688-.699*rise-.313*sin(PI*turn*2)+sail*(sea?-.196:.863);
        double yaw=-.714+.495*rise+.409*turn-.351*sin(age*.017)*turn;
        if(size>.033){
            d.push(x,y,z).yaw(yaw).lean(pitch).scale(size);
            LastLight.swim(d,t,.83,sea,false,near);
            // The last passenger climbs back to her place above the eye.
            d.push(fly*12.724-5,5.864+4.298*sin(PI*fly),5.228-3.877*fly)
                .yaw(-.83).tip(-.686).scale(.983-.43*fly);
            LilyBloom.wing(d,t,7,true);
            d.pop();d.pop();
        }
        int count=near?152:62;
        for(int i=0;i<count;i++){
            double phase=(i*1.3521+age*.0072)%1;
            double theta=i*2.377+age*.037;
            double r=2.36+17.761*phase;
            double height=3.272+46.844*phase;
            double glow=ease(age/32)*ease((499-age)/67);
            d.push(r*cos(theta)+x*phase*.771,height,r*sin(theta)*.61).lean(theta).scale(glow);
            double b=.098+.099*cos(theta*.618);
            d.box(0,0,0,b,b*3.31,b,i%3==0?ICE:CANDLE);
            d.box(0,0,0,b*2.417,b,b,i%3==0?ICE:CANDLE);
            d.pop();
        }
    }
}
