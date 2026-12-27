package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.hash;

/** Lime plaster and persimmon tiles. The loft is reached behind
 * the kitchen. The sill over the table catches the morning light. */
final class ApricotHouse {
    private ApricotHouse(){}
    private static final Block BEAM=STRIPPED_SPRUCE_WOOD,BOARD=STRIPPED_OAK_WOOD,
        NUT=DARK_OAK_WOOD,LINEN=SMOOTH_SANDSTONE,TILE=RED_SANDSTONE;
    static void build(Stonework p){
        p.box(-6,0,-6,6,0,5,OAK_PLANKS);
        p.box(-6,1,-6,6,20,5,AIR);
        for(int i=0;i<6;i++){
            int y=i==0?0:i==1?1:i==2?5:i==3?6:i==4?10:11;
            p.frame(-6,y,-6,6,5,i==0?LOW:i==1?BOND:i==3?NUT:BEAM);
        }
        for(int y=2;y<=9;y++){
            if(y==5 || y==6)continue;
            p.frame(-6,y,-6,6,5,LINEN);
        }
        for(int s:SIDES){
            for(int z:new int[]{-6,5}){
                p.post(6*s,1,z,11,NUT);
                p.post(4*s,2,z,10,BEAM);
                p.rib(6*s,9,z,4*s,11,z,BEAM);
                p.rib(6*s,4,z,5*s,5,z,BOARD);
            }
            for(int z:new int[]{-3,2}){
                p.post(6*s,1,z,11,BEAM);
                p.corbel(7*s,5,z,SPRUCE_STAIRS,s==1?WEST:EAST);
                for(int i=1;i<=2;i++){
                    p.post(6*s,2,z+i,4,GLASS);
                    p.post(6*s,7,z+i,9,HONEY);
                    p.ledge(7*s,1,z+i,DARK_OAK_SLAB);
                }
            }
        }
        p.box(-5,6,-5,5,6,4,SPRUCE_PLANKS);
        p.box(-2,6,-4,1,6,-3,AIR);
        for(int i=0;i<6;i++)for(int z=-4;z<=-3;z++){
            p.post(-4+i,1,z,i,BEAM);
            p.stair(-4+i,1+i,z,OAK_STAIRS,EAST);
        }
        p.along(-5,0,-5,2,OAK_PLANKS);
        p.across(-3,7,-2,0,SPRUCE_FENCE);
        p.across(-2,7,-5,0,SPRUCE_FENCE);
        p.put(-2,8,-2,LANTERN);
        // Window seat, long dining table, stove and two cups.
        p.box(-5,1,1,-5,1,4,BRICKS);
        p.put(-5,2,1,FURNACE.defaultBlockState().setValue(net.minecraft.world.level.block.FurnaceBlock.FACING,EAST));
        p.put(-5,3,1,SMOOTH_STONE);
        p.put(-5,2,3,POTTED_DANDELION);
        p.put(-5,2,4,BARREL);
        p.put(-5,1,0,CAULDRON);
        p.put(-4,1,-1,CRAFTING_TABLE);
        p.post(4,1,-5,3,BOOKSHELF);
        p.post(3,1,-5,3,CHISELED_BOOKSHELF);
        p.put(4,4,-5,SOUL_LANTERN);
        p.across(0,1,1,3,OAK_PLANKS);
        p.ledge(-1,1,1,OAK_SLAB);
        p.put(3,2,1,SEA_PICKLE.defaultBlockState()
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,false));
        p.put(2,2,1,FLOWER_POT);
        p.put(1,2,1,CAKE);
        p.put(0,2,1,FLOWER_POT);
        for(int s:SIDES){
            p.stair(1,1,1+s*2,SPRUCE_STAIRS,s==1?SOUTH:NORTH);
            p.stair(2,1,1+s*2,SPRUCE_STAIRS,s==1?SOUTH:NORTH);
        }
        p.lamp(1,5,1,1,false);
        p.put(5,1,4,BARREL);
        p.put(4,1,4,LOOM);
        p.put(5,2,4,POTTED_CORNFLOWER);
        p.box(-3,1,5,-1,4,5,AIR);
        p.post(-4,1,5,5,NUT);
        p.post(0,1,5,5,BEAM);
        p.box(1,2,5,3,4,5,GLASS);
        p.ledge(1,1,6,SPRUCE_SLAB);
        p.ledge(2,1,6,SPRUCE_SLAB);
        p.ledge(3,1,6,SPRUCE_SLAB);
        p.post(5,3,5,4,HONEY);
        p.box(-2,2,-6,2,4,-6,GLASS);
        p.box(-2,8,-6,2,9,-6,GLASS);
        p.put(5,7,-4,BARREL);
        p.put(5,7,-3,BARREL);
        p.put(5,8,-4,LANTERN);
        p.put(5,8,-3,FLOWER_POT);
        p.post(-4,7,4,9,BOOKSHELF);
        p.post(-3,7,4,8,BOOKSHELF);
        p.put(-3,9,4,LANTERN);
        p.box(-2,7,0,2,7,2,CARPET.orange());
        p.box(-1,7,1,1,7,1,CARPET.yellow());
        p.across(1,7,4,4,STRIPPED_OAK_LOG);
        p.put(2,8,4,POTTED_AZURE_BLUET);
        // Place both halves of the bed with the same rotation.
        for(int i=0;i<2;i++)p.put(4,7,-3-i,BED.orange().defaultBlockState()
            .setValue(net.minecraft.world.level.block.BedBlock.FACING,NORTH)
            .setValue(net.minecraft.world.level.block.BedBlock.PART,i==1?
                net.minecraft.world.level.block.state.properties.BedPart.HEAD:
                net.minecraft.world.level.block.state.properties.BedPart.FOOT));

