package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.NumberNineMap.*;
import static dev.wildercord.folk.RoadTrip.id;

/** Ketti Harrow’s old address. Ketti and the Surveyor only know
 * the parts of the journey that the visitor actually tells them. */
public final class NumberNine {
    private NumberNine(){}
    private static final class Data {
        static final AttachmentType<NumberNineMap> MAP=AttachmentRegistry.create(
            Wildercord.id("number_nine"),b->b.persistent(NumberNineMap.CODEC).copyOnDeath());
        static final AttachmentType<Long> RETRY=AttachmentRegistry.create(Wildercord.id("number_nine_turn"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        NumberNineCompass.init();
    }
    static Component words(String key,Object... args){return RoadCompany.text("nine."+key,args);}
    static boolean visitor(ServerPlayer p){
        return p.level().dimension()==Level.OVERWORLD && RoadCompany.visitor(p)
            && Keepsake.WHORL.earned(Postbag.record(p));
    }
    static @Nullable NumberNineMap survey(ServerPlayer p){
        return visitor(p) && Quilt.read(p).done(Keepsake.WHORL)?p.getAttached(Data.MAP):null;
    }
    static void save(ServerPlayer p,NumberNineMap map){p.setAttached(Data.MAP,map);}
    static void memory(Mob m,ServerPlayer p,LifeHistory.Event kind,String moment){
        String key="nine."+moment;
        Life.remember(m,p,kind,key);
        Life.remember(p,m,kind,key);
        m.getLookControl().setLookAt(p,30,35);
    }
    static void touch(Mob m,ServerPlayer p){
        m.getLookControl().setLookAt(p,32,35);
        McEntities.swing(m,InteractionHand.MAIN_HAND,true);
        p.level().playSound(null,m.blockPosition(),SoundEvents.VILLAGER_WORK_CARTOGRAPHER,SoundSource.NEUTRAL,.39F,1.02F);
    }
    static boolean ready(ServerPlayer p){
        long now=p.level().getGameTime();
        if(!Knock.peaceful(p) || p.getAttachedOrElse(Data.RETRY,0L)>now)return false;
        p.setAttached(Data.RETRY,now+8);
        return true;
    }
    static void guide(ServerPlayer p,NumberNineMap map){
        if(map.step()==Step.READ){
            if(map.requested().isEmpty())p.sendSystemMessage(words("lesson"));
            else if(map.copy().isPresent())p.sendSystemMessage(words("bring_card"));
            else p.sendSystemMessage(words("guide.card",words("sign."+id(map.requested().get()))));
            return;
        }
        String key=map.dries(RoadTale.day(p),p.level().getGameTime())?"dry_now":id(map.step());
        var name=map.surveyor().isEmpty()?"":RoadHand.SURVEYOR.name(map.hut().writer());
        p.sendSystemMessage(words("guide."+key,name));
    }
    static Choice button(String label,int route){return new Choice(words(label),route);}
    static Page append(Page page,Choice link){
        var options=new ArrayList<>(page.menu());
        options.add(link);
        return new Page(page.words(),options,page.remember());
    }
    static void greeting(Mob m,ServerPlayer p,List<Choice> menu){
        if(RoadHand.look(m)!=RoadHand.SURVEYOR || menu.size()>=6 || !visitor(p))return;
        var map=survey(p);
        if(map==null && Postbag.held(p.getMainHandItem())!=Keepsake.WHORL)return;
        if(RoadReplies.freeToTalk(m,p))menu.add(button(map==null?"rose":"at_hut",NumberNineDesk.OPEN));
    }
    static Page desk(Mob m,ServerPlayer p,int route){
        if(!visitor(p) || RoadHand.look(m)!=RoadHand.SURVEYOR || !RoadReplies.freeToTalk(m,p))
            return new Page(words("busy"),0,button("desk_back",0));
        return new NumberNineDesk(m,p).page(route);
    }

    /** Entered only after WardVoice checked the actual appointment,
     * map origin, lawful visitor, sight, distance and waking actor. */
    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page original){
        var patient=actor.ward();
        if(patient==null || patient.story()==null || patient.story().gift()!=Keepsake.WHORL ||
                !visitor(p) || !Quilt.read(p).done(Keepsake.WHORL) ||
                !RoadCompany.near(p,actor) || !Knock.peaceful(p) || !Knock.peaceful(actor))
            return original;
        var map=survey(p);
        if(map!=null && !map.bedside().equals(actor.workplace()))return original;
        if(route==0 || route==2 || route==3){
            String label=map==null?"offer":map.step()==Step.SEALED?"brought":
                map.copy().isPresent()?"postcard":"our_door";
            return append(original,button(label,NumberNineBed.OPEN));
        }
        return route>=NumberNineBed.OPEN?new NumberNineBed(actor,p).page(route):original;
    }
}
