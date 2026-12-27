package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.BalconyRow;
import dev.wildercord.world.sites.oathhold.FairDay;
import dev.wildercord.world.sites.oathhold.RoofGarden;
import dev.wildercord.world.sites.oathhold.LaneTrade;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;

/** Show the same squares from the street and from every new public
 * rooftop. A roof view counts only if there is a continuous walk. */
public class BalconyRowWalkTest extends FairWalk {
    @Override protected int fieldOfView(){return 71;}
    @Override protected int delay(boolean first){return first?81:14;}
    private void order(RoofGarden r){
        var p=user();
        var facing=r.turn()==1?Direction.WEST:Direction.EAST;
        var trade=LaneTrade.at(r.lane().trade());
        p.getInventory().clearContent();
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.EMERALD,trade.price()));
        touch(r.u(),r.base(),r.v(),facing);
        check(p.getInventory().countItem(Items.EMERALD)==trade.price(),"quote");
        p.setShiftKeyDown(true);
        try{touch(r.u(),r.base(),r.v(),facing);}finally{p.setShiftKeyDown(false);}
        check(p.getInventory().countItem(trade.goods())==trade.amount() && p.getInventory().countItem(Items.EMERALD)==0,"order "+trade.sign());
    }
    @Override protected void record(){
        int n=0;
        for(var fair:FairDay.values()){
            var balconies=BalconyRow.around(fair);
            square(fair);
            int h=fair==FairDay.ORCHARD?26:fair==FairDay.STACKS?22:18;
            shot("near",0,3.61,22,0,h-3,1);
            shot("window",-11,21,39,0,h+2,0);
            shot("houses",19.5,24.8,47,-20,13.5,32);
            server(()->{
                var path=new CityFootpath(level,169,x-55,z-55,x+55,z+55).from(x,0,z+24);
                for(var b:balconies){
                    int count=path.steps(b.x(),b.y(),b.z());
                    var r=RoofGarden.at(b.x(),b.z());
                    path.steps(r.u()-2*r.turn(),b.y(),r.v());
                    System.out.println("BALCONY "+fair+" "+b+" reached in "+count+" steps");
                }
            });
            int i=0;
            for(var b:balconies){
                shot("terrace"+(++i),b.x()-x,b.y()+2.61,b.z()-z,0,h,0);
                var r=RoofGarden.at(b.x(),b.z());
                int s=r.turn();
                String tag="roof_"+r.lane().trade().name().toLowerCase(java.util.Locale.ROOT)+"_"+i;
                shot(tag,r.u()-x-3.713*s,13.893,r.v()-z+1.343*s,r.u()-x,13.291,r.v()-z);
                if(i==1){
                    shot("market",b.x()-x-1.747*s,13.824,b.z()-z-2.648*s*r.side(),r.u()-x,14.021,r.v()-z);
                    server(()->order(r));
                }
                n++;
            }
        }
        check(n>=24,"roofs "+n);
        System.out.println("BALCONY ROW "+n+" landings reached");
    }
}
