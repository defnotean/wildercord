package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Body, voice and itinerary share the same seat. The other end
 * of the itinerary is a place to deliver, study, work or browse. */
enum GlassFolk {
    NELL("Nell Brass","Master blower",BLACKSMITH,-113,1,16,-116,16,0,2),
    LIO("Lio Wisp","Colour mixer",ALCHEMIST_HERBALIST,-105,1,16,-102,13,0,2),
    WREN("Wren Sliver","Apprentice",JEWELER_BANKER,-111,1,13,-106,17,-1,1),
    RED("Red Brindle","Bellows",BLACKSMITH,-103,1,17,-101,17,0,1),
    HARP("Harp Tunn","Cullet cart",CARPENTER_MASON,-118,1,6,-118,8,-1,0),
    LUCK("Luck Berry","Flasks",ALCHEMIST_HERBALIST,-100,1,6,-100,4,1,0),
    FEN("Fen Bell","Bottle returns",TOWNSFOLK,-100,1,37,-100,39,1,0),
    MICA("Mica Pott","Glazier",CARPENTER_MASON,-118,1,37,-118,39,-1,0),
    CARL("Carl Heddle","Oil merchant",FISHMONGER_SAILOR,-102,1,8,-108,12,1,-1),
    HAY("Haysel Brass","Cousin",BAKER_COOK,-116,1,9,-115,15,-1,-1),
    SALT("Salt Lukin","Carrier",FISHMONGER_SAILOR,-113,1,5,-102,7,-1,1),
    MAE("Mae Locke","Furnace inspector",GUILD_RECEPTIONIST,-121,1,18,-121,32,1,0),
    SAVI("Savi Moss","Fire reader",SCHOLAR_SCRIBE,-97,1,20,-97,33,-1,0),
    COR("Cor Night","Clay",TOWNSFOLK,-113,1,37,-118,34,-1,-1),
    LINE("Line Sate","Lamp hook maker",BLACKSMITH,-105,1,37,-100,34,1,-1),
    ROSE("Rose Birr","Chimney",CARPENTER_MASON,-109,1,37,-109,39,0,-1),
    EVE("Eve Good","Chandlery",NOBLE_PATRON,-111,1,10,-103,3,1,-1),
    BOB("Bob Patch","Polisher",JEWELER_BANKER,-115,1,13,-120,14,1,0),
    FINCH("Tallow Finch","Head cartographer",SCHOLAR_SCRIBE,83,3,78,86,77,2,2),
    HESTER("Hester Grey","Map mender",CLOTHIER_TAILOR,87,3,82,89,81,-1,-2),
    SAGE("Sage Ida","Journeys",GUILD_RECEPTIONIST,89,3,78,89,82,-1,1),
    KIT("Kit Norr","First lamp",CARPENTER_MASON,81,3,82,82,84,0,2),
    SNOW("Snow Lev","Reader",TOWNSFOLK,82,3,79,81,77,2,1),
    FOLD("Fold Turner","Waterproofing",ALCHEMIST_HERBALIST,85,3,75,86,75,-1,0),
    BERN("Bern Pike","Chalk and quills",CARPENTER_MASON,68,1,74,66,74,0,-1),
    NOOR("Noor Wick","New maps",SCHOLAR_SCRIBE,68,1,86,70,86,0,1),
    CHA("Cha Fletcher","Old charts",SCHOLAR_SCRIBE,102,1,74,104,74,0,-1),
    BRAN("Bran Oats","Satchels",CLOTHIER_TAILOR,102,1,86,100,86,0,1),
    WIN("Win Carrel","Guide",GUILD_RECEPTIONIST,72,1,81,74,77,2,0),
    MILK("Milk Heel","Road dust",TOWNSFOLK,69,1,77,66,84,-1,-1),
    DROP("Drop Milner","Navigator",FISHMONGER_SAILOR,73,1,84,68,84,-1,1),
    SUNDIAL("Sunny Dent","Recorder",NOBLE_PATRON,65,1,79,69,83,2,1),
    SNIP("Snip Webb","Pressman",CARPENTER_MASON,98,1,77,99,84,1,0),
    EDD("Edd Lime","Pack cook",BAKER_COOK,103,1,83,103,76,0,2),
    MOSS("Moss Barrow","Scout",TOWNSFOLK,90,1,68,77,68,0,1),
    ALBA("Alba Cloud","Retired captain",FISHMONGER_SAILOR,81,1,91,96,91,-1,-1);

    final String name,trade;
    final PlannedSpawn post;
    final int x,z,dx,dz;
    private static final Map<Integer,GlassFolk> AT=new HashMap<>();
    static final List<GlassFolk> ALL=List.of(values());
    static {
        for(var seat:ALL)if(AT.put(seat.code(),seat)!=null)throw new IllegalStateException(seat.name);
    }
    GlassFolk(String name,String trade,Archetype role,int x0,int h,int z0,int x,int z,int dx,int dz){
        this.name=name;this.trade=trade;this.x=x;this.z=z;this.dx=dx;this.dz=dz;
        post=new PlannedSpawn(x0,h,z0,role,17,Math.round((float)Math.toDegrees(Math.atan2(-dx,dz))));
    }
    boolean hot(){return post.lx()<0;}
    private static int key(int x,int y,int z){return x*4096+z*8+y;}
    int code(){return key(post.lx(),post.ly(),post.lz());}
    static GlassFolk at(int x,int y,int z,Archetype job){
        if(y!=1 && y!=3 || !GlassCourts.kiln(x,z) && !GlassCourts.atlas(x,z))return null;
        return read(key(x,y,z),job);
    }
    static GlassFolk read(int k,Archetype role){
        var f=AT.get(k);
        return f!=null && f.post.archetype()==role?f:null;
    }
}
