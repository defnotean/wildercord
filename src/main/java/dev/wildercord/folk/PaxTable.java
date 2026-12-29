package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.PaxLedger.*;
import static dev.wildercord.folk.PaxSteps.*;
import static dev.wildercord.folk.RoadHand.DELVER;

/** A Delver lives behind the fall at a Collapsed Delve. Their own
 * spoon story and walk, a stone pick lesson or a meal are the work. */
record PaxTable(Mob m,ServerPlayer p){
    static final int OPEN=25000;
    private static final int QUIET=OPEN+1,SOUND=OPEN+2,WHY=OPEN+3,TELL=OPEN+8;
    private static final Choice MAIL=option("mail",0),BACK=option("mine",OPEN);
    private UUID worker(){return Life.identity(m);}
    private boolean mine(Track t){return t.hand().filter(w->w.worker().equals(worker())).isPresent();}
    private static Page reply(String key,Object... args){return new Page(line(key,args),0,BACK,MAIL);}
    void greeting(List<Choice> menu){
        if(menu.size()>=6 || !earned(p) || !RoadReplies.freeToTalk(m,p))return;
        var ledger=read(p);
        if(ledger.job().isPresent() || ledger.tracks().stream().anyMatch(this::mine))menu.add(BACK);
        else if(Postbag.held(p.getMainHandItem())==Keepsake.BOOT)menu.add(option("hint",OPEN));
    }
    private Page start(PaxLedger ledger,Job order,boolean quiet){
        String result=RoadCompany.start(m,DELVER,p,order.kind().act,quiet);
        var trip=RoadCompany.trip(m);
        if(!result.equals("agreed") || trip==null || !p.getUUID().equals(trip.guest()))
            return new Page(RoadCompany.text(result),0,BACK,MAIL);
        var next=ledger.meet(worker(),RoadCompany.name(m,DELVER),trip.activity(),trip.started(),quiet);
        if(next==ledger){
            RoadCompany.stop(m,p);
            return reply("changed");
        }
        save(p,next);
        return new Page(line(order.kind().act==RoadTrip.Activity.WALK?"walk":"sit",
            trip.stop().getX(),trip.stop().getZ()),0,
            new Choice(RoadCompany.text("company"),RoadStories.VISIT),MAIL);
    }
    Page page(int route){
        if(RoadHand.look(m)!=DELVER || !earned(p) || !RoadReplies.freeToTalk(m,p))
            return new Page(line("busy"),0,MAIL);
        var ledger=read(p);
        if(route>=TELL && route<TELL+Kind.values().length){
            var kind=Kind.values()[route-TELL];
            var next=ledger.tell(kind,worker());
            if(next==ledger)return reply("changed");
            save(p,next);
            remember(m,p,LifeHistory.Event.KEPT,"thanks."+kind.id());
            return reply("thanks."+kind.id());
        }
        var job=ledger.job().orElse(null);
        if(job!=null){
            if(job.ready())return reply("take",job.visitor().orElseThrow().name());
            if(route==SOUND || route==QUIET)return start(ledger,job,route==QUIET);
            if(route==WHY)return reply("spoon");
            return new Page(line("invite."+job.kind().id()),0,option("knock",SOUND),option("listen",QUIET),
                option("why",WHY),MAIL);
        }
        var choices=new ArrayList<Choice>();
        boolean known=false;
        for(var t:ledger.tracks()){
            if(!mine(t))continue;
            known=true;
            if(!t.hand().orElseThrow().heard())choices.add(option("return."+t.kind().id(),TELL+t.kind().ordinal()));
        }
        if(choices.isEmpty())return new Page(line(known?"visits":"find"),0,MAIL);
        choices.add(MAIL);
        return new Page(line("waiting"),choices,0);
    }

    /** Called at actual arrival for walks. At a table it runs only
     * after both ingredients and the ordinary outcome are settled. */
    static void finish(Mob worker,ServerPlayer guest,RoadTrip trip){
        if(trip.trail().isPresent() || !guest.getUUID().equals(trip.guest()) || !earned(guest) ||
            RoadHand.look(worker)!=DELVER || !RoadCompany.near(guest,worker))return;
        var ledger=read(guest);
        var next=ledger.finish(Life.identity(worker),trip.activity(),trip.started(),trip.feature());
        if(next==ledger)return;
        save(guest,next);
        var job=next.job().orElseThrow();
        // The ordinary activity already owns its spoken turn.
        guest.sendSystemMessage(line((trip.quiet()?"hush.":"beat.")+job.kind().id(),
            RoadCompany.name(worker,DELVER)).copy().append("\n").append(line("supply."+job.kind().id())));
    }
}
