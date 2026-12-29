package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.CARPENTER_MASON;

/** Above the Exchange, a carpenter's first chair is nine blocks to
 * one side and eleven blocks forward. It was invisible to the
 * former cross-shaped search despite an unbroken level aisle.
 * Open the next page of the tower's real book after reloading. */
public final class ClockBenchTest extends CrewWalkTest {
    private OathholdCitizen mira;
    private int before;
    private BlockPos lectern(){return BlockPos.containing(pos(0,41,582));}
    private String page(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?43:7;}
    private String report(){
        var day=mira.day();
        var walk=day.market;
        return mira.neighbourName()+" "+mira.position()+" "+day.goal()+" at "+level.getOverworldClockTime()+
            " road "+day.road()+" step "+day.feet.index()+" fatigue "+day.fatigue()+
            " visit "+(walk==null?"-":walk.venue()+" page "+walk.page()+" held "+walk.held()+
            " returning "+walk.headingHome());
    }
    private void until(int limit,String why,BooleanSupplier test){
        for(int i=0;i<limit;i+=3){
            if(world.getServer().computeOnServer(s->test.getAsBoolean()))return;
            client.waitTicks(3);
        }
        server(()->check(test.getAsBoolean(),why+" "+report()));
    }
    private void resident(){
        OathholdLaw.registerCityNow(level,0,169,0);
        book(0,41,582,2);
        var home=BlockPos.containing(pos(4,41,579));
        mira=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        mira.setUUID(new UUID(388,40));
        mira.configure(CARPENTER_MASON,4,41,579,home,4);
        mira.snapTo(home.getX()+.5,home.getY(),home.getZ()+.5,180,0);
        mira.finalizeSpawn(level,level.getCurrentDifficultyAt(home),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(mira) && mira.ordinary() && mira.neighbourName().startsWith("Mira"),report());
    }
    private void read(int page){
        until(392,"missed the desk",()->mira.day().market!=null && mira.day().market.readingAt(lectern()) &&
            mira.activity()==CityHours.Task.READ);
        server(()->{
            check(mira.position().distanceToSqr(Vec3.atBottomCenterOf(lectern().south()))<.04 &&
                mira.onGround() && mira.day().market.page()==null &&
                ((LecternBlockEntity)level.getBlockEntity(lectern())).getPage()==page,report());
            System.out.println("TOWER at the desk, page "+page+" "+report());
        });
        view("apprentice_"+page,2.2,42.62,584,0,41.99,582.92);
        until(185,"didn't finish reading",()->mira.day().market!=null && mira.day().market.page()!=null &&
            mira.getZ()<lectern().getZ()-2);
        view("aisle_"+page,3.17,42.62,578.53,1,42.08,578);
        server(()->check(mira.day().market!=null && !mira.day().market.atStop() &&
            mira.day().market.page()==(page==0?OpenPage.WEIGHT:OpenPage.CHARGE),report()));
        until(365,"no chair",()->mira.day().market!=null && mira.day().market.held()>=32);
        server(()->{
            var walk=mira.day().market;
            check(walk.atStop() && walk.page()==(page==0?OpenPage.WEIGHT:OpenPage.CHARGE) &&
                ((LecternBlockEntity)level.getBlockEntity(lectern())).getPage()==page,report());
        });
    }
    private void discuss(boolean again){
        var id=mira.getUUID();
        meet("Mira",again?"changed_page":"first_page",m->m.getUUID().equals(id),true);
        check(page().contains(again?"eyes shut":"Behind the Dial"),page());
        pick(0);
        check(page().contains(again?"clerk":"midnight"),page());
        picture(again?"clock_clerk":"clock_weight");
        pick(again?1:0);
        check(page().contains(again?"money":"footstep"),page());
        picture(again?"clock_girl":"clock_step");
        server(()->{
            String note=again?"a laugh at the dial":"eyes shut at the dial";
            var left=Life.history(mira).last(user().getUUID(),SHARED);
            var right=Life.history(user()).last(mira.getUUID(),SHARED);
            check(left!=null && right!=null && note.equals(left.subject()) && note.equals(right.subject()),report());
            System.out.println("TOWER shared "+note);
        });
        leave();
    }
    @Override protected void record(){
        place("clock_break",-22,543,29,593,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(9784);
        view("desk",4.1,42.62,575.5,4,42.08,579);
        loaded(4,40,579);
        server(this::resident);
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(265,"never left",()->mira.day().market!=null && mira.day().feet.index()>=4);
            server(()->{
                var walk=mira.day().market;
                var seat=walk.venue();
                check(seat.kind()==MarketHours.Stop.BENCH && seat.path().last()==19 && seat.place().seated() &&
                    seat.place().seat().equals(BlockPos.containing(pos(13,41,568))) &&
                    seat.place().stop().equals(BlockPos.containing(pos(12,41,568))),report());
                before=mira.day().fatigue();
                System.out.println("TOWER left "+report());
            });
            read(0);
            server(()->{
                var walk=mira.day().market;
                var seat=walk.venue().place();
                check(walk.atStop() && mira.onGround() && !mira.isPassenger() &&
                    LaneTrip.act(mira.walkAbout())==LaneTrip.Act.READ && mira.position().distanceToSqr(seat.here())<.11 &&
                    !StreetSeat.vacant(user(),seat.seat(),seat.toward()),report());
                System.out.println("TOWER found the seat "+report());
            });
            view("window",9.13,42.62,569.35,13,42.32,568);
            server(()->check(user().hasLineOfSight(mira),"screened by clock "+report()));
            discuss(false);
            until(808,"never returned",()->mira.day().market==null &&
                mira.position().distanceToSqr(Vec3.atBottomCenterOf(mira.workplace()))<.12);
            server(()->{
                check(mira.walkAbout()==0 && mira.day().fatigue()<before,report());
                System.out.println("TOWER at work "+report());
            });
            view("back",4.1,42.62,575.5,4,42.08,579);
        }finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    @Override protected void afterClose(TestWorldSave save){
        var id=mira.getUUID();
        try(var opened=save.open()){
            world=opened;
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(id)!=null,366);
            s.runOnServer(server->{
                level=server.overworld();
                mira=(OathholdCitizen)level.getEntity(id);
                var note=Life.history(mira).last(user().getUUID(),SHARED);
                check(note!=null && note.subject().equals("eyes shut at the dial") &&
                    mira.day().market==null,"forgot the first conversation "+report());
            });
            time(33742);
            view("turn_page",0,42.62,584,0,41.9,582);
            var eye=pos(0,42.62,584);
            client.waitFor(mc->mc.player.getEyePosition().distanceToSqr(eye)<.08,69);
            server(()->{
                check(user().getEyePosition().distanceToSqr(eye)<.08,"returned to a disconnected camera");
                user().setGameMode(GameType.SURVIVAL);
                user().getInventory().setSelectedSlot(8);
                check(user().getMainHandItem().isEmpty(),"reading with a full hand");
            });
            client.waitTicks(8);
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(lectern()).add(0,.86,.34),Direction.SOUTH,lectern(),false);
            client.runOnClient(mc->mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit));
            client.waitFor(mc->mc.player.containerMenu instanceof LecternMenu m && m.getPage()==0,87);
            client.runOnClient(mc->mc.gameMode.handleInventoryButtonClick(
                mc.player.containerMenu.containerId,LecternMenu.BUTTON_NEXT_PAGE));
            s.waitFor(server->user().containerMenu instanceof LecternMenu m && m.getPage()==1,87);
            picture("clock_open");
            client.runOnClient(mc->mc.player.closeContainer());
            server(()->user().setGameMode(GameType.SPECTATOR));
            view("desk_again",4.1,42.62,575.5,4,42.08,579);
            try{
                s.runCommand("gamerule advance_time true");
                read(1);
                discuss(true);
                until(808,"did not go back",()->mira.day().market==null && PostNews.atPost(mira));
                meet("Mira","clock_return",m->m.getUUID().equals(id),true);
                check(page().contains("girl's side"),page());
                System.out.println("TOWER remembers the clerk "+page());
                leave();
            }finally{s.runCommand("gamerule advance_time false");}
        }
    }
}
