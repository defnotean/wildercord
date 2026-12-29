package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.PostFlight;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Carving.rod;

/** Roof post plumage. The chest tips about the ankles. Both wings have
 * shoulders, elbows, wrists and overlapping flights. Feet tuck on takeoff.
 * One model unit is about a twentieth of a block. Local +Z is the beak. */
final class Pigeon {
    private Pigeon(){}
    private static final int[] SIDES={-1,1};
    private static final int INK=0x130f21,RED=0xc52439,CREAM=0xffe2ae,
        BRIGHT=0xfffced,BONE=0xf7d9ae;
    private record Coat(int crown,int back,int chest,int bib,int throat,int wing,int stripe,
                        int tip,int eye,int beak,int feet,int sash,int trim){}
    private static final Coat[] COLORS={
        new Coat(0x42476d,0x313354,0x484365,0x8d40ab,0x00c4c1,0x484e77,0xa7abd3,0x23233c,
                 0xff8b19,0x998b8c,0xe35c28,0xd93429,0x872239),
        new Coat(0xfff3db,0xf3dfdd,0xfff5e6,0xe2c1b7,0xffefd2,0xfffbf6,0xe5d1d0,0xb8abb9,
                 0xcf7518,0xff997f,0xed8778,0x1d4cb5,0x112258),
        new Coat(0xc45932,0x983921,0xffcf93,0x8f1742,0xba2347,0xd16b3f,0xffe3bb,0x913623,
                 0xffba3a,0xf0b89d,0xef873f,0xa12271,0x4d1333),
        new Coat(0x8490b6,0x7082ad,0x9ea4c5,0x158786,0x21bfaa,0xc3c8e3,0x262854,0x32385b,
                 0xee8e2c,0xe5dcde,0xf06d30,0x233c94,0x142045)
    };

    static void perch(FairPaint d,int i,double t,double focus,double yaw,double flight,boolean seen,boolean solved){
        int ward=i/4,j=i%4;
        var b=COLORS[ward];
        var plumage=new Contours(d);
        // Four individual habits per breed. Some callers tip their heads
        // first, some peck, stretch, balance on one leg or preen a wing.
        double cycle=(t*(.79+.061*j)+i*64)%238;
        double call=span(cycle,40,46,62,78);
        double peck=span(cycle,143,150,158,169);
        double preen=span(cycle,95,114,127,144);
        double air=span(flight,2,7,90,97);
        double tuck=span(flight,5,11,78,93);
        double blink=span(cycle,182,184,185,187)+span(cycle,25,26,27,29);
        double sweep=sin((t+3*i)*.063);
        double flap=cos((flight-5)*(.89+.019*j+.008*ward));
        double wish=span(flight,-.01,2,3,6);
        var arc=PostFlight.at(flight);
        double heading=arc.heading(flight);
        double lift=(ward==3?(.83+.17*sweep):j==1?.62*preen:0)*(1-tuck);
        double body=.07*sin(.083*t+i)+.15*focus+.21*call;
        double takeoff=span(flight,3,7,12,21);
        double land=span(flight,80,87,91,97);
        d.push(-arc.out(),arc.height()+air*.056*flap,arc.along())
            .yaw((1-air)*(-.18+.13*sweep+.049*j)+air*heading)
            .lean(air*.48*sin((flight-21)*.111)*span(flight,13,25,63,76));
        d.scale((.98+.026*j)/18.4);
        for(int s:SIDES)foot(d,plumage,b,s,tuck,s<0?lift:0);
        double head=(ward==2?1.48:1.13)*sin(t*.23)*call;
        double bow=.06+.12*peck+.12*wish-.18*call+.45*tuck-.26*takeoff-.43*land-air*arc.climb(flight);
        d.push(.36*preen,2.74-.86*wish+body,0)
            .tip(bow)
            .lean(.081*preen-.044*lift);
        tail(d,plumage,b,ward,j,t,tuck,preen,bow);
        chest(d,plumage,b,ward,j);
        harness(d,plumage,b,ward);
        for(int s:SIDES){
            double stretch=(s==(i%2==0?1:-1)?1:.18)*(.96*call*(ward==2?1:.29)+.43*preen);
            wing(d,plumage,b,ward,j,s,air,flap,stretch,flight,bow);
        }
        // Keep a pale paper capsule under the near wing. A wax dot
        // appears on the brass ring after the reader has made a copy.
        letter(d,plumage,ward,seen,solved);
        double look=.091+.23*sin(t*.061+i)+.86*preen*(j%2==0?1:-1);
        // Pigeons follow a visitor with the nearer eye, not the beak.
        double sideEye=yaw-.84*tanh(3.1*yaw);
        look+=focus*(sideEye-.77*look);
        d.push(0,11.76+head*.24-1.81*peck,4.53+2.56*peck+head*(.178+.077*j))
            .tip(.06+.77*peck+.13*preen-.14*call-.31*tuck)
            .yaw(look*(1-tuck)).lean(.093*sin(t*.114)+.053*focus).scale(.94);
        face(d,plumage,b,ward,j,blink,call*(.44+.56*abs(sin(cycle*.34))));
        d.pop();
        d.pop();
        d.pop();
    }

