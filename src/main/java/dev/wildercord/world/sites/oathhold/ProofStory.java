package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import java.util.List;
import java.util.Locale;

/** These are local, public workshop experiments. Each is separate
 * from the private guild letter and never reads a traveller's answer. */
record ProofStory(String title,String found,String purpose,String stake,String question,
                  String first,String second,String planA,String planB,
                  String request,String doubt,String test,String resultA,String resultB,
                  String showA,String showB,String last){
    String choice(int pattern){return pattern==1?first:second;}
    String answer(int pattern){return pattern==1?resultA:resultB;}
    String teach(int pattern){return pattern==1?showA:showB;}

    static ProofStory of(GuildSquare square){return ALL.get(square.trade().ordinal());}
    private static final List<ProofStory> ALL=java.util.Arrays.stream(GuildSquare.Trade.values())
        .map(ProofStory::experiment).toList();

    enum Line {
        FOUND(4),PURPOSE(1),STAKE(5),QUESTION(1),PLAN_A(1),PLAN_B(1),
        REQUEST(2),DOUBT(3),TEST(0),RESULT_A(0),RESULT_B(0),SHOW_A(1),SHOW_B(1),LAST(5),
        LEAVE(4),GIVE(4),KEEP(2),COLLECT(2),BACK(4),FINISH(4);
        final int seat;
        Line(int seat){this.seat=seat;}
        GuildHand role(GuildSquare g){return GuildHand.assigned(g,seat);}
        String key(GuildSquare g){return "proof/"+g.number()+"_"+name().toLowerCase(Locale.ROOT);}
        String words(GuildSquare g){
            var p=of(g);
            var note=NOTES.get(g.trade().ordinal());
            return switch(this){
                case FOUND->p.found;case PURPOSE->p.purpose;case STAKE->p.stake;case QUESTION->p.question;
                case PLAN_A->p.planA;case PLAN_B->p.planB;case REQUEST->p.request;
                case DOUBT->p.doubt;case TEST->p.test;case RESULT_A->p.resultA;case RESULT_B->p.resultB;
                case SHOW_A->p.showA;case SHOW_B->p.showB;case LAST->p.last;
                case LEAVE->note.leave;case GIVE->note.give;case KEEP->note.keep;
                case COLLECT->note.collect;case BACK->note.back;case FINISH->note.finish;
            };
        }
        boolean voiced(GuildSquare g){
            var row=Speech.get(key(g));
            return row!=null && row.words().equals(words(g)) && row.speaker().equals(role(g).name());
        }
    }

    // The sweeper carries a real sheet between benches. Connect the
    // first question, the clerk's answer and the return to this craft
    // even if several days pass between meetings. Keep saved seat IDs
    // and recorded line keys independent of the address's trim colour.
    private record Handover(String leave,String give,String keep,String collect,String back,String finish){}
    private static final List<Handover> NOTES=java.util.Arrays.stream(GuildSquare.Trade.values())
        .map(ProofStory::errand).toList();

    private static Handover errand(GuildSquare.Trade trade){
        return switch(trade){
            case DROP->new Handover(
                "I'll take the sketch over tomorrow. Will somebody sit inside and listen?",
                "I'm on testing duty. Which side of a door do you want me on?",
                "Outside. I know just the person to take the quiet side.",
                "We tried it with the door shut. Here's the drawing, and here's your job.",
                "Outside, then. I'll bring the knuckles.",
                "I'll be inside this time. I want a turn at guessing who it is.");
            case WYRM->new Handover(
                "I'll show them the crack tomorrow. Can you mark where the blue ended?",
                "That's the last blue bit, under my thumb. I didn't have much to go on.",
                "Let me have a look. It runs all the way round the lip.",
                "Hold it up to the light. We got close enough to make another six.",
                "Six? You'll set me sweeping up all over again.",
                "I'll wash them. You explain to the cook where the seventh went.");
            case WATCH->new Handover(
                "I'll run this over after muster. Will you still be awake?",
                "Here. Read the bit at the bottom before you ring anything.",
                "Too late. Can you hear that? I've got it under the counter.",
                "The diagram's dry. Guess who slept through half the experiment.",
                "Well, you did spend all night getting it ready.",
                "One for each foot? Who's going to get up to turn them off?");
            case LANTERN->new Handover(
                "I'll ask at the desk. Can you draw the way the deck tilts?",
                "The line's meant to wobble. It's a boat.",
                "A boat! I was trying to work out what that hat was doing on the floor.",
                "I drew the whole thing upright for you. Easier on the stomach.",
                "I'll walk it home along the flattest bit of paving I can find.",
                "Take the old hat as well. I know how much you paid for the new one.");
            case HELM->new Handover(
                "Draw me the inside too. I'll ask if they'll spare a helmet tomorrow.",
                "Put your hand over one ear. Now try to hear me read this.",
                "The helmet goes over the other one too, you know.",
                "I wrote down the words people got wrong. Some of them are quite rude.",
                "Oh, that's what he said. I brought him a ladder.",
                "Will you come down and help me put that ladder away?");
            case KEYS->new Handover(
                "I'll take the plan. You take that great shoulder off the door for a day.",
                "I've drawn the latch as it sits when nobody's leaning against it.",
                "Good. I was beginning to think it was supposed to be crooked.",
                "Here, take it gently. I had to put the old crease back in to close it.",
                "The paper, I hope.",
                "Try the handle tomorrow. They're surprisingly useful things.");
            case DIRIGIBLE->new Handover(
                "I'll carry it over myself. One less letter for the wind.",
                "Take this before I let go. Both hands, please.",
                "Safe. Do I get to see who it's for?",
                "It's for you. You've carried your own post all this way.",
                "I get a letter? I haven't had one since winter.",
                "If another goes overboard I'll wait for it to land, thanks.");
            case ENGINE->new Handover(
                "I'll take the drawing to the desk tomorrow. Let the ink dry.",
                "Mind the fold. There's a second drawing on the back.",
                "Oh! I nearly put my thumb through it.",
                "Here's the working copy. Try it at the north bench.",
                "I'll hold it by the edges this time.",
                "Keep the drawing. I'll put a hook up for it.");
            case ORBIT->new Handover(
                "I can carry the sky to the desk tomorrow. You'll have to draw it quite small.",
                "Watch my thumb. There's a moon under it.",
                "Could I have a look, or are we waiting for the clouds to clear?",
                "One sky, folded twice. There's a little hole where your thumb was.",
                "Let me see. That'll be where the sun comes through.",
                "Next one will cost you half a sandwich. Good seats are going fast.");
            case OWL->new Handover(
                "I'll show the desk tomorrow. Put in a bit of the story so it makes sense.",
                "The owl's on this page. Don't turn over yet.",
                "But the fox is outside the door. I need to see what happens.",
                "Here. I promise I stopped reading as soon as the fox got in.",
                "Then how do you know the fox got in?",
                "Try reading it out loud. The fox fell asleep halfway through.");
            case TONIC->new Handover(
                "I'll carry the drawing in tomorrow. Keep that cup here until I'm back.",
                "Do you smell mint? It was in my bag for less than a minute.",
                "I can smell your bag from the other side of the desk.",
                "Here. This stayed beside my tea all morning. Close your eyes.",
                "That's a trick. You haven't even made tea yet.",
                "Make two apologies. I owe the laundress a clean bag.");
            case LENS->new Handover(
                "Give me the measurements. I can drop them off when I take my coat in.",
                "Could you read me that last figure? I can't hold it any further away.",
                "It's an eight. Or two very small buttons.",
                "It's an eight. I had a second pair of eyes on it.",
                "I could use a second pair myself. Can I borrow yours?",
                "I'll stay. Someone's got to keep count. That's five to go.");
            case QUILL->new Handover(
                "Let me carry it over tomorrow. My clean glove can go on the other hand.",
                "There's a name on here somewhere. You might recognise it in a mirror.",
                "Hold your hand up. I can read the whole thing on your cuff.",
                "Here. I've signed the corner. I'd like you to check the back.",
                "Clean. I didn't know you could write that small.",
                "Bring the old shirt too. We've still got to get my name off it.");
            case SUMS->new Handover(
                "I'll take the tally over. Keep those seven places set until I get back.",
                "The cook thinks we're one short. Could you check both columns?",
                "Stay a moment. I can put a face to every mark but this one.",
                "You can tell the cook there'll be another plate. Look whose mark it is.",
                "Mine? I thought I was meant to be working through supper.",
                "Move your chair along. It's been a while since I sat down to eat.");
            case BLOOM->new Handover(
                "I'll leave you the seeds. The people at the desk can have the map.",
                "Careful of the green bit in the fold. It's put out a root.",
                "I'll lay it by the window. Come back and see how tall it gets.",
                "Here. I had to draw round the root. It's grown right through the paper.",
                "Can I keep that bit? I know where to put it.",
                "I'll leave my broom at the turn so the children go round too.");
            case MOON->new Handover(
                "Draw the gap under the door. I'll see who I can find on the morning shift.",
                "Have you got a minute? I need you to look under your desk.",
                "If you're going to do a trick, give me time to put this cup down.",
                "I tried it with the shutters drawn. Here's the bit I had to move.",
                "I was outside. I saw the light from the step.",
                "Two knocks for you. Three for me, or we'll be here all night.");
            case SILK->new Handover(
                "I'll stop by the desk in the morning. Draw an arrow to show which way it runs.",
                "I had to turn the page sideways. That's how far it got.",
                "I know. I was the one it went past at the corner.",
                "There. We've got the whole chase on one sheet now.",
                "Even the bit where I fell over?",
                "We'll start with the spool. I'm still bruised from the last race.");
            case CITRON->new Handover(
                "I'll take the recipe round tomorrow. Count the slices before I leave.",
                "I didn't touch a thing. You can count them.",
                "I should hope so. You've drawn a little bite out of that one.",
                "They asked me to send this back. There's some argument over the bite.",
                "Oh, that was there when I found it. I can get a witness.",
                "You'd better hurry. My witness is getting hungry.");
            case NOODLES->new Handover(
                "I'll ask at the desk. What's the longest you've ever waited for that bowl?",
                "The mark at the bottom is when the last customer sat down.",
                "I was still taking orders then. When did the cook get to eat?",
                "I've added the cook to the list. Somebody ought to save a bowl.",
                "I'll take the last orders. Give us a shout when it's ready.",
                "Go on. I'll hold your place until you get back.");
            case TIGER->new Handover(
                "I'll take the plan tomorrow. Shall I mention the soup?",
                "There's a space on the form for how it happened.",
                "Leave that to me. I've had practice making accidents sound respectable.",
                "Read the last line. I think you'll find everybody's dignity intact.",
                "Lost in the course of a formal greeting. That's beautiful.",
                "Perhaps we should start with a little nod.");
            case CARPET->new Handover(
                "I'll measure the gap with this corner and take it over tomorrow.",
                "This crease is how far the door will open on a cold day.",
                "That little? No wonder everybody comes in sideways.",
                "Here's the new measure. You might get a tray through there now.",
                "I'll start with an empty one. I remember the last time.",
                "Wipe it first. I'd like the rug to last until supper.");
            case FAN->new Handover(
                "I'll bring them the plan. You'd better shake the flour out first.",
                "I'm sorry. I thought I'd got it all out of the crease.",
                "Hold still. There's a little ridge of it across your eyebrows.",
                "Here. I've put an arrow where you were standing.",
                "That far away? I could have sworn I was closer.",
                "I'll take the end. We can compare eyebrows afterwards.");
            case SWEETS->new Handover(
                "Tell me how many children there were. I'll take the count in tomorrow.",
                "Here's the queue. I drew them the way they stood.",
                "Who's this, round the corner? I nearly missed her.",
                "We've counted her in. See the little mark at the end?",
                "I see two. Who's the other one for?",
                "There you are. I knew somebody else would want to be last.");
            case HARP->new Handover(
                "I'll ask for a fitting. Can she still bend the thumb?",
                "Here's how far she can turn it before it starts to hurt.",
                "That's barely a note. We'll try it on a quiet string.",
                "I marked the first note she played all the way through.",
                "I know that one. You have to take two steps back.",
                "Two steps back. Put the chairs out of reach this time.");
            case KEEL->new Handover(
                "I'll carry it over in the morning. What was the rest of that note about?",
                "Can you make out the last word? I get as far as the letter C.",
                "Could be a coat. Could be a very large cod.",
                "Leave the guessing to me. You can take this back and ask him yourself.",
                "I'd better put in an order for a fish. Just in case.",
                "What a relief. I didn't have the first idea where to keep a cod.");
            case MILL->new Handover(
                "I'll bring the drawing in at daybreak. When does the noise start?",
                "The long marks are the squeaks. The short ones are when I gave up counting.",
                "Wait. There's one missing between these two.",
                "I asked round. That gap was when the wind died.",
                "Then we got a whole minute's sleep. Luxury.",
                "If it wakes you, give me a knock. I'll take the next hour.");
            case WAVE->new Handover(
                "I'll take the pattern round. Whose hand did you use for the outline?",
                "Put your hand here a minute. It almost fits.",
                "That's my glove. I wondered where it had got to.",
                "Here. I marked the seam I always catch my nail on.",
                "I'll point it out. Would you like your glove back?",
                "We could spend it looking for the other glove.");
            case WHALE->new Handover(
                "I pass the desk every morning. Slip the drawing in my bag.",
                "Sorry about the crease. My lunch was on top.",
                "I wondered why I could smell onions.",
                "Keep this one away from your lunch.",
                "I've put my lunch in the other pocket.",
                "Just as well. I had onions again today.");
            case LOBSTER->new Handover(
                "I'll take the pattern in. You can keep the claw on this side of the yard.",
                "Can we agree to try it with the wooden one first?",
                "I was hoping you'd say that. I've got all my fingers this week.",
                "Here you go. We got the wooden one to let go at last.",
                "At last? How long did it have you?",
                "I'll count to ten when you're done. I expect you to do the same.");
            case HELM_WHEEL->new Handover(
                "I'll take this in tomorrow. Mark which spoke took the cap.",
                "There's the guilty one. I drew a little cross on it.",
                "The one with the dent? That must have been some hat.",
                "I marked where the wheel stopped. Your cross is still on there.",
                "And a little hat. Is that meant to be me?",
                "Keep hold of it. I can't draw another one that small.");
            case LIGHT->new Handover(
                "I'll have the drawing at the desk by sunrise. Give the rag a chance to dry.",
                "I traced the part I could see through. Right there in the middle.",
                "I thought that was a thumbprint. How did you see a ship through it?",
                "Take it up to the window. We picked out the far bank from here.",
                "I'll try the same spot at dawn. I want to see who gets in first.",
                "Give me a wave from the window. I'll be watching from below.");
            case NET->new Handover(
                "I'll show them the pattern. Can we draw it open as well as shut?",
                "Two drawings, one basket. The handle's the same size in both.",
                "Give me a moment. I thought one was a hat.",
                "I can tell them apart now. I had to turn the page over.",
                "Oh good. I can still hang it up beside the door.",
                "Try the basket. Unless you'd rather wear it on your head.");
        };
    }

    private static ProofStory experiment(GuildSquare.Trade trade){
        return switch(trade){
            case DROP->new ProofStory(
                "The Quiet Knock",
                "Your hammer head's in my dustpan again.",
                "That's the little one. I want a door knock you can hear from bed.",
                "We get six callers a night asking which door's the clinic.",
                "What could tell them they've found it?",
                "Try two soft taps.",
                "Make it knock only indoors.",
                "Two taps. I'll leave a little play in the hinge.",
                "A rod through the door, with the hammer on the inside.",
                "Here's a door knocker meant for a sleeping household.",
                "I'd pay for one that didn't wake the whole row.",
                "First we hang it on a board. Listen from the other side.",
                "One pull, two little taps. Sounds like somebody asking nicely.",
                "Hardly a sound out front. I felt the board ring under my thumb.",
                "Pull once and wait. It answers itself.",
                "Put your ear here. Now step round the front and try it.",
                "I'll test it on the next caller with wet boots.");
            case WYRM->new ProofStory(
                "The Blue Lip",
                "I swept one blue rim and half a dozen brown ones out from under the kiln.",
                "The bowls cool too quickly on that shelf.",
                "The crew have taken to eating out of the same good bowl.",
                "Could we tell when a shelf's ready for another firing?",
                "Put a tile at the front.",
                "Give the shelf a little hood.",
                "I'll put a scrap of glaze on a tile where we can see it.",
                "A little clay hood could keep the draught off.",
                "The north shelf gets a cold tongue of air through the door.",
                "That'll be me coming in with the first load.",
                "Show me where your boots stop. We'll try it there.",
                "That blue stripe went dark before the bowls did. Plenty of warning.",
                "The draught turns straight up the hood. Even the near rim held.",
                "That stripe means hands off. Wait for the blue to go pale.",
                "Look under the hood. Count the blue rims now.",
                "Six bowls. Who gets to wash them?");
            case WATCH->new ProofStory(
                "A Clock for Sleepers",
                "Did you mean to leave this tiny bell in the gutter?",
                "I tried it under my pillow. Nearly went through the roof.",
                "Half my shift sleeps in daylight. We miss the muster if nobody wakes us.",
                "Can a clock wake one person in a room full of sleepers?",
                "Give it a soft felt hammer.",
                "Let it pull a thread instead.",
                "A felt cap might make it sound like a beetle.",
                "A thread on the hammer. I'd feel that through the sheet.",
                "We've got a clock here for the night watch.",
                "They'll bring it straight back if it wakes the baby.",
                "Lay it on the folded cloth there. Pretend you're asleep.",
                "A very civilised beetle. You have to be quite close to hear it.",
                "The sheet twitched. I felt it before the hammer fell.",
                "There's the sound. Put your head down beside it.",
                "Feel the cloth? There's your bell. Nobody else heard it.",
                "I'll need another one for the foot of the bed.");
            case LANTERN->new ProofStory(
                "The Unsteady Light",
                "The glass under your stool has little feet.",
                "Those are feet. I'm trying to stop a lamp rolling on a ferry bench.",
                "Mine went all the way down the boat before somebody caught it in a hat.",
                "Would a wide base do, or should it hang?",
                "Spread three glass feet.",
                "Hang it in a loop of wire.",
                "Three feet. Even a crooked bench has three good spots.",
                "I'll put a little hook on the drawing for the wire.",
                "There's a boat lamp coming through with a complaint about a hat.",
                "I'll have to add the price of a dry hat to the bill.",
                "Give that board a shove. I'll watch the light.",
                "It walked half an inch on its toes and stopped.",
                "The loop swung. The flame stayed straight up.",
                "Set it on that ridge. See where the third foot rests?",
                "Tip the board and keep an eye on the wick.",
                "Next trip I'm wearing my good hat.");
            case HELM->new ProofStory(
                "The Listening Cup",
                "You dropped a brass ear down a drain.",
                "It's a listening cup. The recruit in the heavy helm can't hear orders.",
                "I once led a patrol up the wrong stairs that way.",
                "Could we open up the sound without cutting through the plate?",
                "Flare the rim by the cheek.",
                "Carry sound through a hollow rivet.",
                "I'll curl the edge out like a trumpet.",
                "I'll draw a hollow pin with a bend to turn the rain.",
                "Someone wants to hear better through a closed helm.",
                "Even if it works, a week of rain will make a bath of it.",
                "I'll pour a little water over it while you speak.",
                "You said three pears. That's a good flare.",
                "The pin stayed dry. I heard you whisper the price.",
                "Stand at my shoulder and speak into the curve.",
                "Listen at the little bend. There's a voice coming through.",
                "Good. Now I can stop pretending I meant to go upstairs.");
            case KEYS->new ProofStory(
                "The Door That Sticks",
                "Found a fresh wax key stuck to the underside of my broom.",
                "I wanted to know why the bolt jams every time it rains.",
                "I shoulder that door open before roll call. I've got a bruise to prove it.",
                "Where should I look first?",
                "Mark where the bolt rubs.",
                "See how far the hinges sag.",
                "Chalk across the bolt. I want to see what wears away.",
                "A fine thread down the jamb will show the drop.",
                "The morning key turns. The bolt sticks in wet weather.",
                "A longer handle would fetch a better price than a bit of chalk.",
                "And snap off in somebody's hand. Let me see the trace.",
                "Only the top edge rubbed. One shallow pass with the file was enough.",
                "The bottom hinge had slipped. The thread hangs straight now.",
                "Try the bolt. You can still see the last fleck of chalk.",
                "Line your eye up with that thread. Then swing it shut.",
                "I almost fell through it this morning.");
            case DIRIGIBLE->new ProofStory(
                "A Letter in the Wind",
                "Six blank envelopes under the same wheel. Have you taken up littering?",
                "I'm finding out which fold survives the trip by air.",
                "I caught the seventh in my mouth at the gate.",
                "Can we stop them slipping from the little mail rack?",
                "Fold the flap over the bar.",
                "Clip a cord through each corner.",
                "I'll give the flap a second crease for the bar.",
                "A loop through the dry corner. No knot against the seal.",
                "There's a paper test here for the mail rack.",
                "I'll give you a week's worth of unpaid bills to try it on.",
                "Keep the bills. Open both shutters and give me that rack.",
                "The fold gripped the bar. The envelope came away in one piece.",
                "All seven loops held. It looked like somebody's washing.",
                "Crease it here. Now see if you can shake it off.",
                "Lift the loop with one finger. The seal's untouched.",
                "I can still taste the gum from that last one.");
            case ENGINE->new ProofStory(
                "The Warm Seat",
                "There's a brass pipe all the way through this bench.",
                "That was meant to be a foot warmer for the queue.",
                "I'll sit here at dawn. See if you can get me to move afterwards.",
                "Where should I send the last trickle of warm water?",
                "Under the front rail.",
                "Along the back of the seat.",
                "The front rail. You could warm both heels while you wait.",
                "I'll take the pipe round the back and leave the seat cool.",
                "A heated bench for people waiting for the first run.",
                "Would it dry my coat? That's what I'd pay for.",
                "Try it with this wet towel. I'll keep a hand on the valve.",
                "The low rail's warm all the way along. The towel's still wet at the top.",
                "The back warmed first. The towel steamed through the slats.",
                "Sit here and tuck your heels under the rail.",
                "Hang your coat over the slats. Feel that coming through?",
                "I'm taking the first watch on this bench.");
            case ORBIT->new ProofStory(
                "The Wandering Dot",
                "I've swept that little silver dot back into your tray three times.",
                "It's supposed to follow the moon. It falls off at the steep part.",
                "I always lose sight of it just where the shadow starts.",
                "How would you keep a moon on that track?",
                "Cut a deeper groove.",
                "Put it on a little arm.",
                "I'll cut the groove just wide enough for the pin.",
                "A wire arm could reach right across the shadow.",
                "Can you keep this moon from falling into the sweepings?",
                "I'd like it to come round twice before we sell it.",
                "Turn the wheel slowly. I'll feel for the catch.",
                "Two turns in the groove. That pin hasn't lifted at all.",
                "The arm clears the shadow by the width of a hair.",
                "Put your finger beside the slot. The moon will pass it twice.",
                "Watch the little arm lift the moon over the dark patch.",
                "I never thought I'd see an eclipse on my lunch break.");
            case OWL->new ProofStory(
                "The Last Page",
                "There are little paper ears on every stair up to the library.",
                "My youngest readers lose their places on the way home.",
                "Mine knows exactly where we stopped. She wants the same page again.",
                "How do we mark a page for somebody who can't read yet?",
                "Give it a pair of owl eyes.",
                "Cut a feather into the edge.",
                "Two round eyes looking over the top. She could find those.",
                "I'll leave one feather sticking out where her thumb goes.",
                "The children need a mark that stays in a closed book.",
                "A stiff one will crease the pages. I've had complaints.",
                "Let's shut it on my sleeve first.",
                "No crease. Those eyes look rather accusing, though.",
                "The feather bent and sprang back when I opened the book.",
                "Shut it. Now find the eyes without opening it.",
                "Run your thumb down the side. There's the feather.",
                "Can you make one that knows when it's bedtime?");
            case TONIC->new ProofStory(
                "Tea at the Bottom",
                "I rinsed your blue cup. The bottom still smells of mint.",
                "I left a tiny pocket in the clay to hold a drop of oil.",
                "A whole patrol's had mint tea out of that cup. We brought plain water.",
                "How do I let you choose when the scent comes through?",
                "Cover the pocket with a bead.",
                "Give the cup a second lip.",
                "A sliding bead. You'd open it with your thumb.",
                "I'll put the mint at one lip and leave the other plain.",
                "Someone's invented a cup with two different smells.",
                "I'll try it if I get to choose which comes first.",
                "Start with cold water. Warmth gives the game away.",
                "Push the bead. There. Even the cold water smells green.",
                "One side smells of mint. I had to turn it twice to be sure.",
                "Keep your thumb here while I pour. Now let go.",
                "Try a sip from the plain side. Now turn the handle round.",
                "I owe somebody an apology about the tea.");
            case LENS->new ProofStory(
                "The Crooked Line",
                "I thought that glass was cracked. The line moves when I tilt it.",
                "It's meant to help you thread a needle in bad light.",
                "I've got a coat with six loose buttons and a very short temper.",
                "Where do you want the line when the needle's in focus?",
                "Right across the eye.",
                "One mark on either side.",
                "I'll scratch a thin line just where the thread goes.",
                "I'll leave the eye clear and mark the two edges.",
                "There's a sewing glass here for the watch.",
                "I need both hands for a needle. Who holds the glass?",
                "I'll fit it on the rim of this little stand.",
                "Follow the line and the thread goes straight through.",
                "See those two marks? Centre the eye between them.",
                "Rest the needle under this scratch. Try it with the dark thread.",
                "There. Both marks are clear. Pass the thread between them.",
                "That's one button. Don't let me leave until I've done all six.");
            case QUILL->new ProofStory(
                "The Left Margin",
                "This scrap has a beautiful signature. It's mostly on my glove now.",
                "I write with my left hand. My cuff goes straight through the ink.",
                "We want the new guard to sign the roll without wearing it.",
                "What could keep a hand clear of a wet page?",
                "Rest the wrist on a narrow bridge.",
                "Lay a strip of blotting paper.",
                "I'll draw a little bridge that stands on the margins.",
                "A dry strip. We can move it down a line at a time.",
                "Here's a way to keep fresh ink off a left cuff.",
                "Can I still sign at the very bottom? That's where the money is.",
                "I'll leave one line blank for you. Try to smudge mine.",
                "The bridge slid all the way down. My name's still legible.",
                "The strip took the glint off the ink and nothing else.",
                "Slide this little bridge ahead of your wrist.",
                "Lift the strip by the corner. Look at the name underneath.",
                "I'll tell the new guard to bring a clean shirt.");
            case SUMS->new ProofStory(
                "The Missing Meal",
                "Seven meal beads in the dust. How many people went hungry?",
                "Nobody. I keep losing count when the late shift comes in.",
                "One name on that list eats twice. He works both shifts.",
                "Can we count the meals without counting his name twice?",
                "Give the second meal a different colour.",
                "Put the late meals on their own wire.",
                "A dark bead for supper. His name stays where it is.",
                "I'll stretch a second wire along the bottom of the frame.",
                "This counter has to feed the same person twice in one day.",
                "Does he pay twice? I'll need to know when I close up.",
                "He earned two meals. Show me where the second one's marked.",
                "One dark bead after the pale one. Both beside the same name.",
                "The lower wire holds every supper. The top row still adds up.",
                "Here's his first meal. Now slide the dark one across.",
                "Put a bead on the lower row for everyone who stayed.",
                "Good. I was getting tired of sharing mine.");
            case BLOOM->new ProofStory(
                "The Travelling Seed",
                "There's a tiny garden growing in the seam of my broom.",
                "Those seeds were meant to settle in the cracks by the steps.",
                "The children run up there. A new root wouldn't last a morning.",
                "Can we give it a head start before it gets stepped on?",
                "Press the seeds into a clay button.",
                "Wrap them in a twist of moss.",
                "A little clay button will sit low in the crack.",
                "I'll tuck them in damp moss and twist the ends shut.",
                "A parcel of seeds small enough to hide in a stair.",
                "What happens the first time somebody washes the steps?",
                "Tip that cup over the sample. I'll catch what comes loose.",
                "The clay took up the water. All three seeds stayed put.",
                "The moss swelled until it filled the crack.",
                "Push the button in with your heel. It sits below the stone.",
                "See that damp green twist? The seeds are safe in the middle.",
                "I'll take the long way up until they flower.");
            case MOON->new ProofStory(
                "A Light in the Pocket",
                "You won't find the moon in a drain. I did find this little silver disc.",
                "It's a signal for the porter across the yard.",
                "If the shutters are shut he can't see you waving.",
                "Could we send a flash through the slit under his door?",
                "Give the disc a folding foot.",
                "Fit a handle long enough to reach down.",
                "A foot on the back. I can set it down and aim it.",
                "A long handle. Nobody has to kneel on wet stone.",
                "We need a low signal for a locked door.",
                "Every shiny coin on the paving will look like one.",
                "Then we'll make it blink twice. Watch the gap.",
                "The little foot rocks twice before it settles.",
                "Turn the handle a quarter turn. Two flashes on the floor.",
                "Tap the foot once. Count the lights under the board.",
                "Keep your hand up here and turn it slowly.",
                "I'll answer with two knocks. That ought to wake him.");
            case SILK->new ProofStory(
                "The Runaway Spool",
                "I caught another silk spool under the cart wheel.",
                "Every time I set one down it heads for the canal.",
                "I chased the last one three streets. It had a good start.",
                "How do I stop it rolling while I'm winding the next?",
                "Flatten one edge.",
                "Give it a little cloth nest.",
                "One flat edge on each end. It'll find its feet.",
                "I'll sew a nest for the ones that have to stay round.",
                "We need to stop this silk getting to the canal before the boat.",
                "I won't buy a spool that catches when it turns.",
                "Put it on the spindle. I'll take it off while it's still moving.",
                "Two turns and it settled on the flat. The silk ran clean.",
                "The cloth swallowed the spin. I didn't lose a single loop.",
                "Watch it find the flat before it reaches your hand.",
                "Drop it into the cloth. I can pick it up by the loose end.",
                "Does it work on cart wheels?");
            case CITRON->new ProofStory(
                "The Bitter End",
                "A little yellow wheel rolled out of the fruit crate.",
                "That's my gauge for cutting peel. I've taken half the fruit with it.",
                "The cook says the last batch made a very expensive breakfast.",
                "How thin would you like the next strip?",
                "Just take the yellow skin.",
                "Leave a little white for the pot.",
                "I'll set the wheel shallow. Only the bright part comes away.",
                "I'll leave room for a white curl along the edge.",
                "Here's a peel cutter that needs a smaller appetite.",
                "The cook will want to see what's left of the fruit.",
                "Keep the two halves together. I'll take one turn round the edge.",
                "A strip you could read through. Almost no juice on the knife.",
                "There's the white edge. The whole strip holds its curl.",
                "Hold this up to the light. See how thin it came off?",
                "Look at the white spiral. It'll stand up in the pot.",
                "I'll take the evidence to the cook. Both halves.");
            case NOODLES->new ProofStory(
                "Last Bowl in the Row",
                "I found a pair of little wooden stilts under your stove.",
                "The last bowl in the row goes cold while I serve the first six.",
                "I get that one. Every time.",
                "How do I keep your bowl warm without cooking it twice?",
                "Set it over the steam.",
                "Give it a lid that holds the spoon.",
                "The stilts can hold it just above the steam.",
                "I'll draw a lid with a slot for the spoon.",
                "The seventh bowl has a complaint about the first six.",
                "I'd start serving from the other end.",
                "Then we'd get the same complaint from a different coat. Try this.",
                "The steam reached the base. The noodles still spring back.",
                "The spoon came out warm. The lid caught every drop.",
                "Rest the bowl on these two feet. Leave a gap for the steam.",
                "Lift it by the spoon. The lid slides back on its own.",
                "I've got a hot bowl. Now I need a longer break.");
            case TIGER->new ProofStory(
                "The Loose Tooth",
                "Did a tiger lose a tooth on my doorstep?",
                "My mask sheds a fang every time I bow.",
                "Mine went into the captain's soup during the last procession.",
                "Can we fit a tooth that won't fly out on a deep bow?",
                "Peg it from behind.",
                "Lace it to the jaw.",
                "I'll taper a wooden peg to lock it from inside.",
                "A little cord through the jaw. The fang can move with it.",
                "A loose tooth has caused an incident at supper.",
                "If it happens again I'm charging for the soup.",
                "Give me the jaw. Now bow as low as you can.",
                "The peg caught just as the fang began to slip.",
                "The tooth swung out and tapped the chin. Still attached.",
                "Feel the peg on the inside. It sits flat against the wood.",
                "Pull that thread and the tooth comes up with the jaw.",
                "I'm ready to face the soup again.");
            case CARPET->new ProofStory(
                "The Cold Square",
                "There's a bare square in the rug exactly the size of my boot.",
                "That's where the door swings across it all winter.",
                "We prop the door open when the rug catches. Freezes the whole room.",
                "Can we keep a warm floor under a low door?",
                "Weave the corner flat.",
                "Put a leather slide on the corner.",
                "I'll change to a flat weave at the threshold.",
                "A little leather runner where the door brushes the wool.",
                "This corner needs to survive a hundred visitors a day.",
                "And a hundred wet boots. Nobody wipes both feet.",
                "Pass me that little door. I'll drag the edge across it.",
                "The flat weave slipped under. Still a double layer at the heel.",
                "The leather took the scrape. The wool didn't move.",
                "Run your hand over that corner. Feel how low it goes?",
                "That smooth strip is where the door meets the floor.",
                "I'll put my other boot to work tomorrow.");
            case FAN->new ProofStory(
                "A Breeze for Two",
                "Two fan handles tied together. Have I found a new kind of scissors?",
                "The cook needs a breeze at both ends of the stove.",
                "Last time the flour went straight in my face.",
                "Where should the air go when I close the handles?",
                "Turn the ribs outwards.",
                "Give both fans one slow stroke.",
                "I'll point the leaves away from the flour bin.",
                "I'll pull the two leaves with one long cord.",
                "A double fan for the cook. Keep it away from the flour.",
                "How do we know it works without a little flour?",
                "Use these paper scraps. I've only just washed my hands.",
                "Both scraps moved apart. The one in the middle stayed put.",
                "One long pull. Just enough to lift the corners.",
                "That's the safe spot between the leaves. Put a pinch of flour there.",
                "Pull the cord and count to three. Feel that little breeze?",
                "Next time I'm standing in the middle.");
            case SWEETS->new ProofStory(
                "The Smallest Spoon",
                "I picked a silver spoon out of the sugar. It has a hole in it.",
                "I'm trying to give every child the same number of sweets.",
                "The smallest one always waits at the back. She knows what happens.",
                "How do I keep one portion for whoever comes last?",
                "Leave a pocket in the scoop.",
                "Count them into little paper cups.",
                "A hidden pocket. I'll tip it out at the end.",
                "I'll stand the cups in a row and fill them all together.",
                "The last child in line is short a sweet again.",
                "You could send her to the front tomorrow.",
                "Somebody else would be last. Give me the scoop.",
                "There it is. One more portion in the bottom.",
                "Every cup has two. Even the one behind the handle.",
                "Turn it over. There's a little door in the scoop.",
                "Count the cups with me. Now look behind the handle.",
                "I'll take the last place tomorrow and see what happens.");
            case HARP->new ProofStory(
                "The Player's Thumb",
                "I thought this was a shell. It fits right over my thumb.",
                "It's for a player who's lost the callus on her hand.",
                "She stopped halfway through the dance. We all went down like skittles.",
                "How do I keep a hard edge off a sore thumb?",
                "Line the shell with felt.",
                "Bend a soft loop for the finger.",
                "A thin strip of felt on the inside. She can slip it off.",
                "I'll make a loop so the next finger can take the strain.",
                "Somebody needs a way to play with a sore hand.",
                "I'll try it first. My fingers aren't used to strings.",
                "Just draw it across this one. Tell me where it rubs.",
                "The felt stayed against the thumb. No mark on the skin.",
                "The loop took the pull. I didn't need my thumb at all.",
                "Slip it on. The felt should sit just above the nail.",
                "Hook your finger here and leave your thumb loose.",
                "We'll practise standing up before the next dance.");
            case KEEL->new ProofStory(
                "The Dry Pocket",
                "You left a tiny boat in a puddle. The cargo's soaked.",
                "That's the pocket where a ferryman keeps his letters.",
                "He brought me a note last week. All I could read was my own name.",
                "Can we keep one little space dry under a wet seat?",
                "Raise the lip round the lid.",
                "Hang the pocket under the seat.",
                "I'll give the lid a high rim and a drain at the back.",
                "A hanging pocket. The water can run straight down behind it.",
                "We have a model boat here with a very important letter aboard.",
                "I'll give you a penny if I can still read it after the trip.",
                "Keep your penny dry too. Tip the boat towards me.",
                "The high rim sent the water out the back. The ink held.",
                "The pocket swung clear of the drip. You owe me a penny.",
                "Watch the water find the little drain behind the lid.",
                "Lift the seat. There's the letter, just where we left it.",
                "I can read it. He wants his coat back.");
            case MILL->new ProofStory(
                "The Sleepy Sail",
                "I pulled this little sail out of the grain sack.",
                "I wanted to know how little wind would turn it.",
                "I could hear the axle squeak all night. It never went all the way round.",
                "Where should I put the last scrap of canvas?",
                "At the tips to catch a faint breeze.",
                "Near the hub to keep it steady.",
                "Long tips, then. It'll feel the first breath of wind.",
                "I'll bring the weight in close. No more rocking back and forth.",
                "A small sail that won't get past the first quarter turn.",
                "If you want a breeze I'll open the door.",
                "Leave it shut. Let's see what one breath will do.",
                "It turned before I finished breathing out. The tips caught it.",
                "The axle went right round and settled without a squeak.",
                "Breathe across the tips. Gently. You hardly have to try.",
                "Push it a quarter turn. It'll finish the rest itself.",
                "I'll listen for it tonight. I hope I hear nothing.");
            case WAVE->new ProofStory(
                "A Pearl in a Glove",
                "I nearly threw out this glove. There's a hard lump in the thumb.",
                "It's a practice pearl. I lose the small ones when my fingers go numb.",
                "We spent a whole tide looking for one on the jetty.",
                "Where can I put a pearl while I've still got both hands full?",
                "Sew a pocket at the cuff.",
                "Catch it in a loop between the fingers.",
                "A pocket I can push open with my chin.",
                "A thread between two fingers. It closes when I make a fist.",
                "The divers need somewhere to keep a wet pearl.",
                "What happens when they turn the glove inside out?",
                "We'll try it over this dish. Somebody watch the floor.",
                "The cuff folded over the pocket. The pearl stayed dry enough.",
                "The loop closed on the pearl. I shook it as hard as I could.",
                "Lift the cuff. It makes a little roof over the pocket.",
                "Open your fingers slowly. Catch it in the dish.",
                "That's one tide we can spend on something else.");
            case WHALE->new ProofStory(
                "The Smallest Wake",
                "There are little paper fins in every bucket along the quay.",
                "I'm marking where the ferry wake reaches the nursery pool.",
                "The calves like the waves. The keepers get soaked.",
                "How do we tell a good wave from one that'll wash over the side?",
                "Let the water lift a bright fin.",
                "Draw a line that turns dark when wet.",
                "I'll give the fin a hinge. It can stand up to warn us.",
                "A pale stripe under the rim should show the high water.",
                "We need a warning for the people leaning over the calf pool.",
                "They lean further in when you shout. I've tried.",
                "We'll give them something to watch right under their noses.",
                "The fin stood up before the water reached the lip.",
                "The stripe went dark a finger below the edge. Time to step back.",
                "Lift this end. Watch the bright fin come up.",
                "Tip a little water in and wait for that stripe to change.",
                "So the calves get their waves and I get dry socks.");
            case LOBSTER->new ProofStory(
                "The Patient Claw",
                "Found a little wooden claw in the bottom of my bucket.",
                "It's for opening a trap without reaching past the real claws.",
                "The last person to try that still eats with the other hand.",
                "How can I lift the catch from a safe distance?",
                "Fit a hook on a long handle.",
                "Thread a loop through the catch.",
                "I'll curve the hook so it can't slip under the lid.",
                "A loop at the back. You'll be able to pull it from either side.",
                "This is the first crab trap I've seen with its own claw.",
                "Can I open it in a thick glove?",
                "Keep the glove on. I'll hold the lid down.",
                "The hook took the weight. Plenty of room for your glove.",
                "The cord lifted the catch from both sides. Mind the lid.",
                "Slide the hook under the catch. Keep that other hand in your pocket.",
                "Stand over there and pull the loop. See? It's open.",
                "I'm keeping both hands in my pockets until the pot's empty.");
            case HELM_WHEEL->new ProofStory(
                "The Returning Spoke",
                "There's a little rudder tied to my broom handle.",
                "I need to see what the wheel does when a pilot lets go.",
                "A wave once spun mine so fast it knocked my cap into the harbour.",
                "How do I slow the return without making it hard to steer?",
                "Let a leather band drag on the rim.",
                "Give the hub a small counterweight.",
                "I'll fit a loose band that tightens on the way back.",
                "A little weight under the hub. It should settle in the middle.",
                "Here's a wheel that stole a cap from the watch.",
                "That was a fine cap. How fast was the wheel turning?",
                "Fast enough. Stand back while I let it go.",
                "The band caught on the first turn. Easy to pull the other way.",
                "The weight went straight down. The wheel stopped at the mark.",
                "Hold that leather strip. Feel it tighten as the spoke comes back?",
                "Take your hand away and watch the weight find the bottom.",
                "Good. The next cap comes out of my pay.");
            case LIGHT->new ProofStory(
                "The Fog Window",
                "I can see my face in your glass. It's all little drops of water.",
                "The beacon window clouds up inside on cold mornings.",
                "I've been sent up there with a rag three times before breakfast.",
                "What would keep a clear patch in the middle?",
                "Cut a vent under the pane.",
                "Run a warm strip round the rim.",
                "I'll draw a little shutter at the bottom to let the damp out.",
                "The lamp could warm a copper strip right round the frame.",
                "There's a patch of fog on the inside of the beacon.",
                "How far can anyone see through that?",
                "About as far as my thumb. Pass me the little frame.",
                "One breath through the vent and the centre cleared.",
                "The copper warmed the glass. The last drop ran down the edge.",
                "Open this little shutter. Watch the cloud lift from the middle.",
                "Touch the rim. Now look through the clear spot.",
                "I'm taking the rag to breakfast. It can have a rest too.");
            case NET->new ProofStory(
                "The Basket That Shrinks",
                "Your basket fits inside my dustpan today. It didn't yesterday.",
                "I'm trying to fold a landing net with one hand.",
                "I need the other hand for the rail when the ferry comes in.",
                "Where should the rim give way?",
                "Hinge it opposite the handle.",
                "Let the cord pull the rim closed.",
                "A hinge at the far end. I'll leave the handle stiff.",
                "A draw cord along the edge. One pull should gather it.",
                "We've got a landing net that has to fit in a coat pocket.",
                "I'll lend you a coat. I'd like it back dry.",
                "Try it with the wooden fish. I'll hold the rail.",
                "The hinge closed over the fish. Plenty of room for the tail.",
                "One pull on the cord and the whole rim came together.",
                "Press the handle here. Watch it fold round the tail.",
                "Pull the little knot by your thumb. That's the whole net packed.",
                "I've got a pocket for that. What do I do with the fish?");
        };
    }
}
