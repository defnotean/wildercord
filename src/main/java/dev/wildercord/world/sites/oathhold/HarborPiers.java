package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import static dev.wildercord.world.sites.oathhold.Shipwright.*;

/** The central mole runs from the Admiralty east to the sea wall.
 * There is open water under three raised spans beneath
 * the gallery leading to the east gate. Cargo fingers end short of the two
 * approaches to the sea gates at z = +/-120. */
final class HarborPiers {
    private HarborPiers(){}
    static final CivicPlan PLAN=new CivicPlan(HarborPiers::build,true);

    static void place(OathholdCanvas c){
        PLAN.place(c);
        SevenWharves.place(c);
    }

    private static void build(Stonework p){
        for(int i:new int[]{-120,0,120}){
            var q=p.facade(0,0,i,SOUTH);
            for(int x=556;x<=710;x++){
                q.box(x,-2,-6,x,0,6,LOW);
                q.along(x,1,-6,6,x%4==0?OAK:DECK);
                for(int s:SIDES){
                    int z=6*s;
                    q.put(x,1,z,x%8==0?MID:PALE);
                    if(x%8==0){
                        q.post(x,-7,z+s,3,MAST);
                        q.put(x,4,z+s,LANTERN);
                    }
                    q.put(x,1,z-s,x%12==0?LIT:BRASS);
                }
                if(i==0 && (x%32==0 || x==620))q.along(x,1,-5,5,BIRCH_PLANKS);
            }
            for(int x:new int[]{572,604,640,672})for(int s:SIDES){
                q.post(x,2,6*s,8,MAST);
                q.rib(x,5,6*s,x,8,3*s,STRIPPED_SPRUCE_LOG);
                q.along(x,8,Math.min(3*s,7*s),Math.max(3*s,7*s),OAK);
                q.lamp(x,7,3*s,2,false);
                q.put(x,9,6*s,BRASS);
                q.put(x,10,6*s,LANTERN);
                q.put(x+4,2,5*s,BARREL);
                q.put(x+5,2,5*s,BARREL);
                q.put(x+5,3,5*s,i>0?LANTERN:HAY_BLOCK);
            }
            for(int x:new int[]{582,658}){
                cargoLot(q,x,4,i>0);
                cargoLot(q,x+6,-4,i<0);
                for(int d:SIDES){
                    q.post(x-5,2,6*d,5,MAST);
                    q.put(x-5,6,6*d,BRASS);
                    q.put(x-5,7,6*d,END_ROD);
                }
            }
            if(i==0){
                crane(q.facade(694,0,3,SOUTH));
                crate(q,686,2,-3,true);
            }else{
                crane(q.facade(664,0,3*Integer.signum(i),i>0?SOUTH:NORTH));
                crane(q.facade(704,0,0,EAST));
                q.box(709,2,-5,710,2,5,OAK);
                for(int z:new int[]{-4,-2,2,4})q.put(710,3,z,LANTERN);
            }
        }
        mole(p);
        for(int s:SIDES){
            var q=p.facade(0,0,s*210,SOUTH);
            for(int x=536;x<=947;x++){
                q.box(x,0,Math.min(0,11*s),x,1,Math.max(0,11*s),ASHLAR);
                q.along(x,1,Math.min(2*s,8*s),Math.max(2*s,8*s),x%6==0?MID:PALE);
                q.put(x,1,0,OAK);
                q.put(x,1,s,(x%8==0)?LIT:GOLD);
                q.put(x,1,10*s,TEAL);
                if(x>=556 && x%12==0){
                    // The outer gangways replace columns up to x=840 and 852.
                    // Give the last quay light its own pile off the walking line.
                    int pile=x==(s<0?840:852)?x+2:x;
                    q.post(pile,-7,-s,2,MAST);
                    q.put(pile,3,-s,LANTERN);
                }
                if(x%16==7)flambeau(q,x,2,s*10);
                if(x%14==7)for(int j=2;j<=6;j++)
                    q.stair(x+j,1,12*s,STONE_BRICK_STAIRS,s>0?NORTH:SOUTH);
            }
            for(int x:new int[]{583,645,712,799,887}){
                cargoLot(q,x,9*s,x%2==0);
                crate(q,x+9,2,6*s,s>0);
            }
            for(int x:new int[]{612,749,901}){
                crane(q.facade(x,0,3*s,s>0?NORTH:SOUTH));
            }
        }
    }

