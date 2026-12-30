package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.network.Filterable;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.CatErrands.*;
import static dev.wildercord.world.sites.oathhold.CatInTheBasket.*;
import static dev.wildercord.world.sites.oathhold.NineLives.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.Blocks.*;

/** Extends the real walk to all eight suppers. A test deck and small
 * basin above the final district isolate the activities from shop and
 * ferry interactions. Transfers only position the camera at each start.
 * Uses actual input, containers and stats, never progress setters. */
public final class EightBasketsTest extends BasketWalkTest {
    private BlockPos origin;
    private BlockPos tile(int x,int z){return origin.offset(x,0,z);}
    private void deck(){
        time(6100);
        world.getServer().runCommand("weather clear");
        server(()->{
            origin=new BlockPos(lane.x(),228,lane.z()-13);
            for(int x=-6;x<=11;x++)for(int z=-6;z<=37;z++){
                var floor=tile(x,z).below();
                level.setBlock(floor,SPRUCE_PLANKS.defaultBlockState(),2);
                if(x>=5 && x<=9 && z>=-3 && z<=30)
                    level.setBlock(floor.below(),SPRUCE_PLANKS.defaultBlockState(),2);
            }
            for(int x=5;x<=9;x++)for(int z=-3;z<=30;z++)
                level.setBlock(tile(x,z).below(),WATER.defaultBlockState(),2);
            level.setBlock(tile(-3,3),BELL.defaultBlockState().setValue(BellBlock.FACING,Direction.NORTH),2);
            level.setBlock(tile(0,0),OAK_PRESSURE_PLATE.defaultBlockState(),2);
            var stand=tile(-3,11);
            level.setBlock(stand,LECTERN.defaultBlockState(),2);
            var book=new ItemStack(Items.WRITABLE_BOOK);
            book.set(DataComponents.WRITABLE_BOOK_CONTENT,new WritableBookContent(List.of(
                Filterable.passThrough("Cats of the outer bank"),Filterable.passThrough("Translator and assistant"))));
            check(LecternBlock.tryPlaceBook(user(),level,stand,level.getBlockState(stand),book),"book stand");
            level.setBlock(tile(-3,21).below(),FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7),2);
            user().setGameMode(GameType.SURVIVAL);
        });
        // Selecting a hotbar slot on the server alone leaves the client
        // holding another item. Use the same selected slot on both ends
        // before putting anything in the hand for these walks.
        client.runOnClient(mc->{
            mc.player.getInventory().setSelectedSlot(1);
            mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(1));
        });
        world.getServer().waitFor(s->user().getInventory().getSelectedSlot()==1,60);
    }
    private void start(CatInTheBasket cat,int x,int z,float pitch,ItemStack hand){
        server(()->{
            var p=user();var at=Vec3.atBottomCenterOf(tile(x,z));
            p.teleportTo(level,at.x,at.y,at.z,Set.of(),0,pitch,false);
            p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
            p.setItemInHand(MAIN_HAND,hand);
            p.inventoryMenu.sendAllDataToRemote();
            check(outings(p,cat)==0,"unearned walk "+cat);
        });
        client.waitFor(mc->mc.player.getInventory().getSelectedSlot()==1 &&
            (hand.isEmpty()?mc.player.getMainHandItem().isEmpty():mc.player.getMainHandItem().is(hand.getItem())),80);
        client.waitTicks(9);
        call(cat.key());
        client.waitFor(mc->pet(mc.player)==cat && cue(mc.player)==0,91);
        client.waitTicks(7);
    }
    private void use(BlockPos place,Direction face,double y){
        var at=Vec3.atBottomCenterOf(place).add(0,y,face==Direction.NORTH?-.4:0);
        var hit=new BlockHitResult(at,face,place,false);
        client.runOnClient(mc->mc.gameMode.useItemOn(mc.player,MAIN_HAND,hit));
    }
    private void action(CatInTheBasket cat){
        world.getServer().waitFor(s->outings(user(),cat)==1,149);
        client.waitFor(mc->(cue(mc.player)&15)==(8|cat.ordinal()),74);
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        try{
            client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            client.waitTicks(9);
            picture("outing_"+cat.key());
        }finally{client.runOnClient(mc->mc.options.setCameraType(old));}
        server(()->{
            var p=user();
            check(pet(p)==cat && !helps(p,cat) && giftDay(p)==Long.MIN_VALUE,"unshared "+cat);
            System.out.println("CANAL "+cat+" first outing "+p.blockPosition()+" at "+level.getGameTime()+" pose "+cue(p));
        });
    }
    private void bells(){
        start(BOBBIN,-3,0,18,ItemStack.EMPTY);
        for(int k=1;k<=3;k++){
            use(tile(-3,3),Direction.NORTH,.51);
            client.waitTicks(12);
            if(k<3)server(()->check(outings(user(),BOBBIN)==0,"early beat"));
        }
        action(BOBBIN);
    }
    private void drink(){
        start(PITH,2,0,-16,new ItemStack(Items.HONEY_BOTTLE));
        int before=world.getServer().computeOnServer(s->{
            var p=user();
            p.getFoodData().setFoodLevel(12);
            p.inventoryMenu.sendAllDataToRemote();
            return p.getStats().getValue(Stats.ITEM_USED.get(Items.HONEY_BOTTLE));
        });
        client.waitFor(mc->mc.player.getFoodData().getFoodLevel()<20
            && mc.player.getMainHandItem().is(Items.HONEY_BOTTLE),80);
        var key=client.getInput();
        try{
            key.holdKey(o->o.keyUse);
            world.getServer().waitFor(s->user().isUsingItem()
                && user().getUseItem().is(Items.HONEY_BOTTLE),42);
            world.getServer().waitFor(s->user().getMainHandItem().is(Items.GLASS_BOTTLE)
                && user().getStats().getValue(Stats.ITEM_USED.get(Items.HONEY_BOTTLE))==before+1,82);
        }
        finally{key.releaseKey(o->o.keyUse);}
        action(PITH);
    }
    private void forward(int z){
        var key=client.getInput();
        try{
            key.holdKey(o->o.keyUp);
            client.waitFor(mc->mc.player.getZ()>origin.getZ()+z,255);
        }finally{key.releaseKey(o->o.keyUp);}
    }
    private void walk(){
        start(SPARK,2,0,6,ItemStack.EMPTY);
        forward(24);
        server(()->{
            var p=user();
            check(outings(p,SPARK)==0,"credited walker who hasn't stopped");
            System.out.println("CANAL steps "+p.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM)));
        });
        action(SPARK);
    }
    private void board(){
        start(PLUM,0,0,11,ItemStack.EMPTY);
        world.getServer().waitFor(s->level.getBlockState(tile(0,0)).getValue(BlockStateProperties.POWERED),59);
        forward(2);
        action(PLUM);
        server(()->check(!level.getBlockState(tile(0,0)).getValue(BlockStateProperties.POWERED),"no release"));
    }
    private void read(){
        start(MARGIN,-3,8,11,ItemStack.EMPTY);
        use(tile(-3,11),Direction.NORTH,.75);
        client.waitFor(mc->mc.player.containerMenu instanceof LecternMenu,86);
        client.waitTicks(12);
        client.runOnClient(mc->mc.gameMode.handleInventoryButtonClick(
            mc.player.containerMenu.containerId,LecternMenu.BUTTON_NEXT_PAGE));
        world.getServer().waitFor(s->user().containerMenu instanceof LecternMenu menu && menu.getPage()==1,71);
        world.getServer().waitFor(s->outings(user(),MARGIN)==1,112);
        client.runOnClient(mc->mc.player.closeContainer());
        action(MARGIN);
    }
    private void shadow(){
        start(KNOT,2,0,-22,new ItemStack(Items.FEATHER));
        var key=client.getInput();
        try{key.pressKey(o->o.keyDrop);client.waitTicks(1);}
        finally{key.releaseKey(o->o.keyDrop);}
        action(KNOT);
        server(()->check(!level.getEntitiesOfClass(ItemEntity.class,user().getBoundingBox().inflate(9),
            i->i.onGround() && i.getItem().is(Items.FEATHER)).isEmpty(),"Knot took the toy"));
    }
    private void wheat(){
        start(SORREL,-3,19,39,new ItemStack(Items.WHEAT_SEEDS));
        use(tile(-3,21).below(),Direction.UP,.9375);
        action(SORREL);
        server(()->check(level.getBlockState(tile(-3,21)).is(WHEAT),"missing crop"));
    }
    private void row(){
        start(SKIP,4,0,4,ItemStack.EMPTY);
        server(()->{
            var boat=EntityTypes.SPRUCE_BOAT.create(level,EntitySpawnReason.EVENT);
            boat.snapTo(Vec3.atBottomCenterOf(tile(7,0)).add(0,-.18,0),0,0);
            check(level.addFreshEntity(boat) && user().startRiding(boat,true,true),"unable to board");
        });
        client.waitFor(mc->mc.player.isPassenger(),76);
        client.waitTicks(17);
        forward(28);
        client.waitTicks(18);
        server(()->{
            var p=user();
            System.out.println("CANAL crossing "+p.position()+" cm "+p.getStats().getValue(Stats.CUSTOM.get(Stats.BOAT_ONE_CM)));
            check(outings(p,SKIP)==0,"reward while still afloat");
        });
        var key=client.getInput();
        try{key.holdKey(o->o.keyShift);client.waitFor(mc->!mc.player.isPassenger(),60);}
        finally{key.releaseKey(o->o.keyShift);}
        try{
            key.holdKey(o->o.keyUp);key.holdKey(o->o.keyJump);
            client.waitFor(mc->mc.player.getZ()>=origin.getZ()+31.25,83);
        }finally{key.releaseKey(o->o.keyJump);key.releaseKey(o->o.keyUp);}
        action(SKIP);
    }
    @Override protected void record(){
        super.record();
        deck();
        bells();drink();walk();board();read();shadow();wheat();row();
        server(()->{
            for(var a:ALL)check(outings(user(),a)==1,"missing "+a);
            check(trust(user())==255 && pet(user())==SKIP,"last passenger");
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && trust(mc.player)==255 && pet(mc.player)==SKIP,374);
            client.waitTicks(32);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                for(var a:ALL)check(outings(p,a)==1 && !helps(p,a),"walk after load "+a);
                check(cue(p)==0 && giftDay(p)==Long.MIN_VALUE,"pose persisted");
                check(p.level().getEntity(keeper) instanceof OathholdCitizen c &&
                    c.washer()==WashDay.ALL.get(lane.id()),"lost keeper");
            });
        }
    }
}
