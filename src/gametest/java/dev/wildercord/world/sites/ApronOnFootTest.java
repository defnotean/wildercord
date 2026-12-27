package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** From the southeast bell to the lower landings, then from the inner
 * canal to the furnace. Both routes use the regular city generator. */
public final class ApronOnFootTest extends WalkingVisitor {
    @Override String route(){return "APRON WALK";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            int[][][] roads={
                {{669,578},{669,554},{669,530},{669,506},{669,482},{669,458},{669,434},{669,410},{669,386},{669,362},{669,338},{669,314},{669,290}},
                {{-35,41},{-35,66},{-35,92},{-35,115},{-62,115},{-91,115},{-122,115},{-144,115},{-164,115},{-191,115},{-191,124},{-164,124},{-164,103},{-164,87},{-164,115},{-145,115},{-126,115},{-126,94},{-126,73},{-148,73},{-164,73},{-190,73}}
            };
            for(int[][] road:roads){
                boolean inner=road==roads[1];
                int a=road[0][0],b=road[0][1];
                String prefix=inner?"foundry":"sidestreet";
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SPECTATOR);
                    p.teleportTo(s.overworld(),x+a+.5,y+1.01,z+b+.5,Set.of(),inner?0:180,-8,false);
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
                    if(inner && (i==7 || i==9 || i==11 || i==14 || i==16 || i==17)){
                        face(-164,14,73);
                    }else if(inner && (i==1 || i==3)){
                        face(-38,6,70);
                    }else if(!inner && i%2==0){
                        face(645,7,v-4);
                    }else continue;
                    shot(prefix+"over"+i);
                }
                System.out.printf(Locale.ROOT,"APRON %s %.2f blocks %d people %d/%d views longest gap %.2f at %s%n",
                    prefix,total,known.size(),withPeople,checks,widest,end);
                if(!inner)check(total>281 && total<295 && checks>111,"short visit");
            }
            check(total>750 && total<782 && checks>330,"incomplete walk");
            System.out.printf(Locale.ROOT,
                "APRON WALK %.2f blocks %d visible residents %d/%d views widest %.1f near %s, %d people and %d views in the road%n",
                total,known.size(),withPeople,checks,widest,end,inLane.size(),inLaneViews);
        });
    }
}
