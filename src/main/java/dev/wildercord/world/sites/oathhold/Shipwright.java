package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.ShipRegister.*;

/** Frames, trim and companionways. The breadth and sheer change with
 * the rig. The waterline is between -1 and 0. The occupied hold sits
 * above it so it never needs a late fill or a drain across a chunk. */
final class Shipwright {
    private Shipwright(){}
    static final Block MAST=DARK_OAK_LOG, OAK=STRIPPED_DARK_OAK_LOG, BOARD=DARK_OAK_PLANKS;
    static final Block ROPE=SPRUCE_FENCE, LINE=DARK_OAK_FENCE, DECK=SPRUCE_PLANKS;
    static final Block RED=RED_NETHER_BRICKS, PURPLE=CONCRETE.purple();

    static Block wood(ShipRegister f){
        return switch(f){
            case PEARL_HART -> WHITE;
            case GREEN_BELL -> STRIPPED_SPRUCE_LOG;
            case FIRE_SALT -> STRIPPED_MANGROVE_LOG;
            case SCARLET_KITE -> POLISHED_BLACKSTONE_BRICKS;
            case TWILIGHT_SCHOOL -> OAK;
            case SUN_CROWN -> BOARD;
        };
    }

    static Block broadside(ShipRegister f){
        return switch(f){
            case PEARL_HART -> TEAL;
            case GREEN_BELL -> DARK_PRISMARINE;
            case FIRE_SALT -> RED;
            case SCARLET_KITE -> RED;
            case TWILIGHT_SCHOOL -> PURPLE;
            case SUN_CROWN -> BLUE;
        };
    }

    static Block edge(ShipRegister f){
        return switch(f){
            case PEARL_HART -> WHITE;
            case GREEN_BELL -> STRIPPED_OAK_LOG;
            case SCARLET_KITE -> CONCRETE.red();
            default -> GOLD;
        };
    }

    static int width(ShipRegister f,int x){
        double t=Math.abs(x)/(double)f.length;
        double shape=switch(f){
            case GREEN_BELL -> x<0?.43:.84;
            case FIRE_SALT -> .89;
            case PEARL_HART -> x<0?.58:.94;
            default -> x<0?.45:.88;
        };
        double exponent=f==FIRE_SALT?2.8:f==PEARL_HART?2.6:3.25;
        return Math.max(1,(int)Math.round(f.beam*(1-shape*Math.pow(t,exponent))));
    }

    private static int rise(ShipRegister f,int x){
        if(x<=-18)return f.stern;
        if(x>=19)return f.bow;
        return f.deck;
    }

    static void hull(Stonework p,ShipRegister f){
        for(int x=-f.length;x<=f.length;x++){
            int w=width(f,x),h=rise(f,x);
            int sweep=Math.max(0,Math.abs(x)-(f.length-10));
            int rail=h+sweep*sweep/(x<0?42:26);
            // Tumblehome below the painted gunwale, projecting wale,
            // pale upper rim, and curved sheer at the two ends.
            for(int y=-5;y<=rail;y++){
                int k=Math.max(1,w-(y>=1?0:y>=-1?1:y>=-3?3:5));
                Block b=y<0?DARK:y==0?OAK:y==1?DECK:y==h?DECK:wood(f);
                p.along(x,y,-k,k,b);
                for(int s:SIDES){
                    Block outside=y==rail || y==1?edge(f):y==rail-1 || y==h-2?broadside(f):y<=0?OAK:wood(f);
                    p.put(x,y,s*k,outside);
                    if(y==rail)p.put(x,y,s*(k+1),edge(f));
                    if(y==h-2 && y>1)p.put(x,y,s*(k+1),broadside(f));
                }
            }
            if(Math.abs(x)<=21){
                int room=Math.max(6,w-2);
                p.box(x,2,-room,x,f.deck-1,room,AIR);
                if(x%4==0)for(int s:SIDES){
                    int y=f==FIRE_SALT?3:4;
                    p.along(x,y,Math.min(w*s,(w-1)*s),Math.max(w*s,(w-1)*s),HONEY);
                    p.put(x,y,(w-1)*s,LIT);
                    if(f.deck>=7){
                        p.put(x,y+1,w*s,OAK);
                        p.put(x,y-1,w*s,OAK);
                        p.put(x,y+1,(w+1)*s,boardPort(f));
                        p.put(x,y-1,(w+1)*s,boardPort(f));
                    }
                }
            }
            for(int s:SIDES){
                int z=w*s;
                if(x%5==0){
                    p.put(x,rail+1,z,OAK);
                    p.put(x,rail+2,z,x%10==0?LANTERN:edge(f));
                }else p.put(x,rail+1,z,f==PEARL_HART?BIRCH_FENCE:DARK_OAK_FENCE);
                if(h>f.deck+4 && Math.floorMod(x,4)==0){
                    p.put(x,f.deck+2,z,LIT);
                    p.put(x,f.deck+3,z,HONEY);
                    p.put(x,f.deck+4,z,edge(f));
                }
                if(x==f.length-1 || x==1-f.length)p.post(x,0,z,rail+1,edge(f));
            }
            p.put(x,-6,0,MAST);
        }
        for(int x:new int[]{-f.length,f.length})for(int i=0;i<6;i++){
            int y=rise(f,x)+Math.max(0,2-i);
            p.post(x+(x<0?-i:i),2*i-3,0,y,OAK);
            p.put(x+(x<0?-i:i),y,0,edge(f));
        }
        hold(p,f);
    }

