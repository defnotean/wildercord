package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Signs visible above the canopy, through fog and in scarce light. */
final class NightRoad {
    private NightRoad(){}

    /** Winding body climbs from the well, returning across the roof.
     * Each cross section has a scaled back and a striped belly. */
    private static void coil(Stonework p,int x,int y,int z,int a,int b,int c,int width){
        int dx=a-x,dy=b-y,dz=c-z,n=Math.max(1,Math.max(Math.abs(dx),Math.max(Math.abs(dy),Math.abs(dz))));
        for(int t=0;t<=n;t++){
            int u=x+Math.round((float)(t*dx)/n),v=y+Math.round((float)(t*dy)/n),w=z+Math.round((float)(t*dz)/n);
            for(int i=-width;i<=width;i++)for(int j=-width;j<=width;j++)for(int k=-width;k<=width;k++){
                int rr=i*i+j*j+k*k;
                if(rr>width*width+width-1)continue;
                int fleck=Math.floorMod(3*(u+i)+v+w+k,11);
                Block scale=j==-width?OCHRE:j==0&&Math.floorMod(u+i+w+k+v,5)==0?HONEYCOMB_BLOCK:
                        fleck<=2?WARPED_WART_BLOCK:fleck<=5?VERDIGRIS:DARK_PRISMARINE;
                p.put(u+i,v+j,w+k,scale);
            }
        }
    }

    static void venom(Stonework p){
        int[][] turns={{-3,2,4},{3,6,3},{5,8,8},{4,9,17},{11,10,19},{18,11,16},{18,13,7},
                {15,16,4},{7,17,4},{4,18,10},{8,20,16},{14,21,16},{17,23,12},{16,26,8},
                {14,28,6},{10,28,5}};
        for(int i=1;i<turns.length;i++){
            int[] a=turns[i-1],b=turns[i];
            coil(p,a[0],a[1],a[2],b[0],b[1],b[2],i<3?1:2);
        }
        Stonework q=p.at(10,28,5,NORTH);
        // Broad viper skull with a green-burning mouth, black pupils,
        // backwards horns and a split tongue hanging over the stairs.
        for(int i=0;i<=7;i++){
            int r=i<=1?4:i<=4?3:2;
            q.across(-r,0,-i,r,VERDIGRIS);
            q.across(1-r,1,-i,r-1,WARPED_WART_BLOCK);
            q.across(-r,-1,-i,r,DARK_PRISMARINE);
            q.across(-r,-4,-i,r,DARK_PRISMARINE);
            q.across(1-r,-3,-i,r-1,i<3?VERDANT_FROGLIGHT:NETHER_WART_BLOCK);
            if(i<=2)q.across(1-r,2,-i,r-1,VERDIGRIS);
        }
        for(int s:new int[]{-1,1}){
            q.rib(s*2,1,-4,s*5,4,2,VERDIGRIS);
            q.rib(s*3,2,-2,s*5,5,1,HONEYCOMB_BLOCK);
            q.rib(s*5,5,1,s*6,6,3,SMOOTH_SANDSTONE);
            q.post(s*2,-1,-5,1,SHROOMLIGHT);
            q.put(s*2,0,-6,BLACKSTONE);
            q.put(s*2,1,-6,VERDIGRIS);
            q.put(s,1,-7,POLISHED_BLACKSTONE);
            q.post(s*2,-3,-7,-1,BONE_BLOCK);
            q.stair(s*2,-3,-7,QUARTZ_STAIRS,NORTH);
            q.rib(0,-5,-7,s*2,-6,-9,NETHER_WART_BLOCK);
        }
        q.post(0,-5,-7,-3,NETHER_WART_BLOCK);
        for(int s:new int[]{-1,1}){
            int x=11+3*s;
            for(int z=0;z<=7;z++){
                p.put(x,z+2,z,MOSSY_STONE_BRICKS);
                p.stair(x,z+3,z,MOSSY_STONE_BRICK_STAIRS,NORTH);
            }
            for(int z:new int[]{0,5,18}){
                int a=11+(z==0?10:9)*s;
                int h=z==5?8:5;
                p.post(a,1,z,h,MOSSY_STONE_BRICKS);
                p.put(a,h-1,z,CHISELED_STONE_BRICKS);
                p.put(a,h,z,VERDANT_FROGLIGHT);
                p.put(a,h+1,z,PRISMARINE_BRICK_SLAB);
            }
            // Roots of the two strangler figs force their way out of the plaza.
            for(int t:new int[]{0,1}){
                int a=11+13*s,b=t==0?9:21,h=t==0?12:20;
                p.post(a,1,b,h,JUNGLE_LOG);
                p.rib(a,4,b,a-2*s,1,b+2,MANGROVE_ROOTS);
                p.rib(a,h-2,b,a-4*s,h+2,b,JUNGLE_WOOD);
                for(int u=-4;u<=4;u++)for(int v=-4;v<=4;v++){
                    int r=u*u+v*v;
                    if(r>19)continue;
                    p.leaf(a+u,h+3-r/6,b+v,JUNGLE_LEAVES);
                    if((u+v+h)%3==0)p.leaf(a+u,h+2-r/6,b+v,AZALEA_LEAVES);
                    if(r==17)for(int k=0;k<3+Math.abs(v);k++)p.leaf(a+u,h-k,b+v,JUNGLE_LEAVES);
                }
            }
        }
    }

