package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Streets between the last inner houses and the curtain. Positive
 * depth points from a market stall toward the audience. */
public record FairPitch(Direction face,int along,Use use,int dye) {
    public enum Use {
        ARCH, KITES, SUGAR, POTTERY, GLASS, RIBBON, ORANGE, SAFFRON, TEAHOUSE, BOAT, BELL;
        boolean show(){return this==BOAT || this==BELL;}
    }
    public static final List<FairPitch> ROWS=pitches();
    static final List<PlannedSpawn> ALL=posts();

    public int x(int u,int v){return face.getStepX()*(v-212)+face.getStepZ()*u+(face==Direction.NORTH?along:0);}
    public int z(int u,int v){return face.getStepZ()*(v-212)-face.getStepX()*u+(face!=Direction.NORTH?along:0);}
    public boolean stage(){return use.show();}
    public boolean east(){return x(0,0)>0;}
    int slant(){return dye%3-1;}

    private static List<FairPitch> pitches(){
        var ls=new ArrayList<FairPitch>();
        row(ls,Direction.NORTH,-176,Use.POTTERY,Use.TEAHOUSE,Use.KITES,Use.BELL,Use.ARCH);
        row(ls,Direction.NORTH,48,Use.ARCH,Use.BOAT,Use.RIBBON,Use.ORANGE,Use.GLASS);
        row(ls,Direction.WEST,16,Use.ORANGE,Use.RIBBON,Use.KITES,Use.ARCH,Use.SUGAR,Use.TEAHOUSE);
        row(ls,Direction.EAST,48,Use.GLASS,Use.POTTERY,Use.SAFFRON,Use.ORANGE,Use.SUGAR);
        return List.copyOf(ls);
    }

    private static void row(List<FairPitch> ls,Direction face,int first,Use... uses){
        int u=first;
        for(Use use:uses){
            ls.add(new FairPitch(face,u,use,Math.floorMod(ls.size()*5+3,9)));
            u+=32;
        }
    }

    private PlannedSpawn person(int i,int v,Archetype role,int radius,float turn){
        return new PlannedSpawn(x(i,v),1,z(i,v),role,radius,face.toYRot()+turn);
    }

    Archetype craft(){
        return switch(use){
            case ARCH -> CITY_WATCHMAN;
            case POTTERY, KITES -> CARPENTER_MASON;
            case RIBBON -> CLOTHIER_TAILOR;
            case GLASS -> BLACKSMITH;
            case ORANGE,SAFFRON -> ALCHEMIST_HERBALIST;
            case SUGAR,TEAHOUSE -> BAKER_COOK;
            case BELL -> SCHOLAR_SCRIBE;
            case BOAT -> FISHMONGER_SAILOR;
        };
    }

    static Use counter(int x,int y,int z,Archetype job){
        if(y==1)for(var q:ROWS){
            if(q.stage() || q.use==Use.ARCH || q.craft()!=job)continue;
            int edge=q.use==Use.ORANGE?6:7;
            if(q.x(-6,6)==x && q.z(-6,6)==z || q.x(edge,6)==x && q.z(edge,6)==z)return q.use;
        }
        return null;
    }

    private static List<PlannedSpawn> posts(){
        var ls=new ArrayList<PlannedSpawn>();
        for(var q:ROWS){
            if(q.stage()){
                ls.add(q.person(-12,8,q.craft(),2,-45));
                ls.add(q.person(12,8,STREET_SWEEPER,3,40));
                for(int i:new int[]{-9,-3,4,9})
                    ls.add(q.person(i,10,i==4?NOBLE_PATRON:i==-3?CLOTHIER_TAILOR:TOWNSFOLK,2,180+i*4));
            }else{
                ls.add(q.person(-6,6,q.craft(),2,0));
                ls.add(q.person(q.use==Use.ORANGE?6:7,6,q.use==Use.ARCH?STREET_SWEEPER:q.craft(),2,20));
                ls.add(q.person(5,11,TOWNSFOLK,4,174));
                if(q.dye%3==0)ls.add(q.person(-9,11,NOBLE_PATRON,4,205));
            }
        }
        for(int s:new int[]{-1,1}){
            ls.add(new PlannedSpawn(s*205,1,199,SCHOLAR_SCRIBE,3,s*75));
            ls.add(new PlannedSpawn(s*196,1,204,TOWNSFOLK,3,176));
        }
        return List.copyOf(ls);
    }
}
