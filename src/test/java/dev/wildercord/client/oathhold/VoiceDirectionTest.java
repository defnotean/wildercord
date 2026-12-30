package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VoiceDirectionTest {
    private final Speech.Line line=Speech.get("esme/fish");
    private final Identifier id=Identifier.fromNamespaceAndPath("wildercord",line.event());
    private WeighedSoundEvents caption(String words){
        return new WeighedSoundEvents(id,null){
            @Override public Component getSubtitle(){return Component.literal(words);}
        };
    }

    @Test void aDuplicateScriptCanKeepAnArrowAndTheActualActorsName(){
        String text=line.speaker()+" — "+line.words();
        var original=caption(text);
        var sound=new Sound(Identifier.fromNamespaceAndPath("wildercord","voice/en_us/esme/fish"),
            ConstantFloat.of(.87F),ConstantFloat.of(1),3,Sound.Type.FILE,false,false,14);
        original.addSound(sound);
        var arrow=VoiceDirection.forCaption(id,original,line,"Esme Tal");
        assertNotSame(arrow,original);
        assertEquals("Esme Tal",arrow.getSubtitle().getString());
        assertEquals(text,original.getSubtitle().getString());
        assertEquals(original.getWeight(),arrow.getWeight());
        assertSame(sound,arrow.getSound(RandomSource.create(4)));
    }
    @Test void aTranslationAnExtraWarningOrAnEmptyEventIsPreserved(){
        for(var text:new String[]{"Esme Tal — Tengo dos cañas.",line.speaker()+" — "+line.words()+" Watch the step.",
                "Someone knocks on wood",""}){
            var supplied=caption(text);
            assertSame(supplied,VoiceDirection.forCaption(id,supplied,line,line.speaker()));
        }
        var empty=new WeighedSoundEvents(id,null);
        assertSame(empty,VoiceDirection.forCaption(id,empty,line,line.speaker()));
        var stock=caption(line.speaker()+" — "+line.words());
        assertSame(stock,VoiceDirection.forCaption(id,stock,line,""));
    }
    @Test void everyLocalLineKeepsItsFullScriptOnTheSharedEvent(){
        for(var entry:Speech.all().values()){
            var original=caption(entry.speaker()+" — "+entry.words());
            var key=Identifier.fromNamespaceAndPath("wildercord",entry.event());
            var marker=VoiceDirection.forCaption(key,original,entry,entry.speaker());
            assertEquals(entry.speaker(),marker.getSubtitle().getString(),entry.key());
            assertTrue(original.getSubtitle().getString().endsWith(entry.words()),entry.key());
        }
    }
}
