package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.Wildercord;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.KitchenMap;
import dev.wildercord.world.sites.oathhold.RelayHand;
import dev.wildercord.world.sites.oathhold.RelayLetters;
import dev.wildercord.world.sites.oathhold.FirstPost;
import net.minecraft.client.Minecraft;
import dev.wildercord.client.lore.SatchelScreen;
import dev.wildercord.world.sites.oathhold.CourtMap;
import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Petition;
import dev.wildercord.world.sites.oathhold.MarinerChart;
import dev.wildercord.world.sites.oathhold.MarinerChart.Pin;
import dev.wildercord.world.sites.oathhold.MarinerRoute;
import dev.wildercord.world.sites.oathhold.MarinerRoute.Stop;
import dev.wildercord.world.sites.oathhold.WildCamp;
import dev.wildercord.world.sites.oathhold.SixPrints;
import dev.wildercord.world.sites.oathhold.Whereabouts;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import static java.lang.Math.*;

/** A moving bookmark stays with one story. Tap a particular stop to
 * leave the bookmark there. Drag the printed plate under the case. */
public final class MarinerScreen extends Screen {
    private static final int WIDTH=528,HEIGHT=304,MAP_X=14,MAP_Y=16;
    private static final int GOLD=0xffffdb6c,MILK=0xfffff6cf,WHITE=0xffffffff,AQUA=0xff8cf6ed,
        INK=0xff27122a,RED=0xff921934,NAVY=0xff0e4073,PINE=0xff006050;
    private static final Identifier FRAME=texture("case"),PINS=texture("pins"),
        CITY=texture("plan"),STREET=texture("detail");
    private final MarinerChart page;
    private final Pin marked;
    private final SatchelScreen source;
    private final Button[] medals=new Button[MarinerRoute.COINS.size()];
    private final Button[] seals=new Button[MarinerRoute.POST.size];
    private static final Identifier WAX=texture("postmarks");
    private final Button[] signs=new Button[MarinerRoute.STREET.size()];
    private Button city,wild;
    private final Button[] prints=new Button[WildCamp.ALL.size()];
    private final String[] tallies=new String[signs.length];
    private Button previous,next,track,letters,out,in,centre,close,reverse,flip,mail;
    private Pin original;
    private static final Identifier[] FOOD=SchoolDish.ALL.stream()
        .map(d->Wildercord.id("textures/item/"+d.id()+".png")).toArray(Identifier[]::new);
    private boolean school;
    private CourtRoll.Host friend;
    private MarinerRoute route;
    private Stop[] stops;
    private int index,age,left,top;
    private boolean moving;
    private float scale;
    private ChartView view=ChartView.CITY;
    private ChartView drag;
    private double startX,startY;
    private boolean dragged;

    private static Identifier texture(String name){
        return Wildercord.id("textures/gui/city_"+name+".png");
    }

