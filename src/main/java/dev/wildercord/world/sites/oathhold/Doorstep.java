package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static java.lang.Math.*;

/** Local encounters use the end of the existing walk to a neighbour.
 * No city scan, loaded-chunk ticket or substitute crowd. The two actors
 * share the transient turn. A public exchange can become a private one
 * or a dated breakfast round. Each person carries their own obligations. */
final class Doorstep {
    private final OathholdCitizen me;
    private @Nullable Talk talk;
    private @Nullable TwoLoaves parcel;
    @Nullable RailRubbing rubbing;
    private int strokes;
    private long packingUp;
    private long lastStroke;
    private boolean resumeStroke;
    private boolean voice;
    private long quietUntil,offeredAt;
    private int recent;
    private static final int CHECK=5,MAX_LINE=135;
    static final int FOUR_TURNS=4*(MAX_LINE+CHECK)+CHECK;
    private long lastGift=Long.MIN_VALUE;
    private boolean greeted;
    final ShortRoad stroll;

    private static void pair(OathholdCitizen a,OathholdCitizen b,boolean bread,long t){
        a.doorstep(BreadPass.cue(b.getId(),t,bread?BreadPass.Turn.OFFER:BreadPass.Turn.SPEAK));
        b.doorstep(BreadPass.cue(a.getId(),t,bread?BreadPass.Turn.ACCEPT:BreadPass.Turn.LISTEN));
    }
    private void release(@Nullable Doorstep other){
        long cue=me.doorstep();
        if(other!=null && BreadPass.matched(cue,other.me.doorstep(),me.getId(),other.me.getId()))
            other.me.doorstep(0);
        me.doorstep(0);
    }
    // A look can continue between turns. The host and courier stay at
    // their own feet through the exchange, including the recovery.
    private void face(OathholdCitizen peer){
        var delta=peer.position().subtract(me.position());
        me.day().feet.look(delta.x,delta.z,.43F);
        me.getLookControl().setLookAt(peer,32,19);
    }
    private boolean handover(ServerLevel level,long cue){
        if(!BreadPass.passing(cue))return false;
        int age=BreadPass.age(cue,now());
        var peer=level.getEntity(BreadPass.other(cue)) instanceof OathholdCitizen p?p:null;
        var home=peer==null?null:peer.day().door();
        if(age>=BreadPass.END || home==null || !BreadPass.matched(cue,peer.doorstep(),me.getId(),peer.getId())
            || !safe() || !home.safe() || !me.freeForWork() || !peer.freeForWork()
            || !BreadPass.inReach(peer.position().subtract(me.position())) || !me.hasLineOfSight(peer)){
            release(home);
            return false;
        }
        face(peer);
        if(age==BreadPass.CONTACT && BreadPass.turn(cue)==BreadPass.Turn.OFFER){
            if(parcel==null || !parcel.carrying() || !parcel.round(sky()) ||
                !parcel.opposite(home.parcel,me.getUUID(),peer.getUUID()) || !deliver(home))release(home);
        }
        return true;
    }

