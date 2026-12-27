package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.House;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Closed roofs on 15-block-wide shop houses. Keep the old party walls,
 * stairwells and gutters. No block projects into the lane at eye level. */
final class GableEnds {
    private GableEnds(){}
    private static final Block BEAM=STRIPPED_DARK_OAK_LOG;
    private record Trim(Block tile,Block stair,Block ridge,Block plaster,Block edge,Block pane,Block post,Block accent){}
    private static Trim trim(House h){
        return switch(h.theme()){
            case IRONWORKS_NW -> new Trim(DEEPSLATE_TILES,DEEPSLATE_TILE_STAIRS,POLISHED_BLACKSTONE,BRICKS,COPPER,FIREGLASS,
                POLISHED_BLACKSTONE_BRICKS,RED_NETHER_BRICKS);
            case SCHOLARS_NE -> new Trim(TEAL,CUT_COPPER_STAIRS.waxed().oxidized(),MINT,WHITE,BOND,WATERGLASS,
                QUARTZ_PILLAR,SKY);
            case MERCHANTS_SW -> new Trim(MANGROVE_PLANKS,MANGROVE_STAIRS,RED_NETHER_BRICKS,SMOOTH_SANDSTONE,
                BRASS,HONEY,BEAM,DYED_TERRACOTTA.pink());
            case MARITIME_SE -> new Trim(DARK_PRISMARINE,DARK_PRISMARINE_STAIRS,WARPED_PLANKS,CALCITE,
                MINT,WATERGLASS,BEAM,INDIGO);
            default -> throw new IllegalArgumentException();
        };
    }
    static int shape(House h){
        return Math.floorMod(h.roof().ordinal()+h.theme().ordinal()+(h.turn()<0?2:0),4);
    }
    static void draw(Stonework p,House h){
        var t=trim(h);
        int d=h.d();
        p.frame(-8,0,-d-1,8,d+1,t.post);
        for(int s:SIDES){
            for(int x=-6;x<=6;x+=3)p.corbel(x,0,s*(d+1),DARK_OAK_STAIRS,s>0?NORTH:SOUTH);
            for(int z=1-d;z<=d;z+=3)p.corbel(8*s,0,z,DARK_OAK_STAIRS,s>0?WEST:EAST);
        }
        switch(shape(h)){
            case 0->twins(p,t,d,h.floors());
            case 1->hip(p,t,d,h.floors());
            case 2->watch(p,t,d,h);
            default->glass(p,t,d,h.floors());
        }
    }

    private static void window(Stonework p,Trim t,int x,int y,int z){
        p.across(x-1,y,z,x+1,t.edge);
        for(int u=-1;u<=1;u++)p.post(x+u,y+1,z,y+2,u==0?LIT:t.pane);
        p.put(x,y+3,z,t.pane);
        for(int s:SIDES){
            p.post(x+2*s,y,z,y+2,t.post);
            p.put(x+s,y+3,z,t.post);
        }
        p.put(x,y+4,z,t.post);
        p.put(x,y+1,z+1,DARK_OAK_FENCE);
        p.across(x-1,y,z+1,x+1,t.ridge);
    }
    private static void pot(Stonework p,Trim t,int x,int z,int high){
        p.post(x,1,z,high-1,t.ridge);
        p.put(x,high-2,z,t.edge);
        p.put(x,high,z,CHISELED_STONE_BRICKS);
        p.put(x,high+1,z,BRICK_WALL);
        p.put(x,high+2,z,FLOWER_POT);
    }

    /** Pairs of narrow merchant gables sharing a single valley gutter. */
    private static void twins(Stonework p,Trim t,int d,int n){
        for(int s:SIDES){
            int center=s*4;
            int rise=(n==3?s<0:s>0)?2:0;
            for(int u=-4;u<=4;u++){
                int v=4-abs(u);
                int y=1+v*3/2+(rise*v)/4;
                int x=center+u;
                p.box(x,max(1,y-2),-d-1,x,y,d+1,t.tile);
                for(int f:SIDES){
                    p.post(x,1,d*f,y,abs(u)==3?t.post:t.plaster);
                    p.post(x,max(1,y-1),(d+1)*f,y,t.ridge);
                    if(v>1)p.put(x,y+1,(d+1)*f,t.edge);
                }
                for(int z=-d;z<=d;z++){
                    if(u==0)p.put(x,y+1,z,t.ridge);
                    else p.stair(x,y+1,z,t.stair,u>0?WEST:EAST);
                }
            }
            p.along(center,8+rise,-d,d,t.ridge);
            for(int j:SIDES){
                var face=p.facade(center,0,0,j>0?SOUTH:NORTH);
                window(face,t,0,1,d);
                face.put(0,6,d+1,t.accent);
                face.put(0,8+rise,d+1,GOLD);
                face.put(0,9+rise,d+1,n==2?LANTERN:POLISHED_BLACKSTONE_WALL);
            }
        }
        pot(p,t,-6,2-d,7+n);
    }

