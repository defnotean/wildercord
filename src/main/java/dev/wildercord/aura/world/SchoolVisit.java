package dev.wildercord.aura.world;

import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

/** One seat in an exchange already on the ground. The visitor sees
 * only words that have actually been spoken. The pair's new ending
 * is performed in the world before either can retell it. */
final class SchoolVisit {
    static final int ASK=-40, ABOUT=-41, OFFER=-42, GIVE=-43, LEAVE=-44, DECIDE=-50;
    enum Matter { PRIVATE, KNOT, TRAINING, PLATFORM, WORK, STORY }
    enum Answer {
        LOOP, COUNT, HEELS, WRISTS, SHARE, FIRST, LATE, LISTEN, REST, HANDS, ASK_BOTH, BREAD;
        String id(){return name().toLowerCase(Locale.ROOT);}
        String topic(){return "guest_"+id();}
        int route(){return DECIDE-ordinal();}
        boolean dispute(){return this==FIRST || this==LATE;}
        int change(){return dispute()?-3:this==SHARE?6:3;}
        Event toPlayer(boolean opener){
            if(dispute())return (this==FIRST)==opener?Event.SHARED:Event.RIVAL;
            return switch(this){
                case HEELS,WRISTS->Event.SHARED;
                case SHARE->Event.REPAIR;
                case LISTEN->Event.CONFIDENCE;
                case BREAD->opener?Event.FED:Event.MET;
                default->opener?Event.RETURN:Event.SHARED;
            };
        }
    }
    private static final Answer[] ALL=Answer.values();
    private static final String PREFIX="sect.wildercord.join.";
    private static final String MEMORY="seat/";
    private static Component text(String word,Object... args){return Component.translatable(PREFIX+word,args);}
    private static Choice pick(String label,int route){return new Choice(text("choice."+label),route);}
    static Choice ask(){return pick("ask",ASK);}
    static Component busy(){return text("busy");}
    static boolean accepts(int route){
        return route<=ASK && route>=LEAVE || route<=DECIDE && route>DECIDE-ALL.length;
    }
    /** Revalidate the current turn even for inline replies. A bread
     * confirmation cannot be turned into an old choice from the menu. */
    static boolean current(int route,boolean joined,boolean confirming,boolean closed){
        if(closed || !accepts(route))return false;
        if(route==LEAVE)return true;
        if(!joined)return route==ASK;
        if(confirming)return route==GIVE;
        return route!=GIVE && route!=ASK && route!=Answer.BREAD.route();
    }
    static Answer branch(String topic){
        if(!topic.startsWith("guest_"))return null;
        for(var a:ALL)if(topic.equals(a.topic()))return a;
        return null;
    }
    static Component recall(String subject){
        if(!subject.startsWith(MEMORY))return null;
        for(var a:ALL)for(int side=0;side<=1;side++)
            if(subject.equals(MEMORY+a.id()+"/"+side))return text("remember."+a.id()+"."+side);
        return null;
    }
    static Matter subject(String topic){
        return switch(topic){
            case "confide","quiet","after_home","after_rest","votary","reply_votary"->Matter.PRIVATE;
            case "novice","reply_novice"->Matter.KNOT;
            case "quarrel","after_repair","guest_first","guest_late"->Matter.PLATFORM;
            case "news3","news6","intermediate","reply_intermediate"->Matter.TRAINING;
            default->topic.startsWith("art_") || topic.startsWith("bout_")?Matter.TRAINING:
                topic.startsWith("job_")?Matter.WORK:Matter.STORY;
        };
    }
    static List<Answer> choices(Matter subject,int turn){
        return switch(subject){
            case KNOT->List.of(Answer.LOOP,Answer.COUNT);
            case TRAINING->List.of(Answer.HEELS,Answer.WRISTS,Answer.REST);
            case PLATFORM->turn<2?List.of(Answer.SHARE):List.of(Answer.SHARE,Answer.FIRST,Answer.LATE);
            case WORK->List.of(Answer.HANDS,Answer.REST);
            case PRIVATE->List.of(Answer.LISTEN);
            case STORY->List.of(Answer.ASK_BOTH,Answer.REST);
        };
    }
    static boolean willing(Matter topic,int bond,boolean warm,int fear,int resentment){
        return resentment<13 && fear<12 && (topic!=Matter.PRIVATE || warm || bond>=33);
    }
    private static boolean wants(SectMember actor,ServerPlayer p,Matter topic){
        var tie=Life.toward(actor,Life.identity(p));
        return willing(topic,Friendship.of(p,actor).affinity(),tie.warm(),tie.fear(),tie.resentment());
    }
    private static boolean visible(SectMember m,ServerPlayer p){
        return m.level()==p.level() && !m.isRemoved() && Knock.peaceful(m) && p.distanceToSqr(m)<=36
            && m.hasLineOfSight(p) && p.hasLineOfSight(m);
    }
    static boolean near(SectMember left,SectMember right,ServerPlayer p){
        return !p.isRemoved() && Knock.peaceful(p) && visible(left,p) && visible(right,p)
            && left.distanceToSqr(right)<=24 && left.hasLineOfSight(right) && right.hasLineOfSight(left);
    }

