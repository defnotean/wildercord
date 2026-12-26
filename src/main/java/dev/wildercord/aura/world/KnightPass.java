package dev.wildercord.aura.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.wildercord.aura.world.OathForm.House;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.OathForm.House.*;

/** The two root tracks and the metal witnesses share the exact clock of
 * the bone clips. Units are blocks from the centre and unwrapped degrees. */
public record KnightPass(House lead,House reply,List<Step> steps,List<Contact> touches) {
    public record Mark(double x,double z,float yaw) {
        public Vec3 in(BlockPos court){return Vec3.atBottomCenterOf(court).add(x,0,z);}
        Mark blend(Mark other,float t){
            return new Mark(Mth.lerp(t,x,other.x),Mth.lerp(t,z,other.z),Mth.lerp(t,yaw,other.yaw));
        }
    }
    public record Step(int tick,Mark first,Mark second){
        Mark position(boolean front){return front?first:second;}
    }
    public record Contact(int tick,float depth,String part,float reach,Vec3 point,boolean ring,float hook){}
    private static final class Book {
        static final KnightPass RED,BLUE;
        static{
            try(var stream=Book.class.getResourceAsStream("/assets/wildercord/rigs/order_passes.json")){
                if(stream==null)throw new IllegalStateException("Missing order passes");
                var root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
                RED=read(root.getAsJsonObject("red"),CHAMPION,BASTION);
                BLUE=read(root.getAsJsonObject("blue"),FALCON,MARSHAL);
            }catch(IOException ex){throw new ExceptionInInitializerError(ex);}
        }
    }

    public static KnightPass of(House house){
        return house==BASTION || house==CHAMPION?Book.RED:Book.BLUE;
    }
    private static KnightPass read(JsonObject obj,House a,House b){
        List<Step> steps=new ArrayList<>();
        List<Contact> touches=new ArrayList<>();
        for(var row:obj.getAsJsonArray("steps")){
            var data=row.getAsJsonArray();
            steps.add(new Step(data.get(0).getAsInt(),
                new Mark(data.get(1).getAsDouble(),data.get(2).getAsDouble(),data.get(3).getAsFloat()),
                new Mark(data.get(4).getAsDouble(),data.get(5).getAsDouble(),data.get(6).getAsFloat())));
        }
        for(var row:obj.getAsJsonArray("touches")){
            var v=row.getAsJsonArray();
            touches.add(new Contact(v.get(0).getAsInt(),v.get(1).getAsFloat(),v.get(2).getAsString(),v.get(3).getAsFloat(),
                new Vec3(v.get(4).getAsDouble(),v.get(5).getAsDouble(),v.get(6).getAsDouble()),
                v.get(7).getAsBoolean(),v.get(8).getAsFloat()));
        }
        return new KnightPass(a,b,List.copyOf(steps),List.copyOf(touches));
    }

    public int duration(){return steps.getLast().tick;}
    public Mark mark(House house,float time){
        boolean first=house==lead;
        if(time<=0)return steps.getFirst().position(first);
        if(time>=duration())return steps.getLast().position(first);
        int lo=0,hi=steps.size()-1;
        while(hi>lo+1){
            int mid=(hi+lo)>>>1;
            if(steps.get(mid).tick<=time)lo=mid;
            else hi=mid;
        }
        Step a=steps.get(lo),b=steps.get(hi);
        return a.position(first).blend(b.position(first),(time-a.tick)/(b.tick-a.tick));
    }
    public float flash(float tick){
        float f=0;
        for(var hit:touches)if(hit.ring && tick>=hit.tick)
            f=Math.max(f,1-(tick-hit.tick)/7);
        return f;
    }
}
