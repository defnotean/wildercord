package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import dev.wildercord.world.sites.oathhold.WardVoice;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.IdaIndex.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** The invitation travels only to its addressee. A passing stranger
 * hears an ordinary question, never a spoiler or anyone's old entry. */
public final class IdaRain {
    private IdaRain(){}
    private static final int OPEN=30000,QUIET=OPEN+1,PRINT=OPEN+2,WAIT=OPEN+3,
        ALLOW=OPEN+4,MAKE=OPEN+5,REMIND=OPEN+6,HUSH=OPEN+7;
    static final Choice BACK=option("book",OPEN),HOME=option("home",0);
    private static final class Data {
        static final AttachmentType<IdaIndex> ORDER=AttachmentRegistry.create(
            Wildercord.id("ida_calendar"),b->b.persistent(IdaIndex.CODEC).copyOnDeath());
        static final AttachmentType<IdaWeek.Rain> RAIN=AttachmentRegistry.create(
            Wildercord.id("tin_cup_rain"),b->b.persistent(IdaWeek.Rain.CODEC));
        static final AttachmentType<Long> CALLED=AttachmentRegistry.create(Wildercord.id("ida_invitation"),
            b->b.persistent(com.mojang.serialization.Codec.LONG).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        IdaAlmanac.init();
        IdaPlate.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            ServerLevel l=server.overworld();
            int now=server.getTickCount();
            if(now%40==0 && l.isRaining()){
                var before=rain(l);
                var after=before.wet(Math.floorDiv(l.getOverworldClockTime(),24000));
                if(after!=before)l.setAttached(Data.RAIN,after);
            }
            if((now&7)!=0)return;
            for(var p:l.players())if(Math.floorMod(p.getId(),5)==Math.floorMod(now/8,5))chance(p);
        });
    }
    static Component line(String key,Object...args){return RoadCompany.text("ida."+key,args);}
    static Choice option(String key,int where){return new Choice(line(key),where);}
    static Page answer(Component words){return new Page(words,0,BACK,HOME);}
    static Page reply(String word,Object...args){return answer(line(word,args));}
    static void memory(Mob actor,ServerPlayer visitor,LifeHistory.Event event,String word){
        Life.remember(actor,visitor,event,"ida."+word);
        Life.remember(visitor,actor,event,"ida."+word);
    }
    static IdaWeek.Rain rain(ServerLevel l){return l.getAttachedOrElse(Data.RAIN,IdaWeek.Rain.EMPTY);}
    static @Nullable IdaIndex read(ServerPlayer p){return p.getAttached(Data.ORDER);}
    static void save(ServerPlayer p,IdaIndex order){p.setAttached(Data.ORDER,order);}
    static long day(ServerPlayer p){return RoadTale.day(p);}
    static long tick(ServerPlayer p){return p.level().getGameTime();}
    static boolean earned(ServerPlayer p){
        return p.level().dimension()==Level.OVERWORLD && RoadCompany.visitor(p) &&
            Keepsake.LEDGER.earned(Postbag.record(p)) && Quilt.read(p).done(Keepsake.LEDGER);
    }

    /** Advance at most one record on login, on a visit or when the
     * weather turns. No resident is loaded or walked for a calendar. */
    static @Nullable IdaIndex current(ServerPlayer p){
        var plan=read(p);
        if(plan==null || !plan.active() || p.level().dimension()!=Level.OVERWORLD)return plan;
        var week=plan.week().orElseThrow();
        if(!week.waiting())return plan;
        var next=plan.update(week.rain(rain(p.level()),day(p)));
        if(next!=plan)save(p,next);
        return next;
    }
    private static boolean ida(OathholdCitizen actor){
        var f=actor.ward();
        return f!=null && f.story()!=null && f.story().gift()==Keepsake.LEDGER;
    }
    private static void chance(ServerPlayer p){
        if(!RoadCompany.visitor(p))return;
        var note=current(p);
        long today=day(p);
        long last=p.getAttachedOrElse(Data.CALLED,-1L);
        if(last==Long.MAX_VALUE || !RoadCompany.daytime(p.level()) || p.tickCount<132 || !Knock.peaceful(p))return;
        if(note==null){
            if(last!=-1)return;
        }else{
            if(!note.active() || last>=today || !earned(p))return;
            var week=note.week().orElseThrow();
            if(!week.free(today,tick(p)) || !note.room().closerToCenterThan(p.position(),16))return;
        }
        for(var actor:p.level().getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(6,3,6),IdaRain::ida)){
            if(IdaPlate.busy(actor) || !WardVoice.mayAsk(actor,p) || note!=null && !note.home(actor.workplace()) ||
                !Knock.begin(p,actor))continue;
            try{
                String word=note==null?"window":("call."+note.week().orElseThrow().today(today));
                p.setAttached(Data.CALLED,note==null?-2L:today);
                actor.getLookControl().setLookAt(p,32,28);
                RoadCompany.say(actor,p,actor.ward().name(),"ida."+word);
            }finally{
                Knock.finish(p,actor);
            }
            return;
        }
    }

    static void made(Mob worker,ServerPlayer p,RoadTrip trip){
        if(trip.activity()!=RoadTrip.Activity.BENCH || !p.getUUID().equals(trip.guest()) || !earned(p))return;
        var plan=read(p);
        if(plan==null || plan.active() || plan.working().isEmpty())return;
        var hand=RoadHand.look(worker);
        if(hand!=RoadHand.PAPERMAKER && hand!=RoadHand.MILLER)return;
        var task=hand==RoadHand.PAPERMAKER?Job.SHEET:Job.BREAD;
        var name=RoadCompany.name(worker,hand);
        var mark=new Maker(Life.identity(worker),name,p.getGameProfile().name());
        var next=plan.finish(mark,task,trip.started());
        if(next==plan)return;
        save(p,next);
        p.sendSystemMessage(line("made."+task.id(),name));
    }

    private static Page choose(OathholdCitizen actor,ServerPlayer p,int route,@Nullable IdaIndex draft){
        long date=day(p),now=tick(p);
        boolean first=draft==null;
        var before=first?IdaIndex.ask(actor.workplace(),Quilt.read(p).turned(Keepsake.LEDGER),date,now):draft;
        if(route==WAIT && first){
            save(p,before);
            memory(actor,p,CONFIDENCE,"time");
            return reply("sleep");
        }
        if(route==PRINT){
            if(!before.allow(date,now))return reply("sleep");
            return new Page(line("consent"),0,option("accept",ALLOW),option("private",QUIET),HOME);
        }
        if(route==QUIET || route==ALLOW){
            var next=before.grant(route==ALLOW,date,now);
            if(next==before)return reply("changed");
            save(p,next);
            memory(actor,p,PROMISE,next.signed()?"name":"fold");
            p.sendSystemMessage(line("makers"));
            return reply(next.signed()?"permission":"sealed");
        }
        return new Page(line(first?(before.drops()?"wish":"ink"):"consider"),0,option("private",QUIET),
            option(first?"ask":"again",first?WAIT:PRINT),HOME);
    }
    private static Page visit(OathholdCitizen actor,ServerPlayer p,int route){
        if(!earned(p))return new Page(line("intro"),0,HOME);
        var note=current(p);
        if(note==null || note.thinking())return choose(actor,p,route,note);
        if(note.active()){
            if(route==REMIND || route==HUSH){
                p.setAttached(Data.CALLED,route==HUSH?Long.MAX_VALUE:day(p));
                return reply(route==HUSH?"quietnow":"nexttime");
            }
            var call=p.getAttachedOrElse(Data.CALLED,-1L)==Long.MAX_VALUE
                ?option("remind",REMIND):option("hush",HUSH);
            return new IdaBirthday(actor,p,note).page(route,call);
        }
        if(!note.supplied())return reply(note.paper().isPresent()?"bread":note.loaf().isPresent()?"paper":"makers");
        if(route==MAKE){
            if(RoadCompany.booked(p))return reply("busy");
            return answer(IdaAlmanac.bake(actor,p,note));
        }
        return new Page(line(note.signed()?"proof_name":"proof_fold"),0,option("make",MAKE),HOME);
    }

    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page original){
        if(!ida(actor) || !RoadCompany.near(p,actor) || !Knock.peaceful(p) || !Knock.peaceful(actor) ||
            p.level().dimension()!=Level.OVERWORLD)return original;
        var draft=read(p);
        if(draft!=null && !draft.home(actor.workplace()))return original;
        if(route==0 || route==2 || route==3){
            var menu=new ArrayList<>(original.menu());
            menu.add(earned(p)?BACK:option("cake",OPEN));
            return new Page(original.words(),menu,original.remember());
        }
        return route>=OPEN?visit(actor,p,route):original;
    }
}
