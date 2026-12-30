package dev.wildercord.folk;

import dev.wildercord.aura.world.AshenStag;
import dev.wildercord.aura.world.AshenStagRules;
import dev.wildercord.aura.world.CinderAntler;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.cooking.Meals;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.dungeons.AshenGladePiece;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.farm.HerbalistPiece;
import dev.wildercord.world.sites.farm.OrchardPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.JoryDiary.Step.*;
import static dev.wildercord.folk.JoryHarvest.*;
import static dev.wildercord.folk.RoadCompany.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Controlled transfers between real structures. Script the last blow,
 * bone meal and elapsed time. Use the actual client, ordinary sapling
 * placement, live inventory, conversation screens and structure checks. */
public class JoryJourneyTest extends CrewWalkTest {
    private static final WardFolk PATIENT=WardFolk.ALL.stream().filter(f->f.story()!=null &&
        f.story().gift()==Keepsake.ANTLERS).findFirst().orElseThrow();
    private static final BlockPos BED=PATIENT.house().at(0,16).offset(0,169,0);
    private UUID jory,herbalist,stag;
    private BlockPos porch,horn,first,second,pot,mill;
    private Quilt quilt;
    private long proofs;
    private JoryDiary stored;
    private int selection;
    protected boolean food(){return false;}
    private String id(){return food()?"jory_winter_":"jory_shelter_";}
    private JoryDiary state(){return JoryGraft.read(user());}
    private Villager worker(){return (Villager)level.getEntity(herbalist);}
    private AshenStag guardian(){return (AshenStag)level.getEntity(stag);}
    private void move(Vec3 at,Vec3 see){
        var p=user();
        var look=see.subtract(at.add(0,p.getEyeHeight(),0));
        p.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),
            (float)Math.toDegrees(Math.atan2(-look.x,look.z)),
            (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())),false);
    }
    private void arrive(BlockPos at,UUID actor){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            move(Vec3.atBottomCenterOf(at.south(2).above(2)),Vec3.atCenterOf(at));
        });
        world.getServer().waitFor(s->actor==null?level.isLoaded(at):level.getEntity(actor)!=null,240);
        client.waitFor(mc->mc.level.hasChunkAt(at) && !mc.level.getBlockState(at.below()).isAir(),240);
        client.waitTicks(18);
    }
    private void ward(){
        int x=BED.getX(),z=BED.getZ();
        street("hazel",x-26,z-26,x+26,z+26);
        time(4800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->jory=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(BED).inflate(30),
            c->c.ward()==PATIENT).getFirst().getUUID());
    }
    private void wake(String name){
        arrive(BED,jory);
        meet(PATIENT.name(),id()+name,c->c.ward()==PATIENT);
    }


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



    private void talk(){
        arrive(porch,herbalist);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(7);
            var v=worker();
            face(v);
            check(RoadReplies.freeToTalk(v,p),"idle herbalist");
            var menu=RoadVoice.find(v).page(p,0,FolkTalk.book(p)).menu();
            selection=-1;
            for(int i=0;i<menu.size();i++)if(menu.get(i).next()==JoryTeacher.OPEN)selection=i;
            check(selection>=0 && menu.size()<=6 && FolkTalk.greet(p,v),"garden choice "+menu);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(selection);
    }
    private void aim(Vec3 point){
        client.runOnClient(mc->{
            var p=mc.player;
            var v=point.subtract(p.getEyePosition());
            p.setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));
            p.setXRot((float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance())));
        });
        client.waitTicks(3);
    }
    private void shift(boolean low){
        client.runOnClient(mc->mc.options.keyShift.setDown(low));
        client.waitTicks(5);
    }
    private void slot(int index){
        // A stage can issue supplies on the server while the client still
        // remembers the last hotbar slot from before the journey.
        client.runOnClient(mc->{
            mc.player.getInventory().setSelectedSlot(index);
            mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(index));
        });
        world.getServer().waitFor(s->user().getInventory().getSelectedSlot()==index,44);
        client.waitTicks(3);
        server(()->check(user().getInventory().getSelectedSlot()==index,"wrong slot "+index));
    }
    private void stand(BlockPos feet,Vec3 target){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            move(Vec3.atBottomCenterOf(feet),target);
        });
        client.waitTicks(6);
    }
    private void click(BlockPos tile){
        Vec3 point=Vec3.atCenterOf(tile);
        if(tile.equals(horn))point=point.add(0,-.25,0);
        if(tile.equals(first.below()) || tile.equals(second.below()))point=point.add(0,.49,0);
        if(tile.equals(mill))point=point.add(0,-.4,0);
        var end=point;
        aim(end);
        client.runOnClient(mc->{
            var p=mc.player;
            var hit=mc.level.clip(new ClipContext(p.getEyePosition(),end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
            check(hit.getType()==HitResult.Type.BLOCK && tile.equals(hit.getBlockPos()),"obstruction "+tile+" "+hit);
            mc.gameMode.useItemOn(p,MAIN_HAND,hit);
        });
        client.waitTicks(5);
    }
    private void glade(){
        world.getServer().runCommand("difficulty normal");
        var place=new AshenGladePiece(0,0,0,Direction.SOUTH);
        mount(id()+"glade",place,AshenGladePiece.F);
        server(()->{
            horn=place.localPosition(24,9,26);
            first=horn.east(39);
            second=horn.west(39);
            var p=user();
            p.getInventory().clearContent();
            var boss=level.getEntitiesOfClass(AshenStag.class,new AABB(horn).inflate(12)).getFirst();
            stag=boss.getUUID();
            p.setGameMode(GameType.SURVIVAL);
            move(Vec3.atBottomCenterOf(horn.north(6)),boss.getEyePosition());
            check(!CinderAntler.bound(p) && !Keepsake.ANTLERS.earned(Postbag.record(p)),"empty");
            boss.hurtServer(level,level.damageSources().playerAttack(p),1);
        });
        world.getServer().waitFor(s->guardian()!=null && !AshenStagRules.scripted(guardian().move()),125);
        server(()->{
            var p=user();
            var boss=guardian();
            check(!boss.isNoAi() && boss.isAlive() && JorySite.guarded(level,horn),"live keeper");
            boss.setHealth(1);
            if(!boss.hurtServer(level,level.damageSources().playerAttack(p),700))
                boss.hurtServer(level,level.damageSources().playerAttack(p),700);
            check(!boss.isAlive(),"controlled last hit");
            check(Keepsake.ANTLERS.earned(Postbag.record(p)),"personal antlers");
            proofs=Postbag.record(p);
            var bag=p.getInventory();
            int ix=0;
            while(ix<36 && !bag.getItem(ix).is(Postbag.CASE))ix++;
            check(ix<36,"satchel");
            p.setItemInHand(OFF_HAND,bag.removeItem(ix,1));
            for(int i=0;i<9;i++)if(!bag.getItem(i).isEmpty())bag.setItem(9+i,bag.removeItem(i,bag.getItem(i).getCount()));
            bag.setItem(2,new ItemStack(Items.BIRCH_SAPLING,2));
            bag.setItem(3,new ItemStack(Items.OAK_SAPLING,2));
            bag.setItem(5,new ItemStack(Items.BONE_MEAL,64));
            bag.setItem(6,new ItemStack(Items.CHARCOAL));
            bag.setItem(7,new ItemStack(Items.FEATHER));
            bag.setItem(18,new ItemStack(Items.HONEYCOMB));
            bag.setItem(19,new ItemStack(Items.BOWL,2));
            var apple=new ItemStack(Items.APPLE);
            apple.set(DataComponents.CUSTOM_NAME,Component.literal("Seed stock"));
            bag.setItem(20,apple);
            check(JorySite.horn(level,horn) && !JorySite.guarded(level,horn),"unsealed glade "+horn);
            p.inventoryMenu.broadcastChanges();
        });
        world.getServer().runCommand("difficulty peaceful");
        client.waitTicks(24);
        stand(horn.north(2),Vec3.atCenterOf(horn));
        slot(8);
        click(horn);
        server(()->{
            var p=user();
            check(CinderAntler.bound(p),"original antler");
            check(Postbag.carry(p,Keepsake.ANTLERS.slot) && Postbag.held(p.getOffhandItem())==Keepsake.ANTLERS,"attuned");
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void start(){
        wake("thread");
        pick(0);pick(food()?1:0);pick(4);
        server(()->{
            quilt=Quilt.read(user());
            check(quilt.turned(Keepsake.ANTLERS)==food() && JoryGraft.earned(user()) && state()==null,"sewn");
        });
        picture(id()+"permission");
        pick(food()?1:0);
        server(()->check(state().pear()==food() && state().named()!=food() && state().step()==ASK,"name"));
        leave();
    }
    private void cottage(){
        var house=new HerbalistPiece(0,0,Direction.SOUTH);
        mount(id()+"teacher",house,0);
        server(()->{
            porch=house.localPosition(8,1,3);
            var people=level.getEntitiesOfClass(Villager.class,new AABB(porch).inflate(14),
                m->RoadHand.look(m)==RoadHand.HERBALIST);
            check(people.size()==1,"herbalist "+porch);
            herbalist=people.getFirst().getUUID();
            check(JorySite.cottage(level,worker())!=null,"real cottage");
        });
        talk();
        picture(id()+"lesson");
        pick(0);
        server(()->check(state().owns(Life.identity(worker())) && state().step()==TRACE,"first lesson"));
        leave();
    }

    private void orchard(){
        var orchard=new OrchardPiece(0,0,Direction.SOUTH);
        mount(id()+"press",orchard,0);
        server(()->{
            pot=orchard.localPosition(12,1,12);
            mill=orchard.localPosition(18,1,22);
            var press=JorySite.orchard(level,pot);
            check(press!=null && press.mill().equals(mill),"real orchard "+pot+" "+mill);
            var old=level.getBlockState(mill.below());
            try{
                level.setBlock(mill.below(),net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
                check(press.equals(JorySite.orchard(level,pot)),"old press must still work");
                level.setBlock(mill.below(),net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(),2);
                check(JorySite.orchard(level,pot)==null,"a missing floor cannot carry a press");
            }finally{
                level.setBlock(mill.below(),old,2);
            }
            check(press.equals(JorySite.orchard(level,pot)),"repaired floor");
        });
        arrive(pot,null);
        stand(pot.north(),Vec3.atCenterOf(pot));
        slot(6);
        shift(true);
        click(pot);
        server(()->check(state().step()==PRESS,"rubbing"));
        picture(id()+"rubbing");
        shift(false);
        stand(mill.north(2).east(),Vec3.atCenterOf(mill));
        shift(true);
        click(mill);
        server(()->check(state().step()==PRESS,"can't start at bottom"));
        click(mill.above());
        shift(false);
        client.waitTicks(15);
        shift(true);
        click(mill);
        server(()->check(state().step()==PRESS,"released early"));
        click(mill.above());
        client.waitTicks(14);
        click(mill);
        server(()->{
            var bag=user().getInventory();
            check(state().step()==PRESS && bag.getItem(20).has(DataComponents.CUSTOM_NAME),"named apple rejected");
            bag.setItem(21,new ItemStack(Items.APPLE));
        });
        click(mill.above());
        client.waitTicks(16);
        click(mill);
        server(()->check(state().step()==ANTLER && user().getInventory().getItem(21).isEmpty(),"press paid once"));
        picture(id()+"vat");
        shift(false);
    }
    private void grow(BlockPos root,int index,int count){
        stand(root.north(2),Vec3.atBottomCenterOf(root));
        slot(index);
        server(()->check(JorySite.plantable(level,root),"root beyond ward "+root));
        click(root.below());
        world.getServer().waitFor(s->state().ring().trees().size()==count,35);
        server(()->{
            var bag=user().getInventory();
            var tree=state().ring().trees().getLast();
            check(tree.at().equals(root) && bag.getItem(index).getCount()==1,"real placement");
            var meal=bag.getItem(5);
            for(int i=0;i<42 && level.getBlockState(root).is(JorySite.sapling(tree.kind())) && !meal.isEmpty();i++)
                BoneMealItem.growCrop(meal,level,root);
            check(level.getBlockState(root).is(JorySite.log(tree.kind())),"grew "+tree);
        });
        client.waitTicks(10);
        server(()->check(JorySite.live(level,state().ring().trees().getLast()),"living canopy "+root));
    }
    private void mark(BlockPos root){
        stand(root.north(2),Vec3.atCenterOf(root));
        slot(6);
        shift(true);
        click(root);
        shift(false);
    }
    private void advance(int days,int ticks){
        long due=world.getServer().computeOnServer(s->level.getGameTime()+ticks);
        world.getServer().runCommand("time add "+days*24000);
        world.getServer().runCommand("tick sprint "+ticks+"t");
        world.getServer().waitFor(s->level.getGameTime()>=due,ticks+180);
        world.getServer().runCommand("tick sprint stop");
    }
    private void pair(){
        arrive(horn,null);
        mark(horn);
        server(()->check(state().step()==GROW && state().ring().trees().isEmpty(),"cleared antler"));
        picture(id()+"horn");
        grow(first,2,1);
        grow(second,3,2);
        mark(second);
        server(()->check(state().ring().trees().stream().noneMatch(JoryRing.Shoot::seen),"same day too early"));
        advance(1,1205);
        mark(first);
        mark(first);
        server(()->check(state().step()==GROW && state().ring().trees().getFirst().seen()
            && !state().ring().trees().getLast().seen(),"one tree twice"));
        picture(id()+"new_leaves");
        mark(second);
        server(()->check(state().step()==REPORT && state().ring().pair(),"two leaves"));
        talk();
        pick(0);
        server(()->check(state().step()==HOME,"reported"));
        picture(id()+"rubbed");
        leave();
    }
    private void lesson(){
        wake("return");
        pick(4);
        picture(id()+"two_trees");
        pick(food()?1:0);
        server(()->check(state().step()==HOME && state().cache().isEmpty(),"preview"));
        picture(id()+"permanent");
        pick(0);
        server(()->check(state().learned() && state().fruit().supply()==2 &&
            state().fruit().gift()==(food()?Gift.ORCHARD:Gift.SHELTER),"deliberate"));
        leave();
    }
    private void air(float pitch){
        client.runOnClient(mc->mc.player.setXRot(pitch));
        client.waitTicks(4);
        client.runOnClient(mc->mc.gameMode.useItem(mc.player,MAIN_HAND));
        client.waitTicks(14);
    }
    private void basket(){
        arrive(first,null);
        stand(first.north(6),Vec3.atCenterOf(first));
        slot(6);
        shift(true);
        air(-68);
        server(()->check(state().fruit().full(),"lift alone"));
        if(food()){
            air(0);air(-72);
            server(()->{
                var bag=user().getInventory();
                check(state().fruit().full() && bag.getItem(19).getCount()==2,"bowls retained");
                bag.setItem(21,new ItemStack(Items.APPLE,2));
            });
            air(0);air(-68);
            server(()->{
                var bag=user().getInventory();
                check(bag.getItem(20).has(DataComponents.CUSTOM_NAME) && bag.countItem(Items.APPLE)==1
                    && bag.countItem(Items.BOWL)==0 && bag.countItem(Meals.MEALS.get("spiced_compote"))==2
                    && user().hasEffect(MobEffects.REGENERATION),"compote and healing");
            });
        }else{
            UUID[] pet={null};
            air(0);
            server(()->{
                var p=user();
                var dog=EntityTypes.WOLF.create(level,EntitySpawnReason.COMMAND);
                dog.snapTo(p.getX()+1.5,p.getY(),p.getZ()+1,45,0);
                dog.tame(p);
                dog.setOrderedToSit(true);
                level.addFreshEntity(dog);
                pet[0]=dog.getUUID();
                dog.igniteForTicks(120);
                p.igniteForTicks(120);
            });
            air(-70);
            server(()->{
                var dog=(net.minecraft.world.entity.LivingEntity)level.getEntity(pet[0]);
                check(dog!=null && !dog.isOnFire() && dog.hasEffect(MobEffects.FIRE_RESISTANCE)
                    && !user().isOnFire() && user().hasEffect(MobEffects.FIRE_RESISTANCE),"real refuge");
                check(state().fruit().last().orElseThrow().guests()==1,"present dog");
            });
        }
        air(-67);
        server(()->check(state().fruit().supply()==1 && state().fruit().used()==1,"one spend"));
        shift(false);
        aim(Vec3.atCenterOf(first.above(2)));
        picture(id()+"harvest");
        world.getServer().waitFor(s->user().hurtTime==0 && user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,150);
    }
    private void returnVisit(){
        wake("diary");
        pick(4);pick(0);
        server(()->check(!state().fruit().news(JORY) && state().fruit().news(HERB),"separate news"));
        picture(id()+"remember");
        leave();
        if(food()){
            advance(1,1205);
            arrive(first,null);
            mark(second);mark(first);
            server(()->check(state().fruit().full() && state().fruit().news(HERB),"refill without revealing"));
            picture(id()+"second_crop");
        }else{
            talk();
            pick(0);
            server(()->check(!state().fruit().news(HERB),"heard directly"));
            pick(0);pick(0);pick(0);
            server(()->check(state().waiting() && user().getInventory().countItem(Items.HONEYCOMB)==0,"wax"));
            picture(id()+"waiting");
            leave();
            advance(2,2410);
            talk();pick(0);
            server(()->check(state().fruit().full() && !state().waiting(),"one cutting"));
            picture(id()+"wrapped");
            leave();
        }
        server(()->{
            stored=state();
            check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt) && CinderAntler.bound(user()),"intact");
            check(user().getInventory().getItem(20).has(DataComponents.CUSTOM_NAME),"saved apple");
            System.out.println("JORY press, two vanilla trees, return, harvest and refill "+stored);
        });
    }
    @Override protected void record(){
        glade();
        ward();
        start();
        cottage();
        orchard();
        pair();
        lesson();
        basket();
        returnVisit();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(Keepsake.ANTLERS),340);
            client.waitTicks(36);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(stored.equals(state()),"persistent orchard");
                check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt) && CinderAntler.bound(user()),"old records");
                check(user().getInventory().getItem(20).has(DataComponents.CUSTOM_NAME),"seed apple");
            });
        }
    }
}
