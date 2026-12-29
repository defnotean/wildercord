package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** One sailor's notebook. The first watch, the latest use of the
 * reserve and who has actually heard that news stay distinct. */
record EsraLog(BlockPos cot,boolean waves,Call call,Step step,long day,long time,
               Optional<Watch> house,Optional<Mark> sea,boolean full,int uses,
               Optional<Last> last,int told) {
    enum Step { ASK, LIGHT, WATCH, DIVE, RISE, RETURN, HOME, TOLD, KNOWN }
    enum Call {
        GREEN(140),THREE(110);
        final int air;
        Call(int air){this.air=air;}
        String id(){return RoadTrip.id(this);}
    }
    static final int KEEPER=1,ESRA=2;
    record Watch(UUID host,BlockPos lamp){
        static final Codec<Watch> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("keeper").forGetter(Watch::host),
            BlockPos.CODEC.fieldOf("lamp").forGetter(Watch::lamp)
        ).apply(i,Watch::new));
        Watch{lamp=lamp.immutable();}
        boolean water(BlockPos pos){
            long dx=(long)lamp.getX()-pos.getX(),dz=(long)lamp.getZ()-pos.getZ();
            int h=lamp.getY()-pos.getY();
            if(Math.abs(dx)>64 || Math.abs(dz)>64 || h<14 || h>34)return false;
            return dx*dx+dz*dz>=12*12 && dx*dx+dz*dz<=64*64;
        }
    }
    record Mark(BlockPos water,boolean rain,int depth){
        static final Codec<Mark> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("water").forGetter(Mark::water),
            Codec.BOOL.fieldOf("rain").forGetter(Mark::rain),
            Codec.intRange(0,12).fieldOf("depth").forGetter(Mark::depth)
        ).apply(i,Mark::new));
        Mark{water=water.immutable();}
    }
    record Last(BlockPos at,int air,int listeners){
        static final Codec<Last> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("at").forGetter(Last::at),
            Codec.intRange(-20,120).fieldOf("air").forGetter(Last::air),
            Codec.intRange(0,8).fieldOf("listeners").forGetter(Last::listeners)
        ).apply(i,Last::new));
        Last{at=at.immutable();}
    }
    static final Codec<EsraLog> CODEC=RecordCodecBuilder.<EsraLog>create(i->i.group(
        BlockPos.CODEC.fieldOf("cot").forGetter(EsraLog::cot),
        Codec.BOOL.fieldOf("white_stitch").forGetter(EsraLog::waves),
        RoadTrail.symbol(Call.class).fieldOf("call").forGetter(EsraLog::call),
        RoadTrail.symbol(Step.class).fieldOf("step").forGetter(EsraLog::step),
        Codec.LONG.fieldOf("day").forGetter(EsraLog::day),
        Codec.LONG.fieldOf("time").forGetter(EsraLog::time),
        Watch.CODEC.optionalFieldOf("light").forGetter(EsraLog::house),
        Mark.CODEC.optionalFieldOf("sea").forGetter(EsraLog::sea),
        Codec.BOOL.fieldOf("reserve").forGetter(EsraLog::full),
        Codec.intRange(0,1000000).fieldOf("uses").forGetter(EsraLog::uses),
        Last.CODEC.optionalFieldOf("last").forGetter(EsraLog::last),
        Codec.intRange(0,3).fieldOf("heard").forGetter(EsraLog::told)
    ).apply(i,EsraLog::new)).validate(EsraLog::valid);

    private DataResult<EsraLog> valid(){
        boolean seen=switch(step){case DIVE,RISE,RETURN,HOME,TOLD,KNOWN->true;default->false;};
        if(day<0 || time<0 || (step!=Step.ASK)!=house.isPresent() || seen!=sea.isPresent()
            || seen && (!watch().water(mark().water) || (step==Step.DIVE)!=(mark().depth==0))
            || (uses>0)!=last.isPresent() || uses==0 && told!=0
            || call==Call.GREEN && last.filter(x->x.listeners!=0).isPresent()
            || (learned()?uses==0 && !full:uses>0 || full))
            return DataResult.error(()->"Inconsistent signal notebook");
        return DataResult.success(this);
    }

    static EsraLog begin(BlockPos room,boolean waves,Call call,long day,long now){
        return new EsraLog(room.immutable(),waves,call,Step.ASK,day,now,Optional.empty(),Optional.empty(),
            false,0,Optional.empty(),0);
    }
    boolean learned(){return step==Step.KNOWN;}
    boolean near(BlockPos room){return cot.equals(room);}
    boolean ours(Watch station){return house.filter(station::equals).isPresent();}
    Watch watch(){return house.orElseThrow();}
    Mark mark(){return sea.orElseThrow();}
    boolean after(long date,long tick){return date>=day && tick>=time;}
    boolean later(long date,long tick){return date-day>=2 && tick-time>=1200;}
    boolean canTransfer(long date,long tick){
        return (step==Step.LIGHT || step==Step.WATCH || step==Step.DIVE || step==Step.RISE || step==Step.RETURN)
            && later(date,tick);
    }
    EsraLog start(Watch station,long date,long tick){
        if(!after(date,tick) || ours(station) || step!=Step.ASK && !canTransfer(date,tick))return this;
        return new EsraLog(cot,waves,call,Step.LIGHT,date,tick,Optional.of(station),Optional.empty(),
            false,0,Optional.empty(),0);
    }
    private EsraLog move(Step next,Optional<Mark> location,long date,long tick){
        if(!after(date,tick))return this;
        return new EsraLog(cot,waves,call,next,date,tick,house,location,next==Step.KNOWN,
            0,Optional.empty(),0);
    }
    EsraLog lit(BlockPos lamp,long date,long tick){
        return step==Step.LIGHT && watch().lamp.equals(lamp)?move(Step.WATCH,sea,date,tick):this;
    }
    EsraLog answer(BlockPos water,boolean wet,long date,long tick){
        if(step!=Step.WATCH && step!=Step.DIVE && step!=Step.RISE || !watch().water(water))return this;
        return move(Step.DIVE,Optional.of(new Mark(water,wet,0)),date,tick);
    }
    EsraLog dive(BlockPos below,long date,long tick){
        if(step!=Step.DIVE)return this;
        var water=mark().water;
        int x=water.getX()-below.getX(),z=water.getZ()-below.getZ(),h=water.getY()-below.getY();
        if(h<1 || h>12 || Math.abs(x)>3 || Math.abs(z)>3 || x*x+z*z>9)return this;
        return move(Step.RISE,Optional.of(new Mark(water,mark().rain,h)),date,tick);
    }
    EsraLog surface(BlockPos at,long date,long tick){
        if(step!=Step.RISE || tick-time<4 || at.getY()!=mark().water.getY() || at.distSqr(mark().water)>25)return this;
        return move(Step.RETURN,sea,date,tick);
    }
    EsraLog tell(Watch listener,long date,long tick){
        return step==Step.RETURN && ours(listener)?move(Step.HOME,sea,date,tick):this;
    }
    EsraLog returnVisit(BlockPos room,long date,long tick){
        return step==Step.HOME && near(room)?move(Step.TOLD,sea,date,tick):this;
    }
    EsraLog mount(BlockPos bed,long date,long tick){
        return step==Step.TOLD && near(bed)?move(Step.KNOWN,sea,date,tick):this;
    }
    EsraLog breathe(BlockPos at,int air,int listeners,long date,long tick){
        if(!learned() || !full || !after(date,tick) || air>120 || air< -20 ||
            listeners<0 || listeners>8 || call==Call.GREEN && listeners!=0)return this;
        return new EsraLog(cot,waves,call,step,date,tick,house,sea,false,Math.min(1000000,uses+1),
            Optional.of(new Last(at,air,listeners)),0);
    }
    boolean hears(int whom){return last.isPresent() && (told&whom)!=0;}
    EsraLog share(int whom){
        if(!learned() || last.isEmpty() || whom!=ESRA && whom!=KEEPER || hears(whom))return this;
        return new EsraLog(cot,waves,call,step,day,time,house,sea,full,uses,last,told|whom);
    }
    boolean ready(long date,long tick){
        return learned() && !full && date>day && tick-time>=1200;
    }
    EsraLog fill(int whom,long date,long tick){
        if(!ready(date,tick) || whom!=KEEPER && (whom!=ESRA || !later(date,tick)))return this;
        return new EsraLog(cot,waves,call,step,date,tick,house,sea,true,uses,last,told);
    }
}
