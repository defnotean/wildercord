package dev.wildercord.world.sites.oathhold;

/** Little conversations you can overhear without opening a menu.
 * The pair by the rear steps have seen a different side of the square. */
final class MarketWords {
    private MarketWords(){}
    private record Chat(String a,String b,String c,String d){
        String line(int n){return switch(n){case 0->a;case 1->b;case 2->c;default->d;};}
    }
    private static Chat say(String a,String b,String c,String d){return new Chat(a,b,c,d);}
    private static final Chat[] SOUTH={
        say("Third car's stuck again.","Who did you put in it?","The same two as last time.","I think it's on purpose."),
        say("Blue over brown, try it.","It'll come out like mud.","What's in your pocket?","The sea. How did you do that?"),
        say("You can keep the cup.","I've chipped it, Ommi.","Dad used to drink out of it.","I'll bring it back for tea."),
        say("He came back with an egg.","Where's my letter, Ari?","She wrote on the shell.","Oh. She said yes."),
        say("Shortest day tomorrow.","We close early then?","We light the lamps early.","Thought I'd ask."),
        say("I've got your book, Tal.","What happened to it?","I wanted to read it at sea.","Was there a boat involved?"),
        say("Smell my hands.","Sweet pea. And what else?","I made a new kind of lily.","I was going to say cheese."),
        say("I can hear the big pipe.","There's nobody up there.","Hand on the rail. Feel it?","It's the tide coming in."),
        say("I've cut you a coat.","Where are the buttons?","In the pocket. Try it.","Oh. That is a good pocket."),
        say("Taste it. Little at a time.","I could use some water.","Can you still see me?","I've got two of you, Bala."),
        say("You can have that swan.","June, the neck's broken.","Eat it before I cry.","I'll take the pair then."),
        say("See that light, up there?","Been on since the wedding.","I can't reach it, can you?","Give them another night."),
        say("You've got one of my maps.","Hardly any sea on this one.","Turn it over. There's more.","Min, this is my kitchen."),
        say("She ate the lot this time.","I had a bag for you, too.","You put it on the glass?","How did she get up there?"),
        say("I can hear a little rain.","I'll get you a bucket.","In the helmet, I mean.","I'll get a little bucket."),
        say("I need a dozen cherries.","For the flight?","For a man with a white hat.","Take the whole branch, Rei.")
    };
    private static final Chat[] NORTH={
        say("I found another shoe.","At the foot of the wheel?","Yes. That's five.","Any chance of a pair?"),
        say("They fired my broom.","What's it done?","In the kiln. See?","Makes a nice little vase."),
        say("They've run out of cups.","Use my helmet.","Is that allowed?","Depends on the tea."),
        say("I swept up some feathers.","Whose are they?","Dunno. Look behind you.","I wondered why it was cold."),
        say("Someone moved the sun.","Only the brass one.","It was shining in my eyes.","I'll move it back tonight."),
        say("Did your boy find a book?","A very large one.","He can keep it a week.","He's using it as a bed."),
        say("One of them's come loose.","A pane of glass?","No. A whole garden.","I'll get my boots."),
        say("Is that you humming?","Sorry. Am I loud?","I've got the high part.","From the beginning then."),
        say("Bit of silk for your lance?","Whose colours are these?","Mine.","Then tie it on tight."),
        say("Who fed her a biscuit?","She's made of brass.","There's crumbs everywhere.","I'll have a word with her."),
        say("How much cake was there?","Enough for seven streets.","I'm still on the second.","Here. Give me the broom."),
        say("All those lamps to put out.","You take the bottom half.","What will you do?","Wait for the sun."),
        say("Look at the house she drew.","That one's my house.","Used to be a staircase here.","Still is, behind the shell."),
        say("They follow me round.","It's the broom.","What do they think it is?","Another ray, upside down."),
        say("Your boots are squeaking.","Tried on the diving suit.","Did you go in the water?","It came in after me."),
        say("Somebody's hung up socks.","Where?","On the rigging. Six of them.","Good wind for it.")
    };
    static String at(int booth,boolean rear,int turn){
        return (rear?NORTH:SOUTH)[booth].line(turn);
    }
}
