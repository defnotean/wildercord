package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.cooking.Fold;
import dev.wildercord.world.sites.oathhold.FoldBook;

/** A visitor's personal batch. The tips of the three wooden paddles
 * point to the three real hit surfaces. The fold rises out of the dough
 * and moves to the basket after the last press. */
final class JuneBoard {
    private JuneBoard(){}
    private static final int RIND=0x431420,DOUGH=0xffedc3,BUTTER=0xffb345,
        RED=0xf62b1a,ICE=0x71fcda,LEAF=0x73aa19,INK=0x211524;
    static void place(FairPaint d,FoldBook b,double t){
        if(b.choice()==0)return;
        int next=b.next()-509;
        for(int i=-1;i<=1;i++){
            boolean use=next==i;
            d.push(i,3.109,.416);
            int field=use?0x7d321a:0x234257;
            d.box(0,0,0,.795,.092,.518,field);
            d.box(0,.052,0,.784,.028,.504,use?BUTTER:0x956637);
            d.box(0,.074,0,.737,.021,.427,use?0xffd76d:0xdba260);
            double h=.096+.023*(.5+.5*sin(t*.207+i));
            if(use){
                d.box(0,h,0,.657,.019,.384,0xfff9c2);
                d.box(0,-.107,.282,.061,.341,.034,GOLD);
            }
            for(int j=0;j<i+2;j++)d.box((j-(i+1)*.5)*.102,-.04,.268,.067,.137,.019,use?SNOWCAP:BUTTER);
            d.pop();
        }
        double left=b.readyAt()-t;
        double u=step(left,8,STEAM_TIP);
        boolean warm=b.readyAt()!=0;
        double x=warm?(-2.31+4.09*u):.052;
        double h=warm?.679+.312*u+.387*sin(u*PI):.21;
        double z=warm?.08-.29*u:.381;
        if(!warm || left<8 || left>STEAM_TIP){
            d.push(x,3+h,z).yaw(.119*sin(t*.104));
            shape(d,b.dish(),b.presses(),b.mark());
            d.pop();
        }else{
            // The lid stays shut between putting the parcel in the high
            // steamer and lifting the little lid on the left.
            d.push(-2.31,3.614,.081);
            rim(d,.026,.361,.06,.037,GOLD,13);
            turn(d,13,0xb95b2d,.026,.355,.097,.167,.102,0);
            d.box(0,.121,0,.153,.065,.042,RIND);
            BambooWork.steam(d,t,.177,2);
            d.pop();
        }
        if(b.basket() && (!warm || left<=0)){
            d.push(warm?-2.31:1.78,warm?3.967:4.173,warm?.089:-.21);
            d.tip(.07).yaw(.109*sin(t*.166));
            double y=.121+.061*sin(t*.197);
            for(int s:new int[]{-1,1})rod(d,GOLD,.044,.129*s,y+.094,0,0,y,0);
            d.pop();
        }
    }
    private static final double STEAM_TIP=FoldBook.STEAM-7;
    static void shape(FairPaint d,Fold f,int step,int sign){
        double q=step/(double)f.length();
        d.push(0,.011,0).yaw(-.21);
        d.box(0,0,0,.411,.022,.304,0x38621c);
        d.box(.009,.013,0,.492,.016,.222,LEAF);
        d.box(-.179,.018,.077,.124,.012,.129,0xabc217);
        d.pop();
        d.push(0,.025,0).scale(1,.294+.706*q,1);
        if(f==Fold.SAIL)boat(d,step);
        else if(f==Fold.CROWN)arms(d,step);
        else kitten(d,step);
        d.pop();
        if(q==1 && sign>0)for(int j=0;j<(sign==1?2:3);j++){
            d.push(-.095+j*.079,.034,.182).lean(.226);
            if(sign==1)d.box(0,0,0,.039,.038,.099,DOUGH);
            else oval(d,BUTTER,0,0,0,.029,.027,.03,7);
            d.pop();
        }
    }
    private static void boat(FairPaint d,int step){
        oval(d,0xff9323,0,.078,0,.242,.106,.126,12);
        for(int s:new int[]{-1,1})for(int i=0;i<2;i++){
            double x=s*(.091+.064*i);
            if(step>0)rod(d,BUTTER,.037,x,.041,.109,x*1.246,.157,.081);
        }
        if(step<1)return;
        for(int s:new int[]{-1,1})
            rod(d,GOLD,.057,.153*s,.094,0,.236*s,.203,0);
        if(step<2)return;
        rod(d,0x973911,.033,-.122,.17,0,-.036,.418,0);
        for(int j=0;j<6;j++){
            double w=.219-j*.036;
            d.box(-.073+.012*j+w/2,.189+.033*j,0,w,.041,.052,j==1 || j==4?0xffd588:DOUGH);
        }
        if(step>2){
            d.box(-.109,.39,0,.118,.064,.041,RED);
            d.box(-.197,.366,0,.088,.049,.035,0xbb112e);
        }
        for(int s:new int[]{-1,1}){
            stem(d,BUTTER,1,7,.164*s,.104,.023,.028,.228*s,.172,.023,.024,
                .241*s,.224,.023,.019,.205*s,.237,.023,.016,.191*s,.206,.023,.008);
        }
        for(double a:new double[]{.013,.073}){
            rod(d,BUTTER,.012,-.073+a,.189,.029,.012+a,.253,.029);
            rod(d,BUTTER,.01,.012+a,.253,.029,.021+a,.294,.029);
        }
        if(step>3)for(int j=-2;j<=2;j++){
            double x=.094*j,h=.012*abs(j);
            stem(d,0x04aab0,1,7,x+.033,.019+h,.127,.02,x,.026+h,.146,.021,
                x-.035,.072+h,.157,.026,x-.017,.092+h,.151,.015,x+.018,.081+h,.142,.007);
            d.box(x-.012,.096+h,.166,.031,.012,.014,ICE);
        }
    }
    private static void arms(FairPaint d,int step){
        oval(d,step==0?DOUGH:RED,0,.133,0,.175,.153,.149,12);
        if(step==0)return;
        for(int n=0;n<2*min(4,step);n++){
            d.push(0,.061,0).yaw(PI*n/4);
            d.yaw(.066);
            double side=n==0?1:n>4?-1:1;
            stem(d,RED,.803,7,0,.062,.103,.052,0,.004,.156,.046,
                .028*side,-.004,.193,.043,.061*side,.039,.208,.032,
                .047*side,.072,.204,.023,.021*side,.059,.207,.013);
            stem(d,DOUGH,.476,6,.003*side,-.023,.179,.017,.028*side,-.024,.216,.019,
                .062*side,.014,.234,.017,.061*side,.037,.233,.008);
            d.box(.04*side,.081,.22,.018,.016,.013,0xffb26d);
            d.pop();
        }
        if(step>1)for(int j=0;j<6;j++){
            d.push(0,.28,0).yaw(PI*j/3).tip(-.553);
            d.box(0,.013,.052,.041,.041,.059,BUTTER);
            d.pop();
        }
        if(step>1)for(int j=-2;j<=2;j++){
            d.push(0,0,0).yaw(j*.756);
            stem(d,0xc2161f,.73,6,0,.283,.04,.01,.006,.244,.118,.014,.014,.191,.157,0);
            d.pop();
        }
        if(step>2)for(int s:new int[]{-1,1}){
            oval(d,INK,.066*s,.164,.139,.023,.027,.02,7);
            d.box(s*.066-.005,.17,.156,.013,.014,.013,SNOWCAP);
        }
        if(step==5){
            d.push(0,.117,.161).tip(PI*.5);
            rim(d,0,.042,.034,.012,0xff7143,9);
            d.box(0,0,0,.043,.027,.044,RIND);
            d.pop();
        }
    }
    private static void kitten(FairPaint d,int step){
        oval(d,DOUGH,0,.114,-.034,.203,.137,.142,12);
        oval(d,SNOWCAP,-.047,.117,.067,.149,.115,.093,11);
        for(int s:new int[]{-1,1}){
            double x=-.039+.081*s;
            if(step>=(s<0?1:2)){
                d.push(x,.192,.062).lean(-.276*s);
                d.box(0,.012,0,.082,.082,.049,s>0?0xdf6823:DOUGH);
                d.box(0,.054,0,.041,.076,.036,s>0?0xdf6823:DOUGH);
                d.box(0,.041,.026,.031,.04,.01,0xff7681);
                d.pop();
            }
            if(step>=(s<0?3:4)){
                oval(d,DOUGH,x,.038,.122,.057,.04,.059,8);
                bend(d,INK,.012,x-.024,.11,.151,x,.126,.149,x+.021,.115,.145);
            }
        }
        if(step==5){
            d.box(-.041,.088,.164,.024,.017,.014,0xf54c5c);
            for(int side:new int[]{-1,1}){
                bend(d,RIND,.008,-.041,.084,.164,-.041+.024*side,.067,.166,-.041+.041*side,.081,.159);
                for(int j=0;j<2;j++)
                    rod(d,0xb67b65,.005,-.044+.106*side,.084+.015*j,.14,-.044+.169*side,.08+.025*j,.131);
                d.box(-.044+.088*side,.089,.148,.036,.009,.006,0xffaca0);
            }
            for(int j=0;j<5;j++)oval(d,j%2==0?BUTTER:0xc65412,.162+.043*sin(j*.88),
                .051+.031*j,.109-.027*j,.052,.041,.038,7);
            oval(d,0xffefda,.095,.042,.169,.053,.046,.029,9);
            for(int i=1;i<22;i++){
                double r=.00169*i;
                double phi=i*.523;
                d.box(.095+r*cos(phi),.042+r*sin(phi),.201,.011,.011,.011,0xff5276);
            }
        }
    }
}
