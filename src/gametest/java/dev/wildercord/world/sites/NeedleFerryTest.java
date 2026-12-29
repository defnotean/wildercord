package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.mixin.FishingHookAccessor;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.StreetPerformance;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.StreetPerformance.*;
import static java.lang.Math.*;

/** Continue from a delivered length of string rather than constructing
 * an already friendly actor. The player walks and fishes with key input.
 * An invitation or handoff cannot move an actor for this test. */
public final class NeedleFerryTest extends AStitchedSleeveTest {
    private OathholdCitizen friend(){return (OathholdCitizen)level.getEntity(people[2]);}
    private int phase(){return world.getServer().computeOnServer(s->step(level));}
    private int number(net.minecraft.world.item.Item item){
        int count=0;
        for(int i=0;i<36;i++){
            var held=user().getInventory().getItem(i);
            if(held.is(item))count+=held.getCount();
        }
        return count;
    }
    private void quiet(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(5);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still in menu");
    }
    private void fold(){
        client.getInput().pressKey(InputConstants.KEY_APOSTROPHE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_APOSTROPHE);}
        client.waitTicks(5);
    }
    private void say(String name){
        server(()->{
            var a=friend();
            System.out.println("DYER hello "+name+" "+a.position()+" player "+user().position()+" "+details(level));
            check(a.distanceToSqr(user())<30 && user().hasLineOfSight(a),"talk from pavement "+name);
            a.mobInteract(user(),InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(user(),a),"talk "+name);
        });
        client.waitForScreen(ConversationScreen.class);client.waitTicks(4);picture(name);
        if(phase()>=5 && phase()<=10){
            String message=client.computeOnClient(mc->mc.gui.screen().getNarrationMessage().getString());
            check(!message.contains("backstage"),"wrong subject "+message);
        }
        pick(0);
    }
    private void watch(int ticks,StreetSoundRoll roll){
        for(int i=0;i<ticks;i++){
            if(roll.enabled())exposure(roll);
            else look();
            client.waitTicks(1);
        }
    }
    private void until(int step,int ticks,StreetSoundRoll roll){
        for(int i=0;i<ticks;i++){
            int n=phase();
            if(i%44==0 || n==step)server(()->System.out.println("DYER step "+n+" at "+friend().position()+
                " beside "+user().position()+" "+details(level)));
            if(n==step)return;
            if(n>=11)break;
            watch(1,roll);
        }
        throw new AssertionError("step "+step+" now "+phase());
    }
    private void walk(double x,double z,StreetSoundRoll roll){
        var keys=client.getInput();
        var where=new Vec3(x,170,z);
        try{
            for(int t=0;t<166;t++){
                boolean done=client.computeOnClient(mc->{
                    var d=mc.player.position().subtract(where);
                    if(d.horizontalDistance()<.597)return true;
                    mc.player.setYRot((float)toDegrees(atan2(d.x,-d.z)));
                    mc.player.setXRot(11);
                    return false;
                });
                if(done)return;
                if(t==0)keys.holdKey(o->o.keyUp);
                watch(1,roll);
            }
            server(()->System.out.println("DYER stalled at "+user().position()+" aiming "+where));
            throw new AssertionError("walking "+x+" "+z);
        }finally{keys.releaseKey(o->o.keyUp);}
    }
    private void face(double x,double y,double z){
        client.runOnClient(mc->{
            var d=mc.player.getEyePosition().subtract(x,y,z);
            mc.player.setYRot((float)toDegrees(atan2(d.x,-d.z)));
            mc.player.setXRot((float)toDegrees(atan2(d.y,d.horizontalDistance())));
        });
        client.waitTicks(4);
    }
    private int caught(){return user().getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));}
    private static String belt(net.minecraft.world.entity.player.Player p){
        var belt=p.getInventory();
        String hands=p.getMainHandItem()+" slot "+belt.getSelectedSlot()+" /";
        for(int i=0;i<9;i++)hands+=" "+belt.getItem(i);
        return hands;
    }
    private void ownRod(StreetSoundRoll roll){
        int selected=client.computeOnClient(mc->mc.player.getInventory().getSelectedSlot());
        server(()->check(selected==user().getInventory().getSelectedSlot(),"player hand before the cast "+belt(user())));
        int slot=client.computeOnClient(mc->{
            for(int i=0;i<9;i++)if(mc.player.getInventory().getItem(i).is(Items.FISHING_ROD))return i;
            throw new AssertionError("no rod "+belt(mc.player));
        });
        if(selected!=slot)client.getInput().pressKey(o->o.keyHotbarSlots[slot]);
        client.waitTicks(4);
        String clientHeld=client.computeOnClient(mc->belt(mc.player));
        server(()->check(user().getMainHandItem().is(Items.FISHING_ROD),
            "both hands client "+clientHeld+" server "+belt(user())));
        face(-124.448,169.019,149.283);
        client.getInput().pressKey(o->o.keyUse);
        world.getServer().waitFor(s->user().fishing!=null,44);
        watch(26,roll);
        server(()->System.out.println("DYER rod "+user().position()+" float "+user().fishing.position()));
        face(-125.78,171.22,153.58);
        picture("float");
        long cast=world.getServer().computeOnServer(s->friend().line());
        check(cast!=0,"the dancer has no line");
        say("rod_and_line");picture("while_fishing");
        server(()->check(user().fishing!=null && friend().line()!=0,"talk interrupted the cast "+
            friend().position()+" rod="+(user().fishing!=null)+" line="+friend().line()+" "+details(level)));
        client.waitTicks(13);
        server(()->check(friend().line()==cast && user().fishing!=null,"reset after greeting "+details(level)));
        long offer=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
        fold();
        check(client.computeOnClient(mc->mc.gui.screen()==null),"held reading captured the rod");
        server(()->check(user().fishing!=null && FolkTalk.listening(user(),friend()),"stowing ended cast or visit"));
        picture("held_float");
        int before=world.getServer().computeOnServer(s->caught());
        face(-124.448,169.71,149.283);
        for(int t=0;t<1086;t++){
            int cost=world.getServer().computeOnServer(s->user().fishing==null?-1:
                ((FishingHookAccessor)(Object)user().fishing).wildercord$nibble());
            if(cost>0){
                client.getInput().pressKey(o->o.keyUse);
                watch(25,roll);
                break;
            }
            check(cost>=0,"lost the line");
            watch(1,roll);
        }
        server(()->{
            System.out.println("DYER catch player "+caught()+" before "+before+" friend "+details(level));
            check(user().fishing==null,"no bite");
        });
        world.getServer().waitFor(s->StreetPerformance.quiet(level,user(),true),236);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"a fish chose a reply");
        fold();
        check(offer==client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer()),"reeling changed the question");
        quiet();
        client.getInput().pressKey(o->o.keyHotbarSlots[8]);
        client.waitTicks(5);
    }

    @Override protected void record(){
        super.record();
        view("nearby",-142.328,2.62,160.202,-139.098,2.37,159.388);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            user().getInventory().setItem(7,new ItemStack(Items.BREAD));
            names();
            check(number(Items.FISHING_ROD)==0,"started with rod");
        });
        reveal();
        time(80512);
        try(var roll=new StreetSoundRoll(client)){
            until(2,456,roll);
            watch(86,roll);
            client.waitFor(mc->StreetVoices.remark().contains("empty hand") && StreetVoices.captioning(ids[2])
                && StreetVoices.status(ids[2])==null,72);
            picture("invitation_heard");
            check(client.computeOnClient(mc->mc.gui.screen()==null),"forced offer");
            say("at_dusk");picture("offer");
            pick(0);picture("agreed");pick(0);picture("the_spare");
            server(()->check(number(Items.FISHING_ROD)==1,"one rod"));
            pick(0);pick(2);picture("quiet_choice");
            server(()->check(StreetPerformance.quiet(level,user(),false),"asked for quiet before casting"));
            quiet();
            until(6,201,roll);
            watch(13,roll);
            walk(-135.623,160.144,roll);
            walk(-128.412,159.838,roll);
            walk(-123.881,157.75,roll);
            walk(-123.724,154.759,roll);
            face(-125.52,170.91,153.62);
            until(7,261,roll);
            watch(15,roll);
            ownRod(roll);
            for(int tick=0;tick<903 && world.getServer().computeOnServer(s->fish(level))==0;tick++)watch(1,roll);
            server(()->check(fish(level)>0,"no catch "+details(level)));
            face(-125.58,170.91,153.615);
            say("by_water");
            boolean full=world.getServer().computeOnServer(s->fish(level)>=6);
            pick(full?1:2);
            picture("heel");
            server(()->check(number(Items.BREAD)==0,"offered one loaf"));
            pick(0);pick(0);picture("embers");
            quiet();
            walk(-125.55,156.777,roll);
            face(-127.222,170.693,154.713);
            until(9,317,roll);
            face(-126.56,171.18,155.57);
            watch(87,roll);
            say("off_the_pan");pick(0);picture("share");
            server(()->check(number(Items.COOKED_COD)+number(Items.COOKED_SALMON)==1,"one share "+details(level)));
            pick(0);picture("the_long_way");quiet();
            watch(81,roll);
            walk(-124.85,158.311,roll);
            walk(-128.411,160.233,roll);
            walk(-136.481,160.176,roll);
            walk(-145.812,159.994,roll);
            until(13,466,roll);
            server(()->check(meal(level,user()),"the evening "+details(level)));
        }
        time(98050);
        say("after_supper");picture("remembered");
        check(client.computeOnClient(mc->mc.gui.screen().getNarrationMessage().getString().contains("hush at the pool")),
            "forgot the actual quiet cast and cooking");
        quiet();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var restored=save.open()){
            var server=restored.getServer();
            server.runOnServer(s->level=s.overworld());
            server.waitFor(s->cast(level,12)!=null,537);
            server.runOnServer(s->{
                check(meal(level,user()),"basket on reopening "+details(level));
                check(StreetPerformance.quiet(level,user(),true),"lost quiet memory across restart");
                check(number(Items.FISHING_ROD)==1,"one rod on reopening");
                check(number(Items.COOKED_COD)+number(Items.COOKED_SALMON)==1,"one meal");
                check(friend().getUUID().equals(people[2]),"changed dancer");
                System.out.println("DYER returned "+details(level));
            });
            client.waitTicks(11);picture("after_the_trip");
        }
    }
}
