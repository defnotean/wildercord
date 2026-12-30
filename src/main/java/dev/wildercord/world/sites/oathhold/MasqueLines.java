package dev.wildercord.world.sites.oathhold;

import org.jspecify.annotations.Nullable;

/** A two-person conversation travels with the performers. Positions are
 * the places in the dance, never positions of onlookers in the city. */
record MasqueLines(String first,String second,String third,String last) {
    static final MasqueLines NAIL=new MasqueLines(
        "Nash, take some of the weight. That nail’s through my glove again.",
        "Let me pull it. I’ve got pincers.",
        "That nail held the ferry rope. Six of us hung on to it.",
        "Then it stays. What if we wrap the grip instead?");
    static final MasqueLines TRIAL=new MasqueLines(
        "Take your hand away a moment.",
        "You’ve got the whole weight. Does it bite?",
        "No. I can still feel where to put my thumb.",
        "Good. Now I can worry about the sweets.");
    static final MasqueLines SWEET=new MasqueLines(
        "Ow. Pink one. Right on the ear.",
        "Your son’s getting closer.",
        "He’s been aiming for my nose all week.",
        "Stop turning your head. Let the little lad win.");
    static final MasqueLines COPPERS=new MasqueLines(
        "How's that? Sound like the harbour?",
        "Sounds like you dropped your change.",
        "My niece wants the sound the boats made the morning they came home.",
        "Then give it a breath. First you heard the chain. Then the latch.");
    static final MasqueLines HARBOUR=new MasqueLines(
        "Oh, do that again.",
        "That little wait in the middle. You remembered it right.",
        "I held my breath in case I missed the second one.",
        "Me too. I never knew you were up on that wall.");
    static final MasqueLines STEPS=new MasqueLines(
        "That's too quick for the latch.",
        "She says it's the sound of running down the steps.",
        "Oh! In those awful wooden shoes?",
        "She wore them to bed the night before.");
    boolean startsLeft(int beat){return ((beat&1)==0)!=(this==SWEET || this==HARBOUR || this==STEPS);}
    String words(int beat){
        return switch(beat){
            case 0->first; case 1->second; case 2->third; case 3->last;
            default->throw new IllegalArgumentException("beat");
        };
    }
    private static final String[][] VOICES={
        {"tyne/weight","nash/pincers","tyne/ferry","nash/wrap"},
        {"tyne/hand","nash/bite","tyne/thumb","nash/sweets"},
        {"nash/pink","tyne/closer","nash/nose","tyne/win"},
        {"dio/harbour","ada/change","dio/home","ada/breath"},
        {"ada/again","dio/wait","ada/second","dio/wall"},
        {"ada/quick","dio/steps","ada/shoes","dio/bed"}
    };
    @Nullable String key(int beat){
        if(this==MARIGOLD[1])return beat==1?MoonLine.TOW.sound():beat==3?MoonLine.LOOSE.sound():null;
        if(this==MARIGOLD[2]){
            var words=MoonRound.line(0,false,beat);
            return words==null?null:words.sound();
        }
        int row=this==NAIL?0:this==TRIAL?1:this==SWEET?2:this==COPPERS?3:
            this==HARBOUR?4:this==STEPS?5:-1;
        return row<0?null:VOICES[row][beat];
    }

