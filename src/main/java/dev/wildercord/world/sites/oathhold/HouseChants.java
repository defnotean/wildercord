package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;

/** Friends who share a shift disagree on the story behind it. The
 * visitor can start from either end and take a choice to the other. */
record HouseChants(String fire,String flight,String lampStory,String wingStory,String question,
                   String one,String replyOne,String two,String replyTwo){
    static HouseChants of(SchoolDish dish){
        return switch(dish){
            case EMBER -> new HouseChants("Who's got the spark?","Check your other sleeve!",
                "I sneezed on my first parade and set fire to a cuff. The crowd clapped. I wish they'd let me forget.",
                "I tipped a whole barrel of rain on the smoking sleeve. Now they ask for it every year.",
                "How do we finish the trick this time?",
                "Open an umbrella.","I'll hide under it with the drummer. We lost two drums last year.",
                "Use petals for rain.","Petals! I can tip the whole barrel and make the children think it's snow.");
            case IRON -> new HouseChants("A nail for the gate!","A pin for the coat!",
                "My father made every nail on our street. He's losing his sight. I tell him where we are by tapping the heads.",
                "I took an old hinge to Iron. A smith there showed me where a maker can hide a name.",
                "Where would you put his mark?",
                "Where a hand rests.","Yes. His fingers will find it when the gate swings shut.",
                "On the clapper.","We can take turns reading it out when the watch changes.");
            case THUNDER -> new HouseChants("Here comes the storm!","One boot late!",
                "My new left boot squeaks exactly like a storm gull. Even the real gulls look round.",
                "There was a proper storm on our last march. We counted between flash and thunder to keep the children calm.",
                "The little ones want to lead today. What do we count?",
                "Steps between lamps.","That's eight small steps. I'll shorten mine and walk last.",
                "The squeaky boot.","If we step in every puddle we might get a whole flock.");
            case CRIMSON -> new HouseChants("One ribbon short!","Look in the rook's nest!",
                "I cut the first sash from my own wedding coat. We only needed a strip. My mother still checks the hem.",
                "Every year the same rook pulls out a length for its nest. Yesterday I saw a second beak beside it.",
                "We have a handspan left. Who gets it?",
                "The new bird.","I'll tie a loose loop where the little thief can reach it.",
                "The old coat.","I know a stitch that disappears when you press it flat.");
            case STARLIT -> new HouseChants("Who lights the last star?","The one still awake!",
                "I used to close one eye at a time on night duty. My little sister was sure that was how stars blinked.",
                "My niece drew a map of the lamps. There are eight little stars on it that I can't find in the sky.",
                "What shall we name her little constellation?",
                "The night watch.","She'll make us stand in the right places. You can be the captain.",
                "Eight open windows.","I know which one is hers. It has a chipped blue sill.");
            case HOURGLASS -> new HouseChants("What time is it?","Nearly yesterday!",
                "I tend the clock that runs a breath slow. A pair of old friends always meet under it a breath late.",
                "When I set that clock right the two old fellows walked straight past each other. I turned it back.",
                "The inspector is coming. What do we tell her?",
                "Show her the friends.","She used to walk that way herself. She might stay for tea.",
                "Call it a lunch break.","I'll paint a tiny bench on the face where the hand can rest.");
            case ECHO -> new HouseChants("Long way home!","Home, home, home!",
                "I was the smallest in the line. They gave me the first call because I could whistle through a gap in my teeth.",
                "My first partner could whistle three streets away. I needed a tin funnel to answer.",
                "What do we try in the arch tonight?",
                "A whisper.","Put your ear to the wall. You can hear my cuffs brush the stone.",
                "The old funnel.","I still have it. See the little dents around the rim? Baby teeth.");
            case VENOM -> new HouseChants("Mind your fingers!","It's only mint!",
                "I was meant to grow mint in a pot. The roots found a crack and now half the kitchen smells of it.",
                "I can find my way home by smell, even in a white fog. The neighbours want to pull it all up.",
                "Where can we keep one last sprig?",
                "In the lamp oil.","A warm mint trail along the entire road. I'll bring it up at supper.",
                "In a pocket.","My good coat already smells of oranges. They might get along.");
            case DAWN -> new HouseChants("Who brings the morning?","Both of us!",
                "When they set the last sun tile I was up there holding the ladder. I could feel the whole sunrise in my hands.",
                "I scratched two tiny initials under a swallow's wing before they hung it up. The mason knew. She handed me the chisel.",
                "If we could add one more tile, what would you put there?",
                "The ladder.","At the very bottom. Someone always has to steady it.",
                "A third set of initials.","Yours, then. I'll leave a space under the far wing.");
            case VERDANT -> new HouseChants("One seed to spare!","One pocket to plant it!",
                "I put a bean in a wet pocket and forgot about it for a week. One morning it climbed out.",
                "I made that coat. Do you know how hard it is to darn a hole with a vine growing through it?",
                "Where do we train the new shoot?",
                "Up the staff.","It'll curl round the brass. Leave room for the swallow to turn.",
                "Across both shoulders.","We'll have to learn to walk together all over again.");
            case DUNE -> new HouseChants("Shake out the sand!","Save a little for home!",
                "I've marched on stone for eleven years. The first time I went home I fell flat in the soft sand.",
                "I keep a pinch of home in the hollow foot of this pole. A child asked me to let it out.",
                "Where should the first grain land?",
                "At the city gate.","By the hinge, where a traveller can pick it up on a heel.",
                "In the glassworks.","I'll ask them to blow it into a bead so the child can carry it.");
            case GALE -> new HouseChants("Wind from the west!","Hold on to your hat!",
                "My hat blew away on the first day of spring. The captain gave me a week to bring it back.",
                "I saw it on top of a chimney yesterday. A wren has started to line it with wool.",
                "The captain wants a hat by noon. Any ideas?",
                "Give her mine.","Keep yours. I can make another if you'll stand still while I measure.",
                "Promote the wren.","That puts a bird in charge of my wages. Still, it gets up earlier than I do.");
            case TIDE -> new HouseChants("Is the tide in?","It's at the door!",
                "The ferry brought me here in a fruit crate. My mother says I slept the whole way.",
                "I used to carry the crates. I remember one with a small sock hanging over the edge.",
                "The old ferry is retiring. What should we bring for the last trip?",
                "A pair of socks.","Two this time. The other one went over the side at dawn.",
                "A crate of oranges.","One for every crossing. We'll need the wide cart.");
            case RIME -> new HouseChants("Warm hands?","Only the left!",
                "The Rime pupils knit me a mitten with a slot for a pole. Fine workmanship. Fits the wrong hand.",
                "I offered to learn to march backwards. The captain said we'd frighten the horses.",
                "What do we do with a spare left mitten?",
                "Swap places.","Just for the turn. If you see the captain coming, cough twice.",
                "Warm a little hand.","There's a child who walks with us as far as the bell. It'll reach the elbow.");
            case HOLLOW -> new HouseChants("Who's behind us?","Only our shadows!",
                "I was afraid of my own shadow until my brother taught me to make it bow first.",
                "We used to put on a shadow play against a bedsheet down by the watch house. The guards lent us a lamp.",
                "Which shadow should we teach the new watch?",
                "The little dragon.","Two thumbs together and one crooked finger for the horn. Easy.",
                "The sleepy guard.","I'll do the snoring. You keep an eye on the real one.");
            case STONE -> new HouseChants("How far to the peak?","One stair at a time!",
                "When my knees gave out on the mountain a pupil sat down beside me and pretended to mend a lace.",
                "I watched those two spend an hour on one knot. The rest of us had to invent reasons to sit down.",
                "What should we leave on that step for the next traveller?",
                "A low bench.","Wide enough for two. I'll ask the mason to round the corners.",
                "A spare lace.","A long one. Sometimes a person needs quite a while.");
        };
    }
}
