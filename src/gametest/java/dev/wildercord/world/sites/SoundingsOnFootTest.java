package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Both banks around the southeast signal tower. Transfer at the end
 * of the towpath, go back on foot from the canal to the bell. */
public final class SoundingsOnFootTest extends WalkingVisitor {
    @Override String route(){return "BELL WALK";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            int[][][] roads={
                {{642,577},{642,600},{642,626},{642,642},{613,642},{591,642},{577,642},{577,665},{613,665},{641,665},{669,665},{669,639},{669,618},{669,592},{669,577}},
                {{579,618},{602,618},{618,618},{618,601},{618,577},{579,577},{579,598}}
            };
            for(int[][] road:roads){
                boolean inner=road==roads[1];
                int a=road[0][0],b=road[0][1];
                String prefix=inner?"belltower":"towpath";
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SPECTATOR);
                    p.teleportTo(s.overworld(),x+a+.5,y+1.01,z+b+.5,Set.of(),inner?-90:0,-8,false);
                    p.setDeltaMovement(Vec3.ZERO);
                });
                c.waitFor(mc->mc.level.getChunkSource().hasChunk((x+a)>>4,(z+b)>>4) &&
                    mc.player.distanceToSqr(x+a+.5,y+1,z+b+.5)<2,614);
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SURVIVAL);
                    p.resetFallDistance();
                });
                c.waitTicks(76);
                previous=c.computeOnClient(mc->mc.player.position());
                last=total;
                shot(prefix+0);
                for(int i=1;i<road.length;i++){
                    int u=road[i][0],v=road[i][1];
                    walk(prefix+i,u+.5,v+.5,i==9?-12:-5);
                    shot(prefix+i);
                    if(inner && i==2 || !inner && (i==1 || i==3 || i==5 || i==10)){
                        face(600,22,600);
                    }else if(!inner && i==8){
                        face(613,7,644);
                    }else if(inner && (i==1 || i==3)){
                        face(644,7,644);
                    }else continue;
                    shot(prefix+"over"+i);
                }
            }
            check(total>465 && total<483 && checks>201,"incomplete walk");
            System.out.printf(Locale.ROOT,
                "BELL WALK %.2f blocks %d visible residents %d/%d views widest %.1f near %s, %d people and %d views in the road%n",
                total,known.size(),withPeople,checks,widest,end,inLane.size(),inLaneViews);
        });
    }
}
