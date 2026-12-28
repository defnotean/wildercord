package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.WildCamp;
import dev.wildercord.world.sites.oathhold.WildCamp.Act;

/** Articulated paper figures from the naturalists' press. Feet are
 * relative to the ground. The spine, gaze and ears can keep moving
 * independently even when a figure is at rest. +z faces the visitor. */
final class HearthAnimal {
    private HearthAnimal(){}
    private static final int NIGHT=0x16112b,PEAT=0x54223a,WOOD=0x963917,TAN=0xd65318,
        OAT=0xffdda4,ICE=0xadeafd,SHINE=0x57ffe1,BERRY=0xef3666,
        SHELL=0x414315,HERB=0x81b719,BUD=0xcfe330,PEAR=0xf3ca60;

    static int color(WildCamp c){
        return switch(c){
            case STAG->SHINE;
            case HARE->ICE;
            case HEDGE->GOLD;
            case MOTH->0xff45be;
            case FOX->0xff4e0e;
            case MOSS->BUD;
        };
    }
    static void draw(FairPaint d,WildCamp c,double t,Act a,int k){
        double breath=sin(t*.139+c.slot()*7);
        double blink=1-.969*pow(max(0,cos(t*(.063+.004*c.slot())+1.13*c.slot())),126);
        d.push(a.x(),a.y(),a.z()).yaw(a.yaw());
        if(a.small())d.scale(switch(c){
            case STAG->.692;
            case MOSS->.493;
            case HEDGE->.638;
            default->.561;
        });
        switch(c){
            case STAG->stag(d,t,a,k,blink,breath);
            case HARE->hare(d,t,a,k,blink,breath);
            case HEDGE->hedge(d,t,a,k,blink,breath);
            case MOTH->moth(d,t,a,k,blink,breath);
            case FOX->fox(d,t,a,k,blink,breath);
            case MOSS->tortoise(d,t,a,k,blink,breath);
        }
        d.pop();
    }
    private static void eye(FairPaint d,int s,int iris,double x,double y,double z,double r,double open,int k){
        d.push(x*s,y,z).yaw(s*.84).scale(r,r*open,r);
        if(k>0){
            oval(d,NIGHT,0,0,0,1,1.109,.47,7);
            oval(d,iris,0,-.167,.268,.86,.86,.363,7);
            oval(d,NIGHT,-.019*s,.115,.475,.563,.791,.225,6);
            oval(d,0xffffff,-.296*s,.423,.661,.24,.263,.103,5);
            if(k>1)d.box(.254*s,-.534,.593,.247,.18,.11,0xffffff);
        }else d.box(0,0,0,1.664,1.83,.75,NIGHT);
        d.pop();
    }
    private static void antler(FairPaint d,int s,double t,double bloom,int k){
        d.push(.172*s,.276,-.063).scale(s,1,1).lean(-.028*bloom);
        int n=k>0?7:4;
        stem(d,0x088e96,.918,n,0,0,0,.093, .117,.322,-.049,.081, .412,.49,-.171,.071,
            .694,.53,-.261,.066, .932,.674,-.339,.054, 1.061,.899,-.273,.037, 1.12,1.122,-.141,0);
        stem(d,0x28e0c3,.908,n,.401,.483,-.16,.062,.438,.741,-.117,.057,.424,.927,.029,.042,.48,1.139,.197,0);
        stem(d,SHINE,.861,n,.683,.528,-.26,.064,.853,.799,-.13,.044,.783,1.033,.024,0);
        stem(d,0x12c7b0,.926,n,.122,.32,-.05,.058,.079,.621,.108,.061,.18,.851,.178,0);
        if(k>0){
            stem(d,0xb6ffec,.67,5,.113,.348,.023,.029,.42,.537,-.11,.029,.696,.583,-.21,.021,.862,.687,-.19,0);
            shard(d,0xf4ffe3,SHINE,.402,.657,-.095,.576,.99,.054,.092,.071,false);
            shard(d,SHINE,0xb5ffe9,.963,.729,-.297,1.218,.863,-.265,.082,.061,false);
            for(int i=0;i<4;i++){
                double r=t*.073+i*11;
                glint(d,.143+.291*i,.957+.123*sin(r),.191-.09*i,(.039+.035*bloom)*(1+.526*sin(r+.66)),0xb0fff1);
            }
        }
        d.pop();
    }

