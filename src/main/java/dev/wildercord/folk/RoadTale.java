package dev.wildercord.folk;

import dev.wildercord.cooking.CookingRules;
import dev.wildercord.cooking.Meals;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.RoadCompany.text;
import static dev.wildercord.folk.RoadTrip.id;

/** The place and the thing that actually happened there. Store a small
 * key inside each participant's existing bounded journal. Signed dishes
 * remain identifiable across recipe reordering and language changes. */
record RoadTale(RoadTrail.Stop stop,Turn event,String dish,long day) {
    enum Turn { MET, ARRIVED, WET, SHELTER, LEFT, DARK, DANGER, HELP, SUPPER, QUILT, SKETCH }

    static long day(ServerPlayer p){return Math.floorDiv(p.level().getOverworldClockTime(),24000);}
    String subject(String trade){
        return "road."+trade+".outing."+id(stop)+"."+id(event)+"."+dish+"."+day;
    }
    static @Nullable RoadTale parse(String trade,String subject){
        String prefix="road."+trade+".outing.";
        if(!subject.startsWith(prefix))return null;
        String[] t=subject.substring(prefix.length()).split("\\.",-1);
        if(t.length!=4)return null;
        try{
            var stop=RoadTrail.Stop.valueOf(t[0].toUpperCase(Locale.ROOT));
            var turn=Turn.valueOf(t[1].toUpperCase(Locale.ROOT));
            if(turn==Turn.SUPPER && CookingRules.RECIPES.stream().noneMatch(r->r.id().equals(t[2])))return null;
            return new RoadTale(stop,turn,t[2],Long.parseLong(t[3]));
        }catch(IllegalArgumentException ex){
            return null;
        }
    }

    /** A third person only witnesses an arrival or a meal if still there. */
    static void record(Mob worker,ServerPlayer p,RoadTrip a,Turn event,int cost,@Nullable Mob host){
        var route=a.trail().orElseThrow();
        RoadReplies.outing(worker,p,a,event,host);
        String meal=event==Turn.SUPPER?route.recipe():"-";
        String note=new RoadTale(route.stop(),event,meal,day(p)).subject(a.job());
        var kind=switch(event){
            case ARRIVED, WET, MET -> LifeHistory.Event.TRIP;
            case SUPPER -> LifeHistory.Event.SHARED;
            case QUILT, SKETCH, SHELTER -> LifeHistory.Event.CONFIDENCE;
            case LEFT, DARK, DANGER -> LifeHistory.Event.REFUSED;
            case HELP -> LifeHistory.Event.REPAIR;
        };
        var last=Life.history(worker).last(Life.identity(p),kind);
        if(last!=null && note.equals(last.subject()) && last.when()+1200>p.level().getGameTime())return;
        Life.remember(worker,Life.identity(p),kind,note,host,cost);
        Life.remember(p,Life.identity(worker),kind,note,host,cost);
        if(host!=null)Life.remember(host,Life.identity(worker),LifeHistory.Event.MET,note,p,0);
    }

    static LifeHistory.@Nullable Memory last(Mob worker,RoadHand job,ServerPlayer p){
        var history=Life.history(worker).memories();
        var friend=Life.identity(p);
        for(int i=history.size()-1;i>=0;i--){
            var past=history.get(i);
            if(past.other().equals(friend) && parse(job.id,past.subject())!=null)return past;
        }
        return null;
    }

    static LifeHistory.@Nullable Memory newer(Mob worker,RoadHand job,ServerPlayer p,LifeHistory.Memory ordinary){
        var tale=last(worker,job,p);
        return tale!=null && (ordinary==null || tale.when()>=ordinary.when())?tale:null;
    }

    String reply(){return "after."+id(event);}
    String destination(){return "destination."+id(stop);}
    Object[] details(LifeHistory.Memory entry){
        var spot=entry.where();
        Component dishName=event==Turn.SUPPER && Meals.MEALS.containsKey(dish)?
                Meals.MEALS.get(dish).getDefaultInstance().getHoverName():Component.empty();
        return new Object[]{text(destination()),spot.getX(),spot.getZ(),dishName};
    }

    Component recall(LifeHistory.Memory entry){
        return text(reply(),details(entry));
    }
}
