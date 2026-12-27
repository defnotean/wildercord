package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static java.lang.Math.*;

/** One young rainfish. The back under the pommel stays still while
 * a travelling wave passes down the body and through the fork.
 * Local +Z points to the nose. Coordinates are in blocks. */
final class Raindrop {
    private Raindrop(){}
    private static final int PEARL=0xffefce,WHITE=0xfff9e7,SOFT=0xe6ae85,BLUSH=0xff9683,
        ROUGE=0xf13921,DUSK=0x86172b,WINE=0xb61d24,RED=0xe83222,KISS=0xff7965,
        BLUE=0x2348a1,ULTRA=0x427cd2,NAVY=0x101c53,POOL=0x2295b4,LEAF=0x37bccc,
        LIP=0x273452,FOAM=0x92eeea,HONEY=0xffc152,IRIS=0x072334,WELL=0x070f20;
    private static final int[] BOTH={-1,1};
    private static final int[] SILKS={0x2a4294,0x3155b7,0x1e3c85,0x2349a5,0x294ea1,0x203d8c,0x335eb3};
    // Distance along the spine, radius, height, centre.
    private static final double[][] R={
        {-2.044,.018,.02,.68},{-1.94,.168,.131,.689},{-1.696,.233,.204,.669},
        {-1.465,.276,.268,.621},{-1.217,.352,.326,.583},{-.983,.423,.369,.561},
        {-.758,.487,.443,.583},{-.55,.564,.527,.61},{-.24,.635,.554,.623},
        {0,.689,.567,.63},{.244,.723,.592,.644},{.453,.752,.613,.649},
        {.661,.788,.645,.656},{.884,.829,.678,.679},{1.067,.841,.709,.706},
        {1.266,.819,.709,.726},{1.422,.774,.692,.698},{1.619,.654,.589,.669},
        {1.776,.529,.484,.601},{1.934,.348,.308,.572},{2.037,.233,.19,.541},{2.116,.01,.016,.521}};
    private static double flick(double z,double t){
        double q=max(0,-z-.26);
        return q*q*(.132*sin(.177*t+z*1.68)+.042*sin(.09*t+1.036*z));
    }
    static void swim(FairPaint d,double time,double bank,boolean storm,boolean near,boolean guest,boolean tree){
        d.push(0,.023*sin(time*.156),0);
        skin(d,time,near);
        face(d,time,near);
        tack(d,time,near,guest,tree);
        for(int s:BOTH){
            skirt(d,time,s,near);
            RainSails.wing(d,time,s,bank,storm,near);
            RainSails.tail(d,time,s,near,flick(-1.943,time));
            if(near)RainSails.ribbon(d,time,s,flick(-1.63,time));
        }
        d.pop();
    }
    private static void skin(FairPaint d,double t,boolean near){
        int n=near?24:12;
        var a=new Vector3f[n];
        var b=new Vector3f[n];
        for(int i=0;i<R.length;i++){
            double[] s=R[i];
            double z=s[0],x=flick(z,t);
            for(int j=0;j<n;j++){
                double q=j*2*PI/n;
                double y=sin(q);
                double w=cos(q)*(y<0?1+.053*y:1);
                double v=s[3]+y*s[2]+.021*max(0,-z)*sin(t*.153+2*z);
                b[j]=d.pos(x+w*s[1],v,z);
            }
            if(i>0)for(int j=0;j<n;j++){
                int k=(j+1)%n;
                double y=sin((j+.5)*2*PI/n);
                int color=SILKS[(i*5+j)%7];
                if(z>1.086+.155*y || y<-.521+.071*sin(i*2.3)){
                    color=y>.38?WHITE:PEARL;
                    if(y<-.72 && i%2==0)color=0xffdbb3;
                }else if(i%4==0 && y>.621)color=ULTRA;
                else if(y<-.151 && i%2==0)color=NAVY;
                int light=(int)(218+31*y+4*cos(i*2.94+j*.72));
                d.panel(a[j],a[k],b[k],b[j],tone(color,light));
            }
            var temp=a;a=b;b=temp;
        }
    }
    private static void face(FairPaint d,double t,boolean close){
        // Brow, a round vermilion seal and a scalloped fringe.
        d.push(0,1.287,1.574).tip(-.903);
        oval(d,ROUGE,0,0,0,.225,.184,.066,14);
        for(int j=0;j<10;j++){
            d.push(0,0,0).lean(j*PI/5);
            d.box(0,.246,-.022,.059,.091,.066,RED);
            d.pop();
        }
        d.pop();
        double gape=.016+.022*sin(.29*t);
        oval(d,SOFT,0,.503,2.03,.308,.177,.152,10);
        oval(d,DUSK,0,.51,2.118,.22,.083,.088,10);
        oval(d,KISS,0,.481,2.138,.146,.036,.084,8);
        oval(d,PEARL,0,.611,2.089,.271,.071,.122,10);
        oval(d,PEARL,0,.423-gape,2.098,.234,.067,.131,10);
        double blink=1-.971*span((t+51)%111,0,2.2,3.25,5.84);
        for(int s:BOTH){
            d.push(.582*s,.784,1.715).yaw(.837*s).lean(.137*s).scale(1,blink,1);
            oval(d,HONEY,0,0,.019,.325,.31,.067,12);
            oval(d,LIP,0,0,.067,.291,.285,.062,11);
            oval(d,POOL,0,-.012,.101,.248,.237,.079,11);
            oval(d,FOAM,-.018*s,-.052,.137,.205,.171,.062,9);
            oval(d,WELL,-.042*s,.023,.168,.174,.192,.079,10);
            oval(d,WHITE,-.089*s,.101,.238,.063,.068,.027,7);
            oval(d,WHITE,.069*s,.042,.221,.024,.027,.023,6);
            if(close){
                bend(d,IRIS,.052,-.292*s,.032,.117,-.179*s,.214,.108,.016*s,.271,.111,
                    .204*s,.239,.099,.369*s,.139,.076);
                for(int j=-3;j<=3;j++){
                    double a=j*.382;
                    d.box(.291*sin(a),-.268*cos(a),.073,.037,.056,.051,CANDLE);
                }
                d.push(.32*s,.186,.069);
                LaneStock.hoop(d,0,0,0,.082,.023,HONEY);
                d.pop();
            }
            d.pop();
            oval(d,BLUSH,s*.536,.458,1.812,.202,.15,.139,9);
            if(close)for(int i=0;i<3;i++)d.box(s*(.463+i*.067),.473,1.947,.029,.054,.016,SOFT);
            d.push(.811*s,.741,1.30).yaw(s*1.13).lean(s*.27);
            for(int i=0;i<3;i++){
                d.push(0,.048,0).lean((.792-i*.678)*s);
                oval(d,i==0?HONEY:RED,s*.014,.002,-.109*i,.177,.331,.117,8);
                d.pop();
            }
            d.pop();
            barb(d,t,s,close);
        }
    }
    private static void barb(FairPaint d,double t,int s,boolean close){
        double y=.538+.077*sin(.194*t+1.5*s);
        double z=2.287+.083*sin(.179*t-1.08*s);
        int n=close?13:7;
        var a=d.pos(.296*s,.54,2.067);
        oval(d,SOFT,.312*s,.536,2.043,.139,.139,.12,7);
        for(int j=1;j<=n;j++){
            double q=j/(double)n;
            double r=.29+.778*q+.036*sin(q*PI);
            var b=d.pos(r*s,.551+.174*sin(q*PI)+(y-.551)*q-.282*q*q,2.081+(z-2.08)*q+.201*sin(q*PI));
            d.thread(a,b,.031-.013*q,HONEY);
            a=b;
        }
        d.push(1.068*s,y-.282,z);
        d.box(0,-.024,0,.063,.138,.052,GOLD);
        oval(d,POOL,0,-.152,0,.097,.109,.105,8);
        oval(d,FOAM,.016,-.153,.038,.078,.091,.081,7);
        d.box(.037,-.121,.112,.032,.036,.027,WHITE);
        d.pop();
        if(close){
            d.push(.256*s,.509,2.14).yaw(.582*s).tip(.24+.174*sin(.132*t));
            bend(d,GOLD,.028,0,0,0,.067*s,-.051,.144,.112*s,-.193,.27,.106*s,-.321,.296);
            d.pop();
        }
    }
    private static void skirt(FairPaint d,double t,int s,boolean close){
        // A row of wave scales. Their centre line follows the spine.
        for(int i=0;i<(close?8:5);i++){
            int n=13-i;
            double[] section=R[n];
            double z=section[0];
            d.push((section[1]+.014)*s+flick(z,t),section[3]-.192,z).yaw(PI*.5*s)
                .lean(-.097*s).scale(1.07*section[1]+.241);
            int bands=close?4:2;
            double r=.231;
            for(int j=0;j<bands;j++){
                double h=r-j*.052;
                int ink=j==0?HONEY:j==1?LEAF:j==2?POOL:NAVY;
                var a=d.pos(-h,0,0);
                for(int k=1;k<=7;k++){
                    double angle=PI*k/7;
                    var b=d.pos(-h*cos(angle),h*sin(angle),.073*sin(angle));
                    d.thread(a,b,j==0?.019:.03,ink);
                    a=b;
                }
            }
            d.pop();
        }
        // Two ear sails and the paired pelvic fins.
        for(int i=0;i<3;i++){
            double z=i==2?-1.04:1.206;
            double x=i==2?.357:.736;
            double y=i==2?.462:i==0?.849:.426;
            d.push(s*x+flick(z,t),y,z)
                .yaw(-s*(i==2?1.002:.57)).tip((i==0?.631:-.637)+.136*sin(t*.248+3*i))
                .scale(i==2?.762:1);
            oval(d,HONEY,0,0,-.269,.089,.154,.467,7);
            oval(d,i==1?FOAM:POOL,s*.042,0,-.267,.072,.126,.404,7);
            if(close)rod(d,PEARL,.021,s*.106,0,.076,s*.106,-.04,-.486);
            d.pop();
        }
    }
    private static void tack(FairPaint d,double t,boolean close,boolean guest,boolean tree){
        d.box(0,1.098,0,1.045,.204,.946,DUSK);
        d.box(0,1.186,0,.944,.118,.766,RED);
        if(close){
            for(int i=-2;i<=2;i++){
                d.box(.163*i,1.244,0,.154,.023,.702,i==0?WINE:RED);
                for(int k:BOTH)d.box(.163*i,1.261,.297*k,.048,.017,.048,HONEY);
            }
        }
        for(int s:BOTH){
            d.push(0,1.258,s*.468).tip(.261*s);
            d.box(0,0,0,.854,.227,.144,WINE);
            d.box(0,.104,0,.907,.044,.177,GOLD);
            for(int k:BOTH)d.box(.409*k,.068,0,.113,.129,.196,HONEY);
            d.pop();
            d.push(s*.593,.931,0).lean(-s*.307);
            d.box(0,0,0,.157,.549,.917,WINE);
            d.box(0,-.263,0,.179,.074,.946,HONEY);
            for(int j:BOTH){
                d.box(.078*s,0,j*.372,.101,.649,.068,GOLD);
                d.push(.126*s,.021,j*.39).yaw(s*PI*.5).lean(.148*sin(.193*t+j));
                LaneStock.hoop(d,0,0,0,.119,.034,HONEY);
                tassel(d,ROUGE,0,-.105,0,.458,.198*sin(t*.26+3*j));
                d.pop();
            }
            d.pop();
        }
        if(guest){
            d.box(0,.997,-1.019,.865,.2,.874,DUSK);
            d.box(0,1.088,-1.019,.873,.084,.889,HONEY);
            d.box(0,1.207,-1.42,.849,.389,.152,WINE);
        }else if(tree){
            d.push(0,.97,-1.114).scale(.593);
            RainSigns.cutting(d,t);
            d.pop();
        }
        if(!close)return;
        for(int s:BOTH){
            d.push(s*.694,.881,.033).yaw(s*PI/2);
            d.push(0,0,0).lean(PI*.25);
            d.box(0,0,0,.231,.231,.036,GOLD);
            d.box(0,0,.016,.141,.141,.039,WINE);
            d.box(0,0,.036,.071,.071,.042,FOAM);
            d.pop();
            d.pop();
        }
    }
}
