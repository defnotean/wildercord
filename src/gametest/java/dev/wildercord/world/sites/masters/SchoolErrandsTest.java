package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectErrand;
import dev.wildercord.aura.world.SectGather;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectPantry;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.aura.world.SectErrand.*;
import static dev.wildercord.aura.world.SectDuty.*;

/** Follow four real residents in one generated academy. A visitor's
 * ordinary rabbit is left free in the same glade as the school's game. */
public final class SchoolErrandsTest extends BuildingGallery {
    private final EnumMap<SectErrand,SectMember> crew=new EnumMap<>(SectErrand.class);
    private final EnumSet<SectDuty> seen=EnumSet.noneOf(SectDuty.class);
    private List<SectMember> members;
    private long address;
    private Mob pet,tame;

    @Override protected int distance(){return 16;}
    @Override protected int fieldOfView(){return 48;}
    @Override protected int delay(boolean initial){return initial?62:8;}

    @Override protected void verify(){
        for(var facing:Direction.Plane.HORIZONTAL){
            var start=new SchoolCourtPiece(new BlockPos(8,112,8),facing,"gale",-18);
            var campus=SchoolCourtPiece.campus(start,-7);
            check(campus.hasGrounds(),"district");
            for(int dx:new int[]{-115,115})for(int dz:new int[]{-31,31}){
                var corner=campus.localPosition(dx,0,dz);
                check(campus.getBoundingBox().isInside(corner),"box "+facing);
                check(Math.abs(corner.getX()>>4)<=8 && Math.abs(corner.getZ()>>4)<=8,"range "+corner);
            }
        }
        var district=new AABB(pos(-115,-3,-32),pos(115,18,32));
        members=level.getEntitiesOfClass(SectMember.class,district);
        check(members.size()==21,"empty campus");
        address=members.getFirst().address();
        var herd=level.getEntitiesOfClass(Mob.class,district,m->SectGather.eligible(m,address,false));
        check(herd.size()==3,"herd "+herd.size());
        pet=EntityTypes.RABBIT.create(level,EntitySpawnReason.COMMAND);
        pet.snapTo(pos(-95,1,0));
        check(level.addFreshEntity(pet),"pet");
        tame=herd.getFirst();
        tame.setCustomName(Component.literal("Apricot"));
        check(!SectGather.eligible(tame,address,false),"named subject");
        check(!SectGather.eligible(pet,address,false),"unrelated subject");
        check(!SectGather.eligible(herd.getLast(),address+1,false),"another school");
        check(at(96,0,-3).is(Blocks.WATER),"dry spring");
        crew(0);
    }

    private void crew(long day){
        crew.clear();
        for(var m:members){
            var role=SectErrand.duty(m.person(),day,m.campus());
            if(role==NONE)continue;
            check(crew.put(role,m)==null,"duplicate "+role);
            System.out.println("ROTATION "+day+" "+role+" "+m.person());
        }
        check(crew.size()==4,"no crew");
    }

    private void report(){
        var angler=crew.get(FISHING);
        var fish=level.getEntitiesOfClass(Mob.class,new AABB(pos(23,-3,-31),pos(34,3,-22)),
            m->SectGather.eligible(m,address,true));
        System.out.println("POND "+fish.stream().map(f->f.position()+" d2="+f.distanceToSqr(angler)).toList());
        for(var m:crew.values()){
            var g=m.gathering();
            System.out.println("FIELD "+m.person()+" "+g.errand()+" "+m.duty()+" "+m.blockPosition()+" -> "+m.destination()
                +" "+m.plan().duty()+" carrying "+g.carrying()+" delivered "+g.deliveries()+" caught "+g.catches());
        }
    }

