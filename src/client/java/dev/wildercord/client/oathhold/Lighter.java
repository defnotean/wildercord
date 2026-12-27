package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;


/** Lighters shuttle between the loading hooks and the waiting ships.
 * Their namesakes' figureheads identify them even at dawn. */
final class Lighter {
    private Lighter(){}
    private static double ease(double v){
        double p=min(1,max(0,v));
        return p*p*(3-2*p);
    }
    static double drift(Manifest a,double t,double age){
        // Stop under the load, take its weight, then pull away.
        double n=a.boat(t);
        if(age>=52 || age<0)return n;
        double u=a.boat(t-age);
        return u*(1-ease(age/12))+n*ease((age-28)/24);
    }
    static void lift(FairPaint d,Manifest a,double t,int detail,int orders,long wake){
        boolean sent=a.sent(orders),paid=a.paid(orders);
        double age=PilotBook.passed(a,wake,t);
        if(age<0)age=0;
        double x=drift(a,t,age);
        double wave=t*.089+a.ordinal()*1.927;
        double y=.042+.071*cos(wave),rock=.023*sin(wave*.868);
        double fall=sent?ease(age/20.):0,pickup=sent?ease((age-23)/16.):0;
        double land=1.174+y;
        double hook=6.176+.187*sin(wave*.47);
        double h=hook+(land-hook)*fall;
        double z=12;
        double line=h+pickup*(5.47-h),sway=.236*sin(wave*.214)*(1-fall+pickup);
        double rope=(age>=21 && sent)?x*(1-pickup):sway;
        d.push(x,y,z).tip(rock);
        boat(d,a,t,detail,paid);
        if(sent && age>=20)parcel(d,a,1.174,detail);
        d.pop();
        if(!sent || age<20){
            d.push(sway,h,z).tip(.039*sin(.411*wave)*(1-fall));
            parcel(d,a,0,detail);d.pop();
        }
        d.push(rope,line,z);
        for(int s:SIDE){
            rod(d,GOLD,.046,s*.368,2.486,0,s*.316,10-line,0);
            d.box(.731*s,1.635,0,.163,.196,1.883,RUSSET);
            for(int j:SIDE){
                rod(d,OXIDE,.049,s*.732,1.563,j*.788,s*.351,2.426,0);
                if(!sent || age<22)rod(d,BRASS,.044,.741*s,.074,.791*j,s*.743,1.713,.795*j);
            }
        }
        d.box(0,1.664,0,1.518,.16,.191,GOLD);
        d.box(0,2.429,0,.87,.442,.459,STEEL);
        d.box(0,2.387,-.22,.346,.249,.182,CANDLE);
        d.pop();
        if(detail>0){
            for(int j=0;j<10;j++){
                double u=(t*.0119+j*.471)%1;
                int s=j%2==0?1:-1;
                d.box(x-3.47+(.42+j%4)*1.715+.23*u,y*.74+.137,z+s*(1.46+.484*u),
                    .463*(1-u)+.031,.022,.11*(1-u),SILK);
            }
        }
    }
    private static void boat(FairPaint d,Manifest a,double t,int detail,boolean paid){
        int ink=tone(a.paint,115);
        for(int i=-5;i<=5;i++){
            double z=.947+.371*cos(.404*i)-.077*abs(i);
            double h=.834+.011*i*i;
            int p=i+5;
            d.box(i*.672,.286,0,.681,h+.623,2*z,ink);
            d.box(i*.672,.482+h*.46,0,.682,.217,2*z+.09,a.paint);
            d.box(i*.672,.761+h*.377,0,.691,.123,2*z+.117,RUSSET);
            for(int k:SIDE){
                d.box(i*.672,.311+h*.52,z*k,.721,.083,.09,a.edge);
                d.box(i*.672,.749+h*.48,z*k,.72,.144,.16,paid?GOLD:a.paint);
                if(detail>0 && p%2==0){
                    d.box(i*.672,.516+h*.589,(z+.06)*k,.186,.226,.071,GOLD);
                    d.box(i*.672,.53+h*.594,(z+.107)*k,.11,.127,.082,ink);
                }
            }
        }
        for(int s:SIDE){
            rod(d,OXIDE,.118,s*3.229,.155,0,s*3.887,1.64,0);
            d.box(3.481*s,1.339,0,.587,.238,1.012,a.edge);
            // Bow and stern sweep upward. A scull pivots in each lock.
            double v=t*.096+.793*a.ordinal();
            d.push(-1.626,1.384,s*1.226).yaw(.454*sin(v)).tip(.37*s+.094*s*cos(v));
            rod(d,COPPER,.049,0,0,-s*.691,0,0,3.788*s);
            d.box(0,0,3.564*s,.332,.118,.961,DARK);
            d.box(0,0,3.221*s,.362,.136,.108,a.edge);
            d.pop();
            if(detail>0){
                rod(d,BRASS,.033,-3.232,1.519,s*.38,-2.982,3.184,s*.073);
                rod(d,BRASS,.038,-2.982,3.196,s*.073,-.863,1.259,s*1.38);
            }
        }
        d.box(-2.982,2.477,0,.116,2.759,.134,OXIDE);
        d.box(-2.982,3.9,0,.183,.272,.217,GOLD);
        d.box(-2.982,3.586,0,.214,.227,.235,CANDLE);
        for(int i=0;i<6;i++){
            double f=i/5.;
            d.box(-3.084-.243*i,3.313-.094*f,.186*f*sin(.131*t-.78*i),.25,.597-.277*f,.121,
                i==0 || i==5?a.edge:a.paint);
        }
        d.push(3.356,1.513,0).yaw(PI/2);
        prow(d,a,detail,t);
        d.pop();
        if(detail>0)pilot(d,t,a);
        d.box(0,1.12,0,2.074,.104,2.037,paid?GOLD:OXIDE);
        if(a.green(t))for(int s:SIDE)d.box(.998*s,1.169,0,.115,.124,2.09,CANDLE);
    }
    private static void pilot(FairPaint d,double t,Manifest a){
        double v=t*.096+.793*a.ordinal();
        double reach=.337*sin(v);
        int skin=switch(a){
            case HART,SALT->0x91563b;case SCHOOL,TENDER->0xffbc8b;
            case CROWN->0xdf9270;default->0x66392c;
        };
        d.push(-1.561,1.156,0).yaw(PI/2).tip(-.3*sin(v));
        d.box(0,.38,0,.568,.749,.438,a.paint);
        d.box(0,.753,0,.596,.106,.464,a.edge);
        d.box(0,1.031,0,.452,.46,.468,skin);
        d.box(0,1.231,0,.634,.103,.622,RUSSET);
        d.box(0,1.323,0,.487,.157,.475,GOLD);
        d.box(0,1.381,0,.299,.116,.29,a.paint);
        for(int s:SIDE){
            d.box(.105*s,1.073,.241,.051,.081,.032,STEEL);
            rod(d,a.paint,.093,s*.259,.646,0,s*.378,.384,.149);
            rod(d,skin,.069,s*.378,.384,.149,s*.519,.319,-reach);
            d.box(.51*s,.313,-reach,.144,.144,.176,skin);
        }
        d.pop();
    }
    static void prow(FairPaint d,Manifest a,int detail,double t){
        int c=a.paint,g=a.edge;
        d.box(0,.032,0,.651,.328,.68,OXIDE);
        switch(a){
            case KITE->{
                d.box(0,.549,.081,.536,.867,.402,c);
                d.box(0,1.012,.321,.762,.509,.633,c);
                d.box(0,.976,.735,.456,.222,.349,g);
                for(int j:SIDE){
                    d.box(j*.351,1.052,.421,.103,.139,.131,CANDLE);
                    for(int k=0;k<4;k++)plume(d,k==3?g:c,GOLD,.152*j,.768-k*.142,.079,j*(.912-k*.043),
                        1.419-k*.301,-.347,.269,j*.29,detail==2);
                }
            }
            case HART->{
                d.box(0,.638,.14,.466,.88,.391,g);
                d.box(0,1.028,.361,.558,.421,.64,g);
                d.box(0,.969,.749,.279,.262,.244,DARK);
                for(int j:SIDE){
                    d.box(.271*j,1.104,.436,.062,.091,.127,STEEL);
                    rod(d,GOLD,.067,.234*j,1.133,.21,.559*j,1.946,-.183);
                    rod(d,GOLD,.041,.407*j,1.616,.012,.797*j,1.767,.124);
                    rod(d,CANDLE,.038,.379*j,1.477,.022,.369*j,1.808,.226);
                }
            }
            case SCHOOL->{
                d.push(0,.869,0).lean(.785);
                d.box(0,0,0,.973,.973,.288,c);
                d.box(0,0,.14,.659,.659,.321,g);
                d.box(0,0,.307,.361,.361,.177,INDIGO);
                d.box(0,0,.404,.156,.156,.041,SNOWCAP);
                d.pop();
                for(int j:SIDE)rod(d,GOLD,.048,j*.781,.887,.176,0,1.731,.241);
            }
            case CROWN->{
                d.box(0,.482,0,1.124,.61,.32,GOLD);
                for(int i=-1;i<=1;i++){
                    double h=i==0?1.397:1.103;
                    rod(d,GOLD,.142,i*.42,.653,0,i*.619,h,0);
                    d.box(i*.619,h,.162,.281,.302,.221,c);
                }
                d.box(0,.668,.182,.428,.329,.223,c);
            }
            case BELLHOUSE->{
                d.push(0,.338,0).lean(.112*sin(t*.113));
                turn(d,10,GOLD,0,.586,.192,.481,.387,.36,.847,.231,.932,0);
                rim(d,.013,.564,.181,.061,c,10);
                d.box(0,-.091,0,.286,.318,.338,BRASS);
                d.box(0,1.061,0,.265,.302,.245,g);d.pop();
            }
            case SALT->{
                for(int i=-1;i<=1;i++)plume(d,i!=0?c:g,GOLD,i*.196,.061,0,i*.554+sin(.147*t+i)*.061,
                    i==0?1.537:1.043,.248,.677,.155,true);
                d.box(0,.359,0,.887,.283,.783,OXIDE);
                d.box(0,.251,0,.891,.137,.801,GOLD);
            }
            case TENDER->{
                d.box(0,.645,0,.694,.706,.621,STEEL);
                d.box(0,.406,0,.733,.169,.658,g);
                d.box(0,.578,.436,.386,.292,.393,SILK);
                d.box(0,.686,.644,.186,.137,.091,LEAD);
                for(int j:SIDE){
                    d.box(.391*j,.843,0,.217,.557,.326,DARK);
                    d.box(.156*j,.798,.328,.106,.116,.067,HONEY);
                }
            }
        }
    }

