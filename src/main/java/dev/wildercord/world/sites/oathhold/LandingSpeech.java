package dev.wildercord.world.sites.oathhold;

import dev.wildercord.content.WildercordSounds;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Utterance;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;

/** An unheard line is never replayed as a new one on arrival. The same
 * runner who taps the tray makes the sound, on the three contact ticks. */
record LandingSpeech(LandingLine line,long until,boolean recorded,Set<UUID> audience) {
    private void caption(OathholdCitizen a){
        if(line.personal || !(a.level() instanceof ServerLevel level))return;
        for(var p:level.players()){
            if(!p.isAlive() || audience.contains(p.getUUID()) || a.isInvisibleTo(p)
                || p.distanceToSqr(a)>36 || !p.hasLineOfSight(a) || Utterance.listening(p)
                || FolkTalk.inConversation(p))continue;
            audience.add(p.getUUID());
            Aside.to(p,a,line.speaker(),line.words,false);
        }
    }
    static void publicLine(OathholdCitizen down,OathholdCitizen up,LandingLine line,boolean send,boolean beat){
        var a=down.runner().number()==line.seat?down:up;
        var b=a==down?up:down;
        if(line.personal || a.runner().number()!=line.seat)throw new IllegalArgumentException("Wrong caller");
        long t=a.level().getGameTime();
        down.verse(cue(t,send?GIVE:a==down?SPEAK:LISTEN,beat && a==down));
        up.verse(cue(t,send?RECEIVE:a==up?SPEAK:LISTEN,beat && a==up));
        int len=line.recorded()?Utterance.begin(a,b,null,line.key(),Utterance.QUIET):0;
        var call=new LandingSpeech(line,t+(len>0?len:56),len>0,new HashSet<>());
        say(a,call);
        if(len==0)call.caption(a);
    }
    static void aside(OathholdCitizen a,ServerPlayer p,LandingLine line){
        if(!line.personal || a.runner().number()!=line.seat || !line.recorded() || !a.onBowlRoad())return;
        var old=speech(a);
        if(old!=null && !old.line.personal || !a.willing(p))return;
        hush(a);
        if(Utterance.speaking(a))return;
        int len=Utterance.begin(a,p,null,line.key(),Utterance.PRIVATE);
        if(len>0)say(a,new LandingSpeech(line,a.level().getGameTime()+len,true,Set.of()));
    }
    private static void tapTray(OathholdCitizen a,ServerLevel level,int age){
        var sound=WildercordSounds.kit("house_knock");
        if(sound==null || a.isSilent())return;
        double yaw=Math.toRadians(a.yBodyRot);
        double x=a.getX()-.41*Math.sin(yaw)-.263*Math.cos(yaw);
        double z=a.getZ()+.41*Math.cos(yaw)-.263*Math.sin(yaw);
        level.playSound(null,x,a.getY()+1.12,z,sound,SoundSource.NEUTRAL,age==18?.31F:.22F,
            age==18?.882F:age==9?1.207F:1.083F);
    }
    static void update(OathholdCitizen a,long now){
        var call=speech(a);
        if(call!=null){
            if(call.recorded)Utterance.tick(a);
            if(now>=call.until || call.recorded && !Utterance.speaking(a))hush(a);
            else if(!call.recorded && now%5==0 && call.until-now>=25)call.caption(a);
        }
        long cue=a.chorusTime();
        if(role(cue)==0 || role(cue)==PAUSE)return;
        long age=now-at(cue);
        if(age>106){a.verse(-1);return;}
        if(knock(cue) && age>=0 && hit((int)age) && a.onBowlRoad() && a.level() instanceof ServerLevel level)
            tapTray(a,level,(int)age);
    }
}
