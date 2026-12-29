package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/** Two independent observations. Neither tree needs to be loaded
 * when its partner is planted, grows, or is visited. */
record JoryRing(BlockPos horn,List<Shoot> trees) {
    enum Species { OAK, BIRCH, CHERRY }
    record Shoot(BlockPos at,Species kind,long day,long tick,boolean seen){
        static final Codec<Shoot> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("root").forGetter(Shoot::at),
            RoadTrail.symbol(Species.class).fieldOf("kind").forGetter(Shoot::kind),
            Codec.LONG.fieldOf("planted").forGetter(Shoot::day),
            Codec.LONG.fieldOf("tick").forGetter(Shoot::tick),
            Codec.BOOL.fieldOf("crown").forGetter(Shoot::seen)
        ).apply(i,Shoot::new));
        Shoot{at=at.immutable();}
        boolean grown(long today,long now){return today>day && now>=tick && now-tick>=1200;}
        Shoot checked(boolean value){return new Shoot(at,kind,day,tick,value);}
    }
    static final Codec<JoryRing> CODEC=RecordCodecBuilder.<JoryRing>create(i->i.group(
        BlockPos.CODEC.fieldOf("antler").forGetter(JoryRing::horn),
        Shoot.CODEC.listOf(0,2).fieldOf("trees").forGetter(JoryRing::trees)
    ).apply(i,JoryRing::new)).validate(r->r.valid()?DataResult.success(r):DataResult.error(()->"Broken orchard circle"));
    JoryRing{horn=horn.immutable();trees=List.copyOf(trees);}
    static JoryRing empty(BlockPos horn){return new JoryRing(horn,List.of());}
    boolean valid(){
        return trees.size()<=2 && trees.stream().allMatch(t->t.tick()>=0 && edge(t.at()))
            && (trees.size()!=2 || across(trees.getFirst().at(),trees.getLast().at()));
    }
    /** Keep trunks well off the arena. Even the first block of the
     * canopy should be clear of the ward where players cannot prune. */
    boolean edge(BlockPos at){
        long x=(long)at.getX()-horn.getX(),z=(long)at.getZ()-horn.getZ();
        return Math.abs(x)<=54 && Math.abs(z)<=54 && Math.max(Math.abs(x),Math.abs(z))>=35
            && Math.abs((long)at.getY()-horn.getY())<=18;
    }
    boolean across(BlockPos a,BlockPos b){
        if(!edge(a) || !edge(b))return false;
        long x=(long)a.getX()-horn.getX(),z=(long)a.getZ()-horn.getZ();
        long dx=(long)b.getX()-horn.getX(),dz=(long)b.getZ()-horn.getZ();
        long dot=x*dx+z*dz;
        return dot<0 && 2*dot*dot>=(x*x+z*z)*(dx*dx+dz*dz);
    }
    boolean room(BlockPos at){
        return edge(at) && (trees.isEmpty() || trees.size()==1 && across(trees.getFirst().at(),at));
    }
    JoryRing planted(BlockPos at,Species kind,long day,long now){
        if(!room(at) || now<0)return this;
        var copy=new ArrayList<>(trees);
        copy.add(new Shoot(at,kind,day,now,false));
        return new JoryRing(horn,copy);
    }
    int index(BlockPos at){
        for(int i=0;i<trees.size();i++)if(trees.get(i).at().equals(at))return i;
        return -1;
    }
    JoryRing check(BlockPos at,long day,long now){
        int i=index(at);
        if(i<0 || trees.get(i).seen() || !trees.get(i).grown(day,now))return this;
        var copy=new ArrayList<>(trees);
        copy.set(i,copy.get(i).checked(true));
        return new JoryRing(horn,copy);
    }
    boolean pair(){return trees.size()==2 && trees.stream().allMatch(Shoot::seen);}
    JoryRing next(){return new JoryRing(horn,trees.stream().map(t->t.checked(false)).toList());}
}
