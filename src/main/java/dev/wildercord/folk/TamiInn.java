package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.TamiLatch.*;
import static dev.wildercord.folk.TamiRecord.*;

/** Uses the inn's existing buyer, staff and daytime duty. Neither a new
 * trader nor a second copy of anyone appears to meet this appointment. */
record TamiInn(Mob actor,ServerPlayer p) {
    static final int OPEN=27000;
    private static final int SIGN=OPEN+1,FIT=OPEN+2,HAND=OPEN+3,STORY=OPEN+4,
        RECIPE=OPEN+10,BUY=OPEN+20,LEAVE=OPEN+30;
    private static final Choice BACK=option("front",OPEN),POST=option("post",0);
    private static Page answer(Component words){return new Page(words,0,BACK,POST);}
    private static Page reply(String word,Object...args){return answer(line(word,args));}
    private static WayRole trade(Kind type){
        return switch(type){case LINE->WayRole.EMISSARY;case SHELTER->WayRole.COOK;case STEP->WayRole.STABLEMASTER;};
    }
    private boolean runs(){return RoadHand.look(actor)==RoadHand.COURIER;}
    private Friend who(){
        var id=Life.identity(actor);
        return new Friend(id,RoadHand.COURIER.name(id));
    }
    void greeting(List<Choice> menu){
        if(menu.size()>=6)return;
        var plan=read(p);
        if(plan==null || !eligible(p) || !RoadReplies.freeToTalk(actor,p))return;
        var inn=plan.inn().orElse(null);
        if(runs()){
            if(inn==null || inn.courier().id().equals(Life.identity(actor)))menu.add(BACK);
        }else if(inn!=null && WayRole.of(actor)==trade(plan.pattern()) &&
                (plan.live()?inn.stands(Life.identity(actor)):inn.both()))menu.add(BACK);
    }
    private long day(){return RoadTale.day(p);}
    private long now(){return p.level().getGameTime();}
    private Page witness(TamiRecord plan,int route){
        BlockPos door=TamiDoor.by(actor,p.level());
        if(door==null)return reply("porch");
        var job=trade(plan.pattern());
        var role=line("role."+plan.pattern().id());
        var living=p.level().getEntitiesOfClass(Mob.class,new AABB(door).inflate(14,4,14),
            m->m.isAlive() && WayRole.of(m)==job && TamiDoor.staff(m,job,p.level(),door));
        if(living.size()!=1)return reply("missing",role);
        if(route!=SIGN)return new Page(line("measure",door.getX(),door.getZ(),WayLife.call(living.getFirst(),job),role),0,
            option("sign",SIGN),POST);
        save(p,plan.witness(door,who()));
        memory(actor,p,PROMISE,"witness."+plan.pattern().id());
        p.sendSystemMessage(line("directions"));
        return reply("directions");
    }

    private Page courier(TamiRecord plan,int route){
        var inn=plan.inn().orElse(null);
        if(inn==null)return witness(plan,route);
        if(!inn.courier().id().equals(Life.identity(actor)) || actor.blockPosition().distSqr(inn.door())>196)
            return reply("away",inn.courier().name(),inn.door().getX(),inn.door().getZ());
        if(!inn.both())return reply(switch(inn.measured()){
            case 1->"outside";case 2->"inside";default->"directions";
        });
        if(!plan.live())return reply("both",line("role."+plan.pattern().id()));
        var mail=RoadBook.of(p);
        var job=RoadBook.job("courier");
        if(route==STORY && mail.arrived(job)){
            memory(actor,p,CONFIDENCE,mail.second(job)?"fold":"class");
            return reply(mail.second(job)?"fold":"class");
        }
        var menu=new ArrayList<Choice>();
        var gift=plan.parcel().orElse(null);
        boolean ready=plan.due(day(),now());
        if(ready && route==HAND)return answer(TamiService.open(p,actor,plan));
        if(ready)menu.add(option("pick",HAND));
        if(mail.arrived(job))menu.add(option("school",STORY));
        menu.add(POST);
        var speech=gift==null?line("pause",inn.keeper().orElseThrow().name()):
            gift.received()?line("after."+gift.gift().supply().id()):
            ready?line("back",inn.keeper().orElseThrow().name()):line("tomorrow");
        return new Page(speech,menu,0);
    }
    private Page counter(TamiRecord plan,Inn inn,int route){
        if(!inn.stands(Life.identity(actor)))return reply("changed");
        if(!plan.ready(day(),now())){
            var latest=plan.last().orElseThrow();
            return reply("used",line("name."+latest.supply().id()));
        }
        var orders=new ArrayList<Choice>();
        for(var what:Supply.values()){
            if(what.kind!=plan.pattern())continue;
            int code=what.ordinal();
            if(route==RECIPE+code){
                var menu=new ArrayList<Choice>();
                menu.add(option("mine",BUY+code));
                if(plan.parcel().isEmpty())menu.add(new Choice(line("send",inn.courier().name()),LEAVE+code));
                menu.add(BACK);
                menu.add(POST);
                return new Page(line("recipe."+what.id()),menu,0);
            }
            if(route==BUY+code || route==LEAVE+code)
                return answer(TamiService.pack(p,actor,plan,what,route==LEAVE+code));
            orders.add(option("name."+what.id(),RECIPE+code));
        }
        orders.add(POST);
        String when=plan.last().isEmpty()?"start.":"later.";
        return new Page(line(when+plan.pattern().id()),orders,0);
    }
    Page page(int route){
        var plan=read(p);
        if(plan==null || !eligible(p) || !proof(p,plan.pattern()) || !RoadReplies.freeToTalk(actor,p))
            return new Page(line("changed"),0,POST);
        if(runs())return courier(plan,route);
        var job=trade(plan.pattern());
        var inn=plan.inn().orElse(null);
        if(inn==null || !inn.both() || WayRole.of(actor)!=job ||
            actor.blockPosition().distSqr(inn.door())>196)return reply("changed");
        if(WayLife.book(actor).pending()!=null)return reply("busy");
        switch(WayLife.current(actor,job)){
            case REST,BREAK,VISIT -> {return reply("shift");}
            default -> {}
        }
        if(plan.live())return counter(plan,inn,route);
        if(!TamiDoor.staff(actor,job,p.level(),inn.door()))return reply("posts");
        if(route==FIT)return answer(TamiService.fit(p,actor,plan,who()));
        return new Page(line("cost."+plan.pattern().id(),who().name()),0,option("fit",FIT),POST);
    }
}
