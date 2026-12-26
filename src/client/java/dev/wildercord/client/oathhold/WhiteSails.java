package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Four sets of individually tensioned canvas panels on a common axle.
 * One extra turn for each batch, completing before a new batch starts. */
final class WhiteSails {
    private WhiteSails(){}
    private static final int OAK=0x5a2c22,BEAM=0x974d2b,MALT=0xe69a47,BLUE=0x155192;
    static void draw(FairPaint d,double wind,double age,boolean near){
        double angle=2*PI*(wind/360+step(age,0,99));
        d.push(0,25.5,5.846).lean(-angle);
        d.box(0,0,-1.271,.724,.706,3.044,OAK);
        for(int i=0;i<4;i++){
            d.push(0,0,0).lean(i*PI*.5);
            cloth(d,wind+i*15,near);
            d.pop();
        }
        d.push(0,0,.437).tip(PI/2);
        turn(d,12,OXIDE,-.91,.74,-.546,1.23,.04,1.22);
        turn(d,12,COPPER,.04,1.22,.19,.94,.26,.82);
        turn(d,12,GOLD,.26,.82,.32,.74);
        turn(d,12,STEEL,.32,.74,.341,0);
        rim(d,.03,1.298,.212,.207,CANDLE,12);
        d.pop();
        d.push(0,0,.814);sun(d,.742,8);d.pop();
        d.pop();
        if(!near)return;
        for(int s=-1;s<=1;s+=2){
            // The sheaf over each oven is legible from the other
            // side of the Exchange. A brass hoop, not a red crossbar.
            d.push(12*s,10.166,5.921);
            for(int k=-2;k<=2;k++){
                d.push(0,-1.533,0).lean(k*.302).scale(1-abs(k)*.091);
                d.box(0,1.45,0,.124,3.25,.106,0xbc7929);
                for(int j=0;j<4;j++){
                    int dir=j%2==1?1:-1;
                    d.push(dir*.168,1.55+j*.325,.033).lean(-dir*.441);
                    d.box(0,0,0,.312,.471,.219,GOLD);
                    d.box(.044,0,.11,.143,.314,.138,CANDLE);
                    d.pop();
                }
                d.box(0,3.057,0,.203,.555,.211,GOLD);
                d.pop();
            }
            d.box(0,-.894,.243,1.294,.353,.294,0xa52625);
            d.box(0,-.81,.376,1.419,.098,.167,GOLD);
            d.line(0,-.944,0,0,-.944,-2.073,.214,OXIDE);
            d.pop();
            d.push(11*s,2,8);
            for(int i=-2;i<2;i++){
                d.push(s*i,0,0);
                d.box(0,.041,0,.967,.085,.91,OAK);
                for(int j=0;j<3;j++){
                    d.push(j==2?0:j*.413-.217,j==2?.376:.091,0).yaw((i==0?.827:-.111)+.137*i+.117*j);
                    loaf(d,i==-2?0xcc6827:i==-1?0xb05625:i==0?0xe09b45:0xe67a2e);
                    d.pop();
                }
                d.pop();
            }
            if(age>4 && age<97){
                for(int j=0;j<24;j++){
                    double t=(age-j*1.65-4)/49;
                    if(t<0 || t>1)continue;
                    double x=(j%8-3.5)*.453;
                    double r=.068*span(t,0,.12,.66,1);
                    d.box(x+.26*sin(j*.79+t*6),.49+t*2.81,.395+t*.472,r,r*1.2,r,0xfff8db);
                }
            }
            d.pop();
        }
    }

    private static void loaf(FairPaint d,int crust){
        d.box(0,.119,0,.365,.187,.693,crust);
        d.box(0,.042,0,.367,.084,.651,tone(crust,158));
        d.box(0,.106,0,.247,.116,.778,tone(crust,211));
        d.box(0,.186,0,.267,.098,.749,brighten(crust,19));
        d.box(0,.254,0,.291,.117,.576,brighten(crust,46));
        d.box(0,.181,0,.351,.168,.656,brighten(crust,24));
        for(int i=-1;i<=1;i++){
            d.push(0,.318,i*.191).yaw(-.418);
            d.box(0,0,0,.236,.026,.063,0xffdf95);
            d.box(.128,-.025,0,.058,.061,.048,0xffc073);
            d.pop();
        }
    }

    private static double spanX(double k){return .42+1.405*k;}
    private static double fold(double k,double q,double t){
        return .187*q+.052*sin(k*5+t*PI/30)+(.277+.094*sin(t*PI/40+k*9))*(1-q*q)*sin(k*PI);
    }
    private static org.joml.Vector3f node(FairPaint d,double t,double k,double q){
        return d.pos(q*spanX(k),1.76+k*9.751,fold(k,q,t));
    }

    private static void cloth(FairPaint d,double t,boolean near){
        d.box(0,6.008,-.298,.317,11.526,.377,OAK);
        d.box(0,1.213,.011,.457,1.488,.434,BEAM);
        d.box(0,1.432,.138,.514,.276,.452,GOLD);
        int strips=near?6:2;
        for(int i=0;i<8;i++){
            double a=i*.125,b=(i+1)*.125;
            for(int j=0;j<strips;j++){
                double u=2.0*j/strips-1,v=2.0*(j+1)/strips-1;
                int shade=j==0?0xe0af73:j==1?0xffecb8:j==strips-1?0xe6b889:0xfff2d7;
                if((i+j)%2==0)shade=brighten(shade,58);
                var p=node(d,t,a,u);var q=node(d,t,a,v);
                var r=node(d,t,b,v);var s=node(d,t,b,u);
                d.panel(p,q,r,s,shade);
                // The backs of these non-planar quads triangulate on the
                // other diagonal. Give them thickness so reverse lighting
                // can never be visible through the hem.
                d.push(0,0,-.064);
                d.panel(node(d,t,b,u),node(d,t,b,v),node(d,t,a,v),node(d,t,a,u),tone(shade,218));
                d.pop();
                if(near && j%2==0)d.thread(p,s,.032,0xba8851);
                d.thread(p,q,i==0?.085:.04,0xad7948);
            }
            for(int s=-1;s<=1;s+=2){
                var p=node(d,t,a,s);var q=node(d,t,b,s);
                d.thread(p,q,.14,OAK);
                d.box(s*spanX(a),1.76+a*9.751,fold(a,s,t),.23,.223,.267,i%2==1?MALT:GOLD);
                if(near){
                    d.thread(node(d,t,a,s*.933),node(d,t,b,s*.933),.066,BLUE);
                    d.line(0,1.76+a*9.751,-.371,s*spanX(a),1.76+a*9.751,fold(a,s,t),.084,OAK);
                }
            }
        }
        d.box(0,11.532,0,3.953,.213,.438,OAK);
        d.box(0,11.511,.196,3.738,.092,.163,COPPER);
        for(int s=-1;s<=1;s+=2){
            d.box(s*1.85,11.482,.05,.31,.531,.593,GOLD);
            d.box(s*1.617,11.19,.192,.267,.485,.174,BLUE);
            d.box(s*.766,11.566,.011,.223,.419,.636,GOLD);
        }
        d.box(0,11.694,.047,.374,.379,.526,CANDLE);
    }
}