    @Override protected void record(){
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->{
            var list=level.getServer().getPlayerList();
            list.setViewDistance(distance());
            list.setSimulationDistance(distance());
        });
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"verdant",-12);
        mount("errands",SchoolCourtPiece.campus(upper,-6),-6);
        view("woods",-78,14,-17,-99,4,4);
        view("mill",117,11,-13,96,4,11);
        view("spring",93,4,4,96,1,-4);
        view("fields",84,5,-3,98,1,-18);
        view("overview",0,36,-74,0,13,0);
        time(5410);
        var done=new boolean[1];
        for(int t=0;t<2160 && !done[0];t+=8){
            client.waitTicks(8);
            var shots=EnumSet.noneOf(SectDuty.class);
            int tick=t;
            server(()->{
                for(var m:crew.values())if(seen.add(m.duty()))shots.add(m.duty());
                done[0]=crew.values().stream().allMatch(m->m.gathering().deliveries()==1);
                if(tick%320==0)report();
            });
            if(shots.contains(FISH))view("fishing",31.48,2.39,-27.43,29,1.92,-24.4);
            if(shots.contains(DRAW_WATER))view("draw",98.55,3.71,-.78,96,1.64,-2.55);
            if(shots.contains(GARDEN))view("cut",89.86,2.67,-8.56,92.31,1.91,-5.15);
            if(shots.contains(TAKE) || shots.contains(STALK))follow(crew.get(GAME),"track");
            if(shots.contains(CREEL)){
                var m=client.computeOnClient(mc->(SectMember)mc.level.getEntity(crew.get(FISHING).getId()));
                if(m!=null)follow(crew.get(FISHING),"basket");
            }
            if(shots.contains(HAUL))follow(crew.get(GAME),"hare");
            if(shots.contains(WATER))follow(crew.get(WATERCOURSE),"carry");
        }
        server(()->{
            report();
            var stock=SectPantry.of(level).at(address);
            System.out.println("LARDER "+stock+" seen "+seen);
            check(pet.isAlive() && tame.isAlive(),"the household attacked a pet");
            check(done[0] && stock.fish()==1 && stock.game()==1 && stock.wheat()==9 && stock.water()==5,
                "deliveries "+stock);
            check(stock.recipe()==SectPantry.Dish.DUMPLINGS,"missing meal");
            check(crew.get(FISHING).gathering().catches()==1 && crew.get(GAME).gathering().catches()==1,"no catch");
            check(((CropBlock)Blocks.WHEAT).getAge(at(92,1,-6))<7,"no replant");
            for(var d:List.of(FISH,GARDEN,DRAW_WATER,TAKE,WATER,PROVISIONS,HAUL,CREEL))check(seen.contains(d),"missed "+d);
        });
        time(9320);
        view("home",57,2.72,-13,67,2.39,-12);
        boolean[] cooked={false};
        for(int i=0;i<1200 && !cooked[0];i+=19){
            client.waitTicks(19);
            server(()->cooked[0]=SectPantry.of(level).at(address).dish()==SectPantry.Dish.DUMPLINGS);
        }
        check(cooked[0],"no supper from field produce");
        var first=crew.get(GAME);
        time(24000+5480);
        client.waitTicks(50);
        server(()->{
            crew(1);
            check(first!=crew.get(GAME),"same hunter");
            for(var entry:crew.entrySet()){
                check(entry.getValue().gathering().errand()==entry.getKey(),"wrong rota "+entry.getKey());
                check(entry.getValue().gathering().active(level.getOverworldClockTime()),"inactive");
            }
        });
    }

    private void follow(SectMember m,String label){
        double[] xz=new double[2];
        server(()->{
            var delta=m.position().subtract(pos(0,0,0));
            xz[0]=delta.dot(pos(1,0,0).subtract(pos(0,0,0)));
            xz[1]=delta.dot(pos(0,0,1).subtract(pos(0,0,0)));
        });
        double x=xz[0],z=xz[1];
        double lead=label.equals("carry")?-1.6:label.equals("track")?0:1.5;
        view(label,x+lead+2,2.7,z+3.66,x+lead,1.94,z);
    }
}
