package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Each ship has a watch above and below, two people on the gangway
 * and people to meet at either end of the ship. Positions are local. */
final class ShipCompany {
    private ShipCompany(){}
    static final List<PlannedSpawn> ALL=occupants();

    private static List<PlannedSpawn> occupants(){
        var a=new ArrayList<PlannedSpawn>();
        for(var f:ShipRegister.values()){
            int side=f.berth();
            post(a,f,6,1,side*40,FISHMONGER_SAILOR,0);
            post(a,f,5,1,side*47,CITY_WATCHMAN,180);
            post(a,f,8,f.deck,3*side,CARPENTER_MASON,90);
            post(a,f,4,f.deck,-5*side,FISHMONGER_SAILOR,-90);
            post(a,f,-6,f.deck,2*side,BAKER_COOK,-90);
            post(a,f,-11,f.deck,0,f==ShipRegister.GREEN_BELL?JEWELER_BANKER:SCHOLAR_SCRIBE,-90);
            post(a,f,13,f.deck,3*side,CLOTHIER_TAILOR,90);
            post(a,f,24,f.bow,2,CITY_WATCHMAN,-90);
            post(a,f,-23,f.stern,-2,captain(f),-90);
            post(a,f,-14,1,-2,FISHMONGER_SAILOR,-90);
            post(a,f,12,1,2,STREET_SWEEPER,90);
            if(f.deck>=7){
                post(a,f,-24,f.deck,1,NOBLE_PATRON,-90);
                post(a,f,-6,1,2,PRIEST_CLERIC,-90);
            }
        }
        return List.copyOf(a);
    }

    private static Archetype captain(ShipRegister f){
        return switch(f){
            case SUN_CROWN -> NOBLE_PATRON;
            case GREEN_BELL -> BAKER_COOK;
            case SCARLET_KITE -> ALCHEMIST_HERBALIST;
            case TWILIGHT_SCHOOL -> SCHOLAR_SCRIBE;
            case PEARL_HART -> GUILD_RECEPTIONIST;
            case FIRE_SALT -> BLACKSMITH;
        };
    }

    private static void post(List<PlannedSpawn> a,ShipRegister f,int x,int y,int z,Archetype who,float yaw){
        a.add(new PlannedSpawn(f.x(x),y+1,f.z(z),who,3,f.turn>0?yaw:yaw+180));
    }
}