    private static void stag(FairPaint d,double t,Act a,int k,double open,double breath){
        double p=2*PI*a.stride(),bow=.91*a.trick()+.261*a.rest();
        double y=(a.small()?1.521:1.441)+.047*a.pace()*cos(2*p)-.078*bow;
        int n=k>0?10:6;
        for(int s:SIDE)for(int pair:SIDE){
            double u=p+(s>0?PI:0)+(pair>0?.61:3.581);
            double dz=.38*a.pace()*cos(u)+.073*s;
            double lift=.082+.265*a.pace()*max(0,sin(u));
            double z=.531*pair,x=s*.215,ankle=z+dz,elbow=z-.16*pair+.324*dz;
            double knee=.647+.469*lift;
            beam(d,TAN,.26,.267,x,y,z,x,knee,elbow);
            oval(d,pair>0?TAN:WOOD,x,y-.098,z,.177,.43,.196,n);
            beam(d,WOOD,.13,.14,x,knee,elbow,x,lift+.217,ankle);
            rod(d,PEAT,.121,x,lift+.25,ankle,x,lift,ankle+.053);
            d.box(x,lift,ankle+.084,.14,.156,.206,NIGHT);
            if(k>0)d.box(x,lift+.213,ankle,.134,.045,.14,CANDLE);
        }
        d.push(0,y,0).tip(.113*bow);
        if(a.small())d.scale(1,.88,.91);
        oval(d,WOOD,0,-.017,-.059,.388,.389,.915,n);
        oval(d,TAN,0,.036,-.017,.403,.406,.819,n);
        oval(d,OAT,0,-.061,.556,.333,.401,.36,n);
        plume(d,OAT,SILK,0,.165,-.684,0,.272+.076*breath,-1.191,.332,.11,false);
        if(k>0)for(int s:SIDE)for(int i=0;i<9;i++){
            double z=-.555+.105*i;
            double h=.147+.083*sin(3.97*i);
            double x=.411*sqrt(max(.01,1-pow(z/.846,2)-pow((h-.048)/.432,2)));
            oval(d,i%3==0?OAT:SILK,s*x,h,z,.024,.032,.059,5);
        }
        d.push(0,.031,.513).tip(.38+.778*bow+.047*breath).yaw(.263*sin(.071*t));
        if(a.small())d.scale(1,.806,1);
        turn(d,n,TAN,-.11,.235,.03,.329,.492,.275,.977,.162,1.11,.142);
        for(int i=0;i<4;i++)plume(d,i==0?SILK:OAT,OAT,0,.794-i*.11,.138+i*.021,
            .039*sin(i),.08-i*.132,.402-.017*i,.336+.039*i,.07,false);
        d.push(0,1.005,0).tip(-.36+.07*breath+.236*bow).yaw(.247*sin(t*.063+1.68));
        if(a.small())d.scale(1.232,1.683,1.401).tip(-.21).lean(.121*sin(t*.188));
        oval(d,TAN,0,.106,0,.323,.36,.357,n);
        oval(d,OAT,0,-.068,.288,.235,.179,.38,n);
        oval(d,FIRE,0,.014,.34,.214,.134,.309,n);
        oval(d,NIGHT,0,.021,.631,.151,.094,.073,7);
        for(int s:SIDE){
            eye(d,s,SHINE,.219,.116,.23,.081,open,k);
            if(a.small()){
                oval(d,OAT,s*.124,.277,.244,.047,.048,.048,6);
                double flick=sin(t*.288+s*.98)*.102;
                plume(d,WOOD,PEAT,s*.184,.197,-.092,s*(.562+flick),.637-flick,-.199,.344,0,false);
                plume(d,OAT,PEAT,s*.201,.203,-.071,s*(.504+flick),.568-flick,-.144,.187,0,false);
            }else{
                plume(d,WOOD,PEAT,s*.214,.139,-.128,s*.667,.483+s*.067*sin(t*.192),-.293,.394,-s*.119,false);
                plume(d,OAT,PEAT,s*.253,.174,-.104,s*.594,.449+s*.067*sin(t*.192),-.22,.176,0,false);
                antler(d,s,t,a.trick(),k);
            }
        }
        if(a.small())glint(d,0,.233,.327,.098,SHINE);
        else shard(d,SHINE,LIGHT,0,.131,.339,0,.432,.172,.13,.085,false);
        d.pop();d.pop();d.pop();
    }

