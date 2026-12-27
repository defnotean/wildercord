package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

/** A full width Jacquard loom between the two weight towers. The
 * uprights straddle the stairs. A worker can reach either drum. */
final class PeacockMill {
    private PeacockMill(){}

    static void build(Stonework p){
        // Ground floor. A clear run down the middle to carry the bolts.
        p.box(-17,0,-15,17,0,9,BARK);
        for(int x=-7;x<=7;x++)for(int z=-15;z<=9;z++){
            int u=abs(x);
            p.put(x,0,z,u==6?BRASS:u==7?RED:u==abs(z%6)?MINT:u%3==1?TEAL:JADE);
        }
        p.box(-18,9,-16,18,9,9,RED);
        p.box(-18,10,-16,18,10,9,POST);
        p.box(-8,10,-6,8,10,3,JADE);
        p.frame(-8,10,-6,8,3,GOLD);
        p.put(0,10,0,SEA_LANTERN);

        for(int x=-16;x<=16;x+=8){
            goldPost(p,x,1,-14,9,CINNAMON);
            if(x!=0)goldPost(p,x,1,-3,9,CINNAMON);
        }
        for(int x:new int[]{-18,18}){
            var a=p.facade(x,0,-3,x>0?EAST:WEST);
            for(int j=-12;j<=12;j+=6)goldPost(a,j,1,0,9,CINNAMON);
            for(int j=-9;j<=9;j+=6){
                mould(a,j,1,0,3,4,4,BARK);
                mould(a,j,4,1,3,1,4,RED);
                a.lamp(j,8,0,2,false);
            }
            a.across(-12,8,1,12,BRASS);
        }
        for(int x:new int[]{-7,-3,3,7}){
            goldPost(p,x,1,9,9,QUARTZ_PILLAR);
            p.stair(x,1,10,QUARTZ_STAIRS,NORTH);
            p.corbel(x,8,10,QUARTZ_STAIRS,NORTH);
            p.put(x,7,10,SCARLET);
            p.put(x,6,10,GOLD);
        }
        p.across(-7,8,10,7,RED);
        p.across(-8,9,11,8,BRASS);
        p.across(-8,9,10,8,GOLD);
        for(int x:new int[]{-5,0,5}){
            int r=x==0?3:2;
            mould(p,x,4,9,r,1,3,WHITE);
            p.lamp(x,7,10,2,false);
        }
        for(int s:SIDES){
            // Customers try the small looms below the working gallery.
            for(int j:new int[]{-10,-2,3}){
                var a=p.facade(5*s,0,j,s>0?WEST:EAST);
                for(int i=-1;i<=1;i++){
                    a.put(i,1,0,LOOM);
                    a.stair(i,1,2,SPRUCE_STAIRS,SOUTH);
                }
                for(int t:SIDES)a.post(2*t,1,0,4,POST);
                a.across(-2,5,0,2,BRASS);
                a.put(0,4,0,LIT);
            }
            // Front counter clear at both sides of Vera.
            p.across(3*s-1,1,5,3*s+1,OAK);
            p.put(3*s,2,5,FLOWER_POT);
            p.put(s*4,1,-7,BARREL);
            p.put(s*4,2,-7,LANTERN);
            tower(p,15*s);
            flight(p,s*10,1,13,10,MANGROVE_STAIRS,RED,MANGROVE_FENCE);
            dye(p,12*s);
            orange(p,s*14,1,11);
            booth(p,s*16,16,SOUTH,s>0?TEAL:SCARLET,WOOL.blue(),WOOL.lightBlue(),WOOL.cyan(),WOOL.yellow(),TARTAN);
            basket(p,s*6,11,true);
            basket(p,s*7,12,false);
            for(int h:new int[]{1,11}){
                int x=s*15;
                p.box(x-1,h,-12,x+1,h+3,-10,BOOKSHELF);
                p.box(x-1,h,-9,x+1,h+1,-9,BARREL);
            }
        }
        // Each colour is carried by its own warp. The working shuttles
        // are three blocks apart and can be used from the blue rug.
        Block[] thread={WOOL.yellow(),WOOL.blue(),TARTAN};
        for(int i=-1;i<=1;i++){
            int x=i*3;
            p.box(x-1,11,-4,x+1,11,-2,SPRUCE_PLANKS);
            p.across(x-1,12,-3,x+1,thread[i+1]);
            p.put(x,12,-2,LOOM);
            p.put(x,13,-3,thread[i+1]);
        }
        for(int j:new int[]{-5,5}){
            p.post(j,11,-3,14,CINNAMON);
            p.put(j,14,-3,BRASS);
            p.put(j,15,-3,LANTERN);
        }
        head(p);
    }

