package dev.wildercord.world.sites.masters;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.lore.LoreJournalScreen;
import dev.wildercord.client.lore.SatchelScreen;
import dev.wildercord.client.oathhold.MarinerScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.LoreJournal;
import dev.wildercord.lore.Postbag;
import dev.wildercord.lore.RecoveryChecks;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.BellMould;
import dev.wildercord.world.sites.oathhold.SatchelRoads;
import dev.wildercord.world.sites.oathhold.MarinerChart;
import dev.wildercord.world.sites.oathhold.MarinerRoute;
import java.util.EnumMap;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.lore.Keepsake.*;

public final class SatchelTest extends BuildingGallery {
    private static final SectCast[] READERS={SectCast.GARDENER,SectCast.RINGER,SectCast.COPYIST,
        SectCast.INSTRUCTOR,SectCast.ANGLER,SectCast.SENTINEL,SectCast.ARCHIVIST,SectCast.ELDER};
    private final EnumMap<SectCast,SectMember> cast=new EnumMap<>(SectCast.class);
    private long saved;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    @Override protected int distance(){return 9;}

    @Override protected void verify(){
        var bounds=new AABB(pos(-82,-1,-31),pos(82,13,33));
        for(var m:level.getEntitiesOfClass(SectMember.class,bounds))cast.put(m.person(),m);
        check(cast.size()==21,"residents "+cast.size());
    }

    @Override protected void record(){
        square("courier",15);
        client.waitTicks(32);
        server(()->RecoveryChecks.field(user()));
        client.waitTicks(12);
        server(()->RecoveryChecks.records(user()));
        client.waitTicks(12);
        server(()->RecoveryChecks.powers(user()));
        scale(3);
        open();
        page(LANTERN,"missing");
        firstTrip();
        key(InputConstants.KEY_ESCAPE);
        client.waitForScreen(LoreJournalScreen.class);
        key(InputConstants.KEY_ESCAPE);
        server(()->user().setGameMode(GameType.SPECTATOR));
        var court=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("post",SchoolCourtPiece.campus(court,-6),-6);
        client.waitTicks(66);
        speak(SectCast.NOVICE);
        picture("directions");
        key(InputConstants.KEY_ESCAPE);
        for(int i=0;i<8;i++)deliver(i);
        speak(SectCast.ELDER);
        picture("after");
        key(InputConstants.KEY_ESCAPE);
        server(()->{
            var p=user();
            check(hasRoad(p),"milepost");
            check(!Postbag.grant(p,MILEPOST),"duplicate");
            for(var k:Keepsake.values())if(k!=SATCHEL)Postbag.grant(p,k);
            saved=Postbag.record(p);
            check(found(saved)==47 && returned(saved)==8 && (saved>>>56)==170,"full journal "+Long.toHexString(saved));
            check(p.getInventory().countItem(Postbag.CASE)==1,"duplicate carrier");
            p.removeAllEffects();
        });
        client.waitFor(mc->found(Postbag.record(mc.player))==47,120);
        scale(2);
        open();
        int index=0;
        for(var k:new Keepsake[]{SPOOL,SKIFF,MASK,MILEPOST,HOLLOW,VENOM})page(k,"folio"+(index++));
        roads();
        for(var k:Keepsake.values()){
            pick(k);
            int over=client.computeOnClient(mc->((SatchelScreen)mc.gui.screen()).overflow());
            check(over==0,"clipped "+k+" by "+over);
        }
        page(STONE,"selected");
        button("Pack");
        client.waitFor(mc->Postbag.held(mc.player.getMainHandItem())==STONE,100);
        picture("packed");
        key(InputConstants.KEY_ESCAPE);
        key(InputConstants.KEY_ESCAPE);
        client.waitTicks(9);
        server(()->RecoveryChecks.invoke(user()));
        System.out.println("POST actual H, 48 selections, six pages and a server-verified choice");
    }

