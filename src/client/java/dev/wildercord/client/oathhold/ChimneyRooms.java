package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.RopeDogs;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Two guests with a view of the same chimney. The carved frames fit
 * around ordinary working beds. Leave a sleeping guest's head free.
 * Coordinates start on the inside face of the west wall, at floor level. */
final class ChimneyRooms {
    private ChimneyRooms(){}
    private static final int DARK=0x281421,BROWN=0x532625,COPPER=0x934325,
        BRIGHT=0xf6bf51,CREAM=0xffe3ac,SKY=0xfff5dc,INK=0x261020;
    private record Dye(int deep,int fold,int face,int silk){}
    private static final Dye RED=new Dye(0x510a21,0x84112a,0xb82339,0xe34243);
    private static final Dye JADE=new Dye(0x083339,0x03514c,0x11776b,0x2d9b83);
    private static final int GIFT=16;

    static int room(Minecraft mc,BlockPos corner){
        var l=mc.level;
        var a=corner.offset(1,7,0);
        var b=a.south();
        if(!l.hasChunkAt(a.north()) || !l.hasChunkAt(b.south()) ||
            !l.getBlockState(a).is(Blocks.BARREL) || !l.getBlockState(b).is(Blocks.BARREL) ||
            !l.getBlockState(b.above()).is(Blocks.LANTERN))return 0;
        int flags=0;
        for(int i=0;i<2;i++){
            var head=l.getBlockState(i==0?b.south():a.north());
            var foot=l.getBlockState(i==0?b.south().east():a.north().east());
            if(!(head.getBlock() instanceof BedBlock) || foot.getBlock()!=head.getBlock() ||
                head.getValue(BedBlock.FACING)!=Direction.WEST || foot.getValue(BedBlock.FACING)!=Direction.WEST ||
                head.getValue(BedBlock.PART)!=BedPart.HEAD || foot.getValue(BedBlock.PART)!=BedPart.FOOT)continue;
            flags|=1<<i;
            if(head.getValue(BedBlock.OCCUPIED))flags|=4<<i;
        }
        return flags==0?0:flags|(RopeDogs.book(mc.player).letters()?GIFT:0);
    }
    static void show(FairPaint d,double t,int flags,int k){
        if((flags&3)==0)return;
        d.push(.5,7,.5).yaw(PI*.5);
        for(int s:SIDE){
            int bit=s<0?1:2;
            if((flags&bit)==0)continue;
            d.push(s*1.5,0,0);
            bed(d,s<0?RED:JADE,(flags&(bit<<2))!=0,k,t+s*96);
            d.pop();
        }
        bureau(d,t,k,(flags&GIFT)!=0);
        floor(d,k);
        d.pop();
    }

