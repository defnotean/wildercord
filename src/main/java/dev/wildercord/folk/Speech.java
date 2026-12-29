package dev.wildercord.folk;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** The same finite time line drives speaking, turn taking, and captions.
 * A packet can name a local line. It cannot send a sound path or a duration. */
public final class Speech {
    private Speech(){}
    public enum Shape {
        REST, PRESS, TEETH, TONGUE, EDGE, ROUND, WIDE, OPEN, SMALL;
        static Shape forPhone(String p){
            return switch(p){
                case "B","M","P" -> PRESS;
                case "F","V" -> TEETH;
                case "TH","DH","L" -> TONGUE;
                case "Z","S","CH","SH","JH","ZH","T","D" -> EDGE;
                case "W","AO","OW","OY","UW","UH","R","ER" -> ROUND;
                case "IY","IH","Y","EH","EY" -> WIDE;
                case "AA","AE","AH","AY","AW" -> OPEN;
                case "SIL","SPN" -> REST;
                default -> SMALL;
            };
        }
    }
    /** Jaw, spread, lip funnel, visible upper teeth and tongue. Independent
     * of expression, so a smiling speaker can still seal both lips. */
    public record Mouth(float open,float width,float round,float teeth,float tongue){
        public static final Mouth CLOSED=new Mouth(0,.68F,0,0,0);
        public Mouth interpolate(Mouth m,float a){
            return new Mouth(open+(m.open-open)*a,width+(m.width-width)*a,round+(m.round-round)*a,
                teeth+(m.teeth-teeth)*a,tongue+(m.tongue-tongue)*a);
        }
        static Mouth key(Shape s){
            return switch(s){
                case REST->CLOSED;
                case PRESS->new Mouth(0,.55F,.07F,0,0);
                case TEETH->new Mouth(.162F,.77F,0,.95F,0);
                case TONGUE->new Mouth(.384F,.82F,0,.4F,.88F);
                case EDGE->new Mouth(.205F,.744F,.14F,.68F,0);
                case ROUND->new Mouth(.628F,.433F,.88F,0,0);
                case WIDE->new Mouth(.428F,1,.035F,.57F,.16F);
                case OPEN->new Mouth(.936F,.829F,0,.2F,.408F);
                case SMALL->new Mouth(.287F,.638F,.056F,.062F,.101F);
            };
        }
    }
    public record Phone(String symbol,int from,int until,Shape pose){
        private Mouth at(int ms){
            Mouth key=Mouth.key(pose);
            // The second half of a diphthong is a separate lip target.
            if(!symbol.equals("AW") && !symbol.equals("AY") && !symbol.equals("OY"))return key;
            float release=Math.clamp((ms-from)/(float)(until-from)*2.1F-.79F,0,1);
            return key.interpolate(Mouth.key(symbol.equals("AW")?Shape.ROUND:Shape.WIDE),release);
        }
    }
    public record Rest(int from,int until){}
    public record Line(String key,String speaker,String event,String words,String delivery,int duration,
                       List<Phone> phones,List<Rest> rests){
        public int ticks(){return (duration+49)/50;}
        public boolean active(int ms){return ms>=0 && ms<duration;}
        public Mouth mouth(int ms){
            if(!active(ms))return Mouth.CLOSED;
            for(var rest:rests)if(ms>=rest.from && ms<rest.until)return Mouth.CLOSED;
            for(int i=0;i<phones.size();i++){
                var p=phones.get(i);
                if(ms<p.from)break;
                if(ms>=p.until)continue;
                Mouth key=p.at(ms);
                if(p.pose==Shape.REST || p.pose==Shape.PRESS)return key;
                int edge=Math.min(42,(p.until-p.from)/3);
                if(ms-p.from<edge){
                    Mouth before=i==0?Mouth.CLOSED:phones.get(i-1).at(p.from);
                    return before.interpolate(key,smooth((ms-p.from)/(float)edge));
                }
                int left=p.until-ms;
                if(left<edge){
                    Shape next=i+1==phones.size()?Shape.REST:phones.get(i+1).pose;
                    if(next==Shape.REST || next==Shape.PRESS)
                        return Mouth.key(next).interpolate(key,smooth(left/(float)edge));
                }
                return key;
            }
            return Mouth.CLOSED;
        }
        private static float smooth(float t){return t*t*(3-2*t);}
    }
    public static @Nullable Line get(String key){return BANK.get(key);}
    public static Map<String,Line> all(){return BANK;}
    private static final Map<String,Line> BANK=read();
    private static Map<String,Line> read(){
        try(var stream=Speech.class.getResourceAsStream("/assets/wildercord/performances.json")){
            if(stream==null)return Map.of();
            var root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            if(root.get("clock").getAsInt()!=100)return Map.of();
            var entries=new LinkedHashMap<String,Line>();
            for(var e:root.getAsJsonObject("lines").entrySet()){
                var a=e.getValue().getAsJsonObject();
                var phones=new ArrayList<Phone>();
                for(var raw:a.getAsJsonArray("phones")){
                    var p=raw.getAsJsonArray();
                    String symbol=p.get(0).getAsString();
                    int t=p.get(1).getAsInt()*10;
                    phones.add(new Phone(symbol,t,t+p.get(2).getAsInt()*10,Shape.forPhone(symbol)));
                }
                var rests=new ArrayList<Rest>();
                for(var raw:a.getAsJsonArray("rests")){
                    var p=raw.getAsJsonArray();
                    rests.add(new Rest(p.get(0).getAsInt()*10,p.get(1).getAsInt()*10));
                }
                entries.put(e.getKey(),new Line(e.getKey(),a.get("speaker").getAsString(),a.get("event").getAsString(),
                    a.get("text").getAsString(),a.get("delivery").getAsString(),a.get("ms").getAsInt(),
                    List.copyOf(phones),List.copyOf(rests)));
            }
            return Collections.unmodifiableMap(entries);
        }catch(IOException | RuntimeException problem){
            System.getLogger("wildercord").log(System.Logger.Level.WARNING,"Missing speech cues",problem);
            return Map.of();
        }
    }
}
