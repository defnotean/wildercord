package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** Each step of the expedition is personal, including the half filled
 * cylinders. The wind and the gold ray are common to all observers. */
public final class RainLog {
    private RainLog(){}
    public static final int MAP=1,NORTH=2,FEED=4,GLASS=8,DIVER=16,CLOUD=32,MASTER=64,
        LANDED=128,HAT=256,BLOOM=512,ASKED=1024,HOME=2048,RETURN=4096,CAN=8192;
    private static final int LEFT=14,RIGHT=17,JARS=31<<14;
    public static final int WEST=1<<19,EAST=1<<20,BOTH=WEST|EAST;
    static final int SILVER=1<<21,GOLD=1<<22,CREW=1<<23;
    // The time benefits only enlarge the good arc. A catch seen on the
    // screen is always good without predicting a multiplayer round trip.
    public static final int WIDE=1<<24,SHIMMER=1<<25;
    public static final int PERIOD=152;

    /** Azimuth from the east axis, seen from above. Min marked the
     * kitchen in the southeast, where the little cloud hangs. */
    public static double wind(double tick){
        return PI*.25+(tick%PERIOD-PERIOD*.5)*2*PI/PERIOD;
    }
    public static boolean fairWind(int bits,double tick){
        return abs(wind(tick)-PI*.25)<=PI*((bits&WIDE)!=0?.359:.216);
    }
    static int point(int book,long tick){
        if((book&(MAP|NORTH))!=MAP)return book;
        for(int i=0;i<6;i++)if(fairWind(book,tick-i))return book|NORTH;
        return book;
    }

    /** The keeper measures from the centre of the fish, not its wings.
     * The two inshore stones have a little overlap with the central one. */
    public static double gold(double tick){return 8.4*sin(-.032*tick+2.313);}
    public static boolean lit(int book,int x,double tick){
        if((book&GLASS)!=0)return false;
        double u=gold(tick);
        boolean grace=(book&SHIMMER)!=0;
        if((book&BOTH)==BOTH)return x==0 && abs(u)<(grace?5.617:3.849);
        if(x<0)return (book&WEST)==0 && u< (grace?-.387:-2.187);
        return x>0 && (book&EAST)==0 && u>(grace?.387:2.187);
    }
    static int ring(int book,int x,long tick){
        if((book&FEED)==0)return book;
        for(int i=0;i<6;i++)if(lit(book,x,tick-i))return book|(x<0?WEST:x>0?EAST:GLASS);
        return book;
    }
    public static int blue(int state){return (state>>>LEFT)&7;}
    public static int red(int state){return (state>>>RIGHT)&3;}
    /** Tap an outside valve to fill an empty vessel or empty a full
     * one. Hold crouch while tapping to pour as much as will fit.
     * The middle vent keeps the extra measure for the bell garden. */
    static int pump(int state,int side,boolean pour){
        if((state&(DIVER|CLOUD))!=DIVER || side< -1 || side>1)return state;
        int a=blue(state),b=red(state);
        if(side==0)return a==4?state|CLOUD:state;
        if(!pour){
            if(side<0)a=a==0?5:0;
            else b=b==0?3:0;
        }else{
            int flow=side<0?min(a,3-b):-min(b,5-a);
            a-=flow;b+=flow;
        }
        return (state&~JARS)|(a<<LEFT)|(b<<RIGHT);
    }
    public static String pressure(int state){
        return "Blue "+blue(state)+"/5    ·    Red "+red(state)+"/3";
    }
    static String hint(int state){
        int a=blue(state),b=red(state);
        if(a==4)return "Four in the blue one. Open the brass wheel.";
        if(a==0 && b<3)return "Open the blue wheel to fill it.";
        if(b==3)return "Open the red wheel to empty it.";
        return "Crouch and turn the blue wheel to pour into the red one.";
    }
    static int choose(int book,boolean come){
        if((book&(BLOOM|ASKED))!=BLOOM)return book;
        return book|ASKED|(come?HOME:0);
    }
    static int docking(int book,int count,boolean inbound){
        if((book&MASTER)==0)return book;
        if(inbound)return (book&ASKED)!=0?book|RETURN:book;
        return book|LANDED|(count>=3?SILVER:0)|(count>=5?GOLD:0);
    }
}
