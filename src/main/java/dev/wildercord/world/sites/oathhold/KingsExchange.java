package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** King's Square. The central route from the south road goes around
 * the fountain, under both dials and through the counting house. */
final class KingsExchange {
    private KingsExchange(){}
    static final CivicPlan PLAN=new CivicPlan(KingsExchange::build);

    static void place(OathholdCanvas c){
        if(!c.intersects(-76,532,76,674))return;
        PLAN.place(c);
        ExchangeTime.place(c);
        for(int s:SIDES)c.chest(40*s,1,562,s>0?WEST:EAST,OathholdSites.LOOT_MARKET,701+(s+1)/2);
        c.lecternBook(-39,1,558,SOUTH,"Under the Scale","Counting House",List.of(
            "The law gives every trader the hours between the bells. Ring for dawn before its time and you owe the Exchange the price of the missing hours.",
            "At midnight in the winter flood the baker was ready to open. The guild sent him the price of six hours in a sealed purse. He has returned it twice."));
        c.lecternBook(39,1,558,SOUTH,"Buy Back the Morning","Morning Porter",List.of(
            "I pass this bowl at the opening of the market. Everyone who was there that winter puts a coin in. We nearly have enough to buy the morning back.",
            "A boy brought me a key and asked to see the book of debts. I said his sister was too young to owe anybody anything. He asked to see it anyway."));
        c.lecternBook(-36,13,572,SOUTH,"The Sixth Hour","Assistant to the Treasurer",List.of(
            "Six hours of wages for a baker, signed by the Guild. Six hours of lamp oil, paid by the inn. Six hours at the market rate for a girl who rang the dawn bell.",
            "They wrote her name on the left. Try turning the page round, the right side is for people we owe money to."));
        c.lecternBook(36,13,572,SOUTH,"A Clock Is a Promise","Clockmaker",List.of(
            "The short hand is gold. The long white hand takes an hour to come round again. You can count the strokes even in the dark.",
            "The teeth are still good. Take either stair along the windows up to the wheels. Two more flights will bring you to the flags."));
        c.lecternBook(0,41,582,SOUTH,"Behind the Dial","Apprentice",List.of(
            "It was midnight. I had a hand on the weight to see whether it would need winding. The bells from the north made it tremble.",
            "They asked if the girl could have moved the hands. I laughed until the clerk said they meant to make her pay."));
        c.lecternBook(0,70,556,SOUTH,"White Flags","Keeper of the Spire",List.of(
            "I sent up five sheets for five families clinging to the roofs. From here there was nothing between the morning star and my feet but water.",
            "One little boat went back. I tried to tell them we had taken down every flag. They said there was one more light in the glass house."));
        c.lecternBook(-18,1,653,SOUTH,"Receipt for a Fountain","The Water Seller",List.of(
            "The mason wanted to put the King's head on the coin above the water. The King wanted the head of the first person who saved his city.",
            "They settled on a boat."));
    }

    private static void build(Stonework p){
        for(int z=534;z<=674;z++)for(int x=-73;x<=73;x++){
            int u=Math.abs(x);
            Block b=(x*3+z)%7==0?MID:ASHLAR;
            if(u<=4 || u>=68 || z>=666)b=u==4 || u==68 || z==666?DARK:PALE;
            if(u==5 || u==67 || z==667)b=z%8==4 && u!=67?LIT:BOND;
            p.put(x,0,z,b);
        }
        var t=p.facade(0,0,ExchangeRooms.CROSSING,SOUTH);
        ExchangeGallery.hall(t);
        ExchangeSteeple.build(t);
        ExchangeGallery.stairs(t);
        ExchangeRooms.fit(t);
        FountainMarket.place(p);
    }
}
