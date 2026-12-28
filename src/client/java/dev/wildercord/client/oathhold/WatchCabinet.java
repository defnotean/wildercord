package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import net.minecraft.util.LightCoordsUtil;

/** Carved fronts and shelf contents. Faces lie on z=0 and look
 * toward positive z. The cabinet itself is always solid masonry. */
final class WatchCabinet {
    private WatchCabinet(){}
    static final int WALNUT=0x351e19,BEAD=0x7c471e,BURL=0x512714,INK=0x1e1319;
    static final int[] COVERS={0x1b3c51,0x861929,0x195048,0x683923,0x492133,0x294541,0x242341};
    static void lamplight(FairPaint d,boolean dark){
        d.lit(LightCoordsUtil.pack(dark?11:10,3));
    }
    static void frame(FairPaint d,double width,double height,int wood){
        d.box(0,0,.014,width,height,.055,wood);
        for(int s:SIDE){
            d.box((width-.071)*s*.5,0,.055,.065,height,.072,BEAD);
            d.box(0,(height-.079)*s*.5,.053,width,.07,.071,BEAD);
        }
    }
    static void drawer(FairPaint d,double w,double h,int detail){
        frame(d,w,h,WALNUT);
        if(detail>0){
            d.box(0,0,.071,w-.146,h-.169,.083,INK);
            d.box(0,-.008,.099,w-.213,h-.231,.061,BURL);
            for(int s:SIDE)d.box(0,s*(h-.266)*.5,.135,w-.247,.022,.026,s>0?WALNUT:BEAD);
        }
        d.box(0,.022,.131,.142,.152,.079,BRASS);
        if(detail==2){
            d.box(0,.027,.197,.127,.086,.074,HONEY);
            d.box(0,-.045,.181,.037,.059,.032,INK);
            for(int s:SIDE){
                double x=s*(w-.276)*.5;
                d.box(x,-.008,.142,.021,h-.267,.024,s>0?BEAD:WALNUT);
                d.box(x*.91,(h-.341)*.5,.146,.041,.039,.026,COPPER);
                d.box(x*.91,-(h-.341)*.5,.146,.041,.039,.026,COPPER);
            }
        }
    }
    /** A row of leather-bound volumes, aligned at their feet. */
    static void spines(FairPaint d,double length,double top,int number,int seed,int detail){
        double w=length/number;
        for(int j=0;j<number;j++){
            int key=seed+11*j;
            double h=top*(.784+.064*floorMod(key*key+3*j,4));
            double x=-length*.5+w*(j+.5),z=.016+.021*floorMod(seed+j*2,3);
            int cover=COVERS[floorMod(key+j/3,COVERS.length)];
            d.box(x,h*.5,z,w-.014,h,.309,cover);
            if(detail>0)d.box(x+w*.384,h*.492,z+.168,.031,h*.959,.031,tone(cover,153));
            if(detail>1){
                d.box(x-w*.267,h*.494,z+.16,.022,h*.893,.022,brighten(cover,21));
                d.box(x,h*.959,z+.16,w-.056,.025,.025,BEAD);
            }
            if(detail>0){
                for(int s:SIDE)d.box(x,h*(.48+s*.353),z+.168,w-.032,.031,.034,s<0?BRASS:GOLD);
                if(j%4==1 && detail==2){
                    d.box(x,h*.57,z+.167,w*.669,h*.339,.025,CANDLE);
                    d.box(x,h*.57,z+.182,w*.408,h*.223,.026,cover);
                }
            }
        }
    }
    static void rolls(FairPaint d,int n,int detail){
        for(int i=0;i<n;i++){
            double x=(i%3-1)*.251+(i>2?.134:0);
            d.push(x,.133+(i/3)*.225,.041+(i%2)*.07).tip(PI/2);
            turn(d,7,i%2==1?SILK:0xe5b570,-.278,.116,.143,.116,.154,0);
            if(detail>0){
                rim(d,.115,.121,.033,.007,SNOWCAP,7);
                band(d,.158,.078,.1581,0,0xb56c36,7);
                band(d,.16,.045,.16,0,SILK,7);
            }
            d.pop();
        }
    }
    static void shelf(FairPaint d,int seed,int detail){
        d.box(0,1.02,.024,5.18,2.049,.079,INK);
        for(int i=0;i<4;i++){
            double x=(i-1.5)*1.216;
            d.push(x,.348,.067);
            drawer(d,1.179,.54,detail<2?0:1);
            d.pop();
            for(int row=0;row<2;row++){
                d.push(x,.721+row*.685,.066);
                if((i+row*3+seed)%3==0){
                    if(i%2==1)rolls(d,5,detail);
                    else EnvelopeRack.packet(d,0,0,0,.774,.434,.046,CLARET,detail>0);
                }else spines(d,1.136,.591,5,seed+3*i-row,detail);
                d.pop();
            }
        }
        for(int i=-2;i<=2;i++)d.box(1.216*i,1.029,.124,.076,2.026,.381,BURL);
        for(int i=0;i<4;i++)d.box(0,.032+i*.677,.143,5.031,.081,.438,i==3?BEAD:BURL);
        d.box(0,2.113,.131,5.198,.068,.518,BEAD);
    }
    static void bookcase(FairPaint d,int count,int seed,int detail){
        d.box(0,2.491,.009,1.947,4.982,.042,INK);
        for(int i:SIDE){
            d.push(i*.421,.517,.097);
            drawer(d,.789,.869,detail);
            d.pop();
            d.box(.894*i,2.446,.151,.118,4.954,.291,BURL);
            d.box(.894*i,4.876,.154,.156,.157,.342,GOLD);
        }
        for(int j=0;j<=count;j++)d.box(0,1.063+3.846*j/count,.183,1.879,.099,.416,j%2==0?BURL:BEAD);
        for(int j=0;j<count;j++){
            d.push(0,1.117+3.846*j/count,.124);
            if(j==1 && seed%3==0){
                for(int i:SIDE){
                    d.push(i*.414,0,0);
                    rolls(d,5,detail);
                    d.pop();
                }
            }else{
                spines(d,1.662,3.846/count-.098,7,seed+j*3,j==count-1?0:detail);
                if(j==1 || j==3){
                    d.box(.388,.089,.296,.19,.514,.03,CLARET);
                    d.box(.388,-.096,.319,.188,.043,.032,GOLD);
                }
            }
            d.pop();
        }
        d.box(0,5.018,.06,2.104,.196,.74,WALNUT);
        d.box(0,5.162,.069,2.197,.101,.746,BEAD);
    }
    static void stack(FairPaint d,double x,double y,double z,int colour){
        for(int j=0;j<3;j++){
            d.push(x,y+.1+j*.157,z).yaw(.125*sin(j*3.743+x));
            d.box(0,0,0,.661,.118,.39,0xd7af70);
            d.box(0,-.012,.192,.636,.016,.026,0xa07643);
            d.box(-.284,0,.201,.071,.121,.041,colour);
            for(int s:SIDE)d.box(0,s*.065,0,.716,.026,.443,j==1?INDIGO:colour);
            d.box(.331,0,0,.058,.142,.443,GOLD);
            d.pop();
        }
    }
    static void tallLight(FairPaint d,double x,double z,double t,boolean dark,int detail){
        d.push(x,0,z);
        int n=detail>0?8:6;
        d.box(0,.064,0,.607,.129,.61,WALNUT);
        turn(d,n,GOLD,.114,.338,.216,.231,.28,.081,1.467,.074,1.539,.328,1.617,.313,1.62,0);
        turn(d,n,HONEY,2.273,.362,2.363,.314,2.518,.093,2.591,.091,2.694,0);
        if(detail>0)for(int j=0;j<4;j++){
            d.push(0,0,0).yaw(j*PI/2+PI*.25);
            d.box(0,1.978,.283,.059,.714,.067,BURL);
            d.pop();
        }
        glow(d);
        turn(d,n,0xff9b26,1.618,.271,1.688,.29,2.211,.289,2.294,.251);
        d.box(0,1.96,0,.449,.472+.05*sin(t*.17),.441,LIGHT);
        for(int s:SIDE)d.box(.102*s,1.947,.28,.067,.436,.04,LIGHT);
        d.pop();WatchCabinet.lamplight(d,dark);
    }
}
