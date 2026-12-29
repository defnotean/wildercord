package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.SillFolk;
import java.util.HashMap;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeakingPoseTest {
    @Test void theDancerOnlyUnclenchesAfterSheTriesTheBraid(){
        var tryIt=Speech.get("tyne/hand");
        var first=SpeakingPose.frame(tryIt,tryIt.duration()/2,true,0,0,6);
        var worked=Speech.get("tyne/thumb");
        var now=SpeakingPose.frame(worked,worked.duration()*4/5,true,0,0,6);
        assertTrue(now.worry()<first.worry()-.4 && now.joy()>first.joy()+.5);
        var pink=Speech.get("nash/pink");
        var hit=SpeakingPose.frame(pink,pink.duration()/10,true,0,0,7);
        var smile=SpeakingPose.frame(pink,pink.duration()*3/4,true,0,0,7);
        assertTrue(hit.tired()>.7 && smile.joy()>.6 && smile.anger()==0);
    }
    @Test void losingTheSilkAndGettingTheTurnAreDifferentPerformances(){
        var stop=Speech.get("willow/no");
        var turn=Speech.get("willow/ready");
        var lost=SpeakingPose.frame(stop,stop.duration()/3,true,0,0,23);
        var relief=SpeakingPose.frame(turn,turn.duration()/2,true,0,0,23);
        assertTrue(lost.worry()>.8 && lost.joy()<0 && lost.roll()<0);
        assertTrue(relief.joy()>.88 && relief.worry()<.15);
        assertEquals(SpeakingPose.Action.REACH,lost.action());
        assertEquals(SpeakingPose.Action.LAUGH,relief.action());
    }
    @Test void theSecondLightIsReliefAndTheLostPocketStillHurtsBehindTheJoke(){
        var anger=Speech.get("alix/shoe");
        var clash=SpeakingPose.frame(anger,anger.duration()/2,true,0,0,3);
        assertTrue(clash.anger()>.62 && clash.joy()<0);
        var reaction=SpeakingPose.frame(anger,anger.duration()*3/4,false,0,0,2);
        assertTrue(reaction.worry()>.66 && reaction.anger()<clash.anger()/2);
        assertEquals(Speech.Mouth.CLOSED,reaction.mouth());
        var one=Speech.get("alix/one");
        var two=Speech.get("alix/two");
        var cautious=SpeakingPose.frame(one,one.duration()*3/4,true,0,0,3);
        var home=SpeakingPose.frame(two,two.duration()*3/4,true,0,0,3);
        assertTrue(home.joy()>cautious.joy()+.3);
        assertEquals(SpeakingPose.Action.THANK,home.action());
        var loss=Speech.get("leonid/cut");
        var memory=SpeakingPose.frame(loss,loss.duration()*3/4,true,0,0,2);
        assertTrue(memory.worry()>.3 && memory.joy()>.56);
    }
    @Test void theKeeperRelaxesAfterTheBellAndDropsHerGazeAtTheDoor(){
        var breath=Speech.get("pella/well");
        var start=SpeakingPose.frame(breath,320,true,0,0,12);
        var relief=SpeakingPose.frame(breath,breath.duration()-417,true,0,0,12);
        assertTrue(relief.joy()>start.joy()+.45 && start.worry()>relief.worry()+.4);
        var memory=Speech.get("pella/door");
        var later=SpeakingPose.frame(memory,memory.duration()-410,true,0,0,12);
        assertTrue(later.down()<-.59 && later.worry()>.67 && later.joy()<.18);
        var warning=SpeakingPose.frame(Speech.get("pella/vow"),1630,true,0,0,12);
        assertTrue(warning.anger()>.32 && warning.joy()<0);
        assertTrue(later.head(new Quaternionf()).isFinite());
    }
    @Test void everyPhoneDrivesOnlyItsOwnActorAtNormalAndSlowSpeed(){
        int closures=0,frames=0;
        for(var line:Speech.all().values()){
            int role=line.key().startsWith("esme")?12:line.key().startsWith("hua")?11:10;
            var maker=SillFolk.get(role);
            for(int ms=-30;ms<=line.duration()+90;ms+=13){
                var active=SpeakingPose.frame(line,ms,true,17,-11,role);
                var student=SpeakingPose.frame(line,ms,false,-23,24,role+1);
                assertEquals(line.mouth(ms),active.mouth());
                assertEquals(Speech.Mouth.CLOSED,student.mouth());
                if(ms<0 || ms>=line.duration())assertEquals(0,active.mouth().open());
                if(ms%39==0){
                    var body=LampHands.at(maker,ms*.02,35,.94F,false,.74,.214).perform(active,1);
                    for(var q:body.joints().values())assertTrue(q.isFinite());
                    for(int side:new int[]{1,-1}){
                        var at=body.spine().transform(new org.joml.Vector3f(6.25F*side,9.85F,.12F)).add(0,11.4F+body.lift(),0);
                        assertTrue(at.distance(body.hand(side))<8.692);
                    }
                }
                if(active.mouth().open()==0)closures++;
                frames++;
            }
        }
        assertTrue(closures>370 && frames>7400);
    }
    @Test void ruanXiaKeepsHerGoodHandOnTheOtherCuffAcrossTheSpokenPause(){
        for(var key:new String[]{"cuff/crack","cuff/flinch","cuff/trust","cuff/stranger","cuff/wrap"}){
            var line=Speech.get(key);
            assertNotNull(line);
            boolean wrapped=key.equals("cuff/wrap");
            for(int ms=0;ms<line.duration();ms+=29){
                var pose=SpeakingPose.frame(line,ms,true,27,-4,13);
                var spine=pose.spine(new Quaternionf().rotateZ(.03F));
                var links=new HashMap<String,Quaternionf>();
                double tug=.54+(pose.cue()-.54)*pose.mix();
                AtTheStone.support(links,spine,tug,wrapped);
                var right=wrist(1,spine,links);
                var left=wrist(-1,spine,links);
                var palm=new Quaternionf(spine).mul(links.get("arm_left")).mul(links.get("fore_left"))
                    .mul(links.get("hand_left"));
                var pad=new Vector3f(.22F,-1.34F,.02F).rotate(palm).add(left).sub(right)
                    .rotate(new Quaternionf(spine).conjugate());
                assertTrue(pad.x>-.7 && pad.x<1.1 && pad.y>-.99 && pad.y<.98,
                    ()->key+" slipping off "+pad);
                assertTrue(-pad.z>.98 && -pad.z<2.08,()->key+" outside cuff "+pad);
                assertTrue(left.distance(right)>1.48 && left.distance(right)<2.36);
                assertTrue(links.get("linen_cuff_l").isFinite());
            }
        }
    }
    private static Vector3f wrist(int s,Quaternionf spine,HashMap<String,Quaternionf> links){
        String k=s>0?"right":"left";
        var arm=new Quaternionf(spine).mul(links.get("arm_"+k));
        return new Vector3f(4.03F*s,9.26F,.12F).rotate(spine)
            .add(new Vector3f(0,-5.03F,-.12F).rotate(arm))
            .add(new Vector3f(0,-4.85F,-.24F).rotate(arm.mul(links.get("fore_"+k))));
    }
    @Test void sleeveTugAndWorriedListenerUseTheRealPause(){
        var finger=Speech.get("hua/finger");
        assertNotNull(finger);
        var face=SpeakingPose.frame(finger,863,true,0,0,11);
        assertTrue(face.aside()>.78 && face.worry()>.48 && face.joy()>.55);
        assertEquals(Speech.Mouth.CLOSED,face.mouth());
        assertEquals(SpeakingPose.Action.COVER,face.action());
        assertEquals(SpeakingPose.Action.LISTEN,SpeakingPose.frame(finger,2481,false,0,0,12).action());
        var late=SpeakingPose.frame(finger,2813,true,0,0,11);
        assertTrue(late.worry()>face.worry() && late.joy()<.04);
    }
}
