package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

/** The two lines meet the copper spars of the houses. The front
 * one can haul a parcel along a sagging rope, then lower it. The
 * second carries washing in the crosswind coming off the canal. */
final class WashLines {
    private WashLines(){}
    private static final int FLAX=0xbd7953, RATTAN=0xd99452, BARK=0x5b3131;
    static void show(FairPaint d,WashLane a,double t,int detail,CatInTheBasket pet,int trust){
        double phase=t*.093+a.id()*13.27;
        for(int h:SIDE){
            boolean carriage=h==1 && (a.cat() || a.index()%3==1);
            double wind=sin(phase+h)*.091;
            double z=4*h;
            double fall=carriage?.371:.42+.047*(a.motif()%5);
            d.push(0,0,z);
            int n=detail==2?12:6;
            for(int j=0;j<n;j++){
                double x=5.61*j/n-2.805,u=x+5.61/n;
                rod(d,OXIDE,.068,x,top(x,fall),0,u,top(u,fall),0);
            }
            if(detail>0)for(int s:SIDE){
                d.push(s*2.5,6.38,0).tip(PI/2);
                turn(d,9,BRASS,-.107,.173,-.073,.22,.079,.22,.134,.159);
                d.box(0,.135,0,.119,.051,.118,DARK);
                d.pop();
            }
            if(carriage)basket(d,a,t,detail,pet,trust);
            else{
                boolean banners=a.index()%3==0 && h>0;
                int nCloth=banners?7:a.craft()==WashLane.Craft.RUG?3:5;
                for(int i=0;i<nCloth;i++){
                    int key=floorMod(i*7+a.id()+3*h,13);
                    double stride=4.64/nCloth,x=(i-(nCloth-1)*.5)*stride;
                    int color=i%2==1?(key%3==0?SILK:a.contrast()):a.primary();
                    double height=banners?(i%2==0?.728:.532):.799+.13*(key%4)+(nCloth==3?.371:0);
                    double w=stride*(banners?.76:nCloth==3?.87:.731);
                    d.push(x,top(x,fall)-.036,0).lean(x*fall*.213)
                        .tip(wind+.174*sin(phase*.811+x*1.32)+.078*cos(t*.119+i))
                        .yaw(.182*sin(phase*.821+x));
                    if(detail>0)for(int s:SIDE)d.box(s*w*.282,.018,.021,.055,.208,.091,BRASS);
                    if(banners || key==2 || key==10){
                        pennon(d,color,w,height,key,detail);
                    }else if(nCloth==3 || key==1 || key==8){
                        carpet(d,color,w,height,key,phase,detail);
                    }else if(key==4 || key==7 || key==3){
                        for(int s:SIDE){
                            d.push(s*w*.222,-.18,0).lean(s*.092).tip(.116*sin(phase+s));
                            d.box(0,-height*.376,0,w*.417,height*.798,.087,color);
                            d.box(0,-height*.728,.066,w*.438,.153,.19,SILK);
                            d.pop();
                        }
                        d.box(0,-.116,0,w,.267,.086,tone(color,194));
                    }else shirt(d,color,w,height,phase,key,detail);
                    d.pop();
                }
            }
            d.pop();
        }
    }
    static double top(double x,double sag){return 6.468-(1-x*x/7.85)*sag;}
    private static void shirt(FairPaint d,int c,double w,double h,double p,int key,int k){
        int trim=key%2==0?CANDLE:SILK;
        d.box(0,-h*.516,0,w*.871,h*.917,.115,c);
        d.box(0,-h*.926,0,w*.884,.069,.124,trim);
        d.box(0,-.108,0,w*.509,.148,.161,tone(c,176));
        for(int s:SIDE){
            d.push(s*w*.391,-.043,0).lean(s*.583).tip(.166*cos(p));
            double b=h*(key%2==0?.369:.566);
            d.box(0,-b*.467,0,w*.372,b,.099,c);
            d.box(0,-b*.878,0,w*.395,.084,.112,trim);
            d.pop();
            if(k==2)for(int a:SIDE)rod(d,trim,.036,s*w*.23,-.06,a*.094,0,-.273,a*.081);
        }
        if(k>0)for(int j=0;j<3;j++)d.box(0,-.307-j*h*.158,0,.061,.061,.156,BRASS);
    }
    private static void pennon(FairPaint d,int c,double w,double h,int key,int k){
        d.box(0,-h*.246,0,w,h*.52,.065,c);
        for(int i=0;i<4;i++)
            d.box(0,-h*(.55+i*.12),0,w*(.816-.169*i),h*.137,.065,c);
        if(k>0){
            d.push(0,-h*.399,0).lean(PI/4);
            d.box(0,0,0,w*.4,w*.4,.082,GOLD);
            d.box(0,0,0,w*.221,w*.221,.091,key%2==0?PEACOCK:CLARET);
            d.pop();
        }
    }
    private static void carpet(FairPaint d,int c,double w,double h,int key,double p,int k){
        int trim=key%2==0?HONEY:SILK;
        int n=k==2?7:3;
        for(int i=0;i<n;i++){
            double g=(i+.5)/n,v=g*g;
            d.push(0,-h*g,.112*v*cos(g*PI+.57*p)).tip(v*.13*sin(.57*p+g*PI));
            d.box(0,0,0,w,h/n+.012,.07,i==n-1?tone(c,121):c);
            if(k>0){
                for(int s:SIDE)d.box(s*w*.442,0,0,.046,h/n+.013,.081,trim);
                if(i<1 || i>=n-1)d.box(0,0,0,w*.94,.047,.089,trim);
                else if(i==n/2){
                    d.push(0,0,0).lean(PI*.25);
                    d.box(0,0,0,w*.418,w*.418,.123,trim);
                    d.box(0,0,0,w*.304,w*.304,.139,tone(c,104));
                    d.box(0,0,0,w*.144,w*.144,.151,GOLD);
                    d.pop();
                }
            }
            d.pop();
        }
        if(k==2)for(int i=-3;i<=3;i++)d.box(i*w/8,-h-.066,.112*cos(PI+.57*p),.086,.176,.047,trim);
    }
    private static void basket(FairPaint d,WashLane a,double t,int detail,CatInTheBasket pet,int trust){
        var cat=CatInTheBasket.at(a.district().ordinal());
        boolean live=a.cat() && pet!=cat;
        var pos=cat.ride(t+(a.cat()?0:a.id()*13.317));
        double x=pos.along(),y=live?pos.lift():pos.lift()+1.172*pos.rest();
        double top=top(x,.371);
        d.push(x,top,0);
        d.push(0,0,0).lean(-x*1.211).tip(PI/2);
        turn(d,detail>0?9:5,BRASS,-.157,.121,-.063,.162,.08,.162,.139,.101);
        d.box(0,.155,0,.132,.048,.097,DARK);
        d.pop();
        d.pop();
        double sway=pos.swing();
        d.push(x,y,0).lean(sway*.57).tip(sway*.269);
        for(int s:SIDE){
            if(detail==2)for(int q:SIDE)
                rod(d,FLAX,.033,.46*s,.203,.278*q,sway*(top-y)*.55,top-y,.021*q);
            else rod(d,FLAX,.047,.461*s,.233,0,sway*(top-y)*.55,top-y,.017);
        }
        d.box(0,.024,0,.82,.124,.591,BARK);
        for(int i=0;i<4;i++){
            double w=.868+i*.043;
            d.box(0,.088+i*.063,0,w,.074,w*.763,i%2==0?RUSSET:RATTAN);
        }
        if(detail>0)for(int j:SIDE){
            for(int i=-3;i<=3;i++)
                rod(d,FLAX,.034,i*.112,.041,j*.342,i*.141,.301,j*.391);
            d.box(0,.293,.382*j,1.021,.088,.064,GOLD);
        }
        d.box(0,.318,0,.917,.061,.719,a.primary());
        if(live){
            d.push(0,.269,0).yaw(-.329*a.hand()).scale(.91);
            BasketCat.draw(d,cat,t,0,pos.rest(),detail);
            d.pop();
        }else{
            for(int i=0;i<3;i++){
                d.push(0,.38+i*.102,0).yaw((i-1)*.34);
                d.box(0,0,0,.677-.061*i,.11,.421,i==1?SILK:a.contrast());
                d.box(0,0,0,.085,.124,.441,BRASS);
                d.pop();
            }
        }
        d.pop();
        if(a.cat()){
            boolean hot=NineLives.meal(trust,cat) && cat.low((long)t);
            boolean known=NineLives.knows(trust,cat);
            int tint=hot?CANDLE:known?MOSS:a.primary();
            d.push(a.hand()*3,1.556,0);
            for(int j=0;j<2;j++){
                d.push(0,0,0).yaw(-PI*.5*j*a.hand());
                d.box(0,0,.524,1.013,.439,.089,GOLD);
                d.box(0,0,.563,.943,.363,.068,STEEL);
                d.pop();
            }
            // A paw faces the street. The inscription faces the visitor.
            int pad=hot?CANDLE:known?GOLD:tint;
            d.box(0,-.063,.612,.238,.124,.036,pad);
            d.box(0,.006,.612,.104,.074,.036,pad);
            for(int s:SIDE){
                d.box(.379*s,.012,.612,.074,.046,.041,GOLD);
                d.box(.178*s,.029,.612,.063,.074,.041,pad);
                d.box(.072*s,.097,.612,.066,.074,.041,pad);
            }
            d.push(0,.462,0);
            turn(d,10,BRASS,0,.181,.033,.242,.175,.334,.198,.334,.198,.278);
            turn(d,10,tint,.199,.284,.203,.008);
            for(int i=-1;i<=1;i++)d.box(.153*i,.204,.138,.081,.041,.112,SILK);
            d.box(0,.215,-.037,.16,.049,.148,SILK);
            d.pop();
            d.pop();
            if(hot && detail==2){
                glow(d);
                for(int i=0;i<3;i++){
                    double r=i*PI*2/3+.063*t;
                    glint(d,a.hand()*3+.462*cos(r),2.482+.172*sin(2*r),.468*sin(r),.097,CANDLE);
                }
            }
        }
    }
}
