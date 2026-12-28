package dev.wildercord.cooking;

import dev.wildercord.Wildercord;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/** The filling determines the effect. Nobody gets a free bowl or a
 * second item by eating a parcel. The leaf is part of the meal. */
public final class Pleats extends Item {
    public static final Map<Fold,Pleats> ALL=register();
    public final Fold fold;
    private static Map<Fold,Pleats> register(){
        var map=new EnumMap<Fold,Pleats>(Fold.class);
        for(var f:Fold.ALL){
            var id=ResourceKey.create(Registries.ITEM,Wildercord.id(f.key));
            var effect=switch(f){
                case SAIL->MobEffects.DOLPHINS_GRACE;
                case CROWN->MobEffects.FIRE_RESISTANCE;
                case PAWS->MobEffects.SLOW_FALLING;
            };
            var food=new FoodProperties.Builder().nutrition(6).saturationModifier(.66F).alwaysEdible().build();
            var serving=Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(
                List.of(new MobEffectInstance(effect,20*f.seconds,0)))).build();
            var portion=new Pleats(f,new Properties().setId(id).stacksTo(CookingRules.STACK).food(food,serving));
            Registry.register(BuiltInRegistries.ITEM,id,portion);
            map.put(f,portion);
        }
        return Collections.unmodifiableMap(map);
    }
    static void init(){}
    private Pleats(Fold fold,Properties properties){
        super(properties);
        this.fold=fold;
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,TooltipDisplay display,
                                         Consumer<Component> out,TooltipFlag flag){
        out.accept(Component.translatable("tooltip.wildercord."+fold.key).withStyle(ChatFormatting.AQUA));
        out.accept(Component.translatable("tooltip.wildercord.eight_ladles").withStyle(ChatFormatting.GOLD));
    }
}
