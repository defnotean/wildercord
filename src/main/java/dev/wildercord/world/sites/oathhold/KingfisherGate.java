package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

import static dev.wildercord.world.sites.oathhold.GuildForms.oval;
import java.util.List;

/** The old knife rack in Herring Hall has twelve places even when only
 * eleven crews come home. The little soup boat left from here.
 * Stand under a kingfisher's bill on the old towpath. Follow the fish
 * scales through to the quay or take the two stairs to the sail loft. */
final class KingfisherGate {
    private KingfisherGate(){}
    static final int X=634,Z=-242;
    private static final Block WALNUT=DARK_OAK_WOOD,PINE=STRIPPED_SPRUCE_LOG,DECK=SPRUCE_PLANKS,
        FEATHER=WOOL.cyan(),SHOULDER=WOOL.blue(),CHEST=WOOL.orange();
    static final CivicPlan PLAN=new CivicPlan(KingfisherGate::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(X-10,Z-18,X+10,Z+20))return;
        PLAN.place(c,X,0,Z);
        c.lecternBook(X-4,1,Z+3,EAST,"The Twelfth Boat","An apprentice",List.of(
            "Count the knives at the fish market. Eleven if a boat is still outside the gates. Twelve when the crews are safe at home.",
            "The last crew stayed out to guide a school ship through fog. A baker took them soup in a little boat. Her bread knife filled the last slot.",
            "We were twelve hungry children on that school ship. Nobody believed her when she said the boat had wings. So I came here to build her a pair."));
        c.lecternBook(X+4,10,Z+1,WEST,"The High Table","Quay register",List.of(
            "Start below the bird. A straight line east takes you into Herring Hall. West by the brick houses for the baths. Follow the silver fish south to the quay.",
            "We lay out the sail up here to dry. Don't stand on the threads. A single broken one makes a line of daylight right down the middle.",
            "Hear three of us tell the story. Find our bird on the map in your lantern register. Choose a workshop in each quarter. The big displays have white keys at both counters.",
            "Answer the apprentice to the north. Get the reply to the south. Touch the middle white key with your bare hand to start a lesson. Come back here with a hinge, a lamp, a wing and a keel.",
            "Put your hand on the grey stone in our table. Then take a feather, wait until you're falling and use it in the air. There's a spare seat. There always will be."));
    }
    private static void build(Stonework p){
        pavement(p);
        // Meet the raised wharf one course higher. The existing steps
        // start at 639, beyond the end of the central aisle.
        p.across(-2,0,20,4,ASHLAR);
        for(int u=-2;u<=4;u++)p.stair(u,1,20,STONE_BRICK_STAIRS,SOUTH);
        towpath(p);
        for(int s:SIDES){
            stairs(p,s);
            counter(p,s);
        }
        loft(p);
        bird(p);
    }
    private static void pavement(Stonework p){
        for(int v=-18;v<=19;v++)for(int u=-10;u<=10;u++){
            int x=abs(u),z=abs(v+13);
            Block tile=z<=3?(z==3?STRIPPED_OAK_WOOD:u%12==0?PINE:DECK):
                x<3?MID:x==3?BOND:x==4?BRASS:(u+v)%7==0?LOW:ASHLAR;
            if(v==-18)tile=u<=3?WALNUT:LOW;
            if(u>5 && z<=6)tile=z==6?PALE:z>3?BRICKS:(u+v)%5==0?BRICKS:MUD_BRICKS;
            if(x==4 && v%5==0)tile=LIT;
            p.put(u,0,v,tile);
        }
        for(int u=-5;u<=5;u++)for(int v=-5;v<=5;v++){
            int k=abs(u)+abs(v);
            if(k<=5)p.put(u,0,v-13,k==5?COPPER:k==4?BOND:k<=1?GOLD:k==3?TEAL:SKY);
        }
        p.put(0,0,-13,LIT);
        for(int v=-7;v<=19;v++){
            int h=floorMod(v+7,6),n=abs(h-2);
            p.put(0,0,v,h==2?LIT:h==5?BRASS:TEAL);
            for(int s:SIDES){
                p.put(s,0,v,h==0?GOLD:n<2?MINT:MID);
                p.put(2*s,0,v,h%3==0?COPPER:BOND);
                p.put(3*s,0,v,h==1?LIT:NIGHT);
            }
        }
    }

    // Water ends just north of this kerb. Two leaning spars and a
    // suspended dinghy over the steps, clear of the cross street.
    private static void towpath(Stonework p){
        for(int s:SIDES){
            int i=-3+s*6;
            p.post(i,1,-18,9,WALNUT);
            p.post(i,1,-18,2,LOW);
            p.put(i,3,-18,BRASS);
            p.put(i,9,-18,GOLD);
            p.put(i,10,-18,LANTERN);
            p.rib(i,5,-18,i-2*s,8,-18,PINE);
            p.put(i+s,1,-18,BARREL);
            p.put(i+s,2,-18,s<0?LANTERN:POTTED_BLUE_ORCHID);
            p.put(i-s,1,-18,PINE);
            p.put(i-2*s,1,-18,SPRUCE_FENCE);
            p.post(-3+3*s,6,-18,7,IRON_CHAIN);
        }
        p.across(-9,8,-18,3,WALNUT);
        for(int j=-4;j<=4;j++){
            int x=j-3,y=abs(j)>3?1:0;
            p.put(x,4+y,-17,DARK_OAK_PLANKS);
            if(abs(j)<4)p.put(x,3,-17,COPPER_ROSE);
            p.post(x,y+4,-18,y+5,abs(j)%2==0?TEAL:MINT);
            p.post(x,y+4,-16,y+5,abs(j)%2==0?TEAL:MINT);
            p.put(x,5+y,-16,BRASS);
            if(abs(j)>2)p.put(x,5+y,-17,PINE);
            if(j%2==0)p.put(x,2+y,-17,LANTERN);
            if(abs(j)==4)p.put(x,6,-17,GOLD);
        }
        for(int u:new int[]{-8,2}){
            p.post(u,1,-16,3,PINE);
            p.put(u,4,-16,SOUL_LANTERN);
            p.rib(u,2,-16,u,5,-17,WALNUT);
        }
        p.put(-3,5,-17,CAULDRON);
        p.across(-6,1,-18,0,SPRUCE_FENCE);
        p.post(-3,1,-18,2,PINE);
        p.put(-3,3,-18,LANTERN);
    }

    private static void stairs(Stonework p,int s){
        for(int i=0;i<9;i++){
            int v=16-i,y=1+i;
            for(int j=6;j<=8;j++){
                if(i>0)p.post(s*j,1,v,y-1,i%3==0?WALNUT:j==7?LOW:DECK);
                p.stair(s*j,y,v,SPRUCE_STAIRS,NORTH);
            }
            for(int j:new int[]{5,9}){
                p.post(s*j,1,v,y,j==9?LOW:WALNUT);
                p.put(s*j,y,v,BRASS);
                p.put(s*j,y+1,v,DARK_OAK_FENCE);
                if(i%4==0){
                    p.put(s*j,y+1,v,PINE);
                    p.put(s*j,y+2,v,LANTERN);
                }
            }
        }
        int x=s*8;
        p.post(x,1,18,2,BARREL);
        p.put(x,3,18,POTTED_RED_TULIP);
        p.put(s*9,1,18,SPRUCE_PLANKS);
        p.put(s*9,2,18,LANTERN);
        for(int i=1;i<=3;i++)p.stair(s*4,1,10+i,SPRUCE_STAIRS,s>0?EAST:WEST);
        p.post(s*4,1,10,4,WALNUT);
        p.put(s*4,5,10,LANTERN);
        p.put(s*4,1,14,DECK);
        p.put(s*4,2,14,POTTED_FERN);
    }

    private static void counter(Stonework p,int s){
        for(int v:new int[]{-8,-1,6}){
            for(int u:new int[]{5,9}){
                int x=s*u;
                p.post(x,1,v,9,WALNUT);
                p.post(x,1,v,2,LOW);
                p.put(x,3,v,COPPER);
                p.put(x,7,v,BRASS);
                p.rib(x,6,v,x-2*s,8,v,PINE);
            }
            p.lamp(s*5,7,v+1,3,s<0);
        }
        p.along(5*s,8,-8,6,WALNUT);
        for(int i=0;i<2;i++){
            int v=-5+i*7;
            for(int j=-2;j<=2;j++){
                p.post(9*s,1,v+j,5,DECK);
                p.post(9*s,2,v+j,4,abs(j)==2?PINE:s<0?BOOKSHELF:BARREL);
                p.put(s*6,1,v+j,abs(j)==2?WALNUT:DECK);
                int y=5+(j%2==0?0:1);
                p.across(min(s*4,s*6),6,v+j,max(s*4,s*6),j%2==0?WOOL.white():s<0?FEATHER:CHEST);
                p.put(4*s,y,v+j,j%2==0?WOOL.white():s<0?FEATHER:CHEST);
            }
            p.put(s*6,2,v+1,s<0?POTTED_FERN:LANTERN);
            p.put(s*6,2,v-2,s<0?SOUL_LANTERN:POTTED_RED_MUSHROOM);
            p.put(s*6,1,v,i==0?s<0?CARTOGRAPHY_TABLE:LOOM:s<0?SMITHING_TABLE:SMOKER);
            p.put(s*8,1,v-2,BARREL);
            p.put(s*8,2,v-2,s<0?LECTERN:CAKE);
            p.put(s*6,2,v+2,s<0?CANDLE:FLOWER_POT);
        }
        for(int v=-8;v<=6;v++)p.put(10*s,0,v,TEAL);
        p.put(s*9,1,-9,BARREL);
        p.put(s*9,2,-9,LANTERN);
        p.put(s*6,1,-9,PINE);
        p.put(s*6,2,-9,POTTED_BLUE_ORCHID);
    }

    private static void loft(Stonework p){
        for(int v=-8;v<=7;v++){
            for(int u=-9;u<=9;u++){
                int x=abs(u);
                p.put(u,9,v,x==9 || v==-8?WALNUT:x==5?BRASS:x==4?MINT:DECK);
                if(v==-8 || x==9)p.put(u,10,v,DARK_OAK_FENCE);
                if(x==4 && v%4==0)p.put(u,9,v,LIT);
            }
            if(v%7==-1 || v==6){
                p.across(-9,8,v,9,WALNUT);
                for(int s:SIDES){
                    p.rib(5*s,6,v,3*s,8,v,PINE);
                    p.rib(5*s,5,v,2*s,8,v,WALNUT);
                }
            }
            if(v%3==0)p.put(0,8,v,LIT);
        }
        for(int s:SIDES){
            for(int k=-8;k<=4;k+=6){
                p.post(7*s,10,k,14,PINE);
                p.put(7*s,11,k,BRASS);
                p.put(7*s,14,k,WALNUT);
                p.rib(7*s,12,k,4*s,15,k,PINE);
                p.across(min(5*s,9*s),14,k,max(5*s,9*s),WALNUT);
                p.lamp(6*s,14,k+1,2,false);
            }
            for(int j=0;j<=9;j++){
                int y=18-j/2;
                for(int v=-10;v<=5;v++){
                    boolean hem=v==-10 || v==5;
                    Block cloth=hem?TEAL:j==0?GOLD:j==9?MINT:
                        (abs(v)%3==0?WOOL.white():v<-3?CHEST:FEATHER);
                    p.put(s*j,y,v,cloth);
                    if(hem || v==-3 || j==9)p.put(s*j,y-1,v,j==9?TEAL:WALNUT);
                    if(j==9 && v%3==0)p.put(s*j,y-2,v,GOLD);
                }
            }
            p.post(4*s,10,7,13,WALNUT);
            p.put(4*s,13,7,LANTERN);
            p.put(3*s,10,7,SPRUCE_FENCE);
            p.put(5*s,10,7,SPRUCE_FENCE);
            p.post(s*9,10,-8,15,WALNUT);
            p.put(s*9,16,-8,LIT);
            p.post(s*9,17,-8,20,DARK_OAK_FENCE);
            for(int j=1;j<=4;j++){
                p.along(9*s,21-j/3,-8+j,-7+j,s<0?CHEST:FEATHER);
                p.put(9*s,20-j/3,-8+j,j==2?LIT:WOOL.white());
            }
            for(int k=0;k<3;k++){
                p.box(7*s,10,-6+k,7*s,10+k,-6+k,k==1?BARREL:BOOKSHELF);
                p.put(s*8,10,-6+k,WOOL.white());
            }
        }
        // Twelve silver pins and a four-colour working table. Leave
        // both aisles clear down to the parapet.
        p.box(-2,10,-4,2,10,0,WALNUT);
        for(int s:SIDES)for(int t:SIDES)p.put(s,10,-2+t,s<0?t<0?COPPER:TEAL:t<0?BOND:BRASS);
        p.put(0,10,-2,LODESTONE);
        for(int u=-1;u<=1;u++)for(int v:new int[]{0,-4})p.put(u,10,v,IRON_BLOCK);
        for(int v=-3;v<=-1;v++)for(int s:SIDES)p.put(s*2,10,v,IRON_BLOCK);
        for(int v=2;v<=7;v++){
            p.put(0,9,v,v%2==0?TEAL:LIT);
            for(int s:SIDES)p.put(s*2,9,v,v%3==0?BRASS:MINT);
        }
        for(int s:SIDES)p.put(s,10,7,SPRUCE_FENCE_GATE.defaultBlockState()
            .setValue(net.minecraft.world.level.block.FenceGateBlock.OPEN,true));
    }

    // Wings are pitched up and swept back. The bird is sighting a
    // silver shoal in the paving, head clear of the canopy.
    private static void bird(Stonework p){
        oval(p,0,19,-4,3,3,5,SHOULDER);
        oval(p,0,18,-6,3,2,4,CHEST);
        for(int s:SIDES){
            p.rib(s,18,-1,2*s,16,1,COPPER);
            for(int i=0;i<=6;i++){
                int x=3+i,y=19+(i+1)/2+i/4,z=-7+i;
                p.along(x*s,y,z,z+6,FEATHER);
                p.put(x*s,y,z,BOND);
                p.put(x*s,y,z+1,TEAL);
                for(int j=2;j<=5;j++){
                    int tail=z+2+j;
                    int h=y+j/3;
                    p.post(x*s,y,tail,h,j==2?SHOULDER:j==4?FEATHER:NIGHT);
                    if(j==5)p.put(x*s,h+1,tail,i%2==0?MINT:PALE);
                }
                p.put(x*s,y+1,z+1,i%2==0?TEAL:WATERGLASS);
                if(i==6)p.rib(s*9,y,z+1,10*s,y+3,z+6,NIGHT);
            }
            p.rib(s,19,-1,s*2,22,5,NIGHT);
            p.rib(s,20,-1,s*2,23,5,TEAL);
        }
        oval(p,0,20,-9,3,3,3,TEAL);
        oval(p,0,19,-10,2,2,2,CHEST);
        for(int s:SIDES){
            p.box(s*3-1,18,-10,s*3+1,21,-8,FEATHER);
            p.box(s*2-1,19,-11,s*2+1,20,-11,WHITE);
            p.post(s*2,20,-12,21,NIGHT);
            p.put(s*2,21,-12,LIT);
            p.put(s*3,20,-11,NIGHT);
            p.put(3*s,18,-10,WOOL.white());
            p.rib(s*3,21,-11,s*4,23,-6,SHOULDER);
            p.rib(s*2,22,-10,s*3,24,-6,MINT);
        }
        p.rib(0,23,-10,0,24,-5,FEATHER);
        p.box(-1,18,-13,1,19,-11,NIGHT);
        p.rib(0,18,-13,0,16,-17,GOLD);
        p.rib(0,19,-13,0,17,-17,NIGHT);
        p.put(0,16,-18,NIGHT);
    }
}
