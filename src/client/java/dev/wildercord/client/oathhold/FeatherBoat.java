package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static java.lang.Math.*;

/** Model in blocks, keel at zero, beak towards +Z. The thwart tops
 * coincide with the two seat heights in the server's SkiffCourse. */
final class FeatherBoat {
    private FeatherBoat(){}
    private static final int MIDNIGHT=0x10112b,INK=0x142057,BLUE=0x1547b8,OCEAN=0x1479c4,
        ICE=0x85fffb,TEAL=0x00c6dc,RED=0xe01f34,FIRE=0xff7620,IVORY=0xfff5ca,
        CEDAR=0xa14024,COAL=0x371929;
    private static final int[] JOINTS={0xffb237,0xf48028,0xffdb7c,0xf7bf4c,0xdeb086,0xefa85a,0xffc84e,0xf9a620};
    private static final int[] LAMPS={0xffe383,0xffb451,0x9effda,0xe7f8ff,0x94ceff,0xff9a57,0xffa8ad,0xffdd94};
    private static final int[] PLUMES={0x02c3d8,0x1ad9ad,0x3be4ec,0x12a9fb,0x2dd1e0,0x00d2d3,0x4cb7ff,0x1aafdf};
    private static final int[] WOOD={0xc45021,0xad451e,0xc36239,0xbd5320,0xdb4621,0xcd6538,0xb75729,0xbb3f1f};
    private static int dye(int[] palette,int finish,int q){
        int k=finish>>>(4*q)&15;
        return k<8?palette[k]:brighten(palette[k&7],24);
    }
    private static final double[] STATIONS={-1.693,-1.391,-1.014,-.665,-.202,.316,.729,1.11,1.466,1.714,1.89};
    private static final double[] BEAM={.283,.497,.592,.637,.663,.663,.634,.562,.409,.218,.015};
    private static final double[] SHEER={.173,.086,.033,.009,0,0,.014,.049,.123,.219,.331};
    private static double curve(double z,double[] p){
        for(int j=1;j<p.length;j++)if(z<=STATIONS[j]){
            double u=clamp((z-STATIONS[j-1])/(STATIONS[j]-STATIONS[j-1]),0,1);
            return p[j-1]+(p[j]-p[j-1])*u;
        }
        return p[p.length-1];
    }
    private static double flare(double y){
        return y<.17?.27+y*3.03:y<.441?.785+(y-.17)*.706:.975+(y-.441)*.095;
    }
    private static Vector3f plank(FairPaint d,int s,double z,double y,double extra){
        return d.pos(s*(curve(z,BEAM)*flare(y)+extra),y+curve(z,SHEER),z);
    }
    private static void strip(FairPaint d,int s,int ink,double x,double y,double z,double u,double v,double w){
        d.panel(plank(d,s,x,y,z),plank(d,s,u,y,z),plank(d,s,u,v,w),plank(d,s,x,v,w),ink);
    }
    private static final double[] BELTS={.023,.176,.207,.319,.33,.444,.455,.575,.584,.69,.708,.769,.788,.79,.58,.214};
    private static void hull(FairPaint d,int finish,boolean fine){
        int brass=dye(JOINTS,finish,0),oak=dye(WOOD,finish,3);
        int[] planks={INK,0x303381,0x22265d,COAL,tone(oak,196),OXIDE,oak,OXIDE,brighten(oak,21),OXIDE,
            brass,CANDLE,brighten(brass,33),CEDAR,0x6f2a20};
        for(int s:SIDE){
            for(int i=1;i<STATIONS.length;i++){
                double z=STATIONS[i-1],w=STATIONS[i];
                for(int j=0;j<planks.length;j++){
                    if(!fine && (j==3 || j==5 || j==7 || j==9 || j==11))continue;
                    double v=!fine && j>=4 && j<=12 && j%2==0?BELTS[j-1]:BELTS[j];
                    strip(d,s,planks[j],z,v,j>=13?-.078:0,w,BELTS[j+1],j>=12?-.078:0);
                }
                if(fine && i>1 && i<10){
                    double u=z+(w-z)*.47,h=.686+curve(u,SHEER);
                    d.box(s*(curve(u,BEAM)+.002),h,u,.026,.026,.026,OXIDE);
                    d.box(s*(curve(u,BEAM)+.01),h+.051,u,.026,.025,.027,IVORY);
                }
                if(s==1){
                    d.panel(plank(d,-1,z,.023,0),plank(d,-1,w,.023,0),plank(d,1,w,.023,0),plank(d,1,z,.023,0),MIDNIGHT);
                    d.panel(plank(d,-1,z,.22,-.079),plank(d,1,z,.22,-.079),plank(d,1,w,.22,-.079),plank(d,-1,w,.22,-.079),0x743225);
                }
            }
            for(double z:new double[]{-1.422,-.862,.006,.939,1.471}){
                double w=curve(z,BEAM),h=curve(z,SHEER);
                bend(d,brass,.052,s*.235*w,.048+h,z,s*(.79*w+.025),.179+h,z,
                    s*(.975*w+.018),.459+h,z,s*(w+.013),.774+h,z,s*(w-.062),.793+h,z);
                if(fine)for(int j=0;j<3;j++){
                    double y=.278+j*.208;
                    d.box(s*(w*flare(y)+.041),y+h,z,.023,.03,.028,j==0?RUSSET:IVORY);
                }
            }
            for(int j=0;j<4;j++)wave(d,s,-1.407+j*.702,.684,j%2==0?0:.053,fine);
        }
        for(int i=0;i<6;i++){
            double z=-1.162+i*.389;
            d.box(0,.274,z,(curve(z,BEAM)-.142)*2,.075,.378,i%2==0?CEDAR:0x913927);
        }
        for(int s:SIDE){
            double z=s==1?1.43:-1.419,w=s==1?.646:.836;
            d.box(0,.597,z,w,.466,.124,0x753226);
            d.box(0,.796,z,w,.071,.142,brass);
            d.box(0,.707,z+.112*s,w*.591,.105,.352,CEDAR);
            if(s==-1){
                d.box(0,.626,-1.687,.569,.643,.068,0xae4827);
                d.box(0,.934,-1.688,.594,.071,.092,brass);
                d.box(0,.401,-1.688,.564,.241,.08,INK);
            }
        }
        seat(d,.555,brass,fine);
        seat(d,-.583,brass,fine);
    }
    private static void seat(FairPaint d,double z,int brass,boolean fine){
        d.push(0,.557,z);
        d.box(0,-.099,0,.958,.103,.548,0x5a2528);
        d.box(0,-.05,0,.942,.092,.554,CEDAR);
        for(int j=-1;j<=1;j++)d.box(0,-.017,j*.178,.886,.035,.164,j==0?0xc56033:0xe77b39);
        d.push(0,-.101,-.238).tip(-.192);
        d.box(0,.196,0,.91,.45,.068,0x772b23);
        for(int j=-3;j<=3;j++)d.box(.114*j,.215,0,.109,.412,.089,j%2==0?0xbd4922:0xac4022);
        for(int s:SIDE){
            d.box(s*.425,.192,0,.076,.471,.114,brass);
            d.box(s*.424,.434,0,.083,.026,.123,CANDLE);
            if(fine)d.box(s*.426,.337,0,.036,.037,.137,RUSSET);
        }
        d.box(0,.424,0,.793,.041,.094,0xe88542);
        d.pop();
        d.pop();
    }
    // A curling white wake cut into the planks, continuous round
    // the changing beam near the bow. This is the baker's old mark.
    private static final double[] CURL={0,.412,.204,.406,.438,.524,.659,.552,.778,.483,.709,.421,.612,.438,.63,.485};
    private static void wave(FairPaint d,int s,double at,double length,double lift,boolean fine){
        double u=at,v=.399+lift;
        for(int j=2;j<(fine?CURL.length:10);j+=2){
            double x=at+length*CURL[j],y=CURL[j+1]+lift;
            double r=j<10?.033:.019;
            d.panel(plank(d,s,u,v-r,.014),plank(d,s,x,y-r,.014),plank(d,s,x,y+r,.014),plank(d,s,u,v+r,.014),IVORY);
            if(fine)d.panel(plank(d,s,u,v-r-.017,.011),plank(d,s,x,y-r-.017,.011),
                plank(d,s,x,y-r,.01),plank(d,s,u,v-r,.01),0xc79056);
            u=x;v=y;
        }
    }

