package dev.wildercord.lore;

import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.compat.McEntities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static dev.wildercord.lore.Postbag.text;

/** The broken route can be put together in any order. At any school,
 * residents can point the player to a named reader on that school's roll.
 * Only the reader can file the player's answer or pay for it. */
public final class RoadLetters {
    private RoadLetters(){}
    public static final int POST=200;
    private static final int READ=208, ANSWER=216;
    private static final List<SectCast> DESK=List.of(SectCast.GARDENER,SectCast.RINGER,SectCast.COPYIST,
        SectCast.INSTRUCTOR,SectCast.ANGLER,SectCast.SENTINEL,SectCast.ARCHIVIST,SectCast.ELDER);
    private static final Choice BACK=new Choice(Component.translatable("sect.wildercord.company.ask.back"),0);
    private static final Choice SHOW=new Choice(text("post"),POST);

    public static boolean reader(int letter,SectMember actor){
        return letter>=0 && letter<DESK.size() && actor.person()==DESK.get(letter) && actor.resident();
    }

    public static Page offer(Page intro){
        var menu=new ArrayList<>(intro.menu());
        menu.add(SHOW);
        return new Page(intro.words(),menu,intro.remember());
    }

    public static Component line(int letter,String word,Object... args){
        return text("letter."+letter+"."+word,args);
    }

    private static int next(long record,int start){
        for(int i=1;i<=8;i++){
            int letter=(i+start)%8;
            if(Keepsake.known(record,letter) && !Keepsake.answered(record,letter))return letter;
        }
        return -1;
    }

    /** Server-only options. The ordinary conversation session checks
     * distance, line of sight and the exact buttons that were offered. */
    public static Page read(ServerPlayer player,SectMember actor,int route,Runnable onReturn){
        long record=Postbag.record(player);
        int local=DESK.indexOf(actor.person());
        if(route==POST){
            if(local>=0 && Keepsake.known(record,local))route=READ+local;
            else {
                int active=next(record,-1);
                if(active<0)return new Page(text(Keepsake.returned(record)==8?"complete":"rumour"),0,BACK);
                route=READ+active;
            }
        }
        int n=route>=ANSWER?(route-ANSWER)/2:route-READ;
        if(n<0 || n>=8 || !actor.resident() || !Keepsake.known(record,n))
            return new Page(text("rumour"),0,BACK);
        int next=next(record,n);
        var more=next==-1 || next==n?BACK:new Choice(text("another"),READ+next);
        if(!reader(n,actor)){
            var here=DESK.get(n).nameIn(actor.campus());
            var message=text("where",line(n,"title"),here,line(n,"role"));
            return more==BACK?new Page(message,0,BACK):new Page(message,0,more,BACK);
        }
        if(Keepsake.answered(record,n)){
            var after=Friendship.of(player,actor).shared(Friendship.Part.LETTER)
                ? line(n,Keepsake.alternative(record,n)?"later_b":"later_a")
                : text("elsewhere",line(n,"title"));
            return more==BACK?new Page(after,0,BACK):new Page(after,0,more,BACK);
        }
        if(route<ANSWER || player.isSpectator() || player.isCreative()){
            if(player.isSpectator() || player.isCreative())return new Page(line(n,"open"),0,BACK);
            return new Page(line(n,"open"),0,
                new Choice(line(n,"a"),ANSWER+2*n),new Choice(line(n,"b"),ANSWER+2*n+1),BACK);
        }
        boolean second=(route&1)!=0;
        long updated=Keepsake.answer(record,n,second);
        if(updated==record)return new Page(text("rumour"),0,BACK);
        Postbag.write(player,updated);
        onReturn.run();
        player.giveExperiencePoints(60);
        var gift=switch(n){
            case 0 -> second?new ItemStack(Items.ROSE_BUSH,2):new ItemStack(Items.OXEYE_DAISY,4);
            case 1 -> second?new ItemStack(Items.LANTERN):new ItemStack(Items.BREAD,5);
            case 2 -> second?new ItemStack(Items.PAPER,12):new ItemStack(Items.WRITABLE_BOOK);
            case 3 -> second?new ItemStack(Items.MUSHROOM_STEW):new ItemStack(Items.HONEYCOMB,4);
            case 4 -> second?new ItemStack(Items.FISHING_ROD):new ItemStack(Items.COOKED_COD,5);
            case 5 -> second?new ItemStack(Items.WOOL.white(),3):new ItemStack(Items.TORCH,24);
            case 6 -> second?new ItemStack(Items.BOOK,3):new ItemStack(Items.GLOW_INK_SAC,4);
            default -> second?new ItemStack(Items.WOOL.blue(),4):new ItemStack(Items.GOLD_NUGGET,8);
        };
        player.sendSystemMessage(text("thanks",actor.person().nameIn(actor.campus()),gift.getHoverName()));
        if(!player.getInventory().add(gift))McEntities.drop(player,gift,false);
        LoreJournal.record(player,"learned:dispatch_"+n+(second?"_b":"_a"),false);
        player.sendSystemMessage(text("stamped",line(n,"title"),Keepsake.returned(updated)).copy().withColor(0x94ebc8));
        if(Keepsake.returned(updated)==8){
            Postbag.grant(player,Keepsake.MILEPOST);
            player.sendSystemMessage(text("complete").copy().withColor(0xffd486));
        }
        var response=line(n,second?"after_b":"after_a");
        return more==BACK?new Page(response,0,BACK):new Page(response,0,more,BACK);
    }
}
