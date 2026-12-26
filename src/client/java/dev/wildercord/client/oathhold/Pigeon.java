package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.PostFlight;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Roof post plumage. The chest tips about the ankles. Both wings have
 * shoulders, elbows, wrists and overlapping flights. Feet tuck on takeoff.
 * One model unit is about a twentieth of a block. Local +Z is the beak. */
final class Pigeon {
    private Pigeon(){}
    private static final int[] SIDES={-1,1};
    private static final int INK=0x130f21,RED=0xc52439,CREAM=0xffe2ae,
        BRIGHT=0xfffced,BONE=0xf7d9ae;
    private record Coat(int crown,int back,int chest,int bib,int throat,int wing,int stripe,
                        int tip,int eye,int beak,int feet,int sash,int trim){}
    private static final Coat[] COLORS={
        new Coat(0x42476d,0x313354,0x484365,0x8d40ab,0x00c4c1,0x484e77,0xa7abd3,0x23233c,
                 0xff8b19,0x998b8c,0xe35c28,0xd93429,0x872239),
        new Coat(0xfff3db,0xf3dfdd,0xfff5e6,0xe2c1b7,0xffefd2,0xfffbf6,0xe5d1d0,0xb8abb9,
                 0xcf7518,0xff997f,0xed8778,0x1d4cb5,0x112258),
        new Coat(0xc45932,0x983921,0xffcf93,0x8f1742,0xba2347,0xd16b3f,0xffe3bb,0x913623,
                 0xffba3a,0xf0b89d,0xef873f,0xa12271,0x4d1333),
        new Coat(0x8490b6,0x7082ad,0x9ea4c5,0x158786,0x21bfaa,0xc3c8e3,0x262854,0x32385b,
                 0xee8e2c,0xe5dcde,0xf06d30,0x233c94,0x142045)
    };

    static void perch(FairPaint d,int i,double t,double focus,double yaw,double flight,boolean seen,boolean solved){
        int ward=i/4,j=i%4;
        var b=COLORS[ward];
        // Four individual habits per breed. Some callers tip their heads
        // first, some peck, stretch, balance on one leg or preen a wing.
        double cycle=(t*(.79+.061*j)+i*64)%238;
        double call=span(cycle,40,46,62,78);
        double peck=span(cycle,143,150,158,169);
        double preen=span(cycle,95,114,127,144);
        double air=span(flight,2,7,90,97);
        double tuck=span(flight,5,11,78,93);
        double blink=span(cycle,182,184,185,187)+span(cycle,25,26,27,29);
        double sweep=sin((t+3*i)*.063);
        double flap=cos((flight-5)*.919);
        double wish=span(flight,-.01,2,3,6);
        var arc=PostFlight.at(flight);
        double face=arc.heading(flight);
        double lift=ward==3?(.61+.39*sweep):j==1?.62*preen:0;
        double body=.07*sin(.083*t+i)+.15*focus+.21*call;
        double takeoff=span(flight,3,7,12,21);
        double land=span(flight,80,87,91,97);
        d.push(-arc.out(),arc.height()+air*.056*flap,arc.along())
            .yaw((1-air)*(-.18+.13*sweep+.049*j)+air*face)
            .lean(air*.48*sin((flight-21)*.111)*span(flight,13,25,63,76));
        d.scale((.98+.026*j)/18.4);
        for(int s:SIDES)foot(d,b,s,tuck,s==1?lift:0);
        double head=1.48*sin(t*.23)*call;
        d.push(.36*preen,2.74-.86*wish+body,0)
            .tip(.06+.12*peck+.12*wish-.21*call+.45*tuck-.26*takeoff-.43*land-air*arc.climb(flight))
            .lean(.081*preen-.044*lift);
        tail(d,b,ward,j,t,tuck,preen);
        chest(d,b,ward,j);
        harness(d,b,ward);
        for(int s:SIDES){
            double stretch=(s==(i%2==0?1:-1)?1:.18)*(.99*call*(ward==2?1:.36)+.51*preen);
            wing(d,b,ward,j,s,air,flap,stretch,tuck,flight);
        }
        // Keep a pale paper capsule under the near wing. A wax dot
        // appears on the brass ring after the reader has made a copy.
        d.push(4.51,1.24,-1.38).tip(.127);
        d.box(0,0,0,1.47,1.57,5.22,BONE);
        d.box(0,.21,0,1.66,.91,5.14,CREAM);
        d.box(0,0,0,1.82,1.72,1.08,GOLD);
        d.box(0,0,2.63,.97,.91,.12,OXIDE);
        d.box(0,0,2.72,.57,.55,.14,CREAM);
        d.box(.95,0,0,.18,.91,.8,solved?0x38ca91:seen?RED:CANDLE);
        d.pop();
        double look=.29*sin(t*.061+i)+.86*preen*(j%2==0?1:-1);
        // Pigeons follow a visitor with the nearer eye, not the beak.
        double sideEye=yaw-.84*tanh(3.1*yaw);
        look+=focus*(sideEye-.77*look);
        d.push(0,11.68+head*.28-2.28*peck,4.82+1.47*peck+head*(.26+.12*j))
            .tip(.06+.77*peck+.13*preen-.14*call-.31*tuck)
            .yaw(look*(1-tuck)).lean(.118*sin(t*.114)+.055*focus);
        face(d,b,ward,j,blink,call*(.44+.56*abs(sin(cycle*.34))));
        d.pop();
        d.pop();
        d.pop();
    }

