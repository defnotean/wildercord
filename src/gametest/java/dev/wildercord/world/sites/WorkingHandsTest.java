package dev.wildercord.world.sites;

import dev.wildercord.client.SoundSettingsScreen;
import dev.wildercord.client.oathhold.HearTheStreet;
import dev.wildercord.world.sites.oathhold.*;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.sounds.SoundEventListener;
import static net.minecraft.world.level.block.Blocks.*;

/** Same four real tool animations heard directly, behind a partition,
 * from upstairs, then from the empty workshop. Only the room is staged. */
public final class WorkingHandsTest extends FourTradesTest {
    private final List<String> calls=new CopyOnWriteArrayList<>();
    private int frame;
    private static final int X=318,Z=339;
    private static final int[] POSTS={5,25,37,13};
    private final UUID[] actors=new UUID[POSTS.length];
    @Override protected int fieldOfView(){return 54;}
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?68:11;}

    private void observe(StreetSoundRoll film,int ticks,String part){
        calls.clear();
        for(int n=0;n<ticks;n++){
            if(film.enabled()){
                var id=String.format(Locale.ROOT,"hands_%04d",frame++);
                client.runOnClient(mc->film.render(mc,id,part+" "+mc.level.getGameTime()));
                film.throttle();
            }
            client.waitTicks(1);
        }
        System.out.println("WORKSHOP "+part+" "+ticks+" ticks "+calls);
    }
    private void path(String id,String want){
        client.runOnClient(mc->{
            var dst=pos(X-1,2.01,Z);
            var source=mc.getCameraEntity();
            var heard=HearTheStreet.acoustic(source,dst,"house_file");
            System.out.println("WORKSHOP "+id+" "+source.getEyePosition()+" to "+dst+" "+heard);
            check(want.equals(heard),id+" wrong acoustic path "+heard);
        });
    }
    @Override protected void record(){
        place("hands",X-13,Z-7,X+12,Z+11,c->{
            c.fill(X-9,0,Z-4,X+9,0,Z+9,DEEPSLATE_TILES.defaultBlockState());
            c.fill(X-9,1,Z-4,X+9,6,Z-4,BRICKS.defaultBlockState());
            c.fill(X-9,5,Z-4,X+9,5,Z+9,STONE_BRICKS.defaultBlockState());
            c.fill(X-9,1,Z+5,X+9,4,Z+5,STONE_BRICKS.defaultBlockState());
            c.fill(X-5,5,Z+1,X+4,5,Z+1,SEA_LANTERN.defaultBlockState());
            for(int i=0;i<POSTS.length;i++){
                var f=SillFolk.get(POSTS[i]);
                var a=c.spawnCitizen(X-3+2*i,1,Z,f.post().archetype(),2,0);
                if(a==null)continue;
                Sitting.stand(a,f);
                actors[i]=a.getUUID();
            }
        });
        time(4080);
        view("shop",X,2.62,Z+4.36,X,2.15,Z);
        loaded(X-4,0,Z);
        world.getServer().waitFor(s->java.util.Arrays.stream(actors).allMatch(id->id!=null &&
            level.getEntity(id) instanceof OathholdCitizen a && a.isAlive()),220);
        server(()->{
            for(var id:actors){
                var actor=(OathholdCitizen)level.getEntity(id);
                Sitting.stand(actor,actor.atSill());
            }
        });
        client.waitTicks(21);
        SoundEventListener ear=(clip,set,volume)->{
            String id=clip.getIdentifier().toString();
            if(!id.matches("wildercord:house_(hall_|behind_)?(roll|chip|file|pestle)"))return;
            calls.add(id.substring("wildercord:house_".length()));
            System.out.println("WORKSHOP sound "+id+" "+clip.getVolume()+" "+clip.getX()+" "+clip.getY()+" "+clip.getZ());
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            path("near","house_hall_file");
            observe(film,331,"at_bench");
            check(calls.size()>=4 && calls.stream().distinct().count()>=3 &&
                calls.stream().allMatch(s->s.startsWith("hall_")),"direct "+calls);
            view("partition",X,2.62,Z+7.1,X,2.1,Z);
            path("partition","house_behind_file");
            observe(film,141,"wall");
            check(!calls.isEmpty() && calls.stream().allMatch(s->s.startsWith("behind_")),"wall "+calls);
            view("above",X,7.62,Z+2,X,5,Z);
            path("above","");
            observe(film,87,"floor");
            check(calls.isEmpty(),"through ceiling "+calls);
            server(()->{
                for(UUID id:actors)level.getEntity(id).discard();
            });
            view("empty",X,2.62,Z+4.36,X,2.15,Z);
            client.waitTicks(16);
            observe(film,93,"closed");
            check(calls.isEmpty(),"empty shop "+calls);
        }finally{client.runOnClient(mc->mc.getSoundManager().removeListener(ear));}
        var menu=client.computeOnClient(mc->new SoundSettingsScreen(null));
        client.runOnClient(mc->mc.gui.setScreen(menu));
        try{
            client.waitTicks(6);
            client.runOnClient(mc->{
                var buttons=menu.children().stream().filter(Button.class::isInstance).map(Button.class::cast).toList();
                check(buttons.size()==11,"missing controls "+buttons.size());
                for(var b:buttons)check(b.getX()>=0 && b.getRight()<=menu.width && b.getY()>=0 &&
                    b.getBottom()<=menu.height && !b.getMessage().getString().startsWith("screen.wildercord"),
                    "mix control "+b.getMessage().getString());
            });
            client.takeScreenshot(TestScreenshotOptions.of("hands_sound_settings").disableCounterPrefix());
        }finally{client.runOnClient(mc->menu.onClose());}
    }
    @Override protected void afterClose(TestWorldSave world){}
}
