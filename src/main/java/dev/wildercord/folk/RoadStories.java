package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import dev.wildercord.folk.RoadTrip.Activity;

/** A personal visit runs beside the existing eight letter circuits.
 * Choices are offered only to their visitor, with no public quest flag. */
record RoadStories(Mob actor,RoadHand job,ServerPlayer player) {
    static final int VISIT=20;
    private static final int WALK=21,PICNIC=22,CRAFT=23,QUIET=24,MEAL=25,MAKE=26,
            RETURN=27,BEGIN=28,DATE=30,TOMORROW=31,DECLINE=32,SORRY=33,
            ASK=34,ANSWER=35,COMPANY=36,GIFT=37,REPAIR=38;
    static final int HISTORY=29;
    private static Choice button(String key,int target){return new Choice(text(key),target);}
    private static final Choice POST=button("post",0),BACK=button("back",VISIT),LEAVE=button("leave",RETURN);
    private Component own(String key){return text(job.id+"."+key);}
    private Page say(String response){return new Page(text(response),0,BACK,POST);}
    private boolean mine(RoadTrip a){return a.guest().equals(player.getUUID());}

    void greet(){
        if(!near(player,actor))return;
        var memory=RoadCall.memory(actor,player,job);
        if(memory==null){
            if(Life.history(actor).last(Life.identity(player),MET)==null)Life.remember(actor,player,MET,"road."+job.id);
        }else{
            long now=player.level().getGameTime();
            var last=Life.history(actor).last(Life.identity(player),LifeHistory.Event.RETURN);
            if(now-memory.when()>2400 && (last==null || now-last.when()>18000))
                Life.remember(actor,player,LifeHistory.Event.RETURN,memory.subject());
        }
    }

    Component greeting(List<Choice> menu,Component ordinary){
        if(!visitor(player)){
            menu.add(button("visit",VISIT));
            return ordinary;
        }
        var a=trip(actor);
        if(a!=null && mine(a) && a.leg()!=RoadTrip.Leg.BACK){
            menu.add(button(a.leg()==RoadTrip.Leg.HERE?"here":"company",VISIT));
            return current(a);
        }
        var date=RoadCall.check(actor,job,player);
        if(date!=null && date.guest().equals(player.getUUID())){
            menu.add(button("plans",VISIT));
            return text(date.ready(player.level().getOverworldClockTime())?"dawn":"promised");
        }
        if(RoadCall.wary(actor,player)){
            menu.add(button("space_button",VISIT));
            return text("space");
        }
        if(RoadCall.unresolved(actor,player)){
            menu.add(button("missed",VISIT));
            return text("waited");
        }
        menu.add(button("visit",VISIT));
        var memory=RoadCall.memory(actor,player,job);
        var later=RoadTale.newer(actor,job,player,memory);
        return later!=null?recall(later):memory==null?ordinary:recall(memory);
    }

    private Component recall(LifeHistory.Memory memory){
        var note=RoadTale.parse(job.id,memory.subject());
        if(note!=null)return note.recall(memory);
        var remembered=memory.subject().split("\\.");
        if(remembered.length!=4)return own("invite");
        if(memory.what()==TRAINED && RoadCraft.forHand(job).recognizes(player.getInventory(),
                job,name(actor,job),player.getGameProfile().name()))return own("recognize");
        var at=memory.where();
        return text("remember."+remembered[2],text("place."+remembered[3]),at.getX(),at.getZ());
    }

    private Component current(RoadTrip a){
        if(a.trail().isPresent())return new RoadChoices(actor,job,player).current(a);
        return switch(a.leg()){
            case OUT -> text("onway",text("place."+RoadTrip.id(a.place())),a.stop().getX(),a.stop().getZ());
            case HERE -> switch(a.activity()){
                case WALK -> text("arrived."+RoadTrip.id(a.place()));
                case BENCH -> own("step");
                case PICNIC -> text("unpack");
            };
            case MAKING -> own("step");
            case EATING -> text("lay");
            case BACK -> text("home");
        };
    }