    private static void foot(FairPaint d,Coat b,int s,double tuck,double lift){
        d.push(2.32*s,2.9,-.41*s).tip(.84*tuck-.67*lift);
        d.box(0,-1.15,.08,.67,2.2,.65,b.feet);
        d.box(0,-1.22,0,.88,.45,.88,s<0?GOLD:b.sash);
        d.box(0,-2.42,.3,1.27,.81,1.37,b.feet);
        for(int n=-1;n<=1;n++){
            d.push(0,-2.61,.67).yaw(.51*n);
            double size=n==0?2.29:1.74;
            d.box(0,0,size/2,.58,.54,size,b.feet);
            d.box(0,-.05,size,.39,.35,.56,CREAM);
            d.pop();
        }
        d.box(0,-2.54,-.68,.6,.46,1.59,b.feet);
        d.pop();
    }

    private static void face(FairPaint d,Coat b,int ward,int j,double blink,double call){
        d.box(0,-.28,0,5.77,5.13,6.49,b.crown);
        d.box(0,.41,2.91,4.96,3.34,1.34,brighten(b.crown,13));
        if(j==2){
            d.box(0,1.2,3.39,1.39,2.57,.74,ward==1?b.tip:b.stripe);
            d.box(0,2.45,2.71,1.21,1.18,1.42,ward==1?b.tip:b.stripe);
        }
        if(j==1){
            for(int k=-2;k<=2;k++){
                d.push(.81*k,2.21,-1.89).tip(.72-.16*abs(k));
                d.box(0,0,-1.88,.99,.86,4.04,k==0?b.stripe:b.crown);
                d.pop();
            }
        }
        d.box(0,.15,.18,6.78,4.14,5.14,brighten(b.crown,10));
        for(int s:SIDES){
            d.push(2.86*s,1.84,-.34).tip(.29).lean(-s*.72);
            d.box(0,0,0,1.31,1.47,4.67,b.crown);
            d.box(.39*s,-.21,-1.68,.97,1.11,2.38,brighten(b.crown,24));
            d.pop();
            d.push(3.13*s,.27,-1.98).tip(.18);
            d.box(0,0,0,1.29,2.81,2.71,tone(b.crown,234));
            d.box(-s*.71,-.31,-1.14,1.67,2.92,1.89,tone(b.crown,223));
            d.pop();
        }
        d.box(0,2.39,-.23,5.54,1.44,5.68,b.crown);
        d.box(0,-1,-2.29,5.88,4.87,3.16,tone(b.crown,219));
        d.box(0,2.99,-.56,4.03,.74,3.77,brighten(b.crown,33));
        for(int k=-1;k<=1;k++){
            d.push(k*1.41,2.84,-1.91).tip(.17+.12*j+.08*k);
            d.box(0,0,-.83,1.54,.79,3.48-.75*abs(k),k==0?brighten(b.crown,37):b.crown);
            d.pop();
        }
        for(int s:SIDES){
            for(int r=0;r<3;r++){
                d.push(s*(3.22-r*.23),-1-r*.58,.37-r*.95).tip(-.43);
                d.box(0,0,0,.81,1.31,3.13,r==0 && (ward==2||j==2)?b.stripe:tone(b.crown,215-r*12));
                d.pop();
            }
            d.push(2.88*s,.53,2.34).yaw(-s*.658);
            d.box(.07*s,0,0,.71,2.73,2.72,b.crown);
            d.box(.25*s,0,0,.63,2.37,2.46,tone(b.crown,96));
            d.box(.52*s,0,.15,.45,2.09,1.92,b.eye);
            d.box(.71*s,.14,.27,.31,1.41,1.44,INK);
            d.box(.92*s,.53,.61,.16,.56,.54,BRIGHT);
            d.box(.94*s,-.51,-.07,.13,.28,.24,CANDLE);
            if(blink>.001)d.box(1.06*s,1.23-1.13*blink,.09,.33,2.38*blink,2.44,b.crown);
            d.box(.28*s,1.41,.12,.85,.61,2.64,brighten(b.crown,28));
            if(j==3)d.box(.31*s,-1.34,-.25,.79,.55,2.24,ward==1?b.tip:b.stripe);
            d.pop();
        }
        d.box(0,-.59,3.68,2.68,1.21,2.56,b.beak);
        d.box(0,-.27,3.57,1.66,.97,2.1,ward==2?b.beak:BRIGHT);
        d.box(0,-.88,4.41,2.21,.81,1.42,tone(b.beak,191));
        d.box(0,-1.06,5,1.45,.54,1.05,tone(b.beak,182));
        d.push(0,-1.28,3.2).tip(.62*call);
        d.box(0,-.22,.81,2.34,.78,2.22,tone(b.beak,157));
        d.box(0,.12,.91,2.42,.23,2.21,INK);
        d.pop();
    }

