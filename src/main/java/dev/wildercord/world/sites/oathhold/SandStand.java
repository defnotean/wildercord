package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Each school has a party in the curved seats. Split each party
 * across three tiers and leave the stairs and intermediate landings open. */
public record SandStand(int id,SandFighter favourite,PlannedSpawn post){
    public static final List<SandStand> ALL=places();
    private static List<SandStand> places(){
        var jobs=new Archetype[]{TOWNSFOLK,NOBLE_PATRON,BLACKSMITH,SCHOLAR_SCRIBE,CLOTHIER_TAILOR,BAKER_COOK,
            CARPENTER_MASON,FISHMONGER_SAILOR,ALCHEMIST_HERBALIST,STREET_SWEEPER,JEWELER_BANKER};
        int[][][] pairs={
            {{34,13,5},{33,15,5},{36,13,7},{35,15,7},{41,15,12},{40,18,12}},
            {{30,21,5},{28,23,5},{32,22,7},{30,24,7},{35,25,12},{34,27,12}},
            {{23,28,5},{21,30,5},{24,30,7},{23,31,7},{27,34,12},{25,36,12}},
            {{15,33,5},{13,34,5},{16,35,7},{14,36,7},{17,40,12},{15,41,12}}
        };
        var places=new ArrayList<SandStand>();
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1})for(int k=0;k<4;k++){
            var fan=SandFighter.ALL.get((s<0?0:1)+(t<0?0:8)+2*k);
            for(int[] v:pairs[k]){
                int x=v[0]*s,z=v[1]*t,n=places.size();
                var role=jobs[floorMod(n*7+fan.ordinal()*3,jobs.length)];
                float yaw=(float)toDegrees(atan2(x,-z));
                places.add(new SandStand(n,fan,new PlannedSpawn(SandFighter.X+x,v[2]+1,z,role,2,yaw)));
            }
        }
        return List.copyOf(places);
    }
    public static SandStand at(int x,int y,int z,Archetype role){
        if(y!=6 && y!=8 && y!=13 || abs(x-SandFighter.X)>43 || abs(z)>43)return null;
        for(var f:ALL){
            var p=f.post;
            if(p.ly()==y && p.lx()==x && p.lz()==z && p.archetype()==role)return f;
        }
        return null;
    }
    public static SandStand get(int id){return id<0 || id>=ALL.size()?null:ALL.get(id);}
    // Fourth lane reserved for the crowd. No match or timer.
    public long ticket(){return Long.MIN_VALUE|(3L<<7)|id;}
    static SandStand decode(long word){return word<0 && (word>>7&3)==3?get((int)(word&127)):null;}

    static final class Watch extends Goal {
        private final OathholdCitizen actor;
        final SandStand seat;
        Watch(OathholdCitizen actor,SandStand seat){
            this.actor=actor;
            this.seat=seat;
            setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean canUse(){return actor.freeForWork();}
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void stop(){actor.getNavigation().stop();}
        @Override public void tick(){
            var home=actor.workplace();
            long now=actor.level().getGameTime();
            var p=seat.post;
            var rail=Vec3.atBottomCenterOf(home);
            if(actor.distanceToSqr(rail)>1.05){
                if(actor.tickCount%29==0)actor.getNavigation().moveTo(rail.x,rail.y,rail.z,.46);
                return;
            }
            actor.getNavigation().stop();
            long turn=SandCard.when(now,seat.favourite);
            boolean busy=turn!=Long.MIN_VALUE;
            int row=busy?SandCard.row(SandCard.lane(turn)):0;
            double x=rail.x+SandFighter.X-p.lx(),z=rail.z-p.lz()+row,y=rail.y-p.ly()+2;
            int chat=floorMod(now+257L*(seat.id/2),492);
            if(!busy && chat<115){
                var other=ALL.get(seat.id^1).post;
                x=rail.x+other.lx()-p.lx();z=rail.z+other.lz()-p.lz();y=rail.y+1.4;
                if(chat==(seat.id%2==0?10:57))actor.triggerWorkSwing();
            }else x+=2.69*sin(.047*(now%137+seat.id));
            float yaw=(float)toDegrees(atan2(actor.getX()-x,z-actor.getZ()));
            actor.setYRot(Mth.rotLerp(.23F,actor.getYRot(),yaw));
            actor.setYBodyRot(actor.getYRot());
            actor.getLookControl().setLookAt(x,y,z,22,16);
        }
    }
}
