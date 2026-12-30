package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import java.util.List;

/** The eight runners occupy live, gated stalls. The weigh room and hayloft
 * open onto the same landing. Keep the centre passage clear for horses. */
final class RedStables {
    private RedStables(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG,WOOD=STRIPPED_SPRUCE_LOG;
    private static final Block RED=WOOL.red(),SHADE=RED_NETHER_BRICKS;
    static final String[] NAMES={"Inkblot","Button","Miss Trial","Breadknife",
        "Storm at Sea","Forty Winks","Moth","Weathercock"};
    private static final Variant[] COATS={Variant.BLACK,Variant.CREAMY,Variant.GRAY,Variant.DARK_BROWN,
        Variant.WHITE,Variant.CHESTNUT,Variant.BROWN,Variant.CREAMY};
    static final CivicPlan PLAN=new CivicPlan(RedStables::build,true);
    static int stall(int i){return -712+7*i;}

    static void place(OathholdCanvas c){
        if(!c.intersects(-721,-97,-641,-46))return;
        PLAN.place(c);
        for(int i=0;i<NAMES.length;i++){
            var runner=c.spawnMob(stall(i),1,-87,EntityTypes.HORSE,0,true);
            if(runner==null)continue;
            runner.setComponent(DataComponents.HORSE_VARIANT,COATS[i]);
            runner.setCustomName(Component.literal(NAMES[i]));
        }
        Nosebag.notes(c);
    }

    private static void build(Stonework p){
        // A bridle path, stone runnels and a wide apron for turning out.
        for(int x=-718;x<=-646;x++)for(int z=-94;z<=-73;z++){
            int n=Math.floorMod(x*37+z*19+x*z,17);
            Block b=z==-79 || z==-73?MID:x%7==0 && z< -79?SPRUCE_PLANKS:
                n<2?PACKED_MUD:n<6?COARSE_DIRT:n<8?GRAVEL:n==16?ROOTED_DIRT:DIRT;
            p.put(x,0,z,b);
        }
        p.box(-715,1,-92,-659,10,-92,SPRUCE_PLANKS);
        p.box(-715,7,-92,-659,7,-82,SPRUCE_PLANKS);
        for(int x:new int[]{-715,-659}){
            for(int z=-92;z<=-82;z++){
                p.post(x,1,z,16-Math.abs(z+87),z%2==0?WOOD:BIRCH_PLANKS);
                if(z%2==0)p.post(x,3,z,4,IRON_BARS);
                if(Math.abs(z+87)<2)p.post(x,11,z,13,HONEY);
            }
            for(int y:new int[]{1,6,7,10})p.along(x,y,-92,-82,OAK);
        }
        for(int j=0;j<=8;j++){
            int x=-715+7*j;
            p.box(x,1,-92,x,2,-83,OAK);
            p.along(x,3,-92,-83,SPRUCE_FENCE);
            p.along(x,7,-93,-80,OAK);
            for(int z:new int[]{-92,-83}){
                p.post(x,1,z,13,OAK);
                p.put(x,1,z,LOW);
                p.put(x,2,z,WOOD);
                p.put(x,6,z,BRASS);
                p.put(x,9,z,GOLD);
            }
            p.rib(x,4,-83,x,6,-81,WOOD);
            p.lamp(x,6,-80,2,false);
            if(j<8)box(p,j);
        }
        for(int z:new int[]{-92,-82}){
            for(int y:new int[]{6,7,10,11})p.across(-715,y,z,-659,y==10?WOOD:OAK);
        }
        // Paired gables cut the ridge, the end ones taking a hoist.
        for(int j=-7;j<=7;j++){
            int y=18-Math.abs(j);
            p.box(-717,y-1,-87+j,-657,y,-87+j,SHADE);
            if(j==0 || Math.abs(j)==7)p.across(-717,y,-87+j,-657,j==0?BRASS:RED);
            if(j==0)p.across(-717,y+1,-87,-657,DARK_OAK_SLAB);
            for(int x:new int[]{-717,-701,-687,-673,-657}){
                p.post(x,y-1,-87+j,y+1,x==-687 || Math.abs(j)==7?GOLD:DARK);
            }
        }
        for(int i=0;i<4;i++){
            int x=-708+14*i;
            for(int k=-5;k<=5;k++){
                int top=18-Math.abs(k);
                p.post(x+k,11,-81,top,OAK);
                if(Math.abs(k)<=2)p.post(x+k,12,-81,top-1,k==0?WOOD:k<0?HONEY:PEARL);
                p.box(x+k,top,-82,x+k,top+1,-80,SHADE);
                p.post(x+k,top,-79,top+1,k==0?GOLD:BRASS);
                p.rib(x+k,top,-81,x+k,top,-87,SHADE);
            }
            p.across(x-5,12,-80,x+5,WOOD);
            p.along(x,16,-81,-77,OAK);
            p.rib(x,14,-81,x,16,-78,WOOD);
            p.post(x,12,-77,15,IRON_CHAIN);
            p.put(x,11,-77,i%2==0?HAY_BLOCK:LIT);
            mast(p,x,19,-81,4,i%2==0);
        }
        loft(p);
        shoe(p.facade(-710,0,-60,EAST));
        school(p.facade(-691,0,-60,SOUTH));
        wash(p.facade(-668,0,-75,SOUTH));
        afternoon(p);
        p.put(-715,1,-83,GILDED_BLACKSTONE);
    }

    // A low bank opposite the boxes, broken at each of the standing
    // grooms' routes. The gap to the gates is a full turning circle.
    private static void rail(Stonework p,int x,int z,int count,Block end){
        for(int i=0;i<count;i++)p.stair(x+i,1,z,DARK_OAK_STAIRS,SOUTH);
        p.put(x+count,1,z,end);
        if(end==BARREL)p.put(x+count,2,z,FLOWER_POT);
        if(end==CRAFTING_TABLE)p.put(x+count,2,z,LANTERN);
    }

    private static void afternoon(Stonework p){
        // Pip has his own place to read beside Inkblot's door.
        for(int i=0;i<2;i++)p.stair(-715+i,1,-77,DARK_OAK_STAIRS,SOUTH);
        p.put(-712,1,-77,BARREL);
        p.put(-712,2,-77,POTTED_CORNFLOWER);
        rail(p,-708,-76,3,CRAFTING_TABLE);
        rail(p,-700,-76,3,HAY_BLOCK);
        rail(p,-692,-76,2,BARREL);
        for(int i=0;i<2;i++)p.stair(-686+i,1,-76,DARK_OAK_STAIRS,SOUTH);
        // Rinse buckets at the back of the runnels. Leave both the
        // gap between the troughs and the promenade free.
        for(int x:new int[]{-674,-667}){
            rail(p,x,-72,2,WATER_CAULDRON);
            p.across(x,0,-72,x+2,LOW);
            p.across(x,0,-73,x+1,SPRUCE_PLANKS);
        }
        // A short seat on each curb, in the gaps between gates.
        // Keep two clear lanes for a horse to turn on either side.
        for(int x:new int[]{-679,-665})for(int i=0;i<2;i++)p.stair(x+i,1,-79,DARK_OAK_STAIRS,SOUTH);
        for(int z=-86;z<=-84;z++)p.stair(-652,1,z,DARK_OAK_STAIRS,WEST);
        rail(p,-655,-74,3,BARREL);
        rail(p,-650,-74,3,CRAFTING_TABLE);
        // The announcer's south bench faces the last striped bar.
        rail(p,-694,-46,3,BARREL);
        p.across(-694,0,-46,-691,OAK);
        p.across(-694,0,-47,-692,SPRUCE_PLANKS);
    }

    private static void saddler(Stonework p,int i){
        int x=stall(i);
        for(int k=-1;k<=2;k++)p.stair(x+k,8,-83,DARK_OAK_STAIRS,SOUTH);
        // A different task at each high window. Keep both the long
        // hay aisle and the shorter paths into the straw open.
        p.put(x+3,8,-90,switch(i){
            case 0,5 -> CRAFTING_TABLE;
            case 1 -> SMITHING_TABLE;
            case 2,6 -> LOOM;
            case 3 -> COMPOSTER;
            case 4 -> CAULDRON;
            default -> CARTOGRAPHY_TABLE;
        });
        p.post(x+3,8,-91,10,i%2==0?WOOD:SPRUCE_PLANKS);
        p.put(x+3,9,-91,i==0 || i==3?HAY_BLOCK:BARREL);
        p.put(x+3,10,-91,i==2 || i==6?RED:BRASS);
        p.put(x+3,10,-90,SPRUCE_SLAB);
        if(i==5)p.put(x+3,9,-90,POTTED_FERN);
        if(i==0 || i==6)p.lamp(x+3,9,-90,0,false);
    }

    private static void box(Stonework p,int i){
        int x=stall(i);
        p.box(x-2,0,-91,x+3,0,-84,i%2==0?HAY_BLOCK:PACKED_MUD);
        p.box(x-1,3,-92,x+2,5,-92,IRON_BARS);
        for(int k=-2;k<=3;k++){
            int edge=k<=0?-k:k-1;
            p.put(x+k,1,-83,edge==0?DARK_OAK_FENCE_GATE:SPRUCE_FENCE);
            p.put(x+k,5,-83,edge==2?OAK:WOOD);
            p.put(x+k,8,-82,edge==2?OAK:SPRUCE_FENCE);
            p.put(x+k,6,-81,GOLD);
            p.post(x+k,7,-81,10,edge==2?SHADE:RED);
            p.put(x+k,11,-81,BRASS);
            if(edge<2)p.put(x+k,6,-81,RED);
            if(edge==0)p.put(x+k,5,-81,BRASS);
        }
        for(int k:new int[]{-2,3}){
            p.put(x+k,1,-91,k<0?HAY_BLOCK:CAULDRON);
            p.put(x+k,1,-84,OAK);
            p.put(x+k,4,-83,OAK);
        }
        p.put(x-2,0,-82,GILDED_BLACKSTONE);
        p.put(x-2,1,-82,CHISELED_RESIN_BRICKS);
        p.put(x+3,1,-82,i%2==0?BARREL:HAY_BLOCK);
        p.put(x+3,2,-82,i%2==0?FLOWER_POT:LANTERN);
        p.along(x,6,-92,-82,OAK);
        p.lamp(x,5,-89,1,false);
    }

    private static void loft(Stonework p){
        for(int i=0;i<8;i++){
            int x=stall(i);
            for(int a=-2;a<=1;a++){
                p.post(x+a,8,-91,8+Math.floorMod(i*3+a,3),HAY_BLOCK);
                if(a%2==0)p.put(x+a,8,-90,i%2==0?BARREL:HAY_BLOCK);
            }
            p.put(x-2,8,-84,i==6?CARTOGRAPHY_TABLE:BARREL);
            p.put(x-2,9,-84,i==6?LANTERN:HAY_BLOCK);
            p.along(x,11,-91,-82,WOOD);
            p.lamp(x,10,-87,0,false);
            saddler(p,i);
        }
        p.box(-659,8,-91,-659,10,-89,AIR);
        p.box(-659,7,-92,-652,7,-89,OAK);
        for(int x:new int[]{-658,-652}){
            p.along(x,8,-92,-89,SPRUCE_FENCE);
            p.post(x,1,-91,7,WOOD);
        }
        p.across(-658,8,-92,-652,DARK_OAK_FENCE);
        p.along(-658,8,-91,-89,AIR);
        for(int i=1;i<=7;i++){
            int z=-81-i;
            for(int x=-656;x<=-654;x++){
                p.post(x,1,z,i-1,SPRUCE_PLANKS);
                p.stair(x,i,z,SPRUCE_STAIRS,NORTH);
            }
            for(int x:new int[]{-657,-653}){
                p.post(x,1,z,i,WOOD);
                p.put(x,i+1,z,SPRUCE_FENCE);
            }
        }
        p.post(-648,1,-88,5,OAK);
        p.box(-650,1,-90,-646,2,-89,HAY_BLOCK);
        p.box(-650,3,-90,-648,3,-89,HAY_BLOCK);
        p.across(-650,6,-88,-646,WOOD);
        for(int x:new int[]{-650,-646})p.lamp(x,5,-88,2,false);
        p.across(-650,1,-85,-646,SPRUCE_PLANKS);
        p.put(-648,1,-85,COMPOSTER);
        p.put(-650,2,-85,LANTERN);
        p.put(-646,2,-85,POTTED_CORNFLOWER);
    }
    private static void shoe(Stonework p){
        base(p,0,0,0,10,7,2,TUFF_BRICKS);
        p.box(-8,1,-5,8,6,-5,BRICKS);
        for(int s:SIDES){
            for(int x:new int[]{-8,0,8}){
                p.post(x,1,5*s,8,OAK);
                p.post(x,1,s*5,2,LOW);
                p.put(x,6,s*5,BRASS);
            }
            p.box(s*8,1,-4,s*8,2,4,BRICKS);
            p.across(-8,7,5*s,8,OAK);
            p.along(8*s,7,-5,5,OAK);
            p.lamp(4*s,6,5,2,false);
            p.box(4*s-1,3,-5,4*s+1,5,-5,HONEY);
            p.across(4*s-2,1,5,4*s,SPRUCE_PLANKS);
            p.put(4*s-2,2,5,ANVIL);
            p.put(4*s,2,5,s>0?LANTERN:GRINDSTONE);
            p.post(7*s,1,-4,2,BARREL);
            p.put(7*s,1,-3,SMITHING_TABLE);
            p.put(6*s,1,-4,s>0?CAULDRON:BLAST_FURNACE);
            p.post(8*s,2,1,7,OAK);
            p.across(-9,8,s*6,9,DARK);
            p.across(-9,9,s*6,9,RED);
        }
        for(int z=-6;z<=6;z++){
            int y=15-Math.abs(z);
            p.box(-10,y-1,z,10,y,z,SHADE);
            for(int s:SIDES){
                p.post(9*s,8,z,y-1,Math.abs(z)%3==0?OAK:BRICKS);
                p.post(10*s,y-1,z,y,GOLD);
            }
        }
        p.across(-10,16,0,10,OAK);
        p.box(-2,1,-4,2,7,-1,LOW);
        p.box(-1,2,-2,1,3,-1,AIR);
        p.across(-1,1,-1,1,MAGMA_BLOCK);
        p.across(-2,4,0,2,CHISELED_TUFF_BRICKS);
        p.box(-1,7,-4,1,18,-2,BRICKS);
        p.box(-1,18,-4,1,19,-2,LOW);
        p.put(0,19,-3,CAMPFIRE);
        for(int x:SIDES)for(int z:SIDES)p.post(x,20,-3+z,21,IRON_BARS);
        p.box(-1,22,-4,1,22,-2,DEEPSLATE_TILE_SLAB);
        p.put(-1,1,2,ANVIL);
        p.put(1,1,2,SMITHING_TABLE);
        p.put(0,1,5,LODESTONE);
        p.put(0,2,5,LIT);
        // Wait with Ro while the shoe cools. Both work tables, the
        // anvil and the path from The Copper Shoe stay in reach.
        for(int x=-2;x<=2;x++)p.stair(7,1,x,DARK_OAK_STAIRS,EAST);
        for(int z=-4;z<=-2;z++)p.stair(-3,1,z,DARK_OAK_STAIRS,EAST);
        for(int x=-7;x<=-5;x++){
            p.along(x,0,7,8,LOW);
            p.stair(x,1,7,DARK_OAK_STAIRS,NORTH);
        }
    }

    /** The exercise pen has a triple gate and three low practice bars.
     * Walk the outside of it to reach the announcer. */
    private static void school(Stonework p){
        base(p,0,0,0,8,11,3,PACKED_MUD);
        base(p,0,0,0,7,10,3,COARSE_DIRT);
        base(p,0,0,0,6,9,3,SANDSTONE);
        for(int side:SIDES){
            p.along(side*8,1,-8,8,OAK_FENCE);
            p.across(-5,1,side*11,5,OAK_FENCE);
            for(int e:SIDES){
                p.rib(side*8,1,8*e,side*5,1,11*e,OAK_FENCE);
                p.post(side*8,1,8*e,3,OAK);
                p.put(side*8,4,8*e,LANTERN);
                p.post(side*5,1,11*e,6,OAK);
                p.put(side*5,5,11*e,GOLD);
                mast(p,side*5,7,11*e,4,true);
            }
            for(int z=-5;z<=5;z+=5){
                int x=2*side+z/5;
                p.post(x,1,z,2,WOOD);
                p.put(x,3,z,z==0?RED:WHITE);
            }
        }
        for(int z=-5;z<=5;z+=5)p.across(z/5-1,1,z,z/5+1,z==0?RED:WHITE);
        for(int x=-1;x<=1;x++)p.put(x,1,-11,DARK_OAK_FENCE_GATE);
    }

    private static void wash(Stonework p){
        for(int s:SIDES){
            p.frame(7*s-5,1,-1,7*s+5,1,OAK);
            p.across(7*s-4,0,0,7*s+4,LOW);
            p.across(7*s-4,1,0,7*s+4,WATER);
            p.put(s*12,2,1,LANTERN);
            p.post(s*12,2,-1,5,WOOD);
            p.across(s*7-5,6,-1,s*7+5,OAK);
            p.post(s*2,1,-1,9,OAK);
            p.put(s*2,10,-1,GOLD);
            p.put(s*2,11,-1,END_ROD);
            p.lamp(s*8,5,-1,2,false);
            p.post(s*2,2,0,4,MINT);
            p.post(s*3,3,0,4,TEAL);
            p.put(s*4,3,0,END_ROD);
        }
        p.across(-2,8,-1,2,GOLD);
        p.post(0,9,-1,10,LIT);
        p.put(0,11,-1,GOLD);
    }
}
