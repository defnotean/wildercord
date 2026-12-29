package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.cooking.Meals;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.travel.WayfarerInnPiece;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.WayFavor.Phase.*;
import static dev.wildercord.folk.WayRole.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** A single real inn. The workers must find one another themselves,
 * trade from ordinary stock, and retain two distinct records on disk. */
public final class WayInnTest extends BuildingGallery {
    private WayfarerKeeper cook,emissary;
    private UUID kitchen,desk;
    private long after;
    private int price;
    private boolean ready;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    @Override protected int fieldOfView(){return 69;}

    private void until(BooleanSupplier condition,int ticks,String message){
        ready=false;
        for(int n=0;n<=ticks && !ready;n+=5){
            server(()->ready=condition.getAsBoolean());
            if(!ready)client.waitTicks(5);
        }
        server(()->check(ready,message+" "+cook.position()+" "+emissary.position()
                +" "+WayLife.current(cook,COOK)+" "+WayLife.current(emissary,EMISSARY)
                +" "+WayHall.story(cook)+" "+WayHall.story(emissary)));
    }

    @Override protected void record(){
        mount("inn friends",new WayfarerInnPiece(0,0,0,Direction.SOUTH),0);
        client.waitTicks(17);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        server(()->{
            var b=piece.getBoundingBox();
            var room=new AABB(b.minX(),b.minY(),b.minZ(),b.maxX()+2,b.maxY()+2,b.maxZ()+2);
            cook=level.getEntitiesOfClass(WayfarerKeeper.class,room,m->WayRole.of(m)==COOK).getFirst();
            emissary=level.getEntitiesOfClass(WayfarerKeeper.class,room,m->WayRole.of(m)==EMISSARY).getFirst();
            kitchen=cook.getUUID();
            desk=emissary.getUUID();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            p.getInventory().setItem(4,new ItemStack(Items.EMERALD,6));
            p.getInventory().setItem(5,new ItemStack(Items.PAPER,2));
            watch(cook,false);
            check(Math.floorDiv(level.getOverworldClockTime(),24000)%3==0,"expected the first inn day");
        });
        time(4400);
        until(()->WayHall.topic(cook)==WayHall.Pair.LETTER,1500,"no unprompted exchange");
        server(()->{
            watch(cook,true);
            check(WayHall.admit(cook,user(),false) && WayHall.story(cook)==null,
                "listening should not intervene");
        });
        client.waitTicks(8);
        photo("listen");
        server(()->check(FolkTalk.greet(user(),cook),"join"));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(5);
        pick(2);
        photo("letter");
        pick(0);
        server(()->{
            var scene=WayHall.story(cook);
            var listener=WayHall.story(emissary);
            check(scene!=null && listener!=null && scene.topic()==WayHall.Pair.LETTER && scene.first()
                    && scene.helped().equals(Life.identity(user())) && listener.helped().equals(scene.helped())
                    && scene.peer().equals(Life.identity(emissary)) && !scene.done(),"guest did not join "+scene);
            var memory=Life.history(cook).last(Life.identity(user()),CONFIDENCE);
            check(memory!=null && memory.witness().equals(Life.identity(emissary)),"wrong witness");
            check(WayHall.suggest(cook,user(),false)==null,"duplicate decision");
            check(RoadBook.of(user()).equals(RoadBook.EMPTY),"letters changed by a visit");
        });
        photo("reply");
        key(InputConstants.KEY_ESCAPE);
        until(()->!WayHall.involved(cook),440,"conversation never resumed");
        server(()->{
            var p=user();
            watch(cook,false);
            check(WayLife.choose(cook,COOK,p,DECLINED).equals("declined"),"decline");
            check(WayLife.choose(cook,COOK,p,PROMISED).equals("changed"),"asked immediately after refusal");
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            cook.mobInteract(p,InteractionHand.MAIN_HAND);
            check(cook.isTrading() && p.containerMenu instanceof MerchantMenu,"merchant screen");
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
            check(row>=0 && WayVendor.last(cook,COOK,p)==null,"stock before trade");
            menu.setSelectionHint(row);
            menu.tryMoveItems(row);
            check(!menu.quickMoveStack(p,2).isEmpty(),"stew trade");
            p.closeContainer();
            var receipt=WayVendor.last(cook,COOK,p);
            check(receipt!=null && receipt.item()==Meals.MEALS.get("hearty_stew") && receipt.kind().equals("bought")
                    && p.getInventory().countItem(receipt.item())==1 && p.getInventory().countItem(Items.EMERALD)==6-price,
                "real paid offer "+receipt);
        });
        client.waitTicks(8);
        server(()->{
            var p=user();
            watch(emissary,false);
            check(WayLife.choose(emissary,EMISSARY,p,PROMISED).equals("promised"),"promise");
            check(WayLife.choose(emissary,EMISSARY,p,SUPPLIED).equals("received"),"delivery");
            check(WayLife.choose(emissary,EMISSARY,p,SUPPLIED).equals("changed"),"second click");
            var stock=WayLife.stored(emissary);
            check(stock!=null && stock.is(Items.PAPER) && stock.getCount()==1
                    && p.getInventory().countItem(Items.PAPER)==1,"paid once");
            check(Knock.reserve(p,cook,2400),"reserve existing company");
            Knock.finish(p,emissary);
            check(!Knock.free(p,emissary),"other actor ended existing company");
            after=level.getOverworldClockTime()+24000;
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            world=next;
            client.waitTicks(30);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                cook=(WayfarerKeeper)level.getEntity(kitchen);
                emissary=(WayfarerKeeper)level.getEntity(desk);
                var p=user();
                check(cook!=null && emissary!=null && !cook.isNoAi() && !emissary.isNoAi(),"missing workers");
                check(WayLife.mine(cook,COOK,p).phase()==DECLINED && WayVendor.last(cook,COOK,p)!=null,
                        "lost refusal or trade");
                check(WayLife.mine(emissary,EMISSARY,p).phase()==SUPPLIED && WayLife.stored(emissary)!=null,
                        "missing actual paid paper");
                check(WayHall.story(cook).helped().equals(Life.identity(p)) && !WayHall.story(cook).done(),
                        "premature or lost letter");
                watch(emissary,false);
                check(Knock.reserve(p,cook,2400),"reserve through follow-up");
            });
            until(()->WayLife.mine(emissary,EMISSARY,user()).phase()==READY,900,"paper never put to use");
            server(()->{
                var p=user();
                watch(emissary,false);
                check(WayLife.stored(emissary)==null && p.getInventory().countItem(Items.PAPER)==1,"stock reappeared");
                check(!WayLife.welcome(level,emissary,EMISSARY,WayLife.mine(emissary,EMISSARY,p))
                        && Life.history(emissary).last(Life.identity(p),INVITED)==null,"crowded visitor");
                Knock.finish(p,cook);
                check(Knock.free(p,emissary),"worker lease");
                check(WayLife.choose(emissary,EMISSARY,p,CLOSED).equals("thanks"),"accept finished work");
                check(Life.toward(emissary,Life.identity(p)).warm(),"friendliness should reflect the promise");
                check(Life.history(emissary).last(Life.identity(p),KEPT)!=null,"kept promise forgotten");
                // Pick the next shared work shift, respecting both individual breaks.
                long end=after+22000;
                while(after<end && (!onDuty(cook,COOK) || !onDuty(emissary,EMISSARY)))after+=40;
                check(after<end,"missing shared shift");
                after-=level.getOverworldClockTime();
            });
            next.getServer().runCommand("time add "+after);
            until(()->WayHall.story(cook).done() && WayHall.story(emissary).done(),1160,"workday never came");
            server(()->{
                var p=user();
                watch(cook,false);
                check(WayHall.Pair.LETTER.line("after_a").equals(WayHall.news(cook,p))
                        && WayHall.Pair.LETTER.line("after_a").equals(WayHall.news(emissary,p)),"wrong result");
                check(WayLife.mine(cook,COOK,p).phase()==DECLINED,"visitor decline expired early");
                check(level.getEntity(kitchen)==cook && level.getEntity(desk)==emissary,"worker was replaced");
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
                check(FolkTalk.greet(p,cook),"revisit");
            });
            client.waitForScreen(ConversationScreen.class);
            client.waitTicks(5);
            pick(2);
            pick(2);
            photo("tomorrow");
            key(InputConstants.KEY_ESCAPE);
            System.out.println("WAY INN real pair letter A, trade "+price+", paid once, private decline, second day "+
                    kitchen+" "+desk);
        }
    }

    private boolean onDuty(Mob m,WayRole job){
        var plan=job.duty(Life.identity(m),after,Life.trait(m,Temperament.Trait.DISCIPLINE),
                Life.trait(m,Temperament.Trait.SOCIABILITY),false);
        return plan==Duty.CRAFT || plan==Duty.SETUP;
    }

    private void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"reply "+index);
    }

    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }

    private void watch(Mob close,boolean both){
        var target=close.position().add(0,1.1,0);
        if(both)target=target.lerp((close==cook?emissary:cook).position().add(0,1.1,0),.36);
        // Only stage the visitor, on free walkable tiles in the same room.
        for(int n:new int[]{3,2,1}){
            var from=close.blockPosition();
            for(var tile:BlockPos.betweenClosed(from.offset(-n,0,-n),from.offset(n,0,n))){
                var at=Vec3.atBottomCenterOf(tile);
                double d=at.distanceToSqr(close.position());
                if(d<1.06 || d>11.6 || d<(n-.6)*(n-.6)
                        || !level.getBlockState(tile.below()).isFaceSturdy(level,tile.below(),Direction.UP))continue;
                double y=RoadHand.feet(level,tile);
                var p=user();
                if(!level.noCollision(p,p.getBoundingBox().move(at.x-p.getX(),y-p.getY(),at.z-p.getZ())))continue;
                var eye=new Vec3(at.x,y+p.getEyeHeight(),at.z);
                if(!visible(eye,close) || both && (!visible(eye,emissary)
                        || emissary.position().distanceToSqr(at)>31 || cook.position().distanceToSqr(at)>31))continue;
                var look=target.subtract(eye);
                p.teleportTo(level,at.x,y,at.z,Set.<Relative>of(),
                    (float)Math.toDegrees(Math.atan2(-look.x,look.z)),
                    (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
                if(p.hasLineOfSight(close) && (!both || p.hasLineOfSight(emissary) && p.distanceToSqr(emissary)<=35))return;
            }
        }
        throw new AssertionError("No safe view from "+close.position()+" to "+target);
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
        client.takeScreenshot(TestScreenshotOptions.of("way_inn_"+label).disableCounterPrefix());
    }
}
