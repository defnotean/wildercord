package dev.wildercord.world.sites.oathhold;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.CivicRoads.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.CITY_WATCHMAN;

/** One public crossing after the midnight meal. The patrol is a sixth
 * street out of a particular post. It uses the same feet, priority,
 * obstruction handling and return path as a guard's other rounds. */
final class NightRound {
    static final int ROAD=7; // 6 is already an outing to a market stall
    private static final int MARIGOLD=pack(-62,1,658);
    private final int post;
    final Walk path;
    private NightRound(int post,Walk path){
        this.post=post;
        this.path=path;
    }
    private static final Map<Integer,NightRound> SHEET=read();
    static int size(){return SHEET.size();}
    static @Nullable NightRound forPost(@Nullable Home home){
        return home!=null && home.role.equals("watchman")?SHEET.get(home.post):null;
    }
    private static Map<Integer,NightRound> read(){
        try(var stream=NightRound.class.getResourceAsStream("/wildercord/oathhold/night-watch.txt")){
            if(stream==null)return Map.of();
            return parse(new BufferedReader(new InputStreamReader(stream,StandardCharsets.US_ASCII)));
        }catch(IOException | IllegalArgumentException ex){
            com.mojang.logging.LogUtils.getLogger().warn("Retaining ordinary watch routes. Cannot open patrol sheet",ex);
            return Map.of();
        }
    }
    static Map<Integer,NightRound> parse(BufferedReader lines)throws IOException{
        var rounds=new HashMap<Integer,NightRound>();
        var taken=new HashSet<Integer>();
        for(String line;(line=lines.readLine())!=null;){
            if(line.startsWith("#"))continue;
            String[] fields=line.split(" ");
            if(fields.length!=4 || fields[3].length()<21 || fields[3].length()>58)
                throw new IOException("Invalid walk");
            int x=Integer.parseInt(fields[0]),y=Integer.parseInt(fields[1]),z=Integer.parseInt(fields[2]);
            Home home=find(x,y,z,CITY_WATCHMAN);
            if(home==null || floorMod(CityHours.mix(home.post),8)>=3 || rounds.containsKey(home.post))
                throw new IOException("No matching night guard");
            var steps=new ArrayList<BlockPos>();
            var seen=new HashSet<Integer>();
            steps.add(new BlockPos(x,y,z));
            seen.add(home.post);
            for(char direction:fields[3].toCharArray()){
                switch(direction){
                    case 'E'->x++;
                    case 'S'->z++;
                    case 'W'->x--;
                    case 'N'->z--;
                    default->throw new IOException("Unknown turn");
                }
                int p=pack(x,y,z);
                if(p==0 || !seen.add(p))throw new IOException("Outside city or cyclic");
                steps.add(new BlockPos(x,y,z));
            }
            Walk path=new Walk(steps,1,0);
            if(!taken.add(path.end()))throw new IOException("Duplicate crossing");
            rounds.put(home.post,new NightRound(home.post,path));
        }
        return Map.copyOf(rounds);
    }

    /** The caller has already ruled out meals, reserve duty, illness,
     * free time and today off. Allow the return walk in the same gap.
     * Times depend on this person's actual lunch and evening break. */
    record Interval(int out,int check,int back,int end){
        Task during(int phase,Task ordinary){
            if(phase<out || phase>=end)return ordinary;
            return phase<check || phase>=back?WATCH:LANTERN;
        }
    }
    Interval hours(CityHours.Rhythm clock,long sky){
        int salt=clock.salt(sky);
        int meal=clock.lunch()+floorMod(salt,421)-210+clock.length();
        int tea=clock.tea()+floorMod(salt>>>5,697)-348;
        int walk=CivicCommute.walk(path,0,clock.pace())+37;
        int start=meal;
        int end=tea;
        int stop=187+floorMod(salt>>>10,171);
        // Give a short interval to the local duties. A later round
        // leaves the supper window intact even for a tired guard.
        int length=2*walk+stop+200;
        if(end-start<length){
            start=tea+clock.visit();
            end=clock.wakeful()-672;
        }
        int delay=clamp(end-start-length,0,1369);
        int out=start+floorMod(salt>>>9,delay+1);
        int leave=out+200;
        int back=min(leave+walk+stop,end-walk);
        return new Interval(out,leave,back,back+walk);
    }
    Task duty(CityHours.Rhythm clock,long sky,Task ordinary){
        if(!clock.night() || !clock.watch() || clock.free(sky))return ordinary;
        return hours(clock,sky).during(clock.phase(sky),ordinary);
    }

    // Look along the outgoing street first, then down each branch.
    // Turn the head before the shoulders, without turning the feet
    // all the way round or forcing a target during a disturbance.
    void inspect(AlongTheStreet feet,int wait,int seed){
        int end=path.end(),before=path.step(path.last()-1);
        double first=atan2(z(end)-z(before),x(end)-x(before));
        double sweep=clamp((wait-13)*.049,0.,2*PI);
        double yaw=first+sin(sweep)*((seed&1)==0?1.192:-1.192);
        feet.look(cos(yaw),sin(yaw),.142F);
    }

    String words(boolean arrived,boolean rain){
        if(post==MARIGOLD){
            if(!arrived)return "I'm walking the Marigold stalls. People leave things under the benches when the dragon goes by.";
            return rain?"Look under the awning. A child waiting for someone would stand there to keep dry.":
                "Quiet, isn't it? I can still hear that last beat of the drum when I turn the corner.";
        }
        if(rain)return "The paving shines like water tonight. I'll check the crossing before I turn back.";
        if(!arrived)return "I'm due at the crossing. Take the inside if you're walking with me.";
        return switch(floorMod(CityHours.mix(post),3)){
            case 0->"Wait a moment. Sound carries round this corner. I can hear a cart well before I see it.";
            case 1->"Stand here, by the light. I want a good look both ways before I leave.";
            default->"Look how the wheel marks cross. You can tell where to stand even on a quiet night.";
        };
    }
}
