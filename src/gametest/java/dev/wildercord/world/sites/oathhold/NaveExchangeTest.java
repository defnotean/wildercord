package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.LampWalkTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.EnumMap;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import static dev.wildercord.world.sites.oathhold.NavePage.*;
import static dev.wildercord.world.sites.oathhold.NaveStory.Line.*;

/** Hear Leah answer Kea, sit in, then follow the real note from the
 * lamp clip to Dor's hands and back. Skip a morning, reload with the
 * page in transit and revisit a week after the amendment. */
public class NaveExchangeTest extends LampWalkTest {
    private final NaveStory story=NaveStory.of(0);
    private final EnumMap<LoftFolk.Trade,UUID> cast=new EnumMap<>(LoftFolk.Trade.class);
    private final CopyOnWriteArrayList<String> sounds=new CopyOnWriteArrayList<>();
    private UUID visitor;
    private NavePage saved;
    private long garden;
    private int altar;
    private boolean signed;
    private final SoundEventListener ear=(clip,set,volume)->{
        var id=clip.getIdentifier().toString();
        if(!id.matches("wildercord:house_(hall_|behind_)?(turn|latch)") || Math.abs(clip.getX()-150.5)>4
            || Math.abs(clip.getY()-187.3)>.20 || Math.abs(clip.getZ()+98.5)>.3)return;
        sounds.add(id.substring(id.lastIndexOf('_')+1));
        System.out.println("NAVE heard "+id+" "+clip.getX()+" "+clip.getY()+" "+clip.getZ()+" "+clip.getVolume());
    };
    @Override protected int delay(boolean first){return first?61:8;}
    @Override protected int fieldOfView(){return 71;}
    @Override protected int distance(){return 7;}
    protected boolean unaided(){return false;}
    protected boolean introduce(){return false;}
    private String scene(String label){
        return "nave_"+(unaided()?"alone":introduce()?"name":"quiet")+"_"+label;
    }
    private OathholdCitizen actor(LoftFolk.Trade role){
        return (OathholdCitizen)level.getEntity(cast.get(role));
    }
    private NavePage order(){return of(actor(BEARER));}
    private NaveRelay visit(){return NavePage.visit(actor(BEARER));}
    private void find(){
        int count=0;
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(132,15,-113),pos(169,22,-77)))){
            var f=a.lamplighter();
            if(f==null || !f.nave() || f.street().ordinal()!=story.row())continue;
            check(f==story.role(f.trade()) && a.getName().getString().contains(f.name()),"cast "+f);
            var last=cast.putIfAbsent(f.trade(),a.getUUID());
            check(last==null || last.equals(a.getUUID()),"different "+f.name());
            count++;
        }
        check(count==3 && cast.size()==3,"incomplete cast "+cast);
    }
    private String trace(){
        var talk=visit();
        var s=new StringBuilder("t="+level.getGameTime()+" sky="+level.getOverworldClockTime()
            +" "+order()+" turn="+(talk==null?-1:talk.turn()));
        for(var role:cast.keySet()){
            var a=actor(role);
            s.append(" ").append(a.lamplighter().name()).append(" ").append(a.position()).append("/")
                .append(NaveTurn.action(NaveTurn.pose(a,level.getGameTime())));
        }
        return s.toString();
    }
    private void until(String label,int ticks,BooleanSupplier ok){
        for(int i=0;i<=ticks;i+=2){
            if(world.getServer().computeOnServer(s->ok.getAsBoolean()))return;
            if(i%420==0)server(()->System.out.println("NAVE "+label+" "+trace()));
            client.waitTicks(2);
        }
        server(()->check(false,label+" "+trace()));
    }
    private void show(){
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
        });
    }
    private void sit(boolean desk){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        var path=NavePath.at(story.role(BEARER),actor(BEARER).workplace());
        var mark=path.spot(desk,false).lerp(path.spot(desk,true),.5);
        var feet=mark.add(0,0,-2.08);
        var box=p.getBoundingBox().move(feet.subtract(p.position()));
        check(level.noCollision(p,box) && !level.noCollision(p,box.move(0,-.15,0)),"seat at "+feet);
        p.teleportTo(level,feet.x,feet.y,feet.z,Set.of(),0,14,false);
    }
    private void spoken(NaveStory.Line line){
        var id=cast.get(line.who);
        var key=story.key(line);
        boolean recording=NaveSpeech.matches(story,line);
        if(!recording && line.privateWord())return;
        client.waitFor(mc->{
            if(!(mc.level.getEntity(id) instanceof OathholdCitizen a))return false;
            if(NaveTurn.action(NaveTurn.pose(a,mc.level.getGameTime()))!=NaveTurn.TELL)return false;
            if(!recording)return StreetVoices.remark().equals(story.text(line));
            var heard=StreetVoices.status(a.getId());
            return heard!=null && key.equals(heard.key());
        },47);
        System.out.println("NAVE "+(recording?"voice ":"caption ")+key+" "+story.name(line.who));
    }
    private void hear(){
        until("Leah answers",579,()->visit()!=null && visit().turn()==2);
        server(()->{
            check(user().distanceToSqr(actor(BEARER))>36,"already heard Leah");
            sit(false);
            check(visit().near(user()),"can't join "+trace());
            check(NaveTurn.action(NaveTurn.pose(actor(CHOIR),level.getGameTime()))==NaveTurn.LISTEN,"wrong listener");
        });
        spoken(OFFER);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"forced menu");
        picture(scene("late"));
        until("waiting to decide",669,()->visit()!=null && visit().ready());
    }
    private int options(){return client.computeOnClient(mc->
        mc.gui.screen() instanceof ConversationScreen c?c.answerCount():-1);}
    private void confidence(){
        if(unaided())return;
        server(()->{
            var a=actor(CHOIR);
            a.mobInteract(user(),InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(user(),a) && visit()!=null,"couldn't sit beside Kea "+trace());
        });
        client.waitForScreen(ConversationScreen.class);client.waitTicks(5);
        check(options()==4,"missing the invitation");
        picture(scene("join"));pick(3);
        check(options()==3,"not entrusted");
        spoken(SECRET);picture(scene("confidence"));
        until("let Kea finish",176,()->!Utterance.speaking(actor(CHOIR)));
        server(()->check(order()==null && visit()!=null && visit().holds(user()),"a question became an order"));
        pick(introduce()?1:0);
        signed=introduce() && options()==3;
        if(introduce() && !signed){
            check(options()==2,"did not respect refusal");picture(scene("refused"));
            pick(0);
        }
        picture(scene("quote"));
        server(()->check(order()==null && NavePage.confidence(actor(CHOIR))==null,"signed too soon"));
        pick(0);
        server(()->{
            check(order()!=null && order().stage()==FOLDED && order().signed()==signed,"bad decision "+trace());
            privacy();
        });
        picture(scene("promise"));leave();
    }
    private void privacy(){
        var kept=NavePage.confidence(actor(CHOIR));
        check(unaided()?kept==null:kept!=null && kept.paper().equals(order().paper()) && kept.belongs(visitor),
            "lost private story "+trace());
        check(NavePage.confidence(actor(BEARER))==null && NavePage.confidence(actor(READER))==null,
            "shared the private story");
        check(SeedBook.page(user())==garden && LoftWatch.verse(user())==altar,"changed a moth quest");
    }
    private void inventory(){
        UUID singer=cast.get(CHOIR),lamp=cast.get(BEARER),reader=cast.get(READER);
        UUID paper=UUID.randomUUID(),other=UUID.randomUUID();
        var page=make(0,singer,lamp,paper,false,1);
        var singerBag=new SimpleContainer(1);
        var satchel=new SimpleContainer(1);
        var desk=new SimpleContainer(1);
        check(page.fold(singerBag),"expected page.fold(singerBag)");
        check(!page.fold(singerBag),"unexpected page.fold(singerBag)");
        var out=page.advance(OUTWARD,singer,1,0);
        satchel.setItem(0,new ItemStack(Items.EMERALD));
        check(!page.pass(out,singerBag,satchel),"unexpected page.pass(out,singerBag,satchel)");
        check(satchel.getItem(0).is(Items.EMERALD),"expected satchel.getItem(0).is(Items.EMERALD)");
        check(0==page.slot(singerBag),"expected 0 at page.slot(singerBag)");
        satchel.removeItem(0,1);
        check(!page.pass(out,singerBag,singerBag),"unexpected page.pass(out,singerBag,singerBag)");
        check(page.pass(out,singerBag,satchel),"expected page.pass(out,singerBag,satchel)");
        check(!page.pass(out,singerBag,satchel),"unexpected page.pass(out,singerBag,satchel)");
        var copy=make(0,singer,lamp,other,false,1);
        check(-1==copy.slot(satchel),"expected -1 at copy.slot(satchel)");
        var read=out.advance(UNREAD,reader,2,0);
        check(out.pass(read,satchel,desk),"expected out.pass(read,satchel,desk)");
        var ink=read.advance(WRITTEN,reader,2,MARGIN_MARK);
        check(read.annotate(ink,desk),"expected read.annotate(ink,desk)");
        check(!read.annotate(ink,desk),"unexpected read.annotate(ink,desk)");
        var back=ink.advance(RETURNING,reader,2,0);
        check(ink.pass(back,desk,satchel),"expected ink.pass(back,desk,satchel)");
        var returned=back.advance(HOME,singer,3,0);
        check(back.pass(returned,satchel,singerBag),"expected back.pass(returned,satchel,singerBag)");
        check(0==returned.slot(singerBag),"expected 0 at returned.slot(singerBag)");
        check(satchel.isEmpty() && desk.isEmpty(),"expected satchel.isEmpty() && desk.isEmpty()");
        check(1==singerBag.getItem(0).getCount(),"expected 1 at singerBag.getItem(0).getCount()");
        check(-1==page.slot(singerBag),"expected -1 at page.slot(singerBag)");
    }
    private void onlyOneCopy(){
        var page=order();
        check(page!=null,"missing page "+trace());
        for(var role:cast.keySet()){
            var a=actor(role);
            check((page.slot(a.getInventory())>=0)==page.holder().equals(a.getUUID()),"wrong holder "+trace());
        }
        check(page.slot(user().getInventory())<0,"stray copy");
    }
    private void waitFor(int stage){
        until("stage "+stage,1105,()->order()!=null && order().stage()==stage);
        server(()->{
            onlyOneCopy();privacy();
            System.out.println("NAVE delivery "+trace());
        });
    }
    private void recordContact(StreetSoundRoll film,int stage,OathholdCitizen a){
        if(!film.enabled() || unaided() || introduce())return;
        int entity=a.getId();
        for(int i=0;i<21;i++){
            int frame=i;
            client.runOnClient(mc->{
                if(!(mc.level.getEntity(entity) instanceof OathholdCitizen c))return;
                long t=mc.level.getGameTime();
                int cue=NaveTurn.pose(c,t);
                film.render(mc,scene(String.format(java.util.Locale.ROOT,"take_%d_%03d",stage,frame)),
                    "t="+t+" stage="+stage+" action="+NaveTurn.action(cue)+" age="+NaveTurn.age(cue));
            });
            client.waitTicks(2);
        }
    }
    private void touch(StreetSoundRoll film,int stage){
        var from=stage==OUTWARD?CHOIR:stage==WRITTEN || stage==RETURNING?READER:BEARER;
        var to=stage==OUTWARD || stage==RETURNING?BEARER:stage==HOME?CHOIR:READER;
        boolean ink=stage==WRITTEN;
        until("prepare "+stage,587,()->visit()!=null && visit().inHand() && order().stage()==stage-1
            && NaveTurn.age(NaveTurn.pose(actor(from),level.getGameTime()))>=12);
        server(()->{
            long t=level.getGameTime();
            int giver=NaveTurn.pose(actor(from),t);
            int receiving=NaveTurn.pose(actor(to),t);
            check(NaveTurn.action(giver)==(ink?NaveTurn.WRITE:NaveTurn.GIVE) && NaveTurn.hasSlip(giver),
                "wrong hand "+trace());
            check(ink || NaveTurn.action(receiving)==NaveTurn.TAKE && !NaveTurn.hasSlip(receiving),"early receipt");
            check(NaveTurn.age(giver)<NaveTurn.CONTACT,"missed the transfer");
            onlyOneCopy();
        });
        sounds.clear();
        if(film.enabled() && !unaided() && !introduce())
            recordContact(film,stage,world.getServer().computeOnServer(s->actor(from)));
        else picture(scene("give_"+stage));
        waitFor(stage);
        server(()->{
            long t=level.getGameTime();
            int frame=NaveTurn.pose(actor(to),t);
            check(NaveTurn.action(frame)==(ink?NaveTurn.WRITE:NaveTurn.TAKE)
                && NaveTurn.hasSlip(frame) && NaveTurn.age(frame)>=NaveTurn.CONTACT,"received without contact "+trace());
            check(ink || !NaveTurn.hasSlip(NaveTurn.pose(actor(from),t)),"duplicate paper "+trace());
        });
        picture(scene("receive_"+stage));
        String sound=to==BEARER?"latch":"turn";
        if(film.enabled()){
            client.waitFor(mc->!sounds.isEmpty(),12);
            check(sounds.size()==1 && sound.equals(sounds.getFirst()),"expected one "+sound+" at contact, heard "+sounds);
        }
    }
    @Override protected void record(){
        time(14526);
        place("pages",119,-201,183,-74,c->{highCity(c);OathholdPopulation.build(c);});
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view(scene("door"),150,18.62,-90.1,150,24.32,-133);
        loaded(150,16,-104);
        show();
        server(()->{
            find();visitor=user().getUUID();
            garden=SeedBook.page(user());altar=LoftWatch.verse(user());
            inventory();
            check(order()==null && visit()==null,"another service already in progress "+trace());
        });
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            time(1390);
            hear();confidence();
            touch(film,OUTWARD);
        }finally{client.runOnClient(mc->mc.getSoundManager().removeListener(ear));}
        until("Leah leaves",174,()->visit()==null);
        server(()->{
            saved=order();
            check(Life.history(actor(BEARER)).last(cast.get(CHOIR),PROMISE)!=null,"lost promise");
            check(mark(actor(CHOIR))==PLAIN && mark(actor(READER))==PLAIN,"premature marker");
            user().setGameMode(GameType.SPECTATOR);
            System.out.println("NAVE saving "+trace());
        });
    }
    private void service(long day){time(Math.toIntExact(day*24000+1390));}
    private void desk(StreetSoundRoll film){
        // The player returns after the appointed hour. The same page
        // must still be in the same person's bag.
        time(Math.toIntExact(saved.due()*24000+11900));
        client.waitTicks(42);
        server(()->{
            check(saved.equals(order()) && visit()==null,"missed service invented a delivery");
            onlyOneCopy();sit(true);
        });
        service(saved.due()+1);
        until("Dor's old plan",714,()->visit()!=null && visit().turn()==2);
        spoken(BEFORE);
        picture(scene("before"));
        touch(film,UNREAD);
        until("Leah shows Dor",206,()->visit()!=null && visit().turn()==3);
        spoken(EVIDENCE);
        touch(film,WRITTEN);
        boolean shared=world.getServer().computeOnServer(s->order().change()==MARGIN_MARK);
        until("Dor's answer",196,()->visit()!=null && visit().turn()==4);
        spoken(shared?COMMON:PERSONAL);
        server(()->{
            var reader=actor(READER);
            check(order().signed() || shared,"Dor named an anonymous sender");
            check(mark(reader)==order().change() && mark(actor(CHOIR))==PLAIN,"premature news");
            check((Life.history(reader).last(cast.get(CHOIR),REPORTED)!=null)==order().signed(),"unheard introduction");
            check(Life.history(reader).last(visitor,CONFIDENCE)==null,"reader learned the confidence");
        });
        touch(film,RETURNING);
        until("put away the pen",167,()->visit()==null);
        server(()->{
            check(order().due()==saved.due()+2 && saved.paper().equals(order().paper()),"lost a day "+trace());
            saved=order();sit(false);
        });
        service(saved.due());
        until("Leah returns",409,()->visit()!=null && visit().turn()==1);
        spoken(shared?MARGIN:TOKEN);
        touch(film,HOME);
        until("Kea answers",290,()->visit()!=null && visit().turn()==2);
        spoken(shared?RELIEF:MEETING);
        picture(scene("answer"));
        waitFor(SETTLED);
        server(()->{
            check(mark(actor(CHOIR))==mark(actor(READER)) && mark(actor(READER))==order().change(),"missing bookmark");
            check(Life.history(actor(CHOIR)).last(cast.get(BEARER),KEPT)!=null,"no delivery memory");
            check((Life.history(actor(CHOIR)).last(visitor,KEPT)!=null)==!unaided(),"wrong confidant");
            check(order().due()==saved.due()+7,"wrong interval");
            saved=order();
        });
    }
    private void afterwards(){
        service(saved.due()-1);
        client.waitTicks(57);
        server(()->check(saved.equals(order()) && visit()==null,"unearned reunion"));
        service(saved.due());
        until("another rehearsal",590,()->visit()!=null && visit().turn()==1);
        spoken(WEEK);picture(scene("week"));
        waitFor(FINISHED);
        server(()->check(Life.history(actor(CHOIR)).last(cast.get(BEARER),RETURN)!=null,"no memory of reunion"));
        var singer=story.role(CHOIR);
        meet(singer.name(),scene("return"),a->a.lamplighter()==singer);
        check(options()==(unaided()?4:5),"wrong private option count "+options());
        if(!unaided()){
            pick(4);
            spoken(THANKS);picture(scene("thanks"));
            until("Kea finishes",198,()->!Utterance.speaking(actor(CHOIR)));
            pick(0);
        }
        pick(3);picture(scene("notice"));pick(0);
        pick(0);picture(scene("moths"));
        server(()->{
            check(FolkTalk.book(user()).find(new LoftVoice(actor(CHOIR)).key())>0,"old interview lost");
            privacy();onlyOneCopy();
            System.out.println("NAVE complete "+trace());
        });
        leave();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,287);
            client.waitTicks(57);
            again.getServer().runOnServer(s->{
                level=s.overworld();find();
                check(visitor.equals(user().getUUID()) && saved.equals(order()),"page did not reload "+trace());
                privacy();onlyOneCopy();
            });
            show();
            client.runOnClient(mc->mc.getSoundManager().addListener(ear));
            try(var film=new StreetSoundRoll(client)){desk(film);}
            finally{client.runOnClient(mc->mc.getSoundManager().removeListener(ear));}
            afterwards();
        }
    }
}
