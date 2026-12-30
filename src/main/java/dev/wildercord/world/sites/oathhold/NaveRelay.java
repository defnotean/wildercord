package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import static dev.wildercord.world.sites.oathhold.NavePage.*;
import static dev.wildercord.world.sites.oathhold.NaveStory.Line.*;

/** One live pair at a time. Each encounter needs a free lamp bearer
 * and a willing partner at the correct pew. Catching up to the calendar
 * never writes a line, moves the sheet or makes a relationship. */
final class NaveRelay {
    static final int ASK_ALL=1,ASK_NAME=2;
    private static final int LIMIT=1280;
    final OathholdCitizen lamp,partner;
    final NaveStory story;
    final NavePath path;
    private final ServerLevel level;
    private final NaveSpeech.Public voice=new NaveSpeech.Public();
    private final long began;
    private final boolean desk,week;
    private final Vec3 lantern,book;
    private @Nullable NavePage sheet;
    private long checked=Long.MIN_VALUE,next,waiting,passing;
    private int turn;
    private boolean arrived,writing,handed;
    private GuestTurn guest;

    private NaveRelay(ServerLevel level,OathholdCitizen lamp,OathholdCitizen other,
                      NaveStory story,NavePath path,@Nullable NavePage order){
        this.lamp=lamp;partner=other;this.level=level;this.story=story;this.path=path;sheet=order;
        began=now();guest=GuestTurn.free(lamp.getRandom().nextLong()|1);
        desk=order!=null && order.atDesk();
        week=order!=null && order.stage()==SETTLED;
        lantern=path.spot(desk,true);book=path.spot(desk,false);
        if(order!=null)turn=switch(order.stage()){
            case UNREAD->2;case WRITTEN->3;case HOME->1;default->0;
        };
        join(lamp,this);join(other,this);
    }
    private static boolean free(OathholdCitizen a){
        return a.isAlive() && !a.isRemoved() && a.freeForWork() && Knock.peaceful(a)
            && a.getTarget()==null && !a.isInLava() && !a.isInvisible() && !a.isBaby()
            && Math.abs(a.getY()-a.workplace().getY())<.03;
    }
    private static @Nullable NaveRelay find(OathholdCitizen lamp,LoftFolk role,ServerLevel level){
        var order=of(lamp);
        int row=role.street().ordinal();
        long sky=level.getOverworldClockTime();
        if(!NavePath.service(row,sky) || !free(lamp) || Utterance.speaking(lamp)
            || order!=null && (order.row()!=row || !order.bearer().equals(lamp.getUUID())
            || !order.ready(NavePath.day(sky))))return null;
        var story=NaveStory.of(role);
        var wanted=story.role(order!=null && order.atDesk()?READER:CHOIR);
        var a=role.post();var b=wanted.post();
        var post=lamp.workplace().offset(b.lx()-a.lx(),b.ly()-a.ly(),b.lz()-a.lz());
        var path=NavePath.at(role,lamp.workplace());
        OathholdCitizen person=null;
        for(var c:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(post).inflate(b.tether(),.8,b.tether()))){
            if(c.lamplighter()!=wanted || !post.equals(c.workplace()))continue;
            if(person!=null || !free(c) || Utterance.speaking(c) || visit(c)!=null
                || order!=null && !order.accepts(c.getUUID()))return null;
            person=c;
        }
        if(person==null || !NavePath.at(wanted,person.workplace()).equals(path))return null;
        if(order==null && (confidence(person)!=null || mark(person)!=PLAIN ||
            WindowOrder.empty(person.getInventory())<0 || WindowOrder.empty(lamp.getInventory())<0))return null;
        if(order!=null && order.stage()!=SETTLED){
            var holder=order.holder().equals(lamp.getUUID())?lamp:person;
            if(order.slot(holder.getInventory())<0)return null;
            if(order.stage()==OUTWARD && WindowOrder.empty(person.getInventory())<0)return null;
        }
        return new NaveRelay(level,lamp,person,story,path,order);
    }
    static boolean step(OathholdCitizen actor,LoftFolk f){
        if(!(actor.level() instanceof ServerLevel level))return false;
        var session=visit(actor);
        long t=level.getGameTime();
        if(session==null && f.trade()==BEARER){
            if(NavePath.returning(actor,f))return true;
            if((t+f.id())%23==0)session=find(actor,f,level);
        }
        if(session==null || !session.tick(t))return false;
        session.steer(actor);
        return true;
    }
    static void stop(OathholdCitizen actor){
        var talk=visit(actor);
        if(talk!=null)talk.end();
    }
    private boolean end(){
        voice.stop();
        for(var a:new OathholdCitizen[]{lamp,partner})if(visit(a)==this){
            join(a,null);
            if(!NaveSpeech.busy(a))a.verse(-1);
        }
        guest=guest.release();
        return false;
    }
    private void steer(OathholdCitizen a){
        boolean carrying=a==lamp;
        var target=carrying?lantern:book;
        if(!arrived && a.distanceToSqr(target)>.00008){
            path.move(a,target,carrying);
            return;
        }
        NavePath.hold(a);
        if(arrived)NavePath.recover(a,target);
        a.atLamp(true);
        var visitor=listener();
        Vec3 look=visitor==null?(carrying?partner:lamp).getEyePosition():visitor.getEyePosition();
        NavePath.look(a,look);
        a.getLookControl().setLookAt(look.x,look.y,look.z,29,18);
    }
    private boolean together(){
        return inPlace(false);
    }
    private boolean inPlace(boolean speaking){
        return NavePath.within(lamp.position(),lantern,speaking)
            && NavePath.within(partner.position(),book,speaking)
            && lamp.hasLineOfSight(partner) && partner.hasLineOfSight(lamp);
    }
    private boolean present(){
        return visit(lamp)==this && visit(partner)==this && free(lamp) && free(partner)
            && lamp.level()==level && partner.level()==level
            && lamp.lamplighter()==story.role(BEARER) && partner.lamplighter()==story.role(desk?READER:CHOIR)
            && java.util.Objects.equals(sheet,of(lamp));
    }
    long now(){return level.getGameTime();}
    private long day(){return NavePath.day(level.getOverworldClockTime());}
    int turn(){return turn;}
    long context(){return guest.version();}
    boolean opening(){return sheet==null;}
    boolean ready(){return opening() && waiting!=0 && turn==4 && arrived;}
    boolean inHand(){return passing>0;}
    private @Nullable ServerPlayer listener(){
        return guest.empty()?null:level.getServer().getPlayerList().getPlayer(guest.player());
    }
    boolean near(ServerPlayer p){
        return p.level()==level && SeventhPane.valid(p) && Knock.peaceful(p) && !p.isInvisible()
            && p.distanceToSqr(partner)<=25 && p.distanceToSqr(lamp)<=25
            && partner.willing(p) && lamp.willing(p) && p.hasLineOfSight(partner) && p.hasLineOfSight(lamp)
            && partner.hasLineOfSight(p) && lamp.hasLineOfSight(p);
    }
    boolean welcomes(ServerPlayer p){
        var tie=Life.toward(partner,p.getUUID());
        return tie.trust()>-5 && tie.fear()<8 && tie.resentment()<13;
    }
    static boolean willingToSign(int courage,int caution,int prior,int advocate){
        return courage+prior*3+advocate>caution+7;
    }
    private boolean introduce(@Nullable ServerPlayer p){
        var tie=Life.toward(partner,lamp.getUUID());
        int confidence=p==null?0:Math.clamp(38+Life.toward(partner,p.getUUID()).trust(),15,69);
        return willingToSign(Life.trait(partner,COURAGE),Life.trait(partner,CAUTION),
            Math.clamp(tie.trust()-tie.resentment(),-9,14),confidence);
    }
    boolean holds(ServerPlayer p){
        return guest.holds(p.getUUID(),partner.getUUID(),now());
    }
    boolean ask(ServerPlayer p){
        if(!ready() || !near(p) || !present() || !together() || !welcomes(p) || !guest.empty()
            || now()>=waiting || Utterance.speaking(partner) || Utterance.speaking(lamp))return false;
        guest=guest.ask(p.getUUID(),partner.getUUID(),now(),began+LIMIT-NaveTurn.SPAN-26);
        if(!holds(p))return false;
        NaveSpeech.privateReply(partner,p,story,SECRET);
        return true;
    }
    boolean propose(ServerPlayer p,int route){
        if(!holds(p) || route<0 || route>ASK_NAME)return false;
        boolean allowed=route!=ASK_NAME || introduce(p);
        guest=guest.quote(p.getUUID(),partner.getUUID(),allowed?route:0,now());
        return allowed;
    }
    void leave(ServerPlayer p){
        if(!guest.player().equals(p.getUUID()))return;
        NaveSpeech.close(partner,p);
        guest=guest.release();
    }
    boolean agree(@Nullable ServerPlayer helper,int route){
        if(!ready() || !present() || !together() || WindowOrder.empty(lamp.getInventory())<0)return false;
        if(helper==null){
            if(!guest.empty() || route!=0 || now()<waiting)return false;
        }else if(!near(helper) || !welcomes(helper) || route<ASK_ALL || route>ASK_NAME
            || !guest.accepts(helper.getUUID(),partner.getUUID(),route,context(),now())
            || route==ASK_NAME && !introduce(helper))return false;
        boolean signature=helper==null?introduce(null):route==ASK_NAME;
        var folded=NavePage.make(story.row(),partner.getUUID(),lamp.getUUID(),UUID.randomUUID(),signature,day());
        if(!folded.fold(partner.getInventory()))return false;
        folded.write(lamp);sheet=folded;
        Life.remember(lamp,partner,PROMISE,folded.subject());
        Life.remember(partner,lamp,CONFIDENCE,folded.subject());
        if(helper!=null){
            folded.trust(partner,helper.getUUID());
            Life.remember(partner,helper,CONFIDENCE,folded.subject());
            Life.remember(helper,partner,PROMISE,folded.subject());
        }
        guest=guest.release();
        next=now()+12;
        return true;
    }

    private boolean say(long t,NaveStory.Line line){
        var who=line.who==BEARER?lamp:partner;
        next=voice.say(level,t,story,line,who,who==lamp?partner:lamp);
        turn++;
        return true;
    }
    private boolean waitForVisitor(long t){
        if(waiting==0){
            waiting=t+177;
            var pose=NaveTurn.cue(t,NaveTurn.KEEP,177);
            lamp.verse(pose);partner.verse(pose);
        }
        if(t<waiting || !guest.empty())return true;
        return agree(null,0) || end();
    }
    private boolean beginTransfer(long t,boolean pen){
        if(sheet==null || !sheet.ready(day()))return end();
        passing=t;handed=false;writing=pen;
        boolean sends=sheet.holder().equals(lamp.getUUID());
        int duration=NaveTurn.SPAN;
        lamp.verse(NaveTurn.cue(t,writing?NaveTurn.LISTEN:sends?NaveTurn.GIVE:NaveTurn.TAKE,duration));
        partner.verse(NaveTurn.cue(t,writing?NaveTurn.WRITE:sends?NaveTurn.TAKE:NaveTurn.GIVE,duration));
        return true;
    }
    private boolean putInHand(){
        var current=sheet;
        if(current==null || !together() || !current.ready(day()))return false;
        boolean sends=lamp.getUUID().equals(current.holder());
        var from=sends?lamp:partner;
        var to=sends?partner:lamp;
        if(!current.holder().equals(from.getUUID()))return false;
        var after=current.advance(current.stage()+1,partner.getUUID(),day(),current.change());
        if(after==current || !after.holder().equals(to.getUUID())
            || !current.pass(after,from.getInventory(),to.getInventory()))return false;
        after.write(lamp);sheet=after;
        var touch=book.lerp(lantern,.5).add(0,NaveTurn.HEIGHT,0);
        NaveSpeech.sound(level,touch,to==lamp,story.row());
        var key=after.subject();
        switch(after.stage()){
            case OUTWARD->Life.remember(partner,lamp,SHARED,key);
            case UNREAD->{
                Life.remember(partner,lamp,MET,key);
                if(after.signed())Life.remember(partner,after.singer(),REPORTED,key,lamp,0);
            }
            case RETURNING->{
                Life.remember(lamp,partner,HELP,key);
                Life.remember(partner,lamp,PROMISE,key);
            }
            case HOME->{
                after.display(partner);
                Life.remember(partner,lamp,KEPT,key);
                Life.remember(lamp,partner,RETURN,key);
                Life.remember(partner,after.reader(),HELP,key,lamp,0);
                var trust=confidence(partner);
                if(trust!=null && trust.paper().equals(after.paper()))
                    Life.remember(partner,trust.visitor(),KEPT,key,null,0);
            }
            default->throw new IllegalStateException("Unexpected delivery");
        }
        return true;
    }
    static int revision(boolean signed,int patience,int independence,int respect){
        // An unsigned page cannot become a private introduction.
        return signed && patience+25+Math.clamp(respect,-19,27)>=independence?PERSONAL_MARK:MARGIN_MARK;
    }
    private boolean putInMargin(){
        var current=sheet;
        if(current==null || current.stage()!=UNREAD || !current.reader().equals(partner.getUUID()))return false;
        var tie=Life.toward(partner,lamp.getUUID());
        int reply=revision(current.signed(),Life.trait(partner,PATIENCE),Life.trait(partner,INDEPENDENCE),
            tie.respect()+tie.trust()-tie.resentment());
        var after=current.advance(WRITTEN,partner.getUUID(),day(),reply);
        if(after==current || !current.annotate(after,partner.getInventory()))return false;
        after.write(lamp);sheet=after;
        after.display(partner);
        NaveSpeech.sound(level,book.lerp(lantern,.27).add(0,NaveTurn.HEIGHT,0),false,story.row());
        Life.remember(partner,lamp,SHARED,after.subject());
        return true;
    }
    private boolean closeVisit(){
        var current=sheet;
        if(current==null)return end();
        var done=current.advance(week?FINISHED:SETTLED,partner.getUUID(),day(),current.change());
        if(done!=current){
            done.write(lamp);
            Life.remember(partner,lamp,week?RETURN:FIRST_SUCCESS,done.subject());
            Life.remember(lamp,partner,week?SHARED:KEPT,done.subject());
        }
        return end();
    }
    private boolean follow(long t){
        if(sheet==null)return switch(turn){
            case 0->say(t,QUESTION);
            case 1->say(t,OFFER);
            case 2->say(t,DOUBT);
            case 3->say(t,SPACE);
            default->waitForVisitor(t);
        };
        if(week)return switch(turn){
            case 0->say(t,WEEK);
            case 1->say(t,QUESTION_BACK);
            case 2->say(t,END);
            default->closeVisit();
        };
        boolean one=sheet.change()==PERSONAL_MARK;
        if(desk)return switch(sheet.stage()){
            case OUTWARD->switch(turn){
                case 0->say(t,sheet.signed()?INTRODUCTION:UNSIGNED);
                case 1->say(t,BEFORE);
                default->beginTransfer(t,false);
            };
            case UNREAD->turn==2?say(t,EVIDENCE):beginTransfer(t,true);
            case WRITTEN->turn==3?say(t,one?PERSONAL:COMMON):beginTransfer(t,false);
            default->end();
        };
        return switch(sheet.stage()){
            case FOLDED->beginTransfer(t,false);
            case RETURNING->turn==0?say(t,one?TOKEN:MARGIN):beginTransfer(t,false);
            case HOME->switch(turn){
                case 1->say(t,one?MEETING:RELIEF);
                case 2->say(t,LAST);
                default->closeVisit();
            };
            default->end();
        };
    }
    private boolean tick(long t){
        if(t==checked)return visit(lamp)==this;
        checked=t;
        if(!present() || t<began || t-began>=LIMIT)return end();
        if(!arrived){
            if(!together())return t-began<286 || end();
            arrived=true;
            next=t+16;
            lamp.verse(NaveTurn.cue(t,NaveTurn.KEEP,16));
            partner.verse(NaveTurn.cue(t,NaveTurn.KEEP,16));
        }
        if(!inPlace(true))return end();
        voice.tick(level,t);
        if(!guest.empty()){
            var p=listener();
            if(p==null)guest=guest.release();
            else if(!holds(p) || !near(p) || !FolkTalk.listening(p,partner))leave(p);
        }
        if(passing>0){
            long age=t-passing;
            if(!handed && age>=NaveTurn.CONTACT){
                if(age!=NaveTurn.CONTACT || !together() || !(writing?putInMargin():putInHand()))return end();
                handed=true;
            }
            if(age<NaveTurn.SPAN)return true;
            passing=0;
        }
        if(t<next || Utterance.speaking(lamp) || Utterance.speaking(partner))return true;
        return follow(t);
    }
}
