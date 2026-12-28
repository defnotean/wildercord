package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.FeatherPass;
import dev.wildercord.world.sites.oathhold.FestivalStage;
import dev.wildercord.world.sites.oathhold.SunTroupe;
import org.joml.Vector3f;
import dev.wildercord.aura.world.FighterRig;
import java.util.Map;
import org.joml.Quaternionf;

/** Players keep one shoe down. The kicking side goes back on the
 * windup, follows the feather up, folds at the knee and plants again. */
final class FeatherPlayers {
    private FeatherPlayers(){}
    private static final int[] SASH={PEACOCK,VERMILION,INDIGO,MOSS,PLUM,FIRE,0xca1324,OXIDE,CLARET,PEACOCK,BLUE,MOSS};
    private static final int[] PIPING={HONEY,JADE,GOLD,SNOWCAP,SKY,SILK,GOLD,FIRE,CANDLE,GOLD,SILK,HONEY};
    static double bow(SunTroupe f,double t,double work){
        if(f.inside())return work*(.271+.665*SunTroupe.sit(t)+(f.side()==7?.31:-.13)-.144*SunTroupe.roar(t));
        if(f.kicker()){
            double a=FeatherPass.offset(f.side(),t);
            return work*(.093+.254*span(a,-16,-12,-6,-2)-.423*f.show(t)+.182*span(a,5,8,11,14));
        }
        return work*switch(f.role()){
            case MEND,QUILL,TALLY -> .118+.184*f.show(t);
            case UMP -> -.091+.154*f.show(t);
            case DRUM -> .037+.278*beat(t);
            default -> .122+.091*sin(t*.165+f.id());
        };
    }
    private static double beat(double t){
        double b=SunTroupe.beat(t);
        var a=FestivalStage.next(true,(long)floor(b-9));
        return span(b,a.time()-9,a.time()-.5,a.time()+1.3,a.time()+9);
    }
    static float lift(SunTroupe f,double t,double work,float base){
        if(f.inside())return (float)(base+work*SunTroupe.jump(t)*16);
        if(f.kicker())return (float)(base-.276*f.show(t)*work);
        return base;
    }
    static Quaternionf spine(LampHands p,SunTroupe f){
        double t=p.t(),k=f.show(t),turn=0,lean=.024*sin(t*.28+f.id());
        if(f.kicker()){
            int a=f.side(),leg=FeatherPass.foot(a,FeatherPass.step(a,t));
            turn=leg*(.421*k-.292*span(FeatherPass.offset(a,t),-13,-9,-4,-1));
            lean=leg*(.092+.222*k);
        }else if(f.inside()){
            turn=.167*sin(t*.131)+.147*SunTroupe.stride(t);
            lean=.142*sin(t*.162);
        }else turn=.119*sin(t*.122)+(f.side()%2==1?.164:-.164)*k;
        return new Quaternionf().rotationYXZ((float)(turn*p.work()),(float)(-.091-.527*p.bow()),
            (float)(lean*p.work()));
    }
    static double gaze(SunTroupe f,double t){
        if(f.kicker() || f.role()==SunTroupe.Role.UMP){
            var q=FeatherPass.at(t).position();
            return clamp((q.y-3.592)*.191,-.421,.45);
        }
        return f.inside()?.062-.148*SunTroupe.sit(t):
            f.role()==SunTroupe.Role.GONG?.111+.193*SunTroupe.jump(t):-.133-.124*f.show(t)+.277*f.call(t);
    }
    static Vector3f hand(LampHands p,SunTroupe f,int s,boolean lead){
        double t=p.t(),a=f.show(t)*p.work(),w=sin(t*.161+s),x=6.163,y=15.731,z=-2.46;
        switch(f.role()){
            case HEEL,TOE -> {
                int side=f.side();
                boolean carry=s==FeatherPass.foot(side,FeatherPass.step(side,t));
                x=8.862+(carry?2.139:4.172)*a;
                y=16.39+(carry?.241:6.86)*a+1.041*w;
                z=carry?-1.751+5.41*a:-5.923+2.431*a;
            }
            case EYES,TRAIN -> {
                x=6.989;y=(f.role()==SunTroupe.Role.TRAIN?22.481:24.177)+1.472*w;
                z=-4.716-.96*a;
            }
            case DRUM -> {
                double u=beat(t+(s>0?7:0));
                x=5.061+.732*w;
                y=20.04+2.664*w-4.041*u;
                z=-5.423-1.134*u;
            }
            case GONG -> {
                double u=beat(t);
                x=6.471-4.21*u;y=18.363+1.631*a;z=-6.17;
            }
            case QUILL,MEND -> {
                x=lead?3.429:3.008;
                y=lead?18.853+2.121*w:16.998+.489*w;
                z=lead?-6.323:-7.349;
            }
            case UMP -> {
                if(lead){x=6.152;y=16.934+8.813*a;z=-5.599;}
                else{x=3.62;y=17.442;z=-3.753;}
            }
            case TALLY -> {
                x=lead?2.991+.515*w:3.361;
                y=lead?17.994+a*w:16.671;
                z=lead?-5.964:-6.793;
            }
            case PEEL,BOWL -> {x=4.273;y=16.434+.573*a+.277*w;z=-7.423;}
        }
        return new Vector3f((float)(x*s),(float)(y+p.lift()),(float)z);
    }
    static boolean foot(Map<String,Quaternionf> pose,LampHands p,SunTroupe f,int s){
        if(p.portrait() || p.work()==0)return false;
        double t=p.t();
        if(f.kicker()){
            int side=f.side(),turn=FeatherPass.step(side,t);
            double q=FeatherPass.offset(side,t);
            double take=span(q,-13,-9,-5,-2),k=FeatherPass.kick(side,t);
            double fold=span(q,2,6,9,16);
            boolean active=FeatherPass.foot(side,turn)==s;
            double fall=active?k:0;
            double x=2.689*s*(1-fall)+fall*FeatherPass.pitch(side,turn);
            double y=active?1.631+(FeatherPass.footHeight(turn,side)-1.631)*k+3.521*take+3.012*fold:
                1.631+.373*max(0,sin(t*.416))*(1-k);
            double z=active?-FeatherPass.extension(side,turn)*k+3.614*take-2.486*fold:
                -.737+.443*sin(t*.273);
            FighterRig.plant(pose,p.lift(),s,(float)x,(float)y,(float)z,(float)(active?-23*k+28*fold:0));
            return true;
        }
        if(!f.inside())return false;
        double v=t*PI/12+(s>0?PI:0)+(f.side()==7?.493:0);
        double arc=SunTroupe.jump(t);
        double step=max(0,sin(v));
        FighterRig.plant(pose,p.lift(),s,(float)(s*(2.816+.553*arc)),
            (float)(1.716+arc*17.836+step*(2.183+arc*1.367)),(float)(cos(v)*3.501+arc*s*2.381),(float)(step*21));
        return true;
    }

