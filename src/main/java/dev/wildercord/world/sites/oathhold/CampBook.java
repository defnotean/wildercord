package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/** Private pages. Keep the first real observation and which animal
 * the owner wants to bring to the next campfire. */
public record CampBook(int flags, List<Study> pages,int focus,long dinner) {
    static final int STARTED=64,FOLDED=128;
    public static final CampBook NEW=new CampBook(0,List.of(),0,0);
    public record Study(int kind,BlockPos where,Identifier biome){
        public WildCamp camp(){return WildCamp.ALL.get(kind);}
        public String place(){return biome.getPath().replace('_',' ');}
    }
    public CampBook{pages=List.copyOf(pages);}
    public boolean started(){return (flags&STARTED)!=0;}
    public boolean open(){return started() && (flags&FOLDED)==0;}
    public boolean done(WildCamp c){return (flags&c.mark())!=0;}
    public int finished(){return Integer.bitCount(flags&63);}
    public Study get(WildCamp c){
        for(var q:pages)if(q.kind==c.slot())return q;
        return null;
    }
    public WildCamp choice(){return WildCamp.ALL.get(focus);}
    public int chart(){
        int n=flags|focus<<16;
        for(var p:pages)n|=p.camp().mark()<<8;
        return n;
    }
    CampBook visit(WildCamp c){
        if(started())return this;
        return new CampBook(STARTED,pages,c.slot(),dinner);
    }
    CampBook trace(WildCamp c,BlockPos where,Identifier biome){
        if(!open() || get(c)!=null || pages.size()>=6)return this;
        var next=new ArrayList<>(pages);
        next.add(new Study(c.slot(),where.immutable(),biome));
        return new CampBook(flags,next,focus,dinner);
    }
    CampBook print(WildCamp c){
        if(get(c)==null || done(c))return this;
        return new CampBook(flags|c.mark(),pages,c.slot(),dinner);
    }
    CampBook choose(WildCamp c){
        return !done(c)?this:new CampBook(flags&~FOLDED,pages,c.slot(),dinner);
    }
    CampBook fold(boolean closed){
        return !started()?this:new CampBook(closed?flags|FOLDED:flags&~FOLDED,pages,focus,dinner);
    }
    CampBook share(long now){
        if(!open() || !done(choice()) || now<dinner)return this;
        return new CampBook(flags,pages,focus,now+6000);
    }
    static final Codec<Study> PAGE=RecordCodecBuilder.create(i->i.group(
        Codec.intRange(0,5).fieldOf("kind").forGetter(Study::kind),
        BlockPos.CODEC.fieldOf("where").forGetter(Study::where),
        Identifier.CODEC.fieldOf("biome").forGetter(Study::biome)
    ).apply(i,Study::new));
    static final Codec<CampBook> SAVE=RecordCodecBuilder.create(i->i.group(
        Codec.intRange(0,255).fieldOf("earned").forGetter(CampBook::flags),
        PAGE.listOf(0,6).fieldOf("sketches").forGetter(CampBook::pages),
        Codec.intRange(0,5).fieldOf("favourite").forGetter(CampBook::focus),
        Codec.LONG.fieldOf("dinner").forGetter(CampBook::dinner)
    ).apply(i,CampBook::new));
    static final StreamCodec<RegistryFriendlyByteBuf,Study> ONE=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,Study::kind,BlockPos.STREAM_CODEC,Study::where,
        Identifier.STREAM_CODEC,Study::biome,Study::new);
    static final StreamCodec<RegistryFriendlyByteBuf,CampBook> WIRE=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,CampBook::flags,ONE.apply(ByteBufCodecs.list(6)),CampBook::pages,
        ByteBufCodecs.VAR_INT,CampBook::focus,ByteBufCodecs.VAR_LONG,CampBook::dinner,CampBook::new);
}
