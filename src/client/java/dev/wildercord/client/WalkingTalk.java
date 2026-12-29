package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.ConversationEnd;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import dev.wildercord.client.oathhold.StreetVoices;
import net.minecraft.locale.Language;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import static dev.wildercord.client.SpeakingPace.text;

/** An explicitly stowed conversation holds the same server offer.
 * Normal movement, mouse look, hotbar and use remain vanilla. Only
 * the assigned key brings choices back. No one answers for you. */
final class WalkingTalk {
    private WalkingTalk(){}
    private static KeyMapping answer;
    private static ConversationScreen held;
    private static final ReadingClock reading=new ReadingClock();
    private static int wrap;
    private static ReadingPassage passage;
    private static Language language;
    private static void release(){
        held=null;
        language=null;
        passage=null;
    }
    static void register(){
        SpeakingPace.load();
        answer=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wildercord.conversation",InputConstants.KEY_APOSTROPHE,
            KeyMapping.Category.register(Wildercord.id("conversation"))));
        ClientTickEvents.END_CLIENT_TICK.register(WalkingTalk::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((h,mc)->{
            release();
            SpeakingPace.clear();
        });
        HudElementRegistry.attachElementAfter(Wildercord.id("neighbourhood_words"),Wildercord.id("on_the_way"),WalkingTalk::draw);
    }
    static boolean holding(ConversationScreen b){return b==held;}
    static Component key(){return answer.getTranslatedKeyMessage();}
    static boolean bound(){return !answer.isUnbound();}
    static boolean matches(net.minecraft.client.input.KeyEvent k){return answer.matches(k);}
    static void tuck(ConversationScreen book){
        if(!bound())return;
        held=book;
        reading.begin(book.readingStart());
        language=null;
        Minecraft.getInstance().gui.setScreen(null);
    }
    static void revoke(ConversationEnd end){
        if(held!=null && held.revoked(end))release();
    }
    static void clear(){
        var book=held;
        release();
        if(book!=null)book.finish();
    }
    private static void tick(Minecraft mc){
        boolean clicked=false;
        while(answer.consumeClick())clicked=true;
        if(held==null)return;
        if(held.expired(mc) || mc.gui.screen()!=null){
            clear();
        }else if(clicked){
            var book=held;
            book.resumeAt(reading.anchor());
            release();
            mc.gui.setScreen(book);
        }
    }
    private static void draw(GuiGraphicsExtractor g,DeltaTracker delta){
        if(held==null)return;
        var mc=Minecraft.getInstance();
        if(mc.gui.screen()!=null || mc.gui.overlay()!=null || mc.player==null || mc.gui.hud.isHidden())return;
        var font=mc.font;
        float scale=SpeakingPace.large?1.25F:1;
        var area=StreetVoices.walkingArea(mc,g.guiWidth(),g.guiHeight());
        int w=Math.min((int)((area.width()-22)/scale),384);
        if(w<96)return;
        if(wrap!=w-14 || language!=Language.getInstance()){
            language=Language.getInstance();
            wrap=w-14;
            passage=new ReadingPassage(font,List.of(held.words()),wrap);
        }
        var lines=passage.lines;
        int edge=area.bottom();
        int rows=DialogueSize.walkingRows(area,scale,StreetVoices.captioning(held.speakerId()),lines.size());
        if(rows<0)return;
        int h=17+rows*10;
        var tip=text("follow",key());
        // Even a long translated instruction must retain the binding.
        if(font.width(tip)>w/2)tip=key();
        int label=Math.min(w/2,font.width(tip));
        g.pose().pushMatrix();
        g.pose().translate((area.width()-w*scale)/2,edge-(float)Math.ceil(h*scale));
        g.pose().scale(scale,scale);
        g.fill(0,0,w,h,mc.options.highContrast().get()?0xFA070D11:0xDA07161A);
        g.fill(0,0,2,h,0xFFE7A651);
        g.text(font,language.getVisualOrder(font.substrByWidth(held.speakingName(),w-24-label)),7,4,0xFFFFD797,false);
        g.text(font,language.getVisualOrder(font.substrByWidth(tip,label)),w-7-label,4,0xFFB1F5E5,false);
        if(rows>0){
            int first=reading.show(passage.starts,passage.marks,rows,mc.gui.hud.getGuiTicks(),SpeakingPace.rate());
            for(int i=0;i<rows && first+i<lines.size();i++)
                g.text(font,lines.get(first+i),7,15+i*10,0xFFFBF1DD,false);
        }
        g.pose().popMatrix();
    }
}
