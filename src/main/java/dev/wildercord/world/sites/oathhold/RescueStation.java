package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.WindStreet.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** White limestone, sailor's red brick and a striped double belfry.
 * The boat hangs in the dry bay. The control stands beside the arch.
 * Anyone coming through the lane can see it from below. */
final class RescueStation {
    private RescueStation(){}
    private static final Block STRIPE=DYED_TERRACOTTA.red(),TILE=BRICKS;
    static void build(Stonework p){
        foot(p,true);
        for(int y=1;y<=15;y++){
            boolean stripe=y==3 || y==7 || y==11;
            Block stone=y==1?MID:y==8 || y==14?WHITE:stripe?TILE:BOND;
            p.frame(-25,y,-7,25,6,stone);
            if(y<8)for(int v:new int[]{-7,6})p.across(-3,y,v,3,AIR);
        }
        for(int x:new int[]{-25,-6,5,25}){
            for(int dz=-1;dz<=0;dz++){
                int z=dz==0?6:-7;
                for(int y=2;y<=14;y++)p.put(x,y,z,y%4==3?STRIPE:WHITE);
            }
        }
        for(int u:new int[]{-21,-15,-9,-1,8,14,20}){
            for(int h:new int[]{2,10})if(h!=2 || abs(u)>3){
                lancet(p,u,h,-7,2,3,1,PEARL,WATERGLASS);
                mould(p,u,h,-8,2,3,1,TILE);
            }
        }
        for(int side:SIDES){
            var end=p.facade(25*side,0,-1,side>0?EAST:WEST);
            for(int y:new int[]{2,10}){
                for(int x:new int[]{-3,3}){
                    lancet(end,x,y,0,2,3,2,PEARL,HONEY);
                    mould(end,x,y,1,2,3,2,STRIPE);
                    end.across(x-1,y-1,1,x+1,STRIPPED_OAK_WOOD);
                    end.put(x,y,1,POTTED_BLUE_ORCHID);
                    end.put(x-1,y,1,POTTED_POPPY);
                    end.put(x+1,y,1,POTTED_AZURE_BLUET);
                }
            }
        }
        inside(p,true);
        for(int x:new int[]{6,12,18,24}){
            p.post(x,1,6,7,WHITE);
            p.put(x,3,6,STRIPE);
        }
        for(int x:new int[]{2,9,15,21}){
            lancet(p,x,10,6,2,3,1,WATERGLASS,PEARL);
            mould(p,x,10,7,2,3,1,STRIPE);
            p.across(x-1,9,7,x+1,COPPER_ROSE);
            for(int u=-1;u<=1;u++){
                p.leaf(x+u,10,7,AZALEA_LEAVES);
                if(u==0)p.put(x+u,11,7,POPPY);
            }
        }
        for(int x:new int[]{9,15,21}){
            if(x==15){
                p.box(x-1,1,6,x+1,5,6,AIR);
                mould(p,x,1,7,2,4,2,STRIPE);
                for(int s:SIDES)p.post(x+s*2,1,6,5,POST);
            }else{
                lancet(p,x,2,6,2,3,2,PEARL,HONEY);
                mould(p,x,2,7,2,3,2,TILE);
                p.across(x-1,1,7,x+1,STRIPPED_SPRUCE_WOOD);
                for(int i=-1;i<=1;i++)p.put(x+i,2,7,i==0?POTTED_RED_TULIP:POTTED_FERN);
            }
        }
        p.box(-5,8,-7,4,8,6,INK);
        p.box(-8,8,-6,-6,8,5,SPRUCE_PLANKS);
        p.along(-8,9,-6,5,DARK_OAK_FENCE);
        for(int z:new int[]{-5,4}){
            p.rib(-6,5,z,-8,7,z,POST);
            p.put(-8,10,z,LANTERN);
        }
        p.across(-4,9,-4,3,SPRUCE_PLANKS);
        for(int u=-3;u<=3;u+=3){
            p.put(u,10,-4,u==0?LANTERN:FLOWER_POT);
            p.stair(u,9,-2,DARK_OAK_STAIRS,SOUTH);
        }
        p.across(-25,15,7,25,BOND);
        p.across(-25,15,-8,25,BOND);
        for(int x=-25;x<=25;x+=2){
            p.put(x,14,7,WHITE);
            p.put(x,14,-8,WHITE);
        }
        for(int s:SIDES){
            p.post(s*4,1,6,7,QUARTZ_PILLAR);
            p.put(s*4,5,7,BRASS);
            p.put(s*4,4,7,POST);
            p.put(s*4,4,8,BRASS);
            p.put(s*4,5,8,LANTERN);
        }
        mould(p,0,1,7,4,4,3,STRIPE);
        p.put(0,8,7,LIT);
        canopy(p);
        bay(p);
        roof(p);
        belfry(p);
        curb(p,9,WHITE);
        curb(p,-21,BRICKS);
    }

