package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.world.sites.oathhold.BridgeBook.*;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;
import static org.junit.jupiter.api.Assertions.*;

/** A scene ID follows the turn, even when the speaker changes between tests. */
final class ThreeVoicesTest {
    @BeforeAll static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    private static Speech.Line recorded(String key, String speaker, String words) {
        var voice = Speech.get(key);
        assertNotNull(voice, key);
        assertEquals(speaker, voice.speaker(), key);
        assertEquals(words, voice.words(), key);
        assertEquals(Speech.Mouth.CLOSED, voice.mouth(-1));
        assertEquals(Speech.Mouth.CLOSED, voice.mouth(voice.duration()));
        assertTrue(voice.phones().getLast().until() <= voice.ticks() * 50, key);
        return voice;
    }

    private static String watch(GateHours.Job job) {
        return GateHours.ALL.stream().filter(post -> post.arch() == 0 && post.job() == job)
            .findFirst().orElseThrow().name();
    }

    @Test void bothBrothersAndTheirCaptainHaveEveryAnswerOnTheFirstBridge() {
        var story = BridgeStory.at(0);
        for (int i = 0; i < 4; i++) {
            var voice = recorded("bridge/0_0_" + i, watch(story.speaker(i)), story.open(i));
            if (i == 3) assertTrue(BridgeTalk.closingTicks(story, 0) >= voice.ticks() + 10);
        }
        for (int choice : List.of(CORD, METAL, BOTH)) {
            int turn = 0;
            for (var job : List.of(ROPE, BRASS, DRUM)) {
                recorded("bridge/0_" + choice + "_" + turn++, watch(job), story.trial(choice).reply(job));
            }
        }
    }

    @Test void sistersAndUsherSpeakForThemselvesAndOnlyTheSistersHavePrivateProposals() {
        var cast = HearingLines.forRoad(Petition.SKY);
        int proposals = 0;
        for (var line : HearingLines.Line.values()) {
            var voice = recorded(cast.key(line), cast.role(line.who).name(), cast.text(line));
            assertTrue(HearingSpeech.recording(cast, line));
            if (line.personal()) {
                assertNotEquals(2, line.who);
                assertEquals(Petition.SKY.claim(line.who == 1).purpose(), voice.words());
                proposals++;
            }
        }
        assertEquals(2, proposals);
    }

    @Test void theSamePeopleSpeakAcrossBothDecisionsAndTheLaterMeeting() {
        var story = NaveStory.of(0);
        for (var turn : NaveStory.Line.values()) {
            recorded(story.key(turn), story.name(turn.who), story.text(turn));
        }
    }

    @Test void onTheStairsOnlyPearCanSpeakPrivatelyAndEveryLineBelongsToItsRunner() {
        var cast = new java.util.HashSet<String>();
        var ids = new java.util.HashSet<String>();
        int privateLines = 0;
        for (var line : LandingLine.values()) {
            assertTrue(ids.add(line.key()), line.key());
            assertTrue(line.recorded(), line.key());
            var voice = recorded(line.key(), line.speaker(), line.words);
            assertTrue(voice.ticks() > 0, line.key());
            cast.add(voice.speaker());
            if (line.personal) {
                assertEquals("Pear Finch", voice.speaker(), line.key());
                privateLines++;
            }
        }
        assertEquals(java.util.Set.of("Pear Finch", "Sorrel Mint", "Fox Argent",
                "Mina Dogwood", "Lady Gorse"), cast);
        assertEquals(5, privateLines);
        assertEquals(29, ids.size());
    }
}
