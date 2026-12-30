package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.folk.LifeHistory.NONE;

/** A public record of who handled the drawing. A resident keeps only
 * the last state they personally saw. The north bench does not learn
 * what the press made until the sweep brings a copy back. */
record ProofSheet(int yard,UUID maker,UUID pupil,UUID clerk,UUID seller,UUID sweep,UUID watch,
                  int pattern,int stage,long due){
    static final int FIRST=1,SECOND=2;
    static final int AGREED=1,SIGNED=2,LODGED=3,PRINTED=4,HOME=5,TAUGHT=6;
    static final Codec<ProofSheet> CODEC=RecordCodecBuilder.<ProofSheet>create(i->i.group(
        Codec.INT.fieldOf("square").forGetter(ProofSheet::yard),
        UUIDUtil.CODEC.fieldOf("owner").forGetter(ProofSheet::maker),
        UUIDUtil.CODEC.fieldOf("pupil").forGetter(ProofSheet::pupil),
        UUIDUtil.CODEC.fieldOf("clerk").forGetter(ProofSheet::clerk),
        UUIDUtil.CODEC.fieldOf("shopkeeper").forGetter(ProofSheet::seller),
        UUIDUtil.CODEC.fieldOf("carrier").forGetter(ProofSheet::sweep),
        UUIDUtil.CODEC.fieldOf("guard").forGetter(ProofSheet::watch),
        Codec.intRange(FIRST,SECOND).fieldOf("pattern").forGetter(ProofSheet::pattern),
        Codec.intRange(AGREED,TAUGHT).fieldOf("act").forGetter(ProofSheet::stage),
        Codec.LONG.fieldOf("date").forGetter(ProofSheet::due)
    ).apply(i,ProofSheet::new)).validate(p->p.valid()?DataResult.success(p):
        DataResult.error(()->"Unknown signatory on a workshop drawing"));
    GuildSquare square(){return GuildSquare.get(yard);}
    String subject(){return "guild-copy/"+yard+"/"+pattern;}
    UUID actor(int seat){
        return switch(seat){
            case 0->maker;case 1->pupil;case 2->clerk;case 3->seller;case 4->sweep;case 5->watch;default->NONE;
        };
    }
    boolean valid(){
        if(square()==null || stage<AGREED || stage>TAUGHT || pattern<FIRST || pattern>SECOND)return false;
        var names=new HashSet<UUID>();
        for(int seat=0;seat<6;seat++){
            boolean present=seat==0 || seat==3?stage>=PRINTED:seat!=2 || stage>=LODGED;
            var id=actor(seat);
            if(present?id.equals(NONE) || !names.add(id):!id.equals(NONE))return false;
        }
        return true;
    }
    boolean owns(GuildHand f,UUID id){return !id.equals(NONE) && f.square()==square() && actor(f.duty()).equals(id);}
    boolean same(ProofSheet other){
        return other!=null && yard==other.yard && pattern==other.pattern &&
            pupil.equals(other.pupil) && sweep.equals(other.sweep) && watch.equals(other.watch);
    }
    static ProofSheet agree(int yard,UUID pupil,UUID sweep,UUID watch,int pattern,long day){
        return new ProofSheet(yard,NONE,pupil,NONE,NONE,sweep,watch,pattern,AGREED,day);
    }
    private ProofSheet onward(int target,long day,UUID owner,UUID desk,UUID trader){
        if(target!=stage+1 || day<due)return this;
        var next=new ProofSheet(yard,owner,pupil,desk,trader,sweep,watch,pattern,target,
            day+(target==TAUGHT?0:1));
        return next.valid()?next:this;
    }
    ProofSheet sign(long day){return onward(SIGNED,day,NONE,NONE,NONE);}
    ProofSheet deliver(long day,UUID receiver){return onward(LODGED,day,NONE,receiver,NONE);}
    ProofSheet tryOut(long day,UUID owner,UUID trader){return onward(PRINTED,day,owner,clerk,trader);}
    ProofSheet collect(long day,UUID courier){
        return sweep.equals(courier)?onward(HOME,day,maker,clerk,seller):this;
    }
    ProofSheet teach(long day){return onward(TAUGHT,day,maker,clerk,seller);}
    boolean trip(long day){
        return stage==SIGNED && day>=due || stage==LODGED && day>due;
    }
    static int decide(int skill,int patience,int curiosity,int standing,boolean wet){
        int balance=skill-patience+Math.clamp(standing,-15,18)+(wet?-9:0);
        return balance+(curiosity-50)/2>=0?SECOND:FIRST;
    }
}
