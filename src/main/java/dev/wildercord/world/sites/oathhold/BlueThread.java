package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.FolkTalk;
import static dev.wildercord.world.sites.oathhold.SevenStreets.*;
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
import static net.minecraft.world.level.block.Blocks.PUMPKIN;
import static net.minecraft.world.level.block.Blocks.STRIPPED_JUNGLE_LOG;
import static net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK;
import static net.minecraft.world.level.block.Blocks.LODESTONE;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;

/** The blue from Vera's cart. These are personal choices and meals.
 * Store the guest list when the invitations go out. Replays and a
 * restart keep that list even if later conversations turn up new names. */
public final class BlueThread {
    private BlueThread(){}
    private static final class Data {
        static final AttachmentType<Integer> STORY=pages("blue_thread");
        static final AttachmentType<Integer> NAMES=pages("seven_streets");
        static final AttachmentType<Long> DANCE=AttachmentRegistry.create(Wildercord.id("wedding_dance"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<BlockPos> ALTAR=AttachmentRegistry.create(Wildercord.id("wedding_vows"),b->{});
        private static AttachmentType<Integer> pages(String key){
            return AttachmentRegistry.create(Wildercord.id(key),
                b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        }
        static void init(){}
    }
    public static int pages(Player p){return p.getAttachedOrElse(Data.STORY,0);}
    public static int seats(Player p){return p.getAttachedOrElse(Data.NAMES,0);}
    public static long start(Player p){return p.getAttachedOrElse(Data.DANCE,-9000L);}
    private static void write(ServerPlayer p,int state){p.setAttached(Data.STORY,state);}
    private static void mark(ServerPlayer p,int flag){write(p,pages(p)|flag);}
    static void init(){
        Data.init();
        FeastLantern.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var place=p.getAttached(Data.ALTAR);
                if(place!=null)vow(p,place);
            }
        });
    }