    private static void foot(FairPaint d,Contours f,Coat b,int s,double tuck,double lift){
        d.push(2.29*s,2.92,.79*s).tip(.91*tuck-.48*lift).lean(.24*lift);
        f.start(b.feet,0,-2.41,.14,.61,.67).to(0,-1.13,-.18,.73,.81)
            .end(0,.41,.21,.53,.61);
        f.start(s<0?GOLD:b.sash,0,-1.37,-.13,.89,.96).end(0,-.87,-.12,.89,.96);
        d.push(0,-2.46+lift*1.49,.16).tip(.26*tuck+1.08*lift);
        f.start(b.feet,0,-.31,.14,1.03,1.26).end(0,.41,.09,1.21,1.39);
        for(int n=-1;n<=1;n++){
            double size=n==0?2.39:1.71;
            d.push(0,-.069,.47).yaw(.51*n);
            rod(d,b.feet,.48,0,.12,0,0,.18,size*.61);
            rod(d,b.feet,.46,0,.18,size*.61,0,.07,size*.92);
            rod(d,wardClaw(b),.27,0,.084,size*.89,0,-.18,size*1.11);
            d.pop();
        }
        rod(d,b.feet,.42,0,.09,-.32,0,-.092,-1.46);
        d.pop();
        d.pop();
    }

    private static int wardClaw(Coat b){
        return b==COLORS[1]?0xb98274:0x554051;
    }

