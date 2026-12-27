package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static net.minecraft.core.Direction.SOUTH;

/** A day's outing in each neighbourhood. Only the selected commons
 * get a new plan. The four people who work there keep their posts. */
public enum FairDay {
    WHEEL(-408,-360,"The Wheel of Hours","Two tickets","Hedda Vale",
        "On the day the gates closed, my brother and I were up at the very top. From there we could see our mother coming over the fields.",
        "The operator left us up there the whole night. Gave us his coat. I don't think I could have kept turning that crank with two children crying at me.",
        "If he's about today, give him these two tickets. I think someone ought to let him see the view. Put down what you're holding and touch the iron hub at the gate."),
    KILNS(-744,-216,"Five Sisters Pottery","The cracked set","Eri Slate",
        "Tap a cup with a nail. My sisters can pick out a fault before you put it down on the counter.",
        "I could never hear it. Every cup I make comes out a little different. That's how the tea house in the north knows who to pay.",
        "There's a kettle on the roof. You can't miss it. If you see a cup with a cracked handle tell the boy who washes up to save it for me."),
    KETTLE(-216,-792,"The Copper Moth","No saucers after six","Ommi",
        "They come off the night shift and go to sleep with their hands round the cups. You'd be surprised how many saucers we broke putting a blanket round somebody.",
        "I chalk a name on each handle so the watch can find the right person to wake for the next shift. The best handles come from Five Sisters.",
        "Once a month we bring a whole basket of cracked cups over to the pigeon house. They're just the right size for a small bird to have a bath."),
    ROOKERY(-744,-744,"Pennyweight Post","In lieu of postage","Ari Pike",
        "Bring a basket of blue cups up from the Copper Moth. You'll get your letter sent free. Thirty-six birds and every single one wants the blue one.",
        "I found a ring around one little foot, treble wrapped in an old ticket from the wheel. It said HEDDA, WE GOT IN. No address.",
        "If you're going down to the wheel tomorrow I'd be much obliged if you could ask for me. It would be nice to put this one to bed."),
    ORRERY(312,-360,"The House of Days","The night the sun moved","Sorel Noon",
        "The night the flood broke through the lower streets the sun ran backwards. I was twelve. I went running to tell the master of the orrery.",
        "He was under the dial in his slippers, with his ear to the floor. He told me to trace the shape of the sound for him.",
        "I drew a white line through a black sea full of stars. He put my drawing in the book they keep at the top of the library."),
    STACKS(744,-408,"The Deep Shelf","The book of the shore","Tal Cove",
        "I have a book which remembers the creatures that once lived here. This one had a heart as big as the desk where I read, and a tongue as heavy as a cart.",
        "When the water rose she swam all the way to the inner wall. The children on the roofs walked across her back to safety.",
        "She never got back to the sea. Every spring, when the lily goes to seed, I hear her turn in her sleep."),
    LILY(264,-792,"Star Lily Glasshouse","Leave one window open","Aster Rye",
        "I asked for a greenhouse to grow a flower that fits on a button. They gave me a room the size of a cathedral. It took just two summers to fill it.",
        "If you have a minute, count the butterflies on the way up. When I ring the watering bell, one of them gets lost. It flies in circles around the north window.",
        "Someone at the organ played four notes one morning. Every wing in the place turned to face the sea."),
    ORGAN(744,-744,"The Tide Organ","A note in the floor","Perrin Finch",
        "Don't worry if your boots are wet. You play this instrument with your feet. Step on one of the white keys and see which pipe opens.",
        "I thought there was a fault under the stage. Every time I played I could hear a great animal drawing breath under my feet.",
        "A little girl sat down beside me once. Let her finish, she said. The next breath took up the whole sky."),
    LOOM(-360,264,"The Peacock's Tail","A length of blue","Vera Field",
        "Perrin has invited thirty-seven people. I've invited one. He asked if I wanted to borrow a few of his.",
        "My mother sold ribbons in seven streets. We lived upstairs in the cart. I can tell you exactly how many pennies it cost to keep the rain off in each one.",
        "We tied all our parcels in dark blue. There's a roll of it here somewhere. Nobody uses that colour any more."),
    SPICE(-744,312,"The Red Elephant","How to weigh a guest","Bala Gold",
        "At the end of the season a woman used to turn up here with her little girl. While we unloaded the cart we'd put the girl in the pan with the oranges.",
        "Every year a few more oranges on the other side. The last year it took all the oranges I had, plus a tin of tea and the biggest dog in the yard.",
        "We set the scale for her every spring. There's a young man coming with the new fruit who says he's going to bring her back."),
    CAKE(-360,744,"Orange Blossom","Swans for two","June Peel",
        "Start with a pear. Peel away the face and the curve of the neck in one long cut. You want the two beaks just touching.",
        "It's what my aunt made on our wedding day, out of the good side of a very bad pear. There wasn't a spoonful of sugar left in the whole street.",
        "You can do it with a potato if you haven't a pear. But do it in the morning and keep it in cold water right up until the kiss."),
    ORCHARD(-840,792,"The Night Orchard","A guest at every light","Ivo Hay",
        "The fruit keeps its colour long after the last leaves go. On a still night you can see each one twice in the water below the city.",
        "We used to write our wishes on paper and tie them to the stalks. Children's names mostly. A good crop. Somebody home safe.",
        "Tie the knot loosely. If the wind can't take it, how will your wish get where it's going?"),
    SHELL(360,216,"The Windward Shell","North is a little wet","Min Hollis",
        "I made a map of every leak in our house. My father thought it was a chart of the stars. He took it to sea.",
        "When he came home he had marked a new island, just where the kitchen ought to be. I gave him a very hard time over it.",
        "In the spring we went out together. There it was. A hill covered in figs, a patch of sand and a single tree growing out sideways."),
    REEF(744,456,"The Sea Overhead","When the rays turn","Osa Lake",
        "You can put the whole of the morning catch in the water and they'll let it go by. I thought I was going to lose the little gold one.",
        "There was a leak in the roof. I had to come in early one morning to mop it up. She was floating under the drip, mouth open.",
        "Now we open the roof when the rain comes. Even the old bull gets a turn."),
    BELL(216,696,"Coppersmith's Deep","A pocket of air","Bram Folly",
        "My grandfather dived in this bell when there was still a sea outside the door. He kept his sandwiches up under the little hatch.",
        "One day he opened his lunch and a very small cloud came out. We had rain in the bell for nearly three weeks.",
        "He said never mind, he'd got his lunch back. The wheat was already coming up between the boards."),
    KOI(792,744,"The Flying Orchard","The fig keeper","Rei Sun",
        "At the far end of Min's island a man waits with his hat in his hand. The first drop is his. He's been looking after our trees for thirty years.",
        "I've seen him stand there at the end of a dry winter and offer it to the tree his wife planted the day they moved there.",
        "I'm getting a little tired of flying home empty. This year, if we can get a good wind, I'd like to bring him back with us.");

