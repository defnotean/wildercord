package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static dev.wildercord.world.sites.oathhold.RainLog.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** A brass wind rose, the reflection of Osa's ray and a pair of
 * pressure glasses. All references are to the actual control blocks. */
final class RainSigns {
    private RainSigns(){}
    private static final int TEAL=0x1e7e83, DEEP=0x162941, FILM=0xb7f6ff, DROP=0x2fcbfb,
        VANE=0xfb3821, SILK=0xffebbe, BRICK=0xb6272c, LEAF=0x83c324;
    static void draw(FairDay fair,FairPaint d,double t,int book){
        switch(fair){
            case SHELL->compass(d,t,book);
            case REEF->echo(d,t,book);
            case BELL->measure(d,t,book);
            case KOI->cargo(d,t,book);
            default->{}
        }
    }
    static void compass(FairPaint d,double time,int book){
        d.push(9,14.038,2);
        boolean set=(book&NORTH)!=0;
        double angle=set?PI*.25:wind(time);
        double span=PI*((book&WIDE)!=0?.359:.216);
        boolean lit=set || fairWind(book,time);
        rim(d,0,2.219,.133,.052,OXIDE,56);
        rim(d,.03,2.101,.086,.039,COPPER,56);
        rim(d,.056,1.939,.061,.048,TEAL,56);
        rim(d,.071,1.582,.049,.052,GOLD,48);
        for(int i=0;i<48;i++){
            boolean card=i%12==0;
            d.push(0,0,0).yaw(i*PI/24);
            d.box(1.716,.106,0,card?.691:.23,.051,.041,card?CANDLE:OXIDE);
            if(i%6==0){
                d.push(1.021,.109,0).scale(card?.84:.529,.38,.631);
                d.box(0,0,0,1.241,.129,.072,GOLD);
                for(int s:new int[]{-1,1}){
                    d.push(-.132,.026,s*.142).yaw(s*.391);
                    d.box(0,0,0,.798,.099,.076,s<0?TEAL:OXIDE);
                    d.pop();
                }
                d.pop();
            }
            d.pop();
        }
        for(int i=-18;i<=18;i++){
            double a=PI*.25+i*span/18.;
            d.push(0,0,0).yaw(-a);
            d.box(2.029,.151,0,.342,.127,.148,lit?CANDLE:GOLD);
            d.box(2.325,.105,0,.086,.14,.151,lit?FILM:COPPER);
            if(abs(i)==18){
                d.box(2.048,.317,0,.211,.398,.199,OXIDE);
                d.box(2.048,.562,0,.196,.162,.192,GOLD);
            }
            d.pop();
        }
        d.push(0,1.022,0).yaw(-angle);
        turn(d,14,OXIDE,0,.298,.172,.294,.311,.123,.323,0);
        oval(d,lit?FILM:GOLD,0,.37,0,.122,.128,.127,9);
        d.box(-.783,.089,0,1.772,.079,.139,TEAL);
        d.box(.853,.088,0,1.741,.082,.144,BRICK);
        for(int i=0;i<6;i++)d.box(1.469+i*.128,.088,0,.141,.125,.808-i*.126,VANE);
        for(int s:new int[]{-1,1}){
            d.push(-1.327,.139,s*.132).yaw(.471*s);
            d.box(0,0,0,.807,.088,.216,SILK);
            d.pop();
        }
        d.pop();
        // Min's kitchen window is the fixed bearing, not a floating label.
        d.push(1.889,.124,1.889).yaw(-PI/4);
        d.box(0,.352,0,.724,.718,.917,SILK);
        for(int s:new int[]{-1,1}){
            d.box(.347*s,.315,.435,.069,.743,.113,OXIDE);
            d.box(.347*s,.315,-.435,.069,.743,.113,OXIDE);
            d.push(0,.794,.281*s).tip(s*.632);
            d.box(0,0,0,.991,.127,.764,BRICK);
            d.box(0,.066,0,.963,.037,.743,VANE);
            d.pop();
            for(int j=0;j<5;j++){
                d.box(.352*s,.718+j*.055,0,.066,.067,.774-j*.136,SILK);
            }
            for(int k:new int[]{-1,1}){
                d.box(.37*s,.408,.18*k,.046,.347,.286,OXIDE);
                d.box(.39*s,.408,.18*k,.029,.262,.209,lit?CANDLE:TEAL);
                d.box(.412*s,.401,.18*k,.021,.039,.222,OXIDE);
            }
            d.box(.391*s,.207,0,.132,.071,.705,GOLD);
            d.box(0,.301,.469*s,.312,.596,.047,TEAL);
            d.box(-.07,.263,.508*s,.061,.06,.06,GOLD);
        }
        d.box(0,1.052,0,1.022,.095,.119,BRICK);
        d.box(0,.973,.303,.186,.546,.209,OXIDE);
        d.box(0,1.234,.303,.263,.126,.252,COPPER);
        if(lit)for(int j=0;j<5;j++){
            double u=(time*.019+.2*j)%1;
            d.box(-.026+u*u*.38,1.306+.749*u,.303+u*.331,.11+.118*u,.131,.136,FILM);
        }
        d.pop();
        d.pop();
    }