        loft(p);
        roof(p);
        porch(p);
        pump(p);
    }
    // The baskets of letters go by the windows where the ink can
    // dry. The other chair stays by Talla's side of the room.
    private static void loft(Stonework p){
        for(int x=-5;x<=5;x++){
            if(x!=0 && abs(x)<5)p.corbel(x,11,-5,SPRUCE_STAIRS,NORTH);
            if(abs(x)<=2)p.ledge(x,10,-5,DARK_OAK_SLAB);
        }
        for(int z=-5;z<=-1;z++){
            p.ledge(5,10,z,DARK_OAK_SLAB);
            if(z==-1 || z==-5){
                p.post(5,7,z,9,STRIPPED_SPRUCE_LOG);
                p.post(3,7,z,10,SPRUCE_FENCE);
                p.ledge(4,10,z,SPRUCE_SLAB);
                p.ledge(5,10,z,SPRUCE_SLAB);
            }
        }
        for(int k=-4;k<=-2;k++){
            p.ledge(3,10,k,DARK_OAK_SLAB);
            p.put(4,10,k,k==-3?LIT:WOOL.orange());
        }
        p.put(5,8,-3,POTTED_AZURE_BLUET);
        p.put(4,7,-2,BARREL);
        p.put(5,7,-2,LOOM);
        p.put(5,8,-2,CARVED_PUMPKIN);
        p.put(5,9,-2,LANTERN);
        p.across(-2,7,-5,-1,BOOKSHELF);
        p.put(-2,8,-5,FLOWER_POT);
        p.put(-1,8,-5,LANTERN);
        p.put(0,7,-5,FLETCHING_TABLE);
        p.post(-5,7,-5,9,BOOKSHELF);
        p.post(-4,7,-5,9,CHISELED_BOOKSHELF);
        p.post(-3,7,-5,8,CHISELED_BOOKSHELF);
        p.put(-3,9,-5,POTTED_RED_TULIP);
        p.post(-5,7,2,9,BARREL);
        p.post(-5,7,3,8,BOOKSHELF);
        p.put(-5,9,3,POTTED_OXEYE_DAISY);
        p.put(5,7,1,CARTOGRAPHY_TABLE);
        p.put(5,7,2,BARREL);
        p.put(5,8,2,LANTERN);
        p.stair(4,7,3,OAK_STAIRS,EAST);
        p.stair(2,7,3,OAK_STAIRS,WEST);
        p.put(3,8,4,FLOWER_POT);
        p.put(1,8,4,LANTERN);
        p.lamp(-1,15,1,4,false);
        p.lamp(2,13,-1,2,false);
        p.ledge(3,9,4,SPRUCE_SLAB);
        p.ledge(4,9,4,SPRUCE_SLAB);
        p.put(4,10,4,POTTED_RED_TULIP);
        p.put(3,10,4,LANTERN);
    }
    private static int slope(int a){return switch(a){
        case 0->17;
        case 1->16;
        case 2->15;
        case 3->14;
        case 4->13;
        case 5->12;
        case 6,7->11;
        default->10;
    };}
    private static void roof(Stonework p){
        for(int x=-8;x<=8;x++){
            int a=abs(x),low=slope(a);
            for(int v:new int[]{5,-6}){
                if(low>11)p.post(x,11,v,low-1,a==0?BEAM:LINEN);
                if(a<6){
                    p.put(x,low-1,v,NUT);
                    p.put(x,low-2,v,BOARD);
                }
            }
            for(int z=-8;z<=7;z++){
                int y=low+((z<=-7 || z>=6) && a>=6?1:0);
                var way=x>0?WEST:EAST;
                p.put(x,y-1,z,z%3==0?NUT:BEAM);
                if(a==0)p.put(x,y,z,RED_SANDSTONE);
                else if(a==7)p.put(x,y,z,CUT_RED_SANDSTONE);
                else p.stair(x,y,z,z%3==0?ACACIA_STAIRS:RED_SANDSTONE_STAIRS,way);
                if(z==7 || z==-8){
                    p.put(x,y-1,z,NUT);
                    if(a>0)p.corbel(x,y-2,z,DARK_OAK_STAIRS,way);
                }
            }
        }
        p.along(0,18,-9,8,NUT);
        for(int s:SIDES){
            int z=s>0?8:-9;
            p.put(0,19,z,BRASS);
            p.put(0,20,z,LANTERN);
        }
        // Round loft window, amber slats on the inside.
        for(int u=-3;u<=3;u++)for(int y=7;y<=13;y++){
            int d=u*u+(10-y)*(10-y);
            if(d>10)continue;
            p.put(u,y,5,d>7?BEAM:d<=2?LIT:HONEY);
            if(d<=7 && u%2==0)p.put(u,y,6,OAK_FENCE);
            if(d>7)p.put(u,y,6,STRIPPED_MANGROVE_WOOD);
        }
        // A little dovecote with its own saddle roof across the ridge.
        p.box(-5,14,-3,-1,19,2,LINEN);
        p.box(-4,15,-2,-2,19,1,AIR);
        for(int s:SIDES){
            int u=-3+s*2;
            p.post(u,14,2,20,BEAM);
            p.post(u,14,-3,20,BEAM);
            p.post(u,16,-1,18,HONEY);
        }
        p.box(-4,16,2,-2,18,2,HONEY);
        p.post(-4,16,3,18,BEAM);
        p.post(-2,16,3,18,BEAM);
        p.put(-3,17,2,LIT);
        p.post(-3,16,3,18,DARK_OAK_FENCE);
        for(int u=-4;u<=4;u++){
            int y=23-abs(u);
            if(abs(u)<=2)p.box(-3+u,19,-3,-3+u,y,2,BEAM);
            for(int z=-4;z<=3;z++){
                p.put(-3+u,y-1,z,NUT);
                if(u==0)p.put(-3,y,z,RED_SANDSTONE);
                else p.stair(-3+u,y,z,abs(u)==2?ACACIA_STAIRS:RED_SANDSTONE_STAIRS,u>0?WEST:EAST);
            }
        }
        p.along(-3,24,-5,4,NUT);
        p.put(-3,25,4,GOLD);
        p.put(-3,25,-5,GOLD);
    }
    private static void porch(Stonework p){
        p.box(-7,0,6,7,0,9,OAK_PLANKS);
        for(int x=-8;x<=8;x++){
            for(int z=6;z<=10;z++){
                int y=9-(z-6)/2+(abs(x)>=7?1:0);
                p.put(x,y-1,z,z==10 || abs(x)>=7?NUT:SPRUCE_PLANKS);
                if(z%2==1)p.put(x,y,z,RED_SANDSTONE);
                else p.stair(x,y,z,x%2==0?ACACIA_STAIRS:RED_SANDSTONE_STAIRS,NORTH);
            }
        }
        for(int x:new int[]{-6,0,6}){
            p.post(x,1,9,7,BEAM);
            p.put(x,1,9,LOW);
            p.put(x,2,9,ASHLAR);
            p.corbel(x+1,5,9,SPRUCE_STAIRS,WEST);
            p.corbel(x-1,5,9,SPRUCE_STAIRS,EAST);
        }
        for(int x:new int[]{-5,-1,4})p.lamp(x,5,10,1,false);
        for(int x=1;x<=7;x++){
            p.leaf(x,6,10,x%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            p.leaf(x,5,11,FLOWERING_AZALEA_LEAVES);
            if(x%2==1)p.leaf(x,4,11,FLOWERING_AZALEA_LEAVES);
            p.put(x,1,9,x==1?BARREL:x==7?COMPOSTER:SPRUCE_PLANKS);
            p.put(x,2,9,x==1?LANTERN:x==5?POTTED_FLOWERING_AZALEA:x==2?FLOWER_POT:PACKED_MUD);
        }
        for(int x:new int[]{-5,-4})p.stair(x,1,7,SPRUCE_STAIRS,NORTH);
        p.put(-5,1,6,BARREL);
        p.put(-4,1,9,OAK_FENCE);
        p.ledge(-4,2,9,OAK_SLAB);
        p.put(-4,3,9,FLOWER_POT);
        p.post(7,3,8,7,COPPER);
        p.put(7,1,8,CAULDRON);
        p.put(7,2,8,COPPER);
    }
    private static void pump(Stonework p){
        var a=p.facade(10,0,-3,SOUTH);
        for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++){
            a.post(u,-5,v,-1,TUFF);
            a.put(u,0,v,STONE_BRICKS);
        }
        for(int s:SIDES)for(int t:SIDES){
            int x=2*s,z=2*t;
            a.post(x,1,z,2,STONE_BRICKS);
            a.rib(x,3,z,s,17,t,NUT);
            a.post(s,17,t,22,BEAM);
            a.put(s,23,t,COPPER);
            a.put(s,24,t,BRASS);
            a.put(s,25,t,LANTERN);
        }
        a.frame(-2,8,-2,2,2,BEAM);
        a.frame(-1,15,-1,1,1,BEAM);
        a.post(0,1,0,22,COPPER);
        a.box(-1,20,-1,1,22,1,SPRUCE_WOOD);
        a.along(0,21,-3,3,COPPER);
        a.put(0,21,4,GOLD);
        a.put(0,23,0,LIT);
    }
}