    /** The ridge is raised both above and below the vane. The two
     * halves get different light, with a darker bevel on the underside. */
    private static final double[] ALONG={0,.32,.715,.898,.974,1};
    private static final double[] WIDTH={.13,.461,.487,.361,.187,0};
    private static final int[] LIGHT={154,197,228,255,238};
    private static void plume(FairPaint d,int c,int vein,double x,double y,double z,
                              double u,double v,double w,double width,double arch,boolean fine){
        double dx=u-x,dz=w-z,len=hypot(dx,dz);
        double nx=-dz*width/len,nz=dx*width/len;
        var top=d.pos(x,y+width*.047,z);
        var low=d.pos(x,y-width*.046,z);
        var l=d.pos(x+nx*.132,y,z+nz*.132);
        var r=d.pos(x-nx*.132,y,z-nz*.132);
        for(int j=fine?1:2;j<ALONG.length;j+=fine?1:3){
            double a=ALONG[j],b=WIDTH[j],thick=b*width*.28;
            double cx=x+dx*a,cy=y+(v-y)*a+arch*sin(PI*a),cz=z+dz*a;
            var m=d.pos(cx,cy+thick,cz);
            var o=d.pos(cx,cy-thick,cz);
            var e=d.pos(cx+nx*b,cy,cz+nz*b);
            var f=d.pos(cx-nx*b,cy,cz-nz*b);
            int lit=tone(c,LIGHT[j-1]);
            d.panel(top,l,e,m,lit);
            d.panel(top,m,f,r,tone(lit,207));
            d.panel(low,o,e,l,tone(lit,155));
            d.panel(low,r,f,o,tone(lit,187));
            if(fine){
                if(j==3 || j==4)d.thread(l,e,width*.021,brighten(c,39));
                if(j<4)d.thread(top,m,width*.028,vein);
            }
            l=e;r=f;top=m;low=o;
        }
    }
    private static void head(FairPaint d,int feathers,boolean fine){
        d.push(0,.944,1.723).tip(.034);
        oval(d,0xdf5014,0,-.256,.008,.24,.371,.311,10);
        oval(d,INK,0,.053,0,.309,.252,.418,12);
        oval(d,0x0d3e87,0,.091,-.256,.281,.196,.291,10);
        oval(d,OCEAN,0,.177,-.051,.262,.185,.379,10);
        for(int s:SIDE){
            d.push(s*.234,.051,.193).yaw(-s*.631).lean(-s*PI/2);
            turn(d,11,MIDNIGHT,-.047,0,-.033,.127,.047,.114,.054,0);
            turn(d,11,FIRE,.044,.097,.069,.086,.075,0);
            rim(d,.063,.077,.02,.011,GOLD,11);
            turn(d,10,MIDNIGHT,.075,.047,.083,.046,.085,0);
            d.box(-.021*s,.087,.026,.029,.009,.033,IVORY);
            d.pop();
            // Pale cheek, lower eye stripe and the swept rear points.
            for(int j=0;j<3;j++){
                beam(d,j==0?0xffdda3:IVORY,.069,.069,s*.263,-.056-j*.019,.169-j*.023,
                    s*(.318-j*.026),.063-j*.044,-.365-j*.031);
                beam(d,j==1?0xffb335:FIRE,.054,.067,s*(.167-j*.031),-.113-j*.051,.296-j*.014,
                    s*(.287-j*.023),-.189-j*.12,-.186);
            }
            beam(d,MIDNIGHT,.081,.066,s*.091,.039,.372,s*.235,.084,.159);
            for(int j=0;j<4;j++){
                double m=j*.037;
                plume(d,j==0?BLUE:j==1?BLUE:j==2?feathers:TEAL,ICE,s*(.222-m),.072+j*.066,
                    .232,s*(.327-.047*j),.048+j*.08,-.577-.048*j,.186,.093,fine);
            }
        }
        for(int s=-1;s<=1;s++)
            plume(d,s==0?feathers:0x0edcea,ICE,s*.081,.115,.391,s*.115,.374,-.473,.179,.138,true);
        // Four tapering planes share a sharp dark bill.
        var tip=d.pos(0,-.081,1.086);
        var bridge=d.pos(0,.128,.306);
        var chin=d.pos(0,-.108,.336);
        for(int s:SIDE){
            var edge=d.pos(s*.121,-.006,.315);
            d.panel(bridge,edge,tip,tip,s<0?0x373462:0x474775);
            d.panel(edge,chin,tip,tip,MIDNIGHT);
            d.thread(edge,tip,.012,INK);
            d.box(s*.077,.077,.341,.065,.063,.104,FIRE);
        }
        d.thread(bridge,tip,.017,0x8e9ccc);
        d.pop();
    }
    private static void wing(FairPaint d,int s,double t,double spread,double roll,int metal,int ink,boolean fine){
        double hinge=.699,stroke=.058*sin(t*.194+.51)+.033*sin(t*.074);
        double beat=sin(PI*spread)*.463;
        double fold=1-spread;
        double bank=s*roll*.0027;
        d.push(s*hinge,.72,.061);
        d.yaw(s*(.111+1.374*fold)).lean(s*(.077+stroke*spread+beat+bank-.323*fold))
            .tip(.237*spread+1.13*fold+.039*cos(t*.193)*spread);
        d.scale(.577+.423*spread,.39+.61*spread,.223+.777*spread);
        double wrist=.468+(.418+.263*sin(t*.194-.745))*spread;
        for(int row=0;row<3;row++){
            int count=(fine?15:10)-row*(fine?3:2);
            double reach=row==0?1:row==1?.812:.617;
            for(int j=0;j<count;j++){
                double a=j/(count-1.);
                double x=.035+1.322*pow(a,1.445);
                double z=.067+.488*sin(a*1.95);
                double y=.031+x*.084+row*.062;
                double u=reach*(.128+3.387*pow(a,1.057));
                double v=reach*(wrist*a*a*a-.319+.284*a)+row*.148;
                double w=-1.02-.931*sin(a*PI)-.069*a*a;
                w=w*reach+row*.265;
                if(row>0){
                    x*=.823;
                    z+=.053;
                    y+=.062;
                    u+=.059;
                }
                double span=(.42+.114*a)*(fine?1:1.348)*(1-row*.098);
                int c=row==0?(j%3==0?0x18256b:j%3==1?0x1b3585:0x24459d):
                    row==1?(j%2==0?ink:tone(ink,220)):(j%2==0?OCEAN:brighten(ink,31));
                plume(d,c,row==0?0x4774ce:row==1?ICE:0x57daff,
                    s*x,y,z,s*u,v,w,span,.143+.034*sin(a*5.01),fine);
            }
        }
        // Shoulder feathers point up the leading edge and cover the
        // pinion roots. The last two flex with the outer wing.
        for(int j=0;j<10;j++){
            double x=j*.166;
            double z=.116+.413*sin(x*1.246);
            double h=.34+x*.019;
            plume(d,j<4?ink:OCEAN,ICE,s*x,h-.104,z-.104,s*(x+.697),h+wrist*x*.091,z-.222*x-.026,.337,.047,fine);
        }
        bend(d,metal,.106,0,.081,.134,s*.252,.286,.295,s*.553,.347,.397,s*.913,.404,.439);
        bend(d,CANDLE,.033,s*.033,.125,.166,s*.244,.33,.324,s*.571,.401,.411,s*.914,.447,.444);
        d.pop();
        d.push(s*.837,.79,.369).lean(-s*PI*.5);
        turn(d,14,OXIDE,-.154,.115,-.12,.168,.043,.181,.071,.142,.071,0);
        rim(d,.048,.183,.074,.026,metal,14);
        turn(d,14,0x632922,.07,.145,.092,.118,.094,0);
        turn(d,12,metal,.091,.082,.113,.086,.144,.059,.151,0);
        d.pop();
    }

