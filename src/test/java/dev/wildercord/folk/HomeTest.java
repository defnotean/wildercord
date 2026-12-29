package dev.wildercord.folk;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HomeTest {
    private final UUID pet=new UUID(5,7),first=new UUID(6,8),second=new UUID(7,9);
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private GlobalPos gate(){return GlobalPos.of(Level.OVERWORLD,new BlockPos(4,70,5));}
    private FamiliarGround returned(){
        return FamiliarGround.first(pet,300).greet(first,gate(),"minecraft:apple").homecoming(first,gate());
    }
    @Test void previousSavesKeepAMatchingRiderAndKnownPlaces(){
        var old=returned();
        var tag=FamiliarGround.CODEC.encodeStart(NbtOps.INSTANCE,old).getOrThrow().asCompound().orElseThrow();
        assertFalse(tag.contains("keeper"));
        var loaded=FamiliarGround.CODEC.parse(NbtOps.INSTANCE,tag).getOrThrow().withKeeper(first,true);
        assertEquals(first,loaded.keeper());
        assertEquals(first,loaded.rider());
        assertEquals(1,loaded.rides());
        assertEquals(gate(),loaded.landing().orElseThrow());
        assertEquals(300,loaded.lastVisit());
        assertSame(loaded,loaded.withKeeper(first,true));
        var migrated=FamiliarGround.CODEC.encodeStart(NbtOps.INSTANCE,loaded).getOrThrow();
        assertEquals(loaded,FamiliarGround.CODEC.parse(NbtOps.INSTANCE,migrated).getOrThrow());
    }
    @Test void aNewKeeperDoesNotInheritAPractisedRide(){
        var old=returned().withKeeper(first,true);
        var now=old.withKeeper(second,true);
        assertEquals(second,now.keeper());
        assertEquals(LifeHistory.NONE,now.rider());
        assertEquals(LifeHistory.NONE,now.friend());
        assertEquals(0,now.rides());
        assertEquals(-1,now.lastRide());
        assertEquals(-1,now.lastVisit());
        assertTrue(now.landing().isEmpty());
        assertEquals(old.grazing(),now.grazing());
        assertEquals(old.dish(),now.dish());
        assertEquals(old.energy(),now.energy());
        assertEquals(old.food(),now.food());
        assertFalse(YardCompany.familiar(now.keeper(),now.rider(),first));
        assertTrue(YardCompany.familiar(now.keeper(),now.rider(),second));
    }
    @Test void riderFallbackIsForMountsWithoutAnOwnershipSystem(){
        var legacy=returned();
        var free=legacy.withKeeper(LifeHistory.NONE,false);
        assertEquals(first,free.rider());
        var released=legacy.withKeeper(LifeHistory.NONE,true);
        assertEquals(LifeHistory.NONE,released.rider());
        assertFalse(YardCompany.familiar(released.keeper(),released.rider(),first));
        var gone=legacy.withKeeper(first,true).withKeeper(LifeHistory.NONE,true);
        assertEquals(LifeHistory.NONE,gone.rider());
        assertEquals(LifeHistory.NONE,gone.friend());
        assertTrue(gone.landing().isEmpty());
    }
    @Test void measureEntryAlone() throws Exception {
        var old=FamiliarGround.first(pet,191);
        var entry=new CompoundTag();
        entry.put("wildercord:familiar_ground",FamiliarGround.CODEC.encodeStart(NbtOps.INSTANCE,old).getOrThrow());
        var actual=new ByteArrayOutputStream();
        var empty=new ByteArrayOutputStream();
        NbtIo.write(entry,new DataOutputStream(actual));
        NbtIo.write(new CompoundTag(),new DataOutputStream(empty));
        int bytes=actual.size()-empty.size();
        assertTrue(bytes>0);
        System.out.println("HOMESTEAD idle ground entry, uncompressed NBT excluding Fabric wrapper: "+bytes+" bytes");
    }
}
