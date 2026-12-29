package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.Comparator;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import dev.wildercord.folk.Aside;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.GarrisonRoll.Task.*;

/**
 * A place beside the watch. A private question goes to the person
 * who chose to walk, not to every player near a visible witness.
 * Carry an account back by hand before the next patrol point.
 */
final class SecondLantern {
    private SecondLantern(){}
    static final int OFFER=0,WALK=1,ASK=2,RETURN_WORD=3,FINISH=4;
    static final int QUIET=0,WET=1,INJURY=2,HELPED=3,RAID=4,SHIFT=5;
    record Round(UUID guest,long until,long since,long seen,int phase,BlockPos from,
                 UUID witness,int story,int paced){
        static final Codec<Round> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("guest").forGetter(Round::guest),
            Codec.LONG.fieldOf("end").forGetter(Round::until),
            Codec.LONG.fieldOf("start").forGetter(Round::since),
            Codec.LONG.fieldOf("together").forGetter(Round::seen),
            Codec.intRange(OFFER,FINISH).fieldOf("phase").forGetter(Round::phase),
            BlockPos.CODEC.fieldOf("from").forGetter(Round::from),
            UUIDUtil.CODEC.fieldOf("source").forGetter(Round::witness),
            Codec.intRange(QUIET,SHIFT).fieldOf("heard").forGetter(Round::story),
            Codec.intRange(0,160).fieldOf("steps").forGetter(Round::paced)
        ).apply(i,Round::new));
        Round then(int stage,long now,BlockPos at,UUID person,int word){
            return new Round(guest,until,now,now,stage,at.immutable(),person,word,0);
        }
        Round walk(long now,int step){
            return new Round(guest,until,since,now,phase,from,witness,story,Math.min(160,paced+step));
        }
        boolean current(long now){
            return now>=since && now>=seen && now<until && now-seen<=234;
        }
        boolean arrived(BlockPos point){
            return paced>=16 && from.distSqr(point)>=25;
        }
        boolean awaitsAnswer(long now,double distanceSquared,boolean visible){
            return phase==OFFER && current(now) && now-since<=132 && visible && distanceSquared<=25;
        }
        boolean holds(long now){
            return (phase==ASK || phase==RETURN_WORD) && now>=since && now-since<240 && current(now);
        }
    }
    static final class Data {
        static final AttachmentType<Round> WALKER=AttachmentRegistry.create(
                Wildercord.id("lantern_watch"),b->b.persistent(Round.CODEC));
        static void init(){}
    }
    static void init(){Data.init();}
    private static void tell(ServerPlayer p,Mob m,String words){
        String name=m instanceof OathholdCitizen c?c.neighbourName():KnightBeat.name(m);
        Aside.to(p,m,name,words,true);
        m.getLookControl().setLookAt(p,31,21);
    }
    private static boolean ready(ServerPlayer p,Mob m){
        return p.level()==m.level() && p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isInvisible()
                && !OathholdLaw.isWanted(p) && !OathholdJustice.isPersecuted(p) && m.isAlive()
                && !p.isPassenger() && !m.isPassenger() && !m.isSleeping();
    }
    private static boolean close(ServerPlayer p,Mob m){
        return ready(p,m) && m.distanceToSqr(p)<=16 && p.hasLineOfSight(m) && m.hasLineOfSight(p);
    }
    private static boolean walking(GarrisonRoll.Task task){
        return task==ROUND || task==INSPECT || task==ESCORT;
    }
    private static void release(Mob m,ServerPlayer p,Round r,String why){
        m.removeAttached(Data.WALKER);
        if(p!=null && p.getUUID().equals(r.guest)){
            boolean nearby=p.level()==m.level() && p.distanceToSqr(m)<=196;
            Knock.finish(p,m);
            if(nearby && !why.isEmpty() && p.isAlive())tell(p,m,why);
        }
    }
    static boolean use(Mob knight,ServerPlayer p,GarrisonRoll.Post post){
        if(post.training() || !p.getMainHandItem().isEmpty() || !close(p,knight))return false;
        var level=(ServerLevel)knight.level();
        long now=level.getGameTime();
        var r=knight.getAttached(Data.WALKER);
        if(r!=null && !r.current(now)){
            release(knight,level.getServer().getPlayerList().getPlayer(r.guest),r,"");r=null;
        }
        if(r!=null && !r.guest.equals(p.getUUID())){
            tell(p,knight,"I've company already. Ask the next patrol.");return true;
        }
        if(p.isSecondaryUseActive()){
            if(r==null)return false;
            release(knight,p,r,r.phase==OFFER?"Another day, then.":"I'll finish up. Take the inside of the road.");
            return true;
        }
        if(!GuardDetail.ready(knight) || !Knock.peaceful(p) || !Knock.free(p,knight))return false;
        var duty=post.plan(level.getOverworldClockTime(),level.isRaining(),knight.getHealth()<knight.getMaxHealth()*.45F);
        if(!walking(duty)){
            var lead=post.mate(post.caller(level.getOverworldClockTime()));
            tell(p,knight,switch(duty){
                case BRIEF,WAKE->"Give us a minute. I need the watch book before we walk.";
                case TRAIN->"Still working on my off hand. Ask "+lead.name()+" to take you along.";
                case TURN_IN,REST,MEAL->"I'm off my feet for a bit. "+lead.name()+" has the keys.";
                default->"I'm holding this corner. "+lead.name()+" has the beat.";
            });
            return true;
        }
        if(r==null){
            long end=now+133;
            var last=Life.history(knight).last(p.getUUID(),TRIP);
            String welcome=last==null?"Ever walked "+post.district()+" at my shoulder?":
                    switch(last.subject()){
                        case "watch_meal"->"Still carrying bread for people who insist they're fine?";
                        case "watch_injury"->"I remember the one we stopped for. Keep an eye out again?";
                        case "watch_raid"->"You're the one who brought word of the attack. Another round?";
                        default->"I kept your side of the street free. Walk again?";
                    };
            knight.setAttached(Data.WALKER,new Round(p.getUUID(),end,now,now,OFFER,knight.blockPosition(),NONE,QUIET,0));
            tell(p,knight,welcome+"  Empty hand to join. Crouch and use to leave.");
            return true;
        }
        if(now-r.since<7)return true;
        switch(r.phase){
            case OFFER->{
                if(!Knock.reserve(p,knight,3460))return true;
                knight.setAttached(Data.WALKER,new Round(r.guest,now+3460,now,now,WALK,knight.blockPosition(),NONE,QUIET,0));
                Life.remember(knight,p,MET,"on_the_beat");
                tell(p,knight,"Take the shop side. I'll watch the road. Stay close until I stop.");
            }
            case ASK->{
                var other=level.getEntity(r.witness);
                if(other instanceof OathholdCitizen c)
                    tell(p,knight,"Crouch and speak to "+c.neighbourName()+". I'll wait here.");
            }
            case RETURN_WORD->{
                String answer=switch(r.story){
                    case HELPED->"Good. You fed them. I'll check back when I come past.";
                    case INJURY->"I'll stand with them a minute. Keep an eye on the street.";
                    case RAID->"Here? Then I'll double back. Don't go ahead of me.";
                    case WET->"Good catch. I'll take the outside where they can see me.";
                    case SHIFT->"I'll keep the way back clear for them. One more stop.";
                    default->"A quiet corner. Best thing you could have told me. On we go.";
                };
                tell(p,knight,answer);
                Life.remember(knight,r.witness,r.story==RAID?DANGER:MET,"watch_word",p,0);
                String visit=switch(r.story){
                    case HELPED->"watch_loaf";
                    case INJURY->"watch_stay";
                    case RAID->"watch_twice";
                    default->"";
                };
                if(!visit.isEmpty())Life.remember(knight,r.witness,PROMISE,visit,p,0);
                var witness=level.getEntity(r.witness);
                if(witness instanceof OathholdCitizen c && c.isAlive() && knight.hasLineOfSight(c) && c.distanceToSqr(knight)<144)
                    knight.getLookControl().setLookAt(c,28,24);
                knight.setAttached(Data.WALKER,r.then(FINISH,now,knight.blockPosition(),r.witness,r.story));
            }
            default->tell(p,knight,r.phase==WALK?"Mind the doorway. Leave room for people coming out.":
                    "Walk with me to the next corner. We're nearly there.");
        }
        return true;
    }
    private static int concern(ServerLevel level,OathholdCitizen c){
        if(c.getHealth()<=c.getMaxHealth()-2)return INJURY;
        var memories=Life.history(c).memories();
        for(int i=memories.size()-1;i>=0;i--){
            var m=memories.get(i);
            if(level.getGameTime()-m.when()>3500 || level.getGameTime()<m.when())continue;
            if(m.what()==HARM || m.what()==RESCUE || m.what()==FRIGHT)return RAID;
        }
        if(level.isRainingAt(c.blockPosition()))return WET;
        if(c.position().distanceToSqr(Vec3.atBottomCenterOf(c.workplace()))>25)return SHIFT;
        return QUIET;
    }
    static boolean interview(OathholdCitizen c,ServerPlayer p){
        if(!p.isSecondaryUseActive() || !c.freeForWork() || !close(p,c))return false;
        long now=c.level().getGameTime();
        var visit=Knock.space(p);
        if(visit.until()<=now || !(c.level() instanceof ServerLevel l)
                || !(l.getEntity(visit.companion()) instanceof Mob k) || !KnightBeat.posted(k))return false;
        var r=k.getAttached(Data.WALKER);
        if(r==null || r.phase!=ASK || !r.guest.equals(p.getUUID()) || !r.witness.equals(c.getUUID())
                || !r.holds(now) || !GuardDetail.ready(k) || k.distanceToSqr(c)>196 || !ready(p,k))return false;
        int fact=concern(l,c);
        var held=p.getMainHandItem();
        if(fact==INJURY && net.minecraft.world.item.ItemStack.isSameItemSameComponents(held,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD))){
            held.consume(1,p);
            c.heal(3);
            fact=HELPED;
            Life.remember(c,p.getUUID(),FED,"watch_meal",k,1);
            l.playSound(null,c.blockPosition(),net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(),
                    net.minecraft.sounds.SoundSource.NEUTRAL,.33F,1.18F);
        }else if(!held.isEmpty())return false;
        String answer=switch(fact){
            case HELPED->"I thought I could hold out till supper. Thank you. Tell the watch I'll manage now.";
            case INJURY->"It hurts more than I let on. Ask them to wait with me a moment.";
            case WET->"That rain's blown under the eaves again. You can't see the carts till they're on you.";
            case RAID->"I was there when it happened. Would you ask the watch to pass this way twice?";
            case SHIFT->"I'm away from my post. Keep the way clear for me, please.";
            default->Life.trait(c,dev.wildercord.folk.Temperament.Trait.PLAYFULNESS)>59?
                    "You can put me down for loitering. I've been standing here thinking about pie.":
                    "Nothing to report here. Tell them I like seeing the same face come round again.";
        };
        tell(p,c,answer+"  Bring word back to "+KnightBeat.name(k)+".");
        Life.remember(c,p,MET,"roadside_question");
        k.setAttached(Data.WALKER,r.then(RETURN_WORD,now,k.blockPosition(),c.getUUID(),fact));
        return true;
    }
    static boolean stride(Vec3 old,Vec3 at){
        if(old==null)return false;
        double change=old.distanceToSqr(at);
        return change>=.017 && change<=11;
    }
    static boolean follow(Mob k,ServerLevel l,long now,GarrisonRoll.Task activity,int step){
        var r=k.getAttached(Data.WALKER);
        if(r==null)return false;
        var p=l.getServer().getPlayerList().getPlayer(r.guest);
        if(!r.current(now) || !walking(activity) || p!=null && (!ready(p,k) || p.distanceToSqr(k)>38*38 ||
                !Knock.free(p,k))){
            release(k,p,r,r.phase==OFFER?"":"That's as far as we go today. I'll keep the keys.");
            return false;
        }
        if(r.phase==OFFER){
            // Give a walker a chance to answer an invitation while the
            // patrol is moving. Danger and shift changes still win.
            if(p==null || !r.awaitsAnswer(now,p.distanceToSqr(k),k.hasLineOfSight(p))){
                release(k,p,r,"");return false;
            }
            return true;
        }
        if(now%6==Math.floorMod(k.getId(),6) && p!=null && p.distanceToSqr(k)<12*12 && k.hasLineOfSight(p)){
            // Standing still beside the same doorway is not a walk.
            r=r.walk(now,step);
            k.setAttached(Data.WALKER,r);
        }
        if(r.phase==ASK || r.phase==RETURN_WORD){
            var person=l.getEntity(r.witness);
            if(!r.holds(now) || person==null || !person.isAlive() || person.distanceToSqr(k)>196){
                if(p!=null && k.distanceToSqr(p)<144)tell(p,k,"They've had enough questions. Let's move on.");
                k.setAttached(Data.WALKER,r.then(FINISH,now,k.blockPosition(),NONE,QUIET));
                return false;
            }
        }
        return r.holds(now);
    }
    /** The return belongs to the knight. The player need not be online.
     * Use a witnessed concern, never promote a rumour to a conviction.
     * An interruption discards the conversation, not the obligation. */
    record Check(UUID who,long began,long appointment,int word){
        static int kind(String subject){
            return switch(subject){
                case "watch_loaf"->HELPED;
                case "watch_stay"->INJURY;
                case "watch_twice"->RAID;
                default->QUIET;
            };
        }
        static boolean owed(LifeHistory history,LifeHistory.Memory m,long now){
            if(m.what()!=PROMISE || kind(m.subject())==QUIET || now<m.when())return false;
            if(history.last(m.other(),PROMISE)!=m)return false;
            var closed=history.last(m.other(),KEPT);
            return (closed==null || closed.when()<m.when()) && (kind(m.subject())==INJURY || now-m.when()>=196);
        }
        static Check nearby(Mob k,ServerLevel l,long now){
            var history=Life.history(k);
            var walker=k.getAttached(Data.WALKER);
            for(int i=history.memories().size()-1;i>=0;i--){
                var m=history.memories().get(i);
                if(!owed(history,m,now) || !(l.getEntity(m.other()) instanceof OathholdCitizen c))continue;
                int word=kind(m.subject());
                if(walker!=null && (walker.phase!=FINISH || word!=INJURY || !walker.witness.equals(m.other())))continue;
                if(!available(k,c))continue;
                var visit=new Check(m.other(),now,m.when(),word);
                visit.address(l,k,KnightBeat.name(k),switch(word){
                    case RAID->"Back round again. Have you seen them since?";
                    case INJURY->"Easy. Take a breath. I'll stand here with you.";
                    default->"I said I'd look in. Did the bread help?";
                });
                return visit;
            }
            return null;
        }
        private static boolean available(Mob k,OathholdCitizen c){
            return c.isAlive() && !c.isSleeping() && c.freeForWork() && k.distanceToSqr(c)<=100 &&
                Math.abs(k.getY()-c.getY())<=2.25 && k.hasLineOfSight(c) && c.hasLineOfSight(k);
        }
        private void address(ServerLevel l,Mob m,String name,String line){
            for(var p:l.getEntitiesOfClass(ServerPlayer.class,m.getBoundingBox().inflate(10,4,10)))
                if(!p.isSpectator() && p.hasLineOfSight(m))Aside.to(p,m,name,line,false);
        }
        boolean visit(Mob k,ServerLevel l,long now){
            if(now<began || now-began>158 || !(l.getEntity(who) instanceof OathholdCitizen c)
                    || !available(k,c))return false;
            var last=Life.history(k).last(who,PROMISE);
            if(last==null || last.when()!=appointment)return false;
            k.getLookControl().setLookAt(c,29,22);c.getLookControl().setLookAt(k,31,18);
            if(now-began<(word==INJURY?103:59))return true;
            boolean hurt=c.getHealth()<=c.getMaxHealth()-2;
            var threat=Life.history(c).memories().stream().anyMatch(e->e.when()>appointment && (e.what()==HARM || e.what()==FRIGHT));
            String answer=switch(word){
                case RAID->threat?"Something's frightened me since. Please keep coming this way.":
                    "No, it's been quiet since. I knew that step was yours.";
                case INJURY->hurt?"It still hurts. Thank you for staying. I'll rest a little longer.":
                    "There. The shaking's stopped. You can go on.";
                default->hurt?"Enough to get me through. You remembered.":
                    "A full stomach and a familiar face. Both helped.";
            };
            address(l,c,c.neighbourName(),answer);
            String result=word==RAID?"watch_returned":word==INJURY?"watch_stayed":"watch_checked";
            Life.remember(k,c,KEPT,result);
            Life.remember(c,k,HELP,result);
            return false;
        }
    }
    static int stop(Mob k,ServerLevel l,long now){
        var r=k.getAttached(Data.WALKER);
        if(r==null || !r.current(now) || r.phase==OFFER || r.holds(now) || !r.arrived(k.blockPosition()))return 0;
        var p=l.getServer().getPlayerList().getPlayer(r.guest);
        if(p==null || !ready(p,k) || k.distanceToSqr(p)>64 || !k.hasLineOfSight(p))return 0;
        if(r.phase==WALK){
            var c=l.getEntitiesOfClass(OathholdCitizen.class,k.getBoundingBox().inflate(10,2,10),
                a->a.freeForWork() && a.isAlive() && !a.isBaby() && a.distanceToSqr(k)<=100 && k.hasLineOfSight(a)
                    && a.hasLineOfSight(p) && a.distanceToSqr(p)<196).stream()
                .min(Comparator.comparingDouble(a->a.distanceToSqr(k)+(a.getHealth()<=a.getMaxHealth()-2?0:104))).orElse(null);
            if(c==null){
                k.setAttached(Data.WALKER,r.then(FINISH,now,k.blockPosition(),NONE,QUIET));
                tell(p,k,l.isRainingAt(k.blockPosition())?"Everyone's out of the rain. Watch the next bend.":
                    "No one here. Keep an eye on the far end till the next bend.");
                return 0;
            }
            k.setAttached(Data.WALKER,r.then(ASK,now,k.blockPosition(),c.getUUID(),QUIET));
            k.getLookControl().setLookAt(c,29,20);
            c.getLookControl().setLookAt(k,24,22);
            tell(p,c,Life.history(c).last(k.getUUID(),MET)!=null?
                "Back this way already?":"Who's walking with you today?");
            tell(p,k,"A friend.  Crouch and ask "+c.neighbourName()+
                (concern(l,c)==INJURY?". Empty hand or a plain loaf.":" with an empty hand."));
            Life.remember(c,k,MET,"roadside");
            return 1;
        }
        if(r.phase!=FINISH)return 0;
        String key=switch(r.story){
            case INJURY->"watch_injury";
            case HELPED->"watch_meal";
            case RAID->"watch_raid";
            default->r.witness.equals(NONE)?"watch_empty":"watch_full";
        };
        Life.remember(k,p.getUUID(),TRIP,key,null,0);
        Life.remember(p,k.getUUID(),TRIP,key,null,0);
        release(k,p,r,r.story==RAID?"I'll go back and check on them. You take the dry way home.":
                "Here we part. It's easier to hear a quiet voice when someone's watching your back.");
        return r.story==RAID?3:2;
    }
}
