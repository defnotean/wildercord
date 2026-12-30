package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** With the sentence already visible, the vanilla subtitle stack can
 * still point toward the speaker. Keep other listeners, other sounds
 * and alternate language packs on their original event. */
final class VoiceDirection {
    private VoiceDirection(){}

    static WeighedSoundEvents forCaption(Identifier id,WeighedSoundEvents event,Speech.Line line,String speaker){
        var words=event.getSubtitle();
        if(words==null || speaker.isBlank() || !(line.speaker()+" — "+line.words()).equals(words.getString()))return event;
        var name=Component.literal(speaker);
        var direction=new WeighedSoundEvents(id,null){
            @Override public Component getSubtitle(){return name;}
        };
        // Forward the entire weighted selection, never mutate the
        // registry or replace the sample resolved by this instance.
        direction.addSound(event);
        return direction;
    }
}