    private static void hare(FairPaint d,double t,Act a,int k,double open,double breath){
        int n=k>0?10:6;
        double p=2*PI*a.stride()-.8;
        double hop=a.pace()*cos(p),stretch=.674*a.trick()+.178*breath;
        double rise=.041*breath+.087*stretch;
        for(int s:SIDE){
            d.push(.242*s,.122,-.317).tip(.504*hop);
            oval(d,0xc0cbff,0,0,.174,.14,.107,.387,8);
            oval(d,SNOWCAP,0,.392+.047*hop,.005,.213,.457,.32,n);
            d.pop();
            double y=.104+.333*a.trick()+.121*abs(hop);
            d.push(.153*s,y,.49+.118*hop).tip(.698*a.trick()-.383*hop);
            oval(d,0xd4ecff,0,.25,-.045,.115,.31,.134,7);
            oval(d,SNOWCAP,0,0,.091,.126,.102,.172,7);
            d.pop();
        }
        d.push(0,.633+rise,-.11).tip(-.351*stretch-.389*hop);
        oval(d,0xb8cafa,0,0,0,.392,.477,.661,n);
        oval(d,SNOWCAP,0,.068,.038,.385,.471,.628,n);
        oval(d,SNOWCAP,0,.029,-.718,.208,.214,.205,8);
        oval(d,ICE,0,.106,.398,.336,.462,.372,n);
        for(int i=0;i<5;i++){
            double r=(i-2)*.541;
            plume(d,i%2==0?SNOWCAP:0xdedcff,ICE,.282*sin(r),.413,.419+.083*cos(r),
                .39*sin(r),-.274+.052*breath,.42+.371*cos(r),.347,0,false);
        }
        if(k>0)glint(d,.013,.138,.841,.095,0xff94af);
        d.push(0,.551,.592).tip(.094-.224*a.trick()+.326*a.rest()).yaw(.439*sin(t*.066)+.17*hop);
        if(a.small())d.scale(1.19);
        oval(d,SNOWCAP,0,0,0,.351,.346,.349,n);
        for(int s:SIDE){
            d.push(s*.159,.184,-.083).lean(-s*(.39+.192*sin(t*.211+s))).tip(-.438+.122*s+.513*stretch-.307*hop);
            if(a.small())d.scale(1,.673,1).tip(s==1?-.87:.179);
            // Three nested folds leave the outside edge blue in silhouette.
            plume(d,INDIGO,ICE,0,0,0,.171*s,1.197,-.182,.425,.024*s,false);
            plume(d,SNOWCAP,ICE,0,0,.038,.159*s,1.082,-.094,.401,.024*s,false);
            plume(d,BERRY,ICE,0,.13,.095,.141*s,.978,-.071,.235,.035*s,false);
            d.pop();
            eye(d,s,0x91348f,.236,.049,.237,.091,open,k);
            oval(d,0xfffbdb,s*.102,-.077,.284,.149,.139,.138,8);
            if(k>0)for(int j=-1;j<=1;j++)
                d.line(s*.124,-.095,.391,s*(.491+.053*cos(j)),-.101+.124*j+.039*breath,.468,.009,ICE);
        }
        oval(d,BERRY,0,-.054,.412,.058,.049+.019*sin(t*.617),.036,6);
        d.pop();d.pop();
    }

