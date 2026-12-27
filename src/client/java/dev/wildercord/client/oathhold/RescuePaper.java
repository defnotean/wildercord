package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

import org.joml.Vector3f;

/** Ada's rescue boat. Every side of the hull is folded twice, first
 * across the gunwale, then into a run of small scalloped triangles.
 * The models over the course and the boat you take away share the cut.
 * In profile the bow points left. The rowlocks are on the +/- Z rail. */
final class RescuePaper {
    private RescuePaper(){}
    private static final int IVORY=0xfff4d9, CREAM=0xffddac, BLUSH=0xeaa77a, BROWN=0x703339,
        FOREST=0x065758, MINT=0x12c6ac, PLANE=0x172446, PINK=0xff5083, RUBY=0xe61145;
    private static final double[] CUT={-1.651,-1.29,-.843,-.399,.062,.502,.934,1.369,1.544};
    private static final double[] EDGE={.036,.439,.69,.785,.813,.802,.784,.676,.563};
    private static final double[] RISE={.704,.582,.47,.433,.426,.467,.551,.616,.798};

    private static void sheet(FairPaint d,int ink,Vector3f a,Vector3f b,Vector3f c,Vector3f e){
        d.panel(a,b,c,e,ink);
        d.panel(e,c,b,a,tone(ink,214));
    }
    private static void rib(FairPaint d,Vector3f a,Vector3f b,boolean fine){
        if(fine)d.thread(a,b,.009,HONEY);
    }

    private static void shell(FairPaint d,int dress,boolean fine){
        int keel=dress==BLUE?INDIGO:FOREST;
        d.box(.058,.051,0,2.445,.146,.937,OXIDE);
        for(int j=-3;j<=3;j++)d.box(.104,.139,.143*j,2.384,.045,.136,
            j%2==0?0xa34f23:0xc17b3e);
        for(int s:SIDE){
            for(int i=0;i<8;i++){
                int k=i+1;
                double x=CUT[i],r=EDGE[i],h=RISE[i],u=CUT[k],w=EDGE[k],v=RISE[k];
                double m=(x+u)*.5,b=(w+r)*.5,y=(h+v)*.5,j=.081+.054*abs(m);
                var a=d.pos(x,h,s*r); var e=d.pos(u,v,s*w);
                var p=d.pos(x,.152,s*r*.956); var q=d.pos(u,.152,s*w*.956);
                var f=d.pos(x*.922,-.176,s*r*.693); var g=d.pos(u*.922,-.176,s*w*.693);
                var foot=d.pos(m*.938,-.194,0);
                var drop=d.pos(m,j-.038,s*b*1.063);
                var pleat=d.pos(m+.027,y-.102,s*(b+.082));
                var lip=d.pos(x,h-.097,s*(r*.806)); var lid=d.pos(u,v-.097,s*(w*.806));
                var inside=d.pos(x,.136,s*r*.597); var in=d.pos(u,.136,s*w*.597);
                sheet(d,i%2==0?keel:PLANE,f,g,q,p);
                sheet(d,i%2==0?PLANE:keel,f,p,drop,f);
                sheet(d,i%2==0?MINT:PEACOCK,f,drop,g,g);
                sheet(d,PLANE,f,g,foot,foot);
                sheet(d,BROWN,p,q,e,a);
                sheet(d,CREAM,a,drop,pleat,pleat);
                sheet(d,IVORY,pleat,drop,e,e);
                sheet(d,0xfffdfa,a,pleat,e,e);
                sheet(d,BLUSH,p,drop,a,a);
                sheet(d,0xf4ba89,drop,q,e,e);
                sheet(d,i%2==0?CREAM:IVORY,lip,a,e,lid);
                sheet(d,i%2==0?BLUSH:CREAM,inside,lip,lid,in);
                sheet(d,BROWN,inside,in,d.pos(u,.11,0),d.pos(x,.11,0));
                sheet(d,LEAD,f,foot,d.pos(x*.922,-.194,0),f);
                sheet(d,LEAD,g,d.pos(u*.922,-.194,0),foot,g);
                rib(d,a,drop,fine);rib(d,e,drop,fine);rib(d,lip,lid,fine);
                rib(d,f,g,fine);rib(d,a,e,fine);
                if(fine){
                    d.thread(a,pleat,.008,0xfffef5);
                    d.thread(e,pleat,.006,0xfffef5);
                }
                if(i==0 || i==7)continue;
                d.push(m,y-.155,s*(b+.078)).yaw((s<0?PI:0)-s*atan2(w-r,u-x));
                pane(d,fine);
                d.pop();
            }
        }
        d.box(-1.207,.228,0,.327,.222,.599,OXIDE);
        d.box(1.399,.284,0,.291,.609,1.127,FOREST);
        for(int s:SIDE){
            d.push(1.51,.272,s*.291).yaw(PI*.5);
            plume(d,s==1?PEACOCK:FOREST,GOLD,0,-.393,0,.29*s,.464,.188,.771,.22*s,fine);
            d.pop();
        }
        // Two real seat cushions sit at the passenger attachment points.
        for(int i=0;i<2;i++){
            double x=i==0?-.23:.587;
            d.box(x,.177,0,.61,.115,1.041,BROWN);
            d.box(x,.24,0,.575,.057,.976,BRASS);
            d.box(x,.289,0,.552,.086,.934,FOREST);
            d.box(x+.285,.421,0,.097,.278,.952,GOLD);
            d.box(x+.235,.424,0,.051,.242,.907,PEACOCK);
            if(fine)for(int n=-3;n<=3;n++){
                d.box(x,.337,n*.127,.526,.014,.108,0x08796f);
                d.box(x+.196,.424,n*.127,.039,.199,.108,FOREST);
            }
        }
    }

