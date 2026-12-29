package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.GlobalPos;

/** Game-time commitments travel with the animal. Brief glimpses of
 * passers-by do not. A quiet shared pool is worth remembering. */
record MirebathDays(long began,int duration,long last,boolean apple,boolean lingered,
                    long ride,boolean carried,Optional<GlobalPos> pool) {
    static final MirebathDays NONE=new MirebathDays(-1,CapybaraRules.BATH_MIN,-1,false,false,-1,false,Optional.empty());
    static final Codec<MirebathDays> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.LONG.optionalFieldOf("soaking",-1L).forGetter(MirebathDays::began),
            Codec.intRange(CapybaraRules.BATH_MIN,CapybaraRules.BATH_MAX)
                    .optionalFieldOf("length",CapybaraRules.BATH_MIN).forGetter(MirebathDays::duration),
            Codec.LONG.optionalFieldOf("out",-1L).forGetter(MirebathDays::last),
            Codec.BOOL.optionalFieldOf("apple",false).forGetter(MirebathDays::apple),
            Codec.BOOL.optionalFieldOf("lingered",false).forGetter(MirebathDays::lingered),
            Codec.LONG.optionalFieldOf("aboard",-1L).forGetter(MirebathDays::ride),
            Codec.BOOL.optionalFieldOf("carried",false).forGetter(MirebathDays::carried),
            GlobalPos.CODEC.optionalFieldOf("pool").forGetter(MirebathDays::pool)
    ).apply(i,MirebathDays::new));
    MirebathDays at(long now){
        // A finished bath still resolves once on wake, including its
        // paid apple. The original start tick never gets refreshed.
        boolean bathing=began>=0 && began<=now;
        boolean riding=!bathing && ride>=0 && ride<=now;
        boolean waiting=!bathing && last>=0 && last<=now && now-last<CapybaraRules.BATH_COOLDOWN;
        if(!bathing && !riding && !waiting && pool.isEmpty())return NONE;
        return new MirebathDays(bathing?began:-1,bathing?duration:CapybaraRules.BATH_MIN,waiting?last:-1,
                bathing && apple,bathing && lingered,riding?ride:-1,riding && carried,pool);
    }
    static boolean surface(double feet,double top,double speed){
        return feet>=top && feet-top<=.125 && Math.abs(speed)<=.12;
    }
    static int length(int patience,int energy,double roll){
        return CapybaraRules.bathLength(.55*roll+.003*patience+.0015*(100-energy));
    }
    static int extend(int duration,int sociability,int affection){
        return Math.min(CapybaraRules.BATH_MAX,duration+60+sociability+Math.clamp(affection,0,50));
    }
    static int climbInterval(int playful,int independent){
        return 20*Math.clamp(6+(independent-playful)/24,2,10);
    }
    static int score(boolean parent,LifeHistory.Tie tie,int kindness,double distance){
        // Even a familiar aunt yields to an available parent. A scary
        // or injuring adult is not suddenly safe because it is kin.
        if(tie.fear()>=10 || tie.resentment()>=12)return Integer.MIN_VALUE;
        return (parent?5000:0)+tie.trust()*3+tie.affection()*2+tie.familiarity()+kindness-(int)(distance*13);
    }
    enum Visit { NONE, RECOGNISE, SOAK, RETURN }
    private record Guest(long latest,int pulses,boolean back){}
    static final class Company {
        private final HashMap<UUID,Guest> visits=new HashMap<>();
        Visit near(UUID id,long now,boolean friend){
            var last=visits.get(id);
            if(last==null && visits.size()>=8){
                visits.entrySet().removeIf(e->now-e.getValue().latest>180);
                if(visits.size()>=8)return Visit.NONE;
            }
            if(last!=null && last.latest==now)return Visit.NONE;
            long gap=last==null?-1:now-last.latest;
            boolean stayed=gap>0 && gap<=CapybaraRules.SOAK_EVERY+4;
            boolean back=stayed?last.back:friend && gap>=160;
            int pulses=stayed?Math.min(4,last.pulses+1):1;
            visits.put(id,new Guest(now,pulses,back));
            if(pulses==3)return back?Visit.RETURN:Visit.SOAK;
            return pulses==1 && friend && (gap<0 || gap>=160)?Visit.RECOGNISE:Visit.NONE;
        }
        int count(){return visits.size();}
    }
    static float wave(long stamp,long now,float partial){
        if(stamp<=0)return 0;
        float t=now-(stamp-1)+partial;
        if(t<=0 || t>=40)return 0;
        double v=Math.sin(Math.PI*t/40);
        return (float)(v*v);
    }
}
