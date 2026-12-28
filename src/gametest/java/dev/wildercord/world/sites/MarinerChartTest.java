package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.MarinerScreen;
import dev.wildercord.client.oathhold.RegisterScreen;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LanternRegister.*;
import static dev.wildercord.world.sites.oathhold.LampBook.*;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.*;
import static com.mojang.blaze3d.platform.InputConstants.*;

/** Real controls from the Register into the chart, a moving mark
 * through a Survival loan, a fixed mark after relog and back again. */
public final class MarinerChartTest extends ANewDay {
    private static final BlockPos BASE=new BlockPos(0,169,0);
    @Override protected int distance(){return 6;}

    private void tap(int key){
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        client.waitTicks(4);
    }
    private void click(String text){
        var xy=client.computeOnClient(mc->{
            for(var w:mc.gui.screen().children())if(w instanceof Button button && button.visible && button.active &&
                    button.getMessage().getString().startsWith(text)){
                double scale=mc.getWindow().getGuiScale();
                return new double[]{(button.getX()+button.getWidth()/2.)*scale,(button.getY()+button.getHeight()/2.)*scale};
            }
            return new double[]{-1,-1};
        });
        check(xy[0]>0,"no button "+text);
        client.getInput().setCursorPos(xy[0],xy[1]);
        client.waitTicks(2);
        client.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        client.waitTicks(8);
    }
    private void menu(){
        client.waitFor(mc->mc.gui.screen() instanceof RegisterScreen,75);
        client.waitTicks(3);
    }
    private void open(){
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register"));
        menu();
    }
    private void chart(){
        client.waitFor(mc->mc.gui.screen() instanceof MarinerScreen,89);
        client.waitTicks(3);
    }
    private void verify(MarinerRoute r,int stop,int scale,boolean moving){
        check(client.computeOnClient(mc->mc.gui.screen() instanceof MarinerScreen s &&
            s.route()==r && s.stopIndex()==stop && s.zoom()==scale && s.moving()==moving),
            "Expected "+r+" "+stop+" "+scale+" moving="+moving);
    }
    private void bird(MarinerRoute r,int i,BlockPos at){
        client.waitFor(mc->{
            var p=mc.player;
            var pin=new MarinerChart.Pin(r,i);
            var b=guide(p);
            return pin.equals(MarinerChart.pin(letters(p))) && focus(letters(p))<0 &&
                b!=null && b.story()==pin.bird() && b.at().equals(BASE.offset(at));
        },115);
    }
    private void atSign(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        place("street",304,688,367,751,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(1828);
        view("meeting",336.5,3.05,709,336,6,720);
        var tile=BASE.offset(339,3,723);
        loaded(339,3,723);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.teleportTo(level,337.5,170,723.5,java.util.Set.of(),-90,-14,false);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(14);
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.waitTicks(7);
            client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atCenterOf(tile)));
            client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(tile),72);
            client.getInput().pressKey(o->o.keyUse);
            menu();
        }finally{client.getInput().releaseKey(o->o.keyShift);}
    }
    private void watch(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        place("mariner",896,112,959,223,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(4300);
        view("court",912,8.65,182,929,8,168);
        loaded(924,2,165);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,151);
        server(()->{
            user().getInventory().clearContent();
            MakingWingsTest.stepIn(user(),BASE.offset(Lifeline.BOX),Direction.EAST);
        });
        client.waitTicks(18);
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(6);
    }
    private void campPortraits(){
        click("Wild · N");verify(WILD,0,1,true);
        picture("first_sketch");
        for(var c:WildCamp.ALL){
            click(c.kind+" · ");
            verify(WILD,c.slot(),1,false);
            picture("print_"+c.slot());
        }
        tap(KEY_DOWN);verify(WILD,0,1,false);
        tap(KEY_UP);verify(WILD,5,1,false);
        tap(KEY_F);verify(WILD,0,1,true);
        tap(KEY_N);verify(BASKET,0,1,true);
        tap(KEY_N);tap(KEY_LEFT);verify(WILD,5,1,false);
        click("Mark.");
        bird(WILD,5,WildCamp.MOSS.point(-2,2,4));
        open();
        tap(KEY_R);chart();
        verify(WILD,5,1,false);
        tap(KEY_BACKSPACE);
        client.waitFor(mc->guide(mc.player)==null,68);
        open();
        tap(KEY_R);chart();
        click(BASKET.title);
    }
    private void streetSigns(){
        click("City · V");
        verify(BELLS,0,1,true);
        picture("golden_wren");
        tap(KEY_LEFT);verify(BELLS,12,1,false);
        tap(KEY_RIGHT);
        for(int i=1;i<=4;i++)tap(KEY_RIGHT);
        verify(BELLS,4,1,false);
        check(client.computeOnClient(mc->((MarinerScreen)mc.gui.screen()).stop().local().equals(
            BellMould.face(GateLivery.ALL.getFirst()))),"inner gate drum");
        tap(KEY_F);verify(BELLS,0,1,true);
        for(var r:MarinerRoute.STREET){
            click(r.title);
            verify(r,r.suggest(0),1,true);
            picture("hanging_"+r.key);
        }
        tap(KEY_LEFT);verify(DOGS,6,1,false);
        tap(KEY_RIGHT);verify(DOGS,0,1,false);
        click(GLOVES.title);
        tap(KEY_LEFT);verify(GLOVES,4,1,false);
        check(client.computeOnClient(mc->((MarinerScreen)mc.gui.screen()).stop().name().equals(RailWatch.get(4).name())),"west watch");
        tap(KEY_LEFT);verify(GLOVES,3,1,false);
        tap(KEY_F);verify(GLOVES,0,1,true);
        click(DOGS.title);
        tap(KEY_DOWN);verify(BELLS,0,1,true);
        tap(KEY_UP);verify(MarinerRoute.STREET.getLast(),MarinerRoute.STREET.getLast().suggest(0),1,true);
        click(CREWS.title);
        tap(KEY_LEFT);verify(CREWS,4,1,false);
        tap(KEY_P);verify(POST,0,1,true);
        tap(KEY_V);verify(BELLS,0,1,true);
        tap(KEY_V);verify(BASKET,0,1,true);
        tap(KEY_V);
        click(FEATHER.title);
        tap(KEY_RIGHT);
        click("Mark.");
        bird(FEATHER,1,FestivalStage.copper(true,0));
        open();
        tap(KEY_R);chart();
        verify(FEATHER,1,1,false);
        picture("lion_dance");
        tap(KEY_F);
        click("Follow.");
        bird(FEATHER,-1,FestivalStage.copper(false,0));
        open();
        tap(KEY_R);chart();
        verify(FEATHER,0,1,true);
        tap(KEY_BACKSPACE);
        client.waitFor(mc->guide(mc.player)==null,68);
        open();
        tap(KEY_R);chart();
        click(BASKET.title);
    }
    @Override protected void record(){
        atSign();
        tap(KEY_1);
        picture("open_register");
        click("Map of Oathhold");
        chart();
        verify(VOYAGES,0,1,true);
        picture("brass_plate");
        for(var r:MarinerRoute.COINS){
            click(r.title);
            verify(r,r.suggest(0),1,true);
            picture("plate_"+r.key);
        }
        streetSigns();
        campPortraits();
        click("Post · P");
        verify(POST,0,1,true);
        picture("post");
        for(var f:RelayHand.ALL){
            click(f.name());
            verify(POST,f.id()-1,1,false);
        }
        tap(KEY_DOWN);verify(POST,0,1,false);
        tap(KEY_UP);verify(POST,7,1,false);
        tap(KEY_F);verify(POST,0,1,true);
        tap(KEY_P);verify(BASKET,0,1,true);
        click("Meals");
        verify(SUPPER,0,1,true);
        picture("menu");
        int plate=0;
        for(var dish:dev.wildercord.cooking.SchoolDish.ALL){
            click(dish.title);
            verify(SUPPER,plate++,1,false);
            check(client.computeOnClient(mc->((MarinerScreen)mc.gui.screen()).stop().name().equals(dish.title)),"wrong course");
        }
        tap(KEY_DOWN);verify(SUPPER,0,1,false);
        tap(KEY_UP);verify(SUPPER,15,1,false);
        picture("last_dish");
        tap(KEY_F);verify(SUPPER,0,1,true);
        tap(KEY_P);verify(POST,0,1,true);
        tap(KEY_G);verify(SUPPER,0,1,true);
        tap(KEY_G);verify(BASKET,0,1,true);
        tap(KEY_G);
        click("Plum Peak");
        var apron=client.computeOnClient(mc->((MarinerScreen)mc.gui.screen()).stop().local());
        check(StreetCook.people().stream().anyMatch(f->f.dish()==dev.wildercord.cooking.SchoolDish.STONE &&
            apron.equals(new BlockPos(f.counterX(),2,f.counterZ()+f.side()))),"wrong street corner");
        click("Mark.");
        bird(SUPPER,15,apron);
        open();
        tap(KEY_R);chart();
        verify(SUPPER,15,1,false);
        tap(KEY_BACKSPACE);
        client.waitFor(mc->guide(mc.player)==null,68);
        open();
        tap(KEY_R);chart();
        click(BASKET.title);
        tap(KEY_UP);verify(BOAT,0,1,true);
        tap(KEY_UP);verify(WARDS,0,1,true);
        tap(KEY_UP);
        tap(KEY_K);
        verify(COURT,0,1,true); // No known address yet.
        tap(KEY_DOWN);verify(WARDS,0,1,true);
        tap(KEY_DOWN);verify(BOAT,0,1,true);
        tap(KEY_DOWN);verify(BASKET,0,1,true);
        tap(KEY_DOWN);verify(VOYAGES,0,1,true);
        tap(KEY_UP);verify(BASKET,0,1,true);
        tap(KEY_UP);verify(BOAT,0,1,true);
        tap(KEY_UP);verify(WARDS,0,1,true);
        tap(KEY_UP);verify(COURT,0,1,true);
        click(SAND.title);
        click("Zoom in");
        tap(KEY_EQUALS);
        tap(KEY_EQUALS);
        tap(KEY_EQUALS);
        verify(SAND,0,16,true);
        tap(KEY_RIGHT);
        verify(SAND,1,16,false);
        picture("fighter");
        tap(KEY_LEFT);
        tap(KEY_LEFT);
        verify(SAND,15,16,false);
        tap(KEY_HOME);
        tap(KEY_UP);
        verify(SLEEVE,2,1,true);
        tap(KEY_C);
        verify(SLEEVE,2,2,true);
        click("Follow");
        bird(SLEEVE,-1,Lifeline.BOX);
        watch();
        bird(SLEEVE,-1,Lifeline.BOX);
        check(client.computeOnClient(mc->number(letters(mc.player))==0 && Lifeline.record(mc.player)==0),
            "Opening the chart should not grant a light or a loan");
        var box=BASE.offset(Lifeline.BOX);
        client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atCenterOf(box)));
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(box),77);
        try{client.getInput().pressKey(o->o.keyUse);client.waitTicks(1);}
        finally{client.getInput().releaseKey(o->o.keyUse);}
        client.waitFor(mc->Lifeline.record(mc.player)==8 && mc.player.getInventory().countItem(Items.FISHING_ROD)==1,133);
        bird(SLEEVE,-1,new BlockPos(921,2,153));
        open();
        tap(KEY_R);
        chart();
        verify(SLEEVE,3,1,true);
        click("Zoom in");
        click("Zoom in");
        picture("cast");
        click(CHAIN.title);
        click("Next stop");
        verify(CHAIN,2,4,false);
        picture("page_at_sea");
        tap(KEY_M);
        bird(CHAIN,2,new BlockPos(900,-6,-91));
        System.out.println("MARINER all "+MarinerRoute.ALL.size()+" subjects, 16x fighter detail, loan moved the swallow, pinned the inkwell");
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && mc.player.getInventory().countItem(Items.FISHING_ROD)==1,277);
            bird(CHAIN,2,new BlockPos(900,-6,-91));
            client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register map"));
            chart();
            verify(CHAIN,2,1,false);
            click("Letters");
            menu();
            tap(KEY_1);
            tap(KEY_M);
            client.waitFor(mc->guide(mc.player)!=null && guide(mc.player).story()==0 &&
                MarinerChart.pin(letters(mc.player))==null && number(letters(mc.player))==0,86);
            open();
            tap(KEY_R);
            chart();
            tap(KEY_BACKSPACE);
            client.waitFor(mc->guide(mc.player)==null,68);
            System.out.println("MARINER recovered the pin, changed to a letter and recalled the bird on the real client");
        }
    }
}
