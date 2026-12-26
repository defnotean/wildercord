package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectPantry;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.aura.world.SectDuty.*;

/** The cook walks five dozen blocks before withdrawing supplies. The
 * pupils have to come to the table to eat. No hand-set jobs or poses. */
public final class SchoolMealsTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> roll=new EnumMap<>(SectCast.class);
    private long house;
    private SectPantry.Stock saved;

    @Override protected int distance(){return 14;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean initial){return initial?55:11;}
    @Override protected void verify(){
        for(var m:level.getEntitiesOfClass(SectMember.class,new AABB(pos(-80,-2,-32),pos(80,14,32)))){
            roll.put(m.person(),m);
            house=m.address();
        }
        check(roll.size()==21,"residents");
    }

    private SectPantry.Stock stock(){return SectPantry.of(level).at(house);}
    private SectMember cook(){return roll.get(SectCast.HERBALIST);}
    private int fed(){return (int)roll.values().stream().filter(m->m.life().meals()>0).count();}

    @Override protected void record(){
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->level.getServer().getPlayerList().setViewDistance(distance()));
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"tide",-12);
        mount("kitchen",SchoolCourtPiece.campus(upper,-6),-6);
        view("from_yard",39,4,-9,62,2,-12);
        time(905);
        view("larder",67.57,2.73,-17.36,66.49,2.01,-20.74);
        until(1100,()->cook().duty()==DELIVER,"did not reach larder");
        view("select",67.49,2.67,-17.96,66.26,2.06,-20);
        until(225,()->cook().duty()==PREPARE,"did not chop");
        server(()->check(stock().pots()==0 && stock().wheat()==4,"ingredient debit "+stock()));
        view("board",67.44,2.68,-13.51,66.99,1.96,-15.86);
        view("cut",65.23,3.37,-16.87,66.74,1.91,-15.96);
        until(216,()->cook().duty()==COOK,"no boiling pot");
        view("stove",67.14,3.39,-8.67,68.38,2.16,-12);
        view("boil",68.33,2.67,-14.56,68.26,2.01,-12);
        until(238,()->cook().duty()==SERVE,"cook did not serve");
        view("serve",67.07,2.56,-6.21,66.92,2,-9.28);
        until(134,()->stock().pots()==1,"pot missing");
        server(()->{
            check(stock().portions()==38 && stock().dish()==SectPantry.Dish.BROTH,"menu "+stock());
            check(fed()==0,"eating remotely");
        });
        time(12480);
        view("arrival",42,3,-8,53,2,-12);
        until(1160,()->fed()>=10,"empty tables");
        view("supper",51.36,3.1,-11.35,62,2,-11.91);
        view("table",57.65,2.61,-6.69,55.3,2.06,-6);
        client.waitTicks(160);
        server(()->{
            check(stock().eaten()==fed(),"a pupil took seconds "+stock());
            check(stock().portions()+fed()==38,"accounting "+stock());
            for(var m:roll.values())if(m.life().meals()>0){
                check(m.food()>=17 && m.lastDish()==SectPantry.Dish.BROTH,"hungry guest "+m.person());
                check(m.positionFor(m.plan()).closerToCenterThan(m.position(),1.51),"missing from table");
            }
            System.out.println("SCHOOL MEAL "+stock());
            saved=stock();
        });
    }

    private void until(int limit,BooleanSupplier goal,String error){
        boolean[] done={false};
        for(int i=0;i<limit && !done[0];i+=6){
            client.waitTicks(6);
            server(()->done[0]=goal.getAsBoolean());
        }
        if(!done[0])server(()->{
            for(var m:roll.values())if(m.duty()!=m.plan().duty())
                System.out.println("TRANSIT "+m.person()+" "+m.position()+" -> "+m.destination()+" "+m.plan().duty());
            check(false,error+" "+cook().duty()+" "+cook().position()+" "+cook().plan()+" "+stock());
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var game=save.open()){
            client.waitTicks(31);
            game.getServer().runOnServer(s->{
                var kitchen=SectPantry.of(s.overworld()).at(house);
                check(kitchen.eaten()>=saved.eaten() && kitchen.pots()==1 && kitchen.portions()+kitchen.eaten()==38,
                    "meal did not survive closing the world "+kitchen);
                System.out.println("REOPENED REFECTORY "+kitchen);
            });
        }
    }
}
