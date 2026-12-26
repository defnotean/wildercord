package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Architectural forms for large temples. Dimensions are in blocks,
 * including the overhang. Each roof has a double fascia, brackets, a
 * concave profile and exaggerated tip tiles that turn up at the corners. */
final class TempleTiers {
    private TempleTiers(){}

    static void roof(Stonework p,int cx,int y,int cz,int radius,int depth,int rise,Block tile,Block frame,Block trim){
        int run=Math.min(radius,depth);
        for(int i=-radius;i<=radius;i++)for(int j=-depth;j<=depth;j++){
            int a=radius-Math.abs(i),b=depth-Math.abs(j);
            int d=Math.min(a,b);
            int x=cx+i,z=cz+j;
            double u=d/(double)run;
            double curl=Math.max(0,1-(a+b)/(double)(run*.75));
            int h=y+(int)Math.round(rise*(.35*u+.65*u*u)+.36*run*curl*curl);
            Block material=tile;
            if(a==b || d==run || (d>0 && i%6==0 && a>b) || (d>0 && j%6==0 && a<b))
                material=POLISHED_BLACKSTONE_BRICKS;
            p.post(x,h-1,z,h,material);
            if(d==0 || a==b)p.put(x,h-2,z,d==0?trim:frame);
            if(d==1){
                p.put(x,h-2,z,frame);
                p.put(x,h-3,z,frame);
                int t=a>b?i:j;
                if(t%4==0){
                    p.put(x,h-3,z,trim);
                    p.put(x,h-4,z,frame);
                }
            }
            if(d==0 || a==b || (a>b?i:j)%6==0){
                var slope=a>b?(j<0?NORTH:SOUTH):(i<0?EAST:WEST);
                if(tile==PRISMARINE_BRICKS)p.stair(x,h+1,z,PRISMARINE_BRICK_STAIRS,slope);
                else p.stair(x,h+1,z,DEEPSLATE_TILE_STAIRS,slope);
            }
            if(d==0 && (a>b?i:j)%6==0 && a+b>3)p.lamp(x,h-3,z,0,false);
            if(a+b==0){
                p.post(x,h,z,h+2,tile);
                p.put(x,h+2,z,trim);
                p.put(x,h+3,z,POLISHED_BLACKSTONE_WALL);
                p.lamp(x,h-3,z,2,false);
            }
        }
    }

    /** A projecting entry gable with exposed cross-beams and a flowing,
     * gold-lined sweep. */
    static void gable(Stonework p,int cx,int y,int z,int radius,int depth,int rise,Block wall,Block tile,Block trim){
        p.across(cx-radius,y,z+1,cx+radius,wall);
        for(int i=-radius;i<=radius;i++){
            int x=cx+i,d=Math.abs(i);
            double t=1-(double)d/radius;
            int h=y+(int)Math.round(rise*t*t*(2.35-1.35*t));
            if(d>=radius-1)h+=1;
            for(int k=0;k<=depth;k++){
                p.post(x,h-1,z+k,h,tile);
                if(i==0)p.put(x,h+1,z+k,tile);
                else p.stair(x,h+1,z+k,DEEPSLATE_TILE_STAIRS,i<0?EAST:WEST);
            }
            p.post(x,y,z+2,h-1,i%3==0?wall:STRIPPED_DARK_OAK_LOG);
            p.put(x,h-1,z,trim);
            p.put(x,h-2,z,wall);
            if(d>0 && d%3==0)p.put(x,h-3,z+1,trim);
            if(d==radius){
                p.put(x,h+1,z,tile);
                p.put(x,h+2,z,trim);
                p.lamp(x,h-3,z,1,false);
            }
        }
        p.post(cx,y,z,y+rise+2,trim);
        p.put(cx,y+rise,z-1,OCHRE_FROGLIGHT);
        p.put(cx,y+rise+2,z,POLISHED_BLACKSTONE_WALL);
    }

    /** A timber drum with warm recessed windows, corner brackets, balcony
     * and a deep roof. The sides are fully built, including the rear. */
    static void tier(Stonework p,int cx,int bottom,int cz,int rx,int rz,int height,int lip,int slope,
                     Block wall,Block glass,Block trim,Block roof){
        int h=bottom+height;
        for(int side:new int[]{-1,1}){
            arcade(p.at(cx,bottom,cz+side*rz,side<0?NORTH:SOUTH),rx,height,wall,glass,trim);
            arcade(p.at(cx+side*rx,bottom,cz,side<0?EAST:WEST),rz,height,wall,glass,trim);
        }
        p.frame(cx-rx-1,bottom+1,cz-rz-1,cx+rx+1,cz+rz+1,trim);
        p.frame(cx-rx-1,h-2,cz-rz-1,cx+rx+1,cz+rz+1,wall);
        roof(p,cx,h,cz,rx+lip,rz+lip,slope,roof,wall,trim);
    }

    private static void arcade(Stonework p,int r,int h,Block wall,Block glass,Block trim){
        for(int x=-r;x<=r;x++){
            int d=Math.abs(x);
            boolean post=d==r || d%5==0;
            p.post(x,0,0,h-1,wall);
            if(post){
                p.post(x,0,-1,h-1,STRIPPED_DARK_OAK_LOG);
                p.put(x,h-3,-1,trim);
                p.put(x,h-2,-2,wall);
                p.put(x,1,-1,trim);
                if(d!=0)p.lamp(x,h-3,-2,1,false);
            }else{
                for(int j=2;j<h-2;j++){
                    Block b=(d%5==1 || j==h-3)?glass:OCHRE_FROGLIGHT;
                    p.put(x,j,0,b);
                    if(b==glass)p.put(x,j,1,SHROOMLIGHT);
                    if(d%5==3)p.put(x,j,-1,DARK_OAK_FENCE);
                }
            }
        }
    }
}
