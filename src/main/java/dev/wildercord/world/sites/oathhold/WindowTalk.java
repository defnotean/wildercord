package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.LaneTrip.*;

/** Four short lines that can be read over a shoulder. The visitor opens.
 * Each counter has three conversations, in order on successive visits. */
public final class WindowTalk {
    private WindowTalk(){}
    private record Exchange(String ask,String say,String why,String answer){
        String line(int i){
            return switch(i){case 0->ask;case 1->say;case 2->why;default->answer;};
        }
    }
    private static Exchange chat(String a,String b,String c,String d){
        return new Exchange(a,b,c,d);
    }
    private static final Exchange[][] LETTERS={
        {
            chat("Has my hammer come in?","The one with the initials?","Half a heart on the haft.","Ah. I've got the other half."),
            chat("Do you train left hands?","Hold the tongs for me.","I was asking for my girl.","She can have my apron."),
            chat("Is that her at the bellows?","Third day on her own.","She's singing.","Means the fire's right.")
        },{
            chat("The bottom fell out.","Of the barrel?","Of the story I told my wife.","Tell it again. I'll listen."),
            chat("Your hoops are catching skirts.","Who's dancing in the cellar?","Everyone. It's raining.","Well, give us a turn."),
            chat("I need a great big tub.","Another bath for the twins?","They've bought a pony.","I'd best come and measure it.")
        },{
            chat("There's a dent in my kettle.","On the left?","Yes. How did you know?","Your father's thumb went there."),
            chat("Leave the dent in.","I was hoping you'd say that.","He used it to measure tea.","I'll just do the handle then."),
            chat("He'd have liked that handle.","He made it.","How long have you kept it?","Long enough for the tea to cool.")
        },{
            chat("I need a very small lock.","For a box?","For a diary.","Is your sister listening?"),
            chat("The lock didn't help.","Did she pick it?","She put in another chapter.","May I read it?"),
            chat("Here's the diary.","Look, the key's bent.","Clem gave it to me.","Aye. I'd know his work anywhere.")
        },{
            chat("There's a leaf in my book.","Which page?","Where they kiss.","Best leave it there."),
            chat("The leaf's turned gold.","How's the book?","They're still at it.","That's a good binding."),
            chat("I found a note under it.","What's it say?","Meet me here on market day.","You're just in time.")
        },{
            chat("Do you have anything for sleep?","What's keeping you up?","The baby above the shop.","Take these to his mum."),
            chat("The baby's sleeping now.","And you?","I keep listening for him.","Sit here. I've made tea."),
            chat("What's that on your sleeve?","A cutting from the old mill.","It looks half drowned.","Give it a week. So did I.")
        },{
            chat("The sky's upside down.","Try the other end.","Oh! I see the west tower.","Is the lamp still in there?"),
            chat("There are two of them.","Two lamps?","One's in the garden glass.","So that was the second sun."),
            chat("Can you name that star?","My sister calls it Nell.","I've heard it called North.","You haven't met my sister.")
        },{
            chat("You've drawn our dog!","He sat there for three days.","You've marked him as a hill.","You try moving him."),
            chat("A ship's gone over the edge.","I ran out of room.","What happens to the crew?","They get the next sheet."),
            chat("I need a map to the bell.","Which one?","The one that rang too early.","Find the blue thread first.")
        },{
            chat("Is the little rug ready?","The red one with the stars?","He'll chew the ends.","Then I shall leave the ends off."),
            chat("He won't sleep on it.","Has he tried the other side?","He sleeps in your basket.","Bring the basket back in spring."),
            chat("He's brought it back himself.","Where's my basket?","Look under the dog.","Oh! There's two of them now.")
        },{
            chat("Do you still sell it by the pinch?","Put your hand out.","That's a generous pinch.","I like to see you sneeze."),
            chat("Something's buzzing in here.","A stowaway from the ship.","In the honey?","In my hat. Mind the brim."),
            chat("Did you get her out?","We've come to terms.","What does she pay you?","All the honey I can carry.")
        },{
            chat("Has my brother been through?","He bought three pies.","Then he's out of trouble.","He paid for two."),
            chat("There's a fork in this pie.","A little silver one?","It's got a ship on it.","Bring it here. That was Mum's."),
            chat("What's the thirteenth for?","The lad who gets up first.","Does he light the oven?","No, he wakes the baker.")
        },{
            chat("Does the blue run?","Only if you boil it.","I'm patching a tide book.","Then use the cotton from the mill."),
            chat("Six inches of sunset, please.","Do you want the clouds?","Just the red underneath.","A ribbon for a sailor?"),
            chat("That ribbon came back.","Did the sailor?","He's waiting round the corner.","And here I am keeping you!")
        },{
            chat("He can't tie his own laces.","But look at that net!","He tied it in the dark.","Then it's time he went to sea."),
            chat("That net's full of holes.","Count them.","I lost count at forty.","That's how many fish got away."),
            chat("Can you splice a wet line?","I did it on the rescue boat.","Which boat?","The one they left off the list.")
        },{
            chat("I caught a boot at dawn.","Left or right?","Right. Brass buckle.","I'll give you a new rod for it."),
            chat("Did the boot fit?","Like a glove.","Then it isn't yours.","Aye. Look at the size of it."),
            chat("Something bit through my line.","Show me the end.","Even cut. See?","You caught a crab with scissors.")
        },{
            chat("Two fillets, please.","One for the cat?","He's gone off fish.","He had three here this morning."),
            chat("The smoke smells sweet.","Apple wood.","Where'd you get that?","Old dinghy. Built her myself."),
            chat("My father says he paid you.","He did. In songs.","Was it enough?","He owes me one more verse.")
        },{
            chat("Will she take two people?","And a little dog.","What if he's a very big dog?","Then he'll have to row."),
            chat("Her name's rubbed off.","Turn her over.","Lampwick! Is this the one?","A copy. Count the benches."),
            chat("They said six boats.","They counted the pier.","And the shipyard?","We had one in the water too.")
        }
    };
    public static String words(long data,int elapsed){
        if(!speaking(data,elapsed))return "";
        int trade=craft(data).ordinal();
        if(storyId(data)==3)return MarketWords.at(trade,(data&REAR)!=0,elapsed/CHANGE);
        var scene=WindowScene.of(data);
        if(scene!=WindowScene.PASSING)return scene.line(craft(data),elapsed/CHANGE);
        return LETTERS[trade][storyId(data)%3].line(elapsed/CHANGE);
    }
}
