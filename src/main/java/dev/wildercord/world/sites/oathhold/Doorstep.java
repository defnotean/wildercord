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
        parcel=in.read("BreakfastRound",TwoLoaves.CODEC).orElse(null);
        quietUntil=in.getLongOr("QuietDoor",0);
        recent=in.getIntOr("LastExchange",0);
        offeredAt=in.getLongOr("SentWord",0);
        greeted=in.getBooleanOr("ThankedSponsor",false);
        lastGift=in.getLongOr("TableGift",Long.MIN_VALUE);
    }
    void save(ValueOutput out){
        stroll.save(out);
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
        if(talk!=null)return talk.ticket^(31L*talk.part);
        return parcel==null?0:parcel.ticket()^(113L*parcel.state());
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
        if(t<quietUntil || t<door.quietUntil || !me.freeForWork() || !host.freeForWork())return;
        var clock=me.day().hours();
        var mood=Life.toward(me,host.getUUID());
        if(mood.fear()>15 || mood.resentment()>12 || Life.toward(host,me.getUUID()).resentment()>12)return;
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

    private void end(@Nullable Doorstep other){
        release(other);
        if(other!=null && other.talk==talk)other.talk=null;
        talk=null;
    }
    void tick(ServerLevel l){
        long t=now();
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
        var rel=Life.toward(b.me,p.getUUID());
        if(rel.fear()>8 || rel.resentment()>10 ||
            Life.trait(b.me,INDEPENDENCE)>83 && rel.familiarity()==0 && talk.topic!=2)
            return "Could you leave us to it? You can find me at work later.";
        talk.seat=p.getUUID();talk.until=now()+587;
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
