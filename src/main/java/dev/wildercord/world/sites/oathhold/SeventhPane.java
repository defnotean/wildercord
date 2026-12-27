package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.lore.Postbag;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.world.level.block.Blocks.*;

import static dev.wildercord.world.sites.oathhold.GlassCourts.*;
import static java.lang.Math.*;

/** The Seventh Pane. Ink has eight witness bits, eight sockets,
 * the four blows at the furnace and the two letters at the end.
 * Visits work in either order. Gifts stay in the courier's bag. */
public final class SeventhPane {
    private SeventhPane(){}
    public static final int ALL=255, GLASS=4<<16, HESTER=1<<19, HEARTH=1<<20, TRAVELLER=1<<21, END=HEARTH|TRAVELLER;
    private static final String[] KEYS={"left","middle","right"};
    public static int stage(int ink){return min(4,(ink>>>16)&7);}
    public static int lamps(int ink){return (ink>>>8)&ALL;}
    public static int count(int ink){return Integer.bitCount(lamps(ink));}
    public static int due(int step){return switch(step){case 0->0;case 1,3->2;case 2->1;default->-1;};}
    static int strike(int ink,int key){
        int at=stage(ink);
        if(at==4 || key<0 || key>2)return ink;
        int next=due(at)==key?at+1:key==0?1:0;
        return ink&~(7<<16) | next<<16;
    }
    static int hang(int ink,long bag){
        return stage(ink)<4?ink:ink|((ink&ALL)|GlassRoad.proof(bag))<<8;
    }
    static int lastLetter(int ink,GlassFolk seat,int n){
        if(count(ink)!=8 || (ink&END)!=0)return ink;
        if(seat==GlassFolk.HESTER && n==4)return ink|HESTER;
        if((ink&HESTER)!=0 && seat==GlassFolk.NELL && (n==5 || n==6))return ink|(n==5?HEARTH:TRAVELLER);
        return ink;
    }

