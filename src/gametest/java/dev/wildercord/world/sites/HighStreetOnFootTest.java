package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Clock Road, from the outer square to the gate in the inner wall.
 * A single arrival in a fresh city. No town fixtures, speed potion,
 * forced chunks, flying, detours or further teleports. */
public final class HighStreetOnFootTest extends WalkingVisitor {
    private final Set<java.util.UUID> atWork=new java.util.HashSet<>();

    private void gallery(net.minecraft.server.level.ServerLevel level){
        var box=new net.minecraft.world.phys.AABB(x-19,y+65,z+536,x+20,y+78,z+568);
        var scholars=level.getEntitiesOfClass(dev.wildercord.world.sites.oathhold.OathholdCitizen.class,
            box,c->{
                var p=c.workplace();
                return Math.abs(p.getX()-x)==2 && p.getY()==y+70 && p.getZ()==z+548;
            });
        check(scholars.size()==2,"exchange scholars "+scholars.size());
        for(var person:scholars){
            atWork.add(person.getUUID());
            check(person.isAlive() && person.getHealth()==person.getMaxHealth() && person.getTicksFrozen()==0,
                "scholar "+person+" health "+person.getHealth()+" frozen "+person.getTicksFrozen()+
                " last damage "+person.getLastDamageSource());
        }
        check(atWork.size()==2,"scholar replaced");
    }

    @Override String route(){return "CLOCK WALK";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.teleportTo(s.overworld(),x+.5,y+1.02,z+531.5,Set.of(),180,-5,false);
                p.setDeltaMovement(Vec3.ZERO);
            });
            c.waitFor(mc->mc.level.getChunkSource().hasChunk(x>>4,(z+525)>>4) &&
                mc.player.distanceToSqr(x+.5,y+1,z+531.5)<2,600);
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.setGameMode(GameType.SURVIVAL);
                p.resetFallDistance();
            });
            c.waitTicks(123);
            previous=c.computeOnClient(mc->mc.player.position());
            shot("road_531");
            host.runOnServer(s->gallery(s.overworld()));
            for(int i=0;i<5;i++){
                int v=528-i*48;
                walk("crossing"+i,.5,v+.5,-6);
                shot("road_"+v);
                walk("shops"+i,.5,v-16.5,-3);
                shot("road_"+(v-17));
                if(i<2)host.runOnServer(s->gallery(s.overworld()));
                walk("arch"+i,.5,v-33.5,-5);
                shot("road_"+(v-34));
            }
            for(int v:new int[]{289,281,270,260}){
                walk("gate"+v,.5,v+.5,-5);
                shot("road_"+v);
            }
            walk("gate",.5,250.5,-5);
            shot("road_250");
            check(total>276 && total<288 && checks>105,"incomplete walk");
            System.out.printf(Locale.ROOT,
                "CLOCK WALK %.2f blocks %d visible residents %d/%d views widest %.1f near %s, %d people and %d views in the road%n",
                total,known.size(),withPeople,checks,widest,end,inLane.size(),inLaneViews);
        });
    }
}
