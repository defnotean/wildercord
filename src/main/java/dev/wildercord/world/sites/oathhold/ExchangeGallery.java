package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The counting house is crossed by two streets. Sunlight through the
 * yellow windows reaches the weighing tables on the lower floor. */
final class ExchangeGallery {
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    private ExchangeGallery(){}

    static void hall(Stonework p){
        for(int x=-64;x<=64;x++)for(int z=-22;z<=22;z++){
            int u=Math.abs(x),v=Math.abs(z);
            Block b=((x+z)&1)==0?WHITE:MID;
            if(u<7 || v<4)b=Math.min(Math.abs(u-6),Math.abs(v-3))==0?BRASS:
                (x+z)%7==0?RED_NETHER_BRICKS:CONCRETE.red();
            if(v==5 || u==8)b=DARK;
            if((v==5 && u%6==0) || (u==8 && v%6==0))b=LIT;
            p.put(x,0,z,b);
            if(u>10 && (v>=8 || u>=49) && u<63 && v<=20){
                p.put(x,11,z,OAK);
                p.put(x,12,z,v==8 || v==19 || u==49 || u==11?GOLD:v==10?BLUE:BIRCH_PLANKS);
                if((u<49 && v==8) || u==11 || (u==49 && v<9))p.put(x,13,z,DARK_OAK_FENCE);
            }
        }
        for(int s:SIDES){
            var side=p.facade(63*s,0,0,s<0?WEST:EAST);
            ends(side);
            facade(p.facade(0,0,s*21,s<0?NORTH:SOUTH));
        }
        // Work from the finished gables, after the corner turrets.
        for(int s:SIDES)reveal(p.facade(63*s,0,0,s<0?WEST:EAST));
        pitch(p.facade(0,0,0,EAST),0,39,65,-65,23,23,BLUE,SKY);
        for(int x=24;x<=60;x+=12)for(int s:SIDES){
            p.box(s*x-1,36,-20,s*x+1,37,20,OAK);
            for(int t:SIDES){
                var g=p.facade(x*s,0,t*17,t<0?NORTH:SOUTH);
                g.box(-3,39,0,3,46,2,BOND);
                for(int j=-3;j<=3;j++)g.post(j,45,2,49-Math.abs(j),BOND);
                pitch(g,0,46,3,-6,4,6,TEAL,MINT);
                lancet(g,0,41,3,2,3,3,HONEY,LIT);
                g.put(0,50,4,GOLD);
                g.put(0,51,4,END_ROD);
            }
            panier(p,x*s,35,0,18);
            if(x==60)continue;
            for(int t:SIDES){
                p.rib(s*x,36,0,s*x,25,t*17,DARK_OAK_LOG);
                p.rib(s*x,35,0,s*x,24,t*17,COPPER);
                p.rib(s*x,25,17*t,x*s,37,17*t,OAK);
            }
        }
        for(int s:SIDES)for(int t:SIDES){
            for(int x:new int[]{14,34,48}){
                shaft(p,s*x,1,t*9,11,true);
                p.lamp(s*x,10,t*14,3,false);
            }
            counter(p.facade(24*s,0,10*t,t<0?SOUTH:NORTH),s*t>0);
            counter(p.facade(41*s,0,10*t,t<0?SOUTH:NORTH),s*t<0);
            for(int x:new int[]{21,31,42}){
                int u=s*x;
                p.across(u-2,13,10*t,u+2,DARK_OAK_PLANKS);
                p.put(u,14,10*t,CARTOGRAPHY_TABLE);
                p.put(u+1,14,10*t,SPRUCE_PRESSURE_PLATE);
                p.put(u-2,14,10*t,LANTERN);
                p.stair(u,13,11*t,SPRUCE_STAIRS,t<0?SOUTH:NORTH);
                p.put(u-2,13,9*t,BARREL);
            }
            for(int x:new int[]{55,60}){
                p.box(x*s-1,1,15*t-1,x*s+1,4,15*t+1,BOOKSHELF);
                p.put(x*s,5,15*t,LANTERN);
            }
            for(int z:new int[]{6,14}){
                // Retain the two lower courses of books below the
                // sills. The tall shelves fit between two windows.
                p.box(s*61,13,t*z-2,s*61,14,t*z+2,BOOKSHELF);
                if(z==6){
                    p.box(s*61,15,t*z-1,s*61,19,t*z+1,BOOKSHELF);
                    p.put(s*61,20,t*z,LANTERN);
                }
                p.put(s*60,13,t*z,CRAFTING_TABLE);
                p.put(s*60,14,t*z,LANTERN);
            }
        }
        readingRoom(p);
    }

