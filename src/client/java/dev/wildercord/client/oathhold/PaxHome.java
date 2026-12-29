package dev.wildercord.client.oathhold;

import dev.wildercord.folk.PaxNest;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The heel is a little house. The ankle bends backwards, the toe
 * flares and the cuff folds over a dark hollow. All in hearth space. */
record PaxHome(int x,int z,double y,double turn,int cloth,int caller,long cue){
    private static final int SOLE=0x36242b,SOOT=0x211c2c,OX=0x823d2b,HEEL=0x5a3030,TOE=0xb65930,
        RED=0xc32d39,LINEN=0xffe6b3,GILT=0xffb13b,COPPER=0x934524,SILVER=0x8fcadb,
        LIGHT=0xffda70,PEACH=0xef917d,WHITE=0xfff5ec;
    private static final int[] SIGNS={1,2,4,8};
    private static final double[] PX={-1,-.74,.69,1,1,.69,-.74,-1},PZ={-.52,-1,-1,-.5,.5,1,1,.52};
    private static final int[] SHADE={146,122,155,198,229,255,226,188};
    private record Course(double y,double x,double width,double depth,int dye){}
    private static final Course[] COURSES={
        new Course(.002,.012,.353,.182,SOLE),new Course(.061,.008,.371,.195,SOLE),
        new Course(.074,.008,.377,.197,COPPER),new Course(.097,.009,.37,.198,HEEL),
        new Course(.138,.009,.373,.196,OX),new Course(.184,.002,.361,.19,TOE),
        new Course(.219,-.019,.316,.175,TOE),new Course(.242,-.064,.252,.162,OX),
        new Course(.289,-.125,.192,.15,OX),new Course(.354,-.165,.16,.15,OX),
        new Course(.432,-.195,.149,.15,HEEL),new Course(.542,-.182,.158,.154,OX),
        new Course(.565,-.182,.165,.163,GILT),new Course(.576,-.186,.18,.176,RED),
        new Course(.633,-.186,.181,.177,RED),new Course(.654,-.186,.17,.165,LINEN),
        new Course(.664,-.186,.125,.122,LINEN),new Course(.602,-.186,.109,.106,SOLE),
    };
    static @Nullable PaxHome extract(Player p,QuiltFire.Spread fire,List<CampCanvas.Tile> squares,double dist){
        if(dist>24*24)return null;
        var nest=PaxNest.frame(p);
        if(nest==null || nest.start()!=fire.start())return null;
        BlockPos spot=nest.stage(),origin=fire.hearth().pos();
        int x=spot.getX()-origin.getX(),z=spot.getZ()-origin.getZ();
        if(spot.getY()!=origin.getY() || abs(x)>2 || abs(z)>2 || spot.equals(origin)
            || !QuiltFire.floor(p.level(),spot))return null;
        boolean quilt=false;
        for(var tile:squares)if(tile.s().at(origin,fire.side()).equals(spot)){quilt=true;break;}
        int lateral=switch(fire.side()){case 1->-z;case 2->-x;case 3->z;default->x;};
        return new PaxHome(x,z,quilt?.062:.002,fire.side()*PI/2-.22*signum(lateral),nest.cloth(),nest.caller(),
            nest.feed()<0?-1:nest.feed()-nest.start());
    }
    private static void leather(FairPaint d){
        var lower=new Vector3f[8];
        var upper=new Vector3f[8];
        boolean first=true;
        for(var c:COURSES){
            for(int i=0;i<8;i++)upper[i]=d.pos(c.x+PX[i]*c.width,c.y,PZ[i]*c.depth);
            if(!first)for(int i=0;i<8;i++){
                int next=(i+1)&7;
                d.panel(lower[i],upper[i],upper[next],lower[next],tone(c.dye,SHADE[i]));
            }
            first=false;
            var swap=upper;upper=lower;lower=swap;
        }
        var centre=d.pos(-.186,.594,0);
        for(int i=0;i<8;i++)d.panel(centre,lower[(i+1)&7],lower[i],centre,SOOT);
    }
    void draw(FairPaint d,double t,double distance){
        double open=span(t,30,48,QuiltFire.ROLL-44,QuiltFire.ROLL-30);
        if(open<.02)return;
        d.push(x,y,z).yaw(turn).scale(.82+.18*open,open,.82+.18*open);
        d.push(0,0,-.082);
        if(distance<16*16)leather(d);
        else{
            d.box(0,.102,0,.682,.2,.354,OX);
            d.box(-.168,.383,0,.3,.405,.28,HEEL);
            d.box(-.168,.584,0,.34,.102,.307,RED);
        }
        double meal=cue<0?-1:t-cue;
        boolean quiet=(cloth&(caller<<4))!=0;
        double period=quiet?172:113;
        double stay=span(t%period,6,23,period-28,period-8);
        double listen=span(meal,0,9,92,104);
        double window=max(stay,listen);
        d.box(-.19,.428,.154,.201,.171,.036,SOLE);
        d.box(-.19,.429,.176,.162,.132,.015,window>.23?LIGHT:COPPER);
        d.box(-.19,.34,.184,.227,.024,.068,TOE);
        d.box(.128,.115,.189,.14,.172,.024,SOOT);
        d.box(.128,.022,.215,.156,.035,.064,COPPER);
        if(distance<16*16){
            d.box(-.19,.432,.189,.018,.146,.014,SOLE);
            d.box(-.19,.443,.192,.153,.013,.015,SOLE);
            for(int s=-1;s<=1;s+=2){
                d.push(-.19+s*(.105+.013*window),.496,.207).lean(s*window*.141);
                d.box(-s*.039,-.065,0,.083-.04*window,.147,.021,RED);
                d.box(-s*.06,-.103,.014,.02,.075,.009,brighten(RED,25));
                d.box(-s*.039,-.075,.018,.07-.032*window,.014,.008,GILT);
                d.pop();
            }
            // A hinged door with a brass button. The spoon holds it open.
            d.push(.061,.112,.209).yaw(-.2-1.08*window);
            d.box(.066,0,0,.131,.152,.019,TOE);
            d.box(.11,-.009,.016,.023,.025,.013,GILT);
            d.pop();
            d.push(-.042,.13,.224).lean(-.28);
            d.box(0,-.02,0,.014,.165,.015,SILVER);
            d.box(0,.065,0,.046,.084,.014,SILVER);
            d.box(0,.065,.009,.028,.055,.01,WHITE);
            d.pop();
            if((cloth&(caller<<8))!=0){
                d.push(-.29,.647,-.015).lean(.294);
                d.box(0,.041,0,.013,.18,.011,SILVER);
                d.box(0,.15,0,.034,.063,.016,WHITE);
                d.box(0,.15,.009,.017,.034,.009,SOOT);
                d.line(0,.15,.019,.07,.102,.03,.006,RED);
                d.line(.07,.102,.03,.106,.002,.03,.005,RED);
                d.pop();
            }else{
                d.box(-.292,.691,.024,.014,.159,.023,COPPER);
                d.push(-.292,.751,.024).yaw(.12*sin(.105*t));
                d.box(.057,0,0,.109,.059,.015,RED);
                d.box(.111,-.013,0,.047,.041,.014,RED);
                d.patch(.055,.032,0,.103,.023,GILT);
                d.pop();
            }
            if(distance<11*11){
                for(int j=0;j<3;j++){
                    double bx=.136-.073*j,by=.254+.05*j;
                    int thread=(cloth&(caller<<8))==0?LINEN:SILVER;
                    d.line(bx,by,-.123,bx-.076,by+.049,.123,.009,thread);
                    d.line(bx-.004,by,.123,bx-.082,by+.056,-.123,.009,thread);
                    for(int side=-1;side<=1;side+=2)d.box(bx,by,.123*side,.029,.019,.027,GILT);
                }
                for(int j=-3;j<=3;j++)d.box(j*.076,.084,.2,.031,.01,.008,LINEN);
            }
        }
        d.pop();
        if(distance<14*14){
            d.box(.016,.019,.391,.183,.028,.079,SOLE);
            d.box(.016,.035,.391,.146,.012,.055,TOE);
            if(meal>=0 && meal<55){
                double f=step(meal,0,11);
                d.box(.016,.054+.138*(1-f),.391+.063*(1-f),.031,.022,.028,GILT);
            }
            int n=Integer.bitCount(cloth&15),i=0;
            for(int sign:SIGNS)if((sign&cloth)!=0){
                double at=n<2?-.084:-.306+i*.612/(n-1);
                boolean q=(cloth&(sign<<4))!=0;
                double eat=sign==caller?span(meal,7,25,72,95):0;
                mouse(d,at,sign,t+i*21,q,eat,distance<9*9);
                i++;
            }
        }
        d.pop();
    }
    private static void mouse(FairPaint d,double x,int sign,double t,boolean quiet,double eat,boolean close){
        int coat=switch(sign){case 2->0xa66a43;case 4->0x554554;case 8->0xf9e9d5;default->0x8e8ca2;};
        double cycle=quiet?175:124;
        double f=t%cycle;
        double listen=span(f,43,51,67,80);
        double run=span(f,4,17,24,38);
        double speed=quiet?.73:1;
        double gait=sin(t*.83);
        double tx=x+.019*run*speed*signum(-x),tz=.22+.056*run;
        double home=1-eat;
        double xx=tx*home+.016*eat,zz=tz*home+.29*eat;
        double watch=home*listen;
        double bow=.16*eat*(1+cos(t*.72));
        d.push(xx,.047+.005*run*abs(gait),zz).yaw(-x*home*1.18+.095*watch);
        d.push(0,0,0).tip(.076-.45*watch);
        d.box(0,0,-.016,.097,.077,.121,tone(coat,195));
        d.box(0,.017,-.018,.093,.067,.096,coat);
        d.push(0,.014,.041).tip(bow-.045*listen);
        d.box(0,.011,.009,.077,.065,.072,coat);
        d.box(0,-.003,.046,.048,.037,.034,brighten(coat,35));
        d.box(0,-.003,.063,.021,.017,.014,PEACH);
        for(int i=-1;i<=1;i+=2){
            double twitch=sin(t*.39+i)*.005*listen;
            d.box(i*.036,.047+twitch,-.009,.039,.043,.025,coat);
            d.box(i*.036,.048+twitch,.005,.022,.026,.009,PEACH);
            d.box(i*.027,.019,.046,.012,f<3?.004:.019,.011,SOOT);
            if(close){
                d.line(i*.014,-.005,.059,i*.063,-.014,.071,.002,LINEN);
                d.line(i*.012,-.006,.061,i*.061,.008,.075,.002,LINEN);
            }
        }
        d.pop();
        d.pop();
        for(int foot=-1;foot<=1;foot+=2){
            double stride=run*.017*gait*foot;
            d.box(foot*.027,-.037,-.047+stride,.026,.022,.039,PEACH);
            d.box(foot*.024,-.039+watch*.037,.033-stride,.021,.016,.027,PEACH);
        }
        if(close){
            double curl=.064+.012*sin(t*.13);
            d.line(.012,-.018,-.063,.06,-.039,-.096,.006,PEACH);
            d.line(.06,-.039,-.096,curl+.035,-.04,-.077,.005,PEACH);
            d.line(curl+.035,-.04,-.077,curl+.026,-.04,-.053,.004,PEACH);
        }
        d.pop();
    }
}
