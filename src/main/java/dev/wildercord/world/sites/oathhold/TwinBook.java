package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.sites.masters.SectSilk;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench;

/** The little brass box, the last working forge and up to sixteen
 * nearest friends chosen in person. Only its owner reads this book. */
public record TwinBook(int step,long blow,BlockPos town,List<Friend> friends,long flightDay){
    public static final int MADE=5;
    static final TwinBook EMPTY=new TwinBook(0,-1024,BlockPos.ZERO,List.of(),Long.MIN_VALUE);
    public TwinBook{friends=List.copyOf(friends);}
    public record Friend(int school,int seat,int campus,UUID actor,BlockPos gate,int turn,
                         long nextMail,int letters,int answer){
        static final Codec<Friend> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,15).fieldOf("school").forGetter(Friend::school),
            Codec.intRange(0,20).fieldOf("seat").forGetter(Friend::seat),
            Codec.INT.fieldOf("roll").forGetter(Friend::campus),
            UUIDUtil.CODEC.fieldOf("friend").forGetter(Friend::actor),
            BlockPos.CODEC.fieldOf("court").forGetter(Friend::gate),
            Codec.intRange(0,3).fieldOf("turn").forGetter(Friend::turn),
            Codec.LONG.fieldOf("due").forGetter(Friend::nextMail),
            Codec.intRange(0,1000000).fieldOf("letters").forGetter(Friend::letters),
            Codec.intRange(0,2).fieldOf("answer").forGetter(Friend::answer)
        ).apply(i,Friend::new));
        public Direction forward(){return RoyalMasonry.FACES[turn];}
        public BlockPos landing(){return gate.relative(forward(),-6);}
        public String name(){return SectCast.at(seat).nameIn(campus);}
        public String house(){return MastersRules.schoolId(school);}
        public boolean is(SectMember m){
            return m.school()==school && m.seat()==seat && m.getUUID().equals(actor);
        }
        public boolean livesHere(SectMember m){
            return m.resident() && is(m) && campus==m.campus() && gate.asLong()==m.address();
        }
        /** The pale ring, the coloured band and the lamp woven into
         * the actual floor of this school in its original orientation. */
        public boolean crest(ServerLevel world){
            var a=landing().below();
            var cloth=SectSilk.of(house());
            return world.hasChunkAt(a) && world.hasChunkAt(a.relative(forward(),-2)) &&
                world.getBlockState(a).is(net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE) &&
                world.getBlockState(a.relative(forward(),-1)).is(cloth.paint()) &&
                world.getBlockState(a.relative(forward(),-2)).is(cloth.light());
        }
        public Friend reply(long day,int choice){
            if(choice<1 || choice>2 || !due(day))return this;
            return new Friend(school,seat,campus,actor,gate,turn,day+1,Math.min(letters+1,1000000),choice);
        }
        public boolean due(long today){return today>=nextMail;}
    }
    static final Codec<TwinBook> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.intRange(0,5).fieldOf("made").forGetter(TwinBook::step),
        Codec.LONG.fieldOf("beat").forGetter(TwinBook::blow),
        BlockPos.CODEC.fieldOf("town").forGetter(TwinBook::town),
        Friend.CODEC.listOf(0,16).fieldOf("perches").forGetter(TwinBook::friends),
        Codec.LONG.fieldOf("far").forGetter(TwinBook::flightDay)
    ).apply(i,TwinBook::new));
    private static final class Data {
        static final AttachmentType<TwinBook> BOX=AttachmentRegistry.create(Wildercord.id("wings_in_brass"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
    }
    static void init(){java.util.Objects.requireNonNull(Data.BOX);}
    public static TwinBook read(Player p){return p.getAttachedOrElse(Data.BOX,EMPTY);}
    void write(ServerPlayer p){p.setAttached(Data.BOX,this);}
    public Friend friend(int school){
        for(var f:friends)if(f.school==school)return f;
        return null;
    }
    public boolean made(){return step==MADE;}
    public Bench next(){return switch(step){
        case 0->Bench.SONG;
        case 1->Bench.HEAT;
        case 2,3->Bench.HAMMER;
        case 4->Bench.BATH;
        default->null;
    };}
    TwinBook work(Bench at,BlockPos city,long t){
        if(at!=next() || step>0 && !town.equals(city))return this;
        if(at==Bench.HAMMER && (!WingForge.low(t) || step==3 && WingForge.beat(t)<=WingForge.beat(blow)))return this;
        return new TwinBook(step+1,t,city,friends,flightDay);
    }
    TwinBook perch(Friend f){
        if(!made() || f.school<0 || f.school>15)return this;
        var pairs=new ArrayList<>(friends);
        pairs.removeIf(q->q.school==f.school);
        pairs.add(f);
        return new TwinBook(step,blow,town,pairs,flightDay);
    }
    TwinBook away(long day){return new TwinBook(step,blow,town,friends,day);}
}
