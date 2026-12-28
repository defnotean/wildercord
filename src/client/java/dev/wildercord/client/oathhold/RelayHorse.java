package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Positive z is the direction of travel. During stance the hoof
 * travels backwards by exactly the ground distance under the horse.
 * A gathered rear pair pushes off before the lead foot catches. */
final class RelayHorse {
    private RelayHorse(){}
    private static final int[] SIDES={-1,1};
    private static final int[] COAT={0xc77d43,0x70473a,0xead8be,0x493447,0xcd9a55,0x9a4834,0x595861,0xae7f64};
    private static final int[] MANE={0x753735,0x2f202c,0x927377,0x1c1724,0xffdc99,0x321c22,0xe4ded2,0x291c23};

    static void team(FairPaint d,int number,int colour,double t,double steps,double pace,double stride,int detail){
        team(d,number,colour,t,steps,pace,stride,detail,0);
    }
    static void team(FairPaint d,int number,int colour,double t,double steps,double pace,double stride,int detail,int lists){
        int paint=COAT[number%8],mane=MANE[number%8],shade=tone(paint,187);
        int cuts=detail>1?9:6;
        double beat=steps*2*PI;
        double height=1.247+.092*pace*sin(beat-.63)+.014*cos(.144*t);
        double pitch=.081*pace*sin(beat+1.06);
        d.push(0,height,0).tip(pitch);
        oval(d,paint,0,.024,-.076,.453,.456,.919,cuts);
        oval(d,paint,0,.043,-.599,.452,.486,.491,cuts);
        oval(d,paint,0,.009,.498,.421,.542,.457,cuts);
        for(int s:SIDES){
            if(detail>0 && number%4==3){
                oval(d,SNOWCAP,.406*s,.04,-.54,.095,.252,.212,7);
                oval(d,SILK,.406*s,.032,-.267,.081,.189,.174,7);
            }
            // Padded breast collar, traces, buckle and blanket.
            d.box(s*.451,.153,-.33,.078,.498,.741,colour);
            d.box(s*.453,-.069,-.33,.097,.083,.746,GOLD);
            d.box(s*.458,.175,-.1,.081,.618,.104,DARK);
            beam(d,DARK,.092,.181,s*.431,.038,.237,s*.183,-.115,.929);
            d.box(s*.449,.068,.332,.151,.216,.143,COPPER);
            if(detail>0){
                d.box(s*.494,.092,-.461,.06,.26,.028,SILK);
                d.box(s*.494,.092,-.461,.06,.028,.26,SILK);
            }
        }
        d.box(0,.475,-.33,.812,.088,.751,colour);
        d.box(0,.5,-.106,.819,.121,.109,DARK);
        oval(d,GOLD,0,-.113,.941,.191,.186,.083,cuts);

        if(lists!=0)Trapper.cloth(d,lists,beat,detail);
        double bend=.62+.147*pace*sin(beat-.24)+.027*cos(.114*t);
        d.push(0,.178,.462).tip(bend);
        oval(d,paint,0,.421,0,.322,.719,.346,cuts);
        for(int k=0;k<5;k++){
            double w=.061*sin(beat+t*.063-k);
            oval(d,mane,w,.221+k*.172,-.294,.111,.202,.193+.067*pace,6);
        }
        d.push(0,.85,.013).tip(-bend+.63+.06*cos(t*.139)).yaw(.096*cos(t*.092)*(1-pace));
        oval(d,paint,0,.019,.031,.253,.301,.386,cuts);
        oval(d,paint,0,.018,.394,.187,.189,.329,cuts);
        oval(d,shade,0,-.01,.641,.194,.169,.211,cuts);
        d.box(0,.022,.548,.392,.347,.063,OXIDE);
        d.box(0,.21,.152,.484,.064,.074,colour);
        if((number&1)==0){
            d.box(0,.222,.246,.091,.062,.244,SNOWCAP);
            d.box(0,.179,.454,.076,.053,.245,SNOWCAP);
        }
        for(int s:SIDES){
            d.push(.147*s,.215,-.084).lean(s*-.253).tip(-.527+.182*cos(.11*t+3*s));
            oval(d,paint,0,.142,0,.081,.199,.072,6);
            if(detail>0)oval(d,OXIDE,0,.159,.052,.04,.151,.036,6);
            d.pop();
            double blink=((t+number*57)%136)<3?.012:.072;
            d.box(.246*s,.116,.126,.059,blink,.077,STEEL);
            if(detail>0 && blink>.02)d.box(.277*s,.129,.144,.013,.027,.031,SNOWCAP);
            d.box(.132*s,.043,.775,.062,.051,.045,DARK);
            beam(d,OXIDE,.039,.054,.244*s,.202,.141,.181*s,-.061,.532);
            oval(d,GOLD,.192*s,-.022,.556,.051,.072,.07,6);
        }
        if(detail>0){
            d.box(0,-.096,.739,.271,.023,.124,DARK);
            oval(d,mane,0,.239,-.026,.113,.175,.186,6);
            d.push(0,.245,.142).tip(-.97);
            plume(d,colour,GOLD,0,0,0,.02,.39,-.158,.116,.54,true);
            d.pop();
        }
        if(lists!=0)Trapper.mask(d,lists,beat,detail);
        d.pop();d.pop();
        // A fan of locks opens behind the croup as the pace rises.
        for(int j=-1;j<=1;j++){
            double x=.047*j,y=.291,z=-.893;
            for(int k=1;k<=(detail==0?2:4);k++){
                double q=k/(detail==0?2.:4.);
                double u=j*.147*q+.189*q*sin(.105*t+1.578*q);
                double v=.29-1.233*q+.379*pace*q+.084*sin(t*.217+j+q)*pace;
                double w=-.896-.438*sin(q*1.911)-pace*.526*q;
                beam(d,j==0?mane:tone(mane,191),.112,.21-.088*q,x,y,z,u,v,w);
                x=u;y=v;z=w;
            }
        }
        d.pop();
        for(int side:SIDES)for(int end:SIDES)
            leg(d,side,end,steps,pace,stride,height,pitch,paint,shade,(side*end>0) != (number%3==0),detail);
    }

