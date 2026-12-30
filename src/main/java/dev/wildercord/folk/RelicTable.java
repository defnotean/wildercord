package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Postbag;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RelicBook.*;
import static dev.wildercord.folk.RelicPress.*;

record RelicTable(Mob maker,ServerPlayer p){
    static final int OPEN=34000;
    private static final int START=OPEN+1,LETTER=OPEN+2,REPORT=OPEN+3,SEND=OPEN+4,
        REPAIR=OPEN+5,AGAIN=OPEN+6,GUIDE=OPEN+7;
    private static final Choice HOME=ask("mail",0),BACK=ask("back",OPEN),POST=ask("memory",LETTER);
    static boolean work(Mob m){return Family.hand(RoadHand.look(m))!=null;}
    private Family family(){return Family.hand(RoadHand.look(maker));}
    private Page reply(String key,Object...args){return new Page(words(family(),key,args),0,BACK,HOME);}
    private Page unavailable(){return new Page(text("busy"),0,HOME);}
    void greeting(List<Choice> menu){
        var part=family();
        if(part==null || menu.size()>=6 || !part.gift.earned(Postbag.record(p)) || !RoadReplies.freeToTalk(maker,p))return;
        if(story(p,part)!=null && earned(p,part))menu.add(ask(part,"work",OPEN));
        else if(Postbag.held(p.getMainHandItem())==part.gift)menu.add(ask(part,"hint",OPEN));
    }
    private Page start(Story s){
        var part=s.family();
        var job=part.job();
        var who=Life.identity(maker);
        if(!s.canTrain(who,day(p),now(p)))return unavailable();
        var result=RoadCompany.start(maker,job,p,RoadTrip.Activity.BENCH,false);
        var trip=RoadCompany.trip(maker);
        if(!result.equals("agreed") || trip==null || !trip.guest().equals(p.getUUID()))
            return new Page(RoadCompany.text(result),0,BACK,HOME);
        var lesson=new Lesson(who,RoadCompany.name(maker,job),p.getGameProfile().name(),trip.feature(),trip.started(),day(p));
        if(!save(p,s,s.start(lesson))){
            RoadCompany.stop(maker,p);
            return unavailable();
        }
        return new Page(words(part,"follow",where(trip.stop())),0,
            new Choice(RoadCompany.text("company"),RoadStories.VISIT),HOME);
    }
    Page page(int route){
        var part=family();
        if(part==null || !RoadReplies.freeToTalk(maker,p))return unavailable();
        var s=story(p,part);
        if(s==null || !earned(p,part))return new Page(words(part,"visitor"),0,HOME);
        if(route==LETTER){
            var record=RoadBook.of(p);
            var work=RoadBook.job(part.job().id);
            return reply(!record.arrived(work)?"story":record.second(work)?"letter.b":"letter.a");
        }
        var who=Life.identity(maker);
        var bill=RoadCraft.forHand(part.job()).bill();
        if(s.stage()==Stage.INVITED){
            if(route==START)return start(s);
            return new Page(words(part,s.named()?"hear":"quietly",bill),0,ask(part,"make",START),POST,HOME);
        }
        if(!s.work(who) && !s.canTrain(who,day(p),now(p)))
            return new Page(text("elsewhere",s.shop().maker(),where(s.shop().at())),0,POST,HOME);
        if(s.stage()==Stage.FIELD || s.stage()==Stage.REPORT && !s.work(who)){
            if(route==GUIDE)return new Page(field(s),0,BACK,HOME);
            if(route==REPAIR)return new Page(text("again",bill),0,ask("redo",AGAIN),BACK,HOME);
            if(route==AGAIN)return start(s);
            var clue=!s.work(who)?text("move",s.shop().maker()):proof(p,s)?field(s):text("lost",bill);
            return new Page(clue,0,ask("guide",GUIDE),ask("repair",REPAIR),POST,HOME);
        }
        if(s.stage()==Stage.REPORT){
            if(route!=REPORT)return new Page(words(part,"ask",s.field().orElseThrow().span()/20),0,
                ask(part,"report",REPORT),POST,HOME);
            var after=s.certify(who);
            if(!save(p,s,after))return unavailable();
            share(maker,p,KEPT,part,"lesson");
            p.sendSystemMessage(task(after));
            return reply(s.named()?"reply.name":"reply.quiet");
        }
        if(s.news(TEACHER)){
            if(route==SEND)return new Page(news(maker,p,s,TEACHER),0,BACK,HOME);
            return new Page(words(part,"curious"),0,ask("tell",SEND),POST,HOME);
        }
        if(s.last().isPresent())return reply("again.work",s.count());
        return new Page(task(s),0,POST,HOME);
    }
}
