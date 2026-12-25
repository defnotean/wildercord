package dev.wildercord.client.monster;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.monster.GiantRules.Bramble;
import dev.wildercord.monster.GiantArts;
import dev.wildercord.monster.GiantRules.Kind;
import dev.wildercord.monster.GiantRules.Matriarch;
import dev.wildercord.monster.Gloomstalker;
import dev.wildercord.monster.MonsterRules;
import dev.wildercord.monster.MonsterVariantRules;
import dev.wildercord.monster.WildMonster;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** The roaming giants still share a registered species with small wildlife.
 * Only the giant flag selects these three independent skeletons. */
final class GiantRenderer<T extends WildMonster> extends EncounterRenderer<T> {
    private final BeastRig pride=new BeastRig("giant_matriarch");
    private final BeastRig crucible=new BeastRig("giant_colossus");

    GiantRenderer(EntityRendererProvider.Context context) {
        super(context,"giant_elder",1.5F,1.4F);
    }

    @Override protected void animate(T entity,View state,float partial) {
        boolean cat=entity instanceof Gloomstalker;
        boolean ash=entity.variant()==MonsterVariantRules.Variant.ASH;
        boolean roused=entity.giantRoused();
        float t=Math.max(0,entity.giantSince(partial)-1);
        int move=entity.giantMove(),tell=entity.giantTell();
        float fire=roused?1:.69F;
        if(cat) {
            state.model=pride;
            state.scale=1.03F;
            state.opacity=MonsterRules.opacity(entity.pose(WildMonster.VEILED,partial));
            state.gaze=1;
            fire-=.18F;
        } else if(ash) {
            state.model=crucible;
            state.scale=1.64F;
        }
        state.glow=Math.min(1,fire+.13F*Mth.sin(state.ageInTicks*(ash?.24F:.09F))
            +(tell>0?.36F*Mth.clamp(t/tell,0,1):0));
        if(move<=0)return;
        var art=GiantArts.of(cat?Kind.MATRIARCH:ash?Kind.COLOSSUS:Kind.ELDER,move,roused);
        if(art!=null){
            state.action=BeastRig.beat(art,t+1);
            return;
        }
        boolean other=entity.pose(WildMonster.ALT,partial)>.49F;
        int id=move;
        if(cat) {
            if(other && move==Matriarch.SWIPES)id=26;
            if(!other && move==Matriarch.TAIL)id=27;
            if(other && move==Matriarch.BREATH)id=28;
        } else if(other && move==Bramble.SWEEP)id=28;
        float w=Mth.clamp(t/3,0,1);
        float at=BedrockGeoRig.strikeTime(t,Math.max(1,tell));
        if(cat) {
            switch(move) {
                case Matriarch.POUNCE -> {
                    if(t>=tell)at=1+.17F*(t-tell)/Matriarch.POUNCE_LEAP;
                }
                case Matriarch.VANISH -> {
                    if(t>=tell){at=1;w=.28F;state.walking=true;}
                }
                case Matriarch.LUNGE -> {
                    if(t>=tell)at=1+.052F*Mth.sin(t*.91F);
                }
                case Matriarch.BREATH -> {
                    if(t>=tell)at=1+(t-tell)/20;
                }
                case Matriarch.HOWL,Matriarch.ICICLES -> {
                    if(t>=tell)at=1+.09F*Mth.sin((t-tell)*.58F);
                }
                case Matriarch.SPRAWL,Matriarch.ROAR -> at=Math.min(1,t/5)+.047F*Mth.sin(t*.7F);
            }
        } else {
            switch(move) {
                case Bramble.ROAR,Bramble.STUCK,Bramble.STUMBLE,Bramble.CLUTCH -> {
                    at=Math.min(1,t/6)+.048F*Mth.sin(t*(move==Bramble.CLUTCH?.63F:.34F));
                }
                case Bramble.ROOTS -> {
                    if(t>=tell)at=1+.048F*Mth.sin(t*.53F);
                }
                case Bramble.SWEEP -> at=BedrockGeoRig.strikeTime(t,tell+Bramble.SWEEP_SWING/2);
            }
        }
        state.action=new BeastRig.Action("m"+id,at,w);
    }
}
