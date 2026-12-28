package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LentButton.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Real streets and school. Fixture transfers to a lane just after launch
 * so the server has to see each catch, even on a lagging client. The
 * disciple gets eight points of introductory trust before the throw. */
public final class LentButtonTest extends CrewWalkTest {
    private static final BlockPos TILE=new BlockPos(X,169,Z);
    private int initial,payment,provisions;
    private long ready;
    private Wolf pup;
    private SectMember pupil;
    private void see(int i,String place){
        var f=ButtonFolk.get(i);
        meet(f.name(),"button_"+place,c->c.buttonMaker()==f);
        server(()->check(LentButton.book(user()).met(i),"missed "+f.name()));
    }
    private void watch(String tag,double x,double y,double z,double tx,double ty,double tz){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            angle(level.getGameTime(),x,y,z,tx,ty,tz);
        });
        loaded((int)tx,0,(int)tz);
        picture("button_"+tag);
    }
    private void press(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            p.teleportTo(level,X+.5,170,Z-1.25,Set.of(),0,18,false);
            p.resetFallDistance();
            check(level.noCollision(p),"space at press");
            check(level.getBlockState(TILE).is(CHISELED_COPPER.waxed().weathered()),"press plate");
            var hit=new BlockHitResult(Vec3.atCenterOf(TILE),Direction.UP,TILE,false);
            var r=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
            check(r==InteractionResult.SUCCESS && toss(p)!=null,"start "+r);
        });
        client.waitFor(mc->toss(mc.player)!=null,39);
        picture("button_launch");
        for(int i=0;i<APPLES;i++){
            int n=i;
            world.getServer().waitFor(s->toss(user())!=null && toss(user()).age(level.getGameTime())>=SPAN*n+3,88);
            server(()->{
                var a=toss(user());
                check(a.score()==n,"caught "+a.score()+" expected "+n+" hits "+a.hits());
                var q=a.basket(n);
                user().teleportTo(level,q.x,170,q.z-.65,Set.of(),6*a.lane(n),-5,false);
                check(level.noCollision(user()),"free to catch "+n);
            });
            if(i==1 || i==4 || i==6){
                client.waitTicks(9);
                picture("button_game_"+i);
            }
        }
        client.waitFor(mc->toss(mc.player)==null && LentButton.book(mc.player).best()==7,118);
        server(()->check(user().totalExperience==initial+162 && LentButton.book(user()).best()==7,"seven catches"));
        picture("button_score");
    }
    private void message(){
        see(1,"rill");
        pick(2);
        picture("button_rules");
        leave();
        see(2,"nix");
        pick(0);
        picture("button_garden");
        leave();
        server(()->check(LentButton.book(user()).pairs()==0 && user().totalExperience==initial,"half the story"));
        see(1,"news");
        pick(0);
        picture("button_answer");
        leave();
        server(()->check(LentButton.book(user()).pairs()==1 && user().totalExperience==initial+12,"both ways"));
    }

    private void suit(){
        street("ribbons",-75,103,114,180);
        watch("square",-31,4.62,159.37,-31,6.22,143);
        watch("coat",-31.01,3.2,154.18,-31,6.27,143);
        see(19,"miri");
        pick(1);
        picture("button_eastbank");
        leave();
        watch("hat",31.77,3.44,154.16,31,6.33,143);
        see(21,"moss");
        pick(1);
        picture("button_next");
        leave();
        watch("dance",82.1,3.271,143,86,4.41,134);
        see(35,"edda");
        pick(2);
        picture("button_offer");
        pick(0);
        picture("button_decision");
        pick(0);
        picture("button_catch");
        leave();
        server(()->{
            var p=user();
            check(LentButton.book(p).gift()==COAT_GIFT && p.totalExperience==initial+342,"red coat "+LentButton.book(p));
            check(p.getInventory().countItem(Items.APPLE)==14 && p.getInventory().countItem(Items.OAK_BUTTON)==1,"first provisions");
            payment=p.totalExperience;
        });
    }

    private InteractionResult offer(LivingEntity friend){
        var p=user();
        p.setShiftKeyDown(true);
        p.lookAt(Anchor.EYES,friend.getBoundingBox().getCenter());
        try{return UseItemCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND);}
        finally{p.setShiftKeyDown(false);}
    }
    private void hands(){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.APPLE,5));
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.OAK_BUTTON));
    }
    private void pet(){
        // The small stretch on the canal side of the green is level.
        server(()->{
            hands();
            var p=user();
            p.teleportTo(level,77.5,170,152.5,Set.of(),-90,10,false);
            pup=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
            check(pup!=null,"wolf");
            pup.tame(p);pup.setNoAi(true);pup.setHealth(1);
            pup.snapTo(88.5,170,152.5,90,0);
            check(level.addFreshEntity(pup),"pet placed");
            check(offer(pup)==InteractionResult.FAIL && FruitFly.flight(p)==null,"red coat too short");
            pup.snapTo(84.5,170,152.5,90,0);
            check(level.noCollision(p) && level.noCollision(pup) && p.hasLineOfSight(pup),"level street");
            check(offer(pup)==InteractionResult.SUCCESS && FruitFly.flight(p).who()==pup.getId(),"began");
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        });
        client.waitTicks(20);
        server(()->{
            var p=user();
            check(pup.getHealth()==1 && p.getMainHandItem().getCount()==5 && FruitFly.readyAt(p)==0,"cancelled");
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.OAK_BUTTON));
            check(offer(pup)==InteractionResult.SUCCESS,"threw to pet");
        });
        client.waitFor(mc->FruitFly.flight(mc.player)!=null,32);
        picture("button_pet");
        world.getServer().waitFor(s->FruitFly.flight(user())==null,62);
        server(()->{
            var p=user();
            check(pup.getHealth()==7 && p.getMainHandItem().getCount()==4,"pet received one");
            check(offer(pup)==InteractionResult.FAIL && FruitFly.readyAt(p)>level.getGameTime(),"rest");
            pup.discard();
        });
    }

    private void changeCoats(){
        time(13287);
        watch("evening",92.5,3.567,142.83,86,4.36,134);
        watch("players",77.84,2.78,141.61,84.96,2.46,145.33);
        watch("dancers",79.31,2.47,134.39,85,2.41,135.61);
        watch("upper",86.5,17.68,143.43,86,3.57,134);
        server(()->{
            var dancers=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(72,169,121,99,176,146),
                c->c.buttonMaker()!=null && c.buttonMaker().dancer()>=0);
            check(dancers.size()==8,"line of dancers "+dancers.size());
            for(var d:dancers){
                double r=Math.hypot(d.getX()-86.5,d.getZ()-134.5);
                check(r>3.34 && r<5.28 && d.lighting(),"ribbon dancer "+d.getName()+" "+r);
            }
        });
        see(53,"dancer");
        leave();
        watch("trade",31.45,2.95,150.28,30,3,144);
        see(21,"second");
        pick(2);
        picture("button_swap");
        pick(0);
        leave();
        server(()->check(LentButton.book(user()).gift()==HAT_GIFT && user().totalExperience==payment,"fair trade"));
    }

    private void school(){
        time(2181);
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            p.teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),420);
        client.waitTicks(65);
        world.getServer().waitFor(s->FruitFly.readyAt(user())<=level.getGameTime(),620);
        server(()->{
            var p=user();
            hands();
            var group=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(66,15,66),
                m->m.isAlive() && m.address()==gate.asLong() && m.duty()==SectDuty.DRILL &&
                    !m.life().full() && !m.life().ateRecently(level.getGameTime()));
            check(!group.isEmpty(),"no pupils");
            for(var a:group){
                check(!a.readyForSnack(p),"a stranger");
                Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
                if(!a.readyForSnack(p))continue;
                for(double r:new double[]{11.61,10.23,7.01,4.46})for(int j=0;j<12;j++){
                    double u=j*Math.PI/6;
                    var q=new Vec3(a.getX()+r*Math.sin(u),Math.rint(a.getY()),a.getZ()-r*Math.cos(u));
                    var box=p.getBoundingBox().move(q.subtract(p.position()));
                    if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                    p.teleportTo(level,q.x,q.y,q.z,Set.of(),(float)Math.toDegrees(u),5,false);
                    p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                    if(!p.hasLineOfSight(a))continue;
                    pupil=a;
                    return;
                }
            }
            throw new AssertionError("where to stand in school");
        });
        client.waitTicks(8);
        server(()->{
            provisions=pupil.food();
            var r=offer(pupil);
            check(r==InteractionResult.SUCCESS && FruitFly.flight(user()).who()==pupil.getId(),"offer to "+pupil.person()+" "+r);
        });
        client.waitFor(mc->FruitFly.flight(mc.player)!=null,32);
        client.waitTicks(3);
        picture("button_throw");
        world.getServer().waitFor(s->FruitFly.flight(user())==null,62);
        server(()->{
            var p=user();
            check(pupil.food()>provisions && !pupil.readyForSnack(p) && p.getMainHandItem().getCount()==4,"snack");
            check(Friendship.of(p,pupil).affinity()==10,"friendlier");
            check(p.totalExperience==payment,"reward only once");
            ready=FruitFly.readyAt(p);
            check(ready>level.getGameTime(),"cooldown");
            System.out.println("SIXTH BUTTON "+pupil.person()+" "+provisions+" -> "+pupil.food()+"  8 -> 10  "+LentButton.book(p));
        });
        picture("button_friend");
    }

    @Override protected void record(){
        street("press",-216,-22,-107,46);
        time(3200);
        watch("mill",-179.83,2.91,4.7,-180,3.84,13);
        watch("stall",-177.51,2.78,9.31,-179,2.85,2);
        watch("street",-173.61,2.61,7.32,-194,3.15,9.84);
        server(()->initial=user().totalExperience);
        message();
        press();
        suit();
        pet();
        changeCoats();
        school();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && LentButton.book(mc.player).gift()==HAT_GIFT,345);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var b=LentButton.book(p);
                check(b.pairs()==1 && b.replied(2) && b.met(53) && b.best()==7 && b.gift()==HAT_GIFT,"new day "+b);
                check(p.totalExperience==payment && FruitFly.readyAt(p)==ready && FruitFly.flight(p)==null && toss(p)==null,"rested");
                check(Friendship.of(p,pupil).affinity()==10,"friendship after reload");
            });
        }
    }
}
