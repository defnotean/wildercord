package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** The crane flies along local -Z. A hollow paper body on a bamboo
 * keel. Both arm bones, the wrist, overlapping primaries and tail
 * respond to different parts of the stroke. The neck counters the bob.
 * Distances here are blocks before the scale of the particular bird. */
final class RedCrown {
    private RedCrown(){}
    private static final int COAL=0x171633,MOON=0xddd4ea,INK=0x323565,SHINE=0x8189bf;
    static void fly(FairPaint d,double t,double bank,int detail,boolean blue){
        double beat=2*PI*t/33;
        double up=sin(beat),shed=sin(beat-1.12),nod=.119*cos(beat-.86);
        int cut=blue?PEACOCK:CLARET,thread=blue?JADE:VERMILION;
        int n=detail<1?7:11;
        d.preserveFaces();
        d.push(0,-.083*up,0).tip(.057*cos(beat)).lean(bank);
        // Keeled belly and a curved band of brass at the throat.
        oval(d,SNOWCAP,0,0,0,.312,.319,.802,n);
        oval(d,SILK,0,-.053,-.39,.272,.251,.454,n);
        d.push(0,0,-.538).tip(PI*.5);
        rim(d,0,.267,.079,.012,cut,9);
        rim(d,-.041,.261,.017,.003,HONEY,9);
        d.pop();
        // Side elevation. Turning the frame puts the cross cuts of
        // the tube across the neck, from root to the base of the bill.
        d.push(0,0,-.583).yaw(PI/2).lean(nod*.51);
        stem(d,COAL,.9,n, -.12,.038,0,.19,.16,.053,0,.187,.341,.174,0,.137,
             .554,.333,0,.098,.818,.376,0,.114,1.065,.36,0,.14);
        stem(d,SNOWCAP,1.034,n, .052,.143,0,.104,.222,.207,0,.091,.36,.307,0,.066,
             .569,.419,0,.061,.813,.471,0,.062,1.058,.449,0,.108);
        d.push(1.141,.393,0).lean(-nod*.49+.046*cos(t*.08)).tip(-bank*.806);
        oval(d,COAL,0,0,0,.231,.151,.141,n);
        oval(d,SNOWCAP,-.034,.067,0,.191,.111,.148,n);
        oval(d,VERMILION,.019,.136,0,.126,.069,.095,n);
        stem(d,HONEY,.71,7,.134,-.003,0,.063,.281,-.019,0,.048,.737,-.053,0,.003);
        if(detail>0)stem(d,RIM,.8,6,.151,-.044,0,.041,.276,-.055,0,.03,.65,-.054,0,.004);
        for(int s:SIDE){
            oval(d,HONEY,.062,.038,.135*s,.064,.058,.016,7);
            oval(d,LEAD,.069,.042,.153*s,.046,.043,.014,6);
            if(detail>0){
                d.box(.082,.06,.168*s,.023,.017,.007,WHITE_INK);
                d.box(.029,.175,.049*s,.059,.013,.019,CORAL);
            }
        }
        d.pop();d.pop();

        for(int s:SIDE){
            d.push(0,0,0).scale(s,1,1);
            // Trailing legs. The suspended lamp is tied to a small
            // ornament on the keel rather than to either foot.
            double knee=.019*cos(beat-1.014)+.038*s;
            rod(d,COAL,.052,.108,-.132,.226,.117,-.216,1.165);
            rod(d,INK,.037,.117,-.216,1.165,.153,-.277+knee,2.003);
            if(detail>0){
                rod(d,HONEY,.048,.143,-.259+knee*.82,1.842,.148,-.266+knee*.91,1.901);
                for(int j=-1;j<=1;j++)rod(d,COAL,.019,.153,-.277+knee,1.999,.154+j*.045,-.302+knee,2.141);
            }
            d.push(.041,.056,.369).tip(.024+.114*shed).yaw(.068*s*bank);
            for(int j=0;j<(detail==0?2:4);j++){
                vane(d,j==0?SNOWCAP:MOON,.028*j,.079-.014*j,0,.066+.11*j,-.044*j,1.128-.046*j,.191,.042,false);
            }
            d.pop();
            wing(d,beat,detail,cut,thread);
            d.pop();
        }
        d.pop();
    }
    private static final int WHITE_INK=0xfffefc;
    static void wing(FairPaint d,double b,int detail,int cut,int thread){
        double push=sin(b),load=sin(b-.73),twist=cos(b-1.47);
        double drive=.142+.598*push+.087*sin(2*b+.076);
        double elbow=.249*load-.161*push;
        double wrist=.302*sin(b-1.37)-.13*load-.146;
        d.push(.202,.061,-.252).lean(drive).yaw(-.223-.19*max(0,cos(b)));
        double breadth=detail==0?.39:.235;
        int rows=detail==0?4:7;
        for(int i=0;i<rows;i++){
            double u=i/(rows-1.);
            vane(d,i%2==0?SNOWCAP:MOON,u*.893-.094,.041,0,.36+.868*u,-.086,.82-.193*u,breadth,.065,false);
        }
        beam(d,MOON,.102,.146,-.059,.015,0,.907,.031,0);
        beam(d,HONEY,.028,.04,.063,.068,-.061,.871,.071,-.06);
        d.push(.855,.018,0).lean(elbow).yaw(.56+.225*load).tip(.147*twist);
        // The long outer feathers fan on the power stroke. A second
        // shorter layer covers their roots when the wing folds.
        d.push(.68,.015,.007).lean(wrist).yaw(.068+.239*twist);
        int count=detail==0?6:10;
        for(int i=0;i<count;i++){
            double f=i/(count-1.);
            double a=-.115+f*(1.427+.134*twist);
            double len=1.275+.369*sin((f+.079)*PI)-.551*f;
            double x=.357-.746*f;
            int ink=f>.53?COAL:i%3==0?SNOWCAP:MOON;
            vane(d,ink,x,.014-.047*f,0,x+cos(a)*len,.233*f+.34*twist-.061,sin(a)*len,
                detail==0?.35:.238,.047,detail>1);
        }
        d.pop();
        for(int i=0;i<rows;i++){
            double u=i/(rows-1.);
            vane(d,i%2==0?SNOWCAP:MOON,-.096+.93*u,.049,0,.125+1.183*u,.063*twist,.862-.425*u,breadth,.08,false);
            if(detail>0){
                vane(d,i%2==0?cut:thread,.116+.084*i,.064,.03,.28+.129*i,.118,.325-.11*u,.144,.035,false);
                if(detail==2)rod(d,HONEY,.012,.11+.083*i,.104,.04,.28+.129*i,.135,.32-.11*u);
            }
        }
        beam(d,SNOWCAP,.105,.113,0,0,0,.884,.022,0);
        beam(d,HONEY,.034,.042,0,.044,-.054,.862,.052,-.044);
        d.pop();d.pop();
    }

