package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import static net.minecraft.world.InteractionResult.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Working copies live only as long as the player stays at the bench.
 * The server resolves ordinary right clicks on the three real plates.
 * Students at the same bench see separate demonstrations. */
public final class WingLesson {
    private WingLesson(){}
    public static final int HIDDEN=9;
    static String lesson(int q){
        return switch(q){
            case 0 -> "Wait for each hinge to glow, then strike it. Watch the hammer.";
            case 1 -> "Watch the lamps. Repeat the four colours. Crouch and tap white to see them again.";
            case 2 -> "Follow the shuttle. Crouch under a thread or stand up to weave over it.";
            default -> "Catch the crest on the marked tile. The wave comes back if you miss.";
        };
    }
    private static int base(GuildSquare a){return a.trim()+5*a.trade().ordinal()+a.number()*7;}
    private static String tile(int i){return i<0?"Copper":i==0?"White":"Teal";}
    private static Block plate(int i){return i<0?COPPER:i==0?CHISELED_QUARTZ_BLOCK:TEAL;}

    public record Turn(BlockPos centre,int branch,int step,long since,int slips){
        public GuildSquare shop(){return GuildSquare.get(abs(branch));}
        public int side(){return branch<0?-1:1;}
        public int quarter(){return shop().quarter();}
        public int size(){return quarter()==2?6:4;}
        public boolean done(){return step>=size();}
        public int age(long tick){return (int)clamp(tick-since,-1000L,1000L);}
        public int key(int n){
            int b=base(shop()),s=(b&1)==0?1:-1;
            return switch(quarter()){
                case 0 -> n==0?0:n==1?s:n==2?-s:0;
                case 1 -> {
                    int u=b%3;
                    int i=switch(n){case 0->u;case 1->u+s;case 2->u-s;default->u+(b/3)%2*s;};
                    yield floorMod(i,3)-1;
                }
                case 2 -> s*switch(n){case 0,4->1;case 1,3->0;default->-1;};
                default -> n==0?s:n==1?0:n==2?-s:0;
            };
        }
        public boolean under(){return quarter()==2 && ((step+base(shop()))&1)==0;}
        public int heat(){return 16+floorMod(7*step+base(shop()),17);}
        public int pulse(){return slips>=2?36:24;}
        public int bell(int age){return age<10?-1:(age-10)/pulse();}
        public int reveal(){return 10+4*pulse();}
        public double tide(double age){
            return -key(0)*cos(max(0,age)*PI/(slips>=2?80:52));
        }
        public boolean open(int age){
            if(age<4 || done())return false;
            return switch(quarter()){
                case 0 -> age>=heat();
                case 1 -> step>0 || age>=reveal();
                case 2 -> true;
                default -> abs(key(step)-tide(age))<.49;
            };
        }
        public int shown(int age){
            if(done())return HIDDEN;
            if(quarter()!=1)return key(step);
            if(step!=0 || age>=reveal() || age<10 || (age-10)%pulse()>pulse()-5)return HIDDEN;
            return key(bell(age));
        }
        public String prompt(int age){
            String progress=(step+1)+" / "+size()+"    ";
            int k=key(step);
            return progress+switch(quarter()){
                case 0 -> tile(k)+(open(age)?"   ·   Strike now":"   ·   Heating…");
                case 1 -> step==0 && age<reveal()?
                    "Watch   ·   "+(shown(age)==HIDDEN?"…":tile(shown(age))):
                    "Repeat the lights   ·   Crouch + white to replay";
                case 2 -> tile(k)+(under()?"   ·   Crouch under":"   ·   Stand over");
                default -> tile(k)+(open(age)?"   ·   Catch!":"   ·   Wait for foam");
            };
        }
        Turn hit(int i,boolean low,long now){
            int age=age(now);
            if(done() || age<4 || age>600 || abs(i)>1)return this;
            if(quarter()==1 && low && i==0)return new Turn(centre,branch,0,now,slips+1);
            if(!open(age)){
                if(quarter()==3 && age>10 && slips<2 && i==key(step))return new Turn(centre,branch,step,now,slips+1);
                return this;
            }
            if(i!=key(step)){
                return quarter()==1?new Turn(centre,branch,0,now,slips+1):this;
            }
            if(quarter()==2 && low!=under())return this;
            return new Turn(centre,branch,step+1,now,slips);
        }
    }

