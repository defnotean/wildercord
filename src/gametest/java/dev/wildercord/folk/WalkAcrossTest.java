package dev.wildercord.folk;

import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.StreetSoundRoll;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Physical walk cycles. The server sets a destination, the observer
 * watches a fixed chalk mark and reads the client's own walk clock.
 * No character position or joint is keyed after the initial spawn. */
public final class WalkAcrossTest extends BuildingGallery {
    private int frame;
    @Override protected int fieldOfView(){return 39;}
    @Override protected int delay(boolean first){return first?38:9;}
    private record Pose(double x,double z,float speed,float phase,float scale){}
    private Mob subject;
    private int network;

    private void setUp(int ordinal,Archetype job){
        var at=pos(0,0,-4);
        if(job!=null){
            var citizen=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
            citizen.configure(job,2800+ordinal,2,-8,BlockPos.containing(at),16);
            subject=citizen;
        }else{
            subject=EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
            subject.setUUID(new UUID(0,1024L*82));
            RoadHand.COURIER.sign(subject);
        }
        subject.setPersistenceRequired();
        subject.setNoAi(true);
        subject.snapTo(at.x,at.y,at.z,0,0);
        subject.setYBodyRot(0);subject.setYHeadRot(0);
        check(level.addFreshEntity(subject),"not present "+job);
        network=subject.getId();
    }

    private void walk(){
        if(!subject.onGround())return;
        var p=pos(0,0,5);
        if(subject instanceof OathholdCitizen)
            check(subject.getNavigation().moveTo(p.x,p.y,p.z,.36),"blocked on "+subject.blockPosition());
        else
            subject.getBrain().setMemory(MemoryModuleType.WALK_TARGET,new WalkTarget(BlockPos.containing(p),.407F,0));
    }

    private Pose read(){
        return client.computeOnClient(mc->{
            var a=(Mob)mc.level.getEntity(network);
            check(a!=null,"lost model");
            if(!(a instanceof OathholdCitizen))check(RoadHand.look(a)==RoadHand.COURIER,"lost courier tag");
            var step=a.walkAnimation;
            return new Pose(a.getX()-.5,a.getZ()-.5,step.speed(),step.position(),a.getScale());
        });
    }

    private void pass(StreetSoundRoll roll,Archetype job,int i){
        String id=job==null?"courier":job.id;
        server(()->setUp(i,job));
        // Lower the lens for the planted foot, especially under the long robe.
        double theta=Math.toRadians(job==null?25:(i&1)==0?81:38);
        double span=job==null?4.61:(i&1)==0?4.18:4.87;
        view(id+"_still",-Math.sin(theta)*span,1.43,Math.cos(theta)*span,0,1.058,0);
        Pose before=read();
        // Ground navigation only accepts a path after the first physics
        // tick with AI. A signed villager follows a brain walk target.
        server(()->subject.setNoAi(false));
        world.getServer().waitFor(s->subject.onGround(),22);
        server(this::walk);
        int planted=0,photos=0;
        Pose last=before;
        for(int k=0;k<150;k++){
            client.waitTicks(1);
            var now=read();
            double stride=now.z-before.z;
            if(now.speed>.19 && stride>.2)planted++;
            if(now.phase+.001<last.phase)throw new AssertionError("clock reversed "+id);
            if(roll.enabled() && now.z>=-3.33 && now.z<2.98){
                roll.throttle();
                String key="crossing_"+(++frame);
                client.runOnClient(mc->roll.render(mc,key,id+" "+now));
            }
            if(photos<4 && now.z>=-1.08+.598*photos){
                String tag="stride_"+id+"_"+photos;
                client.takeScreenshot(TestScreenshotOptions.of(tag).disableCounterPrefix());
                System.out.println("GAIT "+tag+" "+now);
                photos++;
            }
            last=now;
            if(now.z>2.46)break;
            if(k%7==6)server(this::walk);
        }
        System.out.println("GAIT "+id+" "+planted+" steps "+before+" -> "+last);
        check(last.z-before.z>5.7 && last.phase-before.phase>16 && planted>=13 && photos==4,
              "incomplete crossing "+id+" "+planted+" "+photos+" "+last);
        server(()->subject.discard());
        client.waitTicks(4);
    }

    @Override protected void record(){
        square("steps",18);
        try(var roll=new StreetSoundRoll(client)){
            int i=0;
            for(var person:new Archetype[]{null,GUILD_MASTER,NOBLE_PATRON,PRIEST_CLERIC,SCHOLAR_SCRIBE,
                    BAKER_COOK,CITY_WATCHMAN,FISHMONGER_SAILOR,TOWNSFOLK}){
                pass(roll,person,i++);
            }
        }
    }
}
