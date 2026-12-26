package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.WindStreet.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The two flights fit behind the paper windows. Light comes through
 * both sides of the loft, leaving room for a long table by the doors. */
final class KiteLoft {
    private KiteLoft(){}
    private static final Block RED=STRIPPED_MANGROVE_WOOD, OAK=STRIPPED_OAK_WOOD,
        SCREEN=STRIPPED_BIRCH_WOOD, TILE=DARK_PRISMARINE;

    static void build(Stonework p){
        foot(p,false);
        inside(p,false);
        p.box(-25,8,-7,-5,8,7,SPRUCE_PLANKS);
        p.box(-25,15,-7,25,15,6,SPRUCE_PLANKS);
        p.box(-25,16,-7,-5,16,7,OAK_PLANKS);
        for(int y:new int[]{1,9}){
            for(int x=-25;x<=25;x++){
                if(y==1 && abs(x)<4)continue;
                int pos=(x+25)%5;
                p.post(x,y,-7,y+6,pos==0?POST:SCREEN);
                if(pos==0)continue;
                p.post(x,y+1,-7,y+4,pos==2?HONEY:PEARL);
                p.put(x,y+5,-7,PINE);
                p.put(x,y,-8,INK);
            }
            p.across(-25,y+6,-7,25,POST);
            for(int s:SIDES){
                var end=p.facade(s*25,0,-1,s<0?WEST:EAST);
                for(int i=-6;i<=6;i++){
                    boolean frame=i==0 || abs(i)>=5;
                    end.post(i,y,0,y+6,frame?POST:OAK);
                    if(!frame){
                        end.post(i,y+1,0,y+4,abs(i)==3?HONEY:PEARL);
                        if(abs(i)==2 || abs(i)==4)end.post(i,y+1,1,y+5,SPRUCE_FENCE);
                        end.put(i,y,1,POST);
                        end.put(i,y+5,1,POST);
                    }
                }
                end.post(0,y,1,y+6,INK);
                end.put(0,y+3,1,BRASS);
            }
        }
        for(int u:new int[]{-25,-20,-10,-5,5,12,18,25}){
            p.post(u,1,6,16,POST);
            for(int y:new int[]{1,9}){
                p.put(u,y,6,LOW);
                p.put(u,y+1,6,BRASS);
                p.put(u,y+4,7,POST);
                p.put(u,y+5,7,PINE);
                p.put(u,y+5,8,GOLD);
            }
        }
        p.across(-25,7,6,25,INK);
        p.across(-25,8,6,25,POST);
        p.across(-25,15,6,25,INK);
        for(int x:new int[]{-22,8,21}){
            paper(p,x,1);
            paper(p,x,9);
        }
        paper(p,15,9);
        paper(p,0,9);
        for(int x:new int[]{-16,-13}){
            p.along(x,9,-1,3,LOOM);
            p.put(x,10,-1,x==-16?LANTERN:WOOL.blue());
        }
        for(int y:new int[]{1,9}){
            p.across(-24,y,-5,-21,BOOKSHELF);
            p.put(-24,y+1,-5,LANTERN);
            p.box(-23,y,-3,-21,y,1,BARREL);
            for(int z=-3;z<=1;z++){
                p.put(-22,y+1,z,switch(z){
                    case -3->WOOL.orange(); case -2->WOOL.blue(); case -1->WOOL.red();
                    case 0->WOOL.yellow(); default->WOOL.purple();
                });
            }
            p.across(-17,y,3,-13,y==1?OAK:SPRUCE_PLANKS);
            p.put(-17,y+1,3,LANTERN);
            p.put(-13,y+1,3,WOOL.yellow());
            p.put(-7,y,-4,CRAFTING_TABLE);
            p.put(-8,y,-4,CARTOGRAPHY_TABLE);
            p.put(-7,y+1,-4,LANTERN);
            for(int x:new int[]{-20,-11})p.put(x,y+6,1,LIT);
        }
        p.put(-16,1,3,LOOM);
        p.put(-16,2,3,CARPET.red());
        for(int s:SIDES){
            p.post(s*3,5,7,7,PINE);
            p.put(s*3,6,7,GOLD);
            p.put(s*2,7,7,BRASS);
            p.put(s,7,7,MINT);
            p.stair(s*2,6,7,SPRUCE_STAIRS,s>0?EAST:WEST);
        }
        // A second stair turns back over the first. Landing at u=-18.
        for(int i=0;i<8;i++){
            int u=-10-i;
            for(int z=-5;z<=-4;z++){
                p.post(u,9,z,8+i,INK);
                p.post(u,9+i,z,18,AIR);
                p.stair(u,9+i,z,DARK_OAK_STAIRS,WEST);
            }
            if(i<7){
                p.post(u,9,-3,9+i,POST);
                p.put(u,10+i,-3,SPRUCE_FENCE);
            }
        }
        p.across(-16,17,-6,-12,SPRUCE_FENCE);
        p.across(-16,17,-3,-12,SPRUCE_FENCE);
        p.put(-11,17,-3,LODESTONE);
        p.put(-10,17,-3,BARREL);
        gallery(p,8,-24,-6);
        gallery(p,16,-24,-6);
        for(int u:new int[]{-25,-5}){
            p.post(u,16,6,23,POST);
            p.post(u,16,-7,23,POST);
            for(int z=-6;z<=5;z++){
                p.put(u,17,z,OAK);
                p.put(u,18,z,SPRUCE_FENCE);
                p.put(u,22,z,POST);
            }
            p.rib(u,19,-7,u,22,-4,PINE);
            p.rib(u,19,6,u,22,3,PINE);
        }
        for(int x=-24;x<-5;x++){
            p.put(x,17,-7,PINE);
            p.put(x,18,-7,SPRUCE_FENCE);
            p.put(x,22,-7,POST);
            p.put(x,22,6,POST);
            if((x+25)%5==0){
                p.post(x,17,6,22,POST);
                p.post(x,17,-7,22,POST);
                p.put(x,21,6,BRASS);
                p.put(x,18,6,RED);
            }
        }
        p.box(-23,17,-2,-22,17,4,SPRUCE_PLANKS);
        for(int z=-2;z<5;z++){
            p.put(-23,18,z,z%2==0?WOOL.orange():WOOL.blue());
            p.put(-23,19,z,z%2==0?WOOL.cyan():WOOL.yellow());
        }
        p.put(-22,18,3,LANTERN);
        p.across(-17,17,2,-14,STRIPPED_OAK_WOOD);
        p.put(-17,18,2,LANTERN);
        p.put(-14,18,2,WOOL.red());
        p.put(-8,17,5,BARREL);
        p.put(-9,17,5,FLETCHING_TABLE);
        p.put(-8,18,5,LANTERN);
        p.put(-15,22,6,SEA_LANTERN);
        p.put(-15,8,6,SEA_LANTERN);
        roof(p,-4,27,16);
        roof(p,-27,-3,23);
        for(int row:new int[]{8,16}){
            eaves(p,-27,-4,row);
            eaves(p,-3,27,row);
        }
        for(int x:new int[]{-25,-5,5,25})for(int y:new int[]{8,16}){
            p.put(x,y-2,9,BRASS);
            p.lamp(x,y-3,9,1,false);
        }
        curb(p,9,TEAL);
        curb(p,-21,TEAL);
        planter(p,-5);
        planter(p,23);
    }

