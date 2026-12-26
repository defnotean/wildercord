package dev.wildercord.world.sites.travel;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The roofs people navigate by, and the rooms they reach when they get there. */
final class Crossroads {
    private Crossroads(){}

    private static final Tile SLATE=new Tile(DEEPSLATE_BRICKS,DEEPSLATE_BRICK_STAIRS,DEEPSLATE_BRICK_SLAB);
    private static final Tile BLUE=new Tile(DYED_TERRACOTTA.blue(),WOOL_STAIRS.blue(),WOOL_SLAB.blue());
    private static final Block PARCHMENT=SMOOTH_SANDSTONE;
    private static final Block BRASS=HONEYCOMB_BLOCK;
    private static final Block WINDOW=STAINED_GLASS.orange();

    static void inn(Stonework p){
        // The tap room, guest floor, runners' loft and a steep attic.
        // On both floors leave the stair head open for three blocks.
        for(int y:new int[]{5,10,15}){
            if(y>5)p.box(4,y,6,18,y,18,SPRUCE_PLANKS);
            for(int z:new int[]{5,19})rail(p,3,y,z,19,BEAM);
            for(int x:new int[]{3,19})keel(p,x,y,6,18,BEAM);
        }
        for(int y:new int[]{6,11}){
            for(int z:new int[]{6,18}){
                var wall=z==6?p.at(11,y,6,NORTH):p.at(11,y,18,SOUTH);
                frontage(wall,7,y==6);
            }
            frontage(p.at(4,y,12,EAST),6,y==11);
            frontage(p.at(18,y,12,WEST),6,y==6);
            int w=y==6?1:-1;
            for(int s:new int[]{-1,1}){
                int a=s==1?15:6;
                for(int z:new int[]{9,14})p.post(a,y,z,y+3,STRIPPED_SPRUCE_LOG);
                p.lamp(a+1,y+3,10,1,false);
                p.lamp(a+1,y+3,15,1,false);
            }
            p.box(10,y,7,11,y,16,CARPET.red());
            for(int x:new int[]{5,17}){
                p.post(x,y,12,y+1,BOOKSHELF);
                p.put(x,y+2,12,LANTERN);
                p.put(x,y,16,BARREL);
            }
            p.put(11+w*2,y,16,CRAFTING_TABLE);
            for(int z:new int[]{9,13,17})rail(p,5,y+4,z,17,BEAM);
        }
        // Open staircases. There is room to walk off the top, turn
        // around the landing and come back up the next flight.
        p.box(14,1,8,14,9,14,AIR);
        p.box(8,6,9,8,14,16,AIR);
        p.along(8,5,9,16,SPRUCE_PLANKS);
        for(int i=0;i<5;i++){
            p.stair(14,i+1,9+i,SPRUCE_STAIRS,NORTH);
            p.stair(8,6+i,15-i,SPRUCE_STAIRS,SOUTH);
            if(i>0){
                p.corbel(14,i,9+i,SPRUCE_STAIRS,SOUTH);
                p.corbel(8,5+i,15-i,SPRUCE_STAIRS,NORTH);
            }
        }
        for(int z:new int[]{8,14})p.put(14,5,z,SPRUCE_PLANKS);
        for(int z:new int[]{9,10,16})p.put(8,10,z,SPRUCE_PLANKS);
        for(int z:new int[]{9,10,11,12})p.put(13,6,z,SPRUCE_FENCE);
        for(int z:new int[]{12,13,14,15})p.put(9,11,z,SPRUCE_FENCE);
        for(int z:new int[]{9,12,15}){
            p.put(7,6,z,SPRUCE_STAIRS);
            p.put(7,11,z,SPRUCE_STAIRS);
        }
        p.post(11,8,18,21,STONE_BRICKS);
        // Layer three gables across the eaves. Two are deep dormers.
        saddle(p.at(2,0,12,EAST),0,15,0,18,8,SLATE,TILE,PARCHMENT);
        for(int x:new int[]{6,16}){
            p.box(x-2,13,5,x+2,17,9,PARCHMENT);
            saddle(p,x,16,3,13,4,SLATE,TILE,PARCHMENT);
            rail(p,x-3,15,4,x+3,BEAM);
            for(int i:new int[]{-2,2})p.post(x+i,13,4,16,BEAM);
            p.post(x,14,4,18,STRIPPED_SPRUCE_LOG);
            p.post(x-1,14,4,16,WINDOW);
            p.post(x+1,14,4,16,WINDOW);
            for(int i:new int[]{-1,1})p.put(x+i,15,5,SHROOMLIGHT);
            flowerBox(p,x,13,3);
            p.put(x,21,3,LIGHTNING_ROD.waxed().unaffected());
        }
        // Stair landing and opening beneath the joist on the upper floor.
        p.box(7,11,9,9,13,10,AIR);
        p.box(10,11,7,11,13,9,AIR);
        p.put(10,11,8,SPRUCE_STAIRS);
        p.put(12,11,8,SPRUCE_STAIRS);
        p.put(12,11,10,CARTOGRAPHY_TABLE);
        p.post(11,15,18,22,BRICKS);
        p.put(11,23,18,CAMPFIRE);
        p.put(11,24,18,IRON_BARS);
        for(int x:new int[]{3,19}){
            p.post(x,4,4,9,BEAM);
            p.post(x,1,4,3,STONE_BRICKS);
        }
        // Striped shelter over the road and a brass moon suspended
        // perpendicular to the street on a long bracket.
        for(int x=2;x<=20;x++){
            var cloth=(x%4<2?WOOL_STAIRS.green():WOOL_STAIRS.lime());
            p.stair(x,4,3,cloth,NORTH);
            p.stair(x,5,4,cloth,NORTH);
            if(x%4==0 || x==19)p.put(x,4,2,WOOL_SLAB.green());
        }
        for(int x:new int[]{5,10,15,18})p.lamp(x,3,3,0,false);
        rail(p,16,14,4,22,BEAM);
        p.rib(18,12,4,20,14,4,BEAM);
        p.post(20,12,4,13,IRON_CHAIN);
        p.panel(18,11,4,new Block[]{BRASS,SHROOMLIGHT},
            "  00 ", " 01  ", "00   ", "10   ", " 01  ", "  000");
        p.put(21,6,4,RUSSET);
        p.put(22,7,4,BRASS);
    }

