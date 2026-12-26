package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Houses on the inside of the wall. Positive v faces into town. Leave
 * the water approach and gangways on the harbor side open to boats. */
record WallCourt(GateRoad side,int along,Use use,int turn) {
    enum Use { STAIRS, STABLE, ARMORER, MESS, BOWYER, ORCHARD, INFIRMARY }
    int x(int u,int v){return side.x(along-u,GateRoad.OUTER-v);}
    int z(int u,int v){return side.z(along-u,GateRoad.OUTER-v);}
    boolean corner(){return Math.abs(along)==936;}
    PlannedSpawn home(int x,int floor,int v,Archetype role,int tether,int yaw){
        return new PlannedSpawn(x(x,v),floor+1,z(x,v),role,tether,side.yaw()+180+yaw);
    }

    static final List<WallCourt> COURTS=courts();
    static final List<PlannedSpawn> ALL=posts();
    private static List<WallCourt> courts(){
        var rows=new ArrayList<WallCourt>();
        for(var r:GateRoad.values()){
            for(int s:new int[]{-1,1})for(int i=1;i<=18;i++){
                if(r==GateRoad.EAST && i<6)continue;
                int along=s*(48*i+24),k=i/5+r.ordinal()+(s>0?0:1);
                Use type=switch(i%5){
                    case 2 -> Use.STAIRS;
                    case 1 -> k%2==0?Use.STABLE:Use.ARMORER;
                    case 3 -> k%3==1?Use.STABLE:k%3==2?Use.MESS:Use.ARMORER;
                    case 4 -> k%3==0?Use.ORCHARD:Use.BOWYER;
                    default -> k%2==0?Use.INFIRMARY:Use.ORCHARD;
                };
                rows.add(new WallCourt(r,along,type,k%3));
            }
            rows.add(new WallCourt(r,936,Use.ORCHARD,2));
        }
        return List.copyOf(rows);
    }

    private static List<PlannedSpawn> posts(){
        var roster=new ArrayList<PlannedSpawn>();
        for(var q:COURTS){
            if(q.corner()){
                roster.add(q.home(6,0,24,PRIEST_CLERIC,6,52));
                roster.add(q.home(2,0,34,TOWNSFOLK,5,-140));
                continue;
            }
            switch(q.use){
                case STAIRS -> {
                    roster.add(q.home(12,10,11,SCHOLAR_SCRIBE,3,-123));
                    roster.add(q.home(13,20,7,CITY_WATCHMAN,4,-50));
                    roster.add(q.home(6,0,14,CARPENTER_MASON,4,0));
                    roster.add(q.home(-8,0,34,CITY_WATCHMAN,6,108));
                }
                case STABLE -> {
                    roster.add(q.home(1,0,13,CLOTHIER_TAILOR,6,0));
                    roster.add(q.home(-10,0,19,TOWNSFOLK,5,155));
                    roster.add(q.home(9,0,21,CITY_WATCHMAN,5,155));
                }
                case ARMORER -> {
                    roster.add(q.home(6,0,11,BLACKSMITH,3,20));
                    roster.add(q.home(-7,0,17,CITY_WATCHMAN,5,170));
                    roster.add(q.home(9,0,35,BLACKSMITH,3,180));
                }
                case MESS -> {
                    roster.add(q.home(4,0,11,BAKER_COOK,4,-35));
                    roster.add(q.home(-5,0,17,TOWNSFOLK,6,-165));
                    roster.add(q.home(10,0,33,CITY_WATCHMAN,5,140));
                }
                case BOWYER -> {
                    roster.add(q.home(8,0,17,CARPENTER_MASON,4,180));
                    roster.add(q.home(-7,0,19,CITY_WATCHMAN,3,140));
                }
                case ORCHARD -> {
                    roster.add(q.home(0,0,15,ALCHEMIST_HERBALIST,4,0));
                    roster.add(q.home(3,0,27,TOWNSFOLK,4,145));
                }
                case INFIRMARY -> {
                    roster.add(q.home(1,0,12,ALCHEMIST_HERBALIST,3,0));
                    roster.add(q.home(-5,0,17,PRIEST_CLERIC,5,-160));
                }
            }
        }
        return List.copyOf(roster);
    }
}
