package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.lore.RoadLetters;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** A small player from a big show. Loaned on meeting a company,
 * it goes looking for Lio's reader at school. Only the disciple can
 * actually answer the letter. The two masks cover all the companies
 * playing that part. Walking across town cannot collect a second fee. */
public final class LastVerse {
    private LastVerse(){}
    private static final class Data {
        static final AttachmentType<Integer> CAST=AttachmentRegistry.create(Wildercord.id("penny_theatre"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        // An entity id is only a hint for the paper player's gaze.
        // Do not persist it across relogs, level changes or respawns.
        static final AttachmentType<Integer> EYES=AttachmentRegistry.create(Wildercord.id("penny_reader"),
            b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static void register(){}
    }
    static void init(){
        Data.register();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(server.getTickCount()%20!=0)return;
            for(var p:server.getPlayerList().getPlayers())guide(p);
        });
    }
    static int ink(Player p){return p.getAttachedOrElse(Data.CAST,0);}
    public static int player(Player p){return selected(ink(p));}
    public static int eyes(Player p){return p.getAttachedOrElse(Data.EYES,0);}
    static int selected(int ink){
        int n=((ink>>>16)&15)-1;
        return n>=0 && n<8 && (ink&1<<n)!=0?n:-1;
    }
    static int pick(int ink,int n){
        if(n<0)return ink&65535;
        if(n>=8 || (ink&1<<n)==0)return ink;
        return (ink&65535)|((n+1)<<16);
    }
    static int take(int ink,int n,long record){
        if(n<0 || n>=8)return ink;
        return pick(ink|1<<n|(Keepsake.answered(record,n)?256<<n:0),n);
    }
    static boolean told(int ink,int n){return n>=0 && n<8 && (ink&(256<<n))!=0;}
    static int count(int ink){return Integer.bitCount(ink&0xff00);}
    static int prize(int before,int after){
        if(count(after)<=count(before))return 0;
        return count(after)==8?360:90;
    }
    static String title(int n){return RoadLetters.line(n,"title").getString();}
    static String reader(int n){return RoadLetters.line(n,"role").getString();}
    static Manifest ship(int n){
        for(var f:Manifest.ALL)if(f.proof.slot==n)return f;
        return null;
    }
    static String beast(int n){
        var f=ship(n);
        return f==null?"Gravekeeper":f.boss;
    }
    static String clue(int n){
        var f=ship(n);
        if(f==null)return "Look for a sword tomb. The reliquary wakes the Gravekeeper. Any keepsake for this letter will do. Open H and look in the Satchel.";
        return f.water()+" pier at Oathhold. Load "+f.ship+" at the winch, then use /adventurer cargo "+f.slug()+
            " for a course to "+f.boss+". Any keepsake for this letter will do.";
    }
    static SectMember near(ServerPlayer p,int n){
        if(n<0 || p.level().dimension()!=Level.OVERWORLD || !p.isAlive() || p.isSpectator())return null;
        double best=96*96;
        SectMember found=null;
        for(var m:p.level().getEntitiesOfClass(SectMember.class,p.getBoundingBox().inflate(96,48,96))){
            if(!m.isAlive() || m.isInvisibleTo(p) || !RoadLetters.reader(n,m))continue;
            double d=p.distanceToSqr(m);
            if(d<best){best=d;found=m;}
        }
        return found;
    }
    static void guide(ServerPlayer p){
        int n=player(p),last=eyes(p),id=0;
        if(n>=0){
            long mail=Postbag.record(p);
            if(Keepsake.known(mail,n) && !Keepsake.answered(mail,n)){
                var m=near(p,n);
                if(m!=null)id=m.getId();
            }
        }
        if(id!=last)p.setAttached(Data.EYES,id);
    }
    static void change(ServerPlayer p,int value){
        if(ink(p)!=value)p.setAttached(Data.CAST,value);
        guide(p);
    }
    static String borrow(ServerPlayer p,PennyPlayer f){
        int n=f.play(),before=ink(p);
        if(!SeventhPane.valid(p) || p.isCreative())return "Come back when you can take the little one out on the road.";
        long mail=Postbag.record(p);
        int after=take(before,n,mail),xp=prize(before,after);
        change(p,after);
        if(xp>0){
            p.giveExperiencePoints(xp);
            say(p,"The Last Verse   ·   "+count(after)+" of 8 endings   ·   +"+xp+" XP");
        }
        say(p,"/adventurer theatre   ·   /adventurer theatre quiet to fold the puppet away.");
        if(told(after,n))return "Keep it. We put your name on the inside, where the hands go. "+PennyVoice.ending(n,f.street().ending(mail));
        if(Keepsake.known(mail,n))return "Take the puppet to any school. It'll point at the "+reader(n)+". Ask about the post. Tell us the ending when you come back.";
        return "Look after the little one. First we need a keepsake. "+clue(n);
    }

    static BlockPos stage(int n,BlockPos here){
        BlockPos best=null;
        for(var s:ShowStreet.ALL)if(s.play()==n){
            var at=new BlockPos(s.x(0,0),s.floor(),s.z(0,0));
            if(best==null || here.distSqr(at)<here.distSqr(best))best=at;
        }
        return best;
    }
    static String way(ServerPlayer p,int n){
        var q=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        if(q==null)return "At Oathhold, take the ring street outside the palace moat. Each side has all eight plays.";
        var home=new BlockPos(q.originX(),q.baseY(),q.originZ());
        return "Closest stage   ·   "+home.offset(stage(n,p.blockPosition().subtract(home))).toShortString();
    }
    private static int read(ServerPlayer p,int turn){
        if(turn==-1){
            change(p,pick(ink(p),-1));
            say(p,"The puppet is asleep in your pocket.");
            return 1;
        }
        int selected=player(p);
        if(turn>=0){
            if((ink(p)&1<<turn)==0){
                say(p,title(turn)+"   ·   "+way(p,turn)+"   ·   Ask a player to lend you the puppet.");
                return 1;
            }
            change(p,pick(ink(p),turn));
            selected=turn;
        }
        say(p,"The Last Verse   ·   "+count(ink(p))+" / 8   ·   /adventurer theatre 1–8   ·   /adventurer theatre quiet");
        if(turn<0)for(int i=0;i<8;i++)
            say(p,(i==selected?"◆ ":"")+ (i+1)+"  "+title(i)+"   ·   "+
                (told(ink(p),i)?"Keep":(ink(p)&1<<i)!=0?"On loan":"Find a company"));
        if(selected<0)return 1;
        int n=selected;
        long mail=Postbag.record(p);
        say(p,title(n)+"   ·   "+way(p,n));
        if(Keepsake.answered(mail,n)){
            say(p,told(ink(p),n)?PennyVoice.ending(n,Keepsake.alternative(mail,n)?2:1):"Give the company Lio's ending.");
        }else if(!Keepsake.known(mail,n))say(p,clue(n));
        else {
            var m=near(p,n);
            say(p,m==null?"Look for a school's "+reader(n)+". Ask about the post.":
                m.person().nameIn(m.campus())+"   ·   "+m.blockPosition().toShortString()+"   ·   Ask about the post.");
        }
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("theatre").executes(c->read(c.getSource().getPlayerOrException(),-2))
            .then(literal("quiet").executes(c->read(c.getSource().getPlayerOrException(),-1)))
            .then(argument("number",IntegerArgumentType.integer(1,8)).executes(c->
                read(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"number")-1)));
    }
}
