package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** Twin apertures at the mouth of the harbor. Both sides carry the
 * winged anchor. A stair in each shoulder lifts the wall walk above
 * the keystone and a second flight reaches the signal gallery. */
final class SeaGates {
    private SeaGates(){}
    static final CivicPlan NORTH_GATE=new CivicPlan(w->gate(w,true),true);
    static final CivicPlan SOUTH_GATE=new CivicPlan(w->gate(w,false),true);

    static void place(OathholdCanvas c){
        if(!c.intersects(947,-157,973,157))return;
        for(int s:SIDES){
            int z=120*s;
            (s<0?NORTH_GATE:SOUTH_GATE).place(c,960,0,z);
            c.lecternBook(962,25,z,WEST,s<0?"Through the Glass":"One Empty Link",
                s<0?"Nell, north light":"Cail, south light",List.of(s<0?
                "On the short morning the inner light showed gold and the outer light showed green. I wrote that down while the ink was wet. Later the page was gone.":
                "Somebody ran a cable through the gate with the chain still down. I counted the links the next day. Three missing, one split clean as an apple."));
        }
    }

    private static void gate(Stonework world,boolean north){
        var p=world.facade(0,0,0,EAST);
        p.box(-13,-8,-4,13,-8,4,LOW);
        p.box(-13,-7,-4,13,-1,4,WATER);
        p.box(-13,0,-4,13,23,4,AIR);
        for(int u=-14;u<=14;u++){
            int h=10+profile(u,13,11);
            p.box(u,h,-5,u,23,5,PALE);
            p.along(u,24,-5,5,u%4==0?BRASS:ASHLAR);
            for(int d:SIDES){
                p.post(u,25,5*d,30,QUARTZ_BRICKS);
                p.put(u,31,5*d,DARK);
                p.put(u,32,5*d,WHITE);
                if(Math.floorMod(u,4)<2)p.put(u,33,5*d,BOND);
            }
        }
        for(int s:SIDES)tower(p,s,north);
        for(int f:SIDES){
            var a=p.facade(0,0,0,f>0?SOUTH:NORTH);
            for(int j=0;j<=5;j++)mould(a,0,0,j,13,10,11,j%3==1?LOW:ASHLAR);
            // Pale voussoirs against the dark soffit, with two projecting courses.
            mould(a,0,0,6,13,10,11,WHITE);
            mould(a,0,1,6,14,10,12,MID);
            mould(a,0,2,7,14,10,12,BOND);
            for(int s:SIDES){
                a.post(12*s,-7,5,9,DARK);
                a.post(12*s,10,5,14,PALE);
                a.post(11*s,-7,6,9,LOW);
                a.rib(11*s,6,6,6*s,17,6,POLISHED_BLACKSTONE_BRICKS);
                for(int i=0;i<6;i++)a.put((11-i)*s,6+i*2,7,i==5?GOLD:CHISELED_POLISHED_BLACKSTONE);
            }
            anchor(a,north);
        }
        p.box(-10,31,-4,10,31,4,PALE);
        for(int u=-8;u<=8;u+=4)p.lamp(u,30,0,2,false);
        for(int i:SIDES)stairwell(p,i);
        tallyRoom(p,north);
    }

