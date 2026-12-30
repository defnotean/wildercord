package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import static dev.wildercord.world.sites.oathhold.SilkRoad.*;

/** Three automata, two bell cages and two great birds above the singers.
 * The long hand reads real local time. The moons make one slow revolution
 * over a day. Little lights below correspond to the visitor's own score. */
final class ClockChoir {
    private ClockChoir(){}
    private static final int MIDNIGHT=0x0c1244,NAVY=0x1b328c,CREAM=0xffedc7,WARM=0xe9a04c;
    // The singers stand on the step one block above the dial's origin.
    // Both side balconies project over a music stand. Leave the tallest
    // head and the space a visitor looks through clear of the lower bowls.
    static double height(int side){return side==0?5.229:4.467;}
    static double size(int side){return side==0?1.264:.91;}
    static void play(FairPaint d,double t,long day,int bits,boolean fine,boolean night){
        int seam=first(bits);
        int pick=dragon(bits);
        d.push(0,12.454,1.033);
        dial(d,t,day,fine,night);
        d.pop();
        for(int s:SIDE){
            pipes(d,t,s,fine,night);
            balcony(d,t,s*5.571,s,fine);
            bird(d,t,s,fine);
            belfry(d,t,s,fine,night);
            for(int x:new int[]{26,31}){
                d.push(s*x,7.402,2);
                rod(d,HONEY,.105,0,.412,0,0,1.761,0);
                bend(d,HONEY,.097,0,1.761,0,-.29*s,2.122,0,-1.091*s,2.337,0,-1.572*s,1.882,0,
                    -1.652*s,.938,0);
                d.push(-1.652*s,-.141,0).yaw(s*(.162+.192*sin(.053*t+x))).lean(.17*cos(.084*t+x));
                glow(d);
                moon(d,1.112,s,true);
                tassel(d,Enamel.BLUE,0,-.894,0,.708,.146*cos(t*.153+s));
                d.pop();d.pop();
                d.stallLight(night);
            }
        }
        balcony(d,t,0,0,fine);
        for(int s=-1;s<=1;s++){
            int ink=s==0?GOLD:s<0?VERMILION:SKY;
            boolean bright=pick!=0 || (s==0?knot(bits):s==seam);
            boolean aim=stage(bits) && pick==0 && (seam==0?s!=0:knot(bits)?s==-seam:s==0);
            // Bring all three stops forward of the lower brass rail.
            d.push(-s*3,1.544,1.833);
            d.push(0,0,0).tip(PI/2);
            turn(d,16,RIM,-.356,.432,-.098,.499,-.048,.505);
            turn(d,16,ink,-.048,.505,.018,.449,.019,0);
            d.pop();
            if(aim || bright)glow(d);
            halo(d,.476,.082,16);
            d.push(0,0,.042).lean(t*(bright?.055:.014));
            sun(d,.413,8);
            d.pop();
            d.push(0,0,.055);
            stone(d,ink,0,0,.083,.649,.681);
            d.pop();
            if(aim){
                d.push(0,.913+.122*sin(t*.129),0).lean(PI);
                plume(d,LIGHT,HONEY,0,-.259,0,0,.302,0,.386,.0,false);
                d.pop();
            }
            d.pop();
            d.stallLight(night);
        }
    }

