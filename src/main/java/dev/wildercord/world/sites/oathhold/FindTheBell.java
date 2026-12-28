package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.lore.Postbag;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static net.minecraft.commands.Commands.literal;

/** A bearing for players looking for a voice. Keep the last foundry
 * even across death, but take fresh bearings in each session. */
final class FindTheBell {
    private FindTheBell(){}
    private record Trail(BellMould bell,SiteSearch course){}
    private record Pin(BellMould bell,BlockPos at,String title,boolean arrived){}
    private static final AttachmentType<Trail> LOOK=AttachmentRegistry.create(Wildercord.id("bell_survey"),b->{});
    private static final AttachmentType<Pin> PIN=AttachmentRegistry.create(Wildercord.id("bells_course"),b->{});
    private static final AttachmentType<BlockPos> LAST=AttachmentRegistry.create(Wildercord.id("bells_home"),
        b->b.persistent(BlockPos.CODEC).copyOnDeath());
    private static final AttachmentType<Long> REST=AttachmentRegistry.create(Wildercord.id("bell_bearing_rest"),
        b->b.persistent(com.mojang.serialization.Codec.LONG).copyOnDeath());
    static void init(){}
    static boolean looking(ServerPlayer p){return p.hasAttached(LOOK);}
    static BlockPos mark(ServerPlayer p){var pin=p.getAttached(PIN);return pin==null?null:pin.at;}
    static BlockPos crossing(ServerPlayer p){
        var m=p.getAttached(PIN);
        return m!=null && m.bell==BellMould.LILY && m.title.equals(m.bell.boss)?m.at:null;
    }
    static void visited(ServerPlayer p,BlockPos home,BellMould bell){
        p.setAttached(LAST,home);
        var pin=p.getAttached(PIN);
        if(pin!=null && pin.bell==bell)p.removeAttached(PIN);
        var a=p.getAttached(LOOK);
        if(a!=null && a.bell==bell)p.removeAttached(LOOK);
    }
    static void clear(ServerPlayer p){
        p.removeAttached(PIN);p.removeAttached(LOOK);
    }
    static void point(ServerPlayer p){
        var m=p.getAttached(PIN);
        if(m==null || p.level().dimension()!=Level.OVERWORLD || p.isSpectator() || p.isSleeping() ||
                ReedPassage.sailing(p) || LetterRun.flying(p) || GlassHome.travelling(p) || PilotBook.mark(p)!=null)return;
        if(m.title.equals(m.bell.boss) && m.bell.ready(FifthBell.score(p),Postbag.record(p))){
            clear(p);
            guide(p,m.bell,true);
            return;
        }
        var here=p.blockPosition();
        double distance=Math.hypot(here.getX()-m.at.getX(),here.getZ()-m.at.getZ());
        if(m.title.equals(m.bell.boss) && distance<48){
            if(!m.arrived){
                say(p,m.bell.site+"   ·   "+m.bell.entrance());
                p.setAttached(PIN,new Pin(m.bell,m.at,m.title,true));
            }
            return;
        }
        if(m.arrived)p.setAttached(PIN,new Pin(m.bell,m.at,m.title,false));
        String hint=distance<32?m.at.toShortString():OwlFlight.bearing(here,m.at);
        if(here.distSqr(m.at)>25)p.sendOverlayMessage(Component.literal(m.title+"   ·   "+hint));
    }
    private static int pin(ServerPlayer p,BellMould bell,String title,BlockPos here){
        clear(p);
        p.setAttached(PIN,new Pin(bell,here,title,false));
        say(p,title+"   ·   "+here.getX()+", "+here.getZ()+"   ·   /adventurer bells clear to put away.");
        point(p);
        return 1;
    }
    static void step(ServerPlayer p){
        var a=p.getAttached(LOOK);
        if(a==null)return;
        if(!valid(p)){p.removeAttached(LOOK);return;}
        var b=a.bell;
        if(b.proof.earned(Postbag.record(p))){
            clear(p);
            guide(p,b,true);
            return;
        }
        var target=a.course.next(p.level());
        if(target!=null){
            pin(p,b,b.boss,target);
            if(b==BellMould.LILY)say(p,"Need a boat? Speak to Reedwake under the blue roof behind the guild.   /adventurer crews");
        }
        else if(a.course.finished()){
            clear(p);
            missing(p,b);
        }else if(p.tickCount%20==0)
            p.sendOverlayMessage(Component.literal(b.site+"   ·   "+a.course.percent()+"%"));
    }
    private static int missing(ServerPlayer p,BellMould b){
        say(p,"We can't hear "+b.house.title+" from here. Try again farther afield.");
        return 0;
    }
    private static int lair(ServerPlayer p,BellMould b){
        if(p.hasAttached(LOOK)){say(p,"Still listening. Use /adventurer bells clear to stop.");return 0;}
        var m=p.getAttached(PIN);
        if(m!=null && m.bell==b && m.title.equals(b.boss))return pin(p,b,b.boss,m.at);
        long t=p.level().getGameTime(),age=t-p.getAttachedOrElse(REST,-1000L);
        if(age>=0 && age<240){say(p,"Listen again in "+((259-age)/20)+" seconds.");return 0;}
        var course=SiteSearch.begin(p.level(),p.blockPosition(),b.lair);
        p.setAttached(REST,t);
        if(course==null || course.finished())return missing(p,b);
        p.removeAttached(PIN);
        p.setAttached(LOOK,new Trail(b,course));
        say(p,"Listening for the "+b.boss+" at the "+b.site+". /adventurer bells clear to stop.");
        return 1;
    }

