package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.GardenShade;
import dev.wildercord.world.sites.oathhold.GardenStreet;
import dev.wildercord.world.sites.oathhold.Gardener;
import dev.wildercord.world.sites.oathhold.Herbarium;
import dev.wildercord.world.sites.oathhold.Playbill;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import static java.lang.Math.*;


/** Left page is a collection of pressed flowers, right page is the
 * street and the voices the owner heard there. Navigation has no
 * gameplay effect until a server command succeeds. */
public final class GardenBook extends Screen {
    private static final Identifier PRINT=Wildercord.id("textures/gui/returning_gardens.png");
    private static final int W=492,H=246,INK=0xff421a27,RED=0xff8c1a28,GREEN=0xff075643,
        NAVY=0xff142953,PAPER=0xffffebac,GOLD=0xffffce50,WHITE=0xffffffea;
    private final Herbarium.Leaf page;
    private final Button[] flowers=new Button[8],actions=new Button[3];
    private final List<Gardener> heard;
    private List<Gardener> neighbours;
    private int left,top,selected,age,speaker;
    private float scale;
    private boolean stories;
    private Button close;

    public static void initNetwork(){
        ClientPlayNetworking.registerGlobalReceiver(Herbarium.Leaf.TYPE,(page,ctx)->{
            var client=ctx.client();
            if(client.player!=null && (client.gui.screen()==null || client.gui.screen() instanceof GardenBook)
                && page.names().size()==8)client.gui.setScreen(new GardenBook(page));
        });
    }
    private GardenBook(Herbarium.Leaf page){
        super(Component.literal("The Returning Gardens"));
        this.page=page;
        heard=page.people().stream().map(Gardener::get).filter(java.util.Objects::nonNull).toList();
        selected=floorMod(page.chosen(),8);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}
    @Override public void tick(){age++;if(age>2370 || minecraft.player==null || !minecraft.player.isAlive())onClose();}
    public GardenStreet street(){return GardenStreet.ALL.get(selected);}
    public String voice(){return stories && !neighbours.isEmpty()?neighbours.get(speaker).name():"";}
    public int stage(){
        var a=street();
        int v=state(page.seeds(),a);
        return bloom(v)?4:roots(v)?3:water(page.seeds(),a)?2:v!=0?1:0;
    }
    public String witness(){return page.names().get(street().index());}
    private boolean marked(){var b=Herbarium.bed(page.pin());return b!=null && b.street()==street();}
    private boolean worn(){return GardenShade.street(GardenShade.stem(minecraft.player))==street();}
    private boolean atlas(){return (page.flags()&Herbarium.ATLAS)!=0;}
    private boolean inside(){return Playbill.watching(minecraft.player)!=null;}
    private static int x(int i){return 75+i%2*100;}
    private static int y(int i){return 41+i/2*51;}

