package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.QuayAngler;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.world.sites.oathhold.QuayAngler.*;
import static java.lang.Math.*;

/** The pose, bamboo and line share an actual wrist. One sub-tick clock
 * drives the release, landing, bite and return. A slip leaves the bare
 * hook swinging. The other hand follows the reel or lifts the pan. */
record SilkLine(double t,int fish,int kind) {
    static final int CASTING=1, COOK=2, EATING=3;
    static int cue(long line,double time){
        if(line==0)return 0;
        if((line&(1L<<60))!=0)return encode(EATING,0,time-(line&~(1L<<60)));
        if((line&(1L<<59))!=0)return encode(COOK,0,time-(line&~(1L<<59)));
        return encode(CASTING,QuayAngler.fish(line),time-QuayAngler.start(line));
    }
    private static int encode(int what,int fish,double t){
        return (what<<24)|(fish<<20)|(int)(clamp(t,0.,1000.)*512);
    }
    static boolean busy(LampHands h){return h.settlement()>=1<<24;}
    static SilkLine pose(LampHands h){
        int v=h.settlement();
        return new SilkLine((v&0xfffff)/512.,v>>20&3,v>>24);
    }
    double ramp(double a,double b){double v=clamp((t-a)/(b-a),0.,1.);return v*v*(3-2*v);}
    double pull(){return fish==0?0:ramp(BITE-3,BITE+4)*(1-ramp(BITE+13,LAND));}
    double wind(){return ramp(2,17)*(1-ramp(17,THROW+3));}
    double lift(){return ramp(fish!=0?BITE+7:134,LAND-1)*(1-ramp(LAND+4,CAST));}
    double flick(){return ramp(15,THROW+2)*(1-ramp(THROW+3,WET));}
    double stir(){return sin(t*.153);}
    Quaternionf torso(){
        if(kind==COOK)return new Quaternionf().rotationYXZ((float)(-.137+.083*stir()),-.307F,-.028F);
        if(kind==EATING)return new Quaternionf().rotationYXZ(.084F,-.163F,.077F);
        return new Quaternionf().rotationYXZ((float)(-.108-.482*wind()+.414*flick()-.25*lift()),
            (float)(-.108+.286*wind()-.243*flick()-.099*pull()+.27*lift()),(float)(-.107+.076*wind()));
    }
    Vector3f hand(LampHands h,int side){
        boolean grip=side>0;
        double y=h.lift();
        if(kind==COOK)return new Vector3f(grip?4.11F:-3.445F,(float)(y+(grip?14.82:16.54+.988*stir())),
            (float)(grip?-8.21:-7.67-1.241*cos(t*.153)));
        if(kind==EATING){
            double up=grip?.5+.5*cos(t*.236):0;
            return new Vector3f((float)(side*(3.228-1.54*up)),(float)(y+17.43+6.59*up),-5.475F);
        }
        double draw=wind()*6.39+lift()*3.13-flick()*1.033;
        double reel=ramp(BITE+9,132)*(1-ramp(LAND,LAND+19));
        if(grip)return new Vector3f((float)(4.02+.856*wind()-.851*flick()),
            (float)(y+17.599+draw-.611*pull()),(float)(-6.681+6.774*wind()+1.042*lift()));
        return new Vector3f((float)(-.887+1.52*wind()),(float)(y+17.06+.456*draw+.918*reel*sin(t*.786)),
            (float)(-5.943+1.603*wind()+reel*.864*cos(t*.786)));
    }

