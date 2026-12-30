package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Bedside.State.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.TOWNSFOLK;

/** A visitor already occupies a real furnished room before the resident
 * sets off for home. Repeat with a missing bed and with the player as
 * the visitor. All edits are to an independent disposable fixture. */
public final class BedsideWalkTest extends CrewWalkTest {
    private Villager guest;
    private OathholdCitizen resident;
    private CivicRoads.Home home;
    private BlockPos head,foot,approach;
    private BlockState top,bottom;
    private int hunger;
    private long asleep,wake;
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?45:8;}
    private void prepare(){
        OathholdLaw.registerCityNow(level,0,169,0);
        home=CivicRoads.find(-353,1,666,TOWNSFOLK);
        check(home!=null && home.furnished() && home.sleep.last()==32,"room");
        var post=BlockPos.containing(pos(-353,1,666));
        head=home.bed(post);
        foot=head.relative(home.head.getOpposite());
        approach=CivicRoads.at(home.origin(post),home.sleep.end());
        top=level.getBlockState(head);bottom=level.getBlockState(foot);
        check(top.getBlock() instanceof BedBlock && !top.getValue(BedBlock.OCCUPIED),"unavailable bed "+top);
        guest=EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
        guest.setNoAi(true);guest.setPersistenceRequired();
        guest.snapTo(approach.getX()+.5,approach.getY(),approach.getZ()+.5,0,0);
        check(level.addFreshEntity(guest) && guest.startSleeping(head),"visitor could not sleep");
        resident=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        resident.setUUID(new UUID(6124,341));
        resident.configure(TOWNSFOLK,-353,1,666,post,4);
        resident.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        resident.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(resident.ordinary() && level.addFreshEntity(resident),"resident");
        System.out.println("BEDSIDE "+resident.neighbourName()+" "+post+" to "+head+" guest "+guest.getUUID());
    }
    private String report(){
        var d=resident.day();
        return resident.position()+" "+resident.activity()+" plan "+d.goal()+" route "+d.road()+
            " at "+d.feet.index()+" blocked "+d.pause()+" pillow "+level.getBlockState(head);
    }
    private void until(int limit,String label,BooleanSupplier ready){
        for(int i=0;i<limit;i+=4){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),label+" "+report()));
    }
    private boolean waiting(Bedside.State obstacle){
        var room=resident.day().bedside();
        return room!=null && room.settled() && room.state()==obstacle;
    }
    @Override protected void record(){
        place("bedside",-381,637,-319,690,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(19600);
        view("start",-353,2.62,669,-353,2.1,666);
        loaded(-353,0,666);
        server(this::prepare);
        until(185,"stayed at work",()->resident.day().road()==1 && resident.day().feet.index()>=5);
        server(()->check(guest.isSleeping() && resident.day().bedside()==null,"knew before arrival"));
        until(558,"failed to yield",()->waiting(TAKEN));
        view("visitor",-345.5,7.5,660.8,-347.56,6.87,659.93);
        server(()->{
            check(guest.isSleeping() && !resident.isSleeping() && level.getBlockState(head).getValue(BedBlock.OCCUPIED),
                "visitor displaced");
            check(resident.position().distanceToSqr(Vec3.atBottomCenterOf(approach))>.68,
                "did not leave room beside the visitor "+report());
            System.out.println("BEDSIDE yielded "+report());
        });
        var id=resident.getUUID();
        meet("resident","bedside_question",m->m.getUUID().equals(id),true);
        pick(0);
        var reason=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
        check(reason.contains("someone in my bed"),reason);
        picture("bedside_reply");
        leave();
        server(()->{
            check(guest.isSleeping(),"conversation woke the guest");
            guest.stopSleeping();guest.discard();
            level.setBlock(head,Blocks.AIR.defaultBlockState(),2);
            level.setBlock(foot,Blocks.AIR.defaultBlockState(),2);
        });
        until(190,"bed secretly replaced",()->waiting(MISSING));
        server(()->check(level.getBlockState(head).isAir() && level.getBlockState(foot).isAir()
            && !resident.isSleeping(),"invented a replacement"));
        view("empty",-345.38,7.48,660.85,-347.95,6.72,659.63);
        server(()->{
            level.setBlock(foot,bottom,2);level.setBlock(head,top,2);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,approach.getX()+.5,approach.getY(),approach.getZ()+.5,Set.of(),0,15,false);
            p.setDeltaMovement(Vec3.ZERO);
            check(p.startSleeping(head),"player could not borrow the restored bed");
            level.updateSleepingPlayerList();
        });
        client.waitFor(mc->mc.player.isSleeping(),51);
        until(65,"did not notice player",()->waiting(TAKEN));
        server(()->{
            check(user().isSleeping() && !resident.isSleeping(),"sleeping player displaced");
            user().stopSleepInBed(true,true);
            user().setGameMode(GameType.SPECTATOR);
        });
        view("waiting",-345.48,7.46,660.82,-347.75,6.75,659.68);
        until(281,"did not return to bed",resident::isSleeping);
        server(()->{
            check(resident.day().bedside()==null && resident.getSleepingPos().orElseThrow().equals(head)
                && level.getBlockState(head).getValue(BedBlock.OCCUPIED),"wrong bed "+report());
            System.out.println("BEDSIDE guest, missing, player, then resident "+report());
        });
        view("asleep",-345.57,7.26,660.9,-347.97,6.6,660);
        server(()->{
            asleep=level.getOverworldClockTime();
            var hours=resident.day().hours();
            wake=asleep+CityHours.DAY-hours.phase(asleep)+8;
            hunger=resident.day().hunger();
            check(hours.sleeping(asleep) && wake-asleep>1850,"short night "+asleep+" "+wake);
            System.out.println("BEDSIDE leaving "+asleep+" for "+wake+" fatigue "+resident.day().fatigue()+
                " hunger "+hunger+" "+report());
            user().teleportTo(level,0,190,0,Set.of(),0,0,false);
        });
        client.waitTicks(9);
    }
    @Override protected void afterClose(TestWorldSave save){
        var id=resident.getUUID();
        try(var reopened=save.open()){
            world=reopened;
            var s=world.getServer();
            s.runOnServer(server->{
                level=server.overworld();
                check(level.getEntity(id)==null && !level.hasChunkAt(head),"room already loaded");
                // Exercise the same elapsed ticks and calendar gap on
                // a detached fixture without idling a client overnight.
                ((ServerLevelData)level.getLevelData()).setGameTime(level.getGameTime()+wake-asleep);
            });
            time(Math.toIntExact(wake));
            server(()->{
                check(level.getEntity(id)==null && level.getOverworldClockTime()==wake,"woke before return");
                user().setGameMode(GameType.SPECTATOR);
                user().teleportTo(level,-345,175,661.4,Set.of(),125,10,false);
            });
            s.waitFor(server->level.getEntity(id)!=null,370);
            server(()->resident=(OathholdCitizen)level.getEntity(id));
            until(146,"still in bed",()->!resident.isSleeping() && resident.day().goal()==CityHours.Task.DRESS);
            loaded(head.getX(),head.getY()-169,head.getZ());
            server(()->{
                var day=resident.day();
                check(day.home()==home && day.fatigue()<=2 && day.hunger()>=hunger+11,
                    "overnight needs "+day.fatigue()+" "+day.hunger()+" "+report());
                check(!level.getBlockState(head).getValue(BedBlock.OCCUPIED) &&
                    resident.position().distanceToSqr(Vec3.atCenterOf(head))<16,"wrong room "+report());
                System.out.println("BEDSIDE morning "+level.getOverworldClockTime()+" fatigue "+day.fatigue()+
                    " hunger "+day.hunger()+" "+report());
            });
            view("new_morning",-345.57,7.54,660.9,-347.97,7.06,660);
        }
    }
}