    private static void hedge(FairPaint d,double t,Act a,int k,double open,double breath){
        double curl=a.trick(),q=a.stride()*PI*2;
        int n=k>0?10:6;
        for(int s:SIDE)for(int p:SIDE){
            double u=q+(p*s>0?PI:0);
            double y=.114+max(0,sin(u))*.119*a.pace()+.428*curl;
            oval(d,WOOD,.223*s*(1-.5*curl),y,p*.291+.148*a.pace()*cos(u),.094,.123,.174,6);
        }
        double cycle=WildCamp.HEDGE.phase(t);
        double roll=curl>.98?2*PI*step(cycle,.457,.561):0;
        double hop=.538*(1-cos(roll))+.198*abs(sin(roll));
        d.push(0,.551+.027*breath+.214*curl+hop,0).lean(.073*a.pace()*sin(q)).tip(roll);
        oval(d,OAT,0,0,0,.48,.442,.618,n);
        oval(d,PEAT,0,.181,-.124,.584,.518,.669,n);
        // Short bands of pale ochre across the chocolate quills.
        // The outside rows hinge forward to protect the snout.
        for(int i=-3;i<=3;i++){
            double m=i/3.;
            int rows=k==0?5:k==1?8:12;
            for(int j=0;j<rows;j++){
                double u=(-.88+(j+.23*(i&1))*2.88/rows)*(1+.433*curl);
                double h=sqrt(max(.15,1-.89*m*m));
                double length=.41+.072*cos(j*9.8+i)+.08*curl;
                d.push(.483*m,.164+.407*h*cos(u),-.15-.537*h*sin(u))
                    .lean(-m*1.116).tip(-u-.554*(1-curl)+.047*breath);
                int color=(j+i*4)%3==0?TAN:(i+j)%3==1?0x712430:0xb74514;
                if(k>1){
                    turn(d,5,color,-.187,.046,.043,.172,length*.543,.103);
                    turn(d,5,PEAR,length*.543,.103,length*.61,.084);
                    turn(d,5,WOOD,length*.61,.084,length*.78,.061);
                    turn(d,5,OAT,length*.78,.061,length,0);
                }else turn(d,5,color,-.17,.117,.068,.192,length,0);
                d.pop();
            }
        }
        d.push(0,.033-.137*curl,.523-.472*curl).yaw(.317*sin(t*.077)).tip(.11+.727*curl+.19*a.rest());
        if(a.small())d.scale(1.234);
        oval(d,0xffac55,0,.047,0,.414,.356,.384,n);
        d.push(0,-.077,.079).tip(PI*.5);
        turn(d,n,OAT,-.168,.224,.044,.343,.3,.194,.572,.058);
        d.pop();
        oval(d,PEAT,0,-.079+.021*sin(t*.506),.655,.089,.066,.089,7);
        for(int s:SIDE){
            eye(d,s,WOOD,.259,.069,.253,.084,open*(1-.945*curl),k);
            oval(d,TAN,.356*s,.202,-.065,.093,.147,.14,7);
            oval(d,WOOD,.382*s,.203,.024,.052,.084,.065,6);
            if(k>0)for(int i=0;i<3;i++)
                d.line(.143*s,-.141+.048*i,.529,.536*s,-.153+.08*i,.471+.034*sin(t*.243),.007,OAT);
        }
        d.pop();d.pop();
    }