    private static void dial(FairPaint d,double t,long day,boolean fine,boolean night){
        int n=fine?54:34;
        d.push(0,0,0).tip(PI/2);
        turn(d,n,MIDNIGHT,-.47,5.65,.002,5.73,.021,0);
        d.pop();
        halo(d,5.811,.292,n);
        halo(d,4.487,.139,n);
        halo(d,3.657,.157,n);
        double time=(floorMod(day,24000)+6000)/1000.;
        d.push(0,0,.128).lean(PI*time/12);
        for(int i=0;i<12;i++){
            d.lean(PI/6);
            d.push(0,5.133,0).lean(-PI*i/6);
            if(i==0 || i==6)oval(d,i==0?LIGHT:NAVY,0,0,0,.448,.448,.154,10);
            else moon(d,.462,i<6?-1:1,false);
            d.pop();
            if(fine)for(int j=0;j<3;j++){
                d.push(0,0,0).lean((j+1)*PI/24);
                d.box(0,4.972+.414*(j%2),0,.068,.08,.067,LIGHT);
                d.pop();
            }
        }
        d.pop();
        glow(d);
        for(int i=0;i<12;i++){
            d.lean(PI/6);
            stone(d,i%3==0?LIGHT:HONEY,0,4.063,.122,.224,.527);
            rod(d,WARM,.038,0,.282,.092,0,3.596,.092);
            if(fine)for(int j=1;j<5;j++){
                d.push(0,0,0).lean(j*PI/30);
                d.box(0,3.881,.121,.032,.239,.047,GOLD);
                d.pop();
            }
        }
        d.push(0,0,.237).lean(t*.011);
        halo(d,1.982,.043,24);
        halo(d,2.717,.052,30);
        for(int i=0;i<7;i++){
            d.lean(2*PI/7);
            oval(d,i%2==0?JADE:HONEY,0,i%2==0?1.982:2.717,0,.124,.125,.117,6);
        }
        d.pop();
        for(int i=0;i<2;i++){
            d.push(0,0,.352+i*.167).lean(-time*PI*(i==0?1/6.:2));
            double y=i==0?2.677:3.867;
            rod(d,i==0?GOLD:LIGHT,.124,0,-1.631,0,0,y,0);
            stone(d,i==0?FIRE:JADE,0,y-.31,.057,.521,.824);
            d.pop();
        }
        d.push(0,0,.687).lean(-.021*t);
        sun(d,1.228,18);
        oval(d,LIGHT,0,0,.182,.381,.383,.317,10);
        d.pop();
        d.stallLight(night);
    }
    static void moon(FairPaint d,double size,int s,boolean fine){
        d.push(0,0,0).scale(size);
        stem(d,LIGHT,1.414,fine?9:5,.419*s,.842,0,.008,-.206*s,.796,0,.179,-.619*s,.348,0,.291,
            -.639*s,-.198,0,.322,-.384*s,-.618,0,.262,.154*s,-.856,0,.176,.683*s,-.662,0,.012);
        if(fine){
            d.push(.352*s,0,0).lean(.26);
            sun(d,.326,6);
            d.pop();
        }
        d.pop();
    }

    private static void pipes(FairPaint d,double t,int s,boolean fine,boolean night){
        for(int i=0;i<22;i++){
            double a=.672*i+.523,x=a*s;
            double y=1.751+.61*(1+cos(i*.6));
            double top=i<6?5.76+.971*i:i<14?10.396-.663*(i-5):6.17+.416*(i-14);
            double z=i==11 || i==21?1.82:.946;
            d.push(x,y,z);
            double h=top-y;
            turn(d,fine?10:7,GOLD,-.008,.092,.31,.238,h-.243,.238,h,.311,h,.229,h-.457,.213);
            rim(d,.374,.291,.135,.035,BRASS,8);
            d.box(0,1,.228,.259,.267,.046,MIDNIGHT);
            d.box(0,1.117,.256,.286,.047,.056,LIGHT);
            // A tremor passes from pipe to pipe as the figures turn.
            double r=pow(max(0,cos(t*.118-i*.72+s*1.077)),4);
            if(fine){
                glow(d);
                d.box(0,.938+.103*r,.263,.211,.036+.169*r,.019,0xffda81);
                d.stallLight(night);
                d.line(-.116,1.344,.203,-.116,h-.256,.24,.021,CANDLE);
                rim(d,h-.176,.316,.113,.026,HONEY,9);
            }
            d.pop();
        }
        for(int k=0;k<3;k++){
            d.push((2.247+k*5.036)*s,2.116,1.468);
            d.box(0,0,0,4.342,1.617,.28,MIDNIGHT);
            for(int sign:SIDE){
                d.box(0,.692*sign,.121,4.542,.178,.352,HONEY);
                d.box(2.27*sign,0,.128,.174,1.724,.352,GOLD);
            }
            for(int j=-2;j<=2;j++){
                double x=.802*j;
                d.push(x,.244*sin(j*1.453),.153).lean((j+t*.017)*s);
                sun(d,j==0?.417:.205,j==0?8:5);
                d.pop();
            }
            d.pop();
        }
    }

