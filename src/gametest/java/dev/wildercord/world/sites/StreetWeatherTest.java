package dev.wildercord.world.sites;

import dev.wildercord.client.oathhold.HearTheStreet;
import dev.wildercord.folk.RoadHand;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** A real client sound listener and real block swaps. The canopy has
 * no workers. A single stationary post is added after enclosing the
 * shop to isolate the visible work loop from the villager's commute. */
public final class StreetWeatherTest extends FourTradesTest {
    private final List<String> heard=new CopyOnWriteArrayList<>();
    private int frame,worker;
    @Override protected int distance(){return 5;}
    private BlockPos block(int x,int y,int z){return BlockPos.containing(pos(x,y,z));}
    private void put(int x,int y,int z,BlockState s){level.setBlock(block(x,y,z),s,2);}
    private void path(String label,double y,int z,String expected){
        client.runOnClient(mc->{
            var value=HearTheStreet.acoustic(mc.getCameraEntity(),pos(0,y,z),"house_file");
            System.out.println("WEATHER path "+label+" "+value);
            check(value.equals(expected),label+" expected "+expected+" got "+value);
        });
    }
    private void listen(StreetSoundRoll film,String part,String cue,int ticks){
        heard.clear();
        if(!film.enabled())client.waitTicks(ticks);
        else for(int n=0;n<ticks;n++){
            String id=String.format(Locale.ROOT,"weather_%04d",frame++);
            client.runOnClient(mc->film.render(mc,id,part+" "+mc.level.getGameTime()));
            film.throttle();
            client.waitTicks(1);
        }
        System.out.println("WEATHER "+part+" "+ticks+" "+heard);
        if(cue.isEmpty())check(heard.isEmpty(),part+" unexpected sounds "+heard);
        else check(!heard.isEmpty() && heard.size()<=3 && heard.stream().allMatch(cue::equals),
            part+" expected "+cue+" got "+heard);
    }

    @Override protected void record(){
        square("weather",16);
        world.getServer().runCommand("fillbiome -12 164 -12 12 182 12 minecraft:plains");
        server(()->{
            var leaf=OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
            for(int x=-7;x<=7;x++)for(int z=-5;z<=8;z++)put(x,4,z,leaf);
            for(int x:new int[]{-6,6})for(int z:new int[]{-4,6})for(int y=0;y<4;y++)
                put(x,y,z,OAK_LOG.defaultBlockState());
        });
        view("canopy",0,1.62,1,0,3.1,-4);
        var sky=block(0,5,1);
        client.waitFor(mc->mc.level.getBlockState(sky.below()).is(OAK_LEAVES),80);
        SoundEventListener ear=(clip,set,volume)->{
            var id=clip.getIdentifier();
            if(!id.getNamespace().equals("wildercord") || !id.getPath().startsWith("house_"))return;
            heard.add(id.getPath());
            System.out.println("WEATHER cue "+id+" "+clip.getVolume()+" "+clip.getX()+" "+clip.getY()+" "+clip.getZ());
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            path("tree",1.12,-2,"house_file");
            listen(film,"canopy","house_leaf",196);
            world.getServer().runCommand("weather rain");
            client.waitFor(mc->mc.level.isRainingAt(sky),220);
            view("showers",0,1.62,1,4,2.7,7);
            listen(film,"rain","house_drop",173);

            server(()->{
                for(int x=-7;x<=7;x++)for(int z=-5;z<=8;z++)put(x,3,z,GLASS.defaultBlockState());
                for(int x=-7;x<=7;x++)for(int z:new int[]{-4,5})for(int y=0;y<3;y++)
                    put(x,y,z,y==1 && Math.abs(x)>1?GLASS.defaultBlockState():STONE_BRICKS.defaultBlockState());
                for(int x:new int[]{-3,3})put(x,2,-3,SEA_LANTERN.defaultBlockState());
            });
            view("closed",0,1.62,1,0,1.31,-2);
            client.waitFor(mc->mc.level.getBlockState(sky.below(2)).is(GLASS),80);
            path("shop",1.12,-2,"house_hall_file");
            listen(film,"behind_glass","",119);
            var hatch=OAK_TRAPDOOR.defaultBlockState();
            server(()->put(0,2,1,hatch));
            client.waitFor(mc->mc.level.getBlockState(block(0,2,1)).equals(hatch),56);
            path("thin_floor",2.72,1,"");
            server(()->put(0,2,1,hatch.setValue(TrapDoorBlock.OPEN,true)));
            client.waitFor(mc->mc.level.getBlockState(block(0,2,1)).getValue(TrapDoorBlock.OPEN),56);
            path("open_hatch",2.72,1,"house_hall_file");
            server(()->{
                put(0,2,1,AIR.defaultBlockState());
                put(0,1,0,GLASS_PANE.defaultBlockState());
            });
            client.waitFor(mc->mc.level.getBlockState(block(0,1,0)).is(GLASS_PANE),56);
            path("pane",1.12,-2,"house_behind_file");
            server(()->put(0,1,-1,GLASS_PANE.defaultBlockState()));
            client.waitFor(mc->mc.level.getBlockState(block(0,1,-1)).is(GLASS_PANE),56);
            path("two_panes",1.12,-2,"");
            server(()->{
                put(0,1,0,AIR.defaultBlockState());
                put(0,1,-1,AIR.defaultBlockState());
                var at=block(0,0,-2);
                RoadHand.BEEKEEPER.place(level,new BoundingBox(at),at);
                var keeper=level.getEntitiesOfClass(Villager.class,new AABB(at)).getFirst();
                keeper.setNoAi(true);
                worker=keeper.getId();
            });
            client.waitFor(mc->mc.level.getEntity(worker) instanceof Villager v
                && RoadHand.look(v)==RoadHand.BEEKEEPER,96);
            view("smoker",0,1.62,1,0,1.17,-2);
            listen(film,"bellows","house_hall_bellows",184);
            server(()->level.getEntity(worker).discard());
            client.waitFor(mc->mc.level.getEntity(worker)==null,80);
            listen(film,"after_close","",108);
        }finally{
            client.runOnClient(mc->mc.getSoundManager().removeListener(ear));
        }
    }
}
