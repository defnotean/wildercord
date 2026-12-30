package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** Enter the harbor on the ground floor of the Admiralty. Up above
 * are the piloting desk, relief map and the six seats on the board.
 * Local x runs north, positive z points out over the fleet. */
final class Admiralty {
    private Admiralty(){}
    private static final Block RAIL=DARK_OAK_FENCE;

    static void books(OathholdCanvas c){
        c.chest(518,2,0,EAST,OathholdSites.LOOT_MARKET,602L);
        c.lecternBook(522,2,-8,SOUTH,"The Six Moorings","Dock Clerk",List.of(
            "A good day for losing boats. The ward borrowed six and returned five. The sixth is still up on the roof of the flour house.",
            "The carpenter has given me a bill for taking it down. The warden asks if I can charge the party that took it up there."));
        c.lecternBook(511,14,0,EAST,"Pilot's Key","Pilot Marel",List.of(
            "Two lights. One cloud. A single kingfisher flying backwards in a gale. We have instruments for everything but that.",
            "Next time, watch the bird. The river was already turning under the wind. The red mark on my map belongs here on the land."));
        c.lecternBook(518,25,-7,EAST,"The Dry Papers","Admiral's Daughter",List.of(
            "My father put me on the chair and begged me to tell him why the ship had been left without an officer. I pointed to the water mark on his boots.",
            "He ordered a search for the tide records. The man who brought us the book had a dry coat. All twenty pages were clean."));
    }

    static void build(Stonework p){
        p.box(-25,1,-14,25,1,13,BOND);
        for(int d=-14;d<=13;d++){
            for(int s:SIDES){
                p.put(s*4,1,d,d%5==0?LIT:GOLD);
                p.put(s*5,1,d,MID);
            }
            if(d%5==0)p.across(-3,1,d,3,PALE);
        }
        for(int y:new int[]{13,24}){
            p.box(-24,y,-13,24,y,12,BIRCH_PLANKS);
            p.frame(-25,y,-14,25,13,LOW);
            for(int s:SIDES){
                p.along(6*s,y,-12,11,STRIPPED_DARK_OAK_LOG);
                p.along(5*s,y,-12,11,TEAL);
            }
        }
        for(int i:SIDES){
            var q=p.facade(0,0,i<0?-13:12,i>0?SOUTH:NORTH);
            q.box(-25,2,0,25,24,0,BOND);
            for(int s:SIDES){
                q.box(s*8-1,2,-1,s*8+1,24,2,PALE);
                q.post(s*8,4,3,23,QUARTZ_PILLAR);
                q.post(s*8,2,3,3,LOW);
                for(int y:new int[]{4,13,22})q.put(s*8,y,4,GOLD);
                banner(q,s*8,21,4,2,11,BLUE);
                for(int u:new int[]{12,18,24}){
                    int x=s*u;
                    arch(q,x,2,0,2,5,4,1,LOW,WHITE);
                    lancet(q,x,15,0,3,5,3,HONEY,LIT);
                    q.put(x,13,1,GOLD);
                    q.put(x,14,1,GRASS_BLOCK);
                    q.put(x,15,1,POPPY);
                    for(int side:SIDES)q.leaf(x+side,14,1,AZALEA_LEAVES);
                }
                q.across(Math.min(s*10,s*25),12,1,Math.max(s*10,s*25),PALE);
                q.across(Math.min(s*10,s*25),13,1,Math.max(s*10,s*25),WHITE);
            }
            arch(q,0,2,2,5,6,4,4,ASHLAR,WHITE);
            if(i>0){
                q.box(-6,14,-1,6,22,2,BLUE);
                wheel(q,0,18,2,4,8,false);
            }else lancet(q,0,15,0,5,5,4,WATERGLASS,LIT);
            q.across(-25,23,1,25,GOLD);
            q.across(-25,24,1,25,PALE);
            q.box(-6,13,-1,6,13,1,LOW);
            q.box(-5,2,-1,5,8,1,AIR);
        }
        for(int s:SIDES){
            var q=p.facade(25*s,0,0,s>0?EAST:WEST);
            q.box(-13,2,0,13,25,0,PALE);
            for(int i:new int[]{-7,0,7}){
                lancet(q,i,4,0,3,4,4,WATERGLASS,PEARL);
                lancet(q,i,15,0,3,4,4,HONEY,LIT);
            }
            for(int j=-12;j<=12;j++){
                int h=38-Math.abs(j);
                q.post(j,25,0,h,WHITE);
                q.put(j,h,1,GOLD);
            }
            wheel(q,0,30,0,5,6,true);
        }
        pitch(p.facade(0,0,0,EAST),0,25,26,-26,14,14,TEAL,MINT);
        for(int i:SIDES){
            var q=p.facade(0,0,i>0?12:-13,i>0?SOUTH:NORTH);
            gable(q,i>0);
        }
        for(int s:SIDES){
            turret(p,23*s,2,8,4,34,15,true);
            var q=p.facade(23*s,0,8,SOUTH);
            mast(q,0,51,0,5,true);
            q.box(-2,2,-4,2,7,0,AIR);
            q.box(-2,2,2,2,7,5,AIR);
            q.box(-2,1,-4,2,1,5,SPRUCE_PLANKS);
            q.box(-2,2,0,2,6,2,AIR);
            q.across(-4,9,0,4,STRIPPED_SPRUCE_LOG);
            q.lamp(0,8,0,2,false);
            q.put(-s,6,6,AIR);
            q.put(-s*6,18,-2,AIR);
        }
        interior(p);
        stairs(p);
    }