    Doorstep(OathholdCitizen who){me=who;stroll=new ShortRoad(who);}
    void load(ValueInput in){
        stroll.load(in);
        rubbing=in.read("RailDrawing",RailRubbing.CODEC).orElse(null);
        strokes=in.getIntOr("GraphitePass",0);
        lastStroke=in.getLongOr("GraphiteTime",0);
        resumeStroke=rubbing!=null && strokes>0;
        parcel=in.read("BreakfastRound",TwoLoaves.CODEC).orElse(null);
        quietUntil=in.getLongOr("QuietDoor",0);
        recent=in.getIntOr("LastExchange",0);
        offeredAt=in.getLongOr("SentWord",0);
        greeted=in.getBooleanOr("ThankedSponsor",false);
        lastGift=in.getLongOr("TableGift",Long.MIN_VALUE);
    }
    void save(ValueOutput out){
        stroll.save(out);
        if(rubbing!=null){
            out.store("RailDrawing",RailRubbing.CODEC,rubbing);
            if(strokes>0 && strokes<LowBank.STROKES && rubbing.stage()==RailRubbing.AGREED &&
               rubbing.artist().equals(me.getUUID()) && PostNews.atPost(me)){
                out.putInt("GraphitePass",strokes);
                out.putLong("GraphiteTime",lastStroke);
            }
        }
        if(parcel!=null)out.store("BreakfastRound",TwoLoaves.CODEC,parcel);
        if(quietUntil!=0)out.putLong("QuietDoor",quietUntil);
        if(recent!=0)out.putInt("LastExchange",recent);
        if(offeredAt!=0)out.putLong("SentWord",offeredAt);
        if(greeted)out.putBoolean("ThankedSponsor",true);
        if(lastGift!=Long.MIN_VALUE)out.putLong("TableGift",lastGift);
    }
    private long now(){return me.level().getGameTime();}
    private long sky(){return me.level().getOverworldClockTime();}
    private long day(){return floorDiv(sky(),CityHours.DAY);}
    private boolean safe(){
        return me.ordinary() && Knock.peaceful(me) && !me.calledOut() && me.guardCue()==0
            && !me.isTrading() && !me.isBaby() && me.getHealth()>=me.getMaxHealth()*.48F;
    }
    boolean openTo(ServerPlayer p){
        return safe() && stroll.privateTo(p) && me.willing(p) && Knock.peaceful(p) && !OathholdLaw.isWanted(p)
            && (talk==null || talk.seat==null || talk.seat.equals(p.getUUID()));
    }
    boolean thanked(){return greeted;}
    void thank(){greeted=true;}
    boolean gifted(){return lastGift>=day();}
    void gave(){lastGift=day();}
    TwoLoaves arrangement(){return parcel;}
    boolean spare(){
        return parcel!=null && parcel.active() && parcel.carrying();
    }
    boolean avoid(long sky){
        return parcel!=null && parcel.state()==TwoLoaves.AVOIDING && parcel.carrying() && parcel.recent(sky);
    }
    private void refresh(long sky){
        if(parcel==null)return;
        var old=parcel;
        parcel=old.advance(sky);
        if(old.active() && parcel.state()==TwoLoaves.MISSED){
            Life.remember(me,old.other(),old.carrying()?REFUSED:FORGOT,"empty cloth",null,0);
        }
    }
    boolean shore(Task task,long sky){
        if(!RailRubbing.hour(sky) || !safe() || stroll.busy() || parcel!=null && parcel.active()
            || me.day().fatigue()>=85 || task==Task.SLEEP || task.food() || task==Task.WASH ||
            task==Task.DRESS || task==Task.SHELTER || task==Task.RECOVER && me.day().fatigue()>78)return false;
        if(talk!=null)return talk.bank!=null;
        if(now()<packingUp)return true;
        boolean trip=rubbing==null || rubbing.belongs(me.day().home().post,me.getUUID())
            && rubbing.nextVisit(sky) && (rubbing.stage()==RailRubbing.READY || me.day().home().post==RailRubbing.LANDING);
        return trip && (me.day().road()!=0 || RailRubbing.canStart(sky));
    }
    boolean desk(Task task){
        return rubbing!=null && rubbing.work(me.getUUID(),task,me.day().fatigue(),me.day().hunger())
            && safe() && talk==null && !stroll.busy() && (parcel==null || !parcel.active());
    }
    private void sketch(long t){
        if(rubbing==null || rubbing.stage()!=RailRubbing.AGREED || !rubbing.artist().equals(me.getUUID()))return;
        // Strokes only count on deck with both hands free. An elapsed
        // day alone never supplies the drawing or fulfils a promise.
        // Wait for the first path and ground sample after reloading.
        // Never infer a walk, a visit or knowledge of the return.
        if(resumeStroke && me.tickCount<=3 && !me.onGround())return;
        boolean resume=resumeStroke;
        resumeStroke=false;
        if(talk!=null || !safe() || !me.freeForWork() || !LowBank.isCrew(me)
            || !PostNews.atPost(me) || !me.onGround() || !resume && me.day().goal()!=Task.DUTY){
            if(strokes>0 && LowBank.paper(me)>2)LowBank.paper(me,0);
            strokes=0;
            return;
        }
        if(resume)strokes=rubbing.continued(me.getUUID(),strokes,lastStroke,t);
        else if(lastStroke!=t-1)strokes=0;
        if(me.day().goal()!=Task.DUTY && strokes!=LowBank.STROKES-1){strokes=0;return;}
        strokes++;
        lastStroke=t;
        if(strokes<LowBank.STROKES && (strokes==1 || resume))LowBank.paper(me,LowBank.pass(t-strokes+1,rubbing.box()));
        if(strokes==LowBank.STROKES){
            LowBank.paper(me,0);
            strokes=0;
            rubbing=rubbing.drawn(me.getUUID());
            Life.remember(me,rubbing.owner(),TRAINED,rubbing.subject(),null,0);
        }
    }
    Task adjust(Task ordinary,long sky){
        if(parcel==null || !parcel.active())return ordinary;
        refresh(sky);
        if(!parcel.round(sky) || !safe() || ordinary.food() || ordinary==Task.SLEEP ||
            ordinary==Task.WASH || ordinary==Task.DRESS || ordinary==Task.RECOVER && me.day().fatigue()>=85)return ordinary;
        return parcel.carrying()?Task.VISIT:Task.DUTY;
    }

