package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.lore.Postbag;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.world.level.block.Blocks.*;

/** The Returning Gardens. Grew up here? You can sow before your first
 * journey. Visiting a school or earning its keepsake works in either
 * order. Keep every witness, gift and letter intact. */
public final class SeedBook {
    private SeedBook(){}
    private static class Data {
        static final AttachmentType<Long> SEEDS=AttachmentRegistry.create(Wildercord.id("returning_gardens"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> TIME=AttachmentRegistry.create(Wildercord.id("flower_time"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();GardenShade.init();Herbarium.init();}
    // Four bits per road. Two for the variety, one each for sowing
    // and flowering. One shared dipper, numbered 1..8 by source.
    static final int ROOT=4,FLOWER=8;
    static final long CUP=15L<<32;
    public static long page(Player p){return p.getAttachedOrElse(Data.SEEDS,0L);}
    public static long time(Player p){return p.getAttachedOrElse(Data.TIME,0L);}
    public static int state(long page,GardenStreet a){return (int)(page>>>(a.index()*4))&15;}
    public static boolean wet(int code){return (code&3)==2;}
    public static boolean bloom(int code){return (code&FLOWER)!=0;}
    public static boolean roots(int code){return (code&ROOT)!=0;}
    public static boolean water(long page,GardenStreet a){return (page&CUP)>>>32==a.index()+1;}
    static long mark(long page,GardenStreet a,int value){
        return page^((long)(value^state(page,a))<<(4*a.index()));
    }
    public static int count(long page){return Long.bitCount(0x88888888L&page);}
    static int roads(ServerPlayer p){return SeventhPane.ink(p)&255|GlassRoad.proof(Postbag.record(p));}
    public static boolean knows(int roads,GardenStreet a){return (roads&a.road.bit)!=0;}
    static long seed(long before,GardenStreet a,int code){
        if(code!=1 && code!=2)return before;
        return mark(before,a,state(before,a)&~3|code);
    }
    static long draw(long page,GardenStreet a){
        int v=state(page,a);
        if(v==0 || roots(v))return page;
        return page&~CUP|((long)(a.index()+1)<<32);
    }
    static long plant(long page,GardenStreet a,int roads){
        int v=state(page,a);
        if(v==0 || (!water(page,a) && !roots(v)))return page;
        boolean first=!roots(v);
        return mark(first?page&~CUP:page,a,v|ROOT|(knows(roads,a)?FLOWER:0));
    }
    static String contact(ServerPlayer p,GardenStreet a){
        String visited=SeventhPane.names(p).get(a.index());
        if(!visited.isBlank())return visited;
        long bag=Postbag.record(p);
        for(var k:a.road.tokens)if(k.earned(bag))return "your keepsake from "+a.road.title;
        return a.road.title;
    }
    static boolean nearby(OathholdCitizen who,ServerPlayer p){
        var f=who.gardener();
        if(f==null || !SeventhPane.valid(p) || !who.willing(p) || who.level()!=p.level() ||
            !who.isAlive() || who.distanceToSqr(p)>36 || !p.hasLineOfSight(who))return false;
        var at=who.workplace();
        var h=OathholdLaw.chart(p.level(),at).orElse(null);
        return h!=null && at.closerToCenterThan(who.position(),f.post().tether()+1)
            && at.equals(new BlockPos(h.originX()+f.post().lx(),h.baseY()+1,h.originZ()+f.post().lz()));
    }
    static long choose(ServerPlayer p,Gardener f,int n){
        var a=f.bed().street();
        long before=page(p),after=seed(before,a,n);
        if(after!=before){
            p.setAttached(Data.SEEDS,after);
            if(bloom(state(after,a)))GardenShade.wear(p,a);
            else say(p,a.name+"   ·   "+hint(after,a,roads(p))+"   ·   /adventurer garden");
        }
        return after;
    }
    static String hint(long page,GardenStreet a,int roads){
        int v=state(page,a);
        if(v==0)return "Ask either gardener for seeds.";
        if(bloom(v))return a.strain(wet(v))+"   ·   "+GardenShade.gift(a,wet(v));
        if(!roots(v))return water(page,a)?"Water the pot on gold.":"Draw water from the tap.";
        if(knows(roads,a))return "Bring your story to the pot on gold.";
        return "Meet a pupil of "+a.road.title+" or earn a keepsake from that road.";
    }

    public static void news(ServerPlayer p,int fresh){
        if(fresh==0)return;
        long page=page(p);
        for(var a:GardenStreet.ALL)if(knows(fresh,a)){
            int v=state(page,a);
            if(roots(v) && !bloom(v))say(p,"Take the story home. Your "+a.strain(wet(v))+
                " at "+a.name+" can bloom now.   ·   /adventurer garden");
        }
    }

    static InteractionResult use(ServerPlayer p,BlockPos at){
        if(!at.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var l=p.level();
        var house=OathholdLaw.chart(l,at).orElse(null);
        if(house==null)return InteractionResult.PASS;
        var h=new BlockPos(house.originX(),house.baseY(),house.originZ());
        var f=SeedBed.at(at.getX()-h.getX(),at.getZ()-h.getZ());
        if(f==null)return InteractionResult.PASS;
        var pot=f.pot(h);
        var well=f.well(h);
        boolean tap=well.equals(at);
        if(!tap && !pot.equals(at) && !pot.above().equals(at))return InteractionResult.PASS;
        var key=tap?well:pot;
        if(!l.hasChunkAt(key) || !l.getBlockState(key.below()).is(OCHRE_FROGLIGHT) ||
            (tap?!l.getBlockState(well).is(WATER_CAULDRON):
                !l.getBlockState(pot).is(GOLD_BLOCK) || !l.getBlockState(pot.above()).is(FLOWER_POT)))
            return InteractionResult.PASS;
        if(!SeventhPane.valid(p))return InteractionResult.FAIL;
        if(!p.getMainHandItem().isEmpty()){
            say(p,"You'll need a free hand for that.   ·   /adventurer garden");
            return InteractionResult.FAIL;
        }
        var a=f.street();
        int journeys=roads(p);
        long before=page(p),after=tap?draw(before,a):plant(before,a,journeys);
        int v=state(after,a);
        String note=hint(after,a,journeys);
        if(v==0)note="Ask "+GardenPair.lives(f).keeper()+" or "+GardenPair.lives(f).carrier()+" for seeds.   ·   /adventurer garden";
        if(before==after && bloom(v) && !tap){
            GardenShade.wear(p,a);
            return InteractionResult.SUCCESS;
        }
        if(after!=before){
            p.setAttached(Data.SEEDS,after);
            if(!tap){
                p.setAttached(Data.TIME,(l.getGameTime()<<4)|a.index()+1);
                Herbarium.finish(p,a);
            }
            double x=key.getX()+.5,y=key.getY()+(tap?.98:1.48),z=key.getZ()+.5;
            l.sendParticles(ParticleTypes.SPLASH,x,y,z,13,.171,.122,.171,.108);
            l.playSound(null,at,SoundEvents.BUCKET_FILL,SoundSource.BLOCKS,.65F,tap?.95F:1.27F);
            if(bloom(v)){
                l.sendParticles(ParticleTypes.CHERRY_LEAVES,x,y+.91,z,37,.5,.87,.5,.073);
                l.playSound(null,at,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.94F,1.11F);
                p.giveExperiencePoints(70);
                note="You brought news of "+contact(p,a)+". "+count(after)+" of 8 gardens in flower.   ·   70 XP";
                GardenShade.wear(p,a);
            }else if(!tap)note=a.strain(wet(v))+" has roots! "+note;
        }
        say(p,a.name+"   ·   "+note);
        return InteractionResult.SUCCESS;
    }

    static int guide(ServerPlayer p){
        var house=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        var h=house==null?null:new BlockPos(house.originX(),house.baseY(),house.originZ());
        long page=page(p);
        int routes=roads(p);
        say(p,"Returning Gardens   ·   "+count(page)+"/8   ·   Talk empty-handed. Use a tap and then the gold pot.");
        for(var a:GardenStreet.ALL){
            String place=a.place;
            int k=state(page,a);
            if(h!=null){
                var point=Herbarium.target(Herbarium.near(a,h,p.position()),h,page);
                place=point.toShortString();
            }
            String trip=knows(routes,a)?"   ·   ✓ "+a.road.title:"   ·   "+a.road.schools;
            say(p,a.name+"   ·   "+place+"   ·   "+hint(page,a,routes)+(bloom(k)?"   ·   wear "+a.key():trip));
        }
        if(count(page)>0)GardenShade.status(p);
        return 1;
    }
}
