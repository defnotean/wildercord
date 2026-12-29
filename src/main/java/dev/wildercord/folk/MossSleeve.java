package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadHand.*;
import static dev.wildercord.folk.RoadTrip.id;

/** Cal kept the torn sleeve. It becomes a lining in the traveller's
 * own satchel. Replacing the carrier never duplicates the charge. */
public final class MossSleeve {
    private MossSleeve(){}
    private static final int OPEN=24000,BEGIN=OPEN+1,ABOUT=OPEN+2,SEW=OPEN+3,
        HOW=OPEN+4,REST=OPEN+5,SHARE=OPEN+6,AGAIN=OPEN+7;
    private static final Choice HOME=option("back",0),BACK=option("sleeve",OPEN),TUTOR=option("how",HOW);
    private static final class Data {
        static final AttachmentType<MossPatch> SEAM=AttachmentRegistry.create(
            Wildercord.id("cal_sleeve"),b->b.persistent(MossPatch.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        MossRest.init();
        MossWatch.init();
    }
    static Component text(String key,Object... args){return RoadCompany.text("moss."+key,args);}
    static Choice option(String label,int action){return new Choice(text(label),action);}
    static @Nullable MossPatch read(ServerPlayer p){return p.getAttached(Data.SEAM);}
    static void save(ServerPlayer p,MossPatch s){p.setAttached(Data.SEAM,s);}
    static boolean earned(ServerPlayer p){
        return RoadCompany.visitor(p) && Keepsake.PAW.earned(Postbag.record(p));
    }
    static boolean wearing(ServerPlayer p,MossPatch seam){
        return seam.fitted() && earned(p) && Quilt.read(p).done(Keepsake.PAW) &&
            (p.getOffhandItem().is(Postbag.CASE) || !Postbag.find(p).isEmpty());
    }
    static void memory(Mob m,ServerPlayer p,LifeHistory.Event event,String what){
        Life.remember(m,p,event,"moss."+what);
        Life.remember(p,m,event,"moss."+what);
    }
    private static Page reply(String label,Object... args){return new Page(text(label,args),0,BACK,HOME);}
    private static int slot(ServerPlayer p,ItemStack sample){
        var bag=p.getInventory();
        for(int i=0;i<Math.min(36,bag.getContainerSize());i++){
            var actual=bag.getItem(i);
            if(!actual.isEmpty() && ItemStack.isSameItemSameComponents(sample,actual))return i;
        }
        return -1;
    }
    static int piece(ServerPlayer p,MossPatch seam,RoadHand role){
        var maker=seam.maker(role).orElse(null);
        if(maker==null)return -1;
        var product=RoadCraft.forHand(role).finish(role,maker.name(),maker.visitor());
        return slot(p,product);
    }
    static void made(Mob worker,ServerPlayer p,RoadTrip trip){
        if(trip.activity()!=RoadTrip.Activity.BENCH)return;
        var role=RoadHand.look(worker);
        if(!MossPatch.works(role))return;
        var old=read(p);
        if(old==null || old.lesson().isEmpty() || !earned(p) || !p.getUUID().equals(trip.guest()))return;
        var tag=new MossPatch.Maker(Life.identity(worker),RoadCompany.name(worker,role),p.getGameProfile().name(),false);
        var next=old.sign(tag,role,trip.started());
        if(old==next)return;
        save(p,next);
        p.sendSystemMessage(text(role==SHEPHERD?"marked.wool":"marked.wax",tag.name()));
    }

    private static Page request(OathholdCitizen actor,ServerPlayer guest,int route){
        boolean twig=Quilt.read(guest).turned(Keepsake.PAW);
        if(route==ABOUT)return new Page(text("story"),0,option("ask",BEGIN),HOME);
        if(route!=BEGIN)return new Page(text(twig?"need.twig":"need.claw"),0,
            option("ask",BEGIN),option("coat",ABOUT),HOME);
        var seam=MossPatch.ask(actor.workplace(),twig);
        save(guest,seam);
        memory(actor,guest,CONFIDENCE,twig?"twig":"claw");
        guest.sendSystemMessage(text("bill"));
        return reply("plan");
    }
    private static Page stitch(OathholdCitizen actor,ServerPlayer p,MossPatch seam){
        var next=seam.stitch(actor.workplace());
        if(seam==next)return reply("changed");
        int cloth=piece(p,seam,SHEPHERD),wick=piece(p,seam,BEEKEEPER);
        int tip=slot(p,new ItemStack(Items.SPRUCE_SAPLING));
        if(cloth<0 || wick<0 || tip<0)return reply("missing");
        if(!wearing(p,next))return reply("carrier");
        // No escrow. Only this fitting consumes the signed pieces.
        save(p,next);
        var bag=p.getInventory();
        for(int i:new int[]{cloth,wick,tip})bag.removeItem(i,1);
        p.inventoryMenu.broadcastChanges();
        memory(actor,p,HELP,seam.spruce()?"pine_seam":"paw_seam");
        p.level().playSound(null,actor.blockPosition(),SoundEvents.WOOL_PLACE,SoundSource.NEUTRAL,.57F,.86F);
        p.sendSystemMessage(text("fire"));
        return new Page(text(seam.spruce()?"fitted.twig":"fitted.claw",
            seam.wool().orElseThrow().name(),seam.wax().orElseThrow().name()),0,TUTOR,option("warm",REST),HOME);
    }
    static Component balance(MossPatch seam){
        return text("balance",seam.falls(),(seam.warmth()+19)/20);
    }
    private static Page bed(OathholdCitizen actor,ServerPlayer p,int route){
        var seam=read(p);
        if(seam==null)return request(actor,p,route);
        if(!seam.fitted()){
            if(route==SEW)return stitch(actor,p,seam);
            if(!seam.both()){
                if(seam.wool().isEmpty() && seam.wax().isEmpty())return reply("plan");
                return seam.wool().isEmpty()?reply("need.wool",seam.wax().get().name()):reply("need.wax",seam.wool().get().name());
            }
            return new Page(text("quote"),0,option("pay",SEW),HOME);
        }
        if(route==HOW)return new Page(text("instruction"),0,option("warm",REST),BACK,HOME);
        if(route==REST)return new Page(text("fire"),0,TUTOR,BACK,HOME);
        var story=seam.camp().orElse(null);
        if(story!=null && route==SHARE){
            var next=seam.speak(actor.workplace());
            if(next==seam)return reply("changed");
            save(p,next);
            String name=id(story.kind());
            memory(actor,p,SHARED,"fire."+name);
            return new Page(text("heard."+name,story.name()),0,option("revisit",AGAIN),TUTOR,HOME);
        }
        if(story!=null && seam.told() && route==AGAIN){
            boolean later=RoadTale.day(p)>story.day();
            return reply((later?"later.":"same.")+id(story.kind()),story.name(),
                story.where().getX(),story.where().getZ());
        }
        var menu=new ArrayList<Choice>();
        if(story!=null)menu.add(seam.told()?option("revisit",AGAIN):option(story.shared()?"say_name":"say_solo",SHARE));
        menu.add(TUTOR);
        menu.add(option("warm",REST));
        menu.add(HOME);
        var prompt=text(story==null?"first":seam.told()?"welcome":"ask_fire");
        return new Page(prompt.copy().append("\n").append(balance(seam)),menu,0);
    }
    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page page){
        var resident=actor.ward();
        if(resident==null || resident.story()==null || resident.story().gift()!=Keepsake.PAW ||
            !earned(p) || !Quilt.read(p).done(Keepsake.PAW) || !RoadCompany.near(p,actor) ||
            !Knock.peaceful(p) || !Knock.peaceful(actor))return page;
        var seam=read(p);
        if(seam!=null && !seam.ward().equals(actor.workplace()))return page;
        if(route==0 || route==2 || route==3){
            String label=seam==null?"offer":seam.fitted()?"sleeve":"fitting";
            var menu=new ArrayList<>(page.menu());
            menu.add(option(label,OPEN));
            return new Page(page.words(),menu,page.remember());
        }
        return route>=OPEN?bed(actor,p,route):page;
    }
}
