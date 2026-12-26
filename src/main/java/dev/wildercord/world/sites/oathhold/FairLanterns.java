package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Decorations that remain even when the lanterns have lifted off. */
final class FairLanterns {
    private FairLanterns(){}
    static final Block WOOD=STRIPPED_SPRUCE_LOG,EDGE=STRIPPED_DARK_OAK_LOG;
    static final Block RED=WOOL.red(),DYE=WOOL.cyan(),SILK=WOOL.white();

    static void strand(Stonework p,int u,int height,boolean crimson){
        for(int v:new int[]{8,18}){
            p.post(u,1,v,height,SPRUCE_FENCE);
            p.post(u,1,v,2,WOOD);
            p.put(u,1,v,LOW);
            p.put(u,height-1,v,GOLD);
            p.put(u,height+1,v,RED);
            p.put(u,height+2,v,LANTERN);
        }
        for(int i=-5;i<=5;i++){
            int y=height-2+(i*i+3)/12;
            int v=13+i;
            p.put(u,y,v,SPRUCE_FENCE);
            if(Math.abs(i)==3 || Math.abs(i)==5)p.put(u,y-1,v,SPRUCE_FENCE);
            if(i%3!=0)continue;
            p.put(u,y-1,v,IRON_CHAIN);
            p.put(u,y-2,v,(i==0)==crimson?SHROOMLIGHT:LIT);
            p.put(u,y-3,v,(i==0)==crimson?RED:BRASS);
            p.put(u,y-4,v,CRIMSON_FENCE);
        }
    }

    static void flags(Stonework p,int first,int last,int v,int h,Block cloth){
        int mid=(first+last)/2;
        int n=(last-first)/2;
        for(int i=first;i<=last;i++){
            int top=h+(int)Math.round(Math.pow((i-mid)/(double)n,2)*3);
            p.put(i,top,v,SPRUCE_FENCE);
            if((i-first)%4==0){
                boolean light=(i-first)%8==0;
                Block shade=light?SILK:cloth;
                p.post(i,top-2,v,top-1,shade);
                if(i>first)p.put(i-1,top-1,v,shade);
                if(i<last)p.put(i+1,top-1,v,shade);
            }else if((i-first)%4==2){
                p.lamp(i,top-1,v,1,false);
            }
        }
        for(int x:new int[]{first,last}){
            p.post(x,1,v,h+3,SPRUCE_FENCE);
            p.post(x,1,v,5,WOOD);
            p.put(x,5,v,GOLD);
            p.put(x,h+4,v,LANTERN);
        }
    }

    static void grove(Stonework p,int x,int z,int h,int seed){
        int r=3;
        base(p,x,1,z,r,r,2,RED_SANDSTONE_SLAB);
        base(p,x,1,z,2,2,1,GRASS_BLOCK);
        p.post(x,2,z,h,ACACIA_LOG);
        for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
            if(Math.abs(a)+Math.abs(b)>3 || a==0 && b==0)continue;
            int k=OathholdOrigin.hash(a+x,seed,b+z);
            if(k<26)p.leaf(x+a,2,z+b,FLOWERING_AZALEA_LEAVES);
            else p.put(x+a,2,z+b,k<47?POPPY:k<69?WHITE_TULIP:k<78?CORNFLOWER:ORANGE_TULIP);
        }
        for(var d:FACES){
            var a=p.facade(x,h,z,d);
            a.rib(0,-4,0,0,-2,2,ACACIA_LOG);
            a.put(0,-3,1,ACACIA_LOG);
            a.lamp(0,-3,2,1,false);
        }
        for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){
            int k=OathholdOrigin.hash(i,seed,j);
            int e=i*i+j*j;
            if(e>18 || e>11 && k<21)continue;
            int bottom=e>11?-1:-2;
            int top=e>9?1:e>4?2:3;
            for(int y=bottom;y<=top;y++){
                if(y==-2 && i*j==0 && e<=4)continue;
                int mix=OathholdOrigin.hash(i,seed+y,j);
                if(mix<11 && e>6)p.put(x+i,h+y,z+j,mix<4?SHROOMLIGHT:DYED_TERRACOTTA.orange());
                else p.leaf(x+i,h+y,z+j,mix<32?AZALEA_LEAVES:OAK_LEAVES);
            }
            if(e>=10 && k>86)p.put(x+i,h+bottom-1,z+j,SHROOMLIGHT);
        }
    }

    static void mooring(Stonework p,int sign){
        // The two corner intersections turn the footpath into a garden.
        for(int i=-9;i<=9;i++)for(int j=-9;j<=9;j++){
            int n=i*i+j*j;
            Block b=n<12?MINT:n<19?GOLD:n<46?BOND:n<58?TEAL:
                Math.abs(i)<4 || Math.abs(j)<4?BRICKS:PALE;
            if(n<=4)b=n==0?LIT:eastTrim(sign);
            p.put(i,0,j,b);
        }
        grove(p,5*sign,5,8,9);
        for(int x:new int[]{-8,8}){
            p.post(x,1,-8,7,WOOD);
            p.put(x,7,-8,GOLD);
            p.put(x,8,-8,LANTERN);
        }
        for(int i=3;i<=7;i++)p.stair(-8*sign,1,i,SPRUCE_STAIRS,sign<0?EAST:WEST);
        p.box(-1,1,-1,1,1,1,TEAL);
        p.put(0,2,0,GILDED_BLACKSTONE);
        p.put(0,3,0,LANTERN);
        for(var d:FACES){
            var a=p.facade(0,0,0,d);
            a.stair(0,1,2,PRISMARINE_BRICK_STAIRS,NORTH);
            a.put(0,2,1,GOLD);
        }
    }

    private static Block eastTrim(int sign){return sign<0?INDIGO:OrderKeep.MAROON;}
}
