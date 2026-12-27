package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

/** The people below count moths. Seen from the roof each one has a
 * different map of the stars. Six broad petals curl over the dome. */
final class LilyBloom {
    private LilyBloom(){}
    private static final int[] BOTH={-1,1};
    private static final int[] PETAL={0xffde79,0xfff5bd,0xffd2b9,0xffa6aa,0xfd839d,0xf25587,0xe3427c,
        0xd63170,0xe6427d,0xff608b,0xff87a5,0xffbdd0,0xffded8,0xfff8d5};
    private static final int[] WINGS={0x435bff,0x1686ed,0x9c6eff,0x137dbe,0x2255b7};
    private static final int[] TIPS={0x73fff3,0x7adfff,0xf197fe,0x20e1e0,0x65caff};
    private static final int INK=0x191641,SAP=0x348844,THORN=0x265638,NERVE=0xa7c945;

    private static void filigree(FairPaint d,boolean near){
        int gold=0xffba43,teal=0x0c6466;
        rim(d,18.147,13.989,.46,.103,gold,64);
        rim(d,18.491,13.911,.207,.061,CANDLE,64);
        for(int i=0;i<16;i++){
            d.push(0,18.296,0).yaw(i*PI/8);
            for(int j=0;j<8;j++){
                double a=j*.17,b=a+.17;
                rod(d,teal,.51,0,13.511*sin(a),13.989*cos(a),0,13.511*sin(b),13.989*cos(b));
                if(near)rod(d,gold,.168,0,13.775*sin(a),14.194*cos(a),0,13.775*sin(b),14.194*cos(b));
            }
            d.push(0,0,14.203).lean(PI/4);
            d.box(0,0,0,1.597,1.597,.558,gold);
            d.box(0,0,.293,1.186,1.186,.317,teal);
            d.box(0,0,.52,.664,.664,.188,CANDLE);
            d.pop();
            for(int s:BOTH){
                bend(d,gold,.167,0,-.441,14.131,1.094*s,-1.991,14.036,2.683*s,-2.728,13.878);
                if(near){
                    d.push(1.965*s,-1.686,13.97).tip(PI*.5);
                    rim(d,0,.622,.157,.064,gold,10);
                    d.pop();
                }
            }
            d.pop();
        }
        for(int s:BOTH){
            d.push(0,10,14*s);
            rim(d,0,5.833,.285,.101,gold,28);
            rim(d,1.045,5.892,.238,.097,CANDLE,28);
            d.pop();
            for(int a:BOTH){
                d.push(14*a,14.078,10*s);
                rim(d,0,5.901,.342,.093,gold,24);
                rim(d,1.063,5.938,.245,.088,CANDLE,24);
                for(int j=0;j<8;j++){
                    d.push(0,0,0).yaw(j*PI/4);
                    for(int k=0;k<6;k++){
                        double u=k*PI/12,v=u+PI/12;
                        rod(d,gold,.182,0,7.955*sin(u),5.994*cos(u),0,7.955*sin(v),5.994*cos(v));
                    }
                    d.pop();
                }
                d.pop();
            }
        }
    }

    static void house(FairPaint d,double t,boolean near,boolean dark){
        filigree(d,near);
        d.push(0,32.161,0).lean(.033*sin(t*.027)).tip(.026*sin(t*.019));
        // An outer row of green sepals turns down over the glass.
        for(int j=0;j<6;j++){
            double theta=j*PI/3;
            d.push(0,-.167,0).yaw(theta+.473).tip(.158*sin(t*.017+j));
            for(int k=0;k<8;k++){
                double x=1.316*k;
                double y=1.92*sin(k*.427)-x*.221;
                double w=.39+2.924*sin(k*PI/7);
                d.push(x,y,0).lean(.48*cos(k*.427)-.221);
                d.box(0,0,0,1.893,.377,w,k%2==0?SAP:THORN);
                d.box(0,.149,0,1.739,.213,.269,NERVE);
                d.pop();
            }
            d.pop();
            d.push(0,0,0).yaw(theta+.076).lean(.058*sin(t*.036+3*j)+(j%2==0?.172:-.139));
            petal(d,near,j);
            d.pop();
            d.push(0,.107,0).yaw(theta-.11).lean(.041*cos(t*.037+j));
            bend(d,0xe98529,.364,.277,.175,0,.976,4.945,0,2.611,8.27,.126,5.189,10.599,.281,6.71,10.194,0);
            rod(d,0xffdd59,.263,1.121,4.942,0,2.77,8.266,.126);
            d.push(6.83,10.277,.018).lean(-.36);
            d.box(0,0,0,1.681,.899,1.085,0x9c3828);
            d.box(0,.291,0,1.882,.744,1.302,0xff8122);
            d.box(-.249,.666,0,1.351,.296,1.002,GOLD);
            for(int u:BOTH)d.box(-.292,.28,u*.673,.703,.381,.123,0xe55a1d);
            d.pop();
            d.pop();
        }
        turn(d,24,NERVE,-1.2,1.81,.978,1.722,2.183,.623,8.747,.391,10.421,.493);
        turn(d,24,CANDLE,9.373,.431,10.116,1.171,11.146,1.103,11.536,0);
        d.pop();
        if(near)for(int j=0;j<27;j++){
            double theta=j*2.374;
            double y=4.215+j*.997;
            d.push(0,y,0).yaw(theta).lean(.371+.187*cos(t*.017+j));
            double r=1.811+1.267*sin(theta*3.5);
            rod(d,SAP,.217,1,0,0,1.4+r,0,0);
            for(int s:BOTH){
                d.push(1.311+r,0,s*.472).yaw(s*.487);
                d.box(0,0,0,1.976,.174,.931,0x44884d);
                d.box(.179,.038,0,1.721,.222,.132,NERVE);
                d.pop();
            }
            d.pop();
        }
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        int n=near?22:8;
        for(int i=0;i<n;i++){
            double speed=.01+(i%4)*.002;
            double a=t*speed+i*2.39996;
            boolean big=i<7;
            double r=big?17.191+2.77*sin(i+a*.69):5.374+1.451*cos(2*a);
            double y=big?33.05+4.715*sin(i+a*2.19):16.41+2.544*cos(2.321*a+i);
            if(!big && i%2==1)y=7.419+1.62*sin(1.3*a);
            double x=r*sin(a),z=r*cos(a);
            double u=big?1.213+.454*sin(.371*i)+.112*sin(a):.168+.1*abs(cos(i));
            d.push(x,y,z).yaw(a+PI/2).lean(.19*sin(i+t*.061)).tip(-.37-.283*cos(a)).scale(u);
            wing(d,t,i,near);
            d.pop();
        }
        if(near)for(int i=0;i<47;i++){
            double f=(t*.0063+i*.2835)%1,r=2.16+10*f;
            double angle=t*.018+i*2.121;
            double size=.122*sin(PI*f);
            d.box(cos(angle)*r,33.58+f*14,sin(angle)*r,size,size*1.36,size,0xfff4a6);
        }
        d.stallLight(dark);
    }

