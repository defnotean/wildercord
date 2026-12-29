package dev.wildercord.client.oathhold;

import dev.wildercord.client.SpeakingPace;
import dev.wildercord.client.ReadingArea;
import dev.wildercord.folk.Aside;
import java.util.ArrayList;
import java.util.List;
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
    private static Reading listener,earlier;
    static void clear(){
        latest=question=null;
        listener=earlier=null;
    }
    static boolean live(Minecraft mc,Aside a){
        if(a==null || mc.player==null || mc.level==null || !mc.player.isAlive())return false;
        var e=mc.level.getEntity(a.id());
        return e!=null && e.isAlive() && a.live(mc.level.getGameTime(),e.getId(),e.getUUID(),e.distanceToSqr(mc.player));
    }
    static void tick(Minecraft mc){
        if(latest==null)return;
        if(!live(mc,latest)){clear();return;}
        if(question!=null && (!live(mc,question) || mc.level.getGameTime()>=latest.start()+40)){
            question=null;
            earlier=null;
        }
    }
    static void receive(Minecraft mc,Aside a){
        if(!live(mc,a))return;
        tick(mc);
        long now=mc.level.getGameTime();
        if(latest!=null && !a.replace(latest,now))return;
        question=latest!=null && latest.direct()==a.direct() && !a.actor().equals(latest.actor())
                && a.start()-latest.start()<=22?latest:null;
        earlier=question==null?null:listener;
        latest=a;
        listener=new Reading();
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
    /** One foreground turn. A visitor arriving on the last page or
     * walking away early must not learn the unseen part from the log. */
    static final class Reading {
        private int width,through;
        private boolean finished;
        void printed(Aside text,int wrap,int first,int end,int count){
            if(completed(wrap,first,end,count))
                SpeakingPace.log(text.actor(),text.start(),Component.literal(text.name()),Component.literal(text.words()));
        }
        boolean completed(int wrap,int first,int end,int count){
            if(finished || first<0 || end<=first || end>count)return false;
            if(wrap!=width){width=wrap;through=0;}
            if(first>through)return false;
            through=max(through,end);
            if(through!=count)return false;
            finished=true;
            return true;
        }
    }
    /** Actual GUI pixels for both recorded and text-only speech. Wrap
     * in font pixels before scaling so the rightmost glyph stays inside. */
    record Caption(int width,int rows,int step,ReadingArea area,float scale,boolean spoken){
        int left(){return (area.width()-width)/2;}
        int wrap(){return (int)((width-14)/scale);}
        int height(int count){return count*step+8;}
        int top(int count){
            int h=height(count),y=area.bottom()-h;
            return y>=area.below()?y:min(area.bottom(),area.above())-h;
        }
        int first(int count,long elapsed,int duration){
            if(count<=rows)return 0;
            int pages=(count+rows-1)/rows;
            return rows*(int)Math.clamp(elapsed*pages/max(1,duration),0,pages-1);
        }
        int paint(Minecraft mc,GuiGraphicsExtractor g,List<FormattedCharSequence> lines,int marker,int earlier){
            int h=height(lines.size()),x=left(),y=top(lines.size());
            int paper=mc.options.highContrast().get()?0xFA070D11:spoken?0xCB100E17:0xD619151D;
            g.fill(x,y,x+width,y+h,paper);
            if(spoken)g.fill(x,y,x+2,y+h,marker);
            for(int i=0;i<lines.size();i++){
                int at=y+i*step+4;
                if(!spoken)g.fill(x,at-1,x+2,at+step-1,i<earlier?0xFFDDB56E:marker);
                g.pose().pushMatrix();
                g.pose().translate(x+7,at);
                g.pose().scale(scale,scale);
                g.text(mc.font,lines.get(i),0,0,0xFFFFFFFF,false);
                g.pose().popMatrix();
            }
            return y;
        }
    }
    static Caption fit(int w,int h,int margin,int length,float scale,boolean spoken){
        return fit(new ReadingArea(w,h-margin,h/2-6,h/2+6),h,length,scale,spoken);
    }
    static Caption fit(ReadingArea area,int h,int length,float scale,boolean spoken){
        int limit=min((int)ceil((spoken?362:356)*scale),area.width()-(spoken?32:24));
        int width=min(limit,max(spoken?76:94,(int)ceil(length*scale)+(spoken?16:17)));
        int step=(int)ceil(10*scale),bottom=area.bottom();
        int rows=Math.clamp((h/4-8)/step,2,6);
        int below=(bottom-area.below()-8)/step;
        int above=(min(bottom,area.above())-14)/step;
        rows=min(rows,below>=2?below:max(below,above));
        // A screen filled by very large chat or an extended combat
        // overlay has no safe row. Never stamp over a live warning.
        return new Caption(rows<1?0:width,max(1,rows),step,area,scale,spoken);
    }
    static Caption area(Minecraft mc,GuiGraphicsExtractor g,int length,boolean spoken){
        var area=ReadingArea.available(mc,g.guiWidth(),g.guiHeight(),margin(mc));
        return fit(spoken?area.forVoice(g.guiWidth()):area,g.guiHeight(),length,SpeakingPace.textScale(),spoken);
    }
    /** Top edge of the actual caption, or -1 if a voice takes this turn. */
    static int paint(Minecraft mc,GuiGraphicsExtractor g,boolean voice){
        if(latest==null || voice && !latest.direct() || mc.level.getGameTime()<latest.start())return -1;
        var font=mc.font;
        var what=line(latest);
        var area=area(mc,g,max(font.width(what),question==null?0:font.width(line(question))),false);
        if(area.width()<84)return -1;
        var lines=new ArrayList<FormattedCharSequence>();
        var reply=font.split(what,area.wrap());
        if(question!=null){
            var previous=font.split(line(question),area.wrap());
            if(reply.size()+previous.size()<=area.rows())lines.addAll(previous);
        }
        int start=lines.size();
        int first=area.first(reply.size(),mc.level.getGameTime()-latest.start(),latest.ticks());
        int end=min(reply.size(),first+area.rows());
        lines.addAll(reply.subList(first,end));
        int top=area.paint(mc,g,lines,latest.direct()?0xFF74DABB:0xFFB1BBD4,start);
        // Receiving a remark while the screen is busy does not mean
        // its text was ever readable. Only log the lines that appeared.
        if(start>0)earlier.printed(question,area.wrap(),0,start,start);
        listener.printed(latest,area.wrap(),first,end,reply.size());
        return top;
    }
}
