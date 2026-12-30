package dev.wildercord.world.sites.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.mixin.FishingHookAccessor;
import dev.wildercord.world.sites.FourBellsTest;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FlyBook.*;
import static dev.wildercord.world.sites.oathhold.FlyTurn.*;

/** Each run uses one real rotated tower, its residents and the existing
 * canal. Move the day only between shifts. Measure rather than set the
 * witness result. The Fire run shortens one lure wait, never the bite. */
public class FlyExchangeTest extends FourBellsTest {
    protected int corner(){return 0;}
    @Override protected int fieldOfView(){return 69;}
    private boolean solo(){return bend==3;}
    private boolean cast(){return bend==0 || bend==2;}
    private boolean buy(){return bend==0;}
    private int chosen(){return bend==2?SINK:FLOAT;}
    private String tag(String what){return "fly_"+bend+"_"+what;}
    private final UUID[] cast=new UUID[3];
    private UUID visitor;
    private FlyBend site;
    private FlyBook saved;
    private FlyPass pass;
    private FlyOrder invitation;
    private int flags,observed;
    private FlyStory story(){return FlyStory.ALL.get(bend);}
    private RiverHand role(int i){return i==2?FlyPass.host(bend):story().actor(i==1);}
    private OathholdCitizen member(int i){
        var a=(OathholdCitizen)level.getEntity(cast[i]);
        check(a!=null && a.boatwatch()==role(i),"missing "+role(i).name());return a;
    }
    private OathholdCitizen tier(){return member(1);}
    private OathholdCitizen baker(){return member(0);}
    private OathholdCitizen witness(){return member(2);}
    private void people(){
        for(int i=0;i<3;i++){
            var who=role(i);
            var post=who.post();
            // Night arrival on Rain can find Levi on the walk home.
            // Match the real worker by address even off the clock. Later
            // assertions still require both people to walk up to the rail.
            var bounds=new AABB(home.offset(post.lx(),post.ly(),post.lz())).inflate(48,12,48);
            var voices=level.getEntitiesOfClass(OathholdCitizen.class,bounds,a->a.boatwatch()==who);
            check(voices.size()==1,"missing or duplicate "+who.name());
            UUID id=voices.getFirst().getUUID();
            if(cast[i]!=null)check(cast[i].equals(id),"replaced "+who.name());
            cast[i]=id;
        }
        site=FlyBend.at(role(0),baker().workplace());
        check(site.water(level) && site.tierPost().equals(tier().workplace())
            && site.outerPost().equals(witness().workplace()),"water and addresses "+site);
    }
    private int shift(){return FlyBend.opens(bend)+60;}
    private int stage(){return page(tier())==null?0:page(tier()).stage();}
    private String trace(){
        var a=active(tier());
        return "sky="+level.getOverworldClockTime()+" game="+level.getGameTime()+" baker="+baker().position()+
            " tier="+tier().position()+" host="+witness().position()+" step="+(a==null?"off":a.line())+
            " book="+page(tier())+" request="+order(tier())+" ticket="+FlyPass.of(user(),bend)+
            " hook="+(user().fishing==null?"none":user().fishing.position());
    }
    private void until(String what,int ticks,BooleanSupplier condition){
        for(int i=0;i<=ticks;i+=2){
            if(world.getServer().computeOnServer(s->condition.getAsBoolean()))return;
            if(i%560==0)server(()->System.out.println("CANAL "+what+" "+trace()));
            client.waitTicks(2);
        }
        server(()->check(false,what+" timeout "+trace()));
    }
    private void look(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            // The houses on the inside turn have a solid wall here.
            // Stand on the open towpath so both faces can actually be seen.
            var at=site.point(6.18,1.81,p.getEyeHeight());
            var delta=site.point(6,0,1.286).subtract(at);
            float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
            p.teleportTo(level,at.x,at.y-p.getEyeHeight(),at.z,Set.of(),yaw,10,false);
        });
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(7);
    }
    private void actor(int seat,String shot){
        var f=role(seat);
        meet(f.name(),tag(shot),a->a.boatwatch()==f);
        server(()->check(FolkTalk.listening(user(),member(seat)),"no contact "+shot));
    }
    private int count(){
        return client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?c.answerCount():-1);
    }
    private void hear(FlyStory.Line line){
        var story=story();
        boolean voiced=story.recorded(line);
        if(line==FlyStory.Line.PRIVATE && !voiced)return;
        int seat=story.actor(line)==role(0)?0:1;
        client.waitFor(mc->{
            if(!(mc.level.getEntity(cast[seat]) instanceof OathholdCitizen a))return false;
            if(!voiced)return StreetVoices.remark().equals(story.words(line));
            var voice=StreetVoices.status(a.getId());
            return voice!=null && voice.key().equals(story.key(line));
        },45);
        System.out.println("CANAL "+(voiced?"voice ":"caption ")+story.key(line)+" "+role(seat).name());
    }
    private void start(){
        people();
        visitor=user().getUUID();
        flags=SailBook.flags(user());
        check(stage()==0 && order(tier())==null,"already started");
        var bag=user().getInventory();
        bag.clearContent();
        var stick=new ItemStack(Items.STICK,3);
        stick.set(DataComponents.CUSTOM_NAME,Component.literal("Old thorn"));
        bag.setItem(9,stick);
        bag.setItem(10,new ItemStack(Items.STRING,2));
        if(!buy())bag.setItem(0,new ItemStack(Items.FISHING_ROD));
    }
    private void ask(String shot){
        actor(0,shot);
        check(count()==4,"legend routes plus permission "+count());
        pick(3);
        check(count()==3,"choices "+count());
        pick(chosen()==FLOAT?0:1);
        check(count()==4,"review");
        server(()->{
            check(active(baker()).holds(baker(),user()) && !active(baker()).holds(tier(),user()),"wrong speaker");
            check(stage()==0 && order(tier())==null,"a quote spent materials");
        });
    }
    private void offer(){
        if(buy()){
            ask("named");pick(1);picture(tag("decline_named"));leave();
            server(()->{
                var bag=user().getInventory();
                check(stage()==0 && bag.getItem(9).getCount()==3 && bag.getItem(10).getCount()==2,"spent named supplies");
                bag.setItem(11,new ItemStack(Items.STICK,2));bag.setItem(12,new ItemStack(Items.STICK));
            });
        }
        ask("design");
        picture(tag("review"));
        pick(buy()?1:0);leave();
        server(()->{
            check(stage()==PROMISED && page(tier()).style()==chosen() && page(baker()).equals(page(tier())),"agreement "+trace());
            var bag=user().getInventory();
            check(bag.getItem(9).getCount()==3 && bag.getItem(9).has(DataComponents.CUSTOM_NAME),"lost Old thorn");
            var order=order(tier());
            check(order.owns(visitor) && order.stock()==(buy()?FlyOrder.PARTS:FlyOrder.LESSON),"consent");
            if(buy()){
                check(bag.getItem(10).isEmpty() && bag.getItem(11).isEmpty() && bag.getItem(12).isEmpty(),"materials");
                var held=tier().getInventory();
                var copy=new SimpleContainer(held.getContainerSize());
                for(int i=0;i<held.getContainerSize();i++)copy.setItem(i,held.getItem(i).copy());
                var pack=new SimpleContainer(41);
                for(int i=0;i<35;i++)pack.setItem(i,new ItemStack(Items.PAPER));
                check(order.undo(visitor,copy,pack)==order,"refund filled armour slots");
                pack.setItem(34,ItemStack.EMPTY);
                check(order.undo(cast[2],copy,pack)==order,"other visitor reclaimed supplies");
                var returned=order.undo(visitor,copy,pack);
                check(returned.stock()==FlyOrder.REFUNDED && returned.undo(visitor,copy,pack)==returned
                    && pack.getItem(34).getCount()==3 && pack.getItem(35).getCount()==2,"refund once");
            }else check(bag.getItem(10).getCount()==2,"free lesson took payment");
        });
    }
    private void contact(int next){
        until("contact "+next,1607,()->stage()==next);
        server(()->{
            check(page(tier()).equals(page(baker())) && active(tier())==active(baker()),"shared knot");
            check(knot(tier())==page(tier()).style() && knot(baker())==knot(tier()),"no visible knot");
            for(int i=0;i<2;i++){
                var a=member(i);
                int pose=pose(a,level.getGameTime());
                int action=next==TIED?TIE:i==0?POUR:FEEL;
                check(motion(pose)==action && age(pose)>=KNOT && age(pose)<KNOT+12,
                    "no physical contact "+role(i).name()+" "+motion(pose)+" at "+age(pose)+" "+trace());
                check(a.position().distanceTo(site.mark(i==1))<.01,"off mark");
            }
            if(next==TIED && buy()){
                var order=order(tier());
                check(order.stock()==FlyOrder.ROD && order.slot(tier().getInventory(),order.rod(page(tier())))>=0,
                    "rod absent from shop");
            }
        });
        picture(tag(next==TIED?"knot":"tray"));
    }
    private void privateWord(){
        until("private pause",399,()->motion(pose(tier(),level.getGameTime()))==WAIT);
        int who=story().actor(FlyStory.Line.PRIVATE)==role(0)?0:1;
        actor(who,"pause");
        server(()->{
            var person=member(who);
            var lesson=FlyBook.active(person);
            check(lesson!=null && lesson.confidence(person,user()),"speaker lost the private turn "+trace());
            check(!user().getBoundingBox().intersects(member(1-who).getBoundingBox()),"visitor inside listener");
        });
        pick(3);
        hear(FlyStory.Line.PRIVATE);
        picture(tag("aside"));
        server(()->check(order(tier()).told() && Life.history(member(who)).last(visitor,LifeHistory.Event.CONFIDENCE)!=null,
            "confidence not remembered"));
        leave();
    }
    private void door(String label){
        actor(1,label);
        check(count()==4,"request absent "+count());pick(3);
    }
    private void collect(){
        door("pocket");
        check(count()==2,"no confirmation");
        server(()->{
            var payload=order(tier());
            check(payload.stock()==FlyOrder.ROD,"early delivery");
            var bag=new SimpleContainer(41);
            var shop=tier().getInventory();
            check(payload.collect(cast[2],page(tier()),shop,bag)==payload,"wrong person");
            for(int i=0;i<36;i++)bag.setItem(i,new ItemStack(Items.PAPER));
            check(payload.collect(visitor,page(tier()),shop,bag)==payload,"overfilled pack");
        });
        pick(0);leave();
        server(()->{
            var order=order(tier());
            check(order.stock()==FlyOrder.COLLECTED && order.slot(user().getInventory(),order.rod(page(tier())))==0,
                "rod in pack "+trace());
            check(order.collect(visitor,page(tier()),tier().getInventory(),user().getInventory())==order,"extra rod");
        });
    }
    private void introduction(){
        door("from");
        check(count()==2,"no introduction");pick(0);
        picture(tag("directions"));leave();
        server(()->{
            pass=FlyPass.of(user(),bend);
            check(pass!=null && pass.home(tier()) && pass.at(witness()) && pass.result()==PENDING,"ticket "+trace());
            check(!pass.open(NavePath.day(level.getOverworldClockTime())),"too early");
        });
    }
    @Override protected void record(){
        street(corner());server(this::start);look();time(shift());
        until("shop opens",550,()->active(tier())!=null && active(tier()).line()==1);
        hear(FlyStory.Line.OPEN);picture(tag("overheard"));
        until("answer",1031,()->active(tier())!=null && active(tier()).floor());
        if(!solo())offer();
        look();contact(TIED);
        if(!solo())privateWord();
        until("home",605,()->active(tier())==null);
        if(buy())collect();
        if(!solo())introduction();
        server(()->{
            saved=page(tier());invitation=order(tier());
            check(SailBook.flags(user())==flags,"changed white sail");
            if(solo())check(invitation==null && FolkTalk.book(user()).find("bank/"+role(0).id())==0,"imaginary guest");
        });
    }
    private void use(){
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
    }
    private void lowRail(){
        actor(2,"friend");
        check(count()==4,"no witness menu");
        pick(3);
        check(count()==2,"no consent");
        pick(0);
        server(()->check(FlyPass.watching(witness())!=null,"no observer "+trace()));
        // Leave this menu in survival so the player still has a real
        // standing position and can cast a real rod.
        try{client.getInput().pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(2);}
        finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitFor(mc->mc.gui.screen()==null,81);
        float yaw=180+90*bend;
        server(()->{
            var p=user();var at=site.point(1.38,19.11,0);
            p.teleportTo(level,at.x,at.y+.002,at.z,Set.of(),yaw,13,false);
            p.getInventory().setSelectedSlot(0);
        });
        client.runOnClient(mc->{
            mc.player.getInventory().setSelectedSlot(0);
            mc.player.setYRot(yaw);mc.player.setXRot(13);
        });
        until("near the rail",243,()->witness().position().distanceTo(site.observer())<.01 && user().onGround());
        server(()->check(FlyPass.watching(witness())!=null && user().getMainHandItem().is(Items.FISHING_ROD),
            "no rod or witness "+trace()));
        client.waitTicks(5);
        use();
        client.waitFor(mc->mc.player.fishing!=null,85);
        until("real water",105,()->FlyPass.watching(witness())!=null && FlyPass.watching(witness()).inWater());
        picture(tag("hook"));
        if(bend==2){
            // A real bite expires before reeling. Only the otherwise long
            // idle lure wait is shortened, as in MirrorPoolTest.
            server(()->{
                var hook=(FishingHookAccessor)(Object)user().fishing;
                if(hook.wildercord$timeUntilLured()>11)hook.wildercord$setTimeUntilLured(11);
            });
            until("nibble",828,()->user().fishing!=null &&
                ((FishingHookAccessor)(Object)user().fishing).wildercord$nibble()>0);
            until("slack",104,()->FlyPass.of(user(),bend).result()==MISSED);
            server(()->check(user().fishing!=null && FlyPass.watching(witness())!=null &&
                FlyPass.watching(witness()).result()==MISSED,"lost the dip or credited another observer "+trace()));
        }
        use();
        client.waitFor(mc->mc.player.fishing==null,112);
        until("witness",70,()->FlyPass.of(user(),bend).result()>=EMPTY);
        server(()->{
            var ticket=FlyPass.of(user(),bend);
            observed=ticket.result();
            check(ticket.witness().equals(cast[2]) && observed==(bend==2?MISSED:EMPTY),"observed "+trace());
            check(order(tier()).report()==0 && page(tier()).result()==DISPLAY,"unreported cast became public");
            System.out.println("CANAL witnessed "+trace());
            var delta=witness().getEyePosition().subtract(user().getEyePosition());
            float facing=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
            user().setYRot(facing);
        });
        client.runOnClient(mc->{mc.player.setYRot(90+90*bend);mc.player.setXRot(6);});
        picture(tag("witness"));
        until("goodbye",504,()->FlyPass.watching(witness())==null);
        look();door("back");
        check(count()==2,"no report menu");
        server(()->check(order(tier()).report()==0,"read a private report before consent"));
        pick(1);leave();
        server(()->check(order(tier()).report()==0 && FlyPass.of(user(),bend)!=null,"decline changed the report"));
        door("report");
        pick(0);picture(tag("tell"));leave();
        server(()->check(order(tier()).report()==observed && FlyPass.of(user(),bend)==null &&
            Life.history(tier()).last(visitor,LifeHistory.Event.KEPT)!=null,"not delivered "+trace()));
    }
    private void week(){
        long due=world.getServer().computeOnServer(s->page(tier()).due());
        look();
        time(Math.toIntExact((due-1)*24000+shift()));
        client.waitTicks(55);
        server(()->check(active(tier())==null && stage()==TRIED,"early review"));
        time(Math.toIntExact(due*24000+shift()));
        until("review",483,()->active(tier())!=null && active(tier()).line()==1);
        hear(observed==MISSED?FlyStory.Line.SLIP:observed==EMPTY?FlyStory.Line.EMPTY:FlyStory.Line.SOLO);
        picture(tag("week"));
        until("final word",627,()->stage()==REUNION);
        server(()->{
            check(page(tier()).equals(page(baker())) && page(tier()).result()==(cast()?observed:DISPLAY),"ending "+trace());
            check(Life.history(tier()).last(cast[0],LifeHistory.Event.RETURN)!=null &&
                Life.history(baker()).last(cast[1],LifeHistory.Event.RETURN)!=null,"no reciprocal memory");
            if(solo())check(order(tier())==null && FlyPass.of(user(),bend)==null,"claimed autonomous work");
            if(bend==1)check(order(tier()).report()==0 && !FlyPass.of(user(),bend).open(due),"late introduction");
            check(flags==SailBook.flags(user()),"white sail changed");
            System.out.println("CANAL complete "+trace());
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,298);client.waitTicks(77);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                people();
                check(visitor.equals(user().getUUID()),"new visitor");
                check(saved.equals(page(baker())) && saved.equals(page(tier())),"records after restart");
                check(java.util.Objects.equals(invitation,order(tier())) && java.util.Objects.equals(pass,FlyPass.of(user(),bend)),
                    "private state after restart "+trace());
            });
            look();
            time(Math.toIntExact(saved.due()*24000+shift()));
            contact(TRIED);
            until("put away tray",663,()->active(tier())==null);
            if(cast())lowRail();
            week();
        }
    }
}
