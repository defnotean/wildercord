package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.client.oathhold.PageReading;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.StreetSoundRoll;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import java.util.Set;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.HashSet;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.STREET_SWEEPER;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;

/** Revisit the sweeper's own square at Marigold during an unusually long
 * day off. Supply the calendar and a reproducible resident, never a path,
 * conversation, book or seat. Leave the clock running through the walk. */
public final class ReadingBreakGameTest extends CrewWalkTest {
    private OathholdCitizen reader;
    private UUID id,guest;
    private int when;
    private final HashSet<BlockPos> passed=new HashSet<>();
    private double moved;
    private Vec3 prior;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 61;}
    @Override protected int delay(boolean first){return first?36:7;}

    private void afternoon(){
        var post=CivicRoads.find(-35,1,631,STREET_SWEEPER);
        check(post!=null,"no assigned home");
        for(int i=0;i<96;i++){
            id=new UUID(491,i);
            var clock=CityHours.make(post,id,49,60,51,false,false);
            when=clock.dawn()+clock.weekDay()*24000+13050;
            if(!clock.night() && clock.plan(when,false,false,21,13,0)==RECOVER &&
                ReadingBreak.room(clock,when,21,13,0,0,null)>952 &&
                clock.tea()+Math.floorMod(clock.salt(when)>>>5,697)-348+1546<13050 &&
                clock.phase(when)+1690<clock.wakeful()-672-clock.commute().settle())return;
        }
        throw new AssertionError("No long afternoon");
    }
    private void spawn(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var post=BlockPos.containing(pos(-35,1,631));
        reader=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        reader.setUUID(id);
        reader.configure(STREET_SWEEPER,-35,1,631,post,6);
        reader.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        reader.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(reader),"missing sweeper");
        prior=reader.position();
        guest=user().getUUID();
    }
    private String report(){
        var d=reader.day();var walk=d.market;
        return reader.position()+" "+d.goal()+" "+reader.activity()+" step "+d.feet.index()+
            " road "+d.road()+" hour "+level.getOverworldClockTime()+" breaks "+d.tookReadingBreak()+
            " distance "+moved+" "+(walk==null?"-":walk.venue()+" held "+walk.held()+" back "+walk.headingHome());
    }
    private void until(int limit,String why,BooleanSupplier condition){
        for(int n=0;n<limit;n+=2){
            if(world.getServer().computeOnServer(s->{
                var p=reader.position();
                check(prior.distanceToSqr(p)<2.56,"skipped paving "+report());
                moved+=p.distanceTo(prior);prior=p;
                passed.add(reader.blockPosition());
                return condition.getAsBoolean();
            }))return;
            client.waitTicks(2);
        }
        server(()->check(condition.getAsBoolean(),why+" "+report()));
    }

    private String page(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    private void attentive(boolean seated){
        int[] entity={0};
        server(()->{
            check(StreetGlance.visitor(reader.streetGlance())==user().getId()
                && StreetGlance.seated(reader.streetGlance())==seated,"no glance "+reader.streetGlance());
            entity[0]=reader.getId();
        });
        client.runOnClient(mc->dev.wildercord.client.render.VisitorSight.check(
            (OathholdCitizen)mc.level.getEntity(entity[0]),mc.player,seated));
    }
    private StreetSoundRoll recording;
    private int actorId;
    private int frame;
    private final HashSet<String> said=new HashSet<>(),mixed=new HashSet<>(),opened=new HashSet<>();

    @Override protected void waitForSpeech(int ticks){
        if(recording==null){super.waitForSpeech(ticks);return;}
        for(int i=0;i<ticks;i++){
            recording.throttle();
            client.runOnClient(mc->{
                var voice=StreetVoices.status(actorId);
                String cue="quiet";
                if(voice!=null){
                    var line=Speech.get(voice.key());
                    var actor=(OathholdCitizen)mc.level.getEntity(actorId);
                    check(actor!=null && line!=null && PersonalReading.fits(actor,line),"wrong speaker "+voice);
                    if(said.add(voice.key()))System.out.println("SPARE PAGE heard "+voice.key()+" "+voice.ms()+" frame "+frame);
                    if(voice.playing() && voice.channel())mixed.add(voice.key());
                    var v=new LivingEntityRenderState();
                    PageReading.capture(actor,v);
                    var face=v.getData(PageReading.KEY);
                    if(face!=null && face.mouth().open()>.29F)opened.add(voice.key());
                    cue=voice.key()+"/"+voice.ms();
                }
                recording.render(mc,"bench_"+(++frame),cue);
            });
            client.waitTicks(1);
        }
    }
    private void spoken(String stem,boolean finish){
        String key="shoelace/"+stem;
        var line=Speech.get(key);
        check(line!=null && page().contains(line.words()),"mismatched screen "+page());
        for(int tick=0;tick<line.ticks()+88;tick++){
            if(said.contains(key)){
                if(!finish && opened.contains(key) && (!recording.enabled() || mixed.contains(key)))break;
                if(finish && client.computeOnClient(mc->StreetVoices.status(actorId)==null))break;
            }
            waitForSpeech(1);
        }
        check(said.contains(key) && opened.contains(key),"missing speech or mouth "+key+" "+said+" "+opened);
        if(recording.enabled())check(mixed.contains(key),"no sound channel "+key+" "+mixed);
        if(finish)check(client.computeOnClient(mc->StreetVoices.status(actorId)==null),"still speaking "+key);
        else check(client.computeOnClient(mc->StreetVoices.status(actorId)!=null),"too late to interrupt "+key);
    }
    private void acrossTheBook(){
        server(()->{
            var p=user();
            actorId=reader.getId();
            var chair=reader.day().market.venue().place();
            var front=chair.toward();
            var right=front.getClockWise();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"need an empty hand");
            var eye=chair.here().add(front.getStepX()*2.9+right.getStepX()*1.08,-.5,
                front.getStepZ()*2.9+right.getStepZ()*1.08);
            var body=p.getBoundingBox().move(eye.subtract(p.position()));
            check(level.noCollision(p,body) && !level.noCollision(p,body.move(0,-.15,0)),"blocked seat "+eye);
            var look=reader.position().add(0,.74,0).subtract(eye.add(0,p.getEyeHeight(),0));
            float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
            float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
            p.teleportTo(level,eye.x,eye.y,eye.z,Set.of(),yaw,pitch,false);
            check(p.hasLineOfSight(reader),"hidden reader");
            p.setShiftKeyDown(true);
            try{reader.mobInteract(p,InteractionHand.MAIN_HAND);}
            finally{p.setShiftKeyDown(false);}
            check(FolkTalk.listening(p,reader),"ignored while seated");
        });
        client.waitForScreen(ConversationScreen.class);
        waitForSpeech(8);
        attentive(true);
        picture("page_greeting");
    }
    @Override protected void record(){
        place("spare_page",-64,599,-19,650,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        afternoon();
        time(when);
        view("before",-40,2.61,627,-35,2,631);
        loaded(-35,0,631);
        server(this::spawn);
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(445,"no departure",()->reader.day().market!=null && reader.day().feet.index()>=1);
            server(()->{
                var walk=reader.day().market;
                check(walk.betweenErrands() && reader.day().goal()==RECOVER && walk.venue().place().seated(),report());
                check(!walk.join(user(),1),"joined while walking");
                System.out.println("SPARE PAGE left "+report());
            });
            picture("page_heading_out");
            until(390,"no quiet seat",()->reader.day().market!=null && reader.day().market.held()>=27);
            var place=world.getServer().computeOnServer(s->reader.day().market.venue().place());
            var chair=place.here();
            var dir=place.toward();
            var right=dir.getClockWise();
            view("page",chair.x+dir.getStepX()*2.65+right.getStepX()*1.18,2.45,
                chair.z+dir.getStepZ()*2.65+right.getStepZ()*1.18,chair.x,2.29,chair.z);
            server(()->{
                var m=reader.day().market;
                check(reader.position().distanceToSqr(chair)<.12 && !StreetSeat.vacant(user(),place.seat(),dir),report());
                check(LaneTrip.act(reader.walkAbout())==LaneTrip.Act.READ,report());
                check(!m.join(user(),1),"spectator read the marked page");
                System.out.println("SPARE PAGE sat "+report());
            });
            try(var tape=new StreetSoundRoll(client,true)){
                recording=tape;
                acrossTheBook();
                spoken("third",true);
                pick(0);
                picture("page_question");
                spoken("margin",true);
                pick(0);
                check(page().contains("shoes"),page());
                picture("page_response");
                attentive(true);
                spoken("shoes",true);
                waitForSpeech(9);
            }finally{recording=null;}
            server(()->{
                var m=reader.day().market;
                check(m!=null && !m.join(user(),2),"stale reading response "+report());
                var entry=Life.history(reader).last(guest,SHARED);
                check(entry!=null,"no page memory");
                System.out.println("SPARE PAGE read "+entry.subject());
            });
            leave();
            server(()->{
                check(reader.streetGlance()==0,"still addressing a spectator");
                prior=reader.position();
            });
            until(950,"did not return",()->reader.day().market==null && PostNews.atPost(reader));
            server(()->{
                check(moved>4 && passed.size()>=3 && reader.walkAbout()==0 && reader.day().tookReadingBreak(),report());
                System.out.println("SPARE PAGE returned "+report());
            });
            view("back",-40,2.61,627,-35,2,631);
        }finally{world.getServer().runCommand("gamerule advance_time false");}
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var reopen=save.open()){
            world=reopen;
            reopen.getServer().waitFor(s->s.overworld().getEntity(id)!=null,365);
            client.waitTicks(25);
            reopen.getServer().runOnServer(s->{
                level=s.overworld();
                reader=(OathholdCitizen)level.getEntity(id);
                check(reader!=null && reader.day().tookReadingBreak(),"lost today's break");
                actorId=reader.getId();
                check(reader.day().market==null && Life.history(reader).last(guest,SHARED)!=null,
                    "forgot company or reopened same slot "+report());
                System.out.println("SPARE PAGE reloaded "+report());
            });
            try(var tape=StreetSoundRoll.returnVisit(client)){
                recording=tape;
                frame=0;
                meet("sweeper","page_memory",m->id.equals(m.getUUID()),true);
                attentive(false);
                check(page().contains("note in the margin") && page().contains("shoes"),page());
                System.out.println("SPARE PAGE recognised "+page());
                client.runOnClient(mc->{
                    var screen=(ConversationScreen)mc.gui.screen();
                    if(screen.width>=427 && screen.height>=240){
                        int last=Speech.get("shoelace/heartbeat").words().length()-1;
                        check(screen.displays(0) && screen.displays(last),"return visit cuts off the end of the spoken line");
                    }
                });
                spoken("heartbeat",true);
                pick(1);
                spoken("work",false);
                waitForSpeech(34);
                check(client.computeOnClient(mc->StreetVoices.status(actorId)!=null),"interruption came after the line");
                leave();
                waitForSpeech(9);
                check(client.computeOnClient(mc->StreetVoices.status(actorId)==null),"talking after goodbye");
                server(()->check(!dev.wildercord.folk.Utterance.speaking(reader),"server still speaking"));
                check(said.size()==5 && said.equals(opened),"incorrect sequence "+said+" "+opened);
                System.out.println("SPARE PAGE finished "+said+" channels "+mixed);
            }finally{recording=null;}
        }
    }
}
