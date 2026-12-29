package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.PI;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Workplaces behind the two dials, and the keeper's five flood
 * signals above them. The blue stripe is the central walk on both
 * floors. The four cross passages lead to the stair landings. */
final class ClockRooms {
    private ClockRooms(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;

    static void fit(Stonework p){
        for(int s:SIDES){
            dialBack(p,s);
            accounts(p,s);
            repair(p,s);
            windowBench(p,s);
            lookout(p,s);
        }
        signals(p);
    }

    // Inlay the inside face only. Leave the through axle at (0,54)
    // and the actual displays on the two outer faces undisturbed.
    private static void dialBack(Stonework p,int s){
        int z=22*s;
        boolean day=s>0;
        for(int x=-11;x<=11;x++)for(int v=-11;v<=11;v++){
            int r=x*x+v*v;
            if(r==0 || r>123)continue;
            Block b=day?COPPER_ROSE:INDIGO;
            if(r>=105)b=GOLD;
            else if(r>=86)b=day?BRASS:SKY;
            else if(r<4)b=BRASS;
            else if(day && r<=19)b=GOLD;
            else if(!day && r<=41 && (x-3)*(x-3)+(v-2)*(v-2)>31)b=WHITE;
            p.put(x,54+v,z,b);
        }
        // Six lights for the disputed hours in the Exchange ledger.
        if(day)for(int i=0;i<6;i++)ray(p,0,54,z,PI*i/3,5,8,BRASS);
        for(int t:SIDES){
            p.put(9*t,54,z,LIT);
            for(int v:SIDES)p.put(5*t,54+8*v,z,LIT);
            p.post(13*t,43,z,66,QUARTZ_PILLAR);
            for(int h:new int[]{44,54,64})p.put(13*t,h,z,day?COPPER:TEAL);
            p.put(13*t,55,z,LIT);
        }
    }

    // The banker walks along -17. Keep both ledgers just behind
    // that route with an open end facing the central stripe.
    private static void accounts(Stonework p,int s){
        p.put(2*s,41,-18,CARTOGRAPHY_TABLE);
        p.put(4*s,41,-18,OAK);
        p.put(4*s,42,-18,LANTERN);
        p.put(5*s,41,-18,BARREL);
        p.put(5*s,42,-18,LIGHT_WEIGHTED_PRESSURE_PLATE);
        p.put(3*s,41,-18,BOOKSHELF);
        p.put(3*s,42,-18,POTTED_FERN);
        for(int i=2;i<=6;i++){
            int x=s*i;
            if(i==2 || i==6){
                p.post(x,41,-20,45,OAK);
                p.put(x,44,-20,GOLD);
            }else{
                p.post(x,41,-20,43,BOOKSHELF);
                p.put(x,44,-20,i==4?LIT:BRASS);
            }
            p.put(x,45,-20,DARK_OAK_PLANKS);
            p.put(x,46,-20,DARK_OAK_SLAB);
        }
    }

    // The carpenter and the clerk share the south window. The
    // apprentice's lectern and borrowed light stay between them.
    private static void repair(Stonework p,int s){
        boolean wood=s>0;
        // A shift change crosses the carpenter in both directions.
        // Keep the bench on the inside diagonal of that junction.
        p.put(s*3,41,17,wood?CRAFTING_TABLE:CARTOGRAPHY_TABLE);
        p.put(s*3,41,18,wood?OAK:BOOKSHELF);
        p.put(s*5,41,18,wood?SMITHING_TABLE:BOOKSHELF);
        p.put(s*6,41,18,OAK);
        p.put(s*6,42,18,wood?GRINDSTONE:LANTERN);
        p.put(s*7,41,18,BARREL);
        for(int i=3;i<=7;i++){
            int x=s*i;
            p.put(x,41,20,i%2==0?BARREL:OAK);
            p.put(x,42,20,wood?COPPER:BOOKSHELF);
            p.put(x,43,20,i%2==0?STRIPPED_SPRUCE_LOG:wood?BRASS:TEAL);
            p.put(x,44,20,i==5?LIT:OAK);
            p.put(x,45,20,SPRUCE_SLAB);
        }
        p.put(5*s,41,19,wood?ANVIL:CRAFTING_TABLE);
    }

    // The rail lighting below the lancets continues under the
    // rising stairs. A tender can sit and watch the four weights.
    private static void windowBench(Stonework p,int s){
        int back=14*s;
        for(int z=-6;z<=7;z++){
            if(z==-6 || z==0 || z==7){
                p.post(back,41,z,46,OAK);
                p.put(back,44,z,BRASS);
                p.put(back,45,z,LIT);
                p.put(back,46,z,TEAL);
            }else p.put(back,41,z,STRIPPED_SPRUCE_LOG);
        }
        for(int z=2;z<=5;z++)p.stair(13*s,41,z,SPRUCE_STAIRS,s>0?EAST:WEST);
        p.put(back,42,1,LANTERN);
        p.put(back,42,6,POTTED_BLUE_ORCHID);
        p.put(13*s,41,-4,BARREL);
        p.put(13*s,42,-4,LANTERN);
        p.put(13*s,41,-3,SMITHING_TABLE);
        p.put(13*s,41,-2,ANVIL);
        for(int z=-5;z<=-1;z++){
            p.put(back,42,z,z%2==0?CHISELED_COPPER.waxed().oxidized():COPPER);
            p.put(back,43,z,z%2==0?IRON_BARS:TEAL);
            p.put(back,44,z,z==-3?LIT:OAK);
        }
    }

    private static void signals(Stonework p){
        // The five sheets described in White Flags hang on a single
        // beam above the keepers' chart and mending table.
        p.across(-6,74,-19,6,OAK);
        p.across(-6,75,-19,6,SPRUCE_SLAB);
        for(int x=-4;x<=4;x+=2){
            p.put(x,74,-18,WALL_BANNER.white().defaultBlockState().setValue(WallBannerBlock.FACING,SOUTH));
            p.put(x,74,-19,x==0?GOLD:BRASS);
        }
        for(int s:SIDES){
            p.post(6*s,70,-19,74,OAK);
            p.put(6*s,73,-19,GOLD);
            p.put(6*s,75,-19,TEAL);
            p.put(6*s,76,-19,LANTERN);
            if(s<0)p.put(-2,70,-16,LOOM.defaultBlockState().setValue(LoomBlock.FACING,SOUTH));
            else p.put(2,70,-16,CARTOGRAPHY_TABLE);
            p.put(3*s,70,-16,BARREL);
            p.put(4*s,70,-16,OAK);
            p.put(4*s,71,-16,LANTERN);
            p.put(5*s,70,-16,WOOL.white());
        }
    }

    private static void lookout(Stonework p,int s){
        // Watchmen approach across z=5. Keep the seats inside
        // both outer patrol lanes, looking in across the two bells.
        p.put(s*6,70,4,CARTOGRAPHY_TABLE);
        p.put(s*7,70,4,BARREL);
        p.put(s*7,71,4,LANTERN);
        p.along(s*5,70,6,10,OAK);
        for(int z=7;z<=9;z++)p.stair(4*s,70,z,DARK_OAK_STAIRS,s>0?EAST:WEST);
        p.put(5*s,71,6,WOOL.white());
        p.put(5*s,71,10,LANTERN);
    }
}
