package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.LandingTurn;
import dev.wildercord.world.sites.oathhold.BowlRoad;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;
import static java.lang.Math.*;

/** An answering hand stays under the tray. One thumb plays the knock,
 * leaving the fingers wrapped around the long edge. A speaking runner
 * can incline their head without dragging either hand off its handle. */
record LandingHands(long cue,int seam,@Nullable SpeakingPose acting){
    static @Nullable LandingHands look(OathholdCitizen actor,float yaw){
        if(!LandingTurn.on(actor.runner()))return null;
        return new LandingHands(actor.chorusTime(),LandingTurn.seam(actor),
            StreetVoices.pose(actor,yaw,actor.runner().number()));
    }
    double age(double t){return t-at(cue);}
    private double attention(double t){
        double x=age(t);
        return role(cue)==PAUSE?clamp(x/7,0,1):role(cue)==0?0:
            clamp(min(x/6,(57-x)/22),0,1);
    }
    double thumb(double t){return knock(cue)?tap(age(t)):0;}
    private boolean listening(){return role(cue)==LISTEN || role(cue)==RECEIVE;}
    Quaternionf spine(RelayHands h,Quaternionf body){
        double listen=attention(h.t())*(listening()?1:-.42);
        body.rotateX((float)(-.048*listen));
        if(acting!=null)body.slerp(acting.spine(new Quaternionf(body)),.43F);
        return body;
    }
    Quaternionf head(RelayHands h,Quaternionf idle){
        double x=age(h.t()),k=attention(h.t());
        double reply=k*(listening()?-.117*cos((x-8)*.164):.053);
        double glance=sin(h.leg().number()*3.11)*.103*k;
        idle.rotateZ((float)glance).rotateX((float)(reply-.081*thumb(h.t())));
        return acting==null?idle:acting.head(idle);
    }
    StreetFace face(RelayHands h,int palette){
        int seat=h.leg().number();
        double k=attention(h.t());
        double shy=seat==21 && seam==0?.32:0;
        double warm=switch(seat){case 22->.41;case 23->.136;case 24->.237;case 25->.086;default->.163;};
        boolean settled=seam==MINT || seam==WOOD;
        if(acting!=null){
            double relief=settled?acting.cue()*.31:0;
            return new StreetFace(palette&3,palette>>>8&3,acting.mouth(),
                acting.joy()+warm*.39+relief,acting.worry()+shy,acting.anger(),acting.tired(),
                acting.aside(),acting.down()-.13*shy,acting.nod(),.51);
        }
        return new StreetFace(palette&3,palette>>>8&3,Speech.Mouth.CLOSED,
            warm+(settled?.25:0)+k*.086,shy,0,.045,.12*sin(h.t()*.093+seat),
            -.17-.37*h.stretch()-.083*thumb(h.t()),0,.46);
    }

    void wear(FairPaint d,RelayHands h,Map<String,Quaternionf> links,int palette,int lod){
        var skin=face(h,palette);
        var chest=links.get("body");
        var neck=chest.transform(new Vector3f(0,11.01F,0));
        d.push(0,0,0).scale(h.size()/16);
        d.faceLight(true);
        d.push(neck.x,14.18+h.lift()+neck.y,neck.z)
            .rotate(new Quaternionf(chest).mul(links.get("head")));
        skin.byLantern(d,h.leg().number(),palette,h.t(),lod);
        d.pop();
        d.faceLight(false);
        for(int sign:new int[]{-1,1}){
            var hand=h.grip(sign);
            double knock=sign==1?thumb(h.t()):0;
            double raised=sign==1 && LandingTurn.knock(cue) && age(h.t())<21?.49*(1-knock):0;
            d.push(hand.x,hand.y,hand.z);
            d.box(.39*sign,-.651,.05,1.679,.875,1.612,skin.palm());
            d.box(1.167*sign,-.127,.479,.53,1.154,.827,skin.palm());
            // With the thumb down the pad just touches the upper rail.
            d.push(1.054*sign,.336,.46).lean(-sign*(.16+raised));
            d.box(-.52*sign,.382,.061,1.235,.58,.778,skin.palm());
            d.box(-1.04*sign,.225,.05,.484,.432,.779,skin.crease());
            d.pop();
            int n=lod==2?4:2;
            double width=1.82/n;
            for(int i=0;i<n;i++){
                double x=sign*(.426+width*(i-(n-1)*.5));
                d.push(x,-.583,-.774).tip(.087+i*.013);
                d.box(0,.059,-.207,width*.923,.716,.652,skin.palm());
                d.box(0,.541,-.38,width*.894,.598,.497,skin.palm());
                if(lod==2)d.box(0,.788,-.252,width*.768,.137,.387,skin.crease());
                d.pop();
            }
            d.pop();
        }
        d.pop();
    }

    // When the weight changes hands the giver still draws the moving
    // lid for eleven ticks. Draw the sugar packet in that same frame.
    @Nullable Vector3f packet(RelayHands h){
        boolean leaving=role(cue)==GIVE && age(h.t())>=0 && age(h.t())<BowlRoad.END-AT;
        if(!leaving && seam!=BUNDLE)return null;
        var lid=h.pot();
        if(lid!=null)return lid.add(0,.413F,0);
        return null;
    }
    private static final int MOSS=0x0e705b,LEAF=0x6bdfa0,PEARL=0xffedd5,GLASS=0xcaf7d0;
    private static final int BIRCH=0xc48b4d,INK=0x273259,FIRE=0xefaa39;
    void thread(FairPaint d,RelayHands h,boolean near){
        var packet=packet(h);
        if(packet!=null){
            d.push(packet.x,packet.y,packet.z).yaw(.43);
            d.box(0,0,0,.185,.104,.125,PEARL);
            d.box(0,.008,0,.047,.121,.131,MOSS);
            for(int s:new int[]{-1,1}){
                d.push(.023*s,.07,0).lean(-s*.72);
                d.box(.015*s,.009,0,.077,.043,.049,LEAF);
                d.pop();
            }
            d.pop();
        }
        if(seam==0 || seam==BUNDLE)return;
        var p=h.centre();
        d.push(p.x,p.y,p.z).scale(h.size());
        d.push(.222,-.016,.046).tip(-.069-h.speed()*.148+.262*cos(h.stride()));
        d.box(0,-.146,.023,.139,.246,.014,PEARL);
        if(seam==MINT){
            d.box(.001,-.129,.038,.025,.209,.018,MOSS);
            for(int s:new int[]{-1,1}){
                d.push(s*.029,-.124+s*.032,.043).lean(-s*.44);
                d.box(0,0,0,.071,.084,.033,LEAF);
                if(near)d.box(-.009,.009,.017,.03,.043,.007,GLASS);
                d.pop();
            }
        }else if(seam==WOOD){
            d.box(0,-.141,.036,.112,.215,.022,INK);
            for(int i=0;i<3;i++)d.box(0,-.072-i*.058,.053,i==2?.123:.061,.025,.025,i==2?FIRE:BIRCH);
        }else{
            d.box(0,-.23,.038,.151,.021,.021,MOSS);
            d.box(0,-.181,.038,.147,.013,.021,FIRE);
        }
        d.pop();d.pop();
    }
}