    private static void gable(Stonework q,boolean sea){
        for(int x=-12;x<=12;x++){
            int u=Math.abs(x);
            int height=52-2*((u+1)/2)*2;
            int depth=sea?2:0;
            q.box(x,24,-1,x,Math.max(25,height),depth,sea?SKY:MINT);
            if(height>=31){
                q.box(x,30,-6,x,height,-2,sea?SKY:MINT);
                q.along(x,29,-6,-1,STRIPPED_SPRUCE_LOG);
            }
            q.post(x,25,depth,Math.max(25,height-1),sea?BLUE:TEAL);
            q.post(x,Math.max(24,height-3),depth+1,height,WHITE);
            q.put(x,height+1,depth+1,CHISELED_QUARTZ_BLOCK);
            q.post(x,Math.max(26,height-3),-6,height,MINT);
            q.along(x,height,-6,depth,BOND);
            if(u%2==0 && x!=0){
                q.put(x,height+2,depth+1,GOLD);
                q.put(x,height+3,depth+1,END_ROD);
            }
        }
        mast(q,0,52,sea?2:0,5,true);
        if(!sea){wheel(q,0,35,1,7,10,true);return;}
        ring(q,0,43,3,2,GOLD);
        q.put(0,43,3,LIT);
        q.post(0,27,3,41,GOLD);
        q.post(0,29,4,40,BRASS);
        q.across(-4,39,3,4,GOLD);
        q.across(-4,38,3,4,BRASS);
        for(int s:SIDES){
            q.put(4*s,39,4,LIT);
            q.rib(0,28,3,5*s,30,3,GOLD);
            q.rib(5*s,30,3,8*s,34,3,GOLD);
            q.rib(1*s,29,3,6*s,32,3,BRASS);
            q.post(8*s,32,3,35,GOLD);
            q.put(7*s,34,3,GOLD);
            q.put(8*s,34,4,LIT);
            q.put(s,28,4,BRASS);
        }
        q.put(0,27,4,LIT);
    }

