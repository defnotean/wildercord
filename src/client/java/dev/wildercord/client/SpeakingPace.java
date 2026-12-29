package dev.wildercord.client;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class SpeakingPace {
    private SpeakingPace(){}
    private static final String[] SPEED={"instant","quick","steady","slow"};
    private static final int[] RATES={0,52,30,16};
    private static final ArrayDeque<Component> RECENT=new ArrayDeque<>();
    private static int rate;
    static boolean auto,large;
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
        if(RECENT.size()>=24)RECENT.removeFirst();
        RECENT.addLast(name.copy().withStyle(net.minecraft.ChatFormatting.GOLD).append(Component.literal("   "))
            .append(words.copy().withStyle(net.minecraft.ChatFormatting.WHITE)));
    }
    static List<Component> recent(){return List.copyOf(RECENT);}
    static void clear(){RECENT.clear();}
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
