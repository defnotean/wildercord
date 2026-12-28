package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.BellFoundry.Role.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.BellHouse.*;

/** A local settlement in one of the workshops, a walk beside the
 * parapet or the other end of a carrier's day on the artisans' road. */
final class StreetPartners {
    private StreetPartners(){}
    private static final String[] NAMES={
        "Tamsin Colebrook","Gregor Kite","Ferris Alderney","Ada Bittern",
        "Della Farthing","Kip Tanner","Adela Hobb","Reeve Corry",
        "Nesta Tern","Giles Thatch","Tobin South","Saskia Beam",
        "Reuel Morland","Cara Leek","Lowri Hail","Wilf Fallow",
        "Eve Rother","Finley Rother","Ida Whyte","Pearl Loddon",
        "Iona Foss","Hilary Thread","Torrey Briar","Edwyn Briar",
        "Edie Bishop","Ainsley Ashby","Albert Sable","Hettie Winch",
        "Sam Pye","Pippa Marsham","Christabel Pine","Wynn Dovey",
        "Osric Cotter","Nessa Lightfoot","Myra Melling","Larkin Snow",
        "Flint Frost","Nell Bradford","Wilhelmina Ford","Garth Peele",
        "Imogen Cobbett","Kellan Fastnet","Fern Eyre","Bertie Greaves",
        "Mae Hopton","Boyd Winter"
    };
    private static void pair(ArrayList<BellFoundry> list,BellHouse b,int z,
            BellFoundry.Role a,Archetype first,int x1,int z1,
            BellFoundry.Role c,Archetype second,int x2,int z2){
        var origin=list.size();
        for(int j=0;j<2;j++){
            var job=j==0?a:c;
            int i=origin+j;
            int x=j==0?x1:x2,at=j==0?z1:z2;
            var p=new OathholdPopulation.PlannedSpawn(x,job.gallery()?17:1,at,j==0?first:second,
                job.road()?22:16,(float)(x<0?-90:90));
            list.add(new BellFoundry(i+1,b,job,z,p,NAMES[i]));
        }
    }
    static List<BellFoundry> roster(){
        var all=new ArrayList<BellFoundry>();
        for(var b:BellHouse.ALL){
            pair(all,b,b.z,FOUNDER,b.side<0?BLACKSMITH:JEWELER_BANKER,b.x(-5),b.z,
                WAX,b.bank()<0?SCHOLAR_SCRIBE:CLOTHIER_TAILOR,b.x(-2),b.z(-1));
            pair(all,b,b.z,WICK,b.side<0?CARPENTER_MASON:ALCHEMIST_HERBALIST,b.x(2),b.z(2),
                BASKET,b.bank()<0?BAKER_COOK:FISHMONGER_SAILOR,b.x(0),b.z(3));
        }
        for(var b:List.of(WREN,HERON)){
            pair(all,b,-215,TUNER,b==WREN?CARPENTER_MASON:SCHOLAR_SCRIBE,b.side*206,-215,
                NOTE,b==WREN?TOWNSFOLK:NOBLE_PATRON,b.side*202,-212);
        }
        int n=0;
        for(int z:BellHouse.WALK){
            var b=BellHouse.ALL.get(n%4);
            pair(all,b,z,VELLUM,n%2==0?SCHOLAR_SCRIBE:PRIEST_CLERIC,-180,z-4,
                BUD,n%2==0?CLOTHIER_TAILOR:ALCHEMIST_HERBALIST,-178,z+4);
            n++;
        }
        for(int side:new int[]{-1,1})for(int z:new int[]{-60,-21,21,60}){
            var b=z<0?(side<0?WREN:HERON):(side<0?MOTH:LILY);
            boolean forge=side<0 && z<0 || side>0 && z>0;
            pair(all,b,z,forge?TONGS:SPOOL,forge?BLACKSMITH:CLOTHIER_TAILOR,side*288,z-7,
                forge?LANTERN:MEASURE,forge?TOWNSFOLK:JEWELER_BANKER,side*286,z+7);
        }
        if(all.size()!=NAMES.length)throw new IllegalStateException("Missing a street partner");
        return List.copyOf(all);
    }
}
