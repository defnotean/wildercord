package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.IIOImage;
import javax.imageio.stream.MemoryCacheImageOutputStream;

/** Write a long observation alongside its own OpenAL test recording.
 * Each encoder thread holds one reusable pixel buffer. A run never
 * overwrites another run's footage or writes to a normal game save. */
final class BenchRecording {
    private final ThreadLocal<BufferedImage> rgb=new ThreadLocal<>();
    private final Path frames;
    BenchRecording(Path wave){
        frames=wave.resolveSibling(wave.getFileName()+".frames");
        try{
            Files.createDirectory(frames);
        }catch(IOException e){throw new IllegalStateException("New frame destination "+frames,e);}
    }
    void save(NativeImage source,String frame) throws IOException{
        if(!frame.matches("bench_[0-9]+"))throw new IOException("Unexpected observation frame "+frame);
        int w=source.getWidth(),h=source.getHeight();
        var img=rgb.get();
        if(img==null || img.getWidth()!=w || img.getHeight()!=h){
            img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            rgb.set(img);
        }
        var data=((DataBufferInt)img.getRaster().getDataBuffer()).getData();
        System.arraycopy(source.getPixels(),0,data,0,data.length);
        var encoder=ImageIO.getImageWritersByFormatName("jpeg").next();
        try(var file=Files.newOutputStream(frames.resolve(frame+".jpg"),java.nio.file.StandardOpenOption.CREATE_NEW);
            var out=new MemoryCacheImageOutputStream(file)){
            encoder.setOutput(out);
            var p=encoder.getDefaultWriteParam();
            p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            p.setCompressionQuality(.89F);
            encoder.write(null,new IIOImage(img,null,null),p);
        }finally{encoder.dispose();}
    }
}