    /** A personal model on the table. No journal or letter text goes
     * over the wire. One bit for each witness, four for the parts. */
    public record Model(int flags,int voices,int ink,long flight){
        public int fittings(){return flags&15;}
        public boolean fitted(){return (flags&16)!=0;}
        public boolean ready(){return fittings()==15 && Integer.bitCount(voices)>=3;}
        public double age(double now){return flight<0?1000:now-flight;}
    }
    static Model model(Tailwind a,GuildLetters b,int voices,long t){
        boolean ready=a.built() && a.parts()==a.fitted();
        return new Model(a.fittings()+(ready?16:0),voices&4095,a.pattern(b,voices),t);
    }
    public static Model exhibit(Player p){return p.getAttached(Data.MODEL);}
    private static void loft(ServerPlayer p,boolean launch){
        var previous=exhibit(p);
        var bill=Playbill.watching(p);
        if(bill==null || p.level().dimension()!=net.minecraft.world.level.Level.OVERWORLD ||
            !Tailwind.TABLE.offset(bill.origin()).closerToCenterThan(p.position(),34)){
            if(previous!=null)p.removeAttached(Data.MODEL);
            return;
        }
        long time=launch?p.level().getGameTime():previous==null?-1:previous.flight;
        var next=model(Tailwind.read(p),GuildLetters.read(p),FisherVoice.heard(p),time);
        if(!next.equals(previous))p.setAttached(Data.MODEL,next);
    }
    private static final class Data {
        static final AttachmentType<Model> MODEL=AttachmentRegistry.create(Wildercord.id("loft_model"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_INT,Model::flags,ByteBufCodecs.VAR_INT,Model::voices,
                ByteBufCodecs.VAR_INT,Model::ink,ByteBufCodecs.VAR_LONG,Model::flight,Model::new),
                AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Turn> CURRENT=AttachmentRegistry.create(Wildercord.id("sail_bench"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Turn::centre,
                ByteBufCodecs.VAR_INT,Turn::branch,ByteBufCodecs.VAR_INT,Turn::step,
                ByteBufCodecs.VAR_LONG,Turn::since,ByteBufCodecs.VAR_INT,Turn::slips,Turn::new),
                AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    public static Turn current(Player p){return p.getAttached(Data.CURRENT);}
    static void init(){
        Data.init();
        Tailwind.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                if((p.tickCount+p.getId())%12==0)loft(p,false);
                var a=current(p);
                if(a!=null)tick(p,a);
            }
        });
    }
    private static void tell(ServerPlayer p,String s){
        p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.AQUA));
    }
    private static void tick(ServerPlayer p,Turn a){
        int age=a.age(p.level().getGameTime());
        if(age<0 || age>600 || !a.centre.closerToCenterThan(p.position(),8) ||
                p.level().dimension()!=net.minecraft.world.level.Level.OVERWORLD ||
                !p.isAlive() || p.isSpectator() || age%20==0 && (!SeventhPane.valid(p) || !intact(p,a.centre,a.side()))){
            p.removeAttached(Data.CURRENT);
            return;
        }
        if(age%3==0)p.sendOverlayMessage(Component.literal(a.prompt(age)).withStyle(a.open(age)?ChatFormatting.YELLOW:ChatFormatting.AQUA));
        int i=a.shown(age);
        if(i==HIDDEN)return;
        if(a.quarter()==0 && age==a.heat() || a.quarter()==1 && (age-10)%a.pulse()==0
            || a.quarter()==2 && age==5 || a.quarter()==3 && a.open(age) && !a.open(age-1)){
            note(p,i);
        }
    }
    private static void note(ServerPlayer p,int i){
        var work=current(p);
        var at=work!=null?work.centre.offset(work.side()*i*3,0,0):p.blockPosition();
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
            SoundEvents.NOTE_BLOCK_CHIME,SoundSource.BLOCKS,at.getX()+.5,at.getY()+1.1,at.getZ()+.5,
            .72F,i<0?.64F:i==0?.904F:1.28F,p.getRandom().nextLong()));
    }
    // Trace to just inside the upper face. From a crouch a line a
    // tenth of a block deeper can hit the neighbouring inlay first.
    static Vec3 face(BlockPos at){
        return Vec3.atBottomCenterOf(at).add(0,.997,0);
    }
    private static boolean near(ServerPlayer p,BlockPos at){
        if(!at.closerToCenterThan(p.getEyePosition(),5.5) || !SeventhPane.valid(p))return false;
        var ray=p.level().clip(new ClipContext(p.getEyePosition(),face(at),
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        return ray.getType()==HitResult.Type.MISS || ray.getBlockPos().equals(at);
    }
    private static boolean has(ServerPlayer p,BlockPos pos,Block material){
        return p.level().hasChunkAt(pos) && p.level().getBlockState(pos).is(material);
    }
    private static boolean intact(ServerPlayer p,BlockPos at,int s){
        for(int i=-1;i<=1;i++){
            var tile=at.offset(3*i*s,0,0);
            if(!has(p,tile,plate(i)) || !has(p,tile.below(),LIT))return false;
        }
        return true;
    }
    private static boolean loft(ServerPlayer p,BlockPos at){
        return has(p,at.offset(-1,0,-1),COPPER) && has(p,at.offset(-1,0,1),TEAL) &&
            has(p,at.offset(1,0,-1),BOND) && has(p,at.offset(1,0,1),BRASS);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at,BlockState b){
        if(!p.getMainHandItem().isEmpty() || !b.is(CHISELED_QUARTZ_BLOCK) && !b.is(COPPER) &&
                !b.is(TEAL) && !b.is(LODESTONE))return PASS;
        var city=OathholdLaw.findContainingCity(p.level(),at).orElse(null);
        if(city==null)return PASS;
        var here=at.offset(-city.originX(),-city.baseY(),-city.originZ());
        if(here.equals(Tailwind.TABLE) && b.is(LODESTONE)){
            if(!near(p,at) || !loft(p,at))return FAIL;
            var old=Tailwind.read(p);
            if(Tailwind.assemble(p)){
                loft(p,old!=Tailwind.read(p));
                p.level().sendParticles(ParticleTypes.END_ROD,at.getX()+.5,at.getY()+1.27,at.getZ()+.5,12,.91,.081,.85,.023);
                note(p,1);
            }
            return SUCCESS;
        }
        if(here.getY()!=2 || b.is(LODESTONE))return PASS;
        int key=b.is(COPPER)?-1:b.is(TEAL)?1:0;
        for(int s:SIDES){
            var g=GuildSquare.at(here.getX()-3*s*key,here.getZ()-17*s);
            if(g==null)continue;
            var centre=at.offset(-3*s*key,0,0);
            if(!near(p,at) || !intact(p,centre,s))return FAIL;
            var mail=GuildLetters.read(p);
            if(!mail.sealed(g)){
                tell(p,mail.answered(g)?"Ask "+GuildHand.assigned(g,0).name()+" for the reply at the south bench first.":
                    "Answer "+GuildHand.assigned(g,1).name()+" at the north bench for a lesson here.");
                return SUCCESS;
            }
            long now=p.level().getGameTime();
            var before=current(p);
            if(before==null || before.branch!=g.number()*s || !before.centre.equals(centre) || before.age(now)>600){
                if(key!=0){
                    tell(p,"Touch the white tile in the middle for a lesson.");
                    return SUCCESS;
                }
                var turn=new Turn(centre,g.number()*s,0,now,0);
                p.setAttached(Data.CURRENT,turn);
                tell(p,Tailwind.piece(g)+"   ·   "+lesson(g.quarter()));
                return SUCCESS;
            }
            var next=before.hit(key,p.isShiftKeyDown(),now);
            if(before==next)return SUCCESS;
            if(next.done()){
                p.removeAttached(Data.CURRENT);
                Tailwind.award(p,g);
                note(p,1);
                p.level().sendParticles(ParticleTypes.END_ROD,at.getX()+.5,at.getY()+1.1,at.getZ()+.5,12,.27,.18,.26,.023);
            }else{
                p.setAttached(Data.CURRENT,next);
                if(next.step>before.step)note(p,key);
                else if(next.quarter()==1)tell(p,next.slips==1?"Watch those four lamps once more.":"I'll hold them a little longer.");
                else if(next.slips==2)tell(p,"I'll slow the wave down for you.");
            }
            return SUCCESS;
        }
        return PASS;
    }
}
