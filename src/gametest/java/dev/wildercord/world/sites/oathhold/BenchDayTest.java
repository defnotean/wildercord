package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** A whole daylight cycle, with no intervening time commands, movement
 * instructions, audience spawns, assigned UUIDs or staged conversations.
 * The scene is a reconstruction on fresh ground, not a player's save. */
public final class BenchDayTest extends BenchViewTest {
    private int nearest,observations;
    private int stamp;
    private final Map<UUID,Vec3> seen=new HashMap<>();
    private final Map<UUID,Double> walked=new HashMap<>();
    private final List<Number> tickMs=new ArrayList<>(),people=new ArrayList<>();
    private final List<Number> frameMs=new ArrayList<>(),heapMb=new ArrayList<>(),rx=new ArrayList<>(),tx=new ArrayList<>();
    private final Map<String,Integer> calls=new TreeMap<>();
    private String line;
    private int lines,sequence;
    private long start;

    private static long heap(){return Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();}
    private static long gc(){
        return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();
    }
    private static long cpu(){
        return ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os?
            os.getProcessCpuTime():0;
    }
    private long disk(){
        return world.getServer().computeOnServer(server->{
            server.saveEverything(true,true,false);
            try(var files=Files.walk(server.getWorldPath(LevelResource.ROOT))){
                return files.filter(Files::isRegularFile).mapToLong(f->f.toFile().length()).sum();
            }catch(java.io.IOException e){throw new AssertionError(e);}
        });
    }
    private static String summary(List<Number> data,double unit){
        var sorted=data.stream().mapToDouble(x->x.doubleValue()/unit).sorted().toArray();
        if(sorted.length==0)return "-";
        return String.format(Locale.ROOT,"%.3f/%.3f/%.3f",sorted[sorted.length/2],
            sorted[(int)(sorted.length*.95)],sorted[sorted.length-1]);
    }

    private void survey(){
        var p=user();
        check(p.getVehicle() instanceof StreetSeat,"visitor forced off at "+level.getGameTime());
        var s=level.getServer();
        long[] ring=s.getTickTimesNanos();
        int now=s.getTickCount();
        for(int i=Math.max(stamp,now-ring.length);i<now;i++)tickMs.add(ring[i%ring.length]);
        if(stamp!=0 && now-stamp>ring.length)System.out.println("SEAT skipped "+(now-stamp-ring.length)+" ticks");
        stamp=now;
        var eye=p.getEyePosition();
        var look=p.getViewVector(1);
        var row=new ArrayList<String>();
        var near=level.getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(42));
        people.add(near.size());
        for(var who:near){
            var ray=who.getEyePosition().subtract(eye);
            if(ray.lengthSqr()>27*27 || look.dot(ray.normalize())<.768 || !p.hasLineOfSight(who))continue;
            var uid=who.getUUID();
            var was=seen.put(uid,who.position());
            if(was!=null)walked.merge(uid,Math.min(3,was.distanceTo(who.position())),Double::sum);
            row.add(who.getName().getString()+" | "+who.getId()+" "+who.activity()+
                " "+who.blockPosition().toShortString()+" "+
                (who.doorstep()!=0?"at door":who.spectator()!=0?"audience":who.guardCue()!=0?"watch":""));
        }
        observations++;
        if(!row.isEmpty())nearest++;
        System.out.println("SEAT view "+(now-start)+" "+level.getOverworldClockTime()+" "+near.size()+" "+row);
    }

    private void monitor(StreetSoundRoll roll){
        long t=System.nanoTime();
        boolean capture=roll.enabled() && t>=nextVideo;
        if(capture){
            roll.throttle();
            nextVideo=t+55_000_000L;
        }
        client.waitTicks(1);
        client.runOnClient(mc->{
            var wire=mc.getConnection().getConnection();
            frameMs.add(mc.getFrameTimeNs());
            rx.add(wire.getAverageReceivedPackets());tx.add(wire.getAverageSentPackets());
            heapMb.add(heap());
            var text=StreetVoices.remark();
            if(!Objects.equals(line,text)){
                if(text!=null && !text.isEmpty()){
                    System.out.println("SEAT line "+(mc.level.getGameTime()-start)+" "+text);
                    lines++;
                }
                line=text;
            }
            if(capture)roll.render(mc,"bench_"+(++sequence),Long.toString(mc.level.getGameTime()));
        });
    }
    private long nextVideo;

    @Override protected void record(){
        time(1980);
        approach(MARKET,92);
        sit(false);
        var prev=client.computeOnClient(mc->mc.gui.hud.isHidden());
        SoundEventListener listen=(clip,set,reach)->calls.merge(clip.getIdentifier().toString(),1,Integer::sum);
        long bytes=disk();
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.getSoundManager().addListener(listen);
        });
        try(var roll=new StreetSoundRoll(client,true)){
            frame("before");
            world.getServer().runCommand("gamerule advance_time true");
            server(()->start=stamp=level.getServer().getTickCount());
            long began=System.nanoTime(),initialCpu=cpu(),initialGc=gc();
            long next=0;
            int minute=0;
            for(int i=0;;i++){
                monitor(roll);
                long elapsed=System.nanoTime()-began;
                if(elapsed>=next || i%40==0){
                    server(this::survey);
                    next=elapsed+980_000_000L;
                    check(elapsed<3_600_000_000_000L,"ticking too slowly "+stamp);
                    if(elapsed>=1_200_000_000_000L && stamp-start>=24000)break;
                }
                if(elapsed>(minute+1)*60_000_000_000L)frame("minute_"+(++minute));
            }
            String channels=client.computeOnClient(mc->mc.getSoundManager().getChannelDebugString());
            System.out.printf(Locale.ROOT,"SEAT total seconds=%.3f ticks=%d cpuSeconds=%.3f gcMs=%d "+
                "frameMs=%s tickMs=%s rx=%s tx=%s citizens42=%s heapMiB=%s audio=%s channels=%s "+
                "unique=%d moved=%d seen=%d/%d remarks=%d frames=%d%n",
                (System.nanoTime()-began)/1e9,stamp-start,(cpu()-initialCpu)/1e9,gc()-initialGc,
                summary(frameMs,1e6),summary(tickMs,1e6),summary(rx,1),summary(tx,1),summary(people,1),
                summary(heapMb,1048576),calls,channels,seen.size(),
                walked.values().stream().filter(d->d>2).count(),nearest,observations,lines,sequence);
            frame("after");
            check(seen.size()>=3 && observations>800,"no street");
        }finally{
            client.runOnClient(mc->{
                mc.getSoundManager().removeListener(listen);
                if(mc.gui.hud.isHidden()!=prev)mc.gui.hud.toggle();
            });
        }
        System.out.println("SEAT disk "+bytes+" "+disk());
    }
}
