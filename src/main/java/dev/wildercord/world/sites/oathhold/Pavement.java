package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static java.lang.Math.floorMod;

/** Two details from the same life. One shared on an introduction, one
 * volunteered on a return visit. Some people work here, others queue. */
final class Pavement {
    private Pavement(){}
    private static String[] pair(String first,String last){return new String[]{first,last};}
    private static String[] young(Archetype a){
        return switch(a){
            case BLACKSMITH -> pair("I was hired to sweep. First time I lifted the hammer I missed the iron entirely.",
                "That's my dent in the edge of the anvil. Nobody may grind it out. I have seniority now.");
            case ALCHEMIST_HERBALIST -> pair("Rub your thumb on that leaf. Smell the lemon? That came all the way from the south in a buttonhole.",
                "We used it to keep the flies off a sleeping mule. He'd walk three miles to find me after that.");
            case BAKER_COOK -> pair("I give the first heel to whoever gets here before the Watch. Keeps the loaves honest.",
                "You'd be surprised how fast the Watch can run when there's butter.");
            case CLOTHIER_TAILOR -> pair("My left cuff is twice as long inside. My little brother could never reach my hand.",
                "He has two boys of his own now. I put extra cloth in both his cuffs.");
            case FISHMONGER_SAILOR -> pair("See the rings on a scale? I used to count the summers on every fish I sold.",
                "I promised I'd let one go if it was older than me. I had a very lean childhood.");
            case SCHOLAR_SCRIBE -> pair("I'm learning the pilots' marks. A fish pointing up a drainpipe means a room to let.",
                "The room was lovely, if you don't mind sharing with the pipistrelle bats.");
            case JEWELER_BANKER -> pair("The stones I like best are the ones people take home again. Too dear to sell.",
                "Someone brought in a pebble polished smooth by three generations of pockets. I made it a little bag.");
            case CARPENTER_MASON -> pair("I can still point out the first paving stone I laid. Walked round it for a year.",
                "A dog left a paw print in the bedding. My master let me trace it in the stone.");
            case CITY_WATCHMAN -> pair("I learnt the names of every street by walking backwards on duty.",
                "First week on watch, I walked straight into the east moat. Kept my lamp dry. That's in the report.");
            case STREET_SWEEPER -> pair("I sort the lost buttons by colour. You can tell when a ship's come in.",
                "All that blue in my pocket came off one coat. I'll find its owner when it rains.");
            case NOBLE_PATRON -> pair("The street thinks I come for the shopping. Actually I'm waiting for the puppets.",
                "They put a crown on a kitchen spoon last week. I laughed till my collar came undone.");
            case PRIEST_CLERIC -> pair("I came to the abbey to ring bells. Someone had to teach me to listen for them first.",
                "The smallest one goes on humming a good minute after the rest. You feel it in your teeth.");
            default -> pair("I had a room with one window over the cooper's yard. Never needed a clock.",
                "I miss the little gap at noon when he put his hammer down to peel an egg.");
        };
    }
    private static String[] late(Archetype a){
        return switch(a){
            case BLACKSMITH -> pair("I can hear a crack in an axe before I see it. Takes years to learn and a second to lose a thumb.",
                "I teach with a set of bent nails. Put them on the table and listen. Each one has a note.");
            case ALCHEMIST_HERBALIST -> pair("Too much mint on your sleeve tells everyone you've been working nights.",
                "We make a paste for the pilots. They rub it on their wrists to stay awake on the way home.");
            case BAKER_COOK -> pair("I keep a sack of salt in my bedroom. It was the only dry room when the river came in.",
                "When we're nearly through a sack I sleep badly. I tried putting a pillow there instead. Didn't take.");
            case CLOTHIER_TAILOR -> pair("I spend an hour every evening unpicking somebody else's stitches.",
                "There's a silk wedding dress under the lining of my coat. Three more evenings and it'll be free.");
            case FISHMONGER_SAILOR -> pair("When we put to sea I always bring an onion. Only thing that smells like home after a fortnight.",
                "On our last voyage I found a green shoot. We planted it in the master's hat.");
            case SCHOLAR_SCRIBE -> pair("My first copy was a proper disaster. Seventeen pages of court minutes in green, all upside down.",
                "The judge used to read over my shoulder. It seemed a kindness at the time.");
            case JEWELER_BANKER -> pair("There's a loose emerald in the floorboards of my first room. I know because I put it there.",
                "We hid a second one when our daughter moved in. She could buy her passage home any time she wished.");
            case CARPENTER_MASON -> pair("No two doors in this ward groan alike. I've hung quite a few of them.",
                "Best one is by my kitchen. Three notes like a pigeon coming home. I keep the oil away from it.");
            case CITY_WATCHMAN -> pair("I was on bridge duty the night the water came up. Gave my cloak to the woman in the toll booth.",
                "She still sends it back every winter, washed and mended. I take it to her on the first wet night.");
            case STREET_SWEEPER -> pair("There's a little tree growing under the iron grate. I have to work around it.",
                "Six leaves now. I took a cutting up to the peach house. They've named it for the drain.");
            case NOBLE_PATRON -> pair("My family built a balcony to see over the rooftops. I like the view better from the queue.",
                "From up there you never see the flowers on the underside of a lady's hat.");
            case PRIEST_CLERIC -> pair("I was the one making up the spare beds at the abbey on the night of the flood.",
                "One of my guests left a little wooden duck behind. Still on my windowsill, watching the weather.");
            default -> pair("We used to catch moths under that lamp on our way in from supper.",
                "We thought they were slips of paper blown out of the post room. I used to look for my name.");
        };
    }
    private static final String[] HABIT={
        "I'm early. I wait at this window when I have time to spare.",
        "Stand on this side of me. I hear better on the left.",
        "You caught me counting roof birds. Lost my place at nine.",
        "There you are. Thought I heard a step behind me.",
        "Hide me a moment. I owe the sweeper a turn at the broom.",
        "Half an hour to myself. I hardly know what to do with it.",
        "I thought you were the baker. I'd know those shoes anywhere.",
        "Have we met? I'm hopeless with faces until the second time."
    };
    private static final String[] WANT={
        "I want to hear the abbey bells from the sea.",
        "I'm saving for a room with a pear tree.",
        "One day I'll walk all the way round the outer walls.",
        "Tomorrow I'm taking the ferry just to ride back.",
        "I'd love to see the knights practise before breakfast.",
        "When I get an afternoon off I'm going up to the glasshouse.",
        "If I could pick a job I'd feed the roof birds.",
        "I'd travel with the players if they'd have me."
    };
    private static int seed(OathholdCitizen m){
        var r=m.errand();
        return OathholdOrigin.hash(r.x(),m.style()+901,r.z());
    }
    static String hello(OathholdCitizen m){return HABIT[floorMod(seed(m),HABIT.length)];}
    static String past(OathholdCitizen m,boolean twice){
        int n=seed(m);
        var a=m.archetype();
        String[] story=(n&8)==0?young(a):late(a);
        return story[twice?1:0]+(twice?" "+WANT[floorMod(n/16,WANT.length)]:"");
    }
}
