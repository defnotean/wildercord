package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;

/** The Clock Road dyers make the tail from cuttings of the last
 * coronation train. The flight feathers overlap like roof tiles. */
final class SummerQueen {
    private SummerQueen(){}
    static void fly(FairPaint d,GuildLane l,double t,int k){
        int dye=stripe(l,0);
        for(int i=-2;i<=2;i++){
            if(k==0 && Math.abs(i)==2)continue;
            train(d,i,dye,t,k);
        }
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            d.push(.21,.028,-.09).lean(.043*sin(t*.063)+.017*s);
            wing(d,dye,t,k);
            d.pop();
            // Two gilt feet, each clutching the ring of a pearl drop.
            stem(d,0xff6b15,1,6,.126,-.203,.116,.104,.112,-.437,.213,.108,.163,-.598,.259,.041);
            for(int j=-1;j<=1;j++){
                double x=.146+j*.059;
                stem(d,GOLD,.87,5,.163,-.541,.295,.036,x,-.632,.411,.039,x-.023,-.721,.362,0);
            }
            if(k>0)tassel(d,dye,.151,-.663,.344,.333,.12*sin(t*.08));
            d.pop();
        }
        oval(d,0xca1e24,0,.047,0,.451,.608,.412,k==0?7:12);
        // Long neck with a feathered gorget.
        stem(d,0xfe6b23,1.01,9,0,.15,.1,.347,-.052,.561,.156,.26,-.072,.94,.197,.188,
            -.009,1.126,.18,.207,.163,1.225,.149,.016);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            for(int j=0;j<4;j++){
                double y=.81-j*.197;
                plume(d,j<2?GOLD:0xf03424,BRIGHT,.091,y,.253,.319+.064*j,y-.336,.249,.316,-.15,k>1);
            }
            // Blue shoulders and the copper claws around the central sapphire.
            bend(d,GOLD,.051,0,.454,.334,.292,.266,.38,.459,.293,.282,.364,-.046,.371,0,-.455,.31);
            jewel(d,.368,.134,.41,.071,.117,BLUE,ROYAL);
            d.pop();
        }
        jewel(d,0,.043,.409,.299,.426,0x2875ff,0x1d1598);
        jewel(d,0,.04,-.41,.217,.334,dye,CLARET);
        d.push(-.047,1.108,.159).yaw(-.18+.12*cos(t*.058)).lean(.037*sin(t*.077));
        for(int j=0;j<6;j++){
            double a=j*.302-.638;
            plume(d,j%2==1?0xff6633:dye,BRIGHT,-.106,.082,.043-j*.021,
                -.213-.83*cos(a),.192+.84*sin(a),-.021*j,.264,-.61,k>0);
            if(k>0 && j%2==0)
                plume(d,BRIGHT,GOLD,-.136,.137,.132,-.782*cos(a),.16+.68*sin(a),.114,.077,-.72,false);
        }
        oval(d,0xe82f25,0,0,.011,.387,.271,.29,9);
        // Amber eye under a long brow, hooked upper mandible.
        stem(d,GOLD,1,7,.156,.054,.121,.107,.401,.047,.12,.111,.607,-.016,.13,.069,.638,-.138,.116,.003);
        stem(d,0xe87515,.86,6,.164,-.084,.133,.093,.322,-.096,.141,.063,.54,-.069,.123,0);
        for(int f:PAIR){
            d.push(0,0,0).scale(1,1,f);
            plume(d,LEMON,GOLD,.246,-.08,.216,-.319,-.32,.114,.156,.52,false);
            oval(d,INK,.103,.026,.251,.112,.081,.037,7);
            oval(d,0xffcf20,.118,.034,.278,.064,.059,.025,7);
            d.box(.156,.036,.303,.044,.071,.024,INK);
            d.box(.09,.049,.309,.044,.042,.017,0xfffafa);
            d.box(.113,.056,.319,.031,.029,.018,0xfff7de);
            stem(d,GOLD,.623,5,.32,.059,.248,.014,.101,.116,.292,.042,-.164,.17,.221,.066,-.438,.39,.146,.003);
            d.pop();
        }
        for(int j=0;j<3;j++)plume(d,BRIGHT,DAWN,-.036+j*.061,.147,.173,
            -.547+.177*j,.687-.087*j,.122,.079,-.98,false);
        d.pop();
    }

    private static void wing(FairPaint d,int dye,double t,int k){
        int n=k==0?10:15;
        for(int i=n-1;i>=0;i--){
            double f=i/(n-1.);
            double x=.236+1.896*f,y=.129+.96*f*f,z=-.073-.374*f;
            double u=.57+2.53*sin(f*1.46),v=-.619+.38*f+2.014*pow(f,2.63);
            double lift=.081*sin(t*.063-3*f);
            int plumage=i%3==1?0xff6225:i%3==2?dye:0xef202f;
            plume(d,plumage,GOLD,x,y,z,u,v+lift,z-.085,.566+.076*f,-.245,k>1);
            if(k>0)plume(d,0xff953f,GOLD,x,y,z+.036,u*.963,v+.036+lift,z-.044,.064,-.149,false);
        }
        for(int i=10;i>=0;i--){
            double f=i*.1;
            plume(d,i%2==1?0xcd1829:0x970e36,DAWN,.12+1.817*f,.089+.89*f*f,.099-f*.34,
                .573+2.421*f,-.282+1.701*f*f,-.032-f*.36,.46,.22,false);
        }
        stem(d,0xc87119,.918,6,-.14,0,0,.033,.294,.062,.02,.168,1.12,.353,-.118,.212,
            1.861,.755,-.251,.184,2.511,1.285,-.345,.13,3.049,2.027,-.398,0);
        for(int i=0;i<11;i++){
            double f=i*.1;
            plume(d,i%2==0?BRIGHT:GOLD,CANDLE,.161+2.38*f,.017+1.294*f*f,.187-.419*f,
                .31+2.62*f,.342+1.665*f*f,.159-.474*f,.332,.419,k>1);
        }
        bend(d,BRIGHT,.061,.141,.01,.201,.934,.233,.116,1.632,.605,.035,2.32,1.074,-.172,2.892,1.765,-.303);
        if(k>0)for(int i=0;i<6;i++){
            double f=i*.186;
            jewel(d,.353+2*f,.112+.954*f*f,.211-.392*f,.051,.084,HIBISCUS,CLARET);
        }
    }

    private static void train(FairPaint d,int i,int dye,double t,int k){
        int metal=abs(i)==2?GOLD:i==0?0xb31366:i>0?0xe73847:dye;
        double side=i*.321;
        double low=-2.724+.412*abs(i);
        double w=abs(i)==2?.059:i==0?.158:.127;
        double z=-.09-.185*abs(i);
        double wave=.245*sin(t*.054+i);
        double u=-1.13+1.422*side+wave;
        double v=low+.456;
        double x=-.359+side*1.23+.274*sin(t*.054+i-.4);
        silk(d,metal,.65,k,
            .021*i,-.265,-.146,.092,.586*side+.116,-.696,z,w,
            side-.408,-1.057+.121*i,z-.092,w*1.21,
            1.789*side-1.385+wave,-.818+.143*i,z-.174,w*1.089,
            u-.262,v+.366,z-.243,w*1.004,u+.124,v+.06,z-.179,w*.749,
            x+.186,low+.31,z-.041,w*.587,x,low,z+.131,0);
        if(k>0 && i==0)
            silk(d,BRIGHT,.81,k,.01,-.264,-.053,.012,.108,-.689,z+.114,.022,
                -.397,-1.054,z+.031,.022,-1.377+wave,-.811,z-.051,.026,
                u-.26,v+.366,z-.122,.021,u+.124,v+.067,z-.1,.02,
                x+.186,low+.309,z+.013,.016,x,low,z+.137,0);
    }
}
