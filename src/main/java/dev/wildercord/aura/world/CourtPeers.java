package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Stories belong to the pair who heard them. Only the public account
 * appears in a visitor's menu. A practice debrief needs the matching
 * result on both swords, even on a save from before debriefs existed. */
final class CourtPeers {
    private CourtPeers(){}
    private static final Set<String> PUBLIC=words();
    private static String lower(Enum<?> name){return name.name().toLowerCase(Locale.ROOT);}
    private static Set<String> words(){
        var ids=new HashSet<>(Set.of("quiet","quarrel","confide","news2","news3","news4","news5","news6",
            "after_repair","after_rest","after_lantern","after_home","after_heels","after_wrists"));
        for(var school:SchoolCadence.values())ids.add("art_"+lower(school));
        for(var turn:ExchangeRead.Turn.values())if(turn!=ExchangeRead.Turn.UNDECIDED)ids.add("bout_"+lower(turn));
        for(var errand:SectErrand.values())if(errand!=SectErrand.NONE)ids.add("job_"+lower(errand));
        return Set.copyOf(ids);
    }
    static boolean known(SectCast first,String topic){
        return first.rig().equals(topic) || ("reply_"+first.rig()).equals(topic) || PUBLIC.contains(topic)
            || SchoolVisit.branch(topic)!=null;
    }

    /** A bounded, matching bookmark. Reading only one actor's record
     * can never resume a private exchange with a different listener. */
    record Pause(SectCast peer,String topic,boolean listening,long slot,int turns,int round,UUID advisor){
        Pause(SectCast peer,String topic,boolean listening,long slot,int turns,int round){
            this(peer,topic,listening,slot,turns,round,null);
        }
        boolean current(long now){return now>slot && now-slot>0 && now-slot<=12;}
        boolean matches(SectCast self,Pause other,long now){
            return current(now) && other!=null && other.slot==slot && other.peer==self && other.topic.equals(topic)
                && other.listening!=listening && other.turns==turns && other.round==round
                && java.util.Objects.equals(advisor,other.advisor);
        }
        void write(ValueOutput out){
            out.putInt("Rejoin",peer.ordinal());
            out.putString("SharedThread",topic);
            out.putBoolean("TheirTurn",listening);
            out.putLong("ThreadTime",slot);
            out.putInt("TurnsHeard",turns);
            out.putInt("ThreadRound",round);
            if(advisor!=null)out.store("ThreadGuest",UUIDUtil.CODEC,advisor);
        }
        static Pause read(ValueInput in,SectCast self){
            int seat=in.getIntOr("Rejoin",-1);
            if(seat<0 || seat>=SectCast.ROLL.size() || self.ordinal()==seat)return null;
            var peer=SectCast.at(seat);
            String topic=in.getStringOr("SharedThread","");
            boolean listening=in.getBooleanOr("TheirTurn",false);
            long slot=in.getLongOr("ThreadTime",Long.MIN_VALUE);
            int heard=in.getIntOr("TurnsHeard",-1);
            int round=in.getIntOr("ThreadRound",0);
            if(!known(listening?peer:self,topic) || slot==Long.MIN_VALUE || heard<0 || heard>3 || round<0)return null;
            var advisor=SchoolVisit.branch(topic)!=null?in.read("ThreadGuest",UUIDUtil.CODEC).orElse(null):null;
            if(dev.wildercord.folk.LifeHistory.NONE.equals(advisor) || heard==0 && advisor==null)return null;
            return new Pause(peer,topic,listening,slot,heard,round,advisor);
        }
    }

    /** An unloaded actor cannot hear a line on the strength of a clock
     * jump alone. Everyone has to be present to hear the end of it. */
    static final class Hearing {
        private int one,two;
        Hearing(int heard){one=two=(1<<Math.clamp(heard,0,3))-1;}
        void heard(boolean first,int turn){
            if(turn<0 || turn>=4)return;
            if(first)one|=1<<turn;
            else two|=1<<turn;
        }
        int together(){return Integer.numberOfTrailingZeros(~(one&two));}
        boolean complete(){return together()==4;}
    }

