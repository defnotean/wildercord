package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FifthShadow.*;
import static java.lang.Math.*;

/** One ticket and one player. Walk from the orange fish to the house
 * without a teleport. Enter the actual dialogue again to claim the ending.
 * LostHatTest runs the other answer in a fresh world. */
public class FifthShadowTest extends CrewWalkTest {
    private int xp,pages;
    private double start;
    private BlockPos dim;
    private Entity stand;
    protected boolean dance(){return true;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 76;}
    @Override protected int delay(boolean first){return first?65:15;}
    private void read(int id,String name){
        var f=WillowFolk.get(id);
        meet(f.name(),name,m->m.underCarp()==f);
        pick(2);
        picture(name+"_answer");
        leave();
    }
    private void part(FifthShadow role){
        server(()->{
            var p=user();
            var at=p.position();
            var actual=Understudy.role(p);
            System.out.println("SHADOW "+actual+" at "+at+" XP "+(p.totalExperience-xp));
            check(actual==role,"wanted "+role+" saw "+actual+" at "+at);
        });
        client.waitFor(mc->Understudy.role(mc.player)==role,55);
    }
    private void face(float angle){
        client.runOnClient(mc->{
            mc.player.setYRot(angle);
            mc.player.setXRot(-17);
        });
        client.waitTicks(3);
    }
    private void walkTo(double x,boolean sideways){
        face(sideways?180:-90);
        var k=client.getInput();
        try{
            if(sideways)k.holdKey(o->o.keyRight);else k.holdKey(o->o.keyUp);
            client.waitFor(mc->{
                var p=mc.player;
                check(!p.isPassenger() && !p.getAbilities().flying && p.isAlive() && !p.isSpectator(),"no flight");
                check(abs(p.getZ()+36)<.69 && abs(p.getY()-170)<.071,"left lane "+p.position());
                return p.getX()>x-.314;
            },122);
        }finally{
            if(sideways)k.releaseKey(o->o.keyRight);else k.releaseKey(o->o.keyUp);
            client.waitTicks(9);
        }
        face(180);
        double at=client.computeOnClient(mc->mc.player.getX());
        check(abs(at-x)<.672,"missed "+x+" at "+at);
        client.waitTicks(6);
    }
    private void bow(String name){
        var k=client.getInput();
        try{
            k.holdKey(o->o.keyShift);
            client.waitTicks(5);
            picture(name);
            client.waitTicks(14);
        }finally{k.releaseKey(o->o.keyShift);}
        client.waitTicks(6);
    }
    private void leap(String name){
        var k=client.getInput();
        try{
            k.holdKey(o->o.keyJump);
            client.waitFor(mc->mc.player.getY()>170.44,29);
        }finally{k.releaseKey(o->o.keyJump);}
        picture(name);
        client.waitFor(mc->mc.player.onGround(),47);
        client.waitTicks(9);
    }
    private void performance(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"empty");
            start=-65.5;
            p.teleportTo(level,start,170,-36,Set.of(),180,-17,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(16);
        picture("meet_boat");
        face(0);
        bow("wrong_bank");
        part(BOW);
        face(180);
        bow("passage");part(MOON);
        walkTo(-53.5,false);
        leap("reach");part(CROSS);
        walkTo(-41.5,false);
        // Walking east with your back to the puppets does not pull the ferry.
        part(CROSS);
        face(90);
        var k=client.getInput();
        try{
            k.holdKey(o->o.keyUp);
            client.waitFor(mc->mc.player.getX()< -44.204,54);
        }finally{k.releaseKey(o->o.keyUp);}
        client.waitTicks(9);
        face(180);
        picture("tow");
        walkTo(-38.5,true);part(FINALE);
        walkTo(-29.5,false);
        picture("curtain");
        if(dance())leap("take_a_turn");else bow("give_it_back");
        part(dance()?DANCE:HAT);
        picture(dance()?"dance":"hat");
        server(()->{
            var p=user();
            check(p.getX()-start>=35 && abs(p.getZ()+36)<.69,"the whole street");
            check(p.totalExperience-xp==220,"before home "+(p.totalExperience-xp));
        });
    }
    private void paper(){
        server(()->{
            var p=user();
            check(p.totalExperience-xp==350 && p.getInventory().countItem(Items.PAPER)-pages==1,"paid once");
            for(int x=-69;x<=-27 && dim==null;x++)for(int z=-36;z>=-37;z--){
                var at=new BlockPos(x,170,z);
                if(level.getMaxLocalRawBrightness(at)<=9){dim=at;break;}
            }
            check(dim!=null,"a dim spot");
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,dim.getX()+.5,170,dim.getZ()+.5,Set.of(),-90,0,false);
            p.setDeltaMovement(Vec3.ZERO);
            var name=new ItemStack(Items.PAPER);
            name.set(DataComponents.CUSTOM_NAME,Component.literal("Post"));
            p.setItemInHand(InteractionHand.OFF_HAND,name);
            p.removeEffect(MobEffects.NIGHT_VISION);
        });
        client.waitTicks(25);
        server(()->{
            var p=user();
            check(!p.hasEffect(MobEffects.NIGHT_VISION),"kept a private letter");
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.PAPER));
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,181,1));
        });
        client.waitTicks(21);
        server(()->{
            var p=user();
            check(p.getEffect(MobEffects.NIGHT_VISION).getAmplifier()==1,"potion");
            p.removeEffect(MobEffects.NIGHT_VISION);
        });
        client.waitTicks(18);
        server(()->{
            var p=user();
            check(Understudy.lit(p) && p.hasEffect(MobEffects.NIGHT_VISION),"in the dark at "+p.blockPosition());
            check(p.getEffect(MobEffects.NIGHT_VISION).getAmplifier()==0,"little lamp");
            System.out.println("SHADOW home "+Understudy.role(p)+" at "+dim+" rest "+p.getEffect(MobEffects.NIGHT_VISION).getDuration());
        });
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            client.waitTicks(8);
            picture("homecoming");
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            client.waitTicks(8);
            picture("carp");
        }finally{client.runOnClient(mc->mc.options.setCameraType(old));}
    }
    @Override protected void record(){
        street("shadow",-130,-107,18,37,true);
        time(16511);
        view("first",-71.491,2.712,-35.813,-63.181,4.279,-36.781);
        loaded(-66,8,-37);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,320);
        server(()->{
            xp=user().totalExperience;
            pages=user().getInventory().countItem(Items.PAPER);
        });
        part(STREET);
        read(dance()?1:6,"ticket");
        part(BOW);
        performance();
        read(7,"chorus");
        part(dance()?DANCE:HAT);
        read(dance()?2:1,"thanks");
        part(dance()?DANCE_HOME:HAT_HOME);
        read(2,"again");
        paper();
        encore();
    }

    // Return to the fourth screen after taking the little fish. Film a
    // full cycle from inside the lane without putting a body in the way.
    private void encore(){
        server(()->{
            var p=user();
            p.teleportTo(level,-35.5,170,-36,Set.of(),-90,0,false);
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            p.removeEffect(MobEffects.NIGHT_VISION);
            stand=EntityTypes.TEXT_DISPLAY.create(level,EntitySpawnReason.COMMAND);
            stand.snapTo(-29.5,172.3,-35,180,0);
            check(level.addFreshEntity(stand),"front row");
        });
        client.waitFor(mc->mc.level.getEntity(stand.getId())!=null,62);
        client.waitTicks(6);
        boolean hud=client.computeOnClient(mc->!mc.gui.hud.isHidden());
        try{
            client.runOnClient(mc->{
                mc.setCameraEntity(mc.level.getEntity(stand.getId()));
                if(hud)mc.gui.hud.toggle();
            });
            roll(dance()?"turn":"brim",dance()?130:154,(j,t)->{
                check(Understudy.role(user()).earned(),"lost part");
                user().connection.send(new ClientboundSetTimePacket(t,java.util.Map.of()));
            });
        }finally{
            client.runOnClient(mc->{
                mc.setCameraEntity(mc.player);
                if(hud && mc.gui.hud.isHidden())mc.gui.hud.toggle();
            });
            server(()->stand.discard());
        }
    }
    @Override protected void exposure(String title,int frame,long tick){
        double a=2*PI*frame/(dance()?130:154);
        var eye=new Vec3(-29.608+.289*sin(a),172.12+.071*sin(a),-35.435+.24*cos(a));
        var look=new Vec3(-29.623,172.276,-37.782).subtract(eye);
        client.runOnClient(mc->{
            var c=mc.getCameraEntity();
            check(c!=null && c!=mc.player,"seat");
            c.snapTo(eye.x,eye.y-c.getEyeHeight(),eye.z,(float)toDegrees(atan2(-look.x,look.z)),
                (float)-toDegrees(atan2(look.y,look.horizontalDistance())));
            c.setOldPosAndRot();
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Understudy.role(mc.player).earned(),378);
            var host=again.getServer();
            host.runOnServer(s->{
                level=s.overworld();
                var role=Understudy.role(user());
                check(role==(dance()?DANCE_HOME:HAT_HOME) && user().totalExperience-xp==350,"your ending");
                System.out.println("SHADOW kept "+role+" after reopening");
            });
        }
    }
}
