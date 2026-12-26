package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The night watch and the shrines they failed to reach. */
final class Marches {
    private Marches(){}

    /** The sunrise screen actually faces east. Keep the instrument on the
     * roof at +8 completely open to sky, even at the tips of the eaves. */
    static void sunrise(Stonework p,int[] d){
        Stonework q=p.at(9,0,9,d[0]>0?EAST:d[0]<0?WEST:d[1]>0?NORTH:SOUTH);
        for(int s:new int[]{-1,1}){
            q.post(5*s,5,5,15,STRIPPED_MANGROVE_LOG);
            q.post(5*s,12,5,13,GILDED_BLACKSTONE);
            q.rib(5*s,10,5,8*s,15,5,MANGROVE_PLANKS);
            q.post(8*s,14,5,17,RUSSET);
            q.put(8*s,18,5,LIGHTNING_ROD.waxed().unaffected());
            q.rib(5*s,10,5,3*s,12,4,OCHRE);
            q.lamp(7*s,12,5,3,false);
        }
        for(int x=-7;x<=7;x++)for(int y=-7;y<=7;y++){
            int rr=x*x+y*y;
            if(rr>54)continue;
            Block disk=rr>=44?RUSSET:rr>=33?OCHRE:rr>=24?STAINED_GLASS.orange():
                    rr>=11?STAINED_GLASS.yellow():SHROOMLIGHT;
            q.put(x,17+y,5,disk);
            if(rr>=44 || rr<4)q.put(x,17+y,4,rr<4?OCHRE_FROGLIGHT:CUT_COPPER.waxed().unaffected());
            if(rr>=33 && rr<44 && (x==0 || y==0 || x==y || x==-y))q.put(x,17+y,5,SHROOMLIGHT);
        }
        // Curved hips run down to the corners then turn up at the tips.
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){
            Stonework r=p.at(9,0,9,side);
            for(int i=0;i<=6;i++){
                int h=6+(i<4?i/2:2+i-4),span=7-i;
                for(int u=-span;u<=span;u++){
                    int x=Math.abs(u);
                    if(i==0 && x<4)continue;
                    if(x==span){
                        r.put(u,h+1,span,CRIMSON_PLANKS);
                        r.put(u,h+2,span,i==0?GILDED_BLACKSTONE:RUSSET);
                        if(i==0){
                            r.put(u,h+3,span,LIGHTNING_ROD.waxed().unaffected());
                            r.lamp(u,h,span,2,false);
                        }
                    }else{
                        r.stair(u,h,span,i%2==0?DEEPSLATE_TILE_STAIRS:CRIMSON_STAIRS,SOUTH);
                        if(i>0)r.put(u,h-1,span,i==1?MANGROVE_PLANKS:CHERRY_PLANKS);
                    }
                }
            }
            r.across(-3,6,6,3,CRIMSON_PLANKS);
            r.rib(0,9,6,4,6,6,RUSSET);
            r.rib(0,9,6,-4,6,6,RUSSET);
            r.panel(-2,8,6,new Block[]{MILK,CHERRY_PLANKS,MAROON},
                    "  1  "," 020 ","11211");
            r.put(0,9,6,SHROOMLIGHT);
            r.stair(0,10,6,CRIMSON_STAIRS,SOUTH);
            r.lamp(0,5,5,2,false);
        }
        p.post(9,10,9,12,RUSSET);
        p.put(9,13,9,LIGHTNING_ROD.waxed().unaffected());
        for(int s:new int[]{-1,1})for(int a:new int[]{-1,1}){
            int h=a==s?10:8;
            int x=8*s;
            q.post(x,1,a*6,h-4,CHERRY_LOG);
            q.rib(x,h-4,a*6,s*7,h,a*3,CHERRY_WOOD);
            q.rib(x,h-4,a*6,s*6,h-2,a*8,CHERRY_WOOD);
            for(int[] b:new int[][]{{7,3,h},{6,8,h-2},{8,5,h+1},{5,2,h+2}}){
                for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
                    int u=b[0]+i,v=b[1]+j;
                    if(u>9 || v>9 || u<4 || Math.abs(i)+Math.abs(j)>3)continue;
                    q.leaf(u*s,b[2]+(i*i+j*j<3?1:0),v*a,CHERRY_LEAVES);
                    if((u*7+v*3+h)%4==1)q.leaf(u*s,b[2]-1,v*a,CHERRY_LEAVES);
                }
            }
            q.put(x,1,a*6,MOSSY_STONE_BRICKS);
            q.put(x,2,a*6,STRIPPED_CHERRY_LOG);
            q.post(s*5,2,a*5,4,MANGROVE_LOG);
            q.put(s*5,4,a*5,RUSSET);
        }
    }

    /** Wind indicators where the pass is narrowest. The left tower remains
     * climbable. The two archer posts straddle an open walk to its door. */
    static void iron(Stonework p){
        for(int i:new int[]{-1,1}){
            int x=12+i*9,h=i<0?16:12;
            for(int z:new int[]{0,10}){
                for(int s:new int[]{-1,1}){
                    int a=x+s*3;
                    p.post(a,1,z,h,DEEPSLATE_BRICKS);
                    p.post(a,1,z,4,POLISHED_BLACKSTONE_BRICKS);
                    for(int k:new int[]{4,h-3,h}){
                        p.put(a,k,z,CHISELED_POLISHED_BLACKSTONE);
                        p.put(x+s*2,k,z,RUSSET);
                    }
                }
                p.across(x-3,h,z,x+3,POLISHED_BLACKSTONE_BRICKS);
                for(int u=-3;u<=3;u++){
                    p.put(x+u,h+1,z,DEEPSLATE_TILES);
                    if(u%2!=0){
                        p.post(x+u,h+2,z,h+3,DEEPSLATE_BRICKS);
                        p.put(x+u,h+4,z,DEEPSLATE_BRICK_SLAB);
                    }else p.put(x+u,h+2,z,DEEPSLATE_TILE_WALL);
                }
                p.panel(x-1,h-1,z,new Block[]{WOOL.red(),RUSSET,WOOL.yellow(),MAROON},
                        "111","030","020","222","020","020","030"," 0 ");
                p.put(x,h,z,SHROOMLIGHT);
            }
            for(int a:new int[]{x-3,x+3}){
                p.along(a,h+1,1,9,POLISHED_BLACKSTONE_BRICKS);
                for(int z=2;z<=8;z+=2){
                    p.post(a,h+2,z,h+3,DEEPSLATE_BRICKS);
                    p.put(a,h+4,z,DEEPSLATE_BRICK_SLAB);
                    p.put(a,h,z,CHISELED_POLISHED_BLACKSTONE);
                }
            }
            p.post(x,h+1,4,h+14,STRIPPED_DARK_OAK_LOG);
            p.put(x,h+15,4,LIGHTNING_ROD.waxed().unaffected());
            p.post(x,h+10,4,h+11,RUSSET);
            Stonework q=p.at(x,h+11,4,i<0?EAST:NORTH);
            q.rib(0,2,0,0,2,2,IRON_BARS);
            q.rib(0,-1,0,0,0,2,IRON_BARS);
            for(int z=2;z<=10;z++){
                int y=z<=4?1:z<=7?0:-1;
                Block strip=z==4||z==8?WOOL.white():z>8?MAROON:WOOL.red();
                if(z<=7){
                    q.post(0,y-1,z,y+1,strip);
                    q.put(1,y,z,strip);
                    q.put(-1,y,z,strip);
                }else{
                    q.put(0,y+1,z,strip);
                    q.put(0,y-1,z,strip);
                }
            }
            p.post(12+4*i,4,1,11,DEEPSLATE_BRICKS);
            p.rib(12+i*5,2,10,12+i*5,10,9,DEEPSLATE_BRICK_WALL);
            p.rib(12+i*6,1,14,12+i*5,10,9,IRON_CHAIN);
            p.box(12+i*6,1,13,12+i*6,2,14,POLISHED_BLACKSTONE_BRICKS);
            p.put(12+i*6,3,14,CAMPFIRE);
            for(int z:new int[]{1,9}){
                p.rib(12+3*i,6,z,12,9,z,DEEPSLATE_TILES);
                p.put(12+i*3,10,z,SHROOMLIGHT);
                p.post(12+i*3,11,z,13,DEEPSLATE_BRICKS);
                p.put(12+i*3,14,z,DEEPSLATE_BRICK_SLAB);
            }
        }
        for(int z:new int[]{1,9}){
            p.across(7,11,z,17,POLISHED_BLACKSTONE_BRICKS);
            p.panel(10,14,z,new Block[]{RUSSET,POLISHED_BLACKSTONE_BRICKS,SHROOMLIGHT},
                    "  0  "," 010 ","01210"," 010 ","  0  ");
        }
        p.along(12,0,3,14,POLISHED_DEEPSLATE);
        for(int x:new int[]{10,14})p.along(x,0,3,14,DEEPSLATE_TILES);
    }

    /** A frozen rose window on a half collapsed chapel. The light comes
     * down through the original holes over the nave and the crypt stair. */
    static void rime(Stonework p){
        var snow=new Tile(SNOW_BLOCK,QUARTZ_STAIRS,QUARTZ_SLAB);
        for(int y=8;y<=18;y++){
            p.frame(2,y,13,12,21,y==8||y==18?POLISHED_DIORITE:MILK);
            for(int z:new int[]{14,17,20})for(int x:new int[]{2,12}){
                p.put(x,y,z,y%4==0?SEA_LANTERN:BLUE_ICE);
            }
        }
        saddle(p,7,19,12,22,6,PEARL,snow,MILK);
        for(int z:new int[]{13,21}){
            for(int a=-4;a<=4;a++){
                int tip=22-Math.abs(a);
                p.post(7+a,6,z,tip,STAINED_GLASS.cyan());
                p.put(7+a,tip,z,SEA_LANTERN);
                p.put(7+a,tip+1,z,POLISHED_DIORITE);
                p.put(7+a,5,z,CHISELED_QUARTZ_BLOCK);
            }
            int w=z==13?12:22;
            p.panel(3,20,w,new Block[]{MILK,SEA_LANTERN,STAINED_GLASS.lightBlue()},
                    "    1    ","   010   ","    1    "," 0  1  0 "," 21 1 12 ",
                    "   010   ","101111101","   010   "," 21 1 12 "," 0  1  0 ",
                    "    1    ","   010   ","    1    ");
        }
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{13,16,19,21}){
                int u=7+5*s,v=7+6*s;
                p.post(u,1,z,18,POLISHED_DIORITE);
                p.post(v,1,z,11,DIORITE);
                p.post(v,12,z,16,PACKED_ICE);
                p.put(v,17,z,SNOW_BLOCK);
                p.put(v,18,z,END_ROD);
                for(int h:new int[]{1,7,14})p.put(v,h,z,CHISELED_QUARTZ_BLOCK);
            }
            p.post(7+s*5,1,12,21,MILK);
            p.post(7+s*5,14,12,19,PACKED_ICE);
            p.put(7+s*5,22,12,END_ROD);
            p.rib(7+s*5,5,12,7,8,12,POLISHED_DIORITE);
            p.post(7+s*3,1,12,5,QUARTZ_PILLAR);
            p.put(7+s*3,6,12,SEA_LANTERN);
        }
        for(int z:new int[]{15,19}){
            p.across(3,17,z,11,STRIPPED_SPRUCE_LOG);
            p.lamp(7,16,z,8,true);
        }
        for(int x:new int[]{15,20})for(int z:new int[]{15,20}){
            p.post(x,1,z,17,POLISHED_DIORITE);
            p.post(x,7,z,10,PACKED_ICE);
            p.put(x,18,z,SEA_LANTERN);
            p.post(x,19,z,21,BLUE_ICE);
            p.put(x,22,z,END_ROD);
        }
        for(int h=0;h<=8;h++){
            int r=4-h/2;
            octagon(p,18,16+h,18,r,h%2==0?SNOW_BLOCK:PACKED_ICE,BLUE_ICE);
        }
        p.post(18,25,18,27,MILK);
        p.put(18,28,18,END_ROD);
        p.panel(16,11,14,new Block[]{STAINED_GLASS.cyan(),MILK,SEA_LANTERN},
                "00100","10201","01210","10201","00100","  1  ");
        saddle(p,3,5,1,12,3,PEARL,snow,MILK);
        for(int z:new int[]{2,6,11}){
            p.post(6,1,z,5,QUARTZ_PILLAR);
            p.put(6,3,z,SEA_LANTERN);
            p.post(6,6,z,8,PACKED_ICE);
            p.put(6,9,z,SNOW_BLOCK);
        }
        for(int[] ice:new int[][]{{1,20,24},{2,20,29},{1,16,16},{0,15,22},{0,18,25},{3,21,18},
                {20,7,11},{21,5,17},{19,5,9},{22,9,12},{16,9,5},{14,7,7},{21,10,14}}){
            int x=ice[0],z=ice[1],y=ice[2];
            for(int i=-1;i<=1;i++){
                if(x+i<0 || x+i>22)continue;
                int h=y-Math.abs(i)*4;
                p.post(x+i,1,z,h,PACKED_ICE);
                p.post(x+i,Math.max(1,h-5),z,h,BLUE_ICE);
                p.put(x+i,h+1,z,SNOW_BLOCK);
                p.put(x+i,h+2,z,STAINED_GLASS.lightBlue());
            }
        }
    }

    static void village(Stonework p){
        Tile brick=new Tile(BRICKS,BRICK_STAIRS,BRICK_SLAB);
        Tile clay=new Tile(SMOOTH_RED_SANDSTONE,RED_SANDSTONE_STAIRS,RED_SANDSTONE_SLAB);
        for(int x:new int[]{6,17}){
            int f=x==6?9:8;
            for(int z:new int[]{3,f})for(int s:new int[]{-1,1}){
                p.post(x+s*3,1,z,5,POLISHED_GRANITE);
                p.post(x+s,1,z,4,MILK);
                p.post(x+s*2,1,z,4,SMOOTH_SANDSTONE);
                p.post(x+s*2,2,z,3,STAINED_GLASS.yellow());
                p.leaf(x+s*2,1,z+1,AZALEA_LEAVES);
                p.leaf(x+s*2,2,z+1,FLOWERING_AZALEA_LEAVES);
            }
            saddle(p,x,6,1,f+2,5,brick,clay,MILK);
            p.along(x,10,2,f,RED_SANDSTONE);
            for(int i:new int[]{-1,1}){
                p.post(x+i*2,1,f+2,4,STRIPPED_OAK_LOG);
                p.post(x+i*3,1,f+1,5,MILK);
                p.leaf(x+i*2,5,f+2,AZALEA_LEAVES);
                p.stair(x+i*2,5,f+1,RED_SANDSTONE_STAIRS,SOUTH);
            }
            p.box(x-2,4,f+1,x+2,4,f+2,BAMBOO_MOSAIC_SLAB);
            p.put(x,4,f+2,SHROOMLIGHT);
            p.post(x,6,f+1,8,STAINED_GLASS.orange());
            p.put(x,7,f+1,OCHRE_FROGLIGHT);
            Stonework b=p.at(x,0,1,NORTH);
            b.box(-1,1,0,1,12,2,SMOOTH_SANDSTONE);
            b.box(-1,11,0,1,11,2,MILK);
            b.put(0,10,0,STAINED_GLASS.orange());
            b.put(0,10,1,SHROOMLIGHT);
            b.put(0,12,0,AIR);
            b.lamp(0,13,1,1,false);
            saddle(b,0,13,-1,3,2,brick,clay,null);
        }
        // A tile arch over the cooking yard. Gold ears of wheat flank the
        // votive pig. Her forward leg has been mended with a different clay.
        for(int s:new int[]{-1,1}){
            int x=12+2*s;
            p.box(x,1,4,x,12,6,SMOOTH_SANDSTONE);
            for(int h:new int[]{1,4,9})p.box(x,h,4,x,h,6,POLISHED_GRANITE);
            p.rib(x,6,6,12,8,6,BRICKS);
            p.rib(x,6,4,12,8,4,RED_SANDSTONE);
            p.rib(x,9,6,12+6*s,12,6,MILK);
            for(int i=0;i<4;i++){
                p.put(12+s*(4+i),10+i,7,HONEYCOMB_BLOCK);
                p.put(12+s*(4+i),11+i,7,OCHRE);
                p.put(12+s*(5+i),10+i,7,OCHRE);
            }
        }
        for(int z:new int[]{4,6}){
            p.box(8,10,z,16,16,z,MILK);
            p.panel(8,15,z==6?7:3,new Block[]{WOOL.pink(),DYED_TERRACOTTA.pink(),WOOL.black(),CHERRY_PLANKS},
                    "     0 0 ","  000000 "," 10000200","010000011","  100001 ","  1   3  ");
        }
        saddle(p,12,15,3,7,5,brick,clay,MILK);
        p.box(7,14,4,17,15,6,MILK);
        p.across(8,9,6,16,STRIPPED_OAK_LOG);
        p.post(12,20,5,21,RUSSET);
        p.put(12,22,5,LIGHTNING_ROD.waxed().unaffected());
        p.lamp(12,8,5,3,false);
        for(int[] root:new int[][]{{1,3,10},{1,12,7},{22,3,13},{22,6,8},{2,19,9},{21,20,7},{14,22,6}}){
            int x=root[0],z=root[1],h=root[2];
            p.post(x,1,z,h,STRIPPED_SPRUCE_LOG);
            for(int y=3;y<=h+2;y++){
                for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)
                    if(Math.abs(i)+Math.abs(j)<=(y<=h-2?2:y<=h?1:0))p.leaf(x+i,y,z+j,SPRUCE_LEAVES);
            }
        }
        p.box(15,0,15,20,0,20,MUD_BRICKS);
        for(int z=15;z<=20;z++){
            p.put(17,0,z,WATER);
            for(int x:new int[]{15,16,18,19}){
                p.put(x,0,z,FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE,7));
                p.put(x,1,z,CARROTS.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE,z%3==0?4:7));
            }
        }
        for(int x:new int[]{4,10}){
            p.post(x,1,20,4,OAK_LOG);
            p.post(x,1,18,4,OAK_LOG);
            p.put(x,2,20,RUSSET);
        }
        for(int x=3;x<=11;x++){
            Block shade=x%2==0?WOOL_SLAB.pink():WOOL_SLAB.white();
            p.along(x,4,18,21,shade);
            p.put(x,3,21,x%2==0?WOOL.pink():WOOL.white());
        }
        p.box(5,1,19,6,1,19,HAY_BLOCK);
        p.lamp(8,3,19,1,false);
        for(int z=13;z<=22;z++)p.across(11,0,z,13,COARSE_DIRT);
        p.post(14,1,13,4,STRIPPED_OAK_LOG);
        p.post(20,1,13,4,STRIPPED_OAK_LOG);
        line(p,14,5,13,20,WOOL.pink(),WOOL.white());
    }
}
