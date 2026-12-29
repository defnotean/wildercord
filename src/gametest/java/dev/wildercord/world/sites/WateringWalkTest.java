package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import dev.wildercord.world.sites.oathhold.WateringYard;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.Blocks.*;

/** Sample all four approaches with their neighbouring wards and
 * horses in place. Camera transfers only between views. The last
 * yard also gets a survival visit with actual mounted movement. */
public final class WateringWalkTest extends CrewWalkTest {
    private record Stop(String name,int x,int z,Direction road,Block trade){
        int dx(){return road.getStepX();}
        int dz(){return road.getStepZ();}
        BlockPos at(int u,int v){
            return new BlockPos(x+u*dz()+v*dx(),170,z-u*dx()+v*dz());
        }
    }
    private static final Stop CLOCK=new Stop("oat",-178,923,Direction.SOUTH,SMOKER);
    private static final Stop LION=new Stop("shoe",-923,-82,Direction.WEST,ANVIL);
    private static final Stop ABBEY=new Stop("cloth",-62,-923,Direction.NORTH,LOOM);
    private static final Stop QUAY=new Stop("sail",923,898,Direction.EAST,CARTOGRAPHY_TABLE);
    @Override protected int distance(){return 7;}
    @Override protected int fieldOfView(){return 71;}
    @Override protected int delay(boolean first){return first?47:17;}

    private void photograph(Stop q,String key,double u,double y,double v,double a,double b,double c){
        view(key,q.x+u*q.dz()+v*q.dx(),y,q.z-u*q.dx()+v*q.dz(),
            q.x+a*q.dz()+c*q.dx(),b,q.z-a*q.dx()+c*q.dz());
    }

    private void inspect(Stop q){
        var start=q.at(0,20);
        var feet=new CityFootpath(level,169,q.x-32,q.z-32,q.x+32,q.z+32)
            .from(start.getX(),0,start.getZ());
        for(int v=-7;v<=21;v++)for(int u=-2;u<=2;u++){
            var at=q.at(u,v);
            feet.steps(at.getX(),0,at.getZ());
            for(int y=0;y<5;y++)check(level.getBlockState(at.above(y)).isAir(),"ride "+at+" above "+y);
        }
        for(int s:new int[]{-1,1})for(int v=0;v<=1;v++){
            var at=q.at(s*3,v);
            feet.near(at.getX(),0,at.getZ());
            var state=level.getBlockState(at);
            check(state.is(WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL)==3,"full trough "+at);
        }
        for(int s:new int[]{-1,1})check(WateringYard.intact(level,q.at(0,s*6).above(7)),"crest "+q+" "+s);
        check(level.getBlockState(q.at(-3,-3)).is(q.trade),"local trade");
        check(level.getBlockState(q.at(3,-3)).is(CRAFTING_TABLE),"repair stand");
        check(level.getBlockState(q.at(-3,3)).is(SPRUCE_FENCE),"tether");
        check(level.getBlockState(q.at(3,3)).is(SPRUCE_STAIRS),"seats");
        for(int u:new int[]{-3,3})for(int v:new int[]{-3,3}){
            var at=q.at(u,v);
            feet.near(at.getX(),0,at.getZ());
        }
        System.out.println("WATER "+q.name+" clear on five files for 29 blocks, four full troughs and "+q.trade);
    }

    private void visit(Stop q){
        street("watering_"+q.name,q.x-43,q.z-43,q.x+43,q.z+43,true);
        server(()->{
            inspect(q);
            // The street fixture starts 43 blocks south of the works.
            // At Clock Road that is outside the wall and its city chart.
            var p=q.at(0,19);
            user().teleportTo(level,p.getX()+.5,171,p.getZ()+.5,Set.of(),180,0,false);
        });
        loaded(q.x,6,q.z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null &&
            WateringYard.intact(mc.level,q.at(0,6).above(7)) &&
            WateringYard.intact(mc.level,q.at(0,-6).above(7)),90);
        photograph(q,"gate",.41,2.62,19.32,0,6.75,0);
        photograph(q,"badge",-.74,4.28,12.53,0,8.4,6.51);
        photograph(q,"return",.65,2.62,-13.14,0,7.41,-6.51);
        if(q==CLOCK)missingWindow(q);
        photograph(q,"street",-8.82,2.61,13.54,0,5.49,1.39);
        photograph(q,"through",.61,2.65,7.47,-.06,2.12,.12);
        photograph(q,"work",.41,2.52,-.08,-3.36,1.87,-3.54);
        photograph(q,"drain",.85,2.85,-1.62,3.17,1.84,.57);
        photograph(q,"roof",11.46,18.37,11.92,0,5.86,0);
        time(15970);
        photograph(q,"night",6.34,2.65,14.36,0,5.12,1.47);
        time(3589);
    }