    private static void bird(FairPaint d,double t,int s,boolean fine){
        d.push(8.319*s,7.937,1.826).yaw(s==1?0:PI).scale(1.256);
        double nod=sin(t*.046+.21*s);
        double flight=.125+.07*sin(t*.035+s*.2);
        oval(d,SILK,.269,0,0,1.61,.867,.576,10);
        for(int i=0;i<4;i++)
            plume(d,CREAM,HONEY,.118,.297,.142,2.448+.186*i,-.767+.287*i,.218,.87,.244,fine);
        d.push(0,0,0).lean(.066*nod);
        stem(d,SNOWCAP,.816,8,.218,-.606,0,.299,-.782,-.173,0,.67,-1.118,.643,0,.398,
            -.77,1.426,0,.286,-.583,2.014,0,.243,-.763,2.642,0,.213,-1.248,2.945,0,.201,
            -1.742,2.886,0,.247,-2.022,2.657,0,.232);
        for(int i:SIDE){
            bend(d,GOLD,.052,-1.035,-.247,.458*i,-1.095,.655,.349*i,-.769,1.453,.251*i,
                -.584,2.017,.205*i,-.773,2.623,.217*i,-1.262,2.937,.224*i,-1.671,2.88,.254*i);
        }
        d.push(-1.951,2.655,0).lean(.074+.251*nod);
        oval(d,SNOWCAP,0,0,0,.548,.347,.313,10);
        stem(d,BRASS,1.223,6,-.344,.039,0,.204,-.607,-.131,0,.171,-.992,-.546,0,.03);
        for(int i:SIDE){
            d.push(-.151,0,.296*i).yaw(i<0?PI:0);
            oval(d,LEAD,0,0,0,.091,.091,.048,6);
            d.box(.02,.029,.051,.041,.04,.026,SNOWCAP);
            d.pop();
        }
        d.pop();d.pop();

        for(int j:SIDE){
            d.push(0,0,.427*j).lean(flight);
            for(int i=0;i<11;i++){
                double a=i/10.;
                double x=3.247+1.677*a;
                double y=-.47+4.379*a;
                double z=j*(.126+.047*i);
                plume(d,i%2==0?TOAST:CREAM,HONEY,.376,.033,0,x,y,z,.916,.244,fine);
                plume(d,SNOWCAP,HONEY,.412,.089,.071*j,x-.286,y+.008,z+.083*j,.767,.266,fine);
                plume(d,i%3==0?HONEY:SILK,BRASS,.017,-.144,.179*j,x*.586,y*.636,z+.202*j,.623,.312,fine);
                if(fine)plume(d,SNOWCAP,HONEY,.081,-.23,.236*j,x*.412,y*.481,z+.271*j,.572,.394,false);
            }
            d.pop();
            d.push(-.193,-.083,.979*j).yaw(j<0?PI:0).scale(.821);
            halo(d,.768,.108,18);
            d.push(0,0,.071).lean(-t*.023);
            sun(d,.761,11);
            d.pop();
            stone(d,JADE,0,0,.239,.512,.741);
            d.pop();
        }
        d.pop();
    }
    private static final int TOAST=0xeaac5d;
    private static void balcony(FairPaint d,double t,double x,int s,boolean fine){
        double y=height(s);
        // Twin gilded consoles return into the case behind the singers.
        for(int sign:SIDE){
            double u=x+sign*size(s)*.917;
            rod(d,BRASS,.171,u,2.768,1.376,u,y-.126,2.263);
            rod(d,GOLD,.082,u,2.721,1.432,u,y-.194,2.339);
            d.box(u,2.896,1.528,.381,.256,.332,HONEY);
        }
        d.push(x,y,2.114).scale(size(s));
        // A recessed niche, an arch of voussoirs and a brass railing.
        d.box(0,1.253,-.539,3.558,2.401,.431,MIDNIGHT);
        d.push(0,2.397,-.537).tip(PI/2);
        turn(d,22,MIDNIGHT,-.216,1.78,.226,1.781,.226,0);
        d.pop();
        for(int j=0;j<=14;j++){
            double a=(j-7)*PI/14;
            d.push(1.781*sin(a),2.448+1.781*cos(a),-.278).lean(-a);
            d.box(0,0,0,.433,.368,.514,j%2==0?CREAM:SNOWCAP);
            d.box(0,.183,.144,.461,.144,.345,HONEY);
            d.pop();
        }
        for(int sign:SIDE){
            d.push(sign*1.781,0,-.263);
            turn(d,9,SNOWCAP,0,.269,.117,.306,.526,.16,2.136,.16,2.269,.298,2.48,.268);
            rim(d,2.282,.318,.174,.032,HONEY,9);
            d.pop();
        }
        turn(d,16,CREAM,-.51,.871,-.221,1.577,-.221,1.813,.031,1.911,.031,0);
        rim(d,-.069,1.916,.183,.018,HONEY,16);
        for(int j=-4;j<=4;j++){
            d.push(0,0,0).yaw(j*PI/9);
            rod(d,BRASS,.069,0,0,1.683,0,.691,1.683);
            oval(d,HONEY,0,.707,1.683,.094,.117,.101,6);
            if(j<4)rod(d,HONEY,.086,0,.617,1.683,.577,.617,1.583);
            d.pop();
        }

        double a=.09*t+s*1.674;
        d.push(0,.076,.669).yaw(1.073*sin(a*.36)+.383*s).lean(.052*cos(a));
        int dress=s>0?VERMILION:s==0?Enamel.BLUE:PEACOCK;
        int hair=s<0?OXIDE:s>0?BRASS:LEAD;
        turn(d,14,BRASS,0,.923,.103,.929,.171,.81);
        turn(d,14,dress,.161,.924,.389,.692,1.139,.331,1.643,.44,1.808,.187);
        for(int i=0;i<10;i++){
            d.yaw(PI*.2);
            plume(d,CREAM,HONEY,0,1.217,.359,0,.08,.939,.341,.117,fine);
        }
        for(int k:SIDE){
            d.push(.378*k,1.567,0).lean(k*(.316+.492*sin(a+k)));
            rod(d,CREAM,.207,0,0,0,.647*k,.218,0);
            rod(d,SNOWCAP,.17,.647*k,.218,0,.978*k,.437,.115);
            d.box(1.034*k,.49,.127,.176,.23,.181,0xffcb88);
            d.pop();
        }
        d.push(0,2.167,0).lean(-.17*sin(a));
        oval(d,hair,0,.087,-.109,.57,.597,.523,9);
        d.box(0,-.034,.173,.784,.726,.682,0xffcc8c);
        for(int k:SIDE){
            d.box(.173*k,-.052,.53,.088,.113,.033,LEAD);
            d.box(.428*k,.21,.24,.116,.512,.552,hair);
            plume(d,HONEY,GOLD,0,.437,0,.338*k,.826,0,.299,.139,false);
        }
        rim(d,.476,.427,.12,.035,HONEY,9);
        d.pop();d.pop();d.pop();
    }

