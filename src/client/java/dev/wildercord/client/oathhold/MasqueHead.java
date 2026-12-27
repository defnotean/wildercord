package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


/** A hinged box jaw, silk moustache and two independent eyebrows.
 * The red company wears a sun crest and the blue a pair of moon fins.
 * Local -X points toward the fleeing pearl. */
record MasqueHead(int dress,int cheek,int dark,int blaze,int fringe,int brow,int iris,boolean red){
    static final MasqueHead SUN=new MasqueHead(0xe11b18,0xff5633,0x860d20,0xf78c16,0x008880,0xfff4db,0xffbc42,true);
    static final MasqueHead MOON=new MasqueHead(0x163dad,0x17bdd1,0x19123b,0x3e86fe,0x9e2867,0xe6fcff,0xfc73bd,false);
    static MasqueHead of(int s){return s<0?SUN:MOON;}
    private static final int NIGHT=0x320e1b,EYES=0x190f1c,TOOTH=0xffefcf;
    void face(FairPaint d,double tick,boolean fine){
        double t=tick*.096+(red?0:1.24);
        double jaw=.218+.138*sin(t*1.374-.62)+.151*pow(max(0,sin(.623*t+.481)),3);
        double flare=.113*cos(t);
        d.push(0,0,0).tip(flare*.83).lean(.054*cos(t*.749));
        // The paper skull tapers at the hinge and broadens under
        // the eyebrows before meeting the cheeks.
        oval(d,dark,.334,.021,0,1.113,.947,1.066,fine?14:8);
        oval(d,dress,-.023,.353,0,1.047,.886,1.111,fine?14:9);
        stem(d,dress,1.631,10,.314,.166,0,.574,-.564,.321,0,.596,
            -1.047,.197,0,.427,-1.524,.127,0,.356,-1.914,.183,0,.389,-2.273,.071,0,.24,-2.384,.029,0,.04);
        d.push(-1.148,-.102,0).lean(.011);
        oval(d,NIGHT,0,0,0,1.18,.197,.726,9);
        d.pop();
        // A separate tongue and small offset teeth leave an open
        // silhouette, even as the mouth closes.
        d.push(.099,-.276,0).lean(jaw);
        oval(d,dark,-1.021,-.105,0,1.177,.245,.616,10);
        oval(d,0x590920,-1.267,.039,0,.922,.152,.553,9);
        oval(d,CORAL,-1.492,.139,0,.586,.103,.431,8);
        for(int s:SIDE){
            stem(d,brow,.901,7,.005,.148,.764*s,.125,-.632,-.127,.707*s,.115,
                -1.601,-.169,.559*s,.123,-2.007,-.111,.416*s,.134,-2.15,.038,.187*s,.079);
            for(int j=0;j<6;j++){
                double x=-1.925+.197*j;
                fang(d,x,-.031,(.439+.033*j)*s,j==0?.247:.156,.084,true);
            }
        }
        if(fine)for(int j=-2;j<=2;j++)fang(d,-2.037,.012,j*.14,.137,.094,true);
        d.push(-1.803,-.197,0).lean(-jaw-.073+.081*sin(t));
        for(int j=-2;j<=2;j++){
            double v=j*.154;
            double bend=.12*sin(t*.73+j*.816);
            stem(d,j%2==0?brow:SILK,1,6,.058,0,v,.102,-.154,-.296,v*1.281,.161,
                -.16+bend,-.557,v*1.54,.133,.121+bend,-1.002+.091*abs(j),v*1.22,.071,
                .451+2*bend,-1.241+.076*abs(j),v+.167*j,.01);
        }
        d.pop();
        d.pop();
        stem(d,cheek,2.08,8,-1.627,.284,0,.177,-1.932,.327,0,.26,
            -2.259,.268,0,.208,-2.439,.141,0,.041);
        for(int s:SIDE){
            oval(d,dark,-2.188,.332,s*.309,.214,.151,.166,7);
            oval(d,EYES,-2.274,.393,s*.343,.135,.102,.138,6);
            stem(d,brow,.663,8,-.296,.046,s*.93,.178,-.717,-.043,s*.823,.151,
                -1.372,-.057,s*.67,.129,-2.047,-.026,s*.585,.101,-2.394,.055,s*.283,.191,-2.448,.139,0,.12);
            for(int j=0;j<7;j++){
                double x=-2.045+j*.192;
                fang(d,x,-.127,s*(.496+j*.031),j==1?.489:j==6?.265:.184,j==1?.139:.088,false);
            }
            if(fine)for(int j=0;j<3;j++)fang(d,-2.299,-.063,s*(.085+j*.149),.216,.092,false);
            // Curl the whisker toward the camera plane before the tip
            // is pulled back by the crosswind.
            double drift=.183*sin(t*.947+s*.611);
            stem(d,HONEY,.93,6,-1.948,.195,.484*s,.064,-2.31,.604,.728*s,.049,
                -2.681,.756+drift,1.012*s,.039,-3.134,.573+drift,1.214*s,.033,
                -3.378,.123+drift,1.437*s,.03,-3.231,-.161+drift,1.481*s,.026,
                -2.921,-.217+drift,1.369*s,.019,-2.882,-.013+drift,1.343*s,.013);
            plume(d,LIGHT,HONEY,-1.173,.409,.61*s,-.53,.951,.722*s,.198,-.112,false);
            crest(d,s,t,fine);
            eye(d,s,t,flare,fine);
        }
        for(int i=0;i<3;i++){
            d.push(.416*i-.193,1.044-.133*i,0).lean(-.321-.28*i+.071*sin(t));
            plume(d,cheek,HONEY,0,0,0,.398,.661,-.136,.398,.164,fine);
            plume(d,blaze,HONEY,0,.041,.149,.182,.55,.149,.217,.261,false);
            d.pop();
        }
        d.push(-.974,.729,0).yaw(-PI/2).tip(-.411);
        stone(d,fringe,0,0,0,.298,.488);
        d.pop();
        d.pop();
    }

