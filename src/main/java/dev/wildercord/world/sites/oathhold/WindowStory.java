package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import static net.minecraft.world.item.Items.*;

/** Sixteen jobs at real windows. In every exchange the visitor speaks
 * first. A weekly return can show what became of the work, and leave a
 * sample with the person who helped. These are trade samples, never the
 * family's original things. Nothing takes the place of a supper errand. */
record WindowStory(Lines trouble,String customer,String maker,Plan first,Plan second) {
    record Lines(String one,String two,String three,String four){
        String at(int turn){return switch(turn){case 0->one;case 1->two;case 2->three;default->four;};}
    }
    record Plan(String suggest,String agree,String promise,Item scrap,String title,Lines ready,Lines later){
        ItemStack sample(){
            var piece=new ItemStack(scrap);
            piece.set(DataComponents.CUSTOM_NAME,Component.literal(title));
            return piece;
        }
    }
    private static Lines say(String a,String b,String c,String d){return new Lines(a,b,c,d);}
    private static Plan make(String idea,String agree,String promise,Item item,String title,Lines ready,Lines later){
        return new Plan(idea,agree,promise,item,title,ready,later);
    }
    Plan plan(boolean change){return change?second:first;}
    private static final class Catalog {
        static final WindowStory[] ALL=java.util.Arrays.stream(Lane.Use.values())
            .map(WindowStory::write).toArray(WindowStory[]::new);
    }
    static WindowStory at(Lane.Use use){return Catalog.ALL[use.ordinal()];}
    private static WindowStory write(Lane.Use use){return switch(use){
        case ANVILS->new WindowStory(
            say("He left his hammer on my step.","The one with half a heart on it?",
                "He can barely lift the head.","Would he mind me changing it?"),
            "Dad still goes out to the shed at six. Yesterday he spent the whole hour sorting nails.",
            "He taught me to hold a hammer. It feels wrong to take a file to his mark.",
            make("Keep the head. Lengthen his grip.","Keep his half of the heart.","I'll turn a handle for both hands.",
                STICK,"Two-handed grip pattern",
                say("That long?","One hand high, one low.","He can swing from the shoulder.","Try it on a soft nail first."),
                say("I have a complaint.","Too long?","He's banging away at six again.","Good. I missed my alarm.")),
            make("Forge a smaller head with his mark.","Make one he can lift.","I'll stamp the heart on the little face.",
                IRON_NUGGET,"Half-heart test strike",
                say("There's a second heart.","The little one left a print on the die.",
                    "Can I take that too?","I kept the first good strike for you."),
                say("Know what he made first?","A nail?","A hammer smaller than yours.","Oh. He's taking pupils again.")));
        case COOPERS->new WindowStory(
            say("The twins won't go near the tub.","Did that bottom come loose again?",
                "Their pony slips getting a drink.","Shall I lower the rim?"),
            "They carry water out in their hats now. It's a long way to come with wet ears.",
            "The staves are still good. I can sink the tub or make a step with the offcuts.",
            make("Set it low. Keep four feet on earth.","Let's sink it in the yard.","I'll bind the foot against the damp.",
                OAK_BUTTON,"Hoop peg from the low tub",
                say("Pitch on both sides?","Just below the earth.",
                    "Does the little mark go under too?","No. That's your water line."),
                say("The pony's happy.","And the children?","They've brought the ducks.","Charge them a feather each.")),
            make("Build a broad step that won't rock.","He needs somewhere firm to stand.","I'll cut grooves across the step.",
                OAK_PRESSURE_PLATE,"Offcut from the pony step",
                say("Run my hand this way?","Feel it catch?",
                    "His little hooves will grip.","I've put rails on both sides too."),
                say("Now he climbs up on command.","For a drink?","For a view over the gate.","He's learnt the baker's route.")));
        case COPPERSMITHS->new WindowStory(
            say("There's a leak by Father's dent.","In the tea kettle?",
                "One drop for every cup I pour.","I could cover it from inside."),
            "His thumb made that hollow. I count out the leaves by it every morning.",
            "A patch will hide the hollow inside. There's enough copper to give it a second bottom instead.",
            make("Patch it. Use the dent as a thumb rest.","I can still feel it from outside.","I'll put a silver patch inside.",
                IRON_NUGGET,"Kettle patch rivet",
                say("Feels just the same.","Try a finger inside.",
                    "Smooth. Where's the edge?","Rolled it under so it won't catch."),
                say("I keep taking the long way to the table.","Why?",
                    "An extra moment with his thumb in mine.","I'll put another pot on.")),
            make("Leave the dent open. Fit a second bottom.","Let me keep measuring by the dent.","I'll fit a copper shoe underneath.",
                COPPER_INGOT,"Copper shoe offcut",
                say("There's a little gap.","For the water to swell into.",
                    "And the old mark?","Put your spoon in. Still fits."),
                say("I measured out his tea.","Too strong?","Enough to float the spoon.","Just as he liked it.")));
        case LOCKS->new WindowStory(
            say("My sister wrote in my diary again.","Did she bend the key?",
                "No. She wants me to write back.","Does she know you read it?"),
            "She's asked why I left. I can tell her. I don't want her turning back the other pages.",
            "I made that lock for a reason. We could give them a letter slot or a second, thinner book.",
            make("Cut a slot for folded letters.","I'll write one page at a time.","I'll cut a slot above the latch.",
                TRIPWIRE_HOOK,"Letter slot catch",
                say("Can she get a finger through?","Not past the flap.",
                    "What about the paper?","Show it the fold first."),
                say("I had a letter this morning.","Did she ask again?",
                    "She drew the door I came back through.","Would you like a frame?")),
            make("Give them a book with two keys.","The old one stays locked.","I'll make a pair of keys for the new one.",
                IRON_NUGGET,"Blank from the twin keys",
                say("I can't tell them apart.","Hold them up to the light.",
                    "The teeth make a pair of hands.","They're yours. I drew round them."),
                say("We filled the first page.","Both of you?","We took turns doing the date.","A good start. Long month.")));
        case BOOKBINDERS->new WindowStory(
            say("She came on market day.","The note under the leaf worked?",
                "Yes, but it split at the stem.","The note or the leaf?"),
            "The leaf. It's the last one from the tree we met under. We're afraid to shut the book.",
            "I could bind it behind a guard or leave an impression on each cover. They go to different houses at night.",
            make("Bind a guard around the leaf.","We can take turns keeping it.","I'll sew in a paper frame.",
                PAPER,"Leaf guard pattern",
                say("Won't the stitches touch it?","See the little bridge?",
                    "It holds just the stalk.","And the rest can move in the binding."),
                say("We ran out of turns.","Lost the book?","We took a room over the shop.","I'd better fix that stair.")),
            make("Print the leaf on two covers.","One each, then.","I'll ink the veins before they dry.",
                BOOK,"First impression of the gold leaf",
                say("Mine faces the wrong way.","Put the two spines together.",
                    "Oh. They grow off the same branch.","Open them both at the first page."),
                say("I lent mine out.","Already?","She likes to sleep with my copy.","So much for one each.")));
        case HERBS->new WindowStory(
            say("The baby upstairs sleeps all night.","Good. How about you?",
                "I'm up at every little noise.","Would you like company or quiet?"),
            "By the time I come down to the shop I'm dead on my feet. Even the shutters sound like crying.",
            "I sit out here with tea before I open. Or we can stuff a cushion to take that rattle out of the sill.",
            make("Keep a place at the morning table.","I could use a second cup.","I'll keep the chair by the pot.",
                HONEYCOMB,"Honeycomb for the early table",
                say("Is there enough for two?","Enough for three.",
                    "Who else is coming?","Sometimes his mum gets up early too."),
                say("She came down with the baby.","Did he let you drink?",
                    "He slept the whole time on my knee.","Your eyes are closing too.")),
            make("Pack the sill so it closes softly.","I'd like one quiet night.","I'll sew the padding round the latch.",
                WOOL.white(),"Soft shutter lining",
                say("Is that wool?","From an old coat.",
                    "My window's a funny shape.","And I have a funny elbow."),
                say("I slept through the bread cart.","That thing with the cracked wheel?",
                    "And two bells after it.","Eat now. I've saved the heel.")));
        case GLOBES->new WindowStory(
            say("Nell can't see her star any more.","Has the new roof hidden it?",
                "Just until she's gone to bed.","How high is her window?"),
            "She wrote the star a letter. Now she thinks it's gone away because of something she said.",
            "I can turn a little mirror up towards the garden, or pin a turning sky above her bed.",
            make("Catch the light from the garden.","Show her the real thing.","I'll set a mirror on a swivel.",
                GLASS_PANE,"Offcut from Nell's mirror",
                say("Point it towards the tower?","Just past the lamp.",
                    "There are two bright spots.","Cover the lamp with your hand."),
                say("Nell says the star winked.","It went behind a cloud.",
                    "She winked back for half an hour.","I shan't tell her about the cloud.")),
            make("Make a sky she can turn herself.","She likes to do things herself.","I'll pin a wheel above the bed.",
                PAPER,"Nell's turning sky",
                say("Which pin goes in the middle?","The little brass one.",
                    "It's right through her star.","Turn it. That's the one that stays."),
                say("She knows where west is.","Did she find it on the wheel?",
                    "She wrote it on my pillow.","Better turn your bed round.")));
        case DRAUGHTS->new WindowStory(
            say("The postman followed your map.","Did he find the hill?",
                "He tried to climb the dog.","Did the dog move?"),
            "He's old. They had to carry him back to the hearth. The dog, I mean.",
            "I can draw a path round him. Or make a little mark you can move when he does.",
            make("Put the path past the hearth.","Let's draw a bend round him.","I'll move the path by the fire.",
                PAPER,"The long way round the dog",
                say("That's a long detour.","It goes past the kitchen.",
                    "Has the cook agreed?","She drew the last bit herself."),
                say("The post comes twice a day now.","More letters?",
                    "No. Soup at noon and pie at four.","We'll need a timetable.")),
            make("Cut a movable marker for the dog.","I'll mark him where he sleeps.","I'll cut him out of stiff card.",
                OAK_BUTTON,"Little dog map pin",
                say("He's got a red collar!","I wanted the postman to see.",
                    "That pin won't stick him?","He's only on the map, dear."),
                say("We had to move the pin.","How far?","One whole street. He heard a whistle.","Did you put a bell on the postman?")));
        case RUGS->new WindowStory(
            say("They won't share the basket.","The dogs?",
                "One sleeps on top of the other.","What does the bottom one say?"),
            "Nothing. That's what worries me. She waits until he moves before she gets a drink.",
            "There's room by the fire for a long rug, or I can make them two small ones they can carry.",
            make("One long rug with a ridge between.","Let them lie side by side.","I'll weave a little hill down the middle.",
                net.minecraft.world.level.block.Blocks.CARPET.red().asItem(),"Hearth rug ridge sample",
                say("Which side is the door side?","The red end.",
                    "She likes to see who's coming.","That's why the ridge is low there."),
                say("They sleep nose to nose.","Over the hill?",
                    "One ear each on top of it.","Just as well I used the soft wool.")),
            make("Two little rugs. Let them choose.","Give her one of her own.","I'll put a carrying loop on each.",
                net.minecraft.world.level.block.Blocks.CARPET.yellow().asItem(),"Small rug with a loop",
                say("Are those loops big enough?","For a dog. Try with two fingers.",
                    "She's bigger than you think.","The seam's doubled."),
                say("She took both rugs upstairs.","And him?","He sleeps in the basket.","A peace treaty at last.")));
        case SPICES->new WindowStory(
            say("Your bee's back in my hat.","She was here at breakfast.",
                "I'm due at a wedding.","Would she like to come?"),
            "It was my sister's veil first. I can't have a bee on one end and six children hauling on the other.",
            "She follows the orange peel on the brim. We can lead her home with it or put the peel in a garden posy.",
            make("Carry the peel back to the hive.","Let's get her home before the bells.","I'll make a little trail to the hive.",
                HONEYCOMB,"First comb from the hat bee",
                say("There she goes.","Wait until she lands.",
                    "That's our old bonnet!","She knows the way from there."),
                say("We heard her through the vows.","All the way from here?",
                    "I think she brought the family.","Did they sign the register?")),
            make("Hang a posy by the garden gate.","The garden could use a guest.","I'll tie up the peel with the flowers.",
                ORANGE_TULIP,"A flower from the wedding gate",
                say("Where shall I hang it?","On the sunny side.",
                    "Above the children's heads?","Well above. And mine, please."),
                say("The bride took the posy home.","And the bee?",
                    "Sat on the groom through supper.","At least she went formally dressed.")));
        case BAKERS->new WindowStory(
            say("My brother won't come past the door.","He still owes me a pie.",
                "He's been up since four to tell you.","Can he lift a flour sack?"),
            "He can't pay this week. He hates the thought of every early customer hearing him say so.",
            "I'd take an hour on the dough or a pair of hands on the bread cart. Ask him which he can manage.",
            make("An hour at the kneading board.","Could he work behind the oven?","I'll keep him a place at the dough.",
                WHEAT,"Flour from the early batch",
                say("He wants to come in the back.","I've propped the door.",
                    "How will he know when to stop?","When he can see his hands again."),
                say("I found him asleep at the table.","He made a dozen loaves.",
                    "There's flour in both eyebrows.","Two more than I had at his age.")),
            make("Send him round with the bread cart.","He knows the streets.","I'll save him the early cart.",
                BREAD,"Heel from the first round",
                say("What's the chalk for?","A mark by every door he visits.",
                    "What if no one's in?","Put a little moon. I'll go back."),
                say("I've counted the moons.","How many?",
                    "None. He waited for everyone to wake.","Well, he's earned that pie.")));
        case SILKS->new WindowStory(
            say("He's sailing again on Sunday.","Did he take the sunset ribbon?",
                "It's worn right through at the knot.","Can I unpick it?"),
            "He ties it round his wrist every time he sails. He won't put to sea with a new one.",
            "I can work a fresh cord through the old weave or set the worn knot inside a cuff.",
            make("Run a new thread through the old silk.","Keep it on his wrist.","I'll thread it from the sound end.",
                STRING,"Sunset ribbon core",
                say("I can see the new thread.","Only when you stretch it.",
                    "He'll pull hard on the knot.","Give it a good tug now."),
                say("I thought he'd gone.","Was the ship late?",
                    "He was teaching me the knot.","You'll have to teach me too.")),
            make("Sew the knot inside his cuff.","Keep the knot where he'll feel it.","I'll stitch it under the cuff.",
                DYE.red(),"Sunset cuff dye",
                say("It's on the inside?","Put your wrist through.",
                    "There. Against my pulse.","That's where the knot goes."),
                say("He waved from the top of the mast.","Could you see the red?",
                    "No. But I knew where it was.","That's the thing about a lining.")));
        case NETS->new WindowStory(
            say("His first net's too heavy.","He tied it all himself.",
                "He won't let me cut it down.","Can he haul it with a friend?"),
            "He's the youngest on the boat. If they have to pull his share he'll sit out the first trip.",
            "We could put in a second grip. Or teach him to lace two smaller nets together himself.",
            make("Give the crew a second grip.","Let him ask for another pair of hands.","I'll splice in a second grip.",
                LEAD,"Practice loop for two hands",
                say("This one's smaller.","It's for his hand.",
                    "The other one's enormous.","I traced the first mate's glove."),
                say("He brought home his first catch.","Who held the other grip?",
                    "The captain. They shared a sprat.","Hope he got the big half.")),
            make("Show him how to split and lace it.","He'll want to do the work.","I'll leave the middle seam for him.",
                STRING,"First middle seam",
                say("Which end does he start with?","The one with the blue knot.",
                    "And if it all falls apart?","Then he gets to do it again."),
                say("Two nets by the door this morning.","He split it clean?",
                    "And laced them round my boots.","Well, he caught something.")));
        case TACKLE->new WindowStory(
            say("The crab took another line.","The one with scissors?",
                "It went right through the cord.","How far up from the hook?"),
            "Just there, where the knot starts. I don't want to hurt the crab. My boy's named him.",
            "I can wrap the last inch in wire or tie the bait high enough for the fish to come up to it.",
            make("Wrap the line above the hook.","Let's protect the cord.","I'll wind a little sleeve of wire.",
                COPPER_INGOT,"Offcut from the crab guard",
                say("Can I bend it?","Round your thumb.",
                    "Will he know it's there?","One nip and he'll hear a click."),
                say("He tapped it with one claw.","And then?",
                    "Tapped twice more and waited.","He wants you to knock back.")),
            make("Move the bait up off the bottom.","Leave the bottom to him.","I'll fix a float above the bait.",
                STICK,"Painted float stem",
                say("The red mark goes under?","Just up to the white.",
                    "And the crab can't reach?","Not unless he's learnt to swim."),
                say("I saw two little claws at the top.","He swam?",
                    "No. He rode up on the boot.","Ah. You've caught that one before.")));
        case SALMON->new WindowStory(
            say("Father owes you one more verse.","I was looking forward to it.",
                "He hasn't got the breath these days.","Could he hum the tune?"),
            "He's been saving his voice for the last line. He wants to settle his own account.",
            "I remember the first three verses by heart. I could take the long parts or write the last one on the board.",
            make("Sing it with him. Leave him the end.","Will you carry the tune?","I'll stop before the last line.",
                PAPER,"A verse with a space at the end",
                say("These marks are for breathing?","One on each side.",
                    "You've left the last line blank.","That's his. He'll know it."),
                say("We heard you from the boat.","Was he loud enough?",
                    "Not him. You. The gulls all left.","Then I'll sing every morning.")),
            make("Give him the chalk and the board.","He can write it himself.","I'll clear a space under the prices.",
                DYE.white(),"White chalk from the fish board",
                say("You've put it down so low.","He can sit on the box.",
                    "The writing will run in the rain.","I'll bring the board inside."),
                say("It's gone from the board.","I washed it yesterday.",
                    "I heard a child singing it today.","Yes. The price of salmon too.")));
        case STEVEDORES->new WindowStory(
            say("We've found the old boat's name.","Under the last coat of paint?",
                "Just the L and the tail of a K.","Is there room to put it back?"),
            "She hauled half the street out of the water. I don't want people calling every copy the Lampwick.",
            "We can rub the surviving letters for the shed or put the name on a board and fix it to her bow.",
            make("Hang the old lettering in the shed.","Keep those two letters safe.","I'll take a rubbing for the shed.",
                CHARCOAL,"Charcoal from the Lampwick rubbing",
                say("Is that a thumbprint?","Yours. You held the paper.",
                    "Shall we do it again?","Leave it. You were there too."),
                say("The gap between the letters is full.","Someone wrote the name?",
                    "Everyone wrote their own.","We'll need a longer wall.")),
            make("Let the real boat carry her name.","Put it back on her bow.","I'll cut the board to fit the old holes.",
                OAK_SIGN,"Lampwick lettering trial",
                say("No new nails?","The old ones held.",
                    "What if the paint comes off again?","Run your finger in the grooves."),
                say("I heard someone call out to her.","Did they recognise the board?",
                    "They knew the way she sat in the water.","Good. That hasn't changed.")));
    };}
}