    private static void belfry(FairPaint d,double t,int s,boolean fine,boolean night){
        d.push(18*s,0,1.014);
        for(int j=-3;j<=3;j++){
            d.push(j*.732,9.447+.059*j*j,.016).lean(.126*j);
            d.box(0,0,0,.814,1.972,.543,j%2==0?NAVY:MIDNIGHT);
            d.box(0,-.823,.073,.846,.131,.681,HONEY);
            if(fine){
                d.push(0,-.114,.326);
                sun(d,.248,6);
                d.pop();
            }
            d.pop();
        }
        for(int j:SIDE){
            d.push(1.136*j,7.331,.479).lean(.23*sin(t*.082+2*j+s));
            d.box(0,.416,0,.079,1.498,.068,BRASS);
            turn(d,14,GOLD,-2.321,.832,-2.189,.849,-1.823,.551,-.674,.483,-.28,.219,0,.145);
            rim(d,-2.044,.801,.163,.045,HONEY,14);
            turn(d,14,RIM,-2.339,.828,-2.338,0);
            d.push(0,-1.771,0).lean(.347*sin(t*.082+1.4*j));
            oval(d,RIM,0,-.615,0,.176,.293,.165,8);
            d.pop();d.pop();
        }
        glow(d);
        for(int i=0;i<5;i++){
            double x=(i-2)*.88;
            d.push(x,7.892+.079*x*x,.726).lean(.092*cos(i+t*.079));
            stone(d,LIGHT,0,0,0,.241,.396);
            d.pop();
        }
        d.stallLight(night);
        d.pop();
    }
}
