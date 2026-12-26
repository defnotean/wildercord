package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

/** Both the public stair on the mainland and all three pier mouths
 * must reach the board, the families above their counters and the court. */
public final class QuayWalkTest extends FleetWalk {
    private void bunk(CityFootpath route,int x,int y,int z){
        check(at(x,y,z).is(net.minecraft.tags.BlockTags.BEDS) &&
            at(x-1,y,z).is(net.minecraft.tags.BlockTags.BEDS),"bunk "+x+" "+y+" "+z);
        route.near(x,y-1,z);
    }

    private void offices(CityFootpath path){
        check(at(537,2,-2).is(OathholdContent.GUILD_REQUEST_BOARD),"dock board");
        path.near(537,1,-2);
        check(at(518,2,0).is(CHEST) && at(518,3,0).isAir(),"cargo chest");
        path.near(518,1,0);
        for(int s:new int[]{-1,1}){
            for(int j=1;j<=12;j++)path.steps(512+j,1+j,s*17);
            for(int j=1;j<=11;j++)path.steps(527-j,13+j,s*11);
            path.steps(551,1,12*s);
        }
        for(var pos:new int[][]{{522,2,-8},{511,14,0},{518,25,-7},{521,2,45},
                {525,11,53},{518,10,86},{552,2,6}}){
            book(pos[0],pos[1],pos[2],2);
            path.near(pos[0],pos[1]-1,pos[2]);
        }
        for(int x=514;x<=532;x++)path.steps(x,1,-2);
        for(int y=2;y<=10;y++)path.steps(511+y,y,63);
        for(int y=2;y<=9;y++)path.steps(504+y,y,82);
        for(int s:new int[]{-1,1})for(int j=7;j<=13;j+=3)bunk(path,509,11,52+s*j);
        for(int j=7;j<=11;j+=2){
            check(at(509,2,52-j).is(SMOKER),"oven "+j);
            path.near(509,1,52-j);
        }
        for(int z=79;z<=85;z+=3){
            check(at(526,2,z).is(SMOKER),"soup "+z);
            path.near(526,1,z);
        }
    }

    private void routes(){
        var path=new CityFootpath(level,169,498,-222,581,222).from(500,0,-2);
        offices(path);
        int beds=0;
        for(int z:new int[]{-44,-68,-94,104,-147,-177,-202,147,177,202}){
            book(511,2,z,1);
            path.near(511,1,z);
            path.steps(518,1,z);
            for(int y:new int[]{11,20}){
                if(y==20 && z!=-68 && z!=-147 && z!=-202 && z!=177)continue;
                for(int s:new int[]{-1,1})bunk(path,510,y,z+2*s);
                beds+=2;
            }
        }
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{32,62,92,148,180}){
                check(at(542,4,z*s).is(LANTERN),"under canopy "+z*s);
                path.steps(545,1,s*z);
            }
            for(int z=0;z<=214;z++)path.steps(547,1,s*z);
            path.steps(577,1,s*215);
        }
        for(int z:new int[]{-120,0,120})path.steps(577,1,z);
        int people=0,far=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(a.lx()<501 || a.lx()>555 || Math.abs(a.lz())>221)continue;
            far=Math.max(far,path.steps(a.lx(),a.ly()-1,a.lz()));
            people++;
        }
        check(people==114 && beds==28,"planned jobs "+people+" and beds "+beds);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(498,0,-225),pos(558,31,225))).size();
        check(n>=people,"missing harbor staff "+n);
        var fish=level.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
            new AABB(pos(542,3,-38),pos(546,7,38)));
        check(fish.size()==16,"fish displays "+fish.size());
        check(fish.stream().filter(f->f.getSlot(0).get().is(net.minecraft.world.item.Items.COD)).count()==8,"cod");
        check(fish.stream().filter(f->f.getSlot(0).get().is(net.minecraft.world.item.Items.SALMON)).count()==8,"salmon");
        System.out.println("QUAY "+people+" posts, far "+far+" steps, 34 bunks, 17 books, 6 ovens, board and cargo");
    }

    @Override protected void record(){
        place("quay",493,-225,649,225,this::basin);
        server(this::routes);
        view("arrival",577,11,0,517,17,0);
        loaded(518,1,0);
        view("admiralty",588,14,15,518,24,1);
        view("navy",571,8,-6,520,20,0);
        view("corner",570,24,59,515,20,6);
        view("gold",550,28,3,530,34,1);
        view("inland",464,11,-4,519,18,0);
        view("entrance",545,4,2,513,6,1);
        view("low",528,4,-1,502,5,-1);
        view("customs",513,4,-11,519,5,7);
        view("rising",509,6,18,524,14,16);
        view("chart",527,18,-2,516,15,0);
        view("map",520,21,4,517,14,0);
        view("dinner",509,27,0,524,26,1);
        view("admiral",520,27,9,518,27,-9);
        view("guild",549,4,2,536,4,-2);
        view("waterfront",578,6,41,524,11,74);
        view("tavern",573,12,49,520,16,54);
        view("fish",550,20,49,525,24,55);
        view("bench",539,4,49,526,5,53);
        view("oven",525,4,51,511,4,43);
        view("common",520,4,40,519,5,60);
        view("bed",513,13,55,509,13,60);
        view("fire",525,14,54,509,12,51);
        view("cook",532,4,83,518,5,82);
        view("old",520,12,82,760,13,-26);
        view("lookout",562,8,89,514,10,81);
        view("pot",514,12,78,545,11,87);
        view("street",548,5,110,542,6,42);
        view("north",575,12,-42,521,16,-71);
        view("silk",549,5,-25,534,8,-74);
        view("market",552,4,-51,540,7,-70);
        view("ice",548,4,-34,543,4,-32);
        view("red",549,5,31,543,5,33);
        view("catch",547,5,-30,543,5,-33);
        view("landing",534,4,-67,509,4,-70);
        view("top",524,22,-70,507,21,-68);
        view("desk",516,21,-65,519,21,-74);
        view("private",513,21,-68,509,22,-68);
        view("dye",523,14,-152,515,14,-143);
        view("custom",563,17,-111,517,14,-65);
        view("lamps",542,4,-106,548,4,-75);
        view("edge",572,6,-195,516,17,-165);
        view("cloth",548,6,-193,527,8,-149);
        view("northgate",547,6,-216,530,10,-189);
        view("wharf",603,38,-132,531,12,-78);
        time(18000);
        view("color",547,6,-188,536,6,-171);
        view("night",548,7,-43,538,5,-88);
        view("haze",580,17,-14,512,22,4);
        view("streetlamp",549,4,-9,539,6,72);
        view("pub",551,5,50,523,12,53);
        view("firelight",524,5,55,509,5,44);
        view("clothes",557,8,163,515,14,157);
        view("south",569,18,219,518,17,172);
    }
}
