package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;
import static java.lang.Math.*;

/** The opticians and chain crew share the same morning boat.
 * Positions are stable across reloads. New assignments append to the end. */
public record BellCrew(int id,Task task,String name,PlannedSpawn post,int dx,int dz,String story)
        implements Procession {
    public enum Task {
        LIFE("Lifeboat hand",FISHMONGER_SAILOR,Trade.LACER),
        DIVER("Bell diver",FISHMONGER_SAILOR,Trade.LACER),
        WATCH("Lamp runner",CITY_WATCHMAN,Trade.BEARER),
        LENS("Lens grinder",JEWELER_BANKER,Trade.PATCH),
        TOOLS("Chain maker",BLACKSMITH,Trade.CUTTER),
        REEF("Ray keeper",ALCHEMIST_HERBALIST,Trade.HOST),
        RECORD("Harbour clerk",SCHOLAR_SCRIBE,Trade.LEDGER),
        COOK("Crew cook",BAKER_COOK,Trade.HOST),
        TENDER("Rope tender",CARPENTER_MASON,Trade.SPOOL),
        PAGES("Map restorer",SCHOLAR_SCRIBE,Trade.READER),
        MENDER("Sail mender",CLOTHIER_TAILOR,Trade.FOLDER);
        public final String title;
        final Archetype role;
        final Trade action;
        Task(String title,Archetype role,Trade action){
            this.title=title;this.role=role;this.action=action;
        }
    }
    private static final Map<Long,BellCrew> AT=new HashMap<>();
    public static final List<BellCrew> ALL=people();
    private static List<BellCrew> people(){
        var a=new ArrayList<BellCrew>();
        add(a,Task.WATCH,"Eda Low",931,-27,0,-6,90,
            "I used to say I'd left the lamp burning for the next boat. It was for my father. He worked the last boat for forty years.");
        add(a,Task.DIVER,"Linn Alder",924,-33,0,-6,90,
            "The first time I went down, I took a slice of cake for the ray. She spat it out in my face. Something about the raisins.");
        add(a,Task.REEF,"Bai Kite",926,-42,0,6,90,
            "She comes up sometimes when she sees my apron. Underwater it looks just like a shoal of little white fish.");
        add(a,Task.LENS,"Mei Wen",936,-28,0,-8,-90,
            "I can fix a glass for anyone but my little sister. She sits very still till I've nearly got it and then she screws up one eye.");
        add(a,Task.LENS,"Asher Wen",939,-44,0,7,-90,
            "Father went blind after the fever. He still tells us when we're done. He listens to the edge of the glass on the stone.");
        add(a,Task.LENS,"Tovi Yell",941,-46,0,4,-90,
            "See that little gold star in the gate? I can make it big enough to cover your face. I'd quite like to do the same with the moon.");
        add(a,Task.PAGES,"Ansa Day",930,-48,0,5,-90,
            "If a page comes up wet, leave it on the board. Last time we tried to lift one, the writing stayed behind.");
        add(a,Task.COOK,"Pio Ansel",936,-54,0,-6,90,
            "Everyone asks for an egg before the bell goes down. I cook two each. Nobody leaves without coming back for the other one.");
        add(a,Task.MENDER,"Rin Day",937,-65,0,4,-90,
            "The apprentices give me a scrap of their first coat. I mend the elbows of their last coat with it.");
        add(a,Task.RECORD,"Hilma Rook",930,-58,0,-7,-90,
            "I made up a name for the ray so she'd get a share of the catch. Now she gets a very formal letter every time she misses a meeting.");
        upstairs(a,Task.MENDER,"Kes Alder",939,-65,0,9,90,
            "My girl Linn can tell you the name of every boat by the shadow it makes on her pillow.");
        upstairs(a,Task.PAGES,"Suri Lowe",935,-63,0,6,-90,
            "I keep my maps upside down in bed. It puts my village at the top.");
        add(a,Task.TENDER,"Yon Reed",930,-72,0,-5,90,
            "Once I hauled up a boot still warm from a foot. I thought I'd found a ghost. Then I heard someone limping down the steps.");
        add(a,Task.WATCH,"Miri Fall",938,-80,0,-7,90,
            "Nell keeps a light on in the tower all day. I think she's waiting for the little green lamp to answer again.");
        add(a,Task.RECORD,"Nell Alder",935,-88,0,6,90,
            "I wrote what I saw in the tower. Someone took that page. I wish I'd turned it over before I let it go.");
        add(a,Task.DIVER,"Nils Plate",924,-81,0,-7,90,
            "Hear the singing below? The chain house lends us a bell. We sing so they know when to let a bit more rope out.");
        add(a,Task.REEF,"Sil Net",927,-91,0,6,90,
            "A young ray has spots you can count. I've known this one since she had seven. I ran out of numbers two years ago.");
        add(a,Task.LENS,"Dara Wen",939,-96,-8,0,180,
            "People keep asking what I can see through the lens. Mostly my brother trying to catch my eye from the other side.");

        add(a,Task.TENDER,"Tess Morrow",931,27,0,7,90,
            "When we first came here my husband whistled up to my window each morning. I taught the gulls his tune. I've regretted that.");
        add(a,Task.DIVER,"Colm Moor",924,34,0,5,90,
            "Sella asked me to sing on the way down. I know three verses. We're in trouble if the harbour gets any deeper.");
        add(a,Task.REEF,"Orrick Gale",926,42,0,-6,90,
            "She used to bring me shells for breakfast. After I lost my ring, all she brought me was buttons.");
        add(a,Task.TOOLS,"Raj Ansel",937,28,0,7,-90,
            "I hammer with the left so the boy doesn't see the right shake. The boy hammers with the left too. I should have told him.");
        add(a,Task.TOOLS,"Wes Crow",940,44,0,-7,-90,
            "My first chain was so long they split it between two boats. Every time I see them coming home together I count the links.");
        add(a,Task.TOOLS,"Lin Moon",936,42,0,5,90,
            "We put our mark on the inside of every link. Down in the mud there ought to be one that looks like a little boat.");
        add(a,Task.PAGES,"Ash Taw",930,47,0,-7,-90,
            "Ask me who paid for the broken chain. Go on. Twelve streets of people turned up with one piece of silver each.");
        add(a,Task.COOK,"Bryn Mill",936,54,0,6,90,
            "I put the dumplings under a bowl when the kids come in. They like to find them and pretend they've robbed me.");
        add(a,Task.MENDER,"Luz Needle",937,65,0,-4,-90,
            "They wanted a flag big enough to see from the abbey. I had to borrow the middle of the street for a day.");
        add(a,Task.RECORD,"Sella Moor",930,59,0,6,-90,
            "My husband Colm can hold his breath for two minutes. On our wedding day it took him three to finish saying yes.");
        upstairs(a,Task.RECORD,"Venn Crow",939,55,0,9,90,
            "My dad carved a little hull into the beam above me. Then I grew and he had to move it up.");
        upstairs(a,Task.MENDER,"Pip Ansel",935,57,0,6,-90,
            "I sleep with a piece of red thread round my wrist. Ask my uncle why he gets so quiet when he sees it.");
        add(a,Task.TENDER,"Kes Gale",930,72,0,5,90,
            "You can feel the bell change weight when someone takes a deep breath. Keep my place for a moment and you'll feel it too.");
        add(a,Task.WATCH,"Toll Salt",938,80,0,7,90,
            "I was at the brake. He said to give him a minute. I gave him twenty. He still thinks he did it all in one.");
        add(a,Task.RECORD,"Cail Moor",937,88,0,-6,90,
            "By the time I got to the gate every bit of the little boat was under except the lamp. One cut and she might have a chance.");
        add(a,Task.DIVER,"Nadja Quill",924,81,0,7,90,
            "There's a whole school of little silver fish living in the old boat. They come with me when I go to work.");
        add(a,Task.REEF,"Tali Sun",927,91,0,-6,90,
            "I'm trying to work out how far the rays go. Last night one came back with a shell I'd only ever seen in a book.");
        add(a,Task.TOOLS,"Tomas Pike",939,96,-8,0,0,
            "I keep a good saw at the gate now. The one that night had six teeth on it. The last two were mine.");

        // South rescue station. These hands board from the salt quay.
        put(a,Task.COOK,"Pen Stock",937,2,146,0,7,90,
            "If anybody's still cold, put them in the chair by the stove. I can always move the bread.");
        put(a,Task.REEF,"Otti Vane",929,2,143,0,7,90,
            "I keep my gloves on a long string. I got back to shore once with two very different hands.");
        put(a,Task.MENDER,"Oona Marr",942,2,157,0,-8,90,
            "I used to sew the blankets edge to edge so you could take a whole family to bed. The drying line came down.");
        put(a,Task.TENDER,"Gert Kett",931,2,155,0,-7,-90,
            "When I watched from the bridge I thought someone was waving at me. I waved back. I'll go with the first boat next time.");
        put(a,Task.WATCH,"Bell Reed",926,2,149,0,7,90,
            "My sister can hear the bell from the back of the forge. Even when the smiths are at it.");
        put(a,Task.LIFE,"Moss Penn",928,2,159,0,6,90,
            "A man in a coat floated past my bow backwards with his eyes closed. He was practising. On his own. At midnight.");
        put(a,Task.RECORD,"Bram Chin",937,2,160,0,4,-90,
            "There’s enough room for eight. We never enter more than seven on the board. I was the eighth once.");
        put(a,Task.WATCH,"Issa Kett",934,2,168,0,7,-90,
            "We tested the first brass bird before breakfast. Two entire flocks of pigeons moved over to the north tower.");
        put(a,Task.LIFE,"Dell Crow",927,2,174,0,-7,90,
            "I saw her sleeve, I threw her a line. The child tied it to somebody else. We pulled the pair of them out.");
        put(a,Task.DIVER,"Roe Gray",940,2,174,0,-6,90,
            "In the water you can tell which way a boat is going by the way the grass lies down.");
        put(a,Task.WATCH,"Fenn Peck",940,11,162,0,7,90,
            "The roof rattles when the wind comes round. If we all stamp together it stops for a minute.");
        put(a,Task.RECORD,"Rue Ash",934,11,179,0,-7,-90,
            "I charge two pennies every time anyone says ‘just one more cast’. I bought the new kettle that way.");
        put(a,Task.MENDER,"Tam Hall",939,11,179,0,-7,90,
            "I took out the whistle to mend the hem. They heard it all the way down in the kitchen.");
        put(a,Task.TENDER,"Jes Pike",925,2,183,0,-7,90,
            "My father broke a tooth trying to open a ring with it. The new ones have a latch big enough for a mitten.");
        put(a,Task.LIFE,"Wren Stock",928,2,188,0,8,90,
            "I hooked Pen's good hat on my first throw. They made me put it back on his head. That took two more casts.");
        put(a,Task.TOOLS,"Pax Quill",941,2,184,0,7,90,
            "Each little copper feather has to come up just behind the one ahead of it. My shoulder knows the order by heart.");
        put(a,Task.MENDER,"Benji Ho",936,2,195,0,-7,-90,
            "I stitch a number into each patch. The oldest boat in the house is wearing most of my childhood.");
        put(a,Task.WATCH,"Nim Shaw",932,2,198,0,7,90,
            "I say good morning to everybody who comes under the arch. Sometimes I get one back before I get the words out.");
        return List.copyOf(a);
    }

    private static void add(List<BellCrew> a,Task t,String name,int x,int z,int dx,int dz,int yaw,String line){
        put(a,t,name,x,2,z,dx,dz,yaw,line);
    }
    private static void upstairs(List<BellCrew> a,Task t,String name,int x,int z,int dx,int dz,int yaw,String line){
        put(a,t,name,x,9,z,dx,dz,yaw,line);
    }
    private static void put(List<BellCrew> a,Task t,String name,int x,int y,int z,int dx,int dz,int yaw,String line){
        int n=a.size()+1;
        var p=new PlannedSpawn(x,y,z,t.role,3+max(abs(dx),abs(dz)),yaw);
        var f=new BellCrew(n,t,name,p,dx,dz,line);
        if(n>=64 || AT.put(BlockPos.asLong(x,y,z),f)!=null)throw new IllegalStateException(name);
        a.add(f);
    }
    public boolean rescue(){return post.lz()>=137;}
    public int side(){return Integer.signum(post.lz());}
    @Override public Trade gesture(){return task.action;}
    public static BellCrew get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static BellCrew read(int id,Archetype role){
        var f=get(id);
        return f!=null && role==f.task.role?f:null;
    }
    static BellCrew at(int x,int y,int z,Archetype role){
        if(x<922 || x>946 || abs(z)<23 || abs(z)>100 && (z<137 || z>209))return null;
        var f=AT.get(BlockPos.asLong(x,y,z));
        return f!=null && role==f.task.role?f:null;
    }
    public double local(double t){
        double q=(t+id*153.73)/(309+id*47%141+7*hypot(dx,dz));
        return q-floor(q);
    }
    public Step step(double t){
        double u=local(t),h=u*2%1;
        double f=ease(h,.168,.807),a=u<.5?f:1-f;
        double work=1-ease(h,.085,.262)+ease(h,.756,.91);
        double bow=sin(PI*f)*.118;
        float face=(float)toDegrees(atan2(-dx,dz))+(u<.5?0:180);
        float yaw=net.minecraft.util.Mth.rotLerp((float)work,face,post.yaw());
        return new Step(dx*a+(dz==0?0:bow),dz*a+(dx==0?0:bow),yaw,work);
    }
}
