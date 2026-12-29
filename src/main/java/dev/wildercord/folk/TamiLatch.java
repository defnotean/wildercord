package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.BattlefieldRules;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.player.Heart;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.TamiRecord.*;

/** Tami still tells her whole story and keeps the original two quilt endings.
 * The small key and the Testament are separate, server-held discoveries. */
public final class TamiLatch {
    private TamiLatch(){}
    private static final int OPEN=28000,GUIDE=OPEN+1,CANCEL=OPEN+2,RESET=OPEN+3,REPORT=OPEN+4,PARCEL=OPEN+5,
        DETAIL=OPEN+10,CHOOSE=OPEN+20;
    private static final Choice HOME=option("bed",0),BACK=option("pattern",OPEN),HELP=option("where",GUIDE);
    private static final class Data {
        static final AttachmentType<TamiRecord> BOOK=AttachmentRegistry.create(
            Wildercord.id("tami_latch"),b->b.persistent(TamiRecord.CODEC).copyOnDeath()
                .syncWith(ByteBufCodecs.fromCodec(TamiRecord.CODEC),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();TamiDoor.init();}
    static @Nullable TamiRecord read(Player player){return player.getAttached(Data.BOOK);}
    static void save(ServerPlayer p,TamiRecord next){p.setAttached(Data.BOOK,next);}
    static Component line(String key,Object...args){return RoadCompany.text("latch."+key,args);}
    static Choice option(String key,int where){return new Choice(line(key),where);}
    static void memory(Mob worker,ServerPlayer p,LifeHistory.Event event,String word){
        Life.remember(worker,p,event,"latch."+word);
        Life.remember(p,worker,event,"latch."+word);
    }
    static boolean eligible(ServerPlayer p){
        return p.level().dimension()==Level.OVERWORLD && RoadCompany.visitor(p) && Knock.peaceful(p)
            && Keepsake.KEY.earned(Postbag.record(p)) && Quilt.read(p).done(Keepsake.KEY);
    }
    static boolean proof(ServerPlayer p,Kind type){
        return Heart.discovered(p,"aura:sword_tomb") && Heart.discovered(p,BattlefieldRules.memory(type.memorial).key());
    }
    private static Page reply(String key,Object... args){return new Page(line(key,args),0,BACK,HOME);}
    private static Page pattern(OathholdCitizen actor,ServerPlayer p,int route){
        if(!Heart.discovered(p,"aura:sword_tomb"))return new Page(line("testament"),0,HOME);
        var menu=new ArrayList<Choice>();
        for(var kind:Kind.values()){
            int i=kind.ordinal();
            if(!proof(p,kind))continue;
            if(route==DETAIL+i)return new Page(line("plan."+kind.id()),0,option("trace",CHOOSE+i),BACK,HOME);
            if(route==CHOOSE+i){
                boolean ribbon=Quilt.read(p).turned(Keepsake.KEY);
                save(p,TamiRecord.draw(actor.workplace(),kind,ribbon));
                memory(actor,p,PROMISE,"plan."+kind.id());
                p.sendSystemMessage(line("guide",line("role."+kind.id())));
                return reply(ribbon?"ribbon":"bar");
            }
            menu.add(option("choose."+kind.id(),DETAIL+i));
        }
        var ask=line(menu.isEmpty()?"unknown":"offer");
        menu.add(HELP);
        menu.add(HOME);
        return new Page(ask,menu,0);
    }
    private static Page visit(OathholdCitizen actor,ServerPlayer p,int route){
        if(route==GUIDE)return reply("memorials");
        var sketch=read(p);
        if(sketch==null)return pattern(actor,p,route);
        var kind=sketch.pattern();
        var key=line("role."+kind.id());
        if(!sketch.live()){
            if(route==CANCEL)return new Page(line("erase"),0,option("yes",RESET),BACK,HOME);
            if(route==RESET){
                p.removeAttached(Data.BOOK);
                memory(actor,p,CONFIDENCE,"erase");
                return reply("startover");
            }
            var inn=sketch.inn().orElse(null);
            var clue=inn==null?line("guide",key):
                line("marked",inn.courier().name(),inn.door().getX(),inn.door().getZ(),key);
            return new Page(clue,0,option("erase.ask",CANCEL),HELP,HOME);
        }
        var inn=sketch.inn().orElseThrow();
        String keeper=inn.keeper().orElseThrow().name();
        if(route==REPORT && !sketch.reported()){
            save(p,sketch.report(actor.workplace()));
            memory(actor,p,KEPT,"tell."+kind.id());
            return reply((sketch.ribbon()?"bow.":"up.")+kind.id(),keeper);
        }
        if(!sketch.reported())return new Page(line("waiting"),0,option("tell",REPORT),HOME);
        if(sketch.parcel().filter(Parcel::received).isPresent()){
            if(route==PARCEL){
                memory(actor,p,SHARED,"story."+kind.id());
                return reply("share."+kind.id(),inn.courier().name());
            }
            return new Page(line("again",keeper,inn.door().getX(),inn.door().getZ()),0,option("parcel",PARCEL),HOME);
        }
        return reply("again",keeper,inn.door().getX(),inn.door().getZ());
    }

    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page original){
        var person=actor.ward();
        if(person==null || person.story()==null || person.story().gift()!=Keepsake.KEY || !eligible(p)
            || !RoadCompany.near(p,actor) || !Knock.peaceful(actor))return original;
        var sketch=read(p);
        if(sketch!=null && !sketch.home(actor.workplace()))return original;
        if(route==0 || route==2 || route==3){
            var menu=new ArrayList<>(original.menu());
            menu.add(BACK);
            return new Page(original.words(),menu,original.remember());
        }
        return route>=OPEN?visit(actor,p,route):original;
    }
}
