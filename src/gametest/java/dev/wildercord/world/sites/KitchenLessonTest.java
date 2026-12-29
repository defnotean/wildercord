package dev.wildercord.world.sites;

import dev.wildercord.cooking.Fold;
import dev.wildercord.cooking.Pleats;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.TouchKitchen.order;

/** Three first batches through the actual counter. The return customer
 * tests a short pack and a named ingredient, then eats a paid batch.
 * The second customer learns the recipes in a different order. */
public class KitchenLessonTest extends EightLadlesTest {
    private int xp;
    protected int style(){return 1;}
    protected Fold first(){return style()==1?Fold.SAIL:Fold.PAWS;}
    private void chat(int id,String tag,int... path){
        var f=Teahouse.get(id);
        meet(f.name(),tag,a->a.atSteamer()==f);
        for(int i=0;i<path.length;i++){
            pick(path[i]);picture(tag+"_"+i);
        }
        leave();
    }
    private void board(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"hand on the board");
            p.teleportTo(level,509.5,171,-30.976,Set.of(),180,24,false);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(9);
        client.waitFor(mc->mc.player.getMainHandItem().isEmpty() && mc.player.onGround() &&
            mc.player.position().distanceToSqr(509.5,171,-30.976)<.025,161);
    }
    private FoldBook here(){return world.getServer().computeOnServer(s->order(user()));}
    private void press(int x,boolean changes){
        var old=here();
        var pos=new BlockPos(x,171,-33);
        client.runOnClient(mc->{
            var p=mc.player;
            var gaze=Vec3.atCenterOf(pos).add(0,.5,0).subtract(p.getEyePosition());
            p.setYRot((float)toDegrees(atan2(-gaze.x,gaze.z)));
            p.setXRot((float)toDegrees(atan2(-gaze.y,gaze.horizontalDistance())));
        });
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult hit && pos.equals(hit.getBlockPos()),91);
        client.waitTicks(5);
        var k=client.getInput();
        try{k.pressKey(o->o.keyUse);client.waitTicks(1);}finally{k.releaseKey(o->o.keyUse);}
        if(changes)client.waitFor(mc->!order(mc.player).equals(old),74);
        client.waitTicks(6);
        var n=here();
        check(n.equals(old)!=changes,"step "+x+" from "+old+" to "+n);
        check(client.computeOnClient(mc->order(mc.player).equals(n)),"counter sync");
    }
    private int count(Fold f){return user().getInventory().countItem(Pleats.ALL.get(f));}
    private void finish(Fold f,String tag,boolean paid){
        int start=world.getServer().computeOnServer(s->count(f));
        for(int i=here().presses();i<f.length();i++){
            int x=508+f.pinch(i);
            press(x,true);
            check(here().presses()==i+1 && here().dish()==f,"pinch "+f+" "+i);
            if(!paid || i==f.length()-1){
                client.runOnClient(mc->{mc.player.setYRot(180);mc.player.setXRot(18);});
                client.waitTicks(5);
                picture(tag+"_fold"+i);
            }
        }
        press(507,false);
        press(511,true);
        var b=here();
        check(b.readyAt()>0,"basket");
        press(507,false);
        picture(tag+"_steam");
        client.waitFor(mc->order(mc.player).done(mc.level.getGameTime()),113);
        picture(tag+"_ready");
        press(507,true);
        press(507,false);
        server(()->{
            check(order(user()).dish()==null && count(f)==start+(paid?3:2),"one order "+f+" count "+count(f));
            System.out.println("EIGHT LADLES "+f+" paid "+paid+" pack "+count(f));
        });
    }
    private void lesson(Fold f,int points){
        String label=f.key;
        chat(f.teacher,label+"_story",2,0);
        board();
        check(here().dish()==f && !here().needsFood(),"lesson "+f);
        picture(label+"_begin");
        press(here().next()==510?509:510,false);
        finish(f,label,false);
        chat(f.guest,label+"_share",2,1);
        server(()->check(count(f)==2 && !order(user()).sent(f),"kept both"));
        chat(f.guest,label+"_taste",2,0);
        chat(f.guest,label+"_memory",2);
        chat(f.teacher,label+"_answer",2);
        server(()->{
            check(count(f)==1 && order(user()).sent(f),"one taste");
            check(user().totalExperience-xp==points,"first award "+(user().totalExperience-xp));
        });
    }
    private void pay(){
        chat(2,"second_order",2,0);
        board();
        check(here().needsFood() && here().dish()==Fold.SAIL,"paid batch");
        server(()->{
            var bag=user().getInventory();
            bag.setItem(11,new ItemStack(Items.WHEAT,2));
            var named=new ItemStack(Items.COD);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("Off to the fair"));
            bag.setItem(12,named);
        });
        press(508,false);
        server(()->{
            var bag=user().getInventory();
            check(bag.getItem(11).getCount()==2,"short pack");
            bag.setItem(14,new ItemStack(Items.COD,2));
        });
        press(508,true);
        press(508,false);
        finish(Fold.SAIL,"signature",true);
        server(()->{
            var bag=user().getInventory();
            check(bag.getItem(11).getCount()==1 && bag.getItem(12).is(Items.COD) &&
                bag.getItem(14).getCount()==1 && count(Fold.SAIL)==4,"one of each plain item only");
            check(user().totalExperience-xp==370,"no repeat reward");
        });
    }
    private void taste(Fold f){
        int was=world.getServer().computeOnServer(s->count(f));
        int slot=world.getServer().computeOnServer(s->{
            var bag=user().getInventory();
            for(int i=0;i<9;i++)if(bag.getItem(i).is(Pleats.ALL.get(f))){
                bag.setSelectedSlot(i);return i;
            }
            throw new AssertionError("missing "+f);
        });
        client.runOnClient(mc->{
            mc.player.getInventory().setSelectedSlot(slot);
            mc.player.setYRot(-90);mc.player.setXRot(-6);
        });
        client.waitFor(mc->mc.player.getMainHandItem().is(Pleats.ALL.get(f)),93);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        try{
            client.waitTicks(13);
            check(client.computeOnClient(mc->!mc.gui.hud.isHidden() && mc.player.getMainHandItem().is(Pleats.ALL.get(f))),
                "show the held dish "+f);
            picture(f.key+"_hand");
        }finally{
            if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        }
        var k=client.getInput();
        try{
            k.holdKey(o->o.keyUse);
            client.waitFor(mc->mc.player.hasEffect(switch(f){
                case SAIL->MobEffects.DOLPHINS_GRACE;
                case CROWN->MobEffects.FIRE_RESISTANCE;
                case PAWS->MobEffects.SLOW_FALLING;
            }),113);
        }finally{k.releaseKey(o->o.keyUse);}
        client.waitTicks(6);
        server(()->check(count(f)==was-1,"ate one "+f+" "+count(f)));
    }
    @Override protected void record(){
        ready();time(12988);
        // Return from the survey camera to the kitchen before looking
        // for people in the neighbourhood of the visitor.
        view("apron",508.622,3.704,-30.267,509.258,3.414,-33.168);
        server(()->xp=user().totalExperience);
        chat(1,"instructions",2);
        lesson(first(),85);
        lesson(Fold.CROWN,170);
        lesson(first()==Fold.SAIL?Fold.PAWS:Fold.SAIL,255);
        chat(1,"name",2,style()-1);
        chat(1,"again",2,3);
        server(()->check(order(user()).mark()==style() && user().totalExperience-xp==370,"signature"));
        pay();
        for(var f:Fold.ALL)taste(f);
        server(()->System.out.println("EIGHT LADLES all three foods tasted in survival, 370 XP, style "+style()));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && order(mc.player).mark()==style(),473);
            var host=again.getServer();
            host.runOnServer(s->{
                level=s.overworld();
                var b=order(user());
                check(b.served()==7 && b.portions()==3 && b.choice()==0,"kitchen after reopen "+b);
                check(count(Fold.SAIL)==3 && count(Fold.CROWN)==0 && count(Fold.PAWS)==0,"remaining food");
                check(user().totalExperience-xp==370,"saved xp");
                System.out.println("EIGHT LADLES saved all meals, signature and remaining food");
            });
        }
    }
}
