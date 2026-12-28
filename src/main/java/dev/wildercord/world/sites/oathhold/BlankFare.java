package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;

/** Thirteen tickets, fourteen survivors. A companion's voice and
 * the brass base of their window lead to the same entry. Neither
 * way of finishing it ever names the pilot against her wishes. */
public final class BlankFare {
    private BlankFare(){}
    private static final int PAID=8191,REGISTER=8192,ASKED=16384,SET=32768,HULL=65536;
    private static final class Data{
        static final AttachmentType<Integer> LIST=AttachmentRegistry.create(Wildercord.id("glass_ferry"),
            b->b.persistent(Codec.intRange(0,131071)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static int read(Player p){return p==null?0:p.getAttachedOrElse(Data.LIST,0);}
    public static int count(int n){return Integer.bitCount(n&PAID);}
    public static int sign(int n){return (n&SET)==0?0:(n&HULL)==0?1:2;}
    public static boolean lit(int n,int number){
        return number==14?sign(n)>0:number>=1 && number<=13 && (n&1<<(number-1))!=0;
    }
    static int hear(int n,int who){return n|(who==8?REGISTER:who==24?ASKED:0);}
    static int visit(int n,int i){return i<1 || i>13?n:n|(1<<(i-1));}
    static int paint(int n,boolean boat){
        if((n&(REGISTER|ASKED))!=(REGISTER|ASKED))return n;
        return ((n|SET)&~HULL)|(boat?HULL:0);
    }
    public static BlockPos plaque(int number){
        var f=ShoreFolk.get(number);
        if(f==null)throw new IllegalArgumentException("No window "+number);
        return new BlockPos(953,1,f.centre());
    }
    private static boolean close(ServerPlayer p,OathholdCitizen actor,OathholdPopulation.PlannedSpawn job){
        if(!valid(p) || !actor.isAlive() || !actor.willing(p) || actor.level()!=p.level() ||
                actor.distanceToSqr(p)>36 || !p.hasLineOfSight(actor))return false;
        var home=actor.workplace();
        var h=WingForge.city(p);
        return h!=null && home.closerToCenterThan(actor.position(),job.tether()+1) &&
            home.equals(h.offset(job.lx(),job.ly(),job.lz()));
    }
    static void tale(ServerPlayer p,OathholdCitizen actor){
        var f=actor.rig();
        int n=read(p),v=hear(n,f.id());
        if(v!=n && close(p,actor,f.post()))p.setAttached(Data.LIST,v);
    }
    static void hear(ServerPlayer p,OathholdCitizen actor){
        var f=actor.glass();
        if(f!=null && close(p,actor,f.post()))note(p,f.id());
    }
    static String hint(int n){
        if((n&REGISTER)==0)return "Ask Clara by the middle knot on the blue side what she remembers of the fog.";
        if((n&ASKED)==0)return "Find Veda at the weights beyond the last amber knot. Ask her about the ferry.";
        if(sign(n)==0)return "Touch the last amber window's grey foot. Stand for an oar. Crouch for a boat. Veda's name stays off the roll.";
        return sign(n)==1?"Oar   ·   After both winches, retrace two knots to get a breath. Crouch and touch the foot to switch to the boat.":
            "Boat   ·   Both winches let you share a breath with nearby divers after four knots. Stand and touch the foot to switch to the oar.";
    }
    private static void note(ServerPlayer p,int i){
        int n=read(p),v=visit(n,i);
        if(n==v)return;
        p.setAttached(Data.LIST,v);
        if(count(v)==13){
            p.giveExperiencePoints(180);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.PRISMARINE_CRYSTALS,12));
            say(p,"The thirteen fares   ·   180 XP   ·   Twelve crystals and one small, stubborn space on the roll.");
        }
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!valid(p) || !p.getMainHandItem().isEmpty() || !pos.closerToCenterThan(p.position(),6))return InteractionResult.PASS;
        var city=WingForge.city(p);
        if(city==null)return InteractionResult.PASS;
        var q=pos.subtract(city);
        int a=Math.abs(q.getZ());
        if(q.getX()!=953 || q.getY()!=1 || a<155 || a>215 || a%10!=5)return InteractionResult.PASS;
        int i=(a-155)/10+(q.getZ()<0?1:8);
        if(!p.level().getBlockState(pos).is(TideGlass.TILE) ||
                !p.level().getBlockState(pos.offset(-1,-1,0)).is(RoyalMasonry.BRASS))return InteractionResult.FAIL;
        int n=read(p);
        if(i<14){
            note(p,i);
            say(p,CutterVoice.title(i)+"   ·   "+CutterVoice.line(i));
            say(p,"The ferry   ·   "+count(read(p))+" of 13 fares   ·   "+hint(read(p)));
        }else{
            int v=paint(n,p.isShiftKeyDown());
            if(v!=n){
                p.setAttached(Data.LIST,v);
                if(sign(n)==0){
                    p.giveExperiencePoints(140);
                    say(p,"Veda hears about the new window. ‘All those years and now I can take my son to see it.’   ·   140 XP");
                }
            }
            say(p,hint(v));
        }
        p.level().playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.56F,.76F+(i%7)*.079F);
        return InteractionResult.SUCCESS_SERVER;
    }
}
