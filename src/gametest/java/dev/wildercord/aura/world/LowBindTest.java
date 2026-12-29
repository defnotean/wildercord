package dev.wildercord.aura.world;

import dev.wildercord.world.sites.masters.SparringTest;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;

/** Rime opens with a naturally low thrust. Let both pairs ask, choose
 * initiative and read the pressure. A passer-by interrupts one bind,
 * while the other goes all the way through to the earned return. */
public final class LowBindTest extends SparringTest {
    @Override protected String schoolName(){return "rime";}
    private int starting,interrupted,loadWinner=-1,positions,pictures;
    private boolean stopped,returned,settled;
    private Mob visitor;
    private int idA,idB,codeA,codeB;
    private String picture;

    private void visit(long now){
        if(stopped)return;
        var a=club[2];
        var b=club[3];
        if(visitor!=null){
            check(a.matchStart()==0 && b.matchStart()==0,"still swinging beside a visitor");
            check(a.sparring().rounds()==interrupted && b.sparring().rounds()==interrupted,"false credit");
            check(a.sparring().lastStop().equals(b.sparring().lastStop()) && !a.sparring().lastStop().isEmpty(),
                "one-sided interruption");
            check(visitor.getHealth()==visitor.getMaxHealth(),"struck spectator");
            System.out.println("LOW STOP "+a.sparring().lastStop()+" rounds "+interrupted);
            visitor.discard();
            stopped=true;
            return;
        }
        if(a.matchStart()==0)return;
        var move=a.sparring().observed(a);
        int age=(int)(now-a.matchStart());
        if(move==null || move.catchAt()<0 || age<move.catchAt()+1 || age>=move.loadAt())return;
        check(a.sparring().rounds()==interrupted,"missed first catch");
        var middle=a.position().lerp(b.position(),.5);
        visitor=EntityTypes.VILLAGER.create(level,EntitySpawnReason.COMMAND);
        check(visitor!=null,"visitor");
        visitor.snapTo(middle.x,middle.y,middle.z,0,0);
        visitor.setNoAi(true);
        check(level.addFreshEntity(visitor),"could not enter the lane");
    }

    private void follow(long now){
        picture=null;
        if(settled)return;
        var a=club[0];
        var b=club[1];
        if(a.matchStart()==0){
            if(positions==0)return;
            check(returned && pictures==4,"stopped before return "+a.sparring().lastStop());
            check(a.sparring().rounds()==starting+1 && b.sparring().rounds()==starting+1,"wrong score");
            check(a.sparring().lastWinner()==loadWinner && b.sparring().lastWinner()==loadWinner,"unearned finish");
            check(a.sparring().lastTurn()==ExchangeRead.Turn.RISE.ordinal(),"wrong memory");
            System.out.println("LOW SCORED "+loadWinner+" bind frames "+positions);
            settled=true;
            return;
        }
        var pass=a.sparring().observed(a);
        int age=(int)(now-a.matchStart());
        if(pass==null || pass.catchAt()<0 || age<pass.catchAt())return;
        if(age<=pass.freeAt()){
            check(age==pass.catchAt()+positions,"lost contact tick "+age);
            var first=pass.leader()==a.seat()?a:b;
            var other=first==a?b:a;
            var m=pass.sample(age);
            var x=LiftBind.edge(first,m,true);
            var y=LiftBind.edge(other,m,false);
            check(x!=null && y!=null && x.point().distanceTo(y.point())<.035,"unconnected blades "+age);
            positions++;
            if(age==pass.catchAt())picture="catch";
            if(age==pass.loadAt()){
                loadWinner=pass.winner();
                picture="load";
            }
            if(age==pass.freeAt())picture="release";
            if(picture!=null)System.out.println("LOW "+picture+" "+age+" "+x+" "+y+" return "+loadWinner);
        }else if(!returned){
            var key=pass.cue(age);
            if(key!=null && key.cue()==FencingPass.Cue.CROSS){
                boolean lead=pass.leader()==loadWinner;
                check(pass.winner()==loadWinner && pass.sample(age-.25F).initiator()==lead,"wrong reply");
                check((lead?key.lead():key.reply()).pose()==GuardPose.LUNGE,"no thrust");
                returned=true;
                picture="riposte";
            }
        }
        if(picture!=null){
            level.getServer().getPlayerList().getPlayers().getFirst().connection.send(
                new ClientboundSetTimePacket(now,java.util.Map.of()));
            idA=a.getId();
            idB=b.getId();
            codeA=a.matchCode();
            codeB=b.matchCode();
            pictures++;
        }
    }

    private void capture(long now){
        client.waitFor(mc->mc.level.getGameTime()==now &&
            mc.level.getEntity(idA) instanceof SectMember a && mc.level.getEntity(idB) instanceof SectMember b &&
            a.matchCode()==codeA && b.matchCode()==codeB && a.matchStart()==b.matchStart(),20);
        client.takeScreenshot(TestScreenshotOptions.of("rime_"+picture).disableCounterPrefix());
    }

    @Override protected boolean followAtSpeed(){
        view("ready",14.27,3.78,3.75,20,3.54,5.45);
        for(int i=0;i<560 && !world.getServer().computeOnServer(s->
                club[0].matchStart()!=0 || club[2].matchStart()!=0);i+=2)client.waitTicks(2);
        server(()->{
            level.getServer().tickRateManager().setFrozen(true);
            starting=club[0].sparring().rounds();
            interrupted=club[2].sparring().rounds();
        });
        try{
            client.waitTicks(4);
            for(int i=0;i<440 && !(settled && stopped);i++){
                long now=next();
                server(()->{
                    pairs();
                    visit(now);
                    follow(now);
                });
                if(picture!=null)capture(now);
            }
            check(stopped && settled && positions>10 && pictures==4,"incomplete bind "+positions+" "+pictures);
        }finally{
            server(()->{
                if(visitor!=null && !visitor.isRemoved())visitor.discard();
                level.getServer().tickRateManager().setFrozen(false);
            });
        }
        return true;
    }
}
