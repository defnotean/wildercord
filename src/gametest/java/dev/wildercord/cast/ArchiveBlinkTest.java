package dev.wildercord.cast;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Give the Archivist a dry cave beyond a sealed wall, a pillar
 * right where it would land, then a gap through the floor. */
public final class ArchiveBlinkTest extends BuildingGallery {
    private Archivist boss;
    private void column(int x,int z){
        for(int i=0;i<7;i++)level.setBlockAndUpdate(new BlockPos(x,169+i,z),Blocks.DEEPSLATE_TILES.defaultBlockState());
    }
    private void at(double x,double z){
        var pos=new Vec3(x+.5,169,z+.5);
        check(boss.position().distanceTo(pos)<.009,"expected "+pos+" got "+boss.position());
        check(level.noCollision(boss,boss.getBoundingBox()) && !level.noCollision(boss.getBoundingBox().move(0,-.1,0)),
            "supported "+pos);
        System.out.println("ARCHIVE safe blink "+boss.position());
    }
    @Override protected void record(){
        square("ink_wall",19);
        time(12177);
        server(()->{
            for(int i=-10;i<=10;i++)column(13,i);
            column(-11,0);
            // Wipe a shaft through the stage and the inner fallback.
            for(int z=3;z<=12;z++)for(int x=-1;x<=1;x++)
                for(int y=160;y<169;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
            boss=Archivist.rise(level,new BlockPos(0,169,0));
            check(boss!=null,"the Archivist rises");
            boss.setNoAi(true);
            var cave=new Vec3(17.5,169,.5);
            var old=CastEngine.ground(level,cave.add(0,3,0));
            check(cave.distanceTo(old)<.001 && level.noCollision(boss,boss.getDimensions(boss.getPose()).makeBoundingBox(old)),
                "the old collision check must allow the cave");
            boss.blink(level,cave);
            at(11,0);
        });
        view("dome",3.65,4.12,-5.6,11,1.17,0);
        server(()->{
            boss.blink(level,new Vec3(-17.5,169,.5));
            at(-5.5,0);
        });
        view("pillar",-1.02,3.12,-4.26,-5.5,1.18,0);
        server(()->{
            boss.blink(level,new Vec3(.5,169,11.5));
            at(-5.5,0);
            boss.blink(level,new Vec3(.5,198,-5.5));
            at(0,-6);
        });
        view("safe",2.74,2.71,-1.63,0,1.13,-6);
        server(()->boss.discard());
    }
}
