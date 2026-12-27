package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.Whereabouts;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import static dev.wildercord.world.sites.oathhold.LampBook.*;
import static java.lang.Math.*;

/** Enamel box on the left. The folded letter can show the invitation,
 * the next step, or what to do with the gift. The brass roller below
 * opens the rules of the lighting ceremony. */
public final class RegisterScreen extends Screen {
    static final Identifier PRINT=Wildercord.id("textures/gui/lantern_register.png");
    static final int TW=480,TH=384,W=480,H=270;
    private static final int INK=0xff281028,RED=0xff961434,PINE=0xff005341,SAPPHIRE=0xff14386a,
        IVORY=0xfffff5ca,HONEY=0xffffd54e,WHITE=0xffffffff;
    private final LanternRegister.Page page;
    private final Button[] windows=new Button[COUNT];
    private Button info,step,track,close,roll,prev,next,chart;
    private int left,top,age,index,leaf;
    private float scale;
    private boolean rules;
    private int turn;
    private static final int NOTE=0,CLUE=1,GIFT=2;

    public static void initNetwork(){
        ClientPlayNetworking.registerGlobalReceiver(LanternRegister.Page.TYPE,(p,ctx)->{
            var mc=ctx.client();
            if(mc.player!=null && (mc.gui.screen()==null || mc.gui.screen() instanceof RegisterScreen)
                    && p.entries().size()==COUNT && valid(p.selected()))mc.gui.setScreen(new RegisterScreen(p));
        });
        MarinerScreen.initNetwork();
        Swallow.init();
    }
    private RegisterScreen(LanternRegister.Page page){
        super(Component.literal("The Lantern Register"));
        this.page=page;
        index=page.selected();
        leaf=entry().started() && !sealed()?CLUE:NOTE;
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}
    @Override public void tick(){if(++age>2390 || minecraft.player==null || !minecraft.player.isAlive())onClose();}
    public int selection(){return index;}
    public int face(){return rules?3:leaf;}
    public LanternRegister.Entry entry(){return page.entries().get(index);}
    private LanternStory pane(){return LanternStory.ALL.get(index);}
    private boolean sealed(){return pane().in(page.book());}
    private boolean marked(){return focus(page.book())==index;}
    private static int x(int i){return 39+43*(i%5);}
    private static int y(int i){return 41+85*(i/5);}

