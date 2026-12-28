package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.FeatherPass;
import dev.wildercord.world.sites.oathhold.FestivalStage;
import dev.wildercord.world.sites.oathhold.SunTroupe;
import org.joml.Vector3f;

/** A hollow lacquer mask over a striped, flexible mantle. Local -Z
 * points through the nose. The two ends of the cloth follow the
 * actual performers, including a shorter step in a tight turn. */
final class NewYearLion {
    private NewYearLion(){}
    private static final int LACQUER=0xca1324, CINNAMON=0x86192b, CREAM=0xfff4cc, SMOKE=0x25162c;
    static double fore(double t){return 31.2+2.9*SunTroupe.roar(t)-5.576*SunTroupe.sit(t)+1.92*SunTroupe.stride(t);}
    private static double high(double t,double u){
        double bow=SunTroupe.sit(t-5*u);
        return 27.964+3.543*pow(1-u,2)-4.556*bow+1.842*SunTroupe.stride(t-u*9)+
            sin(PI*u)*(.926+1.528*sin(t*.172-u*PI));
    }
    private static Vector3f coat(FairPaint d,double t,double width,double len,double u,double theta){
        double y=high(t,u);
        double x=cos(theta)*width*(1-.089*u);
        double k=sin(theta);
        double z=2.161+len*u;
        return d.pos(x,y+(k<0?16.575:7.582)*k,z);
    }
    private static void robe(FairPaint d,double t,double len,int detail){
        int m=detail==0?6:12,n=detail==0?8:16;
        Vector3f[] prev=new Vector3f[n+1],next=new Vector3f[n+1];
        for(int i=0;i<=m;i++){
            double u=i/(double)m;
            double w=9.382+.443*cos(i*PI)+.724*sin(PI*u);
            for(int j=0;j<=n;j++){
                double theta=PI*(-.46+1.92*j/n);
                next[j]=coat(d,t,w,len,u,theta);
            }
            if(i>0)for(int j=1;j<=n;j++){
                int c=i%3==1?CINNAMON:i%3==2?LACQUER:FIRE;
                if(j==n/2 || j==n/2+1)c=i%2==0?HONEY:VERMILION;
                if(j<3 || j>n-2)c=(i&1)==0?GOLD:CREAM;
                d.panel(prev[j-1],next[j-1],next[j],prev[j],c);
            }
            var q=prev;prev=next;next=q;
        }
        for(int s:SIDE){
            int count=detail==0?4:8;
            for(int j=0;j<count;j++){
                double f=(j+.5)/count,z=len*f+1.83,y=high(t,f),w=8.668-.668*f;
                double sway=sin(t*.182-j*.927);
                beam(d,(j&1)==0?GOLD:FIRE,1.664,len/count+1.123,s*w,y+2.622,z,s*(w+1),y-4.615,z+1.639);
                beam(d,CREAM,1.661,len/count+.522,s*(w+1),y-4.219,z+1.714,s*(w+.735),y-6.746,z+1.957);
                d.push(s*(w+.105),y-7.092,z+1.343).tip(.182*sway);
                d.box(0,-2.522,0,1.383,6.573,len/count+.041,LACQUER);
                d.box(.155*s,-5.171,0,1.431,1.392,len/count+.04,HONEY);
                d.box(0,-6.921,0,1.166,2.735,len/count*.736,CREAM);
                d.pop();
                if(detail==2){
                    d.push(s*(w+1.331),y-1.016,z+1.337).lean(-s*PI/2);
                    rim(d,.122,1.121,.625,.335,INDIGO,7);
                    rim(d,.627,.672,.519,.225,JADE,6);
                    d.pop();
                }
            }
        }
        var rump=high(t,1);
        d.push(0,rump-2.946,len+1.437).tip(.12);
        oval(d,VERMILION,0,0,0,8.895,10.861,8.827,9);
        for(int k=0;k<4;k++){
            double a=sin(.16*t+k*.845);
            oval(d,(k&1)==0?FIRE:HONEY,1.271*a*k,2.381*k,6.289+1.58*k,3.511,2.364,2.945,7);
        }
        d.pop();
    }

