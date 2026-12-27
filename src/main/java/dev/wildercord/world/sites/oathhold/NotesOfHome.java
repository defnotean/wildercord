package dev.wildercord.world.sites.oathhold;

import java.util.List;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.world.sites.oathhold.TwinBook.Friend;

/** First the individual's trouble, then something peculiar to their
 * school, then ordinary correspondence. The two replies lead to a
 * lesson or to a named peer on the same roll. */
final class NotesOfHome {
    private NotesOfHome(){}
    record Note(String trouble,String lesson,String friend,String first,String second){
        String outcome(int path,String who){
            return (path==1?first:second).replace("%",who);
        }
    }
    static String welcome(SectCast person){
        return switch(person){
            case NOVICE->"At last, somebody else who hasn't learned where to stand. I'll keep it beside my shoes.";
            case COPYIST->"I have a spare inkstone. Does it like to sleep somewhere warm?";
            case ORCHARD->"The real birds have let it sit with them. That's as good a welcome as I can give.";
            case SPRINTER->"Tell it to take the bend wide. There's a nasty crosswind past the last gate.";
            case VOTARY->"When we sit quietly it puts its head under its wing. I wish I found it that easy.";
            case RUNNER->"Another messenger! I'll show it all the places a letter can get wet.";
            case SLEEPER->"Will it wake me up? No, better still, teach it what time the night watch ends.";
            case DANCER->"I like the click between beats. May I borrow it for the next dance?";
            case HERBALIST->"The smallest feathers fit the little press where I dry the mint. I'll keep a space for it.";
            case WANDERER->"If it comes looking, tell it I'm probably at the far end of the road.";
            case ANGLER->"It looks a bit like my best lure. I promise to hang the two well apart.";
            case READER->"I read out loud when there's nobody here. It'll know all my favourite passages by winter.";
            case INTERMEDIATE->"Watch it open both wings at once. That took me two years with the short swords.";
            case INNER->"Give it here. A bird that knows when to turn back is welcome in this yard.";
            case RINGER->"That sound! There's a little bell in the roof that sings just a hair lower.";
            case SENTINEL->"We have room under the eaves of the guardhouse. I'll make sure the night watch knows its call.";
            case INSTRUCTOR->"I'll keep it at the front of the class. Let's see if they can follow a wing as well as they follow a hand.";
            case ELDER->"I have kept a place for that sound longer than you've been walking this road.";
            case ARCHIVIST->"There is a line in the register for unexpected arrivals. The bird can have two.";
            case SWEEPER->"I'll sweep a line across the step so we can tell which bird came in first.";
            case GARDENER->"Look how it picks the dry seed heads out of the border. I think we'll get along.";
        };
    }
    static Note read(Friend f,int n){
        if(n==0)return switch(SectCast.at(f.seat())){
            case NOVICE->new Note(
                "I can do the first cut beautifully until a certain person comes to watch.",
                "Practise facing the doorway.","Ask them to hold the target.",
                "I did it with the whole yard behind me. Then I turned around and did it again.",
                "% laughed the first time. By the last cut we were both shouting.");
            case COPYIST->new Note(
                "I nearly copied a mistake out of the old manual. The right foot points the other way in the picture.",
                "Try both stances first.","Take a copy to a friend.",
                "I tried both. The writer had been looking at a reflection in water.",
                "% turned the paper over and the posture made sense at once.");
            case ORCHARD->new Note(
                "The fruit at the top of the tree is going to waste. I can reach the branch if I jump, but I can't hold still.",
                "Climb with a basket on one arm.","Bring someone and a sheet.",
                "I ate the first one up there with the whole school below me.",
                "% and I caught every pear. Even the one that bounced off my head.");
            case SPRINTER->new Note(
                "I've run every length of this yard. I've never learned to stop right on the white stone.",
                "Run the last length backwards.","Make a game of it with a friend.",
                "My legs ache. I can now stop on a coin.",
                "% put a bowl of water on the stone. Neither of us has dry socks.");
            case VOTARY->new Note(
                "The bell keeps getting into my breathing. I hold my breath whenever I know it's coming.",
                "Use the bell to count.","Sit with someone who talks.",
                "I counted a hundred. I hardly heard the last one.",
                "% talked right through the bell. I only noticed when it was time for supper.");
            case RUNNER->new Note(
                "My legs are getting quick enough to overtake my manners. I brushed past a teacher carrying hot tea.",
                "Carry a cup on the next round.","Take a second cup along.",
                "I went the whole way without spilling. The tea was cold by the end.",
                "% helped me carry the tray. The teacher asked us both to stay.");
            case SLEEPER->new Note(
                "I wake up with my hand still round the hilt. Last night I drew on a moth.",
                "Work on loosening your grip.","Swap a watch with someone.",
                "I can let the sword go and catch it again without waking the moth.",
                "% showed me how to sleep with the hilt just out of reach.");
            case DANCER->new Note(
                "The bird makes the last turn look so easy. I keep catching my sleeve on the guard.",
                "Learn to turn on a tile.","Ask someone to gather the silk.",
                "One tile. After a while I could feel the edge through my heel.",
                "% pinned the cloth up and there it was, a little tear right where the guard caught.");
            case HERBALIST->new Note(
                "I need to pick a few leaves from the cliff path. My hands go stiff on the narrow part.",
                "Try the balance rail first.","Pick them with a friend.",
                "I went up there twice. The second time was for the view.",
                "% held the basket. On the way down we found a patch right beside the path.");
            case WANDERER->new Note(
                "One trail outside the gate goes straight up. I can see the summit from my mat. It's been bothering me.",
                "Climb before the heat starts.","Draw a map with someone.",
                "By the time I got back my legs were shaking and the cooks were still asleep.",
                "% has been there. There's another trail that passes a little well.");
            case ANGLER->new Note(
                "I hooked the same old fish twice. It knows just how to turn when I pull.",
                "Give it some line and wait.","Ask a friend to watch the reeds.",
                "The trick is to keep the wrist low. I let the old one go.",
                "% saw it coming before I felt it. We took our supper back to the kitchen together.");
            case READER->new Note(
                "I found a footwork diagram tucked into a book of recipes. There's flour all over the last step.",
                "Try it in the dust.","Ask who borrowed the book.",
                "It ends in a kneel. That's why there was a thumbprint at the bottom of the page.",
                "% knew the missing step. The cook had taught it over the chopping block.");
            case INTERMEDIATE->new Note(
                "I took three clean points and lost the next four. I can never tell when I'm showing off.",
                "Try a round with the weak hand.","Let someone else keep score.",
                "With my other hand I could feel exactly when I started to reach too far.",
                "% stopped counting points and started counting how often I looked at the gallery.");
            case INNER->new Note(
                "The new student bows before I've finished a stroke. How do I teach them to trust the stop?",
                "Cut to a thread and spare it.","Start by trading places.",
                "The thread's still hanging there. A whole class came to look at it.",
                "% let me stand on the receiving end. A stopped blade looks very different from there.");
            case RINGER->new Note(
                "The big bell drags me off my heels. I want to ring it alone on the next feast day.",
                "Pull from a lower stance.","Find a second pair of hands.",
                "I can feel it through my soles. Nobody had to catch me this morning.",
                "% and I hit the rope together. You could hear it all the way down the road.");
            case SENTINEL->new Note(
                "Something's been coming in through the garden after dark. I keep arriving one step too late.",
                "Walk the boundary in silence.","Split the watch with a friend.",
                "I came within arm's reach before the little fox heard a thing.",
                "% found a hole under the fence. We've agreed to leave a small one.");
            case INSTRUCTOR->new Note(
                "My pupils copy the way I favour my old knee. I can see them all leaning to the right.",
                "Demonstrate the mirrored form.","Invite another teacher.",
                "I did it the other way round and my knee stopped hurting halfway through.",
                "% showed them another way. I spent the rest of the lesson taking notes.");
            case ELDER->new Note(
                "I thought I'd forgotten the end of a form. My feet remember it when I'm carrying water.",
                "Try it with the full buckets.","Let someone follow your steps.",
                "The surface of the water went quite still on the last step. That's how I knew.",
                "% repeated it to me the following morning. It's safe now.");
            case ARCHIVIST->new Note(
                "The handwriting on a sword diagram changes halfway down. I want to know where the first author stopped.",
                "Trace it with a practice blade.","Read it aloud together.",
                "The old hand never drops the point. After the fourth cut it belongs to someone else.",
                "% recognised the younger hand. There was another copy under the family name.");
            case SWEEPER->new Note(
                "I can clear the yard in twelve strokes. I'd like to know if I can do it in ten.",
                "Use the turn between strokes.","Give someone the other half.",
                "Nine. A little gust came through the gate on the last one.",
                "% and I had time for tea before anybody had stepped on the stones.");
            case GARDENER->new Note(
                "A tree we planted the first year is leaning over the practice path. The roots are sound.",
                "Train under the low branch.","Bring someone to brace it.",
                "I can pass underneath with the tip of the sword perfectly level.",
                "% made a sling. There's room for the class and a nest now.");
        };
        if(n==1)return switch(f.house()){
            case "ember"->new Note(
                "The ash drifts into my eyes when I try the rising cut. There's a dark streak on every sleeve I own.",
                "Watch the coals, then lift.","Ask a friend to fan the fire.",
                "I waited for the orange to come back. The air was clear by the time I raised the point.",
                "% made a whole storm. By the end of the morning I could do it with my eyes shut.");
            case "rime"->new Note(
                "A thin sheet of ice grew across the courtyard. You can see my last three attempts scratched right into it.",
                "Take shorter steps.","Bring a second pair of boots.",
                "I can turn on a patch of ice no wider than my heel.",
                "% left tracks beside mine. I had no idea how wide my stance had become.");
            case "thunder"->new Note(
                "The air made my hair stand up before I heard anything. I jumped early and missed the strike.",
                "Move on the first rumble.","Have someone clap behind you.",
                "The rumble came through the floor first. My knees knew before my ears did.",
                "% brought two planks. The whole class jumped the first time.");
            case "gale"->new Note(
                "The flag pointed one way and my sleeve went the other. I can't read the gusts by the gate.",
                "Balance a leaf on the blade.","Hang ribbons with a friend.",
                "A leaf will turn before the cloth moves. I stood there until it flew.",
                "% hung the low one. The wind changes direction right at my knee.");
            case "stone"->new Note(
                "The training stone has worn a hollow where my heel lands. I keep slipping into it.",
                "Learn to land on the ball.","Turn the stone together.",
                "I made a whole circuit without a sound.",
                "% found a date on the underside. We were standing on somebody else's first lesson.");
            case "verdant"->new Note(
                "A little vine has tied two posts together. I don't have the heart to cut it.",
                "Find a path under it.","Build the vine a frame.",
                "I went through so low I could see the dew on the underside of the leaves.",
                "% bent a hoop from willow. The vine is halfway round already.");
            case "hollow"->new Note(
                "For a moment in the passage I lost sight of my shadow. I couldn't tell where the stroke would finish.",
                "Use the sound of your foot.","Ask someone to carry a light.",
                "One step and a breath. I know exactly how long the dark lasts now.",
                "% took the light behind me. I had two shadows to practise with.");
            case "starlit"->new Note(
                "The sky is clear enough to see the whole pattern tonight. I always lose the smallest star when I raise the sword.",
                "Keep your eyes on the gap.","Let someone call the next star.",
                "I found it out of the corner of my eye. It was there all along.",
                "% knows a name for every single one. I can still hear the count.");
            case "hourglass"->new Note(
                "A grain sticks in the neck of the glass every time I start a long form. I wait and the whole movement falls apart.",
                "Finish on your own count.","Trade glasses at the turn.",
                "I finished with half the sand left. I think the fault was mine.",
                "% turned it sideways and there was a fine hair caught in the neck.");
            case "crimson"->new Note(
                "My cuff has a red thread coming loose. It's the first thing the other side sees when I feint.",
                "Use it to sell the feint.","Ask for a matching thread.",
                "They watched the thread. I was past their point before they looked up.",
                "% tied a second one on the other wrist. The two of us laughed through a whole bout.");
            case "tide"->new Note(
                "There's a step in our form that follows the retreating water. The pool was still all morning.",
                "Make a wave with your heel.","Take turns disturbing the pool.",
                "I found the step right where my own ripple came back.",
                "% threw a pebble. I hadn't tried following a wave that came at me from the side.");
            case "iron"->new Note(
                "The new guard is heavy. The tip sags every time I try to stop short.",
                "Hold it over a cup of water.","Ask someone to check the pins.",
                "By the end I could touch the water and lift a single drop.",
                "% found a scrap of lead behind one pin. It was meant to balance a longer blade.");
            case "dune"->new Note(
                "My footprints disappear before I can walk back to check them. I'd like to see where I lost my balance.",
                "Tie a stone to the scabbard.","Ask a friend to mark the turn.",
                "The line in the sand bends just before the lunge. I'm turning my hips too soon.",
                "% planted a stick at the turn. It was a whole pace from where I expected.");
            case "echo"->new Note(
                "The last step comes back twice from the far wall. I've been setting off to answer my own foot.",
                "Wait for the second sound.","Practise a call and response.",
                "There's a space between the two sounds wide enough for the return cut.",
                "% answered on the first beat and the wall answered on the second. We made a little song.");
            case "dawn"->new Note(
                "The morning light comes straight into my eyes at the end of the first form. It feels as though I'm facing a door that opens all at once.",
                "Turn with the light.","Let a friend stand in the sun.",
                "The light ran the length of the fuller. I could see where the edge pointed again.",
                "% stood just off centre. I practised with the sun over one shoulder and then the other.");
            case "venom"->new Note(
                "A drop on the point will tell you if the stroke is steady. Mine lands on the paving by the third step.",
                "Finish the turn more slowly.","Try it with coloured water together.",
                "The last drop was still there when the sun dried it off the blade.",
                "% borrowed some berry juice. The pink spots showed exactly where our wrists shook.");
            default->throw new IllegalArgumentException(f.house());
        };
        return MAIL.get(Math.floorMod(f.campus()+f.seat()*17+f.school()*31+n*7,MAIL.size()));
    }
    private static final List<Note> MAIL=List.of(
        new Note(
                "There was a thin sound under the eaves at dawn. I thought the bird was singing. It was a nick on my blade.",
                "Learn the sound of the edge.","Ask a friend to listen.",
                "I can find the rough spot now with my eyes closed.",
                "% heard it at once. We were still talking when the bell went."),
        new Note(
                "Somebody has to bring the water. My turn comes just before practice.",
                "Make the climb a lesson.","Share the load.",
                "I made it up without losing a drop.",
                "% knew a shortcut. There's a little dragon carved into the stair."),
        new Note(
                "Two practice blades split this week. They're still good for something.",
                "Work on the short form.","Help someone mend them.",
                "The broken end taught me to get closer.",
                "% brought cord and a pot of glue. We saved the larger one."),
        new Note(
                "I have a spare hour before the evening meal. The yard is empty for once.",
                "Take the middle stone.","Find somebody to invite.",
                "I stayed long enough to see the shadow of the gate cross my feet.",
                "% turned up with a bowl of noodles. We ate them sitting on the wall."),
        new Note(
                "The sparrows are fighting over a grain of rice under the practice rack.",
                "Try to step around them.","Go and get the rest of the rice.",
                "I went past twice without a single ruffled feather.",
                "% emptied a pocket. The whole flock followed us home."),
        new Note(
                "My wrist wrap came undone halfway through a drill. I didn't feel it slip.",
                "Learn the drill unwrapped.","Compare knots with someone.",
                "Bare skin tells you exactly when the weight changes.",
                "% taught me a knot I can undo with one hand."),
        new Note(
                "Last night I dreamed somebody was counting all the steps I missed.",
                "Retrace the whole sequence.","Tell someone at breakfast.",
                "It turns out I'd missed one right at the start.",
                "% has the same dream, only there's a duck doing the counting."),
        new Note(
                "The bird brought me a little bell. I suppose it's meant to be useful.",
                "Wear it on your ankle.","Put it on a friend's guard.",
                "I can step in silence all the way across the yard.",
                "% and I rang it with the flats of our swords until somebody asked us to stop."),
        new Note(
                "My old sandals need fresh soles. The cobbler says there's a whole map in the worn places.",
                "Change your leading foot.","Take a rubbing to a friend.",
                "I was stronger on the other side than I thought.",
                "% picked out the turn by the gate. We both wear out the same corner."),
        new Note(
                "Somebody has left a walking staff by the classroom door. It's a good length for a sword.",
                "Try a gentler form.","Go looking for the owner.",
                "I kept it upright throughout. Whoever owns it has a fine sense of balance.",
                "% claimed it, then lent it right back to me."),
        new Note(
                "A cup balanced on the fence has been there through two lessons. One gust and it'll go.",
                "Try to catch it.","Share something hot.",
                "I caught the cup. The water went straight down my neck.",
                "% found some tea tucked in with the old practice notes."),
        new Note(
                "The moon was bright enough to see the edge of every stone. I couldn't sleep.",
                "Try your footwork in the dark.","Go and see who's up.",
                "I knew where the step was even after the moon went in.",
                "% had been up for hours. We watched the last star disappear.")
    );
}
