package dev.wildercord.aura.world;

import dev.wildercord.client.auraworld.SparringView;
import dev.wildercord.world.sites.masters.SparringTest;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Stop an actual Dune bout with a spectator. Both pupils' render
 * inputs come from the last accepted frame and the server's WATCH time. */
public final class CheckedBladeTest extends SparringTest {
    @Override protected String schoolName(){return "dune";}
    private int age,rounds,contacts,leader,pair;
    private final int[] previous={-1,-1};
    private final String[] stopped={"",""};
    private final int[] actors=new int[2],codes=new int[2];
    private final Vec3[] roots=new Vec3[2];
    private Mob visitor;
    private int spectator;
    private boolean ready;

    // Either consenting pair can reach this release. Neighbours who
    // select a bind, a rest or a wrist turn never get forced into a slip.
    private void choose(long tick,int first){
        var a=club[first];
        int slot=first/2;
        String reason=a.sparring().lastStop();
        if(!reason.equals(stopped[slot])){
            System.out.println("CHECK STEEL halted "+tick+" "+reason);
            stopped[slot]=reason;
        }
        if(previous[slot]!=a.matchCode()){
            previous[slot]=a.matchCode();
            System.out.println("CHECK STEEL pairing "+tick+" "+a.seat()+" "+a.person()
                +" "+a.matchCode()+" "+ExchangeRead.turn(a.matchCode())+" "+a.sparring().rounds()
                +" "+a.sparring().contacts()+" "+a.duty());
        }
        if(a.matchStart()==0)return;
        var pass=a.sparring().observed(a);
        if(pass==null || !pass.answered())return;
        age=(int)(tick-a.matchStart());
        var m=pass.sample(age);
        if(!m.slipping() || m.since()<1 || m.intentTime()-age>1.26F || m.intentTime()<age)return;
        pair=first;
        rounds=a.sparring().rounds();
        contacts=a.sparring().contacts();
        leader=pass.leader();
        for(int i=0;i<2;i++){
            actors[i]=club[pair+i].getId();
            codes[i]=club[pair+i].matchCode();
            roots[i]=club[pair+i].position();
        }
        System.out.println("CHECK STEEL release "+a.seat()+" "+tick+" age "+age
            +" intent "+m.intentTime()+" turn "+ExchangeRead.turn(a.matchCode()));
        ready=true;
    }

    private void enter(){
        var at=club[pair].position().lerp(club[pair+1].position(),.5);
        visitor=EntityTypes.VILLAGER.create(level,EntitySpawnReason.COMMAND);
        check(visitor!=null,"no visitor");
        visitor.snapTo(at.x,at.y,at.z,0,0);
        visitor.setNoAi(true);
        check(level.addFreshEntity(visitor),"arrival refused");
        spectator=visitor.getId();
    }

    private void picture(long now,int elapsed){
        server(()->{
            pairs();
            if(elapsed>=0)check(visitor.getHealth()==visitor.getMaxHealth(),"struck visitor");
            if(elapsed>=0)for(int i=0;i<2;i++){
                var m=club[pair+i];
                check(m.matchStart()==0 && m.duty()==SectDuty.WATCH,"still drilling "+m.seat());
                if(elapsed==0)check(m.position().subtract(roots[i]).horizontalDistanceSqr()<.00001,
                    "extra step on arrival "+m.seat()+" from "+roots[i]+" to "+m.position());
                check(m.changed()==now-elapsed && m.sparring().lastStop().startsWith("occupied"),
                    "missed the interruption "+m.sparring().lastStop());
                check(m.sparring().rounds()==rounds && m.sparring().contacts()==contacts,"credited interruption");
            }
            level.getServer().getPlayerList().getPlayers().getFirst().connection.send(
                new ClientboundSetTimePacket(level.getGameTime(),java.util.Map.of()));
        });
        client.waitFor(mc->{
            if(mc.level.getGameTime()!=now || elapsed>=0 && mc.level.getEntity(spectator)==null)return false;
            for(int i=0;i<2;i++){
                if(!(mc.level.getEntity(actors[i]) instanceof SectMember m))return false;
                if(elapsed<0?m.matchCode()!=codes[i]:m.duty()!=SectDuty.WATCH || m.changed()!=now-elapsed)return false;
            }
            return true;
        },20);
        client.runOnClient(mc->{
            for(int id:actors){
                var m=(SectMember)mc.level.getEntity(id);
                var state=new LivingEntityRenderState();
                state.x=m.getX();
                state.y=m.getY();
                state.z=m.getZ();
                state.bodyRot=m.yBodyRot;
                state.ageInTicks=m.tickCount;
                // Render passes do not have to ask for the same
                // partial tick. An endpoint sample is not a new tick.
                if(elapsed==PracticeBreak.END-1)
                    check(SparringView.sample(m,state,1)==null,"old pose at the endpoint");
                var view=SparringView.sample(m,state,0);
                if(elapsed==PracticeBreak.END){
                    check(view==null,"replayed the old bout");
                    continue;
                }
                check(view!=null && view.pass().leader()==leader && view.lead()==(m.seat()==leader),"lost pair at "+elapsed+" for "+m.seat()+" changed="+m.changed()+" world="+mc.level.getGameTime());
                if(elapsed<0)check(view.returning()==null,"premature return");
                else{
                    check(view.returning()!=null && view.returning().elapsed()==elapsed &&
                        view.returning().clip().endsWith(".watch"),"wrong handoff "+m.person()+" "+elapsed);
                    check(view.motion().time()==age && view.power()==0,"carried a cancelled swing");
                }
            }
        });
        System.out.println("CHECK STEEL stop "+age+" elapsed "+elapsed+" contacts "+contacts);
        client.takeScreenshot(TestScreenshotOptions.of("check_steel_"+(elapsed+1)).disableCounterPrefix());
    }

    @Override protected boolean followAtSpeed(){
        view("check_start",14.27,3.78,3.75,20,3.54,5.45);
        for(int t=0;t<560 && !world.getServer().computeOnServer(s->club[0].matchStart()!=0 || club[2].matchStart()!=0);t+=2)
            client.waitTicks(2);
        try{
            server(()->level.getServer().tickRateManager().setFrozen(true));
            client.waitTicks(4);
            for(int i=0;i<650 && !ready;i++){
                long now=next();
                server(()->{
                    choose(now,0);
                    if(!ready)choose(now,2);
                });
                if(ready)picture(now,-1);
            }
            if(!ready)server(()->{
                for(var a:club)System.out.println("CHECK STEEL unavailable "+a.person()+" "+a.plan()
                    +" "+a.duty()+" "+a.position()+" "+a.matchStart()+" "+a.sparring().lastStop());
            });
            check(ready,"no release from either Dune pair");
            server(this::enter);
            long stopped=next();
            picture(stopped,0);
            for(int elapsed=1;elapsed<=PracticeBreak.END;elapsed++)picture(next(),elapsed);
        }finally{
            server(()->{
                if(visitor!=null && !visitor.isRemoved())visitor.discard();
                level.getServer().tickRateManager().setFrozen(false);
            });
        }
        return true;
    }
}