    private static void lamp(FairPaint d,double t,int shade,boolean fine){
        turn(d,9,RUSSET,0,.064,.128,.047,.169,.091,.202,.119);
        oval(d,shade,0,.288,0,.118,.138,.118,10);
        rim(d,.289,.126,.021,.005,COPPER,10);
        turn(d,9,GOLD,.411,.059,.434,.129,.472,.06,.531,.037,.533,0);
        for(int i=0;i<5;i++){
            d.push(0,0,0).yaw(i*PI*.4);
            bend(d,RUSSET,.017,0,.178,.076,0,.29,.121,0,.419,.078);
            if(fine)glint(d,.056,.317,.112,.045+.015*sin(t*.346),IVORY);
            d.pop();
        }
    }
    private static void flag(FairPaint d,double t,double length,int paint){
        d.push(0,0,0).tip(-.245);
        turn(d,8,OXIDE,0,.036,.876,.021);
        for(double h:new double[]{.046,.58,.813})rim(d,h,.045,.058,.012,GOLD,8);
        turn(d,8,GOLD,.866,.048,.89,.066,.964,0);
        double last=0,high=.787;
        for(int i=1;i<=14;i++){
            double a=i/14.,v=a*length;
            double x=.129*a*sin(a*8.01-t*.318);
            double y=.79+.063*sin(a*12.06-t*.262)+a*.062;
            double z=(a-1./14)*-length;
            double height=.151*min(1,(1-a)*3.171);
            var p=d.pos(last,high,z);
            var q=d.pos(x,y,-v);
            d.panel(p,q,d.pos(x,y-height,-v),d.pos(last,high-.151*min(1,(1-a+1./14)*3.171),z),
                tone(paint,(int)(208+43*sin(a*12.06-t*.262))));
            d.thread(p,q,.014,brighten(paint,40));
            last=x;high=y;
        }
        d.pop();
    }
    /** The sail loft shows the actual fittings on the ribs of the
     * boat. Empty sockets take up the same space as their final part. */
    static void frame(FairPaint d,double t,double spread,int style,int parts){
        if(parts==15){
            draw(d,t,spread,0,style,false);
            return;
        }
        int brass=dye(JOINTS,style,0),ink=dye(PLUMES,style,2);
        if((parts&8)!=0)hull(d,style,false);
        else{
            d.box(0,.12,.026,.105,.122,3.714,OXIDE);
            for(int s:SIDE){
                for(int i=1;i<STATIONS.length;i++){
                    double a=STATIONS[i-1],b=STATIONS[i];
                    rod(d,0xb47137,.082,s*BEAM[i-1],SHEER[i-1]+.76,a,s*BEAM[i],SHEER[i]+.76,b);
                    if(i%2==0)continue;
                    double h=SHEER[i],w=s*BEAM[i];
                    bend(d,0xeab668,.069,0,.12,b,w*.45,.19+h,b,w*.86,.356+h,b,w,.77+h,b);
                }
            }
            seat(d,.555,OXIDE,false);
            seat(d,-.583,OXIDE,false);
        }
        head(d,ink,false);
        for(int s:SIDE){
            if((parts&1)!=0){
                d.push(s*.648,.87,-.19).lean(PI/2);
                turn(d,10,brass,-.21,.115,-.146,.219,.168,.219,.182,.108,.187,0);
                d.pop();
            }
            if((parts&2)!=0){
                d.push(s*.347,.821,-1.493);
                lamp(d,t,dye(LAMPS,style,1),false);
                d.pop();
            }else d.box(s*.347,.813,-1.493,.321,.082,.286,OXIDE);
            if((parts&4)!=0)wing(d,s,t,spread,0,brass,ink,false);
            else{
                bend(d,0xd19953,.087,.393*s,.789,-.184,1.081*s,.974,.287,2.218*s,1.217,.19,3.614*s,1.418,-.542);
                for(int i=0;i<6;i++){
                    double u=i/5.,x=s*(1.116+u*2.19),y=.985+u*.411,z=.243-.64*u*u;
                    rod(d,i%2==0?OXIDE:0xb17439,.057,x,y,z,x+s*.161,y-.171,z-1.2+.37*u);
                }
            }
        }
    }
    private static void hamper(FairPaint d,int side,int liner,double t,boolean fine){
        int gingham=liner==1?0xde1726:liner==2?0x263ee6:0xf5a01b;
        // A strap at the gunwale bears the rocking load. No change
        // to either seat or to the width of the folded hull.
        d.push(side*.764,.665,-.799).yaw(side*PI/2).tip(.036*sin(t*.198)).scale(.285,.38,.215);
        d.push(0,-.826,0);
        MarketCarving.willow(d,0);
        d.pop();
        d.box(0,.026,0,1.61,.115,1.56,gingham);
        for(int h:SIDE){
            d.box(h*.587,-.331,.772,.174,.892,.076,COAL);
            if(fine){
                d.box(h*.587,-.339,.825,.251,.147,.054,GOLD);
                rod(d,COAL,.14,h*.59,.073,.718,h*.59,.291,-.727);
            }
        }
        d.box(0,-.063,1.013,.853,.379,.087,gingham);
        if(fine)for(int j=0;j<4;j++)
            d.box((j-1.5)*.21,(j%2)*.184-.16,1.065,.206,.185,.028,IVORY);
        if(fine && side>0){
            d.push(.114,.246,.209).lean(-.427).scale(.722);
            MarketCarving.fish(d,false,false,0);d.pop();
        }else{
            d.push(-.113,.23,.142).lean(.428);
            d.box(0,0,0,1.178,.414,.69,0xcc631e);
            if(fine){
                d.box(0,.234,0,1.002,.139,.638,0xffb83c);
                for(int i=0;i<3;i++)d.box(i*.254-.264,.312,0,.102,.041,.446,IVORY);
            }
            d.pop();
        }
        d.pop();
    }
    static void draw(FairPaint d,double t,double spread,double bank,int style,boolean fine){
        int metal=dye(JOINTS,style,0),glass=dye(LAMPS,style,1),ink=dye(PLUMES,style,2);
        hull(d,style,fine);
        head(d,ink,fine);
        for(int s:SIDE){
            if((style&0x60000)!=0)hamper(d,s,style>>>17&3,t,fine);
            wing(d,s,t,spread,bank,metal,ink,fine);
            for(int j=0;j<3;j++){
                plume(d,j==0?BLUE:j==1?OCEAN:ink,ICE,.084*s,.735+.064*j,-1.602,s*(.204+j*.127),
                    1.055+.062*j+.039*sin(t*.198),-2.307+j*.097,.247,.052,fine);
            }
            d.push(s*.347,.821,-1.493);
            lamp(d,t,glass,fine);
            d.pop();
            d.push(s*.178,.802,-1.436);
            flag(d,t+s*3.54,s==1?1.133:.901,s==1?RED:0xc91328);
            d.pop();
            if((style&65536)!=0){
                d.push(s*.382,.839,-1.348).scale(.71);
                flag(d,t+s*4.2,1.18,s==1?0xffb633:ink);
                d.pop();
            }
        }
    }
}
