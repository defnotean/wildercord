package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** An errand between two real spots on the street. A visitor or a
 * race takes priority. Keep to the safe side of the work surface. */
final class CounterRound extends Goal {
    private final OathholdCitizen who;
    private final int id,dx,dz;
    private final boolean busy;
    private final BlockPos out;
    private int delay;

    CounterRound(OathholdCitizen who,GlassFolk desk){
        this(who,desk.ordinal(),desk.x-desk.post.lx(),desk.z-desk.post.lz(),desk.dx,desk.dz,desk.hot());
    }

    CounterRound(OathholdCitizen who,BoatClub post){
        this(who,post.seat()+16*post.gate().ordinal(),post.toX()-post.post().lx(),post.toZ()-post.post().lz(),
            post.dx(),post.dz(),post.vendor());
    }

    private CounterRound(OathholdCitizen who,int id,int u,int v,int dx,int dz,boolean busy){
        this.who=who;this.id=id;this.dx=dx;this.dz=dz;this.busy=busy;
        out=who.workplace().offset(u,0,v);
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return who.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void stop(){who.getNavigation().stop();delay=0;}

    @Override public void tick(){
        int length=410+id*73%223;
        long t=who.level().getGameTime();
        int k=floorMod(t+id*111,length);
        boolean away=k>=length*3/5;
        var pos=away?out:who.workplace();
        var goal=Vec3.atBottomCenterOf(pos);
        double distance=who.distanceToSqr(goal);
        if(distance>.613){
            if(distance<1.87 && abs(who.getY()-goal.y)<.366){
                who.getNavigation().stop();
                who.getMoveControl().setWantedPosition(goal.x,goal.y,goal.z,.35);
            }else if(--delay<=0 && who.level().hasChunkAt(pos)){
                who.getNavigation().moveTo(goal.x,goal.y,goal.z,.42+.031*(id%5));
                delay=32;
            }
            return;
        }
        who.getNavigation().stop();
        delay=0;
        int beat=floorMod(t+id*29,118);
        boolean look=beat<37;
        double x=dx,z=dz;
        if(look){
            x+=.455*sin(beat*.081);
            z+=.601*sin(beat*.093+id);
        }
        who.getLookControl().setLookAt(goal.x+x,goal.y+(look?1.95:1.082),goal.z+z,24,28);
        who.setYRot(Mth.rotLerp(.213F,who.getYRot(),(float)toDegrees(atan2(-x,z))));
        who.setYBodyRot(who.getYRot());
        if(beat==62 || busy && beat==73 || away && beat==92)who.triggerWorkSwing();
    }
}