    private static Block boardPort(ShipRegister f){
        return f==SCARLET_KITE || f==SUN_CROWN?POLISHED_BLACKSTONE_SLAB:edge(f);
    }

    private static void hold(Stonework p,ShipRegister f){
        p.box(-20,1,-5,20,1,5,BIRCH_PLANKS);
        p.across(-20,1,0,20,OAK);
        for(int s:SIDES){
            for(int x=-18;x<=2;x+=4){
                p.post(x,2,s*5,f.deck-1,MAST);
                p.put(x,2,s*4,BARREL);
                p.put(x,3,s*4,x%8==-6?FLOWER_POT:LANTERN);
                if(f.deck>5)p.lamp(x,f.deck-1,s*3,2,false);
            }
            for(int x:new int[]{4,8,12,16}){
                Block b=switch(f){
                    case SUN_CROWN -> x==16?RAW_GOLD_BLOCK:IRON_BLOCK;
                    case PEARL_HART -> x==8?BOOKSHELF:BIRCH_PLANKS;
                    case GREEN_BELL -> HAY_BLOCK;
                    case TWILIGHT_SCHOOL -> x==8?LAPIS_BLOCK:AMETHYST_BLOCK;
                    case SCARLET_KITE -> x==12?MELON:RED_NETHER_BRICKS;
                    case FIRE_SALT -> x==12?CALCITE:SMOOTH_BASALT;
                };
                p.box(x-1,2,s*5-1,x+1,3,s*5+1,b);
                p.put(x,4,s*5,x%8==0?LANTERN:BARREL);
            }
            p.box(19,2,s*4-1,20,3,s*4+1,BARREL);
            p.put(19,3,s*3,CRAFTING_TABLE);
            p.put(19,4,s*3,LANTERN);
        }
        p.post(-20,2,0,3,FURNACE);
        p.put(-20,4,0,LANTERN);
        p.put(-19,2,1,CRAFTING_TABLE);
        p.put(-19,2,-1,SMOKER);
        for(int x:new int[]{-16,-8,0,10,17})p.put(x,1,0,LIT);
    }

    static void house(Stonework p,ShipRegister f){
        // A stern cabin opens directly onto the working deck. A
        // shorter version on the longship shelters the spare oars.
        int back=-Math.min(29,f.length-5),w=f.beam-4;
        p.box(back,f.deck+1,-w,-18,f.stern-1,w,AIR);
        p.box(-18,f.deck+1,-w,-18,f.stern-1,w,wood(f));
        p.box(-18,f.deck+1,-1,-18,Math.min(f.stern-1,f.deck+5),1,AIR);
        for(int s:SIDES){
            p.post(-18,f.deck+1,2*s,f.stern-1,OAK);
            p.put(-18,f.deck+1,2*s,edge(f));
            for(int x=back+1;x<-18;x++){
                int u=width(f,x);
                if(x%4==0){
                    p.post(x,f.deck+1,s*w,f.stern-1,OAK);
                }else{
                    for(int z=w;z<=u;z++){
                        p.post(x,f.deck+1,z*s,f.stern-1,AIR);
                        p.put(x,f.deck+1,z*s,wood(f));
                    }
                    p.post(x,f.deck+2,u*s,f.stern-1,HONEY);
                    p.put(x,f.deck+2,(u-1)*s,x%2==0?LIT:HONEY);
                }
            }
            for(int x=-12;x<=12;x+=6){
                int z=s*(width(f,x)-2);
                if(x==6 && s==f.berth())continue;
                p.put(x,f.deck+1,z,BARREL);
                p.put(x,f.deck+2,z,x==0?LANTERN:ROPE);
            }
            if(f.deck>5){
                p.box(back,f.deck+1,4*s-1,back,f.stern-1,4*s+1,BOOKSHELF);
                p.put(back+1,f.deck+1,4*s,BARREL);
                p.put(back+1,f.deck+2,4*s,LANTERN);
                p.stair(-21,f.deck+1,3*s,DARK_OAK_STAIRS,EAST);
                p.lamp(-21,f.stern-1,2*s,2,false);
            }
            p.put(25,f.bow+1,4*s,BARREL);
            p.put(25,f.bow+2,4*s,LANTERN);
        }
        p.box(back+1,f.deck+1,-1,back+2,f.deck+1,1,DARK_OAK_PLANKS);
        p.put(back+2,f.deck+2,0,CARTOGRAPHY_TABLE);
        p.along(-19,f.stern,-5,5,edge(f));
        p.along(20,f.bow,-5,5,edge(f));
        p.put(-19,f.stern+1,4,OAK);
        p.put(-19,f.stern+2,4,BELL);
        p.put(-20,f.stern+1,4,CRAFTING_TABLE);
    }

