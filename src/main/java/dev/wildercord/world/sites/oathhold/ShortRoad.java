package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static java.lang.Math.*;

/** A short invitation, issued in person. AfterWork retains the only MOVE
 * goal and retraces its usual map, including after a disconnect. A caller
 * has no ticket, entity reference, or knowledge of a guest in another area. */
final class ShortRoad {
    enum Stage { LOOK, ASK, LEAD, REST, RETURN }
    static final int GO=61,QUIET=62,LATER=63,PASS=64,SPACE=65,STORY=66,RETURN=67;
    private final OathholdCitizen me;
    private final AfterWork day;
    // The only durable appointment is one the guest deliberately deferred.
    private long later;
    private UUID deferred=LifeHistory.NONE;
    private InPassing reason=InPassing.OLD_FRIEND;
    private long until,stageAt,expires,unseen,apart;
    private int faults;
    private boolean quiet,answered;
    private UUID guest=LifeHistory.NONE;
    private @Nullable Stage stage;
    ShortRoad(OathholdCitizen who){me=who;day=me.day();}
    private long now(){return me.level().getGameTime();}
    private long sky(){return me.level().getOverworldClockTime();}
    private @Nullable ServerPlayer visitor(ServerLevel level){
        return level.getEntity(guest) instanceof ServerPlayer p?p:null;
    }
    void save(ValueOutput out){
        if(later<=0)return;
        out.putLong("NextStroll",later);
        out.putString("StrollFriend",deferred.toString());
        out.putString("StrollReason",reason.name());
    }
    void load(ValueInput in){
        later=in.getLongOr("NextStroll",0L);
        if(later<=0)return;
        try{
            deferred=UUID.fromString(in.getStringOr("StrollFriend",""));
            reason=InPassing.valueOf(in.getStringOr("StrollReason",""));
        }catch(IllegalArgumentException e){later=0;deferred=LifeHistory.NONE;}
    }
    boolean busy(){return stage!=null;}
    @Nullable Stage stage(){return stage;}
    long signature(){return stage==null?0:(stageAt*313+stage.ordinal())^guest.getLeastSignificantBits();}
    boolean privateTo(ServerPlayer p){return stage==null || guest.equals(p.getUUID());}
    private boolean occupied(){
        var h=day.home();
        return h==null || day.hours()==null || day.hours().essential() || day.hours().watch()
            || me.line()!=0 || me.calledOut() || me.atOars() || me.guardCue()!=0 || !me.ordinary()
            || me.isTrading() || !Knock.peaceful(me) || me.getHealth()<me.getMaxHealth()*.66F;
    }
    private boolean fits(){
        var h=day.home();
        return h!=null && day.hours()!=null && InPassing.room(day.hours(),sky(),h.leisure.last(),
            day.hunger(),day.fatigue()) && me.level().hasChunkAt(destination());
    }
    private BlockPos destination(){
        var h=day.home();
        return h==null?me.workplace():CivicRoads.at(h.origin(me.workplace()),h.leisure.end());
    }
    private String place(){return InPassing.there(day.home().leisure.place);}
    private boolean shy(){return Life.trait(me,SOCIABILITY)<38;}
    private void say(ServerPlayer p,String line){Aside.to(p,me,me.neighbourName(),line,true);}
    private void change(Stage next){stage=next;stageAt=now();apart=unseen=0;faults=0;}

