package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.Boulevards.Livery;
import dev.wildercord.world.sites.oathhold.Frontage.Lot;

/** Open businesses, the singers' crossing, the parade arch, the
 * fountain gardens and the rank where arrivals wait for their coaches. */
final class Promenade {
    private Promenade(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    static void court(Stonework p,Lot h,Livery f){
        p.box(-8,1,-9,8,1,10,h.road()==GateRoad.WEST?SANDSTONE:PALE);
        p.frame(-8,1,-9,8,10,f.belt());
        for(int t:SIDES){
            for(int z:new int[]{-8,0,6,13}){
                int x=t*8;
                if(z>0){
                    p.post(x,2,z,8,f.post());
                    p.put(x,7,z,GOLD);
                    p.put(x,2,z,f.belt());
                }else{
                    p.post(x,2,z,5,SPRUCE_FENCE);
                    p.put(x,6,z,LANTERN);
                }
            }
            p.along(t*8,2,-8,5,f.rail());
            p.along(t*8,9,6,13,f.post());
        }
        p.box(-8,9,6,8,9,13,SPRUCE_PLANKS);
        for(int t:SIDES){
            p.lamp(6*t,8,7,2,false);
            p.post(3*t,2,13,8,f.post());
            p.put(3*t,7,13,BRASS);
            p.put(3*t,2,13,f.belt());
        }
        for(int i=0;i<5;i++){
            p.box(-9,9+i,5+i,9,9+i,5+i,f.roof());
            p.box(-9,9+i,14-i,9,9+i,14-i,f.roof());
            for(int s:SIDES)p.box(8*s,9,5+i,8*s,9+i,14-i,f.post());
            p.across(-8,9+i,6+i,8,f.roof());
            p.across(-8,9+i,13-i,8,f.roof());
        }
        p.box(-9,14,9,9,14,10,f.seam());
        for(int x:new int[]{-8,8})mast(p,x,14,10,3,false);
        p.across(-8,2,-9,-2,f.rail());
        p.across(2,2,-9,8,f.rail());
        for(int x:new int[]{-4,-3})p.stair(x,2,5,SPRUCE_STAIRS,SOUTH);
        p.across(-5,2,4,-3,SPRUCE_PLANKS);
        p.put(-5,3,4,LANTERN);
        p.put(-4,3,4,CAKE);
        switch(h.road()){
            case SOUTH -> {
                // A covered tea table beside the glassblower.
                tree(p,-5,0,true,false);
                for(int x:new int[]{-6,-3}){
                    p.put(x,2,-4,STRIPPED_SPRUCE_LOG);
                    p.put(x,3,-4,x==-6?POTTED_PINK_TULIP:CAKE);
                    p.stair(x,2,-3,SPRUCE_STAIRS,SOUTH);
                }
                p.box(2,2,-8,7,2,-5,SPRUCE_PLANKS);
                p.put(6,3,-6,SMOKER);
                p.put(3,3,-7,POTTED_FERN);
                p.put(5,3,-6,CAKE);
            }
            case NORTH -> {
                tree(p,-5,1,true,false);
                p.box(2,2,-8,7,4,-8,BOOKSHELF);
                for(int x:new int[]{2,6}){
                    p.put(x,2,-5,LECTERN);
                    p.put(x+1,2,-5,OAK);
                    p.put(x+1,3,-5,LANTERN);
                }
                p.box(-7,1,-8,-6,1,-2,MOSS_BLOCK);
                for(int j=-8;j<=-2;j++)p.put(-6,2,j,j%2==0?ALLIUM:CORNFLOWER);
            }
            case WEST ->{
                // Backstops face away from the public road.
                p.box(-7,2,-8,-2,5,-8,HAY_BLOCK);
                p.box(2,2,-8,7,5,-8,HAY_BLOCK);
                for(int s:SIDES){
                    p.put(5*s,3,-7,TARGET);
                    p.put(5*s,4,-7,TARGET);
                    p.across(4*s-1,1,-2,4*s+1,DYED_TERRACOTTA.red());
                }
                p.put(-7,2,0,FLETCHING_TABLE);
                p.put(-7,2,-1,BARREL);
            }
            case EAST ->{
                for(int t:SIDES){
                    p.along(-4+t*2,3,-6,1,SPRUCE_PLANKS);
                    p.along(-4+t,2,-6,1,OAK_PLANKS);
                    p.put(-4+t,3,2,SPRUCE_PLANKS);
                    p.put(-4+t,3,-7,SPRUCE_PLANKS);
                }
                p.along(-4,2,-7,2,SPRUCE_PLANKS);
                p.post(-4,3,-3,11,OAK);
                p.across(-6,10,-3,-2,OAK);
                p.box(-6,6,-3,-2,9,-3,WOOL.white());
                p.across(-6,7,-3,-2,WOOL.blue());
                p.box(2,2,-8,6,2,-6,BARREL);
                p.put(3,3,-7,BARREL);
                p.put(4,3,-6,LANTERN);
            }
        }
    }

    private static void tree(Stonework p,int x,int z,boolean pink,boolean tall){
        Block bark=pink?CHERRY_LOG:OAK_LOG;
        Block leaf=pink?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES;
        p.box(x-1,1,z-1,x+1,1,z+1,MOSS_BLOCK);
        p.frame(x-2,2,z-2,x+2,z+2,SMOOTH_SANDSTONE_SLAB);
        p.put(x-1,2,z+1,PINK_TULIP);
        p.put(x+1,2,z-1,ALLIUM);
        int y=tall?12:8;
        p.post(x,2,z,y,bark);
        for(var d:FACES){
            var a=p.facade(x,y,z,d);
            int reach=tall?4:2;
            a.rib(0,-4,0,0,-1,reach,bark);
            a.lamp(0,-3,reach-1,1,false);
            int width=tall?3:2;
            for(int u=-width;u<=width;u++)for(int v=-width;v<=width;v++){
                int k=Math.abs(u)+Math.abs(v);
                if(k>width+1)continue;
                for(int i=-1;i<=(k>=width?0:2);i++)a.leaf(u,i,reach+v,
                    k==width+1 && u%2==0 && !pink?AZALEA_LEAVES:leaf);
            }
        }
        for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
            int r=Math.abs(i)+Math.abs(j);
            if(r>4)continue;
            p.leaf(x+i,y+2,z+j,leaf);
            if(r<4)p.leaf(x+i,y+3,z+j,leaf);
        }
    }

