package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.MarinerRoute;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Both pages use the same hand-painted 56 and 28 pixel roundels. */
public final class ChartMedals {
    private ChartMedals(){}
    private static final Identifier SHEET=Wildercord.id("textures/gui/city_medals.png");
    static final Identifier LACQUER=Wildercord.id("textures/gui/city_pennants.png");
    static int x(int i){return 305+28*(i%8);}
    static int y(int i){return i<8?213:249;}
    static int radius(int i){return 13;}

    public static void sign(GuiGraphicsExtractor g,int i,int x,int y,int size){
        g.blit(RenderPipelines.GUI_TEXTURED,LACQUER,x,y,i*size,size==56?0:56,size,size,448,160);
    }
    static void small(GuiGraphicsExtractor g,int i,int x,int y){
        g.blit(RenderPipelines.GUI_TEXTURED,LACQUER,x-13,y+5,i*36,56,26,26,36,36,448,160);
    }
    private static final Identifier ALBUM=Wildercord.id("textures/gui/city_wild.png");
    static void portrait(GuiGraphicsExtractor g,int i,int x,int y,int n){
        g.blit(RenderPipelines.GUI_TEXTURED,ALBUM,x,y,i*n,n==64?0:64,n,n,384,100);
    }
    public static void ticket(GuiGraphicsExtractor g,MarinerRoute route,int size){
        if(route==MarinerRoute.WILD){
            int tile=size>36?64:36;
            g.pose().scale(size/(float)tile,size/(float)tile);
            portrait(g,0,0,0,tile);
            return;
        }
        int sign=MarinerRoute.STREET.indexOf(route);
        int n=size>28?56:sign>=0?36:28;
        g.pose().scale(size/(float)n,size/(float)n);
        if(sign>=0)sign(g,sign,0,0,n);
        else print(g,route.ordinal(),0,0,n==56);
    }

    public static void print(GuiGraphicsExtractor g,int id,int x,int y,boolean large){
        int n=large?56:28;
        int v=(large?0:224)+(id/4)*n;
        g.blit(RenderPipelines.GUI_TEXTURED,SHEET,x,y,(id%4)*n,v,n,n,224,336);
    }
}
