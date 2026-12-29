package dev.wildercord.aura.world;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.StreetSoundRoll;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.aura.world.FallenChalk.*;

/** Start with the live timetable and the entire campus. No actor is
 * moved or told to speak. The visitor changes standing between two
 * introductions so that the guarded and candid readings can be compared. */
public final class TheChippedStoneTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> cast=new EnumMap<>(SectCast.class);
    private final Set<String> voices=new HashSet<>(),heard=new HashSet<>();
    private AABB area;
    private int dawn,frame;
    private final int[] ids=new int[3];
    private StreetSoundRoll film;
    private long court;

    @Override protected int distance(){return 9;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?64:12;}
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private void count(){
        cast.clear();
        for(var m:level.getEntitiesOfClass(SectMember.class,area))cast.put(m.person(),m);
        int n=0;
        for(var c:new SectCast[]{INNER,WANDERER,INSTRUCTOR}){
            var m=cast.get(c);
            check(m!=null && m.resident() && SpareLesson.cast(m),"missing "+c);
            ids[n++]=m.getId();
            System.out.println("CHALK role "+c+" "+m.person().nameIn(m.campus())+" "+m.position());
        }
    }
    @Override protected void verify(){
        area=new AABB(pos(-112,-2,-44),pos(112,15,44));
        count();
        var m=cast.get(INNER);court=m.address();
        for(dawn=0;dawn<192000;dawn+=24000)
            if(SectDay.incident(dawn,m.campus())==SectDay.Incident.BOUT)break;
        check(dawn<192000,"no incident");
        System.out.println("CHALK day "+dawn+" court "+BlockPos.of(court)+" seed "+m.campus());
    }
    private void show(){
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
            mc.gui.toastManager().clear();
        });
    }
    private void record(int ticks){
        for(int f=0;f<ticks;f++){
            String name=String.format(Locale.ROOT,"lesson_%04d",frame++);
            client.runOnClient(mc->{
                var clock=new StringBuilder();
                for(int id:ids){
                    var cue=StreetVoices.status(id);
                    if(cue==null)continue;
                    if(cue.playing())heard.add(cue.key());
                    if(voices.add(cue.key()))System.out.println("CHALK line "+cue.key()+" "+id+" "+mc.level.getGameTime());
                    clock.append(cue.key()).append("/").append(cue.ms()).append(" ");
                }
                if(film.enabled())film.render(mc,name,clock.toString());
            });
            if(film.enabled())film.throttle();
            else if(f%21==0)photo(name);
            client.waitTicks(1);
        }
    }
    private void photo(String angle){client.takeScreenshot(TestScreenshotOptions.of(angle).disableCounterPrefix());}
    private FallenChalk roll(){return FallenChalk.get(cast.get(INNER));}
    private void waitUntil(String what,int budget,BooleanSupplier ready){
        for(int n=0;n<budget;n+=8){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(8);
        }
        server(()->{
            for(var c:new SectCast[]{INNER,WANDERER,INSTRUCTOR}){
                var m=cast.get(c);
                System.out.println("CHALK "+c+" "+m.duty()+" "+m.position()+" -> "+m.destination()+" "+m.plan()
                    +" busy "+m.busy()+" duty "+m.onDuty(level.getOverworldClockTime()));
            }
            check(false,what+" "+roll()+" world "+level.getOverworldClockTime());
        });
    }
    private boolean reached(SectCast c){
        var m=cast.get(c);
        var p=m.plan();
        return m.positionFor(p).closerToCenterThan(m.position(),1.21) && m.duty()==p.duty();
    }
    private void call(SectCast who){
        server(()->{
            var m=cast.get(who);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            // Prefer the front of the speaker, just off the partner's line.
            for(double range:new double[]{3.05,2.63,2.21,3.33,1.71})for(int i:new int[]{2,-2,1,-1,0,3,-3,4,-4,5,-5,6}){
                float angle=m.getYRot()+30*i;
                double a=Math.toRadians(angle);
                var seat=m.position().add(-sin(a)*range,0,cos(a)*range);
                var volume=p.getBoundingBox().move(seat.subtract(p.position()));
                if(!level.noCollision(p,volume) || level.noCollision(p,volume.move(0,-.24,0))
                    || !level.getEntitiesOfClass(SectMember.class,volume.inflate(.31)).isEmpty())continue;
                p.teleportTo(level,seat.x,seat.y,seat.z,Set.of(),angle+180,8,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                if(!p.hasLineOfSight(m) || !m.hasLineOfSight(p))continue;
                m.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(p,m),"unavailable "+who);
                return;
            }
            throw new AssertionError("No standing room beside "+who);
        });
        client.waitForScreen(ConversationScreen.class);client.waitTicks(8);show();
    }
    private void pick(int key,String word){
        client.getInput().pressKey(InputConstants.KEY_1+key-1);
        client.waitTicks(5);
        var words=client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen s?
            s.getNarrationMessage().getString():"closed");
        System.out.println("CHALK page "+key+" "+words);
        check(words.contains(word),"wanted "+word+" in "+words);
    }
    private void leave(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(6);
    }
    private void privateWord(){
        call(INNER);
        pick(2,"fine");record(43);
        pick(1,"myself");record(61);
        photo("guarded");leave();
        server(()->{
            var a=cast.get(INNER);
            check(!Friendship.of(user(),a).shared(Friendship.Part.WRIST),"confided in stranger");
            Friendship.record(user(),a,Friendship.Part.TRUST,65,0);
            var wool=new ItemStack(Items.WOOL.white(),2);
            wool.set(DataComponents.CUSTOM_NAME,Component.literal("My blanket"));
            user().setItemInHand(InteractionHand.MAIN_HAND,wool);
        });
        call(INNER);
        pick(2,"fine");record(42);
        pick(1,"my wrist");record(75);
        pick(2,"plain white wool");photo("keepsake");
        server(()->{
            check(!roll().hasCloth() && user().getMainHandItem().getCount()==2,"lost a blanket");
            user().setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WOOL.white(),2));
        });
        leave();
        call(INNER);
        pick(2,"fine");client.waitTicks(38);
        pick(1,"my wrist");client.waitTicks(75);
        pick(2,"looser");record(51);
        pick(1,"three years");record(63);
        pick(1,"one day");record(55);
        pick(1,"night bell");photo("promise");leave();
        server(()->{
            check(user().getMainHandItem().getCount()==1 && roll().hasCloth(),"linen not exchanged");
            check(roll().mayAsk(user().getUUID()),"no private commitment");
            user().setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    @Override protected void record(){
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->level.getServer().getPlayerList().setViewDistance(distance()));
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("stone",SchoolCourtPiece.campus(upper,-6),-6);
        time(dawn+9430);
        view("mark",-18.17,2.63,-1.21,-17.9,2.24,3);
        waitUntil("arrival",1100,()->reached(INNER) && reached(WANDERER));
        show();
        try(var camera=new StreetSoundRoll(client)){
            film=camera;
            time(dawn+9860);
            for(int i=0;i<83;i++){
                record(10);
                if(world.getServer().computeOnServer(s->roll()!=null && roll().turn()>=9 && roll().after()<=level.getGameTime()))break;
            }
            server(()->check(roll()!=null && roll().turn()==9,"missing first conversation "+roll()));
            photo("attendance");
            view("chips",-19.12,2.43,2.53,-19,2.18,6);
            time(dawn+10730);
            for(int i=0;i<60;i++){
                record(10);
                if(world.getServer().computeOnServer(s->roll().seen(ARRANGED) && roll().after()<=level.getGameTime()))break;
            }
            server(()->{
                check(roll().seen(ARRANGED),"no stand-in "+roll());
                var a=cast.get(INNER);var b=cast.get(WANDERER);
                var speech=new AABB(a.position(),b.position()).inflate(.7,1,.7);
                check(level.getEntitiesOfClass(SectMember.class,speech,e->e!=a && e!=b).isEmpty(),
                    "a classmate standing in the conversation");
            });
            privateWord();
            time(dawn+14600);
            view("column",-19.74,2.53,5.4,-22,2.18,4);
            waitUntil("teacher at the chipped stone",1120,()->reached(INSTRUCTOR));
            call(INSTRUCTOR);
            pick(2,"Why");record(57);
            pick(1,"keep her place");record(54);photo("kept");leave();
            server(()->{
                check(roll().reply()==Reply.KEPT,"other result");
                user().setGameMode(GameType.SPECTATOR);
            });
            time(dawn+24000+2090);
            view("substitute",-18.91,2.74,4.46,-19.11,2.29,-1.79);
            waitUntil("class",1360,()->reached(WANDERER) && reached(INNER) && reached(INSTRUCTOR));
            for(int n=0;n<60;n++){
                record(9);
                if(world.getServer().computeOnServer(s->roll().seen(FINISHED)))break;
            }
            photo("taught");
            server(()->{
                var a=cast.get(INNER);var b=cast.get(WANDERER);
                check(a.distanceToSqr(b)>3.0*3.0,"practice sword within reach of seated observer");
                check(roll().seen(FINISHED|WATCHED) && a.duty()==SectDuty.WATCH && b.duty()==SectDuty.DRILL,
                    "no lesson "+roll());
                check(Life.history(a).last(Life.identity(b),LifeHistory.Event.COVERED)!=null,"no memory");
                System.out.println("CHALK completed "+roll()+" watched "+a.position()+" taught "+b.position());
            });
            check(voices.containsAll(Set.of("cuff/trust","cuff/stranger","cuff/wrap","pebble/cover","slate/safe")),
                "missing performances "+voices);
            System.out.println("CHALK captured "+frame+" frames, playing "+heard.size()+" of "+voices.size()+" "+heard);
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var resumed=save.open()){
            world=resumed;
            client.waitTicks(77);
            resumed.getServer().runOnServer(s->{
                level=s.overworld();
                count();
                check(roll().court()==court && roll().reply()==Reply.KEPT && roll().seen(FINISHED|WATCHED),"lost record");
            });
            client.waitTicks(77);
            // Stand in the open court before dawn while she's still at
            // the west stone. The world clock advances, the pupil walks.
            view("dawn",-13.7,2.62,5.7,-17.2,2.33,-1.43);
            server(()->{
                user().setGameMode(GameType.SURVIVAL);
                user().resetFallDistance();
                user().setDeltaMovement(Vec3.ZERO);
            });
            client.waitTicks(7);
            time(dawn+3*24000+1010);
            waitUntil("recovered",850,()->roll().phase()==WELL && cast.get(INNER).wrist()==0);
            server(()->{
                check(Friendship.of(user(),cast.get(INNER)).shared(Friendship.Part.WRIST),"lost confidence");
                System.out.println("CHALK returned "+roll());
            });
            waitUntil("an invitation on her own feet",480,()->roll().seen(RETURNED));
            show();client.waitTicks(17);photo("called");
            server(()->{
                var a=cast.get(INNER);
                check(user().distanceToSqr(a)<11 && !FolkTalk.inConversation(user()),"remote or compulsory lesson");
                check(!a.company().busy(),"accepted without a reply");
            });
            client.waitTicks(38);
            call(INNER);
            pick(2,"fist");client.waitTicks(42);photo("returned");
            pick(1,"catch");client.waitTicks(44);leave();
            server(()->{
                var a=cast.get(INNER);var p=user();
                var step=p.position().subtract(a.position()).normalize();
                var mark=a.position().add(step.scale(1.96));
                p.teleportTo(level,mark.x,mark.y,mark.z,Set.of(),p.getYRot(),p.getXRot(),false);
                check(a.company().with(p),"not my class");
            });
            waitUntil("first attack",130,()->SectCompany.lesson(cast.get(INNER).matchCode()));
            client.waitTicks(10);photo("catch");
            waitUntil("a complete lesson",564,()->!cast.get(INNER).company().busy());
            server(()->check(Friendship.of(user(),cast.get(INNER)).practices()==1,"no practice memory"));
        }
    }
}
