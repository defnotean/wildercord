package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The capital's ashlar, lancets and polychrome leadwork. Coordinates are
 * world-aligned throughout. A single front elevation faces south (+z). */
final class RoyalMasonry {
    static final Block PALE=POLISHED_DIORITE, BOND=QUARTZ_BRICKS, WHITE=SMOOTH_QUARTZ;
    static final Block ASHLAR=STONE_BRICKS, MID=POLISHED_ANDESITE, LOW=TUFF_BRICKS;
    static final Block DARK=DEEPSLATE_TILES, NIGHT=POLISHED_BLACKSTONE_BRICKS;
    static final Block BLUE=CONCRETE.blue(), SKY=LAPIS_BLOCK, INDIGO=DYED_TERRACOTTA.blue();
    static final Block GOLD=GOLD_BLOCK, BRASS=DYED_TERRACOTTA.yellow(), LIT=OCHRE_FROGLIGHT;
    static final Block MINT=CUT_COPPER.waxed().weathered(), TEAL=CUT_COPPER.waxed().oxidized();
    static final Block COPPER=CUT_COPPER.waxed().unaffected(), COPPER_ROSE=CUT_COPPER.waxed().exposed();
    static final Block AZURE=STAINED_GLASS.blue(), WATERGLASS=STAINED_GLASS.lightBlue();
    static final Block HONEY=STAINED_GLASS.yellow(), FIREGLASS=STAINED_GLASS.orange();
    static final Block PEARL=STAINED_GLASS.white(), RUBY=STAINED_GLASS.red();
    static final int[] SIDES={-1,1};
    static final Direction[] FACES={SOUTH,WEST,NORTH,EAST};
    private RoyalMasonry(){}

    /** Sea pickles and even dead coral default to a full water source.
     * Shop displays and boat cargo travel dry. */
    static net.minecraft.world.level.block.state.BlockState cargo(Block block){
        var b=block.defaultBlockState();
        var water=net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
        return b.hasProperty(water)?b.setValue(water,false):b;
    }

    static void slab(Stonework p,int x,int y,int z,Block mat){
        p.put(x,y,z,OathholdCanvas.slab(mat,false));
    }

    static void base(Stonework p,int x,int y,int z,int radius,int deep,int cut,Block mat){
        for(int dz=-deep;dz<=deep;dz++){
            int r=radius-Math.max(0,Math.abs(dz)-deep+cut);
            p.across(x-r,y,z+dz,x+r,mat);
        }
    }

