package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The city grid is large. Read the four trades of the neighbourhood
 * from a brass plate, with actual world coordinates for the nearest
 * counter and the next bit of undelivered post. No chunk generation. */
public final class Whereabouts {
    private Whereabouts(){}
    private static final class Index {
        static final List<Lane> SHOPS=stock();
        private static List<Lane> stock(){
            var entries=new ArrayList<Lane>();
            for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48)entries.addAll(Lane.block(x,z));
            return List.copyOf(entries);
        }
    }
    public static String heading(int dx,int dz){
        int a=abs(dx),b=abs(dz);
        if(a+b<=4)return "here";
        String ns=b>0 && b*5>a?dz<0?"north":"south":"";
        String ew=a>0 && a*5>b?dx<0?"west":"east":"";
        return ns+ew;
    }

    private static int d2(int x,int z,int u,int v){return (x-u)*(x-u)+(z-v)*(z-v);}
    public static Lane closest(int x,int z,Lane.Use trade){
        Lane best=null;
        for(var l:Index.SHOPS){
            if(l.trade()!=trade)continue;
            if(best==null || d2(l.x(1),l.z(),x,z)<d2(best.x(1),best.z(),x,z))best=l;
        }
        return java.util.Objects.requireNonNull(best);
    }

    public static List<Lane> nearby(Waypost w){
        var legs=new Lane[4];
        for(Lane l:Index.SHOPS){
            if(l.trade().ward()!=w.ward())continue;
            int k=l.trade().ordinal()%4;
            var prev=legs[k];
            if(prev==null || d2(l.x(1),l.z(),w.x(),w.z())<d2(prev.x(1),prev.z(),w.x(),w.z()))legs[k]=l;
        }
        var list=new ArrayList<>(List.of(legs));
        list.sort(Comparator.comparingInt(l->d2(l.x(1),l.z(),w.x(),w.z())));
        return list;
    }
    public static LostMail.Loft next(Waypost w,int card){
        LostMail.Loft best=null;
        boolean finished=HighLetters.read(card,w.ward())==4;
        for(int i=w.ward()*4;i<w.ward()*4+4;i++){
            if(!finished && (card&1<<i)!=0)continue;
            var h=LostMail.OFFICES.get(i);
            if(best==null || d2(h.x(),h.z(),w.x(),w.z())<d2(best.x(),best.z(),w.x(),w.z()))best=h;
        }
        return best;
    }
    static String face(Waypost w){
        return switch(w.ward()){
            case 0->"The Founders' Clock";
            case 1->"Wisteria Star";
            case 2->"The Silk Shade";
            default->"The Tiller";
        };
    }

    private static String route(Waypost w,BlockPos origin,int x,int z){
        return heading(x-w.x(),z-w.z())+"  ("+(origin.getX()+x)+", "+(origin.getZ()+z)+")";
    }

    static InteractionResult use(ServerPlayer p,BlockPos pos){
        if(!p.isAlive() || p.isSpectator() || !p.getMainHandItem().isEmpty() ||
                !pos.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(p.level(),pos).orElse(null);
        if(city==null || pos.getY()!=city.baseY()+3)return InteractionResult.PASS;
        var origin=new BlockPos(city.originX(),city.baseY(),city.originZ());
        var at=pos.subtract(origin);
        var w=Waypost.column(at.getX(),at.getZ());
        if(w==null || !p.level().getBlockState(pos.below()).is(GILDED_BLACKSTONE))return InteractionResult.PASS;
        if(p.isShiftKeyDown()){
            LanternRegister.open(p,-1);
            return InteractionResult.SUCCESS;
        }
        var ward=LostMail.PUZZLES.get(w.ward());
        var msg=Component.literal(ward.ward()+"    ·    "+face(w)).withStyle(ChatFormatting.GOLD);
        for(var l:nearby(w)){
            var deal=LaneTrade.at(l.trade());
            msg.append(Component.literal("\n"+deal.sign()+"   ").withStyle(ChatFormatting.YELLOW))
                .append(deal.goods().getDefaultInstance().getHoverName().copy().withStyle(ChatFormatting.WHITE))
                .append(Component.literal("   "+route(w,origin,l.x(1),l.z())).withStyle(ChatFormatting.GRAY));
        }
        int card=HighLetters.letters(p);
        var office=next(w,card);
        msg.append(Component.literal("\n"+(HighLetters.read(card,w.ward())<4?"Unread letter":"Roof post")+
            "    ·    "+office.sign()+"   "+route(w,origin,office.x(),office.z())+
            "   ·   /adventurer post").withStyle(ChatFormatting.AQUA));
        msg.append(Component.literal("\nBring a feather to a neighbour.    ·    /adventurer supper").withStyle(ChatFormatting.YELLOW));
        msg.append(Component.literal("\n")).append(LanternRegister.invite()).append("   ·   Crouch and touch this sign");
        p.sendSystemMessage(msg);
        return InteractionResult.SUCCESS;
    }
}
