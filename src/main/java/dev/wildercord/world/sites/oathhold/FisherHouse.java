package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Plaster cottages built into the bend of the quay. The upstairs
 * gallery shelters a full-width bench and the door to the kitchen. */
final class FisherHouse {
    private FisherHouse(){}
    private static final Block JOIST=STRIPPED_DARK_OAK_LOG, PINE=STRIPPED_SPRUCE_WOOD;
    private record Tile(Block wall,Block board,Block ridge,Block lip,Block glass,Block accent){}
    private static Tile tile(int color){
        return switch(color){
            case 0 -> new Tile(CALCITE,DARK_PRISMARINE,MINT,DARK_PRISMARINE_STAIRS,HONEY,WOOL.red());
            case 1 -> new Tile(DYED_TERRACOTTA.white(),BRICKS,MANGROVE_PLANKS,BRICK_STAIRS,FIREGLASS,WOOL.green());
            case 2 -> new Tile(SMOOTH_SANDSTONE,TEAL,MINT,CUT_COPPER_STAIRS.waxed().oxidized(),WATERGLASS,WOOL.blue());
            case 3 -> new Tile(BRICKS,SPRUCE_PLANKS,DARK_OAK_PLANKS,SPRUCE_STAIRS,HONEY,WOOL.yellow());
            case 4 -> new Tile(WHITE,DEEPSLATE_TILES,MID,DEEPSLATE_TILE_STAIRS,WATERGLASS,WOOL.lightBlue());
            default -> new Tile(CALCITE,COPPER,COPPER_ROSE,CUT_COPPER_STAIRS.waxed().unaffected(),HONEY,WOOL.orange());
        };
    }

    static void build(Stonework p,boolean loft,int color){
        Tile t=tile(color);
        int y=loft?12:6;
        for(int i=0;i<=y;i+=6){
            p.box(-7,i,-6,7,i,6,i==6?OAK_PLANKS:SPRUCE_PLANKS);
            p.frame(-7,i,-6,7,6,i==0?LOW:JOIST);
            if(i==y)break;
            for(int s:SIDES){
                var front=p.facade(0,i,s*6,s<0?NORTH:SOUTH);
                panels(front,t,7,s>0,color);
                panels(p.facade(s*7,i,0,s<0?WEST:EAST),t,6,false,color);
                for(int v:SIDES){
                    p.post(s*7,i+1,v*6,i+6,JOIST);
                    p.put(s*7,i+1,v*6,i==0?LOW:PINE);
                }
            }
        }
        roof(p,y,t,color);
        porch(p,loft,t,color);
        hearth(p,loft,color);
        if(loft)stairs(p);
    }

    private static void panels(Stonework p,Tile t,int w,boolean door,int key){
        p.box(1-w,1,0,w-1,5,0,t.wall());
        for(int s:SIDES){
            int x=4*s;
            p.post(s*2,1,0,5,PINE);
            p.box(x-1,2,0,x+1,4,0,t.glass());
            p.post(x,2,0,4,OAK_FENCE);
            p.across(x-1,1,1,x+1,STRIPPED_SPRUCE_LOG);
            p.corbel(x,5,1,SPRUCE_STAIRS,NORTH);
            p.put(x,5,0,LIT);
            for(int d:SIDES){
                p.put(x+d,2,1,(key+x+d)%2==0?POTTED_FERN:POTTED_BLUE_ORCHID);
                p.corbel(x+d,5,1,DARK_OAK_STAIRS,d<0?WEST:EAST);
            }
            p.put(x,2,1,POTTED_AZURE_BLUET);
        }
        if(door){
            p.box(-1,1,0,1,4,0,AIR);
            p.corbel(-1,4,0,DARK_OAK_STAIRS,WEST);
            p.corbel(1,4,0,DARK_OAK_STAIRS,EAST);
            p.put(0,5,0,CHISELED_STONE_BRICKS);
        }else{
            p.post(0,1,0,5,JOIST);
            p.put(0,3,0,CHISELED_STONE_BRICKS);
        }
    }

    private static void roof(Stonework p,int y,Tile t,int key){
        boolean turn=key==1 || key==4;
        var q=turn?p.facade(0,0,0,WEST):p;
        int w=turn?7:8,d=turn?7:6,rise=key%3==2?5:8;
        for(int x=-w;x<=w;x++){
            int k=w-Math.abs(x);
            int h=y+(int)Math.round(rise*k/(double)w);
            if(k>0){
                for(int s:SIDES){
                    q.post(x,y+1,s*d,h,x==0 || k%4==0?PINE:t.wall());
                    q.put(x,h,s*d,JOIST);
                }
            }
            q.box(x,h-1,-d-1,x,h,d+1,t.board());
            for(int s:SIDES){
                q.post(x,h-1,s*(d+1),h,JOIST);
                if(x!=0)q.stair(x,h+1,s*(d+1),SPRUCE_STAIRS,x>0?WEST:EAST);
            }
            if(x!=0){
                for(int v=-d;v<=d;v++)q.stair(x,h+1,v,t.lip(),x>0?WEST:EAST);
            }else{
                q.box(0,h+1,-d-1,0,h+1,d+1,t.ridge());
                q.along(0,h+2,-d-2,d+2,DARK_OAK_SLAB);
            }
        }
        for(int s:SIDES){
            var front=q.facade(0,y,s*d,s<0?NORTH:SOUTH);
            front.box(-1,1,0,1,3,0,t.glass());
            front.put(0,3,0,LIT);
            front.across(-2,1,1,2,JOIST);
            front.post(0,2,1,4,SPRUCE_FENCE);
            front.post(0,rise+1,1,rise+3,DARK_OAK_FENCE);
            front.put(0,rise+4,1,BRASS);
            for(int j:SIDES)front.rib(j*6,1,0,j*3,3,0,PINE);
        }
        p.box(-6,1,-5,-5,y+7,-4,BRICKS);
        p.box(-6,y+6,-5,-5,y+6,-4,DARK);
        p.put(-5,y+8,-4,FLOWER_POT);
        p.put(-6,y+8,-5,FLOWER_POT);
    }

