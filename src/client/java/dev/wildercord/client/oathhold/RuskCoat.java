package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.rod;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Rusk.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** One coat on the signal-house cushion and out on the roads. The blaze
 * runs under the chin and down the brisket. The right forepaw, the bent
 * ear, the dark stockings and the wave of white on the tail identify him
 * even when the ribbon and the beads are out of view. */
final class RuskCoat {
    private static final int[] BOTH={-1,1};
    private static final int VELVET=0x1e172b, MID=0x34263f, SCARLET=0xe42239,
        BLAZE=0xffefdb, CINNAMON=0xe59358, BUTTER=0xffbb61, SEAM=0xd49c7f,
        LINEN=0xf8d4bc, WHITE=0xfff7eb;
    private final FairPaint d;
    private final Contours fur;

    RuskCoat(FairPaint d){
        this.d=d;
        fur=new Contours(d);
    }

    void face(double t,double joy,boolean blanket,boolean carrying,double chew){
        // The lower cheek sits farther forward than the cap of the skull.
        fur.start(VELVET,0,-.118,.102,.226,.267)
            .to(0,-.068,.072,.411,.394)
            .dye(COAT).to(0,.032,.023,.601,.512)
            .to(0,.161,-.005,.635,.519)
            .dye(MID).to(0,.289,-.018,.571,.503)
            .to(0,.365,-.027,.431,.391)
            .dye(HAIR).end(0,.404,-.035,.241,.206);
        double blink=span(t%101,18,20,21,23);
        for(int s:BOTH){
            // A lock behind the ear, a narrow line behind the outer eye,
            // and two loose tufts on each cheek.
            fur.start(COAT,s*.212,-.076,-.031,.046,.062)
                .to(s*.243,.077,-.094,.183,.237)
                .end(s*.214,.293,-.126,.148,.199);
            fur.start(MID,s*.239,.055,.118,.149,.211)
                .to(s*.32,.123,.091,.096,.153)
                .end(s*.399,.148,.046,.014,.022);
            fur.start(VELVET,s*.302,-.048,.061,.042,.067)
                .to(s*.246,.009,.119,.175,.189)
                .dye(MID).end(s*.369,.064,.092,.029,.043);
            fur.start(CINNAMON,s*.216,-.034,.209,.051,.063)
                .to(s*.231,.021,.224,.133,.139)
                .end(s*.196,.088,.221,.075,.061);
            ear(s,t,joy);
            eye(s,blink,joy);
        }
        // Fold in the cheek fur just in front of the eyes.
        fur.start(SEAM,0,-.096,.252,.222,.151)
            .dye(CREAM).to(0,-.056,.234,.39,.194)
            .to(0,.014,.227,.526,.154)
            .dye(BLAZE).end(0,.082,.235,.369,.115);
        for(int s:BOTH){
            fur.start(CREAM,s*.159,-.021,.26,.089,.128)
                .to(s*.121,.054,.287,.183,.158)
                .dye(BLAZE).end(s*.117,.105,.272,.105,.091);
        }
        // Snout narrows towards the nose. The glint is on one facet only.
        fur.start(CREAM,0,-.021,.345,.208,.189)
            .to(0,.025,.331,.341,.247)
            .dye(BLAZE).to(0,.089,.325,.296,.232)
            .end(0,.124,.294,.164,.147);
        fur.start(0x100b19,0,.039,.447,.054,.064)
            .to(0,.071,.442,.121,.09)
            .dye(NOSE).to(0,.103,.433,.143,.108)
            .dye(HAIR).end(0,.122,.422,.097,.091);
        d.box(-.019,.111,.487,.041,.013,.009,0x806176);
        d.box(0,.029,.458,.011,.059,.013,NOSE);

        double pant=carrying || blanket?0:step(joy,.17,.41)*(.731+.269*sin(.39*t));
        double gap=blanket?.06:carrying?.093:chew*.072+.069*pant;
        d.push(0,0,.216).tip(.034+gap*3.3);
        fur.start(SEAM,0,-.085,.097,.147,.114)
            .dye(CREAM).to(0,-.044,.136,.238,.171)
            .dye(BLAZE).end(0,-.014,.123,.235,.209);
        d.pop();
        if(gap>.005){
            fur.start(0x33111d,0,-gap-.033,.376,.117,.112)
                .end(0,.006,.366,.213,.141);
        }
        if(pant>.04){
            fur.start(0xee6879,0,-gap-.04,.456,.046,.042)
                .to(0,-gap-.025,.458,.107,.065)
                .dye(0xff92a4).end(0,-.012,.413,.116,.091);
        }
        for(int s:BOTH){
            rod(d,NOSE,.012,0,.003,.454,s*.046,-.012,.459);
            rod(d,NOSE,.012,s*.046,-.012,.459,s*.106,-.007,.451);
            rod(d,NOSE,.012,s*.106,-.007,.451,s*.138,.014,.428);
            d.box(s*.14,.024,.428,.012,.031,.013,NOSE);
        }
        if(blanket){
            // The torn corner of the lost passenger's blanket.
            d.box(0,-.052,.466,.371,.067,.117,BLAZE);
            d.push(-.115,-.054,.48).lean(-.676);
            fur.start(CREAM,-.016,-.302,.018,.187,.076)
                .to(.009,-.137,0,.137,.092)
                .dye(BLAZE).end(0,.014,0,.162,.086);
            d.box(-.019,-.229,.058,.177,.033,.021,SCARLET);
            d.box(-.019,-.258,.058,.17,.01,.021,SCARLET);
            d.pop();
        }
    }

