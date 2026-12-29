package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;
import net.minecraft.world.item.DyeColor;

/** The Leaping Marlin. Ground floor salt kitchen and dining booths,
 * guest rooms around a common hearth, and the lookout over the pier.
 * Local x runs north, toward the Admiralty. */
final class LeapingMarlin {
    private LeapingMarlin(){}
    static final int Z=52;
    static final Block POST=DARK_OAK_LOG,OAK=STRIPPED_DARK_OAK_LOG,WOOD=SPRUCE_PLANKS;
    static final Block TILE=DYED_TERRACOTTA.orange(), EDGE=DARK_OAK_PLANKS;
    static final Block FISH=WOOL.lightBlue(), DEEP=WOOL.blue();

    static void stay(OathholdCanvas c){
        for(int s:SIDES)for(int x=7;x<=13;x+=3)
            c.bed(509,11,Z-s*x,s<0?DyeColor.LIGHT_BLUE:DyeColor.ORANGE,WEST);
        c.lecternBook(521,2,45,EAST,"Half a Fish","Len the Steward",List.of(
            "A bowl each. Half a fish each. Two pickles if you show us your hands and there is tar on them. No money until the water runs clear.",
            "When that boy with the key came in there was a dead fish in his coat pocket. He asked for a knife. It was a present for the cat."));
        c.lecternBook(525,11,53,SOUTH,"Room Six","A guest upstairs",List.of(
            "The tide book passed this way. I saw the dripping pages, tied in a bundle with a blue strip of cloth. Our cook put them behind the chimney.",
            "Someone came for them after dark. It was the baker's daughter. The man in grey was outside all night, counting boats."));
        c.lecternBook(518,10,86,EAST,"The Third Pot","Nim, soup runner",List.of(
            "I kept the third pot hot on this balcony. A woman on the pier sent me up again and again. One more boat. One more mouth.",
            "For the last one she held the bowl for him. He had spent the whole night on the tiller and his hands would not open."));
    }

    static void build(Stonework p){
        p.box(-16,1,-12,16,1,12,WOOD);
        p.box(-16,10,-12,16,10,12,WOOD);
        p.box(-16,19,-12,16,19,12,EDGE);
        for(int u:new int[]{-15,-9,-3,3,9,15}){
            for(int y:new int[]{1,10,19})p.along(u,y,-12,12,OAK);
        }
        for(int s:SIDES){
            outside(p.facade(0,0,s*11,s>0?SOUTH:NORTH),s>0);
            end(p.facade(15*s,0,0,s>0?EAST:WEST),s>0);
        }
        pitch(p.facade(0,0,0,EAST),0,20,16,-16,14,13,TILE,BRICKS);
        for(int z:new int[]{-11,11}){
            var q=p.facade(0,0,z,z>0?SOUTH:NORTH);
            gable(q,-6,10,16,true);
            gable(q,10,7,10,false);
            q.post(3,18,1,27,POST);
            q.put(3,25,2,LIT);
            q.across(-17,18,2,17,EDGE);
            q.across(-17,19,2,17,POST);
        }
        for(int k:SIDES){
            int u=9*k;
            p.box(u-1,20,-5,u+1,k<0?35:31,-3,BRICKS);
            int top=k<0?35:31;
            p.box(u-2,top,-6,u+2,top,-2,LOW);
            p.box(u-1,top+1,-5,u+1,top+1,-3,BRICKS);
            for(int j:SIDES)for(int n:SIDES)p.put(u+j,top+2,-4+n,BRICK_WALL);
            p.put(u,top+2,-4,CAMPFIRE);
            p.box(u-1,top+3,-5,u+1,top+3,-3,STONE_BRICKS);
        }
        marlin(p.facade(-6,21,15,SOUTH));
        terrace(p);
        kitchen(p);
        chambers(p);
        steps(p);
    }

