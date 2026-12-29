package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.WardFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Ward work. A stitch carries the slack of the thread, a reed pen
 * follows the line on a note, cut leaves go into a stoppered jar.
 * Their props and fingers use the same origins even in mid stride. */
final class WardHands {
    private WardHands(){}
    private static final int MOSS=0x369042,SHOOT=0xb0dd39,THYME=0x7565c2,WINE=0x9e1844;
    private static final int[] BOTH={-1,1};

    static Vector3f hand(WardFolk f,double t,int s,boolean lead,double w,double lift,double breath){
        double x=3.87,y=17.98,z=-5.66;
        double angle=t*.241+f.id(),tap=w*sin(angle),draw=w*(.5-.5*cos(angle));
        switch(f.job()){
            case STITCH->{
                x=lead?3.011+draw*3.317:3.02;
                y=lead?17.94+draw*4.818:17.741;
                z=lead?-6.11+.721*tap:-5.963;
            }
            case READ->{x=4.316;y+=1.19*w+tap*.497*s;z=-6.36;}
            case LETTER->{
                x=lead?3.36+.659*tap:3.64;
                y=lead?20.016+.758*draw:17.52;
                z=lead?-6.744:-5.947;
            }
            case TEA->{
                x=lead?3.112-1.497*w:4.222;
                y=lead?17.387+w*5.126+.255*tap:16.628+.994*w;
                z=lead?-5.776:-5.889;
            }
            case HERB,REMEDY,STEW->{
                x=lead?2.714+1.121*draw:3.446;
                y=lead?19.954+tap*(f.job()==WardFolk.Job.REMEDY?1.246:1.928):17.152+.37*w;
                z=lead?-6.21+.784*draw:-5.883;
            }
            case MEASURE->{x=4.128+1.97*draw;y+=s*(1.284+.819*tap);z=-6.032;}
            case GUIDE,NIGHT->{
                x=lead?5.704+1.287*w:3.761;
                y=lead?16.82+3.541*w+.452*tap:17.042;
                z=lead?-4.806:-6.03;
            }
            case MOP->{
                x=lead?3.74+1.24*tap:3.286;
                y=lead?21.54+1.07*tap:15.624+.78*w;
                z=lead?-4.31:-6.02+.341*tap;
            }
        }
        return new Vector3f((float)(x*s),(float)(y+lift+.147*breath),(float)z);
    }

