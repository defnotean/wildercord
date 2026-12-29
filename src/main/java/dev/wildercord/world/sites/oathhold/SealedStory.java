package dev.wildercord.world.sites.oathhold;

import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/** A private reading of the Register from a distant post office.
 * No new quest progress. A mark or an invitation is not a sealed reply. */
public record SealedStory(LanternStory story,boolean other) {
    public static @Nullable SealedStory read(ServerPlayer reader,LanternStory story){
        if(!story.in(LanternRegister.letters(reader)))return null;
        int page=story.page(reader);
        return story.finished(page)?new SealedStory(story,story.other(page)):null;
    }
}
