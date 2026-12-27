package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.BlueThread;
import dev.wildercord.world.sites.oathhold.FairDay;
import dev.wildercord.world.sites.oathhold.SevenStreets;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.SevenStreets.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Hands are sampled from the same pose that goes to the renderer.
 * Even halfway through a spin the tied ends belong to the dancers. */
record Procession(double t,int bits,Vector3f a,Vector3f b){
    private static final int BLUE_SILK=0x244ffc,CREAM=0xfff7df,BERRY=0xe6193f;
    static Procession begin(LevelRenderContext context,Player p,double time,int bits){
        double t=time-BlueThread.start(p);
        if(t<0 || t>=LAST)return null;
        if((bits&PRIVATE)==0){
            int i=0;
            for(var seat:SevenStreets.guests(BlueThread.seats(p))){
                int s=i%2==0?1:-1;
                double x=s*4.674,z=2.435+2.111*(i/2);
                double look=toDegrees(atan2(-x,5-z));
                Guests.invite(context,seat,x,13,z,look,t,false);
                i++;
            }
        }
        return new Procession(t,bits,Guests.dance(context,true,t),Guests.dance(context,false,t));
    }
    static void story(FairDay fair,FairPaint d,double t,int bits){
        int thread=(bits&SCARLET)!=0?BERRY:GOLD;
        if(fair==FairDay.LOOM && (bits&BLUE)!=0){
            for(int i=0;i<7;i++){
                double x=(i-3)*.107;
                d.push(x,13.936,-1.461).tip(.106*sin(.077*t));
                int ink=abs(i-3)==3 && (bits&WOVEN)!=0?thread:BLUE_SILK;
                bend(d,ink,.114,0,0,0,0,-.237,.19,0,-.659,.216,0,-1.178,.311+.054*sin(t*.121+i*.219));
                if(i==1 || i==5){
                    double u=i==1?-.018:.018;
                    bend(d,GOLD,.019,u,-.214,.247,u,-.66,.277,u,-1.128,.368+.048*sin(t*.121+i*.219));
                }
                if(i==0 || i==6)for(int j=0;j<5;j++){
                    d.push(0,-.286-j*.166,.261+j*.022).lean(PI*.25);
                    d.box(0,0,0,.047,.047,.022,CANDLE);
                    d.pop();
                }
                if(i==3){
                    bend(d,GOLD,.024,-.086,-.931,.383,.037,-.694,.337,.047,-.481,.294);
                    oval(d,GOLD,.047,-.484,.303,.141,.193,.024,9);
                    oval(d,0x178999,.047,-.464,.332,.118,.154,.019,9);
                    oval(d,0x152079,.047,-.489,.353,.076,.097,.014,9);
                    oval(d,CANDLE,.029,-.463,.369,.031,.036,.011,7);
                    for(int k=0;k<3;k++)for(int s=-1;s<=1;s+=2)
                        rod(d,GOLD,.021,-.061+k*.031,-.88+k*.063,.379-k*.02,s*.164,-.776+k*.063,.369-k*.02);
                }
                d.pop();
            }
        }
        if(fair==FairDay.CAKE && (bits&BAKER)!=0){
            d.push(0,28.031,2).yaw(.372*sin(t*.041));
            turn(d,18,GOLD,-.024,0,.016,.516,.046,.527,.046,0);
            turn(d,16,CREAM,.049,0,.05,.396,.273,.389,.288,0);
            rim(d,.129,.391,.052,.008,portions(bits,1)>1?OXIDE:portions(bits,0)>1?0xff7c25:GOLD,16);
            if((bits&SWANS)!=0)carriage(d,thread,t);
            d.pop();
        }
        if(fair==FairDay.ORCHARD && (bits&TREE)!=0){
            for(int i=0;i<7;i++){
                double x=(i-3)*1.223;
                double y=17.832+.763*(i-3)*(i-3)/9;
                d.push(x,y,1.795).lean(.052*sin(.071*t+i)).scale(.492);
                d.line(0,1.91,0,0,.81,0,.023,thread);
                Firelight.lantern(d,t+i*31,false);
                d.pop();
            }
        }
    }

