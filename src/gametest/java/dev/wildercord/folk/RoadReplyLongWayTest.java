package dev.wildercord.folk;

import dev.wildercord.cooking.Meals;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.travel.Spot;
import dev.wildercord.travel.Travel;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.RunningSilk;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadLetter.Moment;
import static dev.wildercord.folk.RoadTrail.Stage;
import static dev.wildercord.folk.RoadTrail.Stop;
import static dev.wildercord.folk.RoadTrip.Activity.WALK;
import static dev.wildercord.folk.RoadTrip.Leg;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;

/** A real caravan host, a route in rain and supper with Marigold.
 * No visitor can force a cautious companion out into a storm. */
public final class RoadReplyLongWayTest extends RoadReplyScenes {
    private int letters;
    private RoadLetter.Bag kept;
    private void travel(Stop stop){
        server(()->{
            var p=guest();
            face(companion);
            if(stop==Stop.MARK){
                var at=companion.blockPosition().west(9);
                Travel.update(p,b->b.withWaypoint("willows",Spot.at(level,Vec3.atBottomCenterOf(at)))
                    .withTracked("willows"));
            }
            // The public invitation to a host finds an inn or a
            // caravan by the actual profession at the destination.
            var answer=start(companion,MILLER,p,WALK,false,stop);
            check(answer.equals("agreed"),"travel "+answer);
        });
    }
    private void caravan(){
        read(WHEEL);
        travel(Stop.INN);
        follow(Leg.HERE,Stage.VISIT);
        server(()->{
            var route=trip(companion).trail().orElseThrow();
            check(route.stop()==Stop.WAGON && route.host().orElseThrow().equals(clerk)
                && RoadStops.here(level,companion,guest(),route)==keeper,"wrong caravan host");
        });
        saw(WHEEL,Moment.WAGON);
        picture("wagon");
        keep(WHEEL);
    }
    private void rain(){
        read(RAIN);
        world.getServer().runCommand("weather rain");
        client.waitTicks(32);
        travel(Stop.MARK);
        follow(Leg.OUT,Stage.RAIN);
        server(()->{
            check(level.isRainingAt(companion.blockPosition()) || level.isRainingAt(trip(companion).stop()),"no rain");
            check(RoadReplies.bag(guest()).active().step()==RoadLetter.Step.PLANNED,"rain alone counted");
            var answer=RoadJourney.resume(companion,guest(),trip(companion));
            check(answer.equals("carry_on") || answer.equals("refuse_storm"),"weather answer "+answer);
            System.out.println("ROAD REPLY traveller in rain "+answer);
        });
        picture("crossing_in_rain");
        world.getServer().runCommand("weather clear");
        follow(Leg.HERE,Stage.VISIT);
        server(()->check(trip(companion).trail().orElseThrow().wet(),"forgot the rain"));
        saw(RAIN,Moment.WET_BOOTS);
        picture("wet_boots");
        keep(RAIN);
    }
    private void supper(){
        read(SILK);
        travel(Stop.INN);
        follow(Leg.HERE,Stage.VISIT);
        server(()->{
            var p=guest();
            check(RunningSilk.pet(p)<0,"wrong scarf");
            var trip=trip(companion);
            check(RoadJourney.share(companion,p,trip,0).equals("lost_dish"),"served an empty bowl");
            p.getInventory().setItem(4,new ItemStack(Meals.MEALS.get("hearty_stew")));
            check(RoadJourney.share(companion,p,trip,0).equals("pour"),"no supper");
        });
        client.waitTicks(28);
        server(()->check(RoadReplies.bag(guest()).active().step()==RoadLetter.Step.PLANNED,"preview counted"));
        picture("marigold");
        follow(Leg.HERE,Stage.FINISHED);
        server(()->check(guest().getInventory().countItem(Items.BOWL)==1 &&
            guest().getInventory().countItem(Meals.MEALS.get("hearty_stew"))==0,"dish not shared exactly once"));
        saw(SILK,Moment.MARIGOLD);
        keep(SILK);
    }
    @Override protected void record(){
        startDay(false);
        world.getServer().runCommand("fillbiome -26 164 -12 24 179 12 minecraft:plains");
        server(()->{
            keeper.setRole(WayfarerKeeper.Role.CARAVANEER);
            letters=LanternRegister.letters(guest());
        });
        caravan();rain();supper();
        server(()->kept=RoadReplies.bag(guest()));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(51);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(LanternRegister.letters(guest())==letters && kept.equals(RoadReplies.bag(guest())),
                    "private outing changed");
                check(level.getEntity(clerk) instanceof WayfarerKeeper worker && RoadStops.kind(worker)==Stop.WAGON
                    && !RoadReplies.mayShow(worker,guest()),"private page exposed to the caravan");
                System.out.println("ROAD REPLY retained wagon, wet boots and Marigold");
            });
        }
    }
}
