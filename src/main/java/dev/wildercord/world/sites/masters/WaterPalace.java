package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** The ledge climb and book stay in the pool. In one school the fall
 * runs under a rose of ice. In the other a breaker hangs over a port. */
final class WaterPalace extends GreatCourt {
    private static final Block INDIGO=DYED_TERRACOTTA.blue();
    private static final Block RAIL=STRIPPED_MANGROVE_LOG;
    private static final Block GOLD=CUT_COPPER.waxed().unaffected();
    private static final Block BLUE=DARK_PRISMARINE;
    private static final Block TEAL=PRISMARINE_BRICKS;
    private static final Block PINK=STAINED_GLASS.orange();

    private WaterPalace(SchoolPlan.Drawing plan,boolean tide){
        super(plan,tide?
            new SchoolPlan.Stone(STONE,STONE_BRICKS,BLUE,TEAL,PRISMARINE_BRICK_STAIRS,GLOW,RAIL):
            new SchoolPlan.Stone(POLISHED_ANDESITE,QUARTZ_BRICKS,POLISHED_DIORITE,SMOOTH_STONE,QUARTZ_STAIRS,SEA_LANTERN,BLUE_ICE));
    }

    static void raise(SchoolPlan.Drawing plan,boolean tide){
        var palace=new WaterPalace(plan,tide);
        palace.court(tide?24:34,42,8);
        if(tide)palace.port();
        else palace.frost();
    }

    private void frost(){
        crag(0,42,32,22,11,SNOW_BLOCK);
        for(int s:SIDES){
            crag(s*44,6,20,35,13,SNOW_BLOCK);
            crag(s*39,-24,23,32,4,SNOW_BLOCK);
            crag(s*19,-40,11,19,-4,SNOW_BLOCK);
            plinth(s*40,4,20,19,1,5,QUARTZ_BRICKS);
            plinth(s*39,-21,14,7,0,4,QUARTZ_BRICKS);
            for(int j=0;j<8;j++){
                int x=(20+5*j)*s;
                int z=-42+grain(s,j,37)%17;
                int y=j==0?-5:1;
                crag(x,z,5,7,y,SNOW_BLOCK);
                frostPine(x,y,z,6+grain(j,s,86)%9);
                if(j%3==0)WinterChoir.crystal(p,x,-5,z-3,11+j,3);
            }
            for(int u=0;u<4;u++){
                int x=(14+u*9)*s;
                int h=22+u*7;
                int z=33-u*3;
                crag(x,z,11,15,13,SNOW_BLOCK);
                WinterChoir.crystal(p,x,0,z,h,4);
                for(int j=0;j<2;j++)WinterChoir.crystal(p,x-s*4,10,z-j*6,h-18+j*4,2);
            }
            for(int z=-30;z<30;z+=6){
                int x=s*8;
                if(z> -14 && z<12)continue;
                int h=Math.max(-6,land.height(x,z));
                p.post(x,h,z,h+3,POLISHED_DIORITE);
                p.put(x,h+4,z,SEA_LANTERN);
                p.put(x,h+5,z,BLUE_ICE);
            }
        }
        WinterChoir.build(p);
    }

    private void frostPine(int x,int y,int z,int h){
        p.post(x,y,z,y+h,SPRUCE_LOG);
        for(int k=h-2;k>=2;k-=3){
            int r=1+(h-k)/4;
            for(int u=-r;u<=r;u++)for(int v=-r;v<=r;v++){
                if(Math.abs(u)+Math.abs(v)>r+1)continue;
                p.leaf(x+u,y+k,z+v,SPRUCE_LEAVES);
                p.put(x+u,y+k+1,z+v,SNOW_BLOCK);
            }
        }
        p.put(x,y+h+1,z,SNOW_BLOCK);
    }