    static void draw(FairPaint d,LampHands p,SunTroupe f,Vector3f a,Vector3f b,int s,int lod){
        int ink=SASH[f.side()],trim=PIPING[f.side()];
        double t=p.t();
        d.push(0,11.384+p.lift(),0).rotate(p.spine());
        d.box(0,.927,0,9.553,2.154,6.937,ink);
        for(int k:SIDE){
            beam(d,k==1?ink:trim,1.816,.588,k*3.92,10.731,-2.971,-k*2.77,2.027,-3.29);
            d.box(4.96*k,9.531,0,2.627,1.182,6.722,ink);
            d.box(5.104*k,9.145,-2.361,2.646,.711,2.271,trim);
        }
        d.push(-2.914*s,1.145,-3.202);
        d.box(0,0,0,2.853,2.395,1.642,trim);
        d.box(.165,.142,-.976,1.144,1.143,.45,STEEL);
        for(int j:SIDE){
            double u=.103*t+j*.913;
            d.push(j*.451,0,.347).lean(j*.232+.105*sin(u)).tip(.371+.254*p.speed());
            d.box(0,-2.746,0,1.164,5.369,.573,j<0?ink:trim);
            d.box(0,-5.361,0,1.323,.884,.751,GOLD);
            d.pop();
        }
        d.pop();
        if(f.kicker() || f.inside()){
            d.box(0,10.317,1.199,9.643,1.931,4.983,trim);
            d.push(1.414*s,9.831,3.754).tip(-.428+.121*cos(.217*t));
            for(int k:SIDE)shard(d,k==1?ink:trim,HONEY,0,0,0,
                k*(4.836+1.381*sin(t*.272+k)),-7.583,2.614,1.214,.425,lod==2);
            d.pop();
        }else if(f.role()==SunTroupe.Role.DRUM){
            beam(d,DARK,1.392,.841,-4.119,10.551,-2.434,2.659,.593,-5.127);
            d.push(.051,.331,-6.227).tip(.244);
            drum(d,3.701,lod);
            d.pop();
        }else{
            d.box(0,4.936,-3.077,7.326,6.984,.711,ink);
            d.box(0,-1.497,-3.851,7.63,4.004,.829,ink);
            d.box(0,-3.498,-3.844,7.814,.913,.861,trim);
            d.box(-1.732,4.997,-3.724,2.665,2.209,.402,trim);
        }
        d.pop();
        if(p.portrait())return;
        for(var point:new Vector3f[]{a,b}){
            d.push(point.x,point.y,point.z);
            d.box(0,.103,0,2.831,1.373,2.693,ink);
            d.box(0,.577,0,2.868,.468,2.713,trim);
            d.pop();
        }
        switch(f.role()){
            case HEEL,TOE,EYES,TRAIN -> {return;}
            case BOWL,PEEL -> {
                d.push((a.x+b.x)*.5,(a.y+b.y)*.5-.113,(a.z+b.z)*.5);
                turn(d,10,f.west()?MOSS:OXIDE,-1.541,2.681,-1.191,3.029,1.363,4.973);
                rim(d,1.214,4.859,.553,.163,trim,10);
                if(f.west()){
                    rim(d,1.563,4.302,.227,.17,RUSSET,10);
                    for(int j=0;j<4;j++)d.box(j*1.433-2.267,1.784,.453*sin(j),.446,.126,4.353,SILK);
                    rod(d,RIM,.227,2.184,1.681,-.363,4.496,6.716,1.151);
                    PackRack.steam(d,t,7.279);
                }else for(int j=-1;j<5;j++){
                    double x=j<0?0:2.383*sin(j*PI*.4),z=j<0?0:2.383*cos(j*PI*.4);
                    oval(d,FIRE,x,j<0?2.964:2.142,z,1.351,1.272,1.342,6);
                    d.box(x,j<0?4.248:3.334,z,.775,.501,.833,MOSS);
                }
                d.pop();
            }
            case DRUM -> {
                for(int j:SIDE){
                    var q=j==s?a:b;
                    double stroke=beat(t+(j>0?7:0))*p.work();
                    double x=q.x-1.793*j,y=q.y+4.463-8.157*stroke,z=q.z-1.125;
                    rod(d,BRASS,.563,q.x,q.y,q.z,x,y,z);
                    oval(d,CORAL,x,y,z,1.158,1.176,1.158,6);
                }
            }
            case GONG -> {
                for(var q:new Vector3f[]{a,b}){
                    int k=q.x>0?1:-1;
                    d.push(q.x,q.y,q.z-1.822).lean(k*PI/2);
                    turn(d,10,GOLD,-.371,.1,.281,1.516,1.486,2.041,1.766,4.033);
                    rim(d,1.788,3.988,.378,.273,HONEY,10);
                    d.pop();
                }
            }
            case UMP -> {
                d.push(a.x,a.y,a.z).lean(-.32*s);
                d.box(0,2.987,0,.548,9.481,.614,OXIDE);
                for(int j=0;j<5;j++)
                    d.box(s*(j+.67),6.973+.237*sin(t*.21+j),.472*sin(t*.147+j),1.24,3.503-j*.528,.622,j<3?GOLD:PEACOCK);
                d.pop();
            }
            case MEND -> {
                d.push(b.x,b.y,b.z).tip(-.72);
                rim(d,.857,3.018,1.367,.427,OXIDE,9);
                for(int i=-1;i<=1;i++)d.box(1.517*i,1.794,.063,1.129,.522,2.138,i==0?HONEY:i>0?MOSS:CORAL);
                d.pop();
                rod(d,COPPER,.384,a.x,a.y,a.z,b.x,b.y+2,b.z-.139);
            }
            case QUILL -> {
                d.push(b.x,b.y,b.z).tip(-.062);
                FeatherShow.bird(d,t,lod);
                d.pop();
                d.box(a.x,a.y+1.036,a.z,.528,4.781,.506,STEEL);
            }
            case TALLY -> {
                d.push(b.x,b.y,b.z).tip(.82);
                d.box(1.847*s,0,0,6.712,.842,7.253,OXIDE);
                d.box(1.847*s,.143,-.079,5.961,.746,6.451,SILK);
                for(int i=-1;i<=1;i++)d.box(s*1.847,.548,i*1.451,3.766,.091,.261,INDIGO);
                d.pop();
                d.box(a.x,a.y,a.z,.513,5.358,.486,GOLD);
            }
        }
    }
    static void drum(FairPaint d,double r,int lod){
        int n=lod==0?8:12;
        d.push(0,0,0).scale(r);
        turn(d,n,CLARET,-.79,.787,0,1,.79,.787);
        for(int s:SIDE)rim(d,.741*s,.942,.169,.035,HONEY,n);
        rim(d,.864,.841,.043,.031,SILK,n);
        if(lod>0)for(int i=0;i<8;i++){
            double a=PI*i/4;
            rod(d,DARK,.071,.82*cos(a),.676,.82*sin(a),.82*cos(a+.393),-.689,.82*sin(a+.393));
        }
        d.pop();
    }
}