    @Override protected void init(){
        float fit=min((width-4F)/W,(height-4F)/H);
        scale=fit<1?fit:fit>=2?2:fit>=1.5?1.5F:1;
        left=(width-round(W*scale))/2;
        top=(height-round(H*scale))/2;
        for(int j=0;j<8;j++){
            int i=j;
            var a=GardenStreet.ALL.get(i);
            flowers[i]=area(a.name+"  "+(i+1),x(i)-48,y(i)-24,96,48,()->choose(i));
        }
        for(int j=0;j<3;j++){
            int i=j;
            actions[i]=area("",266+68*i,199,63,18,()->press(i));
        }
        close=area("Close the book",475,107,16,28,this::onClose);
        rename();
    }
    private Button area(String label,int x,int y,int w,int h,Runnable action){
        return addRenderableWidget(new Button(left+round(scale*x),top+round(scale*y),
                max(1,round(scale*w)),max(1,round(scale*h)),Component.literal(label),b->action.run(),s->s.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){}
        });
    }
    private void rename(){
        neighbours=heard.stream().filter(f->f.bed().street()==street()).toList();
        speaker=floorMod(speaker,max(1,neighbours.size()));
        for(int i=0;i<3;i++){
            actions[i].setMessage(Component.literal(name(i)));
            actions[i].active=available(i);
        }
    }
    private boolean available(int i){
        if(i==1)return true;
        if(stories)return neighbours.size()>1;
        if(i==0)return marked() || inside();
        return true;
    }
    private String name(int i){
        if(stories)return i==1?"Back":i==0?"Earlier":"Later";
        if(i==0)return marked()?"Fold":inside()?"Find":"In city";
        if(i==1)return "Voices";
        if(stage()<4)return atlas()?"Atlas":"Glass";
        return worn()?"Hide":"Wear";
    }
    private void send(String command){
        onClose();
        if(minecraft.player!=null)minecraft.player.connection.sendCommand("adventurer "+command);
    }
    private void choose(int i){
        selected=floorMod(i,8);stories=false;speaker=0;
        rename();
        setFocused(flowers[selected]);
    }
    private void press(int i){
        if(!available(i))return;
        if(i==1){stories=!stories;speaker=0;rename();return;}
        if(stories){
            speaker=floorMod(speaker+(i==0?1:-1),neighbours.size());return;
        }
        var a=street();
        if(i==0)send(marked()?"garden clear":"garden find "+a.key());
        else if(stage()==4)send(worn()?"garden hide":"garden wear "+a.key());
        else if(atlas())send("garden school "+a.key());
        else send("glass");
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy==0)return false;
        if(stories && neighbours.size()>1)press(dy>0?2:0);
        else choose(selected+(dy>0?-1:1));
        return true;
    }
    @Override public boolean keyPressed(KeyEvent event){
        int k=event.key();
        if(k>=InputConstants.KEY_1 && k<=InputConstants.KEY_8){
            choose(k-InputConstants.KEY_1);return true;
        }
        switch(k){
            case InputConstants.KEY_LEFT -> {if(stories)press(0);else choose(selected-1);}
            case InputConstants.KEY_RIGHT -> {if(stories)press(2);else choose(selected+1);}
            case InputConstants.KEY_UP -> choose(selected-2);
            case InputConstants.KEY_DOWN -> choose(selected+2);
            case InputConstants.KEY_V -> press(1);
            case InputConstants.KEY_M -> press(0);
            case InputConstants.KEY_BACKSPACE -> {if(stories)press(1);else onClose();}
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

    private void art(GuiGraphicsExtractor g,int x,int y,int u,int v,int w,int h){
        g.blit(RenderPipelines.GUI_TEXTURED,PRINT,x,y,u,v,w,h,512,352);
    }
    private void flower(GuiGraphicsExtractor g,int i){
        int x=x(i),y=y(i);
        var a=GardenStreet.ALL.get(i);
        boolean current=i==selected;
        if(current || flowers[i].isHoveredOrFocused())art(g,x-48,y-24,current?0:98,250,97,49);
        int k=state(page.seeds(),a);
        int phase=bloom(k)?4:roots(k)?3:water(page.seeds(),a)?2:k!=0?1:0;
        if(phase!=0)art(g,x-40,y+3,16*phase,325,15,15);
        if(current || a==GardenShade.street(GardenShade.stem(minecraft.player))){
            int u=79+22*abs((age/3)%4-2);
            int dx=round(2.1F*(float)sin(.17*age)),dy=round(3F*(float)cos(.132*age));
            art(g,x+19+dx,y-17+dy,u,322,21,19);
        }
    }
    private void line(GuiGraphicsExtractor g,String t,int y,int c){label(g,t,366,y,187,c,1);}
    private void voices(GuiGraphicsExtractor g){
        if(neighbours.isEmpty()){
            line(g,"No voices here yet",126,RED);
            line(g,"Meet the two neighbours by",143,INK);
            line(g,"the well and the gold pot.",155,INK);
            line(g,"I'll write down what they tell you.",173,GREEN);
            line(g,aCount(),187,NAVY);
            return;
        }
        var f=neighbours.get(speaker);
        label(g,f.name(),366,124,184,RED,1.2F);
        var words=font.split(Component.literal("“"+f.story()+"”"),184);
        float factor=min(1F,44F/(10*max(1,words.size())));
        var m=g.pose();
        m.pushMatrix();
        m.translate(366,139);
        m.scale(factor,factor);
        int j=0;
        for(var line:words)g.text(font,line,-font.width(line)/2,10*j++,INK,false);
        m.popMatrix();
        line(g,(speaker+1)+" / "+neighbours.size()+"   ·   "+aCount(),186,GREEN);
    }
    private String aCount(){return heard.size()+" of 144 gardeners met";}
    private String place(){
        var a=street();
        if(!inside())return a.place;
        var h=Playbill.watching(minecraft.player).origin();
        var f=marked()?Herbarium.bed(page.pin()):Herbarium.near(a,h,minecraft.player.position());
        var at=Herbarium.target(f,h,page.seeds());
        if(stage()==0){
            var f1=Gardener.get(f.id()*2+1);
            return f1.name()+" and "+f1.other().name();
        }
        return a.place+"   ·   "+at.getX()+", "+at.getZ();
    }
    private void notes(GuiGraphicsExtractor g){
        var a=street();
        boolean ready=knows(page.flags(),a);
        int k=state(page.seeds(),a),n=stage();
        String who=witness();
        String link=!who.isBlank()?"News from "+who:ready?"Keepsake from "+a.road.title:"Meet a pupil at "+a.road.title;
        String header=switch(n){
            case 1->"Seed packet";
            case 2->"Water drawn";
            case 3->"Rooted";
            case 4->worn()?"Wearing":"In bloom";
            default->"Choose a seed";
        };
        line(g,header+"   ·   "+(n==0?a.sun+" or "+a.rain:a.strain(wet(k))),124,RED);
        line(g,place(),136,NAVY);
        if(n==4){
            line(g,link,149,INK);
            line(g,GardenShade.gift(a,wet(k)),162,GREEN);
            line(g,"/adventurer garden shade",175,RED);
            line(g,(5+count(page.seeds()))+" healing pulses   ·   "+
                ((page.flags()&Herbarium.DAWN)!=0?"Ready":"Back at dawn"),187,NAVY);
        }else{
            String todo=switch(n){
                case 0->"Talk empty-handed by the well.";
                case 1->"Use the tap with an empty hand.";
                case 2->"Water the pot on the gold block.";
                default->ready?"Return to the pot on gold.":"Bring a story back from the road.";
            };
            line(g,todo,149,INK);
            line(g,link,162,GREEN);
            line(g,ready?"News travels with you.":a.road.schools+"   ·   or a keepsake",175,INK);
            line(g,ready?a.road.title:"Try "+Postbag.name(a.road.tokens.getLast()).getString(),187,NAVY);
        }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        var m=g.pose();
        m.pushMatrix();
        m.translate(left,top);m.scale(scale,scale);
        art(g,0,0,0,0,W,H);
        for(int i=0;i<8;i++)flower(g,i);
        if(close.isHoveredOrFocused())label(g,"x",484,113,9,WHITE,1.22F);
        label(g,street().name+"   ·   "+count(page.seeds())+"/8",366,104,158,RED,1.28F);
        if(stories)voices(g);else notes(g);
        for(int i=0;i<3;i++){
            int kind=!actions[i].active?2:actions[i].isHoveredOrFocused()?1:0;
            int x=266+68*i;
            art(g,x,199,64*kind,303,63,18);
            label(g,name(i),x+31,204,46,kind==1?WHITE:PAPER,1);
        }
        m.popMatrix();
        super.extractRenderState(g,mx,my,partial);
    }
}
