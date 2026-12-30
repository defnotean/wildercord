package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.farm.ApiaryPiece;
import dev.wildercord.world.sites.farm.ShepherdPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.*;
import static dev.wildercord.folk.RoadTrip.Leg.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

/** Visit production pieces. Transfer the player between districts and
 * follow the actual workers to their own workstations. The last hit,
 * material supply, named wolf and fall height are test fixtures. */
public final class MossJourneyTest extends CrewWalkTest {
    private static final WardFolk CAL=WardFolk.ALL.stream().filter(f->f.story()!=null
        && f.story().gift()==Keepsake.PAW).findFirst().orElseThrow();
    private static final BlockPos WARD=CAL.house().at(0,16).offset(0,169,0);
    private record Bench(RoadHand role,BlockPos start,UUID worker){}
    private Bench loom,honey;
    private UUID cal;
    private Wolf guest;
    private BlockPos fire;
    private MossPatch saved;
    private long proof;
    private Quilt history;
    private boolean done;
    private int pocket;
    private MossPatch state(){return MossSleeve.read(user());}

    private void move(Vec3 at,Vec3 see){
        var p=user();
        var look=see.subtract(at.add(0,p.getEyeHeight(),0));
        p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-look.x,look.z)),
            (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
    }
    private void returnTo(BlockPos at,UUID whom){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            move(Vec3.atBottomCenterOf(at.south(3).above(2)),Vec3.atCenterOf(at));
        });
        world.getServer().waitFor(s->level.getEntity(whom)!=null,180);
        client.waitTicks(17);
    }
    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
    }

    private void timber(){
        square("moss_hill",11);
        world.getServer().runCommand("difficulty normal");
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            move(new Vec3(.5,169,.5),new Vec3(.5,170,3.5));
            p.setItemInHand(MAIN_HAND,Postbag.icon(Keepsake.PAW));
            check(!MossSleeve.earned(p),"borrowed paw counted");
            p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            var bear=MonsterContent.TIMBERMAUL_BEAR.create(level,EntitySpawnReason.COMMAND);
            bear.snapTo(.5,169,3.5);
            check(level.addFreshEntity(bear),"bear");
            bear.setHealth(1);
            check(bear.hurtServer(level,level.damageSources().playerAttack(p),500) && !bear.isAlive(),"last hit");
            proof=Postbag.record(p);
            check(MossSleeve.earned(p) && Postbag.held(Postbag.find(p))==Keepsake.PAW,"bear receipt");
            check(state()==null,"unvisited quilt");
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void patient(String name){meet(CAL.name(),"moss_"+name,c->c.ward()==CAL);}
    private void ask(){
        int x=WARD.getX(),z=WARD.getZ();
        street("cal_moss",x-26,z-26,x+26,z+26);
        time(5800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->cal=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(WARD).inflate(30),
            c->c.ward()==CAL).getFirst().getUUID());
        patient("door");
        pick(0);pick(0);
        server(()->{
            history=Quilt.read(user());
            check(history.done(Keepsake.PAW) && !history.turned(Keepsake.PAW) && state()==null,"sewing alone");
        });
        pick(4);pick(1);picture("moss_jays");
        pick(0);
        server(()->check(!state().spruce() && !state().both(),"first request"));
        leave();
    }

    private Villager worker(Bench bench){return (Villager)level.getEntity(bench.worker());}
    private void face(Villager m){
        var p=user();
        var mid=m.position();
        var a=trip(m);
        int start=a==null?0:2+(int)Math.round(Math.atan2(a.stop().getX()+.5-mid.x,
            a.stop().getZ()+.5-mid.z)*4/Math.PI);
        // A person can be standing in a doorway on a path block.
        // Pick a separate, supported and unobstructed visitor position.
        for(int r:new int[]{2,3,1})for(int i:new int[]{0,4,-1,1,-2,2,3,5}){
            double angle=(i+start)*Math.PI/4;
            var see=mid.add(r*Math.sin(angle),0,r*Math.cos(angle));
            for(double y:new double[]{Math.rint(mid.y),Math.floor(mid.y),Math.floor(mid.y)+1,
                    Math.rint(mid.y)-1,Math.rint(mid.y)-.0625,mid.y}){
                var feet=new Vec3(see.x,y,see.z);
                var box=p.getBoundingBox().move(feet.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.16,0)))continue;
                if(level.getBlockState(BlockPos.containing(feet.add(0,-.14,0))).is(Blocks.CAMPFIRE))continue;
                move(feet,mid.add(0,1.13,0));
                if(near(p,m))return;
            }
        }
        throw new AssertionError("no view of "+mid);
    }
    private void greet(Bench bench,boolean here){
        server(()->{
            var m=worker(bench);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            check(m.isAlive() && !m.isNoAi() && RoadHand.look(m)==bench.role(),"clerk");
            face(m);
            check(here?trip(m).leg()==HERE:RoadReplies.freeToTalk(m,p),"clerk unavailable "+trip(m));
            check(FolkTalk.greet(p,m),"road conversation");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(here?2:3);
    }
    private void follow(Bench bench,boolean back){
        done=false;
        for(int i=0;i<165 && !done;i++){
            server(()->{
                var m=worker(bench);
                var a=trip(m);
                check(back || a!=null && a.leg()!=BACK,"stopped short "+a+" "+m.position());
                done=back?a==null:a.leg()==HERE;
                if(user().distanceToSqr(m)>10 || !user().hasLineOfSight(m))face(m);
            });
            if(!done)client.waitTicks(4);
        }
        server(()->{
            var m=worker(bench);
            check(done,"visit failed "+bench.role()+" "+trip(m));
            if(!back)check(RoadCompany.at(m,trip(m).stop()) && RoadSurvey.table(level,bench.role(),trip(m).feature()),
                "wrong work surface");
        });
    }
    private Bench make(RoadHand job){
        boolean fleece=job==SHEPHERD;
        if(fleece)mount("moss_fold",new ShepherdPiece(0,0,Direction.SOUTH),0);
        else mount("moss_house",new ApiaryPiece(0,0,Direction.SOUTH),0);
        client.waitTicks(15);
        var bench=world.getServer().computeOnServer(s->{
            var tile=BlockPos.containing(fleece?pos(7,1,11):pos(9,2,8));
            var m=level.getEntitiesOfClass(Villager.class,new AABB(tile).inflate(16),
                v->RoadHand.look(v)==job).getFirst();
            var bag=user().getInventory();
            bag.setItem(7,new ItemStack(Items.FEATHER));
            bag.setSelectedSlot(7);
            int index=12;
            for(var part:RoadCraft.forHand(job).parts())bag.setItem(index++,new ItemStack(part.material(),part.cost()));
            return new Bench(job,tile,m.getUUID());
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(4);
        greet(bench,false);
        Vec3 atCounter=world.getServer().computeOnServer(s->worker(bench).position());
        pick(1);
        picture("moss_why_"+job.id);
        client.waitTicks(14);
        server(()->check(worker(bench).position().distanceTo(atCounter)<.8 && near(user(),worker(bench)),
                "walked away during the order "+atCounter+" to "+worker(bench).position()));
        pick(0);
        server(()->{
            var a=trip(worker(bench));
            check(a!=null && a.activity()==RoadTrip.Activity.BENCH,"no bench "+job+" "+worker(bench).position());
            check(state().lesson().orElseThrow().matches(Life.identity(worker(bench)),job,a.started()),"order");
        });
        closePage();
        follow(bench,false);
        greet(bench,true);
        pick(0);
        closePage();
        client.waitTicks(24);
        server(()->check(trip(worker(bench)).leg()==MAKING && state().maker(job).isEmpty(),"too soon"));
        picture("moss_work_"+job.id);
        follow(bench,true);
        server(()->{
            var mark=state().maker(job).orElseThrow();
            check(mark.who().equals(Life.identity(worker(bench))) && !mark.heard() &&
                MossSleeve.piece(user(),state(),job)>=0,"workshop signature");
            check(!RoadCraft.supplies(user().getInventory(),RoadCraft.forHand(job).parts(),false),"free craft");
            check(!booked(user()) && worker(bench).getOffers().size()>0,"normal trade closed");
            user().setGameMode(GameType.SPECTATOR);
        });
        return bench;
    }

    private void fit(){
        returnTo(WARD,cal);
        server(()->{
            var bag=user().getInventory();
            var named=new ItemStack(Items.SPRUCE_SAPLING);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("Grandmother’s cutting"));
            bag.setItem(20,named);
            bag.setItem(21,new ItemStack(Items.WOOL.red()));
            bag.setItem(22,new ItemStack(Items.CANDLE));
        });
        patient("ready");
        pick(4);pick(0);
        server(()->{
            var bag=user().getInventory();
            check(!state().fitted() && state().both() && MossSleeve.piece(user(),state(),SHEPHERD)>=0
                && MossSleeve.piece(user(),state(),BEEKEEPER)>=0,"heard but no material");
            bag.setItem(23,new ItemStack(Items.SPRUCE_SAPLING,2));
        });
        pick(0);pick(0);
        picture("moss_stitch");
        server(()->{
            var p=user();
            var bag=p.getInventory();
            check(state().fitted() && state().camp().isEmpty() && state().falls()==0,"expected lining");
            check(bag.getItem(20).has(DataComponents.CUSTOM_NAME) && bag.getItem(23).getCount()==1
                && bag.getItem(21).is(Items.WOOL.red()) && bag.getItem(22).is(Items.CANDLE),"spent wrong pieces");
            check(MossSleeve.piece(p,state(),SHEPHERD)<0 && MossSleeve.piece(p,state(),BEEKEEPER)<0,"unspent");
            check(history.equals(Quilt.read(p)) && Postbag.record(p)==proof,"changed earlier progress");
        });
        pick(0);
        picture("moss_tutorial");
        leave();
    }
    private void equip(net.minecraft.world.item.Item item){
        var bag=user().getInventory();
        for(int i=0;i<36;i++)if(bag.getItem(i).is(item)){
            if(i>=9){
                var old=bag.getItem(4);
                bag.setItem(4,bag.getItem(i));
                bag.setItem(i,old);
                i=4;
            }
            pocket=i;
            bag.setSelectedSlot(i);
            return;
        }
        throw new AssertionError("missing "+item);
    }
    private void use(BlockPos tile){
        var hit=new BlockHitResult(Vec3.atCenterOf(tile).add(0,.47,0),Direction.UP,tile,false);
        var result=user().getMainHandItem().useOn(new UseOnContext(user(),MAIN_HAND,hit));
        check(result.consumesAction(),"use failed "+tile+" "+result);
    }
    private void camp(){
        // A clear patch outside the apiary. Use the real first-square gift.
        returnTo(honey.start(),honey.worker());
        server(()->{
            var p=user();
            fire=honey.start().offset(-15,-1,1);
            check(QuiltFire.floor(level,fire) && QuiltFire.floor(level,fire.south(2)),"hearth "+fire);
            p.setGameMode(GameType.SURVIVAL);
            move(Vec3.atBottomCenterOf(fire.south(2)),Vec3.atCenterOf(fire));
            equip(Items.CAMPFIRE);
            use(fire.below());
            check(level.getBlockState(fire).is(Blocks.CAMPFIRE),"gift was not placed");
            equip(Postbag.CASE);
            use(fire);
            check(QuiltFire.at(p)!=null && state().camp().isEmpty(),"satchel");
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(pocket));
        client.waitTicks(57);
        server(()->check(state().camp().isEmpty(),"too early"));
        world.getServer().waitFor(s->state().falls()==1,155);
        server(()->{
            check(state().camp().orElseThrow().kind()==MossPatch.Kind.ALONE && state().warmth()==MossPatch.COLD,"solo");
            var spot=Vec3.atBottomCenterOf(fire.east().south());
            guest=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
            guest.snapTo(spot.x,spot.y,spot.z,12,0);
            guest.setCustomName(Component.literal("Barley"));
            guest.tame(user());
            guest.setOrderedToSit(true);
            guest.setInSittingPose(true);
            check(level.addFreshEntity(guest),"dog");
        });
        world.getServer().waitFor(s->state().falls()==2,156);
        client.waitFor(mc->MossRest.frame(mc.player)!=null && MossRest.frame(mc.player).shared()>=0,88);
        server(()->{
            var m=state().camp().orElseThrow();
            check(m.kind()==MossPatch.Kind.WOLF && m.guest().equals(Life.identity(guest))
                && m.where().equals(fire) && m.name().equals("Barley") && state().evenings()==1,"visitor "+m);
            check(guest.isOrderedToSit() && guest.isInSittingPose(),"overrode command");
            move(Vec3.atBottomCenterOf(fire.south(4)).add(-.33,0,0),Vec3.atCenterOf(fire).add(.35,-.25,1.12));
        });
        client.waitTicks(34);
        picture("moss_blanket");
        client.waitTicks(23);
        server(()->{
            check(Life.history(guest).memories().stream().filter(a->a.subject().equals("moss.blanket")).count()==1,
                "dog forgot or repeated");
            check(Life.history(user()).memories().stream().filter(a->a.subject().equals("moss.blanket")).count()==1,
                "visitor forgot or repeated");
            var c=level.getBlockState(fire);
            level.setBlock(fire,c.setValue(net.minecraft.world.level.block.CampfireBlock.LIT,false),3);
        });
        client.waitFor(mc->QuiltFire.at(mc.player)==null && MossRest.frame(mc.player)==null,65);
    }

    private void carry(){
        var snow=fire.south(5);
        server(()->{
            level.setBlock(snow,Blocks.POWDER_SNOW.defaultBlockState(),3);
            move(Vec3.atBottomCenterOf(snow),Vec3.atCenterOf(fire));
            user().setTicksFrozen(11);
        });
        client.waitTicks(15);
        server(()->{
            check(state().warmth()<MossPatch.COLD && user().getTicksFrozen()<=11,"no insulation "+state().warmth()
                +" frozen "+user().getTicksFrozen()+" at "+user().position());
            check(state().falls()==2 && !user().hasEffect(MobEffects.SLOW_FALLING),"spent a fold while standing");
            move(Vec3.atBottomCenterOf(fire.west(4)),Vec3.atCenterOf(fire));
        });
        client.waitTicks(12);
        // A real descent and a fresh crouch, with a satchel still in hand.
        server(()->{
            check(user().getMainHandItem().is(Postbag.CASE),"changed carrier");
            move(Vec3.atBottomCenterOf(fire.west(4).above(16)),Vec3.atCenterOf(fire));
        });
        world.getServer().waitFor(s->user().fallDistance>=4.1,42);
        server(()->check(state().falls()==2,"automatic catch"));
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            world.getServer().waitFor(s->user().hasEffect(MobEffects.SLOW_FALLING),35);
            client.waitTicks(9);
            server(()->check(state().falls()==1,"repeated catch"));
        }finally{keys.releaseKey(o->o.keyShift);}
        picture("moss_catch");
        world.getServer().waitFor(s->user().onGround(),195);
        server(()->{
            check(user().isAlive() && state().falls()==1 && Postbag.held(Postbag.find(user()))==Keepsake.PAW,
                "lost power or charge");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void news(Bench bench){
        returnTo(bench.start(),bench.worker());
        greet(bench,false);
        pick(0);picture("moss_news_"+bench.role().id);
        server(()->{
            var maker=state().maker(bench.role()).orElseThrow();
            check(maker.heard() && Life.identity(worker(bench)).equals(maker.who()),"wrong news");
        });
        leave();
    }
    private void tell(){
        world.getServer().runCommand("time add 48000");
        returnTo(WARD,cal);
        patient("rested");
        pick(4);pick(0);
        server(()->check(state().told() && !state().wool().orElseThrow().heard() &&
            !state().wax().orElseThrow().heard(),"heard news without returning"));
        pick(0);picture("moss_memory");
        leave();
        news(loom);
        server(()->check(!state().wax().orElseThrow().heard(),"wax knew without a visit"));
        news(honey);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            saved=state();
            check(history.equals(Quilt.read(user())) && Postbag.record(user())==proof,"quilt changed");
            System.out.println("MOSS bear, bedside, signed red wool and candle, fitting, solo, Barley, snow, fall, reports "+saved);
        });
    }
    @Override protected void record(){
        timber();
        ask();
        loom=make(SHEPHERD);
        honey=make(BEEKEEPER);
        fit();
        camp();
        carry();
        tell();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(Keepsake.PAW),340);
            client.waitTicks(32);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                check(saved.equals(state()) && state().falls()==1 && MossRest.frame(user())==null,"lost lining");
                check(Postbag.record(user())==proof && history.equals(Quilt.read(user())),"lost old story");
                check(worker(honey)!=null && Life.history(worker(honey)).memories().stream()
                    .anyMatch(a->a.subject().equals("moss.thanks.wax")),"missing craft reply");
            });
        }
    }
}
