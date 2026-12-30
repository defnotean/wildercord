package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.runesmith.Runesmith;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Tags belong to the structure that actually put the worker here.
 * Preserve the resident's own trade AI, restocking, occupied bed and
 * name. A Runesmith can gain or lose their job after loading. */
public enum RoadHand {
    MILLER(1.021F,4.38F,VillagerProfession.FARMER),
    NETWEAVER(.97F,5.49F,VillagerProfession.FISHERMAN),
    BOATWRIGHT(1.04F,3.86F,VillagerProfession.TOOLSMITH),
    TUTOR(1.026F,6.17F,VillagerProfession.WEAPONSMITH),
    DELVER(.971F,4.74F,VillagerProfession.MASON),
    FACTOR(.95F,5.13F,VillagerProfession.LEATHERWORKER),
    RUNESMITH(1.011F,5.63F,VillagerProfession.LIBRARIAN),
    COURIER(.943F,4.31F,VillagerProfession.FLETCHER),
    PAPERMAKER(1.023F,6.34F,VillagerProfession.LIBRARIAN),
    BEEKEEPER(.932F,4.47F,VillagerProfession.FARMER),
    SHEPHERD(.988F,4.57F,VillagerProfession.SHEPHERD),
    HERBALIST(.964F,4.62F,VillagerProfession.CLERIC),
    LIGHTKEEPER(1.058F,6.11F,VillagerProfession.FISHERMAN),
    ASSAYER(.957F,5.73F,VillagerProfession.TOOLSMITH),
    SURVEYOR(.991F,6.24F,VillagerProfession.CARTOGRAPHER),
    LOOKOUT(1.002F,4.29F,VillagerProfession.ARMORER);

    private static final RoadHand[] ALL=values();
    private static final class Look {
        private static final AttachmentType<Integer> ROLE=AttachmentRegistry.create(Wildercord.id("road_work"),
            b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        private static void init(){}
    }
    public final String id,tag,rig;
    public final float height,duration;
    public final ResourceKey<VillagerProfession> trade;

    RoadHand(float height,float duration,ResourceKey<VillagerProfession> trade){
        this.id=name().toLowerCase(Locale.ROOT);
        this.tag="wildercord.post."+id;
        this.rig="road_"+id;
        this.height=height;
        this.duration=duration;
        this.trade=trade;
    }

    public static RoadHand tagged(Set<String> saved){
        for(var who:ALL)if(who!=RUNESMITH && saved.contains(who.tag))return who;
        return null;
    }

    public static void init(){
        Look.init();
        WatchCall.init();
        RoadCompany.init();
        WayLife.init();
        RoadReplies.init();
        NumberNine.init();
        MossSleeve.init();
        PaxSteps.init();
        TamiLatch.init();
        IdaRain.init();
        EsraSignal.init();
        SaucerTable.init();
        JoryGraft.init();
        RelicPress.init();
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(entity instanceof Villager || entity instanceof WanderingTrader){
                var who=tagged(entity.entityTags());
                if(who!=null)entity.setAttached(Look.ROLE,who.ordinal());
            }
        });
    }

    public static RoadHand look(LivingEntity resident){
        if(!(resident instanceof Villager || resident instanceof WanderingTrader))return null;
        int choice=resident.getAttachedOrElse(Look.ROLE,-1);
        if(choice>=0 && choice<ALL.length)return ALL[choice];
        return resident instanceof Villager local && Runesmith.is(local)?RUNESMITH:null;
    }

    public static int dyes(UUID id){
        int a=id.hashCode();
        return (a^(a>>>16))&1023;
    }

    public static Component occupation(String role){return Component.translatable("road.wildercord."+role+".name");}

    public String name(UUID who){
        long bits=who.getLeastSignificantBits()^Long.rotateLeft(who.getMostSignificantBits(),13);
        return Names.FIRST[(int)bits&31]+" "+Names.LAST[(int)(bits>>>12)&31];
    }

    private static final class Names {
        private static final String[] FIRST=("Aubren Vale Rue Eden Perrin Wynn Rowan Lind Fenn Grey Linden Sol Asa Ennis Lou Kim "
            +"Finch Reed Shea Briar Dale Arden Mika Clem Tai Robin Elian Wren Moss Kit Ash Lane").split(" ");
        private static final String[] LAST=("Oak Croft North Fell Lee Banks Moss Reed Quinn Barrow Frost Marsh Tanner Penn Wade Bell "
            +"Sparrow Lake Gale Finch Wright Wood Ash Vale Brook Lark Ford Pike West Day Hollow Long").split(" ");
    }

    public void sign(Mob person){
        person.addTag(tag);
        person.setCustomName(Component.translatable("road.wildercord.named",name(person.getUUID()),occupation(id)));
    }

    /** Stand on the floor covering. Only raise by shallow trim so that
     * a solid cabinet in the wrong place is still a placement error. */
    public static double feet(WorldGenLevel level,BlockPos at){
        var shape=level.getBlockState(at).getCollisionShape(level,at);
        if(shape.isEmpty())return at.getY();
        double high=shape.max(net.minecraft.core.Direction.Axis.Y);
        return high<=.25?at.getY()+high:at.getY();
    }

    /** One owning chunk. Never search for or load an adjacent chunk.
     * Existing fishermen and miners retain their earlier locations. */
    public void place(WorldGenLevel level,BoundingBox clip,BlockPos point){
        place(level,clip,point,null);
    }

    public void place(WorldGenLevel level,BoundingBox clip,BlockPos point,BlockPos fire){
        if(!clip.isInside(point))return;
        var at=point.immutable();
        Villager person=EntityTypes.VILLAGER.create(level.getLevel(),EntitySpawnReason.STRUCTURE);
        if(person==null)return;
        person.snapTo(at.getX()+.5,feet(level,at),at.getZ()+.5,0,0);
        person.finalizeSpawn(level,level.getCurrentDifficultyAt(at),EntitySpawnReason.STRUCTURE,null);
        person.setVillagerData(person.getVillagerData().withProfession(level.registryAccess(),trade).withLevel(2));
        person.setVillagerXp(10);
        person.setHomeTo(at,10);
        person.setPersistenceRequired();
        if(this==MILLER || this==NETWEAVER || this==BOATWRIGHT || this==LIGHTKEEPER)
            person.addTag("wildercord.site_resident");
        sign(person);
        if(this==LOOKOUT && fire!=null)WatchCall.station(person,fire);
        level.addFreshEntityWithPassengers(person);
    }
}
