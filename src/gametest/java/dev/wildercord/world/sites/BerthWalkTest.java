package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Berth;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.StreetSeat;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

/** Both the rope town and the houses beyond the market are walkable
 * from the pier. Check every made bed and each planned workstation. */
public final class BerthWalkTest extends FleetWalk {
    private static final int[][] HOMES={
        {591,-241,2},{612,-241,1},{591,-274,2},{612,-274,2},{793,-241,2},{815,-241,1},{838,-242,2},{887,-241,2},
        {910,-241,1},{793,-274,1},{815,-274,2},{838,-274,2},{862,-274,1},{887,-274,2},{910,-274,2},
        {495,241,2},{518,241,1},{560,241,2},{582,241,1},{495,274,2},{518,274,2},{541,274,1},{563,274,2},
        {590,274,1},{612,274,2},{651,275,2},{674,275,1},{697,275,2},{720,275,2},{743,275,1},{766,275,2}
    };

    private void walk(boolean north){
        int last=north?924:785,sign=north?-1:1;
        var path=new CityFootpath(level,169,483,north?-288:210,last,north?-210:288).from(676,1,215*sign);
        int beds=0;
        for(var h:HOMES)if((h[1]<0)==north){
            path.steps(h[0],8,h[1]-10*sign);
            for(int i=-10;i<=10;i++)path.steps(h[0],0,h[1]+i);
            for(int j=1;j<=h[2];j++)for(int d:new int[]{-2,2}){
                int x=h[0]+d,z=h[1]+5*sign,y=j*8+1;
                check(at(x,y,z).is(net.minecraft.tags.BlockTags.BEDS)
                    && at(x,y,z+sign).is(net.minecraft.tags.BlockTags.BEDS),"bed "+x+" "+y+" "+z);
                path.near(x,y-1,z);
                beds++;
            }
        }
        check(beds==(north?50:52),"bunks "+beds);
        furniture(path,north);
        yards(path,north);
        int[][] books=north?new int[][]{{839,1,-245},{864,1,-239},{715,1,-247},{725,12,-274},{699,12,-234}}:
            new int[][]{{540,1,235},{695,1,279}};
        for(var b:books){
            book(b[0],b[1],b[2],2);
            path.near(b[0],b[1]-1,b[2]);
        }
        if(north){
            for(int z=-285;z<=-223;z++)for(int x:new int[]{670,712,754})path.steps(x,0,z);
            for(int x=645;x<=779;x++)path.steps(x,0,-254);
            for(int s:new int[]{-1,1})for(int e:new int[]{-1,1})for(int y=1;y<=11;y++)for(int u=-1;u<=1;u++)
                path.steps(712+e*(59-y),y,-254+s*20+u);
            int fish=level.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
                new AABB(pos(645,1,-284),pos(779,8,-221))).size();
            check(fish==16,"fresh catch "+fish);
            tally(path);
        }
        for(var h:HOMES)if((h[1]<0)==north){
            var loose=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new AABB(pos(h[0]-10,0,h[1]-14),pos(h[0]+10,28,h[1]+14)),
                e->e.getItem().getItem() instanceof net.minecraft.world.item.BlockItem b &&
                    b.getBlock() instanceof net.minecraft.world.level.block.FlowerBlock);
            check(loose.isEmpty(),"broken flower box at "+h[0]+" "+h[1]);
        }
        int n=0,steps=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(a.lx()<483 || a.lx()>last || a.lz()*sign<222 || a.lz()*sign>288)continue;
            steps=Math.max(steps,path.steps(a.lx(),a.ly()-1,a.lz()));
            n++;
        }
        check(n==(north?178:105),"posts "+n);
        var volume=new AABB(pos(481,0,north?-290:218),pos(last+2,26,north?-218:290));
        var workers=level.getEntitiesOfClass(OathholdCitizen.class,volume);
        check(workers.size()>=n,"staff "+workers.size());
        if(north){
            check(workers.stream().filter(a->a.atMarket()!=null).count()==66,"twelve stalls");
            check(workers.stream().filter(a->a.gateCrew()!=null).count()==12,"crew at the west entrance");
        }
        System.out.println("BERTH "+(north?"north":"south")+" jobs "+n+", stairs and walks up to "+steps+", beds "+beds);
    }


    private void yards(CityFootpath path,boolean north){
        for(int s:new int[]{-1,1}){
            int x=north?862+s*7:540+s*2,z=north?-248:245;
            var leg=new CityFootpath(level,169,x-10,z-10,x+10,z+10).from(x,0,z);
            int u=north?862+8*s:x,v=north?-244:243;
            check(leg.steps(u,0,v)<=(north?5:4),"riggers' walk "+x+" "+z);
            if(north){
                for(int k=-244;k<=-242;k++){
                    check(at(862+s*9,1,k).is(SPRUCE_STAIRS),"menders "+s+" "+k);
                    path.steps(u,0,k);
                }
                for(int k=-247;k<=-235;k++)path.steps(862+s*6,0,k);
                for(int k:new int[]{-245,-237})check(at(u,7,k).is(STRIPPED_SPRUCE_WOOD),"net hook");
                path.steps(862,0,-234);
            }else{
                for(int k=2;k<=3;k++){
                    check(at(540+s*k,1,244).is(SPRUCE_STAIRS),"rope bench "+s+" "+k);
                    path.steps(540+s*k,0,243);
                }
                check(at(540+s*3,1,237).is(LOOM) && at(540+s*3,2,237).isAir(),"bobbin");
                path.steps(540+s*3,0,236);
            }
        }
    }

    private void tally(CityFootpath path){
        var approaches=new java.util.HashSet<BlockPos>();
        for(int y:new int[]{1,12}){
            int seats=0;
            for(int x=651;x<=773;x++)for(int z=-277;z<=-231;z++){
                var stair=at(x,y,z);
                if(!stair.is(SPRUCE_STAIRS) || y==1 && Math.abs(x-712)==58)continue;
                var front=stair.getValue(StairBlock.FACING).getOpposite();
                var foot=new BlockPos(x,y,z).relative(front);
                path.steps(foot.getX(),y-1,foot.getZ());
                check(approaches.add(foot),"shared dismount "+foot);
                seats++;
            }
            check(seats==(y==1?52:54),"auction seats "+y+" "+seats);
        }
        var people=new java.util.HashSet<BlockPos>();
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            int d=Math.abs(p.lz()+254);
            if(p.lx()<645 || p.lx()>779 || d!=13 && d!=16 && d!=19)continue;
            people.add(new BlockPos(p.lx(),p.ly(),p.lz()));
        }
        // The ushers remain by their crossings. A clerk can get to the
        // tally bench and a seller can leave by the rear of the booth.
        for(int s:new int[]{-1,1}){
            for(int[] pair:new int[][]{
                {-55,13,-60,20},{-29,13,-31,21},{-14,13,-16,21},{14,13,12,21},{29,13,27,21},{55,13,60,20},
                {-55,16,-60,18},{-29,16,s<0?-28:-25,20},{-14,16,s<0?-14:-11,20},
                {14,16,s<0?15:12,20},{29,16,28,20},{55,16,60,18},
                {-39,19,-36,20},{3,19,8,20},{45,19,36,20}
            }){
                int x=712+pair[0],y=pair[1]==16?12:1,z=-254+s*pair[1],u=712+pair[2],v=-254+s*pair[3];
                check(people.remove(new BlockPos(x,y,z)) && approaches.remove(new BlockPos(u,y,v)),"no spot "+x+" "+z);
                var leg=new CityFootpath(level,169,x-12,z-12,x+12,z+12).from(x,y-1,z);
                check(leg.steps(u,y-1,v)<=12,"long walk "+x+" "+z);
            }
            for(int x:new int[]{657,683,698,726,741,767})path.steps(x,0,-254+s*16);
        }
        check(people.isEmpty(),"unserved staff "+people);
        System.out.println("HERRING 106 seats, 30 local approaches and all twelve rear doors");
    }

    private void furniture(CityFootpath walk,boolean north){
        int seats=0,signs=0,people=0;
        var city=new BlockPos(0,169,0);
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        for(var h:Berth.LOTS)if((h.z()<0)==north){
            check(h.intact(level,city),"sign support "+h);
            signs++;
            var from=pos(h.X(-3),2.62,h.Z(16));
            var badge=pos(h.X(-3)+h.turn()*.2,3.92,h.Z(12)+h.turn()*.14);
            var ray=level.clip(new ClipContext(from,badge,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,
                level.getServer().getPlayerList().getPlayers().getFirst()));
            check(ray.getType()==HitResult.Type.MISS,"blocked shop sign "+h+" by "+ray.getBlockPos()+" "+level.getBlockState(ray.getBlockPos())+" from "+from+" to "+badge);
            check(at(h.X(-7*h.side()),5,h.Z(-5)).getBlock() instanceof WallBannerBlock,"coat "+h);
            check(!at(h.X(6*h.side()),2,h.Z(7)).isAir(),"goods "+h);
            walk.steps(h.X(5*h.side()),0,h.Z(6));
            int n=0;
            var approach=new java.util.ArrayList<BlockPos>();
            for(int x=h.x()-7;x<=h.x()+7;x++)for(int z=h.z()-11;z<=h.z()+11;z++){
                for(int y=1;y<=1+h.rise()*8;y+=8){
                    var seat=at(x,y,z);
                    if(!seat.is(OAK_STAIRS))continue;
                    var front=seat.getValue(StairBlock.FACING).getOpposite();
                    var foot=new BlockPos(x,y-1,z).relative(front);
                    walk.steps(foot.getX(),foot.getY(),foot.getZ());
                    check(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),"low ceiling "+h);
                    approach.add(foot);
                    n++;
                }
            }
            check(n==6+2*h.rise(),"bench places "+n+" at "+h);
            seats+=n;
            var house=new CityFootpath(level,169,h.x()-7,h.z()-11,h.x()+7,h.z()+11);
            for(var a:posts){
                if(Math.abs(a.lx()-h.x())>7 || Math.abs(a.lz()-h.z())>10)continue;
                house.from(a.lx(),a.ly()-1,a.lz());
                int nearest=Integer.MAX_VALUE;
                for(var q:approach)if(q.getY()==a.ly()-1){
                    nearest=Math.min(nearest,house.steps(q.getX(),q.getY(),q.getZ()));
                }
                check(nearest<=11,"distant bench at "+a+" "+nearest);
                people++;
            }
        }
        check(seats==(north?140:148) && people==signs*4,"seat and post count "+seats+", "+people);
        System.out.println("BERTH "+seats+" seats, "+people+" nearby posts, "+signs+" sightlines");
    }

    private void badge(String name,int x,int z){
        int s=z<0?1:-1;
        view("sign_"+name,x-3*s,2.62,z+16*s,x-2.8*s,3.92,z+12*s);
        var anchor=BlockPos.containing(pos(x-3*s,5,z+12*s));
        client.waitFor(mc->mc.level.hasChunkAt(anchor) && mc.level.getBlockState(anchor).is(WOOL.white()) &&
            Playbill.watching(mc.player)!=null,100);
    }

    private void touch(int x,int y,int z,Direction face){
        var from=pos(x+face.getStepX(),y,z+face.getStepZ());
        float angle=switch(face){case EAST->90;case WEST->-90;case SOUTH->180;default->0;};
        useFrom(from,angle,47,BlockPos.containing(pos(x,y,z)));
    }

    private void useFrom(net.minecraft.world.phys.Vec3 from,float angle,float pitch,BlockPos target){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.teleportTo(level,from.x,from.y,from.z,java.util.Set.of(),angle,pitch,false);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(15);
        client.waitFor(mc->mc.player.onGround() && mc.player.position().distanceToSqr(from)<.08,60);
        client.runOnClient(mc->check(mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(target),
            "home approach to "+target+" hit "+mc.hitResult));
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
        client.takeScreenshot(TestScreenshotOptions.of("build_berth_seat_"+name).disableCounterPrefix());
        var keys=client.getInput();
        try{keys.holdKey(o->o.keyShift);client.waitTicks(6);}
        finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(12);
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            check(!p.isPassenger() && p.onGround() && level.noCollision(p),"leave "+name);
        });
    }

    private void visit(boolean north){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
        if(north){
            touch(726,1,-276,Direction.SOUTH);
            leaveMenu(SmokerMenu.class);
            sit("packers",728,1,-274,Direction.NORTH,178);
            touch(713,12,-275,Direction.SOUTH);
            leaveMenu(CartographyTableMenu.class);
            sit("copy",711,12,-273,Direction.NORTH,167);
            touch(855,1,-243,Direction.WEST);
            leaveMenu(LoomMenu.class);
            sit("menders",853,1,-243,Direction.EAST,-90);
            var bell=BlockPos.containing(pos(862,4,-237));
            useFrom(pos(862,1,-234),180,-32,bell);
            client.waitFor(mc->mc.level.getBlockEntity(bell) instanceof BellBlockEntity b && b.shaking,36);
            client.takeScreenshot(TestScreenshotOptions.of("build_berth_weighbell").disableCounterPrefix());
            touch(833,1,-235,Direction.NORTH);
            leaveMenu(LoomMenu.class);
            sit("red_house",833,1,-237,Direction.SOUTH,25);
            sit("mending",837,17,-240,Direction.WEST,94);
        }else{
            touch(537,1,237,Direction.NORTH);
            leaveMenu(LoomMenu.class);
            touch(538,1,242,Direction.SOUTH);
            leaveMenu(CraftingMenu.class);
            sit("twist",538,1,244,Direction.NORTH,160);
            touch(679,1,268,Direction.SOUTH);
            leaveMenu(CartographyTableMenu.class);
            sit("fisher",679,9,280,Direction.SOUTH,-16);
            sit("rail",676,9,264,Direction.SOUTH,21);
        }
        server(()->level.getServer().getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
    }

    @Override protected void record(){
        place("herring",482,-290,926,-177,this::basin);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        server(()->walk(true));
        view("first",711,37,-161,710,17,-250);
        loaded(712,0,-254);
        view("market",625,19,-198,703,21,-254);
        view("span",701,10,-203,678,11,-248);
        view("doors",712,4,-218,712,8,-249);
        view("cross",708,4,-237,712,9,-278);
        view("gate",628,7,-254,653,16,-254);
        view("auction",652,5,-254,721,14,-255);
        view("metal",674,5,-252,707,11,-252);
        view("marlin",690,8,-254,713,13,-254);
        view("table",699,4,-257,698,5,-266);
        view("gulls",756,4,-248,675,10,-250);
        view("upper",721,14,-238,743,17,-235);
        view("packers",725,2.62,-271,726,2.57,-276);
        view("gold_leaf",684,2.62,-237,683,2.41,-232);
        view("panes",711,13.62,-271,714,13.94,-275);
        view("knives",725,13.62,-271,725,14.8,-275);
        view("fromabove",700,15,-244,716,10,-260);
        view("window",706,18,-253,717,31,-253);
        view("end",783,8,-255,764,18,-254);
        view("net",836,9,-204,862,14,-247);
        view("village",887,29,-172,853,14,-246);
        view("rope",867,4,-236,861,19,-242);
        view("mending",850,2.62,-241,854,4.86,-241);
        view("corks",874,2.62,-241,870,4.86,-241);
        view("weighing",862,2.62,-233,862,4.2,-237);
        view("red",835,5,-220,837,13,-247);
        badge("fish",815,-241);
        badge("button",838,-242);
        view("through_glass",832,2.62,-232,832,2.32,-235);
        view("front_table",837.01,2.62,-237.7,832,2.06,-235);
        view("loft",841.1,18.62,-238,836,18,-239.6);
        visit(true);
        view("home",838,4,-234,834,3,-244);
        view("blue",842,10,-239,835,11,-245);
        view("sleep",839,18,-241,836,18,-249);
        view("lane",880,4,-254,824,9,-256);
        view("back",916,23,-261,829,14,-263);
        view("link",624,5,-215,591,8,-238);
        badge("scales",612,-274);
        badge("mortar",612,-241);
        badge("bread",591,-274);
        time(18000);
        view("rain",841,4,-216,859,14,-248);
        view("night",740,6,-254,708,13,-254);
        time(1800);
        place("riggers",482,177,793,290,this::basin);
        server(()->walk(false));
        view("front",555,11,186,545,14,250);
        view("wheel",542,5,220,539,11,241);
        view("three_parts",540,2.62,230,540,6.46,238);
        view("twine",539,2.62,234,537,2.52,237);
        view("riggers",540,2.62,248,542,2.57,242);
        view("corner",580,4,216,548,11,249);
        view("houses",538,6,257,573,11,259);
        badge("watch",495,274);
        badge("saw",563,274);
        badge("book",612,274);
        badge("hammer",697,275);
        view("workroom",674.43,10.62,276,679,10.28,281);
        view("balcony",672.45,10.62,265,676,10,264);
        visit(false);
        view("rear",654,4,261,717,11,269);
        view("across",648,40,161,691,16,253);
        view("above",698,61,222,674,9,263);
        view("quarter",581,57,163,590,10,252);
        time(18000);
        view("tar",607,7,198,556,12,247);
        view("lit",752,28,162,695,18,238);
    }
}
