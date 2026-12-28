package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Playbill;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.world.sites.oathhold.CoachRoad.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.LODESTONE;

/** Draw the near part of the timetable. Passengers have a real seat.
 * Empty coaches use the same axles and clock without loading chunks. */
final class CopperLine {
    private CopperLine(){}
    private static final int[] PAINT={0xb62345,0x187aa4,0x7d339a,0xd75318,0x167c71,0x3647bd,0xa42235,0x217558};
    private static final int[] SIDES={-1,1};
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos centre,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var level=mc.level;
        double x=eye.pos.x-centre.getX()-.5,z=eye.pos.z-centre.getZ()-.5;
        if(abs(max(abs(x),abs(z))-935)>89 || abs(eye.pos.y-centre.getY())>76)return;
        long tick=level.getGameTime();
        double p=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean dark=Playbill.night(level.getOverworldClockTime());
        for(var line:ALL){
            if(abs(line.dx()*z-line.dz()*x-935)>88)continue;
            var start=line.stations().getFirst().arch();
            double along=(x-start.getX())*line.dx()+(z-start.getZ())*line.dz()+5;
            if(along< -88 || along>(line.count()-1)*48+88)continue;
            for(int k=0;k<line.cars();k++){
                int phase=line.phase(tick,k);
                double roll=line.length(phase,p);
                var cab=line.sample(roll);
                var at=cab.place(centre);
                double dist=eye.pos.distanceToSqr(at);
                if(dist>84*84 || !eye.cullFrustum.isVisible(new AABB(at,at).inflate(5.83,3.7,5.83)))continue;
                int stop=line.index(phase);
                var pad=centre.offset(line.platform(stop,line.way(phase)));
                if(!level.hasChunkAt(pad) || !level.getBlockState(pad).is(LODESTONE))continue;
                var foot=BlockPos.containing(at).below();
                if(!level.hasChunkAt(foot) || !level.getBlockState(foot).isCollisionShapeFullBlock(level,foot)
                    || !level.getBlockState(foot.above()).getCollisionShape(level,foot.above()).isEmpty())continue;
                var horse=line.sample(roll+TEAM);
                int key=8*line.id()+k;
                double pace=min(1,(line.length(phase,p+.05)-line.length(phase,p-.05))*16);
                double t=tick+p+key*43;
                int detail=dist<22*22?2:dist<43*43?1:0;
                int paint=PAINT[(line.id()*3+k)%8];
                double call=phase%BEAT+p;
                double hail=call<STOP?min(1,min(call,STOP-call)*.123):0;
                hail=hail*hail*(3-2*hail);
                final double gesture=hail;
                boolean bend=phase/BEAT%line.count()==line.count()-1;
                double stride=bend?PI/2:4.8;
                double beats=(roll-line.length(phase-phase%BEAT,0))/stride;
                at(c,mat,at.subtract(eye.pos),d->{
                    d.stallLight(dark);
                    d.push(0,0,0).yaw(cab.yaw());
                    RoadCab.body(d,paint,t,roll,pace,key,detail,dark,gesture);
                    d.pop();
                    for(int s:SIDES){
                        double ru=horse.x()-cab.x()+s*horse.fz()*.509;
                        double rv=horse.z()-cab.z()-s*horse.fx()*.509;
                        double a=cab.fx(),b=cab.fz();
                        beam(d,OXIDE,.081,.082,s*b*.647+.941*a,.737,-s*a*.647+.941*b,
                            ru+.182*horse.fx(),1.249,rv+.182*horse.fz());
                        if(detail>0){
                            double handle=s<0?-.25+.457*gesture:.25;
                            rod(d,DARK,.031,handle*b+1.464*a,1.377,-handle*a+1.464*b,
                                ru+.396*horse.fx(),1.485,rv+.396*horse.fz());
                        }
                    }
                    d.push(horse.x()-cab.x(),0,horse.z()-cab.z()).yaw(horse.yaw());
                    RelayHorse.team(d,key,paint,t,beats,pace,stride,detail);
                    d.pop();
                });
            }
            int i=(int)round(along/48);
            if(i<0 || i>=line.count())continue;
            for(int way:SIDES){
                if(!line.serves(i,way))continue;
                var tile=centre.offset(line.platform(i,way));
                if(!tile.closerToCenterThan(eye.pos,25) || !level.hasChunkAt(tile) || !level.getBlockState(tile).is(LODESTONE))continue;
                int wait=line.waitTicks(tick,i,way);
                at(c,mat,Vec3.atBottomCenterOf(tile.above()).subtract(eye.pos),d->{
                    d.push(0,.014,0).yaw(atan2(line.dx()*way,line.dz()*way));
                    marker(d,wait,line.gap(),tick+p);
                    d.pop();
                });
            }
        }
    }

    private static void at(LevelRenderContext c,Identifier mat,Vec3 place,Consumer<FairPaint> render){
        var s=c.poseStack();
        s.pushPose();
        s.translate(place.x,place.y,place.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(s,RenderTypes.entityCutout(mat),(pose,v)->
            render.accept(new FairPaint(pose,v)));
        s.popPose();
    }
    private static void marker(FairPaint d,int wait,int gap,double time){
        int signal=wait==0?0x72ffdf:GOLD;
        for(int i=0;i<12;i++){
            d.push(0,0,0).yaw(PI*i/6);
            d.box(0,.012,.377,.126,.037,.059,(i+1)*gap<=12*(gap-wait)?signal:OXIDE);
            d.pop();
        }
        d.box(0,.022,.087,.298,.052,.065,CANDLE);
        for(int s:SIDES)beam(d,CANDLE,.065,.051,.123*s,.022,.121,0,.022,.263);
        // A horse in brass in the middle of the dial, facing the
        // next house. The ring turns sea green at boarding time.
        d.push(0,.207+.019*sin(.174*time),0).scale(.128);
        d.box(0,.779,-.032,.789,.742,1.618,signal);
        d.box(0,1.245,.68,.591,.951,.546,signal);
        d.box(0,1.626,.899,.596,.53,.954,CANDLE);
        for(int s:SIDES){
            for(int n:SIDES)d.box(.249*s,.432,.634*n,.212,.864,.192,signal);
            d.box(.166*s,1.922,.638,.13,.266,.148,signal);
        }
        d.box(0,.473,-.931,.131,.945,.222,GOLD);
        d.pop();
    }
}
