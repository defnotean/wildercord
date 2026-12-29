package dev.wildercord.ocean;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;

/** Private scent notes. A lead is not a find until the pup and
 * this keeper have both reached and seen it. Never stores any loot. */
record PearlCourse(UUID keeper,List<Mark> marks,int practice) {
    static final int LIMIT=8,WINDOW=60,RETRY=900,KNOWN=24000;
    static final UUID NONE=new UUID(0,0);
    static final PearlCourse EMPTY=new PearlCourse(NONE,List.of(),0);
    record Mark(GlobalPos at,boolean barrel,long when,boolean shared) {
        static final Codec<Mark> CODEC=RecordCodecBuilder.create(i->i.group(
                GlobalPos.CODEC.fieldOf("site").forGetter(Mark::at),
                Codec.BOOL.optionalFieldOf("barrel",false).forGetter(Mark::barrel),
                Codec.LONG.fieldOf("time").forGetter(Mark::when),
                Codec.BOOL.optionalFieldOf("seen",false).forGetter(Mark::shared)
        ).apply(i,Mark::new));
        boolean fresh(long now){return when>=0 && now>=when && now-when<(shared?KNOWN:RETRY);}
        boolean active(long now){return !shared && when>=0 && now>=when && now-when<WINDOW;}
    }
    static final Codec<PearlCourse> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("keeper").forGetter(PearlCourse::keeper),
            Mark.CODEC.listOf(0,LIMIT).fieldOf("marks").forGetter(PearlCourse::marks),
            Codec.intRange(0,16).optionalFieldOf("practice",0).forGetter(PearlCourse::practice)
    ).apply(i,PearlCourse::new));
    PearlCourse{marks=List.copyOf(marks);}
    PearlCourse forKeeper(UUID current){
        if(keeper.equals(current))return this;
        return current.equals(NONE)?EMPTY:new PearlCourse(current,List.of(),0);
    }
    boolean known(GlobalPos at,boolean barrel,long now){
        for(var m:marks)if(m.at.equals(at) && m.barrel==barrel && m.fresh(now))return true;
        return false;
    }
    PearlCourse pickedUp(GlobalPos at,boolean barrel,long now){
        if(keeper.equals(NONE) || known(at,barrel,now))return this;
        var next=new ArrayList<Mark>(LIMIT);
        next.add(new Mark(at,barrel,now,false));
        // In a warehouse of unopened crates keep completed discoveries
        // before the transient leads that did not become shared finds.
        for(var m:marks)if(m.shared && !m.at.equals(at) && m.fresh(now) && next.size()<LIMIT)next.add(m);
        for(var m:marks)if(!m.shared && !m.at.equals(at) && m.fresh(now) && next.size()<LIMIT)next.add(m);
        return new PearlCourse(keeper,next,practice);
    }
    PearlCourse shared(Mark lead,long now){
        if(lead.shared || !lead.fresh(now) || !marks.contains(lead))return this;
        var next=new ArrayList<>(marks);
        next.remove(lead);
        next.addFirst(new Mark(lead.at,lead.barrel,now,true));
        return new PearlCourse(keeper,next,Math.min(16,practice+1));
    }
    static int manner(int curiosity,int caution,int confidence,int practice){
        if(caution>curiosity+confidence/3+2*practice)return 1;
        return curiosity+practice+confidence/4>62?3:2;
    }
    static long cue(long now,int style){return ((now+1)<<2)|style;}
    static float pulse(long cue,long now,float partial){
        if(cue<=0)return 0;
        float t=now-((cue>>>2)-1)+partial;
        if(t<=0 || t>=WINDOW)return 0;
        int style=(int)(cue&3);
        double pulse=Math.sin(Math.PI*t/(style==1?30:style==2?20:12));
        double wave=pulse*pulse;
        float amount=style==1?.52F:style==2?.75F:1F;
        return (float)(amount*wave);
    }
    static int waitTicks(int style){return style==1?17:style==2?9:4;}
    static double approachSpeed(int style,int practice){
        return .85+.105*style+.008*Math.clamp(practice,0,16);
    }
}
