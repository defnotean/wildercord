package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

/** The two galleries number the hours from the centre out. The roster
 * is saved by seat, with a free aisle in front of each row. */
public record Listener(int side,int hour,PlannedSpawn post){
    private static final Archetype[] JOBS={
        CLOTHIER_TAILOR,ALCHEMIST_HERBALIST,SCHOLAR_SCRIBE,BLACKSMITH,
        FISHMONGER_SAILOR,BAKER_COOK,STREET_SWEEPER,CARPENTER_MASON,
        TOWNSFOLK,NOBLE_PATRON,JEWELER_BANKER,PRIEST_CLERIC
    };
    public static final List<Listener> ALL;
    static{
        var both=new ArrayList<Listener>();
        for(int side:new int[]{-1,1})for(int i=0;i<12;i++){
            int x=(9+4*(i%6))*side,z=-685-5*(i/6);
            var job=JOBS[side<0?i:(5*i+3)%12];
            both.add(new Listener(side,i,new PlannedSpawn(x,2,z,job,3,side*41)));
        }
        ALL=List.copyOf(both);
    }
    static final int FLIGHT_COOLDOWN=198;
    static boolean returned(long trip,long now){return trip==0 || now-(trip>>>5)>=FLIGHT_COOLDOWN;}
    public int id(){return hour+1+(side>0?12:0);}
    public Listener other(){return ALL.get(hour+(side>0?0:12));}
    public String name(){return Echoes.of(this).name();}
    static Listener read(int id,Archetype job){
        if(id<1 || id>ALL.size())return null;
        var r=ALL.get(id-1);
        return r.post.archetype()==job?r:null;
    }
    static Listener seat(int x,int y,int z,Archetype job){
        if(y==2 && (z==-685 || z==-690))for(var r:ALL){
            if(x==r.post.lx() && z==r.post.lz() && job==r.post.archetype())return r;
        }
        return null;
    }

    /** The small delay between neighbours makes a cheer
     * travel across the square. One synchronized event triggers each reaction. */
    static final class Watch extends Goal {
        private final OathholdCitizen person;
        Watch(OathholdCitizen who){
            person=who;
            setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public boolean canUse(){return person.listener()!=null && person.freeForWork();}
        @Override public boolean canContinueToUse(){return canUse();}
        @Override public void stop(){
            person.theatreBeat(0);
            person.getNavigation().stop();
        }
        @Override public void tick(){
            var r=person.listener();
            if(r==null)return;
            long now=person.level().getGameTime();
            int q=floorMod(now-7*r.hour-2*r.post.lx(),360);
            boolean reply=person.flight()!=0 && now-(person.flight()>>>5)<188;
            if(q==0 || q==98 || q==236)
                person.theatreBeat(now<<2 | (reply || q==236?3:q==0?1:2));
            if(person.spectator()==0)person.theatreBeat(now<<2);
            double reach=reply?1.18:1.28*pow(max(0,sin(.01745329252*q+.214*r.side)),3);
            var home=Vec3.atBottomCenterOf(person.workplace());
            var goal=home.add(.49*sin(Mummer.phase(now)*3+r.id()),0,.117+reach);
            var gap=goal.subtract(person.position());
            if(gap.horizontalDistance()>3.74 || abs(gap.y)>.41){
                if(person.getNavigation().isDone() || person.tickCount%31==0)
                    person.getNavigation().moveTo(home.x,home.y,home.z,.55);
                return;
            }
            person.getNavigation().stop();
            person.setXxa(0);person.setZza(0);
            double v=min(1,.092/max(.00001,gap.horizontalDistance()));
            person.move(MoverType.SELF,new Vec3(gap.x*v,0,gap.z*v));
            double follow=(reply || q>328)?88:toDegrees(atan2(abs(r.post.lx()),-673-r.post.lz()));
            float yaw=Mth.rotLerp(.22F,person.getYRot(),(float)(follow*r.side+5*sin(q*.064)));
            person.setYRot(yaw);
            person.setYBodyRot(yaw);
            person.setYHeadRot(yaw);
        }
    }
}
