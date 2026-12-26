package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Gardens, shared wells, sewing porches and open street loggias.
 * A family garden leaves all four entry walks open to its old house. */
final class SmallGardens {
    private SmallGardens(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG;
    static Block color(Theme district){
        return switch(district){
            case IRONWORKS_NW -> BRICKS;
            case SCHOLARS_NE -> MINT;
            case MERCHANTS_SW -> TERRACOTTA;
            case MARITIME_SE -> DARK_PRISMARINE;
            default -> MID;
        };
    }

    private static void seat(Stonework p,int x,int z,Direction d){
        var a=p.facade(x,0,z,d);
        for(int j=-1;j<=1;j++)a.stair(j,1,0,SPRUCE_STAIRS,NORTH);
        for(int s:SIDES){
            a.put(2*s,1,0,OAK);
            a.put(2*s,2,0,s>0?POTTED_CORNFLOWER:LANTERN);
        }
        a.across(-1,2,-1,1,SPRUCE_FENCE);
        a.across(-1,1,-1,1,SPRUCE_PLANKS);
    }

    static void tree(Stonework p,int x,int z,Theme ward,int n){
        boolean blossom=ward==Theme.SCHOLARS_NE || n==2;
        Block twig=blossom?CHERRY_LOG:OAK_LOG;
        Block leaves=blossom?CHERRY_LEAVES:n==0?AZALEA_LEAVES:OAK_LEAVES;
        p.box(x-1,0,z-1,x+1,0,z+1,GRASS_BLOCK);
        for(int s:SIDES)for(int t:SIDES)p.put(x+s,1,z+t,s==t?AZURE_BLUET:RED_TULIP);
        int height=7+n;
        p.post(x,1,z,height,twig);
        for(int j=0;j<5;j++){
            int u=j==4?0:j<2?-2:2,v=j==4?0:j%2==0?-1:1;
            int top=height+(j==4?3:j==1?1:j==2?-1:0);
            p.rib(x,height-4,z,x+u,top-1,z+v,twig);
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=-1;dy<=2;dy++){
                if(dx*dx+dz*dz+dy*dy>6 || dy<0 && dx==0 && dz==0)continue;
                p.leaf(x+u+dx,top+dy,z+v+dz,(dx+dz*3+dy*2+j)%11==0?
                    FLOWERING_AZALEA_LEAVES:leaves);
            }
        }
        for(int t:SIDES)p.lamp(x+2*t,height-2,z+t,1,false);
    }

    private static void line(Stonework p,int z,Theme district,int trim){
        int y=trim==1?9:10;
        for(int i=-4;i<=4;i++)p.put(i,y,z,OathholdStreetscape.chainAxis(Direction.Axis.X));
        for(int s:SIDES)p.put(4*s,y,z,GOLD);
        if(trim==2){
            p.lamp(0,y-1,z,4,false);
            for(int s:SIDES){
                p.post(2*s,y-4,z,y-1,color(district));
                p.post(3*s,y-3,z,y-1,color(district));
                p.put(2*s,y-3,z,GOLD);
            }
        }else{
            Block dye=switch(district){
                case IRONWORKS_NW -> WOOL.red();
                case SCHOLARS_NE -> WOOL.cyan();
                case MERCHANTS_SW -> WOOL.magenta();
                default -> WOOL.blue();
            };
            p.box(-3,y-3,z,-2,y-1,z,trim==0?dye:WOOL.white());
            p.box(1,y-2,z,3,y-1,z,trim==1?dye:WOOL.white());
            p.put(2,y-3,z,trim==0?dye:WOOL.yellow());
            p.put(0,y-1,z,WOOL.lightGray());
        }
    }

