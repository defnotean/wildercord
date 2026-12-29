package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.oathhold.Procession;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** Work accents, sampled on the same world tick as LampHands. A missed
 * stroke remains silent. Never queue a late impact across a change of
 * duty, a customer visit or a move away from the tool. */
final class WorkshopSound {
    private WorkshopSound(){}
    static @Nullable String at(Procession actor,long time){
        String key=switch(actor){
            case BellFoundry f->bronze(f,time);
            case StreetCook f->cook(f,time);
            case Teahouse f->tea(f,time);
            case GuildHand f->guild(f,time);
            case BenchHand f->lane(f,time);
            case MarketHand f->auction(f,time);
            case DockHand f->dock(f,time);
            case RiverHand f->canal(f,time);
            case FogHand f->ropes(f,time);
            case WashDay f->wash(f,time);
            case LoftFolk f->lights(f,time);
            case FeatherFolk f->fair(f,time);
            default->null;
        };
        return key!=null && actor.step(time).work()>.58?key:null;
    }

    private static String bronze(BellFoundry f,long t){
        int u=(int)f.beat(t);
        return switch(f.job()){
            // First contact and the second, lighter stroke. FoundryView
            // starts its swinging bell on precisely these two frames.
            case FOUNDER->u==216 || u==395?"toll":null;
            case TONGS->u==222?"tongs":null;
            case VELLUM->u==229?"brush":null;
            case NOTE->u==394?"write":null;
            case BUD->u==396?"leaf":null;
            case SPOOL->u==392?"bolt":null;
            case MEASURE->u==222?"cloth":null;
            default->null;
        };
    }

    static @Nullable Vec3 bell(OathholdCitizen worker,long time){
        var founder=worker.founder();
        if(founder==null || founder.job()!=BellFoundry.Role.FOUNDER)return null;
        // Reconstruct the resting post from this actor's actual step.
        // This follows any city origin and doesn't require a saved base
        // on the client. Check the two anchors that FoundryView uses.
        int side=founder.house().side;
        var delta=founder.step(time);
        var anvil=BlockPos.containing(worker.getX()-delta.dx()+side,worker.getY(),worker.getZ()-delta.dz());
        var beam=anvil.offset(-side*2,4,0);
        var level=worker.level();
        if(!level.hasChunkAt(anvil) || !level.hasChunkAt(beam)
                || !level.getBlockState(anvil).is(Blocks.LODESTONE) || !level.getBlockState(beam).is(Blocks.GOLD_BLOCK))
            return null;
        return Vec3.atBottomCenterOf(beam).add(0,-1.06,0);
    }

    private static boolean crossing(double before,double now,double turn){
        return floor(before/(2*PI)-turn)<floor(now/(2*PI)-turn);
    }
    private static String cook(StreetCook f,long t){
        double u=f.local(t);
        if(u<.105 || u>.559 || u>.279 && u<.458)return null;
        // Prep tools descend along cos(a), sin(a) or sin(2a). Finishing
        // draws the tie tight on the parcel, always cos(a).
        boolean prep=u<.3;
        int gear=prep && f.kind()==3?2:1;
        double contact=prep && f.kind()!=0?.75:.5;
        double now=gear*CookHands.stroke(f,t),before=gear*CookHands.stroke(f,t-1);
        if(!crossing(before,now,contact))return null;
        // One bottom stroke in each pass. The ladle has two low points
        // per turn, so the time window must use its doubled frequency.
        long opening=t-round(u*f.period())+(long)ceil((prep?.105:.458)*f.period());
        if(crossing(gear*CookHands.stroke(f,opening-1),before,contact))return null;
        if(!prep)return "cloth";
        return switch(f.kind()){
            case 0->"tongs";
            case 1,2->"stir";
            default->"pour";
        };
    }
    private static String tea(Teahouse f,long t){
        int u=(int)round(f.local(t)*368);
        return switch(f.part()){
            case ROLL->u==61 || u==245?"roll":null;
            case SKIPPER->u==134?"cups":null;
            case GUEST->u==310?"cups":null;
            case TEA->u==120?"pour":null;
            case SPICE->u==144 || u==355?"pestle":null;
            case COD->u==254?"drop":null;
            case SELL->u==260?"write":null;
            // Only Poe owns the pass. The caller checks for a real,
            // present recipient as KitchenHands does for its cup.
            case TASTE->u==174 || u==235?"cups":null;
            default->null;
        };
    }

