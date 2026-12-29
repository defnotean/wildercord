package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.MossSleeve.*;
import static dev.wildercord.folk.RoadHand.*;

/** The cloth and wax come from actual outings. The normal workshop
 * owns navigation, table reservations, interruptions, tools and costs. */
record MossWork(Mob worker,ServerPlayer p) {
    static final int OPEN=23000;
    private static final int START=OPEN+1,REPORT=OPEN+2,DETAIL=OPEN+3;
    private static final Choice HOME=option("mail",0),BACK=option("fitting",OPEN);
    void greeting(List<Choice> menu){
        var role=RoadHand.look(worker);
        if(menu.size()>=6 || !MossPatch.works(role) || !earned(p))return;
        var seam=read(p);
        if(seam==null && Postbag.held(p.getMainHandItem())!=Keepsake.PAW)return;
        if(seam!=null && seam.fitted() && seam.maker(role).filter(a->a.who().equals(Life.identity(worker))).isEmpty())
            return;
        if(RoadReplies.freeToTalk(worker,p))menu.add(option(seam==null?"paw":"fitting",OPEN));
    }
    private static Page reply(String key,Object... args){return new Page(text(key,args),0,BACK,HOME);}
    private Page start(RoadHand role,MossPatch seam){
        String result=RoadCompany.start(worker,role,p,RoadTrip.Activity.BENCH,false);
        var trip=RoadCompany.trip(worker);
        if(!result.equals("agreed") || trip==null || !trip.guest().equals(p.getUUID()))
            return new Page(RoadCompany.text(result),0,BACK,HOME);
        var next=seam.plan(new MossPatch.Order(Life.identity(worker),role,trip.started()));
        save(p,next);
        return new Page(text(role==SHEPHERD?"come.wool":"come.wax",trip.stop().getX(),trip.stop().getZ()),0,
            new Choice(RoadCompany.text("company"),RoadStories.VISIT),HOME);
    }
    private Page thanks(RoadHand role,MossPatch seam,String what,int route){
        var maker=seam.maker(role).orElseThrow();
        if(!maker.who().equals(Life.identity(worker)))return reply("changed");
        if(maker.heard())return reply("familiar."+what);
        if(!seam.told())return reply("curious."+what);
        if(route!=REPORT)return new Page(text("news."+what),0,option("tell",REPORT),HOME);
        var next=seam.news(role,Life.identity(worker));
        if(next==seam)return reply("changed");
        save(p,next);
        memory(worker,p,LifeHistory.Event.KEPT,"thanks."+what);
        var story=seam.camp().orElseThrow();
        return reply((story.shared()?"thanks.dog.":"thanks.solo.")+what,story.name());
    }
    Page page(int route){
        var job=RoadHand.look(worker);
        if(!MossPatch.works(job) || !earned(p) || !RoadReplies.freeToTalk(worker,p))
            return new Page(text("busy"),0,HOME);
        var seam=read(p);
        if(seam==null)return new Page(text(Postbag.held(p.getMainHandItem())==Keepsake.PAW?"found":"changed"),0,HOME);
        String what=job==SHEPHERD?"wool":"wax";
        if(seam.fitted())return thanks(job,seam,what,route);
        var prior=seam.maker(job).orElse(null);
        if(prior!=null && piece(p,seam,job)>=0){
            if(prior.who().equals(Life.identity(worker)))return reply("made."+what);
            return reply("other",prior.name());
        }
        if(route==START)return start(job,seam);
        var bill=RoadCraft.forHand(job).bill();
        if(route==DETAIL)return new Page(text("advice."+what),0,
            new Choice(text("bring",bill),START),BACK,HOME);
        return new Page(text((prior==null?"intro.":"lost.")+what),0,
            new Choice(text("bring",bill),START),option("how."+what,DETAIL),HOME);
    }
}
