package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.BENCH;
import static dev.wildercord.world.sites.oathhold.MarketTalk.Words;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Conversations about public city books. A reader knows the page that
 * was open. Only a former companion gets to hear their own answer again.
 * No player-written text is copied into dialogue or saved history. */
enum OpenPage {
    WEIGHT("Behind the Dial","Apprentice",0,"The bells from the north made it tremble.",
        "I've just been reading Behind the Dial. Here, put your hand flat on the wood.",
        "What did the apprentice feel?",
        new Words("At midnight the bells made that great weight shiver. Do you suppose your hands can tell time before your ears do?",
            "Try it with your eyes shut.","You'd have to count the strokes.",
            "Oh, that's good. You can feel a footstep through this bench. Even a small one.",
            "I'd lose count as soon as somebody spoke. There. I just did."),
        new Note("eyes shut at the dial","I tried it with my eyes shut, like you said. I can tell a footstep from a falling tool."),
        new Note("counting the strokes","I tried counting the strokes. Somebody asked me the time halfway through.")),
    CHARGE("Behind the Dial","Apprentice",1,"the clerk said they meant to make her pay.",
        "I'm at the second page of Behind the Dial. The apprentice stopped laughing right there.",
        "What did the clerk say?",
        new Words("They thought a girl could move the clock hands herself. The apprentice laughed. Then the clerk said they'd charge her.",
            "Who else saw the wheels?","Suppose the girl heard them laugh.",
            "The clockmaker. I'd look for that book by the windows first. Ask about the teeth.",
            "Oh. I'd been so angry about the money I didn't think of her standing there."),
        new Note("wheels as witnesses","I like your idea of asking somebody who knows every tooth on the wheel."),
        new Note("a laugh at the dial","I keep hearing that laugh from the girl's side of the desk. You made me think.")),
    WAGES("The Sixth Hour","Assistant to the Treasurer",0,"a girl who rang the dawn bell.",
        "Look at all the sixes. The Sixth Hour is a very strange account.",
        "Six hours of what?",
        new Words("They've costed a baker's time, lamp oil and six hours for a girl at a bell. How do you put a price on that?",
            "Pay her as a ringer.","Start with the lamp oil.",
            "You'd pay her for the work, then. I like that. Carrying a note ought to count too.",
            "Six hours of light buys a lot of time to get people in off the water."),
        new Note("a ringer's pay","I told you I liked your rate for a bell ringer. I'd take that job gladly."),
        new Note("six hours of light","You counted the hours of light. I keep thinking how far a boat could go in six.")),
    LEDGER("The Sixth Hour","Assistant to the Treasurer",1,"the right side is for people we owe money to.",
        "I turned the account round. Her name's on the left.",
        "Does the side matter?",
        new Words("The right side is for money we owe. Imagine doing the work, then seeing your name in the other column.",
            "Read it from the clerk's seat.","Where's the original?",
            "Exactly. Turn it with me. See where she belongs now? Whoever wrote her name read it from the street.",
            "There's a brass mould at the mint. I'd trust that over a copy in somebody's pocket."),
        new Note("the clerk's side","I always read a ledger from the clerk's side first now. I blame you."),
        new Note("a name in brass","You asked where the original was. If it's in brass, ink won't put it right.")),
    STROKES("A Clock Is a Promise","Clockmaker",0,"The short hand is gold.",
        "The clockmaker says you can read the hour in the dark.",
        "Even with a white hand?",
        new Words("The long white hand takes an hour to come round. If the lamps go out, what do you look for?",
            "The short hand in gold.","I close my eyes and listen.",
            "It only needs a little light. The trouble is, I'm usually the one who forgot the lamp.",
            "Good. I was trying to catch you out. The clockmaker counts the strokes too."),
        new Note("a gleam of gold","I still look for that glint of gold you told me about when the lamps go out."),
        new Note("listening for the hour","I still think of you when I hear the strokes through a closed shutter.")),
    TEETH("A Clock Is a Promise","Clockmaker",1,"Take either stair along the windows up to the wheels.",
        "The clockmaker left directions. I've drawn them twice and got two different stairs.",
        "Which stair did they mean?",
        new Words("Either one by the windows, it says. Then two flights to the flags. Want to guess what I underlined?",
            "The flags?","The part about the teeth.",
            "It'd be lovely up there. I don't know if I've got those last two flights in me.",
            "Still good, the clockmaker says. No broken teeth to blame for a missing hour."),
        new Note("two more flights","When I get as far as the wheels I remember you and those last two flights."),
        new Note("unbroken teeth","You picked out the bit about the teeth straight away. I nearly missed it.")),
    PICKLES("Half a Fish","Len the Steward",0,"Two pickles if you show us your hands and there is tar on them.",
        "Len's idea of a fair portion has me looking at my hands.",
        "What's the going rate?",
        new Words("Half a fish for everyone. Two pickles for tarry hands. Would you give me the pickles?",
            "Let me see those palms.","For you? Both of mine.",
            "There's a mark by my thumb. No, you're right. That's ink.",
            "Both? You know I'd have to give you half my fish. There goes Len's arithmetic."),
        new Note("a mark by the thumb","Have a look at my palms. I'm still trying to earn those two pickles."),
        new Note("two pickles for a friend","Offering me both your pickles. That's going to be hard to beat.")),
    PRESENT("Half a Fish","Len the Steward",1,"It was a present for the cat.",
        "The boy brought a whole dead fish in his pocket. His coat must've been dreadful.",
        "What was the knife for?",
        new Words("Len says it was a present for the cat. I hope somebody helped the boy cut it up.",
            "The cat would manage.","Think of the pocket.",
            "I can see the boy waiting so politely with his hand out while the cat gets to work.",
            "Inside out, plenty of soap, then hang it right up high. Out of reach of the cat."),
        new Note("the cat's present","Whenever I see a cat waiting by the door I think of that fish and your grin."),
        new Note("a fish in a pocket","You made me wonder how long it takes to get a fish smell out of a good coat.")),
    CHIMNEY("Room Six","A guest upstairs",0,"Our cook put them behind the chimney.",
        "Somebody saw those tide records come through Room Six. The pages were dripping.",
        "Where did the cook put them?",
        new Words("Behind the chimney. All tied up with a strip of blue cloth. Would you undo the bundle?",
            "Before it dried together.","I'd keep the knot intact.",
            "With a knife between the leaves, perhaps. One number stuck to another and you've lost a whole tide.",
            "Might be the only thing someone recognises. A particular way of tying a knot."),
        new Note("wet leaves by the chimney","I can see what you meant about the wet pages. Numbers laid over other numbers."),
        new Note("a blue knot","I'm glad you thought to save that knot. I'd have pulled it loose.")),
    DAUGHTER("Room Six","A guest upstairs",1,"The man in grey was outside all night, counting boats.",
        "The guest in Room Six says the baker's daughter came for the bundle after dark.",
        "Was anyone watching?",
        new Words("There was a man in grey outside all night counting boats. Do you think he'd have noticed her?",
            "Counting is hard work.","He might have heard the door.",
            "Especially after dark. One light behind another and you have to begin again.",
            "True. I'd hear a hinge from the end of the pier. Old habits."),
        new Note("counting boats after dark","I think you're right about losing count. Two lights can look so like one."),
        new Note("a hinge after dark","I listen to doors more closely now. You told me a hinge could give someone away.")),
    SOUP("The Third Pot","Nim, soup runner",0,"One more boat. One more mouth.",
        "Nim kept a whole pot hot on the balcony for people still coming in.",
        "How long did Nim wait?",
        new Words("Someone on the pier kept asking for one more bowl. How would you make the last of it go round?",
            "Tear in a heel of bread.","Keep the pot covered.",
            "Good and thick. And give the crust to whoever had the longest wait.",
            "Yes. I can hear the lid rattling while we wait for the next call."),
        new Note("a heel in the pot","I like your idea of saving the crust for the last person in line."),
        new Note("a rattling lid","The sound of a lid rattling reminds me of you and that balcony story.")),
    TILLER("The Third Pot","Nim, soup runner",1,"his hands would not open.",
        "Nim writes about a man who spent the night at the tiller. He couldn't open his hands.",
        "Did he get his share?",
        new Words("She held the bowl for him. I've been looking at my own fingers trying to imagine that grip.",
            "Try letting go slowly.","Keep the bowl warm for him.",
            "Like this? One finger at a time. Thank you. I didn't know I was doing it too.",
            "I'd cup both hands round it for him. That first breath of steam must have felt good."),
        new Note("one finger at a time","One finger at a time. I remember you telling me to loosen my grip."),
        new Note("steam around the tiller","It’s the steam off that bowl I remember. I think of it whenever you stop by.")),
    BUTTON("The Line Comes In","The red house",0,"That's a button in a sleeve.",
        "I've been tapping on the book. Trying to get the sound right.",
        "What are you listening for?",
        new Words("On a wet line a button in a sleeve taps quickly. A bag of post goes slowly. Go on, give me one to guess.",
            "Two quick taps.","One slow knock.",
            "A sleeve. Wait. Are there two buttons? I'll keep my first answer.",
            "Post! I hope you left the bags under the awning."),
        new Note("the quick sleeve tap","Two quick taps. I still want to know how many buttons were on that sleeve."),
        new Note("slow post on the line","One slow knock. That was you making me guess the post, wasn't it?")),
    STAMP("The Line Comes In","The red house",1,"Five sent a stamp. One sent a button.",
        "Six families got letters. Five sent stamps back. One sent a button.",
        "How would you know whose?",
        new Words("They recognised the coat straight away. What's the smallest thing you'd know a friend by?",
            "The sound of their step.","The way they mend a cuff.",
            "Even if you couldn't see them? Good. I'll try coming down the stairs softly next time.",
            "All the little knots on the inside. The part you never show anybody."),
        new Note("a familiar step","I wonder if you'd know my step by now. I'm still working on the quiet bit."),
        new Note("inside a cuff","You'd know a friend by a mended cuff. I've always liked that answer.")),
    NAIL("Soundings","Edda at the anvil",0,"A nail rings high if it's too short.",
        "Edda says a short nail rings high. I'd like to try that.",
        "What else could she hear?",
        new Words("Water through the floor, until the shipwrights started hammering. Now she can't hear herself whistle.",
            "Whistle the same note.","Feel the floor instead.",
            "If the whole yard joined in, which of us would know who started it?",
            "Take off your boots, you mean? I'd check for short nails first."),
        new Note("the nail's high note","I'm still wondering what a whole yard whistling Edda's note would sound like."),
        new Note("water through the boards","I remember you suggesting we feel for the water through the boards.")),
    LAUNCH("Soundings","Edda at the anvil",1,"they say they'll stop for a whole minute.",
        "Edda's offering somebody a minute of quiet when the ship goes in.",
        "Who gets the invitation?",
        new Words("It says you can stand here with me. I like that there's room for whoever happens to read it.",
            "Let's have a moment now.","I'd listen for the splash.",
            "All right. Stay as long as you like.",
            "So would I. Then the little sounds after it, coming back under the boards."),
        new Note("a minute for Edda","I liked that. Having a little time together with nothing to say."),
        new Note("after the splash","You asked about the splash. I can't stop thinking about the sounds that come after.")),
    TWIST("Three Parts","Rope maker",0,"Spin all the same way and it comes apart.",
        "You'd think the three strands of a rope ought to turn the same way all the way through.",
        "Which way do you turn them?",
        new Words("Left as you spin, right as you lay them together. I have to say it aloud or I get it wrong.",
            "Left alone, right together.","Say it from the other end.",
            "Left alone, right together. Oh, that sticks. Thank you.",
            "Now you've done it. I'm going to have to read it again."),
        new Note("left alone, right together","Left alone, right together. I can't forget it since you put it that way."),
        new Note("the far end of a rope","I'm still thinking about the other end of that rope. Very funny.")),
    SONS("Three Parts","Rope maker",1,"heading in opposite directions with it.",
        "The rope maker's sons argue over the twist every single time.",
        "How do they get anything made?",
        new Words("One goes one way, the other goes the other way, all the while telling each other to turn left.",
            "Put them side by side.","Have one sing the count.",
            "Good. Give them a moment to agree before they each take an end.",
            "They'd argue over the tune. I'd come down to hear it anyway."),
        new Note("two sons side by side","I liked your idea of starting the rope makers side by side."),
        new Note("singing the count","I keep wondering which brother you meant to put in charge of the singing.")),
    SIDES("A Left-Handed Book","The mint",0,"Come round to the clerk's side.",
        "I've just read A Left-Handed Book from the wrong side. Again.",
        "Which side is wrong?",
        new Words("Face the clerk and everything looks right. Go round the desk and suddenly you're the one in debt.",
            "Stand where the clerk stood.","Label both covers.",
            "A step and a turn. And there's your whole week's pay on the other side.",
            "I'd put a little coin on one and an empty purse on the other."),
        new Note("the clerk's chair","One step and a turn, you said. It really does change the whole ledger."),
        new Note("two labelled covers","I still like your idea of labelling both covers.")),
    MOULD("A Left-Handed Book","The mint",1,"Bring her claim to the gilded stone",
        "The mint put the girl in red on the wrong side of the brass.",
        "How can they put it right?",
        new Words("The book says to take her claim to the gilded stone and walk round it. All that for six hours' work.",
            "Where's her name?","Why keep the old mould?",
            "On the brass itself. Go round to the clerk's side before you look.",
            "If it were my name I'd want people to see how it happened."),
        new Note("her name on the brass","I remember you looking for her name. It helps to stand where the clerk stood."),
        new Note("an old brass mould","I still want people to see that old mould. Somebody made a choice when they set it.")),
    FOURTEEN("A Left-Handed Book","The mint",2,"We were fourteen at the time.",
        "The lamp clerk wrote left and right all the way down the covers. At fourteen.",
        "Would that have helped?",
        new Words("At fourteen I'd have wanted to do the very same thing. Do you think I'd have got it the right way round?",
            "Only on the first cover.","I'd have held it for you.",
            "Ha! Yes. Then turn it over and lose my place.",
            "Good. I'd have wanted a witness in case I got it right."),
        new Note("the first cover","You gave me credit for getting one cover right. Very generous."),
        new Note("a steady book","You offered to hold that ledger for me. I'd have liked you as a desk mate.")),
    MARKS("Marks in the Margin","Len, night shift",0,"a point for a little one that will fit down an alley.",
        "Len has a whole harbour in the margin of this book.",
        "How does he draw it?",
        new Words("A square for a mast, a curl for a rowing boat, a point for a little one. What would you send down an alley?",
            "A little point.","A curl with the oars in.",
            "You read it like Len. Four left to tick off, he says.",
            "Clever. Give me a minute and I'll work out how to draw that."),
        new Note("a point down an alley","You spotted the smallest boat on Len's page straight away."),
        new Note("a curl with folded oars","I still can't draw your boat with the oars tucked in.")),
    WINDOWS("Marks in the Margin","Len, night shift",1,"white handkerchiefs come out of fifty windows.",
        "Len says fifty windows went white when the girl rang the bell.",
        "What did the neighbours see?",
        new Words("Handkerchiefs. And one man with his face in his hands. I wonder what he thought he heard.",
            "An answer from the houses.","Perhaps he knew the ringer.",
            "It must've been like the whole street waving at once.",
            "Maybe. Len was standing next to him. I'd like to read the rest."),
        new Note("fifty white windows","I like your thought that people were answering the bell from their windows."),
        new Note("a face in two hands","I wonder about that man too. Whether he knew the girl at the bell.")),
    PRINTER("Marks in the Margin","Len, night shift",2,"the man who'd printed the list of the dead.",
        "Len's last page is one line long. I had to sit down after it.",
        "Will you read it to me?",
        new Words("It was the man who printed the list of the dead. I've been thinking of him setting all those names.",
            "Give him a moment.","Somebody had to read them first.",
            "Yes. We can be quiet for a while.",
            "One letter at a time, even the names he knew."),
        new Note("quiet for the printer","I'm glad you let that last page rest. I needed the quiet too."),
        new Note("one letter at a time","You reminded me that someone had to read each name before it went into type.")),
    LINING("A Green Name","Lou",0,"rolled up in a length of apricot silk.",
        "Lou writes about a good coat with daylight coming through the lining.",
        "Why call it a good coat?",
        new Words("Len calls it that. Somebody wrapped the whole thing in apricot silk to send it here.",
            "It must matter to someone.","Save the silk for a patch.",
            "I'd wrap something precious like that, even if it was full of holes.",
            "You'd see a flash of apricot every time the wearer lifted an arm."),
        new Note("a dear old coat","You called that coat precious. I think Len would agree."),
        new Note("an apricot patch","Every time I lift an arm I imagine your little flash of apricot silk.")),
    COLLAR("A Green Name","Lou",1,"a scrap of my old green dress behind the collar.",
        "Lou recognised work she'd done before she could even write.",
        "What did she recognise?",
        new Words("A scrap of her green dress sewn behind the collar. She sat down on the nearest step when she read the name.",
            "I'd know my own stitches.","Who kept it so long?",
            "Mine are regular as teeth until I get tired. Then they all lean to the left.",
            "I like that question. It changes the way I think about the hands that packed it."),
        new Note("knowing your stitches","I remember you saying you'd know your own stitches."),
        new Note("the keeper of the collar","I keep wondering who saved that little green scrap for Lou.")),
    SIGNATURE("His Half","The lamplighter",0,"My wife carries my half of the story.",
        "The lamplighter signed his story so somebody else could read it in the square.",
        "Why doesn't he read it?",
        new Words("He says he'd best stay with the lights. His wife has his half of the story. Whose voice would you want to hear?",
            "Hers.","Both of them, side by side.",
            "So would I. I want to know which bits she'd pause over.",
            "I'd stand at the front where I could see them looking at each other."),
        new Note("her half of the reading","I remember you wanted to hear the lamplighter's wife read it herself."),
        new Note("two voices in the square","You put the two of them side by side in my head. I like it that way.")),
    DOOR("His Half","The lamplighter",1,"She watched me come in twice.",
        "The lamplighter came home. His wife turned her chair to face the door.",
        "Why move the chair?",
        new Words("He says she watched him come in twice. I think she wanted to know what it felt like to see him safe.",
            "I'd ask him to do it again too.","Leave the chair where it is.",
            "Again and again. Until you believe it.",
            "Right there by the door. So you're the first thing they see when they come in."),
        new Note("twice through the door","I think you'd understand wanting to see a friend come through the door twice."),
        new Note("a chair facing home","When I see a chair turned to the door I think of you.")),
    BEDS("The Garth","Head Gardener",0,"poppies to remember and wheat for tomorrow.",
        "The head gardener makes four beds sound like a whole year.",
        "What's planted in them?",
        new Words("Moss for a wound. Blue petals for dye. Poppies to remember, wheat for tomorrow. Which would you tend first?",
            "The moss.","The wheat.",
            "You'd look after the hurt one first. Good. I'll take the watering can.",
            "Bread for tomorrow. We ought to leave a handful for seed."),
        new Note("first the moss","You'd go straight to the moss bed to help someone hurt. I remember that."),
        new Note("wheat for tomorrow","You put wheat first. I keep a handful for seed in mind now.")),
    RINGER("The Garth","Head Gardener",1,"why the last one sounded twice.",
        "The head gardener says there are three boat bells under each walk.",
        "What were the bells for?",
        new Words("The tower answered each boat as it came ashore. The last one rang twice. Who would you ask about that?",
            "The ringer.","The people on the boat.",
            "Me too. I'd start on the abbey steps.",
            "Yes. I wonder if somebody on the boat answered back."),
        new Note("a question for the ringer","I remember you wanted to ask the ringer about that last bell."),
        new Note("an answer from a boat","You made me wonder what those last two bells sounded like from the boat."));

