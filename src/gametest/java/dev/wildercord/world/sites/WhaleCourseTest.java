package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

public class WhaleCourseTest extends ANewDay {
    @Override protected int fieldOfView(){return 74;}
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    private int witness=-1;
    private static final int HOME=136;
    private EchoWhale whale(){
        check(user().getVehicle() instanceof EchoWhale,"still riding "+user().position());
        return (EchoWhale)user().getVehicle();
    }
    private void camera(Vec3 offset,Vec3 focus,String label){
        server(()->{
            var at=whale().position();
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
        picture(label);
        client.runOnClient(mc->mc.setCameraEntity(mc.player));
        server(()->level.getEntity(witness).discard());
    }
    private void launch(boolean water){
        var p=user();
        p.setGameMode(GameType.CREATIVE);
        p.teleportTo(level,.5,water?175:183,HOME+.5,Set.of(),180,0,false);
        var shell=water?SeaConch.DEEP:SeaConch.HIGH;
        p.setItemInHand(HAND,new ItemStack(shell));
        if(water)check(level.getFluidState(p.blockPosition()).is(FluidTags.WATER),"pool loaded");
        check(!p.getCooldowns().isOnCooldown(p.getItemInHand(HAND)) && !p.isPassenger(),"clear for the next call");
        var result=shell.use(level,p,HAND);
        check(result==InteractionResult.SUCCESS,"launch "+water+" "+p.blockPosition()+" "+result);
        check(whale().deep()==water,"variant");
        for(var s:new SeaConch[]{SeaConch.HIGH,SeaConch.DEEP})
            check(p.getCooldowns().isOnCooldown(new ItemStack(s)),"shared wait");
        p.setGameMode(GameType.SURVIVAL);
    }
    private void stare(float yaw,float pitch){
        client.runOnClient(mc->{mc.player.setYRot(yaw);mc.player.setXRot(pitch);});
    }
    private void moor(boolean water){
        server(()->launch(water));
        client.waitFor(mc->mc.player.getVehicle() instanceof EchoWhale seat && seat.deep()==water,54);
        stare(180,0);
        String name=water?"blue":"gold";
        client.waitTicks(6);
        picture(name+"_seat");
        camera(new Vec3(5.58,2.017,-.714),new Vec3(0,.473,.247),name+"_side");
        camera(new Vec3(-4.137,2.93,-5.342),new Vec3(0,.45,0),name+"_face");
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        picture(name+"_back");
        client.waitTicks(111);
        picture(name+"_wall");
        server(()->{
            var w=whale();
            check(w.getZ()>=HOME-25 && w.getZ()<=HOME-21,"wall ahead "+w.position());
            check(level.noCollision(user(),user().getBoundingBox()),"passenger clear");
            check(user().hasEffect(water?MobEffects.WATER_BREATHING:MobEffects.SLOW_FALLING),"travel protection");
        });
        stare(-90,water?11:-19);
        client.waitTicks(34);
        picture(name+"_turn");
        server(()->{
            var w=whale();
            check(w.getX()>5,"steered "+w.position());
            System.out.println("PASSAGE "+name+" toward "+w.position());
        });
        client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
    }
    private void harbour(){
        place("sound",-36,HOME-39,36,HOME+14,c->{
            c.fill(-33,1,HOME-33,33,12,HOME+11,PRISMARINE_BRICKS.defaultBlockState());
            c.fill(-32,2,HOME-32,32,11,HOME+10,OathholdCanvas.WATER);
            c.fill(-32,12,HOME-32,32,12,HOME+10,STAINED_GLASS.lightBlue().defaultBlockState());
            c.fill(-33,1,HOME-28,33,25,HOME-28,PRISMARINE_BRICKS.defaultBlockState());
            c.fill(-32,12,HOME-27,32,13,HOME+10,OathholdCanvas.STONE_BRICKS);
            for(int x=-30;x<=30;x+=6){
                for(int z=HOME-26;z<HOME+11;z+=6){
                    c.set(x,1,z,SEA_LANTERN.defaultBlockState());
                    c.set(x,12,z,SEA_LANTERN.defaultBlockState());
                }
                c.fill(x,3,HOME-27,x,23,HOME-27,CUT_COPPER.waxed().oxidized().defaultBlockState());
                c.set(x,5,HOME-27,SEA_LANTERN.defaultBlockState());
                c.set(x,15,HOME-27,SEA_LANTERN.defaultBlockState());
            }
        });
        view("start",0,22,HOME,0,16,HOME-26);
    }
    private void locked(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,.5,183,HOME+.5,Set.of(),180,0,false);
            p.setItemInHand(HAND,new ItemStack(SeaConch.HIGH));
            SeaConch.HIGH.use(level,p,HAND);
            check(!p.isPassenger(),"requires the story");
            p.setGameMode(GameType.CREATIVE);
            p.setItemInHand(HAND,new ItemStack(SeaConch.DEEP));
            check(SeaConch.DEEP.use(level,p,HAND)==InteractionResult.FAIL,"dry deck");
            var lip=new BlockPos(0,185,HOME);
            level.setBlock(lip,STONE.defaultBlockState(),2);
            p.setItemInHand(HAND,new ItemStack(SeaConch.HIGH));
            check(SeaConch.HIGH.use(level,p,HAND)==InteractionResult.FAIL,"low roof");
            check(!p.getCooldowns().isOnCooldown(p.getMainHandItem()),"unused");
            level.setBlock(lip,AIR.defaultBlockState(),2);
        });
    }
    @Override protected void record(){
        var camera=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            harbour();
            locked();
            moor(false);
            client.waitFor(mc->mc.player.getVehicle()==null,439);
            server(()->{
                check(!user().isPassenger() && user().hasEffect(MobEffects.SLOW_FALLING),"safe descent after a full turn");
                for(var s:new SeaConch[]{SeaConch.HIGH,SeaConch.DEEP})
                    user().getCooldowns().removeCooldown(user().getCooldowns().getCooldownGroup(new ItemStack(s)));
            });
            // A full flight can be 200 blocks away by the time it ends.
            // Return to the pier, allow the boarding delay to expire and
            // wait for the water on both sides of the chunk boundary.
            server(()->user().setGameMode(GameType.SPECTATOR));
            view("moor",0,17,HOME,0,14,HOME-7);
            client.waitFor(mc->mc.level.getFluidState(new BlockPos(0,175,HOME)).is(FluidTags.WATER) &&
                mc.level.getFluidState(new BlockPos(-1,175,HOME)).is(FluidTags.WATER),112);
            client.waitTicks(74);
            moor(true);
            server(()->{
                var p=user();
                p.stopRiding();
                check(p.hasEffect(MobEffects.WATER_BREATHING) && p.hasEffect(MobEffects.NIGHT_VISION),"breathe at exit");
                p.setItemInHand(HAND,new ItemStack(SeaConch.HIGH));
                p.setGameMode(GameType.CREATIVE);
                check(SeaConch.HIGH.use(level,p,HAND)==InteractionResult.FAIL,"no second launch");
            });
            client.waitTicks(9);
            server(()->check(level.getEntitiesOfClass(EchoWhale.class,user().getBoundingBox().inflate(81)).isEmpty(),"empty wake"));
        }finally{
            client.runOnClient(mc->{mc.setCameraEntity(mc.player);mc.options.setCameraType(camera);});
        }
    }
}
