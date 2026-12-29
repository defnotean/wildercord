package dev.wildercord.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.wildlife.BrookOtterModel;
import dev.wildercord.client.wildlife.BrookOtterRenderer;
import dev.wildercord.folk.Life;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.wildlife.OtterRules.*;

/** Two swimmers start either side of glass. The same real visitor
 * feeds and invites them via mobInteract in one server tick. Only
 * removing the glass lets them approach. Movement, contact, delay,
 * relationship formation and interruption use production AI. The
 * pebble follow-up uses the client's actual swap key. */
public final class PawContactTest extends BuildingGallery {
    private ServerPlayer p;
    private BrookOtter east,west,third;
    private UUID a,b;
    private int eastId,westId;
    private long met;
    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 61;}

    private void stand(double x,double z,int pitch){
        p.teleportTo(level,x,169,z,Set.of(),0,pitch,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    private BrookOtter spawn(double x,double y,double z,float yaw){
        var pet=OtterContent.BROOK_OTTER.create(level,EntitySpawnReason.COMMAND);
        pet.snapTo(x,y,z,yaw,0);
        pet.setNoAi(true);pet.setNoGravity(true);
        check(level.addFreshEntity(pet),"spawn");
        return pet;
    }
    private void gate(boolean closed){
        for(int z=1;z<=6;z++)for(int y=167;y<=170;y++)
            level.setBlock(new BlockPos(0,y,z),(closed?Blocks.GLASS:y<=168?Blocks.WATER:Blocks.AIR).defaultBlockState(),2);
    }
    private void pool(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        for(int x=-7;x<=7;x++)for(int z=-3;z<=7;z++){
            boolean water=z>=1 && z<=6 && Math.abs(x)<=5;
            for(int y=166;y<=172;y++)level.setBlock(new BlockPos(x,y,z),
                    (y>168?Blocks.AIR:y>166 && water?Blocks.WATER:Blocks.STONE_BRICKS).defaultBlockState(),2);
        }
        gate(true);
        stand(.5,.1,42);
        east=spawn(2.45,168.47,2.1,116);
        west=spawn(-1.45,168.47,2.1,-127);
        a=east.getUUID();b=west.getUUID();
        eastId=east.getId();westId=west.getId();
    }
    private void invite(BrookOtter pet){
        pet.setNoGravity(false);pet.setNoAi(false);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COD));
        check(pet.mobInteract(p,InteractionHand.MAIN_HAND).consumesAction() && p.getMainHandItem().isEmpty(),"fed");
        check(pet.bank().visitor().equals(p.getUUID()),"trusted the feeder");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FLINT));
        p.setShiftKeyDown(true);
        try{
            check(pet.mobInteract(p,InteractionHand.MAIN_HAND).consumesAction(),"flint "+state());
        }finally{p.setShiftKeyDown(false);}
        check(p.getMainHandItem().is(Items.FLINT),"gesture spent the flint");
    }
    private String state(){
        return " east "+east.position()+"/"+east.pose()+" west "+west.position()+"/"+west.pose()+
                " yaw "+east.getYRot()+" "+west.getYRot()+" gap "+east.distanceTo(west)+
                " approach "+east.approaching()+" guest "+p.position();
    }
    private void until(BooleanSupplier check,int ticks,String label){
        for(int i=0;i<ticks;i++){
            if(world.getServer().computeOnServer(s->check.getAsBoolean()))return;
            client.waitTick();
        }
        throw new AssertionError(label+world.getServer().computeOnServer(s->state()));
    }
    private void shot(String name){
        client.takeScreenshot(TestScreenshotOptions.of("brook_"+name).disableCounterPrefix());
    }
    private Vec3 tip(Minecraft mc,int id){
        var h=(BrookOtter)mc.level.getEntity(id);
        var r=(BrookOtterRenderer)mc.getEntityRenderDispatcher().getRenderer(h);
        var state=r.createRenderState();
        r.extractRenderState(h,state,.5F);
        check(state.hold>.99 && state.onBack>.99,"unsettled client pose");
        var root=BrookOtterModel.createLayer().bakeRoot();
        var model=new BrookOtterModel(root);
        model.setupAnim(state);
        var body=root.getChild("body");
        var paw=body.getChild(state.reachRight?"front_left_leg":"front_right_leg");
        var stack=new PoseStack();
        body.translateAndRotate(stack);paw.translateAndRotate(stack);
        var xyz=stack.last().pose().transformPosition(new Vector3f(0,2f/16,0));
        var local=new Vec3(xyz.x,1.5-xyz.y,xyz.z).scale(BrookOtterRenderer.SIZE);
        return h.getPosition(.5F).add(local.yRot((float)Math.toRadians(-state.bodyRot)));
    }
    private void measure(){
        double gap=client.computeOnClient(mc->tip(mc,eastId).distanceTo(tip(mc,westId)));
        System.out.println("BROOK measured client paw gap "+gap);
        check(gap<.10,"separated rendered paws "+gap);
    }
    @Override protected void record(){
        square("otters",15);
        server(this::pool);
        client.waitTicks(8);
        server(()->{
            check(east.isInWater() && west.isInWater(),"water fixture");
            invite(east);invite(west);
            check(east.pose()==FLOAT && west.pose()==FLOAT,"natural back float"+state());
        });
        client.waitTicks(31);
        server(()->{
            check(!east.approaching() && !west.approaching() && east.pose()!=HOLD && west.pose()!=HOLD,
                    "reached through glass"+state());
            check(Life.history(east).last(b,SHARED)==null,"premature friendship");
            gate(false);
            stand(.5,-.7,32);
        });
        until(()->east.approaching() && west.approaching(),66,"an actual approach");
        server(()->check(east.distanceTo(west)>1.6 && east.pose()==FLOAT && west.pose()==FLOAT,"snapped to the partner"));
        shot("approach");
        until(()->east.pose()==HOLD && west.pose()==HOLD,130,"paws meet");
        server(()->{
            check(east.reachesRight()!=west.reachesRight() && Math.abs(east.distanceTo(west)-HOLD_GAP)<.06,
                    "misaligned"+state());
            check(Life.history(east).last(b,SHARED)==null,"credit before the limb extended");
        });
        client.waitTicks(28);
        measure();
        shot("clasp");
        server(()->{
            var one=Life.history(east).last(b,SHARED);
            var two=Life.history(west).last(a,SHARED);
            check(one!=null && two!=null && one.subject().equals("otter.paws") && one.when()==two.when(),
                    "no reciprocal memory"+state());
            check(one.witness().equals(p.getUUID()) && Life.history(p).last(a,SHARED)!=null,
                    "visitor missed the occasion");
            met=one.when();
            check(east.hurtServer(level,level.damageSources().generic(),1),"interruption");
            check(east.pose()==IDLE && west.pose()==FLOAT && !west.approaching(),"one partner kept reaching");
            var fish=EntityTypes.COD.create(level,EntitySpawnReason.COMMAND);
            fish.snapTo(west.getX(),west.getY(),west.getZ()+.8,0,0);
            check(west.prey(fish),"normal cod are still prey");
            fish.setFromBucket(true);
            check(!west.prey(fish),"targeted a bucketed fish");
            fish.setFromBucket(false);
            fish.setCustomName(net.minecraft.network.chat.Component.literal("Minnow"));
            check(!west.prey(fish),"targeted a named fish");
            fish.discard();
            System.out.println("BROOK release"+state());
            stand(-3.5,-3.5,34);
            third=spawn(-3.5,169,-1.5,180);
        });
        client.waitTicks(6);
        server(()->{
            third.setOnGround(true);
            invite(third);
            check(third.pose()==JUGGLE,"ashore");
        });
        client.waitTicks(23);
        client.getInput().pressKey(o->o.keySwapOffhand);
        until(()->Life.history(third).last(p.getUUID(),SHARED)!=null,40,"other hand");
        client.waitTicks(9);
        shot("other_hand");
        server(()->check(p.getOffhandItem().is(Items.FLINT) && p.getMainHandItem().isEmpty()
                && !third.reachesRight() && Life.history(p).last(third.getUUID(),SHARED).subject().equals("otter.pebble"),
                "no paired toss"));
    }
    @Override protected void afterClose(TestWorldSave saved){
        try(var fresh=saved.open()){
            fresh.getServer().waitFor(s->s.overworld().getEntity(a)!=null && s.overworld().getEntity(b)!=null,550);
            fresh.getServer().runOnServer(s->{
                var one=(BrookOtter)s.overworld().getEntity(a);
                var two=(BrookOtter)s.overworld().getEntity(b);
                check(Life.history(one).last(b,SHARED).when()==met && Life.history(two).last(a,SHARED).when()==met,
                        "lost the other bank");
                check(one.bank().trusts(s.overworld().getGameTime()) && !one.approaching() && !two.approaching()
                        && one.pose()!=HOLD && two.pose()!=HOLD,"false meeting or lost trust on restart");
                System.out.println("BROOK both memories and visitor trust survived, active links released");
            });
        }
    }
}
