package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.BedBlock;

import static net.minecraft.world.level.block.Blocks.*;

/** Walk all three stairs, read the account of the high tide in five
 * places and inspect both sides of the upper ring in the library. */
public final class CitadelWalkTest extends OathholdWalk {
    private void reading(int x,int y,int z,String term,int count){
        var block=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(block instanceof LecternBlockEntity,"lectern "+x+","+z);
        var book=((LecternBlockEntity)block).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(book!=null && book.pages().size()==count,"missing pages "+x+","+z);
        check(book.pages().stream().anyMatch(page->page.raw().getString().contains(term)),"missing "+term);
    }

    private void route(int x,int end){
        int h=0;
        for(int z=-28;z>=end;z--){
            if(at(x,h+1,z).getBlock() instanceof net.minecraft.world.level.block.StairBlock)h++;
            check(h<=16 && !at(x,h,z).isAir() && at(x,h+1,z).isAir() && at(x,h+2,z).isAir(),
                "route "+x+","+z+" height "+h);
            if(z< -51)check(h==16,"no paving "+x+","+z);
        }
    }

    private void verifyUpper(){
        for(int[] post:new int[][]{{-35,-57},{35,-57},{-119,-125}}){
            int x=post[0],z=post[1];
            check(!at(x,16,z).isAir() && at(x,17,z).isAir() && at(x,18,z).isAir(),
                "blocked esplanade post at "+x+","+z);
        }
        route(-132,-123);
        route(80,-111);
        route(150,-176);
        for(int x=-160;x<=-120;x+=8)for(int y:new int[]{17,26})for(int z=-172;z>=-173;z--){
            check(at(x,y,z).getBlock() instanceof BedBlock && at(x,y+1,z).isAir(),"bunk "+x+","+y+","+z);
        }
        for(int z=0;z<4;z++)for(int s:new int[]{-1,1}){
            check(at(-85+z*8+s,18,-184).is(TARGET),"straw butt");
        }
        for(int x:new int[]{-160,-104})check(at(x,17,-120).is(CHEST),"armoury");
        for(int x:new int[]{72,88})check(at(x,17,-124).is(CHEST),"archive");
        check(at(154,19,-181).is(CHEST),"choir");
        check(at(80,19,-124).is(ENCHANTING_TABLE),"table");
        check(at(150,132,-140).is(OCHRE_FROGLIGHT),"light over the belfry");
        check(at(141,17,-142).is(DARK_OAK_STAIRS),"choir stall");
        for(int x:new int[]{-1,1})for(int i=0;i<10;i++){
            check(at(80+18*x,17+i,-119-i).is(QUARTZ_STAIRS),"lower gallery");
            check(at(80+22*x,27+i,-129+i).is(QUARTZ_STAIRS),"upper gallery");
        }
        reading(-132,17,-124,"tilting rails",4);
        reading(80,17,-112,"second sun",4);
        reading(62,37,-115,"lantern windows",1);
        reading(98,37,-115,"east",1);
        reading(145,18,-178,"six hours",3);
        System.out.println("CITADEL 3 approaches, 12 beds, 5 chests, 8 targets, 4 flights, 13 pages at 5 lecterns");
    }