    private static void pane(FairPaint d,boolean fine){
        if(!fine){
            d.box(0,0,0,.104,.104,.055,LIGHT);
            return;
        }
        d.push(0,0,0).tip(PI/2);
        turn(d,9,RIM,-.038,.082,.029,.091,.038,.073);
        turn(d,9,HONEY,.037,.081,.051,.067,.051,.057);
        turn(d,9,LIGHT,.049,.058,.063,.031,.071,0);
        d.pop();
        d.box(0,0,.07,.135,.011,.014,BRASS);
        d.box(0,0,.07,.011,.135,.016,BRASS);
    }

    private static void neck(FairPaint d,double tick,boolean crown,boolean fine,boolean bow){
        d.push(-1.196,.39,0).lean(.017*sin(tick*.116)+(bow?1.014:0));
        if(bow)d.scale(.766);
        stem(d,IVORY,.944,6,.417,-.264,0,.138,.064,-.19,0,.423,
            -.194,.127,0,.364,-.256,.34,0,.248,-.114,.694,0,.153,
            -.102,.882,0,.134,-.265,1.001,0,.126,-.59,1.036,0,.076);
        for(int s:SIDE){
            plume(d,CREAM,BRASS,.209,-.343,.302*s,-.062,.792,.113*s,.481,.338,fine);
            plume(d,IVORY,GOLD,.231,-.21,.332*s,-.749,.414,.087*s,.342,.141,fine);
            if(fine){
                bend(d,HONEY,.016,-.53,-.063,.096*s,-.256,.294,.243*s,-.144,.704,.153*s,
                    -.102,.882,.138*s,-.304,.998,.103*s,-.519,1.028,.083*s);
                d.push(-.212,.373,.219*s).yaw(s<0?PI:0).lean(-s*.417).scale(.155);
                stone(d,MINT,0,0,0,.74,1.367);
                d.pop();
            }
        }
        d.push(-.409,1.009,0).lean(.12+.046*sin(tick*.183));
        oval(d,IVORY,0,0,0,.286,.176,.156,8);
        plume(d,HONEY,BRASS,-.133,.05,0,-.524,-.246,0,.198,-.138,fine);
        plume(d,JADE,RIM,-.262,-.039,.011,-.524,-.246,0,.137,-.073,false);
        for(int s:SIDE){
            d.push(-.088,.014,.138*s).yaw(s<0?PI:0).lean(PI*.25);
            d.box(0,0,0,.109,.109,.028,PLANE);
            d.box(0,0,.019,.082,.082,.021,JADE);
            d.box(0,.025,.037,.048,.033,.022,LIGHT);
            d.pop();
        }
        if(crown){
            rim(d,.18,.207,.082,.021,HONEY,12);
            for(int i=0;i<5;i++){
                d.yaw(PI*.4);
                plume(d,HONEY,BRASS,0,.176,.142,0,.448,.31,.237,.083,false);
                d.box(0,.257,.242,.068,.071,.045,MINT);
            }
        }else{
            for(int s:SIDE)plume(d,IVORY,GOLD,0,.126,.064*s,.399,.289,.254*s,.136,.125,fine);
        }
        d.pop();
        d.push(-.398,-.032,0).yaw(-PI/2).tip(-.37).scale(.252);
        stone(d,JADE,0,0,0,.932,1.378);
        d.pop();
        d.pop();
    }

