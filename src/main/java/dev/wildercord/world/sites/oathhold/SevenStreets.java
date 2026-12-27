package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.DawnWitness.*;

/** One blue thread, one trim, and seven measures with at most four
 * scoops. A heavier hand changes which fruit June puts on the cake.
 * Save the actual portions, since the two flavor notes come back later. */
public final class SevenStreets {
    private SevenStreets(){}
    public static final int ASKED=1,PRIVATE=2,BLUE=4,WOVEN=8,SCARLET=16,SCALE=32,
        BALANCED=64,BAKER=128,SWANS=256,TREE=512,MARRIED=1024,KEEPSAKE=2048;
    private static final int PEEL=12,BARK=15,HONEY=18,MEASURES=511<<PEEL;
    public static final int LAST=490;
    // Stable guest numbers for save data. The two dancers can come as a
    // pair. The baker and the fruit merchant always save their places.
    private static final List<DawnWitness> STREET=List.of(BALA,JUNE,ARI,ASTER,OMMI,HEDDA,TAL,
        KIT,JO,SEN,CAL,NESSA,LOU,REN,MIRI,YUN,NIM,TOB,ERI,SOREL,PIP,FER,MIN,OSA,BRAM,REI,TAM);

    public static int portions(int bits,int i){
        return (bits>>>switch(i){case 0->PEEL;case 1->BARK;case 2->HONEY;default->throw new IllegalArgumentException();})&7;
    }
    public static int weight(int bits){
        return portions(bits,0)+2*portions(bits,1)+4*portions(bits,2);
    }
    public static int scoops(int bits){
        return portions(bits,0)+portions(bits,1)+portions(bits,2);
    }
    static int weave(int bits,int i){
        if((bits&(ASKED|WOVEN))!=ASKED || i< -1 || i>1)return bits;
        if(i==0)return bits|BLUE;
        if((bits&BLUE)==0)return bits;
        return bits|WOVEN|(i==1?SCARLET:0);
    }
    static int pour(int bits,int i){
        if((bits&(SCALE|BALANCED))!=SCALE || i<0 || i>2)return bits;
        int next=bits+(1<<(PEEL+3*i));
        if(weight(next)==7)return next|BALANCED;
        if(weight(next)>7 || scoops(next)>=4)return bits&~MEASURES;
        return next;
    }
    public static String filling(int bits){
        if(portions(bits,1)>1)return "cinnamon pear";
        if(portions(bits,0)>1)return "candied peel";
        return "orange blossom honey";
    }
    public static String edge(int bits){return (bits&SCARLET)!=0?"scarlet":"gold";}
    /** Give priority to friends whose two stories the player heard, in
     * order of the most recent conversation. If there are fewer than
     * five, the neighbors of the original seven streets fill in. */
    static int letters(VisitorBook book){
        int mask=3;
        var notes=book.notes();
        for(int pass=0;pass<2;pass++){
            for(int j=notes.size()-1;j>=0 && Integer.bitCount(mask)<7;j--){
                String note=notes.get(j);
                if(!note.startsWith("dawn/") || pass==0 && !note.endsWith("=3"))continue;
                for(int k=2;k<STREET.size();k++){
                    if(!note.startsWith("dawn/"+STREET.get(k).name()+"="))continue;
                    int add=k==20 || k==21?3<<20:1<<k;
                    if(Integer.bitCount(mask|add)<=7)mask|=add;
                    break;
                }
            }
        }
        for(int k=2;Integer.bitCount(mask)<7;k++)mask|=1<<k;
        return mask;
    }
    public static List<DawnWitness> guests(int mask){
        var seats=new ArrayList<DawnWitness>(7);
        for(int i=0;i<STREET.size() && seats.size()<7;i++)if((mask&(1<<i))!=0)seats.add(STREET.get(i));
        return List.copyOf(seats);
    }
    static String names(int mask){
        return String.join(", ",guests(mask).stream().map(w->w.name).toList());
    }
    static String vows(int t,boolean alone){
        return switch(t){
            case 2->alone?"Ivo   ·   Seven letters. I promised nobody would come up here till you called.":
                "Ivo   ·   Look at their hands, Vera. See what they're all wearing?";
            case 81->"Vera   ·   A bit of blue. Mum used to tie it round your finger.";
            case 153->"Perrin   ·   I had to get a new one every time I came for a fitting.";
            case 222->"Vera   ·   I moved that pin the last time.";
            case 293->"Perrin   ·   Did you really?";
            case 345->"Vera   ·   Just a little bit. Like this.";
            case 422->alone?"Ivo   ·   They're dancing downstairs. Listen.":"Ivo   ·   Make a little room for the two of them.";
            default->null;
        };
    }
}