    static void ladders(Stonework p,ShipRegister f){
        for(int s:SIDES){
            int n=s*6;
            for(int y=f.deck+1;y<=f.stern;y++){
                int x=-17+(f.stern-y);
                for(int z=n-1;z<=n+1;z++){
                    p.post(x,f.deck,z,y-1,BOARD);
                    p.stair(x,y,z,DARK_OAK_STAIRS,WEST);
                    p.post(x,y+1,z,y+4,AIR);
                }
                p.put(x,y,n+2*s,OAK);
                p.put(x,y+1,n+2*s,ROPE);
            }
            for(int y=f.deck+1;y<=f.bow;y++){
                int x=18-(f.bow-y);
                for(int z=n-1;z<=n+1;z++){
                    p.post(x,f.deck,z,y-1,BOARD);
                    p.stair(x,y,z,DARK_OAK_STAIRS,EAST);
                    p.post(x,y+1,z,y+4,AIR);
                }
                p.put(x,y,n+2*s,OAK);
                p.put(x,y+1,n+2*s,ROPE);
            }
            for(int x:new int[]{-18,19}){
                int y=x<0?f.stern:f.bow;
                p.box(x,y,n-1,x,y,n+1,DECK);
                p.box(x,y+1,n-1,x,y+4,n+1,AIR);
                p.put(x,y+1,n+2*s,OAK);
                p.put(x,y+2,n+2*s,LANTERN);
            }
        }
        // A screened hatch with the lower landing toward the stern.
        for(int i=2;i<=f.deck;i++){
            for(int z=-1;z<=1;z++){
                p.post(i,2,z,i-1,OAK);
                p.stair(i,i,z,SPRUCE_STAIRS,EAST);
                p.post(i,i+1,z,f.deck+4,AIR);
            }
            for(int s:SIDES)p.put(i,f.deck+1,s*2,DARK_OAK_FENCE);
        }
        p.box(1,2,-1,1,4,1,AIR);
        p.along(1,f.deck+1,-2,2,DARK_OAK_FENCE);
        p.box(f.deck+1,f.deck+1,-1,f.deck+1,f.deck+3,1,AIR);
    }

    static void bridge(Stonework p,ShipRegister f){
        int d=f.berth();
        for(int i=f.beam-1;i<f.bridge();i++){
            int z=i*d;
            int h=Math.min(f.deck,Math.max(1,f.deck+6+f.beam-i));
            boolean step=h>1 && i>=f.beam+6;
            for(int x=3;x<=9;x++){
                boolean edge=x==3 || x==9;
                if(i>=f.beam+2)p.put(x,h-1,z,BOARD);
                if(step && !edge)
                    p.stair(x,h,z,SPRUCE_STAIRS,d<0?SOUTH:NORTH);
                else p.put(x,h,z,edge?OAK:x==6?BIRCH_PLANKS:DECK);
                p.post(x,h+1,z,h+4,AIR);
                if(edge){
                    p.put(x,h+1,z,DARK_OAK_FENCE);
                    if(i%9==4){
                        p.post(x,-7,z,h+1,MAST);
                        p.put(x,h+2,z,LANTERN);
                    }
                }
            }
        }
        // Stand above the quay and the deck with neither a gap nor
        // an extra rung at the point where the two builders meet.
        for(int i=f.bridge()-1;i<=f.bridge()+1;i++){
            p.box(4,1,i*d,8,1,i*d,DECK);
            p.box(4,2,i*d,8,6,i*d,AIR);
        }
        p.box(4,f.deck+1,(f.beam-2)*d,8,f.deck+4,(f.beam-2)*d,AIR);
        p.box(4,f.deck+1,(f.beam-3)*d,8,f.deck+4,(f.beam-3)*d,AIR);
        ShipColours.place(p,f);
    }
}
