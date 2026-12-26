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
        "Read the marks Sen found, then lay the three stamps down in that order. You can read them again at my desk.",Daybreak.PROOF),
    NESSA(0,8,670,TOWNSFOLK,"Nessa Plover","Keeper of the bells","The Exchange balcony",
        "I wish they'd stop putting me on this box. It's all right if I look over your shoulder. Tell me what's for dinner.",
        "Do you know what the first sound was after they read my name? My brother sneezed. I knew exactly where he was.",
        "Why did you ring so early?",
        "I stood on the roof to show Kit the way home. When I saw the second sun I thought he could see it too. Then I saw a light where the street was supposed to be. I pulled the rope until they came.",
        "Will you still ring tomorrow?",
        "I've told them I'll do it if they give me the key to the door at the bottom. I'd like to come down when I've finished.",
        "Please find out what happened to the seventh boat. Start at the east signal house and take anything you find to Sen at the abbey.",Daybreak.PAID),
    PIP(-2,1,685,TOWNSFOLK,"Pip Venn","Dancer in red","The double step",
        "We do the old ferry dance. Auntie was the first person in our house to do both parts. She's got the chair at the end there.",
        "Nessa joined us for the turn, boots and all. You should have seen the look she gave me when she let go.",
        "How do you remember the steps?",
        "I count stitches round the hem of his coat. Three to each little gold button. One day he'll wear another one and then I'm sunk.",
        "Who taught you the turn?",
        "Fer did. He moved the table in the kitchen for me and scratched the floor. I came back the next day to find he'd made a line for the other foot too.",
        "Go up the steps by the bread stall. The girl they're making such a fuss about is at the top.",Daybreak.PAID),
    FER(2,1,685,TOWNSFOLK,"Fer Latch","Dancer in blue","The double step",
        "I've had that heel mended three times. You can tell where she lands by the little dent.",
        "It's funny what you remember. I'll remember how everyone held their plates still.",
        "You're looking at the balcony.",
        "They've been asking for witnesses. I was on the roof of the laundry, tying a flour sack to a stick. They got me down in my nightshirt. I didn't know what you wore to give evidence.",
        "Where did the dance come from?",
        "The rope ferry. Two men on the towpath would have to let go one at a time to pass a tree. If you hold on too long you get a mouthful of bark.",
        "See the brass sun? The bell girl is waiting there. Go up either set of steps.",Daybreak.PAID),
    LOU(-88,1,584,CLOTHIER_TAILOR,"Lou Marden","Ladies' maid","The silk house",
        "People come here for wedding dresses. The room smells of violets. Someone always cries before ten. This morning it was me.",
        "He tried on the coat again. The sleeves have shrunk up to here. I can't get rid of it now, can I?",
        "Is that Len's coat?",
        "His mother did the lining. I did the green letters to match her eyes. He asked if I'd put my name next to his, to save him having to tell me how he felt.",
        "Why keep the list?",
        "Len heard them read his own name before he got back to the lamp. For a moment he was quite certain he was dead. Then he was furious. He took the page away.",
        "Read what he left by the samples. If you have the page from the abbey, I'll let you have his signed reply.",Daybreak.CONSENT);

    private static final DawnWitness[] ALL=values();
    // The numeric value is only sent to a client on the same version.
    // Saves use the stable enum names.
    public static @Nullable DawnWitness named(int id){return id>0 && id<=ALL.length?ALL[id-1]:null;}
    public String rig(){return "dawn_"+name().toLowerCase(java.util.Locale.ROOT);}
    public float scale(){
        return switch(this){
            case KIT->.749F;case JO->.941F;case SEN->.887F;case CAL->.977F;
            case NESSA->.852F;case LOU->.918F;case PIP->.893F;case FER->.93F;
        };
    }
    public float seconds(){
        return switch(this){
            case KIT->4.781F;case JO->6.217F;case SEN->5.562F;case CAL->6.843F;
            case NESSA->5.298F;case LOU->6.114F;case PIP,FER->4.03F;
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
