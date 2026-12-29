package dev.wildercord.folk;

import dev.wildercord.wildlife.SakuraVillager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jspecify.annotations.Nullable;

/** Only called by the merchant on a paid exchange. Never observe clicks
 * or count inventory changes that might belong to a different seller. */
public final class WayVendor {
    private WayVendor(){}
    record Receipt(String kind,Item item){}

    public static void traded(AbstractVillager vendor,MerchantOffer offer){
        if(!(vendor.getTradingPlayer() instanceof ServerPlayer p) || !(p.containerMenu instanceof MerchantMenu menu)
                || !menu.stillValid(p) || vendor.level()!=p.level() || !vendor.isAlive()
                || !RoadCompany.visitor(p) || vendor.distanceToSqr(p)>64 || offer.getUses()<=0)return;
        var role=WayRole.of(vendor);
        if(role==null || vendor.getOffers().stream().noneMatch(row->row==offer))return;
        boolean sold=offer.getResult().is(Items.EMERALD);
        record(vendor,role,p,sold?"sold":"bought",
                (sold?offer.getBaseCostA():offer.getResult()).getItem());
    }
    public static void present(SakuraVillager host,Player guest,Item item){
        if(!(guest instanceof ServerPlayer p) || !RoadCompany.near(p,host))return;
        var role=WayRole.of(host);
        if(role!=null)record(host,role,p,"gift",item);
    }

    private static void record(Mob m,WayRole job,ServerPlayer p,String kind,Item item){
        String detail="way."+job.id+"."+kind+"."+BuiltInRegistries.ITEM.getKey(item);
        if(item==Items.AIR || detail.length()>96)return;
        Life.remember(m,p,LifeHistory.Event.MET,detail);
        Life.remember(p,m,LifeHistory.Event.MET,detail);
    }

    static @Nullable Receipt last(Mob m,WayRole job,ServerPlayer p){
        var history=Life.history(m).memories();
        String prefix="way."+job.id+".";
        var guest=Life.identity(p);
        for(int i=history.size()-1;i>=0;i--){
            var note=history.get(i);
            String s=note.subject();
            if(note.what()!=LifeHistory.Event.MET || !note.other().equals(guest) || !s.startsWith(prefix))continue;
            int cut=s.indexOf('.',prefix.length());
            if(cut<0)continue;
            String kind=s.substring(prefix.length(),cut);
            if(!kind.equals("bought") && !kind.equals("sold") && !kind.equals("gift"))continue;
            var id=Identifier.tryParse(s.substring(cut+1));
            var item=id==null?null:BuiltInRegistries.ITEM.getValue(id);
            if(item!=null && item!=Items.AIR)return new Receipt(kind,item);
        }
        return null;
    }
}