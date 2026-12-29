package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.LamplightRooms.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The ten company houses stand on their own pilings in the gaps between
 * the berths. Each boardwalk interrupts exactly three rails, clear of the
 * ships, both bell landings and the working channel of the ferry. */
final class ShipwrightRow {
    private ShipwrightRow(){}
    record Wharf(int x,int quay,int sign,int length,int levels,House paint){
        int deck(){return quay+sign*length;}
        int turn(){return x==904?-5*sign:0;}
    }
    static final List<Wharf> ROW=List.of(
        new Wharf(570,-120, 1,10,3,House.PEAR),
        new Wharf(667,-120, 1,10,2,House.RUSSET),
        new Wharf(570,   0,-1,10,3,House.COBALT),
        new Wharf(659,   0,-1,10,2,House.HONEYCOMB),
        new Wharf(700,   0,-1,10,2,House.HEATHER),
        new Wharf(843,   0, 1,10,2,House.PEAR),
        new Wharf(904,   0,-1,20,3,House.HEATHER),
        new Wharf(904,   0, 1,10,3,House.RUSSET),
        new Wharf(582, 120,-1,10,3,House.HONEYCOMB),
        new Wharf(659, 120,-1,10,2,House.COBALT));
    private static final class Pier {
        static final CivicPlan PLAN=new CivicPlan(p->ROW.forEach(w->raise(p,w)),true);
    }
    private static final class Access {
        static final CivicPlan PLAN=new CivicPlan(ShipwrightRow::signal,true);
        static final CivicPlan WEST=new CivicPlan(p->landing(p,-1),true);
        static final CivicPlan EAST=new CivicPlan(p->landing(p,1),true);
    }
    static void place(OathholdCanvas c){
        if(c.intersects(557,-118,917,118))Pier.PLAN.place(c);
        if(c.intersects(768,5,785,11))Access.PLAN.place(c);
        if(c.intersects(-99,-596,-85,-578))Access.WEST.place(c);
        if(c.intersects(85,-596,99,-578))Access.EAST.place(c);
        if(!c.intersects(-38,-56,38,-55))return;
        for(int s:SIDES)for(int x=36;x<=38;x++)for(int z=-56;z<=-55;z++){
            c.set(s*x,16,z,BOND.defaultBlockState());
            c.set(s*x,17,z,AIR.defaultBlockState());
        }
    }

