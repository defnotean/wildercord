package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.abs;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.LandingNote.*;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;

/** A quiet turn at the changing of trays. The ordinary goal already
 * linked two actual posts and reserved a handoff. Recheck at the tick
 * when the second tray takes the weight. Miss a flight, try the next. */
final class LandingRun {
    private final OathholdCitizen actor;
    private @Nullable OathholdCitizen next;
    private long contact;
    LandingRun(OathholdCitizen actor){this.actor=actor;}
    void stop(){next=null;LandingTurn.stop(actor);}
    void meet(OathholdCitizen other,long t){
        if(actor.runner().number()>=LADY)return;
        next=other;
        contact=t+AT-BowlRoad.MEET;
    }
    private static boolean ready(OathholdCitizen a,long exchanged){
        return a.isAlive() && !a.isRemoved() && a.onBowlRoad() && a.runner()!=null && a.freeForWork()
            && a.lastExchange()==exchanged && Knock.peaceful(a) && !Utterance.speaking(a) && speech(a)==null;
    }
    private boolean together(OathholdCitizen other,long t){
        long start=t-AT+BowlRoad.MEET;
        if(actor.level()!=other.level() || !ready(actor,start) || !ready(other,start))return false;
        var r=actor.runner();
        var s=other.runner();
        if(r.number()+1!=s.number() || r.beat(t).up())return false;
        var delta=other.position().subtract(actor.position());
        return abs(delta.y)<=.26 && abs(delta.x-.728*(r.dx()+s.dx()))<=.14
            && abs(delta.z-.728*(r.dz()+s.dz()))<=.14 && actor.hasLineOfSight(other) && other.hasLineOfSight(actor);
    }
    boolean pause(long t){
        LandingSpeech.update(actor,t);
        if(next!=null && t>=contact){
            var other=next;next=null;
            if(t==contact && together(other,t) && actor.level() instanceof ServerLevel level)
                meetAtTray(actor,other,level.getOverworldClockTime());
        }
        if(!actor.freeForWork() && talking(actor)){
            // Allow an already moving pot to land first.
            long age=t-actor.lastExchange();
            if(actor.lastExchange()>=0 && age>=0 && age<BowlRoad.END-BowlRoad.MEET)return false;
            if(role(actor.chorusTime())!=PAUSE)actor.verse(cue(t,PAUSE,false));
            actor.getNavigation().stop();
            actor.setXxa(0);actor.setZza(0);
            return true;
        }
        if(role(actor.chorusTime())==PAUSE)actor.verse(-1);
        return false;
    }

    static boolean saveMint(int play,int thrift,int kindness,int trust){
        return play+thrift>kindness+Math.clamp(trust,-20,26)+48;
    }
    private static boolean decide(OathholdCitizen pear,OathholdCitizen sorrel){
        var tie=Life.toward(sorrel,pear.getUUID());
        return saveMint(Life.trait(pear,PLAYFULNESS),Life.trait(sorrel,CAUTION),
            Life.trait(sorrel,COMPASSION),tie.trust()-tie.resentment());
    }

    private static void meetAtTray(OathholdCitizen a,OathholdCitizen b,long sky){
        int n=a.runner().number();
        var low=read(a);
        var high=read(b);
        if(low==null){
            if(n==PEAR && high==null){
                write(a,LandingNote.ask(a.getUUID(),b.getUUID()));
                Life.remember(b,a,MET,THREAD);
                LandingSpeech.publicLine(a,b,LandingLine.ASK,false,false);
            }
            return;
        }
        if(!low.at(n,a.getUUID()))return;
        if(low.stage()<=WAITING){
            if(n!=PEAR || high!=null || !b.getUUID().equals(low.above()))return;
            if(low.stage()<OPEN){
                var spoken=low.answer(sky);
                write(a,spoken);
                LandingSpeech.publicLine(a,b,spoken.stage()==OPEN?LandingLine.PLACE:LandingLine.WORRIED,false,false);
                if(spoken.stage()==OPEN){
                    Life.remember(a,b,SHARED,THREAD);
                    Life.remember(b,a,SHARED,THREAD);
                }
                return;
            }
            if(sky<low.due())return;
            low=low.local(sky,decide(a,b));
            if(low.promise()==LATE)Life.remember(a,low.visitor(),FORGOT,THREAD,null,0);
        }
        boolean tap=low.way()==TAP;
        if(low.stage()==HELD && high==null){
            var carried=low.climb(a.getUUID(),b.getUUID(),sky);
            if(carried==null)return;
            write(a,carried.down());
            write(b,carried.up());
            Life.remember(a,b,PROMISE,low.subject());
            Life.remember(b,a,SHARED,low.subject());
            boolean packet=!tap && (n!=PEAR || low.way()==SUGAR);
            LandingSpeech.publicLine(a,b,LandingLine.out(n,low.way()),packet,tap);
        }else if(high!=null){
            var result=low.reply(a.getUUID(),b.getUUID(),high,sky);
            if(result==null)return;
            write(a,result.down());
            if(result.up()!=high)write(b,result.up());
            var phase=result.down().stage();
            if(phase==BACK){
                Life.remember(a,b,KEPT,low.subject());
                Life.remember(b,a,RETURN,low.subject());
                LandingSpeech.publicLine(a,b,LandingLine.back(n+1,low.way()),false,tap);
            }else if(phase==SEWN){
                Life.remember(a,b,FIRST_SUCCESS,low.subject());
                Life.remember(b,a,HELP,low.subject());
                LandingSpeech.publicLine(a,b,LandingLine.back(PEAR,low.way()),false,false);
            }else{
                Life.remember(a,b,RETURN,low.subject());
                Life.remember(b,a,SHARED,low.subject());
                LandingSpeech.publicLine(a,b,tap?LandingLine.WEEK_TAP:LandingLine.WEEK_MINT,false,tap);
            }
        }
    }
}
