package dev.wildercord.world.sites.oathhold;

import java.util.List;

/** Each block has four workshops and two possible commissions. These
 * are the bits people saw from their windows AFTER the cart left. */
final class YardTales {
    private YardTales(){}
    private record Skill(String office,String sample,String cry,String lesson,String mistake){}
    private static final List<Skill> CRAFT=List.of(
        new Skill("weaver","a thumb of silk","Watch the gold thread!",
            "Look under the frame. See my daughter's footprints? She would stand on my feet and work the treadle.",
            "I wove my cuff into a bridal train. We rehearsed the whole procession that way."),
        new Skill("pastry cook","a star pie","Still warm underneath.",
            "When my sister ran away she left me the little pastry wheel. I still put her initials on the bottom.",
            "Pinched all the chimneys shut on my first batch. Bang. Six skylights."),
        new Skill("silversmith","a watch spring","It wants to uncurl!",
            "The palace buys every good watch in the street. The crooked ones stay here. It's always time for tea somewhere in this yard.",
            "A spring escaped into the cherry tree. Listen when the wind gets up."),
        new Skill("dyer","a jar of iris blue","Mind your sleeves.",
            "A wet sleeve lies. Hang a scrap in the shade, one in the sun, one in your window. Wait till tomorrow.",
            "I dyed the king's stockings in two pans. The left one came out a day darker."),
        new Skill("cutler","a knife blank","Flat side up, please.",
            "I made a knife so fine the chef asked me for eleven more. Now I spend half my life eating the proofs.",
            "My first blade could cut a falling leaf. I hadn't left room for a handle."),
        new Skill("armourer","a little shield","Give the rim a tap.",
            "You know how a soldier comes round to see the front in the mirror? I watch how easily they turn.",
            "My polish was so good a drake fell in love with his reflection. Couldn't get near the rack for days."),
        new Skill("bowyer","a twist of flax","Keep it dry!",
            "My shortest bow belongs to a girl who stands up in the saddle. She brings me an apple every time she misses.",
            "Shot the bell rope clean through. Saw the porter cross the yard at an astonishing pace."),
        new Skill("saddler","a new buckle","Pull on it. Go on.",
            "My clients come in on four feet. If one leans away when the leather comes out, I know where to start.",
            "Mixed up the straps at the races. The pony went home in the mayor's belt."),
        new Skill("bookbinder","a stitched book","Read the flyleaf!",
            "Grandfather glued his poems into the boards of the tax books. I find a new one every winter.",
            "Bound a ghost story upside down at the murder. You should have seen the reader jump."),
        new Skill("herbalist","a pot of balm","Try it on that thumb.",
            "I grew up following the bees. Now I plant a path for them from here to my old house.",
            "A pinch of mint, it said. I put in a fistful. The whole yard sneezed."),
        new Skill("incense maker","a cedar curl","Smell that? First rain.",
            "Our grandmother was blind. She could tell how far up Abbey Road she'd walked from the smoke.",
            "I left a coil in the wrong room. Six students handed in exactly the same dream."),
        new Skill("glassblower","a sky bead","Look through it!",
            "I put a little air in every bead. My boys trade them by the size of the bubble.",
            "My first bottle rolled into the lane. It's a very handsome paperweight now."),
        new Skill("fishmonger","a peppered fillet","First of the catch!",
            "The ferry bell used to mean my father was home. Now my girl rings it and I have two suppers on the stove.",
            "Took a live eel to the kitchen in a sieve. It got there first."),
        new Skill("chart maker","a compass rose","Where's north today?",
            "A good chart shows you the rocks. A better one tells you which side of the island smells of bread.",
            "Drew the island from the stern. Everyone had to turn round to recognise it."),
        new Skill("sailmaker","a braided line","Put a shoulder to it!",
            "See the blue strand? If that breaks we change the line. My own boat taught me the expensive way.",
            "Sewed a pocket into the mainsail for my lunch. The first gull up there told all the others."),
        new Skill("baker","a salt loaf","Save me a heel.",
            "I brought the starter across the water in a teapot. It was the only passenger that needed feeding twice.",
            "Tried to carve a swan in the dough. People still ask me for the angry goose.")
    );
    static String trade(int i){return CRAFT.get(i).office;}
    static String sample(int i){return CRAFT.get(i).sample;}
    static String call(YardHand f){
        if(f.maker())return (f.lot()&2)==0?"That's the one.":"In under the eaves!";
        return CRAFT.get(f.shop()).cry;
    }
    static String part(YardHand f){
        var s=CRAFT.get(f.shop());
        return f.maker()?s.lesson:s.mistake;
    }

