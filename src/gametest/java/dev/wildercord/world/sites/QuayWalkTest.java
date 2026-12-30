package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import dev.wildercord.world.sites.oathhold.PilotChart;
import dev.wildercord.world.sites.oathhold.FishRow;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import static net.minecraft.world.level.block.Blocks.*;

/** Both the public stair on the mainland and all three pier mouths
 * must reach the board, the families above their counters and the court. */
public final class QuayWalkTest extends FleetWalk {
    private void bunk(CityFootpath route,int x,int y,int z){
        check(at(x,y,z).is(net.minecraft.tags.BlockTags.BEDS) &&
            at(x-1,y,z).is(net.minecraft.tags.BlockTags.BEDS),"bunk "+x+" "+y+" "+z);
        route.near(x,y-1,z);
    }

    private void offices(CityFootpath path){
        check(at(537,2,-2).is(OathholdContent.GUILD_REQUEST_BOARD),"dock board");
        path.near(537,1,-2);
        check(at(518,2,0).is(CHEST) && at(518,3,0).isAir(),"cargo chest");
        path.near(518,1,0);
        for(int s:new int[]{-1,1}){
            for(int j=1;j<=12;j++)path.steps(512+j,1+j,s*17);
            for(int j=1;j<=11;j++)path.steps(527-j,13+j,s*11);
            path.steps(551,1,12*s);
        }
        for(var pos:new int[][]{{522,2,-8},{511,14,0},{518,25,-7},{521,2,45},
                {525,11,53},{518,10,86},{552,2,6}}){
            book(pos[0],pos[1],pos[2],2);
            path.near(pos[0],pos[1]-1,pos[2]);
        }
        for(int x=514;x<=532;x++)path.steps(x,1,-2);
        for(int y=2;y<=10;y++)path.steps(511+y,y,63);
        for(int y=2;y<=9;y++)path.steps(504+y,y,82);
        for(int s:new int[]{-1,1})for(int j=7;j<=13;j+=3)bunk(path,509,11,52+s*j);
        for(int j=7;j<=11;j+=2){
            check(at(509,2,52-j).is(SMOKER),"oven "+j);
            path.near(509,1,52-j);
        }
        for(int z=79;z<=85;z+=3){
            check(at(526,2,z).is(SMOKER),"soup "+z);
            path.near(526,1,z);
        }
    }

