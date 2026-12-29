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
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.JoryHarvest.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** Fire Salt has sent out seedlings. Jory knows why those plain
 * little trees matter. The gardener decides what may travel farther. */
public final class JoryGraft {
    private JoryGraft(){}
    private static final class Data {
        static final AttachmentType<JoryDiary> BOOK=AttachmentRegistry.create(
            Wildercord.id("winter_cuttings"),b->b.persistent(JoryDiary.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        JoryGarden.init();
    }
    static boolean earned(ServerPlayer p){
        return RoadCompany.visitor(p) && p.level().dimension()==Level.OVERWORLD
            && Keepsake.ANTLERS.earned(Postbag.record(p)) && Quilt.read(p).done(Keepsake.ANTLERS);
    }
    static @Nullable JoryDiary read(ServerPlayer p){return p.getAttached(Data.BOOK);}
    static long day(ServerPlayer p){return RoadTale.day(p);}
    static long now(ServerPlayer p){return p.level().getGameTime();}
    static boolean save(ServerPlayer p,@Nullable JoryDiary was,JoryDiary now){
        if(was==now || read(p)!=was || !earned(p))return false;
        p.setAttached(Data.BOOK,now);
        return true;
    }
    static void recall(Mob actor,ServerPlayer p,LifeHistory.Event event,String subject){
        Life.remember(actor,p,event,"jory."+subject);
        Life.remember(p,actor,event,"jory."+subject);
        actor.getLookControl().setLookAt(p,32,26);
    }
    static Component words(String key,Object...args){return RoadCompany.text("jory."+key,args);}
    static Choice option(String key,int target){return new Choice(words(key),target);}
    static Component xyz(BlockPos pos){return words("xyz",pos.getX(),pos.getY(),pos.getZ());}
    static String name(JoryDiary d){return RoadHand.HERBALIST.name(d.teacher().who());}
    static Component status(JoryDiary d){
        return switch(d.step()){
            case ASK->words("where.cottage");
            case TRACE->words("where.presshouse");
            case PRESS->words("where.vat",xyz(d.press().mill()));
            case ANTLER->words("where.horn");
            case GROW->site(d);
            case REPORT->words("where.teacher",name(d),xyz(d.teacher().home()));
            case HOME->words("where.bed",xyz(d.cot()));
            case KNOWN->words("where."+d.fruit().gift().id(),d.fruit().supply());
        };
    }
    static Component site(JoryDiary d){
        if(d.grove().isEmpty())return words("where.horn");
        var ring=d.ring();
        if(ring.trees().isEmpty())return words("where.edge",xyz(ring.horn()));
        var a=ring.trees().getFirst().at();
        if(ring.trees().size()==1){
            var h=ring.horn();
            return words("where.second",xyz(a),xyz(new BlockPos(2*h.getX()-a.getX(),h.getY(),2*h.getZ()-a.getZ())));
        }
        if(ring.trees().getFirst().seen())return words("where.again",xyz(ring.trees().getLast().at()));
        if(ring.trees().getLast().seen())return words("where.again",xyz(a));
        return words("where.trees",xyz(a),xyz(ring.trees().getLast().at()));
    }
    static Component account(Mob actor,ServerPlayer p,JoryDiary d,int who){
        if(!d.learned() || who==JORY && !d.friend().equals(Life.identity(actor))
                || who==HERB && !d.owns(Life.identity(actor)))return words("changed");
        var fruit=d.fruit();
        if(fruit.last().isEmpty())return words("unused");
        var last=fruit.last().orElseThrow();
        if(!fruit.news(who))return words("already",xyz(last.at()));
        if(!save(p,d,d.update(fruit.tell(who))))return words("changed");
        String what=fruit.gift()==Gift.ORCHARD?"dinner":last.guests()==0?"single":"rescue";
        recall(actor,p,CONFIDENCE,"heard."+what);
        return words((who==JORY?"jory.":"herb.")+what,xyz(last.at()),last.guests());
    }
    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page original){
        if(!earned(p) || !RoadCompany.near(p,actor) || !Knock.peaceful(actor) || !Knock.peaceful(p))return original;
        var d=read(p);
        if(d!=null && !d.near(Life.identity(actor),actor.workplace()))return original;
        if(route==0 || route==2 || route==3){
            var choices=new ArrayList<>(original.menu());
            if(choices.size()<6)choices.add(option(d==null?"begin":"again",JoryWindow.OPEN));
            return new Page(original.words(),choices,original.remember());
        }
        return route>=JoryWindow.OPEN?new JoryWindow(actor,p).page(route,d):original;
    }
}
