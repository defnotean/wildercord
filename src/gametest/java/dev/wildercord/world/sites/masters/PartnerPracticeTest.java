package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.FencingGround;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectRole;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/**
 * Use the resident pupils and ordinary timetable in a fresh school. Put
 * rugs alongside their marks so one boot has to change level. Interrupt
 * the rematch with a low beam above the weapons, clear of both heads.
 */
public final class PartnerPracticeTest extends SparringTest {
    private int speaker=-1,coach=-1,learner=-1;
    private long start,follow;
    private int crossing=-1;
    private int prior,contacts;
    private boolean elevated,bothSaw;
    private final HashSet<String> seen=new HashSet<>();
    private String photo;
    @Override protected int delay(boolean first){return first?20:8;}
    @Override protected int fieldOfView(){return 48;}
    @Override protected void verify(){
        super.verify();
        for(int x:new int[]{19,21})for(int z=3;z<=5;z++){
            var p=BlockPos.containing(pos(x,2,z));
            check(level.getBlockState(p).isAir(),"obstructed landing "+p);
            level.setBlock(p,Blocks.CARPET.red().defaultBlockState(),3);
        }
        prior=club[0].sparring().rounds();
        contacts=club[0].sparring().contacts();
    }

    private void note(String key){
        if(seen.add(key))photo=key;
    }

    private void observe(){
        pairs();
        var a=club[0];var b=club[1];
        int rounds=a.sparring().rounds();
        long now=level.getGameTime();
        if(a.matchStart()>0){
            var pass=a.sparring().observed(a);
            check(pass!=null,"server lost the bout");
            if(start==0){
                start=a.matchStart();
                check(seen.contains("ask") && seen.contains("accept"),"opened without consent "+seen);
                note("open");
            }
            if(rounds==prior){
                check(start==a.matchStart(),"interrupted on the rug at "+(now-start)+" "+a.sparring().lastStop());
                double amt=a.getY()-a.matchMark().getY();
                if(amt>.055){
                    check(a.sparring().ground(a)!=FencingGround.FLAT,"server ignored mat");
                    if(!elevated)System.out.println("PARTNER STEP "+(now-start)+" "+a.position()+" "+b.position());
                    elevated=true;
                    note("step");
                }
                if(crossing<0 && pass.answered())for(var b1:pass.beats()){
                    if(b1.cue()==dev.wildercord.aura.world.FencingPass.Cue.CROSS){
                        crossing=b1.tick();
                        break;
                    }
                }
                long distance=now-start-crossing;
                if(crossing>=0 && distance>=-5 && distance<=-2)note("before");
                if(crossing>=0 && distance>=3 && distance<=6)note("after");
                if(a.sparring().contacts()>contacts){
                    check(pass.answered(),"no commitment");
                    note("cross");
                }
            }else{
                check(a.matchStart()!=start && pass.leader()==learner,"ignored the pupil's requested opening");
                check(seen.contains("reply"),"started before the teacher agreed");
                note("rematch");
                follow=a.matchStart();
            }
            return;
        }
        if(start!=0 && rounds==prior)
            check(false,"interrupted first pass "+(now-start)+" "+a.sparring().lastStop());
        if(rounds>prior && coach<0){
            check(rounds==prior+1,"points after surrender");
            coach=a.sparring().lastWinner();
            learner=coach^1;
            check(a.sparring().contacts()>=contacts+2,"no return");
            check(a.sparring().reviewing() && b.sparring().reviewing(),"skipped review");
            speaker=-1;
        }
        if(!a.sparring().reviewing())return;
        check(b.sparring().reviewing(),"stranded partner");
        check(a.duty()!=SectDuty.DRILL && b.duty()!=SectDuty.DRILL,"swinging during the reply");
        boolean first=a.speechEnd()>now,second=b.speechEnd()>now;
        check(!(first && second),"speaking over each other");
        if(!first && !second)return;
        SectMember talking=first?a:b;
        if(speaker==talking.seat())return;
        speaker=talking.seat();
        String text=talking.words().getString();
        check(!text.isBlank(),"empty reply");
        System.out.println("PARTNER "+now+" "+talking.person()+" "+text);
        if(rounds==prior)note(seen.contains("ask")?"accept":"ask");
        else if(!seen.contains("coach")){
            check(speaker==coach,"wrong teacher");
            note("coach");
        }else if(!seen.contains("request")){
            check(speaker==learner && (text.contains("?") || text.contains("first") || text.contains("opening")),
                "no rematch request "+text);
            note("request");
        }else{
            check(speaker==coach,"teacher did not answer");
            note("reply");
        }
    }

    private void photo(){
        if(photo==null)return;
        client.takeScreenshot(TestScreenshotOptions.of("practice_"+photo).disableCounterPrefix());
        photo=null;
    }

    @Override protected boolean followAtSpeed(){
        view("practice",14.48,3.32,5.36,20,3.27,5.46);
        int id=club[0].getId(),other=club[1].getId();
        for(int tick=0;tick<960 && follow==0;tick+=2){
            server(this::observe);
            if(start!=0 && !bothSaw)client.runOnClient(mc->{
                if(mc.level.getEntity(id) instanceof SectMember a && mc.level.getEntity(other) instanceof SectMember b
                        && a.matchStart()==start && b.matchStart()==start && a.sparring().observed(a)!=null
                        && b.sparring().observed(b)!=null && a.sparring().ground(a)!=FencingGround.FLAT
                        && a.sparring().observed(a).answered() && b.sparring().observed(b).answered()){
                    check(a.sparring().observed(a).turn()==b.sparring().observed(b).turn(),"two client reads");
                    bothSaw=true;
                }
            });
            photo();
            if(follow==0)client.waitTicks(2);
        }
        check(follow>0 && elevated && bothSaw,"missing contact or rematch "+seen+" "+elevated+" "+bothSaw);
        var beam=world.getServer().computeOnServer(s->{
            var a=club[0];
            var mark=a.post(SectRole.Period.DRILL);
            var toward=club[1].post(SectRole.Period.DRILL).subtract(mark);
            var p=mark.offset(Integer.signum(toward.getX()),2,Integer.signum(toward.getZ()));
            check(level.getBlockState(p).isAir(),"beam in use");
            level.setBlock(p,Blocks.OAK_LOG.defaultBlockState(),3);
            return p;
        });
        client.waitTicks(5);
        server(()->{
            pairs();
            for(int i=0;i<2;i++){
                var a=club[i];
                check(a.matchStart()==0 && a.sparring().rounds()==prior+1,"blade through the ceiling");
                check(a.duty()==SectDuty.WATCH,"unsafe solo follow-through");
            }
            note("stop");
            System.out.println("PARTNER DONE "+seen+" teacher "+coach+" pupil "+learner+" elevated "+elevated+
                " stopped "+club[0].sparring().lastStop());
        });
        photo();
        server(()->level.removeBlock(beam,false));
        return true;
    }
}
