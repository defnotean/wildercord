package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.NumberNine.*;
import static dev.wildercord.folk.NumberNineMap.*;
import static dev.wildercord.folk.RoadHand.SURVEYOR;
import static dev.wildercord.folk.RoadTrip.id;

/** Only the clerk who did the tracing may seal the reply.
 * A replacement needle never invents a visit to that person. */
record NumberNineDesk(Mob worker,ServerPlayer p) {
    static final int OPEN=20000;
    private static final int FIT=OPEN+1,OURS=OPEN+2,LOST=OPEN+3,REFIT=OPEN+4,ADOPT=OPEN+5,
        NAME=OPEN+6,TRACE=OPEN+7,TAKE=OPEN+8,REPORT=OPEN+9,STREET=OPEN+10,TIP=OPEN+11;
    private static final Choice HOME=button("desk_back",0),BACK=button("at_hut",OPEN);
    private UUID writer(){return Life.identity(worker);}
    private long tick(){return p.level().getGameTime();}
    private long day(){return RoadTale.day(p);}
    private static Page answer(String line,Object... args){return new Page(words(line,args),0,BACK,HOME);}
    private ItemStack handmade(){
        return RoadCraft.forHand(SURVEYOR).finish(SURVEYOR,SURVEYOR.name(writer()),p.getGameProfile().name());
    }
    private Page commission(NumberNineMap map,int route){
        if(route==STREET)return answer(map.numeral()?"family.six":"family.door");
        if(route==TIP)return answer("where");
        if(route==FIT || route==OURS)return issue(map,route);
        var choices=new ArrayList<Choice>();
        choices.add(button("fit",FIT));
        if(NumberNineCompass.blank(p,handmade())>=0)choices.add(button("fit_ours",OURS));
        choices.add(button("history",STREET));
        choices.add(button("suggest",TIP));
        choices.add(HOME);
        return new Page(words(map.numeral()?"survey.nine":"survey.door"),choices,0);
    }
    private Page issue(NumberNineMap map,int route){
        boolean fresh=map.step()==Step.ASK;
        if(fresh!=(route==FIT || route==OURS) || !fresh && !NumberNineCompass.find(p,map).isEmpty())
            return answer("changed");
        int slot=NumberNineCompass.blank(p,route==OURS?handmade():null);
        if(slot<0)return answer(route==OURS?"no_made":"no_blank");
        long token=p.getRandom().nextLong();
        var next=fresh?map.fit(new Hut(writer(),worker.blockPosition().immutable(),token),day(),tick()):map.refit(token);
        if(next==map)return answer("changed");
        var bearing=switch(next.step()){
            case SEALED -> Bearing.PILLOW;
            case READ -> next.pin().isPresent()?Bearing.PIN:Bearing.PILLOW;
            default -> Bearing.HUT;
        };
        if(!NumberNineCompass.fit(p,slot,next,bearing))return answer("room");
        save(p,next);
        if(fresh)memory(worker,p,TRAINED,route==OURS?"together":"needle");
        touch(worker,p);
        p.sendSystemMessage(words("turn"));
        guide(p,next);
        return answer(fresh?route==OURS?"fitted_ours":"fitted":"new_needle");
    }
    private Page missing(NumberNineMap map,int route){
        if(route==REFIT)return issue(map,route);
        if(route==LOST)return new Page(words("lost_cost"),0,button("new_cost",REFIT),HOME);
        return new Page(words("bring_it"),0,button("lost",LOST),HOME);
    }
    private Page other(NumberNineMap map,int route,ItemStack compass){
        if(!map.reroute(day(),tick())){
            var at=map.hut().desk();
            return answer(map.step()==Step.READ?"else_read":map.step()==Step.SEALED?"else_letter":"else_wait",
                SURVEYOR.name(map.hut().writer()),at.getX(),at.getZ());
        }
        if(route!=ADOPT)return new Page(words("late",SURVEYOR.name(map.hut().writer())),0,
            button("appoint",ADOPT),HOME);
        var hut=new Hut(writer(),worker.blockPosition().immutable(),map.hut().issue());
        var next=map.pass(hut,day(),tick());
        if(next==map)return answer("changed");
        save(p,next);
        NumberNineCompass.update(p,next,compass,Bearing.HUT);
        memory(worker,p,HELP,"referral");
        touch(worker,p);
        return answer(next.step()==Step.FIELD?"late_field":"late_press");
    }
    private Page letter(NumberNineMap map,int route){
        if(route!=NAME && route!=TRACE){
            var first=map.door().orElseThrow();
            return new Page(words("inspect."+id(first.mark()),first.at().getX(),first.at().getZ()),0,
                button("addressed",NAME),button("keep",TRACE),HOME);
        }
        var next=map.write(writer(),route==NAME,day(),tick());
        if(next==map)return answer("changed");
        save(p,next);
        memory(worker,p,CONFIDENCE,next.lettered()?"address":"drawing");
        touch(worker,p);
        return answer(next.lettered()?"ink":"chalk");
    }
    private Page collect(NumberNineMap map,int route,ItemStack compass){
        if(!map.dries(day(),tick()))return answer(map.lettered()?"still_ink":"still_chalk");
        if(route!=TAKE)return new Page(words(map.lettered()?"envelope":"fold"),0,button("collect",TAKE),HOME);
        var next=map.seal(writer(),day(),tick());
        if(next==map)return answer("changed");
        save(p,next);
        NumberNineCompass.update(p,next,compass,Bearing.PILLOW);
        memory(worker,p,SHARED,next.lettered()?"ready":"drawing.ready");
        touch(worker,p);
        return answer("sealed");
    }
    private Page reply(NumberNineMap map,int route){
        if(map.told()<map.visits()){
            if(route!=REPORT)return new Page(words(map.told()<0?"did_it":"later_report"),0,
                button(map.visits()==0?"tell":"tell_more",REPORT),HOME);
            var next=map.tell(writer());
            if(next==map)return answer("changed");
            save(p,next);
            var sign=map.last().isPresent()?id(map.last().get().mark()):map.lettered()?"address":"drawing";
            memory(worker,p,KEPT,"thanks."+sign);
            return answer("heard."+sign);
        }
        return answer(map.lettered()?"desk_after":"desk_quiet");
    }
    Page page(int route){
        var map=survey(p);
        if(map==null)return new Page(words(Postbag.held(p.getMainHandItem())==Keepsake.WHORL?"hint_rose":"changed"),0,HOME);
        if(map.step()==Step.ASK)return commission(map,route);
        var item=NumberNineCompass.find(p,map);
        if(item.isEmpty())return missing(map,route);
        if(!map.own(writer()))return other(map,route,item);
        return switch(map.step()){
            case ASK -> throw new IllegalStateException();
            case FIELD -> answer("where");
            case TRACE -> letter(map,route);
            case DRY -> collect(map,route,item);
            case SEALED -> answer("to_ketti");
            case READ -> reply(map,route);
        };
    }
}
