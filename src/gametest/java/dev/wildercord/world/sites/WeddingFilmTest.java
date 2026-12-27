package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.BlueThread;
import static java.lang.Math.*;

/** Keep one continuous server clock, including the pin going back on
 * the lapel. Only the observer moves between cuts. */
public class WeddingFilmTest extends SevenStreetsTest {
    @Override protected boolean peel(){return true;}
    @Override protected int fieldOfView(){return 58;}
    @Override protected void show(){
        client.waitTicks(49);
        roll("vows",490,(i,tick)->{
            double a=tick-BlueThread.start(user());
            double q;
            if(a<52){
                q=a/52;
                angle(tick,x-1.83+1.9*q,15.541-q*.708,z+11.207-1.008*q,x,14.224,z+3.417+1.119*q);
            }else if(a<105){
                q=(a-52)/53;
                angle(tick,x+.432-1.317*q,14.364+.411*q,z+8.271-.544*q,x,14.118,z+5);
            }else if(a<148){
                q=(a-105)/43;
                angle(tick,x-3.117-.604*q,14.916+1.476*q,z+7.717-1.553*q,x,14.119,z+5);
            }else if(a<202){
                q=(a-148)/54;
                angle(tick,x+1.619-1.876*q,16.082-1.617*q,z+9.846-.751*q,x-.139,14.137,z+5);
            }else if(a<266){
                q=(a-202)/64;
                angle(tick,x-1.438+2.667*q,14.111+.698*q,z+8.812+.683*sin(q*PI),x,14.29,z+5);
            }else if(a<315){
                q=(a-266)/49;
                angle(tick,x+1.869-.925*q,14.816-.211*q,z+8.144-.623*q,x+.178,14.353,z+5.241);
            }else if(a<363){
                q=(a-315)/48;
                angle(tick,x-.282+.554*q,14.491-.148*q,z+7.321-.373*q,x,14.39,z+5.096);
            }else if(a<428){
                q=(a-363)/65;
                angle(tick,x+2.442-1.847*q,14.682+1.941*q,z+9.214+.743*q,x,14.375,z+5);
            }else{
                q=(a-428)/62;
                angle(tick,x-.938+.824*q,14.322+.305*q,z+10.457-1.935*q,x,14.581-.41*q,z+5.392);
            }
        });
        client.waitTicks(26);
    }
}
