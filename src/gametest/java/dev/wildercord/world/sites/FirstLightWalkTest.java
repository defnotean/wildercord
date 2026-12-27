package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

public final class FirstLightWalkTest extends ANewDay {
    @Override protected int distance(){return 10;}
    private final Set<UUID> chairs=new HashSet<>();
    private int dancing,returning;
    private double travelled;
    private Vec3 last;

    private void paving(){
        var roads=new CityFootpath(level,169,-73,534,73,715).from(0,0,713);
        roads.steps(0,0,563);
        for(int z=663;z<=698;z++)for(int x=-3;x<=3;x++)roads.steps(x,0,z);
        for(int z=675;z<=677;z++)for(int x=-40;x<=40;x++)roads.steps(x,0,z);
        int total=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx())>40 || p.lz()<663 || p.lz()>698)continue;
            roads.steps(p.lx(),p.ly()-1,p.lz());
            total++;
        }
        check(total==33,"table and the two passing neighbours "+total);
        for(int s:new int[]{-1,1}){
            for(int j=1;j<=6;j++)roads.steps((22-j)*s,j,668);
            roads.steps(0,7,669);
            book(s*12,7,667,3);
            roads.near(s*12,6,667);
            book(s*31,1,670,2);
            roads.near(s*31,0,670);
            for(int j=0;j<4;j++){
                check(at(s*9,2,682+4*j).is(SPRUCE_SLAB),"chair");
                check(at(s*10,2,682+4*j).is(WOOL.red()),"cloth");
            }
        }
        System.out.println("MAYING square open, 33 posts, 2 streets, 4 books, clock "+roads.steps(0,0,563));
    }

    private java.util.List<OathholdCitizen> company(){
        return level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-15,0,678),pos(15,6,698)));
    }

    private void watch(boolean resumed){
        int pair=0;
        for(var c:company()){
            var w=c.workplace();
            if(w.getZ()>=682 && w.getZ()<=694 && Math.abs(w.getX())==8){
                var act=LaneTrip.act(c.walkAbout());
                if((act==LaneTrip.Act.SIP || act==LaneTrip.Act.BREAK)
                        && level.getBlockState(c.blockPosition()).is(SPRUCE_SLAB))chairs.add(c.getUUID());
            }
            if(c.dance()!=0){
                check(c.portrait()==(c.dance()<0?DawnWitness.PIP:DawnWitness.FER),"dancing in costume");
                pair++;
                if(c.dance()<0){
                    if(last!=null)travelled+=last.distanceTo(c.position());
                    last=c.position();
                }
            }
        }
        if(pair==2){
            if(resumed)returning++;
            else dancing++;
        }
    }

    private void sample(int ticks,boolean after){
        for(int j=0;j<ticks;j+=6){
            server(()->watch(after));
            client.waitTicks(6);
        }
    }

    @Override protected void record(){
        exchange();
        time(1681);
        view("arrival",0,3.116,698,0,10,667);
        server(this::paving);
        view("road",1,2.55,676,1,3.2,645);
        view("hearing",-27.156,3.722,675.492,-4,8.661,669);
        view("oven",32,2.761,673,33,2.325,667);
        view("cloth",-35,2.691,672,-34,2.457,667);
        view("orchard",17,4.093,682,29,3.744,687);
        view("setting",7.219,4.948,684.284,10,3.197,685.172);
        view("fruit",-7.643,4.538,685,-10,3.246,685.597);
        view("garland",4,6.141,677,2,9.649,667);
        view("sun",0,10.276,681,0,12.864,665);
        view("banner",10.25,8.291,670,12,9.488,666);
        view("table",0,10.28,670,0,2,689);
        view("pass",0,4,659,0,3.981,684);
        view("gather",48,28,696,2,5.214,677);
        view("sunset",-27,23,710,0,22,591);
        view("near",0,10.14,675,0,8.915,670);
        witness("Nessa Plover","nessa",0);
        time(12473);
        view("cornice",2.78,4.14,693,6.81,5,685);
        view("dance",0,3.175,690,0,1.911,685);
        sample(129,false);
        meet("Pip Venn","pip");
        client.waitTicks(11);
        server(()->check(company().stream().noneMatch(c->c.dance()!=0),"pause for a story"));
        pick(1);
        picture("pip_story");
        leave();
        time(14962);
        view("back",0,2.85,691,0,2.11,685);
        sample(159,true);
        view("double",1,2.351,689,0,1.981,685);
        witness("Fer Latch","fer",0);
        view("supper",6.91,4.634,681.38,10,3.227,683.68);
        view("pudding",8.259,4.369,692.936,10,3.18,692);
        view("crowd",-4.179,3.591,695,0,4.3,680);
        view("lantern",0,3.434,698,0,9.792,667);
        view("night",0,2.536,694,0,7.528,669);
        view("shoes",0,1.889,688,0,1.687,685);
        view("top",32.873,26.118,698,3,5,678);
        sample(63,true);
        server(()->{
            System.out.println("MAYING seated "+chairs.size()+" paired "+dancing+" returned "+returning+" walked "+travelled);
            check(chairs.size()>=6,"seats "+chairs.size());
            check(dancing>12 && returning>12 && travelled>7,"both resume the dance");
            check(recordOfDay()==0,"hearing requires proof");
        });
    }
}
