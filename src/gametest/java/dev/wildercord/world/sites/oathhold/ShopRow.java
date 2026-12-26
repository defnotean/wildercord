package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import net.minecraft.core.Direction;

/** Full production frames and stalls on a single comparison street.
 * The surrounding neighbourhood in the same fixture uses the city grid. */
public final class ShopRow {
    private ShopRow(){}
    public static void row(OathholdCanvas c){
        for(int j=0;j<9;j++){
            var job=Trade.values()[j];
            var house=new House(new int[]{5,7,8}[j%3],j%3==2?8:7,
                2+Math.floorMod(j/2,3),Theme.values()[j%5],Roof.values()[j%4],Direction.SOUTH);
            OathholdBuildings.place(c,(j-4)*20,0,-16,house,job,j);
        }
    }
}