    void notice(ServerLevel level){
        if(busy() || day.road()!=0 || day.goal()!=Task.DUTY || occupied() || !me.freeForWork()
                || !me.onGround() || me.doorstep()!=0 || me.distanceToSqr(Vec3.atBottomCenterOf(me.workplace()))>4)return;
        if(later>0){
            if(sky()<later)return;
            if(sky()-later>3L*CityHours.DAY){
                later=0;deferred=LifeHistory.NONE;
                return;
            }
            if(level.getEntity(deferred) instanceof ServerPlayer p && eligible(p,true))ask(p,reason);
            return;
        }
        var life=Life.history(me);
        if(life.ties().isEmpty())return;
        // Only examine people with a prior tie. Bounded by LifeHistory.
        for(var b:life.ties().reversed()){
            if(b.fear()>7 || b.resentment()>12 || !(level.getEntity(b.who()) instanceof ServerPlayer p)
                || !eligible(p,false))continue;
            var why=InPassing.forGuest(life,Life.identity(me),p.getUUID(),now(),Life.trait(me,SOCIABILITY),
                Life.trait(me,SENSITIVITY),Life.trait(me,COURAGE),
                me.archetype()==OathholdCitizenRules.Archetype.BAKER_COOK);
            if(why==InPassing.LOAF && day.call().thanked())continue;
            if(why!=null && ask(p,why))return;
        }
    }
    private boolean eligible(ServerPlayer p,boolean again){
        if(!Knock.space(p).welcomes(now()) || p.isInvisible() || !Knock.peaceful(p) ||
            me.distanceToSqr(p)>(again?121:shy()?49:100) || abs(me.getY()-p.getY())>1.6)return false;
        var tie=Life.toward(me,p.getUUID());
        var refusal=Life.history(me).last(p.getUUID(),REFUSED);
        return tie.resentment()<=12 && tie.fear()<=7 &&
            (refusal==null || now()-refusal.when()>=(refusal.subject().equals("space outside")?7L:1L)*CityHours.DAY);
    }
    private boolean ask(ServerPlayer p,InPassing why){
        if(!fits() || !Knock.begin(p,me))return false;
        later=0;deferred=LifeHistory.NONE;
        reason=why;
        guest=p.getUUID();quiet=answered=false;
        change(Stage.LOOK);
        until=now()+218;
        expires=now()+800;
        if(why==InPassing.LOAF)day.call().thank();
        Life.remember(me,p,INVITED,"walk to "+place());
        if(!shy()){
            me.triggerWorkSwing();
            say(p,reason.hail(p.getGameProfile().name(),false));
        }
        return true;
    }
    private void end(@Nullable ServerPlayer p){
        if(p!=null)Knock.finish(p,me);
        stage=null;guest=LifeHistory.NONE;
        me.getNavigation().stop();
        day.feet.loseWay();
    }
    void check(ServerLevel l){
        if(stage==null)return;
        var p=visitor(l);
        boolean waiting=stage==Stage.ASK || stage==Stage.LOOK;
        if(p==null || now()>=expires || !Knock.peaceful(p) || occupied() || p.isInvisible()
            || me.distanceToSqr(p)>17*17 || !Knock.free(p,me) || OathholdLaw.isWanted(p)
            || OathholdJustice.isPersecuted(p) || waiting && Knock.space(p).frequency()==Knock.NEVER
            || day.hours().sleeping(sky()) || day.hunger()>=86 || day.fatigue()>=90){
            end(p);return;
        }
        if(FolkTalk.listening(p,me)){
            // Reading is not an absence. Do not advance the walk behind
            // the menu or let a second player activate an exposed branch.
            until=min(now()+330,expires);
            return;
        }
        if(!me.freeForWork() || waiting && (now()>=until || p.isUsingItem()
            || p.containerMenu!=p.inventoryMenu || FolkTalk.inConversation(p)))end(p);
    }

