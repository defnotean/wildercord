package dev.wildercord.world.sites;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.StormConductor;
import dev.wildercord.compat.McWorldgen;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.dungeons.StormSpirePiece;
import dev.wildercord.world.ferryman.ReedCrownedFerryman;
import dev.wildercord.world.hollowbell.HollowBell;
import dev.wildercord.world.kilnwidow.KilnWidow;
import dev.wildercord.world.sites.belowkeeper.BellSanctumPiece;
import dev.wildercord.world.sites.emberwood.KilnCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.water.LastCrossingPiece;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.OathholdMegacityTest.*;
import static dev.wildercord.world.sites.oathhold.FifthBell.*;
import static java.lang.Math.*;

/** One generated capital. Four searches, generated encounters and
 * rewards. Transport the camera between regions and into each arena.
 * Accelerate damage without skipping the Conductor's phase gates. */
public final class TheBellRoadsTest implements FabricClientGameTest {
    private ClientGameTestContext c;
    private TestSingleplayerContext world;
    private ServerPlayer p;
    private BlockPos home;
    private BellMould b;
    private record Stop(BlockPos at,BlockPos feet,Class<? extends Mob> kind){}
    private void check(boolean ok,String what){if(!ok)throw new AssertionError(b+" "+what);}
    private void command(String word){
        p.level().getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer bells "+word);
    }
    private void clearHand(){
        var bag=p.getInventory();
        int slot=8;
        while(slot>=0 && !bag.getItem(slot).isEmpty())slot--;
        if(slot<0){
            int i=9;
            while(i<=35 && !bag.getItem(i).isEmpty())i++;
            check(i<=35,"full pack");
            bag.setItem(i,bag.removeItem(8,bag.getItem(8).getCount()));
            slot=8;
        }
        bag.setSelectedSlot(slot);
    }
    private void listen(){
        var key=home.offset(b.die());
        var host=world.getServer();
        host.runOnServer(s->p.setGameMode(GameType.SPECTATOR));
        int x=key.getX(),y=key.getY(),z=key.getZ();
        lookAt(c,world,x+.5+3*b.house.side,y+.49,z-2.28,x+.5,y+2,z+.5,6,71);
        shot(c,"voice_"+b.slug());
        host.runOnServer(s->{
            var side=b.house.side<0?Direction.WEST:Direction.EAST;
            check(!b.proof.earned(Postbag.record(p)),"unexpected keepsake");
            check(p.level().getBlockState(key).is(net.minecraft.world.level.block.Blocks.LODESTONE),"missing die "+key);
            p.setGameMode(GameType.SURVIVAL);
            clearHand();
            p.teleportTo(p.level(),x+.5+side.getStepX()*2.071,y+.014,z-.611,Set.of(),-side.getStepX()*90,19,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
            p.setShiftKeyDown(true);
            try{check(MakingWingsTest.use(p,key,side)==InteractionResult.SUCCESS_SERVER,"no response");}
            finally{p.setShiftKeyDown(false);}
            check(waiting(p) || b.started(score(p)),"wax");
        });
        host.waitFor(s->b.started(score(p)),452);
        host.runOnServer(s->{
            command(b.slug());
            check(looking(p) || mark(p)!=null,"search not started");
        });
        host.waitFor(s->!looking(p),1150);
    }
    private Stop map(){
        var l=p.level();
        var pos=mark(p);
        check(pos!=null,"no bearing");
        p.setGameMode(GameType.SPECTATOR);
        var registry=l.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        var goal=registry.getOrThrow(ResourceKey.create(Registries.STRUCTURE,Wildercord.id(b.lair)));
        int cx=pos.getX()>>4,cz=pos.getZ()>>4;
        l.getChunk(cx,cz);
        var starts=McWorldgen.startsForStructure(l.structureManager(),cx,cz,st->st==goal.value());
        check(!starts.isEmpty(),"no start "+pos);
        System.out.println("BELL ROAD "+b+" from "+home+" to "+pos);
        for(var st:starts)for(var piece:st.getPieces()){
            if(piece instanceof KilnCourtPiece a)return new Stop(a.heartstone(),a.localPosition(17,3,6),KilnWidow.class);
            if(piece instanceof BellSanctumPiece a)return new Stop(a.belfry(),a.localPosition(17,3,6),HollowBell.class);
            if(piece instanceof LastCrossingPiece a){
                var mooring=new BlockPos((cx<<4)+17,l.getChunkSource().getGenerator().getSeaLevel()+1,(cz<<4)+17);
                check(mooring.equals(a.mooringPosition()),"mooring "+a.mooringPosition());
                return new Stop(a.bellPosition(),a.localPosition(17,LastCrossingPiece.DECK+1,6),ReedCrownedFerryman.class);
            }
            if(piece instanceof StormSpirePiece a)return new Stop(a.localPosition(11,22,18),a.localPosition(11,22,16),StormConductor.class);
        }
        throw new AssertionError("unrecognised "+b+" at "+pos);
    }
    private Mob near(Stop stop){
        return p.level().getEntitiesOfClass(stop.kind,new AABB(stop.at).inflate(23,10,23)).stream()
            .filter(Mob::isAlive).findFirst().orElse(null);
    }
    private void wake(Stop stop){
        var host=world.getServer();
        var floor=stop.feet;var at=stop.at;
        lookAt(c,world,floor.getX()+.5,floor.getY()+.031,floor.getZ()+.5,at.getX()+.5,at.getY()+.622,at.getZ()+.5,6,75);
        shot(c,"bell_"+b.slug());
        host.runOnServer(s->{
            var l=s.overworld();
            check(floor.distSqr(at)<17,"reach to "+at);
            check(!l.getBlockState(floor.below()).isAir(),"no floor "+floor);
            p.setGameMode(GameType.SURVIVAL);
            p.setHealth(p.getMaxHealth());
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
            if(b!=BellMould.HERON){
                var hit=new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false);
                var r=l.getBlockState(at).useWithoutItem(l,p,hit);
                check(r.consumesAction(),"key "+l.getBlockState(at));
            }
        });
        host.waitFor(s->near(stop)!=null,201);
        var actor=host.computeOnServer(s->near(stop));
        host.runOnServer(s->{
            var eye=p.getEyePosition();
            var v=actor.getEyePosition().subtract(eye);
            float yaw=(float)toDegrees(atan2(-v.x,v.z));
            float pitch=(float)-toDegrees(atan2(v.y,v.horizontalDistance()));
            p.teleportTo(p.level(),p.getX(),p.getY(),p.getZ(),Set.of(),yaw,pitch,false);
        });
        c.waitTicks(15);
        shot(c,"face_"+b.slug());
        for(int i=0;i<31 && host.computeOnServer(s->actor.isAlive());i++){
            host.runOnServer(s->{
                check(p.isAlive(),"traveller fell");
                var l=s.overworld();
                actor.hurtServer(l,l.damageSources().playerAttack(p),12000);
            });
            c.waitTicks(11);
        }
        host.runOnServer(s->check(!actor.isAlive() && p.isAlive(),"final phase "+actor.getHealth()));
        host.waitFor(s->b.proof.earned(Postbag.record(p)),128);
        host.waitFor(s->mark(p)!=null && home.getY()+29==mark(p).getY(),116);
        host.runOnServer(s->{
            check(!b.active(score(p)) && b.ready(score(p),Postbag.record(p)),"advance");
            System.out.println("BELL ROAD "+b+" defeated "+stop.kind.getSimpleName()+" return "+mark(p));
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void returnHome(){
        var g=new GateLivery(Direction.SOUTH,false);
        var gold=home.offset(BellMould.face(g));
        int x=gold.getX(),y=gold.getY(),z=gold.getZ();
        lookAt(c,world,x+.5,y-1.257,z-6.191,x+.5,y+.5,z+.5,7,63);
        for(var a:BellMould.ALL){
            world.getServer().runOnServer(s->{
                p.setGameMode(GameType.SURVIVAL);
                p.teleportTo(p.level(),x+.5,y-3,z-2.27,Set.of(),0,-32,false);
                p.resetFallDistance();
                clearHand();
                check(p.getMainHandItem().isEmpty(),"clear hand at gate");
                check(MakingWingsTest.use(p,gold,Direction.NORTH)==InteractionResult.SUCCESS_SERVER,"gate");
                check(a.active(score(p)) && a.proof.earned(Postbag.record(p)),"return "+a);
                p.setGameMode(GameType.SPECTATOR);
            });
            lookAt(c,world,x+.5,y-1.349,z-5.751,x+.5,y+.245,z+.5,6,65);
            shot(c,"played_"+a.slug());
            world.getServer().waitFor(s->p.level().getGameTime()-(turn(p)>>2)>=ACT,193);
        }
        world.getServer().runOnServer(s->check(voices(score(p))==4 && !open(score(p)),"four voices at the real gate"));
    }
    @Override public void runTest(ClientGameTestContext client){
        c=client;
        visit(c,(w,x,y,z)->{
            world=w;
            p=w.getServer().computeOnServer(s->s.getPlayerList().getPlayers().getFirst());
            home=new BlockPos(x,y,z);
            for(var a:BellMould.ALL){
                b=a;
                listen();
                var target=w.getServer().computeOnServer(s->map());
                wake(target);
            }
            returnHome();
        });
    }
}
