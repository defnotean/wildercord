package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cooking.SchoolDish;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;

/** Willa taught her sister to send a lantern in the shape of a crane.
 * The light can go to the court of a real, already known friend.
 * The school and the return berth are immutable during the flight. */
public final class TwinWindows {
    private TwinWindows(){}
    public static final BlockPos FOLD=new BlockPos(-41,1,-268),LIGHT=new BlockPos(41,1,-268);
    public static final int WILLA=1,BRYN=2,PAPER=4,OPEN=8,BLUE=16;
    private static final int ADDRESS=31<<5;
    private static final class Data {
        static final AttachmentType<Integer> RECORD=AttachmentRegistry.create(Wildercord.id("two_windows"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> WHEN=AttachmentRegistry.create(Wildercord.id("two_lamps"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();CranePassage.init();LampLetters.init();}
    public static int score(Player p){return p.getAttachedOrElse(Data.RECORD,0);}
    public static long lifted(Player p){return p.getAttachedOrElse(Data.WHEN,-10000L);}
    public static boolean lit(int n){return (n&OPEN)!=0;}
    public static boolean blue(int n){return (n&BLUE)!=0;}
    public static int answers(int n){return Integer.bitCount(n>>>10&65535);}
    public static boolean heard(int n,int school){return school>=0 && school<16 && (n&(1<<(10+school)))!=0;}
    static int remember(int n,int school){
        if(!lit(n) || school<0 || school>=16)return n;
        return n|1<<(10+school);
    }
    static int choose(int n,int school){
        if(school<0 || school>=16)return n;
        return n&~ADDRESS | (school+1)<<5;
    }
    static CourtRoll.Host find(int n,List<CourtRoll.Host> list){
        int v=(n>>>5&31)-1;
        for(var h:list)if(h.school()==v)return h;
        return list.isEmpty()?null:list.getLast();
    }
    static CourtRoll.Host next(int n,List<CourtRoll.Host> list){
        var prev=find(n,list);
        if(prev==null)return null;
        return list.get((list.indexOf(prev)+1)%list.size());
    }
    public static CourtRoll.Host selected(Player p){return find(score(p),CourtMap.read(p).friends());}
    static String address(CourtRoll.Host f){
        return f.name()+" at "+SchoolDish.of(f.school()).hall();
    }
    static String story(ServerPlayer p,LanternFamily f,String memory){
        if(f.head() && SeventhPane.valid(p)){
            int n=score(p);
            p.setAttached(Data.RECORD,n|(f.red()?WILLA:BRYN));
        }
        return memory;
    }

    static String hint(int n){
        if((n&WILLA)==0)return "Meet Willa Aster, the paper folder by the west fountain outside High Bell. Ask why her bird only has one wing.";
        if((n&BRYN)==0)return "Cross Abbey Road. Ask Bryn Aster, the lamplighter by the east fountain, about the other wing.";
        if((n&PAPER)==0)return "Touch the west gold flecked stone with an empty hand to fold the wings. Crouch for blue paper, stand for red.";
        if(!lit(n))return "Touch the matching stone at the east fountain with an empty hand and look up. The sisters will light both windows.";
        return "Choose a friend at the west inlay. Crouch and touch the east one to fly. /adventurer cranes home brings you back from school.";
    }
    static int fold(int n,boolean blue){
        if((n&3)!=3)return n;
        return (n|PAPER)&~BLUE | (blue?BLUE:0);
    }
    static int light(int n){return (n&7)==7?n|OPEN:n;}
    private static void fire(ServerPlayer p,int n){
        int after=light(n);
        if(!lit(after))return;
        p.setAttached(Data.RECORD,after);
        p.setAttached(Data.WHEN,p.level().getGameTime());
        p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.78F,.83F);
        if(!lit(n)){
            p.giveExperiencePoints(125);
            say(p,"Bryn   ·   Look up! I can see her window from here.   +125 XP");
            say(p,"The crane can take you to people you know at school. Make a friend at 8 affinity first.   /adventurer cranes");
        }
    }
    private static void turn(ServerPlayer p,int n){
        var f=next(n,CourtMap.read(p).friends());
        if(f==null){
            say(p,"Willa   ·   Get to know a disciple at school first. Talk at 8 affinity and I'll remember where they live.");
            return;
        }
        p.setAttached(Data.RECORD,choose(n,f.school()));
        say(p,"Willa   ·   For "+address(f)+". Touch again to change the name, or crouch and touch the east stone to fly.");
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || !at.closerToCenterThan(p.position(),5.45))return InteractionResult.PASS;
        var city=WingForge.city(p);
        if(city==null)return InteractionResult.PASS;
        var local=at.subtract(city);
        if(!FOLD.equals(local) && !LIGHT.equals(local))return InteractionResult.PASS;
        if(!SeventhPane.valid(p) || !WatchCall.eligible(p))return InteractionResult.FAIL;
        int n=score(p);
        long age=p.level().getGameTime()-lifted(p);
        if(CranePassage.flying(p))return InteractionResult.SUCCESS_SERVER;
        if((n&3)!=3)say(p,hint(n));
        else if(FOLD.equals(local)){
            if(lit(n) && !p.isShiftKeyDown())turn(p,n);
            else{
                int after=fold(n,lit(n)?!blue(n):p.isShiftKeyDown());
                p.setAttached(Data.RECORD,after);
                p.level().playSound(null,at,SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.87F,1.29F);
                say(p,(blue(after)?"Blue paper":"Red paper")+"   ·   "+hint(after));
            }
        }else if((n&PAPER)==0)say(p,hint(n));
        else if(lit(n) && p.isShiftKeyDown())CranePassage.take(p,city);
        else if(age<0 || age>=196)fire(p,n);
        else p.sendOverlayMessage(Component.literal("Watch the lights above the two fountains."));
        return InteractionResult.SUCCESS_SERVER;
    }
    public static boolean invited(ServerPlayer p,SectMember m){
        var h=CranePassage.guest(p);
        return h!=null && h.here(m) && lit(score(p));
    }
    /** Called at the end of a shared release at school. */
    public static void reply(ServerPlayer p,SectMember m){
        if(!invited(p,m))return;
        LampLetters.keep(p,m);
        int n=score(p),id=m.school();
        if(heard(n,id))return;
        int after=remember(n,id);
        p.setAttached(Data.RECORD,after);
        p.giveExperiencePoints(90);
        say(p,"Two Windows   ·   "+answers(after)+" of 16 schools alight.   +90 XP   ·   /adventurer cranes home");
    }
    static int read(ServerPlayer p){
        int n=score(p);
        var abroad=CranePassage.guest(p);
        if(abroad!=null){
            say(p,"A light for "+address(abroad)+". Crouch and greet your friend with an empty hand.");
            say(p,"Find "+abroad.name()+"   ·   "+CranePassage.school(p).toShortString()+
                "   ·   /adventurer register map cranes to follow   ·   /adventurer cranes home to return.");
            return 1;
        }
        say(p,"Two Windows   ·   "+hint(n));
        if(lit(n)){
            var f=selected(p);
            if(f==null)say(p,"Talk to a school friend at 8 affinity to leave your first address.");
            else say(p,"For "+address(f)+"   ·   "+answers(n)+" of 16 schools. Crouch at the west stone to change colours.");
        }
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("cranes").executes(c->read(c.getSource().getPlayerOrException()))
            .then(literal("read").executes(c->LampLetters.read(c.getSource().getPlayerOrException())))
            .then(literal("home").executes(c->CranePassage.home(c.getSource().getPlayerOrException())))
            .then(literal("stay").executes(c->CranePassage.stay(c.getSource().getPlayerOrException(),false))
                .then(literal("confirm").executes(c->CranePassage.stay(c.getSource().getPlayerOrException(),true))));
    }
}