    private static void frontage(Stonework w,int r,boolean green){
        w.box(-r,0,0,r,3,0,PARCHMENT);
        for(int x:new int[]{-r,-2,2,r})w.post(x,0,0,3,BEAM);
        for(int x=-r+2;x<=r-2;x+=r-2){
            for(int dx=-1;dx<=1;dx++){
                w.post(x+dx,1,0,2,dx==0?SPRUCE_FENCE:WINDOW);
                if(dx==0)w.put(x,3,0,BEAM);
            }
            if(green)flowerBox(w,x,0,-1);
            else w.across(x-1,0,-1,x+1,DARK_OAK_SLAB);
        }
        rail(w,-r,3,0,r,BEAM);
        for(int dx:new int[]{-1,1}){
            w.corbel(dx*(r-1),-1,-1,DARK_OAK_STAIRS,NORTH);
            w.corbel(dx,-1,-1,DARK_OAK_STAIRS,NORTH);
        }
    }

    private static void flowerBox(Stonework p,int x,int y,int z){
        for(int dx=-2;dx<=2;dx++){
            p.leaf(x+dx,y,z,(x+dx)%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(dx%2==0)p.put(x+dx,y+1,z,dx==0?POPPY:OXEYE_DAISY);
            p.put(x+dx,y-1,z,DARK_OAK_SLAB);
        }
    }

    static void survey(Stonework p){
        // The drawing room doubles as a small transit observatory.
        // Give the surveyor a way up to the balcony by the west wall.
        p.box(1,4,1,9,4,9,SPRUCE_PLANKS);
        for(int h=5;h<=8;h++)p.frame(2,h,2,8,8,PARCHMENT);
        for(int x:new int[]{2,8})for(int z:new int[]{2,8})p.post(x,5,z,9,BEAM);
        p.frame(1,5,1,9,9,DARK_OAK_FENCE);
        p.frame(2,8,2,8,8,STRIPPED_SPRUCE_LOG);
        p.box(4,5,2,6,7,2,AIR);
        for(int i:new int[]{-1,1}){
            p.box(5+3*i,6,4,5+3*i,7,6,STAINED_GLASS.lightBlue());
            p.put(5+3*i,6,5,SPRUCE_FENCE);
        }
        p.put(1,1,7,BEAM);
        p.post(1,2,7,5,BEAM);
        p.post(2,1,7,5,AIR);
        p.box(2,1,7,2,5,7,LADDER.defaultBlockState()
            .setValue(net.minecraft.world.level.block.LadderBlock.FACING,EAST));
        p.put(3,5,4,CARTOGRAPHY_TABLE);
        p.put(3,6,4,LANTERN);
        p.put(7,5,6,BOOKSHELF);
        p.put(7,5,7,CRAFTING_TABLE);
        saddle(p,5,9,0,10,5,BLUE,TAR,PARCHMENT);
        // A parchment scroll on the east gable and the transit scope.
        var q=p.at(9,0,5,WEST);
        q.panel(-2,8,0,new Block[]{PARCHMENT,MOSS_BLOCK,DYED_TERRACOTTA.lightBlue(),MAROON},
            "00100","12011","01230","00200");
        for(int y:new int[]{5,9})rail(q,-3,y,0,3,STRIPPED_OAK_LOG);
        p.post(6,5,1,6,SPRUCE_FENCE);
        p.put(6,7,1,RUSSET);
        p.put(6,8,0,BRASS);
        p.put(5,8,0,BLACKSTONE);
        p.put(5,9,0,POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE,
                net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
        p.put(8,9,8,BRICKS);
        p.post(8,10,8,13,BRICKS);
        p.put(8,14,8,CAMPFIRE);
        // A compass rose large enough to sight from the next ridge.
        p.post(5,12,3,15,BEAM);
        p.panel(0,23,3,new Block[]{RUSSET,BRASS,SHROOMLIGHT,BLUE.solid()},
            "     1     ",
            "   00100   ",
            "  0  1  0  ",
            " 0  212  0 ",
            " 0 13131 0 ",
            "11111211111",
            " 0 13131 0 ",
            " 0  212  0 ",
            "  0  1  0  ",
            "   00100   ",
            "     1     ");
        p.put(5,18,2,SHROOMLIGHT);
    }

    static void library(Stonework p){
        // Retain the two coded aisles. Continue the carpet colours in
        // full-height glass all the way up the clerestory.
        for(int x:new int[]{0,14}){
            Block glass=x==0?STAINED_GLASS.red():STAINED_GLASS.blue();
            for(int z=1;z<=15;z++){
                boolean rib=(z-1)%4==0;
                p.post(x,6,z,12,rib?POLISHED_DEEPSLATE:glass);
                p.put(x,12,z,DEEPSLATE_TILES);
                if(rib){
                    int u=x==0?-1:15;
                    p.post(u,1,z,9,DEEPSLATE_BRICKS);
                    p.put(u,4,z,GILDED_BLACKSTONE);
                    p.put(u,10,z,CHISELED_POLISHED_BLACKSTONE);
                    p.post(u,11,z,13,DEEPSLATE_BRICK_WALL);
                    p.put(u,14,z,LIGHTNING_ROD.waxed().exposed());
                }else if(z%2!=0){
                    p.post(x,4,z,10,glass);
                    p.put(x,11,z,SHROOMLIGHT);
                }
            }
        }
        for(int z:new int[]{1,15}){
            p.box(1,7,z,13,12,z,DEEPSLATE_BRICKS);
            p.across(1,8,z,13,POLISHED_BLACKSTONE);
        }
        saddle(p,7,13,0,16,8,TILE,SLATE,DEEPSLATE_BRICKS);
        // The rose has eight spokes and a warm centre. The light is
        // behind the tracery so the nave still reads at midnight.
        int[] sun={0,1,2,1,0};
        for(int x=-5;x<=5;x++)for(int h=-5;h<=5;h++){
            int n=x*x+h*h;
            if(n>30)continue;
            int a=7+x,y=13+h;
            boolean star=x==0||h==0||Math.abs(x)==Math.abs(h)&&n<13;
            p.put(a,y,1,star?SHROOMLIGHT:STAINED_GLASS.blue());
            p.put(a,y,0,n>20?RUSSET:star?BRASS:STAINED_GLASS.blue());
            if(star || n>20)p.put(a,y,-1,n>20?BRASS:SHROOMLIGHT);
            else if(n==13)p.put(a,y,-1,STAINED_GLASS.lightBlue());
            p.put(a,y,15,star?STAINED_GLASS.yellow():STAINED_GLASS.blue());
        }
        p.put(7,13,-2,BRASS);
        for(int i=-2;i<=2;i++)p.put(7+i,5+sun[i+2],0,BRASS);
        for(int z:new int[]{4,8,12}){
            for(int i=0;i<6;i++){
                p.rib(1+i,10+i,z,2+i,11+i,z,POLISHED_DEEPSLATE);
                p.rib(13-i,10+i,z,12-i,11+i,z,POLISHED_DEEPSLATE);
            }
            p.post(7,16,z,19,BEAM);
            for(int x:new int[]{3,11})p.lamp(x,12,z,3,false);
        }
        for(int x:new int[]{0,14}){
            for(int y=1;y<=15;y++){
                boolean belt=y%5==0;
                octagon(p,x,y,0,2,belt?DEEPSLATE_TILES:DEEPSLATE_BRICKS,null);
                if(!belt)p.put(x,y,-2,x==0?STAINED_GLASS.red():STAINED_GLASS.blue());
            }
            for(int s:new int[]{-1,1}){
                p.post(x+s,1,-2,16,POLISHED_BLACKSTONE);
                p.post(x+s,16,-2,18,DEEPSLATE_TILE_WALL);
                p.put(x+s,19,-2,LIGHTNING_ROD.waxed().unaffected());
            }
            octagon(p,x,16,0,3,SLATE.crown(),SLATE.solid());
            for(int h=17;h<21;h++)octagon(p,x,h,0,2,h%2==0?TILE.crown():TILE.solid(),TILE.solid());
            octagon(p,x,21,0,1,TILE.solid(),BRASS);
            p.post(x,22,0,23,DEEPSLATE_TILE_WALL);
            p.put(x,24,0,LIGHTNING_ROD.waxed().exposed());
            p.put(x,22,0,BRASS);
        }
        for(int x:new int[]{3,11}){
            p.post(x,3,1,6,x==3?STAINED_GLASS.red():STAINED_GLASS.blue());
            p.put(x,6,0,SHROOMLIGHT);
        }
        p.post(7,20,0,22,POLISHED_DEEPSLATE);
        p.put(7,23,0,LIGHTNING_ROD.waxed().exposed());
    }

    static void watch(Stonework p){
        // Look through the slits and light the old fire. Its flue is
        // deliberately open through every layer of the iron crown.
        for(int i:new int[]{2,8})for(int j:new int[]{2,8}){
            int x=i==2?1:9,z=j==2?1:9;
            p.post(x,1,z,5,POLISHED_DEEPSLATE);
            p.post(x,6,z,16,STONE_BRICKS);
            p.put(x,7,z,CHISELED_STONE_BRICKS);
            p.put(x,15,z,CHISELED_STONE_BRICKS);
            p.post(i,7,z,14,DEEPSLATE_BRICK_WALL);
            p.post(x,7,j,14,DEEPSLATE_BRICK_WALL);
            p.post(x,16,z,22,BEAM);
            p.rib(i,15,j,x,17,z,STRIPPED_SPRUCE_LOG);
            p.lamp(x,20,z==1?0:10,1,false);
            p.put(x,21,z==1?0:10,STRIPPED_SPRUCE_LOG);
        }
        for(int x:new int[]{0,10}){
            var banner=p.at(x,0,5,x==0?EAST:WEST);
            banner.across(-3,15,0,3,BEAM);
            banner.panel(-1,14,0,new Block[]{WOOL.red(),WOOL.yellow()},
                "000","010","111","010","010","000","0 0");
        }
        for(int y:new int[]{6,12}){
            p.put(4,y+1,4,CRAFTING_TABLE);
            p.put(3,y+1,6,BARREL);
            p.put(7,y+1,4,BOOKSHELF);
        }
        p.frame(0,18,0,10,10,BEAM);
        p.frame(0,22,0,10,10,BEAM);
        for(int x=0;x<=10;x++){
            p.stair(x,23,0,SPRUCE_STAIRS,NORTH);
            p.stair(x,23,10,SPRUCE_STAIRS,SOUTH);
            p.stair(0,23,x,SPRUCE_STAIRS,EAST);
            p.stair(10,23,x,SPRUCE_STAIRS,WEST);
        }
        p.box(1,23,1,9,23,9,DARK_OAK_PLANKS);
        octagon(p,5,24,5,4,POLISHED_BLACKSTONE,DEEPSLATE_TILES);
        octagon(p,5,25,5,3,CHISELED_POLISHED_BLACKSTONE,POLISHED_BLACKSTONE);
        p.box(4,22,3,6,25,5,AIR);
        octagon(p,5,26,5,3,IRON_BARS,null);
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var bow=p.at(5,0,5,d);
            bow.rib(0,25,3,0,27,5,BLACKSTONE);
            bow.post(0,28,5,29,POLISHED_BLACKSTONE_WALL);
            bow.put(0,30,4,POLISHED_BLACKSTONE_WALL);
            bow.put(0,29,4,BLACKSTONE);
            bow.put(0,30,3,IRON_BARS);
            for(int i:new int[]{-2,2})bow.post(i,26,2,28,DEEPSLATE_TILE_WALL);
        }
        // Leave a three-by-three throat for the flame.
        p.box(4,22,3,6,29,5,AIR);
    }

    static void wagons(Stonework p,int variant){
        Tile[] silks={RED,BLUE,RHUBARB};
        Block[] canvas={WOOL.red(),WOOL.blue(),WOOL.purple()};
        // Three rolling caravans. The centre of each front is open
        // right through to the chest, with a stair instead of a jump.
        for(int i=0;i<3;i++){
            int a=(variant+i)%3;
            int x=CaravanCampPiece.WAGONS[i][0]+1,z=CaravanCampPiece.WAGONS[i][1];
            Tile roof=silks[a];
            for(int s:new int[]{-1,1}){
                int u=x+s*2;
                for(int v:new int[]{z+1,z+3}){
                    p.put(u,1,v,STRIPPED_DARK_OAK_LOG.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,net.minecraft.core.Direction.Axis.X));
                    p.put(u,2,v,RUSSET);
                }
                p.along(u,3,z,z+4,STRIPPED_SPRUCE_LOG);
                p.along(x+s,4,z+1,z+4,canvas[a]);
                p.put(x+s,4,z+2,WINDOW);
                p.put(x+s,4,z+3,SHROOMLIGHT);
                for(int b=z-1;b<=z+5;b++){
                    if(b>18)continue;
                    var t=(b==z-1||b==z+5)?HONEY:roof;
                    p.stair(u,5,b,t.step(),s<0?EAST:WEST);
                    p.put(x+s,5,b,t.solid());
                    p.put(x,5,b,t.solid());
                    p.put(x+s,6,b,t.crown());
                    p.put(x,6,b,t.solid());
                }
                for(int b:new int[]{z,z+4}){
                    p.put(u,4,b,BEAM);
                    p.put(u,5,b,BRASS);
                }
                p.put(x+s,3,z,BEAM);
                p.put(x+s,4,z,SHROOMLIGHT);
                p.put(x+s,3,z-1,SPRUCE_FENCE);
            }
            p.stair(x,1,z-2,SPRUCE_STAIRS,NORTH);
            p.stair(x,2,z-1,SPRUCE_STAIRS,NORTH);
            p.put(x,6,z-1,BRASS);
            p.post(x,7,z+3,10,DARK_OAK_FENCE);
            p.across(x+1,10,z+3,x+3,canvas[a]);
            p.put(x+1,9,z+3,WOOL.yellow());
            p.put(x+2,9,z+3,canvas[a]);
        }
        line(p,4,9,6,18,WOOL.red(),WOOL.yellow());
        for(int x=8;x<=14;x++){
            Block silk=x%2==0?WOOL.orange():WOOL.purple();
            p.along(x,5,3,6,silk);
            p.put(x,4,2,silk);
            p.put(x,4,6,silk);
            if(x%2==0)p.put(x,3,2,WOOL_SLAB.yellow());
            p.put(x,6,4,x%2==0?WOOL_SLAB.orange():WOOL_SLAB.purple());
        }
        for(int x:new int[]{7,15}){
            p.post(x,1,5,6,STRIPPED_OAK_LOG);
            p.put(x,6,5,BRASS);
            p.lamp(x,5,4,1,false);
            p.put(x,6,4,BEAM);
            p.put(x,2,5,WOOL.blue());
        }
    }

