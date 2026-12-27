package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.FairDay;
import dev.wildercord.world.sites.oathhold.LetterRun;
import dev.wildercord.world.sites.oathhold.Whereabouts;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** The atlas is a single original print. The destination stamps, walking
 * distance and return fare use this visitor's city, including the offset
 * of the lamp from the centre of each square. */
public final class PostMap extends Screen {
    private static final Identifier ATLAS=Wildercord.id("textures/gui/pennyweight.png");
    private static final int INK=0xff2e1527,RED=0xff941326,PAPER=0xffffeeac,GOLD=0xffffce58,
        WHITE=0xfffffbdf,POOL=0xff88eddc;
    private static final FairDay[] SITES=FairDay.values();
    private static final int W=452,H=248;
    private final LetterRun.MapPage page;
    private final Button[] stamps=new Button[SITES.length];
    private Button route,travel,clear;
    private int selected,age,left,top;
    private float scale;
    private static final String[] WARDS={"Ironworks","Scholars","Drapers","Pilots"};

    public static void initNetwork(){
        ClientPlayNetworking.registerGlobalReceiver(LetterRun.MapPage.TYPE,(page,ctx)->{
            var client=ctx.client();
            if(client.player!=null && (client.gui.screen()==null || client.gui.screen() instanceof PostMap))
                client.gui.setScreen(new PostMap(page));
        });
    }
    private PostMap(LetterRun.MapPage page){
        super(Component.literal("Pennyweight Post"));
        this.page=page;
        selected=page.source();
    }

    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}
    public int selection(){return selected;}
    public boolean payable(){return page.canRide(selected);}
    @Override public void tick(){age++;if(age>2380 || minecraft.player==null || !minecraft.player.isAlive())onClose();}

    private static int u(int x){return 116+Math.round(x*86F/960);}
    private static int v(int z){return 124+Math.round(z*86F/960);}
    private static int px(int i){return u(SITES[i].x-8);}
    private static int py(int i){return v(SITES[i].z+15);}
    private int playerX(){return minecraft.player==null?0:minecraft.player.getBlockX()-page.town().getX();}
    private int playerZ(){return minecraft.player==null?0:minecraft.player.getBlockZ()-page.town().getZ();}
    private int nearest(){
        int pick=0;
        double distance=Double.MAX_VALUE;
        for(int i=0;i<SITES.length;i++){
            double d=Math.hypot(SITES[i].x-8-playerX(),SITES[i].z+15-playerZ());
            if(d<distance){pick=i;distance=d;}
        }
        return pick;
    }

    @Override protected void init(){
        float fit=Math.min((width-4F)/W,(height-4F)/H);
        scale=fit<1?fit:fit>=2?2:1;
        left=(width-Math.round(scale*W))/2;
        top=(height-Math.round(scale*H))/2;
        if(selected<0)selected=nearest();
        for(int i=0;i<SITES.length;i++){
            int index=i;
            stamps[i]=area(SITES[i].name,px(i)-10,py(i)-17,21,22,()->select(index));
        }
        route=area("Mark route",249,191,86,26,()->send(selected,false));
        travel=area("Travel",341,191,86,26,()->send(selected,true));
        clear=area("Clear route",305,220,68,14,()->send(-1,false));
        select(selected);
    }

    private Button area(String text,int x,int y,int w,int h,Runnable act){
        return addRenderableWidget(new Button(left+Math.round(scale*x),top+Math.round(scale*y),
                Math.round(scale*w),Math.round(scale*h),Component.literal(text),b->act.run(),s->s.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){}
        });
    }

    private void select(int i){
        selected=Math.floorMod(i,SITES.length);
        travel.active=page.canRide(selected);
    }
    private void move(int d){select(selected+d);setFocused(stamps[selected]);}
    private void send(int destination,boolean post){
        if(post && !page.canRide(destination))return;
        ClientPlayNetworking.send(new LetterRun.Address(page.offer(),destination,post));
        onClose();
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy==0)return false;
        move(dy<0?1:-1);return true;
    }
    @Override public boolean keyPressed(KeyEvent event){
        switch(event.key()){
            case InputConstants.KEY_LEFT -> move(-1);
            case InputConstants.KEY_RIGHT -> move(1);
            case InputConstants.KEY_UP -> move(-Math.min(4,SITES.length-1));
            case InputConstants.KEY_DOWN -> move(Math.min(4,SITES.length-1));
            case InputConstants.KEY_M -> send(selected,false);
            case InputConstants.KEY_BACKSPACE -> send(-1,false);
            case InputConstants.KEY_RETURN -> {
                if(getFocused()==clear || getFocused()==route || getFocused()==travel)return super.keyPressed(event);
                for(int i=0;i<stamps.length;i++)if(getFocused()==stamps[i] && selected!=i){select(i);return true;}
                send(selected,true);
            }
            default -> {return super.keyPressed(event);}
        }
        return true;
    }

    private void label(GuiGraphicsExtractor g,String s,int x,int y,int length,int ink,float max){
        var c=Component.literal(s);
        float size=Math.min(max,length/(float)Math.max(font.width(c),1));
        var m=g.pose();
        m.pushMatrix();
        m.translate(x-Math.round(font.width(c)*size*.5F),y);
        m.scale(size,size);
        g.text(font,c,0,0,ink,false);
        m.popMatrix();
    }
    private static void stamp(GuiGraphicsExtractor g,int i,int row,int offset){
        g.blit(RenderPipelines.GUI_TEXTURED,ATLAS,px(i)-10,py(i)-18+offset,
            i*22,258+row*24,21,21,512,512);
    }
    private void action(GuiGraphicsExtractor g,Button key,int x,String text){
        boolean glow=key.isHoveredOrFocused();
        int layer=key.active?(glow?1:0):2;
        g.blit(RenderPipelines.GUI_TEXTURED,ATLAS,x-46,190,1+layer*98,341,93,29,512,512);
        label(g,text,x,200,70,key.active?(glow?RED:INK):PAPER,1);
    }
    private void line(GuiGraphicsExtractor g){
        int x=u(playerX()),y=v(playerZ()),dx=px(selected)-x,dy=py(selected)-y;
        int n=(int)Math.ceil(Math.hypot(dx,dy)/5);
        for(int i=0;i<n;i++){
            int a=x+Math.round(dx*(float)i/n),b=y+Math.round(dy*(float)i/n);
            g.fill(a-2,b-1,a+3,b+2,WHITE);
            g.fill(a-1,b-2,a+2,b+3,WHITE);
            g.fill(a-1,b-1,a+2,b+2,Math.floorMod(age/3-i,9)<2?GOLD:RED);
        }
        g.fill(x-3,y-2,x+4,y+3,INK);
        g.fill(x-2,y-3,x+3,y+4,INK);
        g.fill(x-2,y-2,x+3,y+3,WHITE);
        g.fill(x-1,y-1,x+2,y+2,RED);
    }
    private void details(GuiGraphicsExtractor g){
        var site=SITES[selected];
        var goal=LetterRun.lamp(page.town(),site);
        int dx=site.x-8-playerX(),dz=site.z+15-playerZ();
        int metres=(int)Math.ceil(Math.hypot(dx,dz));
        boolean here=selected==page.source();
        String omen=(here?"At this lamp":page.visited(selected)?"Postmarked":"Unvisited")+"  /  "+WARDS[selected/4];
        String fare=page.source()<0?"Open at a lamp to ride":here?"Choose a second stamp":!page.visited(selected)?
            "Walk here once to earn its stamp":page.free()?"Free passage from Ari":page.paper()?"Fare   ·   1 plain paper":"Bring 1 sheet of plain paper";
        label(g,site.name,338,103,140,INK,1.3F);
        label(g,omen,338,132,178,GOLD,1);
        label(g,metres+" m "+Whereabouts.heading(dx,dz)+"   ·   "+goal.getX()+", "+goal.getZ(),338,146,183,WHITE,1);
        label(g,fare,338,164,175,page.canRide(selected)?POOL:PAPER,1);
        label(g,Integer.bitCount(page.stamps())+" / "+SITES.length+"   ·   Pennyweight Post",116,221,147,INK,1);
        action(g,route,292,"Mark  [M]");
        action(g,travel,384,"Travel");
        label(g,"Clear route",338,222,67,clear.isHoveredOrFocused()?GOLD:WHITE,1);
        label(g,"N",26,199,8,INK,.78F);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        var m=g.pose();
        m.pushMatrix();
        m.translate(left,top);
        m.scale(scale,scale);
        g.blit(RenderPipelines.GUI_TEXTURED,ATLAS,0,0,0,0,W,H,512,512);
        line(g);
        for(int i=0;i<SITES.length;i++)if(i!=selected){
            int k=stamps[i].isHoveredOrFocused()?-2:0;
            stamp(g,i,page.visited(i)?1:2,k);
        }
        stamp(g,selected,0,Math.round((float)Math.sin(age*.157F))-1);
        details(g);
        m.popMatrix();
        super.extractRenderState(g,mx,my,partial);
    }
}