    private static void tail(FairPaint d,Coat b,int ward,int j,double t,double tuck,double preen){
        boolean fan=ward==1 || ward==3;
        double lift=fan?(ward==1?1.22:.86):-.34;
        lift=(lift+.122*sin(t*.13+j)+.18*preen)*(1-tuck)+.24*tuck;
        double width=(fan?1.1:.4)+.19*tuck;
        d.push(0,4.67,-4.22).tip(lift);
        for(int i=-5;i<=5;i++){
            double z=(fan?11.7:10.1)-abs(i)*.28+j*.27;
            d.push(-i*.25,.103*(5-abs(i)),0).yaw(i*.165*width);
            int col=ward==1?b.wing:i%2==0?b.wing:b.back;
            d.box(0,0,-z*.44,1.96,.65,z*.93,col);
            d.box(0,.07,-z*.86,1.86,.83,z*.22,ward==1?b.stripe:b.tip);
            d.box(0,0,-z,1.39,.58,.82,ward==1?b.wing:ward==2?b.stripe:b.tip);
            if(ward==1 && (i+j)%3==0)d.box(.2,.51,-z*.69,.61,.18,.84,b.tip);
            if(ward==3)d.box(0,.38,-z*.61,1.91,.37,1.64,b.stripe);
            d.pop();
        }
        d.pop();
    }

    private static void chest(FairPaint d,Coat b,int ward,int j){
        d.box(0,4.53,-.44,8.01,6.74,11.6,b.chest);
        d.box(0,4.78,-.55,9.22,5.91,9.29,b.back);
        d.box(0,1.57,.23,6.11,2.21,8.41,tone(b.chest,224));
        for(int i=0;i<4;i++){
            d.box(0,.63+.55*i,2.94+i*.92,5.57+i*.41,1.41,2.12,brighten(b.chest,6*i));
        }
        d.box(0,4.68,4.23,7.67,6.18,4.63,b.chest);
        d.box(0,5.44,5.56,6.26,4.91,3.28,b.chest);
        d.box(0,3.78,-5.27,6.44,5.54,5.39,b.back);
        d.box(0,6.36,-1.49,7.69,4.26,8.61,b.back);
        d.box(0,8.64,3.65,7.26,5.03,6.62,b.bib);
        d.box(0,9.34,4.64,6.61,4.81,5.97,b.throat);
        d.box(0,10.89,4.53,5.84,3.94,5.66,b.crown);
        // Scalloped lower outline, three staggered bands on the neck.
        for(int row=0;row<3;row++){
            int c=row==0?b.bib:row==1?b.throat:b.crown;
            for(int k=-5;k<=5;k++){
                double angle=k*.32+.14*(row%2);
                double h=6.63+1.56*row+.79*abs(sin(angle))+.29*((k+j)&1);
                double r=3.86-.27*row+.08*j;
                int value=ward==1 && row==0 && (k+j)%4==0?b.tip:c;
                d.push(sin(angle)*r,h,4.16+r*cos(angle)).yaw(angle).tip(-.31);
                d.box(0,0,0,1.48,1.84,1.05,brighten(value,(k+6)%3*19));
                d.box(.18,-.9,.26,1.02,.71,.78,tone(value,213));
                d.pop();
            }
        }
        for(int s:SIDES){
            d.box(1.87*s,.61,-.15,2.67,1.99,3.39,tone(b.chest,216));
            for(int k=0;k<4;k++){
                d.push(s*(k+1)*.68,1.81+.19*k,5.42-k*.17).tip(-.39);
                d.box(0,0,0,1.3,1.6,.81,k==j?brighten(b.chest,19):b.chest);
                d.pop();
            }
        }
    }

