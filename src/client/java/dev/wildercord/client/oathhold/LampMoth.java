package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static dev.wildercord.client.oathhold.Enamel.glint;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import org.joml.Vector3f;

/** Two leaded fans per side. The window in the upper wing holds the
 * sun, the one below holds the river. The hindwing streamers lag the
 * weight of the glass. Both faces have to work from the pews. */
final class LampMoth {
    private LampMoth(){}
    private static final int LEAD=0x20113c,VERDIGRIS=0x087c9c,LEAF=0xc1ffcd,
        EMBER=0xff8528,SUN=0xffcd49,VELVET=0x5b165b,PIPE=0x672b2b,FIREFLY=0xfffed5;
    private static final double[] FORE={
        .046,.012, .094,.21, .314,.476, .496,.607, .69,.711, .914,.806,
        1.17,.824, 1.074,.714, 1.124,.648, 1.02,.509, 1.071,.452,
        .944,.306, .984,.237, .85,.121, .869,.059, .683,-.037, .393,-.087, .124,-.075
    };
    private static final double[] HIND={
        .05,-.049, .29,.026, .61,.029, .796,-.025, .711,-.16,
        .766,-.237, .644,-.338, .673,-.428, .532,-.477, .411,-.633,
        .303,-.491, .221,-.515, .124,-.418, .057,-.279
    };
    // Radial bands have a shallow bow, rising towards the iris.
    private static final double[] RINGS={1,.902,.868,.673,.629,.405,.317,.249,.189,0};
    private static final double[] SMALL={1,.868,.511,.299,.16,0};
    private static void fan(FairPaint d,boolean top,int a,int b,boolean fine){
        double[] cut=top?FORE:HIND,levels=fine?RINGS:SMALL;
        double u=top?.622:.374,v=top?.341:-.261;
        int n=cut.length/2;
        var outer=new Vector3f[n];
        var inner=new Vector3f[n];
        for(int k=0;k<levels.length;k++){
            double r=levels[k];
            double z=.064*(1-r*r);
            for(int j=0;j<n;j++)inner[j]=d.pos(u+(cut[2*j]-u)*r,v+(cut[2*j+1]-v)*r,z);
            for(int j=0;k>0 && j<n;j++){
                int m=(j+1)%n;
                int c=fine?switch(k){
                    case 1->j%2==0?LEAD:VELVET;
                    case 2,6->j%3==0?FIREFLY:SUN;
                    case 3->j%3==1?EMBER:j%3==0?b:a;
                    case 4->LEAD;
                    case 5->j%3==0?brighten(a,51):j%2==0?a:tone(a,189);
                    case 7->LEAD;
                    case 8->top?EMBER:LEAF;
                    default->LEAD;
                }:switch(k){case 1,4->LEAD;case 2->j%2==0?a:b;case 3->SUN;default->FIREFLY;};
                d.panel(outer[j],outer[m],inner[m],inner[j],c);
                d.panel(inner[j],inner[m],outer[m],outer[j],c);
                if(k==1 || (fine && k==4))d.thread(outer[j],outer[m],k==1?.011:.007,k==1?SUN:LEAD);
                if(fine && k<6 && k>1 && (j%2==0 || k==3)){
                    d.thread(outer[j],inner[j],.0081,j%4==2?SUN:LEAD);
                }
                if(fine && k==3 && j%2==1){
                    var p=new Vector3f(outer[j]).add(outer[m]).add(inner[j]).add(inner[m]).mul(.25F);
                    d.thread(new Vector3f(p).add(0,.018F,0),new Vector3f(p).add(0,-.018F,0),.009,FIREFLY);
                }
            }
            var tmp=outer;outer=inner;inner=tmp;
        }
        if(!fine)return;
        for(int s:SIDE){
            glint(d,u,v,.064+.006*s,top?.092:.061,FIREFLY);
            for(int i=1;i<6;i++){
                double phi=PI*.23*i+.082;
                double r=top?.12:.077;
                d.box(u+r*cos(phi),v+r*.68*sin(phi),.064+.009*s,.015,.017,.011,FIREFLY);
            }
        }
    }

