package dev.wildercord.ocean;

import com.mojang.authlib.GameProfile;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.LumiBond;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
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
import static dev.wildercord.folk.Temperament.Trait.*;

/** The subject starts wild and unsaddled. Use actual client interactions,
 * a partly completed visit across relog and voluntary rider input. */
public final class LumiFirstRideTest extends BuildingGallery {
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    private LumiSeahorse steed,mate,foal;
    private ServerPlayer p;
    private UUID keeper,horse,child;
    private long aboard;
    private Vec3 from;
    private int eid;
    private LumiBond.Offer paid;
    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel level){super(level,new GameProfile(new UUID(784,62),"Visitor"));}
    }
    private void move(double z,float yaw){
        p.teleportTo(level,.5,161,z,Set.of(),yaw,9,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void gate(boolean open){
        for(int x=-3;x<=3;x++)for(int y=161;y<=170;y++)
            level.setBlock(new BlockPos(x,y,-1),(open?Blocks.WATER:Blocks.GLASS).defaultBlockState(),2);
    }
    private void lagoon(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();keeper=p.getUUID();
        for(int z=-59;z<=6;z++)for(int x=-4;x<=4;x++){
            level.setBlock(new BlockPos(x,160,z),((x+z)%7==0?Blocks.SEA_LANTERN:Blocks.DARK_PRISMARINE)
                    .defaultBlockState(),2);
            for(int y=161;y<=170;y++){
                boolean rim=x==4 || x== -4 || z== -59 || z==6;
                level.setBlock(new BlockPos(x,y,z),(rim?Blocks.GLASS:Blocks.WATER).defaultBlockState(),2);
            }
        }
        gate(false);
        p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,4000,0,false,false));
        p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,2400,0,false,false));
        p.setItemInHand(HAND,new ItemStack(Items.KELP,12));
        move(4.5,180);
    }
    private void spawn(){
        steed=OceanEntities.LUMI_SEAHORSE.create(level,EntitySpawnReason.COMMAND);
        check(steed!=null,"reef steed");
        for(int i=1;i<5000;i++){
            UUID id=new UUID(113848,i);
            if(LumiBond.favorite(id)==0 && Temperament.innate(id,COURAGE)>=Temperament.innate(id,CAUTION)
                    && Temperament.innate(id,SENSITIVITY)+Temperament.innate(id,COMPASSION)>122){
                steed.setUUID(id);break;
            }
        }
        steed.snapTo(.5,161,.5,0,0);
        check(level.addFreshEntity(steed),"spawn");
        horse=steed.getUUID();eid=steed.getId();from=steed.position();
        check(!steed.isTamed() && !steed.isSaddled() && steed.favorite()==Items.KELP,"wild favorite");
    }
    private void use(){
        client.waitFor(mc->mc.level!=null && mc.player!=null && mc.level.getEntity(eid) instanceof LumiSeahorse actor && mc.player.distanceToSqr(actor)<7.6,155);
        client.runOnClient(mc->{
            var animal=mc.level.getEntity(eid);
            mc.gameMode.interact(mc.player,animal,new EntityHitResult(animal,animal.getBoundingBox().getCenter()),HAND);
        });
    }
    private void bite(int n){
        var server=world.getServer();
        server.waitFor(s->steed.offer().ready(keeper,level.getGameTime()) && p.distanceToSqr(steed)<7,195);
        use();
        server.waitFor(s->p.getMainHandItem().getCount()==12-n,62);
        server(()->{
            var memory=Life.history(steed).last(keeper,FED);
            check(memory!=null && memory.cost()==1,"paid bite "+n);
            check(steed.isTamed()==(n==3),"wrong bite tamed it "+n);
            check(Life.history(steed).memories().stream().filter(m->m.what()==FED).count()==n,
                    "generic feeding counted twice");
            var before=steed.offer();
            steed.mobInteract(p,HAND);
            check(steed.offer().equals(before) && p.getMainHandItem().getCount()==12-n,"accepted cooldown retry");
            if(n==1){
                check(steed.position().distanceToSqr(from)>1,"wild steed did not swim to the food");
                paid=before;
                var visitor=new Visitor(level);visitor.snapTo(p.position());
                visitor.setItemInHand(HAND,new ItemStack(Items.COD,6));
                steed.mobInteract(visitor,HAND);
                check(visitor.getMainHandItem().getCount()==6 && steed.offer().equals(before),"visitor took over");
            }
            System.out.println("LUMI bite="+n+" at="+steed.position()+" offer="+steed.offer()+" memory="+memory);
        });
    }
    private void portrait(String tag,LumiSeahorse subject){
        var server=world.getServer();
        var point=server.computeOnServer(s->p.position());
        int who=server.computeOnServer(s->subject.getId());
        server(()->{
            // Leave the animals where they swam. Look across the lagoon
            // from the open side so neither the glass nor the near parent
            // fills the camera.
            p.teleportTo(level,subject.getX()>=0?-2.75:3.6,161.4,
                    Math.clamp(subject.getZ()-1.92,.35,4.42),Set.of(),0,0,false);
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitFor(mc->mc.level.getEntity(who) instanceof LumiSeahorse,85);
        for(int i=0;i<7;i++){
            client.runOnClient(mc->{
                var viewer=mc.player;
                var target=mc.level.getEntity(who);
                var ray=target.getBoundingBox().getCenter().subtract(viewer.getEyePosition());
                viewer.setYRot((float)Math.toDegrees(Math.atan2(-ray.x,ray.z)));
                viewer.setXRot((float)Math.toDegrees(Math.atan2(-ray.y,ray.horizontalDistance())));
                mc.gui.toastManager().clear();
                mc.gui.hud.getChat().clearMessages(false);
            });
            client.waitTicks(1);
        }
        server(()->check(subject.isAlive() && p.hasLineOfSight(subject),"lost subject "+tag));
        client.takeScreenshot(TestScreenshotOptions.of(tag).disableCounterPrefix());
        server(()->{
            p.teleportTo(level,point.x,point.y,point.z,Set.of(),180,9,false);
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(4);
    }
    @Override protected void record(){
        server(this::lagoon);
        world.getServer().waitFor(s->!p.isInvisible() && p.isEyeInFluid(FluidTags.WATER),105);
        server(this::spawn);
        bite(1);
        client.waitTicks(7);
        portrait("lumi_first_meal",steed);
    }
    private void locate(){
        var server=world.getServer();
        server.waitFor(s->s.getPlayerList().getPlayer(keeper)!=null && s.overworld().getEntity(horse)!=null,550);
        server.runOnServer(s->{
            level=s.overworld();p=s.getPlayerList().getPlayer(keeper);
            steed=(LumiSeahorse)level.getEntity(horse);eid=steed.getId();
        });
    }
    private void court(){
        var server=world.getServer();
        server.waitFor(s->steed.offer().ready(keeper,level.getGameTime()) && steed.distanceToSqr(p)<5.7,160);
        server(()->{
            check(steed.keeper(p) && Everyday.ground(steed).dish().equals("minecraft:kelp")
                    && Life.history(p).last(horse,SHARED).subject().equals("lumi_first_trust"),"not bonded");
            // Only the separate breeding partner is pre-tamed.
            mate=OceanEntities.LUMI_SEAHORSE.create(level,EntitySpawnReason.COMMAND);
            check(mate!=null,"partner");
            mate.snapTo(steed.getX()<.5?1.6:-.6,161,3.5,180,0);
            check(level.addFreshEntity(mate),"partner spawn");
            mate.tameWithName(p);
        });
        server.waitFor(s->mate.isInWater() && steed.distanceToSqr(p)<6,70);
        server(()->{
            p.setItemInHand(HAND,new ItemStack(Items.GOLDEN_CARROT,3));
            steed.mobInteract(p,HAND);mate.mobInteract(p,HAND);
            check(steed.isInLove() && mate.isInLove() && p.getMainHandItem().getCount()==1,"courtship");
            p.setItemInHand(HAND,new ItemStack(Items.KELP,4));
        });
        server.waitFor(s->{
            var young=level.getEntitiesOfClass(LumiSeahorse.class,steed.getBoundingBox().inflate(10),LumiSeahorse::isBaby);
            if(young.isEmpty())return false;
            check(young.size()==1, "one foal from the courtship");
            foal=young.getFirst();
            return Life.history(foal).raisedBy(horse) && Life.history(foal).raisedBy(mate.getUUID());
        },230);
        server(()->{
            child=foal.getUUID();
            check(!foal.isTamed() && !horse.equals(child),"copied parent identity or riding rights");
            System.out.println("LUMI natural foal="+child+" parents="+Life.history(foal).memories());
        });
        portrait("lumi_foal",foal);
    }
    private void dive(){
        var server=world.getServer();
        server.waitFor(s->p.distanceToSqr(steed)<5.4,198);
        server(()->p.setItemInHand(HAND,new ItemStack(Items.SADDLE)));
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.SADDLE),70);
        use();
        server.waitFor(s->steed.isSaddled(),70);
        server(()->{
            p.setItemInHand(HAND,ItemStack.EMPTY);
            gate(true);
            move(-3.6,0);
            from=steed.position();
        });
        server.waitFor(s->p.isEyeInFluid(FluidTags.WATER) && !p.isPassenger(),80);
        server(()->{
            p.removeEffect(MobEffects.WATER_BREATHING);
            p.setAirSupply(105);
            check(steed.distanceToSqr(p)>15 && LumiBond.knows(steed,p),"diver separated");
        });
        server.waitFor(s->steed.reachingForDiver() && p.distanceToSqr(steed)<5,113);
        server(()->{
            check(!p.isPassenger() && !p.hasEffect(MobEffects.WATER_BREATHING)
                    && Life.history(p).last(horse,RESCUE)==null,"automatic ride or reward");
            check(steed.position().distanceToSqr(from)>4,"saddle did not come to the diver");
            System.out.println("LUMI approach="+from+" to "+steed.position()+" diver air="+p.getAirSupply());
        });
        use();
        server.waitFor(s->steed.getControllingPassenger()==p,40);
        server(()->{
            aboard=level.getGameTime();from=steed.position();
            check(p.isEyeInFluid(FluidTags.WATER),"surface before voluntary boarding");
        });
        client.waitTicks(3);
        var forward=client.computeOnClient(mc->mc.options.keyUp);
        client.runOnClient(mc->{mc.player.setYRot(180);mc.player.setXRot(-74);});
        client.getInput().holdKey(forward);
        try{server.waitFor(s->!p.isEyeInFluid(FluidTags.WATER),55);}
        finally{client.getInput().releaseKey(forward);}
        server.waitFor(s->Life.history(p).last(horse,RESCUE)!=null,98);
        server(()->{
            check(steed.getControllingPassenger()==p && steed.getY()-from.y>=1
                    && Life.history(steed).last(keeper,FIRST_SUCCESS).subject().equals("up_for_air"),"missing rescue");
            check(!p.hasEffect(MobEffects.WATER_BREATHING),"fabricated air");
            System.out.println("LUMI ascent="+from+" -> "+steed.position()+" air="+p.getAirSupply());
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,1800,0,false,false));
        });
        client.runOnClient(mc->{mc.player.setYRot(180);mc.player.setXRot(56);});
        client.getInput().holdKey(forward);
        try{client.waitTicks(10);}finally{client.getInput().releaseKey(forward);}
        server.waitFor(s->level.getGameTime()-aboard>=88 && steed.getDeltaMovement().length()<.2,168);
        var shift=client.computeOnClient(mc->mc.options.keyShift);
        client.getInput().holdKey(shift);
        try{client.waitTicks(3);}finally{client.getInput().releaseKey(shift);}
        server.waitFor(s->!p.isPassenger() && Everyday.ground(steed).rides()>=1,95);
        server(()->{
            check(Everyday.ground(steed).rider().equals(keeper) && Everyday.ground(steed).landing().isPresent(),
                    "missing real landing");
            System.out.println("LUMI trip="+Everyday.ground(steed));
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        TestWorldSave second;
        try(var again=save.open()){
            world=again;locate();
            server(()->check(steed.offer().equals(paid) && !steed.isTamed(),"partial visit lost on relog"));
            bite(2);bite(3);
            client.waitTicks(14);
            portrait("lumi_trust",steed);
            court();
            dive();
            second=again.getWorldSave();
        }
        try(var again=second.open()){
            world=again;locate();
            world.getServer().waitFor(s->s.overworld().getEntity(child) instanceof LumiSeahorse,510);
            server(()->{
                check(steed.keeper(p) && steed.isSaddled() && Everyday.ground(steed).rides()>=1,"rider lost");
                check(Life.history(p).last(horse,RESCUE).subject().equals("reef_crown")
                        && Life.history(steed).last(keeper,FIRST_SUCCESS)!=null,"lost shared history");
                check(Life.history((LumiSeahorse)level.getEntity(child)).raisedBy(horse),"lost family");
                System.out.println("LUMI restored "+horse+" diver="+keeper+" child="+child);
            });
        }
    }
}