    private static void outside(Stonework q,boolean front){
        q.box(-15,2,0,15,18,0,CALCITE);
        for(int x=-15;x<=15;x+=6){
            q.post(x,2,1,19,POST);
            q.put(x,2,1,LOW);
            q.put(x,10,2,BRASS);
            for(int s:SIDES)for(int y:new int[]{7,16}){
                if(x*s<15)q.rib(x,y,1,x+s*2,y+2,1,OAK);
            }
        }
        for(int y:new int[]{2,9,10,11,18}){
            q.across(-15,y,0,15,EDGE);
            q.across(-15,y,1,15,y==10?OAK:EDGE);
        }
        for(int x=-12;x<=12;x+=6){
            for(int y:new int[]{4,13}){
                q.box(x-1,y,0,x+1,y+3,0,HONEY);
                q.put(x,y+1,0,LIT);
                q.across(x-2,y-1,1,x+2,OAK);
                if(y>10){
                    for(int s:SIDES){
                        q.leaf(x+s,y-1,2,AZALEA_LEAVES);
                        q.put(x+s,y,2,s>0?ALLIUM:CORNFLOWER);
                    }
                    q.leaf(x,y-1,2,FLOWERING_AZALEA_LEAVES);
                }
            }
        }
        q.box(-2,2,-1,2,7,2,AIR);
        q.across(-3,8,1,3,POST);
        for(int s:SIDES){
            q.post(3*s,2,2,8,OAK);
            q.put(3*s,4,3,LIT);
            q.put(3*s,5,3,DARK_OAK_SLAB);
        }
        if(front){
            q.across(-4,8,4,4,EDGE);
            for(int i=-4;i<=4;i++)q.along(i,8,2,4,WOOD);
            for(int s:SIDES){
                q.post(3*s,2,4,9,POST);
                q.put(3*s,9,4,TILE);
                q.lamp(3*s,7,3,2,false);
                q.put(4*s,2,5,BARREL);
                q.put(4*s,3,5,POTTED_RED_TULIP);
            }
            for(int j=0;j<4;j++)q.across(j-4,9+j,3,4-j,TILE);
        }
    }

    private static void end(Stonework q,boolean doors){
        q.box(-11,2,0,11,19,0,WOOD);
        for(int x:new int[]{-11,-5,5,11}){
            q.post(x,2,1,19,POST);
            for(int s:SIDES)for(int y:new int[]{6,15})
                if(x*s<11)q.rib(x,y,1,x+s*3,y+3,1,OAK);
        }
        for(int y:new int[]{2,10,18,19})q.across(-11,y,1,11,EDGE);
        for(int y:new int[]{4,13}){
            q.box(-3,y,0,3,y+3,0,HONEY);
            for(int j=-3;j<=3;j+=3)q.post(j,y,0,y+3,POST);
            for(int s:SIDES)q.put(s*2,y+1,0,LIT);
        }
        if(doors){
            q.box(-2,2,0,2,6,2,AIR);
            q.across(-3,7,1,3,TILE);
        }
        for(int x=-12;x<=12;x++){
            int h=33-Math.abs(x);
            q.post(x,20,0,h,CALCITE);
            q.put(x,h,1,EDGE);
            if(x%4==0)q.post(x,20,1,h,POST);
        }
        ring(q,0,25,2,3,TEAL);
        q.box(-1,24,1,1,26,1,LIT);
    }

    private static void gable(Stonework p,int center,int r,int rise,boolean light){
        var q=p.facade(center,19,0,SOUTH);
        for(int x=-r;x<=r;x++){
            int high=1+Math.round(rise*(r-Math.abs(x))/(float)r);
            q.post(x,1,1,high,light?CALCITE:WOOD);
            q.post(x,high-1,2,high,EDGE);
            if(x%r==0 || !light && x%4==0)q.post(x,0,2,high,OAK);
            q.box(x,high,-10,x,high+1,3,TILE);
            q.post(x,high,4,high+2,BOND);
            q.post(x,high,3,high+1,BRICKS);
        }
        if(!light)lancet(q,0,1,2,3,3,3,HONEY,LIT);
    }

