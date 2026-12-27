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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Two Tickets. Nothing is removed from a shared counter. Visitors
 * can solve different sets at once, leave and come back after a save.
 * Cup numbers run north to south along Eri's workbench. */
public final class PennyPost {
    private PennyPost(){}
    public static final int VIEW=1,TICKET=2,LESSON=4,CRACK=8,TEA=16,NAME=32,
        BATH=64,RING=128,INVITED=256,HOUR=512,PAID=1024,LOUD=2048;
    private static final int CUPS=0x1f0000;
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("two_tickets"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> WASH=AttachmentRegistry.create(Wildercord.id("penny_bath"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static int pages(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    public static long washed(Player p){return p.getAttachedOrElse(Data.WASH,-4800L);}
    static void put(ServerPlayer p,int what){p.setAttached(Data.BOOK,pages(p)|what);}
    public static int cracked(UUID visitor){return Math.floorMod(visitor.hashCode(),5);}
    static int sound(int i){return i<0 || i>4?0:1<<(i+16);}
    public static int tapped(int bits){return Integer.bitCount(bits&CUPS);}
    public static int lesson(int bits,int cup,int crack){
        if((bits&LESSON)==0 || (bits&CRACK)!=0 || sound(cup)==0)return bits;
        // If the chipped cup was first, the contrast with a whole cup
        // teaches the same lesson. No memorised sequence is required.
        int heard=bits|sound(cup);
        if((heard&sound(crack))!=0 && tapped(heard)>1)heard|=CRACK;
        return heard;
    }
    static boolean invited(int bits){return (bits&(INVITED|HOUR))==INVITED;}
    public static boolean inCompany(Player p){return invited(pages(p));}
    static int choose(int bits,boolean bell){
        if((bits&(RING|INVITED))!=RING)return bits;
        return bits|INVITED|(bell?LOUD:0);
    }

    private static void tap(ServerPlayer p,BlockPos pos,int cup){
        int bits=pages(p);
        int crack=cracked(p.getUUID());
        int next=lesson(bits,cup,crack);
        var level=p.level();
        boolean split=cup==crack;
        level.playSound(null,pos,split?SoundEvents.DECORATED_POT_HIT:SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.BLOCKS,.78F,split?.667F:1.28F+cup*.074F);
        level.sendParticles(ParticleTypes.NOTE,pos.getX()+.5,pos.getY()+1.54,pos.getZ()+.5,0,split?.12:.65,0,0,1);
        p.sendOverlayMessage(Component.literal("Cup "+(cup+1)+(split?"    ·    Tock. The note dies at once.":"    ·    A clear, long ring.")));
        if((bits&LESSON)==0){say(p,"Eri   ·   Could you spare a minute? Over here by the big fire.");return;}
        if(bits==next)return;
        put(p,next);
        if((next&CRACK)!=0){
            say(p,"Eri   ·   Feel that catch under the rim of number "+(crack+1)+"? I know whose cup that is. Show the boy at the Copper Moth my mark.");
            trail(p);
        }else say(p,"Eri   ·   Try another. And another if you have to. I need to know what to listen for.");
    }

    public static int table(UUID visitor){return (cracked(visitor)*3+(int)(visitor.getMostSignificantBits()>>>13))&3;}
    static int side(int seat){return (seat&1)==0?-4:4;}
    static String corner(int seat){return (seat<2?"north":"south")+((seat&1)==0?"west":"east");}
    private static final String[] BILLS={
        "Bess. Holds the only key to the dye works. Wake at four.",
        "Lio. Three cherries. If he talks in his sleep don't answer him.",
        "Mrs Hen. One hour only. She's left the oven on.",
        "Tom and Tom. Wake the one with the beard. He's driving."};

    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator() || !p.isAlive() ||
                !pos.closerToCenterThan(p.position(),5.4) || p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(p.level(),pos).orElse(null);
        if(city==null)return InteractionResult.PASS;
        int x=pos.getX()-city.originX(),z=pos.getZ()-city.originZ(),y=pos.getY()-city.baseY();
        boolean shop=x==KILNS.x+5 && y==3 && z>=KILNS.z+11 && z<=KILNS.z+15;
        boolean booth=Math.abs(x-KETTLE.x)==4 && y==10 && Math.abs(z-KETTLE.z)==4;
        boolean bowl=Math.abs(x-ROOKERY.x)==4 && y==2 && z==ROOKERY.z+10;
        if(!shop && !booth && !bowl)return InteractionResult.PASS;
        var site=shop?KILNS:booth?KETTLE:ROOKERY;
        if(!p.level().getBlockState(new BlockPos(city.originX()+site.x,city.baseY()+site.markerHeight(),
            city.originZ()+site.z+site.markerSouth())).is(site.markerBlock()))return InteractionResult.PASS;
        if(OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return InteractionResult.FAIL;
        int bits=pages(p);
        var world=p.level();
        if(shop)tap(p,pos,z-KILNS.z-11);
        else if(booth){
            int seat=(x>KETTLE.x?1:0)+(z>KETTLE.z?2:0);
            if((bits&TEA)==0)say(p,"Ommi   ·   Somebody might still be drinking that. Come and see me first.");
            else if(seat!=table(p.getUUID()))say(p,"On the handle   ·   "+BILLS[seat]);
            else{
                put(p,NAME);
                world.playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.74F,1.56F);
                say(p,"Ari Pike. One cup after the last letter. The glaze has worn away under his thumb. On the underside, a little gold wheel.");
                if((bits&NAME)==0){
                    say(p,"Ommi   ·   Take the basket of blue cups down too, would you? You can put one in the copper stand beside his birds.");
                    trail(p);
                }
            }
        }else{
            if((bits&NAME)==0)say(p,"Ari   ·   No, that one's yours. I'm waiting for the basket from the Copper Moth.");
            else{
                long now=world.getGameTime();
                if(now-washed(p)<92 && now>=washed(p))return InteractionResult.SUCCESS;
                p.setAttached(Data.WASH,now);
                put(p,BATH);
                world.playSound(null,pos,SoundEvents.PLAYER_SPLASH,SoundSource.BLOCKS,.48F,1.699F);
                world.sendParticles(ParticleTypes.SPLASH,pos.getX()+.5,pos.getY()+1.389,pos.getZ()+.5,17,.12,.061,.12,.058);
                say(p,(bits&RING)==0?"As she dips a foot into the blue cup, you see a ring with two letters on it. H. V. Show Ari the broken handle.":
                    "Ari   ·   Now she'll want one by the bed as well.");
            }
        }
        return InteractionResult.SUCCESS;
    }

    static StreetNote noteFor(int n){
        int x=WHEEL.x-4,y=2,z=WHEEL.z+6;
        String line="Find Hedda in the red coat under the Wheel of Hours, west of the inner wall.";
        if((n&PAID)!=0){
            x=ROOKERY.x-4;z=ROOKERY.z+6;
            line="See Ari at Pennyweight Post for news. Look for the little lamp by a red striped reading desk to travel.";
        }else if((n&HOUR)!=0)line="Step out on the north side and find Hedda at the turnstile. Give her Ari's other ticket.";
        else if(invited(n) || (n&VIEW)==0){
            x=WHEEL.x+2;z=WHEEL.z+7;
            line=(invited(n)?"Ari is waiting. ":"")+"At the striped gate touch the iron block with an empty hand. Ride through the very top.";
        }else if((n&RING)!=0)line="Hedda is at the Wheel of Hours. Give her the ring and ask for the last car.";
        else if((n&BATH)!=0){
            x=ROOKERY.x-4;z=ROOKERY.z+6;
            line="Ask Ari Pike just inside the post office about the initials H. V.";
        }else if((n&NAME)!=0){
            x=ROOKERY.x+4;z=ROOKERY.z+10;
            line="Carry the basket to Pennyweight Post. Touch the copper under a blue cup beside the south door with an empty hand.";
        }else if((n&TEA)!=0){
            x=KETTLE.x;y=10;z=KETTLE.z;
            line="Climb the outside stairs at the Copper Moth. Touch the wood under each of the four blue cups. Look for the wheel.";
        }else if((n&CRACK)!=0){
            x=KETTLE.x-4;z=KETTLE.z+6;
            line="Show Ommi what you heard at the pottery. He's under the great copper kettle.";
        }else if((n&LESSON)!=0){
            x=KILNS.x+5;y=3;z=KILNS.z+13;
            line="Use an empty hand on the clay beneath the five cups on the south counter. Compare a long ring with a short knock.";
        }else if((n&TICKET)!=0){
            x=KILNS.x-4;z=KILNS.z+6;
            line="Find Eri by the tallest chimney of Five Sisters Pottery. Ask about the old wheel keeper.";
        }else if((n&VIEW)!=0)line="Ask Hedda about the two figures she saw from the wheel.";
        return new StreetNote(x,y,z,line);
    }
    static int trail(ServerPlayer p){
        var note=noteFor(pages(p));
        var city=OathholdLaw.findContainingCity(p.level(),p.blockPosition()).orElse(null);
        String where=city==null?"":"  ("+(note.x()+city.originX())+", "+(note.y()+city.baseY())+", "+(note.z()+city.originZ())+")";
        say(p,"Two Tickets   ·   "+note.line()+where);
        return 1;
    }

    private static Choice pick(String label,int n){return new Choice(Component.literal(label),n);}
    static Choice offer(DawnWitness w,int bits){
        return pick(switch(w){
            case HEDDA->(bits&PAID)!=0?"Did he enjoy the ride?":(bits&HOUR)!=0?"He saved you this.":(bits&RING)!=0?
                "Is that your mother's ring?":(bits&VIEW)!=0?"I saw the view.":"May I go up?";
            case ERI->(bits&LESSON)!=0?"Let me try that again.":"The old wheel keeper?";
            case OMMI->(bits&NAME)!=0?"Why a wheel?":"Do you know this cup?";
            case ARI->(bits&PAID)!=0?"Any news?":(bits&BATH)!=0?"H. V. on a ring?":"I have a delivery.";
            default->"About that ticket...";
        },3);
    }

    static String greeting(DawnWitness w,int n,String fallback){
        if((n&PAID)!=0)return w.later;
        if((n&RING)!=0 && w==DawnWitness.ARI)return "I remember handing them up my coat. Didn't realise they could see me crying too.";
        if((n&INVITED)!=0 && w==DawnWitness.HEDDA)return (n&HOUR)==0?
            "I'm giving him the window seat. He used to call it the captain's bridge.":"Did he see her? What did he say?";
        if(w==DawnWitness.ERI && (n&CRACK)!=0)return "I'm learning to feel the difference. Hold it between your teeth and the good one sets them rattling!";
        if(w==DawnWitness.OMMI && (n&NAME)!=0)return "I've been washing that wheel off every night for years. Always comes back.";
        return fallback;
    }

    private static final Choice AGAIN=pick("I have another question.",0);
    private static Page note(String line){return new Page(Component.literal(line),0,AGAIN);}
    static Page answer(DawnWitness w,ServerPlayer p,int route){
        int n=pages(p);
        switch(w){
            case ERI:{
                if((n&TICKET)==0)return note("I know who you mean. Two little holes in his sleeve from working that crank. Go and ask Hedda if she kept his tickets.");
                if((n&CRACK)!=0)return note("The man you're after had a blue cup at the Copper Moth. Ommi will know it by the sound.");
                put(p,LESSON);
                trail(p);
                return note("He left me his set. One's cracked. Tap the clay under those five by the hoist. Let me feel the difference between a good one and the bad one.");
            }
            case OMMI:{
                if((n&CRACK)==0)return note("Eri at Five Sisters has the rest of that set. Ask her to show you how you can tell a good cup from a bad one.");
                if((n&NAME)!=0)return note("He put the wheel on it himself, with a nail and a bit of paint. Spent an evening getting all twelve little cars on. Go on. Bring him the blue ones.");
                put(p,TEA);
                trail(p);
                return note("I knew I'd heard that sound. Four up there with names on. Look under the ones on the upstairs tables. His has a wheel.");
            }
            case ARI:{
                if((n&PAID)!=0)return note((n&LOUD)!=0?
                    "I got sixteen letters this morning from people who saw us up there. I'm going to deliver every reply in person.":
                    "She wrote back. Just a little wheel with the two of us up at the top and a woman below, waving her arms.");
                if((n&NAME)==0)return note("Not my basket. Ask the boy with the copper pot to check the name on the cup upstairs.");
                if((n&BATH)==0)return note("Put one on the copper tray outside the south door. She'll come and sit beside it, pretending she doesn't want a bath.");
                if((n&RING)!=0)return note("You tell Hedda I still know how to work the crank. She can have the first ride.");
                put(p,RING);
                trail(p);
                return note("Hedda Vale. Of course! Her mother sent that ring. She and her little one got in through the mill gate. I was on the crank all night, looking the other way.");
            }
            case HEDDA:{
                if((n&PAID)!=0)return note((n&LOUD)!=0?
                    "He went straight back round. Said he couldn't see a thing through the tears on the first turn. The whole street waved him off again.":
                    "When he came down he asked if he could have a little piece of the view to take home. I drew it on my ticket.");
                if((n&HOUR)!=0){
                    put(p,PAID);
                    p.giveExperiencePoints(325);
                    give(p,new ItemStack(Items.EMERALD,7));
                    give(p,new ItemStack(Items.GOLDEN_CARROT,10));
                    say(p,"Two Tickets   ·   325 experience. Free passage from the lamps beside the red striped reading desks.");
                    return note("He's written on the back. 'Your turn.' I'll go up after supper. We've saved you a place on the post run. Touch a reading lamp to see where you can go.");
                }
                if((n&INVITED)!=0)return note("He's waiting for you in the next empty car. Touch the iron block at the striped gate. Bring me his half of the ticket when you come down.");
                if((n&RING)!=0){
                    if(route==4 || route==5){
                        put(p,choose(n,route==4));
                        trail(p);
                        return note(route==4?"I'll ring the bell when you get to the top. Go on, both of you. Before he changes his mind!":
                            "I'll keep the station quiet. Look for the mill gate when you get to the top. That's where they came in.");
                    }
                    return new Page(Component.literal("He found us at last. He's still got his hand on the crank. Here, take my ticket and get him up there. Shall I call out the whole street?"),
                        0,pick("Send him up with a cheer.",4),pick("Let's keep it between us.",5),AGAIN);
                }
                if((n&VIEW)==0){
                    trail(p);
                    return note("The next one's yours. Empty hand on the iron by the gate and wait there a moment. Come and find me when you get back.");
                }
                put(p,TICKET);
                trail(p);
                return note("That night I could see my mother and the baby quite clearly. I wish the man at the crank had been able to see them too. Ask Eri at Five Sisters about him.");
            }
            default:return note(w.help);
        }
    }

    static void above(ServerPlayer p,boolean guest){
        int n=pages(p);
        put(p,VIEW);
        if(!guest){
            say(p,(n&TICKET)==0?"Hedda   ·   You can see right over the wall from here. Two little dots all the way out there. That's how I remember her.":
                "Hedda   ·   There goes the post. I can see all the way to the pigeon house.");
            return;
        }
        put(p,HOUR);
        if((n&LOUD)!=0){
            p.level().playSound(null,p.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,1.4F,.825F);
            p.level().sendParticles(ParticleTypes.FIREWORK,p.getX(),p.getY()+1,p.getZ()+3,64,3.17,2.17,.71,.097);
            say(p,"Ari   ·   Every one of them is waving. Can they see me waving back?");
        }else say(p,"Ari   ·   So that's where the gate was. I spent all those years looking down the wrong road.");
        say(p,"Ari folds the other ticket, writes two words on it and slips it into your hand. Take it back to Hedda.");
    }

    private static void give(ServerPlayer p,ItemStack item){dev.wildercord.compat.McEntities.placeItemBackInInventory(p,item);}
}