    private static void porch(Stonework p,boolean loft,Tile t,int color){
        for(int x=-7;x<=7;x++){
            if(loft){
                p.along(x,6,6,9,SPRUCE_PLANKS);
                p.put(x,7,9,DARK_OAK_FENCE);
                if(x%4==0 || Math.abs(x)==7){
                    p.put(x,6,9,JOIST);
                    p.put(x,7,9,PINE);
                    p.put(x,8,9,x==0?LANTERN:FLOWER_POT);
                }
            }else{
                Block hem=Math.floorMod(x+1,4)<2?t.accent():WOOL.white();
                p.along(x,5,7,8,hem);
                p.put(x,4,9,hem);
                p.put(x,5,9,hem);
            }
        }
        for(int s:SIDES){
            if(loft)p.along(7*s,7,6,8,DARK_OAK_FENCE);
            p.post(7*s,1,8,5,JOIST);
            p.put(7*s,1,8,CHISELED_TUFF_BRICKS);
            p.rib(7*s,3,8,5*s,5,8,PINE);
            p.rib(7*s,4,8,7*s,5,7,PINE);
            if(loft){
                p.leaf(6*s,7,9,FLOWERING_AZALEA_LEAVES);
                p.leaf(5*s,7,9,AZALEA_LEAVES);
                p.leaf(6*s,7,10,AZALEA_LEAVES);
                p.leaf(6*s,6,10,FLOWERING_AZALEA_LEAVES);
            }
            p.lamp(2*s,loft?5:4,8,1,false);
            if(s<0){
                for(int x=-5;x<=-3;x++)p.stair(x,1,8,SPRUCE_STAIRS,NORTH);
            }else{
                p.put(5,1,8,BARREL);
                p.put(4,1,8,color%2==0?COMPOSTER:CRAFTING_TABLE);
                p.put(5,2,8,POTTED_RED_TULIP);
            }
        }
    }

    private static void hearth(Stonework p,boolean loft,int key){
        for(int floor=0;floor<=(loft?1:0);floor++){
            int y=6*floor;
            p.across(-6,y+5,0,6,JOIST);
            p.lamp(-1,y+4,0,1,false);
            p.post(-6,y+1,-3,y+2,BARREL);
            p.put(-6,y+1,-2,floor==0?SMOKER:BOOKSHELF);
            p.put(-6,y+1,-1,floor==0?WATER_CAULDRON:CARTOGRAPHY_TABLE);
            if(floor==1)p.put(-6,y+2,-1,LANTERN);
            p.put(-5,y+1,-3,CRAFTING_TABLE);
            p.put(-5,y+2,-3,LANTERN);
            p.put(-6,y+1,4,floor==0?LOOM:BARREL);
            p.across(-4,y+1,2,-2,SPRUCE_PLANKS);
            p.put(-4,y+2,2,key%3==0?POTTED_FERN:FLOWER_POT);
            for(int i:SIDES)p.stair(-3,y+1,2+i,SPRUCE_STAIRS,i<0?NORTH:SOUTH);
        }
        if(!loft){
            p.across(3,1,-4,5,BOOKSHELF);
            p.put(5,2,-4,LANTERN);
            p.post(6,1,3,2,BARREL);
            p.put(6,3,3,POTTED_FERN);
        }else{
            p.across(-4,1,-4,-1,BOOKSHELF);
            p.put(-2,2,-4,LANTERN);
            p.put(-1,2,-4,FLOWER_POT);
            p.put(2,7,4,BARREL);
            p.put(2,8,4,POTTED_FERN);
        }
    }

    private static void stairs(Stonework p){
        p.box(4,1,-3,5,10,2,AIR);
        for(int i=0;i<6;i++)for(int x=4;x<=5;x++){
            if(i>0)p.post(x,1,2-i,i,SPRUCE_PLANKS);
            p.stair(x,i+1,2-i,SPRUCE_STAIRS,NORTH);
        }
        p.along(3,7,-3,2,SPRUCE_FENCE);
        p.across(3,7,3,5,SPRUCE_FENCE);
        p.along(6,7,-3,3,SPRUCE_FENCE);
    }
}
