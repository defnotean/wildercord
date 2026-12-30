package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.OfferedHand;
import dev.wildercord.folk.Utterance;
import java.util.Comparator;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.RemiLine.*;
import static java.lang.Math.*;

/** The fourth pole of the red dragon. An offer belongs to exactly one
 * visitor, animal, keeper and body. Long-term recognition follows the
 * individual through a legitimate recall, never a name or a breed. */
final class DogAtTheDance {
    static final int WHY=31, BILL=32, INTRODUCE=33, OPEN=34, DISTANT=35, DECLINE=36;
    static final String NEAR="a cold nose under the red dragon",
        WATCH="little steps under the red dragon", SPACE="room by the fourth pole",
        AGAIN="four feet and a bow", CALL="a welcome by the fourth pole";
    private static final class Data {
        static final AttachmentType<Question> QUESTION=AttachmentRegistry.create(
            Wildercord.id("meet_at_the_dance"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    record Question(UUID dancer,UUID owner,UUID dog,UUID self,long tick,long turn){
        boolean live(UUID actor,UUID player,UUID body,UUID animal,long now,long version){
            return version==turn && now>=tick && now-tick<=FolkTalk.TIMEOUT
                && dancer.equals(actor) && owner.equals(player) && dog.equals(body) && self.equals(animal);
        }
    }
    enum Before { NEW, ROOM, SHOES, PALM, BOTH }
    static Before before(LifeHistory book,UUID pet,UUID owner){
        var memories=book.memories();
        for(int i=memories.size()-1;i>=0;i--){
            var m=memories.get(i);
            if(!m.other().equals(pet) || !m.witness().equals(owner))continue;
            if(m.what()==MET && SPACE.equals(m.subject()))return Before.ROOM;
            if(m.what()!=SHARED && m.what()!=RETURN)continue;
            switch(m.subject()){
                case NEAR:return Before.PALM;
                case WATCH:return Before.SHOES;
                case AGAIN:return Before.BOTH;
            }
        }
        return Before.NEW;
    }
    // Only the most recent encounter of this keeper and dog can
    // prompt a greeting. An older entry must not bypass a later refusal
    // or the interval after a second visit.
    static boolean canCall(LifeHistory book,LifeHistory.Memory meeting,long now){
        if(meeting.what()!=SHARED && meeting.what()!=RETURN
                || !meeting.subject().equals(NEAR) && !meeting.subject().equals(AGAIN) && !meeting.subject().equals(WATCH)
                || now-meeting.when()<18000)return false;
        for(var m:book.memories().reversed()){
            if(!m.other().equals(meeting.other()) || !m.witness().equals(meeting.witness()))continue;
            if(m.equals(meeting))return true;
            if(m.what()==INVITED && CALL.equals(m.subject()) || m.what()==MET && SPACE.equals(m.subject())
                    || m.what()==SHARED && (NEAR.equals(m.subject()) || WATCH.equals(m.subject()))
                    || m.what()==RETURN && AGAIN.equals(m.subject()))return false;
        }
        return false;
    }
    private final OathholdCitizen actor;
    private long turn;
    private @Nullable Question guest,watching,hailed;
    private @Nullable OfferedHand meeting;
    private boolean offered;
    private long decided,began=-1,until,rest;
    private Before previous=Before.NEW;
    private float look;
    private int mark;
    DogAtTheDance(OathholdCitizen actor){this.actor=actor;}
    boolean busy(){return guest!=null;}
    boolean posing(){return hailed!=null || guest!=null && began>=0;}
    boolean calling(){return hailed!=null;}
    private double step;
    // Give a dog already at Remi's knees a little room before bending.
    // Keep each step within the working position under the silk.
    void stepOver(ServerLevel l,float facing){
        if(!actor.onGround())return;
        Vec3 move;
        if(hailed!=null){
            long age=l.getGameTime()-hailed.tick();
            if(age<9 || age>26 || step>=.49 || abs(Mth.wrapDegrees(facing-look))>13
                    || !(l.getEntity(hailed.dog()) instanceof Mob dog) || dog.distanceToSqr(actor)<4)return;
            move=new Vec3(0,0,.048*sin(PI*(age-8)/19)).yRot((float)-toRadians(facing));
        }else{
            long age=l.getGameTime()-began;
            if(guest==null || began<0 || age<1 || age>17 || !(l.getEntity(guest.dog()) instanceof Mob dog))return;
            var away=actor.position().subtract(dog.position()).multiply(1,0,1);
            double length=away.length();
            double delta=DancersBow.stepBack(length,dog.getBbWidth(),offered,age);
            if(delta<=0 || length<.01)return;
            move=away.scale(delta/length);
        }
        var box=actor.getBoundingBox().move(move);
        if(!l.noCollision(actor,box) || !l.getBlockCollisions(actor,box.move(0,-.13,0)).iterator().hasNext()
                || !l.getEntities(actor,box.inflate(.06),e->e.isAlive() && e.isPushable()).isEmpty()
                || actor.position().add(move).distanceToSqr(Vec3.atBottomCenterOf(actor.workplace()))>=21)return;
        actor.move(net.minecraft.world.entity.MoverType.SELF,move);
        if(hailed!=null)step+=move.length();
    }
    long context(){return turn;}
    float face(float old){return old+clamp(Mth.wrapDegrees(look-old)*.4F,-13F,13F);}
    private boolean valid(ServerPlayer p,Mob dog){
        return actor.company==DancersBow.REMI && actor.day().stage().working()
            && Knock.peaceful(p) && Knock.peaceful(dog) && Knock.free(p,actor)
            && !p.isInvisible() && p.level()==actor.level() && actor.distanceToSqr(p)<=36
            && p.hasLineOfSight(actor) && actor.hasLineOfSight(p) && OfferedHand.ready(dog,p)
            && actor.distanceToSqr(dog)<=36 && abs(actor.getY()-dog.getY())<1.25
            && dog.hasLineOfSight(actor) && actor.hasLineOfSight(dog);
    }
    private @Nullable Mob pet(ServerPlayer p,Question q){
        if(!(actor.level() instanceof ServerLevel l) || !(l.getEntity(q.dog()) instanceof Mob m)
                || !q.live(actor.getUUID(),p.getUUID(),m.getUUID(),Life.identity(m),l.getGameTime(),turn)
                || !valid(p,m))return null;
        return m;
    }
    private @Nullable Mob nearest(ServerPlayer p){
        return p.level().getEntitiesOfClass(Mob.class,actor.getBoundingBox().inflate(6,2,6),
                m->m!=actor && OfferedHand.companion(m,p) && valid(p,m)).stream()
            .min(Comparator.comparingDouble((Mob m)->m.distanceToSqr(actor)).thenComparing(Mob::getUUID))
            .orElse(null);
    }
    private void letGo(ServerLevel l){
        if(watching==null)return;
        if(l.getEntity(watching.dog()) instanceof Mob dog && l.getEntity(watching.owner()) instanceof ServerPlayer p)
            OfferedHand.dismiss(dog,actor,p);
        watching=null;
    }
    private void watch(ServerLevel l){
        if(watching==null)return;
        if(!(l.getEntity(watching.owner()) instanceof ServerPlayer p) || !FolkTalk.listening(p,actor) && guest==null
                || !(l.getEntity(watching.dog()) instanceof Mob dog) || !valid(p,dog)
                || !OfferedHand.attending(dog,actor,p))letGo(l);
    }
    Page visit(ServerPlayer p,Page menu){
        var welcome=hailed;
        finishCall(p.level());
        letGo(p.level());
        p.removeAttached(Data.QUESTION);
        if(busy() || actor.day().stage().paired() || !actor.day().stage().working())return menu;
        var dog=nearest(p);
        if(dog==null){
            if(Life.history(actor).last(Life.identity(p),SHARED)!=null)
                return HEEL.insert(menu,ask("Why the careful steps?",WHY));
            var choices=new java.util.ArrayList<>(menu.menu());
            choices.add(ask("Whose fault was it, really?",WHY));
            return new Page(menu.words(),java.util.List.copyOf(choices),menu.remember());
        }
        var q=new Question(actor.getUUID(),p.getUUID(),dog.getUUID(),Life.identity(dog),p.level().getGameTime(),turn);
        p.setAttached(Data.QUESTION,q);
        if(OfferedHand.notice(dog,actor,p))watching=q;
        var before=before(Life.history(actor),q.self(),q.owner());
        var line=welcome!=null && welcome.owner().equals(p.getUUID()) && welcome.self().equals(q.self())
            ? AFTER:switch(before){
            case ROOM->STILL;
            case SHOES->QUIET;
            case PALM->RemiLine.AGAIN;
            case BOTH->LESSON;
            default->NOSE;
        };
        var options=new java.util.ArrayList<>(menu.menu());
        options.set(0,ask("What's the story about the dog?",WHY));
        return line.insert(new Page(menu.words(),options,menu.remember()),
            ask("Meet "+dog.getName().getString()+".",INTRODUCE));
    }
    Page reply(ServerPlayer p,int route){
        if(route==WHY)return FAULT.say(ask("Did anybody apologise?",BILL));
        if(route==BILL)return PAID.say(ask("One more thing.",0));
        Question q=p.getAttached(Data.QUESTION);
        if(q==null || busy() || actor.day().stage().paired() || pet(p,q)==null)
            return LATE.say(ask("Another time.",0));
        var old=before(Life.history(actor),q.self(),q.owner());
        if(route==INTRODUCE){
            var words=old==Before.BOTH?AFTER:OFFER;
            return words.say(ask("Hold out your hand. Let the dog choose.",OPEN),
                ask("Just a bow from there.",DISTANT),ask("Please give us room.",DECLINE));
        }
        p.removeAttached(Data.QUESTION);
        if(route==DECLINE){
            letGo(p.level());
            Life.remember(actor,q.self(),MET,SPACE,p,0);
            turn++;
            return PASS.say();
        }
        if(route!=OPEN && route!=DISTANT || !Knock.reserve(p,actor,320))return LATE.say();
        guest=q;offered=route==OPEN;decided=p.level().getGameTime();previous=old;
        began=-1;until=-1;
        return (offered?HAND:RemiLine.WAIT).say();
    }
    private Vec3 palm(){
        return DancersBow.fingers(actor.position(),actor.getYRot(),CityDress.height(actor.archetype(),actor.style()),mark);
    }
    private void end(ServerLevel l){
        letGo(l);
        if(guest!=null){
            if(meeting!=null && l.getEntity(guest.dog()) instanceof Mob dog)meeting.release(dog);
            if(l.getEntity(guest.owner()) instanceof ServerPlayer p)Knock.finish(p,actor);
            if(began>=0)actor.bowToDog(0);
            guest=null;meeting=null;began=-1;turn++;rest=l.getGameTime()+73;
        }
    }
    private void speak(ServerPlayer p,Mob dog,RemiLine line){
        int length=Utterance.begin(actor,p,dog,line.key(),Utterance.PRIVATE);
        if(length==0)Aside.to(p,actor,DancersBow.REMI.title(),line.words,true);
    }
    private void remember(ServerPlayer p,Mob dog,boolean touched){
        boolean again=touched && (previous==Before.PALM || previous==Before.BOTH);
        String event=again?AGAIN:touched?NEAR:WATCH;
        var kind=again?RETURN:SHARED;
        Life.remember(actor,Life.identity(dog),kind,event,p,0);
        Life.remember(dog,Life.identity(actor),kind,event,p,0);
        Life.remember(p,Life.identity(actor),kind,event,dog,0);
        speak(p,dog,again?BACK:touched?COLD:FAR);
    }
    /** Recognition is a request for attention only. Even a returning
     * animal needs a fresh invitation before it approaches. */
    private void call(ServerLevel l,long now){
        if(now<rest || floorMod(now+actor.getId(),83)!=0 || !actor.freeForWork()
                || !actor.day().stage().working() || Utterance.speaking(actor))return;
        var book=Life.history(actor);
        if(book.memories().isEmpty())return;
        for(var m:book.memories().reversed()){
            if(!(l.getEntity(m.witness()) instanceof ServerPlayer p) || p.distanceToSqr(actor)>36
                    || !Knock.space(p).welcomes(now) || !canCall(book,m,now))continue;
            var old=before(book,m.other(),p.getUUID());
            if(old==Before.ROOM || old==Before.NEW)continue;
            var dog=nearest(p);
            if(dog==null || !Life.identity(dog).equals(m.other()) || !Knock.begin(p,actor))continue;
            Life.remember(actor,m.other(),INVITED,CALL,p,0);
            hailed=new Question(actor.getUUID(),p.getUUID(),dog.getUUID(),m.other(),now,turn);
            step=0;
            look=(float)toDegrees(atan2(actor.getX()-dog.getX(),dog.getZ()-actor.getZ()));
            speak(p,dog,old==Before.SHOES?QUIET:RemiLine.AGAIN);
            return;
        }
    }
    private void finishCall(ServerLevel l){
        if(hailed==null)return;
        if(l.getEntity(hailed.owner()) instanceof ServerPlayer visitor){
            Knock.finish(visitor,actor);
            Utterance.privateLine(actor,visitor,null);
        }
        hailed=null;
    }
    boolean tick(ServerLevel l,long now){
        watch(l);
        if(hailed!=null){
            if(l.getEntity(hailed.owner()) instanceof ServerPlayer p && actor.freeForWork()
                    && actor.day().stage().working() && Utterance.speaking(actor) && !FolkTalk.inConversation(p)
                    && Knock.space(p).frequency()!=Knock.NEVER
                    && l.getEntity(hailed.dog()) instanceof Mob pet && OfferedHand.companion(pet,p)
                    && Life.identity(pet).equals(hailed.self()) && Knock.peaceful(p) && Knock.peaceful(pet)
                    && actor.hasLineOfSight(pet) && actor.hasLineOfSight(p) && actor.distanceToSqr(pet)<42){
                var who=now-hailed.tick()<32?pet.position():p.position();
                look=(float)toDegrees(atan2(actor.getX()-who.x,who.z-actor.getZ()));
                return true;
            }
            finishCall(l);
        }
        var q=guest;
        if(q==null){call(l,now);return Utterance.speaking(actor);}
        if(!(l.getEntity(q.owner()) instanceof ServerPlayer p) || now<decided || now-decided>310){
            end(l);return false;
        }
        if(until>=0){
            // The dog is free again. Finish the sentence facing the pair
            // before rejoining the next step of the dance.
            if(!actor.willing(p) || !actor.freeForWork() || !actor.day().stage().working()
                    || FolkTalk.inConversation(p) || !Knock.peaceful(p) || p.distanceToSqr(actor)>36
                    || now>=until && !Utterance.speaking(actor)){
                end(l);return false;
            }
            if(l.getEntity(q.dog()) instanceof Mob pet && OfferedHand.companion(pet,p)
                    && pet.distanceToSqr(actor)<36 && actor.hasLineOfSight(pet))
                look=(float)toDegrees(atan2(actor.getX()-pet.getX(),pet.getZ()-actor.getZ()));
            return true;
        }
        var dog=pet(p,q);
        if(dog==null || !actor.willing(p) || !actor.day().stage().working()){
            end(l);return false;
        }
        if(began<0){
            if(now-decided>165 || FolkTalk.inConversation(p) && !FolkTalk.listening(p,actor)){
                end(l);return false;
            }
            if(!actor.freeForWork() || FolkTalk.inConversation(p) || Utterance.speaking(actor))return true;
            double size=CityDress.height(actor.archetype(),actor.style());
            double high=dev.wildercord.pet.GreetingNose.height(dog)+dog.getY()-actor.getY();
            began=now;mark=DancersBow.pack(now+11,offered,high*16./size);actor.bowToDog(mark);
            look=actor.getYRot();
        }else if(!actor.freeForWork() || FolkTalk.inConversation(p)){
            end(l);return false;
        }
        long age=now-began;
        // Lead with the eyes. Once the dog starts its last two steps,
        // let it approach a still hand, offset to the side of the body.
        if(age<17 || dog.distanceToSqr(actor)>6.25)
            look=(float)toDegrees(atan2(actor.getX()-dog.getX(),dog.getZ()-actor.getZ()));
        if(age<16)return true;
        if(meeting==null){
            meeting=OfferedHand.invite(dog,actor,p,palm(),offered);
            if(meeting!=null)watching=null;
        }
        if(meeting==null || !meeting.guide(dog,palm())){end(l);return false;}
        if(age>=97){
            boolean watched=meeting.looked(),reached=meeting.touched();
            meeting.release(dog);meeting=null;
            if(watched)remember(p,dog,reached);
            else speak(p,dog,LATE);
            until=began+123;
        }
        return true;
    }
}
