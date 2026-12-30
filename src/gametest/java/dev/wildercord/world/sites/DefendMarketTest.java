package dev.wildercord.world.sites;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.oathhold.KnightBeat;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.WatchWeapon.Action.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The watch selects its own actions. No forced AI goal or damage call.
 * First hold the raider on a mark and let a neighbour cross into the
 * thrust, then run a real chase and a hand-off to an uninjured officer. */
public final class DefendMarketTest extends BuildingGallery {
    private final List<Mob> cast=new ArrayList<>();
    private OathholdCitizen first,second,third,friend;
    private Mob raider,champion,bastion,accomplice;
    private float sheltered;
    private int serial;
    private boolean ready;
    private float health;
    private Vec3 initial;
    @Override protected int delay(boolean intro){return intro?36:2;}
    private <T extends Mob> T enter(T person,double x,double z,float yaw,boolean waiting){
        var p=pos(x,0,z);
        person.snapTo(p.x,p.y,p.z,yaw,0);
        person.setYBodyRot(yaw);
        person.setYHeadRot(yaw);
        person.setNoAi(waiting);
        person.setPersistenceRequired();
        check(level.addFreshEntity(person),"missing performer "+person);
        cast.add(person);
        return person;
    }
    private OathholdCitizen atPost(Archetype role,double x,double z){
        var c=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        c.configure(role,2000+serial++,14,3,BlockPos.containing(pos(x,0,z)),6);
        return enter(c,x,z,0,role!=CITY_WATCHMAN);
    }
    private void scene(double range,boolean wait){
        for(var m:cast)m.discard();
        cast.clear();
        first=atPost(CITY_WATCHMAN,0,0);
        initial=first.position();
        friend=atPost(TOWNSFOLK,wait?2.4:0,wait?2.2:-2.1);
        raider=enter(EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND),0,range,180,wait);
        raider.setTarget(friend);
        health=raider.getHealth();
        check(!raider.isBaby(),"fixture must be an adult");
    }
    private void log(String label){
        System.out.println("DEFEND "+label+" time="+level.getGameTime()+" guard="+first.guardMove()
            +" age="+(level.getGameTime()-start(first.guardCue()))+" guardHP="+first.getHealth()
            +" service="+first.service()+" veteran="+veteran(first.guardCue())
            +" d="+first.distanceTo(raider)+" threatHP="+raider.getHealth()+" wardHP="+friend.getHealth()
            +" move="+initial.distanceTo(first.position()));
    }
    private void until(String label,int limit,BooleanSupplier test){
        for(int i=0;i<limit;i++){
            server(()->ready=test.getAsBoolean());
            if(ready){server(()->log(label));return;}
            client.waitTicks(1);
        }
        server(()->log(label+" timeout"));
        throw new AssertionError(label);
    }
    private int answering(){
        int n=0;
        for(var m:cast)if(m instanceof OathholdCitizen c && c.guardCue()!=0)n++;
        return n;
    }
    private void screen(){
        var state=Blocks.BRICKS.defaultBlockState();
        for(int z=-6;z<=12;z++)for(int y=0;y<4;y++)level.setBlock(BlockPos.containing(pos(2,y,z)),state,2);
    }
    private void posts(){
        // The two on-duty officers from Lists Road. The third is off
        // duty. The market partition puts Barley out of sight of Cora.
        var origin=new BlockPos(395,168,0);
        champion=AuraWorld.OATHBOUND_BLADE_CHAMPION.create(level,EntitySpawnReason.STRUCTURE);
        bastion=AuraWorld.OATHBOUND_BASTION.create(level,EntitySpawnReason.STRUCTURE);
        KnightBeat.assign(champion,origin,-360,1,-4);
        KnightBeat.assign(bastion,origin,-396,1,-4);
        check(KnightBeat.number(champion)==10 && KnightBeat.number(bastion)==19,"assign Lists Road");
        enter(champion,-6,1,0,false);
        enter(bastion,4,0,0,false);
        third=atPost(CITY_WATCHMAN,-10,0);
        check(!bastion.hasLineOfSight(first) && !bastion.hasLineOfSight(raider),"partition missing");
    }
    private void table(String label){
        System.out.println("RELIEF "+label+" tick="+level.getGameTime()+" watch="+first.guardMove()
            +" reserve="+third.guardMove()+" Cora="+champion.getTarget()+" Barley="+bastion.getTarget()
            +" hidden="+!champion.hasLineOfSight(raider)+" first="+raider.getHealth()
            +" second="+(accomplice==null?"absent":accomplice.getHealth()));
    }
    private Vec3 onPost,lastStep;
    private boolean back;
    private void returnToDuty(){
        server(()->{
            check(second.distanceToSqr(onPost)>4,"second responder never left the post");
            raider.setTarget(null);
            lastStep=second.position();
        });
        for(int i=0;i<93 && !back;i++){
            client.waitTicks(3);
            server(()->{
                check(second.position().distanceTo(lastStep)<1.85,"jumped back to the post");
                lastStep=second.position();
                var record=Life.history(second).last(friend.getUUID(),RETURN);
                if(record!=null && record.subject().equals("back_at_post")){
                    check(second.guardCue()==0 && second.distanceToSqr(onPost)<3,"return reported at the wrong place");
                    back=true;
                }
            });
        }
        check(back,"watchman failed to walk back to the market");
        view("back_on_post",-.71,1.73,2.53,-4,1.11,0);
        server(()->System.out.println("DEFEND relief walked back to "+second.position()+" expected "+onPost));
    }
    private void promotion(){
        server(()->{
            for(var m:cast)m.discard();
            cast.clear();
            var guard=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
            // A reproducible recruit. The service record and all five
            // weapon hits must come from the guard's own actions.
            guard.setUUID(new java.util.UUID(48,1));
            guard.configure(CITY_WATCHMAN,2027,14,3,BlockPos.containing(pos(0,0,0)),6);
            first=enter(guard,0,0,0,false);
            initial=first.position();
            friend=atPost(TOWNSFOLK,3.73,4.13);
        });
        for(int i=0;i<5;i++){
            int previous=i;
            boolean trained=previous>=4;
            if(i!=0)client.waitTicks(17);
            server(()->{
                check(first.service()==previous && first.guardCue()==0,"incorrect service or unsettled post");
                // Reset the marks between trials for the same range,
                // angle and framing, keeping the original officer.
                first.getNavigation().stop();
                first.snapTo(initial.x,initial.y,initial.z,0,0);
                first.setYBodyRot(0);
                first.setYHeadRot(0);
                first.setDeltaMovement(Vec3.ZERO);
                raider=enter(EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND),0,1.58,180,true);
                raider.setTarget(friend);
                raider.setHealth(1);
            });
            until("service draw",65,()->first.guardMove()==THRUST);
            server(()->check(veteran(first.guardCue())==trained,"incorrect opening rank"));
            int id=first.getId();
            client.waitFor(mc->mc.level.getEntity(id) instanceof OathholdCitizen guard
                && guard.guardMove()==THRUST && veteran(guard.guardCue())==trained
                && age(mc.level.getGameTime(),guard.guardCue())>=4,18);
            if(previous==0 || trained)view(trained?"veteran":"recruit",3.31,1.38,1.78,0,1.18,.38);
            until("service confirmed",28,()->!raider.isAlive());
            until("lower the haft",38,()->first.guardMove()==STAND);
            server(()->{
                check(first.service()==previous+1,"no record of service");
                check(veteran(first.guardCue())==trained,"changed stance mid-exchange");
                check(Life.history(first).last(raider.getUUID(),WON)!=null,"no memory of defending a buyer");
            });
            until("back on post",27,()->first.guardCue()==0);
        }
    }
    private void mixed(){
        time(2343);
        server(()->{
            scene(5,true);
            var buyer=pos(-3,0,5.8);
            friend.snapTo(buyer.x,buyer.y,buyer.z,0,0);
            screen();
            // One tough attacker, to keep both incidents live while
            // the second patrol makes its normal staggered scan.
            raider.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(150);
            raider.setHealth(150);
            first.setHealth(6);
        });
        until("draw before the alarm",39,()->first.guardMove()==SET);
        server(this::posts);
        until("a knight takes the watchman's place",39,()->first.guardMove()==YIELD && champion.getTarget()==raider);
        server(()->{
            table("answer");
            check(bastion.getTarget()==null && third.guardCue()==0,"idle reserves abandoned the post");
            var report=Life.history(champion).last(raider.getUUID(),REPORTED);
            check(report!=null && report.subject().equals("watch_bell") && report.witness().equals(first.getUUID()),
                "knight did not hear the watchman");
            check(Life.history(first).last(champion.getUUID(),COVERED)!=null,"no acknowledgment");
            var buyer=atPost(TOWNSFOLK,9,3);
            accomplice=enter(EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND),7,6,180,true);
            accomplice.setTarget(buyer);
        });
        view("bell",-.7,2.33,-5,-3,1.18,1.5);
        until("other street still guarded",53,()->bastion.getTarget()==accomplice);
        server(()->{
            table("two incidents");
            check(champion.getTarget()==raider && !bastion.hasLineOfSight(raider),"a different street stole the detail");
            check(third.guardCue()==0,"unnecessary third responder");
        });
        view("second",10.3,2.6,-1,6,1.4,4);
        server(()->{
            var block=Blocks.BRICKS.defaultBlockState();
            for(int z=-6;z<=13;z++)for(int y=0;y<6;y++)level.setBlock(BlockPos.containing(pos(-13,y,z)),block,2);
            var p=pos(-19,0,8);
            raider.snapTo(p.x,p.y,p.z,0,0);
            sheltered=raider.getHealth();
            check(!champion.hasLineOfSight(raider),"witness still sees raider");
        });
        until("cut off",12,()->champion.getTarget()==null);
        client.waitTicks(24);
        server(()->{
            table("old trail");
            var nav=champion.getNavigation().getTargetPos();
            check(raider.getHealth()==sheltered && champion.getTarget()==null,"through-wall pursuit or hit");
            check(nav==null || !nav.closerThan(raider.blockPosition(),3),"following unseen assailant");
            check(first.isAlive() && third.guardCue()==0,"reserves did not stand down");
        });
        view("lost",.6,2.78,-5,-3.1,1.31,2);
        until("other street defended",188,()->accomplice.getHealth()<accomplice.getMaxHealth());
        server(()->{
            table("guarded");
            check(first.isAlive() && friend.getHealth()==friend.getMaxHealth(),"civilian harmed");
            check(raider.getHealth()==sheltered,"crossed a solid wall");
        });
    }
    @Override protected void record(){
        square("watch",23);
        world.getServer().runCommand("difficulty normal");
        view("counter",3.3,1.8,3,0,1,0);
        server(()->scene(.63,true));
        until("close tell",42,()->first.guardMove()==DRIVE);
        view("shorten",2.86,1.42,1.58,0,1.1,.37);
        until("shaft",22,()->raider.getHealth()<health);
        view("haft",2.84,1.13,.54,0,1,.35);
        client.waitTicks(12);
        server(()->{
            check(raider.getTarget()==first,"nothing drew the attacker away");
            check(Life.history(friend).last(first.getUUID(),RESCUE)!=null,"missing memory of the rescue");
            check(raider.getHealth()>health-3.2,"two hits on one pass");
            scene(1.73,true);
        });
        until("reach",50,()->first.guardMove()==THRUST);
        server(()->{
            var p=pos(0,0,.858);
            friend.snapTo(p.x,p.y,p.z,90,0);
        });
        until("check the point",24,()->first.guardMove()==CHECK);
        view("bystander",3.64,1.34,1.02,0,1,.82);
        server(()->{
            check(raider.getHealth()==health && friend.getHealth()==friend.getMaxHealth(),"hit through the buyer");
            scene(2.45,true);
            for(int x=-3;x<=3;x++)for(int y=0;y<3;y++)level.setBlock(BlockPos.containing(pos(x,y,1)),Blocks.BRICKS.defaultBlockState(),2);
        });
        client.waitTicks(47);
        server(()->{
            check(raider.getHealth()==health && answering()==0,"saw a crime through the wall");
            for(int x=-3;x<=3;x++)for(int y=0;y<3;y++)level.setBlock(BlockPos.containing(pos(x,y,1)),Blocks.AIR.defaultBlockState(),2);
            scene(5,true);
            first.setHealth(6);
            second=atPost(CITY_WATCHMAN,-4,0);
            onPost=second.position();
            third=atPost(CITY_WATCHMAN,8,0);
        });
        until("relief",52,()->first.guardMove()==YIELD && second.guardCue()!=0);
        view("relief",2.8,2.34,-6,-.75,1,.25);
        server(()->{
            check(answering()==2 && third.guardCue()==0,"too many responders");
            check(Life.history(first).last(second.getUUID(),REPORTED)!=null,"backup did not receive the report");
            check(Life.history(second).last(first.getUUID(),MET)!=null,"backup lacks a source");
        });
        until("fall back",45,()->first.guardCue()==0);
        server(()->check(initial.distanceTo(first.position())>1.35,"retreated in place"));
        until("relief lands",149,()->raider.getHealth()<health);
        returnToDuty();
        server(()->{
            check(answering()==0,"failed to disengage");
            scene(5.76,false);
        });
        until("intercept",78,()->first.guardMove().strike() || first.guardMove()==POST);
        // Measure the actual interception before the screenshot call
        // yields ticks. A mobile raider can then drive the guard back.
        server(()->{
            var danger=pos(0,0,5.76);
            var gain=initial.distanceTo(danger)-first.position().distanceTo(danger);
            System.out.println("DEFEND advanced "+gain+" blocks toward "+danger+" before contact from "+initial);
            check(gain>.42,"guard never closed");
        });
        view("crossing",4.3,1.48,3.37,0,1.1,1.84);
        until("moving attacker",155,()->raider.getHealth()<health);
        view("intercept",3.75,1.64,1.63,0,1.03,1.5);
        server(()->{
            check(raider.position().distanceTo(pos(0,0,5.76))>1,"raider never moved");
            check(friend.getHealth()==friend.getMaxHealth(),"buyer injured during intercept");
            check(raider.getTarget()==first,"attacker not responding");
            check(Life.history(friend).last(first.getUUID(),RESCUE)!=null,"buyer did not witness the rescue");
        });
        promotion();
        mixed();
    }
}