    private static void courses(Stonework p,Trim t,int d){
        // Cast-iron gutters and three different courses leading to a
        // ridge. Each subsequent course rests on the previous course.
        for(int k=0;k<=4;k++){
            int x=8-k,z=d+1-k,y=1+k;
            p.box(-x,y,-z,x,y,z,k==0 || k==4?t.ridge:t.tile);
            for(int s:SIDES){
                for(int i=1-x;i<x;i++)p.stair(i,y,z*s,t.stair,s>0?NORTH:SOUTH);
                for(int i=1-z;i<z;i++)p.stair(x*s,y,i,t.stair,s>0?WEST:EAST);
                for(int f:SIDES)p.put(x*s,y,z*f,t.edge);
            }
        }
    }
    /** Four-sided cap over the skylight and a pair of jutting dormers. */
    private static void hip(Stonework p,Trim t,int d,int n){
        courses(p,t,d);
        p.box(-3,6,-2,3,6,2,t.edge);
        for(int s:SIDES){
            p.across(-2,7,s*2,2,t.pane);
            for(int j:SIDES)p.post(s*3,7,j*2,8,t.post);
            p.along(s*3,7,-1,1,t.pane);
            p.put(0,7,2*s,LIT);
            var face=p.facade(0,0,(d-1)*s,s>0?SOUTH:NORTH);
            for(int x:new int[]{-4,4}){
                face.box(x-2,2,-1,x+2,4,0,t.plaster);
                window(face,t,x,2,0);
                for(int j:SIDES)for(int k=1;k<=2;k++){
                    face.along(x+j*k,6-k,-2,1,t.ridge);
                    face.put(x+j*k,6-k,1,t.edge);
                }
                face.along(x,6,-2,1,t.ridge);
            }
        }
        p.box(-4,8,-3,4,8,3,t.ridge);
        p.box(-3,9,-2,3,9,2,t.tile);
        p.box(-2,10,-1,2,10,1,t.edge);
        p.across(-1,11,0,1,t.ridge);
        if(n!=2){
            p.put(0,12,0,GOLD);
            p.put(0,13,0,LANTERN);
        }
    }

    /** A corner lantern tower and a lower, hipped kitchen roof. */
    private static void watch(Stonework p,Trim t,int d,House h){
        courses(p,t,d);
        p.box(-3,6,2-d,3,6,d-2,t.ridge);
        int s=h.floors()==3?1:-1;
        var b=p.facade(s*4,0,d-3,SOUTH);
        for(int j=1;j<=7;j++)octagon(b,0,j,0,3,1,j==6?t.edge:j==7?t.ridge:t.plaster);
        for(int i:SIDES){
            for(int v:SIDES){
                b.post(i*2,2,v*2,7,t.post);
                b.put(i*2,8,v*2,GOLD);
            }
            for(int x=-1;x<=1;x++){
                b.post(x,4,3*i,6,x==0?LIT:t.pane);
                b.post(i*3,4,x,6,x==0?LIT:t.pane);
            }
        }
        for(int k=0;k<4;k++)octagon(b,0,8+k,0,4-k,1,k==0?t.ridge:k==3?t.edge:t.tile);
        b.box(-2,8,-2,2,8,2,t.ridge);
        b.box(-1,9,-2,1,9,2,t.tile);
        b.box(-1,10,-1,1,10,1,t.tile);
        b.post(0,11,0,14,t.post);
        b.put(0,14,0,GOLD);
        b.put(0,15,0,LANTERN);
        for(int j=1;j<=3;j++){
            b.post(-j*s,12+(j%2),0,13+(j%2),j==3?t.edge:t.accent);
            b.put(-j*s,13,0,j==1?WHITE:t.accent);
        }
        pot(p,t,-4*s,1-d,8);
        pot(p,t,-4*s+2*s,1-d,7);
    }

    /** Top lights above the workbench. Tall opaque north pitch,
     * sun-facing strips of glass and a toothed copper ridge. */
    private static void glass(Stonework p,Trim t,int d,int n){
        for(int x=-8;x<=8;x++){
            int i=abs(x);
            int top=2+min(4,(8-i)*2);
            for(int z=-d-1;z<=d+1;z++){
                int edge=min(8-i,d+1-abs(z));
                int h=min(top,2+2*max(0,edge));
                Block pane=abs(z)<d-1 && (i==1 || i==2 || i==4 || i==5) && z%4!=0?t.pane:null;
                if(edge<2)p.post(x,1,z,h-1,edge==0?t.ridge:t.tile);
                if(pane!=null){
                    p.put(x,h-1,z,LIT);
                    p.put(x,h,z,pane);
                }else p.put(x,h,z,i%3==0?t.edge:t.ridge);
            }
        }
        p.along(0,7,1-d,d-1,t.edge);
        for(int s:SIDES){
            var g=p.facade(0,0,s*d,s>0?SOUTH:NORTH);
            g.box(-3,2,-1,3,5,0,t.plaster);
            window(g,t,0,2,0);
            for(int k=0;k<=3;k++){
                g.across(k-3,6+k,0,3-k,t.ridge);
                g.put(3-k,6+k,1,t.edge);
                g.put(k-3,6+k,1,t.edge);
            }
            g.put(0,7,1,LIT);
            g.put(0,10,0,n==3?GOLD:t.post);
            g.put(0,11,0,LANTERN);
        }
        for(int s:SIDES)pot(p,t,s*5,-d+1,6+(n+s)%3);
    }
}
