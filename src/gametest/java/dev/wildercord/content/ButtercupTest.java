package dev.wildercord.content;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.world.sites.StreetSoundRoll;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.wilds.SacredPigVillagePiece;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.content.Buttercup.*;
import static dev.wildercord.content.SacredPigQuest.*;
import static dev.wildercord.content.WildercordItems.SACRED_PIG_LEFT_NIPPLE;

/** Real use and reply packets in a disposable village. The second
 * contributor is a Fabric test player. A separate pen tests the vow. */
public final class ButtercupTest extends BuildingGallery {
    private Villager sister;
    private Pig pig;
    private UUID first,second;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private static final class Helper extends net.fabricmc.fabric.api.entity.FakePlayer {
        Helper(net.minecraft.server.level.ServerLevel level){
            super(level,new com.mojang.authlib.GameProfile(new UUID(884,712),"Juniper"));
        }
    }

    private void find(){
        var box=new AABB(BlockPos.containing(pos(9,1,17))).inflate(6);
        var herd=level.getEntitiesOfClass(Pig.class,box,e->e.entityTags().contains(PIG_TAG));
        var nurses=level.getEntitiesOfClass(Villager.class,box,e->e.entityTags().contains(PRIEST_TAG));
        check(herd.size()==1 && nurses.size()==1,"one of each");
        sister=nurses.getFirst();
        pig=herd.getFirst();
        check(patient(sister)==pig && pig.isNoAi(),"bedside");
        check(sister.blockPosition().equals(BlockPos.containing(pos(11,1,17))),"nurse on the path");
        check(pig.blockPosition().equals(BlockPos.containing(pos(7,1,17))),"patient in the pen");
        first=sister.getUUID();
        second=pig.getUUID();
        still();
    }

    private void still(){
        sister.setNoAi(true);
        sister.setYBodyRot(0);
        sister.setYRot(0);
        sister.setYHeadRot(0);
        pig.setYRot(180);
        pig.setYHeadRot(180);
        pig.setYBodyRot(180);
    }

    private void approach(){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(level,sister.getX(),sister.getY(),sister.getZ()+2.17,Set.<Relative>of(),180,11,false);
    }

    private void talk(){
        server(this::approach);
        client.waitTicks(13);
        client.getInput().pressKey(o->o.keyUse);
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(5);
    }

