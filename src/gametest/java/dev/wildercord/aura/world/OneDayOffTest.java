package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.aura.world.TheBandage.*;
import static dev.wildercord.aura.world.FallenChalk.*;

/** Simulated visitors make competing decisions on the same tick.
 * Three independent courts exercise a confidence betrayed, no-show
 * and a closed register with no volunteer. */
public final class OneDayOffTest extends BuildingGallery {
    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel level,int id){
            super(level,new GameProfile(new UUID(9137201,82017+id),"Classmate"+id));
        }
    }
    private final SectMember[][] courts=new SectMember[3][3];
    private Visitor one,other;
    private void cast(int index,int seed){
        var c=BlockPos.containing(pos(index*16,0,0));
        var roll=List.of(c.offset(-44,0,12),c.offset(-44,0,-12),c.offset(-42,0,-10),c.offset(-12,0,-10),
            c.offset(12,0,-10),c.offset(42,0,-10),c.offset(44,0,12),c.offset(44,0,-12));
        int j=0;
        for(var seat:List.of(INNER,WANDERER,INSTRUCTOR)){
            var m=AuraWorld.SECT_MEMBER.create(level,EntitySpawnReason.STRUCTURE);
            m.recordSchool(seed);
            var spot=c.offset(seat==INNER?-17:seat==WANDERER?-19:-20,0,seat==INSTRUCTOR?6:3);
            m.assign("ember",seat.rank,seat.ordinal(),seat.nameIn(seed),0,spot,spot,spot,spot);
            m.courtyard(roll);
            check(level.addFreshEntity(m),"fixture");
            courts[index][j++]=m;
        }
    }
    private String say(SectMember m,Visitor who,int action){
        who.snapTo(m.getX(),m.getY(),m.getZ()+1.8,180,0);
        return new SectVoice(m).page(who,action,FolkTalk.book(who)).words().getString();
    }
    private FallenChalk roll(int index){return FallenChalk.get(courts[index][0]);}
    private void choose(int index){
        var pupil=courts[index][0];var coach=courts[index][2];
        Friendship.record(one,pupil,Friendship.Part.TRUST,72,0);
        Friendship.record(other,pupil,Friendship.Part.TRUST,50,0);
        check(say(pupil,one,GENTLE).contains("wrist"),"no private word");
        check(!Friendship.of(other,pupil).shared(Friendship.Part.WRIST),"leaked injury");
        check(say(pupil,one,VOW).contains("night bell"),"could not promise");
        say(pupil,other,GENTLE);say(pupil,other,VOW);
        say(coach,other,EXPOSE);say(coach,other,QUIET);
        check(roll(index).mayAsk(one.getUUID()),"another visitor answered");
        if(index==0){
            check(say(coach,one,EXPOSE).contains("wrist"),"no consequence");
            say(coach,one,QUIET);
            check(roll(index).reply()==Reply.TOLD,"replayed answer");
            check(say(pupil,one,TOPIC).contains("between us"),"missing boundary");
            check(!say(pupil,other,TOPIC).contains("between us"),"treated two people as one");
        }
    }
    @Override protected void record(){
        square("leave",43);
        time(10010);
        server(()->{
            one=new Visitor(level,1);other=new Visitor(level,2);
            int seed=0;
            while(SectDay.incident(0,seed)!=SectDay.Incident.BOUT)seed++;
            for(int i=0;i<3;i++)cast(i,seed);
        });
        view("three",-2,3.05,11,-2,1.55,3);
        world.getServer().waitFor(s->roll(0)!=null && roll(1)!=null && roll(2)!=null,281);
        server(()->{
            choose(0);choose(1);
            check(roll(2).reply()==Reply.OPEN,"unrelated campus changed");
        });
        time(16900);
        server(()->{
            check(roll(0).reply()==Reply.TOLD && roll(1).reply()==Reply.WAITED && roll(2).reply()==Reply.HERSELF,
                "wrong endings");
            check(say(courts[1][0],one,TOPIC).contains("waited"),"no missed meeting");
        });
        time(3*24000+2550);
        client.waitTicks(33);
        server(()->{
            for(int i=0;i<3;i++)check(!roll(i).seen(FINISHED) && roll(i).phase()==WELL,"fabricated class");
            for(int i=0;i<2;i++){
                var m=courts[i][0];
                var event=i==0?LifeHistory.Event.REVEALED:LifeHistory.Event.FORGOT;
                check(Life.history(m).last(one.getUUID(),event)!=null,"no memory "+event);
                check(Life.history(m).last(other.getUUID(),event)==null,"wrong memory");
                check(say(m,one,SORRY).contains("few days"),"no repair");
                check(roll(i).reply()==Reply.FORGIVEN,"lost apology");
            }
            System.out.println("CHALK separate visitors, revealed, absent, left alone and two apologies. No phantom class.");
        });
    }
}
