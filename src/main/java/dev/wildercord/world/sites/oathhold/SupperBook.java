package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static dev.wildercord.world.sites.oathhold.Lane.Use;

/** Personal invitations. Each trade can set one extra place. The name
 * belongs to the particular person we helped, even after leaving the
 * city. The other members of their trade know who invited us. */
public record SupperBook(List<Seat> guests,Optional<Seat> promise,List<Long> days){
    private static final Use[] USES=Use.values();
    public static final SupperBook EMPTY=new SupperBook(List.of(),Optional.empty(),List.of(-1L,-1L,-1L,-1L));
    public record Seat(int trade,UUID person,String name,BlockPos home,BlockPos shop,BlockPos source,boolean second){
        static final Codec<Seat> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,15).fieldOf("trade").forGetter(Seat::trade),
            UUIDUtil.CODEC.fieldOf("person").forGetter(Seat::person),
            Codec.STRING.fieldOf("name").forGetter(Seat::name),
            BlockPos.CODEC.fieldOf("home").forGetter(Seat::home),
            BlockPos.CODEC.fieldOf("counter").forGetter(Seat::shop),
            BlockPos.CODEC.fieldOf("supplier").forGetter(Seat::source),
            Codec.BOOL.fieldOf("second").forGetter(Seat::second)
        ).apply(i,Seat::new));
        public Use craft(){return USES[trade];}
        public String sign(){return LaneTrade.at(craft()).sign();}
        public TableStory tale(){return TableStory.of(craft());}
        public String supply(){
            var stock=LaneTrade.at(tale().need());
            return "1 × "+stock.goods().getDefaultInstance().getHoverName().getString()+" from "+stock.sign()+
                " "+address(source);
        }
        public String delivery(){
            return name+" · home "+address(home)+" · counter "+address(shop);
        }
    }
    public static final Codec<SupperBook> CODEC=RecordCodecBuilder.create(i->i.group(
        Seat.CODEC.listOf(0,16).fieldOf("people").forGetter(SupperBook::guests),
        Seat.CODEC.optionalFieldOf("next").forGetter(SupperBook::promise),
        Codec.LONG.listOf(4,4).fieldOf("supper").forGetter(SupperBook::days)
    ).apply(i,SupperBook::new));

    public SupperBook {
        guests=List.copyOf(guests);
        days=List.copyOf(days);
    }
    private static final class Data {
        static final AttachmentType<SupperBook> BOOK=AttachmentRegistry.create(Wildercord.id("table"),
            b->b.persistent(CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();WindowOrder.init();}
    public static SupperBook of(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,EMPTY);}
    void keep(ServerPlayer p){p.setAttached(Data.BOOK,this);}

    public static Use work(LaneTrip shift){
        var doors=shift.shops();
        return (shift.keeper()?doors.getFirst():doors.getLast()).trade();
    }
    static Seat offer(OathholdCitizen m,boolean second){
        var shift=m.errand();
        var craft=work(shift);
        var at=m.workplace();
        var window=shift.shops().stream().filter(l->l.trade()==craft).findFirst().orElseThrow();
        Lane supply=Whereabouts.closest(window.x(1),window.z(),TableStory.of(craft).need());
        return new Seat(craft.ordinal(),m.getUUID(),m.neighbourName(),at,
            shift.spot(at,window,1,0),shift.spot(at,supply,1,0),second);
    }
    public Seat host(Use craft){
        for(var who:guests)if(who.craft()==craft)return who;
        return null;
    }
    public int count(int ward){
        int n=0;
        for(var who:guests)if(who.craft().ward()==ward)n++;
        return n;
    }
    public int wards(){
        int all=0;
        for(var who:guests)all|=1<<who.craft().ward();
        return Integer.bitCount(all);
    }
    public boolean knows(UUID person){
        for(var seat:guests)if(seat.person.equals(person))return true;
        return false;
    }
    public SupperBook accept(Seat s){
        if(host(s.craft())!=null || promise.isPresent() || knows(s.person))return this;
        return new SupperBook(guests,Optional.of(s),days);
    }
    public SupperBook decline(){return promise.isEmpty()?this:new SupperBook(guests,Optional.empty(),days);}
    public SupperBook returnTo(UUID id,Use trade){
        var invite=promise.orElse(null);
        if(invite==null || !invite.person.equals(id) || invite.craft()!=trade
              || host(trade)!=null || knows(id))return this;
        var list=new ArrayList<>(guests);
        list.add(invite);
        return new SupperBook(list,Optional.empty(),days);
    }
    public SupperBook eat(Use craft,long day){
        int ward=craft.ward();
        if(host(craft)==null || days.get(ward)>=day)return this;
        var next=new ArrayList<>(days);
        next.set(ward,day);
        return new SupperBook(guests,promise,next);
    }
    static String address(BlockPos b){return "("+b.getX()+", "+b.getZ()+")";}
    public static String status(ServerPlayer player){
        var b=of(player);
        return "   ·   Supper "+b.guests.size()+"/16"+(b.promise.isEmpty()?"":"  ·  /adventurer supper");
    }
    static int directions(ServerPlayer p){
        var b=of(p);
        var msg=Component.literal("A place at supper    ·    "+b.guests.size()+"/16   ·   "+b.wards()+" of 4 wards")
            .withStyle(ChatFormatting.GOLD);
        if(b.promise.isEmpty()){
            msg.append(Component.literal("\nTalk with a feather or satchel by a side window. Ask about supper.").withStyle(ChatFormatting.WHITE));
        }else{
            var h=b.promise.get();
            msg.append(Component.literal("\n"+h.delivery()+"\n"+h.supply()+"\nSpeak again with your feather. Bring plain goods in your pack.").withStyle(ChatFormatting.WHITE));
        }
        for(var who:b.guests){
            msg.append(Component.literal("\n"+who.sign()+"   ·   "+who.delivery()).withStyle(ChatFormatting.AQUA));
        }
        if(!b.guests.isEmpty())msg.append(Component.literal("\nReturn to these trades for a meal once a day in each ward.").withStyle(ChatFormatting.YELLOW));
        msg.append(Component.literal("\nThe Long Table at the Gilded Lantern   ·   /adventurer supper boats").withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(msg);
        return 1;
    }
}
