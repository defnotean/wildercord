package dev.wildercord.world.sites;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.Mojito;
import dev.wildercord.aura.world.MojitoRules;
import dev.wildercord.compat.McWorldgen;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.dungeons.MojitoGrovePiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import static dev.wildercord.world.sites.OathholdMegacityTest.*;
import static dev.wildercord.world.sites.oathhold.Manifest.BELLHOUSE;
import static dev.wildercord.world.sites.oathhold.PilotBook.*;

/** A real pilot chart and generated boss. Camera transport between
 * sites, accelerated damage for the final hit. No test trophy. */
public final class PilotGroveTest implements FabricClientGameTest {
    private ClientGameTestContext c;
    private TestSingleplayerContext world;
    private ServerPlayer player;
    private BlockPos winch;
    private Mojito dog;
    private static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    private void aim(){
        world.getServer().runOnServer(s->MakingWingsTest.stepIn(player,winch,Direction.NORTH));
        c.waitFor(mc->mc.level.hasChunkAt(winch) && mc.player.blockPosition().distManhattan(winch)<4,384);
        c.waitTicks(14);
        c.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(winch),123);
    }
    private void use(){
        check(c.computeOnClient(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(winch)),"aim");
        try{c.getInput().pressKey(o->o.keyUse);c.waitTicks(1);}
        finally{c.getInput().releaseKey(o->o.keyUse);}
    }
    private void port(BlockPos home){
        winch=home.offset(BELLHOUSE.key());
        var host=world.getServer();
        host.runOnServer(s->player=s.getPlayerList().getPlayers().getFirst());
        int x=winch.getX(),y=winch.getY(),z=winch.getZ();
        lookAt(c,world,x-11,y+2,z-7,x,y+3,z,9,66);
        shot(c,"pilot_pier");
        aim();
        host.waitFor(s->BELLHOUSE.green(s.overworld().getGameTime()) && BELLHOUSE.green(s.overworld().getGameTime()+11),240);
        use();
        c.waitFor(mc->notes(mc.player)==BELLHOUSE.flag(),106);
        c.waitTicks(8);shot(c,"pilot_down");
        host.runOnServer(s->{
            check(Postbag.record(player)==0,"already have a trophy");
            s.getCommands().performPrefixedCommand(player.createCommandSourceStack(),"adventurer cargo bell");
            check(looking(player) || mark(player)!=null,"no search");
        });
        host.waitFor(s->!looking(player),805);
    }
    private MojitoGrovePiece map(){
        var level=player.level();
        var pos=mark(player);
        check(pos!=null,"pilot found no grove");
        var registry=level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        var target=registry.getOrThrow(ResourceKey.create(Registries.STRUCTURE,Wildercord.id(BELLHOUSE.lair)));
        int cx=pos.getX()>>4,cz=pos.getZ()>>4;
        level.getChunk(cx,cz);
        var starts=McWorldgen.startsForStructure(level.structureManager(),cx,cz,st->st==target.value());
        check(!starts.isEmpty(),"grove "+pos);
        System.out.println("PILOT from "+winch+" to "+pos);
        for(var part:starts.getFirst().getPieces())if(part instanceof MojitoGrovePiece site)return site;
        throw new AssertionError("no grove "+pos);
    }
    private void grove(){
        var host=world.getServer();
        var lair=host.computeOnServer(s->{
            player.setGameMode(GameType.SPECTATOR);
            return map();
        });
        var box=lair.getBoundingBox();
        var at=box.getCenter().atY(box.minY()+MojitoGrovePiece.F+1);
        var dir=lair.getOrientation().getOpposite();
        var camera=at.relative(dir,12).relative(dir.getClockWise(),4);
        lookAt(c,world,camera.getX()+.5,camera.getY()+1.2,camera.getZ()+.5,
            at.getX()+.5,at.getY()+1.3,at.getZ()+.5,9,66);
        host.waitFor(s->!s.overworld().getEntitiesOfClass(Mojito.class,new AABB(at).inflate(15,7,15)).isEmpty(),360);
        c.waitTicks(26);
        shot(c,"pilot_mist");
        host.runOnServer(s->{
            var level=s.overworld();
            dog=level.getEntitiesOfClass(Mojito.class,new AABB(at).inflate(15,7,15)).getFirst();
            check(dog.move()==MojitoRules.DORMANT && dog.isAlive(),"sleeping");
            var pad=dog.blockPosition().relative(dir,6);
            check(level.getBlockState(pad.below()).isSolid(),"floor "+pad);
            player.setGameMode(GameType.SURVIVAL);
            player.teleportTo(level,pad.getX()+.5,pad.getY()+.16,pad.getZ()+.5,Set.of(),dir.getOpposite().toYRot(),0,false);
            player.resetFallDistance();
            dog.hurtServer(level,level.damageSources().playerAttack(player),1);
        });
        host.waitFor(s->dog.move()!=MojitoRules.DORMANT,71);
        c.waitTicks(23);shot(c,"pilot_rise");
        host.waitFor(s->!MojitoRules.scripted(dog.move()),114);
        c.waitTicks(3);
        shot(c,"pilot_sword");
        for(int i=0;i<9;i++){
            if(host.computeOnServer(s->!dog.isAlive()))break;
            host.runOnServer(s->{
                var l=s.overworld();
                if(!MojitoRules.scripted(dog.move()))dog.hurtServer(l,l.damageSources().playerAttack(player),12000);
            });
            c.waitTicks(11);
        }
        host.runOnServer(s->{
            check(player.isAlive() && !dog.isAlive() && BELLHOUSE.proof.earned(Postbag.record(player)),"no collar "+dog.move());
            check(!BELLHOUSE.paid(notes(player)),"paid away from dock");
            player.setGameMode(GameType.SPECTATOR);
        });
    }
    private void returnTrip(){
        int x=winch.getX(),y=winch.getY(),z=winch.getZ();
        lookAt(c,world,x+5,y+3,z+14,x,y+1,z+6,8,63);
        shot(c,"pilot_back");
        aim();
        int before=world.getServer().computeOnServer(s->player.getInventory().countItem(Items.ENCHANTED_GOLDEN_APPLE));
        use();
        c.waitFor(mc->BELLHOUSE.paid(notes(mc.player)),140);
        c.waitTicks(9);shot(c,"pilot_key");
        world.getServer().runOnServer(s->{
            check(complete(notes(player))==1 && left(player)==1 && BELLHOUSE.proof.earned(Postbag.record(player)) &&
                player.getInventory().countItem(Items.ENCHANTED_GOLDEN_APPLE)==before+1 && mark(player)==null,"pay");
            System.out.println("PILOT returned the collar, paid one enchanted apple and the first locker call");
        });
    }
    @Override public void runTest(ClientGameTestContext ctx){
        c=ctx;
        visit(c,(field,x,y,z)->{
            world=field;
            port(new BlockPos(x,y,z));
            grove();
            returnTrip();
        });
    }
}