    private record Note(String subject,String after){}
    private record Mark(OpenPage page,boolean choseFirst,Note answer){}
    private record Leaf(String title,String author,int number){}
    private static final Map<Leaf,OpenPage> LIBRARY=new HashMap<>();
    private static final Map<String,Mark> NOTES=new HashMap<>();
    static {
        for(var page:values()){
            LIBRARY.put(page.leaf,page);
            NOTES.put(page.first.subject,new Mark(page,true,page.first));
            NOTES.put(page.second.subject,new Mark(page,false,page.second));
        }
    }
    private final Leaf leaf;
    private final String clue,opening,question;
    private final Words words;
    private final Note first,second;
    OpenPage(String title,String author,int number,String clue,String opening,
             String question,Words words,Note first,Note second){
        this.leaf=new Leaf(title,author,number);
        this.clue=clue;this.opening=opening;this.question=question;
        this.words=words;this.first=first;this.second=second;
    }
    String opening(){return opening;}
    String question(){return question;}
    String memory(int choice){return choice==1?first.subject:second.subject;}
    static boolean unfinished(String subject){
        var mark=NOTES.get(subject);
        if(mark==null)return false;
        var id=mark.page.leaf;
        return LIBRARY.containsKey(new Leaf(id.title,id.author,id.number+1));
    }
    static @Nullable String later(String subject){
        var note=NOTES.get(subject);
        return note==null?null:note.answer.after;
    }
    static @Nullable OpenPage at(ItemStack stack,int page){
        return stack.is(Items.WRITTEN_BOOK)?from(stack.get(DataComponents.WRITTEN_BOOK_CONTENT),page):null;
    }
    static @Nullable OpenPage from(@Nullable WrittenBookContent text,int page){
        if(text==null || page<0 || page>=text.pages().size())return null;
        var found=LIBRARY.get(new Leaf(text.title().raw(),text.author(),page));
        return found!=null && text.pages().get(page).raw().getString().contains(found.clue)?found:null;
    }

