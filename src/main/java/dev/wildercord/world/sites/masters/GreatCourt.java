package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Foundations and masonry shared by the great schools. Local z increases
 * toward the mountainside. The inner school sits at (0,0,0). */
abstract class GreatCourt {
    final SchoolPlan.Drawing land;
    final SchoolPlan.Stone stone;
    final Stonework p;

    static final Block BRASS=CUT_COPPER.waxed().exposed();
    static final Block BRONZE=CUT_COPPER.waxed().weathered();
    static final Block VERDIGRIS=CUT_COPPER.waxed().oxidized();
    static final Block AMBER=HONEYCOMB_BLOCK;
    static final Block SLATE=DEEPSLATE_TILES;
    static final Block TILE=DEEPSLATE_TILE_STAIRS;
    static final Block TUSK=BONE_BLOCK;
    static final Block WOOD=STRIPPED_DARK_OAK_LOG;
    static final Block NIGHT=POLISHED_BLACKSTONE_BRICKS;
    static final Block SCALE=RED_NETHER_BRICKS;
    static final Block GLOW=OCHRE_FROGLIGHT;
    static final Block WHITE=QUARTZ_BRICKS;
    static final Block RED=DYED_TERRACOTTA.red();
    static final int[] SIDES={-1,1};

    GreatCourt(SchoolPlan.Drawing land,SchoolPlan.Stone stone){
        this.land=land;
        this.stone=stone;
        this.p=land.p;
        land.setStone(stone);
    }

    static int grain(int x,int y,int z){
        int n=x*73471+z*23629+y*127;
        n=(n^(n>>>9))*3177451;
        return Math.floorMod(n^(n>>>13),100);
    }

    /** Build a real stone footprint with a battered edge and weathered
     * courses. The space between wings is left to the local terrain. */
    void plinth(int cx,int z,int rx,int rz,int y,int cut,Block tile){
        for(int a=-rx;a<=rx;a++)for(int b=-rz;b<=rz;b++){
            int edge=Math.min(rx-Math.abs(a),rz-Math.abs(b));
            edge=Math.min(edge,rx+rz-Math.abs(a)-Math.abs(b)-cut);
            if(edge<0)continue;
            int x=cx+a,v=z+b;
            if(land.height(x,v)>y)continue;
            int n=grain(x,y,v);
            Block top=edge==0?stone.edge():edge==1?stone.wall():n<9?stone.rock():tile;
            land.floor(x,y,v,top);
        }
    }

    /** The nave and a six-riser stair from the first landing. Keep a
     * broad sight line right into the original trial. */
    void court(int half,int far,int width){
        plinth(0,far/2-11,half,far/2+13,0,6,stone.wall());
        for(int z=-36;z<=-25;z++){
            int i=z+36;
            int h=-6+Math.min(6,i/3*2+Math.min(2,i%3));
            boolean step=i<9 && i%3!=0;
            int w=width+Math.max(0,(-30-z)/2);
            for(int x=-w-2;x<=w+2;x++){
                int d=Math.abs(x);
                land.floor(x,h,z,d>w?stone.edge():d==w?stone.wall():stone.road());
                if(step && d<=w)p.stair(x,h,z,stone.stair(),NORTH);
                if(d>w){
                    p.put(x,h+1,z,stone.wall());
                    p.put(x,h+2,z,stone.edge());
                    if(d==w+1 && (i==0 || i==5 || i==11))
                        beacon(p,x,h+2,z,stone.finish(),stone.lamp());
                }
            }
        }
        for(int x=-width;x<=width;x++)for(int z=-24;z<=-10;z++){
            int a=Math.abs(x);
            Block tile=a==width?stone.edge():a==width-1 || z%6==0?stone.wall():stone.road();
            if(a==width-2 && z%4==0)tile=stone.finish();
            land.floor(x,0,z,tile);
        }
        // The terrace's corners extend down in bands, breaking the
        // outline of an otherwise perfectly flat floor at cliff edges.
        for(int side:SIDES)for(int z=-22;z<=far-2;z++){
            int l=2+grain(Math.floorDiv(z,3),side,71)%5;
            for(int i=1;i<=l;i++){
                int x=side*(half+i),y=-2*i;
                if(land.height(x,z)<y)land.floor(x,y,z,i%3==0?stone.wall():stone.rock());
            }
        }
    }

    /** A spur under a spire, with fractured steps running into the cliff. */
    void crag(int cx,int cz,int rx,int rz,int y,Block seam){
        for(int u=-rx;u<=rx;u++)for(int v=-rz;v<=rz;v++){
            double d=Math.hypot(u/(double)rx,v/(double)rz);
            int x=cx+u,z=cz+v;
            int n=grain(Math.floorDiv(x,3),0,Math.floorDiv(z,3));
            if(d>1.0-.0014*n)continue;
            int top=(int)Math.floor(y-(Math.max(0,d-.48)*(y+15)*2.1))-(n%5);
            if(d<.45)top=y;
            if(top<=land.height(x,z))continue;
            int base=Math.max(-10,Math.min(top,land.height(x,z)));
            boolean scar=n<15 || grain(x,0,z)<12;
            if(land.height(x,z)==SchoolPlan.NONE)land.floor(x,base,z,stone.rock());
            for(int j=base;j<=top;j++){
                int q=grain(x,j,z);
                p.put(x,j,z,j==top?seam:scar?stone.rock():q<9?stone.edge():stone.wall());
            }
        }
    }

