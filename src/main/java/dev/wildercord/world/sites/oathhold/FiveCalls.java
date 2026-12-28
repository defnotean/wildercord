package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The keeper's ledger. People can tell their half of the story in
 * either order, even before the player tries the two practical lessons.
 * The choice at the wharf belongs to the listener. */
public record FiveCalls(int ink) {
    static final int ASK=1,LINE=2,ROLL=4,DESK=8,PAGE=16,LINK=32;
    public static final int BOY=64,HOUND=128;
    static final int HOME=256,FED=512;
    static final int TRAINED=ASK|LINE|ROLL, STORY=DESK|PAGE|LINK;
    static final FiveCalls NEW=new FiveCalls(0);
    static final Codec<FiveCalls> SAVE=Codec.intRange(0,1023).xmap(FiveCalls::read,FiveCalls::ink);
    static final StreamCodec<io.netty.buffer.ByteBuf,FiveCalls> WIRE=
        ByteBufCodecs.VAR_INT.map(FiveCalls::read,FiveCalls::ink);

    public static FiveCalls read(int n){
        int flags=n&(DESK|PAGE);
        if(flags==(DESK|PAGE))flags|=n&LINK;
        if((n&ASK)!=0){
            flags|=ASK;
            if((n&LINE)!=0)flags|=n&(LINE|ROLL);
        }
        int choice=n&(BOY|HOUND);
        if(flags==(TRAINED|STORY) && (choice==BOY || choice==HOUND)){
            flags|=choice;
            if((n&HOME)!=0)flags|=n&(HOME|FED);
        }
        return flags==0?NEW:new FiveCalls(flags);
    }
    boolean has(int bits){return (ink&bits)==bits;}
    public int carving(){return ink&(BOY|HOUND);}
    public boolean earned(){return has(HOME);}
    public boolean letters(){return has(LINK);}
    public boolean shared(){return has(FED);}
    boolean ready(){return has(TRAINED|STORY) && carving()==0;}
    FiveCalls mark(int bit){
        if((bit==BOY || bit==HOUND) && !ready())return this;
        if(bit==LINK)bit|=DESK|PAGE;
        return read(ink|bit);
    }
    public int count(){return Integer.bitCount(ink&~FED);}
    public int next(){
        if(!has(ASK))return 0;
        if(!has(LINE))return 1;
        if(!has(ROLL))return 2;
        if(!has(DESK))return 3;
        if(!has(LINK))return 4;
        if(carving()==0)return 5;
        return 6;
    }
    int award(FiveCalls old){
        return prize()-old.prize();
    }
    private int prize(){
        return (has(LINE)?50:0)+(has(ROLL)?90:0)+(carving()!=0?90:0)+(earned()?140:0)+(shared()?50:0);
    }
    public String nextHint(){
        return switch(next()){
            case 0->"Ask Mara at First Bell House, east of the palace steps. Or touch the copper flower on the road with an empty hand.";
            case 1->"Crouch on the copper flower with an empty hand. Stay there while Sloop carries the red line past you.";
            case 2->"Start at the north basket. When Teacake takes a roll, walk south beside her to the second basket.";
            case 3->has(PAGE)?"Find Novey beneath the brass key. Tell her you know the girl in the carpet.":
                "Ask Novey at the Turnkey about the spare keys, or Kitty at the Paper Stair about the girl.";
            case 4->"Find Kitty under the paper castle. Tell her Novey kept the key.";
            case 5->"Tell Nel at the Brass Dolphin who held the rope. Choose a picture for the boat.";
            default->!earned()?"Go back to First Bell House. Tell Joel or Mara what you put on the boat.":
                "At three hearts or less, crouch still on dry ground with an empty hand for two seconds. You can also send Rusk with bread.";
        };
    }
}
