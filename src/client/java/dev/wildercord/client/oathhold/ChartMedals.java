package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Both pages use the same hand-painted 56 and 28 pixel roundels. */
public final class ChartMedals {
    private ChartMedals(){}
    private static final Identifier SHEET=Wildercord.id("textures/gui/city_medals.png");
    static int x(int i){return i<7?307+32*i:305+28*(i-7);}
    static int y(int i){return i<7?213:249;}
    static int radius(int i){return i<7?15:13;}

    public static void print(GuiGraphicsExtractor g,int id,int x,int y,boolean large){
        int n=large?56:28;
        int v=(large?0:224)+(id/4)*n;
        g.blit(RenderPipelines.GUI_TEXTURED,SHEET,x,y,(id%4)*n,v,n,n,224,336);
    }
}
