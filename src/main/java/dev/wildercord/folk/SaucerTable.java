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
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import static dev.wildercord.folk.SaucerBook.*;

/** Owning a cat is optional. A nearby guardian who actually yielded
 * and a willing witness at a Sakura settlement are different guests.
 * Mail never grants another player's receipt or the neighbour's patch. */
public final class SaucerTable {
    private SaucerTable(){}
    private static final class Data {
        static final AttachmentType<SaucerBook> BOOK=AttachmentRegistry.create(
            Wildercord.id("second_setting"),b->b.persistent(SaucerBook.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        SaucerTray.init();
    }
    static SaucerBook read(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,SaucerBook.EMPTY);}
    static void save(ServerPlayer p,Seat slot,Visit note){p.setAttached(Data.BOOK,read(p).change(slot,note));}
    static long now(ServerPlayer p){return p.level().getGameTime();}
    static long day(ServerPlayer p){return RoadTale.day(p);}
    static boolean earned(ServerPlayer p,Seat seat){
        if(!RoadCompany.visitor(p) || p.level().dimension()!=Level.OVERWORLD)return false;
        long proof=Postbag.record(p);
        return switch(seat){
            case YUKI->Keepsake.PORCELAIN.earned(proof) && Quilt.read(p).done(Keepsake.PORCELAIN);
            case ODIE->Keepsake.MITT.earned(proof) && Quilt.read(p).done(Keepsake.MITT);
            case FREYA->Keepsake.FAN.earned(proof) && Quilt.read(p).done(Keepsake.FAN);
            case KURO->Keepsake.CRESCENT.earned(proof) && Quilt.read(p).done(Keepsake.CRESCENT);
        };
    }
    static Component words(String key,Object...args){return RoadCompany.text("saucer."+key,args);}
    static Choice option(String key,int next,Object...args){return new Choice(words(key,args),next);}
    static String key(Seat seat,String tail){return seat.id()+"."+tail;}
    static Component lesson(Seat seat,Visit v){
        return words(key(seat,v.second()?"second":"first"),SaucerPantry.name(seat,v.second()));
    }
    static void recall(Mob m,ServerPlayer p,LifeHistory.Event what,String subject){
        Life.remember(m,p,what,"saucer."+subject);
        Life.remember(p,m,what,"saucer."+subject);
        m.getLookControl().setLookAt(p,25,24);
    }
    static BlockPos city(OathholdCitizen host){
        var seat=host.ward().post();
        var at=host.workplace();
        return new BlockPos(at.getX()-seat.lx(),0,at.getZ()-seat.lz());
    }

    public static Page bedside(OathholdCitizen m,ServerPlayer p,int route,Page original){
        if(m.ward()==null || m.ward().story()==null || !RoadCompany.near(p,m)
                || !Knock.peaceful(m) || !Knock.peaceful(p))return original;
        var here=Seat.forGift(m.ward().story().gift());
        if(here==null)return original;
        var room=new SaucerRoom(m,p,here);
        var before=read(p);
        var mine=before.at(here);
        var other=before.at(here.from());
        boolean invite=earned(p,here) && (mine==null || mine.origin().equals(city(m)) && mine.host().equals(Life.identity(m)));
        boolean message=other!=null && earned(p,here.from()) && other.origin().equals(city(m))
                && (other.step()==Step.CARRY || other.answer().filter(Life.identity(m)::equals).isPresent());
        if(route==0 || route==2 || route==3){
            var choices=new ArrayList<>(original.menu());
            if(invite && choices.size()<6)choices.add(option(key(here,mine==null?"ask":"visit"),SaucerRoom.OPEN));
            if(message && choices.size()<6)choices.add(option(key(here.from(),"letter"),SaucerRoom.MAIL));
            return new Page(original.words(),choices,original.remember());
        }
        if(route>=SaucerRoom.MAIL)return message?room.mail(route,other):original;
        return route>=SaucerRoom.OPEN && invite?room.page(route,mine):original;
    }
}
