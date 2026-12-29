package dev.wildercord.folk;

import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.SealedStory;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrivateCardTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void outsidersSeeOnePlainFoldWithoutTheWriterStageOrEnding(){
        var friend=new UUID(411,197);
        var outsider=new UUID(48,752);
        var spot=new BlockPos(52,104,-133);
        var plain=Component.translatable("company.wildercord.reply.personal_card");
        for(var story:LanternStory.ALL)for(boolean branch:new boolean[]{false,true}){
            var source=new SealedStory(story,branch);
            var draft=RoadLetter.begin(source,friend,RoadHand.MILLER,"minecraft:overworld",spot,122,true);
            var event=Arrays.stream(RoadLetter.Moment.values()).filter(f->f.source==story).findFirst().orElseThrow();
            var out=draft.witness(friend,RoadHand.MILLER,event,spot.above(),133,152);
            for(var note:new RoadLetter[]{draft,out}){
                assertTrue(RoadReplyVoice.Fold.discreet(note,false));
                assertFalse(RoadReplyVoice.Fold.discreet(note,true));
                assertEquals(plain,RoadReplyVoice.Fold.card(note,false));
                assertEquals(Component.translatable("company.wildercord.reply.personal_address",52,-133),
                    RoadReplyVoice.Fold.address(note));
                assertNotEquals(plain,RoadReplyVoice.Fold.card(note,true));
                assertSame(note,note.post(outsider,"Clerk",728,9));
                var bag=RoadLetter.Bag.EMPTY.revise(null,draft);
                if(note==out)bag=bag.revise(draft,note);
                assertTrue(bag.revise(note,null).pages().isEmpty());
            }
            assertSame(out,out.finish(friend,false));
            var secret=out.finish(friend,true);
            assertEquals(RoadLetter.Step.PRIVATE,secret.step());
            var ordinary=RoadLetter.begin(source,friend,RoadHand.MILLER,"minecraft:overworld",spot,122,false);
            assertFalse(RoadReplyVoice.Fold.discreet(ordinary,false));
            assertNotEquals(plain,RoadReplyVoice.Fold.card(ordinary,false));
        }
    }
}
