package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.CrewWalkTest;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Real furniture, real empty-hand use and normal dismount. The short
 * test moves the camera between districts. The long one stays seated. */
public class BenchViewTest extends CrewWalkTest {
    protected record Place(String name,int x,int z,Direction street) {
        BlockPos bench(){return new BlockPos(x,170,z);}
        Vec3 here(){return StreetSeat.Place.on(bench(),street);}
        Vec3 front(){return Vec3.atBottomCenterOf(bench().relative(street));}
    }
    protected static final Place MARKET=new Place("market",-42,622,Direction.SOUTH);
    protected static final Place GREEN=new Place("green",-25,-674,Direction.NORTH);
    protected static final Place LANE=new Place("lane",-607,77,Direction.WEST);
    protected static final Place BOOTHS=new Place("booths",141,39,Direction.WEST);
    private Place place;
    @Override protected int distance(){return 7;}
    @Override protected int fieldOfView(){return 71;}
    @Override protected int delay(boolean first){return first?40:16;}

    protected void frame(String label){
        client.takeScreenshot(TestScreenshotOptions.of("sitting_"+label).disableCounterPrefix());
    }

    protected void approach(Place b,int blocks){
        place=b;
        server(()->user().setGameMode(GameType.SPECTATOR));
        street(b.name,b.x-blocks,b.z-blocks,b.x+blocks,b.z+blocks,true);
        Vec3 at=b.front();
        server(()->{
            var p=user();
            var state=level.getBlockState(b.bench());
            check(StreetSeat.Place.facing(state)==b.street,"lost seat "+state+" at "+b.bench());
            var stand=at.add(b.street.getStepX()*.228,0,b.street.getStepZ()*.228);
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,stand.x,stand.y,stand.z,Set.of(),b.street.getOpposite().toYRot(),47,false);
        });
        loaded(b.x,1,b.z);
        world.getServer().waitFor(s->user().onGround(),73);
        client.waitTicks(20);
    }

    private InteractionResult trySeat(ServerPlayer player){
        var hit=new BlockHitResult(place.here(),Direction.UP,place.bench(),false);
        return UseBlockCallback.EVENT.invoker().interact(player,level,InteractionHand.MAIN_HAND,hit);
    }

    private void disputed(){
        var real=user();
        var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"SecondGuest");
        var guest=new ServerPlayer(level.getServer(),level,profile,real.clientInformation());
        var sink=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        guest.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),sink,guest,
            net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false));
        guest.setPos(place.front());
        guest.setOnGround(true);
        check(trySeat(guest)==InteractionResult.FAIL && !guest.isPassenger(),"accepted two occupants");
        check(level.getEntitiesOfClass(StreetSeat.class,new AABB(place.bench()).inflate(1)).size()==1,"duplicate");
    }

    protected void sit(boolean exercise){
        if(exercise)server(()->{
            var p=user();
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.BREAD));
            check(trySeat(p)==InteractionResult.PASS && !p.isPassenger(),"took held item");
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        });
        client.waitTicks(6);
        frame(place.name+"_chair");
        client.runOnClient(mc->{
            var hit=mc.hitResult;
            check(hit instanceof BlockHitResult b && b.getBlockPos().equals(place.bench()),
                "aim "+hit+" from "+mc.player.position()+" at "+place);
        });
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
        client.waitTicks(12);
        server(()->{
            ServerPlayer player=user();
            var mount=player.getVehicle();
            check(mount instanceof StreetSeat,"no seat "+player.position()+" "+player.onGround()+" "+place);
            double height=player.getEyeY()-place.bench().getY();
            System.out.println("SEAT "+place.name+" eye "+height+" player "+player.position()+
                " anchor "+mount.position()+" attach "+player.getVehicleAttachmentPoint(mount));
            check(mount.position().distanceTo(place.here())<.01 && Knock.peaceful(player),"anchor");
            check(height>1.13 && height<1.59,"sitting height "+height);
            if(exercise)disputed();
        });
        client.runOnClient(mc->{
            check(mc.player.getVehicle() instanceof StreetSeat,"missing passenger");
            mc.player.setYRot(place.street.toYRot());
            mc.player.setXRot(1.2F);
        });
        client.waitTicks(20);
        frame(place.name+"_street");
    }

    private void standUp(){
        try{client.getInput().holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(18);
        server(()->{
            var p=user();
            check(!p.isPassenger() && p.position().distanceTo(place.front())<1.23 && p.onGround(),
                "unsafe exit "+p.position()+" at "+place);
            check(level.getEntitiesOfClass(StreetSeat.class,new AABB(place.bench()).inflate(2)).isEmpty(),"stale seat");
            check(level.noCollision(p,p.getBoundingBox()),"exit inside wall");
        });
    }

    @Override protected void record(){
        time(3441);
        for(Place where:new Place[]{MARKET,GREEN,LANE,BOOTHS}){
            approach(where,43);
            sit(true);
            if(where==MARKET){
                try(var roll=new dev.wildercord.world.sites.StreetSoundRoll(client,true)){
                    if(roll.enabled())for(int i=1;i<=111;i++){
                        String key="bench_"+i;
                        client.waitTicks(1);
                        roll.throttle();
                        client.runOnClient(mc->roll.render(mc,key,Long.toString(mc.level.getGameTime())));
                    }
                }
            }
            var camera=client.computeOnClient(mc->mc.options.getCameraType());
            try{
                client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
                client.waitTicks(8);
                frame(where.name+"_visitor");
            }finally{client.runOnClient(mc->mc.options.setCameraType(camera));}
            if(where==BOOTHS)return;
            if(where==LANE){
                server(()->{
                    var p=user();
                    check(p.hurtServer(level,p.damageSources().generic(),1),"sheltered from damage");
                });
                client.waitTicks(18);
                server(()->check(!user().isPassenger(),"stayed seated after hit"));
            }else standUp();
            client.waitTicks(16);
        }
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,240);
            client.waitTicks(60);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                System.out.println("SEAT return "+p.position()+" seat "+place);
                check(!p.isPassenger() && p.position().distanceTo(place.front())<2.32,"unsafe return");
                check(level.noCollision(p,p.getBoundingBox()),"trapped on return");
                check(level.getEntitiesOfClass(StreetSeat.class,new AABB(place.bench()).inflate(2)).isEmpty(),"saved seat");
            });
        }
    }
}
