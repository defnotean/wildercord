package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.CargoSharesTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.SecondWick.*;
import static dev.wildercord.world.sites.oathhold.WickDay.*;

/** Real pier, public talk and ordinary interaction packets. Move only
 * the camera and the calendar. Both workers have their original jobs. */
public class SecondWickPlayTest extends CargoSharesTest {
    protected int branch(){return KEPT;}
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?55:9;}
    @Override protected int fieldOfView(){return 60;}
    private BlockPos city;
    private UUID alix,leonid,owner;
    private OathholdCitizen trim,diver;
    private WickDay expected;
    private final int[] ids=new int[2];
    private final Set<String> heard=new LinkedHashSet<>(),playing=new LinkedHashSet<>();
    private int frames;
    private String name(String what){return "wick_"+branch()+"_"+what;}
    private WickDay state(){return find(level,city);}
    private String details(){
        return "sky "+level.getOverworldClockTime()+" now "+level.getGameTime()+" "+state()+
            " diver "+diver.position()+" "+diver.activity()+" "+diver.freeForWork()+
            " lamp "+trim.position()+" "+trim.activity()+" "+trim.freeForWork()+
            " string "+diver.getInventory().countItem(Items.STRING)+"/"+trim.getInventory().countItem(Items.STRING);
    }
    private void until(String what,int ticks,Predicate<WickDay> gate){
        for(int i=0;i<ticks;i+=2){
            if(world.getServer().computeOnServer(s->state()!=null && gate.test(state())))return;
            if(i%140==0)server(()->System.out.println("WICK "+what+" "+details()));
            client.waitTicks(2);
        }
        server(()->check(false,what+" "+details()));
    }
    private OathholdCitizen cast(int role){
        var post=DockHand.get(role).post();
        var spot=city.offset(post.lx(),post.ly(),post.lz());
        var people=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(spot).inflate(13,2,3),
            a->a.stevedore()==DockHand.get(role) && a.workplace().equals(spot));
        check(people.size()==1,"cast "+role+" at "+spot+" count "+people.size());
        return people.getFirst();
    }
    private void pier(){
        time(900);
        place(name("pier"),553,-142,607,-103,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view("awning",576.2,3.62,-118.85,576,3.24,-123);
        loaded(575,6,-124);
        server(()->{
            city=BlockPos.containing(pos(0,0,0));
            trim=cast(TRIMMER);diver=cast(DIVER);
            ids[0]=trim.getId();ids[1]=diver.getId();
            alix=trim.getUUID();leonid=diver.getUUID();owner=user().getUUID();
            for(int x:new int[]{575,579})check(at(x,6,-124).is(Blocks.LANTERN),"missing real lamp "+x);
            checkStock();
            user().setGameMode(GameType.SURVIVAL);
            var bag=user().getInventory();bag.clearContent();
            var item=new ItemStack(Items.STRING);
            item.set(DataComponents.CUSTOM_NAME,Component.literal("Grandmother's knot"));
            bag.setItem(4,item);
            Knock.frequency(user(),Knock.OFTEN);
            System.out.println("WICK Alix "+alix+" Leonid "+leonid+" "+details());
        });
        client.runOnClient(mc->{
            mc.gui.hud.getChat().clearMessages(false);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
        });
        client.getInput().pressKey(o->o.keyHotbarSlots[8]);
        client.waitTicks(6);
        time(2860);
    }
    private void opening(){
        if(branch()!=KEPT){until("in earshot",1280,d->d.turn()>=5);return;}
        try(var roll=new StreetSoundRoll(client)){
            int previous=0;
            for(int j=0;j<2480;j++){
                int turn=world.getServer().computeOnServer(s->state()==null?0:state().turn());
                if(turn!=previous){
                    server(()->System.out.println("WICK turn "+details()));
                    previous=turn;
                    if(turn==2 || turn==7 || turn==10)picture(name("turn_"+turn));
                }
                boolean active=client.computeOnClient(mc->{
                    var words=new StringBuilder();
                    for(int id:ids){
                        var status=StreetVoices.status(id);
                        if(status==null)continue;
                        heard.add(status.key());
                        if(status.playing())playing.add(status.key());
                        words.append(status.key()).append('/').append(status.ms()).append(' ');
                    }
                    if(roll.enabled() && turn>0)roll.render(mc,String.format(java.util.Locale.ROOT,"wick_%04d",frames++),words.toString());
                    return !words.isEmpty();
                });
                if(roll.enabled())roll.throttle();
                if(turn>=LAST && !active && world.getServer().computeOnServer(s->level.getGameTime()>=state().next()))break;
                client.waitTicks(roll.enabled()?1:2);
            }
        }
        System.out.println("WICK lines "+heard+" playing "+playing+" frames "+frames);
        server(()->{
            check(state()!=null && state().turn()==LAST,"incomplete exchange "+details());
            check(Life.history(trim).last(leonid,Event.CONFIDENCE)!=null &&
                Life.history(diver).last(alix,Event.CONFIDENCE)!=null,"lost their history");
        });
        check(client.computeOnClient(mc->mc.gui.screen()==null),"ambient menu");
        if(Speech.get("alix/wick")!=null && Speech.get("leonid/saved")!=null){
            check(heard.size()==12 && playing.containsAll(heard),"partial opening "+heard+" "+playing);
        }
    }
    private void visit(boolean seller,String tag){
        UUID id=seller?leonid:alix;
        meet(seller?"Leonid":"Alix",name(tag),a->id.equals(a.getUUID()));
        pick(3);
        picture(name(tag+"_ask"));
    }
    private void decide(){
        if(branch()==OPEN)return;
        visit(true,"visit");
        if(branch()==UNPICK || branch()==BLAME){
            pick(branch()==UNPICK?2:3);
            picture(name("answer"));
            server(()->check(state().choice()==branch(),"wrong advice "+details()));
        }else{
            pick(1);picture(name("tomorrow"));pick(0);
            server(()->check(state().owes(owner,level.getOverworldClockTime()),"no promise "+details()));
        }
        leave();
        if(branch()!=KEPT)return;
        time(27820);
        view("on_watch",575.09,3.61,-119.23,575,3.12,-123);
        until("watch",390,d->diver.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(post(d,575)))<.1);
        visit(true,"return");
        pick(0);picture(name("keep_the_knot"));
        server(()->{
            var bag=user().getInventory();
            check(bag.getItem(4).has(DataComponents.CUSTOM_NAME) && state().choice()==PROMISE,"named string taken");
            bag.setItem(6,new ItemStack(Items.STRING,2));
        });
        pick(0);pick(0);picture(name("kept"));
        server(()->{
            check(state().choice()==KEPT && state().visitor().equals(owner),"missing owner");
            check(user().getInventory().getItem(6).getCount()==1 &&
                diver.getInventory().countItem(Items.STRING)==1 && trim.getInventory().countItem(Items.STRING)==0,"pickup "+details());
            check(Life.history(diver).last(owner,Event.KEPT)!=null,"promise forgotten");
        });
        leave();
    }
    private void transfer(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        if(branch()!=KEPT)time(31450);
        view("exchange",576.46,3.42,-120.57,576.5,3.14,-123);
        until("raise",864,d->d.hand()==OFFERED && action(grip(diver))==GIVE);
        server(()->{
            check(action(grip(trim))==TAKE && grip(trim)>>>6==grip(diver)>>>6,"one-sided reach");
            check(diver.getInventory().countItem(Items.STRING)==1 && trim.getInventory().countItem(Items.STRING)==0,
                "premature transfer "+details());
            check(diver.hasLineOfSight(trim) && BreadPass.inReach(diver.position().subtract(trim.position())),"no contact");
        });
        picture(name("offer"));
        until("touch",62,d->age(grip(diver),level.getGameTime())>=17);
        picture(name("hands"));
        until("receipt",125,d->d.hand()==PASSED);
        picture(name("received"));
        server(()->{
            check((grip(diver)&RECEIVED)!=0 && (grip(trim)&RECEIVED)!=0,"uncommitted pose");
            check(diver.getInventory().countItem(Items.STRING)==0 && trim.getInventory().countItem(Items.STRING)==1,"lost wick "+details());
            check(Life.history(trim).last(leonid,branch()==BLAME?Event.APOLOGY:state().cut()?Event.COVERED:Event.REPAIR)!=null,
                "lost relationship "+details());
            if(branch()==OPEN)check(state().visitor().equals(dev.wildercord.folk.LifeHistory.NONE),"phantom offer");
            if(branch()==PROMISE)check(state().result()==MISSED && Life.history(diver).last(owner,Event.FORGOT)!=null
                && Life.history(trim).last(owner,Event.FORGOT)==null,"promise reported to a stranger");
            if(branch()==UNPICK)check(state().result()==HEM && !state().cut(),"pocket lost");
            System.out.println("WICK handoff "+details());
        });
    }
    private void sunset(){
        if(branch()==KEPT){
            view("before_the_call",574.91,3.62,-119.84,578,3.38,-123);
            server(()->user().setGameMode(GameType.SURVIVAL));
            time(34300);
            until("call",563,d->d.invitation()==INVITED && trim.distanceToSqr(user())<8);
            check(client.computeOnClient(mc->mc.gui.screen()==null),"automatic greeting");
            picture(name("found"));
            visit(false,"evening");
            pick(0);picture(name("invitation"));
            server(()->check(state().invitation()==ACCEPT,"failed invitation"));
            leave();
        }
        time(35350);
        view("both_lamps",577.18,3.62,-118.31,577,4.24,-124);
        if(branch()==KEPT)server(()->user().setGameMode(GameType.SURVIVAL));
        time(35780);
        until("first signal",634,d->d.light()==1);
        picture(name("west"));
        until("second signal",448,d->d.light()==2);
        picture(name("east"));
        until("home",316,d->d.light()==3);
        server(()->{
            check(trim.getInventory().countItem(Items.STRING)==0 && diver.getInventory().countItem(Items.STRING)==0,
                "thread duplicated");
            if(branch()==KEPT)check(state().invitation()==JOINED && Life.history(user()).last(alix,Event.SHARED)!=null,
                "lost both signals "+details());
            System.out.println("WICK lights "+details());
        });
    }
    private void returnToQuay(){
        time(51400);
        if(branch()==PROMISE || branch()==BLAME){
            visit(true,"late");pick(0);
            server(()->{
                check(state().apology() && state().hand()==PASSED,"uncosted repair");
                user().getInventory().setItem(6,new ItemStack(Items.STRING));
            });
            pick(0);picture(name("mending"));leave();
            until("repair",561,d->d.hand()==MENDED);
            server(()->check(Life.history(diver).last(owner,Event.REPAIR)!=null && diver.getInventory().countItem(Items.STRING)==0,
                "no repair "+details()));
            picture(name("stitched"));
        }
        if(branch()==KEPT || branch()==PROMISE || branch()==BLAME){
            visit(false,"after");leave();
        }
        server(()->{
            check(user().getInventory().getItem(4).has(DataComponents.CUSTOM_NAME),"took the named string");
            check(PilotBook.notes(user())==0,"changed crate ownership");
            expected=state();
        });
    }
    @Override protected void record(){
        pier();opening();decide();transfer();sunset();returnToQuay();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var world=save.open()){
            client.waitTicks(67);
            world.getServer().runOnServer(s->{
                var l=s.overworld();
                var row=find(l,city);
                check(expected.equals(row),"lost calendar "+expected+" "+row);
                var a=partner(l,row,false);var b=partner(l,row,true);
                check(a!=null && b!=null && a.getUUID().equals(alix) && b.getUUID().equals(leonid),"new faces");
                check(a.getInventory().countItem(Items.STRING)==0 && b.getInventory().countItem(Items.STRING)==0,"duplicate thread");
                if(branch()==KEPT)check(Life.history(a).last(owner,Event.SHARED)!=null,"lost the visitor");
                System.out.println("WICK reopened "+row);
            });
        }
    }
    // Item components bind on actual server startup.
    private void checkStock(){
        var visitor=new SimpleContainer(3);var diver=new SimpleContainer(1);var trim=new SimpleContainer(1);
        var prized=new ItemStack(Items.STRING);
        prized.set(DataComponents.CUSTOM_NAME,Component.literal("A lucky knot"));
        visitor.setItem(0,prized);
        check(!WickStock.transfer(visitor,diver),"invalid stock transfer");
        visitor.setItem(1,new ItemStack(Items.STRING,3));
        diver.setItem(0,new ItemStack(Items.STRING,64));
        check(!WickStock.transfer(visitor,diver),"invalid stock transfer");
        check(visitor.getItem(1).getCount()==3,"count 3");
        diver.clearContent();
        var clean=WickDay.start(city,alix,leonid,2146,81,true).at(5,413).choose(GIFT,owner,3107,613).settle(28200);
        check(!WickStock.prepare(clean,diver),"invalid stock transfer");
        check(WickStock.transfer(visitor,diver),"missing stock");
        check(visitor.getItem(1).getCount()==2,"count 2");
        check(WickStock.prepare(clean,diver),"missing stock");
        check(diver.getItem(0).getCount()==1,"count 1");
        check(prized==visitor.getItem(0),"named knot moved");
        check(WickStock.transfer(diver,trim),"missing stock");
        check(!WickStock.transfer(diver,trim),"invalid stock transfer");
        check(WickStock.use(trim),"missing stock");
        check(!WickStock.use(trim),"invalid stock transfer");
        var hem=WickDay.start(city,alix,leonid,2146,81,false).at(5,413).settle(35000);
        check(WickStock.prepare(hem,diver),"missing stock");
        for(int hand=READY;hand<=MENDED;hand++)
            check(!WickStock.prepare(hem.handling(hand,787),diver),"cut the same hem twice");
        check(diver.countItem(Items.STRING)==1,"count 1");
        check(!WickStock.transfer(diver,diver),"invalid stock transfer");
    }

}