    static void boat(FairPaint d,double t,int dress,boolean fine,int oars,double left,double right,boolean sailing){
        boat(d,t,dress,fine,oars,left,right,sailing,false);
    }

    static void boat(FairPaint d,double t,int dress,boolean fine,int oars,double left,double right,boolean sailing,boolean pilot){
        shell(d,dress,fine);
        neck(d,t,oars>=4,fine,pilot);
        for(int s:SIDE){
            wing(d,s,dress,t,fine);
            paddle(d,s,s<0?left:right,oars>=(s<0?1:2),fine);
            if(oars>=(s<0?3:4)){
                // Two spare gold oars are lashed to the outer sails.
                d.push(.752,.371,.642*s).lean(.047*cos(t*.103)).tip(s*(.269+.082*sin(t*.069)));
                rod(d,BROWN,.052,-.202,-.049,s*.271,.809,.579,s*.285);
                rod(d,HONEY,.031,-.218,-.036,s*.311,.818,.59,s*.321);
                plume(d,HONEY,COPPER,.695,.492,s*.319,1.244,.907,s*.355,.192,.036,fine);
                plume(d,LIGHT,GOLD,.731,.531,s*.369,1.141,.827,s*.396,.067,.012,false);
                for(double q:new double[]{.12,.62})d.box(q,.077+.62*q,s*.301,.056,.113,.105,GOLD);
                d.pop();
            }
        }
        if(sailing)sail(d,dress,t,fine);
        if(fine){
            d.push(1.613,.467,0).yaw(PI*.5);
            d.push(0,0,0).tip(PI*.5);
            turn(d,12,FOREST,-.04,.23,.016,.229,.038,0);
            d.pop();
            halo(d,.225,.041,16);
            d.push(0,0,.046);
            sun(d,.298,8);
            d.pop();
            stone(d,JADE,0,0,.111,.086,.128);
            d.pop();
        }
    }

    private static void lamp(FairPaint d,int cloth,double t,boolean fine){
        d.push(0,0,0).lean(.092*sin(t*.078)).tip(.142*cos(t*.127));
        d.box(0,-.11,0,.018,.231,.019,HONEY);
        d.box(0,-.361,0,.177,.267,.174,LIGHT);
        d.box(0,-.364,0,.191,.186,.187,0xffc858);
        if(fine){
            for(int s:SIDE)for(int i:SIDE)d.box(.1*s,-.358,.099*i,.022,.284,.02,BROWN);
            for(int s:SIDE)d.box(0,-.36+.141*s,0,.241,.054,.245,COPPER);
            d.box(0,-.36,0,.206,.026,.208,OXIDE);
        }
        tassel(d,cloth,0,-.529,0,.37,.09*sin(t*.19));
        d.pop();
    }

    private static void wing(FairPaint d,int s,int cloth,double t,boolean fine){
        int jewel=cloth==BLUE?JADE:PINK;
        d.push(.752,.371,.642*s).lean(.047*cos(t*.103)).tip(s*(.269+.082*sin(t*.069)));
        for(int i=0;i<4;i++){
            double q=i/3.;
            double x=.823+.561*q,y=.236+.862*q,z=.113+.071*q;
            plume(d,i%2==0?CREAM:IVORY,HONEY,0,0,.024*i*s,x,y,z*s,.497,-.282,fine);
            plume(d,i%2==0?jewel:brighten(jewel,41),cloth,.191,.061,.168*s,
                x*.79,y*.82,(z+.067)*s,.229,-.43,fine);
        }
        d.push(1.358,1.058,.194*s).tip(-s*.27);
        lamp(d,cloth,t+4*s,fine);
        d.pop();
        d.pop();
    }

