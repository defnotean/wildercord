package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.EsraSignal.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

record EsraWindow(OathholdCitizen host,ServerPlayer p) {
    static final int OPEN=31100;
    private static final int GREEN=OPEN+1,THREE=OPEN+2,CHOOSE_GREEN=OPEN+3,CHOOSE_THREE=OPEN+4,
        MOUNT=OPEN+5,FIT=OPEN+6,SHARE=OPEN+7,REPEAT=OPEN+8,LESSON=OPEN+9,BUY=OPEN+10,
        REPORT=OPEN+11,NOTES=OPEN+12;
    private static final Choice HOME=option("cloth",0),BACK=option("star",OPEN),GUIDE=option("how",LESSON);
    private Page reply(String key,Object...args){return new Page(words(key,args),0,BACK,HOME);}
    private Page invite(int route){
        boolean wind=Quilt.read(p).turned(Keepsake.HORN);
        if(route==GREEN || route==THREE){
            boolean green=route==GREEN;
            return new Page(words(green?"choice.green":"choice.three"),0,
                option("decide",green?CHOOSE_GREEN:CHOOSE_THREE),BACK,HOME);
        }
        if(route!=CHOOSE_GREEN && route!=CHOOSE_THREE)return new Page(words(wind?"waves":"glass"),0,
            option("green",GREEN),option("three",THREE),HOME);
        var call=route==CHOOSE_GREEN?Call.GREEN:Call.THREE;
        var note=EsraLog.begin(host.workplace(),wind,call,day(p),now(p));
        save(p,note);
        recall(host,p,CONFIDENCE,"choose."+call.id());
        p.sendSystemMessage(location(note));
        return reply(wind==(call==Call.THREE)?"match":"contrary");
    }
    private Page known(int route,EsraLog note){
        if(route==SHARE)return new Page(hear(p,host,note,ESRA),0,BACK,HOME);
        if(route==LESSON)return new Page(location(note),0,BACK,HOME);
        if(route==REPEAT){
            if(!note.ready(day(p),now(p)) || !note.later(day(p),now(p)))return reply("giveit");
            return new Page(words("backup"),0,option("pay",BUY),BACK,HOME);
        }
        if(route==BUY)return new Page(fit(p,host,note,ESRA,false),0,BACK,HOME);
        var menu=new ArrayList<Choice>();
        if(note.last().isPresent())menu.add(option(note.hears(ESRA)?"remember":"confide",SHARE));
        if(!note.full())menu.add(option("refill",REPEAT));
        menu.add(GUIDE);menu.add(HOME);
        return new Page(words(note.hears(ESRA) && note.uses()>2?"oldfriend":note.full()?"return":"news"),menu,0);
    }
    Page page(int route,@Nullable EsraLog note){
        if(note==null)return invite(route);
        if(note.learned())return known(route,note);
        if(note.step()==Step.HOME){
            if(route!=REPORT)return new Page(words("listen"),0,option("tell",REPORT),HOME);
            var next=note.returnVisit(host.workplace(),day(p),now(p));
            if(next==note)return reply("changed");
            save(p,next);
            recall(host,p,KEPT,"show."+note.call().id());
            note=next;
        }
        if(note.step()!=Step.TOLD){
            if(route==NOTES)p.sendSystemMessage(location(note));
            return new Page(words(route==NOTES?"read":"pending"),0,option("notes",NOTES),HOME);
        }
        if(route==FIT)return new Page(fit(p,host,note,ESRA,true),0,BACK,HOME);
        if(route==MOUNT)return new Page(words("pearl"),0,option("fit",FIT),BACK,HOME);
        return new Page(words(note.mark().rain()?"wetcoat":"clear",keeper(note),note.mark().depth()),0,
            option("offer",MOUNT),HOME);
    }
}
