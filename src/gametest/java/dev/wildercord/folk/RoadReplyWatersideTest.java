package dev.wildercord.folk;

import dev.wildercord.world.sites.oathhold.CarpKite;
import dev.wildercord.world.sites.oathhold.FirstLaugh;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.PaperLaunch;
import dev.wildercord.world.sites.oathhold.SeaConch;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadLetter.Moment;
import static dev.wildercord.folk.RoadTrip.*;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;

/** The opposite readings of Ada, Perrin and Tob. Only the original
 * Register seals are preloaded. The visitor must actually launch the
 * boat and kite and bring the shell into their friend's sight. */
public final class RoadReplyWatersideTest extends RoadReplyScenes {
    private int letters;
    private BlockPos shore;
    private void walk(){
        server(()->{
            face(companion);
            check(start(companion,MILLER,guest(),Activity.WALK,true).equals("agreed"),"quiet walk");
        });
        follow(Leg.HERE,null);
        server(()->check(trip(companion).quiet() && RoadReplies.bag(guest()).active().step()==RoadLetter.Step.PLANNED,
            "an ordinary walk spent the letter"));
    }
    private void shell(){
        read(WHALE);
        walk();
        server(()->guest().getInventory().setItem(12,new ItemStack(SeaConch.DEEP)));
        client.waitTicks(25);
        server(()->{
            var p=guest();
            check(RoadReplies.bag(p).active().step()==RoadLetter.Step.PLANNED,"heard a hidden shell");
            p.setItemInHand(InteractionHand.MAIN_HAND,p.getInventory().removeItem(12,1));
        });
        client.waitTicks(7);
        saw(WHALE,Moment.DEEP_CONCH);
        picture("deep_conch");
        server(()->guest().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER)));
        keep(WHALE);
    }
    private void boat(){
        read(OARS);
        server(()->{
            shore=companion.blockPosition();
            for(int dx=-13;dx<=13;dx++)for(int dz=8;dz<=12;dz++){
                level.setBlock(shore.offset(dx,-2,dz),Blocks.STONE.defaultBlockState(),2);
                level.setBlock(shore.offset(dx,-1,dz),Blocks.WATER.defaultBlockState(),2);
            }
        });
        walk();
        server(()->{
            var a=trip(companion);
            check(a.place()==Place.RIVER,"no real shore "+a);
            var at=shore.offset(a.stop().getX()-shore.getX(),0,7);
            if(at.distSqr(a.stop())<1.1)at=at.east(2);
            guest().teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.<Relative>of(),0,33,false);
        });
        client.waitTicks(8);
        world.getServer().runCommand("execute as @a at @s run adventurer boats sail");
        client.waitTicks(7);
        server(()->check(guest().getVehicle() instanceof PaperLaunch boat && boat.night()
            && guest().hasEffect(MobEffects.NIGHT_VISION),"wrong pennant"));
        saw(OARS,Moment.WATCHLIGHT);
        picture("watchlight");
        server(()->guest().stopRiding());
        keep(OARS);
    }
    private void river(){
        read(KITE);
        walk();
        server(()->{
            var p=guest();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CarpKite.RIVER));
            check(FirstLaugh.flight(p)==0,"old launch");
        });
        client.waitTicks(5);
        server(()->{
            var p=guest();
            check(RoadReplies.bag(p).active().step()==RoadLetter.Step.PLANNED,"holding a kite counted");
            CarpKite.RIVER.use(level,p,InteractionHand.MAIN_HAND);
            check(FirstLaugh.flight(p)==-level.getGameTime()-1,"kite did not launch");
        });
        client.waitTicks(4);
        saw(KITE,Moment.RIVER_CARP);
        picture("river_carp");
        keep(KITE);
    }
    @Override protected void record(){
        startDay(true);
        server(()->letters=LanternRegister.letters(guest()));
        shell();boat();river();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(55);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var bag=RoadReplies.bag(guest());
                check(LanternRegister.letters(guest())==letters && bag.active()==null,"register changed");
                for(var story:new LanternStory[]{WHALE,OARS,KITE}){
                    var note=bag.find(story);
                    check(note!=null && note.other() && note.step()==RoadLetter.Step.PRIVATE &&
                        note.memory().orElseThrow().event()==switch(story){
                            case WHALE->Moment.DEEP_CONCH;
                            case OARS->Moment.WATCHLIGHT;
                            default->Moment.RIVER_CARP;
                        },"lost private return "+story+" "+note);
                }
                System.out.println("ROAD REPLY retained Deepwater, Watchlight and River Carp");
            });
        }
    }
}
