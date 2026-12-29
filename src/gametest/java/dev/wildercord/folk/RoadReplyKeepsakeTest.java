package dev.wildercord.folk;

import dev.wildercord.world.sites.oathhold.CarpKite;
import dev.wildercord.world.sites.oathhold.FirstLaugh;
import dev.wildercord.world.sites.oathhold.PaperLaunch;
import dev.wildercord.world.sites.oathhold.SeaConch;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadLetter.Moment;
import static dev.wildercord.folk.RoadTrip.*;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;

public final class RoadReplyKeepsakeTest extends RoadReplyScenes {
    private BlockPos bank;

    private void walk(){
        server(()->{
            face(companion);
            check(start(companion,MILLER,guest(),Activity.WALK,false).equals("agreed"),"walk");
        });
        follow(Leg.HERE,null);
    }

    @Override protected void record(){
        startDay(false);
        read(GLASS);
        server(()->{
            var table=companion.blockPosition().east(5);
            level.setBlock(table,Blocks.CRAFTING_TABLE.defaultBlockState(),3);
            guest().getInventory().setItem(5,new ItemStack(Items.WHEAT,3));
            check(start(companion,MILLER,guest(),Activity.BENCH,false).equals("agreed"),"lesson");
        });
        follow(Leg.HERE,null);
        server(()->{
            check(confirm(companion,MILLER,guest(),Activity.BENCH).equals("miller.step"),"start craft");
            check(RoadReplies.bag(guest()).active().step()==RoadLetter.Step.PLANNED,"preview counted");
        });
        client.waitTicks(23);
        picture("nell");
        follow(null,null);
        server(()->check(RoadCraft.forHand(MILLER).recognizes(guest().getInventory(),MILLER,
                name(companion,MILLER),guest().getGameProfile().name()),"no signed result"));
        saw(GLASS,Moment.CRAFT);
        keep(GLASS);

        read(KITE);
        walk();
        server(()->{
            var p=guest();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CarpKite.SUN));
            long old=FirstLaugh.flight(p);
            CarpKite.SUN.use(level,p,InteractionHand.MAIN_HAND);
            check(FirstLaugh.flight(p)>old,"kite did not launch");
        });
        client.waitTicks(6);
        saw(KITE,Moment.SUN_CARP);
        keep(KITE);

        read(WHALE);
        walk();
        client.waitTicks(24);
        server(()->{
            check(RoadReplies.bag(guest()).active().step()==RoadLetter.Step.PLANNED,"kite counted as shell");
            guest().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SeaConch.HIGH));
        });
        client.waitTicks(7);
        saw(WHALE,Moment.SKY_CONCH);
        picture("perrin");
        keep(WHALE);

        read(OARS);
        server(()->{
            bank=companion.blockPosition();
            for(int x=-11;x<=11;x++)for(int z=8;z<=12;z++){
                level.setBlock(bank.offset(x,-2,z),Blocks.STONE.defaultBlockState(),2);
                level.setBlock(bank.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);
            }
            guest().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
        });
        walk();
        server(()->{
            var a=trip(companion);
            check(a.place()==Place.RIVER,"no real shore "+a);
            var p=guest();
            var at=bank.offset(a.stop().getX()-bank.getX(),0,7);
            if(at.distSqr(a.stop())<1.1)at=at.east(2);
            p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.<Relative>of(),0,33,false);
        });
        client.waitTicks(8);
        world.getServer().runCommand("execute as @a at @s run adventurer boats sail");
        client.waitTicks(7);
        server(()->check(guest().getVehicle() instanceof PaperLaunch boat && !boat.night(),"launch failed"));
        saw(OARS,Moment.ALL_ABOARD);
        picture("ada");
        server(()->guest().stopRiding());
        keep(OARS);
    }
}
