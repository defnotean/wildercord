package dev.wildercord.folk;

import dev.wildercord.cast.Fx;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;
import static dev.wildercord.folk.JoryDiary.*;
import static dev.wildercord.folk.JoryGraft.*;
import static dev.wildercord.folk.JoryHarvest.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

record JoryTeacher(Mob teacher,ServerPlayer p) {
    static final int OPEN=33000;
    private static final int ASK=OPEN+1,INHERIT=OPEN+2,TRANSFER=OPEN+3,REPORT=OPEN+4,NEWS=OPEN+5,
        FIELD=OPEN+6,RESET=OPEN+7,RESTART=OPEN+8,WORK=OPEN+9,ORDER=OPEN+10,COLLECT=OPEN+11,OLD=OPEN+12;
    private static final Choice HOME=option("road",0),BACK=option("teacher",OPEN),GARDEN=option("field",FIELD),
        REPLANT=option("lost",RESET),MEMORY=option("memory",OLD);
    private Page answer(String key,Object...args){return new Page(words(key,args),0,BACK,HOME);}
    private boolean offer(){
        return RoadHand.look(teacher)==RoadHand.HERBALIST && RoadReplies.freeToTalk(teacher,p);
    }
    void greeting(List<Choice> menu){
        if(menu.size()>=6 || !offer() || !Keepsake.ANTLERS.earned(Postbag.record(p)))return;
        if(read(p)!=null && earned(p))menu.add(BACK);
        else if(Postbag.held(p.getMainHandItem())==Keepsake.ANTLERS)menu.add(option("heard",OPEN));
    }
    private Page teach(int route,JoryDiary d,Setter here){
        boolean transfer=d.mentor().isPresent();
        if(transfer && !d.movable(day(p),now(p)))return answer("elsewhere",name(d),xyz(d.teacher().home()));
        if(transfer && route==INHERIT)
            return new Page(words(d.waiting()?"unclaimed":"cutting",name(d)),0,option("promise",TRANSFER),BACK,HOME);
        if(route!=(transfer?TRANSFER:ASK))return new Page(words(transfer?"new.garden":d.named()?"greet.name":"greet.unknown"),0,
            option(transfer?"transfer":"lesson",transfer?INHERIT:ASK),MEMORY,HOME);
        var after=d.lesson(here,day(p),now(p));
        if(!save(p,d,after))return answer("changed");
        recall(teacher,p,TRAINED,transfer?"inherit":d.pear()?"pear":"map");
        p.sendSystemMessage(status(after));
        return answer(transfer?"moved":d.pear()?"lesson.pear":"lesson.map");
    }
    private Page work(int route,JoryDiary d){
        var old=d.fruit();
        if(route==NEWS)return new Page(account(teacher,p,d,HERB),0,BACK,HOME);
        if(route==WORK){
            if(d.waiting())return answer("curing");
            return new Page(words("offer"),0,option("pay",ORDER),BACK,HOME);
        }
        if(route==ORDER){
            var next=old.order(day(p),now(p));
            if(next==old || d!=read(p))return answer("changed");
            var price=SaucerPantry.single(p,Items.HONEYCOMB);
            if(price==null || !price.commit(p))return answer("wax");
            save(p,d,d.update(next));
            recall(teacher,p,PROMISE,"wax");
            Fx.sound(p.level(),teacher.position(),SoundEvents.HONEYCOMB_WAX_ON,.44F,1.14F);
            return answer("seal");
        }
        if(route==COLLECT){
            if(old.full())return answer("full");
            var next=old.collect(day(p),now(p));
            if(!save(p,d,d.update(next)))return answer("curing");
            recall(teacher,p,KEPT,"winter."+old.gift().id());
            p.sendSystemMessage(status(read(p)));
            return answer("ready."+old.gift().id());
        }
        var menu=new ArrayList<Choice>();
        if(old.news(HERB))menu.add(option("tell",NEWS));
        if(d.waiting()){
            var due=old.work().orElseThrow().finished(day(p),now(p));
            menu.add(option(due?"collect":"wait",due?COLLECT:WORK));
        }else if(!old.full() && old.used()>0 && !old.news(HERB))menu.add(option("job",WORK));
        menu.add(GARDEN);menu.add(MEMORY);menu.add(HOME);
        return new Page(words(d.waiting()?"waxing":old.used()>0 && !old.news(HERB)?"soil":"winter",old.supply()),menu,0);
    }
    Page page(int route){
        if(!offer() || RoadCompany.booked(p))return new Page(words("busy"),0,HOME);
        var d=read(p);
        if(d==null || !earned(p))return new Page(words("hazel"),0,HOME);
        var place=JorySite.cottage(p.level(),teacher);
        if(place==null)return new Page(words("bench"),0,HOME);
        if(route==OLD){
            var notes=RoadBook.of(p);
            var hand=RoadBook.job(RoadHand.HERBALIST.id);
            return answer(!notes.arrived(hand)?"story":notes.second(hand)?"letter.b":"letter.a");
        }
        if(!d.owns(place.who()))return teach(route,d,place);
        if(d.planting()){
            if(route==RESET)return new Page(words("start.over"),0,option("replant",RESTART),BACK,HOME);
            if(route==RESTART){
                if(!save(p,d,d.replace(place.who())))return answer("changed");
                recall(teacher,p,REPAIR,"replant");
                return answer("where.horn");
            }
            if(route==FIELD)return new Page(site(d),0,REPLANT,BACK,HOME);
        }else if(route==FIELD && d.learned())return answer("where.horn");
        if(d.step()==Step.REPORT){
            if(route!=REPORT)return new Page(words("seen"),0,option("report",REPORT),MEMORY,HOME);
            var after=d.tell(place.who());
            if(!save(p,d,after))return answer("changed");
            recall(teacher,p,KEPT,"twigs");
            p.sendSystemMessage(status(after));
            return answer(d.named()?"reported":"private");
        }
        if(d.learned())return work(route,d);
        if(d.planting())return new Page(status(d),0,GARDEN,MEMORY,HOME);
        return new Page(status(d),0,MEMORY,HOME);
    }
}
