package dev.wildercord.folk;

import dev.wildercord.cooking.CookingRules;
import dev.wildercord.cooking.Meals;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadTrip.id;
import static dev.wildercord.folk.RoadTrail.Stage;
import static dev.wildercord.folk.RoadTrail.Stop;

/** The road is an invitation. No route gives the visitor control of a
 * seller's stock, a stranger's movement or a second traveller's choices. */
record RoadChoices(Mob actor,RoadHand job,ServerPlayer p){
    static final int PATH=40;
    private static final int FIRE=41,HOST=42,MARK=43,SHELTER=44,RESUME=45,LEAVE=46,STORY=47,
            ASK=48,CHECK=49,STAY=50,MENU=51,BOWL=100;
    private static Choice option(String label,int route){return new Choice(text(label),route);}
    private static final Choice BACK=option("back",RoadStories.VISIT),END=option("leave",LEAVE),
            RETURN=option("home_button",LEAVE),AGAIN=option("check_again",CHECK);
    private static Page answer(String line){return new Page(text(line),0,BACK);}

    Page offer(int route){
        if(RoadCall.memory(actor,p,job)==null)return answer("another_day");
        if(route==FIRE || route==HOST || route==MARK){
            Stop chosen=route==FIRE?Stop.FIRE:route==HOST?Stop.INN:Stop.MARK;
            String reply=start(actor,job,p,RoadTrip.Activity.WALK,false,chosen);
            var a=trip(actor);
            if(!reply.equals("agreed") || a==null || a.trail().isEmpty())return answer(reply);
            var dest=a.trail().get().stop();
            return new Page(text("set_out",text("destination."+id(dest)),a.stop().getX(),a.stop().getZ()),0,END);
        }
        if(route!=PATH)return answer("changed");
        var past=RoadTale.last(actor,job,p);
        var note=past==null?null:RoadTale.parse(job.id,past.subject());
        Component line=note==null?text("choose_destination"):note.recall(past);
        return new Page(line,0,option("choose_fire",FIRE),option("choose_host",HOST),
                option("choose_mark",MARK),option("remember",RoadStories.HISTORY),BACK);
    }

    Component current(RoadTrip a){
        var r=a.trail().orElseThrow();
        return switch(r.stage()){
            case RAIN -> text("rain");
            case SEEK -> text("found_roof");
            case REST -> text("take_cover");
            case WAIT -> text(r.hosted()?"wait.host":"wait.coals");
            case VISIT -> text(RoadJourney.stopLine(p,a,r));
            case WALK -> text("onway",text("destination."+id(r.stop())),a.stop().getX(),a.stop().getZ());
            case SHARE -> text("pour");
            case FINISHED -> text(job.id+".meal");
        };
    }

    private Page menu(){
        var dishes=new ArrayList<Choice>();
        for(int i=0;i<CookingRules.RECIPES.size() && dishes.size()<5;i++){
            var recipe=CookingRules.RECIPES.get(i);
            if(!RoadJourney.ingredient(p,recipe,false))continue;
            var item=Meals.MEALS.get(recipe.id()).getDefaultInstance().getHoverName();
            dishes.add(new Choice(text("one_bowl",item),BOWL+i));
        }
        String lead=dishes.isEmpty()?"no_dish":"offer_dish";
        dishes.add(BACK);
        return new Page(text(lead),dishes,0);
    }

    Page ongoing(RoadTrip a,int route){
        if(!RoadJourney.live(actor,p,a))return answer("changed");
        var r=a.trail().orElseThrow();
        long now=p.level().getGameTime();
        if(route==LEAVE){
            RoadJourney.leave(actor,job,p,a,r,now);
            return answer("back_now");
        }
        if(route==SHELTER)return answer(RoadJourney.shelter(actor,p,a));
        if(route==RESUME)return answer(RoadJourney.resume(actor,p,a));
        if(route==STAY && r.stage()==Stage.WAIT){
            set(actor,a.with(r.stage(Stage.WAIT,now)));
            return new Page(text("wait_again"),0,AGAIN,END);
        }
        if(route>=BOWL)return answer(RoadJourney.share(actor,p,a,route-BOWL));
        if(r.stage()==Stage.VISIT || r.stage()==Stage.FINISHED){
            if(!settled(actor,p,a))return answer("come_closer");
            if(route==STORY)return new Page(text(job.id+".camp"),0,option("ask_more",ASK),BACK);
            if(route==ASK){
                var prior=Life.history(actor).last(Life.identity(p),LifeHistory.Event.CONFIDENCE);
                if(prior==null || prior.when()<a.started())
                    Life.remember(actor,p,LifeHistory.Event.CONFIDENCE,"road."+job.id+".camp."+id(r.stop()));
                return new Page(text(job.id+".reply"),0,BACK,RETURN);
            }
            if(r.stage()==Stage.FINISHED)return new Page(current(a),0,option("road_story",STORY),RETURN);
            if(route==MENU)return menu();
            return new Page(current(a),0,option("share_bowl",MENU),option("road_story",STORY),RETURN);
        }
        if(r.stage()==Stage.RAIN)return new Page(current(a),0,option("find_roof",SHELTER),
                option("keep_walking",RESUME),RETURN);
        if(r.stage()==Stage.REST)return new Page(current(a),0,option("keep_walking",RESUME),AGAIN,RETURN);
        if(r.stage()==Stage.WAIT)return new Page(current(a),0,option("stay_button",STAY),RETURN);
        return new Page(current(a),0,END);
    }
}
