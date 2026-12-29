package dev.wildercord.world.sites;

import dev.wildercord.town.Town;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class LanternWalkTest extends OathholdWalk {
    private int beds,far;
    private void sleep(CityFootpath map,int x,int y,int z){
        check(at(x,y,z).getBlock() instanceof BedBlock && at(x+1,y,z).getBlock() instanceof BedBlock,
            "bed pair "+x+","+y+","+z);
        far=Math.max(far,map.near(x,y-1,z));
        beds++;
    }

    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private void doors(){
        var way=new CityFootpath(level,169,30,91,79,151).from(55,0,150);
        for(int x:new int[]{42,54,66})sleep(way,x,6,120);
        sleep(way,68,6,110);
        sleep(way,71,11,98);
        for(int y:new int[]{11,17})for(int row:new int[]{-1,1})for(int x=40;x<=64;x+=8){
            if(x<64 || row>0)sleep(way,x,y,113+row*10);
        }
        check(beds==19,"all rooms");
        int cook=way.steps(50,0,118);
        hall(way);
        check(at(44,5,106).is(SPRUCE_PLANKS) && at(44,6,106).is(DARK_OAK_PLANKS),"upstairs lounge");
        check(at(54,1,132).is(Town.BOUNTY_BOARD),"bounties");
        way.near(54,0,132);
        book(48,1,117,3);
        way.near(48,0,117);
        check(at(43,3,97).is(CHEST) && at(43,4,97).isAir(),"inn stock");
        var guild=new CityFootpath(level,169,111,36,161,90).from(113,0,63);
        guild(guild);
        for(int z:new int[]{50,84}){
            check(at(136,1,z).is(OathholdContent.GUILD_REQUEST_BOARD),"guild board");
            guild.near(136,0,z);
        }
        book(150,1,63,4);
        guild.near(150,0,63);
        guild.near(148,0,76);
        check(at(148,1,76).is(CHEST) && at(148,2,76).isAir(),"treasury");
        int residents=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x>=116 && x<=156 && z>=43 && z<=87)guild.steps(x,who.ly()-1,z);
            else if(x>=36 && x<=75 && z>=96 && z<=149)way.steps(x,who.ly()-1,z);
            else continue;
            residents++;
        }
        check(residents==22,"posts");
        var a=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(115,-1,41),pos(158,20,89)));
        var b=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(34,-1,92),pos(76,22,152)));
        check(a.size()>=16 && b.size()>=6,"live posts "+a.size()+"+"+b.size());
        System.out.println("LANTERN HOUSE routes to 19 beds up to "+far+" blocks, cook "+cook+
            ", 2 books, 3 boards, gallery "+guild.steps(130,10,49)+", 22 positions, "+a.size()+"+"+b.size()+" people");
    }

    private void guild(CityFootpath map){
        var fronts=new java.util.HashSet<BlockPos>();
        for(int y:new int[]{1,11})for(int x=117;x<=155;x++)for(int z=45;z<=81;z++){
            var stair=at(x,y,z);
            if(!stair.is(DARK_OAK_STAIRS))continue;
            var front=stair.getValue(StairBlock.FACING).getOpposite();
            var foot=new BlockPos(x,y,z).relative(front);
            map.steps(foot.getX(),y-1,foot.getZ());
            check(fronts.add(foot),"shared guild place "+foot);
        }
        check(fronts.size()==46,"guild places "+fronts.size());
        var staff=new java.util.HashSet<BlockPos>();
        for(var p:OathholdPopulation.sampleAllPlannedCitizens())
            if(Math.abs(p.lx()-136)<=19 && Math.abs(p.lz()-63)<=19)
                staff.add(new BlockPos(p.lx()-136,p.ly(),p.lz()-63));
        // A separate, nearby opening for every worker, on the correct storey.
        for(var q:new int[][]{
                {0,1,-10,-5,-9},{-10,1,-11,-7,-9},{0,1,-11,-6,-9},{10,1,-11,7,-9},
                {-10,1,11,-7,9},{10,1,11,6,9},{0,1,11,-5,9},{-6,11,-14,-9,-15},
                {6,11,12,8,15},{-12,1,0,-9,-4},{12,1,0,9,-4},{-4,1,1,-7,4},{4,1,-2,7,-4}}){
            int y=q[1],u=136+q[3],v=63+q[4];
            var post=new BlockPos(q[0],y,q[2]);
            check(staff.remove(post) && fronts.remove(new BlockPos(u,y,v)),"missing break place "+post);
            var leg=new CityFootpath(level,169,117,45,155,81).from(136+q[0],y-1,63+q[2]);
            check(leg.steps(u,y-1,v)<=8,"long walk "+post);
        }
        check(staff.isEmpty(),"unseated guild workers "+staff);
        check(at(136,34,79).is(OCHRE_FROGLIGHT),"invoice light");
        var colours=new net.minecraft.world.level.block.Block[]{
            WOOL.yellow(),WOOL.blue(),WOOL.green(),WOOL.orange(),WOOL.magenta(),WOOL.red()};
        for(int i=0;i<6;i++)for(int x=3;x<=7;x++)
            check(at(136+(i%2==0?-x:x),17+i/2*6,80).is(colours[i]),"blanket "+i+" "+x);
    }

    private void hall(CityFootpath way){
        int count=0;
        for(int y:new int[]{1,6,11,17})for(int x=37;x<=73;x++)for(int z=97;z<=147;z++){
            var b=at(x,y,z);
            if(!b.is(SPRUCE_STAIRS))continue;
            var front=b.getValue(StairBlock.FACING).getOpposite();
            int u=x+front.getStepX(),v=z+front.getStepZ();
            way.steps(u,y-1,v);
            check(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),"low lamp at "+x+" "+y+" "+z);
            count++;
        }
        check(count==153,"usable inn places "+count);
        for(int x=39;x<=44;x++){
            check(at(x,9,102).getBlock() instanceof WallBannerBlock && at(x,9,101).isSolidRender(),
                "drying cloth "+x);
        }
        check(at(41,6,101).is(LOOM) && at(40,6,101).is(WATER_CAULDRON),"laundry");
        check(at(66,1,103).is(SPRUCE_PLANKS),"old stair support");
        way.steps(41,5,102);
        way.steps(61,0,104);
        way.near(64,0,126);
        way.near(65,0,126);
        // From each actual post there should be a nearby place
        // without leaving the building, crossing furniture or jumping.
        var room=new CityFootpath(level,169,37,97,73,129);
        var arbor=new CityFootpath(level,169,39,136,71,147);
        check(room.from(60,0,120).steps(64,0,122)<=8,"cook");
        check(room.from(56,0,108).steps(61,0,105)<=10,"chart table");
        check(room.from(46,5,112).steps(44,5,114)<=6,"upstairs lounge");
        check(room.from(64,5,114).steps(63,5,115)==2,"reading ledge");
        check(arbor.from(52,0,141).steps(48,0,140)<=6,"west pergola");
        check(arbor.from(60,0,142).steps(62,0,143)<=4,"east pergola");
    }

    private void touch(int x,int y,int z,Direction face){
        var from=pos(x+face.getStepX(),y,z+face.getStepZ());
        float angle=switch(face){case EAST->90;case WEST->-90;case SOUTH->180;default->0;};
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.teleportTo(level,from.x,from.y,from.z,java.util.Set.of(),angle,47,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(15);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(from)<.08,60);
        var target=BlockPos.containing(pos(x,y,z));
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(target),
            "approach to "+target+" hit "+mc.hitResult));
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void leaveMenu(Class<? extends AbstractContainerMenu> type){
        client.waitFor(mc->mc.gui.screen()!=null && type.isInstance(mc.player.containerMenu),60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
    }

    private void sit(String name,int x,int y,int z,Direction front,float look){
        touch(x,y,z,front);
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
        client.runOnClient(mc->{mc.player.setYRot(look);mc.player.setXRot(6);});
        client.waitTicks(12);
        client.takeScreenshot(TestScreenshotOptions.of("build_lantern_seat_"+name).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(12);
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            check(!p.isPassenger() && p.onGround() && level.noCollision(p),"leave "+name);
        });
    }

    private void visit(){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
        touch(62,1,104,Direction.WEST);
        leaveMenu(CartographyTableMenu.class);
        touch(41,6,101,Direction.SOUTH);
        leaveMenu(LoomMenu.class);
        sit("counter",45,1,119,Direction.SOUTH,15);
        sit("garden",61,1,139,Direction.EAST,-68);
        sit("crews",44,6,108,Direction.NORTH,159);
        sit("bureau",51,11,123,Direction.EAST,-103);
        sit("attic",57,17,112,Direction.SOUTH,-23);
        server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
        System.out.println("LANTERN HOUSE used charts and loom, reached 153 seats and left 5 benches safely");
    }

    private void study(){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
        touch(154,11,57,Direction.WEST);
        leaveMenu(LoomMenu.class);
        touch(154,11,69,Direction.WEST);
        leaveMenu(SmithingMenu.class);
        sit("weaver",152,11,57,Direction.EAST,-87);
        touch(146,11,47,Direction.SOUTH);
        leaveMenu(CartographyTableMenu.class);
        sit("copies",146,11,49,Direction.NORTH,169);
        sit("queue",129,1,55,Direction.NORTH,167);
        server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
        System.out.println("COPPER GUILD used charts, loom and smithing table, 46 seats, 13 short walks, 30 blankets");
    }

    @Override protected void record(){
        place("lantern",16,32,169,158,c->{
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(this::doors);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view("yard",49,13,155,55,14,125);
        loaded(55,16,130);
        view("tavern",55,16,161,55,15,124);
        view("canal",6,15,135,51,13,113);
        view("street",22,3,145,49,10,124);
        view("sign",15,8,113,30,12,124);
        view("bow",54,3,146,55,4,125);
        view("fire",50,3,113,44,2,104);
        view("pantry",64.88,2.62,101.42,50,2,96);
        view("common",55,3,125,55,4,108);
        view("bar",55,3,118,43,2,122);
        view("hearth",42.75,2.62,106.2,40,2.2,103);
        view("service",50.58,2.62,118.2,44,2.17,121);
        view("tunes",61.58,2.62,119.43,65,2.64,124);
        view("sheets",45.64,7.62,108.62,42,8.94,102);
        view("mending",46.67,7.62,101.77,41,7.82,102);
        view("east_lunch",59,2.62,142,66,2.1,138);
        view("west_lunch",51,2.62,142,44,2.31,144);
        view("study",48,8,106,43,7,107);
        view("rooms",46,8,117,40,7,122);
        view("stair",72,3,102,65,5,102);
        view("balcony",59,8,133,46,7,142);
        view("bed",41,13,108,39,12,102);
        visit();
        view("rooftop",74,42,148,50,14,115);
        view("guild",133,34,124,136,20,80);
        loaded(136,26,87);
        view("crest",139,20,106,136,23,82);
        view("approach",131,4,94,137,10,78);
        view("west",100,9,64,120,15,65);
        view("portal",133,3,88,135,6,61);
        view("hall",136,3,80,136,5,50);
        view("desk",131,3,60,126,2,51);
        view("upstairs",128,14,51,145,9,74);
        view("deeds",138,3,64,151,3,65);
        view("invoice",136,2.62,57,136,25,79.22);
        view("cloth",151,12.62,61,154,12.4,57);
        view("copies",141,12.62,51,146,12.22,47);
        study();
        view("sun",135,19,60,137,1,63);
        time(18000);
        view("shields",129,26,117,136,18,80);
        view("return",39,7,154,54,13,127);
        view("late_tea",59,2.62,142,66,2.1,138);
        view("flame",12,14,139,43,11,118);
    }
}
