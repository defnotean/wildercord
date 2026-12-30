package dev.wildercord.world.sites.oathhold;

import dev.wildercord.pet.CinnamonDog;
import dev.wildercord.pet.CinnamonContent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;

/** Let the companion journal create the dog and bind the owner. */
public final class CinnamonByTheDragonTest implements FabricClientGameTest {
    private static final class Step extends AtTheFourthPole<CinnamonDog> {
        private boolean nearby(){
            return !level.getEntitiesOfClass(CinnamonDog.class,user().getBoundingBox().inflate(7),
                candidate->candidate.isOwnedBy(user()) && candidate.isEffectiveAi()).isEmpty();
        }
        private void report(){
            var p=user();
            var pets=level.getEntitiesOfClass(CinnamonDog.class,p.getBoundingBox().inflate(800));
            System.out.println("PAW Cinnamon "+p.position()+" "+p.getGameProfile().name()
                +" "+pets.size()+" dogs "+pets.stream().map(a->a.position()+" owner "+a.isOwnedBy(p)+
                " sitting "+a.isOrderedToSit()+" active "+a.isEffectiveAi()+" busy "+a.spendingTimeWithOwner()).toList());
        }
        private void platform(){
            // Recall requires permission on the support too. Place a
            // wooden step as a Survival visitor. A paving stone belongs
            // to the city and must still fail the same check.
            var p=user();
            var base=new BlockPos(-49,169,625);
            var seat=base.above();
            var prior=p.getMainHandItem();
            check(p.distanceToSqr(Vec3.atCenterOf(base))<10 && level.getBlockState(seat).isAir(),"seat obstructed");
            check(!dev.wildercord.cast.Casters.probeBreak(level,p,base,level.getBlockState(base),null),"city floor");
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.OAK_PLANKS));
            try{
                var result=p.gameMode.useItemOn(p,level,p.getMainHandItem(),InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(base).add(0,.5,0),Direction.UP,base,false));
                var state=level.getBlockState(seat);
                check(p.getMainHandItem().isEmpty() && state.is(Blocks.OAK_PLANKS),
                    "visitor placement failed "+result+" at "+seat+" support "+level.getBlockState(base)+" became "+state);
                check(OathholdLaw.ledger(level.getServer()).isPlaced(seat.asLong())
                    && dev.wildercord.cast.Casters.probeBreak(level,p,seat,state,null),"missing visitor ownership");
                check(!dev.wildercord.cast.Casters.probeBreak(level,p,base,level.getBlockState(base),null),
                    "claimed the paving too");
                System.out.println("PAW step registered at "+seat+" with protected support");
            }finally{p.setItemInHand(InteractionHand.MAIN_HAND,prior);}
        }
        @Override protected void arrive(){
            server(this::platform);
            server(()->{
                report();
                var p=user();
                var prior=p.getMainHandItem();
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CinnamonContent.WHISTLE));
                try{CinnamonContent.WHISTLE.use(level,p,InteractionHand.MAIN_HAND);}
                finally{p.setItemInHand(InteractionHand.MAIN_HAND,prior);}
            });
            // Take the visitor's eye above the lip of the step.
            try{
                client.getInput().holdKey(o->o.keyJump);
                client.waitTicks(12);
            }finally{client.getInput().releaseKey(o->o.keyJump);}
            client.waitTicks(11);
            for(int n=0;n<260;n+=5){
                if(world.getServer().computeOnServer(s->nearby()))return;
                if(n%85==0)server(this::report);
                client.waitTicks(5);
            }
            server(this::report);
        }
        @Override protected void create(){
            actor=cast(DancersBow.REMI);
            keeper=user().getUUID();
            var pets=level.getEntitiesOfClass(CinnamonDog.class,user().getBoundingBox().inflate(9),
                candidate->candidate.isOwnedBy(user()) && candidate.isEffectiveAi());
            check(pets.size()==1,"expected one Cinnamon in the square");
            dog=pets.getFirst();
            report();
        }
        @Override protected void exercise(boolean back){
            until(194,"waiting at the pole",()->actor.distanceToSqr(dog)<23 && actor.freeForWork()
                && actor.hasLineOfSight(dog) && actor.day().stage().working());
            try(var roll=startRoll(false)){acrossTheStreet(roll);}
            server(()->check(dog.isOwnedBy(user()) && dog.isEffectiveAi() && !dog.isOrderedToSit()
                && !dog.isVehicle() && !dog.spendingTimeWithOwner(),"unavailable after the visit"));
        }
    }
    @Override public void runTest(ClientGameTestContext context){
        var path=FabricLoader.getInstance().getConfigDir().resolve("wildercord-cinnamon.json");
        try{
            byte[] before=Files.exists(path)?Files.readAllBytes(path):null;
            Files.createDirectories(path.getParent());
            try{
                Files.writeString(path,"{\"owner\":\"@singleplayer\",\"bell\":true}\n");
                new Step().runTest(context);
            }finally{
                if(before==null)Files.deleteIfExists(path);
                else Files.write(path,before);
            }
        }catch(IOException ex){throw new UncheckedIOException(ex);}
    }
}
