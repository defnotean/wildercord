package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.Boulevards.Livery;

/** Four musicians have two signal poles on each approach. Avoid the
 * support of the great arch and the gates onto the outer squares.
 * The entire eleven-block carriageway stays open at street height. */
final class SongCrossing {
    private SongCrossing(){}
    static void pave(Stonework p,Livery f,int centre){
        if(centre!=704)for(int end:SIDES)for(int side:SIDES){
            int z=end*10,x=side*10;
            p.box(x-1,2,z-1,x+1,2,z+1,LOW);
            p.post(x,3,z,10,f.post());
            p.put(x,3,z,f.belt());
            p.put(x,4,z,BRASS);
            p.put(x,7,z,f.roof());
            p.put(x,9,z,GOLD);
            p.put(x,10,z,SEA_LANTERN);
            p.put(x,11,z,f.seam());
            p.put(x,12,z,END_ROD);
            p.across(x-1,8,z,x+1,f.belt());
            p.along(x,8,z-1,z+1,BRASS);
            for(int s:SIDES){
                p.put(x+s,9,z,BRASS);
                p.lamp(x,7,z+s,1,false);
                p.put(x+s,3,z,LANTERN);
                p.put(x,3,z+s,POTTED_RED_TULIP);
            }
        }
        // A woven border and two rows of inlaid brass petals.
        for(int x=-4;x<=4;x++)for(int k=-12;k<=12;k++){
            int u=Math.abs(x),v=Math.abs(k);
            int edge=u+v;
            if(u==4)p.put(x,0,k,v%5==1?BRASS:v%5==0?GOLD:f.belt());
            if(u==3 && v%5==0)p.put(x,0,k,f.seam());
            if(v<=4){
                if(edge<=3)p.put(x,0,k,u*v==0?BRASS:f.seam());
                if(edge==4)p.put(x,0,k,PALE);
                if(u+v<=1)p.put(x,0,k,u==v?SEA_LANTERN:GOLD);
            }else if(v==8 && u<3)p.put(x,0,k,u==0?GOLD:u==1?BRASS:f.belt());
            else if(v==9 && u==1 || v==10 && u==0)p.put(x,0,k,PALE);
        }
    }
}
