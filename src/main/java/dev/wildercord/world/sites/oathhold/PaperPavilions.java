package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Two lantern workshops on the north bank. Face south so all the
 * coordinates are those of the street, including west and east.
 * Leave the steps clear on each bank and a passage on both sides
 * of the centre inlay. The paper screens below the eaves can turn. */
final class PaperPavilions {
    private PaperPavilions(){}
    private static final int[] SIDES={-1,1};
    static final Block STAR=GILDED_BLACKSTONE;
    static final Block EDGE=CUT_COPPER.waxed().oxidized();
    static void draw(Stonework p){
        for(int s:SIDES){
            var shop=p.facade(41*s,0,0,SOUTH);
            var scarlet=s<0;
            Block shade=scarlet?RED_NETHER_BRICKS:DARK_PRISMARINE;
            Block tile=scarlet?RED_SANDSTONE:PRISMARINE_BRICKS;
            Block cloth=scarlet?WOOL.red():WOOL.cyan();
            for(int u=-5;u<=4;u++)for(int z=-7;z<=7;z++){
                int x=s*u,a=abs(u),b=abs(z),k=a+b;
                if(u<=-3 && b>=7)continue;
                int r=a*a+b*b;
                Block stone=r<=6?SMOOTH_SANDSTONE:r<=10?shade:r<=13?tile:POLISHED_ANDESITE;
                if(b>=5 && a<=3)stone=(b==7 || a==3)?shade:STRIPPED_SPRUCE_LOG;
                if(k==0)stone=STAR;
                if(k==1)stone=CHISELED_COPPER.waxed().unaffected();
                if(k==2 && a*b==0)stone=OCHRE_FROGLIGHT;
                if(a==b && b>0 && b<4)stone=tile;
                if(a==3 && b==4)stone=CHISELED_TUFF_BRICKS;
                shop.put(x,1,z,stone);
            }
            for(int v:SIDES)booth(shop,s,v,shade,tile,cloth);
            // One deep central span. The top of the roof holds two
            // little gold windows, recognisable even from the bridge.
            for(int u:SIDES){
                int x=3*u;
                shop.along(x,9,-6,6,STRIPPED_DARK_OAK_LOG);
                for(int j=-2;j<=2;j++){
                    int h=abs(j)==2?9:10;
                    shop.put(x,h,j,EDGE);
                    if(j==0)shop.put(x,11,0,GOLD_BLOCK);
                }
                for(int v:SIDES){
                    shop.corbel(x,8,v*5,SPRUCE_STAIRS,v<0?SOUTH:NORTH);
                    shop.put(x,7,6*v,shade);
                    shop.put(x,8,6*v,GOLD_BLOCK);
                    shop.lamp(x,8,3*v,2,false);
                    shop.put(x,9,4*v,tile);
                    shop.put(x,10,4*v,SMOOTH_SANDSTONE_SLAB);
                }
            }
        }
    }
    private static void booth(Stonework p,int s,int v,Block shade,Block tile,Block cloth){
        int z=6*v;
        for(int u:SIDES){
            int x=u*3;
            p.post(x,2,z,3,CHISELED_TUFF_BRICKS);
            p.post(x,4,z,9,STRIPPED_MANGROVE_LOG);
            p.put(x,4,z,tile);
            p.corbel(u*2,7,z,SPRUCE_STAIRS,u<0?EAST:WEST);
            p.corbel(u*4,8,z,SMOOTH_SANDSTONE_STAIRS,u<0?WEST:EAST);
            p.put(x,5,7*v,OCHRE_FROGLIGHT);
            p.put(x,6,7*v,cloth);
            p.put(x,7,7*v,EDGE);
            p.put(x,8,7*v,SMOOTH_SANDSTONE_SLAB);
        }
        // The ink beds face each other across the lantern wheel.
        p.across(-2,2,z,2,SPRUCE_PLANKS);
        p.put(0,2,z,CHISELED_COPPER.waxed().unaffected());
        p.put(2*s,3,z,LANTERN);
        p.put(-2*s,3,z,scarletPot(s,v));
        p.across(-2,7,7*v,2,STRIPPED_MANGROVE_LOG);
        p.across(-3,8,z,3,STRIPPED_DARK_OAK_LOG);
        for(int i=-2;i<=2;i++){
            p.put(i,8,7*v,i==0?GOLD_BLOCK:i%2==0?cloth:WOOL.white());
            p.put(i,7,z,abs(i)==2?shade:SMOOTH_SANDSTONE);
            if(i!=0)p.put(i,6,7*v,i%2==0?cloth:WOOL.white());
        }
        p.post(0,3,7*v,5,STRIPPED_DARK_OAK_LOG);
        for(int t:SIDES){
            p.put(t*2,3,7*v,SPRUCE_FENCE);
            p.put(t*2,4,7*v,SPRUCE_FENCE);
            p.put(t,4,7*v,STAINED_GLASS.yellow());
            p.put(t,5,7*v,STAINED_GLASS.orange());
        }
        for(int i=-4;i<=4;i++){
            int k=abs(i);
            for(int r=-2;r<=2;r++){
                int w=(6+r)*v;
                int h=11-abs(r)+(k>=3?k-2:0);
                if(r==0){
                    p.put(i,h-1,w,shade);
                    p.put(i,h,w,k>=3?GOLD_BLOCK:EDGE);
                    if(k==4){
                        p.put(i,h+1,w,DARK_OAK_FENCE);
                        p.put(i,h+2,w,LANTERN);
                    }
                }else{
                    p.put(i,h-1,w,k==4?tile:STRIPPED_SPRUCE_LOG);
                    if(k==4 || abs(r)==2)p.put(i,h,w,EDGE);
                    else p.stair(i,h,w,DARK_PRISMARINE_STAIRS,r*v>0?NORTH:SOUTH);
                    if(k==4 && abs(r)==2)p.put(i,h+1,w,SMOOTH_SANDSTONE_SLAB);
                }
            }
        }
        // Two pendant blocks of warm glass under each leaf of roof.
        for(int x:SIDES){
            p.put(x*3,7,4*v,STRIPPED_SPRUCE_LOG);
            p.put(x*3,6,4*v,OCHRE_FROGLIGHT);
            p.put(x*3,5,4*v,shade);
        }
    }
    /** An old espalier against the fountain. Branches reach over the
     * water and frame the counter instead of filling the roof opening. */
    static void pruned(Stonework a,int sign){
        int x=sign*9,z=-7;
        boolean pink=sign<0;
        Block bark=pink?CHERRY_LOG:OAK_LOG;
        Block leaf=pink?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES;
        a.box(x-1,1,z-1,x+1,1,z+1,MOSS_BLOCK);
        a.frame(x-2,2,z-2,x+2,z+2,SMOOTH_SANDSTONE_SLAB);
        a.put(x-1,2,z+1,PINK_TULIP);
        a.put(x+1,2,z-1,ALLIUM);
        a.post(x,2,z,5,bark);
        a.post(x,5,z+1,7,bark);
        a.rib(x,6,z+1,x+sign*2,8,z+2,bark);
        a.rib(x,5,z,x-sign*2,6,z,bark);
        a.rib(x,5,z+1,x,6,z+4,bark);
        for(int k=0;k<3;k++){
            int u=x+sign*(k==0?-2:k==1?2:0),v=z+(k==0?0:k==1?2:4),h=k==1?9:7;
            for(int i=-2;i<=2;i++)for(int j=-1;j<=2;j++){
                int n=i*i+j*j;
                if(n>5)continue;
                a.leaf(u+i,h,v+j,leaf);
                if(n<3)a.leaf(u+i,h+1,v+j,leaf);
                if(n==5 || i==0 && j==1)a.leaf(u+i,h-1,v+j,leaf);
            }
        }
        a.lamp(x,5,z+3,1,false);
    }
    private static Block scarletPot(int s,int v){
        return v<0?(s<0?POTTED_POPPY:POTTED_CORNFLOWER):(s<0?POTTED_BAMBOO:POTTED_FERN);
    }
}
