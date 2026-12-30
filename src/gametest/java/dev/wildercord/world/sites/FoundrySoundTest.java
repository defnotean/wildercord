package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.BellFoundry;
import dev.wildercord.world.sites.oathhold.BellHouse;
import dev.wildercord.world.sites.oathhold.CityHours;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

/** Listen to the real founder and the real suspended bell. Removing one
 * mount in this disposable district must also remove the sound, even
 * though the worker is still here and goes on making the same stroke. */
public final class FoundrySoundTest extends CrewWalkTest {
    private static final BellHouse HOUSE=BellHouse.WREN;
    private static final BellFoundry MAKER=BellFoundry.ALL.stream()
        .filter(f->f.house()==HOUSE && f.job()==BellFoundry.Role.FOUNDER).findFirst().orElseThrow();
    private record Toll(long at,String key,Vec3 source,float pitch){}
    private final List<Toll> heard=new CopyOnWriteArrayList<>();
    private int frame;
    private java.util.UUID founder;
    @Override protected int delay(boolean first){return first?50:10;}
    @Override protected int distance(){return 5;}

    private boolean ready(Minecraft mc){
        var at=pos(HOUSE.x(-5),1,HOUSE.z);
        return !mc.level.getEntitiesOfClass(OathholdCitizen.class,new AABB(at,at).inflate(3),
            a->a.founder()==MAKER && a.isAlive() && a.lighting() && !a.offDuty()
                && a.activity()==CityHours.Task.DUTY).isEmpty();
    }
    private void contact(StreetSoundRoll film,String part){
        client.waitFor(mc->{
            double beat=MAKER.beat(mc.level.getGameTime());
            return (beat>=192 && beat<=196 || beat>=371 && beat<=375) && ready(mc);
        },MAKER.period()*2+40);
        heard.clear();
        boolean working=false;
        for(int i=0;i<56;i++){
            String file=String.format(Locale.ROOT,"bronze_%04d",frame++);
            boolean stroke=client.computeOnClient(mc->{
                long t=mc.level.getGameTime();
                double beat=MAKER.beat(t);
                if(film.enabled())film.render(mc,file,part+" "+t+" "+beat);
                // The full contact pose holds for several frames, even
                // if recording occasionally misses a rendered tick.
                return MAKER.tap(t)==1 && ready(mc);
            });
            working|=stroke;
            if(film.enabled())film.throttle();
            client.waitTicks(1);
        }
        System.out.println("BRONZE "+part+" "+MAKER.name()+" working "+working+" heard "+heard);
        check(working,"no working founder in the contact pose");
    }
    @Override protected void record(){
        int x=HOUSE.x(0),z=HOUSE.z,s=HOUSE.side;
        street("soundbow",x-18,z-18,x+18,z+18,true);
        time(3406);
        view("arch",x-.631*s,2.456,z+1.276*s,x-5.149*s,2.887,z-.757*s);
        loaded(HOUSE.x(-4),1,z);
        var mount=BlockPos.containing(pos(HOUSE.x(-6),5,z));
        client.waitFor(mc->mc.level.getBlockState(mount).is(GOLD_BLOCK) && ready(mc),MAKER.period()+110);
        server(()->{
            var local=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mount).inflate(11),
                c->c.founder()==MAKER && c.isAlive());
            check(local.size()==1,"expected one founder "+local);
            founder=local.getFirst().getUUID();
        });
        SoundEventListener ear=(clip,set,volume)->{
            var id=clip.getIdentifier();
            if(!id.getNamespace().equals("wildercord") ||
                    !List.of("house_toll","house_hall_toll","house_behind_toll").contains(id.getPath()))return;
            heard.add(new Toll(Minecraft.getInstance().level.getGameTime(),id.getPath(),
                new Vec3(clip.getX(),clip.getY(),clip.getZ()),clip.getPitch()));
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            contact(film,"hung");
            // The street can be busy enough for a nearer accent to win
            // this beat. Wait for an actual second strike, never replay it.
            if(heard.isEmpty())contact(film,"hung_again");
            check(heard.size()==1,"expected a single sound at the bell "+heard);
            var toll=heard.getFirst();
            double beat=MAKER.beat(toll.at);
            check(beat==216 || beat==395,"late bell "+toll);
            check(toll.source.distanceTo(pos(HOUSE.x(-6),3.94,z))<.03,"misplaced bell "+toll);
            check(Math.abs(toll.pitch-1.091F)<.001,"wrong house "+toll);
            server(()->level.setBlock(mount,AIR.defaultBlockState(),2));
            client.waitFor(mc->mc.level.getBlockState(mount).isAir(),80);
            contact(film,"unmounted");
            check(heard.isEmpty(),"bell without its mount "+heard);
        }finally{
            client.runOnClient(mc->mc.getSoundManager().removeListener(ear));
        }
    }

    @Override protected void afterClose(TestWorldSave world){
        var mount=BlockPos.containing(pos(HOUSE.x(-6),5,HOUSE.z));
        try(var again=world.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && ready(mc),MAKER.period()+220);
            again.getServer().runOnServer(s->{
                var saved=s.overworld();
                check(saved.getEntity(founder) instanceof OathholdCitizen worker && worker.founder()==MAKER
                    && worker.isAlive(),"missing Wren founder "+founder);
                check(saved.getBlockState(mount).isAir(),"mount regenerated");
            });
            System.out.println("BRONZE reopened "+MAKER.name()+" "+founder+" at the open mount");
        }
    }
}
