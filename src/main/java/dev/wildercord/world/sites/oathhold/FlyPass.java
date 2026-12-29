package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.NONE;

/** A spoken introduction belongs to the traveller. Neither the
 * observer nor the tier can read across the water. Only bringing the
 * result back lets the makers incorporate it in their next lesson. */
record FlyPass(ResourceKey<Level> world,int bend,BlockPos post,UUID maker,long due,int pattern,
               UUID witness,int result) {
    static final Codec<FlyPass> CODEC=RecordCodecBuilder.<FlyPass>create(i->i.group(
        ResourceKey.codec(Registries.DIMENSION).fieldOf("world").forGetter(FlyPass::world),
        Codec.intRange(0,3).fieldOf("corner").forGetter(FlyPass::bend),
        BlockPos.CODEC.fieldOf("address").forGetter(FlyPass::post),
        UUIDUtil.CODEC.fieldOf("teacher").forGetter(FlyPass::maker),
        Codec.LONG.fieldOf("date").forGetter(FlyPass::due),
        Codec.intRange(1,2).fieldOf("pattern").forGetter(FlyPass::pattern),
        UUIDUtil.CODEC.fieldOf("witness").forGetter(FlyPass::witness),
        Codec.intRange(0,FlyBook.CAUGHT).fieldOf("trial").forGetter(FlyPass::result)
    ).apply(i,FlyPass::new)).validate(t->t.valid()?DataResult.success(t):
        DataResult.error(()->"Missing witness for a cast"));
    private static final class Data {
        static final AttachmentType<List<FlyPass>> ORDERS=AttachmentRegistry.create(Wildercord.id("fly_pass"),
            b->b.persistent(CODEC.listOf(0,4)).copyOnDeath());
        static final AttachmentType<FlyWatch> WATCH=AttachmentRegistry.create(Wildercord.id("fly_watcher"));
        static void init(){}
    }
    static void init(){Data.init();}
    static @Nullable FlyWatch watching(OathholdCitizen a){return a.getAttached(Data.WATCH);}
    static void watch(OathholdCitizen a,@Nullable FlyWatch trial){
        if(trial==null)a.removeAttached(Data.WATCH);else a.setAttached(Data.WATCH,trial);
    }
    static @Nullable FlyPass of(ServerPlayer p,int bend){
        for(var ticket:p.getAttachedOrElse(Data.ORDERS,List.of()))if(ticket.bend==bend)return ticket;
        return null;
    }
    static void put(ServerPlayer p,int bend,@Nullable FlyPass ticket){
        var all=new ArrayList<>(p.getAttachedOrElse(Data.ORDERS,List.of()));
        all.removeIf(t->t.bend==bend);
        if(ticket!=null)all.add(ticket);
        if(all.isEmpty())p.removeAttached(Data.ORDERS);
        else p.setAttached(Data.ORDERS,List.copyOf(all));
    }
    boolean valid(){
        return !maker.equals(NONE) && !maker.equals(witness) && result!=FlyBook.DISPLAY
            && (result==0)==witness.equals(NONE);
    }
    FlyBend address(){return new FlyBend(bend,post);}
    static RiverHand host(int bend){return RiverHand.get(bend*32+12);}
    boolean at(OathholdCitizen actor){
        return actor.level().dimension().equals(world) && actor.boatwatch()==host(bend)
            && actor.workplace().equals(address().outerPost());
    }
    boolean home(OathholdCitizen actor){
        return actor.level().dimension().equals(world) && actor.getUUID().equals(maker)
            && actor.boatwatch()==FlyStory.ALL.get(bend).actor(true) && actor.workplace().equals(address().tierPost());
    }
    boolean open(long day){return result==0 && day>=due && day<due+7;}
    FlyPass signed(UUID observer,int seen){
        if(result!=0 || observer.equals(NONE) || observer.equals(maker) ||
            seen<FlyBook.EMPTY || seen>FlyBook.CAUGHT)return this;
        return new FlyPass(world,bend,post,maker,due,pattern,observer,seen);
    }
    String directions(long day){
        var there=address().outerPost();
        return host(bend).name()+" sells bait on the far bank near "+there.getX()+", "+there.getZ()
            +". Bring a rod. "+(day<due?"Start tomorrow.":day>=due+7?"The seven days are up.":
                day==due+6?"Today is the last day.":"You've got "+(due+7-day)+" days including today.");
    }
}