    private static void carriage(FairPaint d,int thread,double t){
        for(int j=0;j<15;j++){
            double a=j*2*PI/15;
            double u=.38*sin(a),v=.38*cos(a);
            oval(d,j%3==0?BERRY:CREAM,u,.231,v,.061,.084,.061,6);
            if(j%3==0)oval(d,GOLD,1.129*u,.231,1.129*v,.019,.023,.019,5);
        }
        d.box(0,.357,0,.499,.042,.294,GOLD);
        d.box(0,.426,0,.454,.127,.256,thread);
        for(int s=-1;s<=1;s+=2){
            for(int k=-1;k<=1;k+=2){
                d.push(s*.159,.344,k*.151).tip(PI/2);
                turn(d,9,OXIDE,-.02,0,-.019,.071,.019,.071,.02,0);
                turn(d,9,GOLD,-.024,0,-.022,.052,.022,.052,.024,0);
                d.pop();
                d.box(s*.201,.544,k*.119,.021,.19,.023,GOLD);
                oval(d,CANDLE,s*.204,.744,k*.123,.027,.032,.027,6);
            }
            d.box(0,.44,s*.132,.132,.152,.021,BLUE_SILK);
            d.box(0,.44,s*.146,.054,.074,.016,CREAM);
            d.box(0,.602,s*.159,.49,.039,.032,GOLD);
        }
        for(int i=-3;i<=3;i++){
            d.push(i*.069,.628,0);
            bend(d,i%2==0?BLUE_SILK:CREAM,.071,0,-.022,-.156,0,.068,-.085,0,.088,0,0,.068,.085,0,-.022,.156);
            d.pop();
        }
        for(int s=-1;s<=1;s+=2){
            d.push(0,0,0).yaw(s*PI/2);
            tassel(d,thread,.118,.613,.246,.145,.119*sin(t*.1));
            d.pop();
            d.box(s*.156,.809,0,.012,.239,.013,GOLD);
            d.box(s*.218,.877,0,.124,.082,.022,thread);
            d.box(s*.218,.877,0,.034,.04,.031,CREAM);
        }
    }

    void ribbons(FairPaint d){
        int edge=(bits&SCARLET)!=0?BERRY:GOLD;
        double stretch=a.distance(b);
        double slack=.089+max(0,2.784-stretch)*.186;
        var prev=a;
        for(int i=1;i<=27;i++){
            double f=i/27.;
            double shape=sin(f*PI);
            float y=(float)(-slack*shape+.062*shape*sin(t*.213-f*12));
            float z=(float)(.079*shape*sin(t*.189+f*11));
            var next=new Vector3f(a).lerp(b,(float)f).add(0,y,z);
            d.thread(prev,next,.049,BLUE_SILK);
            d.line(prev.x,prev.y+.038,prev.z,next.x,next.y+.038,next.z,.012,edge);
            if(i%3==1)d.box(next.x,next.y,next.z+.044,.039,.049,.038,CANDLE);
            prev=next;
        }
        for(int j=0;j<2;j++){
            var end=j==0?a:b;
            d.push(end.x,end.y,end.z);
            oval(d,edge,0,0,0,.074,.069,.074,8);
            tassel(d,BLUE_SILK,0,-.019,0,.369,.233*sin(t*.149+j*3));
            d.pop();
        }
        // Paper wishes lift on the turn. In the private ceremony each
        // carries one of the seven letters in place of its writer.
        double up=step(t,365,484);
        if((bits&PRIVATE)!=0 || up>0)for(int j=0;j<7;j++){
            double angle=PI*(.943+(j+.5)*1.114/7)+up*(3.151+PI*j/7);
            double r=3.761+1.177*up;
            double x=cos(angle)*r,z=5+sin(angle)*r;
            double y=15.619+.196*cos(t*.077+j)+up*(3.673+.52*(j%3));
            d.push(x,y,z).yaw(-PI*.5-angle).lean(.168*sin(t*.19+j));
            d.box(0,0,0,.398,.218,.043,CREAM);
            d.box(0,.004,.031,.071,.227,.013,BLUE_SILK);
            d.box(0,0,.051,.074,.074,.019,edge);
            d.line(0,.132,0,0,.361,0,.009,edge);
            d.push(0,.591,0).scale(.488);
            Firelight.lantern(d,t+57*j,false);
            d.pop();
            d.pop();
        }
        for(int j=0;j<56;j++){
            double h=(j*37%87+t*(j%3==0?.417:.608))%87/87.;
            double alpha=2*PI*j*.618+t*.013;
            double r=1.596+(j%7)*.52;
            double x=cos(alpha)*r+.327*cos(t*.081+j*7),z=5+sin(alpha)*r;
            int petal=j%5==0?edge:j%4==0?0xff4a51:j%2==0?0xff938d:CREAM;
            d.push(x,13.094+(1-h)*5.183,z).yaw(alpha).lean(t*.12+j*5);
            d.box(0,0,0,.051,.089,.033,petal);
            d.pop();
        }
    }
}
