package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

/** The coaches share a clock with the client. The only player transfer
 * during a journey should be at boarding. Check intermediate positions,
 * a closed road, the last stop, early exit and an interrupted trip. */
public final class CopperLineTest extends CrewWalkTest {
    private static final BlockPos BASE=new BlockPos(0,169,0);
    private static final CoachRoad LINE=CoachRoad.ALL.getFirst();
    private static BlockPos stone(int n,int way){return BASE.offset(LINE.platform(n,way));}
    @Override protected int distance(){return 10;}
    @Override protected int fieldOfView(){return 65;}
    private void click(BlockPos tile){
        var player=user();
        var hit=new BlockHitResult(Vec3.atCenterOf(tile),Direction.UP,tile,false);
        var result=UseBlockCallback.EVENT.invoker().interact(player,level,InteractionHand.MAIN_HAND,hit);
        check(result==InteractionResult.SUCCESS,"platform "+tile+" "+result);
    }
    private void walkUp(int i,int way){
        var tile=stone(i,way);
        server(()->{
            check(level.getBlockState(tile).is(LODESTONE),"step at "+tile);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            p.teleportTo(level,tile.getX()+.5-way*2.31,170,tile.getZ()+.5,Set.of(),-90*way,30,false);
            check(level.noCollision(p),"space by the marker");
        });
        client.waitTicks(6);
    }
    private void call(int i,int way){
        server(()->{
            click(stone(i,way));
            check(RoadCoach.waiting(user()),"no ticket at "+i);
            System.out.println("COACH called at "+i+" way "+way+" due in "+LINE.waitTicks(level.getGameTime(),i,way));
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof RoadCoach,LINE.gap()+100);
        server(()->{
            check(!RoadCoach.waiting(user()),"duplicate ticket");
            check(user().getVehicle() instanceof RoadCoach c && c.code()>=0,"seat number");
            check(Math.abs(user().getX()-stone(i,way).getX())<5,"boarding");
        });
    }
    private void noCab(){
        client.waitFor(mc->!mc.player.isPassenger(),75);
        client.waitTicks(7);
        server(()->{
            check(!user().isPassenger() && !RoadCoach.waiting(user()),"still travelling");
            check(level.getEntitiesOfClass(RoadCoach.class,user().getBoundingBox().inflate(64)).isEmpty(),"seat left on the road");
        });
    }
    private void look(int i){
        var tile=stone(i,1);
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            angle(level.getGameTime(),tile.getX()+5.9,3.04,931.51,tile.getX()+1.38,2.49,937.32);
        });
        loaded(tile.getX(),0,938);
        world.getServer().waitFor(s->LINE.present(level.getGameTime(),i,1)>=0,LINE.gap()+37);
        picture("coach_house");
        // The two directions meet here. Follow the same team to
        // the next stop to see its profile without a passing cab.
        var next=stone(i+1,1);
        server(()->angle(level.getGameTime(),next.getX()+7.1,3.49,932.4,next.getX()+1.41,2.37,937.58));
        world.getServer().waitFor(s->LINE.present(level.getGameTime(),i+1,1)>=0,LINE.gap()+37);
        picture("coach_arrival");
        server(()->angle(level.getGameTime(),next.getX()+2.17,2.52,931.91,next.getX()+1.833,2.47,937.45));
        picture("coach_broadside");
    }
    private void travel(){
        walkUp(14,1);
        var tile=stone(14,1);
        server(()->{
            click(tile);
            check(RoadCoach.waiting(user()),"ticket");
            click(tile);
            check(!RoadCoach.waiting(user()),"ticket cancellation");
        });
        picture("coach_fare");
        call(14,1);
        var view=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
            client.waitFor(mc->mc.player.getX()>-188,120);
            picture("coach_forward");
            server(()->check(user().isPassenger() && user().getX()<-151,"first stretch "+user().position()));
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            client.waitFor(mc->mc.player.getX()>-155,130);
            picture("coach_team");
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            client.waitFor(mc->mc.player.getX()>-134,143);
            picture("coach_passenger");
            client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
            client.waitFor(mc->mc.player.getX()>-106,123);
            picture("coach_bell");
            server(()->check(user().isPassenger(),"ride through second station"));
        }finally{client.runOnClient(mc->mc.options.setCameraType(view));}
        client.waitFor(mc->!mc.player.isPassenger(),196);
        noCab();
        server(()->check(Math.abs(user().getX()+55.5)<1.47,"terminus "+user().position()));
        walkUp(17,1);
        server(()->{
            click(stone(17,1));
            check(!RoadCoach.waiting(user()),"wrong direction");
        });
    }
    @Override protected void record(){
        time(4833);
        street("copper",-288,896,-33,975);
        look(13);
        travel();
        time(13732);
        walkUp(17,-1);
        call(17,-1);
        client.waitFor(mc->mc.player.getX()<-73,141);
        picture("coach_night");
        client.getInput().holdKeyFor(o->o.keyShift,5);
        noCab();
        server(()->check(user().getX()<-70 && user().getX()>-101,"crouch to leave "+user().position()));
        var bar=new BlockPos(-122,170,933);
        server(()->{
            for(var q:BlockPos.betweenClosed(bar.north(),bar.south().above(2)))level.setBlockAndUpdate(q,STONE.defaultBlockState());
        });
        walkUp(16,-1);
        call(16,-1);
        client.waitFor(mc->!mc.player.isPassenger(),183);
        noCab();
        server(()->{
            check(user().getX()>-121 && user().getX()<-118 && level.noCollision(user()),"roadblock "+user().position());
            for(var q:BlockPos.betweenClosed(bar.north(),bar.south().above(2)))level.setBlockAndUpdate(q,AIR.defaultBlockState());
        });
        walkUp(15,-1);
        call(15,-1);
        server(()->check(user().isPassenger(),"save mounted"));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && !mc.player.isPassenger(),300);
            client.waitTicks(26);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(!p.isPassenger() && !RoadCoach.waiting(p),"old seat after reload");
                check(s.overworld().getEntitiesOfClass(RoadCoach.class,new AABB(stone(15,-1)).inflate(70)).isEmpty(),"abandoned carriage");
                check(p.getX()>-200 && p.getX()<-150 && p.getY()>169 && p.getY()<171,"road after reload "+p.position());
            });
        }
    }
}
