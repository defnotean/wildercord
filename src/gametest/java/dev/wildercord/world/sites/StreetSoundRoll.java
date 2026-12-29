package dev.wildercord.world.sites;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.wildercord.gametest.compat.GametestCompat;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

/** Native render target and an independent game-audio clock. Encode PNGs
 * off the render thread. Bound readbacks to eight pending frames so an
 * overloaded machine applies backpressure instead of exhausting memory. */
final class StreetSoundRoll implements AutoCloseable {
    private final ExecutorService writers=Executors.newFixedThreadPool(3,Thread.ofPlatform()
        .name("Street proof ",0).daemon(true).factory());
    private final ArrayDeque<CompletableFuture<Void>> pending=new ArrayDeque<>();
    private final Path sound;
    StreetSoundRoll(){
        var c=System.getenv("ALSOFT_CONF");
        sound=c!=null && c.endsWith(".ini") && "wave".equals(System.getenv("ALSOFT_DRIVERS"))?
            Path.of(c.substring(0,c.length()-4)+".wav"):null;
    }
    boolean enabled(){return sound!=null;}
    private long sample(){
        if(sound==null)return -1;
        try{return java.nio.file.Files.size(sound);}
        catch(java.io.IOException e){return -2;}
    }
    void render(Minecraft mc,String name,String line){
        if(!enabled())return;
        long clock=System.nanoTime(),bytes=sample();
        var delta=DeltaTracker.ONE;
        mc.gameRenderer.update(delta);
        mc.gameRenderer.extract(delta,true);
        GametestCompat.renderFrame(mc,delta);
        RenderSystem.getDevice().createCommandEncoder().submit();
        var ready=new CompletableFuture<Void>();
        pending.addLast(ready);
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(),image->{
            writers.execute(()->{
                try(image){
                    image.writeToFile(Path.of("screenshots",name+".png"));
                    ready.complete(null);
                }catch(Throwable t){ready.completeExceptionally(t);}
            });
        });
        System.out.println("SLEEVE frame "+name+" "+clock+" "+bytes+" "+line);
    }
    void throttle(){
        while(pending.size()>=8 || !pending.isEmpty() && pending.getFirst().isDone())
            pending.removeFirst().orTimeout(13,java.util.concurrent.TimeUnit.SECONDS).join();
    }
    @Override public void close(){
        try{
            for(var wait:pending)wait.orTimeout(13,java.util.concurrent.TimeUnit.SECONDS).join();
        }finally{writers.shutdown();}
    }
}