    private static void eyeSpot(FairPaint d,int border,int iris,double x,double y,double w,double h,int k){
        // The reverses of the wings carry the same markings.
        oval(d,border,x,y,0,w,h,.086,8);
        oval(d,iris,x,y,0,w*.792,h*.798,.12,8);
        if(k>0){
            oval(d,NIGHT,x-.047,y+.05,0,w*.504,h*.477,.144,8);
            oval(d,SILK,x-.112,y+.104,0,w*.202,h*.21,.155,5);
        }
    }
    private static void moth(FairPaint d,double t,Act a,int k,double open,double breath){
        double phase=t*(a.small()?.598:.419)+.205*sin(t*.31);
        double flap=sin(phase)*(.901-.563*a.trick())+.177;
        d.push(0,.191,0).tip(-.258+.227*breath).lean(.176*sin(t*.113));
        for(int s:SIDE){
            d.push(0,0,-.036).scale(s,1,1).yaw(-.673*flap+.141).lean(.039*cos(phase));
            // Streamer, lower wing, purple eye and border beads.
            double tail=.172*sin(phase-.76);
            stem(d,0xf52da0,.42,6,.537,-.351,0,.031,.924,-.682,0,.102,.876,-1.116,tail,.066,1.041,-1.328,0,0);
            shard(d,HONEY,LIGHT,.899,-1.079,tail,1.04,-1.353,.021,.142,.121,false);
            plume(d,INDIGO,GOLD,.073,.113,0,1.093,-.988,0,1.437,-.083,false);
            plume(d,a.small()?GOLD:0xef35ab,GOLD,.048,.096,.023,1.037,-.891,.038,1.291,-.056,false);
            eyeSpot(d,0xe471d5,HONEY,.619,-.409,.305,.328,k);
            if(k>0)for(int j=0;j<4;j++)oval(d,OAT,.263+.159*j,-.504-.103*j,0,.038,.056,.092,5);
            d.pop();
            d.push(0,.111,0).scale(s,1,1).yaw(-flap).lean(.081*cos(phase));
            // The veined top fan has a separate pivot. A sharp change in
            // hue at the joint reads even when the actor is quite small.
            for(int i=0;i<5;i++){
                double q=i/4.;
                double x=1.91-.679*q,y=.912-1.167*q;
                plume(d,i==0?HONEY:PEACOCK,INDIGO,.029,.032,0,x,y,0,.665,.021,false);
                plume(d,a.small()?i%2==0?CORAL:0xff9050:i%2==0?0x22cec1:SHINE,PEACOCK,.058,.027,.011,x*.939,y*.939,.015,.402,0,false);
                if(k>0)oval(d,i==0?OAT:LIGHT,x*.872,y*.872,0,.047,.065,.091,6);
            }
            eyeSpot(d,0x20d1b8,HONEY,.894,.312,.351,.283,k);
            d.pop();
        }
        oval(d,BRASS,0,0,0,.192,.596,.158,8);
        oval(d,HONEY,0,.251,.087,.204,.291,.19,8);
        oval(d,LIGHT,0,.419,.067,.242,.209,.199,8);
        for(int i=0;i<5;i++)d.box(0,-.108*i,.127,.216-.023*i,.056,.046,i%2==0?OAT:BRASS);
        for(int s:SIDE){
            eye(d,s,PEACOCK,.161,.431,.196,.074,open,k);
            stem(d,HONEY,1,5,.094*s,.51,.056,.033,.236*s,.749,.081,.033,.542*s,.963+.067*breath,.068,.022);
            plume(d,LIGHT,BRASS,.418*s,.834,.059,.683*s,.981+.083*breath,.136,.172,-s*.16,false);
            if(k>0)for(int i=0;i<3;i++){
                double q=.073*sin(phase*.5+i);
                bend(d,PEAT,.031,.126*s,.242-.118*i,.147,.234*s,.163-.147*i,.354,.322*s,.032-.147*i,.289+q);
            }
        }
        d.pop();
    }

