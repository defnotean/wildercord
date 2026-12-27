package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Bring the camera around the choir, first and last light, within
 * tracking distance of all the people on both sides of each window. */
public class LampWalkTest extends ANewDay {
    private final HashSet<Integer> met=new HashSet<>();
    @Override protected int distance(){return 10;}
    protected void loft(){
        place("loft",0,-224,192,-35,c->{
            highCity(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(5330);
        view("paper",14.03,18.59,-52.31,56,20.46,-52.5);
        loaded(50,16,-53);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,144);
    }
    private void roll(int x,int z){
        server(()->{
            for(var f:LoftFolk.ALL){
                var post=f.post();
                int a=post.lx(),b=post.lz();
                if(abs(x-a)>61 || abs(z-b)>61)continue;
                var near=level.getEntitiesOfClass(OathholdCitizen.class,
                    AABB.ofSize(pos(a,17,b),27,9,27),c->c.lamplighter()==f);
                check(near.size()==1,"lamp "+f.name()+" at "+a+","+b+" x"+near.size());
                check(near.getFirst().getName().getString().contains(f.name()),"identity "+f);
                check(!at(a,16,b).isAir() && at(a,17,b).isAir() && at(a,18,b).isAir(),"foot "+a+","+b);
                met.add(f.id());
            }
        });
    }
    protected void nave(){
        view("aisle",150.37,18.59,-95.52,150.31,23.73,-144.1);
        loaded(150,16,-129);
        view("reader",151.45,18.816,-139.866,156,18.351,-139);
        view("organ",150.52,18.97,-153.04,150.33,23.63,-188.83);
    }
    @Override protected void record(){
        loft();
        roll(40,-53);
        view("dye",65.488,18.51,-51.732,92,18.84,-52);
        view("stairs",139.04,18.737,-51.292,166,18.754,-57.15);
        roll(139,-51);
        view("twin",150.62,18.613,-58.461,150.41,31.748,-86.123);
        view("top",155.65,36.243,-76.913,155.49,17,-56.1);
        view("cloister",181.211,18.639,-72.46,181.2,19.863,-124);
        view("panels",181.279,18.589,-154,181.56,19.177,-196);
        roll(181,-154);
        view("sky",174.27,18.517,-209.413,121,21.317,-209.925);
        view("plants",104.11,18.694,-209.31,94.11,20.98,-213.1);
        roll(97,-207);
        view("west",42.716,18.748,-158.31,42.4,19.27,-100.16);
        roll(42,-158);
        view("frames",115.62,18.596,-143.416,114.56,20.539,-85.627);
        roll(115,-143);
        time(15075);
        view("flowers",150.26,18.714,-62.46,150.632,23.762,-91.47);
        view("lamps",181.438,18.91,-92.325,181.62,19.746,-146.23);
        nave();
        roll(150,-153);
        check(met.size()==96,"lamps "+met.size());
        var voice=LoftFolk.get(95);
        meet(voice.name(),"night_bearer",c->c.lamplighter()==voice);
        pick(0);
        picture("night_moth");
        pick(0);
        leave();
        System.out.println("LOFT found all 96 artisans and heard a lamp bearer");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,266);
            client.waitTicks(69);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var near=p.level().getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(34),
                    c->c.lamplighter()==LoftFolk.get(95));
                check(near.size()==1,"lost lamp bearer");
                check(near.getFirst().getName().getString().contains(LoftFolk.get(95).name()),"lost name");
                System.out.println("LOFT bearer and office retained");
            });
        }
    }
}
