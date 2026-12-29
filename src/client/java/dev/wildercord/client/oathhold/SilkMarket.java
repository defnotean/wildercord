package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;

/** Light and equipment below the crests. The lower lines are high
 * enough to see the figure one span further up the street. */
final class SilkMarket {
    private SilkMarket(){}
    private static final int JADE=0x278b67, VINE=0x204649, CHESTNUT=0x512336;

    static void posts(FairPaint d,GuildLane l,int row,int k){
        int metal=l.road()==1?COPPER:GOLD;
        for(int s:PAIR){
            d.push(3*s,4.5,0);
            for(int f:PAIR){
                d.box(0,f*.473,0,1.123,.148,1.113,OXIDE);
                d.box(0,f*.52,0,1.136,.073,1.137,metal);
                if(k>0)d.box(0,f*.654,0,1.051,.073,1.052,BRIGHT);
            }
            for(int j=0;j<4;j++){
                d.yaw(PI*.5);
                for(int f:PAIR){
                    d.box(.461*f,0,.509,.111,.902,.079,OXIDE);
                    if(k>0)d.box(.231*f,0,.519,.052,.861,.044,RUSSET);
                }
                if(k>1)d.box(0,.147,.523,.978,.04,.043,metal);
                if(k>0)jewel(d,0,-.068,.532,.136,.186,CANDLE,metal);
            }
            d.pop();
        }
    }
    static void rig(FairPaint d,GuildLane l,int row,double t,int k){
        boolean big=row==1 || row==2;
        double h=big?l.light()+.465:7.515;
        int shade=stripe(l,row);
        d.push(0,h,0);
        int line=l.road()==1?CHESTNUT:0xe59b48;
        for(int j=-6;j<6;j++)
            rod(d,line,.071,j*.471,sag(j),0,(j+1)*.471,sag(j+1),0);
        for(int j=-5;j<=5;j++){
            if(big && abs(j)<3)continue;
            d.push(j*.471,sag(j),0).tip(.08+.147*sin(t*.047+j*.481));
            int cloth=switch((j+6+row)%4){
                case 0->shade;
                case 1->l.road()==1?0x832028:BRIGHT;
                case 2->l.road()==3?DAWN:backing(l.road());
                default->l.road()==1?shade:SILK;
            };
            if(j%3==0 || big && abs(j)==4){
                double drop=big?.996:.255;
                rod(d,GOLD,.042,0,0,0,0,-drop,0);
                d.push(0,-drop-.299,0).scale(big?1.226:.861);
                lantern(d,j==0?shade:cloth,k);
                d.pop();
            }else{
                double m=big?1.693:.641+.211*cos(7.63*j);
                d.box(0,-m*.325,0,.367,m*.669,.051,cloth);
                for(int i=0;i<4;i++)d.box(0,-m*(.689+.085*i),.005,.371-.086*i,.091*m,.05,cloth);
                d.box(0,-m*.579,0,.379,.043,.066,GOLD);
                if(k>0 && big)glint(d,0,-.545,.049,.289,CANDLE);
            }
            d.pop();
        }
        if(big){
            rod(d,GOLD,.094,0,-.788,0,0,-1.361,0);
            d.push(0,-2.584,0).tip(.08*sin(t*.033)).yaw(.165*cos(t*.038));
            medallion(d,l,t,k);
            d.pop();
        }
        d.pop();
    }
    private static double sag(double j){return -.901+j*j*.025;}
    private static void lantern(FairPaint d,int color,int k){
        int n=k==0?5:7;
        turn(d,n,0xffbb55,-.309,0,-.268,.187,.201,.206,.292,0);
        for(int s:PAIR){
            d.box(0,.277*s,0,.397,.098,.401,color);
            d.box(0,.337*s,0,.287,.047,.294,GOLD);
            d.box(.173*s,0,.106,.044,.503,.046,COPPER);
        }
        if(k>0){
            d.box(0,0,.191,.076,.468,.071,LEMON);
            d.box(0,-.474,0,.069,.224,.067,color);
            d.box(0,-.583,0,.102,.041,.104,GOLD);
        }
    }
    static void medallion(FairPaint d,GuildLane l,double t,int k){
        int r=l.road();
        int n=k>0?20:12;
        halo(d,1.267,.102,n);
        if(r==3){
            d.push(0,0,0).scale(2.44);
            BrineHorse.wheel(d,t,k);
            d.pop();
        }else if(r==0){
            d.push(0,0,0).tip(PI/2);
            turn(d,n,ROYAL,-.124,0,-.124,1.247,.127,1.241,.127,0);
            d.pop();
            for(int s:PAIR){
                d.push(0,0,.135*s).scale(1,1,s);
                for(int i=0;i<12;i++){
                    d.lean(PI/6);
                    d.box(0,1.061,.06,.091,.277,.066,GOLD);
                }
                d.push(0,0,.114).lean(-t*.00524);
                d.box(0,.287,0,.076,.914,.073,BRIGHT);
                d.pop();
                d.push(0,0,.193).lean(-t*.0628);
                d.box(0,.376,0,.054,1.174,.073,SNOWCAP);
                d.pop();
                jewel(d,0,0,.26,.177,.217,HIBISCUS,CLARET);
                d.pop();
            }
        }else if(r==1){
            for(int s:PAIR){
                d.push(0,0,0).lean(s*.663);
                d.box(0,-.911,.264*s,.117,.567,.113,RUSSET);
                d.box(0,-.617,.264*s,.738,.106,.138,GOLD);
                stem(d,SNOWCAP,.381,5,0,-.579,.263*s,.156,0,.619,.263*s,.164,0,1.16,.263*s,.002);
                d.pop();
                d.push(0,0,0).scale(1,1,s);
                jewel(d,0,0,.352,.363,.492,0xe42823,CLARET);
                d.pop();
            }
        }else{
            for(int i=0;i<2;i++){
                d.push(0,0,0).lean(t*.024+i*1.436).yaw(.813);
                halo(d,1.028,.086,n);
                d.pop();
            }
            glint(d,0,0,0,.721,BRIGHT);
            oval(d,0xffbc45,0,0,.051,.333,.333,.333,8);
        }
    }

