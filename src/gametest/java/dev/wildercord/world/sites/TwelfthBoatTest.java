package dev.wildercord.world.sites;

import com.mojang.authlib.GameProfile;
import dev.wildercord.world.sites.oathhold.*;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

/** Flight course isolated from the full Survival playthrough in
 * WingLessonTest. Each flight gets a fresh driver, never an edited
 * cooldown. The last one follows the actual quay for the flight reel. */
public final class TwelfthBoatTest extends CrewWalkTest {
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    @Override protected int fieldOfView(){return 61;}
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?45:12;}
    private ServerPlayer pilot,guest;
    private RescueWing gull;
    private Wolf dog;

    @SuppressWarnings("unchecked")
    static void equip(ServerPlayer person){
        try{
            var key=Class.forName(Tailwind.class.getName()+"$Data").getDeclaredField("BOAT");
            key.setAccessible(true);
            var parts=Tailwind.EMPTY;
            for(int site:new int[]{43,30,106,126})parts=parts.add(GuildSquare.get(site));
            person.setAttached((AttachmentType<Tailwind>)key.get(null),new Tailwind(parts.parts(),parts.parts()));
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private ServerPlayer friend(String name,double x,double y,double z,float yaw){
        // Fabric's FakePlayer always rejects startRiding. Exercise vanilla's
        // complete mount and dismount paths with a silent second client.
        var profile=new GameProfile(UUID.randomUUID(),name);
        var a=new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());
        a.connection=new ServerGamePacketListenerImpl(level.getServer(),new Connection(PacketFlow.SERVERBOUND),
            a,CommonListenerCookie.createInitial(profile,false)){
            @Override public void send(Packet<?> packet,ChannelFutureListener callback){}
        };
        a.snapTo(x,y,z,yaw,0);
        a.setNoGravity(true);
        user().connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(a)));
        level.addNewPlayer(a);
        return a;
    }
    private Wolf pup(ServerPlayer owner,boolean stay){
        var wolf=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
        wolf.tame(owner);
        wolf.setHealth(wolf.getMaxHealth());
        wolf.setOrderedToSit(stay);
        wolf.setNoAi(true);
        wolf.snapTo(owner.getX()+1,owner.getY()+.85,owner.getZ()-.643,0,0);
        wolf.setDeltaMovement(0,-.234,0);
        wolf.fallDistance=1.75;
        check(level.addFreshEntity(wolf),"pet");
        return wolf;
    }
    private InteractionResult feather(ServerPlayer p){
        return UseItemCallback.EVENT.invoker().interact(p,level,HAND);
    }
    private void open(ServerPlayer p){
        pilot=p;
        p.setItemInHand(HAND,new ItemStack(Items.FEATHER));
        p.fallDistance=1;
        check(feather(p)==InteractionResult.PASS,"before the stories");
        equip(p);
        p.fallDistance=0;
        check(feather(p)==InteractionResult.PASS,"no endless flight");
        p.fallDistance=1;
        var above=p.blockPosition().above(2);
        check(level.getBlockState(above).isAir(),"sky above");
        level.setBlock(above,STONE.defaultBlockState(),2);
        check(feather(p)==InteractionResult.FAIL && RescueWing.rest(p)==0,"no headroom");
        level.setBlock(above,AIR.defaultBlockState(),2);
        var launch=feather(p);
        check(launch==InteractionResult.SUCCESS && p.getVehicle() instanceof RescueWing,
            launch+" boat at "+p.position()+" passenger "+p.getVehicle());
        gull=(RescueWing)p.getVehicle();
        check(gull.driver()==p.getId() && p.fallDistance==0 && RescueWing.rest(p)>0,"pilot and wait");
        check(feather(p)==InteractionResult.PASS,"no duplicate while riding");
    }
    private void pool(){
        place("lake",-44,71,44,176,c->{
            c.fill(-42,0,74,42,0,174,PRISMARINE_BRICKS.defaultBlockState());
            c.fill(-41,1,75,41,3,173,OathholdCanvas.WATER);
            for(int side:new int[]{-1,1}){
                c.fill(side*2,2,112,side*2,45,128,OathholdCanvas.STONE_BRICKS);
                c.fill(side*2,45,112,side*2,45,128,SEA_LANTERN.defaultBlockState());
            }
            c.fill(-41,1,77,41,45,77,PRISMARINE_BRICKS.defaultBlockState());
            c.fill(13,4,82,32,4,160,SPRUCE_PLANKS.defaultBlockState());
            c.fill(37,12,82,37,12,160,PRISMARINE_BRICKS.defaultBlockState());
        });
        time(3130);
        view("lake",6,24,146,0,15,118);
        loaded(0,0,148);
    }
    // The Survival route earns the basket at all twelve counters in
    // FishAuctionTest. This second player exercises the food path.
    @SuppressWarnings("unchecked")
    private static void packed(ServerPlayer pilot){
        try{
            var key=Class.forName(LastBasket.class.getName()+"$Data").getDeclaredField("TABLE");
            key.setAccessible(true);
            long ink=0;
            for(int i=0;i<12;i++)ink|=11L<<(5*i);
            pilot.setAttached((AttachmentType<LastBasket>)key.get(null),new LastBasket(ink,0));
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private void passengers(){
        server(()->{
            guest=friend("Harriet",3.127,210,147.93,97);
            var captain=friend("Keel",.5,210,148.5,180);
            var off=pup(captain,true);
            var other=pup(guest,false);
            packed(captain);
            guest.getFoodData().setFoodLevel(10);
            open(captain);
            check(LastBasket.read(guest).count()==0 && (gull.colour()>>>17)==1,"only the pilot earned the basket");
            check(!off.isPassenger() && !other.isPassenger() && gull.getPassengers().size()==1,"leave other pets alone");
            off.discard();
            other.discard();
            guest.setItemInHand(HAND,new ItemStack(Items.PAPER));
            check(gull.interact(guest,HAND,Vec3.ZERO)==InteractionResult.PASS,"empty hand required");
            guest.setItemInHand(HAND,ItemStack.EMPTY);
            check(gull.interact(guest,HAND,Vec3.ZERO)==InteractionResult.SUCCESS && guest.getVehicle()==gull,"second seat");
        });
        client.waitFor(mc->mc.level.getEntity(gull.getId()) instanceof RescueWing boat && boat.spread()>.96,64);
        view("two",5.84,44.17,130.9,.5,39.7,137);
        world.getServer().waitFor(s->gull.getZ()<123,74);
        server(()->{
            check(gull.spread()<.1F && !gull.ashore(),"tucked in the arch "+gull.position()+" "+gull.spread());
            check(guest.position().distanceTo(pilot.position())>.79,"separate seats");
            check(guest.getFoodData().getFoodLevel()==16,"one supper for the passenger "+guest.getFoodData().getFoodLevel());
        });
        world.getServer().waitFor(s->gull.getZ()<95 || gull.ashore() || gull.isRemoved(),153);
        server(()->{
            check(gull.getZ()<95 && gull.spread()>.94 && !gull.ashore() && !gull.isRemoved(),
                "wings out after passage "+gull.position()+" "+gull.spread());
            System.out.println("TWELFTH BOAT under bridge "+gull.position());
            check(guest.getFoodData().getFoodLevel()==16,"the basket was used only once");
            guest.stopRiding();
            check(guest.hasEffect(MobEffects.SLOW_FALLING) &&
                guest.getEffect(MobEffects.SLOW_FALLING).getDuration()>490,"second seat protection from height");
            guest.discard();
        });
        client.waitTicks(46);
        server(()->{
            check(gull.getZ()>=79.8 && gull.getZ()<82,"solid wall "+gull.position());
            check(level.noCollision(pilot,pilot.getBoundingBox()),"pilot clear");
            pilot.stopRiding();
            check(pilot.hasEffect(MobEffects.SLOW_FALLING),"pilot safe");
            pilot.fallDistance=1;
            check(feather(pilot)==InteractionResult.FAIL,"wings need to dry");
            pilot.discard();
        });
        client.waitTicks(4);
        server(()->check(gull.isRemoved(),"no abandoned vehicle"));
    }
    private void landing(boolean wet){
        var x=wet?-17.5:20.5;
        server(()->{
            var p=friend(wet?"Harbour":"Haven",x,184,147.5,180);
            p.setXRot(49);
            open(p);
        });
        world.getServer().waitFor(s->gull.ashore() || gull.isRemoved(),119);
        server(()->{
            double y=wet?173:174;
            check(gull.ashore() && Math.abs(gull.getY()-y)<.571 && pilot.getVehicle()==gull,
                "beach "+wet+" "+gull.position());
            System.out.println("TWELFTH BOAT "+(wet?"water":"pier")+" at "+gull.position());
        });
        client.waitTicks(24);
        double z=world.getServer().computeOnServer(s->gull.getZ());
        view(wet?"harbour":"pier",x+4.66,8.72,z-5,x,5.9,z);
        world.getServer().waitFor(s->gull.isRemoved(),57);
        server(()->{
            check(!pilot.isPassenger() && pilot.getHealth()==pilot.getMaxHealth(),"arrival");
            check(!pilot.hasEffect(MobEffects.SLOW_FALLING),"ordinary landing under "+pilot.position());
            pilot.discard();
        });
    }
    private void ledge(){
        // The starboard side of the hull sits on a narrow ledge.
        // The passenger's feet are directly above a nine block fall.
        server(()->open(friend("Leeward",36.53,184,147.5,180)));
        world.getServer().waitFor(s->gull.ashore() || gull.isRemoved(),90);
        server(()->{
            check(gull.ashore() && Math.abs(gull.getY()-182)<.36,"ledge "+gull.position());
            pilot.stopRiding();
            check(pilot.hasEffect(MobEffects.SLOW_FALLING),"seat over a drop");
            pilot.discard();
        });
        client.waitTicks(4);
    }
    private void crossing(){
        street("crew",509,-380,762,-148,true);
        server(()->{
            check(level.getBlockState(new BlockPos(630,168,-325)).is(WATER),"canal under the flight");
            check(level.getBlockState(new BlockPos(707,168,-178)).is(WATER),"harbour under the flight");
        });
        time(8641);
        view("gate",609,39,-265,635,11,-238);
        loaded(634,10,-244);
        server(()->{
            var p=friend("Cress",610.5,223,-266.5,-90);
            dog=pup(p,false);
            open(p);
            check(dog.getVehicle()==gull,"falling pet caught");
            p.setXRot(8);
        });
        client.waitFor(mc->mc.level.getEntity(gull.getId()) instanceof RescueWing,48);
        var last=new Vec3[1];
        roll("skiff",146,(i,t)->{
            if(last[0]!=null){
                double step=last[0].distanceTo(gull.position());
                check(step<1 && step>.05,"exactly one step "+step+" at frame "+i);
            }
            last[0]=gull.position();
            check(pilot.getVehicle()==gull && dog.getVehicle()==gull && !gull.isRemoved(),"flying together "+i+" "+gull.position()+" "+gull.ashore());
            if(i==44)pilot.setYRot(-23);
            if(i==70)pilot.setXRot(-16);
            if(i==91)pilot.setXRot(27);
            if(i==109)pilot.setYRot(-87);
            if(i==126)pilot.setXRot(-18);
            double a=.461+i*.018;
            double orbit=6.32+1.08*Math.cos(i*.047);
            double x=gull.getX(),y=gull.getY()-169,z=gull.getZ();
            angle(t,x+Math.cos(a)*orbit,y+5.78+1.019*Math.sin(i*.057),z+Math.sin(a)*orbit,
                x+.011,y+.94,z);
        });
        server(()->{
            check(!gull.ashore() && gull.getX()>648 && gull.getZ()>-245,"banked turn "+gull.position());
            pilot.stopRiding();
            pilot.discard();
        });
        client.waitTicks(5);
        server(()->{
            check(gull.isRemoved() && dog.isAlive() && !dog.isPassenger() && dog.hasEffect(MobEffects.SLOW_FALLING),
                "pet released safely");
            dog.discard();
            System.out.println("TWELFTH BOAT travelling pair, bridge, wall, landing, pet pickup and dismount");
        });
    }
    private UUID rescued;
    private void saveAloft(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,654.5,244,-250.5,Set.of(),90,4,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.setOnGround(false);
            var pet=pup(p,false);
            // The other stationary fixtures have NoAI, which also stops
            // a server-controlled animal from travelling after the save.
            pet.setNoAi(false);
            rescued=pet.getUUID();
            open(p);
            check(pet.getVehicle()==gull,"companion boarded for save");
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof RescueWing b && b.spread()>.78,60);
        server(()->check(level.getEntity(rescued).getVehicle()==user().getVehicle() && user().getVehicle()==gull,
            "both still aboard before closing"));
    }
    @Override protected void afterClose(TestWorldSave save){
        // Reload this flight. CrewWalkTest's own scene saves a busy
        // dining room, which is outside the quay and pool fixtures.
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,380);
            client.waitTicks(48);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var pet=level.getEntity(rescued);
                check(pet instanceof Wolf a && a.isAlive() && a.isOwnedBy(user()) && !a.isPassenger(),
                    "missing pet on reload "+rescued+" "+pet);
                check(!user().isPassenger() && user().isAlive() && RescueWing.rest(user())>0,
                    "wings fold on relog");
                check(user().hasEffect(MobEffects.SLOW_FALLING) || user().onGround(),"rider after re-opening "+user().position());
                check(((Wolf)pet).hasEffect(MobEffects.SLOW_FALLING) || pet.onGround(),"pet after re-opening "+pet.position());
                check(level.getEntitiesOfClass(RescueWing.class,user().getBoundingBox().inflate(100)).isEmpty(),"abandoned hull");
                System.out.println("TWELFTH BOAT safely reopened in mid-air with "+pet.getUUID());
            });
            boolean[] down=new boolean[2];
            again.getServer().waitFor(server->{
                var pet=level.getEntity(rescued);
                check(pet instanceof Wolf w && w.isAlive() && user().isAlive(),"both survived descent");
                down[0]|=pet.onGround() || pet.isInWater();
                down[1]|=user().onGround() || user().isInWater();
                if(level.getGameTime()%60==0)System.out.println("TWELFTH BOAT descent "+
                    user().position()+" and "+pet.position()+" grounded "+down[1]+"/"+down[0]);
                return down[0] && down[1];
            },531);
            again.getServer().runOnServer(server->{
                var pet=(Wolf)level.getEntity(rescued);
                check(pet!=null && pet.isAlive() && pet.getHealth()==pet.getMaxHealth(),"pet landed safely");
                check(user().isAlive() && user().getHealth()==user().getMaxHealth(),"visitor landed safely");
                System.out.println("TWELFTH BOAT both down at "+user().position()+" and "+pet.position());
            });
        }
    }
    @Override protected void record(){
        pool();
        passengers();
        landing(false);
        landing(true);
        ledge();
        crossing();
        saveAloft();
    }
}
