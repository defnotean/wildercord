package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.town.Town;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadTrip.*;
import static dev.wildercord.folk.RoadHand.MILLER;

/** Seed existing adventure receipts just as LanternRegisterTest does.
 * Every new post, walk, sighting, payment and reply must actually happen. */
abstract class RoadReplyGallery extends BuildingGallery {
    protected Villager companion;
    protected WayfarerKeeper keeper;
    protected UUID original,clerk;
    protected BlockPos base;
    private boolean arrived;
    protected ServerPlayer guest(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    @Override protected int fieldOfView(){return 69;}

    @SuppressWarnings("unchecked")
    protected void bits(Class<?> owner,String field,int value){
        try{
            var key=Class.forName(owner.getName()+"$Data").getDeclaredField(field);
            key.setAccessible(true);
            guest().setAttached((AttachmentType<Integer>)key.get(null),value);
        }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
    }
    protected void seals(int sent,boolean other){
        bits(Daybreak.class,"BOOK",Daybreak.PAID|(other?Daybreak.OPEN:0));
        bits(FirstLaugh.class,"BOOK",FirstLaugh.GIFT|(other?FirstLaugh.WAVE:0));
        bits(PennyPost.class,"BOOK",PennyPost.PAID|(other?PennyPost.LOUD:0));
        bits(Sounding.class,"BOOK",Sounding.GIFT|(other?Sounding.DIVING:0));
        bits(BlueThread.class,"STORY",SevenStreets.KEEPSAKE|SevenStreets.MARRIED|(other?SevenStreets.PRIVATE:0));
        bits(FirstRain.class,"STORY",RainLog.CAN|(other?RainLog.HOME:0));
        bits(CrossingBook.class,"BOOK",other?CrossingBook.NAMED:CrossingBook.PRIVATE);
        bits(SeventhPane.class,"INK",SeventhPane.GLASS|0xffff|(other?SeventhPane.HEARTH:SeventhPane.TRAVELLER));
        bits(RiverNames.class,"CARD",0xf8888|(other?RiverNames.LIGHTS:RiverNames.RESCUE));
        bits(RunningSilk.class,"PAGES",45|SilkRoad.VOICE|(other?4096:2048));
        bits(RunningSilk.class,"SCARF",other?1:-1);
        bits(LanternRegister.class,"LETTERS",1024|sent);
        for(var s:LanternStory.ALL){
            var page=SealedStory.read(guest(),s);
            check(s.in(sent)?page!=null && page.other()==other:page==null,"wrong original ending "+s+" "+page);
        }
    }

    protected void prepare(){
        square("return mail",34);
        client.waitTicks(25);
        server(()->{
            base=BlockPos.containing(pos(-4,0,0));
            MILLER.place(level,new BoundingBox(base),base);
            companion=level.getEntitiesOfClass(Villager.class,new AABB(base),v->RoadHand.look(v)==MILLER).getFirst();
            original=companion.getUUID();
            keeper=Town.KEEPER.create(level,EntitySpawnReason.STRUCTURE);
            keeper.setRole(WayfarerKeeper.Role.COOK);
            var post=Vec3.atBottomCenterOf(base.east(13));
            keeper.snapTo(post.x,post.y,post.z,0,0);
            keeper.setPersistenceRequired();
            check(level.addFreshEntity(keeper),"second real post");
            clerk=keeper.getUUID();
            var p=guest();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            seals(LampBook.SENT,false);
            seals(LampBook.SENT,true);
            seals(0,false);
            bits(LanternRegister.class,"LETTERS",1025);
            bits(Daybreak.class,"BOOK",Daybreak.OPEN);
            check(SealedStory.read(p,LanternStory.DAWN)==null,"seal without a real ending");
            seals(0,false);
            face(companion);
            check(!RoadReplies.mayShow(companion,p),"unsealed letter offered");
        });
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(7);
    }

    protected void face(Mob person){
        var mid=person.position();
        var a=trip(person);
        var target=mid.add(0,1.12,0);
        int start=0;
        if(a!=null){
            var at=a.leg()==Leg.BACK?a.door():a.stop();
            start=(int)Math.round(Math.atan2(at.getX()+.5-mid.x,at.getZ()+.5-mid.z)*4/Math.PI)+2;
        }
        for(int r:new int[]{3,2})for(int i:new int[]{0,4,-1,1,-2,2,3,5}){
            double angle=(i+start)*Math.PI/4;
            var at=mid.add(r*Math.sin(angle),0,r*Math.cos(angle));
            if(!RoadSurvey.clear(level,BlockPos.containing(at)))continue;
            var p=guest();
            if(!level.noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))continue;
            var look=target.subtract(at.add(0,p.getEyeHeight(),0));
            p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),(float)Math.toDegrees(Math.atan2(-look.x,look.z)),
                    (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
            if(near(p,person))return;
        }
        throw new AssertionError("No view of "+person.position());
    }

    protected void follow(Leg leg,RoadTrail.@org.jspecify.annotations.Nullable Stage stage){
        arrived=false;
        for(int i=0;i<180 && !arrived;i++){
            server(()->{
                check(level.getEntity(original)==companion && companion.isAlive() && !companion.isNoAi(),"worker");
                var a=trip(companion);
                check(leg==null || a!=null && a.leg()!=Leg.BACK,"left before "+leg+" "+a);
                arrived=leg==null?a==null:a.leg()==leg && (stage==null || a.trail().orElseThrow().stage()==stage);
                if(guest().distanceToSqr(companion)>11 || !guest().hasLineOfSight(companion))face(companion);
            });
            if(!arrived)client.waitTicks(4);
        }
        server(()->{
            check(arrived,"failed to reach "+leg+" "+stage+" at "+companion.position()+" "+trip(companion));
            face(companion);
        });
    }

    protected void leave(){
        server(()->{
            var a=trip(companion);
            face(companion);
            if(a!=null && a.leg()!=Leg.BACK)check(stop(companion,guest()),"end outing");
        });
        follow(null,null);
    }

    protected void acquaintance(){
        server(()->{
            face(companion);
            check(start(companion,MILLER,guest(),Activity.WALK,false).equals("agreed"),"first walk");
        });
        follow(Leg.HERE,null);
        leave();
        server(()->check(RoadReplies.friend(companion,guest()),"no shared history"));
    }

    protected void speak(Mob person){
        server(()->{
            face(person);
            check(FolkTalk.greet(guest(),person),"talk");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(5);
    }
    protected void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"choice "+index);
    }
    protected void close(){key(InputConstants.KEY_ESCAPE);}
    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }
    protected void picture(String name){
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("road_reply_"+name).disableCounterPrefix());
    }
}
