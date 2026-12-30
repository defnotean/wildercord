package dev.wildercord.client;

import dev.wildercord.aura.Crossroads;
import dev.wildercord.aura.Lineage;
import dev.wildercord.aura.Spars;
import dev.wildercord.cast.ExciseState;
import dev.wildercord.cast.LessonPackState;
import dev.wildercord.cast.RelayState;
import dev.wildercord.cast.ReweaveState;
import dev.wildercord.client.fx.MagicQuality;
import net.minecraft.client.Minecraft;
import static java.lang.Math.*;

/** Free space for walk-and-talk captions. A measured right edge, an
 * exclusive bottom, and the top and bottom of the protected aim strip.
 * SpellHud starts the frame. Vanilla draws its subtitles next, then
 * the neighbourhood caption, then the held conversation. */
public record ReadingArea(int width,int bottom,int above,int below) {
    private static int panelLeft,panelTop=-1,subLeft=Integer.MAX_VALUE,subTop=Integer.MAX_VALUE,subBottom=-1;

    static void reset(){
        panelTop=subBottom=-1;
        subLeft=subTop=Integer.MAX_VALUE;
    }
    static void panel(int x,int y){
        panelLeft=panelTop<0?x:min(panelLeft,x);
        panelTop=panelTop<0?y:min(panelTop,y);
    }
    public static void subtitle(int x,int y){
        subLeft=min(subLeft,x);
        subTop=min(subTop,y-5);
        subBottom=max(subBottom,y+5);
    }
    static int subtitleBottom(){return subBottom;}
    static int panelTop(){return panelTop;}
    static int panelLeft(){return panelLeft;}

    /** Keep the full width if both displays are below the words. If
     * a long subtitle consumes most of the width, move above it rather
     * than reducing a translated warning to a few characters per row. */
    static ReadingArea fit(int width,int height,int margin,int high,int low,
                           int panelX,int panelY,int subX,int subY){
        return layout(width,height,max(76,margin),high,low,panelX,panelY,subX,subY);
    }
    private static ReadingArea layout(int width,int height,int clearance,int high,int low,
                                      int panelX,int panelY,int subX,int subY){
        int end=height-clearance;
        int right=width;
        if(panelY>=0 && panelY<end+3)right=min(right,panelX-3);
        if(subY>=0 && subY<end+3)right=min(right,subX-3);
        if(right<162){
            right=width;
            if(panelY>=0)end=min(end,panelY-3);
            if(subY>=0)end=min(end,subY-3);
        }
        return new ReadingArea(right,end,height/2-high,height/2+low);
    }

    /** A very narrow strip forced short spoken lines into three
     * sub-second pages. Prefer a whole passage over the tools when
     * there is room. Ordinary prompts can still fit beside them. */
    public ReadingArea forVoice(int screenWidth){
        if(width>=250 || width==screenWidth)return this;
        int end=bottom;
        if(panelTop>=0)end=min(end,panelTop-3);
        if(subTop>=0)end=min(end,subTop-3);
        return end<60?this:new ReadingArea(screenWidth,end,above,below);
    }

    public static ReadingArea available(Minecraft mc,int w,int h,int margin){
        return available(mc,w,h,margin,76);
    }
    static int speechSpace(float life,int armour,boolean riding,int message,int item){
        int rows=Math.clamp((int)ceil(life/20),1,128);
        int hud=52+(armour>0?10:0)+(rows-1)*max(3,12-rows);
        return riding || message>0 || item>0?max(hud,76):hud;
    }
    public static ReadingArea captions(Minecraft mc,int w,int h,int margin){
        int gap=76;
        if(mc.player!=null && mc.gui.hud instanceof dev.wildercord.client.mixin.HudMessageAccessor hud){
            var p=mc.player;
            gap=speechSpace(p.getMaxHealth()+p.getAbsorptionAmount(),p.getArmorValue(),p.isPassenger(),
                hud.wildercord$messageTime(),hud.wildercord$heldTime());
        }
        return available(mc,w,h,margin,gap);
    }
    private static ReadingArea available(Minecraft mc,int w,int h,int margin,int gap){
        int high=7,low=7;
        var player=mc.player;
        if(player!=null && mc.level!=null){
            // Preserve actual spell releases and safety prompts.
            long now=mc.level.getGameTime();
            var lesson=player.getAttached(LessonPackState.VIEW);
            var excise=player.getAttached(ExciseState.VIEW);
            var reweave=player.getAttached(ReweaveState.VIEW);
            boolean relay=player.hasAttached(RelayState.VIEW);
            if(relay)margin=max(margin,106);
            if(reweave!=null && reweave.clock(now)<reweave.expires())margin=max(margin,relay?151:106);
            if(Crossroads.standing(player) || lesson!=null && lesson.kind()!=null && lesson.clock(now)<lesson.until()
                || excise!=null && excise.clock(now)<excise.until())margin=max(margin,118);
            if(h>=340){
                var offer=player.getAttached(Spars.OFFER);
                if(AuraSocialClient.ownId()>=0 || player.hasAttached(Lineage.RITE) || Spars.bout(player)!=null
                    || offer!=null && offer.until()>now)margin=max(margin,145);
            }
            if(MagicQuality.stringIndicator==MagicQuality.StringIndicator.CROSSHAIR && StringHud.showing())
                low=StringHud.BELOW_CROSSHAIR+StringHud.GLYPH+7;
            if(!SigilTrace.glyph().isEmpty()){
                high=(int)ceil(min(w,h)*.18)+4;
                low=high+11;
            }
        }
        return layout(w,h,max(margin,gap),high,low,panelLeft,panelTop,subLeft,subTop);
    }
}
