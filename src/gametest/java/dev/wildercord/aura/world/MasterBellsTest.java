package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.monster.Tempering;
import dev.wildercord.monster.TemperingRules;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Local Form challenger, one simulated Sovereign visitor. Nothing changes
 * the master's attributes or the server's roster outside normal admission.
 * Resolve each case before the first strike, while health is still full. */
public final class MasterBellsTest implements FabricClientGameTest {
    private enum Visit { ALONE, WATCH, LATE, LEAVE, DIE, WITHDRAW }
    private ServerPlayer local;
    private ServerLevel level;
    private Vec3 at;
    private Guest visitor;
    private SwordMaster master;

    private static void need(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}

    private static final class Guest extends FakePlayer {
        Guest(ServerLevel world,Visit test){
            super(world,new GameProfile(new UUID(23811742L,536991L+test.ordinal()),"Bell"+test));
        }
        @Override public void tick(){doTick();}
    }

    private static void stage(ServerPlayer player,int stage){
        player.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",stage,AuraRules.threshold(stage),100,0));
    }

    private void arrive(Visit test){
        visitor=new Guest(level,test);
        visitor.setGameMode(GameType.SURVIVAL);
        stage(visitor,AuraRules.SOVEREIGN);
        visitor.snapTo(at.x+1.9,at.y,at.z+2.1,135,0);
        local.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(visitor)));
        level.addNewPlayer(visitor);
    }

    private void begin(Visit test){
        local.teleportTo(level,at.x,at.y,at.z+4,Set.of(),180,7,false);
        if(test==Visit.WATCH)arrive(test);
        master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
        need(master!=null,"master creation");
        master.setDiscipline(MastersRules.EMBER);
        master.snapTo(at.x,at.y,at.z,0,0);
        need(level.addFreshEntity(master),"master spawn");
        need(!master.entityTags().contains(Tempering.TAG) && master.getMaxHealth()==MastersRules.HEALTH,
            "spawn counted an onlooker before admission "+test+" "+master.getMaxHealth());
        master.mobInteract(local,InteractionHand.MAIN_HAND);
        master.mobInteract(local,InteractionHand.MAIN_HAND);
        if(test==Visit.DIE || test==Visit.LEAVE || test==Visit.WITHDRAW){
            arrive(test);
            need(SwordMaster.join(visitor)==1,"partner could not opt in "+test);
            if(test==Visit.WITHDRAW)visitor.discard();
        }
        need(SwordMaster.ready(local)==1,"bell "+test);
    }

    private void measure(Visit test,boolean after){
        boolean pair=test==Visit.LEAVE || test==Visit.DIE;
        int threat=TemperingRules.threat(0,pair?AuraRules.SOVEREIGN:AuraRules.FORM);
        int party=pair?2:1;
        var present=pair && !after ? Set.of(local.getUUID(),visitor.getUUID()) : Set.of(local.getUUID());
        double expected=MastersRules.health(party)*TemperingRules.health(threat);
        double base=master.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
        need(master.started() && master.challengers().equals(present) && master.challengerCount()==party,
            "changed roster "+test+" "+after+" "+master.challengers());
        need(master.entityTags().contains(Tempering.TAG) && Tempering.threat(master)==threat,
            "wrong threat "+test+" "+Tempering.threat(master));
        need(Math.abs(base-MastersRules.health(party))<.01 && Math.abs(master.getMaxHealth()-expected)<.01 &&
            master.getHealth()==master.getMaxHealth(),"health "+test+" "+base+" "+master.getMaxHealth()+" expected "+expected);
        float blow=Tempering.onPlayer(master.damageSources().mobAttack(master),20);
        need(Math.abs(blow-20*TemperingRules.damage(threat))<.001,"damage moved "+test+" "+blow);
        System.out.println("BELLS "+test+" after="+after+" present="+present.size()+" locked="+master.challengerCount()
            +" threat="+Tempering.threat(master)+" base="+base+" max="+master.getMaxHealth()+" scaled20="+blow);
    }

    private void perform(ClientGameTestContext client,TestSingleplayerContext world,Visit test){
        var server=world.getServer();
        try{
            server.runOnServer(s->begin(test));
            server.waitFor(s->master.started(),12);
            server.runOnServer(s->{
                measure(test,false);
                if(test==Visit.LATE){
                    arrive(test);
                    need(SwordMaster.join(visitor)==0 && !master.canHarmParticipant(visitor),"late admission");
                }
                if(test==Visit.WATCH)need(!master.canHarmParticipant(visitor),"bystander exposed");
                if(test==Visit.LEAVE)visitor.discard();
                if(test==Visit.DIE){
                    visitor.kill(level);
                    need(!visitor.isAlive(),"death did not occur");
                }
            });
            client.waitTicks(4);
            server.runOnServer(s->measure(test,true));
            if(test==Visit.WATCH || test==Visit.LEAVE)
                client.takeScreenshot(TestScreenshotOptions.of(test==Visit.WATCH?"bell_observer":"bell_departure").disableCounterPrefix());
        }finally{
            server.runOnServer(s->{
                if(master!=null)master.discard();
                if(visitor!=null){
                    if(!visitor.isRemoved())visitor.discard();
                    local.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(visitor.getUUID())));
                }
                master=null;visitor=null;
            });
            client.waitTicks(3);
        }
    }

    @Override public void runTest(ClientGameTestContext client){
        try(var rig=new MasterLens(client);var world=client.worldBuilder().create()){
            client.waitTicks(30);
            var server=world.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule keep_inventory true",
                "gamerule advance_time false","time set 3000","weather clear"))server.runCommand(command);
            server.runOnServer(s->{
                local=s.getPlayerList().getPlayers().getFirst();
                level=local.level();
                local.setGameMode(GameType.SURVIVAL);
                stage(local,AuraRules.FORM);
                at=new Vec3(local.getBlockX()+.5,185,local.getBlockZ()+.5);
                var origin=BlockPos.containing(at);
                for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++)
                    level.setBlock(origin.offset(x,-1,z),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),2);
                local.teleportTo(level,at.x,at.y,at.z+4,Set.of(),180,7,false);
            });
            world.getConnection().waitForChunksRender();
            for(var test:Visit.values())perform(client,world,test);
        }
    }
}
