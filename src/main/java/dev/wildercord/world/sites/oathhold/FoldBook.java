package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.cooking.Fold;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** A lesson is personal. The first correct press commits the ingredients.
 * There is no deadline or spoilage. A half finished order stays on the
 * board through a conversation, a death or a week away. */
public record FoldBook(int known,int cooked,int served,int mark,int choice,int presses,long readyAt) {
    public static final int STEAM=61;
    public static final FoldBook BLANK=new FoldBook(0,0,0,0,0,0,0);
    static final Codec<FoldBook> SAVE=RecordCodecBuilder.create(i->i.group(
        Codec.intRange(0,7).fieldOf("learned").forGetter(FoldBook::known),
        Codec.intRange(0,7).fieldOf("cooked").forGetter(FoldBook::cooked),
        Codec.intRange(0,7).fieldOf("served").forGetter(FoldBook::served),
        Codec.intRange(0,2).fieldOf("signature").forGetter(FoldBook::mark),
        Codec.intRange(0,3).fieldOf("dish").forGetter(FoldBook::choice),
        Codec.intRange(0,5).fieldOf("pressed").forGetter(FoldBook::presses),
        Codec.LONG.fieldOf("ready").forGetter(FoldBook::readyAt)
    ).apply(i,FoldBook::new));
    static final StreamCodec<ByteBuf,FoldBook> WIRE=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,FoldBook::bits,ByteBufCodecs.VAR_LONG,FoldBook::readyAt,FoldBook::read);
    public FoldBook {
        if((known&~7)!=0 || (cooked&~known)!=0 || (served&~cooked)!=0 || mark<0 || mark>2 ||
            mark!=0 && served!=7 || choice<0 || choice>3 ||
            choice!=0 && (known&1<<(choice-1))==0)
            throw new IllegalArgumentException("Impossible kitchen order");
        int n=choice==0?0:Fold.ALL.get(choice-1).length();
        if(presses<0 || presses>n || readyAt<0 || readyAt>0 && (choice==0 || presses!=n))
            throw new IllegalArgumentException("Impossible number of folds");
    }
    private int bits(){return known|cooked<<3|served<<6|mark<<9|choice<<11|presses<<13;}
    private static FoldBook read(int n,long ready){
        return new FoldBook(n&7,n>>3&7,n>>6&7,n>>9&3,n>>11&3,n>>>13,ready);
    }
    public Fold dish(){return choice==0?null:Fold.ALL.get(choice-1);}
    public boolean knows(Fold f){return (known&f.bit())!=0;}
    public boolean made(Fold f){return (cooked&f.bit())!=0;}
    public boolean sent(Fold f){return (served&f.bit())!=0;}
    public boolean needsFood(){return choice>0 && presses==0 && made(dish());}
    public int portions(){return mark==0?2:3;}
    public boolean basket(){return choice!=0 && presses==dish().length();}
    public boolean done(long time){return readyAt>0 && time>=readyAt;}
    /** Customer's left, middle, right, then the high basket and the low basket. */
    public int next(){
        if(choice==0)return -1;
        if(!basket())return 508+dish().pinch(presses);
        return readyAt==0?511:507;
    }
    public FoldBook learn(Fold f){
        if(knows(f))return this;
        return new FoldBook(known|f.bit(),cooked,served,mark,choice,presses,readyAt);
    }
    public FoldBook lay(Fold f){
        if(!knows(f) || presses!=0 || dish()==f)return this;
        return new FoldBook(known,cooked,served,mark,1+f.ordinal(),0,0);
    }
    public FoldBook press(int x,long time,boolean supplied){
        if(choice==0 || x!=next() || time<0 || needsFood() && !supplied)return this;
        if(!basket())return new FoldBook(known,cooked,served,mark,choice,presses+1,0);
        if(readyAt==0)return new FoldBook(known,cooked,served,mark,choice,presses,time+STEAM);
        if(!done(time))return this;
        return new FoldBook(known,cooked|dish().bit(),served,mark,0,0,0);
    }
    public FoldBook give(Fold f){
        if(!made(f) || sent(f))return this;
        return new FoldBook(known,cooked,served|f.bit(),mark,choice,presses,readyAt);
    }
    public FoldBook sign(int type){
        if(mark!=0 || served!=7 || type<1 || type>2)return this;
        return new FoldBook(known,cooked,served,type,choice,presses,readyAt);
    }
    int gain(FoldBook old){
        return 25*Integer.bitCount(cooked&~old.cooked)+60*Integer.bitCount(served&~old.served)
            +(mark!=0 && old.mark==0?115:0);
    }
}