    public final int x,z;
    public final String name;
    final String title,author;
    final List<String> pages;
    private static final Map<FairDay,CivicPlan> PLANS=new ConcurrentHashMap<>();
    private static final FairDay[] ALL=values();

    FairDay(int x,int z,String name,String title,String by,String... pages){
        this.x=x;
        this.z=z;
        this.name=name;
        this.title=title;
        this.author=by;
        this.pages=List.of(pages);
    }
    public static FairDay at(int x,int z){
        for(var f:ALL)if(x==f.x && z==f.z)return f;
        return null;
    }
    /** A physical check on both sides of the connection. A distant
     * chunk or an older version of a square gets no floating scenery. */
    public int markerHeight(){return switch(this){
        case WHEEL->23;
        case KILNS->4;
        case KETTLE->14;
        case ROOKERY->37;
        case ORRERY->25;
        case STACKS->28;
        case LILY->17;
        case ORGAN->3;
        case LOOM->11;
        case SPICE->14;
        case CAKE->9;
        case ORCHARD->6;
        case SHELL->13;
        case REEF->23;
        case BELL->7;
        case KOI->19;
    };}
    public int markerSouth(){return this==KILNS?5:0;}
    public net.minecraft.world.level.block.Block markerBlock(){return switch(this){
        case KILNS,KETTLE->net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
        default->net.minecraft.world.level.block.Blocks.SEA_LANTERN;
    };}

    CivicPlan plan(){return PLANS.computeIfAbsent(this,q->new CivicPlan(q::build,true));}
    void book(OathholdCanvas c){c.lecternBook(x-7,2,z+15,SOUTH,title,author,pages);}

    private void build(Stonework p){
        FairGround.pave(p,this);
        switch(this){
            case WHEEL -> WheelYard.build(p);
            case KILNS -> FiveKilns.build(p);
            case KETTLE -> HearthKettle.build(p);
            case ROOKERY -> PigeonHouse.build(p);
            case ORRERY -> NoonHouse.build(p);
            case STACKS -> DeepShelf.build(p);
            case LILY -> StarLily.build(p);
            case ORGAN -> TideOrgan.build(p);
            case LOOM -> PeacockMill.build(p);
            case SPICE -> RedElephant.build(p);
            case CAKE -> BlossomCake.build(p);
            case ORCHARD -> NightOrchard.build(p);
            case SHELL -> Windward.build(p);
            case REEF -> HighWater.build(p);
            case BELL -> Coppersmith.build(p);
            case KOI -> Mooring.build(p);
        }
        if(this==LOOM || this==SPICE || this==CAKE || this==ORCHARD ||
                this==SHELL || this==REEF || this==BELL || this==KOI)FairGround.lights(p);
        FairGround.reader(p);
    }
}
