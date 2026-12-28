package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Seventeen brass leaves hinged to one pin. Each feather opens on a
 * slightly different beat, as the eccentric turns under the lecterns. */
final class BookPeacock {
    private BookPeacock(){}
    static final int COUNT=17;
    private static final int SKY=0x1d93e8, AZURE=0x2454bd, LAPIS=0x1e348e, BLUEBLACK=0x101c47,
        JADE=0x009f88, SEA=0x12d6ac, DEEP=0x005766, PUPIL=0x0e1029, HONEY=0xff8a1e;
    private static final double[] Y={.455,1.2,2.1,2.373,2.754,3.172,3.571,3.98,4.29,4.60,4.849,5.041,5.231};
    private static final double[] W={.04,.103,.18,.205,.234,.27,.31,.358,.39,.376,.281,.183,0};

    static double open(double t,int i){
        double u=t-floor(t/331)*331;
        int q=abs(i);
        return step(u,25+(8-q)*1.25,79+(8-q)*.69)-step(u,248+q*.49,296+q);
    }
    static double angle(double t,int i){
        double a=open(t,i);
        return i*(.027+.163*a)+.021*sin(t*.13+abs(i)*.293)*a+.012*sin(t*.19);
    }
    private static void winglet(FairPaint d,double y,double z,double width,double radius,int color,int sides){
        // Enamel eye with a point at the base and a rounded outer end.
        var center=d.pos(0,y,z+.022);
        var previous=d.pos(0,y-radius,z);
        for(int j=1;j<=sides;j++){
            double a=j*2*PI/sides;
            var b=d.pos(sin(a)*width*(1-.414*cos(a)),y-cos(a)*radius,z);
            d.panel(center,previous,b,center,cos(a)>.376?tone(color,222):color);
            previous=b;
        }
    }
    private static void leaf(FairPaint d,double t,int i,int k){
        double a=open(t,i),q=abs(i);
        double lift=.025*sin(t*.133+q)+.009*q;
        d.push(0,0,-q*.114+(i<0?.051:0)).lean(angle(t,i))
            .tip(-.012*q*a+.02*sin(.118*t+q*.37)).scale(1,1-lift,1);
        int n=Y.length;
        for(int j=0;j<n-1;j++){
            int c=j<3?LAPIS:j==3?GOLD:j==4?DEEP:j<9?JADE:j<11?SEA:GOLD;
            double u=Y[j],v=Y[j+1];
            for(int s:new int[]{-1,1}){
                var e=d.pos(0,u,.036);
                var f=d.pos(W[j]*s,u,0);
                var g=d.pos(W[j+1]*s,v,0);
                var h=d.pos(0,v,.036);
                d.panel(e,f,g,h,s<0?tone(c,216):c);
                d.panel(h,g,f,e,s<0?c:tone(c,216));
                if(k==2 && j>3){
                    var l=d.pos(s*.035,u+.031,.047);
                    var r=d.pos(s*W[j+1]*.998,v-.04,.013);
                    d.thread(l,r,.014,j<10?DEEP:JADE);
                }
            }
        }
        d.box(0,1.701,.051,.067,3.374,.077,GOLD);
        if(k>0){
            d.box(0,1.673,.102,.018,3.322,.034,CANDLE);
            for(int j=0;j<2;j++){
                d.push(0,1.681+.812*j,.08).lean(PI/4);
                d.box(0,0,0,.211,.211,.081,COPPER);
                d.box(0,0,.061,.149,.149,.057,CANDLE);
                d.box(0,0,.09,.084,.084,.046,BLUEBLACK);
                d.pop();
            }
        }
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).yaw(s<0?PI:0);
            int m=k==0?8:13;
            winglet(d,4.211,.058,.297,.649,GOLD,m);
            winglet(d,4.147,.084,.221,.447,AZURE,m);
            winglet(d,4.073,.11,.149,.302,BLUEBLACK,m);
            if(k>0)winglet(d,4.112,.137,.058,.11,SKY,7);
            d.pop();
        }
        d.pop();
    }
    static void show(FairPaint d,double t,int k){
        glow(d);
        double u=t-floor(t/331)*331;
        double fan=open(t,4);
        double lift=step(u,3,55)-step(u,284,329);
        double nod=step(u,18,42)-step(u,42,74)+.58*(step(u,201,218)-step(u,218,237));
        d.push(-.538,1.457,-.479).yaw(.177+lift*1.029).tip(-1.012*(1-lift));
        for(int i=-8;i<=8;i++)leaf(d,t,i,k);
        d.push(0,0,0).tip(PI/2);
        turn(d,12,COPPER,-1.121,.131,-1.121,.411,-.97,.529,.216,.561,.294,.377);
        rim(d,-1.081,.465,.119,.043,GOLD,12);
        d.pop();d.pop();
        d.push(0,0,0).yaw(.266+.083*cos(.039*t));
        // Feet brace against the brass box right before the fan lifts.
        for(int s:new int[]{-1,1}){
            double w=s*.358;
            bend(d,GOLD,.149,-.219,.961,w,.07,.53,w,-.063,.207,w);
            for(int j=-1;j<=1;j++)rod(d,GOLD,.091,-.063,.207,w,.347-.064*abs(j),.123,w+.157*j);
        }
        double neck=.097*sin(t*.091)-.367*nod-.052*(1-fan);
        d.push(.053,1.348+.054*fan,0).lean(-.061*nod+.021*cos(.093*t));
        oval(d,LAPIS,-.124,0,0,1.42,1.043,.867,k==0?10:17);
        oval(d,AZURE,.567,.151,0,.742,.939,.789,k==0?8:12);
        if(k>0){
            for(int j=0;j<4;j++)for(int i=-3;i<=3;i++){
                double angle=.413*(i+(j%2==1?.3:0)),w=.93-.136*abs(j-1);
                double h=.373-.298*j;
                double x=.514+w*cos(angle),z=w*sin(angle);
                d.push(x,h,z).yaw(PI/2-angle).lean(.29*sin(angle));
                plume(d,j%2==0?AZURE:LAPIS,SKY,0,.19,0,0,-.266,.038,.396,.03,false);
                d.pop();
            }
        }
        for(int s:new int[]{-1,1}){
            d.push(.096,.428,s*.828).scale(1,1,s).yaw(-.128)
                .tip(-.057-.102*nod-.07*sin(t*.069)).lean(.083+.073*fan);
            // Three layers of overlapping wing plates around a pin.
            oval(d,BLUEBLACK,-.575,-.108,-.121,1.023,.531,.201,9);
            int rows=k>0?3:2;
            for(int j=0;j<rows;j++)for(int i=0;i<6;i++){
                double x=.153-i*.219;
                double h=.187-.032*i*i;
                double a=j==0?.87:j==1?.661:.459;
                double b=j==0?.429:j==1?.219:.039;
                plume(d,j==0?LAPIS:j==1?SKY:AZURE,j==2?CANDLE:GOLD,
                    x,h+.114*j,.025*j,x-a-.134*i,h-b+.119*j+.053*i,.143+.058*j,.414,.413,k==2);
            }
            d.push(.056,.06,.178).tip(PI/2);
            turn(d,11,COPPER,-.107,.225,.105,.241,.16,.147);
            rim(d,.149,.218,.067,.032,GOLD,12);
            d.pop();
            d.push(.051,.057,.354).lean(.086*t);
            sun(d,.163,8);
            d.pop();d.pop();
        }
        d.push(.482,.427,0).lean(neck);
        // The articulated neck is a curved tube in one piece, with
        // a separate collar and face that can turn towards a reader.
        stem(d,AZURE,.967,k==0?8:16,
            0,-.462,0,.679,.178,-.11,0,.752,.321,.261,0,.733,
            .409,.642,0,.644,.424,1.004,0,.538,.32,1.373,0,.453,
            .187,1.702,0,.399,.107,2.051,0,.356,.139,2.362,0,.321,
            .216,2.663,0,.29,.373,2.776,0,.19);
        d.push(.391,.514,0).lean(-.268);
        turn(d,16,COPPER,-.116,.751,-.036,.831,.241,.717,.293,.644);
        rim(d,.248,.742,.119,.047,GOLD,18);
        rim(d,-.041,.849,.097,.036,CANDLE,18);
        if(k>0)for(int i=0;i<13;i++){
            d.push(0,0,0).yaw(i*PI*2/13);
            oval(d,i%2==0?GOLD:HONEY,0,-.199,.789,.161,.254,.069,7);
            d.box(0,.099,.789,.089,.092,.076,CANDLE);
            d.pop();
        }
        d.pop();
        if(k>0)for(int i=0;i<7;i++){
            double f=i/6.;
            double x=.422-.324*step(f,0,.84);
            double r=.552-.213*f;
            d.push(x,.966+f*1.291,0).lean(.3*sin(f*PI));
            rim(d,0,r,.052,.02,i==0?SKY:LAPIS,11);
            d.pop();
        }
        d.push(.333,2.691,0).yaw(.259*sin(.038*t)+.091).lean(-.116-.23*nod-.083*cos(.133*t));
        head(d,t,k,nod);
        d.pop();d.pop();d.pop();d.pop();
    }
    private static void head(FairPaint d,double t,int k,double nod){
        oval(d,AZURE,0,0,0,.675,.539,.543,k==0?9:16);
        double blink=pow(max(0,cos(.147*t)),67);
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).scale(1,1,s);
            plume(d,SNOWCAP,GOLD,-.547,-.07,.307,.489,.001,.405,.416,.091,false);
            d.push(.163,.081,.456).yaw(.226).scale(1,1-.799*blink,1);
            oval(d,GOLD,0,0,0,.222,.238,.113,10);
            oval(d,PUPIL,.021,0,.046,.187,.201,.132,10);
            oval(d,SNOWCAP,.105,.101,.154,.042,.042,.034,6);
            d.pop();
            bend(d,GOLD,.066,-.485,.153,.283,-.131,.292,.444,.241,.319,.463,.472,.218,.377);
            d.pop();
        }
        stem(d,GOLD,1.201,9,.307,-.046,0,.121,.53,-.061,0,.243,.844,-.097,0,.154,1.321,-.21,0,.019);
        d.push(.486,-.153,0).lean(-.248*nod-.126*pow(max(0,cos(t*.113)),6));
        stem(d,OXIDE,1.642,8,-.067,-.062,0,.142,.388,-.034,0,.071,.831,-.062,0,.017);
        d.pop();
        for(int s=-1;s<=1;s++){
            d.push(-.119,.381,s*.063).lean(.167+s*.331+.043*sin(t*.162+s)).tip(s*.175);
            d.box(0,.41,0,.066,.869,.068,GOLD);
            oval(d,GOLD,0,.821,0,.161,.206,.149,8);
            oval(d,AZURE,.006,.831,.06,.138,.17,.144,8);
            if(k>0)oval(d,SEA,.058,.893,.187,.053,.071,.028,6);
            d.pop();
        }
    }
}
