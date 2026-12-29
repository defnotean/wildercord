package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.EsraSignal.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** The original keeper needs to hear the sighting before certifying
 * it. Someone on another coast can offer to start a new watch. */
record EsraLookout(Mob keeper,ServerPlayer p) {
    static final int OPEN=31000;
    private static final int AGREE=OPEN+1,REPORT=OPEN+2,TAKEOVER=OPEN+3,LOG=OPEN+4,
        SHARE=OPEN+5,TOPUP=OPEN+6,BUY=OPEN+7,HOW=OPEN+8;
    private static final Choice HOME=option("road",0),BACK=option("signal",OPEN),GUIDE=option("how",HOW);
    private static Page answer(String key,Object...args){return new Page(words(key,args),0,BACK,HOME);}
    private boolean offer(){
        return RoadHand.look(keeper)==RoadHand.LIGHTKEEPER && RoadReplies.freeToTalk(keeper,p);
    }
    void greeting(List<Choice> choices){
        if(choices.size()>=6 || !offer() || !Keepsake.HORN.earned(Postbag.record(p)))return;
        if(log(p)!=null && earned(p))choices.add(BACK);
        else if(Postbag.held(p.getMainHandItem())==Keepsake.HORN)choices.add(option("horn",OPEN));
    }
    private Page after(int route,EsraLog book){
        if(route==SHARE)return new Page(hear(p,keeper,book,KEEPER),0,BACK,HOME);
        if(route==TOPUP){
            if(!book.ready(day(p),now(p)))return answer("early");
            return new Page(words("cost"),0,option("pay",BUY),BACK,HOME);
        }
        if(route==BUY)return new Page(fit(p,keeper,book,KEEPER,false),0,BACK,HOME);
        var menu=new ArrayList<Choice>();
        if(book.last().isPresent())menu.add(option(book.hears(KEEPER)?"remember":"confide",SHARE));
        if(!book.full())menu.add(option("refill",TOPUP));
        menu.add(GUIDE);menu.add(HOME);
        return new Page(words(book.full()?"watcher."+book.call().id():"question"),menu,0);
    }
    private Page start(int route,EsraLog book,boolean replacing){
        var here=EsraTower.find(keeper,p.level());
        if(here==null)return answer("lost");
        if(route!=(replacing?TAKEOVER:AGREE))
            return new Page(words(replacing?"another":"learn."+book.call().id()),0,
                option(replacing?"transfer":"train",replacing?TAKEOVER:AGREE),option("reading",LOG),HOME);
        var next=book.start(here,day(p),now(p));
        if(next==book)return answer("changed");
        save(p,next);
        recall(keeper,p,PROMISE,"light."+next.call().id());
        p.sendSystemMessage(location(next));
        return answer("watch."+next.call().id());
    }
    Page page(int route){
        if(!offer())return new Page(words("notnow"),0,HOME);
        var note=log(p);
        if(note==null || !earned(p))return new Page(words("route"),0,HOME);
        if(route==LOG){
            var letters=RoadBook.of(p);
            var post=RoadBook.job(RoadHand.LIGHTKEEPER.id);
            return answer(!letters.arrived(post)?"keeperslog":letters.second(post)?"letter.name":"letter.raft");
        }
        if(note.step()==Step.ASK)return start(route,note,false);
        if(!note.watch().host().equals(Life.identity(keeper))){
            if(note.canTransfer(day(p),now(p)))return start(route,note,true);
            return answer(note.learned()?"elsewhere":"other",EsraSignal.keeper(note));
        }
        if(route==HOW)return new Page(location(note),0,BACK,HOME);
        if(note.learned())return after(route,note);
        if(note.step()==Step.RETURN){
            if(route!=REPORT)return new Page(words("below"),0,option("report",REPORT),HOME);
            var next=note.tell(note.watch(),day(p),now(p));
            if(next==note)return answer("changed");
            save(p,next);
            recall(keeper,p,KEPT,"depth."+note.call().id());
            p.sendSystemMessage(location(next));
            return answer(note.mark().rain()?"rain":"dry",note.mark().depth());
        }
        return new Page(location(note),0,option("reading",LOG),HOME);
    }
}
