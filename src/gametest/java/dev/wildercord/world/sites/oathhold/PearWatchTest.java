package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.TOWNSFOLK;

/** An ordinary market visit should still be in progress long after the
 * first speaker finishes. Ask the host to join, keep the choice open
 * through the old abandonment threshold, answer and let them finish. */
public final class PearWatchTest extends CrewWalkTest {
    private static final UUID QUENTIN=new UUID(783,84),ALARIC=new UUID(784,1);
    private OathholdCitizen host,guest;
    private UUID player;
    private int turns;
    private long cue,first,last;
    private boolean mismatch;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?47:8;}

    private OathholdCitizen resident(UUID id,int x){
        var post=BlockPos.containing(pos(x,1,615));
        var p=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        p.setUUID(id);
        p.configure(TOWNSFOLK,x,1,615,post,5);
        p.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        p.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(p) && p.ordinary(),"missing "+post);
        return p;
    }
    private String report(){
        var d=guest.day();
        var w=d.market;
        return "clock "+level.getOverworldClockTime()+" speaker changes "+turns+" "+(last-first)+" ticks "+
            host.position()+" "+host.day().goal()+" "+guest.position()+" "+d.goal()+" "+d.road()+" "+
            (w==null?"-":w.venue()+" held "+w.held()+" returning "+w.headingHome());
    }
    private void observe(){
        long a=host.doorstep(),b=guest.doorstep();
        if(a==0 || a==cue || BreadPass.passing(a))return;
        boolean out=turns%2==1;
        var speaker=out?guest:host;
        var w=guest.day().market;
        if(w==null || w.headingHome() || w.venue()==null || w.venue().kind()!=MarketHours.Stop.COMPANY ||
                !w.venue().inConversation(host,guest) || !guest.hasLineOfSight(host) ||
                !BreadPass.matched(a,b,host.getId(),guest.getId()) ||
                BreadPass.turn(speaker.doorstep())!=BreadPass.Turn.SPEAK)mismatch=true;
        cue=a;
        if(turns++==0)first=level.getGameTime();
        last=level.getGameTime();
        System.out.println("PEAR "+speaker.neighbourName()+" "+report());
    }
    private void until(int limit,String why,BooleanSupplier ready){
        for(int t=0;t<limit;t+=3){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(3);
        }
        server(()->check(ready.getAsBoolean(),why+" "+report()));
    }
    private String page(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    private void memory(){
        var a=Life.history(host).last(player,RETURN);
        var b=Life.history(guest).last(player,SHARED);
        check(a!=null && b!=null && Doorstep.PEAR.equals(a.subject()) && Doorstep.PEAR.equals(b.subject()) &&
            a.witness().equals(Life.identity(guest)) && b.witness().equals(Life.identity(host)),
            "lost context "+a+" "+b);
    }
    @Override protected void record(){
        place("pear_watch",-44,594,1,639,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(3105);
        view("lane",-23,2.62,618.31,-23,2.1,615.12);
        loaded(-24,0,615);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            player=user().getUUID();
            user().setGameMode(GameType.SURVIVAL);
            host=resident(ALARIC,-24);
            guest=resident(QUENTIN,-15);
            check(guest.day().home().friend()==host.day().home() && host.neighbourName().startsWith("Alaric") &&
                guest.neighbourName().startsWith("Quentin"),report());
        });
        var active=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(s->{
            var test=active.get();
            if(test!=null && test.level.getServer()==s)test.observe();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(374,"didn't call",()->turns>=1);
            client.waitTicks(11);
            picture("pear_question");
            until(161,"no reply",()->turns>=2);
            picture("pear_stem");
            until(161,"no explanation",()->turns>=3);
            meet("Alaric","pear_join",m->ALARIC.equals(m.getUUID()),true);
            pick(0);
            check(page().contains("supper"),page());
            picture("pear_offer");
            client.waitTicks(67);
            server(()->check(turns==3 && host.day().door().seated(user()) && host.day().door().receiving(guest) &&
                guest.day().market!=null && !guest.day().market.headingHome(),"lost visitor "+report()));
            pick(0);
            check(page().contains("turnip"),page());
            picture("pear_duty");
            server(this::memory);
            leave();
            until(174,"no final turn",()->turns==4);
            until(740,"didn't finish",()->guest.day().market==null && PostNews.atPost(guest));
            server(()->{
                check(!mismatch && turns==4 && last-first>=194 && !host.day().door().talking() &&
                    !guest.day().door().talking() && guest.doorstep()==0 && host.doorstep()==0,report());
                check(Life.history(host).last(Life.identity(guest),SHARED)!=null &&
                    Life.history(guest).last(Life.identity(host),SHARED)!=null,"no shared laugh");
                check(guest.position().distanceToSqr(Vec3.atBottomCenterOf(guest.workplace()))<.18,report());
                System.out.println("PEAR finished "+report());
            });
        }finally{
            active.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            world=opened;
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(ALARIC)!=null &&
                server.overworld().getEntity(QUENTIN)!=null,381);
            s.runOnServer(server->{
                level=server.overworld();
                host=(OathholdCitizen)level.getEntity(ALARIC);
                guest=(OathholdCitizen)level.getEntity(QUENTIN);
                memory();
            });
            client.waitTicks(24);
            meet("Alaric","pear_alaric",m->ALARIC.equals(m.getUUID()),true);
            check(page().contains("standing guard"),page());
            System.out.println("PEAR remembered "+page());
            leave();
            meet("Quentin","pear_quentin",m->QUENTIN.equals(m.getUUID()),true);
            check(page().contains("pockets"),page());
            System.out.println("PEAR remembered "+page());
            leave();
        }
    }
}