    // Remove one pane in the disposable fixture. The other approach
    // must retain its badge. Restore the window before riding or saving.
    private void missingWindow(Stop q){
        var marker=q.at(0,-6).above(7);
        server(()->level.setBlock(marker,AIR.defaultBlockState(),2));
        try{
            client.waitFor(mc->mc.level.hasChunkAt(marker) && mc.level.getBlockState(marker).isAir() &&
                !WateringYard.intact(mc.level,marker) && WateringYard.intact(mc.level,q.at(0,6).above(7)),60);
            photograph(q,"unmarked",.65,2.62,-13.14,0,7.41,-6.51);
        }finally{
            server(()->level.setBlock(marker,STAINED_GLASS.white().defaultBlockState(),2));
        }
        client.waitFor(mc->WateringYard.intact(mc.level,marker),60);
    }

    private void shot(String label){
        client.takeScreenshot(TestScreenshotOptions.of("watering_"+label).disableCounterPrefix());
    }

    private void stand(int x,int z,float yaw,float pitch){
        var at=Vec3.atBottomCenterOf(CLOCK.at(x,z));
        var p=user();
        p.teleportTo(level,at.x,at.y,at.z,Set.of(),yaw,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }

    private void bucket(){
        var tub=CLOCK.at(3,0);
        var hit=new BlockHitResult(Vec3.atBottomCenterOf(tub).add(-.46,.91,0),Direction.UP,tub,false);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            user().getInventory().clearContent();
            user().getInventory().setSelectedSlot(0);
            user().setItemInHand(MAIN_HAND,new ItemStack(Items.BUCKET));
            stand(1,0,-90,28);
        });
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.BUCKET) && mc.player.onGround(),83);
        client.runOnClient(mc->mc.gameMode.useItemOn(mc.player,MAIN_HAND,hit));
        world.getServer().waitFor(s->user().getMainHandItem().is(Items.WATER_BUCKET)
            && level.getBlockState(tub).is(CAULDRON),52);
        client.waitTicks(9);
        shot("bucket");
        client.runOnClient(mc->mc.gameMode.useItemOn(mc.player,MAIN_HAND,hit));
        world.getServer().waitFor(s->user().getMainHandItem().is(Items.BUCKET)
            && level.getBlockState(tub).is(WATER_CAULDRON),52);
        server(()->check(level.getBlockState(tub).getValue(LayeredCauldronBlock.LEVEL)==3,"refill"));
    }

    private void rest(){
        var keys=client.getInput();
        server(()->{
            user().setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            stand(2,3,-90,47);
        });
        client.waitTicks(15);
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h &&
            h.getBlockPos().equals(CLOCK.at(3,3)),"bench in front"));
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,52);
        client.runOnClient(mc->{mc.player.setXRot(5);mc.player.setYRot(125);});
        client.waitTicks(12);
        shot("rest");
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(13);
        server(()->check(!user().isPassenger() && user().onGround() &&
            level.noCollision(user()),"stand clear of the rail"));
    }

    private void ride(){
        server(()->{
            // Set up at the existing gate without moving any of the
            // pedestrians off the road. From here only the rider steers.
            var box=new AABB(CLOCK.at(0,26)).inflate(6,3,5);
            var team=level.getEntitiesOfClass(Horse.class,box,h->h.hasCustomName() && h.isAlive());
            check(!team.isEmpty(),"remount in the stable");
            var h=team.getFirst();
            var p=user();
            stand(0,20,180,3);
            h.tameWithName(p);
            h.setItemSlot(EquipmentSlot.SADDLE,new ItemStack(Items.SADDLE));
            h.getNavigation().stop();
            h.snapTo(p.getX(),p.getY(),p.getZ(),180,0);
            check(p.startRiding(h,false,true),"mounted");
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof Horse,75);
        client.runOnClient(mc->{mc.player.setYRot(180);mc.player.setXRot(3);});
        client.waitTicks(9);
        var keys=client.getInput();
        try{
            keys.holdKey(o->o.keyUp);
            client.waitFor(mc->mc.player.getZ()<CLOCK.z+9,122);
            shot("crossing");
            client.waitFor(mc->mc.player.getZ()<CLOCK.z+3,75);
            shot("mounted");
            client.waitFor(mc->mc.player.getZ()<CLOCK.z-6,87);
        }finally{keys.releaseKey(o->o.keyUp);}
        client.waitTicks(8);
        server(()->{
            check(user().getVehicle() instanceof Horse h && h.getZ()<CLOCK.z-5 &&
                Math.abs(h.getX()-CLOCK.x-.5)<2.8,"through to the ward");
            System.out.println("WATER mounted "+user().getVehicle().getName().getString()+" at "+user().position());
            user().stopRiding();
        });
    }

    @Override protected void record(){
        time(3589);
        for(var q:new Stop[]{QUAY,ABBEY,LION,CLOCK})visit(q);
        bucket();
        rest();
        ride();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,240);
            client.waitTicks(35);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                inspect(CLOCK);
                check(level.getBlockState(CLOCK.at(0,6).above(5)).is(OCHRE_FROGLIGHT),"pediment after reload");
            });
        }
    }
}
