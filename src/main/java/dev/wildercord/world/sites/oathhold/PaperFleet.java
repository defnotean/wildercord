package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FoldRace.*;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;
import static java.lang.Math.*;

/** The gold tile starts one public race at this lock. Only the racer
 * can steer. The server judges the actual crossing of the two hulls and
 * keeps personal bests, even for losing heats. No timers persist on disk. */
public final class PaperFleet {
    private PaperFleet(){}
    private static final class Data {
        static final AttachmentType<FoldRace> RUN=AttachmentRegistry.create(Wildercord.id("paper_fleet"),
            b->b.syncWith(StreamCodec.composite(
                BlockPos.STREAM_CODEC,FoldRace::home,ByteBufCodecs.VAR_INT,FoldRace::club,
                ByteBufCodecs.VAR_LONG,FoldRace::start,ByteBufCodecs.VAR_INT,FoldRace::layout,
                ByteBufCodecs.VAR_INT,FoldRace::passed,FoldRace::new),AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        RiverNames.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var heat=current(p);
                if(heat!=null)tick(p,heat);
            }
        });
    }
    public static FoldRace current(Player p){return p.getAttached(Data.RUN);}

    private static boolean stands(ServerPlayer p,Season g,BlockPos h){
        double x=p.getX()-(h.getX()+g.x+.5),v=g.face*(p.getZ()-(h.getZ()+g.z+.5)),y=p.getY()-h.getY();
        if(!SeventhPane.valid(p) || p.hurtTime>0 || p.isSleeping() || p.isPassenger() || p.isVehicle()
                || p.getAbilities().flying || abs(x)>=3.49 || v<23.52 || v>28.48 || y<.96 || y>2.31)return false;
        var l=p.level();
        var post=g.at(h,0,Season.CROWN,0);
        var tile=g.at(h,0,0,Season.LINE);
        return l.hasChunkAt(post) && l.hasChunkAt(tile) && l.getBlockState(post).is(Blocks.SEA_LANTERN)
            && l.getBlockState(tile).is(Blocks.GOLD_BLOCK);
    }

    static InteractionResult tile(ServerPlayer p,BlockPos key){
        if(p.level().dimension()!=Level.OVERWORLD || !p.getMainHandItem().isEmpty() || p.isSpectator()
            || !key.closerToCenterThan(p.position(),5.2))return InteractionResult.PASS;
        var at=OathholdLaw.chart(p.level(),key).orElse(null);
        if(at==null)return InteractionResult.PASS;
        var h=new BlockPos(at.originX(),at.baseY(),at.originZ());
        var g=Season.near(key.getX()-h.getX(),key.getZ()-h.getZ());
        if(g==null || !key.equals(g.at(h,0,0,Season.LINE)) || !p.level().getBlockState(key).is(Blocks.GOLD_BLOCK))
            return InteractionResult.PASS;
        if(!stands(p,g,h)){
            say(p,"Come onto the striped boards in front of the gate. Rest your feet before you start.");
            return InteractionResult.SUCCESS;
        }
        if(current(p)!=null)return InteractionResult.SUCCESS;
        for(var other:p.level().players()){
            var heat=current(other);
            if(heat!=null && heat.gate()==g && h.equals(heat.home())){
                say(p,other.getName().getString()+" has the water. You'll have the next turn.");
                return InteractionResult.SUCCESS;
            }
        }
        int layout=floorMod(TournamentPrizes.day(p)*5+g.ordinal()*3,16);
        var heat=new FoldRace(h,g.ordinal(),p.level().getGameTime(),layout,0);
        p.setAttached(Data.RUN,heat);
        say(p,g.name+"   ·   Face the gate. Your boat has a red sail. Walk left and right to catch six lights.");
        p.level().playSound(null,key,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.64F,1.28F);
        watch(p,heat,1,0,heat.distance(0),true);
        return InteractionResult.SUCCESS;
    }

    private static Vec3 point(FoldRace heat,double x,double z){
        var g=heat.gate();
        return Vec3.atBottomCenterOf(heat.home()).add(g.x+g.face*x,.73,g.z+g.face*z);
    }

    private static void watch(ServerPlayer p,FoldRace race,int gesture,double u,double v,boolean everyone){
        var here=point(race,u,v);
        var middle=point(race,0,14);
        for(var f:p.level().getEntitiesOfClass(OathholdCitizen.class,AABB.ofSize(middle,34,8,36),
                c->c.club!=null && c.club.gate()==race.gate() && c.freeForWork())){
            if(!everyone && (f.club.vendor() || f.distanceToSqr(here)>144))continue;
            f.watchBout(here,gesture);
        }
    }

    private static void tick(ServerPlayer p,FoldRace race){
        var g=race.gate();
        int k=race.age(p.level().getGameTime()),end=race.finish();
        if(k>end){
            if(k>end+LAP || !SeventhPane.valid(p) || !g.at(race.home(),0,0,26).closerToCenterThan(p.position(),19))
                p.removeAttached(Data.RUN);
            return;
        }
        if(k<0 || !stands(p,g,race.home())){
            p.removeAttached(Data.RUN);
            if(p.isAlive())say(p,"The paper folds. No mark on your card. Touch gold for another go.");
            return;
        }
        var l=p.level();
        if(k==16 || k==36 || k==READY){
            l.playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_PLING.value(),SoundSource.PLAYERS,.64F,k==READY?1.78F:.896F);
        }
        for(int n=0;n<END;n++){
            if(k!=race.cross(n))continue;
            double u=race.helm(p.getX());
            race=race.score(n,u);
            boolean win=race.through(n);
            if(win)p.setAttached(Data.RUN,race);
            var pos=point(race,u,race.v(n));
            l.sendParticles(win?ParticleTypes.END_ROD:ParticleTypes.SPLASH,pos.x,pos.y,pos.z,win?23:13,.29,.35,.15,.102);
            l.playSound(null,BlockPos.containing(pos),win?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.PLAYER_SPLASH,
                SoundSource.PLAYERS,1.62F,win?.742F+race.score()*.111F:.68F);
            watch(p,race,win?3:2,u,race.v(n),false);
        }
        if(k==end){
            boolean victory=race.score()>=WIN;
            watch(p,race,victory?3:2,race.helm(p.getX()),NEAR,true);
            sign(p,race);
            l.playSound(null,p.blockPosition(),victory?SoundEvents.PLAYER_LEVELUP:SoundEvents.BELL_BLOCK,
                SoundSource.PLAYERS,.66F,victory?1.318F:.636F);
        }
        if(k%4==0 || k==end)p.sendOverlayMessage(Component.literal(caption(race,k)));
    }

    static String caption(FoldRace race,int k){
        int i=race.due(k);
        String score=race.score()+"   /   "+race.otherScore(k);
        if(k==race.finish())return (race.score()>=WIN?"Victory":"Home")+"     "+score;
        if(i==END)return "Stay on the mat     "+score+"     Coming home";
        int lane=race.target(i);
        String steer=lane==0?"CENTER":lane<0?"<<  LEFT":"RIGHT  >>";
        int last=i==0?READY:race.cross(i-1);
        String start=k<READY?"Face the arch   "+(int)ceil((READY-k)/20.):
            k-last<11 && i>0?(race.through(i-1)?"Light!":"Miss"):i<4?"Out":"Home";
        return start+"     "+steer+"     "+(i+1)+"/8     Red "+race.score()+"   Blue "+race.otherScore(k);
    }

    static int trail(ServerPlayer p){
        int bits=card(p);
        say(p,"The Twenty-Eighth Name   ·   "+wins(bits)+"/4 sails   ·   "+survivors(bits)+" rescued   ·   "+gilded(bits)+"/4 gold oars.");
        var city=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        BlockPos h=city==null?null:new BlockPos(city.originX(),city.baseY(),city.originZ());
        for(var g:Season.PORTS){
            String where=h==null?(g.face<0?"north":"south")+(g.side<0?"west":"east")+" lock in Oathhold":
                g.at(h,0,0,Season.LINE).toShortString();
            say(p,g.name+"   ·   "+where+"   ·   "+(tried(bits,g)?best(bits,g)+"/8":"No run yet"));
        }
        if((bits&NAME)!=0){
            say(p,"/adventurer boats sail   ·   Look down at open water to launch "+((bits&LIGHTS)!=0?"Watchlight.":"All Aboard.")+
                " A perfect run at all four clubs crowns your swan.");
        }else if(wins(bits)==4){
            say(p,"Show Ada Hole all four sails on the right bank by the carp"+
                (h==null?".":" at "+Season.LEAF.at(h,5,1,18).toShortString()+"."));
        }else{
            say(p,"Stand on the stripes. Empty hand on the gold square, look up, walk sideways. Red sail. Six lights win a race.");
        }
        return 1;
    }
}