    private void ear(int s,double t,double joy){
        double twitch=span((t+(s<0?2:0))%72,36,40,41,45);
        d.push(s*.211,.283,-.051)
            .lean(-s*(.21+.05*sin(t*.103+s)+.167*joy+.24*twitch))
            .tip(.043+.21*twitch+(s<0?.095:0));
        double y=s<0?.316:.302;
        fur.start(VELVET,0,-.04,0,.295,.211)
            .to(s*.012,.119,0,.217,.181)
            .dye(MID).to(s*.015,.22,.008,.123,.103)
            .dye(COAT).end(s*.029,y,.019,.028,.041);
        fur.start(EAR,0,.013,.105,.163,.056)
            .to(s*.012,.127,.092,.13,.052)
            .dye(0xba5961).end(s*.024,y-.056,.067,.017,.029);
        fur.start(0xef886e,s*.01,.046,.135,.076,.023)
            .end(s*.018,.161,.105,.031,.014);
        fur.start(MID,-s*.033,-.011,.135,.193,.092)
            .end(-s*.053,.087,.138,.074,.046);
        d.pop();
    }

    private void eye(int s,double blink,double joy){
        d.push(s*.134,.174,.235).yaw(s*.19).lean(-s*(.031+.084*joy)).scale(1,1,.69);
        fur.start(COAT,0,-.059,-.027,.086,.102)
            .to(0,.021,-.013,.161,.099)
            .end(0,.085,-.047,.136,.121);
        d.push(0,.102+.024*joy,0).lean(s*.237);
        fur.start(CINNAMON,0,-.024,.004,.071,.048)
            .dye(BUTTER).end(-s*.017,.027,-.007,.077,.041);
        d.pop();
        double open=1-blink;
        if(open>.035){
            d.push(0,0,0).scale(1,open,1);
            fur.start(NOSE,0,-.057,.012,.091,.046)
                .to(0,-.026,.011,.134,.061)
                .to(0,.037,.011,.126,.064)
                .end(-s*.008,.074,.014,.059,.033);
            fur.start(WHITE,0,-.049,.042,.068,.016)
                .to(0,-.029,.043,.101,.013)
                .end(0,.032,.042,.094,.012);
            fur.start(0x923916,-s*.014,-.048,.054,.051,.015)
                .to(-s*.014,-.023,.054,.092,.016)
                .dye(0x4e1818).end(-s*.012,.047,.055,.08,.019);
            d.box(-s*.016,.014,.071,.061,.073,.017,0x130b17);
            d.box(-s*.022,-.031,.069,.028,.013,.01,0xe18539);
            d.box(-.015,.031,.082,.029,.031,.012,WHITE);
            d.pop();
        }
        if(blink>.12){
            d.box(0,.042*open,.084,.118,.015,.013,NOSE);
        }
        d.pop();
    }

