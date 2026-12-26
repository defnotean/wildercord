package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** A gold light for the central mole and a pale light for the north
 * quay. A fixed bridge to each signal makes the climb possible from
 * either shore, including at night without building a boat. */
final class HarborLights {
    private HarborLights(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    private static final CivicPlan[] FORMS=java.util.Arrays.stream(HarborSignal.values())
        .map(light->new CivicPlan(q->build(q.facade(0,0,0,light.turn==1?SOUTH:NORTH),light),true))
        .toArray(CivicPlan[]::new);

    static CivicPlan plan(HarborSignal light){return FORMS[light.ordinal()];}

    static void place(OathholdCanvas c){
        for(var l:HarborSignal.values()){
            if(!c.intersects(l.x-20,l.z-56,l.x+20,l.z+56))continue;
            boolean west=l==HarborSignal.WEST;
            plan(l).place(c,l.x,0,l.z);
            Direction way=west?SOUTH:NORTH;
            c.lecternBook(l.x,2,l.z(-2),way,l.title+" • Pump Book","First Mate",west?List.of(
                "If you can see the square gold light and nothing else, come in with the wind. If you see the thin light on the same side, turn away. You are on the stones.",
                "Keep the upper windows clean. I expect the watch up on the gallery before sundown. Round the stairs to the left as you come in."):List.of(
                "Two flashes for the north gate. Check the water level against the ledge. We repainted the mark after winter.",
                "A stranger with a long grey coat slipped me a silver piece to leave the tide book in the open. I gave him a clean one. He looked relieved."));
            c.lecternBook(l.x(2),l.top()+1,l.z(-8),way,l.title+" • Night Watch","Signal Keeper",west?List.of(
                "The boats were out of sight. I saw their red and blue sails over the market roofs. I turned my mirror on the glasshouse so they could see where to land.",
                "The water had reached halfway up the glass. My single lamp came back at me twice as bright. For an instant even I believed it was morning."):List.of(
                "We brought the last lamp down and carried it ashore in a box. It was still warm and there were two knocks from inside the ship beside us.",
                "That was the brother with the key. He was tapping it on the rail. We rang twice for the last boat and he knocked twice more."));
            if(west)c.lecternBook(l.x,38,l.z(2),SOUTH,"Turn the Glass","Second Keeper",List.of(
                "My apprentice asked who sent up the light. I had the handle in my own hand. Out on the water the man in the Finch had his own idea.",
                "Both of us thought the other had answered. I never told him. There are few enough friends at sea."));
            TurningGlass.place(c,l);
        }
    }

    private static void build(Stonework p,HarborSignal l){
        boolean amber=l==HarborSignal.WEST;
        int h=l.top(),end=amber?19:52;
        Block stripe=amber?BLUE:TEAL,trim=amber?TEAL:SKY;
        for(int y=-7;y<=1;y++){
            int r=y==1?17:y==0?16:15;
            base(p,0,y,0,r,r,8,y<0?LOW:y==0?MID:BOND);
        }
        for(int z=16;z<=end+1;z++){
            p.across(-4,1,z,4,z%4==0?OAK:SPRUCE_PLANKS);
            p.across(-4,0,z,4,DARK_OAK_PLANKS);
            p.box(-3,2,z,3,6,z,AIR);
            for(int s:SIDES){
                p.put(4*s,2,z,SPRUCE_FENCE);
                p.put(4*s,1,z,GOLD);
                if(z%8==0){
                    p.post(s*4,-7,z,3,OAK);
                    p.put(s*4,4,z,LANTERN);
                }
            }
        }
        for(int y=2;y<h;y++){
            int j=y-1;
            int r=radius(y);
            Block b=j<6?MID:j%18==0?GOLD:j%18==1?LOW:j%18==2?stripe:
                j%18==17?ASHLAR:j%6==0?BOND:PALE;
            octagon(p,0,y,0,r,1,b);
            if(j%18==0 || radius(y+1)<r)octagon(p,0,y,0,r+1,1,j==18?GOLD:LOW);
        }
        for(Direction face:FACES){
            var q=p.facade(0,0,0,face);
            for(int s:SIDES){
                for(int y=2;y<h;y++){
                    int r=radius(y);
                    q.put(s*5,y,r+1,(y-1)%18==0?GOLD:y%9==0?WHITE:QUARTZ_PILLAR);
                }
                q.post(s*5,1,15,10,LOW);
                q.put(s*5,10,16,LIT);
                q.put(s*5,11,15,GOLD);
                q.put(s*3,2,16,CHISELED_QUARTZ_BLOCK);
                q.put(s*3,3,16,LANTERN);
            }
            if(face==SOUTH || face==NORTH){
                arch(q,0,2,14,3,6,5,3,LOW,WHITE);
            }else{
                lancet(q,0,4,13,3,6,4,HONEY,PEARL);
            }
            int count=amber?3:1;
            for(int i=0;i<count;i++){
                int y=22+i*18,r=radius(y);
                q.box(-3,y,r-1,3,y+10,r+1,AIR);
                lancet(q,0,y,r,4,6,5,i==0?HONEY:WATERGLASS,LIT);
                q.across(-5,y-1,r+1,5,WHITE);
                q.across(-5,y+13,r+1,5,MID);
            }
            q.along(0,h-4,9,16,DARK_OAK_LOG);
            banner(q,0,h-5,16,4,amber?26:15,stripe);
        }
        for(int y=10;y<h;y+=9){
            int k=(y-1)/9;
            var q=p.facade(0,y,0,FACES[k%4]);
            q.post(0,-4,3,4,OAK);
            q.put(0,0,1,OAK);
            q.put(0,0,2,GOLD);
            q.put(0,0,4,LIT);
        }
        if(amber){
            base(p,0,37,0,12,12,6,BIRCH_PLANKS);
            octagon(p,0,37,0,13,1,TEAL);
            octagon(p,0,38,0,13,1,IRON_BARS);
            for(Direction d:FACES){
                var q=p.facade(0,37,0,d);
                q.box(-5,1,10,5,5,12,AIR);
                q.put(4,1,12,CHISELED_QUARTZ_BLOCK);
                q.put(4,2,12,LANTERN);
            }
        }
        for(int s:SIDES)for(int j:SIDES){
            p.put(8*s,2,j*8,BARREL);
            p.put(8*s,3,j*8,LANTERN);
            p.put(3*s,2,3*j,j==1?CRAFTING_TABLE:s>0?COPPER:BARREL);
            p.put(3*s,3,3*j,j==1?LANTERN:POTTED_FERN);
        }
        riprap(p);
        p.post(0,8,0,h-1,OAK);
        for(int y=10;y<h;y+=9)p.put(0,y,0,BRASS);
        p.put(0,7,0,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        gallery(p,h,trim,amber);
        stairs(p,l.flights);
    }

    private static void riprap(Stonework p){
        for(Direction d:FACES){
            var q=p.facade(0,0,0,d);
            for(int s:SIDES){
                for(int i=6;i<=13;i++){
                    int edge=19-(i-6)/2+Math.floorMod(i+d.ordinal(),3)-1;
                    for(int z=13;z<=edge;z++){
                        int seed=i*117+31*z+5*s+9*d.ordinal();
                        int h=Math.max(-1,17-z+Math.floorMod(seed,5)/2-i/5);
                        q.post(s*i,-7,z,h-1,seed%3==0?MOSSY_COBBLESTONE:TUFF);
                        q.put(s*i,h,z,switch(Math.floorMod(seed,7)){
                            case 0->COBBLESTONE;
                            case 1,2->ANDESITE;
                            case 3->MOSSY_STONE_BRICKS;
                            default->LOW;
                        });
                        if(h>0 && seed%11==0)q.leaf(s*i,h+1,z,AZALEA_LEAVES);
                    }
                }
                q.rib(10*s,1,12,9*s,17,9,LOW);
                q.rib(11*s,1,12,10*s,14,9,PALE);
                q.put(11*s,5,12,SEA_LANTERN);
                // A walk between the breakwater and each rescue station.
                q.box(7*s,2,11,7*s,5,14,AIR);
                q.box(s>0?7:-9,2,11,s>0?9:-7,5,13,AIR);
            }
        }
    }

    private static int radius(int y){return y<20?13:y<38?12:y<56?11:10;}

    private static void gallery(Stonework p,int h,Block tile,boolean amber){
        for(int i=0;i<5;i++)octagon(p,0,h-4+i,0,10+i,1,i==3?GOLD:LOW);
        base(p,0,h,0,14,14,8,BOND);
        base(p,0,h,0,12,12,7,SPRUCE_PLANKS);
        octagon(p,0,h+1,0,14,1,IRON_BARS);
        for(Direction d:FACES){
            var a=p.facade(0,h,0,d);
            for(int s:SIDES){
                a.box(5*s-1,1,12,5*s+1,1,13,PALE);
                a.post(s*5,2,13,3,LOW);
                a.put(s*5,4,13,LANTERN);
                a.post(s*5,1,8,8,STRIPPED_SPRUCE_LOG);
                a.post(s*5,9,8,21,BRASS);
                a.rib(s*5,4,8,0,8,8,OAK);
                a.rib(s*5,4,8,s*9,8,8,OAK);
                a.put(s*5,7,9,GOLD);
                a.put(s*5,8,9,LIT);
                a.put(s*5,21,9,GOLD);
                a.rib(s*4,-7,11,s*4,-2,14,PALE);
            }
            a.lamp(0,7,10,3,false);
        }
        base(p,0,h+8,0,11,11,6,LOW);
        base(p,0,h+9,0,11,11,6,GOLD);
        base(p,0,h+10,0,10,10,5,OAK);
        base(p,0,h+11,0,10,10,5,tile);
        octagon(p,0,h+12,0,10,1,DARK_OAK_FENCE);
        for(int y=12;y<=21;y++){
            octagon(p,0,h+y,0,8,1,y==12 || y==21?BRASS:GLASS);
            base(p,0,h+y,0,3,3,2,amber?LIT:SEA_LANTERN);
            for(Direction d:FACES){
                var q=p.facade(0,h+y,0,d);
                if(y==12 || y==21)q.put(0,0,8,OAK);
                for(int s:SIDES){
                    q.put(s*4,0,8,BRASS);
                    q.put(s*6,0,6,STRIPPED_SPRUCE_LOG);
                    if(y==12 || y==21)q.put(s*6,0,7,LIT);
                }
            }
        }
        base(p,0,h+22,0,10,10,6,OAK);
        base(p,0,h+23,0,11,11,6,tile);
        octagon(p,0,h+23,0,11,1,GOLD);
        for(int i=0;i<10;i++){
            int r=(int)Math.round(10*Math.sqrt(1-i*i/100.0));
            octagon(p,0,h+24+i,0,r,1,tile);
            if(i>0){
                int prev=(int)Math.round(10*Math.sqrt(1-(i-1)*(i-1)/100.0));
                for(int j=r;j<prev;j++)octagon(p,0,h+23+i,0,j,1,tile);
            }
            for(int s:SIDES){
                p.put(s*r,h+24+i,0,MINT);
                p.put(0,h+24+i,s*r,MINT);
            }
        }
        base(p,0,h+34,0,5,5,3,OAK);
        base(p,0,h+35,0,4,4,2,GOLD);
        p.box(-1,h+36,-1,1,h+38,1,amber?LIT:SEA_LANTERN);
        base(p,0,h+39,0,3,3,1,tile);
        needle(p,0,h+39,0,3,6,tile,GOLD);
        p.post(0,h+39,0,h+45,GOLD);
        mast(p,0,h+46,0,5,true);
    }

    private static void stairs(Stonework p,int flights){
        for(int i=0;i<flights;i++){
            var q=p.facade(0,1+9*i,0,FACES[(4-i%4)%4]);
            for(int x=-4;x<=4;x++){
                int y=x+5;
                for(int z=5;z<=7;z++){
                    q.put(x,y-1,z,OAK);
                    q.stair(x,y,z,z==6?BIRCH_STAIRS:DARK_OAK_STAIRS,EAST);
                    q.box(x,y+1,z,x,y+4,z,AIR);
                }
                for(int z:new int[]{4,8}){
                    q.put(x,y,z,LOW);
                    q.put(x,y+1,z,SPRUCE_FENCE);
                    if(x==-2 || x==3)q.put(x,y+2,z,LANTERN);
                }
            }
            q.box(5,9,5,7,9,7,SPRUCE_PLANKS);
            q.box(5,10,5,7,13,7,AIR);
            q.put(4,9,4,GOLD);
        }
    }
}
