package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.LanceClock;
import dev.wildercord.world.sites.oathhold.LionShield;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.Trapper.*;
import net.minecraft.world.phys.Vec3;

/** A moving quintain instead of a painted target. The rider's
 * elbow, the leather point, the woodwork and the spectator share
 * the rail clock. Only the visitor who called a pass can score. */
final class Quintain {
    private Quintain(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var l=mc.level;
        if(abs(eye.pos.x-home.getX()-LanceClock.X)>77 || abs(eye.pos.z-home.getZ())>102)return;
        var m=LionShield.match(mc.player);
        int book=LionShield.book(mc.player);
        double t=l.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(int s:SIDE){
            int sample=s<0?1:4;
            var start=LanceClock.start(sample).offset(home);
            var pos=Vec3.atLowerCornerOf(home).add(LanceClock.centre(s));
            double dist=pos.add(0,4,0).distanceToSqr(eye.pos);
            if(dist>62*62 || !eye.cullFrustum.isVisible(new AABB(pos.x-14,pos.y+1,pos.z-5,pos.x+14,pos.y+11,pos.z+6)))continue;
            if(!l.getChunkSource().hasChunk(start.getX()>>4,start.getZ()>>4) ||
                !l.getBlockState(start).is(Blocks.CHISELED_POLISHED_BLACKSTONE))continue;
            boolean playing=m!=null && home.equals(m.town()) && LanceClock.side(m.lane())==s;
            int n=playing?m.lane():sample;
            long next=LanceClock.next(n,(long)t-55-LanceClock.period(s)/2);
            double dt=t-(playing?m.at():next);
            int state=playing?m.state():-1;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(pos.x-eye.pos.x,pos.y-eye.pos.y,pos.z-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(s<0?PI:0);
                show(d,n,t,dt,state,book,dist<21*21?2:dist<37*37?1:0);
                d.pop();
            });
            if(playing && state<=LionShield.SET && dt> -22 && dt< -3){
                c.submitNodeCollector().order(2).submitCustomGeometry(stack,RenderTypes.entityTranslucent(mat),(pose,ink)->{
                    var d=new FairPaint(pose,ink,true);
                    d.push(0,0,0).yaw(s<0?PI:0);
                    intent(d,n,t,dt);
                    d.pop();
                });
            }
            stack.popPose();
        }
    }
    // One impression of the actual arrival. The rider comes into it,
    // even if the visitor keeps looking straight at the lion.
    static void intent(FairPaint d,int n,double t,double dt){
        double wake=span(dt,-22,-18,-9,-3);
        if(wake<=0)return;
        int opacity=(int)round(43*wake);
        if(opacity<1)return;
        glow(d);d.preserveFaces();
        d.silhouette((opacity<<24)|(n<3?0xffca68:0x55f4fa));
        cavalcade(d,n,t-dt,0,false,0);
        d.silhouette(0);
    }
    static void show(FairPaint d,int n,double t,double dt,int status,int book,int k){
        glow(d);d.preserveFaces();
        int s=LanceClock.side(n),gem=crest(s),base=cloth(s);
        boolean watch=status==LionShield.OPEN || status==LionShield.SET;
        boolean catchIt=status==LionShield.WON;
        boolean ring=dt>=-LanceClock.LOCK && dt<6 && (status!=LionShield.MISS);
        double turn=t*PI*2/LanceClock.period(s);
        d.push(0,6.16,-2.413);
        halo(d,2.026,.197,k==0?12:28);
        if(k!=0)halo(d,2.359,.065,32);
        d.push(0,0,.196).scale(1.513+.162*span(dt,-LanceClock.LOCK-1,-LanceClock.LOCK+2,3,12));
        lion(d,s,t,ring || catchIt,k);
        d.pop();
        for(int dir:SIDE){
            d.push(4.468*dir,-.206,0);
            rod(d,HONEY,.116,-.931,.916,0,.931,.916,0);
            for(int j=0;j<4;j++){
                double u=j*.337;
                d.box(0,-u,.054*u,1.406,.437,.141,base);
                if(k>0)for(int e:SIDE)d.box(.59*e,-u,.116+u*.054,.063,.424,.038,GOLD);
            }
            d.push(0,-.36,.236).scale(.582);
            badge(d,s,dir,k);
            d.pop();d.pop();
        }
        for(int i=0;i<7;i++){
            boolean marked=i<6?LionShield.done(book,i):LionShield.asked(book);
            d.push(0,0,0).lean((i-3)*PI/5.781);
            shard(d,marked?JADE:INK,marked?LIGHT:BRASS,0,1.728,.208,0,2.526,.172,.491,.229,k>0);
            if(marked)glint(d,0,2.174,.353,.15+.061*sin(i+turn),LIGHT);
            d.pop();
        }
        d.pop();
        for(int i=s<0?0:3;i<(s<0?3:6);i++){
            int x=LanceClock.station(i);
            boolean active=i==n && (watch || catchIt),lit=active && ring;
            d.push(x,2.443,3.566).scale(lit?.61:.487);
            lion(d,s,t,lit || LionShield.done(book,i),k>1?1:0);
            d.pop();
            d.push(x,2.023,4);
            turn(d,12,lit?LIGHT:active?JADE:GOLD,0,.468,.027,.479,.034,.387,.001,.371);
            d.push(0,.031,0).tip(-PI*.5).scale(.346);
            lion(d,s,t,active,0);
            d.pop();d.pop();
            if(active && k>0){
                for(int dir:SIDE){
                    if(i>=3 && LanceClock.direction(i)!=0 && dir!=LanceClock.direction(i))continue;
                    if(i>=3 && ring){
                        double a=abs(sin(t*.288));
                        d.push(x+dir*(1.012+.24*a),2.041,4).scale(dir,1,1);
                        for(int j=0;j<2;j++)for(int h:SIDE)
                            rod(d,j==0?JADE:LIGHT,.086,j*.469-.546,0,h*.261,j*.469-.209,0,0);
                        d.pop();
                    }
                    double p=ring?1:.5+.5*sin(.174*t);
                    shard(d,lit?LIGHT:gem,BRASS,x+.731*dir,2.068,3.559,x+.731*dir,2.51+.691*p,3.564,.126,.137,k==2);
                }
            }
        }
        cavalcade(d,n,t,dt,catchIt,k);
        if(dt>=0 && dt<18 && status>=LionShield.MISS){
            double p=dt/18;
            int x=LanceClock.station(n);
            for(int i=0;i<16;i++){
                double u=i*2.399;
                double r=.24+p*(.716+(i%4)*.28);
                d.push(x+r*cos(u),3.177+r*sin(u)+p*1.063-1.84*p*p,4.021+.39*sin(2*u)*p).lean(u+5*p);
                d.box(0,0,0,.057,.31*(1-p),.061,catchIt?(i%2==0?LIGHT:gem):COPPER);
                d.pop();
            }
        }
    }
    private static void cavalcade(FairPaint d,int n,double t,double dt,boolean won,int k){
        int s=LanceClock.side(n);
        var h=LanceClock.ride(s,t);
        var a=LanceClock.thrust(n,t,dt);
        double wake=won && s<0?span(dt,0,4,7,16):0;
        int c=cloth(s),trim=crest(s);
        d.push(h.x(),2,h.z()).yaw(h.yaw());
        d.push(0,0,0).scale(1.129);
        RelayHorse.team(d,s<0?0:2,c,t,h.steps(),h.pace(),LanceClock.stride(),k,s);
        d.pop();
        double beat=h.steps()*PI*2;
        if(k>0){
            for(int dir:SIDE){
                double puff=.5+.5*cos(.5*beat+dir*PI*.5);
                for(int j=0;j<4;j++){
                    double q=h.steps()+.25*j;
                    q-=floor(q);
                    double v=.147*(1-q);
                    d.box(dir*(.252+.221*q),.051+.23*sin(q*PI)*puff,-.449-q*1.366,v,.078,v,j%2==0?SILK:COPPER);
                }
            }
        }
        d.push(0,h.height()-2,0);
        knight(d,s,t,h,a,wake,k);
        d.pop();d.pop();
        Vec3 grip=a.wrist(),tip=a.tip();
        // A successful guard knocks the point back after contact.
        if(wake>0)tip=grip.add(tip.add(-.551*wake,.811*wake,-.417*wake)
            .subtract(grip).normalize().scale(grip.distanceTo(tip)));
        Vec3 heel=grip.lerp(tip,-.271);
        beam(d,INK,.109,.102,heel.x,heel.y,heel.z,tip.x,tip.y,tip.z);
        Vec3 shaft=tip.subtract(grip);
        d.push(grip.x,grip.y,grip.z).yaw(atan2(shaft.x,shaft.z)).tip(-atan2(shaft.y,shaft.horizontalDistance()));
        double len=shaft.length();
        d.push(0,0,0).tip(PI*.5);
        turn(d,7,BRASS,-.217,.081,.121,.066,.342,.233,.399,.204,.406,.143);
        turn(d,7,trim,.39,.113,.454,.129,.514,.103);
        int bands=k==0?6:12;
        for(int j=0;j<bands;j++){
            double z=.477+(len-.744)*j/bands;
            turn(d,6,j%2==0?c:LIGHT,z,.108-j*.0029,z+(len-.744)/bands,.103-j*.0029);
        }
        turn(d,8,GOLD,len-.384,.079,len-.327,.129,len-.219,.129,len-.183,.081);
        turn(d,8,OXIDE,len-.199,.108,len-.051,.151,len,.119,len,0);
        d.pop();
        if(k>=1){
            d.push(0,0,len-.48);
            for(int j=0;j<3;j++){
                double dy=.174*j-.24;
                plume(d,j==1?trim:c,GOLD,0,0,0,.124*sin(beat-j),dy+.065*cos(.49*t+j),-.741-.082*j,.171,.273,k==2);
            }
            d.pop();
        }
        d.pop();
    }
    private static void knight(FairPaint d,int s,double t,LanceClock.Rider h,LanceClock.Lance a,double wake,int k){
        double beat=h.steps()*2*PI,dip=a.drop();
        double reach=.303*dip-.226*wake;
        int cloth=cloth(s),edge=crest(s),plate=s<0?SLATE:0x6478a9;
        double seat=.587+.039*sin(beat);
        // Padded seat, angled thigh, greave, stirrup.
        for(int dir:SIDE){
            beam(d,plate,.282,.311,.186*dir,seat+.044,-.23,.591*dir,.219,.217);
            beam(d,STEEL,.212,.244,.591*dir,.214,.22,.61*dir,-.337,-.101);
            d.box(.61*dir,-.343,-.061,.226,.159,.371,INK);
            d.box(.61*dir,-.428,-.093,.311,.061,.235,GOLD);
            oval(d,edge,.606*dir,.219,.215,.123,.146,.144,6);
        }
        d.push(0,seat,-.217).tip(.094+reach).yaw(-.196-.243*dip);
        turn(d,8,cloth,0,.32,.161,.286,.355,.331);
        turn(d,8,plate,.081,.277,.255,.299,.528,.376,.671,.329,.709,.224);
        turn(d,8,GOLD,.137,.312,.205,.316);
        d.box(0,.445,.346,.184,.429,.079,edge);
        // The short cape streams past the saddle, off the back.
        for(int i=-2;i<=2;i++){
            double u=i*.125;
            bend(d,abs(i)==2?edge:cloth,.151,u,.652,-.243,1.3*u,.464,-.74,
                1.6*u+.067*sin(t*.19+i),.314+.081*cos(beat+i),-1.201,
                1.8*u+.128*sin(beat+i*.4),.095+.178*sin(t*.214+i),-1.651-.08*cos(i));
        }
        d.push(0,.729,0).tip(-.079-.174*dip).yaw(-.29-.162*dip);
        if(s<0){
            d.box(0,.231,0,.536,.551,.527,INK);
            d.box(0,.126,.035,.577,.293,.589,plate);
            d.box(0,.438,.011,.582,.183,.554,plate);
            d.box(0,.356,.274,.602,.076,.145,GOLD);
            d.box(0,.266,.346,.059,.487,.067,edge);
            for(int j=-2;j<=2;j++)if(j!=0)d.box(j*.097,.143,.338,.037,.163,.053,INK);
        }else{
            turn(d,9,plate,0,.222,.136,.33,.425,.316,.618,.088,.663,0);
            turn(d,9,PEACOCK,.303,.299,.329,.405,.389,.361);
            turn(d,9,GOLD,.312,.406,.363,.408);
            shard(d,GOLD,LIGHT,0,.263,.262,0,.026,.609,.254,.11,k>0);
            for(int dir:SIDE)shard(d,SKY,LIGHT,.242*dir,.309,.084,.481*dir,.656,-.307,.225,.114,k>0);
        }
        for(int dir:SIDE){
            d.box(dir*.131,.291,.288,.177,.077,.064,INK);
            d.box(dir*.135,.296,.321,.089,.038,.023,edge);
        }
        for(int i=0;i<4;i++){
            double q=sin(beat+i*.381);
            plume(d,i==3?edge:i==2?seam(s):cloth,GOLD,0,.485,.004,
                .056*i+.061*q,1.18-i*.116+q*.071,-.627-.189*i,.308,.429,k==2);
        }
        d.pop();d.pop();
        double gripX=-.589-.126*dip;
        double gripZ=(a.wrist().x-h.x())*sin(h.yaw())+(a.wrist().z-h.z())*cos(h.yaw());
        double gripY=a.wrist().y-h.height();
        double y=seat+.542;
        for(int dir:SIDE){
            double x=.381*dir,z=-.098+reach;
            double wrist=dir<0?gripX:.457;
            double forward=dir<0?gripZ:.482;
            double lift=dir<0?gripY:.928;
            double elbow=dir<0?-.282+gripZ*.341:-.102;
            beam(d,plate,.222,.257,x,y,z,.578*dir,y-.339,elbow);
            oval(d,plate,x,y,z,.236,.218,.244,7);
            beam(d,GOLD,.229,.196,.578*dir,y-.339,elbow,wrist,lift,forward);
            d.box(wrist,lift,forward,.186,.196,.236,INK);
            if(dir>0){
                d.push(wrist+.137,lift+.099,forward-.126).yaw(1.207).scale(.499);
                lion(d,s,t,dip>.361,k);
                d.pop();
            }
        }
    }
    private static void badge(FairPaint d,int s,int side,int k){
        for(int v:SIDE){
            blade(d,s,v,side,k);
        }
    }
    private static void blade(FairPaint d,int s,int v,int side,int k){
        d.push(0,0,v*.034).lean(v*.714);
        shard(d,s<0?SILK:JADE,HONEY,0,-.478,0,0,.91,0,.276,.054,k>=1);
        d.box(0,-.41,0,.851,.127,.093,COPPER);
        d.box(0,-.679,0,.14,.611,.087,GOLD);
        d.pop();
    }
}
