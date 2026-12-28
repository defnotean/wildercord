package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectMember;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.Stop;

/** A street map handles the arches and signing tables. A pressed
 * flower in that map is the return address of a friend. No structure
 * searches, chunk tickets, or positions received from a visitor. */
public record CourtMap(Optional<BlockPos> palace,List<CourtRoll.Host> friends) {
    public static final int DESK=8,USHER=9;
    public static final CourtMap EMPTY=new CourtMap(Optional.empty(),List.of());
    public CourtMap{friends=List.copyOf(friends);}
    static final Codec<CourtMap> CODEC=RecordCodecBuilder.create(i->i.group(
        BlockPos.CODEC.optionalFieldOf("town").forGetter(CourtMap::palace),
        CourtRoll.Host.CODEC.listOf(0,16).fieldOf("friends").forGetter(CourtMap::friends)
    ).apply(i,CourtMap::new));
    private static final class Data {
        static final AttachmentType<CourtMap> PAGES=AttachmentRegistry.create(Wildercord.id("high_court_addresses"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
    }
    static void init(){java.util.Objects.requireNonNull(Data.PAGES);}
    public static CourtMap read(Player visitor){return visitor.getAttachedOrElse(Data.PAGES,EMPTY);}

    // Both the hearing room and the market can supply the way back
    // into town. The position must come from an occupied city.
    static void hearing(ServerPlayer p){
        var at=Playbill.watching(p);
        if(at==null || p.level().dimension()!=Level.OVERWORLD)return;
        var before=read(p);
        if(!at.origin().equals(before.palace.orElse(null)))
            p.setAttached(Data.PAGES,new CourtMap(Optional.of(at.origin()),before.friends));
    }

    CourtMap meet(CourtRoll.Host resident){
        if(resident.equals(friend(resident.petition())))return this;
        var list=new ArrayList<>(friends);
        list.removeIf(a->a.school()==resident.school());
        list.add(resident);
        return new CourtMap(palace,list);
    }

    public static void visit(ServerPlayer p,SectMember who){
        if(!who.resident() || p.level().dimension()!=Level.OVERWORLD || Friendship.of(p,who).affinity()<8)return;
        var home=CourtRoll.Host.of(who);
        if(!home.gate().closerToCenterThan(who.position(),130))return;
        var before=read(p);
        var after=before.meet(home);
        if(after!=before)p.setAttached(Data.PAGES,after);
    }
    private CourtRoll.@Nullable Host friend(Petition q){
        // The most recent visit wins the unassigned hearing. Keep
        // both schools for meals. A signed hearing still wins below.
        for(int n=friends.size()-1;n>=0;n--)if(friends.get(n).petition()==q)return friends.get(n);
        return null;
    }
    CourtRoll.@Nullable Host atSchool(int school){
        for(var h:friends)if(h.school()==school)return h;
        return null;
    }
    public CourtRoll.@Nullable Host address(CourtRoll book,int index){
        if(!hearing(index))return null;
        var q=Petition.ALL.get(index);
        var first=book.host(q);
        return first!=null?first:friend(q);
    }
    public static boolean hearing(int n){return n>=0 && n<DESK;}

    /** A crown marks the city. The other side of its ticket leads to
     * someone met in person, even after saving and coming back later.
     * Refine the destination only for someone actually at that school. */
    static @Nullable BlockPos destination(ServerPlayer p,MarinerChart.Pin pin,@Nullable BlockPos city){
        var b=CourtRoll.of(p);
        int n=pin.index(b.ink());
        var back=read(p);
        var gate=back.address(b,n);
        if(pin.school() && gate==null)return null;
        if(gate!=null){
            var q=Petition.ALL.get(n);
            if(pin.school() || pin.stop()<0 && b.offered(q) && !b.delivered(q)){
                var m=p.level().getEntity(gate.who());
                if(m instanceof SectMember a && a.isAlive() && gate.here(a)
                    && gate.gate().closerToCenterThan(a.position(),130))return a.blockPosition();
                return gate.gate();
            }
        }
        var home=city==null?back.palace.orElse(null):city;
        return home==null?null:home.offset(local(n));
    }

    static int suggest(long ink){
        var b=new CourtRoll(ink,List.of(),0);
        for(var q:Petition.ALL)if(b.delivered(q) && !b.filed(q))return DESK;
        for(var q:Petition.ALL)if(!b.filed(q) && b.state(q)!=0)return q.road.slot;
        for(var q:Petition.ALL)if(!b.filed(q))return q.road.slot;
        return DESK;
    }
    private static BlockPos local(int n){
        if(n==DESK)return new BlockPos(-8,17,-112);
        if(n==USHER)return new BlockPos(5,17,-87);
        var q=Petition.ALL.get(n);
        return new BlockPos(AudienceHall.desk(q)-q.side,17,q.z);
    }
    static Stop stop(int n,long ink){
        var b=new CourtRoll(ink,List.of(),0);
        var spot=local(n);
        if(n==DESK){
            String hint=b.count()==8?"Ask any clerk about scrolls. Visit your eight friends to share a meal or practise together.":
                "Beyond the charter. Give a clerk a signed answer for two shards and 90 XP. Seals four and eight each earn a scroll.";
            return new Stop(spot,"The signing tables",hint,b.count()==8);
        }
        if(n==USHER)return new Stop(spot,"Jian at the arch",
            "Eight roads, one choice on each. Hear both sides. A pupil you know can sign. Ask Jian to find an unfinished hearing.",b.count()==8);
        var q=Petition.ALL.get(n);
        var plan=q.claim(b.drill(q));
        String hint;
        if(b.filed(q))hint=plan.request()+". Sealed. Ask your friend at "+q.road.title+
            (b.drill(q)?" for another class.":" to share a meal.");
        else if(b.delivered(q))hint="Signed. Take the reply to any clerk at the long tables beyond the charter. Ask for a seal.";
        else if(b.offered(q))hint=plan.request()+". Show the cloth to a friend at "+q.road.title+
            " ("+q.road.schools+"). Ask about the school at 8 bond.";
        else if(b.both(q))hint="Speak to either of them. Compare the plans. You can change your mind until a friend signs.";
        else if(b.state(q)!=0)hint="Ask "+q.claim(b.heard(q,false)).name()+" to tell you their side. Then choose which plan goes to "+q.road.title+".";
        else hint="Look for "+q.kitchen.name()+" and "+q.lesson.name()+". Ask each what they'd do with one grant for "+q.road.title+".";
        return new Stop(spot,q.title,hint,b.filed(q));
    }
}