    private static void echo(FairPaint d,double t,int book){
        if((book&FEED)==0)return;
        double x=gold(t);
        // The ray's belly is above the glass ceiling. Follow a smaller
        // caustic in the dry gallery so you need not switch views to aim.
        for(int s=-1;s<=1;s++){
            boolean on=lit(book,s,t);
            boolean played=(book&(s==0?GLASS:s<0?WEST:EAST))!=0;
            int colour=played?DROP:on?GOLD:TEAL;
            for(int k=0;k<=(s==0?0:1);k++){
                d.push(s*(3+3*k),25.018,0);
                rim(d,.014,.406,.051,.039,colour,16);
                rim(d,.068,.269,.046,.031,colour,15);
                oval(d,played || on?CANDLE:DEEP,0,.083,0,.162,.077,.162,9);
                if(on){
                    for(int j=0;j<9;j++){
                        double a=j*2.39996+t*.075,u=(t*.039+j*.388)%1;
                        d.box(.313*sin(a),.079+u*.723,.313*cos(a),.057,.151,.055,j%2==0?CANDLE:GOLD);
                    }
                }
                d.pop();
            }
        }
        d.push(x,24.126,1.931).yaw(cos(-.032*t+2.313)<0?PI*.5:-PI*.5).scale(.18);
        SunReef.ray(d,t*1.3+25,true,false);
        d.pop();
        for(int i=0;i<24;i++){
            double a=2.399*i+t*.093,u=(i*.173+t*.023)%1;
            d.box(x+.64*sin(a),24.263+u*1.731,1.927+.333*cos(a),.068,.127,.073,i%2==0?CANDLE:GOLD);
        }
    }
    private static void measure(FairPaint d,double t,int book){
        for(int s:new int[]{-1,1}){
            int total=s<0?5:3,value=s<0?blue(book):red(book);
            d.push(2.523*s,9.26,-7.084);
            int colour=s<0?DROP:VANE;
            d.box(0,1.718,0,.773,3.41,.173,DEEP);
            for(int j:new int[]{-1,1})d.box(.397*j,1.718,.083,.107,3.501,.195,COPPER);
            double h=3.31/total;
            for(int j=0;j<total;j++){
                double y=.047+(j+.5)*h;
                d.box(0,y,.158,.692,h-.068,.141,j<value?colour:s<0?0x1c496f:0x642836);
                d.box(-.149,y,.24,.102,h-.128,.039,j<value?SILK:0x826659);
                if(j<value){
                    double u=(t*.041+.33*j)%1;
                    d.box(.117+.084*sin(5*j+u*7),y+h*(.58*u-.29),.263,.077,.069,.047,CANDLE);
                }
            }
            for(int j:new int[]{0,1})d.box(0,j*3.424,.062,.971,.166,.344,GOLD);
            if(s<0){
                d.push(.547,.063+4*h,.106).lean(PI*.25);
                d.box(0,0,0,.306,.306,.163,value==4?CANDLE:GOLD);
                d.pop();
            }
            d.pop();
        }
        if(blue(book)!=4)return;
        for(int i=0;i<13;i++){
            double u=(t*.012+2.399*i)%1,a=2.77*i;
            double q=sin(u*PI)*.329;
            d.box(.617*cos(a)+u*u,11.187+1.461*u+.34*sin(a),-6.791,.12+q,.18+q,.17+q,i%3==0?FILM:SILK);
        }
    }
    private static void cargo(FairPaint d,double t,int book){
        if((book&RETURN)==0 || (book&HOME)!=0){
            d.push(4,21,.05);
            LaneStock.basket(d);
            LaneStock.apples(d,BRICK);
            d.pop();
        }
        if((book&MASTER)==0)return;
        d.push(10,21.047,-3);
        rim(d,.017,.388,.068,.041,GOLD,16);
        d.pop();
        if((book&RETURN)!=0 && (book&HOME)==0){
            d.push(4,21.009,0);
            cutting(d,t);
            d.pop();
        }
    }
    static void cutting(FairPaint d,double t){
        turn(d,10,BRICK,0,.264,.482,.352,.566,.361,.613,.402,.62,0);
        rim(d,.54,.379,.068,.027,GOLD,10);
        d.push(0,.54,0).lean(.043*sin(t*.064));
        bend(d,OXIDE,.078,0,0,0,.093,.492,0,-.051,1.248,0);
        for(int j=0;j<5;j++){
            d.push(.046,.313+.205*j,0).yaw(j*2.3996).lean(.487);
            oval(d,j%2==0?LEAF:0x39852c,.24,0,0,.291,.059,.149,7);
            d.pop();
        }
        oval(d,0xad3091,.153,.68,.104,.131,.187,.142,8);
        d.pop();
    }
}
