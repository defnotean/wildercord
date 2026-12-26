package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** A procession of seven little boats on the north side of the sea wall
 * promenade. The back room opens at both ends and overlooks open water. */
final class BoatChapel {
    private BoatChapel(){}
    static final int X=920;
    private static final Block PILE=STRIPPED_DARK_OAK_LOG,TRIM=STRIPPED_SPRUCE_LOG;
    static final CivicPlan PLAN=new CivicPlan(BoatChapel::build,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(X-17,-16,X+17,9))return;
        PLAN.place(c,X,0,0);
        c.lecternBook(X-11,2,-4,EAST,"Paper Boats","Old Jo",List.of(
            "Before a crew puts to sea, I fold them a boat. A scrap of gold paper and a warm light beneath it. The longer the watch, the smaller the flame.",
            "Six lamps burnt through before morning that winter. There should have been a seventh, but the last boat went back for more.",
            "Replay the call from the signal house over the two gangways. Touch the dark stone here below the middle boat with an empty hand. You will see where we went."));
        c.lecternBook(X-1,2,-10,SOUTH,"The Late Passenger","Rusk, the dog",List.of(
            "They said there was a passenger still on the roof. I could hear her. We borrowed a boat called Lark. The boy in the red scarf lifted me out. My foot hurt.",
            "I brought them her blanket. They looked at the wrong end. I had to walk backwards with the blanket in my teeth to get them to follow."));
    }

    static void build(Stonework p){
        p.box(-14,0,-13,14,1,-7,PILE);
        p.box(-13,1,-12,13,1,-5,SPRUCE_PLANKS);
        for(int x=-13;x<=13;x++){
            p.post(x,2,-6,4,AIR);
            p.put(x,1,-6,PALE);
            p.put(x,1,-5,BRASS);
            p.put(x,2,-13,DARK_OAK_FENCE);
            if(x%4==0){
                p.post(x,-8,-13,3,PILE);
                p.put(x,4,-13,LANTERN);
            }
            if(abs(x)<=9){
                p.post(x,2,-7,8,x%4==0?BLUE:INDIGO);
                p.put(x,2,-6,PALE);
                p.put(x,2,-5,LOW);
                p.put(x,3,-6,BRASS);
                p.put(x,3,-5,BOND);
                p.put(x,3,-7,x%2==0?LIT:AZURE);
                p.put(x,8,-6,PILE);
                p.put(x,9,-6,TRIM);
                if(x%2==0)p.put(x,2,-5,GILDED_BLACKSTONE);
            }
            if(abs(x)>=8 && abs(x)<=11){
                p.post(x,-8,-7,8,PILE);
                p.put(x,3,-7,BRASS);
            }
        }
        for(int s:SIDES){
            p.box(s*14,2,-13,s*14,2,-7,DARK_OAK_FENCE);
            p.put(s*14,2,-7,PILE);
            p.put(s*14,3,-7,LANTERN);
            for(int x:new int[]{8,10}){
                p.post(s*x,2,-6,8,PILE);
                p.put(s*x,2,-6,PALE);
                p.put(s*x,7,-6,BRASS);
                p.post(s*x,-8,-11,8,PILE);
                p.put(s*x,3,-11,TRIM);
                p.along(s*x,8,-12,-5,PILE);
                p.rib(s*x,5,-11,s*x,8,-8,TRIM);
            }
            p.post(s*9,3,-6,7,BLUE);
            p.along(s*10,7,-7,-4,PILE);
            p.lamp(s*10,6,-4,2,false);
            // Leave two clear turns into the reading room from the
            // old quay. Cut through its continuous rail at both ends.
            for(int k=12;k<=13;k++){
                int x=k*s;
                p.along(x,1,-6,-3,SPRUCE_PLANKS);
                p.box(x,2,-6,x,4,-3,AIR);
            }
            p.put(s*11,2,-6,MOSS_BLOCK);
            p.put(s*11,3,-6,MOSS_BLOCK);
            p.put(s*11,4,-6,ALLIUM);
            p.put(s*11,2,-5,MOSS_BLOCK);
            p.put(s*11,3,-5,POPPY);
            p.put(s*4,2,-11,BARREL);
            p.put(s*4,3,-11,LANTERN);
            p.put(s*7,2,-10,BOOKSHELF);
            p.put(s*7,3,-10,BOOKSHELF);
            p.post(s*4,-8,-11,8,PILE);
            p.rib(s*4,5,-11,s*4,8,-8,TRIM);
            p.lamp(s*4,7,-9,2,false);
            p.box(s>0?6:-10,2,5,s>0?10:-6,2,5,SPRUCE_PLANKS);
            for(int j=6;j<=10;j++)p.stair(j*s,2,4,DARK_OAK_STAIRS,SOUTH);
        }
        p.across(-9,8,-11,9,PILE);
        p.box(-11,9,-11,11,9,-6,SPRUCE_PLANKS);
        for(int i=-12;i<=12;i++)for(int j=-13;j<=-4;j++){
            int h=10+min(13+j,-4-j);
            if(abs(i)>=10)h-=abs(i)-10;
            p.post(i,min(h,9),j,h,abs(i)>=11?TRIM:PILE);
            p.put(i,h,j,j==-9 || j==-8?MINT:abs(i)==11?BRASS:DARK);
            if(j==-4 || j==-13){
                p.put(i,h-1,j,TRIM);
                if(i%3==0)p.put(i,h-2,j,PILE);
            }
        }
        for(int s:SIDES){
            var a=p.facade(0,0,s>0?-5:-12,s>0?SOUTH:NORTH);
            for(int x=-5;x<=5;x++){
                int h=14-abs(x);
                a.post(x,10,0,h,PILE);
                a.put(x,h+1,0,BRASS);
                a.put(x,h+1,1,TRIM);
                a.put(x,h+2,0,DARK);
            }
            a.put(0,12,1,LIT);
            a.put(0,13,1,TEAL);
        }
        p.put(0,7,-7,SEA_LANTERN);
        p.across(2,2,4,4,PILE);
        p.put(3,2,4,CHISELED_QUARTZ_BLOCK);
        p.put(3,1,4,BRASS);
        p.put(2,3,4,CARPET.red());
        p.put(4,3,4,CARPET.red());
        // Read on the back walk, just above the water.
        p.put(-2,2,-10,CARTOGRAPHY_TABLE);
        p.put(-2,3,-10,LANTERN);
        p.put(0,2,-10,BARREL);
        p.put(1,2,-10,BOOKSHELF);
        p.put(1,3,-10,BOOKSHELF);
    }
}
