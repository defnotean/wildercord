package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.*;
import static java.lang.Math.*;

public final class GarthWalkTest extends ANewDay {
    private void beds(){
        for(int u:new int[]{-16,-14,14,16})for(int x:new int[]{91,92})
            check(at(x,1,-580+u).is(net.minecraft.tags.BlockTags.BEDS),"folding bed "+u);
        for(int u=-35;u<=-27;u++)for(int x=89;x<=93;x++){
            if(x==93 && (u==-35 || u==-27))continue;
            check(at(x,1,-580+u).is(WATER),"pool "+u+" "+x);
        }
        for(int u=-37;u<=-25;u++){
            check(at(87,1,-580+u).getFluidState().isEmpty(),"spilled "+u);
        }
        book(87,1,-571,3);
        book(-87,1,-589,3);
        book(88,1,-548,2);
        book(-89,1,-553,2);
        int n=0;
        for(int s:new int[]{-1,1}){
            var road=new CityFootpath(level,169,s>0?68:-97,-622,s>0?97:-68,-536).from(85*s,0,-580);
            for(int z=-619;z<=-541;z++)for(int x=84;x<=86;x++)road.steps(s*x,0,z);
            road.near(s*87,0,-580+s*9);
            road.near(s*87,0,-580+s*4);
            if(s>0){
                for(int u:new int[]{-16,-14,14,16})road.steps(90,0,-580+u);
                road.near(88,0,-548);
                road.near(88,0,-549);
                road.near(82,0,-605);
            }else road.near(-89,0,-553);
            var top=new CityFootpath(level,169,s>0?85:-95,-600,s>0?95:-85,-560).from(s*89,6,-580);
            road.steps(s*93,0,-580+s*9);
            top.steps(s*93,6,-580+s*9);
            for(int y=1;y<=7;y++)check(at(s*93,y,-580+10*s).is(LADDER),"ladder "+s+" "+y);
            for(var m:OathholdPopulation.sampleAllPlannedCitizens()){
                if(m.lx()*s<76 || m.lx()*s>95 || abs(m.lz()+580)>40)continue;
                var path=m.ly()==7?top:road;
                path.steps(m.lx(),m.ly()-1,m.lz());
                n++;
            }
        }
        check(n==24,"hours "+n);
        System.out.println("GARTH two long walks, 4 patient beds, 2 galleries, 24 work places, 4 books and 6 counters");
    }
    private void arcade(){
        var p=new CityFootpath(level,169,74,-620,95,-601).from(85,0,-605);
        for(int z=-619;z<=-602;z++)p.steps(80,0,z);
        for(int x=79;x<=86;x++)if(x!=82)p.steps(x,0,-605);
        for(int z=-607;z<=-605;z++){
            p.steps(79,0,z);
            check(at(78,1,z).is(CHERRY_STAIRS),"window bench "+z);
        }
        var origin=new BlockPos(0,169,-580);
        check(WashCourt.strung(level,origin),"both pegs in place");
        check(at(82,1,-605).is(GILDED_BLACKSTONE),"reserve");
        check(at(93,2,-611).is(WATER_CAULDRON) && at(93,3,-611).is(GOLD_BLOCK),"water spout");
        for(int x:new int[]{80,84}){
            var from=pos(x,2.62,-605);
            var to=pos(82,1.5,-605);
            var hit=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,user()));
            check(hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().equals(new BlockPos(82,170,-605)),
                "reserve obstructed from "+x+" by "+hit.getBlockPos());
        }
    }

    private void pear(){
        var origin=new BlockPos(0,169,-580);
        server(()->{
            var walk=new CityFootpath(level,169,74,-559,94,-540).from(85,0,-550);
            for(int z=-557;z<=-543;z++)walk.steps(76,0,z);
            walk.steps(78,0,-550);
            walk.steps(87,0,-549);
            walk.steps(87,0,-548);
            check(FrostPear.hooks(level,origin)==7,"three honey pegs");
            for(var b:FrostPear.BOUGHS){
                var peg=b.hook(origin);
                var ray=level.clip(new ClipContext(pos(85,2.62,-550),Vec3.atBottomCenterOf(peg).add(0,-1,0),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,user()));
                check(ray.getType()==HitResult.Type.MISS,"honey cord blocked at "+ray.getBlockPos());
            }
        });
        client.waitFor(mc->FrostPear.hooks(mc.level,origin)==7,80);
        view("pear",88.264,2.62,-546.73,77.89,5.534,-550.17);
        view("jars",85,2.62,-550,78.116,4.293,-550);
        view("knot",81.68,2.62,-551.566,78.081,3.884,-550.173);

        // Remove the middle hook only in the disposable scene. Restore
        // the original oriented timber before visiting the other rooms.
        var hook=FrostPear.BOUGHS.get(1).hook(origin);
        var old=world.getServer().computeOnServer(s->level.getBlockState(hook));
        server(()->level.setBlock(hook,AIR.defaultBlockState(),2));
        try{
            client.waitFor(mc->FrostPear.hooks(mc.level,origin)==5,60);
            view("released",85,2.62,-550,78.116,4.293,-550);
        }finally{
            server(()->level.setBlock(hook,old,2));
        }
        client.waitFor(mc->FrostPear.hooks(mc.level,origin)==7,60);
    }

    private void collectFleece(){
        var pad=new BlockPos(82,170,-605);
        server(()->{
            var p=user();
            var bag=p.getInventory();
            bag.setSelectedSlot(8);
            if(!bag.getItem(8).isEmpty()){
                int slot=bag.getFreeSlot();
                check(slot>=0 && slot!=8,"free hand for wool");
                bag.setItem(slot,bag.removeItem(8,bag.getItem(8).getCount()));
            }
            var west=pos(80,1,-605);
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,west.x,west.y,west.z,Set.of(),-90,29,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitFor(mc->mc.player.onGround() && mc.player.getMainHandItem().isEmpty()
            && mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pad),99);
        client.takeScreenshot(TestScreenshotOptions.of("garth_fleece_before").disableCounterPrefix());
        var keys=client.getInput();
        try{keys.pressKey(o->o.keyUse);client.waitTicks(2);}
        finally{keys.releaseKey(o->o.keyUse);}
        client.waitFor(mc->(pages(mc.player)&FLEECE)!=0,80);
        client.waitTicks(7);
        client.takeScreenshot(TestScreenshotOptions.of("garth_fleece_after").disableCounterPrefix());
        server(()->{
            var p=user();
            check(p.getInventory().countItem(WOOL.white().asItem())==1,"one real pickup from west");
            p.setGameMode(GameType.SPECTATOR);
            System.out.println("GARTH collected the spare from the west through the client");
        });
    }

    private void wrong(){
        var p=user();
        var heirloom=new ItemStack(WOOL.white());
        heirloom.set(DataComponents.CUSTOM_NAME,Component.literal("Mum's shawl"));
        p.setItemInHand(InteractionHand.MAIN_HAND,heirloom);
        touch(87,1,-576,WEST);
        check(recordOfDay()==28 && !heirloom.isEmpty(),"family shawl");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        type(1);
        check(AbbeyLinen.count(recordOfDay())==0,"too early");
        touch(88,1,-549,WEST);
        touch(88,1,-549,WEST);
        check(p.getInventory().countItem(Items.HONEY_BOTTLE)==1,"jar of honey");
    }

    @Override protected void record(){
        harbour(true);
        time(2777);
        cloister();
        server(this::beds);
        server(this::arcade);
        view("garden",81,5.492,-545,84,5.13,-572);
        loaded(89,6,-580);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,90);
        view("walk",83.47,3.334,-550,86,4.792,-573);
        view("bees",87,2.975,-545,91,2.215,-549);
        view("apples",82,3.914,-543,88,4,-555);
        pear();
        view("turn",80.829,3.471,-559,84,4.366,-573);
        view("white",80.712,3.11,-562,78,3.19,-567);
        view("billow",76,3.329,-564,81,3.674,-566);
        view("first",76.5,3.255,-557,89,5.861,-572);
        view("back",80.46,3.417,-575,91,4.59,-582);
        view("baskets",83.665,2.764,-574.729,87,2.205,-576);
        view("stitch",85.149,2.873,-576.136,87,2.227,-576);
        view("blankets",83.11,3.136,-564,94,3.21,-565);
        view("patient",89.485,2.473,-565.11,93.615,2.911,-565);
        view("stove",84.231,2.549,-586.2,88,3.09,-589);
        view("broth",85.267,2.387,-589,88,2.918,-589);
        view("loft",90,8.383,-584,90,8.53,-571);
        view("yard",87,3.42,-602,92,2.62,-611);
        view("wash",84,3.21,-602,81.99,2.47,-605);
        view("arcade",85.45,2.65,-620.43,80.78,4.38,-609.73);
        view("sheets",80.09,2.59,-609.774,77.939,3.11,-613.66);
        view("pool",84.512,2.644,-610.393,94.784,5.341,-611);
        view("mark",86.273,2.588,-600.396,83.329,4.097,-606.236);
        view("bench",80.451,2.419,-605.057,78.137,1.629,-606.442);
        view("roofs",113,31.28,-530,81,6.248,-580);
        view("both",76,12.43,-623,74,8.71,-573);
        witness("Sen Bellis","sen",1);
        server(this::wrong);
        collectFleece();
        server(this::sew);
        client.waitFor(mc->(pages(mc.player)&MEND)!=0,96);
        view("patch",85.391,3.217,-576.565,87,2.133,-576.782);
        witness("Sen Bellis","mended",0);
        time(11860);
        view("dusk",84,4,-622,85,5,-574);
        view("cloister",-82.28,4.441,-546,-85,4.127,-570);
        loaded(-89,6,-580);
        // Look between the posts, at the turning wheel in the first bay.
        server(()->{
            var ray=level.clip(new ClipContext(pos(-86.24,2.62,-546.58),pos(-90.194,3.54,-547),
                ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,user()));
            check(ray.getType()==HitResult.Type.MISS,"press hidden by "+ray.getBlockPos());
        });
        view("machine",-86.24,2.62,-546.58,-91,2.83,-547);
        view("paper",-81.763,3.774,-558,-79,3.2,-566);
        view("gate",-80.74,3.857,-561,-88,5.151,-574);
        view("counters",-83.05,3.103,-582.739,-87,2.632,-584);
        view("marks",-85.17,2.197,-584,-87,1.856,-584);
        witness("Brother Cal","cal",0);
        server(()->{
            type(1);type(2);
            check(AbbeyLinen.count(recordOfDay())==0,"washed");
            type(1);type(0);
            check(AbbeyLinen.count(recordOfDay())==2,"two");
        });
        client.waitFor(mc->AbbeyLinen.count(pages(mc.player))==2,60);
        view("half",-85.48,2.079,-583.983,-87,1.865,-584);
        server(()->{
            type(2);type(2);
            check(recordOfDay()==(PROOF|MEND|FLEECE|PATCH|WAKE|CALL),"printed");
            check(user().getInventory().countItem(Items.EXPERIENCE_BOTTLE)==7,"paid once");
            System.out.println("GARTH stamped, sewn, issue of honey and wool, protected the shawl");
        });
        time(14511);
        view("oak",-84.32,3.451,-608,-88,4.767,-614);
        view("night",-82,4,-604,-89,5,-583);
        witness("Brother Cal","sorry",1);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var first=save.open()){
            world=first;
            client.waitTicks(47);
            world.getServer().runOnServer(h->{
                level=h.overworld();
                check(recordOfDay()==(PROOF|MEND|FLEECE|PATCH|WAKE|CALL),"saved press");
                check(FolkTalk.book(user()).find("dawn/CAL")==3 && FolkTalk.book(user()).find("dawn/SEN")==3,"conversations");
            });
            witness("Brother Cal","return",2);
            server(()->{
                touch(88,1,-549,WEST);
                check(user().getInventory().countItem(Items.HONEY_BOTTLE)==1,"honey today");
            });
            world.getServer().runCommand("time add 24000");
            server(()->{
                touch(88,1,-549,WEST);
                check(user().getInventory().countItem(Items.HONEY_BOTTLE)==2,"honey tomorrow");
                System.out.println("GARTH record kept, conversation restored, honey available again");
            });
        }
    }
}
