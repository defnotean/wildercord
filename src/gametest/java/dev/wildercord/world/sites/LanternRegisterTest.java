package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.RegisterScreen;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import java.util.Set;
import static dev.wildercord.world.sites.oathhold.LanternRegister.*;
import static dev.wildercord.world.sites.oathhold.LampBook.*;
import static com.mojang.blaze3d.platform.InputConstants.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The first route starts with an empty save. For the closing scene
 * use completed story fixtures. Their own native suites play through
 * all ten stories, including both ways out of the Exchange. */
public class LanternRegisterTest extends ANewDay {
    private static final BlockPos BASE=new BlockPos(0,169,0);

    private void tap(int key){
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        client.waitTicks(4);
    }
    private void click(String text){
        var xy=client.computeOnClient(mc->{
            for(var w:mc.gui.screen().children())if(w instanceof Button button &&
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
    private void atPage(int i,int f){
        check(client.computeOnClient(mc->mc.gui.screen() instanceof RegisterScreen w &&
            w.selection()==i && w.face()==f),"page "+i+" "+f);
    }
    private static final String[] MAKERS={"Osric River","Nesi Kelp"};
    private final java.util.Map<String,java.util.UUID> introduced=new java.util.HashMap<>();

    private OathholdCitizen only(String key,BlockPos home){
        var residents=level.getEntitiesOfClass(OathholdCitizen.class,
            new net.minecraft.world.phys.AABB(home).inflate(24,6,24),
            p->p.workplace().equals(home) && p.isAlive());
        check(residents.size()==1,key+" at "+home+" found "+residents.size());
        var c=residents.getFirst();
        var prior=introduced.putIfAbsent(key,c.getUUID());
        check(prior==null || prior.equals(c.getUUID()),"second "+key);
        check(c.getAirSupply()==c.getMaxAirSupply() && c.getHealth()==c.getMaxHealth(),key+" in danger");
        return c;
    }
    private void squareCrew(){
        only("sweeper",BASE.offset(-10,1,172));
        only("receptionist",BASE.offset(-7,2,176));
    }

    // The two eleven-block deliveries used to lose the far end of their
    // paving at the edge of the fixture. Watch both round trips and verify
    // identity again on the far side of the harbour visit.
    private void makers(boolean first){
        view(first?"market":"homecoming",-69,4.12,122,-68,2,116);
        loaded(-74,0,117);
        OathholdCitizen[] a=new OathholdCitizen[2];
        server(()->{
            for(int i=0;i<2;i++){
                a[i]=only(MAKERS[i],BASE.offset(-63-i,1,117-5*i));
                check(a[i].wingMaker()!=null && MAKERS[i].equals(a[i].wingMaker().name()),"trade "+i);
            }
        });
        if(!first)return;
        int[] trip={0,0};
        world.getServer().waitFor(s->{
            for(int i=0;i<2;i++){
                var c=a[i];
                check(c.isAlive() && Math.abs(c.getY()-170)<.2,"lost "+MAKERS[i]+" "+c.position());
                double fromHome=(-62.5-i)-c.getX();
                if(trip[i]==0 && fromHome>10.7)trip[i]=1;
                if(trip[i]==1 && fromHome<.3)trip[i]=2;
            }
            return trip[0]==2 && trip[1]==2;
        },1075);
        System.out.println("WINDOWS Osric and Nesi reached the far benches and returned on foot");
    }

    private void stage(boolean first){
        server(()->user().setGameMode(GameType.SPECTATOR));
        if(first){
            place("lights",-80,96,63,255,c->{
                OathholdInnerCore.build(c);
                OathholdFortifications.build(c);
                // Include the next chunk of Market Road as a destination.
                if(c.clipMinLx()>=-64)OathholdPopulation.build(c);
            });
            server(()->OathholdLaw.registerCityNow(level,0,169,0));
        }else{
            // Revisit the same square. Rebuilding it here doubles the crew.
            square("lights",1);
        }
        time(2320);
        makers(first);
        view(first?"bearing":"evening",.5,3.013,202,0,9,176);
        loaded(0,1,186);
        server(()->{
            squareCrew();
            check(at(0,1,186).is(GOLD_BLOCK) && at(0,0,186).is(SEA_LANTERN),"desk");
            var road=new CityFootpath(level,169,-20,149,20,211).from(0,0,210);
            road.steps(0,0,187);
            for(int s:new int[]{-1,1}){
                road.steps(7*s,0,188);
                road.steps(8*s,0,163);
            }
            user().getInventory().clearContent();
            user().getInventory().setSelectedSlot(8);
        });
        client.waitFor(mc->Playbill.watching(mc.player)!=null,100);
        stand();
    }
    private void stand(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,.5,170,189.193,Set.of(),180,21,false);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitTicks(13);
    }
    private void use(){
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(7);
    }
    private void pin(int i,BlockPos expected){
        client.waitFor(mc->{
            var b=guide(mc.player);
            return b!=null && b.story()==i && b.at().equals(expected);
        },73);
        client.waitTicks(2);
    }

    private void welcome(){
        picture("gold_desk");
        use();
        menu();
        tap(KEY_1);
        atPage(0,0);
        picture("ten_windows");
        for(int i=1;i<10;i++){
            tap(KEY_RIGHT);
            atPage(i,0);
            tap(KEY_L);
            atPage(i,1);
            picture("window_"+i);
        }
        tap(KEY_RIGHT);
        atPage(0,0);
        click("The Thirteenth Place");
        atPage(9,0);
        click("Gift");
        atPage(9,2);
        picture("dragon_gift");
        click("How to send");
        atPage(9,3);
        picture("fountain");
        tap(KEY_F);
        tap(KEY_1);
        click("Mark");
        pin(0,BASE.offset(760,2,-4));
        server(()->check(number(letters(user()))==0,"free reply"));
        client.runOnClient(mc->mc.gui.hud.toggle());
        picture("bearing");
        client.runOnClient(mc->mc.gui.hud.toggle());
        server(()->user().setGameMode(GameType.SPECTATOR));
        harbour(false);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,923.5,170,1.5,Set.of(),0,0,false);
        });
        pin(0,BASE.offset(87,1,-576));
        open();
        atPage(0,1);
        picture("mend");
        tap(KEY_BACKSPACE);
        client.waitFor(mc->guide(mc.player)==null,42);
        System.out.println("WINDOWS ten destinations by mouse and keys, signal to blanket carried the mark");
    }

