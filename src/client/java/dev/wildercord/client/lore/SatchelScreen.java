package dev.wildercord.client.lore;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.lore.RoadLetters;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import static dev.wildercord.lore.Postbag.text;

/** A folded route book. The pockets are real baked item models. The right
 * leaf comes from the same translated copy shown on recovery. */
public final class SatchelScreen extends Screen {
    private static final int NAVY=0xff0e1922,CLOTH=0xff18333b,DEEP=0xff0d232d,
        MINT=0xff9be1cf,BRASS=0xfff8c673,BRONZE=0xffaa754a,RIM=0xff486664,
        PAPER=0xfff1dbaf,INK=0xff402a21,RED=0xff863528,SEA=0xff11544e;
    private final Screen parent;
    private final ItemStack[] pictures=new ItemStack[48];
    private int left,top,bottom,fold,right,leaf,body,gridX,gridY,step;
    private int selected=-1,over=-1,lastClick=-1;
    private long record,lastAt;
    private final Button[] slots=new Button[8];
    private Keepsake equipped;
    private Button action;
    private int overflow;

    public SatchelScreen(Screen parent){
        super(text("title"));
        this.parent=parent;
        for(int i=0;i<48;i++)pictures[i]=Postbag.icon(Keepsake.at(i));
    }

    public int selected(){return selected;}
    public int overflow(){return overflow;}
    public int page(){return selected/8;}
    public int pocketX(int slot){return gridX+(slot%4)*step+step/2;}
    public int pocketY(int slot){return gridY+(slot%8)/4*step+step/2;}

    @Override public void onClose(){minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){refresh();}

    private void refresh(){
        if(minecraft.player==null)return;
        record=Postbag.record(minecraft.player);
        equipped=Postbag.held(Postbag.find(minecraft.player));
        if(selected<0)selected=equipped!=null?equipped.slot:Keepsake.SATCHEL.slot;
        var gift=Keepsake.at(selected);
        for(int i=0;i<8;i++)if(slots[i]!=null)slots[i].setMessage(Postbag.name(Keepsake.at(8*page()+i)));
        if(action!=null){
            boolean found=gift.earned(record);
            action.active=found && gift!=equipped && equipped!=null;
            action.setMessage(text(gift==Keepsake.SATCHEL || equipped==null?"new_case":!found?"need":
                gift==equipped?"chosen":"use"));
            action.active|=gift!=Keepsake.SATCHEL && equipped==null;
        }
    }

