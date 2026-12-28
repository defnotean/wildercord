package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** Continuous cart way, occupied mews, infirmary and archive stairs.
 * Use the neighboring town blocks, the wall and a real corner beacon. */
public final class PerimeterWalkTest extends FleetWalk {
    private CityFootpath feet;
    private void build(OathholdCanvas c){
        for(int x=c.clipMinLx();x<=c.clipMaxLx();x++)for(int z=c.clipMinLz();z<=c.clipMaxLz();z++){
            if(OathholdOrigin.classify(x,z)==OathholdOrigin.Zone.OUTER_MOAT){
                c.fill(x,-7,z,x,-1,z,OathholdCanvas.WATER);
                c.set(x,0,z,OathholdCanvas.AIR);
            }
        }
        OathholdFortifications.build(c);
        OathholdOuterWards.build(c);
        OathholdPopulation.build(c);
    }

    private void road(String name,int a,int b){
        place(name,a,886,b,990,this::build);
        server(()->{
            feet=new CityFootpath(level,169,a,910,b,965).from(a+1,0,936);
            for(int x=a+1;x<b;x++)for(int j=934;j<=938;j++)feet.steps(x,0,j);
            int staff=0;
            for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
                if(p.lx()<a+1 || p.lx()>=b || p.lz()<916 || p.lz()>960)continue;
                feet.steps(p.lx(),p.ly()-1,p.lz());
                staff++;
            }
            check(staff>=8,"staff "+staff);
            System.out.println("RING STREET "+name+" reached "+staff);
        });
    }

    private void arch(int yard,String mark){
        int x=yard+21;
        server(()->{
            for(int n:new int[]{-3,3})check(at(x,0,935+n).is(OCHRE_FROGLIGHT),mark+" track lamps");
            for(int u=-3;u<=3;u++){
                for(int z=932;z<=938;z++)for(int y=1;y<=5;y++)
                    check(at(x+u,y,z).isAir(),mark+" headroom "+u+" "+y+" "+z);
            }
            feet.steps(x,0,935);
            feet.steps(x-1,0,920);
            feet.steps(x+2,0,926);
            feet.steps(x-1,0,925);
            for(int dz=920;dz<=935;dz++)feet.steps(x+2,0,dz);
            check(at(x,2,922).is(LANTERN),mark+" counter");
        });
        // The lane above the quartz stripe is deliberately clear.
        loaded(x,0,935);
        view(mark,x-16.46,3.07,935.69,x,9.68,935.21);
        view(mark+"_stall",x-2.13,3.28,915.14,x,3.65,923.39);
    }

    private void mews(){
        road("mews",-192,-48);
        server(()->{
            var horses=level.getEntitiesOfClass(Horse.class,new AABB(pos(-186,0,942),pos(-150,7,954)));
            check(horses.size()==2 && horses.stream().allMatch(h->h.hasCustomName() && h.isPersistenceRequired()),"relay horses "+horses);
            check(!horses.get(0).getName().equals(horses.get(1).getName()),"names");
            for(int t:new int[]{-1,1}){
                for(int u=9;u<=10;u++){
                    check(at(-168+t*u,1,945).is(SPRUCE_FENCE_GATE),"two gates at "+t);
                    feet.steps(-168+t*u,0,944);
                }
            }
            for(int i=1;i<=20;i++)feet.steps(-120+14-i,i,950);
            feet.steps(-132,10,949);
            feet.steps(-133,20,960);
            feet.steps(-168,13,946);
            feet.steps(-72,13,946);
            System.out.println("REMOUNTS "+horses.stream().map(h->h.getName().getString()).toList());
        });
        arch(-168,"shoe");
        arch(-120,"bell");
        arch(-72,"sword");
        view("below",-144,2.64,934,-79,6.17,937);
        view("lane",-182,4,936,-81,9,939);
        loaded(-168,1,945);
        view("yards",-172,11,925,-123,9,949);
        view("coach",-139,4,937,-176,4,925);
        view("hay",-158,4,932,-171,5,950);
        view("stall",-178,3,942,-178,3,949);
        view("groom",-170,4,943,-167,3,949);
        view("stairs",-112,6,928,-124,11,950);
        view("step",-104,3,950,-122,16,950);
        view("archive",-131,12,945,-133,11,953);
        view("walk",-134,22,942,-154,9,926);
        view("forge",-77,6,931,-74,5,949);
        view("anvil",-82,3,942,-81,4,951);
        view("dummy",-73,3,934,-62,5,923);
        time(17500);
        view("night",-66,5,936,-171,9,939);
        time(2200);
    }

    @Override protected void record(){
        mews();
        road("medicine",-395,-201);
        server(()->{
            for(int i:new int[]{-7,-4,4,7}){
                check(at(-264+i,1,951).getBlock() instanceof BedBlock,"beds");
                check(at(-264+i,1,952).getBlock() instanceof BedBlock,"pillows");
                feet.steps(-264+i,0,950);
            }
        });
        view("turn",-280,7,936,-212,5,942);
        view("ward",-280,5,933,-261,6,952);
        view("beds",-266,3,946,-257,3,952);
        view("stair",-354,12,925,-365,8,946);
        view("range",-216,3,938,-216,4,952);
        arch(-264,"cup");
        view("bow",-228,3.7,935,-195,9,935);
        view("high",-257,38,958,-263,6,921);
        road("bread",-576,-384);
        view("lane",-522,6,935,-448,4,941);
        arch(-504,"apple");
        arch(-456,"draw");
        arch(-408,"potter");
        view("green",-512,4,935,-502,5,949);
        view("pot",-418,3,949,-406,4,953);
        time(17712);
        view("owl",-503,2.69,934,-458,6,935);
        view("orchard_night",-472,4.36,921,-488,6,930);
        time(4257);
        place("wallgarden",877,871,994,990,this::build);
        server(()->{
            book(936,1,927,2);
            var walk=new CityFootpath(level,169,904,906,970,970).from(936,0,924);
            walk.near(936,0,927);
            walk.steps(930,0,936);
            walk.steps(934,0,926);
            walk.steps(950,0,954);
            walk.steps(960,20,958);
        });
        view("rose",936,4,914,936,9,942);
        view("shrines",939,30,913,931,3,936);
        view("spire",922,15,922,960,38,960);
    }
}
