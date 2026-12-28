package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The ferryman's copy of the tally. A bad day cannot take a good
 * ribbon away. The knot may be unpicked without losing its story. */
public record SecondHand(int north,int south,int tie,boolean loose,boolean answered,boolean letter){
    public static final int BARE=0,RED=1,BRASS=2;
    public static final SecondHand NEW=new SecondHand(0,0,BARE,false,false,false);
    static final Codec<SecondHand> SAVE=Codec.intRange(0,2047).xmap(SecondHand::read,SecondHand::ink);
    static final StreamCodec<io.netty.buffer.ByteBuf,SecondHand> WIRE=
        ByteBufCodecs.VAR_INT.map(SecondHand::read,SecondHand::ink);

    static SecondHand read(int n){
        int a=Math.min(4,n&7),b=Math.min(4,n>>3&7),c=n>>6&3;
        boolean worn=a>=3 && b>=3 && (c==RED || c==BRASS);
        return new SecondHand(a,b,worn?c:BARE,worn && (n&256)!=0,worn && (n&512)!=0,worn && (n&1024)!=0);
    }
    public int ink(){return north|south<<3|tie<<6|(loose?256:0)|(answered?512:0)|(letter?1024:0);}
    public int best(int side){return side<0?north:south;}
    public boolean both(){return north>=3 && south>=3;}
    public boolean worn(){return tie!=BARE && !loose && both();}
    public String name(){return tie==RED?"Red hitch":tie==BRASS?"Brass loop":"Bare hands";}
    public int rest(){return letter?200:240;}
    SecondHand record(int side,int score){
        if(Math.abs(side)!=1 || score<1 || score>4 || best(side)>=score)return this;
        return new SecondHand(side<0?score:north,side>0?score:south,tie,loose,answered,letter);
    }
    SecondHand knot(int color){
        return !both() || color!=RED && color!=BRASS?this:new SecondHand(north,south,color,false,answered,letter);
    }
    SecondHand rest(boolean hidden){
        return tie==BARE?this:new SecondHand(north,south,tie,hidden,answered,letter);
    }
    SecondHand answer(){return !worn() || answered?this:new SecondHand(north,south,tie,false,true,letter);}
    static boolean knows(int watch){
        return WatchLights.read(watch,CanalCrew.STONE_LOACH.ordinal()) &&
            (WatchLights.met(watch,4) || WatchLights.met(watch,10));
    }
    SecondHand deliver(int watch){
        return tie==BARE || !knows(watch) || letter?this:new SecondHand(north,south,tie,loose,answered,true);
    }
    int award(SecondHand old){
        int gained=0;
        for(int side:new int[]{-1,1}){
            if(best(side)>=3 && old.best(side)<3)gained+=75;
            if(best(side)==4 && old.best(side)<4)gained+=25;
        }
        if(tie!=BARE && old.tie==BARE)gained+=150;
        if(letter && !old.letter)gained+=90;
        return gained;
    }
    public String path(){
        if(north<3)return "North slip at the western arena. Touch the copper flower and face north. Duck high cuts and jump low ones.";
        if(south<3)return "South slip at the western arena. Touch the copper flower and face south. Sidestep and stay clear until the sword comes back.";
        if(tie==BARE)return "Find Ollie by the orange awning at Canal Curios. Ask him for the knot.";
        if(loose)return "Your knot is loose. Use /adventurer glove show to tie it.";
        return tie==RED?"Slip a blade and hit back for two hearts and twelve aura.":
            "Slip a blade and hit back to bring your company a second wind.";
    }
}