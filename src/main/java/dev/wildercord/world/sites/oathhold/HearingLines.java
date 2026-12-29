package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.Locale;

/** The daily disagreement is about how to show the problem, not who
 * gets the grant. Each proposal still belongs to its original speaker.
 * Private explanations are the same ones the school receives. */
record HearingLines(Petition petition,String near,String far,List<String> words){
    enum Line {
        OPEN(0),ANSWER(1),NOTICE(2),HURT(0),CHANGE(1),INVITE(2),
        NEAR(0),FAR(1),TEST(2),DETAIL(0),DISCOVERY(1),SIGN(1),DISTANCE(0),
        VERDICT(2),LATER(0),LAST(1),KITCHEN(0),LESSON(1);
        final int who;
        Line(int who){this.who=who;}
        boolean personal(){return this==KITCHEN || this==LESSON;}
    }
    HearingLines {
        words=List.copyOf(words);
        if(words.size()!=Line.KITCHEN.ordinal())throw new IllegalArgumentException(petition.name());
    }
    static HearingLines forRoad(Petition p){return ALL.get(p.road.slot);}
    CourtGuest role(int who){
        return CourtGuest.get(who==2?(petition.side<0?17:18):petition.number(who==1));
    }
    String text(Line line){
        return line.personal()?petition.claim(line.who==1).purpose():words.get(line.ordinal());
    }
    String key(Line line){
        return "hearing/"+petition.road.slot+"_"+line.name().toLowerCase(Locale.ROOT);
    }
    private static final List<HearingLines> ALL=List.of(
        // Lea Hearth, Venn Hearth.
        new HearingLines(Petition.KILN,
            "Try the grip against Lea's tray.","Let Lea call the hand from the steps.",List.of(
            "Venn, put that hand away. You're doing it again.",
            "Doing what? I haven't touched your bread.",
            "You both keep hiding your thumbs. Is it a family custom?",
            "The first day back, our brother couldn't hold the peel. I reached for it.",
            "He said you took it out of his hand.",
            "Can you find a way to offer him a choice?",
            "I'll hold the tray tomorrow. Bring me a grip for the other hand.",
            "Tomorrow, Lea. Stand back and tell me which hand to use.",
            "Lea, take your hands out of your pockets.",
            "See the dent along the edge? Try resting your wrist in there.",
            "Oh. That leaves my thumb free. I could fit a grip to that.",
            "From there, which hand is nearest the bread?",
            "Your left. Venn, you used to turn your whole body to hide that.",
            "Give him the same choice you gave each other. I'll vouch for the try.",
            "I asked him for a bun this morning. Took him ages.",
            "Choosing one? He made you a whole new batch.")),
        // Sive Rope, Aris Bell.
        new HearingLines(Petition.PASS,
            "Fit the call under a mitten cuff.","See if the call carries over the steps.",List.of(
            "Aris, your signal depends on somebody having fingers.",
            "Feet, Sive. Three kicks on the wire.",
            "And the fellow at the warm end? What does he do?",
            "Pulls off his mittens to feel the wire. In that wind he'll drop one.",
            "Ah. I've always taught it in the summer.",
            "Could we try the winter version here tomorrow?",
            "Bring the wire close. I'll turn one cuff inside out.",
            "I'll take the far end. Keep both mittens on.",
            "Let's give this lost traveller a very cold morning.",
            "There's a thin place under the seam. Put the cord there.",
            "You can feel the smallest pull. Even the knot climbing over it.",
            "One, two, three. Can you count it from there?",
            "Three. And that last one felt like a man jumping for joy.",
            "Good. Cross the pass with all ten fingers. Hands in pockets till then.",
            "He took a pair of mine to the hut. I told him they'd be small.",
            "They fit the boy who went out to meet me.")),
        // Dara Kiln, Kei Latch.
        new HearingLines(Petition.QUARRY,
            "Try the catch against a full tray.","Signal the way out from the blind side.",List.of(
            "That's the wrong way round, Kei.",
            "It's exactly how your father's hatch opened.",
            "Which side of the door were you standing on?",
            "The kitchen side. You had to hold the catch up to let a child through.",
            "I was below it. All I could see was the spoon coming down.",
            "I can get you two minutes with the model tomorrow. Which side first?",
            "Start with the tray. I'll show you why I needed another hand.",
            "From the steps, then. I'll try to tell you which way to push.",
            "Imagine the river at your ankles.",
            "If both hands are full, can I work it with the rim?",
            "Yes. Put the catch down there and a child can reach it too.",
            "Watch the cloth. Which end would you push?",
            "The striped end. Oh, that's where you wanted the hinge.",
            "Keep that little spoon with the model. It tells half the story.",
            "Kei came to breakfast with a spoon tied to his sleeve.",
            "Your cook's been looking for it. I got as far as the stairs.")),
        // Eda Tern, Luo Rush.
        new HearingLines(Petition.FALLS,
            "Find the balance point on the model.","Try a silent signal from the bank.",List.of(
            "Luo, you're tilting the boat. The fish will slide out.",
            "Mother, the fish are painted on.",
            "A moment. Who's supposed to be steering?",
            "I used to hold the side. She thought she was doing it all herself.",
            "I knew. Your rings made little scratches in the paint.",
            "Tomorrow, can you show me the moment you're ready to let go?",
            "Come close tomorrow, Luo. Help me find the balance.",
            "Tomorrow I'll stand clear. Mother, watch for my signal.",
            "Take your time. We're well above the water here.",
            "A little further. Feel the keel settle?",
            "There. I can hold it with one finger. Try letting go.",
            "When the cloth goes flat, level the boat.",
            "Like this? Hah. I've still got it.",
            "First crew I've seen come through dry. Take a bow.",
            "She asked if she could borrow my rings.",
            "I want to put those scratches back when we paint it.")),
        // Mina Vale, Oun Moss.
        new HearingLines(Petition.ROOTS,
            "Make a label you could read by touch.","Check the sign from the furthest bed.",List.of(
            "Oun, would you buy an onion from bed three?",
            "That's a thorough question for this early in the morning.",
            "I think the lady means the leaf on your label.",
            "She painted it when there was nothing out there but wet brick.",
            "I copied it. I meant to ask her. Then I got busy.",
            "Can you show her what it's for before you ask?",
            "Bring me the label tomorrow. We'll put an edge on the leaf.",
            "I'll hang it up tomorrow. You can judge it from her bed.",
            "After the last rain the ink ran. What have you got left?",
            "That raised line down the middle. You can follow it with a nail.",
            "And the veins on either side. I'd know her drawing anywhere.",
            "Half close your eyes. Can you tell which leaf it is?",
            "Yes. I'd forgotten she painted one end crooked.",
            "Take that to her. Ask about the price before you copy another.",
            "Bed three wants an onion for every leaf.",
            "Fair. I was afraid she'd ask for the whole garden.")),
        // Ned Noon, Bela Teeth.
        new HearingLines(Petition.DIAL,
            "Find a bell stroke that leaves both hands free.","See if the second call reaches the cart.",List.of(
            "Bela, when's the last time you ate porridge standing up?",
            "This morning. Your wheel's been squeaking since dawn.",
            "I thought that was the breakfast bell.",
            "That's why I won't oil it. They hear me coming and put a bowl aside.",
            "All this time I thought you were winding me up.",
            "Could you keep the signal and spare us the wheel?",
            "Let me bring the cart round tomorrow. Listen to the handle.",
            "Stand at the far end tomorrow, Ned. I'll try a second stroke.",
            "All right. Dawn, two aching arms and a very full cart.",
            "A tap here when the handle comes down. Hear that?",
            "I could hang a little clapper there. Your hands stay on the cart.",
            "First one for the cook. Second one for you.",
            "I'd hear that through the rain cover. Go on, do it again.",
            "I'll tell the cook which sound to listen for.",
            "The wheel went quiet yesterday. I hardly slept.",
            "That was me. I got you the oil for your birthday.")),
        // Zia Tor, Ora Tor.
        new HearingLines(Petition.SKY,
            "Match the cloth to Zia's kitchen window.","Test the signal from the far steps.",List.of(
            "Ora, I kept that lamp burning for a month.",
            "I could see fifty kitchen windows. I waved at all of them.",
            "Did anything about this one stand out?",
            "Just the burn on the curtain. I moved the lamp too close one night.",
            "Zia. That little bite out of the corner. I knew I'd seen it before.",
            "Tomorrow, could you make me recognise your window too?",
            "Bring the cloth tomorrow. I'll show you where the burn was.",
            "Stand back tomorrow. I'll try a shutter with one corner folded.",
            "Let's have the light where I can see it.",
            "The dark bit went across here. Like a spoon in a bowl.",
            "I can make that shape with the hem. Let me hold it there.",
            "One long flash. Now watch the corner.",
            "There you are. I'd have known you from the other end of the hill.",
            "Leave the corner that way. Now I'll know your window too.",
            "We put the old curtain back up last night.",
            "Half the street waved. I think they missed us.")),
        // Holl Finch, Pip Lark.
        new HearingLines(Petition.CHOIR,
            "Try a quiet call against the rim.","Answer the cloth from the other end.",List.of(
            "Pip, if I lower a bucket while you sing, will I hear the water?",
            "You'll hear me losing the top note.",
            "I've heard you at the fountain. You never miss that note.",
            "I think there's someone underneath who waits for it.",
            "There is. When I stop, they carry on a little longer.",
            "Can we leave a space for an answer tomorrow?",
            "Come close to the rim tomorrow. We'll try it very quietly.",
            "Stand well back tomorrow. I'll leave you a gap in the call.",
            "Let's pretend the hall is empty. Go ahead.",
            "A little lower. There, the water's just started to shake.",
            "I can hear the note coming back. It sounds almost like another person.",
            "Watch for the bottom edge to drop. That's your turn.",
            "I had time to say my whole name. Have you tried that down the well?",
            "Give whoever's down there the same amount of time.",
            "We waited after I said my name. Someone knocked on a pipe.",
            "Twice. And then there was a long argument about leeks.")));
}
