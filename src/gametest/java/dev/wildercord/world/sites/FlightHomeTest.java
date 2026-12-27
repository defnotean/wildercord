package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import static dev.wildercord.world.sites.oathhold.WingYard.*;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench.*;
import static dev.wildercord.world.sites.OathholdMegacityTest.*;
import static java.lang.Math.*;

/** No summoned cast, invented floor, or preset reward. Aim and use
 * the five controls and the lodestone through the client. Camera
 * transfer for the first trip from the chart to the distant school.
 * Both later flights are made by the visitor in survival. */
public final class FlightHomeTest implements FabricClientGameTest {
    private ClientGameTestContext c;
    private TestSingleplayerContext world;
    private BlockPos home;
    private ServerPlayer visitor;
    private TwinBook.Friend address;
    private static void need(boolean ok,String why){if(!ok)throw new AssertionError("FLIGHT "+why);}
    private void shot(String name){OathholdMegacityTest.shot(c,"brass_"+name);}
    private void focus(BlockPos key,Direction side){
        world.getServer().runOnServer(s->MakingWingsTest.stepIn(visitor,key,side));
        c.waitFor(mc->mc.player.blockPosition().distManhattan(key)<=3 && mc.level.hasChunkAt(key),362);
        c.waitTicks(17);
        c.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(key),156);
    }
    private void use(BlockPos key){
        need(c.computeOnClient(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(key)),"lost sight of "+key);
        try{c.getInput().pressKey(o->o.keyUse);c.waitTicks(1);}
        finally{c.getInput().releaseKey(o->o.keyUse);}
    }
    private void bench(Bench desk,int step){
        var key=home.offset(desk.at);
        if(step!=4)focus(key,desk==SONG?Direction.EAST:Direction.SOUTH);
        if(desk==HAMMER)world.getServer().waitFor(s->{
            long t=s.overworld().getGameTime();
            return floorMod(t,62)>=32 && floorMod(t,62)<=38 && (step<4 ||
                WingForge.beat(t)>WingForge.beat(TwinBook.read(visitor).blow()));
        },164);
        use(key);
        c.waitFor(mc->TwinBook.read(mc.player).step()==step,136);
        c.waitTicks(6);
        shot("step"+step);
    }
    private void pair(){
        world.getServer().runOnServer(s->visitor=s.getPlayerList().getPlayers().getFirst());
        int x=home.getX(),y=home.getY(),z=home.getZ();
        lookAt(c,world,x-35,y+1.4,z+52,x-43,y+5,z+58,7,70);
        shot("sunrise");
        bench(SONG,1);
        world.getServer().runOnServer(s->visitor.setGameMode(GameType.SPECTATOR));
        lookAt(c,world,x-168,y+1.8,z+115,x-181,y+4,z+112,7,70);
        bench(HEAT,2);bench(HAMMER,3);bench(HAMMER,4);bench(BATH,5);
        world.getServer().runOnServer(s->{
            var book=TwinBook.read(visitor);
            need(book.made() && book.town().equals(home) && book.friends().isEmpty(),"town "+book);
            visitor.setGameMode(GameType.SPECTATOR);
        });
    }
    private void press(int code){
        try{c.getInput().pressKey(code);c.waitTicks(2);}
        finally{c.getInput().releaseKey(code);}
        c.waitTicks(5);
    }
    private void answers(int... buttons){
        for(int n:buttons){
            need(c.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"lost conversation at "+n);
            press(InputConstants.KEY_1+n-1);
        }
    }
    private void fly(BlockPos spot,String tag){
        world.getServer().waitFor(s->LetterFlight.flying(visitor),42);
        c.waitTicks(29);
        shot(tag+"_wings");
        world.getServer().waitFor(s->!LetterFlight.flying(visitor),168);
        world.getServer().runOnServer(s->need(spot.closerToCenterThan(visitor.position(),1.91) &&
            visitor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"landing "+spot+" at "+visitor.position()));
        c.waitFor(mc->mc.level.hasChunkAt(spot) && spot.closerToCenterThan(mc.player.position(),2.07),447);
        c.waitTicks(82);shot(tag);
    }
    private void roundTrip(){
        var field=OwlRoadTest.visitStarTerrace(c,world,home);
        String name=world.getServer().computeOnServer(s->OwlRoadTest.introduce(visitor,field));
        c.waitForScreen(ConversationScreen.class);
        c.waitTicks(13);
        shot("new");
        answers(4,5,1,1,1,2,3,4,5);
        shot("offer");
        answers(1);
        shot("accepted");
        world.getServer().runOnServer(s->{
            var b=TwinBook.read(visitor);
            need(b.friends().size()==1 && Postbag.record(visitor)==0,"perch "+b+" "+name);
            address=b.friends().getFirst();
            need(address.crest(s.overworld()) && field.distManhattan(address.gate())<4,"crest "+address);
            System.out.println("FLIGHT "+name+" "+address.name()+" at "+address.gate()+" to "+home);
        });
        answers(1);
        if(c.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen))press(InputConstants.KEY_ESCAPE);
        fly(home.offset(arrival()),"return");
        var key=home.offset(plinth(address.school()));
        focus(key,Direction.NORTH);
        shot("stone");
        use(key);
        fly(address.landing(),"school");
        world.getServer().waitFor(s->s.overworld().getEntity(address.actor()) instanceof SectMember m &&
            m.isAlive() && address.livesHere(m),399);
        world.getServer().runOnServer(s->need(Postbag.record(visitor)==0 && TwinBook.read(visitor).flightDay()==Long.MIN_VALUE,
            "visit consumed a fare"));
    }
    @Override public void runTest(ClientGameTestContext ctx){
        this.c=ctx;
        visit(c,(world,x,y,z)->{
            this.world=world;
            this.home=new BlockPos(x,y,z);
            pair();
            roundTrip();
        });
    }
}
