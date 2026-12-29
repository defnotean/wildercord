package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.LandingNote.*;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;

/** Production stairs, both corners, all five named runners. Advance the
 * calendar between visits, never the query, exchange, hand, movement or
 * response clocks. The actual public trip straddles a world restart. */
public class LandingExchangeTest extends CrewWalkTest {
    protected int offered(){return SUGAR;}
    private final UUID[] cast=new UUID[LADY+1];
    private final LandingNote[] saved=new LandingNote[LADY+1];
    private UUID visitor;
    private int method;
    private final CopyOnWriteArrayList<String> knocks=new CopyOnWriteArrayList<>();
    private String scene(String step){return "landing_"+offered()+"_"+step;}
    @Override protected int fieldOfView(){return 69;}
    private OathholdCitizen runner(int seat){
        var c=(OathholdCitizen)level.getEntity(cast[seat]);
        check(c!=null && c.runner()==BowlRoad.link(seat),"absent runner "+seat);
        return c;
    }
    private void people(){
        var bounds=new AABB(pos(-168,-2,-84),pos(-121,24,-24));
        for(int i=PEAR;i<=LADY;i++){
            var role=BowlRoad.link(i);
            var local=level.getEntitiesOfClass(OathholdCitizen.class,bounds,c->c.runner()==role);
            check(local.size()==1,"cast "+role.name()+" count "+local.size());
            var member=local.getFirst();
            check(member.getName().getString().startsWith(role.name()),member.getName().getString());
            if(cast[i]!=null)check(cast[i].equals(member.getUUID()),"replaced "+role.name());
            cast[i]=member.getUUID();
        }
    }
    private String trace(){
        var line=new StringBuilder("game="+level.getGameTime()+" sky="+level.getOverworldClockTime());
        for(int i=PEAR;i<=LADY;i++){
            var c=runner(i);
            line.append(" ").append(i).append(" ").append(c.position()).append(" pass=").append(c.lastExchange())
                .append(" active=").append(c.onBowlRoad()).append(" step=").append(stage(i))
                .append(" mark=").append(seam(c)).append(" clock=").append(c.chorusTime());
        }
        return line.toString();
    }
    private int stage(int n){var mark=read(runner(n));return mark==null?0:mark.stage();}
    private void until(String label,int ticks,BooleanSupplier good){
        for(int i=0;i<=ticks;i+=2){
            if(world.getServer().computeOnServer(s->good.getAsBoolean()))return;
            if(i%625==0)server(()->System.out.println("LANDING "+label+" "+trace()));
            client.waitTicks(2);
        }
        server(()->check(false,label+" timeout "+trace()));
    }
    private void show(){
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
        });
    }
    private int options(){
        return client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?c.answerCount():-1);
    }
    private void focus(int edge){
        var place=BowlRoad.link(edge).to();
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            var eye=pos(place.x(),place.deck()+2.581,place.z());
            boolean north=edge<FOX;
            var there=eye.add(north?2.612:0,0,north?0:2.686);
            p.teleportTo(level,there.x,there.y-p.getEyeHeight(),there.z,Set.of(),north?90:180,7,false);
        });
        client.waitTicks(8);
    }
    private void listen(LandingLine line){
        boolean voice=line.recorded();
        if(line.personal && !voice)return;
        client.waitFor(mc->{
            if(!(mc.level.getEntity(cast[line.seat]) instanceof OathholdCitizen c))return false;
            if(!voice)return StreetVoices.remark().equals(line.words);
            var heard=StreetVoices.status(c.getId());
            return heard!=null && line.key().equals(heard.key());
        },46);
        System.out.println("LANDING "+(voice?"voice ":"caption ")+line.key()+" "+line.speaker());
    }
    private void verifyCargo(){
        check(BreadRun.note(user())==0 && FamilySupper.page(user())==0,"spent the visitor's bowl");
        var pack=new SimpleContainer(41);
        var sugar=new ItemStack(Items.SUGAR);
        sugar.set(DataComponents.CUSTOM_NAME,Component.literal("Winter"));
        pack.setItem(1,sugar);pack.setItem(40,new ItemStack(Items.SUGAR));
        check(LandingInvite.sugar(pack)==-1,"named or equipped sugar");
        pack.setItem(28,new ItemStack(Items.SUGAR,2));
        check(LandingInvite.sugar(pack)==28 && pack.getItem(28).getCount()==2,"plain sugar check spent it");
        check(user().getInventory().getItem(9).has(DataComponents.CUSTOM_NAME),"lost Winter");
    }
    private void ask(String label){
        meet(BowlRoad.link(PEAR).name(),scene(label),a->a.runner()==BowlRoad.link(PEAR));
        check(options()==4,"tray options "+options());
        pick(3);
        server(()->{
            var pear=runner(PEAR);
            check(FolkTalk.listening(user(),pear) && pear.onBowlRoad(),"dropped pot to talk "+trace());
        });
    }
    private void advice(){
        ask("first");
        check(options()==4,"no choices");
        listen(LandingLine.CONFIDENCE);
        pick(0);
        check(options()==3,"no review");
        pick(0);
        check(options()==2,"named sugar taken");
        picture(scene("decline_named"));
        leave();
        server(()->{
            check(turn(runner(PEAR)).empty() && stage(PEAR)==OPEN,"retained quote");
            verifyCargo();
        });
        ask("again");
        pick(offered()==TAP?1:2);
        server(()->check(stage(PEAR)==OPEN,"a question made a promise"));
        picture(scene("confirm"));
        pick(0);leave();
        if(offered()==TAP){
            server(()->check(stage(PEAR)==HELD && read(runner(PEAR)).way()==TAP,"lost advice"));
            return;
        }
        var promised=world.getServer().computeOnServer(s->read(runner(PEAR)));
        check(promised.stage()==WAITING && promised.belongs(visitor),"promise "+promised);
        server(()->user().getInventory().setItem(13,new ItemStack(Items.SUGAR,2)));
        time(Math.toIntExact(promised.due()-1200));
        ask("deliver");
        check(options()==2,"no delivery");
        pick(0);
        if(offered()==LATE)time(Math.toIntExact(promised.due()));
        pick(0);
        server(()->{
            verifyCargo();
            int left=user().getInventory().getItem(13).getCount();
            check(left==(offered()==LATE?2:1),"gift count "+left);
            var after=read(runner(PEAR));
            check(offered()==LATE?after.equals(promised):
                after.stage()==HELD && after.promise()==KEPT_WORD,"promise outcome "+after);
        });
        picture(scene("delivered"));leave();
    }
    private void contact(int n){
        var l=runner(n);
        var r=runner(n+1);
        long pass=l.lastExchange();
        check(pass>=0 && pass==r.lastExchange() && !l.runner().beat(pass).up(),"wrong handoff "+trace());
        long age=level.getGameTime()-pass;
        check(age>=AT-BowlRoad.MEET && age<59,"wrong age "+trace());
        check(l.distanceToSqr(r)<3.32 && l.hasLineOfSight(r),"out of reach "+trace());
        check(role(l.chorusTime())!=0 && LandingTurn.at(l.chorusTime())==pass+AT-BowlRoad.MEET,"no contact cue "+trace());
    }
    private void climb(){
        for(int i=PEAR;i<LADY;i++){
            int n=i;
            focus(n);
            until("send "+n,1100,()->stage(n)==SENT);
            server(()->{
                contact(n);
                method=read(runner(PEAR)).way();
                var high=read(runner(n+1));
                check(high.stage()==(n==MINA?TABLE:HELD) && high.way()==method,"wrong flight "+trace());
                check(high.visitor().equals(dev.wildercord.folk.LifeHistory.NONE),"shared private name");
                check(Life.history(runner(n)).last(cast[n+1],PROMISE)!=null,"unrecorded handoff");
                check(Life.history(runner(n+1)).last(cast[n],SHARED)!=null,"missing listener");
                check(n==MINA || stage(n+2)==0,"news got ahead of the runners");
                check(stage(PEAR)==SENT,"Pear learned the answer early");
            });
            listen(LandingLine.out(n,method));
            picture(scene("send_"+n));
        }
    }

    @Override protected void record(){
        street(scene("stair"),-179,-95,-108,-9);
        view("first_landing",-127.39,10.58,-40,-130,10.33,-40);
        loaded(-130,16,-56);show();
        server(()->{
            people();visitor=user().getUUID();
            user().getInventory().clearContent();
            var sweet=new ItemStack(Items.SUGAR);
            sweet.set(DataComponents.CUSTOM_NAME,Component.literal("Winter"));
            user().getInventory().setItem(9,sweet);
            verifyCargo();
        });
        until("opening",1900,()->stage(PEAR)==OPEN);
        listen(LandingLine.PLACE);
        picture(scene("overhear"));
        until("quiet",220,()->speech(runner(PEAR))==null);
        if(offered()==0){
            var n=world.getServer().computeOnServer(s->read(runner(PEAR)));
            time(Math.toIntExact(n.due()));
        }else advice();
        climb();
        server(()->{
            for(int i=PEAR;i<=LADY;i++)saved[i]=read(runner(i));
            check(saved[PEAR].belongs(visitor)==(offered()!=0),"wrong helper");
            if(offered()==0)check(FolkTalk.book(user()).find("tray/21")==0,"uninvited player");
            if(offered()==LATE)check(saved[PEAR].promise()==LATE && method==TAP &&
                Life.history(runner(PEAR)).last(visitor,FORGOT)!=null,"forgotten deadline");
            if(offered()==SUGAR)check(method==SUGAR && Life.history(runner(PEAR)).last(visitor,KEPT)!=null,
                "unremembered promise");
            verifyCargo();
            System.out.println("LANDING at supper "+trace());
        });
    }

    private void answer(){
        focus(MINA);
        var ear=(SoundEventListener)(clip,set,volume)->{
            var key=clip.getIdentifier().toString();
            if(!key.matches("wildercord:house_(hall_|behind_)?knock") ||
                Math.abs(clip.getX()+145.5)>1.82 || Math.abs(clip.getZ()+72.5)>1.36 ||
                Math.abs(clip.getY()-187.1)>.76)return;
            knocks.add(key);
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            time(Math.toIntExact(saved[LADY].due()));
            until("reply by the door",1010,()->stage(MINA)==BACK);
            server(()->{
                contact(MINA);
                check(stage(PEAR)==SENT && stage(FOX)==SENT,"word travelled by itself");
            });
            listen(LandingLine.back(LADY,method));
            if(film.enabled()){
                for(int n=0;n<29;n++){
                    int frame=n;
                    client.runOnClient(mc->{
                        if(mc.level.getEntity(cast[LADY]) instanceof OathholdCitizen lady){
                            long t=mc.level.getGameTime();
                            film.render(mc,scene(String.format(java.util.Locale.ROOT,"reply_%03d",frame)),
                                "t="+t+" age="+(t-LandingTurn.at(lady.chorusTime()))+" stitch="+seam(lady));
                        }
                    });
                    client.waitTicks(1);
                }
                check(knocks.size()==(method==TAP?3:0),"sounds at the tray "+knocks);
            }
            picture(scene("two_places"));
        }finally{client.runOnClient(mc->mc.getSoundManager().removeListener(ear));}
        for(int i=FOX;i>=PEAR;i--){
            int n=i;
            focus(n);
            until("reply "+n,946,()->stage(n)==BACK);
            server(()->{
                contact(n);
                check(stage(n+1)==SEWN && seam(runner(n))==(method==TAP?WOOD:MINT),"lost stitch "+trace());
                check(Life.history(runner(n)).last(cast[n+1],KEPT)!=null,"no reply received");
                check(n==PEAR || stage(PEAR)==SENT,"Pear guessed the answer");
            });
            listen(LandingLine.back(n+1,method));
            picture(scene("reply_"+n));
        }
        until("Pear answers",855,()->stage(PEAR)==SEWN);
        listen(LandingLine.back(PEAR,method));
        server(()->{
            for(int i=PEAR;i<=LADY;i++){
                check(stage(i)==SEWN && seam(runner(i))==(method==TAP?WOOD:MINT),"wrong marker "+trace());
            }
            check(Life.history(runner(PEAR)).last(cast[SORREL],FIRST_SUCCESS)!=null,"no mutual success");
        });
    }
    private void visit(){
        long due=world.getServer().computeOnServer(s->read(runner(PEAR)).due());
        time(Math.toIntExact(due-DAY));
        client.waitTicks(72);
        server(()->check(stage(PEAR)==SEWN,"early reminder"));
        time(Math.toIntExact(due));
        until("a week later",986,()->stage(PEAR)==WEEK);
        listen(method==TAP?LandingLine.WEEK_TAP:LandingLine.WEEK_MINT);
        picture(scene("week"));
        until("last word",181,()->speech(runner(PEAR))==null && speech(runner(SORREL))==null);
        if(offered()!=0){
            ask("return");
            if(offered()==LATE){
                listen(LandingLine.DISAPPOINTED);
                check(options()==2,"no apology");
                pick(0);listen(LandingLine.APOLOGY);
                server(()->check(read(runner(PEAR)).promise()==MENDED &&
                    Life.history(runner(PEAR)).last(visitor,APOLOGY)!=null,"no reconciliation"));
            }else listen(method==TAP?LandingLine.THANK_TAP:LandingLine.THANK_MINT);
            picture(scene("remembered"));leave();
        }
        server(()->{
            verifyCargo();
            check(read(runner(PEAR)).way()==method && stage(PEAR)==WEEK,"changed method");
            check(Life.history(runner(PEAR)).last(cast[SORREL],RETURN)!=null,"unremembered return");
            if(offered()==0)check(!read(runner(PEAR)).belongs(visitor) &&
                FolkTalk.book(user()).find("tray/21")==0,"invented helper");
            System.out.println("LANDING completed mode="+offered()+" method="+method+" "+trace());
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,299);
            client.waitTicks(71);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                people();
                check(user().getUUID().equals(visitor),"changed visitor");
                for(int i=PEAR;i<=LADY;i++)check(saved[i].equals(read(runner(i))),"changed record "+i);
                verifyCargo();
            });
            show();answer();visit();
        }
    }
}