    /** Pale billfish rising from a lapis wave, mounted in front of
     * the plaster of the large gable. */
    private static void marlin(Stonework p){
        Block[] ink={DEEP,FISH,WHITE,LOW,NIGHT,LIT,AZURE,GOLD};
        String[] mark={
            "      00         ",
            "      0100       ",
            "       01100     ",
            "      00111100   ",
            "     011111142000",
            "    011112222    ",
            "   011222233     ",
            "  011223  10     ",
            "  0123     0     ",
            "   02            ",
            "  1020           ",
            " 00  00          "
        };
        p.panel(-7,11,0,ink,mark);
        for(int j=0;j<mark.length;j++){
            for(int i=0;i<mark[j].length();i++)if(mark[j].charAt(i)!=' ')
                p.put(i-7,11-j,-1,TEAL);
        }
        for(int i=-8;i<=8;i++){
            int y=(int)Math.round(1.4*Math.sin(i*.7));
            p.post(i,-2,-1,y,BLUE);
            p.put(i,y,0,TEAL);
            p.put(i,y+1,0,i%3==0?LIT:GOLD);
        }
        p.put(5,7,1,NIGHT);
        p.rib(6,7,1,13,9,1,WHITE);
        p.put(13,9,1,LIT);
        p.rib(-4,0,1,-7,3,1,WATERGLASS);
        p.put(-7,4,1,WHITE);
        p.put(-5,3,1,PEARL);
        p.rib(0,1,1,3,3,1,MINT);
        p.rib(2,3,1,4,3,1,WHITE);
        p.put(4,2,1,LIT);
        p.put(5,3,1,PEARL);
        p.put(6,3,1,WHITE);
        p.put(7,4,1,WATERGLASS);
        for(int k:new int[]{-9,11}){
            p.post(k,-2,0,0,POST);
            p.leaf(k,0,1,AZALEA_LEAVES);
            p.leaf(k,-1,1,FLOWERING_AZALEA_LEAVES);
            p.leaf(k,-2,1,AZALEA_LEAVES);
            p.leaf(k,-2,2,AZALEA_LEAVES);
        }
    }

    private static void terrace(Stonework p){
        for(int s:SIDES){
            int x=10*s;
            for(int j=0;j<6;j++){
                int y=9-j/2,z=12+j;
                for(int u=-5;u<=5;u++){
                    p.put(x+u,y,z,(u&2)==0?WOOL.white():s<0?DEEP:WOOL.orange());
                    if(j==5 && (u&2)!=0)p.put(x+u,y-1,z,TILE);
                }
            }
            for(int u:SIDES){
                p.post(x+u*5,2,16,7,POST);
                p.rib(x+u*5,7,17,x+u*5,9,12,EDGE);
                p.lamp(x+u*4,6,16,2,false);
            }
            // Leave the raised serving end at x12 in place and keep
            // the full width of the walk through the front door.
            p.across(x-2,2,15,x+2,WOOD);
            p.put(x,3,15,LANTERN);
            for(int u=-2;u<=1;u++){
                p.stair(x+u,2,13,OAK_STAIRS,NORTH);
                p.stair(x+u,2,17,OAK_STAIRS,SOUTH);
            }
            for(int u:SIDES)p.put(x+u,3,15,HEAVY_WEIGHTED_PRESSURE_PLATE);
            pickles(p,x-2,3,15);
        }
    }

    // The old service route crossed the tops of two tables. Keep that
    // exact deck and landing, move the crockery past the seats, and put
    // an oak bench between two steps down to the aisle.
    private static void booth(Stonework p,int middle){
        p.box(middle-2,2,6,middle+2,2,9,WOOD);
        for(int s:SIDES){
            p.stair(middle+s*2,2,8,STONE_BRICK_STAIRS,s>0?WEST:EAST);
            p.put(middle+s*2,3,9,BARREL);
            p.put(middle+s*2,4,9,s>0?LANTERN:POTTED_BLUE_ORCHID);
        }
        p.across(middle-1,3,9,middle+1,EDGE);
        for(int x=middle-1;x<=middle+1;x++){
            p.stair(x,3,7,OAK_STAIRS,NORTH);
            p.put(x,4,9,x==middle?CAKE:LIGHT_WEIGHTED_PRESSURE_PLATE);
        }
    }

