package dev.wildercord.world.sites.farm;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Public faces of the seven harvest trades and the field that went to seed. */
final class Harvest {
    private Harvest(){}

    static void windmill(Stonework p){
        // White limewash, loading stage and the tall rotating green cap.
        for(int x:new int[]{8,14})for(int z:new int[]{10,16}){
            p.post(x,6,z,16,BEAM);
            p.put(x,12,z,RUSSET);
        }
        for(int y=7;y<=15;y++){
            if(y==12)continue;
            for(int s:new int[]{-1,1}){
                int x=11+3*s,z=13+3*s;
                p.across(9,y,z,13,MILK);
                p.along(x,y,11,15,MILK);
                if(y==9||y==10||y==14){
                    p.put(x,y,13,STAINED_GLASS.orange());
                    p.put(11,y,z,STAINED_GLASS.orange());
                    for(int q:new int[]{-1,1}){
                        p.put(x,y,13+q,MANGROVE_PLANKS);
                        p.put(11+q,y,z,MANGROVE_PLANKS);
                    }
                }
            }
        }
        p.frame(7,12,9,15,17,BEAM);
        p.frame(7,13,9,15,17,SPRUCE_FENCE);
        for(int z=10;z<=16;z+=2)for(int x:new int[]{7,15}){
            p.corbel(x,11,z,SPRUCE_STAIRS,x==7?EAST:WEST);
            if(z!=14)p.leaf(x,7,z,FLOWERING_AZALEA_LEAVES);
            if(z==10||z==16)p.put(x,14,z,LANTERN);
        }
        octagon(p,11,16,13,5,BEAM,SPRUCE_PLANKS);
        octagon(p,11,17,13,5,VERDANT.crown(),VERDIGRIS);
        octagon(p,11,18,13,4,VERDIGRIS,VERDIGRIS);
        octagon(p,11,19,13,3,VERDANT.crown(),BEAM);
        cupola(p,11,20,13,VERDANT,BEAM,SHROOMLIGHT);
        // Four offset spars. Each sail widens as it leaves the boss.
        // Plot in half steps so the cloth reads as diagonal from afar.
        keel(p,11,13,6,11,BEAM);
        for(int side=0;side<4;side++){
            for(int u=1;u<=19;u++){
                int limit=Math.min(5,1+u/3);
                for(int v=-1;v<=limit;v++){
                    if((u+v)%2!=0)continue;
                    int x=(u+v)/2,y=(u-v)/2;
                    if(Math.abs(x)>11||Math.abs(y)>11)continue;
                    int a=switch(side){case 0->x;case 1->y;case 2->-x;default->-y;};
                    int b=switch(side){case 0->y;case 1->-x;case 2->-y;default->x;};
                    boolean seam=v<=0||u>=19;
                    Block cloth=(v==1||v==2||u==12||u==13)?WOOL.red():WOOL.white();
                    p.put(11+a,13+b,6,seam?STRIPPED_SPRUCE_LOG:cloth);
                    if(seam && u%4==0)p.put(11+a,13+b,5,RUSSET);
                }
            }
        }
        p.box(10,12,5,12,14,5,BEAM);
        for(int i:new int[]{-1,1}){
            p.put(11+i,13,5,RUSSET);
            p.put(11,13+i,5,RUSSET);
        }
        p.put(11,13,4,MANGROVE_PLANKS);
        p.put(11,13,3,SHROOMLIGHT);
        for(int x:new int[]{16,21})for(int z:new int[]{16,21})p.post(x,1,z,5,BEAM);
        p.box(16,0,16,21,0,21,SPRUCE_PLANKS);
        saddle(p,19,5,15,22,3,RED,TAR,null);
        p.post(18,1,18,5,STRIPPED_OAK_LOG);
        p.put(20,1,20,CRAFTING_TABLE);
        p.lamp(17,3,16,0,false);
        rail(p,16,4,16,21,BEAM);
        p.put(17,1,20,HAY_BLOCK);
        p.put(18,1,20,HAY_BLOCK);
    }