    private int frame;
    private void heard(String thought){
        String key="pella/"+thought;
        int id=world.getServer().computeOnServer(s->sister.getId());
        var now=client.computeOnClient(mc->StreetVoices.status(id));
        for(int i=0;i<14 && (now==null || !now.key().equals(key));i++){
            client.waitTicks(1);
            now=client.computeOnClient(mc->StreetVoices.status(id));
        }
        check(now!=null && key.equals(now.key()),"expected "+key+" got "+now);
        System.out.println("ORCHARD "+now);
    }
    private void replyOnFilm(StreetSoundRoll roll,int choice,String page,String thought){
        if(!roll.enabled()){
            pick(choice);
            picture(page);
            heard(thought);
            return;
        }
        int id=world.getServer().computeOnServer(s->sister.getId());
        String key="pella/"+thought;
        int duration=Speech.get(key).duration(),last=-1;
        int quiet=0,frames=0;
        boolean audible=false,snapped=false;
        int code=InputConstants.KEY_1+choice;
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        // Record from the actual key press. The first phoneme often arrives
        // before the old pick-and-screenshot helper returned.
        boolean held=true;
        try{
            client.getInput().pressKey(code);
            for(int i=0;i<duration/20+40;i++){
                var current=client.computeOnClient(mc->StreetVoices.status(id));
                if(current!=null && current.key().equals(key)){
                    check(current.ms()>=last && quiet==0,"voice and speaker clock");
                    if(last==-1)System.out.println("ORCHARD "+current);
                    last=current.ms();
                    audible|=current.playing();
                    frames++;
                }else if(frames>0){
                    check(current==null,"unexpected speaker transition");
                    if(++quiet==3)break;
                }else check(i<28,"no reply to "+key+" got "+current);
                String tag=String.format(java.util.Locale.ROOT,"pen_%04d",frame++);
                client.runOnClient(mc->{
                    var turn=StreetVoices.status(id);
                    roll.render(mc,tag,turn==null?"rest":turn.key()+"/"+turn.ms());
                });
                if(!snapped && last>=450){
                    check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"reply "+choice);
                    client.takeScreenshot(TestScreenshotOptions.of("vigil_"+page).disableCounterPrefix());
                    snapped=true;
                }
                roll.throttle();
                client.waitTicks(1);
                if(held && i==1){
                    client.getInput().releaseKey(code);
                    held=false;
                }
            }
        }finally{if(held)client.getInput().releaseKey(code);}
        System.out.println("ORCHARD take "+key+" audible="+audible+" frames="+frames+" through="+last+" duration="+duration);
        check(snapped && audible && frames>8 && last>duration-650 && quiet>0,"natural end of "+key);
        check(client.computeOnClient(mc->StreetVoices.status(id)==null),"listener at rest");
    }

    private void kneel(){
        server(this::approach);
        client.waitTicks(10);
        client.getInput().holdKey(o->o.keyShift);
        try{
            client.waitTicks(5);
            client.getInput().pressKey(o->o.keyUse);
            client.waitTicks(6);
        }finally{client.getInput().releaseKey(o->o.keyShift);}
        client.waitTicks(5);
    }

    private void visit(String name){
        server(()->user().setGameMode(GameType.SPECTATOR));
        view(name,8.45,2.14,14.41,7,1.61,17);
    }

    @Override protected void record(){
        mount("vigil",new SacredPigVillagePiece(0,0,Direction.SOUTH),0);
        server(this::find);
        client.runOnClient(mc->{mc.options.guiScale().set(3);mc.resizeGui();});
        visit("cold");
        view("ear",5.1,1.88,15.17,7,1.61,17);
        view("pella",12.38,2.14,19.39,11,2,17);
        view("sleeping",5.27,1.496,15.193,7,1.412,16.924);
        view("curled",8.39,1.491,15.207,7,1.408,16.928);
        view("paws",7.31,1.352,15.339,7,1.288,16.769);
        view("forefeet",6.16,1.428,15.078,7,1.391,16.912);
        view("at_rest",5.282,1.536,15.158,7.141,1.378,17.028);
        view("keeper",11.57,2.183,19.56,11,2.017,17);
        view("profile",13.323,2.066,17.945,11,2.017,17);
        server(()->{
            sister.setYBodyRot(-36);
            sister.setYRot(-36);
            sister.setYHeadRot(-29);
        });
        client.waitTicks(11);
        view("bonnet",11.263,1.921,19.377,11,2.026,17);
        view("stitch",11.072,2.294,19.775,11,2.091,17);
        view("fold",11.048,2.246,19.628,11,2.091,17);
        view("apron",12.007,2.047,19.293,11,2.028,17);
        view("braid",10.86,2.119,19.484,11,2.035,17);
        view("seams",11.342,2.169,18.678,11,2.184,17);
        server(this::still);
        client.waitTicks(9);
        view("spectacles",11.365,2.576,18.183,11,2.575,17);
        view("needlework",11.235,1.817,18.48,11,1.846,17);
        view("arrival",11.401,2.584,21.768,11,2.132,17);
        view("hands",11.231,2.134,19.442,11,2.060,17);
        for(int i=1;i<=12;i++){
            client.waitTicks(10);
            client.takeScreenshot(TestScreenshotOptions.of("keeper_"+i).disableCounterPrefix());
        }
        server(()->{
            var p=user();
            p.getInventory().clearContent();
            p.getInventory().setItem(2,new ItemStack(Items.DIAMOND,5));
            p.getInventory().setItem(3,new ItemStack(Items.CARROT,2));
            p.getInventory().setItem(4,new ItemStack(Items.GOLDEN_CARROT));
        });
        talk();
        heard("cold");
        picture("first");
        pick(3);
        heard("meal");
        picture("recipe");
        pick(1);
        heard("cold");
        pick(0);
        server(()->{
            check(stage(sister,pig)==COLD && user().getInventory().countItem(Items.CARROT)==2,"short offer");
        });
        pick(0);
        var grunts=new java.util.concurrent.atomic.AtomicInteger();
        net.minecraft.client.sounds.SoundEventListener ear=(clip,set,volume)->{
            if(clip.getIdentifier().toString().equals("minecraft:entity.villager.ambient"))grunts.incrementAndGet();
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            // Trigger the vanilla ambient roll on purpose. She must still be
            // able to speak naturally to this visitor, without a second voice.
            server(()->{check(!sister.isSilent(),"muted keeper");sister.playAmbientSound();});
            replyOnFilm(film,1,"river","brother");
            replyOnFilm(film,0,"brother","door");
            check(grunts.get()==0,"a villager grunt interrupted the bedside story");
        }finally{client.runOnClient(mc->mc.getSoundManager().removeListener(ear));}
        pick(0);
        server(()->{
            check(FolkTalk.book(user()).find("pen."+first)==2,"story");
            user().getInventory().setItem(6,new ItemStack(Items.CARROT));
        });
        pick(0);
        picture("ear");
        heard("stir");
        server(()->{
            check(stage(sister,pig)==AWAKE && user().getInventory().countItem(Items.CARROT)==0,"split stacks");
            check(!tend(user(),sister,COLD.offer()),"stale reply");
            check(user().getInventory().countItem(Items.DIAMOND)==5,"unrelated items");
        });
        closePage();
        visit("awake");
        view("waking",5.415,1.638,15.375,7,1.608,17);
        server(()->{
            var help=new Helper(level);
            help.snapTo(sister.getX()+1,sister.getY(),sister.getZ(),90,0);
            help.setGameMode(GameType.SURVIVAL);
            help.getInventory().setItem(1,new ItemStack(Items.HONEY_BOTTLE));
            check(tend(help,sister,AWAKE.offer()),"second visitor");
            check(help.getInventory().countItem(Items.GLASS_BOTTLE)==1,"return bottle");
            check(!claim(help,sister),"no early payout");
        });
        visit("standing");
        view("blanket",5.29,1.673,15.331,7,1.665,17);
        client.waitTicks(22); // The nine happy-villager particles have dispersed.
        view("watching",8.449,1.713,15.014,7,1.521,16.841);
        view("flower",8.712,1.569,15.381,7,1.52,16.969);
        view("listening",8.518,1.661,15.248,7.123,1.577,16.9);
        view("thistle",8.868,1.492,15.733,7.156,1.532,16.944);
        view("eyes",7.581,1.671,15.242,7,1.541,16.791);
        server(this::approach);
        client.waitTicks(10);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            world=next;
            client.waitTicks(45);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                sister=(Villager)level.getEntity(first);
                pig=(Pig)level.getEntity(second);
                check(sister!=null && pig!=null && patient(sister)==pig,"saved household");
                check(stage(sister,pig)==STANDING && look(pig)==STANDING.ordinal(),"saved stage");
                check(FolkTalk.book(user()).find("pen."+first)==2,"remember story");
                still();
            });
            talk();
            picture("gold");
            pick(0);
            picture("bell");
            server(()->{
                var p=user();
                check(stage(sister,pig)==WELL && !pig.isNoAi(),"wakes");
                check(p.getInventory().countItem(Items.GOLDEN_CARROT)==0,"spent last dose");
                check(p.getInventory().countItem(SACRED_PIG_LEFT_NIPPLE)==1 && !claim(p,sister),"reward once");
                check(p.getInventory().countItem(Items.DIAMOND)==5,"safe path");
                var helper=new Helper(level);
                check(claim(helper,sister) && !claim(helper,sister),"other visitor once");
                check(helper.getInventory().countItem(SACRED_PIG_LEFT_NIPPLE)==1,"helper's share");
            });
            pick(0);
            picture("after");
            closePage();
            server(this::bell);
            rite();
            System.out.println("BUTTERCUP real conversation, two contributors, relog, safe care, bell and isolated vow");
        }
    }

    private void bell(){
        var p=user();
        var hand=InteractionHand.MAIN_HAND;
        p.getInventory().clearContent();
        p.setItemInHand(hand,new ItemStack(SACRED_PIG_LEFT_NIPPLE));
        p.setHealth(p.getMaxHealth());
        pig.setHealth(2);
        SACRED_PIG_LEFT_NIPPLE.use(level,p,hand);
        check(!p.getCooldowns().isOnCooldown(p.getMainHandItem()),"skip full health");
        p.setHealth(10);
        SACRED_PIG_LEFT_NIPPLE.use(level,p,hand);
        check(p.getHealth()==16 && pig.getHealth()==2,"heal without affecting unrelated mob");
        SACRED_PIG_LEFT_NIPPLE.use(level,p,hand);
        check(p.getHealth()==16 && p.getCooldowns().isOnCooldown(p.getMainHandItem()),"cooldown");
        pig.setHealth(pig.getMaxHealth());
    }

    private void rite(){
        server(()->{
            var at=BlockPos.containing(pos(5,1,11));
            var home=at.east(2);
            placePair(at,home);
            var p=user();
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.SHIELD));
            p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.LEATHER_HELMET));
        });
        talk();
        pick(2);
        picture("price");
        heard("vow");
        pick(0);
        heard("safe");
        closePage();
        server(()->check(!Utterance.speaking(sister),"closing the page also stops the private performance"));
        kneel();
        server(()->check(stage(sister,pig)==COLD && user().getMainHandItem().is(Items.STICK),"warning alone never spends"));
        closePage();
        talk();
        pick(2);
        pick(1);
        picture("decision");
        closePage();
        talk();
        closePage();
        kneel();
        server(()->check(stage(sister,pig)==COLD,"ordinary interaction broke vow"));
        closePage();
        talk();
        pick(2);
        pick(1);
        closePage();
        kneel();
        server(()->{
            var p=user();
            check(stage(sister,pig)==WELL && !pig.isNoAi(),"second pen vow");
            check(p.getInventory().countItem(Items.STICK)==0 && p.getOffhandItem().isEmpty()
                && p.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),"only the deliberate vow spends");
            check(p.getInventory().countItem(SACRED_PIG_LEFT_NIPPLE)==1 && !claim(p,sister),"rite payout");
        });
    }

    private void placePair(BlockPos bed,BlockPos home){
        SacredPigQuest.place(level,new BoundingBox(bed),bed,home,home,home,home);
        SacredPigQuest.place(level,new BoundingBox(home),bed,home,home,home,home);
        sister=level.getEntitiesOfClass(Villager.class,new AABB(home)).getFirst();
        pig=level.getEntitiesOfClass(Pig.class,new AABB(bed)).getFirst();
        still();
        check(patient(sister)==pig && !pig.getUUID().equals(second),"separate pair");
    }

    private void closePage(){key(InputConstants.KEY_ESCAPE);}

    private void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"reply "+index);
    }

    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }

    private void picture(String name){
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("vigil_"+name).disableCounterPrefix());
    }

}
