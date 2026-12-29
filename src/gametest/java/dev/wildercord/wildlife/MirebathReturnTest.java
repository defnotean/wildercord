package dev.wildercord.wildlife;

import dev.wildercord.folk.Life;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** The adult settles by itself. Only the parents' breeding intent is
 * staged. Birth, carrier choice and the whole bath run on their clocks. */
public final class MirebathReturnTest extends BuildingGallery {
    private MirebathCapybara host,first,second,helper,young,adult;
    private UUID visitor,bather,seat,baby;
    private ServerPlayer p;
    private MirebathDays before;
    private int identifier;
    private long left,rideTime;
    private float startHealth;

    private void stand(double x,double z){
        p.teleportTo(level,x,169,z,Set.of(),180,22,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void pool(boolean full){
        for(int x=0;x<=1;x++)for(int z=0;z<=2;z++)
            level.setBlock(new BlockPos(x,169,z),(full?Blocks.WATER:Blocks.AIR).defaultBlockState(),2);
    }
    private void pen(int x0,int end){
        for(int x=x0-1;x<=x0+2;x++)for(int z=-1;z<=end+1;z++)
            if(x==x0-1 || x==x0+2 || z== -1 || z==end+1)
                for(int y=169;y<=171;y++)level.setBlock(new BlockPos(x,y,z),Blocks.GLASS.defaultBlockState(),2);
    }
    private MirebathCapybara spawn(double x,double z){
        var animal=CapybaraContent.MIREBATH_CAPYBARA.create(level,EntitySpawnReason.COMMAND);
        check(animal!=null,"capybara");
        animal.snapTo(x,169,z,0,0);animal.setOnGround(true);
        check(level.addFreshEntity(animal),"spawn");
        return animal;
    }
    private void yard(){
        for(int x=-4;x<15;x++)for(int z=-4;z<=8;z++)
            level.setBlock(new BlockPos(x,168,z),Blocks.MOSS_BLOCK.defaultBlockState(),2);
        pen(0,2);pen(8,1);pool(true);
        p=level.getServer().getPlayerList().getPlayers().getFirst();visitor=p.getUUID();
        p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();
        stand(.5,5.5);
        host=spawn(.5,.5);bather=host.getUUID();identifier=host.getId();
        startHealth=host.getMaxHealth()-5;host.setHealth(startHealth);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.APPLE,2));
    }
    private void apple(){
        var server=world.getServer();
        server.waitFor(s->host.bathing() && !p.isInvisible(),250);
        server(()->stand(.5,2.5));
        client.waitFor(mc->mc.level.getEntity(identifier) instanceof MirebathCapybara c && c.bathing()
                && mc.player.isInWater() && mc.player.distanceToSqr(c)<8,110);
        client.runOnClient(mc->{
            var c=mc.level.getEntity(identifier);
            mc.gameMode.interact(mc.player,c,new EntityHitResult(c,c.getBoundingBox().getCenter()),InteractionHand.MAIN_HAND);
        });
        server.waitFor(s->host.wearsApple(),68);
        server(()->{
            check(p.getMainHandItem().getCount()==1 && Life.history(host).last(visitor,GIFT).cost()==1,
                    "apple payment");
            host.mobInteract(p,InteractionHand.MAIN_HAND);
            check(p.getMainHandItem().getCount()==1,"second apple");
            p.addEffect(new MobEffectInstance(MobEffects.POISON,450,0));
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER,450,0));
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA,450,0));
        });
        client.waitTicks(10);
        client.takeScreenshot(TestScreenshotOptions.of("mirebath_gift").disableCounterPrefix());
        server.waitFor(s->Life.history(host).last(visitor,SHARED)!=null
                && Life.history(p).last(bather,HELP)!=null,115);
        server(()->{
            check(!p.hasEffect(MobEffects.POISON) && !p.hasEffect(MobEffects.HUNGER) && !p.hasEffect(MobEffects.NAUSEA)
                    && p.hasEffect(MobEffects.REGENERATION),"bath effects");
            check(host.days().pool().isPresent() && host.days().lingered(),"did not remember this bath");
            before=host.days();left=level.getGameTime();
            stand(8.9,3.8);
        });
    }
    private void family(){
        var server=world.getServer();
        server(()->{
            helper=spawn(9.45,1.48);
            first=spawn(8.48,.47);second=spawn(9.47,.47);
            first.setInLove(p);second.setInLove(p);
        });
        server.waitFor(s->{
            var found=level.getEntitiesOfClass(MirebathCapybara.class,first.getBoundingBox().inflate(4),
                    MirebathCapybara::isBaby);
            if(found.isEmpty())return false;
            young=found.getFirst();
            return Life.history(young).raisedBy(first.getUUID()) && Life.history(young).raisedBy(second.getUUID());
        },225);
        server.waitFor(s->young.getVehicle() instanceof MirebathCapybara && young.days().carried(),345);
        server(()->{
            adult=(MirebathCapybara)young.getVehicle();seat=adult.getUUID();baby=young.getUUID();
            check(adult!=helper && (adult==first || adult==second),"ignored both parents");
            check(Life.history(young).last(seat,SHARED).subject().equals("napped_on_your_back")
                    && Life.history(adult).last(baby,SHARED).subject().equals("carried_a_little_one"),"no shared ride");
            rideTime=young.days().ride();
            check(rideTime>0 && level.getGameTime()-rideTime>=80,"instant ride credit");
            System.out.println("MIREBATH natural birth="+baby+" parent="+seat+" rideAt="+rideTime);
        });
        client.takeScreenshot(TestScreenshotOptions.of("mirebath_parent").disableCounterPrefix());
        server.waitFor(s->level.getGameTime()-left>=200,92);
    }
    @Override protected void record(){
        server(this::yard);
        apple();
        family();
        server(()->stand(.5,2.5));
        client.waitFor(mc->mc.level.getEntity(identifier) instanceof MirebathCapybara c && c.notice(.5F)>.5F,103);
        client.takeScreenshot(TestScreenshotOptions.of("mirebath_recognised").disableCounterPrefix());
        world.getServer().waitFor(s->Life.history(host).last(visitor,RETURN)!=null,103);
        server(()->{
            check(host.days().equals(before),"reset clock or doubled extension");
            check(Life.history(p).last(bather,RETURN).subject().equals("same_pool"),"no return");
            System.out.println("MIREBATH before save "+before+" at "+level.getGameTime());
        });
    }
    private void locate(){
        var server=world.getServer();
        server.waitFor(s->s.overworld().getEntity(bather)!=null && s.overworld().getEntity(baby)!=null
                && s.overworld().getEntity(seat)!=null && s.getPlayerList().getPlayer(visitor)!=null,515);
        server.runOnServer(s->{
            level=s.overworld();p=s.getPlayerList().getPlayer(visitor);
            host=(MirebathCapybara)level.getEntity(bather);
            young=(MirebathCapybara)level.getEntity(baby);
            adult=(MirebathCapybara)level.getEntity(seat);
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        TestWorldSave drained;
        try(var again=save.open()){
            world=again;locate();
            server(()->{
                check(host.bathing() && host.wearsApple() && host.days().equals(before),"lost apple or bath clock");
                check(young.getVehicle()==adult && young.days().ride()==rideTime && young.days().carried(),
                        "ride lost or restarted");
                check(Life.history(host).last(visitor,GIFT)!=null && Life.history(host).last(visitor,RETURN)!=null,
                        "forgot visitor");
                check(host.getHealth()==startHealth && p.getMainHandItem().getCount()==1,"ate twice");
                check(adult.hurtServer(level,level.damageSources().generic(),1) && !young.isPassenger(),
                        "did not release on injury");
                pool(false);
            });
            again.getServer().waitFor(s->!host.bathing() && !host.wearsApple(),65);
            server(()->check(host.getHealth()==startHealth+2 && host.days().pool().equals(before.pool()),"lost apple heal"));
            drained=again.getWorldSave();
        }
        try(var last=drained.open()){
            world=last;locate();
            server(()->{
                check(host.getHealth()==startHealth+2 && !host.wearsApple() && host.days().last()>=0,"replayed apple");
                check(host.days().pool().equals(before.pool()) && Life.history(young).raisedBy(seat),"forgot pool or family");
                System.out.println("MIREBATH reopened dry after paying once "+host.days());
            });
        }
    }
}
