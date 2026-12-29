package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdOuterLandmarks;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.GameType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import net.minecraft.world.entity.Display.BlockDisplay;
import static net.minecraft.world.level.block.Blocks.*;

public final class ExchangeWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private final int[] hands=new int[4];

    private void readClocks(){
        var clocks=level.getEntitiesOfClass(BlockDisplay.class,new AABB(pos(-1,53,535),pos(2,56,592)),
            d->d.entityTags().stream().anyMatch(t->t.startsWith("wildercord.exchange.dial.")));
        check(clocks.size()==4,"expected 4 hands, got "+clocks.size());
        for(var display:clocks){
            int index=display.getZ()>563?2:0;
            if(display.entityTags().stream().anyMatch(t->t.endsWith("_MINUTE")))index++;
            hands[index]=display.getId();
        }
        check(java.util.Arrays.stream(hands).distinct().count()==4,"clock hand missing");
    }

    /** Check the transformation that has actually reached the client.
     * Local +Y is the direction of each arm. Both dials read clockwise. */
    private void verifyHands(int hour,int minutes){
        // Read the current IDs after travelling, including after a
        // distant face went out of tracking range and its chunk reloaded.
        server(this::readClocks);
        client.waitTicks(12);
        client.runOnClient(mc->{
            for(int i=0;i<hands.length;i++){
                var entity=mc.level.getEntity(hands[i]);
                check(entity instanceof BlockDisplay,"hand not tracking "+i);
                var display=(BlockDisplay)entity;
                var transform=display.renderState().transformation().get(1);
                var v=transform.leftRotation().transform(new org.joml.Vector3f(0,1,0));
                double t=i%2==1?minutes/60.0:(hour+minutes/60.0)/12.0;
                double a=2*Math.PI*t;
                check(Math.abs(v.x()-(i<2?-1:1)*Math.sin(a))<.02 && Math.abs(v.y()-Math.cos(a))<.02,
                    "clock arm "+i+" at "+hour+":"+minutes+" "+v);
            }
        });
    }

    private void street(){
        var route=new CityFootpath(level,169,-80,534,80,674).from(2,0,671);
        check(at(0,1,540).is(OathholdContent.GUILD_REQUEST_BOARD),"board");
        route.near(0,0,540);
        route.steps(0,0,535);
        route.steps(0,0,563);
        route.steps(71,0,563);
        route.steps(-71,0,563);
        book(-18,1,653,2);
        route.near(-18,0,653);
        book(0,41,582,2);
        route.near(0,40,582);
        book(0,70,556,2);
        route.near(0,69,556);
        for(int s:new int[]{-1,1}){
            check(at(40*s,1,562).is(CHEST) && at(40*s,2,562).isAir(),"old market chest "+s);
            route.near(40*s,0,562);
            book(s*39,1,558,2);
            route.near(s*39,0,558);
            book(s*36,13,572,2);
            route.near(s*36,12,572);
            for(int j=0;j<=12;j++)route.steps(s*54,j,551+j);
            for(int t:new int[]{-1,1})for(int j=0;j<=28;j++)route.steps(s*(48-j),j+12,563+t*16);
            for(int j=0;j<=29;j++)route.steps(s*11,40+j,549+j);
            check(at(4*s,70,563).is(BELL),"bell "+s);
            route.near(4*s,69,563);
        }
        alcoves(route);
        tower(route);
        readingRooms(route);
        int far=0,people=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx())>73 || Math.abs(p.lz()-604)>70)continue;
            far=Math.max(far,route.steps(p.lx(),p.ly()-1,p.lz()));
            if(Math.abs(p.lx())==72 && (Math.abs(p.lz())==649 || Math.abs(p.lz())==660)){
                int side=Integer.signum(p.lx());
                check(at(side*73,1,p.lz()).is(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS),"lock window");
                route.steps(side*74,0,p.lz());
            }
            people++;
        }
        check(people==103+13+4+24,"planned traders "+people);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-77,0,530),pos(77,85,678))).size();
        check(n>=people,"residents "+n+" / "+people);
        readClocks();
        System.out.println("EXCHANGE 8 flights, 2 bells, 7 books, treasure. "+
            n+" residents. Furthest post from south road "+far);
    }

    private void alcoves(CityFootpath route){
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            int z=t<0?546:581;
            var trade=s<0?(t<0?CRAFTING_TABLE:SMOKER):(t<0?LOOM:SMITHING_TABLE);
            var sample=s<0?(t<0?CARTOGRAPHY_TABLE:CRAFTING_TABLE):(t<0?LOOM:ANVIL);
            check(at(13*s,1,z).is(trade),"counter "+trade);
            route.steps(13*s,0,z-t);
            route.steps(13*s,0,z-2*t);
            check(at(22*s,13,563+18*t).is(sample),"samples "+sample);
            route.steps(22*s,12,563+17*t);
            for(int i=10;i<=13;i++){
                check(at(s*13,13,563+i*t).is(SPRUCE_STAIRS),"balcony");
                route.steps(s*12,12,563+i*t);
            }
            for(int x=33;x<=35;x++){
                check(at(s*x,13,563+14*t).is(SPRUCE_STAIRS),"long table");
                route.steps(s*x,12,563+15*t);
            }
            for(int x=22;x<=58;x+=12){
                check(at(s*x,18,563+20*t).isAir(),"blind window "+s*x);
                check(at(s*x,18,563+21*t).is(STAINED_GLASS.yellow()),"amber glass "+s*x);
            }
        }
        check(at(0,18,561).is(OCHRE_FROGLIGHT),"moon");
        for(int x:new int[]{-7,7}){
            route.steps(x,0,561);
            check(at(x,7,561).is(OCHRE_FROGLIGHT),"scale");
        }
    }

    private void seeGlass(double x,double y,double z,double tx,double ty,double tz){
        var p=level.getServer().getPlayerList().getPlayers().getFirst();
        var hit=level.clip(new ClipContext(pos(x,y,z),pos(tx,ty,tz),ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,p));
        var block=hit.getBlockPos();
        check(hit.getType()==HitResult.Type.BLOCK && block.getX()==(int)tx &&
            level.getBlockState(block).getBlock() instanceof StainedGlassBlock,
            "window sightline from "+pos(x,y,z)+" stopped at "+block);
    }

    private void readingRooms(CityFootpath route){
        for(int s:new int[]{-1,1}){
            route.steps(72*s,0,575);
            route.steps(55*s,0,575);
            route.steps(55*s,12,569);
            route.steps(55*s,12,575);
            seeGlass(72*s,2.62,575,63*s,6,578);
            seeGlass(55*s,2.62,575,63*s,6,575);
            seeGlass(55*s,14.62,575,64*s,20.21,575);
            seeGlass(55*s,14.62,569,64*s,44,559);
            var local=new CityFootpath(level,169,s<0?-62:48,544,s<0?-48:62,582);
            for(int post:new int[]{546,565,580}){
                local.from((post==565?51:49)*s,12,post);
                for(int z:new int[]{553,554,561,562,563,564,565,572,573}){
                    check(at(61*s,13,z).is(SPRUCE_STAIRS),"reading bench "+z);
                    route.steps(60*s,12,z);
                    local.steps(60*s,12,z);
                }
                local.steps(60*s,12,560);
                local.steps(60*s,12,566);
                if(post==565)continue;
                int t=post<563?-1:1;
                for(int x=52;x<=54;x++){
                    check(at(x*s,13,563+19*t).is(SPRUCE_STAIRS),"bankers' bench");
                    check(local.steps(x*s,12,563+18*t)<=6,"long detour from banker "+s+" "+post);
                }
                check(at(55*s,13,563+19*t).is(CARTOGRAPHY_TABLE),"chart desk");
                local.steps(55*s,12,563+18*t);
            }
        }
    }

    private void station(CityFootpath route,int x,int y,int z,int deskX,int deskZ,Block block){
        route.steps(x,y-1,z);
        route.near(deskX,y-1,deskZ);
        var eye=pos(x,y+1.62,z);
        var use=pos(deskX,y+.5,deskZ);
        var p=level.getServer().getPlayerList().getPlayers().getFirst();
        var hit=level.clip(new ClipContext(eye,use,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        check(at(deskX,y,deskZ).is(block) && hit.getType()==HitResult.Type.BLOCK &&
            hit.getBlockPos().equals(BlockPos.containing(use)) && eye.distanceTo(hit.getLocation())<1.5,
            "worker at "+eye+" cannot reach "+block+" at "+use);
    }

    private void tower(CityFootpath route){
        int panes=0;
        for(int s:new int[]{-1,1}){
            for(int x:new int[]{51,57})for(int j=3;j<=11;j+=4)
                check(at(s*x,j+2,551+j).is(LANTERN),"lamp missing on stair "+j);
            for(int y=50;y<=65;y++)for(int z=548;z<=578;z++){
                if(!(at(s*16,y,z).getBlock() instanceof StainedGlassBlock))continue;
                panes++;
                check(at(s*15,y,z).isAir(),"blind glass "+s+" "+y+" "+z);
            }
            seeGlass(11*s,55.62,562,16*s,57.82,552);
            seeGlass(11*s,55.62,562,16*s,57.82,563);
            seeGlass(5*s,42.62,569,16*s,58,574);
            station(route,2*s,41,546,2*s,545,CARTOGRAPHY_TABLE);
            station(route,4*s,41,579,3*s,580,s>0?CRAFTING_TABLE:CARTOGRAPHY_TABLE);
            station(route,2*s,70,548,2*s,547,s<0?LOOM:CARTOGRAPHY_TABLE);
            station(route,6*s,70,568,6*s,567,CARTOGRAPHY_TABLE);
            for(int z=565;z<=568;z++){
                check(at(13*s,41,z).is(SPRUCE_STAIRS),"tenders' bench");
                route.steps(12*s,40,z);
            }
            for(int z=570;z<=572;z++){
                check(at(4*s,70,z).is(DARK_OAK_STAIRS),"watch bench");
                route.steps(3*s,69,z);
            }
        }
        check(panes==582,"tower glass "+panes);
        for(int x=-4;x<=4;x+=2)check(at(x,74,545).is(WALL_BANNER.white()),"signal "+x);
        route.steps(46,0,640);
        seeGlass(46,2.62,640,16,59,574);
    }

    private void approach(int x,int y,int z,float yaw,float pitch){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            var v=pos(x,y,z);
            p.teleportTo(level,v.x,v.y,v.z,java.util.Set.of(),yaw,pitch,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(16);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(pos(x,y,z))<.08,60);
    }

    private void use(int x,int y,int z){
        var here=BlockPos.containing(pos(x,y,z));
        var keys=client.getInput();
        client.runOnClient(mc->check(mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult h
            && h.getBlockPos().equals(here),"line of sight to "+here+" stopped at "+mc.hitResult));
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void closeWork(Class<? extends AbstractContainerMenu> menu){
        client.waitFor(mc->mc.gui.screen()!=null && menu.isInstance(mc.player.containerMenu),60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
    }

    private void bench(int x,int y,int z,float yaw,float pitch,String label){
        approach(x-1,y,z,-90,47);
        takeSeat(x,y,z,yaw,pitch,label);
    }

    private void takeSeat(int x,int y,int z,float yaw,float pitch,String label){
        use(x,y,z);
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
        client.runOnClient(mc->{mc.player.setXRot(pitch);mc.player.setYRot(yaw);});
        client.waitTicks(13);
        client.takeScreenshot(TestScreenshotOptions.of("build_exchange_"+label).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(12);
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            check(!p.isPassenger() && p.onGround() && level.noCollision(p),"leave seat "+label);
        });
    }

    private void visit(){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
        approach(13,1,548,180,29);
        use(13,1,546);
        closeWork(LoomMenu.class);
        approach(0,41,545,-90,29);
        use(2,41,545);
        closeWork(CartographyTableMenu.class);
        approach(0,70,547,90,29);
        use(-2,70,547);
        closeWork(LoomMenu.class);
        bench(13,41,566,103,-26,"tender");
        bench(4,70,571,140,-5,"bells");
        approach(60,13,566,-90,47);
        use(61,13,566);
        closeWork(SmithingMenu.class);
        bench(61,13,563,92,-9,"reading");
        approach(53,13,581,0,47);
        takeSeat(53,13,582,135,-5,"waiting");
        bench(13,13,574,133,9,"balcony");
        server(()->{
            level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR);
            System.out.println("EXCHANGE used two looms, a chart and a smithing table, sat on three floors, 72 seats approachable");
        });
    }

    private void fountain(){
        for(int x=-22;x<=22;x++)for(int z=-22;z<=22;z++)if(Math.hypot(x,z)>15.5)
            check(at(x,1,628+z).getFluidState().isEmpty(),"flooded "+x+" "+z);
        for(int s:new int[]{-1,1}){
            check(at(0,1,628+s*10).is(WATER),"empty pool");
            check(at(s*8,5,628).is(WATER),"dry lower spout");
            check(at(0,12,628+s*5).is(WATER),"dry upper spout");
        }
    }

    @Override protected void record(){
        place("exchange",-109,526,109,680,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(this::street);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,90);
        client.runOnClient(mc->mc.options.broadcastOptions());
        view("towers",74,28,670,1,37,568);
        loaded(0,131,563);
        view("hall",-26,16,647,0,40,569);
        view("flags",4,57,678,0,55,553);
        view("clock",6,53,619,0,54,587);
        view("first_time",19,56,572,1,54,573);
        verifyHands(8,6);
        time(4250);
        view("quarter",6,53,619,0,54,587);
        view("second_time",19,56,572,1,54,573);
        verifyHands(10,15);
        view("street",19,5,655,0,24,589);
        view("boats",-4,8,662,0,15,624);
        view("gold",-21,7,658,0,14,628);
        view("spray",-16,4,643,0,7,628);
        view("finch",16,20,649,0,25,628);
        view("market",-68,6,626,-25,6,615);
        view("bread",-34,4,619,-25,3,610);
        view("trader",-27,3,615,-26,2,611);
        view("purple",-54,3,617,-59,4,610);
        view("wool",36,4,636,44,4,647);
        view("rush",66,7,624,40,6,610);
        view("lamp",62,16,603,7,22,576);
        view("way",36,3,621,15,22,582);
        view("swords",0,4,610,0,19,580);
        view("carpet",1,5,589,1,10,552);
        view("cross",4,5,563,-36,10,564);
        view("counters",-19,4,565,-28,4,576);
        view("weights",31,4,561,24,4,553);
        view("books",-32,4,562,-41,3,555);
        view("seats",15,3,568,42,5,564);
        view("moon",-40,7,560,2,19,561);
        view("low",54,2.62,550.07,54,9.6,560);
        view("hallway",52,15,572,18,14,575);
        view("balance",2.1,2.62,583.45,0,9.94,561);
        view("lamps",-10.76,2.62,552.1,-13,3.5,546);
        view("flagmaker",10.71,2.61,552.29,13,3.65,546);
        view("pastry",-10.1,2.61,574.74,-13,3.43,581);
        view("repair",10.56,2.58,574.29,13,3.4,581);
        view("trial",13.13,2.62,576.6,13,4.66,581.4);
        view("arcade",17.32,14.62,577.22,12.02,14.81,573.45);
        view("charts",-27.77,14.62,550.31,-22.7,15.07,545);
        view("amber",25.77,14.68,575.37,34.2,19.6,582.49);
        view("pearl",55,14.62,575,64,20.21,575);
        view("rose",-55,14.62,569,-64,44,559);
        view("study",-56,14.62,564,-61,13.7,563);
        view("stacks",57,14.62,570,61,13.7,572);
        view("landing",51.18,14.62,576,54,14.5,582);
        view("street_end",72,2.62,575,63,6,578);
        view("street_inside",-55,2.62,575,-63,6,575);
        view("steps",-52,16,579,-29,34,579);
        view("street_glass",46,2.62,640,16,59,574);
        view("bankers",-1.7,42.62,550,-4,42.5,545);
        view("service",3.5,42.62,575.6,5,42,581);
        view("weight_bench",9.52,42.62,569.3,13,41.7,566);
        view("rack",-9.83,42.62,559.66,-13,42.17,560);
        view("lancets",5,42.62,569,16,58,574);
        view("inside",-11,55.62,562,-16,57.82,552);
        view("signals",.12,71.62,552,0,73.49,545);
        view("watch",1.52,71.62,574.41,4.5,70.97,570);
        view("winter",3,42.62,557,0,54,541);
        view("summer",3,42.62,569,0,54,585);
        view("machinery",3,44,582,-1,52,565);
        view("cogs",-3,52,573,0,54,563);
        view("high",11,43,546,11,56,562);
        view("ropes",-9,73,575,0,75,563);
        view("spoke",2,73,552,-6,73,568);
        view("look",1,73,583,0,8,629);
        view("bank",-89,18,595,-54,24,561);
        view("face",0,41,481,0,46,552);
        view("north",9,54,511,0,54,541);
        time(15750);
        view("evening",9,54,511,0,54,541);
        view("last_time",-19,56,554,-1,54,553);
        verifyHands(9,45);
        view("crown",89,104,666,0,51,555);
        view("glass",-56,13,627,-26,22,580);
        view("lower",11,4,568,41,19,566);
        view("pool",24,5,640,2,10,629);
        view("night",24,11,655,0,28,588);
        view("trial_late",13.13,2.62,576.6,13,4.66,581.4);
        view("rose_late",55,14.62,569,64,44,559);
        view("study_late",56,14.62,564,61,13.7,563);
        view("street_late",46,2.62,640,16,59,574);
        view("stairs_late",-54,2.62,550.07,-54,9.6,560);
        server(this::fountain);
        view("close",4,45,565,-4,51,573);
        visit();
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            world=again;
            again.getServer().runOnServer(s->level=s.overworld());
            time(6000);
            client.waitTicks(57);
            server(this::readClocks);
            verifyHands(12,0);
            System.out.println("EXCHANGE two clocks tracked at 8:06, 10:15, 9:45 and noon after rejoining");
        }
    }
}
