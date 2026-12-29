package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;

import static dev.wildercord.folk.LifeHistory.NONE;

/** The old ferry nail stays in the pole. Only the owner keeps a record
 * of the repair. Her neighbour has to be there to try it with her. */
record FerryGrip(UUID neighbour,long opened,int braid,UUID helper,boolean tried){
    static final int BARE=0, STRING=1, CUFF=2, RIBBON=3;
    static final Codec<FerryGrip> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("neighbour").forGetter(FerryGrip::neighbour),
        Codec.LONG.fieldOf("opened").forGetter(FerryGrip::opened),
        Codec.intRange(BARE,RIBBON).fieldOf("braid").forGetter(FerryGrip::braid),
        UUIDUtil.CODEC.fieldOf("helper").forGetter(FerryGrip::helper),
        Codec.BOOL.fieldOf("tried").forGetter(FerryGrip::tried)
    ).apply(i,FerryGrip::new));

    static FerryGrip snag(UUID who,long date){return new FerryGrip(who,date,BARE,NONE,false);}
    boolean valid(){
        return !neighbour.equals(NONE) && (!tried || braid!=BARE)
            && helper.equals(NONE)==(braid==BARE || braid==RIBBON);
    }
    FerryGrip help(UUID visitor,int method){
        if(braid!=BARE || visitor.equals(NONE) || method!=STRING && method!=CUFF)return this;
        return new FerryGrip(neighbour,opened,method,visitor,false);
    }
    boolean nextShift(UUID next,long date){
        return !tried && date>opened && next.equals(neighbour);
    }
    FerryGrip prepare(UUID next,long date){
        if(!nextShift(next,date) || braid!=BARE)return this;
        return new FerryGrip(neighbour,opened,RIBBON,NONE,false);
    }
    FerryGrip test(UUID next,long date){
        if(!nextShift(next,date) || braid==BARE)return this;
        return new FerryGrip(neighbour,opened,braid,helper,true);
    }
    String answer(UUID visitor){
        boolean mine=helper.equals(visitor);
        if(!tried)return switch(braid){
            case STRING->(mine?"Your string":"The string")+" is on. Nash and I will try it under the full weight next time we’re both here.";
            case CUFF->(mine?"I took your advice. ":"")+"I unpicked a cuff. The seam sits right under my thumb. Tomorrow we’ll see.";
            case RIBBON->"Nash saved the ribbon off a torn scale. Give us a moment to try it.";
            default->"I need the bump to find my grip in the dark. I’d like to keep the use of my hand, too.";
        };
        return switch(braid){
            case STRING->(mine?"See that pale band? That’s your string. ":"Someone gave me a bit of string. ")+
                "Nash let go and I took the turn without a drop of blood. First time in months.";
            case CUFF->(mine?"You were right about the cuff. ":"I used the end of my old cuff. ")+
                "It’s soft enough to feel the nail through it. I can dance in the dark again.";
            default->"Nash found a loose ribbon on the dragon. We rolled it round the nail. See the red? I haven’t torn a glove since.";
        };
    }
}
