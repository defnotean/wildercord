package dev.wildercord.world.sites;

import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.*;
import java.util.function.Consumer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import static net.minecraft.world.level.block.Blocks.*;

/** Reconstruction camera for a single city district. All drawings are the
 * real production builders, clipped in 16x16 sections. The megacity test
 * covers actual terrain, city origin, population and world generation. */
abstract class OathholdWalk extends BuildingGallery {
    @Override protected int fieldOfView(){return 67;}
    @Override protected int distance(){return 11;}
    @Override protected int delay(boolean initial){return initial?174:43;}

    protected final void place(String title,int x0,int z0,int x1,int z1,Consumer<OathholdCanvas> block){
        square(title,1);
        client.runOnClient(mc->mc.options.broadcastOptions());
        client.waitTicks(4);
        server(()->{
            level.getServer().getPlayerList().setViewDistance(distance());
            level.getServer().getPlayerList().getPlayers().getFirst().teleportTo(
                level,(x0+x1)/2,190,z1,java.util.Set.of(),180,0,false);
            for(int x=x0>>4;x<=x1>>4;x++)for(int z=z0>>4;z<=z1>>4;z++){
                level.getChunk(x,z);
                var clip=new BoundingBox(x*16,145,z*16,x*16+15,302,z*16+15);
                var c=new OathholdCanvas(level,clip,0,169,0,RandomSource.create(101));
                c.clear(-1,0,-7,1,9,-7);
                c.fill(x0,-1,z0,x1,0,z1,OathholdCanvas.STONE_BRICKS);
                if(z0<=-42 && z1>=-218){
                    c.fill(-184,15,-218,184,16,-42,OathholdCanvas.POLISHED_ANDESITE);
                }
                block.accept(c);
            }
        });
    }

    protected final void loaded(int x,int y,int z){
        var target=net.minecraft.core.BlockPos.containing(pos(x,y,z));
        for(int turn=0;turn<24;turn++){
            if(client.computeOnClient(mc->mc.level.hasChunkAt(target) && !mc.level.getBlockState(target).isAir())){
                client.waitTicks(22);
                return;
            }
            client.waitTicks(6);
        }
        throw new AssertionError("Missing district geometry at "+target);
    }

    protected final void highCity(OathholdCanvas c){
        OathholdFortifications.build(c);
        OathholdGreatHall.build(c);
        OathholdAcropolisHalls.build(c);
    }
}

public final class SovereignWalkTest extends OathholdWalk {
    @Override protected void record(){
        place("palace",-63,-212,63,8,this::highCity);
        server(()->{
            check(at(0,26,-191).is(WOOL.red()),"marshals seat");
            check(at(0,17,-110).is(LECTERN),"charter");
            for(int sign:new int[]{-1,1})check(at(sign*8,25,-191).is(CHEST),"treasure");
            for(int z=-10;z>=-166;z--){
                int y=0;
                while(y<=16 && !at(2,y+1,z).isAir())y++;
                check(y<=16 && !at(2,y,z).isAir() && at(2,y+2,z).isAir(),"route at z "+z+" y "+y);
            }
        });
        view("sun",0,35,2,0,55,-90);
        loaded(0,116,-132);
        view("radiance",0,48,-1,0,59,-85);
        view("first",0,4,-8,0,40,-93);
        view("vigils",2,19,-46,0,40,-78);
        view("profile",54,60,-31,0,40,-96);
        view("banquet",0,20,-97,0,33,-166);
        loaded(0,46,-203);
        view("nave",1,22,-133,0,35,-190);
        view("gallery",14,34,-128,-12,29,-150);
        view("seat",0,25,-176,0,32,-193);
        time(18000);
        view("night",0,30,-138,0,32,-188);
        view("crown",0,61,-21,0,68,-106);
    }
}
