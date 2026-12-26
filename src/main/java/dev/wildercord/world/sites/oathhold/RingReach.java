package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Ordinary wards stop at the ring. A reach has a walkable shopping
 * street on both banks, with the river between them. Local v is out
 * from the palace. Local u is across the face, within one 48-block lot. */
record RingReach(int side,int station){
    static final List<RingReach> ALL=list();

    static final List<PlannedSpawn> HANDS=hands();
    private static List<PlannedSpawn> hands(){
        var result=new ArrayList<PlannedSpawn>();
        for(RingReach b:ALL)if(!b.span()){
            int v=b.deck()*5;
            var role=b.trim()==1?SCHOLAR_SCRIBE:b.trim()==2?FISHMONGER_SAILOR:BAKER_COOK;
            result.add(new PlannedSpawn(b.x(1,v),1,b.z(1,v),role,3,b.side*90.0F+(v<0?180:0)));
        }
        for(int a:new int[]{-600,600})for(int b:new int[]{-600,600}){
            result.add(new PlannedSpawn(a-2,1,b,CITY_WATCHMAN,5,-90));
            result.add(new PlannedSpawn(a+2,37,b,SCHOLAR_SCRIBE,5,90));
        }
        return List.copyOf(result);
    }

    private static List<RingReach> list(){
        var all=new ArrayList<RingReach>();
        for(int side=0;side<4;side++)for(int k=-552;k<=552;k+=48){
            int a=Math.abs(k);
            if(a<120 || side==3 && a<312)continue;
            all.add(new RingReach(side,k));
        }
        return List.copyOf(all);
    }

    int x(int u,int v){
        return switch(side){
            case 0 -> station+u;
            case 1 -> -630-v;
            case 2 -> -station-u;
            default -> 630+v;
        };
    }
    int z(int u,int v){
        return switch(side){
            case 0 -> 630+v;
            case 1 -> station+u;
            case 2 -> -630-v;
            default -> -station-u;
        };
    }
    boolean span(){return Math.abs(station)%192==120;}
    boolean east(){return x(0,0)>0;}
    boolean north(){return z(0,0)<0;}
    int roll(){return OathholdOrigin.hash(x(0,0),81,z(0,0));}
    int trim(){return (Math.abs(station)/96+side+(station<0?1:0))%3;}
    int deck(){return roll()%2==1?-1:1;}
    Archetype seller(int s,int t){
        int h=roll()+s+3;
        if(t>0 && s==-1)return FISHMONGER_SAILOR;
        if(t<0 && s==1)return CARPENTER_MASON;
        return t>0?OathholdPopulation.quadrantMerchant(east(),north(),h)
            :OathholdPopulation.quadrantSecondary(east(),north(),h);
    }

    private PlannedSpawn resident(int u,int v,Archetype craft){
        return new PlannedSpawn(x(u,v),1,z(u,v),craft,7,90.0F*side+(v>0?180.0F:0.0F));
    }

    List<PlannedSpawn> people(){
        return List.of(resident(-12,-15,seller(-1,-1)),resident(12,-15,seller(1,-1)),
            resident(-12,15,seller(-1,1)),resident(12,15,seller(1,1)),
            resident(7,deck()*36,span()?CITY_WATCHMAN:trim()==0?STREET_SWEEPER:TOWNSFOLK));
    }
}