    private static void paper(Stonework p,int x,int y){
        for(int u=-2;u<=2;u++){
            p.post(x+u,y,6,y+5,abs(u)==2?PINE:SCREEN);
            if(abs(u)==2)continue;
            p.post(x+u,y+1,6,y+4,u==0?LIT:HONEY);
            p.post(x+u,y+1,7,y+4,OAK_FENCE);
            p.put(x+u,y,7,POST);
            p.put(x+u,y+5,7,POST);
        }
    }

    private static void planter(Stonework p,int x){
        for(int i=-1;i<=1;i++){
            p.put(x+i,1,8,i==0?BRASS:COPPER);
            for(int y=2;y<=5-abs(i);y++)
                p.leaf(x+i,y,8,y%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
        }
    }

    private static void gallery(Stonework p,int y,int start,int end){
        for(int x=start;x<=end;x++){
            p.along(x,y,6,8,SPRUCE_PLANKS);
            boolean pillar=(x+25)%5==0 || x==start || x==end;
            p.put(x,y+1,8,pillar?PINE:SPRUCE_FENCE);
            if(pillar){
                p.put(x,y,8,BRASS);
                p.put(x,y+2,8,LANTERN);
            }
            if(x==start || x==end)p.put(x,y+1,7,SPRUCE_FENCE);
        }
    }

    private static void eaves(Stonework p,int left,int right,int row){
        for(int x=left;x<=right;x++){
            int edge=min(x-left,right-x);
            int bend=edge==0?2:edge<3?1:0;
            for(int z=7;z<=10;z++){
                if(z<=8 && left<0 && right<0)continue;
                int y=row-(z-6)/2+(z>=9?bend:0);
                p.put(x,y, z,z==10?TEAL:TILE);
                p.put(x,y-1,z,z==10 && edge==0?GOLD:POST);
                if(z==10){
                    if(edge==0){
                        p.put(x,y+1,z,GOLD);
                        p.put(x,y+1,z+1,BRASS);
                    }else if(edge%3!=0)p.stair(x,y,z,DARK_PRISMARINE_STAIRS,NORTH);
                }
            }
        }
    }

    private static void roof(Stonework p,int a,int b,int base){
        // Narrow tiles break up the long ridge. Gable edges turn up
        // where they run past the last two timber trusses.
        for(int x=a;x<=b;x++){
            int end=min(x-a,b-x);
            for(int z=-9;z<=8;z++){
                int i=min(8-z,z+9);
                int y=base+(i*2)/3+(end==0?1:0);
                if(end==2 || end==0 && i>4)p.post(x,base,z,y-1,end==2?SCREEN:POST);
                p.put(x,y-1,z,end==0?BRASS:POST);
                if(i==8 || i%3==0 || end==0)p.put(x,y,z,i==8 || end==0?TEAL:TILE);
                else p.stair(x,y,z,DARK_PRISMARINE_STAIRS,z<0?SOUTH:NORTH);
                if(end==0 && i==8){
                    p.post(x,y+1,z,y+2,GOLD);
                    p.put(x,y+3,z,END_ROD);
                }
            }
        }
        p.across(a,base+6,-1,b,TEAL);
        p.across(a,base+6,0,b,TEAL);
        for(int x=a+3;x<=b-3;x+=5){
            p.along(x,base-1,-7,6,POST);
            p.lamp(x,base-2,0,2,false);
        }
    }
}