    /** The garden boxes are the ends of the low counter rail. */
    static void edge(FairPaint d,GuildLane l,int seat,double t,int k){
        int r=l.road(),silk=stripe(l,seat),ground=backing(r);
        d.box(0,1.52,0,1.054,1.025,1.053,ground);
        for(int s:PAIR){
            d.box(0,1.528+s*.412,0,1.086,.086,1.082,GOLD);
            d.box(0,1.501+s*.288,0,1.06,.044,1.066,SILK);
            d.box(0,2.356*s*.181+1.508,0,1.061,.093,1.106,silk);
        }
        for(int i=0;i<4;i++){
            d.yaw(PI*.5);
            jewel(d,0,1.515,.552,.194,.229,silk,ground);
            if(k>0)for(int s:PAIR)d.box(.407*s,1.514,.547,.048,.837,.062,GOLD);
        }
        if(r==1){
            d.push(0,3,0);
            turn(d,8,RUSSET,-.056,.316,0,.32,.32,.623,.38,.573);
            rim(d,.342,.661,.094,.038,GOLD,8);
            oval(d,0xff4814,0,.277,0,.573,.241,.543,8);
            for(int j=0;j<9;j++){
                d.yaw(2*PI/9);
                double v=t*.169+j*2.271;
                double u=.056+.314*abs(sin(j*4));
                stem(d,j%2==0?0xff9327:0xffd94a,.816,5,
                    0,.381,u,.166,.08*cos(v),.604,u,.171,
                    -.069,.752,u,.123,.103*sin(v),1.026+.207*cos(v),u*.706,.001);
                if(k>0){
                    double f=(t*.027+j*.114)%1;
                    double w=.075*(1-f);
                    d.box(.111*sin(v),.743+1.21*f,u,w,w*1.695,w,BRIGHT);
                }
            }
            d.pop();
            return;
        }
        int bloom=r==0?HIBISCUS:r==2?0xbc72f7:0xff7458;
        double sway=.064*cos(t*.053+seat);
        for(int j=0;j<(k==0?6:11);j++){
            double a=j*2.357+seat;
            double f=j%4*.108+.239;
            double x=f*sin(a),z=f*cos(a),y=3.214+(1-f)*1.003+.276*cos(a*2);
            double dx=x+sway;
            rod(d,VINE,.047,x*.68,2.74,z*.671,dx,y,z);
            plume(d,j%2==0?JADE:MOSS,JADE,.29*x,2.791,.46*z,
                x*1.62,3.178+.163*sin(a),z*1.6,.318,-.52,false);
            d.push(dx,y,z).yaw(.216*sin(a)).lean(.369*sin(a*4));
            int color=j%3==0?brighten(bloom,136):bloom;
            if(k==0)d.box(0,0,0,.231,.211,.191,color);
            else{
                for(int h=0;h<5;h++){
                    d.lean(PI*.4);
                    d.box(0,.11,-.022,.147,.153,.168,h%2==0?color:brighten(color,52));
                }
                d.box(0,0,.051,.102,.112,.103,CANDLE);
            }
            d.pop();
            if(k>1 && j%3==0){
                double u=abs(x)>.231?copySign(.572,x):x;
                bend(d,JADE,.04,x,2.916,z,u,2.512,.571,u+.071,1.877,.561);
                for(int i=0;i<4;i++)d.box(u+.094*sin(i*3),2.661-.191*i,.583,.128,.176,.118,i%2==0?JADE:0x47b06a);
            }
        }
    }
    static void paving(FairPaint d,GuildLane l,int section,int k,int length){
        int ink=backing(l.road()),light=stripe(l,section%2);
        double c=(1-length)*.5;
        for(int s:PAIR){
            double x=1.468*s;
            d.patch(x,1.005,c,.214,length,ink);
            for(int j=-1;j<=1;j++)d.patch(x+j*.071,1.009,c,j==0?.049:.026,length,j==0?COPPER:GOLD);
            if(k>0)for(int i=0;i<length*3;i++)
                d.patch(x,1.011,.5-(i+.5)/3.,.188,.024,COPPER);
            d.push(x,1.014,0).yaw(PI/4);
            d.patch(0,0,0,.233,.233,GOLD);
            d.patch(0,.003,0,.161,.161,ink);
            d.patch(0,.005,0,.113,.113,light);
            d.pop();
        }
        d.patch(0,1.006,0,.986,.981,ink);
        if(k>0 && length>1){
            d.patch(0,1.006,c-.51,.046,length-1,GOLD);
            d.patch(0,1.009,-1.61,.117,.116,ink);
        }
        d.push(0,1.009,0).yaw(PI/4);
        d.patch(0,0,0,.676,.676,GOLD);
        d.patch(0,.003,0,.581,.581,ink);
        d.patch(0,.006,0,.469,.469,light);
        d.patch(0,.008,0,.292,.292,BRIGHT);
        if(k>0)for(int i=0;i<4;i++){
            d.yaw(PI*.5);
            d.patch(0,.009,.259,.067,.348,GOLD);
        }
        d.pop();
    }
}
