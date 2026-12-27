package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Narrow desks against the ceremonial walk. The arches frame the
 * petition cloths. Nothing here crosses the sword on the pavement. */
public final class AudienceHall {
    private AudienceHall(){}
    public static int desk(Petition q){return q.side*(q.outside()?10:12);}
    public static final int TABLES=6;
    public static int tableX(int n){return (n&1)==0?-9:9;}
    public static int tableZ(int n){return -118-24*(n/2);}

    static void court(Stonework p){
        for(var q:Petition.ALL)booth(p,q);
        for(int n=0;n<TABLES;n++){
            int x=tableX(n),z=tableZ(n);
            p.put(x,1,z,GILDED_BLACKSTONE);
            p.put(x,2,z,CARPET.blue());
            for(int side:SIDES)p.post(x,2,z+side*2,5,DARK_OAK_FENCE);
        }
    }
    private static Block dye(Petition q){
        return switch(q){
            case KILN -> WOOL.red();
            case PASS -> WOOL.lightBlue();
            case QUARRY -> WOOL.gray();
            case FALLS -> WOOL.cyan();
            case ROOTS -> WOOL.green();
            case DIAL -> WOOL.orange();
            case SKY -> WOOL.purple();
            case CHOIR -> WOOL.magenta();
        };
    }

    private static void booth(Stonework p,Petition q){
        int x=desk(q),z=q.z,s=q.side;
        var cloth=dye(q);
        for(int a=-2;a<=2;a++){
            p.put(x,0,z+a,BRASS);
            p.put(x,1,z+a,a==0?GILDED_BLACKSTONE:DARK_OAK_PLANKS);
            p.put(x,6,z+a,a==0?LIT:GOLD);
            p.put(x,7,z+a,cloth);
            if(q.outside()){
                p.put(x-s,6,z+a,cloth);
                p.put(x-2*s,5,z+a,a%2==0?BLUE:cloth);
                p.put(x-2*s,6,z+a,WHITE);
            }else slab(p,x-s,6,z+a,DARK_OAK_SLAB);
        }
        for(int k:SIDES){
            p.put(x,2,z+k*2,GOLD);
            p.post(x,3,z+k*2,5,DARK_OAK_FENCE);
            p.put(x,7,z+k*2,NIGHT);
            p.put(x,8,z+k*2,END_ROD);
            p.put(x,8,z+k,cloth);
            p.put(x-s,0,z+2*k,BRASS);
            p.put(x-s,0,z+k,LOW);
            if(q.outside())p.put(x-2*s,4,z+k*2,OathholdCanvas.HANGING_LANTERN);
        }
        p.put(x-s,0,z,LIT);
        p.put(x,8,z,WHITE);
        p.put(x,9,z,GOLD);
        p.put(x,10,z,END_ROD);
    }
}
