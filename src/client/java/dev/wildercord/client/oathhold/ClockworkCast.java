package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Eight jointed toys in the families' travelling cases. X follows
 * the cart, Y is up. Paint and brass on both sides so the stories
 * can also be read from the shop door. The little touring companions
 * reuse the moving figures, independently of the cabinet. */
final class ClockworkCast {
    private ClockworkCast(){}
    private static final int[] BOTH={-1,1};
    private static final int BOTTLE=0x046454,FROND=0x47bb64, BONE=0xffedca,CHAR=0x21172c,
        COAT=0x393245, TANGERINE=0xff7938, CURRANT=0x8e1441;
    private static final int[] LACQUER={0x13764f,0xc83418,0x5c21b3,0x901526,0x08769c,0x155867,0x19479d,0x295135};
    private static final int[] LINING={0xff6e8a,0xffd74c,0xff92da,0xff8433,0x99efff,0xffb533,0x5ef8dc,0xc7ec64};
    static int lacquer(int n){return LACQUER[n];}
    static int lining(int n){return LINING[n];}

    static void act(FairPaint d,int n,double t,int detail){
        double b=sin(.117*t),a=sin(.196*t);
        switch(n){
            case 0->coil(d,t,b,detail);
            case 1->rider(d,t,b,detail);
            case 2->spinner(d,t,a,detail);
            case 3->hart(d,t,b,detail);
            case 4->rime(d,t,a,detail);
            case 5->fetch(d,t,b,detail);
            case 6->warden(d,t,b,detail);
            case 7->keys(d,t,a,detail);
        }
    }

    private static void pin(FairPaint d,double x,double y,double z,double r){
        d.push(x,y,z).tip(PI*.5);
        turn(d,7,GOLD,-r*.41,0,-r*.39,r,r*.39,r,r*.41,0);
        d.pop();
    }
    private static void eyes(FairPaint d,double x,double y,double z,double size,int iris){
        for(int s:BOTH){
            d.push(x,y,s*z).scale(size);
            oval(d,CHAR,0,0,0,1.43,1.36,.51,6);
            oval(d,iris,.131,.072,s*.302,1,1,.45,6);
            d.box(.441,.389,s*.741,.45,.43,.14,SNOWCAP);
            d.pop();
        }
    }
    static void buds(FairPaint d,int petal,double x,double y,double z,double r){
        d.push(x,y,z).scale(r);
        for(int i=0;i<5;i++){
            d.push(0,0,0).lean(i*PI*.4);
            oval(d,petal,0,.596,0,.397,.512,.372,5);
            d.pop();
        }
        oval(d,CANDLE,0,0,0,.445,.445,.586,6);
        d.pop();
    }
    private static void coil(FairPaint d,double t,double b,int k){
        turn(d,12,BOTTLE,.012,.517,.125,.68,.209,.591,.247,.445);
        rim(d,.134,.701,.058,.017,FROND,12);
        double h=1.118+.092*b;
        stem(d,FROND,1,7,.465,.147,.159,.08,.427,.272,.184,.143,.172,.424,.057,.177,
            -.239,.406,-.043,.167,-.492,.601,-.072,.158,-.397,.896+b*.073,.02,.18,-.135,h,.062,.139);
        stem(d,HONEY,.633,5,-.229,.441,.119,0,-.483,.622,.082,.051,-.401,.913+.065*b,.179,.065,-.114,h,.173,.022);
        for(int s:BOTH){
            d.push(-.185,h-.139,.026).yaw(s*.317);
            plume(d,BOTTLE,FROND,.052,.062,.033*s,-.458,.294,s*.295,.159,.092,k>1);
            plume(d,BOTTLE,HONEY,.052,.062,.019*s,-.488,.096,s*.319,.102,.104,false);
            d.pop();
        }
        d.push(.015,h,.059).lean(.097*b-.1).yaw(sin(.092*t)*.403);
        oval(d,BOTTLE,.108,.05,0,.412,.234,.268,8);
        oval(d,FROND,.276,.014,0,.307,.155,.228,7);
        oval(d,BONE,.313,-.089,0,.227,.06,.199,6);
        d.box(.593,-.054,0,.193+.136*max(0,sin(.28*t)),.026,.041,CORAL);
        eyes(d,.271,.11,.193,.064,CANDLE);
        if(k>0)buds(d,CORAL,-.03,.249,.102,.16);
        d.pop();
        if(k>0)for(int s:BOTH)buds(d,s==1?SILK:CORAL,.296*s,.241,.527*s,.124);
    }