    /** Never keep another entity alive because it was once seen here. */
    private static final class Talk {
        final UUID out,home;
        final long ticket,started,meet;
        final int topic,span;
        @Nullable LowBank bank;
        int part;
        long next;
        UUID seat;
        long until;
        Talk(UUID out,UUID home,long ticket,long when,long meet,int topic,int span){
            this.out=out;this.home=home;this.ticket=ticket;started=when;next=when;this.meet=meet;
            this.topic=topic;this.span=span;
        }
        UUID other(UUID id){return id.equals(out)?home:out;}
    }
    private @Nullable OathholdCitizen find(UUID id){
        if(!(me.level() instanceof ServerLevel l) || !(l.getEntity(id) instanceof OathholdCitizen pal)
            || pal.distanceToSqr(me)>15 || !me.hasLineOfSight(pal))return null;
        return pal;
    }
    private boolean bound(long sky){return parcel!=null && parcel.recent(sky);}
    boolean talking(){return talk!=null;}
    /** A busy speaker can still be receiving the original visitor.
     * Both ends must own the same live turn, not just have talk cues. */
    boolean receiving(OathholdCitizen visitor){
        if(talk==null || !talk.home.equals(me.getUUID()) || !talk.out.equals(visitor.getUUID()))return false;
        var guest=visitor.day().door();
        return guest!=null && guest.talk==talk && safe() && guest.safe() &&
            !me.isOnFire() && me.hurtTime==0 && !me.isSleeping() && !me.isPassenger() &&
            me.day().goal()==Task.DUTY && me.day().relief==null && PostNews.atPost(me) &&
            me.hasLineOfSight(visitor);
    }
    void leaveMarket(ServerLevel level,UUID counter){
        if(talk==null || !talk.out.equals(me.getUUID()) || !talk.home.equals(counter))return;
        var host=level.getEntity(counter) instanceof OathholdCitizen friend?friend.day().door():null;
        end(host!=null && host.talk==talk?host:null);
    }
    long stamp(){
        if(stroll.busy())return stroll.signature();
        if(talk!=null)return talk.ticket^(31L*talk.part)^(talk.bank==null?0:talk.bank.stamp());
        long sketch=rubbing==null?0:rubbing.ticket()^(73L*rubbing.stage());
        return parcel==null?sketch:sketch^parcel.ticket()^(113L*parcel.state());
    }
    void arrive(OathholdCitizen host){
        if(!safe() || !host.ordinary() || me.day().hours()==null || host.day().hours()==null)return;
        var door=host.day().door();
        if(door==null || !door.safe() || me.distanceToSqr(host)>12.25 || !me.hasLineOfSight(host))return;
        long t=now(),sky=sky();
        if(stroll.busy() || door.stroll.busy() || talk!=null || door.talk!=null || me.doorstep()!=0 || host.doorstep()!=0)return;
        refresh(sky);door.refresh(sky);
        if(parcel!=null && parcel.carrying() && parcel.round(sky) && parcel.opposite(door.parcel,me.getUUID(),host.getUUID())){
            if(me.freeForWork() && host.freeForWork() && BreadPass.inReach(host.position().subtract(me.position()))
                && TwoLoaves.slot(me.getInventory(),false)>=0 && TwoLoaves.slot(host.getInventory(),true)>=0){
                pair(me,host,true,t);
                face(host);door.face(me);
            }
            return;
        }
        if(!me.freeForWork() || !host.freeForWork())return;
        boolean promised=rubbing!=null && rubbing.display(me.getUUID(),host.getUUID(),door.rubbing,sky);
        if((t<quietUntil || t<door.quietUntil) && !promised)return;
        var clock=me.day().hours();
        var mood=Life.toward(me,host.getUUID());
        if(mood.fear()>15 || mood.resentment()>12 || Life.toward(host,me.getUUID()).resentment()>12)return;
        // A passing greeting while the host is walking back must not
        // spend the conversation slot for the next four minutes.
        if(RailRubbing.canStart(sky) && (promised || rubbing==null && door.rubbing==null)
            && LowBank.pair(me,host) && !host.day().waitingAtRail())return;
        if(RailRubbing.address(me.day().home().post) && me.day().goal()==Task.VISIT && host.day().goal()==Task.DUTY
            && !bound(sky) && !door.bound(sky) && PostNews.atPost(host)){
            long key=me.getRandom().nextLong();
            var bank=LowBank.begin(me,host,key,sky);
            if(bank!=null){
                talk=door.talk=new Talk(me.getUUID(),host.getUUID(),key,t,-1,3,0);
                talk.bank=bank;
                quietUntil=door.quietUntil=t+2100;
                return;
            }
        }
        if(promised)return;
        int span=TwoLoaves.allowance(me.day().home().visit.last());
        long meet=bound(sky) || door.bound(sky)?-1:TwoLoaves.fit(clock,host.day().hours(),sky,span);
        int salt=CityHours.mix(clock.salt(sky)^host.getUUID().hashCode());
        int job=host.archetype().ordinal();
        int topic=choose(salt,meet>=0,job,door.recent,host.day().hunger(),Life.trait(me,COMPASSION));
        if(topic==2 && (!me.day().canPay() || Life.toward(host,me.getUUID()).fear()>9))topic=1;
        quietUntil=t+5040;door.quietUntil=t+4570;
        recent=door.recent=1+topic+job*3;
        talk=door.talk=new Talk(me.getUUID(),host.getUUID(),me.getRandom().nextLong(),t,meet,topic,span);
    }
    static int choose(int salt,boolean offer,int job,int last,int hunger,int compassion){
        if(offer && last!=job*3+3 && (hunger>60 || floorMod(salt,100)<12+compassion/3))return 2;
        int a=(salt>>>7)&1;
        return last==job*3+a+1?1-a:a;
    }

