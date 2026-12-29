package dev.wildercord.client.mixin;

import java.util.List;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read only the placement and age of already wrapped chat rows. */
@Mixin(ChatComponent.class)
public interface ChatLinesAccessor {
    @Accessor("trimmedMessages")
    List<GuiMessage.Line> wildercord$rows();
}
