package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.ocean.OceanItems;
import dev.wildercord.ocean.SovereignAltarBlockEntity;
import dev.wildercord.ocean.ThalassorBoss;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.ocean.AbyssalCitadelPiece;
import dev.wildercord.world.sites.water.LighthousePiece;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.EsraLog.Step.*;
import static dev.wildercord.folk.RoadCompany.*;

/** A real citadel and light with a controlled shore. The fixture
 * transfers the visitor between scenes and scripts one lethal hit.
 * The oars, lever, zoom, pulse count, submersion and air reserve are
 * exercised on the live server rather than by setting a story flag. */
public final class EsraJourneyTest extends CrewWalkTest {
    private static final WardFolk SAILOR=WardFolk.ALL.stream().filter(f->f.story()!=null &&
        f.story().gift()==Keepsake.HORN).findFirst().orElseThrow();
    private static final BlockPos BED=SAILOR.house().at(0,16).offset(0,169,0);
    private UUID esra,watchman;
    private BlockPos porch,water,lamp,lever;
    private Quilt quilt;
    private long proofs;
    private EsraLog stored;
    private int selection,pearls;
    private EsraLog state(){return EsraSignal.log(user());}
    private Villager worker(){return (Villager)level.getEntity(watchman);}
    private void move(Vec3 at,Vec3 see){
        var p=user();
        var look=see.subtract(at.add(0,p.getEyeHeight(),0));
        p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-look.x,look.z)),
            (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
    }
    private void returnTo(BlockPos at,UUID whom){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            move(Vec3.atBottomCenterOf(at.south(3).above(2)),Vec3.atCenterOf(at));
        });
        world.getServer().waitFor(s->level.getEntity(whom)!=null,180);
        client.waitTicks(17);
    }
    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
    }



    private void trench(){
        world.getServer().runCommand("difficulty normal");
        mount("third_wave",new AbyssalCitadelPiece(0,0,0,Direction.SOUTH),AbyssalCitadelPiece.BASE);
        server(()->{
            var at=BlockPos.containing(pos(47,AbyssalCitadelPiece.BASE+2,32));
            var altar=(SovereignAltarBlockEntity)level.getBlockEntity(at);
            check(altar!=null && altar.getBossUuid()!=null,"sovereign altar");
            var boss=(ThalassorBoss)level.getEntity(altar.getBossUuid());
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            move(pos(47,7,28),boss.getEyePosition());
            check(!boss.isNoAi() && boss.isAlive() && !Keepsake.HORN.earned(Postbag.record(p)),"sighting");
            boss.setHealth(1);
            check(boss.hurtServer(level,level.damageSources().playerAttack(p),700) && !boss.isAlive(),"last blow");
            check(Keepsake.HORN.earned(Postbag.record(p)) && Postbag.held(Postbag.find(p))==Keepsake.HORN,"personal horn");
            proofs=Postbag.record(p);
            // Pick up a real share of the loose drops. Keep the heart
            // pearl for the altar. Never substitute one for the other.
            var loose=level.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(15),
                e->e.isAlive() && e.getItem().is(OceanItems.ABYSSAL_PEARL));
            check(!loose.isEmpty(),"Abyssal Pearl drop");
            var jewel=loose.getFirst();
            move(jewel.position(),Vec3.atCenterOf(at));
            jewel.setNoPickUpDelay();
            jewel.playerTouch(p);
            pearls=p.getInventory().countItem(OceanItems.ABYSSAL_PEARL);
            check(pearls>0,"pearl in pack");
            p.setGameMode(GameType.SPECTATOR);
        });
        world.getServer().runCommand("difficulty peaceful");
    }
    private void ward(){
        int x=BED.getX(),z=BED.getZ();
        street("prickly_pear",x-26,z-26,x+26,z+26);
        time(4800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->esra=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(BED).inflate(30),
            c->c.ward()==SAILOR).getFirst().getUUID());
    }
    private void wake(String name){
        returnTo(BED,esra);
        meet(SAILOR.name(),"esra_"+name,c->c.ward()==SAILOR);
    }


    private void choose(){
        wake("glass");
        pick(0);pick(0);pick(4);
        picture("esra_two_signals");
        pick(1);
        server(()->{
            quilt=Quilt.read(user());
            check(!quilt.turned(Keepsake.HORN) && EsraSignal.earned(user()) && state()==null,"private before consenting");
        });
        picture("esra_disclosure");
        pick(0);
        server(()->check(!state().waves() && state().call()==Call.THREE && state().step()==ASK,"own decision"));
        leave();
    }

    /** Only the test coast is prepared. The gallery, frame, lever,
     * lamp, apron, resident and way up are the actual structure. */
    private void coastLight(){
        var tower=new LighthousePiece(0,0,0,Direction.SOUTH);
        mount("esra_lamp",tower,LighthousePiece.BASE);
        server(()->{
            porch=BlockPos.containing(pos(6,LighthousePiece.BASE+1,2));
            lamp=tower.lampPosition();
            lever=BlockPos.containing(pos(6,LighthousePiece.GALLERY+1,7));
            water=lamp.below(23).north(24);
            for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++)for(int h=-5;h<=0;h++){
                var cell=water.offset(x,h,z);
                level.setBlock(cell,(h== -5 || Math.abs(x)==7 || Math.abs(z)==7?
                    Blocks.PRISMARINE:Blocks.WATER).defaultBlockState(),2);
            }
            var people=level.getEntitiesOfClass(Villager.class,new AABB(porch).inflate(12),
                v->RoadHand.look(v)==RoadHand.LIGHTKEEPER);
            check(people.size()==1,"keeper "+porch);
            watchman=people.getFirst().getUUID();
            var outward=net.minecraft.core.Direction.Plane.HORIZONTAL.stream()
                    .filter(d->lamp.relative(d,4).below(22).equals(porch)).findFirst().orElseThrow();
            check(lever.equals(EsraTower.switchAt(lamp,outward)),"lever on wrong side "+lever+" from "+porch);
            Watch post=EsraTower.find(worker(),level);
            check(post!=null && post.lamp().equals(lamp) && !EsraTower.lit(level,lamp),
                "watch on dark gallery "+post+" at "+lamp+" home "+worker().getHomePosition()+" porch "+porch+
                " holder "+worker().position()+" lamp "+level.getBlockState(lamp)+" below "+level.getBlockState(lamp.below())+
                " crown "+level.getBlockState(lamp.above(3))+" switch "+level.getBlockState(lever)+
                " threshold "+level.getBlockState(porch.relative(outward.getClockWise()))+
                " and "+level.getBlockState(porch.relative(outward.getCounterClockWise())));
            var bag=user().getInventory();
            check(bag.getItem(6).isEmpty() && bag.getItem(7).isEmpty(),"pack");
            bag.setItem(6,new ItemStack(Items.SPYGLASS));
            bag.setItem(7,new ItemStack(Items.FEATHER));
        });
        client.waitTicks(8);
    }
    private void face(Villager m){
        var p=user();
        var mid=m.position();
        var a=trip(m);
        int start=a==null?0:2+(int)Math.round(Math.atan2(a.stop().getX()+.5-mid.x,
            a.stop().getZ()+.5-mid.z)*4/Math.PI);
        // A person can be standing in a doorway on a path block.
        // Pick a separate, supported and unobstructed visitor position.
        for(int r:new int[]{2,3,1})for(int i:new int[]{0,4,-1,1,-2,2,3,5}){
            double angle=(i+start)*Math.PI/4;
            var see=mid.add(r*Math.sin(angle),0,r*Math.cos(angle));
            for(double y:new double[]{Math.rint(mid.y),Math.floor(mid.y),Math.floor(mid.y)+1,
                    Math.rint(mid.y)-1,Math.rint(mid.y)-.0625,mid.y}){
                var feet=new Vec3(see.x,y,see.z);
                var box=p.getBoundingBox().move(feet.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.16,0)))continue;
                if(level.getBlockState(BlockPos.containing(feet.add(0,-.14,0))).is(Blocks.CAMPFIRE))continue;
                move(feet,mid.add(0,1.13,0));
                if(near(p,m))return;
            }
        }
        throw new AssertionError("no view of "+mid);
    }



    private void talk(){
        returnTo(porch,watchman);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(7);
            var v=worker();
            face(v);
            check(RoadReplies.freeToTalk(v,p),"idle keeper");
            var menu=RoadVoice.find(v).page(p,0,FolkTalk.book(p)).menu();
            selection=-1;
            for(int i=0;i<menu.size();i++)if(menu.get(i).next()==EsraLookout.OPEN)selection=i;
            check(selection>=0 && menu.size()<=6 && FolkTalk.greet(p,v),"watch invitation "+menu);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(selection);
    }
    private void glass(){
        server(()->user().getInventory().setSelectedSlot(6));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(6));
        client.waitTicks(5);
        server(()->check(user().getMainHandItem().is(Items.SPYGLASS),"lens"));
    }
    private void raise(){
        client.runOnClient(mc->{
            mc.options.keyUse.setDown(true);
            mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);
        });
        world.getServer().waitFor(s->user().isUsingItem() && user().getUseItem().is(Items.SPYGLASS),48);
    }
    private void lower(){
        client.runOnClient(mc->mc.options.keyUse.setDown(false));
        world.getServer().waitFor(s->!user().isUsingItem(),48);
        client.waitTicks(4);
    }
    private void inspect(){
        talk();
        pick(1);
        picture("esra_log");
        pick(0);pick(0);
        server(()->check(state().step()==LIGHT && state().watch().host().equals(Life.identity(worker())),"registered"));
        closePage();
        server(()->{
            Vec3 eye=Vec3.atBottomCenterOf(lamp.east(2));
            move(eye,Vec3.atCenterOf(lamp));
        });
        glass();
        raise();client.waitTicks(18);lower();
        server(()->{
            check(state().step()==LIGHT,"dark lamp gave credit");
            var block=level.getBlockState(lever);
            var hit=new BlockHitResult(Vec3.atCenterOf(lever),Direction.UP,lever,false);
            check(block.is(Blocks.LEVER) && block.useWithoutItem(level,user(),hit).consumesAction(),"original lever");
        });
        client.waitTicks(7);
        picture("esra_gallery");
        server(()->check(EsraTower.lit(level,lamp) && EsraTower.byLamp(user(),state().watch())!=null,"gallery sight"));
        raise();client.waitTicks(18);lower();
        server(()->check(state().step()==WATCH,"lamp"));
    }

    private void offshore(){
        server(()->{
            var at=Vec3.atBottomCenterOf(water).add(0,.82,0);
            var boat=EntityTypes.SPRUCE_BOAT.create(level,EntitySpawnReason.EVENT);
            boat.snapTo(at,0,0);
            move(at,Vec3.atCenterOf(lamp.above(5)));
            check(level.addFreshEntity(boat) && user().startRiding(boat,true,true),"boat");
        });
        client.waitFor(mc->mc.player.isPassenger(),60);
        client.waitTicks(17);
        client.runOnClient(mc->{mc.player.setYRot(0);mc.player.setXRot(-46F);});
        client.waitTicks(5);
        server(()->{
            var p=user();var site=state().watch();
            check(EsraTower.afloat(p,site)!=null,"afloat "+p.position());
            check(EsraTower.offshore(p,site)!=null,"gallery visibility "+p.position()+" "+p.getViewVector(1));
        });
        raise();client.waitTicks(22);lower();
        server(()->check(state().step()==WATCH,"sunlight counted"));
        time(13300);
        picture("esra_night");
        raise();client.waitTicks(25);lower();
        server(()->check(state().step()==WATCH,"one long hold is a single flash"));
        raise();client.waitTicks(12);lower();
        server(()->check(state().step()==WATCH,"short count"));
        raise();client.waitTicks(12);lower();
        server(()->{
            check(state().step()==DIVE && state().mark().water().distSqr(water)<=4,"three distinct flashes");
            user().stopRiding();
        });
        client.waitFor(mc->!mc.player.isPassenger(),64);
    }

    private void putUnder(){
        var at=Vec3.atBottomCenterOf(water.east(2).below(4));
        move(at,at.add(.05,8,0));
    }
    private void dive(){
        server(()->{
            putUnder();
            level.setBlock(water.east(2),Blocks.STONE.defaultBlockState(),3);
        });
        client.waitTicks(9);
        server(()->{
            check(user().isEyeInFluid(FluidTags.WATER),"submerged");
            check(EsraTower.under(user(),state())==null,"under a roof");
            check(EsraGlass.opening(level,BlockPos.containing(user().getEyePosition()))!=null,"clear side column");
        });
        raise();client.waitTicks(17);lower();
        server(()->{
            check(state().step()==DIVE,"credited a blocked dive");
            level.setBlock(water.east(2),Blocks.WATER.defaultBlockState(),3);
        });
        client.waitTicks(6);
        picture("esra_underwater");
        raise();client.waitTicks(18);
        server(()->check(state().step()==RISE && state().mark().depth()>0,"actual depth "+state()));
        try{
            client.runOnClient(mc->mc.options.keyJump.setDown(true));
            world.getServer().waitFor(s->state().step()==RETURN,120);
            server(()->check(!user().isEyeInFluid(FluidTags.WATER),"surfaced"));
        }finally{
            client.runOnClient(mc->mc.options.keyJump.setDown(false));
            lower();
        }
        world.getServer().runCommand("time add 15800");
        talk();
        pick(0);
        picture("esra_keeper");
        server(()->check(state().step()==HOME,"keeper confirmation"));
        leave();
    }

    private void learn(){
        wake("review");
        pick(4);
        server(()->check(state().step()==HOME,"Esra knows nothing yet"));
        pick(0);
        picture("esra_account");
        server(()->{
            check(state().step()==TOLD && !state().full(),"hearing is not payment");
            var bag=user().getInventory();
            check(bag.countItem(OceanItems.ABYSSAL_PEARL)==pearls,"missing drop");
            for(int i=0;i<36;i++)if(bag.getItem(i).is(OceanItems.ABYSSAL_PEARL))
                bag.getItem(i).set(DataComponents.CUSTOM_NAME,Component.literal("Kept aside"));
        });
        pick(0);pick(0);
        server(()->{
            var bag=user().getInventory();
            check(bag.countItem(OceanItems.ABYSSAL_PEARL)==pearls && !state().full(),"modified pearl");
            for(int i=0;i<36;i++)if(bag.getItem(i).is(OceanItems.ABYSSAL_PEARL))
                bag.getItem(i).remove(DataComponents.CUSTOM_NAME);
        });
        pick(0);pick(0);pick(0);
        picture("esra_setting");
        server(()->{
            check(state().step()==KNOWN && state().full() && state().last().isEmpty(),"trained");
            check(user().getInventory().countItem(OceanItems.ABYSSAL_PEARL)==pearls-1,"only one pearl");
        });
        leave();
    }

    private void emergency(){
        returnTo(porch,watchman);
        server(()->{
            var p=user();
            var bag=p.getInventory();
            p.setGameMode(GameType.SURVIVAL);
            putUnder();
            int at=0;
            while(at<36 && !bag.getItem(at).is(Postbag.CASE))at++;
            check(at<36 && p.getOffhandItem().isEmpty(),"satchel");
            p.setItemInHand(InteractionHand.OFF_HAND,bag.removeItem(at,1));
        });
        glass();
        shift(true);
        client.waitTicks(4);
        try{
            server(()->user().setAirSupply(118));
            raise();client.waitTicks(17);
            server(()->check(state().full() && user().getAirSupply()<119,"crouch held in advance"));
            shift(false);
            client.waitTicks(7);
            shift(true);
            world.getServer().waitFor(s->!state().full(),34);
            server(()->{
                var entry=state().last().orElseThrow();
                check(entry.listeners()==0 && user().getAirSupply()>entry.air()+65,"real air reserve");
                check(state().uses()==1 && state().told()==0,"private use");
                user().setAirSupply(99);
            });
            shift(false);
            client.waitTicks(5);
            shift(true);
            client.waitTicks(15);
            server(()->check(state().uses()==1 && user().getAirSupply()<=99,"free breath"));
        }finally{
            shift(false);
            lower();
        }
        server(()->{
            var p=user();
            var item=p.getOffhandItem();
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            check(p.getInventory().add(item),"keep satchel");
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void shift(boolean on){client.runOnClient(mc->mc.options.keyShift.setDown(on));}

    private void tell(){
        wake("alive");
        pick(4);pick(0);
        picture("esra_where");
        server(()->check(state().hears(ESRA) && !state().hears(KEEPER),"private confidence"));
        leave();
        long due=world.getServer().computeOnServer(s->level.getGameTime()+1201);
        world.getServer().runCommand("time add 24000");
        world.getServer().runCommand("tick sprint 1202t");
        world.getServer().waitFor(s->level.getGameTime()>=due,1360);
        world.getServer().runCommand("tick sprint stop");
        talk();pick(0);
        server(()->{
            check(state().hears(KEEPER) && !state().full(),"watch record");
            user().getInventory().setItem(19,new ItemStack(Items.COPPER_INGOT,2));
        });
        picture("esra_alone");
        pick(0);pick(1);pick(0);
        picture("esra_recharged");
        server(()->{
            stored=state();
            check(stored.full() && stored.told()==3 && stored.uses()==1,"one refill");
            check(user().getInventory().getItem(19).getCount()==1,"copper");
            check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt),"original horn");
            System.out.println("ESRA real gallery, three flashes, depth, pearl, underwater air, one refill "+stored);
        });
        closePage();
    }
    @Override protected void record(){
        trench();
        ward();
        choose();
        coastLight();
        inspect();
        offshore();
        dive();
        learn();
        emergency();
        tell();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(Keepsake.HORN),340);
            client.waitTicks(36);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(stored.equals(state()),"notebook");
                check(worker()!=null && state().watch().host().equals(Life.identity(worker())),"keeper");
                check(user().getInventory().countItem(OceanItems.ABYSSAL_PEARL)==pearls-1,"spent pearl");
                check(user().getInventory().getItem(19).getCount()==1,"spent copper");
                check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt),"receipt");
            });
        }
    }
}
