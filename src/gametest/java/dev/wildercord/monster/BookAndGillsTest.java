package dev.wildercord.monster;

import com.mojang.authlib.GameProfile;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import dev.wildercord.wildlife.FungalGarden;
import dev.wildercord.wildlife.MossveilContent;
import dev.wildercord.wildlife.MossveilDormouse;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** Real server payments and clocks, client poses, save and reopen.
 * Release is an explicit vanilla API compatibility probe. There is no
 * player command here to take an animal away from its current owner. */
public final class BookAndGillsTest extends BuildingGallery {
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    private ServerPlayer p;
    private CofferMimic coffer;
    private MossveilDormouse mouse;
    private UUID keeper,chestId,mouseId;
    private int cid,mid;
    private Vec3 nest,shelf;
    private LifeHistory chestStory,mouseStory;
    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel level){super(level,new GameProfile(new UUID(712,550),"Guest"));}
    }
    private void stand(double x){
        p.teleportTo(level,x,169,3.5,Set.of(),180,23,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void room(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();keeper=p.getUUID();
        for(int x=-5;x<=18;x++)for(int z=-5;z<=8;z++)
            level.setBlock(new BlockPos(x,168,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
        for(int x=-5;x<=5;x++)for(int y=169;y<=172;y++)
            level.setBlock(new BlockPos(x,y,-2),(y==169?Blocks.BOOKSHELF:Blocks.OAK_PLANKS).defaultBlockState(),2);
        for(int x:new int[]{-2,2}){
            level.setBlock(new BlockPos(x,169,-1),Blocks.BARREL.defaultBlockState(),2);
            level.setBlock(new BlockPos(x,170,-1),Blocks.LANTERN.defaultBlockState(),2);
        }
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        stand(.5);
    }
    private int bytes(Mob mob){
        var saved=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,level.registryAccess());
        mob.saveWithoutId(saved);
        var raw=new ByteArrayOutputStream();
        try{NbtIo.write(saved.buildResult(),new DataOutputStream(raw));}
        catch(IOException e){throw new AssertionError(e);}
        return raw.size();
    }
    private void bind(){
        coffer=MonsterContent.COFFER_MIMIC.create(level,EntitySpawnReason.COMMAND);
        mouse=MossveilContent.DORMOUSE.create(level,EntitySpawnReason.COMMAND);
        check(coffer!=null && mouse!=null,"actors");
        // Select a measured lid lift and a double nose twitch from
        // real temperaments. No personality or rapport is injected.
        for(int n=0;n<200;n++){
            var id=new UUID(901_120,n+1);
            if(Temperament.innate(id,PLAYFULNESS)<32 && Temperament.innate(id,CAUTION)<60){
                coffer.setUUID(id);break;
            }
        }
        for(int n=0;n<200;n++){
            var id=new UUID(901_121,n+1);
            if(Temperament.innate(id,PLAYFULNESS)>75 && Temperament.innate(id,CAUTION)<60){mouse.setUUID(id);break;}
        }
        coffer.snapTo(-.36,169,1.0,0,0);coffer.setOnGround(true);coffer.settleHere(0);
        mouse.snapTo(1.36,169,1.0,0,0);mouse.setOnGround(true);mouse.setNoAi(true);
        check(level.addFreshEntity(coffer) && level.addFreshEntity(mouse),"spawn");
        cid=coffer.getId();mid=mouse.getId();chestId=coffer.getUUID();mouseId=mouse.getUUID();
        p.setItemInHand(HAND,new ItemStack(Items.BOOK,64));
        for(int i=0;i<64 && !coffer.tamed();i++)coffer.mobInteract(p,HAND);
        check(coffer.isOwnedBy(p) && coffer.disguised(),"tame coffer");
        var first=Life.history(coffer).last(keeper,FED);
        check(first!=null && first.subject().equals("bound_by_a_book") && first.cost()==1,"binding cost");
        coffer.setHealth(coffer.getMaxHealth()-8);
        p.setItemInHand(HAND,new ItemStack(Items.BOOK,2));
        coffer.mobInteract(p,HAND);
        var mend=Life.history(coffer).last(keeper,FED);
        check(mend.subject().equals("mended_with_pages") && mend.cost()==1 && p.getMainHandItem().getCount()==1,"mend");
        p.setShiftKeyDown(true);
        try{
            coffer.mobInteract(p,HAND);
            check(coffer.staying(),"stay");
            p.setItemInHand(HAND,ItemStack.EMPTY);
            coffer.mobInteract(p,HAND);
        }finally{p.setShiftKeyDown(false);}
        check(Life.history(coffer).last(keeper,SHARED)!=null,"stroked hinge");
        var visitor=new Visitor(level);visitor.snapTo(p.position());visitor.setShiftKeyDown(true);
        coffer.mobInteract(visitor,HAND);
        check(!coffer.belly().stillValid(visitor) && Life.history(coffer).last(visitor.getUUID(),SHARED)==null,
                "visitor credited");
        var before=Life.history(coffer);
        int empty=bytes(coffer);
        coffer.belly().setItem(0,new ItemStack(Items.BOOK));
        int one=bytes(coffer);
        for(int i=0;i<coffer.belly().getContainerSize();i++)
            coffer.belly().setItem(i,new ItemStack(Items.BOOK,64));
        int stacks=bytes(coffer);
        check(one>empty && stacks>one && Life.history(coffer).equals(before),"inventory changed memory");
        System.out.println("GILLS coffer uncompressed NBT empty="+empty+" one_book="+one+
                " slot_delta="+(one-empty)+" 27_stacks="+stacks);
        p.setItemInHand(HAND,new ItemStack(FungalGarden.GILLS,32));
    }
    private void adopt(int lap,int stage){
        if(stage==1 && lap>1){
            mouse.setOrderedToSit(false);mouse.setInSittingPose(false);
            mouse.setTame(false,true);mouse.setOwnerReference(null);
            check(Everyday.ground(mouse).keeper().equals(LifeHistory.NONE) && mouse.welcome(0)==0,
                    "past keeper retained privileges");
            check(Life.history(mouse).last(keeper,FED)!=null,"lost old care");
        }
        var stack=p.getMainHandItem();int count=stack.getCount();
        mouse.mobInteract(p,HAND);
        check(stack.getCount()==count-1 && mouse.isTame()==(stage==3),"feed "+lap+"/"+stage);
        var paid=Life.history(mouse);
        check(paid.ties().size()==1 && paid.memories().size()==(lap-1)*3+stage
                && paid.last(keeper,FED).cost()==1,"unrecorded payment or duplicate identity");
        mouse.mobInteract(p,HAND);
        check(paid.equals(Life.history(mouse)) && stack.getCount()==count-1,"cooldown retried");
        if(stage==3){
            check(mouse.isOwnedBy(p) && mouse.isOrderedToSit() && Everyday.ground(mouse).keeper().equals(keeper)
                    && Everyday.ground(mouse).dish().equals("wildercord:dried_glowcap_gills"),"new ownership");
            System.out.println("GILLS adoption="+lap+" ties="+paid.ties().size()+" memories="+paid.memories().size()
                    +" mouse_nbt="+bytes(mouse));
        }
    }
    private void mend(){
        mouse.setHealth(mouse.getMaxHealth()-3);
        var visitor=new Visitor(level);visitor.snapTo(p.position());
        visitor.setItemInHand(HAND,new ItemStack(FungalGarden.GILLS,4));
        mouse.mobInteract(visitor,HAND);
        check(visitor.getMainHandItem().getCount()==4 && Life.history(mouse).last(visitor.getUUID(),FED)==null,
                "visitor mended");
        mouse.mobInteract(p,HAND);
        check(Life.history(mouse).last(keeper,FED).subject().equals("gills_to_mend")
                && mouse.getHealth()==mouse.getMaxHealth()-1,"owner mend");
        mouse.setNoAi(false);
        p.setItemInHand(HAND,ItemStack.EMPTY);
    }
    private void door(boolean shut){
        for(int x=-2;x<=2;x++)for(int y=169;y<=171;y++)
            level.setBlock(new BlockPos(x,y,2),(shut?Blocks.OAK_PLANKS:Blocks.AIR).defaultBlockState(),2);
    }
    private void stillWaiting(){
        check(Life.history(mouse).last(keeper,RETURN)==null && Life.history(coffer).last(keeper,RETURN)==null,
                "greeting without visible return");
        check(coffer.welcome(0)==0 && mouse.welcome(0)==0 && mouse.attention(0)==0,"phantom pose");
    }
    private boolean peak(MossveilDormouse pet,CofferMimic chest){
        // A playful nose takes two samples. Its head must stay lifted
        // through the quiet interval between them, while the lid rises.
        if(pet.attention(.5F)<.985F || chest.welcome(.5F)<.94F)return false;
        double dx=.5-pet.getX(),dz=3.5-pet.getZ();
        float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
        if(pet.getXRot()>-9 || Math.abs(Mth.wrapDegrees(pet.getYHeadRot()-yaw))>9)return false;
        System.out.println("GILLS client peak lid="+chest.welcome(.5F)+" head="+pet.attention(.5F)
                +" muzzle="+pet.welcome(.5F)+" pitch="+pet.getXRot()+" yaw="+pet.getYHeadRot()+" expected="+yaw);
        return true;
    }
    private void confirm(){
        check(mouse.isOwnedBy(p) && mouse.isOrderedToSit() && mouse.position().distanceToSqr(nest)<.05,
                "dormouse left nest");
        check(coffer.isOwnedBy(p) && coffer.staying() && coffer.position().distanceToSqr(shelf)<.05
                && coffer.disguised() && !coffer.state(WildMonster.WINDUP|WildMonster.ACTING) && coffer.getTarget()==null,
                "attack or movement during welcome");
        for(int i=0;i<coffer.belly().getContainerSize();i++){
            var book=coffer.belly().getItem(i);
            check(book.is(Items.BOOK) && book.getCount()==64,"lost book stack "+i);
        }
        check(Life.history(mouse).last(keeper,RETURN).subject().equals("caught_your_scent")
                && Life.history(coffer).last(keeper,RETURN).subject().equals("heard_the_latch"),"reunion missing");
    }
    @Override protected void record(){
        var server=world.getServer();
        server.runCommand("difficulty normal");
        server(this::room);
        server.waitFor(s->!p.isInvisible(),85);
        server(this::bind);
        for(int lap=1;lap<=4;lap++)for(int stage=1;stage<=3;stage++){
            int n=lap,i=stage;
            server.waitFor(s->MossveilDormouse.clock(level)>=mouse.feedReady(),165);
            server(()->adopt(n,i));
        }
        server.waitFor(s->MossveilDormouse.clock(level)>=mouse.feedReady(),165);
        server(this::mend);
        server.waitFor(s->mouse.isInSittingPose(),100);
        client.waitTicks(24);
        server(()->{stillWaiting();nest=mouse.position();shelf=coffer.position();});
        client.takeScreenshot(TestScreenshotOptions.of("shelf_waiting").disableCounterPrefix());
        server(()->{stand(14.5);door(true);});
        client.waitTicks(185);
        server(()->stand(.5));
        client.waitTicks(40);
        server(()->{stillWaiting();door(false);});
        client.waitFor(mc->mc.level.getEntity(cid) instanceof CofferMimic chest
                && mc.level.getEntity(mid) instanceof MossveilDormouse dormouse
                && peak(dormouse,chest),85);
        client.takeScreenshot(TestScreenshotOptions.of("shelf_homecoming").disableCounterPrefix());
        client.waitTicks(6);
        client.takeScreenshot(TestScreenshotOptions.of("shelf_listening").disableCounterPrefix());
        server(()->{
            confirm();
            mouseStory=Life.history(mouse);chestStory=Life.history(coffer);
            System.out.println("GILLS reunion mouse="+mouseStory.last(keeper,RETURN)
                    +" chest="+chestStory.last(keeper,RETURN));
        });
        client.waitTicks(62);
        server(()->{
            check(mouse.welcome(.5F)==0 && coffer.welcome(.5F)==0 && mouse.attention(.5F)==0,"stuck welcome");
            confirm();
        });
        client.waitFor(mc->mc.level.getEntity(mid) instanceof MossveilDormouse dormouse
                && dormouse.attention(.5F)==0 && dormouse.welcome(.5F)==0
                && mc.level.getEntity(cid) instanceof CofferMimic chest && chest.welcome(.5F)==0,40);
        client.takeScreenshot(TestScreenshotOptions.of("shelf_settled").disableCounterPrefix());
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(mouseId)!=null && s.overworld().getEntity(chestId)!=null,480);
            server.runOnServer(s->{
                level=s.overworld();p=s.getPlayerList().getPlayer(keeper);
                mouse=(MossveilDormouse)level.getEntity(mouseId);coffer=(CofferMimic)level.getEntity(chestId);
                check(mouseStory.equals(Life.history(mouse)) && chestStory.equals(Life.history(coffer)),"lost memories");
                check(mouse.welcome(.5F)==0 && coffer.welcome(.5F)==0 && mouse.attention(.5F)==0,"replayed welcome");
                confirm();
                System.out.println("GILLS reloaded "+mouseId+" and "+chestId+" after four adoptions");
            });
        }
    }
}