    private void park(){
        if(voice && Utterance.speaking(me))Utterance.stop(me);
        voice=false;
        LowBank.paper(me,0);
    }
    private void end(@Nullable Doorstep other){
        if(talk!=null && talk.bank!=null){
            park();
            if(other!=null && other.talk==talk)other.park();
        }
        release(other);
        if(other!=null && other.talk==talk)other.talk=null;
        talk=null;
    }
    void tick(ServerLevel l){
        long t=now();
        if(voice){
            Utterance.tick(me);
            if(!Utterance.speaking(me))voice=false;
        }
        if(rubbing!=null)sketch(t);
        if(stroll.busy()){
            stroll.check(l);
            if(stroll.busy())return;
        }
        if(handover(l,me.doorstep()))return;
        if(talk==null){
            if((t+me.getId())%79==0){
                refresh(sky());
                if(parcel==null || !parcel.active()){
                    if(parcel==null || parcel.state()!=TwoLoaves.GIVEN || t>=offeredAt){
                        stroll.notice(l);
                    }
                }
            }
            return;
        }
        // Speaker and listener check each other. Only the visitor
        // advances the conversation, even if their ids tick in reverse.
        var a=talk;
        if((t+me.getId())%CHECK!=0)return;
        var other=find(a.other(me.getUUID()));
        Doorstep pal=other==null?null:other.day().door();
        if(pal==null || pal.talk!=a || t-a.started>1820 || t<a.started || !safe() || !pal.safe()){
            end(pal);return;
        }
        if(a.seat!=null){
            if(t<a.until && l.getEntity(a.seat) instanceof ServerPlayer p &&
                (FolkTalk.listening(p,me) || FolkTalk.listening(p,other)) &&
                p.distanceToSqr(me)<36 && p.distanceToSqr(other)<36 && Knock.peaceful(p)){
                me.getLookControl().setLookAt(p,32,19);return;
            }
            a.seat=null;
            a.next=t+34;
        }
        if(!me.freeForWork() || !other.freeForWork())return;
        if(!a.out.equals(me.getUUID()))return;
        face(other);
        pal.face(me);
        if(t<a.next || Utterance.speaking(me) || Utterance.speaking(other))return;
        if(a.bank!=null){
            turn(l,pal,a,t);
            return;
        }
        if(a.part==4){
            if(a.topic==2){
                if(agree(pal,a,LifeHistory.NONE)){
                    speak(me,other,"I'll be here at "+parcel.hour()+". Save me a corner to lean on.");
                }
            }else if(a.topic==1 && Life.trait(me,PLAYFULNESS)>61){
                Life.remember(other,me,SHARED,"doorstep joke");
                Life.remember(me,other,SHARED,"doorstep joke");
            }
            end(pal);return;
        }
        int beat=a.part++;
        var speaker=(beat&1)==1?me:other;
        var listener=speaker==me?other:me;
        String words=a.topic==2?roundLine(beat,other.day().hunger(),Life.trait(other,PRIDE)):
            DayBook.of(other.archetype()).line(a.topic,beat);
        pair(speaker,listener,false,t);
        speak(speaker,listener,words);
        a.next=t+clamp(words.length()+29,64,MAX_LINE);
    }
    private void turn(ServerLevel l,Doorstep pal,Talk a,long tick){
        var bank=a.bank;
        if(bank==null)return;
        if(a.part==bank.length()){
            if(bank.returning && bank.deliver(me,pal.me)){
                // Lay both copies out for a moment. A player looking
                // at the work shouldn't have to chase a departing pair.
                packingUp=pal.packingUp=tick+247;
            }
            end(pal);
            return;
        }
        if(bank.question(a.part) && !bank.commit(me,pal.me,null,false)){end(pal);return;}
        var visitor=LowBank.witness(l,pal.me);
        var id=bank.part(a.part++,visitor!=null);
        boolean maker=LowBank.carpenter(id);
        var speaker=maker?this:pal;
        var listener=maker?pal:this;
        pair(speaker.me,listener.me,false,tick);
        LowBank.paper(me,bank.prop()?2:1);
        int length=LowBank.read(id,speaker.me,listener.me,visitor,Utterance.QUIET);
        if(length>0)speaker.voice=true;
        else{
            String line=LowBank.words(id);
            speak(speaker.me,listener.me,line);
            length=clamp(line.length()+29,64,MAX_LINE);
        }
        a.next=tick+length+(bank.question(a.part)?234:10);
    }
    boolean chooseDrawing(ServerPlayer p){return seated(p) && talk.bank!=null && talk.bank.question(talk.part);}
    String chooseDrawing(ServerPlayer p,boolean box){
        var pal=partner(p);
        if(pal==null || !chooseDrawing(p))return "Let's come back to that when we're both here.";
        var guest=talk.out.equals(me.getUUID())?this:pal;
        var host=guest==this?pal:this;
        if(!talk.bank.commit(guest.me,host.me,p,box))return "We've decided how to do it already.";
        left(p);
        return (box?"The little box goes in.":"Just the marks on the rail.")+
            " Come back here tomorrow before sunset. We'll have a spare for you.";
    }
    boolean hasDrawing(ServerPlayer p){
        return rubbing!=null && LowBank.isCrew(me) && rubbing.helped(p.getUUID())
            && rubbing.belongs(me.day().home().post,me.getUUID());
    }
    // Corin keeps the spare. While the two are still together Matthias
    // can take it from him. They check the very same copy at handoff.
    private @Nullable Doorstep keeper(ServerPlayer p){
        if(!hasDrawing(p) || talk!=null)return null;
        if(rubbing.offer(me.getUUID(),p.getUUID()))return this;
        if(!rubbing.artist().equals(me.getUUID()) || rubbing.stage()!=RailRubbing.SEEN)return null;
        var owner=find(rubbing.owner());
        if(owner==null || !LowBank.pair(me,owner) || me.distanceToSqr(owner)>6.25 ||
            !owner.hasLineOfSight(me) || !p.hasLineOfSight(owner) || !owner.freeForWork())return null;
        var other=owner.day().door();
        return other!=null && other.talk==null && other.openTo(p) && other.hasDrawing(p)
            && rubbing.matches(other.rubbing) && other.rubbing.offer(owner.getUUID(),p.getUUID())?other:null;
    }
    boolean canShare(ServerPlayer p){return keeper(p)!=null;}
    String drawing(ServerPlayer p,boolean take){
        if(!hasDrawing(p))return "We were talking about the flood.";
        if(!take)return rubbing.news(me.getUUID());
        var keeper=keeper(p);
        if(keeper==null)return "Corin took the papers with him. You'll find him at the landing.";
        if(!openTo(p) || !p.hasLineOfSight(me) || !me.hasLineOfSight(p) ||
            p.level()!=me.level() || p.distanceToSqr(me)>36 || p.isInvisible() || !(me.level() instanceof ServerLevel level))
            return "Come closer and I'll pass you the drawing.";
        if(!RailPortrait.give(level,me.getBlockX(),me.getBlockZ(),rubbing.box(),p.getInventory()))
            return "Make room for the paper. I'll keep it flat for you.";
        keeper.rubbing=keeper.rubbing.given(keeper.me.getUUID(),p.getUUID());
        Life.remember(p,me,GIFT,rubbing.subject());
        Life.remember(keeper.me,p,RETURN,rubbing.subject());
        String key=keeper==this?"unfold":"thanks";
        voice=LowBank.read(key,me,p,null,Utterance.PRIVATE)>0;
        var neighbour=level.getEntity(rubbing.artist());
        if(neighbour instanceof OathholdCitizen artist && artist.distanceToSqr(me)<9 &&
            (artist==me || artist.hasLineOfSight(me)))Life.remember(artist,p,RETURN,rubbing.subject());
        return LowBank.words(key);
    }
    static String roundLine(int i,int hunger,int pride){
        return switch(i){
            case 0->hunger>60?"My stomach's so loud I thought somebody had knocked.":"Will you be passing here after breakfast?";
            case 1->"I can be. Are you going to eat at your post again?";
            case 2->pride>57?"Don't fuss. I can get through a shift on tea.":"I could use a loaf to put away. My break goes so quickly.";
            case 3->"I'll buy two when I go for mine. You can talk to me while we eat.";
            default->throw new IllegalArgumentException();
        };
    }
    private static void speak(OathholdCitizen who,OathholdCitizen to,String words){
        if(!(who.level() instanceof ServerLevel level))return;
        for(var p:level.players()){
            if(p.distanceToSqr(who)>81 || p.isSpectator() || FolkTalk.inConversation(p) ||
                Utterance.listening(p) || !p.hasLineOfSight(who))continue;
            Aside.to(p,who,who.neighbourName(),words,false);
        }
        to.getLookControl().setLookAt(who,42,25);
    }
    private boolean agree(Doorstep host,Talk a,UUID sponsor){
        long sky=sky();
        if(a.topic!=2 || a.meet<=sky || host.talk!=a || talk!=a || !a.out.equals(me.getUUID())
            || !a.home.equals(host.me.getUUID()) || !safe() || !host.safe()
            || !me.hasLineOfSight(host.me) || me.distanceToSqr(host.me)>15
            || bound(sky) || host.bound(sky))return false;
        int state=TwoLoaves.DUE;
        parcel=new TwoLoaves(a.home,host.me.neighbourName(),a.ticket,true,sky,a.meet,a.span,state,sponsor);
        host.parcel=new TwoLoaves(a.out,me.neighbourName(),a.ticket,false,sky,a.meet,a.span,state,sponsor);
        greeted=host.greeted=false;
        Life.remember(host.me,me,PROMISE,"bread round");
        return true;
    }
    private boolean deliver(Doorstep host){
        if(!TwoLoaves.transfer(me.getInventory(),host.me.getInventory()))return false;
        parcel=parcel.close(TwoLoaves.GIVEN);host.parcel=host.parcel.close(TwoLoaves.GIVEN);
        Life.remember(host.me,me,KEPT,"bread round");
        Life.remember(me,host.me,SHARED,"bread round");
        if(!parcel.sponsor().equals(LifeHistory.NONE))
            Life.remember(host.me,parcel.sponsor(),HELP,"paid bread",me,1);
        quietUntil=host.quietUntil=now()+3400;
        host.offeredAt=now()+480;
        speak(host.me,me,parcel.meet()-parcel.agreed()>CityHours.DAY+16000?
            "I thought you'd forgotten. Come lean here. I'll break it.":"You did bring it! Here, you have the heel. It's still warm.");
        return true;
    }

