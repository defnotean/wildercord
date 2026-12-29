package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.world.sites.oathhold.Petition;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** A story about the specific grant the visitor filed. The host asks
 * a question, a pupil answers, a classmate may comment, and the pupil
 * has the last word. No absent third voice is borrowed for a small class. */
final class SchoolCompany {
    private static final String KEY="sect.wildercord.class.";
    private static final String BOOK="class/";
    private static final int[] AT={0,68,128,188};
    private final SectMember host,pupil,neighbour;
    private final ServerPlayer guest;
    private final boolean drill;
    private final String topic;
    private int spoken;
    private boolean interrupted;
    private SectMember speaker;
    private long until;

    static String scene(String house,boolean practice,boolean again){
        var road=Petition.forSchool(house);
        if(road==null)return "";
        String key=again?"again_"+road.name().toLowerCase(Locale.ROOT):house;
        return (practice?"drill.":"supper.")+key;
    }
    private static Component text(String topic,int part){return Component.translatable(KEY+topic+"."+part);}
    static Component recall(String subject){
        if(!subject.startsWith(BOOK))return null;
        int slash=subject.lastIndexOf('/');
        if(slash<=BOOK.length() || slash+2!=subject.length())return null;
        int part=subject.charAt(slash+1)-'0';
        if(part<0 || part>2)return null;
        var id=subject.substring(BOOK.length(),slash);
        var practice=id.startsWith("drill.");
        boolean follow=id.contains(".again_");
        for(int i=0;i<MastersRules.SCHOOLS;i++)
            if(id.equals(scene(MastersRules.schoolId(i),practice,follow)))return text(id,4+part);
        return null;
    }

    static int voice(int turn,boolean group){
        return switch(turn){
            case 0->0;
            case 1,3->1;
            case 2->group?2:0;
            default->-1;
        };
    }
    static int at(int turn){return AT[turn];}
    static int turn(int t){
        if(t<0 || t>=SchoolCircle.BELL)return -1;
        for(int i=AT.length-1;i>=0;i--)if(t>=AT[i])return i;
        return -1;
    }

    SchoolCompany(SectMember lead,ServerPlayer visitor,List<SectMember> guests,boolean drills){
        host=lead;
        guest=visitor;
        drill=drills;
        var house=MastersRules.schoolId(lead.school());
        var last=Life.history(lead).last(Life.identity(guest),drill?Event.TRAINED:Event.SHARED);
        boolean again=last!=null && last.subject().equals(BOOK+scene(house,drill,false)+"/0");
        topic=scene(house,drill,again);
        // A learner has first claim on a question. At supper, ask the
        // hungriest. A friend who can hear both of them may chime in.
        pupil=guests.stream().min(Comparator.comparingInt(m->drill?m.strength():m.food())).orElseThrow();
        neighbour=guests.stream().filter(m->m!=pupil && m.hasLineOfSight(pupil) && pupil.hasLineOfSight(m))
            .max(Comparator.comparingInt(m->pupil.friends().affinity(m.person()))).orElse(null);
    }

    private boolean present(SectMember actor){
        return actor!=null && actor.circle==host.circle && actor.isAlive() && !actor.isRemoved()
            && actor.level()==host.level() && actor.distanceToSqr(host)<81
            && (actor==host || actor.hasLineOfSight(host) && host.hasLineOfSight(actor));
    }
    SectMember focus(SectMember who,long now){
        if(speaker==null || now>=until || !present(speaker))return null;
        if(speaker!=who)return speaker;
        return who==pupil?host:pupil;
    }
    boolean speaking(SectMember who,long now){return speaker==who && now<until;}

    void tick(long now,int beat){
        int turn=turn(beat);
        if(interrupted || turn<0 || turn<spoken)return;
        if(turn!=spoken || beat!=at(turn) || !present(pupil) || !host.hasLineOfSight(guest)){
            interrupted=true;
            return;
        }
        boolean third=present(neighbour) && neighbour.hasLineOfSight(pupil) && pupil.hasLineOfSight(neighbour);
        speaker=switch(voice(turn,third)){case 1->pupil;case 2->neighbour;default->host;};
        int next=turn==3?SchoolCircle.BELL:at(turn+1);
        until=now+Math.min(55,next-beat-5);
        speaker.tell(text(topic,turn),until);
        spoken++;
    }

    void remember(SectMember actor){
        if(spoken!=4 || interrupted || !present(pupil) || !present(actor) || !actor.hasLineOfSight(guest))return;
        int seat=actor==host?0:actor==pupil?1:2;
        var witness=actor==host?pupil:host;
        Life.remember(actor,Life.identity(guest),drill?Event.TRAINED:Event.SHARED,BOOK+topic+"/"+seat,witness,0);
    }
}