    static void draw(FairPaint d,WardFolk f,Vector3f h,Vector3f b,Vector3f m,
                     double time,int side,int detail,double w,double lift,int cake){
        int dye=f.colour(),dark=tone(dye,126);
        boolean close=detail>1;
        double phase=time*.241+f.id();
        d.push(0,lift,0);
        if(f.resident()){
            int shoulder=f.id()%2==0?side:-side;
            d.push(4.904*shoulder,21.707,0).lean(-shoulder*.129);
            d.box(0,0,0,3.839,1.73,6.252,SILK);
            d.box(0,.133,0,4.03,.768,6.416,dye);
            d.box(0,-1.16,-3.068,1.528,1.732,.711,WINE);
            d.box(0,-1.047,-3.519,.868,.942,.271,GOLD);
            if(detail>0)for(int s:BOTH)d.box(s*1.424,.071,-3.19,.193,1.108,.184,OXIDE);
            d.pop();
        }else{
            // Herb green or plum facings and the four-corner stitch.
            for(int s:BOTH){
                beam(d,dark,1.007,.645,s*3.511,21.975,-2.33,s*2.025,16.224,-2.853);
                d.box(3.787*s,21.893,-2.763,1.87,.795,1.424,dye);
            }
            d.box(0,13.295,-2.817,7.067,5.131,.47,dark);
            d.box(0,13.097,-3.128,6.547,4.303,.28,dye);
            d.push(0,13.266,-3.378).lean(PI*.25);
            d.box(0,0,0,2.587,2.587,.211,SILK);
            d.box(0,0,-.17,1.873,1.854,.212,dark);
            d.box(0,0,-.323,.676,.679,.169,GOLD);
            d.pop();
        }
        d.pop();
        if(cake!=0){IdaCake.serve(d,cake,h,b,m,side,detail);return;}
        switch(f.job()){
            case STITCH->{
                d.push(b.x+side*1.821,b.y,b.z).lean(-side*.217);
                d.box(0,0,0,5.66,4.783,.599,dark);
                d.box(0,0,-.273,5.15,4.254,.396,dye);
                for(int s:BOTH){
                    d.box(1.452*s,0,-.53,.842,3.81,.154,SILK);
                    d.box(0,1.453*s,-.527,4.26,.738,.163,SILK);
                }
                d.push(0,0,-.663).lean(PI*.25);
                d.box(0,0,0,1.612,1.627,.156,WINE);
                d.box(0,0,-.106,.637,.637,.131,GOLD);
                d.pop();d.pop();
                double u=h.x-side*2.732,y=h.y-.655,z=h.z-.47;
                rod(d,STEEL,.188,u,y,z,h.x+.688*side,h.y+.231,h.z);
                double slack=max(0,4.674-hypot(u-b.x-3*side,y-b.y))*.363;
                bend(d,SILK,.118,u,y,z,(u+b.x+side*3)*.5,(y+b.y)*.5-slack,-7.327,b.x+side*3,b.y,b.z-.436);
            }
            case READ->{
                double a=atan2(side*(h.y-b.y),abs(h.x-b.x));
                d.push(m.x,m.y,m.z).lean(a).tip(-.64);
                for(int s:BOTH){
                    d.push(0,0,0).yaw(s*.319);
                    d.box(s*2.336,0,-.641,4.68,5.65,.346,dark);
                    d.box(s*2.169,0,-.245,4.381,5.17,.469,SILK);
                    d.box(s*2.16,.098,.046,3.847,4.631,.172,SNOWCAP);
                    if(close)for(int j=-2;j<=2;j++)d.box(s*2.115,j*.743,.193,j==2?1.794:2.959,.213,.126,j==2?WINE:OXIDE);
                    d.box(s*2.272,0,-.861,3.591,.53,.211,GOLD);
                    d.pop();
                }
                d.box(0,0,-.763,.821,5.971,.642,dye);
                d.box(.771,-2.379,-.987,.387,2.14,.29,CORAL);
                d.pop();
            }
            case LETTER->{
                double x=b.x+side*2.746;
                d.push(x,b.y+.423,b.z).tip(-1.151);
                d.box(0,0,0,5.9,5.67,.116,SILK);
                for(int j=0;j<4;j++)d.box(-.429,j*.759-.662,.111,3.73,.191,.09,DARK);
                d.box(2.141,-1.701,.116,.911,.916,.114,WINE);
                for(int s:BOTH)rod(d,SNOWCAP,.583,-3,2.741*s,0,3,2.741*s,0);
                d.pop();
                rod(d,OXIDE,.177,x+side*(1.117+.942*sin(phase)),b.y+.687,b.z-.198,h.x,h.y,h.z);
                plume(d,dye,GOLD,h.x,h.y,h.z,h.x+side*1.979,h.y+4.659,h.z+.492,1.573,.414,close);
            }
            case TEA->{
                d.push(h.x-1.17*side,h.y+.57,h.z-.761).tip(.381*w);
                cup(d,dye);
                if(close)for(int i=0;i<3;i++){
                    double rise=(time+i*14)%42/42.;
                    d.box(sin(phase*.54+i)*.71,1.38+2.741*rise,-1.309,.283,.412,.253,SILK);
                }
                d.pop();
                d.push(b.x+.762*side,b.y+.184,b.z);
                turn(d,9,SILK,-.316,.01,-.16,1.754,.471,2.031,.196,.02);
                rim(d,.41,1.96,.227,.138,dark,9);
                d.pop();
            }
            case HERB,REMEDY,STEW->{
                boolean plant=f.job()==WardFolk.Job.HERB,broth=f.job()==WardFolk.Job.STEW;
                double x=b.x+1.67*side,y=b.y+.416,z=b.z-.304;
                d.push(x,y,z);
                if(plant){
                    turn(d,8,0x2f8191,-1.483,.01,-1.41,1.56,.434,1.62,1.317,.871);
                    rim(d,1.248,1.071,.437,.237,GOLD,8);
                    for(int s:BOTH)plume(d,MOSS,SHOOT,.15*s,1.091,0,s*2.203,3.552,-.727,1.371,.531,close);
                }else{
                    turn(d,10,broth?dark:0x8e776c,-1.132,.012,-.821,1.471,.46,2.396,1.01,2.35,.75,.01);
                    rim(d,.978,2.29,.415,.237,GOLD,10);
                    turn(d,8,broth?COPPER:MOSS,.957,2.04,.961,.021);
                    if(close)for(int i=0;i<5;i++)d.box(1.239*sin(i*1.256),1.014,1.239*cos(i*1.256),.601,.228,.352,i%2==0?SHOOT:SILK);
                }
                d.pop();
                double xx=x+.71*cos(phase),yy=y+.98+(plant?1.51:0)+.376*w*sin(phase),zz=z+.644*sin(phase);
                double dx=h.x-xx,dy=h.y-yy,dz=h.z-zz;
                if(plant){
                    rod(d,MOSS,.164,xx,yy,zz,h.x,h.y,h.z);
                    plume(d,SHOOT,MOSS,h.x,h.y,h.z,h.x+1.631*side,h.y+2.736,h.z,1.308,.623,close);
                    oval(d,THYME,h.x+1.673*side,h.y+2.597,h.z,.735,1.012,.728,6);
                }else{
                    rod(d,broth?OXIDE:SILK,broth?.356:.669,xx,yy,zz,xx+dx*1.26,yy+dy*1.26,zz+dz*1.26);
                    oval(d,broth?DARK:SILK,xx,yy,zz,.831,.467,.763,6);
                }
            }
            case MEASURE->{
                beam(d,dye,.414,2.588,b.x,b.y,b.z,h.x,h.y,h.z);
                for(int i=0;i<=8;i++){
                    double p=i*.125;
                    double x=b.x+(h.x-b.x)*p,y=b.y+(h.y-b.y)*p;
                    d.box(x,y-.736,-6.336,.214,i%2==0?1.03:.646,.203,i%2==0?SILK:DARK);
                }
                beam(d,GOLD,.319,.713,b.x,b.y,b.z-.243,h.x,h.y,h.z-.243);
                d.box(b.x,b.y-2.074,b.z,2.711,4.451,.322,dark);
                d.box(b.x,b.y-3.643,b.z-.179,2.774,.459,.221,GOLD);
            }
            case GUIDE,NIGHT->{
                double x=h.x,y=h.y-3.469,z=h.z;
                d.push(x,y,z).lean(sin(time*.197+f.id())*.109);
                turn(d,8,dye,-1.72,.016,-1.337,1.411,.58,1.437,1.418,.621);
                turn(d,8,CANDLE,-.883,1.473,.772,1.491);
                for(int s:BOTH){
                    rim(d,1.316*s,1.301,.279,.263,GOLD,8);
                    rod(d,OXIDE,.197,1.11*s,1.37,0,0,3.613,0);
                }
                if(close)for(int j=0;j<5;j++){
                    double a=PI*2*j/5;
                    rod(d,dark,.166,1.524*sin(a),-1.326,1.524*cos(a),1.526*sin(a),1.221,1.526*cos(a));
                }
                d.box(0,-2.17,0,.712,1.451,.696,CORAL);
                d.pop();
                d.push(b.x+side*.726,b.y,b.z).lean(.886*side);
                turn(d,7,SILK,-2.996,.046,-2.951,.922,2.971,.921,3,.032);
                rim(d,0,.932,.749,.164,WINE,7);
                d.pop();
            }
            case MOP->{
                double dx=b.x-h.x,dy=b.y-h.y,dz=b.z-h.z;
                // Both hands lie on the shaft. Project the lower
                // section to the street even when the porter bends.
                double k=(2.251-h.y)/dy,x=h.x+k*dx,z=h.z+k*dz;
                rod(d,OXIDE,.524,x,2.251,z,h.x-.87*dx,h.y-.87*dy,h.z-.87*dz);
                d.push(x,1.47,z);
                d.box(0,.68,0,5.13,1.082,2.474,RUSSET);
                d.box(0,-.17,0,5.697,1.111,2.891,dark);
                for(int i=-2;i<=2;i++)d.box(1.17*i,-.856,0,.945,1.097,3.147,i%2==0?SILK:COPPER);
                d.pop();
            }
        }
    }
    private static void cup(FairPaint d,int ink){
        turn(d,9,SILK,-1.135,.022,-.993,.816,.221,1.257,1.187,1.323);
        rim(d,.061,1.212,.446,.181,ink,9);
        rim(d,1.12,1.29,.213,.145,GOLD,9);
        turn(d,9,OXIDE,1.101,1.181,1.102,.034);
    }
}
