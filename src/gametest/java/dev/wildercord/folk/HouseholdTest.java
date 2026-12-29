package dev.wildercord.folk;

import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import static dev.wildercord.folk.LifeHistory.Event.*;

public final class HouseholdTest extends BuildingGallery {
    private final BlockPos bed=new BlockPos(4,169,2);
    private UUID calf,cow,bull,parent,partner,child,visitor;
    private int bread;
    @Override protected int distance(){return 5;}
    private <T extends AgeableMob> T spawn(EntityType<T> type,int x,int z,boolean young){
        var m=type.create(level,EntitySpawnReason.NATURAL);
        check(m!=null,"missing "+type);
        if(type==EntityTypes.VILLAGER && x==0){
            for(int i=1;i<=5000;i++){
                var id=new UUID(755396,i);
                if(Temperament.innate(id,Temperament.Trait.COMPASSION)>62){m.setUUID(id);break;}
            }
        }
        m.snapTo(x+.5,169,z+.5,0,0);
        m.setOnGround(true);m.setNoAi(true);
        if(young)m.setAge(-24000);
        check(level.addFreshEntity(m),"add "+type);
        return m;
    }
    private void place(){
        var p=level.getServer().getPlayerList().getPlayers().getFirst();
        p.teleportTo(level,.5,169,6.5,Set.of(),180,0,false);
        for(int x=-10;x<=9;x++)for(int z=-7;z<=8;z++){
            level.setBlock(new BlockPos(x,168,z),Blocks.OAK_PLANKS.defaultBlockState(),2);
            if((x== -1 || x==2) && z>=-1 && z<=2 || (z== -1 || z==2) && x>=0 && x<=1)
                level.setBlock(new BlockPos(x,169,z),Blocks.OAK_FENCE.defaultBlockState(),2);
        }
        // Leave an opening to a real bed until the household forms.
        level.setBlock(new BlockPos(2,169,0),Blocks.AIR.defaultBlockState(),2);
        var state=Blocks.BED.red().defaultBlockState().setValue(BedBlock.FACING,Direction.SOUTH);
        level.setBlock(bed.north(),state.setValue(BedBlock.PART,BedPart.FOOT),2);
        level.setBlock(bed,state.setValue(BedBlock.PART,BedPart.HEAD),2);
    }
    private void bovines(){
        var a=spawn(EntityTypes.COW,-6,-1,false);
        var b=spawn(EntityTypes.COW,-7,-1,false);
        cow=a.getUUID();bull=b.getUUID();
        var unrelated=spawn(EntityTypes.COW,-6,1,true);
        a.spawnChildFromBreeding(level,b);
        var children=level.getEntitiesOfClass(AgeableMob.class,a.getBoundingBox().inflate(2),
                m->m.isBaby() && m!=unrelated && m.getType()==EntityTypes.COW);
        check(children.size()==1,"expected a calf");
        var baby=children.getFirst();
        baby.setNoAi(true);calf=baby.getUUID();
        var born=Life.history(baby);
        check(born.raisedBy(cow) && born.raisedBy(bull),"missing parents");
        check(!Life.identity(baby).equals(cow) && !Life.identity(baby).equals(bull),"identity reused");
        check(born.last(cow,BIRTH).witness().equals(bull),"co-parent unknown");
        check(!Life.history(unrelated).raisedBy(cow),"nearby calf adopted");
        var never=EntityTypes.COW.create(level,EntitySpawnReason.BREEDING);
        check(never!=null,"cancelled calf");
        never.setAge(-24000);
        a.finalizeSpawnChildFromBreeding(level,b,never);
        check(Life.history(a).last(never.getUUID(),BIRTH)==null,"unborn calf recorded");
        Life.remember(a,b,TRAINED,"old_field");
        var changed=a.convertTo(EntityTypes.MOOSHROOM,net.minecraft.world.entity.ConversionParams.single(a,false,false),m->{});
        check(changed!=null && Life.identity(changed).equals(cow),"conversion lost family id");
        check(Life.history(changed).last(calf,BIRTH)!=null && born.raisedBy(Life.identity(changed)),"family split");
    }
    private void household(){
        check(level.getPoiManager().getType(bed).isPresent(),"bed missing");
        var a=spawn(EntityTypes.VILLAGER,0,0,false);
        var b=spawn(EntityTypes.VILLAGER,1,0,false);
        parent=a.getUUID();partner=b.getUUID();
        a.getInventory().addItem(new ItemStack(Items.BREAD,15));
        b.getInventory().addItem(new ItemStack(Items.BREAD,3));
        check(a.canBreed() && b.canBreed(),"insufficient food");
        a.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                new NearestVisibleLivingEntities(level,a,List.of(b)));
        a.getBrain().setMemory(MemoryModuleType.BREED_TARGET,b);
        var birth=new VillagerMakeLove();
        // Drive vanilla's behaviour clock in one server callback. The
        // bed search, path, inventory costs and addition are all real.
        long t=level.getGameTime();
        check(birth.tryStart(level,a,t),"vanilla birth could not start");
        for(int i=1;i<=351 && a.getAge()==0;i++)birth.tickOrStop(level,a,t+i);
        var children=level.getEntitiesOfClass(Villager.class,a.getBoundingBox().inflate(2),Villager::isBaby);
        check(children.size()==1,"expected one child");
        var v=children.getFirst();
        child=v.getUUID();
        check(Life.history(v).raisedBy(parent) && Life.history(v).raisedBy(partner),"incomplete family");
        check(v.getBrain().getMemory(MemoryModuleType.HOME).isPresent(),"no house");
        b.snapTo(5.5,169,.5,0,0);
        var outsider=spawn(EntityTypes.VILLAGER,3,0,true);
        visitor=outsider.getUUID();
        check(Life.history(outsider).ties().isEmpty(),"command baby given parents");
        level.setBlock(new BlockPos(2,169,0),Blocks.OAK_FENCE.defaultBlockState(),2);
        a.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
        a.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
        a.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        a.setNoAi(false);v.setNoAi(false);
        v.snapTo(1.5,169,1.5,0,0);
        bread=a.getInventory().countItem(Items.BREAD);
        check(a.hasExcessFood() && v.wantsMoreFood() && v.getInventory().countItem(Items.BREAD)==0,"meal not set");
    }
    @Override protected void record(){
        world.getServer().runCommand("time set 700");
        server(this::place);
        client.waitTicks(12);
        server(()->{bovines();household();});
        var server=world.getServer();
        server.waitFor(s->s.overworld().getEntity(child) instanceof Villager v
                && Life.history(v).last(parent,FED)!=null,320);
        client.waitTicks(42);
        server(()->{
            var a=(Villager)level.getEntity(parent);var v=(Villager)level.getEntity(child);
            check(a.getInventory().countItem(Items.BREAD)==bread-1,"parent lost wrong amount");
            check(v.getInventory().countItem(Items.BREAD)==1,"duplicate meal");
            check(Life.history(a).last(child,SHARED).cost()==1,"missing bread debit");
            check(Life.history((Villager)level.getEntity(visitor)).ties().isEmpty(),"outsider received family event");
            System.out.println("HOUSEHOLD actual cow and villager births, one family loaf after vanilla costs "+bread);
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(calf)!=null && s.overworld().getEntity(child)!=null
                    && s.overworld().getEntity(parent)!=null,490);
            server.runOnServer(s->{
                level=s.overworld();
                var a=(Villager)level.getEntity(parent);var v=(Villager)level.getEntity(child);
                check(Life.history(v).raisedBy(parent) && Life.history(v).raisedBy(partner),"parents lost");
                check(Life.history(v).last(parent,FED)!=null && v.getInventory().countItem(Items.BREAD)==1,
                        "meal lost on reload");
                check(Life.history((AgeableMob)level.getEntity(calf)).raisedBy(cow),"cow identity lost");
                a.kill(level);
                check(Life.history(v).last(parent,LOSS)!=null,"witness missed family loss");
                check(Life.history((Villager)level.getEntity(visitor)).last(parent,LOSS)==null,"rumour crossed wall");
                System.out.println("HOUSEHOLD reload, earlier meal and witnessed loss");
            });
        }
    }
}