    record Reading(OpenPage page,@Nullable Mark earlier,Archetype job){
        String greeting(){
            if(earlier!=null)return earlier.answer.after+(earlier.page==page?
                " It's open at the same place.":" Somebody turned the page.");
            if(page==WEIGHT && job==SCHOLAR_SCRIBE)
                return "The oddest thing about Behind the Dial is what the apprentice could tell with one hand.";
            return page.opening;
        }
        Words words(){
            var w=page.words;
            if(page==WEIGHT && job==SCHOLAR_SCRIBE)
                w=new Words("I'm copying the apprentice's account. At midnight the northern bells shook the weight. How could you test that?",
                    w.first(),w.second(),"I'd know your step on these boards with my eyes shut. Why not a bell?",
                    "Yes. One mark for each tremor. I'd need a steady table for that.");
            if(earlier!=null && earlier.page==page)
                return new Words("Leave another page open on the lectern for my next break, would you? "+w.line(),
                    w.first(),w.second(),w.one(),w.two());
            return w;
        }
    }
    ReturnVisit share(LifeHistory history,long now,UUID guest,BlockPos seat,Archetype job){
        Mark earlier=null;
        var memories=history.memories();
        for(int i=memories.size()-1;i>=0;i--){
            var m=memories.get(i);
            if(m.what()!=SHARED || !m.other().equals(guest) || m.when()>=now || now-m.when()>7L*CityHours.DAY)continue;
            var mark=NOTES.get(m.subject());
            if(mark!=null && mark.page.leaf.title.equals(leaf.title)){
                earlier=mark;break;
            }
        }
        return new ReturnVisit(BENCH,LifeHistory.NONE,seat,earlier!=null && earlier.choseFirst,
            earlier!=null && earlier.page!=this,new Reading(this,earlier,job));
    }
}
