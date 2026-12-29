package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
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
    static void register(){
        SpeakingPace.load();
        answer=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wildercord.conversation",InputConstants.KEY_APOSTROPHE,
            KeyMapping.Category.register(Wildercord.id("conversation"))));
        ClientTickEvents.END_CLIENT_TICK.register(WalkingTalk::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((h,mc)->{
            held=null;
            SpeakingPace.clear();
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,Wildercord.id("on_the_way"),WalkingTalk::draw);
    }
    static boolean holding(ConversationScreen b){return b==held;}
    static Component key(){return answer.getTranslatedKeyMessage();}
    static boolean bound(){return !answer.isUnbound();}
    static boolean matches(net.minecraft.client.input.KeyEvent k){return answer.matches(k);}
    static void tuck(ConversationScreen book){
        if(!bound())return;
        held=book;
        Minecraft.getInstance().gui.setScreen(null);
    }
    static void clear(){
        var book=held;
        held=null;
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
            held=null;
            mc.gui.setScreen(book);
        }
    }
    private static void draw(GuiGraphicsExtractor g,DeltaTracker delta){
        if(held==null)return;
        var mc=Minecraft.getInstance();
        if(mc.gui.screen()!=null || mc.player==null || mc.gui.hud.isHidden())return;
        var font=mc.font;
        var tip=text("follow",key()).getString();
        int w=Math.min(g.guiWidth()-22,384);
        var lines=font.split(held.words(),w-14);
        int n=Math.min(2,lines.size());
        int x=(g.guiWidth()-w)/2,y=g.guiHeight()-66-n*10;
        g.fill(x,y,x+w,y+17+n*10,0xCB07161A);
        g.fill(x,y,x+2,y+17+n*10,0xFFE7A651);
        int label=Math.min(w/2,font.width(tip));
        g.text(font,font.plainSubstrByWidth(held.getTitle().getString(),w-24-label),x+7,y+4,0xFFFFD797,false);
        g.text(font,font.plainSubstrByWidth(tip,label),x+w-7-label,y+4,0xFFB1F5E5,false);
        int first=lines.size()<=n?0:Math.min(lines.size()-n,(held.walkAge()/84)%lines.size());
        for(int i=0;i<n;i++)g.text(font,lines.get(first+i),x+7,y+15+i*10,0xFFFBF1DD,false);
    }
}
