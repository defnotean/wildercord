package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.SeventhPane.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import dev.wildercord.folk.FolkTalk;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;


import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.OwlBook;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import net.minecraft.client.gui.components.Button;

/** Interactions use the production counters and the visitor's own
 * journal. Seed previously won trophies through the normal reward
 * code. Natural school visits are checked in a separate world. */
public class GlassJourneyTest extends GlassWalkTest {
    protected boolean stay(){return true;}


    protected InteractionResult use(BlockPos pad){
        var face=Direction.WEST;
        var hit=new BlockHitResult(Vec3.atCenterOf(pad),face,pad,false);
        return UseBlockCallback.EVENT.invoker().interact(user(),level,InteractionHand.MAIN_HAND,hit);
    }
    protected void move(BlockPos at){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.of(),0,0,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
    }
    private void find(String name,String tag){
        meet(name,tag,c->c.getName().getString().contains(name));
    }

    private void tap(int key){
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        client.waitTicks(4);
    }
    private void mouse(String text){
        var xy=client.computeOnClient(mc->{
            for(var widget:mc.gui.screen().children())if(widget instanceof Button button &&
                    button.getMessage().getString().equals(text)){
                double scale=mc.getWindow().getGuiScale();
                return new double[]{(button.getX()+10)*scale,(button.getY()+9)*scale};
            }
            return new double[]{-1,-1};
        });
        check(xy[0]>0,"mouse "+text);
        client.getInput().setCursorPos(xy[0],xy[1]);
        client.waitTicks(2);
        client.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        client.waitTicks(8);
    }

