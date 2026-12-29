package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.HighCourtTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.HearingBook.*;
import static dev.wildercord.world.sites.oathhold.HearingLines.Line;

/** The Tor sisters and Ila Quill. Leave an estimate unanswered, come
 * back, try the near or distant signal, and leave a private interview
 * halfway through. A public decision never gives the visitor a grant. */
public class HearingExchangeTest extends HighCourtTest {
    private final EnumMap<Petition,UUID[]> cast=new EnumMap<>(Petition.class);
    private final EnumMap<Petition,HearingBook> archived=new EnumMap<>(Petition.class);
    private final CopyOnWriteArrayList<String> impacts=new CopyOnWriteArrayList<>();
    private Petition road;
    private HearingLines story;
    private UUID visitor;
    private HearingRoute path;
    protected List<Petition> roads(){return List.of(Petition.SKY);}
    protected int requested(){return CLOSE;}
    protected boolean late(){return false;}
    private boolean full(){return roads().size()==1;}
    private boolean chosen(){return requested()!=0 && !late();}
    @Override protected int fieldOfView(){return 71;}
    private String scene(String label){
        return "hearing_"+road.road.slot+"_"+(late()?"late":requested()==0?"local":requested()==1?"near":"far")+"_"+label;
    }
    private void select(Petition p){
        road=p;story=HearingLines.forRoad(p);
        server(()->{
            var people=cast.computeIfAbsent(p,k->new UUID[3]);
            for(int i=0;i<3;i++){
                var f=story.role(i);
                var a=f.post();
                var zone=AABB.ofSize(pos(a.lx(),17,a.lz()),18,5,i==2?62:13);
                var here=level.getEntitiesOfClass(OathholdCitizen.class,zone,c->c.atCourt()==f);
                check(here.size()==1,"missing "+f.name()+" "+here.size());
                var who=here.getFirst();
                check(who.getName().getString().equals(f.name()),"wrong speaker");
                check(people[i]==null || people[i].equals(who.getUUID()),"different "+f.name());
                people[i]=who.getUUID();
            }
            path=HearingRoute.at(story.role(2),person(2).workplace(),p);
            check(person(0).workplace().equals(path.position(story.role(0))),"wrong room");
            check(position()==null || position().equals(archived.get(p)),"unexpected hearing "+position());
        });
    }
    private OathholdCitizen person(int i){return (OathholdCitizen)level.getEntity(cast.get(road)[i]);}
    private HearingSession room(){return active(person(0));}
    private HearingBook position(){return HearingBook.at(person(0));}
    private String trace(){
        var room=room();
        var out=new StringBuilder(road+" t="+level.getGameTime()+" sky="+level.getOverworldClockTime()+
            " "+position()+" turn="+(room==null?-1:room.turn()));
        for(int i=0;i<3;i++){
            var a=person(i);
            out.append(" ").append(a.atCourt().name()).append(" ").append(a.position()).append("/")
                .append(HearingTurn.action(HearingTurn.pose(a,level.getGameTime())));
        }
        return out.toString();
    }
    private void until(String label,int ticks,BooleanSupplier condition){
        for(int i=0;i<=ticks;i+=2){
            if(world.getServer().computeOnServer(s->condition.getAsBoolean()))return;
            if(i%420==0)server(()->System.out.println("ARCH "+label+" "+trace()));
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
    private void approach(boolean trial){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);p.getInventory().setSelectedSlot(8);
        var centre=path.centre();
        var spot=centre.add((road.outside()?4.681:4.927)*road.side,0,trial?4.29:2.697);
        var box=p.getBoundingBox().move(spot.subtract(p.position()));
        check(level.noCollision(p,box) && !level.noCollision(p,box.move(0,-.16,0)),"no ground "+spot);
        p.teleportTo(level,spot.x,spot.y,spot.z,Set.of(),trial?180:180+road.side*4,11,false);
    }
    private void service(long day){
        time(Math.toIntExact(day*24000+HearingRoute.opens(road)+54));
    }
    private void hear(Line line){
        boolean recorded=HearingSpeech.recording(story,line);
        if(!recorded && line.personal())return;
        UUID id=cast.get(road)[line.who];
        client.waitFor(mc->{
            if(!(mc.level.getEntity(id) instanceof OathholdCitizen a))return false;
            int frame=HearingTurn.pose(a,mc.level.getGameTime());
            if(HearingTurn.action(frame)!=HearingTurn.SPEAK)return false;
            if(!recorded)return StreetVoices.remark().equals(story.text(line));
            var state=StreetVoices.status(a.getId());
            return state!=null && state.key().equals(story.key(line));
        },48);
        System.out.println("ARCH "+(recorded?"voice ":"text ")+story.key(line)+" "+story.role(line.who).name());
    }
    private void noGrant(){
        check(CourtRoll.of(user()).equals(CourtRoll.EMPTY),"public action claimed the grant");
        check(user().getInventory().countItem(AuraWorld.AURA_SHARD)==0,"early payment");
    }
    private int options(){
        return client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?c.answerCount():-1);
    }
    private void ask(boolean far){
        server(()->{
            approach(false);
            check(person(0).distanceToSqr(user())<9,"too far to greet");
            person(0).mobInteract(user(),InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(user(),person(0)) && room()!=null && room().near(user()),"refused "+trace());
        });
        client.waitForScreen(ConversationScreen.class);client.waitTicks(4);
        check(options()==2,"missing live reply "+options());
        pick(1);
        check(options()==3,"no seat");
        pick(far?1:0);
        check(options()==3,"missing review");
        server(()->{
            check(room().holds(person(0),user()) && position()==null,"an estimate committed the pair");
            noGrant();
        });
    }
    private void intervene(){
        ask(requested()==CLOSE);
        picture(scene("first_offer"));
        if(late()){
            until("seat expired",376,()->position()!=null);
            pick(0);picture(scene("stale"));
            server(()->{
                check(!helped(person(0),user()) && !helped(person(1),user()),"stale recommendation accepted");
                noGrant();
            });
            leave();return;
        }
        leave();
        server(()->check(room()!=null && !room().holds(person(0),user()) && position()==null,"close held the seat"));
        ask(requested()==FAR);
        pick(1);pick(requested()==FAR?1:0);
        picture(scene("review"));
        pick(0);
        server(()->{
            check(position()!=null && position().stage()==AGREED && position().plan()==requested(),
                "missing consent "+trace());
            check(helped(person(0),user()) && helped(person(1),user()),"wrong helper");
            noGrant();
        });
        picture(scene("yes"));leave();
    }
    private void opening(){
        server(()->{
            var mark=path.centre();
            user().setGameMode(GameType.SPECTATOR);
            user().teleportTo(level,mark.x,mark.y,mark.z+10.91,Set.of(),180,7,false);
        });
        service(0);
        until("the second speaker",780,()->room()!=null && room().turn()==2);
        server(()->{
            check(user().distanceToSqr(person(1))>36,"early audience");
            check(active(person(2))==room() && active(person(1))==room(),"unpaired actors");
            for(int i=0;i<3;i++)
                check(person(i).distanceToSqr(path.mark(i,false))<.001,"missing actor "+trace());
            approach(false);
        });
        hear(Line.ANSWER);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"forced conversation");
        picture(scene("overheard"));
        until("usher replies",242,()->room()!=null && room().turn()==3);
        hear(Line.NOTICE);
        until("seeking advice",797,()->room()!=null && room().floor());
        if(requested()!=0)intervene();
        until("public decision",689,()->position()!=null && room()==null);
        server(()->{
            var saved=position();
            check(saved.equals(HearingBook.at(person(1))) && saved.due()==1,"lost agreement "+trace());
            check(ribbon(person(0))==0 && ribbon(person(1))==0,"premature marks");
            check(helped(person(0),user())==chosen(),"wrong helper "+trace());
            check(Life.history(person(0)).last(person(1).getUUID(),PROMISE)!=null,"missing promise");
            noGrant();
            archived.put(road,saved);
            System.out.println("ARCH waiting "+trace());
        });
    }
    private void personal(int i,boolean record){
        var actor=story.role(i);
        meet(actor.name(),scene("side_"+i+"_"+record),a->a.atCourt()==actor);
        check(options()>=3,"missing private route");
        pick(options()-1);
        check(options()==2,"missing specific confirmation");
        hear(i==0?Line.KITCHEN:Line.LESSON);
        picture(scene("private_"+i+"_"+record));
        server(()->check(!CourtRoll.of(user()).heard(road,i==1),"reading counted as consent"));
        if(!record){leave();return;}
        until("finish the explanation",273,()->!Utterance.speaking(person(i)));
        pick(0);
        server(()->check(CourtRoll.of(user()).heard(road,i==1) && !CourtRoll.of(user()).offered(road),
            "recording the claim spent the grant"));
    }
    @Override protected void record(){
        buildHall();show();
        server(()->visitor=user().getUUID());
        for(var p:roads()){select(p);opening();}
        if(full())personal(0,false);
        server(()->{noGrant();user().setGameMode(GameType.SPECTATOR);});
    }
    private void demonstration(){
        var saved=archived.get(road);
        boolean far=saved.plan()==FAR;
        server(()->approach(true));
        service(saved.due());
        until("actual rehearsal",549,()->room()!=null && room().turn()==1);
        hear(Line.TEST);
        server(()->{
            var who=person(2);
            check(who.distanceToSqr(path.mark(2,far))<.001,"usher at the wrong distance");
            check(position().equals(saved),"rushed trial");
        });
        until("the test",280,()->room()!=null && room().turn()==2);
        hear(far?Line.SIGN:Line.DETAIL);
        int leader=far?1:0;
        UUID id=cast.get(road)[leader];
        until("lift",280,()->HearingTurn.action(HearingTurn.pose(person(leader),level.getGameTime()))==HearingTurn.TRY);
        var centre=path.centre();
        var ear=(SoundEventListener)(clip,set,volume)->{
            var key=clip.getIdentifier().toString();
            if(!key.matches("wildercord:house_(hall_|behind_)?(turn|latch)") ||
                Math.abs(clip.getZ()-centre.z)>1.65 || Math.abs(clip.getY()-centre.y-1.2)>.31 ||
                Math.abs(clip.getX()-centre.x)>7.4)return;
            impacts.add(key.substring(key.lastIndexOf('_')+1));
            System.out.println("ARCH heard "+key+" "+clip.getX()+" "+clip.getY()+" "+clip.getZ()+" "+clip.getVolume());
        };
        impacts.clear();
        client.runOnClient(mc->mc.getSoundManager().addListener(ear));
        try(var film=new StreetSoundRoll(client)){
            if(film.enabled() && chosen() && full()){
                for(int i=0;i<32;i++){
                    int frame=i;
                    client.runOnClient(mc->{
                        var who=mc.level.getEntity(id);
                        long now=mc.level.getGameTime();
                        if(who instanceof OathholdCitizen citizen){
                            int pose=HearingTurn.pose(citizen,now);
                            film.render(mc,scene(String.format(java.util.Locale.ROOT,"turn_%03d",frame)),
                                "t="+now+" age="+HearingTurn.age(pose)+" ribbon="+HearingTurn.ribbon(pose));
                        }
                    });
                    client.waitTicks(2);
                }
            }else picture(scene("raise"));
            until("witness mark",142,()->position().stage()==TESTED);
            server(()->{
                long now=level.getGameTime();
                int pose=HearingTurn.pose(person(leader),now);
                check(HearingTurn.action(pose)==HearingTurn.TRY && HearingTurn.age(pose)>=HearingTurn.NOD,
                    "early or missing trial "+trace());
                check(ribbon(person(0))==saved.plan() && ribbon(person(1))==saved.plan() && ribbon(person(2))==0,
                    "wrong marks "+trace());
                var memory=Life.history(person(leader)).last(person(1-leader).getUUID(),FIRST_SUCCESS);
                check(memory!=null,"unremembered trial");
                noGrant();
            });
            client.waitFor(mc->mc.level.getEntity(id) instanceof OathholdCitizen worker &&
                HearingTurn.ribbon(HearingTurn.pose(worker,mc.level.getGameTime()))==saved.plan(),65);
            picture(scene("mark"));
            if(film.enabled()){
                client.waitFor(mc->!impacts.isEmpty(),8);
                check(impacts.equals(List.of(far?"turn":"latch")),"expected one contact "+impacts);
            }
        }finally{client.runOnClient(mc->mc.getSoundManager().removeListener(ear));}
        until("changed view",308,()->room()!=null && room().turn()==3);
        hear(far?Line.DISTANCE:Line.DISCOVERY);
        picture(scene("answer"));
        until("the ruling",565,()->position().stage()==SEEN && room()==null);
        server(()->{
            check(position().equals(HearingBook.at(person(1))) && position().due()==saved.due()+7,"wrong day "+trace());
            for(int i=0;i<2;i++)check(Life.history(person(i)).last(person(1-i).getUUID(),KEPT)!=null,
                "one-sided outcome");
            noGrant();archived.put(road,position());
            System.out.println("ARCH tried "+trace());
        });
    }
    private void reunion(){
        var trial=archived.get(road);
        service(trial.due()-1);client.waitTicks(66);
        server(()->{
            check(room()==null && position().equals(trial),"repeated rehearsal");
            approach(false);
        });
        service(trial.due());
        until("a week later",608,()->room()!=null && room().turn()==1);
        hear(Line.LATER);picture(scene("week"));
        until("last word",282,()->room()!=null && room().turn()==2);
        hear(Line.LAST);
        until("return",306,()->position().stage()==RECALLED && room()==null);
        server(()->{
            noGrant();
            check(Life.history(person(1)).last(person(0).getUUID(),RETURN)!=null,"missing reunion");
        });
        personal(0,true);leave();
        personal(1,true);pick(0);picture(scene("compare"));pick(1);
        server(()->{
            var roll=CourtRoll.of(user());
            check(roll.both(road) && roll.offered(road) && roll.drill(road),"no official petition");
            check(!roll.delivered(road) && !roll.filed(road) && roll.count()==0
                && user().getInventory().countItem(AuraWorld.AURA_SHARD)==0,"advance payment");
            check(position().plan()==trial.plan(),"a grant changed the public trial");
            System.out.println("ARCH private choice "+trace());
        });
        leave();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,299);
            client.waitTicks(57);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(user().getUUID().equals(visitor),"new visitor");
                noGrant();
            });
            show();
            for(var q:roads()){
                select(q);
                server(()->{
                    check(archived.get(road).equals(position()) && position().equals(HearingBook.at(person(1))),
                        "agreement did not reload");
                    check(helped(person(0),user())==chosen(),"helper after reload");
                });
                demonstration();
            }
            if(full())reunion();
        }
    }
}
