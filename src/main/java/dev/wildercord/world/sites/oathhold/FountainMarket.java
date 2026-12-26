package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.OathholdBuildings.Theme;
import net.minecraft.world.level.block.LiquidBlock;

/** Twelve different wares around the two-tier fountain. A cast brass
 * finch is on the prow of the boat cut into the great hollow coin. */
final class FountainMarket {
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    private FountainMarket(){}
    private record Goods(Block cloth,Block stuff,Block counter,Block left,Block right){}
    private static final Goods[] LOTS={
        new Goods(WOOL.red(),HAY_BLOCK,CAKE,CAKE,SMOKER),
        new Goods(WOOL.orange(),BOOKSHELF,LECTERN,LOOM,CARTOGRAPHY_TABLE),
        new Goods(WOOL.purple(),AMETHYST_BLOCK,AMETHYST_BLOCK,AMETHYST_CLUSTER,GRINDSTONE),
        new Goods(WOOL.blue(),MOSS_BLOCK,POTTED_FERN,BREWING_STAND,COMPOSTER),
        new Goods(WOOL.lightBlue(),BARREL,DEAD_BRAIN_CORAL_BLOCK,DEAD_TUBE_CORAL_FAN,DRIED_KELP_BLOCK),
        new Goods(WOOL.cyan(),COPPER,LIGHT_WEIGHTED_PRESSURE_PLATE,RAW_GOLD_BLOCK,SMITHING_TABLE),
        new Goods(WOOL.green(),STRIPPED_OAK_LOG,SPRUCE_PRESSURE_PLATE,POTTED_OAK_SAPLING,CRAFTING_TABLE),
        new Goods(WOOL.lime(),MELON,POTTED_BAMBOO,PUMPKIN,COMPOSTER),
        new Goods(WOOL.brown(),CHISELED_QUARTZ_BLOCK,DECORATED_POT,POTTED_CORNFLOWER,STONECUTTER),
        new Goods(WOOL.yellow(),TERRACOTTA,FLOWER_POT,POTTED_BLUE_ORCHID,BRICKS),
        new Goods(WOOL.magenta(),WOOL.pink(),CARPET.pink(),POTTED_ALLIUM,LOOM),
        new Goods(WOOL.gray(),RAW_IRON_BLOCK,ANVIL,GRINDSTONE,BLAST_FURNACE)
    };