    static void bridge(Stonework p){
        // Twin gatehouses retain their open central gap and low toll
        // booth. The cut chains follow the surviving half spans down.
        for(int[] corner:new int[][]{{3,5,16},{11,5,13},{2,19,16}}){
            int x=corner[0],z=corner[1],h=corner[2];
            for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
                int u=x+s,v=z+t;
                p.post(u,1,v,h,STONE_BRICKS);
                p.put(u,8,v,MOSSY_STONE_BRICKS);
                p.put(u,h-1,v,CHISELED_STONE_BRICKS);
            }
            for(int y=9;y<=h;y++)p.frame(x-1,y,z-1,x+1,z+1,y%4==0?TUFF_BRICKS:STONE_BRICKS);
            for(int s:new int[]{-1,1}){
                p.post(x+s,11,z,h-1,IRON_BARS);
                p.post(x,6,z+2,h-2,WOOL.yellow());
                p.post(x,6,z-2,h-2,WOOL.yellow());
                p.put(x,9,z+s*2,MAROON);
                p.put(x,5,z+s*2,WOOL_SLAB.red());
                p.corbel(x,h-1,z+s*2,STONE_BRICK_STAIRS,s<0?NORTH:SOUTH);
            }
            octagon(p,x,h,z,2,CHISELED_STONE_BRICKS,STONE_BRICKS);
            for(int a=-2;a<=2;a+=2)for(int b=-2;b<=2;b+=2){
                if(a==0 && b==0)continue;
                p.put(x+a,h,z+b,MOSSY_STONE_BRICKS);
                p.post(x+a,h+1,z+b,h+1+(x==3 && b==2?1:0),STONE_BRICK_WALL);
            }
            p.put(x,h+1,z,CAMPFIRE);
            p.put(x-1,h+1,z,STONE_BRICK_WALL);
            pennant(p,x-1,h+2,z,WOOL.yellow(),WOOL.red());
        }
        for(int s:new int[]{-1,1}){
            int x=7+s*3;
            for(int t=-1;t<=1;t+=2){
                int z=t<0?6:18,h=t<0?(s<0?13:11):s<0?13:7;
                int last=h;
                for(int i=1;i<=5;i++){
                    int b=z-i*t;
                    int hi=4+(int)Math.round((h-4)*Math.pow(1-i*.2,1.6));
                    p.post(x,hi,b,last,i==1||i==5?CHISELED_DEEPSLATE:POLISHED_DEEPSLATE);
                    if(i<5)p.post(x,2,b,hi-1,IRON_CHAIN);
                    else p.lamp(x,hi-1,b,2,false);
                    last=hi;
                }
            }
        }
        p.post(4,8,18,13,STONE_BRICKS);
        p.rib(4,12,18,3,12,19,MOSSY_STONE_BRICKS);
        p.post(10,7,17,8,MOSSY_STONE_BRICKS);
        p.rib(10,7,18,10,7,16,STONE_BRICKS);
        // Accentuate broken edges without giving the player a path
        // across. Both ladders in the creek remain uncovered.
        for(int[] v:new int[][]{{3,8},{11,7},{4,17},{9,16}}){
            int x=v[0],z=v[1];
            for(int y=2;y<=5;y++)p.leaf(x,y,z,y%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
        }
    }