    static void raise(Stonework site,Wharf w){
        var p=site.facade(w.x,1,w.deck(),w.sign>0?SOUTH:NORTH);
        var paint=w.paint;
        var beam=paint.beam;
        int height=w.levels*5;
        int foot=w.turn();
        for(int z=6-w.length;z<0;z++){
            p.across(foot-1,0,z,foot+1,SPRUCE_PLANKS);
            p.across(foot-1,1,z,foot+1,AIR);
            if(z>6-w.length)for(int s:SIDES){
                p.put(foot+2*s,0,z,beam);
                p.put(foot+2*s,1,z,DARK_OAK_FENCE);
            }
        }
        for(int z:new int[]{0,5,13,22,27})for(int x:new int[]{-12,-9,-5,0,5,9,12}){
            p.post(x,-9,z,-1,STRIPPED_DARK_OAK_LOG);
            p.put(x,-2,z,LOW);
        }
        p.box(-12,0,0,12,0,27,SPRUCE_PLANKS);
        p.frame(-12,0,0,12,27,beam);
        for(int s:SIDES){
            p.along(12*s,1,0,27,DARK_OAK_FENCE);
            for(int z:new int[]{0,7,14,21,27}){
                p.post(12*s,1,z,2,beam);
                p.put(12*s,3,z,LANTERN);
            }
            for(int z:new int[]{4,9,14,19,24})p.post(10*s,1,z,height+1,beam);
            for(int z:new int[]{0,27})for(int x=1;x<12;x++)
                if(z==27 || abs(x*s-foot)>1)p.put(x*s,1,z,DARK_OAK_FENCE);
            p.put(6*s,1,2,CAULDRON);
            p.put(7*s,1,2,BARREL);
            p.put(8*s,1,2,CRAFTING_TABLE);
            p.post(9*s,1,2,2,beam);
            p.put(9*s,3,2,paint.pane);
        }
        if(foot!=0)p.put(0,1,0,DARK_OAK_FENCE);
        p.put(0,1,27,DARK_OAK_FENCE);
        for(int k=0;k<w.levels;k++){
            int y=k*5;
            deck(p.facade(0,y,0,SOUTH),w,k);
        }
        for(int k=0;k<w.levels-1;k++){
            int z=k==0?7:16;
            int y=5*k;
            for(int step=0;step<5;step++){
                int level=y+step+1;
                int row=z+step;
                // Cut the full stair clearance after both floors have
                // been laid. The middle landing is four blocks deep.
                p.box(-1,level,row,1,level+3,row,AIR);
                if(step>0)p.box(-1,y+1,row,1,level-1,row,beam);
                for(int x=-1;x<=1;x++)p.stair(x,level,row,x==0?OAK_STAIRS:DARK_OAK_STAIRS,SOUTH);
            }
        }
        roof(p.facade(0,height,0,SOUTH),paint,w.levels==3);
    }
    private static void deck(Stonework p,Wharf w,int k){
        var f=w.paint;
        p.box(-10,0,4,10,0,24,f.board);
        for(int z=4;z<=24;z++){
            p.put(0,0,z,z%5==4?GOLD:f.sill);
            if(z%5==4)p.lamp(0,4,z,1,false);
            for(int s:SIDES){
                p.post(10*s,1,z,4,z%5==4?f.beam:z%5==1?f.pane:BOND);
                p.put(10*s,1,z,f.beam);
                p.put(10*s,4,z,f.beam);
                p.post(3*s,1,z,4,z%5==4?f.beam:f.board);
                if(z%5==3)p.put(3*s,3,z,f.pane);
            }
        }
        for(int z:new int[]{4,14,24}){
            for(int x=-10;x<=10;x++){
                if(z==14 && abs(x)<3)continue;
                p.post(x,1,z,4,x%3==0?f.beam:BOND);
                if(abs(x)==1 || abs(x)>3 && abs(x)<9 && x%3!=0)p.post(x,2,z,3,f.pane);
                p.put(x,4,z,f.beam);
            }
        }
        if(k==0){
            p.box(-1,1,4,1,3,4,AIR);
            p.box(-1,1,24,1,3,24,AIR);
        }else{
            p.post(0,2,4,3,LIT);
            p.post(0,2,24,3,LIT);
            p.put(0,1,5,BOOKSHELF);
            p.put(-1,1,23,FURNACE);
            p.put(0,1,23,CRAFTING_TABLE);
            p.put(1,1,23,CAULDRON);
        }
        for(int s:SIDES){
            for(int z:new int[]{9,19}){
                Direction dir=s<0?WEST:EAST;
                door(p,3*s,1,z,dir.getOpposite());
                int seed=floorMod(w.x+19*w.quay+z+37*s+k*5,7);
                for(int r=-3;r<=3;r+=2)
                    bed(p,8*s,1,z+r,r==seed-3?DyeColor.WHITE:f.dye,dir);
                p.post(9*s,1,z,2,BOOKSHELF);
                p.put(9*s,3,z,LANTERN);
                p.put(4*s,1,z-4,BARREL);
                p.put(5*s,1,z-4,(seed&1)==1?FLETCHING_TABLE:CRAFTING_TABLE);
                p.put(4*s,1,z+4,seed==2?SMOKER:CAULDRON);
                p.ledge(6*s,1,z+4,SPRUCE_SLAB);
                p.put(6*s,2,z+4,seed<3?POTTED_FERN:POTTED_BAMBOO);
                p.stair(6*s,1,z+3,OAK_STAIRS,NORTH);
                p.put(6*s,0,z,f.sill);
                p.lamp(6*s,4,z,1,false);
            }
            // A deep drip ledge, contrasting frames and an embroidered
            // belt dipping around the lights over the long windows.
            for(int i=4;i<=24;i++){
                p.ledge(s*11,4,i,k==0?DARK_OAK_SLAB:DARK_PRISMARINE_SLAB);
                if(i%5==1)p.put(s*11,3,i,BRASS);
            }
            for(int x=-10;x<=10;x++){
                int end=s<0?3:25;
                p.ledge(x,4,end,DARK_PRISMARINE_SLAB);
                if(x%3==0 && abs(x)>1){
                    p.put(x,3,end,abs(x)==6?LIT:f.sill);
                    p.corbel(x,2,end,SPRUCE_STAIRS,s<0?SOUTH:NORTH);
                }
            }
        }
    }
    private static void roof(Stonework p,House f,boolean dormer){
        p.box(-10,0,4,10,0,24,f.beam);
        for(int x=-12;x<=12;x++){
            int d=abs(x);
            int y=d>=10?1:2+(9-d)/2;
            int end=abs(x)%5==0?1:2;
            for(int z=end;z<=28-end;z++){
                if(d==0){
                    p.put(x,y+1,z,z%6==2?BRASS:f.sill);
                    p.put(x,y,z,LOW);
                }else if(d==12 || d%2==0)p.stair(x,y,z,DARK_PRISMARINE_STAIRS,x<0?EAST:WEST);
                else p.put(x,y,z,z==end || z==28-end?f.sill:d==9?MINT:DARK_PRISMARINE);
            }
            if(d<=10)for(int z:new int[]{4,24}){
                p.post(x,1,z,y-1,d%4==0?f.beam:BOND);
                if(d+y<9 && d<3)p.post(x,2,z,3,d==0?LIT:f.pane);
            }
        }
        for(int s:SIDES){
            int z=s>0?26:2;
            p.post(0,6,z,9,f.beam);
            p.put(0,10,z,GOLD);
            p.across(-2,8,z,2,f.sill);
            p.put(0,8,z,LIT);
            if(dormer){
                p.box(-2,0,z+(s>0?-1:0),2,3,z+(s<0?1:0),f.beam);
                p.across(-1,2,z,1,f.pane);
                p.across(-2,4,z,2,MINT);
                p.put(0,5,z,BRASS);
            }
        }
        p.box(5,1,14,6,7,15,BRICKS);
        p.box(5,8,14,6,8,15,LOW);
    }

