package dev.wildercord.familiar;

import com.mojang.authlib.GameProfile;
import dev.wildercord.content.WellstoneBlock;
import dev.wildercord.content.WildercordBlocks;
import dev.wildercord.folk.AnimalDay;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;

public final class LanternMemoryTest extends BuildingGallery {
    private UUID keeper,original,waiting,lastBody;
    private int curiosity;
    private long after;
    private Wisp first;
    private LifeHistory memories;
    private WispVisits.Flight habit;
    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel level){super(level,new GameProfile(new UUID(256316,30277),"BorrowedLantern"));}
    }
    private ServerPlayer owner(){return level.getServer().getPlayerList().getPlayer(keeper);}
    private void stand(ServerPlayer p,double x){
        p.teleportTo(level,x,169,2.5,Set.of(),180,0,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void yard(){
        var p=level.getServer().getPlayerList().getPlayers().getFirst();
        keeper=p.getUUID();
        for(int x=-11;x<=11;x++)for(int z=-9;z<=8;z++)
            level.setBlock(new BlockPos(x,168,z),Blocks.OAK_PLANKS.defaultBlockState(),2);
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        stand(p,.5);
        first=FamiliarContent.WISP.create(level,EntitySpawnReason.NATURAL);
        check(first!=null,"wisp");
        first.setNoAi(true);first.setElement("life");first.snapTo(.5,170,.5,0,0);
        check(level.addFreshEntity(first),"wild wisp");
        original=first.getUUID();
        curiosity=Life.trait(first,Temperament.Trait.CURIOSITY);
        check(first.getGoalSelector().getAvailableGoals().stream().noneMatch(g->g.getGoal() instanceof AnimalDay),
                "wild and household flight both active");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.SNOWBALL));
        first.mobInteract(p,InteractionHand.MAIN_HAND);
        check(first.story().last(keeper,FRIGHT)!=null && WispVisits.book(p).pages().isEmpty(),"spook");
        check(!p.getMainHandItem().isEmpty(),"wrong food consumed");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.GLOW_BERRIES,3));
    }
    private void remember(){
        var p=owner();
        check(!first.wild() && Familiars.live(p)==first,"bond");
        check(first.story().last(keeper,FRIGHT)!=null && first.story().last(keeper,FED)!=null,"lost first encounter");
        check(p.getMainHandItem().isEmpty(),"food counts");
        Familiars.gainXp(p,40);
        check(first.familiarLevel()==2 && first.story().last(keeper,TRAINED).subject().equals("lantern_level_2"),"lesson");
        p.setHealth(p.getMaxHealth()*.3F);
        float injured=p.getHealth();
        first.helpCooldown=1;
        FamiliarMagic.tick(level,first,p,2);
        check(p.getHealth()>injured && first.story().last(keeper,TRAINED).subject().equals("practised_life"),
                "did not actually heal");
        check(Life.history(p).last(original,SHARED).subject().equals("practised_life"),"keeper forgot urgent aid");
        memories=first.story();
        habit=WispVisits.flight(original,memories,keeper);
        check(WispVisits.book(p).find(original).history().equals(memories),"journal");
        p.setHealth(p.getMaxHealth());
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(FamiliarContent.WISP_LANTERN));
        FamiliarContent.WISP_LANTERN.use(level,p,InteractionHand.MAIN_HAND);
        check(first.isRemoved() && Familiars.live(p)==null,"lantern did not recall");
        check(WispVisits.book(p).find(original).away()>=0,"missing departure");
        FamiliarContent.WISP_LANTERN.use(level,p,InteractionHand.MAIN_HAND);
        var next=Familiars.live(p);
        verify(next);
        check(!next.getUUID().equals(original),"body was not replaced");
        check(!Life.remember(first,p,TRAINED,"stale_body"),"retired body wrote to journal");
        var duplicate=FamiliarContent.WISP.create(level,EntitySpawnReason.MOB_SUMMONED);
        check(duplicate!=null,"second body");
        duplicate.setElement(first.element());duplicate.bondId=first.bondId();
        duplicate.setOwner(keeper);duplicate.setMode(Wisp.FOLLOW);
        duplicate.snapTo(0,170,1,0,0);
        check(level.addFreshEntity(duplicate),"duplicate test");
        check(!Life.remember(duplicate,p,TRAINED,"duplicate") && !duplicate.writable(),"duplicate remembered");
        duplicate.discard();
        var other=new Visitor(level);
        Familiars.toggleStay(other,next);
        check(Familiars.live(p)==next && next.mode()==Wisp.FOLLOW && WispVisits.book(other).pages().isEmpty(),
                "other keeper changed active bond");
        check(next.story().equals(memories),"history crossed bodies");
        System.out.println("LANTERN real offerings, level, healing, recall "+original+" -> "+next.getUUID());
    }
    private void verify(Wisp w){
        check(w!=null && w.isAlive() && w.writable() && w.isOwnedBy(owner()),"active body");
        check(Life.identity(w).equals(original),"identity changed");
        check(Life.trait(w,Temperament.Trait.CURIOSITY)==curiosity,"personality changed");
        check(w.story().equals(memories),"memories changed "+w.story());
        check(WispVisits.flight(Life.identity(w),w.story(),keeper).equals(habit),"flight changed");
        check(w.familiarLevel()==2,"rank changed");
        check(WispVisits.book(owner()).pages().size()==1,"journal count");
    }
    private void frame(String name){
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            client.waitTicks(7);
            client.takeScreenshot(TestScreenshotOptions.of("lantern_"+name).disableCounterPrefix());
        }finally{client.runOnClient(mc->mc.options.setCameraType(old));}
    }
    @Override protected void record(){
        server(this::yard);
        for(int i=0;i<3;i++){
            server(()->{
                first.mobInteract(owner(),InteractionHand.MAIN_HAND);
                after=level.getGameTime()+WispRules.MIN_GAP_TICKS+1;
            });
            if(i<2)world.getServer().waitFor(s->s.overworld().getGameTime()>=after,120);
        }
        server(this::remember);
        frame("return");
        server(()->stand(owner(),6.5));
        world.getServer().waitFor(s->Familiars.live(owner()) instanceof Wisp w && w.distanceToSqr(owner())<7,180);
        frame("following");
        server(()->{
            var body=Familiars.live(owner());
            verify(body);waiting=body.getUUID();
            level.setBlockAndUpdate(new BlockPos(8,169,1),
                    WildercordBlocks.WELLSTONE.defaultBlockState().setValue(WellstoneBlock.ACTIVE,true));
            Familiars.toggleStay(owner(),body);
            check(body.mode()==Wisp.WAITING && body.shouldBeSaved() && Familiars.live(owner())==null,"waiting");
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        TestWorldSave second;
        try(var again=save.open()){
            var server=again.getServer();
            // A fresh player is immune even to /kill while the load
            // acknowledgement is in flight. A writable familiar alone
            // says nothing about its keeper's connection.
            server.waitFor(s->s.overworld().getEntity(waiting) instanceof Wisp w && w.writable()
                && s.getPlayerList().getPlayer(keeper)!=null
                && s.getPlayerList().getPlayer(keeper).connection.hasClientLoaded(),520);
            server.runOnServer(s->{
                level=s.overworld();
                var old=owner();
                var body=(Wisp)level.getEntity(waiting);
                verify(body);
                check(body.mode()==Wisp.WAITING,"did not stay");
                Familiars.toggleStay(old,body);
                check(body==Familiars.live(old) && !body.shouldBeSaved(),"collected wellstone");
                old.kill(level);
                check(!old.isAlive(),"keeper remained alive after kill");
                old.connection.handleClientCommand(new ServerboundClientCommandPacket(
                        ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
                var current=owner();
                check(current!=null && current!=old && current.isAlive(),"keeper respawn");
                current.setGameMode(GameType.CREATIVE);
                stand(current,6.5);
                check(!Familiars.current(old,body),"old player still authorized");
                verify(body);
                lastBody=body.getUUID();
            });
            client.waitTicks(16);
            second=again.getWorldSave();
        }
        try(var last=second.open()){
            var server=last.getServer();
            server.waitFor(s->s.getPlayerList().getPlayer(keeper)!=null &&
                    Familiars.live(s.getPlayerList().getPlayer(keeper))!=null,520);
            server.runOnServer(s->{
                level=s.overworld();
                var w=Familiars.live(owner());
                verify(w);
                check(!lastBody.equals(w.getUUID()) && level.getEntity(lastBody)==null,"two bodies after relog");
                check(Life.history(owner()).last(original,SHARED).subject().equals("practised_life"),"keeper missed story");
                System.out.println("LANTERN wellstone, keeper death and relog "+lastBody+" -> "+w.getUUID());
            });
        }
    }
}
