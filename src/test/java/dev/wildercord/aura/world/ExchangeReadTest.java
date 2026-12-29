package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.ExchangeRead.*;
import static org.junit.jupiter.api.Assertions.*;

class ExchangeReadTest {
    @Test void identicalPressureIsNotTheSameExperience(){
        var senior=new Student(89,92,62,72,46,62,35,17,0,false,0);
        var novice=new Student(22,77,56,32,68,34,19,2,0,true,0);
        var spent=new Student(80,24,65,59,64,32,3,15,0,false,0);
        var even=new Grip(.60,1.5,.52,.73,-.7);
        var tired=read(senior,spent,even,even,1,1,0);
        assertEquals(Turn.RESET,tired.turn());
        assertTrue(tired.early());
        var a=read(senior,novice,even,even,-1,2,0);
        var b=read(novice,senior,even,even,-1,2,0);
        assertTrue(a.firstWins());
        assertFalse(b.firstWins());
        assertNotEquals(a.turn(),b.turn());
        var reaching=new Grip(.91,1.36,.96,.87,-.2);
        assertEquals(Turn.LET_PASS,read(novice,senior,reaching,even,1,1,0).turn());
        var floor=new Grip(.68,.98,.43,.61,.4);
        assertEquals(Turn.RISE,read(senior,novice,even,floor,-1,5,0).turn());
    }
    @Test void catchAndSlidePrecedeTheBranch(){
        int tries=0;
        for(int id=0;id<16;id++)for(int seat:new int[]{12,14})for(int i=0;i<12;i++){
            int code=OPEN|FencingPass.deal(id,i,72,seat,64,49)|((i&3)<<23);
            var original=new FencingPass(id,seat,code);
            var start=original.beats();
            int cross=start.indexOf(start.stream().filter(b->b.cue()==FencingPass.Cue.CROSS).findFirst().orElseThrow());
            var ends=new HashSet<java.util.List<FencingPass.Beat>>();
            for(Turn turn:turns)if(turn!=Turn.UNDECIDED){
                var change=new Decision(turn,(i&1)==0,i%5==4);
                int chosen=change.apply(code);
                assertEquals(turn,turn(chosen));
                assertEquals(code>>23&3,chosen>>23&3);
                assertFalse(SectCompany.lesson(chosen));
                var pass=new FencingPass(id,seat,chosen);
                assertEquals(original.leader(),pass.leader());
                assertEquals(change.firstWins(),pass.winner()==pass.leader());
                assertTrue(pass.answered());
                assertEquals(start.subList(0,cross+3),pass.beats().subList(0,cross+3));
                assertTrue(ends.add(pass.beats()));
                assertTrue(pass.duration()<280);
                assertFalse(after(turn,true,true).isEmpty());
                tries++;
            }
        }
        assertEquals(2688,tries);
    }
    @Test void reachTimingAndFooting(){
        int contacts=0;
        for(int id=0;id<16;id++)for(int seat:new int[]{12,14})for(int i=0;i<12;i++){
            int code=OPEN|FencingPass.deal(id,i,123,seat,i*9,100-i*9);
            for(Turn turn:turns)if(turn!=Turn.UNDECIDED){
                var pass=new FencingPass(id,seat,new Decision(turn,i%4<2,i>=6).apply(code));
                String key=id+" mark "+seat+" code "+code+" turn "+turn+" lesson "+pass.style();
                for(var beat:pass.beats())if(beat.cue()==FencingPass.Cue.CROSS){
                    for(boolean lead:new boolean[]{true,false}){
                        int who=lead?pass.leader():pass.leader()^1;
                        var pose=grip(pass,beat.tick(),lead,SectCast.at(who).height,SwordMesh.practice(id,(who&1)+2));
                        if(pose==null)fail("grip "+key+" "+beat.tick()+" student "+who);
                        contacts++;
                    }
                }
                for(float t=0;t<pass.duration();t+=.5F){
                    var m=pass.sample(t);
                    if(Math.hypot(m.x(true)+m.x(false),m.z(true)+m.z(false))<=15)fail("feet "+key+" at "+t);
                    for(boolean lead:new boolean[]{true,false}){
                        int who=lead?pass.leader():pass.leader()^1;
                        var steel=SwordMesh.practice(id,(who&1)+2);
                        var actor=FighterRig.pose(m,lead,SectCast.at(who).height,steel,false);
                        if(m.from().meet()!=null && (m.bound() || m.since()==0)){
                            float h=SectCast.at(who).height;
                            var p=FighterRig.crossing(m.from().meet(),m,lead,h);
                            if(m.bound())p.lerp(FighterRig.crossing(m.to().meet(),m,lead,h),m.amount());
                            float d=actor.weapon().getTranslation(new org.joml.Vector3f()).distance(p);
                            var hit=actor.weapon().transformPosition(steel.centerline(d));
                            if(d<=4 || d>=steel.reach() || hit.distance(p)>.022F)
                                fail("bind "+key+" at "+t+" student "+who+" gap "+hit.distance(p));
                        }
                        if(!actor.weapon().isFinite() || steel.lowest(actor.weapon())<-.02F)fail("floor "+key+" at "+t);
                    }
                }
            }
        }
        assertTrue(contacts>=17000);
    }
    @Test void bladeContactAndBodySoundsAreSeparate(){
        assertEquals(FenceSound.Cut.SHIELD,FenceSound.meet(true,1,.3,1));
        assertEquals(FenceSound.Cut.TAP,FenceSound.meet(false,.15,.9,1));
        assertEquals(FenceSound.Cut.STOP,FenceSound.meet(false,.95,.82,1.2));
        assertEquals(FenceSound.Cut.GLANCE,FenceSound.meet(false,.95,.32,1.2));
        var loaded=new HashSet<String>();
        for(var cue:FenceSound.Cut.values())assertTrue(loaded.add(cue.event));
        assertEquals(19,loaded.size());
    }
}
