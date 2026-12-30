package dev.wildercord.folk;

import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.Fireside.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** An actual game, a departure across a save, an invitation accepted
 * using the normal stand command and a walk together. The porch and its
 * seats are staged. No bond, affection, path history or trip is injected. */
public final class HearthVisitTest extends BuildingGallery {
    private ServerPlayer p;
    private Cat cat;
    private Wolf old,newcomer;
    private UUID owner,catId,dogId,otherId;
    private Vec3 cushion,mat,porch;
    private Place game,away;
    private int subject;
    private long visit;

    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 76;}
    private void stand(double z){
        p.teleportTo(level,4.5,169,z,Set.of(),180,19,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private UUID choose(int i){
        for(long n=1;n<50000;n++){
            UUID id=new UUID(76273420+i,n);
            var home=FamiliarGround.first(id,level.getGameTime());
            if(home.energy()>=58 && home.food()>=60 && home.water()>=55
                && Temperament.innate(id,INDEPENDENCE)<62 && Temperament.innate(id,CURIOSITY)>=63
                && Temperament.innate(id,PLAYFULNESS)>=56)return id;
        }
        throw new AssertionError("no household "+i);
    }
    private void yard(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();owner=p.getUUID();
        for(int x=-3;x<=12;x++)for(int z=-3;z<=26;z++){
            var pos=new BlockPos(x,168,z);
            level.setBlock(pos,Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
            for(int y=1;y<=3;y++)
                level.setBlock(pos.above(y),(z==0 || x== -2 || x==11?
                    y==1?Blocks.BOOKSHELF:Blocks.STRIPPED_OAK_LOG:Blocks.AIR).defaultBlockState(),2);
        }
        p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();
        stand(6.5);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
    }
    private void door(boolean shut){
        for(int x=-1;x<=10;x++)for(int y=169;y<=171;y++)
            level.setBlock(new BlockPos(x,y,9),(shut?Blocks.OAK_PLANKS:Blocks.AIR).defaultBlockState(),2);
    }
    private void seat(TamableAnimal pet){
        pet.getNavigation().stop();pet.setOrderedToSit(true);pet.setInSittingPose(true);
    }
    private Wolf wolf(double x,UUID id){
        var dog=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        dog.setUUID(id);dog.snapTo(x,169,7.5,0,0);dog.tame(p);seat(dog);
        check(level.addFreshEntity(dog),"dog spawn");
        return dog;
    }
    private void ready(){
        cat=EntityTypes.CAT.create(level,EntitySpawnReason.COMMAND);
        cat.setUUID(catId=choose(4));cat.snapTo(4.5,169,4.25,0,0);cat.tame(p);
        cat.setOrderedToSit(false);cat.setInSittingPose(false);cat.setOnGround(true);
        check(level.addFreshEntity(cat),"cat spawn");
        subject=cat.getId();
        check(!cat.hasAttached(Data.SPOT) && !cat.hasAttached(Data.WATCH),"unearned history");
    }
    private String state(){
        return "FIRESIDE time="+level.getGameTime()+" cat="+cat.position()+" seat="+cat.isOrderedToSit()
            +" walking="+cat.getGoalSelector().getAvailableGoals().stream()
                .filter(g->g.isRunning()).map(g->g.getGoal().getClass().getSimpleName()).toList()
            +" foot="+p.position()+" away="+cat.getAttached(Data.WATCH)+" play="+cat.getAttached(Data.SPOT)
            +" name="+Life.history(cat).last(owner,RETURN)+" trip="+Life.history(cat).last(owner,TRIP);
    }
    private void until(String why,int ticks,BooleanSupplier stop){
        for(int n=0;n<ticks;n+=2){
            if(world.getServer().computeOnServer(s->stop.getAsBoolean()))return;
            if(n%48==0)server(()->System.out.println(why+" "+state()));
            client.waitTicks(2);
        }
        throw new AssertionError(why+" "+world.getServer().computeOnServer(s->state()));
    }
    private void aim(){
        client.runOnClient(mc->{
            var actor=mc.level.getEntity(subject);
            var d=actor.getEyePosition().add(0,-.12,0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
    }
    private void frame(String view){
        aim();client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("hearth_"+view).disableCounterPrefix());
    }
    private void lesson(){
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(4);aim();client.waitTicks(3);
            keys.pressKey(o->o.keyUse);client.waitTicks(3);
        }finally{keys.releaseKey(o->o.keyUse);keys.releaseKey(o->o.keyShift);}
        until("stalk",105,()->AnimalDay.doing(cat)==AnimalDay.Action.STALK);
        until("stalked",235,()->cat.hasAttached(Data.SPOT));
        // Let the chase goal release its navigation. Its stop() otherwise
        // cancels the approach we just gave the cat on the very next tick.
        until("released feather",72,()->AnimalDay.doing(cat)!=AnimalDay.Action.STALK);
        server(()->{
            game=cat.getAttached(Data.SPOT);
            check(!game.bank() && game.keeper().equals(owner)
                    && Life.history(cat).last(owner,TRAINED).subject().equals("stalked_the_feather"),state());
            check(p.getInventory().countItem(Items.FEATHER)==1,"lost feather");
            // Stage the two porch seats after the game. Position the
            // player between scenes and let the cat walk to its seat.
            stand(10.5);
            var bench=new BlockPos(4,169,7);
            var path=cat.getNavigation().createPath(bench,0);
            check(path!=null && path.canReach() && cat.getNavigation().moveTo(path,.68),"porch path");
        });
        until("porch",105,()->cat.blockPosition().equals(new BlockPos(4,169,7)));
        server(()->{
            seat(cat);
            old=wolf(2.5,dogId=choose(5));newcomer=wolf(6.5,otherId=choose(6));
        });
        client.waitTicks(14);
        server(()->{
            AnimalDay.touch(level,old,p);
            check(known(Life.history(old),dogId,owner,level.getGameTime()),"missed welcome");
            check(!known(Life.history(newcomer),otherId,owner,level.getGameTime()),"free friendship");
        });
        keys.pressKey(o->o.keyHotbarSlots[1]);
        client.waitTicks(31);
        server(()->{
            cushion=cat.position();mat=old.position();
            check(cat.isOrderedToSit() && cat.isInSittingPose() && old.isInSittingPose(),state());
            var plan=Fireside.plan(level,cat,p,level.getGameTime());
            check(plan.want()==Want.TURN && plan.goal().equals(game.spot()),"earned place "+plan+" "+state());
            var pos=game.spot().pos();
            var before=level.getBlockState(pos);
            level.setBlock(pos,Blocks.STONE.defaultBlockState(),2);
            check(Fireside.plan(level,cat,p,level.getGameTime()).want()!=Want.TURN,"invited into a wall");
            level.setBlock(pos,before,2);
            System.out.println("FIRESIDE turn and two different bonds "+state());
        });
    }
    @Override protected void record(){
        server(this::yard);
        world.getServer().waitFor(s->!p.isInvisible() && p.onGround(),130);
        client.waitTicks(20);
        server(this::ready);client.waitTicks(8);lesson();frame("before");
        server(()->{stand(24.5);door(true);});
        until("departure",118,()->cat.hasAttached(Data.WATCH) && old.hasAttached(Data.WATCH));
        client.waitTicks(AWAY+22);
        server(()->{
            away=cat.getAttached(Data.WATCH);
            check(away.waiting(owner,FamiliarGround.here(cat),level.getGameTime()),"missed real departure "+state());
            check(!newcomer.hasAttached(Data.WATCH),"unfamiliar animal marked away");
        });
    }
    private void recover(){
        p=level.getServer().getPlayerList().getPlayer(owner);
        cat=(Cat)level.getEntity(catId);old=(Wolf)level.getEntity(dogId);newcomer=(Wolf)level.getEntity(otherId);
        check(cat!=null && old!=null && newcomer!=null && p!=null,"lost household");
        subject=cat.getId();
    }
    private void arrival(){
        server(()->{
            check(game.equals(cat.getAttached(Data.SPOT)) && away.equals(cat.getAttached(Data.WATCH)),"lost place or wait");
            stand(10.5);
        });
        client.waitTicks(30);
        server(()->{
            check(cat.distanceToSqr(p)<16 && !cat.hasLineOfSight(p),"door fixture");
            check(!quiet(Life.history(cat),owner,level.getGameTime()) && cat.hasAttached(Data.WATCH),"through the door");
            door(false);
        });
        until("eyes up",105,()->quiet(Life.history(cat),owner,level.getGameTime()) && old.isInterested());
        server(()->{
            visit=Life.history(cat).last(owner,RETURN).when();
            check(Life.history(cat).last(owner,RETURN).subject().equals(Want.TURN.memory),"forgot the game");
            check(Life.history(old).last(owner,RETURN).subject().equals(Want.HELLO.memory),"door issue");
            check(!quiet(Life.history(newcomer),owner,level.getGameTime()),"stranger greeting");
            check(cat.isOrderedToSit() && old.isOrderedToSit() && cat.distanceToSqr(cushion)<.08
                && old.distanceToSqr(mat)<.08 && Life.history(cat).last(owner,TRIP)==null,"left without me");
        });
        frame("invitation");
    }
    private void walk(){
        var keys=client.getInput();
        keys.holdKey(o->o.keyUp);
        try{until("step closer",24,()->cat.distanceTo(p)<2.42);}
        finally{keys.releaseKey(o->o.keyUp);}
        client.waitTicks(4);aim();client.waitTicks(3);
        server(()->check(p.getMainHandItem().isEmpty() && cat.isOrderedToSit(),"no ordinary order "+state()));
        keys.pressKey(o->o.keyUse);client.waitTicks(2);keys.releaseKey(o->o.keyUse);
        until("lead",82,()->!cat.isOrderedToSit() && cat.distanceToSqr(cushion)>1.5);
        server(()->{
            porch=p.position();
            check(Life.history(cat).last(owner,TRIP)==null,"first step counted");
        });
        frame("lead");
        for(int i=0;i<42;i++){
            aim();
            if(world.getServer().computeOnServer(s->cat.blockPosition().equals(game.spot().pos()) && cat.distanceTo(p)<2.56))break;
            boolean near=world.getServer().computeOnServer(s->cat.distanceTo(p)<2.12);
            if(!near)keys.holdKey(o->o.keyUp);
            try{client.waitTicks(2);}finally{if(!near)keys.releaseKey(o->o.keyUp);}
        }
        until("together",143,()->Life.history(cat).last(owner,TRIP)!=null);
        server(()->{
            var trip=Life.history(cat).last(owner,TRIP);
            check(trip.where().equals(game.spot().pos()) && trip.subject().equals("found_the_turn"),"wrong route");
            check(Life.history(p).last(catId,TRIP).subject().equals(trip.subject()),"forgot the walk");
            check(old.isOrderedToSit() && old.distanceToSqr(mat)<.08 && Life.history(old).last(owner,TRIP)==null,
                    "declining changed the dog's order");
            System.out.println("FIRESIDE joined at "+trip.where()+" shoes="+p.distanceToSqr(porch)
                    +" paws="+cat.distanceToSqr(cushion)+" squared "+state());
            seat(cat);
        });
        frame("together");
    }
    @Override protected void afterClose(TestWorldSave save){
        TestWorldSave finish;
        try(var again=save.open()){
            world=again;
            var s=again.getServer();
            s.waitFor(x->x.overworld().getEntity(catId)!=null && x.overworld().getEntity(otherId)!=null,500);
            s.runOnServer(x->{level=x.overworld();recover();});
            arrival();walk();
            finish=again.getWorldSave();
        }
        try(var last=finish.open()){
            world=last;
            var s=last.getServer();
            s.waitFor(x->x.overworld().getEntity(catId)!=null && x.overworld().getEntity(otherId)!=null,500);
            client.waitTicks(45);
            s.runOnServer(x->{
                level=x.overworld();recover();
                check(!cat.hasAttached(Data.WATCH) && visit==Life.history(cat).last(owner,RETURN).when(),"replayed arrival");
                check(Life.history(cat).last(owner,TRIP).subject().equals("found_the_turn")
                    && Life.history(p).last(catId,TRIP).subject().equals("found_the_turn"),"lost trip");
                System.out.println("FIRESIDE both remember after two reloads");
            });
        }
    }
}
