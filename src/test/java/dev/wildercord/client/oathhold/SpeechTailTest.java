package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.client.sounds.JOrbisAudioStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeechTailTest {
    @Test void seekingLeavesTheSharedSampleAndItsMixAlone(){
        assertSame(SoundManager.EMPTY_SOUND,SpeechTail.stream(SoundManager.EMPTY_SOUND));
        assertSame(SoundManager.INTENTIONALLY_EMPTY_SOUND,SpeechTail.stream(SoundManager.INTENTIONALLY_EMPTY_SOUND));
        var original=new Sound(Identifier.fromNamespaceAndPath("wildercord","voice/en_us/esme/fish"),
            ConstantFloat.of(.87F),ConstantFloat.of(1),1,Sound.Type.FILE,false,true,14);
        var late=SpeechTail.stream(original);
        assertFalse(original.shouldStream());
        assertTrue(original.shouldPreload());
        assertTrue(late.shouldStream());
        assertFalse(late.shouldPreload());
        assertSame(late,SpeechTail.stream(late));
        assertEquals(original.getPath(),late.getPath());
        assertEquals(original.getAttenuationDistance(),late.getAttenuationDistance());
        assertSame(original.getVolume(),late.getVolume());
        assertSame(original.getPitch(),late.getPitch());
    }

    static final class Tone implements AudioStream {
        final AudioFormat format;
        ByteBuffer pcm;
        int reads,closes;
        Tone(AudioFormat format,int frames){
            this.format=format;
            pcm=ByteBuffer.allocateDirect(frames*format.getFrameSize()+2)
                .order(format.isBigEndian()?ByteOrder.BIG_ENDIAN:ByteOrder.LITTLE_ENDIAN);
            pcm.putShort((short)0x7142);
            for(int i=0;i<frames;i++)for(int c=0;c<format.getChannels();c++)
                pcm.putShort((short)(c==0?i:-i));
            pcm.flip().position(2);
        }
        @Override public AudioFormat getFormat(){return format;}
        @Override public ByteBuffer read(int n){reads++;return pcm;}
        @Override public void close(){closes++;}
    }

    @Test void theMixerTakesTheCurrentTimeAfterTheLoadAndOnlySeeksOnce(){
        for(boolean big:new boolean[]{true,false}){
            var raw=new Tone(new AudioFormat(1000,16,2,true,big),138);
            var elapsed=new AtomicInteger(53);
            var began=new AtomicInteger(-1);
            var tail=SpeechTail.decode(raw,120,elapsed::get,began::set);
            assertEquals(1,raw.reads);
            assertEquals(1,raw.closes);
            assertSame(raw.format,tail.getFormat());
            assertEquals(-1,began.get());
            elapsed.set(100);
            var first=tail.read(23);
            assertEquals(100,began.get());
            assertEquals(20,first.remaining());
            assertTrue(first.isDirect());
            assertEquals(0,first.getShort());
            assertEquals(0,first.getShort());
            assertEquals(101/3,first.getShort());
            assertEquals(-101/3,first.getShort());
            assertEquals(104,first.getShort(16));
            assertEquals(-104,first.getShort(18));
            elapsed.set(119);
            var second=tail.read(4096);
            assertEquals(15*4,second.remaining());
            assertEquals(105,second.getShort());
            assertEquals(119,second.getShort(56));
            assertEquals(100,began.get());
            assertNull(tail.read(4096));
            tail.close();
            assertNull(tail.read(4096));
        }
    }
    @Test void aWithdrawnOrExpiredTurnCannotPlayFromTheStart(){
        var raw=new Tone(new AudioFormat(1000,16,1,true,false),60);
        var dead=SpeechTail.decode(raw,50,()->50,i->fail());
        assertEquals(0,raw.reads);
        assertEquals(1,raw.closes);
        assertNull(dead.read(1024));
        for(int age:new int[]{-1,60,Integer.MAX_VALUE}){
            var sound=new Tone(raw.format,60);
            var clock=new AtomicInteger(25);
            var tail=SpeechTail.decode(sound,120,clock::get,i->fail());
            clock.set(age);
            assertNull(tail.read(512));
            assertNull(tail.read(512));
        }
    }
    @Test void aBadDurationCannotDriveAnUnboundedDecode(){
        var format=new AudioFormat(44100,16,2,true,false);
        assertEquals(176*4,SpeechTail.offset(format,4));
        assertEquals(-1,SpeechTail.offset(format,Integer.MAX_VALUE));
        assertEquals(-1,SpeechTail.offset(new AudioFormat(Float.NaN,16,1,true,false),200));
        var raw=new Tone(format,100);
        assertNull(SpeechTail.decode(raw,36_000,()->300,i->fail()).read(128));
        assertEquals(0,raw.reads);
        assertEquals(1,raw.closes);
    }

    private static JOrbisAudioStream raw(Speech.Line line) throws IOException {
        var file=Speech.class.getResourceAsStream("/assets/wildercord/sounds/voice/en_us/"+line.key()+".ogg");
        assertNotNull(file,line.key());
        return new JOrbisAudioStream(file);
    }
    static int check(Speech.Line line) throws IOException {
        var clock=new AtomicInteger(151);
        var began=new AtomicInteger(-1);
        try(var reference=raw(line);var tail=SpeechTail.decode(raw(line),line.duration(),clock::get,began::set)){
            var data=reference.readAll();
            var format=reference.getFormat();
            int now=line.duration()*3/7;
            clock.set(now);
            int start=SpeechTail.offset(format,now);
            int stop=Math.min(data.remaining(),SpeechTail.offset(format,line.duration()));
            assertTrue(stop>start,line.key());
            int cursor=start;
            int smooth=SpeechTail.offset(format,4);
            for(ByteBuffer chunk;(chunk=tail.read(16347))!=null;){
                int count=chunk.remaining();
                assertTrue(count>0 && cursor+count<=stop && count%format.getFrameSize()==0,line.key());
                int skip=Math.min(smooth,count);
                smooth-=skip;
                if(skip<count){
                    var expected=data.slice(data.position()+cursor+skip,count-skip);
                    assertEquals(-1,expected.mismatch(chunk.slice(skip,count-skip)),line.key());
                }
                cursor+=count;
            }
            assertEquals(now,began.get(),line.key());
            assertEquals(stop,cursor,line.key());
            return stop-start;
        }
    }
    @Test void theActualRecordedTailMatchesTheFullJOrbisDecodeAfterTheAttack() throws IOException {
        assertTrue(check(Speech.get("esme/fish"))>0);
    }
}
