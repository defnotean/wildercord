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
public final class StreetSoundRoll implements AutoCloseable {
    private final ExecutorService writers=Executors.newFixedThreadPool(3,Thread.ofPlatform()
        .name("Street proof ",0).daemon(true).factory());
    private final ArrayDeque<CompletableFuture<Void>> pending=new ArrayDeque<>();
    private final Path sound;
    private final BenchRecording bench;
    private final net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext client;
    public StreetSoundRoll(net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext client){
        this(client,false);
    }
    public StreetSoundRoll(net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext client,
                           boolean observation){
        this(client,observation,"");
    }
    public static StreetSoundRoll returnVisit(net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext client){
        return new StreetSoundRoll(client,true,"return");
    }
    public static StreetSoundRoll atWork(net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext client){
        return new StreetSoundRoll(client,true,"work");
    }
    private StreetSoundRoll(net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext client,
                            boolean observation,String scene){
        this.client=client;
        var c=System.getenv("ALSOFT_CONF");
        sound=c!=null && c.endsWith(".ini") && "wave".equals(System.getenv("ALSOFT_DRIVERS"))?
            Path.of(c.substring(0,c.length()-4)+".wav"):null;
        bench=observation && sound!=null?new BenchRecording(scene.isEmpty()?sound:
            sound.resolveSibling(sound.getFileName()+"."+scene)):null;
        if(sound!=null && !scene.isEmpty())System.out.println("SLEEVE next "+scene);
        // Film can start before the first still in a fresh test client.
        if(sound!=null && bench==null)try{
            java.nio.file.Files.createDirectories(Path.of("screenshots"));
        }catch(java.io.IOException error){
            throw new java.io.UncheckedIOException("Could not prepare the capture folder",error);
        }
    }
    public boolean enabled(){return sound!=null;}
    private long sample(){
        if(sound==null)return -1;
        try{return java.nio.file.Files.size(sound);}
        catch(java.io.IOException e){return -2;}
    }
    public void render(Minecraft mc,String name,String line){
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
            if(writers.isShutdown()){image.close();return;}
            writers.execute(()->{
                try(image){
                    if(bench==null)image.writeToFile(Path.of("screenshots",name+".png"));
                    else bench.save(image,name);
                    ready.complete(null);
                }catch(Throwable t){ready.completeExceptionally(t);}
            });
        });
        RenderSystem.getDevice().createCommandEncoder().submit();
        RenderSystem.executePendingTasks();
        System.out.println("SLEEVE frame "+name+" "+clock+" "+bytes+" "+line);
    }
    public void throttle(){
        while(pending.size()>=8 || !pending.isEmpty() && pending.getFirst().isDone())
            pending.removeFirst().orTimeout(13,java.util.concurrent.TimeUnit.SECONDS).join();
    }
    @Override public void close(){
        try{
            // A readback is completed on a subsequent render task. The
            // test thread must release the client for the last two callbacks.
            for(int i=0;i<32 && pending.stream().anyMatch(f->!f.isDone());i++){
                client.runOnClient(mc->{
                    RenderSystem.getDevice().createCommandEncoder().submit();
                    RenderSystem.executePendingTasks();
                });
                client.waitTicks(1);
            }
            for(var wait:pending)wait.orTimeout(5,java.util.concurrent.TimeUnit.SECONDS).join();
        }finally{writers.shutdown();}
    }
}
