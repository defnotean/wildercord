package dev.wildercord.aura.world;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PracticeBreakTest {
    @Test void discardTheRecordOnlyAfterTheFinalWholeTick(){
        assertFalse(PracticeBreak.retains(-1));
        for(int tick=0;tick<PracticeBreak.END;tick++)assertTrue(PracticeBreak.retains(tick));
        assertFalse(PracticeBreak.retains(PracticeBreak.END));
        assertFalse(PracticeBreak.retains(Long.MAX_VALUE));
    }
    @Test void thePoseCanSettleOnlyAfterTheBladeHasBeenChecked(){
        float blend=0,away=0;
        for(float age=-1;age<=14;age+=.125F){
            assertTrue(PracticeBreak.settle(age)>=blend);
            assertTrue(PracticeBreak.sheathe(age)>=away);
            blend=PracticeBreak.settle(age);
            away=PracticeBreak.sheathe(age);
            if(blend>0)assertEquals(1,away);
            if(age<=0)assertEquals(0,away);
            if(age>=PracticeBreak.END)assertEquals(1,blend);
        }
        assertEquals(0,PracticeBreak.plant(0));
        assertEquals(1,PracticeBreak.plant(3));
    }

    private static Vector3f palm(FighterRig.Pose pose){
        var fitted=FencerFit.school(pose.joints());
        var j=fitted.angles();
        var spine=j.get("body");
        var upper=new Quaternionf(spine).mul(j.get("arm_right"));
        return new Vector3f(4.03F,9.26F,.12F)
            .add(fitted.shifts().getOrDefault("arm_right",new Vector3f()))
            .rotate(spine).add(0,14.18F+pose.lift(),0)
            .add(new Vector3f(0,-5.03F,-.12F).rotate(upper))
            .add(new Vector3f(0,-4.85F,-.24F).rotate(upper.mul(j.get("fore_right"))));
    }

    @Test void aCheckedEdgeOnlyWithdrawsAndBothFeetStayOnTheLastAcceptedFrame(){
        int checks=0,drawn=0;
        float wrist=0,side=0;
        for(int school=0;school<16;school++)for(int first:new int[]{12,14}){
            int code=ExchangeRead.OPEN|ExchangeRead.Turn.LET_PASS.ordinal()<<25|16|42<<7|82<<14;
            var pass=new FencingPass(school,first,code);
            for(var key:pass.beats()){
                if(key.cue()!=FencingPass.Cue.MISS && key.cue()!=FencingPass.Cue.CROSS)continue;
                for(boolean lead:new boolean[]{true,false})for(float age:new float[]{0,.5F,2.5F}){
                    int seat=first+(lead?0:1);
                    var blade=SwordMesh.practice(school,2+(seat&1));
                    var last=FighterRig.pose(pass.sample(key.tick()-age),lead,SectCast.at(seat).height,blade,true);
                    var initial=new Matrix4f(last.weapon());
                    var flat=initial.transformDirection(new Vector3f(0,0,1));
                    var grip=initial.getTranslation(new Vector3f());
                    var point=initial.transformPosition(blade.centerline(blade.reach()));
                    float previous=0;
                    assertSame(last,PracticeBreak.check(last,blade,0));
                    for(float t=.25F;t<=5;t+=.25F){
                        var stop=PracticeBreak.check(last,blade,t);
                        assertTrue(stop.weapon().isFinite());
                        assertEquals(last.lift(),stop.lift());
                        assertEquals(last.joints().get("leg_right"),stop.joints().get("leg_right"));
                        assertEquals(last.joints().get("leg_left"),stop.joints().get("leg_left"));
                        assertTrue(blade.lowest(stop.weapon())>=-.021F);
                        var hand=stop.weapon().getTranslation(new Vector3f());
                        wrist=Math.max(wrist,palm(stop).distance(hand));
                        var pull=hand.sub(grip);
                        var tip=stop.weapon().transformPosition(blade.centerline(blade.reach())).sub(point);
                        assertEquals(0,pull.distance(tip),.001,"turned after the stop");
                        float back=pull.dot(flat);
                        assertTrue(back>=previous-.0001F && back<5.51F);
                        side=Math.max(side,pull.fma(-back,flat).length());
                        previous=back;
                        checks++;
                    }
                    assertEquals(initial,last.weapon(),"altered prior pose");
                    if(previous>1)drawn++;
                }
            }
        }
        System.out.println("CHECKED "+checks+" frames "+drawn+" visible withdrawals, palm "+wrist+" lateral "+side);
        assertTrue(checks>15000 && drawn>500);
        assertTrue(wrist<.015F && side<.001F);
    }
}
