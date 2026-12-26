package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import static dev.wildercord.world.sites.oathhold.Garrison.BEAM;
import static dev.wildercord.world.sites.oathhold.Garrison.TIMBER;

/** Small independent stops across the lane from the rampart workshops. */
final class WallGardens {
    private WallGardens(){}
    static void verge(Stonework p,WallCourt q){
        for(int s:SIDES){
            int x=s*10;
            var a=p.facade(x,0,37,NORTH);
            var shade=Garrison.color(q.turn());
            switch(q.use()){
                case STAIRS -> {
                    if(s>0)shade(a,shade);
                    else {
                        a.box(-6,0,-4,6,0,4,SMOOTH_SANDSTONE);
                        for(int i:new int[]{-5,0,5})dummy(a,i,-1);
                    }
                }
                case STABLE -> {
                    if(s<0)wagon(a,shade);
                    else{
                        a.box(-4,0,-3,4,0,3,MOSS_BLOCK);
                        a.across(-4,1,-3,4,SPRUCE_FENCE);
                        for(int t:SIDES)a.along(4*t,1,-2,3,SPRUCE_FENCE);
                        a.across(-2,1,0,2,SPRUCE_PLANKS);
                        for(int i=-2;i<=2;i++)a.put(i,2,0,i==0?LANTERN:WATER_CAULDRON);
                        a.put(-4,2,3,LANTERN);
                        a.put(4,2,3,LANTERN);
                    }
                }
                case ARMORER -> {
                    if(s>0){
                        shade(a,shade);
                        a.across(-4,1,-2,4,BARREL);
                        a.put(-4,2,-2,WATER_CAULDRON);
                        a.put(-3,2,-2,SMITHING_TABLE);
                        a.put(1,2,-2,GRINDSTONE);
                        a.put(3,2,-2,LANTERN);
                        a.put(-3,1,2,ANVIL);
                        a.put(4,1,1,CRAFTING_TABLE);
                    }else{
                        a.box(-6,0,-4,6,0,4,COARSE_DIRT);
                        for(int t:SIDES)dummy(a,t*3,0);
                    }
                }
                case MESS -> {
                    shade(a,shade);
                    a.box(-3,1,0,3,1,1,SPRUCE_PLANKS);
                    for(int i=-3;i<=3;i++){
                        a.stair(i,1,2,SPRUCE_STAIRS,SOUTH);
                        a.stair(i,1,-1,SPRUCE_STAIRS,NORTH);
                        if(i%3==0)a.put(i,2,1,i==0?LANTERN:CAKE);
                    }
                }
                case BOWYER -> {
                    if(s>0)wagon(a,shade);
                    else{
                        shade(a,shade);
                        a.across(-4,1,-2,4,FLETCHING_TABLE);
                        for(int x0=-4;x0<5;x0+=2)a.put(x0,2,-2,x0==0?LANTERN:TARGET);
                        a.put(-4,1,1,BARREL);
                        a.put(4,1,1,BARREL);
                    }
                }
                case ORCHARD, INFIRMARY -> {
                    for(int i:new int[]{-4,4})tree(a,i,-1,q.turn()+s);
                    beds(a,-2,1,2);
                    for(int j=-2;j<=2;j++)a.stair(j,1,4,BIRCH_STAIRS,NORTH);
                }
            }
        }
    }

    private static void dummy(Stonework a,int x,int v){
        a.put(x,1,v,CHISELED_STONE_BRICKS);
        a.post(x,2,v,6,SPRUCE_FENCE);
        a.across(x-2,4,v,x+2,STRIPPED_OAK_LOG);
        a.put(x,4,v,HAY_BLOCK);
        a.put(x,4,v+1,TARGET);
        a.put(x,5,v,HAY_BLOCK);
        a.put(x,6,v,CARVED_PUMPKIN.defaultBlockState().setValue(
            net.minecraft.world.level.block.CarvedPumpkinBlock.FACING,SOUTH));
        a.put(x,7,v,DARK_OAK_SLAB);
    }

    private static void shade(Stonework a,Block cloth){
        for(int s:SIDES)for(int t:SIDES){
            a.post(s*5,1,t*3,6,SPRUCE_FENCE);
            a.put(s*5,1,t*3,BEAM);
            a.put(s*5,6,t*3,GOLD);
        }
        for(int v=-4;v<=4;v++){
            int y=8-Math.abs(v)/2;
            for(int x=-6;x<=6;x++){
                Block b=x%4==0?WOOL.white():cloth;
                a.put(x,y,v,b);
                if(v%2==0 || Math.abs(x)==6)a.put(x,y-1,v,b);
            }
        }
        a.lamp(0,6,0,2,false);
        a.across(-6,6,-3,6,TIMBER);
        a.across(-6,6,3,6,TIMBER);
    }

