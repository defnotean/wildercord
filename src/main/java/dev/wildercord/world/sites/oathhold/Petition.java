package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The sovereign has paid for one grant for each road. The two speakers
 * disagree over its use. Both sides can take the sealed cloth back to
 * either school on their road. Saved positions follow the old road seal. */
public enum Petition {
    KILN(GlassRoad.KILN,"The spare apron",-1,-63,
        "Let me tell you how we learned to use our hands again.",
        new Claim("Lea Hearth","oven mason",CARPENTER_MASON,"Heat the bakehouse",
            "My twin broke his thumb at the anvil. He's been eating alone since. Says the other pupils talk with their hands.",
            "Give the waste heat to the ovens. He could bake on his good hand. Everyone would have to come and talk to him to get breakfast.",
            "He made a bun with a thumbprint in it. Every single pupil brought theirs back for him to sign.",
            "Did you see me at the anvil? I left flour on the grip. He says he'll never polish it off."),
        new Claim("Venn Hearth","die cutter",BLACKSMITH,"Make a left grip",
            "Lea's brother puts the hammer on his left now and then, when he thinks the shutters are closed. I'm his brother too. I've been watching.",
            "Let me cut a pair of grips. I'll learn to strike left alongside him. I'd rather he saw how many times I miss.",
            "He was six blows ahead of me at the bell. He stood behind my shoulder and moved my elbow a little.",
            "I made the bread stamp for my brother. That's my thumb in there too.")),
    PASS(GlassRoad.PASS,"Snow on the line",1,-63,
        "On the coldest day of the year, we will go and find the last person over that pass.",
        new Claim("Sive Rope","pass keeper",CLOTHIER_TAILOR,"Stock the high hut",
            "One morning we found half a mitten on the high wire. There was a name knitted into the cuff. My name. I lost it when I was eight.",
            "Fill the refuge with soup and spare mittens. The guide who lent me his own that morning still walks the pass every day.",
            "The old guide ate both helpings and left a pair of mittens above the door. I know that stitch.",
            "I can hear the drill from my hut. Three thumps. Then someone always starts dancing."),
        new Claim("Aris Bell","weather listener",SCHOLAR_SCRIBE,"Teach the wire call",
            "Sometimes you hear the bells long after the towers have vanished into cloud. I found Sive that way. She'd been kicking the rope for hours.",
            "We can teach a rescue call in three kicks. Every pupil learns it with their eyes shut, then walks the line and listens.",
            "First snow yesterday. A whole class came running for a goat tangled in the wire. Even the goat knows the call.",
            "I walked the pass yesterday. There was a second pair drying by the fire, exactly my size.")),
    QUARRY(GlassRoad.QUARRY,"The small door",-1,-75,
        "A hatch opens both ways. We can send something back with you.",
        new Claim("Dara Kiln","quarry cook",BAKER_COOK,"Open the little kitchen",
            "Father had a hatch put in the stone at the height of my chin. I used to pass his lunch through. I'm taller than the door now.",
            "All the children on this shift bring their parents lunch. A kitchen beside the hatch could send something back for the walk home.",
            "We stood on either side at noon and passed each other a bowl. Both pumpkin. Both too much pepper.",
            "Kei gave me the spare key. It looks exactly like a soup spoon."),
        new Claim("Kei Latch","hinge maker",BLACKSMITH,"Hang a second door",
            "The little door saved eleven lives when the river came through the quarry. My mother knocked the hinges out with a spoon.",
            "I can hang another with a quick release. Show the pupils how to pull it under a load. One day they'll be the ones down there.",
            "They had the door down before I finished shouting. I found a little silver spoon tied to the catch.",
            "Someone fixed the hatch so it opens both ways. I wonder who that could have been.")),
    FALLS(GlassRoad.FALLS,"The dry boat",1,-75,
        "The space under the falls is ours to use. I'll take the first turn.",
        new Claim("Eda Tern","ice seller",FISHMONGER_SAILOR,"Turn it into an icebox",
            "There's a boat under the falls with a tree through the keel. My daughter learnt to swim in it. We filled it up from the inside.",
            "Pack the hull with winter ice and fish. The school can eat well through the hottest weeks. Everyone remembers where we kept the boat.",
            "A root has worked its way up through the ice. The little leaves taste of mint and cold water.",
            "I used to sit on the bank and worry about her. Did you hear she let me steer?"),
        new Claim("Luo Rush","boat drill tutor",CARPENTER_MASON,"Put the crew back in",
            "Mother says I learnt to swim in a boat. We also learnt what to do when it turned over. I was very good at turning it over.",
            "I'll hang a sling from the tree. Teach a class to turn a hull upright with their own weight. We can start on dry land.",
            "The first time it rolled I heard Mother laughing from the bank. For the second she insisted on getting in.",
            "I asked for a fish on my way to practice. There was a block of ice with my name in it.")),
    ROOTS(GlassRoad.ROOTS,"Cuttings for the ward",-1,-99,
        "Our first duty in the ward is to learn everyone's name. I can start with the people at those windows.",
        new Claim("Mina Vale","ward gardener",ALCHEMIST_HERBALIST,"Plant the ward boxes",
            "After the flood, the patients in our ward looked out at wet bricks for a whole season. Someone painted a leaf on one. Then another.",
            "Send us cuttings. The pupils can show us what grows in a window box. We'll put the first harvest in their broth.",
            "Our onions are up. Bed three wants royalties on the grounds that she painted the very first leaf.",
            "I brought the apprentice some labels. She left me a little jar of pepper as a thank you. I think it's pepper."),
        new Claim("Oun Moss","field apothecary",ALCHEMIST_HERBALIST,"Run a scent lesson",
            "See these two roots? They'll make you cry for very different reasons. We lost every label in the rain. I had to smell a hundred jars.",
            "I'll teach the class to tell them apart in a dark room. They can bring what they know back to the ward. I could use another nose.",
            "Your class picked out my mistake on the second jar. My apprentice has written me a label. It says 'tired'.",
            "The woman at the third window has grown a herb I thought we'd lost. I asked her for a cutting.")),
    DIAL(GlassRoad.DIAL,"An hour to spare",1,-99,
        "I'll speak to the night watch. It's been a long time since we did anything together in daylight.",
        new Claim("Ned Noon","sand carter",STREET_SWEEPER,"Feed the early shift",
            "The sweepers come off shift just as breakfast ends. By the time we get there the porridge can stand up on its own.",
            "Open the hall one hour earlier. I'll pull the first cart round myself and bring in enough grain to cover it.",
            "They've given me a key. The first person in every morning is the pupil who swore he never woke before noon.",
            "Bela made me show her how to turn a cart one-handed. It's part of the new drill now."),
        new Claim("Bela Teeth","clock winder",JEWELER_BANKER,"Change the drill bell",
            "My dad could sleep through a clock falling down the stairs. He did once. We still find teeth between the boards.",
            "Give the dawn bell a second strike after breakfast. I can run a second drill so even the night watch can find a partner.",
            "Dad came to the new drill. He counted all the way to eight before he asked whether there'd be time for a nap.",
            "Dad came by with breakfast. I caught him winding the clock back to give me a few more minutes.")),
    SKY(GlassRoad.SKY,"Light for one night",-1,-107,
        "Someone on that hill was looking for a sign from home. I want them to know we're here.",
        new Claim("Zia Tor","lamplighter",PRIEST_CLERIC,"Set a table on the roof",
            "My sister went out with the last boat in the flood. For a month I lit a lamp on the roof at supper. She says she could see it from the hills.",
            "I'd like to keep an open table under that lamp. The pupils can take turns bringing the meal up and sit with anyone still waiting.",
            "Six people came to supper. We sat so late that when I fetched the last dish, the sun was up.",
            "My sister sent me a message with a lamp. I've kept the shutter she used. There are letters burnt into it."),
        new Claim("Ora Tor","hill runner",TOWNSFOLK,"Teach a light signal",
            "From the hills every window on our street looked like our kitchen. I waved my shirt at the whole city until the light went out.",
            "Give me a morning on the terrace. One lamp, two shutters. I'll show the pupils how to spell their names across the valley.",
            "Zia answered from her roof. It took her the best part of an hour to tell me to put a coat on.",
            "It turns out I can see the table from the ridge. I sent a message. Someone set a place for me.")),
    CHOIR(GlassRoad.CHOIR,"What the well heard",1,-107,
        "We can take the long way home through the cellars. I want to know who lives down there.",
        new Claim("Holl Finch","pump keeper",FISHMONGER_SAILOR,"Bring up the water",
            "Listen to the dry well and you can hear soup being made three streets away. There's a little run of water down there joining the cellars.",
            "A pump would give the underground school clean water. They can send a pot back along the tunnel and settle what kind of soup it is.",
            "Leeks. All those years we thought it was peas. Nobody was as surprised as the woman who grows the peas.",
            "I knew Pol before the flood. He used to sing under my kitchen window. I thought I'd lost him."),
        new Claim("Pip Lark","call teacher",SCHOLAR_SCRIBE,"Call down the tunnel",
            "Once in a while there's an extra voice in the well. The last time I sang, someone underneath me got the high part and I had to take the low.",
            "Send a class down there to practise passing messages through the rock. I'll sing from this end and see who answers.",
            "One by one the voices came up through the stone. The high one belongs to an eighty-year-old miner called Pol.",
            "I sang down the well last night. For once in my life I could hear every word coming back to me."));

    public record Claim(String name,String trade,Archetype role,String request,String first,String purpose,String outcome,String alternative){}
    public static final List<Petition> ALL=List.of(values());
    public final GlassRoad road;
    public final String title,reply;
    public final int side,z;
    public final Claim kitchen,lesson;
    Petition(GlassRoad road,String title,int side,int z,String reply,Claim kitchen,Claim lesson){
        this.road=road;
        this.title=title;
        this.reply=reply;
        this.side=side;
        this.z=z;
        this.kitchen=kitchen;
        this.lesson=lesson;
    }
    public static Petition forSchool(String school){
        var r=GlassRoad.school(school);
        for(var p:ALL)if(p.road==r)return p;
        return null;
    }
    public boolean outside(){return z> -86;}
    public Claim claim(boolean drill){return drill?lesson:kitchen;}
    public int number(boolean drill){return road.slot*2+(drill?2:1);}
}