    private static void canopy(Stonework p){
        for(int u=18;u<=25;u++){
            for(int z=7;z<=10;z++){
                int y=z<=8?7:6;
                p.put(u,y,z,u%2==0?WOOL.red():WOOL.white());
                if(z==8 || z==10)p.put(u,y-1,z,u%2==0?WOOL.red():WOOL.white());
            }
            if(u==18 || u==25){
                p.post(u,1,9,5,POST);
                p.put(u,4,9,BRASS);
            }else{
                p.put(u,1,9,u==23?BARREL:PINE);
                if(u==19)p.put(u,2,9,LANTERN);
            }
        }
        p.put(24,2,9,POTTED_WHITE_TULIP);
    }

    private static void bay(Stonework p){
        // There is light through the back of the boat and an open
        // ground-floor exit into the cross passage on the right.
        for(int u=-7;u<=7;u++){
            int top=9+profile(u,8,4);
            p.post(-16+u,1,6,top-1,AIR);
            p.post(-16+u,top,6,14,WHITE);
        }
        mould(p,-16,1,7,8,8,4,STRIPE);
        for(int u=-7;u<=7;u++){
            int y=9+profile(u,8,4);
            p.put(-16+u,y,7,u%2==0?BOND:BRICKS);
            p.put(-16+u,y-1,6,POST);
            p.put(-16+u,y-2,5,PINE);
            p.put(-16+u,y-1,5,POST);
        }
        p.put(-16,13,7,CHISELED_QUARTZ_BLOCK);
        for(int s:SIDES){
            p.post(-16+s*8,1,6,9,POST);
            p.box(-16+s*8,1,7,-16+s*8,2,7,LOW);
            p.put(-16+s*8,7,7,STRIPE);
            p.put(-16+s*8,10,8,BRASS);
            p.put(-16+s*8,10,7,WHITE);
            p.lamp(-16+s*8,9,8,2,false);
        }
        for(int x:new int[]{-21,-16,-11}){
            p.along(x,14,-6,6,INK);
            p.rib(x,14,-1,x,16,-4,POST);
            p.rib(x,14,0,x,16,3,POST);
            p.put(x,14,-3,LIT);
        }
        p.across(-21,12,3,-11,INK);
        p.across(-21,12,2,-11,POST);
        for(int x:new int[]{-21,-11}){
            p.post(x,12,3,14,PINE);
            p.put(x,12,3,BRASS);
        }
        p.put(-16,12,3,SEA_LANTERN);
        p.put(-8,1,6,COPPER);
        p.put(-8,2,6,LODESTONE);
        p.put(-8,2,7,LODESTONE);
        for(int z:new int[]{-5,-1,3}){
            p.post(-24,1,z,2,BARREL);
            p.put(-24,3,z,LANTERN);
            p.box(-6,1,z,-6,2,z,STRIPPED_SPRUCE_LOG);
        }
        p.box(-22,1,-6,-9,1,-6,SPRUCE_PLANKS);
        p.box(-21,2,-6,-18,2,-6,BARREL);
        p.box(-13,2,-6,-10,2,-6,HAY_BLOCK);
        p.put(-16,2,-6,LANTERN);
        p.put(-10,1,-4,CRAFTING_TABLE);
        p.put(-10,2,-4,POTTED_FERN);
        p.put(-21,1,-4,SMITHING_TABLE);
        for(int s:SIDES){
            for(int z=0;z<=5;z++)p.put(-16+s*6,0,z,z%3==0?BRASS:POST);
        }
    }


