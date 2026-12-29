package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.SaucerBook.*;
import static dev.wildercord.folk.SaucerTable.*;

/** Another visitor may have tamed the original guardian. A worker can
 * offer to rehearse the gestures instead, in their own company. */
record SaucerTeacher(Mob actor,ServerPlayer p) {
    static final int OPEN=32000;
    private static final int YES=OPEN+1,CALL=OPEN+2;
    private static final Choice HOME=option("road",0);
    static @Nullable Seat place(Mob actor){
        var role=WayRole.of(actor);
        if(role==null)return null;
        return switch(role){
            case TEA_MASTER->Seat.YUKI;
            case HOSTESS->Seat.ODIE;
            case MAIDEN->Seat.FREYA;
            case LANTERN_MAKER->Seat.KURO;
            default->null;
        };
    }
    static WayRole role(Seat seat){
        return switch(seat){
            case YUKI->WayRole.TEA_MASTER;
            case ODIE->WayRole.HOSTESS;
            case FREYA->WayRole.MAIDEN;
            case KURO->WayRole.LANTERN_MAKER;
        };
    }
    void greeting(List<Choice> choices){
        if(choices.size()>=6 || !RoadCompany.near(p,actor))return;
        var seat=place(actor);
        if(seat==null)return;
        var v=read(p).at(seat);
        if(v==null || !earned(p,seat))return;
        boolean knows=v.met().filter(m->m.kind()==Guest.REHEARSAL && m.who().equals(Life.identity(actor))).isPresent();
        if(v.step()==Step.ASKED || knows)choices.add(option(key(seat,"worker"),OPEN));
    }
    boolean available(Seat seat){
        if(place(actor)!=seat || !RoadCompany.near(p,actor) || !RoadCompany.free(actor)
                || !Knock.peaceful(p) || !Knock.peaceful(actor) || WayHall.involved(actor)
                || WayLife.book(actor).pending()!=null || RoadCall.wary(actor,p) || RoadCompany.booked(p))return false;
        // The host has already reserved their own place at an open tray.
        // A matching UUID alone does not let a different worker take it.
        boolean watching=SaucerTray.visiting(p,actor.getUUID());
        if(!Knock.free(p,watching?p:actor))return false;
        var duty=WayLife.current(actor,role(seat));
        if(duty==WayRole.Duty.REST || duty==WayRole.Duty.CLOSE)return false;
        return watching && p.tickCount%8!=0 || !WayLife.inDanger(actor,p.level()) && !interrupted();
    }
    boolean interrupted(){
        return !p.level().getEntitiesOfClass(ServerPlayer.class,actor.getBoundingBox().inflate(7),
            x->x!=p && FolkTalk.listening(x,actor)).isEmpty();
    }
    void attend(){
        WayLife.listen(actor,p,false);
        WayLife.stand(actor);
    }
    void release(){
        if(!interrupted() && !FolkTalk.listening(p,actor) && !WayHall.involved(actor))WayLife.listen(actor,p,true);
    }
    static void leave(ServerPlayer p,SaucerHost host){
        if(host!=null && host.kind()==Guest.REHEARSAL && p.level().getEntity(host.body()) instanceof Mob m
            && host.who().equals(Life.identity(m)))new SaucerTeacher(m,p).release();
    }
    Page page(int route){
        var seat=place(actor);
        if(seat==null || !earned(p,seat) || !available(seat))return new Page(words("worker.busy"),0,HOME);
        var v=read(p).at(seat);
        if(v==null)return new Page(words("changed"),0,HOME);
        if(v.step()!=Step.ASKED){
            var met=v.met().orElseThrow();
            if(met.kind()!=Guest.REHEARSAL || !met.who().equals(Life.identity(actor)))return new Page(words("changed"),0,HOME);
            if(route==CALL && v.taught()){
                recall(actor,p,CONFIDENCE,key(seat,"news"));
                return new Page(words(key(seat,"encore")),0,HOME);
            }
            return v.taught()?new Page(words(key(seat,"again")),0,option("bring.news",CALL),HOME):
                new Page(words(key(seat,"again")),0,HOME);
        }
        if(route==YES){
            if(!SaucerTray.ask(p,actor,seat))return new Page(words("worker.busy"),0,HOME);
            return new Page(words("worker.accept",Postbag.name(seat.gift),SaucerPantry.fee(seat).getDefaultInstance().getHoverName()),0,HOME);
        }
        return new Page(words(key(seat,"consent")),0,option("rehearse",YES),HOME);
    }
}
