package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.OathholdMegacityTest.*;
import static dev.wildercord.world.sites.oathhold.FifthBell.*;
import static dev.wildercord.world.sites.oathhold.Outfit.WAKE;
import static dev.wildercord.world.sites.oathhold.MusterBook.*;

/** The camera moves from the bell foundry to the guild. Take an actual
 * commission in a generated city. Both long journeys run entirely on
 * the player's passage, including re-opening the world at the far end. */
public final class ReedlandPassageTest implements FabricClientGameTest {
    private ClientGameTestContext c;
    private TestSingleplayerContext world;
    private TestWorldSave save;
    private ServerPlayer p;
    private BlockPos home,quay;
    private final BellMould b=BellMould.LILY;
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

    private void key(int code){
        try{c.getInput().pressKey(code);c.waitTicks(2);}
        finally{c.getInput().releaseKey(code);}
        c.waitTicks(6);
    }
    private void ashore(){
        var host=world.getServer();
        host.runOnServer(s->p.setGameMode(GameType.SPECTATOR));
        int x=home.getX(),y=home.getY(),z=home.getZ();
        lookAt(c,world,x+117.86,y+1.014,z+33.493,x+120.5,y+3.27,z+40.5,6,71);
        shot(c,"blue_awning");
        var f=WAKE.member(2);
        host.waitFor(s->f.beat(p.level().getGameTime())>332 && f.beat(p.level().getGameTime())<474,1040);
        host.runOnServer(s->{
            var who=p.level().getEntitiesOfClass(OathholdCitizen.class,new AABB(Vec3.atCenterOf(home.offset(114,0,33)),
                Vec3.atCenterOf(home.offset(126,6,44))),a->a.rider()==f).getFirst();
            p.setGameMode(GameType.SURVIVAL);
            clearHand();
            p.teleportTo(p.level(),who.getX(),y+1.014,who.getZ()-1.273,Set.of(),0,10,false);
            who.mobInteract(p,InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(p,who),"Senna is away");
        });
        c.waitForScreen(ConversationScreen.class);
        c.waitTicks(5);
        for(int choice:new int[]{0,0,1,0,2,0})key(InputConstants.KEY_1+choice);
        key(InputConstants.KEY_ESCAPE);
        host.runOnServer(s->{
            check(partner(read(p),WAKE)==f && OathholdQuests.profile(p).activeJob().orElseThrow()
                .jobId().equals("shift_horseshoes"),"not at work");
            p.teleportTo(p.level(),x+113.813,y+1.01,z+41.45,Set.of(),-90,22,false);
        });
        for(int i=0;i<6;i++){
            c.waitTicks(11);
            host.runOnServer(s->check(MakingWingsTest.use(p,home.offset(115,1,41),Direction.WEST)
                .consumesAction(),"anvil"));
        }
        host.runOnServer(s->{
            check(knots(read(p),WAKE)==1 && mark(p)!=null,"no berth");
            clearHand();
            p.teleportTo(p.level(),x+120.5,y+1.014,z+37.221,Set.of(),0,16,false);
            // A blocked return must keep the ticket. Only obstruct the
            // nine inlaid squares, after checking there is nothing here.
            var centre=home.offset(120,1,34);
            for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
                var at=centre.offset(dx,0,dz);
                check(p.level().getBlockState(at).isAir(),"not open "+at);
                p.level().setBlock(at,Blocks.STONE.defaultBlockState(),2);
            }
        });
    }
    private boolean second;
    private void gangway(){
        // Use the real world positions, including the return to a
        // formation after a conversation. There must be a clear reach.
        var box=new net.minecraft.world.phys.AABB(home.offset(WAKE.desk())).inflate(.21,.91,0).expandTowards(0,0,-3.397);
        var crossed=p.level().getEntitiesOfClass(OathholdCitizen.class,box);
        check(crossed.isEmpty(),"boarding lane blocked by "+crossed);
    }
    private void cross(){
        var host=world.getServer();
        host.waitFor(s->p.onGround(),168);
        host.runOnServer(s->{
            gangway();
            var at=home.offset(WAKE.desk());
            check(MakingWingsTest.use(p,at,Direction.NORTH).consumesAction(),"counter");
            check(!ReedPassage.sailing(p),"premature launch");
        });
        c.waitTicks(8);
        host.runOnServer(s->{
            MakingWingsTest.use(p,home.offset(WAKE.desk()),Direction.NORTH);
            check(ReedPassage.sailing(p),"no launch "+p.position()+" on ground "+p.onGround());
        });
        c.waitFor(mc->ReedPassage.launched(mc.player)>=0,60);
        c.waitTicks(14);
        if(c.computeOnClient(mc->ReedPassage.launched(mc.player)>=0)){
            host.runOnServer(s->gangway());
            shot(c,second?"blue_sail":"brass_cradle");
        }
        c.waitTicks(27);
    }
    private void cancel(){
        cross();
        var host=world.getServer();
        shot(c,"first_launch");
        host.runOnServer(s->p.teleportTo(p.level(),p.getX()+1.23,p.getY(),p.getZ(),Set.of(),0,18,false));
        host.waitFor(s->!ReedPassage.sailing(p),40);
        host.runOnServer(s->check(ReedPassage.quay(p)==null && p.distanceToSqr(Vec3.atCenterOf(home.offset(WAKE.desk())))<24,
            "failed to cancel"));
    }
    private void inbound(){
        var host=world.getServer();
        host.waitFor(s->p.onGround(),180);
        host.runOnServer(s->{
            check(quay.equals(ReedPassage.quay(p)) && knots(read(p),WAKE)==1,"lost return");
            p.level().getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer crews return");
            check(ReedPassage.sailing(p),"not returning");
        });
        host.waitFor(s->!ReedPassage.sailing(p),845);
    }
    @Override public void runTest(ClientGameTestContext client){
        c=client;
        visit(c,(w,x,y,z)->{
            world=w;
            var host=w.getServer();
            p=host.computeOnServer(s->s.getPlayerList().getPlayers().getFirst());
            home=new BlockPos(x,y,z);
            listen();
            ashore();
            cancel();
            second=true;
            cross();
            host.runOnServer(s->gangway());
            shot(c,"departing");
            host.waitFor(s->!ReedPassage.sailing(p),845);
            host.runOnServer(s->{
                quay=ReedPassage.quay(p);
                check(quay!=null && quay.closerToCenterThan(p.position(),2.7) &&
                    p.level().getBlockState(p.blockPosition().below()).is(Blocks.SPRUCE_PLANKS),
                    "missed passage "+p.position()+" "+quay);
                System.out.println("REEDWAKE "+home+" to "+quay);
            });
            c.waitFor(mc->mc.level.hasChunkAt(quay) && quay.closerToCenterThan(mc.player.position(),3),316);
            c.waitTicks(62);
            shot(c,"last_crossing");
            save=w.getWorldSave();
        });
        try(var next=save.open()){
            world=next;
            var host=next.getServer();
            c.waitFor(mc->mc.player!=null && mc.level.hasChunkAt(quay),577);
            p=host.computeOnServer(s->s.getPlayerList().getPlayers().getFirst());
            inbound();
            var pad=home.offset(120,1,34);
            host.runOnServer(s->{
                check(quay.equals(ReedPassage.quay(p)) && quay.closerToCenterThan(p.position(),3),"blocked landing");
                // Leave the central square occupied. The crew has to
                // use an adjacent inlay instead of forcing a collision.
                for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
                    var at=pad.offset(dx,0,dz);
                    check(p.level().getBlockState(at).is(Blocks.STONE),"lost obstruction");
                    if(dx!=0 || dz!=0)p.level().setBlock(at,Blocks.AIR.defaultBlockState(),2);
                }
            });
            inbound();
            host.runOnServer(s->{
                check(ReedPassage.quay(p)==null && pad.closerToCenterThan(p.position(),2)
                    && !p.blockPosition().equals(pad),"missed return "+p.position());
                p.level().setBlock(pad,Blocks.AIR.defaultBlockState(),2);
                System.out.println("REEDWAKE back at "+p.position());
            });
            c.waitFor(mc->mc.level.hasChunkAt(pad) && pad.closerToCenterThan(mc.player.position(),3),409);
            c.waitTicks(62);
            shot(c,"home_under_canvas");
        }
    }
}
