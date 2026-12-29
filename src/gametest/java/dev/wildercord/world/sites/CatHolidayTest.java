package dev.wildercord.world.sites;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.CatErrands.*;
import static dev.wildercord.world.sites.oathhold.CatInTheBasket.*;
import static dev.wildercord.world.sites.oathhold.NineLives.*;
import static java.lang.Math.*;

/** Pith's actual supper, a cancelled sip, a finished drink, the owner's
 * choice to share, a later hive tip and a restart. Test furniture is an
 * empty hive, filled only after the quiet case. */
public final class CatHolidayTest extends BasketWalkTest {
    private BlockPos hive;
    private long first;
    private void faceHive(float pitch){
        var p=user();
        var here=Vec3.atBottomCenterOf(lane.local(0,170,-3));
        var aim=Vec3.atCenterOf(hive).subtract(here);
        float yaw=(float)toDegrees(atan2(-aim.x,aim.z));
        p.teleportTo(level,here.x,here.y,here.z,Set.of(),yaw,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);
    }
    private void hold(int ticks){
        var input=client.getInput();
        try{input.pressKey(o->o.keyUse);client.waitTicks(ticks);}
        finally{input.releaseKey(o->o.keyUse);}
    }
    private void drink(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            hive=lane.local(0,171,0);
            faceHive(-44);
            p.getFoodData().setFoodLevel(12);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.HONEY_BOTTLE));
        });
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.HONEY_BOTTLE),84);
        client.waitTicks(9);
        hold(8);client.waitTicks(11);
        server(()->{
            check(user().getMainHandItem().is(Items.HONEY_BOTTLE),"drank on early release");
            check(outings(user(),PITH)==0 && !helps(user(),PITH),"credited an interrupted drink");
        });
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        try{
            hold(44);
            client.waitFor(mc->cue(mc.player)>0,72);
            first=client.computeOnClient(mc->cue(mc.player));
            check((first&15)==(8|PITH.ordinal()),"wrong kitten on the shoulder");
            client.waitTicks(8);
            picture("pith_label");
        }finally{client.runOnClient(mc->mc.options.setCameraType(old));}
        server(()->{
            var p=user();
            check(outings(p,PITH)==1 && outings(p,SKIP)==0 && !helps(p,PITH),"unshared private story");
            check(p.getInventory().countItem(Items.GLASS_BOTTLE)>=1,"missing empty glass");
            check(giftDay(p)==Long.MIN_VALUE,"morning present on a walk");
        });
    }
    private void report(){
        var f=WashDay.ALL.get(lane.id());
        meet(f.name(),"pith_window",m->m.washer()==f);
        pick(3);picture("pith_twins");
        pick(1);
        server(()->check(!helps(user(),PITH),"quiet choice started coaching"));
        pick(0);pick(3);pick(0);
        server(()->{
            var p=user();var keeper=resident(f);
            check(helps(p,PITH) && !helps(p,SKIP),"lesson did not stay with Pith");
            check(Life.history(keeper).memories().stream().filter(m->m.other().equals(Life.identity(p))
                && m.what()==LifeHistory.Event.SHARED && m.subject().equals("laundry.pith")).count()==1,
                "resident heard the story twice");
        });
        leave();
        client.waitTicks(10);
    }
    private void honey(){
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            faceHive(3);
            level.setBlock(hive,Blocks.BEEHIVE.defaultBlockState(),2);
        });
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(hive),123);
        client.waitTicks(24);
        server(()->{
            check(cue(user())==0,"signalled an empty comb");
            level.setBlock(hive,Blocks.BEEHIVE.defaultBlockState()
                .setValue(BeehiveBlock.HONEY_LEVEL,BeehiveBlock.MAX_HONEY_LEVELS),2);
        });
        client.waitFor(mc->cue(mc.player)>0 && cue(mc.player)!=first,99);
        long tip=client.computeOnClient(mc->cue(mc.player));
        check((tip&15)==PITH.ordinal(),"habit used the wrong pose");
        picture("pith_full");
        client.waitTicks(72);
        server(()->{
            check(cue(user())==tip,"repeated warning");
            check(level.getBlockState(hive).getValue(BeehiveBlock.HONEY_LEVEL)==5,"cat drained hive");
            check(outings(user(),PITH)==1 && giftDay(user())==Long.MIN_VALUE,"walk changed the gift");
            System.out.println("CANAL Pith finished drink, remembered keeper, quiet then listening, hive untouched");
        });
        call("home");
        client.waitFor(mc->pet(mc.player)==null && cue(mc.player)==0,80);
        call("pith");
        server(()->{faceHive(-48);check(helps(user(),PITH) && pet(user())==PITH,"lost the lesson");});
    }
    @Override protected void record(){
        open(PITH);supper(PITH,false,false);bowl(PITH,false);
        drink();report();honey();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && pet(mc.player)==PITH,367);
            client.waitTicks(22);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(helps(p,PITH) && outings(p,PITH)==1 && trust(p)==PITH.bit(),"lost lesson on reload");
                check(cue(p)==0 && giftDay(p)==Long.MIN_VALUE,"replayed a transient pose or morning gift");
            });
        }
    }
}
