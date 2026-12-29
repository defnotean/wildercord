package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** The week starts on the first wet day from the next dawn. A later dry
 * day still counts. If a guest has no rain, watering the window box is
 * their explicit alternative. No time or weather is changed here. */
record IdaWeek(long agreed,long start,boolean poured,int visits,int answers,
               long lastDay,long lastAt,int studies,long studyDay,long studyAt) {
    static final Codec<IdaWeek> CODEC=RecordCodecBuilder.<IdaWeek>create(i->i.group(
        Codec.LONG.fieldOf("agreed").forGetter(IdaWeek::agreed),
        Codec.LONG.fieldOf("start").forGetter(IdaWeek::start),
        Codec.BOOL.fieldOf("poured").forGetter(IdaWeek::poured),
        Codec.intRange(0,127).fieldOf("visits").forGetter(IdaWeek::visits),
        Codec.intRange(0,127).fieldOf("answers").forGetter(IdaWeek::answers),
        Codec.LONG.fieldOf("last_day").forGetter(IdaWeek::lastDay),
        Codec.LONG.fieldOf("last_tick").forGetter(IdaWeek::lastAt),
        Codec.intRange(0,1000000).fieldOf("studies").forGetter(IdaWeek::studies),
        Codec.LONG.fieldOf("study_day").forGetter(IdaWeek::studyDay),
        Codec.LONG.fieldOf("study_tick").forGetter(IdaWeek::studyAt)
    ).apply(i,IdaWeek::new)).validate(IdaWeek::valid);

    private DataResult<IdaWeek> valid(){
        if(agreed<0 || start< -1 || (start>=0 && (start<agreed || !poured && start==agreed)) || poured && start<0 ||
            (answers&~visits)!=0 || (visits==0)!=(lastAt<0) || (visits==0)!=(lastDay<0)
            || visits!=0 && (start<0 || lastDay-start!=31-Integer.numberOfLeadingZeros(visits))
            || (studies==0)!=(studyAt<0) || (studies==0)!=(studyDay<0) || studies>0 &&
                (visits==0 || studyDay-start<Integer.numberOfTrailingZeros(visits)))
            return DataResult.error(()->"Invalid birthday calendar");
        return DataResult.success(this);
    }

    /** One world record, at most eight dates. Eight different wet days
     * already span an entire birthday week. Never invent an earlier
     * visit in order to fill a gap while someone was away. */
    record Rain(List<Long> dates){
        static final Rain EMPTY=new Rain(List.of());
        static final Codec<Rain> CODEC=Codec.LONG.listOf(0,8).xmap(Rain::new,Rain::dates)
            .validate(r->r.ordered()?DataResult.success(r):DataResult.error(()->"Unordered rain dates"));
        Rain{dates=List.copyOf(dates);}
        private boolean ordered(){
            long prev=-1;
            for(long day:dates){if(day<=prev)return false;prev=day;}
            return true;
        }
        Rain wet(long day){
            if(day<0 || !dates.isEmpty() && day<=dates.getLast())return this;
            var saved=new ArrayList<>(dates);
            if(saved.size()==8)saved.removeFirst();
            saved.add(day);
            return new Rain(saved);
        }
        long firstAfter(long day){
            for(long stamp:dates)if(stamp>day)return stamp;
            return -1;
        }
    }

    static IdaWeek plan(long day){return new IdaWeek(day,-1,false,0,0,-1,-1,0,-1,-1);}
    boolean waiting(){return start<0;}
    boolean past(long day){return !waiting() && day-start>=7;}
    boolean missed(long day){return past(day) && visits==0;}
    private IdaWeek open(long day,boolean window){
        if(!waiting() || day<agreed || !window && day==agreed)return this;
        return new IdaWeek(agreed,day,window,0,0,-1,-1,0,-1,-1);
    }
    IdaWeek rain(Rain weather,long day){
        if(!waiting() || day<=agreed)return this;
        long first=weather.firstAfter(agreed);
        return first>=0 && first<=day?open(first,false):this;
    }
    IdaWeek water(long day){return open(day,true);}
    IdaWeek renew(long day){return missed(day)?plan(day):this;}
    int candles(){return Integer.bitCount(visits);}
    int today(long day){return waiting() || day<start || past(day)?-1:(int)(day-start);}
    boolean free(long day,long tick){
        int n=today(day);
        return n>=0 && day>lastDay && (lastAt<0 || tick-lastAt>=240) && (visits&(1<<n))==0;
    }
    IdaWeek sit(long day,long tick,int slice,boolean second){
        if(!free(day,tick) || slice!=today(day) || tick<0)return this;
        int bit=1<<slice;
        return new IdaWeek(agreed,start,poured,visits|bit,answers|(second?bit:0),day,tick,studies,studyDay,studyAt);
    }
    boolean due(long day,long tick){
        return visits!=0 && day>=lastDay && tick>=lastAt &&
            (studies==0 || day-studyDay>=7 && tick-studyAt>=1200);
    }
    IdaWeek study(long day,long tick){
        if(!due(day,tick))return this;
        return new IdaWeek(agreed,start,poured,visits,answers,lastDay,lastAt,
            Math.min(1_000_000,studies+1),day,tick);
    }
}
