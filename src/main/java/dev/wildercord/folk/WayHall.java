package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.WayRole.*;

/** A conversation needs two co-present people. Neither moves to a
 * scripted mark, and the player remains a bystander until asking in. */
final class WayHall {
    private WayHall(){}
    enum Pair {
        LETTER(COOK,EMISSARY), AXLE(STABLEMASTER,COOK), SEATS(EMISSARY,STABLEMASTER),
        LANTERNS(LANTERN_MAKER,HOSTESS), SPOON(SWORDSMITH,TEA_MASTER),
        RIBBON(MAIDEN,LANTERN_MAKER), FERRY(KOI_FISHER,TEA_MASTER),
        KNOT(PEARL_JEWELER,ABYSSAL_CARTOGRAPHER), FLASK(KELP_ALCHEMIST,ABYSSAL_CARTOGRAPHER),
        CORD(PEARL_JEWELER,KELP_ALCHEMIST);

        final WayRole speaker,partner;
        Pair(WayRole speaker,WayRole partner){this.speaker=speaker;this.partner=partner;}
        String line(String part){return "way.chat."+RoadTrip.id(this)+"."+part;}
        boolean available(long day){
            if(speaker.inn())return ordinal()==Math.floorMod(day,3);
            if(speaker.coast())return ordinal()-KNOT.ordinal()==Math.floorMod(day,3);
            return true;
        }
    }
    record Note(Pair topic,UUID peer,UUID helped,long day,boolean first,boolean done){
        static final Codec<Note> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Pair.class).fieldOf("topic").forGetter(Note::topic),
            UUIDUtil.CODEC.fieldOf("peer").forGetter(Note::peer),
            UUIDUtil.CODEC.fieldOf("helper").forGetter(Note::helped),
            Codec.LONG.fieldOf("day").forGetter(Note::day),
            Codec.BOOL.fieldOf("first").forGetter(Note::first),
            Codec.BOOL.fieldOf("done").forGetter(Note::done)
        ).apply(i,Note::new));
        String result(){return topic.line(done?first?"after_a":"after_b":first?"do_a":"do_b");}
    }
    private static final class Data {
        static final AttachmentType<Note> LAST=AttachmentRegistry.create(
            Wildercord.id("way_neighbours"),b->b.persistent(Note.CODEC));
        static final AttachmentType<Long> LATER=AttachmentRegistry.create(
            Wildercord.id("next_neighbour"),b->{});
        static void init(){}
    }

    private static final class Meeting {
        final Pair topic;
        final UUID lead,other;
        final BlockPos goal;
        final long day,began;
        long next,pause,nextSafety;
        int line;
        boolean answered,first;
        UUID listener=LifeHistory.NONE;
        UUID visitor=LifeHistory.NONE;
        Meeting(Pair pair,Mob a,Mob b,BlockPos floor,long time,long day){
            topic=pair;lead=a.getUUID();other=b.getUUID();goal=floor;began=time;this.day=day;
        }
    }
    private static final Map<Mob,Meeting> LIVE=new WeakHashMap<>();
    private static final Pair[] PAIRS=Pair.values();
    static boolean involved(Mob m){return LIVE.containsKey(m);}
    static @Nullable Note story(Mob m){return m.getAttached(Data.LAST);}

    static @Nullable String news(Mob m,ServerPlayer guest){
        var id=Life.identity(guest);
        var note=story(m);
        if(note!=null && note.helped.equals(id)){
            if(note.done || note.topic.speaker==WayRole.of(m))return note.result();
            return note.topic.line(note.first?"answer_a":"answer_b");
        }
        var known=Life.history(m).memories();
        for(int i=known.size()-1;i>=0;i--){
            var fact=known.get(i);
            if(fact.what()!=CONFIDENCE || !fact.other().equals(id))continue;
            for(var pair:PAIRS)if(fact.subject().equals(pair.line("after_a"))
                    || fact.subject().equals(pair.line("after_b")))return fact.subject();
        }
        return null;
    }

    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(LIVE.isEmpty() || (server.getTickCount()&3)!=0)return;
            for(var m:new ArrayList<>(LIVE.keySet())){
                var scene=LIVE.get(m);
                if(m==null || scene==null || !m.getUUID().equals(scene.lead)
                        || !(m.level() instanceof ServerLevel l) || l.getServer()!=server)continue;
                if(l.getEntity(scene.other) instanceof Mob partner && LIVE.get(partner)==scene)
                    tick(l,m,partner,scene);
                else depart(l,m);
            }
        });
    }

    private static boolean available(Mob m,ServerLevel l,long day){
        var note=story(m);
        return !involved(m) && !m.isNoAi() && m.getAttachedOrElse(Data.LATER,0L)<=l.getGameTime()
                && (note==null || day>note.day && note.done) && WayLife.book(m).pending()==null
                && WayLife.freeToVisit(m,l) && !WayLife.inDanger(m,l);
    }

    static boolean seek(ServerLevel l,Mob lead,WayRole job,BlockPos anchor){
        long clock=l.getOverworldClockTime(),day=Math.floorDiv(clock,24000);
        int tick=Math.floorMod(clock,24000);
        if(tick<3900 || tick>=10300 || !available(lead,l,day))return false;
        for(var pair:PAIRS){
            if(pair.speaker!=job || !pair.available(day))continue;
            var group=l.getEntitiesOfClass(Mob.class,lead.getBoundingBox().inflate(23,4,23),
                    peer->peer!=lead && WayRole.of(peer)==pair.partner && available(peer,l,day));
            group.sort(Comparator.comparingDouble(lead::distanceToSqr));
            for(var peer:group){
                if(!anchor.closerToCenterThan(peer.position(),24))continue;
                var at=WayStation.near(l,lead,job,peer);
                if(at==null)continue;
                var scene=new Meeting(pair,lead,peer,at.floor(),l.getGameTime(),day);
                LIVE.put(lead,scene);
                LIVE.put(peer,scene);
                WayLife.change(lead);
                WayLife.change(peer);
                return true;
            }
        }
        lead.setAttached(Data.LATER,l.getGameTime()+590);
        return false;
    }

    private static void release(Mob m,Meeting scene,long now){
        if(LIVE.remove(m,scene)){
            m.setAttached(Data.LATER,now+850);
            WayLife.change(m);
        }
    }
    static void depart(ServerLevel l,Mob m){
        var scene=LIVE.get(m);
        if(scene==null)return;
        var peer=l.getEntity(m.getUUID().equals(scene.lead)?scene.other:scene.lead);
        release(m,scene,l.getGameTime());
        if(peer instanceof Mob b)release(b,scene,l.getGameTime());
    }

    static void listen(Mob m,ServerPlayer p,boolean ended){
        var scene=LIVE.get(m);
        if(scene==null || !scene.visitor.equals(p.getUUID()))return;
        if(ended){
            scene.visitor=LifeHistory.NONE;
            scene.pause=0;
        }else scene.pause=m.level().getGameTime()+245;
    }

    static @Nullable Pair topic(Mob m){
        var scene=LIVE.get(m);
        return scene!=null && scene.line>=2 && scene.line<=4 && !scene.answered?scene.topic:null;
    }
    static boolean admit(Mob actor,ServerPlayer p,boolean join){
        var scene=LIVE.get(actor);
        if(topic(actor)==null || scene==null || !near(p,actor)
                || !scene.visitor.equals(LifeHistory.NONE) && !scene.visitor.equals(p.getUUID()))return false;
        var peer=p.level().getEntity(actor.getUUID().equals(scene.lead)?scene.other:scene.lead);
        if(!(peer instanceof Mob mate) || !near(p,mate) || RoadCall.wary(actor,p) || RoadCall.wary(mate,p))return false;
        if(join){
            scene.visitor=p.getUUID();
            scene.pause=p.level().getGameTime()+245;
        }
        return true;
    }

    static @Nullable String suggest(Mob actor,ServerPlayer p,boolean first){
        var scene=LIVE.get(actor);
        if(scene==null || !scene.visitor.equals(p.getUUID()) || !admit(actor,p,false)
                || !(p.level().getEntity(scene.lead) instanceof Mob a)
                || !(p.level().getEntity(scene.other) instanceof Mob b) || !free(a) || !free(b))return null;
        resolve(a,b,scene,first,p);
        scene.line=4;
        scene.next=p.level().getGameTime()+55;
        return scene.topic.line((actor==a?"do_":"answer_")+(first?"a":"b"));
    }

    private static void resolve(Mob lead,Mob peer,Meeting s,boolean first,@Nullable ServerPlayer p){
        if(s.answered)return;
        s.answered=true;
        s.first=first;
        if(p!=null)s.listener=p.getUUID();
        UUID helped=p==null?LifeHistory.NONE:Life.identity(p);
        lead.setAttached(Data.LAST,new Note(s.topic,Life.identity(peer),helped,s.day,first,false));
        peer.setAttached(Data.LAST,new Note(s.topic,Life.identity(lead),helped,s.day,first,false));
        String note=s.topic.line(first?"do_a":"do_b");
        Life.remember(lead,Life.identity(peer),first?CONFIDENCE:RIVAL,note,p,0);
        Life.remember(peer,Life.identity(lead),first?MET:CONFIDENCE,note,p,0);
        if(p!=null){
            Life.remember(lead,helped,first?CONFIDENCE:RIVAL,note,peer,0);
            Life.remember(peer,helped,first?MET:CONFIDENCE,note,lead,0);
            Life.remember(p,Life.identity(lead),HELP,note,peer,0);
            Life.remember(p,Life.identity(peer),MET,note,lead,0);
        }
        WayLife.change(lead);
        WayLife.change(peer);
    }

    static void work(Mob actor,long clock){
        var note=story(actor);
        if(note==null || note.done || Math.floorDiv(clock,24000)<=note.day)return;
        actor.setAttached(Data.LAST,new Note(note.topic,note.peer,note.helped,note.day,note.first,true));
        String result=note.topic.line(note.first?"after_a":"after_b");
        Life.remember(actor,note.peer,KEPT,result,null,0);
        if(!note.helped.equals(LifeHistory.NONE))Life.remember(actor,note.helped,CONFIDENCE,result,null,0);
        WayLife.change(actor);
    }

    private static void tick(ServerLevel l,Mob a,Mob b,Meeting scene){
        long now=l.getGameTime();
        if(!free(a) || !free(b) || WayRole.of(a)!=scene.topic.speaker || WayRole.of(b)!=scene.topic.partner
                || now-scene.began>1590 || now>=scene.nextSafety && (WayLife.inDanger(a,l) || WayLife.inDanger(b,l))){
            depart(l,a);
            return;
        }
        if(scene.nextSafety<=now)scene.nextSafety=now+32;
        if(scene.pause>now){
            var p=l.getServer().getPlayerList().getPlayer(scene.visitor);
            if(p!=null && near(p,a) && near(p,b) && FolkTalk.inConversation(p))return;
            scene.pause=0;
            scene.visitor=LifeHistory.NONE;
        }else if(!scene.visitor.equals(LifeHistory.NONE))scene.visitor=LifeHistory.NONE;
        if(a.distanceToSqr(b)>15 || !a.hasLineOfSight(b)){
            if(now-scene.began>410 || scene.line>0){depart(l,a);return;}
            WayLife.stand(b);
            if(now>=scene.next){
                scene.next=now+28;
                WayLife.walk(a,scene.goal,.52F);
                b.getLookControl().setLookAt(a,25,18);
            }
            return;
        }
        WayLife.stand(a);
        WayLife.stand(b);
        a.getLookControl().setLookAt(b,28,17);
        b.getLookControl().setLookAt(a,30,19);
        if(now<scene.next)return;
        if(scene.line>=6){depart(l,a);return;}
        if(scene.line==4 && !scene.answered)
            resolve(a,b,scene,Life.trait(a,Temperament.Trait.COMPASSION)+Life.trait(b,Temperament.Trait.PATIENCE)>96,null);
        boolean first=scene.line%2==0;
        Mob speaker=first?a:b;
        var role=first?scene.topic.speaker:scene.topic.partner;
        String suffix=scene.line<4?Integer.toString(scene.line):
                (scene.line==4?"do_":"answer_")+(scene.first?"a":"b");
        var words=text(scene.topic.line(suffix));
        String raw=words.getString();
        for(var p:l.getEntitiesOfClass(ServerPlayer.class,speaker.getBoundingBox().inflate(9,4,9))){
            if(!p.isAlive() || !p.hasLineOfSight(speaker) || p.distanceToSqr(speaker)>81
                    || FolkTalk.inConversation(p) || Utterance.listening(p)
                    || scene.line==4 && scene.listener.equals(p.getUUID()))continue;
            String name=WayLife.call(speaker,role);
            if(raw.startsWith("company.wildercord."))p.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(name+"   ").append(words));
            else Aside.to(p,speaker,name,raw,false);
        }
        LocalFolk.greet(speaker,false);
        scene.line++;
        scene.next=now+Math.clamp(raw.length()+38,82,172);
        if(scene.line==2){WayLife.change(a);WayLife.change(b);}
    }
}