    private static void fox(FairPaint d,double t,Act a,int k,double open,double breath){
        double p=a.stride()*2*PI;
        double sit=a.rest()*.94;
        double spring=a.trick();
        double back=.812+.062*sin(2*p)*a.pace()-.247*sit;
        int n=k>0?10:6;
        for(int s:SIDE)for(int pair:SIDE){
            double r=p+(s*pair>0?PI:0)+.34*pair;
            double z=.438*pair,step=.339*a.pace()*cos(r)+.085*s;
            double foot=z+step-pair*(.493*sit+.171*spring);
            double y=.091+.233*max(0,sin(r))*a.pace()+.231*spring;
            double mid=z-pair*.176+step*.328;
            double j=(back+y)*.5;
            beam(d,TAN,.177,.206,.192*s,back,z,.193*s,j,mid);
            oval(d,FIRE,.192*s,back+.149*pair*sit,z,.161,.281,.193,8);
            rod(d,PEAT,.114,.193*s,j+.048,mid,.21*s,y,foot);
            oval(d,NIGHT,.21*s,y,foot+.048,.086,.092,.14,7);
        }
        d.push(0,back,0).tip(-.377*sit-.329*spring*cos(t*.101));
        oval(d,TAN,0,.119,-.011,.346,.337,.756,n);
        oval(d,FIRE,0,.179,.038,.312,.303,.731,n);
        d.push(0,.108,-.542).yaw(.881*sin(t*.119)+sit*1.296).tip(.282+.117*breath+spring*.33);
        // Carry the white flame all the way down the curling brush.
        d.yaw(PI*.5);
        if(a.small())d.scale(.799,.658,.761);
        double v=.137*sin(t*.158);
        stem(d,TAN,.932,n,0,0,0,.149,.373,.082,0,.308,.872,.377,0,.401,1.213,.729,0,.272,1.221,1.051+v,0,.149);
        stem(d,0xff8920,.949,n,.192,.206,.046,.102,.646,.468,.068,.252,.957,.654,.073,.297,
            1.159,.928,.067,.227,1.123,1.292+v,0,.063,1.009,1.44+v,0,0);
        stem(d,CANDLE,.995,n,.641,.536,.167,.073,.936,.748,.184,.216,1.151,1.004,.129,.154,1.009,1.44+v,0,0);
        if(k>0)for(int i=0;i<3;i++){
            double u=i*.226;
            plume(d,i%2==0?FIRE:LIGHT,LIGHT,.732+u,.328+u,.226,.862+u,.927+u+v,.196,.268,-.136,false);
        }
        d.pop();
        oval(d,SILK,0,.241,.506,.319,.426,.324,n);
        for(int i=-2;i<=2;i++){
            double u=i*.524;
            plume(d,i%2==0?OAT:SILK,LIGHT,.232*sin(u),.53,.483+.113*cos(u),
                .417*sin(u),-.31+.162*abs(i)+.038*breath,.471+.39*cos(u),.366,0,false);
        }
        d.push(0,.693+.046*breath,.626).yaw(.392*sin(t*.099)+.267*sit).tip(.104+.311*spring).lean(.082*sin(t*.118));
        if(a.small())d.scale(1.291);
        oval(d,FIRE,0,0,0,.364,.354,.384,n);
        for(int s:SIDE){
            d.push(.193*s,.189,-.06).lean(-s*(.337+.151*cos(t*.113+s))).tip(-.181+.156*breath);
            if(a.small())d.scale(1,.688,1);
            shard(d,TAN,NIGHT,0,-.174,0,s*.103,.789,.019,.522,.259,false);
            plume(d,0xffac74,PEAT,0,-.042,.138,.09*s,.657,.11,.401,.029,false);
            plume(d,NIGHT,NIGHT,s*.081,.535,.014,.106*s,.83,.023,.161,.06,false);
            d.pop();
            eye(d,s,HONEY,.254,.063,.214,.078,open,k);
            plume(d,OAT,WOOD,.081*s,.112,.329,.308*s,.181,.196,.089,0,false);
            for(int j=0;j<3;j++)
                plume(d,j>0?SILK:OAT,OAT,.061*s,-.114,.332,.506*s,-.044-.101*j,-.003,.224,.038,false);
        }
        oval(d,OAT,0,-.091,.319,.212,.131,.263,n);
        oval(d,NIGHT,0,-.029,.55,.101,.073,.074,7);
        d.pop();d.pop();
    }

