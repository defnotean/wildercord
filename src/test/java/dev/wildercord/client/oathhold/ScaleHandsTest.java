package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.CuffStep;
import dev.wildercord.world.sites.oathhold.Mummer;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScaleHandsTest {
    @Test void theScaleStaysInHerFingersForBothHeightsAndEveryPhaseOfTheDance(){
        double[] lo={30,30},hi={0,0};
        double speed=0;
        for(int place:new int[]{2,3})for(float size:new float[]{.91F,1,1.13F})
            for(int start=0;start<720;start+=19){
                var part=Mummer.of(-1,place);
                Vector3f previous=null;
                for(int i=-2;i<=94;i++){
                    double at=start+i*.5;
                    int mark=(start<<4)|8|((place==2)==(i<44)?4:0);
                    var p=MasquePose.at(part,at,place==2?-90:90,size,mark,0,null,0,0,1);
                    if(i>=38 && i<=50 && CuffStep.holding(mark)){
                        var a=p.gold();
                        var b=CuffStep.scale(part);
                        assertTrue(a.distance((float)b.x,(float)b.y,(float)b.z)<.00001);
                    }
                    var spine=p.joints().get("body");
                    for(int s:new int[]{1,-1}){
                        var socket=spine.transform(new Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                        double reach=s<0?CuffStep.reach(mark,at):0;
                        var wrist=p.palm(s).add(.782F*s,(float)(.526*reach),(float)(.281+.525*reach));
                        double len=wrist.distance(socket);
                        int u=s<0?0:1;lo[u]=Math.min(lo[u],len);hi[u]=Math.max(hi[u],len);
                        if(s<0){
                            if(previous!=null)speed=Math.max(speed,previous.distance(wrist));
                            previous=wrist;
                        }
                    }
                }
            }
        String why="arm length "+lo[0]+".."+hi[0]+" high "+lo[1]+".."+hi[1]+" speed "+speed;
        assertTrue(hi[0]<=8.761 && hi[1]<=8.761 && lo[0]>=1.449 && lo[1]>=1.449 && speed<.67,why);
    }
}