    static void place(Stonework p){
        var q=p.facade(0,0,628,SOUTH);
        for(int x=-66;x<=66;x++)for(int z=-31;z<=34;z++){
            int u=Math.abs(x),v=Math.abs(z);
            double r=Math.hypot(x,z);
            boolean way=u<=4 || v<=5 || u>=32 && u<=36 || u>=50 && u<=53 || v>=27;
            Block b=way?WHITE:(u+v)%5==0?PALE:MID;
            if(u==5 || v==6 || u==32 || u==51 || v==27)b=TEAL;
            if(r<22)b=r>21?DARK:r>20?GOLD:r>19?MINT:BOND;
            if(u%8==0 && v==6)b=LIT;
            q.put(x,0,z,b);
        }
        fountain(q);
        for(int s:SIDES){
            StoneVigil.guardian(p,11*s,0,596,SOUTH);
            for(int z:new int[]{599,659}){
                for(int u:new int[]{21,40,57})
                    SmallGardens.tree(p,u*s,z,s<0?Theme.SCHOLARS_NE:Theme.CITADEL,u%2);
                for(int u:new int[]{30,50,64})flambeau(p,u*s,1,z);
            }
            for(int t:SIDES){
                int n=(s<0?0:3)+(t>0?6:0);
                for(int k=0;k<3;k++){
                    int x=(26+17*k)*s;
                    var stall=q.facade(x,0,t*18,t>0?NORTH:SOUTH);
                    stall(stall,LOTS[n+k]);
                }
                for(int x:new int[]{27,45,61}){
                    int u=x*s,w=t*7;
                    for(int k=-4;k<=4;k++){
                        q.put(u+k,1,w,PALE);
                        if(k%4==0)q.put(u+k,2,w,k==0?LANTERN:POTTED_BLUE_ORCHID);
                        else q.leaf(u+k,2,w,k%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                        if(k%4!=0)q.stair(u+k,1,t*6,DARK_OAK_STAIRS,t<0?NORTH:SOUTH);
                    }
                }
                flambeau(q,19*s,1,t*9);
                flambeau(q,10*s,1,t*19);
            }
            for(int x=24;x<=62;x+=19){
                q.put(x*s,1,0,CHISELED_QUARTZ_BLOCK);
                q.put(x*s,2,0,LANTERN);
            }
        }
    }

    private static void stall(Stonework p,Goods g){
        p.box(-7,0,-5,7,0,4,STRIPPED_SPRUCE_LOG);
        p.frame(-7,0,-5,7,4,DARK_OAK_PLANKS);
        p.box(-6,1,-4,6,4,-4,g.cloth);
        p.box(-4,1,-4,4,4,-4,BIRCH_PLANKS);
        p.box(-1,1,-4,1,3,-4,AIR);
        for(int s:SIDES){
            for(int z:new int[]{-4,3}){
                p.post(6*s,1,z,9,OAK);
                p.put(6*s,5,z,GOLD);
                p.put(6*s,9,z,LIT);
            }
            p.lamp(5*s,6,3,3,false);
            p.box(s*4-1,1,-3,s*4+1,1,-2,g.stuff);
            p.across(s*4-1,2,-3,s*4+1,g.stuff);
            p.put(s*3,3,-3,s<0?g.right:BARREL);
            p.put(s*6,1,0,BARREL);
            p.put(s*6,2,0,LANTERN);
            p.put(s*5,1,1,g.right);
            p.stair(s*4,1,4,SPRUCE_STAIRS,NORTH);
        }
        p.box(-4,1,1,4,1,2,SPRUCE_PLANKS);
        p.across(-4,1,2,4,DARK_OAK_LOG);
        p.put(-2,2,2,cargo(g.left));
        p.put(2,2,2,cargo(g.counter));
        p.put(0,2,1,HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.across(-6,6,3,6,OAK);
        p.across(-6,6,-4,6,OAK);
        for(int x=-7;x<=7;x++){
            var b=Math.floorMod(x+1,4)<2?g.cloth:WOOL.white();
            p.along(x,9,-1,1,b);
            for(int s:SIDES){
                p.put(x,8,2*s,b);
                p.put(x,8,3*s,b);
                p.put(x,7,4*s,b);
                if(x%2==0)p.put(x,6,4*s,g.cloth);
            }
        }
        mast(p,0,10,0,4,true);
        p.lamp(0,8,0,3,false);
    }

    private static void fountain(Stonework p){
        for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
            double r=Math.hypot(x,z);
            if(r>15.18)continue;
            p.put(x,0,z,(x+z)%4==0?SEA_LANTERN:MINT);
            if(r>14.3){
                p.put(x,1,z,BOND);
                slab(p,x,2,z,QUARTZ_SLAB);
            }else if(r>12.8){
                p.put(x,1,z,TEAL);
                p.put(x,2,z,(x+z)%4==0?CHISELED_QUARTZ_BLOCK:PALE);
            }else p.put(x,1,z,WATER);
        }
        base(p,0,1,0,6,6,3,LOW);
        base(p,0,2,0,5,5,3,PALE);
        base(p,0,3,0,4,4,2,WHITE);
        for(int s:SIDES)for(int t:SIDES){
            shaft(p,2*s,3,2*t,5,false);
            base(p,9*s,2,9*t,2,2,1,PALE);
            StoneVigil.statuette(p,9*s,3,9*t,t>0?SOUTH:NORTH);
        }
        p.box(-1,1,-1,1,19,1,BOND);
        bowl(p,8,7);
        bowl(p,14,4);
        base(p,0,17,0,2,2,1,TEAL);
        base(p,0,18,0,3,3,1,PALE);
        base(p,0,19,0,2,2,1,WHITE);
        for(int z=-1;z<=1;z++){
            ring(p,0,26,z,7,GOLD);
            ring(p,0,26,z,6,z==0?COPPER:BRASS);
        }
        p.across(-3,23,0,3,BRASS);
        p.across(-4,24,0,4,GOLD);
        p.post(0,24,0,31,GOLD);
        p.rib(0,31,0,-4,26,0,PALE);
        p.rib(1,30,0,3,26,0,BOND);
        for(int i=0;i<5;i++)p.across(-4+i,26+i,0,3-i/2,WHITE);
        p.post(-5,24,0,26,GOLD);
        p.put(-5,26,0,LIT);
        p.put(-4,25,0,BRASS);
        p.put(4,25,0,BRASS);
        for(int s:SIDES)for(int x=-5;x<=5;x++)p.put(x,22+(x%2==0?1:0),s,TEAL);
        mast(p,0,33,0,4,false);
    }

    private static void bowl(Stonework p,int y,int r){
        base(p,0,y-2,0,r-2,r-2,1,TEAL);
        base(p,0,y-1,0,r-1,r-1,2,PALE);
        base(p,0,y,0,r,r,r/2,WHITE);
        base(p,0,y+1,0,r,r,r/2,BOND);
        base(p,0,y+1,0,r-1,r-1,r/2,WATER);
        p.box(-1,y+1,-1,1,y+1,1,WHITE);
        for(Direction face:FACES){
            var q=p.facade(0,0,0,face);
            q.put(0,y+1,r,WATER);
            for(int s:SIDES){
                q.put(s,y+1,r,GOLD);
                q.put(s,y,r,LIT);
                q.put(s,y-1,r-1,BOND);
            }
            int bottom=y==8?2:10;
            var stream=WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,8);
            for(int h=bottom;h<=y+1;h++)q.put(0,h,r+1,stream);
        }
    }
}