    private Button box(int x,int y,int w,int h,String name,Runnable act){
        return addRenderableWidget(new Button(left+round(x*scale),top+round(y*scale),
            max(1,round(w*scale)),max(1,round(h*scale)),Component.literal(name),b->act.run(),s->s.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){}
        });
    }
    @Override protected void init(){
        float fit=min((width-2F)/W,(height-2F)/H);
        scale=fit<1?fit:fit>=2?2:fit>=1.5?1.5F:1;
        left=(width-round(W*scale))/2;
        top=(height-round(H*scale))/2;
        for(int j=0;j<COUNT;j++){
            int i=j;
            var s=LanternStory.ALL.get(i);
            windows[i]=box(x(i)-21,y(i)-2,42,78,s.title+". "+page.entries().get(i).clue(),()->choose(i));
        }
        chart=box(189,20,48,19,"Map of Oathhold",()->action("map"));
        info=box(268,189,59,18,"Letter",()->show(leaf==NOTE?CLUE:NOTE));
        step=box(333,189,59,18,"Gift",()->show(leaf==GIFT?CLUE:GIFT));
        track=box(398,189,59,18,"Mark",this::send);
        close=box(447,20,21,21,"Close",this::onClose);
        prev=box(60,227,73,34,"Previous story",()->choose(index-1));
        next=box(347,227,73,34,"Next story",()->choose(index+1));
        roll=box(133,227,214,34,"How to send lanterns",this::turnKey);
        names();
    }
    private void names(){
        info.setMessage(Component.literal(rules?"Back":leaf==NOTE?"Clue":sealed()?"Reply":"Letter"));
        step.setMessage(Component.literal(rules?"Clue":leaf==GIFT?"Clue":"Gift"));
        track.setMessage(Component.literal(rules && wind(page.book())>0?
            (quiet(page.book())?"Wind on":"Wind off"):marked()?"Unmark":"Mark"));
        roll.setMessage(Component.literal(rules?"Back to the story":"How to send lanterns"));
    }
    private void choose(int i){
        index=step(0,i);
        boolean welcome=!entry().started() || sealed();
        show(welcome?NOTE:CLUE);
        setFocused(windows[index]);
    }
    private void show(int mode){
        leaf=rules?CLUE:mode;
        rules=false;
        turn=age;
        names();
    }
    private void turnKey(){rules=!rules;turn=age;names();}
    private void action(String key){
        if(minecraft.player!=null)minecraft.player.connection.sendCommand("adventurer register "+key);
        onClose();
    }
    private void send(){action(rules && wind(page.book())>0?"wind":marked()?"clear":pane().key);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy==0)return false;
        choose(index+(dy<0?1:-1));
        return true;
    }
    @Override public boolean keyPressed(KeyEvent event){
        int code=event.key();
        if(code>=InputConstants.KEY_1 && code<=InputConstants.KEY_9){choose(code-InputConstants.KEY_1);return true;}
        switch(code){
            case InputConstants.KEY_0 -> choose(9);
            case InputConstants.KEY_LEFT -> choose(index-1);
            case InputConstants.KEY_RIGHT -> choose(index+1);
            case InputConstants.KEY_UP,InputConstants.KEY_DOWN -> choose(index+5);
            case InputConstants.KEY_G -> show(leaf==GIFT?CLUE:GIFT);
            case InputConstants.KEY_L -> show(leaf==NOTE?CLUE:NOTE);
            case InputConstants.KEY_F -> turnKey();
            case InputConstants.KEY_R -> action("map");
            case InputConstants.KEY_M -> send();
            case InputConstants.KEY_BACKSPACE -> action("clear");
            case InputConstants.KEY_RETURN -> {
                if(getFocused()==windows[index] || getFocused()==null){send();return true;}
                return super.keyPressed(event);
            }
            default -> {return super.keyPressed(event);}
        }
        return true;
    }

    static void part(GuiGraphicsExtractor g,int x,int y,int u,int v,int w,int h){
        g.blit(RenderPipelines.GUI_TEXTURED,PRINT,x,y,u,v,w,h,TW,TH);
    }
    private void label(GuiGraphicsExtractor g,String text,int x,int y,int room,int color,float size){
        int w=font.width(text);
        float f=min(size,room/(float)max(1,w));
        var m=g.pose();
        m.pushMatrix();
        m.translate(x-round(f*w*.5F),y);
        m.scale(f,f);
        g.text(font,Component.literal(text),0,0,color,false);
        m.popMatrix();
    }
    private void button(GuiGraphicsExtractor g,Button key,int x,int skin){
        boolean lit=key.isHoveredOrFocused();
        part(g,x,189,61*(skin+(lit?1:0)),272,59,18);
        label(g,key.getMessage().getString(),x+29,194,45,lit?WHITE:IVORY,1);
    }
    private void window(GuiGraphicsExtractor g,int j){
        int x=x(j),y=y(j);
        boolean glow=windows[j].isHoveredOrFocused();
        boolean sent=(page.book()&1<<j)!=0;
        boolean ready=page.entries().get(j).ready();
        if(j==index || glow){
            int uv=j==index?(age%66<42?2:0):1;
            part(g,x-22,y-2,47*uv,302,45,80);
        }
        if(sent || ready || page.entries().get(j).started()){
            int which=sent?2:ready?1:0;
            part(g,x-9,y-6,147+23*which,305,19,19);
        }
        if(focus(page.book())==j)part(g,x-12,y+61,221+26*(age/4%4),305,25,20);
        if(index==j)part(g,x-5,y+75,197,309,11,11);
    }
    private String line(){
        if(rules)return "Finish a story. Mark that window. At the Lamp Bearer's fountain, touch the gold desk to send a light. Three, six and ten make the wind stronger on marked roads.";
        if(leaf==CLUE)return entry().clue();
        if(leaf==GIFT)return pane().gift;
        return sealed()?pane().reply(entry().other()):pane().invitation;
    }
    private String heading(){
        if(rules)return "How to light a window";
        if(leaf==NOTE)return sealed()?"From "+pane().writer:"An invitation";
        if(leaf==GIFT)return entry().ready()?"Yours to keep":"The keepsake";
        if(sealed())return "On your return";
        if(entry().ready())return "A letter is waiting";
        return entry().started()?"Your next step":"Where to begin";
    }
    private String foot(){
        if(rules){
            int n=wind(page.book());
            return n==0?"Reach the fountain in the inner city":quiet(page.book())?"Fair wind is off":"Fair wind "+n+"   ·   Active while guiding";
        }
        if(leaf==CLUE && page.here() && minecraft.player!=null){
            var d=entry().at().subtract(minecraft.player.blockPosition());
            int blocks=round((float)hypot(d.getX(),d.getZ()));
            return Whereabouts.heading(d.getX(),d.getZ())+"   "+blocks+"   ·   "+entry().at().toShortString();
        }
        return "/adventurer "+pane().key;
    }
    private void sheet(GuiGraphicsExtractor g){
        label(g,rules?"The Lamp Bearer":pane().title,362,30,166,INK,1.21F);
        label(g,heading(),362,113,141,RED,1);
        String text=line();
        int w=181;
        var words=font.split(Component.literal(text),w);
        if(words.size()>5)words=font.split(Component.literal(text),w+23);
        float f=min(words.size()>5?.87F:1,46F/max(1,words.size()*10));
        if(words.stream().anyMatch(a->font.width(a)>181))f=min(f,.882F);
        var m=g.pose();
        m.pushMatrix();
        m.translate(272,125+clamp((5-words.size())*2,0,5));
        m.scale(f,f);
        int i=0;
        for(var row:words)g.text(font,row,0,i++*10,INK,false);
        m.popMatrix();
        label(g,foot(),362,172,185,SAPPHIRE,1);
        button(g,info,268,3);
        button(g,step,333,1);
        button(g,track,398,marked()?1:0);
        part(g,448,21,151+22*(close.isHoveredOrFocused()?1:0),334,19,19);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        var m=g.pose();
        m.pushMatrix();
        m.translate(left,top);
        m.scale(scale,scale);
        part(g,0,0,0,0,W,H);
        label(g,"The Lantern Register",114,26,125,HONEY,1.09F);
        MarinerScreen.plate(g,189,20,170,chart.isHoveredOrFocused()?20:0,48,19);
        label(g,"Map",213,26,38,IVORY,1);
        for(int j=0;j<COUNT;j++)window(g,j);
        int w=(age+73)%268;
        if(w<138){
            int a=age/4%4;
            part(g,395-w*4/5,48+round(3*(float)sin(.08*w)),221+a*26,305,25,20);
        }
        sheet(g);
        String caption=rules?"Back to the story":number(page.book())+" / 10 lights    ·    Fountain";
        label(g,caption,240,235+max(0,4-(age-turn)),143,roll.isHoveredOrFocused()?RED:INK,1);
        if(prev.isHoveredOrFocused())label(g,"<",114,237,12,WHITE,1.4F);
        if(next.isHoveredOrFocused())label(g,">",366,237,12,WHITE,1.4F);
        m.popMatrix();
        super.extractRenderState(g,mx,my,partial);
    }
}