    private static void face(FairPaint d,Contours f,Coat b,int ward,int j,double blink,double call){
        // Crown and ear-coverts. The white birds have a tucked curl;
        // occasional individual blazes and crests distinguish nestmates.
        double round=ward==1?.32:ward==3?-.23:0;
        f.start(tone(b.crown,203),0,-3.37,-.31,4.11,4.74)
            .to(0,-1.47,-.12,6.07+round,6.38)
            .dye(b.crown).to(0,.71,.09,6.29+round,6.84)
            .to(0,2.04,-.29,5.37+round,5.58)
            .dye(brighten(b.crown,18)).end(0,2.92,-.27,3.13,3.16);
        if(j==2){
            f.start(ward==1?b.tip:b.stripe,0,.59,3.51,1.01,.29)
                .to(0,2.09,2.81,.89,.43).end(0,2.83,1.29,.54,.41);
        }
        if(j==1 || ward==1 || ward==2){
            for(int k=-1;k<=1;k++){
                d.push(.83*k,2.17,-.49).tip(ward==1?.24-.06*k:-.36-.06*k);
                f.start(k==0?b.stripe:b.crown,0,-.11,.02,1.02,2.17)
                    .to(.24*k,.67,-.68,1.23,1.81)
                    .end(.39*k,(j==1?2.27:ward==1?2.01:1.97)-.19*abs(k),-.84,.39,.31);
                d.pop();
            }
        }
        for(int s:SIDES){
            for(int k=0;k<4;k++){
                d.push(s*(.89+.67*k),2.21-.69*k,-1.78).yaw(-s*.61).tip(.16);
                f.start(k%2==0?b.crown:brighten(b.crown,12),0,-1.51,-1.56,.61,.56)
                    .to(0,-.33,-.49,1.76,1.49).end(0,.54,.34,1.21,1.57);
                d.pop();
            }
            for(int k=0;k<4;k++){
                double a=.69+.43*k;
                d.push(s*2.77*sin(a),-.49,3.08*cos(a)).yaw(s*a).tip(-.23);
                int c=k==0 && (ward==2 || j==3)?b.stripe:tone(b.crown,218+9*k);
                f.start(c,-s*.23,-1.93,-.33,.38,.47)
                    .to(0,-.76,.23,1.3,.88).end(0,.27,0,1.51,.97);
                d.pop();
            }
            // Orange iris, upper lid and the glint on the wet cornea.
            // Lean a flattened disk toward the side rather than drawing
            // the eye on a billboard facing the viewer.
            d.push(s*2.66,.54,1.93).yaw(s*1.04).lean(-s*.11);
            f.start(tone(b.crown,169),0,-1.11,-.17,1.04,.73)
                .to(0,-.47,-.086,2.17,.89)
                .to(0,.63,-.14,2.24,.89)
                .end(0,1.09,-.29,1.54,.68);
            if(blink<.985){
                d.push(0,.013,.198).scale(1,1-blink,1);
                f.start(INK,0,-1.01,.11,.84,.36)
                    .to(0,-.42,.12,1.96,.47)
                    .to(0,.48,.11,1.98,.48)
                    .end(0,1.01,.054,.84,.34);
                f.start(b.eye,0,-.81,.27,.74,.27)
                    .to(0,-.31,.28,1.74,.34)
                    .dye(tone(b.eye,189)).to(0,.33,.29,1.68,.33)
                    .end(0,.75,.23,.71,.26);
                f.start(INK,-s*.08,-.47,.402,.59,.24)
                    .to(-s*.08,-.21,.404,1.24,.29)
                    .to(-s*.09,.39,.403,1.21,.31)
                    .end(-s*.09,.72,.361,.49,.19);
                d.box(-.14*s,.396,.579,.38,.39,.11,BRIGHT);
                d.box(.243*s,.166,.579,.147,.146,.11,BRIGHT);
                d.box(.041*s,-.604,.431,.29,.12,.06,CANDLE);
                d.pop();
            }
            if(blink>.04)d.box(0,.069,.47,1.78,.146,.31,INK);
            d.pop();
        }

        // Paired bills open at their hinge. The off-white waxy cere
        // ends short of the point and leaves the nostrils uncovered.
        d.push(0,-.44,2.74).tip(PI/2-.14*call);
        f.start(b.beak,0,0,0,2.67,1.47)
            .to(0,1.24,.14,2.34,1.17)
            .dye(tone(b.beak,217)).to(0,2.29,.343,1.32,.85)
            .end(0,2.96,.82,.17,.24);
        f.start(ward==1?b.beak:ward==2?BONE:BRIGHT,0,.08,-.57,1.67,.88)
            .end(0,1.61,-.33,1.27,.43);
        for(int s:SIDES)d.box(s*.91,.887,-.236,.41,.39,.22,tone(b.beak,119));
        d.pop();
        d.push(0,-1.16,2.74).tip(PI/2+.67*call);
        f.start(tone(b.beak,181),0,0,.13,2.34,.74)
            .to(0,1.66,.19,1.83,.53).end(0,2.69,.133,.27,.24);
        f.start(INK,0,.08,-.179,2.26,.21).end(0,2.61,-.024,.23,.14);
        if(call>.13)f.start(0xcc5362,0,.19,-.214,1.17,.42).end(0,1.83,-.07,.54,.26);
        d.pop();
    }

    private static void tail(FairPaint d,Contours f,Coat b,int ward,int j,double t,double tuck,double preen,double bow){
        boolean fan=ward==1 || ward==3;
        double lift=fan?(ward==1?1.12:.94):-.59-.76*bow;
        lift=(lift+.049*sin(t*.13+j)+.066*preen)*(1-tuck)+.24*tuck;
        double width=(fan?1.11:.49)+.14*tuck;
        d.push(0,4.73,-4.28).tip(lift);
        for(int i=-5;i<=5;i++){
            double z=(fan?11.36:10.81)-abs(i)*.223+j*.14;
            double w=(fan?2.77:1.73)-abs(i)*.061;
            d.push(-i*.226,.136*(5-abs(i)),0).yaw(i*.171*width).tip(-PI/2);
            int col=i%2==0?b.wing:ward==1?0xede1df:b.back;
            int bar=ward==3?0x9faedc:ward==1?0xf6eee8:ward==2?b.tip:b.back;
            int end=fan?ward==1?b.wing:0xddd8e8:ward==2?b.stripe:b.tip;
            f.start(col,0,0,0,1.16,.84)
                .to(0,z*.51,.18,w*.92,.77)
                .dye(bar).to(0,z*.72,.23,w,.74)
                .dye(ward==3?b.tip:col).to(0,z*.94,.37,w,.64)
                .dye(end).end(0,z+.34,.41,w*.63,.41);
            if(ward==1 && (i+j)%3!=0){
                d.box(.19,z*.69,.652,.317,.393,.17,0x81748b);
                d.box(-.076,z*.72,.639,.226,.31,.163,0x99889b);
            }
            d.pop();
        }
        d.pop();
    }

