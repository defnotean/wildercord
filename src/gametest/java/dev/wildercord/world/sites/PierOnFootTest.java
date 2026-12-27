package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** The three loading piers. Stay in the central cart lane except to
 * clear the foot of a crane. Return by the north edge of the mole. */
public final class PierOnFootTest extends WalkingVisitor {
    @Override String route(){return "PIERS";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            for(int row:new int[]{-120,120,0}){
                String tag=row<0?"north":row>0?"south":"middle";
                var start=new Vec3(x+561.5,y+2.01,z+row+.5);
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SPECTATOR);
                    p.teleportTo(s.overworld(),start.x,start.y,start.z,Set.of(),-90,-8,false);
                    p.setDeltaMovement(Vec3.ZERO);
                });
                c.waitFor(mc->mc.level.getChunkSource().hasChunk((x+561)>>4,(z+row)>>4)
                    && mc.player.position().distanceToSqr(start)<2,629);
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SURVIVAL);p.resetFallDistance();
                });
                c.waitTicks(83);
                previous=c.computeOnClient(mc->mc.player.position());
                int n=known.size();double t=total;
                int m=checks,j=withPeople;
                last=total;
                shot(tag+561);
                int[] steps=row==0?new int[]{581,607,621,644,661,677,689,700,717,700,685,663,642,621,598,576,561}:
                    new int[]{581,607,624,647,659,669,682,697};
                for(int i=0;i<steps.length;i++){
                    int u=steps[i];
                    int side=row==0?(u>=685 && u<=700?-1:0):
                        u>=659 && u<=669?row>0?-1:1:0;
                    String name=tag+u+(i>8?"back":"");
                    walk(name,u+.5,row+side+.5,i%3==0?-6:-3);
                    shot(name);
                    if(u==607 || u==624 || u==669 || u==697 || u==621 || i==8){
                        face(u+6,7,row+(row>0?-1:1)*24);
                        shot(name+"sea");
                    }
                }
                System.out.printf(Locale.ROOT,"PIER %s %.2f blocks %d people %d/%d views largest gap so far %.2f at %s%n",
                    tag,total-t,known.size()-n,withPeople-j,checks-m,widest,end);
            }
            check(total>570 && total<619 && checks>248,"distance");
            System.out.printf(Locale.ROOT,"PIER WALK %.2f blocks %d people %d/%d views gap %.2f at %s, %d in lane in %d views%n",
                total,known.size(),withPeople,checks,widest,end,inLane.size(),inLaneViews);
        });
    }
}