    private static void pickles(Stonework p,int x,int y,int z){
        p.put(x,y,z,SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.WATERLOGGED,false)
            .setValue(SeaPickleBlock.PICKLES,2));
    }

    private static void mess(Stonework p){
        booth(p,-4);
        booth(p,10);
        // Long common table beside the front door. Leave the straight
        // walk to the stairs and the gap behind Len's book untouched.
        p.along(4,2,5,8,WOOD);
        for(int z=5;z<=8;z++){
            p.stair(2,2,z,OAK_STAIRS,WEST);
            p.stair(6,2,z,OAK_STAIRS,EAST);
        }
        p.put(4,3,5,LANTERN);
        pickles(p,4,3,6);
        p.put(4,3,7,HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.put(4,3,8,CAKE);
        // Short table beside the barrel store.
        for(int x=-5;x<=-4;x++){
            p.stair(x,2,0,OAK_STAIRS,NORTH);
            p.put(x,2,2,WOOD);
            p.put(x,3,2,x==-5?FLOWER_POT:LIGHT_WEIGHTED_PRESSURE_PLATE);
        }
    }

    private static void kitchen(Stonework p){
        for(int x:new int[]{-7,0,7}){
            p.along(x,9,-10,10,OAK);
            for(int z:new int[]{-5,5})p.lamp(x,8,z,3,false);
        }
        p.box(6,2,-10,13,2,-9,BRICKS);
        for(int x:new int[]{7,9,11}){
            p.put(x,2,-9,SMOKER.defaultBlockState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,SOUTH));
            p.box(x-1,5,-10,x+1,5,-8,LOW);
            p.post(x,6,-9,9,TUFF_BRICKS);
            p.put(x,3,-9,CAULDRON);
        }
        p.along(13,2,-7,-1,BARREL);
        p.put(13,3,-6,CAKE);
        p.put(13,3,-4,POTTED_RED_MUSHROOM);
        p.put(13,3,-1,LANTERN);
        p.across(4,2,-3,10,EDGE);
        p.put(4,3,-3,WOOD);
        p.put(10,3,-3,WOOD);
        p.put(11,2,-3,CRAFTING_TABLE);
        p.put(4,4,-3,LANTERN);
        pickles(p,6,3,-3);
        p.put(8,3,-3,CAKE);
        p.put(10,4,-3,POTTED_FERN);
        for(int x=5;x<=8;x++)p.stair(x,2,-1,OAK_STAIRS,SOUTH);
        for(int x=-4;x<=2;x+=3){
            p.box(x,2,-9,x+1,3,-9,BARREL);
            p.put(x,4,-9,COMPOSTER);
        }
        mess(p);
        p.box(-7,2,-3,-6,3,-2,BARREL);
        p.put(-6,4,-2,LANTERN);
    }

    private static void chambers(Stonework p){
        p.box(-4,11,-10,4,17,-9,BRICKS);
        p.box(-2,11,-8,2,14,-8,LOW);
        p.box(-3,11,-7,3,11,-7,TUFF_BRICKS);
        p.put(0,12,-7,CAMPFIRE);
        for(int s:SIDES)p.post(2*s,12,-7,14,BRICKS);
        p.across(-3,15,-7,3,LOW);
        p.post(0,15,-9,18,BRICKS);
        p.frame(-5,10,-4,5,5,POST);
        for(int s:SIDES){
            for(int j:new int[]{5,8,11,14}){
                int u=s*j;
                p.box(u,11,-10,u,14,-7,WOOD);
                p.put(u,14,-7,LANTERN);
                p.post(u,15,-7,18,POST);
            }
            p.post(s*6,11,-7,17,POST);
            p.put(4*s,11,2,SPRUCE_PLANKS);
            p.put(4*s,12,2,LANTERN);
            p.across(s*4-2,11,8,s*4+2,SPRUCE_PLANKS);
            p.put(4*s,12,8,POTTED_AZURE_BLUET);
            p.put(4*s+1,12,8,LANTERN);
        }
        // A blue strip is still caught behind the chimney. The book
        // has gone, as the guest in Room Six described.
        p.put(-4,11,-8,CHISELED_BOOKSHELF.defaultBlockState()
            .setValue(ChiseledBookShelfBlock.FACING,SOUTH));
        p.put(-4,13,-8,WALL_BANNER.blue().defaultBlockState().setValue(WallBannerBlock.FACING,SOUTH));
        for(int s:SIDES){
            for(int x=3;x<=6;x++)p.stair(s*x,11,10,OAK_STAIRS,SOUTH);
            p.put(s*6,11,8,s>0?CRAFTING_TABLE:CARTOGRAPHY_TABLE);
            for(int x=5;x<=6;x++){
                p.stair(s*x,11,-1,OAK_STAIRS,SOUTH);
                p.put(s*x,11,-3,EDGE);
            }
            p.put(s*6,12,-3,s<0?CANDLE:POTTED_RED_MUSHROOM);
            p.put(s*5,12,-3,LIGHT_WEIGHTED_PRESSURE_PLATE);
        }
        for(int z:new int[]{-2,6}){
            p.across(-14,18,z,14,OAK);
            panier(p,0,17,z,3);
        }
    }

    private static void steps(Stonework p){
        for(int j=0;j<9;j++){
            int z=j-5,y=j+2;
            for(int u=-12;u<=-10;u++){
                p.post(u,1,z,y-1,EDGE);
                p.stair(u,y,z,SPRUCE_STAIRS,SOUTH);
                p.box(u,y+1,z,u,y+4,z,AIR);
            }
            for(int u:new int[]{-13,-9}){
                p.put(u,y,z,OAK);
                p.put(u,y+1,z,SPRUCE_FENCE);
            }
        }
    }

    // Open lookout over the low market roofs, with a public kitchen
    // and an arcaded route through to the south cargo finger.
    static void soup(Stonework p){
        p.box(-9,8,-9,9,8,12,OAK);
        p.box(-9,9,-10,9,9,13,WOOD);
        p.frame(-9,10,-10,9,13,DARK_OAK_FENCE);
        p.across(-9,9,13,9,GOLD);
        for(int i:new int[]{-8,0,8})for(int j:new int[]{-8,0,11}){
            if(i==0 && j==0)continue;
            p.post(i,2,j,8,POST);
            p.put(i,2,j,LOW);
            p.put(i,7,j,BRASS);
            for(int s:SIDES)if(i*s<8)p.rib(i+s,6,j,i+s*3,8,j,OAK);
            if(i!=0){
                p.put(i,10,j,BARREL);
                p.put(i,11,j,LANTERN);
            }
        }
        for(int i:SIDES){
            p.lamp(i*4,7,0,2,false);
            p.across(i*4-1,2,-4,i*4+1,WOOD);
            p.stair(i*4,2,-4,STONE_BRICK_STAIRS,NORTH);
            p.put(i*4,2,-5,WOOD);
            p.put(i*4,3,-5,CAKE);
            p.across(i*5-1,10,6,i*5+1,EDGE);
            p.put(i*5,11,6,FLOWER_POT);
            for(int x=4;x<=6;x++)p.stair(i*x,10,8,OAK_STAIRS,SOUTH);
        }
        // Both flights keep their original stepped crossings.
        // Set the shared tables where the market arcade opens out.
        for(int z=1;z<=4;z++){
            p.stair(-6,2,z,OAK_STAIRS,WEST);
            p.stair(-2,2,z,OAK_STAIRS,EAST);
            p.put(-4,2,z,WOOD);
            p.stair(6,2,z,OAK_STAIRS,WEST);
            p.put(8,2,z,WOOD);
            for(int x:new int[]{-4,8})p.put(x,3,z,z==1?LANTERN:z==4?CAKE:HEAVY_WEIGHTED_PRESSURE_PLATE);
        }
        for(int z=-4;z<=-2;z++){
            p.stair(6,10,z,OAK_STAIRS,WEST);
            p.put(8,10,z,WOOD);
        }
        p.put(8,11,-4,LANTERN);
        p.put(8,11,-2,HEAVY_WEIGHTED_PRESSURE_PLATE);
        p.across(-5,2,8,5,LOW);
        p.across(-4,3,8,4,BRICKS);
        for(int i:new int[]{-3,0,3}){
            p.put(i,2,8,SMOKER);
            p.put(i,4,8,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
            p.across(i-1,6,8,i+1,LOW);
            p.put(i,7,8,IRON_CHAIN);
        }
        // Leave the pots open and the strip below the hood lit. The
        // blue streamers are visible from the pier on either approach.
        for(int s:SIDES){
            p.put(4*s,4,8,LANTERN);
            p.put(4*s,6,9,WALL_BANNER.lightBlue().defaultBlockState().setValue(WallBannerBlock.FACING,SOUTH));
        }
        for(int j=0;j<8;j++){
            for(int u=-2;u<=2;u++){
                p.post(u,1,j-12,j+1,OAK);
                p.stair(u,j+2,j-12,SPRUCE_STAIRS,SOUTH);
                p.box(u,j+3,j-12,u,j+6,j-12,AIR);
            }
        }
        p.box(-3,10,-5,3,13,-5,AIR);
        for(int s:SIDES)p.along(3*s,10,-10,-5,SPRUCE_FENCE);
        p.box(-6,10,-7,-4,10,-5,EDGE);
        // Nim can still top up the last pot without leaving the lookout.
        for(int i=0;i<3;i++){
            p.put(i-6,10,-5,SMOKER.defaultBlockState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,SOUTH));
            p.put(i-6,11,-5,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,i+1));
        }
        p.put(-4,11,-6,LANTERN);
    }
}
