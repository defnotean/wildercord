package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Walk from the palace stairs into the cathedral, around its spire,
 * past the orrery, through the upper arcades and back to the stairs.
 * This is the ordinary Survival camera. Count only while moving. */
public final class TerraceOnFootTest extends WalkingVisitor {
    @Override String route(){return "UPPER WALK";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.teleportTo(s.overworld(),x+12.5,y+17.02,z-52.5,Set.of(),-90,-5,false);
                p.setDeltaMovement(Vec3.ZERO);
            });
            c.waitFor(mc->mc.level.getChunkSource().hasChunk((x+12)>>4,(z-53)>>4) &&
                mc.player.distanceToSqr(x+12.5,y+17,z-52.5)<2,600);
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.setGameMode(GameType.SURVIVAL);
                p.resetFallDistance();
            });
            c.waitTicks(123);
            previous=c.computeOnClient(mc->mc.player.position());
            int[][] route={
                {12,-53},{36,-53},{69,-53},{103,-53},{129,-53},{150,-53},
                {150,-79},{150,-100},{150,-124},{150,-149},{150,-172},{150,-153},
                {150,-118},{150,-82},{181,-82},{181,-107},{181,-135},{181,-161},
                {181,-190},{181,-209},{152,-209},{123,-209},{92,-209},{68,-209},
                {42,-209},{42,-181},{42,-162},{67,-162},{94,-162},{115,-162},
                {115,-141},{115,-110},{115,-79},{115,-53},
            };
            shot("terrace0");
            for(int i=1;i<route.length;i++){
                int u=route[i][0],v=route[i][1];
                walk("turn"+i,u+.5,v+.5,i==5 || i==6 || i==8 || i==21?-16:-5);
                shot("terrace"+i);
                switch(i){
                    case 2->face(80,33,-105);
                    case 3->face(116,24,-92);
                    case 5->face(150,59,-130);
                    case 10->face(150,38,-118);
                    case 16->face(160,52,-150);
                    case 20->face(152,38,-179);
                    case 22->face(77,27,-181);
                    case 27->face(80,42,-123);
                    case 28->face(79,23,-184);
                    case 30->face(83,30,-120);
                    case 31->face(139,37,-109);
                    default->{continue;}
                }
                shot("toward"+i);
            }
            check(total>869 && total<889 && checks>355,"incomplete walk");
            System.out.printf(Locale.ROOT,
                "UPPER WALK %.2f blocks %d visible residents %d/%d views widest %.1f near %s, %d people and %d views in the road%n",
                total,known.size(),withPeople,checks,widest,end,inLane.size(),inLaneViews);
        });
    }
}
