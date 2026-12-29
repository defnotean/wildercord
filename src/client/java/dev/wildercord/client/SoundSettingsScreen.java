package dev.wildercord.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Uses ordinary focusable buttons so keyboard users have the same
 * settings, reset and return path as mouse users. */
public final class SoundSettingsScreen extends Screen implements CordEditorParent {
    private static final String KEY="screen.wildercord.mix.";
    private final Screen parent;
    private int y;
    public SoundSettingsScreen(Screen parent) {
        super(Component.translatable(KEY+"title"));
        this.parent=parent;
    }
    @Override public Screen cordEditorParent(){return parent;}
    @Override public void onClose(){minecraft.gui.setScreen(parent);}

    private Component caption(HouseMix.Channel c) {
        return Component.translatable(KEY+"level", Component.translatable(KEY+c.key()),HouseMix.current.get(c));
    }
    @Override protected void init(){
        int w=Math.min(196,(width-34)/2), step=Math.clamp((height-62)/6,22,29), x=(width-2*w-10)/2;
        y=Math.max(32,(height-6*step)/2);
        for (var c : HouseMix.Channel.values()) {
            int i=c.ordinal();
            addRenderableWidget(Button.builder(caption(c),b->{
                int current=HouseMix.current.get(c);
                HouseMix.current.set(c,current<=0?100:Math.max(0,current-10));
                HouseMix.save();
                b.setMessage(caption(c));
            }).bounds(x+i%2*(w+10),y+(i/2)*step,w,20)
                .tooltip(Tooltip.create(Component.translatable(KEY+c.key()+".tip"))).build());
        }
        int bottom=y+step*4+3;
        addRenderableWidget(Button.builder(soft(),b->{
            HouseMix.current.soft=!HouseMix.current.soft;
            HouseMix.save();
            b.setMessage(soft());
        }).bounds(x,bottom,w,20).tooltip(Tooltip.create(Component.translatable(KEY+"soft.tip"))).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY+"default"),b->{
            HouseMix.current=new HouseMix.Levels();
            HouseMix.save();
            rebuildWidgets();
        }).bounds(x+w+10,bottom,w,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b->onClose())
            .bounds((width-w)/2,bottom+step,w,20).build());
    }
    private Component soft(){return Component.translatable(KEY+(HouseMix.current.soft?"soft.on":"soft.off"));}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial) {
        super.extractRenderState(g,mouseX,mouseY,partial);
        g.centeredText(font,title,width/2,y-28,0xFFE8C46A);
        g.centeredText(font,Component.translatable(KEY+"hint"),width/2,y-15,0xFFC9D8CF);
    }
}
