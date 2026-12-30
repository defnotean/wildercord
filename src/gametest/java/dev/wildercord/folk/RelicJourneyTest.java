package dev.wildercord.folk;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Postbag;
import dev.wildercord.trials.*;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.mine.ProspectorCampPiece;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.trials.TrialSites;
import dev.wildercord.world.sites.water.NetweaverVillagePiece;
import dev.wildercord.world.sites.wilds.DawnPavilionPiece;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.RelicBook.*;
import static dev.wildercord.folk.RelicBook.Family.*;
import static dev.wildercord.folk.RelicBook.Relic.*;
import static dev.wildercord.folk.RelicBook.Stage.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadTrip.Leg.BACK;
import static dev.wildercord.folk.RoadTrip.Leg.HERE;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Real structures, progression, treasury, conversation screens, worker,
 * work, and client movement in the exercise. Scripted final hits and
 * transfers between sites. The second eligible player is a server fake. */
public class RelicJourneyTest extends CrewWalkTest {
    protected Family family(){return HANA;}
    protected boolean reverse(){return family()!=HANA;}
    private boolean apex(){return family()==NIKO;}
    private Relic order(){return family()==HANA?WEAPON:TOOL;}
    private final WardFolk patient=WardFolk.ALL.stream().filter(f->f.story()!=null &&
        f.story().gift()==family().gift).findFirst().orElseThrow();
    private final BlockPos bed=patient.house().at(0,16).offset(0,169,0);
    private UUID host,helper;
    private BlockPos porch,gate,center,chest;
    private int selection;
    private boolean reached;
    private long proofs;
    private Quilt quilt;
    private Story stored;
    private String id(){return "water_"+family().id()+(reverse()?"_b_":"_a_");}
    private Story state(){return RelicPress.story(user(),family());}
    private Villager worker(){return (Villager)level.getEntity(helper);}
    private TrialTreasuryBlockEntity vault(){return (TrialTreasuryBlockEntity)level.getBlockEntity(chest);}
    private RelicStudy study(){return RelicField.current(user());}
    private void move(Vec3 at,Vec3 see){
        var p=user();
        var look=see.subtract(at.add(0,p.getEyeHeight(),0));
        p.resetFallDistance();
        p.setDeltaMovement(Vec3.ZERO);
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
        int x=bed.getX(),z=bed.getZ();
        street(id()+"ward",x-26,z-26,x+26,z+26);
        time(4800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->host=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(bed).inflate(30),
            c->c.ward()==patient).getFirst().getUUID());
    }
    private void wake(String name){
        arrive(bed,host);
        meet(patient.name(),id()+name,c->c.ward()==patient);
        // The head can be correct while the rendered shoulders still face
        // the bed. Follow the first answer in the actual client as well.
        client.waitFor(mc->{
            if(!(mc.gui.screen() instanceof ConversationScreen) || mc.player==null
                    || !(mc.level.getEntity(host) instanceof OathholdCitizen speaker))return false;
            double dx=speaker.getX()-mc.player.getX(), dz=mc.player.getZ()-speaker.getZ();
            float toward=(float)Math.toDegrees(Math.atan2(dx,dz));
            float turn=dev.wildercord.client.oathhold.LampHands.facing(speaker,1);
            return speaker.ward()==patient && Math.abs(net.minecraft.util.Mth.wrapDegrees(toward-turn))<25;
        },15);
        picture(id()+name+"_reply");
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


    private void talk(boolean here){
        server(()->{
            var maker=worker();
            check(maker!=null && !maker.isNoAi() && RoadHand.look(maker)==family().job(),"worker");
            user().setGameMode(GameType.SURVIVAL);
            face(maker);
        });
        // A transfer from another site moves a spectator and changes game
        // mode. Wait for that client to be able to click this same villager.
        int id=world.getServer().computeOnServer(s->worker().getId());
        client.waitFor(mc->mc.player!=null && !mc.player.isSpectator() && mc.player.isAlive() &&
            mc.gui.screen()==null && mc.level.getEntity(id) instanceof Villager v && v.getUUID().equals(helper)
            && v.distanceToSqr(mc.player)<=16 && mc.player.hasLineOfSight(v),120);
        server(()->{
            var p=user();
            var maker=worker();
            check(maker.getId()==id && near(p,maker),"artisan changed on approach");
            check(here?trip(maker).leg()==HERE:RoadReplies.freeToTalk(maker,p),"available "+trip(maker));
            var menu=RoadVoice.find(maker).page(p,0,FolkTalk.book(p)).menu();
            check(menu.size()<=6,"too many answers "+menu);
            selection=-1;
            for(int i=0;i<menu.size();i++)
                if(menu.get(i).next()==(here?RoadStories.VISIT:RelicTable.OPEN))selection=i;
            check(selection>=0,"missing invitation "+menu);
            check(FolkTalk.greet(p,maker),"visit");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
        pick(selection);
    }
    private void follow(boolean home){
        reached=false;
        for(int i=0;i<162 && !reached;i++){
            server(()->{
                var maker=worker();
                var a=trip(maker);
                check(home || a!=null && a.leg()!=BACK,"left early "+a+" at "+maker.position());
                reached=home?a==null:a.leg()==HERE;
                if(user().distanceToSqr(maker)>10 || !user().hasLineOfSight(maker))face(maker);
            });
            if(!reached)client.waitTicks(4);
        }
        server(()->check(reached,"route in the workshop "+worker().position()+" "+trip(worker())));
    }

    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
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
        server(()->user().getInventory().setSelectedSlot(index));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(index));
        client.waitTicks(5);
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

    private static final class Visitor extends FakePlayer {
        Visitor(ServerLevel level,long who){super(level,new GameProfile(new UUID(139110,who),"CoopGuest"+who));}
    }
    private void placeTrial(boolean again){
        var at=new BlockPos(-480,169,again?-180:-400);
        server(()->{
            var trial=TrialSites.placeSanctum(level,at,Direction.NORTH,family().trial);
            check(trial!=null,"registered arena "+family());
            gate=trial.gatePosition();
            center=trial.arenaCenter();
            chest=trial.treasuryPosition();
        });
        arrive(gate,null);
    }
    private Vec3 inward(BlockPos from,double dist){
        var towards=center.subtract(from);
        return Vec3.atBottomCenterOf(from).add(new Vec3(towards.getX(),0,towards.getZ()).normalize().scale(dist));
    }
    private int count(ServerPlayer p,Relic item){
        return p.getInventory().countItem(RelicPress.relic(family(),item));
    }
    private int total(ServerPlayer p){return count(p,TOOL)+count(p,WEAPON);}
    private void challenge(boolean again){
        placeTrial(again);
        server(()->{
            var p=user();
            var bag=p.getInventory();
            p.setGameMode(GameType.SURVIVAL);
            bag.setSelectedSlot(8);
            move(inward(gate,2.5),Vec3.atCenterOf(gate));
            var entry=(TrialGateBlockEntity)level.getBlockEntity(gate);
            check(entry!=null && !entry.slain() && !vault().isUnlocked(),"new treasury");
            Visitor second=null;
            if(again){
                second=new Visitor(level,22);
                second.snapTo(center.getX()+5.5,center.getY(),center.getZ()+.5,0,0);
                second.setGameMode(GameType.SURVIVAL);
                p.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(second)));
                level.addNewPlayer(second);
                check(state().order().orElseThrow()==order() && total(p)==1,"pending order");
            }
            if(again && apex()){
                int i=0;
                while(i<36 && !bag.getItem(i).is(CoopTrialContent.ECLIPSE_SEAL))i++;
                check(i<36 && p.getMainHandItem().isEmpty(),"earned seal and empty hand");
                p.setItemInHand(MAIN_HAND,bag.removeItem(i,1));
                p.setShiftKeyDown(true);
            }
            try{entry.use(p,p.getMainHandItem());}finally{p.setShiftKeyDown(false);}
            check(entry.guardian()!=null && p.getMainHandItem().isEmpty(),"gate accepted");
            var boss=(Mob)level.getEntity(entry.guardian());
            check(boss!=null && boss.isAlive() && !boss.isNoAi(),"guardian");
            var pillar=RelicStudy.post(center,0);
            check(RelicHall.find(level,family(),pillar)==null,"active fight");
            move(Vec3.atBottomCenterOf(center.north(3)),boss.getEyePosition());
            if(second!=null)
                check(boss.hurtServer(level,level.damageSources().playerAttack(second),7),"cooperative hit");
            check(boss.hurtServer(level,level.damageSources().playerAttack(p),8000) && !boss.isAlive(),"last hit");
            var chestEntity=vault();
            check(entry.slain() && chestEntity.isUnlocked() && chestEntity.isApex()==(again && apex()),"tier");
            check(RelicHall.find(level,family(),pillar)!=null,"cleared sanctum");
            int owned=total(p),requested=count(p,order());
            var old=state();
            chestEntity.claim(p);
            check(total(p)==owned && state()==old,"out of reach");
            var look=inward(chest,3.5);
            move(look,Vec3.atCenterOf(chest));
            var guest=new Visitor(level,14);
            guest.setGameMode(GameType.SURVIVAL);
            guest.snapTo(look.x,look.y,look.z,0,0);
            chestEntity.claim(guest);
            check(total(guest)==0 && state()==old,"no reward to late arrival");
            if(second!=null){
                second.snapTo(look.x+1,look.y,look.z,0,0);
                chestEntity.claim(second);
                chestEntity.claim(second);
                check(total(second)==1 && RelicPress.story(second,family())==null && state()==old,"individual roll");
                second.discard();
            }
            chestEntity.claim(p);
            chestEntity.claim(p);
            check(total(p)==owned+1 && family().gift.earned(Postbag.record(p)),"one primary and proof");
            if(again){
                var result=state().last().orElseThrow();
                check(count(p,order())==requested+1 && state().stage()==RETURN && state().count()==1
                    && result.relic()==order() && result.vault().equals(chest) && result.apex()==apex()
                    && result.heard()==0 && state().order().isEmpty(),"fulfillment");
                check(bag.countItem(CoopTrialContent.SOVEREIGN_CROWN)==(apex()?1:0),"unchanged crown");
                check(bag.countItem(Items.DIAMOND)==(apex()?6:4),"unchanged materials");
            }else{
                check(state()==null,"unsolicited request");
                int ix=0;
                while(ix<36 && !bag.getItem(ix).is(Postbag.CASE))ix++;
                check(ix<36 && p.getOffhandItem().isEmpty(),"satchel");
                p.setItemInHand(OFF_HAND,bag.removeItem(ix,1));
                check(Postbag.carry(p,family().gift.slot) && Postbag.held(p.getOffhandItem())==family().gift,"selected");
                for(int i=0;i<9;i++)if(!bag.getItem(i).isEmpty())
                    bag.setItem(20+i,bag.removeItem(i,bag.getItem(i).getCount()));
                bag.setItem(7,new ItemStack(Items.FEATHER));
            }
        });
        client.waitTicks(10);
        picture(id()+(again?"delivery":"first"));
        server(()->user().setGameMode(GameType.SPECTATOR));
    }

    private void ask(){
        wake("sew");
        pick(0);pick(reverse()?1:0);pick(4);
        server(()->{
            proofs=Postbag.record(user());
            quilt=Quilt.read(user());
            check(quilt.turned(family().gift)==reverse() && RelicPress.earned(user(),family()) && state()==null,"sewn");
        });
        picture(id()+"choice");
        pick(family()==NIKO?1:0);
        server(()->check(state().stage()==INVITED && state().reverse()==reverse()
            && state().named()==(family()!=NIKO),"permission"));
        leave();
    }
    private void workshop(){
        var job=family().job();
        switch(family()){
            case HANA->mount(id()+"camp",new ProspectorCampPiece(0,0,0,Direction.SOUTH),0);
            case NIKO->mount(id()+"harbour",new NetweaverVillagePiece(0,0,0,Direction.SOUTH),NetweaverVillagePiece.BASE,Blocks.WATER);
            case MARA->mount(id()+"dawn",new DawnPavilionPiece(0,0,Direction.SOUTH),0);
        }
        server(()->{
            porch=BlockPos.containing(switch(family()){
                case HANA->pos(12,1,5);
                case NIKO->pos(6,NetweaverVillagePiece.DECK+1,6);
                case MARA->pos(9,1,5);
            });
        });
        // postProcess can add a villager before the chunk becomes
        // entity-ticking. Keep the one-maker assertion after admission.
        world.getServer().waitFor(s->level.isPositionEntityTicking(porch)
            && !level.getEntitiesOfClass(Villager.class,new AABB(porch).inflate(14),
                v->RoadHand.look(v)==job).isEmpty(),140);
        server(()->{
            var makers=level.getEntitiesOfClass(Villager.class,new AABB(porch).inflate(14),
                v->RoadHand.look(v)==job);
            check(makers.size()==1,"artisan "+job+" "+porch);
            helper=makers.getFirst().getUUID();
            var bag=user().getInventory();
            for(var part:RoadCraft.forHand(job).parts()){
                check(bag.countItem(part.material())==0,"clean fixture");
                check(bag.add(new ItemStack(part.material(),part.cost())),"room in fixture");
            }
        });
        arrive(porch,helper);
        slot(7);
        talk(false);
        picture(id()+"work");
        pick(0);
        server(()->{
            var a=trip(worker());
            check(a!=null && a.activity()==RoadTrip.Activity.BENCH && !a.quiet()
                && state().shop().same(Life.identity(worker()),a.feature(),a.started()),"bench "+a);
            var bench=level.getBlockState(a.feature());
            check(RoadSurvey.table(level,job,a.feature()) && RoadSurvey.clear(level,a.stop())
                    && a.stop().distSqr(a.feature())==1,"clear stance beside real table "+a);
            // A villager can start an unrelated walk after agreeing and
            // before the next appointment update. Let the real brain and
            // navigator arbitrate a second target beside the loom.
            if(bench.is(Blocks.LOOM)){
                var stroll=a.stop().offset(6,0,15);
                worker().getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET,
                    new net.minecraft.world.entity.ai.memory.WalkTarget(stroll,.55F,1));
            }
            System.out.println("RELIC workshop "+family()+" "+a.feature()+" from "+a.stop());
            check(bench.is(switch(family()){
                case HANA->Blocks.STRIPPED_SPRUCE_LOG;
                case NIKO->Blocks.LOOM;
                case MARA->Blocks.CHISELED_STONE_BRICKS;
            }),"job site "+bench);
        });
        closePage();
        follow(false);
        talk(true);
        pick(0);
        closePage();
        client.waitTicks(21);
        server(()->check(state().stage()==INVITED && !RelicPress.proof(user(),state()),"no advance credit"));
        picture(id()+"workshop");
        follow(true);
        server(()->{
            check(state().stage()==FIELD && RelicPress.proof(user(),state()),"actual crafted output");
            for(var part:RoadCraft.forHand(job).parts())
                check(user().getInventory().countItem(part.material())==0,"settled "+part);
            check(!booked(user()) && !worker().getOffers().isEmpty(),"available merchant");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void walk(Vec3 to){
        try{
            client.waitFor(mc->{
                var d=to.subtract(mc.player.position());
                boolean stop=d.horizontalDistanceSqr()<.32*.32;
                if(!stop){
                    mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
                    mc.player.setXRot(26);
                }
                mc.options.keyUp.setDown(!stop);
                return stop;
            },170);
        }finally{client.runOnClient(mc->mc.options.keyUp.setDown(false));}
        client.waitTicks(10);
    }
    private void bells(){
        shift(false);
        server(()->check(study()==null && state().stage()==FIELD,"released early"));
        shift(true);
        click(RelicStudy.post(center,0));
        for(int i=0;i<(reverse()?4:3);i++){
            int beat=i;
            world.getServer().waitFor(s->study()==null || level.getGameTime()>=study().cue(),78);
            server(()->check(study()!=null && study().step()==beat,"breath "+beat));
            shift(false);
            client.waitTicks(2);
            shift(true);
        }
    }
    private void steps(){
        shift(false);
        for(int i=0;i<7;i++){
            var target=world.getServer().computeOnServer(s->study()==null?null:study().target());
            if(target==null)break;
            walk(target);
            if(i==1)picture(id()+"foot");
        }
    }
    private void shields(){
        for(int i=0;i<4;i++){
            int leg=i;
            int next=world.getServer().computeOnServer(s->study().destination());
            shift(false);
            if(next<0){
                walk(Vec3.atBottomCenterOf(center));
                shift(true);
                client.waitTicks(16);
            }else{
                var post=RelicStudy.post(center,next);
                walk(inward(post.below(),2.9));
                shift(true);
                click(post);
            }
            if(i==1)picture(id()+"turn");
            server(()->check(leg==3?study()==null:study()!=null && study().step()==leg+1,"shield "+leg));
        }
    }
    private void exercise(){
        arrive(center,null);
        var post=RelicStudy.post(center,0);
        stand(center.offset(-10,0,-10),Vec3.atCenterOf(post));
        slot(7);
        server(()->check(RelicHall.find(level,family(),post)!=null && RelicPress.proof(user(),state())
            && Postbag.held(user().getOffhandItem())==family().gift,"returned to cleared trial"));
        try{
            shift(true);
            click(post);
            server(()->check(study()!=null && study().family==family() && study().reverse==reverse(),"first contact"));
            switch(family()){
                case HANA->bells();
                case NIKO->steps();
                case MARA->shields();
            }
        }finally{shift(false);}
        server(()->check(state().stage()==REPORT && study()==null && RelicPress.proof(user(),state()),"lesson"));
        picture(id()+"lesson");
        arrive(porch,helper);
        slot(7);
        talk(false);
        pick(0);
        server(()->check(state().stage()==HOME,"maker heard"));
        picture(id()+"home");
        leave();
    }

    private void commission(){
        wake("return");
        pick(4);pick(0);
        server(()->check(state().stage()==READY && state().order().isEmpty(),"offer retained"));
        picture(id()+"ask");
        pick(0);
        int choice=order()==WEAPON?0:1;
        pick(1-choice);
        server(()->check(state().stage()==READY,"preview is free"));
        pick(0);
        server(()->check(state().stage()==ORDERED && state().order().orElseThrow()!=order(),"first preference"));
        pick(0);pick(0);
        server(()->check(state().stage()==ORDERED,"cancellation requires confirmation"));
        pick(0);
        server(()->check(state().stage()==READY,"cancelled"));
        pick(0);pick(choice);pick(0);
        server(()->check(state().stage()==ORDERED && state().order().orElseThrow()==order(),"second preference"));
        picture(id()+"request");
        leave();
    }
    private void news(){
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,160);
        arrive(porch,helper);
        slot(7);
        talk(false);
        server(()->check(state().last().orElseThrow().heard()==0,"no knowledge by proximity"));
        pick(0);
        server(()->check(state().last().orElseThrow().heard()==TEACHER && state().stage()==RETURN,"direct report"));
        picture(id()+"thank");
        leave();
        wake("friend");
        pick(4);pick(0);
        server(()->check(state().last().orElseThrow().heard()==(TEACHER|HOST)
            && state().stage()==READY,"both know"));
        picture(id()+"both");
        pick(0);pick(order()==WEAPON?1:0);pick(0);
        server(()->{
            stored=state();
            check(stored.stage()==ORDERED && stored.count()==1 && stored.order().orElseThrow()!=order(),"next preference");
        });
        leave();
        arrive(chest,null);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            move(inward(chest,3.5),Vec3.atCenterOf(chest));
            retry();
        });
        client.waitTicks(6);
    }
    private void retry(){
        check(vault()!=null && vault().isUnlocked(),"treasury loaded");
        vault().claim(user());
        check(stored.equals(state()) && total(user())==2 && Postbag.record(user())==proofs
            && Quilt.read(user()).equals(quilt) && RelicPress.proof(user(),state()),"no repeat claim or lost order");
    }
    @Override protected void record(){
        world.getServer().runCommand("difficulty normal");
        server(()->user().getInventory().clearContent());
        challenge(false);
        ward();
        ask();
        workshop();
        exercise();
        commission();
        challenge(true);
        news();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(family().gift),340);
            client.waitTicks(36);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(!user().isSpectator() && chest.closerToCenterThan(user().position(),7.0),"in reach on reload");
                retry();
            });
        }
    }
}