    // Each row begins with the earlier of two adjacent poles or hours.
    private static final MasqueLines[] MARIGOLD={
        new MasqueLines("A bit higher, Oswin. There's washing out.",
            "I've filed the teeth down since then.",
            "What about the horns?",
            "Would you see if the sleeves are my size?"),
        new MasqueLines("Kavi, does that bird behind her ear come off?",
            MoonLine.TOW.words,
            "It's caught on a tooth. I was going to set it free.",
            MoonLine.LOOSE.words),
        new MasqueLines(MoonLine.CUFF.words,MoonLine.MOON.words,MoonLine.EDGE.words,MoonLine.LAST.words),
        new MasqueLines("Why did you bring sausages to a dance?",
            "In case I trip.",
            "Is that dog still following you?",
            "His whole family, Elva."),
        new MasqueLines("Tyne, on the next turn, would you lean a bit?",
            "Which way are you planning to fall?",
            "I'm trying to see if I can make the pearl duck.",
            "Try the short step. Leave my end out of it."),
        SWEET,
        new MasqueLines("Dio, do you hear him counting up there?",
            "I can hear him from the fountain. What's he selling?",
            "Nothing. He thinks if he gets to ten I owe him a sweet.",
            "Give him two. You've eaten enough of his."),
        COPPERS,
        new MasqueLines("Will, where's the join? I'm trying to show somebody.",
            "Follow the yellow thread. Where does it take you?",
            "Back to my own sleeve.",
            "Don't pull. You're the knot."),
        new MasqueLines("You could give the box away now, Yun.",
            "I'm saving it for the next small dancer.",
            "Any takers?",
            "One so far. Had to lift him onto it."),
        new MasqueLines("Put your back foot up on the box a moment.",
            "Yun, we're moving.",
            "Your boot's full of water. I'm trying to help.",
            "You do realise it's your box I have to empty it into?")
    };
    private static final MasqueLines[] ABBEY={
        new MasqueLines("Why do you keep turning two pages at a time?",
            "If I turn one we get winter again.",
            "I rather liked the snow verse.",
            "All right. Once more, for the bell."),
        new MasqueLines("Bram, lend me your wages book.",
            "What have I missed?",
            "Nothing. I need a heavy book to flatten these pages.",
            "Wait until we're paid. It'll weigh a little more."),
        new MasqueLines("What's the wax mark beside my name?",
            "Where the light went out when I paid you.",
            "I was going to say I didn't get that halfpenny.",
            "Try the bottom of the candle."),
        new MasqueLines("Was that a shout from the market?",
            "Ada. She always goes sharp on the way round.",
            "I used to think that was a gull.",
            "Next time she comes up here, you tell her that."),
        new MasqueLines("Iona, is that place spoken for?",
            "Have you somebody in mind?",
            "My sister, if I can get her away from the dragon.",
            "Bring her. I'll find a book she can share."),
        new MasqueLines("Giles, can you hear me across the gap?",
            "I can hear you turning the page.",
            "Then why do you always come in a beat late?",
            "I'm waiting for whoever stands between us."),
        new MasqueLines("Moss, there's a feather in the middle stop again.",
            "Don't pull it out.",
            "It's making a most peculiar noise.",
            "The small swan answers it. Hear him?"),
        new MasqueLines("A swan's taken a liking to your copper cup.",
            "He's seen his face in it. Tilt it a little.",
            "Now he's seen mine.",
            "Best step back, Moss."),
        new MasqueLines("Leave the book open a moment, Beth.",
            "Is he trying the wire again?",
            "He's got two fingers on it. Can we try the low part?",
            "I'll hold the page. Go and put your hand beside his."),
        new MasqueLines("You can breathe here, Pen. I've marked the place.",
            "And leave a hole in the note?",
            "Just let me take it for a beat.",
            "Two, if you don't mind. I've got a sneeze coming."),
        new MasqueLines("Arlo, I think you've polished through the brass.",
            "That's my thumb you're looking at.",
            "Then where's the gap gone?",
            "There. Hold the rag. You'll feel it when we strike twelve.")
    };
    private static final MasqueLines[] RAINCOAT={
        new MasqueLines("Think she can still get her jaws round the pearl?",
            "How much cloth did you add this morning?",
            "Just one strip.",
            "Hai. That's a whole bedsheet."),
        new MasqueLines("My little one's afraid of the teeth.",
            "Give him a pear, Vina. Let him feed her.",
            "You think he'll come close enough?",
            "Last week he tried to put one up her nose."),
        new MasqueLines("Dove, can you shorten the whiskers?",
            "By how much?",
            "See those apples rolling away?",
            "Oh. By about a basket, then."),
        new MasqueLines("Mira, how many steps will a small carving cost me?",
            "You mean how many steps will I pay for it?",
            "I mean how long can you stretch one step?",
            "For a dragon with working wings? All afternoon."),
        new MasqueLines("There's some blue in my pay packet, Greta.",
            "Does it come off on your thumb?",
            "Yes. I've marked all the coins.",
            "Good. Now we'll know whose turn it is to buy supper."),
        new MasqueLines("Dai, would blue take on that wood?",
            "I'm leaving it bare. See where the rope used to go?",
            "I thought that was a crack.",
            "A pear tree grows round what you tie to it."),
        new MasqueLines("When they call for the pearl, just look at me.",
            "Then how will I know when they want me?",
            "I'll call you Finch.",
            "Do that and I'll look for a bird."),
        new MasqueLines("Marl, is that a pinhole in the silk?",
            "Hundreds of them. Hold it up to the light.",
            "It's like looking up through the roof at night.",
            "We slept under it for a week. I counted every one."),
        new MasqueLines("Hollis, someone's laughing at us.",
            "That's Father. Floss must have missed a step.",
            "How do you know it's her?",
            "If it were me he'd have offered to take my pole by now."),
        new MasqueLines("Have you got a bit of ribbon to spare?",
            "For one of your father's hats?",
            "For Floss. She's lost another bobble.",
            "She can have this end. The knot stays with me."),
        new MasqueLines("Eddy, if you let that tail trail I'll have to wash it.",
            "You could tie it to my belt.",
            "Then I'll have to wash you as well.",
            "Fair enough. One hand on the tail.")
    };
    static MasqueLines between(Mummer earlier){
        return (earlier.choir()?ABBEY:earlier.side()<0?MARIGOLD:RAINCOAT)[earlier.place()];
    }
}
