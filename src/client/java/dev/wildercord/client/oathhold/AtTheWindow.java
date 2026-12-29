package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.SillFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

import org.joml.Quaternionf;

/** Gestures are in joint space. The reach solver returns the actual
 * wrists to the tools. Seek the counter while working, look up and
 * put a hand free for the customer who comes to the window. */
final class AtTheWindow {
    private AtTheWindow(){}
    private static double nod(SillFolk f,double t,int near){
        if(near==0)return 0;
        double q=f.visit(t)-(f.buyer()?40:11);
        return span(q,0,5,7,13)+.59*span(q,14,18,20,26);
    }
    static double bow(SillFolk f,double t,double work,int near){
        double c=f.workTime(t);
        double bend=switch(f.job()){
            case BREAD->.081+.108*(.5+.5*sin(c*2));
            case TEA->.137+.036*cos(c*2);
            case CLOTH,CASH,FISH->.073-.112*cos(c);
            case IRON->.121+.062*sin(3*c);
            case HORSE,INK->.139+.035*cos(2*c);
            case MUSIC->.116+.031*sin(c*4);
            case PORTER->.159+.02*cos(c);
            case READER,LUNCH->.067;
            case BLOOMS->.069+.032*cos(c);
            case DANCER->-.053;
            case ROWER->.013;
        };
        double see=f.attention(t);
        return work*((1-see)*bend+see*(.046+.132*nod(f,t,near)));
    }
    static Quaternionf spine(LampHands h,SillFolk f){
        double t=h.t(),c=f.workTime(t);
        double a=f.attention(t),g=h.work(),step=h.speed()*sin(h.stride());
        double turn=switch(f.job()){
            case TEA->.122*sin(2*c);
            case CLOTH->-.129+.238*cos(c);
            case IRON->.134*cos(3*c);
            case HORSE->.137+.11*sin(c*2);
            case INK->-.185+.114*cos(c);
            case FISH->.157-.184*sin(c);
            case CASH,MUSIC->.113*sin(c);
            case DANCER->.243*step+.214*sin(c);
            case READER,PORTER->-.094*step;
            case BLOOMS->-.13+.082*step;
            case LUNCH,BREAD->.054*sin(c);
            case ROWER->.174*step;
        };
        double rock=(f.job()==SillFolk.Job.DANCER?.129:.039)*sin(c);
        return new Quaternionf().rotationYXZ((float)(g*(turn*(1-a)+.073*a*cos(.15*t))),
            (float)(-.041-.89*h.bow()),(float)(g*(rock*(1-a)-step*.069)));
    }
    static double gaze(LampHands h,SillFolk f){
        double t=h.t(),a=f.attention(t),c=f.workTime(t);
        double down=switch(f.job()){
            case BREAD,INK,IRON,HORSE->-.227+.077*cos(c);
            case TEA,MUSIC->-.146+.102*sin(c);
            case CLOTH,CASH,FISH->-.086+.235*cos(c);
            case READER,LUNCH->-.046+.081*h.breath();
            case DANCER->.142+.114*cos(c);
            default->.028+.066*sin(c);
        };
        return (down+(f.buyer()?0:.104))*(1-a)+a*(.106-.074*nod(f,t,h.settlement())+.044*sin(t*.24));
    }

