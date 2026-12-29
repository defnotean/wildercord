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
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** A real break on the fountain's west side. Only the work addresses,
 * ID for a repeatable shift and starting hour are chosen. No route,
 * memory, stage, origin of the conversation or arrival is imposed. */
public final class MarketBreakTest extends CrewWalkTest {
    private static final UUID BRAM=new UUID(388,119);
    private OathholdCitizen bram,tyne;
    private Vec3 previous;
    private double longest,distanceWalked;
    private int seated;
    private boolean arose;
    private UUID guest;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?47:7;}

    private OathholdCitizen resident(Archetype job,int x,int z,boolean regular){
        var post=BlockPos.containing(pos(x,1,z));
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        if(regular)m.setUUID(BRAM);
        m.configure(job,x,1,z,post,6);
        m.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(m),"missing "+post);
        return m;
    }
    private void observe(){
        if(previous!=null){
            double d=bram.position().distanceTo(previous);
            distanceWalked+=d;
            longest=Math.max(longest,d);
        }
        previous=bram.position();
        var walk=bram.day().market;
        if(walk==null)return;
        var venue=walk.venue();
        var act=LaneTrip.act(bram.walkAbout());
        if(act==LaneTrip.Act.RISE)arose=true;
        if(venue!=null && walk.atStop() && act==LaneTrip.Act.SIP && venue.place().seated() &&
                bram.position().distanceToSqr(venue.place().here())<.12 &&
                !bram.isPassenger() && bram.onGround() && bram.hasLineOfSight(tyne))seated++;
    }
    private String report(){
        var d=bram.day();
        var w=d.market;
        return bram.position()+" "+d.goal()+" road "+d.road()+" step "+d.feet.index()+" "+bram.activity()+
            " at "+level.getOverworldClockTime()+" venue "+(w==null?"none":w.venue()+" back "+w.headingHome()+
            " ticks "+w.held())+" seated "+seated+" walked "+distanceWalked+" longest "+longest+
            " Tyne "+tyne.position()+" "+tyne.day().goal()+" cue "+LaneTrip.act(bram.walkAbout());
    }
    private void until(int limit,String why,BooleanSupplier ready){
        for(int n=0;n<limit;n+=4){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),why+" "+report()));
    }
    private String page(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    @Override protected void record(){
        place("market_break",-64,599,-19,650,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(3140);
        view("before",-45.7,2.63,617.6,-41,1.91,615);
        loaded(-41,1,615);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            guest=user().getUUID();
            var part=Mummer.of(-1,5);
            tyne=resident(part.home().archetype(),part.home().lx(),part.home().lz(),false);
            bram=resident(Archetype.TOWNSFOLK,-41,615,true);
            check(bram.ordinary() && tyne.mask()==part && bram.neighbourName().startsWith("Bram"),report());
            previous=bram.position();
        });
        var active=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(s->{
            var test=active.get();
            if(test!=null && test.level.getServer()==s)test.observe();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(123,"never left",()->bram.day().road()==6 && distanceWalked>2.7);
            view("turn",-42.8,2.62,619.87,-47,1.87,620);
            until(312,"failed to sit",()->seated>=26);
            server(()->{
                var venue=bram.day().market.venue();
                check(venue.kind()==MarketHours.Stop.STAGE && venue.target().equals(tyne.getUUID()) &&
                    venue.place().seated() && bram.getY()>170.4 && distanceWalked>10.2,report());
                check(!StreetSeat.vacant(user(),venue.place().seat(),venue.place().toward()),"occupied bench available");
                System.out.println("BREAK seated "+report());
            });
            view("watch",-50.64,2.64,625.2,-44.31,1.99,625.5);
            meet("Bram","market_turn",m->BRAM.equals(m.getUUID()),true);
            pick(0);
            check(page().contains("first two steps"),page());
            picture("market_feet");
            pick(0);
            check(page().contains("heel"),page());
            picture("market_notice");
            server(()->{
                var m=Life.history(bram).last(guest,SHARED);
                check(m!=null && m.subject().equals("feet of Tyne"),"lost observation "+m);
                check(!bram.day().market.join(user(),2),"duplicate intervention");
            });
            leave();
            view("listen",-49.8,2.59,624.4,-44,2.19,625);
            until(792,"failed to get up and return",()->bram.day().market==null &&
                bram.position().distanceToSqr(Vec3.atBottomCenterOf(bram.workplace()))<.13);
            server(()->{
                check(arose && seated>=210 && longest<.81 && distanceWalked>21 && bram.walkAbout()==0,report());
                System.out.println("BREAK returned "+report());
            });
            view("home",-44.1,2.62,617.9,-41,1.97,615);
        }finally{
            active.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            world=opened;
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(BRAM)!=null,365);
            s.runOnServer(server->{
                level=server.overworld();
                bram=(OathholdCitizen)level.getEntity(BRAM);
                check(bram.day().market==null && Life.history(bram).last(guest,SHARED)!=null,"forgotten seat");
            });
            client.waitTicks(22);
            meet("Bram","market_greeting",m->BRAM.equals(m.getUUID()),true);
            check(page().contains("Tyne") && page().contains("heels"),page());
            System.out.println("BREAK remembered "+page());
            leave();
        }
    }
}
