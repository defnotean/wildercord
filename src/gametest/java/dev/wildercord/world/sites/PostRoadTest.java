package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Ward;
import dev.wildercord.world.sites.oathhold.WardFolk;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

/** Same camera heights as the focused reconstructions, on the full
 * natural seed. Include the other side of the street and the country
 * beyond the wall. Leave every pre-existing street and resident alone. */
public final class PostRoadTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        OathholdMegacityTest.visit(client,(world,x,y,z)->{
            var trip=new Street(client,world,new BlockPos(x,y,z));
            world.getServer().runCommand("time set 4700");
            trip.walk("01_green_lane",-185,-38,-211,4.97,-41);
            trip.roster(Ward.STILL,-200,-28);
            trip.walk("02_leaf",-208,-15,-192,4.28,-25);
            trip.frame("03_west", -183,47,-5,-199,14,-40,13,73);
            trip.walk("04_still",-201,-36,-193,3,-43);
            trip.walk("05_fork",-161,9,-194,4,8);
            trip.walk("06_rose",185,-38,212,4.97,-41);
            trip.roster(Ward.LOOM,200,-28);
            trip.walk("07_fox",198,-6,199,6.2,-22);
            trip.frame("08_east",169,42,-9,204,7,-36,13,73);
            trip.walk("09_turn",213,-37,180,3,-38);
            trip.walk("10_sun_gate",1,207,13,6,165);
            trip.walk("11_seam",-31,154,-74,5,146);
            trip.frame("12_terrace",-76,36,-69,-71,16,-107,12,77);
            trip.frame("13_capital",49,84,79,-107,14,-139,16,80);
            trip.frame("14_docks",621,60,-285,638,4,-250,12,73);
            trip.walk("15_tide",636,-255,684,4.21,-251);
            trip.walk("16_rope",636,-255,594,4,-243);
            trip.frame("36_kingfisher",632,20,-277,634,13,-244,11,66);
            trip.frame("37_mezzanine",634,11.37,-236,634,10.7,-245,10,74);
            trip.frame("38_scales",634,2.62,-254,634,3.45,-236,10,74);
            trip.kingfisher();
            trip.frame("17_locks",697,45,-301,624,3,-265,13,78);
            trip.frame("18_green",770,44,-374,824,4,-421,12,74);
            trip.frame("19_ward",-595,49,-357,-541,2,-391,13,75);
            trip.walk("20_town",-550,-384,-502,5.24,-380);
            trip.walk("21_wall",-550,-384,-612,6,-398);
            trip.frame("22_chapel",-417,43,-549,-399,3,-518,12,78);
            trip.walk("23_square",-408,-528,-388,4.24,-552);
            trip.frame("24_common",-278,41,-328,-268,3,-392,12,76);
            trip.walk("25_shop",-262,-384,-242,4.2,-375);
            trip.frame("26_ring",-604,31,8,-612,1,-3,10,72);
            trip.frame("27_south",-115,45,756,-109,3,721,12,78);
            trip.walk("28_front",-118,720,-122,3.21,672);
            trip.walk("29_south",-118,864,-122,4,901);
            var q=Ward.ROOT.at(0,16);
            trip.walk("30_hazel",q.getX(),q.getZ()-13,q.getX(),6,q.getZ()+2);
            trip.roster(Ward.ROOT.stop(),q.getX(),q.getZ());
            trip.walk("31_inside",q.getX(),q.getZ()+1,q.getX()+5,3,q.getZ()+7);
            world.getServer().runCommand("time set 20500");
            client.waitTicks(126);
            trip.sleep();
            trip.walk("32_night",q.getX(),q.getZ()+3,q.getX()+6,1.9,q.getZ()+7);
            trip.walk("33_dark",-214,-37,-194,8,-41);
            trip.walk("34_needle",188,-37,212,7,-42);
            trip.walk("35_home",194,-6,199,5.29,-18);
        });
    }

    private record Street(ClientGameTestContext client,TestSingleplayerContext world,BlockPos base){
        void walk(String name,int x,int z,double tx,double ty,double tz){frame(name,x+.5,1,z+.5,tx+.5,ty,tz+.5,11,71);}
        void frame(String name,double x,double y,double z,double tx,double ty,double tz,int distance,int fov){
            OathholdMegacityTest.lookAt(client,world,base.getX()+x,base.getY()+y,base.getZ()+z,
                base.getX()+tx,base.getY()+ty,base.getZ()+tz,distance,fov);
            if(name.startsWith("01_"))client.waitTicks(67);
            OathholdMegacityTest.shot(client,"postroad_"+name);
            System.out.println("POST ROAD "+name+" at "+x+","+y+","+z);
        }
        void roster(int address,int x,int z){
            world.getServer().runOnServer(s->{
                var level=s.overworld();
                var found=new HashSet<WardFolk>();
                for(var citizen:level.getEntitiesOfClass(OathholdCitizen.class,
                        new AABB(base.offset(x,1,z)).inflate(25,5,25))){
                    var f=citizen.ward();
                    if(f==null || f.place()!=address)continue;
                    if(!found.add(f))throw new AssertionError("duplicate "+f.name());
                    var p=f.post();
                    if(!citizen.workplace().equals(base.offset(p.lx(),p.ly(),p.lz())))throw new AssertionError("post "+f.name());
                }
                for(var f:WardFolk.ALL)if(f.place()==address && !found.contains(f))throw new AssertionError("missing "+f.name());
                if(address==Ward.LOOM && !CampfireBlock.isLitCampfire(level.getBlockState(base.offset(199,1,-14))))
                    throw new AssertionError("missing hearth");
                if(address>1 && !(level.getBlockEntity(base.offset(Ward.numbered(address).at(2,15))) instanceof LecternBlockEntity))
                    throw new AssertionError("no visitor book");
                System.out.println("POST ROAD found "+found.size()+" at "+Ward.printedName(address));
            });
        }
        void kingfisher(){
            world.getServer().runOnServer(s->{
                var level=s.overworld();
                int x=base.getX(),z=base.getZ();
                var walk=new CityFootpath(level,base.getY(),x+614,z-260,x+663,z-211)
                    .from(x+616,0,z-255);
                int hall=walk.steps(x+658,0,z-254);
                int loft=walk.steps(x+634,9,z-239);
                int quay=walk.steps(x+644,1,z-214);
                var seats=new HashSet<Integer>();
                for(var c:level.getEntitiesOfClass(OathholdCitizen.class,
                        new AABB(base.offset(634,4,-242)).inflate(18,12,22))){
                    var f=c.gateCrew();
                    if(f==null)continue;
                    var p=f.post();
                    walk.steps(x+p.lx(),p.ly()-1,z+p.lz());
                    if(!seats.add(f.id()) || !c.workplace().equals(base.offset(p.lx(),p.ly(),p.lz())))
                        throw new AssertionError("gate "+f);
                }
                if(seats.size()!=12)throw new AssertionError("crew "+seats);
                System.out.println("POST ROAD Kingfisher "+seats.size()+" hall "+hall+" loft "+loft+" quay "+quay);
            });
        }
        void sleep(){
            world.getServer().runOnServer(s->{
                var level=s.overworld();
                for(int i=0;i<4;i++){
                    var bed=base.offset(Ward.ROOT.at(Ward.bed(i),8));
                    var state=level.getBlockState(bed);
                    if(!(state.getBlock() instanceof BedBlock) || !state.getValue(BedBlock.OCCUPIED))
                        throw new AssertionError("empty bed "+bed+" "+state);
                }
            });
        }
    }
}