    private static BlockPos city(ServerPlayer p){
        var h=WingForge.city(p);
        if(h==null)h=OathholdLaw.viewOfGateway(p.level(),p.blockPosition()).orElse(null);
        return h!=null?h:p.getAttached(LAST);
    }
    static void nessa(ServerPlayer p){
        var h=city(p);
        var q=DawnWitness.NESSA;
        say(p,"Nessa Plover is on the Exchange balcony above the supper tables."+
            (h==null?"":"   ·   "+h.offset(q.x,q.y,q.z).toShortString()));
    }
    static int guide(ServerPlayer p,BellMould b,boolean follow){
        int n=FifthBell.score(p);
        var h=city(p);
        if(b.started(n) && !b.active(n) && !b.proof.earned(Postbag.record(p))){
            if(follow)return lair(p,b);
            say(p,"Face the "+b.boss+" at the "+b.site+".   /adventurer bells "+b.slug()+" to listen for the way.");
            return 1;
        }
        boolean done=b.active(n);
        if(b.started(n) && !done){
            var g=BellMould.closest(h==null?BlockPos.ZERO:p.blockPosition().subtract(h));
            var face=BellMould.face(g);
            say(p,"Climb a gate tower. On the bridge between the rope loft and the riggers, touch the gold centre of the winding drum with an empty hand."+
                (h==null?"":"   ·   "+h.offset(face).toShortString()));
            if(follow && h!=null)return pin(p,b,"Gate drum",h.offset(face));
            return 1;
        }
        if(done){
            say(p,b.benefit+". Crouch and use a bell in the air or /adventurer bells call.");
            if(FifthBell.voices(n)==4 && !FifthBell.open(n)){
                nessa(p);
                var q=DawnWitness.NESSA;
                if(follow && h!=null)return pin(p,b,"Nessa",h.offset(q.x,q.y,q.z));
            }
            return 1;
        }
        say(p,b.house.title+" under the "+b.corner()+" palace stair. Touch the lodestone with an empty hand when the rim shines, or crouch and touch it to wait for the blow."+
            (h==null?"":"   ·   "+h.offset(b.die()).toShortString()));
        if(follow && h!=null)return pin(p,b,b.house.title,h.offset(b.die()));
        return 1;
    }
    static int read(ServerPlayer p){
        int n=FifthBell.score(p);
        var h=city(p);
        say(p,"The Fifth Bell   ·   "+FifthBell.voices(n)+" of four voices"+
            (FifthBell.voices(n)>0?"   ·   "+WatchCall.status(p)+"   /adventurer bells call":""));
        BellMould first=null;
        double nearest=Double.MAX_VALUE;
        for(var b:BellMould.ALL){
            boolean ready=b.ready(n,Postbag.record(p));
            String state=b.active(n)?b.promise:!b.started(n)?"foundry":ready?"gate drum":b.boss;
            say(p,b.house.title+"   ·   "+state+"   /adventurer bells "+b.slug());
            if(b.active(n))continue;
            double d=(ready?0:b.started(n)?1:2)*1e9+(h==null?b.slot:p.blockPosition().distSqr(h.offset(b.die())));
            if(d<nearest){nearest=d;first=b;}
        }
        if(first!=null)guide(p,first,false);
        else if(!FifthBell.open(n))nessa(p);
        else say(p,FifthBell.after(n));
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var a=literal("bells").executes(c->read(c.getSource().getPlayerOrException()))
            .then(literal("call").executes(c->WatchCall.use(c.getSource().getPlayerOrException())))
            .then(literal("clear").executes(c->{
                var p=c.getSource().getPlayerOrException();
                clear(p);
                FifthBell.cancel(p);
                ReedPassage.cancel(p);
                say(p,"You've put away the bell chart.");
                return 1;
            }));
        for(var b:BellMould.ALL)a.then(literal(b.slug()).executes(c->{
            var p=c.getSource().getPlayerOrException();
            return valid(p)?guide(p,b,true):0;
        }));
        return a;
    }
}
