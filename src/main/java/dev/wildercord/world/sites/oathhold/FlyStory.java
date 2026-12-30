package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import java.util.List;
import java.util.Locale;

/** The biscuit tray, the delivered loaf, a stiff wrist, and the
 * counting medal all come from these eight workers' own stories. */
record FlyStory(int bend,String high,String low,String highChoice,String lowChoice,
                List<Part> scene) {
    enum Line { OPEN,OBJECT,DETAIL,ANSWER,PROPOSE,INVITE,PRIVATE,UP,DOWN,TOMORROW,RETURN,OFFER,ON_WATER,HIGH,LOW,LAND,SLIP,EMPTY,SOLO,WEEK,LAST }
    record Part(boolean maker,String words){}
    static Part bait(String line){return new Part(false,line);}
    static Part fly(String line){return new Part(true,line);}
    static boolean teaches(RiverHand f){return f.station()==1 || f.station()==2;}
    RiverHand actor(boolean maker){return RiverHand.get(32*bend+(maker?3:2));}
    RiverHand actor(Line l){return actor(scene.get(l.ordinal()).maker);}
    String words(Line l){return scene.get(l.ordinal()).words;}
    String key(Line l){return "fly/"+bend+"_"+l.name().toLowerCase(Locale.ROOT);}
    String name(int choice){return choice==FlyBook.FLOAT?high:low;}
    boolean recorded(Line l){
        var clip=Speech.get(key(l));
        return clip!=null && clip.words().equals(words(l)) && clip.speaker().equals(actor(l).name());
    }
    static final List<FlyStory> ALL=List.of(
        // Lead
        new FlyStory(0,"Tinsnip's Penny","Crumb Beetle","Set the bright wing high.","Keep the body low and dark.",List.of(
            bait("I've had a complaint about your ugly flies."),
            fly("Which part came off?"),
            bait("The price tag. They're twice as much now."),
            fly("All I changed was the box."),
            bait("Then make me one that costs a penny."),
            fly("I can do two. Got a bit of biscuit?"),
            fly("Father likes the bright ones. I'm starting to think I do too. Don't tell him yet."),
            fly("Leave the wing up. See how it catches the light?"),
            fly("That black knot's the size of your last crumb."),
            bait("Tomorrow, same hour. We'll find out which side stays up."),
            bait("Look at that. The little fish have turned their backs."),
            fly("Will you try our fly? Bring a rod."),
            bait("Watch the edge of the ripples. The very edge."),
            bait("I can see the wing from here."),
            fly("There goes the crumb. Mind your fingers."),
            fly("That's a fish for a penny!"),
            bait("It took the crumb. Let it have that one."),
            fly("The line came back clean. Keep the fly."),
            fly("Put the penny away, Tilda. I'll mend that myself."),
            fly("No box. Same price for everybody."),
            bait("Then I'll have another. Keep the change.")
        )),
        // Salt
        new FlyStory(1,"Friday Flag","The Red Heel","Let a white loop float.","Tie the red heel under the loop.",List.of(
            fly("Did you leave bread on my doorstep?"),
            bait("No. Why, is the order wrong?"),
            fly("Somebody wrapped my first silk fly in it."),
            bait("Dry bread?"),
            fly("Dripping. They'd even taken the hook out."),
            bait("Friday. That's when she brings the loaf back."),
            fly("I... I thought I'd lost the first decent thing I made. I kept that wet bit of bread for three days."),
            fly("A white loop. She can lift it with her nose."),
            bait("Leave the red heel showing. That's how she'll know."),
            fly("Come by tomorrow. We'll let her inspect it first."),
            bait("Fresh bread. Have we got a customer?"),
            fly("Would you cast alongside? Keep clear of the flags."),
            bait("Don't feed the big one. Let the little ones through."),
            fly("Just above the water, like a scrap of washing."),
            fly("I can see the heel. She's getting picky."),
            bait("That's yours. I'll look after the loaf."),
            bait("A bite and a clean getaway. Typical."),
            fly("Nothing on the line. Check the doorstep tonight."),
            fly("No hook in this one. She's trained us well."),
            fly("I found another bit of silk this morning."),
            bait("Any bread with it? That's the important part.")
        )),
        // Fire
        new FlyStory(2,"Dragon Whisker","The Baker's Loop","Let Will carry the weight.","Brace the thread against the board.",List.of(
            bait("Leave the spool there, Will."),
            fly("That's twice you've changed hands."),
            bait("Twice I've asked you to leave it."),
            fly("Sorry. Can I hold the end?"),
            bait("Just the end. I'll tell you when."),
            fly("All right. You set the pace."),
            bait("The first burn's from the forge. The other was my first loaf. Let me decide when to rest."),
            fly("Easy. I've got the weight. You pull when you're ready."),
            bait("On the board. There. I can do this myself."),
            fly("Tomorrow we'll see if it holds a turn in the water."),
            bait("I've rolled a fresh length of thread."),
            fly("Hmm. Can you take the next cast for us?"),
            bait("Give it a little slack. Save your wrist."),
            bait("No pull on the hand at all."),
            bait("The board took the strain. Look at that knot."),
            fly("You landed one. The knot hasn't moved."),
            bait("I felt that tug from here. Nearly."),
            fly("No fish, but we kept the whisker."),
            bait("The knot stayed shut. That's what I needed."),
            bait("I tied six before breakfast today."),
            fly("I noticed. I didn't touch the spool.")
        )),
        // Rain
        new FlyStory(3,"A Mark in Silver","The Scholar's Shadow","Show the silver side.","Turn the dull side out.",List.of(
            bait("They're arguing about Bluecap again."),
            fly("Which way up this time?"),
            bait("How many. Half the scholars counted him twice."),
            fly("They counted his reflection."),
            bait("Can you prove it?"),
            fly("Pass that tray. I need a dark surface."),
            fly("I won that medal for counting. It took me two years to admit I'd counted the same fish twice."),
            fly("One scrap of silver. Now count its twin."),
            fly("Dull side out. You have to look underneath."),
            bait("Bring a rod tomorrow. We'll give them a moving target."),
            bait("Half a dozen scholars and nobody brought a pencil."),
            fly("Will you give us a cast? Right here in the light."),
            bait("See the little shadow under your float?"),
            fly("Two flashes. One piece of silver."),
            fly("Just one shadow. Even I can count that far."),
            fly("One fish. Will you sign my results?"),
            bait("Did you see the bite? I should've kept quiet."),
            bait("No catch. I'll put a proper zero down."),
            fly("The reflection stopped at the bank. Point proved."),
            bait("They've finally agreed on one."),
            fly("Good. Now tell them about the other fish.")
        ))
    );
}
