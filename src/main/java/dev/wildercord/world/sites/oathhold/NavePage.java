package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.LifeHistory;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.NaveStory.Line.*;

/** The bearer owns the delivery record. Only the singer remembers the
 * visitor. The sheet, the reader's journal and the two visible markers
 * never contain the visitor's identity or what was said in confidence. */
record NavePage(int row,UUID singer,UUID bearer,UUID reader,UUID paper,boolean signed,int change,int stage,long due) {
    static final int FOLDED=0,OUTWARD=1,UNREAD=2,WRITTEN=3,RETURNING=4,HOME=5,SETTLED=6,FINISHED=7;
    static final int PLAIN=0,MARGIN_MARK=1,PERSONAL_MARK=2;
    static final Codec<NavePage> CODEC=RecordCodecBuilder.<NavePage>create(i->i.group(
        Codec.intRange(0,7).fieldOf("row").forGetter(NavePage::row),
        UUIDUtil.CODEC.fieldOf("singer").forGetter(NavePage::singer),
        UUIDUtil.CODEC.fieldOf("bearer").forGetter(NavePage::bearer),
        UUIDUtil.CODEC.optionalFieldOf("reader",NONE).forGetter(NavePage::reader),
        UUIDUtil.CODEC.fieldOf("paper").forGetter(NavePage::paper),
        Codec.BOOL.fieldOf("signed").forGetter(NavePage::signed),
        Codec.intRange(PLAIN,PERSONAL_MARK).fieldOf("change").forGetter(NavePage::change),
        Codec.intRange(FOLDED,FINISHED).fieldOf("stage").forGetter(NavePage::stage),
        Codec.LONG.fieldOf("due").forGetter(NavePage::due)
    ).apply(i,NavePage::new)).validate(p->p.valid()?DataResult.success(p):
        DataResult.error(()->"Inconsistent cathedral page"));
    record Confidence(UUID visitor,UUID paper){
        static final Codec<Confidence> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("visitor").forGetter(Confidence::visitor),
            UUIDUtil.CODEC.fieldOf("paper").forGetter(Confidence::paper)
        ).apply(i,Confidence::new));
        boolean belongs(UUID id){return !id.equals(NONE) && visitor.equals(id);}
    }
    private static final class Data {
        static final AttachmentType<NavePage> PAPER=AttachmentRegistry.create(Wildercord.id("lamp_sheet"),
            b->b.persistent(CODEC));
        static final AttachmentType<Confidence> TRUST=AttachmentRegistry.create(Wildercord.id("kept_word"),
            b->b.persistent(Confidence.CODEC));
        static final AttachmentType<Integer> MARK=AttachmentRegistry.create(Wildercord.id("book_marker"),
            b->b.persistent(Codec.intRange(PLAIN,PERSONAL_MARK))
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<NaveRelay> VISIT=AttachmentRegistry.create(Wildercord.id("lamp_visit"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    static @Nullable NavePage of(OathholdCitizen bearer){return bearer.getAttached(Data.PAPER);}
    static @Nullable Confidence confidence(OathholdCitizen singer){return singer.getAttached(Data.TRUST);}
    static int mark(OathholdCitizen actor){return actor.getAttachedOrElse(Data.MARK,PLAIN);}
    static @Nullable NaveRelay visit(OathholdCitizen actor){return actor.getAttached(Data.VISIT);}
    static void join(OathholdCitizen actor,@Nullable NaveRelay talk){
        if(talk==null)actor.removeAttached(Data.VISIT);
        else actor.setAttached(Data.VISIT,talk);
    }
    void write(OathholdCitizen carrier){
        if(carrier.getUUID().equals(bearer))carrier.setAttached(Data.PAPER,this);
    }
    void trust(OathholdCitizen chorister,UUID guest){
        if(singer.equals(chorister.getUUID()) && !guest.equals(NONE))
            chorister.setAttached(Data.TRUST,new Confidence(guest,paper));
    }
    void display(OathholdCitizen holder){
        var id=holder.getUUID();
        if(stage>=WRITTEN && id.equals(reader) || stage>=HOME && id.equals(singer))
            holder.setAttached(Data.MARK,change);
    }
    static NavePage make(int row,UUID singer,UUID bearer,UUID paper,boolean signed,long day){
        return new NavePage(row,singer,bearer,NONE,paper,signed,PLAIN,FOLDED,day);
    }
    boolean valid(){
        return !singer.equals(NONE) && !bearer.equals(NONE) && !paper.equals(NONE)
            && !singer.equals(bearer) && !reader.equals(singer) && !reader.equals(bearer)
            && (stage<UNREAD)==reader.equals(NONE) && (stage<WRITTEN)==(change==PLAIN)
            && (signed || change!=PERSONAL_MARK);
    }
    boolean atDesk(){return stage>=OUTWARD && stage<=WRITTEN;}
    boolean ready(long day){return stage<FINISHED && day>=due;}
    boolean accepts(UUID other){
        return atDesk()?(stage==OUTWARD?!other.equals(NONE) && !other.equals(bearer) && !other.equals(singer):
            reader.equals(other)):singer.equals(other);
    }
    String subject(){return "nave/"+row+"/margin";}
    UUID holder(){
        return switch(stage){
            case OUTWARD,RETURNING->bearer;
            case UNREAD,WRITTEN->reader;
            default->singer;
        };
    }
    /** No stage advances for the mere passage of time. The next visit
     * is dated from the actual transfer, even after a missed service. */
    NavePage advance(int target,UUID partner,long today,int answer){
        if(target!=stage+1 || !ready(today) || !accepts(partner))return this;
        int result=target==WRITTEN?answer:change;
        if(result<PLAIN || result>PERSONAL_MARK)return this;
        var next=new NavePage(row,singer,bearer,target==UNREAD?partner:reader,paper,signed,result,target,
            today+switch(target){case OUTWARD,RETURNING->1;case SETTLED->7;default->0;});
        return next.valid()?next:this;
    }

    private ItemLore ink(){
        var s=NaveStory.of(row);
        var text=s.text(change==PERSONAL_MARK?PERSONAL:change==MARGIN_MARK?COMMON:signed?INTRODUCTION:UNSIGNED);
        return new ItemLore(List.of(Component.literal(text)));
    }
    ItemStack sheet(){
        var item=new ItemStack(Items.PAPER);
        var tag=new CompoundTag();
        tag.putString("wildercord:fold",paper.toString());
        item.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        item.set(DataComponents.CUSTOM_NAME,Component.literal(NaveStory.of(row).title()));
        item.set(DataComponents.LORE,ink());
        return item;
    }
    int slot(Container bag){
        var page=sheet();
        for(int n=0;n<bag.getContainerSize();n++){
            var there=bag.getItem(n);
            if(there.getCount()==1 && ItemStack.isSameItemSameComponents(there,page))return n;
        }
        return -1;
    }
    boolean fold(Container bag){
        if(stage!=FOLDED || slot(bag)>=0)return false;
        int n=WindowOrder.empty(bag);
        if(n<0)return false;
        bag.setItem(n,sheet());
        return true;
    }
    boolean pass(NavePage next,Container from,Container to){
        if(next==this || !next.paper.equals(paper) || next.stage!=stage+1 || holder().equals(next.holder())
            || from==to || slot(to)>=0)return false;
        int take=slot(from),place=WindowOrder.empty(to);
        if(take<0 || place<0)return false;
        var sheet=from.removeItem(take,1);
        if(sheet.isEmpty())return false;
        to.setItem(place,sheet);
        return true;
    }
    boolean annotate(NavePage after,Container bag){
        if(stage!=UNREAD || after.stage!=WRITTEN || !after.paper.equals(paper))return false;
        int slot=slot(bag);
        if(slot<0)return false;
        bag.getItem(slot).set(DataComponents.LORE,after.ink());
        bag.setChanged();
        return true;
    }
}
