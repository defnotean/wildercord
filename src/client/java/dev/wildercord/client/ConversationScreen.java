package dev.wildercord.client;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Say;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/** A non-pausing conversation beside the speaker. Live model, live
 * surroundings, native text layout and fully navigable choices. */
public final class ConversationScreen extends Screen {
    private static final int INK=0xFF111D25,BRASS=0xFFCB9D57,SILK=0xFFFFD797,
        LETTER=0xFFFBF1DD,JADE=0xFFA9DDD4;
    private final LivingEntity speaker;
    private Say page;
    private int left,top,w,h,frame,age;
    private float textSize;
    private boolean waiting;

    public static void register(){
        ClientPlayNetworking.registerGlobalReceiver(Say.TYPE,(message,context)->{
            Minecraft mc=Minecraft.getInstance();
            var old=mc.gui.screen();
            if(mc.level==null || mc.player==null ||
                    !(mc.level.getEntity(message.id()) instanceof LivingEntity actor))return;
            if(old instanceof ConversationScreen book && book.speaker==actor){
                book.read(message);
            }else if(message.first() && old==null && actor.distanceToSqr(mc.player)<=49){
                mc.gui.setScreen(new ConversationScreen(actor,message));
            }else{
                ClientPlayNetworking.send(new FolkTalk.Reply(message.offer(),FolkTalk.CLOSE));
            }
        });
    }

    private ConversationScreen(LivingEntity speaker,Say page){
        super(speaker.getName());
        this.speaker=speaker;
        this.page=page;
    }

    private void read(Say next){
        page=next;
        age=0;
        waiting=false;
        rebuildWidgets();
    }

    @Override protected void init(){
        super.init();
        w=Math.min(476,width-8);
        frame=w>=408?110:w>=353?90:69;
        int rows=(page.answers().size()+1)/2;
        int fixed=56+rows*20+bar();
        int room=height-6-fixed;
        textSize=1;
        int needed;
        do{
            int span=(int)((w-frame-24)/textSize);
            needed=(int)Math.ceil(font.split(page.words(),span).size()*10*textSize);
            if(needed<=room || textSize<=.64F)break;
            textSize-=.045F;
        }while(true);
        h=Math.min(height-6,Math.max(Math.min(height-6,154+bar()),fixed+needed));
        left=(width-w)/2;
        top=Math.max(3,height-h-Math.min(22,height/21));
        int column=(w-21)/2;
        int start=top+h-8-rows*20;
        for(int i=0;i<page.answers().size();i++){
            int index=i;
            control(left+8+i%2*(column+5),start+(i/2)*20,column,18,index,
                page.answers().get(i),()->reply(index));
        }
        control(left+w-70,top+7,62,16,-1,leave(),this::onClose);
    }

    private int bar(){return page.meters()==0?0:19;}

    private Component leave(){return Component.translatable(page.answers().isEmpty()?"sect.wildercord.company.ask.begin":"sect.wildercord.talk.ask.close");}