    /** A rolled ridge and two curved edges. The broad dimension is
     * in the wing plane and the tip bends independently of the root. */
    static void vane(FairPaint d,int c,double x,double y,double z,double u,double v,double w,
                     double width,double r,boolean stitch){
        double dx=u-x,dz=w-z,s=width/max(1e-4,hypot(dx,dz));
        double ox=dz*s,oz=-dx*s;
        var a=d.pos(x,y,z);
        var b=d.pos(u,v,w);
        double h=x+dx*.43,k=y+(v-y)*.43,l=z+dz*.43;
        var top=d.pos(h,k+r,l);var bottom=d.pos(h,k-r,l);
        for(int j:SIDE){
            var p=d.pos(x+dx*.251+ox*j*.59,y+(v-y)*.25,z+dz*.25+oz*j*.59);
            var q=d.pos(x+dx*.706+ox*(j*.392+.12),y+(v-y)*.707,z+dz*.707+oz*(j*.392+.12));
            int tint=j>0?c:tone(c,207);
            var front=j>0?top:bottom;
            var back=j>0?bottom:top;
            d.panel(a,p,q,front,tint);
            d.panel(front,q,b,b,brighten(tint,37));
            d.panel(a,back,q,p,tone(tint,202));
            d.panel(back,b,b,q,tint);
        }
        if(stitch){
            d.thread(top,b,.0092,c==COAL?SHINE:0xecc48a);
            d.thread(bottom,b,.0071,c==COAL?INK:ASH);
        }
    }
}
