package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cooking.Meals;
import dev.wildercord.cooking.SchoolDish;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.world.sites.oathhold.MarinerRoute.Stop;

/** The back of the chart. A mark here names a recipe. It can lead to
 * any serving counter, a remembered friend and then back to town.
 * Never locate an undiscovered school or load the friend's chunk. */
public final class KitchenMap {
    private KitchenMap(){}
    private static final int[] GUIDE={15,56,119,148};
    private static final class Aprons {
        static final List<List<StreetCook>> BY_DISH=SchoolDish.ALL.stream().map(d->
            StreetCook.people().stream().filter(f->f.dish()==d).toList()).toList();
    }

    // Each nibble on this temporary sheet holds the order followed
    // by two independent marks for a portion and an address.
    static long stamp(SecondHelping book,SchoolDish d,boolean portion,boolean address){
        int status=book.returned(d)?3:book.answer(d)?2:book.packed(d)?1:0;
        return (long)(status|(portion?4:0)|(address?8:0))<<(4*d.ordinal());
    }
    static long ink(ServerPlayer p){
        var book=SecondHelping.read(p);
        long ink=0;
        int bag=0;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            var stack=p.getInventory().getItem(i);
            if(!stack.isEmpty() && stack.getItem() instanceof Meals.StreetMeal portion)bag|=portion.dish.bit();
        }
        for(var dish:SchoolDish.ALL)
            ink|=stamp(book,dish,(bag&dish.bit())!=0,friend(p,dish.ordinal())!=null);
        return ink;
    }
    private static int marks(long ink,int i){return (int)(ink>>>(4*i))&15;}
    public static boolean delivering(long ink,int i){return marks(ink,i)==13;}
    static int suggest(long ink){
        int ready=-1,known=-1,fresh=-1,waiting=-1;
        for(int i=0;i<SchoolDish.ALL.size();i++){
            int n=marks(ink,i);
            if((n&3)==2)return i;
            if(n==13 && ready==-1)ready=i;
            if((n&3)==1 && waiting==-1)waiting=i;
            if((n&3)==0 && fresh==-1)fresh=i;
            if((n&11)==8 && known==-1)known=i;
        }
        return ready>=0?ready:known>=0?known:waiting>=0?waiting:fresh>=0?fresh:0;
    }
    public static CourtRoll.@Nullable Host friend(Player p,int i){
        int school=SchoolDish.ALL.get(i).school;
        var last=CourtMap.read(p).atSchool(school);
        if(last!=null)return last;
        for(var h:CourtRoll.of(p).hosts())if(h.school()==school)return h;
        return null;
    }
    public static @Nullable BlockPos city(Player p,@Nullable BlockPos h){
        return h!=null?h:CourtMap.read(p).palace().orElse(null);
    }
    static StreetCook nearest(SchoolDish d,@Nullable BlockPos local){
        if(local==null)return StreetCook.serving(GuildSquare.get(GUIDE[d.ordinal()/4]),d);
        long best=Long.MAX_VALUE;
        StreetCook chosen=null;
        for(var f:Aprons.BY_DISH.get(d.ordinal())){
            long x=(long)local.getX()-f.counterX(),z=(long)local.getZ()-f.counterZ()-f.side();
            long distance=x*x+z*z;
            if(distance<best){best=distance;chosen=f;}
        }
        return chosen;
    }
    static BlockPos approach(StreetCook f){
        return new BlockPos(f.counterX(),2,f.counterZ()+f.side());
    }
    public static Stop stop(int i,long ink,@Nullable BlockPos local){
        var d=SchoolDish.ALL.get(i);
        var f=nearest(d,local);
        var name=f.square().name();
        var cost=KitchenTales.of(d).supply();
        int n=marks(ink,i);
        String hint=switch(n&3){
            case 3 -> name+" now trades three portions for one "+cost+". Every "+d.hall()+" cook knows your story.";
            case 2 -> "Tell the cook at "+name+" what you heard. Any "+d.hall()+" counter will take the reply.";
            case 1 -> (n&4)==0?"Out of portions? Bring one "+cost+" to "+name+". Your order is still open.":
                (n&8)==0?"Meet someone at "+d.hall()+". Speak again at 8 affinity so the swallow learns the way.":
                "Share a portion with your friend at "+d.hall()+" when they are hungry and free.";
            default -> "Ask the cook at "+name+" about "+d.hall()+". Choose the wrapping and take two portions.";
        };
        return new Stop(approach(f),d.title,hint,(n&3)==3);
    }
    public static Stop place(Player p,@Nullable BlockPos home,int index,long ink){
        var h=city(p,home);
        var meal=stop(index,ink,h==null?null:p.blockPosition().subtract(h));
        var friend=delivering(ink,index)?friend(p,index):null;
        if(friend==null)return meal;
        return new Stop(meal.local(),meal.name(),"Take a portion to "+friend.name()+" at "+
            SchoolDish.ALL.get(index).hall()+". The swallow knows the way. The map shows the cook.",false);
    }
    static @Nullable BlockPos destination(ServerPlayer p,MarinerChart.Pin pin,@Nullable BlockPos home,long ink){
        if(p.level().dimension()!=Level.OVERWORLD)return null;
        int n=pin.index(ink);
        var guest=delivering(ink,n)?friend(p,n):null;
        if(guest!=null){
            var who=p.level().getEntity(guest.who());
            if(who instanceof SectMember m && m.isAlive() && guest.here(m) &&
                guest.gate().closerToCenterThan(m.position(),130))return m.blockPosition();
            return guest.gate();
        }
        var h=city(p,home);
        if(h==null)return null;
        var cook=nearest(SchoolDish.ALL.get(n),p.blockPosition().subtract(h));
        return h.offset(approach(cook));
    }
}
