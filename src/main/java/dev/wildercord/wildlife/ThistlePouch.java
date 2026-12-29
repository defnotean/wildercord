package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.wildlife.HedgehogRules.*;

/** One keeper, one favourite patch and at most one scheduled find.
 * Sample the ordinary chance once when scheduling, so reloading and
 * offering to help cannot reroll a failed attempt or mint more food. */
record ThistlePouch(UUID keeper,boolean tame,long began,long due,int find,
                    Optional<GlobalPos> patch,int plant,int visits,boolean shown,boolean left) {
    static final String KEY="thistle_forage";
    static final Codec<ThistlePouch> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("keeper").forGetter(ThistlePouch::keeper),
        Codec.BOOL.fieldOf("tame").forGetter(ThistlePouch::tame),
        Codec.LONG.fieldOf("began").forGetter(ThistlePouch::began),
        Codec.LONG.fieldOf("due").forGetter(ThistlePouch::due),
        Codec.intRange(-1,SEEDS).fieldOf("find").forGetter(ThistlePouch::find),
        GlobalPos.CODEC.optionalFieldOf("patch").forGetter(ThistlePouch::patch),
        Codec.intRange(-1,SEEDS).optionalFieldOf("plant",-1).forGetter(ThistlePouch::plant),
        Codec.intRange(0,7).optionalFieldOf("visits",0).forGetter(ThistlePouch::visits),
        Codec.BOOL.optionalFieldOf("shared",false).forGetter(ThistlePouch::shown),
        Codec.BOOL.optionalFieldOf("left",false).forGetter(ThistlePouch::left)
    ).apply(i,ThistlePouch::new));
    static ThistlePouch plan(UUID who,boolean tame,long now,boolean first,double wait,double chance,double gift){
        int delay=first?HedgehogRules.giftDelay(wait):HedgehogRules.tameGiftDelay(wait);
        int find=chance<GIFT_CHANCE?HedgehogRules.gift(gift):-1;
        return new ThistlePouch(who,tame,now,now+delay,find,Optional.empty(),-1,0,false,false);
    }
    boolean valid(boolean kept,UUID owner,long now){
        if(keeper.equals(LifeHistory.NONE) || tame!=kept || began<0 || now<began)return false;
        if(tame?!keeper.equals(owner):!trusts(now-began))return false;
        if(patch.isPresent()!=(visits>0 && plant>=0 && plant!=APPLE))return false;
        if(due==-1)return !tame && find==-1;
        return due>=began && due-began<=TAME_GIFT_MAX && (!shown || patch.isPresent() && plant>=0);
    }
    boolean pending(){return due>=0;}
    boolean ready(long now){return pending() && now>=due;}
    boolean known(GlobalPos at,int type){return patch.filter(at::equals).isPresent() && plant==type;}
    ThistlePouch show(GlobalPos at,int type){
        if(shown || !pending() || type<0 || type>SEEDS || type==APPLE)return this;
        int times=known(at,type)?Math.min(7,visits+1):1;
        return new ThistlePouch(keeper,tame,began,due,find<0?-1:type,Optional.of(at),type,times,true,false);
    }
    ThistlePouch apart(){
        if(patch.isEmpty() || left)return this;
        return new ThistlePouch(keeper,tame,began,due,find,patch,plant,visits,shown,true);
    }
    ThistlePouch after(long now,double wait,double chance,double gift){
        if(!ready(now))return this;
        if(!tame)return new ThistlePouch(keeper,false,began,-1,-1,patch,plant,visits,false,left);
        var next=plan(keeper,true,now,false,wait,chance,gift);
        return new ThistlePouch(keeper,true,now,next.due,next.find,patch,plant,visits,false,left);
    }
    static int sniff(int curiosity,int caution,int visits,int trust){
        return Math.clamp(42+caution/5-curiosity/7-Math.min(8,visits*2)-Math.min(5,trust/4),28,62);
    }
    static int waitFor(int patience,int familiar){return 50+patience+Math.min(24,familiar*2);}
    static int curlRemaining(long until,long now){return until>now?Math.clamp(until-now,0,CURL_TICKS):0;}
}
