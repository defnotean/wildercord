package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.NONE;

/** A pattern belongs to a particular pair of neighbours. The visitor,
 * any order and their deadline are kept separately by the fly tier. */
record FlyBook(int bend,UUID baker,UUID tier,int style,int stage,long due,int result) {
    static final int FLOAT=1,SINK=2;
    static final int PROMISED=1,TIED=2,TRIED=3,REUNION=4;
    static final int PENDING=0,DISPLAY=1,EMPTY=2,MISSED=3,CAUGHT=4;
    static final Codec<FlyBook> CODEC=RecordCodecBuilder.<FlyBook>create(i->i.group(
        Codec.intRange(0,3).fieldOf("corner").forGetter(FlyBook::bend),
        UUIDUtil.CODEC.fieldOf("baker").forGetter(FlyBook::baker),
        UUIDUtil.CODEC.fieldOf("tier").forGetter(FlyBook::tier),
        Codec.intRange(FLOAT,SINK).fieldOf("fly").forGetter(FlyBook::style),
        Codec.intRange(PROMISED,REUNION).fieldOf("state").forGetter(FlyBook::stage),
        Codec.LONG.fieldOf("day").forGetter(FlyBook::due),
        Codec.intRange(PENDING,CAUGHT).fieldOf("cast").forGetter(FlyBook::result)
    ).apply(i,FlyBook::new)).validate(b->b.valid()?DataResult.success(b):
        DataResult.error(()->"Unknown trial at the bell"));

    private static final class Data {
        static final AttachmentType<FlyBook> JOURNAL=AttachmentRegistry.create(Wildercord.id("canal_fly"),
            b->b.persistent(CODEC));
        static final AttachmentType<FlyOrder> CUSTOMER=AttachmentRegistry.create(Wildercord.id("canal_lesson"),
            b->b.persistent(FlyOrder.CODEC));
        static final AttachmentType<Integer> KNOT=AttachmentRegistry.create(Wildercord.id("canal_knot"),
            b->b.persistent(Codec.intRange(FLOAT,SINK)).syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<FlyLesson> ACTIVE=AttachmentRegistry.create(Wildercord.id("canal_lesson_pair"));
        static final AttachmentType<GuestTurn> COLLECTION=AttachmentRegistry.create(Wildercord.id("canal_lesson_turn"));
        static void init(){}
    }
    static void init(){Data.init();FlyPass.init();}
    static @Nullable FlyBook page(OathholdCitizen a){return a.getAttached(Data.JOURNAL);}
    static @Nullable FlyLesson active(OathholdCitizen a){return a.getAttached(Data.ACTIVE);}
    static @Nullable FlyOrder order(OathholdCitizen a){return a.getAttached(Data.CUSTOMER);}
    static void customer(OathholdCitizen tier,FlyOrder invited){tier.setAttached(Data.CUSTOMER,invited);}
    static GuestTurn seat(OathholdCitizen a){return a.getAttachedOrElse(Data.COLLECTION,GuestTurn.free(0));}
    static void replace(OathholdCitizen a,GuestTurn turn){a.setAttached(Data.COLLECTION,turn);}
    static int knot(OathholdCitizen a){return a.getAttachedOrElse(Data.KNOT,0);}
    static void join(OathholdCitizen a,@Nullable FlyLesson visit){
        if(visit==null)a.removeAttached(Data.ACTIVE);else a.setAttached(Data.ACTIVE,visit);
    }
    void save(OathholdCitizen a){
        if(!a.getUUID().equals(baker) && !a.getUUID().equals(tier))return;
        a.setAttached(Data.JOURNAL,this);
        if(stage>=TIED && knot(a)!=style)a.setAttached(Data.KNOT,style);
    }
    boolean valid(){
        return !baker.equals(NONE) && !tier.equals(NONE) && !baker.equals(tier) && (stage<TRIED)==(result==PENDING);
    }
    boolean together(int corner,UUID one,UUID two){return bend==corner && baker.equals(one) && tier.equals(two);}
    boolean ready(long day){return stage<REUNION && day>=due;}
    String subject(){return "bell-fly/"+bend+"/"+style;}
    FlyBook change(int next,long day,int observation){
        if(!ready(day) || next!=stage+1 || observation<PENDING || observation>CAUGHT ||
            next==TRIED && observation!=DISPLAY || next==TIED && observation!=PENDING)return this;
        int outcome=observation==PENDING?result:observation;
        return new FlyBook(bend,baker,tier,style,next,day+(next==TIED?1:next==TRIED?7:0),outcome);
    }
    static int prefer(int bend,int patience,int inventiveness,int previousTrust,boolean rain){
        int local=switch(bend){case 0->-8;case 1->13;case 2->-15;case 3->7;default->0;};
        int weather=rain?(bend==1?9:-14):0;
        return inventiveness-patience+Math.clamp(previousTrust,-12,17)+local+weather>=0?FLOAT:SINK;
    }
}