    private static void tallyRoom(Stonework p,boolean north){
        for(int s:SIDES){
            for(int i:new int[]{-9,-4,4,9}){
                p.post(i,25,s*4,30,STRIPPED_DARK_OAK_WOOD);
                p.put(i,26,s*4,GOLD);
                p.rib(i,28,s*4,i,30,s*2,STRIPPED_SPRUCE_LOG);
            }
            p.across(-9,30,s*4,9,DARK_OAK_LOG);
            p.box(-8,25,s*4,-5,28,s*4,s>0?BOOKSHELF:BARREL);
            p.box(5,25,s*4,8,28,s*4,s<0?BOOKSHELF:BARREL);
            for(int x:new int[]{-6,6}){
                p.ledge(x,27,3*s,SPRUCE_SLAB);
                p.put(x,28,3*s,LANTERN);
                p.put(x+1,25,3*s,x>0?SMITHING_TABLE:CRAFTING_TABLE);
                p.put(x,25,3*s,BARREL);
            }
            p.across(-3,25,4*s,3,DARK_OAK_PLANKS);
            p.across(-3,26,4*s,3,SPRUCE_PLANKS);
            for(int x:new int[]{-3,3}){
                p.put(x,27,s*4,FLOWER_POT);
                p.put(x,25,s*3,BARREL);
                p.put(x,26,s*3,LANTERN);
            }
            p.put(0,26,4*s,north?CARTOGRAPHY_TABLE:GRINDSTONE);
            p.post(0,27,4*s,28,STRIPPED_OAK_LOG);
            p.put(0,29,4*s,COPPER);
            for(int i=1;i<=3;i++){p.put(i*s,25,-2,SPRUCE_PLANKS);p.put(i*s,25,2,DARK_OAK_PLANKS);}
            p.put(s*2,26,-2,s<0?POTTED_BLUE_ORCHID:LANTERN);
            p.put(s*3,26,2,s<0?GLOWSTONE:POTTED_FERN);
            p.stair(4*s,25,-2,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.stair(4*s,25,2,SPRUCE_STAIRS,s<0?WEST:EAST);
        }
        p.put(0,25,-2,CARTOGRAPHY_TABLE);
        p.put(0,25,2,DARK_OAK_PLANKS);
        for(int u=-10;u<=10;u++){
            p.put(u,24,0,Math.abs(u)%4==0?BRASS:north?SKY:TEAL);
            for(int s:SIDES)p.put(u,24,s,Math.abs(u)%4==0?CHISELED_QUARTZ_BLOCK:STRIPPED_OAK_LOG);
        }
    }

    private static void anchor(Stonework a,boolean north){
        // Lay a dark backing behind the wings so gold reads against sky
        // and pale masonry from the far end of the basin.
        for(int i=-13;i<=13;i++){
            int h=33-Math.abs(i)/5;
            a.box(i,24,6,i,h,6,north?BLUE:TEAL);
            a.box(i,25,5,i,h,5,BOND);
            a.put(i,h+1,6,WHITE);
        }
        for(int s:SIDES){
            for(int i=0;i<=3;i++){
                int out=(13-i*2)*s;
                int y=31-i*2;
                a.rib(3*s,y-2,7,out,y,7,BRASS);
                a.rib(3*s,y-1,8,out,y+1,8,i%2==0?GOLD:BRASS);
                a.rib(3*s,y-2,8,out,y,8,GOLD);
                a.put(out,y+1,9,LIT);
            }
        }
        a.post(0,21,7,34,DARK);
        ring(a,0,34,8,2,GOLD);
        a.post(0,21,8,32,GOLD);
        a.post(0,21,9,32,GOLD);
        a.across(-3,30,9,3,GOLD);
        for(int s:SIDES){
            a.rib(0,21,8,5*s,24,8,BRASS);
            a.rib(0,21,9,5*s,24,9,GOLD);
            a.post(5*s,24,9,26,GOLD);
            a.put(4*s,25,9,GOLD);
            a.put(3*s,30,9,LIT);
        }
        a.put(0,30,10,SEA_LANTERN);
        a.put(0,20,9,LIT);
    }

    private static void tower(Stonework p,int side,boolean north){
        var q=p.facade(20*side,0,0,SOUTH);
        for(int y=-7;y<=20;y++){
            int r=y<2?9:8;
            base(q,0,y,0,r,r,4,y<0?LOW:y<=1?MID:y==8 || y==20?PALE:y<8?DARK:BOND);
        }
        octagon(q,0,21,0,8,11,BOND);
        for(int y:new int[]{6,8,22,30,31,32,33}){
            int r=y>=32?10:9;
            octagon(q,0,y,0,r,1,y==22?DARK:y==31?MID:y==33?BOND:PALE);
        }
        for(Direction f:FACES){
            var a=q.facade(0,0,0,f);
            for(int s:SIDES){
                a.post(3*s,2,8,8,LOW);
                a.post(3*s,9,8,30,QUARTZ_PILLAR);
                a.post(4*s,8,7,30,PALE);
                a.put(3*s,23,9,GOLD);
                a.corbel(3*s,29,9,QUARTZ_STAIRS,NORTH);
                a.post(3*s,30,9,31,PALE);
                a.corbel(3*s,31,10,QUARTZ_STAIRS,NORTH);
            }
            a.post(0,25,8,28,STAINED_GLASS.gray());
            a.put(0,24,9,CHISELED_QUARTZ_BLOCK);
            a.put(0,29,9,GOLD);
            if(f.getAxis()==Direction.Axis.Z){
                a.post(0,21,9,23,DARK_OAK_LOG);
                banner(a,0,22,10,3,14,north?BLUE:INDIGO);
                for(int s:SIDES){
                    a.put(s*5,16,7,BOND);
                    a.put(s*5,16,8,GOLD);
                    a.lamp(s*5,15,8,3,false);
                }
            }
        }
        for(int i:SIDES)for(int j:SIDES){
            q.post(6*i,6,6*j,30,PALE);
            q.post(6*i,8,6*j,9,MID);
            q.put(6*i,22,6*j,SKY);
            q.post(6*i,30,6*j,33,BOND);
        }
        crowningLight(q,north);
    }

    private static void crowningLight(Stonework q,boolean north){
        base(q,0,34,0,10,10,5,WHITE);
        octagon(q,0,35,0,10,2,IRON_BARS);
        for(int i:SIDES)for(int j:SIDES){
            q.post(i*7,35,j*7,36,MID);
            q.put(i*7,37,j*7,GOLD);
            q.put(i*7,38,j*7,LANTERN);
        }
        Block glass=north?HONEY:FIREGLASS;
        for(int y=35;y<45;y++){
            int r=y<=36 || y>=43?3:2;
            base(q,0,y,0,r,r,1,y==35 || y==44?BRASS:y==36 || y==43?GOLD:north?LIT:GLOWSTONE);
        }
        for(Direction f:FACES){
            var a=q.facade(0,0,0,f);
            a.box(-2,37,3,2,42,3,glass);
            for(int r:SIDES){
                a.post(4*r,35,4,44,STRIPPED_DARK_OAK_LOG);
                a.put(4*r,36,4,GOLD);
                a.put(4*r,43,4,BRASS);
            }
            a.across(-4,44,4,4,DARK_OAK_WOOD);
            a.post(0,37,3,42,IRON_BARS);
        }
        int[] cap={7,7,6,6,5,3,2};
        for(int i=0;i<cap.length;i++){
            int r=cap[i];
            base(q,0,45+i,0,r,r,(r+1)/2,i==0?DARK:i==1?GOLD:i%2==1?TEAL:MINT);
            if(i>=2)for(int s:SIDES){
                q.put(0,45+i,r*s,GOLD);
                q.put(s*r,45+i,0,GOLD);
            }
        }
        mast(q,0,52,0,6,true);
    }

    private static void stairwell(Stonework p,int s){
        var a=p.facade(0,0,0,s>0?SOUTH:NORTH);
        a.box(10,21,-2,30,29,2,AIR);
        a.box(10,21,-5,24,23,5,PALE);
        a.box(10,24,-5,23,24,5,POLISHED_DIORITE);
        a.box(24,21,-2,30,24,2,AIR);
        a.box(23,20,-2,30,20,2,PALE);
        // Shift the load to the far shoulder around the stair opening.
        a.post(24,35,5,43,STRIPPED_DARK_OAK_LOG);
        a.put(24,43,5,GOLD);
        a.corbel(24,39,4,DARK_OAK_STAIRS,SOUTH);
        for(int u=0;u<=3;u++)for(int v=-2;v<=2;v++){
            a.post(26-u,20,v,20+u,ASHLAR);
            a.stair(26-u,21+u,v,STONE_BRICK_STAIRS,WEST);
        }
        for(int w=0;w<=9;w++)for(int v=3;v<=4;v++){
            int u=15+w;
            a.post(u,24,v,24+w,ASHLAR);
            a.stair(u,25+w,v,QUARTZ_STAIRS,EAST);
            a.post(u,26+w,v,29+w,AIR);
        }
        for(int u:new int[]{15,21}){
            a.put(u,24,-2,LIT);
            a.put(u,24,2,LIT);
        }
    }
}
