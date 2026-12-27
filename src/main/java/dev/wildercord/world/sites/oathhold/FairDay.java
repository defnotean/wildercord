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
        "A little girl sat down beside me once. Let her finish, she said. The next breath took up the whole sky.");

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
        }
        FairGround.reader(p);
    }
}
