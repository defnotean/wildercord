package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.MET;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** The visitor is already walking when a player takes the chair.
 * There is time to return to work and try a different one. */
public final class TakenSeatTest extends CrewWalkTest {
    private OathholdCitizen bram,tyne;
    private MarketWalk first;
    private MarketPath.Spot seat;
    private long left;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?47:7;}

    private OathholdCitizen resident(Archetype job,int x,int z,boolean regular){
        var post=BlockPos.containing(pos(x,1,z));
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        if(regular)m.setUUID(new UUID(388,119));
        m.configure(job,x,1,z,post,6);
        m.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(m),"missing "+post);
        return m;
    }
    private String report(){
        var d=bram.day();
        var w=d.market;
        return bram.position()+" "+d.goal()+" road "+d.road()+" step "+d.feet.index()+" at "+
            level.getOverworldClockTime()+" first "+seat+" visitor "+user().position()+
            " walk "+(w==null?"-":w.venue()+" back "+w.headingHome()+" held "+w.held());
    }
    private void until(int limit,String why,BooleanSupplier ready){
        for(int n=0;n<limit;n+=2){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(2);
        }
        server(()->check(ready.getAsBoolean(),why+" "+report()));
    }
    private void takeSeat(){
        first=bram.day().market;
        left=level.getGameTime();
        seat=first.venue().place();
        check(seat.seated() && first.venue().kind()==MarketHours.Stop.STAGE && seat.free(bram),report());
        var at=Vec3.atBottomCenterOf(seat.stop());
        user().setGameMode(GameType.SURVIVAL);
        user().getInventory().clearContent();
        user().teleportTo(level,at.x,at.y,at.z,Set.of(),seat.toward().getOpposite().toYRot(),41,false);
    }
    private void sit(){
        var hit=new BlockHitResult(seat.here(),seat.toward(),seat.seat(),false);
        check(UseBlockCallback.EVENT.invoker().interact(user(),level,InteractionHand.MAIN_HAND,hit)
            ==InteractionResult.SUCCESS && user().getVehicle() instanceof StreetSeat && !seat.free(bram),report());
        check(!first.completed() && !first.headingHome(),"player came too late "+report());
    }
    @Override protected void record(){
        place("taken_seat",-64,599,-19,650,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(3140);
        view("before",-45.7,2.63,617.6,-41,1.91,615);
        loaded(-41,0,615);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var part=Mummer.of(-1,5);
            tyne=resident(part.home().archetype(),part.home().lx(),part.home().lz(),false);
            bram=resident(Archetype.TOWNSFOLK,-41,615,true);
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(112,"no departure",()->bram.day().market!=null && bram.day().feet.index()>=2);
            server(this::takeSeat);
            until(41,"player landing",()->user().onGround());
            server(this::sit);
            until(218,"did not leave the seat alone",()->first.headingHome());
            server(()->{
                check(!first.completed() && first.held()==0 && user().getVehicle() instanceof StreetSeat &&
                    Life.history(bram).last(Life.identity(tyne),MET)==null,"false visit "+report());
                System.out.println("TAKEN SEAT stepped aside "+report());
            });
            until(248,"failed return",()->PostNews.atPost(bram) && bram.day().market==null);
            until(258,"never came back",()->bram.day().market!=null && bram.day().market!=first);
            until(291,"no second seat",()->bram.day().market!=null && bram.day().market.held()>=28);
            server(()->{
                var w=bram.day().market;
                var other=w.venue().place();
                check(user().getVehicle() instanceof StreetSeat && !seat.free(bram) &&
                    !other.seat().equals(seat.seat()) && other.seated() &&
                    bram.position().distanceToSqr(other.here())<.12 && bram.hasLineOfSight(tyne) &&
                    Life.history(bram).last(Life.identity(tyne),MET)!=null,"second visit "+report());
                System.out.println("TAKEN SEAT found room "+report());
            });
            picture("market_next_seat");
            until(805,"did not finish",()->bram.day().market==null && PostNews.atPost(bram));
            server(()->{
                check(level.getGameTime()-left<1210 && bram.walkAbout()==0,report());
                user().stopRiding();
                System.out.println("TAKEN SEAT returned "+(level.getGameTime()-left)+" "+report());
            });
            client.waitTicks(174);
            server(()->check(bram.day().market==null,"third trip "+report()));
        }finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    @Override protected void afterClose(TestWorldSave save){}
}
