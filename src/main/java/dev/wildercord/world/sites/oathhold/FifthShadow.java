package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** The part belongs to the visitor. The stage and the other performers
 * stay available to everyone. Only finished scenes survive travel. */
public enum FifthShadow {
    STREET, BOW, MOON, CROSS, FINALE, HAT, DANCE, HAT_HOME, DANCE_HOME;
    private static final FifthShadow[] ALL=values();
    public static FifthShadow read(int i){return i>=0 && i<ALL.length?ALL[i]:STREET;}
    static final Codec<FifthShadow> SAVE=Codec.INT.xmap(FifthShadow::read,FifthShadow::ordinal);
    static final StreamCodec<io.netty.buffer.ByteBuf,FifthShadow> WIRE=
        ByteBufCodecs.VAR_INT.map(FifthShadow::read,FifthShadow::ordinal);
    public boolean earned(){return this==HAT_HOME || this==DANCE_HOME;}
    public boolean returns(){return this==HAT || this==DANCE;}
    public boolean dance(){return this==DANCE || this==DANCE_HOME;}
    public boolean stage(){return ordinal()>=1 && ordinal()<=4;}
    public int screen(){return stage()?ordinal()-1:0;}
    public String hint(){
        return switch(this){
            case STREET->"Ask a puppeteer below the fish lanterns for a part in the shadow play.";
            case BOW->"Orange fish. Face the boat from the gold diamond. Bow by crouching with an empty hand.";
            case MOON->"Jade fish. Face the screen from the diamond. Jump once and land on the mark to catch the moon.";
            case CROSS->"Gold fish. Stand three blocks left of the middle. Face the picture and walk right along the river.";
            case FINALE->"Purple fish. On the diamond, face the house. Bow for the hat or jump to start a dance.";
            case HAT,DANCE->"Talk to Ida or Noll under the orange fish. They're saving a seat for you.";
            case HAT_HOME,DANCE_HOME->"Hold plain paper in your off hand for a little night sight. Your carp follows you in the dark.";
        };
    }
    int award(FifthShadow old){
        return switch(this){
            case MOON->old==BOW?40:0;
            case CROSS->old==MOON?50:0;
            case FINALE->old==CROSS?70:0;
            case HAT,DANCE->old==FINALE?60:0;
            case HAT_HOME->old==HAT?130:0;
            case DANCE_HOME->old==DANCE?130:0;
            default->0;
        };
    }
    FifthShadow claim(){
        return this==HAT?HAT_HOME:this==DANCE?DANCE_HOME:this;
    }
    // The central diamond can be approached from either row of paving.
    record Frame(double x,double z,double height,boolean grounded,boolean duck){}
    record Take(FifthShadow part,long start,long tick,double last,double height,
                int bow,boolean airborne,boolean jumped,FifthShadow next){}
    static @Nullable Take act(FifthShadow part,@Nullable Take old,long t,Frame f){
        if(!part.stage() || abs(f.z)>.873 || f.height<-.048 || f.height>1.482)return null;
        if(old!=null && (old.tick+1!=t || t-old.start>420 || old.part!=part ||
                abs(f.x-old.last)>.54 || abs(f.height-old.height)>.563 || old.next!=part))old=null;
        boolean floor=f.grounded && abs(f.height)<.043;
        if(part==CROSS){
            if(!floor || abs(f.x)>3.94)return null;
            if(old==null && (f.x< -3.759 || f.x> -2.348))return null;
            long start=old==null?t:old.start;
            return new Take(part,start,t,f.x,0,0,false,false,
                f.x>=2.285 && t-start>=13?FINALE:part);
        }
        if(abs(f.x)>.789 || old==null && !floor)return null;
        long start=old==null?t:old.start;
        boolean up=old!=null && old.airborne,jump=old!=null && old.jumped;
        int bow=floor && f.duck?(old==null?0:old.bow)+1:0;
        FifthShadow result=part;
        if(part!=MOON && bow>=11)result=part==BOW?MOON:HAT;
        if(!f.grounded && f.height>.198)up=true;
        if(up && f.height>.697)jump=true;
        if(floor && up){
            if(jump && part!=BOW)result=part==MOON?CROSS:DANCE;
            up=false;jump=false;
        }
        return new Take(part,start,t,f.x,f.height,bow,up,jump,result);
    }
}
