package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RelicBook.*;
import static dev.wildercord.folk.RelicPress.*;

record RelicWindow(OathholdCitizen friend,ServerPlayer p,Family part) {
    static final int OPEN=34100;
    private static final int PERMISSION=OPEN+1,QUIET=OPEN+2,WHY=OPEN+3,SHOW=OPEN+4,
        WEAPON=OPEN+5,TOOL=OPEN+6,FIRST=OPEN+7,SECOND=OPEN+8,UNDO=OPEN+9,CANCEL=OPEN+10,
        NEWS=OPEN+11,SIGN=OPEN+12;
    private static final Choice HOME=ask("bed",0),BACK=ask("back",OPEN);
    private Page page(String key,Object...args){return new Page(words(part,key,args),0,BACK,HOME);}
    private Page changed(){return new Page(text("changed"),0,BACK,HOME);}
    private Page start(int route){
        boolean b=Quilt.read(p).turned(part.gift);
        if(route==WHY)return page(b?"bed.b":"bed.a");
        if(route!=PERMISSION && route!=QUIET)return new Page(words(part,b?"begin.b":"begin.a"),0,
            ask(part,"name",PERMISSION),ask(part,"quiet",QUIET),ask(part,"why",WHY),HOME);
        var s=Story.begin(part,p.getUUID(),Life.identity(friend),friend.workplace(),b,route==PERMISSION);
        if(!save(p,null,s))return changed();
        share(friend,p,CONFIDENCE,part,s.named()?"signed":"private");
        p.sendSystemMessage(task(s));
        return page(s.named()?"signed":"private");
    }
    private Page ready(int route,Story s){
        if(route==WEAPON || route==TOOL){
            var choice=route==WEAPON?Relic.WEAPON:Relic.TOOL;
            return new Page(words(part,route==WEAPON?"edge":"support",label(part,choice)),0,
                ask("order",route==WEAPON?FIRST:SECOND),BACK,HOME);
        }
        if(route==FIRST || route==SECOND){
            var item=route==FIRST?Relic.WEAPON:Relic.TOOL;
            var after=s.request(Life.identity(friend),item);
            if(!save(p,s,after))return changed();
            p.sendSystemMessage(task(after));
            return page("sealed",label(part,item));
        }
        return new Page(text("available"),0,new Choice(label(part,Relic.WEAPON),WEAPON),
            new Choice(label(part,Relic.TOOL),TOOL),ask("terms",SIGN),HOME);
    }
    private Page ordered(int route,Story s){
        if(route==UNDO)return new Page(text("cancel.ask"),0,ask("cancel",CANCEL),BACK,HOME);
        if(route==CANCEL){
            if(!save(p,s,s.cancel(Life.identity(friend))))return changed();
            return new Page(text("cancelled"),0,BACK,HOME);
        }
        return new Page(task(s),0,ask("undo",UNDO),ask("terms",SIGN),HOME);
    }
    Page page(int route,@Nullable Story s){
        if(s==null)return start(route);
        if(route==WHY)return page(s.reverse()?"bed.b":"bed.a");
        if(route==SIGN)return new Page(text("law"),0,BACK,HOME);
        return switch(s.stage()){
            case HOME->{
                if(route!=SHOW)yield new Page(words(part,s.named()?"hear.name":"hear.secret",s.shop().maker()),0,
                    ask(part,"show",SHOW),ask(part,"why",WHY),HOME);
                var finished=s.learn(Life.identity(friend));
                if(!save(p,s,finished))yield changed();
                share(friend,p,KEPT,part,s.reverse()?"reverse":"cloth");
                yield new Page(words(part,s.field().orElseThrow().apex()?"honour":"lesson"),0,ask("choose",OPEN),HOME);
            }
            case READY->ready(route,s);
            case ORDERED->ordered(route,s);
            case RETURN->route==NEWS?new Page(news(friend,p,s,HOST),0,ask("choose",OPEN),HOME):
                new Page(task(s),0,ask(part,"news",NEWS),ask(part,"why",WHY),HOME);
            default->new Page(task(s),0,ask(part,"why",WHY),BACK,HOME);
        };
    }
}