    static void parcel(FairPaint d,Manifest a,double y,int detail){
        d.push(0,y,0);
        int c=a.paint,g=a.edge;
        d.box(0,.081,0,1.774,.147,1.801,OXIDE);
        d.box(0,.396,0,1.506,.561,1.468,RUSSET);
        for(int s:SIDE){
            d.box(0,.539,.758*s,1.593,.273,.096,c);
            d.box(.798*s,.531,0,.081,.273,1.581,c);
            for(int j:SIDE)d.box(.741*s,.478,j*.779,.137,.846,.116,GOLD);
        }
        switch(a){
            case KITE->{
                for(int i=-2;i<=2;i++){
                    double x=i*.246;
                    d.box(x,.951,i%2*.127,.199,.697,.456,i%2==0?g:SILK);
                    d.box(x,1.319,i%2*.127,.109,.18,.119,OXIDE);
                }
                d.box(0,1,0,1.271,.16,.774,c);
            }
            case HART->{
                for(int i:SIDE)for(int k:SIDE){
                    oval(d,k==i?g:c,i*.342,.912,k*.324,.369,.358,.362,detail<1?5:8);
                    d.box(i*.342,1.281,k*.324,.23,.157,.241,COPPER);
                }
            }
            case SCHOOL->{
                for(int i=-1;i<=1;i++){
                    d.push(i*.406,.928,0).tip(PI/2);
                    turn(d,7,SILK,-.592,0,-.592,.239,.61,.239,.61,0);
                    rim(d,0,.249,.108,.042,c,7);
                    d.pop();
                }
            }
            case CROWN->{
                for(int j=-1;j<=1;j++){
                    oval(d,j==0?SILK:g,.41*j,.863,.217*j,.342,.317,.387,7);
                    d.box(.41*j,1.229,.217*j,.348,.182,.357,OXIDE);
                }
            }
            case BELLHOUSE->{
                d.box(0,.939,0,1.291,.484,1.22,g);
                for(int i:SIDE)d.box(i*.377,.943,0,.169,.534,1.261,c);
                if(detail>0)for(int i=-1;i<=1;i++)d.box(i*.294,1.162,.075,.175,.257,1.093,HONEY);
            }
            case SALT->{
                for(int i:SIDE){
                    rod(d,OXIDE,.069,i*.366,.61,0,i*.288,1.31,0);
                    for(int j:SIDE)d.box(i*.364,1.283+j*.122,.121*j,.581,.37,.554,j==i?MOSS:0x9ad62e);
                }
            }
            case TENDER->{
                for(int i=0;i<=3;i++)d.box(0,.717+.144*i,.027*i,1.403-.042*i,.161,1.16,
                    i%2==0?c:SILK);
                d.box(0,1.14,0,.24,.218,1.399,g);
            }
        }
        d.pop();
    }
}