    static void crescent(Stonework p){
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
            Stonework q=p.at(7,0,7,d);
            for(int i:new int[]{0,11,22}){
                for(int s:new int[]{-1,1}){
                    q.rib(3*s,i+1,3,s,i+7,4,PURPUR_PILLAR);
                    q.rib(3*s,i+1,4,s,i+7,4,i==0?END_STONE_BRICKS:OBSIDIAN);
                    q.rib(s,i+7,4,0,i+9,4,AMETHYST_BLOCK);
                    q.put(3*s,i+1,4,PEARLESCENT_FROGLIGHT);
                }
            }
            for(int i:new int[]{11,22}){
                q.across(-3,i,4,3,CRYING_OBSIDIAN);
                q.across(-2,i+1,4,2,PURPUR_SLAB);
                q.lamp(0,i-1,4,1,true);
            }
            q.rib(0,25,4,0,31,6,OBSIDIAN);
            q.rib(0,31,6,0,36,7,PURPUR_PILLAR);
            q.rib(0,36,7,0,40,7,AMETHYST_BLOCK);
            q.rib(0,40,7,0,45,5,PURPUR_BLOCK);
            q.rib(0,45,5,0,48,3,AMETHYST_BLOCK);
            q.put(0,49,3,END_ROD);
            for(int s:new int[]{-1,1}){
                q.rib(s,28,5,s,34,7,PURPUR_BLOCK);
                q.rib(s,34,7,s,39,7,OBSIDIAN);
                q.put(s,37,7,PEARLESCENT_FROGLIGHT);
                q.put(s,31,6,GILDED_BLACKSTONE);
                q.rib(s,32,6,s*3,36,4,AMETHYST_BLOCK);
                q.put(3*s,37,4,END_ROD);
                q.rib(s*3,2,3,s*5,5,5,END_STONE_BRICKS);
                q.rib(s*5,5,5,s*4,9,4,PURPUR_PILLAR);
                q.put(s*5,6,5,AMETHYST_BLOCK);
                q.put(s*5,7,5,AMETHYST_CLUSTER);
            }
        }
        for(int y=-6;y<=6;y++){
            int r=(6-Math.abs(y))/2;
            octagon(p,7,42+y,7,r,Math.abs(y)%2==0?AMETHYST_BLOCK:STAINED_GLASS.magenta(),STAINED_GLASS.purple());
            p.put(7,42+y,7,PEARLESCENT_FROGLIGHT);
        }
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            p.rib(7+s,41,7+t,7+4*s,42,7+t*4,PURPUR_SLAB);
            p.put(7+s*4,43,7+t*4,END_ROD);
        }
    }

    private static final Block LAPIS=DYED_TERRACOTTA.blue();
    private static final Block BLUE=CONCRETE.blue();

    static void scarab(Stonework p){
        for(int s:new int[]{-1,1}){
            int x=10+9*s;
            for(int y=1;y<=20;y++){
                int r=y<=16?1:0;
                Block b=switch(y){
                    case 1,4,11,17-> LAPIS;
                    case 3,12,19,20-> HONEYCOMB_BLOCK;
                    case 6,9,15-> CHISELED_SANDSTONE;
                    default-> SMOOTH_SANDSTONE;
                };
                p.box(x-r,y,2-r,x+r,y,2+r,b);
                if(y>=6 && y<=16)p.put(x,y,1,y%4==2?OCHRE_FROGLIGHT:y%3==0?OCHRE:CHISELED_SANDSTONE);
            }
            p.put(x,21,2,LIGHTNING_ROD.waxed().unaffected());
            p.box(10+4*s,1,1,10+4*s,8,2,CUT_SANDSTONE);
            p.put(10+4*s,3,1,LAPIS);
            p.put(10+4*s,6,1,BLUE);
            p.post(10+5*s,1,1,3,CHISELED_SANDSTONE);
            p.put(10+5*s,4,1,CAMPFIRE);
            for(int z:new int[]{6,10,14}){
                p.post(x,1,z,7,SMOOTH_SANDSTONE);
                p.post(x,5,z,6,LAPIS);
                p.put(x,7,z,HONEYCOMB_BLOCK);
                p.put(x,8,z,CHISELED_SANDSTONE);
            }
            for(int z:new int[]{1,18}){
                p.post(10+s*6,6,z,10,CUT_SANDSTONE);
                p.post(10+s*5,8,z,12,CHISELED_SANDSTONE);
                p.rib(10+s*5,12,z,10,16,z,SMOOTH_SANDSTONE);
            }
            for(int k=0;k<=6;k++){
                int h=16+(k*k)/10;
                int a=10+s*(3+k);
                p.post(a,h-3,3,h-1,LAPIS);
                p.put(a,h,3,OCHRE);
                p.put(a,h+1,3,HONEYCOMB_BLOCK);
                p.post(a,h-3,2,h-1,BLUE);
                p.put(a,h-4,2,HONEYCOMB_BLOCK);
                p.put(a,h-5,2,LAPIS);
                p.put(a,h-6,2,OCHRE);
                if(k%2==0)p.put(a,h-3,2,OCHRE);
            }
            p.rib(10+s,16,2,10+3*s,18,2,HONEYCOMB_BLOCK);
            p.rib(10+3*s,18,2,10+2*s,19,2,OCHRE);
            p.rib(10+2*s,12,2,10+4*s,10,2,LAPIS);
            p.rib(10+s*5,18,5,10+s*5,22,5,CHISELED_SANDSTONE);
            p.rib(10+s*5,22,5,10,26,5,HONEYCOMB_BLOCK);
            p.rib(10+s*5,18,5,10,14,5,RUSSET);
        }
        p.box(6,7,1,14,8,2,CUT_SANDSTONE);
        p.across(5,8,1,15,BLUE);
        p.across(6,9,1,14,OCHRE);
        p.post(10,9,3,17,CUT_SANDSTONE);
        p.panel(7,18,1,new Block[]{OCHRE,HONEYCOMB_BLOCK,OCHRE_FROGLIGHT,LAPIS,BLUE,SMOOTH_SANDSTONE},
                "   1   ","  131  "," 13131 "," 42224 "," 13331 ","1021201","1011101","1011101"," 11011 ","  151  ");
        for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++){
            int r=x*x+y*y;
            if(r<=10){
                p.put(10+x,22+y,4,r<6?OCHRE_FROGLIGHT:HONEYCOMB_BLOCK);
                p.put(10+x,22+y,5,OCHRE);
            }
        }
        p.post(10,26,5,27,OCHRE_FROGLIGHT);
        p.put(10,28,5,LIGHTNING_ROD.waxed().unaffected());
        // Sand plugs and pots are functional archaeology. Dress only
        // the border around the loose square.
        for(int x:new int[]{8,12})for(int z=8;z<=12;z++)p.put(x,0,z,z==10?OCHRE_FROGLIGHT:LAPIS);
        for(int z:new int[]{8,12})for(int x=9;x<=11;x++)p.put(x,0,z,x==10?OCHRE_FROGLIGHT:LAPIS);
    }

    /** In narrow caves turn the resonators sideways to bracket the
     * listening slits. Do not excavate through the ceiling for a spire. */
    static void echo(Stonework p,boolean high){
        for(int s:new int[]{-1,1}){
            int x=8+5*s;
            p.post(x,1,1,6,POLISHED_BASALT);
            p.put(x,3,1,SEA_LANTERN);
            p.put(x,6,1,STRIPPED_SPRUCE_LOG);
            p.post(x-s,1,1,5,SPRUCE_FENCE);
            p.rib(x,6,1,8,8,1,STRIPPED_SPRUCE_LOG);
            p.put(x,7,1,AMETHYST_BLOCK);
            p.put(x,8,1,AMETHYST_CLUSTER);
            p.lamp(x-s,5,1,2,true);
            p.rib(8+s*2,6,2,8,8,2,SCULK);
            p.post(8+s*2,2,1,5,POLISHED_DEEPSLATE);
            p.put(8+2*s,5,1,SCULK_CATALYST);
            p.put(8+s,5,2,SEA_LANTERN);
            for(int z:new int[]{5,11}){
                int u=8+s*7;
                p.post(u,1,z,5,DEEPSLATE_TILES);
                p.post(u,2,z,3,AMETHYST_BLOCK);
                p.rib(u,5,z,u-s,7,z+1,SCULK);
                p.put(u-s,8,z+1,AMETHYST_CLUSTER);
            }
            p.along(8+s*7,5,5,11,DEEPSLATE_TILES);
            p.along(8+s*7,4,5,11,POLISHED_BASALT);
            for(int y:new int[]{2,6})p.along(8+s*7,y,6,10,y==2?DARK_PRISMARINE:SCULK);
            p.put(8+s*7,4,8,SEA_LANTERN);
            if(!high)continue;
            Stonework fork=p.at(x,0,6,NORTH);
            fork.box(-1,6,-1,1,10,1,CHISELED_DEEPSLATE);
            fork.post(0,8,-1,11,SEA_LANTERN);
            fork.post(0,10,0,14,POLISHED_BASALT);
            for(int t:new int[]{-1,1}){
                fork.rib(0,11,0,t*2,13,0,POLISHED_DEEPSLATE);
                fork.post(t*2,13,0,22,POLISHED_BASALT);
                fork.post(t*2,14,-1,20,DEEPSLATE_TILES);
                fork.post(t*2,14,1,20,SCULK);
                fork.post(t*2,15,-1,19,DARK_PRISMARINE);
                fork.put(t*2,21,0,SEA_LANTERN);
                fork.put(t*2,23,0,AMETHYST_BLOCK);
                fork.put(t*2,24,0,AMETHYST_CLUSTER);
            }
            fork.put(0,14,0,SEA_LANTERN);
            fork.rib(-2*s,17,0,-4*s,16,0,IRON_BARS);
            p.rib(x,6,13,x,11,13,DEEPSLATE_TILES);
            p.across(x-1,11,13,x+1,SCULK);
            for(int i:new int[]{-1,1}){
                p.post(x+i,12,13,15,POLISHED_BASALT);
                p.put(x+i,16,13,AMETHYST_BLOCK);
            }
        }
        p.put(8,7,1,SEA_LANTERN);
        p.put(8,6,1,AMETHYST_BLOCK);
        if(high)for(int h=-4;h<=4;h++){
            int r=Math.min(2,(5-Math.abs(h))/2);
            octagon(p,8,17+h,6,r,h%2==0?AMETHYST_BLOCK:STAINED_GLASS.purple(),AMETHYST_BLOCK);
            if(r!=0)p.put(8,17+h,6,PEARLESCENT_FROGLIGHT);
        }
    }

    static void ember(Stonework p,boolean high){
        for(int s:new int[]{-1,1}){
            int x=9+6*s;
            for(int y=1;y<=7;y++){
                p.box(x-1,y,0,x+1,y,1,y==6?RED_NETHER_BRICKS:CHISELED_POLISHED_BLACKSTONE);
                p.put(x,y,0,y==2||y==5?SHROOMLIGHT:MAGMA_BLOCK);
            }
            p.box(x-1,8,0,x+1,8,1,POLISHED_BLACKSTONE_BRICKS);
            p.put(x,9,0,CAMPFIRE);
            p.put(x+s,9,0,RED_NETHER_BRICK_WALL);
            p.put(x-s,9,0,RED_NETHER_BRICK_WALL);
            for(int z:new int[]{4,9,14}){
                p.post(9+s*8,1,z,7,CHISELED_POLISHED_BLACKSTONE);
                p.put(9+s*8,8,z,SHROOMLIGHT);
                p.put(9+s*8,9,z,POLISHED_BLACKSTONE_BRICK_SLAB);
                p.put(9+s*9,3,z,MAGMA_BLOCK);
                p.put(9+s*9,4,z,SHROOMLIGHT);
            }
            p.post(9+s*3,1,9,10,POLISHED_BLACKSTONE_BRICKS);
            p.post(9+s*3,5,9,7,MAGMA_BLOCK);
            p.rib(9+s*3,7,9,9,9,9,RED_NETHER_BRICKS);
            p.post(9+s*3,11,10,16,CHISELED_POLISHED_BLACKSTONE);
            p.post(9+s*3,11,9,14,RED_NETHER_BRICKS);
            p.put(9+s*3,15,9,SHROOMLIGHT);
            p.put(9+s*3,16,9,BLACKSTONE);
            if(!high)continue;
            // Back-curving horns with a streak of fire on the inside.
            p.box(x-1,8,0,x+1,11,2,POLISHED_BLACKSTONE_BRICKS);
            p.post(x,8,0,10,SHROOMLIGHT);
            p.panel(x-1,11,0,new Block[]{MAROON,WOOL.red(),OCHRE},"121","020","121","020"," 1 ");
            for(int i=-1;i<=1;i++){
                p.rib(x+i,11,1,x+s*2+i,14,2,POLISHED_BASALT);
                p.rib(x+s*2+i,14,2,x+s*2+i,17,3,i==0?MAGMA_BLOCK:BLACKSTONE);
                p.rib(x+s*2+i,17,3,x+i,20,4,POLISHED_BLACKSTONE_BRICKS);
            }
            p.rib(x,20,4,x-3*s,23,5,BLACKSTONE);
            p.rib(x,20,3,x-2*s,22,4,RED_NETHER_BRICKS);
            p.put(x-3*s,24,5,POLISHED_BLACKSTONE_BRICK_WALL);
        }
        Stonework q=p.at(9,high?17:7,high?11:9,NORTH);
        q.post(0,0,0,high?15:9,RED_NETHER_BRICKS);
        q.post(0,1,-1,high?13:8,NETHER_WART_BLOCK);
        q.put(0,high?9:5,-1,SHROOMLIGHT);
        for(int s:new int[]{-1,1}){
            int a=high?9:5,b=high?4:2;
            q.rib(0,a-2,0,s*b,a,0,RED_NETHER_BRICKS);
            q.post(s*b,a,0,a+3,NETHER_WART_BLOCK);
            q.put(s*b,a+3,0,SHROOMLIGHT);
            q.put(s*b,a+4,0,RED_NETHER_BRICK_WALL);
            q.post(s*b,a,-1,a+2,RED_NETHER_BRICKS);
        }
        q.put(0,high?16:10,0,RED_NETHER_BRICK_WALL);
    }
}
