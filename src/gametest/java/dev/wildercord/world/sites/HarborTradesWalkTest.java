package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.BlockHitResult;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

import dev.wildercord.world.sites.oathhold.OathholdLaw;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;

/** Lofts and bathhouse. Test the soak with an actual Survival player. */
public final class HarborTradesWalkTest extends FleetWalk {
    private ServerPlayer player(){
        return level.getServer().getPlayerList().getPlayers().getFirst();
    }

    private void workers(CityFootpath path,boolean bath){
        int count=0,far=0;
        int a=bath?491:786,b=bath?575:918,t=bath?-286:223,u=bath?-222:287;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(p.lx()<a || p.lx()>b || p.lz()<t || p.lz()>u)continue;
            far=Math.max(far,path.steps(p.lx(),p.ly()-1,p.lz()));
            count++;
        }
        check(count==(bath?25:38),"posts "+count);
        int staff=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(a-3,0,t-2),pos(b+3,20,u+2))).size();
        check(staff>=count,"workers "+staff);
        System.out.println("SHORE "+(bath?"baths":"loft")+" crew "+count+" far "+far);
    }

    private void loft(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var path=new CityFootpath(level,169,787,210,917,287).from(852,1,215);
        for(var b:new int[][]{{852,0,234},{894,11,255},{811,0,269}}){
            path.near(b[0],b[1],b[2]);
            book(b[0],b[1]+1,b[2],2);
        }
        for(int s:new int[]{-1,1})for(int y=1;y<=11;y++)for(int d=3;d<=7;d++)
            path.steps(852+s*(42-d),y,232+y);
        path.steps(852,11,275);
        workers(path,false);
        sewing(path);
    }

    private void sewing(CityFootpath route){
        var free=new java.util.HashSet<BlockPos>();
        for(int y:new int[]{1,12})for(int x=786;x<=918;x++)for(int z=220;z<=289;z++){
            var b=at(x,y,z);
            if(!b.is(OAK_STAIRS))continue;
            var front=b.getValue(StairBlock.FACING).getOpposite();
            var foot=new BlockPos(x,y,z).relative(front);
            route.steps(foot.getX(),y-1,foot.getZ());
            check(free.add(foot),"overlapping workers "+foot);
            check(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),"low cloth "+x+" "+y+" "+z);
        }
        check(free.size()==150,"dismounts "+free.size());
        // One distinct position per actual post. Stay on this floor
        // and in the immediate neighbourhood of the worker.
        var staff=new java.util.HashSet<BlockPos>();
        for(var p:OathholdPopulation.sampleAllPlannedCitizens())if(p.lx()>=786 && p.lx()<=918 && p.lz()>=223 && p.lz()<=287)
            staff.add(new BlockPos(p.lx(),p.ly(),p.lz()));
        for(int[] job:new int[][]{
            {820,1,243,825,249},{820,1,259,813,262},{820,1,268,816,272},
            {801,1,243,797,248},{801,1,259,797,260},{801,1,268,797,272},{810,1,256,812,262},
            {820,12,243,825,249},{820,12,259,813,262},{820,12,268,816,272},
            {801,12,243,807,246},{801,12,259,807,262},{801,12,268,797,272},{810,12,256,812,262},
            {810,1,225,814,227},{844,1,235,843,240},{849,1,256,846,256},{838,1,265,845,262},{842,12,274,843,276},
            {884,1,243,881,248},{884,1,259,889,262},{884,1,268,881,272},
            {903,1,243,897,248},{903,1,259,897,262},{903,1,268,900,272},{894,1,256,896,262},
            {884,12,243,881,248},{884,12,259,881,260},{884,12,268,881,272},
            {903,12,243,897,246},{903,12,259,897,262},{903,12,268,900,272},{894,12,256,896,262},
            {894,1,225,890,227},{860,1,235,861,240},{855,1,256,858,256},{866,1,265,859,262},{862,12,274,861,276}}){
            int x=job[0],y=job[1],z=job[2];
            check(staff.remove(new BlockPos(x,y,z)) && free.remove(new BlockPos(job[3],y,job[4])),"busy loom "+x+" "+z);
            var room=new CityFootpath(level,169,x-11,z-11,x+11,z+11).from(x,y-1,z);
            check(room.steps(job[3],y-1,job[4])<=11,"long way to table "+x+" "+z);
        }
        check(staff.isEmpty(),"unseated posts "+staff);
        for(int x=882;x<=906;x+=4){
            int y=16+Math.abs(x-894)/6;
            var ray=level.clip(new ClipContext(pos(x,2.62,287),pos(x,y+.5,278),ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,player()));
            check(ray.getBlockPos().equals(BlockPos.containing(pos(x,y,278))) && at(x,y,278).is(GOLD_BLOCK),
                "lost thread "+x+" at "+ray.getBlockPos());
        }
        System.out.println("LOFT 150 places, 38 different approaches within 11 steps, seven gold stitches from the yard");
    }

    private void approach(int x,int y,int z,int side,int up,float pitch){
        var spot=pos(x,y,z+side);
        server(()->{
            player().teleportTo(level,spot.x,spot.y,spot.z,java.util.Set.of(),side==1?180:0,pitch,false);
            player().setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            player().resetFallDistance();
        });
        client.waitTicks(12);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(spot)<.08,60);
        var target=BlockPos.containing(pos(x,y+up,z));
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(target),
            "reach "+target+" from "+spot+" hit "+mc.hitResult));
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void close(Class<? extends AbstractContainerMenu> type){
        client.waitFor(mc->mc.gui.screen()!=null && type.isInstance(mc.player.containerMenu),60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
    }

    private void sit(String name,int x,int y,int z,int side){
        approach(x,y,z,side,0,47);
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
        client.runOnClient(mc->{mc.player.setYRot(side==1?10:166);mc.player.setXRot(8);});
        client.waitTicks(11);
        client.takeScreenshot(TestScreenshotOptions.of("build_loft_seated_"+name).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(11);
        server(()->check(!player().isPassenger() && player().onGround() && level.noCollision(player()),"stood beside "+name));
    }

    private void lesson(){
        server(()->{
            player().setGameMode(GameType.SURVIVAL);
            player().getInventory().clearContent();
            player().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BUCKET));
        });
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.BUCKET),60);
        approach(817,1,273,-1,0,47);
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.WATER_BUCKET),60);
        server(()->check(at(817,1,273).is(CAULDRON),"damp the cloth"));
        approach(817,1,273,-1,0,47);
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.BUCKET),60);
        server(()->{
            check(at(817,1,273).is(WATER_CAULDRON),"fill the tub");
            player().setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        });
        approach(809,1,269,-1,1,9);
        close(SmokerMenu.class);
        approach(816,1,273,-1,0,56);
        close(LoomMenu.class);
        sit("sol",816,1,271,1);
        sit("upstairs",816,12,275,-1);
        approach(860,12,277,-1,0,47);
        close(CartographyTableMenu.class);
        sit("ledger",860,12,275,1);
        sit("edge",842,1,241,-1);
        server(()->player().setGameMode(GameType.SPECTATOR));
    }


    private void baths(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var path=new CityFootpath(level,169,491,-286,575,-210).from(567,1,-215);
        for(var b:new int[][]{{-10,39},{11,2},{-30,20}}){
            path.near(533+b[0],0,-266+b[1]);
            book(533+b[0],1,-266+b[1],2);
        }
        for(int s:new int[]{-1,1})for(int z=-241;z<=-231;z++)path.steps(533+10*s,0,z);
        for(int d=-7;d<=7;d++){
            for(int s:new int[]{-1,1}){
                check(at(533+d,1,-266+s*8).getFluidState().isEmpty(),"cold overflow along z");
                check(at(533+s*8,1,-266+d).getFluidState().isEmpty(),"cold overflow along x");
            }
        }
        workers(path,true);
    }

    private void stand(int x,int y,int z){
        server(()->{
            var p=player();
            p.setGameMode(GameType.SURVIVAL);
            var a=pos(x,y,z);
            p.teleportTo(level,a.x,a.y,a.z,java.util.Set.of(),180,0,false);
        });
    }

    private void dry(){
        server(()->check(!player().hasEffect(MobEffects.WATER_BREATHING),"unexpected bath effect"));
    }

    private void breathe(){
        stand(537,-1,-266);
        client.waitTicks(130);
        dry();
        stand(533,-1,-236);
        client.waitTicks(57);
        dry();
        stand(533,1,-227);
        client.waitTicks(26);
        stand(533,-1,-236);
        client.waitTicks(66);
        dry();
        client.waitTicks(72);
        server(()->{
            var p=player();
            var breath=p.getEffect(MobEffects.WATER_BREATHING);
            check(breath!=null && breath.getDuration()>=4600 && breath.getDuration()<=4800,"long breath");
            check(p.hasEffect(MobEffects.REGENERATION),"no rest");
            p.removeEffect(MobEffects.WATER_BREATHING);
            System.out.println("SHORE indoor pool, interrupted visit, full visit, breathing and recovery");
        });
    }

    @Override protected void record(){
        place("loft",783,177,920,290,this::basin);
        server(this::loft);
        view("bay",858,18,147,852,23,253);
        loaded(852,0,255);
        view("three",806,17,155,848,25,249);
        view("dock",884,9,191,852,21,243);
        view("sail",852,7,213,852,17,255);
        view("cloth",828,5,218,813,9,245);
        view("thread",864,10,223,849,17,242);
        view("looms",815,4,251,802,5,258);
        view("high",825,16,239,800,16,265);
        view("cut",882,15,265,897,15,249);
        view("behind",850,16,277,855,18,237);
        view("tops",899,62,208,847,17,265);
        view("counter",815,2.62,223,815,2.26,228);
        view("desk",858,13.62,274,860,12.37,277);
        view("threading",892,13.62,260,894,12.28,263);
        view("hem",894,2.62,287,894,20,277);
        view("lengths",894,13.62,263,894,19.5,277);
        time(18000);
        view("lamps",829,11,197,857,18,242);
        view("begin",814,2.62,267,816,2.09,273);
        view("heat",813,2.62,267,809,2.41,269);
        view("pairs",816,13.62,266,815,13.14,273);
        view("repairs",811,13.62,266,810,20,277);
        lesson();
        time(2000);
        place("shell",488,-290,591,-190,this::basin);
        server(this::baths);
        view("first",537,16,-171,533,19,-266);
        loaded(533,45,-266);
        view("dome",564,20,-176,533,24,-257);
        view("court",535,6,-210,533,15,-256);
        view("pool",537,3,-226,534,10,-254);
        view("long",543,6,-224,511,7,-255);
        view("shell",531,13,-226,533,21,-248);
        view("cold",535,5,-254,529,8,-280);
        view("sky",534,7,-257,533,35,-266);
        view("furnace",555,4,-250,570,6,-262);
        view("arches",558,5,-232,559,5,-278);
        view("linen",510,4,-255,499,5,-244);
        time(18000);
        view("light",535,8,-212,533,16,-249);
        view("copper",565,40,-209,531,13,-262);
        view("embers",556,4,-238,566,6,-246);
        breathe();
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            world=again;
            again.getServer().runOnServer(s->level=s.overworld());
            client.waitTicks(34);
            stand(534,-1,-236);
            client.waitTicks(150);
            dry();
            server(()->check(player().isInWater() && OathholdLaw.findContainingCity(level,player().blockPosition()).isPresent(),
                "reopened inside the city pool"));
            System.out.println("SHORE wait persisted after reload");
        }
    }
}