    static void lamp(FairPaint d,double x,double y,double z,double r){
        d.push(x,y,z).scale(r);
        turn(d,8,BRASS,-1.18,0,-1.18,.594,-.93,.629,-.744,.5);
        turn(d,8,LIGHT,-.748,.56,-.122,.83,.472,.764,.787,.57);
        rim(d,-.502,.8,.138,.017,TANGERINE,8);
        rim(d,.379,.8,.138,.018,TANGERINE,8);
        turn(d,8,OXIDE,.743,.828,.987,.485,1.118,.153,1.118,0);
        d.pop();
    }
    private static void rider(FairPaint d,double t,double b,int k){
        d.push(0,.157,0).lean(.206*b);
        for(int s:BOTH){
            stem(d,GOLD,.794,5,-.8,.19,.205*s,.028,-.492,.062,.205*s,.061,0,.006,.205*s,.054,
                .492,.062,.205*s,.061,.8,.19,.205*s,.028);
            for(int a:BOTH)rod(d,OXIDE,.116,.452*a,.099,s*.204,.282*a,.526,s*.133);
        }
        oval(d,OXIDE,0,.539,0,.563,.235,.216,8);
        plume(d,CHAR,GOLD,-.413,.573,0,-.758,.238,.073*b,.142,.124,k>0);
        stem(d,RUSSET,.88,7,.355,.487,0,.176,.364,.828,0,.187,.488,.977,0,.151,.744,.871,0,.117);
        for(int s:BOTH){
            d.box(.39,1.149,s*.083,.095,.201,.07,CHAR);
            d.box(0,.507,s*.214,.411,.352,.045,CLARET);
            pin(d,0,.508,s*.251,.09);
        }
        eyes(d,.527,1.003,.116,.044,BONE);
        turn(d,8,INDIGO,.723,.269,.86,.153,1.038,.19);
        lamp(d,-.05,1.211,0,.204);
        d.push(0,1.431,0).lean(-.16);
        turn(d,9,CLARET,-.03,.279,.06,.304,.112,.149,.226,.019);
        d.pop();
        if(k>0)for(int s:BOTH){
            rod(d,CHAR,.069,.09,.916,s*.13,.287,.821,s*.18);
            rod(d,BRASS,.022,.272,.803,s*.178,.649,.803,s*.138);
        }
        d.pop();
    }
    private static void spinner(FairPaint d,double t,double a,int k){
        double v=.069*t;
        d.push(.024,.525+.04*a,0);
        oval(d,0x3b1851,-.236,.24,0,.364,.414,.364,k>1?10:7);
        oval(d,0x902783,.168,.025,0,.295,.218,.289,8);
        eyes(d,.308,.081,.183,.083,LIGHT);
        for(int s:BOTH){
            pin(d,-.246,.264,s*.368,.106);
            for(int i=0;i<4;i++){
                double x=(i-1.5)*.426,e=i*PI*.66+s,tap=sin(t*.222+e);
                d.push(x*.449,.04,.143*s);
                double y=.157+.142*tap;
                bend(d,k==0?INDIGO:0x532949,.079,0,0,0,
                    x*.537,y,.301*s,x*.725,-.48+.11*max(0,tap),.507*s);
                if(k>0)pin(d,x*.537,y,s*.304,.052);
                d.pop();
            }
        }
        double lift=.087*sin(2*v);
        for(int s:BOTH)rod(d,GOLD,.047,.164,.152,s*.211,.47,.556+lift,s*.21);
        d.push(.47,.697+lift,0).lean(.19*a);
        turn(d,10,0xba6aae,-.218,.146,-.185,.181,.209,.166,.241,.162);
        for(int s:BOTH)rim(d,.211*s,.242,.071,.018,GOLD,10);
        if(k>0)for(int i=-2;i<=2;i++)rim(d,i*.064,.184,.012,.003,SILK,8);
        d.pop();
        rod(d,SILK,.017,.466,.783+lift,-.06,-.222,1.071,.008);
        rod(d,SILK,.017,-.222,1.071,.008,-.253,.601,.123);
        d.pop();
    }