    static Vector3f hand(LampHands h,SillFolk f,int side){
        double t=h.t(),c=f.workTime(t);
        double flip=.5+.5*cos(c),a=f.attention(t);
        double lever=.5+.5*sin(c*2);
        double step=h.speed()*sin(h.stride());
        double u=h.size(),lift=h.lift();
        double x=side*4.12,y=20.18/u,z=-7.73/u;
        boolean left=side<0;
        switch(f.job()){
            case BREAD->{x=side*4.41;y=20.03/u;z=-(6.52+2.42*lever)/u;}
            case CLOTH->{
                x=side*(3.68+2.271*flip);
                y+=left?.558*sin(c):.793+5.583*flip;
                z+=left?-.471:.748+1.105*flip;
            }
            case TEA->{
                x=left?-1.67+1.863*sin(c*2):3.681;
                y+=left?3.234+.871*cos(c*4):.317;z+=left?.816*cos(c*2):.221;
            }
            case IRON->{
                x=left?-3.72+1.987*sin(3*c):3.656;
                y+=left?2.031+.714*cos(3*c):.089;z-=left?.514:0;
            }
            case HORSE->{
                x=left?-3.207+1.071*lever:3.827;
                y+=left?1.586+2.445*(1-lever):.173;z+=left?.448:-.041;
            }
            case INK->{
                x=left?-3.115+1.765*sin(2*c):4.898;
                y+=left?1.3+.821*cos(3*c):1.91;z+=left?-2.341:.849;
            }
            case FISH->{
                x=left?-4.324:4.467+1.567*sin(c);
                y+=left?.417*sin(c):1.161+6.035*flip;
                z+=left?1.273:1.011*flip;
            }
            case CASH->{
                x=left?-3.796:2.614+2.747*flip;
                y+=left?.391:5.795*flip;z+=left?-.142:2.982*flip;
            }
            case MUSIC->{
                x=left?-3.62:3.611;
                y+=left?1.653+1.031*sin(c*3):.053;z+=left?1.162*cos(c*3):.128;
            }
            case READER->{x=side*4.29;y=16.22+lift-side*.462+.31*step;z=-6.172;}
            case LUNCH->{x=side*4.81;y=16.078+lift+.285*step;z=-6.485;}
            case BLOOMS->{x=side*3.223+.667;y=16.761+lift+side*.993;z=-6.81+side*.46;}
            case ROWER->{
                x=left?-5.846:6.464;
                y=lift+(left?20.826:13.982+.679*step);
                z=left?-4.075:-1.861+step*4.253;
            }
            case PORTER->{
                x=left?-5.893:4.853;
                y=lift+(left?14.331:17.825+.519*sin(c));
                z=left?-1.853-4.641*step:-6.689;
            }
            case DANCER->{
                x=left?-6.584-3.66*lever:5.763+1.1*sin(c);
                y=lift+(left?14.126+1.858*lever:20.126+3.981*flip);
                z=left?-1.624-step*3.922:-6.474;
            }
        }
        if(!f.buyer() && f.job()!=SillFolk.Job.BREAD)
            y=max(18.37/u,18.621/u+.827*(y-20.18/u));
        boolean full=f.job()==SillFolk.Job.READER || f.job()==SillFolk.Job.LUNCH || f.job()==SillFolk.Job.BLOOMS;
        if(!full){
            double greet=h.settlement()==1?f.call(t):0;
            if(!f.buyer()){
                x+=(side*(4.159+greet*.73)-x)*a;
                y+=((18.637+(left?.32:1.283+2.781*greet))/u-y)*a;
                z+=((-7.179-(left?0:.772*greet))/u-z)*a;
            }else if(f.job()==SillFolk.Job.PORTER || left && f.job()==SillFolk.Job.DANCER){
                y+=a*(left?1.018*greet:2.983*greet);z-=a*1.473;
            }else if(f.job()==SillFolk.Job.ROWER && !left){
                y+=a*(3.316+5.271*greet);z-=a*3.574;
            }
        }else{
            y+=a*1.282;z-=a*.778;
        }
        double travel=1-h.work();
        x+=(side*5.71-x)*travel;
        y+=(lift+15.317-y)*travel;
        z+=(-4.064-z)*travel;
        return new Vector3f((float)x,(float)y,(float)z);
    }

    static void draw(FairPaint d,LampHands h,SillFolk f,Vector3f a,Vector3f b,int k){
        d.preserveFaces();
        WindowDress.wear(d,h,f,k);
        if(h.portrait() || h.work()<=0)return;
        if(f.buyer())ErrandBasket.draw(d,h,f,a,b,k);
        else ShopTools.draw(d,h,f,a,b,k);
    }
}
