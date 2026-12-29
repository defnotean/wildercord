package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdOuterLandmarks;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class AbbeyWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private void checkBed(CityFootpath path,int x,int y,int z){
        int dir=Math.abs(x)==49?-Integer.signum(x):Integer.signum(x);
        var foot=at(x,y+1,z);
        check(foot.is(net.minecraft.tags.BlockTags.BEDS) && at(x+dir,y+1,z).is(foot.getBlock()),"bed "+x+" "+z);
        path.near(x,y,z);
    }

    private void bell(CityFootpath path,int x,int y,int z,int h){
        check(at(x,h,z).is(BELL),"bell "+x+" "+h+" "+z);
        path.near(x,y,z);
    }

    private void streets(){
        CityFootpath route=new CityFootpath(level,169,-80,-674,80,-534).from(2,0,-536);
        check(at(0,1,-538).is(OathholdContent.GUILD_REQUEST_BOARD),"board");
        route.near(0,0,-538);
        route.steps(0,0,-672);
        route.steps(0,0,-552);
        check(at(0,0,-582).is(WATER),"spring");
        check(at(0,1,-658).is(CHEST) && at(0,2,-658).isAir(),"altar chest");
        route.near(0,0,-658);
        book(-5,1,-658,3);
        route.near(-5,0,-658);
        book(-14,1,-542,2);
        route.near(-14,0,-542);
        for(int s:new int[]{-1,1}){
            for(int y=0;y<=36;y++)route.steps(s*41,y,y-663);
            for(int x=29;x<=41;x++)route.steps(x*s,36,-625);
            for(int y=0;y<=10;y++)route.steps(s*55+5,y,y-611);
            for(int z=-598;z<=-562;z+=6)for(int x:new int[]{49,61}){
                checkBed(route,x*s,10,z);
                if(s==1)checkBed(route,x,0,z+1);
            }
            tables(route,s);
            book(55*s,1,-596,2);
            route.near(55*s,0,-596);
            book(28*s,37,-623,2);
            route.near(28*s,36,-623);
            bell(route,s*28,36,-629,37);
            bell(route,s*28,0,-625,1);
            for(int z:new int[]{-600,-582,-564})bell(route,40*s,0,z,2);
        }
        int far=0,people=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx())>73 || Math.abs(p.lz()+604)>70)continue;
            far=Math.max(far,route.steps(p.lx(),p.ly()-1,p.lz()));
            if(Math.abs(p.lx())==72 && (Math.abs(p.lz())==649 || Math.abs(p.lz())==660)){
                int side=Integer.signum(p.lx());
                check(at(side*73,1,p.lz()).is(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS),"lock window");
                route.steps(side*74,0,p.lz());
            }
            people++;
        }
        check(people==75+4+12,"planned abbey "+people);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-77,0,-678),pos(77,55,-530))).size();
        check(n>=people,"residents "+n+" / "+people);
        System.out.println("ABBEY 4 stair flights, 10 bells, 6 books, altar and 42 beds. "+
            n+" residents. Furthest post from garden "+far);
    }

    private void tables(CityFootpath route,int s){
        int wing=s*55;
        var local=new CityFootpath(level,169,wing-9,-653,wing+9,-627);
        for(int post:new int[]{-649,-642,-635,-629}){
            local.from(wing,0,post);
            if(post==-642)check(local.steps(wing+3*s,1,-644)==5,"short serving route "+wing);
            int seats=0;
            for(int u:new int[]{-6,-2,2,6})for(int z=-648;z<=-632;z++){
                if(!at(wing+u,2,z).is(SPRUCE_STAIRS))continue;
                int aisle=wing+(u+4*Integer.signum(u))/2;
                route.steps(aisle,1,z);
                local.steps(aisle,1,z);
                seats++;
            }
            check(seats==36,"places in refectory "+wing+" got "+seats);
            for(int z=-645;z<=-635;z++)local.steps(wing+7,0,z);
        }
        check(at(wing+8,1,-640).is(WATER_CAULDRON),"water for the pantry");
        check(at(wing+8,1,-642).is(s>0?SMOKER:CARTOGRAPHY_TABLE),"prep table");
        check(at(wing+8,2,-637).is(s>0?CAKE:BREWING_STAND),"house supplies");
        var player=level.getServer().getPlayerList().getPlayers().getFirst();
        for(int t:new int[]{-1,1})for(double h:new double[]{16.5,20.2}){
            var eye=pos(wing+.8,2.62,-640-10*t);
            var hit=level.clip(new ClipContext(eye,pos(wing+1,h,-640+15*t),
                ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
            check(hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().getZ()==-640+15*t
                && level.getBlockState(hit.getBlockPos()).getBlock() instanceof StainedGlassBlock,
                "blocked rose at "+hit.getBlockPos());
        }
    }

    private void use(int x,int y,int z,int side,int top,float pitch){
        var v=pos(x,y,z);
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.teleportTo(level,v.x,v.y,v.z,java.util.Set.of(),-90*side,pitch,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(15);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(v)<.08,60);
        var target=BlockPos.containing(pos(x+side,top,z));
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(target),
            "reach "+target+" from "+v+" stopped at "+mc.hitResult));
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void closeMenu(Class<? extends AbstractContainerMenu> menu){
        client.waitFor(mc->mc.gui.screen()!=null && menu.isInstance(mc.player.containerMenu),60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
    }

    private void visitors(){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
        for(int s:new int[]{1,-1}){
            use(55*s+7,1,-642,1,1,47);
            closeMenu(s>0?SmokerMenu.class:CartographyTableMenu.class);
            if(s<0){
                use(-48,1,-637,1,2,21);
                closeMenu(BrewingStandMenu.class);
            }
            use(58*s,2,-644,-s,2,47);
            client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
            client.runOnClient(mc->{mc.player.setYRot(-63*s);mc.player.setXRot(5);});
            client.waitTicks(15);
            String name=s>0?"cook":"herbalist";
            client.takeScreenshot(TestScreenshotOptions.of("build_abbey_seat_"+name).disableCounterPrefix());
            var keys=client.getInput();
            try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
            finally{keys.releaseKey(o->o.keyShift);}
            client.waitTicks(12);
            server(()->{
                var p=level.getServer().getPlayerList().getPlayers().getFirst();
                check(!p.isPassenger() && p.onGround() && level.noCollision(p),"leave "+name+" bench");
            });
        }
        server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
        System.out.println("ABBEY checked 288 routes to 72 seats, used two benches, smoker, chart table and brewing stand");
    }

    private void wing(String id,double x,double y,double z,double a,double b,double c){
        view(id,x,y,z-604,a,b,c-604);
    }

    @Override protected void record(){
        place("abbey",-109,-678,109,-530,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(this::streets);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        wing("bells",12,26,64,0,39,-18);
        loaded(28,102,-625);
        wing("arrival",5,7,79,0,14,50);
        wing("fromroad",0,4,67,0,6,45);
        wing("garth",-15,5,51,0,11,20);
        wing("approach",19,13,42,0,34,-12);
        wing("blue",0,23,15,0,36,-15);
        wing("cloister",-39,4,48,-39,5,13);
        wing("walk",36,4,12,27,6,22);
        wing("pavilion",-9,5,36,0,9,22);
        wing("mirror",4,4,26,0,1,22);
        wing("choir",0,4,7,0,18,-15);
        wing("altar",1,4,-19,0,14,-58);
        wing("rose",-4,13,-37,0,24,-61);
        wing("steps",7,3,-48,0,3,-54);
        wing("light",1,5,-57,-1,21,-24);
        wing("vaults",-4,17,-56,0,26,-22);
        wing("high",-6,32,-20,5,10,-50);
        wing("chapel",17,3,-38,0,6,-38);
        wing("dawn",34,5,-60,30,7,-35);
        wing("stairs",41,4,-62,41,21,-40);
        wing("belfry",42,39,-20,28,42,-21);
        wing("cast",32,39,-17,28,43,-21);
        wing("north",26,39,-26,33,33,-50);
        wing("supper",55,4,-49,57,6,-30);
        wing("kitchen",52,3,-35,49,4,-43);
        wing("dais",56.11,2.62,-48.37,59,3.11,-40);
        wing("serving",58,3.62,-38,59,3.1,-40);
        wing("dispensary",-47.8,2.62,-29.43,-47,3.28,-37);
        wing("herbs",-53.89,2.62,-48.37,-51,3.11,-40);
        wing("west_light",-54.2,2.62,-46,-54,20.2,-21);
        wing("east_light",55.8,2.62,-26,56,20.2,-51);
        visitors();
        wing("clinic",55,4,1,57,3,16);
        wing("ward",54,4,28,64,4,26);
        wing("rooms",55,14,46,55,14,25);
        wing("beds",54,14,27,61,12,23);
        wing("script",-55,4,3,-59,3,18);
        wing("desks",-55,3,16,-62,3,20);
        wing("gables",94,21,54,52,16,26);
        wing("spires",87,74,92,0,30,0);
        wing("mount",0,60,101,0,34,-13);
        time(18000);
        wing("night",15,14,48,0,29,-10);
        wing("candles",0,6,-22,0,19,-60);
        wing("spring",14,7,26,0,7,22);
        wing("late_supper",56.11,2.62,-48.37,59,3.11,-40);
        wing("moon",73,82,81,0,22,-6);
    }
}
