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
            .dye(COAT).to(0,.032,.023,.617,.502)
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
                .to(s*.214,.293,-.126,.148,.199);
            fur.start(MID,s*.239,.052,.118,.145,.2)
                .to(s*.32,.123,.091,.096,.153)
                .end(s*.392,.104,.046,.014,.022);
            fur.start(VELVET,s*.302,-.048,.061,.042,.067)
                .to(s*.246,.009,.119,.175,.189)
                .dye(MID).end(s*.393,.01,.092,.019,.034);
            fur.start(CINNAMON,s*.216,-.034,.209,.051,.063)
                .to(s*.214,.004,.232,.139,.124)
                .end(s*.189,.061,.221,.075,.062);
            // Short guard hairs fan out just below the eye. The dark
            // hooks leave a clear ledge above the pale side of the jaw.
            fur.start(VELVET,s*.398,.058,.122,.018,.029)
                .dye(COAT).to(s*.285,.095,.149,.136,.151)
                .dye(MID).to(s*.251,.149,.161,.108,.124);
            // Roots terminate inside the head, omit their buried end faces.
            fur.start(MID,s*.39,.154,.064,.026,.064)
                .to(s*.26,.177,.031,.114,.211);
            fur.start(0xc86b3c,s*.245,-.017,.266,.018,.029)
                .dye(0xffac57).to(s*.211,.027,.29,.099,.05)
                .dye(CINNAMON).end(s*.191,.068,.26,.075,.062);
            ear(s,t,joy);
            eye(s,blink,joy);
        }
        // Fold in the cheek fur just in front of the eyes.
        fur.start(SEAM,0,-.106,.252,.196,.151)
            .dye(CREAM).to(0,-.055,.234,.375,.188)
            .to(0,.014,.227,.482,.154)
            .dye(BLAZE).end(0,.082,.235,.334,.115);
        for(int s:BOTH){
            fur.start(CREAM,s*.159,-.021,.26,.089,.128)
                .to(s*.118,.051,.287,.157,.152)
                .dye(BLAZE).end(s*.117,.105,.272,.105,.091);
        }
        // Snout narrows towards the nose. The glint is on one facet only.
        fur.start(CREAM,0,-.021,.345,.208,.189)
            .to(0,.025,.331,.286,.242)
            .dye(BLAZE).to(0,.089,.325,.27,.232)
            .end(0,.124,.294,.164,.147);
        fur.start(0x100b19,0,.039,.447,.054,.064)
            .to(0,.071,.442,.099,.09)
            .dye(NOSE).to(0,.103,.433,.116,.108)
            .dye(HAIR).end(0,.122,.422,.086,.091);
        d.box(-.021,.108,.487,.034,.012,.009,0x99788a);
        d.box(-.037,.096,.486,.012,.013,.009,0x69556f);
        d.box(0,.029,.458,.011,.059,.013,NOSE);

        double pant=carrying || blanket?0:step(joy,.17,.41)*(.731+.269*sin(.39*t));
        double gap=blanket?.06:carrying?.093:chew*.072+.069*pant;
        d.push(0,0,.216).tip(.034+gap*3.3);
        fur.start(SEAM,0,-.085,.097,.147,.114)
            .dye(CREAM).to(0,-.044,.136,.209,.165)
            .dye(BLAZE).end(0,-.014,.123,.223,.209);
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
            rod(d,NOSE,.01,0,.003,.454,s*.038,-.01,.457);
            rod(d,NOSE,.01,s*.038,-.01,.457,s*.073,-.005,.45);
            rod(d,NOSE,.01,s*.073,-.005,.45,s*.092,.009,.437);
            d.box(s*.092,.015,.437,.012,.016+.01*joy,.014,NOSE);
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
        d.push(s*.222,.28,-.051)
            .lean(-s*(.071+.046*sin(t*.103+s)+.167*joy+.24*twitch))
            .tip(.043+.21*twitch+(s<0?.095:0));
        double y=s<0?.334:.322;
        fur.start(VELVET,0,-.04,0,.308,.221)
            .to(s*.012,.123,0,.226,.196)
            .dye(MID).to(s*.015,.22,.008,.123,.103)
            .dye(COAT).end(-s*.004,y,.02,.026,.039);
        fur.start(EAR,0,.015,.113,.183,.057)
            .to(s*.012,.13,.099,.148,.055)
            .dye(0xba5961).end(s*.002,y-.056,.067,.017,.029);
        fur.start(0xef886e,s*.01,.046,.135,.076,.023)
            .end(s*.018,.161,.105,.031,.014);
        fur.start(0x9b4e51,-s*.052,.034,.132,.063,.039)
            .dye(0xee886c).end(-s*.026,.156,.114,.014,.016);
        fur.start(MID,-s*.033,-.011,.135,.193,.092)
            .end(-s*.053,.087,.138,.074,.046);
        d.pop();
    }

    private void eye(int s,double blink,double joy){
        d.push(s*.132,.171,.235).yaw(s*.19).lean(-s*(.031+.084*joy)).scale(1.052,.909,.72);
        fur.start(COAT,0,-.059,-.027,.086,.102)
            .to(0,.021,-.013,.161,.099)
            .end(0,.085,-.047,.136,.121);
        double lift=s<0?.118:.137;
        d.push(-s*.025,lift+.022*joy,-.014).lean(s*(.39-.173*joy));
        fur.start(0xcb6331,-s*.012,-.023,.005,.056,.056)
            .dye(0xf4a343).to(0,.003,.006,s<0?.104:.075,.056)
            .dye(0xffc156).end(s*.008,.026,-.003,.043,.04);
        d.box(-s*.019,.009,.03,.027,.019,.011,0xffda78);
        d.pop();
        double open=1-blink;
        if(open>.035){
            d.push(0,0,0).scale(1,open,1);
            fur.start(NOSE,0,-.057,.012,.091,.046)
                .to(0,-.026,.011,.134,.061)
                .to(0,.043,.011,.121,.07)
                .end(-s*.008,.074,.014,.059,.033);
            fur.start(WHITE,0,-.049,.042,.068,.016)
                .to(0,-.029,.043,.101,.013)
                .end(0,.032,.042,.099,.013);
            fur.start(0xae5113,-s*.012,-.045,.054,.047,.015)
                .to(-s*.012,-.03,.054,.086,.016)
                .dye(0x5b2018).end(-s*.01,.047,.055,.083,.019);
            d.box(-s*.013,.017,.071,.056,.069,.017,0x150d1c);
            d.box(-s*.018,-.032,.07,.032,.017,.01,0xf89936);
            d.box(-.016,.032,.085,.028,.03,.012,WHITE);
            d.box(.014,-.008,.081,.014,.015,.011,0xffdef2);
            d.pop();
        }
        if(blink>.12){
            d.box(0,.042*open,.084,.118,.015,.013,NOSE);
        }
        d.pop();
    }

    void collar(int trust,double swing){
        // A soft roll of red wool caught under the brass loop. The
        // scallops sit over the neck, clear of the long white bib.
        fur.start(0x61152e,0,-.076,.002,.462,.451)
            .dye(0x971426).to(0,-.058,.002,.492,.492)
            .dye(0xde0923).to(0,.023,0,.495,.464)
            .dye(0x840d24).end(0,.048,0,.461,.418);
        for(int s:BOTH){
            d.push(s*.107,-.017,.233).yaw(s*.27).lean(s*.146);
            fur.start(0x640e24,0,-.062,0,.119,.038)
                .dye(0xa60f1e).to(s*.019,-.044,.008,.166,.057)
                .dye(0xe31222).to(0,-.003,.014,.155,.074)
                .dye(0xfa2a28).to(-s*.009,.036,.006,.136,.058)
                .dye(0xb61223).end(s*.001,.048,-.004,.118,.039);
            fur.start(0xbe1124,s*.085,-.039,-.027,.064,.037)
                .dye(0x940c24).to(s*.078,-.012,-.007,.081,.05)
                .dye(0xfb1c20).end(s*.061,.041,-.018,.079,.039);
            d.pop();
        }
        d.push(0,-.022,.258).lean(swing);
        fur.start(0x65200a,0,-.09,.018,.041,.032)
            .dye(0xe68c0e).to(0,-.031,.012,.071,.048)
            .dye(0xffce32).to(0,.036,.008,.056,.042)
            .dye(0x803819).end(0,.05,-.01,.051,.041);
        d.box(-.014,.009,.033,.013,.062,.01,0xfff7a3);
        d.push(0,-.111,.059).scale(trust>0?1.051:.996);
        fur.start(0x6c301a,0,-.062,0,.069,.071)
            .to(0,-.042,0,.12,.117)
            .dye(0x542023).to(0,-.031,0,.148,.146)
            .dye(0xe7860a).to(0,-.014,0,.164,.156)
            .dye(0xffac08).to(0,.034,0,.142,.144)
            .dye(0xf9d834).end(0,.068,0,.068,.074);
        d.box(-.024,.021,.076,.038,.025,.01,WHITE);
        d.box(-.033,.007,.078,.012,.017,.01,CANDLE);
        d.box(.013,-.016,.079,.099,.013,.011,0x53142c);
        d.box(.039,-.013,.081,.021,.027,.01,0x400b24);
        d.box(.003,-.047,.064,.017,.037,.012,0x5a201b);
        if(trust>=7){
            d.box(.012,.001,.08,.018,.086,.011,WHITE);
            d.box(.012,.001,.08,.078,.017,.011,WHITE);
        }
        d.pop();
        d.pop();
        // Keep the seven visits visible, including after he earns his bow.
        for(int n=0;n<trust;n++){
            double a=(n%2==0?1:-1)*(.239+.234*(n/2));
            d.push(.267*sin(a),-.006,.27*cos(a)).yaw(a);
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
        // Cream bib and two jagged breaks at each shoulder. The tips
        // cross the chest as the bell swings away from the collar.
        fur.start(0xe9bfa0,0,-.245,.252,.012,.046)
            .dye(CREAM).to(0,-.081,.24,.206,.111)
            .to(0,-.03,.237,.246,.112)
            .to(0,.046,.228,.307,.119)
            .dye(BLAZE).end(0,.116,.181,.246,.096);
        for(int s:BOTH){
            fur.start(CREAM,s*.164,-.058,.228,.015,.028)
                .dye(BLAZE).to(s*.131,.019,.225,.106,.104)
                .to(s*.08,.092,.19,.112,.091);
            fur.start(0xf1c799,s*.112,-.134,.259,.013,.018)
                .dye(CREAM).end(s*.09,.023,.241,.103,.114);
            fur.start(0xeac4a8,s*.144,-.098,.224,.021,.046)
                .dye(BLAZE).to(s*.121,.024,.242,.099,.094);
            fur.start(MID,s*.25,-.048,.06,.04,.044)
                .to(s*.163,.158,.017,.117,.181);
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
        fur.start(VELVET,s*.32,.086,-.024,.148,.211)
            .to(s*.349,.17,.003,.309,.356)
            .dye(COAT).to(s*.357,.332,.007,.314,.381)
            .dye(MID).to(s*.343,.478,-.037,.249,.286)
            .end(s*.279,.526,-.103,.138,.167);
    }

    void leg(double length,double width,double depth,int coat,boolean wrap){
        fur.start(coat,0,-length-.034,0,width*.7,depth*.71)
            .to(0,-length*.82,0,width*.93,depth*.97)
            .to(0,-length*.28,0,width*1.18,depth*1.16)
            .end(0,.05,0,width*.88,depth*.83);
        if(coat!=CINNAMON)return;
        // A pointed dark sock falls across the gold. Leave the bandage
        // wound around the lower half of the original injured foreleg.
        fur.start(VELVET,.015,-length*.369,depth*.393,.025,.036)
            .dye(COAT).to(.008,-length*.172,depth*.361,.096,.062)
            .to(-.004,.021,0,width*.889,depth*.881);
        fur.start(0xffb371,-.033,-length*.883,depth*.389,.032,.021)
            .end(-.038,-length*.337,depth*.416,.052,.032);
        if(wrap){
            d.push(0,-length*.625,0).lean(-.069);
            fur.start(SEAM,0,-.082,0,.138,.157)
                .dye(LINEN).to(0,-.053,0,.151,.171)
                .dye(BLAZE).to(0,-.018,0,.156,.176)
                .dye(SEAM).to(0,-.006,0,.153,.172)
                .dye(BLAZE).to(0,.043,0,.161,.178)
                .dye(LINEN).end(0,.076,0,.159,.176);
            d.push(0,.018,.006).lean(.239);
            fur.start(0xc28567,0,-.034,0,.172,.181).end(0,-.019,0,.174,.189);
            fur.start(BLAZE,0,-.014,0,.165,.182).end(0,.019,0,.16,.186);
            d.pop();
            d.pop();
        }
    }

    void paw(){
        fur.start(0xa45639,0,-.054,.021,.142,.162)
            .dye(CINNAMON).to(0,.012,.026,.169,.212)
            .dye(0xffbd83).end(0,.073,.017,.128,.142);
        for(int i=-1;i<2;i++){
            double x=i*.059,z=i==0?.127:.115;
            fur.start(0x74382b,x,-.055,z,.052,.064)
                .dye(0xd98958).to(x,-.04,z,.056,.079)
                .dye(0xffbd83).to(x,-.008,z,.059,.092)
                .dye(0xffdaaa).end(x,.047,z-.022,.05,.075);
            if(i!=0){
                double h=.541*x;
                d.panel(d.pos(h-.005,-.048,z+.046),d.pos(h+.005,-.048,z+.046),
                    d.pos(h+.004,.004,z+.054),d.pos(h-.004,.004,z+.054),0x915034);
            }
        }
    }

    // The tail hooks high over his back when walking, to one side when
    // seated, and unrolls in the wake as the paws start to paddle.
    // The last white tuft points back down towards the shoulder. Sample
    // the bend halfway between adjoining directions, even during a shake.
    private static final double PITCH=.078;
    private static final double[] ARC={
        -1.46,-1.538,-1.55,-1.47,-1.281,-1.072,-.839,-.558,-.287,
        .013,.284,.573,.883,1.194,1.527,1.876,2.226,2.594};
    private static final double[] WIDTH={
        .122,.147,.167,.18,.192,.201,.208,.21,.211,
        .213,.215,.219,.222,.218,.21,.191,.158,.103,.019};
    private static double angle(int i,double t,double lift,double joy){
        return (ARC[i]+PI*.5)*lift+(.044+.153*joy)*sin(.367*t-.316*i);
    }
    void tail(double t,double sit,double joy,boolean swim,double shake){
        double lift=swim?.071:1;
        d.push(.093,0,0).yaw((1-sit)*1.19+.177*sin(.226*t)+.14*shake)
            .tip((1-lift)*.18).lean(.102*sin(.251*t)-PI*.5);
        fur.start(COAT,0,-.039,0,WIDTH[0],WIDTH[0]*.9);
        double x=0,y=0,a=angle(0,t,lift,joy);
        double prior=0;
        for(int i=0;i<ARC.length;i++){
            double next=i+1==ARC.length?a:angle(i+1,t,lift,joy);
            double mid=(a+next)*.5;
            int outer=i<8?COAT:i==8?LINEN:i<12?CREAM:BLAZE;
            int inside=i<8?COAT:i<10?MID:i<12?0x574156:i<13?0xa47775:i<15?LINEN:CREAM;
            // The points are part of the skin. Ease the root of each
            // lock outwards only, so the inner bend remains continuous
            // when he rolls the tail back or straightens it to swim.
            double lock=switch(i){
                case 5->.021;
                case 8->.024;
                case 10->.019;
                case 12->.027;
                case 13->.018;
                case 15->.042;
                case 16->.022;
                case 17->.013;
                default->0;
            };
            if(lock>0){
                double at=(i==8 || i==13)?.382:.612;
                double tilt=prior+(mid-prior)*at;
                double width=WIDTH[i]+(WIDTH[i+1]-WIDTH[i])*at;
                double r=lock*(.37+.63*lift);
                double u=x-PITCH*at*sin(a)+.5*r*cos(tilt);
                double v=y+PITCH*at*cos(a)+.5*r*sin(tilt);
                int crest=i==8?COAT:i==12?CREAM:i>=13?WHITE:outer;
                fur.dye(crest).bend(u,v,width+r,.883*width+.25*r,tilt,inside);
            }
            x-=PITCH*sin(a);
            y+=PITCH*cos(a);
            double width=WIDTH[i+1];
            fur.dye(outer).bend(x,y,width,.9*width,mid,inside);
            prior=mid;
            a=next;
        }
        fur.close();
        d.pop();
    }

    void stocking(double length,boolean wrap){
        leg(length,.14,.155,CINNAMON,wrap);
    }
}
