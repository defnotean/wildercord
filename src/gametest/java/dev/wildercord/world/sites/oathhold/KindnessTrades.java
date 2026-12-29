package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.SillFolk.*;
import static dev.wildercord.world.sites.oathhold.GiftList.EMPTY;

/** Exercise the actual registered item components and the merchant's
 * price computation, both of which require a bootstrapped game. */
public final class KindnessTrades {
    private KindnessTrades(){}
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }
    public static void all(){
        int savings=0,markets=0;
        var signed=new HashSet<String>();
        for(var f:ALL){
            if(f.buyer())continue;
            var guest=f.friend(2);
            var ready=EMPTY.ask(guest).take(f.friend(Household.get(f).answer())).suggest(guest);
            for(var rank:OathholdQuestRules.Rank.values()){
                var list=OathholdCitizen.buildOffers(f.post().archetype(),rank);
                int before=list.size();
                check(!HouseSignature.serve(list,EMPTY,f,rank),"unearned");
                check(!HouseSignature.serve(list,ready,guest,rank),"visitor");
                check(!HouseSignature.serve(list,ready,get(3*((f.pair()+1)%44)+1),rank),"other window");
                check(list.size()==before && before>1,"ordinary stock");
                check(HouseSignature.serve(list,ready,f,rank) && list.size()==before+1,"keepsake");
                check(SmallKindnesses.rates(list,ready,f),"repeat");
                var item=list.getFirst().getResult();
                check(item.has(DataComponents.CUSTOM_NAME) && item.has(DataComponents.LORE),"signature");
                var lore=item.get(DataComponents.LORE).lines();
                check(lore.get(1).getString().contains(guest.name()),"recipient");
                check(lore.get(2).getString().contains(f.name()),"maker");
                signed.add(lore.get(2).getString());
                markets++;
                for(var o:list){
                    var cost=o.getBaseCostA();
                    int less=cost.is(Items.EMERALD) && cost.getCount()>1?1:0;
                    check(cost.getCount()-less==o.getCostA().getCount(),f.name()+" "+rank);
                    check(o.getSpecialPriceDiff()==-less,f.name()+" difference");
                    savings+=less;
                }
            }
        }
        check(signed.size()==88 && savings>400,"coverage");
        System.out.println("SILLS "+signed.size()+" makers, "+markets+" price lists, "+savings+" discounted offers");
    }
}
