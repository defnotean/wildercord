package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;

/** The order book is independent of world time, the loaded citizens and
 * other players' decisions. All routes originate in an offered page. */
public final class GuildOrders {
    private GuildOrders(){}
    private static final class Data {
        static final AttachmentType<GuildBook> ORDERS=AttachmentRegistry.create(Wildercord.id("little_guilds"),
            b->b.persistent(GuildBook.SAVE).copyOnDeath().syncWith(GuildBook.WIRE,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();GuildLight.init();}
    public static GuildBook book(Player p){return p==null?GuildBook.EMPTY:p.getAttachedOrElse(Data.ORDERS,GuildBook.EMPTY);}
    static void write(ServerPlayer p,GuildBook old,GuildBook now,GuildLane l){
        if(old==now)return;
        p.setAttached(Data.ORDERS,now);
        GuildLight.share(p,now);
        if(l==null)return;
        int xp=now.gained(old,l);
        if(xp>0){
            p.giveExperiencePoints(xp);
            say(p,OpenOrders.get(l).title()+"   ·   "+now.voices(l)+" of 4 voices   ·   +"+xp+" XP");
            FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.53F,xp>=65?1.5F:xp>=30?1F:1.206F);
        }
        int r=l.road(),tier=now.rank(r);
        if(tier>old.rank(r)){
            var light=GuildLight.at(r+1);
            say(p,(tier==1?"You earned ":tier==4?"A crown for ":"A brighter flame for ")+light.name+
                " the "+light.shape+"   ·   "+light.help+" ("+light.seconds(tier)+" s)");
            if(tier==1){
                say(p,"Hold a compass or crouch empty-handed to ask your light the way. Switch at a runner or use /adventurer orders light");
            }
        }
    }
    public static String street(GuildLane l){return LittleGuilds.get(l).street();}
    public static String title(GuildLane l){return OpenOrders.get(l).title();}

    /** Choose work nearby. A partly heard story wins over a fresh one
     * across the street. Settled streets only win after every order in
     * this district is complete and there are voices left to hear. */
    public static GuildLane nearest(GuildBook b,double x,double z,int road){
        GuildLane best=null;
        double cost=Double.POSITIVE_INFINITY;
        for(var l:GuildLane.ALL){
            if(road>=0 && l.road()!=road || b.choice(l)!=0 && b.voices(l)==4)continue;
            double u=l.east(26,0)-x,v=l.south(26,0)-z;
            double score=Math.hypot(u,v)+(b.choice(l)!=0?5000:b.marks(l)==0?42:0);
            if(score<cost){best=l;cost=score;}
        }
        return best;
    }
    public static BenchHand suggest(GuildBook b,GuildLane l,double x,double z){
        BenchHand best=null;
        double cost=Double.POSITIVE_INFINITY;
        for(int i=0;i<6;i++){
            var f=BenchHand.get(l.id()*6+i+1);
            if(b.ready(l)!=f.runner() || b.heard(f))continue;
            double u=f.post().lx()+.5-x,v=f.post().lz()+.5-z;
            double score=u*u+v*v;
            if(score<cost){best=f;cost=score;}
        }
        return best;
    }
    static int show(ServerPlayer p,int road){
        var b=book(p);
        var h=WingForge.city(p);
        double x=h==null?0:p.getX()-h.getX(),z=h==null?0:p.getZ()-h.getZ();
        var l=nearest(b,x,z,road);
        say(p,"The little guilds   ·   "+b.done(-1)+" / 48 orders   ·   Clock "+b.done(0)+
            "   Lists "+b.done(1)+"   Abbey "+b.done(2)+"   Harbour "+b.done(3));
        if(b.done(-1)>0)say(p,"Guild lanterns   ·   /adventurer orders light");
        if(l==null){
            say(p,road<0?"You heard every voice on the four avenues.":"All six neighbours on each street have your answer.");
            return 1;
        }
        var f=suggest(b,l,x,z);
        var at=f.post();
        say(p,l.avenue()+"   ·   "+street(l)+"   ·   "+title(l)+"   ·   "+b.voices(l)+"/4");
        say(p,(b.ready(l)?"Give either runner your order. Find ":b.choice(l)!=0?"Hear the rest. Find ":"Hear two craftspeople. Find ")+
            f.name()+" ("+f.job().title+")"+(h==null?" in Oathhold.":"   ·   "+h.offset(at.lx(),at.ly(),at.lz()).toShortString()));
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var branch=literal("orders").executes(c->show(c.getSource().getPlayerOrException(),-1));
        String[] roads={"clock","lists","abbey","harbour"};
        for(int i=0;i<roads.length;i++){
            int road=i;
            branch.then(literal(roads[i]).executes(c->show(c.getSource().getPlayerOrException(),road)));
        }
        return branch.then(GuildLight.command());
    }
}