    private static void fang(FairPaint d,double x,double y,double z,double h,double r,boolean up){
        d.push(x,y,z).lean(up?.172:PI+.154);
        turn(d,6,TOOTH,-.024,r,h*.687,r*.683,h,.003);
        d.pop();
    }
    private void eye(FairPaint d,int s,double t,double flare,boolean fine){
        d.push(-.54,.503,.779*s).yaw((s<0?PI:0)-s*.803);
        double blink=1-.94*pow(max(0,cos(t*.632+.14)),135);
        d.lean(.233*s);
        oval(d,dark,0,0,0,.573,.46,.217,9);
        d.push(0,0,.095).scale(1,blink,1);
        oval(d,EYES,0,0,.101,.482,.361,.108,9);
        oval(d,SNOWCAP,0,0,.137,.416,.287,.101,9);
        d.push(-s*.092+.097*sin(.541*t),.046*sin(t*.304),.237);
        oval(d,iris,0,0,0,.224,.246,.067,9);
        oval(d,EYES,0,0,.054,.131,.218,.034,9);
        if(fine){
            d.box(.033,.084,.095,.098,.096,.036,SNOWCAP);
            d.box(-.063,-.091,.089,.048,.042,.027,LIGHT);
        }
        d.pop();d.pop();
        d.push(0,.273+.092*sin(t*.888+s),.248).lean(flare*s*.59);
        stem(d,brow,.67,6,-s*.55,-.129,0,.077,-s*.25,.071,0,.154,.022,.158,0,.16,
            s*.431,.137,0,.142,s*.678,.266,0,.094,.854*s,.51,0,.017);
        if(fine)plume(d,HONEY,BRASS,-s*.43,.134,0,s*.466,.45,0,.206,-.175*s,false);
        d.pop();d.pop();
        // A cheek flower and a swinging earring sit below the eye.
        d.push(.314,.009,s*1.136).yaw(s<0?PI:0).lean(s*.086*sin(t*1.14));
        for(int i=0;i<(fine?8:5);i++){
            d.lean(2*PI/(fine?8:5));
            plume(d,i%2==0?cheek:dress,HONEY,0,.095,0,0,.518,0,.304,.092,fine);
        }
        oval(d,HONEY,0,0,.104,.198,.189,.091,8);
        stone(d,fringe,0,0,.211,.251,.284);
        tassel(d,cheek,0,-.341,.049,1.173,s*.268+.136*sin(t));
        d.pop();
    }
    private void crest(FairPaint d,int s,double t,boolean fine){
        for(int j=0;j<9;j++){
            double a=1.38-j*.341+.066*sin(t+j);
            double x=.347+.19*cos(a),y=.923*sin(a),z=(.368+.471*cos(a))*s;
            double w=1.67+.34*sin(j*3.774)+.231*cos(t*.684+j*.232);
            double v=sin(a)*1.252+.126*sin(t*.656+j);
            plume(d,j%2==0?fringe:brighten(fringe,41),GOLD,x,y*.623,z,
                x+w,y*.789+v,z+(cos(a)*.551+.153)*s,.851,-.41,fine);
            if(fine)plume(d,j%3==0?brow:cheek,HONEY,x,y*.691,z+s*.196,
                x+w*.821,y+v*.867,z+.521*s*cos(a),.356,-.437,false);
        }
        for(int i=0;i<4;i++){
            plume(d,brow,SILK,.423-.269*i,-.234,.859*s,.991-.255*i,-1.216+.119*i,1.231*s,.399,-.231,fine);
        }
        if(red){
            stem(d,HONEY,.88,8,.014,1.016,.477*s,.211,.557,1.427,.744*s,.194,
                1.364,1.651,1.162*s,.133,1.799,1.978,1.312*s,.098,1.971,2.461,1.232*s,.006);
            stem(d,GOLD,1,7,.681,1.465,.801*s,.127,.76,1.955,.932*s,.126,.651,2.196,.871*s,.021);
            stem(d,GOLD,1,7,1.224,1.615,1.026*s,.112,2.27,1.641,1.294*s,.091,2.593,1.793,1.418*s,.017);
        }else{
            stem(d,SNOWCAP,.739,8,-.121,.963,.591*s,.207,.334,1.77,.818*s,.337,
                1.128,2.297,.934*s,.219,1.819,2.179,1.144*s,.123,2.337,1.732,1.176*s,.012);
            for(int i=0;i<4;i++)plume(d,i%2==0?JADE:BLUE,SNOWCAP,.091+i*.312,1.151,.791*s,
                .594+.39*i,1.583+.251*sin(i*.697),1.354*s,.381,-.26,fine);
            if(fine)tassel(d,HONEY,2.006,1.939,1.131*s,.716,.125*sin(t));
        }
        if(fine){
            stem(d,LIGHT,1,6,.157,.99,.778*s,.064,.591,1.31,.985*s,.054,
                1.294,1.482,1.203*s,.041,1.912,1.655,1.417*s,.013);
        }
    }
}