    static void initNetwork(){
        ClientPlayNetworking.registerGlobalReceiver(MarinerChart.TYPE,(p,ctx)->{
            var mc=ctx.client();
            if(mc.player==null || p.pages().size()!=MarinerRoute.ALL.size())return;
            var from=mc.gui.screen();
            if(from instanceof SatchelScreen bag){
                Pin pick=bag.takePreview();
                if(pick!=null)mc.gui.setScreen(new MarinerScreen(p,bag,pick));
            }else if(from==null || from instanceof MarinerScreen || from instanceof RegisterScreen)
                mc.gui.setScreen(new MarinerScreen(p,null,null));
        });
    }
    private MarinerScreen(MarinerChart page,SatchelScreen source,Pin preview){
        super(Component.literal("Mariner's chart of Oathhold"));
        this.page=page;
        this.source=source;
        for(int i=0;i<signs.length;i++){
            var r=MarinerRoute.STREET.get(i);
            tallies[i]=r.tally(page.ink(r));
        }
        marked=MarinerChart.pin(page.book());
        setRoute(preview!=null?preview:marked!=null?marked:new Pin(MarinerRoute.VOYAGES,-1));
        if(preview!=null){
            var at=stop().local();
            view=new ChartView(2,0,0).centre(at.getX()+.5,at.getZ()+.5);
        }
    }

    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){
        minecraft.gui.setScreen(minecraft.player!=null && minecraft.player.isAlive()?source:null);
    }
    @Override public void tick(){
        if(++age>2390 || minecraft.player==null || !minecraft.player.isAlive())onClose();
    }
    public MarinerRoute route(){return route;}
    public int stopIndex(){return index;}
    public int zoom(){return view.scale();}
    public Stop stop(){return stops[index];}
    public boolean moving(){return moving;}
    private Pin selected(){return new Pin(route,moving?-1:index,school);}
    private boolean menu(){return route==MarinerRoute.SUPPER;}
    private boolean post(){return route==MarinerRoute.POST;}
    private boolean album(){return route==MarinerRoute.WILD;}
    private boolean street(){return MarinerRoute.STREET.contains(route);}
    private static String signName(MarinerRoute r){
        return switch(r){
            case BELLS -> "Bells";
            case CREWS -> "Crews";
            case FEATHER -> "Lion";
            case WINDOWS -> "Crane";
            case KOI -> "Koi";
            case TILT -> "Tilt";
            case GLOVES -> "Knot";
            case DOGS -> "Paw";
            default -> throw new IllegalArgumentException(r.key);
        };
    }
    private int printX(int n){return 402+(2*n+1-prints.length)*(222/prints.length)/2;}
    private int spacing(){return 222/signs.length;}
    private int signX(int n){return 402+(2*n+1-signs.length)*spacing()/2;}
    private void tray(MarinerRoute next,Button key){
        if(next==route){
            setRoute(original==null?new Pin(MarinerRoute.VOYAGES,-1):original);
        }else{
            if(!post() && !menu() && !street() && !album())original=selected();
            setRoute(new Pin(next,-1));
        }
        focus();setFocused(key);
    }
    private void flip(){tray(MarinerRoute.SUPPER,flip);}
    private void postmark(){tray(MarinerRoute.POST,mail);}
    private void animals(){tray(MarinerRoute.WILD,wild);}
    private void streets(){tray(street()?route:MarinerRoute.STREET.getFirst(),city);}
    private void turn(){
        if(album() && stop().done() && minecraft.player!=null){
            var c=WildCamp.ALL.get(index);
            minecraft.player.connection.sendCommand("adventurer prints "+c.name().toLowerCase(java.util.Locale.ROOT));
            minecraft.gui.setScreen(null);
            return;
        }
        if(friend==null)return;
        school=!school;
        moving=false;
        names();
    }
    private void setRoute(Pin pick){
        route=pick.route();
        long ink=page.ink(route);
        var p=Minecraft.getInstance().player;
        stops=IntStream.range(0,route.size).mapToObj(i->menu() && p!=null?
            KitchenMap.place(p,page.here()?page.home():null,i,ink):route.stop(i,ink)).toArray(Stop[]::new);
        index=pick.index(ink);
        moving=pick.stop()<0;
        school=pick.school();
    }
    private void send(String action){
        if(minecraft.player!=null)minecraft.player.connection.sendCommand("adventurer register"+action);
        minecraft.gui.setScreen(null);
    }
    private void pin(){
        var pick=selected();
        send(pick.equals(marked)?" clear":" "+pick.command());
    }
    private Button key(int x,int y,int w,int h,String name,Runnable act){
        return addRenderableWidget(new Button(left+round(x*scale),top+round(y*scale),
            max(1,round(w*scale)),max(1,round(h*scale)),Component.literal(name),b->act.run(),s->s.get()){
            @Override protected void extractContents(GuiGraphicsExtractor g,int x,int y,float t){}
        });
    }

    @Override protected void init(){
        float fit=min((width-2F)/WIDTH,(height-2F)/HEIGHT);
        scale=fit<1?fit:fit>=2?2:fit>=1.5?1.5F:1;
        left=(width-round(WIDTH*scale))/2;
        top=(height-round(HEIGHT*scale))/2;
        drag=null;
        for(var r:MarinerRoute.COINS){
            int i=r.ordinal();
            int dim=ChartMedals.radius(i);
            medals[i]=key(ChartMedals.x(i)-dim,ChartMedals.y(i)-dim,dim*2+1,dim*2+1,r.title,()->{
                if(menu())step(i);
                else choose(i);
            });
        }
        for(var f:RelayHand.ALL){
            int i=f.id()-1;
            seals[i]=key(291+56*(i/2),199+36*(i%2),54,28,f.name(),()->step(i));
        }
        for(int i=0;i<signs.length;i++){
            var r=MarinerRoute.STREET.get(i);
            signs[i]=key(signX(i)-spacing()/2+1,198,spacing()-2,65,r.title,()->openSign(r));
        }
        for(var c:WildCamp.ALL){
            int i=c.slot();
            prints[i]=key(printX(i)-17,198,35,65,c.kind,()->step(i));
        }
        flip=key(354,11,35,19,"Meals",this::flip);
        mail=key(390,11,32,19,"Post",this::postmark);
        city=key(423,11,32,19,"City",this::streets);
        wild=key(456,11,34,19,"Wild",this::animals);
        previous=key(298,169,64,19,"Previous stop",()->step(index-1));
        next=key(444,169,64,19,"Next stop",()->step(index+1));
        track=key(371,169,64,19,"Mark",this::pin);
        reverse=key(296,272,81,19,"School",this::turn);
        letters=key(430,272,81,19,"Letters",()->send(""));
        out=key(122,276,22,19,"Zoom out",()->adjust(-1));
        in=key(241,276,22,19,"Zoom in",()->adjust(1));
        centre=key(148,276,89,19,"Find me",this::locate);
        close=key(494,13,22,19,"Close",this::onClose);
        names();
    }
    private String printedName(){return school?friend.name():stop().name();}
    private String instructions(){
        if(album()){
            var c=WildCamp.ALL.get(index);
            var b=SixPrints.read(minecraft.player);
            var q=b.get(c);
            if(q!=null && b.open() && stop().done()){
                return "First seen in "+q.place()+" at "+q.where().toShortString()+". "+
                    (b.choice()==c?"Leads":"Choose it to lead")+" at camp for "+c.gift+". Crouch and touch the fire empty-handed.";
            }
        }
        if(!school)return stop().hint();
        var q=Petition.ALL.get(index);
        String tail=CourtRoll.of(minecraft.player).filed(q)?"Ask them to gather the class.":
            CourtRoll.of(minecraft.player).offered(q)?"Show the cloth when you ask about the school.":"Visit the hearing for a grant.";
        return "The swallow can take you to "+q.road.title+". "+tail+" The map shows the arch in town.";
    }
    private void names(){
        flip.setMessage(Component.literal(menu()?"Back · G":"Meals · G"));
        mail.setMessage(Component.literal(post()?"Back · P":"Post · P"));
        city.setMessage(Component.literal(street()?"Back · V":"City · V"));
        wild.setMessage(Component.literal(album()?"Back · N":"Wild · N"));
        for(var c:WildCamp.ALL){
            var b=prints[c.slot()];
            b.active=b.visible=album();
            if(album())b.setMessage(Component.literal(c.kind+" · "+c.house+" · "+state(c)));
        }
        for(int i=0;i<signs.length;i++){
            signs[i].active=signs[i].visible=street();
            if(street()){
                var r=MarinerRoute.STREET.get(i);
                long ink=page.ink(r);
                signs[i].setMessage(Component.literal(r.title+" · "+tallies[i]+" · "+r.stop(r.suggest(ink),ink).name()));
            }
        }
        for(var f:RelayHand.ALL){
            int i=f.id()-1;
            var key=seals[i];
            key.active=key.visible=post();
            if(post())key.setMessage(Component.literal(f.name()+" · "+RelayLetters.of(f).headline()+
                (stops[i].done()?" · Printed":"")));
        }
        for(int i=0;i<medals.length;i++){
            medals[i].active=medals[i].visible=!post() && !street() && !album();
            String title=menu()?SchoolDish.ALL.get(i).title+" · "+SchoolDish.ALL.get(i).hall()+
                (stops[i].done()?" · Returned":""):MarinerRoute.COINS.get(i).title;
            medals[i].setMessage(Component.literal(title));
        }
        friend=route==MarinerRoute.COURT?CourtMap.read(minecraft.player).address(CourtRoll.of(minecraft.player),index):null;
        if(friend==null)school=false;
        reverse.active=reverse.visible=friend!=null || album() && stop().done();
        if(album())reverse.setMessage(Component.literal("Invite · K. "+WildCamp.ALL.get(index).gift));
        if(friend!=null)reverse.setMessage(Component.literal(school?"Hearing · K":"School · K. "+friend.name()));
        String tip=selected().equals(marked)?"Unmark":moving?"Follow":"Mark";
        track.setMessage(Component.literal(tip+". "+printedName()+". "+instructions()));
        centre.setMessage(Component.literal(page.here()?"Find me":"Centre stop"));
    }
    private void focus(){
        var q=stop().local();
        view=view.centre(q.getX()+.5,q.getZ()+.5);
        names();
    }
    private void openSign(MarinerRoute r){
        setRoute(new Pin(r,-1));
        focus();
        setFocused(signs[MarinerRoute.STREET.indexOf(r)]);
    }
    private void choose(int i){
        if(street()){
            int at=floorMod(MarinerRoute.STREET.indexOf(route)+i-route.ordinal(),signs.length);
            openSign(MarinerRoute.STREET.get(at));
            return;
        }
        if(menu() || post() || album()){
            if(i==route.ordinal()){setRoute(new Pin(route,-1));focus();}
            else step(index+Integer.signum(i-route.ordinal()));
            setFocused(album()?prints[index]:post()?seals[index]:medals[index]);
            return;
        }
        var r=MarinerRoute.COINS.get(floorMod(i,medals.length));
        setRoute(new Pin(r,-1));
        focus();
        setFocused(medals[route.ordinal()]);
    }
    private void step(int n){
        moving=false;
        school=false;
        index=floorMod(n,stops.length);
        focus();
    }
    private void adjust(int direction){
        int power=clamp(view.power()+direction,0,ChartView.MAX);
        if(view.power()!=power){
            view=new ChartView(power,0,0);
            focus();
        }
    }
    private void locate(){
        var q=stop().local();
        if(page.here() && minecraft.player!=null)q=minecraft.player.blockPosition().subtract(page.home());
        if(view.power()==0)view=new ChartView(1,0,0);
        view=view.centre(q.getX()+.5,q.getZ()+.5);
    }

    private double mapX(double gui){return (gui-left)/scale-MAP_X;}
    private double mapY(double gui){return (gui-top)/scale-MAP_Y;}
    private int near(double x,double y){
        int best=-1;
        double d=9.01;
        // Clicking a stack of marks repeatedly cycles the stops, so a
        // fighter a few blocks down the same rail remains reachable.
        for(int j=1;j<=stops.length;j++){
            int i=(index+j)%stops.length;
            var p=stops[i].local();
            double px=view.x(p.getX()+.5),pz=view.z(p.getZ()+.5);
            if(!ChartView.within(px,pz))continue;
            double distance=hypot(x-round(px),y-round(pz));
            if(distance<d){d=distance;best=i;}
        }
        return best;
    }

    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(dy==0)return false;
        double u=mapX(x),v=mapY(y);
        if(ChartView.within(u,v))view=view.zoom(dy>0?1:-1,u,v);
        else step(index+(dy<0?1:-1));
        return true;
    }
    @Override public boolean mouseClicked(MouseButtonEvent event,boolean twice){
        double x=mapX(event.x()),y=mapY(event.y());
        if(ChartView.within(x,y)){
            if(event.button()==InputConstants.MOUSE_BUTTON_LEFT){
                startX=x;startY=y;
                dragged=false;
                drag=view;
                return true;
            }
            if(event.button()==InputConstants.MOUSE_BUTTON_RIGHT){
                view=ChartView.CITY;
                return true;
            }
        }
        return super.mouseClicked(event,twice);
    }
    @Override public boolean mouseDragged(MouseButtonEvent event,double dx,double dy){
        if(drag==null)return super.mouseDragged(event,dx,dy);
        double x=mapX(event.x())-startX,y=mapY(event.y())-startY;
        if(hypot(x,y)>2)dragged=true;
        if(dragged)view=drag.drag(x,y);
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent event){
        if(drag==null || event.button()!=InputConstants.MOUSE_BUTTON_LEFT)return super.mouseReleased(event);
        drag=null;
        double x=mapX(event.x()),y=mapY(event.y());
        if(!dragged && ChartView.within(x,y)){
            int i=near(x,y);
            if(i>=0)step(i);
            else view=view.zoom(1,x,y);
        }
        return true;
    }
    @Override public boolean keyPressed(KeyEvent event){
        switch(event.key()){
            case InputConstants.KEY_LEFT -> step(index-1);
            case InputConstants.KEY_RIGHT -> step(index+1);
            case InputConstants.KEY_UP -> choose(route.ordinal()-1);
            case InputConstants.KEY_DOWN -> choose(route.ordinal()+1);
            case InputConstants.KEY_M -> pin();
            case InputConstants.KEY_G -> flip();
            case InputConstants.KEY_P -> postmark();
            case InputConstants.KEY_V -> streets();
            case InputConstants.KEY_N -> animals();
            case InputConstants.KEY_K -> turn();
            case InputConstants.KEY_F -> choose(route.ordinal());
            case InputConstants.KEY_R -> send("");
            case InputConstants.KEY_C -> locate();
            case InputConstants.KEY_MINUS -> adjust(-1);
            case InputConstants.KEY_EQUALS -> adjust(1);
            case InputConstants.KEY_HOME -> view=ChartView.CITY;
            case InputConstants.KEY_BACKSPACE -> send(" clear");
            default -> {return super.keyPressed(event);}
        }
        return true;
    }

    static void plate(GuiGraphicsExtractor g,int x,int y,int u,int v,int w,int h){
        g.blit(RenderPipelines.GUI_TEXTURED,PINS,x,y,u,v,w,h,256,128);
    }
    private void label(GuiGraphicsExtractor g,String s,int x,int y,int room,int colour,float size){
        int w=font.width(s);
        float f=min(size,room/(float)max(1,w));
        var pose=g.pose();
        pose.pushMatrix();
        pose.translate(x-round(f*w*.5F),y);
        pose.scale(f,f);
        g.text(font,Component.literal(s),0,0,colour,false);
        pose.popMatrix();
    }
    private void plateKey(GuiGraphicsExtractor g,Button key,String label,int x,int y,int u,int w){
        boolean lit=key.isHoveredOrFocused();
        if(u==0 && w<64){
            plate(g,x,y,0,lit?20:0,w-6,19);
            plate(g,x+w-6,y,58,lit?20:0,6,19);
        }else plate(g,x,y,u,lit?20:0,w,19);
        label(g,label,x+w/2,y+6,w-8,lit?WHITE:MILK,1);
    }
    private void map(GuiGraphicsExtractor g,double mx,double my){
        int detail=view.power();
        if(detail==0)g.blit(RenderPipelines.GUI_TEXTURED,CITY,MAP_X,MAP_Y,0,0,256,256,256,256);
        else g.blit(RenderPipelines.GUI_TEXTURED,STREET,MAP_X,MAP_Y,view.u(),view.v(),256,256,view.size(),view.size(),512,512);
        int lit=ChartView.within(mx,my)?near(mx,my):-1;
        for(int i=0;i<stops.length;i++){
            if(index==i)continue;
            var p=stops[i].local();
            double x=view.x(p.getX()+.5),z=view.z(p.getZ()+.5);
            if(!ChartView.within(x,z))continue;
            int x1=MAP_X+(int)round(x),y1=MAP_Y+(int)round(z);
            plate(g,x1-4,y1-4,88,stops[i].done()?94:56,9,9);
            if(i==lit)plate(g,x1-7,y1-12,48,86,15,20);
        }
        var q=stop().local();
        int u=(int)round(view.x(q.getX()+.5)),v=(int)round(view.z(q.getZ()+.5));
        if(ChartView.within(u,v))plate(g,MAP_X+clamp(u,5,250)-7,MAP_Y+clamp(v,11,249)-12,48,
            age%34<17?48:86,15,20);
        if(page.here() && minecraft.player!=null){
            var p=minecraft.player;
            double x=view.x(p.getX()-page.home().getX()),z=view.z(p.getZ()-page.home().getZ());
            if(ChartView.within(x,z)){
                var pose=g.pose();
                pose.pushMatrix();
                pose.translate(MAP_X+clamp((int)round(x),6,249),MAP_Y+clamp((int)round(z),6,249));
                pose.rotate((float)toRadians(p.getYRot()+180));
                plate(g,-7,-8,122,52,15,17);
                pose.popMatrix();
            }
        }
        label(g,"N",45,282,12,GOLD,1);
        String magnify=detail==0?"City":view.scale()+"x";
        label(g,magnify,84,282,53,GOLD,1);
        plateKey(g,out,"-",122,276,147,22);
        plateKey(g,in,"+",241,276,147,22);
        label(g,centre.getMessage().getString(),192,282,82,centre.isHoveredOrFocused()?WHITE:AQUA,1);
    }
    private String caption(double mx,double my){
        if(flip.isHovered())return "Meals · G";
        if(mail.isHovered())return "Post · P";
        if(city.isHovered())return "City stories · V";
        if(wild.isHovered())return "Field sketches · N";
        for(var b:album()?prints:street()?signs:post()?seals:medals)if(b.isHovered())return b.getMessage().getString();
        if(ChartView.within(mx,my)){
            int n=near(mx,my);
            if(n>=0)return stops[n].name();
            return view.power()>0?"Drag   ·   Right click resets":"Scroll or tap to zoom";
        }
        if(track.isHoveredOrFocused())return selected().equals(marked)?"Recall the swallow":
            moving?"Follow each new clue":"Stick to this stop";
        if(centre.isHoveredOrFocused())return page.here()?"Show my location":"Find the selected stop";
        if(album())return moving?"Sketches and prints · "+route.tally(page.ink(route)):"F · Next study";
        if(street())return moving?"Choose a hanging sign":"F · Follow the story";
        if(post())return moving?"Red · Clerk    Blue · Groom":"F · Follow the story";
        if(menu())return moving?"Choose a dish":"F · Follow next order";
        return moving?"Choose a coin or a stop":"Pick the coin to follow";
    }
    private void serving(GuiGraphicsExtractor g,int n,int x,int y,int w){
        g.blit(RenderPipelines.GUI_TEXTURED,FOOD[n],x,y,0,0,w,w,32,32,32,32);
    }
    private void stamp(GuiGraphicsExtractor g,int i,int x,int y,int w){
        int u=i/2*w,v=(w==56?0:112)+i%2*w;
        g.blit(RenderPipelines.GUI_TEXTURED,WAX,x,y,u,v,w,w,224,168);
    }
    private void witnesses(GuiGraphicsExtractor g){
        var b=new FirstPost((int)page.ink(route),java.util.List.of());
        for(var f:RelayHand.ALL){
            int i=f.id()-1,x=305+56*(i/2),y=213+36*(i%2);
            boolean lit=seals[i].isHoveredOrFocused();
            if(index==i || lit)g.blit(RenderPipelines.GUI_TEXTURED,PINS,x-14,y-14,0,index==i?42:80,
                29,29,37,37,256,128);
            stamp(g,i,x-14,y-14,28);
            if(marked!=null && marked.route()==route && marked.index(page.ink(route))==i)
                plate(g,x+2,y-16,48,48,15,20);
            String name=f.name().split(" ")[0];
            label(g,name,x+26,y-8,24,lit || index==i?WHITE:GOLD,1);
            int proof=b.proof(f.house());
            boolean picked=proof==(f.clerk()?1:2);
            String mark=stops[i].done()?picked?"Lead":"Note":picked?"Proof":b.heard(f)?"Heard":"Ask";
            label(g,mark,x+26,y+3,23,picked?WHITE:AQUA,.87F);
        }
    }
    private void guildSigns(GuiGraphicsExtractor g){
        g.blit(RenderPipelines.GUI_TEXTURED,ChartMedals.LACQUER,291,196,0,92,222,68,448,160);
        for(int i=0;i<signs.length;i++){
            var r=MarinerRoute.STREET.get(i);
            int x=signX(i);
            boolean raised=signs[i].isHoveredOrFocused() || route==r;
            int y=raised?198:201;
            ChartMedals.small(g,i,x,y);
            if(marked!=null && marked.route()==r)plate(g,x+4,y-3,48,48,15,20);
            label(g,signName(r),x,239,spacing()-3,raised?WHITE:GOLD,1);
            label(g,tallies[i].replace(" / ","/"),x,251,spacing()-5,route==r?MILK:AQUA,1);
            if(route==r)plate(g,x-3,257,89,57,7,7);
        }
    }
    private String state(WildCamp c){
        long n=page.ink(route);
        if((n&c.mark())!=0)return (n>>16&7)==c.slot()?"Lead":"Print";
        return (n>>8&c.mark())!=0?"Bring":(n&64)!=0?"Find":"Ask";
    }
    private void studies(GuiGraphicsExtractor g){
        g.blit(RenderPipelines.GUI_TEXTURED,ChartMedals.LACQUER,291,196,0,92,222,68,448,160);
        for(var c:WildCamp.ALL){
            int i=c.slot(),x=printX(i);
            boolean raised=prints[i].isHoveredOrFocused() || index==i;
            int y=raised?198:201;
            ChartMedals.portrait(g,i,x-18,y,36);
            if(marked!=null && marked.route()==route && marked.index(page.ink(route))==i)
                plate(g,x+4,y-3,48,48,15,20);
            var name=switch(c){
                case STAG->"Stag";
                case HARE->"Hare";
                case HEDGE->"Burr";
                case MOTH->"Moth";
                case FOX->"Fox";
                case MOSS->"Moss";
            };
            label(g,name,x,239,34,raised?WHITE:GOLD,1);
            label(g,state(c),x,251,34,stops[i].done()?GOLD:AQUA,1);
            if(i==index)plate(g,x-3,257,89,57,7,7);
        }
    }
    private void page(GuiGraphicsExtractor g,double mx,double my){
        int k=menu() || post()?index:route.ordinal();
        if(album())ChartMedals.portrait(g,index,292,13,64);
        else if(menu())serving(g,k,297,17,56);
        else if(post())stamp(g,k,297,17,56);
        else if(street())ChartMedals.sign(g,MarinerRoute.STREET.indexOf(route),297,17,56);
        else ChartMedals.print(g,k,297,17,true);
        plateKey(g,flip,menu()?"Back":"Meals",354,11,0,35);
        plateKey(g,mail,post()?"Back":"Post",390,11,0,32);
        plateKey(g,city,street()?"Back":"City",423,11,0,32);
        plateKey(g,wild,album()?"Back":"Wild",456,11,0,34);
        label(g,route.title,429,36,145,MILK,1.21F);
        String tag=album()?(stop().done()?"Print":"Study"):school?"Friend":stop().done()?"Done":menu()?SchoolDish.ALL.get(index).hall():moving?"Next":"Stop";
        label(g,tag+"  "+(index+1)+" / "+stops.length,429,61,144,AQUA,1);
        label(g,printedName(),402,86,178,stop().done()?PINE:RED,1.09F);
        var lines=font.split(Component.literal(instructions()),196);
        float factor=1;
        if(lines.size()>4){
            lines=font.split(Component.literal(instructions()),219);
            factor=.89F;
        }
        factor=min(factor,45F/max(1,lines.size()*10));
        var pose=g.pose();
        pose.pushMatrix();
        pose.translate(305,106+max(0,round((43-lines.size()*10*factor)*.5F)));
        pose.scale(factor,factor);
        for(int i=0;i<lines.size();i++)g.text(font,lines.get(i),0,10*i,INK,false);
        pose.popMatrix();
        String text="The swallow will meet you in town";
        var city=page.here()?page.home():route==MarinerRoute.COURT || menu()?CourtMap.read(minecraft.player).palace().orElse(null):null;
        var hungry=menu() && KitchenMap.delivering(page.ink(route),index)?KitchenMap.friend(minecraft.player,index):null;
        boolean toSchool=school || moving && friend!=null && CourtRoll.of(minecraft.player).offered(Petition.ALL.get(index))
            && !CourtRoll.of(minecraft.player).delivered(Petition.ALL.get(index));
        if((hungry!=null || toSchool || city!=null) && minecraft.player!=null){
            var target=hungry!=null?hungry.gate():toSchool?friend.gate():city.offset(stop().local());
            var d=target.subtract(minecraft.player.blockPosition());
            long dist=round(hypot(d.getX(),d.getZ()));
            String dir=dist<3?"Here":Whereabouts.heading(d.getX(),d.getZ())+" "+dist;
            text=(toSchool || hungry!=null?"School   ·   ":"")+dir+"   ·   "+target.toShortString();
        }
        label(g,text,403,155,195,NAVY,1);
        plateKey(g,previous,"< Prev",298,169,0,64);
        plateKey(g,track,selected().equals(marked)?"Unmark":moving?"Follow":"Mark",371,169,0,64);
        plateKey(g,next,"Next >",444,169,0,64);
        if(album())studies(g);
        else if(street())guildSigns(g);
        else if(post())witnesses(g);
        else for(int i=0;i<medals.length;i++){
            int x=ChartMedals.x(i),y=ChartMedals.y(i);
            boolean lit=medals[i].isHoveredOrFocused();
            if(i==k || lit){
                int radius=ChartMedals.radius(i)+1;
                g.blit(RenderPipelines.GUI_TEXTURED,PINS,x-radius,y-radius,0,i==k?42:80,
                    2*radius+1,2*radius+1,37,37,256,128);
            }
            if(menu()){
                serving(g,i,x-12,y-12,24);
                if(stops[i].done())label(g,"✓",x-8,y+4,10,AQUA,1);
            }else ChartMedals.print(g,i,x-14,y-14,false);
            if(marked!=null && (menu()?marked.route()==route && marked.index(page.ink(route))==i:
                marked.route().ordinal()==i))plate(g,x+2,y-16,48,48,15,20);
        }
        if(album() && reverse.visible){
            plateKey(g,reverse,"Invite · K",296,272,65,81);
            label(g,state(WildCamp.ALL.get(index)),404,278,45,GOLD,1);
        }else if(reverse.visible){
            plateKey(g,reverse,school?"Hearing · K":"School · K",296,272,65,81);
            label(g,school?"To town":"Go back",404,278,45,GOLD,1);
        }else label(g,caption(mx,my),360,278,130,GOLD,1);
        plateKey(g,letters,"Letters",430,272,65,81);
        plateKey(g,close,"x",494,13,147,22);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial){
        var pose=g.pose();
        pose.pushMatrix();
        pose.translate(left,top);
        pose.scale(scale,scale);
        g.blit(RenderPipelines.GUI_TEXTURED,FRAME,0,0,0,0,WIDTH,HEIGHT,WIDTH,HEIGHT);
        double x=mapX(mx),y=mapY(my);
        map(g,x,y);
        page(g,x,y);
        pose.popMatrix();
        super.extractRenderState(g,mx,my,partial);
    }
}