    private static void chest(FairPaint d,Contours f,Coat b,int ward,int j){
        double full=ward==1?.47:ward==2?-.23:0;
        f.start(tone(b.chest,191),0,.16,.29,4.87+full,6.67)
            .to(0,1.32,.21,7.41+full,11.17)
            .dye(b.chest).to(0,3.99,-.21,9.09+full,14.86)
            .dye(b.back).to(0,6.33,-.69,8.61+full,13.44)
            .end(0,8.31,1.01,5.91+full,6.43);
        f.start(tone(b.chest,201),0,.44,2.91,3.92+full,2.79)
            .dye(b.chest).to(0,2.21,3.74,7.54+full,5.57)
            .to(0,4.47,4.21,8.14+full,6.91)
            .to(0,6.74,4.11,7.59+full,6.88)
            .dye(b.bib).to(0,8.94,4.01,6.71+full,6.43)
            .dye(b.throat).to(0,10.29,4.24,5.84+full,5.91)
            .dye(b.crown).end(0,12.11,4.41,5.01,5.34);
        // Three fields of overlapping hackles. The most exposed tips
        // take the lighter colour of the iridescent feathers below.
        for(int row=0;row<3;row++){
            int c=row==0?b.bib:row==1?b.throat:b.crown;
            for(int k=-5;k<=5;k++){
                double angle=k*.346+.14*(row%2);
                double h=6.76+1.28*row+.81*abs(sin(angle))+.21*((k+j)&1);
                double r=3.87-.32*row+.039*j+full*.47;
                boolean spot=ward==1 && row==0 && (k+j)%4==0;
                int dye=brighten(c,((k+6+j)%4)*11);
                d.push(sin(angle)*r,h,4.12+r*cos(angle)).yaw(angle);
                f.start(spot?b.tip:tone(dye,211),.21,-.99,.35,.52,.39)
                    .to(0,-.47,.201,1.47,.78)
                    .dye(dye).end(0,1.07,-.21,1.59,.76);
                d.pop();
            }
        }
        for(int s:SIDES){
            f.start(tone(b.chest,198),2.17*s,-.36,.69*s,1.81,2.24)
                .to(2.26*s,.51,.43*s,2.62,3.59)
                .dye(b.chest).end(2.22*s,2.17,-.41,2.99,4.41);
            for(int k=0;k<4;k++){
                double a=s*(k+.45)*.273;
                d.push(4.17*sin(a),2.41+.136*k,3.74+3.18*cos(a)).yaw(a);
                f.start(tone(b.chest,216),0,-1.07,-.57,.46,.42)
                    .end(0,.66,.01,1.43,.86);
                if(ward==1 && k%2==0)d.box(0,-.17,.212,.31,.377,.14,0x998596);
                d.pop();
                d.push(3.76*sin(a),4.09+.38*k,4.16+3.26*cos(a)).yaw(a);
                f.start(tone(b.chest,214),s*.14,-1.14,.29,.71,.47)
                    .dye(brighten(b.chest,11*k)).end(0,.72,-.13,1.6,.89);
                if(ward==1 && k==2)d.box(0,-.71,.42,.31,.33,.19,0x726780);
                d.pop();
            }
        }
    }

    private static void letter(FairPaint d,Contours f,int ward,boolean seen,boolean solved){
        int s=ward==3?1:-1;
        d.push(s*4.37,1.21,-1.33).tip(PI/2+(ward==1?-.35:.117));
        f.start(BONE,0,-2.41,0,1.33,1.34)
            .to(0,-.47,0,1.42,1.46)
            .dye(OXIDE).to(0,.56,0,1.47,1.48)
            .dye(CREAM).end(0,2.61,0,1.38,1.34);
        f.start(GOLD,0,-.56,0,1.62,1.68).end(0,.49,0,1.62,1.68);
        f.start(OXIDE,0,2.61,0,.89,.89).end(0,2.69,0,.94,.91);
        f.start(BONE,0,2.68,0,.47,.49).end(0,2.81,0,.413,.39);
        d.push(s*.767,.013,.024).lean(-s*PI/2);
        f.start(solved?0x38ca91:seen?RED:CANDLE,0,0,0,.72,.76)
            .end(0,.211,0,.63,.61);
        d.pop();
        d.pop();
    }

