package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;
import static java.lang.Math.*;

/**
 * One piece of cloth, one appointment and one answer on the pier.
 * Calendar time settles the choice of material. Cutting it, passing
 * it to a neighbour and raising either light require the people there.
 */
record WickDay(BlockPos city,UUID alix,UUID leonid,long morning,boolean careful,
               int turn,long next,int choice,UUID visitor,int result,int hand,
               int invitation,int light,long litAt,int saw,boolean apology){
    static final int OPEN=0, GIFT=1, PROMISE=2, KEPT=3, UNPICK=4, BLAME=5;
    static final int PENDING=0, CLEAN=1, HEM=2, TORN=3, MISSED=4;
    static final int EMPTY=0, READY=1, OFFERED=2, PASSED=3, MENDING=4, MENDED=5;
    static final int SILENT=0, INVITED=1, ACCEPT=2, DECLINE=3, LATER=4, JOINED=5, ABSENT=6;
    static final int LAST=12;
    static final long NOON=DAY+6000,GRACE=NOON+1200;
    static final int DUSK=11700;
    static final Codec<WickDay> CODEC=RecordCodecBuilder.create(i->i.group(
        BlockPos.CODEC.fieldOf("city").forGetter(WickDay::city),
        UUIDUtil.CODEC.fieldOf("alix").forGetter(WickDay::alix),
        UUIDUtil.CODEC.fieldOf("leonid").forGetter(WickDay::leonid),
        Codec.LONG.fieldOf("morning").forGetter(WickDay::morning),
        Codec.BOOL.fieldOf("patient").forGetter(WickDay::careful),
        Codec.intRange(0,LAST).fieldOf("turn").forGetter(WickDay::turn),
        Codec.LONG.fieldOf("next").forGetter(WickDay::next),
        Codec.intRange(0,BLAME).fieldOf("choice").forGetter(WickDay::choice),
        UUIDUtil.CODEC.fieldOf("visitor").forGetter(WickDay::visitor),
        Codec.intRange(0,MISSED).fieldOf("result").forGetter(WickDay::result),
        Codec.intRange(0,MENDED).fieldOf("hand").forGetter(WickDay::hand),
        Codec.intRange(0,ABSENT).fieldOf("invitation").forGetter(WickDay::invitation),
        Codec.intRange(0,3).fieldOf("light").forGetter(WickDay::light),
        Codec.LONG.fieldOf("last_signal").forGetter(WickDay::litAt),
        Codec.intRange(0,3).fieldOf("seen").forGetter(WickDay::saw),
        Codec.BOOL.fieldOf("sorry").forGetter(WickDay::apology)
    ).apply(i,WickDay::new));

    static WickDay start(BlockPos city,UUID a,UUID l,long sky,long now,boolean careful){
        return new WickDay(city.immutable(),a,l,sky-floorMod(sky,DAY),careful,0,now+12,OPEN,
            LifeHistory.NONE,PENDING,EMPTY,SILENT,0,-1,0,false);
    }

    boolean owns(UUID who){return !visitor.equals(LifeHistory.NONE) && visitor.equals(who);}
    boolean broken(){return result==MISSED || choice==BLAME;}
    boolean cut(){return result==TORN || result==MISSED;}
    boolean happy(){return !broken() || hand==MENDED;}
    long tomorrow(){return morning+DAY;}
    long deadline(){return morning+GRACE;}
    boolean hearing(long sky){return turn<LAST && sky>=morning && sky<morning+11400;}
    boolean publicChoice(long sky){
        return choice==OPEN && result==PENDING && turn>=4 && sky>=morning && sky<tomorrow();
    }
    boolean owes(UUID who,long sky){
        return choice==PROMISE && result==PENDING && owns(who) && sky>=morning && sky<deadline();
    }
    boolean friends(UUID who){
        return owns(who) && hand>=PASSED && happy();
    }

    /** Idle talk turns can advance while a menu is closed. Once a visitor
     * commits or the tide changes, an old choice must be shown again. */
    long stamp(){
        return (morning<<24) ^ (turn<4?0:1) ^ (long)choice<<1 ^ (long)result<<4 ^
            (long)hand<<7 ^ (long)invitation<<10 ^ (long)light<<13 ^ (apology?1<<17:0);
    }

    WickDay at(int line,long when){
        return new WickDay(city,alix,leonid,morning,careful,line,when,choice,visitor,
            result,hand,invitation,light,litAt,saw,apology);
    }
    WickDay choose(int action,UUID who,long sky,long now){
        if(action<1 || action>BLAME || LifeHistory.NONE.equals(who))return this;
        if(action==KEPT?!owes(who,sky):!publicChoice(sky))return this;
        return new WickDay(city,alix,leonid,morning,careful,LAST,now,action,who,
            PENDING,EMPTY,SILENT,0,-1,0,false);
    }
    WickDay settle(long sky){
        if(result!=PENDING || turn<4 || sky<morning)return this;
        if(sky<(choice==GIFT || choice==KEPT?tomorrow()+1800:deadline()))return this;
        int path=switch(choice){
            case GIFT,KEPT -> CLEAN;
            case UNPICK -> HEM;
            case BLAME -> TORN;
            case PROMISE -> MISSED;
            default -> careful?HEM:TORN;
        };
        return new WickDay(city,alix,leonid,morning,careful,LAST,next,choice,visitor,
            path,EMPTY,SILENT,0,-1,0,false);
    }
    WickDay handling(int state,long when){
        return new WickDay(city,alix,leonid,morning,careful,turn,when,choice,visitor,
            result,state,invitation,light,litAt,saw,apology);
    }
    WickDay sorry(UUID who){
        if(apology || !broken() || hand!=PASSED || !owns(who))return this;
        return new WickDay(city,alix,leonid,morning,careful,turn,next,choice,visitor,
            result,hand,invitation,light,litAt,saw,true);
    }
    WickDay invite(int state){
        return new WickDay(city,alix,leonid,morning,careful,turn,next,choice,visitor,
            result,hand,state,light,litAt,saw,apology);
    }
    WickDay answer(int answer,UUID who){
        if(!friends(who) || invitation!=INVITED || answer<ACCEPT || answer>LATER)return this;
        return invite(answer);
    }
    /** Two physical flash events make one signal. The spectator needs
     * a clear view at each event. A late visitor can see only the tail. */
    WickDay flash(long sky,long when,boolean present){
        if(hand<PASSED || light>=2 || sky<tomorrow() || sky<litAt)return this;
        int seen=saw | (present && friends(visitor) && invitation==ACCEPT?1<<light:0);
        return new WickDay(city,alix,leonid,morning,careful,turn,when,choice,visitor,result,
            hand,invitation,light+1,sky,seen,apology);
    }
    WickDay finish(long now){
        if(light!=2 || now<next)return this;
        int answer=saw==3?JOINED:invitation==ACCEPT?ABSENT:invitation==INVITED?DECLINE:invitation;
        return new WickDay(city,alix,leonid,morning,careful,turn,now,choice,visitor,result,
            hand,answer,3,litAt,saw,apology);
    }
}
