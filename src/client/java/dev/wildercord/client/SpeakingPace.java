package dev.wildercord.client;

import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class SpeakingPace {
    private SpeakingPace(){}
    private static final String[] SPEED={"instant","quick","steady","slow"};
    private static final int[] RATES={0,52,30,16};
    private static final RecentLines RECENT=new RecentLines();
    private static int rate;
    static boolean auto,large;
    public static float textScale(){return large?1.25F:1;}
    private static final java.nio.file.Path FILE=FabricLoader.getInstance().getConfigDir().resolve("wildercord-reading.properties");
    static void load(){
        if(!Files.isRegularFile(FILE))return;
        var p=new Properties();
        try(var in=Files.newInputStream(FILE)){
            p.load(in);
            rate=Math.clamp(Integer.parseInt(p.getProperty("rate","0")),0,3);
            auto=Boolean.parseBoolean(p.getProperty("auto"));
            large=Boolean.parseBoolean(p.getProperty("large"));
        }catch(IOException|IllegalArgumentException ex){
            dev.wildercord.Wildercord.LOGGER.warn("Cannot read local conversation settings",ex);
        }
    }
    static void change(int index){
        switch(index){
            case 0->rate=(rate+1)%SPEED.length;
            case 1->auto=!auto;
            case 2->large=!large;
            default->throw new IllegalArgumentException();
        }
        var p=new Properties();
        p.setProperty("rate",Integer.toString(rate));
        p.setProperty("auto",Boolean.toString(auto));
        p.setProperty("large",Boolean.toString(large));
        try(var out=Files.newOutputStream(FILE)){
            p.store(out,"Local conversation settings");
        }catch(IOException ex){
            dev.wildercord.Wildercord.LOGGER.warn("Cannot save local conversation settings",ex);
        }
    }
    static Component text(String key,Object... args){
        return Component.translatable("talk.wildercord."+key,args);
    }
    static String setting(int index){
        return switch(index){
            case 0->SPEED[rate];
            case 1->auto?"on":"off";
            case 2->large?"large":"normal";
            default->throw new IllegalArgumentException();
        };
    }
    public static void log(Component name,Component words){
        RECENT.text(null,0,name,words);
    }
    public static void log(UUID actor,long start,Component name,Component words){
        RECENT.text(actor,start,name,words);
    }
    public static void heard(Utterance cue,int viewer,Speech.Line line,String speaker){
        RECENT.voice(cue,viewer,line,speaker);
    }
    public static List<Component> recent(){return RECENT.read();}
    static void clear(){RECENT.clear();}
    static int rate(){return RATES[rate];}
    static int[] starts(List<FormattedCharSequence> lines){
        int[] offsets=new int[lines.size()+1];
        for(int i=0;i<lines.size();i++)offsets[i+1]=offsets[i]+length(lines.get(i));
        return offsets;
    }
    static int letters(int ticks){
        return rate==0?Integer.MAX_VALUE:1+Math.max(0,ticks)*RATES[rate]/20;
    }
    static int length(FormattedCharSequence s){
        int[] n={0};
        s.accept((i,style,cp)->{n[0]++;return true;});
        return n[0];
    }
    static FormattedCharSequence first(FormattedCharSequence s,int n){
        return sink->{
            int[] remaining={n};
            return s.accept((i,style,cp)->remaining[0]-->0 && sink.accept(i,style,cp));
        };
    }
}
