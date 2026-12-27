package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import static dev.wildercord.lore.Keepsake.*;
import static java.lang.Math.*;

/** There are seven voyages. An empty place at the end of the middle
 * pier belongs to the people who built the little boat together.
 * Append new contracts without moving the two halves of the record. */
public enum Manifest {
    KITE("Scarlet Kite",597,-120,-1,0xdf3946,0xffc477,"box of wicks","Lantern-Bearer","barrow_field",LANTERN,
        "A lantern on the wrong bank can be worse than no light. My father saw that red lamp through his kitchen window and rowed straight into a hedge.",
        "For the Barrow Field. New wicks so a widow can tend the graves in daylight. The Lantern-Bearer takes the field after dark.",
        "The widow lent Father her spade. He's digging a pond on the far side of that hedge. Says there ought to be water there."),
    HART("Pearl Hart",632,-120,1,0x79e3ea,0xf2fff0,"glass floats","Frost Wyrmling","glacier_den",FLUTE,
        "The old pilot marked the flood line on his chart in red. The new one marks it on her leg. Look at the stockings drying on the rail.",
        "Glass floats for the ice cutters. The Frost Wyrmling makes a sound like a saw in the Glacier Den. They thought it was their missing brother.",
        "Their brother was at the next camp, boiling sap. He gave us one of the floats back full of syrup. Still figuring out how to get it open."),
    SCHOOL("Twilight School",597,0,-1,0x8656da,0xffbaf4,"roll of gauze","Hollow Matron","silk_hollow",SPOOL,
        "My pupils opened a ward in the chart room. The captain had to lie still for an hour while they practised taking his pulse.",
        "Down in the abandoned mine at Silk Hollow the bandages are hanging from the ceiling. Leave the Hollow Matron's silk alone. Take our gauze.",
        "The captain has a new rule. Two fingers on the wrist, keep your eye on the glass and above all don't tell the patient you're surprised."),
    CROWN("Sun Crown",632,0,1,0x2076cb,0xffd050,"rain seeds","Rootcoil Serpent","serpent_grove",TORC,
        "They gave up the admiral's boat for a fruit seller. She planted the pips in his boots. Best pair of lemon trees in Oathhold.",
        "A bag of those seeds is bound for the grove in the jungle. Find the flooded sinkhole. Watch for the Rootcoil Serpent under the vines.",
        "A wonderful letter came today. The first lemon has been divided among thirty people. The admiral says they'll have to send more boots."),
    BELLHOUSE("Green Bell",597,120,1,0x238b63,0xffdd8c,"barley mash","Mojito","mojito_grove",COLLAR,
        "We rang a pan when the bell went overboard. Now every dog on the quay comes running as soon as the fog rolls in.",
        "I have barley and meat for the dogs that follow the rescue party. There's one more in the mist in Mojito's Grove. Mind the fetchblade.",
        "I've taught them to sit. They wait for a second stroke of the pan. Will you tell the cook? He's been up a tree since breakfast."),
    SALT("Fire Salt",632,120,-1,0xef662d,0xffec9d,"green saplings","Ashen Stag","ashen_glade",ANTLERS,
        "My wife used a battle shield as a soup tureen. I noticed the first little green shoot in the dent where my nose used to go.",
        "A shield full of seedlings is going out to the Ashen Glade. Clear a place for them in the burnt woods. Listen for the Ashen Stag.",
        "They're planting the next grove in a perfect circle. The old shield will hang from the first branch high enough to hold it."),
    TENDER("The little boat",679,0,-1,0x275270,0x66fff3,"a dry blanket","Drowned Bell-Warden","bell_chapel",BELL,
        "The last crew carried a child and a dog. Somebody wrapped them in a blanket. Now sixty families insist it was theirs.",
        "One more blanket for the bell ringer. Go prepared to breathe underwater. The Drowned Bell-Warden waits by the broken frame in the sunken chapel.",
        "We put the blanket on the quay. Anyone can borrow it. We never did find out who'd got there first. I think that's how they'd have liked it.");

    public static final List<Manifest> ALL=List.of(values());
    public final int x,pier,side,paint,edge;
    public final String ship,cargo,boss,lair,before,bound,after;
    public final Keepsake proof;
    Manifest(String ship,int x,int pier,int side,int paint,int edge,String cargo,String boss,
             String lair,Keepsake proof,String before,String bound,String after){
        this.ship=ship;this.x=x;this.pier=pier;this.side=side;this.paint=paint;this.edge=edge;
        this.cargo=cargo;this.boss=boss;this.lair=lair;this.proof=proof;
        this.before=before;this.bound=bound;this.after=after;
    }
    public BlockPos key(){return new BlockPos(x,2,pier+5*side);}
    public int flag(){return 1<<ordinal();}
    public String slug(){return this==BELLHOUSE?"bell":name().toLowerCase(Locale.ROOT);}
    public boolean sent(int notes){return (notes&flag())!=0;}
    public boolean paid(int notes){return (notes&(flag()<<8))!=0;}
    public String water(){return pier<0?"North":pier>0?"South":"Middle";}
    public int period(){return 150+ordinal()*13%56;}
    public double phase(double t){double v=(t+41*ordinal())/period();return v-floor(v);}
    public double boat(double t){return sin(phase(t)*2*PI)*4.48;}
    public boolean green(double t){return abs(boat(t))<=1.585;}
    boolean onTime(long t){return green(t) || green(t-5);}
    public static Manifest nearby(int x,int z){
        Manifest best=null;
        double score=Double.MAX_VALUE;
        for(var a:ALL){
            double d=hypot(x-a.x,z-a.pier-5*a.side);
            if(d<score){score=d;best=a;}
        }
        return best;
    }
}
