package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;

import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;

/** The stations are physical. The number wound on each spindle is
 * private, so two different parties can work side by side. */
public final class KnotBook {
    private KnotBook(){}
    private static final int NORTH=4096,SOUTH=8192,STOWED=16384;
    private static final class Data {
        static final AttachmentType<Integer> TURNS=AttachmentRegistry.create(Wildercord.id("fog_knots"),
            b->b.persistent(Codec.intRange(0,32767)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        BlankFare.init();
        ReturnCord.init();
    }
    public static int read(Player p){return p==null?0:p.getAttachedOrElse(Data.TURNS,0);}
    public static BlockPos station(int s,int i){
        if((s!=1 && s!=-1) || i<0 || i>3)throw new IllegalArgumentException("Outside the ropewalk");
        return i==3?new BlockPos(949,1,s*FogLoom.HEAD):new BlockPos(950,1,s*(254+12*i));
    }
    private static int shift(int s,int i){return (s>0?6:0)+i*2;}
    public static int target(int s,int i){return 1+Math.floorMod((s>0?1:2)+(s>0?-1:1)*i,3);}
    public static int wound(int n,int s,int i){return n>>shift(s,i)&3;}
    public static boolean match(int n,int s,int i){return target(s,i)==wound(n,s,i);}
    public static boolean raised(int n,int s){return (n&(s<0?NORTH:SOUTH))!=0;}
    public static boolean both(int n){return (n&(NORTH|SOUTH))==(NORTH|SOUTH);}
    public static boolean lit(int n){return (n&(NORTH|SOUTH))!=0 && (n&STOWED)==0;}
    static int next(int n,int s){
        for(int i=0;i<3;i++)if(!match(n,s,i))return i;
        return 3;
    }
    static int turn(int n,int s,int i,boolean back){
        if((s!=1 && s!=-1) || i<0 || i>3 || raised(n,s))return n;
        if(i==3)return next(n,s)==3?n|(s<0?NORTH:SOUTH):n;
        int k=shift(s,i),turns=(wound(n,s,i)+(back?3:1))&3;
        return (n&~(3<<k))|(turns<<k);
    }
    static String name(int s){return s<0?"Blue ropewalk":"Amber ropewalk";}
    static String advice(int n,int s){
        int i=next(n,s);
        if(raised(n,s))return both(n)?
            "Both rays are up. Swim back along your line when your air runs low. Four knots on the way home will give you a breath.":
            "Your line can lead you back to air. Help the "+(s>0?"blue":"amber")+" crew on the far side of the harbour. They'll teach your ray to carry a breath.";
        if(i==3)return "All three knots agree. Put an empty hand to the green copper block at the foot of the great wheel.";
        int k=target(s,i);
        return "At the "+switch(i){case 0->"first";case 1->"middle";default->"last";}+
            " stall, turn the green block until "+(k==1?"one light shines":k+" lights shine")+
            " below the hanging knots. Empty hand. Crouch to turn back.";
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!pos.closerToCenterThan(p.position(),6) || !p.getMainHandItem().isEmpty())return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null)return InteractionResult.PASS;
        var at=pos.subtract(h);
        int s=at.getZ()<0?-1:1;
        for(int i=0;i<4;i++){
            if(!station(s,i).equals(at))continue;
            if(!valid(p) || !p.level().getBlockState(pos).is(FogLoom.DRUM)
                || !p.level().getBlockState(pos.offset(-1,-1,0)).is(Blocks.GOLD_BLOCK))return InteractionResult.FAIL;
            int n=read(p),v=turn(n,s,i,p.isShiftKeyDown());
            if(v!=n)p.setAttached(Data.TURNS,v);
            if(v!=n && raised(v,s)){
                int xp=both(v)?210:90;
                p.giveExperiencePoints(xp);
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.SEA_LANTERN,both(v)?6:3));
                p.level().playSound(null,pos,SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.55F,s<0?1.1F:.8F);
                say(p,s<0?"Someone on the wall calls for one more verse. Moira gives you the last line.":
                    "Gideon stands on the winch and sings. From the other side of the water, someone finally sings it back.");
                say(p,name(s)+"   ·   "+xp+" XP   ·   "+(both(v)?6:3)+" sea lanterns   ·   /adventurer fog");
                say(p,advice(v,s));
                if(both(v))say(p,"The fourteenth fare   ·   "+BlankFare.hint(BlankFare.read(p)));
                if(!lit(v))say(p,"Your line is packed. /adventurer fog show");
                if(both(v) && !SoundingBook.free(SoundingBook.log(p)))
                    say(p,"There's a real ray at the diving bells. Ask after Linn. /adventurer dive");
            }else if(i==3 || raised(v,s)){
                say(p,name(s)+"   ·   "+advice(v,s));
                if(!raised(v,s))mark(p,h,s,v);
            }else{
                int count=wound(v,s,i);
                p.level().playSound(null,pos,match(v,s,i)?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.BELL_BLOCK,
                    SoundSource.BLOCKS,.52F,.79F+.201F*count);
                say(p,name(s)+"   ·   "+count+" of "+target(s,i)+" turns"+
                    (match(v,s,i)?"   ·   Tied!":count>target(s,i)?"   ·   Crouch to unwind.":""));
                if(match(v,s,i))mark(p,h,s,v);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
    private static void mark(ServerPlayer p,BlockPos h,int s,int n){
        int i=next(n,s);
        say(p,name(s)+"   ·   "+(i==3?"Great wheel":"Spindle "+(i+1))+"   ·   "+station(s,i).offset(h).toShortString());
    }
    private static int show(ServerPlayer p,int action){
        int n=read(p);
        if(raised(n,-1) || raised(n,1)){
            if(action!=0){
                n=action<0?n|STOWED:n&~STOWED;
                p.setAttached(Data.TURNS,n);
            }
            say(p,lit(n)?"The Fog Line   ·   Dive in from air. Follow the lights back. /adventurer fog hide":
                "Line packed. /adventurer fog show to take it on your next dive.");
            if(both(n)){
                int ink=BlankFare.read(p);
                if(BlankFare.sign(ink)==0)say(p,advice(n,1));
                say(p,"Tide Glass   ·   "+BlankFare.count(ink)+"/13   ·   "+BlankFare.hint(ink));
                var city=WingForge.city(p);
                if(city!=null)say(p,"Empty hand on the grey foot of the last amber window   ·   "+BlankFare.plaque(14).offset(city).toShortString());
                return 1;
            }
        }
        var h=WingForge.city(p);
        say(p,"East wall   ·   Follow the cord over the street. Match the lights to the hanging knots, then turn the great wheel.");
        if(h!=null)for(int s:new int[]{-1,1})if(!raised(n,s))mark(p,h,s,n);
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("fog").executes(c->show(c.getSource().getPlayerOrException(),0))
            .then(literal("show").executes(c->show(c.getSource().getPlayerOrException(),1)))
            .then(literal("hide").executes(c->show(c.getSource().getPlayerOrException(),-1)));
    }
}
