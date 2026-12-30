package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.client.oathhold.OathholdCitizenRenderState;
import dev.wildercord.client.oathhold.OathholdCitizenRenderer;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.ProofBook.*;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;
import static dev.wildercord.world.sites.oathhold.ProofStory.Line;

/** Rebuild one production square, then let the existing work round
 * bring the six people together. Move the sky only between shifts.
 * The visitor moves with the keyboard for the full promised walk.
 * Camera transfers between scenes never move any of the residents. */
public class ProofWalkTest extends CrewWalkTest {
    protected int yard(){return 5;}
    @Override protected int fieldOfView(){return 68;}
    private boolean quiet(){return yard()==2;}
    private boolean repair(){return yard()==10;}
    private boolean rain(){return yard()==157;}
    private boolean promise(){return !rain() && !quiet();}
    private int design(){return repair()?FIRST:SECOND;}
    private String tag(String shot){return "proof_"+yard()+"_"+shot;}
    private GuildSquare place(){return GuildSquare.get(yard());}
    private GuildHand role(int seat){return GuildHand.assigned(place(),seat);}
    private final UUID[] cast=new UUID[6];
    private UUID visitor;
    private ProofStreet road;
    private ProofSheet draft;
    private ProofPromise invited;
    private GuildLetters mail;
    private WalkersBook parcel;
    private OathholdCitizen member(int seat){
        var actor=level.getEntity(cast[seat]);
        check(actor instanceof OathholdCitizen a && a.guildHand()==role(seat)
            && a.getName().getString().equals(role(seat).name()),"missing "+role(seat).name());
        return (OathholdCitizen)actor;
    }
    private OathholdCitizen pupil(){return member(1);}
    private OathholdCitizen sweep(){return member(4);}
    private OathholdCitizen clerk(){return member(2);}
    private int stage(int i){var page=sheet(member(i));return page==null?0:page.stage();}
    private void people(){
        var g=place();
        var core=new BlockPos(g.x(),171,g.z());
        road=ProofStreet.at(g,core);
        check(road!=null && (road.lane()>0)==quiet(),"wrong road "+road);
        for(int seat=0;seat<6;seat++){
            var f=role(seat);
            var list=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(core).inflate(23,5,23),a->a.guildHand()==f);
            check(list.size()==1,"missing or duplicate "+f.name());
            var id=list.getFirst().getUUID();
            if(cast[seat]!=null)check(cast[seat].equals(id),"replaced "+f.name());
            cast[seat]=id;
            check(member(seat).workplace().equals(ProofStreet.post(f,core)),"lost workplace "+f);
        }
    }
    private void start(){
        people();
        visitor=user().getUUID();
        mail=GuildLetters.read(user());parcel=WalkersBook.read(user());
        check(stage(4)==0 && guest(sweep())==null,"already started");
        var bag=user().getInventory();bag.clearContent();
        var diary=new ItemStack(Items.WRITABLE_BOOK);
        diary.set(DataComponents.CUSTOM_NAME,Component.literal("Lost diary"));
        bag.setItem(9,diary);
    }
    private void privateWork(){
        check(mail.equals(GuildLetters.read(user())) && parcel.equals(WalkersBook.read(user())),"old jobs changed");
        check(guest(pupil())==null && guest(clerk())==null && guest(member(0))==null,"public appointment");
        if(quiet())check(guest(sweep())==null && FolkTalk.book(user()).find("square/"+role(4).id())==0,"imaginary guest");
    }
    private String trace(){
        var a=gathered(pupil());var b=gathered(clerk());
        return "yard="+yard()+" sky="+level.getOverworldClockTime()+" game="+level.getGameTime()+
            " pupil="+pupil().position()+" clerk="+clerk().position()+" sweep="+sweep().position()+
            " north="+(a==null?"-":a.line())+" south="+(b==null?"-":b.line())+
            " step="+point(sweep())+" visitor="+user().position()+" page="+sheet(sweep())+" offer="+guest(sweep());
    }
    private void until(String what,int ticks,BooleanSupplier condition){
        for(int i=0;i<=ticks;i+=2){
            if(world.getServer().computeOnServer(s->condition.getAsBoolean()))return;
            if(i%620==0)server(()->System.out.println("BENCH "+what+" "+trace()));
            client.waitTicks(2);
        }
        server(()->check(false,what+" timeout "+trace()));
    }
    private void look(double x,double z,double tx,double tz){
        server(()->{
            var p=user();p.setGameMode(GameType.SPECTATOR);
            var at=road.at(x,z);
            float yaw=(float)Math.toDegrees(Math.atan2(x-tx,tz-z));
            p.teleportTo(level,at.x,at.y,at.z,Set.of(),yaw,7,false);
        });
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(6);
    }
    private void bench(int side){look(3.38,side*13.41,0,side*13.57);}
    private void shift(long day,boolean morning){
        int begins=morning?ProofStreet.morning(place()):ProofStreet.opens(place());
        time(Math.toIntExact(day*ProofStreet.DAY+begins+3));
    }
    private int count(){
        return client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?c.answerCount():-1);
    }
    private void hear(Line line){
        var g=place();
        boolean voiced=line.voiced(g);
        check(voiced,"missing workshop recording "+line.key(g)+" "+line.role(g).name());
        client.waitFor(mc->{
            if(!(mc.level.getEntity(cast[line.seat]) instanceof OathholdCitizen a))return false;
            if(!voiced)return StreetVoices.remark().equals(line.words(g));
            var voice=StreetVoices.status(a.getId());
            return voice!=null && voice.key().equals(line.key(g));
        },45);
        System.out.println("BENCH "+(voiced?"voice ":"caption ")+line.key(g)+" "+line.role(g).name());
    }
    /** Follow the first four turns without waiting for the first voice
     * to finish buffering. The wave and frame timestamps share the same
     * client clock on both accompanied routes and both autonomous ones. */
    private void listenToOpening(){
        var parts=new Line[]{Line.FOUND,Line.PURPOSE,Line.STAKE,Line.QUESTION};
        var expected=new java.util.LinkedHashSet<String>();
        for(var part:parts)expected.add(part.key(place()));
        var heard=new java.util.LinkedHashSet<String>();
        var submitted=new java.util.LinkedHashSet<String>();
        float[] showers={1};
        net.minecraft.client.resources.sounds.SimpleSoundInstance drops=rain()?
            new net.minecraft.client.resources.sounds.SimpleSoundInstance(net.minecraft.sounds.SoundEvents.WEATHER_RAIN,
                net.minecraft.sounds.SoundSource.WEATHER,.2F,1,net.minecraft.util.RandomSource.create(924),BlockPos.ZERO):null;
        if(drops!=null)client.runOnClient(mc->{
            drops.getOrResolve(mc.getSoundManager());
            showers[0]=drops.getVolume();
        });
        var seated=new java.util.HashSet<Integer>();
        var talking=new java.util.HashSet<Integer>();
        try(var roll=new dev.wildercord.world.sites.StreetSoundRoll(client,true)){
            boolean ready=false;
            for(int i=0;i<=1020;i++){
                if(world.getServer().computeOnServer(s->gathered(pupil())!=null && gathered(pupil()).ready())){
                    ready=true;
                    break;
                }
                int frame=i+1;
                if(roll.enabled())roll.throttle();
                client.runOnClient(mc->{
                    String tag="silence";
                    for(int seat:new int[]{4,1,5}){
                        if(!(mc.level.getEntity(cast[seat]) instanceof OathholdCitizen citizen))continue;
                        if(frame%7==2){
                            int action=move(read(citizen,citizen.level().getGameTime()));
                            if(action==SAY || action==LISTEN){
                                var view=(OathholdCitizenRenderState)mc.getEntityRenderDispatcher().extractEntity(citizen,0F);
                                check(!OathholdCitizenRenderer.hasRemark(view),"second line during workshop turn "+seat);
                                (action==SAY?talking:seated).add(seat);
                            }
                        }
                        var state=StreetVoices.status(citizen.getId());
                        if(state==null || !expected.contains(state.key()))continue;
                        for(var part:parts)if(part.key(place()).equals(state.key())){
                            check(part.seat==seat,"workshop line assigned to the wrong mouth "+state.key());
                            break;
                        }
                        if(heard.add(state.key()))System.out.println("BENCH turn "+state.key()+" speaker="+citizen.getUUID());
                        if(state.submitted())submitted.add(state.key());
                        if(drops!=null && state.playing())showers[0]=Math.min(showers[0],drops.getVolume());
                        tag=state.key()+"@"+state.ms()+"ms-"+(state.playing()?"playing":"pending");
                    }
                    if(roll.enabled())roll.render(mc,"bench_"+frame,tag);
                });
                // Keep the still without losing the start of the first
                // voice to the screenshot transfer.
                if(i==23)picture(tag("heard"));
                client.waitTicks(1);
            }
            check(ready,"no opening for a visitor "+heard);
            check(seated.size()==3 && talking.size()==3,"missing listening or speaking turns "+seated+" "+talking);
            check(java.util.List.copyOf(heard).equals(java.util.List.copyOf(expected)),"missing turn or wrong order "+heard);
            if(roll.enabled())check(submitted.equals(expected),"recordings not submitted "+submitted);
            if(drops!=null){
                System.out.println("BENCH rain during speech "+showers[0]);
                check(showers[0]>0,"lost rain");
                rainDuring=showers[0];
                rainfall=drops;
            }
        }
    }
    private net.minecraft.client.resources.sounds.SimpleSoundInstance rainfall;
    private float rainDuring;
    private void actor(int seat,String shot){
        var f=role(seat);
        meet(f.name(),tag(shot),a->a.guildHand()==f,f.clerk());
        server(()->check(FolkTalk.listening(user(),member(seat)),"no contact "+shot));
        check(count()==5,"letter and visit choices "+count());pick(4);
    }
    private void joinIn(){
        actor(1,"join");
        check(count()==4,"ideas");
        pick(2);picture(tag("need"));
        check(count()==4,"lost exchange");
        pick(design()-1);
        server(()->check(gathered(pupil()).holds(pupil(),user()) && !gathered(pupil()).holds(sweep(),user())
            && stage(1)==0 && guest(sweep())==null,"premature agreement"));
        check(count()==4,"offer");picture(tag("appointment"));
        pick(promise()?1:0);leave();
        server(()->{
            check(stage(1)==AGREED && sheet(pupil()).equals(sheet(sweep()))
                && sheet(pupil()).pattern()==design(),"agreement "+trace());
            var ticket=guest(sweep());
            check(ticket!=null && ticket.owns(visitor) && ticket.waiting()==promise(),"consent "+trace());
            privateWork();
        });
        bench(-1);
    }
    private int gesture(int i,int motion){
        int pose=read(member(i),level.getGameTime());
        check(move(pose)==motion && age(pose)>=CONTACT && age(pose)<CONTACT+14,
            "missing contact "+i+" motion "+move(pose)+" age "+age(pose)+" "+trace());
        return pose;
    }
    private void work(int stage){
        int seat=stage==PRINTED?0:1;
        until("bench "+stage,1710,()->stage(seat)==stage);
        server(()->{
            var page=sheet(member(seat));
            for(int i:new int[]{seat,seat==0?2:4,seat==0?3:5}){
                var worker=member(i);
                check(page.equals(sheet(worker)) && gathered(worker)==gathered(member(seat)),"different sheets");
                check(mark(worker)==page.pattern()+(stage==SIGNED?0:2),"missing badge "+i);
                int pose=gesture(i,i!=seat?LISTEN:stage==SIGNED?DRAW:stage==PRINTED?MAKE:TEACH);
                check(ProofPulse.design(pose)==page.pattern(),"wrong model");
            }
            if(stage==SIGNED){
                draft=page;invited=guest(sweep());
                check(stage(2)==0 && stage(0)==0 && stage(3)==0,"press heard early");
            }else{
                check(draft.same(page),"changed drawing");
                if(stage==PRINTED)check(stage(4)==LODGED && stage(1)==SIGNED,"premature proof");
                if(stage==TAUGHT)check(stage(0)==PRINTED && stage(2)==HOME,"press knew about the lesson");
            }
            privateWork();
        });
        picture(tag(stage==SIGNED?"drawing":stage==PRINTED?"prototype":"lesson"));
        if(stage!=SIGNED){
            until("results",186,()->gathered(member(seat))!=null && gathered(member(seat)).line()==(seat==0?4:1));
            boolean first=draft.pattern()==FIRST;
            hear(seat==0?(first?Line.RESULT_A:Line.RESULT_B):(first?Line.SHOW_A:Line.SHOW_B));
            picture(tag(stage==PRINTED?"test":"show"));
        }
        until("back to work",920,()->gathered(member(seat))==null);
    }
    /** Photograph the actual employee on the clock. Only the observer
     * moves. Use the body's bearing rather than turning a worker to face
     * the camera, and verify what the renderer actually chose. */
    private void sample(int seat,String label,float side,double radius){
        String outfit=CityDress.workshop(role(seat));
        client.runOnClient(mc->{
            if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.toastManager().clear();
            mc.gui.hud.getChat().clearMessages(false);
        });
        for(int i=0;i<4;i++){
            server(()->{
                var actor=member(seat);
                var p=user();
                p.setGameMode(GameType.SPECTATOR);
                float yaw=actor.yBodyRot+side;
                double a=Math.toRadians(yaw);
                var camera=actor.position().add(-Math.sin(a)*radius,1.294-p.getEyeHeight(),Math.cos(a)*radius);
                float pitch=(float)Math.toDegrees(Math.atan2(.376,radius));
                p.teleportTo(level,camera.x,camera.y,camera.z,Set.of(),yaw+180,pitch,false);
            });
            client.waitTicks(2);
        }
        client.runOnClient(mc->{
            var actor=(OathholdCitizen)mc.level.getEntity(cast[seat]);
            var state=(OathholdCitizenRenderState)mc.getEntityRenderDispatcher().extractEntity(actor,0F);
            var rig=dev.wildercord.client.render.FolkPortrait.displayedRig(state);
            check(outfit!=null && outfit.equals(rig),"wrong clothes "+rig+" on "+actor.getName().getString());
        });
        client.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
            .of("firstlight_"+tag("dress_"+seat+"_"+label)).disableCounterPrefix());
    }
    private void staff(){
        for(int seat:new int[]{1,4}){
            // Wait for the worker to come round the bench. Keep the
            // apron, knees and boots visible together in the front view.
            for(int i=0;i<role(seat).period()+72;i+=3){
                if(world.getServer().computeOnServer(s->{
                    var a=member(seat);
                    double phase=role(seat).local(level.getGameTime());
                    return a.position().distanceToSqr(a.xo,a.yo,a.zo)<.00022
                        && (seat==1?phase>.328 && phase<.416:phase>.02 && phase<.078 || phase>.568 && phase<.596);
                }))break;
                client.waitTicks(3);
            }
            sample(seat,"front",8,1.89);
            sample(seat,"side",-38,2.183);
            sample(seat,"street",seat==1?46:14,4.48);
        }
    }
    @Override protected void record(){
        time(225);
        var g=place();
        street(tag("yard"),g.x()-24,g.z()-24,g.x()+23,g.z()+23);
        loaded(g.x(),1,g.z()+20);
        server(this::start);
        if(promise())staff();
        if(rain())world.getServer().runCommand("weather rain 900");
        // Stand on the open side of the triangle for the entire exchange.
        look(-3.47,-14.47,0,-13.37);
        shift(0,false);
        until("north",1500,()->gathered(pupil())!=null);
        listenToOpening();
        if(!quiet())joinIn();
        work(SIGNED);
        if(rainfall!=null){
            client.waitTicks(32);
            client.runOnClient(mc->{
                float rest=rainfall.getVolume();
                System.out.println("BENCH rain recovered "+rest+" after "+rainDuring);
                if(mc.options.getFinalSoundSourceVolume(net.minecraft.sounds.SoundSource.VOICE)>.2 &&
                        dev.wildercord.client.HouseMix.speech(false)>.4)
                    check(rainDuring<rest*.96F && rainDuring>=rest*.52F,"rain masked speech or fell silent");
            });
        }
    }
    private void meeting(){
        server(()->{
            var p=user();p.setGameMode(GameType.SURVIVAL);
            var at=road.at(-2.62,-6.52);
            p.teleportTo(level,at.x,at.y+.005,at.z,Set.of(),81,9,false);
        });
        until("waiting",74,()->user().onGround() && !user().isSpectator());
    }
    private record Follow(Vec3 feet,Vec3 traveller,int leg){}
    private void accompany(){
        var bends=road.way();
        int last=0;
        var input=client.getInput();
        boolean pressed=false;
        try{
            for(int t=0;t<820;t+=2){
                Follow sample=world.getServer().computeOnServer(s->new Follow(user().position(),sweep().position(),point(sweep())));
                if(sample.leg()<=0)break;
                if(sample.leg()>=bends.size()-1 && sample.traveller().distanceTo(road.counter(true))<.04 &&
                    sample.feet().distanceTo(sample.traveller())<2.1)break;
                while(last<sample.leg()-1 && sample.feet().distanceTo(bends.get(last+1))<.49)last++;
                var aim=sample.leg()-1>last?bends.get(last+1):sample.traveller();
                client.runOnClient(mc->{
                    var p=mc.player;
                    check(p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying,"lost walker");
                    var delta=aim.subtract(p.position());
                    p.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
                    p.setXRot(10);
                });
                double distance=sample.feet().distanceTo(sample.traveller());
                boolean move=distance>(pressed?1.52:1.87);
                if(move!=pressed){
                    if(move)input.holdKey(o->o.keyUp);else input.releaseKey(o->o.keyUp);
                    pressed=move;
                }
                client.waitTicks(2);
            }
        }finally{if(pressed)input.releaseKey(o->o.keyUp);}
        server(()->check(guest(sweep()).legs()==(ProofPromise.START|ProofPromise.MIDDLE)
            && user().distanceToSqr(sweep())<10 && sweep().hasLineOfSight(user()),"lost companion "+trace()));
    }
    private void crossing(boolean back){
        boolean walk=promise() && repair()==back;
        if(walk)meeting();else look(-4.82,9.15,-4,6);
        shift(world.getServer().computeOnServer(s->sheet(back?clerk():sweep()).due()),true);
        until("set off",1240,()->point(sweep())>0 && walking(sweep())!=null);
        server(()->check(walking(sweep()).receipt()==back,"wrong errand"));
        if(walk)accompany();
        until("meeting",2054,()->walking(sweep())!=null && walking(sweep()).together());
        server(()->check(stage(2)==(back?PRINTED:0) && stage(4)==(back?LODGED:SIGNED),"early transfer"));
        hear(back?Line.COLLECT:Line.GIVE);
        picture(tag(back?"receive":"give"));
        until("pass",493,()->stage(4)==(back?HOME:LODGED));
        server(()->{
            var trip=walking(sweep());
            check(trip==walking(clerk()) && trip.together() && point(sweep())<0 && sheet(sweep()).equals(sheet(clerk())),
                "no physical exchange "+trace());
            check(stage(1)==SIGNED && stage(5)==SIGNED,"north knew before delivery");
            int courier=gesture(4,back?TAKE:GIVE),desk=gesture(2,back?GIVE:TAKE);
            check(reach(courier)==1 && reach(desk)==1 && paper(courier)==back && paper(desk)!=back,"duplicate paper");
            check(Life.history(clerk()).last(cast[4],back?Event.KEPT:Event.SHARED)!=null &&
                Life.history(sweep()).last(cast[2],back?Event.RETURN:Event.HELP)!=null,"lost memory at desk");
            var guest=guest(sweep());
            if(promise()){
                int outcome=repair()?(back?ProofPromise.MENDED:ProofPromise.MISSED):ProofPromise.KEPT;
                check(guest.state()==outcome && guest.legs()==(outcome==ProofPromise.MISSED?0:7),"promise "+trace());
                if(walk)check(Life.history(user()).last(cast[4],Event.TRIP)!=null &&
                    Life.history(sweep()).last(visitor,Event.KEPT)!=null,"walk forgotten");
                if(repair())check(Life.history(sweep()).last(visitor,back?Event.REPAIR:Event.FORGOT)!=null,"apology "+trace());
            }else if(!quiet())check(guest.state()==ProofPromise.HELPED,"unasked promise");
            privateWork();
        });
        picture(tag(back?"return_fold":"out_fold"));
        if(walk)look(-4.82,9.15,-4,6);
        until("return to shift",1457,()->walking(sweep())==null && point(sweep())==0);
    }
    private void apologize(){
        actor(4,"missed");
        check(count()==2,"missing apology");
        pick(0);
        check(count()==2,"missing confirmation");
        server(()->check(guest(sweep()).state()==ProofPromise.MISSED,"unearned forgiveness"));
        picture(tag("again"));
        pick(0);leave();
        server(()->check(guest(sweep()).state()==ProofPromise.AGAIN &&
            Life.history(sweep()).last(visitor,Event.APOLOGY)!=null,"forgotten apology"));
    }
    private void reunion(){
        long day=world.getServer().computeOnServer(s->sheet(sweep()).due());
        time(Math.toIntExact((day+2)*ProofStreet.DAY+3170));
        server(()->{
            var p=user();
            Knock.frequency(p,Knock.NEVER);
            p.setGameMode(GameType.SURVIVAL);
            var at=road.at(-.21,-7.42);
            p.teleportTo(level,at.x,at.y+.005,at.z,Set.of(),90,6,false);
        });
        client.waitTicks(64);
        server(()->{
            check(visiting(sweep())==null && !guest(sweep()).shown(),"unsolicited visit during quiet hours");
            check(user().onGround() && Knock.peaceful(user()),"returning visitor not on street "+trace());
            Knock.frequency(user(),Knock.NEIGHBOURS);
        });
        until("recognition",810,()->visiting(sweep())!=null);
        var initial=world.getServer().computeOnServer(s->sweep().position());
        server(()->{
            var p=user();
            float yaw=(float)Math.toDegrees(Math.atan2(p.getX()-initial.x,initial.z-p.getZ()));
            p.teleportTo(level,p.getX(),p.getY(),p.getZ(),Set.of(),yaw,9,false);
        });
        var word=ProofCall.key(role(4),repair());
        boolean[] greeted={false},spoken={false};
        try(var roll=dev.wildercord.world.sites.StreetSoundRoll.returnVisit(client)){
            boolean approached=false,photographed=false;
            for(int i=1;i<426;i++){
                if(roll.enabled())roll.throttle();
                if(!approached && world.getServer().computeOnServer(s->guest(sweep()).shown())){
                    approached=true;
                    server(()->arrived(initial));
                }
                int frame=i;
                client.runOnClient(mc->{
                    String note="silence";
                    if(mc.level.getEntity(cast[4]) instanceof OathholdCitizen courier){
                        var state=StreetVoices.status(courier.getId());
                        if(state!=null && state.key().equals(word)){
                            note=state.key()+"@"+state.ms()+"ms-"+(state.playing()?"playing":"pending");
                            spoken[0]|=state.submitted();
                            greeted[0]|=state.ms()>520 && move(read(courier,mc.level.getGameTime()))==OFFER;
                        }
                    }
                    if(roll.enabled())roll.render(mc,"bench_"+frame,note);
                });
                if(greeted[0] && !photographed){
                    check(count()==-1,"visit captured input");
                    picture(tag("reunion"));photographed=true;
                }
                if(world.getServer().computeOnServer(s->visiting(sweep())==null))break;
                client.waitTicks(1);
            }
            check(approached && photographed,"missing reunion "+word);
            if(roll.enabled())check(spoken[0],"voice not submitted "+word);
        }
        until("gave space",230,()->visiting(sweep())==null);
        server(()->check(guest(sweep()).shown() && !guest(sweep()).book()
            && Knock.space(user()).companion().equals(dev.wildercord.folk.LifeHistory.NONE),
            "declining the visit cost the copy or held the visitor"));
    }
    private void arrived(net.minecraft.world.phys.Vec3 initial){
        var courier=sweep();
        double gain=user().distanceToSqr(initial)-user().distanceToSqr(courier);
        check(gain>1 && courier.distanceTo(user())<=2.9 && initial.distanceTo(courier.position())>.42,
            "offered the copy from across the square "+trace());
        check(courier.hasLineOfSight(user()) && point(courier)==0 && visiting(courier)!=null
            && !guest(courier).book(),"unearned or remote copy "+trace());
        check(!FolkTalk.inConversation(user()),"courier forced a decision");
        System.out.println("BENCH reunion "+initial+" to "+courier.position()+" "+guest(courier));
    }
    private void copy(boolean plain){
        actor(4,plain?"print":"diary");
        check(count()==2,"no souvenir");
        pick(0);
        check(count()==2,"no exchange confirmation");
        server(()->check(!guest(sweep()).book(),"early exchange"));
        pick(0);picture(tag(plain?"signed":"decline"));leave();
        server(()->{
            var bag=user().getInventory();
            check(bag.getItem(9).is(Items.WRITABLE_BOOK) && bag.getItem(9).has(DataComponents.CUSTOM_NAME),"lost diary");
            check(guest(sweep()).book()==plain,"receipt "+trace());
            if(!plain){bag.setItem(10,new ItemStack(Items.WRITABLE_BOOK));return;}
            var printed=bag.getItem(10).get(DataComponents.WRITTEN_BOOK_CONTENT);
            check(printed!=null && printed.author().equals(role(1).name()) && printed.pages().size()==6 &&
                printed.pages().get(5).raw().getString().contains(ProofStory.of(place()).teach(draft.pattern())),
                "wrong ending");
            check(Life.history(user()).last(cast[4],Event.GIFT)!=null,"gift forgotten");
            privateWork();
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,310);client.waitTicks(77);
            again.getServer().runOnServer(s->{
                level=s.overworld();people();
                check(visitor.equals(user().getUUID()) && draft.equals(sheet(pupil())) && draft.equals(sheet(sweep()))
                    && Objects.equals(invited,guest(sweep())),"lost invitation after restarting "+trace());
                privateWork();
            });
            if(rain())world.getServer().runCommand("weather rain 900");
            crossing(false);
            if(repair())apologize();
            bench(1);
            shift(world.getServer().computeOnServer(s->sheet(clerk()).due()),false);
            until("south",1610,()->gathered(clerk())!=null && gathered(clerk()).line()==1);
            hear(Line.REQUEST);
            work(PRINTED);
            crossing(true);
            bench(-1);
            shift(world.getServer().computeOnServer(s->sheet(sweep()).due()),false);
            work(TAUGHT);
            if(promise()){reunion();copy(false);copy(true);}
            server(()->{
                check(Life.history(pupil()).last(cast[4],Event.FIRST_SUCCESS)!=null
                    && Life.history(member(5)).last(cast[1],Event.TRAINED)!=null,"no lesson");
                privateWork();
                System.out.println("BENCH complete "+trace());
            });
        }
    }
}
