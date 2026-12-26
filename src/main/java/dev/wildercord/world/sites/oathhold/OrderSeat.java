package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import java.util.ArrayList;
import java.util.List;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

/** Spectators in four sections. The two rows leave openings
 * for a visitor to get up to the benches. */
record OrderSeat(int dx,int dz){
    static final List<PlannedSpawn> ALL=plan();

    private static List<PlannedSpawn> plan(){
        List<PlannedSpawn> posts=new ArrayList<>();
        Archetype[] crowd={TOWNSFOLK,NOBLE_PATRON,BLACKSMITH,CLOTHIER_TAILOR,
            CARPENTER_MASON,SCHOLAR_SCRIBE,CITY_WATCHMAN,BAKER_COOK};
        int k=1;
        for(int s:new int[]{-1,1})for(int end:new int[]{-1,1}){
            for(int x:new int[]{13,15})for(int z:new int[]{-2,1,2}){
                posts.add(new PlannedSpawn(-74+x*s,x==13?18:19,-100+10*end+z,
                    crowd[(k++*3)%crowd.length],2,90*s));
            }
        }
        int[] xs={-89,-86,-80,-76,-71,-64,-60,-57};
        for(int i=0;i<xs.length;i++)
            posts.add(new PlannedSpawn(xs[i],17,-155,crowd[(i+4)%8],3,i%2==0?165:0));
        for(int s:new int[]{-1,1}){
            for(int i=0;i<4;i++){
                posts.add(new PlannedSpawn(-74+s*3,17,-147+4*i,crowd[4*i%5],2,-s*90));
                posts.add(new PlannedSpawn(-74+s*(6+3*i),17,-63,crowd[(i+1)%6],4,s*52));
            }
            posts.add(new PlannedSpawn(-74+s*5,17,-117,ARENA_PROMOTER,3,0));
            posts.add(new PlannedSpawn(-74+s*4,17,-80,CITY_WATCHMAN,3,180));
        }
        for(int i=0;i<6;i++){
            posts.add(new PlannedSpawn(-53,17,-172+20*i,crowd[i],5,i%2==0?0:180));
        }
        return List.copyOf(posts);
    }

    static OrderSeat at(int x,int y,int z){
        int u=x+74,v=z+100;
        if((Math.abs(u)==13 && y==18 || Math.abs(u)==15 && y==19)
                && Math.abs(v)>=6 && Math.abs(v)<=14)return new OrderSeat(u,v);
        return null;
    }

    int save(){return (dx+32)*64+dz+32;}
    static OrderSeat read(int n){
        if(n==0)return null;
        int x=n/64-32;
        return at(x-74,Math.abs(x)==13?18:19,n%64-132);
    }

    static final class Watch extends Goal {
        private final OathholdCitizen mob;
        Watch(OathholdCitizen mob){
            this.mob=mob;
            setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean canUse(){return mob.bench!=null && mob.freeForWork();}
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            var b=mob.bench;
            if(b==null)return;
            var home=mob.workplace();
            if(mob.distanceToSqr(Vec3.atBottomCenterOf(home))>.25){
                if(mob.getNavigation().isDone() || mob.tickCount%29==0)
                    mob.getNavigation().moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,.43);
            }else mob.getNavigation().stop();
            int who=mob.style();
            double switchSide=(mob.level().getGameTime()+who*143)%443>351?-1:1;
            double x=home.getX()-b.dx+.5+2.31*Math.sin((mob.level().getGameTime()%120+who)*.05236);
            double z=home.getZ()-b.dz+.5+5*switchSide*Math.signum(b.dz);
            double y=home.getY()+(Math.abs(b.dx)==13?.37:-.63);
            mob.getLookControl().setLookAt(x,y,z,17,16);
            float yaw=(float)Math.toDegrees(Math.atan2(mob.getX()-x,z-mob.getZ()));
            if(mob.getNavigation().isDone()){
                mob.setYRot(Mth.rotLerp(.146F,mob.getYRot(),yaw));
                mob.setYBodyRot(mob.getYRot());
            }
        }
        @Override public void stop(){
            if(mob.bench!=null && mob.freeForWork())mob.getNavigation().stop();
        }
    }
}