    private static void vow(ServerPlayer p,BlockPos altar){
        long t=p.level().getGameTime()-start(p);
        if(t>=LAST || !p.isAlive() || p.level().dimension()!=Level.OVERWORLD ||
                !altar.closerToCenterThan(p.position(),24)){
            p.removeAttached(Data.ALTAR);
            p.removeAttached(Data.DANCE);
            return;
        }
        if(t<0)return;
        int bits=pages(p);
        String words=vows((int)t,(bits&PRIVATE)!=0);
        if(words!=null)p.sendOverlayMessage(Component.literal(words).withStyle(ChatFormatting.GOLD));
        if(t==346 || t==422)
            p.level().playSound(null,altar,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.75F,t==346?.71F:1.328F);
        if(t==456 && (bits&MARRIED)==0){
            mark(p,MARRIED);
            say(p,"Ivo   ·   You left a parcel at the foot of the tree. Come down when you're ready.");
        }
    }

    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
                !pos.closerToCenterThan(p.position(),5.4) || p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var level=p.level();
        var address=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(address==null)return InteractionResult.PASS;
        int x=pos.getX()-address.originX(),z=pos.getZ()-address.originZ(),y=pos.getY()-address.baseY();
        var block=level.getBlockState(pos);
        FairDay f;
        if(y==13 && z==LOOM.z-2 && Math.abs(x-LOOM.x)<=3 && (x-LOOM.x)%3==0 && block.is(net.minecraft.world.level.block.Blocks.LOOM))f=LOOM;
        else if(y==3 && z==SPICE.z+3 && (x==SPICE.x-2 && block.is(PUMPKIN) || x==SPICE.x && block.is(STRIPPED_JUNGLE_LOG)
                || x==SPICE.x+2 && block.is(HONEYCOMB_BLOCK)))f=SPICE;
        else if(y==27 && x==CAKE.x && z==CAKE.z+2 && block.is(LODESTONE))f=CAKE;
        else if(y==13 && x==ORCHARD.x && z==ORCHARD.z+1 && block.is(LODESTONE))f=ORCHARD;
        else return InteractionResult.PASS;
        var sign=new BlockPos(address.originX()+f.x,address.baseY()+f.markerHeight(),address.originZ()+f.z+f.markerSouth());
        if(!level.hasChunkAt(sign) || !level.getBlockState(sign).is(f.markerBlock()))return InteractionResult.PASS;
        if(OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return InteractionResult.FAIL;
        int bits=pages(p);
        if(f==LOOM){
            if((bits&ASKED)==0)say(p,"Three shuttles. A woman in blue has hung a wedding invitation on the middle one. Ask Vera downstairs.");
            else if((bits&WOVEN)!=0)say(p,"Blue edged in "+edge(bits)+". Vera has cut seven little lengths.");
            else if((bits&BLUE)==0 && x!=LOOM.x)say(p,"Start with the colour her mother used to tie a parcel. Look at the ribbon on Vera's rule.");
            else{
                int next=weave(bits,(x-LOOM.x)/3);
                write(p,next);
                level.playSound(null,pos,SoundEvents.UI_LOOM_TAKE_RESULT,SoundSource.BLOCKS,.87F,1.086F);
                if((next&WOVEN)==0)say(p,"A yard of blue. Touch the west loom for a gold edge or the east for scarlet. They'll wear it at the wedding.");
                else{
                    say(p,"Under the roll, a ticket. ‘One girl. Two oranges. Owed to Bala Gold.’");
                    trail(p);
                }
            }
        }else if(f==SPICE){
            if((bits&SCALE)==0)say(p,"A name scratched in a pan. Little Miss Field. Ask Bala by the entrance.");
            else if((bits&BALANCED)!=0)say(p,"The needle stands upright. Seven marks for seven streets. "+filling(bits)+".");
            else{
                int next=pour(bits,1+(x-SPICE.x)/2);
                write(p,next);
                level.playSound(null,pos,SoundEvents.ITEM_FRAME_ADD_ITEM,SoundSource.BLOCKS,.782F,.639F+.119F*weight(next));
                if(weight(next)==0)say(p,"The pan tips out. Try for seven marks in four scoops or fewer. Peel 1, cinnamon 2, honey 4.");
                else if((next&BALANCED)!=0){
                    say(p,"The two pans meet. Bala slips a little note in with the "+filling(next)+". ‘For the girl I could never get to stand still.’");
                    trail(p);
                }else say(p,"Balance   ·   "+weight(next)+" of 7 marks. "+(4-scoops(next))+(scoops(next)==3?" scoop":" scoops")+" left. Peel 1, cinnamon 2, honey 4.");
            }
        }else if(f==CAKE){
            if((bits&BAKER)==0)say(p,"‘Please wait for June.’ There are hundreds of little tooth marks in the sign.");
            else{
                mark(p,SWANS);
                level.playSound(null,pos,SoundEvents.GENERIC_EAT.value(),SoundSource.PLAYERS,.8F,1.122F);
                say(p,"Inside the "+filling(bits)+" cake, two swans touch beaks. A tiny paper cart rolls out between them. Seven addresses in a child's hand.");
                trail(p);
            }
        }else if((bits&TREE)==0)trail(p);
        else if(p.getAttached(Data.ALTAR)!=null)say(p,"Stand by the south railing. The dance is about to turn your way.");
        else{
            p.setAttached(Data.ALTAR,pos.immutable());
            p.setAttached(Data.DANCE,level.getGameTime()+58);
            level.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.755F,1.124F);
            say(p,"Step back to the south edge of the red floor. Stay for the vows. Touch the stone another time for a second dance.");
        }
        return InteractionResult.SUCCESS;
    }

    private record Errand(FairDay f,int x,int y,int z,String line){
        Errand(FairDay f,String line){this(f,-4,2,6,line);}
    }
    private static Errand next(int bits){
        if((bits&ASKED)==0)return new Errand(LOOM,"Ask Vera about the wedding under the peacock.");
        if((bits&WOVEN)==0)return new Errand(LOOM,0,13,-2,
            "Use either outer staircase. Empty hand. "+((bits&BLUE)==0?"Touch the blue loom first.":"Choose the gold or red edge at one of the side looms."));
        if((bits&SCALE)==0)return new Errand(SPICE,"Show Bala the ticket under the Red Elephant.");
        if((bits&BALANCED)==0)return new Errand(SPICE,0,3,3,"Touch the three samples at the scale. Peel 1, cinnamon 2, honey 4. Make seven in at most four scoops. You have "+weight(bits)+".");
        if((bits&BAKER)==0)return new Errand(CAKE,"Take your parcel to June Peel under the two swans.");
        if((bits&SWANS)==0)return new Errand(CAKE,0,27,2,"East stairs, then west, then east. Touch the dark stone under the swans with a free hand.");
        if((bits&TREE)==0)return new Errand(ORCHARD,"Give the names to Ivo at the foot of the tree.");
        if((bits&MARRIED)!=0 && (bits&KEEPSAKE)==0)return new Errand(ORCHARD,"Find Ivo at the foot of the tree for your parcel.");
        return new Errand(ORCHARD,0,13,1,"Up either red stair. Touch the dark stone on the first landing, then step back and watch from the south edge. Ivo can replace a missing lantern.");
    }
    static StreetNote noteFor(int n){
        var e=next(n);
        return new StreetNote(e.f.x+e.x,e.y,e.f.z+e.z,e.line);
    }
    static int trail(ServerPlayer p){
        var job=next(pages(p));
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        var at=city==null?"":"  ("+(city.originX()+job.f.x+job.x)+", "+(city.baseY()+job.y)+", "+(city.originZ()+job.f.z+job.z)+")";
        say(p,"A Wedding for Seven Streets   ·   "+job.f.name+"   ·   "+job.line+at);
        return 1;
    }

    private static Choice ask(String line,int n){return new Choice(Component.literal(line),n);}
    private static final Choice MORE=ask("One more thing.",0);
    private static Page note(String line){return new Page(Component.literal(line),0,MORE);}
    static Page greet(DawnWitness w,int bits,String greeting){
        boolean after=(bits&MARRIED)!=0;
        var help=switch(w){
            case VERA->after?"How's married life?":(bits&ASKED)!=0?"Whose hand is this?":"About your invitation...";
            case BALA->after?"Did you weigh her?":(bits&WOVEN)!=0?"One girl. Two oranges?":"What are you weighing?";
            case JUNE->after?"Who got the last slice?":(bits&BALANCED)!=0?"I brought the parcel.":"What's baking?";
            case IVO->(bits&KEEPSAKE)!=0?"About the lantern...":after?"You said I had a parcel.":"I have seven addresses.";
            default->"May I look around?";
        };
        if(after)greeting=switch(w){
            case VERA->"Vera Field, married woman. Would you like a waistcoat? I can make you one in an afternoon.";
            case BALA->"He's a good lad. Turned up yesterday with a little bag of oranges. Wants to know what he owes me.";
            case JUNE->"Found a little piece of "+edge(bits)+" thread in the flour. Now I've got a whole shop full of people who want the same cake.";
            case IVO->"Lift your foot. You've been standing on a wish.";
            default->greeting;
        };
        return new Page(Component.literal(greeting),0,ask(w.ask1,1),ask(w.ask2,2),ask(help,3));
    }

    static Page answer(DawnWitness w,ServerPlayer p,int n){
        int bits=pages(p);
        boolean after=(bits&MARRIED)!=0;
        if(w==DawnWitness.VERA){
            if(after)return note((bits&PRIVATE)!=0?
                "We've pasted all seven letters inside the lid of his music case. There's one with a thumbprint. Whoever it was had been eating cake.":
                "The man with the oranges came to see us this morning. He wants to weigh us both. I've asked him to give us till the end of the cake.");
            if((bits&ASKED)!=0)return note("Mine when I was six. I wrote the street names inside the wrapper. Try the blue shuttle upstairs. Then pick the trim. I trust you with the scissors.");
            if(n!=4 && n!=5)return new Page(Component.literal(
                "My guest is you. I miss the seven streets we used to live in. Shall we ask them all to dance, or ask for letters and say our vows up in the tree, just us?"),0,
                ask("Invite the seven streets.",4),ask("Keep the vows private.",5),MORE);
            mark(p,ASKED|(n==5?PRIVATE:0));
            trail(p);
            return note((n==5?"I'll get Perrin to bring his reading glasses. ":"I'll lay some extra places. ")+
                "There's a roll of Mum's blue upstairs. Touch the middle loom with an empty hand, then pick a colour for the edge. Gold or scarlet.");
        }
        if(w==DawnWitness.BALA){
            if(after)return note("Tried to. She put both feet up on the edge of the pan. Gave me exactly the same look as the day I first met her.");
            if((bits&WOVEN)==0)return note("A bride's weight in oranges. Have you met Vera yet? She's the one with the blue ribbon. Look for the peacock.");
            if((bits&BALANCED)!=0)return note("Stop trying to find the oranges. She ate them. Take your parcel to June Peel. Her shop's the one with two enormous birds on top.");
            mark(p,SCALE);
            trail(p);
            return note("She was so small! Touch the samples under the scales. Peel weighs one, cinnamon two, honey four. I need seven in four scoops or fewer. How it tastes is up to you.");
        }
        if(w==DawnWitness.JUNE){
            if(after)return note("My husband. I woke up in the night and he was looking up at the ceiling with a plate balanced on his chest. He'd saved me the swans.");
            if((bits&BALANCED)==0)return note("A little cake for two. I'll need something from Bala to fill it. You can find him under the elephant.");
            if((bits&SWANS)!=0)return note("Vera wrote those. The addresses of every child who lent her a toy. Take them to Ivo at the Night Orchard.");
            mark(p,BAKER);
            trail(p);
            return note("Oh, "+filling(bits)+"! I could smell it coming in. Have a taste upstairs, right under the swans. Touch the dark stone. Mind the little paper thing inside.");
        }
        if(w!=DawnWitness.IVO)return note(w.help);
        if((bits&KEEPSAKE)!=0){
            if(n==6)return note(FeastLantern.replace(p));
            return new Page(Component.literal("Set a place on your travels. A friend will sit with you in the light. Crouch and use to choose. If you lost the lantern I can dress a plain one for you."),0,
                ask("Use a plain lantern.",6),MORE);
        }
        if(after){
            mark(p,KEEPSAKE);
            FeastLantern.award(p);
            p.giveExperiencePoints(365);
            say(p,"Seven Streets   ·   365 XP. Crouch and use to choose company. Light it on open ground, then stay for supper.");
            return note((bits&PRIVATE)!=0?
                "Vera saved you the last letter. See the writing on the bottom of the lantern? ‘Wherever you stop for the night, somebody will come.’":
                "They made it together. He did the little birds. She tied the bow. Light it when you're a long way from home and you'd like a bit of company.");
        }
        if((bits&SWANS)==0)return note("The ones I need are inside June's cake. If you've got half a morning free, Vera at the Peacock's Tail could use a hand.");
        if((bits&TREE)==0){
            int names=letters(FolkTalk.book(p));
            p.setAttached(Data.NAMES,names);
            mark(p,TREE);
            say(p,((bits&PRIVATE)!=0?"Seven letters   ·   ":"Seven guests   ·   ")+names(names));
        }
        trail(p);
        return note(((bits&PRIVATE)!=0?"All seven wrote back. Tie their letters to the lamps. ":"All seven said yes. They brought their dancing shoes. ")+
            "Go up the red stairs. Touch the dark stone under the arch and step back to the south rail. Stay for the vows.");
    }
}
