package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Roof;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Roofwork.*;

/** Blue shingle, sailcloth, the high watch and a clinker-built cabin
 * over a map room. Every sight line has a different silhouette. */
final class PilotRoof {
    private PilotRoof(){}
    private static final Block WAVES=WARPED_PLANKS,DEEP=DARK_PRISMARINE;
    static void draw(Stonework p,Roof roof,int d){
        switch(roof){
            case GABLE -> loft(p,d);
            case BOW -> sail(p,d);
            case CROSS -> crowsNest(p,d);
            case STEPPED -> cabin(p,d);
        }
        for(int x=-6;x<=-3;x++){
            p.put(x,1,1-d,x%2==0?BARREL:WAVES);
            p.put(x,2,1-d,x==-6?LANTERN:x==-3?PRISMARINE_BRICKS:x==-5?LINEN:OAK_PLANKS);
        }
        p.put(5,1,2,BARREL);
        p.put(5,2,2,POTTED_CACTUS);
        p.put(6,1,2,CRAFTING_TABLE);
        p.put(6,2,2,POTTED_BAMBOO);
    }

    private static void loft(Stonework p,int d){
        for(int u=-8;u<=8;u++){
            int y=6+8-Math.abs(u);
            for(int s:SIDES){
                int z=s*d;
                p.post(u,5,z,y,Math.abs(u)%4==0?BEAM:CALCITE);
                p.post(u,y-2,z+s,y,BEAM);
                p.put(u,y+1,z+s,WAVES);
            }
            p.box(u,y-2,-d,u,y-1,d,DEEP);
            for(int z=-d;z<=d;z++){
                p.stair(u,y,z,DARK_PRISMARINE_STAIRS,u<0?EAST:WEST);
                if(z%4==0)p.put(u,y,z,SKY);
            }
        }
        for(int s:SIDES){
            int z=s*d;
            var a=p.facade(0,0,z,s>0?SOUTH:NORTH);
            for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++)if(x*x+y*y<=10)
                a.put(x,8+y,0,x==0||y==0?MINT:WATERGLASS);
            ring(a,0,8,1,3,BRASS);
            a.put(0,8,0,LIT);
            a.across(-4,5,1,4,BEAM);
            a.post(0,12,1,15,WOOD);
            a.put(0,15,1,GOLD);
            for(int x:new int[]{-4,4}){
                a.put(x,6,1,WOOD);
                a.lamp(x,4,1,1,false);
            }
        }
        p.along(0,14,-d,d,DEEP);
        p.along(0,15,-d,d,WAVES);
        mast(p,0,16,0,5,true);
        p.box(2,1,d-1,6,1,d-1,BEAM);
        p.put(2,2,d-1,LANTERN);
        p.put(3,2,d-1,CARTOGRAPHY_TABLE);
        p.put(4,2,d-1,BOOKSHELF);
    }

    /** A curved belly in two axes. The exposed seam bends behind the
     * yard at each end and the bottom is picked up by the sheets. */
    private static void cloth(Stonework p,int r,int top,int fall){
        p.across(-r-1,top,2,r+1,WOOD);
        for(int s:SIDES){
            p.put((r+1)*s,top,2,GOLD);
            p.rib((r+1)*s,top,2,0,top+4,2,IRON_BARS);
            p.rib(r*s,top-1,2,r*s,top-fall,2,OAK_FENCE);
        }
        for(int u=-r;u<=r;u++){
            int end=fall-(r-Math.abs(u))*2/r;
            int prev=2;
            for(int k=1;k<=end;k++){
                double bend=Math.sin(k*Math.PI/end)*(1.-.7*Math.abs(u)/r);
                int z=2+(int)Math.round(2*bend);
                p.along(u,top-k,Math.min(z,prev),Math.max(z,prev),
                    k==end?WOOL.lightGray():Math.abs(u)==r?BRASS:Math.abs(u)%3==1?BONE_BLOCK:LINEN);
                prev=z;
            }
        }
    }

    private static void sail(Stonework p,int d){
        p.post(0,1,2,23,BEAM);
        p.post(0,1,2,3,WOOD);
        p.put(0,4,2,GOLD);
        cloth(p,6,12,7);
        cloth(p,4,19,6);
        mast(p,0,21,2,3,true);
        for(int s:SIDES){
            p.rib(7*s,2,d,6*s,5,2,IRON_BARS);
            p.rib(7*s,2,-d,0,17,2,DARK_OAK_FENCE);
            p.put(7*s,3,d,GOLD);
            p.post(6*s,1,3,4,WOOD);
            p.put(6*s,5,3,GOLD);
            p.put(6*s,6,3,LANTERN);
            p.box(2*s-1,1,d-1,2*s+1,1,d-1,LINEN);
            p.put(2*s,2,d-1,WOOL.lightGray());
        }
    }

    private static void crowsNest(Stonework p,int d){
        int x=-1,z=3;
        p.post(x,1,z,22,WOOD);
        for(int s:SIDES){
            p.rib(x,10,z,x+2*s,14,z,BEAM);
            p.rib(x,10,z,x,14,z+2*s,BEAM);
            p.rib(x+3*s,2,z,x,8,z,BEAM);
            p.post(x+3*s,1,z,2,GOLD);
            p.rib(s*6,2,d,x,12,z,IRON_BARS);
            p.across(-6,9,z,5,BEAM);
            p.lamp(x+4*s,8,z,3,false);
            p.rib(x+5*s,9,z,x,12,z,IRON_BARS);
        }
        base(p,x,14,z,3,2,1,BEAM);
        p.frame(x-3,15,z-2,x+3,z+2,DARK_OAK_FENCE);
        p.frame(x-3,16,z-2,x+3,z+2,WAVES);
        for(int s:SIDES)for(int t:SIDES){
            p.post(x+3*s,14,z+2*t,16,WOOD);
            p.put(x+3*s,17,z+2*t,LANTERN);
        }
        p.across(x-2,17,z,x+2,GOLD);
        p.across(x+1,18,z,x+3,BRASS);
        p.put(x+4,18,z,AZURE);
        mast(p,x,21,z,3,true);
    }

    private static void cabin(Stonework p,int d){
        p.box(-8,5,-d-1,8,5,d+1,DEEP);
        p.frame(-8,6,-d-1,8,d+1,DARK_OAK_FENCE);
        p.frame(-6,6,-d+1,6,d-1,WOOD);
        for(int y=7;y<=10;y++){
            p.frame(-6,y,-d+1,6,d-1,y==10?BEAM:WATERGLASS);
            for(int s:SIDES){
                for(int x=-6;x<=6;x+=3)p.put(x,y,s*(d-1),y==9?BRASS:WOOD);
                p.put(6*s,y,0,WOOD);
            }
        }
        for(int i=0;i<=4;i++){
            int w=7-i,l=d-Math.min(3,i);
            p.box(-w,i+11,-l,w,i+11,l,i%2==1?WAVES:DEEP);
            p.put(0,11+i,l,BRASS);
            p.put(0,11+i,-l,BRASS);
        }
        for(int s:SIDES){
            p.post(s*5,6,0,10,WOOD);
            p.lamp(s*4,9,0,1,false);
            p.across(-7,10,s*d,7,BEAM);
            p.post(s*7,5,s*d,12,WOOD);
            p.put(s*7,13,s*d,LANTERN);
        }
        p.across(-6,10,0,6,BEAM);
        p.box(-1,5,-2,2,5,0,AIR);
        p.box(1,1,d-1,6,1,d-1,WAVES);
        p.put(3,2,d-1,CARTOGRAPHY_TABLE);
        p.put(4,2,d-1,POTTED_BLUE_ORCHID);
        p.put(1,2,d-1,LANTERN);
        mast(p,0,16,0,6,true);
    }
}
