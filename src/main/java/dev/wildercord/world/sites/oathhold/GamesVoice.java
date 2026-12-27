package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;

/** Sixteen people came in on the last awning. Ask about the seam,
 * the missing cuff and the clerk with one bare wrist. */
public record GamesVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    private record Voice(String first,String question,String answer,String again){}
    private static final Voice[] WORDS={
        // Sun 0 · Yun Redcap
        new Voice("Can you see that stitch in my hair ribbon? Ash says it makes my head a splendid target.",
            "Who gave you the ribbon?",
            "My father crossed the last stretch of water on Red's awning. This is one corner. When I bow, there's a little of him still bowing.",
            "Watch Ash's back heel. If it comes up, I have about a breath to get out."),
        // Sun 1 · Ash the Reader
        new Voice("Do me a favour and look at his elbow. Tell me if you see anything odd.",
            "What should I look for?",
            "He lifts it a finger before he steps. I know him better than anybody. Still can't get my shoulder out of the way.",
            "He saw you looking. There goes my one advantage."),
        // Sun 2 · tea
        new Voice("Go easy on the green pot. It has kept three clerks up all week.",
            "What's in the blue one?",
            "Plum skins. A young woman used to bring them to me by the sack. Ever hear of a bell rope smelling of plum? I have.",
            "My green pot finally slept. Cracked right down the middle."),
        // Sun 3 · pie
        new Voice("Mind the little splits on top. They let the dragon out.",
            "A dragon in a pie?",
            "My lad wouldn't eat vegetables. I told him that steam was a dragon. I think he's feeding half his pie to it.",
            "He's decided the dragon will eat turnips. We have a deal."),
        // Sun 4 · steel
        new Voice("Two edges for practice, please. Leave a little daylight between them.",
            "Who taught you to blunt a blade?",
            "Red. Her first day here she cut the strap on her own boot. I have never seen a foot go so red.",
            "Three practice blades back already. I ought to charge by the dent."),
        // Sun 5 · silk
        new Voice("A strip for a wrist? Enough left to go round twice.",
            "Why keep that rag?",
            "I know this seam. I stitched it myself. The very last to come down. I stood there laughing like an idiot when I saw the first sailor crawl out of it.",
            "My stitches have been further to sea than I ever will."),
        // Sun 6 · laurel
        new Voice("Green sprig for the winner. Brown for whoever gets back up.",
            "Which would you take?",
            "I was flat on my back before the first bell stopped ringing. Somebody had the sense to hand me a branch with a little bird in it.",
            "Found that bird again. I envy its left hook."),
        // Sun 7 · drum
        new Voice("Put your fingers on the rim and count with me. One, one, two.",
            "Did you hear the first bell?",
            "I was skinning this drum at the time. Could hardly hear a thing. Then all the window panes along the street started to move.",
            "Try counting the feet instead. That was my trick before I lost the ear."),
        // Sun 8 · plate
        new Voice("Choose a size quickly. A small head looks just as brave on a very large plate.",
            "Which dent is yours?",
            "That one under the lip. I went out to fetch my son and found he'd put a saucepan on his head. He got home with better armour than I did.",
            "A child wants the dent made larger. Apparently it makes you faster."),
        // Sun 9 · fish
        new Voice("Don't let the smell carry. My husband thinks I'm resting.",
            "Still keeping watch?",
            "He comes past after the first round with a cold cloth under his helm. If I go home, who will tell him to take it off and eat?",
            "He's eaten two already. A remarkable recovery."),
        // Sun 10 · noble
        new Voice("I've put down a crown on the one in red. What are my chances?",
            "Do you know him?",
            "Yun's father carried me up a flight of steps with a broken wrist. I promised I'd always cheer loud enough for two.",
            "My voice has gone. Could you take the next round for me?"),
        // Sun 11 · clerk
        new Voice("Write your name on the dry side. That one's wet through.",
            "Was there a prize?",
            "A purse for the winner and a year's place in the Guard. Nobody could quite manage to lose. Took me all night to find the right column.",
            "I made a new column. I called it the cost of coming home."),
        // Sun 12 · guard
        new Voice("Walk round the back if you need a moment. It gets a bit hot in here.",
            "Why the empty chair?",
            "The old keeper sits there. Leaves it open through the first round in case Red should want to hear his apology.",
            "She came as far as the post this time."),
        // Sun 13 · promoter
        new Voice("Best seat is beside the bell. You can hear the silk in the hilts.",
            "Can I fight?",
            "Come onto the sand and find the caller. Five names on the slate. If you bring down Red, a smith will look after your tools.",
            "That caller has a voice like a falling mill. Follow your ears."),
        // Sun 14 · fan
        new Voice("Quick, who's ahead? I sneezed.",
            "Who are you here for?",
            "The quiet one. Won't say two words to me at the shop. Can talk for ages with a sword.",
            "Ash waved. Probably meant it for you. Let me have this one."),
        // Sun 15 · baker
        new Voice("Yun likes the heels. Saves me carrying them all the way back.",
            "What's that you shout?",
            "Bread up! He's been delivering for me since he was nine. Gets his hands up every single time.",
            "His guard's much higher today. Maybe I'm finally getting through."),
        // Sun 16 · scribe
        new Voice("Could you lean a little to the left? Perfect. You're my margin.",
            "May I see?",
            "There's the point, the guard and the wrist. The rest I have to draw from memory. I'm always a boot behind.",
            "I've got the boot. Now where did the hand go?"),
        // Sun 17 · sweeper
        new Voice("Lift your foot. There, a nice new penny under it.",
            "Is it yours?",
            "It is now. Six more like it and my little sister can have her own place at the rail. We take turns at the moment.",
            "Five more. This is a very good street."),
        // Sun 18 · buyer
        new Voice("Strong tea, they told me. I've had a cup and I can hear colours.",
            "What does red sound like?",
            "Almost like a bell, very far away. Reminds me of the night my brother brought home sixteen extra mouths for supper.",
            "Blue sounds like my brother trying to find a clean plate."),
        // Sun 19 · tailor
        new Voice("Keep your sleeves clear of the rope. I had to cut a girl loose once.",
            "The bell ringer?",
            "Little hands. Little blue cuffs. I still have the scrap. Whoever sewed those little stars on it did the work by candlelight.",
            "See the backwards star? The moon gate tailor used to sign every cuff that way."),
        // Sun 20 · visitor
        new Voice("If I stand on my toes I can just about see the ship.",
            "You're a long way from the water.",
            "My first day on shore I walked until my legs stopped rocking. Ended up right here. Still do it every time we come in.",
            "If you see me rocking now it's only because we're winning."),
        // Sun 21 · guest of the school
        new Voice("You'll have to walk with me. I have a letter for Red and I'm working up the nerve.",
            "What's in it?",
            "It took three sittings to get the first stroke of her name right. The rest came in a rush. Our Ember master likes to start a cut like that.",
            "She wrote back. A whole page in that enormous hand."),
        // Sun 22 · guest of the school
        new Voice("Race you to the pie stall. Ready?",
            "How do you get there so fast?",
            "Our Gale boys used to catch leaves on a blade. You have to set off before the wind turns. See which way my toes point before you say go.",
            "I missed a step looking for you. Take the win."),
        // Sun 23 · guest of the school
        new Voice("Walk heavy enough and you can feel a hollow under the street.",
            "What's down there?",
            "Drains, I expect. At Stone I used to feel for loose tiles before a fight. Couldn't hold my ground for a month after I came down here.",
            "I found a loose one. You can hear the little river under us."),
        // Sun 24 · guest of the school
        new Voice("I came down to taste a pear before it was put in a jar.",
            "Are there no fresh pears at home?",
            "At Rime the skin would split before it was ripe. We used to warm them inside our coats. Sometimes that worked.",
            "Terribly messy things. I'd like another."),
        // Sun 25 · guest of the school
        new Voice("Keep the cup steady. The leaves have something to say.",
            "About the bout?",
            "About my hands. I can't hold the cup level the day after Thunder practice. I like to see how long it takes the water to settle.",
            "Perfectly calm today. Tomorrow it starts again."),
        // Sun 26 · guest of the school
        new Voice("You look like someone who knows how to get a horse up a flight of stairs.",
            "Why would you want to?",
            "The old mare at Verdant likes to watch a fight. She used to come right up to the practice rail and nudge the loser.",
            "A lad at the gate says she'll have to buy a ticket."),
        // Sun 27 · guest of the school
        new Voice("Have you seen a hook about the length of my thumb?",
            "What did you catch?",
            "A cloak. Whoever passed between me and the lock was quicker than the best of us at Hollow. Look for a man with a fish on his shoulder.",
            "Found the fish. The man gave me quite a talking to."),
        // Sun 28 · guest of the school
        new Voice("I can only stay until the lamps go up. There's a wager at home.",
            "What wager?",
            "At Starlit, whoever counts the first seven stars picks the next lesson. I'm going to ask for the one that ends on a knee.",
            "I got six. By the time I found the last one the kitchen boy had won."),
        // Sun 29 · quay
        new Voice("A little to your left. I'm checking the knots on the silk.",
            "You're from the harbour?",
            "I tied those knots with wet hands the night the water came over the steps. Now I go round twice a day and make sure every one can be undone.",
            "All good. Go and enjoy the show."),
        // Sun 30 · quay
        new Voice("Hold the end of this ribbon, will you?",
            "Another banner?",
            "A measure for a new mast. We sawed the old one in half for a stretcher. The man it carried wants to make me a new one.",
            "He's carved a little pair of feet where the mast goes in."),
        // Moon 0 · Miro West
        new Voice("Listen to the steps. She can run backwards faster than I can chase her.",
            "Why face west?",
            "First time I took the ferry in, the sun was a penny on the rim of that roof. I wanted to put my sword straight through it.",
            "I missed the sun but I got her sleeve. That will do for today."),
        // Moon 1 · Lark Underbell
        new Voice("He keeps trying to put me up against that rail. Good luck to him.",
            "How do you get away?",
            "My aunt mended sails. She could thread a needle in a gale. Stand still until there's a gap and let the weather do the rest.",
            "He's worked out the trick. I'm going to have to give him a turn at the rail."),
        // Moon 2 · fish
        new Voice("One tail or two? The biggest one's been spoken for.",
            "Who's hungry?",
            "The keeper lost a tooth on a fish bone last winter. Ever since, he comes to me for the biggest one I can find. Trying to even the score.",
            "He's still at it. I've lent him a spoon."),
        // Moon 3 · tea
        new Voice("I'll pour. You keep an eye on that bell.",
            "Expecting company?",
            "A girl used to stand on my stool to reach the rope. Always left a little mark of plum on the seat. I keep the stool here just in case.",
            "Someone's wiped the stool. It looks bare."),
        // Moon 4 · laurel
        new Voice("Hand me a leaf and I'll tell you how old it is.",
            "How old is the silver one?",
            "Old enough to remember a girl in a blue coat holding her father's place at the rope. She had a bigger voice than he ever did.",
            "New buds on the old tree. One for every voice on the rail."),
        // Moon 5 · steel
        new Voice("I've got a silver tooth in this drawer if you're missing one.",
            "How did it get here?",
            "Blue wanted one to go with his medal. Took it out after his first apple. Cold as a lump of ice, he said.",
            "Might work it into the guard of a sword. Give it some bite."),
        // Moon 6 · pie
        new Voice("Lift the lid, but keep your nose out.",
            "Who's the second pie for?",
            "The boy with the bad leg. I bake him a little one with a soft crust on the mornings it rains. Some things you remember in your bones.",
            "He walked here without a stick today. Still took his pie."),
        // Moon 7 · plate
        new Voice("Lift that visor for me. Tell me if you can see my fingers.",
            "Is it too narrow?",
            "The last owner stepped on a very small dog and retired from the Guard in shame. I've been filing the eyes wider all week.",
            "The dog comes by for scraps. I've been trying the new fit on him."),
        // Moon 8 · silk
        new Voice("Do you like this little star? I sew one on each cuff in case a child goes missing.",
            "Have you sewn one backwards?",
            "Every single one. I stitched a pair for the keeper's girl. Blue of the sky after rain. She lost a cuff the night the awning fell.",
            "She comes down with the keeper's books now. Look for one bare wrist."),
        // Moon 9 · drum
        new Voice("Try the skin with the heel of your palm.",
            "Why does it rattle?",
            "My daughter dropped her first tooth through that little hole. She's a fine fencer now. I keep time for her from here.",
            "Lark heard the little rattle all the way up on the stage."),
        // Moon 10 · noble
        new Voice("I can see the water from my seat. I like to keep an eye on it.",
            "Afraid of another wave?",
            "Every few weeks I lose the street in my sleep. I come down first thing and buy an apple from the boy on the corner. That usually does it.",
            "Two apples today. He remembered your face."),
        // Moon 11 · clerk
        new Voice("The keeper will take your name when he's ready. I'll take your word until then.",
            "Why just the one cuff?",
            "I needed both hands for the rope. Father took the blame. He always planned to tell the judges, but the longer you leave it the larger it gets.",
            "One ring was all I could manage. Still, they heard me at the water."),
        // Moon 12 · guard
        new Voice("Go on through. I like a bit of shade myself.",
            "Do they ever let you fight?",
            "I take a turn in the middle when the benches are empty. It's peaceful. You can hear the leather creak before a thrust.",
            "Nearly had the keeper this morning. He's still quick."),
        // Moon 13 · promoter
        new Voice("Five bouts in there. Make a name for yourself and the whole street will know.",
            "What do you win?",
            "Beat the man with the standard and show a tailor your empty hand while crouching. You'll come down from a roof like a feather.",
            "The rooftops are a fairground of their own. Take a bundle of letters up there."),
        // Moon 14 · fan
        new Voice("I'm supposed to whistle when he takes a step to the left.",
            "Does it help?",
            "It used to. He's started doing it just to hear me whistle. I'll be lucky if I can speak tomorrow.",
            "Guess which way he stepped."),
        // Moon 15 · baker
        new Voice("Keep the ball of your thumb between your teeth. Helps with nerves.",
            "Aren't they safe up there?",
            "They're my two apprentices. Every nick on a knuckle is another morning of me making all the little twists in the bread.",
            "They made me a knot shaped like a pair of hands. Nicest apology I've had."),
        // Moon 16 · scribe
        new Voice("How many times did those two meet in the middle?",
            "You're keeping score?",
            "I'm trying to. My wife and I have a little wager. Whoever comes closest gets the other one's pillow tonight.",
            "I'm sleeping on a book again."),
        // Moon 17 · sweeper
        new Voice("Don't mind me. I'm waiting for the little white bits to come down.",
            "What white bits?",
            "The crowd throws blossoms when the day is done. I keep a handful for my mother. Her room's a long way from the trees.",
            "Found a red one. She'll like that."),
        // Moon 18 · buyer
        new Voice("I have a ribbon for each team. Which should I pin first?",
            "Why wear both?",
            "My children picked different schools. Every match I go home with a sore throat and two entirely different stories.",
            "The ribbons have got themselves in a knot. Just like my two."),
        // Moon 19 · tailor
        new Voice("Stand there while I measure you with my eyes. Perfect.",
            "What am I wearing?",
            "A cloak down to your ankles, a lining the colour of grass, a pocket exactly right for a warm pie. I've been hungry since dawn.",
            "I've put two pockets in. There's room for a tart."),
        // Moon 20 · visitor
        new Voice("Do you remember where we put the little boat?",
            "Did you come up the canal?",
            "Walked. My son made the boat from a score sheet and let it go in the lock. Wants to see if it can beat us to the sea.",
            "It won. He says we can go home now."),
        // Moon 21 · guest of the school
        new Voice("I'm due back at the library when the sand runs out.",
            "Can you tell how long?",
            "I've spent ten years at Hourglass. I can tell you how long a page takes to turn in a draught. A good bout, though, can swallow an afternoon.",
            "It's dark at my desk. Nobody will have noticed."),
        // Moon 22 · guest of the school
        new Voice("Mind my foot, please. I've got a blister the size of a coin.",
            "From the dance?",
            "We practise a turn at Crimson until the floor remembers it. Then the musicians put the beat in the wrong place just to spite us.",
            "Will you keep time for me? I think I can do it now."),
        // Moon 23 · guest of the school
        new Voice("Hear the little double knock? That's my boat.",
            "You've come a long way.",
            "I followed the coast down from Tide. In the last mile I heard every single name I knew called out from the quay.",
            "Hard to leave when you've been welcomed like that."),
        // Moon 24 · guest of the school
        new Voice("I ought to have my eyes on the gate. Don't tell anyone.",
            "Have you seen a way through?",
            "Past the tall one? I would invite the thrust and take a step inside the guard. At Iron we call that borrowing an arm.",
            "Borrowed an arm, gave back a bruise. He was very gracious about it."),
        // Moon 25 · guest of the school
        new Voice("All this shade and nothing planted in it. Terrible waste.",
            "What would you grow?",
            "A little thyme by the steps. We plant it between the stones at Dune. Smells wonderful when the whole school comes running down.",
            "I found a crack in the paving. Come back in the spring."),
        // Moon 26 · guest of the school
        new Voice("I have a message for whoever loses the next bout.",
            "Bad news?",
            "My teacher at Echo says to listen for the crowd the first time you go down. Half the people you hear are asking you to get back up.",
            "I had to give it to both of them."),
        // Moon 27 · guest of the school
        new Voice("Do they let you in before breakfast here?",
            "When do you train?",
            "At Dawn I have to catch the sun on the edge of my sword. By the time the light gets down this street I'll have eaten twice.",
            "There it is. Just over that blue flag."),
        // Moon 28 · guest of the school
        new Voice("I must have tried every tea in the city.",
            "Which one's safe?",
            "They all are. At Venom we learn to tell the leaves apart by smell. I came here to forget the lesson and have one with a little cream.",
            "I think I'll take a jar back with me."),
        // Moon 29 · quay
        new Voice("Give that bell a good pull for me. My arm's still in a sling under here.",
            "What happened to it?",
            "I went over the side for a little dog. The dog swam home. I had to be fished out with a net.",
            "Little brute comes to the window every day now."),
        // Moon 30 · quay
        new Voice("I need someone to stand here and clap once.",
            "How did that sound?",
            "Fine and clear. There's a board under the stage that used to rattle like an old pan. Now I can hear the swords again.",
            "My little wedge is still holding.")
    };
    static int voices(){return WORDS.length;}
    static String story(int i){return WORDS[i].answer;}
    private static String address(int index){
        var a=PEOPLE.get(index);
        return "games/"+a.lx()+"/"+a.lz();
    }
    static int cuff(VisitorBook book){return book.find(address(PEOPLE.size()/2+11));}
    private GamesShift role(){return resident.games;}
    private static Choice ask(String text,int to){return new Choice(Component.literal(text),to);}
    private static final Choice MORE=ask("One more thing.",0);
    private static Page line(String s,int memory){return new Page(Component.literal(s),memory,MORE);}
    @Override public String key(){return address(role().index);}
    @Override public Component place(){
        var school=GamesGuest.find(role().index);
        if(school!=null)return Component.literal(school.banner()+"   ·   Visiting the Games");
        return Component.literal(role().road.day()?"Sun Gate   ·   Red":"Moon Gate   ·   Blue");
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){resident.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook book){return speak(n,book,0);}
    private Trade trade(){
        return role().slot<2 || role().slot>=10?null:role().road.row().get(role().slot-2).trade();
    }
    private boolean fedHere(){
        var counter=trade();
        return counter==Trade.FISH || counter==Trade.PIE || counter==Trade.TEA;
    }
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        if(!resident.willing(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))
            return new Page(Component.literal("Let's talk after the watch has gone."),0);
        if(n==4 && fedHere())return line(RingCall.lunch(p,trade()),0);
        return speak(n,book,RingCall.calls(p));
    }
    private Page speak(int n,VisitorBook book,int marked){
        var line=WORDS[role().index];
        int last=book.find(key());
        boolean red=role().road.day();
        if(n==1)return line(line.answer,last|1);
        if(n==2){
            if(marked==3)return line("Both teams claim you now. Ask for lunch at a pie, tea or fish stall each morning. Win on the sand and we'll come down to dress your wounds.",0);
            if((marked & (red?1:2))!=0)return line(red?
                "Blue is on the other side of the sand, through the south gate. Listen for a drum.":
                "Make for the north gate, through the sand. Look for the red ribbons over the road.",0);
            return line("By the low stage, use an empty hand on the gold bell post when the blades spark. A whistle in the air won't do. Call a touch for each team and eat with us for life.",0);
        }
        boolean joined=role().road==MOON && role().slot==11 && book.find(address(19))>0 && book.find(address(PEOPLE.size()/2+8))>0;
        if(joined && n==3)return new Page(Component.literal("You found my other cuff. I thought Father had drowned. Then I heard the swearing from under all that red cloth and knew it had to be him."),last|1,
            ask("He'd be proud of you.",5),ask("I'll keep your secret.",6));
        if(joined && n==5)return line("I'll tell the judges myself. You could come with me, if you've a minute. I'm ready to be the girl who rang early.",3);
        if(joined && n==6)return line("Thank you. Just for a little while. Let him be the hero on the night he was so frightened.",5);
        String opening=(last&2)!=0?"They've put my name on the rope now. Come read it with me.":
            (last&4)!=0?"Father thinks you have a very kind face. I told him I agreed.":
            last>0?line.again:line.first;
        var first=ask(last>0?"Tell me that again.":line.question,1);
        var second=ask(marked==3?"What comes with both colours?":"How do I call a touch?",2);
        if(joined || fedHere() && marked==3){
            return new Page(Component.literal(opening),0,first,second,
                joined?ask("A blue cuff with a backwards star.",3):ask("May I have lunch with you?",4));
        }
        return new Page(Component.literal(opening),0,first,second);
    }
}
