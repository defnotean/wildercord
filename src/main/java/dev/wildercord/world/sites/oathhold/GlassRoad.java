package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import static dev.wildercord.lore.Keepsake.*;
import java.util.List;

/** Each hall can be home to either of two schools. A witness in
 * either one or a keepsake from the same road kindles its lamp. */
public enum GlassRoad {
    KILN(0,"Forge Dojo","Kiln",0xf16a31,
        "The lampwright's first page is almost burnt through. Under her thumbprint I can make out a girl blowing glass with a straw.",
        "I broke all the good cups before my daughter was born. I wanted to be the first person to teach her that a thing can break and still be beautiful.",
        EMBER,CRIMSON,BELLOWS,CUP,GAUNTLET,ANTLERS),
    PASS(1,"Wind Gate","Pass",0x79d8f6,
        "A ribbon sewn to a map of the pass. Someone has marked the uphill turns with musical notes.",
        "My little Nell could walk all the way up the pass when I sang. I lost my breath in the thin air so she taught herself to sing the high bits.",
        GALE,THUNDER,RODS,FORKS,FAN,FLUTE),
    QUARRY(2,"Quarry Hall","Quarry",0xf1b74d,
        "The pressed pansy on this page has turned the colour of iron. There is a drawing of an enormous hand.",
        "A quarryman let her ride home on his shoulders. She spent the whole walk asking him what he'd seen from so high up. That evening I caught her on the roof.",
        STONE,IRON,WHORL,BOOT,SHIELD,KEY),
    FALLS(3,"Waterfall Shrine","Falls",0x32cfdb,
        "Pale water rings. A brass pin has been pushed through a drawing of the falls.",
        "We held a tumbler up to the falls. A single bubble in the bottom showed me every drop of water the wrong way up. Nell saw the river running home.",
        RIME,TIDE,SKIFF,HORN,BELL,QUILL),
    ROOTS(4,"Root Temple","Roots",0x7ee591,
        "A bank of ash trees has grown out of a green stain. Two girls in work aprons are arguing underneath.",
        "She wanted the furnace. I wanted her to see the world. We were so busy telling one another what to do we missed the whole summer.",
        VERDANT,VENOM,TORC,PAW,CANTEEN,FIREFLIES),
    DIAL(5,"Sundial Court","Dial",0xffd575,
        "The shadow on the dial points to a little ink sun. The rim of the sun has been rubbed thin.",
        "I left my shop key on her pillow. The river was over the quay by then. She had made six lamps for the boats. There was a last bit of sunlight left in the pan.",
        DUNE,HOURGLASS,DIVIDER,LEDGER,MITT,MILEPOST),
    SKY(6,"Star Terrace","Stars",0x9a9eff,
        "A thumbnail of yellow glass. Six stars are moving upriver. One is still at the workshop door.",
        "I blew a seventh pane. It looked like the eye of an owl. For the first time in my life I had no idea what to make next. I picked up my coat and went out.",
        STARLIT,DAWN,LANTERN,MASK,PORCELAIN,ECLIPSE),
    CHOIR(7,"Resonance Chamber","Choir",0xd28bff,
        "A letter folded into a bird. It was addressed to the woman at the furnace. The ink is only a week old.",
        "Nell, I followed your voice all the way down the pass. I can hear those high notes from here. Leave the little door open for me this time.",
        HOLLOW,ECHO,SPOOL,COLLAR,CRESCENT);

    public final int slot,bit,colour;
    public final String title,sign,intro,letter,schools;
    public final List<Keepsake> tokens;
    GlassRoad(int slot,String title,String sign,int colour,String intro,String letter,Keepsake... tokens){
        this.slot=slot;bit=1<<slot;this.title=title;this.sign=sign;this.colour=colour;
        this.intro=intro;this.letter=letter;this.tokens=List.of(tokens);
        schools=label(tokens[0])+" and "+label(tokens[1]);
    }
    private static String label(Keepsake k){return Character.toUpperCase(k.id.charAt(0))+k.id.substring(1);}
    public static final List<GlassRoad> ROUTES=List.of(values());
    public static GlassRoad school(String id){
        for(var path:ROUTES)for(int k=0;k<2;k++)if(id.equals(path.tokens.get(k).id))return path;
        return null;
    }
    public static int proof(long record){
        int bits=0;
        for(var path:ROUTES)for(var gift:path.tokens)if(gift.earned(record)){bits|=path.bit;break;}
        return bits;
    }
    public static int repair(int count,int life){
        if(count<2 || life<=0)return 0;
        return Math.max(1,life*(count>=8?5:Math.min(3,count/2))/10);
    }
}
