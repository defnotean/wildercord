package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The north face of the apse. A complete picture in stone under the
 * chased metal. The two real lancets and the wheel above stay open. */
public final class SwallowWall {
    private SwallowWall(){}
    public static final int WALL=-204;
    public static final int SUN=OathholdOrigin.ACROPOLIS_Y+6;
    public static int roof(int u){
        return abs(u)<=2?12:abs(u)<=4?11:abs(u)==5?10:9;
    }
    static void build(Stonework p){
        for(int x=-13;x<=13;x++){
            int u=abs(x),h=roof(u);
            p.put(x,1,WALL,u==13?LIT:GOLD);
            for(int y=2;y<h;y++){
                double r=hypot(u,y-6);
                Block b=r<=2?GOLD:SKY;
                if(u==0 && y==6)b=LIT;
                if(u==0 && y>=9 || u==y-6 && y>=8 || y==7 && u==4)b=BRASS;
                if(u==5 && (y==6 || y==5) || u>=3 && u<=4 && y==5)b=CONCRETE.red();
                if(y==6 && u>=6 && u<=9 || y==7 && u>=8 && u<=10 ||
                    y==8 && u==11 || y==5 && u>=8 && u<=11 || y==4 && u==12)b=WHITE;
                if(y==2)b=u%4==1?MINT:TEAL;
                if(y==3 && (u==4 || u==3 || u==9 || u==10))b=PRISMARINE;
                if(y==4 && (u==3 || u==2) || y==3 && (u==2 || u==8))b=PEARL;
                p.put(x,y,WALL,b);
            }
            p.put(x,h,WALL,GOLD);
        }
        for(int s:SIDES){
            int x=15*s;
            p.box(x-1,1,WALL-1,x+1,10,WALL,WHITE);
            p.box(x-1,1,WALL-1,x+1,1,WALL,PALE);
            p.post(x,3,WALL-1,7,TEAL);
            p.put(x,5,WALL-1,CHISELED_COPPER.waxed().oxidized());
            p.put(x,8,WALL-1,LIT);
            p.put(x,9,WALL-1,HONEY);
            p.put(x,9,WALL,LIT);
            for(int t=2;t<12;t+=8)p.across(x-1,t,WALL-1,x+1,GOLD);
            p.box(x-2,11,WALL-1,x+2,11,WALL,MINT);
            p.box(x-1,12,WALL-1,x+1,12,WALL,TEAL);
            p.post(x,13,WALL-1,14,GOLD);
            p.put(x,15,WALL-1,END_ROD);

            // A pair of lights at each end of the apse. The
            // outer skin carries the glass and its inner skin the light.
            int arch=22*s;
            mould(p,2+arch,2,WALL-1,2,5,3,WHITE);
            mould(p,arch-2,2,WALL-1,2,5,3,WHITE);
            for(int i:new int[]{-2,2}){
                int c=arch+i;
                for(int u=-1;u<=1;u++)for(int y=2;y<10-abs(u);y++){
                    p.put(c+u,y,WALL,(y+u)%3==0?LIT:GOLD);
                    p.put(c+u,y,WALL-1,y==4 || y==7?PEARL:HONEY);
                }
                p.put(c,8,WALL-1,LIT);
                p.across(c-1,1,WALL-1,c+1,BRASS);
                p.put(c,11,WALL-1,GOLD);
            }
        }
    }
}
