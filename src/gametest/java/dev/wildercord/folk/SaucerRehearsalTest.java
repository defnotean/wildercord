package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.wildlife.SakuraVillager;
import dev.wildercord.wildlife.ShrineCatContent;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.WardFolk;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerBook.Seat.YUKI;
import static net.minecraft.core.Direction.UP;
import static net.minecraft.world.InteractionHand.*;

/** Controlled counter with one actual working Tea Master and no cat.
 * The receipt alone is seeded. The two guardian suites obtain theirs
 * from real trials. This one checks separate consent and release. */
public final class SaucerRehearsalTest extends CrewWalkTest {
    private static final BlockPos TABLE=new BlockPos(0,169,0);
    private UUID worker,person;
    private Visit note(){return SaucerTable.read(user()).at(YUKI);}
    private SakuraVillager master(){return (SakuraVillager)level.getEntity(worker);}
    private void prepare(){
        var f=WardFolk.ALL.stream().filter(m->m.story()!=null && m.story().gift()==Keepsake.PORCELAIN)
            .findFirst().orElseThrow();
        var ward=f.house().at(0,16);
        int x=ward.getX(),z=ward.getZ();
        street("tray_invitation",x-26,z-26,x+26,z+26);
        time(4100);
        loaded(x,0,z);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            check(Postbag.grant(p,YUKI.gift),"seed");
            p.setGameMode(GameType.SPECTATOR);
        });
        meet(f.name(),"saucer_teacher_letter",a->a.ward()==f);
        pick(0);pick(0);pick(4);pick(0);pick(0);
        server(()->check(note()!=null && note().step()==Step.ASKED,"consent"));
        leave();
        square("tea_counter",12);
        server(()->{
            var p=user();
            var bag=p.getInventory();
            p.setGameMode(GameType.SURVIVAL);
            int i=0;
            while(i<36 && !bag.getItem(i).is(Postbag.CASE))i++;
            check(i<36,"satchel");
            p.setItemInHand(OFF_HAND,bag.removeItem(i,1));
            bag.setSelectedSlot(7);
            bag.setItem(7,new ItemStack(Items.BOWL));
            bag.setItem(12,new ItemStack(Items.BRICK));
            p.teleportTo(level,.5,169,2.13,Set.<Relative>of(),180,37,false);
            var host=ShrineCatContent.SAKURA_VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
            host.configure(SakuraVillager.TEA_MASTER);
            host.setPersistenceRequired();
            host.snapTo(.5,169,-1.43,0,0);
            level.setBlock(TABLE.north(3),Blocks.CAULDRON.defaultBlockState(),3);
            check(level.addFreshEntity(host),"teacher");
            worker=host.getUUID();
            person=Life.identity(host);
            check(SaucerTeacher.place(host)==YUKI,"role");
            p.inventoryMenu.broadcastChanges();
        });
        client.runOnClient(mc->{mc.player.getInventory().setSelectedSlot(7);mc.options.keyShift.setDown(true);});
        client.waitFor(mc->mc.level.hasChunkAt(TABLE) && !mc.level.getBlockState(TABLE.below()).isAir(),180);
        client.waitTicks(12);
    }
    private void use(){
        server(()->{
            var p=user();
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(TABLE),UP,TABLE.below(),false);
            check(p.isSecondaryUseActive() && p.isShiftKeyDown() && p.onGround(),"kneel");
            check(UseBlockCallback.EVENT.invoker().interact(p,level,MAIN_HAND,hit).consumesAction(),"tray");
        });
    }
    private void request(){
        use();
        server(()->check(SaucerTray.frame(user())==null && note().step()==Step.ASKED,"presence is not consent"));
        client.runOnClient(mc->mc.options.keyShift.setDown(false));
        client.waitTicks(5);
        server(()->{
            var p=user();
            var m=master();
            p.setItemInHand(MAIN_HAND,new ItemStack(Items.FEATHER));
            check(m!=null && new SaucerTeacher(m,p).available(YUKI),"on duty "+m);
            check(UseEntityCallback.EVENT.invoker().interact(p,level,MAIN_HAND,m,null).consumesAction(),"letter");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(3);picture("saucer_worker_consent");pick(0);
        var input=client.getInput();
        try{input.pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(2);}
        finally{input.releaseKey(InputConstants.KEY_ESCAPE);}
        server(()->user().setItemInHand(MAIN_HAND,new ItemStack(Items.BOWL)));
        client.runOnClient(mc->{
            mc.player.setYRot(180);
            mc.player.setXRot(37);
            mc.options.keyShift.setDown(true);
        });
        client.waitTicks(7);
    }
    private void listen(){
        use();
        server(()->{
            var p=user();
            check(SaucerTray.visiting(p,worker) && !Knock.free(p,master()),"one active guest");
            check(new SaucerTeacher(master(),p).available(YUKI),"teacher remained eligible");
            check(!Knock.reserve(p,master(),5),"no competing request");
        });
        client.waitFor(mc->SaucerTray.frame(mc.player)!=null,62);
        client.waitTicks(11);
        picture("saucer_still_teacher");
        world.getServer().waitFor(s->SaucerTray.frame(user())!=null && SaucerTray.frame(user()).phase()==1,48);
        var eye=world.getServer().computeOnServer(s->master().getEyePosition());
        client.runOnClient(mc->{
            var d=eye.subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
        world.getServer().waitFor(s->note().step()==Step.SEEN,60);
        server(()->{
            var p=user();
            var guest=note().met().orElseThrow();
            check(guest.kind()==Guest.REHEARSAL && guest.who().equals(person),"truthful substitute "+guest);
            check(!SaucerTray.visiting(p,worker) && Knock.free(p,master()),"cleared");
            check(p.getInventory().getItem(12).isEmpty(),"brick");
            var memory=Life.history(master()).last(Life.identity(p),LifeHistory.Event.TRAINED);
            check(memory!=null && memory.subject().equals("saucer.yuki.rehearsal"),"practice");
            System.out.println("SAUCER teacher rehearsal freed the guest and preserved the worker "+guest);
        });
        picture("saucer_after_teacher");
    }
    @Override protected void record(){
        try{prepare();request();listen();}
        finally{client.runOnClient(mc->mc.options.keyShift.setDown(false));}
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null,320);
            client.waitTicks(33);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(master()!=null && Life.identity(master()).equals(person),"same worker");
                check(note().met().orElseThrow().kind()==Guest.REHEARSAL && SaucerTray.frame(user())==null,"saved account");
            });
        }
    }
}
