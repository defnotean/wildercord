package dev.wildercord.world.sites;

import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** The two longer salt quays. Around all six crane bases, then
 * through the arch at the foot of each district of net menders. */
public final class SaltQuayTest extends WalkingVisitor {
    @Override String route(){return "SALT QUAY";}
    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            int[][] coast={{559,213},{579,213},{598,213},{605,217},{617,217},{628,213},{648,213},{665,213},
                {682,213},{701,213},{723,213},{736,213},{742,217},{754,217},{766,213},{786,213},{808,213},
                {829,213},{846,213},{867,213},{885,213},{892,213},{892,219},{910,219},{919,213},{937,213}};
            int[][] alley={{681,288},{664,288},{653,288},{642,288}};
            for(int v:new int[]{-1,1})for(var path:new int[][][]{coast,alley}){
                boolean outer=path==coast;
                String tag=(v<0?"slate":"mango")+(outer?"salt":"net");
                var spot=new Vec3(x+path[0][0]+.5,y+(outer?2.01:1.01),z+v*path[0][1]+.5);
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SPECTATOR);
                    p.teleportTo(s.overworld(),spot.x,spot.y,spot.z,Set.of(),outer?-90:90,-6,false);
                    p.setDeltaMovement(Vec3.ZERO);
                });
                c.waitFor(mc->mc.level.getChunkSource().hasChunk(((int)spot.x)>>4,((int)spot.z)>>4)
                    && mc.player.position().distanceToSqr(spot)<2,691);
                host.runOnServer(s->{
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setGameMode(GameType.SURVIVAL);p.resetFallDistance();
                });
                c.waitTicks(82);
                previous=c.computeOnClient(mc->mc.player.position());
                int n=known.size();double t=total;
                int m=checks,j=withPeople;
                last=total;
                shot(tag+0);
                for(int i=1;i<path.length;i++){
                    int u=path[i][0],b=path[i][1]*v;
                    walk(tag+i,u+.5,b+.5,i%2==0?-5:-2);
                    if(!outer || i%3!=0)shot(tag+i);
                    if(outer && (i==2 || i==6 || i==10 || i==17 || i==23)){
                        face(u+3,4,b+v*12);
                        shot(tag+"at"+i);
                    }
                }
                System.out.printf(Locale.ROOT,"SALT %s %.2f blocks %d people %d/%d views longest gap so far %.2f%n",
                    tag,total-t,known.size()-n,withPeople-j,checks-m,widest);
                check(known.size()-n>(outer?9:1),"quiet "+tag);
            }
            System.out.printf(Locale.ROOT,"SALT WALK %.2f blocks %d people %d/%d views gap %.2f at %s%n",
                total,known.size(),withPeople,checks,widest,end);
            check(total>823 && total<889 && checks>364,"distance");
        });
    }
}
