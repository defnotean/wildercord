package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.monster.Giants;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.monster.WildMonster;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.PaxLedger.*;

/** An old boot by the shop has room for one new family at a time.
 * The journal's BOOT, its cooldown and Pax's quilt stay independent. */
public final class PaxSteps {
    private PaxSteps(){}
    private static final int OPEN=26000,GUIDE=OPEN+1,DEFER=OPEN+2,REPORT=OPEN+3,
        RECALL=OPEN+4,REPAIR=OPEN+5,OFFER=OPEN+16,BEGIN=OPEN+24,SEW=OPEN+32;
    private static final Choice HOME=option("bed",0),BACK=option("house",OPEN),
        HOW=option("how",GUIDE),MEND=option("mend",REPAIR);
    private static final class Data {
        static final AttachmentType<PaxLedger> BOOK=AttachmentRegistry.create(
            Wildercord.id("pax_rooms"),b->b.persistent(PaxLedger.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        PaxNest.init();
    }
    static Component line(String key,Object... args){return RoadCompany.text("pax."+key,args);}
    static Choice option(String key,int action){return new Choice(line(key),action);}
    static PaxLedger read(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,PaxLedger.EMPTY);}
    static void save(ServerPlayer p,PaxLedger state){p.setAttached(Data.BOOK,state);}
    static boolean earned(ServerPlayer p){return RoadCompany.visitor(p) && Keepsake.BOOT.earned(Postbag.record(p));}
    static void remember(Mob actor,ServerPlayer visitor,LifeHistory.Event event,String word){
        Life.remember(actor,visitor,event,"pax."+word);
        Life.remember(visitor,actor,event,"pax."+word);
    }

    /** Called inside Returns' contributor check, even if the old
     * shared keepsake was earned on an earlier expedition. */
    public static void witness(ServerPlayer p,Mob mob,boolean first){
        if(!(mob instanceof WildMonster wild) || !Giants.is(mob) || mob.isNoAi() || mob.isAlive()
                || p.level()!=mob.level() || !earned(p))return;
        Kind kind;
        if(mob.getType()==MonsterContent.GLOOMSTALKER && wild.variant()==
                dev.wildercord.monster.MonsterVariantRules.Variant.FROST)kind=Kind.FROST;
        else if(mob.getType()==MonsterContent.BRAMBLEWALKER)kind=switch(wild.variant()){
            case NONE -> Kind.ROOT;
            case ASH -> Kind.CINDER;
            default -> null;
        };
        else return;
        if(kind==null)return;
        // A returning player may meet another giant before visiting Pax.
        // Preserve their unknown print alongside the new named one.
        var old=first?read(p):read(p).legacy();
        var next=old.witness(kind,mob.blockPosition(),RoadCompany.dimension(p.level()),RoadTale.day(p));
        if(old==next)return;
        save(p,next);
        p.sendSystemMessage(line("track."+kind.id()));
    }

