package dev.wildercord.folk;

import dev.wildercord.cast.Grimoire;
import dev.wildercord.cast.WorldResonances;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.folk.IdaRain.*;

/** A question for each actual day. Skipped days have no attendance,
 * invented replies or refused invitations in the visitor's history. */
record IdaBirthday(OathholdCitizen actor,ServerPlayer p,IdaIndex plan) {
    private static final int WATER=30020,POUR=30021,RENEW=30022,ASK=30023,
        LIBRARY=30024,CLASS=30025,BOOK=30026,STUDY=30030,FIRST=30040,SECOND=30050;
    private static final Choice MARGIN=option("margin",LIBRARY),LOOK=option("look",BOOK);
    private IdaWeek date(){return plan.week().orElseThrow();}
    private static String answer(IdaWeek w,int n){return ((w.answers()&(1<<n))==0?"a.":"b.")+n;}
    private Page remember(){
        var w=date();
        int n=w.today(w.lastDay());
        if(n<0)return reply("changed");
        return reply("remember."+answer(w,n));
    }
    private Page reading(int route){
        var w=date();
        if(!w.due(day(p),tick(p)))return reply("later");
        if(route>=STUDY && route<STUDY+3)return IdaRain.answer(IdaAlmanac.margin(actor,p,plan,route-STUDY));
        var studies=new ArrayList<Choice>();
        if(Grimoire.hintsLeft(p))studies.add(option("riddle",STUDY));
        if(WorldResonances.hintsLeft(p))studies.add(option("world",STUDY+1));
        studies.add(option("blank",STUDY+2));
        studies.add(BACK);
        studies.add(HOME);
        return new Page(line(w.studies()==0?"lesson":"nextlesson"),studies,0);
    }
    private Page birthday(int route,int index){
        var old=date();
        if(!old.free(day(p),tick(p)) || IdaPlate.busy(actor))return reply("cutting");
        boolean second=route==SECOND+index;
        if(!second && route!=FIRST+index)return new Page(line("day."+index),0,
            option("choice.a."+index,FIRST+index),option("choice.b."+index,SECOND+index),BACK,HOME);
        var week=old.sit(day(p),tick(p),index,second);
        if(week==old || !plan.equals(read(p)))return reply("changed");
        save(p,plan.update(week));
        IdaPlate.serve(actor,p,index,second);
        memory(actor,p,LifeHistory.Event.SHARED,"cake."+answer(week,index));
        return new Page(line("slice."+answer(week,index)),0,MARGIN,BACK,HOME);
    }
    Page page(int route,Choice reminder){
        var w=date();
        long today=day(p);
        if(route==BOOK)return IdaRain.answer(IdaAlmanac.status(plan,today));
        if(w.waiting()){
            if(route==WATER)return new Page(line("box"),0,option("pour",POUR),BACK,HOME);
            if(route==POUR)return IdaRain.answer(IdaAlmanac.pour(actor,p,plan));
            return new Page(line("forecast"),0,option("water",WATER),LOOK,reminder,HOME);
        }
        if(w.missed(today)){
            if(route==RENEW){
                var newWeek=w.renew(today);
                if(newWeek==w)return reply("changed");
                save(p,plan.update(newWeek));
                memory(actor,p,LifeHistory.Event.PROMISE,"again");
                return reply("newdate");
            }
            return new Page(line("missed"),0,option("renew",RENEW),reminder,HOME);
        }
        int index=w.today(today);
        if(route==CLASS && w.visits()!=0)return remember();
        if(w.visits()!=0 && (route==LIBRARY || route>=STUDY && route<STUDY+3))return reading(route);
        if(index>=0 && (route==ASK || route==FIRST+index || route==SECOND+index))return birthday(route,index);
        var menu=new ArrayList<Choice>();
        if(w.free(today,tick(p)))menu.add(option("stay",ASK));
        if(w.visits()!=0){
            menu.add(MARGIN);
            menu.add(option("story",CLASS));
        }
        menu.add(LOOK);
        if(!w.past(today))menu.add(reminder);
        menu.add(HOME);
        var words=w.past(today)?line(w.candles()==7?"all":"end",w.candles()):
            index<0?line("forecast"):w.lastDay()==today?line("today"):
            line("slice",index+1,w.poured()?line("jug"):line("roof"));
        return new Page(words,menu,0);
    }
}
