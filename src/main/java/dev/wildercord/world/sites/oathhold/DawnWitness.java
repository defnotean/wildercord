package dev.wildercord.world.sites.oathhold;

import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** Home addresses are local to the city. Travellers can find each
 * witness again even when a new city sits in another quadrant. */
public enum DawnWitness {
    KIT(772,2,3,TOWNSFOLK,"Kit Plover","East Light","The signal house",
        "Stand on a barrel and you can see both ships. Stick your chin out a bit. Can you see the stripes?",
        "You can send it now. One day I'm going to be across the water and see you call from here.",
        "Who taught you the signal?",
        "My sister. She'd stand on the roof of our house and lift her arms. On the night of the flood I could see her doing it in the dark. You know she never learnt to swim?",
        "What about the first key?",
        "I left it in the lock on the other side. With the door wide open, you couldn't see it. A grown man got in terrible trouble for stealing a key that never left the door.",
        "Stand on the high part of the bridge. Wait till both arms are down. Then copy four lifts on the three stone keys next to my book.",Daybreak.CALL),
    JO(915,2,3,FISHMONGER_SAILOR,"Blue Jo","Skipper of Lark","Paper Boats",
        "Mind if I fold while we talk? I have to make a whole new fleet every time Rusk sneezes.",
        "Look at him. Quiet as a lamb now he knows all seven made it back.",
        "Why do they call you Blue?",
        "I had ink up to here when I pressed my thumb on the names. It ran clear down my arm into the water. There was so much, the boys joked I'd dyed the river.",
        "May I pat him?",
        "Offer him the back of your hand by the stone paw. If you get his blanket, take it to Sen. I walked it over there once. He walked it right back.",
        "The little boat in the middle is ours. Give her a light when you hear the answer from the signal house.",Daybreak.WAKE),
    SEN(89,1,-577,ALCHEMIST_HERBALIST,"Sen Bellis","Infirmarian","The winter garden",
        "Hold that end for me. The sheets go pink in the wash if you let a single red thread loose.",
        "We laid the blanket across the bed this morning. The girl said it felt smaller than she remembered.",
        "I heard about the seventh bed.",
        "The bell girl waited in it for her brother. When we put them to bed they reached across the gap and held hands. I had to climb over them both to get to the window.",
        "Whose blanket is this?",
        "The child in the peach house. She spent the winter thinking she'd caused the flood. She'd been told over and over to turn the tap off in the kitchen there.",
        "One block of white wool on the gold sewing basket. There's a spare fleece in the linen yard if you forgot yours. Bring the scrap from Rusk first.",Daybreak.MEND),
    CAL(-89,1,-584,SCHOLAR_SCRIBE,"Brother Cal","Registrar","The drying press",
        "You may look. Keep your elbows off the paper. It tears at a touch. I know because I did it.",
        "The words came through on the back of the register. I could have read it for myself, if only I'd turned the page.",
        "Why did you charge a child?",
        "I counted the six hours between the bells and sunrise, then I put that against her name. I was so pleased with the neatness of it. A whole column with no crossings out.",
        "Did you ever say sorry?",
        "Oh yes. I wrote three times. When I asked why she didn't reply, she told me the envelopes carried the court seal. She'd been afraid to open them.",
        "Read the marks Sen found, then lay the three stamps down in that order. You can read them again at my desk.",Daybreak.PROOF);

    private static final DawnWitness[] ALL=values();
    // The numeric value is only sent to a client on the same version.
    // Saves use the stable enum names.
    public static @Nullable DawnWitness named(int id){return id>0 && id<=ALL.length?ALL[id-1]:null;}
    public String rig(){return "dawn_"+name().toLowerCase(java.util.Locale.ROOT);}
    public float scale(){
        return switch(this){
            case KIT->.749F;case JO->.941F;case SEN->.887F;case CAL->.977F;
        };
    }
    public float seconds(){
        return switch(this){
            case KIT->4.781F;case JO->6.217F;case SEN->5.562F;case CAL->6.843F;
        };
    }
    final int x,y,z;
    final Archetype role;
    final String name,title,house,greeting,later,ask1,tale1,ask2,tale2,help;
    final int done;
    DawnWitness(int x,int y,int z,Archetype role,String name,String title,String house,String greeting,
            String later,String ask1,String tale1,String ask2,String tale2,String help,int done){
        this.x=x;this.y=y;this.z=z;this.role=role;
        this.name=name;this.title=title;this.house=house;this.greeting=greeting;this.later=later;
        this.ask1=ask1;this.tale1=tale1;this.ask2=ask2;this.tale2=tale2;this.help=help;this.done=done;
    }
    static @Nullable DawnWitness at(int x,int y,int z,Archetype role){
        for(var who:ALL)if(who.x==x && who.y==y && who.z==z && who.role==role)return who;
        return null;
    }
    static @Nullable DawnWitness restore(String name,Archetype role){
        for(var who:ALL)if(who.name().equals(name) && who.role==role)return who;
        return null;
    }
}