    private static void harness(FairPaint d,Contours f,Coat b,int ward){
        // Ward 0 crosses from shoulder to hip. The dock badge hangs on
        // a double blue strap with a braided gold cord above the seam.
        for(int s:SIDES){
            double px=0,py=ward==1?6.27:5.34,pz=7.84;
            for(int i=1;i<=10;i++){
                double a=i*.216;
                double x=s*(4.36+.73*step(i,4,8))*sin(a);
                double y=ward==0?5.34+(s*1.15-.71)*sin(a)-.121*i:
                         ward==1?6.27+.37*sin(a)-.131*i:5.34+.32*sin(a)-.26*i;
                double z=4.17+(ward==1?3.72:3.63)*cos(a);
                if(ward==0 && s>0)y+=.29*i;
                Carving.beam(d,b.trim,.53,ward==1?.48:1.29,px,py,pz,x,y,z);
                Carving.beam(d,b.sash,.61,ward==1?.37:.94,px,py+.144,pz+.037,x,y+.144,z+.037);
                if(ward==3||ward==2){
                    double off=ward==3?.69:.07;
                    rod(d,ward==3?GOLD:0xca6126,ward==3?.31:.116,
                        px*1.064,py+off,pz+.171,x*1.064,y+off,z+.171);
                    if(ward==3){
                        d.push(x*1.064,y+off,z+.171).yaw(s*a).lean(-s*.48);
                        d.box(0,0,.036,.458,.377,.315,CANDLE);
                        d.pop();
                    }
                }
                if(i==5 && ward!=1){
                    d.push(x,y,z).yaw(s*a).lean(.57*s);
                    d.box(0,0,.267,1.16,1.51,.36,GOLD);
                    d.box(0,0,.47,.73,.89,.121,b.sash);
                    d.box(0,0,.53,.13,.69,.19,CANDLE);
                    d.pop();
                }
                px=x;py=y;pz=z;
            }
            // Tuck the ends under the base of each wing, even when
            // a bird calls with a fully raised shoulder.
            double height=ward==0&&s>0?6.17:ward==1?4.67:2.76;
            Carving.beam(d,b.trim,.56,ward==1?.48:1.29,px,py,pz,s*4.46,height,-.28);
            Carving.beam(d,b.sash,.62,ward==1?.37:.94,px,py+.144,pz+.037,s*4.46,height+.144,-.28);
        }
        d.push(0,ward==1?6.18:5.33,8.05);
        if(ward==1){
            for(int s:SIDES){
                d.push(0,0,0).lean(-s*1.29);
                f.start(b.trim,0,.11,.01,.63,.49)
                    .to(0,1.49,.09,1.63,.91)
                    .dye(b.sash).end(0,2.03,.13,1.31,.86);
                d.pop();
                d.push(.36*s,-.44,.02).lean(s*.27);
                f.start(GOLD,0,-3.11,.14,.51,.52)
                    .to(0,-2.74,.17,.95,.53)
                    .dye(b.sash).end(0,.21,.17,.76,.51);
                d.pop();
            }
        }
        if(ward==0 || ward==3){
            d.push(0,0,0).tip(PI/2);
            f.start(OXIDE,0,-.39,0,2.76,2.73).dye(GOLD).end(0,.41,0,2.7,2.68);
            f.start(b.trim,0,.39,0,2.18,2.14).end(0,.55,0,2.11,2.09);
            d.pop();
            if(ward==0){
                for(int s:SIDES){
                    d.push(0,0,.61).lean(s*.78);
                    d.box(0,0,0,.24,2.01,.25,GOLD);
                    d.box(0,.791,0,1.12,.33,.31,CANDLE);
                    d.pop();
                }
            }else{
                d.box(0,.09,.67,.263,1.68,.22,CANDLE);
                d.box(0,.366,.69,1.13,.23,.23,GOLD);
                d.box(0,.846,.69,.51,.36,.29,CANDLE);
                for(int s:SIDES){
                    rod(d,GOLD,.251,0,-.79,.71,s*.72,-.44,.72);
                    rod(d,GOLD,.239,s*.72,-.44,.72,s*.77,-.15,.72);
                }
            }
        }else{
            for(int k=0;k<2;k++){
                d.push(0,-k*2.07,.73).lean(.133*k).scale(k==1?.63:.81);
                for(int i=0;i<3;i++){
                    d.push(0,0,0).lean(i*PI/3);
                    d.box(0,0,0,.43,2.54,.38,GOLD);
                    d.pop();
                }
                d.box(0,0,.15,.81,.78,.35,ward==1?b.sash:CANDLE);
                d.pop();
                if(ward==2)break;
            }
            if(ward==2){
                f.start(b.sash,0,-3.88,0,1.13,.84)
                    .to(0,-2.29,0,.61,.43)
                    .dye(GOLD).to(0,-1.89,0,.87,.63)
                    .dye(b.trim).end(0,-.63,0,.53,.46);
            }
        }
        d.pop();
    }