    private void forge(){
        view("nell",-109,3.622,12,-113,3.216,16);
        find("Nell Brass","nell");
        pick(0);
        picture("summer");
        leave();
        server(()->{
            check(ink(user())==0,"a lesson is not a free pane");
            move(hammer(home,1).north(2));
            check(use(hammer(home,1))==InteractionResult.SUCCESS && ink(user())==0,"cold glass");
        });
        for(int i=0;i<4;i++){
            int j=i;
            server(()->{
                var at=hammer(home,due(j));
                move(at.north(2));
                check(use(at)==InteractionResult.SUCCESS,"press "+j);
                check(stage(ink(user()))==j+1,"firing "+j);
                user().setGameMode(GameType.SPECTATOR);
            });
            client.waitFor(mc->stage(ink(mc.player))==j+1,93);
            view("glass"+j,-109,3.484,12,-109,2.473,18);
        }
        server(()->check(user().totalExperience==50,"50 for glass"));
    }
    private void atlas(int from,int to){
        server(()->{
            var at=table(home);
            move(at.west(3));
            for(int i=from;i<to;i++){
                var set=GlassRoad.ROUTES.get(i).tokens;
                check(Postbag.grant(user(),stay()?set.getLast():set.getFirst()),"prize "+i);
            }
            long saved=Postbag.record(user());
            var key=to==2?at.east().above().south():to==8?at.north():at;
            check(use(key)==InteractionResult.SUCCESS,"open "+key);
            check(count(ink(user()))==to,"lamps "+to);
            check(Postbag.record(user())==saved && Keepsake.found(saved)==to,"keepsakes");
        });
        client.waitForScreen(OwlBook.class);
        client.waitTicks(5);
        check(client.computeOnClient(mc->((OwlBook)mc.gui.screen()).lit()==(1<<to)-1),"loaded");
        picture("owls_"+to);
    }
    private void read(){
        mouse("Waterfall Shrine");
        check(client.computeOnClient(mc->((OwlBook)mc.gui.screen()).selection()==3),"select with mouse");
        mouse("See keepsakes");
        check(client.computeOnClient(mc->((OwlBook)mc.gui.screen()).showingGifts()),"gifts");
        picture("gifts");
        tap(InputConstants.KEY_K);
        tap(InputConstants.KEY_RIGHT);
        check(client.computeOnClient(mc->((OwlBook)mc.gui.screen()).selection()==4),"move to roots");
        picture("roots");
        tap(InputConstants.KEY_8);
        check(client.computeOnClient(mc->((OwlBook)mc.gui.screen()).selection()==7),"choose choir");
        client.runOnClient(mc->{mc.options.guiScale().set(4);mc.resizeGui();});
        picture("small");
        client.runOnClient(mc->{mc.options.guiScale().set(2);mc.resizeGui();});
        picture("large");
        tap(InputConstants.KEY_BACKSPACE);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"fold");
    }
    private void mend(int amount,boolean again){
        server(()->{
            var at=hammer(home,1);
            move(at.north(2));
            var pick=new ItemStack(Items.DIAMOND_PICKAXE);
            int damage=pick.getMaxDamage()-10;
            pick.setDamageValue(damage);
            user().setItemInHand(InteractionHand.MAIN_HAND,pick);
            int repaired=again?0:pick.getMaxDamage()*amount/10;
            check(use(at)==InteractionResult.SUCCESS && pick.getDamageValue()==damage-repaired,"repair "+repaired);
            check(mended(user()),"repair mark");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void decision(){
        view("visitor",88,4.761,84,86,4.581,81);
        loaded(85,15,80);
        find("Hester Grey","song");
        pick(2);
        picture("recognize");
        pick(0);
        picture("folded");
        leave();
        server(()->check((ink(user())&HESTER)!=0,"letter"));
        view("return",-109,2.724,10,-114,3,15);
        loaded(-106,21,29);
        find("Nell Brass","again");
        pick(2);
        picture("door");
        pick(stay()?0:1);
        picture(stay()?"warm":"travelling");
        leave();
        server(()->{
            check((ink(user())&END)==(stay()?HEARTH:TRAVELLER),"end");
            check(user().totalExperience==850,"lamp XP "+user().totalExperience);
        });
    }
    private void homeward(){
        var start=home.offset(-109,1,9);
        var spot=stay()?hammer(home,1).north(4):table(home).west(3);
        server(()->move(start));
        client.waitTicks(14);
        var host=world.getServer();
        String call="execute as @p run adventurer glass home";
        host.runCommand(call);
        client.waitTicks(6);
        server(()->{
            check(GlassHome.travelling(user()),"depart");
            move(start.east(2));
        });
        client.waitTicks(8);
        server(()->{
            check(!GlassHome.travelling(user()) && !GlassHome.used(user()),"cancel");
            level.setBlockAndUpdate(spot,STONE.defaultBlockState());
        });
        host.runCommand(call);
        client.waitTicks(stay()?92:55);
        server(()->{
            check(!GlassHome.travelling(user()) && !GlassHome.used(user()),"blocked");
            level.setBlockAndUpdate(spot,AIR.defaultBlockState());
        });
        host.runCommand(call);
        host.waitFor(s->GlassHome.used(user()),160);
        server(()->check(user().blockPosition().equals(spot),"home "+user().blockPosition()+" "+spot));
        host.runCommand(call);
        server(()->check(!GlassHome.travelling(user()),"once"));
        client.waitTicks(23);
        picture("home");
    }
    @Override protected void record(){
        prepare();
        forge();
        view("atlas",80,4.821,80,86,4.988,80);
        loaded(85,15,80);
        atlas(0,0);
        read();
        atlas(0,2);
        leave();
        mend(1,false);
        mend(1,true);
        atlas(2,6);
        leave();
        view("six",65,5.875,80,85,13,80);
        atlas(6,8);
        read();
        world.getServer().runCommand("execute as @p run adventurer glass atlas");
        client.waitForScreen(OwlBook.class);
        tap(InputConstants.KEY_2);
        picture("pass");
        leave();
        time(14355);
        view("all",66,5.211,80,85,12,80);
        view("pin",81,4.714,80,84,5.28,80);
        decision();
        world.getServer().runCommand("time add 24000");
        client.waitTicks(12);
        mend(5,false);
        homeward();
        System.out.println("PANE "+(stay()?"hearth":"boots")+" 8 lights 850 XP 2 repairs, cancel, block, home");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,182);
            again.getServer().runOnServer(server->{
                level=server.overworld();
                check((ink(user())&END)==(stay()?HEARTH:TRAVELLER),"save");
                check(count(ink(user()))==8 && town(user()).equals(home),"binding");
                check(GlassHome.used(user()) && mended(user()) && !GlassHome.travelling(user()),"spent");
                check(Keepsake.found(Postbag.record(user()))==8,"all gifts");
            });
            System.out.println("PANE the name, all eight prizes and both day marks survived reload");
        }
    }
}