    private void benches(boolean west){
        int cx=west?-132:80,cz=west?-142:-124;
        var path=new CityFootpath(level,169,cx-34,cz-34,cx+34,cz+35).from(cx,16,cz+30);
        var free=new java.util.HashSet<BlockPos>();
        for(int y:west?new int[]{17,26}:new int[]{17,27,37}){
            for(int x=-28;x<=28;x++)for(int z=-24;z<=21;z++){
                if(west && Math.abs(x)>=21 && z>=0)continue;
                var b=at(cx+x,y,cz+z);
                if(!b.is(SPRUCE_STAIRS) && !b.is(DARK_OAK_STAIRS))continue;
                var face=b.getValue(StairBlock.FACING).getOpposite();
                var foot=new BlockPos(x+cx,y,z+cz).relative(face);
                path.steps(foot.getX(),y-1,foot.getZ());
                check(free.add(foot),"occupied approach "+foot);
            }
        }
        int count=free.size();
        check(count==(west?90:61),"table places "+count);
        if(west){
            for(int s:new int[]{-1,1}){
                path.near(cx+s*12,16,cz+24);
                path.near(cx+s*8,16,cz+26);
            }
            for(int x=-160;x<=-120;x+=8)for(int y:new int[]{16,25})path.steps(x,y,-171);
        }else{
            path.steps(80,36,-105);
            for(int x:new int[]{62,98})path.near(x,36,-115);
        }
        // One separate dismount per resident, reached entirely on their floor.
        var posts=new java.util.HashSet<BlockPos>();
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx()-cx)>30 || Math.abs(p.lz()-cz)>32 || p.ly()<17)continue;
            posts.add(new BlockPos(p.lx()-cx,p.ly(),p.lz()-cz));
        }
        int staff=posts.size();
        var pairs=west?new int[][]{
            {13,17,17,10,13},{-10,17,18,-10,13},{-5,17,-13,-8,-14},{5,17,-13,8,-14},
            {-5,17,10,-8,10},{5,17,10,8,10},{21,17,-24,24,-23},{26,17,-24,24,-22},
            {-28,17,-26,-26,-23},{-20,17,-26,-16,-23},{-12,17,-26,-9,-23},
            {-4,17,-26,-1,-23},{4,17,-26,9,-23},{12,17,-26,14,-23},
            {-28,26,-26,-26,-23},{-20,26,-26,-16,-23},{-12,26,-26,-9,-23},
            {-4,26,-26,-1,-23},{4,26,-26,9,-23},{12,26,-26,14,-23}
        }:new int[][]{{-4,17,6,-6,9},{4,17,-6,6,-9}};
        for(var pair:pairs){
            int x=cx+pair[0],y=pair[1]-1,z=cz+pair[2],tx=cx+pair[3],tz=cz+pair[4];
            check(posts.remove(new BlockPos(pair[0],y+1,pair[2])) && free.remove(new BlockPos(tx,y+1,tz)),
                "no table for "+x+" "+z);
            path.steps(x,y,z);
            var local=new CityFootpath(level,169,x-8,z-8,x+8,z+8).from(x,y,z);
            check(local.steps(tx,y,tz)<=8,"distant bench "+x+" "+z);
        }
        check(posts.isEmpty(),"no assigned places "+posts);
        System.out.println("CITADEL "+count+" walkable places for "+staff+" posts");
    }

    private ServerPlayer player(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void use(int x,int y,int z,Direction front){
        var spot=pos(x+front.getStepX(),y,z+front.getStepZ());
        server(()->{
            var p=player();
            // At one block away the chimney starts halfway along the
            // sightline. Aim at the face below it, not through the flue.
            p.teleportTo(level,spot.x,spot.y,spot.z,java.util.Set.of(),front.getOpposite().toYRot(),59,false);
            p.setGameMode(GameType.SURVIVAL);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(12);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(spot)<.08,60);
        var target=BlockPos.containing(pos(x,y,z));
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(target),
            "reach "+target+" from "+spot+" hit "+(mc.hitResult instanceof BlockHitResult block?block.getBlockPos():mc.hitResult)));
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
    }

    private void close(Class<? extends AbstractContainerMenu> type){
        client.waitFor(mc->mc.gui.screen()!=null && type.isInstance(mc.player.containerMenu),60);
        client.runOnClient(mc->mc.gui.screen().onClose());
        client.waitFor(mc->mc.gui.screen()==null && mc.player.containerMenu==mc.player.inventoryMenu,60);
    }

    private void sit(String name,int x,int y,int z,Direction front){
        use(x,y,z,front);
        client.waitFor(mc->mc.player.getVehicle() instanceof StreetSeat,60);
        client.runOnClient(mc->{mc.player.setYRot(front.toYRot()+12);mc.player.setXRot(8);});
        client.waitTicks(11);
        client.takeScreenshot(TestScreenshotOptions.of("build_citadel_seated_"+name).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(11);
        server(()->check(!player().isPassenger() && player().onGround() && level.noCollision(player()),"stood beside "+name));
    }

    private void mess(){
        server(()->player().getInventory().clearContent());
        use(-144,17,-118,Direction.EAST);
        close(SmokerMenu.class);
        use(-120,17,-118,Direction.WEST);
        close(BlastFurnaceMenu.class);
        sit("steward",-143,17,-129,Direction.EAST);
        sit("bunks",-147,26,-165,Direction.WEST);
        server(()->player().setGameMode(GameType.SPECTATOR));
    }

    private void charts(){
        use(87,17,-134,Direction.NORTH);
        close(CartographyTableMenu.class);
        sit("desk",87,17,-136,Direction.SOUTH);
        sit("gallery",88,27,-106,Direction.SOUTH);
        sit("sky",88,37,-106,Direction.SOUTH);
        server(()->player().setGameMode(GameType.SPECTATOR));
    }

    @Override protected void record(){
        place("citadel",-191,-215,191,2,this::highCity);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            verifyUpper();
            benches(true);
            benches(false);
        });
        view("west",-109,45,-12,-130,47,-107);
        loaded(-132,17,-124);
        view("standards",-132,34,-44,-132,46,-99);
        view("order",-122,21,-84,-135,36,-102);
        view("training",-56,37,-81,-77,18,-117);
        view("tilt",-79,19,-130,-73,20,-185);
        view("pillars",-132,27,-159,-132,36,-101);
        view("keep",-132,21,-111,-132,29,-162);
        view("loft",-153,29,-130,-119,30,-162);
        view("quarters",-124,19,-162,-143,19,-172);
        view("kitchen",-135,18.62,-112,-142,19,-117);
        view("intake",-128,18.62,-119,-121,18.8,-118);
        view("tables",-137,18.62,-127,-141,18.1,-136);
        view("watch",-150,27.62,-167,-143,27.4,-164);
        mess();
        view("circle",-74,81,-103,-74,16,-101);
        view("roof",-86,86,-32,-137,42,-131);
        view("east",115,54,-6,110,56,-114);
        loaded(80,19,-124);
        view("dome",103,43,-11,79,55,-109);
        view("porch",78,26,-52,80,43,-113);
        view("hoops",78,22,-60,94,34,-72);
        view("cherry",78,20,-58,62,21,-74);
        view("great_book",80,21,-107,80,26,-126);
        view("meridians",79,20,-117,80,45,-128);
        view("stacks",86,21,-121,105,27,-145);
        view("ground",92,20,-127,82,24,-120);
        view("study",97,39,-114,99,39,-122);
        view("atlas",80,40,-139,80,44,-124);
        view("copy",83,18.62,-122,89,18,-120);
        view("charts",84,28.62,-103,89,27.9,-104);
        view("sight",80,38.62,-105,96,38.5,-72);
        charts();
        view("belfry",134,60,0,150,70,-106);
        loaded(150,115,-140);
        view("west_front",150,38,-31,150,55,-88);
        view("portal",150,19,-67,150,38,-88);
        view("rose",150,51,-57,150,48,-88);
        view("vaults",150,20,-96,150,36,-164);
        view("loose_leaf",154,20,-125,138,26,-144);
        view("organ",150,21,-164,150,30,-187);
        view("reliquary",146,23,-177,149,42,-97);
        view("bells",118,109,-108,150,96,-139);
        time(18000);
        view("psalm",150,22,-149,150,33,-88);
        view("dusk",80,38.62,-105,96,38.5,-72);
        view("moon",81,24,-32,84,47,-107);
        view("ember",-132,25,-54,-132,44,-105);
    }
}