    private Page underway(RoadTrip a,int route){
        if(a.leg()==RoadTrip.Leg.BACK)return say("home");
        if(!mine(a) || !owns(actor,player,a))return say("busy");
        if(a.trail().isPresent())return new RoadChoices(actor,job,player).ongoing(a,route);
        if(route==RETURN)return say(stop(actor,player)?"back_now":"changed");
        if(a.leg()==RoadTrip.Leg.HERE){
            if(route==BEGIN)return say(confirm(actor,job,player,a.activity()));
            if(a.activity()==Activity.BENCH)return new Page(current(a),0,
                    new Choice(text("build",RoadCraft.forHand(job).bill()),BEGIN),LEAVE);
            if(a.activity()==Activity.PICNIC)return new Page(current(a),0,button("split",BEGIN),LEAVE);
            if(route==ASK)return new Page(own("aside"),0,button("question",ANSWER),button("listen",COMPANY),LEAVE);
            if(route==ANSWER || route==COMPANY){
                boolean quiet=route==COMPANY;
                var old=Life.history(actor).last(Life.identity(player),CONFIDENCE);
                if(old==null || !old.subject().equals(a.memory()) || old.when()<a.started())
                    Life.remember(actor,player,CONFIDENCE,a.memory());
                return new Page(quiet?text("quiet_reply"):own("answer"),0,button("return",BEGIN),LEAVE);
            }
            return new Page(current(a),0,button("story",ASK),button("return",BEGIN),LEAVE);
        }
        return new Page(current(a),0,LEAVE);
    }

    Page page(int route){
        if(!visitor(player))return new Page(text("observe"),0,POST);
        if(!near(player,actor) || job!=RoadHand.look(actor))return say("changed");
        var a=trip(actor);
        if(a!=null)return underway(a,route);
        var date=RoadCall.check(actor,job,player);
        boolean ours=date!=null && date.guest().equals(player.getUUID());
        if(route==DECLINE)return say(RoadCall.decline(actor,job,player));
        if(route==REPAIR)return say(RoadCall.reconcile(actor,player));
        if(RoadCall.wary(actor,player))return new Page(text("space"),0,button("make_right",REPAIR),POST);
        if(route==SORRY)return say(RoadCall.repair(actor,player));
        if(route==GIFT)return say(RoadCall.provisions(actor,player));
        if(RoadCall.unresolved(actor,player))return new Page(text("waited"),0,
                button("sorry",SORRY),button("make_breakfast",GIFT),POST);
        if(date!=null && date.ready(player.level().getOverworldClockTime()) && !ours)return say("busy");
        var memory=RoadCall.memory(actor,player,job);
        if(route>=RoadChoices.PATH)return new RoadChoices(actor,job,player).offer(route);
        if(route==HISTORY && memory!=null)return new Page(recall(memory),0,BACK,POST);
        if(route==DATE && ours)return new Page(text("promised"),0,button("notice_button",DECLINE),BACK);
        if(route==DATE && memory!=null)return new Page(text("morning"),0,button("meet",TOMORROW),BACK);
        if(route==TOMORROW)return say(RoadCall.promise(actor,job,player));
        if(route==PICNIC)return new Page(text("picnic_offer"),0,button("take_food",MEAL),BACK);
        if(route==CRAFT){
            var recipe=RoadCraft.forHand(job);
            return new Page(text("lesson",recipe.count(),recipe.output().getDefaultInstance().getHoverName(),recipe.bill()),
                    0,button("workshop",MAKE),BACK);
        }
        if(route==WALK || route==QUIET || route==MEAL || route==MAKE){
            var activity=switch(route){case MEAL->Activity.PICNIC;case MAKE->Activity.BENCH;default->Activity.WALK;};
            String status=start(actor,job,player,activity,route==QUIET);
            var next=trip(actor);
            if(next!=null && mine(next) && status.equals("agreed"))
                return new Page(text("agree",text("place."+RoadTrip.id(next.place())),
                        next.stop().getX(),next.stop().getZ()),0,LEAVE);
            return say(status);
        }
        if(route==COMPANY)return new Page(own("invite"),0,button("chat",WALK),button("quiet",QUIET),BACK);
        var menu=new ArrayList<Choice>();
        menu.add(button("walk",COMPANY));
        menu.add(button("picnic",PICNIC));
        menu.add(button("lesson_button",CRAFT));
        if(memory!=null)menu.add(button("take_road",RoadChoices.PATH));
        if(memory!=null || ours)menu.add(button(ours?"plans":"tomorrow",DATE));
        menu.add(POST);
        Component hello=ours && date.ready(player.level().getOverworldClockTime())?text("dawn"):
                memory!=null?own("invite"):own("opening");
        return new Page(hello,menu,0);
    }
}
