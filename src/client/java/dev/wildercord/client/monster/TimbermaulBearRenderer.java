package dev.wildercord.client.monster;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.monster.TimbermaulBear;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import static dev.wildercord.monster.TimbermaulRules.*;

/** Timbermaul pitches about the hind legs and opens the left or
 * right shoulder independently. Long poses hold their planted contact. */
public final class TimbermaulBearRenderer extends EncounterRenderer<TimbermaulBear> {
    public TimbermaulBearRenderer(EntityRendererProvider.Context context) {
        super(context,"timbermaul_bear",.884F,1.46F);
    }

    @Override protected void animate(TimbermaulBear e,View s,float partial) {
        int move=e.move(),tell=e.tell();
        float t=e.since(partial);
        s.gaze=(e.roused()?.92F:.69F)+Mth.cos(t*.22F)*.079F;
        s.glow=.42F+.15F*Mth.sin(s.ageInTicks*.1F);
        if(move==IDLE)return;
        int clip=move==RAKE && e.side()>0?15:move;
        float at=BedrockGeoRig.strikeTime(t,tell);
        float strength=Math.min(1,t*.34F);
        switch(move) {
            case BLUFF -> at=Math.min(1,t/10)+.034F*Mth.sin(t*.52F);
            case RAKE -> at=BedrockGeoRig.strikeTime(t,tell+RAKE_SWEEP/2);
            case CRUSH,HUG -> at=BedrockGeoRig.strikeTime(t,tell+(move==HUG?HUG_FALL-1:0));
            case POUNCE -> at=t<tell?Math.min(.78F,.78F*t/Math.max(tell,1)):
                .78F+.31F*Math.min(1,(t-tell)/POUNCE_FLIGHT);
            case DAZED,SPRAWLED,TOPPLED -> {
                at=Math.min(1,t/(move==TOPPLED?5:3))+.054F*Mth.sin(t*.59F);
                if(move==DAZED)s.roll=6*Mth.sin(t*.78F);
                int duration=move==DAZED?DAZED_TICKS:move==SPRAWLED?SPRAWLED_TICKS:TOPPLED_TICKS;
                strength*=Mth.clamp((duration-t)/6,0,1);
            }
            case CHARGE -> {
                if(t>=tell) {
                    at=1;
                    s.walking=true;
                    strength=.39F;
                }
            }
            case DIG -> {if(t>=tell) at=.84F+.17F*Mth.cos((t-tell)*1.26F);}
            case PINNED -> at=.98F+.184F*Mth.sin((t+3.75F)*Mth.TWO_PI/HUG_MAUL_EVERY);
            case ROAR -> {
                at=Math.min(1,t/Math.max(1,tell))+.062F*Mth.sin(t*1.64F);
                strength*=Mth.clamp((ROAR_TICKS-t)/8,0,1);
                s.glow+=.37F*strength;
            }
        }
        s.action=new BeastRig.Action("m"+clip,at,strength);
    }
}
