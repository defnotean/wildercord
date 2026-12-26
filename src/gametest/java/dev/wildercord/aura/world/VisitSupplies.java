package dev.wildercord.aura.world;

public final class VisitSupplies {
    private VisitSupplies(){}
    public static void check(){
        for(var who:SectCast.ROLL){
            var request=SectVisits.request(who);
            for(var item:java.util.List.of(request.a(),request.b(),request.meal())){
                var stack=new net.minecraft.world.item.ItemStack(item,3);
                if(!SectVisits.ordinary(stack,item))throw new AssertionError(who+" "+item);
                stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    net.minecraft.network.chat.Component.literal("reserved"));
                if(SectVisits.ordinary(stack,item))throw new AssertionError("took named "+item);
            }
        }
    }
}
