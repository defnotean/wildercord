package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static dev.wildercord.world.sites.oathhold.CrossingBook.*;

/** The people who know the line on foot. The two witnesses remain
 * at their regular jobs in Soundings and on Twilight School. */
public record SwanVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    record Voice(String first,String question,String answer,String again){}
    private static final Voice[] WORDS={
        // Booths
        new Voice("Please don't lean on the ink. I have a little skylark drying in there.",
            "Do you draw at work?",
            "A lady lost her sight last winter. I raise the bird in glue and she runs her thumb over it. One bird north, two south.",
            "You'll find a little egg under the wing today."),
        new Voice("I can dye a whole car blue. It only takes two apprentices and a wet morning.",
            "How much do they charge?",
            "Both my daughters. They work for their mother. I sit here all day trying to look stern through a window the colour of the sea.",
            "You're quite blue behind the ears."),
        new Voice("I've been spoiling every tenth ticket. Keep an eye on that string for me.",
            "Why count in tens?",
            "We hung the first cable off a fishing line. Every tenth knot a bit of bone. There's a reason I've still got my father's old jawbone in this drawer.",
            "I've lost count again. Sit down, won't you?"),
        new Voice("Smell my cuff. Somebody upstairs is making soup the way my wife used to.",
            "Did she work here?",
            "She ran the inn. I took this booth to be close when the kitchen got busy. Seven years on and I still get up for the dinner bell.",
            "Too much marjoram. Exactly right."),
        new Voice("You could fit an extra seat in that car if they'd let me near it.",
            "Who would sit there?",
            "The fellow who keeps waving at me from the last row. I'd like to sit beside him one day. I've even got a little hinge picked out.",
            "I waved first today."),
        new Voice("Do you see a flame in that last window? My sister asked me to leave a light on.",
            "Is she coming home?",
            "Her first watch out alone. By the time she gets in it'll be broad daylight and she'll tell me I wasted a candle. Can't wait.",
            "I have a second wick in my pocket."),
        new Voice("One ticket for the doll. One ticket for the little captain. Oh. Morning to you, too.",
            "Are the dolls regulars?",
            "Every candle maker's child in the street has a wax sailor. One summer I had forty of them in here sheltering from the sun.",
            "The captain is lying down. Apparently he gets seasick."),
        new Voice("I can stitch a tear in a minute if you don't mind standing still.",
            "Are those your clothes on the line?",
            "I patch the swans' skirts. They give me the scraps. See the sails on that boy's boat? She's crossed the fountain all by herself.",
            "I made his boat a little flag."),
        new Voice("There was a fish at this window this morning. Had a ticket, too.",
            "Where was it going?",
            "Marlin, of course. The cook put a string through its gills and made its mouth go. I laughed so hard I stamped my hand.",
            "There's a blue swan on my palm."),
        new Voice("Sorry about the big square hole in the desk. It's a school for mice.",
            "Who's teaching?",
            "The baker's boy puts a crumb down the right hole every morning. His mouse can ride the whole line now and get off for bread.",
            "Passed her exam. Two crumbs today."),
        new Voice("The station got a letter this morning. Nobody's ever written to a building before.",
            "Was it good news?",
            "An old woman in the hills thanking our roof for keeping her dry the night she left town. I wrote back on a shingle.",
            "I drew a little mouth on the letter box."),
        new Voice("Get a good look at my last passenger. That coat was my first commission.",
            "You used to be a tailor?",
            "Only until I saw that coat go by on a swan. I thought, there's a job where I'd see all my work every day.",
            "Three of my hems went past on the same bench."),
        // Platform staff
        new Voice("I keep the first car for the birds. Open every little gate.",
            "Do they board?",
            "Only in a crosswind. The small ones hitch a ride round the bend and let go like darts.",
            "A feather on my shoulder, see?"),
        new Voice("I'm trying to get the dye out of that railing. Will you watch for my foreman?",
            "What did you spill?",
            "My sweetheart's name. I painted it backwards so she could read it in the windows opposite. No regrets at all.",
            "I've left the last letter."),
        new Voice("I keep the spacing of these bells to half a breath.",
            "What if you're late?",
            "Hett can hear me from below. Her toe starts tapping. I was more frightened of that shoe than of the master in my first storm.",
            "I heard that shoe twice today."),
        new Voice("I lean away from the soup when that door opens.",
            "Hot?",
            "So hot a drop went through my coat pocket and sprouted a little bean under the stairs. I've put a fence round it.",
            "A second leaf today."),
        new Voice("No cargo past the stripe unless it'll fit in a hat.",
            "Why a hat?",
            "A carpenter once brought his workshop up here. I made a rule. Now he wears the most splendid hat in the whole port.",
            "I saw a plane and two saws in it yesterday."),
        new Voice("Walk to the end if you want to see the river light up.",
            "What am I looking for?",
            "My sons are down there learning signals. Look for three short flashes. That's their old man's name in lamp talk.",
            "That long flash means they want their tea."),
        new Voice("The old car used to creak on the turn. I miss the sound.",
            "You liked that noise?",
            "The driver could play a little tune on the brake. Every child on this street knows the second verse.",
            "I've taught the tune to the man who oils the wheels."),
        new Voice("Could you watch that pigeon? Just till the car leaves.",
            "Are you afraid of it?",
            "It steals pins for its nest. I used to chase it. Then I saw that nest with all its little gold heads shining in the sun.",
            "She's brought a friend who likes buttons."),
        new Voice("There's a pie cooling under that bench. Don't say a word.",
            "Why hide it?",
            "It's the cook's birthday. She's been making her own cake for thirty years. We said enough was enough.",
            "She keeps sniffing the air."),
        new Voice("I don't look down until the bell stops.",
            "Scared of heights?",
            "Of seeing my own ship come in while I'm here. My boy sailed her down the coast last week. His first command.",
            "Every gull looks like a little white sail."),
        new Voice("Hold your sleeve in. Those wheels are hungry.",
            "What do they eat?",
            "Two of my cuffs and the corner of my wedding veil. I was so late I dressed on the platform.",
            "Still made it before the groom."),
        new Voice("Last night a small cloud got stuck in the roof.",
            "How did you get it down?",
            "I opened my umbrella. Rained itself to pieces trying to get at me. Saved me watering the boxes.",
            "The daisies liked it."),
        // Callers
        new Voice("I'll race a swan from here to the stairs. You call the start.",
            "What's the record?",
            "Seven seconds in dry boots. Twelve in these. My dad still chalks his time on the wall when he comes to visit.",
            "I'm gaining on him."),
        new Voice("The dyers gave me a voice like a brass pot.",
            "How'd they do that?",
            "I had to shout the colours over the sound of the paddles. Came to the line and my first call emptied the whole street.",
            "I do whisper a bit at home."),
        new Voice("Two little boys asked me what a fathom was. I made them hold hands.",
            "How far did they reach?",
            "Halfway across my counter. Hett says two small people with their arms out can carry as much as any boatman.",
            "They came back with a third."),
        new Voice("Say the name of this stop very slowly.",
            "Leaping Marlin?",
            "Good. A fish seller pays me a penny for every hungry face I send him. You looked hungry halfway through.",
            "You owe me a penny's worth of smiling."),
        new Voice("If you see a trunk with brown corners I'd be grateful for a shout.",
            "Did you lose it?",
            "I sent it ahead at sixteen. It's got all the things I thought I'd need at sea. I got as far as this job.",
            "Couldn't bear to open it if it did come back."),
        new Voice("My throat's going. You'll have to read my hands.",
            "What does this mean?",
            "Turn your palm till it catches the sun. Good. Now the driver knows the last guest is clear of the step.",
            "Fine clear signal, that."),
        new Voice("That man over there is trying to copy my call.",
            "Is he any good?",
            "Better than I am. I used to lift him up and let him shout from my shoulders. Now he's after my job.",
            "I asked him to teach me his trick."),
        new Voice("I've got a good place for a secret. Right under the wheels.",
            "You can't hear a thing there?",
            "Try it. I told the wheels I was going to leave and sail the world. First time I've managed to say it out loud.",
            "Still here. Still thinking about it."),
        new Voice("You'll hear my brother twice. Once from me and once from the water.",
            "You're twins?",
            "I lost my voice as a child. He taught me his. Now even our mother needs a good look before she says a name.",
            "I try to put a little whistle in mine."),
        new Voice("Will you tell Hett the hook's missing from the school bell?",
            "What hook?",
            "The one she took off my fishing rod. I said it was a loan. I keep catching fish in the market now and it's costing a fortune.",
            "She gave me a whole rod made of brass."),
        new Voice("You've just missed a procession of blue dogs.",
            "Real dogs?",
            "The dyer's girl put stockings on all of them to keep their feet dry. Every puddle between here and the quay is blue.",
            "I found a tiny stocking on my doorstep."),
        new Voice("What a pair of lungs you've got. Would you call the last car for me?",
            "Taking a break?",
            "A lady asked me to supper and I can't come down from this ridiculous shout. I need ten minutes to remember how to talk to one person.",
            "I whispered all the way through supper."),
        // West road
        new Voice("I missed my stop on purpose today.",
            "Where were you headed?",
            "Home. My sister's throwing me a surprise party. I saw them carrying the cake in and thought I'd give them time to hide.",
            "I still haven't thought of a surprised face."),
        new Voice("I can draw the whole north reach without lifting my pen.",
            "Even the windows?",
            "Especially the windows. This one has my grandfather behind it. He's the reason I took up drawing.",
            "He's asked me to draw him with more hair."),
        new Voice("I lost a boot off that bend once.",
            "Did you find it?",
            "A gull nested in it. I left the other beside it when she had twins.",
            "One of the little ones follows me about."),
        new Voice("The dolls on my lap need their own coats.",
            "Going somewhere cold?",
            "My customers try their clothes on a little wooden version of themselves first. It's astonishing how much braver they are in miniature.",
            "The harbor master picked pink silk."),
        new Voice("I can smell rain in your hair. Or have you had an argument with a fountain?",
            "Can you tell the difference?",
            "If you stand next to my potted fern it'll bow to you for rain. Fountain water makes it cross.",
            "He likes you. Look at him lean."),
        new Voice("My hands go on tying knots when I'm fast asleep.",
            "Is that a problem?",
            "Only when I'm sharing a bunk. My mate woke up with a very handsome bow at the end of his beard.",
            "I've taken to wearing mittens."),
        new Voice("I bought the whole back bench for a ghost.",
            "Who rides with you?",
            "An old school friend. We made a promise to ride the first car when we were young. They took so long putting the last rail in.",
            "Leave a little room beside me, would you?"),
        new Voice("My bread's in a hurry. Give us a little room.",
            "Is it still rising?",
            "First time I ever used my aunt's starter. I put a whole spoon in. The basket's making the most terrible noise.",
            "It ate the lid."),
        new Voice("I have the kind of face that makes people ask where north is.",
            "Where is north?",
            "Haven't the faintest. I keep a little arrow on the inside of my wrist. Would you mind reading it to me?",
            "I found the arrow on my other wrist."),
        new Voice("That new beam has one of my teeth in it.",
            "Rough day at work?",
            "A fine day. My son cut his first mortise. I laughed so hard my false tooth dropped clean in the joint and he hammered it home.",
            "Best fit he's ever made."),
        new Voice("I keep a tiny hammer in my purse for the brass joints.",
            "On the swan?",
            "On my knee. Made the hinge myself. Makes an awful squeak in the rain, which is why I'm walking slowly.",
            "Quiet as a mouse today."),
        new Voice("I'm practising a bow. Will you give me a mark out of ten?",
            "Who's it for?",
            "The whole kitchen. I got the job carrying the wedding pies. You bow, you turn, you try not to give the bride a face full of goose.",
            "I practised with a cushion. Six out of ten."),
        new Voice("I come here for the shadows on the stones.",
            "Why the shadows?",
            "When a swan goes over you can see its little feet. The carver put feet under every single one.",
            "That one's got a crooked toe."),
        new Voice("Do you have a word for being homesick on your own doorstep?",
            "Are you leaving?",
            "Just arrived. They moved the fish market and mended the road. I used to know this street by the holes in it.",
            "One of the old holes is still there under the stairs."),
        new Voice("I brought that big bell over on a raft.",
            "How'd you keep it afloat?",
            "Four empty beer barrels and the promise of a kiss when I got home. I paddled quite fast.",
            "She says I came in faster than the tide."),
        new Voice("Do you see that gold strip on my hem?",
            "Did you win a prize?",
            "For the ugliest waistcoat in the dyers' hall. I made it for a man who didn't pay his bills. He asked for two more.",
            "I'm doing him a matching hat now."),
        new Voice("If you hold the lemon leaf against the sun you can see a hundred tiny windows.",
            "What lives inside?",
            "The oil. Here, fold it. You'll smell our street on your hands for hours.",
            "There's a little green left on your fingers."),
        new Voice("I thought that ship on the wall was mine till I saw the flag.",
            "Which was yours?",
            "The one with a spoon on the mast. Our cook saw a reef the lookout missed. We sailed under his spoon for nine years.",
            "I keep a spoon in my hatband for luck."),
        // East road
        new Voice("Does this look like a good place to propose?",
            "On the tram?",
            "Round the bend. She told me once the river looks like a silver ring from up there. I have a much smaller one in my hand.",
            "I think I'll wait one more turn."),
        new Voice("I had to give a cake a ticket this morning.",
            "Did the cake mind?",
            "It was six layers tall. I sat with my chin on the top one to keep it from falling over.",
            "There's still icing on my chin."),
        new Voice("We've got a crab loose on the upper deck.",
            "Do you need a hand?",
            "Best throw him a bit of string. He was meant for the pot but he's made it all the way up those stairs. I think he's earned his life.",
            "He came back with the string."),
        new Voice("I carved a little whale under the arm of that bench.",
            "Can you see it?",
            "You have to feel for it. My daughter was afraid of the height so I gave her something to hold on to.",
            "Now she's taller than me."),
        new Voice("That gold leaf is so thin a single breath could buy a king's dinner.",
            "How do you lay it?",
            "I think of the first time I kissed my husband. I was too scared to breathe then, too.",
            "Forty years and it still works."),
        new Voice("I've got my clean shirt on under my dirty one.",
            "Long day?",
            "I'm waiting for the first whistle from the shipyard. If they call my name I'll want to look my best when I run in.",
            "Did you hear anything yet?"),
        new Voice("I brought a chair down for the old man who waits here.",
            "Where is he?",
            "Left on his first voyage at eighty. Won't be needing the chair till next spring. You're welcome to it.",
            "He sent me a picture of a flying fish."),
        new Voice("I mark the hours by the wheels.",
            "You count every car?",
            "Only the one with the patched roof. I can get a whole line of verse done between visits. Sometimes two.",
            "I'm stuck on a rhyme for orange."),
        new Voice("Somebody built a brick wall where the water used to be.",
            "Was this a dock?",
            "I used to put my feet in it after watch. Now I've got a pot of water at home with a little salt in it. It's close.",
            "I've put a boat in my pot."),
        new Voice("Give me a moment. I'm trying to remember the size of that man's back.",
            "Making him a coat?",
            "A sail. He's the last one to have seen our father's boat. I asked him to stand with his arms out as wide as he remembered it.",
            "I think I'll make it a little wider."),
        new Voice("I can make your hands smell of apples till tomorrow.",
            "A perfume?",
            "A salve for sailors. Hard work getting the smell of fish out. Harder when you have to go straight home and gut another one.",
            "Apple, with a trace of herring."),
        new Voice("You can tell which way the wind's going by the bells on that woman's skirt.",
            "Are you watching the weather?",
            "I'm working up the nerve to ask her to dance. The wind keeps giving me a little preview.",
            "I think I know the steps now."),
        new Voice("Do you know where the cheap seats are?",
            "Every seat's free.",
            "That's a wonderful thing. I've been carrying a little bag of coppers all the way from the house. We can have buns.",
            "There's a bun in here for you."),
        new Voice("I baked a biscuit in the shape of the new school ship.",
            "Did it sail?",
            "All the way across a bowl of tea before the mast went over. Nobody got hurt. I ate the crew first.",
            "I'm working on a second biscuit."),
        new Voice("My mother can row faster than this car.",
            "Really?",
            "For about the length of the platform. She makes me stand here and call the finish before the wheels get going.",
            "Still the quickest woman on the quay."),
        new Voice("I've got a pocket full of round corners.",
            "What does that mean?",
            "Offcuts from the window frames. Little ones like to build arches with them. Mine built the whole station on the kitchen floor.",
            "The kitchen has a second station now."),
        new Voice("I'm saving up to buy back my own bell.",
            "How'd you lose it?",
            "Made it for an inn that closed. It has the note my father used to whistle at the door. I want to hear it at home again.",
            "Only two more shifts to go."),
        new Voice("I sleep best when I can hear the rails.",
            "Even the night car?",
            "That's my favourite. I know the woman who sweeps the last one. The minute the wheels stop she comes upstairs and puts her cold feet on me.",
            "Her feet were like ice last night."),
        // Carts
        new Voice("No, you can't buy the little cart.",
            "Who made it?",
            "I built it for a child who wanted to sell lemons like his dad. Then I saw how easily the thing turned and traded him mine.",
            "He's still trying to get his cart back."),
        new Voice("Try the sharp ones with a pinch of sugar and salt.",
            "Who taught you that?",
            "A diver. He said it was the taste of coming up for air after a very long time below. He made me eat three.",
            "I've saved a little packet for the next dive."),
        new Voice("I can wheel this load all the way to the quay with one finger.",
            "Will you show me?",
            "Take a look at the axle. Two rings of little brass balls. My apprentice put them in on a dare.",
            "Smooth as butter. Twice the price."),
        new Voice("I've got lemons so sweet even the wasps queue up.",
            "How do you grow them?",
            "Every tree stands over a barrel of broken sugar cones. My grandmother's idea. The wasps seem very fond of her.",
            "The wasps arrived before the car today."),
        new Voice("That crate holds a whole orchard.",
            "All those seeds?",
            "Every pip from my father's last crop. I try to give one away for every wheel I mend. One day I'll walk this road in the shade.",
            "A lady brought me a leaf from my first tree."),
        new Voice("Keep the white part of the peel.",
            "Does it taste good?",
            "Boil it twice, then put it on a stick and dip it in honey. Children follow me halfway home when I've got a pot on.",
            "I could hear them waiting outside at dawn."),
        new Voice("The basket's a bit lopsided. So am I.",
            "Was it your first?",
            "I made it on the deck in a gale. Still the only basket I've made that can stand up on a sloping roof.",
            "Somebody's ordered three for the belfry."),
        new Voice("I make a cake with no flour at all.",
            "What's in it?",
            "Ground almonds and the whole fruit, skin and all. The car driver buys a slice and I get to ring the little bell.",
            "I got to ring it twice this morning."),
        // Soundings and Twilight School
        new Voice("Hold this end between two fingers. Feel the bump just there?",
            "Did you tie that?",
            "I put my own knot in every sounding line. Two twists and the end turned back, like a little ear. That's how I knew the old one had been cut.",
            "I still feel for that second twist."),
        new Voice("Mind the black stripe. That's the edge of my classroom.",
            "Still studying?",
            "One more voyage and I get my own slate on the bridge. I've made a terrible mess of this one practising my signature.",
            "I can spell my name in a headwind now.")
    };
    static Voice tale(SwanFolk a){
        int k=a.route();
        return WORDS[switch(a.work()){
            case BOOTH->k;
            case PLATFORM->12+k;
            case PURSER->24+k;
            case PASSER->36+3*k+a.sequence();
            case CART->72+k;
            case NETS->80;
            case TEACHER->81;
        }];
    }
    private SwanFolk who(){return resident.passenger;}
    @Override public String key(){return "swan/"+who().key();}
    @Override public Component place(){
        var f=who();
        return Component.literal(switch(f.work()){
            case NETS->"Soundings   ·   Rope maker";
            case TEACHER->"Twilight School   ·   Final year";
            case CART->"Swan Line   ·   Lemon cart";
            case PASSER->stop(f.route()).name+"   ·   Traveller";
            default->stop(f.route()).name+(f.route()<6?"   ·   Southbound":"   ·   Northbound");
        });
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){resident.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook book){return menu(n,book,0,0);}
    private static Choice ask(String text,int to){return new Choice(Component.literal(text),to);}
    private static final Choice MORE=ask("One more thing.",0);
    private static Page line(String s,int memory){return new Page(Component.literal(s),memory,MORE);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        if(!resident.willing(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))
            return new Page(Component.literal("Give the watch a little time. I'll be here."),0);
        var f=who();
        if(n==4 && f.work()==SwanFolk.Work.CART)return line(hamper(p),0);
        int bits=CrossingBook.speak(p,f,n);
        if(f.witness() && (n==3 || n==5 || n==6))return mystery(f,bits);
        return menu(n,book,bits,p.level().getGameTime());
    }
    static String directions(SwanFolk f,int bits,long now){
        var job=f.work();
        if(job==SwanFolk.Work.TEACHER)return "Back along the pier and west to the blue platforms. The two stone ships over the crossing point straight to Blue Dyer.";
        if(job==SwanFolk.Work.NETS)return "A short walk south to Ropewalk. West side goes south, east side goes north. Look for Hett on the ground floor, west side.";
        if(job==SwanFolk.Work.CART)return "The first fruit of the morning goes to riders with all six stamps. You get one where you board and one where you get off. Ask /adventurer line about the ones you still need.";
        int i=f.route(),wait=in(now,i);
        String near=index(next(i))==index(i)?"the opposite platform":stop(next(i)).name;
        String when=wait==0?"A car's here now.":"About "+((wait+19)/20)+" seconds.";
        return when+" Go upstairs. Empty hand on blue for "+near+", gold for "+stop((i+legs(i,true))%12).name+
            ". Stay by the bell. Walk away to cancel. No fare.";
    }
    private Page menu(int n,VisitorBook book,int bits,long now){
        var f=who();
        var v=tale(f);
        int last=book.find(key());
        if(n==1)return line(v.answer,1);
        if(n==2)return line(directions(f,bits,now),0);
        if(n==7)return line(stop(f.route()).line,0);
        String text=last==0?v.first:v.again;
        if((bits&ANSWER)!=0){
            boolean open=(bits&NAMED)!=0;
            if(f.hett())text=open?"The men came down with a ladder and put the names on both sides of the car. My father's goes right over the door.":
                "Six little silver knots. I tell their children the names when we go round the bend.";
            else if(f.work()==SwanFolk.Work.NETS)text=open?"I never knew my mother's name could look so fine in gold.":
                "Mother was glad of the quiet. She showed me how to put six little knots in a bracelet.";
            else if(f.work()==SwanFolk.Work.TEACHER)text=open?"They've asked me to read the names at graduation. I hope my voice holds.":
                "I'll leave six blank spaces on the new chart. We all know who they stand for.";
            else if(f.work()==SwanFolk.Work.BOOTH && last>0)text=open?
                "Another family came to find a name over the doors this morning. "+v.again:
                "I've put a row of six knots on the back of your ticket. "+v.again;
        }
        Choice a=ask(last==0?v.question:"Tell me that again.",1),b=ask("How do I catch a car?",2);
        if(f.witness())return new Page(Component.literal(text),0,a,b,
            ask((bits&ANSWER)!=0?"How's the line?":f.hett() && (bits&LEAD)!=0?"I found the missing six fathoms.":"The short sounding line.",3));
        if(f.work()==SwanFolk.Work.CART){
            if((bits&ALL)==ALL)return new Page(Component.literal(text),0,a,ask("What are the stamps for?",2),ask("I've got all six stamps.",4));
            return new Page(Component.literal(text),0,a,ask("What are the stamps for?",2));
        }
        return new Page(Component.literal(text),0,a,b,ask("What's nearby?",7));
    }

    static Page mystery(SwanFolk f,int bits){
        if((bits&ANSWER)!=0){
            if(f.hett())return line((bits&NAMED)!=0?
                "Let them come for my father. The whole quay saw what he did. Try the hanging lamps in the four bell towers. The keepers will pull you up.":
                "Let the books say the depth was wrong. Keep the hands that cut the rope safe. Every bell keeper knows you now. Touch the hanging lamps for a lift.",0);
            return line("Try holding a compass up to a hanging lamp in a bell tower. It'll take you to the next bell you've visited. Crouch to go the other way.",0);
        }
        if(f.hett() && (bits&LEAD)!=0)return new Page(Component.literal(
            "Six fathoms cut into six lifelines. My father and five others went out to the roofs. The harbor calls it theft. I'd like to put their names on the cars. Willow fears what the watch might do."),1,
            ask("Put their names in gold.",5),ask("Six knots. Keep their names safe.",6),ask("I need to think.",0));
        if((bits&MEASURED)!=0)return line("The tide book's gone white, but the bell keeper has a copy. Climb the southeast Bell of Lead. Read What Came Back at the top, then take it to Hett under Ropewalk.",1);
        if(f.work()==SwanFolk.Work.TEACHER && (bits&LESSON)!=0)return line(
            "My slate says the line ran from Blue Dyer to Ropewalk. We marked five knots to a fathom. Take my end up the west steps at Blue Dyer and touch blue. Watch the count on the way.",1);
        if((bits&LESSON)!=0)return line("Stretch the line from Blue Dyer to Ropewalk. Up on the west side of Blue Dyer touch blue. If you're here at Ropewalk use the east platform instead. Count the knots from your seat.",1);
        if((bits&ROPE)!=0)return line("The school borrowed Willow's line. Pell copied the measures onto a slate the day before the flood. Look for Pell Farrow aboard Twilight School. Try /adventurer line for the way.",1);
        return line(f.hett()?
            "They docked my father's pay for a missing length of rope. He died still paying for it. Ask Willow Ketch at Soundings, just north of here, what they cut. /adventurer line will help.":
            "There's a maker's knot in the line. Willow Ketch at Soundings will know whose it is. Look for the warehouse just north of Ropewalk.",1);
    }
}
