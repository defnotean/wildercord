package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.FolkTalk;
import static dev.wildercord.world.sites.oathhold.RainLog.*;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;

/** Min's drawing is a real chart. Follow it from the shell to the
 * garden. Wind and ray motion follow world time. Which drops have
 * been caught and what the keeper decides belong to each visitor. */
public final class FirstRain {
    private FirstRain(){}
    private static final class Data {
        static final AttachmentType<Integer> STORY=AttachmentRegistry.create(Wildercord.id("first_rain"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> SHOWER=AttachmentRegistry.create(Wildercord.id("rain_garden"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    public static int pages(Player p){return p.getAttachedOrElse(Data.STORY,0);}
    public static long shower(Player p){return p.getAttachedOrElse(Data.SHOWER,-9000L);}
    private static void write(ServerPlayer p,int state){p.setAttached(Data.STORY,state);}
    private static void mark(ServerPlayer p,int flag){write(p,pages(p)|flag);}
    static void init(){
        Data.init();
        PocketMonsoon.init();
    }

    static boolean control(net.minecraft.world.level.block.state.BlockState s){
        return s.is(Blocks.LODESTONE) || s.is(Blocks.CHISELED_TUFF_BRICKS) ||
            s.is(Blocks.DARK_PRISMARINE) || s.is(Blocks.PRISMARINE_BRICKS) ||
            s.is(RoyalMasonry.BRASS) || s.is(FairGround.RED) || s.is(RoyalMasonry.TEAL);
    }

    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
                !pos.closerToCenterThan(p.position(),5.4) || p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var level=p.level();
        var address=OathholdLaw.chart(level,pos).orElse(null);
        if(address==null)return InteractionResult.PASS;
        int x=pos.getX()-address.originX(),z=pos.getZ()-address.originZ(),y=pos.getY()-address.baseY();
        // The coloured wheel hub is on the block above its stone
        // mounting. The ship's axle projects forward one block. Aiming
        // at either the hub or the foot operates the same mechanism.
        if(y==10 && z==BELL.z-8 && (x==BELL.x || Math.abs(x-BELL.x)==4)
                && level.getBlockState(pos).is(x<BELL.x?RoyalMasonry.TEAL:x>BELL.x?FairGround.RED:RoyalMasonry.BRASS)){
            pos=pos.below();y--;
        }else if(y==21 && x==KOI.x+11 && z==KOI.z-3 && level.getBlockState(pos).is(RoyalMasonry.BRASS)){
            pos=pos.west().below();y--;x--;
        }
        var block=level.getBlockState(pos);
        FairDay f;
        if(y==14 && x==SHELL.x+9 && z==SHELL.z+2 && block.is(Blocks.LODESTONE))f=SHELL;
        else if(y==24 && z==REEF.z && (x-REEF.x)%3==0 && (x==REEF.x && block.is(Blocks.LODESTONE)
                || x<REEF.x && x>=REEF.x-6 && block.is(Blocks.DARK_PRISMARINE)
                || x>REEF.x && x<=REEF.x+6 && block.is(Blocks.PRISMARINE_BRICKS)))f=REEF;
        else if(y==9 && z==BELL.z-8 && (x==BELL.x && block.is(Blocks.LODESTONE)
                || Math.abs(x-BELL.x)==4 && block.is(Blocks.CHISELED_TUFF_BRICKS)))f=BELL;
        else if(y==20 && x==KOI.x+10 && z==KOI.z-3 && block.is(Blocks.LODESTONE))f=KOI;
        else if(y==DECK+1 && (x==MOOR_X-3 && z==MOOR_Z || x==TREE_X && z==TREE_Z) && block.is(Blocks.LODESTONE))f=null;
        else return InteractionResult.PASS;
        var origin=new BlockPos(address.originX(),address.baseY(),address.originZ());
        var sign=f==null?origin.offset(x==TREE_X?X+4:MOOR_X,x==TREE_X?DECK+1:DECK,x==TREE_X?Z-6:MOOR_Z):
            origin.offset(f.x,f.markerHeight(),f.z+f.markerSouth());
        var material=f==null?(x==TREE_X?Blocks.LECTERN:Blocks.SEA_LANTERN):f.markerBlock();
        if(!level.hasChunkAt(sign) || !level.getBlockState(sign).is(material))return InteractionResult.PASS;
        if(OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return InteractionResult.FAIL;
        int bits=pages(p);
        long now=level.getGameTime();
        if(f==SHELL){
            if((bits&MAP)==0)say(p,"Pinned to the floor is a child's drawing with a note from Min. ‘Back at the desk downstairs.’");
            else if((bits&NORTH)!=0)say(p,"A steady wind out of the northwest. There's something about the shape of that cloud.");
            else{
                int next=point(bits,now);
                if(next==bits)say(p,"Touch the dark stone when the red point sweeps through the gold arc to the southeast.");
                else{
                    write(p,next);
                    chime(p,pos,1.168F);
                    say(p,"A drop rolls off the needle. In it, a tiny gold fish.");
                    trail(p);
                }
            }
        }else if(f==REEF){
            if((bits&FEED)==0)say(p,"Little rings in the water. Osa, the keeper, can tell you more. Look under the arch.");
            else if((bits&GLASS)!=0)say(p,"One blue eye, wide awake. She remembers you.");
            else{
                int next=ring(bits,x-REEF.x,now);
                if(next!=bits){
                    write(p,next);
                    chime(p,pos,(next&GLASS)!=0?1.767F:x<REEF.x?.882F:1.322F);
                }
                if((next&GLASS)!=0){
                    say(p,"She slips a little bubble under the glass. You catch it between two fingers.");
                    trail(p);
                }else say(p,fishHint(next));
            }
        }else if(f==BELL){
            if((bits&DIVER)==0)say(p,"An old sandwich tin, a diving suit and three wheels. Talk to Bram at the south entrance.");
            else if((bits&CLOUD)!=0)say(p,"One small cloud. The other measure is making a very nice patch of wheat in the bell.");
            else{
                int next=pump(bits,(x-BELL.x)/4,p.isShiftKeyDown());
                if(next!=bits){
                    write(p,next);
                    level.playSound(null,pos,SoundEvents.BUCKET_FILL,SoundSource.BLOCKS,.77F,.682F+.142F*blue(next));
                }
                if((next&CLOUD)!=0){
                    chime(p,pos,1.78F);
                    say(p,"Four measures of water and a breath from the ray. A cloud escapes from the tin and clings to your sleeve.");
                    trail(p);
                }else say(p,pressure(next)+"    ·    "+(x==BELL.x?hint(next):"Four in blue. Turn the middle wheel for a hint."));
            }
        }else if(f==KOI || x==MOOR_X-3){
            if((bits&MASTER)==0 && f!=null)say(p,"The captain's boots are here. Rei herself is below, handing out flying lessons.");
            else if(f==null && (bits&ASKED)==0 && (bits&LANDED)!=0){
                say(p,"Somebody's waiting for you.");
                trail(p);
            }else Rainfish.ferry(p,origin,f==null);
        }else if((bits&HAT)==0)say(p,"Two shallow hollows in the boards. Ask Tam Vale about the tree. Look by the pond or at the farmhouse.");
        else if(now-shower(p)>=176 || now<shower(p)){
            p.setAttached(Data.SHOWER,now);
            if((bits&BLOOM)==0){
                mark(p,BLOOM);
                say(p,"The first drop sits on the brim of the hat. Tam turns it over the roots. For a moment every leaf on the tree is still.");
                trail(p);
            }else say(p,"It's raining on Talla's tree.");
            level.sendParticles(ParticleTypes.CHERRY_LEAVES,pos.getX()+.5,pos.getY()+7,pos.getZ()+2.5,96,3.2,1.92,2.8,.021);
            level.playSound(null,pos,SoundEvents.BUCKET_EMPTY,SoundSource.BLOCKS,.85F,.623F);
            chime(p,pos,1.471F);
        }
        return InteractionResult.SUCCESS;
    }
    private static void chime(ServerPlayer p,BlockPos pos,float pitch){
        p.level().playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1F,pitch);
    }
    private static String fishHint(int bits){
        if((bits&BOTH)==BOTH)return "Catch her over the middle stone as she crosses.";
        if((bits&WEST)!=0)return "West rung. Wait for gold over the pale eastern stone. Touch it with an empty hand.";
        if((bits&EAST)!=0)return "East rung. Wait for gold over the dark western stone. Touch it with an empty hand.";
        return "Up on the glass bridge, touch each side stone as the gold ray passes over that side. Then catch her in the middle.";
    }

    private record Stop(int x,int y,int z,String title,String line){
        Stop(FairDay fair,int u,int h,int v,String line){this(fair.x+u,h,fair.z+v,fair.name,line);}
        Stop(FairDay fair,String line){this(fair,-4,2,6,line);}
    }
    static void landed(ServerPlayer p,int score,boolean inbound){
        int bits=pages(p),next=docking(bits,score,inbound);
        write(p,next);
        if(!inbound && (bits&MASTER)!=0){
            int bonus=((bits&SILVER)==0 && (next&SILVER)!=0?80:0)+((bits&GOLD)==0 && (next&GOLD)!=0?120:0);
            if(bonus>0)p.giveExperiencePoints(bonus);
            say(p,"Rei   ·   "+score+" of 5 gusts."+(score==5?" I could see the dew standing still on her whiskers.":score>=3?
                " Good for a first crossing. You should see my hat collection on the other bank.":" Let the fish fly. Look towards the next arch as soon as you're through.")+
                (bonus>0?"   +"+bonus+" XP":""));
        }
        trail(p);
    }
    private static Stop next(int bits,boolean onIsland){
        if((bits&MAP)==0)return new Stop(SHELL,"Ask Min Hollis about her father's drawing.");
        if((bits&NORTH)==0)return new Stop(SHELL,9,14,2,"White stairs. At the brass star, touch the dark stone empty-handed as the red tip crosses the gold arc.");
        if((bits&FEED)==0)return new Stop(REEF,"Show Osa the gold fish in Min's compass.");
        if((bits&GLASS)==0)return new Stop(REEF,(bits&BOTH)==BOTH?0:(bits&WEST)==0?-3:3,24,0,fishHint(bits));
        if((bits&DIVER)==0)return new Stop(BELL,"Bring the bubble to Bram at the great diving bell.");
        if((bits&CLOUD)==0)return new Stop(BELL,0,9,-8,"In the back of the bell. Make four in blue. Tap a wheel to fill or empty, crouch to pour. Middle wheel for a hint. "+pressure(bits));
        if((bits&MASTER)==0)return new Stop(KOI,"Find Rei Sun under the red and white airship.");
        boolean sent=(bits&ASKED)!=0;
        if(onIsland && !sent && (bits&LANDED)!=0){
            if((bits&(HAT|BLOOM))==HAT)return new Stop(TREE_X,DECK+1,TREE_Z,"Talla's tree","Lay an empty hand on the stone at the foot of the tree.");
            return new Stop(KEEPER_X,DECK+1,KEEPER_Z,"The Rain Garden",(bits&BLOOM)==0?
                "Meet Tam. Look by the pond at breakfast, the crops at midday and the farmhouse at night.":
                "Ask Tam what he'd like to send home. Look for the white hat.");
        }
        if(onIsland)return new Stop(MOOR_X-3,DECK+1,MOOR_Z,"The landing","Touch the dark stone at the pier with an empty hand for a ride to the city.");
        if((bits&RETURN)!=0 && (bits&CAN)==0)return new Stop(KOI,"Find Rei at the foot of the gangway. She's holding something for you.");
        String goal=(bits&CAN)==0?"Ride to the island.":
            (bits&GOLD)==0?"Fly all five arches for a bonus. Rei can replace a lost watering can.":"Ride again whenever you like. Rei can replace a missing watering can.";
        return new Stop(KOI,10,20,-3,"Take both flights up to the ship. Touch the stone beside the wheel. "+goal);
    }
    static StreetNote noteFor(int n,boolean away){
        var e=next(n,away);
        return new StreetNote(e.x,e.y,e.z,e.line);
    }
    static int trail(ServerPlayer p){
        var city=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        boolean away=city!=null && Math.abs(p.getX()-city.originX()-X)<61 &&
            Math.abs(p.getZ()-city.originZ()-Z)<58 && p.getY()>=city.baseY()+DECK-11;
        var stop=next(pages(p),away);
        var at=city==null?"":"  ("+(city.originX()+stop.x)+", "+(city.baseY()+stop.y)+", "+(city.originZ()+stop.z)+")";
        say(p,"First Rain   ·   "+stop.title+"   ·   "+stop.line+at);
        return 1;
    }

    private static Choice ask(String s,int n){return new Choice(Component.literal(s),n);}
    private static final Choice MORE=ask("One more thing.",0);
    private static Page note(String s){return new Page(Component.literal(s),0,MORE);}
    private static Page scene(String s,String answer){return new Page(Component.literal(s),0,ask(answer,4),MORE);}
    static Page greet(DawnWitness w,int bits,String greeting){
        boolean after=(bits&CAN)!=0,trip=(bits&HOME)!=0;
        String help=switch(w){
            case MIN->after?"I found the kitchen.":(bits&MAP)==0?"Why the wet chart?":"Where does it lead?";
            case OSA->after?"What did you call her?":(bits&NORTH)==0?"Why the open roof?":"A little gold belly.";
            case BRAM->after?"Any more visitors?":(bits&GLASS)!=0?"I've caught some air.":"What are the wheels for?";
            case REI->after?"About the rainfish...":(bits&RETURN)!=0?"I have something of Tam's.":"Need a pilot?";
            case TAM->(bits&ASKED)!=0?"How are the children?":(bits&BLOOM)!=0?"Can I take you back?":"We've come with the rain.";
            default->"Where's the garden?";
        };
        if(after)greeting=switch(w){
            case MIN->trip?"I had an old man here asking if I could draw his house. Every time I finished he remembered another window.":
                "There are roots on it already. I shall put the little tree right here. On the kitchen.";
            case OSA->"Look up. She thinks there's a cloud in your pocket.";
            case BRAM->"There's a lady downstairs wants to know what I charge for a shower at a wedding.";
            case REI->trip?"First passenger I ever took up who laughed all the way down.":"You know he sings to those trees? I'm told I'll have to do it too.";
            case TAM->trip?"I shut my eyes all the way to town. Nobody noticed, I was laughing so hard.":
                "I keep getting letters. I'll tell you what they say if you'll come and sit with me a bit.";
            default->greeting;
        };
        return new Page(Component.literal(greeting),0,ask(w.ask1,1),ask(w.ask2,2),ask(help,3));
    }
    static Page answer(DawnWitness w,ServerPlayer p,int n){
        int bits=pages(p);
        boolean after=(bits&CAN)!=0,home=(bits&HOME)!=0;
        if(w==DawnWitness.MIN){
            if(after)return note("Look. You can put your finger on the table. That's where we had our last supper together, Dad and me. Little purple things, sweeter than anything.");
            if((bits&NORTH)!=0)return note("There's something swimming in that drop. Tuck the chart under your coat and take it to Osa Lake, where the rays live. She'll know.");
            if((bits&MAP)!=0)return note("White stairs, then right out under the shell. Empty hand on the dark stone as the red needle crosses the gold. Watch the little kitchen window.");
            if(n!=4)return scene("We've a friend who's missed his spring up on the hill. You won't see him from here. Tilt this way. See, next to the stove. That faint edge in the paper. It's a coastline.","Let me try your chart.");
            boolean wide=Keepsake.DIVIDER.earned(Postbag.record(p));
            mark(p,MAP|(wide?WIDE:0));
            trail(p);
            return note(wide?"The Glass Cartographer's dividers. Here, I can open up that narrow bearing for you. Follow the white stairs up to the star.":
                "I'll hold the corners. Go up the white stairs and stop the needle in the gold. The dark stone beside the star, with an empty hand. Try /adventurer rain if the ink runs.");
        }
        if(w==DawnWitness.OSA){
            if(after)return note("Penny. No use. I can stand there all day shouting it. She waits till my wife taps the glass and then she comes.");
            if((bits&NORTH)==0)return note("She came in on a wet morning. Somewhere over Min Hollis's house, I think. Try her at the shell.");
            if((bits&GLASS)!=0)return note("Get that bubble to Bram at Coppersmith's Deep before she changes her mind.");
            if((bits&FEED)!=0)return note(fishHint(bits));
            if(n!=4)return scene("That's her all right. My wife has this way of calling her with a ring. Tap the glass under the little wretch when she turns. Both sides, then the middle.","May I borrow it?");
            boolean shimmer=Keepsake.QUILL.earned(Postbag.record(p));
            mark(p,FEED|(shimmer?SHIMMER:0));
            trail(p);
            return note(shimmer?"The Scribe's quill! The thing she likes to chase most in this world. That'll keep her over the glass longer. Up the stairs, darling.":
                "Just make a fist. It's on quite tight. Upstairs now. The dark and pale stones by the centre. Wait for her to be on your side before you touch them.");
        }
        if(w==DawnWitness.BRAM){
            if(after)return note("That little red shrimp's in my lunch tin. I had to eat my pie out of a glove.");
            if((bits&GLASS)==0)return note("Hard to build a cloud without a pocket of air. Osa might know where to get one. Up at the Sea Overhead.");
            if((bits&CLOUD)!=0)return note("There goes my lunch. Take it over to Rei under the Flying Orchard, quick.");
            if((bits&DIVER)!=0)return note(pressure(bits)+". "+hint(bits)+" One wheel fills or empties. Crouch to pour into the other one.");
            if(n!=4)return scene("Put it here with my sandwich. Five measures in blue. Three in red. I want exactly four in blue, mind you. Five puts the whole island under water.","Show me how the valves work.");
            mark(p,DIVER);
            trail(p);
            return note("Turn a wheel to fill or empty it. Crouch and turn one to pour into the other. The brass one in the middle lets a cloud out when you get to four. It can help if you get stuck.");
        }
        if(w==DawnWitness.TAM){
            if((bits&ASKED)!=0)return note(home?
                after?"A little boy came running up with his arms straight out. The one who wrote to me. I suppose I shall have to be a goose for the rest of my days.":
                    "I'll sit up straight and hold on. Turn the wheel at the end of the pier. Let me say goodbye to the bees first.":
                after?"Half of them would like to come up. The other half want to know how you get a tree down. Shall we show them some time?":
                    "Roots first. Yes, like that. Take the wheel at the end of the pier. Tell Rei they're used to a song in the morning.");
            if((bits&MASTER)==0)return note("Good of you to drop in. I wonder what's become of the weather. I'd ask my friend Min. Down at the shell, under the tower.");
            // The player may also have climbed, sailed a whale or stepped
            // off the fish on final approach. They still brought the cloud.
            if((bits&HAT)==0){
                mark(p,LANDED|HAT);
                trail(p);
                return note("Hold this, will you? Talla used to catch the first drop in my hat. A fine joke, we thought. Will you do it with me? Just lay a hand on the stone under her tree.");
            }
            if((bits&BLOOM)==0)return note(w.help);
            if(n!=4 && n!=5)return new Page(Component.literal("Every year there's a letter. Would I like to go down for a day? Every year I think of the things I'd have to leave. Have you room for a passenger?"),0,
                ask("Ride down with me.",4),ask("Stay. Send them a cutting.",5),MORE);
            write(p,choose(bits,n==4));
            trail(p);
            return note(n==4?"All right. If I get frightened, just keep talking. I've written to some of those children all their lives. You'd think I'd have thought of something to say.":
                "Then we'll send a piece of the tree. I put a little branch in a jar in the kitchen last winter. Here, will you look at those roots.");
        }
        if(w==DawnWitness.REI){
            if(after){
                if(n==6)return note(PocketMonsoon.replace(p));
                return new Page(Component.literal("Hold the can out over your crops to water them. Call the fish out in the open. Dive to gain speed. Rise to spend it. If you've lost yours I can fit a new one to a bucket."),0,
                    ask("Use a plain empty bucket.",6),MORE);
            }
            if((bits&RETURN)!=0){
                if(n!=4)return scene(home?
                    "Did you see the boy doing the goose walk? They found each other straight away. Then old Tam got his hat caught in the rigging and they all had to help him out.":
                    "The children are coming with their own pots for pieces of Talla's tree. One boy, very small, turned up with a thimble. I've given him a teapot.","Is that for me?");
                mark(p,CAN);
                PocketMonsoon.award(p);
                p.giveExperiencePoints(400);
                return note("Tam sent it down. A little piece of our first rain. Water your fields with it, or hold it up out in the open. That fish is yours now. She knows the way.");
            }
            if((bits&CLOUD)==0)return note("If you've a mind to take her up, see Min at the Windward Shell. There's somebody waiting for us up there. We can't go empty-handed.");
            if((bits&MASTER)!=0)return note("Up the stairs, over the plank. Lay a hand on the stone beside the red wheel. Look towards the arches. She'll do the climbing.");
            if(n!=4)return scene("Something's moving in your cloud. Come closer. See the red right there on her head? She's looking for the way up to the figs. Will you fly with her?","Let me take the wheel.");
            mark(p,MASTER);
            trail(p);
            return note("Empty hand on the stone by the wheel on deck. Follow the five arches with your eyes. She'll make it across even if you miss. Mind you ask the man about his hat.");
        }
        return note(w.help);
    }
}
