package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Say;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import static dev.wildercord.client.SpeakingPace.text;

/** A low reading strip over the actual encounter. The world remains
 * visible and running. All choices, including long translations, keep
 * the position and one-use token supplied by the server. */
public final class ConversationScreen extends Screen {
    private static final int BRASS=0xFFE0A75D,SILK=0xFFFFDA9D,LETTER=0xFFFFFAEF,JADE=0xFFB6EBE3;
    private static final String[] LABELS={"food","energy","strength","bond"};
    private static final int[] COLORS={0xFFE79664,0xFF6ED1BC,0xFF99BCF0,0xFFED96AE};
    private enum View { LIVE,LOG,SETTINGS }
    private View view=View.LIVE;
    private final LivingEntity speaker;
    private Say page;
    private List<FormattedCharSequence> lines=List.of();
    private DialogueSize box;
    private int left,top,age,offset,openFor,waitingSince,headerEnd;
    private float fontSize=1;
    private boolean waiting,closed,all,contrast;
    private int[] starts;

    public static void register(){
        WalkingTalk.register();
        dev.wildercord.client.oathhold.StreetVoices.register();
        ClientPlayNetworking.registerGlobalReceiver(Say.TYPE,(message,context)->{
            Minecraft mc=Minecraft.getInstance();
            if(mc.level==null || mc.player==null)return;
            var prior=mc.gui.screen();
            if(!(mc.level.getEntity(message.id()) instanceof LivingEntity actor)){
                ClientPlayNetworking.send(new FolkTalk.Reply(message.offer(),FolkTalk.CLOSE));
            }else if(prior instanceof ConversationScreen book && book.speaker==actor){
                book.read(message);
            }else if(message.first() && prior==null && actor.distanceToSqr(mc.player)<=49){
                WalkingTalk.clear();
                mc.gui.setScreen(new ConversationScreen(actor,message));
            }else{
                ClientPlayNetworking.send(new FolkTalk.Reply(message.offer(),FolkTalk.CLOSE));
            }
        });
    }
    private static Component heading(Component name,Component place){
        String before=name.getString(),shortName=DialogueSize.speaker(before,place.getString());
        return before.equals(shortName)?name:Component.literal(shortName).withStyle(name.getStyle());
    }

