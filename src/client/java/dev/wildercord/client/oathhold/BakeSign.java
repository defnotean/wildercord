package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.SignMaker.*;

/** A salt knot between ears of barley, working shears, and the
 * garden snail that carries a different lily to bed every evening. */
final class BakeSign {
    private BakeSign(){}
    static void pretzel(FairPaint d,double t,int k){
        int n=k==0?5:9;
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,s);
            // A strand comes up over the other, then bends down the
            // outside of the loaf. Both tips tuck under the crust.
            stem(d,0xe87811,1.06,n,
                -.59,-.282,.089,.022,-.538,-.256,.111,.128,-.381,-.173,.146,.143,
                -.164,-.018,.163,.139,.002,.129,.149,.142,.138,.368,.093,.139,
                .273,.509,.031,.141,.458,.559,0,.154,.618,.502,0,.155,
                .747,.366,0,.157,.783,.171,0,.149,.73,-.022,0,.149,
                .596,-.199,-.037,.143,.373,-.367,-.007,.146,.149,-.463,0,.143,
                -.014,-.486,0,.142);
            if(k>0){
                bend(d,SUN,.043,.169,.424,.189,.27,.526,.163,.43,.575,.149,.596,.535,.117,
                    .717,.434,.101);
                dot(d,SNOWCAP,.069,.268,.27,.054);
                dot(d,SHELL,.407,.513,.142,.042);
                dot(d,SNOWCAP,.643,.422,.144,.061);
                dot(d,SHELL,.734,.058,.151,.048);
                dot(d,SNOWCAP,-.242,-.071,.283,.057);
                dot(d,SHELL,.23,-.467,.144,.044);
            }
            // The barley nods and the ribbon streams in the wind.
            d.push(.39,-.474,0).lean(.063*sin(t*.091+s));
            bend(d,GOLD,.047,0,0,0,.382,.178,0,.682,.527,0,.819,1.07,0);
            for(int i=0;i<5;i++){
                double x=.273+.154*i-.011*i*i,y=.134+.157*i;
                plume(d,i%2==0?GOLD:SUN,SHELL,x,y,-.046,x+.264,y+.268,.014,.155,.263,false);
                if(k>0 || i%2==1)plume(d,SUN,SHELL,x,y,.021,x-.084,y+.345,.062,.156,-.283,false);
            }
            plume(d,SUN,SHELL,.721,.806,.037,.789,1.316,0,.164,.172,false);
            d.pop();
            d.push(0,-.608,0).lean(.118*sin(t*.159+s*.86));
            stem(d,LACQUER,.461,6,.042,.023,0,.105,.258,.046,0,.113,.504,-.076,0,.118,
                .634,-.209,.055,.136,.828,-.227,.16,.073,.973,-.201,.176,.001);
            if(k>0)bend(d,CORAL,.035,.097,.129,.042,.283,.143,.057,.469,.047,.071,.574,-.062,.101);
            d.pop();d.pop();
        }
        oval(d,LACQUER,0,-.607,0,.173,.144,.171,7);
    }
    static void scissors(FairPaint d,double t,int k){
        d.push(-.094,0,0).lean(.124+.032*sin(t*.091));
        int n=k==0?9:15;
        turn(d,n,0x7818a0,-.599,0,-.566,.437,-.462,.408,.472,.403,.559,.429,.589,0);
        for(int i=0;i<(k==0?4:9);i++){
            d.push(0,-.46+i*(k==0?.302:.112),0).lean(cos(1.63*i)*.048);
            rim(d,0,.438+.014*sin(i),k==0?.122:.083,.019,i%3==0?0xa219cc:i%3==1?0xea49ee:0x9f22da,n);
            d.pop();
        }
        for(int s:PAIR){
            d.push(0,0,0).scale(1,s,1);
            turn(d,n,GOLD,.491,.376,.518,.526,.633,.526,.675,.464,.675,.153,.604,.153);
            rim(d,.591,.554,.063,.019,SUN,n);
            d.pop();
        }
        double q=.144*sin(.13*t);
        stem(d,0xdf34ed,1,5,.369,.192,0,.039,.589,.087,0,.037,.748,.127,0,.041,
            .896,.053,0,.042,.922,-.164,0,.037,.856+q,-.469,.089,.036,.937+q,-.767,.107,.007);
        d.pop();
        d.box(0,.041,0,.144,.134,.973,MALT);
        // On the reverse, a gold needle with its own eye. A second
        // pair of shears here would be visible beyond the first one.
        d.push(0,0,-.459).lean(-.76);
        ring(d,0,0,-.491,0,.083,.026,9,GOLD);
        rod(d,SUN,.041,0,-.416,0,0,.701,0);
        bend(d,MINT,.036,0,-.491,.06,-.034,-.531,-.072,-.262,-.436,-.118,-.401,-.206,-.061,
            -.42,.025,-.033,-.331,.22,-.047);
        d.pop();
        d.push(0,0,.484).lean(.039);
        for(int i:PAIR){
            d.push(0,.018,.047*i).lean(-.822+i*(.137+.136*(.5+.5*sin(t*.124))));
            stem(d,SUN,.65,6,0,-.693,0,.038,.026,-.419,0,.049,.003,.027,0,.061,
                -.041*i,.178,0,.072,-.009,.767,0,.069,.017*i,1.164,0,.002);
            if(k>0)rod(d,SHELL,.021,-.049*i,.077,.034,-.019*i,1.109,.012);
            ring(d,0,i*.054,-.804,0,.161,.049,k==0?8:12,SUN);
            d.pop();
        }
        dot(d,GOLD,0,.033,.09,.078);
        d.pop();
    }

    static void snail(FairPaint d,double t,int k){
        int leaf=0x5ec41c,shell=0xea7510;
        double look=.068*sin(.108*t);
        stem(d,leaf,1,k==0?5:9,1.036,-.567,0,.011,.773,-.573,0,.069,
            .488,-.528,0,.133,-.032,-.477,0,.157,-.412,-.46,0,.192,
            -.683,-.379,0,.188,-.798,-.226,0,.181,-.821,.039+look,0,.154);
        oval(d,leaf,-.826,.077+look,0,.189,.16,.189,8);
        oval(d,shell,.143,.016,0,.576,.553,.364,k==0?8:12);
        for(int s:PAIR){
            d.push(0,0,0).scale(1,1,s);
            if(k>0){
                rod(d,0x7dbd16,.034,-.874,.162+look,.087,-.964,.408+look,.208);
                oval(d,0xadf559,-.966,.419+look,.209,.068,.068,.068,6);
                bead(d,-.897,.101+look,.155,.049,k);
                bend(d,0xd8fc55,.028,-.79,-.356,.13,-.604,-.493,.131,-.263,-.581,.14,.522,-.603,.111);
            }
            int n=k==0?11:25;
            for(int i=0;i<n;i++){
                double a=1.*i/n,b=a+1./n;
                double u=a*PI*3.54-1.42,v=b*PI*3.54-1.42;
                double r=.542-.501*a,p=.542-.501*b;
                rod(d,i%3==0?0xffac18:SUN,.073,.143+r*cos(u),.016+r*sin(u),.147+.273*sqrt(a),
                    .143+p*cos(v),.016+p*sin(v),.147+.273*sqrt(b));
            }
            d.pop();
        }
        d.push(.155,.502,0).lean(.125*sin(.084*t));
        plume(d,leaf,0xdff84c,0,0,.021,.751,.062,.08,.307,.305,false);
        plume(d,leaf,SHELL,0,0,.063,-.628,.163,.121,.296,-.28,false);
        for(int i=0;i<7;i++){
            d.push(0,0,0).yaw(2*PI*i/7);
            double y=.341+.102*sin(.093*t+2.37*i);
            stem(d,i%2==0?0xff4175:0xff83bd,.63,5,0,0,0,.047,.134,.216,0,.123,
                .317,y,0,.088,.482,y-.058,0,.006);
            d.pop();
        }
        for(int i:PAIR)rod(d,SUN,.048,0,.147,0,.071*i,.517,0);
        d.pop();
    }
}
