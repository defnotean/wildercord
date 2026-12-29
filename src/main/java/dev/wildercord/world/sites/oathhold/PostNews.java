package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.FolkTalk;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/**
 * What someone working in the street could actually have seen. Directions
 * are to a public counter relative to the speaker, never to someone's
 * current location, private bed or loaded entity on another street.
 */
final class PostNews {
    static final int SEEN=0, LEFT=1, BACK=2, COVER=3, RETURNED=4;
    static final int LIMIT=4;
    private static final String[] DIRECTIONS={"east","southeast","south","southwest","west","northwest","north","northeast"};

    record Note(UUID id,String name,String role,int post,int opening,long tick,long sky,int event,String replacement){
        static final Codec<Note> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("who").forGetter(Note::id),
            Codec.string(1,80).fieldOf("name").forGetter(Note::name),
            Codec.string(1,40).fieldOf("job").forGetter(Note::role),
            Codec.intRange(1,CivicRoads.MASK).fieldOf("counter").forGetter(Note::post),
            Codec.intRange(0,CityHours.DAY-1).fieldOf("start").forGetter(Note::opening),
            Codec.LONG.fieldOf("when").forGetter(Note::tick),
            Codec.LONG.fieldOf("bell").forGetter(Note::sky),
            Codec.intRange(SEEN,RETURNED).fieldOf("what").forGetter(Note::event),
            Codec.string(0,80).optionalFieldOf("cover","").forGetter(Note::replacement)
        ).apply(i,Note::new));
        boolean valid(long now,long date){
            return now>=tick && now-tick<=CityHours.DAY && date>=sky && date-sky<=CityHours.DAY;
        }
        boolean mapped(){
            var job=OathholdCitizenRules.Archetype.ofId(role);
            return role.equals(job.id) && CivicRoads.find(CivicRoads.x(post),CivicRoads.y(post),CivicRoads.z(post),job)!=null;
        }
        String describe(BlockPos from,BlockPos base,long date,String speaker){
            var counter=CivicRoads.at(base,post);
            var since=floorDiv(date,CityHours.DAY)>floorDiv(sky,CityHours.DAY)?"yesterday at ":"at ";
            String hour=since+CityHours.clock(floorMod(sky,CityHours.DAY));
            String first=firstName(name);
            var postName=switch(OathholdCitizenRules.Archetype.ofId(role)){
                case FISHMONGER_SAILOR->"The fish counter";
                case BAKER_COOK->"The bread counter";
                case ALCHEMIST_HERBALIST->"The herbalist’s counter";
                case BLACKSMITH->"The smith’s counter";
                case CLOTHIER_TAILOR->"The clothier’s counter";
                case SCHOLAR_SCRIBE->"The book counter";
                case JEWELER_BANKER->"The exchange counter";
                case CARPENTER_MASON->"The builder’s counter";
                default->first+"’s usual post";
            };
            String what=switch(event){
                case LEFT->"I saw "+first+" leave "+hour+". I didn't follow.";
                case BACK->"I saw "+first+" come back "+hour+".";
                case COVER->(speaker.equals(replacement)?"I took over for ":replacement+" took over for ")+first+" "+hour+".";
                case RETURNED->first+" took the counter back from "+(speaker.equals(replacement)?"me":replacement)+" "+hour+".";
                default->"I saw "+first+" there "+hour+".";
            };
            return what+" "+postName+" is "+directions(from,counter)+". "+first+" usually starts around "+CityHours.clock(opening)+".";
        }
    }
    static final Codec<List<Note>> RECORDS=Note.CODEC.listOf(0,LIMIT);

    static String directions(BlockPos start,BlockPos end){
        int x=end.getX()-start.getX(),z=end.getZ()-start.getZ(),dy=end.getY()-start.getY();
        long paces=round(hypot(x,z));
        String way=paceText(paces,x,z);
        if(abs(dy)>2)way+=dy>0?", upstairs":", downstairs";
        return way;
    }
    private static String paceText(long paces,int x,int z){
        if(paces<=1)return "right here";
        String compass=DIRECTIONS[(int)round(atan2(z,x)*4/PI)&7];
        return paces+" paces "+compass;
    }

    private final ArrayList<Note> recent=new ArrayList<>(LIMIT);
    private List<Note> asked=List.of();
    private @Nullable UUID guest;
    private long requested;

    void hear(Note event){
        recent.removeIf(n->n.id.equals(event.id) || !n.valid(event.tick,event.sky));
        if(recent.size()==LIMIT){
            int oldest=LIMIT-1;
            while(oldest>=0 && recent.get(oldest).event>=COVER && event.tick-recent.get(oldest).tick<2400)oldest--;
            if(oldest<0 && event.event<COVER)return;
            recent.remove(oldest<0?LIMIT-1:oldest);
        }
        recent.addFirst(event);
    }
    List<Note> records(long now,long date){
        recent.removeIf(n->!n.valid(now,date));
        return List.copyOf(recent);
    }
    void end(UUID visitor){
        if(visitor.equals(guest)){guest=null;asked=List.of();}
    }
    void offer(UUID visitor,long now,List<Note> names){
        guest=visitor;requested=now;asked=List.copyOf(names);
    }
    @Nullable Note choice(UUID visitor,int index,long now,long date){
        if(!visitor.equals(guest) || now<requested || now-requested>FolkTalk.TIMEOUT || index<0 || index>=asked.size())return null;
        Note n=asked.get(index);
        return n.valid(now,date)?n:null;
    }
    private static boolean worker(OathholdCitizen c){
        return c.ordinary() && c.day().hours()!=null && !c.archetype().essential && !c.isBaby() &&
            c.isAlive() && !c.calledOut() && !c.isSleeping() && !c.isInvisible() && c.hurtTime==0;
    }
    static boolean atPost(OathholdCitizen c){
        return c.day().road()==0 && c.position().distanceToSqr(Vec3.atBottomCenterOf(c.workplace()))<=2.25;
    }
    static String firstName(String full){
        int space=full.indexOf(' ');
        return space<1?full:full.substring(0,space);
    }
    static String fullName(OathholdCitizen c){
        // GivenName includes the family name. The nameplate adds the
        // profession as well, which doesn't belong in a personal reply.
        var s=c.neighbourName();
        return s.isBlank() || s.length()>80?c.archetype().title:s;
    }
    static Note witnessed(OathholdCitizen worker,int event,String relief){
        return new Note(worker.getUUID(),fullName(worker),worker.archetype().id,worker.day().home().post,
            worker.day().hours().returnAt(),worker.level().getGameTime(),worker.level().getOverworldClockTime(),event,relief);
    }
    private static List<OathholdCitizen> neighbours(OathholdCitizen me,boolean working){
        var origin=me.day().home().origin(me.workplace());
        var local=me.level().getEntitiesOfClass(OathholdCitizen.class,me.getBoundingBox().inflate(9,2,9),
            c->c!=me && worker(c) && abs(c.getY()-me.getY())<1.8 && me.distanceToSqr(c)<=81 &&
                (working?atPost(c):c.freeForWork()) && c.day().home().origin(c.workplace()).equals(origin));
        local.sort(Comparator.comparingDouble(c->me.distanceToSqr(c)));
        return local;
    }
    static void announce(OathholdCitizen actor,int event,@Nullable OathholdCitizen helper){
        if(!worker(actor))return;
        var note=witnessed(actor,event,helper==null?"":fullName(helper));
        if(helper!=null)helper.day().news().hear(note);
        int seen=0,checks=0;
        for(var c:neighbours(actor,false)){
            if(c==helper)continue;
            if(++checks>6)break;
            if(!c.hasLineOfSight(actor) || helper!=null && !c.hasLineOfSight(helper))continue;
            c.day().news().hear(note);
            if(++seen==2)break;
        }
    }
    private static void include(List<Note> list,Note n){
        if(list.size()<LIMIT && list.stream().noneMatch(known->known.id.equals(n.id)))list.add(n);
    }
    List<Note> ask(OathholdCitizen me,ServerPlayer p){
        long now=me.level().getGameTime(),sky=me.level().getOverworldClockTime();
        var list=new ArrayList<Note>(LIMIT);
        var shift=me.day().relief;
        if(shift!=null && shift.minding(me))include(list,shift.owner());
        var history=records(now,sky);
        for(var n:history)if(n.event>=COVER && n.mapped())include(list,n);
        // Keep a slot for someone visible at a counter now. The answer
        // always describes the observation, even if they then move.
        for(var n:history)if(list.size()<LIMIT-1 && n.mapped())include(list,n);
        int checks=0;
        for(var c:neighbours(me,true)){
            if(list.size()>=LIMIT || ++checks>8)break;
            if(me.hasLineOfSight(c))include(list,witnessed(c,SEEN,""));
        }
        for(var n:history)if(n.mapped())include(list,n);
        offer(p.getUUID(),now,list);
        return list;
    }
    String answer(OathholdCitizen me,ServerPlayer p,int index){
        long sky=me.level().getOverworldClockTime();
        var n=choice(p.getUUID(),index,me.level().getGameTime(),sky);
        if(n==null || !n.mapped())return "It’s been a while. I’d ask again closer to the counter.";
        var shift=me.day().relief;
        if(shift!=null && shift.minding(me) && n.id.equals(shift.owner().id()))return shift.word();
        return n.describe(me.blockPosition(),me.day().home().origin(me.workplace()),sky,fullName(me));
    }
    @Nullable CounterRelief attendant(OathholdCitizen me,ServerPlayer p,int index){
        var shift=me.day().relief;
        if(shift==null || !shift.minding(me))return null;
        // Only this exact shift can take the message. A fresh offer at
        // the same counter, even from the same person, has another note.
        var n=choice(p.getUUID(),index,me.level().getGameTime(),me.level().getOverworldClockTime());
        return shift.owner()==n?shift:null;
    }
}
