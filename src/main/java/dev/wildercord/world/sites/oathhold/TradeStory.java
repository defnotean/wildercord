package dev.wildercord.world.sites.oathhold;

import java.util.List;

/** Each trade circulates one question around its benches. The owner of
 * each square also has a memory of this particular corner of the city.
 * The trim number is part of the address. Keep these in register. */
record TradeStory(String problem,String first,String second,String reply,String other,
                  String clerk,String merchant,String sweep,String guard,List<String> owners){
    String answer(boolean flip){return flip?other:reply;}
    String label(boolean flip){return flip?second:first;}
    String greeting(GuildHand f){
        return switch(f.duty()){
            case 0 -> owners.get(f.square().trim());
            case 1 -> problem;
            case 2 -> clerk;
            case 3 -> merchant;
            case 4 -> sweep;
            default -> guard;
        };
    }
    private static final List<TradeStory> STORIES=java.util.Arrays.stream(GuildSquare.Trade.values())
        .map(TradeStory::collect).toList();
    static TradeStory at(GuildSquare square){return STORIES.get(square.trade().ordinal());}
    private static TradeStory collect(GuildSquare.Trade job){
        return switch(job){
            case DROP -> new TradeStory(
                "The first good nail I ever made came out bent. My brother hung his hat on it for twenty years. The guild wants it in a case.",
                "Lend them his hat too.",
                "Keep it on the wall.",
                "The old hat gets a new visitor every hour. Someone even left a feather in the band.",
                "There's a new hat on that nail every evening. Nobody round here locks a door.",
                "A nail shaped like a question mark. I turned the paper sideways before I signed.",
                "Twelve straight nails for a penny. The bent one isn't for sale.",
                "I swept a feather out of the nail bin. Still had a red ribbon on it.",
                "The old hammer rattled the windows. When it stopped I could hear a baby snore.",
                List.of(
                    "Everyone in my family gets to strike the first blow on their birthday. Even the little ones.", // The First Strike
                    "Eight nails for a shoe and one to hang the bill where the horse can see it.", // Nine Nails
                    "They told me the head was too light. I put a longer handle on and let them try again.", // Underweight
                    "My left boot makes sparks when I hurry. That's how my children know I'm coming.")); // Iron Heel
            case WYRM -> new TradeStory(
                "The old dragon kiln whistles just before the glaze sets. I can silence it, but half the street sets the bread by that sound.",
                "Give the baker a bell.",
                "Let it whistle.",
                "Two little bells now ring out of step. The baker laughs every single time.",
                "We tuned the whistle down a little. The bread comes out just as the high note breaks.",
                "The bakers put their names down for the first firing three days running.",
                "A cup from the first firing costs a loaf. I like the ones with the running blue glaze.",
                "Hot ash came through a hole in my shovel. That's how I learned to dance.",
                "I walk the roof at firing time. All the children hang out of windows like socks.",
                List.of(
                    "Drop a clove on the hot bricks. That smell takes me back to my mother's kitchen.", // Clove Smoke
                    "Stand beneath those teeth and you'll feel heat through the soles of your boots.", // Ashen Mouth
                    "I broke the left fang getting this place built. See the gold round the new one?", // Dragon's Tooth
                    "On cold mornings I cough first and the dragon answers. People take bets on who'll stop.", // The Cough
                    "A white cinder in the ash means the blue glaze has taken. I still get butterflies.")); // White Cinder
            case WATCH -> new TradeStory(
                "My mother's clock loses a minute every noon. Father says that minute was his lunch with her. He's asked me to mend it.",
                "Leave him the minute.",
                "Make the minute chime.",
                "He brings a second bowl outside at noon. The clock still waits for him.",
                "A tiny bell rings twice before the hand moves. We stop to have a bite with him.",
                "I filed a missing minute once. It was back on my desk by lunchtime.",
                "An hour of his time costs six coppers. A minute of hers is dearer.",
                "The sparrows wait for a gap in the ticking. That's when they drink from the gutter.",
                "Every noon I have a minute to spare. Today I spent it naming a pigeon.",
                List.of(
                    "A hand that long has to balance on a pin the width of a barley grain.", // Minute Hand
                    "At five to dawn my father started the tea. Even now I wake before the bell.", // Five to Dawn
                    "Once we struck thirteen and the whole square took an extra hour for lunch.", // Errant Hour
                    "I made a pendulum small enough to hang from an ear. Never again.", // Little Pendulum
                    "I can tell noon by the way the light falls on the third stair. Useful when the clock stops.")); // Tower of Noon
            case LANTERN -> new TradeStory(
                "I blew a lamp so thin you can see your pulse through the glass. It's meant for the ferry. The clinic wants it too.",
                "Give it to the clinic.",
                "Hang it on the ferry.",
                "A child counted her own heartbeats in the lamp and went straight to sleep.",
                "The ferryman holds it up as he comes in. We can see his fingers shake with the cold.",
                "Someone drew a heart in the margin of the order. That wasn't in my copy.",
                "I'll trade you a little blue chimney for a box of clean river sand.",
                "I take the glass chips out with a slice of yesterday's bread.",
                "In fog I used to count oar strokes until I could see the light.",
                List.of(
                    "The last drop off the pipe always looks like a tear. I make a bead of it for my daughter.", // The Hot Tear
                    "That amber comes from a lick of iron in the sand. Half the visitors ask me where I keep the bees.", // Dipped in Honey
                    "As a child I kept a boat in a bottle. Now I've made a bottle as big as a boat.", // Lantern Hull
                    "I leave this end open so you can see the little curl of smoke when I put the wick out.", // Open Glass
                    "Two suns at sunset and still I need spectacles to thread a wick.")); // Second Sun
            case HELM -> new TradeStory(
                "A recruit wants a proud crest. Her old helmet has a dent where a sling stone missed her eye by a finger. Should I cover it?",
                "Raise a crest over it.",
                "Ring the dent in brass.",
                "The crest lifts off. Inside, her sister painted the shape of the stone.",
                "Now everyone asks about the little brass ring. She tells the recruits how to duck.",
                "I measured that recruit for the watch. She was standing on a folded rag.",
                "Most people buy a crest first and a good chin strap second. I do brisk business in straps.",
                "Horsehair everywhere. Even the mice in my broom cupboard look like officers.",
                "My first helmet slipped round when I ran. I saluted a water butt.",
                List.of(
                    "Try calling through a hollow cheek guard. My cat sounds like a lion in there.", // Hollow Cheek
                    "Watch the recruits salute. The good ones can do it without rattling their own helmets.", // Salute Yard
                    "That old fellow's been looking down on us since my first day with a file.", // Old Defender
                    "I put a notch at the end of every visor for luck. My teacher did it to let the rain out.", // Visor's End
                    "This was a flat street when I came. Three generations of armourers put a hill on it.")); // Helmet Hill
            case KEYS -> new TradeStory(
                "My neighbour forgets which key goes where. She'd like them all to feel different in her pocket. What's easy to find in the dark?",
                "Cut a shape into each bow.",
                "Tie different knots.",
                "She's got a moon for the gate and a fish for the pantry. The smallest key is a star.",
                "A little ladder of knots leads her upstairs. She made the last one herself.",
                "We keep a door here with no wall around it. That's where you sit the locksmith's exam.",
                "I buy old keys by weight. Someone always wants a key to a door long gone.",
                "A good broom can turn up a key. It can't tell you which of our hundred doors it fits.",
                "Half my night rounds used to be waiting for someone to find the right key.",
                List.of(
                    "I walked into the wrong shop looking for work and came out with a trade.", // Wrong Door
                    "I file the teeth in groups of four. Makes a good lock easy to read by touch.", // Four Fingers
                    "We made one key for every house on this road. It opens the shared oven by the well.", // Common Key
                    "Everybody sees the great lock. Nobody sees the little brass one that holds the sign up.", // The Other Lock
                    "I can cut a key with my eyes shut. I keep them open when it's somebody else's door.")); // Shut Eye
            case DIRIGIBLE -> new TradeStory(
                "The little mail ship has room for one more thing. A seat for a passenger or a hold for all the parcels that came back?",
                "Take a passenger.",
                "Carry the lost mail.",
                "An old postwoman rode over the roofs and pointed out six houses that had changed names.",
                "At the first landing a dog picked out a parcel with his master's gloves inside.",
                "My ink ran in the rain and a whole shipload of letters went to the baths.",
                "Shipping by weight is a bad bargain for a bookbinder. Great for my cousin the feather seller.",
                "We found a sock up a drainpipe after the launch. Blue wool, red darn, still warm.",
                "On a clear morning I see the airship's shadow cross the street before the first shift.",
                List.of(
                    "My first ship left while I was still holding the rope on the quay. I'd tied it to my own boot.", // Left Behind
                    "A bag of letters weighs more in the rain. Every pilot learns that lesson on a roof.", // Ballast Court
                    "The first time I went up I could see all the way to the palace. I spent the flight looking at my hands.", // First Ascent
                    "My little brother calls this gondola the attic. It's the only room that gets a breeze.", // The Aerial
                    "We stuff the model with wool from the drapers. The children insist on calling it cloud.")); // Cotton Cloud
            case ENGINE -> new TradeStory(
                "Our boiler keeps enough heat for one more hour after the last run. The wash house and the night shift both want it.",
                "Pipe it to the tubs.",
                "Heat the night shelter.",
                "Now the drivers come off the engine straight into a hot bath, boots and all.",
                "There's a row of damp coats steaming by the shelter wall. You can smell wet dog too.",
                "I have a whole column for things the engine can do while it's asleep.",
                "Don't pay by the sack for wet coal. I once bought three buckets of rain.",
                "The coal dust comes back up through the cracks if you sweep against the grain.",
                "I know which driver is on by the way they blow off steam at the end of a run.",
                List.of(
                    "The first engine we built here travelled six feet and knocked my lunch into a drain.", // Engine House
                    "When the coal comes down the chute I can hear the hollow pieces. Those go to the glass house.", // Coalfall
                    "The red carriage has a rack of tiny drawers. There's still one for the house I grew up in.", // The Mail Train
                    "The red was my idea. I wanted to see the engine coming through a winter morning.")); // Red Boiler
            case ORBIT -> new TradeStory(
                "Two children spotted a new star at the same instant. One wants to name it after a dog, the other after a ship. I've only one line on the chart.",
                "Draw the dog at the helm.",
                "Use a name for each season.",
                "The captain came to see the drawing. The dog came too and ate the corner of the chart.",
                "The dog rises in spring. Come autumn, the ship brings him back.",
                "I found a paw print between two constellations. I traced it before the ink dried.",
                "We sell a little sky folded into eight panels. The eighth is for your own discoveries.",
                "Cloudy nights are best for dusting. The scholars finally go home.",
                "If I lose my way on the alleys I look for the three bright stars on the belt.",
                List.of(
                    "The outer ring takes six people to turn. On a still evening we let the children do it.", // Orbit Court
                    "The deepest blue we use comes from one old pot of ink. I top it up every year.", // Ink of Heaven
                    "I make the stars turn round us so the youngest readers can keep their feet on the ground.", // The Turning Sky
                    "I put the bright harvest star a little low so my mother can see it from her bed.", // Autumn Stars
                    "The starlings sit in order of size on the big ring. Nobody believes me until dusk.")); // Starling Path
            case OWL -> new TradeStory(
                "A reader left a recipe in the margin of a borrowed book. Someone tried it and wrote a better one on the next page. The ink is spreading.",
                "Give them a blank book.",
                "Hold a cooking lesson.",
                "The new book has a waiting list. The next reader promised to add pickles.",
                "The library smelled of onions all afternoon. We had to open every window in the place.",
                "One library card has three different hands on it. The youngest still writes backwards.",
                "I sell little brass owls to hold a book open. They work on sandwich wrappers too.",
                "I found salt in a book on the tides. Seemed fitting until I smelled the soup.",
                "We let the little ones read here after dark. I lift the lamp when they turn a page.",
                List.of(
                    "One eye was still missing when I first saw that owl. For a year it looked like it was winking at me.", // Half a Hoot
                    "We lend an extra book for anyone who reads aloud to a smaller child.", // Owlet Court
                    "The best drawing of our old headmaster is in the margin of a book on beetles.", // Marginalia
                    "My smallest pupil came back years later to fix our roof. Still remembered the ladder song.", // Little Scholar
                    "There's a stool behind this desk for the ninth shelf. I'm the only one allowed to wobble on it.")); // The Ninth Shelf
            case TONIC -> new TradeStory(
                "My rose water keeps the scent of everything in the room when it cools. The last bottle smells of sawdust and tea. My sister says it smells like home.",
                "Save her a bottle.",
                "Take her to the workshop.",
                "She put two drops on a letter. Our father wrote back asking who'd put the kettle on.",
                "She knew where the tea was kept even with all the new cupboards. She made enough for twelve.",
                "There's a drop of rose water on my sleeve. I keep remembering a summer I never had.",
                "I'll give a good price for blue glass. Clear bottles lose their scent by midsummer.",
                "The floor here smells expensive. That's what happens when a crate slips.",
                "I nearly woke the distiller over the smell of smoke. It came from a bottle labelled Winter.",
                List.of(
                    "The palest drops carry the strongest scent. I learnt that with a sleeve full of mint.", // Pale Tincture
                    "Two drops and the colour changes. A third and you have to wash the whole table.", // Two Drops
                    "Hold the bottle up. That fine gold thread in the oil is a twist of peel.", // Gold Thread
                    "We catch the first rain in copper pans. You can hear the whole street fizz.", // Spark Water
                    "At dawn all the glass goes white. I draw smiling faces on it before I open up.")); // Mist and Glass
            case LENS -> new TradeStory(
                "My sharpest lens shows a ship on the horizon. The cook next door wants to use it to read the name on an old ring. Where should it go first?",
                "Look out to sea.",
                "Read the engraving.",
                "We made out the colours of a boat thought lost. The cook has put out extra bowls.",
                "Inside the ring was a tiny address. The cook ran out so fast the oven door stood open.",
                "Each new lens comes with a sheet of tiny letters. I'm down to the last line on a clear day.",
                "A chipped lens makes two moons. I sell them for puppet shows.",
                "I clean the polishing bench by touch. The chips disappear against a pale floor.",
                "My one good eye can see the shoals from here with the big green tube.",
                List.of(
                    "I made this lens to look at the far shore. Mostly I watch for my sister's red sail.", // The Far Shore
                    "Look east when the bell rings. You can see every window turn gold at once.", // Looking East
                    "If the wheel sticks in a frost, warm the brass between your hands. Stay clear of the glass.", // Eye of Winter
                    "A lens can be too clear. The first one I sold came straight back with a thumbprint on it.", // Clear Horizon
                    "The observatory offered me a chair. I asked them for a window instead.")); // Star Chamber
            case QUILL -> new TradeStory(
                "An old sailor wants his lost crew written on a single sail. I have room for their names or the nicknames they used on deck.",
                "Write the names in full.",
                "Give them their nicknames.",
                "People came down with flowers. Three families found a name they'd been searching for.",
                "Someone shouted Little Thunder from the quay. The sailor answered out of habit.",
                "I signed on as an ink grinder. My hands still come clean on only one day a year.",
                "The sailor paid in foreign coins. Each has the same bird facing a different way.",
                "The white scraps stick to wet paving. Last week I swept up the first half of my own name.",
                "You can still read the writing on that sail when the light comes through it backwards.",
                List.of(
                    "The first white feather came off a swan that chased me halfway down the canal.", // White Quill
                    "The trick to a good downstroke is to know exactly where to lift your wrist.", // Downstroke
                    "I mix my blue with a little salt. It leaves a bright edge when the tide is low.", // Written in Blue
                    "That curl at the end of my name is a swan. On a busy day it looks more like a turnip.", // Swan Script
                    "When my hands were too small for a pen, my father let me stamp the parcels with my palm.")); // Ink Palm
            case SUMS -> new TradeStory(
                "The bridge fund came out a copper over. No one's claimed it. An apprentice made the first mistake and I don't want a child blamed for telling the truth.",
                "Frame the spare coin.",
                "Buy a piece of chalk.",
                "It hangs under a little sign that says Count It Again. The child wrote the sign.",
                "We use that chalk to do the sums out here. Anyone passing can check our figures.",
                "There's a drawer here marked Fractions. It holds a cracked cup and half a pencil.",
                "The red beads are debts. I like the sound of them sliding all the way back.",
                "A bead ran right down the gutter. I got it back with a plum stone and a bit of string.",
                "Once we counted people crossing the bridge. One boy crossed seventeen times.",
                List.of(
                    "The tenth bead is wood from the old counting table. You can tell by the sound.", // Tenth Bead
                    "We settle most arguments with this frame. The long ones need a second pot of tea.", // Reckoning House
                    "I round the bread order up. A crust left over always finds someone on the way home.", // Rounding Up
                    "The tiniest column keeps me here the longest. I bought a bigger lamp just for it.", // Last Decimal
                    "Nine on one string and one on the next. My daughter moves the last bead at closing.")); // Nine and One
            case BLOOM -> new TradeStory(
                "The last cutting from the old orchard has taken. I can put it in a warm pot under glass or risk the late frost to give the street a tree.",
                "Plant it by the road.",
                "Keep it under glass.",
                "On cold nights every window sends down a scarf. The sapling looks like a giant woolly bird.",
                "Two more shoots have taken. In spring there'll be enough for both sides of the street.",
                "I keep dates for every bud that opens. The last one opened on my birthday.",
                "I get a penny for every empty pot that comes back. If there's a snail I let it out first.",
                "The green patch by the drain is mine. It grew from all the seeds I missed.",
                "I was supposed to watch for thieves. Instead I spent the night shooing a goat.",
                List.of(
                    "The first bud here opened during a snowstorm. I used my best coat to keep it alive.", // First Bud
                    "That patch of blue remembers the late frost. The white flowers all went in one night.", // Late Frost
                    "I press a petal from every new bloom in a book upstairs. The spine's almost round.", // Petal House
                    "The glass traps the warmth of a whole afternoon. On cold mornings I come early.", // Underglass
                    "See the roots through the bowl? The little silver ones are younger than this month's moon.")); // Water Roots
            case MOON -> new TradeStory(
                "A child is scared of the dark path home. We have one moon lantern and a dozen small mirrors. Where can we put them to light the way?",
                "Hang them in the trees.",
                "Put the mirrors down low.",
                "A breeze makes a flock of bright moons pass over the roofs. The child runs to catch up.",
                "Now even the shallow steps shine. The child brought a friend to show off the moon road.",
                "This is the only desk still taking names when the last coach pulls away.",
                "You want the silvered glass for moonlight. Brass puts a brown edge on it.",
                "Every puddle has a piece of moon in it. I leave the little ones alone.",
                "Once a month I turn off my lamp and check every step by moonlight alone.",
                List.of(
                    "The low moon is mine. The one over the roofs I leave to the astronomers.", // The Lower Moon
                    "I can tell the tide from the reflection of the lamps under the bridge.", // Lantern Tide
                    "We spent a whole evening fishing for a fallen star. Came up with a copper buckle and a cold.", // Star in the Well
                    "A thin moon is good luck for a new watch. There's a little more light every night.", // New Crescent
                    "I spend half my shift explaining that the crescent isn't a handle. People still try to turn it.")); // The Moon Gate
            case SILK -> new TradeStory(
                "A red thread got into the white warp for a wedding veil. I could pull it out, but the bride used to work at this loom. It's from her last spool.",
                "Leave a single red line.",
                "Tie it into a bow.",
                "She followed that line with a finger all the way down the aisle.",
                "The bow went round the handle of her little scissors. She wears them on her belt again.",
                "We had the whole wedding party in here. The groom forgot to sign until the bride whistled.",
                "A good spool rolls straight. Set it on the table before you pay.",
                "I keep the ends for stuffing cushions. Each one has a little of everybody's best clothes inside.",
                "One red thread across a doorway gives away a midnight visitor. Especially a very large cat.",
                List.of(
                    "I can wind a spool in the dark by listening to the wooden teeth skip.", // Winding Court
                    "Everybody ties a red knot on the first day of work. I still wear mine under my cuff.", // Red Knot
                    "My brother pulls one way, I pull the other. Best arrangement we ever made.", // Warp and Weft
                    "This shade took me all winter. The dyer says I should charge by the sunrise.", // Saffron Cloth
                    "Two children got into the silk basket. It took their grandmother an hour to get us all out.", // Tangletown
                    "I patch the elbows first. That's where a good story starts to show.")); // Threadbare
            case CITRON -> new TradeStory(
                "Our oldest citron tree gave us one last fruit. My aunt wants the bitter peel for her jam. My uncle asked me to send the whole thing to his old ship.",
                "Make jam for the voyage.",
                "Send it fresh with a knife.",
                "Twelve glass pots went aboard. My aunt stood on the quay and counted them twice.",
                "Every sailor took a slice. The seeds came back wrapped in a note asking for more trees.",
                "First fruit and last fruit go in the big book. The rest I count in baskets.",
                "Smell the rind by the stalk. A good one smells of hot stone after rain.",
                "I rub the broom handle with citron peel. Keeps the ants out of my sleeves.",
                "I used to climb the orchard fence. Years later they hired me to watch it.",
                List.of(
                    "Mind the fruit on the sill. My neighbour made it from glass and I've already chipped a tooth.", // Glass Citron
                    "I lay the rind out like little suns. The candymaker buys the brightest ones.", // Sun Rind
                    "My twin eats the sweet half first. I save mine for the walk home.", // The Bitter Half
                    "We planted the trees a cart apart so nobody has an excuse to hurry.", // Citrus Walk
                    "I carried our first seed here wrapped in my last clean handkerchief.", // Little Seed
                    "If your boot smells of orange when you get home you'll know which way you came.")); // Peel Street
            case NOODLES -> new TradeStory(
                "The seventh stool in our noodle shop is always empty. It was my brother's. His old friends eat standing up, even in the rain.",
                "Put out a second stool.",
                "Make room on a long bench.",
                "Two friends sat down together. Neither had been willing to be the first.",
                "Now everyone squeezes up and I still reach for a seventh bowl. Someone always takes it.",
                "We used the back of a menu for our first licence. The price of soup has barely changed.",
                "A bowl costs a copper. Bring a story for the cook and you might get an egg.",
                "There's a little trail of sesame seeds from the kitchen to my favourite stool.",
                "I come off watch when the night broth is thick enough to stand a spoon in.",
                List.of(
                    "My daughter tried to make one noodle long enough to reach the next counter. She nearly got there.", // One Long Thread
                    "I only own six good spoons. I take the wooden one when the last guest comes in.", // Soup for Seven
                    "Don't stir the red oil unless you mean it. I keep milk in the back for the brave ones.", // Fire Noodles
                    "My first customers were the musicians. You should hear the breath they can take.", // The Long Slurp
                    "My father put a drop of sea water in every bowl. I keep a salt jar with his boat on it.", // Salt Broth
                    "Wrap your hands round the bowl before you give it back. There's a little heat left for the road.")); // The Warm Bowl
            case TIGER -> new TradeStory(
                "My little tiger mask frightened the child who asked for it. She says tigers should look fierce but feel kind when you turn them round.",
                "Paint a smile inside.",
                "Line it with soft fur.",
                "When she lifts the mask the whole audience smiles back. It's become part of the play.",
                "She's asleep in the cart with the tiger under her cheek. Looks like it's purring.",
                "The first parade permit I ever issued was to a tiger carrying a lunch pail.",
                "I can get you a few real whiskers. A very fat house cat supplies them.",
                "A shaving curls up like a claw if the blade is sharp. I save them for the puppet maker.",
                "A tiger in the street used to mean trouble. Now I check if its tail is tied on.",
                List.of(
                    "I paint one whisker red on every mask. My old teacher can spot my work in a crowd.", // Red Whisker
                    "A kitten slept inside that great head last winter and came out expecting a kingdom.", // Big Cat Yard
                    "The jaw has to close on the beat. My little brother works it with a string from behind.", // Tiger's Jaw
                    "I carved those ears round because my niece said sharp ones looked too cross.", // The Round Ear
                    "That high brow took me a week. The little crease that makes it proud took a minute.", // Proud Brow
                    "We line the mask with striped silk. Even the person under it gets to see the tiger.")); // Striped Silk
            case CARPET -> new TradeStory(
                "The river in this rug runs through our old house. The water changed course after the flood. My grandmother still points to the missing rooms.",
                "Weave the house back in.",
                "Give her a boat.",
                "She sat down on the rug and put the tea tray exactly where the kitchen used to be.",
                "The little boat lifts off the rug. Every morning she moves it to visit someone else.",
                "We spread the big rug out to argue over boundaries. Two streets settled things over tea.",
                "Count the knots on the back. That's where you'll see who took their time.",
                "A stiff broom eats the fringe. I have a little brush just for the riverbank.",
                "The watch put a rug in the guardroom. I take my boots off even when I'm alone.",
                List.of(
                    "On a windy day the corner lifts up and everyone takes a little step closer.", // Rug Flight
                    "Every bend in this river took me a morning. The ferryman says I've missed a sandbar.", // The Woven River
                    "You only see the gold when the pile turns. Walk past it twice.", // Knotted Gold
                    "My aunt lets the ends grow long enough to braid. She visits every spring to do it.", // Wild Fringe
                    "I work the darkest wool in daylight and save the white for evening.", // The Dark Loom
                    "The dye got on my shoes. I walked a red carpet all the way to the gate.")); // Red Carpet
            case FAN -> new TradeStory(
                "The message on my fan can only be read when it's half open. My aunt wants to send it to someone she hasn't spoken to in thirty years. How will they know?",
                "Mark the right fold.",
                "Send a matching fan.",
                "A ribbon caught on the right fold. The reply came back on the same ribbon.",
                "They opened both fans together under the gate. I could hear them laughing from here.",
                "A closed fan laid on the left of this desk means my lunch has arrived.",
                "I trade in old fans. The ones rubbed bare by a thumb were usually someone's favourite.",
                "Give me a broken fan and I can get the dust out from under any counter.",
                "The fan dancers send messages across a crowd. I know the sign for a lost child.",
                List.of(
                    "One extra fold makes room for a letter or a very flat sweet.", // One Fold Over
                    "I measured the peacock's tail against the arch. Neither wanted to stand still.", // Peacock Gate
                    "The little green eye follows you all the way across the square. Try it.", // The Green Eye
                    "I made ninety-nine pleats and let my apprentice close the last one.", // Hundred Pleats
                    "The blue ribbon is a promise to come back for the other half of the pair.")); // Blue Ribbon
            case SWEETS -> new TradeStory(
                "I iced a cake for the youngest clerk's promotion. The name's wrong by one letter. The icing's set hard and the guests are at the door.",
                "Add a little sugar letter.",
                "Let the clerk cut it out.",
                "The spare letter stood taller than the candles. The clerk took it home in a paper box.",
                "The clerk cut a perfect new name into the top. Turns out we hired a sculptor.",
                "My first official act was to declare a cake big enough for everybody. I was wrong.",
                "The burnt edge of a sugar wafer is the best bit. My customers haven't noticed yet.",
                "Dropped sugar sings under the broom. There'll be ants here until the rain.",
                "I escorted a cake through this street once. The icing had its own guard.",
                List.of(
                    "I put a stair up the side of the cake because my youngest asked how the candles got there.", // Icing Hill
                    "When the sugar cools we can hear the steps crackle one after another.", // Caramel Stair
                    "The top belongs to the person whose name is on the cake. We all get to lick the bowl.", // Top Tier
                    "A wet day in this court smells of burnt sugar and warm paper.", // Sugar Court
                    "A good wafer ought to break before the bee on the stamp loses a wing.")); // Honey Wafer
            case HARP -> new TradeStory(
                "The last string on my harp keeps humming when no one's playing. It picks up the wind off the river. The neighbours either love it or can't sleep.",
                "Fit a night damper.",
                "Move it to the landing.",
                "A felt bird settles on the string at sunset. The baker lifts it off before first light.",
                "The boatmen use the note to judge the wind. Up here we sleep until the gulls start.",
                "I write down the songs people hum while they wait. I have enough for a little book.",
                "A string that won't hold a note makes a fine line for hanging pictures.",
                "If I sweep in time they play the tune faster. I've learnt to keep my own beat.",
                "I can tell when the river changes by the low string. So can the horses.",
                List.of(
                    "Eleven strings are enough. My uncle played a whole wedding on three.", // Eleven Strings
                    "I leave the low string a breath loose. That's the one my sister likes to bend.", // One Loose String
                    "At midsummer the wood swells and the bright notes come out warm.", // Summer Chord
                    "Stand by the post when the wind turns. You can feel the tune through your elbow.", // Wind Harp
                    "I bent the neck like the first fern out of the ground. The fiddler asked for a second.", // Fiddlehead
                    "We paid the porters with a song once. They came back for their wages before sunset.")); // Songmarket
            case KEEL -> new TradeStory(
                "The last plank from my father's boat is sound except for a row of little cuts where he measured our height. I'm building my first skiff. Where does it belong?",
                "Make it the seat.",
                "Set it along the rail.",
                "My youngest sat exactly on the mark I reached at seven. Her feet don't touch the deck yet.",
                "Two new marks appeared on the rail this morning. One for a child and one for a dog.",
                "There's a line in the book for a boat's birthplace. I write the street and the number of the door.",
                "Tap the plank with a penny. A dull note means the rot has got in.",
                "A wood curl the length of my arm came off the new hull. My daughter put it on like a bracelet.",
                "I keep a stub of chalk for drawing the tide line on boats pulled up here overnight.",
                List.of(
                    "The first rib in every hull carries a date that nobody will see until the boat is old.", // First Rib
                    "Tap the middle plank. That deep note means there's a lot of air under us.", // Hollow Hull
                    "A wooden pin swells to hold the boards tight. My old teacher kept one in a jar of water.", // Old Trunnel
                    "I can wash my hands three times and still leave a black print on the door.")); // Tar Court
            case MILL -> new TradeStory(
                "The mill catches a wind that used to dry all the washing in this street. The laundress is at the door with a bundle of wet shirts.",
                "Give her the sunny roof.",
                "Stop the sails at noon.",
                "A row of white shirts now tells us when to turn the sails. The laundress gets first pick of the roof.",
                "For one hour every day the street fills with sheets. You can get lost on your own doorstep.",
                "My desk shakes when the wind is right. You can tell a good milling day by my handwriting.",
                "I weigh flour before the sea mist comes in. Otherwise I'd be selling water by the pound.",
                "I can sweep the whole street and still leave white footprints all the way home.",
                "When the mill stops suddenly every dog in the street starts barking.",
                List.of(
                    "That first turn after a calm always takes me by surprise. Even the ropes sigh.", // The Turning Sail
                    "I painted a different bird on each sail. My children can tell how far it's turned.", // Four Sails
                    "When the meal is fine I draw a door in the dust for the smallest mouse.", // Grain House
                    "We tried charging the wind for its share. Still waiting to be paid.")); // Wind Tax
            case WAVE -> new TradeStory(
                "I came up with a pearl wrapped round a button. My diving partner lost a coat down there years ago. We promised to split every find. How do we split this one?",
                "Take turns wearing it.",
                "Buy a coat together.",
                "We set it on a pin. On the days I dive, my partner wears it for luck.",
                "The tailor wanted the button for his window. We got two coats and a spool of good thread.",
                "We record diving partners in pairs. There's a space for the hour they expect to be back.",
                "A round pearl rolls off a moving deck. Give me a crooked one for a sailor's ring.",
                "I sweep the shell grit back towards the sea. The tide brings half of it up again.",
                "I count the floats every time a boat comes in. An extra one means someone's been picked up.",
                List.of(
                    "My first dive lasted just long enough for a white wave to turn me round.", // Great White Wave
                    "Between tides the little rock pools go still and I can see where to swim next.", // Between Tides
                    "The first six were empty. I keep them too, to remember what finding one costs.", // Seventh Shell
                    "My grandfather says the white caps are sheep. On a rough day he stays in to count them.", // Whitecap Court
                    "I've brought up more blue glass than pearls. There's a whole window of it at home.")); // Sea Glass
            case WHALE -> new TradeStory(
                "A calf has started answering the foghorn. Her mother waits outside the breakwater. The ferry's due to leave. We need a quiet channel.",
                "Hold the ferry here.",
                "Lead the ferry out wide.",
                "The calf went straight to her mother. Nobody on the ferry minded being late once they saw that tail.",
                "We watched both fins pass along the sheltered side. The long way round was worth every stroke.",
                "Someone put down two whales as a visiting company. I let the entry stand.",
                "An old sounding bowl will carry a knock clean across the harbour. Here, feel the rim.",
                "You can feel a whale song in the handle of a broom if you press it against the dock.",
                "I walked the length of a whale's shadow once. Forty steps before it went under.",
                List.of(
                    "I saw a spout higher than our mast. Nobody looked up in time, so we built this one.", // The High Spout
                    "A calf's shadow keeps slipping under its mother's. Watch for the extra ripple.", // Calf and Cow
                    "I heard that note first through the floor of a boat. I thought the hull was singing.", // Song Below
                    "The first visitors come with the cold. We leave the deep water at the mouth of the bay quiet.")); // Wintering Ground
            case LOBSTER -> new TradeStory(
                "A big old lobster keeps walking into the same empty trap. It's grown a garden of tiny shells along its back. I think it likes the shelter.",
                "Leave a door in the trap.",
                "Build it a stone roof.",
                "The old thing comes and goes as it pleases. This morning two little crabs followed it in.",
                "Under the new roof there's a heap of shiny pebbles. The lobster seems to be furnishing the place.",
                "Every trap on the quay has a little number. I can tell you who owns the rope by the knots.",
                "Blue claws turn red in the pot. I had to show a whole class once before they'd believe me.",
                "A crab ran off with one of my gloves. I found it two days later full of wet sand.",
                "I watched a lobster climb out of a basket and go all the way down the steps backwards.",
                List.of(
                    "There's a nick in the red claw where I learnt to keep my fingers back.", // Red Claw
                    "When the shell is soft I leave the traps on land. The creatures need a quiet week.", // The Soft Shell
                    "My uncle named this place with his thumb in a bucket of cold water.", // Pinch Point
                    "We roll the baskets down to the water on two old oars. It saves my back.")); // Lobster Roll
            case HELM_WHEEL -> new TradeStory(
                "Our new pilot steers by feel. In thick fog every spoke is the same under a glove. I promised a mark for the one that points home.",
                "Wrap it in ridged cord.",
                "Carve a little gull.",
                "The pilot can find that spoke with one finger. I put the same knot on the cabin door.",
                "The gull's beak points up when the rudder is straight. After a week it's already polished smooth.",
                "A wheel is one piece of cargo until someone takes it apart. I counted twelve spokes in the rain.",
                "A brass wheel looks grand until you put a bare hand on it in winter. Ask me how I know.",
                "I stuff a twist of rag between the spokes to get the salt out. Mind your fingers.",
                "I know this harbour in fog. The chain rattles twice before the wheel starts to turn.",
                List.of(
                    "There's a tiny boat carved in the hub where I put my thumb on a rough day.", // Wheelhouse
                    "One spoke is shorter. You'll always know which way the rudder's pointing.", // One Spoke Short
                    "The gold is only on the handle. Everything below the water has a coat of plain black tar.", // The Gold Rudder
                    "I used to practise knots on my apron strings. I had to sleep in it the first night.")); // Twelve Knots
            case LIGHT -> new TradeStory(
                "The beacon shines straight into the room where my sister puts her baby down. I can't lose a single beam at sea. What can I make before nightfall?",
                "Fit a little landward hood.",
                "Paint a night sky on a blind.",
                "The hood keeps the room dark. A thread of light still reaches the landing so she can see the steps.",
                "The stars on the blind glow once each turn of the beacon. The baby counts three and falls asleep.",
                "I take the lamp log home on wet nights. No one should have to argue with a page of running ink.",
                "I save the short ends of wick for the children. They make little floating lights in walnut shells.",
                "Soot is fine enough to get inside a sealed drawer. I've given up on white cuffs.",
                "On my first night I kept turning to see who was behind me. It was my own shadow going round.",
                List.of(
                    "The smallest light is for the last turn in. It's the one the pilots ask after first.", // The Little Light
                    "The painted bands tell you where you are long before we light the lamp.", // Daymark
                    "A pinch of salt on the glass can throw the beam sideways. I keep a wet cloth close.", // Salt Beacon
                    "The flame stays level in a crosswind. It took me three winters to shape that little hood.")); // The Steady Flame
            case NET -> new TradeStory(
                "The first net I made has a hole big enough for a seal to pass through. A family of ducks has started sleeping in the slack. The crew wants it back by dawn.",
                "Mend it and make a nest.",
                "Trade it for spare twine.",
                "The crew took the net out before sunrise. The ducks took the nest, my scarf and half my breakfast.",
                "We made a smaller net between us. The ducks have a whole corner of the quay to themselves.",
                "I signed for a net before it dried. By the time I found enough space to lay it out it had shrunk.",
                "A torn net is worth more than you think. I sell the little floats to people learning to swim.",
                "I collect the short lengths of line before the gulls do. They get their feet in trouble.",
                "When a crew's overdue I sit with the net makers. They leave a spot by the warmest lamp.",
                List.of(
                    "That name's a warning. I walk the lines twice before the gulls come down.", // Gull Trap
                    "The shoal turns like one piece of silver. I keep trying to catch that shape in twine.", // Silver Shoal
                    "Blue thread shows up best in a bucket of white floats. At sea it's the first colour to go.", // The Blue Mesh
                    "I leave one end loose so I can pull the whole row out if I miss a loop.")); // Loose Knots
        };
    }
}
