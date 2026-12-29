package dev.wildercord.folk;

import com.mojang.authlib.GameProfile;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.UUID;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A managed meadow. Each companion has a real keeper, a different
 * disposition and an unobstructed route. Never opens an existing save. */
public final class PastureTest extends BuildingGallery {
    private ServerPlayer p;
    private Wolf runner;
    private Cat cat;
    private Horse horse;
    private ItemEntity toy,other;
    private UUID wolf,steed,kitten,old,fresh;
    private int count;
    private long start;
    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel l){super(l,new GameProfile(new UUID(311236,9382563),"OtherKeeper"));}
    }
    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 74;}
    private void audit(){
        var totals=new EnumMap<Kindred,Integer>(Kindred.class);
        var registry=BuiltInRegistries.ENTITY_TYPE;
        int wc=0,mc=0,goals=0,deferred=0;
        for(var type:registry){
            String key=registry.getKey(type).toString();
            if(!key.startsWith("minecraft:") && !key.startsWith("wildercord:"))continue;
            var e=type.create(level,EntitySpawnReason.COMMAND);
            if(!(e instanceof Mob m))continue;
            var k=Kindred.of(m.getType());
            check(k.knows(),"missing family "+key);
            if(key.startsWith("minecraft:"))mc++;else wc++;
            totals.merge(k,1,Integer::sum);
            Everyday.enrol(m);Everyday.enrol(m);
            long added=m.getGoalSelector().getAvailableGoals().stream()
                .filter(g->g.getGoal() instanceof AnimalDay || g.getGoal() instanceof HoldGround).count();
            if(k.knows() && !(m instanceof Life.Journal) && (k.wild() || k.hunts() || k.companion())){
                check(added==1,"goals "+added+" "+key);
                goals++;
            }else{
                check(added==0,"scripted "+key);
                deferred++;
            }
        }
        check(mc==90 && wc==109,"changed roster "+mc+" "+wc);
        System.out.println("MEADOW "+totals+" scheduled "+goals+" existing controllers "+deferred);
    }
    private UUID choose(int serial,Temperament.Trait trait,int min){
        for(long n=1;n<=10000;n++){
            var id=new UUID(765222L+serial,n);
            if(Temperament.innate(id,trait)>=min && Temperament.innate(id,SOCIABILITY)>=55)return id;
        }
        throw new AssertionError();
    }
    private <T extends Mob> T make(EntityType<T> type,UUID id,double x,double z){
        T m=type.create(level,EntitySpawnReason.COMMAND);
        check(m!=null,"cannot construct "+type);
        m.setUUID(id);m.setOnGround(true);m.setPersistenceRequired();
        m.snapTo(x+.5,169,z+.5,0,0);
        return m;
    }
    private void sow(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        for(int x=-22;x<=22;x++)for(int z=-11;z<=14;z++){
            BlockPos at=new BlockPos(x,168,z);
            level.setBlock(at,Blocks.GRASS_BLOCK.defaultBlockState(),2);
            if(z== -7)for(int i=1;i<=9;i++)level.setBlock(at.above(i),Blocks.AIR.defaultBlockState(),2);
            if(Math.abs(x)==22 || z== -11 || z==14)level.setBlock(at.above(),Blocks.SPRUCE_FENCE.defaultBlockState(),2);
            else if((x>12 || x< -12 || z< -5) && Math.floorMod(81*x+29*z,14)==0)
                level.setBlock(at.above(),(x%2==0?Blocks.DANDELION:Blocks.OXEYE_DAISY).defaultBlockState(),2);
        }
        for(int x=-9;x<=-3;x++)for(int z=2;z<=6;z++){
            level.setBlock(new BlockPos(x,168,z),Blocks.OAK_PLANKS.defaultBlockState(),2);
            level.setBlock(new BlockPos(x,172,z),Blocks.SPRUCE_SLAB.defaultBlockState(),2);
            if((x== -9 || x== -3) && (z==2 || z==6))for(int y=169;y<=171;y++)
                level.setBlock(new BlockPos(x,y,z),Blocks.STRIPPED_OAK_LOG.defaultBlockState(),2);
            if((z==6 || x== -9 || x== -3) && z!=2 && (x!= -3 && x!= -9 || z!=6))
                for(int y=169;y<=171;y++)level.setBlock(new BlockPos(x,y,z),Blocks.GLASS_PANE.defaultBlockState(),2);
            if(z==2)for(int y=169;y<=171;y++)level.setBlock(new BlockPos(x,y,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
        }
        for(int x=-8;x<=-4;x++)level.setBlock(new BlockPos(x,169,3),Blocks.BOOKSHELF.defaultBlockState(),2);
        for(int z=1;z<10;z++)level.setBlock(new BlockPos(0,168,z),Blocks.DIRT_PATH.defaultBlockState(),2);
        level.setBlock(new BlockPos(-6,171,5),Blocks.OCHRE_FROGLIGHT.defaultBlockState(),2);
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,.5,169,6.5,Set.of(),180,11,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        wolf=choose(1,PLAYFULNESS,61);kitten=choose(2,INDEPENDENCE,53);steed=choose(3,PATIENCE,50);
        runner=make(EntityTypes.WOLF,wolf,1,5);
        runner.tame(p);runner.setOrderedToSit(true);runner.setInSittingPose(true);
        check(level.addFreshEntity(runner),"dog");
        cat=make(EntityTypes.CAT,kitten,-4,4);
        cat.tame(p);cat.setOrderedToSit(false);cat.setInSittingPose(false);
        check(level.addFreshEntity(cat),"cat");
        horse=make(EntityTypes.HORSE,steed,7,3);
        horse.setTamed(true);horse.setOwner(p);
        check(level.addFreshEntity(horse),"horse");
        start=level.getGameTime();
        Everyday.keep(horse,FamiliarGround.first(steed,start-16010).at(start));
        Everyday.keep(cat,FamiliarGround.first(kitten,start-19100).at(start));
        toy=put(p,1.25,.38);
        other=put(new Visitor(level),2.51,2.33);
        count=p.getInventory().countItem(Items.STICK);
        System.out.println("MEADOW started "+start+" play "+Life.trait(runner,PLAYFULNESS)+" independent "+Life.trait(cat,INDEPENDENCE));
    }
    private ItemEntity put(ServerPlayer person,double x,double z){
        var drop=new ItemEntity(level,x,169.102,z,new ItemStack(Items.STICK));
        drop.setDeltaMovement(Vec3.ZERO);drop.setThrower(person);drop.setNoPickUpDelay();
        check(level.addFreshEntity(drop),"toy");
        return drop;
    }
    private void frame(String name,double x,double y,double z){
        client.runOnClient(mc->{
            var d=new Vec3(x,y,z).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("meadow_"+name).disableCounterPrefix());
    }
    private void until(BooleanSupplier ready,int ticks,String what){
        for(int i=0;i<ticks;i+=5){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            if(i%50==0)server(()->System.out.println("MEADOW "+what+" "+(level.getGameTime()-start)+
                " wolf "+runner.position()+" "+AnimalDay.doing(runner)+" toy "+toy.position()+
                " cat "+cat.position()+" "+AnimalDay.doing(cat)+" grounded "+cat.onGround()+" lying "+cat.isLying()+" horse "+AnimalDay.doing(horse)));
            client.waitTicks(5);
        }
        throw new AssertionError("Timed out waiting for "+what);
    }
    private void conversion(){
        old=new UUID(73626754,278);
        var first=make(EntityTypes.COW,old,10,-3);
        check(level.addFreshEntity(first),"first");
        Life.remember(first,p,SHARED,"old_gate");
        int curiosity=Life.trait(first,CURIOSITY);
        var body=Everyday.ground(first).greet(p.getUUID(),FamiliarGround.here(first),"minecraft:wheat");
        Everyday.keep(first,body);
        var second=first.convertTo(EntityTypes.MOOSHROOM,ConversionParams.single(first,false,false),m->{});
        check(second!=null,"conversion");
        fresh=second.getUUID();
        check(!fresh.equals(old) && Life.identity(second).equals(old),"continuity");
        check(Life.history(second).last(p.getUUID(),SHARED)!=null,"forgot friend");
        check(Life.trait(second,CURIOSITY)==curiosity,"changed disposition");
        check(Everyday.ground(second).dish().equals("minecraft:wheat"),"forgot food");
        second.setPersistenceRequired();
        System.out.println("MEADOW single conversion "+old+" -> "+fresh+" curiosity "+curiosity);
    }
    @Override protected void record(){
        square("small_hill",22);
        server(this::audit);
        time(1450);
        server(this::sow);
        until(()->AnimalDay.doing(cat)==AnimalDay.Action.PERCH && cat.isLying() &&
                cat.getY()>=169.99 && cat.onGround(),460,"on the shelf");
        frame("perch",cat.getX(),cat.getEyeY(),cat.getZ());
        until(()->level.getGameTime()-start>=90,105,"wait for fetch");
        frame("sit",1.5,169.6,4.5);
        server(()->{
            check(runner.isOrderedToSit() && runner.isInSittingPose() && AnimalDay.doing(runner)==AnimalDay.Action.WAIT,"sit");
            check(toy.distanceToSqr(runner)>9,"early fetch");
            runner.setOrderedToSit(false);runner.setInSittingPose(false);
        });
        until(()->AnimalDay.doing(runner)==AnimalDay.Action.BRING,640,"the return");
        frame("bring",1.4,169.5,3.4);
        until(()->Life.history(runner).last(p.getUUID(),CATCH)!=null,120,"fetch");
        frame("again",runner.getX(),169.45,runner.getZ());
        server(()->{
            check(other.isAlive() && other.position().distanceToSqr(2.51,169,2.33)<1.0,"visitor's stick moved");
            check(p.getInventory().countItem(Items.STICK)+(toy.isAlive()?toy.getItem().getCount():0)==count+1,"lost or copied stick");
            check(Life.history(p).last(wolf,CATCH)!=null,"player missed stick");
            runner.setOrderedToSit(true);
            System.out.println("MEADOW stick came back "+toy.position()+" other "+other.position());
        });
        until(()->Everyday.ground(horse).grazing().isPresent(),770,"grazing");
        until(()->Everyday.ground(cat).bed().isPresent(),760,"rest");
        frame("horse",horse.getX(),horse.getEyeY(),horse.getZ());
        server(()->{
            check(Everyday.ground(cat).bed().get().pos().getY()==170,"forgot shelf height");
            check(Everyday.ground(horse).food()>0,"did not eat");
            System.out.println("MEADOW bed "+Everyday.ground(cat).bed()+" fed "+Everyday.ground(horse).grazing());
            conversion();
        });
        time(13400);
        client.waitTicks(58);
        frame("dusk",.5,170,-3);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(wolf)!=null && s.overworld().getEntity(fresh)!=null,540);
            server.runOnServer(s->{
                level=s.overworld();
                var dog=(Wolf)level.getEntity(wolf);
                var friend=s.getPlayerList().getPlayers().getFirst();
                check(dog.isOrderedToSit() && Life.history(dog).last(friend.getUUID(),CATCH)!=null,"lost the game");
                check(Life.history(friend).last(wolf,CATCH)!=null,"player forgot");
                check(Everyday.ground((Mob)level.getEntity(kitten)).bed().isPresent(),"lost bed");
                check(Everyday.ground((Mob)level.getEntity(steed)).grazing().isPresent(),"lost grass");
                var cow=(Mob)level.getEntity(fresh);
                check(Life.identity(cow).equals(old) && Life.history(cow).last(friend.getUUID(),SHARED)!=null,"changed twice");
                System.out.println("MEADOW remembered after reload");
            });
        }
    }
}
