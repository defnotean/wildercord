package dev.wildercord.client.oathhold;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundManager;

/** A late listener hears the remaining words of a local performance.
 * Only that listener's sound instance uses a stream. No change to the
 * selected recording, its range or the sound manager's shared cache. */
final class SpeechTail implements AudioStream {
    // Covers 16 s of stereo at 48 kHz. All stock lines are under 10 s,
    // with a maximum decoded size of 0.6 MiB at mono 32 kHz.
    static final int LIMIT=3*1024*1024;
    private final AudioFormat format;
    private final IntSupplier clock;
    private final IntConsumer began;
    private ByteBuffer data;
    private boolean first=true;

    static Sound stream(Sound sample){
        if(sample==null || sample==SoundManager.EMPTY_SOUND || sample==SoundManager.INTENTIONALLY_EMPTY_SOUND ||
                sample.shouldStream())return sample;
        return new Sound(sample.getLocation(),sample.getVolume(),sample.getPitch(),sample.getWeight(),
            sample.getType(),true,false,sample.getAttenuationDistance());
    }

    private SpeechTail(AudioFormat format,ByteBuffer data,IntSupplier clock,IntConsumer began){
        this.format=format;
        this.data=data;
        this.clock=clock;
        this.began=began;
    }

    static int offset(AudioFormat format,int ms){
        double frames=format.getFrameRate()*(double)ms/1000;
        int size=format.getFrameSize();
        if(size<1 || ms<0 || !Double.isFinite(frames) || frames<0 || frames>LIMIT/(double)size)return -1;
        return (int)frames*size;
    }

    /** Run on a worker. The vanilla non-looping JOrbis reader returns
     * the requested bytes or the rest of the recording, sometimes with
     * a few extra samples from the last Vorbis block. Release the file
     * even if the speaker is interrupted before a channel opens. */
    static SpeechTail decode(AudioStream raw,int duration,IntSupplier clock,IntConsumer began){
        try(raw){
            var format=raw.getFormat();
            int bytes=offset(format,duration);
            if(bytes<=0 || clock.getAsInt()>=duration)return new SpeechTail(format,null,clock,began);
            ByteBuffer pcm=raw.read(bytes);
            if(pcm!=null){
                int end=Math.min(bytes,pcm.remaining());
                pcm.limit(pcm.position()+end-end%format.getFrameSize());
            }
            return new SpeechTail(format,pcm,clock,began);
        }catch(IOException e){
            dev.wildercord.Wildercord.LOGGER.warn("Could not decode a late voice",e);
            return new SpeechTail(raw.getFormat(),null,clock,began);
        }
    }

    @Override public AudioFormat getFormat(){return format;}

    /** Sample the mouth clock at first playback, after asynchronous
     * loading. Never seek again when OpenAL requests the next chunk. */
    @Override public ByteBuffer read(int requested){
        if(data==null || !data.hasRemaining())return null;
        int frame=format.getFrameSize(),count=Math.min(requested,data.remaining());
        if(count<frame)return null;
        if(first){
            int ms=clock.getAsInt(),skip=offset(format,ms);
            if(skip<0 || skip>=data.remaining()){close();return null;}
            data.position(data.position()+skip);
            if(skip>0)fadeIn();
            began.accept(ms);
            first=false;
            count=Math.min(count,data.remaining());
        }
        count-=count%frame;
        var next=data.slice(data.position(),count).order(data.order());
        data.position(data.position()+count);
        return next;
    }

    /** A jump into the middle of a vowel must not click. Apply the same
     * three millisecond attack to both channels, in the private buffer. */
    private void fadeIn(){
        if(data.isReadOnly() || !AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding()) ||
                format.getSampleSizeInBits()!=16 || format.getChannels()*2!=format.getFrameSize())return;
        var samples=data.slice().order(format.isBigEndian()?ByteOrder.BIG_ENDIAN:ByteOrder.LITTLE_ENDIAN).asShortBuffer();
        int channels=format.getChannels();
        int frames=Math.min(samples.remaining()/channels,(int)(format.getFrameRate()*.003));
        for(int f=0;f<frames;f++)for(int c=0;c<channels;c++){
            int i=f*channels+c;
            samples.put(i,(short)(samples.get(i)*f/(float)frames));
        }
    }

    @Override public void close(){data=null;}
}
