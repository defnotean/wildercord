package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;

/** One real scale. Its owner can finish the work on her own while the
 * street is unloaded. Only people who meet her can see what she made. */
record MoonStitch(UUID finder,UUID cutter,long found,UUID guest,int plan,long agreed,long delivery,int wear,boolean shown){
    static final int OPEN=0,SLEEVE=1,BRAID=2,BLUE=3;
    static final int PROMISE=3,PAID=4,MISSED=5,SORRY=6;
    static final Codec<MoonStitch> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("finder").forGetter(MoonStitch::finder),
        UUIDUtil.CODEC.fieldOf("cutter").forGetter(MoonStitch::cutter),
        Codec.LONG.fieldOf("found").forGetter(MoonStitch::found),
        UUIDUtil.CODEC.fieldOf("guest").forGetter(MoonStitch::guest),
        Codec.intRange(OPEN,SORRY).fieldOf("plan").forGetter(MoonStitch::plan),
        Codec.LONG.fieldOf("agreed").forGetter(MoonStitch::agreed),
        Codec.LONG.fieldOf("delivery").forGetter(MoonStitch::delivery),
        Codec.intRange(OPEN,BLUE).fieldOf("wear").forGetter(MoonStitch::wear),
        Codec.BOOL.fieldOf("shown").forGetter(MoonStitch::shown)
    ).apply(i,MoonStitch::new));
    static MoonStitch foundBy(UUID finder,long now){
        return new MoonStitch(finder,NONE,now,NONE,OPEN,now,now,OPEN,false);
    }
    MoonStitch toldBy(UUID remi){
        return cutter.equals(NONE) && !remi.equals(finder) && !remi.equals(guest) && !remi.equals(NONE)
            ?new MoonStitch(finder,remi,found,guest,plan,agreed,delivery,wear,shown):this;
    }
    private static long morning(long at){
        return at-Math.floorMod(at,DAY)+DAY;
    }
    long noon(){return morning(agreed)+6000;}
    boolean valid(){
        if(finder.equals(NONE) || finder.equals(cutter) || finder.equals(guest)
                || !guest.equals(NONE) && guest.equals(cutter)
                || delivery<agreed || delivery>=noon() || plan!=PAID && agreed!=delivery
                || agreed<found || agreed>=morning(found) || found<Long.MIN_VALUE+DAY || found>Long.MAX_VALUE-2*DAY
                || plan<OPEN || plan>SORRY || wear<OPEN || wear>BLUE
                || guest.equals(NONE)!=(plan==OPEN) || shown && wear==OPEN)return false;
        return switch(plan){
            case OPEN->agreed==found && wear!=BLUE;
            case SLEEVE,BRAID->wear==OPEN || wear==plan;
            case PROMISE->wear==OPEN;
            case PAID->wear==OPEN || wear==BLUE;
            default->wear==SLEEVE || wear==BRAID;
        };
    }
    boolean personal(UUID who){return !who.equals(NONE) && guest.equals(who);}
    MoonStitch offer(UUID who,int choice,long now){
        if(plan!=OPEN || wear!=OPEN || choice<SLEEVE || choice>PROMISE || now<found || now>=morning(found)
                || who.equals(NONE) || who.equals(finder) || who.equals(cutter))return this;
        return new MoonStitch(finder,cutter,found,who,choice,now,now,OPEN,false);
    }
    MoonStitch paid(UUID who,long now){
        if(plan!=PROMISE || !personal(who) || now<agreed || now>=noon())return this;
        return new MoonStitch(finder,cutter,found,guest,PAID,agreed,now,OPEN,false);
    }
    boolean due(long now){
        // A late delivery still takes time to unravel and tie.
        if(wear!=OPEN || now<(plan==PROMISE?noon():morning(found)))return false;
        return plan!=PAID || now>=delivery+600;
    }
    MoonStitch settle(long now,int bold,int careful){
        if(!due(now))return this;
        int choice=switch(plan){
            case SLEEVE,BRAID->plan;
            case PAID->BLUE;
            default->bold>careful?BRAID:SLEEVE;
        };
        return new MoonStitch(finder,cutter,found,guest,plan==PROMISE?MISSED:plan,agreed,delivery,choice,false);
    }
    MoonStitch apologise(UUID who){
        return plan==MISSED && personal(who)?new MoonStitch(finder,cutter,found,guest,SORRY,agreed,delivery,wear,shown):this;
    }
    MoonStitch show(UUID neighbour){
        return wear!=OPEN && !shown && finder.equals(neighbour)?
            new MoonStitch(finder,cutter,found,guest,plan,agreed,delivery,wear,true):this;
    }
}
