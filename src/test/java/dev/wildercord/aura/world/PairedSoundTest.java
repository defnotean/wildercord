package dev.wildercord.aura.world;

import java.util.EnumSet;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.FenceSound.Cut;
import static dev.wildercord.aura.world.FencingPass.Cue;
import static org.junit.jupiter.api.Assertions.*;

class PairedSoundTest {
    /** Peak 5 ms frame of each local take, in game ticks at normal
     * playback speed. Test all takes. The sound engine chooses the file. */
    private static final double[] SWING={2.90,2.90,3.40};
    private static final double[] CUT={3.80,3.40};
    private static final double[] THRUST={3.30};
    private static final double[] RISE={6.50,5.10};
    private static double[] peaks(Cut cut){
        return switch(cut){
            case SWING -> SWING;
            case CUT -> CUT;
            case THRUST -> THRUST;
            case RISE -> RISE;
            default -> throw new AssertionError("contact clip for air "+cut);
        };
    }

    @Test void everyTurnUsesTheMovingPupilsClockIncludingTheEarlierEscape(){
        var kinds=EnumSet.noneOf(Cut.class);
        int passes=0,strokes=0,replies=0,escaped=0,slides=0,pressure=0;
        double old=0,actual=0,worst=0,maxMean=0;
        for(int school=0;school<MastersRules.SCHOOLS;school++)for(int style=0;style<12;style++)
            for(var answer:ExchangeRead.Turn.values())for(int trial=0;trial<4;trial++){
                int ability=switch(trial){case 0 -> 0;case 3 -> 100; default -> 38;};
                int peer=switch(trial){case 0 -> 100;case 3 -> 100; default -> 76;};
                int code=ExchangeRead.OPEN|style|(trial%2==0?16:0)|(ability<<7)|(peer<<14)|(trial<<21);
                code=new ExchangeRead.Decision(answer,trial<2,trial==1).apply(code);
                var pass=new FencingPass(school,12,code);
                passes++;
                int previous=-1,binds=0;
                for(var a:pass.beats()){
                    if(a.tick()==previous)fail("zero-length key");
                    previous=a.tick();
                    if(a.cue()!=Cue.LOCK)binds=0;
                    if(a.tick()==pass.duration())break;
                    var first=pass.sample(a.tick());
                    int until=first.to().tick();
                    boolean wind=a.meet()==null && (first.to().cue()==Cue.MISS || first.to().cue()==Cue.CROSS);
                    int count=0;
                    for(int t=a.tick();t<until;t++){
                        var m=pass.sample(t);
                        var scrape=FenceSound.sliding(pass,m);
                        if(scrape!=null){
                            assertTrue(m.bound() && m.since()==1);
                            assertEquals(Cue.LOCK,m.to().cue());
                            assertTrue(scrape==Cut.PRESSURE || scrape==Cut.BIND);
                            assertEquals(1,++binds,"repeated scrape on one bind");
                            slides++;
                            if(scrape==Cut.PRESSURE)pressure++;
                        }
                        var note=FenceSound.air(m,school,school);
                        if(note==null)continue;
                        count++;
                        strokes++;
                        assertTrue(wind);
                        assertEquals(m.initiator(),note.lead());
                        assertTrue(t<m.intentTime());
                        assertTrue(note.gain()>=.18 && note.gain()<=.52);
                        assertTrue(note.rate()>=.74F && note.rate()<=1.26F);
                        if(!note.lead())replies++;
                        if(m.to().cue()==Cue.MISS){
                            assertTrue(m.intentTime()<until);
                            escaped++;
                        }
                        kinds.add(note.cut());
                        double sum=0;
                        for(double delay:peaks(note.cut())){
                            double error=Math.abs(t+delay/note.rate()-m.intentTime());
                            sum+=error;
                            worst=Math.max(worst,error);
                        }
                        double mean=sum/peaks(note.cut()).length;
                        maxMean=Math.max(maxMean,mean);
                        actual+=mean;
                        // Previous paired drill always started at end-2,
                        // even for an earlier slip or a counterattack.
                        var pose=m.end(m.initiator()).pose();
                        Cut prior=pose==GuardPose.LUNGE?Cut.THRUST:pose==GuardPose.RISE?Cut.RISE:
                            pose==GuardPose.DROP || FenceSound.speed(m.from(),m.to())>.98?Cut.CUT:Cut.SWING;
                        double rate=1.08/(1.14-.15*m.control(true));
                        for(double delay:peaks(prior))
                            old+=Math.abs(until-2+delay/rate-m.intentTime())/peaks(prior).length;
                    }
                    assertEquals(wind?1:0,count);
                }
            }
        System.out.printf(java.util.Locale.ROOT,
            "PAIRED %d passes %d strokes %d counter-side %d slips %d slides %d pressure  mean error %.3f -> %.3f ticks, worst mean %.3f, worst take %.3f%n",
            passes,strokes,replies,escaped,slides,pressure,old/strokes,actual/strokes,maxMean,worst);
        assertEquals(EnumSet.of(Cut.SWING,Cut.CUT,Cut.THRUST,Cut.RISE),kinds);
        assertTrue(replies>0 && escaped>0 && pressure>0 && pressure<slides);
        assertTrue(actual<old*.45);
        assertTrue(actual/strokes<.54 && maxMean<1.15 && worst<1.95);
    }

    @Test void aDifferentPartnerCannotRetuneTheSameCounter(){
        boolean found=false,distinct=false;
        for(int style=0;style<12;style++){
            int code=style|16|(36<<7)|(79<<14);
            var pass=new FencingPass(0,12,code);
            for(int t=0;t<pass.duration();t++){
                var m=pass.sample(t);
                var note=FenceSound.air(m,1,1);
                if(note==null || note.lead())continue;
                assertEquals(note,FenceSound.air(m,2,1));
                var switched=FenceSound.air(m,1,2);
                if(switched==null || switched.rate()!=note.rate())distinct=true;
                found=true;
            }
        }
        assertTrue(found && distinct,"the counter should use its own school's cadence");
    }
}
