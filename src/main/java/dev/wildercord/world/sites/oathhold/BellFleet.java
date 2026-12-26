package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Six working craft. Positive local X always leads ashore. The crew
 * space between the gangway and the mast stays clear on every hull. */
final class BellFleet {
    private BellFleet(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG, RIB=STRIPPED_SPRUCE_LOG;
    static final CivicPlan PLAN=new CivicPlan(BellFleet::build);

    static void place(OathholdCanvas c){
        PLAN.place(c);
        for(var boat:CanalCrew.values()){
            c.lecternBook(4*boat.side,1,boat.z+boat.side*2,
                boat.side>0?EAST:WEST,boat.name,"Canal Log",boat.log);
        }
    }

    private static void build(Stonework p){
        for(var boat:CanalCrew.values()){
            var a=p.facade(boat.side*5,0,boat.z,boat.side>0?SOUTH:NORTH);
            int len=boat.length;
            Block sail=switch(boat){
                case GOLDEN_FINCH -> WOOL.yellow();
                case LOOSE_LEAF -> WOOL.blue();
                case STILL_WATER -> WOOL.green();
                case STONE_LOACH -> WOOL.orange();
                case PEARL_BUTTON -> WOOL.magenta();
                case RED_KETTLE -> WOOL.red();
            };
            Block trim=switch(boat){
                case GOLDEN_FINCH, STONE_LOACH -> OAK;
                case PEARL_BUTTON, STILL_WATER -> MANGROVE_PLANKS;
                case LOOSE_LEAF -> WARPED_PLANKS;
                case RED_KETTLE -> DARK_OAK_PLANKS;
            };
            hull(a,len,trim);
            switch(boat){
                case GOLDEN_FINCH -> {
                    rig(a,sail,16,-1);
                    a.post(0,1,len,6,OAK);
                    a.along(0,6,len-1,len+1,GOLD);
                    a.post(0,3,len+1,5,LIT);
                    for(int s:SIDES)a.post(s,3,len+1,5,HONEY);
                    a.put(0,2,len+1,GOLD);
                    a.put(1,1,-4,BARREL);
                    a.post(-1,1,-4,2,PACKED_ICE);
                    a.put(0,1,-4,WET_SPONGE);
                    a.put(0,2,-4,cargo(DEAD_BRAIN_CORAL));
                }
                case LOOSE_LEAF -> {
                    cabin(a,sail,3);
                    rig(a,sail,13,3);
                    a.across(-2,1,-6,2,BOOKSHELF);
                    a.put(-1,2,-6,LANTERN);
                    a.put(1,2,-6,CARTOGRAPHY_TABLE);
                    a.put(1,1,5,BARREL);
                    a.put(1,2,5,FLOWER_POT);
                }
                case STILL_WATER -> {
                    cabin(a,sail,2);
                    a.across(-2,1,-5,2,MOSS_BLOCK);
                    a.put(1,2,-5,POTTED_AZURE_BLUET);
                    a.put(-1,2,-5,POTTED_DANDELION);
                    a.put(0,2,-5,POTTED_FERN);
                    a.put(0,1,4,BARREL);
                    a.put(0,2,4,BREWING_STAND);
                    for(int s:SIDES){
                        a.put(s,1,4,COMPOSTER);
                        a.put(2*s,1,3,FLOWERING_AZALEA);
                        a.leaf(2*s,2,-3,AZALEA_LEAVES);
                        a.leaf(2*s,5,-4,FLOWERING_AZALEA_LEAVES);
                    }
                }
                case STONE_LOACH -> {
                    for(int i=0;i<4;i++)a.across(-2,1,-6+i,2,i%2==0?RIB:OAK);
                    a.across(-2,2,-5,2,RIB);
                    a.across(-2,2,-4,2,OAK);
                    a.post(-1,1,-1,10,OAK);
                    a.along(-1,9,-2,5,RIB);
                    a.rib(-1,6,-1,-1,9,2,SPRUCE_PLANKS);
                    a.post(-1,5,5,8,IRON_CHAIN);
                    a.box(-2,3,4,0,4,5,TUFF_BRICKS);
                    a.put(-1,3,6,LIT);
                    a.put(-1,11,-1,GOLD);
                    a.across(0,10,-1,2,sail);
                    a.put(2,1,3,STONECUTTER);
                }
                case PEARL_BUTTON -> {
                    rig(a,sail,12,3);
                    for(int i=0;i<3;i++){
                        a.across(-2,1,-5+i,2,i==1?WOOL.white():sail);
                        a.put(i-1,2,-4,i==1?LOOM:WOOL.lightBlue());
                    }
                    a.box(-2,1,-2,-2,2,-2,WOOL.red());
                    a.put(1,1,3,BARREL);
                }
                case RED_KETTLE -> {
                    cabin(a,sail,2);
                    a.across(-1,1,-6,1,SPRUCE_PLANKS);
                    a.put(-1,2,-6,CAKE);
                    a.put(1,2,-6,RED_MUSHROOM_BLOCK);
                    a.post(0,2,-6,8,BRICKS);
                    a.put(0,8,-6,NIGHT);
                    a.put(0,9,-6,CAMPFIRE);
                    a.put(0,1,-6,SMOKER);
                    a.put(0,1,4,CAULDRON);
                    a.put(1,1,5,BARREL);
                    a.put(-1,1,5,PUMPKIN);
                }
            }
        }
    }

    private static void hull(Stonework p,int length,Block trim){
        for(int z=-length;z<=length;z++){
            int w=Math.min(3,length-Math.abs(z)+(z<0?1:0));
            int low=Math.max(0,w-1);
            p.across(-low,-2,z,low,OAK);
            p.across(-w,-1,z,w,trim);
            p.across(-w,0,z,w,SPRUCE_PLANKS);
            for(int s:SIDES){
                p.put(s*w,0,z,RIB);
                if(s>0 && Math.abs(z)<=1)continue;
                if(Math.abs(z)>=length-1 || Math.floorMod(z,3)==1){
                    p.put(s*w,1,z,trim);
                    slab(p,s*w,2,z,DARK_OAK_SLAB);
                }else p.put(s*w,1,z,DARK_OAK_FENCE);
            }
        }
        p.across(-1,1,-length,1,OAK);
        for(int s:SIDES){
            p.put(2*s,1,-length+1,GOLD);
            p.put(2*s,2,-length+1,LANTERN);
            p.put(s,1,length-1,GOLD);
            p.put(s,2,length-1,LANTERN);
        }
        p.put(0,1,length,OAK);
        p.put(0,2,length,GOLD);
        p.put(0,3,length,LIT);
        p.box(3,0,-1,5,0,1,STRIPPED_OAK_WOOD);
        for(int z:new int[]{-2,2}){
            p.put(4,0,z,OAK);
            p.put(4,1,z,SPRUCE_FENCE);
            p.put(4,2,z,LANTERN);
        }
    }

    private static void rig(Stonework p,Block silk,int h,int z){
        p.post(0,1,z,h,OAK);
        p.across(-4,h-3,z,4,RIB);
        p.across(-3,5,z+1,3,RIB);
        p.across(1,h-1,z,3,silk);
        p.across(2,h-2,z,4,silk);
        p.put(0,h+1,z,LIT);
        for(int y=6;y<=h-4;y++){
            int w=y==h-4?4:3;
            int d=y>6 && y<h-4?2:1;
            for(int x=-w;x<=w;x++){
                int depth=Math.abs(x)>=3?1:d;
                boolean line=Math.abs(x)==w || y==h-4;
                p.put(x,y,z+depth,!line && x!=0 && y!=8?WOOL.white():silk);
            }
            if(y==h-4)p.across(-3,y+1,z+1,3,SPRUCE_FENCE);
        }
        p.put(0,8,z+3,GOLD);
        p.put(0,9,z+3,LIT);
        p.lamp(-4,h-4,z,1,false);
        p.lamp(4,h-4,z,1,false);
    }

    private static void cabin(Stonework p,Block cloth,int height){
        int top=height+3;
        for(int s:SIDES){
            for(int z:new int[]{-6,-2}){
                p.post(2*s,1,z,top,RIB);
                p.put(2*s,top-1,z,GOLD);
            }
            p.along(2*s,top,-6,-2,OAK);
            p.lamp(2*s,top-1,-4,1,false);
        }
        for(int x=-3;x<=3;x++){
            int y=top+2-Math.abs(x)/2;
            p.along(x,y,-7,-1,x%2==0?cloth:WOOL.white());
            if(Math.abs(x)==3)p.along(x,top,-7,-1,cloth);
            p.put(x,y-1,-1,OAK);
        }
        p.post(0,top+2,-3,top+5,OAK);
        p.across(1,top+5,-3,3,cloth);
        p.put(0,top+6,-3,LIT);
    }
}