    static void gardens(Stonework p,Theme district,int trim){
        Block brick=color(district);
        line(p,14,district,trim);
        for(int s:SIDES){
            var a=p.facade(s*17,0,-10,s>0?WEST:EAST);
            a.frame(-10,0,-3,10,3,brick);
            for(int t:SIDES){
                int x=t*6;
                a.box(x-3,0,-2,x+3,0,2,GRASS_BLOCK);
                for(int u=-3;u<=3;u++){
                    a.leaf(x+u,1,-2,AZALEA_LEAVES);
                    if(u%2==0)a.leaf(x+u,2,-2,FLOWERING_AZALEA_LEAVES);
                    a.put(x+u,1,-1,(u+trim)%2==0?BLUE_ORCHID:WHITE_TULIP);
                }
                if(t==s)tree(a,x,0,district,trim);
                else{
                    seat(a,x,0,SOUTH);
                    for(int j:SIDES){
                        a.put(x+j*3,1,1,CAULDRON);
                        a.put(x+j*3,2,1,OAK_FENCE);
                        a.put(x+j*3,3,1,LANTERN);
                    }
                }
            }
            // Short garden gate perpendicular to the two door alleys.
            for(int t:SIDES){
                a.post(t*2,1,-2,5,STRIPPED_SPRUCE_LOG);
                a.put(t*2,1,-2,brick);
                a.put(t*2,4,-2,GOLD);
            }
            a.across(-3,6,-2,3,brick);
            a.across(-1,7,-2,1,brick);
            a.lamp(0,5,-2,2,false);
        }
        for(int t:SIDES){
            p.along(t*3,0,6,20,brick);
            if(trim!=2)seat(p,t*3,13,t<0?EAST:WEST);
            else{
                p.along(3*t,0,9,16,GRASS_BLOCK);
                for(int j=9;j<=16;j++)p.leaf(3*t,1,j,j%4==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
        }
    }

    static void street(Stonework p,Theme district,int trim){
        Block accent=color(district);
        for(int s:SIDES){
            line(p,14*s,district,Math.floorMod(trim+s,3));
            p.along(s*3,0,-20,20,accent);
            p.across(-20,0,s*3,20,accent);
            for(int t:SIDES){
                p.put(s*3,0,t*3,CHISELED_STONE_BRICKS);
                seat(p,s*3,12*t,s<0?EAST:WEST);
            }
        }
        if(trim==0)tree(p,0,0,district,2);
        else{
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
                int r=Math.max(Math.abs(x),Math.abs(z));
                p.put(x,0,z,r==2?accent:r==0?SEA_LANTERN:MID);
                if(r<2)p.put(x,1,z,WATER);
                else p.put(x,1,z,Math.abs(x)+Math.abs(z)==4?accent:PALE);
            }
            if(trim==1){
                p.post(0,1,0,4,QUARTZ_PILLAR);
                base(p,0,4,0,1,1,1,MINT);
                p.put(0,5,0,GOLD);
                p.put(0,6,0,LIT);
                p.put(0,7,0,END_ROD);
            }else{
                for(int t:SIDES){
                    p.post(2*t,1,0,6,OAK);
                    p.put(2*t,4,0,GOLD);
                    p.lamp(t,5,0,2,false);
                    p.across(-2,6,0,2,OAK);
                    p.rib(3*t,6,-2,0,9,-2,accent);
                    p.rib(3*t,6,2,0,9,2,accent);
                }
                for(int x=-3;x<=3;x++)p.along(x,9-Math.abs(x),-1,1,accent);
                p.post(0,4,0,8,IRON_CHAIN);
                p.put(0,3,0,CAULDRON);
            }
        }
    }

    static void lodge(Stonework p,Theme district,int trim){
        Block accent=color(district);
        for(int t:SIDES){
            if(t>0 || trim==2)line(p,16*t,district,trim);
            p.across(-20,0,5*t,20,accent);
            p.along(3*t,0,-21,21,accent);
            for(int s:SIDES){
                int x=s*7,z=t*4;
                p.post(x,1,z,9,OAK);
                p.put(x,1,z,LOW);
                p.put(x,8,z,COPPER);
                p.rib(x,6,z,s*4,9,z,OAK);
                p.rib(x,6,z,x,9,t,OAK);
            }
            p.across(-8,9,t*4,8,OAK);
            p.along(t*7,9,-5,5,OAK);
            for(int x=-6;x<7;x+=4)p.lamp(x,8,t*4,3,false);
            p.across(-6,1,t*4,-3,OAK_PLANKS);
            p.across(3,1,t*4,6,OAK_PLANKS);
            p.put(3*t,2,4,LANTERN);
            p.put(-3*t,2,-4,POTTED_DANDELION);
            p.put(5*t,2,4,trim==0?CAKE:trim==1?LECTERN:FLOWER_POT);
            p.put(-5*t,2,-4,trim==0?MELON:trim==1?BOOKSHELF:LOOM);
        }
        for(int z=-5;z<=5;z++){
            int y=14-Math.abs(z);
            p.across(-8,y,z,8,Math.abs(z)==5?OAK:accent);
            for(int t:SIDES)p.put(t*8,y,z,GOLD);
            for(int x=-7;x<=7;x+=7)p.put(x,y+1,z,BRASS);
        }
        mast(p,0,15,0,7,true);
    }
}