    void collar(int trust,double swing){
        fur.start(0x8a1233,0,-.067,0,.48,.437)
            .to(0,-.049,0,.518,.463)
            .dye(SCARLET).to(0,.022,0,.512,.453)
            .dye(0xb2163a).end(0,.042,0,.471,.419);
        d.push(0,-.033,.233).lean(swing);
        fur.start(OXIDE,0,-.069,.027,.039,.044)
            .dye(GOLD).end(0,.044,0,.026,.032);
        d.push(0,-.087,.064).scale(trust>0?1.14:1);
        fur.start(0xa0411c,0,-.062,0,.069,.071)
            .to(0,-.042,0,.12,.117)
            .dye(0x6e291f).to(0,-.033,0,.132,.131)
            .dye(0xe78a17).to(0,-.013,0,.156,.153)
            .dye(GOLD).to(0,.034,0,.136,.143)
            .dye(CANDLE).end(0,.066,0,.072,.074);
        d.box(-.024,.025,.076,.037,.026,.01,WHITE);
        d.box(0,-.043,.065,.018,.038,.012,OXIDE);
        if(trust>=7){
            d.box(.012,.001,.08,.018,.086,.011,WHITE);
            d.box(.012,.001,.08,.078,.017,.011,WHITE);
        }
        d.pop();
        d.pop();
        // Keep the seven visits visible, including after he earns his bow.
        for(int n=0;n<trust;n++){
            double a=(n%2==0?1:-1)*(.239+.234*(n/2));
            d.push(.251*sin(a),0,.224*cos(a)).yaw(a);
            d.box(0,-.012,.006,.032,.036,.034,CANDLE);
            d.pop();
        }
        if(trust>=3){
            d.push(-.244,.011,.103).yaw(-.811).scale(.88);
            for(int s:BOTH){
                d.push(s*.074,.016,0).lean(.389*s);
                fur.start(0x2054a4,0,-.049,.002,.104,.082)
                    .to(0,.027,0,.151,.117)
                    .dye(0x50bcdc).end(s*.011,.074,0,.137,.066);
                d.pop();
                d.push(s*.034,-.034,.028).lean(.28*s+swing);
                fur.start(0x2459a7,0,-.161,.041,.076,.046)
                    .dye(0x438bca).end(0,.036,0,.054,.038);
                d.pop();
            }
            d.box(0,0,.04,.074,.081,.067,GOLD);
            d.pop();
        }
    }

    void neck(){
        fur.start(VELVET,0,-.092,.008,.439,.413)
            .to(0,.148,.013,.451,.404)
            .dye(COAT).end(0,.359,.063,.389,.364);
        fur.start(CREAM,0,-.122,.236,.043,.049)
            .to(0,.019,.207,.284,.087)
            .dye(BLAZE).end(0,.183,.19,.299,.09);
        for(int s:BOTH){
            fur.start(BLAZE,s*.144,-.022,.203,.022,.037)
                .end(s*.094,.126,.181,.129,.111);
            fur.start(MID,s*.25,-.048,.06,.04,.044)
                .end(s*.163,.158,.017,.117,.181);
        }
    }

    void torso(double sit){
        // Sweep from rump to shoulder. Fold at the last ribs as the
        // hind legs slide under him, leaving the front of the chest round.
        d.push(0,0,0).tip(PI*.5);
        fur.start(COAT,0,-.557+.15*sit,-.029,.223,.249)
            .to(0,-.394+.16*sit,-.025,.487,.468)
            .dye(VELVET).to(0,-.077+.036*sit,-.018,.441,.411)
            .dye(COAT).to(0,.203-.062*sit,-.017,.522,.536)
            .to(0,.37-.049*sit,-.024,.482,.461)
            .dye(MID).end(0,.51-.05*sit,-.044,.277,.304);
        fur.start(MID,0,-.493+.13*sit,-.155,.167,.154)
            .to(0,-.118+.049*sit,-.19,.271,.131)
            .end(0,.293-.041*sit,-.224,.301,.118);
        fur.start(VELVET,0,-.317+.1*sit,.132,.227,.09)
            .to(0,.13,.221,.284,.059)
            .dye(CREAM).end(0,.367-.069*sit,.193,.189,.081);
        d.pop();
        fur.start(CREAM,0,-.259,.356-.063*sit,.031,.124)
            .to(0,-.143,.406-.044*sit,.231,.109)
            .dye(BLAZE).end(0,.092,.478-.048*sit,.327,.108);
        for(int s:BOTH){
            fur.start(MID,s*.265,-.127,.141,.032,.079)
                .end(s*.193,.152,.213,.141,.183);
            fur.start(CREAM,s*.128,-.142,.413-.04*sit,.034,.067)
                .end(s*.13,.046,.427-.04*sit,.141,.114);
        }
    }

