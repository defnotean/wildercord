package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.GlassRoad;
import dev.wildercord.world.sites.oathhold.OwlCompass;
import dev.wildercord.world.sites.oathhold.SeventhPane;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import static java.lang.Math.*;

/** A hand-bound travelling copy of the reading room. The decoration
 * and eight scenes are painted at the book's native pixel size. Seals,
 * a turning page and the traced school belong to this copy alone. */
public final class OwlBook extends Screen {
    private static final Identifier PRINT=Wildercord.id("textures/gui/owl_atlas.png");
    private static final int W=418,H=236,INK=0xff321027,RED=0xff98192c,GREEN=0xff14634c,
        NAVY=0xff142953,PAPER=0xffffebac,GOLD=0xffffce50,WHITE=0xfffff3cc;
    private static final int[] X={114,164,182,164,114,64,44,64},Y={48,71,113,159,183,159,113,71};
    private final OwlCompass.Spread page;
    private final Button[] seals=new Button[8];
    private Button road,turn,close;
    private int left,top,selected,age;
    private float scale;
    private boolean gifts;

    public static void initNetwork(){
        ClientPlayNetworking.registerGlobalReceiver(OwlCompass.Spread.TYPE,(page,ctx)->{
            var client=ctx.client();
            if(client.player!=null && (client.gui.screen()==null || client.gui.screen() instanceof OwlBook)
                && page.witnesses().size()==8)client.gui.setScreen(new OwlBook(page));
        });
    }
    private OwlBook(OwlCompass.Spread page){
        super(Component.literal("The Seventh Pane"));
        this.page=page;
        selected=floorMod(page.selection(),8);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}
    public int selection(){return selected;}
    public int lit(){return SeventhPane.lamps(page.ink());}
    public boolean showingGifts(){return gifts;}
    public boolean listening(int i){return !page.witnesses().get(i).isEmpty();}
    @Override public void tick(){age++;if(age>2370 || minecraft.player==null || !minecraft.player.isAlive())onClose();}

