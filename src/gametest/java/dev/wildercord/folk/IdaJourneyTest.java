package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.cast.Archivist;
import dev.wildercord.cast.Grimoire;
import dev.wildercord.cast.WorldResonances;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.content.ArchiveLecternBlockEntity;
import dev.wildercord.content.WildercordItems;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.player.Heart;
import dev.wildercord.spell.Secrets;
import dev.wildercord.world.ArchivePiece;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.travel.RuneLibraryPiece;
import dev.wildercord.world.sites.water.WatermillPiece;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.IdaIndex.Job;
import static dev.wildercord.folk.IdaIndex.Job.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadTrip.Leg.*;

/** Real city, boss room and both regional workplaces. Only the visitor
 * transfers between scenes. Phase-ending player hits are scripted. This
 * checks a return and its costs, not the skill needed to win a fight. */
public final class IdaJourneyTest extends CrewWalkTest {
    private static final WardFolk IDA=WardFolk.ALL.stream().filter(f->f.story()!=null &&
        f.story().gift()==Keepsake.LEDGER).findFirst().orElseThrow();
    private static final BlockPos BED=IDA.house().at(0,16).offset(0,169,0);
    private UUID ida,helper,scribe,miller;
    private BlockPos paper,mill,lectern;
    private IdaIndex stored;
    private Quilt quilt;
    private long proofs;
    private boolean reached;
    private int selection,bookAt;
    private IdaIndex state(){return IdaRain.read(user());}
    private IdaWeek date(){return state().week().orElseThrow();}
    private Villager worker(){return (Villager)level.getEntity(helper);}
    private OathholdCitizen neighbour(){return (OathholdCitizen)level.getEntity(ida);}
    private ArchiveLecternBlockEntity desk(){return (ArchiveLecternBlockEntity)level.getBlockEntity(lectern);}
    private int hints(){
        int count=0;
        for(var s:Secrets.ALL)if(Heart.discovered(user(),"hint:"+s.id()))count++;
        return count;
    }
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


