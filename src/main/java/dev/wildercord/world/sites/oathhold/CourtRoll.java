package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** Two Names on the Cloth. Bits within each road remember both speakers,
 * the provisional grant, its use, delivery and filing. Only the school can
 * commit the choice. The person who accepted it keeps the return address. */
public record CourtRoll(long ink,List<Host> hosts,int scrolls){
    public static final CourtRoll EMPTY=new CourtRoll(0,List.of(),0);
    private static final int BOTH=3,OFFERED=4,LESSON=8,GIVEN=16,FILED=32;
    public CourtRoll{hosts=List.copyOf(hosts);}

    public record Host(int school,int seat,int campus,UUID who,BlockPos gate,long day){
        static final Codec<Host> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,15).fieldOf("school").forGetter(Host::school),
            Codec.intRange(0,20).fieldOf("seat").forGetter(Host::seat),
            Codec.INT.fieldOf("campus").forGetter(Host::campus),
            UUIDUtil.CODEC.fieldOf("who").forGetter(Host::who),
            BlockPos.CODEC.fieldOf("gate").forGetter(Host::gate),
            Codec.LONG.fieldOf("day").forGetter(Host::day)
        ).apply(i,Host::new));
        public static Host of(SectMember m){
            return new Host(m.school(),m.seat(),m.campus(),m.getUUID(),BlockPos.of(m.address()),Long.MIN_VALUE);
        }
        public Petition petition(){return Petition.forSchool(MastersRules.schoolId(school));}
        public String name(){return SectCast.at(seat).nameIn(campus);}
        public boolean is(SectMember m){
            return who.equals(m.getUUID()) && seat==m.seat() && school==m.school();
        }
        public boolean here(SectMember m){return m.resident() && is(m) && campus==m.campus() && gate.asLong()==m.address();}
        Host returned(long time){return new Host(school,seat,campus,who,gate,time);}
    }
    static final Codec<CourtRoll> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("ink").forGetter(CourtRoll::ink),
        Host.CODEC.listOf(0,8).fieldOf("hosts").forGetter(CourtRoll::hosts),
        Codec.intRange(0,2).fieldOf("scrolls").forGetter(CourtRoll::scrolls)
    ).apply(i,CourtRoll::new));
    private static final class Data {
        static final AttachmentType<CourtRoll> BOOK=AttachmentRegistry.create(Wildercord.id("petition_roll"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
    }
    static void init(){java.util.Objects.requireNonNull(Data.BOOK);CourtMap.init();HearingBook.init();}
    public static CourtRoll of(Player p){return p.getAttachedOrElse(Data.BOOK,EMPTY);}
    public void save(ServerPlayer p){p.setAttached(Data.BOOK,this);}

    public int state(Petition p){return (int)(ink>>>(8*p.road.slot))&63;}
    private CourtRoll write(Petition p,int value){
        long changed=(long)(value^state(p))<<(8*p.road.slot);
        return changed==0?this:new CourtRoll(ink^changed,hosts,scrolls);
    }
    public boolean heard(Petition p,boolean drill){return (state(p)&(drill?2:1))!=0;}
    public boolean both(Petition p){return (state(p)&BOTH)==BOTH;}
    public boolean offered(Petition p){return (state(p)&OFFERED)!=0;}
    public boolean drill(Petition p){return (state(p)&LESSON)!=0;}
    public boolean delivered(Petition p){return (state(p)&GIVEN)!=0;}
    public boolean filed(Petition p){return (state(p)&FILED)!=0;}
    public int count(){return Long.bitCount(ink&0x2020202020202020L);}
    public int available(){return Math.max(0,count()/4-scrolls);}
    public @Nullable Host host(Petition p){
        for(var h:hosts)if(h.petition()==p)return h;
        return null;
    }
    public @Nullable Petition ready(){
        for(var p:Petition.ALL)if(delivered(p) && !filed(p) && host(p)!=null)return p;
        return null;
    }
    public CourtRoll hear(Petition p,boolean drill){
        return write(p,state(p)|(drill?2:1));
    }
    public CourtRoll pledge(Petition p,boolean drill){
        if(!both(p) || delivered(p))return this;
        return write(p,BOTH|OFFERED|(drill?LESSON:0));
    }
    public CourtRoll give(Petition p,Host signer){
        if(!both(p) || !offered(p) || signer.petition()!=p || delivered(p) || host(p)!=null || hosts.size()>=8)return this;
        var out=new ArrayList<>(hosts);
        out.add(signer);
        return new CourtRoll(write(p,state(p)|GIVEN).ink,out,scrolls);
    }
    public CourtRoll file(Petition p){
        return !delivered(p) || host(p)==null?this:write(p,state(p)|FILED);
    }
    public CourtRoll visit(Petition p,UUID person,long day){
        var h=host(p);
        if(!filed(p) || h==null || !h.who.equals(person) || h.day>=day)return this;
        var out=new ArrayList<>(hosts);
        out.set(out.indexOf(h),h.returned(day));
        return new CourtRoll(ink,out,scrolls);
    }
    public CourtRoll redeem(){
        return available()==0?this:new CourtRoll(ink,hosts,scrolls+1);
    }
}
