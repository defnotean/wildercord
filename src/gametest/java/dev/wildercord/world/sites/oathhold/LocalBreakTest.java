package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Two unmodified public rooms. A side-window seller must put out
 * the counter in person. An upstairs reader has a chair immediately
 * beside him, but walks around it to sit down from the open side. */
public final class LocalBreakTest extends CrewWalkTest {
    private OathholdCitizen seller,guest;
    private int tired;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?45:7;}

    private OathholdCitizen resident(Archetype job,int x,int y,int z,int serial){
        var post=BlockPos.containing(pos(x,y,z));
        var p=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        p.setUUID(new UUID(388,serial));
        p.configure(job,x,y,z,post,5);
        p.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        p.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(p),"missing "+post);
        return p;
    }
    private String report(OathholdCitizen p){
        if(p==null)return "-";
        var d=p.day();
        var w=d.market;
        return p.neighbourName()+" "+p.position()+" "+d.road()+" "+d.goal()+" "+d.feet.index()+
            " cue "+LaneTrip.act(p.walkAbout())+" "+(p.errand()!=null?p.errand().phase(level.getGameTime()):"-")+
            " "+(w==null?"-":w.venue()+" held "+w.held()+" back "+w.headingHome());
    }
    private String report(){
        return level.getOverworldClockTime()+" guest "+report(guest)+" seller "+report(seller);
    }
    private void until(int ticks,String why,BooleanSupplier ready){
        for(int t=0;t<ticks;t+=3){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(3);
        }
        server(()->check(ready.getAsBoolean(),why+" "+report()));
    }
    private String page(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    private boolean here(){
        var w=guest.day().market;
        return w!=null && w.atStop() && w.held()>=24;
    }
    private void back(String story){
        until(936,"didn't return",()->guest.day().market==null && PostNews.atPost(guest));
        server(()->{
            var note=Life.history(guest).last(user().getUUID(),SHARED);
            check(note!=null && note.subject().equals(story) && guest.walkAbout()==0 &&
                guest.day().fatigue()<tired,"lost break "+story+" "+report());
            System.out.println("LOCAL BREAK remembered "+story+" "+report());
        });
        world.getServer().runCommand("gamerule advance_time false");
    }
    private boolean trading(){
        var trip=seller.errand();
        long now=level.getGameTime();
        return trip!=null && trip.phase(now)<237 && trip.lane(now).trade()==Lane.Use.HERBS &&
            MarketStop.window(trip,seller.workplace(),seller.position(),seller.walkAbout(),
                now,level.getOverworldClockTime())!=null;
    }
    private void tea(){
        place("window_cup",869,-426,921,-379,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(3298);
        view("shop",911.45,3.66,-399.1,909,3.16,-396.1);
        loaded(909,1,-396);
        server(()->{
            seller=resident(SCHOLAR_SCRIBE,900,2,-404,173);
            guest=resident(TOWNSFOLK,888,2,-404,25);
            check(seller.errand()!=null && seller.errand().keeper() && guest.ordinary() &&
                guest.neighbourName().startsWith("Edric"),report());
        });
        // Seller cycles on game time. The customer is still on shift.
        until(2*LaneTrip.CYCLE+70,"counter failed to open",this::trading);
        server(()->check(!PostNews.atPost(seller) && guest.day().market==null,report()));
        world.getServer().runCommand("gamerule advance_time true");
        until(155,"no visitor",()->guest.day().market!=null && guest.day().feet.index()>=4);
        view("lane",896,3.65,-402.1,893,3.1,-404);
        until(249,"no cup",this::here);
        server(()->{
            var order=guest.day().market.venue();
            var line=Life.history(seller).last(Life.identity(guest),MET);
            check(order.kind()==MarketHours.Stop.TEA && order.target().equals(seller.getUUID()) &&
                order.path().last()>=25 && !PostNews.atPost(seller) && guest.hasLineOfSight(seller) &&
                LaneTrip.act(seller.walkAbout())==LaneTrip.Act.COUNTER && WindowCall.of(seller)==null &&
                MarketStop.publicPlace(seller.errand(),seller.workplace(),order.place().stop(),level.getGameTime()) &&
                line!=null && line.subject().equals("a cup at the window"),"false sale "+report());
            tired=guest.day().fatigue();
            System.out.println("LOCAL BREAK tea "+report());
        });
        view("cup",911.68,3.62,-398.21,909,3.14,-397);
        meet("Edric","herb_cup",p->p.getUUID().equals(new UUID(388,25)),true);
        pick(0);
        check(page().contains("mouthful"),page());
        pick(0);
        check(page().contains("carts"),page());
        picture("herb_quiet");leave();
        back("quiet cup");
    }
    private void reading(){
        place("lantern_book",32,88,78,153,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(4174);
        view("ledge",61.05,7.62,113.42,64,7.04,115);
        loaded(64,5,114);
        server(()->{
            seller=null;
            guest=resident(TOWNSFOLK,64,6,114,2);
            check(guest.ordinary() && guest.neighbourName().startsWith("Dorian"),report());
        });
        world.getServer().runCommand("gamerule advance_time true");
        until(284,"no reader",this::here);
        server(()->{
            var stop=guest.day().market.venue();
            check(stop.kind()==MarketHours.Stop.BENCH && stop.place().seated() &&
                stop.place().seat().equals(BlockPos.containing(pos(64,6,115))) &&
                stop.place().stop().equals(BlockPos.containing(pos(63,6,115))) && stop.path().last()==2 &&
                LaneTrip.act(guest.walkAbout())==LaneTrip.Act.READ && guest.onGround() && !guest.isPassenger() &&
                guest.position().distanceToSqr(stop.place().here())<.13,"not on ledge "+report());
            check(!StreetSeat.vacant(user(),stop.place().seat(),stop.place().toward()),"advertised occupied chair");
            tired=guest.day().fatigue();
            System.out.println("LOCAL BREAK ledge "+report());
        });
        view("read",61.12,7.71,113.37,63.67,7.18,115);
        meet("Dorian","ledge_book",p->p.getUUID().equals(new UUID(388,2)),true);
        pick(0);
        check(page().contains("margin"),page());
        pick(0);
        check(page().contains("shoes"),page());
        picture("ledge_note");leave();
        back("carry your shoes");
    }
    @Override protected void record(){
        try{tea();reading();}
        finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    /** Return on Dorian's next shift. A world reload and a later
     * clock are intentional. The reader must walk back unaided. */
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            world=opened;
            var id=new UUID(388,2);
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(id)!=null,366);
            s.runOnServer(server->{
                level=server.overworld();
                guest=(OathholdCitizen)level.getEntity(id);
                var last=Life.history(guest).last(user().getUUID(),SHARED);
                check(last!=null && last.subject().equals("carry your shoes") && guest.day().market==null,report());
            });
            time(29809);
            view("return",61.05,7.62,113.42,64,7.04,115);
            try{
                s.runCommand("gamerule advance_time true");
                until(285,"no second visit",this::here);
                server(()->{
                    var visit=guest.day().market;
                    var before=visit.recall(user());
                    check(visit.venue().place().seat().equals(BlockPos.containing(pos(64,6,115))) &&
                        before!=null && before.first() && !before.finished() && LaneTrip.act(guest.walkAbout())==
                        LaneTrip.Act.READ,"forgot the book "+report());
                    tired=guest.day().fatigue();
                });
                meet("Dorian","ledge_again",p->p.getUUID().equals(id),true);
                check(page().contains("our book"),page());
                pick(0);
                check(page().contains("promise") && page().contains("pages stuck"),page());
                picture("ledge_light");
                pick(0);
                check(page().contains("bare footprints"),page());
                picture("ledge_footprints");
                leave();
                back("paired footprints");
                meet("Dorian","ledge_return",p->p.getUUID().equals(id),true);
                check(page().contains("two sets of footprints"),page());
                System.out.println("LOCAL BREAK found the footprints "+page());
                leave();
            }finally{s.runCommand("gamerule advance_time false");}
        }
    }
}
