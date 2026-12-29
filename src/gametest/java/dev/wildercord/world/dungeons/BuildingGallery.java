package dev.wildercord.world.dungeons;

import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/**
 * Fast controlled views of the production pieces, over solid ground at
 * several elevations. The six StructureGallery shards independently cover
 * biome selection, placement and naturally generated terrain.
 */
public abstract class BuildingGallery implements FabricClientGameTest {
    protected ServerLevel level;
    protected StructurePiece piece;
    protected ClientGameTestContext client;
    protected TestSingleplayerContext world;
    // A reopened save has a new server and player. Resolve the camera
    // on that session's server thread, even for a familiar gallery.
    private ServerPlayer currentEye(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private int index;
    private String name;
    private boolean first;
    private Vec3 base,east,north;

    protected abstract void record();
    protected int spacing(){return 224;}
    protected int fieldOfView(){return 52;}
    protected int distance(){return 8;}
    protected int delay(boolean initial){return initial?56:22;}

    @Override public final void runTest(ClientGameTestContext c){
        client=c;
        var saved=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        int render=c.computeOnClient(mc->mc.options.renderDistance().get());
        net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save;
        try(var session=c.worldBuilder().create()){
            world=session;
            c.waitTicks(28);
            for(var cmd:List.of("gamerule spawn_mobs false","gamerule advance_time false",
                "gamerule advance_weather false","weather clear","time set 2100"))
                session.getServer().runCommand(cmd);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                currentEye().setGameMode(GameType.SPECTATOR);
            });
            c.runOnClient(mc->{
                mc.getWindow().setWindowed(1280,720);
                mc.options.renderDistance().set(distance());
                mc.options.fov().set(fieldOfView());
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
                mc.resizeGui();
            });
            record();
            save=session.getWorldSave();
        }finally{
            c.runOnClient(mc->{mc.options.renderDistance().set(render);saved.restore(mc);});
        }
        afterClose(save);
    }

    protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){}

    protected final void server(Runnable job){world.getServer().runOnServer(s->job.run());}

    /** Place one building in its own patch of land. Datum is the local
     * height of the ground. Each call to postProcess owns just one chunk. */
    protected final void mount(String label,DungeonPiece site,int datum){
        mount(label,site,datum,Blocks.GRASS_BLOCK);
    }

    protected final void mount(String label,DungeonPiece site,int datum,Block floor){
        mount(label,site,datum,floor,site::localPosition);
    }

    protected final void mount(String label,dev.wildercord.world.sites.ocean.OceanPiece site,int datum){
        mount(label,site,datum,Blocks.SAND,site::localToWorld);
    }

    protected final void mount(String label,dev.wildercord.world.sites.RegionalPiece site,int datum){
        mount(label,site,datum,Blocks.STONE,site::localPosition);
    }

    protected final void mount(String label,dev.wildercord.world.ArchivePiece site,int datum){
        mount(label,site,datum,Blocks.GRASS_BLOCK,site::localPosition);
    }

    @FunctionalInterface private interface Origin {BlockPos at(int x,int y,int z);}
    private void mount(String label,StructurePiece site,int datum,Block floor,Origin anchor){
        name=label;
        first=true;
        server(()->{
            piece=site;
            int x=(index%5)*spacing(),z=(index/5)*spacing();
            index++;
            var zero=anchor.at(0,0,0);
            int grade=grade();
            site.move(x-zero.getX(),grade-datum-zero.getY(),z-zero.getZ());
            base=Vec3.atBottomCenterOf(anchor.at(0,0,0));
            east=Vec3.atBottomCenterOf(anchor.at(1,0,0)).subtract(base);
            north=Vec3.atBottomCenterOf(anchor.at(0,0,1)).subtract(base);
            var bounds=site.getBoundingBox();
            var center=bounds.getCenter();
            currentEye().teleportTo(level,center.getX(),bounds.maxY()+10,center.getZ(),Set.<Relative>of(),0,60,false);
            terrain(bounds,grade,floor);
            place(site);
            verify();
            System.out.println("BUILDING "+name+" "+bounds);
        });
    }

    protected int grade(){return 168;}
    protected void terrain(BoundingBox bounds,int grade,Block floor){
        for(int a=bounds.minX()-26;a<=bounds.maxX()+26;a++){
            for(int b=bounds.minZ()-26;b<=bounds.maxZ()+26;b++){
                level.setBlock(new BlockPos(a,grade,b),floor.defaultBlockState(),2);
            }
        }
    }

    /** A neutral daylight studio for moving inhabitants, in real chunks. */
    private boolean sightlineCheck;

    protected final void square(String label,int half){
        square(label,half,-7);
    }

    /** The second row is ten blocks behind the first. A backdrop
     * between the camera and either sitter invalidates that portrait. */
    protected final void twoRows(String label,int half){
        sightlineCheck=true;
        square(label,half,-14);
    }

    private void square(String label,int half,int back){
        name=label;
        first=true;
        server(()->{
            base=new Vec3(.5,169,.5);
            east=new Vec3(1,0,0);
            north=new Vec3(0,0,1);
            currentEye().teleportTo(level,0,172,9,Set.<Relative>of(),180,10,false);
            for(int x=-half;x<=half;x++)for(int z=-14;z<=14;z++){
                boolean beam=z==back && Math.floorMod(x,6)==3;
                level.setBlock(new BlockPos(x,168,z),(z%5==0?Blocks.SMOOTH_STONE:Blocks.POLISHED_ANDESITE).defaultBlockState(),2);
                if(z!=back)continue;
                for(int i=0;i<9;i++){
                    Block b=sightlineCheck?Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.LIGHT_GRAY):
                        beam || i==0 || i==6?Blocks.STRIPPED_DARK_OAK_LOG:Blocks.CALCITE;
                    level.setBlock(new BlockPos(x,169+i,z),b.defaultBlockState(),2);
                }
            }
        });
    }

    protected void verify(){}

    protected final void place(StructurePiece site){
        BoundingBox box=site.getBoundingBox();
        for(int x=box.minX()>>4;x<=box.maxX()>>4;x++)for(int z=box.minZ()>>4;z<=box.maxZ()>>4;z++){
            level.getChunk(x,z);
            var clip=new BoundingBox(x*16,level.getMinY()+1,z*16,x*16+15,level.getMaxY(),z*16+15);
            site.postProcess(level,level.structureManager(),level.getChunkSource().getGenerator(),RandomSource.create(37),
                clip,new ChunkPos(x,z),box.getCenter());
        }
    }

    protected final Vec3 pos(double x,double y,double z){return base.add(east.scale(x)).add(north.scale(z)).add(0,y,0);}
    protected final BlockState at(int x,int y,int z){return level.getBlockState(BlockPos.containing(pos(x,y,z)));}

    protected final void view(String angle,double x,double y,double z,double tx,double ty,double tz){
        Vec3 from=pos(x,y,z);
        Vec3 look=pos(tx,ty,tz).subtract(from);
        float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        server(()->{
            var eye=currentEye();
            eye.teleportTo(level,from.x,from.y-eye.getEyeHeight(),from.z,Set.<Relative>of(),yaw,pitch,false);
        });
        client.waitTicks(delay(first));
        first=false;
        if(sightlineCheck){
            client.runOnClient(mc->{
                var camera=mc.player.getEyePosition();
                var target=pos(tx,ty,tz);
                check(camera.distanceToSqr(from)<.08,"camera has not arrived "+angle+" "+camera+" "+from);
                var hit=mc.level.clip(new net.minecraft.world.level.ClipContext(camera,target,
                    net.minecraft.world.level.ClipContext.Block.VISUAL,
                    net.minecraft.world.level.ClipContext.Fluid.NONE,mc.player));
                check(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS ||
                    hit.getLocation().distanceToSqr(target)<.055,"blocked portrait "+angle+" "+hit.getBlockPos());
            });
        }
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("build_"+name+"_"+angle).disableCounterPrefix());
    }

    protected final void time(int tick){
        world.getServer().runCommand("time set "+tick);
        client.waitTicks(7);
    }

    protected final void check(boolean ok,String message){
        if(!ok)throw new AssertionError(name+" "+message);
    }
}
