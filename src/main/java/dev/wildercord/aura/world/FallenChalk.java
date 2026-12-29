package dev.wildercord.aura.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.LifeHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/** A single line on this school's attendance roll. Dates are in the
 * world's calendar. The turn gap is measured on the simulation clock.
 * A skipped morning can end a reservation but cannot award attendance. */
record FallenChalk(long court,long day,int phase,int turn,long after,
                   UUID messenger,Reply reply,UUID linen,int witnessed) {
    enum Reply { OPEN, PROMISED, KEPT, TOLD, WAITED, HERSELF, FORGIVEN }
    static final int EVENING=0, CLOSED=1, SUBSTITUTE=2, RESTED=3, WELL=4;
    static final int ARGUED=1, ARRANGED=2, ON_HAND=4, DEMONSTRATED=8, TAUGHT=16,
        WATCHED=32, RETURNED=64, THANKED=128, ASKED=256, COINS=512,
        REMEMBERED=1024, INFORMED=2048, FINISHED=4096, MISSED=8192, ACKNOWLEDGED=16384;
    private static final UUID NONE=LifeHistory.NONE;
    static final Codec<FallenChalk> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("court").forGetter(FallenChalk::court),
        Codec.LONG.fieldOf("injured").forGetter(FallenChalk::day),
        Codec.intRange(EVENING,WELL).fieldOf("lesson").forGetter(FallenChalk::phase),
        Codec.intRange(0,32).fieldOf("turn").forGetter(FallenChalk::turn),
        Codec.LONG.fieldOf("gap").forGetter(FallenChalk::after),
        UUIDUtil.CODEC.fieldOf("messenger").forGetter(FallenChalk::messenger),
        Codec.STRING.xmap(Reply::valueOf,Reply::name).fieldOf("reply").forGetter(FallenChalk::reply),
        UUIDUtil.CODEC.fieldOf("cloth").forGetter(FallenChalk::linen),
        Codec.INT.fieldOf("seen").forGetter(FallenChalk::witnessed)
    ).apply(i,FallenChalk::new));
    private static final class Register {
        static final AttachmentType<List<FallenChalk>> TYPE=AttachmentRegistry.create(
            Wildercord.id("spare_lessons"),b->b.persistent(CODEC.listOf()));
    }
    static void init(){java.util.Objects.requireNonNull(Register.TYPE);}
    static FallenChalk start(long court,long day){
        return new FallenChalk(court,day,EVENING,0,0,NONE,Reply.OPEN,NONE,0);
    }
    static @Nullable FallenChalk get(SectMember m){
        if(!SpareLesson.cast(m) || !(m.level() instanceof ServerLevel level))return null;
        for(var e:level.getAttachedOrElse(Register.TYPE,List.of())){
            if(e.court!=m.address())continue;
            var next=e.advance(level.getOverworldClockTime());
            return next==e?e:next.save(level);
        }
        return null;
    }
    FallenChalk save(ServerLevel level){
        var pages=new ArrayList<>(level.getAttachedOrElse(Register.TYPE,List.of()));
        pages.removeIf(e->e.court==court);
        pages.add(this);
        level.setAttached(Register.TYPE,List.copyOf(pages));
        return this;
    }
    FallenChalk advance(long time){
        long today=Math.floorDiv(time,24000L);
        int t=Math.floorMod(time,24000);
        int stage=today>day+1?WELL:today==day+1?(t<4770?SUBSTITUTE:RESTED):
            today==day && t>=15900?CLOSED:EVENING;
        if(stage<=phase)return this;
        var decision=switch(reply){
            case OPEN->Reply.HERSELF;
            case PROMISED->Reply.WAITED;
            default->reply;
        };
        return new FallenChalk(court,day,stage,turn,after,messenger,decision,linen,witnessed);
    }
    boolean seen(int bit){return (witnessed&bit)==bit;}
    boolean mayAsk(UUID person){return reply==Reply.PROMISED && messenger.equals(person);}
    boolean friend(UUID person){return messenger.equals(person) || linen.equals(person);}
    boolean hurtBy(UUID person){return messenger.equals(person) && (reply==Reply.TOLD || reply==Reply.WAITED);}
    boolean hasCloth(){return !linen.equals(NONE);}
    FallenChalk promise(UUID person){
        if(phase!=EVENING || reply!=Reply.OPEN || person.equals(NONE))return this;
        return new FallenChalk(court,day,phase,turn,after,person,Reply.PROMISED,linen,witnessed);
    }
    FallenChalk answer(UUID person,boolean privateWord){
        if(!mayAsk(person))return this;
        return new FallenChalk(court,day,phase,turn,after,messenger,privateWord?Reply.KEPT:Reply.TOLD,linen,witnessed);
    }
    FallenChalk apologize(UUID person){
        if(!hurtBy(person) || phase<WELL || !seen(ACKNOWLEDGED))return this;
        return new FallenChalk(court,day,phase,turn,after,messenger,Reply.FORGIVEN,linen,witnessed);
    }
    FallenChalk wrap(UUID person){
        if(hasCloth() || person.equals(NONE) || phase!=EVENING || hurtBy(person))return this;
        return new FallenChalk(court,day,phase,turn,after,messenger,reply,person,witnessed);
    }
    FallenChalk mark(int bit){return signal(turn,after,bit);}
    FallenChalk signal(int next,long when,int bit){
        return new FallenChalk(court,day,phase,next,when,messenger,reply,linen,witnessed|bit);
    }
}