    private static void petal(FairPaint d,boolean near,int j){
        for(int k=0;k<14;k++){
            double v=(k+.5)/14;
            double x=v*(15.19+.83*(j%2));
            double y=6.63*sin(PI*v*.98)*(.63+v*.52)+1.11*sin(PI*v*2.11);
            double a=atan2(.458*sin(3.09*v)+1.537*cos(3.09*v)*(.63+.52*v)+.514*cos(6.63*v),1);
            double w=.278+4.05*pow(sin(v*PI),.71);
            d.push(x,y,0).lean(a);
            d.box(0,0,0,1.973,.513,w,PETAL[k]);
            d.box(0,.233,0,2.056,.296,.298,brighten(PETAL[k],132));
            d.box(0,-.231,0,1.88,.28,.567,tone(PETAL[k],208));
            for(int s:BOTH){
                d.push(0,.163,s*w*.592).tip(-s*(.378-v*.215));
                d.box(0,0,0,2.03,.41,w*.573,brighten(PETAL[k],73));
                d.box(0,.074,w*.313*s,1.931,.448,w*.224,brighten(PETAL[k],143));
                d.box(0,.113,w*.414*s,1.866,.37,w*.095,0xffe3cc);
                if(near){
                    d.box(0,.282,w*.109*s,.886,.096,.163,0xf84972);
                    if(k>1 && k<10){
                        d.box(.243,.226,w*.231*s,.351,.133,.239,0xd3286d);
                        d.box(-.421,.221,-w*.176*s,.268,.141,.231,0xaf1c60);
                    }
                }
                d.pop();
            }
            d.pop();
        }
    }

    static void wing(FairPaint d,double t,int i,boolean near){
        int shell=WINGS[i%5],tip=TIPS[i%5];
        double speed=i<7?.23:.51;
        double f=sin(t*speed+i*.63);
        d.box(0,0,0,.227,.214,1.842,INK);
        d.box(0,.053,.381,.29,.27,.711,0x213269);
        d.box(0,.089,.852,.301,.317,.332,INK);
        for(int s:BOTH){
            rod(d,INK,.04,.05*s,.146,.984,.321*s,.456,1.391);
            d.box(.333*s,.477,1.41,.111,.126,.11,tip);
            d.push(.047*s,0,.137).lean(s*(.54+f*.793));
            for(int j=0;j<8;j++){
                double r=(j+.5)*.244;
                double z=.28+j*.078;
                double w=.396+1.154*sin((j+1)*.361);
                d.box(r*s,0,z,.268,.132,w,INK);
                d.box(r*s,.002,z-.013,.267,.164,w*.671,shell);
                d.box(r*s,.007,z+.017,.268,.217,w*.337,j==7?shell:tip);
                if(near){
                    d.box(r*s,.013,z-.147,.293,.222,.056,INK);
                    d.box(r*s,0,z+w*.427,.097,.185,.103,CANDLE);
                }
                if(j<6){
                    double span=.374+.75*sin(j*.7);
                    d.box(r*s,.071,-.321-j*.083,.267,.119,span,INK);
                    d.box(r*s,.063,-.317-j*.084,.272,.145,span*.691,shell);
                    if(j==3 || j==4)d.box(r*s,.061,-.332-j*.083,.27,.176,span*.326,tip);
                }
            }
            d.pop();
        }
    }
}
