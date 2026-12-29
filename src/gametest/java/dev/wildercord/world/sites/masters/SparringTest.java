package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectSparring;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.phys.AABB;

/** No staged entities or animation switches. Watch two real classes
 * on the platform, one game tick per frame for the first exchange. */
public class SparringTest extends BuildingGallery {
    protected final SectMember[] club=new SectMember[4];
    private final int[] victories=new int[4],rounds=new int[4];
    private final HashSet<BlockPos> steps=new HashSet<>();
    private AABB ring;
    private long previous;
    private int crosses;
    @Override protected int distance(){return 9;}
    @Override protected int fieldOfView(){return 42;}
    @Override protected int delay(boolean first){return first?51:11;}

    private net.minecraft.server.level.ServerPlayer observer(){
        return level.getServer().getPlayerList().getPlayers().getFirst();
    }

    private void collect(){
        Arrays.fill(club,null);
        for(var actor:level.getEntitiesOfClass(SectMember.class,ring)){
            if(SectSparring.onPlatform(actor.seat()))club[actor.seat()-12]=actor;
        }
        for(int i=0;i<4;i++)check(club[i]!=null,"missing "+i);
    }

    @Override protected void verify(){
        ring=new AABB(pos(12,1,-4),pos(34,7,15));
        collect();
    }

    protected int least(){
        int result=Integer.MAX_VALUE;
        for(var actor:club)result=Math.min(result,actor.sparring().rounds());
        return result;
    }

    protected void pairs(){
        for(int i=0;i<4;i+=2){
            var a=club[i];
            var b=club[i+1];
            check(a.matchStart()==b.matchStart(),"one-sided exchange");
            check((a.matchCode()&~(3<<23))==(b.matchCode()&~(3<<23)),"inconsistent exchange");
            check(a.sparring().rounds()==b.sparring().rounds(),"unequal scorecards");
            check(a.sparring().wins()+b.sparring().wins()==a.sparring().rounds(),"missing winner");
            check(a.sparring().contacts()==b.sparring().contacts(),"one-sided collision");
            check(a.distanceToSqr(b)>.40 && a.distanceToSqr(b)<25,"overlapping or lost opponent");
            for(var actor:new SectMember[]{a,b}){
                check(actor.getHealth()==actor.getMaxHealth(),"training caused damage");
                check(actor.getTarget()==null && !actor.isAggressive(),"hostile practice");
                check(ring.contains(actor.position()),"left platform");
            }
        }
    }

    protected String schoolName(){return "starlit";}

    @Override protected void record(){
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.WEST,schoolName(),-12);
        mount("spar",SchoolCourtPiece.campus(upper,-6),-6);
        if(followAtSpeed()){
            finish();
            return;
        }
        view("both",23.5,5.38,-3.8,23.5,3.2,5);
        view("side",14.27,3.78,3.75,20,3.57,5.45);
        boolean[] ready={false};
        for(int t=0;t<480 && !ready[0];t+=3){
            client.waitTicks(3);
            server(()->{
                long start=club[0].matchStart();
                ready[0]=start>0 && level.getGameTime()-start<3;
            });
        }
        if(!ready[0])server(()->{
            log("start");
            check(false,"never opened");
        });
        int wanted=world.getServer().computeOnServer(s->club[0].sparring().rounds()+1);
        try{
            server(()->level.getServer().tickRateManager().setFrozen(true));
            client.waitTicks(4);
            long start=world.getServer().computeOnServer(s->club[0].matchStart());
            FencingPass pass=world.getServer().computeOnServer(s->club[0].sparring().observed(club[0]));
            System.out.println("FENCING START "+start+" style "+pass.style()+" lead "+pass.leader()+" ticks "+pass.duration());
            for(var beat:pass.beats())System.out.println("FENCING KEY "+beat.tick()+" "+beat.cue());
            for(int j=0;j<280;j++){
                long tick=next();
                int t=(int)(tick-start);
                var current=world.getServer().computeOnServer(s->club[0].sparring().observed(club[0]));
                if(current==null)break;
                server(()->{
                    pairs();
                    check(club[0].matchStart()==start,"lost bout on tick "+t);
                    steps.add(club[0].blockPosition());
                    var motion=current.sample(t);
                    for(int i=0;i<2;i++){
                        var actor=club[i];
                        boolean lead=actor.seat()==pass.leader();
                        var at=SectSparring.world(actor.matchMark(),actor.matchCode(),motion.x(lead),0,motion.z(lead));
                        check(actor.distanceToSqr(at)<.06,"off step "+t+" "+actor.position()+" "+at);
                    }
                    var key=current.cue(t);
                    if(key!=null && key.cue()==FencingPass.Cue.CROSS)check(current.answered(),"no read "+t);
                    if(key!=null && key.cue()==FencingPass.Cue.CROSS)crosses++;
                    observer().connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of()));
                });
                client.waitFor(mc->{
                    if(mc.level.getGameTime()!=tick)return false;
                    for(int i=0;i<2;i++){
                        var actor=mc.level.getEntity(club[i].getId());
                        if(!(actor instanceof SectMember m) || m.matchStart()!=start)return false;
                    }
                    return true;
                },16);
                if(t>=0)client.takeScreenshot(TestScreenshotOptions.of("sparring_"+
                    String.format(Locale.ROOT,"%03d",t)).disableCounterPrefix());
            }
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
        check(crosses>=2 && steps.size()>=3,"no exchange "+crosses+" "+steps);
        view("turn",30.91,3.78,8.37,27,3.14,5.5);
        for(int i=0;i<940 && world.getServer().computeOnServer(s->least())<wanted+1;i+=18)client.waitTicks(18);
        server(()->{
            pairs();
            log("rounds");
            check(least()>=wanted+1,"failed to reset");
        });
        for(int i=0;i<350 && world.getServer().computeOnServer(s->club[0].matchStart())==0;i+=6)client.waitTicks(6);
        server(()->{
            check(club[0].matchStart()>0,"no third pass");
            club[1].speak(observer(),true,false);
            check(club[0].matchStart()==0 && club[1].matchStart()==0,"visitor ignored");
            club[1].speak(observer(),false,true);
        });
        finish();
    }

    protected boolean followAtSpeed(){return false;}

    private void finish(){
        time(6080);
        client.waitTicks(12);
        server(()->{
            for(int i=0;i<4;i++){
                var actor=club[i];
                check(actor.matchStart()==0,"fencing after bell");
                victories[i]=actor.sparring().wins();
                rounds[i]=actor.sparring().rounds();
            }
        });
        // Keep the chunk resident, with no scripted match to resume.
        view("leave",14.62,4.1,1.93,22,3.19,5.5);
    }

    protected final long next(){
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

    private void log(String tag){
        for(var m:club)System.out.println("FENCING "+tag+" "+m.person()+" "+m.sparring().rounds()
            +" wins "+m.sparring().wins()+" contacts "+m.sparring().contacts()+" "+m.position()+" "+m.duty()
            +" "+m.matchStart()+" "+m.plan());
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitTicks(35);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                ring=ring.inflate(74,13,28);
                collect();
                log("reopen");
                for(int i=0;i<4;i++){
                    var actor=club[i];
                    check(actor.matchStart()==0,"stale partner");
                    check(actor.sparring().rounds()==rounds[i] && actor.sparring().wins()==victories[i],"forgot bout");
                }
            });
        }
    }
}
