package dev.wildercord.folk;

import dev.wildercord.wildlife.MountContent;
import dev.wildercord.wildlife.RidgebackStag;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.LEAD_BACK;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** The mount starts saddled. The player rides and walks using the
 * client movement keys. There is no saved trail fixture, forced
 * movement of either participant along the route or manual AI tick. */
public final class LeadBackTest extends BuildingGallery {
    private ServerPlayer rider;
    private RidgebackStag stag;
    private UUID id;
    private Bridleway learned;
    private int target;
    private Vec3 start,turn,stop;
    private boolean cameBack;
    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 82;}
    private UUID choose(){
        for(int i=1;i<=24000;i++){
            var key=new UUID(501996,i);
            var mood=FamiliarGround.first(key,level.getGameTime());
            if(mood.energy()>67 && mood.food()>56 && mood.water()>52 && Temperament.innate(key,COURAGE)>60
                    && Temperament.innate(key,CAUTION)<38 && Temperament.innate(key,INTELLIGENCE)>52
                    && Temperament.innate(key,INDEPENDENCE)<63)return key;
        }
        throw new AssertionError("no candidate");
    }
    private void ready(){
        rider=level.getServer().getPlayerList().getPlayers().getFirst();
        for(int x=-6;x<=42;x++)for(int z=-5;z<=42;z++){
            var base=new BlockPos(x,168,z);
            boolean edge=x==-6 || z==-5 || x==42 || z==42;
            level.setBlock(base,(x%8==0 || z%8==0?Blocks.SMOOTH_STONE:Blocks.PACKED_MUD).defaultBlockState(),2);
            for(int h=1;h<=5;h++)level.setBlock(base.above(h),
                    (edge && h==1?Blocks.OAK_FENCE:Blocks.AIR).defaultBlockState(),2);
        }
        rider.setGameMode(GameType.SURVIVAL);
        rider.getInventory().clearContent();
        rider.teleportTo(level,1.5,169,.5,Set.of(),0,8,false);
        rider.setDeltaMovement(Vec3.ZERO);
        rider.resetFallDistance();
        stag=MountContent.RIDGEBACK_STAG.create(level,EntitySpawnReason.COMMAND);
        id=choose();
        stag.setUUID(id);
        stag.snapTo(1.5,169,2.5,0,0);
        stag.setOnGround(true);
        stag.setTamed(true);stag.setOwner(rider);
        stag.setItemSlot(EquipmentSlot.SADDLE,new ItemStack(Items.SADDLE));
        check(level.addFreshEntity(stag),"spawn");
        target=stag.getId();
        check(Everyday.trail(stag)==null,"no initial track");
        check(rider.startRiding(stag),"mount");
        check(stag.getControllingPassenger()==rider,"actual controller");
        start=stag.position();
    }
    private String state(){
        return " rider "+rider.position()+" stag "+stag.position()+" ground "+stag.onGround()+
            " seat "+rider.isPassenger()+" activity "+AnimalDay.doing(stag)+" memory "+
            Life.history(stag).last(rider.getUUID(),TRAINED)+" track "+Everyday.trail(stag);
    }
    private void until(BooleanSupplier condition,int ticks,String why){
        for(int e=0;e<ticks;e+=2){
            if(world.getServer().computeOnServer(s->condition.getAsBoolean()))return;
            client.waitTicks(2);
        }
        throw new AssertionError(why+world.getServer().computeOnServer(s->state()));
    }
    private void face(){
        client.runOnClient(mc->{
            var pet=mc.level.getEntity(target);
            if(pet==null)throw new AssertionError("missing stag");
            var d=pet.getEyePosition().add(0,-.43,0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
    }
    private void photo(String name){
        face();
        client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("lead_back_"+name).disableCounterPrefix());
    }
    private void ride(){
        var keys=client.getInput();
        client.runOnClient(mc->{mc.player.setYRot(0);mc.player.setXRot(8);});
        keys.holdKey(o->o.keyUp);
        try{
            until(()->stag.getZ()>=16,118,"riding south");
            server(()->turn=stag.position());
            client.runOnClient(mc->{mc.player.setYRot(-90);mc.player.setXRot(8);});
            until(()->stag.getX()>=16,118,"riding east");
        }finally{keys.releaseKey(o->o.keyUp);}
        client.waitTicks(15);
        server(()->{
            check(rider.getVehicle()==stag && Everyday.trail(stag)==null,"playing a ride once");
            stop=stag.position();
            System.out.println("TRACK turn "+turn+" stop "+stop+" start "+start);
        });
        keys.holdKey(o->o.keyShift);
        try{until(()->!rider.isPassenger(),42,"dismount");}
        finally{keys.releaseKey(o->o.keyShift);}
        until(()->Everyday.trail(stag)!=null,22,"recorded");
        server(()->{
            var route=Everyday.trail(stag);
            check(route.lessons()==0 && route.direction(rider.getUUID(),level.dimension(),stag.position())==-1,
                    "homeward at dismount");
            double closest=Double.MAX_VALUE;
            for(int i=0;i<route.size();i++)
                closest=Math.min(closest,Vec3.atBottomCenterOf(route.at(i)).distanceTo(turn));
            check(closest<=6.5,"missed the bend "+state());
            rider.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            rider.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.COMPASS));
            System.out.println("TRACK observed"+state());
        });
    }
    private void invite(){
        var keys=client.getInput();
        client.waitTicks(3);
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(4);face();client.waitTicks(2);face();client.waitTicks(2);
            keys.pressKey(o->o.keyUse);
            client.waitTicks(3);
        }finally{keys.releaseKey(o->o.keyUse);keys.releaseKey(o->o.keyShift);}
        until(()->AnimalDay.doing(stag)==LEAD_BACK,92,"show the way");
        until(()->stag.distanceToSqr(rider)>16,93,"taking the lead");
        photo("wait");
        server(()->check(Life.history(stag).last(rider.getUUID(),TRAINED)==null && !rider.isPassenger(),
                "no instant lesson or passenger control"));
    }
    private void follow(){
        var keys=client.getInput();
        boolean walking=false,bent=false;
        try{
            for(int i=0;i<290;i++){
                double d=world.getServer().computeOnServer(s->{
                    var last=Life.history(stag).last(rider.getUUID(),TRAINED);
                    if(last!=null)return -1.0;
                    check(AnimalDay.doing(stag)==LEAD_BACK,"abandoned"+state());
                    if(stag.distanceToSqr(turn)<36)cameBack=true;
                    return stag.distanceToSqr(rider);
                });
                if(d<0)break;
                face();
                if(d>4.8 && !walking){keys.holdKey(o->o.keyUp);walking=true;}
                else if(d<3.5 && walking){keys.releaseKey(o->o.keyUp);walking=false;}
                if(!bent && world.getServer().computeOnServer(s->cameBack)){
                    bent=true;
                    photo("bend");
                }else client.waitTicks(2);
            }
        }finally{keys.releaseKey(o->o.keyUp);}
        server(()->{
            learned=Everyday.trail(stag);
            check(cameBack && learned.lessons()==1 && learned.direction(rider.getUUID(),level.dimension(),stag.position())==1,
                    "walked the bend to the first stop"+state());
            var own=Life.history(rider).last(id,TRAINED);
            var theirs=Life.history(stag).last(rider.getUUID(),TRAINED);
            check(own!=null && theirs!=null && own.when()==theirs.when() && own.subject().equals("led_the_way"),
                    "both remember the same walk");
            check(!rider.isPassenger() && rider.getInventory().countItem(Items.FEATHER)==1 &&
                    rider.getOffhandItem().is(Items.COMPASS),"both hands free to stop the walk at any time");
            System.out.println("TRACK return"+state());
        });
        photo("home");
    }
    @Override protected void record(){
        square("bridleway",8);
        server(this::ready);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(24);
        ride();invite();follow();
    }
    @Override protected void afterClose(TestWorldSave saved){
        try(var fresh=saved.open()){
            fresh.getServer().waitFor(s->s.overworld().getEntity(id)!=null,540);
            fresh.getServer().runOnServer(s->{
                var pet=(RidgebackStag)s.overworld().getEntity(id);
                var visitor=s.getPlayerList().getPlayers().getFirst();
                check(learned.equals(Everyday.trail(pet)) && AnimalDay.doing(pet)!=LEAD_BACK,
                        "route survives and the movement ends");
                pet.setTamed(false);
                check(Everyday.trail(pet)==null && RideHome.start(pet,visitor)==null,"release clears private directions");
                pet.setTamed(true);
                pet.setOwner(visitor);
                check(Everyday.trail(pet)==null && Life.history(pet).last(visitor.getUUID(),TRAINED)!=null,
                        "retaming retains memories without the permission");
                System.out.println("TRACK saved, reopened and released");
            });
        }
    }
}
