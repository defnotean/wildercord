package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

public class RainfishTest extends ANewDay {
    @Override protected int fieldOfView(){return 69;}
    @Override protected int distance(){return 7;}
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    private static final PocketMonsoon CAN=PocketMonsoon.CAN;
    private static final int FIELD=176;
    private static final BlockPos DIRT=new BlockPos(2,169,FIELD);
    private int witness=-1;
    private Rainfish fish(){
        check(user().getVehicle() instanceof Rainfish,"riding at "+user().position());
        return (Rainfish)user().getVehicle();
    }
    private void camera(Vec3 offset,Vec3 focus,String label){
        server(()->{
            var at=fish().position();
            var eye=at.add(offset);
            var to=at.add(focus).subtract(eye);
            Display.TextDisplay camera=EntityTypes.TEXT_DISPLAY.create(level,EntitySpawnReason.COMMAND);
            camera.snapTo(eye.x,eye.y,eye.z,(float)Math.toDegrees(Math.atan2(-to.x,to.z)),
                (float)-Math.toDegrees(Math.atan2(to.y,to.horizontalDistance())));
            level.addFreshEntity(camera);
            witness=camera.getId();
        });
        client.waitFor(mc->mc.level.getEntity(witness)!=null,60);
        client.runOnClient(mc->mc.setCameraEntity(mc.level.getEntity(witness)));
        client.waitTicks(4);
        // Mounted players may keep ticking with the world frozen. Match
        // the camera to the client's current, interpolated saddle.
        client.runOnClient(mc->{
            var camera=mc.level.getEntity(witness);
            var rider=(Rainfish)mc.player.getVehicle();
            var at=rider.position();
            var eye=at.add(offset);
            var q=focus.subtract(offset);
            camera.snapTo(eye.x,eye.y,eye.z,(float)Math.toDegrees(Math.atan2(-q.x,q.z)),
                (float)-Math.toDegrees(Math.atan2(q.y,q.horizontalDistance())));
            camera.setOldPosAndRot();
            mc.gui.toastManager().clear();
            mc.gui.hud.getChat().clearMessages(false);
        });
        client.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
            .of("firstlight_"+label).disableCounterPrefix());
        client.runOnClient(mc->mc.setCameraEntity(mc.player));
        server(()->level.getEntity(witness).discard());
    }

    private InteractionResult water(){
        var hit=new BlockHitResult(Vec3.atCenterOf(DIRT.above()),Direction.UP,DIRT.above(),false);
        return CAN.useOn(new UseOnContext(user(),HAND,hit));
    }
    private void field(){
        place("watering",-16,FIELD-25,16,FIELD+21,c->{
            c.fill(-14,0,FIELD-23,14,0,FIELD+20,GRASS_BLOCK.defaultBlockState());
            c.fill(-5,0,FIELD-4,6,0,FIELD+4,FARMLAND.defaultBlockState());
            c.fill(-5,1,FIELD-4,6,1,FIELD+4,WHEAT.defaultBlockState());
            c.fill(-4,1,FIELD+1,6,1,FIELD+2,CARROTS.defaultBlockState());
            c.fill(-4,1,FIELD-3,6,1,FIELD-2,POTATOES.defaultBlockState());
            c.fill(-4,1,FIELD-1,6,1,FIELD-1,BEETROOTS.defaultBlockState());
        });
        view("rows",4,4.42,FIELD+5,0,1,FIELD);
        loaded(2,0,FIELD);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,2.5,170,FIELD+2.52,Set.of(),180,37,false);
            p.setItemInHand(HAND,new ItemStack(CAN));
            check(water()==InteractionResult.FAIL,"unearned watering");
            check(CAN.use(level,p,HAND)==InteractionResult.FAIL,"unearned flight");
            p.setGameMode(GameType.CREATIVE);
            check(!p.getCooldowns().isOnCooldown(p.getMainHandItem()),"locked cooldown");
            var near=DIRT.above();
            var outside=near.west(4);
            var old=level.getBlockState(outside);
            level.setBlock(near,WHEAT.defaultBlockState(),2);
            check(water()==InteractionResult.SUCCESS,"field");
            check(level.getBlockState(near).getValue(net.minecraft.world.level.block.CropBlock.AGE)==1,"one stage");
            check(level.getBlockState(DIRT).getValue(BlockStateProperties.MOISTURE)==7,"watered");
            check(level.getBlockState(outside).equals(old),"edge");
            check(CAN.use(level,p,HAND)==InteractionResult.FAIL && water()==InteractionResult.FAIL,"shared rest");
            p.setGameMode(GameType.SPECTATOR);
        });
        view("growth",4.5,2.54,FIELD+3,1,1,FIELD-1);
    }
    private void launch(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.CREATIVE);
            p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(new ItemStack(CAN)));
            p.teleportTo(level,.5,203,FIELD+.5,Set.of(),180,0,false);
            var lid=p.blockPosition().above(2);
            level.setBlock(lid,STONE.defaultBlockState(),2);
            check(CAN.use(level,p,HAND)==InteractionResult.FAIL,"low roof");
            level.setBlock(lid,AIR.defaultBlockState(),2);
            check(CAN.use(level,p,HAND)==InteractionResult.SUCCESS,"mount");
            check(!fish().passage() && !fish().storm(),"everyday flight");
            p.setGameMode(GameType.SURVIVAL);
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof Rainfish,80);
        client.runOnClient(mc->{mc.player.setYRot(180);mc.player.setXRot(0);});
        // Freeze the saddle for the portraits only. The rider is still
        // aboard. Turning and the change of altitude below use live ticks.
        server(()->level.getServer().tickRateManager().setFrozen(true));
        try{
            client.waitTicks(5);
            picture("ride");
            camera(new Vec3(4.252,3.113,-4.769),new Vec3(0,.799,.218),"koi_near");
            camera(new Vec3(-5.468,3.889,-4.44),new Vec3(0,.846,.366),"koi_lift");
            camera(new Vec3(-5.984,1.748,-1.509),new Vec3(0,.692,.872),"koi_side");
            camera(new Vec3(5.531,1.149,2.401),new Vec3(0,.62,.656),"koi_fin");
            camera(new Vec3(1.424,1.556,-3.949),new Vec3(0,.781,-1.049),"koi_face");
            camera(new Vec3(.002,6.027,.926),new Vec3(0,.639,.917),"koi_back");
            camera(new Vec3(1.027,6.923,1.749),new Vec3(0,.743,.793),"koi_above");
            camera(new Vec3(2.165,2.429,6.944),new Vec3(0,.743,.261),"koi_trail");
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            camera(new Vec3(2.786,1.978,-2.195),new Vec3(0,1.093,.216),"koi_aloft");
            camera(new Vec3(-2.487,1.02,.84),new Vec3(0,1.127,.534),"koi_over");
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
    }
    private void steer(){
        client.runOnClient(mc->{
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setXRot(21);
        });
        client.waitTicks(67);
        picture("dip");
        var top=world.getServer().computeOnServer(s->fish().position());
        check(top.y<197,"the dive "+top);
        client.runOnClient(mc->{mc.player.setXRot(-17);mc.player.setYRot(113);});
        client.waitTicks(38);
        picture("climb");
        server(()->{
            var p=user();
            var then=fish().position();
            check(then.y-top.y>2 && top.x-then.x>7,"turn "+top+" to "+then);
            System.out.println("DRIZZLE dive and bank "+top+" to "+then);
            p.stopRiding();
            check(p.hasEffect(MobEffects.SLOW_FALLING),"safe exit");
            p.setGameMode(GameType.CREATIVE);
            check(CAN.use(level,p,HAND)==InteractionResult.FAIL,"no double call");
        });
        client.waitTicks(10);
        server(()->check(level.getEntitiesOfClass(Rainfish.class,user().getBoundingBox().inflate(64)).isEmpty(),"orphan"));
    }
    @Override protected void record(){
        var previous=client.computeOnClient(mc->mc.options.getCameraType());
        try{field();launch();steer();}
        finally{client.runOnClient(mc->{mc.setCameraEntity(mc.player);mc.options.setCameraType(previous);});}
    }
}