    private void routes(){
        var path=new CityFootpath(level,169,498,-222,581,222).from(500,0,-2);
        offices(path);
        admiralty(path);
        traders(path);
        marlin(path);
        int beds=0;
        for(int z:new int[]{-44,-68,-94,104,-147,-177,-202,147,177,202}){
            book(511,2,z,1);
            path.near(511,1,z);
            path.steps(518,1,z);
            for(int y:new int[]{11,20}){
                if(y==20 && z!=-68 && z!=-147 && z!=-202 && z!=177)continue;
                for(int s:new int[]{-1,1})bunk(path,510,y,z+2*s);
                beds+=2;
            }
        }
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{32,62,92,148,180}){
                check(at(542,4,z*s).is(LANTERN),"under canopy "+z*s);
                path.steps(545,1,s*z);
            }
            for(int z=0;z<=214;z++)path.steps(547,1,s*z);
            path.steps(577,1,s*215);
        }
        for(int z:new int[]{-120,0,120})path.steps(577,1,z);
        int people=0,far=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(a.lx()<501 || a.lx()>555 || Math.abs(a.lz())>221)continue;
            far=Math.max(far,path.steps(a.lx(),a.ly()-1,a.lz()));
            people++;
        }
        check(people==142 && beds==28,"planned jobs "+people+" and beds "+beds);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(498,0,-225),pos(558,31,225))).size();
        check(n>=people,"missing harbor staff "+n);
        var fish=level.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
            new AABB(pos(542,3,-38),pos(546,7,38)));
        check(fish.size()==16,"fish displays "+fish.size());
        check(fish.stream().filter(f->f.getSlot(0).get().is(net.minecraft.world.item.Items.COD)).count()==8,"cod");
        check(fish.stream().filter(f->f.getSlot(0).get().is(net.minecraft.world.item.Items.SALMON)).count()==8,"salmon");
        System.out.println("QUAY "+people+" posts, far "+far+" steps, 34 bunks, 17 books, 6 ovens, board and cargo");
    }


    private void admiralty(CityFootpath way){
        var approaches=new java.util.HashSet<BlockPos>();
        for(int y:new int[]{2,14,25})for(int x=508;x<=528;x++)for(int z=-9;z<=9;z++){
            var b=at(x,y,z);
            if(!b.is(y==14?SPRUCE_STAIRS:DARK_OAK_STAIRS))continue;
            var front=b.getValue(StairBlock.FACING).getOpposite();
            var to=new BlockPos(x,y-1,z).relative(front);
            way.steps(to.getX(),to.getY(),to.getZ());
            check(approaches.add(to),"shared approach "+to);
        }
        check(approaches.size()==34,"admiralty seats "+approaches.size());
        var posts=new java.util.HashSet<BlockPos>();
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(a.lx()-518)<=12 && Math.abs(a.lz())<22)
                posts.add(new BlockPos(a.lx(),a.ly()-1,a.lz()));
        }
        for(int s:new int[]{-1,1})for(int[] pair:new int[][]{
                {525,1,3,526,4},{516,1,8,514,8},{508,1,3,512,8},
                {524,13,3,526,2},{512,13,6,510,3},{518,13,6,520,8},
                {515,24,2,514,4},{523,24,7,522,4},{511,24,1,515,4}}){
            int x=pair[0],y=pair[1],z=pair[2]*s,u=pair[3],v=pair[4]*s;
            check(posts.remove(new BlockPos(x,y,z)) && approaches.remove(new BlockPos(u,y,v)),"place "+x+" "+z);
            var leg=new CityFootpath(level,169,505,-14,530,14).from(x,y,z);
            check(leg.steps(u,y,v)<=9,"long admiralty walk "+x+" "+z);
        }
        check(posts.isEmpty(),"no desk "+posts);
        check(at(514,14,0).is(REDSTONE_BLOCK),"pilot's coast");
        way.steps(524,13,0);
        for(var boat:PilotChart.FLEET)
            check(at(518+boat.east,15,boat.south).is(boat.felt),"mooring "+boat.title());
        System.out.println("ADMIRALTY 34 clear seats and independent walks for 18 posts");
    }

    private void fleet(){
        loaded(514,14,0);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,120);
        for(var ship:PilotChart.FLEET){
            view("pilot_"+ship.name().toLowerCase(java.util.Locale.ROOT),524,15.62,0,
                518+ship.east,15.6125,ship.south);
            client.runOnClient(mc->{
                var eye=mc.player.getEyePosition().subtract(pos(518,15.0625,0));
                check(PilotChart.sight(eye,mc.player.getLookAngle())==ship,"bearing "+ship.title());
            });
        }
    }

    private void traders(CityFootpath way){
        var places=new java.util.HashSet<BlockPos>();
        var staff=new java.util.HashSet<BlockPos>();
        for(var a:OathholdPopulation.sampleAllPlannedCitizens())
            staff.add(new BlockPos(a.lx(),a.ly()-1,a.lz()));
        int n=0;
        for(var f:FishRow.SHOPS){
            int z=f.z,s=f.side;
            for(int j=0;j<f.levels;j++)for(int x=513;x<=528;x++)for(int v=z-6;v<=z+6;v++){
                if(j!=0 && x>519 && x<528)continue;
                int y=2+9*j;
                var b=at(x,y,v);
                if(!b.is(j==0?DARK_OAK_STAIRS:SPRUCE_STAIRS))continue;
                var p=new BlockPos(x,y-1,v).relative(b.getValue(StairBlock.FACING).getOpposite());
                way.steps(p.getX(),y-1,p.getZ());
                check(places.add(p),"shared merchant seat "+p);
                n++;
            }
            way.steps(537,1,z);
            var room=new CityFootpath(level,169,505,z-12,535,z+12);
            boolean bay=f==FishRow.PILOTS || f==FishRow.PRAYER;
            for(int[] leg:new int[][]{
                    {518,1,z+5*s,f==FishRow.PIGMENTS || f==FishRow.PILOTS?520:516,z+5*s},
                    {524,1,z-2,bay?528:525,z+(bay?3*s:s>0?-5:-2)},
                    {533,1,z-3,bay?528:526,z+(bay?4*s:s>0?-5:-2)},
                    {518,10,z,f==FishRow.WARDEN?518:517,z+(f==FishRow.WARDEN?-3:4*s)},
                    {517,19,z+1,517,z-4*s}}){
                int y=leg[1];
                if(y==19 && f.levels==2)continue;
                var post=new BlockPos(leg[0],y,leg[2]);
                var gap=new BlockPos(leg[3],y,leg[4]);
                check(staff.remove(post) && places.remove(gap),"unserved "+f+" "+post+" to "+gap);
                check(room.from(leg[0],y,leg[2]).steps(leg[3],y,leg[4])<=11,"long visit "+post);
            }
            check(room.from(518,1,z+s*5).steps(512,1,z)==11,"reach the ledger "+f);
        }
        check(n==172 && places.size()==128,"merchant houses "+n+" spare "+places.size());
        for(int s:new int[]{-1,1}){
            var hall=new CityFootpath(level,169,505,-14,530,14);
            check(hall.from(515,24,s*2).steps(519,24,-7)==(s<0?9:13),"The Dry Papers "+s);
        }
        System.out.println("FISH ROW 172 seats, 44 short walks, 10 readable ledgers and two clerks at The Dry Papers");
    }

    private void marlin(CityFootpath walk){
        var places=new java.util.HashSet<BlockPos>();
        for(int y:new int[]{2,3,10,11})for(int x=505;x<=535;x++)for(int z=36;z<=91;z++){
            var b=at(x,y,z);
            if(!b.is(OAK_STAIRS))continue;
            var approach=new BlockPos(x,y-1,z).relative(b.getValue(StairBlock.FACING).getOpposite());
            walk.steps(approach.getX(),approach.getY(),approach.getZ());
            check(places.add(approach),"shared foothold "+approach);
            check(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),"low ceiling "+x+" "+y+" "+z);
        }
        check(places.size()==69,"dining seats "+places.size());
        var inn=new CityFootpath(level,169,505,36,537,68);
        var market=new CityFootpath(level,169,505,73,531,91);
        // A separate place for each post, including the walk up the
        // side stair to the first booth. All positions are floors.
        for(var pair:new int[][]{
                {512,1,45,516,1,47},{513,1,42,516,1,44},{520,1,43,516,1,45},
                {521,1,54,519,1,56},{522,1,59,519,1,57},{525,1,66,526,2,57},
                {516,10,55,516,10,57},{521,10,51,527,10,49},{513,10,42,516,10,46},
                {526,10,62,527,10,58},{523,1,81,522,1,85},{524,1,85,521,1,85},
                {516,1,77,519,1,75},{519,9,78,516,9,75},{521,9,86,525,9,86},{528,9,84,525,9,87}}){
            var room=pair[2]<70?inn:market;
            var place=new BlockPos(pair[3],pair[4],pair[5]);
            check(places.remove(place),"no free seat by "+place);
            check(room.from(pair[0],pair[1],pair[2]).steps(pair[3],pair[4],pair[5])<=10,"distant table "+place);
        }
        check(at(510,13,56).is(WALL_BANNER.blue()) && at(510,11,56).is(CHISELED_BOOKSHELF),"chimney");
        walk.near(510,10,56);
        for(int z=86;z<=88;z++){
            check(at(513,10,z).is(SMOKER) && at(513,11,z).getValue(LayeredCauldronBlock.LEVEL)==89-z,"pots "+z);
            walk.steps(514,9,z);
        }
        check(at(527,6,78).is(WALL_BANNER.lightBlue()) && at(527,6,86).is(WALL_BANNER.lightBlue()),"soup flags");
        check(at(533,3,64).is(SEA_PICKLE) && at(515,3,46).is(SEA_PICKLE),"Len's pickles");
        System.out.println("MARLIN 69 chairs and dismounts, 16 separate approaches within ten steps, six pots");
    }

    private void use(int x,int y,int z,Direction front,int above,float pitch){
        var from=pos(x+front.getStepX(),y,z+front.getStepZ());
        float yaw=switch(front){case EAST->90;case SOUTH->180;case NORTH->0;default->-90;};
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.teleportTo(level,from.x,from.y,from.z,java.util.Set.of(),yaw,pitch,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(13);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(from)<.08,60);
        var target=BlockPos.containing(pos(x,y+above,z));
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(target),
            "expected "+target+", got "+mc.hitResult));
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void sit(String corner,int x,int y,int z,Direction face){
        use(x,y,z,face,0,47);
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
        float yaw=switch(face){case EAST->-77;case SOUTH->12;case NORTH->174;default->105;};
        client.runOnClient(mc->{mc.player.setYRot(yaw);mc.player.setXRot(9);});
        client.waitTicks(11);
        client.takeScreenshot(TestScreenshotOptions.of("build_quay_seated_"+corner).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(11);
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            check(!p.isPassenger() && p.onGround() && level.noCollision(p),"stand beside "+corner);
        });
    }

    private void shops(){
        var row=new java.util.ArrayList<>(FishRow.SHOPS);
        row.sort(java.util.Comparator.comparingInt(f->f.z));
        for(var f:row){
            String key=f.name().toLowerCase(java.util.Locale.ROOT);
            int z=f.z,s=f.side;
            view("trade_"+key,537,3.62,z,533,6.35,z);
            view("story_"+key,518,3.62,z,518,5.92,z+4*s);
            server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SURVIVAL));
            boolean ink=f==FishRow.PIGMENTS;
            use(f==FishRow.PILOTS?526:525,2,z-6*s,s>0?Direction.SOUTH:Direction.NORTH,ink?1:0,ink?26:47);
            var type=switch(f){
                case SMOKEHOUSE,KETTLES->SmokerMenu.class;
                case CUSTOMS,PILOTS->CartographyTableMenu.class;
                case OUTFITTERS,LINES->LoomMenu.class;
                case WARDEN,NAILS->SmithingMenu.class;
                case PIGMENTS->BrewingStandMenu.class;
                case PRAYER->CraftingMenu.class;
            };
            client.waitFor(mc->mc.gui.screen()!=null && type.isInstance(mc.player.containerMenu),60);
            client.runOnClient(mc->mc.gui.screen().onClose());
            client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
            if(f==FishRow.SMOKEHOUSE)sit("smoke",525,2,z-4,Direction.NORTH);
            if(f==FishRow.CUSTOMS)sit("cloth",528,20,z-2,Direction.WEST);
            if(f==FishRow.WARDEN)sit("watch",517,11,z-2,Direction.NORTH);
            server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
        }
    }

    private void visit(){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
        use(527,14,2,Direction.WEST,0,47);
        client.waitFor(mc->mc.gui.screen()!=null && mc.player.containerMenu instanceof CartographyTableMenu,60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
        sit("pilot",525,14,2,Direction.EAST);
        sit("council",522,25,-5,Direction.SOUTH);
        sit("receiving",513,2,7,Direction.SOUTH);
        sit("terrace",535,2,62,Direction.WEST);
        sit("booth",525,3,56,Direction.EAST);
        use(526,11,58,Direction.EAST,0,47);
        client.waitFor(mc->mc.gui.screen()!=null && mc.player.containerMenu instanceof CartographyTableMenu,60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
        sit("chart",528,11,58,Direction.WEST);
        use(513,10,86,Direction.EAST,0,59);
        client.waitFor(mc->mc.gui.screen()!=null && mc.player.containerMenu instanceof SmokerMenu,60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
        server(()->level.getServer().getPlayerList().getPlayers().getFirst()
            .setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BUCKET)));
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.BUCKET),60);
        use(513,10,86,Direction.EAST,1,9);
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.WATER_BUCKET),60);
        server(()->check(at(513,11,86).is(CAULDRON),"empty third pot"));
        use(513,10,86,Direction.EAST,1,9);
        client.waitFor(mc->mc.player.getMainHandItem().is(Items.BUCKET),60);
        server(()->{
            check(at(513,11,86).getValue(LayeredCauldronBlock.LEVEL)==3,"refill third pot");
            level.getServer().getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        });
        sit("lookout",526,10,87,Direction.WEST);
        server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
    }

    @Override protected void record(){
        place("quay",493,-225,649,225,this::basin);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        server(this::routes);
        view("arrival",577,11,0,517,17,0);
        loaded(518,1,0);
        view("admiralty",588,14,15,518,24,1);
        view("navy",571,8,-6,520,20,0);
        view("corner",570,24,59,515,20,6);
        view("gold",550,28,3,530,34,1);
        view("inland",464,11,-4,519,18,0);
        view("entrance",545,4,2,513,6,1);
        view("low",528,4,-1,502,5,-1);
        view("customs",513,4,-11,519,5,7);
        view("rising",509,6,18,524,14,16);
        view("chart",527,18,-2,516,15,0);
        view("map",520,21,4,517,14,0);
        fleet();
        view("reader",513,15.62,6,509,15.47,3);
        view("witness",512,26.62,-4,518,26.53,-4);
        view("dinner",509,27,0,524,26,1);
        view("admiral",520,27,9,518,27,-9);
        view("guild",549,4,2,536,4,-2);
        view("waterfront",578,6,41,524,11,74);
        view("tavern",573,12,49,520,16,54);
        view("fish",550,20,49,525,24,55);
        view("bench",539,4,49,526,5,53);
        view("salt",538,3.62,63,533,3.16,64);
        view("steward",518,3.62,55,515,3.2,46);
        view("booth",526,4.62,52,527,4.12,56);
        view("plates",525,3.62,51,524,3.12,48);
        view("oven",525,4,51,511,4,43);
        view("common",520,4,40,519,5,60);
        view("bed",513,13,55,509,13,60);
        view("fire",525,14,54,509,12,51);
        view("strip",514,12.62,55,510,12.82,56);
        view("steam",532,3.62,85,526,4.41,82);
        view("pass",518,3.62,85,521,3.11,86);
        view("third",516,11.62,84.5,513,11.72,86);
        view("ladle",527,11.62,83,524,11.14,87);
        visit();
        view("cook",532,4,83,518,5,82);
        view("old",520,12,82,760,13,-26);
        view("lookout",562,8,89,514,10,81);
        view("pot",514,12,78,545,11,87);
        view("street",548,5,110,542,6,42);
        view("north",575,12,-42,521,16,-71);
        view("silk",549,5,-25,534,8,-74);
        view("market",552,4,-51,540,7,-70);
        view("ice",548,4,-34,543,4,-32);
        view("red",549,5,31,543,5,33);
        view("catch",547,5,-30,543,5,-33);
        view("landing",534,4,-67,509,4,-70);
        view("top",524,22,-70,507,21,-68);
        view("desk",516,21,-65,519,21,-74);
        view("private",513,21,-68,509,22,-68);
        view("dye",523,14,-152,515,14,-143);
        shops();
        view("custom",563,17,-111,517,14,-65);
        view("lamps",542,4,-106,548,4,-75);
        view("edge",572,6,-195,516,17,-165);
        view("cloth",548,6,-193,527,8,-149);
        view("northgate",547,6,-216,530,10,-189);
        view("wharf",603,38,-132,531,12,-78);
        time(18000);
        view("color",547,6,-188,536,6,-171);
        view("night",548,7,-43,538,5,-88);
        view("haze",580,17,-14,512,22,4);
        view("streetlamp",549,4,-9,539,6,72);
        view("pub",551,5,50,523,12,53);
        view("firelight",524,5,55,509,5,44);
        view("clothes",557,8,163,515,14,157);
        view("south",569,18,219,518,17,172);
    }
}