    private static void plume(FairPaint d,int a,double t,boolean fine){
        double x=.413,y=-.530,z=.013;
        int n=fine?9:4;
        for(int i=1;i<=n;i++){
            double f=i/(double)n;
            double xx=.413+f*(.11+.126*sin(t*.137-2.1*f))+.056*sin(6.1*f);
            double yy=-.53-.482*f;
            double zz=.013+.18*f*cos(t*.157-2.01*f);
            double w=.025+abs(f-.71)*.025;
            d.line(x,y,z,xx,yy,zz,w*1.43,LEAD);
            for(int s:SIDE)d.line(x,y,z+s*.009,xx,yy,zz+s*.009,w*.89,i==1?SUN:a);
            x=xx;y=yy;z=zz;
        }
        if(fine){
            oval(d,PIPE,x,y,z,.049,.084,.048,7);
            oval(d,SUN,x,y,z,.039,.054,.062,6);
            glint(d,x,y-.109,z,.053,FIREFLY);
        }
    }
    static void winged(FairPaint d,double t,int tint,double spread,boolean fine){
        double wing=(.506+.436*cos(.146*t))*(1-spread*.695);
        double hind=(.383+.329*cos(.146*t-.77))*(1-spread*.71);
        for(int s:SIDE){
            d.push(.043*s,-.027,-.042).scale(s,1,1).yaw(hind).lean(.033*sin(t*.149-.77));
            fan(d,false,VERDIGRIS,tint,fine);
            plume(d,tint,t,fine);
            d.pop();
            d.push(.042*s,.011,.062).scale(s,1,1).yaw(wing).lean(.074*sin(t*.146));
            fan(d,true,tint,0x24cede,fine);
            d.pop();
        }
        // A stack of little fired beads on a tapered brass pin.
        if(!fine){
            oval(d,PIPE,0,-.101,.07,.099,.41,.103,5);
            oval(d,CANDLE,0,.104,.089,.129,.128,.129,5);
            return;
        }
        turn(d,9,PIPE,-.473,.019,-.394,.052,-.148,.09,.071,.103,.198,.046);
        for(int i=0;i<7;i++){
            double y=-.107-.049*i;
            double r=.108-.0092*i;
            oval(d,i%2==0?GOLD:VELVET,0,y,0,r,.048,r,8);
            d.box(0,y,r,.044,.042,.037,FIREFLY);
        }
        glint(d,0,-.522,.011,.086,FIREFLY);
        for(int s:SIDE){
            for(int j=0;j<3;j++){
                double y=.005-.069*j;
                double x=.139+.028*j,wave=.043*cos(t*.134+j);
                bend(d,PIPE,.023,.04*s,y,0,x*s,y+.056,.119,(x+.052)*s,y-.139+wave,.164);
            }
            // Dish-shaped combs flare out to the left and right.
            double x=.031,y=.178,z=.058;
            for(int j=1;j<=9;j++){
                double f=j/9.0;
                double xx=.031+.244*f*f;
                double yy=.178+.299*sin(1.978*f);
                double zz=.058+.166*f+.057*f*cos(t*.102);
                rod(d,GOLD,.019,x*s,y,z,xx*s,yy,zz);
                if(j>2)d.line(x*s,y,z,(x-.033)*s,y+.076,z,.013,FIREFLY);
                x=xx;y=yy;z=zz;
            }
            glint(d,x*s,y,z,.043,FIREFLY);
        }
        oval(d,CANDLE,0,.036,.056,.153,.139,.117,8);
        oval(d,PIPE,0,.154,.089,.107,.094,.119,8);
        for(int s:SIDE){
            oval(d,LEAD,.074*s,.17,.17,.049,.068,.063,7);
            oval(d,FIREFLY,.073*s,.188,.228,.023,.029,.024,5);
        }
        glint(d,0,.026,.183,.079,FIREFLY);
    }
}