    @Override protected void init(){
        int w=Math.min(width-12,478),h=Math.min(height-12,304);
        left=(width-w)/2;top=(height-h)/2;bottom=top+h;right=left+w;
        step=Math.clamp((int)(w*.407/4),25,48);
        fold=left+4*step+16;
        gridX=left+8;
        gridY=top+53+Math.max(0,(h-2*step-164)/2);
        leaf=fold+12;
        body=right-leaf-12;
        refresh();
        button("<",gridX,top+27,20,()->move(-8));
        button(">",fold-28,top+27,20,()->move(8));
        for(int i=0;i<8;i++){
            final int cell=i;
            slots[i]=addRenderableWidget(new Button(gridX+i%4*step,gridY+i/4*step,step,step,
                Component.empty(),b->choose(cell),s->s.get()){
                // The pocket and art are drawn together in the book.
                @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){}
            });
        }
        binding(text("back"),left+(fold-left)/2-44,bottom-30,88,this::onClose);
        action=binding(text("use"),right-94,bottom-30,82,this::pack);
        refresh();
    }

    private void button(String label,int x,int y,int w,Runnable next){
        binding(Component.literal(label),x,y,w,next);
    }

    private Button binding(Component label,int x,int y,int w,Runnable next){
        return addRenderableWidget(new Button(x,y,w,19,label,b->next.run(),s->s.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta){
                int a=getX(),b=getY(),r=a+getWidth();
                boolean on=isHoveredOrFocused() && active;
                if(active){
                    g.fill(a,b,r,b+19,NAVY);
                    g.fill(a+1,b+1,r-1,b+18,on?BRASS:RIM);
                    g.fill(a+2,b+2,r-2,b+17,on?0xff305657:DEEP);
                }
                centered(g,getMessage(),(a+r)/2,b+6,getWidth()-6,active?(on?BRASS:MINT):RED);
            }
        });
    }

    private void move(int delta){lastClick=-1;select(Math.floorMod(selected+delta,48));setFocused(slots[selected%8]);}
    private void select(int pos){
        selected=pos;
        refresh();
    }

    private void pack(){
        refresh();
        if(equipped==null)select(Keepsake.SATCHEL.slot);
        else if(action.active && ClientPlayNetworking.canSend(Postbag.Pick.TYPE))
            ClientPlayNetworking.send(new Postbag.Pick(selected));
    }

    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy!=0)move(dy>0?-8:8);
        return true;
    }

    private int pocket(double x,double y){
        if(x<gridX || y<gridY || x>=gridX+step*4 || y>=gridY+step*2)return -1;
        return page()*8+(int)(x-gridX)/step+4*((int)(y-gridY)/step);
    }
    private void choose(int cell){
        int target=page()*8+cell;
        long now=Util.getMillis();
        boolean again=now-lastAt<300 && target==selected && target==lastClick;
        select(target);
        lastClick=target;
        lastAt=now;
        if(again && action.active && equipped!=null)pack();
    }

    @Override public boolean keyPressed(KeyEvent event){
        if(LoreJournalClient.mapping().matches(event)){onClose();return true;}
        switch(event.key()){
            case InputConstants.KEY_LEFT -> move(-1);
            case InputConstants.KEY_RIGHT -> move(1);
            case InputConstants.KEY_UP -> move(-4);
            case InputConstants.KEY_DOWN -> move(4);
            case InputConstants.KEY_PAGEDOWN -> move(8);
            case InputConstants.KEY_PAGEUP -> move(-8);
            case InputConstants.KEY_RETURN -> {
                if(getFocused()!=null && getFocused()!=action && getFocused()!=slots[selected%8])return super.keyPressed(event);
                pack();
            }
            default -> {return super.keyPressed(event);}
        }
        return true;
    }

    private void line(GuiGraphicsExtractor g,Component note,int x,int y,int color,int room){
        float scale=Math.min(1F,room/(float)Math.max(font.width(note),1));
        if(scale==1)g.text(font,note,x,y,color,false);
        else {
            g.pose().pushMatrix();
            g.pose().translate(x,y+1);
            g.pose().scale(scale,scale);
            g.text(font,note,0,0,color,false);
            g.pose().popMatrix();
        }
    }

    private void centered(GuiGraphicsExtractor g,Component copy,int x,int y,int room,int color){
        line(g,copy,x-Math.min(font.width(copy),room)/2,y,color,room);
    }

    private void outer(GuiGraphicsExtractor g){
        g.fill(left-2,top-1,right+3,bottom+3,0x8500080b);
        g.fill(left-1,top-2,right+1,bottom+1,NAVY);
        g.fill(left,top-1,right,bottom,BRONZE);
        g.fill(left+1,top,fold,bottom-2,CLOTH);
        g.fill(fold,top,right-1,bottom-2,0xffb88a5d);
        g.fill(fold+2,top+1,right-3,bottom-4,PAPER);
        g.fill(fold-3,top,fold,bottom-1,NAVY);
        for(int p=left+5;p<fold-6;p+=6){
            g.fill(p,top+4,p+3,top+5,RIM);g.fill(p,bottom-7,p+3,bottom-6,RIM);
        }
        for(int y=top+15;y<bottom-8;y+=22){
            g.fill(fold-6,y-1,fold+6,y+3,0xff513224);
            g.fill(fold-5,y,fold+5,y+1,0xffedb873);
        }
        g.fill(leaf,top+32,right-12,top+33,0xffb48152);
        g.fill(leaf,bottom-37,right-12,bottom-36,0xffb48152);
    }

    private void pockets(GuiGraphicsExtractor g){
        int mid=(left+fold)/2;
        centered(g,title,mid,top+11,fold-left-18,BRASS);
        centered(g,text("group"+page()),mid,top+33,fold-left-60,MINT);
        for(int cell=0;cell<8;cell++){
            int slot=page()*8+cell,x=pocketX(slot),y=pocketY(slot),r=step/2-1;
            Keepsake piece=Keepsake.at(slot);
            boolean bright=piece.earned(record) || piece==Keepsake.SATCHEL;
            int key=0xff000000|piece.rgb;
            int c=slot==selected?BRASS:slot==over || slots[cell].isFocused()?MINT:bright?RIM:NAVY;
            g.fill(x-r,y-r,x+r,y+r,NAVY);
            g.fill(x-r,y-r,x+r,y+r-1,c);
            g.fill(x-r+1,y-r+1,x+r-1,y+r-2,slot==selected?0xff433838:bright?DEEP:NAVY);
            if(slot==selected){
                g.fill(x-r,y-r,x-r+2,y+r-1,BRASS);
                g.fill(x+r-2,y-r,x+r,y+r-1,BRASS);
            }
            int size=step>=40?32:step>=32?24:16;
            g.pose().pushMatrix();
            g.pose().translate(x-size/2,y-1-size/2);
            g.pose().scale(size/16F,size/16F);
            g.item(pictures[slot],0,0);
            g.pose().popMatrix();
            if(!bright)g.fill(x-r+2,y-r+2,x+r-2,y+r-3,0x99112228);
            if(piece==equipped){
                g.fill(x+r-8,y-r,x+r,y-r+7,BRASS);
                g.fill(x+r-5,y-r+2,x+r-3,y-r+5,INK);
            }else if(bright && piece.letter>=0){
                g.fill(x-4,y+r-4,x+4,y+r-2,Keepsake.answered(record,piece.letter)?MINT:key);
            }
        }
        int base=gridY+step*2+4;
        for(int i=0;i<6;i++){
            int u=mid-29+i*10;
            g.fill(u,base,u+7,base+2,i==page()?BRASS:RIM);
        }
        int gap=(fold-left-18)/8;
        int at=(bottom-30-base)/2+base-9;
        centered(g,text("count",Keepsake.found(record),Keepsake.returned(record)),mid,at,
            fold-left-16,0xffe5d3ab);
        for(int i=0;i<8;i++){
            int x=mid+(i-4)*gap+gap/2,y=at+17;
            boolean done=Keepsake.answered(record,i);
            int stamp=done?MINT:Keepsake.known(record,i)?BRASS:RIM;
            g.fill(x-5,y-4,x+5,y+3,stamp);
            g.fill(x-4,y-3,x+4,y+2,done?SEA:DEEP);
            for(int k=0;k<4;k++){
                g.fill(x-4+k,y-3+k,x-3+k,y-2+k,stamp);
                g.fill(x+3-k,y-3+k,x+4-k,y-2+k,stamp);
            }
            if(done)g.fill(x-1,y-1,x+1,y+3,BRASS);
        }
        if(bottom-30-at>47)
            centered(g,text("directions"),mid,at+30,fold-left-20,MINT);
    }

    private record Note(Component copy,int color){}
    private void leaf(GuiGraphicsExtractor g){
        var item=Keepsake.at(selected);
        boolean loose=item==Keepsake.SATCHEL,earned=item.earned(record);
        g.fill(leaf,top+6,leaf+22,top+28,0xffb58349);
        g.fill(leaf+1,top+7,leaf+21,top+27,NAVY);
        g.item(pictures[selected],leaf+3,top+9);
        line(g,Postbag.name(item),leaf+27,top+8,INK,body-27);
        String time=String.format(java.util.Locale.ROOT,"%.1f",item.ticks(record)/20.).replace(".0","");
        Component state=loose?text("story"):earned?text("ready",time):text("locked");
        line(g,state,leaf+27,top+20,earned?SEA:RED,body-27);
        var notes=new ArrayList<Note>();
        notes.add(new Note(text(item.id+".power"),SEA));
        notes.add(new Note(text(item.id+".source"),INK));
        if(earned || loose){
            notes.add(new Note(text(item.id+".memory"),RED));
        }else{
            notes.add(new Note(text("sealed"),RED));
        }
        if(item.letter>=0){
            var letter=RoadLetters.line(item.letter,"title");
            if(Keepsake.answered(record,item.letter)){
                notes.add(new Note(text("filed",letter),SEA));
                notes.add(new Note(text("bonus"),SEA));
            }else{
                notes.add(new Note(letter,INK));
                notes.add(new Note(text("address",RoadLetters.line(item.letter,"role")),RED));
                if(Keepsake.known(record,item.letter))notes.add(new Note(text("help"),INK));
            }
        }else notes.add(new Note(text("rest"),RED));
        int available=bottom-top-80;
        List<List<FormattedCharSequence>> lines=new ArrayList<>();
        int lineCount=0;
        for(Note note:notes){
            var words=font.split(note.copy,body);
            lineCount+=words.size();
            lines.add(words);
        }
        int breaks=notes.size()-1;
        int leading=Math.clamp((available-3*breaks)/lineCount,9,12);
        int spacing=Math.clamp((available-leading*lineCount)/breaks,1,10);
        int y=top+39;
        for(int i=0;i<notes.size();i++){
            if(i>0)y+=spacing;
            for(var part:lines.get(i)){
                g.text(font,part,leaf,y,notes.get(i).color,false);
                y+=leading;
            }
        }
        overflow=Math.max(0,y-(bottom-38));
        line(g,Component.literal((page()+1)+" / 6"),leaf,bottom-24,INK,body-88);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial){
        over=pocket(mouseX,mouseY);
        outer(g);
        pockets(g);
        leaf(g);
        super.extractRenderState(g,mouseX,mouseY,partial);
    }
}
