package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** On each side of the sun a courier carries one end of the same sash.
 * Face the stone from the north. Positive z is out from the goldwork. */
final class SwallowCarving {
    private SwallowCarving(){}
    static final int BONE=0xf6e7c8,CLOUD=0xfffaf0,BRONZE=0xbd7132;
    static void courier(FairPaint d,boolean fine){
        // The ends of the fork are separate and the inner flight
        // feathers end in an overlapping fan beneath the primaries.
        stem(d,0x98705e,.48,6,7.18,4.53,.31,.34,9.00,4.14,.34,.34,10.64,4.15,.36,.25,12.83,4.85,.36,.015);
        stem(d,BONE,.66,6,7.3,4.65,.44,.28,8.94,4.32,.44,.265,10.64,4.33,.43,.173,12.92,4.90,.38,.019);
        stem(d,0xe1b88a,.66,6,7.6,4.18,.352,.28,9.3,4.11,.41,.26,11.00,3.82,.401,.189,12.75,2.92,.405,.018);
        stem(d,CLOUD,.68,6,7.6,4.39,.47,.21,9.3,4.19,.48,.186,11.04,3.95,.473,.119,12.75,2.95,.433,.01);
        // Far wing dips towards the wave. The long white tail above it
        // passes through the gap between the sun and the headland.
        for(int j=0;j<4;j++)plume(d,j<2?0xe9b460:SILK,RIM,6.36+j*.2,4.39,.28,8.5+j*.827,2.12+j*.183,
            .349,.966-.138*j,-.23,fine && j==0);
        stem(d,0xb69383,.54,7,5.02,5.46,.31,.21,5.91,4.73,.35,.63,6.68,4.41,.326,.71,8,4.10,.332,.49,9.59,4.07,.33,.03);
        stem(d,BONE,.54,8,5.02,5.44,.451,.16,5.87,4.97,.449,.571,6.74,4.61,.47,.625,8.04,4.31,.437,.475,9.61,4.20,.38,.02);
        stem(d,CLOUD,.49,6,5.09,5.23,.538,.139,5.87,4.86,.68,.427,6.61,4.43,.639,.353,7.94,4.17,.55,.03);
        // Lead feather, then shorter, folded vanes. Root flashes.
        stem(d,BRONZE,.55,7,6.64,4.81,.38,.55,7.17,6.02,.36,.74,8.97,6.78,.374,.46,11.21,7.862,.359,.033);
        for(int j=0;j<6;j++){
            double a=j*.195;
            double x=11.42-j*.571,y=7.91-j*.576;
            plume(d,j==0?0xffdca1:j%2==0?BONE:CLOUD,BRONZE,
                6.22+a,5.04-a*.38,.44+.043*j,x,y,.48+.046*j,1.04-j*.081,-.24,fine);
        }
        stem(d,CLOUD,.64,6,6.45,4.87,.572,.33,7.22,6.27,.584,.398,8.98,7.11,.531,.218,11.4,7.93,.449,.019);
        for(int j=0;j<4;j++)plume(d,j%2==0?CLOUD:BONE,SILK,6.23+j*.174,4.8,.702,
            7.182+j*.38,6.13-j*.277,.717,.6,-.089,false);
        // Raised head and a red ribbon folded back under the beak.
        oval(d,BONE,5.368,5.498,.55,.649,.481,.323,9);
        stem(d,CLOUD,.62,6,4.769,5.487,.688,.079,5.11,5.756,.698,.191,5.45,5.712,.715,.238,5.92,5.44,.652,.097);
        oval(d,0x2d1c2e,5.178,5.568,.871,.109,.118,.077,7);
        if(fine)oval(d,CLOUD,5.144,5.624,.948,.033,.034,.03,5);
        shard(d,HONEY,BRONZE,4.976,5.434,.714,4.313,5.263,.782,.324,.17,fine);
        stem(d,0x9b1623,.57,6,4.66,5.30,.592,.071,4.47,4.12,.548,.178,3.97,3.84,.583,.213,
            3.47,3.99,.589,.204,2.92,4.53,.576,.21,2.31,4.76,.587,.191,1.84,4.52,.471,.05);
        stem(d,0xff4320,.59,6,4.604,5.32,.677,.068,4.411,4.29,.698,.148,3.967,4.006,.708,.146,
            3.543,4.137,.703,.142,2.95,4.702,.688,.146,2.353,4.828,.726,.141,1.82,4.55,.644,.014);
        stem(d,VERMILION,.56,6,4.63,5.29,.673,.047,4.715,4.382,.637,.12,4.57,3.611,.623,.159,
            4.89,3.436,.618,.166,5.43,3.365,.619,.04);
    }

    static void breakers(FairPaint d,boolean fine){
        // Curled tidal heads above three layers of falling water.
        for(int n=0;n<3;n++){
            double size=n==0?1:n==1?.73:.49;
            double x=n==0?.15:n==1?7.39:13.02;
            d.push(x,.473,n==0?.209:n==1?.231:.246).scale(n==1?-size:size,size,1);
            for(int k=0;k<3;k++){
                double y=k*.396;
                int ink=k==0?0x084478:k==1?0x1287a2:0x42bec0;
                stem(d,ink,.356,6,.00,y+.205,.064,.09,.78,y+.204,.08,.252,1.65,y+.646,.094,.517,
                    2.33,y+.829,.094,.637,3.13,y+.616,.072,.478,
                    4.21,y+.206,.06,.237,5.98,y+.086,.029,.037);
            }
            stem(d,0xc7873b,.387,5,1.465,2.116,.224,.142,2.18,2.709,.251,.146,4.292,1.73,.111,.099,7.354,.77,.116,.047);
            stem(d,0xd8c4af,.434,7,.588,1.953,.24,.049,.487,2.508,.268,.215,.986,2.934,.247,.36,
                1.761,2.97,.212,.399,2.48,2.724,.224,.374,3.93,1.93,.236,.184,5.791,1.27,.248,.035);
            stem(d,CLOUD,.543,7,.67,1.986,.28,.04,.50,2.528,.326,.154,.958,3.056,.332,.255,
                1.691,3.096,.349,.265,2.528,2.88,.312,.266,3.799,2.17,.28,.123,5.67,1.33,.266,.018);
            stem(d,0x91ede6,.609,6,1.12,2.04,.283,.02,1.59,2.62,.312,.137,2.37,2.43,.273,.176,
                3.447,1.43,.344,.296,4.397,.935,.341,.092,5.21,1.18,.321,.021);
            if(fine){
                for(int i=0;i<5;i++){
                    oval(d,i%2==0?CLOUD:0xa6ecf9,2.216+.416*i,2.63-.425*i+.081*cos(i*4),.423,.095+i*.016,.083+i*.014,.062,6);
                }
            }
            d.pop();
        }
    }
}