    record Scene(String topic,boolean reversed,int resume,int round,UUID advisor){
        Scene(String topic,boolean reversed,int resume,int round){this(topic,reversed,resume,round,null);}
        Scene(String key){this(key,false,0,0);}
        int trust(){
            var visit=SchoolVisit.branch(topic);
            if(visit!=null)return visit.change();
            return switch(topic){
                case "quarrel"->-4;
                case "confide","after_repair"->7;
                case "quiet","after_rest","after_home"->6;
                default->topic.startsWith("bout_")?2:topic.startsWith("news")?4:5;
            };
        }
        /** Save a decision even in the interval before the first
         * reply. A mere invitation is not a decision. Preserve the age
         * of an existing bookmark until the pair hear something new. */
        Pause bookmark(SectFriends self,SectCast peer,boolean first,long slot,int heard){
            if(heard<resume || heard>=4 || slot==Long.MIN_VALUE || self.owner()==peer)return null;
            if(heard==0 && (advisor==null || dev.wildercord.folk.LifeHistory.NONE.equals(advisor)
                    || SchoolVisit.branch(topic)==null))return null;
            boolean listening=first==reversed;
            var previous=self.interrupted(peer);
            if(heard==resume && previous!=null && (previous.slot==slot || previous.current(slot))
                    && previous.listening==listening && previous.turns==resume
                    && previous.round==round && previous.topic.equals(topic)
                    && java.util.Objects.equals(previous.advisor,advisor))return previous;
            return new Pause(peer,topic,listening,slot,heard,round,advisor);
        }
        void pause(SectFriends a,SectFriends b,long slot,int heard){
            var left=bookmark(a,b.owner(),true,slot,heard);
            var right=bookmark(b,a.owner(),false,slot,heard);
            if(left==null || right==null)return;
            a.pause(left);
            b.pause(right);
        }
        boolean record(SectFriends a,SectFriends b,long slot){
            var host=reversed?b:a;
            var other=reversed?a:b;
            if(!SectFriends.exchange(host,other,slot,trust(),topic))return false;
            if(topic.startsWith("job_"))other.adjust(host.owner(),-2);
            if(topic.startsWith("reply_"))host.adjust(other.owner(),1);
            if(round>0){
                a.reviewed(round);
                b.reviewed(round);
            }
            return true;
        }
        private Event outcome(boolean opening){
            var visit=SchoolVisit.branch(topic);
            if(visit!=null)return switch(visit){
                case FIRST,LATE->Event.RIVAL;
                case HEELS,WRISTS->Event.SHARED;
                case SHARE->Event.REPAIR;
                case LISTEN->Event.CONFIDENCE;
                default->Event.SHARED;
            };
            if(topic.startsWith("bout_") || topic.startsWith("art_"))return Event.TRAINED;
            if(topic.startsWith("reply_") || topic.startsWith("job_"))return opening?Event.RETURN:Event.SHARED;
            return switch(topic){
                case "quarrel"->Event.RIVAL;
                case "after_repair"->opening?Event.APOLOGY:Event.REPAIR;
                case "confide","after_home"->opening?Event.CONFIDENCE:Event.SHARED;
                case "quiet","after_rest","after_lantern"->Event.SHARED;
                default->Event.MET;
            };
        }
        void settle(SectMember a,SectMember b,long slot,long now){
            if(!record(a.friends(),b.friends(),slot))return;
            var host=reversed?b:a;
            var other=reversed?a:b;
            Life.remember(host,other,outcome(true),"court/"+topic);
            Life.remember(other,host,outcome(false),"court/"+topic);
            if(trust()>0){
                host.life().brighten(now);
                other.life().brighten(now);
            }
            if(topic.equals("guest_rest") || topic.equals("guest_hands")){
                host.life().catchBreath(3);
                other.life().catchBreath(2);
            }else if(CourtCoach.teach(topic) && advisor!=null && CourtCoach.free(host) && CourtCoach.free(other)){
                var advice=SchoolVisit.branch(topic);
                host.coach.promise(advisor,other.person(),advice,false,slot);
                other.coach.promise(advisor,host.person(),advice,true,slot);
            }else if(topic.equals("quiet") || topic.equals("after_rest") || topic.equals("bout_reset")){
                host.life().catchBreath(1);
                other.life().catchBreath(1);
            }else if(round>0){
                // Review one real result once. The learner has more to
                // gain from the correction than the winner.
                a.life().improve(a.sparring().lastWinner()==a.seat()?6:12,now);
                b.life().improve(b.sparring().lastWinner()==b.seat()?6:12,now);
            }
            host.updateFitness();
            other.updateFitness();
        }
    }

