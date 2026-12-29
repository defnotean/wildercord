package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.Meals;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/** Optional souvenirs in a personal trade window. They keep the name
 * of the maker and the story between the two houses. Placement, food
 * and equipment use their ordinary item behaviour. */
record HouseSignature(String title,Item piece,int price) {
    static HouseSignature craft(SillFolk f){
        return switch(f.job()){
            case BREAD->new HouseSignature("Sunday Cake",Items.CAKE,5);
            case CLOTH->new HouseSignature("Silk Banner",Items.BANNER.red(),5);
            case TEA->new HouseSignature("Window Tea",Meals.MEALS.get("scholars_tea"),6);
            case IRON->new HouseSignature("Doorbell",Items.BELL,9);
            case HORSE->new HouseSignature("Wooden Squire",Items.ARMOR_STAND,5);
            case INK->new HouseSignature("Pocket Atlas",Items.MAP,5);
            case FISH->new HouseSignature("Hazel Rod",Items.FISHING_ROD,5);
            case CASH->new HouseSignature("Brass Glass",Items.SPYGLASS,6);
            case MUSIC->new HouseSignature("Music Box",Items.NOTE_BLOCK,5);
            default->throw new IllegalArgumentException("Not a shop");
        };
    }
    ItemStack sign(SillFolk f){
        var piece=new ItemStack(piece());
        var home=Household.get(f);
        piece.set(DataComponents.CUSTOM_NAME,Component.literal(f.first()+"'s "+title).withStyle(ChatFormatting.GOLD));
        piece.set(DataComponents.LORE,new ItemLore(List.of(
            Component.literal(home.title()).withStyle(ChatFormatting.AQUA),
            Component.literal("A small kindness for "+home.visitor()),
            Component.literal("Made by "+f.name()).withStyle(ChatFormatting.GRAY))));
        return piece;
    }
    static boolean serve(MerchantOffers stock,GiftList book,SillFolk f,OathholdQuestRules.Rank rank){
        if(!SmallKindnesses.friend(book,f))return false;
        var house=craft(f);
        int price=rank.tradeDiscountEmeralds(house.price());
        stock.addFirst(new MerchantOffer(new ItemCost(Items.EMERALD,price),house.sign(f),64,0,0F));
        return SmallKindnesses.rates(stock,book,f);
    }
}
