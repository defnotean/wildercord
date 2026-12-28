package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import static dev.wildercord.lore.Keepsake.*;

/** A cut in the wax, a voice in the drum and two possible marks
 * left on the casting by the people who made it. The evidence in
 * the traveller's satchel is never handed over. */
public enum BellMould {
    WREN(0,BellHouse.WREN,"Kiln Widow","Emberwood Kiln Court","emberwood_kiln_court",BELLOWS,
        "The first warning went over the heads of the men below the lock. You can file a bell so they hear it through the earth. I need to know how the Widow breathes under the ash.",
        "Two men come up out of the earth with their boots smoking. One is still holding his lunch.",
        "The lock boys have copied Tamsin's mark.","There's a little bird over the sluice.",
        "quench fire","Fire resistance for one minute"),
    MOTH(1,BellHouse.MOTH,"Hollow Bell","Belowkeeper Bell Sanctum","belowkeeper_bell_sanctum",FORKS,
        "A boy put his thumb in the wax and asked how the people in the cellar would know to come up. Find me the note the Hollow Bell leaves in a dark room.",
        "A row of floury hands on the black stair. Look closely. One goes back down and comes up again with a cat.",
        "Kip's old thumbprint fits the cat's paw.","Someone has put two tiny hands beside his.",
        "see in the dark","Clear blindness and darkness, with two minutes of night vision"),
    LILY(2,BellHouse.LILY,"Reed-Crowned Ferryman","Last Crossing","water_last_crossing",SKIFF,
        "There was a woman on the landing with a spoon and an empty bowl. I could hear her tapping under the water. Ask the Ferryman how far away she was.",
        "A bowl bobs up. Two little boots go sailing in it. The woman comes ashore with her son on her shoulders.",
        "A flower chimes in the bottom of the bowl.","There are now two spoons laid at the bench.",
        "breathe underwater","Refill air and breathe underwater for two minutes"),
    HERON(3,BellHouse.HERON,"Storm Conductor","Storm Spire","storm_spire",RODS,
        "We saw the roofs go. A man and his little sister sat astride a chimney and called to us like birds. How do you make a bell heard above a storm?",
        "Two birds circle a chimney. The older child steps right off the roof into a sail stretched between four boats.",
        "There's a fish missing from the prize table.","Two herons whistle back from the wall.",
        "land gently","Slow falling for thirty seconds");

    public static final List<BellMould> ALL=List.of(values());
    public final int slot;
    public final BellHouse house;
    public final String boss,site,lair,story,answer,left,right,promise,benefit;
    public final Keepsake proof;
    BellMould(int slot,BellHouse house,String boss,String site,String lair,Keepsake proof,
            String story,String answer,String left,String right,String promise,String benefit){
        this.slot=slot;this.house=house;this.boss=boss;this.site=site;this.lair=lair;this.proof=proof;
        this.story=story;this.answer=answer;this.left=left;this.right=right;this.promise=promise;this.benefit=benefit;
    }
    String entrance(){
        return switch(this){
            case WREN -> "Touch the Kiln Heartstone on the court floor.";
            case MOTH -> "Use the Listening Belfry at the edge of the sanctum.";
            case LILY -> "Ring the Crossing Bell on the deck.";
            case HERON -> "Take storm and wind spells for the seals upstairs. Walk up to the altar beyond them.";
        };
    }
    public BlockPos die(){return house.local(-4,1,0);}
    public BlockPos lintel(){return house.local(-6,5,0);}
    public BellFoundry founder(){return BellFoundry.get(slot*4+1);}
    public String slug(){return name().toLowerCase(Locale.ROOT);}
    public String corner(){return (house.bank()<0?"north":"south")+(house.side<0?"west":"east");}
    public int cut(){return 1<<slot;}
    public int voice(){return cut()<<4;}
    public boolean started(int n){return (n&cut())!=0;}
    public boolean active(int n){return (n&voice())!=0;}
    public boolean ready(int n,long ledger){return started(n) && !active(n) && proof.earned(ledger);}
    public int mark(int n){return n>>>(8+slot*2)&3;}
    public int cast(int n,long ledger,int ruling){
        if(!ready(n,ledger))return n;
        int mark=ruling==4?1:ruling==5?2:0;
        return n|voice()|(mark<<(8+slot*2));
    }
    public String detail(int n){return switch(mark(n)){case 1->left;case 2->right;default->"";};}
    /** Positive ticks since impact, including the end of the previous turn. */
    public double since(double time){
        double t=founder().beat(time);
        return t>=395?t-395:t>=216?t-216:t+founder().period()-395;
    }
    public boolean hot(long time){return since(time)<53;}
    public double due(double time){
        double t=founder().beat(time);
        return t<=216?216-t:t<=395?395-t:founder().period()-t+216;
    }
    public static BlockPos face(GateLivery a){return new BlockPos(a.x(0,2),29,a.z(0,2));}
    public static BlockPos axle(GateLivery a){return new BlockPos(a.x(0,4),29,a.z(0,4));}
    public static GateLivery closest(BlockPos local){
        GateLivery best=null;
        double d=Double.MAX_VALUE;
        for(var g:GateLivery.ALL){
            double distance=face(g).distSqr(local);
            if(distance<d){d=distance;best=g;}
        }
        return best;
    }
}
