package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import net.minecraft.world.entity.Display.BlockDisplay;
import static net.minecraft.world.level.block.Blocks.*;

public final class BeaconWalkTest extends FleetWalk {
    private void walk(int x,int z,int turn,int flights){
        var route=new CityFootpath(level,169,x-19,z-60,x+19,z+26).from(x,1,turn==1?0:-215);
        int top=1+9*flights;
        book(x,2,z-2*turn,2);
        route.near(x,1,z-2*turn);
        book(x+2*turn,top+1,z-8*turn,2);
        route.near(x+2*turn,top,z-8*turn);
        if(turn==1){
            book(x,38,z+2,2);
            route.near(x,37,z+2);
        }
        for(int i=0;i<flights;i++)for(int a=-4;a<=4;a++){
            int u=switch(i%4){case 0->a;case 1->6;case 2->-a;default->-6;};
            int v=switch(i%4){case 0->6;case 1->-a;case 2->-6;default->a;};
            route.steps(x+turn*u,i*9+6+a,z+turn*v);
        }
        int n=0,steps=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx()-x)>13 || Math.abs(p.lz()-z)>(turn==1?14:49))continue;
            steps=Math.max(steps,route.steps(p.lx(),p.ly()-1,p.lz()));
            n++;
        }
        check(n==10,"stations "+x+" "+n);
        int count=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(x-18,0,z-58),pos(x+18,top+7,z+17))).size();
        check(count>=n,"keepers "+x+" "+count);
        System.out.println("BEACON "+x+" steps "+steps+", "+flights+" flights and "+n+" stations");
    }

    private final int[] ids=new int[4];

    private void see(int x,int y,int z){
        var glasses=level.getEntitiesOfClass(BlockDisplay.class,new AABB(pos(x-1,y-1,z-1),pos(x+2,y+2,z+2)),
            d->d.entityTags().stream().anyMatch(t->t.startsWith("wildercord.beacon.")));
        check(glasses.size()==4,"shutters at "+x+" got "+glasses.size());
        for(int i=0;i<4;i++)ids[i]=glasses.get(i).getId();
    }

    private org.joml.Vector3f[] glass(){
        return client.computeOnClient(mc->{
            var result=new org.joml.Vector3f[4];
            for(int i=0;i<4;i++){
                var entity=mc.level.getEntity(ids[i]);
                check(entity instanceof BlockDisplay,"missing lens "+i);
                var t=((BlockDisplay)entity).renderState().transformation().get(1);
                result[i]=t.leftRotation().transform(new org.joml.Vector3f(0,0,1));
            }
            return result;
        });
    }

    private void measure(int x,int y,int z,int dir){
        server(()->see(x,y,z));
        client.waitTicks(15);
        var before=glass();
        client.waitTicks(27);
        var after=glass();
        for(int i=0;i<4;i++){
            var a=before[i];
            var b=after[i];
            check(dir*(a.z*b.x-a.x*b.z)>.04,"direction "+x+" panel "+i+" "+a+" "+b);
            for(int j=0;j<i;j++)
                check(Math.abs(after[j].dot(b))<.03 || after[j].dot(b)<-.98,"panels overlap");
        }
        System.out.println("BEACON "+x+" four shutters turning, direction "+dir);
    }

    @Override protected void record(){
        place("beacons",805,-225,949,36,this::basin);
        server(()->{
            walk(840,-25,1,8);
            walk(928,-158,-1,4);
        });
        view("harbor",924,16,39,841,48,-25);
        loaded(840,89,-25);
        view("sundrop",935,20,19,840,53,-25);
        view("pier",810,7,4,842,7,-21);
        view("entry",838,4,-5,840,5,-25);
        view("glass",841,6,-16,840,6,-32);
        view("spiral",840,32,-27,838,9,-24);
        view("landing",843,40,-17,838,39,-27);
        view("lookout",837,77,-20,836,75,-39);
        view("platform",864,74,-9,835,78,-25);
        view("amber",864,90,-12,840,89,-25);
        measure(840,89,-25,1);
        view("amber_turn",864,90,-12,840,89,-25);
        view("north",858,35,-88,927,36,-158);
        loaded(928,53,-158);
        view("hare",877,13,-208,928,31,-158);
        view("bridge",927,5,-206,927,9,-159);
        view("wheel",917,6,-159,931,6,-156);
        view("harbor_watch",931,41,-162,902,30,-128);
        view("white",908,55,-142,928,53,-158);
        measure(928,53,-158,-1);
        time(18000);
        view("moon",906,55,-143,928,53,-158);
        view("hare_night",875,16,-199,928,35,-158);
        view("fish_light",916,5,-211,928,22,-158);
        view("channel",911,10,-94,836,38,-32);
        view("sundrop_night",860,15,-128,840,49,-25);
        view("lantern",863,90,-12,840,89,-25);
        measure(840,89,-25,1);
        view("other",863,90,-12,840,89,-25);
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            world=again;
            again.getServer().runOnServer(s->level=s.overworld());
            client.waitTicks(64);
            measure(840,89,-25,1);
        }
    }
}
