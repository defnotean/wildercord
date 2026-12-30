package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.folk.ConversationEnd;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Say;
import dev.wildercord.folk.NamedTurn;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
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
    private NamedTurn.Scene script;
    private ReadingPassage passage;
    private List<Component> history=List.of();
    private int bookmark,liveBookmark,end;
    private DialogueSize box;
    private record Meter(Component name,Component value,int amount,DialogueSize.Meter slot){}
    private final List<Meter> meters=new ArrayList<>(4);
    private int left,top,age,offset,openFor,waitingSince,headerEnd;
    private float fontSize=1;
    private boolean waiting,closed,all,contrast;
    private final ReplyFocus input=new ReplyFocus();
    private final ReplyKeys keys=new ReplyKeys();
    private Button[] replies=new Button[0];
    private final List<List<FormattedCharSequence>> previews=new ArrayList<>();
    private int preview=-1,speakerHurt,submitted=-1;
    private final ReadingClock replyClock=new ReadingClock();
    private int[] replyStarts;

    // The server can introduce a freshly tracked speaker before the spawn
    // packet reaches this client. Delay only the initial page. A follow-up
    // may never reclaim focus after the player has put the page away.
    private record Arrival(LivingEntity visitor,Say page,int tick){}
    private static Arrival arriving;
    private static void refuse(Say page){
        if(ClientPlayNetworking.canSend(FolkTalk.Reply.TYPE))
            ClientPlayNetworking.send(new FolkTalk.Reply(page.offer(),FolkTalk.CLOSE));
    }
    private static void arrivalTick(Minecraft mc){
        var pending=arriving;
        if(pending==null)return;
        if(mc.player==null || mc.level==null || mc.player!=pending.visitor || mc.level!=pending.visitor.level()){
            arriving=null;
            return;
        }
        var offer=pending.page;
        var candidate=mc.level.getEntity(offer.id());
        var step=GreetingArrival.step(mc.player.tickCount-pending.tick,mc.gui.screen()==null,
            mc.player.isAlive() && !mc.player.isSpectator() && mc.player.hurtTime==0,
            candidate!=null,candidate instanceof LivingEntity actor && actor.isAlive() && actor.distanceToSqr(mc.player)<=36);
        if(step==GreetingArrival.WAIT)return;
        arriving=null;
        if(step==GreetingArrival.SHOW){
            WalkingTalk.clear();
            mc.gui.setScreen(new ConversationScreen((LivingEntity)candidate,offer));
        }else refuse(offer);
    }

    public static void register(){
        dev.wildercord.client.oathhold.StreetVoices.register();
        WalkingTalk.register();
        ClientPlayConnectionEvents.DISCONNECT.register((h,mc)->arriving=null);
        ClientTickEvents.END_CLIENT_TICK.register(ConversationScreen::arrivalTick);
        ClientPlayNetworking.registerGlobalReceiver(ConversationEnd.TYPE,(end,context)->{
            var mc=context.client();
            if(mc.player==null || mc.player!=context.player() || !mc.player.getUUID().equals(end.visitor()))return;
            if(arriving!=null && arriving.visitor==mc.player && end.id()==arriving.page.id()
                    && end.offer()==arriving.page.offer())arriving=null;
            if(mc.gui.screen() instanceof ConversationScreen page && page.revoked(end)){
                page.closed=true;
                mc.gui.setScreen(null);
            }
            WalkingTalk.revoke(end);
        });
        ClientPlayNetworking.registerGlobalReceiver(Say.TYPE,(message,context)->{
            Minecraft mc=Minecraft.getInstance();
            if(mc.level==null || mc.player==null || context.player()!=mc.player)return;
            var prior=mc.gui.screen();
            if(arriving!=null){
                if(arriving.visitor==mc.player && message.offer()!=arriving.page.offer())refuse(arriving.page);
                arriving=null;
            }
            if(message.first() && prior==null && mc.player.isAlive() && !mc.player.isSpectator()
                    && mc.player.hurtTime==0 && mc.level.getEntity(message.id())==null){
                arriving=new Arrival(mc.player,message,mc.player.tickCount);
                return;
            }
            if(!mc.player.isAlive() || mc.player.isSpectator() ||
                    !(mc.level.getEntity(message.id()) instanceof LivingEntity actor) || !actor.isAlive()){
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
        speakerHurt=speaker.hurtTime;
        this.page=page;
        note();
    }
    private void note(){
        script=NamedTurn.scene(speaker.getUUID(),title,page.place(),page.words());
        long start=speaker.level().getGameTime();
        for(var turn:script.turns())SpeakingPace.log(turn.actor(),start,turn.name(),turn.words());
    }
    private void read(Say next){
        if(waiting && submitted>=0 && next.acknowledgesReply() && next.offer()!=page.offer())
            SpeakingPace.log(text("you"),page.answers().get(submitted));
        submitted=-1;
        page=next;
        bookmark=liveBookmark=0;
        age=0;
        waiting=false;
        all=false;
        note();
        change(View.LIVE);
    }
    private void change(View v){
        if(live())liveBookmark=bookmark;
        if(v==View.LOG)history=SpeakingPace.recent();
        if(v!=view)bookmark=v==View.LIVE?liveBookmark:v==View.LOG?Integer.MAX_VALUE:0;
        view=v;
        rebuildWidgets();
    }
    private boolean live(){return view==View.LIVE;}
    private void position(){
        var window=ReadingPassage.window(passage.marks,box.lines(),bookmark,view==View.LOG);
        offset=window.first();
        end=window.end();
        openFor=0;
    }
    private void page(int direction){
        int row=direction<0?offset-1:end;
        if(row<0 || row>=passage.lines.size())return;
        bookmark=passage.marks[row];
        position();
        bookmark=passage.marks[offset];
        if(live())all=direction<0;
    }
    @Override protected void init(){
        super.init();
        boolean large=SpeakingPace.large;
        fontSize=large?1.25F:1;
        contrast=minecraft.options.highContrast().get();
        String[] names={"speed","auto","scale"},hints={"speed_hint","pages","bigger"};
        var labels=new ArrayList<Component>();
        if(live())labels.addAll(page.answers());
        else if(view==View.LOG)labels.add(text("replay"));
        else for(int i=0;i<names.length;i++)
            labels.add(text(names[i]).copy().append("  ").append(text(SpeakingPace.setting(i))));
        int n=labels.size();
        int[] lengths=new int[n];
        for(int i=0;i<n;i++)lengths[i]=(int)Math.ceil(fontSize*font.width(labels.get(i)));
        boolean show=live() && page.meters()!=0;
        int span=DialogueSize.textWidth(width,large);
        passage=split(span);
        box=DialogueSize.fit(width,height,lengths,passage.lines.size(),show,large);
        if(box.pages()){
            span-=34;
            passage=split(span);
            box=DialogueSize.fit(width,height,lengths,passage.lines.size(),show,large);
        }
        meters.clear();
        if(show)measureMeters();
        replies=new Button[live()?n:0];
        preview=-1;
        input.reset();
        previews.clear();
        for(int i=0;i<replies.length;i++){
            var full=Component.empty().append(Component.literal((i+1)+"  ").withColor(0xE0A75D)).append(labels.get(i));
            previews.add(lengths[i]<=box.label(i)?List.of():font.split(full,(int)(span/fontSize)));
        }
        left=(width-box.width())/2;
        top=height-box.height()-Math.min(9,Math.max(3,height/39));
        position();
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
                button(left+box.x(i),top+box.y(i),box.cell(i),box.reply()-1,i,labels.get(i),null,()->reply(j));
            }
        }else{
            right=tab(right,"back",text("continue",title),()->change(View.LIVE));
            if(view==View.SETTINGS){
                for(int i=0;i<n;i++){
                    int j=i;
                    button(left+box.x(i),top+box.y(i),box.cell(i),box.reply()-1,i,labels.get(i),text(hints[i]),()->adjust(j));
                }
            }else button(left+box.x(0),top+box.y(0),box.cell(0),box.reply()-1,-1,
                labels.getFirst(),null,()->{liveBookmark=0;change(View.LIVE);all=false;});
        }
        headerEnd=right-2;
        if(box.pages()){
            int room=box.lines()*box.step(),size=Math.min(13,room);
            int x=left+box.width()-37,at=top+box.header()+(room-size)/2;
            button(x,at,14,size,-1,Component.literal("<"),text("previous"),()->page(-1));
            button(x+16,at,14,size,-1,Component.literal(">"),text("next"),()->page(1));
        }
    }
    private ReadingPassage split(int space){
        List<Component> turns=switch(view){
            case LIVE->List.of(script.words());
            case SETTINGS->List.of(text("speed_hint").copy().append(" ").append(text("pages")));
            case LOG->history;
        };
        return new ReadingPassage(font,turns,(int)(space/fontSize));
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
        int used=fitted(g,label,x,y,max,color);
        if(used>max && mx>=x && mx<x+max && my>=y-2 && my<y+box.step())
            g.setTooltipForNextFrame(font,label,mx,my);
        return Math.min(used,Math.max(0,max));
    }
    private int fitted(GuiGraphicsExtractor g,Component label,int x,int y,int max,int color){
        if(max<6)return 0;
        int used=(int)Math.ceil(font.width(label)*fontSize);
        if(used<=max)draw(g,label.getVisualOrderText(),x,y,color);
        else{
            var end=Component.literal("…");
            var cut=font.substrByWidth(label,Math.max(0,(int)(max/fontSize)-font.width(end)));
            draw(g,Language.getInstance().getVisualOrder(FormattedText.composite(cut,end)),x,y,color);
        }
        return used;
    }
    private void button(int x,int y,int span,int high,int index,Component label,Component hint,Runnable action){
        var b=new Button(x,y,span,high,label,button->action.run(),
                supplier->Button.wrapDefaultNarrationMessage(ReplyKeys.spoken(index,label,hint))){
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
                    int col=box.inset()-4;
                    draw(g,Component.literal(Integer.toString(index+1)).getVisualOrderText(),a+5,dy,ink);
                    g.fill(a+col-3,b+3,a+col-2,b+high-3,over?BRASS:0xFF639396);
                    fitted(g,label,a+col+1,dy,box.label(index),over?SILK:LETTER);
                }
                if(over)g.outline(a,b,span,high,BRASS);
                if(over && hint!=null)g.setTooltipForNextFrame(font,hint,isHovered()?mx:a+span/2,isHovered()?my:b);
            }
        };
        if(index>=0 && live())replies[index]=b;
        b.setTabOrderGroup(index<0?1:0);
        addRenderableWidget(b);
    }

    private void reply(int choice){
        if(waiting || closed || !live() || choice<0 || choice>=page.answers().size())return;
        if(interrupted(minecraft)){onClose();return;}
        waiting=true;waitingSince=age;
        submitted=choice;
        ClientPlayNetworking.send(new FolkTalk.Reply(page.offer(),choice));
    }
    private void walk(){if(!waiting && live())WalkingTalk.tuck(this);}
    private void claim(ReplyFocus.Mode mode){
        var mouse=minecraft.mouseHandler;
        var window=minecraft.getWindow();
        input.claim(mode,mouse.getScaledXPos(window),mouse.getScaledYPos(window));
    }
    @Override public boolean keyReleased(KeyEvent event){
        keys.release(event.key());
        return super.keyReleased(event);
    }
    @Override public boolean keyPressed(KeyEvent event){
        if(keys.repeat(event,live()))return true;
        int key=event.key(),index=key-InputConstants.KEY_1;
        if(key==InputConstants.KEY_UP || key==InputConstants.KEY_DOWN || key==InputConstants.KEY_LEFT
                || key==InputConstants.KEY_RIGHT || key==InputConstants.KEY_TAB){
            claim(ReplyFocus.Mode.KEYS);
        }
        if(index>=0 && index<6){
            if(live())reply(index);
            else if(view==View.SETTINGS && index<3)adjust(index);
            return true;
        }
        if(key==InputConstants.KEY_ESCAPE){onClose();return true;}
        if(key==InputConstants.KEY_L){change(view==View.LOG?View.LIVE:View.LOG);return true;}
        if(key==InputConstants.KEY_BACKSPACE && !live()){change(View.LIVE);return true;}
        if(WalkingTalk.matches(event)){walk();return true;}
        if(getFocused()==null && replies.length!=0 && (key==InputConstants.KEY_DOWN || key==InputConstants.KEY_UP)){
            setInitialFocus(replies[key==InputConstants.KEY_DOWN?0:replies.length-1]);
            return true;
        }
        if(key==InputConstants.KEY_PAGEDOWN || key==InputConstants.KEY_PAGEUP || key==InputConstants.KEY_SPACE)
            claim(ReplyFocus.Mode.READING);
        if(key==InputConstants.KEY_PAGEDOWN){page(1);return true;}
        if(key==InputConstants.KEY_PAGEUP){page(-1);return true;}
        if(key==InputConstants.KEY_SPACE && live()){
            if(all || SpeakingPace.letters(openFor)>=pageLength())page(1);else all=true;
            return true;
        }
        return super.keyPressed(event);
    }
    @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){
        if(box.pages() && dy!=0){input.claim(ReplyFocus.Mode.READING,mx,my);page(dy>0?-1:1);return true;}
        return super.mouseScrolled(mx,my,dx,dy);
    }
    private boolean interrupted(Minecraft mc){
        return mc.player==null || mc.level==null || !mc.player.isAlive() || mc.player.isSpectator() ||
            speaker.isRemoved() || !speaker.isAlive() || speaker.level()!=mc.level || mc.player.hurtTime>0 ||
            speaker.hurtTime>speakerHurt || speaker.distanceToSqr(mc.player)>36;
    }
    boolean expired(Minecraft mc){
        if(interrupted(mc))return true;
        speakerHurt=speaker.hurtTime;
        return ++age>=FolkTalk.TIMEOUT-5 || waiting && age-waitingSince>186;
    }
    int panelHeight(){return box.height();}
    int panelTop(){return top;}
    /** Vanilla draws subtitles over an in-game screen. Keep their
     * right-aligned stack above the answers if they intersect. */
    public int subtitleLift(int boxLeft){
        return box==null?0:SpellHud.subtitleLift(height,boxLeft,left+box.width(),top);
    }
    int lineIndex(){return offset;}
    int readingStart(){return bookmark;}
    /** Whether the current page includes a position in the unwrapped text. */
    public boolean displays(int mark){return passage.marks[offset]<=mark && mark<passage.marks[end];}
    void resumeAt(int mark){bookmark=mark;}
    Component words(){return script.words();}
    public Component speakingName(){return script.name();}
    public boolean reading(LivingEntity actor,String sentence){
        return live() && preview<0 && script.turns().stream().anyMatch(turn->turn.actor().equals(actor.getUUID())
            && dev.wildercord.folk.SpokenPage.includes(turn.words().getString(),sentence));
    }
    public long offer(){return page.offer();}
    boolean revoked(ConversationEnd end){
        return minecraft.player!=null && end.matches(minecraft.player.getUUID(),speaker.getUUID(),speaker.getId(),page.offer());
    }
    /** Selectable responses on this turn, excluding navigation and settings. */
    public int answerCount(){return live()?page.answers().size():0;}
    int speakerId(){return speaker.getId();}
    boolean abbreviated(int i){return !previews.get(i).isEmpty();}
    int focusedAnswer(){
        for(int i=0;i<replies.length;i++)if(replies[i].isFocused())return i;
        return -1;
    }
    int showingReply(){return preview;}
    private int pageLength(){return passage.starts[end]-passage.starts[offset];}
    @Override public void tick(){
        if(expired(minecraft)){onClose();return;}
        if(preview>=0 || waiting || minecraft.gui.overlay()!=null)return;
        openFor++;
        if(live() && SpeakingPace.auto && box.pages() && !all && openFor>ReadingClock.dwell(pageLength(),SpeakingPace.rate()) &&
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
        keys.clear();
        if(!WalkingTalk.holding(this))finish();
        super.removed();
    }
    @Override public Component getNarrationMessage(){
        if(!live())return text(view==View.LOG?"history":"settings").copy()
            .append(". ").append(passage.narration(offset,end));
        var narration=script.name().copy().append(". ").append(script.place()).append(". ").append(script.words());
        for(var meter:meters)narration.append(". ").append(meter.name).append(" ").append(meter.value);
        return narration;
    }

    private void measureMeters(){
        var names=new Component[4];
        var values=new Component[4];
        int[] widths=new int[4],digits=new int[4],amounts=new int[4];
        for(int i=0;i<4;i++){
            amounts[i]=(page.meters()>>(i*7))&127;
            names[i]=Component.translatable("sect.wildercord.bar."+LABELS[i]);
            values[i]=Component.literal(Integer.toString(amounts[i]));
            widths[i]=(int)Math.ceil(font.width(names[i])*fontSize);
            digits[i]=(int)Math.ceil(font.width(values[i])*fontSize);
        }
        var slots=DialogueSize.meters(box.textWidth(),widths,digits);
        for(int i=0;i<4;i++)meters.add(new Meter(names[i],values[i],amounts[i],slots.get(i)));
    }
    boolean readableMeters(){
        return meters.size()==4 && meters.stream().allMatch(m->font.width(m.name)*fontSize<=m.slot.label());
    }
    private void bars(GuiGraphicsExtractor g,int x,int y,int mx,int my){
        for(int i=0;i<meters.size();i++){
            var m=meters.get(i);
            var at=m.slot;
            label(g,m.name,x+at.x(),y,at.label(),JADE,mx,my);
            draw(g,m.value.getVisualOrderText(),x+at.valueX(),y,LETTER);
            int begin=x+at.barStart(),stop=x+at.barEnd(),max=i==0?20:100;
            int bar=at.below()?y+box.meter()-3:y+3;
            int bottom=at.below()?bar+2:bar+3;
            g.fill(begin,bar,stop,bottom,0xFF091719);
            g.fill(begin,bar,begin+Math.min(stop-begin,(stop-begin)*m.amount/max),bottom,COLORS[i]);
        }
    }
    /** If a translation is wider than the entire row, let focus reveal
     * the full response in the existing reading area. No tooltip over
     * the actor, moving buttons or extra click to select an answer. */
    private boolean preview(GuiGraphicsExtractor g,int mx,int my){
        int index=-1;
        var mode=input.at(mx,my);
        if(mode==ReplyFocus.Mode.READING){preview=-1;return false;}
        if(mode==ReplyFocus.Mode.KEYS)index=focusedAnswer();
        else for(int i=0;i<replies.length;i++)if(replies[i].isMouseOver(mx,my)){index=i;break;}
        if(index>=0 && !abbreviated(index))index=-1;
        if(index!=preview){
            preview=index;
            replyClock.begin(0);
            if(index>=0)replyStarts=SpeakingPace.starts(previews.get(index));
        }
        if(preview<0)return false;
        var full=previews.get(preview);
        int n=box.previewRows();
        int first=replyClock.show(replyStarts,n,minecraft.gui.hud.getGuiTicks(),SpeakingPace.rate());
        for(int i=first;i<Math.min(full.size(),first+n);i++)
            draw(g,full.get(i),left+7,top+box.header()+1+(i-first)*box.step(),LETTER);
        return true;
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        int x=left,y=top,right=left+box.width(),bottom=top+box.height();
        g.fill(x,y,right,bottom,contrast?0xFA070D11:0xD5091820);
        g.fill(x,y,right,y+box.header()-1,0xBD0A171D);
        g.outline(x,y,box.width(),box.height(),contrast?SILK:0xFF8E754F);
        for(int i:new int[]{x,right-9})for(int j:new int[]{y,bottom-2})g.fill(i,j,i+9,j+2,BRASS);
        int space=headerEnd-x-9;
        var who=live()?script.name():view==View.LOG?text("history"):text("settings");
        int head=label(g,who,x+7,y+4,Math.min(space,Math.max(space*2/3,space-85)),SILK,mx,my);
        int from=x+head+13;
        if(headerEnd-from>12){
            g.fill(from-3,y+4,from-2,y+box.header()-4,0xFF86754F);
            label(g,live()?script.place():page.place(),from+2,y+4,headerEnd-from-2,JADE,mx,my);
        }
        if(!preview(g,mx,my))words(g,x,y,mx,my);
        super.extractRenderState(g,mx,my,partial);
    }
    private void words(GuiGraphicsExtractor g,int x,int y,int mx,int my){
        int visible=all || !live()?Integer.MAX_VALUE:SpeakingPace.letters(openFor);
        var starts=passage.starts;
        var lines=passage.lines;
        for(int i=offset;i<end;i++){
            int remain=visible-(starts[i]-starts[offset]);
            if(remain<=0)break;
            var line=lines.get(i);
            draw(g,remain>=starts[i+1]-starts[i]?line:SpeakingPace.first(line,remain),
                x+7,y+box.header()+1+(i-offset)*box.step(),LETTER);
        }
        if(box.pages()){
            int base=x+7,span=box.textWidth()-34,at=y+box.header()+box.step()*box.lines();
            g.fill(base,at,base+span,at+1,0x885C797A);
            g.fill(base+span*offset/lines.size(),at,base+span*end/lines.size(),at+1,BRASS);
        }
        if(box.meter()>0)bars(g,x+7,y+box.header()+box.step()*box.lines()+2,mx,my);
    }
}
