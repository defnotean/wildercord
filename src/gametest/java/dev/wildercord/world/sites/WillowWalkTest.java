package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

/** The four trades require actual plate, feedstock and Survival
 * inventory. Also inspect the blade received by the rendering client. */
public final class WillowWalkTest extends FleetWalk {
    private ServerPlayer player(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    static void build(OathholdCanvas c){
        for(int x=c.clipMinLx();x<=c.clipMaxLx();x++)for(int z=c.clipMinLz();z<=c.clipMaxLz();z++){
            if(OathholdOrigin.classify(x,z)==OathholdOrigin.Zone.INNER_MOAT){
                c.fill(x,-7,z,x,-1,z,OathholdCanvas.WATER);
                c.set(x,0,z,OathholdCanvas.AIR);
            }
        }
        OathholdFortifications.build(c);
        OathholdInnerCore.build(c);
        OathholdGreatHall.build(c);
        OathholdAcropolisHalls.build(c);
        OathholdOuterWards.build(c);
        OathholdPopulation.build(c);
    }

    private void village(){
        place("osier",-24,192,191,332,WillowWalkTest::build);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var path=new CityFootpath(level,169,44,242,191,288).from(72,0,260);
            for(int x=49;x<190;x++){
                for(int z=257;z<=259;z++)path.steps(x,0,z);
                for(int z=237;z<=241;z++){
                    for(int y=-2;y<0;y++)check(at(x,y,z).is(WATER),"dry moat "+x+","+z);
                    for(int y=0;y<3;y++)check(at(x,y,z).isAir(),"blocked moat "+x+","+z);
                }
            }
            int n=0;
            for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
                if(p.lx()<=48 || p.lx()>=190 || p.lz()<244 || p.lz()>=286)continue;
                path.steps(p.lx(),p.ly()-1,p.lz());
                n++;
            }
            check(n==18,"neighbors "+n);
            for(int i=1;i<=6;i++)path.steps(57,i,269+i);
            for(int x:new int[]{63,65,85,87}){
                int y=x<=65?7:1,z=x<=65?274:272;
                check(at(x,y,z).getBlock() instanceof BedBlock && at(x,y,z+1).getBlock() instanceof BedBlock,"bunks "+x);
                path.steps(x,y-1,z-1);
            }
            for(int head:new int[]{72,168}){
                book(head+3,1,252,2);
                path.near(head+3,0,252);
                path.steps(head+3,0,245);
                var boats=level.getEntitiesOfClass(Boat.class,new AABB(pos(head+4,-2,243),pos(head+8,3,247)));
                check(boats.size()==1 && boats.getFirst().hasCustomName(),"launch at "+head+" "+boats);
                System.out.println("WILLOW boat "+boats.getFirst().getName().getString());
            }
        });
        view("bank",44,8,239,116,8,253);
        loaded(75,1,252);
        view("water",74,2,238,107,5,253);
        view("willow",35,4,239,65,8,258);
        view("fish",75,3,241,70,3,246);
        view("berth",81,3,241,75,2,249);
        view("tow",54,4,258,125,4,258);
        view("market",83,3,259,83,3,253);
        view("lane",73,3,256,71,8,275);
        view("bake",61,4,260,62,5,271);
        view("table",61,3,268,62,3,274);
        view("loft",58,9,275,64,8,273);
        view("path",168,4,258,101,5,259);
        view("back",175,4,283,65,5,283);
        view("roofs",154,32,233,96,2,262);
        view("bridge",65,4,239,0,14,230);
        time(17700);
        view("night",128,3,239,52,8,258);
        time(2200);
    }

    private Direction dir;
    private int id;
    private int x(int u,int v){return (268-v)*dir.getStepX()+(264-u)*dir.getStepZ();}
    private int z(int u,int v){return (268-v)*dir.getStepZ()-(264-u)*dir.getStepX();}

    private void use(Item input,int count,Item output,int earned){
        var user=player();
        var plate=BlockPos.containing(pos(x(4,5),2,z(4,5)));
        check(level.getBlockState(plate).is(HEAVY_WEIGHTED_PRESSURE_PLATE),"missing feed plate");
        var click=new BlockHitResult(Vec3.atCenterOf(plate),Direction.UP,plate,false);
        var callback=UseBlockCallback.EVENT.invoker();
        var hand=InteractionHand.MAIN_HAND;
        int shortByOne=count-1;
        var wrong=shortByOne==0?new ItemStack(Items.STICK):new ItemStack(input,shortByOne);
        user.setItemInHand(hand,wrong);
        int before=user.getInventory().countItem(output),held=wrong.getCount();
        check(callback.interact(user,level,hand,click)==InteractionResult.SUCCESS,"plate failed");
        check(user.getInventory().countItem(output)==before && user.getMainHandItem().getCount()==held,"short order");
        user.setItemInHand(hand,new ItemStack(input,count+1));
        check(callback.interact(user,level,hand,click)==InteractionResult.SUCCESS,"batch");
        check(user.getInventory().countItem(output)==before+earned,"yield "+dir);
        check(user.getMainHandItem().is(input) && user.getMainHandItem().getCount()==1,"cost "+dir);
        System.out.println("WILLOW "+dir+" "+count+" "+input+" paid "+earned+" "+output);
    }

    private org.joml.Vector3f paddle(){
        return client.computeOnClient(mc->{
            var e=mc.level.getEntity(id);
            check(e instanceof BlockDisplay,"lost paddle "+id);
            var state=((BlockDisplay)e).renderState();
            check(state!=null,"wheel has no render state");
            return new org.joml.Vector3f(state.transformation().get(1).translation());
        });
    }

    private void scene(String title,int u,int y,int v,int a,int b,int c){
        view(title,x(u,v),y,z(u,v),x(a,c),b,z(a,c));
    }

    private void mill(Direction side,int index,Item input,int count,Item output,int earned){
        dir=side;
        int x=x(0,0),z=z(0,0);
        place("mill"+index,x-73,z-73,x+73,z+73,WillowWalkTest::build);
        server(()->{
            var path=new CityFootpath(level,169,x-36,z-36,x+36,z+36).from(x(-1,-15),0,z(-1,-15));
            book(x(2,6),1,z(2,6),2);
            path.near(x(2,6),0,z(2,6));
            path.near(x(4,5),0,z(4,5));
            path.steps(x(-5,0),6,z(-5,0));
            for(int u=-21;u<=22;u++)path.steps(x(u,10),Math.max(0,Math.min(3,Math.min(u-3,19-u))),z(u,10));
            var user=player();
            user.setGameMode(GameType.SURVIVAL);
            user.teleportTo(level,x(4,6)+.5,170,z(4,6)+.5,Set.of(),side.toYRot(),30,false);
        });
        client.waitTicks(26);
        server(()->{
            use(input,count,output,earned);
            player().setGameMode(GameType.SPECTATOR);
        });
        scene("approach",20,11,21,1,9,-2);
        loaded(x(2,6),1,z(2,6));
        // Wait until the new village is actually tracked after the long
        // teleport. The chunk can contain blocks before its entities enter
        // the server's spatial query and the client receives their IDs.
        scene("turn",22,11,8,9,6,-2);
        server(()->{
            var hub=pos(x(11,-1),5,z(11,-1));
            var wheel=level.getEntitiesOfClass(BlockDisplay.class,new AABB(hub,hub).inflate(1.5));
            check(wheel.size()==44,"wheel "+index+" has "+wheel.size());
            id=wheel.stream().filter(e->e.entityTags().contains("wildercord.race."+index+".32")).findFirst().orElseThrow().getId();
        });
        var before=paddle();
        client.waitTicks(21);
        var moved=paddle().distance(before);
        check(moved>.5,"wheel stationary "+moved);
        scene("feed",2,3,8,4,2,5);
        if(index==0){
            scene("race",11,4,7,11,6,-2);
            scene("low",17,3,5,11,5,-2);
            scene("tower",-10,5,13,-15,12,-3);
            scene("bank",6,6,19,10,5,-4);
            scene("bend",27,31,26,7,3,1);
            scene("roof",18,44,9,-21,13,0);
            time(17100);
            scene("dusk",25,9,22,6,8,-5);
            time(2000);
        }
    }

    @Override protected void record(){
        village();
        mill(Direction.SOUTH,0,Items.WHEAT,2,Items.BREAD,1);
        mill(Direction.WEST,1,Items.OAK_LOG,1,Items.OAK_PLANKS,6);
        mill(Direction.NORTH,2,Items.SUGAR_CANE,2,Items.PAPER,4);
        mill(Direction.EAST,3,Items.STRING,3,WOOL.white().asItem(),1);
    }
}