    private static void paddle(FairPaint d,int s,double phase,boolean gold,boolean fine){
        d.push(-.218,.466,s*.804).yaw(s*(-.32-.824*cos(phase))).tip(s*(.156+.397*(.5-.5*sin(phase))));
        int oak=gold?HONEY:0xc65f28;
        rod(d,oak,.063,0,0,-.491*s,0,0,1.131*s);
        for(double q:new double[]{-.28,.052,.847})d.box(0,0,q*s,.101,.1,.066,HONEY);
        d.tip(.264*s);
        plume(d,gold?HONEY:COPPER,RIM,0,.19,.841*s,0,.404,1.62*s,.27,.033,fine);
        if(fine)plume(d,gold?LIGHT:BLUSH,GOLD,0,.247,.969*s,0,.352,1.463*s,.11,.032,false);
        d.pop();
    }

    private static void sail(FairPaint d,int cloth,double t,boolean fine){
        // Aft of both seats. The tack is fixed, the clew twists sideways,
        // and strips of pennant follow the masthead in sequence.
        d.push(1.026,.416,-.398).yaw(.202*sin(t*.047)+.193);
        int accent=cloth==BLUE?JADE:HONEY;
        rod(d,BROWN,.086,0,-.117,0,.727,1.971,0);
        rod(d,HONEY,.032,0,0,.038,.727,1.971,.039);
        for(int i=0;i<6;i++)d.box(.135*i,.374*i,0,.122,.088,.114,HONEY);
        d.push(.317,.513,0).yaw(.493+.107*sin(t*.072));
        var a=d.pos(-.644,.014,0);
        var b=d.pos(.429,1.226,0);
        var c=d.pos(.991,.096,0);
        var g=d.pos(.272,.48,.137);
        sheet(d,cloth,a,g,b,b);
        sheet(d,brighten(cloth,32),b,g,c,c);
        sheet(d,tone(cloth,206),a,c,g,g);
        if(fine){
            var center=d.pos(.272,.48,.16);
            for(int i=1;i<6;i++){
                double q=i/6.;
                d.thread(center,d.pos(-.644+1.073*q,.014+1.212*q,.017),.008,accent);
                d.thread(center,d.pos(.991-.562*q,.096+1.13*q,.017),.008,accent);
                d.thread(center,d.pos(-.644+1.635*q,.014+.082*q,.017),.008,accent);
            }
        }
        for(int s:SIDE){
            d.push(.269,.484,s>0?.167:-.017).yaw(s<0?PI:0).scale(.394,.407,.24);
            if(fine){
                for(int i=0;i<10;i++){
                    d.lean(PI*.2);
                    plume(d,accent,LIGHT,0,.044,0,0,i%2==0?1:.693,0,.36,.16,false);
                }
            }
            d.push(0,0,.064).tip(PI*.5);
            turn(d,10,LIGHT,-.022,.34,.16,.319,.261,0);
            d.pop();
            d.pop();
        }
        d.thread(a,b,.019,accent);
        d.thread(c,b,.019,accent);
        d.thread(a,c,.016,HONEY);
        d.pop();

        double x=.711,y=1.913,z=0;
        for(int i=0;i<(fine?14:8);i++){
            double q=t*.146-i*.499;
            double u=x+.101,v=y+.044*cos(q)-.014,w=z+.059*sin(q+.824);
            var top=d.pos(x,y,z);
            var tip=d.pos(u,v,w);
            double h=.193-.007*i;
            sheet(d,i%4==0?brighten(cloth,39):cloth,top,d.pos(x,y-h,z),d.pos(u,v-h+.007,w),tip);
            d.thread(top,tip,.012,HONEY);
            x=u;y=v;z=w;
        }
        d.pop();
    }
}