    /** Test-only save fixture. Use the same private attachment objects
     * as reading a late save. No debug commands are exposed to players. */
    @SuppressWarnings("unchecked")
    private void saveBits(Class<?> type,String id,int value){
        try{
            var field=Class.forName(type.getName()+"$Data").getDeclaredField(id);
            field.setAccessible(true);
            user().setAttached((AttachmentType<Integer>)field.get(null),value);
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private void afterFestival(){
        saveBits(Daybreak.class,"BOOK",Daybreak.PAID|Daybreak.OPEN);
        saveBits(FirstLaugh.class,"BOOK",FirstLaugh.GIFT);
        saveBits(PennyPost.class,"BOOK",PennyPost.PAID);
        saveBits(Sounding.class,"BOOK",Sounding.GIFT);
        saveBits(BlueThread.class,"STORY",SevenStreets.KEEPSAKE|SevenStreets.MARRIED);
        saveBits(FirstRain.class,"STORY",RainLog.CAN|RainLog.HOME);
        saveBits(CrossingBook.class,"BOOK",CrossingBook.PRIVATE);
        saveBits(SeventhPane.class,"INK",SeventhPane.HEARTH|SeventhPane.GLASS|0xffff);
        saveBits(RiverNames.class,"CARD",RiverNames.RESCUE|0xf8888);
        saveBits(RunningSilk.class,"PAGES",2048|45|SilkRoad.VOICE);
        saveBits(LanternRegister.class,"LETTERS",1024|255);
    }

    private void release(){
        time(14123);
        server(this::afterFestival);
        client.waitTicks(12);
        open();
        tap(KEY_0);
        atPage(9,1);
        picture("waiting");
        tap(KEY_M);
        pin(9,BASE.offset(DESK));
        server(()->check(focus(letters(user()))==9,"pin order"));
        client.waitFor(mc->mc.player.hasEffect(MobEffects.SPEED),46);
        use();
        client.waitFor(mc->air(mc.player)!=null,65);
        client.runOnClient(mc->{
            var l=air(mc.player);
            check(l.story()==9 && number(letters(mc.player))==9 && !LanternStory.OARS.in(letters(mc.player)),
                "reserved lantern first");
        });
        use();
        server(()->{
            check(number(letters(user()))==9,"double send");
            user().setGameMode(GameType.SPECTATOR);
        });
        view("launch",3.09,3.076,193,0,4.466,186);
        view("rise",3.946,5.425,203,-.52,8.227,186.724);
        view("room",.643,3.364,210,0,12.818,178.776);
        client.waitTicks(68);
        view("wings",7.637,24.936,211,-1.071,28.19,197);
        view("sparks",-6.861,29.723,207,3.222,32.466,198);
        view("valley",2.117,7.257,205,0,16.566,183.642);
        client.waitFor(mc->air(mc.player)==null,425);
        stand();
        use();
        client.waitFor(mc->number(letters(mc.player))==10,69);
        open();
        tap(KEY_0);
        atPage(9,0);
        picture("iona");
        tap(KEY_5);
        picture("vera");
        tap(KEY_F);
        picture("wind");
        tap(KEY_M);
        client.waitFor(mc->quiet(letters(mc.player)),33);
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register wind"));
        client.waitFor(mc->!quiet(letters(mc.player)),33);
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer register glass"));
        client.waitFor(mc->guide(mc.player)!=null && guide(mc.player).story()==7,61);
        client.waitFor(mc->mc.player.hasEffect(MobEffects.SPEED) && mc.player.getEffect(MobEffects.SPEED).getAmplifier()==2,68);
        server(()->user().setGameMode(GameType.SPECTATOR));
        view("wreath",1.735,6.264,210,0,12.782,179);
        view("whale",8.805,9.821,196.81,8.254,9.23,187.41);
        System.out.println("WINDOWS lamp 10, fair wind 3, choice respected, second press refused");
    }

    @Override protected void record(){
        stage(true);
        welcome();
        stage(false);
        release();
        server(this::squareCrew);
        System.out.println("WINDOWS four original workers, one per post after the harbour visit");
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitFor(mc->mc.player!=null && number(letters(mc.player))==10 && focus(letters(mc.player))==7,228);
            var s=reopened.getServer();
            s.runOnServer(server->{
                level=server.overworld();
                var p=user();
                check(air(p)==null && number(letters(p))==10,"no duplicate ascent");
                p.setGameMode(GameType.SURVIVAL);
                p.teleportTo(level,.5,170,197.1,Set.of(),180,-29,false);
                p.setDeltaMovement(Vec3.ZERO);
                p.resetFallDistance();
            });
            client.waitFor(mc->guide(mc.player)!=null && guide(mc.player).story()==7,96);
            client.waitTicks(39);
            picture("return");
            open();
            atPage(7,0);
            picture("nell");
            tap(KEY_BACKSPACE);
            client.waitFor(mc->guide(mc.player)==null,41);
            System.out.println("WINDOWS all ten saved, traced the same road after reload, folded the bird");
        }
    }
}
