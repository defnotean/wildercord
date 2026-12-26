package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Posts in the arena stay on the same level as the citizen's work. */
final class TournamentSeats {
    static final List<PlannedSpawn> ALL=list();
    private TournamentSeats(){}

    private static List<PlannedSpawn> list(){
        var seats=new ArrayList<PlannedSpawn>();
        for(int i=0;i<4;i++){
            int dx=i==1?-1:i==3?1:0,dz=i==0?1:i==2?-1:0;
            post(seats,dx,dz,1,14,39,SCHOLAR_SCRIBE);
            post(seats,dx,dz,-2,14,40,i==1?ARENA_PROMOTER:NOBLE_PATRON);
            post(seats,dx,dz,5,16,47,CITY_WATCHMAN);
            post(seats,dx,dz,-4,16,45,TOWNSFOLK);
            post(seats,dx,dz,1,26,47,NOBLE_PATRON);
            post(seats,dx,dz,-2,26,48,GUILD_RECEPTIONIST);
            for(int s:new int[]{-1,1}){
                post(seats,dx,dz,23*s,0,41,((i==0 || i==3)==(s>0))?BAKER_COOK:BLACKSMITH);
                post(seats,dx,dz,18*s,0,36,TOWNSFOLK);
                post(seats,dx,dz,18*s,16,46,s<0?TOWNSFOLK:STREET_SWEEPER);
                post(seats,dx,dz,21*s,26,44,s<0?CLOTHIER_TAILOR:CARPENTER_MASON);
                post(seats,dx,dz,4*s,0,69,i==3?TOWNSFOLK:CITY_WATCHMAN);
                if(i!=3)post(seats,dx,dz,24*s,0,63,((i==0)==(s>0))?BAKER_COOK:BLACKSMITH);
            }
        }
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            seats.add(new PlannedSpawn(-612+s*56+1,1,t*55,s==t?ALCHEMIST_HERBALIST:BLACKSMITH,4,t==1?180:0));
            seats.add(new PlannedSpawn(-612+s*53,1,t*41,s==t?TOWNSFOLK:CITY_WATCHMAN,4,s>0?90:-90));
        }
        return List.copyOf(seats);
    }

    private static void post(List<PlannedSpawn> seats,int dx,int dz,int u,int y,int v,Archetype who){
        int x=dz*u+dx*v,z=dz*v-dx*u;
        float yaw=(float)Math.toDegrees(Math.atan2(x,-z));
        seats.add(new PlannedSpawn(-612+x,y+1,z,who,y>0?3:4,yaw));
    }
}
