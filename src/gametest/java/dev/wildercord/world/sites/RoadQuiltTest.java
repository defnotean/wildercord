package dev.wildercord.world.sites;

import dev.wildercord.lore.*;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

abstract class QuiltWalk extends CrewWalkTest {
    protected BlockPos fire;
    protected long deadline;
    protected BlockHitResult hit(){
        return new BlockHitResult(Vec3.atBottomCenterOf(fire).add(0,.43,0),Direction.UP,fire,false);
    }
    protected void unfold(int count,boolean wind){
        client.runOnClient(mc->{mc.player.getInventory().setSelectedSlot(0);mc.gui.hud.getChat().clearMessages(false);});
        client.waitTicks(5);
        client.waitFor(mc->mc.player.getMainHandItem().is(Postbag.CASE) && Quilt.read(mc.player).size()==count,77);
        client.runOnClient(mc->mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit()));
        client.waitFor(mc->QuiltFire.at(mc.player)!=null,64);
        server(()->{
            var a=QuiltFire.at(user());
            check(a.hearth().pos().equals(fire) && a.cloth().size()==count && a.cloth().wind()==wind,"unfold "+a);
            deadline=a.start()+QuiltFire.REST;
            check(QuiltFire.ready(user())==deadline,"camp rest");
        });
    }
    protected void streetFire(){
        street("fox_hearth",161,-61,231,17);
        time(4700);
        view("arrive",199,2.83,-7.86,199,3.87,-20);
        fire=new BlockPos(199,170,-14);
        loaded(199,1,-14);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,199.5,170,-10.68,Set.of(),180,26,false);
            p.getInventory().setSelectedSlot(0);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
            check(level.noCollision(p) && CampfireBlock.isLitCampfire(level.getBlockState(fire)),"a real fire");
        });
    }
    protected void flying(){
        var p=user();
        p.setGameMode(GameType.CREATIVE);
        p.getAbilities().flying=true;
        p.onUpdateAbilities();
    }
}

/** The eastern workshop is a public sample of the same campfire
 * behaviour as a fire on the road. It must never consume the square,
 * place cloth in a build, or hand out the reward twice. */
public final class RoadQuiltTest extends QuiltWalk {
    private Wolf pup,stray;
    private dev.wildercord.party.CampTraveller visitor;
    private Quilt kept;
    private int payment;
    private Wolf dog(boolean ours,int x,int z){
        var w=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        if(ours)w.tame(user());
        w.setNoAi(true);
        w.setHealth(1);
        w.snapTo(fire.getX()+.5+x,fire.getY(),fire.getZ()+.5+z,76,0);
        check(level.addFreshEntity(w),"wolf");
        return w;
    }
    private InteractionResult tap(){
        return Postbag.CASE.useOn(new UseOnContext(user(),InteractionHand.MAIN_HAND,hit()));
    }
    private void prepare(){
        var p=user();
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Postbag.CASE));
        tap();
        check(QuiltFire.at(p)==null && QuiltFire.ready(p)==0,"nothing sewn");
        CampBales.bring(p,45,true);
        p.setShiftKeyDown(true);
        check(tap()==InteractionResult.PASS,"sneak control");
        p.setShiftKeyDown(false);
        check(QuiltFire.at(p)==null && QuiltFire.ready(p)==0,"no change");
        var block=level.getBlockState(fire);
        level.setBlockAndUpdate(fire,block.setValue(CampfireBlock.LIT,false));
        tap();
        check(QuiltFire.at(p)==null && QuiltFire.ready(p)==0,"cold fire");
        level.setBlockAndUpdate(fire,block);
        pup=dog(true,2,1);
        stray=dog(false,-2,1);
        visitor=new dev.wildercord.party.CampTraveller(p,fire);
        visitor.setShiftKeyDown(true);
        p.setHealth(8);
        p.getFoodData().setFoodLevel(10);
        payment=p.totalExperience;
        kept=Quilt.read(p);
    }
    @Override protected void record(){
        streetFire();
        server(this::prepare);
        unfold(45,true);
        client.waitTicks(11);
        picture("wind_opening");
        world.getServer().waitFor(s->user().hasEffect(MobEffects.SPEED),78);
        server(()->{
            var p=user();
            check(p.hasEffect(MobEffects.SLOW_FALLING) && p.getHealth()==15 && p.getFoodData().getFoodLevel()==10,"wind");
            check(pup.getHealth()==8 && pup.hasEffect(MobEffects.SPEED),"the dog");
            check(stray.getHealth()==1 && !stray.hasEffect(MobEffects.SPEED),"a stranger");
            check(p.getMainHandItem().is(Postbag.CASE) && p.getInventory().countItem(Postbag.CASE)==1,"satchel count");
            check(p.getEffect(MobEffects.SPEED).getDuration()>180*20,"eleven houses");
            check(visitor.getHealth()==4 && !visitor.hasEffect(MobEffects.SPEED),"an outsider crouching");
            visitor.setShiftKeyDown(false);
            visitor.join(p);
            tap();
            check(QuiltFire.ready(p)==deadline && p.totalExperience==payment,"repeated use");
        });
        picture("wind_buckle");
        client.waitTicks(25);
        server(()->{
            check(visitor.getHealth()==4 && !visitor.hasEffect(MobEffects.SPEED),"no consent yet");
            visitor.setShiftKeyDown(true);
        });
        world.getServer().waitFor(s->visitor.hasEffect(MobEffects.SPEED),38);
        picture("wind_share");
        server(()->{
            check(visitor.getHealth()==11 && Quilt.read(visitor).size()==0 && QuiltFire.at(visitor)==null,"shared help only");
            visitor.depart(user());
            check(pup.getHealth()==8 && user().getHealth()==15,"second helping");
            pup.discard();
            stray.discard();
            flying();
        });
        view("patches",199,8.81,-13.94,199,1,-14);
        view("fox",201.62,4.83,-8.76,199,2.23,-17.4);
        time(13640);
        view("wind",195.33,5,-11.8,199,1.34,-14);
        view("bells",199,3.46,-9.85,199,1,-12.91);
        server(()->{
            var p=user();
            check(QuiltFire.at(p)!=null,"still spread");
            for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)
                if(x!=0 || z!=0)check(level.getBlockState(fire.offset(x,0,z)).isAir(),"altered ground");
            check(Quilt.read(p).equals(kept),"altered embroidery");
            level.setBlockAndUpdate(fire,level.getBlockState(fire).setValue(CampfireBlock.LIT,false));
        });
        client.waitFor(mc->QuiltFire.at(mc.player)==null,35);
        server(()->{
            level.setBlockAndUpdate(fire,level.getBlockState(fire).setValue(CampfireBlock.LIT,true));
            tap();
            check(QuiltFire.at(user())==null && QuiltFire.ready(user())==deadline,"rekindle too soon");
            System.out.println("BLANKET wind, all 45 squares, self, dog, stranger, relight "+deadline);
        });
        view("bare",199,4,-8,199,1,-14);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).size()==45,315);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                check(QuiltFire.at(p)==null && QuiltFire.ready(p)==deadline && p.totalExperience==payment,"rest across reopen");
                check(Quilt.read(p).equals(kept),"cloth across reopen");
            });
        }
    }
}