    static void readingRoom(Stonework p){
        for(int s:SIDES){
            int x=61*s;
            Direction back=s>0?EAST:WEST;
            for(int z=-2;z<=2;z++)p.stair(x,13,z,SPRUCE_STAIRS,back);
            for(int t:SIDES){
                p.put(x,13,t*3,t<0?CARTOGRAPHY_TABLE:SMITHING_TABLE);
                p.put(x,14,t*3,LANTERN);
                for(int z=9;z<=10;z++)p.stair(x,13,t*z,SPRUCE_STAIRS,back);
                p.put(x,14,t*13,t<0?POTTED_BLUE_ORCHID:POTTED_FERN);
                // The four jewellers wait on the long landings, too
                // far from the end benches for a short work break.
                int z=19*t;
                for(int u=52;u<=54;u++)p.stair(s*u,13,z,SPRUCE_STAIRS,t<0?NORTH:SOUTH);
                p.put(51*s,13,z,BARREL);
                p.put(51*s,14,z,t<0?POTTED_FERN:POTTED_BLUE_ORCHID);
                p.put(55*s,13,z,CARTOGRAPHY_TABLE);
                p.put(56*s,13,z,OAK);
                p.put(56*s,14,z,LANTERN);
            }
        }
    }

    private static void reveal(Stonework q){
        // The roses project one block beyond a double wall. Preserve
        // the glass and all outer leading. Bring the brass rim inside.
        ring(q,0,42,-1,10,BRASS);
        for(int u=-9;u<=9;u++)for(int v=-9;v<=9;v++){
            if(u*u+v*v<=82)q.along(u,42+v,-1,0,AIR);
        }
        for(int i:new int[]{-12,0,12}){
            for(int u=-4;u<=4;u++){
                q.box(i+u,15,-1,i+u,23+profile(u,5,6),0,AIR);
            }
            mould(q,i,15,-1,5,9,6,PALE);
            q.across(i-4,14,-1,i+4,TEAL);
            if(i==0)continue;
            // On the street the glass sits one course further back.
            for(int u=-3;u<=3;u++)q.post(i+u,3,-1,6+profile(u,4,4),AIR);
            mould(q,i,3,-1,4,4,4,PALE);
        }
    }

    private static void facade(Stonework q){
        for(int s:SIDES){
            q.box(40*s-23,1,-1,40*s+23,39,0,BOND);
            for(int i=16;i<=64;i++){
                int x=i*s;
                for(int y:new int[]{1,2,10,11,12,13,35,36,37,38,39}){
                    Block b=switch(y){case 1,10,36->LOW;case 11,37->MID;case 12,38->GOLD;default->PALE;};
                    q.along(x,y,0,2,b);
                }
                q.put(x,39,2,i%4==0?BOND:DIORITE_WALL);
                if(i%4==0)q.put(x,40,2,i%8==0?GOLD:END_ROD);
            }
            for(int x=22;x<=58;x+=12){
                int i=x*s;
                arch(q,i,1,0,4,5,4,2,MID,WHITE);
                lancet(q,i,14,0,5,13,7,HONEY,FIREGLASS);
                mould(q,i,14,2,6,13,8,PALE);
                q.across(i-4,20,1,i+4,LOW);
                q.across(i-4,27,1,i+4,BRASS);
                q.put(i,32,2,LIT);
                q.put(i,36,2,CHISELED_QUARTZ_BLOCK);
                for(int a:SIDES){
                    q.post(i+2*a,14,1,31,PALE);
                    q.put(i+2*a,26,2,GOLD);
                    q.lamp(i+4*a,9,-2,4,false);
                }
            }
            for(int x=16;x<=64;x+=12){
                int i=x*s;
                shaft(q,i,1,1,11,false);
                q.post(i,11,3,36,QUARTZ_PILLAR);
                q.post(i,14,4,26,PALE);
                q.put(i,26,5,GOLD);
                q.put(i,27,5,LIT);
                q.put(i,37,3,CHISELED_QUARTZ_BLOCK);
                needle(q,i,37,2,2,7,BOND,PALE);
            }
            banner(q,52*s,33,5,2,16,BLUE);
            q.along(52*s,34,2,5,OAK);
            turret(q,64*s,0,0,4,43,19,false);
            banner(q,64*s,29,6,2,17,WOOL.red());
            q.along(64*s,30,4,6,OAK);
            flambeau(q,58*s,1,5);
        }
    }

