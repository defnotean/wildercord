package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.TideLanding.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The three launches on the south quay. Local x runs along the slip,
 * local z faces the water. The empty space in the bow windows is for
 * the kingfisher and its line. */
final class RescueHouse {
    private RescueHouse(){}
    static final int QUAY=937,SOUTH_WATCH=171;
    static final Block RAIL=WARPED_FENCE,WALL=STRIPPED_WARPED_HYPHAE,
        EMBER=CONCRETE.orange(),RUSSET=RED_NETHER_BRICKS;
    static final CivicPlan PLAN=new CivicPlan(RescueHouse::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(916,136,952,209))return;
        PLAN.place(c);
        c.lecternBook(927,2,198,WEST,"Sunday at the Steps","Wren",List.of(
            "My first day here I threw the line at the nearest man's head. When I got it back there was a hat on the hook.",
            "Take the rod at the orange tile. Cast into each floating belt and reel in when the cork shines. Use the three short piers. Don't mind the gulls."));
        c.lecternBook(937,2,166,WEST,"The Fourth Mark","Head of the watch",List.of(
            "A little red sleeve hangs behind the board. On the night the chain fell I thought it was one of the practice flags. The first boat went by.",
            "The second boat was full. Someone in it gave up their seat. There's a space in every boat now, for whoever we haven't seen."));
        c.lecternBook(936,11,171,WEST,"A Small Thing","Kes Alder",List.of(
            "We put a tin whistle in the hem of her coat. We used to take it out before we went to bed. The neighbours made us.",
            "One note coming out of the dark, and I could have rowed to the other side of the world."));
        c.lecternBook(926,2,144,WEST,"When to Pull","Old Pen",List.of(
            "A pole in the middle, two oars on the outside. Watch their shoulders. If you pull early you get a great deal of air.",
            "Pitch your cast a little below the horizon. If you pass the float, look down further. Any rod will do. The belt shines when it's time to reel in."));
    }

    private static void build(Stonework base){
        var p=base.facade(QUAY,0,SOUTH_WATCH,WEST);
        slips(p);
        for(int s:SIDES)annex(p.facade(19*s,0,0,SOUTH),s);
        watch(p);
        crown(p);
        // The centre of the casting stage is open, even at high tide.
        p.put(-6,1,13,GOLD);
        p.put(-6,2,13,GLAZED_TERRACOTTA.orange());
        p.put(-6,3,13,LANTERN);
        p.put(-6,1,12,SEA_LANTERN);
        for(int u:new int[]{-27,27}){
            int v=u<0?11:10;
            p.put(u,1,v,LIT);
            p.post(u,2,13,4,WALL);
            p.put(u,5,13,LANTERN);
        }
    }

    private static void slips(Stonework p){
        for(int u=-30;u<=29;u++){
            int edge=max(0,abs(u)-25);
            for(int v=-11;v<=13;v++){
                if(v< -11+max(0,edge-1) || v>13-max(0,edge-3))continue;
                boolean rib=u%6==0 || v%6==0;
                if(rib)p.put(u,0,v,WOOD);
                p.put(u,1,v,v==9?u%5==0?LIT:BIRCH_PLANKS:rib?STRUT:DECK);
                if(u%6==0 && v%6==0 && v!=-6){
                    p.post(u,-7,v,0,WOOD);
                    p.put(u,0,v,TEAL);
                    for(int s:SIDES)p.rib(u,-3,v,u+s*2,-1,v,STRUT);
                }
            }
            if(edge<2)p.put(u,2,-11,RAIL);
            if(u>=29 || u==-30){
                for(int z=-7;z<=11;z++)if(u<0 || z<3 || z>11)p.put(u,2,z,RAIL);
                for(int z:new int[]{-7,0}){
                    p.post(u,-7,z,3,WALL);
                    p.put(u,4,z,GLOWSTONE);
                }
            }
        }
        for(int u=-25;u<=25;u++)if(abs(u)>4 && abs(abs(u)-18)>4){
            p.put(u,2,13,RAIL);
            if(u%7==0){
                p.post(u,2,13,3,WOOD);
                p.put(u,4,13,LANTERN);
            }
        }
        for(int i=-1;i<=1;i++){
            int b=i*18;
            for(int u=-4;u<=4;u++){
                p.along(b+u,0,13,17,STRUT);
                p.along(b+u,1,13,17,DECK);
                p.put(b+u,1,17,MINT);
                if(abs(u)==4){
                    p.post(b+u,-7,16,2,WALL);
                    p.put(b+u,3,16,BRASS);
                    p.put(b+u,4,16,LANTERN);
                    p.along(b+u,2,13,15,RAIL);
                }
            }
            p.put(b,1,16,GOLD);
            p.put(b,1,17,LIT);
            p.put(b,0,17,SEA_LANTERN);
            for(int s:SIDES){
                p.put(b+s,1,16,WHITE);
                p.put(b+s*2,1,15,WHITE);
                p.put(b+s*3,1,14,EMBER);
            }
        }
        for(int u=30;u<=38;u++){
            for(int v=3;v<=11;v++){
                p.put(u,0,v,STRUT);
                p.put(u,1,v,v==7?u%3==0?GOLD:BIRCH_PLANKS:DECK);
                if(v==3 || v==11){
                    p.put(u,2,v,RAIL);
                    if(u%4==1){
                        p.post(u,-7,v,3,WOOD);
                        p.put(u,4,v,LANTERN);
                    }
                }
            }
        }
        // Split arch and two signal flags over the passage from the quay.
        for(int s:SIDES){
            int v=7+s*4;
            p.post(35,2,v,11,WALL);
            p.put(35,6,v,GOLD);
            p.rib(35,6,v,35,9,7+s,BRASS);
            p.post(35,8,v+s,10,EMBER);
            p.put(35,12,v,GLOWSTONE);
        }
        p.along(35,10,2,12,TEAL);
        p.along(35,11,2,12,MINT);
        p.lamp(35,9,7,2,false);
    }

    private static void annex(Stonework p,int s){
        for(int v:new int[]{-8,-2,4}){
            p.across(-7,9,v,7,WALL);
            for(int u:new int[]{-7,7}){
                p.post(u,2,v,10,WOOD);
                p.put(u,2,v,PALE);
                p.put(u,4,v,COPPER);
                p.rib(u,6,v,u/2,9,v,STRUT);
                p.put(u,9,v,GOLD);
            }
            p.lamp(0,8,v,3,false);
        }
        p.box(-6,2,-8,6,8,-8,BOND);
        for(int u:new int[]{-4,0,4}){
            p.across(u-1,2,-7,u+1,WOOD);
            p.box(u-1,4,-8,u+1,6,-8,s<0?HONEY:WATERGLASS);
            p.put(u,7,-8,LIT);
            p.put(u,3,-7,s<0?u==0?LANTERN:FLOWER_POT:u==0?STONECUTTER:GRINDSTONE);
            if(u<=0)p.post(u+2,2,-8,8,STRUT);
        }
        // The soup kitchen has two open ends. The other shed
        // holds the practice spars and the captain's carpentry.
        for(int u:new int[]{-7,7}){
            p.box(u,9,-8,u,9,4,WOOD);
            p.post(u,2,0,5,BRICKS);
            p.put(u,6,0,COPPER);
            p.put(u,7,0,LANTERN);
            p.along(u,2,-7,-4,s<0?BRICKS:BARREL);
            if(s<0){
                p.put(u,2,-6,SMOKER);
                p.put(u,3,-5,CAULDRON);
            }else p.put(u,3,-5,STRIPPED_OAK_WOOD);
        }
        for(int u:new int[]{-4,4}){
            p.box(u-1,2,4,u+1,2,5,s<0?BIRCH_PLANKS:WOOD);
            p.put(u,3,4,s<0?CAKE:CRAFTING_TABLE);
            p.put(u-1,3,5,LANTERN);
            p.put(u+1,3,5,s<0?POTTED_POPPY:FLOWER_POT);
            p.rib(u,9,4,u,11,6,STRUT);
            p.lamp(u,9,6,4,false);
        }
        for(int u=-7;u<=7;u++){
            int h=10+(int)round(6.37*pow(1-abs(u)/8.,1.45));
            p.post(u,10,4,h,abs(u)==3?WALL:PALE);
            p.post(u,10,-8,h,WOOD);
        }
        ring(p,0,12,5,3,COPPER);
        for(int j:new int[]{-1,1})p.post(j*2,11,5,13,WHITE);
        p.box(-1,11,5,1,13,5,TEAL);
        p.put(0,12,5,LIT);
        roof(p,0,10,-9,6,9,7);
        for(int i:SIDES){
            p.post(i*6,12,-6,17,BRICKS);
            p.put(i*6,16,-6,GOLD);
            p.put(i*6,18,-6,BRICK_WALL);
        }
    }

    /** Curved tiled eaves with a turned-up foot on the four corners. */
    private static void roof(Stonework p,int x,int y,int back,int front,int w,int height){
        for(int i=-w;i<=w;i++){
            int from=y+(int)round(height*pow(max(0,w-abs(i)-1)/(double)w,1.43));
            int to=y+(int)round(height*pow((w-abs(i))/(double)w,1.43));
            for(int v=back;v<=front;v++){
                int edge=min(front-v,v-back);
                int up=max(0,abs(i)-w+2-edge);
                Block color=abs(i)==w || i==0?WALL:edge==0?MINT:edge%6==3?TEAL:DARK_PRISMARINE;
                p.post(x+i,from+up-1,v,to+up,v==front?BOND:DARK);
                p.post(x+i,from+up,v,to+up,color);
                if(edge==0){
                    p.put(x+i,from+up-1,v,BOND);
                    if(i%4==0 || abs(i)==w)p.put(x+i,to+up+1,v,GOLD);
                }
            }
        }
        for(int v:new int[]{back,front})for(int i:SIDES){
            p.post(x+i*w,y+3,v,y+4,BRASS);
            p.put(x+i*w,y+5,v,END_ROD);
            p.lamp(x+i*(w-1),y-1,v,4,false);
        }
        p.along(x,y+height+1,back,front,COPPER);
    }

    private static void watch(Stonework p){
        p.box(-10,2,-8,10,9,-8,BOND);
        p.box(-10,10,-8,10,10,6,DECK);
        for(int v:new int[]{-8,4})for(int u:new int[]{-10,-5,0,5,10}){
            if(v<0 || u!=0){
                p.post(u,2,v,18,WALL);
                p.put(u,2,v,LOW);
                p.put(u,3,v,BRASS);
            }
            p.put(u,9,v,GOLD);
            if(u>5)continue;
            p.box(u+1,11,v,u+4,18,v,BOND);
            p.box(u+1,12,v,u+4,16,v,v>0?FIREGLASS:PEARL);
            p.across(u+1,15,v,u+4,v<0?STRUT:COPPER);
            if(v<0)p.box(u+1,4,v,u+4,7,v,WATERGLASS);
            else{
                p.post(u+2,11,v,17,STRUT);
                p.put(u+3,17,v,LIT);
                p.put(u+2,11,5,LANTERN);
            }
        }
        for(int i:SIDES){
            int u=10*i;
            p.along(u,9,-8,4,WOOD);
            p.box(u,11,-7,u,18,3,PALE);
            p.box(u,12,-6,u,16,-1,WATERGLASS);
            p.post(u,11,-4,17,WALL);
            p.box(u,12,1,u,16,2,HONEY);
            p.along(u,15,-7,3,WOOD);
            p.post(u,2,-2,10,WOOD);
            p.across(-10,18,4,10,WALL);
            p.across(-10,18,-8,10,WALL);
            p.along(u,11,4,6,RAIL);
            p.rib(9*i,6,4,6*i,9,4,STRUT);
            p.rib(5*i,5,4,i,9,4,WOOD);
            p.rib(5*i,6,4,5*i,10,8,STRUT);
            p.lamp(i*7,9,6,4,false);
            p.post(i*9,2,4,4,RoyalMasonry.MID);
            p.put(i*9,5,4,BRASS);
            p.put(i*9,6,4,LANTERN);
            p.box(i*5-1,2,-3,i*5+1,2,0,WOOD);
            p.put(i*5,3,-2,CARTOGRAPHY_TABLE);
            p.put(i*5+1,3,-1,LANTERN);
            p.box(i*5-1,11,0,i*5+1,11,1,STRIPPED_BIRCH_LOG);
            p.put(i*5,12,1,LANTERN);
            p.lamp(i*6,17,1,3,false);
            p.put(i*6,10,0,LIT);
            p.put(i*8,10,-4,LIT);
        }
        p.across(-10,11,6,10,RAIL);
        p.across(-10,9,4,10,WOOD);
        p.across(-10,10,6,10,COPPER);
        // Single rise of nine stairs from north to south along the rear.
        for(int u=-7;u<=1;u++){
            for(int v=-7;v<=-6;v++){
                p.box(u,2,v,u,14,v,AIR);
                p.post(u,1,v,u+8,WOOD);
                p.stair(u,u+9,v,SPRUCE_STAIRS,EAST);
            }
            p.post(u,2,-5,u+9,STRUT);
            p.put(u,u+10,-5,BALUSTER);
        }
        p.across(-7,11,-5,1,RAIL);
        p.along(-8,11,-7,-5,RAIL);
        p.box(6,2,-7,9,2,-6,RoyalMasonry.MID);
        p.put(8,3,-6,LANTERN);
        p.box(5,11,-7,8,13,-7,BOOKSHELF);
        p.lamp(0,9,1,4,false);
        p.lamp(0,17,-3,3,false);
        p.put(0,10,1,LIT);
        p.box(0,12,4,0,16,4,TEAL);
        p.post(0,12,5,16,EMBER);
        p.put(0,17,5,GOLD);
    }

    private static void crown(Stonework p){
        p.box(-10,18,-8,10,18,4,STRUT);
        // Main eave swept over the timber balcony.
        for(int u=-12;u<=12;u++)for(int v=-10;v<=6;v++){
            int e=max(abs(u)-5,abs(v+2)-1);
            int hem=min(12-abs(u),8-abs(v+2));
            int lift=max(0,abs(u)+abs(v+2)-17);
            int y=19+(7-e)*(7-e)/9+lift;
            p.post(u,y-2,v,y-1,hem==0?BOND:WALL);
            p.put(u,y,v,hem==0 || abs(u)-4==abs(v+2)?MINT:DARK_PRISMARINE);
            if(lift==3)p.put(u,y+1,v,GLOWSTONE);
        }
        // Bright lookout with a square belt of open glass above
        // a shield the colour of the harbour's rescue coats.
        p.box(-6,23,-7,6,24,3,WOOD);
        for(int h=25;h<=31;h++)for(int v=-7;v<=3;v++)for(int u=-6;u<=6;u++){
            if(v!=-7 && v!=3 && abs(u)!=6)continue;
            boolean shaft=abs(u)==6 && (v==-7 || v==3 || v==-2) || u%3==0 && (v==-7 || v==3);
            p.put(u,h,v,h==25 || h==31?COPPER:shaft?WALL:h==29?BRASS:HONEY);
        }
        for(int i:SIDES){
            p.post(i*3,26,-1,30,GLOWSTONE);
            p.rib(i*4,17,4,i*4,20,9,WOOD);
            p.post(i*4,18,6,21,GOLD);
        }
        p.across(-5,20,9,5,WALL);
        p.across(-4,21,9,4,GOLD);
        p.put(0,20,9,SEA_LANTERN);
        // Close the through view under the ridge with a warm enamel
        // eye above the bird and a timber grille facing the wall.
        for(int u=-6;u<=6;u++){
            int cap=32+(int)round(8*pow((8-abs(u))/8.,1.43));
            for(int h=32;h<=cap;h++){
                int r=abs(u)+abs(h-34);
                p.put(u,h,-7,u%3==0?WALL:h%2==0?STRUT:WOOD);
                p.put(u,h,3,r==0?LIT:r==1?HONEY:r==2?GOLD:r==3?COPPER:PALE);
                if(r<=1)p.put(u,h,2,GLOWSTONE);
            }
        }
        p.across(-4,31,4,4,BRASS);
        for(int i:SIDES){
            p.put(2*i,34,4,GOLD);
            p.put(i,35,4,EMBER);
            p.put(i,33,4,EMBER);
        }
        p.put(0,36,4,GOLD);
        p.put(0,32,4,GOLD);
        roof(p,0,32,-9,5,8,8);
        for(int i:SIDES){
            p.post(i*7,33,3,37,BRASS);
            p.put(i*7,38,3,GOLD);
        }
        mast(p,0,40,-2,6,true);
    }
}
