package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassFolk.*;

public record GlassVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    record Talk(String first,String question,String answer,String again){}
    static Talk words(GlassFolk f){
        return switch(f){
            case NELL -> new Talk("Stay here if you like the heat. Hold your hand out. That little round patch of sunshine is a whole summer old.",
                "Who taught you to keep it?",
                "My mother blew the first one on the night of the flood. The seventh pane was for me. She left the workshop before she saw me light it.",
                "I've kept your patch of sun warm.");
            case LIO -> new Talk("Hold still. Your shadow is exactly the right blue.",
                "What are you mixing?",
                "A bottle the colour of deep water. My brother moved inland and the salt didn't survive the journey. Perhaps this will.",
                "Look at the light coming through the belly of that flask.");
            case WREN -> new Talk("Look how far I can carry this without holding my breath.",
                "May I see?",
                "I dropped one last week. Nell picked up a splinter and made it into a little blue fox. I think about that fox a great deal.",
                "Both hands. Both feet. I've got it.");
            case RED -> new Talk("That's the river you're hearing under the floor.",
                "It sounds like a heartbeat.",
                "Two wheels below us turn the horns on the hammers. I cut one tooth off the right one so I could hear when the axle slipped.",
                "Listen for the short beat, just before the ram goes down.");
            case HARP -> new Talk("Got anything broken in your pockets?",
                "What do you do with the bits?",
                "We sort by colour. One fistful of old window in a new melt makes the whole street come back for a moment.",
                "I found a little piece of the old bridge.");
            case LUCK -> new Talk("The tall ones are for the sky. The short ones are for the sea.",
                "Is there a difference?",
                "Air wants room. Water wants a stout bottom. I learned that when I took a shelf aboard and came home with just the shelf.",
                "I've put a lip on the shelf this time.");
            case FEN -> new Talk("I pay another penny if you bring me the cork.",
                "Why the cork?",
                "My wife carves them into chessmen. We have an army of knights and a little black king who smells of violets.",
                "The queen came in a pickle jar.");
            case MICA -> new Talk("New hinges for a window that hasn't been opened in forty years.",
                "Whose window?",
                "The old wash house. The women next door used to pass their letters out on a board across the alley. One of them's come home.",
                "Two little cups on the sill this morning.");
            case CARL -> new Talk("Nobody counts the lamps on the steps until it's their turn.",
                "Your turn to light them?",
                "My first year the oil ran out at the seventh stair. A girl walked behind me and shared hers. I bring an extra can for her apprentice now.",
                "Full right up to the lip today.");
            case HAY -> new Talk("A bun comes out perfect in a hole by the cold furnace.",
                "How did you find it?",
                "My aunt put my mittens in there. Nell and I made a fire out of accident and a loaf out of the evidence.",
                "I'll let you know when the crust goes dark.");
            case SALT -> new Talk("If I stop right here I can feel which cup in this crate is loose.",
                "Can you hear a crack?",
                "I can hear the pair that were made together. One sings half a note above the other. That's what the wedding folk pay for.",
                "Two contraltos and an old man with a cold in this lot.");
            case MAE -> new Talk("You lose one brick and the whole wall starts to breathe.",
                "Is that dangerous?",
                "My father would put a feather against the seam. If it came back with a burnt tip we had a long night ahead.",
                "White all the way to the tip.");
            case SAVI -> new Talk("The oldest word in this city is hiding in the brick.",
                "Read it to me.",
                "It's a thumbprint, really. Everybody who took a turn on the wheel put one there. I translate it as 'stay'.",
                "I found a child's hand right under the eaves.");
            case COR -> new Talk("The clay under the western tower goes red in the fire.",
                "Where did you dig it?",
                "I didn't. I used to pull in the nets on the river, and every wet morning they came up with a little of the old town in them.",
                "Made you a whistle. It's cooling.");
            case LINE -> new Talk("A hook for a lamp needs two eyes.",
                "What does the second one do?",
                "The lamplighter knots a cord through it. When the water comes up you can lower the light right down to a boat.",
                "One turn and it hangs straight. Try it.");
            case ROSE -> new Talk("It takes all morning to clean the beast's left ear.",
                "What's in there?",
                "Buttons from the daredevils on the roofs. A pair of very good scissors. A love letter in such beautiful writing I put it back.",
                "He wrote again.");
            case EVE -> new Talk("These are rushes. My little boy thinks I make the daylight.",
                "Do you tell him the truth?",
                "Last winter he brought me the moon in a bucket. I'm willing to let a small misunderstanding stand.",
                "It's a full bucket tonight.");
            case BOB -> new Talk("Count the faces you can see in the brass.",
                "I can see two.",
                "Then I'm halfway done. My master would put a coin to the metal and wait till he could read the date on the other side.",
                "I can see the date on your buckle.");
            case FINCH -> new Talk("Watch where she points her beak. She's trying to remember where the roads used to go.",
                "Who built the owl?",
                "A woman who could find her way anywhere except back through her own front door. She hid a letter in each of the lamps up there.",
                "Found a little folded bird in the binding today.");
            case HESTER -> new Talk("Mind the wet thread. I'm putting a mountain back where it belongs.",
                "What's that song?",
                "There was a child on the pass who could take the high notes for me. I've been leaving a gap in the middle ever since.",
                "You caught a little of the tune, I think.");
            case SAGE -> new Talk("People remember the price of a road down to the last copper.",
                "What else do you write down?",
                "Who let you sleep in the stable. Which dog will show you across a ford. There's no point keeping a record of miles without that.",
                "The dog at the ford's called Madam.");
            case KIT -> new Talk("We hung these low so the children could see them come on.",
                "How did you test them?",
                "I sat on my mother's shoulders and told her when I could see the flame. She was the strongest carpenter in the quarter.",
                "I make the rounds with my daughter now.");
            case SNOW -> new Talk("I know this whole road. I've never been out of the gate.",
                "Who told you about it?",
                "Eight different people, all of them liars. By the time I get there I shall be terribly disappointed if the trees don't sing.",
                "What did the trees sound like to you?");
            case FOLD -> new Talk("Goose grease on one side. Wax comb on the other.",
                "Does the ink run?",
                "I put a map through the wash with my wedding shirt. The southern coast came off on my sleeve. That was before the grease.",
                "You can still see the lighthouse.");
            case BERN -> new Talk("A pen for a rider needs to be shorter than a thumb.",
                "Does that help on horseback?",
                "I carry the long ones for my father. He writes his name so slowly that he can feel the weight of the feather change.",
                "I've found a swan feather light enough for him.");
            case NOOR -> new Talk("A new map on the day of your first journey. Blank on the back.",
                "For a diary?",
                "For the way back. My wife came home by a road the whole guild had missed. We named the turn after her.",
                "Keep a little ink for the last turn.");
            case CHA -> new Talk("This whole island was a tea stain thirty years ago.",
                "Why did they leave it in?",
                "Four captains fought over who'd seen it first. Grandmother got tired of arguing with them and put her kettle on it.",
                "I sold another copy of Kettle Bank.");
            case BRAN -> new Talk("Reach into this pocket. A little further.",
                "How deep does it go?",
                "All the way round the lining. If you double it back you can keep a hot pie next to a letter and nobody gets grease on their fingers.",
                "I tried it with two pies.");
            case WIN -> new Talk("You can smell a hall before you see one.",
                "What should I look for?",
                "A student taking a turn with the water pail. Ask them about their school. They remember more than the fellow up on the steps.",
                "Did they offer you a place by the fire?");
            case MILK -> new Talk("I've been wearing a stone from home in my left shoe.",
                "Doesn't it hurt?",
                "It's a round little thing and I take it out at night. It was the last thing my sister threw at me before I left.",
                "She wrote. She misses me too.");
            case DROP -> new Talk("A chart on a table never pitches quite the way it should.",
                "What do you use on deck?",
                "A wax tablet on my knee. The little marks in the corners are my cat trying to get a better seat.",
                "I've had to give her a tablet of her own.");
            case SUNDIAL -> new Talk("By the rules I have to write down the hour you set out.",
                "And if I don't come back?",
                "I keep a chair empty at the end of the bench. Last week we filled one that had been empty for eleven summers.",
                "You have no idea how good it is to see you.");
            case SNIP -> new Talk("Try reading the street names backwards.",
                "Is that how you cut them?",
                "It's how I learned to read. For years I thought everybody else was holding the paper the wrong way round.",
                "Your name looks good both ways.");
            case EDD -> new Talk("A pinch of ginger in a parcel of oats.",
                "How far will that take me?",
                "To the first friendly kitchen. I carried a parcel over the pass and a cook made enough out of it to feed the whole yard.",
                "That cook's a master now.");
            case MOSS -> new Talk("My map has three sets of footprints on it.",
                "Who walked with you?",
                "My son and his dog. We lost the road for a while but the dog drew a better one in the mud.",
                "The small footprints have grown.");
            case ALBA -> new Talk("There's a place at sea where you can see the lamps of three cities at once.",
                "Which light did you follow?",
                "There was a seventh light below the others. I thought it was a star in the water. It came all the way out to meet us.",
                "It was a girl with a lantern, standing in the bow.");
        };
    }

    private GlassFolk who(){return resident.craft;}
    @Override public String key(){return "pane/"+who().code();}
    @Override public Component place(){return Component.literal((who().hot()?"Glassworks":"Owl Atlas")+"   ·   "+who().trade);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){resident.listenAtWindow(p,first,done);}
    static Choice ask(String words,int to){return new Choice(Component.literal(words),to);}
    static Page next(String words,int remember){return new Page(Component.literal(words),remember,ask("Something else.",0));}

    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!resident.willing(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))
            return new Page(Component.literal("A little later. I can hear the watch on the stairs."),0);
        int bits=SeventhPane.reply(p,who(),n);
        if(n>=3)return letter(who(),bits);
        return menu(n,b,bits);
    }
    @Override public Page page(int n,VisitorBook b){return menu(n,b,0);}
    static Page letter(GlassFolk seat,int bits){
        int lights=SeventhPane.count(bits);
        boolean signed=(bits&SeventhPane.HESTER)!=0,roaming=(bits&SeventhPane.TRAVELLER)!=0;
        if((bits&SeventhPane.END)!=0){
            if(seat==NELL)return next(roaming?
                "Look. Two bedrolls and a little lamp on a pole. Mother can take the high notes on the way up this time. You can borrow our light to come home to the map.":
                "I put the spare pane in the little door. She can see me working from the alley. She came to breakfast. When you light yours, you'll come back here too.",1);
            if(seat==HESTER)return next(roaming?
                "She came over the bridge with a lamp and two pairs of boots. Both left feet, bless her.":
                "I hadn't seen the inside of that shop in years. Everything was different but she still puts my cup on the left.",1);
            return next(roaming?"The two of them are going up the pass. I can hear them practising the high notes.":
                "There's a new light over the furnace. I saw two women sitting up by it when the sun went down.",1);
        }
        if(seat==HESTER && lights==8){
            if(signed)return next("Take the folded bird across the canal to Nell Brass. Ask her to leave the little door open, or to meet me here in walking boots. Either way, I'll be there.",1);
            return new Page(Component.literal("All eight pages. That was my handwriting before I learned to mend maps. I thought my daughter would be happier without me leaning over the furnace. How was I to know she'd waited?"),1,
                ask("Let me take her a letter.",4),ask("I'll give you a moment.",0));
        }
        if(seat==NELL && signed)return new Page(Component.literal(
            "Mother! Here all this time, just the other side of the bridge. The last pane's yours. Where shall we put the light?"),1,
            ask("In the door. Bring us to the kiln.",5),ask("Take it on the road. A faster return.",6),ask("I need to think.",0));
        if(seat==HESTER)return next("The girl in the song is called Nell. Let me see all eight pages together. I could tell you the rest then.",1);
        if(lights==8)return next(signed?"It's for Nell. Look by the left hammer.":"Talk to Hester Grey behind the chart. Hum the song from the pass and listen for the missing notes.",1);
        if(SeventhPane.stage(bits)<4)return next("Nell Brass is at the left hammer. The owl east of the canal has eight pieces of her mother's handwriting. Bring your own glass to see them.",1);
        if(lights==0)return next("Touch the map below the owl. Follow a road to a real school and ask a disciple about it. A keepsake from one of those roads will do just as well.",1);
        return next(lights+" lights in the dome so far. "+SeventhPane.hint(bits)+" See Hester Grey when you've read all eight pages.",1);
    }

    private Page menu(int n,VisitorBook b,int bits){
        var seat=who();
        var v=words(seat);
        boolean met=b.find(key())>0;
        if(n==1)return next(v.answer,1);
        if(n==2)return next(seat.hot()?
            "Touch the little gold diamond with an empty hand. Left, right, middle, right. When the glass sets, take it under the owl east of the canal. /adventurer glass will show you.":
            "Touch the star chart below the owl. A keepsake or a disciple's account at either school on the same road will light a lamp. Come back here and touch the chart to hang it.",0);
        if(n>=3)return letter(seat,bits);
        return new Page(Component.literal(met?v.again:v.first),0,ask(met?"Tell me again.":v.question,1),
            ask(seat.hot()?"How do I blow a pane?":"How do I light a lamp?",2),ask(seat==HESTER && SeventhPane.count(bits)==8?"I know the missing notes.":seat==NELL && (bits&SeventhPane.HESTER)!=0?"A letter from Hester.":"The seventh pane.",3));
    }
}