    private static void ends(Stonework p){
        for(int x=-21;x<=21;x++){
            p.box(x,1,-1,x,60-Math.abs(x),0,BOND);
            p.post(x,58-Math.abs(x),1,61-Math.abs(x),PALE);
            p.put(x,12,1,TEAL);
        }
        arch(p,0,1,0,5,6,4,2,LOW,WHITE);
        wheel(p,0,42,1,10,12,true);
        for(int i:new int[]{-12,0,12}){
            lancet(p,i,15,1,5,9,6,PEARL,HONEY);
            if(i!=0){
                lancet(p,i,3,0,4,4,4,HONEY,LIT);
                p.post(i,31,1,42,QUARTZ_PILLAR);
                p.put(i,41,2,GOLD);
            }
        }
        for(int s:SIDES){
            shaft(p,7*s,1,2,12,true);
            p.post(7*s,13,3,29,TEAL);
            p.post(16*s,13,3,36,PALE);
            banner(p,16*s,33,4,2,16,BLUE);
        }
        mast(p,0,60,1,9,true);
    }

    private static void counter(Stonework p,boolean metal){
        p.box(-6,1,-1,6,1,1,DARK_OAK_PLANKS);
        p.across(-6,1,1,6,metal?TEAL:RED_NETHER_BRICKS);
        for(int s:SIDES){
            p.post(s*6,1,0,10,OAK);
            p.put(s*6,2,1,GOLD);
            p.put(s*5,2,0,LANTERN);
            p.put(s*3,2,0,metal?RAW_GOLD_BLOCK:BOOKSHELF);
            p.put(s*2,2,1,metal?HEAVY_WEIGHTED_PRESSURE_PLATE:OAK_PRESSURE_PLATE);
            p.put(s*4,1,-4,BARREL);
            p.put(s*4,2,-4,metal?GOLD:BOOKSHELF);
            p.stair(3*s,1,4,DARK_OAK_STAIRS,NORTH);
            p.along(4*s,8,0,2,OAK);
        }
        p.put(0,2,0,metal?LIGHT_WEIGHTED_PRESSURE_PLATE:FLOWER_POT);
        for(int x=-6;x<=6;x++){
            var b=x%2==0?WOOL.white():metal?WOOL.cyan():WOOL.red();
            p.along(x,8,0,1,b);
            p.along(x,7,2,3,b);
            if(x%2!=0)p.put(x,6,3,b);
        }
    }

    static void stairs(Stonework p){
        for(int s:SIDES){
            for(int j=1;j<=12;j++){
                int z=j-12;
                for(int x=52;x<=56;x++){
                    p.post(s*x,Math.max(1,j-2),z,j-1,OAK);
                    p.stair(s*x,j,z,SPRUCE_STAIRS,SOUTH);
                    p.post(s*x,j+1,z,21,AIR);
                }
                for(int x:new int[]{51,57}){
                    p.put(x*s,j,z,j%4==3?BRASS:OAK);
                    p.put(x*s,j+1,z,DARK_OAK_FENCE);
                }
            }
            p.box(54*s-3,12,1,54*s+3,12,4,BIRCH_PLANKS);
            for(int t:SIDES){
                for(int i=1;i<=28;i++){
                    int x=s*(48-i),y=12+i;
                    for(int z=15;z<=17;z++){
                        p.post(x,Math.max(13,y-2),z*t,y-1,OAK);
                        p.stair(x,y,z*t,z==16?BIRCH_STAIRS:DARK_OAK_STAIRS,s<0?EAST:WEST);
                        p.post(x,y+1,z*t,y+5,AIR);
                    }
                    for(int z:new int[]{14,18}){
                        p.put(x,y,z*t,OAK);
                        p.put(x,y+1,z*t,DARK_OAK_FENCE);
                        if(i%7==4)p.put(x,y+2,z*t,LANTERN);
                    }
                }
                for(int x=14;x<=19;x++){
                    p.box(s*x,39,16*t-2,s*x,40,16*t+2,BIRCH_PLANKS);
                    p.box(s*x,41,16*t-1,s*x,46,16*t+1,AIR);
                    for(int b:new int[]{14,18})p.put(s*x,41,b*t,DARK_OAK_FENCE);
                }
            }
        }
        railLamps(p);
    }

    static void railLamps(Stonework p){
        for(int s:SIDES)for(int x:new int[]{51,57}){
            for(int j=3;j<=11;j+=4)p.put(s*x,j+2,j-12,LANTERN);
        }
    }
}