    private static void span(Stonework p,int r,int spring,int rise,Block trim,Block under){
        for(int x=-r;x<=r;x++){
            int high=spring+(int)Math.round(Math.sqrt(1.0-x*x/(double)(r*r))*rise);
            int near=spring+(int)Math.round(Math.sqrt(Math.max(0,1.0-Math.pow((Math.abs(x)+1.)/r,2)))*rise);
            int low=Math.min(high-1,near);
            for(int y=low;y<=high;y++){
                p.put(x,y,0,y==low?under:trim);
                p.put(x,y,1,y==low?under:trim);
            }
        }
    }

    static void stones(Stonework p){
        // A broken stone halo caught overhead. The nine markers and
        // the gift at the foot of the oldest stay exactly where they were.
        for(int i=0;i<3;i++){
            var q=switch(i){
                case 0->p.at(10,0,16,NORTH);
                case 1->p.at(3,0,10,EAST);
                default->p.at(17,0,10,WEST);
            };
            int r=i==0?6:5,h=i==0?13:9;
            for(int s:new int[]{-r,r}){
                q.pile(s,0,0,MOSSY_COBBLESTONE);
                q.box(s-1,1,0,s,4,1,TUFF_BRICKS);
                q.post(s,4,0,h,CHISELED_TUFF);
                q.post(s,4,1,h,POLISHED_TUFF);
                q.post(s,5,-1,h-2,CRYING_OBSIDIAN);
                for(int y:new int[]{4,h-1,h+1})q.put(s,y,-1,CHISELED_TUFF_BRICKS);
                q.put(s,h,-1,AMETHYST_BLOCK);
            }
            span(q,r,h,5,POLISHED_TUFF,MOSSY_STONE_BRICKS);
            for(int s:new int[]{-1,1}){
                q.leaf(s*(r-1),h+4,0,FLOWERING_AZALEA_LEAVES);
                q.leaf(s*(r-2),h+5,0,AZALEA_LEAVES);
                q.leaf(s*(r-1),h+3,-1,AZALEA_LEAVES);
                q.put(s*(r-1),h+2,-1,HANGING_ROOTS);
            }
            q.put(0,h+5,0,CHISELED_TUFF_BRICKS);
            q.put(0,h+4,-1,AMETHYST_BLOCK);
            q.put(0,h+4,0,SEA_LANTERN);
        }
        for(int[] a:new int[][]{{10,10,10,3},{8,9,9,1},{12,11,11,2},{11,6,9,1},{9,14,11,1}}){
            int x=a[0],y=a[1],z=a[2],r=a[3];
            p.post(x,y-r+1,z,y+r-1,AMETHYST_BLOCK);
            p.put(x,y+r,z,STAINED_GLASS.magenta());
            p.put(x,y-r,z,STAINED_GLASS.purple());
            if(r<=1)continue;
            p.put(x,y,z,SEA_LANTERN);
            p.post(x-1,y-1,z,y+1,STAINED_GLASS.magenta());
            p.post(x+1,y-1,z,y+1,STAINED_GLASS.purple());
            p.post(x,y-1,z-1,y+1,STAINED_GLASS.purple());
        }
    }