    private static void fountain(Stonework a,Livery f){
        // A continuous rim around the upper and lower catchments.
        for(int u=-6;u<=6;u++)for(int v=-6;v<=6;v++){
            int k=Math.max(Math.abs(u),Math.abs(v)),m=Math.abs(u)+Math.abs(v);
            if(m>8 || k>6)continue;
            a.put(u,1,v,k==6 || m==8?f.seam():PALE);
            if(k==6 || m>=8)continue;
            if(k==5 || m==7){
                a.put(u,2,v,SMOOTH_QUARTZ);
                a.put(u,3,v,QUARTZ_SLAB);
            }else a.put(u,2,v,WATER);
        }
        base(a,0,2,0,2,2,1,f.belt());
        a.box(-1,3,-1,1,5,1,f.post());
        a.post(0,3,0,9,QUARTZ_PILLAR);
        for(int t:SIDES){
            a.put(2*t,3,0,SEA_LANTERN);
            a.put(0,3,t*2,SEA_LANTERN);
            a.put(t,5,0,GOLD);
            a.put(0,5,t,GOLD);
        }
        base(a,0,6,0,2,2,1,BOND);
        for(var dir:FACES){
            var p=a.facade(0,0,0,dir);
            p.across(-1,7,2,1,BOND);
            p.put(0,7,2,WATER);
            p.put(1,7,1,WATER);
            p.put(0,7,1,WATER);
            p.post(0,3,3,7,WATER);
            p.put(0,8,1,GOLD);
            p.put(0,9,1,QUARTZ_SLAB);
        }
        a.put(0,10,0,SEA_LANTERN);
        a.put(0,11,0,END_ROD);
    }