    private static void bed(FairPaint d,Dye c,boolean occupied,int k,double t){
        d.box(0,2.818,1.062,1.321,.179,2.162,DARK);
        d.box(0,2.936,1.069,1.284,.081,2.067,COPPER);
        d.box(0,2.762,1.053,1.098,.125,1.926,c.deep);
        d.box(0,.155,1.981,1.181,.286,.13,DARK);
        d.box(0,.267,2.044,1.011,.081,.022,COPPER);
        // All four posts are tied into the timber, exactly outside the covers.
        for(int s:SIDE){
            d.box(s*.535,.174,1.021,.126,.184,1.841,BROWN);
            d.box(s*.54,2.589,1.05,.126,.318,2.004,c.fold);
            d.box(s*.609,2.689,1.025,.064,.046,1.933,BRIGHT);
            d.box(s*.603,2.473,1.028,.079,.052,1.961,CREAM);
            for(int j=0;j<2;j++){
                double z=j==0?.078:2.041;
                d.box(s*.584,1.467,z,.116,2.891,.134,BROWN);
                d.box(s*.564,1.409,z+.067,.058,2.819,.014,COPPER);
                d.box(s*.582,.138,z,.159,.276,.159,DARK);
                d.box(s*.582,2.665,z,.165,.363,.178,DARK);
                for(double y:new double[]{.257,2.474,2.748,2.916})
                    d.box(s*.582,y,z,.172,.058,.183,BRIGHT);
                if(k>1)d.box(s*.579,2.983,z,.119,.096,.134,GOLD);
            }
            d.push(s*.576,0,2.079);
            drape(d,s,c,t,k);
            d.pop();
            if(k>0){
                for(int j=0;j<8;j++){
                    d.push(s*.615,2.568,.219+j*.23).yaw(s*PI*.5).lean(PI*.25);
                    d.box(0,0,0,.103,.103,.031,BRIGHT);
                    d.box(0,0,.027,.048,.048,.022,c.fold);
                    d.pop();
                }
                // The bed puts the guest on the side, facing across
                // the pillow. Pull the folds against the back post at
                // eye level and let them fan back out near the rail.
                for(int j=0;j<5;j++){
                    double x=s*(.553-.033*j);
                    int a=j%2==0?c.face:c.fold;
                    d.box(x,1.473,.026+j*.018,.142-.021*j,1.859,.048,a);
                    for(int l=0;l<5;l++){
                        double u=l/4.;
                        d.box(x,2.03+l*.1,.026+j*(.018+.073*u*u),
                            .16-.02*j,.135,.145,a);
                    }
                }
            }
        }
        d.box(0,2.59,2.064,1.132,.341,.113,c.fold);
        d.box(0,2.706,2.138,1.068,.043,.041,BRIGHT);
        d.box(0,2.481,2.131,1.095,.043,.064,CREAM);
        for(int j=-3;j<=3;j++){
            d.push(j*.147,2.595,2.145).lean(PI*.25);
            d.box(0,0,0,.105,.105,.029,BRIGHT);
            d.box(0,0,.023,.057,.057,.024,j==0?c.deep:c.face);
            d.pop();
            if(k>0)d.box(j*.145,2.434,2.128,.037,.063,.042,BRIGHT);
        }
        // The hanging central swag and a small gilded keystone.
        for(int j=-3;j<=3;j++){
            double h=.233-.016*j*j;
            d.box(j*.057,2.434-h*.5,2.096,.07,h,.067,j%2!=0?c.fold:c.face);
            d.box(j*.057,2.428-h,2.132,.07,.047,.056,BRIGHT);
        }
        d.push(0,2.817,2.181).lean(PI*.25);d.box(0,0,0,.138,.138,.051,GOLD);d.pop();
        if(occupied)return;
        d.box(0,.792,.064,.974,.934,.126,BROWN);
        d.box(0,1.214,.053,1.044,.092,.117,COPPER);
        d.push(0,.723,.351).tip(-.357);
        d.box(0,0,0,.855,.309,.456,CREAM);
        d.box(0,.081,0,.791,.226,.427,SKY);
        d.pop();
        d.push(-.071,.838,.58).tip(-.222);
        d.box(0,0,0,.385,.366,.161,c.deep);
        d.box(0,0,.062,.349,.332,.113,c.face);
        flower(d,0,0,.134,.142,c.fold);
        d.pop();
        d.box(0,.566,1.367,1.053,.086,1.348,c.fold);
        d.box(0,.615,1.346,1.051,.047,1.351,c.face);
        d.box(0,.495,2.032,1.012,.258,.064,c.deep);
        d.box(0,.404,2.069,1.009,.047,.061,BRIGHT);
        d.box(0,.652,.769,1.074,.087,.162,c.silk);
        d.box(0,.697,.797,1.072,.026,.053,BRIGHT);
        for(int s:SIDE){
            d.box(s*.528,.474,1.358,.048,.336,1.328,c.fold);
            d.box(s*.561,.352,1.331,.021,.043,1.312,BRIGHT);
            d.box(s*.443,.643,1.396,.035,.016,1.16,BRIGHT);
        }
        if(k>0)for(int j=-1;j<=1;j++){
            for(int i=0;i<3;i++){
                d.push(j*.278,.655,1.059+i*.351).tip(-PI*.5).lean(PI*.25);
                d.box(0,0,0,.177,.177,.014,BRIGHT);
                d.box(0,0,.008,.131,.131,.016,c.fold);
                if((i+j)%2==0)d.box(0,0,.016,.075,.075,.015,c.silk);
                d.pop();
            }
            flower(d,j*.307,.516,2.078,.107,c.silk);
        }
    }
    private static void flower(FairPaint d,double x,double y,double z,double r,int col){
        d.push(x,y,z).lean(PI*.25);
        d.box(0,0,0,r,r,.023,BRIGHT);d.box(0,0,.016,r*.61,r*.61,.021,col);
        d.pop();
        for(int s:SIDE){
            d.box(x+s*r*.776,y,z,r*.31,r*.24,.033,CREAM);
            d.box(x,y+s*r*.776,z,r*.29,r*.32,.031,CREAM);
        }
    }
    private static void drape(FairPaint d,int side,Dye c,double t,int k){
        // Tie back the hem with a silk rope. The lower edge moves with
        // the curtain. The tie and the top rail stay fixed.
        int n=k<2?6:11;
        double breeze=.037*sin(t*.041+side);
        for(int j=0;j<n;j++){
            double u=j/(double)(n-1);
            double high=1.233+u*1.212;
            double x=side*(-.016-.134*u*u);
            double w=.139+.274*u*u;
            d.box(x,high,0,w,1.34/n+.041,.16,c.fold);
            d.box(x-side*w*.18,high,.081,w*.266,1.34/n+.035,.063,c.face);
            d.box(x-side*w*.481,high,.103,.046,1.34/n+.023,.052,BRIGHT);
            d.box(x+side*w*.317,high,.085,.045,1.34/n+.026,.047,c.deep);
            double y=.277+.924*u;
            double lift=breeze*(1-u);
            d.box(side*.053*(1-u)+lift,y,.018,.229-.121*u,1.039/n+.039,.168,c.fold);
            d.box(-.026*side+lift,y,.097,.069,1.039/n+.039,.048,c.face);
            d.box(-.068*side+lift,y,.117,.028,1.039/n+.027,.051,BRIGHT);
        }
        d.box(.045*side+breeze,.19,.025,.266,.063,.19,BRIGHT);
        d.box(0,1.224,.046,.225,.073,.232,GOLD);
        d.push(.038*side,1.248,.172).lean(breeze);
        d.box(0,-.096,0,.035,.183,.027,BRIGHT);
        d.box(0,-.219,0,.091,.093,.099,GOLD);
        d.box(0,-.326,0,.119,.139,.112,BRIGHT);
        d.box(0,-.389,0,.143,.041,.134,HONEY);
        d.pop();
    }

