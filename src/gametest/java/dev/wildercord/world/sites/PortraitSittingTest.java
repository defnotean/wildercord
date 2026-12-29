package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static net.minecraft.world.level.block.Blocks.*;

/** Full body, another moment from an angle, and a view from a pedestrian's eye.
 * Same production rig, skin and work clock as the house. The neutral background
 * and fixed marks are for comparison only. WindowSeatTest visits the real shops. */
public class PortraitSittingTest extends FourTradesTest {
    private static final int[] MODELS={5,11,37,25,13,14,89,4,10,33,6,12,9,24,114};
    @Override protected int fieldOfView(){return 42;}
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?60:9;}
    @Override protected void record(){
        int x=340,z=298;
        var actors=new java.util.UUID[MODELS.length];
        place("sitting",x-43,z-8,x+43,z+15,c->{
            c.fill(x-43,0,z-8,x+43,0,z+15,DEEPSLATE_TILES.defaultBlockState());
            c.fill(x-43,1,z-4,x+43,9,z-4,CONCRETE.black().defaultBlockState());
            for(int i=0;i<MODELS.length;i++){
                var f=SillFolk.get(MODELS[i]);
                check(f.job().ordinal()==i,"wrong job "+f);
                var a=c.spawnCitizen(x+5*(i-7),1,z,f.post().archetype(),2,0);
                if(a==null)continue;
                Sitting.stand(a,f);
                actors[i]=a.getUUID();
                System.out.println("PORTRAIT "+i+" "+f.id()+" "+f.name()+" "+f.job()+" skin="+a.skinTone()+" style="+a.style());
            }
        });
        time(5960);
        view("room",x,3.06,z+10.4,x,2.16,z);
        loaded(x-35,1,z);
        loaded(x+35,1,z);
        world.getServer().waitFor(s->java.util.Arrays.stream(actors).allMatch(id->id!=null &&
            level.getEntity(id) instanceof OathholdCitizen a && a.isAlive()),268);
        // Reacquire from the populated chunks. An unloaded actor instance no
        // longer owns the non-persisted work marker after a chunk reload.
        server(()->{
            for(int i=0;i<actors.length;i++){
                var a=(OathholdCitizen)level.getEntity(actors[i]);
                check(a.atSill()==SillFolk.get(MODELS[i]),"wrong post "+i);
                Sitting.stand(a,a.atSill());
            }
        });
        client.waitTicks(9);
        for(int i=0;i<actors.length;i++){
            int px=x+5*(i-7);
            String ref=String.format(Locale.ROOT,"%02d",i);
            view(ref+"_face",px-1.19,2.31,z+3.137,px,2.11,z);
            final int index=i;
            server(()->{
                var a=(OathholdCitizen)level.getEntity(actors[index]);
                check(a!=null && a.isAlive() && a.lighting() && a.atSill()==SillFolk.get(MODELS[index]),
                    "actor "+ref+" "+a+" working="+(a!=null && a.lighting()));
            });
            view(ref+"_turn",px+1.925,2.26,z+2.688,px,2.11,z);
        }
        for(int i=0;i<MODELS.length;i+=3){
            int px=x+5*(i-6);
            view("street_"+i,px,2.62,z+9.01,px,2.13,z);
        }
    }
    @Override protected void afterClose(TestWorldSave world){}
}