    String previousCarrier(ServerPlayer p){
        return parcel!=null && parcel.state()==TwoLoaves.GIVEN && !parcel.carrying() &&
            parcel.sponsor().equals(p.getUUID())?parcel.name():"";
    }
    private @Nullable Doorstep partner(ServerPlayer p){
        if(talk==null || !openTo(p))return null;
        var o=find(talk.other(me.getUUID()));
        if(o==null || o.distanceToSqr(p)>36 || !o.hasLineOfSight(p) || !o.ordinary() || !o.freeForWork())return null;
        var b=o.day().door();
        return b!=null && b.talk==talk && b.safe()?b:null;
    }
    String ask(ServerPlayer p){
        var b=partner(p);
        if(b==null)return "They've had to move on. Ask again when we're together.";
        if(talk.bank!=null && !talk.bank.question(talk.part))
            return talk.bank.returning?"Here, let us lay it out first.":"A moment. Let us finish the story.";
        var rel=Life.toward(b.me,p.getUUID());
        if(rel.fear()>8 || rel.resentment()>10 ||
            Life.trait(b.me,INDEPENDENCE)>83 && rel.familiarity()==0 && talk.topic!=2)
            return "Could you leave us to it? You can find me at work later.";
        talk.seat=p.getUUID();talk.until=now()+587;
        if(talk.bank!=null)return "Corin stood on a box when they marked his height on the old rail. Should we show the box on the copy?";
        if(talk.topic==2){
            var host=talk.home.equals(me.getUUID())?me:b.me;
            var courier=host==me?b.me:me;
            return courier.neighbourName()+" can bring bread to "+host.neighbourName()+
                "'s post at "+CityHours.clock(floorMod(talk.meet,CityHours.DAY))+". Would you mind weighing in?";
        }
        int turn=max(0,talk.part-1);
        var resident=talk.home.equals(me.getUUID())?me:b.me;
        String words=DayBook.of(resident.archetype()).line(talk.topic,turn);
        return (turn%2==0?resident:resident==me?b.me:me).neighbourName()+" was saying, “"+words+"”";
    }
    boolean seated(ServerPlayer p){
        return talk!=null && p.getUUID().equals(talk.seat) && talk.until>now();
    }
    boolean offer(ServerPlayer p){return seated(p) && talk.topic==2;}
    static final String PEAR="guarding the pear";
    boolean savePear(){
        if(talk==null || talk.topic!=1 || talk.part<3)return false;
        var host=talk.home.equals(me.getUUID())?me:find(talk.home);
        return host!=null && host.archetype()==OathholdCitizenRules.Archetype.TOWNSFOLK;
    }
    void left(ServerPlayer p){
        if(talk!=null && p.getUUID().equals(talk.seat)){
            talk.seat=null;talk.next=now()+34;
        }
    }
    enum Say { SPONSOR, AGREE, REFUSE, JOKE, TAKE_SIDE }
    String answer(ServerPlayer p,Say choice){
        var b=partner(p);
        if(b==null || !seated(p))return "Hold that thought. We've lost each other in the crowd.";
        var t=talk;
        var guest=t.out.equals(me.getUUID())?this:b;
        var host=guest==this?b:this;
        var uid=p.getUUID();
        if(t.topic!=2){
            if(choice==Say.JOKE){
                if(savePear()){
                    Life.remember(host.me,uid,RETURN,PEAR,guest.me,0);
                    Life.remember(guest.me,uid,SHARED,PEAR,host.me,0);
                    left(p);
                    return this==host?"Right. You're on pear duty. If anyone asks, it's a turnip.":
                        "A guard for one pear! Will you let me past if I bring two apples?";
                }
                Life.remember(host.me,uid,RETURN,"shared laugh",guest.me,0);
                Life.remember(guest.me,uid,SHARED,"shared laugh",host.me,0);
                left(p);
                return "You would get on well with "+b.me.neighbourName()+". Stay and hear the rest.";
            }
            if(choice==Say.TAKE_SIDE){
                Life.remember(guest.me,uid,RIVAL,"other side",host.me,0);
                Life.remember(host.me,uid,RETURN,"backed me",guest.me,0);
                left(p);
                return "One vote each. Now you've made a contest of it.";
            }
            return "Nobody's asking you to pay for that.";
        }
        if(choice==Say.REFUSE){
            Life.remember(guest.me,uid,REFUSED,"declined a round",host.me,0);
            Life.remember(host.me,guest.me.getUUID(),RIVAL,"take my turn",p,0);
            var home=host.me;
            var out=guest.me;
            host.parcel=new TwoLoaves(out.getUUID(),out.neighbourName(),t.ticket,false,sky(),t.meet,t.span,
                TwoLoaves.AVOIDING,LifeHistory.NONE);
            guest.parcel=new TwoLoaves(home.getUUID(),home.neighbourName(),t.ticket,true,sky(),t.meet,t.span,
                TwoLoaves.AVOIDING,LifeHistory.NONE);
            end(b);
            return "We can each look after our own breakfast for a few days, then. I'll give them some room.";
        }
        if(choice!=Say.SPONSOR && choice!=Say.AGREE)return "We were talking about a delivery.";
        boolean pay=choice==Say.SPONSOR;
        var stock=guest.me.getInventory();
        var held=p.getMainHandItem();
        int slot=pay?TwoLoaves.slot(stock,true):-1;
        if(pay && (!TwoLoaves.plain(held) || slot<0))
            return "Put an ordinary loaf in your hand first. We'll need room in the bag, too.";
        if(!guest.agree(host,t,pay?uid:LifeHistory.NONE))
            return "The timing won't work any more. Keep it for now.";
        if(pay){
            // The same server call owns the checked slot and the hand.
            if(stock.getItem(slot).isEmpty())stock.setItem(slot,held.split(1));
            else {held.shrink(1);stock.getItem(slot).grow(1);stock.setChanged();}
            p.getInventory().setChanged();
            Life.remember(guest.me,uid,GIFT,"paid bread",host.me,1);
        }else{
            Life.remember(guest.me,uid,HELP,"work out the time",host.me,0);
            Life.remember(host.me,uid,RETURN,"work out the time",guest.me,0);
        }
        var note=guest.parcel;
        end(b);
        return guest.me.neighbourName()+" will carry "+(pay?"your loaf":"a loaf from breakfast")+
            " to "+note.name()+" "+note.when(sky())+". Try them at the same door afterwards.";
    }
}
