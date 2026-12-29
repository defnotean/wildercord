package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.SillFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

/** Repeated trades share a silhouette, with small local differences
 * in fabric, the side of the clasp and the flowers worked into a hat. */
final class WindowDress {
    private WindowDress(){}
    private static final int[] CLOTH={
        0xab1c2b,0x910833,0x185b37,0x76302b,0x097374,0x163398,0x155386,0x710b6c,0x532470,
        0x233ca9,0xb5212e,0xa60835,0x193967,0x146645,0x113798};
    private static final int[] HEM={
        0xffbc4a,0xee2754,0x77bf48,0xe48143,0x35cbaf,0x3a8ef7,0x37a7be,0xda469c,0xa858ce,
        0x737eff,0xf2b48c,0xfa394b,0xb21b34,0x9ccc52,0xd5323c};
    static final int WALNUT=0x552131,SADDLE=0x9b4d2d,LINEN=0xffdfab,JADE=0x42b964,STRAW=0xe79a36;
    static int cloth(SillFolk f){
        int c=CLOTH[f.job().ordinal()];
        return switch((f.id()+f.shop().seed())%3){
            case 0->brighten(c,22);
            case 1->tone(c,215);
            default->c;
        };
    }
    static int trim(SillFolk f){return HEM[f.job().ordinal()];}
    static void wear(FairPaint d,LampHands h,SillFolk f,int k){
        if(f.buyer()){
            d.push(0,11.4+h.lift(),0).rotate(h.spine()).scale(-1,1,1);
            ErrandBasket.pack(d,h,f,cloth(f),k);
            d.pop();
        }
        if(h.expression()==null)return;
        var top=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
        h.expression().draw(d,f,h.t(),k);
        d.pop();
    }

    static void flower(FairPaint d,int color,int k){
        if(k==0){d.box(0,0,0,2.726,2.324,2.133,color);return;}
        for(int j=0;j<5;j++){
            d.push(0,0,0).lean(j*2*PI/5);
            d.push(0,.897,0).tip(.472);
            d.box(.043,0,0,1.346,1.779,1.038,j%2==0?color:brighten(color,57));
            d.pop();d.pop();
        }
        d.push(0,0,-.68).lean(.51);d.box(0,0,0,1.226,1.213,1.043,GOLD);d.pop();
    }
}
