package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.JoryDiary.Step.*;
import static dev.wildercord.folk.JoryGraft.*;
import static dev.wildercord.folk.JoryHarvest.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

record JoryWindow(OathholdCitizen host,ServerPlayer p) {
    static final int OPEN=33100;
    private static final int NAMED=OPEN+1,SILENT=OPEN+2,TELL=OPEN+3,SHELTER=OPEN+4,
        ORCHARD=OPEN+5,TAKE_SHELTER=OPEN+6,TAKE_ORCHARD=OPEN+7,FIELD=OPEN+8,DESK=OPEN+9,WHY=OPEN+10;
    private static final Choice BACK=option("again",OPEN),BED=option("bed",0),GARDEN=option("field",FIELD),
        TEACHER=option("work",DESK);
    private Page answer(String key,Object...args){return new Page(words(key,args),0,BACK,BED);}
    private Page begin(int route){
        boolean pear=Quilt.read(p).turned(Keepsake.ANTLERS);
        if(route==WHY)return answer(pear?"pears":"char");
        if(route!=NAMED && route!=SILENT)return new Page(words(pear?"opening.pear":"opening.map"),0,
            option("named",NAMED),option("silent",SILENT),option("why",WHY),BED);
        var d=JoryDiary.ask(Life.identity(host),host.workplace(),pear,route==NAMED,day(p),now(p));
        if(!save(p,null,d))return answer("changed");
        recall(host,p,CONFIDENCE,d.named()?"name":"quiet");
        p.sendSystemMessage(status(d));
        return answer(d.named()?"named.yes":"silent.yes");
    }
    private Page choose(int route,JoryDiary d){
        if(route==SHELTER || route==ORCHARD)return new Page(words(route==SHELTER?"preview.shelter":"preview.orchard"),0,
            option("keep",route==SHELTER?TAKE_SHELTER:TAKE_ORCHARD),BACK,BED);
        if(route!=TAKE_SHELTER && route!=TAKE_ORCHARD)return new Page(words(d.named()?"home.sign":"home.quiet",
            name(d),xyz(d.ring().trees().getFirst().at()),xyz(d.ring().trees().getLast().at())),0,
            option("shelter",SHELTER),option("orchard",ORCHARD),option("why",WHY),BED);
        var gift=route==TAKE_SHELTER?Gift.SHELTER:Gift.ORCHARD;
        var after=d.choose(Life.identity(host),gift,day(p),now(p));
        if(!save(p,d,after))return answer("changed");
        recall(host,p,KEPT,"lesson."+gift.id());
        p.sendSystemMessage(status(after));
        return answer(d.pear()==(gift==Gift.ORCHARD)?"kept."+gift.id():"surprise."+gift.id());
    }
    Page page(int route,@Nullable JoryDiary d){
        if(d==null)return begin(route);
        if(route==WHY)return answer(d.pear()?"pears":"char");
        if(route==DESK && d.mentor().isPresent())return answer("where.teacher",name(d),xyz(d.teacher().home()));
        if(route==FIELD && d.learned())return new Page(site(d),0,TEACHER,BACK,BED);
        if(d.step()==HOME)return choose(route,d);
        if(!d.learned())return new Page(status(d),0,option("why",WHY),BACK,BED);
        if(route==TELL)return new Page(account(host,p,d,JORY),0,BACK,BED);
        var menu=new ArrayList<Choice>();
        if(d.fruit().news(JORY))menu.add(option("tell",TELL));
        menu.add(GARDEN);menu.add(TEACHER);menu.add(option("why",WHY));menu.add(BED);
        return new Page(status(d),menu,0);
    }
}