    // Navigation can finish a whole paving stone short of its goal.
    // On a level, clear approach take the final steps in person. Keep
    // the same speaking distance, and use navigation for any detour.
    static Vec3 stride(Vec3 gap,double pace,boolean shy){
        if(abs(gap.y)>.24 || gap.lengthSqr()<=6.25 || gap.horizontalDistanceSqr()>42.25)return Vec3.ZERO;
        double d=gap.horizontalDistance();
        double step=min(d-2.28,min(.135,pace)*(shy?.63:.81));
        return new Vec3(gap.x*step/d,0,gap.z*step/d);
    }
    private boolean approach(ServerLevel level,Vec3 gap){
        if(!me.onGround())return false;
        var step=stride(gap,day.hours().speed(),shy());
        if(step==Vec3.ZERO)return false;
        var to=BlockPos.containing(me.position().add(step));
        if(!level.hasChunkAt(to) || !level.getFluidState(to).isEmpty())return false;
        var floor=to.below();
        var support=level.getBlockState(floor);
        if(!support.isCollisionShapeFullBlock(level,floor) || !support.getFluidState().isEmpty() ||
            support.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK))return false;
        var pass=me.getBoundingBox().expandTowards(step);
        if(!level.noCollision(me,pass) || !level.getEntitiesOfClass(LivingEntity.class,pass,
                a->a!=me && a.isAlive() && !a.isSpectator()).isEmpty())return false;
        me.getNavigation().stop();
        me.setXxa(0);me.setZza(0);
        me.move(MoverType.SELF,step);
        faults=0;
        return true;
    }

    /** Called by the existing schedule, never by a parallel movement goal. */
    boolean move(ServerLevel l){
        var p=visitor(l);
        if(stage==null || p==null)return false;
        long age=now()-stageAt;
        double r=me.distanceToSqr(p);
        boolean see=me.hasLineOfSight(p);
        if(!see){
            if(unseen==0)unseen=now();
            if(now()-unseen>(stage==Stage.LOOK?14:79)){end(p);return false;}
        }else unseen=0;
        if(stage==Stage.LOOK || stage==Stage.ASK){
            var d=p.position().subtract(me.position());
            day.feet.look(d.x,d.z,.33F);
            me.getLookControl().setLookAt(p,24,18);
            if(stage==Stage.ASK){
                me.showTask(Task.TALK);
                if(r>31 || !see && now()-unseen>17)end(p);
                return true;
            }
            if(see && r<=6.25){
                me.getNavigation().stop();
                change(Stage.ASK);until=now()+315;
                me.triggerWorkSwing();
                say(p,shy()?reason.hail(p.getGameProfile().name(),true):
                    "A little air? I'm going to "+place()+".");
                return true;
            }
            if(!see){me.getNavigation().stop();return true;}
            me.showTask(Task.LEAVE);
            if(shy() && age<19)return true;
            if(approach(l,d))return true;
            if(age%16==1 || me.getNavigation().isDone() && age%9==0){
                var nav=me.getNavigation();
                var stop=p.position().add(new Vec3(d.x,0,d.z).normalize().scale(-1.67));
                if(!nav.moveTo(stop.x,stop.y,stop.z,shy()?.375:.492) && ++faults>=3)end(p);
            }
            return true;
        }
        if(stage==Stage.REST){
            me.showTask(quiet?Task.RECOVER:Task.TALK);
            me.getLookControl().setLookAt(p,22,17);
            if(age>=(quiet?226:318) || r>49){
                if(!quiet && r<49 && see)say(p,"I'd better go back. Come with me if you like.");
                change(Stage.RETURN);
            }
            return true;
        }
        boolean back=stage==Stage.RETURN;
        if(!back && (r>30 || !see)){
            me.getNavigation().stop();
            me.getLookControl().setLookAt(p,27,19);
            if(apart==0)apart=now();
            if(now()-apart==63 && see && !quiet)say(p,"I'll wait here for you.");
            if(now()-apart>=224){end(p);return false;}
            return true;
        }
        apart=0;
        var h=day.home();
        var pace=min(day.hours().speed(),quiet?.101:.121);
        var result=day.feet.go(h.origin(me.workplace()),h.leisure,back,pace);
        switch(result){
            case UNLOADED,BLOCKED->{
                if(see)say(p,"I can't get through. Let's go back.");
                end(p);
            }
            case WALKING->{
                me.showTask(Task.STROLL);
                if(!quiet && !back && age==53 && see)
                    say(p,reason==InPassing.LOAF?"Do you always take the heel? People have surprisingly firm opinions about it.":
                        "Just along here. This is my favourite bit of the walk.");
            }
            case ARRIVED->{
                me.getNavigation().stop();
                if(back){
                    if(see && r<36 && !quiet)say(p,reason.returnLine());
                    end(p);
                }else if(see && r<23){
                    change(Stage.REST);
                    me.getLookControl().setLookAt(p,32,19);
                    var place=h.leisure.place;
                    String moment="break at "+InPassing.there(place);
                    Life.remember(me,p,TRIP,moment);
                    Life.remember(p,me,TRIP,moment);
                    say(p,InPassing.at(place,quiet));
                }
            }
        }
        return true;
    }

    private static FolkTalk.Choice choice(String words,int code){
        return new FolkTalk.Choice(Component.literal(words),code);
    }
    private static FolkTalk.Page tell(String words,FolkTalk.Choice... replies){
        return new FolkTalk.Page(Component.literal(words),0,replies);
    }
    boolean walking(){return stage==Stage.LEAD || stage==Stage.REST || stage==Stage.RETURN;}
    private boolean belongs(ServerPlayer p){
        return stage!=null && guest.equals(p.getUUID()) && me.level()==p.level() && !occupied()
            && Knock.peaceful(p) && Knock.free(p,me) && me.distanceToSqr(p)<=36 && me.hasLineOfSight(p)
            && now()<expires && !OathholdLaw.isWanted(p) && !OathholdJustice.isPersecuted(p);
    }
    FolkTalk.@Nullable Page conversation(ServerPlayer p,int next,String from){
        if(next!=FolkTalk.INTRO && (next<GO || next>RETURN))return null;
        if(!belongs(p)){
            if(next==FolkTalk.INTRO)return null;
            return tell("We've lost each other in the street. Another day.");
        }
        if(stage==Stage.LOOK || stage==Stage.ASK){
            if(Knock.space(p).frequency()==Knock.NEVER){
                end(p);return tell("I'll let you get on.");
            }
            if(next==FolkTalk.INTRO){
                me.getNavigation().stop();
                change(Stage.ASK);
                return tell(reason.hello(place(),from),choice("Walk with me.",GO),
                    choice("Let's have a quiet walk.",QUIET),choice("Ask me tomorrow.",LATER),
                    choice("I can't today.",PASS),choice("Give me a few days to myself.",SPACE));
            }
            if(stage!=Stage.ASK)return tell("Sorry. I thought I'd lost you.");
            if(next==LATER){
                deferred=guest;
                later=sky()+CityHours.DAY;
                Life.remember(me,p,PROMISE,"ask again tomorrow");
                end(p);
                return tell("I'll watch for you here tomorrow, around this time.");
            }
            if(next==PASS || next==SPACE){
                Life.remember(me,p,REFUSED,next==PASS?"declined walk":"space outside");
                end(p);return tell(next==PASS?"Next time, then.":"Of course. Come find me when you feel like it.");
            }
            if((next!=GO && next!=QUIET) || !fits()){
                end(p);return tell("I've run out of time. I'm sorry. Let's try another day.");
            }
            int limit=InPassing.allowance(day.home().leisure.last(),day.hours().speed())+660;
            if(!Knock.reserve(p,me,limit)){end(p);return tell("You're needed elsewhere. Go on.");}
            quiet=next==QUIET;
            change(Stage.LEAD);
            expires=now()+limit;
            return tell(quiet?"Just the two of us, then.":"I'll lead. If we get separated I'll wait at the next turn.");
        }
        if(next==RETURN){
            change(Stage.RETURN);return tell("We'll go back the way we came.");
        }
        if(stage==Stage.REST){
            if(next==STORY && !answered){
                answered=true;
                Life.remember(me,p,CONFIDENCE,"the quiet spot");
                return tell("I used to come here when I didn't know a soul on this street. I'd make up a life for each window. "+
                    "The funny thing is, now I know some of them, I had it all quite wrong.",
                    choice("Let's stay a little.",FolkTalk.INTRO),choice("Let's head back.",RETURN));
            }
            if(!answered)return tell("A little easier to breathe here, isn't it?",choice("How did you find this place?",STORY),
                choice("Let's go back.",RETURN));
            return tell("We have a little longer.",choice("Let's go back.",RETURN));
        }
        if(stage==Stage.RETURN)return tell("You needn't walk all the way back. It was good to have you along.");
        return tell("Just along here, to "+place()+".",choice("Let's head back instead.",RETURN));
    }
}
