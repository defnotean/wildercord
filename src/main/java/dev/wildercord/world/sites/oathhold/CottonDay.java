package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import dev.wildercord.folk.LifeHistory;
import static java.lang.Math.*;

/** The sleeve belongs to one household. The offer and its answer are
 * separate from anyone's private recollection of that afternoon. */
public record CottonDay(BlockPos street,long day,int turn,long after,long limit,int choice,UUID visitor,
                        long answered,int cover,int outcome,int told) {
    static final int NONE=0, STRING=1, PROMISE=2, LIE=3, EXPOSED=4, QUIET=5, ADVICE=6, DELIVERED=7;
    static final int WORK=0, GRANTED=1, BROKEN=2, UNPICKED=3, PRIVATE=4, CORRECTED=5, CLOSED=6;
    static final int EAST=11, WEST=10, DANCER=12;
    static final String[] SCRIPT={"esme/thread","hua/still","esme/thumb","hua/finger",
        "esme/cover","hua/shoe","esme/shoes","valo/shop","hua/hush","valo/offer","esme/friend","hua/want"};
    static final int WAIT=SCRIPT.length;
    static final int FINISHED=WAIT+1;
    public static final Codec<CottonDay> CODEC=RecordCodecBuilder.create(i->i.group(
        BlockPos.CODEC.fieldOf("city").forGetter(CottonDay::street),
        Codec.LONG.fieldOf("day").forGetter(CottonDay::day),
        Codec.intRange(0,FINISHED).fieldOf("turn").forGetter(CottonDay::turn),
        Codec.LONG.fieldOf("next").forGetter(CottonDay::after),
        Codec.LONG.fieldOf("window").forGetter(CottonDay::limit),
        Codec.intRange(0,DELIVERED).fieldOf("choice").forGetter(CottonDay::choice),
        UUIDUtil.CODEC.optionalFieldOf("visitor",LifeHistory.NONE).forGetter(CottonDay::visitor),
        Codec.LONG.optionalFieldOf("at",-1L).forGetter(CottonDay::answered),
        Codec.intRange(0,2).optionalFieldOf("cover",0).forGetter(CottonDay::cover),
        Codec.intRange(0,CLOSED).optionalFieldOf("outcome",0).forGetter(CottonDay::outcome),
        Codec.intRange(0,7).optionalFieldOf("told",0).forGetter(CottonDay::told)
    ).apply(i,CottonDay::new));
    static CottonDay start(BlockPos street,long sky,long now){
        return new CottonDay(street.immutable(),floorDiv(sky,24000),0,now+9,now+2040,NONE,LifeHistory.NONE,-1,0,WORK,0);
    }
    static int role(String key){return key.startsWith("hua/")?EAST:key.startsWith("esme/")?DANCER:WEST;}
    long deadline(){return day*24000+29600;}
    long birthday(){return day*24000+8000;}
    boolean onStage(long now){return turn<FINISHED && now<=limit;}
    boolean open(long sky){return outcome==WORK && choice==NONE && turn>=4 && sky>=birthday() && sky<deadline();}
    boolean owe(UUID p,long sky){
        return visitor.equals(p) && choice==PROMISE && sky>=answered && sky<deadline() && outcome==WORK;
    }
    boolean timeOff(long sky){
        long hour=sky-(day+1)*24000;
        return outcome==WORK && hour>=80 && hour<5630 && choice!=EXPOSED && choice!=LIE && turn>=5;
    }
    boolean early(long sky){return sky>=birthday() && sky<deadline();}
    boolean friend(UUID who){
        return visitor.equals(who) && (outcome==GRANTED || outcome==PRIVATE || outcome==CORRECTED);
    }
    CottonDay advance(int next,long now,int ticks){
        return new CottonDay(street,day,next,now+ticks,limit,choice,visitor,answered,cover,outcome,told);
    }
    CottonDay relief(int state){
        return new CottonDay(street,day,turn,after,limit,choice,visitor,answered,state,outcome,told);
    }
    boolean knows(int id){return (told & (1<<(id-WEST)))!=0;}
    CottonDay tell(int id){
        return new CottonDay(street,day,turn,after,limit,choice,visitor,answered,cover,outcome,told|(1<<(id-WEST)));
    }
    CottonDay choose(int action,UUID who,long sky,long now){
        if(action<STRING || action>DELIVERED || who.equals(LifeHistory.NONE))return this;
        if(action==DELIVERED?!owe(who,sky):!open(sky))return this;
        return new CottonDay(street,day,FINISHED,now,limit,action,who,sky,cover,WORK,told);
    }
    /** Only one transition can settle a promise. Advancing calendar time
     * is meaningful. A rollback never reverses a delivery or reopens it. */
    CottonDay resolve(long sky,long now){
        var d=this;
        if(turn<FINISHED && (now>=limit || sky>=(day+1)*24000))
            d=advance(FINISHED,now,0);
        if(outcome!=WORK || sky<deadline())return d;
        int result=switch(choice){
            case DELIVERED,STRING->GRANTED;
            case PROMISE,LIE->BROKEN;
            case EXPOSED->CLOSED;
            case QUIET->PRIVATE;
            case ADVICE->CORRECTED;
            default->UNPICKED;
        };
        return new CottonDay(street,day,FINISHED,d.after,limit,choice,visitor,answered,cover,result,told);
    }
}