    @Override protected void init(){
        float fit=min((width-4F)/W,(height-4F)/H);
        scale=fit<1?fit:fit>=2?2:fit>=1.5?1.5F:1;
        left=(width-round(W*scale))/2;
        top=(height-round(H*scale))/2;
        for(int j=0;j<8;j++){
            int i=j;
            seals[i]=area(GlassRoad.ROUTES.get(i).title,X[i]-19,Y[i]-19,39,39,()->choose(i));
        }
        road=area("Trace a school",228,153,83,21,()->send(selected));
        turn=area("Read about keepsakes",228,178,83,21,()->flip());
        close=area("Close the book",395,99,20,28,this::onClose);
        area("Previous road",2,99,19,28,()->choose(selected-1));
        rename();
    }
    private Button area(String label,int x,int y,int w,int h,Runnable action){
        return addRenderableWidget(new Button(left+round(scale*x),top+round(scale*y),
                max(1,round(scale*w)),max(1,round(scale*h)),Component.literal(label),b->action.run(),s->s.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){}
        });
    }
    private boolean marked(){return page.mark()==selected;}
    private void rename(){
        turn.setMessage(Component.literal(gifts?"Read the page":"See keepsakes"));
        road.setMessage(Component.literal(marked()?"Fold the route":"Trace a school"));
    }
    private void choose(int index){
        selected=floorMod(index,8);
        rename();
        setFocused(seals[selected]);
    }
    private void flip(){gifts=!gifts;rename();}
    private void send(int index){
        ClientPlayNetworking.send(new OwlCompass.Trace(page.offer(),index==page.mark()?-1:index));
        onClose();
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy==0)return false;
        choose(selected+(dy>0?-1:1));
        return true;
    }
    @Override public boolean keyPressed(KeyEvent event){
        int code=event.key();
        if(code>=InputConstants.KEY_1 && code<=InputConstants.KEY_8){
            choose(code-InputConstants.KEY_1);return true;
        }
        switch(code){
            case InputConstants.KEY_LEFT,InputConstants.KEY_UP -> choose(selected-1);
            case InputConstants.KEY_RIGHT,InputConstants.KEY_DOWN -> choose(selected+1);
            case InputConstants.KEY_K -> flip();
            case InputConstants.KEY_M -> send(selected);
            case InputConstants.KEY_BACKSPACE -> send(-1);
            case InputConstants.KEY_RETURN -> {
                for(int j=0;j<8;j++)if(seals[j]==getFocused() && j==selected){send(j);return true;}
                return super.keyPressed(event);
            }
            default -> {return super.keyPressed(event);}
        }
        return true;
    }
    private void label(GuiGraphicsExtractor g,String text,int x,int y,int room,int color,float max){
        int w=font.width(text);
        float f=min(max,room/(float)max(1,w));
        var m=g.pose();
        m.pushMatrix();
        m.translate(x-round(f*w*.5F),y);
        m.scale(f,f);
        g.text(font,Component.literal(text),0,0,color,false);
        m.popMatrix();
    }
    private void action(GuiGraphicsExtractor g,Button key,int y,String label,int i){
        boolean glow=key.isHoveredOrFocused();
        g.blit(RenderPipelines.GUI_TEXTURED,PRINT,228,y,i*87,glow?329:304,83,21,512,512);
        label(g,label,269,y+7,65,glow?WHITE:PAPER,1);
    }
    private void seal(GuiGraphicsExtractor g,int i){
        int field=1<<i;
        boolean lit=(lit()&field)!=0,ready=(page.ready()&field)!=0;
        boolean pick=selected==i,hover=seals[i].isHoveredOrFocused();
        int x=X[i],y=Y[i];
        if(pick || hover){
            int sheet=pick?(age%66<49?0:2):1;
            g.blit(RenderPipelines.GUI_TEXTURED,PRINT,x-25,y-25,2+56*sheet,245,51,51,512,512);
        }
        if(lit || ready || page.mark()==i){
            int kind=lit?1:ready?0:2;
            int rise=ready && !lit?round(1.24F*(float)sin(age*.189)):0;
            g.blit(RenderPipelines.GUI_TEXTURED,PRINT,x+6,y+4+rise,188+kind*26,255,21,21,512,512);
        }
    }
    private void note(GuiGraphicsExtractor g,String text){
        var words=font.split(Component.literal(text),151);
        float f=min(1,68F/max(1,words.size()*10));
        var m=g.pose();
        m.pushMatrix();
        m.translate(230,66);
        m.scale(f,f);
        int row=0;
        for(var line:words)g.text(font,line,0,row++*10,INK,false);
        m.popMatrix();
    }
    private void page(GuiGraphicsExtractor g){
        var path=GlassRoad.ROUTES.get(selected);
        boolean lit=(lit()&path.bit)!=0,ready=(page.ready()&path.bit)!=0;
        label(g,path.title,312,29,133,RED,1.37F);
        label(g,path.schools,306,44,151,NAVY,1);
        String line=lit?"A letter from Hester":ready?"Ready at the owl":"A page in the margin";
        String name=page.witnesses().get(selected);
        label(g,gifts?"One keepsake or a student's story":line,306,55,156,lit?GREEN:RED,1);
        if(gifts){
            int i=0;
            for(var item:path.tokens){
                boolean earned=item.earned(page.gifts());
                int y=69+11*i++;
                int color=earned?GREEN:INK;
                g.fill(230,y+2,234,y+6,0xff000000|item.rgb);
                String text=Postbag.name(item).getString();
                label(g,text,299,y,122,color,1);
                if(earned)label(g,"Got it",372,y,25,GREEN,.93F);
            }
        }else note(g,lit?path.letter:path.intro);
        String report=!name.isEmpty()?"Heard from "+name:lit?"Lamp lit":ready?"Touch the map to light":"Ask a disciple";
        label(g,report,289,132,119,lit?GREEN:RED,1);
        label(g,SeventhPane.count(page.ink())+" / 8 lamps",269,143,82,NAVY,1);
        action(g,road,153,marked()?"Fold [M]":"Trace [M]",marked()?2:0);
        action(g,turn,178,gifts?"Page [K]":"Gifts [K]",1);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        var m=g.pose();
        m.pushMatrix();
        m.translate(left,top);
        m.scale(scale,scale);
        g.blit(RenderPipelines.GUI_TEXTURED,PRINT,0,0,0,0,W,H,512,512);
        for(int i=0;i<8;i++)seal(g,i);
        if(age%118>113){
            for(int i=0;i<2;i++)g.blit(RenderPipelines.GUI_TEXTURED,PRINT,100+i*10,102,16+i*19,367,18,11,512,512);
        }
        if(close.isHoveredOrFocused())label(g,"x",405,109,12,WHITE,1.45F);
        page(g);
        m.popMatrix();
        super.extractRenderState(g,mx,my,partial);
    }
}
