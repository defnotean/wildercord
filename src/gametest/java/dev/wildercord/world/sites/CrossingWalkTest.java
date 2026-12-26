package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCanvas;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdFortifications;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import static net.minecraft.world.level.block.Blocks.*;

/** Use the two pier bells in Survival. Keep the camera on the player
 * throughout each crossing so the movement, rendering and chunk loads
 * are all driven by the boat. Sail through each sea gate separately. */
public final class CrossingWalkTest extends FleetWalk {
    private ServerPlayer player(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private Boat boat;
    private OathholdCitizen pilot;
    private boolean arrived;

    private void coast(OathholdCanvas c){
        c.fill(965,-7,-224,984,-7,224,OathholdCanvas.STONE_BRICKS);
        c.fill(965,-6,-224,984,-1,224,OathholdCanvas.WATER);
        c.clear(965,0,-224,984,0,224);
        basin(c);
        OathholdFortifications.build(c);
    }

    private void checkPiers(){
        OathholdLaw.registerCityNow(level,0,169,0);
        for(int s:new int[]{-1,1}){
            check(at(893,3,186*s).is(BELL),"boarding bell");
            book(891,2,s*187,2);
            book(962,25,s*120,1);
            int mouth=s*120;
            var path=new CityFootpath(level,169,948,mouth-32,972,mouth+32).from(960,20,mouth+32);
            path.near(962,24,mouth);
            path.steps(960,20,mouth-32);
            for(int d:new int[]{-1,1}){
                for(int y=21;y<=24;y++)path.steps(960,y,mouth+d*(47-y));
                for(int y=25;y<=34;y++)path.steps(960-d*3,y,mouth+d*(y-10));
                path.steps(967,34,mouth+d*20);
            }
            for(int h=183;h<=209;h++)for(int i=2;i<=3;i++)check(at(894,i,s*h).isAir(),"pier at "+s*h);
            for(int z=-2;z<=2;z++)for(int x=942;x<=971;x++){
                int v=s*120+z;
                for(int y=-2;y<0;y++)check(at(x,y,v).is(WATER),"dry "+x+","+v);
                for(int y=0;y<4;y++)check(at(x,y,v).isAir(),"obstruction "+x+","+y+","+v);
            }
        }
    }

    private void gate(int s){
        view(s<0?"glass":"lantern",922,7,s*119,960,18,s*120);
        client.waitTicks(18);
        server(()->{
            boat=EntityTypes.SPRUCE_BOAT.create(level,EntitySpawnReason.EVENT);
            boat.setInitialPos(938.5,168.83,s*120+.5);
            check(level.addFreshEntity(boat),"launch");
        });
        for(int tick=0;tick<25;tick++){
            server(()->{if(boat.getX()<972)boat.setDeltaMovement(.53,boat.getDeltaMovement().y,0);});
            client.waitTicks(5);
        }
        server(()->{
            check(boat.getX()>969 && boat.isInWater(),"at gate "+boat.position());
            System.out.println("FERRY outer passage "+boat.position());
            boat.discard();
        });
    }

    private void board(int s){
        server(()->{
            var p=player();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,893.5,171,188*s+.5,Set.of(),s>0?180:0,6,false);
        });
        client.waitTicks(23);
        server(()->{
            var p=player();
            var b=BlockPos.containing(pos(893,3,s*186));
            var hit=new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(b),s>0?Direction.SOUTH:Direction.NORTH,b,false);
            var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
            check(p.getVehicle() instanceof Boat,"did not board "+result+" "+p.position());
            boat=(Boat)p.getVehicle();
            check(boat.getControllingPassenger() instanceof OathholdCitizen && boat.getPassengers().size()==2,"pilot");
            pilot=(OathholdCitizen)boat.getControllingPassenger();
            check(pilot.isTemporaryCrew(),"crew");
            arrived=false;
        });
    }

    private void privateBoat(){
        server(()->{
            var p=player();
            var ordinary=EntityTypes.SPRUCE_BOAT.create(level,EntitySpawnReason.EVENT);
            ordinary.setInitialPos(p.getX(),168.8,p.getZ());
            var crew=dev.wildercord.world.sites.oathhold.OathholdContent.CITIZEN.create(level,EntitySpawnReason.EVENT);
            crew.snapTo(ordinary.position(),0,0);
            check(level.addFreshEntity(ordinary) && level.addFreshEntity(crew),"private boat");
            check(crew.startRiding(ordinary,true,true) && p.startRiding(ordinary,true,true),"private crew");
            check(ordinary.getControllingPassenger()==p,"ordinary boat stole controls");
            p.stopRiding();
            crew.discard();
            ordinary.discard();
        });
    }

    private void ride(int side){
        board(side);
        int samples=0;
        for(int t=0;t<1250;t+=30){
            client.waitTicks(30);
            server(()->{
                if(player().getVehicle()!=boat){
                    var a=player().position();
                    check(a.distanceTo(pos(893,2,-side*184))<1.6,"disembark "+a+" from "+boat.position());
                    check(boat.isRemoved() && pilot.isRemoved(),"service left behind");
                    arrived=true;
                }else{
                    check(boat.getControllingPassenger()==pilot && boat.isInWater(),"underway "+boat.position());
                    if(Math.abs(boat.getZ())<14)check(Math.abs(boat.getX()-879.5)<1.3,"under bridge");
                    System.out.println("FERRY passing "+boat.position());
                }
            });
            if(arrived)break;
            boolean riding=client.computeOnClient(mc->mc.player.getVehicle() instanceof Boat b &&
                b.getControllingPassenger() instanceof OathholdCitizen c && c.atOars() && b.getPaddleState(0));
            if(riding)samples++;
            if(t==0 || t==120 || t==210 || t==300 || t==420){
                float angle=switch(t){case 0 -> -68;case 120,300 -> 44;case 420 -> -75;default -> 0;};
                client.runOnClient(mc->{
                    mc.player.setYRot((side==1?180:0)+angle);
                    mc.player.setXRot(7);
                });
            }
            if(riding && (t==60 || t==90 || t==150 || t==210 || t==270 || t==360 || t==450 || t==540)){
                client.takeScreenshot(TestScreenshotOptions.of("build_ferry_"+(side>0?"hol":"senn")+t).disableCounterPrefix());
            }
        }
        check(arrived && samples>=6,"crossing "+side+" samples "+samples);
        System.out.println("FERRY landed "+(-side)+" samples "+samples);
    }

    @Override protected void record(){
        place("ferry",791,-224,984,224,this::coast);
        server(this::checkPiers);
        view("north",880,12,-152,893,6,-191);
        loaded(893,3,-186);
        view("piers",900,6,-155,892,5,-190);
        gate(-1);
        gate(1);
        view("wings",901,12,-120,960,24,-120);
        view("arch",921,7,115,962,26,125);
        view("outside",1008,13,129,960,20,120);
        view("signal",939,36,119,960,37,103);
        view("desk",960,27,113,961,26,121);
        view("shelves",958,27,118,963,26,120);
        view("gallery",965,38,-146,956,38,-139);
        time(18000);
        view("afterdark",905,9,-120,962,26,-120);
        time(1800);
        view("south",901,10,163,893,6,194);
        view("bell",891,4,190,894,3,184);
        var camera=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            ride(1);
            time(16400);
            ride(-1);
            board(1);
            client.waitTicks(20);
            server(()->player().stopRiding());
            client.waitTicks(4);
            server(()->check(boat.isRemoved() && pilot.isRemoved(),"dismount"));
            privateBoat();
        }finally{
            client.runOnClient(mc->mc.options.setCameraType(camera));
        }
    }
}