    static void apiary(Stonework p){
        // Raised settling hall. The chimney and the colony directly
        // above the smoke pan stay in an open shaft through the lantern.
        int x=9,z=16;
        for(int a:new int[]{5,13})for(int b:new int[]{14,18}){
            p.post(a,3,b,10,STRIPPED_SPRUCE_LOG);
            p.put(a,5,b,RUSSET);
            p.put(a,10,b,HONEYCOMB_BLOCK);
        }
        octagon(p,x,6,z,5,SPRUCE_SLAB,SPRUCE_PLANKS);
        for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++){
            int u=Math.abs(dx),v=Math.abs(dz),sum=u+v;
            if(sum>6 || (Math.max(u,v)<4&&sum<6))continue;
            int a=x+dx,b=z+dz;
            boolean frame=u==2||v==2;
            p.post(a,7,b,10,frame?STRIPPED_SPRUCE_LOG:STAINED_GLASS.orange());
            p.put(a,6,b,BEAM);
            if(!frame){
                p.put(a,8,b,SHROOMLIGHT);
                p.put(a,9,b,STAINED_GLASS.yellow());
            }else{
                p.put(a,9,b,HONEYCOMB_BLOCK);
                p.put(a,7,b,BAMBOO_MOSAIC);
            }
        }
        for(int a=6;a<=12;a++){
            p.leaf(a,6,11,a%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(a%2==0)p.put(a,7,11,DANDELION);
        }
        for(int a:new int[]{6,12})p.lamp(a,5,12,1,false);
        octagon(p,x,10,z,5,BEAM,BEAM);
        int[] radius={6,6,5,4,3};
        for(int n=0;n<radius.length;n++){
            octagon(p,x,11+n,z,radius[n],n==0||n==3?HONEY.crown():n==2?HONEYCOMB_BLOCK:BAMBOO_MOSAIC,
                n==0?STRIPPED_OAK_LOG:BAMBOO_PLANKS);
        }
        cupola(p,x,16,z,HONEY,BEAM,SHROOMLIGHT);
        for(int k=0;k<2;k++){
            p.box(20+k,5+k,0,20+k,5+k,9,VERDANT.step().defaultBlockState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,EAST));
            p.box(23-k,5+k,0,23-k,5+k,9,VERDANT.step().defaultBlockState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,WEST));
        }
        for(int a:new int[]{5,13}){
            p.post(a,3,9,4,STRIPPED_SPRUCE_LOG);
            p.put(a,5,9,HONEYCOMB_BLOCK);
            p.put(a,6,9,LANTERN);
        }
        for(int a:new int[]{4,6,12,14})for(int b:new int[]{3,5,7,10}){
            int h=b<6?0:1;
            p.put(a,h,b,GRASS_BLOCK);
            p.put(a,h+1,b,DANDELION);
        }
        // Bee-shaped weather vane on the hive.
        p.across(8,23,16,11,WOOL.yellow());
        p.put(9,23,16,BEAM);
        p.put(11,23,15,DARK_OAK_BUTTON.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,SOUTH));
        p.put(8,24,16,STAINED_GLASS.white());
        p.put(10,24,16,STAINED_GLASS.white());
        p.post(9,6,17,22,AIR);
        p.post(13,8,18,21,AIR);
        // Tiny weighing sheds over the two uppermost colonies.
        for(int a:new int[]{2,16}){
            for(int dx:new int[]{-2,2})for(int b:new int[]{14,18}){
                p.post(a+dx,3,b,7,STRIPPED_SPRUCE_LOG);
            }
            p.box(a-1,3,17,a+1,6,17,MILK);
            p.put(a,4,17,STAINED_GLASS.yellow());
            p.put(a,5,17,SHROOMLIGHT);
            rail(p,a-2,6,14,a+2,STRIPPED_SPRUCE_LOG);
            p.lamp(a,5,14,1,false);
            saddle(p,a,7,13,19,3,VERDANT,TAR,MILK);
            p.put(a,8,14,HONEYCOMB_BLOCK);
            p.put(a,11,14,LIGHTNING_ROD.waxed().unaffected());
        }
        for(int i:new int[]{3,6,12,15}){
            p.stair(i,3,8,BAMBOO_MOSAIC_STAIRS,NORTH);
            p.stair(i,4,13,BAMBOO_MOSAIC_STAIRS,NORTH);
            for(int s:new int[]{-1,1}){
                p.put(i+s,3,8,BAMBOO_MOSAIC_SLAB);
                p.put(i+s,4,13,BAMBOO_MOSAIC_SLAB);
            }
        }
    }

    static void herbalist(Stonework p){
        var plum=new Tile(DYED_TERRACOTTA.purple(),WOOL_STAIRS.purple(),WOOL_SLAB.purple());
        // The attic projects beyond the ground storey on exposed joists.
        for(int z:new int[]{5,13}){
            for(int x:new int[]{4,6,10,12}){
                p.post(x,2,z,3,MILK);
                p.put(x,4,z==5?4:14,STRIPPED_SPRUCE_LOG);
            }
            for(int x:new int[]{5,11})p.put(x,3,z,STAINED_GLASS.yellow());
            p.put(8,4,z,BEAM);
        }
        for(int x:new int[]{3,13}){
            for(int z=5;z<=13;z++){
                if(z!=9 && z!=5 && z!=13)p.put(x,3,z,MILK);
                p.put(x,5,z,STRIPPED_SPRUCE_LOG);
            }
        }
        saddle(p,8,6,3,15,7,plum,TAR,MILK);
        for(int z:new int[]{6,12})for(int i=1;i<=6;i++)for(int s:new int[]{-1,1}){
            int a=8+s*(7-i);
            if(a==14&&z==6)continue;
            p.stair(a,6+i,z,CRIMSON_STAIRS,s<0?EAST:WEST);
        }
        for(int z:new int[]{5,13}){
            p.put(8,13,z,STRIPPED_DARK_OAK_LOG);
            p.put(8,14,z,LIGHTNING_ROD.waxed().unaffected());
        }
        // Flush violet ribs and a pale cross on either gable.
        for(int i=0;i<=6;i++)for(int z:new int[]{3,15})for(int s:new int[]{-1,1}){
            p.stair(8+s*(7-i),6+i,z,WOOL_STAIRS.purple(),s<0?EAST:WEST);
            if(i%2==0)p.put(8+s*(7-i),5+i,z,CRIMSON_PLANKS);
        }
        for(int z:new int[]{4,14}){
            rail(p,3,5,z,13,BEAM);
            rail(p,5,9,z,11,BEAM);
            for(int x:new int[]{6,10})p.post(x,6,z,9,BEAM);
            p.box(7,6,z,9,8,z,STAINED_GLASS.yellow());
            p.post(8,6,z,8,SPRUCE_FENCE);
            p.put(8,10,z,SHROOMLIGHT);
            p.post(8,11,z,12,BEAM);
            for(int x:new int[]{5,11})p.post(x,6,z,8,CRIMSON_PLANKS);
            int v=z==4?3:15;
            p.put(8,14,v,LIGHTNING_ROD.waxed().unaffected());
            for(int x=5;x<=11;x++){
                p.leaf(x,5,v,(x&1)==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(x!=8 && (x&1)==1)p.put(x,4,v,HANGING_ROOTS);
                if(x!=8)p.put(x,6,v,x%2==0?ALLIUM:CORNFLOWER);
            }
        }
        // Two dormers and the copper lantern over the glasshouse.
        for(int x:new int[]{3,13}){
            var q=p.at(x,0,10,x==3?EAST:WEST);
            q.box(-1,7,0,1,8,2,BEAM);
            q.post(0,7,0,8,SHROOMLIGHT);
            saddle(q,0,9,-1,3,2,plum,TAR,MILK);
            q.put(0,8,0,STAINED_GLASS.orange());
            for(int dx:new int[]{-1,1})q.leaf(dx,6,-1,FLOWERING_AZALEA_LEAVES);
        }
        for(int z=4;z<=12;z++){
            boolean metal=z==4||z==8||z==12;
            for(int x=-4;x<=-1;x++){
                int h=(x==-4||x==-1)?5:6;
                p.put(x,h-1,z,metal?RUSSET:GLASS);
                p.put(x,h,z,metal?VERDIGRIS:STAINED_GLASS.lightBlue());
            }
        }
        for(int x:new int[]{-3,-2}){
            p.along(x,7,4,12,VERDANT.crown());
            p.put(x,7,4,RUSSET);
        }
    }

    static void barn(Stonework p){
        // Red lead, white bracing and an oversized painted ear of wheat.
        for(int z:new int[]{6,22})for(int x=3;x<=17;x++){
            if(x>=8&&x<=12&&z==6)continue;
            p.post(x,2,z,6,x==3||x==7||x==13||x==17?MILK:MANGROVE_PLANKS);
        }
        for(int x:new int[]{3,17})for(int z=7;z<22;z++){
            if(z==10||z==18)continue;
            p.post(x,2,z,6,(z-6)%4==0 || z==9 || z==19?MILK:MANGROVE_PLANKS);
        }
        saddle(p,10,8,4,24,9,RED,PEARL,MANGROVE_PLANKS);
        for(int z:new int[]{5,23}){
            p.box(6,6,z,14,10,z,MANGROVE_PLANKS);
            p.box(8,11,z,12,13,z,MANGROVE_PLANKS);
            p.across(3,6,z,17,MILK);
            for(int x:new int[]{6,14})p.post(x,6,z,11,MILK);
        }
        p.panel(7,14,4,new Block[]{HONEYCOMB_BLOCK,BAMBOO_MOSAIC,SHROOMLIGHT},
            "   0   ",
            " 0 2 0 ",
            "0 010 0",
            " 0 1 0 ",
            "0 212 0",
            " 0 1 0 ",
            "  010  ",
            "   1   ");
        for(int x:new int[]{4,16}){
            p.post(x,3,5,5,WOOL.yellow());
            p.put(x,4,4,RUSSET);
            p.corbel(x,6,4,MANGROVE_STAIRS,NORTH);
            p.lamp(x,5,4,1,false);
        }
        p.box(9,15,13,11,17,15,BEAM);
        cupola(p,10,17,14,RED,MILK,SHROOMLIGHT);
        for(int cx:new int[]{-3,23}){
            int z=cx<0?26:12;
            if(cx<0){
                octagon(p,cx,0,z,3,STONE_BRICKS,STONE_BRICKS);
                for(int y=1;y<=5;y++)octagon(p,cx,y,z,3,MILK,y<3?HAY_BLOCK:null);
                p.box(cx+3,1,z,cx+3,2,z,AIR);
                p.post(cx,1,z-2,13,STRIPPED_SPRUCE_LOG);
            }
            for(int y=5;y<=15;y++){
                octagon(p,cx,y,z,3,(y%5==0)?POLISHED_ANDESITE:MILK,null);
                if(y%5==0)continue;
                for(int s:new int[]{-1,1}){
                    p.put(cx+3*s,y,z,SMOOTH_SANDSTONE);
                    p.put(cx,y,z+3*s,SMOOTH_SANDSTONE);
                }
            }
            for(int y:new int[]{7,12})for(int s:new int[]{-1,1}){
                p.put(cx,y,z+s*3,STAINED_GLASS.orange());
                p.put(cx+s*3,y,z,STAINED_GLASS.orange());
            }
            octagon(p,cx,16,z,4,PEARL.crown(),BEAM);
            for(int n=0;n<4;n++)octagon(p,cx,17+n,z,4-n,TILE.crown(),TILE.solid());
            p.put(cx,20,z,TILE.solid());
            pennant(p,cx,21,z,WOOL.red(),WOOL.yellow());
        }
    }

    static void fold(Stonework p){
        saddle(p.at(1,0,16,EAST),0,5,0,11,5,RED,FIR,MILK);
        for(int a:new int[]{2,7,12})for(int b:new int[]{13,19})p.put(a,4,b,BEAM);
        for(int b:new int[]{13,19})for(int a=3;a<=11;a++){
            if(a==7)continue;
            p.put(a,3,b,(a==5||a==9)?STRIPPED_SPRUCE_LOG:MILK);
            if(a==4||a==10)p.put(a,2,b,STAINED_GLASS.yellow());
        }
        for(int x:new int[]{4,10}){
            p.post(x,1,11,5,STRIPPED_DARK_OAK_LOG);
            p.put(x,4,11,RUSSET);
        }
        p.box(4,5,11,10,7,15,MILK);
        saddle(p,7,7,9,16,4,RED,TAR,MILK);
        p.panel(5,9,10,new Block[]{MILK,MAROON,BEAM},
            " 212 ",
            "21012",
            "20102",
            "21012",
            "20102");
        rail(p,4,4,10,10,BEAM);
        saddle(p,7,3,9,12,3,FIR,TAR,null);
        for(int x:new int[]{5,9}){
            p.put(x,3,10,STRIPPED_DARK_OAK_LOG);
            p.put(x,2,10,SHROOMLIGHT);
        }
        for(int x:new int[]{1,3,11})for(int z:new int[]{12,20})p.put(x,6,z,MOSS_CARPET);
        p.post(7,10,12,12,BEAM);
        ram(p,7,13,12);
        // Three different rugs hanging out to dry. Keep the track into
        // the pen clear and leave the trough accessible.
        rail(p,1,4,8,6,STRIPPED_SPRUCE_LOG);
        for(int a:new int[]{1,6})p.post(a,1,8,3,SPRUCE_FENCE);
        for(int a=2;a<=5;a++)for(int y=2;y<=4;y++){
            boolean red=(a==2||a==5)^(y==3);
            p.put(a,y,8,red?WOOL.red():WOOL.white());
        }
        line(p,15,5,4,25,WOOL.red(),WOOL.white());
        for(int x:new int[]{15,25})p.put(x,1,4,STONE_BRICKS);
        var rail=p.at(25,0,6,NORTH);
        line(rail.at(0,0,0,WEST),0,5,0,9,WOOL.orange(),WOOL.red());
        p.post(21,6,17,7,BEAM);
        ram(p,21,8,17);
    }

    private static void ram(Stonework p,int x,int y,int z){
        rail(p,x-1,y-1,z,x+1,BEAM);
        p.put(x-1,y,z,SPRUCE_FENCE);
        p.put(x+1,y,z,SPRUCE_FENCE);
        p.across(x-1,y+1,z,x+1,WOOL.white());
        p.put(x-1,y+2,z,WOOL_SLAB.white());
        p.put(x,y+2,z,WOOL_SLAB.white());
        p.put(x+1,y+2,z,WOOL.white());
        p.put(x+1,y+2,z-1,STRIPPED_OAK_LOG);
        p.stair(x+1,y+1,z-1,SPRUCE_STAIRS,NORTH);
        for(int a:new int[]{x,x+2})p.put(a,y+2,z-1,BIRCH_SLAB);
    }

    static void orchard(Stonework p){
        // The cache and the altar lie between two buttress roots. The
        // trunk bends across them from the west and splits over the yard.
        p.rib(4,1,14,9,3,13,DARK_OAK_LOG);
        p.rib(7,1,18,10,4,14,DARK_OAK_LOG);
        p.rib(8,1,11,9,4,13,DARK_OAK_LOG);
        p.rib(11,1,16,11,5,14,ROOTED_DIRT);
        p.rib(8,1,10,10,4,12,CHERRY_LOG);
        for(int h=1;h<=12;h++){
            int x=h<5?9:h<8?10:h<10?11:12;
            int z=13+(h>=7?1:0);
            p.box(x-1,h,z-1,x+1,h,z+1,h%5==2?CHERRY_WOOD:DARK_OAK_WOOD);
            if(h<8)p.put(x+1,h,z-1,STRIPPED_DARK_OAK_LOG);
            if(h<4)p.leaf(x-2,h,z-1,FLOWERING_AZALEA_LEAVES);
        }
        int[][] limbs={{3,12,10,3},{6,15,7,4},{5,14,16,4},{7,11,20,3},{12,18,12,4},
            {15,17,18,4},{19,15,16,4},{21,13,11,3},{16,16,7,3},{20,12,5,3},{11,18,9,3}};
        for(int[] tip:limbs){
            int x=tip[0],y=tip[1],z=tip[2],r=tip[3];
            int x0=(11+x)/2,z0=(14+z)/2;
            p.rib(11,8,14,x0,y-3,z0,CHERRY_WOOD);
            p.rib(11,9,14,x0,y-2,z0,DARK_OAK_WOOD);
            p.rib(x0,y-3,z0,x,y-1,z,CHERRY_WOOD);
            p.rib(x0,y-2,z0,x,y,z,CHERRY_WOOD);
            for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
                int d=a*a+b*b;
                if(d>r*r||x+a<0||x+a>24||z+b<0||z+b>24)continue;
                int n=Math.floorMod((a+x)*37+b*17+z*29,13);
                int h=y+1+(d<r*r-4?1:0)+(d<3?1:0)+(n==4?1:0)-(n==6?1:0);
                if(n==0 && d>r*r-4)continue;
                p.leaf(x+a,h,z+b,CHERRY_LEAVES);
                p.leaf(x+a,h-1,z+b,n==3?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
                if(n%4==0)p.leaf(x+a,h-2,z+b,CHERRY_LEAVES);
                if(n==8 && d>=r*r-4){
                    p.leaf(x+a,h-2,z+b,FLOWERING_AZALEA_LEAVES);
                    p.leaf(x+a,h-3,z+b,CHERRY_LEAVES);
                }
            }
            p.lamp(x,y-2,z,1+(x%3),false);
            if(x<20){
                p.put(x+1,y,z,CHERRY_WOOD);
                p.put(x+1,y-1,z,DARK_OAK_FENCE);
                p.post(x+1,y-3,z,y-2,WOOL.red());
                p.put(x+1,y-4,z,SPRUCE_FENCE);
            }
        }
        saddle(p,20,5,17,24,4,RED,TAR,MILK);
        p.put(20,6,18,STAINED_GLASS.yellow());
        p.put(20,7,18,SHROOMLIGHT);
        p.put(20,6,23,GLASS);
        for(int a:new int[]{18,22})p.put(a,4,18,MILK);
        p.put(12,5,12,BEAM);
        p.lamp(12,4,12,0,false);
        p.rib(10,5,13,12,5,12,CHERRY_LOG);
    }

    static void lastHarvest(Stonework p){
        // A harvest giant stepping out of the ruined field. One foot
        // caught in the furrow, one arm high, hat pulled into the wind.
        Block black=POLISHED_BLACKSTONE,rag=DYED_TERRACOTTA.purple();
        p.rib(9,1,13,10,6,13,STRIPPED_SPRUCE_LOG);
        p.rib(10,6,13,11,10,11,STRIPPED_SPRUCE_LOG);
        p.rib(14,1,7,15,6,9,STRIPPED_DARK_OAK_LOG);
        p.rib(15,6,9,12,10,11,STRIPPED_DARK_OAK_LOG);
        for(int[] knot:new int[][]{{10,6,13},{15,6,9},{9,2,13},{14,2,7}})
            octagon(p,knot[0],knot[1],knot[2],1,HAY_BLOCK,BEAM);
        p.box(10,9,10,13,15,12,HAY_BLOCK);
        p.rib(10,14,11,6,12,10,STRIPPED_SPRUCE_LOG);
        p.rib(6,12,10,2,15,9,HAY_BLOCK);
        p.rib(13,14,11,16,10,9,HAY_BLOCK);
        p.rib(16,10,9,20,12,9,DARK_OAK_LOG);
        p.rib(20,12,9,21,10,8,SPRUCE_FENCE);
        p.post(20,10,8,12,DARK_OAK_FENCE);
        p.post(19,10,8,12,DARK_OAK_FENCE);
        p.post(2,13,9,15,DARK_OAK_LOG);
        p.rib(2,1,11,2,15,9,STRIPPED_DARK_OAK_LOG);
        p.put(1,15,9,DARK_OAK_LOG);
        p.lamp(1,14,9,4,true);
        for(int i=0;i<7;i++){
            int x=8-i;
            p.post(x,11+i%3,10,13+i%2,black);
            if(i%2==0)p.post(x,9-i/2,10,11,rag);
        }
        for(int a=0;a<8;a++){
            int cx=11-a/2;
            int z=12+a/3;
            p.box(cx-2,14-a,z-2,cx,14-a,z+1,rag);
            p.post(cx-3,11-a,z,14-a,DYED_TERRACOTTA.black());
            p.put(cx,14-a,z-2,BLACKSTONE);
            p.put(cx+1,14-a,z-2,a%3==0?HONEYCOMB_BLOCK:rag);
            if(a<5)p.put(13,14-a,9,rag);
        }
        p.rib(11,14,9,16,10,8,DYED_TERRACOTTA.purple());
        p.rib(15,10,8,20,12,8,STRIPPED_DARK_OAK_LOG);
        p.post(15,7,8,10,rag);
        p.post(13,9,8,12,BLACKSTONE);
        p.put(12,12,8,HONEYCOMB_BLOCK);
        p.put(12,14,8,HONEYCOMB_BLOCK);
        p.post(12,15,11,17,BEAM);
        octagon(p,13,16,10,3,DYED_TERRACOTTA.orange(),PUMPKIN);
        for(int h=17;h<=19;h++)octagon(p,13,h,10,3,h==18?PUMPKIN:DYED_TERRACOTTA.orange(),SHROOMLIGHT);
        p.panel(11,19,7,new Block[]{PUMPKIN,SHROOMLIGHT,BEAM},
            "20002",
            "21212",
            "12021",
            "21112");
        octagon(p,13,20,10,6,DEEPSLATE_TILE_SLAB,black);
        p.box(8,20,7,16,20,13,black);
        for(int i=0;i<6;i++){
            int x=13-(i*i)/8;
            octagon(p,x,21+i,10,Math.max(1,3-i/2),i==1?STRIPPED_SPRUCE_LOG:black,black);
        }
        p.rib(10,26,10,6,25,10,black);
        p.rib(6,25,10,5,23,10,black);
        p.lamp(5,22,10,1,true);
        p.put(13,22,7,RUSSET);
        for(int[] a:new int[][]{{16,21,9},{9,21,9},{3,15,10}}){
            p.put(a[0],a[1],a[2],BLACKSTONE_STAIRS.defaultBlockState());
            p.put(a[0],a[1]+1,a[2],BLACKSTONE_SLAB);
        }
        p.put(11,1,9,JACK_O_LANTERN.defaultBlockState().setValue(
            net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,SOUTH));
    }

    static void toadstool(Stonework p){
        // The cellar's small specimen has a second storey above ground.
        // Follow the ladder on the north side of the stalk to the gills.
        for(int h=9;h<=17;h++){
            int cx=h>=15?11:10;
            octagon(p,cx,h,10,3,h%4==2?SMOOTH_SANDSTONE:MUSHROOM_STEM,null);
            p.box(cx-1,h,9,cx+1,h,11,AIR);
        }
        for(int z:new int[]{7,13})for(int h=13;h<=15;h++){
            p.put(10,h,z,STAINED_GLASS.yellow());
            p.put(11,h,z,STAINED_GLASS.orange());
        }
        // An opening into the upper lantern, never through the chest.
        p.post(10,1,10,13,MUSHROOM_STEM);
        p.post(10,1,11,13,AIR);
        p.post(10,1,12,11,AIR);
        p.box(10,1,11,10,13,11,LADDER.defaultBlockState().setValue(
            net.minecraft.world.level.block.LadderBlock.FACING,NORTH));
        p.box(9,12,9,12,12,10,BIRCH_PLANKS);
        p.put(12,13,10,RED_MUSHROOM);
        p.put(11,16,10,SHROOMLIGHT);
        p.put(9,13,10,CRAFTING_TABLE);
        // A crooked fly agaric. Bands overlap at the lip. Cream spots
        // continue down the side instead of disappearing on a flat top.
        for(int a=-9;a<=9;a++)for(int b=-9;b<=9;b++){
            int d=a*a+b*b;
            if(d>88)continue;
            int x=11+a,z=10+b;
            int u=(a-b+24)/10-2;
            int y=18+u+(d<61?1:0)+(d<41?1:0)+(d<20?2:0)+(d<9?1:0);
            boolean dot=false;
            for(int[] pair:new int[][]{{0,-1},{3,4},{-5,3},{-6,-3},{6,-2},{2,-6},{-1,7},{8,3},{-2,-4}})
                if((a-pair[0])*(a-pair[0])+(b-pair[1])*(b-pair[1])<3)dot=true;
            boolean gill=Math.abs(a)==Math.abs(b)||a==0||b==0||Math.abs(a)==2*Math.abs(b)||Math.abs(b)==2*Math.abs(a);
            int low=17+u+(gill?-1:0);
            p.post(x,low,z,y-1,gill?MUSHROOM_STEM:SMOOTH_SANDSTONE);
            p.put(x,y,z,dot?MILK:RED_MUSHROOM_BLOCK);
            if(d>63 || dot)p.put(x,y-1,z,dot?MILK:MANGROVE_PLANKS);
            if(d>71)p.put(x,y-2,z,RED_MUSHROOM_BLOCK);
            if(gill && d>29 && d<44)p.put(x,low,z,SHROOMLIGHT);
        }
        for(int[] spore:new int[][]{{2,2,11},{2,18,12},{18,2,10},{18,18,12}}){
            int a=spore[0],b=spore[1],h=spore[2];
            p.post(a,5,b,h,MUSHROOM_STEM);
            octagon(p,a,h,b,2,WARPED_WART_BLOCK,SHROOMLIGHT);
            octagon(p,a,h+1,b,1,VERDIGRIS,SEA_LANTERN);
            p.put(a,h+2,b,WARPED_SLAB);
            p.put(a+1,h-1,b,SHROOMLIGHT);
        }
        for(int s:new int[]{-1,1}){
            p.post(10+s*2,5,0,8,BEAM);
            p.leaf(10+s*2,8,0,FLOWERING_AZALEA_LEAVES);
            p.stair(10+s*2,9,0,MANGROVE_STAIRS,s<0?EAST:WEST);
            p.put(10+s,9,0,CRIMSON_PLANKS);
        }
        p.put(10,10,0,RED_MUSHROOM_BLOCK);
        p.put(10,9,0,SHROOMLIGHT);
    }
}