    private static void tortoise(FairPaint d,double t,Act a,int k,double open,double breath){
        double p=a.stride()*2*PI,reach=.239*a.trick()-.381*a.rest();
        double y=.676+.057*sin(p)*a.pace();
        int n=k>0?10:6;
        for(int s:SIDE)for(int pair:SIDE){
            double u=p+(s*pair>0?PI:0)+pair*.636;
            double dx=.631+.082*a.pace()*sin(u),dz=pair*.61+.212*a.pace()*cos(u);
            double h=.124*max(0,sin(u))*a.pace();
            d.push(s*dx,h,dz).yaw(s*pair*.49);
            turn(d,7,SHELL,.018,.173,.175,.233,.413,.222,.69,.149);
            for(int j=-1;j<=1;j++){
                plume(d,OAT,SHELL,.104*j,.15,.11*pair,.154*j,.004,.281*pair,.136,0,false);
                if(k>0)for(int i=0;i<3;i++)
                    oval(d,i%2==0?HERB:PEAR,j*.119,.211+.135*i,.176*pair,.069,.077,.051,5);
            }
            d.pop();
        }
        d.push(0,y,0).lean(.063*a.pace()*sin(p));
        oval(d,PEAT,0,0,0,.88,.32,1.142,n);
        oval(d,HERB,0,.128,0,.951,.552,1.09,n);
        d.push(0,.046,0).scale(.923,1,1.096);
        turn(d,n,SHELL,-.035,.967,.047,1.055,.163,.971,.433,.843,.614,.551,.734,0);
        rim(d,.042,1.038,.148,.022,PEAR,n);
        // Domed green scutes, each turned into the shell's tangent.
        for(int j=0;j<2;j++){
            int count=j==0?11:6;
            for(int i=0;i<count;i++){
                d.push(0,0,0).yaw((i+.5*j)*PI*2/count);
                d.push(0,j==0?.279:.549,j==0?.841:.458).tip(j==0?.871:.409);
                int green=i%3==0?HERB:i%3==1?0x7d8f19:0x5c7119;
                turn(d,6,green,-.124,.301,.073,.336,.155,.241,.195,0);
                if(k>0)rim(d,.133,.248,.054,.038,j==0?PEAR:BUD,6);
                d.pop();d.pop();
            }
        }
        d.pop();
        oval(d,HERB,0,.667,.018,.412,.142,.398,n);
        for(int i=a.small()?1:0;i<(a.small()?2:4);i++){
            double q=i*1.64;
            d.push(.425*cos(q),.619,.476*sin(q)).lean(.11*cos(t*.098+i));
            if(i%2==0){
                turn(d,6,OAT,0,.067,.232,.052);
                turn(d,8,CORAL,.166,0,.203,.182,.29,.135,.334,0);
                if(k>0)for(int j=0;j<5;j++){
                    double r=j*1.2566;
                    oval(d,LIGHT,.126*sin(r),.287,.126*cos(r),.032,.031,.031,5);
                }
            }else{
                rod(d,HERB,.048,0,.01,0,.018,.422,0);
                d.push(.019,.438,0).tip(-.438);
                for(int j=0;j<5;j++){
                    d.push(0,0,0).lean(j*PI*2/5);
                    oval(d,j%2==0?BLUE:SKY,0,.122,0,.09,.139,.074,6);
                    d.pop();
                }
                oval(d,HONEY,0,0,.021,.104,.106,.088,6);
                d.pop();
            }
            d.pop();
        }
        d.push(0,-.128,.719).yaw(.319*sin(t*.048)).tip(-.45*reach);
        double z=1.014+reach,h=.682+.227*reach+.052*breath;
        d.push(0,0,0).yaw(-PI*.5);
        stem(d,0x888d17,.941,n,0,0,0,.244,.311,.037,0,.204,.659,.233,0,.173,z,h,0,.183);
        stem(d,PEAR,.901,7,.034,-.146,0,.125,.31,-.094,0,.126,.676,.113,0,.107,z+.124,h-.044,0,.13);
        d.pop();
        d.push(0,h,z).tip(.104+reach).yaw(.271*sin(t*.067));
        if(a.small())d.scale(1.423);
        oval(d,HERB,0,0,0,.293,.253,.319,n);
        oval(d,PEAR,0,-.099,.052,.271,.16,.336,n);
        for(int s:SIDE){
            eye(d,s,GOLD,.209,.046,.171,.087,open,k);
            d.line(.197*s,-.107,.259,0,-.118+.014*breath,.395,.013,WOOD);
            d.box(s*.087,.002,.34,.031,.041,.056,SHELL);
        }
        d.pop();d.pop();d.pop();
    }
}
