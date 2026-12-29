package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.oathhold.LostMail.Loft;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LostMail.*;
import static net.minecraft.world.level.block.Blocks.*;

import static java.lang.Math.*;

public final class PigeonWalkTest extends FleetWalk {
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    @Override protected int delay(boolean first){return first?80:28;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 54;}
    private long previous;
    private long next(){
        var s=world.getServer();
        s.runOnServer(server->{
            previous=level.getGameTime();
            check(server.tickRateManager().stepGameIfPaused(1),"step");
        });
        s.waitFor(server->level.getGameTime()>previous,15);
        client.waitTicks(1);
        client.waitFor(mc->!mc.level.tickRateManager().runsNormally()
            && !mc.level.tickRateManager().isSteppingForward(),16);
        long stamp=s.computeOnServer(server->level.getGameTime());
        check(stamp==previous+1,"skipped tick");
        return stamp;
    }



    private Vec3 body(Loft h,double t){
        var a=PostFlight.at(t);
        return pos(h.boxX()+a.out()*h.turn(),h.boxY()+.912+a.height(),h.boxZ()-h.turn()*a.along());
    }

    private void clearance(Loft h){
        for(int j=0;j<=198;j++){
            var mid=body(h,j*.5);
            var box=new net.minecraft.world.phys.AABB(mid,mid).inflate(.186,.193,.186);
            check(level.noCollision(box),h.sign()+" blocked at "+j*.5+" "+mid+" "+level.getBlockState(BlockPos.containing(mid)));
        }
    }

    private void post(Loft h){
        var p=reader();
        var at=new BlockPos(h.boxX(),169+h.boxY(),h.boxZ());
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,at.getX()+.5,at.getY()-1,at.getZ()+.5-h.turn(),Set.of(),0,0,false);
        p.getInventory().setSelectedSlot(8);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),h.turn()<0?Direction.SOUTH:Direction.NORTH,at,false);
        var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
        check(result==InteractionResult.SUCCESS,h.sign());
        p.setGameMode(GameType.SPECTATOR);
    }

    private void camera(Loft h,int t,int ward){
        int s=h.turn();
        Vec3 aim=body(h,t);
        double wide=Math.clamp((t+6)/14.,0,1)-Math.clamp((t-86)/14.,0,1);
        Vec3 eye;
        if(t<=10||t>=85){
            double u=ward==1?.74:ward==2?.97:1.19;
            eye=pos(h.boxX()-s*(u+.45*wide),h.boxY()+1.18+.87*wide,h.boxZ()-s*(1.02-.98*wide));
            aim=aim.add(0,.025,0);
        }else{
            double bank=sin(PI*(t-10)/75.);
            double cross=ward==0||ward==2?1:-1;
            double distance=1.36+bank*1.91;
            double ahead=ward>1?.75:-.73;
            // Keep the lens in the lane, five blocks past the outer eave.
            eye=pos(h.boxX()+s*(9.46+bank*1.08),aim.y()-169+ahead+2.46*bank,
                h.boxZ()-s*(PostFlight.at(t).along()+cross*distance));
        }
        Vec3 look=aim.subtract(eye);
        var p=reader();
        float yaw=(float)toDegrees(atan2(-look.x,look.z));
        float pitch=(float)-toDegrees(atan2(look.y,look.horizontalDistance()));
        p.teleportTo(level,eye.x,eye.y-p.getEyeHeight(),eye.z,Set.of(),yaw,pitch,false);
    }

    private void fly(int i){
        var h=OFFICES.get(i);
        int x=h.x(),z=h.z(),s=h.turn(),ward=i/4;
        place("wing"+ward,x-42,z-43,x+42,z+43,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            clearance(h);
        });
        view("room",x,5+h.top(),z-2*s,h.boxX(),h.boxY(),h.boxZ());
        loaded(h.boxX(),h.boxY(),h.boxZ());
        view("face",h.boxX()-1.16*s,h.boxY()+1.153,h.boxZ()-1.16*s,h.boxX(),h.boxY()+.914,h.boxZ());
        client.waitFor(mc->Playbill.watching(mc.player)!=null,80);
        // The painted breast, foot ring and folded wing face the visitor
        // on the opposite side. Preserve the earlier angle for comparison.
        view("mantle",h.boxX()+1.187*s,h.boxY()+1.192,h.boxZ()-.943*s,
            h.boxX(),h.boxY()+.984,h.boxZ());
        if(ward==2){
            client.waitFor(mc->{
                double cycle=((mc.level.getGameTime()%95200)*.79+i*64)%238;
                return cycle>47 && cycle<58;
            },457);
            client.takeScreenshot(TestScreenshotOptions.of("post_call").disableCounterPrefix());
        }
        server(()->level.getServer().tickRateManager().setFrozen(true));
        try{
            client.waitTicks(6);
            for(int j=0;j<140;j++){
                int t=j-24;
                long tick=next();
                server(()->{
                    if(t==0)post(h);
                    camera(h,t,ward);
                    reader().connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of()));
                });
                client.waitFor(mc->mc.level.getGameTime()==tick,30);
                if(t==0)client.waitFor(mc->(HighLetters.flight(mc.player)&31)==i+1,20);
                client.waitTicks(1);
                client.takeScreenshot(TestScreenshotOptions.of("fly"+ward+"_"+String.format(java.util.Locale.ROOT,"%03d",j))
                    .disableCounterPrefix());
            }
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
        server(()->check((HighLetters.letters(reader())&1<<i)!=0,h.sign()+" letter"));
        System.out.println("PIGEON "+i+" "+h.bird()+" 140 frames");
    }
    @Override protected void record(){
        fly(0);
        fly(4);
        fly(8);
        fly(12);
    }
}