    void haunch(int s){
        fur.start(VELVET,s*.286,.086,-.136,.148,.211)
            .to(s*.293,.174,-.106,.282,.357)
            .dye(COAT).to(s*.298,.332,-.112,.287,.38)
            .dye(MID).to(s*.273,.44,-.162,.222,.261)
            .end(s*.217,.482,-.199,.119,.131);
    }

    void leg(double length,double width,double depth,int coat,boolean wrap){
        fur.start(coat,0,-length-.034,0,width*.7,depth*.71)
            .to(0,-length*.82,0,width*.93,depth*.97)
            .to(0,-length*.28,0,width*1.18,depth*1.16)
            .end(0,.05,0,width*.88,depth*.83);
        if(coat!=CINNAMON)return;
        if(wrap){
            d.push(0,-length*.613,0).lean(-.063);
            fur.start(SEAM,0,-.082,0,.138,.157)
                .dye(LINEN).to(0,-.053,0,.151,.171)
                .dye(BLAZE).to(0,-.018,0,.156,.176)
                .dye(SEAM).to(0,-.006,0,.153,.172)
                .dye(BLAZE).to(0,.043,0,.161,.178)
                .dye(LINEN).end(0,.076,0,.159,.176);
            d.push(0,.04,.007).lean(.236);
            fur.start(BLAZE,0,-.014,0,.165,.182).end(0,.019,0,.16,.186);
            d.pop();
            d.pop();
        }
    }

    void paw(){
        fur.start(SEAM,0,-.054,.021,.131,.153)
            .to(0,.012,.026,.154,.203)
            .dye(CREAM).end(0,.073,.017,.12,.132);
        for(int i=-1;i<2;i++){
            double x=i*.051,z=i==0?.118:.101;
            fur.start(0x985544,x,-.055,z,.044,.059)
                .dye(LINEN).to(x,-.04,z,.046,.071)
                .to(x,-.021,z,.059,.077)
                .dye(BLAZE).end(x,.041,z-.027,.049,.068);
        }
    }

    // The tail hooks high over his back when walking, to one side when
    // seated, and unrolls in the wake as the paws start to paddle.
    private static final double[] ARC={-1.57,-1.42,-1.22,-.97,-.55,.01,.6,1.21,1.79,2.26,2.61};
    private static final double[] WIDTH={.122,.172,.209,.224,.232,.241,.23,.21,.183,.124,.067,.018};
    void tail(double t,double sit,double joy,boolean swim,double shake){
        double lift=swim?.071:1;
        d.push(.093,0,0).yaw((1-sit)*1.19+.224*sin(.226*t)+.14*shake)
            .tip((1-lift)*.18).lean(.146*sin(.251*t));
        double old=0;
        for(int i=0;i<ARC.length;i++){
            double wave=sin(.367*t-.474*i);
            double angle=-PI*.5+(ARC[i]+PI*.5)*lift+(.06+.169*joy)*wave;
            d.lean(angle-old);
            old=angle;
            int color=i<5?COAT:i==5?MID:i==6?LINEN:i<9?CREAM:BLAZE;
            double width=WIDTH[i],end=WIDTH[i+1];
            fur.start(color,0,-.031,0,width,.9*width)
                .end(0,.147,0,end,.9*end);
            d.push(0,.115,0);
        }
        for(int i=0;i<=ARC.length;i++)d.pop();
    }

    void stocking(double length,boolean wrap){
        leg(length,.131,.151,CINNAMON,wrap);
    }
}