    private static void dye(Stonework p,int cx){
        for(int s:SIDES){
            int x=cx+s*2;
            p.post(x,1,-16,17,CINNAMON);
            p.put(x,8,-16,GOLD);
        }
        for(int x=cx-2;x<=cx+2;x++){
            p.put(x,1,-15,CAULDRON);
            p.post(x,4,-15,7,x==cx?WOOL.purple():x<cx?TARTAN:TEAL);
            p.put(x,8,-15,OAK);
            p.put(x,11,-15,LOOM);
        }
    }

    private static void tower(Stonework p,int x){
        for(int u:new int[]{-3,3})for(int s:SIDES){
            p.post(x+u,11,1+s*3,34,CINNAMON);
            for(int h:new int[]{12,19,28,32})p.put(x+u,h,1+s*3,GOLD);
        }
        for(int y:new int[]{11,29,34})p.box(x-3,y,-2,x+3,y,4,RED);
        for(int h:new int[]{12,30}){
            for(var face:FACES){
                var a=p.facade(x,h,1,face);
                for(int k=-2;k<=2;k++)
                    a.post(k,0,3,h==12?16:3,(k&1)==0?SCARLET:h==12?WINE:FIREGLASS);
                if(h==12)banner(a,0,15,4,2,14,TEAL);
                else a.put(0,2,3,LIT);
            }
        }
        swept(p,x,35,1,5,SCARLET);
        for(int s:SIDES){
            p.across(x-4,29,1+s*4,x+4,SCARLET);
            p.along(x+s*4,29,-3,5,BRASS);
            for(int t:SIDES)p.lamp(x+s*4,28,1+4*t,2,false);
        }
        swept(p,x,10,7,4,SCARLET);
    }

    private static void head(Stonework p){
        // A hollow arch right through the weaving hall. The exposed
        // back is a second, quieter arcade with long lengths of cloth.
        for(int dz=0;dz<=3;dz++){
            mould(p,0,11,dz,12,16,12,dz==3?BRASS:BARK);
            mould(p,0,11,dz,13,16,13,dz==3?SCARLET:RED);
            mould(p,0,11,dz,14,16,14,dz==3?GOLD:WINE);
        }
        for(int k=-3;k<=3;k++){
            int x=k*5;
            p.post(x,11,-14,22,CINNAMON);
            p.put(x,19,-14,GOLD);
            if(k<3){
                p.across(x,22,-14,x+5,RED);
                p.across(x,21,-14,x+5,BRASS);
                for(int j=1;j<=4;j++){
                    int h=13+(k+j+4)%4;
                    p.post(x+j,h,-14,20,(j==1 || j==4)?WOOL.lightBlue():k%2==0?TEAL:BLUE);
                    p.put(x+j,h,-14,GOLD);
                }
                p.lamp(x+2,20,-13,3,false);
            }
        }
        for(int i=0;i<4;i++)p.box(-17,21+i,-17+i,17,21+i,-9-i,i==0?COPPER:SCARLET);
        for(int x:new int[]{-15,15}){
            p.rib(x,22,-14,x,30,0,RED);
            p.rib(x,21,-14,x,29,0,GOLD);
        }
    }
}
