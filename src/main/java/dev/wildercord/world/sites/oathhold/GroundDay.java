package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;
import static java.lang.Math.*;

/** Calendar for one particular pair at the gold stud on Lists Road.
 * Time can close a promise. It cannot earn a rehearsal or a friendship. */
record GroundDay(BlockPos city,UUID june,UUID willow,long morning,boolean steady,int turn,long next,
                 int choice,UUID guest,int pledge,int confidence,long last,boolean sorry) {
    static final int OPEN=0, ANCHOR=1, RED=2, QUIET=3, PUSH=4, SLEEVE=5, CHIME=6;
    static final int NONE=0, WAIT=1, HELD=2, MISSED=3;
    static final int STALLED=-1, NEW=0, LEARNING=1, LEADING=2;
    static final int BEGIN=1950, END=8300, REHEARSE=9700, DUE=11400, CLOSE=12100, LAST=10;
    static final Codec<GroundDay> CODEC=RecordCodecBuilder.<GroundDay>create(i->i.group(
        BlockPos.CODEC.fieldOf("city").forGetter(GroundDay::city),
        UUIDUtil.CODEC.fieldOf("standard").forGetter(GroundDay::june),
        UUIDUtil.CODEC.fieldOf("silk").forGetter(GroundDay::willow),
        Codec.LONG.fieldOf("day").forGetter(GroundDay::morning),
        Codec.BOOL.fieldOf("brave").forGetter(GroundDay::steady),
        Codec.intRange(0,LAST).fieldOf("turn").forGetter(GroundDay::turn),
        Codec.LONG.fieldOf("after").forGetter(GroundDay::next),
        Codec.intRange(OPEN,CHIME).fieldOf("choice").forGetter(GroundDay::choice),
        UUIDUtil.CODEC.fieldOf("guest").forGetter(GroundDay::guest),
        Codec.intRange(NONE,MISSED).fieldOf("promise").forGetter(GroundDay::pledge),
        Codec.intRange(STALLED,LEADING).fieldOf("practice").forGetter(GroundDay::confidence),
        Codec.LONG.fieldOf("last").forGetter(GroundDay::last),
        Codec.BOOL.fieldOf("apology").forGetter(GroundDay::sorry)
    ).apply(i,GroundDay::new)).validate(d->d.consistent()?DataResult.success(d):
        DataResult.error(()->"Inconsistent street rehearsal"));

    boolean consistent(){
        return !june.equals(willow) && (choice==OPEN)==guest.equals(LifeHistory.NONE)
            && (pledge!=NONE)==(choice==ANCHOR) && (pledge!=WAIT || confidence==NEW)
            && (confidence!=STALLED || choice==PUSH || pledge==MISSED)
            && (!sorry || confidence!=NEW && (choice==PUSH || pledge==MISSED));
    }
    static GroundDay first(BlockPos city,UUID june,UUID willow,long sky,long now,boolean steady){
        long dawn=sky-floorMod(sky,DAY);
        return new GroundDay(city.immutable(),june,willow,dawn,steady,0,now+15,OPEN,
            LifeHistory.NONE,NONE,NEW,dawn,false);
    }
    boolean owns(UUID id){return choice!=OPEN && guest.equals(id);}
    long tomorrow(){return morning+DAY;}
    long due(){return tomorrow()+DUE;}
    boolean speaking(long sky){return sky>=morning && sky<morning+END+1450 && turn<LAST;}
    boolean open(long sky){
        return choice==OPEN && turn>=4 && confidence==NEW && sky>=morning && sky<tomorrow()+REHEARSE;
    }
    boolean onTime(long sky){
        return pledge==WAIT && confidence==NEW && sky>=tomorrow()+REHEARSE && sky<due();
    }
    boolean strained(){return choice==PUSH || pledge==MISSED;}
    /** One session per new day. When Willow stops, give her two
     * mornings on her own or a full night after a personal apology. */
    boolean practice(long sky){
        int t=floorMod(sky,DAY);
        if(turn<4 || t<REHEARSE || t>=CLOSE || confidence==LEADING || sky<tomorrow())return false;
        return sky>=last+(confidence==STALLED && !sorry?2L:1L)*DAY;
    }
    long stamp(){
        return (morning<<18) ^ (turn>=4?1L:0L) ^ (long)choice<<1 ^ (long)pledge<<5 ^
            (long)(confidence+1)<<8 ^ (sorry?1L<<11:0L);
    }
    GroundDay advance(int at,long when){
        return new GroundDay(city,june,willow,morning,steady,at,when,choice,guest,pledge,confidence,last,sorry);
    }
    GroundDay choose(int what,UUID id,long sky,long now){
        if(!open(sky) || what<ANCHOR || what>CHIME || LifeHistory.NONE.equals(id))return this;
        return new GroundDay(city,june,willow,morning,steady,LAST,now,what,id,
            what==ANCHOR?WAIT:NONE,NEW,last,false);
    }
    GroundDay resolve(long sky){
        if(pledge!=WAIT || sky<due())return this;
        return attendance(MISSED);
    }
    GroundDay hold(UUID id,long sky){
        return owns(id) && onTime(sky)?attendance(HELD):this;
    }
    private GroundDay attendance(int answer){
        return new GroundDay(city,june,willow,morning,steady,turn,next,choice,guest,answer,confidence,last,sorry);
    }
    GroundDay apology(UUID id){
        if(sorry || confidence!=STALLED || !strained() || !owns(id))return this;
        return new GroundDay(city,june,willow,morning,steady,turn,next,choice,guest,pledge,confidence,last,true);
    }
    boolean encoreTime(long sky){
        int hour=floorMod(sky,DAY);
        return confidence==LEADING && choice==QUIET && hour>=920 && hour<1520 && sky>=last+DAY;
    }
    GroundDay encore(long sky){
        return !encoreTime(sky)?this:new GroundDay(city,june,willow,morning,steady,turn,next,
            choice,guest,pledge,confidence,sky-floorMod(sky,DAY),sorry);
    }
    GroundDay performed(long sky,long when){
        if(!practice(sky) || pledge==WAIT)return this;
        int step=confidence==NEW && strained()?STALLED:confidence==LEARNING?LEADING:LEARNING;
        return new GroundDay(city,june,willow,morning,steady,LAST,when,choice,guest,pledge,step,
            sky-floorMod(sky,DAY),sorry);
    }
}
