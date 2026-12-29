package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.ocean.LumiSeahorse;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** One temporary hand-feeding claim, never a second ownership list.
 * Preferences are innate. Appetite, trust, injuries and routes remain
 * in the same records as the animal's other days. */
public final class LumiBond {
    private LumiBond(){}
    public static final int PAUSE=48,CLAIM=1200;
    public enum Gesture{TASTE,PLEASED,TRUST,WAIT_FOR_RIDER,LANDING,AIR,INVITE}
    public record Offer(UUID diver,int points,long ready,long expires){
        public static final Offer NONE=new Offer(LifeHistory.NONE,0,0,0);
        public static final Codec<Offer> CODEC=RecordCodecBuilder.create(i->i.group(
                UUIDUtil.CODEC.fieldOf("diver").forGetter(Offer::diver),
                Codec.intRange(0,12).fieldOf("calm").forGetter(Offer::points),
                Codec.LONG.fieldOf("pause").forGetter(Offer::ready),
                Codec.LONG.fieldOf("until").forGetter(Offer::expires)
        ).apply(i,Offer::new));
        public boolean held(long now){
            return !diver.equals(LifeHistory.NONE) && now>=0 && now<expires && expires-now<=CLAIM;
        }
        public boolean allows(UUID p,long now){return !held(now) || diver.equals(p);}
        public boolean ready(UUID p,long now){
            return allows(p,now) && (now>=ready || ready-now>PAUSE);
        }
        public Offer feed(UUID p,long now,boolean favorite){
            if(p.equals(LifeHistory.NONE) || !ready(p,now))return this;
            int past=held(now)?points:0;
            return new Offer(p,Math.min(12,past+(favorite?3:2)),now+PAUSE,now+CLAIM);
        }
        public static Offer cooldown(long now){return new Offer(LifeHistory.NONE,0,now+PAUSE,0);}
    }
    public static int favorite(UUID actor){
        return Math.floorMod(Temperament.mix(Temperament.seed(actor)^0x91C59L),4);
    }
    static int threshold(int caution,int nerve,int fear){
        return Math.min(12,(caution>nerve?10:8)+Math.max(0,fear)/4);
    }
    public static boolean readyToTrust(LumiSeahorse mount,ServerPlayer p,Offer bite){
        return bite.diver().equals(p.getUUID()) && bite.points()>=threshold(Life.trait(mount,CAUTION),
                Life.trait(mount,COURAGE),Life.toward(mount,p.getUUID()).fear());
    }
    public static void paid(LumiSeahorse m,ServerPlayer p,Item food,int cost,Offer bite,boolean first){
        if(!Everyday.close(p,m))return;
        String key=BuiltInRegistries.ITEM.getKey(food).toString();
        var home=Everyday.ground(m);
        // The generic observer sees this visit at the end of the same
        // tick and does not award an additional meal.
        Everyday.keep(m,home.greet(p.getUUID(),FamiliarGround.here(m),key));
        String about=first?"lumi_first_trust":m.isTamed()?"reef_supper":m.isBaby()?"fed_the_foal":
                switch(bite.points()){
                    case 2,3->"met_by_the_kelp";
                    case 4,5->"one_open_palm";
                    case 6,7->"recognised_your_bubbles";
                    case 8,9->"lowered_the_crown";
                    default->"stayed_close";
                };
        Life.remember(m,p.getUUID(),FED,about,null,cost);
        if(first)Life.remember(p,m,SHARED,"lumi_first_trust");
    }
    static boolean knows(LifeHistory.Tie tie,boolean ridden){
        return (tie.familiarity()>=4 || ridden) && tie.fear()<Math.max(8,tie.trust())
                && tie.resentment()<15;
    }
    public static boolean knows(LumiSeahorse mount,ServerPlayer p){
        UUID person=p.getUUID();
        if(!Everyday.owner(mount).equals(person))return false;
        var home=Everyday.ground(mount);
        return knows(Life.toward(mount,person),home.rider().equals(person) && home.rides()>0);
    }
    public static int warningAir(int attention,int concern,int ties){
        return Math.clamp(68+(attention+concern)/4+Math.min(16,ties/3),68,130);
    }
    public static int response(LumiSeahorse mount,ServerPlayer p){
        return warningAir(Life.trait(mount,SENSITIVITY),Life.trait(mount,COMPASSION),
                Life.toward(mount,p.getUUID()).familiarity());
    }
    public record Rescue(UUID diver,long offered,double y,int air,boolean aboard){
        public boolean current(UUID who,long now){return diver.equals(who) && now>=offered && now-offered<=260;}
        public Rescue accepted(double boardedY){return aboard?this:new Rescue(diver,offered,boardedY,air,true);}
        public boolean surfaced(double height,int supply,boolean under){
            return aboard && !under && height-y>=1.0 && supply>=air+12;
        }
    }
    public static void breathe(LumiSeahorse mount,ServerPlayer p){
        if(!Everyday.owner(mount).equals(p.getUUID()) || mount.getControllingPassenger()!=p)return;
        var last=Life.history(p).last(Life.identity(mount),RESCUE);
        if(last!=null && p.level().getGameTime()-last.when()<24000)return;
        if(Life.remember(p,mount,RESCUE,"reef_crown"))
            Life.remember(mount,p,Life.history(mount).last(p.getUUID(),FIRST_SUCCESS)==null?
                    FIRST_SUCCESS:TRAINED,"up_for_air");
    }
    public static long sign(Gesture how,long now){return ((now+1)<<3)|(how.ordinal()+1);}
    public static float pose(long sign,long now,float partial){
        if(sign<=0)return 0;
        float age=now-((sign>>>3)-1)+partial;
        if(age<=0 || age>=40)return 0;
        int kind=(int)(sign&7);
        boolean flutter=kind==Gesture.PLEASED.ordinal()+1 || kind==Gesture.WAIT_FOR_RIDER.ordinal()+1;
        double wave=Math.sin(Math.PI*age/(flutter?20:40));
        float extent=kind==Gesture.TASTE.ordinal()+1?.48F:kind==Gesture.LANDING.ordinal()+1?.67F:
                kind==Gesture.INVITE.ordinal()+1?.36F:1;
        return (float)(extent*wave*wave);
    }
}