    private ConversationScreen(LivingEntity speaker,Say page){
        super(heading(speaker.getName(),page.place()));
        this.speaker=speaker;
        this.page=page;
        SpeakingPace.log(title,page.words());
    }
    private void read(Say next){
        page=next;
        age=0;
        waiting=false;
        all=false;
        SpeakingPace.log(title,next.words());
        change(View.LIVE);
    }
    private void change(View v){
        openFor=offset=0;
        view=v;
        rebuildWidgets();
    }
    private boolean live(){return view==View.LIVE;}
    private void page(int direction){
        int to=box.offset(offset+direction*box.lines(),lines.size());
        if(to==offset)return;
        offset=to;
        openFor=0;
        all=direction<0;
    }
    @Override protected void init(){
        super.init();
        boolean large=SpeakingPace.large;
        fontSize=large?1.25F:1;
        contrast=minecraft.options.highContrast().get();
        int n=live()?page.answers().size():view==View.LOG?1:3;
        int longest=0;
        if(live())for(var c:page.answers())longest=Math.max(longest,(int)Math.ceil(fontSize*font.width(c)));
        else longest=large?127:102;
        boolean show=live() && page.meters()!=0;
        int span=DialogueSize.fit(width,height,n,longest,0,show,large).textWidth();
        lines=split(span);
        box=DialogueSize.fit(width,height,n,longest,lines.size(),show,large);
        if(box.pages()){
            lines=split(span-34);
            box=DialogueSize.fit(width,height,n,longest,lines.size(),show,large);
        }
        left=(width-box.width())/2;
        top=height-box.height()-Math.min(9,Math.max(3,height/39));
        starts=new int[lines.size()+1];
        for(int i=0;i<lines.size();i++)starts[i+1]=starts[i]+SpeakingPace.length(lines.get(i));
        offset=box.offset(view==View.LOG?lines.size():offset,lines.size());
        int right=left+box.width()-4,y=top+2,h=box.header()-3;
        button(right-18,y,18,h,-1,Component.literal("×"),text("close_hint"),this::onClose);
        right-=20;
        if(live()){
            button(right-22,y,22,h,-1,Component.literal("···"),text("settings"),()->change(View.SETTINGS));
            right-=24;
            right=tab(right,"log",text("trace"),()->change(View.LOG));
            if(WalkingTalk.bound())right=tab(right,"walk",text("walk_hint",WalkingTalk.key()),this::walk);
            for(int i=0;i<n;i++){
                int j=i;
                var label=page.answers().get(i);
                button(left+box.x(i),top+box.y(i),box.cell(),box.reply()-1,i,label,null,()->reply(j));
            }
        }else{
            right=tab(right,"back",text("continue",title),()->change(View.LIVE));
            if(view==View.SETTINGS){
                String[] names={"speed","auto","scale"},hints={"speed_hint","pages","bigger"};
                for(int i=0;i<3;i++){
                    int j=i;
                    var setting=text(names[i]).copy().append("  ").append(text(SpeakingPace.setting(i)));
                    button(left+box.x(i),top+box.y(i),box.cell(),box.reply()-1,i,setting,text(hints[i]),()->adjust(j));
                }
            }else button(left+box.x(0),top+box.y(0),box.cell(),box.reply()-1,-1,
                text("replay"),null,()->{change(View.LIVE);all=false;});
        }
        headerEnd=right-2;
        if(box.pages()){
            int x=left+box.width()-37,at=top+box.header()+(box.lines()*box.step()-13)/2;
            button(x,at,14,13,-1,Component.literal("<"),text("previous"),()->page(-1));
            button(x+16,at,14,13,-1,Component.literal(">"),text("next"),()->page(1));
        }
    }
    private List<FormattedCharSequence> split(int space){
        int wrap=(int)(space/fontSize);
        if(live())return font.split(page.words(),wrap);
        if(view==View.SETTINGS)return font.split(text("speed_hint").copy().append(" ").append(text("pages")),wrap);
        var log=new ArrayList<FormattedCharSequence>();
        for(var c:SpeakingPace.recent())log.addAll(font.split(c,wrap));
        return log;
    }
    private void adjust(int i){
        SpeakingPace.change(i);
        change(View.SETTINGS);
    }
    private int tab(int edge,String id,Component hint,Runnable action){
        var label=text(id);
        int span=Math.min(48,(int)Math.ceil(font.width(label)*fontSize)+10);
        button(edge-span,top+2,span,box.header()-3,-1,label,hint,action);
        return edge-span-2;
    }