    static void square(Stonework p,GateRoad r,Livery f,boolean inner){
        for(int k:SIDES){
            var a=p.facade(k*29,0,0,k<0?EAST:WEST);
            if(inner){
                fountain(a,f);
                if(r==GateRoad.NORTH){
                    for(int hand:SIDES)PaperPavilions.pruned(a,hand);
                }else{
                    tree(a,-9,-7,r!=GateRoad.WEST,true);
                    tree(a,9,-7,r==GateRoad.SOUTH,true);
                }
                for(int t:SIDES){
                    a.across(7*t-1,2,8,7*t+1,SPRUCE_PLANKS);
                    a.across(7*t-1,3,8,7*t+1,t<0?MOSS_CARPET:CARPET.blue());
                    a.put(7*t,2,10,OAK);
                    a.put(7*t,3,10,LANTERN);
                }
                a.box(-3,1,9,3,1,14,f.belt());
                a.frame(-3,1,9,3,14,f.seam());
                for(int t:SIDES){
                    a.post(t*3,2,10,8,f.post());
                    a.put(t*3,7,10,GOLD);
                }
                a.box(-4,9,9,4,9,14,f.roof());
                a.box(-3,10,10,3,10,13,f.seam());
                a.box(-2,11,11,2,11,12,f.roof());
                for(int t:SIDES)a.lamp(2*t,8,13,3,false);
                if(k<0){
                    a.across(-1,2,11,1,NOTE_BLOCK);
                    a.put(0,3,11,JUKEBOX);
                    a.put(1,3,11,LANTERN);
                }
            }else{
                tree(a,-7,-8,true,false);
                tree(a,7,-8,false,false);
                a.box(-6,1,-4,6,1,4,BOND);
                a.frame(-6,1,-4,6,4,f.seam());
                a.box(-4,2,-3,4,2,3,f.belt());
                a.box(-3,3,-3,3,3,3,SPRUCE_PLANKS);
                for(int x=-2;x<=2;x++){
                    a.stair(x,2,4,f.stair(),NORTH);
                    a.stair(x,3,3,SPRUCE_STAIRS,NORTH);
                }
                a.across(-3,4,-3,3,NOTE_BLOCK);
                a.put(0,5,-3,JUKEBOX);
                for(int t:SIDES){
                    a.post(t*3,4,-2,9,OAK);
                    a.post(t*3,4,2,9,OAK);
                    a.along(t*3,10,-3,3,OAK);
                    a.lamp(t*3,9,0,2,false);
                }
                for(int x=-4;x<=4;x++){
                    int y=12-Math.abs(x)/2;
                    a.box(x,y-1,-4,x,y,4,x%2==0?f.drape():WOOL.white());
                }
            }
        }
        if(!inner)arch(p,f);
    }

