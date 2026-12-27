package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.FISHMONGER_SAILOR;

/** Portrait session. Four actual uniforms from the register, one
 * position for each cut in the same light. No custom skin overrides. */
public class NetsTest extends FairWalk {
    @Override protected int fieldOfView(){return 45;}
    @Override protected int delay(boolean first){return first?62:9;}
    @Override protected int distance(){return 6;}
    @Override protected void record(){
        var models=new OathholdPopulation.PlannedSpawn[4];
        for(var site:OathholdPopulation.sampleAllPlannedCitizens()){
            if(site.archetype()!=FISHMONGER_SAILOR)continue;
            var who=OathholdCitizenRules.identityFor(site.lx(),site.ly(),site.lz(),site.archetype());
            int cut=CityDress.outfit(who,site.lx(),site.ly(),site.lz())&3;
            if(models[cut]==null || site.ly()==2 && site.lz()==FairDay.SHELL.z+6 && site.lx()==FairDay.SHELL.x+4 ||
                site.ly()==2 && site.lz()==FairDay.BELL.z+6 && site.lx()==FairDay.BELL.x+4)models[cut]=site;
        }
        x=335;z=290;
        int[] styles=new int[4];
        place("nets",x-12,z-8,x+12,z+16,c->{
            c.fill(x-12,0,z-8,x+12,0,z+14,SPRUCE_PLANKS.defaultBlockState());
            c.fill(x-12,1,z-6,x+12,11,z-6,DYED_TERRACOTTA.cyan().defaultBlockState());
            c.fill(x-12,1,z+12,x+12,11,z+12,DYED_TERRACOTTA.cyan().defaultBlockState());
            for(int i=0;i<4;i++){
                var m=models[i];
                check(m!=null,"No city worker for uniform "+i);
                var p=c.spawnCitizen(x+4*i-6,1,z,FISHMONGER_SAILOR,2,0);
                if(p==null)continue;
                p.configure(m.archetype(),m.lx(),m.ly(),m.lz(),p.blockPosition(),2);
                p.setNoAi(true);
                p.setYRot(0);p.setYHeadRot(0);p.setYBodyRot(0);
                styles[i]=p.style();
                check((p.style()&3)==i,"lost cut "+i);
                System.out.println("SEINE "+i+" "+p.getName().getString()+" "+p.style());
            }
        });
        shot("all",0,2.687,9.966,0,2.2,0);
        loaded(x,0,z);
        time(4760);
        // A camera transfer may unload and replace a spectator chunk.
        // Match the saved outfit on the client, not a session entity ID.
        var block=new net.minecraft.world.phys.AABB(pos(x-8,0,z-2),pos(x+8,4,z+2));
        for(int expected:styles){
            client.waitFor(mc->!mc.level.getEntitiesOfClass(OathholdCitizen.class,block,
                p->p.style()==expected).isEmpty(),80);
        }
        for(int i=0;i<4;i++){
            int a=4*i-6;
            shot("coat"+i,a-.731,2.536,3.498,a,2.193,0);
            shot("shoulder"+i,a+1.527,2.886,-3.094,a,2.238,0);
            shot("eye"+i,a+.296,2.953,2.273,a,2.753,0);
            shot("stand"+i,a-.219,2.297,3.732,a,2.128,0);
        }
    }
}
