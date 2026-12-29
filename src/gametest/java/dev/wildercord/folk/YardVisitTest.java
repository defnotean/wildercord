package dev.wildercord.folk;

import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** The visitor changes lanes between scenes. Every training step uses
 * actual input on the client. The only material supplied is one feather. */
public final class YardVisitTest extends BuildingGallery {
    private ServerPlayer p;
    private Mob pet,left,right;
    private final UUID[] ids=new UUID[6];
    private Vec3 at,first;
    private int target;
    private long met;
    @Override protected int distance(){return 5;}
    @Override protected int fieldOfView(){return 76;}

    private UUID choose(int index){
        for(long i=1;i<=25000;i++){
            UUID id=new UUID(76273420+index,i);
            var home=FamiliarGround.first(id,level.getGameTime());
            if(home.energy()<52 || home.food()<60 || home.water()<55
                    || Temperament.innate(id,SOCIABILITY)<51 || Temperament.innate(id,INDEPENDENCE)>65)continue;
            var trait=switch(index){case 2->PLAYFULNESS;case 3->DISCIPLINE;case 4->CURIOSITY;default->SOCIABILITY;};
            if(Temperament.innate(id,trait)>=55 && (index!=5 || Temperament.innate(id,PLAYFULNESS)>=55))
                return ids[index]=id;
        }
        throw new AssertionError("no character "+index);
    }
    private Mob resident(int i,EntityType<? extends Mob> type,double x,double z){
        Mob m=type.create(level,EntitySpawnReason.COMMAND);
        check(m!=null,"spawn");
        m.setUUID(choose(i));
        m.snapTo(x,169,z,0,0);m.setOnGround(true);
        if(m instanceof TamableAnimal t){
            t.tame(p);
            t.setOrderedToSit(false);t.setInSittingPose(false);
        }
        if(m instanceof Horse h){h.setTamed(true);h.setOwner(p);}
        check(level.addFreshEntity(m),"added "+i);
        return m;
    }
    private void place(double x,double z){
        p.teleportTo(level,x,169,z,Set.of(),180,18,false);
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
    }
    private void yard(){
        p=level.getServer().getPlayerList().getPlayers().getFirst();
        for(int x=-20;x<=22;x++)for(int z=-6;z<=14;z++){
            var cell=new BlockPos(x,168,z);
            level.setBlock(cell,Blocks.GRASS_BLOCK.defaultBlockState(),2);
            boolean fence=x==-20 || x==22 || z==14 || x==-8 || x==0 || x==8
                    || x>=16 && (z== -2 || z==4 || x==16 && z<4);
            for(int y=1;y<=4;y++)level.setBlock(cell.above(y),
                (fence && y==1?Blocks.SPRUCE_FENCE:Blocks.AIR).defaultBlockState(),2);
        }
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
        place(19.5,6.5);
        left=resident(0,EntityTypes.COW,18.5,1.5);
        right=resident(1,EntityTypes.COW,20.5,1.5);
    }
    private String status(){
        if(pet==null)return "pen "+AnimalDay.doing(left)+" "+AnimalDay.doing(right);
        return AnimalDay.doing(pet)+" player "+p.position()+" animal "+pet.position()+
            " feather "+p.getMainHandItem()+" visit "+Everyday.ground(pet).lastVisit()+
            " rider "+p.getVehicle()+" order "+(pet instanceof TamableAnimal t && t.isOrderedToSit())+
            " memory "+Life.history(pet).last(p.getUUID(),TRAINED);
    }
    private void waitFor(BooleanSupplier test,int ticks,String label){
        for(int i=0;i<ticks;i+=3){
            if(world.getServer().computeOnServer(s->test.getAsBoolean()))return;
            if(i%45==0)server(()->System.out.println("YARD "+label+" "+status()));
            client.waitTicks(3);
        }
        throw new AssertionError(label+" "+world.getServer().computeOnServer(s->status()));
    }
    private void aim(){
        client.runOnClient(mc->{
            var other=mc.level.getEntity(target);
            if(other==null)throw new AssertionError("absent subject "+target);
            var d=other.getEyePosition().add(0,-.12,0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
        });
    }
    private void frame(String shot){
        aim();client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("yard_"+shot).disableCounterPrefix());
    }
    private void ask(int i,EntityType<? extends Mob> type,double x,double z,AnimalDay.Action game){
        server(()->{
            place(x,z);
            pet=resident(i,type,x,z-2.25);
            first=pet.position();at=p.position();target=pet.getId();
        });
        client.waitTicks(9);
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(5);
            aim();client.waitTicks(3);aim();client.waitTicks(2);
            keys.pressKey(o->o.keyUse);
            client.waitTicks(3);
        }finally{keys.releaseKey(o->o.keyUse);keys.releaseKey(o->o.keyShift);}
        waitFor(()->AnimalDay.doing(pet)==game,96,"accepted "+game);
        server(()->check(Life.history(pet).last(p.getUUID(),TRAINED)==null && !p.isPassenger(),"no early credit"));
    }
    private void finish(AnimalDay.Action game){
        waitFor(()->Life.history(pet).last(p.getUUID(),TRAINED)!=null,230,"finished "+game);
        server(()->{
            var expected=YardCompany.lesson(game);
            check(Life.history(pet).last(p.getUUID(),TRAINED).subject().equals(expected),"animal remembers");
            check(Life.history(p).last(pet.getUUID(),TRAINED).subject().equals(expected),"visitor remembers");
            check(p.getInventory().countItem(Items.FEATHER)==1 && !p.isPassenger(),"kept feather and control");
            System.out.println("YARD "+game+" distance "+pet.position().distanceTo(first)+" visitor "+
                    p.position().distanceTo(at)+" "+status());
        });
        frame("home_"+game.name().toLowerCase(java.util.Locale.ROOT));
        server(()->{if(pet instanceof TamableAnimal t)t.setOrderedToSit(true);});
    }

    @Override protected void record(){
        square("farm",22);
        time(1750);
        server(this::yard);
        waitFor(()->AnimalDay.doing(left)==VISIT || AnimalDay.doing(right)==VISIT,710,"friends");
        server(()->target=left.getId());
        frame("pasture");
        waitFor(()->Life.history(left).last(ids[1],SHARED)!=null,730,"met at fence");
        server(()->{
            var a=Life.history(left).last(ids[1],SHARED);
            var b=Life.history(right).last(ids[0],SHARED);
            check(b!=null && a.when()==b.when() && a.subject().equals("brushed_necks"),"both remember");
            met=a.when();
            System.out.println("YARD together "+a+" "+b);
        });

        ask(2,EntityTypes.WOLF,-11.5,8.5,CHASE);
        waitFor(()->pet.position().distanceToSqr(first)>7,126,"turn");
        frame("wait");
        var keys=client.getInput();
        keys.holdKey(o->o.keyUp);
        try{
            for(int n=0;n<34;n++){
                aim();client.waitTicks(2);
                if(world.getServer().computeOnServer(s->pet.distanceToSqr(p)<4.5))break;
            }
        }finally{keys.releaseKey(o->o.keyUp);}
        finish(CHASE);

        ask(3,EntityTypes.HORSE,-3.5,4.5,IN_HAND);
        frame("lead");
        client.runOnClient(mc->{mc.player.setYRot(0);mc.player.setXRot(5);});
        keys.holdKey(o->o.keyUp);
        try{waitFor(()->p.getZ()-at.z>=5.25,62,"walking");}
        finally{keys.releaseKey(o->o.keyUp);}
        frame("halt");
        finish(IN_HAND);

        ask(4,EntityTypes.CAT,4.5,6.5,STALK);
        client.waitTicks(9);frame("crouch");
        waitFor(()->pet.distanceToSqr(p)>=7,85,"circling");
        frame("watch");finish(STALK);

        ask(5,EntityTypes.WOLF,12.5,8.5,CHASE);
        server(()->p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY));
        waitFor(()->AnimalDay.doing(pet)!=CHASE,25,"feather put away");
        server(()->{
            check(Life.history(pet).last(p.getUUID(),TRAINED)==null,"no reward for withdrawing");
            check(Life.history(p).last(pet.getUUID(),TRAINED)==null,"false player memory");
            check(Life.history(left).last(ids[1],SHARED).when()==met,"overlapping herd visits");
        });
        frame("enough");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            var server=again.getServer();
            server.waitFor(s->s.overworld().getEntity(ids[0])!=null && s.overworld().getEntity(ids[2])!=null,540);
            server.runOnServer(s->{
                var l=s.overworld();
                var visitor=s.getPlayerList().getPlayers().getFirst();
                for(int i=2;i<ids.length;i++){
                    var m=(Mob)l.getEntity(ids[i]);
                    check(m!=null,"missing after reload "+i);
                    var trained=Life.history(m).last(visitor.getUUID(),TRAINED);
                    check((trained!=null)==(i!=5),"lesson changed "+i);
                    check((Life.history(visitor).last(ids[i],TRAINED)!=null)==(i!=5),"visitor changed "+i);
                    check(AnimalDay.doing(m)!=CHASE && AnimalDay.doing(m)!=IN_HAND &&
                        AnimalDay.doing(m)!=STALK,"stale invitation "+i);
                }
                for(int i=0;i<=1;i++){
                    var cow=(Mob)l.getEntity(ids[i]);
                    check(Life.history(cow).last(ids[1-i],SHARED).when()==met,"relationship changed");
                }
                System.out.println("YARD remembered both neighbours and the three finished games across reload");
            });
        }
    }
}
