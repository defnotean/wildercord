package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.Locale;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;

/** One row of the cathedral, one page. The two private replies belong
 * to the singer and their guest. They are never written on the paper or
 * used in either of the public conversations. */
record NaveStory(int row,String title,List<String> words) {
    enum Line {
        QUESTION(CHOIR), OFFER(BEARER), DOUBT(CHOIR), SPACE(BEARER),
        SECRET(CHOIR), UNSIGNED(BEARER), INTRODUCTION(BEARER), BEFORE(READER),
        EVIDENCE(BEARER), COMMON(READER), PERSONAL(READER), MARGIN(BEARER),
        TOKEN(BEARER), RELIEF(CHOIR), MEETING(CHOIR), LAST(BEARER),
        WEEK(CHOIR), QUESTION_BACK(BEARER), END(CHOIR), THANKS(CHOIR);
        final LoftFolk.Trade who;
        Line(LoftFolk.Trade who){this.who=who;}
        boolean privateWord(){return this==SECRET || this==THANKS;}
    }
    NaveStory {
        words=List.copyOf(words);
        if(words.size()!=Line.values().length)throw new IllegalArgumentException(title);
    }
    static NaveStory of(int index){return ROWS.get(index);}
    static NaveStory of(LoftFolk f){return of(f.street().ordinal());}
    String text(Line which){return words.get(which.ordinal());}
    String key(Line which){return "nave/"+row+"_"+which.name().toLowerCase(Locale.ROOT);}
    LoftFolk role(LoftFolk.Trade trade){
        if(!trade.pew() && trade!=BEARER)throw new IllegalArgumentException("outside the nave");
        return LoftFolk.get(1+trade.ordinal()*GardenStreet.ALL.size()+row);
    }
    String name(LoftFolk.Trade actor){return role(actor).name();}
    String shortName(LoftFolk.Trade actor){return name(actor).split(" ",2)[0];}
    private static final List<NaveStory> ROWS=List.of(
        // Kea Bell, Leah Gold, Dor Page.
        new NaveStory(0,"A comma for the basses",List.of(
            "Leah, is that a breath mark after the door?",
            "A flyspeck, maybe. Shall I ask Dor?",
            "Wait. There's a reason I keep missing it.",
            "All right. I can ask without saying who sent me.",
            "On the stairs I get an echo. Up here I hear my breath rattle. Keep that bit between us.",
            "Where are we meant to breathe on this page?",
            "Kea would like to try her entrance with you.",
            "I'd left the breath to whoever had the solo.",
            "Look at that smudge. Six different thumbs, I'd say.",
            "Fair point. A gold comma in every copy, then.",
            "Then I'll take the first half. Kea can follow my hand.",
            "Dor's put those little gold commas in every book.",
            "Dor will take the first half. Watch for a raised hand.",
            "Even the basses have one? That makes me feel better.",
            "I get to sing it with Dor? I'll come early.",
            "Here. Try it once while I've got the light up.",
            "I missed a step again yesterday.",
            "The breath after the door?",
            "No, the actual step. Look at my poor shoe.",
            "Dor asked me about the ink. Nobody asked about my breathing. Thank you for that.")),
        // Elian Dale, Rony Crust, Wen Flour.
        new NaveStory(1,"Flour on the thumb",List.of(
            "Rony, how long from the ovens to this pew?",
            "Four minutes. Three if I leave the breakfast behind.",
            "By then the first reading's over.",
            "Let me take that up with Wen. No names if you like.",
            "I've been leaving the ovens early. Our youngest has to lift the last tray alone.",
            "Could we mark a second place to come in?",
            "Elian wants to start a little later. Could you help?",
            "I was going to close the book on the first bell.",
            "Look how warm this corner is. That's straight off a tray.",
            "I'll draw a loaf beside the second reading. Anyone can join there.",
            "Tell Elian to give me a floury thumb. I'll save that place.",
            "Wen drew a loaf here. The late shift can start there.",
            "Wen wants a thumbprint in flour. That's your cue.",
            "That loaf looks remarkably like the conductor's nose.",
            "Just the one thumb? I generally leave a whole hand.",
            "Stand still. You've got flour in your eyebrows.",
            "We lifted the last tray together this morning.",
            "And still had time to get here?",
            "Yes. We went the long way for once.",
            "Wen never asked who worked that last tray. I wanted my family to hear it from me.")),
        // Una Hearth, Irma Stoke, Iona Tallow.
        new NaveStory(2,"A mark for the hammer",List.of(
            "Irma, do you hear the little echo after each hammer blow?",
            "The high one? Mother hears it through two closed doors.",
            "We keep the wrong beat in here. Or I do.",
            "Let Iona see the timing. The rest is yours to tell.",
            "When the forge goes quiet I forget how my mother sounded. I've been tapping to keep her here.",
            "Is there room on the sheet for a second beat?",
            "Una wondered if you'd walk the beat with her.",
            "Grandfather crossed out that double stroke himself.",
            "Lift the lamp. Under the ink there's another one.",
            "Then the old man tried both. I'll put two dots above the line.",
            "I'll bring the old sheet to Una. We'll try it over the grate.",
            "Two little dots. Iona found them under the crossing out.",
            "Iona wants to try the old sheet with you by the grate.",
            "I'd never have seen those without your light.",
            "I'll take the poker. Something nice and light.",
            "Use the brass one. The iron will wake the whole nave.",
            "Iona caught me beating time on the rail.",
            "Was it too loud?",
            "She went away and came back with a spoon.",
            "I can hear my mother on the second beat. I'm glad that's still just ours.")),
        // Ollie Crag, Mayden Slate, Fer Picot.
        new NaveStory(3,"A blank below the names",List.of(
            "Mayden, where does the last line go?",
            "Down a pit, by the look of this edge. Want me to fetch Fer?",
            "Only if you can keep a straight face.",
            "I can manage that all the way across the aisle.",
            "I put my own name in the gap. Just once. I wanted to hear someone call me back up.",
            "What do we do about the space under these names?",
            "Ollie would like a turn at ending this page. Would you ask?",
            "I meant to trim it level. That edge catches my cuff.",
            "It's worn smooth exactly where somebody should answer.",
            "Leave the space, then. I'll rule a line for anyone who wants it.",
            "I'll stitch in a clean leaf and sit with Ollie for the first go.",
            "Fer left a line for anyone who wants to finish the page.",
            "Fer sewed in a leaf for you. You'll have company to try it.",
            "A whole line? I only needed room for two words.",
            "Look at that stitch. Exactly like the straps on a lift.",
            "There's just room for a little more. Don't hurry.",
            "Someone filled the gap with a drawing.",
            "A lift? A little cage with four wheels?",
            "A plate of eggs. It was nearly dinner.",
            "Nobody guessed what I wrote there. I took my time and wrote it again.")),
        // Tari Lynx, Perry Noon, Sey Dunlin.
        new NaveStory(4,"The sheep in the stars",List.of(
            "Perry, what do you suppose that last word used to be?",
            "I can hold the glass over it. There's a tail on the letter.",
            "There was a whole flock here before the stars went in.",
            "Let Sey have a look. I can ask the question for both of us.",
            "I said I liked the new words. I was afraid they'd laugh if I told them what the old call was for.",
            "Can the old words and the new ones share this page?",
            "Tari would like to show you what was here before the stars.",
            "I'd already had the old line scraped clean.",
            "Turn the page over. Count the little hoof prints.",
            "Two readings, then. I'll set the old words in the lower margin.",
            "Ask Tari to bring the old call. I'll write it down as I hear it.",
            "Sey set the old words underneath. There's a tiny hoof at the end.",
            "Sey wants to write it down straight from you.",
            "That's the mark we put over the gate in spring.",
            "Then we'd better open a window. It carries.",
            "I'll warn the people sitting next to it.",
            "A lamb came right up to the door yesterday.",
            "So the call still works?",
            "It followed a woman in with a basket of turnips.",
            "I told Sey why it mattered in my own time. You let me do that.")),
        // Sal Turn, Bina Pike, Arden May.
        new NaveStory(5,"A flag that stays put",List.of(
            "Bina, how do you hold your lamp still in a draught?",
            "Both hands. Is it that little paper flag again?",
            "When it flies off I can't see where to stop.",
            "Shall I ask Arden? I can keep it about the paper.",
            "Those two men who made room when my voice broke? I still look for them before every service.",
            "Can we make a marker that won't blow away?",
            "Sal needs a steady hand with this flag. Can you spare one?",
            "I'd cut a taller flag so the back rows could see.",
            "Try it over the lamp. See how the paper pulls?",
            "Good catch. I'll sew a little weight into the hem of each one.",
            "I'll hold it at the stop. Ask Sal to watch my sleeve.",
            "Arden's put a brass bead down in the hem.",
            "Look for Arden's sleeve. The flag will stay there.",
            "It's stopped rattling. I'd quite forgotten what quiet sounds like.",
            "Over on the bench? Then I know just where to look.",
            "I'll stand a little to the left. Try it from there.",
            "Both the old fellows waved yesterday.",
            "Was that the signal?",
            "No. They wanted me to come and sit down.",
            "I went over after the service. Neither of them had heard a word about it from you.")),
        // Meris Longshore, Hugo Salt, Tilda Keel.
        new NaveStory(6,"The tide in the book",List.of(
            "Hugo, what's the height of the water by the steps?",
            "Two steps showing. Are you waiting for a boat?",
            "I'm trying to fit a whole reading between tides.",
            "Let me see what Tilda has in that book. I'll go alone.",
            "My sister missed the last boat waiting for me to finish. She walked the whole way home.",
            "Can a boat crew see when to leave from this page?",
            "Meris wants to check the boat times with you.",
            "I was taking the old tide table out. Half of it is wrong.",
            "Keep the edge. Those scratches are the water steps.",
            "I'll draw the steps beside the last reading. Mark today's tide in chalk.",
            "I'll take Meris down to the landing. We can check the height together.",
            "Tilda drew the steps here. Today's tide is in chalk.",
            "Tilda will walk with you to the landing at the next low water.",
            "Two steps showing. We can finish and still make the boat.",
            "Good. I can show Tilda where the bottom step went.",
            "Leave the chalk in here. I'll bring it back dry.",
            "My sister was on the last boat yesterday.",
            "Did you make it aboard?",
            "Only just. She made me row.",
            "She thought the new marks were for the crews. I wanted to tell her myself. I did.")),
        // Lenn Sage, Ivy Shoot, Orrin Thyme.
        new NaveStory(7,"A little room for laughter",List.of(
            "Ivy, can you slip a small page under that ribbon?",
            "Easy. Shall I take it across to Orrin?",
            "I'm not sure it'll be welcome today.",
            "The ribbon can stay tied. Leave the rest to me.",
            "I laughed by the sickbed. He'd asked for a joke and I told a terrible one. Someone in the hall heard.",
            "Could there be a light reading before the names?",
            "Lenn has something short to read. Will you hear it first?",
            "I was keeping this whole page clear until the last name comes home.",
            "What about the back? There's a blank leaf folded under it.",
            "Then we'll use the back. A little room for laughter every morning.",
            "Bring Lenn over before the service. I'll listen by the organ.",
            "Orrin turned it over. There's room at the back for something cheerful.",
            "Orrin will hear you by the organ before anyone sits down.",
            "Every morning? I'll need a thicker book.",
            "Just the two of us. That'll do nicely.",
            "I promised to leave the green ribbon just as it was.",
            "I've had a complaint about yesterday.",
            "Too much laughing?",
            "Too little. He wants to hear the long version.",
            "No one told Orrin what happened at that bedside. He liked the joke, by the way."))
    );
}