    private static void wing(FairPaint d,Contours f,Coat b,int ward,int j,int s,
                             double air,double flap,double stretch,double flight,double bow){
        // The shoulder opens before the wrist. At the narrow doorway
        // both wings fold in along the back for the passage.
        double glide=span(flight,8,10,15,21)+span(flight,74,78,85,87);
        double power=air*(1-.86*glide);
        double reach=(1-air)*stretch+power;
        double bend=power*(.33+1.1*flap)+(1-air)*stretch;
        d.push(s*3.99,6.49,1.24).lean(s*(.073+bend*.57-.19*stretch*(1-air)))
            .yaw(-s*(reach*1.36+.84*stretch*(1-air)));
        d.push(0,0,0).tip((-.57-.77*bow)*(1-reach)+.13*reach+.11*bend);

        d.push(0,0,0).tip(-PI/2);
        f.start(b.wing,0,-1.17,-.12,1.17,2.29)
            .to(s*.32,1.03,-.11,2.58,4.47)
            .to(s*.43,3.39,-.03,2.78,5.11)
            .dye(b.back).end(s*.31,6.54,-.46,1.67,3.24);
        d.pop();
        for(int row=0;row<2;row++){
            for(int k=0;k<5;k++){
                int paint=ward==1 && (k+j)%4==1?b.tip:brighten(b.wing,((k+j)%3)*12);
                d.push((1.31+.24*row)*s,1.4-k*.66,.14-k*.68-row*1.23)
                    .tip(.41+.037*k).yaw(s*PI/2);
                int edge=row==0?tone(b.wing,205):ward==1?b.wing:b.stripe;
                f.start(edge,s*.29,-1.77,.13,.73,.52)
                    .to(0,-1.24,.24,1.69,.69)
                    .dye(paint).end(-s*.33,.59,-.17,1.73,.87);
                if(ward==1 && (j+k+row)%4==0){
                    d.box(.31,-.72,.51,.31,.33,.139,0x9d8d99);
                    d.box(.07,-.99,.51,.29,.36,.146,0x827286);
                }
                d.pop();
            }
        }

        // Arm feathers and the long primaries lie under one another at
        // rest, then separate and expose the bars on the downbeat.
        d.push(.41*s,-.31,-4.59).tip((ward==3?-.063:.041)+power*(.04-.36*flap)).yaw(.17*s*power);
        for(int i=0;i<6;i++){
            double h=(ward==3?9.01:9.74)-.62*i+power*3.11;
            double w=1.21-.023*i+.42*reach;
            d.push(.49*s-.13*s*i,1.45-.54*i,-.31).tip((2-i)*(.047+.083*reach)-PI/2);
            int color=i%2==0?b.wing:tone(b.wing,216);
            int tip=ward==1?0xe4d6d1:ward==2?0xffcd9d:b.tip;
            f.start(color,0,0,0,w,1.27)
                .to(.07*s,h*.29,.03,w*1.17,1.71+.71*reach)
                .dye(b.stripe).to(.11*s,h*.47,.07,w*1.18,1.73+.71*reach)
                .dye(color).to(.08*s,h*.65,.12,w,1.58+.79*reach)
                .dye(ward==3?b.stripe:color).to(.04*s,h*.82,.14,w*.93,1.44+.84*reach)
                .dye(tip).end(-.11*s,h+.56,.07,.62,.93+.89*reach);
            d.pop();
        }
        d.pop();
        d.pop();
        d.pop();
    }
}
