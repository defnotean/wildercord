package dev.wildercord.client.mixin;

import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The space above the hotbar can be used for speech between item
 * changes. Preserve it while a name or action message is on screen. */
@Mixin(Hud.class)
public interface HudMessageAccessor {
    @Accessor("overlayMessageTime")
    int wildercord$messageTime();
    @Accessor("toolHighlightTimer")
    int wildercord$heldTime();
}
