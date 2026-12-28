package dev.wildercord.client.lore;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.oathhold.ChartMedals;
import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Ward;
import dev.wildercord.world.sites.oathhold.FourPillows;
import dev.wildercord.world.sites.oathhold.Quilt;
import dev.wildercord.world.sites.oathhold.Petition;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.lore.RoadLetters;
import dev.wildercord.world.sites.oathhold.GardenStreet;
import dev.wildercord.world.sites.oathhold.Manifest;
import dev.wildercord.world.sites.oathhold.BellMould;
import dev.wildercord.world.sites.oathhold.MarinerChart.Pin;
import dev.wildercord.world.sites.oathhold.MarinerRoute;
import dev.wildercord.world.sites.oathhold.PilotBook;
import dev.wildercord.world.sites.oathhold.SandFighter;
import dev.wildercord.world.sites.oathhold.SatchelRoads;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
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
    private Button flip;
    private final Button[] slips=new Button[5];
    private List<Pin> roads=List.of();
    private List<Card> tickets=List.of();
    private boolean showingRoads;
    private boolean disabled;
    private ItemStack payment=ItemStack.EMPTY;
    private Component share=Component.empty();
    private int displayed=-1;
    private long roadRecord,ink,cloth;
    private Pin request;
    private long deadline;

    public SatchelScreen(Screen parent){
        super(text("title"));
        this.parent=parent;
        for(int i=0;i<48;i++)pictures[i]=Postbag.icon(Keepsake.at(i));
    }

    public int selected(){return selected;}
    public boolean showingRoads(){return showingRoads;}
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
        roads();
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
        flip=null;
        displayed=-1;
        lastClick=-1;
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
        int buttonWidth=(body-6)/2;
        flip=binding(text("roads"),leaf,bottom-30,buttonWidth,this::turnPage);
        action=binding(text("use"),right-12-buttonWidth,bottom-30,buttonWidth,this::pack);
        for(int i=0;i<slips.length;i++){
            final int row=i;
            slips[i]=addRenderableWidget(new Button(leaf,top+50,body,36,
                Component.empty(),b->lookUp(row),s->s.get()){
                @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){
                    ticket(g,row,this);
                }
            });
        }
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
                boolean hint=this==flip && font.width(getMessage())<=getWidth()-25;
                centered(g,getMessage(),(a+r)/2-(hint?3:0),b+6,getWidth()-6,active?(on?BRASS:MINT):RED);
                if(hint)g.text(font,"R",r-11,b+6,BRASS,false);
            }
        });
    }

    private void turnPage(){
        if(waiting())return;
        showingRoads=!showingRoads;
        displayed=-1;
        lastClick=-1;
        refresh();
        setFocused(slots[selected%8]);
    }

    private boolean waiting(){return request!=null && Util.getMillis()<deadline;}

    private void lookUp(int n){
        if(!showingRoads || n<0 || n>=roads.size() || waiting() || minecraft.player==null)return;
        request=roads.get(n);
        deadline=Util.getMillis()+6000;
        // A plain chart request is read-only. Only Mark inside the chart
        // can move a bird that was already guiding the player.
        minecraft.player.connection.sendCommand("adventurer register map");
    }

    public Pin takePreview(){
        Pin pending=showingRoads && waiting()?request:null;
        request=null;
        return pending;
    }

    @Override public void removed(){request=null;}

    private void roads(){
        if(flip==null)return;
        long grants=CourtRoll.of(minecraft.player).ink();
        if(displayed==selected && record==roadRecord && grants==ink && cloth==Quilt.read(minecraft.player).sewn()){
            if(disabled!=waiting())lockTickets();
            return;
        }
        displayed=selected;
        roadRecord=record;
        ink=grants;
        cloth=Quilt.read(minecraft.player).sewn();
        request=null;
        flip.setMessage(text(showingRoads?"roads_back":"roads"));
        if(!showingRoads){
            for(var slip:slips)slip.visible=slip.active=false;
            return;
        }
        roads=SatchelRoads.forGift(Keepsake.at(selected));
        tickets=roads.stream().map(this::caption).toList();
        var first=roads.getFirst();
        if(first.route()==MarinerRoute.VOYAGES && first.stop()>=0){
            var fee=PilotBook.fee(Manifest.ALL.get(first.stop()));
            payment=new ItemStack(fee.item(),fee.count());
            share=text("roads_share",fee.count(),payment.getHoverName());
        }else payment=ItemStack.EMPTY;
        int last=bottom-40,floor=top+51;
        int stride=Math.clamp((last-floor)/roads.size(),18,61);
        for(int i=0;i<slips.length;i++){
            var slip=slips[i];
            slip.visible=i<roads.size();
            if(!slip.visible)continue;
            int h=stride-4;
            slip.setHeight(h);
            slip.setPosition(leaf,last-stride*(roads.size()-i));
            var card=tickets.get(i);
            var title=Component.literal((i+1)+". ").append(card.name()).append(". ")
                .append(card.tag()).append(". ").append(card.prompt());
            if(i==0 && !payment.isEmpty())title.append(" ").append(share);
            slip.setMessage(title);
        }
        lockTickets();
    }

    private void lockTickets(){
        disabled=waiting();
        for(var slip:slips)slip.active=slip.visible && !disabled;
    }

    private record Card(Component name,Component tag,Component prompt){}
    private Card caption(Pin pin){
        boolean found=Keepsake.at(selected).earned(record);
        return switch(pin.route()){
            case VOYAGES -> {
                if(pin.stop()<0)yield new Card(text("roads_first_name"),Component.literal(pin.route().title),text("roads_first"));
                var m=Manifest.ALL.get(pin.stop());
                yield new Card(Component.literal(m.ship),text("roads_cargo",m.water(),m.cargo),
                    found?text("roads_home"):text("roads_out",m.boss));
            }
            case GARDENS -> {
                var s=GardenStreet.ALL.get(pin.stop());
                yield new Card(Component.literal(s.name),text("roads_place",s.sun,s.rain),
                    text(found?"roads_grown":"roads_visit"));
            }
            case SAND -> {
                var f=SandFighter.ALL.get(pin.stop());
                yield new Card(Component.literal(f.name),text("roads_duel",f.colour().toLowerCase(java.util.Locale.ROOT)),
                    text("roads_coach"));
            }
            case WARDS -> {
                var k=Keepsake.at(selected);
                var story=FourPillows.find(k);
                yield new Card(Component.literal(Ward.printedName(pin.stop())),Component.literal(story.name()),
                    Component.literal(k.earned(cloth)?"Turn your patch.":found?"Bring your news.":"Meet them in daylight."));
            }
            case COURT -> {
                var q=Petition.ALL.get(pin.stop());
                var roll=CourtRoll.of(minecraft.player);
                String prompt=roll.filed(q)?"roads_sealed":roll.delivered(q)?"roads_replied":
                    roll.offered(q)?"roads_sign":"roads_hear";
                yield new Card(Component.literal(q.title),text("roads_court",q.road.sign),text(prompt));
            }
            case BELLS -> {
                var b=BellMould.ALL.get(pin.stop());
                yield new Card(Component.literal(b.house.title),Component.literal(b.corner()+" palace stair"),
                    Component.literal(found?"Bring the sound. Keep your proof.":"Take a wax impression."));
            }
            case BRASS -> new Card(text("roads_wings"),text("roads_maker"),
                text(found?"roads_fly":"roads_answer"));
            default -> throw new IllegalStateException("No satchel route "+pin);
        };
    }

    private void ticket(GuiGraphicsExtractor g,int i,Button button){
        var pin=roads.get(i);
        var card=tickets.get(i);
        int x=button.getX(),y=button.getY(),w=button.getWidth(),h=button.getHeight();
        boolean lit=button.active && button.isHoveredOrFocused();
        int base=lit?0xff214752:DEEP,edge=lit?0xffcf8838:BRONZE;
        // The handbill shares its seal with the chart tray. A gold edge
        // and a small printed number keep the choices readable at 3x.
        g.fill(x+2,y,x+w-2,y+h,edge);
        g.fill(x,y+2,x+w,y+h-2,edge);
        g.fill(x+1,y+2,x+w-1,y+h-2,base);
        g.fill(x+2,y+1,x+w-2,y+h-1,base);
        int size=h>=56 && w>=200?48:Math.min(28,h-6);
        var pose=g.pose();
        pose.pushMatrix();
        pose.translate(x+5,y+(h-size)/2);
        ChartMedals.ticket(g,pin.route(),size);
        pose.popMatrix();
        int start=x+size+10,room=w-size-17;
        if(h<31){
            line(g,card.name(),start,y+3,lit?0xfffff6cf:BRASS,room-11);
            if(h>=22)line(g,card.prompt(),start,y+h-11,MINT,room);
            g.text(font,Integer.toString(1+i),x+w-11,y+3,BRASS,false);
            return;
        }
        int line=h>=46?13:10;
        int at=y+(h-8)/2;
        line(g,card.name(),start,at-line,lit?0xfffff6cf:BRASS,room-11);
        line(g,card.tag(),start,at,MINT,room);
        line(g,card.prompt(),start,at+line,0xfff2e4bd,room);
        g.text(font,Integer.toString(1+i),x+w-11,at-line,BRASS,false);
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
        if(again && !showingRoads && action.active && equipped!=null)pack();
    }

    @Override public boolean keyPressed(KeyEvent event){
        if(LoreJournalClient.mapping().matches(event)){onClose();return true;}
        if(showingRoads && event.key()>=InputConstants.KEY_1 && event.key()<=InputConstants.KEY_5){
            lookUp(event.key()-InputConstants.KEY_1);
            return true;
        }
        switch(event.key()){
            case InputConstants.KEY_R -> turnPage();
            case InputConstants.KEY_LEFT -> move(-1);
            case InputConstants.KEY_RIGHT -> move(1);
            case InputConstants.KEY_UP -> move(-4);
            case InputConstants.KEY_DOWN -> move(4);
            case InputConstants.KEY_PAGEDOWN -> move(8);
            case InputConstants.KEY_PAGEUP -> move(-8);
            case InputConstants.KEY_RETURN -> {
                if(showingRoads && getFocused()!=action)return super.keyPressed(event);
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
            g.pose().translate(x,y+(8-8*scale)/2);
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
        centered(g,title.copy().append("   "+(page()+1)+" / 6"),mid,top+11,fold-left-18,BRASS);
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
            centered(g,text(showingRoads?"roads_guide":"directions"),mid,at+30,fold-left-20,MINT);
    }

    private void invitation(GuiGraphicsExtractor g,Keepsake item){
        overflow=0;
        var clue=request!=null?text(waiting()?"roads_wait":"roads_reselect"):
            roads.size()==1?text("roads_pick"):text("roads_peek",roads.size());
        line(g,clue,leaf,top+39,RED,body);
        int y=top+49,limit=slips[0].getY()-1;
        if(!payment.isEmpty() && y+16<=limit){
            if(y+26<=limit)y+=5;
            g.item(payment,leaf,y);
            line(g,share,leaf+20,y+4,SEA,body-20);
            y+=21;
        }else y+=5;
        if(y+10>limit)return;
        var pin=roads.getFirst();
        List<Component> lines=new ArrayList<>(2);
        if(pin.route()==MarinerRoute.VOYAGES){
            if(pin.stop()<0){
                lines.add(text("roads_spare"));
                lines.add(text("roads_again"));
            }else{
                lines.add(Component.literal(Manifest.ALL.get(pin.stop()).before));
                lines.add(text("roads_win"));
            }
        }else if(pin.route()==MarinerRoute.GARDENS){
            var street=GardenStreet.ALL.get(pin.stop());
            lines.add(item.earned(record)?text("roads_seed",street.road.title):text("roads_find",street.name));
            lines.add(Component.literal(street.road.intro));
        }
        // Print whole notes only. Compact pages always retain the
        // destination, both clues and the input hint on the ticket.
        for(int i=0;i<lines.size();i++){
            var rows=font.split(lines.get(i),body);
            if(y+rows.size()*10>limit)break;
            for(var row:rows){
                g.text(font,row,leaf,y,i==0?INK:SEA,false);
                y+=10;
            }
            y+=6;
        }
    }

    private record Note(Component copy,int color){}
    private void leaf(GuiGraphicsExtractor g){
        var item=Keepsake.at(selected);
        boolean loose=item==Keepsake.SATCHEL,earned=item.earned(record);
        g.fill(leaf,top+6,leaf+22,top+28,0xffb58349);
        g.fill(leaf+1,top+7,leaf+21,top+27,NAVY);
        g.item(pictures[selected],leaf+3,top+9);
        line(g,Postbag.name(item),leaf+27,top+8,INK,body-27);
        if(showingRoads){
            line(g,text("roads_title"),leaf+27,top+20,SEA,body-27);
            invitation(g,item);
            return;
        }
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
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial){
        over=pocket(mouseX,mouseY);
        outer(g);
        pockets(g);
        leaf(g);
        super.extractRenderState(g,mouseX,mouseY,partial);
    }
}
