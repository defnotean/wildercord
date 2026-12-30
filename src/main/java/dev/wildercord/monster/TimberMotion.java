package dev.wildercord.monster;

import net.minecraft.util.Mth;
import static dev.wildercord.monster.TimbermaulRules.*;

/** Render pose and sound landmarks read the same recording clock. */
public record TimberMotion(String clip,float time,float weight){
    private static float strike(float age,int warning){
        if(!Float.isFinite(age) || age<=0)return 0;
        if(warning<=0)return age/20;
        return age<warning?age/warning:1+(age-warning)/20;
    }

    public static TimberMotion read(int move,int side,int tell,float t,boolean roused){
        if(move==IDLE)return new TimberMotion("idle",0,0);
        var form=Windthrow.of(move,roused);
        if(form!=null)return new TimberMotion(form.clip(t),form.clipTime(t),form.weight(t));
        int clip=move==RAKE && side>0?15:move;
        float at=strike(t,tell);
        float strength=Math.min(1,t*.34F);
        switch(move) {
            case BLUFF -> at=Math.min(1,t/10)+.034F*Mth.sin(t*.52F);
            case RAKE -> at=TimberRake.time(t,tell);
            case CRUSH,HUG -> at=strike(t,tell+(move==HUG?HUG_FALL-1:0));
            case POUNCE -> at=t<tell?Math.min(.78F,.78F*t/Math.max(tell,1)):
                .78F+.31F*Math.min(1,(t-tell)/POUNCE_FLIGHT);
            case DAZED,SPRAWLED,TOPPLED -> {
                at=Math.min(1,t/(move==TOPPLED?5:3))+.054F*Mth.sin(t*.59F);
                int duration=move==DAZED?DAZED_TICKS:move==SPRAWLED?SPRAWLED_TICKS:TOPPLED_TICKS;
                strength*=Mth.clamp((duration-t)/6,0,1);
            }
            case CHARGE -> {
                if(t>=tell) {
                    at=1;
                    strength=.39F;
                }
            }
            case DIG -> {if(t>=tell) at=.84F+.17F*Mth.cos((t-tell)*1.26F);}
            case PINNED -> at=.98F+.184F*Mth.sin((t+3.75F)*Mth.TWO_PI/HUG_MAUL_EVERY);
            case ROAR -> {
                at=Math.min(1,t/Math.max(1,tell))+.062F*Mth.sin(t*1.64F);
                strength*=Mth.clamp((ROAR_TICKS-t)/8,0,1);
            }
        }
        return new TimberMotion("m"+clip,at,strength);
    }
}
