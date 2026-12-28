package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BootCat;

/** A cream cat with a tabby patch, two different eyes and a brass
 * collar. All four paws follow the stride, except when one washes. */
final class MackerelCat {
    private MackerelCat(){}
    private static final int IVORY=0xfff4df,BIB=0xfffdf0,FUR=0xffdeae,
        DUSK=0xcb885b,EAR=0xff8479,PAD=0x8c4946,
        PATCH=0xac5733,INK=0x1f1423,BRASS=0xffb323;
    static void pet(FairPaint d,BootCat q,double t,int k){
        double rest=q.sit(),wash=q.wash(),sniff=q.sniff(),speed=q.speed();
        double bounce=.032*speed*abs(cos(q.gait())),breath=.007*sin(t*.153);
        double haunch=.353-.17*rest+bounce;
        double front=.382+.022*rest-.092*sniff+bounce+breath;
        double lick=.5+.5*cos(t*.424);
        d.push(0,0,0).yaw(q.yaw());
        // Stepped flank and white bib.
        d.push(0,(haunch+front)*.5,-.016).tip(-atan2(front-haunch,.367));
        d.box(0,-.032,-.028,.269,.232,.512,FUR);
        d.box(0,.016,0,.288,.206,.517,IVORY);
        d.box(0,.117,-.026,.217,.049,.423,BIB);
        d.box(0,.027,-.178,.296,.178,.142,DUSK);
        d.box(0,.118,-.172,.226,.064,.097,PATCH);
        d.box(0,-.046,.197,.298,.204,.163,BIB);
        d.pop();
        for(int side:new int[]{-1,1}){
            foot(d,q,side,true,haunch,0,k);
            foot(d,q,side,false,front,lick,k);
        }
        double sway=.246*cos(t*.136)+.115*speed;
        d.push(0,haunch+.034,-.21).yaw(sway-.699*rest).lean(.074*sin(t*.173));
        double sag=.276*rest+.086*sniff;
        double flick=.112*sin(.152*t)+.029*sin(.344*t);
        d.yaw(PI/2);
        stem(d,FUR,1,7,0,0,0,.072,.126,.091,0,.064,.19,.284-sag*.51,0,.059,
            .203+sway*.19,.474-sag,.036,.058);
        stem(d,DUSK,1,7,.2+sway*.19,.453-sag,.035,.062,
            .186+sway*.157,.588-sag,.081+flick*.307,.057,
            .117,.681-sag,.064+flick,.053);
        stem(d,IVORY,1,7,.123,.67-sag,.064+flick,.053,
            .036,.661-sag,.077+flick,.052,-.003,.619-sag,.105+flick,0);
        d.pop();
        double base=front+.085-.029*wash;
        d.push(0,base,.196-.103*rest);
        d.box(0,0,0,.241,.195,.192,BIB);
        d.box(0,.018,0,.27,.052,.227,CLARET);
        d.box(0,.021,.103,.066,.071,.057,BRASS);
        if(k>0){
            d.push(0,-.011,.111).tip(.18*cos(q.gait())*speed-.317*rest);
            oval(d,BRASS,0,-.047,.022,.042,.045,.035,7);
            d.box(0,-.057,.057,.021,.018,.01,PAD);d.pop();
        }
        d.pop();
        d.push(.052*wash,base+.153-.128*sniff-(.047+.035*lick)*wash,
            .241-.103*rest+.032*sniff+.042*wash);
        d.yaw(.26*sin(t*.083)*(1-speed)+.157*wash).tip(.589*sniff+
            wash*(.382+.316*lick)-.233*rest-.097+.046*sin(t*.127)).lean(.276*wash+.071*cos(t*.176));
        face(d,t,k,max(wash,span(t%109,31,33,35,39)));
        d.pop();d.pop();
    }
    private static void foot(FairPaint d,BootCat q,int s,boolean back,double hip,double lick,int k){
        double phase=q.gait()+s*PI/2+(back?2.592:0);
        double lift=q.speed()*max(0,cos(phase)),sit=q.sit(),z=back?-.173:.176;
        double paw=s>0 && !back?q.wash():0;
        double h=.059+.097*lift+paw*(.284+.081*lick);
        double x=.103*s,step=z+q.speed()*.142*sin(phase)+sit*(back?.146:.019)+paw*.093;
        double v=hip*.571+h*.429,mid=z+(step-z)*.317;
        if(back)mid+=.095;
        else mid-=.054+.097*paw;
        if(back){
            d.box(x,hip-.043,z,.151,.263,.189,FUR);
            if(k>0)d.box(x*1.71,hip+.032,z,.027,.043,.123,DUSK);
        }
        rod(d,back?FUR:IVORY,back?.109:.083,x,hip,z,x,v,mid);
        rod(d,IVORY,.078,x,v,mid,x,h,step);
        d.push(x,h,step+.021).tip(.068*lift-1.094*paw);
        d.box(0,0,0,.101,.069,.123,BIB);
        if(k>0)for(int i=-1;i<=1;i++)
            d.box(i*.029,-.018,.063,.021,.017,.007,FUR);
        d.pop();
    }
    private static void face(FairPaint d,double t,int k,double shut){
        d.box(0,0,0,.371,.253,.279,IVORY);
        d.box(0,.121,-.018,.299,.063,.201,BIB);
        d.box(0,-.069,.017,.341,.146,.273,FUR);
        d.box(0,-.085,.101,.257,.123,.124,BIB);
        d.box(-.114,.099,.033,.149,.077,.228,DUSK);
        for(int s:new int[]{-1,1}){
            d.push(s*.125,.097,-.031).lean(s*(-.165+.063*sin(t*.27+s)));
            int ear=s<0?PATCH:IVORY;
            d.box(0,.062,0,.119,.156,.087,ear);
            d.box(s*.022,.164,-.006,.075,.086,.067,ear);
            d.box(s*.037,.221,-.013,.042,.058,.042,ear);
            d.box(0,.079,.045,.073,.093,.01,EAR);
            d.box(s*.016,.139,.04,.04,.067,.009,EAR);
            d.pop();
            double h=.089-.077*shut;
            d.push(s*.084,.006-.01*shut,.145).lean(s*.116);
            d.box(0,0,0,.077,h,.022,INK);
            if(shut<.88){
                d.box(0,-.004,.012,.063,h*.81,.008,s<0?BRASS:0x21bfc9);
                d.box(-s*.003,0,.02,.033,h*.929,.011,INK);
                d.box(.011,h*.208,.029,.019,h*.241,.013,BIB);
            }
            d.pop();
            d.box(s*.103,-.046,.157,.055,.016,.014,0xffab94);
            d.box(s*.04,-.069,.149,.097,.069,.049,BIB);
            rod(d,PAD,.009,0,-.075,.181,s*.031,-.089,.181);
            if(k>0)for(int j=0;j<3;j++)
                rod(d,IVORY,.006,s*.086,-.084+j*.012,.165,
                    s*(.217+.02*j),-.119+j*.041,.195);
        }
        d.box(0,-.054,.182,.049,.026,.027,EAR);
        d.box(0,-.072,.181,.021,.015,.016,PAD);
    }
}
