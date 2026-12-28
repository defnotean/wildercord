package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Three independent loans. A listener can hold a book for each reader,
 * take a wrong turn, go away for a week and come back with the right one.
 * Only the final page for Ives requires all three benches. */
public record ReaderCard(Loan bakery,Loan harbour,Loan lights,Ending ending) {
    public enum Loan {
        UNMET, ASKED, FIRST, SECOND, RETURNED, LOVED;
        public int book(){return this==FIRST?1:this==SECOND?2:0;}
        public boolean choose(){return this==ASKED || this==RETURNED;}
    }
    public enum Ending { OPEN, BUTTON, WHEELS }
    private static final Loan[] NAMES=Loan.values();
    public static final ReaderCard BLANK=new ReaderCard(Loan.UNMET,Loan.UNMET,Loan.UNMET,Ending.OPEN);
    static final Codec<ReaderCard> SAVE=Codec.INT.xmap(ReaderCard::read,ReaderCard::code);
    static final StreamCodec<ByteBuf,ReaderCard> WIRE=ByteBufCodecs.VAR_INT.map(ReaderCard::read,ReaderCard::code);
    public ReaderCard {
        if(ending!=Ending.OPEN && (bakery!=Loan.LOVED || harbour!=Loan.LOVED || lights!=Loan.LOVED))
            throw new IllegalArgumentException("Unfinished loans");
    }
    static ReaderCard read(int n){
        if(n<0 || n>=648 || (n>=216 && n%216!=215))return BLANK;
        return new ReaderCard(NAMES[n%6],NAMES[n/6%6],NAMES[n/36%6],Ending.values()[n/216]);
    }
    int code(){return bakery.ordinal()+6*harbour.ordinal()+36*lights.ordinal()+216*ending.ordinal();}
    public boolean bound(){return ending!=Ending.OPEN;}
    public Loan loan(int row){
        return switch(row){
            case 0->bakery;
            case 1->harbour;
            case 2->lights;
            default->throw new IndexOutOfBoundsException(row);
        };
    }
    private ReaderCard with(int row,Loan step){
        if(loan(row)==step || bound())return this;
        return new ReaderCard(row==0?step:bakery,row==1?step:harbour,row==2?step:lights,ending);
    }
    public int settled(){
        int n=0;
        for(int r=0;r<3;r++)if(loan(r)==Loan.LOVED)n++;
        return n;
    }
    public int favourite(int row){return loan(row)==Loan.LOVED?BlueBinding.volume(row).match():0;}
    public ReaderCard ask(int row){return loan(row)==Loan.UNMET?with(row,Loan.ASKED):this;}
    public ReaderCard choose(int row,int book){
        if(!loan(row).choose() || (book!=1 && book!=2))return this;
        return with(row,book==1?Loan.FIRST:Loan.SECOND);
    }
    public ReaderCard recite(int row){
        int n=loan(row).book();
        if(n==0)return this;
        return with(row,n==BlueBinding.volume(row).match()?Loan.LOVED:Loan.RETURNED);
    }
    public ReaderCard bind(Ending pick){
        return bound() || settled()!=3 || pick==Ending.OPEN?this:new ReaderCard(bakery,harbour,lights,pick);
    }
    int award(ReaderCard before){
        if(bound() && !before.bound())return 135;
        return Math.max(0,settled()-before.settled())*65;
    }
}
