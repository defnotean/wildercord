"""The winter teacher. An ice comb on either side of the knot, a fur
cape over articulated blue feathers and three separate levels of hems."""
from math import sin,cos,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,sheath
from master_needle import S,Loom,cheeks,cap,limb,stockings,torso,belt,tassel
from master_tailor import gem


def frost(p):
    colours(p,{
        'skin':'915253 c67c66 f3b291 ffd2b7 ffe3c8',
        'brow':'543945 7d5262 975c5d b87b76 d6aaa1',
        'snow':'604f67 978799 c9bbca f0e4ea fff6f3',
        'winter':'556380 8c98b7 b4c0dc d3d8e9 e1e0eb',
        'fur':'aa98ac d8c7d1 f7e6e1 fff6e8 fffffd',
        'lake':'192036 233258 37558e 4b74b0 86bde0',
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


def comb(p):
    h=p.head
    p.hair='brow'
    cheeks(p,1.853,.797,.123,6,-.054,smile=-6,jaw=.367)
    cap(p,'snow',3.377,4.181)
    for i,(y,w) in enumerate(((4.146,2.33),(4.473,2.212),(4.703,1.606))):
        bevel(h,'moon' if i==1 else 'snow',-.073,y,.647,w,.415,w)
    for s in S:
        h.path('snow',[(.148*s,3.363,-1.74),(s*.531,3.546,-1.81),(s*.947,3.483,-1.742),
                       (s*1.163,2.926,-1.606),(s*1.291,1.894,-1.489),
                       (s*1.611,.697,-1.491)],.513,.672)
        strip(h,'moon',(1.191*s,3.281,-1.409),(s*1.333,1.416,-1.659),.372,.442,end=(.183,.254))
        strip(h,'snow',(1.614*s,2.118,-.997),(s*2.214,1.476,-.815),.46,.61,end=(.16,.23))
        strip(h,'snow',(s*1.256,3.07,-.937),(s*1.394,-1.576,-1.112),.616,.901,end=(.469,.625))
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
    for j in range(3):
        strip(h,'snow',(-.381+j*.247,3.34+j*.12,-1.837),
              (-.583+j*.263,2.853+.18*j,-1.837),.382,.339,end=(.16,.191))
    h.box('lip',.034,1.041,-1.591,.156,.049,.08)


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
                y=5.41-.462*j-i*.509
                z=-1.13+.135*j-.216*i
                bevel(a,'fur',x,y,z,1.227,1.203-i*.116,1.297,rz=-s*(12+j*3))
            if i==2:
                bevel(a,'snow',x+s*.137,y-.323,z-.587,.749,.769,.567,rz=-s*14)
                bevel(a,'fur',x+s*.218,y-.142,z-.829,.696,.511,.343,rz=-s*14)
        for i in range(4):
            bevel(a,'fur',s*(1.547+.163*i),4.127-.714*i,-1.793+i*.163,
                  .934+.118*(i%2),1.221,.942,rz=s*19)
    bevel(a,'fur',0,4.903,1.097,5.566,1.816,1.238)
    bevel(a,'fur',0,5.312,1.219,4.951,1.543,1.436)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        limb(p,a,f,b,s,'winter','midnight',size=1.046,curve=.241)
        bands(a,'winter',R(-4.667,2.201,2.162,.434),R(-3.793,2.33,2.281,.492),
              R(-1.937,1.856,1.991,.451),R(.277,1.964,2.111,.467))
        bevel(a,'fur',.026*s,-4.469,.024,2.397,.51,2.287,rz=-s*9)
        for k in range(3):
            x=.228+k*.418
            y=-1.801+k*.911
            for j in range(3):
                z=-1.324+j*.918-k*.183
                cut(a,'lake',R(y-2.188-j*.113,.148,.247,.061,s*(x+1.245),z-.281,.47*s),
                    R(y,1.484,1.311,.289,s*x,z,.087*s),north='shards')
                if j==0:
                    cut(a,'lake',R(y-1.387,.286,.286,.091,s*(x+.964),z-.781,.209*s),
                        R(y+.091,1.217,1.016,.286,s*x,z-.469),north='shards')
        for k in range(3):
            x=s*(.139+k*.536)
            y=.898-.394*k
            z=-2.041-.096*k
            bevel(a,'midnight',x,y-.561,z,1.848,.783,.821,rz=-s*28)
            bevel(a,'sleet',x,y-.394,z-.163,1.894,.597,.879,rz=-s*27)
            bevel(a,'fur',x,y+.257,-.349,1.552,.97,4.317-.044*k,rz=-s*28)
            bevel(a,'fur',x-.561*s,y+.846,-.501,1.389,.768,3.68-.052*k,rz=-s*21)
            bevel(a,'fur',x-.877*s,y+.514,-2.348,1.024,1.029,.634,rz=s*18)
            bevel(a,'fur',x+s*.334,y+.207,-2.206,1.153,.89,.818,rz=-s*(9+k*4))
            bevel(a,'snow',x+s*.636,y-.039,-2.358,.691,.478,.569,rz=-s*24)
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
        bevel(b,bead,-.458,y,.188,width,.601,width,rz=8*(-1)**j)
        if bead=='lake':b.box('floe',-.559,y+.089,-.091,.124,.146,.105)
    tassel(b,'moon','lake',-.459,-5.129,.186,2.791,.677)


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
        cut(t,'winter',R(-13.677,5.091,.538,.186,s*1.802,1.214,-.466*s),
            R(3.206,2.614,.421,.16,0,.027),south='running_ice0')
        cut(a,'winter',R(-13.177,2.166,4.634,.622,s*2.858,.067,-.316*s),
            R(3.579,.832,2.007,.287,s*.329,.166),north='running_ice0')
        cut(a,'winter',R(-12.079,3.84,.437,.16,s*1.181,-2.369,-.358*s),
            R(3.561,1.471,.347,.121,.11*s,-1.372),north='running_ice1')
        # A short white sleet mantle sweeps outwards over the two
        # contrasting front skirts, leaving the bead string clear.
        cut(a,'winter',R(-9.077,3.229,.569,.151,s*2.409,-2.338,.633*s),
            R(3.477,.932,.481,.139,s*.184,-1.601),north='running_ice0')
        y=-11.301 if s>0 else -10.422
        cut(a,'winter',R(y,2.674,.439,.116,.118*s,-2.653,-.441*s),
            R(3.49,1.587,.383,.117,-.449*s,-1.617),north='frost_blue' if s>0 else 'running_ice1')
        for k in range(3):
            y=-7.588+2.269*k
            x=2.194-k*.559
            z=-2.911-.067*k
            cut(a,'winter',R(y,2.324-k*.286,.374,.105,s*x,z,.711*s),
                R(2.983+k*.116,1.14,.319,.122,.136*s,-1.814-.069*k),
                north='overfall' if (s<0 and k==1) else 'mantilla')
            strip(a,'snow',(s*(x-.783),y-.531,z-.209),(s*(x+.833),y+.626,z-.207),.167,.129)
        if s<0:
            cut(a,'winter',R(-6.757,1.427,.329,.137,-.461,-2.955,.654),
                R(3.365,.692,.251,.107,.767,-1.951),north='running_ice1')


def robe(p):
    frost(p)
    comb(p)
    winter_coat(p)
    skirt(p)
    sheath(p,'midnight','silver','sleet')
