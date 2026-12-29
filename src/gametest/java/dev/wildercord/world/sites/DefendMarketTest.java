package dev.wildercord.world.sites;

import dev.wildercord.folk.Life;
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
    private Mob raider;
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
        server(()->raider.setTarget(null));
        client.waitTicks(46);
        server(()->{
            check(answering()==0,"failed to disengage");
            scene(5.76,false);
        });
        until("intercept",78,()->first.guardMove().strike() || first.guardMove()==POST);
        view("crossing",4.3,1.48,3.37,0,1.1,1.84);
        until("moving attacker",155,()->raider.getHealth()<health);
        view("intercept",3.75,1.64,1.63,0,1.03,1.5);
        server(()->{
            check(raider.position().distanceTo(pos(0,0,5.76))>1,"raider never moved");
            check(first.position().distanceTo(initial)>.42,"guard never closed");
            check(friend.getHealth()==friend.getMaxHealth(),"buyer injured during intercept");
            check(raider.getTarget()==first,"attacker not responding");
            check(Life.history(friend).last(first.getUUID(),RESCUE)!=null,"buyer did not witness the rescue");
        });
    }
}
