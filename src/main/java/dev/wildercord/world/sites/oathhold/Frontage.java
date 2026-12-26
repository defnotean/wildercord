package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;

import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Plot book for the four shopping streets. Measured from the Sun.
 * No blocks or entity types here. Also read by the census before bootstrap. */
final class Frontage {
    private Frontage(){}

    enum Shop {
        SILK(CLOTHIER_TAILOR), PASTRY(BAKER_COOK), SILVER(JEWELER_BANKER), DYE(CLOTHIER_TAILOR),
        STEEL(BLACKSMITH), SHIELDS(BLACKSMITH), BOWS(CARPENTER_MASON), LEATHER(CLOTHIER_TAILOR),
        QUILL(SCHOLAR_SCRIBE), BALM(ALCHEMIST_HERBALIST), INCENSE(PRIEST_CLERIC), GLASS(ALCHEMIST_HERBALIST),
        CATCH(FISHMONGER_SAILOR), CHARTS(SCHOLAR_SCRIBE), SAILS(CLOTHIER_TAILOR), BREAD(BAKER_COOK);
        final Archetype office;
        Shop(Archetype office){this.office=office;}
    }

    /** Street is at +z. There is a through lane at the back and a
     * three-block arcade in front. The first crossing is at radius 288. */
    record Lot(GateRoad road,int hand,int middle,Shop shop,int cut){
        int x(int u,int v){return road.x(hand*(26-v),middle+hand*u);}
        int z(int u,int v){return road.z(hand*(26-v),middle+hand*u);}
        float yaw(){return road.yaw()+90*hand;}
        PlannedSpawn station(int u,int floor,int v,Archetype job,int leash,float turn){
            return new PlannedSpawn(x(u,v),floor+1,z(u,v),job,leash,yaw()+turn);
        }
        boolean court(){return cut==0;}
        int floors(){return cut>=3?3:2;}
        int sill(){return cut==2?7:10;}
    }

    static final List<Lot> LOTS=lots();
    static final List<PlannedSpawn> ALL=posts();

    static Shop counter(int x,int y,int z,Archetype work){
        if(y!=2 || Math.min(Math.abs(x),Math.abs(z))>24)return null;
        for(var h:LOTS){
            if(h.shop.office!=work)continue;
            if((x==h.x(4,2) && z==h.z(4,2)) || (x==h.x(4,17) && z==h.z(4,17)))return h.shop;
        }
        return null;
    }

    private static List<Lot> lots(){
        List<Lot> plots=new ArrayList<>();
        // Stagger the courts and tall houses across the street. The
        // last block in each row ends before the district square.
        int[] rhythm={2,4,0,1,3,1,2,4,1,0,4,3,2,1,4,0,2,3,4,1,3,1,0,4,1,3,2,1,4,3,0,2,3,2,1,4};
        int[][] roll={{0,1,2,3},{1,3,0,2},{2,0,3,1},{3,2,1,0}};
        for(var r:GateRoad.values()){
            int n=0;
            for(int stripe:new int[]{6,7,8,9,10,15,16,17,18}){
                if(r==GateRoad.EAST && stripe>9)break;
                int offset=4*r.ordinal();
                for(int i=0;i<4;i++){
                    int k=(4*n+i+offset*2)%rhythm.length;
                    plots.add(new Lot(r,i<2?-1:1,stripe*48+(i%2==0?14:34),
                        Shop.values()[offset+roll[(n+r.ordinal())%4][i]],rhythm[k]));
                }
                n++;
            }
        }
        return List.copyOf(plots);
    }

    private static List<PlannedSpawn> posts(){
        List<PlannedSpawn> people=new ArrayList<>();
        for(var h:LOTS){
            people.add(h.station(4,1,2,h.shop.office,3,0));
            people.add(h.station(-2,1,13,TOWNSFOLK,6,155));
            if(h.court()){
                people.add(h.station(h.road==GateRoad.EAST?-1:-4,1,-6,h.road==GateRoad.WEST?CARPENTER_MASON:TOWNSFOLK,4,36));
            }else{
                people.add(h.station(1,9,h.sill()+1,h.shop==Shop.SILK?NOBLE_PATRON:TOWNSFOLK,4,0));
                if(h.floors()==3)people.add(h.station(-1,17,3,h.shop.office,4,75));
            }
        }
        // Keep the old roll in its original order when adding the
        // hawkers at the curb, the stage players and their audience.
        for(var h:LOTS){
            people.add(h.station(4,1,17,h.shop.office,4,-27));
            if(h.cut%2==0)people.add(h.station(-3,1,18,h.cut==4?NOBLE_PATRON:TOWNSFOLK,6,92));
        }
        for(var r:GateRoad.values()){
            people.add(new PlannedSpawn(r.x(-17,268),2,r.z(-17,268),TOWNSFOLK,4,r.yaw()-90));
            people.add(new PlannedSpawn(r.x(16,270),2,r.z(16,270),TOWNSFOLK,5,r.yaw()+120));
            if(r==GateRoad.EAST)continue;
            for(int t:new int[]{-1,1}){
                people.add(new PlannedSpawn(r.x(29*t,704),4,r.z(29*t,704),TOWNSFOLK,2,r.yaw()+90*t));
                people.add(new PlannedSpawn(r.x(21*t,708),2,r.z(21*t,708),TOWNSFOLK,4,r.yaw()-90*t));
                people.add(new PlannedSpawn(r.x(24*t,921),2,r.z(24*t,921),CARPENTER_MASON,4,r.yaw()));
            }
        }
        return List.copyOf(people);
    }
}