    private static void legs(FairPaint d,double t,int leg,int hoof,boolean wool,int k){
        for(int s:BOTH)for(int a:BOTH){
            double phase=.194*t+(a*s<0?PI:0)+(a<0?.26:0);
            double lift=.144*max(0,sin(phase)),stride=.213*cos(phase);
            double x=a*.309,y=.536,z=s*.154,knee=x+.056*a+stride*.226;
            bend(d,leg,wool?.123:.096,x,y,z,knee,.292+lift*.61,z,x+stride,.089+lift,z);
            d.box(x+stride+.026,.067+lift,z,wool?.188:.136,.101,wool?.139:.114,hoof);
            if(k>0 && wool)oval(d,COAT,x+stride,.177+lift,z,.105,.118,.122,6);
            if(k>0 && !wool)pin(d,knee,.287+lift*.61,s*.207,.041);
        }
    }
    private static void hart(FairPaint d,double t,double b,int k){
        legs(d,t,OXIDE,CHAR,false,k);
        double angle=.103+.217*b;
        d.push(0,.611+.022*cos(.389*t),0);
        oval(d,RUSSET,-.04,.014,0,.561,.254,.228,8);
        plume(d,BONE,OXIDE,-.391,.027,0,-.718,.249,0,.126,.044,false);
        d.push(.27,.052,0).lean(angle);
        stem(d,OXIDE,1,7,-.06,-.018,0,.207,.089,.195,0,.17,.145,.475,0,.124);
        plume(d,BONE,HONEY,.159,.35,0,.205,-.019,0,.109,-.054,false);
        d.push(.156,.479,0).lean(-.163-.713*angle);
        oval(d,RUSSET,.091,0,0,.267,.171,.183,8);
        oval(d,BONE,.295,-.058,0,.145,.092,.117,6);
        oval(d,CHAR,.412,-.05,0,.047,.056,.083,6);
        eyes(d,.166,.036,.152,.043,CHAR);
        for(int s:BOTH){
            double z=s*.182;
            plume(d,OXIDE,CHAR,-.027,.048,z*.38,-.282,.217,z*1.37,.11,.023,false);
            stem(d,TANGERINE,.94,5,-.031,.087,z*.42,.059,-.067,.298,z,.046,-.259,.463,z*1.42,.039,
                -.44,.495,z*1.64,.024,-.532,.608,z*1.65,0);
            stem(d,GOLD,1,5,-.067,.29,z,.042,.093,.399,z*1.29,.019,.137,.591,z*1.33,0);
            if(k>0){
                stem(d,GOLD,1,5,-.262,.459,z*1.432,.036,-.213,.595,z*1.76,.021,-.224,.695,z*1.86,0);
                stem(d,CORAL,1,5,-.463,.52,z*1.46,.025,-.624,.481,z*1.52,0);
            }
        }
        d.pop();
        d.pop();
        for(int s:BOTH){
            d.box(-.012,.051,s*.218,.454,.292,.047,CURRANT);
            d.box(-.013,-.091,s*.224,.46,.027,.054,GOLD);
            pin(d,0,.067,s*.254,.076);
        }
        d.pop();
    }

