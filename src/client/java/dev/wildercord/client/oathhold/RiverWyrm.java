package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import net.minecraft.util.LightCoordsUtil;

/** A kiln in the likeness of the river wyrm. From the chimney cap
 * round the back of the building and up to the glassblower's lip. */
final class RiverWyrm {
    private RiverWyrm(){}
    private static final int WINE=0x561125,RUBY=0xab1723,RED=0xee3916,CLAY=0x892024,
        BONE=0xffedbb,PALE=0xfff7b1;
    // x, y, z and shoulder radius of each section of the body
    private static final double[][] COIL={
        {-.41,12.33,2.48,.021},{-1.82,12.05,2.53,.441},{-3.08,11.68,2.425,.74},
        {-5.64,11.12,2.14,1.16},{-7.52,10.36,1.39,1.588},{-8.56,10,-.38,1.82},
        {-8.48,10.33,-2.58,2.08},{-6.8,11.16,-4.424,2.28},{-3.98,12.047,-5.98,2.316},
        {-.5,12.238,-6.267,2.38},{2.66,11.647,-5.623,2.402},{5.427,10.806,-4.098,2.524},
        {7.336,10.428,-2.05,2.483},{8.56,11.158,.389,2.549},{8.946,12.882,2.483,2.388},
        {8.394,14.998,3.67,2.13},{7.152,16.896,4.367,1.833},{5.745,17.988,4.588,1.52},
        {3.847,18.406,4.779,1.421}
    };

    static void draw(FairPaint d,double t,boolean fine,boolean night,int stage){
        int n=fine?11:7;
        for(int i=1;i<COIL.length;i++){
            var a=COIL[i-1];
            var b=COIL[i];
            double x=b[0]-a[0],y=b[1]-a[1],z=b[2]-a[2],w=a[3],v=b[3],len=sqrt(x*x+y*y+z*z);
            d.push(a[0],a[1],a[2]).yaw(atan2(x,z)).tip(atan2(hypot(x,z),y));
            // Upper back of the tube always points towards -z.
            turn(d,n,WINE,-w*.355,w,len*.52,(w+v)*.546,len+v*.25,v);
            for(int j=0;j<(fine?9:6);j++){
                double rot=j*2*PI/(fine?9:6);
                d.push(0,0,0).yaw(rot);
                int c=cos(rot)>.471?i%2==1?BRASS:0xeb9134:j%2==1?CLAY:RUBY;
                shard(d,c,cos(rot)>.471?RIM:WINE,0,len+.312*v,.922*v,0,-w*.56,1.207*w,
                    max(v,w)*(fine?1.144:1.461),v*.412,false);
                if(fine && j%2==0)shard(d,cos(rot)>.471?GOLD:RED,RIM,0,len,.996*v,0,-.255*w,1.311*w,v*.712,.187*v,false);
                d.pop();
            }
            if(i%4==1 || i==16){
                rim(d,len*.671,(w+v)*.671,.368,.187,BRASS,n);
                if(fine)rim(d,len*.671,(w+v)*.687,.11,.093,HONEY,n);
            }
            shard(d,RED,BRASS,0,len*.52,-.993*v,0,-w*1.12,-v*1.76,.619*v,.473*v,fine);
            if(fine)shard(d,FIRE,HONEY,0,len*.346,-1.241*v,0,-w*.81,-v*1.66,.357*v,.397*v,true);
            d.pop();
        }
        double breath=.5+.5*sin(t*.088);
        d.push(3.894,18.488+.136*breath,4.779).yaw(-1.066+.029*sin(t*.07)).tip(.169+.048*sin(t*.088));
        head(d,breath,t,fine,night);
        d.pop();
        // Store the spout in local coordinates. The entire courtyard
        // can be drawn at either yaw and at any world position.
        double yaw=-1.066+.029*sin(t*.07),pitch=.169+.048*sin(t*.088);
        double reach=3.212*cos(pitch)-.576*sin(pitch);
        double ax=3.894+sin(yaw)*reach,ay=18.488+.136*breath-.576*cos(pitch)-3.212*sin(pitch),az=4.779+cos(yaw)*reach;
        d.lit(LightCoordsUtil.FULL_BRIGHT);
        int jets=fine?8:4;
        for(int j=0;j<jets;j++){
            double a=j*2*PI/jets,ox=ax,oy=ay,oz=az;
            for(int i=1;i<=9;i++){
                double u=i/9.,k=u*u;
                double r=(.174+.114*breath+u*.18)*sin(PI*u*.981+.03)+k*.249;
                double x=ax*(1-u)*(1-u)-.464*u*(1-u)+r*sin(a+u*4.26);
                double y=ay+(11.081-ay)*k;
                double z=az+(5.523-az)*k+r*cos(a+u*4.26);
                int heat=(int)floor(6*u-t*.153+j*1.67);
                rod(d,switch(floorMod(heat,5)){case 0->0xfff485;case 1->0xffca29;case 2->0xfc4a06;default->0xff8c04;},
                    .272+r*.402,ox,oy,oz,x,y,z);
                ox=x;oy=y;oz=z;
            }
        }
        for(int i=0;i<(fine?55:14);i++){
            double a=i*13.05,h=(i*.237+t*.033)%1,r=1.872*sin(h*PI*.55);
            double w=.042+.128*(1-h);
            d.box(r*sin(a),11.281+7.216*h*(1-h),5.345+r*cos(a),w,w*1.782,w,i%3==1?0xff570d:PALE);
        }
        d.stallLight(night);
    }

