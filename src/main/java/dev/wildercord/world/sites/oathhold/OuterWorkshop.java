package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Each corner faces into the precinct it serves. The stoneworker,
 * player, resident and client artist use the same local coordinates. */
public enum OuterWorkshop {
    BELLHOUSE(-72,-693,BLACKSMITH),
    GLASSHOUSE(72,-693,ALCHEMIST_HERBALIST),
    BREADHOUSE(-72,693,BAKER_COOK),
    WEIGHHOUSE(72,693,JEWELER_BANKER);

    private final int center,street;
    private final Archetype craft;
    OuterWorkshop(int x,int z,Archetype work){
        center=x; street=z; craft=work;
    }

    public int x(int u){return center+(street<0?u:-u);}
    public int z(int v){return street+(street<0?v:-v);}
    public Direction face(){return street<0?Direction.SOUTH:Direction.NORTH;}
    public static final List<OuterWorkshop> SITES=List.of(values());
    static final List<PlannedSpawn> ALL=posts();

    private PlannedSpawn worker(int x,int y,int z,Archetype job,int r,float turn){
        return new PlannedSpawn(x(x),y+1,z(z),job,r,face().toYRot()+turn);
    }

    private static List<PlannedSpawn> posts(){
        List<PlannedSpawn> ls=new ArrayList<>();
        for(var q:SITES){
            ls.add(q.worker(-2,0,16,q.craft,3,0));
            ls.add(q.worker(6,0,17,TOWNSFOLK,4,164));
            ls.add(q.worker(-7,0,17,STREET_SWEEPER,5,69));
            ls.add(q.worker(1,0,18,q.street<0?PRIEST_CLERIC:CITY_WATCHMAN,6,218));
            ls.add(q.worker(-19,0,2,TOWNSFOLK,6,175));
            ls.add(q.worker(19,0,-4,q.craft,5,-35));
            ls.add(q.worker(4,0,-20,TOWNSFOLK,6,82));
            switch(q){
                case BELLHOUSE -> {
                    for(int s:new int[]{-1,1}){
                        ls.add(q.worker(10*s,0,8,BLACKSMITH,4,135*s));
                        ls.add(q.worker(13*s,0,-4,CARPENTER_MASON,3,-41*s));
                        ls.add(q.worker(4*s,0,-11,BLACKSMITH,3,171));
                    }
                    ls.add(q.worker(4,0,1,SCHOLAR_SCRIBE,2,63));
                }
                case GLASSHOUSE -> {
                    for(int s:new int[]{-1,1}){
                        ls.add(q.worker(s*8,0,2,ALCHEMIST_HERBALIST,3,87*s));
                        ls.add(q.worker(s*8,0,-9,PRIEST_CLERIC,4,78*s));
                        ls.add(q.worker(s*2,0,6,TOWNSFOLK,4,145*s));
                    }
                    ls.add(q.worker(0,0,-12,SCHOLAR_SCRIBE,4,-27));
                }
                case BREADHOUSE -> {
                    for(int s:new int[]{-1,1}){
                        ls.add(q.worker(s*10,0,1,BAKER_COOK,2,0));
                        ls.add(q.worker(s*12,0,11,TOWNSFOLK,4,132*s));
                        ls.add(q.worker(s*3,0,-9,CARPENTER_MASON,3,87*s));
                    }
                    ls.add(q.worker(0,0,2,BAKER_COOK,4,-27));
                }
                case WEIGHHOUSE -> {
                    for(int s:new int[]{-1,1}){
                        ls.add(q.worker(s*11,0,6,JEWELER_BANKER,2,0));
                        ls.add(q.worker(s*11,0,11,NOBLE_PATRON,4,174));
                        ls.add(q.worker(s*6,0,-8,SCHOLAR_SCRIBE,3,87*s));
                        ls.add(q.worker(s*10,0,-12,CITY_WATCHMAN,2,0));
                    }
                }
            }
        }
        return List.copyOf(ls);
    }
}
