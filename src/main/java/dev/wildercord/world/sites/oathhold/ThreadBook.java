package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/** Sparse, level-owned outcomes. No living Java object or chunk ticket is
 * saved. An unvisited city never allocates a record. */
final class ThreadBook {
    private ThreadBook(){}
    private static final AttachmentType<List<CottonDay>> DAYS=AttachmentRegistry.create(
        Wildercord.id("theatre_mornings"),b->b.persistent(CottonDay.CODEC.listOf()));
    static void init(){}
    static BlockPos city(OathholdCitizen a){
        var p=a.atSill().post();
        return a.workplace().offset(-p.lx(),-p.ly(),-p.lz());
    }
    static @Nullable CottonDay find(ServerLevel level,BlockPos city){
        for(var e:level.getAttachedOrElse(DAYS,List.of()))if(e.street().equals(city))return e;
        return null;
    }
    static CottonDay write(ServerLevel level,CottonDay next){
        var entries=new ArrayList<>(level.getAttachedOrElse(DAYS,List.of()));
        entries.removeIf(c->c.street().equals(next.street()));
        entries.add(next);
        level.setAttached(DAYS,List.copyOf(entries));
        return next;
    }
}