    // Keep the two maintenance ladders and the central gangway. A narrow
    // flight on the rear side leads from the chart room to the east rail.
    static void signal(Stonework p){
        p.box(770,11,8,772,13,9,AIR);
        for(int z=7;z<=10;z++){
            p.put(772,10,z,DARK_OAK_PLANKS);
            for(int i=0;i<9;i++){
                int x=773+i;
                p.put(x,9-i,z,STRIPPED_DARK_OAK_LOG);
                if(z==7 || z==10){
                    p.post(x,9-i,z,10-i,SPRUCE_PLANKS);
                    p.put(x,11-i,z,DARK_OAK_FENCE);
                }else p.stair(x,10-i,z,SPRUCE_STAIRS,WEST);
            }
        }
        for(int z:new int[]{7,10})for(int i=1;i<=7;i+=3){
            p.post(773+i,-8,z,10-i,STRIPPED_DARK_OAK_LOG);
            p.put(773+i,11-i,z,BRASS);
            p.put(773+i,12-i,z,LANTERN);
        }
        p.box(782,1,6,784,1,10,DARK_OAK_PLANKS);
        p.box(782,2,5,783,4,9,AIR);
        p.along(784,2,6,10,DARK_OAK_FENCE);
        p.across(782,2,10,784,DARK_OAK_FENCE);
        p.post(784,-8,10,3,STRIPPED_SPRUCE_LOG);
        p.put(784,4,10,LANTERN);
    }

    static void landing(Stonework p,int s){
        for(int z=-590;z<=-589;z++){
            p.across(min(89*s,96*s),6,z,max(89*s,96*s),DARK_OAK_PLANKS);
            p.box(min(89*s,96*s),7,z,max(89*s,96*s),9,z,AIR);
            p.put(96*s,7,z,SPRUCE_FENCE);
        }
        for(int x=93;x<=96;x++)for(int i=0;i<6;i++){
            int z=-583-i;
            p.put(x*s,i,z,STRIPPED_SPRUCE_LOG);
            if(x==93 || x==96){
                p.put(x*s,i+1,z,SPRUCE_PLANKS);
                p.put(x*s,i+2,z,SPRUCE_FENCE);
            }else p.stair(x*s,i+1,z,SPRUCE_STAIRS,NORTH);
        }
        for(int x:new int[]{93,96}){
            p.post(s*x,0,-590,6,STRIPPED_SPRUCE_LOG);
            p.post(s*x,0,-587,5,STRIPPED_SPRUCE_LOG);
            p.put(x*s,8,-587,LANTERN);
        }
    }
}
