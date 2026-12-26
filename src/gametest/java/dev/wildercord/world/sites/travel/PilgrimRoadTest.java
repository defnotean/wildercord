package dev.wildercord.world.sites.travel;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.RoadHand;
import dev.wildercord.town.WayfarerKeeper;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class PilgrimRoadTest extends BuildingGallery {
    @Override protected int spacing(){return 144;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?30:12;}

    private void block(int x,int y,int z,Block b){
        check(at(x,y,z).is(b),"wanted "+b+" at "+x+","+y+","+z+", found "+at(x,y,z));
    }

    private void open(int x,int y,int z){
        for(int i=0;i<2;i++){
            var state=at(x,y+i,z);
            check(state.getCollisionShape(level,net.minecraft.core.BlockPos.containing(pos(x,y+i,z))).isEmpty(),
                "blocked entrance "+x+","+y+","+z+" by "+state);
        }
    }

    @Override protected void record(){
        mount("wayfarerinn",new WayfarerInnPiece(0,0,0,SOUTH),0);
        server(()->{
            block(11,1,6,SPRUCE_DOOR);
            block(9,1,5,dev.wildercord.town.Town.BOUNTY_BOARD);
            block(8,1,8,LECTERN);
            block(11,11,8,LECTERN);
            block(16,1,16,CHEST);
            open(11,1,4);
            for(int i=0;i<5;i++){
                block(14,i+1,9+i,SPRUCE_STAIRS);
                open(14,i+2,9+i);
                block(8,i+6,15-i,SPRUCE_STAIRS);
                open(8,i+7,15-i);
            }
            open(14,6,14);
            open(8,11,10);
        });
        view("face",8,7,-22,11,10,12);
        view("shoulder",32,29,-17,11,10,12);
        view("return",-12,25,39,11,10,12);
        view("account",11,12.6,11,11,12,8);
        mount("cartographerhut",new CartographerHutPiece(0,0,0,WEST),0);
        server(()->{
            block(5,1,1,BIRCH_DOOR);
            block(2,1,8,CARTOGRAPHY_TABLE);
            block(7,1,5,LECTERN);
            block(5,1,8,CHEST);
            for(int y=1;y<=5;y++)block(2,y,7,LADDER);
        });
        view("face",2,7,-28,5,10,5);
        view("shoulder",25,28,-23,5,10,5);
        view("return",-17,25,31,5,10,5);
        view("balcony",4.7,6,7.5,5,6,1);
        mount("runelibrary",new RuneLibraryPiece(0,0,0,EAST),0);
        server(()->{
            block(7,1,1,DARK_OAK_DOOR);
            block(7,1,5,LECTERN);
            block(7,1,11,LECTERN);
            var nook=((RuneLibraryPiece)piece).nook();
            block(nook[0],1,nook[2],CHEST);
            open(4,1,6);
        });
        view("face",4,8,-29,7,11,7);
        view("shoulder",29,31,-23,7,11,7);
        view("return",-17,27,35,7,11,7);
        view("rose",7,4,13,7,10,1);
        mount("caravancamp",new CaravanCampPiece(0,0,0,NORTH),0);
        server(()->{
            block(4,3,4,CHEST);
            block(18,3,4,CHEST);
            block(11,1,9,CAMPFIRE);
            block(11,1,5,CARPET.orange());
            open(11,2,5);
        });
        view("face",8,3,-12,11,5,8);
        view("shoulder",23,16,-9,11,5,8);
        view("return",-2,14,24,11,5,8);
        view("camp",14,4,12,10,3,4);
        mount("brokenbridge",new BrokenBridgePiece(0,0,0,SOUTH),0);
        server(()->{
            for(int z=12;z<=13;z++)for(int x=6;x<=8;x++)open(x,1,z);
            block(12,1,21,CHEST);
            block(12,1,19,LECTERN);
            block(3,-2,9,LADDER);
            block(11,-2,15,LADDER);
        });
        view("face",-26,8,10,7,11,12);
        view("shoulder",38,26,-3,7,9,12);
        view("return",22,15,48,7,10,12);
        view("jump",7,5,8,7,0,14);
        mount("standingstones",new StandingStonesPiece(0,0,0,WEST),0);
        server(()->{
            block(10,1,10,LECTERN);
            block(10,-1,16,CHEST);
            block(10,0,16,COARSE_DIRT);
        });
        view("face",7,5,-17,10,8,10);
        view("shoulder",26,23,-13,10,8,10);
        view("return",-8,20,31,10,8,10);
        view("sky",10,2.6,5,10,10,13);
        mount("vowcircle",new VowCirclePiece(0,0,0,EAST),0);
        server(()->{
            block(9,1,9,LECTERN);
            block(9,1,11,CHEST);
            open(9,1,5);
        });
        view("face",6,5,-18,9,8,9);
        view("shoulder",25,23,-14,9,8,9);
        view("return",-9,20,30,9,8,9);
        view("aisle",9,2.4,0,9,5,9);
        mount("watchtower",new WatchtowerPiece(0,0,0,NORTH),0);
        server(()->{
            block(5,1,2,SPRUCE_DOOR);
            block(5,19,4,CAMPFIRE);
            for(int y=20;y<=30;y++)open(5,y,4);
            block(7,19,7,CHEST);
            block(3,19,7,LECTERN);
            for(int y=1;y<=18;y++)block(5,y,7,LADDER);
        });
        view("face",2,11,-36,5,14,5);
        view("shoulder",30,37,-29,5,14,5);
        view("return",-22,32,37,5,14,5);
        view("beacon",14,32,0,5,23,5);
        signal();
    }

    private Villager lookout;
    private net.minecraft.world.phys.Vec3 campSite;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private List<WayfarerKeeper> drivers(){
        return level.getEntitiesOfClass(WayfarerKeeper.class,user().getBoundingBox().inflate(60),
            e->e.role()==WayfarerKeeper.Role.CARAVANEER);
    }

    private void signal(){
        world.getServer().runCommand("gamerule spawn_wandering_traders true");
        server(()->{
            // Complete the high test platform out to both edges of
            // the possible camp. The gallery alone only pads 26 blocks.
            for(int x=-41;x<=51;x++)for(int z=-41;z<=51;z++)
                if(x< -26 || z< -26 || x>36 || z>36)
                    level.setBlock(BlockPos.containing(pos(x,0,z)),GRASS_BLOCK.defaultBlockState(),2);
            var people=level.getEntitiesOfClass(Villager.class,new AABB(pos(0,16,0),pos(10,25,10)),
                e->RoadHand.look(e)==RoadHand.LOOKOUT);
            check(people.size()==1,"lookout "+people.size());
            lookout=people.getFirst();
            lookout.setNoAi(true);
            var a=pos(6,19,6);
            lookout.snapTo(a.x,a.y,a.z,0,0);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            var at=pos(5,19,5);
            p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),180,8,false);
        });
        client.waitTicks(13);
        call("Light the campfire");
        server(()->{
            check(drivers().isEmpty(),"cold");
            var camp=BlockPos.containing(pos(5,19,4));
            var p=user();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FLINT_AND_STEEL));
            p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,
                new BlockHitResult(pos(5,19.5,4),Direction.UP,camp,false)));
            check(at(5,19,4).getValue(CampfireBlock.LIT),"struck flint");
        });
        client.waitTicks(4);
        call("Hear the bells");
        server(()->check(drivers().size()==1,"one caravan"));
        call("They saw this fire");
        server(()->{
            check(drivers().size()==1,"no second driver");
            var group=level.getEntitiesOfClass(net.minecraft.world.entity.animal.equine.TraderLlama.class,
                drivers().getFirst().getBoundingBox().inflate(12));
            campSite=drivers().getFirst().position();
            check(Math.abs(campSite.y-pos(5,1,5).y)<1.1,"feet on the plain "+campSite);
            check(group.size()==2,"pack "+group.size());
            System.out.println("WATCH FIRE cold, called, shared lock, two pack llamas");
            user().setGameMode(GameType.SPECTATOR);
        });
        view("smoke",-6,28,-7,5,26,5);
        // This piece faces NORTH.
        double x=campSite.x-pos(0,0,0).x;
        double z=pos(0,0,0).z-campSite.z;
        view("campers",x+4,4,z-7,x,2,z);
    }

    private void call(String reply){
        server(()->{
            user().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            check(FolkTalk.greet(user(),lookout),"watch greeted");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(4);
        key(InputConstants.KEY_1+1);
        String text=client.computeOnClient(mc->mc.gui.screen().getNarrationMessage().getString());
        check(text.contains(reply),"watch reply "+text);
        key(InputConstants.KEY_ESCAPE);
    }

    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }
}
