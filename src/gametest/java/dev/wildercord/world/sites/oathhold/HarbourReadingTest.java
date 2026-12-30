package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.FISHMONGER_SAILOR;

/** The shop ledger is across the counter, eleven level steps around
 * the end. Join the fishmonger over his shoulder after he has read it.
 * Check that the same joke belongs to both people after a reload. */
public final class HarbourReadingTest extends CrewWalkTest {
    private OathholdCitizen dorian;
    private BlockPos book(){return BlockPos.containing(pos(511,2,-44));}
    private String line(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 67;}
    @Override protected int delay(boolean first){return first?42:7;}
    private String report(){
        var day=dorian.day();
        var walk=day.market;
        return dorian.neighbourName()+" "+dorian.position()+" "+day.goal()+" at "+level.getOverworldClockTime()+
            " road "+day.road()+" step "+day.feet.index()+" visit "+(walk==null?"-":walk.venue()+
            " page "+walk.page()+" held "+walk.held()+" returning "+walk.headingHome());
    }
    private void until(int limit,String reason,BooleanSupplier condition){
        for(int i=0;i<limit;i+=3){
            if(world.getServer().computeOnServer(s->condition.getAsBoolean()))return;
            client.waitTicks(3);
        }
        server(()->check(condition.getAsBoolean(),reason+" "+report()));
    }
    private void resident(){
        OathholdLaw.registerCityNow(level,0,169,0);
        book(511,2,-44,1);
        var item=((LecternBlockEntity)level.getBlockEntity(book())).getBook();
        check(OpenPage.at(item,0)==OpenPage.SMOKED,"wrong smokehouse book");
        var home=BlockPos.containing(pos(518,2,-39));
        dorian=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        dorian.setUUID(new UUID(529,0));
        dorian.configure(FISHMONGER_SAILOR,518,2,-39,home,4);
        dorian.snapTo(home.getX()+.5,home.getY(),home.getZ()+.5,180,0);
        dorian.finalizeSpawn(level,level.getCurrentDifficultyAt(home),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(dorian) && dorian.ordinary() && dorian.neighbourName().startsWith("Dorian"),report());
    }
    private void remembered(){
        var left=Life.history(dorian).last(user().getUUID(),SHARED);
        var right=Life.history(user()).last(dorian.getUUID(),SHARED);
        String joke=OpenPage.SMOKED.memory(2);
        check(left!=null && right!=null && joke.equals(left.subject()) && joke.equals(right.subject()),report());
    }
    @Override protected void record(){
        place("smokehouse",495,-62,540,-23,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(9044);
        view("at_work",517.05,3.62,-42.4,518,3.18,-39);
        loaded(518,1,-39);
        server(this::resident);
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(60,"no shift",()->dorian.day().hours()!=null && PostNews.atPost(dorian) &&
                dorian.day().goal()==CityHours.Task.DUTY);
            server(()->check(dorian.day().market==null && dorian.day().hours().plan(
                level.getOverworldClockTime(),false,false,19,13)==CityHours.Task.DUTY,report()));
            until(267,"missed the end of the counter",()->dorian.day().market!=null &&
                dorian.day().market.readingAt(book()) && dorian.getX()<book().getX()+2.43);
            server(()->{
                check(dorian.day().goal()==CityHours.Task.READ && dorian.getY()==book().getY() &&
                    dorian.day().market.page()==null && dorian.getZ()>book().getZ()+2,report());
                System.out.println("CROSSING left the counter "+report());
            });
            view("around_the_end",510.2,3.62,-42.4,512,3.12,-40.3);
            until(121,"no reader",()->dorian.day().market!=null && dorian.day().market.readingAt(book()) &&
                dorian.activity()==CityHours.Task.READ);
            server(()->check(dorian.onGround() && dorian.position().distanceToSqr(Vec3.atBottomCenterOf(book().east()))<.04 &&
                dorian.day().market.page()==null,report()));
            view("smoked_for_the_crossing",510.42,3.65,-46.5,511.7,3.05,-44);
            until(249,"didn't sit",()->dorian.day().market!=null && dorian.day().market.held()>=27);
            server(()->{
                var walk=dorian.day().market;
                var seat=walk.venue().place();
                check(walk.atStop() && walk.page()==OpenPage.SMOKED && walk.venue().kind()==MarketHours.Stop.BENCH &&
                    seat.seat().equals(BlockPos.containing(pos(516,2,-38))) &&
                    dorian.position().distanceToSqr(seat.here())<.11 && LaneTrip.act(dorian.walkAbout())==LaneTrip.Act.READ,
                    report());
                System.out.println("CROSSING sat with the page "+report());
            });
            view("fishmonger",514.5,3.71,-41.8,516,3.23,-38.25);
            var id=dorian.getUUID();
            meet("Dorian","basket",m->id.equals(m.getUUID()),true);
            check(line().contains("abbey"),line());
            pick(0);
            check(line().contains("empty basket"),line());
            picture("the_boy");
            pick(1);
            check(line().contains("bow to him"),line());
            picture("the_plume");
            server(this::remembered);
            leave();
            until(650,"didn't finish",()->dorian.day().market==null && PostNews.atPost(dorian));
            server(()->check(dorian.walkAbout()==0 && level.getOverworldClockTime()<10206 &&
                ((LecternBlockEntity)level.getBlockEntity(book())).getPage()==0,report()));
            view("returned",517.6,3.62,-42.2,518,3.13,-39);
        }finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    @Override protected void afterClose(TestWorldSave save){
        var id=dorian.getUUID();
        try(var opened=save.open()){
            world=opened;
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(id)!=null,366);
            s.runOnServer(server->{
                level=server.overworld();
                dorian=(OathholdCitizen)level.getEntity(id);
                remembered();
                check(dorian.day().market==null && PostNews.atPost(dorian),report());
            });
            // Keep the clock in the same break for at least a full planning
            // pulse. An eager load can otherwise pass before he sets out.
            client.waitTicks(38);
            s.runOnServer(server->{
                check(dorian.day().market==null && PostNews.atPost(dorian)
                    && dorian.walkAbout()==0,"second departure after reload "+report());
                System.out.println("CROSSING closed the book once "+report());
            });
            time(10470);
            view("after_work",517.6,3.62,-42.2,518,3.13,-39);
            meet("Dorian","white_feather",m->id.equals(m.getUUID()),true);
            check(line().contains("white feather"),line());
            System.out.println("CROSSING remembers "+line());
            leave();
        }
    }
}