    private static void mole(Stonework p){
        for(int x=711;x<=949;x++){
            int j=archOffset(x);
            int h=height(j);
            int last=height(archOffset(x-1)),next=height(archOffset(x+1));
            boolean rise=last<h,fall=next<h;
            p.along(x,h-1,-6,6,OAK);
            for(int z=-6;z<=6;z++){
                int u=Math.abs(z);
                if(u>=5)p.put(x,h,z,u==5?BRASS:PALE);
                else if(rise || fall)p.stair(x,h,z,u==4?DARK_OAK_STAIRS:SPRUCE_STAIRS,rise?EAST:WEST);
                else p.put(x,h,z,u==4?BOARD:x%5==0?BIRCH_PLANKS:DECK);
                if(u==6){
                    p.put(x,h+1,z,DARK_OAK_FENCE);
                    if(j>16 && x%8==0 && x!=768 || j==13){
                        p.box(x-1,-7,z-1,x+1,h+1,z+1,MAST);
                        p.put(x,h+2,z,LANTERN);
                    }
                    if(j<13 && j>=6)p.post(x,Math.max(-5,8-(j-5)*2-3),z,h-2,board(j));
                    if(j==0 || j==6){
                        p.put(x,h+1,z,PALE);
                        p.put(x,h+2,z,BRASS);
                        p.put(x,h+3,z,LANTERN);
                    }
                }
            }
            if(j==13 || j>16 && x%16==0)p.box(x,-7,-2,x,h-2,2,MAST);
        }
        for(int c:new int[]{729,798,879}){
            for(int s:SIDES){
                int z=6*s;
                p.across(c-6,5,z,c+6,GOLD);
                p.across(c-6,4,z,c+6,MID);
                p.put(c,5,z+s,LIT);
                for(int t:SIDES){
                    p.rib(c+6*t,4,z,c+12*t,-2,z,LOW);
                    p.rib(c+6*t,5,z+s,c+12*t,-1,z+s,BOND);
                }
            }
        }
        for(int x:new int[]{755,816,856,901,942})for(int s:SIDES){
            p.put(x,2,4*s,BARREL);
            p.put(x+1,2,4*s,CRAFTING_TABLE);
            p.put(x,3,4*s,LANTERN);
        }
        p.box(948,2,-4,949,5,4,AIR);
        for(int z=-4;z<=4;z++)p.stair(949,1,z,STONE_BRICK_STAIRS,WEST);
    }

    private static Block board(int j){return j%3==0?LOW:OAK;}
    private static int height(int i){return Math.max(1,Math.min(7,14-i));}
    private static int archOffset(int x){
        return Math.min(Math.abs(x-729),Math.min(Math.abs(x-798),Math.abs(x-879)));
    }

    private static void crate(Stonework p,int x,int y,int z,boolean fish){
        p.box(x-1,y,z-1,x+1,y+2,z+1,fish?SPRUCE_PLANKS:BIRCH_PLANKS);
        p.frame(x-1,y,z-1,x+1,z+1,BOARD);
        p.frame(x-1,y+2,z-1,x+1,z+1,BOARD);
        for(int s:SIDES)for(int t:SIDES)p.put(x+s,y+1,z+t,MAST);
        p.put(x,y+1,z+1,fish?DRIED_KELP_BLOCK:HAY_BLOCK);
    }

    private static void cargoLot(Stonework p,int x,int z,boolean hay){
        for(int j=-2;j<=2;j++){
            p.along(x+j,2,z-1,z+1,hay?HAY_BLOCK:STRIPPED_SPRUCE_LOG);
            if(j!=2)p.put(x+j,3,z,hay?HAY_BLOCK:BARREL);
            if(j==0)p.put(x+j,4,z,LANTERN);
        }
    }

    private static void crane(Stonework p){
        base(p,0,2,0,3,3,1,LOW);
        p.box(-1,3,-1,1,26,1,MAST);
        for(int h:new int[]{5,14,21,25}){
            base(p,0,h,0,2,2,1,OAK);
            p.frame(-2,h,-2,2,2,COPPER);
        }
        p.post(0,27,0,30,BRASS);
        p.put(0,31,0,LANTERN);
        for(int s:SIDES){
            p.rib(s,9,1,s,24,20,MAST);
            p.rib(s,8,1,s,23,20,OAK);
            p.rib(s,9,6,s,13,2,STRIPPED_OAK_LOG);
            p.along(s,22,-5,20,OAK);
            p.along(s,23,-4,20,MAST);
            p.rib(s,29,1,s,24,21,LINE);
            p.rib(s,29,0,s,23,-5,LINE);
            p.rib(s,8,3,s,24,19,ROPE);
            p.rib(s,8,-2,s,20,-6,OAK);
            p.rib(s,23,3,s,16,9,STRIPPED_OAK_LOG);
            p.rib(s,23,12,s,19,15,STRIPPED_OAK_LOG);
        }
        p.box(-2,18,-7,2,22,-4,LOW);
        p.frame(-2,20,-7,2,-4,GOLD);
        p.frame(-2,19,-7,2,-4,MID);
        p.box(-2,23,19,2,25,21,OAK);
        for(int s:SIDES){
            p.put(s*2,24,20,GOLD);
            p.put(s*2,25,20,LIT);
        }
        p.post(0,12,20,22,LINE);
        for(int s:SIDES)for(int t:SIDES)p.rib(0,12,20,2*s,9,20+2*t,LINE);
        p.box(-2,5,18,2,5,22,OAK);
        crate(p,0,6,20,true);
        for(int s:SIDES)for(int t:SIDES)p.post(s*2,6,20+t*2,9,ROPE);
    }
}
