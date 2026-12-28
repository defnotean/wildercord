package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

abstract class StreetFilm extends FleetWalk {
    protected ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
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
    protected void angle(long stamp,double x,double y,double z,double tx,double ty,double tz){
        var eye=pos(x,y,z);
        var look=pos(tx,ty,tz).subtract(eye);
        var p=reader();
        float yaw=(float)toDegrees(atan2(-look.x,look.z));
        float pitch=(float)-toDegrees(atan2(look.y,look.horizontalDistance()));
        p.teleportTo(level,eye.x,eye.y-p.getEyeHeight(),eye.z,Set.of(),yaw,pitch,false);
        p.connection.send(new ClientboundSetTimePacket(stamp,java.util.Map.of()));
    }
    protected interface Shot {void pose(int frame,long tick);}
    protected void exposure(String title,int frame,long tick){}
    protected void roll(String title,int frames,Shot shot){
        server(()->level.getServer().tickRateManager().setFrozen(true));
        try{
            client.waitTicks(6);
            for(int i=0;i<frames;i++){
                int j=i;
                long t=next();
                server(()->shot.pose(j,t));
                client.waitFor(mc->mc.level.getGameTime()==t,40);
                client.waitTicks(i==0?5:1);
                exposure(title,j,t);
                client.takeScreenshot(TestScreenshotOptions.of(title+"_"+String.format(java.util.Locale.ROOT,"%03d",j))
                    .disableCounterPrefix());
            }
        }finally{
            server(()->level.getServer().tickRateManager().setFrozen(false));
        }
        System.out.println("OATHHOLD "+title+" "+frames+" exposures");
    }
}