    void draw(FairPaint d,LampHands h,Vector3f free,Vector3f grip,int detail){
        if(kind!=CASTING){
            d.push(grip.x,grip.y,grip.z);
            if(kind==COOK){
                rod(d,0x793227,.758,0,0,1.145,-2.286,-2.363,-6.81);
                d.push(-3.24,-2.482,-9.31).lean(.088*stir());
                oval(d,0x332338,0,0,0,4.87,.784,4.17,10);
                oval(d,0xd08b46,0,.47,0,4.084,.415,3.677,10);
                d.box(-.571,1.051,-.571,4.88,.69,1.837,0xf1c069);
                for(int i=0;i<3;i++)d.box(-2+i*1.262,1.415,-.576,.402,.342,1.736,0x99501c);
                d.pop();
                rod(d,0xe89965,.397,free.x-grip.x,free.y-grip.y,free.z-grip.z,-3.976+1.5*stir(),1,-9.855);
            }else {
                d.box(-.417,.234,-.437,3.415,1.397,1.516,0x9c4219);
                d.box(-.417,.648,-.556,3.418,.641,1.572,0xffda76);
                d.box(-1.527,.932,-.568,1.796,.33,.936,0xf2ad51);
            }
            d.pop();return;
        }
        double x=grip.x,y=grip.y,z=grip.z;
        double pitch=.472+1.571*wind()-.588*flick()+.672*lift()-.237*pull();
        double spring=(t>THROW?sin((t-THROW)*.69)*exp(-.168*(t-THROW))*.26:0);
        double bend=.062+.448*pull()+.21*flick()+.185*lift()+spring;
        rod(d,0x512334,1.399,x,y-2.237,z+3.415,x,y,z);
        // Turned grip, brass seat, two red silk wraps.
        for(int i=0;i<4;i++)d.box(x,y-.429-i*.486,z+.626+i*.714,1.423,.46,1.138,i%2==1?0xe88643:0x8a2045);
        d.box(x-1.791,y-.514,z+.393,2.813,.656,.623,0xb26637);
        oval(d,0x432737,x-2.929,y-.389,z+.571,1.112,1.33,1.247,8);
        oval(d,0xe4b454,x-3.58,y-.389,z+.571,.49,1.145,1.061,9);
        rod(d,0xebb560,.369,x-3.74,y-.389,z+.571,free.x,free.y,free.z);
        for(int i=0;i<7;i++){
            double a=pitch-bend*i/6.;
            double xx=x+(.31+.81*wind()-.116*pull())*(1-.078*i);
            double yy=y+4.331*sin(a),zz=z-4.331*cos(a);
            rod(d,(i&1)==0?0xaa5329:0xdb943e,1.071-i*.109,x,y,z,xx,yy,zz);
            rod(d,i%2==0?0x812138:0xffd766,1.117-i*.096,x,y,z,x+(xx-x)*.215,y+(yy-y)*.215,z+(zz-z)*.215);
            x=xx;y=yy;z=zz;
        }
        if(detail==0)return;
        double reached=ramp(THROW,WET),back=ramp(fish==0?135:BITE+12,LAND);
        double run=reached*(1-back);
        double px=x*(1-run);
        double py=(y-(5.08+back*6.267))*(1-run)+
            (-.909+.527*sin(t*.193)-2.26*pull())*run+54*reached*(1-reached)+14*back*(1-back);
        double pz=z*(1-run)-run*6*16/(h.size()*1.041);
        double slack=1.08+(3.127+1.813*sin(t*.146))*run-1.627*pull();
        double a=x,b=y,c=z;
        for(int i=1;i<=9;i++){
            double f=i/9.,xx=x+(px-x)*f,yy=y+(py-y)*f-4*slack*f*(1-f),zz=z+(pz-z)*f;
            rod(d,0xdbc4a2,.161,a,b,c,xx,yy,zz);a=xx;b=yy;c=zz;
        }
        d.push(px,py,pz).lean(.113*sin(.216*t));
        d.box(0,-.21,0,1.67,2.306,1.688,0xee3335);
        d.box(0,.283,0,1.74,.676,1.752,0xffe2a7);
        d.box(0,1.203,0,.418,1.241,.414,0x613338);
        if(fish!=0 && t>=BITE+17 && t<LAND+4){
            int skin=fish==1?0xc4a367:0xdd5b41;
            d.push(.219,-3.51,-.223).lean(.546*sin(t*.85)).yaw(t*.102);
            oval(d,skin,0,0,0,1.467,2.667,.785,7);
            d.box(.895,.087,.013,.818,3.617,1.148,0xf6dfab);
            d.box(-.468,1.727,.61,.492,.494,.615,0x1b2133);
            d.box(0,-2.549,0,3.38,1.829,.618,skin);
            d.pop();
        }
        d.pop();
    }
}