    private static void arch(Stonework p,Livery f){
        for(int s:SIDES){
            int x=s*12;
            p.box(x-2,2,-3,x+2,16,3,f.post());
            p.box(x-3,2,-4,x+3,4,4,LOW);
            p.box(x-3,5,-4,x+3,5,4,f.belt());
            p.box(x-3,14,-4,x+3,14,4,f.belt());
            p.box(x-3,15,-4,x+3,15,4,f.seam());
            p.box(x-3,16,-4,x+3,16,4,WHITE);
            for(int t:SIDES){
                var a=p.facade(x,0,t*3,t<0?NORTH:SOUTH);
                for(int u:SIDES){
                    a.post(u*2,6,1,13,QUARTZ_PILLAR);
                    a.put(u*2,13,1,GOLD);
                    a.corbel(u*2,11,2,f.stair(),NORTH);
                    a.lamp(u*2,10,2,2,false);
                }
                banner(a,0,13,1,1,7,f.drape());
            }
            p.box(x-2,17,-3,x+2,23,3,f.wall());
            p.box(x-1,18,-3,x+1,21,3,AIR);
            p.lamp(x,21,0,2,false);
            needle(p,x,24,0,4,9,f.roof(),f.seam());
        }
        for(int x=-10;x<=10;x++){
            int y=10+profile(x,10,7);
            int low=10+profile(Math.abs(x)+1,10,7);
            p.box(x,low,-2,x,22,2,f.wall());
            for(int t:SIDES){
                p.post(x,low,t*3,y,f.belt());
                p.post(x,low+1,t*4,y+1,GOLD);
                p.put(x,22,t*3,f.seam());
                p.put(x,21,t*3,f.post());
                if(x%3==0)p.put(x,23,t*3,CHISELED_QUARTZ_BLOCK);
            }
        }
        for(int k:SIDES){
            var a=p.facade(0,0,3*k,k>0?SOUTH:NORTH);
            a.box(-3,19,-1,3,24,0,f.wall());
            wheel(a,0,22,0,3,8,f.drape()==WOOL.red());
        }
        p.box(-2,23,-1,2,25,1,f.roof());
        mast(p,0,26,0,4,false);
        panier(p,0,16,0,5);
    }

    static void landing(Stonework p,GateRoad r,Livery f){
        for(int s:SIDES){
            var a=p.facade(s*24,0,0,s<0?EAST:WEST);
            for(int t:SIDES){
                tree(a,t*9,-13,r==GateRoad.NORTH,false);
                a.along(t*5,3,-7,5,OAK);
                a.along(t*4,3,-7,5,SPRUCE_PLANKS);
                a.along(t*3,3,-7,5,SPRUCE_PLANKS);
                for(int v:new int[]{-5,3}){
                    a.across(-5,3,v,5,DARK_OAK_LOG);
                    a.post(t*4,4,v,8,OAK);
                    a.put(t*4,8,v,GOLD);
                    var b=a.facade(t*6,3,v,t<0?WEST:EAST);
                    ring(b,0,0,0,2,NIGHT);
                    b.across(-1,0,0,1,SPRUCE_PLANKS);
                    b.post(0,-1,0,1,SPRUCE_PLANKS);
                    b.put(0,0,1,GOLD);
                }
                a.along(t*4,4,-7,5,STRIPPED_OAK_LOG);
                a.along(t*3,4,5,11,OAK);
                a.post(t*4,5,5,6,OAK);
                a.put(t*4,7,5,LANTERN);
                a.across(8*t-1,2,6,8*t+1,BARREL);
                a.put(t*8,3,6,BARREL);
            }
            a.box(-2,3,-7,2,3,5,SPRUCE_PLANKS);
            a.box(-3,4,-7,3,4,-6,BARREL);
            a.across(-3,4,4,3,STRIPPED_OAK_LOG);
            for(int x=-5;x<=5;x++){
                int y=10-Math.abs(x)/2;
                for(int v=-7;v<=5;v++)
                    a.post(x,y-1,v,y,v%3==0?WOOL.white():f.drape());
            }
            a.lamp(0,8,2,2,false);
        }
    }

    static void sea(Stonework p){
        // The maker at the southern Swan cart stands at street level.
        // The edge of the boulevard runs through the back of this stall.
        p.put(-44,1,-6,AIR);
        p.put(-44,0,-6,PALE);
        for(int s:SIDES){
            for(int u:new int[]{15,38})tree(p,s*u,-1,false,false);
            for(int i=22;i<=29;i++){
                p.along(s*i,2,-1,1,BARREL);
                p.put(s*i,3,0,i%3==0?LANTERN:PACKED_ICE);
            }
        }
    }
}