    private static void roof(Stonework p){
        p.box(-25,15,-7,25,15,6,SPRUCE_PLANKS);
        for(int u=-26;u<=26;u++){
            boolean edge=abs(u)==26;
            for(int z=-9;z<=8;z++){
                boolean side=z>=0;
                int fromEdge=side?8-z:z+9;
                int y=16+(fromEdge*3)/4;
                if(abs(u)==25)p.post(u,16,z,y,WHITE);
                if(abs(u)==26)p.put(u,y-1,z,STRIPE);
                p.put(u,y-1,z,edge?STRIPE:TILE);
                if(edge || fromEdge==8 || fromEdge%4==0)p.put(u,y,z,edge?STRIPE:TILE);
                else p.stair(u,y,z,BRICK_STAIRS,side?NORTH:SOUTH);
            }
            if(u%3==0 || edge){
                p.put(u,22,-1,STRIPE);
                p.put(u,22,0,STRIPE);
                p.put(u,23,0,BRICK_SLAB);
            }
        }
        for(int u:new int[]{-24,-16,-10,-2,7,15,22}){
            p.put(u,15,0,LIT);
            if(u>=0)p.lamp(u,14,0,2,false);
        }
        for(int u:new int[]{4,20}){
            p.box(u-1,18,-4,u+1,24,-2,TILE);
            p.box(u-1,24,-4,u+1,24,-2,WHITE);
            p.put(u,24,-3,IRON_BARS);
            p.put(u,25,-3,TILE);
        }
    }

    private static void belfry(Stonework root){
        var p=root.facade(-19,0,1,SOUTH);
        p.box(-5,16,-5,5,22,5,BOND);
        p.box(-5,22,-5,5,22,5,WHITE);
        for(int y=17;y<=21;y++)if(y%3==0)p.frame(-5,y,-5,5,5,STRIPE);
        p.box(-6,30,-6,6,30,6,BOND);
        for(var face:FACES){
            var a=p.facade(0,0,0,face);
            a.across(-5,22,6,5,BOND);
            a.across(-5,21,6,5,BRICKS);
            for(int u=-5;u<=5;u++){
                if(u%2==0)a.put(u,29,6,WHITE);
                if(abs(u)>=4){
                    for(int y=16;y<=29;y++){
                        for(int z=4;z<=5;z++)
                            a.put(u,y,z,y%4<2 && y!=22?STRIPE:WHITE);
                    }
                }else{
                    int y=27+profile(u,4,2);
                    a.post(u,y,5,29,BOND);
                    a.put(u,y,5,u%2==0?BRICKS:WHITE);
                    a.put(u,y,4,POST);
                    if(y==29)a.put(u,y-1,4,POST);
                }
            }
            a.across(-5,23,5,5,BOND);
            a.put(0,22,6,LIT);
            a.put(-4,20,6,BOND);
            a.put(4,20,6,BOND);
        }
        p.box(-4,31,-4,4,31,4,STRIPE);
        for(int r=6;r>0;r--){
            int y=31+(6-r)/2;
            p.box(-r,y,-r,r,y,r,TILE);
            for(var face:FACES){
                var a=p.facade(0,0,0,face);
                for(int i=1-r;i<r;i++)a.stair(i,y,r,BRICK_STAIRS,NORTH);
                a.put(r,y,r,STRIPE);
            }
        }
        p.post(0,33,0,35,TEAL);
        p.put(0,36,0,GOLD);
        p.put(0,37,0,LIGHTNING_ROD.waxed().unaffected());
        p.across(-5,29,0,5,POST);
        p.along(0,28,-4,4,POST);
        p.put(0,28,0,SEA_LANTERN);
        for(int s:SIDES){
            p.put(4*s,24,4*s,LIT);
            p.rib(5*s,26,0,2*s,29,0,PINE);
        }
    }
}