    private void control(int x,int y,int span,int high,int index,Component label,Runnable action){
        var b=new Button(x,y,span,high,label,button->action.run(),supplier->supplier.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float partial){
                int a=getX(),b=getY();
                boolean over=isHoveredOrFocused();
                int dy=b+(high-8)/2;
                if(index<0){
                    if(over)g.fill(a,b,a+span,b+high,0xFF54412F);
                    g.centeredText(font,label,a+span/2,dy,over?SILK:JADE);
                }else{
                    int color=over?SILK:JADE;
                    g.fill(a,b,a+span,b+high,over?0xFF52402B:0xFF223942);
                    g.fill(a,b,a+2,b+high,over?BRASS:0xFF52847D);
                    if(over)g.outline(a,b,span,high,BRASS);
                    g.text(font,Integer.toString(index+1),a+7,dy,color,false);
                    g.fill(a+16,b+4,a+17,b+high-4,over?BRASS:0xFF467478);
                    String s=label.getString();
                    boolean clipped=font.width(s)>span-26;
                    g.text(font,clipped?font.plainSubstrByWidth(s,span-33)+"…":s,
                        a+22,dy,over?SILK:LETTER,false);
                    if(clipped && over)g.setTooltipForNextFrame(font,label,mx,my);
                }
            }
        };
        addRenderableWidget(b);
    }

    private void reply(int choice){
        if(waiting || choice<0 || choice>=page.answers().size())return;
        waiting=true;
        ClientPlayNetworking.send(new FolkTalk.Reply(page.offer(),choice));
    }

    @Override public boolean keyPressed(KeyEvent event){
        int index=event.key()-com.mojang.blaze3d.platform.InputConstants.KEY_1;
        if(index>=0 && index<page.answers().size()){
            reply(index);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void tick(){
        if(minecraft.player==null || speaker.isRemoved() || !speaker.isAlive()
            || speaker.distanceToSqr(minecraft.player)>36 || ++age>=FolkTalk.TIMEOUT-5)onClose();
    }

    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean isInGameUi(){return true;}
    @Override public void onClose(){minecraft.gui.setScreen(null);}
    @Override public void removed(){
        if(ClientPlayNetworking.canSend(FolkTalk.Reply.TYPE))
            ClientPlayNetworking.send(new FolkTalk.Reply(page.offer(),FolkTalk.CLOSE));
        super.removed();
    }
    @Override public Component getNarrationMessage(){
        return title.copy().append(". ").append(page.place()).append(". ").append(page.words());
    }

    private static final String[] LABELS={"food","energy","strength","bond"};
    private static final int[] COLORS={0xFFE79664,0xFF6ED1BC,0xFF99BCF0,0xFFED96AE};
    private void bars(GuiGraphicsExtractor g,int x,int y,int width){
        for(int i=0;i<4;i++){
            int a=x+i*width/4;
            int b=x+(i+1)*width/4-(i==3?0:7);
            int amount=(page.meters()>>(i*7))&127;
            int max=i==0?20:100;
            var label=Component.translatable("sect.wildercord.bar."+LABELS[i]);
            String read=Integer.toString(amount);
            g.text(font,label,a,y,JADE,false);
            g.text(font,read,b-font.width(read),y,SILK,false);
            g.fill(a,y+10,b,y+14,0xff091719);
            int part=(int)((b-a)*amount/(float)max);
            if(part>0){
                g.fill(a,y+10,a+part,y+13,COLORS[i]);
                g.fill(a+part-1,y+10,a+part,y+13,0xFFFFECC6);
            }
            for(int j=1;j<5;j++){
                int join=a+(b-a)*j/5;
                g.fill(join,y+10,join+1,y+14,0xAB101B21);
            }
        }
    }

    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        int x=left,y=top,right=left+w,bottom=top+h;
        int start=x+frame+11;
        int end=bottom-11-(page.answers().size()+1)/2*20-bar();
        g.fill(x-1,y+2,right+2,bottom+2,0x6A070C10);
        g.fill(x,y,right,bottom,0xF7121E26);
        g.outline(x,y,w,h,0xFF8E754F);
        g.outline(x+2,y+2,w-4,h-4,0xFF35484C);
        // Silk frame with bound corners and a small round window.
        for(int i:new int[]{x,right-11})for(int j:new int[]{y,bottom-3})g.fill(i,j,i+11,j+3,BRASS);
        for(int i:new int[]{x,right-3})for(int j:new int[]{y,bottom-11})g.fill(i,j,i+3,j+11,BRASS);
        int px=x+8,py=y+8,fw=frame-6,fh=end-py;
        int cx=px+fw/2,cy=py+fh/2;
        g.fill(px,py,px+fw,end,0xFF1D333D);
        int r=Math.min(fh-9,fw-6)/2;
        for(int i=-r;i<=r;i++){
            int dx=(int)Math.round(Math.sqrt(r*r-i*i));
            int color=i<=-r+1 || i>=r-1?BRASS:i< -r/2?0xFFD99B55:i<r/4?0xFFC47F40:0xFFA8653E;
            g.fill(cx-dx,cy+i,cx+dx+1,cy+i+1,color);
        }
        for(int i=0;i<fw;i+=2){
            int ridge=cy+fh/6+(int)(Math.sin(i*.1)*4+Math.sin(i*.24)*2);
            g.fill(px+i,ridge,Math.min(px+i+2,px+fw),end,0xFF39605E);
            g.fill(px+i,ridge+5,Math.min(px+i+2,px+fw),end,0xFF23464D);
        }
        g.outline(px,py,fw,fh,0xFF5B817A);
        boolean plumed=speaker instanceof dev.wildercord.world.sites.oathhold.OathholdCitizen c && c.standard()!=null;
        dev.wildercord.client.render.FolkPortrait.portraitOf(speaker,()->
            InventoryScreen.extractEntityInInventoryFollowsMouse(g,px+1,py+1,px+fw-1,end-1,
                Math.min(fw*3/5,(int)(fh*(plumed?.435:.515))),plumed?.738F:.32F,cx+15,cy-7,speaker));
        String name=title.getString();
        int labelWidth=right-start-77;
        if(font.width(name)>labelWidth)name=font.plainSubstrByWidth(name,labelWidth-7)+"…";
        g.text(font,name,start,y+12,SILK,false);
        g.text(font,page.place(),start,y+26,JADE,false);
        g.fill(start,y+38,right-10,y+39,0xFF50635B);
        g.fill(start,y+38,start+16,y+39,BRASS);
        g.pose().pushMatrix();
        g.pose().translate(start,y+44);
        g.pose().scale(textSize,textSize);
        int lineY=0;
        for(var line:font.split(page.words(),(int)((w-frame-24)/textSize))){
            g.text(font,line,0,lineY,LETTER,false);
            lineY+=10;
        }
        g.pose().popMatrix();
        if(bar()>0)bars(g,x+8,end+4,w-16);
        super.extractRenderState(g,mx,my,partial);
    }
}
