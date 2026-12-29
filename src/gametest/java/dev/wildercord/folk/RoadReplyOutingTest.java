package dev.wildercord.folk;

import dev.wildercord.cooking.Meals;
import dev.wildercord.travel.Spot;
import dev.wildercord.travel.Travel;
import dev.wildercord.world.sites.oathhold.RunningSilk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadLetter.Moment;
import static dev.wildercord.folk.RoadTrail.Stage;
import static dev.wildercord.folk.RoadTrail.Stop;
import static dev.wildercord.folk.RoadTrip.Activity.WALK;
import static dev.wildercord.folk.RoadTrip.Leg;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;

public final class RoadReplyOutingTest extends RoadReplyScenes {
    private void destination(Stop target){
        server(()->{
            var p=guest();
            face(companion);
            if(target==Stop.MARK){
                var at=companion.blockPosition().west(9);
                Travel.update(p,old->old.withWaypoint("ridge",Spot.at(level,Vec3.atBottomCenterOf(at)))
                        .withTracked("ridge"));
            }
            var answer=start(companion,MILLER,p,WALK,false,target);
            check(answer.equals("agreed"),"road "+target+" "+answer);
        });
    }

    @Override protected void record(){
        startDay(true);
        world.getServer().runCommand("fillbiome -26 164 -12 24 179 12 minecraft:plains");
        read(WHEEL);
        destination(Stop.INN);
        follow(Leg.HERE,Stage.VISIT);
        server(()->check(trip(companion).trail().orElseThrow().host().orElseThrow().equals(clerk),"host replaced"));
        saw(WHEEL,Moment.INN);
        picture("hedda");
        keep(WHEEL);

        read(LINE);
        destination(Stop.MARK);
        follow(Leg.HERE,Stage.VISIT);
        saw(LINE,Moment.WAYPOINT);
        keep(LINE);

        read(RAIN);
        server(()->{
            var from=companion.blockPosition();
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)
                level.setBlock(from.offset(x,4,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),3);
        });
        world.getServer().runCommand("weather rain");
        client.waitTicks(31);
        destination(Stop.MARK);
        follow(Leg.OUT,Stage.RAIN);
        server(()->{
            check(RoadJourney.shelter(companion,guest(),trip(companion)).equals("found_roof"),"no roof");
        });
        follow(Leg.OUT,Stage.REST);
        server(()->check(!level.isRainingAt(companion.blockPosition()),"under open sky"));
        saw(RAIN,Moment.SHELTER);
        picture("rei");
        world.getServer().runCommand("weather clear");
        follow(Leg.HERE,Stage.VISIT);
        keep(RAIN);

        read(SILK);
        destination(Stop.INN);
        follow(Leg.HERE,Stage.VISIT);
        server(()->{
            var p=guest();
            check(RunningSilk.pet(p)>0,"Raincoat is asleep");
            p.getInventory().setItem(4,new ItemStack(Meals.MEALS.get("hearty_stew")));
            check(RoadJourney.share(companion,p,trip(companion),0).equals("pour"),"offer the dish");
            check(RoadReplies.bag(p).active().step()==RoadLetter.Step.PLANNED,"preview counted as a meal");
        });
        client.waitTicks(28);
        picture("iona");
        follow(Leg.HERE,Stage.FINISHED);
        server(()->check(guest().getInventory().countItem(Items.BOWL)==1
                && guest().getInventory().countItem(Meals.MEALS.get("hearty_stew"))==0,"missing food debit"));
        saw(SILK,Moment.RAINCOAT);
        keep(SILK);
    }
}
