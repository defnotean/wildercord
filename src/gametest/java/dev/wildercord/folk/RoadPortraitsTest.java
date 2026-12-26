package dev.wildercord.folk;

import dev.wildercord.runesmith.Runesmith;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Server-created with their actual types and persistent site tags. The
 * observer sees the same job before and after a real save and restart. */
public final class RoadPortraitsTest extends BuildingGallery {
    private final Map<RoadHand,java.util.UUID> id=new EnumMap<>(RoadHand.class);
    private final Map<RoadHand,Integer> live=new EnumMap<>(RoadHand.class);

    @Override protected int fieldOfView(){return 38;}
    @Override protected int delay(boolean first){return first?45:13;}

    @Override protected void record(){
        square("road",48);
        server(()->{
            for(var role:RoadHand.values()){
                var at=pos(column(role),0,0);
                Mob e;
                if(role==RoadHand.FACTOR){
                    e=EntityTypes.WANDERING_TRADER.create(level,EntitySpawnReason.STRUCTURE);
                    role.sign(e);
                    e.snapTo(at.x,at.y,at.z,0,0);
                    check(level.addFreshEntity(e),"spawn "+role);
                }else if(role==RoadHand.RUNESMITH){
                    var v=EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
                    v.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(),Runesmith.PROFESSION));
                    v.setVillagerXp(10);
                    e=v;
                    e.snapTo(at.x,at.y,at.z,0,0);
                    check(level.addFreshEntity(e),"spawn "+role);
                }else{
                    var block=BlockPos.containing(at);
                    role.place(level,new BoundingBox(block),block);
                    e=level.getEntitiesOfClass(Villager.class,new AABB(block)).getFirst();
                }
                e.setPersistenceRequired();
                e.setNoAi(true);
                e.setYBodyRot(0);
                e.setYHeadRot(0);
                id.put(role,e.getUUID());
                track(role,e);
            }
        });
        view("line",0,2,12,0,1.01,0);
        inspect();
        for(var who:RoadHand.values()){
            int x=column(who);
            view(who.id,x+1.43,1.38,3.98,x,1.13,0);
            view(who.id+"_back",x-1.94,1.54,-3.84,x,1.13,0);
        }
        for(var who:RoadHand.values()){
            int x=column(who);
            view(who.id+"_work",x-1.21,1.36,4.11,x,1.13,0);
        }
        view("save",0,2,12,0,1.01,0);
        server(()->{
            var visitor=EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
            visitor.snapTo(-5.5,169,3,0,0);
            visitor.setNoAi(true);
            visitor.setCustomName(net.minecraft.network.chat.Component.literal("Miller"));
            check(level.addFreshEntity(visitor) && RoadHand.look(visitor)==null && RoadVoice.find(visitor)==null,"plain resident");
            var subject=level.getEntity(id.get(RoadHand.TUTOR));
            var bed=BlockPos.containing(pos(1,0,4));
            var state=net.minecraft.world.level.block.Blocks.BED.pick(net.minecraft.world.item.DyeColor.GREEN).defaultBlockState();
            level.setBlock(bed.south(),state.setValue(net.minecraft.world.level.block.BedBlock.PART,
                net.minecraft.world.level.block.state.properties.BedPart.FOOT),2);
            level.setBlock(bed,state.setValue(net.minecraft.world.level.block.BedBlock.PART,
                net.minecraft.world.level.block.state.properties.BedPart.HEAD),2);
            subject.snapTo(bed.getX()+.5,169,bed.getZ()+1.65,0,0);
        });
        client.waitTicks(10);
        server(()->{
            var subject=(LivingEntity)level.getEntity(id.get(RoadHand.TUTOR));
            var bed=BlockPos.containing(pos(1,0,4));
            check(subject.startSleeping(bed),"sleep failed");
            check(RoadVoice.find(subject)==null,"do not wake sleepers");
        });
        client.waitTicks(6);
        view("bed",4.8,2.28,6,1,.6,4.5);
        view("pillow",1,6.1,6,1,.6,4.5);
        client.runOnClient(mc->{
            var t=(LivingEntity)mc.level.getEntity(live.get(RoadHand.TUTOR));
            System.out.println("TUTOR client "+t.position()+" sleeping="+t.isSleeping()+" view="+t.getBedOrientation());
            var v=new net.minecraft.client.renderer.entity.state.LivingEntityRenderState();
            v.x=t.getX();v.y=t.getY();v.z=t.getZ();
            dev.wildercord.client.render.FolkPortrait.extract(t,v,0);
            var image=new net.minecraft.world.phys.Vec3(v.x,v.y,v.z);
            check(t.isSleeping() && t.getSleepingPos().orElseThrow().equals(BlockPos.containing(pos(1,0,4))),"lost pillow");
            check(image.distanceTo(pos(1,.6875,4))<.01,"drawn away from bed "+image);
        });
        server(()->{
            var t=(LivingEntity)level.getEntity(id.get(RoadHand.TUTOR));
            check(t.isSleeping() && t.position().distanceTo(pos(1,.6875,4))<.01,"server left bed "+t.position());
        });
    }

    private static int column(RoadHand role){return role.ordinal()*4-30;}

    private void track(RoadHand who,LivingEntity e){
        check(RoadHand.look(e)==who,"server "+who+" "+RoadHand.look(e));
        live.put(who,e.getId());
    }

    private void inspect(){
        client.runOnClient(mc->live.forEach((role,entity)->{
            var person=mc.level.getEntity(entity);
            check(person instanceof LivingEntity,"untracked "+role);
            check(RoadHand.look((LivingEntity)person)==role,"unsynced "+role);
        }));
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var next=save.open()){
            client.waitTicks(44);
            next.getServer().runOnServer(s->id.forEach((role,uuid)->{
                var person=s.overworld().getEntity(uuid);
                check(person instanceof LivingEntity,"lost "+role);
                track(role,(LivingEntity)person);
            }));
            client.waitTicks(20);
            inspect();
            System.out.println("ROAD WARDROBES "+live.size()+" client and server identities survived reload");
        }
    }
}
