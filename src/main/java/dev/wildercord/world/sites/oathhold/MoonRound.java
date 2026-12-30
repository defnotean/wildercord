package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.ELVA;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.KAVI;
import static dev.wildercord.world.sites.oathhold.DancersBow.REMI;
import static dev.wildercord.world.sites.oathhold.MoonLine.*;

/** One short-lived turn clock for the three dancers. Elva leads, even
 * though Kavi speaks first. No ticking references to unloaded entities.
 * The first four lines can stay between the two of them. */
final class MoonRound {
    private static final MoonLine[] FINDING={CUFF,MOON,EDGE,LAST,ROUND,HOW,STEADY,ROW,MORE,BREAKFAST};
    private final UUID keeper,finder;
    private @Nullable UUID neighbour;
    private final int wear;
    private long checked,due;
    private int beat;
    private boolean paused;
    private long pass=-1,turn=-1;
    private boolean received;
    boolean meeting(Mummer part){
        return wear==0 && CuffStep.dancers(part) && beat>=2 && (!received || pass>=0) && !paused;
    }
    boolean spinning(){return turn>=0 && !paused;}
    float turn(OathholdCitizen c,long now){
        if(meeting(c.company)){
            float target=c.company==KAVI?-90:90;
            float from=c.getYRot();
            return from+Math.clamp(net.minecraft.util.Mth.wrapDegrees(target-from),-11,11);
        }
        if(!spinning())return Float.NaN;
        long delay=c.company==ELVA?0:c.company==KAVI?5:10;
        long age=now-turn-delay;
        return age<0 || age>=CuffStep.SPIN?Float.NaN:
            c.getYRot()+CuffStep.sweep(age)*(c.company==ELVA?1:-1);
    }
    private static boolean ready(OathholdCitizen who){
        return who.onGround() && CuffStep.placed(who.position(),net.minecraft.world.phys.Vec3.atBottomCenterOf(who.workplace()),
            who.company,who.getYRot());
    }
    private boolean pass(OathholdCitizen elva,OathholdCitizen kavi,long now){
        if(received || wear!=0 || beat!=3)return true;
        boolean close=ready(kavi) && ready(elva)
            && CuffStep.close(kavi.position(),kavi.getYRot(),elva.position(),elva.getYRot());
        if(!close){
            if(pass>=0){pass=-1;show(elva,kavi);}
            return false;
        }
        if(pass<0){pass=now+3;show(elva,kavi);}
        if(now<pass+CuffStep.TOUCH)return false;
        elva.day().stage().moon().recognise(kavi);
        received=true;
        show(elva,kavi);
        return true;
    }
    private void show(OathholdCitizen elva,OathholdCitizen kavi){
        kavi.showScale(CuffStep.mark(!received,pass));
        elva.showScale(CuffStep.mark(received,pass));
    }
    private static void look(OathholdCitizen elva,OathholdCitizen kavi,@Nullable OathholdCitizen remi,@Nullable MoonLine words){
        var speaker=words==null || words.role==KAVI?kavi:words.role==ELVA || remi==null?elva:remi;
        var toRemi=words==HOW || words==ROW || words==TURN || words==BREAKFAST;
        if(speaker==kavi || speaker==elva){
            aim(speaker,toRemi && remi!=null?remi:speaker==kavi?elva:kavi);
            aim(speaker==elva?kavi:elva,speaker);
            if(remi!=null)aim(remi,speaker);
        }else{
            aim(speaker,words==MORE?kavi:elva);
            aim(kavi,speaker);aim(elva,speaker);
        }
    }
    private @Nullable MoonLine last;
    private MoonRound(OathholdCitizen elva,OathholdCitizen kavi,@Nullable OathholdCitizen remi,int wear,long now){
        keeper=elva.getUUID();finder=kavi.getUUID();
        neighbour=remi==null?null:remi.getUUID();
        this.wear=wear;
        checked=now;due=now+13;
    }
    int beat(){return beat;}
    static long next(long now,boolean completed,UUID host,UUID actor){
        // An agreed next round has one opening. A solo interruption
        // leaves each dancer free to take their own break.
        return now+(completed?902:146)+Math.floorMod((completed?host:actor).hashCode(),116);
    }
    long resume(long now,boolean completed,UUID actor){return next(now,completed,keeper,actor);}
    boolean speaking(){return !paused;}
    @Nullable MoonLine last(){return last;}
    static @Nullable MoonLine line(int wear,boolean third,int pos){
        if(pos<0)return null;
        if(wear==0){
            if(!third && pos>=4)return pos==4?SAFE:null;
            return pos<FINDING.length?FINDING[pos]:null;
        }
        return switch(pos){
            case 0->FIND;
            case 1->TheLittleMoon.display(wear);
            case 2->TEST;
            case 3->third?FATHER:SHINE;
            case 4->third?TURN:null;
            case 5->third?SEAT:null;
            default->null;
        };
    }
    static void seek(ServerLevel level,OathholdCitizen elva,long now){
        var home=elva.day().stage();
        var scale=home.moon().scale();
        if(scale!=null && (scale.shown() || scale.wear()==0))return;
        int id=elva.getUUID().hashCode();
        if(elva.tickCount<(scale==null?86+Math.floorMod(id,174):26)
                || Math.floorMod(now+id,23)!=0 || !home.ready(now))return;
        OathholdCitizen kavi=null,remi=null;
        for(var other:level.getEntitiesOfClass(OathholdCitizen.class,elva.getBoundingBox().inflate(19,2,19),
                c->c!=elva && c.company!=null)){
            var stage=other.day().stage();
            if(stage.paired() && (other.company==KAVI || other.distanceToSqr(elva)<121))return;
            if(other.company==KAVI && stage.ready(now) && stage.together(elva,true)
                    && (scale==null || scale.finder().equals(Life.identity(other))))kavi=other;
            if(other.company==REMI && stage.ready(now) && home.together(other,false)
                    && !stage.dog().busy() && !stage.dog().posing()
                    && (scale==null || scale.cutter().equals(Life.identity(other))))remi=other;
        }
        if(kavi==null)return;
        if(remi!=null && !across(kavi,remi))remi=null;
        var round=new MoonRound(elva,kavi,remi,scale==null?0:scale.wear(),now);
        home.enter(round);
        if(scale==null)round.show(elva,kavi);
        kavi.day().stage().enter(round);
        if(remi!=null)remi.day().stage().enter(round);
    }
    private static boolean across(OathholdCitizen k,OathholdCitizen r){
        return k.hasLineOfSight(r) && r.hasLineOfSight(k) && k.distanceToSqr(r)<=121;
    }
    private @Nullable OathholdCitizen at(ServerLevel l,@Nullable UUID key,Mummer role){
        return key!=null && l.getEntity(key) instanceof OathholdCitizen c && c.company==role
            && c.day().stage().turn()==this?c:null;
    }
    private void release(@Nullable OathholdCitizen c,long now,boolean success){
        if(c==null)return;
        Utterance.stopStreet(c);
        c.day().stage().leave(this,now,success);
    }
    private void finish(OathholdCitizen elva,@Nullable OathholdCitizen kavi,
                        @Nullable OathholdCitizen remi,long now,boolean success){
        if(success && wear!=0 && kavi!=null)elva.day().stage().moon().finish(kavi,remi);
        release(elva,now,success);
        release(kavi,now,success);
        release(remi,now,success);
    }
    private static void aim(OathholdCitizen a,OathholdCitizen b){
        a.day().stage().aim(b);
    }
    private static void hush(@Nullable OathholdCitizen c){
        if(c!=null)Utterance.stopStreet(c);
    }
    void advance(ServerLevel l,OathholdCitizen elva,long now){
        if(!keeper.equals(elva.getUUID())){
            if(now<checked || now-checked>3)release(elva,now,false);
            return;
        }
        var kavi=at(l,finder,KAVI);
        var remi=at(l,neighbour,REMI);
        var host=elva.day().stage();
        var story=host.moon();
        if(kavi==null || now<checked || now-checked>3 || !host.working()
                || !kavi.day().stage().working() || !kavi.day().stage().together(elva,false)){
            finish(elva,kavi,remi,now,false);return;
        }
        checked=now;
        // A late arrival can hear the discovery before recognising the
        // mark. Somebody who misses it never volunteers that information.
        if(neighbour==null && beat<3 && now>=due){
            for(var c:l.getEntitiesOfClass(OathholdCitizen.class,elva.getBoundingBox().inflate(7,2,7),a->a.company==REMI)){
                // At the return, only the person who actually spoke up
                // can recognise the work. Someone filling in does not.
                if(wear!=0 && (story.scale()==null || !story.scale().cutter().equals(Life.identity(c))))continue;
                var stage=c.day().stage();
                if(!stage.ready(now) || stage.paired() || stage.dog().busy() || stage.dog().posing()
                        || !host.together(c,false) || !across(kavi,c))continue;
                neighbour=c.getUUID();remi=c;stage.enter(this);break;
            }
        }
        if(neighbour!=null && (remi==null || !remi.day().stage().working()
                || !across(elva,remi) || !across(kavi,remi))){
            release(remi,now,false);neighbour=null;remi=null;
            if(beat>=(wear==0?5:4)){finish(elva,kavi,null,now,false);return;}
        }
        if(!elva.freeForWork() || !kavi.freeForWork() || remi!=null && !remi.freeForWork()){
            if(!paused){
                paused=true;
                if(pass>=0){pass=-1;show(elva,kavi);}
                turn=-1;
                hush(kavi);hush(elva);hush(remi);
                if(beat>0 && now<due-9)beat--;
                // Enough for an unhurried choice and its spoken answer.
                // A lengthy private conversation still frees the others.
                due=now+560;last=null;
            }else if(now>=due)finish(elva,kavi,remi,now,false);
            return;
        }
        if(paused){paused=false;due=now+14;}
        if(pass>=0 && received && now-pass>=CuffStep.CLOSE){pass=-1;show(elva,kavi);}
        look(elva,kavi,remi,last);
        if(now<due)return;
        if(!pass(elva,kavi,now)){
            if(now-due>116)finish(elva,kavi,remi,now,false);
            return;
        }
        if(wear==0 && beat==7 && remi!=null)story.confession(kavi,remi);
        var words=line(wear,remi!=null,beat);
        if(words==null){
            if(wear!=0){
                if(turn<0)turn=now+2;
                if(now<turn+CuffStep.SPIN+10)return;
            }
            finish(elva,kavi,remi,now,true);return;
        }
        var speaker=words.role==KAVI?kavi:words.role==ELVA?elva:remi;
        if(speaker==null){finish(elva,kavi,remi,now,false);return;}
        boolean toRemi=words==HOW || words==ROW || words==TURN || words==BREAKFAST;
        OathholdCitizen hear=toRemi && remi!=null?remi:speaker==elva || words==MORE?kavi:elva;
        OathholdCitizen witness=remi==null?null:speaker!=remi && hear!=remi?remi:
            speaker!=elva && hear!=elva?elva:kavi;
        aim(speaker,hear);aim(hear,speaker);
        if(witness!=null)aim(witness,speaker);
        var key=words.sound();
        int duration=key==null?0:Utterance.begin(speaker,hear,witness,key,Utterance.STREET);
        if(duration==0){
            for(var p:l.players())if(!p.isSpectator() && !speaker.isInvisibleTo(p)
                    && p.distanceToSqr(speaker)<=121 && p.hasLineOfSight(speaker)
                    && !Utterance.listening(p) && !FolkTalk.inConversation(p))
                Aside.to(p,speaker,speaker.company.title(),words.words,false);
            duration=Math.clamp(20+words.words.length(),55,156);
        }
        beat++;last=words;
        due=now+duration+(words==LAST || words==STEADY?20:9);
    }
}
