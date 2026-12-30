package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

public final class PaddockVisitTest extends FleetWalk {
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    @Override protected int delay(boolean initial){return initial?112:20;}
    private static void expect(boolean ok,String why){if(!ok)throw new AssertionError(why);}

    private static void touch(ServerPlayer p,int x,int y,int z,boolean active){
        var at=new BlockPos(x,169+y,z);
        int face=z<0 || z==67?1:-1;
        p.teleportTo(p.level(),x+.5,170,z+.5+face*2,Set.of(),face==1?180:0,0,false);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),face==1?Direction.SOUTH:Direction.NORTH,at,false);
        var result=UseBlockCallback.EVENT.invoker().interact(p,p.level(),HAND,hit);
        expect(result==(active?InteractionResult.SUCCESS:InteractionResult.PASS),"control "+at+" "+result);
    }
    private static void tuckAway(ServerPlayer p){
        if(!p.getMainHandItem().isEmpty()){
            var inv=p.getInventory();
            int free=inv.getFreeSlot();
            expect(free>=0,"inventory");
            inv.setItem(free,inv.setSelectedItem(ItemStack.EMPTY));
        }
    }
    static void bags(ServerPlayer p){
        var before=p.totalExperience;
        int saddles=p.getInventory().countItem(Items.SADDLE);
        tuckAway(p);
        p.setItemInHand(HAND,new ItemStack(Items.STICK));
        touch(p,-714,1,-82,true);
        expect(p.getMainHandItem().is(Items.STICK) && Nosebag.book(p)==0,"wrong ration");
        Item[] food={Items.SUGAR,Items.APPLE,Items.WHEAT,Items.SUGAR,Items.GOLDEN_CARROT,Items.WHEAT,Items.APPLE,Items.WHEAT};
        for(int i=0;i<8;i++){
            p.setItemInHand(HAND,new ItemStack(food[i],2));
            for(int j=0;j<2;j++)touch(p,-714+7*i,1,-82,true);
            expect(p.getMainHandItem().getCount()==1 && Nosebag.count(Nosebag.book(p))==i+1,"runner "+i);
        }
        p.setItemInHand(HAND,ItemStack.EMPTY);
        expect(p.totalExperience==before+64 && p.getInventory().countItem(Items.SADDLE)==saddles+1,"saddle");
    }
    static void wheels(ServerPlayer p){
        var before=p.totalExperience;
        int armor=p.getInventory().countItem(Items.DIAMOND_HORSE_ARMOR);
        touch(p,-699,2,63,true);
        touch(p,-699,2,67,true);
        expect(Nosebag.wheels(Nosebag.book(p))==0,"loose wheel");
        for(int i=0;i<4;i++){
            touch(p,i%2==0?-699:-693,2,i==0 || i==3?63:67,true);
            expect(Nosebag.wheels(Nosebag.book(p))==i+1,"wheel "+i);
        }
        tuckAway(p);
        touch(p,-699,2,67,true);
        expect(p.totalExperience==before+96 && p.getInventory().countItem(Items.DIAMOND_HORSE_ARMOR)==armor+1,"armor");
        expect(Nosebag.full(Nosebag.book(p)),"card");
    }
    static void claim(ServerPlayer p,boolean win){
        touch(p,-655,2,80,true);
        expect(Nosebag.winner(Nosebag.book(p)).isEmpty(),"without crouching");
        p.setShiftKeyDown(true);
        touch(p,-655,2,80,true);
        touch(p,-669,2,80,true);
        p.setShiftKeyDown(false);
        var name=Nosebag.winner(Nosebag.book(p));
        expect(name.equals(win?"Ink":""),"laurel gate "+name);
        var horses=p.level().getEntitiesOfClass(Horse.class,new AABB(-677,169,72,-644,177,94));
        expect(horses.size()==(win?1:0),"mount count "+horses.size());
        if(win){
            var h=horses.getFirst();
            expect(h.getName().getString().equals(name) && h.isTamed() && h.getItemBySlot(EquipmentSlot.SADDLE).is(Items.SADDLE)
                    && h.getOwnerReference()!=null && h.getOwnerReference().getUUID().equals(p.getUUID()),"saddled mount");
        }
    }

    private void floors(CityFootpath path){
        var entrances=new java.util.HashSet<BlockPos>();
        for(int x=-716;x<=-646;x++)for(int y:new int[]{1,8})for(int z=-92;z<=92;z++){
            if(Math.abs(z)<46 || z>0 && y>1)continue;
            var b=at(x,y,z);
            if(!b.is(DARK_OAK_STAIRS))continue;
            var gap=new BlockPos(x,y-1,z).relative(b.getValue(StairBlock.FACING).getOpposite());
            path.steps(gap.getX(),y-1,gap.getZ());
            check(entrances.add(gap),"shared landing "+gap);
        }
        check(entrances.size()==119,"places in both yards "+entrances.size());
        for(int j=0;j<8;j++){
            int x=-712+7*j;
            path.steps(x-2,0,-80);
            path.steps(x+1,7,-84);
            path.near(x+3,7,-90);
        }
        path.steps(-714,0,-78);
        path.steps(-670,7,-86);
        path.steps(-684,0,65);
        for(int[] book:new int[][]{{-648,0,-82},{-714,0,-79},{-675,7,-85},{-703,0,-66},
                {-704,0,60},{-710,0,73},{-687,0,80},{-666,0,78}})path.near(book[0],book[1],book[2]);
        for(int x:new int[]{-699,-693})for(int z:new int[]{61,69})path.steps(x,0,z);
        for(int x:new int[]{-669,-655})path.steps(x,0,78);
        System.out.println("PADDOCK 119 dry bench approaches, eight orders, eight books, four pins and two bells");
    }

    private void use(int x,int y,int z,Direction front){
        var from=pos(x+front.getStepX(),y,z+front.getStepZ());
        float yaw=switch(front){case EAST->90;case SOUTH->180;case NORTH->0;default->-90;};
        server(()->{
            var p=reader();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,from.x,from.y,from.z,java.util.Set.of(),yaw,47,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(13);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(from)<.08,60);
        var target=BlockPos.containing(pos(x,y,z));
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(target),
            "expected "+target+", got "+mc.hitResult));
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void sit(String corner,int x,int y,int z,Direction face){
        use(x,y,z,face);
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
        float yaw=switch(face){case EAST->-77;case SOUTH->12;case NORTH->174;default->105;};
        client.runOnClient(mc->{mc.player.setYRot(yaw);mc.player.setXRot(9);});
        client.waitTicks(11);
        client.takeScreenshot(TestScreenshotOptions.of("build_coach_seated_"+corner).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(11);
        server(()->{
            var p=reader();
            check(!p.isPassenger() && p.onGround() && level.noCollision(p),"stand beside "+corner);
        });
    }

    private void tack(){
        server(()->{reader().getInventory().setSelectedSlot(8);tuckAway(reader());});
        use(-660,8,-90,Direction.SOUTH);
        client.waitFor(mc->mc.gui.screen()!=null && mc.player.containerMenu instanceof CartographyTableMenu,60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.inventoryMenu==mc.player.containerMenu,60);
        sit("hay",-661,8,-83,Direction.NORTH);
        sit("pip",-714,1,-77,Direction.NORTH);
        server(()->reader().setGameMode(GameType.SPECTATOR));
    }

    private void pins(){
        server(()->tuckAway(reader()));
        use(-683,1,65,Direction.WEST);
        client.waitFor(mc->mc.gui.screen()!=null && mc.player.containerMenu instanceof CartographyTableMenu,60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.inventoryMenu==mc.player.containerMenu,60);
        sit("stand",-683,1,64,Direction.WEST);
        server(()->reader().setGameMode(GameType.SPECTATOR));
    }

    private void yard(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var path=new CityFootpath(level,169,-728,-101,-631,101).from(-689,0,0);
        int n=0;
        for(var q:OathholdPopulation.sampleAllPlannedCitizens()){
            if(q.lx()<-715 || q.lx()>-645 || Math.abs(q.lz())<47 || Math.abs(q.lz())>91)continue;
            path.steps(q.lx(),q.ly()-1,q.lz());
            n++;
        }
        check(n>=56,"posts "+n);
        floors(path);
        book(-648,1,-82,3);
        book(-714,1,-79,2);
        book(-675,8,-85,2);
        book(-703,1,-66,2);
        book(-704,1,60,3);
        book(-710,1,73,2);
        book(-687,1,80,2);
        book(-666,1,78,2);
        for(int i=0;i<8;i++){
            int x=-712+7*i;
            path.steps(x,0,-81);
            path.steps(x,7,-87);
            check(at(x,1,-83).is(DARK_OAK_FENCE_GATE),"gate");
        }
        var horses=level.getEntitiesOfClass(Horse.class,new AABB(-716,169,-93,-657,176,-82));
        check(horses.size()==8 && horses.stream().map(h->h.getName().getString()).distinct().count()==8,"horses "+horses.size());
        check(horses.stream().map(Horse::getVariant).distinct().count()==7,"coat");
        System.out.println("PADDOCK "+n+" posts, eight gated runners, seven coats, eight readings");
    }

    @Override protected void record(){
        place("coach",-742,-118,-576,118,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(this::yard);
        view("high",-716,38,-35,-685,5,-77);
        loaded(-693,1,-82);
        view("eaves",-681,5,-70,-691,7,-85);
        view("down",-708,3,-77,-668,4,-84);
        view("boxes",-694,2.82,-78,-697,2,-88);
        view("loft",-660,10,-86,-675,9,-87);
        view("sketch",-670,9.62,-86,-670,9.91,-82);
        view("needle",-672,9.62,-88,-666,9.46,-91);
        tack();
        view("wash",-679,2.83,-72,-665,2,-76);
        view("farrier",-698,3,-63,-712,4,-60);
        view("pen",-681,4,-49,-698,3,-65);
        view("moth",-669,2.62,-77,-669.5,4.19,-81);
        server(()->{
            var p=reader();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            bags(p);
            p.setGameMode(GameType.SPECTATOR);
        });
        view("oats",-672,2.8,-78,-679,2,-84);
        for(int i=0;i<8;i++)view("token_"+i,-711+7*i,2.62,-77,-711.5+7*i,4.19,-81);
        view("meadow",-719,27,95,-684,5,66);
        loaded(-696,3,65);
        view("cup",-705,4.3,52,-696,5,65);
        view("walk",-698,2.75,54,-696,4,66);
        view("crest",-696,3.61,58,-696,3.7,65);
        view("camps",-685,2.51,74,-702,4,86);
        view("helms",-711,3.18,81,-712,2.56,84);
        view("standards",-662,4,68,-662,4,85);
        view("lookout",-691,2.62,65,-683,3.15,65);
        view("plates",-697,2.62,86,-696,2.34,89);
        pins();
        server(()->{
            var p=reader();p.setGameMode(GameType.SURVIVAL);
            wheels(p);claim(p,false);
            p.setGameMode(GameType.SPECTATOR);
        });
        view("ready",-697,2.61,73,-696,3.51,65);
        time(17500);
        view("night",-684,2.62,64,-696,4,65);
        view("bridge",-662,14,39,-706,3,71);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(37);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                expect(p.totalExperience==160 && Nosebag.full(Nosebag.book(p)),"record lost");
                expect(p.getInventory().countItem(Items.SADDLE)==1 && p.getInventory().countItem(Items.DIAMOND_HORSE_ARMOR)==1,"lost prizes");
                System.out.println("PADDOCK 160 XP, saddle and armor, no mount without laurels, all saved");
            });
        }
    }
}