    private void port(){
        for(int s:SIDES){
            crag(s*43,10,21,34,10,TEAL);
            plinth(39*s,10,19,22,11,5,BLUE);
            // Pools are one block deep and bounded on every side. The
            // axial stair crosses between them on lacquered piers.
            for(int i=11;i<=57;i++)for(int z=-57;z<=-23;z++){
                int x=i*s;
                int edge=Math.min(Math.min(i-11,57-i),Math.min(z+57,-23-z));
                land.floor(x,-8,z,edge==0?BLUE:grain(i,81,z)<4?SEA_LANTERN:PRISMARINE);
                if(edge==0)p.post(x,-7,z,-6,TEAL);
                else p.put(x,-7,z,WATER);
            }
            for(int k=0;k<3;k++){
                int x=(22+k*13)*s;
                int z=-43;
                for(int u:SIDES)for(int v:SIDES)
                    p.box(x+4*u-1,-7,z+4*v-1,x+4*u+1,-1,z+4*v+1,RAIL);
                p.box(x-6,-2,z-6,x+6,-1,z+6,RAIL);
                p.frame(x-6,-1,z-6,x+6,z+6,GOLD);
                for(int a:SIDES){
                    p.post(x+a*5,0,z-4,6,RAIL);
                    p.post(x+a*5,0,z+4,6,RAIL);
                    p.along(x+a*5,5,z-5,z+5,BRASS);
                    p.lamp(x+a*5,4,z-5,2,false);
                    p.across(x-6,0,z+a*6,x+6,RAIL);
                }
                roof(p,x,6,z,7,6,5,INDIGO,RAIL,GOLD);
                if(k==2){
                    p.box(x+5*s,0,z-5,x+5*s,2,z+5,RAIL);
                    p.box(x-2,0,z-2,x+2,0,z+2,TEAL);
                    p.put(x,1,z,SEA_LANTERN);
                    p.put(x,2,z,PRISMARINE_SLAB);
                }
            }
            // Six rising treads to the covered jetty.
            for(int j=8;j<=16;j++){
                int x=s*j,h=-6+Math.min(5,j-8);
                for(int z=-46;z<=-40;z++){
                    p.post(x,-7,z,h,RAIL);
                    p.put(x,h,z,CHERRY_PLANKS);
                    if(j>8 && j<=13)p.stair(x,h,z,MANGROVE_STAIRS,s==1?EAST:WEST);
                    if(z==-46 || z==-40 && j>10)p.put(x,h+1,z,RAIL);
                }
            }
            pagoda(s*30,11,2,2);
            pagoda(s*48,11,12,3);
        }
        plinth(0,36,56,10,-2,4,TEAL);
        for(int s:SIDES)for(int i=0;i<4;i++){
            int x=(7+13*i)*s;
            pier(p,x,-2,45,4,13,BLUE,TEAL,GOLD);
            roof(p,x,14,45,6,6,5,INDIGO,RAIL,GOLD);
            if(i<3)arch(p,s*(13+13*i),-2,45,6,6,11,4,TEAL,BLUE,BRASS);
        }
        BreakingWave.curl(p);
        for(int s:SIDES){
            pagoda(s*35,11,-5,2);
            BreakingWave.koi(p,s);
            palaceWing(s);
            // Leave the variable grade alone. Both jetties branch at
            // the first stair where the height is fixed on any slope.
            for(int i=8;i<=12;i++){
                int x=s*i;
                for(int z=-39;z<=-34;z++){
                    int y=z<=-37?-6:z<=-35?-5:-4;
                    p.post(x,-7,z,y,RAIL);
                    p.post(x,y+1,z,y+5,AIR);
                    if(i==12 && z<=-36)p.put(x,y+1,z,RAIL);
                    if(i==8 && z<=-37)p.put(x,y+1,z,RAIL);
                }
            }
            for(int x=13;x<=14;x++)p.post(x*s,-4,-35,1,AIR);
        }
        shrine();
    }

    private void pagoda(int x,int y,int z,int tiers){
        p.box(x-8,y-1,z-7,x+8,y+1,z+7,STONE_BRICKS);
        for(int j=0;j<tiers;j++){
            int r=8-j;
            tier(p,x,y+13*j,z,r,r-1,9,3,5,BLUE,PINK,GOLD,INDIGO);
        }
        spike(p,x,y+tiers*13,z,0,13,0,2,RAIL,GOLD,GLOW);
    }

    private void palaceWing(int s){
        int x=s*19;
        pier(p,x,0,0,5,24,STONE_BRICKS,BLUE,TEAL);
        tier(p,x,22,0,6,7,9,3,6,RAIL,PINK,BRASS,INDIGO);
        tier(p,x,35,0,5,5,8,3,5,RAIL,PINK,BRASS,INDIGO);
        for(int d=0;d<3;d++){
            int u=s*(14+d*6);
            pier(p,u,-4,-13,2,18+d,BLUE,TEAL,GOLD);
            beacon(p,u,18+d,-13,RAIL,GLOW);
            p.lamp(u,16,-16,4,false);
            p.post(u,3,-16,10,RAIL);
        }
        roof(p,x,20,-13,10,6,6,INDIGO,RAIL,BRASS);
    }

    private void shrine(){
        for(int s:SIDES){
            int x=s*11;
            pier(p,x,0,-12,2,12,BLUE,TEAL,GOLD);
            p.box(x-1,8,-14,x+1,33,-11,RAIL);
            for(int j:new int[]{9,12,18,27,32}){
                p.frame(x-2,j,-15,x+2,-10,j==12?BRASS:RED);
                p.put(x,j,-16,GLOW);
            }
            p.box(x-2,21,-6,x+2,39,7,RAIL);
        }
        p.box(-16,21,-14,16,23,-10,RAIL);
        p.box(-17,30,-15,17,33,-10,RAIL);
        for(int j=0;j<3;j++){
            int y=32+j*9;
            int w=21-4*j;
            roof(p,0,y,-4,w,13-j*2,8-j,INDIGO,RAIL,GOLD);
            if(j!=2)tier(p,0,y+4,-4,w-7,6-j,7,4,5,RAIL,PINK,BRASS,INDIGO);
        }
        gable(p,0,32,-20,13,5,10,RAIL,INDIGO,GOLD);
        spike(p,0,55,-4,0,14,0,3,GOLD,AMBER,GLOW);
        p.box(-3,22,-16,3,31,-13,BRASS);
        p.panel(-3,31,-17,new Block[]{BRASS,AMBER,BLUE,GLOW},
            "1111111","1322231","1221121","1212211","1113221","1222111","1211221","1222221","1322231","1111111");
        for(int x:new int[]{-14,-7,7,14})p.lamp(x,21,-13,4,false);
    }
}
