package dev.wildercord.world.sites.oathhold;

/** The call belongs to the whole company. Each person has a private
 * reason for being on the road, and something to say on a return visit. */
record UnderCanvas(String call,String opening,String ask,String story,String later,String thanks) {
    static String work(Outfit g){
        return switch(g){
            case WAKE -> "An artisan shift or a delivery from a guild board earns passage. There's an anvil under the west end of our blue roof.";
            case DANDELION -> "A cleaning job or a hunt from the board earns a rally call. We started on the cobwebs. They're meaner than they look.";
            case ROSE -> "Finish a gathering job or a bout for the guild. We'll pack dressings. The infirmary needs eight poppies.";
        };
    }
    static String help(Outfit g){
        return switch(g){
            case WAKE -> "Bring the Lily mark from the southeast palace stair. Ask the bell for the way, then touch the little boat with an empty hand. The line runs both ways.";
            case DANDELION -> "A rally reaches friends and their animals within nine blocks. Each job fills the cord again. You can tie up to three knots. Use /adventurer crews rally.";
            case ROSE -> "A dressing clears poison and helps you heal. Friends and their animals within nine blocks share it. Jobs refill up to three. Use /adventurer crews aid.";
        };
    }
    private static final UnderCanvas[] ALL={
        new UnderCanvas("Give him my sleeve.","Your shadow's on the hem. Good. Stay there a moment. I can't see a white stitch against the sun.",
            "Who taught you to sew?",
            "My father stitched sails with his teeth holding one end. Every time he let go he'd finish a sentence I thought he'd forgotten. Drove my mother wild.",
            "I keep catching my sleeve between my teeth. Yesterday I finished one of his stories.",
            "That's a seam I'd let my father see."),
        new UnderCanvas("That's a good six feet.","Watch the little knots go by. One, two, three. Now tell me how deep it is.",
            "What are the knots for?",
            "We used to paint a number every fathom. Scrubbed right off in the first hard winter. Edda tied the new ones. Even in the dark I can feel her bad thumb at four.",
            "I made her a line with the numbers raised. She said it was nice and kept the old one.",
            "Four fathoms. You felt it too."),
        new UnderCanvas("One short on the line!","I can get a boat through those reeds if somebody trusts me enough to stand in the bow.",
            "Have you ever missed a turn?",
            "Once. I was looking for a red chimney on the left. The house had gone over. A girl in a washtub said I should look for the chimney under the water.",
            "She pilots the west channel now. She still insists she was in a proper boat.",
            "I'd give you the bow in a fog."),
        new UnderCanvas("Put it on the chart.","Do you have a name for the bit of river where you learnt to swim? I've left a space.",
            "Why leave gaps on a chart?",
            "My first chart came back with a whole village crossed out. I went myself. They'd moved a hundred yards so the school could have a garden.",
            "There's a cabbage drawn beside the school now. The children voted on it.",
            "One more name I can put in ink."),
        new UnderCanvas("I need another four.","One tug means wait. Two means pull. If I tug three times you've tied my hair in again.",
            "How did you hurt your thumb?",
            "Piano lid. Everyone asks about the wreck. My brother and I were hauling the piano up the bank afterwards. I wanted to see if it still played.",
            "The low keys sound like somebody walking upstairs. I make do with the high ones.",
            "You kept hold. Thank you."),
        new UnderCanvas("I've got spare wick.","Keep the flame low. You can see farther if you don't blind yourself.",
            "What are you looking for?",
            "The first thing I found in a wreck was a child's shoe. I carried it around for three years. Yesterday a young man tried it on his little boy. Too small.",
            "They keep the shoe on a sill. When I sail past at night there's a candle in it.",
            "You saw the light before I did."),

        new UnderCanvas("Two, and the dog.","I'm to list the cost of this expedition. So far it's a penny and the seat of Pavel's trousers.",
            "Who's paying?",
            "Six families put up a copper each. My grandmother's made me promise I'll account for the interest. She's a hundred and four and says she's in no hurry.",
            "She spat on the first coin I brought her, rubbed it on her sleeve and gave it back. More interest, she said.",
            "That's the first time the sums came out."),
        new UnderCanvas("Dog has better footwork.","Step on the dark stone. Now strike. Hear your heel land after the cut? That's why Bess keeps catching you.",
            "Why teach on a street?",
            "In the hall all the stones are square. Out here you have to keep an eye on the baker, two boys with a barrow and a woman who will walk through a duel for a good onion.",
            "Bess let the barrow through without breaking guard. Best thing I've seen all week.",
            "Both feet under you. Good."),
        new UnderCanvas("How many made the cut?","My hands shake before a bout. Here. Hold this end a minute, will you?",
            "Does it get easier?",
            "I used to drop the sword. Ish had me stand on the step every morning until I'd said hello to three strangers. Didn't touch a blade for a month.",
            "That's three strangers already today. I haven't counted you in ages.",
            "I didn't look down once."),
        new UnderCanvas("Can he carry my bag?","There's a dent in my shield exactly the shape of my sister's head. She tells people it was a mace.",
            "Was your sister all right?",
            "She ran into it to stop me going off on my first hunt alone. We spent the afternoon getting it round again with a soup ladle. She came too.",
            "She wants to meet you. Don't say anything about the ladle.",
            "You held your side. I'll tell her."),
        new UnderCanvas("And he eats less.","If somebody asks, there's nothing fragile in here. Especially near the top.",
            "What's in the top?",
            "A cake. Shel turns twenty today. The baker wrote his name in sugar. I've walked sideways through four streets to keep it level.",
            "He got the piece with the S. Everybody else had crumbs out of a cup.",
            "Didn't lose so much as a crumb."),
        new UnderCanvas("I'll carry yours, Pav.","The flag's supposed to be straight. If I lean into it, it looks straight from the hall.",
            "Why a dandelion?",
            "We bought enough yellow silk for a lion the size of a pea. Tilly brought a weed in from the paving and we made the first flag round it.",
            "I found another one by the door. Think I'll let it seed.",
            "I could see you from the other end of the street."),

        new UnderCanvas("Put the cup down.","If you want the bitter stuff, you can wait. If you want the sweet stuff, that's the same bottle.",
            "Who makes the medicine?",
            "I do. Teo makes the faces that get people to drink it. We tried it the other way round once. Took a fortnight to put the shelves back.",
            "I'm letting him mix the honey. He's allowed one shelf.",
            "We had enough for the last bed."),
        new UnderCanvas("Let his sister do it.","Leave a loop. Somebody's going to have to get that off him with one hand.",
            "Did you serve together?",
            "Wilf taught me to read with a stack of old race cards. When they brought him in he asked me what odds I'd give him of getting out by morning.",
            "I said ten to one. He owes me breakfast.",
            "Good. I can undo it with my teeth."),
        new UnderCanvas("He's doing it himself!","I'm waiting for my brother to ask me to take his bow. He'd sooner chew the string.",
            "Where did you find him?",
            "Halfway down the hill. He'd been whistling the same three notes for hours. It's how we used to ask if it was safe to come in after we'd broken a window.",
            "I whistled the answer this morning. His hand went straight to the latch.",
            "He let me carry it."),
        new UnderCanvas("I can hear you all.","If I set the cup on this knee and turn my head like this I can just about manage.",
            "Can I help?",
            "Turn the handle towards me. Everyone wants to hold it for me. I'd like to be allowed to spill my own soup.",
            "I spilt it. Half a mouthful, down the front. Hana said that was about usual.",
            "Thanks for leaving me the handle."),
        new UnderCanvas("It's gone cold again.","Have a taste. Don't tell me it's good. Tell me what's missing.",
            "What did you put in it?",
            "Everything Wilf listed on the way back. Two onions, a turnip, an alarming quantity of pepper. I asked if he was hungry. Said it kept him awake.",
            "He remembered the bay leaf this morning. I knew there was something.",
            "Now he wants another bowl."),
        new UnderCanvas("He'll have two bowls.","The long one's for the hill. The short one's for going up the stairs.",
            "Who carved the handles?",
            "First fellow I carried home. Sent a pair back with his initials on them. Every person since has cut a letter. We're getting close to the bottom.",
            "Wilf's W looks like a bird. He's asked for the knife back to do the wings.",
            "One more letter for the stick.")
    };
    static UnderCanvas of(Outrider f){return ALL[f.kit().ordinal()];}
}
