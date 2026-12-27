package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static java.lang.Math.*;

/** The two witnesses already have posts on a ship and at the warehouse.
 * Only the tram's own households are added to the population plan. */
record SwanFolk(PlannedSpawn post,Work work,int route,int sequence,String title){
    enum Work { BOOTH, PLATFORM, PASSER, PURSER, CART, NETS, TEACHER }
    private static final String[] KEEPERS={"Ari Moss","Lo Reed","Hett of the Line","Peony Bale","Mart Anker","Pip Knots",
        "Bell Noakes","Esme Pike","Noah Shell","Birch End","Cai Helm","Din Bessel"};
    private static final Map<Integer,SwanFolk> DOORS=new HashMap<>();
    private static final List<PlannedSpawn> HOMES=new ArrayList<>();
    static final List<PlannedSpawn> POSTS=roll();
    private static List<PlannedSpawn> roll(){
        for(int n=0;n<12;n++){
            int k=side(n),x=platform(n),z=stop(n).z;
            int turn=k>0?90:-90;
            add(x,1,z,JEWELER_BANKER,2,turn,Work.BOOTH,n,0,KEEPERS[n]);
            add(x,Y+1,z-3,FISHMONGER_SAILOR,4,turn,Work.PLATFORM,n,0,null);
            add(X+5*k,1,z+3,GUILD_RECEPTIONIST,11,180,Work.PURSER,n,0,null);
            for(int i=0;i<3;i++){
                int dispatch=i==0?-9:i==1?8:16;
                if(index(n)>=3)dispatch=-dispatch;
                int u=i==0?3:i==1?4:2;
                add(X+u*k,1,z+dispatch,job(n*3+i),21,i==0?0:180,Work.PASSER,n,i,null);
            }
        }
        for(int j=0;j<CARTS.size();j++){
            int z=CARTS.get(j),k=cartSide(z);
            add(X+6*k,1,z,j%2==1?BAKER_COOK:CARPENTER_MASON,4,k<0?90:-90,Work.CART,j,0,null);
        }
        add(518,2,-89,CARPENTER_MASON,3,-90,Work.NETS,9,0,"Willow Ketch");
        add(855,9,-150,SCHOLAR_SCRIBE,3,90,Work.TEACHER,1,0,"Pell Farrow");
        return List.copyOf(HOMES);
    }
    private static Archetype job(int slot){
        return switch(slot%11){
            case 1->SCHOLAR_SCRIBE;
            case 2,8->FISHMONGER_SAILOR;
            case 3->CLOTHIER_TAILOR;
            case 4->ALCHEMIST_HERBALIST;
            case 6->NOBLE_PATRON;
            case 7->BAKER_COOK;
            case 9->CARPENTER_MASON;
            case 10->BLACKSMITH;
            default->TOWNSFOLK;
        };
    }
    private static int code(int x,int y,int z){
        return (x<<16)|((z+512)<<6)|y;
    }
    int key(){return code(post.lx(),post.ly(),post.lz());}
    boolean hett(){return work==Work.BOOTH && route==2;}
    boolean witness(){return hett() || work==Work.NETS || work==Work.TEACHER;}
    private static void add(int x,int y,int z,Archetype job,int leash,int turn,Work work,int route,int sequence,String title){
        var at=new PlannedSpawn(x,y,z,job,leash,turn);
        var person=new SwanFolk(at,work,route,sequence,title);
        if(DOORS.put(person.key(),person)!=null)throw new IllegalStateException("Crowded post "+at);
        if(work!=Work.NETS && work!=Work.TEACHER)HOMES.add(at);
    }
    static SwanFolk at(int x,int y,int z,Archetype job){
        if(x<479 || x>855 || abs(z)>225 || y<1 || y>15)return null;
        return read(code(x,y,z),job);
    }
    static SwanFolk read(int code,Archetype job){
        var a=DOORS.get(code);
        return a!=null && a.post.archetype()==job?a:null;
    }
}
