package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;
import net.minecraft.world.item.Item;
import static net.minecraft.world.item.Items.*;

/** Keep both ends of a conversation together. A cook asks for a
 * detail, a visitor chooses how to pack, a pupil remembers why and
 * the cook hears the answer. Replies name an actual person. */
public record KitchenTales(String call,String memory,Half first,Half second,String home,String supply) {
    public record Half(String request,String reply){}
    public Half turn(boolean b){return b?second:first;}
    public static KitchenTales of(SchoolDish dish){
        return switch(dish){
            case EMBER -> new KitchenTales("Two sticks, one flame!",
                "The first apprentice here went up to Ember with a covered brazier. There's still a little door on the side. I wish I knew what he put in there.",
                new Half("Leave the ends bare.","That hatch holds the burnt ends. We draw lots for them."),
                new Half("Wrap the ends in paper.","A paper bird! We send the wrappers back through that hatch."),
                "I thought it was for more coal. I'll save a place by the fire.","cooked chicken");
            case IRON -> new KitchenTales("Fresh off the anvil!",
                "The Iron school sent me a pair of waffle irons. These blue plates are heavy enough to crack a paving stone. How did they eat in the yard?",
                new Half("Cut it into squares.","Four rows of four. We play a game and eat the pieces."),
                new Half("Leave the grid whole.","We chill the plates in snow and carry the waffles to the forge."),
                "That explains the dents. I'll take the plates off the high shelf.","wheat");
            case THUNDER -> new KitchenTales("One long potato!",
                "A Thunder student once cut a potato into one long curl with a training sword. My knife still skips a turn. How do they do it?",
                new Half("Stretch the coil.","Turn the stick. The edge hardly moves at all."),
                new Half("Wind it up tight.","They practise on apple peel first. Try a short blade."),
                "Hold the pan a minute. I'll try it on this one.","potato");
            case CRIMSON -> new KitchenTales("Mind the hot sugar!",
                "A parcel of red silk arrives every harvest. There are always exactly as many ribbons as apples in my tree. Find out who's counting.",
                new Half("Tie a small bow.","The rook on the practice rail steals a pip for every apple."),
                new Half("Tie a long streamer.","Our youngest climbs the bell tower. She can see your tree."),
                "I shall leave the topmost branch alone this year.","apple");
            case STARLIT -> new KitchenTales("A sky you can eat!",
                "My father climbed the Starlit stairs on the night I was born. The bun he drew in his notebook has a missing point.",
                new Half("Keep all five points.","He was saving the fifth point for you. We still do that."),
                new Half("Leave a little gap.","A point for the late traveller. Their lamp is still burning."),
                "I'll leave one in the window tonight. Look for the light.","glow berries");
            case HOURGLASS -> new KitchenTales("Catch the last drop!",
                "The very first custard set upside down. The Hourglass cook laughed and made a second one to fit. Which half did they eat first?",
                new Half("Pour honey on top.","You have to get the cherry down before the honey."),
                new Half("Pool it underneath.","The apprentice turns the plate while the master blinks."),
                "We shall need a few more napkins. And a quicker apprentice.","sugar");
            case ECHO -> new KitchenTales("A roll for two voices!",
                "Someone used to sing across the courtyard when the sponge came out of the oven. The Echo school knows the next line.",
                new Half("Start from the middle.","A thread of cream unwinds. A little bell runs home."),
                new Half("Start at the crust.","Turn your face to the mountain. Wait for your own hello."),
                "Yes. You got the tune right too. Hang on while I write it down.","allium");
            case VENOM -> new KitchenTales("Mint for a tired tongue!",
                "All the old cups had the same little snake for a handle. The Venom school asked for one looking the other way. I never heard why.",
                new Half("Point the head left.","Our tea keeper lost two fingers. Now the cup sits just right."),
                new Half("Point the head right.","Two handles together make a heart. It's for a wedding."),
                "A second set is going up on the morning cart. On the house.","sweet berries");
            case DAWN -> new KitchenTales("A sun for your pocket!",
                "One Dawn student kept sending back my tarts with a single bite missing. They were still warm. Will somebody tell me what was wrong?",
                new Half("Pinch the petals high.","We nibble one petal to tell the cook it arrived safely."),
                new Half("Fold the petals flat.","That's the shape of the sun when it clears the east tower."),
                "All this time I was blaming the salt. Here, try a second one.","egg");
            case VERDANT -> new KitchenTales("Unwrap it by the knot!",
                "At Verdant they fold a leaf without breaking a vein. Mine split as soon as the rice swells. Ask them what I'm missing.",
                new Half("Steam it on the stalk.","Soak the knot too. It gives a little as the rice grows."),
                new Half("Double up the leaves.","Cross the grain. The second leaf holds the first together."),
                "I can take the spare string off now. Would you like it?","bamboo");
            case DUNE -> new KitchenTales("Count the layers!",
                "There's fine green dust in the old Dune tins. The last baker said the secret was in the way you closed the lid.",
                new Half("Tap the lid twice.","That knocks the pistachios into the honey before it sets."),
                new Half("Turn it on its side.","We let the last of the syrup run into the corners."),
                "You can have the corner piece. That's always the best one.","honeycomb");
            case GALE -> new KitchenTales("Hold the paper tight!",
                "I've seen a Gale student carry a whole tray of these up the cliff in a crosswind. Thirty white peaks and every one standing.",
                new Half("Turn it into the wind.","The points cut the wind. Walk as if you're drawing a bow."),
                new Half("Tuck it in a sleeve.","One sleeve for the sweets, one for the ballast."),
                "The next lot can travel on foot. You'll have saved me a cart.","feather");
            case TIDE -> new KitchenTales("Careful, it jumps!",
                "When I sent a pair of new fish moulds to Tide, they sent one back with a tiny hole in the tail. It makes the most curious whistle.",
                new Half("Start at the head.","That's the call for the first swimmer to come ashore."),
                new Half("Save the tail.","The little ones blow through the tails. We can hear them in fog."),
                "I'll make a dozen this week. Every swimming party gets one.","kelp");
            case RIME -> new KitchenTales("Snow while it lasts!",
                "The Rime school ordered a bowl of snow in the dead of winter. I wrapped it in six blankets. Ask them how far it got.",
                new Half("Leave the berry on top.","It made it all the way to the infirmary. The berry was first to go."),
                new Half("Hide the berry inside.","A spoonful of summer! The elder stopped halfway up to taste it."),
                "Then the blankets did their job. I'll sew them into a proper bag.","snowball");
            case HOLLOW -> new KitchenTales("Open it in the light!",
                "Every Hollow bun has a little moon of sesame seeds. The last order had a drawing of a full moon in the margin.",
                new Half("Make a crescent.","A crescent means keep one warm for the person on watch."),
                new Half("Give them a full moon.","A full moon means the watch is back. We can eat together."),
                "They're all coming back this time. I'll fill the second steamer.","ink sac");
            case STONE -> new KitchenTales("A mountain in your hand!",
                "The Stone school sends my plates back with a smooth patch in the middle. They're cut from the same slate as the stairs.",
                new Half("Press the rice down firmly.","We practise the flat of the palm while the rice is warm."),
                new Half("Leave the plum loose.","A plum stone spins on slate. Whoever spins longest gets seconds."),
                "I kept one plate. Try it, the middle is as smooth as glass.","dried kelp");
        };
    }
    static Item ingredient(SchoolDish dish){
        return switch(dish){
            case EMBER -> COOKED_CHICKEN; case IRON -> WHEAT; case THUNDER -> POTATO; case CRIMSON -> APPLE;
            case STARLIT -> GLOW_BERRIES; case HOURGLASS -> SUGAR; case ECHO -> ALLIUM; case VENOM -> SWEET_BERRIES;
            case DAWN -> EGG; case VERDANT -> BAMBOO; case DUNE -> HONEYCOMB; case GALE -> FEATHER;
            case TIDE -> KELP; case RIME -> SNOWBALL; case HOLLOW -> INK_SAC; case STONE -> DRIED_KELP;
        };
    }
}
