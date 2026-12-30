package dev.wildercord.world.sites.oathhold;

/** Each pair shares a history with one of the twelve hours. Either
 * listener can send the first message. Their answers cross the aisle. */
final class Echoes {
    private Echoes(){}
    record Note(String name,String hello,String give,String reply,String again){}
    private static final Note[] HOURS={
        new Note("Leven Glove","That's my uncle with the bell. I used to be able to disappear under a blanket.",
            "Tell Nellie I can bear the noise now. I would quite like the blanket back.",
            "She kept it? Put us both under there and leave a gap for the bell.",
            "There's a little hole in the middle worn through by my ear."),
        new Note("Nellie Moss","I tore up our spare quilt to quiet the windows. There was a little boy who couldn't sleep.",
            "Tell Leven I've turned the last square into a glove. The inside is still soft.",
            "He can have it. I stitched a thumb into it so he can hold the bell through the cloth.",
            "If you can see that little hand, it's the red thumb I want you to notice."),

        new Note("Den Barley","The wedding flowers were meant to be white. Janey Palm's winter page has turned them all blue.",
            "Would you ask Kall if a blue wedding's all right?",
            "Blue as those little windows on the ferry. That's where Kall asked me.",
            "We'll be married in the morning. Please wear blue."),
        new Note("Kall Chime","I'm hiding here until the gardener stops asking me about the flowers. I marry the gardener tomorrow.",
            "Tell Den I remember the colour of our first window. I want a whole field of it.",
            "Oh, good. I've been painting the toes of my wedding shoes blue since dawn.",
            "Look down. The shoes and the flowers are exactly the same."),

        new Note("Pry Butts","Bram can make a pen last a month. We can't make one envelope last an evening.",
            "Ask Vell who's been taking the empty envelopes. I'm down to my last three.",
            "Tiny boats. Well. If she used the wages book she'd have made a fine big ship.",
            "I left a little square of red paper for a sail."),
        new Note("Vell Dain","Take a sheet and fold it tip to tip. See how the keel stands up by itself?",
            "Please tell Pry there's a fleet of little paper boats waiting behind the abbey.",
            "I'll bring them all back. I was making a dry run for the day we take the children down to the locks.",
            "Pry came too. His boat leaked but the sail stayed up."),

        new Note("Mara Steep","When the river rose to the last stair I saw Lark running. I was waiting with a ladder.",
            "Tell Ole the ladder's still here. I'll hold the foot when the time comes.",
            "I'll take the heavy end. One light above the rest, where even the highest water can't reach it.",
            "We can see the little flame from the end of our street."),
        new Note("Ole Tallow","Lark buys two candles a day now. One for the step and one for the sky.",
            "Mara promised she'd show me how to put the sky candle up. Remind her for me?",
            "She remembered. I'd better tell Lark he can stop carrying me on his shoulders.",
            "The little smear of wax in Lark's hair was my fault."),

        new Note("Tess Pike","I sell fish with the tide. Ada dances with the dragon. This is her seat when she can get away. She sends me a note.",
            "It says, ‘Wil, stop making faces in the middle of my long note.’ Take it to her brother across the aisle.",
            "The ears? She drew those in the margin. Here, turn it sideways. Yes, that's the nose.",
            "He tried a very serious face today. Much worse. I've drawn it for Ada."),
        new Note("Wil Rivet","When Ada was ill we used to keep time on the windowsill. I wore two dents in the wood.",
            "Ask Tess if Ada still does the face with the ears, will you?",
            "All right. Tell Tess I'll keep a straight face. Watch.",
            "I could hear Tess laughing all the way over here."),

        new Note("Kitty Thread","Iona lets the person in the middle keep whatever they find in that extra pocket.",
            "Ask Bess if she put my front door key in there again.",
            "Of course. She always knows when I'm about to invite someone home to supper.",
            "We're having leek pie. There's a chair by the fire if you like."),
        new Note("Bess Thread","My sister forgets her key so often the neighbours think we've got a bell for a door.",
            "Tell Kitty the spare key is somewhere a stranger will find it.",
            "She knows where to look. I put a little supper invitation in there too.",
            "I like the noise a full table makes."),

        new Note("Senn Peel","Giles has polished that middle stop flat. A coin will sit quite nicely on the top.",
            "Tell Nola I found the old coin. There's a bee on the other side.",
            "Then it's hers. She won it from me by guessing which dragon would wake first.",
            "The coin kept rolling off. You can see where I cut a tiny groove."),
        new Note("Nola Reed","I was starting to think we'd have to take the organ apart to find my lucky penny.",
            "Ask Senn if he sees a wing peeping out from under the gold.",
            "A bee! I was six when I pressed it in there. I'm thirty now. Still my only win.",
            "I've had it drilled for a ribbon. That bee won't fly off again."),

        new Note("Oris Dill","My father spent a winter getting mud out of a swan's wings. He missed a little bit.",
            "Tell Jem there's an onion growing behind the left wing.",
            "Soup for twelve, then. I'll take a pot up when the pipes cool down.",
            "A gardener came by and asked for a cutting."),
        new Note("Jem Spoon","If you can smell supper from up here you know we've made enough.",
            "Ask Oris what to put in the broth. Last time we made it with water and more water.",
            "Good. Tell him to leave the roots behind. I'd like another next winter.",
            "You can taste just the faintest bit of brass."),

        new Note("Edro Vane","I built the organ. I know by the ache in my palm when the boy has reached the low pipe.",
            "Ask Ruth to put her hand on the wire at the other end. I'll tap three times.",
            "Two small taps. I haven't felt that since she used to ask to come into my workshop.",
            "Now I have to knock to get into her workshop."),
        new Note("Ruth Vane","Father taught me to tune a pipe through my fingertips. I could do it in the dark before I could read.",
            "Tell Father I'll answer with the old knock. Two taps. Very small.",
            "Three for come in. I always used to run the last few steps.",
            "That little cup is the best thing Iven Roe ever made."),

        new Note("Nim Bow","There's an empty line on Beth's page. She says it's as long as the journey from the ships.",
            "Can you ask Sel if there's a red sail in the harbour yet?",
            "He's back. Tell Beth to turn the page. I'll fetch him myself.",
            "We walked to the abbey in silence. He was saving every breath."),
        new Note("Sel Rope","The crews change their sails when anybody comes home after a year away.",
            "Tell Nim the sail went up at six bells. Bright red against the rain.",
            "Yes. The sailor with the deep voice is home. He's still got his old book.",
            "I waited to take the sail down until I heard him."),

        new Note("Joy Lime","Pen and Iven hand a note back and forth so neatly that a small wager has arisen in this row.",
            "Ask Raff which one of them breathes first.",
            "A tie? I suppose we'll have to split the cake. You can have the cherry.",
            "We agreed not to tell the singers about the wager."),
        new Note("Raff Foss","There's a cake on the table for whoever catches the singers taking a breath.",
            "Tell Joy the two of them winked at me and took a breath together.",
            "Both! I think they saw the cherry and decided to share it.",
            "I cut the cake into four pieces. Rather small ones."),

        new Note("Tilly Nine","That gap in the dial always looked so uncomfortable. I took a pillow up the steps for the big hand.",
            "Ask Wen if the little hand gets any sleep at all.",
            "I'll make it a quilt. Give me a piece of blue and a good long afternoon.",
            "Two pillows behind the clock now. One for each hand."),
        new Note("Wen Flock","Arlo asked me to bring enough goose down to fill a thimble. I was afraid to sneeze walking here.",
            "Please tell Tilly I've brought feathers for the little hand.",
            "We'd better make a bed for that one too. It works all night and scarcely gets anywhere.",
            "Arlo says the clock is losing a minute a day. I told him to let it sleep.")
    };
    static Note of(Listener r){return HOURS[r.hour()*2+(r.side()>0?1:0)];}
}
