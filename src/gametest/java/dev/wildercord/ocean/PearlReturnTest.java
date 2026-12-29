package dev.wildercord.ocean;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** Walk a real route, face a closed door, come back to a scent and
 * leave with a shared memory. The same chest is never farmed on login. */
public final class PearlReturnTest extends BuildingGallery {
    private static final BlockPos CHEST=new BlockPos(-8,169,0);
    private static final BlockPos BARREL=new BlockPos(-6,169,-33);
    private ServerPlayer p;
    private PearlPup pup;
    private UUID id,keeper;
    private int eid,visits;
    private long previousTime;
    private Vec3 previous,approach;
    private double peak;
    private PearlCourse pending;
    private LifeHistory learned;

    private void block(int x,int y,int z,Block type){
        level.setBlock(new BlockPos(x,y,z),type.defaultBlockState(),2);
    }
    private void wall(int x,Block type){
        for(int y=169;y<=172;y++)block(x,y,0,type);
    }
    private void look(double x){
        p.teleportTo(level,x,169,.5,Set.of(),90,12,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void channel(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();keeper=p.getUUID();
        for(int x=-27;x<=4;x++){
            for(int z=-2;z<=2;z++)block(x,168,z,Blocks.DARK_PRISMARINE);
            for(int z:new int[]{-1,1})for(int y=169;y<=172;y++)
                block(x,y,z,y==169?Blocks.PRISMARINE_BRICKS:Blocks.GLASS);
        }
        wall(-27,Blocks.PRISMARINE_BRICKS);wall(3,Blocks.PRISMARINE_BRICKS);
        // A real obstacle and gap. The former snap destination is solid.
        wall(-16,Blocks.PRISMARINE_BRICKS);
        for(int x=-11;x<=-8;x++)block(x,168,0,Blocks.AIR);
        block(2,169,2,Blocks.STONE);block(2,170,2,Blocks.STONE);
        block(1,168,2,Blocks.MAGMA_BLOCK);
        block(-4,169,2,Blocks.WATER);
        p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();
        look(.5);
    }
    private void begin(){
        pup=OceanEntities.PEARL_PUP.create(level,EntitySpawnReason.COMMAND);
        check(pup!=null,"pup");
        for(int n=1;n<600;n++){
            var key=new UUID(234_891,n);
            if(Temperament.innate(key,Temperament.Trait.CURIOSITY)>78){
                pup.setUUID(key);break;
            }
        }
        pup.snapTo(-23.5,169,.5,-90,0);pup.setOnGround(true);pup.tame(p);
        check(level.addFreshEntity(pup),"spawn");
        id=pup.getUUID();eid=pup.getId();
        check(!PearlRoute.safe(level,pup,new BlockPos(2,169,2)),"inside a wall");
        check(!PearlRoute.safe(level,pup,new BlockPos(-10,169,0)),"empty shaft");
        check(!PearlRoute.safe(level,pup,new BlockPos(1,169,2)),"magma");
        check(PearlRoute.safe(level,pup,new BlockPos(-4,169,2)),"can swim");
        check(PearlRoute.safe(level,pup,new BlockPos(-20,169,0)),"can walk");
        previous=pup.position();previousTime=level.getGameTime();
        pup.tryToTeleportToOwner();
        check(pup.position().equals(previous) && !pup.shouldTryTeleportToOwner(),"vanilla snap");
    }
    private boolean approach(){
        long now=level.getGameTime();
        Vec3 at=pup.position();
        long ticks=now-previousTime;
        if(ticks>0){
            double speed=at.distanceTo(previous)/ticks;
            peak=Math.max(peak,speed);
            check(speed<1.35,"warped in "+ticks+" ticks from "+previous+" to "+at);
            previous=at;previousTime=now;
        }
        check(at.y>=168.95 && pup.getHealth()==pup.getMaxHealth(),"fall or injury");
        if(at.x>=-15 && at.x< -11)visits|=1;
        if(at.x>=-11 && at.x< -7)visits|=2;
        if(at.x>=-7 && at.x< -4)visits|=4;
        return at.x>=-3.8;
    }
    private void setChest(){
        check(visits==7,"missed a section of the bridge "+visits);
        pup.setOrderedToSit(true);pup.getNavigation().stop();
        check(pup.getX()< -1.45,"missed stop");
        wall(-1,Blocks.GLASS);wall(-9,Blocks.PRISMARINE_BRICKS);
        block(CHEST.getX(),CHEST.getY(),CHEST.getZ(),Blocks.CHEST);
        var box=(ChestBlockEntity)level.getBlockEntity(CHEST);
        check(box!=null,"chest");
        box.setItem(0,new ItemStack(Items.EMERALD,7));box.setChanged();
        System.out.println("PEARL bridge visits="+visits+" peak blocks per observed tick="+peak+" at="+pup.position());
    }
    private void noLoot(){
        var box=(ChestBlockEntity)level.getBlockEntity(CHEST);
        check(box!=null && box.getItem(0).is(Items.EMERALD) && box.getItem(0).getCount()==7,"changed chest");
        check(p.getInventory().countItem(Items.EMERALD)==0,"loot on player");
    }
    private void otherKeeper(){
        // A detached compatibility probe is never added to the level.
        var saved=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,level.registryAccess());
        pup.saveWithoutId(saved);
        var copy=OceanEntities.PEARL_PUP.create(level,EntitySpawnReason.COMMAND);
        check(copy!=null,"probe");
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING,level.registryAccess(),saved.buildResult()));
        check(copy.course().equals(pup.course()),"copy lost route");
        copy.setOwnerReference(EntityReference.of(new UUID(62361,190)));
        check(copy.course().marks().isEmpty() && copy.course().practice()==0,"leaked route");
        copy.setTame(false,true);copy.setOwnerReference(null);
        check(copy.course().marks().isEmpty(),"release");
    }
    @Override protected void record(){
        var server=world.getServer();
        server(this::channel);
        server.waitFor(s->!p.isInvisible(),120);
        server(this::begin);
        client.waitTicks(44);
        server(()->{
            check(pup.getX()< -16 && pup.getY()>=168.95 && pup.getHealth()==pup.getMaxHealth(),"crossed blocked gap");
            previous=pup.position();previousTime=level.getGameTime();
            for(int x=-11;x<=-8;x++)block(x,168,0,Blocks.PRISMARINE);
            wall(-16,Blocks.AIR);
        });
        server.waitFor(s->approach(),390);
        server(this::setChest);
        client.waitTicks(78);
        server(()->{
            check(!pup.isSniffing() && pup.course().marks().isEmpty(),"disobeyed sit");
            approach=pup.position();pup.setOrderedToSit(false);
        });
        client.waitFor(mc->mc.level.getEntity(eid) instanceof PearlPup seal && seal.lure(.5F)>.22F,305);
        client.takeScreenshot(TestScreenshotOptions.of("pearl_lead").disableCounterPrefix());
        server.waitFor(s->pup.distanceToSqr(Vec3.atCenterOf(CHEST))<=4.3
                && pup.position().distanceToSqr(approach)>1.1,115);
        server(()->{
            check(pup.getX()< -5.36,"door clearance");
            wall(-5,Blocks.GLASS);wall(-1,Blocks.AIR);
            look(-3.5);
        });
        client.waitTicks(28);
        server(()->{
            check(!pup.isOrderedToSit() && !pup.hasLineOfSight(p)
                    && p.distanceToSqr(Vec3.atCenterOf(CHEST))<=20.25
                    && pup.distanceToSqr(Vec3.atCenterOf(CHEST))<=6.25,"only the door should separate them");
            pup.setOrderedToSit(true);pup.getNavigation().stop();
            check(pup.course().marks().size()==1 && pup.course().practice()==0,"unearned discovery");
            check(Life.history(pup).last(keeper,FIRST_SUCCESS)==null,"credit through glass");
            pending=pup.course();
            check(!pending.marks().getFirst().shared() && pending.marks().getFirst().at().pos().equals(CHEST),"wrong scent");
            noLoot();otherKeeper();
            System.out.println("PEARL stopped at glass "+approach+" -> "+pup.position()+" lead="+pending);
        });
        client.waitTicks(72);
    }
    private void locate(){
        var server=world.getServer();
        server.waitFor(s->s.getPlayerList().getPlayer(keeper)!=null
                && s.overworld().getEntity(id) instanceof PearlPup,485);
        server(()->{
            pup=(PearlPup)level.getEntity(id);
            p=level.getServer().getPlayerList().getPlayer(keeper);
            check(pup.isOrderedToSit() && pup.isOwnedBy(p),"lost owner or order");
            noLoot();
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        TestWorldSave second;
        try(var again=save.open()){
            world=again;
            var server=again.getServer();
            server.runOnServer(s->level=s.overworld());
            locate();
            server(()->{
                check(pending.equals(pup.course()) && !pup.isSniffing(),"replayed expired lead");
                wall(-5,Blocks.AIR);
                look(-3.5);
                pup.setOrderedToSit(false);
            });
            server.waitFor(s->pup.course().practice()==1,90);
            server(()->{
                pup.setOrderedToSit(true);pup.getNavigation().stop();
                learned=Life.history(pup);
                check(learned.last(keeper,FIRST_SUCCESS).subject().equals("pearl_chest"),"pup did not learn");
                check(Life.history(p).last(id,SHARED).subject().equals("pearl_chest"),"owner did not remember");
                check(pup.course().marks().getFirst().shared() && !pup.isSniffing(),"repeat signal");
                noLoot();otherKeeper();
                System.out.println("PEARL reopened find "+pup.course().marks().getFirst());
            });
            client.waitTicks(9);
            client.takeScreenshot(TestScreenshotOptions.of("pearl_shared").disableCounterPrefix());
            second=again.getWorldSave();
        }
        try(var last=second.open()){
            world=last;
            var server=last.getServer();
            server.runOnServer(s->level=s.overworld());
            locate();
            server(()->{
                check(pup.course().practice()==1 && learned.equals(Life.history(pup)),"lost confirmed find");
                check(Life.history(p).last(id,SHARED)!=null,"owner lost confirmed find");
                // Same chest is still the closest. A second cache lies at
                // z=-33, three chunks across but inside the 36-block nose.
                check(level.hasChunkAt(BARREL),"edge chunk must already be loaded");
                block(BARREL.getX(),BARREL.getY(),BARREL.getZ(),Blocks.BARREL);
                pup.setOrderedToSit(false);
            });
            server.waitFor(s->pup.isSniffing(),125);
            server(()->{
                var latest=pup.course().marks().getFirst();
                check(latest.at().pos().equals(BARREL) && latest.barrel() && !latest.shared(),"old chest replay or missed edge");
                check(pup.course().known(GlobalPos.of(level.dimension(),CHEST),false,level.getGameTime()),"lost chest");
                check(pup.course().practice()==1 && learned.last(keeper,FIRST_SUCCESS)
                        .equals(Life.history(pup).last(keeper,FIRST_SUCCESS))
                        && Life.history(pup).memories().stream().noneMatch(m->m.subject().equals("pearl_barrel")),
                        "credited distant barrel");
                pup.setOrderedToSit(true);noLoot();
                System.out.println("PEARL second reload "+pup.course());
            });
            client.waitTicks(5);
            server(()->check(!pup.isSniffing(),"sit failed to interrupt alert"));
        }
    }
}