    private void archive(){
        mount("ida_archive",new ArchivePiece(0,0,0,Direction.SOUTH),ArchivePiece.SURFACE);
        world.getServer().runCommand("difficulty normal");
        server(()->{
            lectern=BlockPos.containing(pos(20,3,77));
            check(desk()!=null && !desk().isSlain(),"archive lectern");
            var p=user();
            p.getInventory().clearContent();
            p.setGameMode(GameType.SURVIVAL);
            p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,320,4,false,false));
            move(pos(20,3,74),pos(20,5,77));
            check(!Keepsake.LEDGER.earned(Postbag.record(p)) && state()==null,"unearned");
        });
        world.getServer().waitFor(s->desk()!=null && desk().keeper()!=null &&
            level.getEntity(desk().keeper()) instanceof Archivist,160);
        picture("ida_lectern");
        for(int i=0;i<3;i++){
            int n=i;
            server(()->{
                var keeper=(Archivist)level.getEntity(desk().keeper());
                check(keeper!=null && !keeper.isNoAi() && keeper.isAlive(),"keeper "+n);
                check(keeper.hurtServer(level,level.damageSources().playerAttack(user()),4096),"phase "+n);
                check(keeper.isAlive()==(n<2),"phase boundary "+n+" "+keeper.getHealth());
                check((n==2)==Keepsake.LEDGER.earned(Postbag.record(user())),"receipt before victory");
            });
            if(i<2)client.waitTicks(56);
        }
        server(()->{
            check(desk().isSlain() && Postbag.held(Postbag.find(user()))==Keepsake.LEDGER,"real gift");
            proofs=Postbag.record(user());
            user().removeEffect(MobEffects.RESISTANCE);
            user().setGameMode(GameType.SPECTATOR);
        });
        world.getServer().runCommand("difficulty peaceful");
    }
    private void ward(){
        int x=BED.getX(),z=BED.getZ();
        street("tin_cup",x-26,z-26,x+26,z+26);
        time(4800);
        loaded(x,0,z);
        world.getServer().waitFor(s->user().tickCount-Math.max(user().getLastHurtByMobTimestamp(),
            user().getLastHurtMobTimestamp())>=108,140);
        server(()->ida=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(BED).inflate(30),
            c->c.ward()==IDA).getFirst().getUUID());
    }
    private void wake(String name){
        returnTo(BED,ida);
        meet(IDA.name(),"ida_"+name,c->c.ward()==IDA);
    }

    private void later(int days){
        world.getServer().runCommand("time add "+(days*24000));
        long due=world.getServer().computeOnServer(s->level.getGameTime()+1201);
        world.getServer().runCommand("tick sprint 1202t");
        world.getServer().waitFor(s->level.getGameTime()>=due,1350);
        world.getServer().runCommand("tick sprint stop");
    }
    private void permission(){
        wake("margin");
        pick(0);pick(1);pick(4);
        picture("ida_first_rain");
        server(()->{
            quilt=Quilt.read(user());
            check(quilt.turned(Keepsake.LEDGER) && IdaRain.earned(user()) && state()==null,"stitch");
        });
        pick(1);
        server(()->check(state()!=null && state().thinking(),"permission was presumed"));
        pick(0);pick(1);
        server(()->check(state().thinking(),"asked again too soon"));
        leave();
        later(1);
        wake("decision");
        pick(4);pick(1);
        picture("ida_permission");
        pick(0);
        server(()->check(state().signed() && state().drops() && !state().active(),"name"));
        leave();
    }
    private void local(Job job){
        if(job==SHEET)mount("ida_paper",new RuneLibraryPiece(0,0,0,Direction.SOUTH),0);
        else mount("ida_mill",new WatermillPiece(0,0,0,Direction.SOUTH),WatermillPiece.BASE);
        server(()->{
            var at=BlockPos.containing(job==SHEET?pos(4,1,6):pos(7,WatermillPiece.BASE+1,4));
            var people=level.getEntitiesOfClass(Villager.class,new AABB(at).inflate(8),
                a->RoadHand.look(a)==IdaWorkshop.role(job));
            check(people.size()==1,"workshop "+job+" "+at);
            helper=people.getFirst().getUUID();
            if(job==SHEET){paper=at;scribe=helper;}
            else{mill=at;miller=helper;}
        });
        client.waitTicks(13);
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


    private void talk(Job job,boolean here){
        server(()->{
            var p=user();
            var maker=worker();
            check(maker!=null && !maker.isNoAi() && RoadHand.look(maker)==IdaWorkshop.role(job),"worker");
            p.setGameMode(GameType.SURVIVAL);
            face(maker);
            check(here?trip(maker).leg()==HERE:RoadReplies.freeToTalk(maker,p),"available "+trip(maker));
            var menu=RoadVoice.find(maker).page(p,0,FolkTalk.book(p)).menu();
            check(menu.size()<=6,"too many answers "+menu);
            selection=-1;
            for(int i=0;i<menu.size();i++)
                if(menu.get(i).next()==(here?RoadStories.VISIT:IdaWorkshop.OPEN))selection=i;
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

    private void craft(Job job){
        local(job);
        server(()->{
            var bag=user().getInventory();
            bag.setItem(7,new ItemStack(Items.FEATHER));
            bag.setSelectedSlot(7);
            int at=job==SHEET?14:15;
            check(bag.getItem(at).isEmpty(),"fixture pack");
            bag.setItem(at,new ItemStack(job==SHEET?Items.SUGAR_CANE:Items.WHEAT,3));
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(6);
        talk(job,false);
        pick(1);
        picture("ida_why_"+job.id());
        pick(0);
        server(()->{
            var a=trip(worker());
            check(a!=null && a.activity()==RoadTrip.Activity.BENCH && !a.quiet(),
                "commission "+job+" "+worker().position()+" "+a);
            var block=level.getBlockState(a.feature());
            check(block.is(job==SHEET?Blocks.DARK_OAK_FENCE:Blocks.BARREL),"not the actual station "+block);
            var task=state().working().orElseThrow();
            check(task.worker().equals(Life.identity(worker())) && task.time()==a.started(),"time");
        });
        closePage();
        follow(false);
        talk(job,true);
        pick(0);
        closePage();
        client.waitTicks(21);
        server(()->check(state().made(job).isEmpty(),"credited before work"));
        picture("ida_press_"+job.id());
        follow(true);
        server(()->{
            check(state().own(job,Life.identity(worker())) && state().working().isEmpty(),"made "+job);
            check(IdaAlmanac.slot(user(),state(),job)>=0,"marked batch "+job);
            check(!booked(user()) && !worker().getOffers().isEmpty(),"ordinary merchant");
            var bag=user().getInventory();
            check(!bag.getItem(job==SHEET?14:15).is(job==SHEET?Items.SUGAR_CANE:Items.WHEAT),"no material debit");
            user().setGameMode(GameType.SPECTATOR);
        });
    }

    private int calendar(){
        int index=-1;
        var bag=user().getInventory();
        for(int k=0;k<36;k++)if(IdaAlmanac.marked(bag.getItem(k))){
            check(index<0,"duplicate calendar");
            index=k;
        }
        return index;
    }
    private void bind(){
        wake("binding");
        pick(4);pick(0);
        server(()->{
            var p=user();var bag=p.getInventory();
            check(!state().active() && state().supplied() && calendar()<0,"free birthday");
            check(IdaAlmanac.slot(p,state(),SHEET)>=0 && IdaAlmanac.slot(p,state(),BREAD)>=0,"lost either signature");
            var marked=new ItemStack(Items.EGG);
            marked.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Keep"));
            bag.setItem(18,marked);
            bag.setItem(19,new ItemStack(Items.SUGAR));
        });
        pick(0);pick(0);
        server(()->{
            var bag=user().getInventory();
            check(!state().active() && bag.getItem(19).is(Items.SUGAR) && bag.getItem(18).is(Items.EGG),"named egg");
            bag.setItem(20,new ItemStack(Items.EGG));
        });
        pick(0);pick(0);
        server(()->{
            var p=user();var bag=p.getInventory();
            check(state().active() && date().waiting() && !date().poured(),"date");
            check(IdaAlmanac.slot(p,state(),SHEET)<0 && IdaAlmanac.slot(p,state(),BREAD)<0,"free book");
            check(!bag.getItem(19).is(Items.SUGAR) && !bag.getItem(20).is(Items.EGG)
                && bag.getItem(18).has(DataComponents.CUSTOM_NAME),"wrong material");
            bookAt=calendar();
            check(bookAt>=0,"calendar");
            var book=bag.getItem(bookAt);
            var words=book.get(DataComponents.WRITTEN_BOOK_CONTENT);
            check(words!=null && words.author().equals("Ida") && words.pages().size()==3,"signed");
            check(IdaAlmanac.matches(state(),book) && !IdaAlmanac.matches(null,book),"private calendar");
            var copy=IdaAlmanac.bind(IdaIndex.ask(BED,true,0,5).grant(false,0,6));
            check(!IdaAlmanac.matches(state(),copy) && copy.get(DataComponents.WRITTEN_BOOK_CONTENT).author().equals("Tin Cup"),
                "foreign folded copy");
        });
        picture("ida_bound");
        leave();
        world.getServer().runCommand("weather rain 900");
        world.getServer().waitFor(s->level.isRaining() &&
            IdaRain.rain(level).dates().contains(IdaRain.day(user())),168);
        server(()->check(IdaRain.current(user()).week().orElseThrow().waiting(),"rain on binding day"));
        world.getServer().runCommand("time add 24000");
        world.getServer().waitFor(s->IdaRain.rain(level).dates().contains(IdaRain.day(user())),95);
        server(()->{
            var next=IdaRain.current(user()).week().orElseThrow();
            check(next.today(IdaRain.day(user()))==0 && !next.poured(),"did not use weather");
        });
        world.getServer().runCommand("weather clear");
    }
    private void slice(){
        wake("birthday");
        pick(4);pick(0);
        picture("ida_wish");
        server(()->check(date().visits()==0 && !IdaPlate.busy(neighbour()),"read without choosing"));
        pick(1);
        int actor=world.getServer().computeOnServer(s->neighbour().getId());
        client.waitFor(mc->mc.level.getEntity(actor) instanceof OathholdCitizen c && IdaPlate.mark(c)>=0,55);
        client.waitTicks(14);
        picture("ida_candle");
        client.waitTicks(39);
        picture("ida_share");
        server(()->{
            check(date().visits()==1 && date().answers()==1 && date().studies()==0,"slice or answer");
            check(IdaPlate.busy(neighbour()) && (IdaPlate.mark(neighbour())&15)==1,"synchronised serving");
            check(!date().free(IdaRain.day(user()),level.getGameTime()),"two slices");
            check(Grimoire.hintsLeft(user()),"test requires a new grimoire");
            var bag=user().getInventory();
            bag.setItem(21,new ItemStack(Items.PAPER,2));
            bag.setItem(22,new ItemStack(Items.INK_SAC,2));
            selection=hints();
        });
        pick(0);pick(0);
        picture("ida_riddle");
        server(()->{
            var bag=user().getInventory();
            check(date().studies()==1 && hints()==selection+1 && bag.getItem(21).getCount()==1
                && bag.getItem(22).getCount()==1,"first study");
            check(Life.history(neighbour()).memories().stream().anyMatch(m->m.subject().equals("ida.cake.b.0")),"her memory");
        });
        leave();
        wake("same_day");
        pick(4);pick(0);
        server(()->check(date().studies()==1 && hints()==selection+1 && user().getInventory().getItem(21).getCount()==1,
            "no free second study"));
        leave();
    }
    private void report(Job job){
        helper=job==SHEET?scribe:miller;
        returnTo(job==SHEET?paper:mill,helper);
        server(()->user().getInventory().setSelectedSlot(7));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(7));
        client.waitTicks(4);
        talk(job,false);
        server(()->check((state().thanked()&job.bit)==0,"heard before being told"));
        pick(0);
        picture("ida_thanks_"+job.id());
        server(()->{
            check((state().thanked()&job.bit)!=0,"outcome "+job);
            check(Life.history(worker()).memories().stream().anyMatch(m->m.subject().equals("ida.thanks."+job.id())),
                "maker memory "+job);
        });
        leave();
    }
    private int blanks(){
        int n=0;
        for(int i=0;i<36;i++){
            var item=user().getInventory().getItem(i);
            if(item.is(WildercordItems.BLANK_RUNE))n+=item.getCount();
        }
        return n;
    }
    private void revisit(){
        later(7);
        wake("week_later");
        pick(4);pick(1);
        picture("ida_chair");
        server(()->{
            check(date().visits()==1 && date().answers()==1 && state().thanked()==3 && date().past(IdaRain.day(user())),
                "simulated attendance");
            check(!IdaPlate.busy(neighbour()) && date().due(IdaRain.day(user()),level.getGameTime()),"second margin");
            selection=(Grimoire.hintsLeft(user())?1:0)+(WorldResonances.hintsLeft(user())?1:0);
            bookAt=blanks();
        });
        pick(0);pick(0);pick(selection);
        picture("ida_weekly");
        server(()->{
            var p=user();
            stored=state();
            check(date().studies()==2 && blanks()==bookAt+3 && calendar()>=0,"blank runes");
            check(Postbag.record(p)==proofs && Quilt.read(p).equals(quilt),"changed keepsake");
        });
        closePage();
        server(()->{
            var p=user();
            var bag=p.getInventory();
            int old=calendar();
            var spare=bag.getItem(6);
            bag.setItem(6,bag.getItem(old));
            if(old!=6)bag.setItem(old,spare);
            bag.setSelectedSlot(6);
            p.setShiftKeyDown(true);
            try{
                check(UseItemCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND).consumesAction(),"read calendar");
            }finally{p.setShiftKeyDown(false);}
            check(state().equals(stored),"read changed date");
            System.out.println("IDA named by consent, real flour and press, rain, one slice, one answer, two makers, two margins "+stored);
        });
    }

    @Override protected void record(){
        archive();
        ward();
        permission();
        craft(SHEET);
        craft(BREAD);
        bind();
        slice();
        report(SHEET);
        report(BREAD);
        revisit();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).done(Keepsake.LEDGER),340);
            client.waitTicks(36);
            reopened.getServer().runOnServer(s->{
                level=s.overworld();
                check(stored.equals(state()) && stored.equals(IdaRain.current(user())),"calendar reload");
                check(neighbour()!=null && !IdaPlate.busy(neighbour()),"stuck plate");
                check(Postbag.record(user())==proofs && Quilt.read(user()).equals(quilt),"lost receipt");
                check(calendar()>=0 && IdaAlmanac.matches(stored,user().getInventory().getItem(calendar())),"lost book");
                check(IdaRain.rain(level).dates().contains(date().start()),"lost weather");
            });
        }
    }
}
