package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.MasterPressure.Exit.*;
import static org.junit.jupiter.api.Assertions.*;

final class MasterFootworkTest {
    private static final Vec3 HOME=Vec3.ZERO, PUPIL=new Vec3(0,0,3.2);

    private static void cross(MasterFootwork feet,int now,int impact,double stride){
        feet.warn(now,impact,HOME,PUPIL,20);
        for(int t=now+1;t<=impact;t++){
            var step=PUPIL.add(Math.max(0,t+7-impact)*stride,0,0);
            feet.watch(t,step,20);
        }
    }

    private static MasterFootwork witnessed(){
        var feet=new MasterFootwork();
        cross(feet,0,10,.23);
        cross(feet,35,47,-.22);
        cross(feet,70,80,.23);
        cross(feet,119,131,-.24);
        return feet;
    }

    @Test void requireFourCompletedVisibleReactionsThenForget(){
        var feet=new MasterFootwork();
        for(int i=0;i<4;i++){
            assertEquals(UNKNOWN,feet.guess(i*40));
            cross(feet,i*40,i*40+11,i%2==0?.2:-.22);
        }
        assertEquals(RIGHT,feet.guess(148));
        assertEquals(UNKNOWN,feet.guess(130));
        assertEquals(UNKNOWN,feet.guess(242));
        assertEquals(4,feet.counts().turns());
        assertEquals(4,feet.counts().longest());
        assertEquals(0,feet.counts().attempts());
    }

    /** A lateral approach followed by the actual six-block Aura Step.
     * Scheduler.later(0, ...) and later(1, ...) both use the next tick.
     * The first two path segments can therefore arrive together. */
    private static void depart(MasterFootwork feet,int now,int direction,boolean skip){
        feet.warn(now,now+12,HOME,PUPIL,20);
        for(int dt=1;dt<=12;dt++){
            int side=Math.clamp(dt-5,0,4);
            double step=dt<11?0:dt==11 && !skip?4:6;
            feet.watch(now+dt,PUPIL.add(direction*(side*.249+step),0,side*.099),20);
        }
    }

    @Test void readAFootPlantAndTheFollowingAuraStepAsOneDeparture(){
        var feet=new MasterFootwork();
        for(int i=0;i<4;i++){
            assertEquals(UNKNOWN,feet.guess(i*47));
            depart(feet,i*47,(i&1)==0?-1:1,false);
        }
        assertEquals(new MasterFootwork.Counts(4,4,0,0,0),feet.counts());
        assertEquals(LEFT,feet.guess(188));
        feet.proposed(188);
        depart(feet,188,1,false);
        assertEquals(new MasterFootwork.Counts(5,4,1,0,1),feet.counts());
        assertEquals(UNKNOWN,feet.guess(215));
    }

    @Test void jumpingTheEntireStepInOneObservationIsNotALegibleStride(){
        var feet=witnessed();
        depart(feet,160,-1,true);
        assertEquals(UNKNOWN,feet.guess(180));
        assertEquals(4,feet.counts().turns());
    }

    @Test void theNextStepCanConfirmOrBaitACommittedGuess(){
        var feet=witnessed();
        assertEquals(RIGHT,feet.guess(146));
        feet.proposed(146);
        feet.proposed(146);
        cross(feet,146,158,.23);
        assertEquals(LEFT,feet.guess(181));
        feet.proposed(181);
        cross(feet,181,193,.21);
        assertEquals(UNKNOWN,feet.guess(210));
        assertEquals(new MasterFootwork.Counts(6,5,2,1,1),feet.counts());
        var other=new MasterFootwork();
        assertEquals(MasterFootwork.Counts.NONE,other.counts());
        assertEquals(UNKNOWN,other.guess(210));
    }

    @Test void sameSideWalkingBackingOutAndTheMastersOwnTurnAreInsufficient(){
        for(var stride:new double[]{.25,.05,-.25,-.05}){
            var feet=new MasterFootwork();
            for(int i=0;i<10;i++)cross(feet,i*34,i*34+10,stride);
            assertEquals(UNKNOWN,feet.guess(341));
        }
        var feet=witnessed();
        feet.warn(150,162,new Vec3(.1,0,0),PUPIL,20);
        for(int i=1;i<=12;i++)feet.watch(150+i,PUPIL.add(.05*i,0,.15*i),20);
        assertEquals(UNKNOWN,feet.guess(180));
    }

    @Test void gapsHealthChangesOcclusionAndAbandonmentEndTheSequence(){
        for(int reason=0;reason<7;reason++){
            var feet=witnessed();
            feet.warn(145,158,HOME,PUPIL,20);
            assertEquals(UNKNOWN,feet.guess(148),"a cut already started");
            for(int t=146;t<=158;t++){
                if(reason==0 && t==155)continue;
                if(reason==1 && t==154)feet.clear();
                var step=reason==2?PUPIL.add(t*.45,0,0):PUPIL.add(Math.max(0,t-151)*.23,0,0);
                if(reason==3 && t==155)step=PUPIL.add(Double.NaN,0,0);
                if(reason==4 && t==157)feet.warn(t,t+1,HOME,PUPIL,20);
                if(reason==5 && t==153)feet.warn(t,t+7,PUPIL,PUPIL,20);
                feet.watch(t,step,reason==6 && t==153?17:20);
            }
            assertEquals(UNKNOWN,feet.guess(171),"reason "+reason);
        }
    }

    @Test void anActualDirectionChangeIsNecessaryBetweenEarnedGuesses(){
        var feet=witnessed();
        cross(feet,160,171,-.19);
        assertEquals(UNKNOWN,feet.guess(182));
        cross(feet,190,201,.22);
        cross(feet,220,231,-.22);
        assertEquals(UNKNOWN,feet.guess(249));
        cross(feet,259,269,.22);
        assertEquals(LEFT,feet.guess(280));
    }

    @Test void pressureAdjustsOnlyTheNextMarkAndNeverAnAlreadyCoveredLine(){
        for(var style:SchoolReading.values()){
            var book=new MasterPressure();
            var form=SchoolForms.byId(SchoolForms.FIRST+style.ordinal()*4).combo();
            book.observe(0,false,false);
            for(int t=0;t<=145;t++){
                if(t>0)book.observe(t,false,true);
                double stride=t/35%2==0?.23:-.23;
                book.footwork.watch(t,PUPIL.add(Math.max(0,t%35-4)*stride,0,0),20);
                if(t%35==0 && t<=105)book.footwork.warn(t,t+11,HOME,PUPIL,20);
            }
            assertEquals(RIGHT,book.answer(form,145));
            assertEquals(UNKNOWN,book.answer(form,146));
            var advanced=PUPIL.add(2.5,0,0);
            assertSame(advanced,book.anticipate(145,form,HOME,PUPIL,advanced,style,0));
            var opposite=PUPIL.add(-.4,0,0);
            assertSame(opposite,book.anticipate(145,form,HOME,PUPIL,opposite,style,0));
            var mark=book.anticipate(145,form,HOME,PUPIL,PUPIL,style,0);
            assertTrue(mark.x>.5 && mark.distanceTo(PUPIL)<2.39,style.toString());
            assertEquals(1,book.footwork.counts().attempts());
            book.cancel();
            assertEquals(UNKNOWN,book.answer(form,145));
        }
    }
}