    private static void interior(Stonework p){
        for(int s:SIDES){
            for(int u:new int[]{-8,0,8}){
                int x=6*s;
                p.post(x,2,u,12,QUARTZ_PILLAR);
                p.put(x,2,u,PALE);
                p.put(x,11,u,GOLD);
                for(int t:SIDES){
                    p.rib(x+t,10,u,x+3*t,12,u,PALE);
                    p.rib(x,10,u+t,x,12,u+3*t,PALE);
                }
                p.post(7*s,14,u,23,STRIPPED_DARK_OAK_LOG);
                p.put(7*s,22,u,GOLD);
                p.rib(7*s,21,u,4*s,23,u,STRIPPED_SPRUCE_LOG);
            }
            int a=s*9;
            p.along(a,2,-6,-1,SPRUCE_PLANKS);
            p.put(a,2,-5,CARTOGRAPHY_TABLE);
            p.put(a,3,-6,LANTERN);
            for(int j=-6;j<=-4;j++)p.stair(7*s,2,j,DARK_OAK_STAIRS,s>0?WEST:EAST);
            for(int j=8;j<=9;j++)p.stair(5*s,2,j,DARK_OAK_STAIRS,s>0?EAST:WEST);
            p.put(a,3,-4,HEAVY_WEIGHTED_PRESSURE_PLATE);
            p.put(a,3,-1,POTTED_FERN);
            for(int j=-2;j<=2;j++){
                p.put(12*s+j,2,-10,BARREL);
                p.put(12*s+j,3,-10,j==0?LIT:j%2==0?BOOKSHELF:DARK_OAK_PLANKS);
            }
            p.box(4*s-1,14,-9,4*s+1,15,-9,BOOKSHELF);
            p.put(4*s,16,-9,LANTERN);
            p.box(9*s-1,14,-10,9*s+1,17,-10,BOOKSHELF);
            // Reading room, sea-facing pilot's desks and short pairs
            // under the landings. Keep the full perimeter of the map.
            p.across(4*s-2,14,9,4*s+2,SPRUCE_PLANKS);
            p.put(s,14,9,SPRUCE_PLANKS);
            p.put(2*s,14,9,CARTOGRAPHY_TABLE);
            p.put(4*s+1,15,9,LANTERN);
            p.put(2*s,14,-9,CARTOGRAPHY_TABLE);
            for(int j=1;j<=2;j++){
                p.stair(j*s,14,7,SPRUCE_STAIRS,NORTH);
                p.stair((j+1)*s,14,-7,SPRUCE_STAIRS,SOUTH);
                p.stair(7*s,14,j+1,SPRUCE_STAIRS,s>0?WEST:EAST);
                p.put(9*s,14,j+1,j==1?CARTOGRAPHY_TABLE:SPRUCE_PLANKS);
            }
            p.put(9*s,15,3,LANTERN);
            p.box(15*s-1,25,-9,15*s+1,25,8,BOOKSHELF);
            for(int t:new int[]{-8,-6,6,8}){
                p.post(15*s,26,t,27,BOOKSHELF);
                p.put(15*s,28,t,LANTERN);
            }
            // Leave a clerk's passage from the board to The Dry Papers.
            p.along(s*3,25,-6,-3,DARK_OAK_PLANKS);
            p.along(s*3,25,-1,6,DARK_OAK_PLANKS);
            // Each of the six officers has a place for a witness.
            // The clear footway at x=4 runs the length of the table.
            p.post(5*s,25,2,28,STRIPPED_DARK_OAK_LOG);
            p.along(5*s,28,-4,4,STRIPPED_DARK_OAK_LOG);
            p.put(5*s,28,-2,BRASS);
            p.post(5*s,29,-2,34,IRON_CHAIN);
            for(int k=-1;k<=1;k++){
                int z=4*k,clerk=z+(k<0?1:-1);
                p.put(s*3,26,z,HEAVY_WEIGHTED_PRESSURE_PLATE);
                p.stair(5*s,25,z,DARK_OAK_STAIRS,s<0?WEST:EAST);
                p.stair(5*s,25,clerk,DARK_OAK_STAIRS,s<0?WEST:EAST);
                p.put(5*s,28,z,GOLD);
                if(k!=-1)p.put(3*s,26,z+2,LANTERN);
            }
            for(var b:PilotChart.FLEET)if(s*b.south<0){
                int z=b.east<0?-3:b.east==1?-1:3;
                p.put(3*s,26,z,b.felt);
                p.put(5*s,29,z,b.original);
            }
            for(int j:new int[]{-6,6}){
                if(s>0)p.across(-14,32,j,14,STRIPPED_SPRUCE_LOG);
                p.rib(s*13,31,j,s*13,34,j/2,STRIPPED_SPRUCE_LOG);
                panier(p,8*s,31,j,3);
            }
        }
        for(int z:new int[]{-4,4}){
            panier(p,0,12,z,5);
            panier(p,0,23,z,5);
        }
        chart(p);
        p.put(-9,2,5,CARTOGRAPHY_TABLE);
        p.put(-9,3,5,LANTERN);
        p.put(0,2,-11,LIT);
        p.put(0,2,11,LIT);
    }

    // Relief of the harbor seen from above. Six hulls inside
    // the quays, two lamps, raised stone banks and one red line.
    private static void chart(Stonework p){
        // A standing visitor's eye is at 15.62. Sink the light box
        // into the deck so the far markers can be seen from the floor.
        p.frame(-5,14,-5,5,5,GOLD);
        for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){
            var b=(Math.abs(i)==4 || j==-4)?BOND:i==0 && j<3?BRASS:WATERGLASS;
            p.put(i,13,j,b==WATERGLASS?SEA_LANTERN:LOW);
            p.put(i,14,j,b);
        }
        for(var b:PilotChart.FLEET)p.put(-b.south,15,b.east,b.felt);
        p.put(1,14,3,LIT);
        p.put(4,14,4,SEA_LANTERN);
        p.across(-4,14,-4,4,REDSTONE_BLOCK);
    }

    private static void stairs(Stonework p){
        for(int s:SIDES){
            for(int j=1;j<=12;j++){
                int y=1+j,z=j-6;
                for(int u=-1;u<=1;u++){
                    int x=17*s+u;
                    p.post(x,1,z,y-1,LOW);
                    p.stair(x,y,z,u==0?POLISHED_DIORITE_STAIRS:STONE_BRICK_STAIRS,SOUTH);
                    p.box(x,y+1,z,x,y+4,z,AIR);
                }
                for(int u:SIDES){
                    p.put(17*s+u*2,y,z,PALE);
                    p.put(17*s+u*2,y+1,z,RAIL);
                }
            }
            for(int j=1;j<=11;j++){
                int y=13+j,z=9-j;
                for(int u=-1;u<=1;u++){
                    int x=11*s+u;
                    p.post(x,13,z,y-1,STRIPPED_SPRUCE_LOG);
                    p.stair(x,y,z,u==0?BIRCH_STAIRS:SPRUCE_STAIRS,NORTH);
                    p.box(x,y+1,z,x,y+4,z,AIR);
                }
                for(int u:SIDES){
                    p.put(11*s+u*2,y,z,DARK_OAK_PLANKS);
                    p.put(11*s+u*2,y+1,z,RAIL);
                }
            }
        }
    }
}