    static void beacon(Stonework p,int x,int floor,int z,Block frame,Block lamp){
        p.put(x,floor+1,z,CHISELED_STONE_BRICKS);
        p.put(x,floor+2,z,STONE_BRICK_WALL);
        p.put(x,floor+3,z,frame);
        p.put(x,floor+4,z,lamp);
        p.put(x,floor+5,z,DEEPSLATE_TILE_SLAB);
    }

    /** Recessed, ribbed shafts with a chamfer on every corner. */
    static void pier(Stonework p,int cx,int y,int cz,int radius,int top,Block rock,Block face,Block trim){
        for(int u=-radius;u<=radius;u++)for(int v=-radius;v<=radius;v++){
            int dx=Math.abs(u),dz=Math.abs(v);
            int d=Math.max(dx,dz);
            if(dx+dz>2*radius-radius/3)continue;
            boolean rib=(dx==radius && dz<=1) || (dz==radius && dx<=1);
            int x=cx+u,z=cz+v;
            if(d>=radius-1){
                p.post(x,y,z,top,rib?face:rock);
                p.put(x,y+2,z,trim);
                p.put(x,top-2,z,trim);
            }else{
                p.put(x,y,z,rock);
                p.put(x,top,z,face);
            }
        }
    }

    /** A pointed opening built in layers, viewed from local -z. */
    static void arch(Stonework p,int cx,int bottom,int z,int r,int spring,int peak,int depth,Block wall,Block trim,Block key){
        int shoulder=bottom+spring;
        for(int x=-r;x<=r;x++){
            double u=(double)Math.abs(x)/r;
            int y=shoulder+(int)Math.round((peak-spring)*Math.pow(1-u,.67));
            int low=Math.abs(x)==r?bottom:y;
            for(int dz=0;dz<depth;dz++){
                p.post(cx+x,low,z+dz,y+3,dz==0 || dz==depth-1?trim:wall);
                if(Math.abs(x)==r)p.post(cx+x+Integer.signum(x),bottom,z+dz,y+4,wall);
                if(Math.abs(x)==r-1)p.post(cx+x,shoulder-1,z+dz,y+2,wall);
            }
            p.put(cx+x,y,z-1,key);
            p.put(cx+x,y+1,z-1,wall);
            if(x%4==0)p.put(cx+x,y+2,z-1,trim);
            if(x==0)p.post(cx,y-1,z-1,y+4,key);
        }
    }

    /** A tapered pennant with woven edging and a contrasting long blade. */
    static void pennant(Stonework p,int x,int y,int z,int length,Block silk,Block thread){
        p.across(x-4,y,z,x+4,BRASS);
        p.put(x-5,y,z,AMBER);
        p.put(x+5,y,z,AMBER);
        for(int d=-3;d<=3;d++){
            int bottom=y-length+Math.abs(d);
            for(int j=bottom;j<y;j++){
                Block b=j==bottom || Math.abs(d)==3?thread:silk;
                if((d==0 && j>=bottom+4 && j<=y-4) || (Math.abs(d)<=2 && j==y-7))b=thread;
                p.put(x+d,j,z,b);
            }
        }
        p.put(x,y-7,z-1,stoneGem(thread));
    }

    private static Block stoneGem(Block thread){return thread==AMBER?GLOW:BRASS;}

    /** Opaque tapered spire. Its shadow is always supported on the broad
     * side when the tip leans out from the body. */
    static void spike(Stonework p,int x,int y,int z,int dx,int h,int dz,int r,Block body,Block ridge,Block end){
        for(int i=0;i<=h;i++){
            double t=i/(double)h;
            int cx=x+(int)Math.round(dx*t*t),cz=z+(int)Math.round(dz*t*t);
            int width=(int)Math.round(r*Math.pow(1-t,.8));
            for(int u=-width;u<=width;u++)for(int v=-width;v<=width;v++){
                int q=Math.abs(u)+Math.abs(v);
                if(q>width+width/2)continue;
                Block b=i==h?end:q==width && (u==0 || v==0)?ridge:body;
                p.put(cx+u,y+i,cz+v,b);
            }
            if(i>0){
                double last=(i-1)/(double)h;
                int a=x+(int)Math.round(dx*last*last),b=z+(int)Math.round(dz*last*last);
                if(a!=cx || b!=cz)p.rib(a,y+i-1,b,cx,y+i,cz,ridge);
            }
        }
    }

    /** Metal links alternate between the two planes so chains have
     * thickness even when seen end on. */
    static void chain(Stonework p,int x,int y,int z,int a,int b,int c,int sag,Block body,Block edge){
        int length=Math.max(1,Math.max(Math.abs(x-a),Math.max(Math.abs(y-b),Math.abs(z-c))));
        int u=x,v=y,w=z;
        for(int i=0;i<=length;i++){
            double t=i/(double)length;
            int tx=x+(int)Math.round((a-x)*t);
            int ty=y+(int)Math.round((b-y)*t-4*sag*t*(1-t));
            int tz=z+(int)Math.round((c-z)*t);
            p.rib(u,v,w,tx,ty,tz,i%6==0?edge:body);
            boolean vertical=Math.abs(x-a)<Math.abs(y-b);
            if(i%6<4)for(int sign:SIDES){
                int sx=vertical?sign:0,sy=vertical?0:sign;
                p.rib(u+sx,v+sy,w,tx+sx,ty+sy,tz,i%6==3?edge:body);
            }else for(int sign:SIDES)p.rib(u,v,w+sign,tx,ty,tz+sign,body);
            u=tx;v=ty;w=tz;
        }
    }
}
