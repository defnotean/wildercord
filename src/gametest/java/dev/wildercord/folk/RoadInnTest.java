package dev.wildercord.folk;

import dev.wildercord.cooking.Meals;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.travel.WayfarerInnPiece;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.COURIER;
import static dev.wildercord.folk.RoadTrail.*;
import static dev.wildercord.folk.RoadTrip.*;

public final class RoadInnTest extends BuildingGallery {
    private Villager courier;
    private WayfarerKeeper cook;
    private UUID runner,host;
    private BlockPos door;
    private boolean arrived,opened,stooped;
    private Vec3 last;
    private double distance;
    private int price;
    private long traded;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    @Override protected int fieldOfView(){return 69;}

    @Override protected void record(){
        mount("dinner",new WayfarerInnPiece(0,0,0,Direction.SOUTH),0);
        client.waitTicks(17);
        server(()->{
            var b=piece.getBoundingBox();
            var room=new AABB(b.minX(),b.minY(),b.minZ(),b.maxX()+2,b.maxY()+2,b.maxZ()+2);
            courier=level.getEntitiesOfClass(Villager.class,room,m->RoadHand.look(m)==COURIER).getFirst();
            cook=level.getEntitiesOfClass(WayfarerKeeper.class,room,m->m.role()==WayfarerKeeper.Role.COOK).getFirst();
            runner=courier.getUUID();
            host=cook.getUUID();
            door=BlockPos.containing(pos(11,1,6));
            check(level.getBlockState(door).getBlock() instanceof DoorBlock,"inn door "+door);
            var sill=BlockPos.containing(pos(11,1,7));
            check(level.getBlockState(sill).isAir() &&
                    level.getBlockState(sill.below()).is(net.minecraft.world.level.block.Blocks.WOOL.pick(
                        net.minecraft.world.item.DyeColor.RED)),"raised tread below the lintel");
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.getInventory().setItem(4,new ItemStack(Items.EMERALD,6));
            // Only the pair's earlier acquaintance is seeded. They must
            // find and enter a real populated building under their own AI.
            Life.remember(courier,p,TRIP,"road.courier.walk.eaves");
            Life.remember(p,courier,TRIP,"road.courier.walk.eaves");
            watch(courier,false);
            var answer=start(courier,COURIER,p,Activity.WALK,false,Stop.INN);
            check(answer.equals("agreed"),"inn route "+answer+" "+courier.position()+" to "+cook.position());
            var a=trip(courier);
            check(a.trail().orElseThrow().host().orElseThrow().equals(host),"different keeper");
            last=courier.position();
        });
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        follow(false);
        server(()->{
            check(opened && distance>4,"inn door or distance "+opened+" "+distance);
            var visitor=Life.identity(user());
            var stamped=Life.history(courier).last(visitor,TRIP);
            check(stamped.witness().equals(Life.identity(cook)),"missing host witness");
            check(Life.history(cook).last(Life.identity(courier),MET).witness().equals(visitor),
                    "keeper did not witness their arrival");
            watch(cook,true);
        });
        photo("welcome");
        server(()->{
            var p=user();
            check(p.distanceToSqr(cook)<=12 && p.hasLineOfSight(cook),"counter out of reach");
            cook.mobInteract(p,InteractionHand.MAIN_HAND);
            check(p.containerMenu instanceof MerchantMenu && cook.isTrading(),"missing keeper trades");
            var menu=(MerchantMenu)p.containerMenu;
            int row=-1;
            for(int i=0;i<cook.getOffers().size();i++){
                var offer=cook.getOffers().get(i);
                if(offer.getResult().is(Meals.MEALS.get("hearty_stew"))){
                    row=i;
                    price=offer.getCostA().getCount();
                    break;
                }
            }
            check(row>=0,"stew for sale");
            menu.setSelectionHint(row);
            menu.tryMoveItems(row);
            check(!menu.quickMoveStack(p,2).isEmpty(),"stew trade");
            traded=level.getGameTime();
        });
        // The appointment advances on the server every four ticks.
        // Eight client frames can finish before the merchant ticks once.
        for(int i=0;i<80 && !world.getServer().computeOnServer(s->level.getGameTime()>=traded+8);i+=2)
            client.waitTicks(2);
        server(()->{
            var p=user();
            check(level.getGameTime()>=traded+8 && cook.getTradingPlayer()==p
                && trip(courier).trail().orElseThrow().stage()==Stage.WAIT,"unable to leave the cook to trade "+
                trip(courier)+" old="+traded+" now="+level.getGameTime()+" trading="+cook.isTrading()+
                " from "+courier.position()+" guest "+p.position()+" cook "+cook.position());
            p.closeContainer();
            check(p.getInventory().countItem(Meals.MEALS.get("hearty_stew"))==1
                    && p.getInventory().countItem(Items.EMERALD)==6-price,"real purchase "+price);
            watch(courier,true);
        });
        follow(false);
        server(()->{
            String answer=RoadJourney.share(courier,user(),trip(courier),0);
            check(answer.equals("pour"),"stew "+answer);
        });
        client.waitTicks(21);
        photo("hearth");
        client.waitTicks(77);
        server(()->{
            var p=user();
            var memory=Life.history(courier).last(Life.identity(p),SHARED);
            check(memory!=null && memory.witness().equals(Life.identity(cook)),"the cook missed the meal");
            check(p.getInventory().countItem(Items.BOWL)==1 && p.getInventory().countItem(Meals.MEALS.get("hearty_stew"))==0,
                    "one shared purchase");
            // Recreate the old raised threshold in this test save only.
            var sill=BlockPos.containing(pos(11,1,7));
            level.setBlock(sill,net.minecraft.world.level.block.Blocks.CARPET.pick(
                net.minecraft.world.item.DyeColor.RED).defaultBlockState(),3);
            check(stop(courier,p),"finish");
        });
        follow(true);
        server(()->{
            check(courier.getZ()<door.getZ(),"still in the doorway "+courier.position()+" on "+door);
            check(stooped,"missed the old sill "+courier.position());
            check(!RoadSill.lowered(courier),"still stooping "+courier.position());
            check(!booked(user()) && !cook.isTrading() && RoadBook.of(user()).equals(RoadBook.EMPTY),
                "visit still booked");
        });
        System.out.println("ROAD INN same courier crossed real inn door, merchant paid "+price+
                ", cooked supper, three witnesses, home "+runner+" "+host);
    }

