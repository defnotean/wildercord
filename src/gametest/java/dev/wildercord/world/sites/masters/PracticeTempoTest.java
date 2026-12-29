package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.DiscipleForm;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;

/** A real skill change during the approach to a cut. Observe through
 * the ordinary client tracking channel, then reopen the isolated save. */
public final class PracticeTempoTest extends BuildingGallery {
    private record Cycle(int n,int phaseKey,int accent,int grade){
        static Cycle read(SectMember m){
            var s=m.practice(0);
            int phase=Math.round(s.duration()*s.phase());
            return new Cycle(s.duration(),Math.floorMod(phase-m.level().getGameTime(),s.duration()),s.accent(),s.grade());
        }
    }

    private UUID pupil;
    private int id;
    private Cycle old,trained;
    @Override protected int fieldOfView(){return 43;}
    @Override protected int delay(boolean first){return first?39:9;}

    private SectMember actor(){
        if(level.getEntity(pupil) instanceof SectMember m)return m;
        throw new AssertionError("lost pupil "+pupil);
    }

    private void strike(String name){
        int delay=client.computeOnClient(mc->{
            var m=(SectMember)mc.level.getEntity(id);
            var s=m.practice(0);
            float t=s.duration()*(s.form().hit(0)-s.phase());
            return Math.round(t<0?t+s.duration():t);
        });
        if(delay>0)client.waitTicks(delay);
        client.takeScreenshot(TestScreenshotOptions.of("tempo_"+name).disableCounterPrefix());
    }

    private void checkClient(Cycle expected){
        client.waitFor(mc->mc.level.getEntity(id) instanceof SectMember m && m.duty()==SectDuty.DRILL
            && Cycle.read(m).equals(expected),125);
    }

    @Override protected void record(){
        square("tempo",21);
        time(2250);
        server(()->{
            var point=BlockPos.containing(pos(0,0,0));
            var who=SectCast.SPRINTER;
            var m=AuraWorld.SECT_MEMBER.create(level,EntitySpawnReason.STRUCTURE);
            check(m!=null,"no practice pupil");
            m.assign("gale",who.rank,who.ordinal(),who.nameIn(91),0,point,point,point,point);
            check(level.addFreshEntity(m),"spawn failed");
            pupil=m.getUUID();
            id=m.getId();
        });
        view("guard",1.4,1.47,4.87,0,1.02,0);
        server(()->{
            old=Cycle.read(actor());
            check(old.accent>=0,"clock never started");
        });
        checkClient(old);
        strike("first");
        world.getServer().waitFor(s->{
            var stroke=actor().practice(0);
            return stroke.phase()>.24 && stroke.phase()<.62;
        },179);
        server(()->{
            var m=actor();
            var before=m.practice(.5F);
            m.life().improve(1000,level.getGameTime());
            m.updateFitness();
            var after=m.practice(.5F);
            check(DiscipleForm.of(m.person()).grade(m.strength())>before.grade(),"no promotion");
            check(after.equals(before),"retimed ongoing cut "+before+" -> "+after);
            System.out.println("CLOCK first "+old+" time "+level.getGameTime()+" pose "+before.seconds(0));
        });
        client.waitFor(mc->mc.level.getEntity(id) instanceof SectMember m
            && DiscipleForm.of(m.person()).grade(m.strength())>old.grade,18);
        checkClient(old);
        world.getServer().waitFor(s->Cycle.read(actor()).grade>old.grade,174);
        server(()->{
            trained=Cycle.read(actor());
            check(trained.n<old.n,"no faster guard "+old+" -> "+trained);
            check(actor().tickCount<level.getGameTime(),"fixture did not separate age and world clock");
            System.out.println("CLOCK promoted "+trained+" at "+level.getGameTime()+" age "+actor().tickCount);
        });
        checkClient(trained);
        strike("trained");
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitTicks(39);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var m=actor();
                id=m.getId();
                check(Cycle.read(m).equals(trained),"cycle changed across reload "+Cycle.read(m));
                System.out.println("CLOCK rejoined "+trained+" at "+level.getGameTime()+" age "+m.tickCount);
            });
            checkClient(trained);
        }
    }
}
