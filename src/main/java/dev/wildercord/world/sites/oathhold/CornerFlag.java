package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import static net.minecraft.world.item.DyeColor.*;
import static net.minecraft.world.level.block.entity.BannerPatterns.*;

/** Real loom patterns, so a fighter's colours will work on a pole,
 * on a shield or in another weaver's hands. */
public final class CornerFlag {
    private final HolderGetter<BannerPattern> loom;
    private final BannerPatternLayers.Builder layers=new BannerPatternLayers.Builder();
    private CornerFlag(ServerLevel field){loom=field.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);}
    private CornerFlag lay(ResourceKey<BannerPattern> key,DyeColor dye){
        layers.add(loom.getOrThrow(key),dye);
        return this;
    }
    public static ItemStack gift(ServerLevel field,SandFighter f){
        var flag=new CornerFlag(field);
        var stack=new ItemStack(f.side()==0?Items.BANNER.red():Items.BANNER.blue());
        switch(f){
            case EMBER->flag.lay(GRADIENT,BLACK).lay(TRIANGLES_BOTTOM,ORANGE).lay(RHOMBUS_MIDDLE,ORANGE)
                .lay(TRIANGLE_BOTTOM,RED).lay(CIRCLE_MIDDLE,YELLOW);
            case GALE->flag.lay(GRADIENT,CYAN).lay(STRIPE_DOWNLEFT,LIGHT_BLUE).lay(FLOW,WHITE)
                .lay(TRIANGLES_TOP,CYAN).lay(BORDER,LIGHT_BLUE);
            case STONE->flag.lay(HALF_HORIZONTAL,GRAY).lay(TRIANGLE_BOTTOM,LIGHT_GRAY).lay(BRICKS,GRAY)
                .lay(STRIPE_BOTTOM,BLACK).lay(RHOMBUS_MIDDLE,YELLOW);
            case RIME->flag.lay(GRADIENT_UP,CYAN).lay(STRAIGHT_CROSS,LIGHT_BLUE).lay(CROSS,WHITE)
                .lay(RHOMBUS_MIDDLE,LIGHT_BLUE).lay(CIRCLE_MIDDLE,WHITE);
            case THUNDER->flag.lay(HALF_VERTICAL,BLACK).lay(GRADIENT,PURPLE).lay(STRIPE_DOWNLEFT,ORANGE)
                .lay(STRIPE_MIDDLE,YELLOW).lay(RHOMBUS_MIDDLE,WHITE);
            case VERDANT->flag.lay(GRADIENT_UP,GREEN).lay(TRIANGLES_BOTTOM,LIME).lay(FLOWER,WHITE)
                .lay(CIRCLE_MIDDLE,YELLOW).lay(CURLY_BORDER,GREEN);
            case HOLLOW->flag.lay(HALF_VERTICAL,BLACK).lay(RHOMBUS_MIDDLE,LIGHT_GRAY).lay(FLOW,GRAY)
                .lay(CIRCLE_MIDDLE,BLACK).lay(BORDER,BLACK);
            case STARLIT->flag.lay(GRADIENT,PURPLE).lay(CROSS,MAGENTA).lay(STRAIGHT_CROSS,LIGHT_BLUE)
                .lay(RHOMBUS_MIDDLE,WHITE).lay(CIRCLE_MIDDLE,YELLOW);
            case HOURGLASS->flag.lay(GRADIENT_UP,BLACK).lay(TRIANGLE_TOP,YELLOW).lay(TRIANGLE_BOTTOM,YELLOW)
                .lay(STRIPE_TOP,BROWN).lay(STRIPE_BOTTOM,BROWN);
            case CRIMSON->flag.lay(HALF_HORIZONTAL,RED).lay(GRADIENT_UP,BLACK).lay(CROSS,RED)
                .lay(FLOWER,PINK).lay(RHOMBUS_MIDDLE,RED);
            case TIDE->flag.lay(HALF_HORIZONTAL_MIRROR,CYAN).lay(GRADIENT,ORANGE).lay(CIRCLE_MIDDLE,YELLOW)
                .lay(STRIPE_BOTTOM,BLUE).lay(FLOW,WHITE);
            case IRON->flag.lay(HALF_VERTICAL,GRAY).lay(GRADIENT,BLACK).lay(STRIPE_CENTER,LIGHT_GRAY)
                .lay(STRIPE_MIDDLE,WHITE).lay(RHOMBUS_MIDDLE,GRAY);
            case DUNE->flag.lay(GRADIENT,YELLOW).lay(CIRCLE_MIDDLE,WHITE).lay(TRIANGLE_BOTTOM,ORANGE)
                .lay(TRIANGLES_BOTTOM,BROWN).lay(STRIPE_BOTTOM,YELLOW);
            case ECHO->flag.lay(GRADIENT_UP,BLACK).lay(RHOMBUS_MIDDLE,PURPLE).lay(FLOW,MAGENTA)
                .lay(CIRCLE_MIDDLE,WHITE).lay(CURLY_BORDER,PURPLE);
            case DAWN->flag.lay(GRADIENT_UP,ORANGE).lay(TRIANGLES_TOP,YELLOW).lay(CIRCLE_MIDDLE,WHITE)
                .lay(HALF_HORIZONTAL_MIRROR,YELLOW).lay(STRIPE_BOTTOM,ORANGE);
            case VENOM->flag.lay(GRADIENT,BLACK).lay(STRIPE_DOWNRIGHT,GREEN).lay(FLOW,LIME)
                .lay(RHOMBUS_MIDDLE,BLACK).lay(CIRCLE_MIDDLE,LIME);
        }
        stack.set(DataComponents.BANNER_PATTERNS,flag.layers.build());
        stack.set(DataComponents.CUSTOM_NAME,Component.literal(f.name+" · "+f.banner()));
        return stack;
    }
}
