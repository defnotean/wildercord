package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** The captain owns one current work order. Personal memories are separate.
 * A paid order survives an alarm or unload until this crew can test it. */
record BridgeBook(int arch,UUID rope,UUID brass,UUID captain,UUID helper,int plan,
                  long round,long day,boolean tested) {
    static final int OPEN=0,CORD=1,METAL=2,BOTH=3;
    static final Codec<BridgeBook> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.intRange(0,7).fieldOf("arch").forGetter(BridgeBook::arch),
        UUIDUtil.CODEC.fieldOf("rope").forGetter(BridgeBook::rope),
        UUIDUtil.CODEC.fieldOf("brass").forGetter(BridgeBook::brass),
        UUIDUtil.CODEC.fieldOf("watch").forGetter(BridgeBook::captain),
        UUIDUtil.CODEC.optionalFieldOf("helper",LifeHistory.NONE).forGetter(BridgeBook::helper),
        Codec.intRange(OPEN,BOTH).fieldOf("test").forGetter(BridgeBook::plan),
        Codec.LONG.fieldOf("round").forGetter(BridgeBook::round),
        Codec.LONG.fieldOf("day").forGetter(BridgeBook::day),
        Codec.BOOL.fieldOf("tested").forGetter(BridgeBook::tested)
    ).apply(i,BridgeBook::new));
    private static final class Data {
        static final AttachmentType<BridgeBook> JOB=AttachmentRegistry.create(Wildercord.id("tower_measure"),
            b->b.persistent(CODEC));
        static final AttachmentType<BridgeTalk> TALK=AttachmentRegistry.create(Wildercord.id("tower_together"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    static @Nullable BridgeBook read(OathholdCitizen captain){return captain.getAttached(Data.JOB);}
    void save(OathholdCitizen owner){
        if(captain.equals(owner.getUUID()))owner.setAttached(Data.JOB,this);
    }
    static @Nullable BridgeTalk meet(OathholdCitizen actor){return actor.getAttached(Data.TALK);}
    static void set(OathholdCitizen actor,@Nullable BridgeTalk talk){
        if(talk==null)actor.removeAttached(Data.TALK);
        else actor.setAttached(Data.TALK,talk);
    }
    boolean same(int gate,UUID cord,UUID metal,UUID watch){
        return arch==gate && rope.equals(cord) && brass.equals(metal) && captain.equals(watch);
    }
    boolean pending(){return !tested && plan!=OPEN;}
    boolean ready(long shift,long today){
        return shift>round && (!tested || today-day>=7);
    }
    BridgeBook choose(int which,UUID guest,long shift,long today){
        if(tested || plan!=OPEN || which<CORD || which>BOTH || which==BOTH && guest.equals(LifeHistory.NONE))return this;
        return new BridgeBook(arch,rope,brass,captain,guest,which,shift,today,false);
    }
    BridgeBook finish(long shift,long today){
        if(!pending() || !ready(shift,today))return this;
        return new BridgeBook(arch,rope,brass,captain,helper,plan,shift,today,true);
    }
    String subject(){return "bridge/"+arch+"/"+plan;}
    static int material(Container bag){
        var plain=new ItemStack(Items.STRING);
        for(int i=0;i<Math.min(36,bag.getContainerSize());i++){
            var held=bag.getItem(i);
            if(!held.isEmpty() && ItemStack.isSameItemSameComponents(held,plain))return i;
        }
        return -1;
    }
    /** Positive favours the rope proposal. Weather, past cooperation
     * and this pair's current confidence can outweigh the initial lean.
     * A captain may still decline while taking the visitor seriously. */
    static int lean(BridgeStory issue,int a,int b,int captainA,int captainB,int trustA,int trustB,boolean wet){
        return issue.balance()+(wet?issue.rain():0)+(a-b)/2+(captainA-captainB)/3+
            Math.clamp(trustA-trustB,-19,19);
    }
    static int outcome(int score,int proposal,int respect){
        if(proposal==BOTH)return BOTH;
        int sway=37+Math.clamp(respect,-17,33);
        int result=score+(proposal==CORD?sway:proposal==METAL?-sway:0);
        return result==0 && proposal==METAL || result<0?METAL:CORD;
    }
}
