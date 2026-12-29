package dev.wildercord.wildlife;

import dev.wildercord.folk.Life;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.wildlife.HedgehogRules.DANDELION;

/** A fresh fixture starts with the successful berry roll needed
 * to inspect a single payout. No completed search, position memory,
 * drop, movement or relationship is injected. The player crouches
 * using real input and looks at an actual flower's offset outline. */
public final class ThistleSearchTest extends BuildingGallery {
    private final BlockPos flower=new BlockPos(0,169,2);
    private ServerPlayer guest;
    private ThistleHedgehog pet;
    private UUID id;
    private int target;
    private Vec3 aim,origin;
    private ThistlePouch plan;
    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 64;}
    private void place(double x){
        guest.teleportTo(level,x,169,.5,Set.of(),0,29,false);
        guest.setDeltaMovement(Vec3.ZERO);
        guest.resetFallDistance();
    }
    private void garden(){
        guest=level.getServer().getPlayerList().getPlayers().getFirst();
        guest.setGameMode(GameType.SURVIVAL);
        guest.getInventory().clearContent();
        place(.5);
        for(int x=-3;x<=4;x++)for(int z=-2;z<=6;z++){
            level.setBlock(new BlockPos(x,168,z),Blocks.GRASS_BLOCK.defaultBlockState(),2);
            for(int y=169;y<=173;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        level.setBlock(flower,Blocks.DANDELION.defaultBlockState(),2);
        aim=level.getBlockState(flower).getShape(level,flower).bounds().getCenter().add(flower.getX(),flower.getY(),flower.getZ());
        pet=HedgehogContent.THISTLE_HEDGEHOG.create(level,EntitySpawnReason.COMMAND);
        id=pet.getUUID();
        pet.snapTo(3.5,169,2.5,90,0);
        pet.tame(guest);
        pet.setOrderedToSit(true);
        pet.setPersistenceRequired();
        var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,level.registryAccess());
        pet.saveWithoutId(out);
        var tag=out.buildResult();
        var waiting=ThistlePouch.plan(guest.getUUID(),true,level.getGameTime(),true,.12,.21,.15);
        tag.put(ThistlePouch.KEY,ThistlePouch.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE,waiting).getOrThrow());
        pet.load(TagValueInput.create(ProblemReporter.DISCARDING,level.registryAccess(),tag));
        check(waiting.equals(pet.pouch()) && waiting.find()==HedgehogRules.BERRIES,"saved berry roll");
        pet.setOnGround(true);
        check(level.addFreshEntity(pet),"pet");
        target=pet.getId();
        origin=pet.position();
    }
    private void look(Vec3 at){
        client.runOnClient(mc->{
            var d=at.subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
    }
    private void shoot(String name){
        look(aim.add(.58,0,0));
        client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("thistle_"+name).disableCounterPrefix());
    }
    private String state(){
        return " guest "+guest.position()+" pet "+pet.position()+" seat "+pet.isOrderedToSit()+
                " cue "+ThistlePose.phase(pet.forageCue())+" shift "+guest.isShiftKeyDown()+
                " pick "+guest.pick(4,1,false).getLocation()+" pouch "+pet.pouch();
    }
    private void until(BooleanSupplier test,int ticks,String label){
        for(int e=0;e<ticks;e+=2){
            if(world.getServer().computeOnServer(s->test.getAsBoolean()))return;
            client.waitTicks(2);
        }
        throw new AssertionError(label+world.getServer().computeOnServer(s->state()));
    }
    private void wall(boolean solid){
        for(int x=-2;x<=3;x++)for(int y=169;y<=171;y++)
            level.setBlock(new BlockPos(x,y,1),(solid?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
    }
    private int count(){
        int loose=level.getEntitiesOfClass(ItemEntity.class,pet.getBoundingBox().inflate(5),
            item->item.isAlive() && item.getItem().is(Items.DANDELION)).stream().mapToInt(item->item.getItem().getCount()).sum();
        return loose+guest.getInventory().countItem(Items.DANDELION);
    }
    @Override protected void record(){
        square("thistle",13);
        server(this::garden);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(10);
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(5);
            look(aim);
            client.waitTicks(18);
            server(()->{
                check(pet.isInSittingPose() && !pet.pouch().shown() && origin.distanceTo(pet.position())<.17,"sit takes priority"+state());
                pet.setOrderedToSit(false);
            });
            until(()->ThistlePose.phase(pet.forageCue())==ThistlePose.SEARCH,108,"nearby flower");
            client.waitTicks(10);
            check(client.computeOnClient(mc->mc.level.getEntity(target) instanceof ThistleHedgehog h &&
                    ThistlePose.sample(h.forageCue(),mc.level.getGameTime(),.5f).weight()>.5f),"synchronized paw and nose");
            shoot("search");
            until(()->pet.pouch().shown(),81,"complete search");
            server(()->{
                check(pet.pouch().find()==DANDELION && pet.position().distanceTo(origin)>1,"walked to patch"+state());
                check(level.getBlockState(flower).is(Blocks.DANDELION) && count()==0,"crop retained, no immediate reward");
                var a=Life.history(pet).last(guest.getUUID(),SHARED);
                var b=Life.history(guest).last(id,SHARED);
                check(a!=null && b!=null && a.subject().equals("thistle.dandelion") && a.when()==b.when(),"shared moment");
                plan=pet.pouch();
                System.out.println("THISTLE examined together"+state());
                pet.setOrderedToSit(true);
            });
        }finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(10);
        shoot("rest");
        server(()->{
            check(pet.isInSittingPose() && pet.distanceToSqr(guest)<9 && pet.getZ()>=2,"in reach"+state());
            wall(true);
        });
    }
    @Override protected void afterClose(TestWorldSave saved){
        try(var fresh=saved.open()){
            world=fresh;
            fresh.getServer().waitFor(s->s.overworld().getEntity(id)!=null,540);
            fresh.getServer().runOnServer(s->{
                level=s.overworld();
                guest=level.getServer().getPlayerList().getPlayers().getFirst();
                pet=(ThistleHedgehog)level.getEntity(id);
                target=pet.getId();
                check(plan.equals(pet.pouch()),"appointment changed on reload");
                check(pet.forageCue()==0 && pet.isOrderedToSit(),"no stale activity");
            });
            until(()->level.getGameTime()>plan.due()+15,460,"wait for the original due time");
            server(()->{
                check(count()==0 && plan.equals(pet.pouch()) && !pet.hasLineOfSight(guest),"did not hand through stone"+state());
                wall(false);
            });
            until(()->count()==1,42,"one gift");
            server(()->{
                check(!pet.pouch().shown() && !pet.pouch().left() && pet.pouch().due()>plan.due()+2000,
                        "one ordinary future chance");
                check(Life.history(pet).last(guest.getUUID(),GIFT).subject().equals("thistle.dandelion"),
                        "only a material gift leaves the memory");
                System.out.println("THISTLE payout"+state());
            });
            shoot("present");
            client.waitTicks(16);
            server(()->{
                check(count()==1,"gift duplicated");
                place(11.5);
            });
            until(()->pet.pouch().left(),125,"observed separation");
            server(()->{
                guest.getInventory().clearContent();
                place(.5);
                pet.setOrderedToSit(false);
            });
            until(()->ThistlePose.phase(pet.forageCue())==ThistlePose.CALL,112,"recognised the flower without a prompt");
            client.waitTicks(9);
            shoot("return");
            server(()->{
                check(!guest.isShiftKeyDown() && !pet.pouch().shown(),"animal asks first, visitor can decline");
                level.setBlock(flower,Blocks.AIR.defaultBlockState(),2);
            });
            until(()->pet.forageCue()==0,26,"gone plant stops the request");
            server(()->check(!pet.pouch().shown() && pet.pouch().visits()==1,"no credit for missing plant"));
        }
    }
}
