package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.IdaIndex.*;
import static dev.wildercord.folk.IdaRain.*;

/** The maker only hears what was agreed beforehand. A Miller knows
 * the number of portions. The Papermaker may be given a first name. */
record IdaWorkshop(Mob artisan,ServerPlayer p) {
    static final int OPEN=29000;
    private static final int START=OPEN+1,TELL=OPEN+2,WHY=OPEN+3;
    private static final Choice POST=option("post",0),WORK=option("work",OPEN);
    static RoadHand role(Job job){return job==Job.SHEET?RoadHand.PAPERMAKER:RoadHand.MILLER;}
    private static boolean knows(RoadHand hand){return hand==RoadHand.PAPERMAKER || hand==RoadHand.MILLER;}
    private Job task(){return RoadHand.look(artisan)==RoadHand.PAPERMAKER?Job.SHEET:Job.BREAD;}
    private static Page say(String key,Object...args){return new Page(line(key,args),0,WORK,POST);}

    void greeting(List<Choice> menu){
        if(menu.size()>=6 || !knows(RoadHand.look(artisan)))return;
        var plan=read(p);
        if(plan==null || plan.thinking() || !earned(p) || plan.active() && !plan.own(task(),Life.identity(artisan)))return;
        if(RoadReplies.freeToTalk(artisan,p))menu.add(WORK);
    }

    private Page start(IdaIndex plan,Job job){
        String result=RoadCompany.start(artisan,role(job),p,RoadTrip.Activity.BENCH,false);
        var trip=RoadCompany.trip(artisan);
        if(!result.equals("agreed") || trip==null || !trip.guest().equals(p.getUUID()))
            return new Page(RoadCompany.text(result),0,WORK,POST);
        save(p,plan.plan(new Order(job,Life.identity(artisan),trip.started())));
        return new Page(line("follow."+job.id(),trip.stop().getX(),trip.stop().getZ()),0,
            new Choice(RoadCompany.text("company"),RoadStories.VISIT),POST);
    }

    private Page news(IdaIndex plan,Job job,int route){
        var who=Life.identity(artisan);
        if(!plan.own(job,who))return say("changed");
        var week=plan.week().orElseThrow();
        if(week.visits()==0)return say("wonder."+job.id());
        if((plan.thanked()&job.bit)!=0)return say("familiar."+job.id());
        if(route!=TELL)return new Page(line("question."+job.id()),0,option("tell."+job.id(),TELL),POST);
        save(p,plan.thank(job,who));
        memory(artisan,p,LifeHistory.Event.KEPT,"thanks."+job.id());
        return say((week.poured()?"pour.":"wet.")+job.id());
    }
    Page page(int route){
        var plan=current(p);
        if(plan==null || plan.thinking() || !earned(p) || !knows(RoadHand.look(artisan)) ||
                !RoadReplies.freeToTalk(artisan,p))return new Page(line("busy"),0,POST);
        var job=task();
        if(plan.active())return news(plan,job,route);
        var maker=plan.made(job).orElse(null);
        if(maker!=null && IdaAlmanac.slot(p,plan,job)>=0)return say("safe."+job.id(),maker.name());
        if(route==START)return start(plan,job);
        var begin=new Choice(line("bill",RoadCraft.forHand(role(job)).bill()),START);
        if(route==WHY){
            var ledger=RoadBook.of(p);
            var note=RoadBook.job(role(job).id);
            String history=ledger.arrived(note)?ledger.second(note)?"second.":"first.":"trade.";
            return new Page(line(history+job.id()),0,begin,WORK,POST);
        }
        var words=maker!=null?line("lost."+job.id()):
            job==Job.SHEET?line(plan.signed()?"named":"folded"):line("seven");
        return new Page(words,0,begin,option("why."+job.id(),WHY),POST);
    }
}
