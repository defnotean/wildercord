package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import net.minecraft.world.entity.Display.BlockDisplay;
import static net.minecraft.world.level.block.Blocks.*;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LeverBlock;

public final class ShipyardWalkTest extends FleetWalk {
    private void walk(){
        var path=new CityFootpath(level,169,590,210,786,259).from(688,1,215);
        for(int s:new int[]{-1,1})for(int y=1;y<=17;y++)
            for(int z=226;z<=228;z++)path.steps(688+s*(47-y),y,z);
        for(int i=0;i<10;i++)for(int z=238;z<=242;z++)path.steps(681+i,17-i,z);
        for(int x:new int[]{624,752}){
            path.steps(x,0,231);
            check(at(x,2,232).is(LEVER),"missing handle at "+x);
        }
        for(var b:new int[][]{{620,0,230},{748,0,230},{667,17,227},{709,7,240},{768,0,241}}){
            book(b[0],b[1]+1,b[2],2);
            path.near(b[0],b[1],b[2]);
        }
        int people=0,far=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(a.lx()<590 || a.lx()>786 || a.lz()<215 || a.lz()>259)continue;
            far=Math.max(far,path.steps(a.lx(),a.ly()-1,a.lz()));
            people++;
        }
        check(people==46,"crew plan "+people);
        var box=new AABB(pos(588,0,210),pos(788,23,262));
        int count=level.getEntitiesOfClass(OathholdCitizen.class,box).size();
        check(count>=people,"crew count "+count);
        System.out.println("YARD "+people+" posts, longest "+far+", five books, 44 steps");
    }

    private void turn(int x){
        server(()->{
            var handle=BlockPos.containing(pos(x,2,232));
            ((LeverBlock)LEVER).pull(at(x,2,232),level,handle,level.getServer().getPlayerList().getPlayers().getFirst());
        });
    }

    private int[] rig(int x,int dir){
        int[] ids=new int[11];
        server(()->{
            var box=new AABB(pos(x-1,24,231),pos(x+1,26,233));
            var group=level.getEntitiesOfClass(BlockDisplay.class,box);
            check(group.size()==ids.length,"parts "+x+" "+group.size());
            for(int i=0;i<ids.length;i++){
                String key="wildercord.yard."+dir+"."+i;
                ids[i]=group.stream().filter(e->e.entityTags().contains(key)).findFirst().orElseThrow().getId();
            }
        });
        return ids;
    }

    private float height(int[] ids){
        return client.computeOnClient(mc->{
            var e=mc.level.getEntity(ids[6]);
            check(e instanceof BlockDisplay,"no sling");
            var t=((BlockDisplay)e).renderState().transformation().get(1);
            return t.translation().y()+4.45F;
        });
    }

    private void height(int[] ids,int target){
        float h=height(ids);
        check(Math.abs(h-target)<.02,"sling height "+h+", wanted "+target);
    }

    @Override protected void record(){
        place("yard",590,184,786,259,this::basin);
        server(this::walk);
        view("shore",688,20,140,688,23,241);
        loaded(624,25,232);
        view("west",585,20,176,620,25,240);
        view("timber",622,5,199,633,20,239);
        view("rig",629,27,210,624,25,232);
        view("handle",625,3,228,624,2,232);
        view("low",689,27,178,689,25,240);
        int[] west=rig(624,1),east=rig(752,-1);
        height(west,0);
        height(east,0);
        turn(624);
        client.waitTicks(39);
        float middle=height(west);
        check(middle>0 && middle<12,"no partial lift "+middle);
        height(east,0);
        client.waitTicks(78);
        height(west,12);
        view("high",689,27,178,689,25,240);
        turn(752);
        client.waitTicks(44);
        float up=height(east);
        check(up>0 && up<12,"other crane "+up);
        turn(752);
        client.waitTicks(84);
        height(east,0);
        height(west,12);
        System.out.println("YARD independent lifts "+middle+" and "+up+" with reversal");
        view("bow",767,7,208,727,13,240);
        view("hull",734,10,197,689,11,240);
        view("pier",616,4,215,649,11,231);
        view("ascent",639,3,225,658,16,227);
        view("frame",691,5,215,689,10,239);
        view("loading",673,20,228,717,21,241);
        view("bench",690,20,235,709,18,241);
        view("hatch",681,20,240,690,11,240);
        view("cabin",694,10,240,709,10,240);
        view("letter",704,10,241,709,9,240);
        view("east",774,4,226,770,7,242);
        view("saw",600,4,238,604,4,246);
        view("beam",731,29,198,750,46,235);
        view("top",717,72,154,685,10,240);
        time(18000);
        view("lit",749,11,184,679,17,240);
        view("night",686,18,155,685,20,240);
    }

    /** Reopening restores the player's own render distance. Approach
     * each machine in turn, then wait for the actual display packets. */
    private int[] revisit(int x,int dir,int expected){
        server(()->level.getServer().getPlayerList().getPlayers().getFirst().teleportTo(
            level,x+.5,194,215.5,java.util.Set.of(),0,0,false));
        client.waitTicks(38);
        loaded(x,25,232);
        int[] ids=rig(x,dir);
        for(int i=0;i<20;i++){
            if(client.computeOnClient(mc->mc.level.getEntity(ids[6]) instanceof BlockDisplay d && d.renderState()!=null)){
                client.waitTicks(8);
                height(ids,expected);
                return ids;
            }
            client.waitTicks(5);
        }
        throw new AssertionError("No client display for "+x);
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            world=again;
            again.getServer().runOnServer(s->level=s.overworld());
            client.waitTicks(40);
            revisit(752,-1,0);
            int[] west=revisit(624,1,12);
            turn(624);
            client.waitTicks(116);
            height(west,0);
            System.out.println("YARD both heights persisted and west lowered after reload");
        }
    }
}