    private static void head(FairPaint d,double breath,double t,boolean fine,boolean night){
        oval(d,WINE,0,.05,0,2.493,2.183,2.788,fine?16:9);
        oval(d,RUBY,0,.816,.432,2.262,1.61,2.382,11);
        oval(d,LEAD,0,-.139,1.473,1.949,1.148,1.315,8);
        for(int s:SIDE){
            d.push(1.388*s,.088,.602).yaw(.418*s);
            for(int i=0;i<6;i++){
                double u=i*.089;
                shard(d,i%2==1?RED:RUBY,RIM,s*.17,.577-i*.292,.673,s*(2.14-u),
                    3.848-i*1.148,-3.253+u,1.639,1.404,fine);
                shard(d,i%2==1?HONEY:FIRE,BRASS,s*.661,.692-i*.281,.59,s*(2.08-u),
                    3.659-i*1.126,-2.607+u,.597,.788,fine);
            }
            d.pop();
            // Branched horns, socket rings and line of brow.
            d.push(1.379*s,1.067,-.838).yaw(-.267*s).lean(-.311*s);
            turn(d,8,RIM,-.528,.63,.31,.76,.624,.597);
            rim(d,.566,.733,.227,.139,HONEY,8);
            bend(d,BRASS,.788,0,.4,0,0,1.638,-.406,0,2.458,-1.457);
            bend(d,HONEY,.347,.297*s,.6,.15,.314*s,1.629,-.355,.25*s,2.498,-1.429);
            shard(d,HONEY,BRASS,0,2.026,-.839,0,4.612,-2.045,1.008,.922,true);
            shard(d,LIGHT,BRASS,0,2.571,-1.483,.815*s,3.79,-.871,.64,.568,fine);
            if(fine)for(int k=0;k<5;k++)rim(d,.709+.187*k,.497,.079,.026,LIGHT,7);
            d.pop();
            d.push(1.775*s,.487,1.342).yaw(s*.852).lean(s*.29);
            oval(d,LEAD,0,0,.136,1.22,.753,.573,8);
            d.lit(LightCoordsUtil.FULL_BRIGHT);
            oval(d,FIRE,0,.048,.524,.828,.475,.298,9);
            oval(d,0xffef56,-.134*s,.036,.638,.483,.463,.267,9);
            d.box(-.17*s,.039,.918,.107,.741,.105,LEAD);
            d.box(-.313*s,.223,.96,.173,.138,.084,0xffffff);
            d.stallLight(night);
            shard(d,RUBY,HONEY,-1.143*s,.318,.871,1.628*s,.673,.427,1.113,.925,true);
            shard(d,RED,BRASS,-.994*s,-.266,.749,1.446*s,-.855,.49,.57,.588,fine);
            d.pop();
        }
        shard(d,RUBY,BRASS,0,.858,2.487,0,2.929,-.386,1.638,1.966,true);
        stone(d,FIRE,0,1.057,2.637,.816,.982);
        for(int j=0;j<2;j++){
            boolean up=j==0;
            int sign=up?1:-1;
            d.push(0,up?-.08:-.974,1.166).tip(up?-.033:.393+.222*breath);
            double len=up?3.625:3.286;
            oval(d,up?RUBY:WINE,0,sign*.218,1.54,1.384,up?.762:.518,len*.644,10);
            d.box(0,sign*.08,1.98,2.121,.382,len,up?WINE:CLAY);
            d.box(0,sign*-.154,1.774,1.941,.182,len,up?LEAD:RED);
            for(int s:SIDE){
                beam(d,BRASS,.153,.235,1.11*s,0,0,1.15*s,0,len);
                for(int k=0;k<5;k++){
                    double h=up && k==3?1.126:k%2==1?.608:.488;
                    double z=.893+.566*k;
                    shard(d,BONE,0xe99850,s*1.019,-sign*.109,z,s*.902,-sign*h,z-.063,.414,h*.714,false);
                }
                if(up){
                    oval(d,CLAY,.623*s,.219,3.397,.687,.59,.745,8);
                    oval(d,LEAD,.732*s,.403,3.867,.32,.244,.331,7);
                    shard(d,RUBY,HONEY,.885*s,.403,3.355,1.379*s,.964,3.752,.466,.468,fine);
                    double h=sin(t*.099+s)*.327;
                    bend(d,GOLD,.116,.932*s,.014,3.818,2.18*s,.826,3.703,2.826*s,.73,3.281,3.471*s,-.506,2.733,
                        4.39*s,-1.214+h,1.668,4.89*s,-.926+h,.397,4.734*s,-.614+h,.083);
                    tassel(d,RED,4.89*s,-.926+h,.397,1.197,s*.34+h);
                }
            }
            d.pop();
        }
    }
}