    private static void wagon(Stonework a,Block cloth){
        a.box(-4,2,-1,4,2,1,SPRUCE_PLANKS);
        for(int s:SIDES){
            a.across(-4,3,s,4,BEAM);
            a.across(4,2,s,7,TIMBER);
            a.put(-4,3,s,LANTERN);
            for(int x:new int[]{-3,3}){
                var b=a.facade(x,1,s*2,s>0?SOUTH:NORTH);
                ring(b,0,0,0,1,NIGHT);
                b.put(0,0,0,STRIPPED_OAK_LOG);
                b.put(0,0,1,GOLD);
            }
        }
        a.across(-3,3,0,3,HAY_BLOCK);
        a.across(-3,4,0,2,HAY_BLOCK);
        a.across(-2,5,0,2,HAY_BLOCK);
        for(int k:new int[]{-2,1}){
            a.across(k,3,-1,k+1,cloth);
            a.across(k,3,1,k+1,cloth);
            a.along(k,4,-1,1,cloth);
            a.post(k,5,0,5,cloth);
        }
    }

    static void tree(Stonework p,int x,int z,int season){
        Block leaf=switch(Math.floorMod(season,3)){
            case 0 -> CHERRY_LEAVES;
            case 1 -> FLOWERING_AZALEA_LEAVES;
            default -> OAK_LEAVES;
        };
        int top=7+Math.floorMod(season,3);
        p.box(x-2,0,z-2,x+2,0,z+2,GRASS_BLOCK);
        p.post(x,1,z,top-1,OAK_LOG);
        for(var f:FACES){
            var a=p.facade(x,top,z,f);
            a.rib(0,-4,0,0,-2,2,OAK_LOG);
            a.lamp(0,-3,2,1,false);
        }
        for(int u=-4;u<=4;u++)for(int v=-4;v<=4;v++){
            int k=Math.abs(u)+Math.abs(v);
            if(k>5 || k>3 && Math.floorMod(u*v+season,5)==1)continue;
            for(int j=k<4?-2:-1;j<=(k<3?2:k<5?1:0);j++){
                p.leaf(x+u,top+j,z+v,leaf);
            }
            if(k==3 && (u+season)%3==0)p.put(x+u,top-3,z+v,season%2==0?SHROOMLIGHT:NETHER_WART_BLOCK);
        }
    }

    private static void beds(Stonework p,int a,int v,int b){
        for(int x=a;x<=b;x++)for(int i=v-1;i<=v+1;i++){
            p.put(x,0,i,GRASS_BLOCK);
            p.put(x,1,i,switch(Math.floorMod(x+3*i,7)){
                case 0 -> WHITE_TULIP;
                case 1 -> FLOWERING_AZALEA;
                case 2 -> CORNFLOWER;
                case 3,4 -> ALLIUM;
                default -> AZALEA;
            });
        }
    }

    static void orchard(Stonework p,Block cloth){
        for(int t:SIDES){
            int x=7*t;
            tree(p,x,11,t+1);
            beds(p,x-3,15,x+3);
            p.across(x-4,1,17,x+4,SMOOTH_SANDSTONE_SLAB);
            p.put(4*t,1,8,BARREL);
            p.put(10*t,1,8,COMPOSTER);
        }
        p.across(-2,1,8,2,SPRUCE_PLANKS);
        p.put(0,2,8,LANTERN);
        p.put(-2,2,8,FLOWER_POT);
        p.put(2,2,8,MELON);
        for(int s:SIDES){
            p.post(3*s,1,8,6,TIMBER);
            p.along(s*3,6,8,13,TIMBER);
            p.post(3*s,1,13,6,SPRUCE_FENCE);
        }
        for(int x=-4;x<=4;x++){
            int y=8-Math.abs(x)/2;
            p.box(x,y-1,7,x,y,14,x%3==0?WOOL.white():cloth);
        }
    }

    static void grove(Stonework p){
        for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++){
            int u=Math.abs(x),v=Math.abs(z);
            int ring=Math.max(u,v);
            int k=u+v;
            Block b=ring>=16 || Math.min(u,v)<=2 || k<=10 || Math.abs(u-v)<2?
                PALE:k<=12?BOND:GRASS_BLOCK;
            p.put(x,0,24+z,b);
            if(b==GRASS_BLOCK){
                int mix=OathholdOrigin.hash(x,88,z);
                if(ring==15)p.leaf(x,1,24+z,FLOWERING_AZALEA_LEAVES);
                else if(mix<22)p.put(x,1,24+z,mix%2==0?ALLIUM:WHITE_TULIP);
            }
        }
        for(int i:SIDES)for(int j:SIDES)tree(p,10*i,24+10*j,3+i+2*j);
        for(int s:SIDES){
            for(int i=-2;i<=2;i++)
                p.stair(9*s,1,24+i,BIRCH_STAIRS,s<0?WEST:EAST);
            for(int j:SIDES){
                p.post(s*4,1,24+j*4,8,QUARTZ_PILLAR);
                p.put(s*4,7,24+j*4,GOLD);
                p.along(s*4,9,20,28,BOND);
            }
        }
        p.box(-5,9,19,5,9,29,BOND);
        needle(p,0,10,24,6,7,MINT,TEAL);
        p.lamp(0,8,24,3,false);
        base(p,0,1,24,2,2,1,LOW);
        base(p,0,2,24,1,1,0,BOND);
        p.post(0,3,24,4,GOLD);
        p.put(0,4,24,LIT);
        p.across(-2,0,33,2,BLUE);
    }
}
