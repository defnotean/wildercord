package dev.wildercord.world.sites.masters;

import dev.wildercord.Wildercord;
import dev.wildercord.compat.McWorldgen;
import net.minecraft.world.phys.AABB;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;

import dev.wildercord.aura.world.SectMember;
import net.minecraft.world.phys.Vec3;

/** A complete, unmodified natural start. No /place, blocks of fill,
 * synthetic hall or forced NPCs are used by this journey. */
public final class NaturalSchoolWalkTest implements FabricClientGameTest {
    private static final String SEED="20261225";

    private record Campus(SchoolCourtPiece head,SchoolCourtPiece base,MasterSitePiece trial) {
        BlockPos at(int x,int y,int z){return head.localPosition(x,y,z);}
        int grade(){return head.approach();}
    }

    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}

    private static Campus locate(ServerLevel level,String key){
        var reg=level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        var target=reg.getOrThrow(ResourceKey.create(Registries.STRUCTURE,Wildercord.id(key)));
        var where=McWorldgen.findNearestStructure(level,HolderSet.direct(target),BlockPos.ZERO,80,false);
        check(where!=null,"No natural "+key);
        int cx=where.getX()>>4,cz=where.getZ()>>4;
        level.getChunk(cx,cz);
        var starts=McWorldgen.startsForStructure(level.structureManager(),cx,cz,st->st==target.value());
        check(!starts.isEmpty(),"Missing start at "+where);
        StructureStart start=starts.getFirst();
        SchoolCourtPiece high=null,low=null;
        MasterSitePiece hall=null;
        for(var piece:start.getPieces()){
            if(piece instanceof SchoolCourtPiece court){
                if(court.hasGrounds())low=court;
                else high=court;
            }
            if(piece instanceof MasterSitePiece master)hall=master;
        }
        check(high!=null && low!=null && hall!=null,"Expected three school pieces for "+key);
        check(high.school().equals(low.school()) && high.school().equals(hall.school()),"Divided campus");
        var t=new Campus(high,low,hall);
        System.out.println("NATURAL SCHOOL "+high.school()+" head="+t.at(0,0,0)+" lower="+low.localPosition(0,0,0)
            +" facing="+high.getOrientation()+" rise="+(-t.grade()));
        return t;
    }

    private static void route(ServerLevel level,Campus t){
        var plan=SchoolPlan.of(t.head.school());
        for(int x=-2;x<=2;x++){
            int prev=t.grade()+t.base.approach();
            for(int z=-127;z< -16;z++){
                int y=z< -64?t.grade()+SchoolCourtPiece.arrival(t.base.approach(),z+96):
                        z< -36?SchoolCourtPiece.tread(t.grade(),z):plan.column(x,z).grade;
                var at=t.at(x,y,z);
                var foot=level.getBlockState(at);
                check(!foot.isAir() && !foot.getCollisionShape(level,at).isEmpty(),"No road at "+at+" "+foot);
                check(Math.abs(prev-y)<=1,"Unclimbable entrance "+at);
                for(int j=1;j<=2;j++){
                    var body=at.above(j);
                    var state=level.getBlockState(body);
                    check(state.getCollisionShape(level,body).isEmpty(),"Covered road "+body+" "+state);
                }
                prev=y;
            }
        }
        // Several seats depend on the last generating chunks on the wings.
        for(var student:SectRoster.CLASS){
            for(var area:List.of(student.drill(),student.study(),student.dinner(),student.night())){
                var at=area.at(t.base);
                var floor=level.getBlockState(at.below());
                check(!floor.isAir(),"Missing floor "+at+" "+student.role());
                var head=level.getBlockState(at.above());
                check(head.getCollisionShape(level,at.above()).isEmpty(),"Blocked head "+at+" "+head);
            }
        }
        if(t.trial instanceof ResonanceChamberPiece r)
            for(int j=1;j<=r.surface();j++){
                var at=r.localPosition(8,j,2);
                check(level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.LADDER),"Buried shaft at "+at);
            }
    }

    private static int residents(ServerLevel level, Campus t){
        var center=t.base.localPosition(0,1,0);
        return level.getEntitiesOfClass(SectMember.class,new AABB(center).inflate(119,25,37)).size();
    }

    private static void view(ClientGameTestContext c,TestSingleplayerContext world,Campus t,
                             String label,int x,int y,int z,int tx,int ty,int tz,boolean warm){
        var from=Vec3.atBottomCenterOf(t.at(x,y,z));
        var target=Vec3.atCenterOf(t.at(tx,ty,tz));
        var d=target.subtract(from.add(0,1.62,0));
        float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
        float pitch=-(float)Math.toDegrees(Math.atan2(d.y,d.horizontalDistance()));
        world.getServer().runOnServer(s->{
            s.getPlayerList().getPlayers().getFirst().teleportTo(s.overworld(),from.x,from.y,from.z,
                    java.util.Set.of(),yaw,pitch,false);
        });
        if(warm){
            c.waitFor(mc->{
                var to=t.at(0,0,16);
                var far=t.base.localPosition(-75,1,0);
                var next=t.base.localPosition(75,1,0);
                return mc.level.getChunkSource().hasChunk(to.getX()>>4,to.getZ()>>4)
                        && mc.level.getChunkSource().hasChunk(far.getX()>>4,far.getZ()>>4)
                        && mc.level.getChunkSource().hasChunk(next.getX()>>4,next.getZ()>>4);
            },1000);
        }
        c.waitTicks(warm?75:36);
        c.runOnClient(mc->mc.gui.toastManager().clear());
        c.takeScreenshot(TestScreenshotOptions.of("journey_"+t.head.school()+"_"+label).disableCounterPrefix());
    }

    @Override public void runTest(ClientGameTestContext c) {
        try(var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(settings->settings.setSeed(SEED)).create()){
            c.waitTicks(40);
            var host=world.getServer();
            host.runCommand("gamerule advance_weather false");
            host.runCommand("gamerule advance_time false");
            host.runCommand("time set 2600");
            host.runCommand("weather clear");
            host.runOnServer(s->{
                s.getPlayerList().setViewDistance(14);
                s.getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR);
            });
            c.runOnClient(mc->{
                mc.getWindow().setWindowed(1440,810);
                mc.options.renderDistance().set(14);
                mc.options.simulationDistance().set(7);
                mc.options.fov().set(72);
                mc.options.broadcastOptions();
                mc.resizeGui();
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
            for(String key:List.of("master_star_terrace","master_resonance_chamber")){
                Campus t=host.computeOnServer(s->locate(s.overworld(),key));
                int y=t.grade();
                view(c,world,t,"skyline",-12,y+58,-150,0,31,-46,true);
                view(c,world,t,"gate",0,y+1,-114,0,32,2,false);
                view(c,world,t,"students",-15,y+2,-105,-26,y+2,-96,false);
                view(c,world,t,"forms",-28,y+1,-105,-29,y+2,-95,false);
                view(c,world,t,"lesson",13,y+3,-88,24,y+3,-92,false);
                view(c,world,t,"square",0,y+16,-107,-22,y+1,-93,false);
                host.runOnServer(s->{
                    route(s.overworld(),t);
                    int count=residents(s.overworld(),t);
                    System.out.println("NATURAL SCHOOL walked "+t.head.school()+" roster="+count);
                    check(count==SectRoster.CLASS.size(),"Found "+count+" residents");
                });
                view(c,world,t,"stair",0,y+2,-65,0,28,-5,false);
                view(c,world,t,"valley",0,44,-40,-4,y,-99,false);
            }
        }
    }
}