    static void octagon(Stonework p,int x,int y,int z,int r,int height,Block mat){
        int cut=(int)Math.round(r*.56);
        for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
            if(Math.abs(a)+Math.abs(b)>r*2-cut)continue;
            if(Math.max(Math.abs(a),Math.abs(b))==r || Math.abs(a)+Math.abs(b)>=r*2-cut-1)
                p.post(x+a,y,z+b,y+height-1,mat);
        }
    }

    static void ring(Stonework p,int cx,int cy,int z,int r,Block metal){
        int sections=Math.max(r*5,20);
        int x=cx+r,y=cy;
        for(int k=1;k<=sections;k++){
            double a=k*Math.PI*2/sections;
            int xx=cx+(int)Math.round(r*Math.cos(a)),yy=cy+(int)Math.round(r*Math.sin(a));
            p.rib(x,y,z,xx,yy,z,metal);
            x=xx;y=yy;
        }
    }

    static void ray(Stonework p,int cx,int cy,int z,double angle,double r0,double r1,Block b){
        double cos=Math.cos(angle),sin=Math.sin(angle);
        p.rib(cx+(int)Math.round(cos*r0),cy+(int)Math.round(sin*r0),z,
            cx+(int)Math.round(cos*r1),cy+(int)Math.round(sin*r1),z,b);
    }

    static int profile(int offset,int half,int rise){
        if(half<=0)return rise;
        double u=Math.min(1,Math.abs(offset)/(double)half);
        return (int)Math.round(rise*Math.sqrt((1-u)*(1+.39*u)));
    }

    /** Spring line through apex. Close every jump with a vertical stone. */
    static void mould(Stonework p,int x,int sill,int z,int r,int straight,int rise,Block b){
        for(int i=-r;i<=r;i++){
            int low=Math.abs(i)==r?sill:sill+straight+profile(Math.abs(i)+1,r,rise);
            p.post(x+i,low,z,sill+straight+profile(i,r,rise),b);
        }
    }

    static void arch(Stonework p,int x,int sill,int z,int half,int height,int rise,int depth,
                     Block lining,Block trim){
        for(int u=-half;u<=half;u++){
            int top=sill+height+profile(u,half+1,rise)-1;
            p.box(x+u,sill,z-depth+1,x+u,top,z,AIR);
        }
        for(int dz=1-depth;dz<=0;dz++)
            mould(p,x,sill,z+dz,half+1,height,rise,lining);
        mould(p,x,sill,z+1,half+2,height,rise+2,trim);
        p.put(x,sill+height+rise+1,z+1,CHISELED_QUARTZ_BLOCK);
        for(int s:SIDES){
            int u=x+s*(half+2);
            p.box(u-1,sill,z+1,u+1,sill+1,z+1,LOW);
            p.box(u-1,sill+height-1,z+1,u+1,sill+height,z+1,PALE);
            p.put(u,sill+height-1,z+2,GOLD);
        }
    }

    static void lancet(Stonework p,int x,int sill,int z,int r,int shaft,int rise,Block glass,Block accent){
        for(int u=1-r;u<r;u++){
            int top=sill+shaft+profile(u,r,rise)-1;
            int k=Math.abs(u);
            for(int y=sill;y<=top;y++){
                int i=y-sill;
                boolean lead=k>0 && k%3==2 && i<shaft+1;
                Block b=lead?PALE:(i==1 || i==shaft-1 || (i+k*2)%8==3)?accent:glass;
                if(!lead && k==0 && i==shaft+rise-3)b=glass==HONEY?LIT:SEA_LANTERN;
                p.put(x+u,y,z,b);
            }
        }
        mould(p,x,sill,z,r,shaft,rise,LOW);
        mould(p,x,sill,z+1,r,shaft,rise,WHITE);
        p.across(x-r,sill-1,z+1,x+r,PALE);
        p.put(x,sill+shaft+rise+1,z+1,GOLD);
        for(int s:SIDES){
            p.put(x+s*r,sill+shaft,z+2,CHISELED_QUARTZ_BLOCK);
            slab(p,x+s*r,sill+shaft+1,z+2,QUARTZ_SLAB);
        }
    }

    static void wheel(Stonework p,int x,int y,int z,int radius,int n,boolean fire){
        for(int dx=-radius;dx<=radius;dx++)for(int dy=-radius;dy<=radius;dy++){
            double r=Math.hypot(dx,dy);
            if(r>radius+.3)continue;
            double theta=Math.atan2(dy,dx);
            double uv=Math.abs(Math.cos(theta*n*.5));
            boolean petal=r<radius*(.53+.39*uv) && r>radius*.22;
            boolean vein=uv*r/n<.06;
            Block b=r<radius*.21?GLOWSTONE:vein?GOLD:petal?
                (fire?RUBY:AZURE):(fire?FIREGLASS:WATERGLASS);
            if(r>=radius-.89)b=MID;
            else if(petal && Math.abs(r-radius*.64)<.45)b=fire?HONEY:PEARL;
            p.put(x+dx,y+dy,z,b);
        }
        ring(p,x,y,z+1,radius,WHITE);
        ring(p,x,y,z+1,radius-1,GOLD);
        if(radius>3)ring(p,x,y,z+1,Math.max(1,radius/4),LIT);
        for(int j=0;j<n;j++)
            ray(p,x,y,z+1,(j+.5)*Math.PI*2/n,Math.max(1,radius*.29),radius-1,j%2==0?PALE:BOND);
        p.put(x,y,z,GLOWSTONE);
    }

    static void mast(Stonework p,int x,int y,int z,int h,boolean flag){
        p.post(x,y,z,y+h-1,GOLD);
        p.put(x,y+h,z,LIT);
        if(flag){
            p.across(x+1,y+h-1,z,x+4,BRASS);
            p.across(x+1,y+h-2,z,x+3,BLUE);
            p.across(x+4,y+h-2,z,x+6,BRASS);
            p.across(x+2,y+h-3,z,x+5,SKY);
        }
    }

    static void needle(Stonework p,int x,int y,int z,int r,int h,Block tile,Block edge){
        // A slight bell at the eaves, then a much steeper taper.
        base(p,x,y,z,r,r,r/2,DARK);
        int last=r;
        for(int j=1;j<=h;j++){
            int w=Math.max(0,(int)Math.round((r-.42)*Math.pow(1-j/(double)h,1.31)));
            // Bed the next course on the inside of the last. With
            // a short, steep cap two diameters may be skipped at once.
            for(int k=w;k<last;k++)octagon(p,x,y+j-1,z,k,1,tile);
            last=w;
            if(w==0){p.put(x,y+j,z,edge);continue;}
            octagon(p,x,y+j,z,w,1,j==1?edge:tile);
            for(int s:SIDES){
                p.put(x+w*s,y+j,z,edge);
                p.put(x,y+j,z+w*s,edge);
            }
        }
        mast(p,x,y+h,z,3,false);
    }

    static void banner(Stonework p,int cx,int top,int z,int half,int h,Block cloth){
        p.across(cx-half-1,top+1,z,cx+half+1,DARK_OAK_LOG);
        for(int s:SIDES)p.put(cx+s*(half+1),top+1,z,GOLD);
        for(int u=-half;u<=half;u++){
            int limit=h-Math.abs(u);
            for(int y=0;y<limit;y++){
                boolean edge=Math.abs(u)==half || y==limit-1;
                p.put(cx+u,top-y,z,edge?BRASS:u==0?SKY:cloth);
            }
        }
        int cy=top-Math.min(half+1,h/3);
        p.post(cx,top-h+3,z+1,cy+Math.max(1,half-1),GOLD);
        p.across(cx-half+1,cy,z+1,cx+half-1,GOLD);
        if(half>=3)for(int a:SIDES)for(int b:SIDES){
            p.rib(cx+a,cy+b,z+1,cx+a*(half-1),cy+b*(half-1),z+1,BRASS);
        }
        p.put(cx,cy,z+1,LIT);
        p.put(cx,top-h+1,z,BRASS);
    }

    static void shaft(Stonework p,int x,int y,int z,int h,boolean fluted){
        p.box(x-1,y,z-1,x+1,y+h-1,z+1,PALE);
        for(int d=0;d<h;d++){
            boolean band=d==1 || d==h-3;
            if(d==0 || band || d==h-1){
                int r=band?1:2;
                base(p,x,y+d,z,r,r,1,band?GOLD:d==0?LOW:BOND);
            }else for(int s:SIDES){
                Block finish=fluted?QUARTZ_PILLAR:CALCITE;
                p.put(x+s,y+d,z,finish);
                p.put(x,y+d,z+s,finish);
            }
        }
        for(Direction f:FACES){
            var a=p.facade(x,y,z,f);
            a.corbel(0,h-2,2,QUARTZ_STAIRS,NORTH);
            a.stair(0,1,2,POLISHED_DIORITE_STAIRS,NORTH);
        }
    }

    static void turret(Stonework p,int x,int y,int z,int r,int wall,int h,boolean copper){
        int ledge=y+wall;
        octagon(p,x,y,z,r,wall,PALE);
        int base=Math.min(wall-5,Math.max(3,wall/6));
        octagon(p,x,y,z,r,base,ASHLAR);
        octagon(p,x,y+base,z,r+1,1,MID);
        octagon(p,x,ledge-2,z,r+1,1,BOND);
        octagon(p,x,ledge-1,z,r+1,1,DARK);
        if(r>=3)for(Direction side:FACES){
            var a=p.facade(x,y,z,side);
            for(int i:SIDES){
                int u=i*(r-1);
                a.post(u,base+1,r-1,wall-3,BOND);
                a.put(u,wall-3,r-1,GOLD);
            }
            int size=r>=5?3:2;
            int number=Math.max(1,(wall-base-3)/11);
            int gap=(wall-base-3)/number;
            for(int j=0;j<number;j++){
                int sill=base+3+j*gap;
                lancet(a,0,sill,r,size,Math.max(2,gap-6),3,j%2==1?HONEY:AZURE,LIT);
                if(j>0)a.across(-size,sill-2,r+1,size,MID);
            }
        }
        needle(p,x,ledge,z,r+2,h,copper?TEAL:BLUE,copper?MINT:SKY);
        if(r>4)for(Direction f:FACES){
            var a=p.facade(x,ledge,z,f);
            a.post(0,-1,r+1,3,BOND);
            a.put(0,4,r+1,GOLD);
            a.put(0,5,r+1,END_ROD);
        }
    }

    static void pitch(Stonework p,int cx,int y,int front,int back,int half,int rise,Block tile,Block seam){
        // Stepped gable with alternating deep courses and a bright fascia.
        // A lapped edge at each change of slope seals the rafters.
        for(int u=-half;u<=half;u++){
            int k=half-Math.abs(u);
            int top=y+Math.round(rise*k/(float)half);
            int low=k==0?y:y+Math.round(rise*(k-1)/(float)half);
            int x=cx+u;
            p.box(x,low-1,back,x,top-1,front,DARK);
            p.box(x,low,back,x,top,front,k==half?seam:tile);
            for(int z=back+6;z<front;z+=12)
                p.post(x,low,z,top+1,seam);
            for(int z:new int[]{front+1,back-1}){
                p.post(x,low-1,z,top,BOND);
                if(k%4==0){
                    p.put(x,top+1,z,WHITE);
                    p.put(x,top+2,z,k%8==0?GOLD:DIORITE_WALL);
                }
            }
        }
        p.along(cx,y+rise+1,back,front,GOLD);
        for(int z=back;z<=front;z+=6)p.post(cx,y+rise+2,z,y+rise+3,BRASS);
    }

    static void panier(Stonework p,int x,int y,int z,int fall){
        p.post(x,y-fall+2,z,y,IRON_CHAIN);
        int low=y-fall;
        p.put(x,low+2,z,GOLD);
        p.put(x,low+1,z,GLOWSTONE);
        p.put(x,low,z,GOLD);
        for(Direction d:FACES){
            var a=p.facade(x,low,z,d);
            a.corbel(0,0,1,DEEPSLATE_TILE_STAIRS,NORTH);
            a.put(0,1,1,IRON_BARS);
            a.stair(0,2,1,DEEPSLATE_TILE_STAIRS,NORTH);
        }
    }

    static void flambeau(Stonework p,int x,int y,int z){
        p.post(x,y,z,y+3,POLISHED_BLACKSTONE_WALL);
        p.put(x,y,z,CHISELED_STONE_BRICKS);
        p.put(x,y+3,z,GOLD);
        p.put(x,y+4,z,GLOWSTONE);
        for(var d:FACES){
            var a=p.facade(x,y,z,d);
            a.corbel(0,4,1,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
            a.put(0,5,1,IRON_BARS);
        }
        p.put(x,y+5,z,CAMPFIRE);
    }
}