    private static void rime(FairPaint d,double t,double a,int k){
        double rise=.253+.138*sin(t*.098);
        rod(d,0xa7edff,.055,0,.019,0,0,.42+rise,0);
        d.push(-.06,rise,.0).lean(.12*a);
        stem(d,0x207aaa,1,8,-.841,.616+.12*a,.174,0,-.704,.297,.148,.051,-.373,.226,.062,.108,
            -.081,.412,0,.263,.169,.474,0,.204,.301,.769,0,.144);
        oval(d,0x9ce0fa,.029,.332,0,.242,.213,.194,7);
        oval(d,0x398eda,.399,.871,0,.26,.225,.23,7);
        oval(d,0x9ceafd,.625,.828,0,.197,.102,.134,6);
        eyes(d,.496,.883,.176,.069,JADE);
        for(int s:BOTH){
            plume(d,SNOWCAP,JADE,.346,1.018,s*.102,.01,1.224,s*.23,.073,.071,k>0);
            d.push(-.077,.565,s*.123).tip(-s*(.47+.475*a));
            for(int j=0;j<4;j++){
                double u=1-j*.123;
                plume(d,j%2==0?0x75dfff:0xbfeeff,BLUE,.096-j*.046,.02,.045*s,
                    -.289-j*.116,.158,s*u,.175,.075,k>1);
            }
            bend(d,0x214c96,.056,.04,0,0,.115,.232,.463*s,-.29,.16,s);
            d.pop();
            rod(d,BLUE,.087,.123,.399,s*.146,.25,.217,s*.221);
            oval(d,BONE,.28,.224,s*.229,.091,.056,.071,5);
        }
        if(k>0)for(int j=0;j<3;j++){
            double s=t*.137+2*PI*j/3;
            glint(d,.666*sin(s),.907+.411*cos(s),.49*cos(s),.055,LIGHT);
        }
        d.pop();
    }

    // Pom-poms, floppy ears and an iron blade held crosswise.
    private static void fetch(FairPaint d,double t,double b,int k){
        legs(d,t,CHAR,CHAR,true,k);
        d.push(0,.595+.028*sin(.386*t),0);
        oval(d,CHAR,0,0,0,.506,.248,.21,8);
        oval(d,COAT,.256,.08,0,.326,.354,.267,8);
        oval(d,COAT,-.341,.032,0,.217,.23,.217,6);
        double wag=.381*sin(.419*t);
        bend(d,CHAR,.084,-.395,.09,0,-.564,.256,.487*wag,-.607,.47,wag);
        oval(d,COAT,-.615,.492,wag,.135,.154,.141,7);
        d.push(.35,.464+.035*b,0).yaw(.43*sin(.105*t)).lean(.14*b);
        turn(d,8,CLARET,-.237,.22,-.11,.266);
        lamp(d,.193,-.24,0,.061);
        oval(d,CHAR,.03,.061,0,.284,.282,.273,8);
        oval(d,COAT,-.018,.265,0,.314,.178,.274,8);
        oval(d,0x574259,.272,.027,0,.216,.142,.165,7);
        oval(d,0x161427,.458,.079,0,.061,.06,.102,7);
        eyes(d,.217,.127,.176,.061,HONEY);
        for(int s:BOTH){
            d.push(-.102,.158,.217*s).lean(-.228+.215*sin(.22*t+s));
            oval(d,COAT,0,-.149,s*.064,.141,.207,.126,7);
            d.pop();
        }
        d.push(.352,-.056,0).tip(.17*b+.083);
        d.box(0,0,0,.081,.08,.721,OXIDE);
        d.box(0,0,.336,.127,.132,.12,GOLD);
        d.box(0,0,-.193,.095,.457,.082,GOLD);
        d.box(0,0,-.519,.069,.143,.633,0xbadeee);
        d.box(.036,0,-.434,.017,.045,.412,INDIGO);
        d.box(0,0,-.849,.057,.082,.118,SNOWCAP);
        d.pop();
        d.pop();
        d.pop();
    }

