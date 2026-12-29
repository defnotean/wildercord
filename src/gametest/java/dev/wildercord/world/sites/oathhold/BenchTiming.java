package dev.wildercord.world.sites.oathhold;

import com.mojang.blaze3d.platform.FramerateLimitTracker.FramerateThrottleReason;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;
import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

/** Timing for the bench fixture only. Fabric's singleplayer test barrier
 * synchronizes wall progress to the client's tick loop. An idle cap can
 * therefore make a cheap integrated server tick take 100 ms to arrive. */
final class BenchTiming {
    private final EnumMap<FramerateThrottleReason,Integer> throttle=new EnumMap<>(FramerateThrottleReason.class);
    private final EnumMap<CityHours.Task,Integer> duty=new EnumMap<>(CityHours.Task.class);
    private final List<Number> submit=new ArrayList<>(),queue=new ArrayList<>(),wait=new ArrayList<>();
    private final EnumMap<CityHours.Task,Integer> recovering=new EnumMap<>(CityHours.Task.class);
    private Map<UUID,Vec3> previous=new HashMap<>(),current=new HashMap<>();
    private int samples,near,active,stuck,asleep,compared,moved,index,advanced;
    private int outside,missing,occupied,available;
    private long polling,elapsed;

    void configure(Minecraft mc,boolean recording){
        var policy=mc.options.inactivityFpsLimit();
        var old=policy.get();
        // Preserve the minimized-window throttle and the user's FPS and
        // VSync limits. A control run may keep the original AFK policy.
        if(!Boolean.getBoolean("wildercord.bench.keepIdle"))policy.set(InactivityFpsLimit.MINIMIZED);
        System.out.println(String.format(Locale.ROOT,"SEAT pacing idle=%s->%s fps=%s vsync=%s render=%s simulation=%s "+
            "capture=%s limiter=%s",old,policy.get(),mc.options.framerateLimit().get(),
            mc.options.enableVsync().get(),mc.options.renderDistance().get(),mc.options.simulationDistance().get(),
            recording,mc.getFramerateLimitTracker().getThrottleReason()));
    }

    // Called from the client task once per observed test tick. Rendering
    // measures submission/readback overhead, not asynchronous JPEG CPU time.
    void frame(Minecraft mc,long queued,long waited){
        var why=mc.getFramerateLimitTracker().getThrottleReason();
        throttle.merge(why,1,Integer::sum);
        if(queued>=0)queue.add(queued);
        wait.add(waited);
    }
    void submitted(long ns){submit.add(ns);}

    /** tickServer stores sample N at N % 100. Read (previous,now] and
     * never fill an overrun with stale or synthetic zero-length ticks. */
    static void ticks(List<Number> out,long[] ring,int previous,int now){
        for(int i=Math.max(previous,now-ring.length);i<now;i++)out.add(ring[Math.floorMod(i+1,ring.length)]);
    }
    void observe(OathholdCitizen citizen){
        near++;
        duty.merge(citizen.activity(),1,Integer::sum);
        if(citizen.isSleeping())asleep++;
        var nav=citizen.getNavigation();
        if(!nav.isDone())active++;
        if(nav.isStuck())stuck++;
        // AlongTheStreet moves bodies directly. Velocity can be zero
        // throughout a walk. Compare only consecutive observed positions.
        Vec3 prior=previous.get(citizen.getUUID());
        Vec3 at=citizen.position();
        current.put(citizen.getUUID(),at);
        if(prior!=null){
            compared++;
            if(prior.distanceToSqr(at)>.1*.1)moved++;
        }
        if(citizen.activity()!=CityHours.Task.RECOVER)return;
        var day=citizen.day();
        var level=citizen.level();
        recovering.merge(day.goal(),1,Integer::sum);
        if(day.hours()==null || day.home()==null || !day.hours().sleeping(level.getOverworldClockTime()))return;
        var head=day.home().bed(citizen.workplace());
        var foot=head.relative(day.home().head.getOpposite());
        var chunks=level.getChunkSource();
        if(!chunks.hasChunk(head.getX()>>4,head.getZ()>>4) || !chunks.hasChunk(foot.getX()>>4,foot.getZ()>>4)){
            outside++;return;
        }
        var a=level.getBlockState(head);
        var b=level.getBlockState(foot);
        if(!(a.getBlock() instanceof BedBlock) || !b.is(a.getBlock())
            || a.getValue(BedBlock.PART)!=BedPart.HEAD || b.getValue(BedBlock.PART)!=BedPart.FOOT
            || a.getValue(BedBlock.FACING)!=day.home().head || b.getValue(BedBlock.FACING)!=day.home().head)missing++;
        else if(a.getValue(BedBlock.OCCUPIED))occupied++;
        else available++;
    }
    void surveyed(long ns,int ticks){
        samples++;polling+=ns;advanced+=ticks;
        previous.clear();
        var old=previous;
        previous=current;
        current=old;
    }

    /** Report on a survey boundary. Path counts are current navigation
     * observations, not counts or costs of searches already completed. */
    void report(long now,List<Number> ticks,boolean last){
        if((!last && now-elapsed<60_000_000_000L) || samples==0 || now<=elapsed)return;
        double seconds=(now-elapsed)/1e9;
        var costs=ticks.subList(index,ticks.size());
        System.out.println(String.format(Locale.ROOT,"SEAT interval sec=%.3f through=%.3f elapsedTicks=%d sampledTicks=%d wallTPS=%.2f "+
            "tickMs=%s over50=%d waitTickMs=%s captureMs=%s writerWaitMs=%s captures=%d "+
            "surveyTotalMs=%.3f idle=%s surveys=%d citizenSamples=%d displaced=%d/%d navigating=%d "+
            "stuck=%d sleeping=%d tasks=%s recoveryPlans=%s restingBed[unloaded,invalid,occupied,free]=%d,%d,%d,%d",seconds,now/1e9,advanced,costs.size(),advanced/seconds,
            BenchDayTest.summary(costs,1e6),costs.stream().filter(n->n.longValue()>50_000_000L).count(),
            BenchDayTest.summary(wait,1e6),BenchDayTest.summary(submit,1e6),BenchDayTest.summary(queue,1e6),
            submit.size(),polling/1e6,throttle,samples,near,moved,compared,active,stuck,asleep,duty,
            recovering,outside,missing,occupied,available));
        elapsed=now;
        index=ticks.size();
        samples=near=active=stuck=asleep=compared=moved=advanced=0;
        outside=missing=occupied=available=0;
        recovering.clear();
        polling=0;
        throttle.clear();
        duty.clear();
        submit.clear();
        queue.clear();
        wait.clear();
    }
}
