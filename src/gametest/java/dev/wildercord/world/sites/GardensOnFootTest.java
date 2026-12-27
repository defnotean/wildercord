package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** The long north bank between the abbey and the Bell of Rain.
 * One arrival then walk the full length on foot. Look both ways at
 * three corners. The forward census never counts these extra pictures. */
public final class GardensOnFootTest extends WalkingVisitor {
    @Override String route(){return "GARDEN WALK";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.teleportTo(s.overworld(),x+104.5,y+1.02,z-583.5,Set.of(),-90,-5,false);
                p.setDeltaMovement(Vec3.ZERO);
            });
            c.waitFor(mc->mc.level.getChunkSource().hasChunk((x+104)>>4,(z-584)>>4) &&
                mc.player.distanceToSqr(x+104.5,y+1,z-583.5)<2,600);
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.setGameMode(GameType.SURVIVAL);
                p.resetFallDistance();
            });
            c.waitTicks(123);
            previous=c.computeOnClient(mc->mc.player.position());
            shot("bank_104");
            for(int i=0;i<10;i++){
                int u=120+i*48;
                walk("bed"+i,u+.5,-583.5,-6);
                shot("bank_"+u);
                if(i==1 || i==4 || i==7){
                    face(u+5,3.6,-592);
                    shot("water_"+u);
                    face(u+4,4.84,-575);
                    shot("houses_"+u);
                }
                if(i<9){
                    walk("bridge"+i,u+24.5,-583.5,-3);
                    shot("bank_"+(u+24));
                }
            }
            walk("bell",568.5,-583.5,-5);
            shot("bank_568");
            check(total>461 && total<472 && checks>190,"incomplete walk");
            System.out.printf(Locale.ROOT,
                "GARDEN WALK %.2f blocks %d visible residents %d/%d views widest %.1f near %s, %d people and %d views in the road%n",
                total,known.size(),withPeople,checks,widest,end,inLane.size(),inLaneViews);
        });
    }
}