    private static void warden(FairPaint d,double t,double b,int k){
        for(int s:BOTH){
            double lift=max(0,b*s)*.133;
            d.box(.011,.096+lift,s*.176,.338,.171,.2,BOTTLE);
            rod(d,BRASS,.129,.006,.098+lift,s*.176,-.147,.48,.146*s);
            double h=.652+.192*sin(.24*t+s);
            bend(d,PEACOCK,.131,.072,.689,.201*s,.161,.506,.36*s,.388,h,s*.418);
            pin(d,.159,.506,s*.424,.082);
            oval(d,GOLD,.414,h,.408*s,.111,.114,.105,6);
        }
        turn(d,10,0x155d68,.213,.344,.515,.285,.724,.319,.799,.153);
        rim(d,.254,.359,.113,.025,GOLD,10);
        d.push(0,.822+.237*max(0,b),0).lean(.178*cos(.117*t));
        turn(d,12,BRASS,0,.455,.041,.452,.148,.349,.371,.31,.485,.261,.527,.138,.564,0);
        rim(d,.063,.459,.097,.027,GOLD,12);
        rim(d,.396,.318,.071,.02,COPPER,12);
        d.push(0,.585,0).tip(PI*.5);
        rim(d,0,.126,.086,.022,BRASS,9);
        d.pop();
        d.push(0,.128,0).lean(.54*sin(t*.236));
        rod(d,STEEL,.052,0,0,0,0,-.276,0);
        oval(d,JADE,0,-.288,0,.121,.127,.109,6);
        d.pop();
        if(k>0)for(int s:BOTH)for(int j=-1;j<=1;j++){
            d.push(.17*j,.254,.324*s-.044*s*abs(j)).lean(PI/4);
            d.box(0,0,0,.084,.084,.036,j==0?JADE:LIGHT);
            d.pop();
        }
        d.pop();
    }

    private static void keys(FairPaint d,double t,double a,int k){
        d.push(-.11,.011,0).lean(.117*a);
        turn(d,11,0x285447,.021,0,.054,.432,.233,.369,.614,.211,.852,.277,.979,.099);
        rim(d,.146,.416,.059,.012,GOLD,11);
        rim(d,.536,.266,.085,.021,OXIDE,11);
        oval(d,BONE,.112,1.061,0,.242,.236,.231,8);
        eyes(d,.237,1.065,.146,.053,JADE);
        d.box(.274,.944,0,.126,.111,.239,SILK);
        d.push(-.036,1.209,0).lean(-.129);
        turn(d,10,CHAR,-.119,.226,0,.467,.061,.227,.226,.161,.347,.058,.347,0);
        rim(d,.098,.231,.065,.01,GOLD,10);
        plume(d,JADE,SILK,-.16,.114,0,-.472,.376,0,.117,.058,false);
        d.pop();
        for(int s:BOTH){
            var y=.697+.109*a;
            bend(d,BOTTLE,.164,0,.857,s*.179,-.081,.641,.274*s,.401,y,.112*s);
            oval(d,BONE,.422,y,s*.096,.086,.085,.102,6);
        }
        d.push(.422,.697+.109*a,0).lean(.155-.404*a);
        rod(d,COPPER,.083,0,-.56,0,0,.33,0);
        d.push(0,.395,0).tip(PI*.5);
        rim(d,0,.177,.096,.027,GOLD,10);
        d.pop();
        d.box(.093,-.558,0,.241,.097,.116,GOLD);
        d.box(.047,-.398,0,.147,.073,.092,BRASS);
        if(k>0)oval(d,LIGHT,0,.393,0,.059,.071,.083,6);
        d.pop();
        d.pop();
    }
}