    private void follow(boolean returning){
        arrived=false;
        for(int i=0;i<(returning?728:182) && !arrived;i++){
            server(()->{
                var a=trip(courier);
                check(level.getEntity(runner)==courier && level.getEntity(host)==cook && !courier.isNoAi()
                        && !cook.isNoAi(),"actor replaced");
                check(returning || a!=null && a.leg()!=Leg.BACK,"early departure "+a);
                double step=courier.position().distanceTo(last);
                if(!returning)distance+=step;
                last=courier.position();
                if(level.getBlockState(door).getValue(DoorBlock.OPEN))opened=true;
                if(RoadSill.lowered(courier)){
                    check(returning,"unnecessary stoop on level ground");
                    stooped=true;
                }
                if(!user().hasLineOfSight(courier) || user().distanceToSqr(courier)>11.4)watch(courier,false);
                arrived=returning?a==null:a.trail().orElseThrow().stage()==Stage.VISIT;
                if(!returning && !arrived && a.trail().orElseThrow().stage()==Stage.WAIT)watch(courier,true);
            });
            if(!arrived)client.waitTicks(returning?1:4);
        }
        server(()->check(arrived,"failed to reach "+trip(courier)+" from "+courier.position()+
                " by "+user().position()+" with host "+cook.position()));
    }

    private void watch(Mob close,boolean both){
        var target=close.position().add(0,1.1,0);
        if(both)target=target.lerp((close==cook?courier:cook).position().add(0,1.1,0),.36);
        // Only stage the visitor, on free walkable tiles in the same room.
        // A walking courier can be half a block above the floor during
        // a jump. Find the visitor's support independently on either side
        // of the step. Keep the full body, distance and sight checks.
        for(int dy:new int[]{0,-1,1,-2})for(int n:new int[]{3,2,1}){
            var from=close.blockPosition().offset(0,dy,0);
            for(var tile:BlockPos.betweenClosed(from.offset(-n,0,-n),from.offset(n,0,n))){
                double y=RoadHand.feet(level,tile);
                var at=new Vec3(tile.getX()+.5,y,tile.getZ()+.5);
                double d=at.distanceToSqr(close.position());
                if(d<1.06 || d>11.6 || d<(n-.6)*(n-.6)
                        || !level.getBlockState(tile.below()).isFaceSturdy(level,tile.below(),Direction.UP))continue;
                var p=user();
                if(!level.noCollision(p,p.getBoundingBox().move(at.x-p.getX(),y-p.getY(),at.z-p.getZ())))continue;
                var eye=new Vec3(at.x,y+p.getEyeHeight(),at.z);
                if(!visible(eye,courier) || both && (!visible(eye,cook)
                        || courier.position().distanceToSqr(at)>13.8 || cook.position().distanceToSqr(at)>34))continue;
                var look=target.subtract(eye);
                p.teleportTo(level,at.x,y,at.z,Set.<Relative>of(),
                    (float)Math.toDegrees(Math.atan2(-look.x,look.z)),
                    (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
                if(p.hasLineOfSight(courier) && (!both || p.hasLineOfSight(cook) && p.distanceToSqr(cook)<42))return;
            }
        }
        throw new AssertionError("No safe view of "+close.position()+" to "+target+
            " from "+user().position()+" floor "+level.getBlockState(close.blockPosition().below())+
            " grounded "+close.onGround()+" host "+cook.position());
    }

    private boolean visible(Vec3 eye,Mob who){
        var sight=new net.minecraft.world.level.ClipContext(eye,who.getEyePosition(),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,user());
        return level.clip(sight).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private void photo(String label){
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.waitTicks(5);
        client.takeScreenshot(TestScreenshotOptions.of("road_inn_"+label).disableCounterPrefix());
    }
}
