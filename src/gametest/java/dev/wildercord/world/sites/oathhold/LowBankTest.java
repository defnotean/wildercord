package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.RailRubbing.*;

/** The two residents keep their assigned streets and real route.
 * Move the observer and clock between scenes. Never advance a note,
 * trigger speech, move either neighbour or manufacture the map. */
public class LowBankTest extends CrewWalkTest {
    private UUID maker,friend,player;
    private RailRubbing promise;
    private final Set<String> heard=new LinkedHashSet<>();
    private final Set<String> submitted=new LinkedHashSet<>();
    protected int decision(){return 0;}
    private OathholdCitizen at(int x,int z){
        var post=new BlockPos(x,170,z);
        var list=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(0,165,64,64,180,112),
            a->a.workplace().equals(post));
        check(list.size()==1,"staff at "+post+" "+list);
        return list.getFirst();
    }
    private OathholdCitizen get(UUID who){return (OathholdCitizen)Objects.requireNonNull(level.getEntity(who),"resident "+who);}
    private Doorstep notes(UUID who){return get(who).day().call();}
    private int stage(UUID who){
        var copy=notes(who).rubbing;
        return copy==null?0:copy.stage();
    }
    private String show(UUID who){
        var a=get(who);
        return a.neighbourName()+" "+a.position()+" "+a.day().goal()+"/"+a.day().road()+
            " work="+a.freeForWork()+" scene="+notes(who).talking()+" sheet="+stage(who)+" held="+LowBank.paper(a);
    }
    private String trace(){return level.getOverworldClockTime()+" "+show(maker)+" "+show(friend);}
    private void until(String what,int ticks,BooleanSupplier done){
        for(int t=0;t<=ticks;t+=2){
            if(world.getServer().computeOnServer(s->done.getAsBoolean()))return;
            if(t%240==0)server(()->System.out.println("LOW BANK "+what+" "+trace()));
            client.waitTicks(2);
        }
        server(()->check(false,what+" timeout "+trace()));
    }
    private void look(double x,double y,double z,float yaw,float pitch){
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            user().teleportTo(level,x,y,z,Set.of(),yaw,pitch,false);
        });
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(5);
    }
    // See the graphite from the writing side, even when the shift before
    // this one left the maker facing the other way. Only the observer moves.
    private void rightShoulder(float side){
        server(()->{
            var a=get(maker);
            double front=Math.toRadians(a.yBodyRot);
            // The capstan post can be behind the spectator's near
            // plane but still contain both ears. Walkable space and
            // clear paths to the paper and eyes are separate checks.
            var paper=a.position().add(-.31*Math.sin(front),a.getBbHeight()*.53+.07,.31*Math.cos(front));
            var empty=net.minecraft.world.phys.shapes.CollisionContext.empty();
            float sign=Math.signum(side);
            for(float turn:new float[]{side,sign*56,sign*68,sign*19,sign*8,0,-side,-sign*53}){
                double theta=front+Math.toRadians(turn);
                for(double radius:new double[]{1.87,1.59,2.24,1.39}){
                    double x=paper.x-radius*Math.sin(theta),z=paper.z+radius*Math.cos(theta),y=a.getY();
                    var feet=new AABB(x-.301,y+.001,z-.301,x+.301,y+1.807,z+.301);
                    if(!level.noCollision(feet) || !level.getFluidState(BlockPos.containing(x,y,z)).isEmpty())continue;
                    if(level.noCollision(feet.move(0,-.04,0)))continue;
                    var eye=new Vec3(x,y+user().getEyeHeight(),z);
                    if(level.clip(new ClipContext(eye,paper,ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,empty)).getType()!=net.minecraft.world.phys.HitResult.Type.MISS)continue;
                    if(level.clip(new ClipContext(eye,a.getEyePosition(),ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,empty)).getType()!=net.minecraft.world.phys.HitResult.Type.MISS)continue;
                    float pitch=(float)Math.toDegrees(Math.atan2(eye.y-paper.y,radius));
                    user().teleportTo(level,x,y,z,Set.of(),a.yBodyRot+turn+180,pitch,false);
                    System.out.println("LOW BANK pencil "+turn+" eye "+eye+" at "+a.yBodyRot+" "+trace());
                    return;
                }
            }
            throw new AssertionError("No open deck beside the drawing "+trace());
        });
        client.waitTicks(5);
    }
    private void address(String tag){address(tag,friend);}
    private void address(String tag,UUID to){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            p.teleportTo(level,17.02,170,99.97,Set.of(),79,8,false);
        });
        client.waitTicks(7);
        boolean shift=to.equals(maker);
        if(shift){client.getInput().holdKey(o->o.keyShift);client.waitTicks(4);}
        try{aim(tag,to);}
        finally{if(shift)client.getInput().releaseKey(o->o.keyShift);}
    }
    private void aim(String tag,UUID to){
        for(int i=0;i<40;i++){
            client.runOnClient(mc->{
                var a=mc.level.getEntity(to);
                if(a==null)return;
                double x=a.getX()-mc.player.getX(),z=a.getZ()-mc.player.getZ();
                double y=mc.player.getEyeY()-a.getY()-1.22;
                mc.player.setYRot((float)Math.toDegrees(Math.atan2(-x,z)));
                mc.player.setXRot((float)Math.toDegrees(Math.atan2(y,Math.hypot(x,z))));
            });
            client.waitTicks(1);
            if(!client.computeOnClient(mc->mc.crosshairPickEntity instanceof OathholdCitizen person &&
                person.getUUID().equals(to)))continue;
            client.getInput().pressKey(o->o.keyUse);
            client.waitForScreen(ConversationScreen.class);
            client.waitTicks(6);
            picture(tag);
            return;
        }
        throw new AssertionError("No clear approach from the landing "+tag);
    }
    private int answers(){
        return client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?c.answerCount():-1);
    }
    private void listen(boolean back){
        server(()->{
            var host=get(friend);
            var guest=get(maker);
            check(host.day().waitingAtRail() && host.getZ()-guest.getZ()>.69 &&
                host.hasLineOfSight(guest),"meeting on top of each other "+trace());
            System.out.println("LOW BANK separate "+(back?"return ":"arrival ")+trace());
        });
        var keys=new ArrayList<String>();
        int beats=back?4:LowBank.DECISION;
        for(int i=0;i<beats;i++)keys.add("tilt/"+LowBank.turn(back,back && promise.box(),false,i));
        heard.clear();
        submitted.clear();
        boolean portrait=false;
        try(var roll=back?StreetSoundRoll.returnVisit(client):new StreetSoundRoll(client,true)){
            for(int t=0;t<=1520;t++){
                if(t%240==0)server(()->System.out.println("LOW BANK hearing "+heard+" "+trace()));
                int frame=t+1;
                if(roll.enabled())roll.throttle();
                client.runOnClient(mc->{
                    String sound="silence";
                    for(var id:List.of(maker,friend)){
                        if(!(mc.level.getEntity(id) instanceof OathholdCitizen a))continue;
                        var voice=StreetVoices.status(a.getId());
                        if(voice==null || !voice.key().startsWith("tilt/"))continue;
                        check(id.equals(maker)==LowBank.carpenter(voice.key().substring(5)),"wrong mouth "+voice.key());
                        if(heard.add(voice.key()))System.out.println("LOW BANK turn "+voice.key()+" "+id);
                        if(voice.submitted())submitted.add(voice.key());
                        sound=voice.key()+"@"+voice.ms()+"ms-"+(voice.playing()?"playing":"pending");
                    }
                    if(roll.enabled())roll.render(mc,"bench_"+frame,sound);
                });
                if(heard.size()==2 && !portrait){
                    picture(back?"tilt_shown":"tilt_rail");
                    portrait=true;
                }
                if(heard.size()==beats && world.getServer().computeOnServer(s->!Utterance.speaking(get(friend))))break;
                if(t>60 && world.getServer().computeOnServer(s->!notes(maker).talking() && stage(maker)>=SEEN))break;
                client.waitTicks(1);
            }
            if(roll.enabled())check(submitted.containsAll(keys),"unsubmitted lines "+submitted);
        }
        check(List.copyOf(heard).equals(keys),"order "+heard+" expected "+keys+" audio "+submitted);
    }
    protected boolean trip(){return false;}
    private void upRiver(){
        // Move the sole observer beyond the simulation distance. An
        // empty query must stay empty for a whole unfinished drawing.
        look(505.5,174.25,432.5,20,3);
        for(int t=0;t<570;t+=3){
            if(world.getServer().computeOnServer(s->level.getEntity(maker)==null && level.getEntity(friend)==null))break;
            client.waitTicks(3);
        }
        server(()->{
            check(level.getEntity(maker)==null && level.getEntity(friend)==null,"residents never unloaded");
            System.out.println("LOW BANK both chunks away from player at "+user().position()+" "+level.getGameTime());
        });
        client.waitTicks(126);
        time(4*CityHours.DAY+3100);
        server(()->check(level.getEntity(maker)==null && level.getEntity(friend)==null,"premature reload"));
        look(9.7,170.4,90.7,90,8);
        for(int t=0;t<465;t+=2){
            if(world.getServer().computeOnServer(s->level.getEntity(maker)!=null && level.getEntity(friend)!=null))break;
            client.waitTicks(2);
        }
        server(()->{
            check(promise.matches(notes(maker).rubbing) && promise.matches(notes(friend).rubbing),"forgot player");
            check(stage(friend)==AGREED && Life.history(get(friend)).last(maker,LifeHistory.Event.KEPT)==null,
                "visit had not taken place "+trace());
            System.out.println("LOW BANK returned "+trace());
        });
    }
    private final Map<String,Integer> booth=new HashMap<>();
    @Override protected void record(){
        net.minecraft.client.sounds.SoundEventListener sound=(clip,set,reach)->{
            String id=clip.getIdentifier().getPath();
            if(!id.startsWith("house_"))return; // The spoken "graphite" line uses a different bus.
            if(id.endsWith("_graphite") || id.endsWith("_crease") || id.endsWith("_lapping")){
                booth.merge(id,1,Integer::sum);
                var from=new Vec3(clip.getX(),clip.getY(),clip.getZ());
                System.out.println("LOW BANK foley "+id+" "+from);
                if(!id.endsWith("_lapping")){
                    var mc=net.minecraft.client.Minecraft.getInstance();
                    var camera=mc.getCameraEntity();
                    if(camera!=null && mc.level!=null){
                        var eye=camera.getEyePosition();
                        var hit=mc.level.clip(new ClipContext(eye,from,ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
                        System.out.println("LOW BANK ear "+eye+" "+hit.getType()+" "+hit.getBlockPos()+" "+
                            mc.level.getBlockState(hit.getBlockPos())+" inside "+hit.isInside());
                    }
                }
            }
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(sound));
        try{river();}
        finally{client.runOnClient(mc->mc.getSoundManager().removeListener(sound));}
    }
    private void river(){
        time(10730);
        street("low_bank",-64,48,63,127,true);
        loaded(14,0,100);
        server(()->{
            maker=at(6,90).getUUID();friend=at(14,100).getUUID();player=user().getUUID();
            System.out.println("LOW BANK start "+trace());
            check(get(maker).ordinary() && get(friend).ordinary() && LowBank.pair(get(maker),get(friend)),
                "neighbours "+trace());
        });
        if(decision()>=0){
            meet(LowBank.CARPENTER,"tilt_meet",a->a.getUUID().equals(maker),true);
            leave();
        }
        look(17.8,170.03,99.8,90,6);
        time(11080);
        until("landing",1600,()->LowBank.paper(get(maker))>0);
        listen(false);
        if(decision()>=0){
            address("tilt_join");
            pick(0);picture("tilt_box");
            check(answers()==3,"no question "+answers());
            pick(decision());picture("tilt_answer");leave();
        }
        until("accepted",875,()->stage(maker)==AGREED && !notes(maker).talking());
        server(()->{
            promise=notes(friend).rubbing;
            check(promise.equals(notes(maker).rubbing) && promise.adviser().equals(decision()<0?LifeHistory.NONE:player)
                && (decision()<0 || promise.box()==(decision()==0)),"wrong decision "+promise);
            check(LowBank.paper(get(maker))==0,"sheet left in hand");
        });
        look(9.7,170.4,90.7,90,8);
        time(27100);
        until("graphite",1800,()->LowBank.atWork(get(maker)));
        client.waitFor(mc->mc.level.getEntity(maker) instanceof OathholdCitizen a && LowBank.atWork(a),35);
        rightShoulder(39);
        try(var roll=StreetSoundRoll.atWork(client)){
            for(int i=1;i<=(trip()?9:94);i++){
                int frame=i;
                if(roll.enabled()){
                    roll.throttle();
                    client.runOnClient(mc->{
                        var artist=(OathholdCitizen)mc.level.getEntity(maker);
                        int age=LowBank.elapsed(LowBank.paper(artist),mc.level.getGameTime());
                        roll.render(mc,"bench_"+frame,"rubbing "+age);
                    });
                }
                client.waitTicks(1);
                if(i==8)picture("tilt_strokes");
            }
        }
        if(!trip()){
            rightShoulder(-22);
            picture("tilt_review");
        }
        if(trip())upRiver();
        until("deck",trip()?36:155,()->stage(maker)==READY && !LowBank.atWork(get(maker)));
        server(()->check(stage(friend)==AGREED && PostNews.atPost(get(maker)),"knew too early "+trace()));
        picture("tilt_work");
        look(17.8,170.03,99.8,90,6);
        time(trip()?4*CityHours.DAY+11080:35080);
        until("second landing",1600,()->LowBank.paper(get(maker))>0);
        listen(true);
        until("shown",290,()->stage(maker)==SEEN && !notes(maker).talking());
        server(()->check(stage(friend)==SEEN && Life.history(get(friend)).last(maker,LifeHistory.Event.KEPT)!=null,
            "unkept "+trace()));
        if(decision()>=0){
            UUID giver=decision()==0?maker:friend;
            address("tilt_return",giver);
            pick(0);
            check(answers()==2,"spare missing "+answers());
            if(decision()==1){
                server(()->{
                    var bag=user().getInventory();
                    for(int i=0;i<36;i++){
                        check(bag.getItem(i).isEmpty(),"expected an empty slot "+i);
                        bag.setItem(i,new net.minecraft.world.item.ItemStack(Items.PAPER));
                    }
                });
                pick(0);picture("tilt_pack");
                server(()->{
                    check(stage(friend)==SEEN,"gave away spare without space");
                    var bag=user().getInventory();
                    for(int i=0;i<36;i++){
                        check(bag.getItem(i).is(Items.PAPER),"changed full bag");
                        bag.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);
                    }
                });
                leave();
                address("tilt_room");
                pick(0);
                check(answers()==2,"could not retry");
            }
            pick(0);
            String thanks=decision()==0?"tilt/thanks":"tilt/unfold";
            client.waitFor(mc->{
                var actor=mc.level.getEntity(giver);
                var voice=actor==null?null:StreetVoices.status(actor.getId());
                return voice!=null && voice.key().equals(thanks);
            },30);
            picture("tilt_gift");
            until("spoken receipt",122,()->!Utterance.speaking(get(giver)));
            leave();
            server(()->{
                verifyDrawing();
                var p=user();
                p.setGameMode(GameType.SURVIVAL);
                p.teleportTo(level,p.getX(),p.getY(),p.getZ(),Set.of(),p.getYRot(),74,false);
                p.getInventory().setSelectedSlot(0);
            });
            client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(0));
            client.waitTicks(98);
            picture("tilt_in_hand");
        }
        System.out.println("LOW BANK backstage "+booth);
        if(!trip()){
            int passes=booth.entrySet().stream().filter(e->e.getKey().endsWith("_graphite"))
                .mapToInt(Map.Entry::getValue).sum();
            check(passes>0 && passes<=2 && booth.getOrDefault("house_graphite",0)>0,"pencil on deck "+booth);
            check(booth.getOrDefault("house_lapping",0)>0,"bank with no water "+booth);
        }
        server(()->System.out.println("LOW BANK before save "+trace()));
    }
    private void verifyDrawing(){
        var bag=user().getInventory();
        int count=0;
        for(int i=0;i<36;i++)if(bag.getItem(i).is(Items.FILLED_MAP)){
            count++;
            var sheet=level.getMapData(bag.getItem(i).get(DataComponents.MAP_ID));
            check(sheet!=null && sheet.locked && Arrays.equals(sheet.colors,RailPortrait.draw(promise.box())),
                "wrong paper at "+i);
        }
        check(stage(friend)==(decision()<0?SEEN:GIVEN) && count==(decision()<0?0:1),"copies "+count+" "+trace());
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,310);client.waitTicks(70);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(player.equals(user().getUUID()) && promise.matches(notes(maker).rubbing)
                    && promise.matches(notes(friend).rubbing),"lost notes");
                verifyDrawing();
                check(!notes(friend).rubbing.offer(friend,player),"second copy after restart");
                System.out.println("LOW BANK restored "+trace()+" "+promise);
            });
        }
    }
}
