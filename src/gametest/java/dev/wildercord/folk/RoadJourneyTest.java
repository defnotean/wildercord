package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.cooking.Meals;
import dev.wildercord.travel.Spot;
import dev.wildercord.travel.Travel;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.COURIER;
import static dev.wildercord.folk.RoadTrail.Stage;
import static dev.wildercord.folk.RoadTrail.Stop;
import static dev.wildercord.folk.RoadTrip.Activity.WALK;
import static dev.wildercord.folk.RoadTrip.Leg;

public final class RoadJourneyTest extends BuildingGallery {
    private Villager friend;
    private UUID id;
    private BlockPos fire;
    private RoadTrip supper;
    private String story;
    private boolean seen;
    private Vec3 previous;
    private double walked;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private RoadTrail trail(){return trip(friend).trail().orElseThrow();}
    private LifeHistory.Memory latest(LifeHistory.Event event){
        return Life.history(friend).last(Life.identity(user()),event);
    }
    @Override protected int fieldOfView(){return 61;}

    @Override protected void record(){
        square("journey",26);
        client.waitTicks(24);
        world.getServer().runCommand("difficulty normal");
        world.getServer().runCommand("fillbiome -22 164 -12 22 177 12 minecraft:plains");
        server(()->{
            var at=BlockPos.containing(pos(0,0,0));
            COURIER.place(level,new BoundingBox(at),at);
            friend=level.getEntitiesOfClass(Villager.class,new AABB(at)).getFirst();
            id=friend.getUUID();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            face();
        });
        client.runOnClient(mc->{
            mc.options.guiScale().set(3);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.resizeGui();
        });
        client.waitTicks(6);
        server(()->{
            check(start(friend,COURIER,user(),WALK,false,Stop.FIRE).equals("another_day"),"stranger");
            check(start(friend,COURIER,user(),WALK,true).equals("agreed"),"first invitation");
        });
        await(Leg.HERE,null,450);
        server(()->{
            check(latest(TRIP)!=null && trip(friend).quiet(),"quiet walk");
            check(stop(friend,user()),"finish walk");
        });
        await(null,null,480);
        client.waitTicks(25);
        server(this::build);
        open();
        pick(2);
        pick(3);
        photo("choices");
        pick(0);
        server(()->check(trip(friend)!=null && trail().stop()==Stop.FIRE && trip(friend).feature().equals(fire),
                "tracked campfire "+trip(friend)));
        world.getServer().runCommand("weather rain");
        client.waitTicks(31);
        server(()->check(level.isRainingAt(trip(friend).stop()),"rain did not reach camp"));
        key(InputConstants.KEY_ESCAPE);
        await(Leg.OUT,Stage.RAIN,80);
        open();
        pick(2);
        photo("rain");
        pick(0);
        key(InputConstants.KEY_ESCAPE);
        await(Leg.OUT,Stage.REST,190);
        server(()->{
            check(!level.isRainingAt(friend.blockPosition()) && trail().wet(),"missing shelter");
            check(!Knock.free(user(),user()),"lost reservation under the roof");
            Knock.finish(user(),user());
            check(!Knock.free(user(),user()),"unrelated caller released outing");
            face();
        });
        photo("roof");
        world.getServer().runCommand("weather clear");
        await(Leg.HERE,Stage.VISIT,770);
        server(()->{
            var trail=trail();
            check(trail.passed() && trail.wet() && trip(friend).feature().equals(fire),"lost itinerary");
            check(walked>5,"no travel "+walked);
            var p=user();
            face();
            p.getFoodData().setFoodLevel(9);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BOWL));
            p.getInventory().setItem(3,new ItemStack(Items.PORKCHOP));
            p.getInventory().setItem(4,new ItemStack(Items.CARROT));
        });
        client.waitTicks(7);
        var pot=fire.above();
        client.runOnClient(mc->mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pot),Direction.UP,pot,false)));
        client.waitTicks(8);
        server(()->{
            var p=user();
            check(p.getInventory().countItem(Meals.MEALS.get("hunters_skewer"))==1
                    && p.getInventory().countItem(Items.BOWL)==0 && p.getInventory().countItem(Items.PORKCHOP)==0
                    && p.getInventory().countItem(Items.CARROT)==0,"uncooked dish");
            if(!p.getMainHandItem().isEmpty()){
                var held=p.getMainHandItem().copy();
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                p.getInventory().setItem(7,held);
            }
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            supper=trip(friend);
            face();
        });
        open();
        pick(2);
        pick(0);
        photo("meal_choice");
        pick(0);
        key(InputConstants.KEY_ESCAPE);
        server(()->{
            check(trail().stage()==Stage.SHARE && RoadCompany.supper(friend)>=0,"meal clock");
            check(RoadJourney.share(friend,user(),supper,2).equals("changed"),"replayed plate");
        });
        client.waitTicks(9);
        photo("spoon");
        client.waitTicks(35);
        photo("bowl");
        await(Leg.HERE,Stage.FINISHED,110);
        server(()->{
            var p=user();
            check(p.getInventory().countItem(Items.BOWL)==1 && p.getInventory().countItem(Meals.MEALS.get("hunters_skewer"))==0,
                    "one serving, one bowl");
            check(p.getFoodData().getFoodLevel()>=12 && RoadCompany.supper(friend)<0,"hunger or props");
            story=latest(SHARED).subject();
            var tale=RoadTale.parse(COURIER.id,story);
            check(tale!=null && tale.event()==RoadTale.Turn.SUPPER && tale.dish().equals("hunters_skewer")
                    && tale.stop()==Stop.FIRE && latest(SHARED).cost()==1,"camp memory "+story);
            check(stop(friend,p) && Knock.free(p,p),"end supper");
        });
        await(null,null,550);
    }

    private void build(){
        // A real Camp Pot and a small covered stop. The destination
        // lies outside the near fire search and needs a tracked mark.
        var home=friend.blockPosition();
        fire=home.east(14);
        level.setBlock(fire,Blocks.CAMPFIRE.defaultBlockState(),3);
        level.setBlock(fire.above(),Meals.CAMP_POT.defaultBlockState(),3);
        for(int x=1;x<=5;x++)for(int z=2;z<=5;z++){
            var tile=home.offset(x,0,z);
            level.setBlock(tile.above(4),Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
            if((x==1 || x==5) && (z==2 || z==5))
                for(int i=0;i<=3;i++)level.setBlock(tile.above(i),Blocks.STRIPPED_OAK_LOG.defaultBlockState(),2);
        }
        for(int k=-2;k<=2;k++)level.setBlock(fire.offset(k,0,-3),Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(),2);
        Travel.update(user(),old->old.withWaypoint("ferry",
            Spot.at(level,Vec3.atBottomCenterOf(fire))).withTracked("ferry"));
        face();
    }

    private void await(Leg leg,Stage stage,int ticks){
        previous=null;
        walked=0;
        seen=false;
        for(int n=0;n<=ticks && !seen;n+=4){
            server(()->{
                var a=trip(friend);
                check(level.getEntity(id)==friend && friend.isAlive() && !friend.isNoAi(),"worker");
                check(leg==null || a!=null && a.leg()!=Leg.BACK,"left early "+a+" "+friend.position()+" worker "+friend.getLastDamageSource()
                        +" visitor "+user().position()+" hurt "+user().getLastDamageSource());
                seen=leg==null?a==null:a.leg()==leg && (stage==null || a.trail().orElseThrow().stage()==stage);
                if(previous!=null){
                    double step=friend.position().distanceTo(previous);
                    check(step<2.35,"worker skipped a step "+step);
                    walked+=step;
                }
                previous=friend.position();
                if(user().distanceToSqr(friend)>10 || !user().hasLineOfSight(friend))face();
            });
            if(!seen)client.waitTicks(4);
        }
        server(()->{
            check(seen,"waiting "+leg+" "+stage+" got "+trip(friend)+" at "+friend.position());
            System.out.println("ROAD JOURNEY "+id+" "+leg+" "+stage+" moved "+walked+" "+friend.position());
        });
    }

    /** The visitor camera moves. The courier never does so except by
     * their own pathfinding. Keep either side of the fire approachable. */
    private void face(){
        var origin=friend.position();
        boolean camp=fire!=null && fire.closerToCenterThan(origin,3.9);
        var target=origin.add(0,1.06,0);
        if(camp)target=target.lerp(Vec3.atCenterOf(fire).add(0,.4,0),.26);
        for(int angle:new int[]{1,-1,0,2,3,-2,-3,4}){
            double theta=angle*Math.PI/4.;
            var at=origin.add(Math.sin(theta)*2.77,0,Math.cos(theta)*2.77);
            if(!RoadSurvey.clear(level,BlockPos.containing(at)) || camp && !fire.closerToCenterThan(at,4))continue;
            var guest=user();
            // A free tile centre alone can still press the camera player
            // into a porch post. Test their actual offset and full body.
            if(!level.noCollision(guest,guest.getBoundingBox().move(at.subtract(guest.position()))))continue;
            var dir=target.subtract(at.add(0,user().getEyeHeight(),0));
            user().teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
                    (float)Math.toDegrees(Math.atan2(-dir.x,dir.z)),
                    (float)-Math.toDegrees(Math.atan2(dir.y,dir.horizontalDistance())),false);
            if(user().hasLineOfSight(friend))return;
        }
        throw new AssertionError("no side view at "+origin);
    }

    private void open(){
        server(()->check(FolkTalk.greet(user(),friend),"conversation"));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(5);
    }
    private void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"choice "+index);
    }
    private void key(int input){
        try{client.getInput().pressKey(input);client.waitTicks(2);}
        finally{client.getInput().releaseKey(input);}
        client.waitTicks(4);
    }
    private void photo(String what){
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("journey_"+what).disableCounterPrefix());
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            world=next;
            client.waitTicks(30);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                friend=(Villager)level.getEntity(id);
                check(friend!=null && latest(SHARED).subject().equals(story),"lost shared supper");
                face();
            });
            next.getServer().runCommand("time add 72000");
            client.waitTicks(5);
            server(()->{
                face();
                var p=user();
                RoadCall.nearby(p);
                // A recent outing keeps the automatic greeting quiet
                // across reconnects, even if the calendar has advanced.
                check(latest(INVITED)==null,"unsolicited approach during quiet time");
                var words=RoadVoice.find(friend).page(p,0,FolkTalk.book(p)).words();
                check(words.getContents() instanceof TranslatableContents t
                    && t.getKey().equals("company.wildercord.after.supper"),"wrong callback "+words);
            });
            open();
            photo("three_days");
            key(InputConstants.KEY_ESCAPE);
            server(()->{
                face();
                var mark=friend.blockPosition().west(7);
                Travel.update(user(),old->old.withWaypoint("gate",Spot.at(level,
                        Vec3.atBottomCenterOf(mark))).withTracked("gate"));
                var result=start(friend,COURIER,user(),WALK,false,Stop.MARK);
                check(result.equals("agreed") && trip(friend).feature().equals(mark),"marker "+result);
            });
            await(Leg.HERE,Stage.VISIT,480);
            server(()->{
                var p=user();
                face();
                check(p.hurtServer(level,p.damageSources().generic(),1),"attack did not interrupt");
            });
            await(null,null,560);
            server(()->{
                var tale=RoadTale.parse(COURIER.id,RoadTale.last(friend,COURIER,user()).subject());
                check(tale!=null && tale.event()==RoadTale.Turn.DANGER && !booked(user()) && Knock.free(user(),user()),"safety");
                check(user().getInventory().countItem(Items.BOWL)==1,"late duplicate");
            });
            System.out.println("ROAD JOURNEY real tracked fire, dry shelter, Camp Pot, one bowl, three days, return, injury");
        }
    }
}
