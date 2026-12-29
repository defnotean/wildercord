package dev.wildercord.client.oathhold;

import dev.wildercord.client.SpeakingPace;
import dev.wildercord.folk.Aside;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import static java.lang.Math.*;

/** The active speaker and (if they answered immediately) the question
 * they just heard. Never installs a screen, redirects input or grabs the
 * camera. Leave the hotbar, action bar and subtitle margin free. */
final class InPassing {
    private InPassing(){}
    private static Aside latest,question;
    static void clear(){latest=question=null;}
    static boolean live(Minecraft mc,Aside a){
        if(a==null || mc.player==null || mc.level==null || !mc.player.isAlive())return false;
        var e=mc.level.getEntity(a.id());
        return e!=null && e.isAlive() && a.live(mc.level.getGameTime(),e.getId(),e.getUUID(),e.distanceToSqr(mc.player));
    }
    static void tick(Minecraft mc){
        if(latest==null)return;
        if(!live(mc,latest)){clear();return;}
        if(question!=null && (!live(mc,question) || mc.level.getGameTime()>=latest.start()+40))question=null;
    }
    static void receive(Minecraft mc,Aside a){
        if(!live(mc,a))return;
        tick(mc);
        long now=mc.level.getGameTime();
        if(latest!=null && !a.replace(latest,now))return;
        question=latest!=null && latest.direct()==a.direct() && !a.actor().equals(latest.actor())
                && a.start()-latest.start()<=22?latest:null;
        latest=a;
        SpeakingPace.log(Component.literal(a.name()),Component.literal(a.words()));
    }
    static String current(){
        return latest==null?"":latest.words();
    }
    private static Component line(Aside a){
        return Component.literal(a.name()+"  ").withColor(0xFBD291)
                .append(Component.literal(a.words()).withColor(0xFFF8E4));
    }
    static int margin(Minecraft mc){
        var hud=mc.gui.hud;
        var chat=hud.getChat();
        if(!(chat instanceof dev.wildercord.client.mixin.ChatLinesAccessor access))return 52;
        var lines=access.wildercord$rows();
        int rows=0,end=min(lines.size(),chat.getLinesPerPage());
        while(rows<end && hud.getGuiTicks()-lines.get(rows).addedTime()<200)rows++;
        return room(rows,mc.options.chatScale().get(),mc.options.chatLineSpacing().get());
    }
    static int room(int rows,double scale,double spacing){
        return max(52,46+(int)ceil(rows*ceil(9*(1+spacing))*scale));
    }
    static int actor(){return latest==null?-1:latest.id();}
    /** Top edge of the actual caption, or -1 if a voice takes this turn. */
    static int paint(Minecraft mc,GuiGraphicsExtractor g,boolean voice){
        if(latest==null || voice && !latest.direct())return -1;
        var font=mc.font;
        int limit=min(356,g.guiWidth()-24);
        if(limit<84)return -1;
        var what=line(latest);
        int width=min(limit,max(94,max(font.width(what),question==null?0:font.width(line(question)))+17));
        int rows=max(2,min(6,(g.guiHeight()/4-9)/10));
        var lines=new ArrayList<FormattedCharSequence>();
        var reply=font.split(what,width-14);
        if(question!=null){
            var previous=font.split(line(question),width-14);
            if(reply.size()+previous.size()<=rows)lines.addAll(previous);
        }
        int start=lines.size();
        if(reply.size()<=rows)lines.addAll(reply);
        else {
            int page=(int)(max(0L,mc.level.getGameTime()-latest.start())*((reply.size()+rows-1)/rows)/latest.ticks());
            int first=min(page*rows,reply.size()-1);
            lines.addAll(reply.subList(first,min(reply.size(),first+rows)));
        }
        int h=lines.size()*10+8,x=(g.guiWidth()-width)/2,y=max(6,g.guiHeight()-h-margin(mc));
        g.fill(x,y,x+width,y+h,0xD619151D);
        for(int i=0;i<lines.size();i++){
            int top=y+i*10+4;
            g.fill(x,top-1,x+2,top+9,i<start?0xFFDDB56E:latest.direct()?0xFF74DABB:0xFFB1BBD4);
            g.text(font,lines.get(i),x+7,top,0xFFFFFFFF,false);
        }
        return y;
    }
}