    private static void harness(FairPaint d,Coat b,int ward){
        // The cord winds round the breast and down under the folded wing.
        for(int s:SIDES){
            d.push(0,5.41,4.12);
            for(int i=0;i<=8;i++){
                double a=i*.221;
                double x=s*4.02*sin(a),y=(ward==0?-s*.9:.4)*sin(a)-.31*i;
                double z=3.54*cos(a);
                d.push(x,y,z).yaw(s*a).lean(-s*.32);
                d.box(0,0,0,1.46,1.33,.69,b.trim);
                d.box(0,.31,.2,1.44,.75,.61,b.sash);
                if(ward==3)d.box(0,.9,.43,.82,.53,.57,GOLD);
                if(i==5)d.box(0,0,.4,.74,1.66,.55,GOLD);
                d.pop();
            }
            d.pop();
            if(ward==1){
                d.push(0,5.3,8.06).lean(.42*s);
                d.box(s*1.76,0,0,2.19,1.84,.95,b.sash);
                d.box(s*2.3,0,.34,.78,1.48,.53,b.trim);
                d.box(-.49*s,-2.11,0,1.06,3.97,.71,b.sash);
                d.box(-.49*s,-3.53,.38,1.08,.61,.24,GOLD);
                d.pop();
            }
        }
        d.push(0,5.17,8.11);
        d.box(0,0,0,2.61,2.61,.79,GOLD);
        d.box(0,0,.42,1.94,1.92,.34,ward==1?CANDLE:b.trim);
        if(ward==0){
            d.push(0,0,.64).lean(.75);
            d.box(0,0,0,.42,2.24,.32,GOLD);
            d.box(0,.81,0,1.57,.52,.4,CANDLE);
            d.pop();
        }else if(ward==3){
            d.box(0,.07,.65,.39,1.91,.27,CANDLE);
            d.box(0,.37,.65,1.16,.36,.28,GOLD);
            d.box(0,-.71,.65,1.5,.28,.31,CANDLE);
            d.box(0,.88,.65,.69,.53,.27,GOLD);
        }else{
            for(int i=0;i<3;i++){
                d.push(0,0,.68).lean(i*PI/3);
                d.box(0,0,0,.48,3.34,.34,GOLD);
                d.pop();
            }
            d.box(0,0,.97,1.17,1.16,.4,ward==1?b.sash:CANDLE);
            if(ward==2){
                d.box(0,-2,.05,.57,2.41,.55,b.trim);
                d.box(0,-2.75,.05,1.01,.61,.95,GOLD);
                d.box(0,-3.81,.05,1.18,1.66,.8,b.sash);
            }
        }
        d.pop();
    }

    private static void wing(FairPaint d,Coat b,int ward,int j,int s,double air,double flap,double stretch,double tuck,double flight){
        // Swing out of the body before opening the wrist. At a door the
        // birds briefly pull in both wings to thread the narrow opening.
        double glide=span(flight,8,10,15,21)+span(flight,74,78,85,87);
        double power=air*(1-.86*glide);
        double reach=(1-air)*stretch+power;
        double bend=power*(.33+1.1*flap)+(1-air)*stretch;
        d.push(s*3.99,6.49,1.24).lean(s*(.09+bend*.62)).yaw(-s*reach*1.39);
        d.push(0,0,0).tip(-.47*(1-reach)+.49*reach+.28*bend);
        d.box(s*.25,0,-2.43,2.68,4.51,6.14,b.wing);
        d.box(s*.36,-.48,-4.69,2.13,4.83,5.51,b.wing);
        d.box(s*.75,.73,-.44,1.68,3.21,2.96,brighten(b.wing,22));
        for(int k=0;k<5;k++){
            int paint=ward==1 && (k+j)%4==1?b.tip:brighten(b.wing,((k+j)%3)*14);
            d.push(1.48*s,.71-k*.64,-1.11-k*.92).tip(.29);
            d.box(0,0,0,.84,1.73,2.61,paint);
            d.box(.14*s,1.24,-.05,.52,1.32,2.31,k%2==0?b.wing:brighten(b.wing,36));
            d.box(.09*s,-.21,-1.22,.59,.92,1.21,b.stripe);
            d.pop();
        }
        d.push(.41*s,-.31,-4.6).tip(.14+power*(.31-.46*flap)).yaw(.21*s*power);
        for(int i=0;i<6;i++){
            double h=8.99-.78*i+power*3.41;
            d.push(.48*s-.13*s*i,1.44-.56*i,-.31).tip((2-i)*(.061+.116*reach));
            int color=i%2==0?b.wing:tone(b.wing,208);
            d.box(0,0,-h*.49,1.34,.95,h,color);
            d.box(.12*s,0,-h*.42,1.48,1.03,h*.146,b.stripe);
            if(ward==3)d.box(.1*s,0,-h*.74,1.55,.99,h*.185,b.stripe);
            d.box(0,0,-h,1.08,.73,1.22,ward==1?b.stripe:b.tip);
            d.box(.67*s,0,-h*.8,.15,.32,h*.4,tone(color,189));
            d.pop();
        }
        d.pop();
        d.pop();
        d.pop();
    }
}
