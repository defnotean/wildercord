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
    // Actual sleeve sockets in the two cuts of each trade. Keep these
    // in model units so the spine, forearm and held article agree.
    static float shoulder(SillFolk f){
        return switch(f.job()){
            case BREAD->7.93F;
            case CLOTH->3.84F;
            case TEA->4.43F;
            case IRON->8.21F;
            case HORSE->4.37F;
            case INK->4.26F;
            case FISH->4.54F;
            case CASH->5.84F;
            case MUSIC->4.08F;
            case READER->3.83F;
            case LUNCH->3.74F;
            case DANCER->3.71F;
            case ROWER->6.83F;
            case BLOOMS->4.18F;
            case PORTER->3.92F;
        };
    }
    static double handSize(SillFolk f){
        return switch(f.job()){
            case BREAD,IRON,ROWER->1.38;
            case INK,CASH,FISH->1.12;
            case CLOTH,DANCER,READER,LUNCH,BLOOMS->.93;
            default->1;
        };
    }

    private static double nod(SillFolk f,double t,int near){
        if(near==0)return 0;
        double q=f.visit(t)-(f.buyer()?40:11);
        return span(q,0,5,7,13)+.59*span(q,14,18,20,26);
    }
    static double bow(SillFolk f,double t,double work,int near){
        double c=f.workTime(t);
        double bend=switch(f.job()){
            case BREAD->.035+.073*(.5+.5*sin(c*2));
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

    static double sit(SillFolk f,double work,double speed){
        if(f.job()!=SillFolk.Job.HORSE || f.buyer())return 0;
        double v=clamp((.681-speed)/.634,0.,1.)*work;
        return v*v*(3-2*v);
    }
    static void step(java.util.Map<String,Quaternionf> pose,LampHands h,SillFolk f,int s){
        if(h.portrait()){
            dev.wildercord.aura.world.FencerFit.plant(pose,h.lift(),s,2.07F,s*2.513F,0,s*.43F,0);
            return;
        }
        double c=f.workTime(h.t()),weight=h.work();
        double wave=h.stride()+(s==1?0:PI);
        double shift=sin(wave)*h.speed(),rise=max(0,shift);
        double x=2.86+.462*h.bow();
        double lead=cos(wave)*h.speed()*5.611;
        double fan=f.attention(h.t());
        if(f.job()==SillFolk.Job.DANCER){
            double lean=(.546+.439*sin(c))*(1-fan)*weight;
            lead+=s*2.196*lean;
            if(s>0){
                rise+=.893*lean*(1-h.speed());
                x+=2.904*lean;
            }
            pose.put("hem",new Quaternionf().rotationYXZ((float)(.187*shift+.25*lean),
                (float)(.031+.048*h.speed()),(float)(.108*lean)));
        }else if(!f.buyer()){
            double tempo=f.job()==SillFolk.Job.BREAD?2:1;
            x+=.324;
            if(f.job()==SillFolk.Job.BREAD || f.job()==SillFolk.Job.IRON){
                x+=1.1*(1-h.speed());
                // A work apron hangs from its sash while the shoulders bend.
                if(s==1)pose.put("hem",h.spine().conjugate().rotateX(.09F+.18F*(float)h.speed()));
            }
            lead+=s*(.762+.716*weight*(1-fan)*sin(c*tempo));
        }
        double seat=sit(f,h.work(),h.speed());
        if(seat>0){
            lead+=(-5.698+s*.978-lead)*seat;
            x+=(3.897-x)*seat;
            rise*=1-seat;
            if(s>0){
                // The apron falls over the knees. Its bottom hangs vertically
                // while the upper panel follows the thighs, not the waist.
                var apron=h.spine().conjugate().rotateX((float)toRadians(96));
                pose.put("shavings",new Quaternionf().slerp(apron,(float)seat));
                pose.put("turn_under",new Quaternionf().rotateX((float)(toRadians(-84)*seat)));
            }
        }
        // Shorter turning steps carry a long hem. The skirt follows the
        // supporting hip rather than the leg swinging out in front.
        switch(f.job()){
            case CLOTH,CASH,TEA,INK,BLOOMS,READER,DANCER->{
                x*=.894;
                rise*=f.job()==SillFolk.Job.DANCER?.687:.393;
                lead*=f.job()==SillFolk.Job.READER?.79:.509;
                if(f.job()!=SillFolk.Job.DANCER && s==1)
                    pose.put("hem",new Quaternionf().rotationYXZ((float)(.105*shift),
                        (float)(.078+.89*h.bow()+.106*h.speed()),(float)(-.074*h.speed()*cos(wave-.417))));
            }
            case MUSIC->rise*=.593;
            default->{}
        }
        dev.wildercord.aura.world.FencerFit.plant(pose,h.lift(),s,2.07F,(float)(s*x),
            (float)(rise*3.379),(float)lead,(float)(rise*25));
    }
    static Vector3f hand(LampHands h,SillFolk f,int side){
        if(SilkLine.busy(h))return SilkLine.pose(h).hand(h,side);
        // Tools use counter coordinates, facing the observer.
        side=-side;
        double t=h.t(),c=f.workTime(t);
        double flip=.5+.5*cos(c),a=f.attention(t);
        double lever=.5+.5*sin(c*2);
        double step=h.speed()*sin(h.stride());
        double u=h.size(),lift=h.lift();
        double x=side*4.12,y=20.18/u,z=-7.73/u;
        boolean left=side<0;
        switch(f.job()){
            case BREAD->{x=side*4.99;y=19.532/u;z=-(6.61+2.09*lever)/u;}
            case CLOTH->{
                x=side*(4.812+2.459*flip);
                y+=left?.558*sin(c):1.321+6.219*flip;
                z+=left?-.153:.834+1.686*flip;
            }
            case TEA->{
                x=left?-1.67+1.863*sin(c*2):3.681;
                y+=left?3.234+.871*cos(c*4):.317;z+=left?.816*cos(c*2):.221;
            }
            case IRON->{
                x=left?-3.47+1.649*sin(3*c):5.797;
                y+=left?2.031+.714*cos(3*c):.089;z-=left?.514:0;
            }
            case HORSE->{
                x=left?-2.172+1.806*lever:5.772;
                y=lift+(left?21.181+1.539*(1-lever):20.269+.29*sin(c));
                z=left?-7.312+.552*cos(c):-6.481;
            }
            case INK->{
                x=left?-2.119+1.556*sin(2*c):7.087;
                y+=left?1.3+.821*cos(3*c):1.91;z+=left?-2.341:.849;
            }
            case FISH->{
                x=left?-5.91:7.568+.871*sin(c);
                y+=left?.417*sin(c):1.161+6.035*flip;
                z+=left?1.273:1.011*flip;
            }
            case CASH->{
                x=left?-4.521:5.617+2.445*flip;
                y+=left?.391:1.334+5.971*flip;z+=left?-.142:2.982*flip;
            }
            case MUSIC->{
                x=left?-2.241:7.398;
                y+=left?1.653+1.031*sin(c*3):.053;z+=left?1.162*cos(c*3):.128;
            }
            case READER->{x=side*4.29;y=16.22+lift-side*.462+.31*step;z=-6.172;}
            case LUNCH->{x=side*4.81;y=16.078+lift+.285*step;z=-6.485;}
            case BLOOMS->{x=side*3.223+1.251;y=15.743+lift+side*.993;z=-6.81+side*.46;}
            case ROWER->{
                x=left?-5.846:6.464;
                y=lift+(left?20.826:13.982+.679*step);
                z=left?-4.075:-1.861+step*4.253;
            }
            case PORTER->{
                x=left?-5.893:7.154;
                y=lift+(left?14.331:19.81+3.48*flip);
                z=left?-1.853-4.641*step:-6.689;
            }
            case DANCER->{
                x=left?-7.384-5.66*lever:8.213+1.284*sin(c);
                y=lift+(left?14.126+3.515*lever:21.126+3.981*flip);
                z=left?-1.624-step*3.922:-6.474;
            }
        }
        if(!f.buyer() && f.job()!=SillFolk.Job.BREAD)
            y=max(17.656/u,17.826/u+.842*(y-20.18/u));
        boolean full=f.job()==SillFolk.Job.READER || f.job()==SillFolk.Job.LUNCH || f.job()==SillFolk.Job.BLOOMS;
        if(!full){
            double greet=h.settlement()==1?f.call(t):0;
            if(!f.buyer()){
                x+=(side*(4.159+greet*.73)-x)*a;
                double level=f.job()==SillFolk.Job.HORSE?lift+19.263:18.637/u;
                y+=(level+(left?.32:1.283+2.781*greet)/u-y)*a;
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
        return new Vector3f((float)-x,(float)y,(float)z);
    }

    static void draw(FairPaint d,LampHands h,SillFolk f,Vector3f a,Vector3f b,int k){
        d.preserveFaces();
        WindowDress.wear(d,h,f,k);
        if(!h.portrait() && sit(f,h.work(),h.speed())>0)WindowDress.stool(d,k);
        if(SilkLine.busy(h)){SilkLine.pose(h).draw(d,h,a,b,k);return;}
        if(h.portrait() || h.work()<=0)return;
        var left=new Vector3f(-b.x,b.y,b.z);
        var right=new Vector3f(-a.x,a.y,a.z);
        d.push(0,0,0).scale(-1,1,1);
        if(f.buyer())ErrandBasket.draw(d,h,f,left,right,k);
        else ShopTools.draw(d,h,f,left,right,k);
        if(h.expression()!=null && k>0){
            fingers(d,h,f,left,false);
            fingers(d,h,f,right,true);
        }
        d.pop();
    }

    private static void fingers(FairPaint d,LampHands h,SillFolk f,Vector3f wrist,boolean right){
        var face=h.expression();
        int s=right?1:-1;
        double c=f.workTime(h.t());
        boolean pinch=right && switch(f.job()){
            case CASH,CLOTH,FISH,IRON,PORTER->true;
            default->false;
        };
        boolean extend=!right && f.job()==SillFolk.Job.DANCER;
        boolean heavy=f.job()==SillFolk.Job.BREAD || f.job()==SillFolk.Job.IRON;
        double roll=extend?-.742+.101*cos(c):pinch?.312+.17*sin(c):.081*cos(c*2);
        double curl=extend?.1:pinch?.566:.939;
        if(!f.buyer())curl+=h.work()*f.call(h.t())*(.173-curl);
        d.push(wrist.x,wrist.y,wrist.z).lean(s*roll).scale(handSize(f)*(heavy?.543:.613));
        if(pinch){
            d.push(-.956,.558,-1.373).lean(.339);
            d.box(.009,.794,-.15,.751,1.816,.916,face.palm());
            d.box(.027,1.778,-.071,.786,.44,.771,face.crease());
            d.pop();
        }
        if(!pinch || f.job()!=SillFolk.Job.CLOTH){
            d.push(-s*1.171,.654,-1.127).lean(-s*.472);
            d.box(0,0,0,1.369,1.666,1.479,face.palm());
            d.box(.12*s,-.564,-.713,.979,.734,.628,face.crease());
            d.pop();
        }
        for(int i=pinch?1:0;i<4;i++){
            double end=extend?1.383:heavy?.288:.092;
            double sway=(i-1.319)*(extend?.29:.047);
            double y=.531-.131*abs(1-i);
            d.push((i-1.426)*s*(heavy?.91:.771),y,-(heavy?2.084:1.601))
                .lean(s*sway).tip(curl*.621);
            double w=(heavy?.903:.739)-.027*i;
            d.box(0,-.412,0,w,1.474+end,.98,face.palm());
            d.push(0,-1.006-end*.466,0).tip(-1.477*curl);
            d.box(0,-.414,0,w*.962,1.147,.88,face.palm());
            d.box(.095*s,-.394,-.431,w*.629,.638,.115,face.crease());
            d.pop();d.pop();
        }
        d.pop();
    }
}
