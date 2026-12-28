package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.abs;

/** Two jousting rails in the west square. A long face towards
 * the step for a shield and a sideways dodge, with the changing
 * rooms and smiths at the short ends. No gates in the stair. */
final class SevenLists {
    private SevenLists(){}
    static final Block BOSS=CHISELED_POLISHED_BLACKSTONE;
    private static final Block WOOD=STRIPPED_DARK_OAK_LOG;
    static void draw(Stonework w){
        for(int s:SIDES){
            Stonework p=w.facade(LanceClock.X,0,s*LanceClock.Z,s<0?NORTH:SOUTH);
            boolean sun=s<0;
            Block silk=sun?WOOL.red():WOOL.blue();
            Block trim=sun?COPPER:TEAL;
            for(int x=-11;x<=11;x++){
                int a=abs(x);
                for(int z=-2;z<=2;z++){
                    Block sand=switch(Math.floorMod(x*23+z*3+x*z,11)){
                        case 1,5,6->CUT_SANDSTONE;
                        case 7->SMOOTH_SANDSTONE;
                        default->BIRCH_PLANKS;
                    };
                    p.put(x,1,z,z==0 && a<8?(x%2==0?WOOD:trim):sand);
                }
                p.put(x,1,3,a%2==1?WOOD:trim);
                p.put(x,2,3,a%4==0?BRASS:a%2==0?WHITE:silk);
                p.put(x,1,4,a==0?MID:a%2==1?PALE:LOW);
                if(a==2 || a==6)p.put(x,2,3,LIT);
            }
            for(int x=-4;x<=4;x+=4){
                p.put(x,1,4,BOSS);
                p.put(x,2,3,trim);
                p.put(x,1,3,GOLD);
                if(s>0 && x>=0)p.put(x+(x==0?-1:1),1,4,GOLD);
            }
            for(int d:SIDES){
                p.put(d*11,2,3,NIGHT);
                p.ledge(d*11,3,3,DARK_OAK_SLAB);
                p.put(d*8,3,3,GOLD);
                p.put(d*8,4,3,LANTERN);
                box(p,d,sun,silk,trim);
            }
            gallery(p,sun,silk,trim);
        }
    }
    private static void gallery(Stonework p,boolean sun,Block silk,Block trim){
        Block face=sun?RED_NETHER_BRICKS:INDIGO;
        for(int x=-6;x<=6;x++){
            int a=abs(x);
            int height=sun?(a==6?9:10-a/2):(a==6?10:a==5?8:a<=2?9:7);
            p.post(x,2,-3,height,face);
            p.put(x,2,-3,NIGHT);
            p.put(x,3,-3,trim);
            p.put(x,height,-3,WOOD);
            p.put(x,height,-2,a%3==0?GOLD:trim);
            p.ledge(x,height-1,-2,DARK_OAK_SLAB);
            if(a==6 || a==3){
                p.post(x,3,-3,height,WOOD);
                p.put(x,4,-3,BRASS);
                p.post(x,5,-3,6,sun?LIT:SEA_LANTERN);
                p.put(x,7,-3,GOLD);
                p.put(x,7,-2,trim);
            }else if(a>2){
                p.post(x,4,-3,6,silk);
                if(a%2==0)p.put(x,6,-3,GOLD);
            }
            if(a==2)p.put(x,4,-3,BRASS);
            if(a==0 || a==6){
                p.put(x,height,-3,BRASS);
                if(a==0 || height<10)p.put(x,height+1,-3,sun?LANTERN:SOUL_LANTERN);
            }
        }
    }
    private static void box(Stonework p,int d,boolean sun,Block silk,Block trim){
        boolean forge=(d>0)==sun;
        for(int a=11;a<=15;a++){
            int x=a*d;
            p.along(x,1,-2,3,a%2==0?PALE:LOW);
            p.post(x,2,-2,6,a==13?trim:WOOD);
            p.put(x,3,-2,a%2==0?LIT:BRASS);
            p.put(x,2,1,a==13?trim:WOOD);
            for(int z=-2;z<=2;z++){
                int h=6+((a==13 || a==12 || a==14) && z<2?1:0);
                p.put(x,h,z,forge?(z%2==0?NIGHT:trim):(a%2==0?WOOL.white():silk));
                if(h==7 && z==1)p.put(x,6,z,WOOD);
            }
            if(a==11 || a==15){
                p.post(x,2,-1,6,WOOD);
                p.post(x,2,1,6,WOOD);
                p.put(x,5,1,BRASS);
                p.put(x,3,1,trim);
                p.lamp(x,5,2,1,!forge);
            }
            p.put(x,5,2,a==13?GOLD:silk);
            if(a==13)p.put(x,4,2,silk);
        }
        p.put(d*12,3,1,forge?ANVIL:FLOWER_POT);
        p.put(d*14,3,1,forge?BLAST_FURNACE:BOOKSHELF);
        p.put(d*13,4,-2,forge?SMITHING_TABLE:CHISELED_BOOKSHELF);
        p.put(d*13,7,1,GOLD);
        p.put(d*13,8,1,forge?LANTERN:SOUL_LANTERN);
    }
}
