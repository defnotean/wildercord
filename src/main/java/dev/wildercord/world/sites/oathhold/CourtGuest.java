package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;
import static java.lang.Math.*;

/** The two claimants walk in together, face one another and present
 * their case. A pair owns its clock. Pausing for a visitor only detains
 * that speaker. The ushers move between the hearing and the steps. */
public record CourtGuest(int id,String name,String trade,Task task,PlannedSpawn post,String greeting,
                         @Nullable Petition hearing,boolean drill) implements Procession {
    public enum Task {
        CLOTH(Trade.FOLDER), TOKEN(Trade.BEARER), STAFF(Trade.HOST), SCROLL(Trade.READER),
        SPOOL(Trade.SPOOL), INK(Trade.LEDGER), WAX(Trade.TAPER), SEAL(Trade.CUTTER);
        final Trade pose;
        Task(Trade pose){this.pose=pose;}
    }
    public boolean usher(){return id==17 || id==18;}
    public int side(){return Integer.signum(post.lx());}
    public String office(){return hearing==null?trade:trade+" · "+hearing.road.title;}
    @Override public Trade gesture(){return task.pose;}
    public int colour(){
        if(hearing!=null)return hearing.road.tokens.get(drill?1:0).rgb;
        return switch(task){
            case WAX -> 0xe6573d;
            case SEAL -> 0x16a590;
            case INK -> 0x8872e9;
            case SCROLL -> 0xc24564;
            case SPOOL -> 0x428bcd;
            default -> side()>0?0x276ae4:0x942358;
        };
    }
    public static final List<CourtGuest> ALL=people();
    private static final Map<Long,CourtGuest> POSTS=ALL.stream().collect(Collectors.toUnmodifiableMap(
        f->BlockPos.asLong(f.post.lx(),17,f.post.lz()),Function.identity()));
    private static List<CourtGuest> people(){
        var group=new ArrayList<CourtGuest>();
        for(var p:Petition.ALL)for(int i=0;i<2;i++){
            boolean lesson=i==1;
            var who=p.claim(lesson);
            int x=p.side*(p.outside()?8:10);
            var station=new PlannedSpawn(x,17,p.z+(lesson?-2:2),who.role(),6,p.side*90);
            group.add(new CourtGuest(p.number(lesson),who.name(),who.trade(),lesson?Task.CLOTH:Task.TOKEN,
                station,who.first(),p,lesson));
        }
        add(group,"Ila Quill","west usher",CLOTHIER_TAILOR,Task.STAFF,
            "Pick a colour and follow it. My first year, I sent the entire choir to the cooks. They still meet for stew on market days.");
        add(group,"Jian Stele","east usher",CITY_WATCHMAN,Task.STAFF,
            "Everyone looks up when they come through that arch. I keep a cushion on the other side for people who miss the last step.");
        add(group,"Fen Dyer","ribbon clerk",CLOTHIER_TAILOR,Task.SPOOL,
            "I leave the threads a little long. Sometimes people want to change their minds before they go.");
        add(group,"Risa Chalk","tally keeper",SCHOLAR_SCRIBE,Task.INK,
            "There used to be a tally for shoes worn out on these journeys. One pair to the desert. Two to the pass. Three for love.");
        add(group,"Olek Hive","wax seller",BAKER_COOK,Task.WAX,
            "Smell that? The hives are above the orange trees this year. Half the room is hungry before we open the first letter.");
        add(group,"Jen Tuck","apprentice seal cutter",JEWELER_BANKER,Task.SEAL,
            "I put a little nick in every seal so the person who made it can tell when it's upside down. My teacher calls it a signature.");
        add(group,"Kit Scrim","translator",SCHOLAR_SCRIBE,Task.INK,
            "There's a word in the hill tongue for a friend you see once a year. It takes me half a page to say it here.");
        add(group,"Amos Lark","voice for the benches",PRIEST_CLERIC,Task.SCROLL,
            "This room swallows quiet voices. Give me a word and I can carry it to the very last bench. Even a whispered one.");
        add(group,"Jori Brass","copy keeper",CARPENTER_MASON,Task.SEAL,
            "I print a second copy on cloth. The first copy of my apprenticeship papers floated away in a bucket.");
        add(group,"An May","lamp tender",ALCHEMIST_HERBALIST,Task.WAX,
            "When the light catches wet ink I can see a whole second city in those letters. Narrow bridges and terribly steep stairs.");
        add(group,"Gil Sevens","keeper of the rolls",NOBLE_PATRON,Task.SCROLL,
            "When I was little I thought the names were the people who owned the city. My grandmother laughed and put my finger on hers.");
        add(group,"Wen Thorn","mender of flags",CLOTHIER_TAILOR,Task.SPOOL,
            "This old blue cloth came in with the first boats. Sometimes I think the flag is all stitches by now.");
        add(group,"Sael Pith","marshal's reader",TOWNSFOLK,Task.INK,
            "The marshal reads standing up. I read at this table. By the third page we're both leaning on the same elbow.");
        add(group,"Ro Reed","royal messenger",FISHMONGER_SAILOR,Task.STAFF,
            "The fastest way out is down the back stair with a tray. You can hear the guards opening doors two turns ahead.");
        group.sort(java.util.Comparator.comparingInt(CourtGuest::id));
        return List.copyOf(group);
    }

    private static void add(List<CourtGuest> group,String name,String trade,Archetype role,Task task,String memory){
        int n=group.size()+1;
        PlannedSpawn at;
        if(n<19){
            at=new PlannedSpawn(n==17?-5:5,17,-87,role,10,0);
        }else{
            int seat=n-19,side=seat%4<2?-1:1;
            int z=-118-24*(seat/4);
            // Work at the short ends. The chair backs along the long
            // sides occupy two blocks even behind the empty seats.
            at=(seat&1)==0?new PlannedSpawn(side*9,17,z+6,role,5,180):
                new PlannedSpawn(side*11,17,z-6,role,5,0);
        }
        group.add(new CourtGuest(n,name,trade,task,at,memory,null,false));
    }
    public static CourtGuest get(int n){return n>0 && n<=ALL.size()?ALL.get(n-1):null;}
    static CourtGuest read(int n,Archetype role){
        var f=get(n);
        return f!=null && f.post.archetype()==role?f:null;
    }
    static CourtGuest at(int x,int y,int z,Archetype role){
        if(y!=17 || abs(x)>11 || z< -172 || z> -61)return null;
        var f=POSTS.get(BlockPos.asLong(x,y,z));
        return f!=null && f.post.archetype()==role?f:null;
    }

    @Override public double local(double time){
        int b=hearing==null?id:hearing.road.slot;
        double u=(time+b*109.617)/(usher()?548:305+(b*29%107));
        return u-floor(u);
    }
    private static float face(double weight,float from,float to){
        return Mth.rotLerp((float)weight,from,to);
    }
    @Override public Step step(double time){
        double u=local(time);
        if(hearing!=null){
            // Approach the aisle. Let the two voices take turns before
            // both turn in to face the listener with the unfurled cloth.
            double walk=ease(u,.066,.307)-ease(u,.752,.974);
            double meet=ease(u,.211,.342)-ease(u,.56,.682);
            double present=drill?ease(u,.431,.483)-ease(u,.742,.826):
                ease(u,.287,.332)-ease(u,.437,.491)+ease(u,.583,.657)-ease(u,.762,.809);
            double dx=-side()*(hearing.outside()?2.46:3.83)*walk;
            double dz=(drill?1:-1)*(1.07*walk+.137*meet);
            float yaw=face(meet,post.yaw(),drill?0:180);
            double back=ease(u,.742,.829)-ease(u,.932,1);
            return new Step(dx,dz,face(back,yaw,-post.yaw()),present);
        }
        double v=(u*2)%1;
        boolean back=u>=.5;
        double slide=ease(v,.133,.868);
        double d=back?1-slide:slide;
        double pause=1-ease(v,.07,.157)+ease(v,.834,.94);
        if(usher()){
            return new Step(side()*.159*sin(PI*d),6.82-13.64*d,
                face(pause,back?0:180,side()*90),pause);
        }
        if((id&1)==1){
            return new Step(side()*(-.91+2.54*d),.141*sin(d*PI),
                face(pause,(back?90:-90)*side(),post.yaw()),pause);
        }
        // Step along the lamp end, turn towards the reader, then
        // retreat past the side of the bench to collect the next scroll.
        double dx=side()*(.85-3.19*d),dz=-.904*sin(PI*d);
        return new Step(dx,dz,face(pause,(back?-90:90)*side(),0),pause);
    }
}