    private static void eye(FairPaint d,int s,double t,int lod){
        double f=SunTroupe.beat(t);
        double blink=max(span(f,50,53,54,58),span(f,245,247,249,253));
        if(s==1)blink=max(blink,span(f,285,290,300,304));
        double k=1-.937*blink;
        d.push(7.691*s,4.376,-8.573).yaw(-.317*s);
        // The lid closes over all three rings at once. The pupil
        // and its ivory speck still shift under the brow as it opens.
        d.push(0,0,0).tip(-PI/2);
        turn(d,12,CINNAMON,-2.238,4.434,.381,5.441,1.128,5.263);
        rim(d,1.085,5.602,.845,.383,GOLD,12);
        d.pop();
        d.push(0,0,-1.43).scale(1,k,1);
        d.push(0,0,0).tip(-PI/2);
        int n=lod==0?8:14;
        rim(d,0,4.966,1.449,.671,CREAM,n);
        rim(d,1.303,3.96,1.123,.571,SMOKE,n);
        rim(d,2.148,3.404,.504,.283,JADE,n);
        d.push(-.429*s+.419*sin(t*.103),2.421,.233*cos(t*.177));
        rim(d,.02,2.804,1.141,.518,LEAD,n);
        d.box(-.826,1.135,-1.326,1.473,.33,1.164,SNOWCAP);
        d.box(1.249,1.067,.736,.662,.323,.74,CANDLE);
        d.pop();
        d.pop();
        d.pop();
        double raise=SunTroupe.roar(t)*1.239+.538*s*sin(t*.183)-2.34*blink;
        d.push(0,4.729+raise,-2.919).lean(s*(.236+.14*cos(t*.243)));
        beam(d,CINNAMON,3.833,2.962,-4.621*s,0,.253,5.053*s,.027,1.524);
        for(int i=0;i<5;i++){
            double v=i/4.;
            double x=s*(8.728*v-3.894),y=.907*sin(PI*v);
            d.push(x,y,v*.892).lean(-s*(.639+.497*v));
            d.box(0,1.628,0,2.719,4.758-v*1.253,3.282,i%2==0?CREAM:SNOWCAP);
            d.pop();
        }
        d.pop();
        if(blink>.32)d.box(0,0,-4.434,8.845,.772,.208,SMOKE);
        d.pop();
    }
    private static void cheek(FairPaint d,int s,double t,int lod){
        d.push(10.624*s,-.623,-2.981).yaw(-s*.911);
        d.push(2.856*s,7.735,4.699).lean(s*(-1.039+.293*sin(.414*t+s)));
        oval(d,VERMILION,0,3,0,4.257,6.042,2.354,8);
        oval(d,HONEY,0,3.653,-1.48,3.208,4.252,1.384,8);
        oval(d,CLARET,0,3.751,-2.294,1.927,2.851,1.043,7);
        d.pop();
        for(int j=0;j<5;j++){
            double z=1.38-j*1.128,y=4.823-j*2.354;
            d.push(0,y,z).yaw(-s*.641).lean(-s*(1.278+.285*j));
            d.box(0,2.983,0,3.379,7.466,3.322,j%2==0?SNOWCAP:SILK);
            if(lod>0)d.box(0,5.341,-1.784,2.132,1.441,.874,FIRE);
            d.pop();
        }
        d.push(1.045*s,-1.731,-2.134).tip(-PI/2);
        rim(d,-.029,3.729,1.167,.685,CINNAMON,9);
        rim(d,.848,2.857,.972,.507,HONEY,8);
        rim(d,1.783,1.984,.784,.27,MOSS,8);
        d.pop();
        if(lod>0)tassel(d,LACQUER,2.214*s,-4.753,-1.533,7.474,1.124*sin(t*.239+s));
        d.pop();
    }
    private static void chin(FairPaint d,double t,int lod){
        double mouth=.146+.584*SunTroupe.roar(t)+.092*(1+sin(.29*t));
        d.push(0,-4.558,-3.64).tip(-mouth);
        d.box(0,-1.693,-5.154,15.334,2.315,10.763,CINNAMON);
        d.box(0,-1.496,-10.461,16.462,1.585,1.433,GOLD);
        d.box(0,-.269,-6.752,12.813,.751,6.526,CORAL);
        for(int s:SIDE)d.box(6.322*s,.686,-8.886,1.668,2.694,1.569,CREAM);
        int m=lod==0?2:4;
        for(int i=-m;i<=m;i++){
            double sway=sin(.164*t+.418*i);
            double x=i*6.893/m;
            double h=9.753-3.068*abs((double)i/m);
            d.push(x,-2.499,-9.884).tip(.191+.165*sway).lean(.026*i);
            d.box(0,-h*.5,0,7.827/m,h,.893,(i&1)==0?CREAM:SILK);
            if(lod>0)d.box(0,.067,.021,7.871/m,1.426,1.348,LACQUER);
            d.pop();
        }
        d.pop();
    }
    private static void mask(FairPaint d,double t,int lod){
        double r=SunTroupe.roar(t),bow=SunTroupe.sit(t);
        d.push(0,fore(t),-.849).yaw(.196*sin(t*.105)).tip(.236*r-.354*bow)
            .lean(.086*sin(t*.241)+.158*bow);
        oval(d,LACQUER,0,1.278,0,13.323,11.67,10.831,lod==0?8:13);
        d.box(0,-3.189,-4.257,19.622,6.883,11.126,CINNAMON);
        chin(d,t,lod);
        for(int s:SIDE){
            cheek(d,s,t,lod);
            eye(d,s,t,lod);
            d.box(6.3*s,-4.774,-10.468,1.631,2.383,1.423,CREAM);
            oval(d,FIRE,3.344*s,-.504,-10.247,5.092,2.854,3.872,9);
            oval(d,LEAD,2.264*s,-.86,-13.695,1.382,1.029,.727,7);
            bend(d,SNOWCAP,1.089,1.356*s,-2.678,-13.219,5.132*s,-3.837,-13.733,
                10.338*s,-3.053,-12.059,13.165*s,-.496,-9.422);
        }
        for(int j=-2;j<=2;j++)d.box(j*1.687,-4.414,-11.627,1.529,1.393,1.194,SNOWCAP);
        d.push(0,9.992,-7.827).tip(-PI/2+.313);
        rim(d,-.285,4.198,1.725,.951,GOLD,10);
        rim(d,1.345,2.937,.947,.453,PEACOCK,10);
        rim(d,2.099,2.232,.719,.342,JADE,10);
        if(lod>0)glint(d,-.003,3.244,-.077,1.674,SNOWCAP);
        d.pop();
        stem(d,GOLD,1.958,7,0,10.795,-.126,3.069,0,14.732,1.947,2.424,
            0,16.336,5.278,1.885,0,15.83,8.924,.264);
        if(lod>0){
            for(int s:SIDE){
                for(int k=0;k<3;k++){
                    d.push(s*(5.17+k*1.639),9.529-k*.545,3.036+k*1.409)
                        .lean(-.319*s).tip(.455+.16*sin(t*.342+k));
                    shard(d,k==1?VERMILION:HONEY,SILK,0,0,0,.259*s,5.718-k,2.641,1.841,.834,lod>1);
                    d.pop();
                }
            }
        }
        d.pop();
    }
    static void paint(FairPaint d,double age,double length,int lod){
        double t=SunTroupe.beat(age);
        d.push(0,16*SunTroupe.jump(t),0);
        robe(d,t,length,lod);
        mask(d,t,lod);
        d.pop();
    }
}