    static void vows(Stonework p){
        // Two independent trees, each winding into the other at
        // the top. Leave the eight markers below an open bower.
        for(int s:new int[]{-1,1}){
            int a=9+s*7;
            p.rib(a-s,1,6,a,4,8,CHERRY_WOOD);
            p.rib(a,1,12,a,4,10,DARK_OAK_WOOD);
            p.rib(a+s,2,8,a,7,10,DARK_OAK_WOOD);
            p.rib(a,5,10,a-s,9,9,CHERRY_WOOD);
            p.rib(a-s,6,8,a+s,10,10,DARK_OAK_WOOD);
            for(int i=0;i<=8;i++){
                int h=10+(int)Math.round(Math.sin(i*.188)*6);
                int x=9+(7-i)*s;
                p.box(x-1,h-1,9,x+1,h,10,CHERRY_WOOD);
                for(int z=7;z<=11;z++)for(int dx=-1;dx<=1;dx++){
                    int n=Math.floorMod(x*13+z*7+i*5+dx,11);
                    if(n==0)continue;
                    p.leaf(x+dx,h+1,z,n<6?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
                    if(n<8)p.leaf(x+dx,h,z,n<4?AZALEA_LEAVES:CHERRY_LEAVES);
                    if(n<3 && z<9){
                        p.leaf(x+dx,h-1,z,CHERRY_LEAVES);
                        p.put(x+dx,h-2,z,HANGING_ROOTS);
                    }
                }
            }
            for(int z:new int[]{6,12}){
                int x=9+s*4;
                p.post(x,1,z,5,QUARTZ_PILLAR);
                p.put(x,5,z,CHISELED_QUARTZ_BLOCK);
                p.put(x,6,z,SHROOMLIGHT);
                p.leaf(x,7,z,FLOWERING_AZALEA_LEAVES);
                p.along(x,7,6,12,QUARTZ_SLAB);
            }
            int x=9+s,z=s==1?8:9;
            p.post(x,13,z,15,IRON_CHAIN);
            p.panel(x-2,13,z,new Block[]{BRASS,SHROOMLIGHT},
                " 010 ","0   0","1   1","0   0"," 010 ");
        }
        for(int z:new int[]{6,12}){
            var q=p.at(9,0,z,NORTH);
            span(q,4,6,2,QUARTZ_BRICKS,SMOOTH_QUARTZ);
            q.lamp(0,6,0,1,false);
            for(int dx:new int[]{-3,3}){
                q.leaf(dx,7,-1,CHERRY_LEAVES);
                q.put(dx,6,-1,HANGING_ROOTS);
            }
        }
    }
}
