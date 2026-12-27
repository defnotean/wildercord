package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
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
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;

/** The Whale That Carried a Street. The drawing, the marks on the
 * windows and the player's ending all travel with that player. */
public final class Sounding {
    private Sounding(){}
    public static final int STORY=1,SKY=2,READER=4,DRAWING=8,GARDEN=16,FLIGHT=32,STAGE=64,SEA=128,
        CALLED=256,GIFT=512,DIVING=1024;
    private static final int COUNT=7<<12;
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("whale_street"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> RING=stamp("lily_bell");
        static final AttachmentType<Long> LENS=stamp("sorel_sky");
        static final AttachmentType<Long> KEY=stamp("tide_key");
        static final AttachmentType<Long> BREACH=stamp("whale_breach");
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("tide_position"),b->{});
        private static AttachmentType<Long> stamp(String name){
            return AttachmentRegistry.create(Wildercord.id(name),
                b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        }
        static void init(){}
    }
    public static int pages(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    static void write(ServerPlayer p,int bits){p.setAttached(Data.BOOK,bits);}
    private static void put(ServerPlayer p,int bits){write(p,pages(p)|bits);}
    public static long bell(Player p){return p.getAttachedOrElse(Data.RING,-9000L);}
    public static long sky(Player p){return p.getAttachedOrElse(Data.LENS,-9000L);}
    public static long key(Player p){return p.getAttachedOrElse(Data.KEY,-9000L);}
    public static long breach(Player p){return p.getAttachedOrElse(Data.BREACH,-9000L);}

    static void init(){
        Data.init();
        SeaConch.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers())tread(p);
        });
    }

    public static int progress(int bits){return Math.min(4,(bits&COUNT)>>>12);}
    static int tap(int bits,int night,int sign){
        if((bits&(STAGE|CALLED))!=STAGE || sign<0 || sign>=4)return bits;
        int after=TideKeys.accept(night,progress(bits),sign);
        return (bits&~COUNT)|(after<<12)|(after==4?CALLED:0);
    }
    static int choose(int bits,boolean sea){
        if((bits&(FLIGHT|STAGE))!=FLIGHT)return bits;
        return bits|STAGE|(sea?SEA:0);
    }
    static int finish(int bits){
        if((bits&(CALLED|GIFT))!=CALLED)return bits;
        return bits|GIFT|((bits&SEA)!=0?DIVING:0);
    }

    private static void tread(ServerPlayer p){
        var scene=Playbill.watching(p);
        if(scene==null)return;
        var city=scene.origin();
        var level=p.level();
        int x=p.getBlockX()-city.getX()-ORGAN.x;
        int z=p.getBlockZ()-city.getZ()-ORGAN.z;
        int key=TideKeys.keyAt(x,z);
        Long standing=p.getAttached(Data.LAST);
        if(key==TideKeys.REST || Math.abs(p.getY()-city.getY()-2)>.044 ||
                p.isPassenger() || p.isSpectator() || !p.isAlive() || !p.onGround() || level.dimension()!=Level.OVERWORLD){
            if(standing!=null)p.removeAttached(Data.LAST);
            return;
        }
        var position=p.blockPosition();
        long spot=position.asLong();
        if(standing!=null && standing==spot)return;
        var marker=city.offset(ORGAN.x,ORGAN.markerHeight(),ORGAN.z);
        if(!level.hasChunkAt(marker) || !level.getBlockState(marker).is(ORGAN.markerBlock()) ||
                OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return;
        p.setAttached(Data.LAST,spot);
        int sign=TideKeys.inlay(x,z);
        if(standing!=null && sign<0 && key==TideKeys.keyAt(BlockPos.getX(standing)-city.getX()-ORGAN.x,
                BlockPos.getZ(standing)-city.getZ()-ORGAN.z))return;
        long now=level.getGameTime();
        if(sign<0 && now-(key(p)>>6)<2)return;
        level.playSound(null,position,SoundEvents.NOTE_BLOCK_FLUTE.value(),SoundSource.BLOCKS,.71F,TideKeys.pitch(key));
        long note=(now<<6)+(key+12);
        for(var guest:level.players())if(guest.distanceToSqr(p)<48*48)guest.setAttached(Data.KEY,note);
        level.sendParticles(ParticleTypes.NOTE,position.getX()+.5,p.getY()+.21,position.getZ()+.5,
            0,(TideKeys.semitone(key)+12)/24.,0,0,1);
        if(sign<0)return;

        int before=pages(p);
        if((before&STAGE)==0){
            p.sendOverlayMessage(Component.literal(TideKeys.sign(sign)+"   ·   Speak to Perrin by the organ").withStyle(ChatFormatting.GOLD));
            return;
        }
        if((before&CALLED)!=0)return;
        int order=TideKeys.night(p.getUUID());
        int bits=tap(before,order,sign);
        int n=progress(bits);
        if(bits!=before)write(p,bits);
        if((bits&CALLED)!=0){
            play(p,city,(bits&SEA)!=0);
            say(p,"The pipes go quiet. Look up above the gold harp.");
            return;
        }
        var answer=(n==progress(before)+1?"":n==1?"Start again   ·   ":"Try again   ·   ")+
            TideKeys.sign(sign)+"   ·   "+n+" of 4   ·   "+TideKeys.sign(TideKeys.hatch(order,n))+" next";
        p.sendOverlayMessage(Component.literal(answer).withStyle(ChatFormatting.AQUA));
    }

    private static void play(ServerPlayer p,BlockPos city,boolean sea){
        var level=p.level();
        var at=city.offset(ORGAN.x,3,ORGAN.z);
        long opening=(level.getGameTime()<<1)+(sea?1:0);
        for(var v:level.players())if(at.closerToCenterThan(v.position(),100))v.setAttached(Data.BREACH,opening);
        level.playSound(null,at,SoundEvents.CONDUIT_ACTIVATE,SoundSource.BLOCKS,2.06F,.579F);
        var seats=new net.minecraft.world.phys.AABB(at).inflate(21,8,21);
        var high=net.minecraft.world.phys.Vec3.atCenterOf(at.above(31));
        for(var m:level.getEntitiesOfClass(OathholdCitizen.class,seats))if(m.freeForWork())m.watchBout(high,3);
    }

    private static String shelf(int n){return TideKeys.south(n)?"Sun in the south":"Star in the north";}
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
                !pos.closerToCenterThan(p.position(),5.4) || p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var level=p.level();
        var address=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(address==null)return InteractionResult.PASS;
        var city=new BlockPos(address.originX(),address.baseY(),address.originZ());
        int x=pos.getX()-city.getX(),z=pos.getZ()-city.getZ(),y=pos.getY()-city.getY();
        FairDay f;
        if(x==ORRERY.x && z==ORRERY.z && y==12)f=ORRERY;
        else if(x==STACKS.x && Math.abs(z-STACKS.z)==9 && (y==29 || y==30))f=STACKS;
        else if(x==LILY.x && z==LILY.z-7 && y==18)f=LILY;
        else if(x==ORGAN.x && z==ORGAN.z && y==4)f=ORGAN;
        else return InteractionResult.PASS;
        var marker=city.offset(f.x,f.markerHeight(),f.z+f.markerSouth());
        if(!level.hasChunkAt(marker) || !level.getBlockState(marker).is(f.markerBlock()) ||
                !level.getBlockState(pos).is(f==STACKS?CHISELED_BOOKSHELF:LODESTONE))return InteractionResult.PASS;
        if(OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return InteractionResult.FAIL;
        int bits=pages(p),night=TideKeys.night(p.getUUID());
        long now=level.getGameTime();
        if(f==ORRERY){
            if((bits&STORY)==0)say(p,"A name in red chalk. Sorel Noon. The calendar keeper works downstairs.");
            else if(now-sky(p)>=36){
                put(p,SKY);
                p.setAttached(Data.LENS,now);
                level.playSound(null,pos,SoundEvents.SPYGLASS_USE,SoundSource.BLOCKS,.96F,.661F);
                say(p,"Look up. In the black water above you, the stars outline a whale. The very last one looks like the "+shelf(night)+".");
                say(p,"Sorel   ·   Ask Tal at the Deep Shelf about the drawing. Keep the mark in mind.");
            }
        }else if(f==STACKS){
            if((bits&READER)==0)say(p,"There's a lock on this drawer. Tal keeps the keys downstairs.");
            else if((z>STACKS.z)!=TideKeys.south(night))
                say(p,"A child's drawing of the sun with a moustache. There is another cabinet across the terrace.");
            else{
                put(p,DRAWING);
                level.playSound(null,pos,SoundEvents.BOOK_PAGE_TURN,SoundSource.BLOCKS,.894F,.716F);
                say(p,"In white chalk, a whale between two roofs. A row of wet footprints across her back. Sorel has written a word under each pair.");
                say(p,"On the back   ·   All the children got across. She was still waiting. Who did we leave behind?");
                say(p,"A blue wing is folded into the page. Find Aster Rye at Star Lily Glasshouse.");
            }
        }else if(f==LILY){
            if((bits&GARDEN)==0)say(p,"Someone has tied a ribbon over the bell. Aster will know why.");
            else if(now-bell(p)>=58){
                put(p,FLIGHT);
                p.setAttached(Data.RING,now);
                level.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.95F,1.477F);
                say(p,"The last footprint is made of pollen. Four wings lift from the paper. Watch them find the marks on the north window.");
                say(p,"Aster   ·   "+TideKeys.order(night)+". Let Perrin see the back of the page.  /adventurer tide");
            }
        }else if((bits&CALLED)==0){
            trail(p);
        }else if(now-(breach(p)>>1)<510){
            say(p,"Listen. That's her drawing breath.");
        }else{
            play(p,city,(bits&SEA)!=0);
            say(p,"The pipes go quiet again. Look above the harp.");
        }
        return InteractionResult.SUCCESS;
    }
    private record Errand(FairDay site,int x,int y,int z,String tip){
        Errand(FairDay f,String tip){this(f,-4,2,6,tip);}
    }
    private static Errand job(int bits,int n){
        if((bits&STORY)==0)return new Errand(ORRERY,"Ask Sorel Noon about the flood under the blue and gold dial.");
        if((bits&SKY)==0)return new Errand(ORRERY,0,12,0,"Up the white steps. Touch the dark block under the telescope with an empty hand.");
        if((bits&READER)==0)return new Errand(STACKS,"Tell Tal about the "+shelf(n)+". Look for the three books with a whale above them.");
        if((bits&DRAWING)==0)return new Errand(STACKS,0,30,TideKeys.south(n)?9:-9,
            "Take the east, west, then east stairs. Touch the cabinet under the "+shelf(n)+" on the roof.");
        if((bits&GARDEN)==0)return new Errand(LILY,"Show the wing inside the book to Aster. Look for a pink flower above nine domes.");
        if((bits&FLIGHT)==0)return new Errand(LILY,0,18,-7,"Take either side stair. Ring the dark bell block at the north window with an empty hand.");
        if((bits&STAGE)==0)return new Errand(ORGAN,"Ask Perrin Finch at the harp. The butterflies showed you "+TideKeys.order(n)+".");
        if((bits&CALLED)==0){
            int i=TideKeys.hatch(n,progress(bits));
            return new Errand(ORGAN,TideKeys.mark(i),1,9,"Step on the little brass marks. "+TideKeys.order(n)+
                ". Next is "+TideKeys.sign(i)+". Cross through the white row behind them to avoid other marks.");
        }
        if((bits&GIFT)==0)return new Errand(ORGAN,"Tell Perrin about the last passenger. He's by the keyboard.");
        return new Errand(ORGAN,0,4,0,"Touch the dark stone under the little harp to call her back. Visit Perrin to change shells.");
    }
    static StreetNote noteFor(int n,int night){
        var e=job(n,night);
        return new StreetNote(e.site.x+e.x,e.y,e.site.z+e.z,e.tip);
    }
    static int trail(ServerPlayer p){
        var e=job(pages(p),TideKeys.night(p.getUUID()));
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        String here=city==null?"":"  ("+(e.site.x+e.x+city.originX())+", "+(e.y+city.baseY())+", "+(e.site.z+e.z+city.originZ())+")";
        say(p,"The Whale That Carried a Street   ·   "+e.site.name+"   ·   "+e.tip+here);
        return 1;
    }

    private static Choice ask(String line,int n){return new Choice(Component.literal(line),n);}
    private static final Choice MORE=ask("One more thing.",0);
    private static Page note(String line){return new Page(Component.literal(line),0,MORE);}

    static Page greet(DawnWitness w,int bits,String greeting){
        String offer="Can I help?";
        boolean done=(bits&GIFT)!=0,sea=(bits&SEA)!=0;
        if(w==DawnWitness.SOREL){
            offer=done?"Did the sky change?":(bits&SKY)!=0?"Whose name is missing?":"Tell me about the flood.";
            if((bits&SKY)!=0)greeting="My master told me to count the stars one at a time, starting at the tail. When I got to the eye it blinked.";
        }else if(w==DawnWitness.TAL){
            offer=done?"Where's the drawing?":(bits&DRAWING)!=0?"Did you see the wing?":
                (bits&SKY)!=0?"I saw Sorel's mark.":"Can I see the roof?";
            if((bits&DRAWING)!=0)greeting="I know the names on the front by heart. First time I ever thought to look on the back.";
        }else if(w==DawnWitness.ASTER){
            offer=done?"Where did she go?":(bits&FLIGHT)!=0?"Remind me of the order.":(bits&DRAWING)!=0?
                "What's this blue wing?":"What grows here?";
            if((bits&FLIGHT)!=0)greeting="See the nick in her wing? Exactly the same shape as the corner missing from your page.";
        }else if(w==DawnWitness.PERRIN){
            offer=done?"About my conch...":(bits&CALLED)!=0?"I saw the last passenger.":(bits&STAGE)!=0?"How do I play?":
                (bits&FLIGHT)!=0?"I have a page for you.":"May I try?";
            if((bits&CALLED)!=0)greeting=sea?
                "My watch stopped at the very moment they crossed the sea wall. I should like to leave it that way.":
                "Do you know how long a whale can hold her breath? Long enough to grow a whole garden in the sky.";
        }
        return new Page(Component.literal(done && w!=DawnWitness.PERRIN?w.later:greeting),0,ask(w.ask1,1),ask(w.ask2,2),ask(offer,3));
    }

    static Page answer(DawnWitness w,ServerPlayer p,int n){
        int bits=pages(p),night=TideKeys.night(p.getUUID());
        boolean done=(bits&GIFT)!=0,sea=(bits&SEA)!=0;
        if(w==DawnWitness.SOREL){
            if(done)return note(sea?
                "There's a little space by the north star now. I keep the telescope on it. Sometimes a blue speck goes by.":
                "There's a street in the sky. Some nights I see a light go out at one end and come back on at the other.");
            if((bits&SKY)!=0)return note("I wrote down every child on the landing. I was so sure there was one more. Ask Tal at the Deep Shelf. Tell him which mark you saw.");
            put(p,STORY);
            trail(p);
            return note("Something went up past the bedrooms that night. I still see her in the sky. Take the white steps and touch the dark stone under my telescope. Look up.");
        }
        if(w==DawnWitness.TAL){
            if(done)return note("I took it out of the case. There's a child in the library today copying it onto his sleeve. His mother keeps turning him round so he can reach.");
            if((bits&SKY)==0)return note("It's open all day. I keep two drawers locked up there. Sorel at the House of Days can tell you which key you'll need.");
            if((bits&DRAWING)!=0)return note("I thought it was a bit of blue ribbon. Take it to Aster under the great pink lily. She can tell a butterfly by the way it folds its wings.");
            put(p,READER);
            trail(p);
            return note("The "+shelf(night)+"? Here's the little key. First stairs on the east side, second on the west. At the top, touch the bookcase under that mark.");
        }
        if(w==DawnWitness.ASTER){
            if(done)return note(sea?
                "When the wind dropped she landed on the very tip of a flipper. And the two of them went over the water like that.":
                "She lays a single egg on the whale's back each night. In the morning there's a butterfly waiting by the kitchen window.");
            if((bits&DRAWING)==0)return note("Flowers by day. By night, something that looks like a star with legs. I think Tal at the Deep Shelf found one once.");
            if((bits&FLIGHT)!=0)return note(TideKeys.order(night)+". Ask Perrin to play with you. Take him the page. I think I know what the whale was waiting for.");
            put(p,GARDEN);
            trail(p);
            return note("The last little one never left the windowsill. She had to wait till her wings dried. Take my bell string. Go upstairs and ring the dark stone at the north window.");
        }
        if(w!=DawnWitness.PERRIN)return note(w.help);
        if(done){
            if(n==7 || n==8)return note(SeaConch.tune(p,n==7));
            return new Page(Component.literal("I can change the way she answers when you call. If you lost your shell I'll fit a new one. Bring a plain nautilus shell."),0,
                ask((bits&DIVING)!=0?"Trade for a sky ride.":"Trade for a dive.",7),ask("Replace a lost conch.",8),MORE);
        }
        if((bits&CALLED)!=0){
            write(p,finish(bits));
            SeaConch.award(p);
            p.giveExperiencePoints(380);
            say(p,"Last Light   ·   380 XP. Your conch calls her for two. Look to steer. Ask Perrin if you'd like the other shell.");
            return note(sea?"She could have gone home all those years ago. She waited for a butterfly. Here, take this one down to the water. She'll let you ride too.":
                "There they are. The whale and the last passenger. I left my shoes by the door for tomorrow. Take this out under an open sky. You can ride her too.");
        }
        if((bits&STAGE)!=0 || n==5 || n==6){
            if((bits&FLIGHT)==0)return note(w.help);
            write(p,choose(bits,n==5));
            trail(p);
            return note("Face the pipes. Sun, wing, moon and star go from left to right. Step on the brass marks in this order. "+TideKeys.order(night)+". Cross on the plain row.");
        }
        if((bits&FLIGHT)==0)return note("Walk up and down the keys as much as you like. If Aster gives you the order, we might be able to wake someone up.");
        return new Page(Component.literal("The little blue passenger's ready. Shall we show them the sea, or open the sky above the street? You'll get a conch to follow them. We can trade shells later."),0,
            ask("Take them to sea. Dive.",5),ask("Open the sky. Fly.",6),MORE);
    }
}