    private void draw(GuiGraphicsExtractor g,FormattedCharSequence line,int x,int y,int color){
        g.pose().pushMatrix();
        g.pose().translate(x,y);
        g.pose().scale(fontSize,fontSize);
        g.text(font,line,0,0,color,false);
        g.pose().popMatrix();
    }
    private int label(GuiGraphicsExtractor g,Component label,int x,int y,int max,int color,int mx,int my){
        if(max<6)return 0;
        int used=(int)Math.ceil(font.width(label)*fontSize);
        boolean clip=used>max;
        var display=clip?Component.literal(font.plainSubstrByWidth(label.getString(),
            Math.max(0,(int)(max/fontSize)-font.width("…")))+"…"):label;
        draw(g,display.getVisualOrderText(),x,y,color);
        if(clip && mx>=x && mx<x+max && my>=y-2 && my<y+box.step())
            g.setTooltipForNextFrame(font,label,mx,my);
        return Math.min(used,max);
    }
    private void button(int x,int y,int span,int high,int index,Component label,Component hint,Runnable action){
        var b=new Button(x,y,span,high,label,button->action.run(),supplier->supplier.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float partial){
                int a=getX(),b=getY();
                boolean over=isHoveredOrFocused();
                int dy=b+(high-(int)Math.ceil(fontSize*8))/2;
                int ink=over?SILK:JADE;
                if(index<0){
                    if(over)g.fill(a,b,a+span,b+high,0xFF57412A);
                    int pad=Math.max(1,(span-(int)Math.ceil(fontSize*font.width(label)))/2);
                    label(g,label,a+pad,dy,span-pad,ink,mx,my);
                }else{
                    g.fill(a,b,a+span,b+high,over?0xFF513A26:contrast?0xFF102C36:0xD627444C);
                    g.fill(a,b,a+2,b+high,over?BRASS:0xFF69A9A5);
                    int col=SpeakingPace.large?20:16;
                    draw(g,Component.literal(Integer.toString(index+1)).getVisualOrderText(),a+5,dy,ink);
                    g.fill(a+col-3,b+3,a+col-2,b+high-3,over?BRASS:0xFF639396);
                    label(g,label,a+col+1,dy,span-col-4,over?SILK:LETTER,mx,my);
                    if(over && font.width(label)*fontSize>span-col-4)g.setTooltipForNextFrame(font,label,
                        isHovered()?mx:a+span/2,isHovered()?my:b);
                }
                if(over)g.outline(a,b,span,high,BRASS);
                if(over && hint!=null)g.setTooltipForNextFrame(font,hint,isHovered()?mx:a+span/2,isHovered()?my:b);
            }
        };
        addRenderableWidget(b);
    }

    private void reply(int choice){
        if(waiting || closed || !live() || choice<0 || choice>=page.answers().size())return;
        waiting=true;waitingSince=age;
        SpeakingPace.log(text("you"),page.answers().get(choice));
        ClientPlayNetworking.send(new FolkTalk.Reply(page.offer(),choice));
    }
    private void walk(){if(!waiting && live())WalkingTalk.tuck(this);}
    @Override public boolean keyPressed(KeyEvent event){
        int key=event.key(),index=key-InputConstants.KEY_1;
        if(index>=0 && index<6){
            if(live())reply(index);
            else if(view==View.SETTINGS && index<3)adjust(index);
            return true;
        }
        if(key==InputConstants.KEY_ESCAPE){onClose();return true;}
        if(key==InputConstants.KEY_L){change(view==View.LOG?View.LIVE:View.LOG);return true;}
        if(key==InputConstants.KEY_BACKSPACE && !live()){change(View.LIVE);return true;}
        if(WalkingTalk.matches(event)){walk();return true;}
        if(key==InputConstants.KEY_PAGEDOWN){page(1);return true;}
        if(key==InputConstants.KEY_PAGEUP){page(-1);return true;}
        if(key==InputConstants.KEY_SPACE && live()){
            if(all || SpeakingPace.letters(openFor)>=pageLength())page(1);else all=true;
            return true;
        }
        return super.keyPressed(event);
    }
    @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){
        if(box.pages() && dy!=0){page(dy>0?-1:1);return true;}
        return super.mouseScrolled(mx,my,dx,dy);
    }
    boolean expired(Minecraft mc){
        return mc.player==null || mc.level==null || !mc.player.isAlive() || mc.player.isSpectator() ||
            speaker.isRemoved() || !speaker.isAlive() || speaker.level()!=mc.level || mc.player.hurtTime>0 ||
            speaker.distanceToSqr(mc.player)>36 || ++age>=FolkTalk.TIMEOUT-5 || waiting && age-waitingSince>186;
    }
    int panelHeight(){return box.height();}
    int lineIndex(){return offset;}
    Component words(){return page.words();}
    public long offer(){return page.offer();}
    /** Selectable responses on this turn, excluding navigation and settings. */
    public int answerCount(){return live()?page.answers().size():0;}
    int walkAge(){return age;}
    private int pageLength(){return starts[Math.min(offset+box.lines(),lines.size())]-starts[offset];}
    @Override public void tick(){
        if(expired(minecraft)){onClose();return;}
        openFor++;
        if(live() && SpeakingPace.auto && box.pages() && !all && openFor>53+pageLength() &&
            SpeakingPace.letters(openFor-38)>=pageLength())page(1);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean isInGameUi(){return true;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}
    void finish(){
        if(!closed && ClientPlayNetworking.canSend(FolkTalk.Reply.TYPE))
            ClientPlayNetworking.send(new FolkTalk.Reply(page.offer(),FolkTalk.CLOSE));
        closed=true;
    }
    @Override public void removed(){
        if(!WalkingTalk.holding(this))finish();
        super.removed();
    }
    @Override public Component getNarrationMessage(){
        return title.copy().append(". ").append(page.place()).append(". ").append(page.words());
    }

    private void bars(GuiGraphicsExtractor g,int x,int y,int width,int mx,int my){
        for(int i=0;i<4;i++){
            int a=x+i*width/4,b=x+(i+1)*width/4-4;
            int amount=(page.meters()>>(i*7))&127;
            int max=i==0?20:100;
            var name=Component.translatable("sect.wildercord.bar."+LABELS[i]);
            var read=Component.literal(Integer.toString(amount));
            int end=b-(int)Math.ceil(font.width(read)*fontSize);
            int span=Math.min((int)(fontSize*font.width(name)),end-a-19);
            label(g,name,a,y,span,JADE,mx,my);
            draw(g,read.getVisualOrderText(),end,y,LETTER);
            int begin=a+span+3,stop=end-3;
            g.fill(begin,y+3,stop,y+6,0xff091719);
            g.fill(begin,y+3,begin+Math.min(stop-begin,(stop-begin)*amount/max),y+6,COLORS[i]);
        }
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        int x=left,y=top,right=left+box.width(),bottom=top+box.height();
        g.fill(x,y,right,bottom,contrast?0xFA070D11:0xD5091820);
        g.fill(x,y,right,y+box.header()-1,0xBD0A171D);
        g.outline(x,y,box.width(),box.height(),contrast?SILK:0xFF8E754F);
        for(int i:new int[]{x,right-9})for(int j:new int[]{y,bottom-2})g.fill(i,j,i+9,j+2,BRASS);
        int space=headerEnd-x-9;
        var who=live()?title:view==View.LOG?text("history"):text("settings");
        int head=label(g,who,x+7,y+4,Math.min(space,Math.max(space*2/3,space-85)),SILK,mx,my);
        int from=x+head+13;
        if(headerEnd-from>12){
            g.fill(from-3,y+4,from-2,y+box.header()-4,0xFF86754F);
            label(g,page.place(),from+2,y+4,headerEnd-from-2,JADE,mx,my);
        }
        int visible=all || !live()?Integer.MAX_VALUE:SpeakingPace.letters(openFor);
        for(int i=offset;i<Math.min(lines.size(),offset+box.lines());i++){
            int remain=visible-(starts[i]-starts[offset]);
            if(remain<=0)break;
            var line=lines.get(i);
            draw(g,remain>=starts[i+1]-starts[i]?line:SpeakingPace.first(line,remain),
                x+7,y+box.header()+1+(i-offset)*box.step(),LETTER);
        }
        if(box.pages()){
            int base=x+7,span=box.textWidth()-34,at=y+box.header()+box.step()*box.lines()+1;
            g.fill(base,at,base+span,at+1,0x885C797A);
            g.fill(base+span*offset/lines.size(),at,base+span*(offset+box.lines())/lines.size(),at+1,BRASS);
        }
        if(box.meter()>0)bars(g,x+7,y+box.header()+box.step()*box.lines()+2,box.textWidth(),mx,my);
        super.extractRenderState(g,mx,my,partial);
    }
}