    static Scene pick(SectMember a,SectMember b,long slot){
        int roll=Math.floorMod(SectFriends.mix(a.campus()+slot*33+a.seat()*83L),12);
        int round=0;
        var one=a.sparring();
        var two=b.sparring();
        if(SectSparring.onPlatform(a.seat()) && (a.seat()^1)==b.seat() && one.lastTurn()>0
                && two.lastTurn()==one.lastTurn() && one.lastWinner()==two.lastWinner()
                && (one.lastWinner()==a.seat() || one.lastWinner()==b.seat()))
            round=Math.min(one.rounds(),two.rounds());
        // A conversation can compare results only after both people
        // finished the same exercise with the same partner.
        var prev=a.friends().subject(b.person());
        var pause=a.friends().interrupted(b.person());
        if(CourtCoach.teach(prev) && prev.equals(b.friends().subject(a.person())) && a.friends().opposite(b.friends())
                && (pause==null || !pause.matches(a.person(),b.friends().interrupted(a.person()),slot))
                && !a.life().tired() && !b.life().tired()){
            var reported=a.coach.compare(a.person(),b.coach,b.person());
            if(!reported.isEmpty())return new Scene(reported,a.friends().answered(b.person()),0,0);
        }
        return pick(a.friends(),b.friends(),slot,roll,a.life().tired(),a.rank().sword() && b.rank().sword(),
            SchoolCadence.of(MastersRules.schoolId(a.school())),delivered(a),delivered(b),round,one.lastTurn());
    }

    private static SectErrand delivered(SectMember m){
        var trip=m.gathering();
        return trip.finished() && trip.deliveries()>0?trip.errand():SectErrand.NONE;
    }

    static Scene pick(SectFriends a,SectFriends b,long slot,int roll,boolean tired,boolean students,
                      SchoolCadence house,SectErrand one,SectErrand two,int round,int turn){
        var pause=a.interrupted(b.owner());
        if(pause!=null && pause.matches(a.owner(),b.interrupted(a.owner()),slot)
                && (pause.round==0 || pause.round==round))
            return new Scene(pause.topic,pause.listening,pause.turns,pause.round,pause.advisor);
        String prior=a.subject(b.owner());
        if(!prior.equals(b.subject(a.owner())) || !a.opposite(b))prior="";
        boolean reverse=a.answered(b.owner());
        if(tired)return new Scene(prior.equals("quiet")?"after_rest":"quiet");
        if(prior.equals("quarrel") || prior.equals("guest_first") || prior.equals("guest_late"))
            return new Scene("after_repair",reverse,0,0);
        if(students && SectSparring.onPlatform(a.owner().ordinal()) && (a.owner().ordinal()^1)==b.owner().ordinal()
                && round>Math.max(a.reviewed(),b.reviewed()) && turn>0 && turn<ExchangeRead.turns.length)
            return new Scene("bout_"+lower(ExchangeRead.turns[turn]),false,0,round);
        if(prior.equals((reverse?b:a).owner().rig()))return new Scene("reply_"+prior,reverse,0,0);
        if(prior.equals("confide"))return new Scene("after_home",reverse,0,0);
        if(prior.equals("news2"))return new Scene("after_lantern",reverse,0,0);
        if(prior.equals("quiet"))return new Scene("after_rest",reverse,0,0);
        if(a.meetings(b.owner())==0 || b.meetings(a.owner())==0)return new Scene(a.owner().rig());
        if(one!=SectErrand.NONE && !prior.equals("job_"+lower(one)))return new Scene("job_"+lower(one));
        if(two!=SectErrand.NONE && !prior.equals("job_"+lower(two)))return new Scene("job_"+lower(two),true,0,0);
        if(students && (roll>=7 || prior.startsWith("reply_")) && !prior.startsWith("art_"))return new Scene("art_"+lower(house));
        if(roll==0 && students && !prior.equals("after_repair"))return new Scene("quarrel");
        if((roll==1 || roll==7) && a.affinity(b.owner())>=50 && !prior.equals("after_home"))return new Scene("confide");
        if(roll>=10 && !prior.startsWith("reply_"))return new Scene(b.owner().rig(),true,0,0);
        String next="news"+(2+roll%5);
        if(next.equals(prior) || next.equals("news2") && prior.equals("after_lantern"))next="news"+(2+(roll+1)%5);
        return new Scene(next);
    }
}