    private static void leg(FairPaint d,int side,int end,double steps,double speed,double stride,double h,double pitch,
                            int coat,int dark,boolean sock,int detail){
        boolean front=end>0;
        double c=steps+(front?.45:.016)+(side>0?.147:0);
        c-=floor(c);
        double stance=.294;
        double swing=max(0,(c-stance)/(1-stance));
        double rise=sin(PI*swing);
        double planted=c<stance?stance*.5-c:stance*(swing*swing*(3-2*swing)-.5)
            -.061*sin(PI*2*swing);
        double footZ=.593*end+min(1,speed*(stride<2?9.8:1.23))*planted*stride;
        double footY=.102+speed*(front?.461:.353)*rise*rise;
        double rootX=side*.247,rootZ=.542*end;
        double rootY=h-pitch*rootZ;
        double fold=rise*speed;
        double ankleZ=footZ-.071-.112*fold,ankleY=footY+.211;
        double kneeZ=.52*ankleZ+.48*rootZ+end*((front?.036:.168)+.334*fold);
        double kneeY=.464*rootY+.536*ankleY+.177*fold;
        double hipZ=.683*rootZ+.317*kneeZ-(front?.049:-.118);
        double hipY=.69*rootY+.31*kneeY;
        // Hind stifle leads the hock. A folded carpus leads the
        // front cannon. The hard hoof stays flat throughout stance.
        beam(d,coat,.287,.322,rootX,rootY+.12,rootZ,rootX,hipY,hipZ);
        beam(d,coat,.214,.224,rootX,hipY,hipZ,rootX,kneeY,kneeZ);
        if(detail>0)oval(d,dark,rootX,kneeY,kneeZ,.108,.109,.109,6);
        beam(d,sock?SILK:dark,.134,.151,rootX,kneeY,kneeZ,rootX,ankleY,ankleZ);
        beam(d,sock?SNOWCAP:dark,.166,.166,rootX,ankleY,ankleZ,rootX,footY,footZ);
        d.push(rootX,footY,footZ).tip(1.024*fold*(front?.915:.482));
        d.box(0,0,.03,.182,.162,.232,STEEL);
        if(detail>0)d.box(0,-.077,.023,.194,.039,.239,ASH);
        d.pop();
    }
}
