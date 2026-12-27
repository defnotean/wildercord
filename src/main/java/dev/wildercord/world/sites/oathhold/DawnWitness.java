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
        "Read what he left by the samples. If you have the page from the abbey, I'll let you have his signed reply.",Daybreak.CONSENT),
    REN(929,1,-268,CARPENTER_MASON,"Ren Aster","Station carpenter","The boat cradle",
        "Try this knot. Go on. Oh, you've used the end I was standing on. Give us a moment.",
        "I owe you the apology I meant to give that little girl. I thought she was making a mess of my boat.",
        "Where did you learn that?",
        "I sewed harness on the west road. The first time I tried to moor a boat I did it like a stirrup. Couldn't get the thing loose. They had to saw off part of the pier.",
        "Why so many coats of varnish?",
        "Those are Miri's people down there. She remembers the pitch of a voice, where a tooth is missing. I sand round every one, even the fellow who ran off with my saw.",
        "The wheel's on the right post as you face the boat. Turn it with a free hand, then step back to see what we saved.",0),
    MIRI(931,1,-272,TOWNSFOLK,"Miri Aster","Chalk artist","Under the thwart",
        "Could you smile for a minute? Wait. A little longer. You have two different cheeks.",
        "Yun sent me some silk. There's room for you if I do the ears first.",
        "Who is that on the slate?",
        "Nim's big brother. He borrowed my pretty chalk and drew a moustache on the wrong side of his hand. He'd lift it up to his face whenever I was scared.",
        "Where did you wake up?",
        "On a coat under the seat. He kept saying his arms were tired, so I drew him a pair of wings. He said he could feel them coming in.",
        "Turn the wheel on the post. Look at my chalk under the boat and then come back. I want to send a message to the kite house.",0),
    YUN(933,1,242,CLOTHIER_TAILOR,"Yun Rei","Painter of silk","The paper loft",
        "Speak again, please. I know people better by their voices. Yours has a little bit of the street in it.",
        "I have the first one pinned up by my bed. The fold goes right through that splendid nose.",
        "Have we met?",
        "I once stood next to my father for half a concert before he cleared his throat. That little cough, there he was. We had such a laugh on the way home.",
        "Why does this kite have a bell?",
        "I can tell my own work from fifty paces. It rings twice when it dips. You could take it round the block with your eyes shut if somebody else did the walking.",
        "A small artist at the north rescue station caught a face we need. Find the red and white bell tower on this side of the harbour.",0),
    NIM(928,17,244,CLOTHIER_TAILOR,"Nim Dyer","Line tender","Roof of the paper loft",
        "Got a minute? Hold my sleeve. Half the city thinks this is a good place for quiet reflection.",
        "He put the same silly face on his hand again. Couldn't breathe for laughing. The boat can wait another day.",
        "Do you ever get seasick?",
        "Badly. My brother once rowed us all the way back to the same step because I kept saying I could see my breakfast.",
        "Why two fish?",
        "When he came home even the sound of water boiling set his hands shaking. We sat up here for a month. He could let a whole line out before he noticed he was steady.",
        "Ask Yun downstairs about the girl with the chalk. One of her pictures belongs up here with us.",0),
    TOB(850,2,190,FISHMONGER_SAILOR,"Tob Dyer","Sailor on leave","Fire Salt",
        "Do you mind if we talk here? I'm trying to see the roof of my brother's house.",
        "A little higher each morning. I can see the sea from the deck.",
        "What happened to your hand?",
        "Face paint. A passenger the size of my boot kept crying, and all I could think to do was draw on a moustache. Laughed her head off. I was so scared I laughed too.",
        "Is this as far as you go?",
        "Yesterday I had my back to that post. Today I can see it behind me. Come and stand on this side for me. I want to look at something the other way for a bit.",
        "Nim up on the roof wants to know what happened. Ask Ren at the rescue station on the north wall if she still has the drawings.",0),
    HEDDA(-412,2,-354,GUILD_RECEPTIONIST,"Hedda Vale","Wheel keeper","The Wheel of Hours",
        "No fee. If you go round again you have to swap sides with somebody. My rule.",
        "I've been to the top six times this week. The roofs have all changed colour.",
        "Why two tickets?",
        "My brother stood on his to reach the window. I've never seen anyone look down so hard. He thought he'd see straight through the roof into his bed.",
        "Do you still ride?",
        "Somebody has to stay down here to mind the crank. When I was little I used to think the operator went home on the last car.",
        "See the dark block at the gate? Put down what you're holding and touch it. Look out over the top. Look for two little dots.",-1),
    ERI(-748,2,-210,GUILD_RECEPTIONIST,"Eri Slate","Glazer","Five Sisters Pottery",
        "Here, close your eyes. Which one has the crack? I can't pick it out either.",
        "Do you know the last thing he said before he left? Don't let the sisters charge for that one. It's my favourite.",
        "Which sister are you?",
        "Sixth. I came along after they put the sign up. My father suggested adding a little chimney to the back, but I quite like it like this. Nobody knows who to blame.",
        "Who taught you that glaze?",
        "A man with a big white beard showed me a bit of blue sky through a keyhole. Said that was the colour he wanted inside his cup. Took me three years.",
        "They wash the blue cups over at the Copper Moth. If one comes back with a cracked handle, see whose name's on it.",-1),
    OMMI(-220,2,-786,GUILD_RECEPTIONIST,"Ommi","Tea boy","The Copper Moth",
        "Quiet, please. There's a man asleep in the corner. Worked three nights in a row.",
        "I got my cup back. Went to give him tea and he made me sit down. Poured me a cup of my own.",
        "What do you put in it?",
        "Hot water. The good stuff goes in first. It's different for everybody. See that great big fellow? Cold milk, two cherries, none of the tea.",
        "Why the moth?",
        "One came to the lamp on my first night. I opened the door to show her out. Coldest night of the year and in walked sixteen people. We stayed open.",
        "Go upstairs if you're after a cup nobody's using. See any with writing on the handle, leave them for me.",-1),
    ARI(-748,2,-738,GUILD_RECEPTIONIST,"Ari Pike","Letter carrier","Pennyweight Post",
        "Watch your ear. She thinks everything shiny comes with a message tied to it.",
        "Do you hear that? That's the bell for the last delivery. It's been years since I got down to zero.",
        "Is she yours?",
        "She's my landlady. She was here first. I pay my rent in sunflower seeds and I get the whole floor below her. It's a lovely arrangement.",
        "Ever lost a letter?",
        "One. I made a little boat out of it before I could read. My mother made me walk along the canal all night knocking on doors to ask who'd written to her.",
        "There was a ring on one of the birds. All I've got to go on is a name and a bit of paper. Know anyone down by the wheel?",-1),
    SOREL(308,2,-354,GUILD_RECEPTIONIST,"Sorel Noon","Keeper of the calendar","The House of Days",
        "I keep meaning to go down to the sea. Then I see a ship going over the hill and I think, that's funny, where have the hills gone?",
        "We had a whole afternoon off. Everyone went outside and lay down in the street.",
        "Are those your slippers?",
        "My master's. I've had them mended so many times all that's left of him is the squeak. When I can't work out a sum I take a little walk and there he is.",
        "When did you start here?",
        "I used to come up with my father's mop. I was the only person on staff small enough to go inside the sun. I wrote my name in there in red chalk.",
        "Go up the broad white stairs. Put your hand on the dark stone under the telescope.",-2),
    TAL(740,2,-402,GUILD_RECEPTIONIST,"Tal Cove","Keeper of the shore","The Deep Shelf",
        "Did you bring a card? That's all right. Spell your name out on my hand. There, you can borrow anything for a fortnight.",
        "I've had to move her. The children keep going to the corner with the adventure books to look for her.",
        "Is that your bookmark?",
        "My brother made it for me. He gave it to me on the morning he left for the army. For two years I took it out every night so he'd have to come back to find my page.",
        "How did you get her up there?",
        "In pieces, on our shoulders. Three thousand people came. Someone ahead started saying the names of the streets as we crossed them. Nobody could speak by the end.",
        "The east and west stairs take turns. At the top there's a little cabinet by the south railing. That's where I keep the drawings.",-2),
    ASTER(260,2,-786,GUILD_RECEPTIONIST,"Aster Rye","Pollinator","Star Lily Glasshouse",
        "Oh! Don't brush it off. There's a little one on your shoulder and she's just got comfortable.",
        "I know what it was she wanted now. Imagine growing up in here and finding out on your very last day there's more sky outside.",
        "How old is she?",
        "Eleven days. Long enough to see her children come out of their shells. I wish I could think of something nice to do for her birthday.",
        "What's in the can?",
        "Seawater, would you believe it? The lily was doing terribly. One day I brought her home in a pail of shrimp. Next morning she'd put a root right through the bottom.",
        "Take the side stairs. Ring the little bell at the north window. The one with a nick in her wing goes first.",-2),
    PERRIN(740,2,-738,GUILD_RECEPTIONIST,"Perrin Finch","Organist","The Tide Organ",
        "Go ahead. Try something. There's no such thing as a wrong note until the audience gets here.",
        "I had to take my watch off and put it down on the floor. I could hear it ticking.",
        "What are you rehearsing?",
        "A dance for a wedding. Come and see us next week. I'll be the chap at the front in the good suit trying to remember the name of the lady he's marrying.",
        "Why take your shoes off?",
        "I went deaf on the left when I was working in the foundry. If I stand right here, I can feel every pipe in the soles of my feet. Even the little one with the dent.",
        "Go down to the white keys. Look towards the gold harp. See the little marks in the floor?",-2),
    VERA(-364,2,270,GUILD_RECEPTIONIST,"Vera Field","Pattern cutter","The Peacock's Tail",
        "Have you come about the wedding? Good. Put your finger here while I make a knot. No, this is how we do it in my family.",
        "I've sewn my name inside both our collars. One of us is going to have a terrible time at the laundry.",
        "Why tie my finger?",
        "To measure for a ring. My mother used to tie blue thread round our fingers to remember the size. Then the two of you pulled and it came off on one hand. That was the one who'd keep the purse.",
        "How did you meet Perrin?",
        "He put his name down for a coat. He came in every afternoon for a fitting. It took five weeks before I spotted the pin he'd been moving so he'd have to come back.",
        "Have a look at the little loom under the peacock. I'm trying to remember the border my mother used to put on a parcel.",-3),
    BALA(-748,2,318,GUILD_RECEPTIONIST,"Bala Gold","Master of weights","The Red Elephant",
        "Come in out of the sun. You're standing in a very expensive bit of shade. We built the whole of that elephant to get it.",
        "A customer with blue thread on their finger. Look at that. Just like old times.",
        "Has she got a name?",
        "Empress. She carried the medicine chests over the pass for thirty years. On her last trip I asked for her weight in silver. We built the market with what they gave us.",
        "What's that in the little tin?",
        "Sand. From my own doorstep back east. If I see somebody start to worry about the distance they've come I tip a little in their boot.",
        "My old scale stands right under her belly. It hasn't weighed a ribbon parcel since Vera was a girl.",-3),
    JUNE(-364,2,750,GUILD_RECEPTIONIST,"June Peel","Wedding baker","Orange Blossom",
        "I like a marriage with a good long engagement. It takes three months to get the peel just the way I like it.",
        "You can tell me if you took that bit of icing. I've been blaming my husband all day.",
        "Why do the swans face in?",
        "So there's a little heart between their necks. When we were first married we had a pair of our own. Every spring we had to go the long way round the pond to get out of the house.",
        "Is your husband a baker too?",
        "He keeps the books. He's been writing off half the loaves I give away as a flour beetle. Singular. One beetle. For twenty years.",
        "We've got a little tasting table right up under the swans. You can see half the city from there.",-3),
    IVO(-844,2,798,GUILD_RECEPTIONIST,"Ivo Hay","Orchard keeper","The Night Orchard",
        "People go for the orange ones. I wait till there's hardly any skin left and you can see your hand through the fruit.",
        "See the little piece of paper with the yellow mark? That's yours. Tied it on myself.",
        "Do you live up there?",
        "Right at the top. When the wind comes up I have to keep a hand on my cup all through breakfast. Down here I've got to put it on a saucer to hear it ring.",
        "Who planted this tree?",
        "Seven families took turns to water it in the year of the fires. They used to sit their children up on a branch out of the smoke. We still lay seven places when there's a wedding.",
        "Come up the red stairs. You'll find the old vows on the first landing, where both sides meet.",-3);

    private static final DawnWitness[] ALL=values();
    // The numeric value is only sent to a client on the same version.
    // Saves use the stable enum names.
    public static @Nullable DawnWitness named(int id){return id>0 && id<=ALL.length?ALL[id-1]:null;}
    public String rig(){return "dawn_"+name().toLowerCase(java.util.Locale.ROOT);}
    public float scale(){
        return switch(this){
            case KIT->.749F;case JO->.941F;case SEN->.887F;case CAL->.977F;
            case NESSA->.852F;case LOU->.918F;case PIP->.893F;case FER->.93F;
            case REN->.977F;case MIRI->.733F;case YUN->.895F;case NIM->.934F;case TOB->.963F;
            case HEDDA->.89F;case ERI->.929F;case OMMI->.86F;case ARI->.974F;
            case SOREL->.889F;case TAL->.971F;case ASTER->.851F;case PERRIN->1.023F;
            case VERA->.921F;case BALA->.986F;case JUNE->.869F;case IVO->.937F;
        };
    }
    public float seconds(){
        return switch(this){
            case KIT->4.781F;case JO->6.217F;case SEN->5.562F;case CAL->6.843F;
            case NESSA->5.298F;case LOU->6.114F;case PIP,FER->4.03F;
            case REN->6.342F;case MIRI->4.525F;case YUN->7.145F;case NIM->5.836F;case TOB->6.173F;
            case HEDDA->5.947F;case ERI->6.341F;case OMMI->5.287F;case ARI->7.188F;
            case SOREL->7.332F;case TAL->5.671F;case ASTER->6.837F;case PERRIN->5.214F;
            case VERA->6.732F;case BALA->7.167F;case JUNE->5.437F;case IVO->6.912F;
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