    final SectMember target,first,second;
    final ServerPlayer player;
    final long id,opened;
    final int turn;
    private final String topic;
    private final Matter matter;
    private boolean joined,confirmed,closed;
    private Answer choice;
    private long lease;
    SchoolVisit(SectMember target,ServerPlayer p,SectMember opener,SectMember listener,String topic,int turn,long now){
        this.target=target;
        player=p;
        first=opener;
        second=listener;
        this.topic=topic;
        this.turn=turn;
        opened=now;
        matter=subject(topic);
        id=(now<<5)|1L|turn<<1;
    }
    boolean owns(SectMember m,ServerPlayer guest){return target==m && player==guest;}
    boolean reading(long now){
        if(now-opened>620 || !near(first,second,player) || !Knock.free(player,target))return false;
        if(lease==0)return true;
        if(now>=lease)return false;
        if(now+80>=lease){
            if(!Knock.reserve(player,target,240))return false;
            lease=now+240;
        }
        return true;
    }
    void release(){
        if(lease>0 && !player.isRemoved())Knock.finish(player,target);
        lease=0;
    }
    static Page gone(){return new Page(text("gone"),0);}
    private String name(SectMember m){return m.person().nameIn(m.campus());}
    private boolean feedable(){
        return SectVisits.ordinary(player.getMainHandItem(),Items.BREAD)
            && !player.isUsingItem() && !target.life().full() && !target.life().ateRecently(target.level().getGameTime())
            && Friendship.of(player,target).available(Part.MEAL,Friendship.day(target));
    }
    private boolean available(Answer reply){
        return !CourtCoach.teach(reply) || CourtCoach.free(first) && CourtCoach.free(second);
    }
    private Page options(Component question){
        var answers=new ArrayList<Choice>();
        for(var a:choices(matter,turn))if(available(a))answers.add(pick(a.id(),a.route()));
        if(matter!=Matter.PRIVATE && matter!=Matter.PLATFORM && feedable())answers.add(pick("offer",OFFER));
        answers.add(pick("about",ABOUT));
        answers.add(pick("leave",LEAVE));
        return new Page(question,answers,0);
    }
    Page answer(int route){
        long now=target.level().getGameTime();
        if(!current(route,joined,confirmed,closed) || !reading(now))return gone();
        if(route==LEAVE){
            closed=true;
            return new Page(text("leave"),0);
        }
        if(!wants(first,player,matter) || !wants(second,player,matter)){
            closed=true;
            return new Page(text("space"),0);
        }
        if(route==ASK && !joined){
            if(!Knock.reserve(player,target,240))return gone();
            joined=true;
            lease=now+240;
            return options(text("welcome."+matter.name().toLowerCase(Locale.ROOT),name(first),name(second)));
        }
        if(!joined)return gone();
        if(route==ABOUT){
            var speaker=(turn&1)==0?first:second;
            var partner=speaker==first?second:first;
            var line=Component.translatable("sect.wildercord.live.pair."+topic+"."+turn,name(partner));
            return options(text("heard",name(speaker),line));
        }
        if(route==OFFER && feedable() && matter!=Matter.PRIVATE && matter!=Matter.PLATFORM){
            confirmed=true;
            return new Page(text("bread",name(target)),0,pick("give",GIVE),pick("leave",LEAVE));
        }
        Answer selected;
        if(route==GIVE && confirmed){
            confirmed=false;
            if(!feedable()){closed=true;return new Page(text("changed"),0);}
            var item=player.getMainHandItem();
            var meal=item.get(DataComponents.FOOD);
            if(meal==null || !target.life().feed(meal.nutrition(),now))return gone();
            item.consume(1,player);
            Friendship.record(player,target,Part.MEAL,9,0);
            selected=Answer.BREAD;
            target.company().snack();
        }else{
            if(route>DECIDE || route<=DECIDE-ALL.length)return gone();
            selected=ALL[DECIDE-route];
            if(!choices(matter,turn).contains(selected) || !available(selected))return gone();
        }
        choice=selected;
        closed=true;
        // The judgment was heard. The pair still have to answer in
        // person before it can alter their relationship with each other.
        var left=choice==Answer.BREAD?target:first;
        var right=left==first?second:first;
        Life.remember(left,player,choice.toPlayer(true),MEMORY+choice.id()+"/0");
        Life.remember(right,player,choice.toPlayer(false),MEMORY+choice.id()+"/1");
        Life.remember(player,left,choice==Answer.BREAD?Event.GIFT:Event.MET,MEMORY+choice.id()+"/0");
        return new Page(text("answer."+choice.id()),0);
    }

    CourtPeers.Scene ending(SectMember left){
        if(choice==null)return null;
        var opener=choice==Answer.BREAD?(first==target?second:first):first;
        return new CourtPeers.Scene(choice.topic(),opener!=left,0,0,Life.identity(player));
    }
}