    private static final class Data {
        static final AttachmentType<Integer> INK=AttachmentRegistry.create(Wildercord.id("seventh_pane"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> MEND=AttachmentRegistry.create(Wildercord.id("kiln_work"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Map<String,String>> NAMES=AttachmentRegistry.create(Wildercord.id("glass_witness"),
            b->b.persistent(Codec.unboundedMap(Codec.STRING,Codec.STRING)).copyOnDeath());
        static final AttachmentType<BlockPos> TOWN=AttachmentRegistry.create(Wildercord.id("owl_roost"),
            b->b.persistent(BlockPos.CODEC).copyOnDeath());
        static final AttachmentType<Boolean> ATLAS=AttachmentRegistry.create(Wildercord.id("entered_map"),
            b->b.persistent(Codec.BOOL).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();OwlCompass.init();GlassHome.init();}
    public static int ink(Player p){return p.getAttachedOrElse(Data.INK,0);}
    public static BlockPos town(Player p){return p.getAttached(Data.TOWN);}
    static boolean visited(Player p){return p.getAttachedOrElse(Data.ATLAS,false);}
    public static BlockPos table(BlockPos h){return h.offset(ATLAS_X-1,3,ATLAS_Z);}
    public static BlockPos hammer(BlockPos h,int key){return h.offset(KILN_X+4-4*key,1,KILN_Z-9);}
    static BlockPos arrival(BlockPos home,boolean furnace){
        return furnace?hammer(home,1).north(4):table(home).west(3);
    }
    static List<String> names(ServerPlayer p){
        var book=p.getAttachedOrElse(Data.NAMES,Map.of());
        return GlassRoad.ROUTES.stream().map(r->book.getOrDefault(r.name(),"")).toList();
    }
    public static void learn(ServerPlayer p,SectMember pupil,String school){
        if(!pupil.resident() || !p.isAlive() || p.isSpectator() || p.level()!=pupil.level() ||
            p.level().dimension()!=Level.OVERWORLD || p.distanceToSqr(pupil)>36)return;
        var road=GlassRoad.school(school);
        int bits=ink(p);
        if(road==null || (bits&road.bit)!=0)return;
        var book=new HashMap<>(p.getAttachedOrElse(Data.NAMES,Map.of()));
        String who=pupil.getName().getString();
        if(who.length()>64)who=who.substring(0,64);
        book.put(road.name(),who);
        p.setAttached(Data.NAMES,Map.copyOf(book));
        p.setAttached(Data.INK,bits|road.bit);
        OwlCompass.heard(p,road);
        if((GlassRoad.proof(Postbag.record(p))&road.bit)==0)SeedBook.news(p,road.bit);
        if((lamps(bits)&road.bit)==0)say(p,who+"   ·   "+road.title+
            " remembered. "+(stage(bits)==4?"Light its lamp under the owl.":"Show this story to Nell Brass in Oathhold.")+" /adventurer glass");
    }
    static int reply(ServerPlayer p,GlassFolk seat,int n){
        int before=ink(p),after=lastLetter(before,seat,n);
        if(before==after || p.isSpectator())return before;
        p.setAttached(Data.INK,after);
        if((after&END)!=0){
            p.giveExperiencePoints(400);
            ring(p,p.blockPosition(),1.6F);
            say(p,"The Seventh Pane   ·   400 XP. "+((after&HEARTH)!=0?
                "Your return light burns at the forge.":"Nell's travel lamp brings you home to the atlas in two seconds."));
        }else say(p,"A song without the high notes   ·   Take Hester's letter to Nell under the dragon.");
        return after;
    }
    private static void ring(ServerPlayer p,BlockPos at,float pitch){
        p.level().playSound(null,at,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.948F,pitch);
        p.level().sendParticles(ParticleTypes.END_ROD,at.getX()+.5,at.getY()+1.11,at.getZ()+.5,17,.254,.172,.284,.062);
    }
    static boolean valid(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && p.level().dimension()==Level.OVERWORLD
            && !OathholdJustice.isImprisoned(p) && !OathholdJustice.isPersecuted(p) && !OathholdLaw.isWanted(p);
    }
    static boolean intact(ServerLevel l,BlockPos home,boolean furnace){
        BlockPos mark=furnace?home.offset(KILN_X+3,CHIMNEY,KILN_Z+2):home.offset(ATLAS_X,DOME,ATLAS_Z);
        BlockPos sign=furnace?hammer(home,1):table(home);
        return l.hasChunkAt(mark) && l.hasChunkAt(sign) && l.getBlockState(mark).is(SEA_LANTERN) && l.getBlockState(sign).is(LODESTONE);
    }

    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!at.closerToCenterThan(p.position(),5.5) || p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var city=OathholdLaw.chart(p.level(),at).orElse(null);
        if(city==null)return InteractionResult.PASS;
        var h=new BlockPos(city.originX(),city.baseY(),city.originZ());
        var st=p.level().getBlockState(at);
        var l=p.level();
        int before=ink(p);
        var held=p.getMainHandItem();
        int index=-1;
        for(int k=0;k<3;k++){
            var key=hammer(h,k);
            if(at.equals(key) && st.is(k==1?LODESTONE:CHISELED_TUFF_BRICKS)
                || at.equals(key.south().above()) && st.is(ANVIL)){index=k;break;}
        }
        if(index>=0 && intact(l,h,true)){
            if(!valid(p))return InteractionResult.FAIL;
            if(!held.isEmpty()){
                if(!held.isDamageableItem() || index!=1)return InteractionResult.PASS;
                return mend(p,at,before);
            }
            if(stage(before)==4){
                say(p,count(before)<2?"The glass is set. The owl waits east of the canal. Light two lamps to mend equipment.":
                    "Hold something damaged to the middle hammer. One repair a day.");
                return InteractionResult.SUCCESS;
            }
            if(!visited(p))p.setAttached(Data.TOWN,h);
            int next=strike(before,index),step=stage(next);
            p.setAttached(Data.INK,next);
            boolean right=due(stage(before))==index;
            l.playSound(null,at,SoundEvents.ANVIL_USE,SoundSource.PLAYERS,.415F,right?.71F+step*.19F:.53F);
            if(right)ring(p,at,.665F+step*.211F);
            if(step==4){
                p.giveExperiencePoints(50);
                say(p,"The seventh pane   ·   50 XP. Take the glass to the owl's map at "+table(h).toShortString()+".");
            }else say(p,(right?"The glass rings":"The pane folds. Try again")+"   ·   "+step+"/4. Touch the "+KEYS[due(step)]+" hammer.");
            return InteractionResult.SUCCESS;
        }
        var map=table(h);
        boolean desk=at.equals(map) || abs(at.getZ()-map.getZ())==1 && at.getX()==map.getX() && at.getY()==map.getY() && st.is(CARTOGRAPHY_TABLE) ||
            at.getX()==map.getX()+1 && abs(at.getZ()-map.getZ())<=1 &&
                (at.getY()==map.getY()+1 && st.is(LAPIS_BLOCK) || at.getY()==map.getY()+2 && st.is(CUT_COPPER.waxed().unaffected()));
        if(!desk || !intact(l,h,false))return InteractionResult.PASS;
        if(!valid(p))return InteractionResult.FAIL;
        if(stage(before)<4){
            say(p,"The star is missing its glass. Ask Nell at the left hammer, under the dragon at "+hammer(h,0).toShortString()+".");
            return InteractionResult.SUCCESS;
        }
        p.setAttached(Data.TOWN,h);
        p.setAttached(Data.ATLAS,true);
        int after=hang(before,Postbag.record(p)),bits=lamps(before)^lamps(after);
        if(bits!=0){
            p.setAttached(Data.INK,after);
            int xp=50*Integer.bitCount(bits);
            p.giveExperiencePoints(xp);
            ring(p,map,1.057F+.093F*count(after));
            say(p,"The owl remembers   ·   "+count(after)+"/8 lamps   ·   "+xp+" XP. "+hint(after));
        }
        OwlCompass.open(p,bits);
        return InteractionResult.SUCCESS;
    }
    public static boolean mended(ServerPlayer p){
        return p.getAttachedOrElse(Data.MEND,Long.MIN_VALUE)==TournamentPrizes.day(p);
    }
    private static InteractionResult mend(ServerPlayer p,BlockPos pos,int ink){
        var held=p.getMainHandItem();
        int fix=min(held.getDamageValue(),GlassRoad.repair(count(ink),held.getMaxDamage()));
        if(count(ink)<2)say(p,"Bring two roads back to the owl before the smith opens.");
        else if(fix<=0)say(p,"No damage on this one. Bring another.");
        else if(mended(p))say(p,"The furnace needs to cool. Come back at dawn.");
        else{
            held.setDamageValue(held.getDamageValue()-fix);
            p.setAttached(Data.MEND,TournamentPrizes.day(p));
            p.level().playSound(null,pos,SoundEvents.ANVIL_USE,SoundSource.PLAYERS,.643F,1.279F);
            say(p,"The furnace   ·   "+fix+" durability restored. Come again at dawn.");
        }
        return InteractionResult.SUCCESS;
    }
    static String hint(int ink){
        if((ink&END)!=0)return (ink&HEARTH)!=0?"There's a lamp for you at the furnace.":"Nell travels with the new light.";
        if((ink&HESTER)!=0)return "Find Nell at the left hammer. Give her the letter.";
        return switch(count(ink)){
            case 8->"Ask Hester Grey under the owl about the song.";
            case 6,7->"Return once a day with /adventurer glass home.";
            case 2,3,4,5->"Hold damaged equipment to the middle hammer once a day. Six lights bring you home.";
            default->"Light two roads to mend your equipment.";
        };
    }
    static int guide(ServerPlayer p){
        var city=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        var h=city==null?town(p):new BlockPos(city.originX(),city.baseY(),city.originZ());
        int bits=ink(p);
        if(stage(bits)<4){
            say(p,"The Seventh Pane   ·   Face the dragon in Oathhold. Empty hand on the "+KEYS[due(stage(bits))]+
                " diamond. "+(h==null?"West of the canal.":hammer(h,due(stage(bits))).toShortString()));
        }else{
            int unlit=lamps(hang(bits,Postbag.record(p)))^lamps(bits);
            say(p,"The owl   ·   "+count(bits)+"/8 lamps. "+hint(bits));
            if(h!=null)say(p,"Map   ·   "+table(h).toShortString()+"   ·   Forge   ·   "+hammer(h,1).toShortString());
            if(unlit!=0)say(p,Integer.bitCount(unlit)+" ready. Touch the map at the owl's feet.");
            if(visited(p))say(p,"/adventurer glass atlas   ·   Read letters and follow a school. /adventurer glass clear   ·   Fold the map.");
            if(count(bits)>=6)say(p,"/adventurer glass home   ·   "+(GlassHome.used(p)?"Again at dawn.":"Ready."));
        }
        return 1;
    }
}
