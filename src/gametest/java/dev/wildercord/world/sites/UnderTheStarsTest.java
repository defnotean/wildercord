package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;

import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;


import dev.wildercord.wildlife.HedgehogContent;
import dev.wildercord.wildlife.Wildlife;
import dev.wildercord.wildlife.LumenStag;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffects;
import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.MarinerScreen;

/** The six sightings happen on a separate field in a disposable world.
 * Spawn the actual species and supply the food. Use the client's eyes,
 * crouch, hotbar and conversation choices. Only the stag needs live AI.
 * The three sets of gates and their inhabitants are production builders. */
public final class UnderTheStarsTest extends BrushTrailTest {
    private static final BlockPos LEDGE=new BlockPos(-1652,216,67);
    private static final BlockPos FIRE=LEDGE.offset(0,1,3);
    private final BlockPos[] seen=new BlockPos[6];
    private Mob visitor;
    private int xp;
    private long dinner;

    private void field(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            p.teleportTo(level,LEDGE.getX()+.5,LEDGE.getY()+6,LEDGE.getZ()+.5,Set.of(),0,18,false);
            for(int x=-12;x<=12;x++)for(int z=-8;z<=13;z++){
                var b=LEDGE.offset(x,0,z);
                var floor=x*x+(z-3)*(z-3)<6?Blocks.COARSE_DIRT:
                    floorMod(7*x+z,11)<2?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
                level.setBlock(b,floor.defaultBlockState(),2);
            }
            check(!OathholdLaw.isInsideCityFootprint(level,LEDGE),"field inside walls");
        });
        client.waitFor(mc->mc.level.getBlockState(LEDGE).is(Blocks.MOSS_BLOCK),390);
        client.waitTicks(14);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,LEDGE.getX()+.5,LEDGE.getY()+1.003,LEDGE.getZ()+.5,Set.of(),0,18,false);
            p.getInventory().setSelectedSlot(8);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(19);
    }
    private void call(WildCamp c){
        var reason=EntitySpawnReason.COMMAND;
        visitor=switch(c){
            case STAG->Wildlife.LUMEN_STAG.create(level,reason);
            case HARE->Wildlife.RIMEHARE.create(level,reason);
            case HEDGE->HedgehogContent.THISTLE_HEDGEHOG.create(level,reason);
            case MOTH->Wildlife.GLIMMERWING.create(level,reason);
            case FOX->Wildlife.CINDERFOX.create(level,reason);
            case MOSS->Wildlife.MOSSBACK_TORTOISE.create(level,reason);
        };
        if(c!=WildCamp.STAG)visitor.setNoAi(true);
        if(c==WildCamp.MOTH)visitor.setNoGravity(true);
        var p=user();
        double z=c==WildCamp.STAG?6.09:4.083;
        visitor.snapTo(p.getX()+.302,p.getY()+(c==WildCamp.MOTH?1.51:0),p.getZ()+z,168,0);
        check(level.addFreshEntity(visitor),"animal "+c);
    }
    private void key(int key){
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        client.waitTicks(4);
    }
    private void carry(Item item){
        server(()->user().setItemInHand(InteractionHand.MAIN_HAND,item==Items.AIR?ItemStack.EMPTY:new ItemStack(item,2)));
        client.waitFor(mc->mc.player.getMainHandItem().getItem()==item,92);
    }
    private void study(WildCamp c){
        var item=switch(c){
            case STAG->Items.AIR;
            case HARE,HEDGE->Items.SWEET_BERRIES;
            case MOTH->Items.LANTERN;
            case FOX->Items.SALMON;
            case MOSS->Items.BLUE_ORCHID;
        };
        carry(Items.STICK);
        client.getInput().holdKey(o->o.keyShift);
        try{
            world.getServer().waitFor(s->user().isShiftKeyDown(),90);
            server(()->call(c));
            int id=visitor.getId();
            client.waitFor(mc->mc.level.getEntity(id)!=null,108);
            client.runOnClient(mc->WalkingVisitor.turn(mc,mc.level.getEntity(id).getBoundingBox().getCenter()));
            client.waitTicks(31);
            server(()->{
                check(SixPrints.read(user()).get(c)==null,"wrong bait worked");
                if(visitor instanceof LumenStag d)check(d.pose()==LumenStag.WATCHING,"the stag did not look up");
            });
            if(c==WildCamp.HARE){
                server(()->{
                    for(int y=1;y<=2;y++)level.setBlockAndUpdate(LEDGE.offset(0,y,2),Blocks.STONE.defaultBlockState());
                });
                carry(item);
                client.waitTicks(31);
                server(()->{
                    check(SixPrints.read(user()).get(c)==null,"drew through stone");
                    for(int y=1;y<=2;y++)level.setBlockAndUpdate(LEDGE.offset(0,y,2),Blocks.AIR.defaultBlockState());
                });
            }else carry(item);
            client.waitTicks(8);
            picture("wildlife_"+c.slot());
            client.waitFor(mc->SixPrints.read(mc.player).get(c)!=null,127);
            server(()->{
                var p=user();
                var where=SixPrints.read(p).get(c);
                check(where.where().equals(visitor.blockPosition()) &&
                    where.biome().equals(level.getBiome(visitor.blockPosition()).unwrapKey().orElseThrow().identifier()),"address "+c);
                check(p.getMainHandItem().getItem()==item && p.getMainHandItem().getCount()==(item==Items.AIR?0:2),"ate bait");
                check(visitor.isAlive(),"hurt animal");
                seen[c.slot()]=where.where();
                System.out.println("BOOK "+c+" at "+where.where()+" "+where.place()+" holding "+item);
            });
        }finally{
            client.getInput().releaseKey(o->o.keyShift);
            server(()->{if(visitor!=null)visitor.discard();visitor=null;});
        }
        client.waitTicks(6);
    }
    private void command(String s){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer "+s));
    }
    private void folded(){
        command("prints close");
        client.waitFor(mc->!SixPrints.read(mc.player).open(),80);
        carry(Items.LANTERN);
        client.getInput().holdKey(o->o.keyShift);
        try{
            server(()->call(WildCamp.MOTH));
            client.waitTicks(11);
            client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atCenterOf(FIRE).add(.274,.281,1.069)));
            client.waitTicks(31);
            server(()->check(SixPrints.read(user()).pages().isEmpty(),"folded"));
        }finally{
            client.getInput().releaseKey(o->o.keyShift);
            server(()->visitor.discard());
        }
        command("prints open");
        client.waitFor(mc->SixPrints.read(mc.player).open(),85);
        client.waitTicks(6);
    }
    private void returnHome(WildCamp c){
        arrive(c);
        var f=FieldHand.guide(c);
        talk(f,"keep_"+c.slot(),2);
        client.waitFor(mc->SixPrints.read(mc.player).done(c),90);
        int count=c.slot()+1;
        server(()->{
            var b=SixPrints.read(user());
            check(b.finished()==count && b.pages().size()==6 && b.choice()==c,"folio "+c);
            check(user().totalExperience==xp+(count<6?100*count:900),"gift "+c);
        });
        world.getServer().waitFor(s->c.phase(level.getGameTime())>.29 && c.phase(level.getGameTime())<.356,c.period+27);
        look("bound",c,.174,5.311,7.547,0,5.221,-1.371);
        look("near",c,4.921,4.848,3.137,1.39,3.267,-.288);
        if(c==WildCamp.STAG || c==WildCamp.FOX || c==WildCamp.MOTH)
            roll("family"+c.slot(),151,(i,t)->arc(c,t,i/150.,true));
    }
    private void invite(){
        command("register");
        client.waitFor(mc->mc.gui.screen() instanceof dev.wildercord.client.oathhold.RegisterScreen,90);
        key(InputConstants.KEY_R);
        client.waitFor(mc->mc.gui.screen() instanceof MarinerScreen,90);
        key(InputConstants.KEY_N);
        client.waitFor(mc->mc.gui.screen() instanceof MarinerScreen a && a.route()==MarinerRoute.WILD &&
            a.stopIndex()==5 && a.moving(),79);
        picture("finished");
        key(InputConstants.KEY_RIGHT);
        picture("stag");
        key(InputConstants.KEY_K);
        client.waitFor(mc->mc.gui.screen()==null && SixPrints.read(mc.player).choice()==WildCamp.STAG,94);
        server(()->check(user().totalExperience==xp+900,"extra gift"));
    }
    private void fire(){
        time(14365);
        field();
        var dogs=new Wolf[3];
        server(()->{
            var p=user();
            p.setHealth(6);
            p.getFoodData().setFoodLevel(7);
            level.setBlockAndUpdate(FIRE,Blocks.CAMPFIRE.defaultBlockState());
            check(SixPrints.lit(level.getBlockState(FIRE)),"lit");
            use(p,FIRE,Direction.UP);
            check(SixPrints.fire(p)==null,"standing");
            for(int i=0;i<3;i++){
                var a=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
                if(i!=2)a.tame(p);
                a.setNoAi(true);
                a.snapTo(p.getX()+(i==0?3:i==1?9:-3),p.getY(),p.getZ()+4.123,154,0);
                a.setHealth(4);
                check(level.addFreshEntity(a),"dog");dogs[i]=a;
            }
        });
        client.waitFor(mc->SixPrints.lit(mc.level.getBlockState(FIRE)),87);
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.waitTicks(8);
            client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atBottomCenterOf(FIRE).add(0,.175,0)));
            client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(FIRE),76);
            client.getInput().pressKey(o->o.keyUse);
            client.waitFor(mc->SixPrints.fire(mc.player)!=null,103);
            server(()->{
                var p=user();var f=SixPrints.fire(p);
                check(f.company()==63 && f.choice()==WildCamp.STAG.slot(),"leader");
                check(p.getHealth()==14 && p.getFoodData().getFoodLevel()==15 && p.hasEffect(MobEffects.NIGHT_VISION),"supper");
                check(dogs[0].getHealth()==12 && dogs[1].getHealth()==4 && dogs[2].getHealth()==4,"hound");
                dinner=SixPrints.read(p).dinner();
                check(dinner==f.began()+6000,"next supper");
                check(use(p,FIRE,Direction.UP).consumesAction() && SixPrints.fire(p).equals(f) &&
                    p.getHealth()==14 && dogs[0].getHealth()==12,"cooldown");
            });
        }finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(12);
        picture("hearth");
        server(()->user().setGameMode(GameType.SPECTATOR));
        roll("hearth",207,(i,t)->{
            double phi=i/206.*PI*1.237-.93;
            double x=LEDGE.getX(),y=LEDGE.getY()+1-169,z=LEDGE.getZ()+3;
            check(SixPrints.fire(user())!=null,"lights went out");
            angle(t,x+sin(phi)*5.386,y+2.338+1.747*cos(phi),z+cos(phi)*5.386,x,y+.895,z);
        });
        server(()->{
            for(var dog:dogs)dog.discard();
            level.setBlockAndUpdate(FIRE,Blocks.AIR.defaultBlockState());
        });
        client.waitFor(mc->SixPrints.fire(mc.player)==null,66);
    }
    @Override protected void record(){
        gate(0);time(2824);
        arrive(WildCamp.STAG);
        server(()->xp=user().totalExperience);
        talk(FieldHand.guide(WildCamp.STAG),"book",2);
        client.waitFor(mc->SixPrints.read(mc.player).open(),88);
        field();
        folded();
        for(var c:WildCamp.ALL)study(c);
        carry(Items.AIR);
        server(()->{
            var p=user();
            check(p.totalExperience==xp && SixPrints.read(p).finished()==0,"paid without print");
            p.setGameMode(GameType.SPECTATOR);
        });
        for(var c:WildCamp.ALL){
            if(c.slot()>0 && c.slot()%2==0)gate(c.slot());
            time(c==WildCamp.MOTH?14913:3189);
            returnHome(c);
        }
        talk(FieldHand.guide(WildCamp.MOSS),"again",2);
        invite();
        fire();
        time(4271);
        arrive(WildCamp.MOSS);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            client.waitFor(mc->mc.player!=null && SixPrints.read(mc.player).finished()==6,493);
            var host=opened.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(31)!=null,433);
            host.runOnServer(s->{
                var b=SixPrints.read(user());
                check(b.dinner()==dinner && b.choice()==WildCamp.STAG && b.finished()==6,"fire");
                for(var c:WildCamp.ALL)check(b.get(c).where().equals(seen[c.slot()]),"where "+c);
                check(body(31).fieldHand()==FieldHand.guide(WildCamp.MOSS),"lost keeper");
                System.out.println("BOOK six living subjects, six gardens, 900 XP and a camp remembered after restart");
            });
        }
    }
}