    private static String guild(GuildHand f,long t){
        double u=f.local(t);
        if(f.speaking(t))return null;
        if(f.bench()){
            if(u<.033 || u>.136 && u<.65 || u>.776)return null;
        }else if(u<.063 || u>.132 && u<.774 || u>.905)return null;
        double angle=GuildTools.tick(f,t),before=GuildTools.tick(f,t-1);
        double turn=switch(f.duty()){
            case 1,2,4->.5;
            case 3->0;
            default->switch(f.craft()){
                case DROP,HELM,KEEL->.818; // hammer returns to the anvil
                case KEYS,ENGINE,WATCH,MILL,HELM_WHEEL,FAN,HARP->.75;
                case SWEETS,NOODLES,CITRON,BLOOM,WAVE,LOBSTER,LENS->0;
                default->.5;
            };
        };
        if(!crossing(before,angle,turn))return null;
        return switch(f.duty()){
            case 1,2->"write";
            case 3->"coin";
            case 4->"broom";
            case 0->switch(f.craft()){
                case DROP->"heavy";
                case HELM->"billet";
                case KEEL->"knock";
                case WATCH,ENGINE->"spring";
                case KEYS->"click";
                case WYRM,LANTERN->"flue";
                case LENS->"rasp";
                case OWL->"turn";
                case ORBIT,MOON->"spring";
                case SUMS->"count";
                case QUILL->"write";
                case TIGER->"chip";
                case BLOOM,CITRON->"leaf";
                case SILK,NET->"cloth";
                case CARPET->"bolt";
                case NOODLES->"cups";
                case TONIC->"pour";
                case FAN->"fan";
                case WAVE,LOBSTER->"drop";
                case HELM_WHEEL,MILL->"windlass";
                default->null;
            };
            default->null;
        };
    }
    private static String lane(BenchHand f,long t){
        if(f.runner())return null;
        int u=(int)round(f.phase(t));
        if(u>=216)return null; // turn towards the runner
        return switch(f.job()){
            case SMITH->GuildLane.blow(u)==11 && u%72==11?u<72?"billet":u<144?"heavy":"ring":null;
            case DRESS->u==13?"cloth":null;
            case BOOTS->u==38?"knock":null;
            case HATS->u==73?"cloth":null;
            case EDGE->u==88?"hone":null;
            case SUIT->u==44?"yard_plates":null;
            case PAGES->u==86?"write":null;
            case BOTTLES->u==35?"pour":null;
            case SCROLLS->u==40?"turn":null;
            case NETS->u==94?"cloth":null;
            case MAP->u==56?"turn":null;
            default->null;
        };
    }
    private static String auction(MarketHand f,long t){
        int u=(int)round(f.local(t)*f.period());
        return switch(f.role()){
            case SELLER->u==48?"token":null;
            case SCALES->u==326?"count":null;
            case CLERK->u==309?"write":null;
            case WEST->u==188?"purse":null;
            case EAST->u==251?"purse":null;
            case USHER->null;
        };
    }

    // Dock, river and wash-house work all use the same hand rhythm
    // from LampHands.hand(). Take the first low point at either stop.
    private static boolean settled(Procession f,long t,int period){
        double u=f.local(t)*2;
        double elapsed=(u-floor(u))*(.5*period);
        if(elapsed>24)return false;
        double angle=t*.266+f.id();
        return crossing(angle-.266,angle,.75) && !crossing(angle-.266*(1+floor(elapsed+.0001)),angle-.266,.75);
    }
    private static String dock(DockHand f,long t){
        if(!settled(f,t,f.period()))return null;
        return switch(f.job()){
            case HAUL->"rig";
            case WINCH->f.local(t)<.5?"block":"windlass";
            case SOUND->"line";
            case LOAN->"write";
            case DIVER,SHRIMP->"drop";
            case FRUIT->"leaf";
            default->null;
        };
    }
    private static String canal(RiverHand f,long t){
        if(!settled(f,t,f.period()))return null;
        return switch(f.job()){
            case COIL->"rig";
            case CATCH->"float";
            case MALLET->"knock";
            case RIBBON->"silk";
            case HERBS->"leaf";
            case READER->f.local(t)<.5?"write":"turn";
            case FLY->"snip";
            case SALT->"cloth";
            default->null;
        };
    }

    private static String ropes(FogHand f,long t){
        int u=(int)FogHand.clock(f.side(),t);
        return switch(f.job()){
            case PULL->u%192==16?"rig":null;
            case BRAKE->u%192==62?"windlass":null;
            case SINK->u==458?"block":null;
            case REEF,SHEET,EYE->u%192==150+f.desk()*8?"cloth":null;
            default->null;
        };
    }
    private static String wash(WashDay f,long t){
        if(!settled(f,t,f.period()))return null;
        return switch(f.lane().craft()){
            case RUG->"cloth";
            case SAIL,SOAP->"drop";
            case CITRUS->"stir";
            case ROSE->"leaf";
            case SCREEN->"brush";
            default->null;
        };
    }
    private static String lights(LoftFolk f,long t){
        int u=(int)round(f.local(t)*f.period());
        if(u!=f.period()*43/100 && u!=f.period()*94/100)return null;
        return switch(f.gesture()){
            case CUTTER->"snip";
            case NECTAR->"leaf";
            case READER,FOLDER->"turn";
            case SPOOL,LACER->"bolt";
            case LEDGER->"write";
            case PATCH->"rasp";
            default->null;
        };
    }
    private static String fair(FeatherFolk f,long t){
        int u=(int)round(f.local(t)*332);
        return switch(f.part()){
            case DEALER->u==99?"token":null;
            case INK->u==51?"brush":null;
            case ROAD->u==83?"turn":null;
            case TEA->u==115?"cups":null;
            case RULES->u==138?"turn":null;
            default->null;
        };
    }
}
