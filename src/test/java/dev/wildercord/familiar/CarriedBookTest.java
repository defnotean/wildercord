package dev.wildercord.familiar;

import com.mojang.serialization.Codec;
import dev.wildercord.folk.LifeHistory;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

/** Standalone named NBT entries for budgeting private save data.
 * Gzip sizes are isolated samples, not player file growth guarantees. */
class CarriedBookTest {
    private final Random rng=new Random(4_842_295);
    private final UUID owner=id();
    private UUID id(){return new UUID(rng.nextLong(),rng.nextLong());}

    private static <T> int bytes(String label,String key,Codec<T> codec,T data)throws IOException{
        var tag=codec.encodeStart(NbtOps.INSTANCE,data).getOrThrow();
        assertEquals(data,codec.parse(NbtOps.INSTANCE,tag).getOrThrow());
        var outer=new CompoundTag();
        outer.put(key,tag);
        var raw=new ByteArrayOutputStream();
        NbtIo.write(outer,new DataOutputStream(raw));
        var zip=new ByteArrayOutputStream();
        NbtIo.writeCompressed(outer,zip);
        System.out.println("CARRIED "+label+" nbt="+raw.size()+" gzip="+zip.size());
        return raw.size();
    }
    private LifeHistory care(UUID pet,int visits){
        var story=LifeHistory.EMPTY;
        for(int lap=0;lap<visits;lap++){
            for(int i=0;i<3;i++){
                String about=switch(i){case 0->"first_gills";case 1->"another_taste";default->"settled_in";};
                story=story.learn(pet,new LifeHistory.Memory(owner,LifeHistory.NONE,FED,about,
                        new BlockPos(4+lap,69,8),lap*900L+i*100L+20,1));
            }
            if(lap%3==0)story=story.learn(pet,new LifeHistory.Memory(owner,LifeHistory.NONE,RETURN,
                    "caught_your_scent",new BlockPos(5+lap,69,8),lap*900L+600,0));
            assertEquals(1,story.ties().size());
            assertTrue(story.memories().size()<=LifeHistory.STORIES);
        }
        return story;
    }
    private LifeHistory crowded(UUID self,int events,boolean wide){
        var story=LifeHistory.EMPTY;
        for(int i=0;i<events;i++){
            // Real subject keys are usually much shorter. Fill every
            // character to measure this boundary, with distinct bytes.
            StringBuilder key=new StringBuilder(96);
            while(key.length()<96)key.append((char)(wide?0x4E00+rng.nextInt(0x4E00):'a'+rng.nextInt(26)));
            story=story.learn(self,new LifeHistory.Memory(id(),id(),FIRST_SUCCESS,key.toString(),
                    new BlockPos(rng.nextInt(),rng.nextInt(380)-64,rng.nextInt()),2400L*i,1));
        }
        assertEquals(LifeHistory.TIES,story.ties().size());
        assertEquals(LifeHistory.STORIES,story.memories().size());
        return story;
    }
    @Test void realNbtCareAndSaturatedActor()throws IOException{
        var who=id();
        for(int visits:new int[]{1,4,1000}){
            var story=care(who,visits);
            int n=bytes("pet_adoptions_"+visits,"wildercord:life_history",LifeHistory.CODEC,story);
            assertTrue(n<6*1024);
        }
        int n=bytes("actor_1000_strangers_96_ascii","wildercord:life_history",LifeHistory.CODEC,crowded(who,1000,false));
        assertTrue(n<18*1024);
        int unicode=bytes("actor_1000_strangers_96_wide","wildercord:life_history",LifeHistory.CODEC,crowded(who,1000,true));
        assertEquals(n+2*96*LifeHistory.STORIES,unicode);
    }
    @Test void boundedPrivateWispBook()throws IOException{
        var many=new ArrayList<WispVisits.Page>();
        var wide=new ArrayList<WispVisits.Page>();
        var few=new ArrayList<WispVisits.Page>();
        for(int i=1;i<=WispRules.MAX_BONDS;i++){
            var wisp=id();
            var story=LifeHistory.EMPTY.learn(wisp,new LifeHistory.Memory(owner,LifeHistory.NONE,SHARED,
                    "first_light",new BlockPos(3,66,11),200*i,0));
            few.add(new WispVisits.Page(wisp,story,200*i+137));
            many.add(new WispVisits.Page(wisp,crowded(wisp,120,false),800*i+422));
            wide.add(new WispVisits.Page(wisp,crowded(wisp,120,true),800*i+422));
            if(i==1 || i==WispRules.MAX_BONDS){
                int light=bytes("wisp_"+i+"_first_light","wildercord:wisp_journals",WispVisits.Book.CODEC,
                        new WispVisits.Book(few));
                int full=bytes("wisp_"+i+"_48_ties_32_stories_96_ascii","wildercord:wisp_journals",WispVisits.Book.CODEC,
                        new WispVisits.Book(many));
                int unicode=bytes("wisp_"+i+"_48_ties_32_stories_96_wide","wildercord:wisp_journals",WispVisits.Book.CODEC,
                        new WispVisits.Book(wide));
                assertEquals(full+2*96*LifeHistory.STORIES*i,unicode);
                assertTrue(light<512*i);
                assertTrue(full<18*1024*i);
            }
        }
        many.add(new WispVisits.Page(id(),LifeHistory.EMPTY,-1));
        assertTrue(WispVisits.Book.CODEC.encodeStart(NbtOps.INSTANCE,new WispVisits.Book(many)).error().isPresent());
    }
}
