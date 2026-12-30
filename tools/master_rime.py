"""The winter teacher. An ice comb on either side of the knot, a fur
cape over articulated blue feathers and three separate levels of hems."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,sheath
from master_needle import S,Loom,cheeks,cap,limb,stockings,torso,belt,tassel
from master_tailor import gem


def frost(p):
    colours(p,{
        'skin':'9c5252 e19a7c ffb28f ffd6ba ffe3c8',
        'brow':'352837 564052 694f61 94656b b98a85',
        'snow':'604f67 978799 c9bbca f0e4ea fff6f3',
        'winter':'596889 98a7ca c0cbea e3e6f8 f5f4fa',
        'fur':'aa98ac d8c7d1 f7e6e1 fff6e8 fffffd',
        'lake':'17213a 283e66 4566a2 6797d7 99ccff',
        'midnight':'0f0d1b 191726 282437 403a4b 655664',
        'sleet':'385582 608ac0 8ebee4 c1dff0 f4ffff',
        'boot':'201a22 322833 43343a 544344 745e62',
        'moon':'695966 988796 b9afb8 e9dce0 fff9fa'
    })
    def flake(a,x,y,r):
        for i in range(8):
            si,co=sin(i*pi/4),cos(i*pi/4)
            def at(t,u=0):return x+(t*co-u*si)*r,y+(t*si+u*co)*r
            a.line('fur',at(.0),at(1.08),r=1)
            for s in S:a.line('moon',at(.501),at(.722,s*.223),r=1)
        a.dot('fur',x,y,4,1)
    a=Loom(p,'flake',39,48,'midnight',2,12)
    flake(a,19,24,16.1)
    a=Loom(p,'frost_blue',37,92,'lake',2)
    flake(a,18,77,12.6)
    a.outline('winter',2,4)
    for k in range(2):
        a=Loom(p,'running_ice'+str(k),24,58,'winter',2+k,9)
        a.fill('sleet',(0,47),(8,47),(12,42),(16,45),(22,45),(23,57),(0,57),v=2)
        a.line('winter',(0,51),(5,51),(9,48),(15,48),(15,44),(11,44),(11,46),r=1,v=4)
        a.line('winter',(14,53),(21,53),(21,49),(19,49),v=4,r=1)
        a.outline('fur',2)
    a=Loom(p,'mantilla',16,32,'winter',3,8)
    a.line('winter',(0,27),(14,27),v=1,r=1)
    a.outline('fur',2)
    a=Loom(p,'overfall',24,40,'winter',3,13)
    for j in (20,32):
        a.line('winter',(1,j+6),(10,j+2),(22,j-7),r=2,v=2)
        a.line('snow',(1,j+4),(10,j),(22,j-9),v=4)
    a.fill('winter',(0,26),(12,16),(23,0),(23,14),(12,23),(0,29),v=4)
    a.outline('snow',1,4)
    a=Loom(p,'shards',12,21,'lake',3,0)
    a.fill('sleet',(0,2),(6,6),(6,19),(0,20),v=2)
    a.line('floe',(6,0),(6,20))
    a.outline('fur',1)
    a=Loom(p,'mantle_lock',13,13,'fur',2,0)
    a.fill('fur',(0,7),(3,3),(5,4),(9,0),(12,1),(12,7),(9,9),(7,6),(4,12),(0,9),v=3)
    a.fill('fur',(0,12),(0,5),(2,8),(5,8),(3,11),(9,8),(9,10),(12,9),(12,12),v=1)
    a.line('fur',(3,2),(7,2),(8,1),(10,1),v=4)


def comb(p):
    h=p.head
    p.hair='brow'
    cheeks(p,1.83,.838,.122,9,-.017,smile=-2,jaw=.307)
    # Raise the roots away from the brows. A short V under the
    # parting leaves skin between two more forward temple locks.
    bands(h,'snow',R(.471,2.53,1.478,.343,0,.804),
          R(2.997,3.4,2.288,.497,0,.687),R(3.901,3.314,2.212,.49,0,.578))
    bands(h,'snow',R(3.172,3.24,3.18,.592,0,.012),R(3.674,3.484,3.469,.633),
          R(4.219,2.831,2.731,.501))
    for s in S:
        cut(h,'snow',R(1.744,.502,1.219,.124,s*p.hx*.501,-.727),
            R(3.479,.795,2.491,.217,s*1.419,-.527))
    for i,(y,w) in enumerate(((4.146,2.33),(4.473,2.212),(4.703,1.606))):
        bevel(h,'moon' if i==1 else 'snow',-.073,y,.647,w,.415,w)
    for s in S:
        h.path('snow',[(.148*s,3.419,-1.69),(s*.531,3.546,-1.81),(s*.947,3.483,-1.742),
                       (s*1.163,2.926,-1.606),(s*1.291,1.894,-1.489),
                       (s*1.449,1.024,-1.478),(s*1.629,.468,-1.409)],.476,.623,.123)
        strip(h,'moon',(1.191*s,3.281,-1.409),(s*1.333,1.416,-1.659),.372,.442,end=(.183,.254))
        strip(h,'snow',(1.614*s,2.118,-.997),(s*2.214,1.476,-.815),.46,.61,end=(.16,.23))
        strip(h,'snow',(s*1.256,3.07,-.983),(s*1.482,-1.948,-1.186),.591,.811,end=(.356,.512))
        strip(h,'snow',(s*.449,3.623,-1.959),(s*1.064,3.148,-1.922),.249,.244,end=(.361,.414))
        strip(h,'moon',(s*.988,3.141,-1.942),(s*1.337,2.472,-1.832),.251,.166,end=(.073,.089))
        # A flyaway and its cool reflected edge lie above the eyebrow.
        strip(h,'snow',(.568*s,3.558,-1.923),(.989*s,2.81,-1.779),.358,.214,end=(.113,.078))
        strip(h,'winter',(1.223*s,2.473,-1.864),(1.441*s,1.536,-1.768),.086,.139,end=(.057,.041))
        # Each comb is a forked blue crystal, broadly wedged at the root.
        for x,y,u,v in [(1.427,2.645,2.828,6.163),(1.541,2.289,3.931,3.664),(1.611,2.174,3.268,2.382)]:
            a=(s*x,y,.294)
            b=(s*u,v,.121)
            strip(h,'lake',a,b,1.073,.852,end=(.211,.167))
            strip(h,'sleet',(a[0],a[1],-.029),(b[0],b[1],-.079),.812,.33,end=(.042,.062))
            strip(h,'floe',(a[0]-.131*s,a[1],-.231),(b[0],b[1],-.039),.184,.178)
            if v>3:
                for j in range(2):
                    x0=x+(.452+j*.228)*(u-x)
                    y0=y+(.452+j*.228)*(v-y)
                    strip(h,'sleet',(s*x0,y0,-.123),(s*(x0+(j-.5)*1.46),y0+1.072,-.029),
                          .611,.424,end=(.084,.142))
                strip(h,'floe',(s*x0,y0,-.329),(s*(x0+(j-.5)*1.46),y0+1.072,-.036),
                      .115,.139,end=(.041,.052))
    # Silver hair blows across the cape on one side only.
    for j in range(5):
        x=(j-2)*.678
        v=9.31+j*.991
        a=p.ponytail
        a.path('snow',[(x,-4.291,-2.698),(x*.987,-5.98,-2.032),(x+.94,-8.851,-1.547),
                       (x+1.31,-v-.911,-1.296),(x+1.73,-v-2.838,-.981)],1.071,1.037,.186)
    for n,path in enumerate([
        [(1.021,2.861),(1.987,.612),(3.41,-.64),(4.224,-1.028),(4.637,-2.028),(4.856,-2.691)],
        [(1.321,2.273),(2.269,-.773),(4.276,-2.171),(5.138,-3.891),(5.247,-5.181)],
        [(1.633,1.764),(2.489,-1.047),(4.573,-3.197),(5.547,-5.038),(5.68,-6.951),(4.93,-7.831)]]):
        a=p.band_tails
        a.path('snow',[(x,y-5,-4.27+n*.389) for x,y in path],.559+.078*n,.648,.151)
    for j in range(2):
        p.chest.path('snow',[(1.276+j*.347,6.588,-1.112),(1.165+j*.306,4.683,-1.953),
                             (1.544+j*.397,3.65,-2.443),(1.731+j*.414,2.277,-2.681),
                             (1.456+j*.291,.896-j*.781,-2.413)],.613,.672)
    strip(p.chest,'winter',(1.187,4.838,-2.073),(1.55,3.026,-2.877),.18,.189)
    strip(p.chest,'snow',(1.565,3.07,-2.901),(1.361,.596,-2.664),.228,.164,end=(.073,.091))
    for x,y,z,l in [(-.34,3.737,-1.918,.314),(.291,3.727,-1.938,-.266)]:
        cut(h,'moon',R(2.956,.107,.116,.026,x+l,z+.122),
            R(y,.484,.423,.115,x,z))
    h.box('lip',.018,1.069,-1.584,.124,.038,.057)


def winter_coat(p):
    m=torso(p,'midnight',depth=2.333,collar=1.87)
    a=p.chest
    cut(a,'midnight',R(.61,2.29,.314,.111,-.101,-1.464),R(3.734,2.233,.338,.113,-.061,-1.444),north='flake')
    a.box('moon',0,4.921,-1.021,.131,1.758,.161)
    for s in S:
        strip(a,'moon',(s*.651,-.877,-1.433),(s*1.693,3.54,-1.233),.187,.213)
        strip(a,'moon',(0,4.926,-1.053),(s*.684,5.45,-.749),.167,.165)
        for j in range(4):
            for i in range(3):
                x=(1.563+.603*j+.225*i)*s
                y=4.78-.362*j-i*.542
                z=-.985+.144*j-.176*i
                bevel(a,'fur',x,y,z,1.174,1.071-i*.096,1.05,rz=-s*(12+j*3))
            bevel(a,'snow',x+s*.137,y-.368,z-.439,.749,.769,.567,rz=-s*14)
            bevel(a,'fur',x+s*.218,y-.292,z-.654,.696,.511,.343,rz=-s*14)
        # Longer locks curl around the collar. They hang in front
        # of the shoulder plates and fine tips break up the inner seam.
        for x,y,z,w,length,lean in [
                (1.417,4.74,-1.701,.967,1.607,.192),
                (1.602,3.807,-1.796,1.083,1.441,.166),
                (1.778,3.101,-1.812,1.312,1.592,.396),
                (1.709,2.515,-1.798,.991,1.566,.123),
                (1.541,1.812,-1.824,.784,1.349,-.119),
                (2.061,2.866,-1.519,1.091,1.492,.234)]:
            cut(a,'fur',R(y-.71*length,.382*w,.471,.109,s*(x+lean),z-.199,-s*lean*.35),
                R(y+.17*length,w,.797,.212,s*x,z,-.119*s),north='mantle_lock')
            cut(a,'fur',R(y+.17*length,w,.797,.212,s*x,z,-.119*s),
                R(y+.57*length,.626*w,.51,.177*w,s*(x-.229*lean),z+.091,.076*s))
            strip(a,'fur',(s*(x+.239),y+.045,z-.35),(s*(x+.146+lean),y-.821*length,z-.313),
                  .451,.374,end=(.085,.123))
    bevel(a,'fur',0,4.903,1.097,5.566,1.816,1.238)
    bevel(a,'fur',0,5.312,1.219,4.951,1.543,1.436)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        limb(p,a,f,b,s,'winter','midnight',size=1.046,curve=.241)
        bands(a,'winter',R(-4.667,2.201,2.162,.434),R(-3.793,2.33,2.281,.492),
              R(-1.937,1.856,1.991,.451),R(.277,1.964,2.111,.467))
        bevel(a,'fur',.026*s,-4.469,.024,2.397,.51,2.287,rz=-s*9)
        for k in range(3):
            x=.321+k*.398
            y=-1.343+k*.702
            for j in range(3):
                z=-1.324+j*.918-k*.183
                cut(a,'lake',R(y-1.246-j*.161-.16*(k%2),.226,.335,.103,s*(x+1.077+.225*(j%2)),z-.281,.47*s),
                    R(y,1.711,1.347,.333,s*x,z,.087*s),north='shards')
                if j==0:
                    cut(a,'lake',R(y-1.226,.438,.376,.141,s*(x+1.112),z-.781,.209*s),
                        R(y+.091,1.217,1.016,.286,s*x,z-.469),north='shards')
        for k in range(3):
            x=s*(.229+k*.521)
            y=.662-.418*k
            z=-2.041-.096*k
            bevel(a,'midnight',x,y-.561,z,1.848,.783,.821,rz=-s*28)
            bevel(a,'sleet',x,y-.442,z-.121,1.894,.597,.879,rz=-s*27)
            bevel(a,'snow',x,y+.184,-.232,1.302,.776,3.287-.217*k,rz=-s*28)
        # Short overlapping locks follow the shoulder in a fan. One
        # clump parts over the flat blue clasp. Others curl into it.
        for x,y,z,w,h,lean in (
                (-.72,.94,-1.46,1.13,1.01,-.33),(-.05,.83,-1.83,1.02,1.17,.10),
                (.59,.72,-1.71,.96,1.03,.48),(1.09,.43,-1.66,.94,.94,.62),
                (1.61,.09,-1.37,.84,.98,.55),(1.62,.20,-.64,.89,.86,.84),
                (1.16,.55,.06,1.18,.94,.87),(.17,1.16,.24,1.43,1.15,.51),
                (.93,.74,-.784,1.31,1.14,.62),(.14,1.19,-.91,1.34,1.22,.27),
                (-.64,1.317,-.48,1.178,1.08,-.26),(-.517,1.228,-1.28,.819,1.12,-.45),
                (.52,.974,-1.377,1.07,.916,.42),(.91,.287,-2.123,.836,.826,.19),
                (-.68,.64,-2.031,1.047,1.069,-.11),(-.317,.199,-2.141,.889,.955,-.295),
                (.183,.441,-2.236,1.031,.916,.16),(1.569,-.04,-1.933,.741,.747,.609)):
            z+=.084*s*lean
            cut(a,'fur',R(y-.65*h,.47*w,.53*w,.141*w,s*(x+.47*lean),z-.192,-s*lean*.37),
                R(y+.268*h,w,.92*w,.251*w,s*(x-.177*lean),z,.061*s),north='mantle_lock')
            cut(a,'fur',R(y+.268*h,w,.92*w,.251*w,s*(x-.177*lean),z,.061*s),
                R(y+.517*h,.612*w,.559*w,.128*w,s*(x-.321*lean),z+.084,-.052*s))
        for i in range(7):
            y=-.367-i*.584
            r=.762-.032*i
            bevel(f,'boot' if i%2==0 else 'midnight',0,y,.003,2*r,.421,2*r+.059,rz=s*6)
            if i>0:
                n=s*(-1)**i
                strip(f,'moon',(-n*r*.926,y-.411,-r*1.132),(n*r*.956,y+.453,-r*1.244),.157,.209)
    belt(p,'midnight','moon',1.219,2.916,3.181)
    a=p.hips
    bevel(a,'moon',0,m.sash,0,3.207,.31,2.98)
    gem(a,'moon','midnight',.741,m.sash,-1.579,.656)
    b=p.ribbons
    for j in range(9):
        y=-j*.615
        bead='lake' if j%3==0 else 'moon' if j%2 else 'sleet'
        width=.361 if j in (1,3,6) else .541
        z=-.131-j*.123
        bevel(b,bead,-.458,y,z,width,.637,width,rz=8*(-1)**j)
        if bead=='lake':b.box('floe',-.559,y+.089,z-.282,.124,.146,.105)
    tassel(b,'moon','lake',-.459,-5.129,-1.122,2.736,.78)


def skirt(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'midnight','boot','boot','char',welt='silver')
        for i in range(3):
            w=1.611+.058*i
            bevel(b,'boot',0,-m.calf+.541+i*1.29,0,w,.549,w+.125,rz=8*s)
        strip(b,'moon',(0,-m.calf,-.826),(0,-m.calf+3.886,-.962),.138,.159)
        for i in S:strip(b,'moon',(i*.526,-m.calf+.699,-.777),(-i*.548,-m.calf+1.601,-.798),.119,.163)
        strip(c,'moon',(0,-1.137,-2.359),(0,.361,-.836),.138,.177)
        # The front set of pleats follows the knee. The cape behind
        # trails the turn. The white mantle has two shorter levels.
        cut(t,'winter',R(-12.756,4.896,.573,.186,s*1.898,1.276,-.542*s),
            R(3.206,2.614,.421,.16,0,.027),south='running_ice0')
        cut(a,'winter',R(-12.534,1.857,4.172,.549,s*2.901,.139,-.267*s),
            R(3.579,.832,2.007,.287,s*.329,.166),north='running_ice0')
        cut(a,'winter',R(-11.638,3.497,.447,.149,s*1.622,-2.233,-.76*s),
            R(3.561,1.471,.347,.121,.11*s,-1.372),north='running_ice1')
        # A short white sleet mantle sweeps outwards over the two
        # contrasting front skirts, leaving the bead string clear.
        cut(a,'winter',R(-8.536,2.711,.541,.146,s*2.356,-2.267,1.013*s),
            R(3.477,.932,.481,.139,s*.184,-1.601),north='running_ice0')
        y=-10.901 if s>0 else -9.352
        cut(a,'winter',R(y,2.343,.439,.116,.279*s,-2.582,-.417*s),
            R(3.49,1.587,.383,.117,-.449*s,-1.617),north='frost_blue' if s>0 else 'running_ice1')
        for k in range(3):
            y=(-5.481 if s>0 else -6.758)+2.221*k
            x=1.966-k*.514
            z=-2.911-.067*k
            cut(a,'winter',R(y,2.324-k*.286,.374,.105,s*x,z,.916*s),
                R(2.983+k*.116,1.14,.319,.122,.136*s,-1.814-.069*k),
                north='overfall' if (s<0 and k==1) else 'mantilla')
            strip(a,'snow',(s*(x-.744),y-.633,z-.209),(s*(x+.786),y+.744,z-.207),.167,.129)
        if s<0:
            cut(a,'winter',R(-6.757,1.427,.329,.137,-.461,-2.955,.654),
                R(3.365,.692,.251,.107,.767,-1.951),north='running_ice1')


def robe(p):
    frost(p)
    comb(p)
    winter_coat(p)
    skirt(p)
    sheath(p,'midnight','silver','sleet')
