package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.DawnWitness.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.world.level.block.Blocks.*;

/** One child's picture, carried between the houses on the sea wall.
 * The drawing, choice of story and currently wound line are separate.
 * Changing the line later leaves the ending intact. */
public final class FirstLaugh {
    public static final int UP=1,SEEN=2,SLATE=4,SILK=8,JOKE=16,READY=32,FLY=64,GIFT=128,WAVE=256;
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("first_laugh"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> PULL=AttachmentRegistry.create(Wildercord.id("cradle_turn"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> AIR=AttachmentRegistry.create(Wildercord.id("carp_in_flight"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    private FirstLaugh(){}

    static void init(){
        Data.init();
        CarpKite.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(server.getTickCount()%3!=0)return;
            for(var p:server.getPlayerList().getPlayers()){
                var air=flight(p);
                if(air!=0){
                    long age=p.level().getGameTime()-Math.abs(air)+1;
                    if(age<0 || age>317 || !p.isAlive() || p.isPassenger() ||
                        age>=10 && (p.onGround() || p.isInWater()))p.removeAttached(Data.AIR);
                }
                if((pages(p)&(UP|SEEN))==UP)look(p);
            }
        });
    }

    public static int pages(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    static void write(ServerPlayer p,int state){p.setAttached(Data.BOOK,state);}
    public static long tug(Player p){return p.getAttachedOrElse(Data.PULL,-3600L);}
    public static long flight(Player p){return p.getAttachedOrElse(Data.AIR,0L);}
    static void fly(ServerPlayer p,boolean river){
        p.setAttached(Data.AIR,(p.level().getGameTime()+1)*(river?-1:1));
    }

    public static boolean raised(int bits){return (bits&UP)!=0;}
    static boolean watching(Vec3 eye,Vec3 look,Vec3 painted){
        var aim=painted.subtract(eye);
        return aim.y>1 && aim.y<7 && aim.horizontalDistanceSqr()<=13.25 && aim.normalize().dot(look)>.71;
    }

    private static void look(ServerPlayer p){
        var bill=Playbill.watching(p);
        if(bill==null || p.level().dimension()!=Level.OVERWORLD || p.isSpectator() || !p.isAlive())return;
        var keel=bill.origin().offset(932,6,-273);
        if(!keel.closerToCenterThan(p.position(),7.7) || p.level().getGameTime()-tug(p)<34)return;
        var paint=Vec3.atCenterOf(keel);
        var eye=p.getEyePosition();
        if(!watching(eye,p.getLookAngle(),paint))return;
        var level=p.level();
        if(!level.getBlockState(keel.above(6)).is(SEA_LANTERN))return;
        var sight=level.clip(new net.minecraft.world.level.ClipContext(eye,paint,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        if(sight.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)return;
        write(p,pages(p)|SEEN);
        p.giveExperiencePoints(35);
        level.playSound(null,p.blockPosition(),SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.PLAYERS,.55F,1.346F);
        say(p,"A sailor with wings. There's a little thumb at the end of his moustache. Miri is holding up her slate.");
    }

    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
            !pos.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var level=p.level();
        if(!level.getBlockState(pos).is(LODESTONE))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null)return InteractionResult.PASS;
        int x=pos.getX()-city.originX(),y=pos.getY()-city.baseY(),z=pos.getZ()-city.originZ();
        boolean lift=x==928 && y==2 && z==-265 && level.getBlockState(pos.offset(4,10,-8)).is(SEA_LANTERN);
        boolean spool=x==938 && y==17 && z==246 && level.getBlockState(pos.offset(-9,5,-4)).is(SEA_LANTERN);
        if(!lift && !spool)return InteractionResult.PASS;
        if(OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return InteractionResult.FAIL;
        long now=level.getGameTime(),elapsed=now-tug(p);
        if(elapsed>=0 && elapsed<38)return InteractionResult.SUCCESS;
        int n=pages(p);
        if(lift){
            p.setAttached(Data.PULL,now);
            write(p,n^UP);
            level.playSound(null,pos,SoundEvents.CHAIN_PLACE,SoundSource.BLOCKS,.72F,.714F);
            if(!raised(n))say(p,"The hull swings up. Stand under the middle of the boat and look up at the keel.");
            else say(p,"The rope settles back on the drum. One turn lifts her again.");
        }else if((n&READY)==0 || (n&FLY)!=0)trail(p);
        else{
            p.setAttached(Data.PULL,now);
            write(p,n|FLY);
            p.giveExperiencePoints(55);
            level.playSound(null,pos,SoundEvents.FISHING_BOBBER_THROW,SoundSource.BLOCKS,.82F,1.52F);
            level.sendParticles(ParticleTypes.SMALL_GUST,pos.getX()+.5,pos.getY()+1.4,pos.getZ()+.5,5,.41,.257,.38,.06);
            say(p,"The line catches. From the balcony you can see Miri's drawing climb between the fish.");
            trail(p);
        }
        return InteractionResult.SUCCESS;
    }

    static StreetNote noteFor(int n){
        int x=928,y=2,z=-265;
        String line="Turn the wheel by the boat arch in the north rescue station. Use a free hand.";
        if((n&GIFT)!=0){
            x=928;y=17;z=244;
            line="Nim can wind the other kite for you. For a lost line bring paper and string.";
        }else if((n&FLY)!=0){
            x=850;z=190;
            line="Tob Dyer is on the gangway of Fire Salt, west of the loft. Watch for two crossed oars.";
        }else if((n&READY)!=0){
            x=938;y=17;z=246;
            line="Use your empty hand on the blue spool by the top stair, then look out from the balcony.";
        }else if((n&SILK)!=0){
            x=928;y=17;z=244;
            line="Go up both staircases at the back. Nim is on the balcony of the loft.";
        }else if((n&SLATE)!=0){
            x=933;y=1;z=242;
            line="Show Yun your sketch. She's downstairs in the south loft. You can take the two-bell ferry.";
        }else if((n&SEEN)!=0){
            x=931;y=1;z=-272;
            line="Talk to Miri in the yellow cape under the lifeboat.";
        }else if(raised(n)){
            x=932;y=1;z=-273;
            line="Walk under the red boat and look up at the drawing on her keel.";
        }
        return new StreetNote(x,y,z,line);
    }
    static int trail(ServerPlayer p){
        var note=noteFor(pages(p));
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        String where=city==null?"":"  ("+(note.x()+city.originX())+", "+(note.y()+city.baseY())+", "+(note.z()+city.originZ())+")";
        say(p,"The First Laugh   ·   "+note.line()+where);
        return 1;
    }

    private static Choice pick(String label,int n){return new Choice(Component.literal(label),n);}
    private static final Choice AGAIN=pick("I have another question.",0);
    private static Page note(String line){return new Page(Component.literal(line),0,AGAIN);}
    private static Page two(String line,String left,String right){
        return new Page(Component.literal(line),0,pick(left,4),pick(right,5),AGAIN);
    }

    static String greeting(DawnWitness w,int bits,String normal){
        if((bits&GIFT)!=0){
            if(w==TOB){
                if((bits&JOKE)!=0)return "I tried it again this morning. I'd forgotten you have to draw the thing backwards on your hand. Had us all in fits.";
                return "I went right up to the bow today. Had to sit down for a bit. Wait till I tell Miri what I saw from up there.";
            }
            return w.later;
        }
        if(w==MIRI && (bits&SLATE)!=0)return "Will you tell him I got both the thumbs right this time?";
        if(w==YUN && (bits&SILK)!=0)return (bits&JOKE)!=0?"He'll see the little finger first. Wait till it turns.":"It took all afternoon to get the shoulders right.";
        if(w==NIM && (bits&FLY)!=0)return "He saw it. Saw the whole thing from the gangway. I think he wants to see you.";
        return normal;
    }
    static Choice offer(DawnWitness w,int bits){
        String text=switch(w){
            case MIRI->(bits&SEEN)!=0?"I saw the face below.":"Is that your drawing?";
            case REN->"May I try the wheel?";
            case TOB->(bits&GIFT)!=0?"About your brother...":(bits&FLY)!=0?"That kite is from Miri.":"Waiting for someone?";
            case YUN->(bits&SLATE)!=0?"Miri sent me.":"What's missing from your kite?";
            case NIM->(bits&GIFT)!=0?"Can we work on my kite?":(bits&SILK)!=0?"I have the silk.":"What's the blue spool for?";
            default->"Could you help me?";
        };
        return pick(text,3);
    }
    static Page answer(DawnWitness w,ServerPlayer p,int route){
        int n=pages(p);
        if(w==NIM && (n&GIFT)!=0){
            if(route==4 || route==5)return note(CarpKite.stitch(p,route==4));
            String want=(n&WAVE)!=0?"Swap for a Sun Carp.":"Swap for a River Carp.";
            return two("I can cut your sail the other way, or make you another if you lost it. Give me one plain sheet of paper and one string for a new one.",want,"Replace a lost kite.");
        }
        if(w==REN)return note(raised(n)?"Stand under the keel and look straight up. The face right in the middle is the one the girl talks about.":w.help);
        if(w==MIRI && (n&SEEN)!=0){
            if((n&SLATE)!=0)return note("Yun paints for us. Yellow lamps, blue tiles. Across the water to the south. Ask her to put my drawing on some silk.");
            write(p,n|SLATE);
            return note("That's Tob. It's his first day back on the pier. Can you take a rubbing to Yun for me? She's down in the south kite house. Here. Keep it flat.");
        }
        if(w==YUN && (n&SLATE)!=0){
            if((n&SILK)!=0)return note("Carry it up to Nim. The stairs start at the back by the barrels. Two flights. Look for a boy with a line in each hand.");
            if(route==4 || route==5){
                boolean blue=route==5;
                write(p,n|SILK|(blue?JOKE|WAVE:0));
                p.level().playSound(null,p.blockPosition(),SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.PLAYERS,.55F,.84F);
                return note((blue?"He'll have to see the back of the hand to get the joke. We'll do it in river blue. ":"Two gold wings. Let him see how the girl remembers him. ")+
                    "Here you are. Take it up both flights of stairs to Nim.");
            }
            return two("I wish I could keep a face as well as Miri can. Which part shall I paint? Orange for a climb, blue for a long crossing. Nim can change your line later.",
                "His wings. Sun Carp.","His hand trick. River Carp.");
        }
        if(w==NIM && (n&SILK)!=0){
            if((n&FLY)!=0)return note("The ship with crossed oars. Take the quay west. He's in the blue coat, just past the guard on the gangway.");
            write(p,n|READY);
            return note("He always wanted to fly one from the deck. Try the blue spool beside the top stair with an empty hand. Then look out between the fish. I'm going to watch him.");
        }
        if(w==TOB){
            if((n&GIFT)!=0)return note("He'll mend your kite if it tears. Ask Nim on the roof. A scrap of paper and a length of string should do it.");
            if((n&FLY)!=0){
                write(p,n|GIFT);
                p.giveExperiencePoints(185);
                CarpKite.award(p);
                p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.686F,1.274F);
                return note((n&JOKE)!=0?
                    "She drew my thumb. Look, you can still see the ink. I laughed so hard I had to hang on to the rail. Take my River Carp. Face the other shore and pull the line.":
                    "She told me she'd give me wings. I never saw her draw them. And there they are. Take my Sun Carp. Pull the line out in the open and you can look down on us.");
            }
        }
        return note(w.help);
    }
}
