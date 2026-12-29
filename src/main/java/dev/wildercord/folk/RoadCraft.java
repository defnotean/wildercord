package dev.wildercord.folk;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/** Small, ordinary recipes made from supplies the visitor actually brought.
 * The batch is checked a second time on completion. Nobody takes a named
 * heirloom or a modified item, and nothing is held in escrow on unload. */
record RoadCraft(Item output,int count,List<Part> parts) {
    record Part(Item material,int cost) {
        boolean accepts(ItemStack stack) {
            return !stack.isEmpty() && stack.is(material) && stack.getComponentsPatch().isEmpty();
        }
    }
    private static Part of(Item material,int count){return new Part(material,count);}
    private static RoadCraft make(Item item,int count,Part... inputs){
        return new RoadCraft(item,count,List.of(inputs));
    }
    static RoadCraft forHand(RoadHand job){
        return switch(job){
            case MILLER -> make(Items.BREAD,1,of(Items.WHEAT,3));
            case NETWEAVER -> make(Items.WOOL.white(),1,of(Items.STRING,4));
            case BOATWRIGHT -> make(Items.OAK_BOAT,1,of(Items.OAK_PLANKS,5));
            case TUTOR -> make(Items.WOODEN_SWORD,1,of(Items.OAK_PLANKS,2),of(Items.STICK,1));
            case DELVER -> make(Items.STONE_PICKAXE,1,of(Items.COBBLESTONE,3),of(Items.STICK,2));
            case FACTOR -> make(Items.BUNDLE,1,of(Items.LEATHER,1),of(Items.STRING,1));
            case RUNESMITH -> make(Items.WRITABLE_BOOK,1,of(Items.BOOK,1),of(Items.INK_SAC,1),of(Items.FEATHER,1));
            case COURIER -> make(Items.BOOK,1,of(Items.PAPER,3),of(Items.LEATHER,1));
            case PAPERMAKER -> make(Items.PAPER,3,of(Items.SUGAR_CANE,3));
            case BEEKEEPER -> make(Items.CANDLE,1,of(Items.HONEYCOMB,1),of(Items.STRING,1));
            case SHEPHERD -> make(Items.WOOL.red(),1,of(Items.WOOL.white(),1),of(Items.DYE.red(),1));
            case HERBALIST -> make(Items.MUSHROOM_STEW,1,of(Items.RED_MUSHROOM,1),of(Items.BROWN_MUSHROOM,1),of(Items.BOWL,1));
            case LIGHTKEEPER -> make(Items.LANTERN,1,of(Items.IRON_NUGGET,8),of(Items.TORCH,1));
            case ASSAYER -> make(Items.GOLD_INGOT,1,of(Items.GOLD_NUGGET,9));
            case SURVEYOR -> make(Items.COMPASS,1,of(Items.IRON_INGOT,4),of(Items.REDSTONE,1));
            case LOOKOUT -> make(Items.TORCH,4,of(Items.CHARCOAL,1),of(Items.STICK,1));
        };
    }

    static final List<Part> FOOD=List.of(of(Items.APPLE,1),of(Items.BREAD,1));

    static boolean supplies(Container inventory,List<Part> parts,boolean spend){
        int n=Math.min(36,inventory.getContainerSize());
        int[] take=new int[n];
        for(var part:parts){
            int needed=part.cost;
            for(int i=0;i<n && needed>0;i++){
                var stack=inventory.getItem(i);
                if(part.accepts(stack)){
                    int amount=Math.min(needed,stack.getCount()-take[i]);
                    needed-=amount;
                    take[i]+=amount;
                }
            }
            if(needed>0)return false;
        }
        if(spend)for(int i=0;i<n;i++)if(take[i]>0)inventory.removeItem(i,take[i]);
        return true;
    }

    Component bill(){
        var out=Component.empty();
        for(int k=0;k<parts.size();k++){
            if(k>0)out.append(", ");
            var part=parts.get(k);
            out.append(part.cost+" × ").append(part.material.getDefaultInstance().getHoverName());
        }
        return out;
    }

    private static ItemLore mark(RoadHand role,String maker,String visitor){
        return new ItemLore(List.of(
            Component.translatable("company.wildercord."+role.id+".mark"),
            Component.translatable("company.wildercord.makers",maker,visitor)));
    }
    ItemStack finish(RoadHand role,String maker,String visitor){
        var stack=new ItemStack(output,count);
        stack.set(DataComponents.LORE,mark(role,maker,visitor));
        return stack;
    }
    boolean recognizes(Container bag,RoadHand role,String maker,String visitor){
        var expected=mark(role,maker,visitor);
        for(int i=0;i<Math.min(36,bag.getContainerSize());i++){
            var s=bag.getItem(i);
            if(s.is(output) && expected.equals(s.get(DataComponents.LORE)))return true;
        }
        return false;
    }
}