    static Item need(Kind kind){
        return switch(kind){
            case ROOT -> Items.OAK_BUTTON;
            case FROST -> Items.WOOL.white();
            case CINDER -> Items.BRICK;
            case HEEL -> Items.STRING;
        };
    }
    private record Prize(ItemStack book,Component title){}
    private static @Nullable Prize book(ServerPlayer p,Kind kind){
        var key=switch(kind){
            case ROOT -> Enchantments.UNBREAKING;
            case FROST -> Enchantments.FROST_WALKER;
            case CINDER -> Enchantments.FIRE_PROTECTION;
            case HEEL -> Enchantments.FEATHER_FALLING;
        };
        var enchant=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key).orElse(null);
        if(enchant==null)return null;
        var stack=new ItemStack(Items.ENCHANTED_BOOK);
        int rank=Math.min(enchant.value().getMaxLevel(),switch(kind){
            case ROOT -> 3;
            case FROST -> 2;
            case CINDER,HEEL -> 4;
        });
        if(rank<1)return null;
        var stored=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(enchant,rank);
        stack.set(DataComponents.STORED_ENCHANTMENTS,stored.toImmutable());
        return new Prize(stack,Enchantment.getFullname(enchant,rank));
    }
    private static Page answer(String key,Object... args){return new Page(line(key,args),0,BACK,HOME);}
    private static Page exchange(OathholdCitizen actor,ServerPlayer p,PaxLedger ledger,Kind kind){
        var next=ledger.house(kind,actor.workplace());
        if(next==ledger)return answer("changed");
        var prize=book(p,kind);
        if(prize==null)return answer("blank");
        var bag=p.getInventory();
        int space=-1,cost=-1;
        for(int i=0;i<Math.min(bag.getContainerSize(),36);i++){
            var stack=bag.getItem(i);
            if(stack.isEmpty()){if(space<0)space=i;continue;}
            if(stack.is(need(kind)) && stack.getComponentsPatch().isEmpty() && (cost<0 || stack.getCount()==1))cost=i;
        }
        if(cost<0)return answer("missing",need(kind).getDefaultInstance().getHoverName());
        if(bag.getItem(cost).getCount()==1)space=cost;
        if(space<0)return answer("full");
        // Finalise before inventory events. Leave modified ingredients,
        // every other slot and the visitor's equipment untouched.
        save(p,next);
        bag.removeItem(cost,1);
        bag.setItem(space,prize.book());
        p.inventoryMenu.broadcastChanges();
        remember(actor,p,HELP,"door."+kind.id());
        p.level().playSound(null,actor.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.NEUTRAL,.56F,.84F);
        p.sendSystemMessage(line("home."+kind.id(),next.percent()));
        return new Page(line("settled."+kind.id()),0,HOW,MEND,BACK,HOME);
    }
    private static @Nullable Kind choice(int raw){
        return raw<0 || raw>=Kind.values().length?null:Kind.values()[raw];
    }
    private static Page room(OathholdCitizen actor,ServerPlayer p,int route){
        // Compatibility only. Until the first agreement there is no
        // need to write a record for an older visitor.
        var ledger=read(p).legacy();
        if(route==GUIDE)return new Page(line("food"),0,MEND,BACK,HOME);
        if(route==REPAIR)return new Page(line("boots",ledger.percent()),0,HOW,BACK,HOME);
        if(route==REPORT || route==RECALL){
            var memory=ledger.last().orElse(null);
            if(memory==null)return answer("changed");
            if(route==REPORT){
                var next=ledger.report(actor.workplace());
                if(next==ledger)return answer("changed");
                save(p,next);
                remember(actor,p,SHARED,"seed."+memory.guest().id());
                return new Page(line(memory.repair()>0?"mended":"fed",memory.repair()),0,option("remember",RECALL),BACK,HOME);
            }
            if(!memory.read())return answer("changed");
            return answer("supper."+memory.guest().id(),memory.where().getX(),memory.where().getZ());
        }
        var work=ledger.job().orElse(null);
        if(work!=null){
            if(work.ready()){
                if(route==SEW+work.kind().ordinal())return exchange(actor,p,ledger,work.kind());
                var helper=work.visitor().orElseThrow();
                var prize=book(p,work.kind());
                if(prize==null)return answer("blank");
                return new Page(line((helper.quiet()?"quiet.":"noisy.")+work.kind().id(),helper.name()),0,
                    new Choice(line("fit."+work.kind().id(),prize.title()),SEW+work.kind().ordinal()),HOME);
            }
            if(route==DEFER && !RoadCompany.booked(p)){
                save(p,ledger.defer());
                return answer("deferred");
            }
            return new Page(line("go."+work.kind().id()),0,option("pause",DEFER),HOME);
        }
        var choose=choice(route-BEGIN);
        if(choose!=null){
            boolean silver=Quilt.read(p).turned(Keepsake.BOOT);
            var next=ledger.ask(choose,silver,actor.workplace());
            if(next==ledger)return answer("changed");
            save(p,next);
            remember(actor,p,CONFIDENCE,"work."+choose.id());
            p.sendSystemMessage(line("go."+choose.id()));
            return answer(silver?"needle":"red");
        }
        var picked=choice(route-OFFER);
        if(picked!=null){
            var trace=ledger.track(picked).filter(Track::open).orElse(null);
            if(trace==null)return answer("changed");
            var place=trace.place().orElse(actor.workplace());
            return new Page(line("start."+picked.id(),place.getX(),place.getZ()),0,option("yes",BEGIN+picked.ordinal()),BACK,HOME);
        }
        var choices=new ArrayList<Choice>();
        for(var t:ledger.tracks())if(t.open())choices.add(option("door."+t.kind().id(),OFFER+t.kind().ordinal()));
        ledger.last().ifPresent(m->choices.add(m.read()?option("remember",RECALL):option("report",REPORT)));
        if(ledger.mask()!=0)choices.add(HOW);
        choices.add(HOME);
        return new Page(line(ledger.mask()==0?"tenant":"growing"),choices,0);
    }
    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page original){
        var patient=actor.ward();
        if(patient==null || patient.story()==null || patient.story().gift()!=Keepsake.BOOT ||
            !earned(p) || !Quilt.read(p).done(Keepsake.BOOT) || !RoadCompany.near(p,actor) ||
            !Knock.peaceful(p) || !Knock.peaceful(actor) || !read(p).near(actor.workplace()))return original;
        if(route==0 || route==2 || route==3){
            var choices=new ArrayList<>(original.menu());
            choices.add(option("house",OPEN));
            return new Page(original.words(),choices,original.remember());
        }
        return route>=OPEN?room(actor,p,route):original;
    }
}
