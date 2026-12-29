package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Counts of ordinary, undamaged goods. The backup rod really changes
 * hands once. Anything personalised stays in its owner's inventory. */
record FishBasket(boolean spare,int cod,int salmon,int roast,int pink,int bread,int meals,int landings){
    static final FishBasket NEW=new FishBasket(true,0,0,0,0,0,0,0);
    private static final Codec<Integer> COUNT=Codec.intRange(0,64);
    static final Codec<FishBasket> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.BOOL.fieldOf("spare").forGetter(FishBasket::spare),
        COUNT.fieldOf("cod").forGetter(FishBasket::cod),
        COUNT.fieldOf("salmon").forGetter(FishBasket::salmon),
        COUNT.fieldOf("roast").forGetter(FishBasket::roast),
        COUNT.fieldOf("pink").forGetter(FishBasket::pink),
        COUNT.fieldOf("bread").forGetter(FishBasket::bread),
        Codec.INT.fieldOf("meals").forGetter(FishBasket::meals),
        Codec.INT.fieldOf("caught").forGetter(FishBasket::landings)
    ).apply(i,FishBasket::new));
    int raw(){return cod+salmon;}
    int hot(){return roast+pink;}
    FishBasket giveRod(){
        return spare?new FishBasket(false,cod,salmon,roast,pink,bread,meals,landings):this;
    }
    FishBasket add(int what,boolean caught){
        if(what<1 || what>2 || raw()+hot()>=6)return this;
        return new FishBasket(spare,cod+(what==1?1:0),salmon+(what==2?1:0),
            roast,pink,bread,meals,landings+(caught?1:0));
    }
    FishBasket toast(){
        return raw()>0?new FishBasket(spare,0,0,roast+cod,pink+salmon,bread,meals,landings):this;
    }
    FishBasket loaf(){
        return bread==0?new FishBasket(spare,cod,salmon,roast,pink,1,meals,landings):this;
    }
    FishBasket take(boolean hers){
        if(hers && bread>0)return new FishBasket(spare,cod,salmon,roast,pink,bread-1,meals+1,landings);
        if(hot()==0)return this;
        return new FishBasket(spare,cod,salmon,roast-(roast>0?1:0),pink-(roast==0?1:0),
            bread,meals+(hers?1:0),landings);
    }
    FishBasket fresh(){
        if(raw()==0)return this;
        return new FishBasket(spare,cod-(cod>0?1:0),salmon-(cod==0?1:0),roast,pink,bread,meals,landings);
    }
}
