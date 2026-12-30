package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.MasqueSight;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.MasqueLines.*;
import static dev.wildercord.world.sites.oathhold.TwoCoppers.*;

/** Two actual dancers on the original pavement. No script injection.
 * Listen at street height, help if invited and revisit after closing the save. */
public class CopperMarketTest extends DragonShift {
    private OathholdCitizen dio,ada;
    private UUID player;
    private int heard;
    private final List<String> taps=new ArrayList<>();
    protected int choice(){return LATCH;}
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?51:8;}
    private void stand(String mark){
        view(mark,-33.4,2.62,621.55,-33.53,1.99,628);
        server(()->user().setGameMode(GameType.SURVIVAL));
    }
    private String detail(){
        return dio.position()+" "+dio.day().goal()+" "+dio.day().stage().beat()+" / "+
            ada.position()+" "+ada.day().goal()+" clear "+dio.hasLineOfSight(ada)+
            " coins "+dio.day().stage().coppers()+" time "+level.getOverworldClockTime();
    }
    private void until(int limit,String what,BooleanSupplier ready){
        for(int i=0;i<limit;i+=2){
            if(world.getServer().computeOnServer(server->ready.getAsBoolean()))return;
            client.waitTicks(2);
        }
        server(()->check(ready.getAsBoolean(),what+" "+detail()));
    }
    private void listen(boolean back){
        taps.clear();
        net.minecraft.client.sounds.SoundEventListener foley=(clip,set,reach)->{
            String id=clip.getIdentifier().getPath();
            if(!id.startsWith("house_") || !id.contains("copper_"))return;
            var mc=net.minecraft.client.Minecraft.getInstance();
            if(mc.level==null || !(mc.level.getEntity(dio.getId()) instanceof OathholdCitizen d))return;
            var t=mc.level.getGameTime();
            int beat=CopperSwing.contact(d.poleState(),t);
            System.out.println("COPPER contact "+t+" beat "+beat+" at "+clip.getX()+" "+clip.getY()+" "+clip.getZ()+" "+id);
            taps.add(beat+":"+id);
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(foley));
        try{
            until(2130,back?"missed next shift":"no question",()->{
                var line=dio.day().stage().lines();
                return back?line==HARBOUR || line==STEPS:line==COPPERS;
            });
            var lines=world.getServer().computeOnServer(s->dio.day().stage().lines());
            check(lines!=null,"turn ended");
            try(var roll=back?StreetSoundRoll.returnVisit(client):new StreetSoundRoll(client,true)){
                recordTurns(roll,lines);
                if(roll.enabled())check(taps.equals(List.of("1:house_copper_low","2:house_copper_high")),"pair of knocks "+taps);
            }
        }finally{
            client.runOnClient(mc->mc.getSoundManager().removeListener(foley));
        }
    }
    private void recordTurns(StreetSoundRoll roll,MasqueLines lines){
        var keys=List.of(lines.key(0),lines.key(1),lines.key(2),lines.key(3));
        int a=dio.getId(),b=ada.getId();
        var seen=new LinkedHashSet<String>();var submitted=new LinkedHashSet<String>();
        boolean running=false;
        boolean[] open={false,false};
        for(int i=0;i<780;i++){
            if(!world.getServer().computeOnServer(s->dio.day().stage().lines()==lines))break;
            if(roll.enabled())roll.throttle();
            int frame=i+1;
            int before=seen.size();
            running|=client.computeOnClient(mc->{
                String sound="silence";
                for(int id:new int[]{a,b}){
                    var voice=StreetVoices.status(id);
                    if(voice==null)continue;
                    String key=voice.key();
                    int j=keys.indexOf(key);
                    check(j>=0 && (id==a)==lines.startsLeft(j),"wrong speaker "+key);
                    if(seen.add(key))System.out.println("COPPER voice "+key+" "+id);
                    if(voice.submitted())submitted.add(key);
                    if(mc.level.getEntity(id) instanceof OathholdCitizen speaker && speaker.uncovered(.5F)>.99F)
                        open[id==a?0:1]=true;
                    sound=voice.key()+"@"+voice.ms()+"ms-"+(voice.playing()?"playing":"pending");
                }
                if(roll.enabled())roll.render(mc,"bench_"+frame,sound);
                return mc.level.getEntity(a) instanceof OathholdCitizen d && stride(d)>.38F;
            });
            if(seen.size()!=before && (seen.size()==2 || !roll.enabled()))picture("coins_"+seen.getLast().replace('/','_'));
            client.waitTicks(1);
        }
        check(List.copyOf(seen).equals(keys),"speech order "+seen+" "+keys);
        check(running,"dancers did not travel");
        check(open[0] && open[1],"speaking under masks "+open[0]+" / "+open[1]);
        if(roll.enabled())check(submitted.containsAll(keys),"missing voice "+submitted);
        System.out.println("COPPER ordered "+keys+" submissions "+submitted+" beats "+taps);
    }
    private void audible(String suffix){
        int id=dio.getId();
        client.waitFor(mc->{
            var voice=StreetVoices.status(id);
            return voice!=null && voice.key().equals("dio/"+suffix) && voice.submitted();
        },44);
        until(370,"truncated reply "+suffix,()->!Utterance.speaking(dio));
        System.out.println("COPPER private reading "+suffix);
    }
    private void speak(boolean repeat){
        var owner=dio.getUUID();
        meet("Dio Chess",repeat?"coins_welcome":"coins_ask",m->m.getUUID().equals(owner));
        check(client.computeOnClient(mc->mc.level.getEntity(dio.getId()) instanceof OathholdCitizen d && d.uncovered(.5F)>.98F),
            "mask did not uncover the reader");
        double first=client.computeOnClient(mc->MasqueSight.read(mc,dio.getId()));
        client.waitTicks(6);
        picture(repeat?"coins_turn_back":"coins_turn");
        double next=client.computeOnClient(mc->MasqueSight.read(mc,dio.getId()));
        check(Math.min(first,next)>.055,"staff in front of the visitor "+first+" then "+next);
        pick(3);
        if(!repeat){
            picture("coins_decision");
            audible("hear");
            pick(choice()==LATCH?0:1);
        }
        picture(repeat?"coins_answer":"coins_tied");
        if(!repeat)audible(choice()==LATCH?"right":"left");
        else audible(heard==LATCH?(choice()>0?"pause":"breathing"):(choice()>0?"yoursteps":"hersteps"));
        String words=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
        System.out.println("COPPER answer "+words);
        if(repeat){
            String key=choice()==LATCH?"pause just right":choice()==SHOES?"of yours":"";
            check(words.contains(key),"forgot who helped "+words);
            if(choice()==0)check(!words.contains("of yours") && !words.contains("You got"),"credit for listening");
        }
        leave();
    }
    @Override protected void record(){
        square();time(1920);
        stand("start");loaded(-36,0,628);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            player=user().getUUID();
        });
        client.waitTicks(103);
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        try{
            server(()->{dio=cast(Mummer.of(-1,7));ada=cast(Mummer.of(-1,8));
                System.out.println("COPPER cast "+dio.style()+" "+ada.style()+" "+detail());});
            world.getServer().runCommand("gamerule advance_time true");
            listen(false);
            server(()->check(dio.day().stage().coppers()!=null && ada.day().stage().echo()==1,"missed the first meeting"));
            client.waitFor(mc->mc.level.getEntity(dio.getId()) instanceof OathholdCitizen a && a.uncovered(.5F)==0
                && mc.level.getEntity(ada.getId()) instanceof OathholdCitizen b && b.uncovered(.5F)==0,50);
            picture("masks_lowered");
            if(choice()!=0){speak(false);stand("after");}
            server(()->{
                var pair=dio.day().stage().coppers();
                check(pair.tie()==choice() && !pair.played() && ada.day().stage().echo()==1,"premature result "+detail());
                check((choice()>0)==player.equals(pair.adviser()),"false attribution");
            });
            time(25920);
            listen(true);
            server(()->{heard=dio.day().stage().coppers().tie();confirm();});
        }finally{
            world.getServer().runCommand("gamerule advance_time false");
            if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        }
    }
    private void confirm(){
        var pair=dio.day().stage().coppers();
        check(pair!=null && pair.played() && pair.tie()==heard && (choice()==0 || heard==choice())
            && pair.listener().equals(ada.getUUID()) && (choice()>0)==pair.adviser().equals(player)
            && ada.day().stage().echo()==heard+1 && dio.masqueWrap()==heard && ada.masqueWrap()==0,"pair "+detail());
        check(Life.history(dio).last(ada.getUUID(),SHARED)!=null && Life.history(ada).last(dio.getUUID(),SHARED)!=null,
            "lost their history");
        check((choice()>0)==(Life.history(dio).last(player,HELP)!=null),"player credit");
        System.out.println("COPPER confirmed "+detail());
    }
    @Override protected void afterClose(TestWorldSave save){
        UUID a=dio.getUUID(),b=ada.getUUID();
        try(var opened=save.open()){
            world=opened;
            world.getServer().waitFor(s->s.overworld().getEntity(a)!=null && s.overworld().getEntity(b)!=null,370);
            world.getServer().runOnServer(s->{
                level=s.overworld();
                dio=(OathholdCitizen)level.getEntity(a);ada=(OathholdCitizen)level.getEntity(b);
                confirm();
                check(!Utterance.speaking(dio) && !Utterance.speaking(ada),"stale speech");
            });
            client.waitTicks(27);
            speak(true);
            server(this::confirm);
        }
    }
}