    private static void bureau(FairPaint d,double t,int k,boolean gift){
        d.box(0,.107,1.029,1.913,.161,.088,DARK);
        d.box(0,.544,1.037,1.946,.797,.066,BROWN);
        for(int i=0;i<2;i++){
            double y=.342+.384*i;
            d.box(0,y,1.077,1.753,.311,.063,COPPER);
            d.box(0,y+.012,1.097,1.637,.226,.061,BROWN);
            for(int s:SIDE){
                d.box(.133*s,y+.031,1.16,.039,.133,.075,GOLD);
                if(i==0)d.box(.898*s,.507,1.09,.052,.806,.047,DARK);
            }
            d.box(0,y-.029,1.19,.283,.044,.058,BRIGHT);
        }
        d.box(0,1.008,.555,2.079,.088,1.173,BROWN);
        d.box(0,1.038,1.145,2.053,.043,.042,COPPER);
        // Keep the light of the working lantern in the room.
        d.box(-.5,1.128,.5,.538,.058,.532,DARK);
        d.box(-.5,1.548,.5,.56,.091,.541,DARK);
        for(int s:SIDE)for(int j:SIDE)
            d.box(-.5+s*.24,1.347,.5+j*.23,.047,.438,.052,GOLD);
        // Dry flowers in a narrow-necked clay jar.
        d.push(.762,1.056,.434);
        turn(d,8,0x97553c,0,.123,.269,.153,.334,.081,.412,.079);
        d.box(0,.155,0,.288,.079,.289,CREAM);
        d.box(0,.424,0,.192,.048,.188,BRIGHT);
        for(int i=0;i<7;i++){
            double a=i*2.437,x=.211*sin(a),y=.836+.179*cos(i*2.18),z=.18*cos(a);
            rod(d,0x7f6822,.014,0,.4,0,x,y,z);
            d.box(x,y,z,.093,.091,.082,i%3==1?BRIGHT:SKY);
            if(k>0)d.box(x*.92,y+.059,z,.053,.067,.063,CREAM);
        }
        d.pop();
        d.push(.596,1.048,.857);
        turn(d,8,SKY,0,.096,.172,.12);
        rim(d,.132,.114,.023,.023,JADE.face,8);
        d.box(0,.169,0,.157,.014,.156,0x6a1b1a);
        d.pop();
        if(gift){
            // A copy made by Jules. It folds on the very same beat as
            // the page in the north square, even when that chunk sleeps.
            d.push(.106,1.074,.711).yaw(.032).scale(.144);
            d.push(0,-6.063,.316);
            PaperStair.show(d,t,0);
            d.pop();d.pop();
        }else{
            for(int j=0;j<2;j++){
                d.push(.071,1.09+.094*j,.667).yaw(j==1?-.086:.164);
                d.box(0,0,0,.596,.117,.492,j==0?JADE.fold:RED.deep);
                d.box(0,0,0,.551,.061,.501,CREAM);
                d.box(.072,.034,.216,.051,.034,.251,BRIGHT);
                d.pop();
            }
        }
        d.box(0,2.298,.217,1.919,.08,.568,DARK);
        d.box(0,2.337,.463,1.88,.064,.123,COPPER);
        for(int s:SIDE){
            d.box(s*.692,2.126,.052,.131,.343,.151,BROWN);
            rod(d,0x7f402b,.061,s*.692,1.991,.066,s*.692,2.281,.37);
            d.box(s*.692,1.964,.152,.137,.077,.043,BRIGHT);
        }
        // Five fingers pressed in red ink, and the room key.
        d.push(.114,2.64,.184).tip(-.142);
        d.box(0,0,0,.576,.583,.115,DARK);
        d.box(0,0,.067,.521,.526,.054,BRIGHT);
        d.box(0,0,.104,.448,.45,.046,CREAM);
        d.box(0,-.045,.135,.134,.126,.026,RED.fold);
        d.box(-.025,-.126,.134,.07,.066,.017,RED.fold);
        for(int i=0;i<5;i++){
            d.push(.013,-.026,.144).lean((i-1.667)*.528);
            double r=i>3?.098:.136;
            d.box(0,r,0,.031,i==2?.109:.078,.018,RED.fold);
            d.pop();
        }
        d.pop();
        d.push(-.519,2.468,.331).lean(PI*.5).scale(.617);
        HotelSign.smallKey(d,1,k);
        d.pop();
        int[] tones={RED.deep,JADE.fold,BROWN,0x254589};
        for(int i=0;i<4;i++){
            double h=.26+.191*abs(sin(i*1.85-.38)),x=.484+i*.102;
            d.box(x,2.36+h*.5,.17,.091,h,.296,tones[i]);
            d.box(x,2.301+h,.324,.091,.032,.029,BRIGHT);
            d.box(x,2.431,.329,.091,.022,.027,BRIGHT);
        }
        d.box(-.792,2.45,.178,.256,.244,.249,CREAM);
        for(int i=0;i<13;i++){
            double x=-.796+.093*sin(i*1.406);
            d.push(x,2.636-.066*i,.199+min(.334,.068*i)).lean(.484*sin(i*2.94));
            d.box(0,0,0,.143,.153,.122,i%3==0?0x69912e:0x34592d);
            d.pop();
        }
    }
    private static void floor(FairPaint d,int k){
        d.push(0,.018,3.53);
        d.box(0,0,0,4.71,.028,2.348,RED.deep);
        d.box(0,.019,0,4.564,.017,2.219,BRIGHT);
        d.box(0,.026,0,4.453,.016,2.108,RED.fold);
        for(int s:SIDE){
            d.box(0,.038,.874*s,4.194,.011,.037,RED.silk);
            d.box(2.089*s,.038,0,.032,.012,1.781,RED.silk);
            for(int j=-7;j<=7;j++){
                double z=j*.149;
                d.box(s*2.384,.002,z,.168,.022,.061,CREAM);
            }
            for(int j=-1;j<=1;j++){
                d.push(s*1.268+j*.344,.047,0).tip(-PI*.5).lean(PI*.25);
                d.box(0,0,0,.24,.24,.013,BRIGHT);
                d.box(0,0,.013,.142,.142,.014,RED.deep);
                d.pop();
            }
        }
        for(int j=0;j<2;j++){
            d.push(0,.055+.021*j,0).yaw(j*PI*.25);
            d.box(0,0,0,1.03,.014,1.03,GOLD);
            d.box(0,.01,0,.873,.014,.873,RED.face);
            d.pop();
        }
        d.push(0,.113,0).tip(-PI*.5);
        flower(d,0,0,0,.4,RED.deep);
        d.pop();
        if(k>0)for(int i=-9;i<=9;i++)for(int s:SIDE){
            d.push(i*.182,.05,s*.711).yaw(PI*.25);
            d.box(0,0,0,.083,.014,.083,BRIGHT);
            d.pop();
        }
        d.pop();
    }
}
