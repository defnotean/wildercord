package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.PostMap;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static dev.wildercord.world.sites.oathhold.LetterRun.*;

public final class PostalRouteTest extends FairWalk {
    private static final BlockPos HERE=new BlockPos(0,169,0);
    private void scale(int n){
        client.runOnClient(mc->{mc.options.guiScale().set(n);mc.resizeGui();});
        client.waitTicks(6);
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


    private void walkTo(FairDay f){
        server(()->{
            var pos=door(HERE,f);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),179,6,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        });
        client.waitTicks(23);
    }
    private void desk(FairDay f){
        walkTo(f);
        server(()->{
            var at=lamp(HERE,f);
            var hit=new BlockHitResult(Vec3.atCenterOf(at),Direction.SOUTH,at,false);
            var result=UseBlockCallback.EVENT.invoker().interact(user(),level,InteractionHand.MAIN_HAND,hit);
            check(result==InteractionResult.SUCCESS,"lamp "+f+" "+result);
        });
        client.waitForScreen(PostMap.class);
        client.waitTicks(4);
        selected(f,false);
    }
    private void selected(FairDay f,boolean can){
        check(client.computeOnClient(mc->mc.gui.screen() instanceof PostMap map &&
            map.selection()==f.ordinal() && map.payable()==can),"expected stamp "+f+" "+can);
    }

    @Override protected void record(){
        square(WHEEL);
        shot("vane",-6,7.269,18,-7,7.04,14.8);
        shot("desk",-6,3.87,18.791,-7.2,3.442,15);
        server(()->{
            user().getInventory().clearContent();
            user().getInventory().setSelectedSlot(8);
        });
        walkTo(WHEEL);
        server(()->check(stamps(user(),HERE)==1,"walking earns the first stamp"));
        desk(WHEEL);
        key(InputConstants.KEY_RIGHT);
        selected(KILNS,false);
        int gui=client.computeOnClient(mc->mc.options.guiScale().get());
        try{
            scale(3);
            picture("first");
            scale(2);
            picture("pin");
            for(var f:FairDay.values()){
                button(f.name);
                selected(f,false);
            }
            button(KILNS.name);
            key(InputConstants.KEY_M);
        }finally{scale(gui);}
        server(()->{
            check(pin(user())==KILNS.ordinal() && !flying(user()),"mark without passage");
            user().setGameMode(GameType.SPECTATOR);
        });
        square(KILNS);
        desk(KILNS);
        button(WHEEL.name);
        selected(WHEEL,false);
        key(InputConstants.KEY_RETURN);
        selected(WHEEL,false);
        key(InputConstants.KEY_ESCAPE);
        server(()->{
            check(stamps(user(),HERE)==3 && pin(user())<0,"reached pinned lamp");
            check(stamps(user(),HERE.offset(7000,0,0))==0,"stamps stay in this city");
            user().getInventory().setItem(3,new ItemStack(Items.PAPER,3));
        });
        desk(KILNS);
        key(InputConstants.KEY_LEFT);
        selected(WHEEL,true);
        picture("paper");
        key(InputConstants.KEY_RETURN);
        server(()->{
            check(flying(user()),"departure");
            var p=user();
            p.teleportTo(level,p.getX(),p.getY(),p.getZ()+1.3,Set.of(),180,0,false);
        });
        client.waitTicks(8);
        server(()->check(!flying(user()) && user().getInventory().getItem(3).getCount()==3,"cancel without charge"));
        desk(KILNS);
        button(WHEEL.name);
        button("Travel");
        client.waitTicks(63);
        server(()->{
            var p=user();
            check(p.position().distanceTo(Vec3.atBottomCenterOf(door(HERE,WHEEL)))<.33,"landed at the wheel "+p.position());
            check(!flying(p) && p.getInventory().getItem(3).getCount()==2,"one sheet");
        });
        desk(WHEEL);
        button(KILNS.name);
        selected(KILNS,true);
        picture("return");
        key(InputConstants.KEY_ESCAPE);
        System.out.println("POSTMAP walk, mark, click every stamp, cancel, pay and cross the city");
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null,95);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                check(stamps(user(),HERE)==3 && !flying(user()) && pin(user())<0,"postmarks after a save");
            });
        }
    }
}
