package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.WayFavor.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** Routed by the same authenticated, short-lived offer as mail.
 * A guest can always end a visit without committing to a favour. */
record WayVoice(Mob actor,WayRole job,ServerPlayer player) {
    static final int VISIT=80,JOIN=81;
    private static final int DUTY=82,HISTORY=83,CONFIDE=84,FAVOUR=85,
            NOW=86,LATER=87,DECLINE=88,THANK=89,SORRY=90,TRADE=91,
            FIRST=92,SECOND=93,RESUME=94,REPAIR=95,STEP_BACK=96;
    private static Component words(String key,Object... args){return text("way."+key,args);}
    private static Choice button(String key,int where){return new Choice(words(key),where);}
    private static final Choice BACK=new Choice(text("back"),VISIT),POST=new Choice(text("post"),0);
    private Component own(String key){return words(job.id+"."+key);}
    private Component item(){return job.supply.getDefaultInstance().getHoverName();}
    private Page response(Component line){return new Page(line,0,BACK,POST);}
    private Page answer(String key){return response(words(key));}

    void greet(){
        if(!near(player,actor))return;
        var guest=Life.identity(player);
        var old=Life.history(actor).last(guest,MET);
        if(old==null){
            Life.remember(actor,player,MET,"way."+job.id);
            Life.remember(player,actor,MET,"way."+job.id);
        }else{
            var last=Life.history(actor).last(guest,RETURN);
            long now=player.level().getGameTime();
            if(now-old.when()>=24000 && (last==null || now-last.when()>=24000))
                Life.remember(actor,player,RETURN,"way."+job.id);
        }
    }

    private @Nullable Component news(){
        String result=WayHall.news(actor,player);
        return result==null?null:text(result);
    }

    private Component status(WayFavor favor){
        return switch(favor.phase()){
            case DECLINED -> words("quiet");
            case PROMISED -> words("due",item());
            case SUPPLIED -> words("working",item());
            case READY -> own("result");
            case MISSED -> words("missed",item());
            case CLOSED -> words("closed");
        };
    }

    Component greeting(List<Choice> menu,Component ordinary){
        if(!visitor(player))return ordinary;
        boolean joining=WayHall.topic(actor)!=null && WayHall.admit(actor,player,false);
        if(joining)menu.add(button("join",JOIN));
        if(menu.size()<6)menu.add(button("visit",VISIT));
        var task=WayLife.mine(actor,job,player);
        if(task!=null && task.phase()!=Phase.CLOSED)return status(task);
        var news=news();
        if(news!=null && !joining)return news;
        return ordinary;
    }

    private Page visit(@Nullable WayFavor task){
        var menu=new ArrayList<Choice>();
        menu.add(button("day",DUTY));
        menu.add(button("background",HISTORY));
        if(task==null){
            if(!WayHall.involved(actor) && WayLife.book(actor).pending()==null)
                menu.add(button("help",FAVOUR));
        }else switch(task.phase()){
            case PROMISED -> menu.add(button("bring",FAVOUR));
            case READY -> menu.add(button("finish",THANK));
            case MISSED -> menu.add(button("sorry",SORRY));
            default -> {}
        }
        if(WayHall.topic(actor)!=null && WayHall.admit(actor,player,false))menu.add(button("join",JOIN));
        else if(news()!=null)menu.add(button("outcome",RESUME));
        if(WayVendor.last(actor,job,player)!=null)menu.add(button("sale",TRADE));
        menu.add(POST);
        return new Page(task==null?words("hello",WayLife.call(actor,job)):status(task),menu,0);
    }

    Page page(int route){
        if(!near(player,actor) || WayRole.of(actor)!=job || !free(actor))return new Page(words("later"),0,POST);
        if(RoadCall.wary(actor,player)){
            if(route==REPAIR)return response(text(RoadCall.reconcile(actor,player)));
            return new Page(text("space"),0,button("sorry",REPAIR),POST);
        }
        var task=WayLife.mine(actor,job,player);
        switch(route){
            case VISIT -> {return visit(task);}
            case DUTY -> {
                String duty=RoadTrip.id(WayLife.current(actor,job));
                return response(words("today",words("duty."+duty),own("work")));
            }
            case HISTORY -> {return new Page(own("story"),0,button("more",CONFIDE),BACK,POST);}
            case CONFIDE -> {
                if(!Life.toward(actor,Life.identity(player)).warm())return answer("private");
                return response(own("confidence"));
            }
            case FAVOUR -> {
                if(WayHall.involved(actor))return answer("later");
                if(task!=null && task.phase()!=Phase.PROMISED)return response(status(task));
                var choices=new ArrayList<Choice>();
                choices.add(new Choice(words("give",item()),NOW));
                if(task==null && job!=WayRole.CARAVANEER)choices.add(button("promise",LATER));
                choices.add(button(task==null?"no":"cancel",DECLINE));
                choices.add(BACK);
                return new Page(words("job",own("need"),item()),choices,0);
            }
            case NOW,LATER,DECLINE,THANK,SORRY -> {
                if((route==THANK || route==SORRY) && (task==null ||
                        task.phase()!=(route==THANK?Phase.READY:Phase.MISSED)))return answer("changed");
                var phase=switch(route){
                    case NOW -> Phase.SUPPLIED;
                    case LATER -> Phase.PROMISED;
                    case DECLINE -> Phase.DECLINED;
                    default -> Phase.CLOSED;
                };
                return answer(WayLife.choose(actor,job,player,phase));
            }
            case TRADE -> {
                var bill=WayVendor.last(actor,job,player);
                return bill==null?answer("changed"):
                        response(words("sale."+bill.kind(),bill.item().getDefaultInstance().getHoverName()));
            }
            case JOIN -> {
                var topic=WayHall.topic(actor);
                if(topic==null || !WayHall.admit(actor,player,true))return answer("private");
                return new Page(text(topic.line("ask")),0,
                        new Choice(text(topic.line("pick_a")),FIRST),new Choice(text(topic.line("pick_b")),SECOND),
                        button("let",STEP_BACK));
            }
            case FIRST,SECOND -> {
                String result=WayHall.suggest(actor,player,route==FIRST);
                return result==null?answer("changed"):response(text(result));
            }
            case STEP_BACK -> {
                WayHall.listen(actor,player,true);
                return answer("aside");
            }
            case RESUME -> {
                var previous=news();
                return previous==null?answer("private"):response(previous);
            }
            default -> {return answer("changed");}
        }
    }
}
