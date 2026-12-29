package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectRole;
import dev.wildercord.world.sites.oathhold.SillFolk;
import dev.wildercord.world.sites.oathhold.Playbill;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.storage.LevelResource;

/** Two fixed, independent street samples. Server tick duration is sampled from the
 * rolling game history. Frame intervals are sampled on client ticks, not a GPU trace.
 * Packet rates on the local connection are a workload indicator, not WAN bytes. */
public class StreetSurveyTest extends FourTradesTest {
    private final Map<String,Entity> actors=new TreeMap<>();
    private final Map<String,String> facts=new TreeMap<>();
    private static String kind(Object obj){return obj.getClass().getName();}
    private void register(){
        var counts=new TreeMap<String,Integer>();
        var names=new HashSet<String>();
        var places=OathholdPopulation.sampleAllPlannedCitizens();
        for(var p:places){
            var who=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
            names.add(who.givenName());
            counts.merge(p.archetype().id+"|"+who.title(),1,Integer::sum);
        }
        counts.forEach((job,n)->System.out.println("ACTOR-JOB "+job+"|"+n));
        System.out.println("ACTOR-PLACES "+places.size()+" names "+names.size());
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            System.out.println("ACTOR-SCHOOL "+i+"|"+MastersRules.schoolId(i)+"|"+Arrays.toString(SectRole.values()));
        }
        var types=BuiltInRegistries.ENTITY_TYPE;
        for(var type:types){
            var id=types.getKey(type).toString();
            String head=id+"|"+type.getCategory().getName()+"|"+type.canSummon()+"|"+type.getBaseClass().getName();
            try{
                Entity e=id.equals("minecraft:player")?user():type.create(level,EntitySpawnReason.COMMAND);
                if(e==null){
                    facts.put(id,head+"|no factory|||");
                    continue;
                }
                StringJoiner lineage=new StringJoiner(",");
                for(Class<?> parent=e.getClass();parent!=Entity.class;parent=parent.getSuperclass())
                    lineage.add(parent.getName());
                StringJoiner ai=new StringJoiner(",");
                if(e instanceof Mob mob)for(var g:mob.getGoalSelector().getAvailableGoals())
                    ai.add(g.getPriority()+":"+kind(g.getGoal()));
                actors.put(id,e);
                facts.put(id,head+"|"+lineage+"|"+ai+"|"+e.getBbWidth()+"x"+e.getBbHeight()+"|");
            }catch(RuntimeException limited){
                facts.put(id,head+"|requires context "+kind(limited)+"|||");
            }
        }
    }
    private void roster(){
        server(this::register);
        client.runOnClient(mc->{
            var drawers=mc.getEntityRenderDispatcher();
            for(var line:facts.entrySet()){
                var e=actors.get(line.getKey());
                String renderer="-";
                if(e!=null){
                    try{
                        var skin=drawers.getRenderer(e);
                        renderer=skin==null?"missing":kind(skin);
                    }catch(RuntimeException ex){renderer="special "+kind(ex);}
                }
                System.out.println("ACTOR-ROLL "+line.getValue()+renderer);
            }
            System.out.println("ACTOR-END "+facts.size()+" constructed "+actors.size());
        });
        check(actors.size()>100 && actors.keySet().stream().anyMatch(k->k.startsWith("wildercord:")),
            "missing production registry");
        actors.clear();
        facts.clear();
    }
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
    private void sample(String tag){
        long bytes=disk();
        client.waitTicks(106);
        List<Number> frames=new ArrayList<>(),tickMs=new ArrayList<>(),fps=new ArrayList<>(),
            rx=new ArrayList<>(),tx=new ArrayList<>(),residents=new ArrayList<>(),memory=new ArrayList<>();
        Map<String,Integer> calls=new TreeMap<>();
        SoundEventListener record=(clip,set,reach)->calls.merge(clip.getIdentifier().toString(),1,Integer::sum);
        client.runOnClient(mc->mc.getSoundManager().addListener(record));
        long t0=System.nanoTime(),cpu0=cpu(),gc0=gc();
        int[] tick={world.getServer().computeOnServer(s->s.getTickCount())};
        int begin=tick[0];
        try{
            for(int i=0;i<240;i++){
                client.waitTicks(1);
                client.runOnClient(mc->{
                    var connection=mc.getConnection().getConnection();
                    frames.add(mc.getFrameTimeNs());
                    fps.add(mc.getFps());
                    rx.add(connection.getAverageReceivedPackets());
                    tx.add(connection.getAverageSentPackets());
                    memory.add(heap());
                });
                if(i%20==19)server(()->{
                    var s=level.getServer();
                    long[] ring=s.getTickTimesNanos();
                    int now=s.getTickCount();
                    for(int n=Math.max(tick[0],now-ring.length);n<now;n++)tickMs.add(ring[n%ring.length]);
                    tick[0]=now;
                    residents.add(level.getEntitiesOfClass(OathholdCitizen.class,user().getBoundingBox().inflate(48)).size());
                });
            }
        }finally{client.runOnClient(mc->mc.getSoundManager().removeListener(record));}
        double elapsed=(System.nanoTime()-t0)/1e9;
        var debug=client.computeOnClient(mc->mc.getSoundManager().getChannelDebugString());
        System.out.printf(Locale.ROOT,"STREET-READING %s seconds=%.3f ticks=%d cpuSeconds=%.3f gcMs=%d "
                +"frameMs=%s tickMs=%s fps=%s rx=%s tx=%s citizens48=%s heapMiB=%s sounds=%s channels=%s%n",
            tag,elapsed,tick[0]-begin,(cpu()-cpu0)/1e9,gc()-gc0,summary(frames,1e6),summary(tickMs,1e6),
            summary(fps,1),summary(rx,1),summary(tx,1),summary(residents,1),summary(memory,1048576),calls,debug);
        System.out.println("STREET-DISK "+tag+" "+bytes+" "+disk());
        check(frames.size()==240 && tickMs.size()>75 && residents.stream().anyMatch(n->n.intValue()>0),"empty street "+tag);
    }
    @Override protected void record(){
        roster();
        long start=System.nanoTime();
        street("instruments",-208,112,-17,207,true);
        time(3430);
        var h=SillFolk.get(12).friend(1).shop();
        view("counter",h.east(-4.786)-.5,2.62,h.south(3.302)-.5,h.east(-2.92)-.5,2.72,h.south(-.381)-.5);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,371);
        System.out.println("STREET-LOAD west "+(System.nanoTime()-start)/1000000);
        sample("counter");
        view("outside",-166.47,2.62,160.42,-156.5,3.92,160.5);
        sample("outside");
        start=System.nanoTime();
        street("instruments2",48,80,207,207,true);
        time(14248);
        view("evening",142.53,2.62,128.42,152.5,3.92,128.5);
        System.out.println("STREET-LOAD east "+(System.nanoTime()-start)/1000000);
        sample("evening");
    }
    @Override protected void afterClose(TestWorldSave save){}
}
