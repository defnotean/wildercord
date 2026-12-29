package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.SecondWick.*;
import static dev.wildercord.world.sites.oathhold.WickDay.*;

/** A fourth, optional topic. Keep the seven boats, their questions
 * and their original button positions available at every stage. */
final class WickConversation {
    private WickConversation(){}
    static final int JOIN=10, WHY=11, THREAD=12, DUE=13, UNDO=14, NOTE=15,
        SORRY=16, PATCH=17, WATCH=18, NOT_TONIGHT=19, NO=20, LEAVE=21, CONFIRM=22, CARGO=23;
    static Component text(String key){return Component.translatable("dialogue.wildercord.wick."+key);}
    private static Choice ask(String key,int route){return new Choice(text("ask."+key),route);}
    private static Choice back(){return ask("back",0);}
    private static Choice question(){return ask("story",JOIN);}
    private static Page reply(String key,Choice... menu){return new Page(text(key),1,menu);}
    private static Page done(String key){return reply(key,back());}
    private static Page spoken(OathholdCitizen a,ServerPlayer p,String key,Choice... menu){
        String id=(a.stevedore().id()==DIVER?"leonid/":"alix/")+key;
        say(a,p,id,Utterance.PRIVATE);
        return reply("voice."+id.replace('/','.'),menu);
    }
    private static Page add(Page old,Choice choice){
        if(old.menu().size()>=6)return old;
        var out=new ArrayList<>(old.menu());
        out.add(choice);
        return new Page(old.words(),List.copyOf(out),old.remember());
    }
    private static boolean admits(OathholdCitizen a,ServerPlayer p){
        return a.level()==p.level() && a.isAlive() && a.willing(p) && a.hurtTime==0 && SeventhPane.valid(p)
            && a.distanceToSqr(p)<=36 && p.hasLineOfSight(a) && !a.isInvisibleTo(p);
    }
    static Page offer(OathholdCitizen a,ServerPlayer p,int route,Page old){
        if(route!=0 && route<JOIN)return old;
        if(!admits(a,p))return route==0?old:done("stop");
        var d=read(a);
        if(d==null || d.turn()<4)return route==0?old:done("stop");
        boolean diver=a.stevedore().id()==DIVER;
        long sky=p.level().getOverworldClockTime();
        long now=p.level().getGameTime();
        var who=p.getUUID();
        boolean own=d.owns(who);
        if(route==0){
            String ask=d.light()>0?"lights":d.friends(who) && !diver && d.invitation()==INVITED?"invited":
                d.owes(who,sky)?"owe":own && d.broken()?"sorry":d.choice()==OPEN?"join":"story";
            return add(old,ask(ask,JOIN));
        }
        boolean open=d.publicChoice(sky);
        if(route==LEAVE)return done("leave");
        if(route==WHY)return reply(diver?"needle":"husband",ask("cargo",CARGO),question(),back());
        if(route==CARGO)return reply("crate",ask("ship",1),question(),back());
        if(route==THREAD || route==DUE || route==UNDO || route==NOTE){
            boolean give=route==THREAD;
            if(!open && !(give && d.owes(who,sky)))return done("changed");
            if(!diver && give)return done("diver");
            boolean advice=route==UNDO || route==NOTE;
            var other=partner(p.level(),d,!diver);
            if(advice && (!together(a,other) || other.distanceToSqr(p)>36 || !p.hasLineOfSight(other)))
                return done("together");
            int path=give?open?GIFT:KEPT:route==DUE?PROMISE:route==UNDO?UNPICK:BLAME;
            var next=d.choose(path,who,sky,now);
            if(d==next)return done("changed");
            if(give && !WickStock.transfer(p.getInventory(),a.getInventory()))return reply("none",question(),back());
            write(p.level(),next);
            Utterance.stop(a);
            if(other!=null && together(a,other))Utterance.stop(other);
            switch(path){
                case GIFT,KEPT -> {
                    Life.remember(a,who,path==KEPT?Event.KEPT:Event.GIFT,WICK,null,1);
                    Life.remember(p,a,Event.SHARED,WICK);
                    return spoken(a,p,"carry",question(),back());
                }
                case PROMISE -> {
                    Life.remember(a,p,Event.PROMISE,WICK);
                    Life.remember(p,a,Event.PROMISE,WICK);
                    return done("time");
                }
                default -> {
                    var l=diver?a:other;
                    var trimmer=diver?other:a;
                    Life.remember(l,who,path==UNPICK?Event.HELP:Event.REPORTED,POCKET,trimmer,0);
                    Life.remember(trimmer,who,path==UNPICK?Event.SHARED:Event.REFUSED,POCKET,l,0);
                    Life.remember(p,l,path==UNPICK?Event.TRAINED:Event.REPORTED,POCKET);
                    if(path==BLAME)Life.remember(l,trimmer,Event.RIVAL,POCKET);
                    return done(path==UNPICK?"slow":"sharp");
                }
            }
        }
        if(route==SORRY){
            if(!diver)return done("diver");
            var next=d.sorry(who);
            if(d==next)return done("changed");
            write(p.level(),next);
            Life.remember(a,p,Event.APOLOGY,POCKET);
            Life.remember(p,a,Event.APOLOGY,POCKET);
            return reply("apology",ask("repair",PATCH),back());
        }
        if(route==PATCH){
            if(!diver || !own || !d.apology() || d.hand()!=PASSED)return done("changed");
            if(!WickStock.transfer(p.getInventory(),a.getInventory()))return reply("none",question(),back());
            write(p.level(),d.handling(MENDING,now+22));
            Life.remember(p,a,Event.GIFT,POCKET);
            return done("mending");
        }
        if(route==WATCH || route==NO || route==NOT_TONIGHT){
            if(diver || d.light()!=0)return done("changed");
            var next=d.answer(route==WATCH?ACCEPT:route==NO?DECLINE:LATER,who);
            if(d==next)return done("changed");
            write(p.level(),next);
            release(a,p);
            if(route==WATCH){
                Life.remember(a,p,Event.PROMISE,LAMP);
                return done("meet");
            }
            return done(route==NO?"no":"later");
        }
        if(route==CONFIRM){
            if(!open)return done("changed");
            return reply("time",ask("promise",DUE),question(),back());
        }
        if(route!=JOIN)return done("changed");
        if(open){
            var actions=new ArrayList<Choice>();
            if(diver)actions.add(ask("thread",THREAD));
            if(diver)actions.add(ask("time",CONFIRM));
            if(together(a,partner(p.level(),d,!diver))){
                actions.add(ask("unpick",UNDO));
                actions.add(ask("blame",NOTE));
            }
            actions.add(ask("why",WHY));
            actions.add(ask("leave",LEAVE));
            return new Page(text(diver?"join":"join_lamp"),List.copyOf(actions),1);
        }
        if(d.owes(who,sky)){
            if(!diver)return done("diver");
            return reply(sky>=d.morning()+WickDay.NOON?"grace":"time",ask("thread",THREAD),back());
        }
        if(own && d.broken() && d.hand()==PASSED){
            if(!diver)return done("diver");
            if(d.apology())return reply("apology",ask("repair",PATCH),back());
            if(d.result()==MISSED)return spoken(a,p,"late",ask("sorry",SORRY),back());
            return reply("blame",ask("sorry",SORRY),back());
        }
        if(!diver && d.friends(who) && d.invitation()==INVITED && d.light()==0){
            return reply("watch",ask("watch",WATCH),ask("later",NOT_TONIGHT),ask("no",NO));
        }
        if(d.result()==PENDING){
            if(!own)return reply("arranged",ask("why",WHY),back());
            if(d.choice()==GIFT || d.choice()==KEPT)return done(diver?"carry":"waiting");
            return done(d.choice()==UNPICK?"slow":"wait");
        }
        if(d.hand()<PASSED)return done(d.hand()==EMPTY?"waiting":"carrying");
        if(d.hand()==MENDING)return done("mending");
        if(d.hand()==MENDED)return done(diver?"pearls":"fixed");
        if(d.light()==3){
            if(own && d.invitation()==JOINED)return done(diver?"saw":"together_lights");
            if(own && d.invitation()==ABSENT)return diver?done("gone"):spoken(a,p,"late",back());
            return done(d.cut()?"cut":d.result()==HEM?"saved":"bright");
        }
        return done(d.light()>0?"looking":"watching");
    }
}