    private void checkChart(MarinerRoute route,int stop,boolean moving){
        client.waitFor(mc->mc.gui.screen() instanceof MarinerScreen,120);
        client.waitTicks(3);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof MarinerScreen s &&
            s.route()==route && s.stopIndex()==stop && s.zoom()==4 && s.moving()==moving),
            "route "+route+" stop "+stop+" moving "+moving);
    }

    private void backTo(Keepsake k){
        key(InputConstants.KEY_ESCAPE);
        client.waitFor(mc->mc.gui.screen() instanceof SatchelScreen s &&
            s.showingRoads() && s.selected()==k.slot,48);
    }

    private void firstTrip(){
        pick(SATCHEL);
        key(InputConstants.KEY_R);
        picture("routes_first");
        key(InputConstants.KEY_1);
        checkChart(MarinerRoute.VOYAGES,0,true);
        backTo(SATCHEL);
        pick(LANTERN);
        picture("routes_missing");
        key(InputConstants.KEY_2);
        checkChart(MarinerRoute.GARDENS,4,false);
        backTo(LANTERN);
        key(InputConstants.KEY_R);
        server(()->check(MarinerChart.pin(LanternRegister.letters(user()))==null,"preview marked a route"));
    }

    private void roads(){
        var packed=client.computeOnClient(mc->Postbag.held(Postbag.find(mc.player)));
        pick(FLUTE);
        button("Routes");
        check(client.computeOnClient(mc->mc.gui.screen().children().stream().anyMatch(w->
            w instanceof Button b && b.visible && b.getMessage().getString().contains("6 × Diamond"))),
            "wrong share on the Pearl Hart");
        picture("routes_flute");
        click(client.computeOnClient(mc->{
            for(var child:mc.gui.screen().children())if(child instanceof Button b && b.visible &&
                b.getMessage().getString().startsWith("2. Kestrel Row"))
                return new double[]{b.getX()+b.getWidth()/2.,b.getY()+b.getHeight()/2.};
            throw new AssertionError("no address for Kestrel Row");
        }));
        checkChart(MarinerRoute.GARDENS,5,false);
        picture("routes_kestrel");
        backTo(FLUTE);
        key(InputConstants.KEY_1);
        checkChart(MarinerRoute.VOYAGES,1,false);
        picture("routes_pearl");
        key(InputConstants.KEY_M);
        var mark=new MarinerChart.Pin(MarinerRoute.VOYAGES,1);
        client.waitFor(mc->mc.gui.screen()==null && mark.equals(MarinerChart.pin(LanternRegister.letters(mc.player))),104);
        open();
        pick(PAW);
        key(InputConstants.KEY_R);
        picture("routes_paw");
        for(var voyage:dev.wildercord.world.sites.oathhold.Manifest.ALL){
            pick(voyage.proof);
            check(client.computeOnClient(mc->mc.gui.screen().children().stream().anyMatch(w->
                w instanceof Button b && b.visible && b.getMessage().getString().startsWith("1. "+voyage.ship)
                    && b.getMessage().getString().contains("First payment"))),"ticket for "+voyage);
        }
        for(var bell:BellMould.ALL){
            pick(bell.proof);
            var route=new MarinerChart.Pin(MarinerRoute.BELLS,bell.slot);
            int i=SatchelRoads.forGift(bell.proof).indexOf(route);
            check(i>=0 && i<5,"no ticket for "+bell);
            if(bell==BellMould.WREN)picture("routes_bell");
            key(InputConstants.KEY_1+i);
            checkChart(MarinerRoute.BELLS,bell.slot,false);
            if(bell==BellMould.LILY)picture("routes_lily");
            backTo(bell.proof);
        }
        pick(IRON);
        picture("routes_iron");
        scale(3);
        picture("routes_small");
        key(InputConstants.KEY_2);
        checkChart(MarinerRoute.SAND,11,false);
        picture("routes_fighter");
        backTo(IRON);
        key(InputConstants.KEY_3);
        checkChart(MarinerRoute.BRASS,0,true);
        backTo(IRON);
        key(InputConstants.KEY_4);
        checkChart(MarinerRoute.COURT,2,false);
        picture("routes_hearing");
        backTo(IRON);
        key(InputConstants.KEY_5);
        checkChart(MarinerRoute.WARDS,11,false);
        picture("routes_ward");
        backTo(IRON);
        pick(COLLAR);
        picture("routes_mojito");
        // Repeated clicks in the left page browse without packing.
        pick(IRON);
        pick(IRON);
        button("Keepsake");
        client.waitTicks(4);
        server(()->{
            check(mark.equals(MarinerChart.pin(LanternRegister.letters(user()))),"preview overwrote a mark");
            check(Postbag.record(user())==saved && Postbag.held(Postbag.find(user()))==packed,"ticket consumed a gift");
        });
        System.out.println("POST marked Pearl Hart, inspected Kestrel Row, Three Circles, Two in Brass and the court without disturbing the bird");
    }

    private static boolean hasRoad(ServerPlayer p){
        return MILEPOST.earned(Postbag.record(p)) && returned(Postbag.record(p))==8;
    }

    private void deliver(int i){
        var who=READERS[i];
        speak(who);
        picture("letter"+i);
        key(InputConstants.KEY_1+(i&1));
        server(()->{
            var player=user();
            check(returned(Postbag.record(player))==i+1,"delivery "+who);
            check(Friendship.of(player,cast.get(who)).shared(Friendship.Part.LETTER),"shared "+who);
            check(LoreJournal.data(player).has("learned:dispatch_"+i+((i&1)==0?"_a":"_b")),"journal "+i);
        });
        picture("reply"+i);
        key(InputConstants.KEY_ESCAPE);
    }

    private void speak(SectCast who){
        server(()->{
            var m=cast.get(who);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,m.getX(),m.getY(),m.getZ()+1.5,Set.<Relative>of(),180,6,false);
        });
        client.waitTicks(9);
        server(()->check(FolkTalk.greet(user(),cast.get(who)),"meet "+who));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(8);
        readNext("This school",4,who);
        readNext("About the lost mail",3,who);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"post "+who);
    }

    private void readNext(String label,int max,SectCast who){
        long before=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
        button(label);
        // The same screen receives the new offer. Wait for the actual
        // reply packet, never for an arbitrary number of header buttons.
        client.waitFor(mc->!(mc.gui.screen() instanceof ConversationScreen screen) || screen.offer()!=before);
        String details=client.computeOnClient(mc->{
            if(!(mc.gui.screen() instanceof ConversationScreen screen))return "closed";
            var labels=screen.children().stream().filter(b->b instanceof Button).map(b->((Button)b).getMessage().getString()).toList();
            int n=screen.answerCount();
            if(n<1 || n>max || screen.offer()==before)
                return "stalled "+n+" answers "+labels+" "+screen.getNarrationMessage().getString();
            if(label.equals("This school") && !labels.contains("About the lost mail"))
                return "no mail choice "+labels;
            return "ok";
        });
        if(!details.equals("ok")){
            picture("stalled");
            server(()->{
                var actor=cast.get(who);
                System.out.println("POST stall "+who+" d2="+user().distanceToSqr(actor)+" sight="+user().hasLineOfSight(actor)
                    +" at "+actor.position()+" from "+user().position());
            });
            throw new AssertionError(who+" "+details);
        }
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(43);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                check(Postbag.record(p)==saved,"record after save "+Long.toHexString(Postbag.record(p)));
                check(new MarinerChart.Pin(MarinerRoute.VOYAGES,1).equals(MarinerChart.pin(LanternRegister.letters(p))),
                    "lost a mark after reload");
                RecoveryChecks.reload(p);
            });
            client.waitFor(mc->Postbag.record(mc.player)==saved,100);
            System.out.println("POST complete "+Long.toHexString(saved)+" after restart");
        }
    }

    private void scale(int n){
        client.runOnClient(mc->{mc.options.guiScale().set(n);mc.resizeGui();});
        client.waitTicks(6);
    }

    private void open(){
        key(InputConstants.KEY_H);
        client.waitForScreen(LoreJournalScreen.class);
        button("Satchel");
        client.waitForScreen(SatchelScreen.class);
    }

    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }

    private void button(String label){
        double[] spot=client.computeOnClient(mc->{
            for(var child:mc.gui.screen().children()){
                if(child instanceof Button b && b.getMessage().getString().equals(label)){
                    return new double[]{b.getX()+b.getWidth()/2.,b.getY()+b.getHeight()/2.};
                }
            }
            throw new AssertionError("button "+label);
        });
        click(spot);
    }

    private void click(double[] spot){
        double scale=client.computeOnClient(mc->mc.getWindow().getGuiScale());
        client.getInput().setCursorPos(spot[0]*scale,spot[1]*scale);
        client.waitTicks(2);
        try{
            client.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
            client.waitTicks(3);
        }finally{
            client.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
        }
        client.waitTicks(3);
    }

    private void pick(Keepsake k){
        int first=client.computeOnClient(mc->((SatchelScreen)mc.gui.screen()).page());
        for(int i=0;i<Math.floorMod(k.slot/8-first,6);i++)key(InputConstants.KEY_PAGEDOWN);
        int reached=client.computeOnClient(mc->((SatchelScreen)mc.gui.screen()).page());
        if(reached!=k.slot/8)picture("page_mismatch");
        check(reached==k.slot/8,"page "+first+" to "+k+" got "+reached);
        click(client.computeOnClient(mc->{
            var book=(SatchelScreen)mc.gui.screen();
            return new double[]{book.pocketX(k.slot),book.pocketY(k.slot)};
        }));
        int chosen=client.computeOnClient(mc->((SatchelScreen)mc.gui.screen()).selected());
        if(chosen!=k.slot)picture("pocket_mismatch");
        check(chosen==k.slot,"slot "+k+" got "+Keepsake.at(chosen));
    }

    private void page(Keepsake k,String label){pick(k);picture(label);}

    private void picture(String name){
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("post_"+name).disableCounterPrefix());
    }
}