    private record Order(String outside,String inside){}
    private static final List<Order> ORDERS=List.of(
        new Order("We've made a little rack for two pairs of shoes at the bell tower. Lemon's brother still runs out barefoot when the pies come.",
                  "Arlen wants a whole octave of crusts. Can you imagine our cook tuning a pie with a fork?"),
        new Order("Hope's father asked for another length of ribbon. He's reading two books at once now.",
                  "That old mare comes up to the back gate and lifts a hoof. She's after a bow for each knee."),
        new Order("We sent the reading room a little lamp with two shades. The last two readers stay till it goes out.",
                  "The ferryman ordered a step for the gangplank. It's just wide enough for two pairs of feet."),
        new Order("We framed the pigeon's second print. He flew in and signed the glass.",
                  "We've had three captains in for violet gloves. I keep a pad of wet ink by the door."),
        new Order("Cricket wants a second hat. Apparently you need a spare when the rabbit's asleep.",
                  "We've tied the seal to a loop inside the cloak. I'm hoping she'll give us another turn."),
        new Order("The newlyweds wanted a little ladder for the cake. We sent one in sugar. They ate that too.",
                  "We make the school bells in pairs these days. One to ring, one to eat on the way home."),
        new Order("Kit's sister came here for ink that only shows up by the fire. I promised to say nothing about it.",
                  "We put handles on both flour sacks. You can hear Pearl and her husband all the way down the slope."),
        new Order("We made a second stool to fit under the roses. At noon you can sit with a friend in the same shadow.",
                  "The little soldier gets an umbrella for his left hand. He takes his bow under a shower of paper rain."),
        new Order("Goldie sent a drawing for a teapot with eleven spouts. I've got as far as five.",
                  "The kitchen cat shreds a corner of his box every morning. We keep a stack of fresh ones here."),
        new Order("The ferry folk brought rushes for our roof. I can smell the river in the rain.",
                  "We gilded the little knight. On a clear evening you can see him give chase from the quay."),
        new Order("Fern wanted a knocker low enough for her little lad. He announces every single stick of firewood.",
                  "The school wants a smaller bell beside the first. A very small voice asked if it could mean playtime."),
        new Order("We made a frame for the bootlace. Her first red arrow hangs under it.",
                  "Basil asked for a hollow board under the front row. Now you can feel the march from the cheap seats."),
        new Order("The sisters ordered matching elbow guards. If they swing round together the lions touch noses.",
                  "We put a bowl on the second stair. He stops there for a drink even on the way down."),
        new Order("We found another name in the dust behind the picture. Bracken's gran won the cup twice.",
                  "The winner ordered a little hurdle beyond the finish. He makes his jump there after the crowd goes home."),
        new Order("We fit a whistle to the handle of every soup pot now. Ivo has lost the element of surprise.",
                  "Bee wants a mirror for the stable. We had to take the measurements while the unicorn was out."),
        new Order("The lion needed a softer nose. We stitched it on between naps.",
                  "A night watchman down the road asked for a bear. He wakes up if anyone so much as folds a sheet."),
        new Order("We've been asked to shoe a broom. The farrier says he'll do it if Storm will stand still.",
                  "The dog has a postbag of his own now. One side for letters, the other for fees."),
        new Order("The star's worn thin already. Mave asked us to leave room on the back for every last place.",
                  "We put the old colours over the start. Otis still gets there before the sun."),
        new Order("Colly's second volume is all the names the cats actually answer to. One page so far.",
                  "We sent Della a longer bookmark. You can find a good morning by the date stitched down the side."),
        new Order("We took a little hive up to the window. Min's mother recognised the queen by her walk.",
                  "Tavi made us fit a music stand to the upstairs sill. Nobody knows the name of the second singer yet."),
        new Order("Ida asked us for a perch by the mat. She's stopped trying to time the lessons.",
                  "We cut the next coil a little shorter. Saffron likes to catch the dumplings before they sink."),
        new Order("The little garden has a fence and two gates. The beetles go underneath.",
                  "We set the lens in a ring. The twins pass it back and forth on a string between their beds."),
        new Order("We hung Fenn's portrait over the back gate. The pigeons won't come near the place.",
                  "We pressed the leaf between two scraps of glass. Cori can see the light through it again."),
        new Order("Holm has ordered six tiny flags. The theatre people have started taking bets on the beetles.",
                  "The finch has a step of his own. He gets in before the sparrows can splash the water out."),
        new Order("We fitted a little mint tin to the handrail. On a busy morning Garth fills it twice.",
                  "Blythe asked us to round the corners of the atlas. It took a week to sail round every island."),
        new Order("We put a patch on one dancing shoe. Timo made us promise to do the other one in twenty years.",
                  "The archive came for orange peel today. Orchid's grandmother has a whole shelf to herself."),
        new Order("We tied a label to every jar. Silvie's sister took them off and drew the leaves on the wall.",
                  "Reeve asked for a stand shaped like a tree. The youngest singers get the very top branch."),
        new Order("We put a second handle on the pan. May flips the fish high enough to see from the lane.",
                  "Two new stools went down to the quay. Jonah sent back a neatly wrapped parcel of bones."),
        new Order("Zola brought the last walkers here by mistake. We've put a little arrow on the back gate.",
                  "We made a cradle for Wick's compass. The needle settles down as soon as they reach the ironworks."),
        new Order("Kel asked for enough yellow to mark the whole berth. Even in fog you can find your way by the knots.",
                  "The sisters brought both knots here to be framed. We left room for a third."),
        new Order("We fitted a bell to Lio's basket. It's been up and down the lock four times since breakfast.",
                  "Rosa asked for a longer bench. Half the quay comes to hear what the lock keeper saw.")
    );
    static String order(int block,int choice){
        var f=ORDERS.get(block);
        return choice==1?f.outside:f.inside;
    }
}
