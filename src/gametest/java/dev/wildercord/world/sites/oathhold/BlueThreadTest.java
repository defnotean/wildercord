package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.MasquePose;
import dev.wildercord.client.oathhold.MasqueSight;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.MoonLine.*;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.KAVI;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.ELVA;
import static dev.wildercord.world.sites.oathhold.DancersBow.REMI;

/** Play the ordinary festival conversation on the actual pavement.
 * No pre-seeded relationship or forced performance. Return to this
 * very troupe on the reopened save after time away. */
public class BlueThreadTest extends DragonShift {
    protected enum Response {BRING, MISS, LISTEN, ADVISE}
    protected Response answer(){return Response.BRING;}
    protected boolean witness(){return true;}
    protected boolean interrupt(){return false;}
    private boolean joining;
    private int readings,reactions,shapes;
    private OathholdCitizen kavi,elva,remi;
    private UUID owner;
    private int fitted,frame;
    private StreetSoundRoll tape;
    private final LinkedHashSet<String> seen=new LinkedHashSet<>();
    private final Set<String> heard=new HashSet<>(),faces=new HashSet<>();
    private MoonStitch stitch(){return elva.day().stage().moon().scale();}
    private MoonRound group(){return elva.day().stage().turn();}
    private String details(){
        return kavi.position()+" "+elva.position()+" "+elva.day().goal()+" at "+level.getOverworldClockTime()
            +" marks "+kavi.poleState()+"/"+elva.poleState()+" seen "+seen+" "+stitch()
            +" now "+(group()==null?"off":group().last())+" quiet "+elva.day().stage().paired();
    }
    @Override protected int delay(boolean first){return first?56:8;}
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 75;}
    private void watch(String name){
        if(!witness())view(name,-53.5,2.62,625.36,-53.5,2.27,628.5);
        else view(name,-51.92,2.62,621.58,-52.1,2.25,628.4);
        server(()->user().setGameMode(GameType.SURVIVAL));
    }
    private void until(int budget,String problem,BooleanSupplier test){
        for(int n=0;n<budget;n+=2){
            if(world.getServer().computeOnServer(s->test.getAsBoolean()))return;
            client.waitTicks(2);
        }
        server(()->check(test.getAsBoolean(),problem+" "+details()));
    }
    private void capture(){
        if(tape!=null && tape.enabled())tape.throttle();
        client.runOnClient(mc->{
            String stamp="silence";
            for(var role:new OathholdCitizen[]{kavi,elva,remi}){
                if(role==null)continue;
                int id=role.getId();
                var face=MasqueSight.checkFace(mc,id);
                if((face&1)!=0)readings++;
                if((face&2)!=0)reactions++;
                shapes|=face;
                var take=StreetVoices.status(id);
                if(take==null)continue;
                String key=take.key();
                if(!(mc.level.getEntity(id) instanceof OathholdCitizen actor))continue;
                check(MasqueTalk.voice(actor,key),"miscast "+key);
                if(!joining && seen.add(key))System.out.println("MOON voice "+key+" id "+id+" tick "+mc.level.getGameTime());
                if(take.submitted())heard.add(key);
                var state=new LivingEntityRenderState();
                MasquePose.capture(actor,state,.5F);
                var pose=MasquePose.read(state);
                if(actor.uncovered(.5F)>.98 && pose!=null && pose.speaking()!=null)faces.add(key);
                stamp=key+"@"+take.ms()+"ms-"+(take.playing()?"playing":"pending");
            }
            if(tape!=null && tape.enabled())tape.render(mc,"bench_"+(++frame),stamp);
        });
    }
    @Override protected void waitForSpeech(int ticks){
        if(tape==null){super.waitForSpeech(ticks);return;}
        for(int n=0;n<ticks;n++){capture();client.waitTicks(1);}
    }
    private void street(boolean returning){
        until(2560,"nobody found a moment",()->group()!=null);
        var scene=world.getServer().computeOnServer(s->group());
        int wear=world.getServer().computeOnServer(s->stitch()==null?0:stitch().wear());
        var order=new ArrayList<String>();
        for(int i=0;i<20;i++){
            var line=MoonRound.line(wear,witness(),i);
            if(line==null)break;
            order.add(line.voice);
        }
        seen.clear();heard.clear();faces.clear();
        readings=reactions=shapes=0;
        boolean meeting=false,turned=false,interrupted=false;
        frame=0;
        try(var roll=returning?StreetSoundRoll.returnVisit(client):new StreetSoundRoll(client,true)){
            tape=roll;
            for(int t=0;t<1500;t++){
                if(!world.getServer().computeOnServer(s->group()==scene))break;
                int before=seen.size();
                capture();
                if(!returning && !meeting && world.getServer().computeOnServer(s->
                        CuffStep.reach(kavi.poleState(),level.getGameTime())>.966)){
                    server(()->{
                        check(CuffStep.close(kavi.position(),kavi.getYRot(),elva.position(),elva.getYRot()),"hands apart "+details());
                        check(CuffStep.holding(kavi.poleState())!=CuffStep.holding(elva.poleState()),"two scales");
                        System.out.println("MOON touch "+details());
                    });
                    picture("pass_the_scale");meeting=true;
                }
                if(!returning && interrupt() && !interrupted && seen.contains(ROW.voice)){
                    waitForSpeech(11);
                    joining=true;
                    try{
                        ask(elva,"step_into_the_conversation");line(LET);
                        server(()->check(group()==scene && !scene.speaking() && !Utterance.speaking(kavi),
                            "another speaker kept talking"));
                        pick(0);line(WHERE);
                        pick(0);line(WRIST);
                        leave();
                        server(()->check(stitch().plan()==MoonStitch.SLEEVE && stitch().personal(owner),"lost advice"));
                        watch("back_to_the_conversation");
                    }finally{joining=false;}
                    interrupted=true;
                }
                if(returning && !turned && world.getServer().computeOnServer(s->scene.spinning())){
                    waitForSpeech(14);picture("the_last_turn");turned=true;
                }
                if(seen.size()>before && (seen.size()==2 || seen.size()==7 || !roll.enabled()))
                    picture("moon_"+seen.getLast().replace('/','_'));
                client.waitTicks(1);
            }
            server(()->System.out.println("MOON street "+heard+" faces "+faces+" "+details()));
            check(List.copyOf(seen).equals(order),"turn order "+seen+" expected "+order);
            check(faces.containsAll(order),"hidden faces "+faces);
            System.out.println("MOON samples "+readings+" silent listeners "+reactions+" shapes "+shapes);
            check(readings>order.size()*4 && reactions>order.size()*4 && (shapes&39)==39,
                "missing speaker or listener "+readings+" / "+reactions+" / "+shapes);
            if(roll.enabled())check(heard.containsAll(order),"missing voice "+heard);
            check(returning?turned:meeting,"missed the gesture");
            if(!returning && interrupt())check(interrupted && seen.contains(BREAKFAST.voice),"lost the thread");
        }finally{tape=null;}
    }
    private void line(MoonLine expected){
        int id=(expected.role==KAVI?kavi:expected.role==ELVA?elva:remi).getId();
        String page=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
        System.out.println("MOON private "+expected.voice+" "+page);
        check(page.contains(expected.words),"incorrect response to "+expected.voice);
        client.waitFor(mc->{
            var voice=StreetVoices.status(id);
            return voice!=null && voice.key().equals(expected.voice) && voice.submitted();
        },50);
        for(int tick=0;tick<318;tick++){
            if(!world.getServer().computeOnServer(s->Utterance.speaking(expected.role==KAVI?kavi:expected.role==ELVA?elva:remi)))return;
            waitForSpeech(1);
        }
        throw new AssertionError("reply did not finish "+expected);
    }
    private void ask(OathholdCitizen citizen,String name){
        var id=citizen.getUUID();
        meet(citizen.mask().title(),name,c->c.getUUID().equals(id));
    }
    private void decision(){
        if(answer()==Response.LISTEN)return;
        ask(elva,"elva_keeps_it");line(GOLD);
        pick(0);line(LET);
        pick(0);picture("give_advice");line(WHERE);
        if(answer()==Response.ADVISE){
            pick(1);line(BRAID);
        }else{
            pick(2);picture("tomorrow_at_noon");line(POOL);
            if(answer()==Response.BRING){
                server(()->{
                    var old=new ItemStack(Items.WOOL.blue(),2);
                    old.set(DataComponents.CUSTOM_NAME,Component.literal("Father's coat"));
                    user().getInventory().setItem(1,old);
                });
                pick(0);line(ONLY);
                server(()->check(user().getInventory().getItem(1).getCount()==2 && stitch().plan()==MoonStitch.PROMISE,
                    "custom wool spent"));
                leave();
                server(()->user().getInventory().setItem(2,new ItemStack(Items.WOOL.blue(),3)));
                ask(elva,"the_blue_wool");line(DUE);
                pick(0);picture("thread_for_a_ribbon");line(DYE);
                server(()->{
                    check(stitch().plan()==MoonStitch.PAID,"promise incomplete");
                    elva.day().stage().moon().answer(user(),TheLittleMoon.SUPPLY);
                    check(user().getInventory().getItem(1).getCount()==2
                        && user().getInventory().getItem(2).getCount()==2,"late or duplicate payment");
                });
            }
        }
        leave();
    }
    @Override protected void record(){
        square();time(1920);
        watch("before_the_dance");loaded(-52,0,628);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            owner=user().getUUID();
        });
        client.waitTicks(75);
        if(client.computeOnClient(mc->mc.gui.hud.isHidden()))client.runOnClient(mc->mc.gui.hud.toggle());
        server(()->{
            kavi=cast(KAVI);elva=cast(ELVA);
            if(witness())remi=cast(REMI);
            System.out.println("MOON cast "+details());
        });
        world.getServer().runCommand("gamerule advance_time true");
        try{
            street(false);
            server(()->{
                check(stitch()!=null && stitch().finder().equals(Life.identity(kavi)),"missing finder");
                check(witness()?stitch().cutter().equals(Life.identity(remi)) &&
                    remi.day().stage().moon().lesson():stitch().cutter().equals(LifeHistory.NONE),"false witness");
                check(kavi.poleState()==0 && CuffStep.holding(elva.poleState()),"still in flight");
            });
            if(!interrupt() && answer()!=Response.LISTEN){
                frame=0;
                try(var roll=StreetSoundRoll.atWork(client)){
                    tape=roll;
                    decision();
                }finally{tape=null;}
            }
            server(()->{
                check(stitch().wear()==0 && !stitch().shown(),"finished too soon");
                check(stitch().personal(owner)==(answer()!=Response.LISTEN),"credit for listening");
                System.out.println("MOON close "+details());
            });
        }finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    private void checkBack(){
        var saved=stitch();
        check(saved!=null && saved.shown() && saved.wear()==elva.masqueWrap(),"missing scale "+details());
        check(saved.finder().equals(Life.identity(kavi)) && saved.personal(owner)==(answer()!=Response.LISTEN),
            "someone else's story");
        check(Life.history(kavi).last(Life.identity(elva),RETURN)!=null,"Kavi forgot the return");
        if(witness())check(remi.day().stage().moon().lesson()
            && Life.history(remi).last(Life.identity(elva),RETURN)!=null,"Remi forgot the dance");
        fitted=saved.wear();
        switch(answer()){
            case BRING->check(fitted==MoonStitch.BLUE && saved.plan()==MoonStitch.PAID
                && Life.history(elva).last(owner,KEPT)!=null && user().getInventory().getItem(2).getCount()==2,
                "no ribbon or missing wool");
            case MISS->check(fitted!=MoonStitch.BLUE && saved.plan()==MoonStitch.MISSED
                && Life.history(elva).last(owner,FORGOT)!=null,"forgot about noon");
            case ADVISE->check(saved.plan()==fitted && fitted==(interrupt()?MoonStitch.SLEEVE:MoonStitch.BRAID),
                "ignored the suggestion");
            case LISTEN->check(fitted!=MoonStitch.BLUE && saved.plan()==MoonStitch.OPEN
                && saved.guest().equals(LifeHistory.NONE),"invented a promise");
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        var a=kavi.getUUID();var b=elva.getUUID();var c=remi==null?null:remi.getUUID();
        try(var reopened=save.open()){
            world=reopened;
            world.getServer().waitFor(s->s.overworld().getEntity(a)!=null && s.overworld().getEntity(b)!=null
                && (c==null || s.overworld().getEntity(c)!=null),381);
            world.getServer().runOnServer(s->{
                level=s.overworld();kavi=(OathholdCitizen)level.getEntity(a);elva=(OathholdCitizen)level.getEntity(b);
                if(c!=null)remi=(OathholdCitizen)level.getEntity(c);
                check(stitch()!=null && stitch().wear()==0 && group()==null,"replayed the exchange");
            });
            watch("three_days_later");
            time(73920);
            until(91,"still unmade",()->stitch().wear()>0);
            street(true);
            server(this::checkBack);
            ask(elva,"the_finished_scale");
            if(answer()==Response.BRING)line(WIND);
            if(answer()==Response.MISS){
                line(AWAY);pick(0);line(PEACE);
                server(()->check(stitch().plan()==MoonStitch.SORRY && Life.history(elva).last(owner,APOLOGY)!=null,
                    "forgot apology"));
            }
            pick(0);picture("show_the_moon");line(TheLittleMoon.display(fitted));
            leave();
            if(answer()==Response.BRING){
                ask(kavi,"father_in_his_boots");pick(0);line(BOOKS);pick(0);line(DANCE);
                leave();
            }
            server(()->check(!FolkTalk.inConversation(user()) && stitch().wear()==fitted,"stranded visitor"));
        }
    }
}
