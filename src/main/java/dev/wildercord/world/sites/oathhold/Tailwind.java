package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static dev.wildercord.world.sites.oathhold.KingfisherGate.*;

/** A maker's mark in each quarter of the sail. Keep the four bench
 * addresses while fitting new parts. The old boat still flies until
 * the player takes the replacement sail upstairs to the loft. */
public record Tailwind(int parts,int fitted){
    private static final long REFIT=1L<<57;
    public static final Tailwind EMPTY=new Tailwind(0,0);
    public static final BlockPos TABLE=new BlockPos(X,10,Z-2);
    static final Codec<Tailwind> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.INT.fieldOf("pieces").forGetter(Tailwind::parts),
        Codec.INT.fieldOf("loft").forGetter(Tailwind::fitted)
    ).apply(i,Tailwind::new));
    private static final class Data {
        static final AttachmentType<Tailwind> BOAT=AttachmentRegistry.create(Wildercord.id("twelfth_boat"),
            b->b.persistent(CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();}
    public static Tailwind read(ServerPlayer p){return p.getAttachedOrElse(Data.BOAT,EMPTY);}
    private static GuildSquare maker(int marks,int q){
        var a=GuildSquare.get(marks>>>(q*8)&255);
        return a!=null && a.quarter()==q?a:null;
    }
    private static int clean(int marks){
        for(int q=0;q<4;q++)if(maker(marks,q)==null)marks&=~(255<<(q*8));
        return marks;
    }
    private static int made(int marks){
        int bits=0;
        for(int q=0;q<4;q++)if(maker(marks,q)!=null)bits|=1<<q;
        return bits;
    }
    public Tailwind{
        parts=clean(parts);
        if(made(fitted)!=15)fitted=0;
    }
    public boolean built(){return fitted!=0;}
    public int count(){return Integer.bitCount(made(parts));}
    public GuildSquare source(int quarter){return maker(parts,quarter);}
    public Tailwind add(GuildSquare square){
        int i=square.quarter()*8;
        return new Tailwind(parts&~(255<<i)|square.number()<<i,fitted);
    }
    Tailwind rig(int voices){
        return parts==fitted || made(parts)!=15 || Integer.bitCount(voices&4095)<3?this:new Tailwind(parts,parts);
    }
    /** Four dyes are personal. The letter the player wrote decides
     * the finish in the shop. The high bit flies both school flags. */
    int livery(GuildLetters letters,int witnesses){
        return finish(fitted,letters,witnesses);
    }
    int pattern(GuildLetters letters,int witnesses){
        return finish(parts,letters,witnesses);
    }
    int fittings(){return made(parts);}
    private static int finish(int pieces,GuildLetters letters,int witnesses){
        int marks=(witnesses&4095)==4095?1<<16:0;
        for(int q=0;q<4;q++){
            var a=maker(pieces,q);
            if(a!=null)marks|=((a.trade().ordinal()&7)|(letters.second(a)?8:0))<<(q*4);
        }
        return marks;
    }
    static void award(ServerPlayer p,GuildSquare place){
        var old=read(p);
        var next=old.add(place);
        if(next.equals(old)){
            tell(p,"You already have the "+piece(place)+". Try a different workshop to change its finish.");
            return;
        }
        p.setAttached(Data.BOAT,next);
        boolean first=old.source(place.quarter())==null;
        if(first)p.giveExperiencePoints(45);
        tell(p,place.name()+"   ·   "+piece(place)+"   ·   "+next.count()+" of 4"+(first?"   ·   45 XP":""));
        tell(p,next.count()==4?"Take your work up the stairs at Kingfisher Gate. Use the compass stone in the sail table.":
            "Follow the bird on the chart for the next lesson.   /adventurer register map boat");
    }
    static boolean assemble(ServerPlayer p){
        var before=read(p);
        int voices=FisherVoice.heard(p);
        var after=before.rig(voices);
        if(before!=after){
            p.setAttached(Data.BOAT,after);
            if(!before.built()){
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.FEATHER));
                p.giveExperiencePoints(225);
                tell(p,"The Twelfth Boat   ·   225 XP   ·   A feather for your first crossing");
                tell(p,"“I left the second seat for you. Just in case you ever find somebody else in the fog.”");
            }else tell(p,"Fresh fittings. Your old sail goes to the school ship.");
        }else if(!after.built()){
            tell(p,"The Twelfth Boat   ·   "+Math.min(3,Integer.bitCount(voices))+" of 3 stories   ·   "+before.count()+" of 4 parts");
            tell(p,"Speak to the crew here, then learn a craft in each district.   /adventurer register map boat");
            return false;
        }
        tell(p,"Use a plain feather while falling. Look to steer, dip for speed, look up to brake. A friend can board empty-handed.");
        int trades=WalkersBook.read(p).trades();
        int more=4-trades%4;
        tell(p,((voices&4095)==4095?"Both school flags are flying. ":"Hear all twelve voices to fly the school colours. ")+
            (trades>=16?"The whole city helped. 30 seconds of flight.":
            "Help "+more+" more street "+(more==1?"trade":"trades")+" for three extra seconds."));
        return true;
    }
    private static void tell(ServerPlayer p,String s){
        p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.GOLD));
    }
    static String piece(GuildSquare a){
        return switch(a.trade()){
            case DROP -> "hammered hinge"; case WYRM -> "kiln-black hinge";
            case WATCH -> "clockwork hinge"; case LANTERN -> "glass hinge";
            case HELM -> "armoured hinge"; case KEYS -> "tumbler hinge";
            case DIRIGIBLE -> "hollow hinge"; case ENGINE -> "piston hinge";
            case ORBIT -> "evening star"; case OWL -> "reading light";
            case TONIC -> "spirit lamp"; case LENS -> "burning glass";
            case QUILL -> "ink lantern"; case SUMS -> "counting candle";
            case BLOOM -> "fire seed"; case MOON -> "crescent lamp";
            case SILK -> "raw silk wing"; case CITRON -> "peel-dyed wing";
            case NOODLES -> "ribbon wing"; case TIGER -> "striped wing";
            case CARPET -> "knotted wing"; case FAN -> "folding wing";
            case SWEETS -> "sugar-glazed wing"; case HARP -> "singing wing";
            case KEEL -> "oak keel"; case MILL -> "paddle keel";
            case WAVE -> "pearl keel"; case WHALE -> "whalebone keel";
            case LOBSTER -> "shell keel"; case HELM_WHEEL -> "steering keel";
            case LIGHT -> "beacon keel"; case NET -> "rope keel";
        };
    }

    // A clockwise walk back to the gate. A signed shop takes
    // precedence over a letter in progress, then the printed example.
    private static final int[] WALK={1,0,2,3},EXAMPLES={30,43,106,126};
    private static GuildSquare shop(int q,GuildLetters b){
        GuildSquare pending=null;
        for(var a:GuildSquare.ALL)if(a.quarter()==q && b.origin(a)==a){
            if(b.sealed(a))return a;
            if(pending==null)pending=a;
        }
        return pending!=null?pending:GuildSquare.get(EXAMPLES[q]);
    }
    static long chart(ServerPlayer p){
        return read(p).ink(GuildLetters.read(p),FisherVoice.heard(p));
    }
    /** Twelve witnesses, four parts, the launch, four shop numbers,
     * four open letters, four seals and a pending refit fit on one chart page. */
    long ink(GuildLetters letters,int voices){
        long bits=(voices&4095)|made(parts)<<12|(built()?1<<16:0);
        for(int q=0;q<4;q++){
            var a=source(q);
            if(a==null)a=shop(q,letters);
            bits|=(long)a.number()<<(17+8*q);
            if(letters.answered(a))bits|=1L<<(49+q);
            if(letters.sealed(a))bits|=1L<<(53+q);
        }
        return built() && parts!=fitted?bits|REFIT:bits;
    }
    static int suggest(long ink){
        if((ink&REFIT)!=0)return 16;
        int missing=(~(int)ink)&4095;
        if(Integer.bitCount(missing)>9)return Integer.numberOfTrailingZeros(missing);
        for(int i=0;i<4;i++)if((ink&1L<<(12+WALK[i]))==0)return 12+i;
        if((ink&65536)==0 || missing==0)return 16;
        return Integer.numberOfTrailingZeros(missing);
    }
    static MarinerRoute.Stop stop(int i,long ink){
        if(i<12){
            var f=GateCrew.get(i+1);
            var p=f.post();
            return new MarinerRoute.Stop(new BlockPos(p.lx(),p.ly(),p.lz()),f.name()+" · "+f.title(),
                "Ask about the school ship "+FisherVoice.where(f.id())+". Three voices to launch, twelve for the school colours.",
                (ink&1L<<i)!=0);
        }
        if(i==16){
            if((ink&REFIT)!=0)return new MarinerRoute.Stop(TABLE,"The sail loft",
                "Your new fitting is ready. Touch the compass stone at the sail table with an empty hand to swap it in.",false);
            boolean done=(ink&65536)!=0;
            return new MarinerRoute.Stop(TABLE,"The sail loft",done?
                "Use a feather as you fall. Dip to dive, lift to brake. A friend boards empty-handed. Bring new parts here to refit.":
                "Take the quay stairs. Touch the centre stone empty-handed with four parts and three stories. Keep a feather for the flight.",done);
        }
        int q=WALK[i-12];
        var a=GuildSquare.get((int)(ink>>>(17+q*8))&255);
        if(a==null || a.quarter()!=q)a=GuildSquare.get(EXAMPLES[q]);
        boolean done=(ink&1L<<(12+q))!=0;
        boolean ready=done || (ink&1L<<(53+q))!=0;
        boolean sent=(ink&1L<<(49+q))!=0;
        var post=GuildHand.assigned(a,sent?0:1).post();
        return new MarinerRoute.Stop(ready?new BlockPos(a.x(),2,a.z()+17):new BlockPos(post.lx(),post.ly(),post.lz()),
            a.name()+" · "+piece(a),done?"Made here. Learn from another workshop in this quarter and return to the loft to change the finish.":
            ready?"Use the middle white tile empty-handed. "+WingLesson.lesson(q):
            sent?"Read the reply from the owner at the south counter. Touch the middle white tile with an empty hand.":
            "Answer the apprentice at the north counter, then take the reply from the owner opposite. Any workshop in this quarter can teach you.",done);
    }
}
