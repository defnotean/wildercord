package dev.wildercord.lore;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.MastersRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

import static dev.wildercord.lore.Keepsake.*;
import static org.junit.jupiter.api.Assertions.*;

class RecoveredTest {
    @Test void everySlotHasOneActualSource(){
        var set=new HashSet<String>();
        assertNull(at(-1));assertNull(at(48));
        assertNull(from("skeleton"));
        long total=0;
        for(int n=0;n<48;n++){
            var item=at(n);
            assertTrue(set.add(item.source));
            assertSame(item,from(item.source));
            assertFalse(item.earned(total));
            if(item!=SATCHEL){
                assertTrue(item.recovery>=400 && item.recovery<=900);
                total|=item.bit;
                assertTrue(item.earned(total));
            }
        }
        assertEquals(GIFTS,total);
        assertEquals(47,found(-1));
        for(int n=0;n<MastersRules.SCHOOLS;n++){
            assertNotNull(from("master_"+MastersRules.schoolId(n)),"school "+n);
        }
    }

    @Test void allDecisionPathsRemainIndependentEvenAtTheSignBit(){
        var paths=new HashSet<Long>();
        for(int mask=0;mask<256;mask++){
            long record=GIFTS;
            for(int i=7;i>=0;i--){
                boolean letter=(mask&(1<<i))!=0;
                assertEquals(0L,answer(0L,i,letter));
                assertFalse(answered(record,i));
                record=answer(record,i,letter);
                assertEquals(8-i,returned(record));
                assertEquals(letter,alternative(record,i));
                assertEquals(record,answer(record,i,!letter));
            }
            assertEquals(mask,record>>>56);
            assertEquals(47,found(record));
            assertTrue(paths.add(record));
            for(var k:values())assertEquals(k.letter<0?k.recovery:k.recovery*4/5,k.ticks(record));
        }
    }

    @Test void aLetterNeedsOnlyOneRelatedFind(){
        var full=answer(PAW.bit,0,true);
        assertEquals(1,returned(full));
        assertTrue(known(full,0));assertFalse(known(full,1));
        assertFalse(VERDANT.earned(full));assertFalse(SATCHEL.earned(full));
        assertEquals(VERDANT.recovery*4/5,VERDANT.ticks(full));
        for(int bad:new int[]{-1,1,8,64,73,Integer.MAX_VALUE})assertEquals(full,answer(full,bad,true));
    }

    @Test void thePostHasBakedArtAndTwoEndingsPerLetter() throws Exception {
        Path root=Path.of("src/main/resources/assets/wildercord");
        var lang=JsonParser.parseString(Files.readString(root.resolve("lang/en_us.json"))).getAsJsonObject();
        var designs=new HashSet<String>();
        for(var piece:values()){
            String key=piece==SATCHEL?"courier_satchel":"recovered/"+piece.id;
            for(String folder:List.of("items/","models/item/")){
                assertTrue(Files.exists(root.resolve(folder+key+".json")),key);
            }
            var art=root.resolve("textures/item/"+key+".png");
            var image=javax.imageio.ImageIO.read(art.toFile());
            assertEquals(32,image.getWidth());assertEquals(32,image.getHeight());
            assertTrue(designs.add(java.util.Arrays.toString(image.getRGB(0,0,32,32,null,0,32))),key);
            for(String field:List.of("name","memory","power","source")){
                String line="post.wildercord."+piece.id+"."+field;
                assertFalse(lang.get(line).getAsString().isBlank(),line);
            }
        }
        for(int i=0;i<8;i++){
            for(String f:List.of("title","role","open","a","b","after_a","after_b","later_a","later_b"))
                assertTrue(lang.has("post.wildercord.letter."+i+"."+f));
            var ending="journal.wildercord.entry.learned.dispatch_"+i+"_";
            assertNotEquals(lang.get(ending+"a"),lang.get(ending+"b"));
        }
    }
}
