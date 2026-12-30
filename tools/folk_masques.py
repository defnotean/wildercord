"""The Marigold and Raincoat dancers and the twelve singers at the clock.

Index by the permanent stage mark. The player's save keeps the wearer's
complexion, parting, iris and trim colours. The costume replaces their
working leathers, market baskets and hats only during the performance.
"""
from carving import ring as R, bands, bevel, cut, strip
from folk_city import citizen, A, F, K, E
from folk_art import S
from folk_palette import weave
from folk_portraits import (BAKER, TAILOR, SCHOLAR, MARKET, HERB, MASON, SAILOR,
                            BANKER, SMITH, NOBLE, SWEEP, CLERIC)
from folk_window_cut import X, H, G, panel
from folk_window_tailor import hand
from rig_art import SIDES

# Trade, cut, distance to shoulder, embroidery. Same order as Mummer.ALL.
CAST = (
    (BAKER  , 1, 3.96, 'peony'),  # Floss Hay
    (TAILOR , 2, 4.08, 'wing'),  # Oswin Still
    (SCHOLAR, 1, 3.68, 'lamp'),  # Kavi Purl
    (MARKET , 1, 3.82, 'wave'),  # Elva Gorse
    (HERB   , 0, 3.86, 'bell'),  # Remi Pick
    (MASON  , 1, 3.84, 'loom'),  # Tyne Velvet
    (SAILOR , 2, 4.32, 'knot'),  # Nash Caper
    (BANKER , 2, 4.05, 'sail'),  # Dio Chess
    (SMITH  , 3, 3.94, 'wheel'),  # Ada Rivet
    (NOBLE  , 2, 4.02, 'key'),  # Will Lamb
    (SWEEP  , 0, 3.67, 'star'),  # Yun Kite
    (TAILOR , 2, 3.86, 'sun'),  # Hob Garland
    (HERB   , 0, 3.98, 'glove'),  # Perrin Glove
    (MASON  , 3, 3.64, 'petal'),  # Janey Palm
    (CLERIC , 3, 4.19, 'ink'),  # Bram Quill
    (BANKER , 1, 3.79, 'wisp'),  # Lark Tallow
    (SMITH  , 0, 3.78, 'note'),  # Linn Rivet
    (NOBLE  , 1, 3.62, 'loom'),  # Iona Rush
    (SWEEP  , 1, 3.60, 'coin'),  # Giles Vale
    (TAILOR , 2, 3.75, 'swan'),  # Moss Dill
    (BAKER  , 0, 4.26, 'wire'),  # Iven Roe
    (CLERIC , 1, 3.88, 'mast'),  # Beth Sedge
    (SCHOLAR, 0, 3.83, 'cherry'),  # Pen Bell
    (MARKET , 2, 4.17, 'hour'),  # Arlo Nine
    (SMITH  , 0, 4.34, 'wave'),  # Hai Stitch
    (NOBLE  , 3, 3.69, 'bell'),  # Vina Gill
    (SWEEP  , 0, 3.74, 'key'),  # Sol Thatch
    (TAILOR , 2, 3.92, 'peony'),  # Dove Whittle
    (BAKER  , 0, 4.02, 'sun'),  # Mira Draw
    (TAILOR , 0, 3.71, 'knot'),  # Greta Ink
    (SCHOLAR, 0, 3.90, 'ink'),  # Dai Cedar
    (MARKET , 0, 4.13, 'lamp'),  # Pearl Finch
    (HERB   , 2, 4.07, 'wing'),  # Marl Peach
    (MASON  , 0, 3.95, 'wheel'),  # Hollis Hay
    (SAILOR , 1, 3.98, 'foam'),  # Lila Braid
    (BANKER , 1, 3.88, 'star'),  # Eddy Bright
)
RED = ('4d0617 881022 b51423 de2924 fd5841','420a24 7e1525 ad1423 d8322d f95b2a',
       '560f1e 92222c c51d2c ed3c2a ff7143','44071a 761427 aa1929 d72131 ff5938')
LAKE = ('062331 064449 08747b 10989c 48d1bf','10253d 0c4257 036170 047e98 26c7d2',
        '0b2830 124b50 006f76 0e898e 3ebcb2','0c1738 1b3455 1c5672 197e96 3ec8dd')
NIGHT = ('0c1023 141b36 192952 223d70 375fa1','17122a 181739 202650 364579 4f72ac',
         '110e20 191a33 202745 303b67 4f649d','0b1425 101936 132648 253969 445698')
IVORY = ('7f4731 ad7550 dcae7b f8daa5 fff8df','744437 b47854 e5b381 f5dba2 fff7df',
         '783d30 b0704e d99867 f8cca0 fff0c5','78402b a57149 cf996c f7cb92 ffefc2')
PAINT = {
    'lantern_gold':'864123 b25917 e6a029 ffd35c fff1a9',
    'damask':'270f1a 431825 6f1d2d a02023 f44425',
    'tide':'10142b 132137 12485b 167074 2aa190',
    'inkfold':'110f21 12142a 192040 222d4c 353f60',
    'pleat':'27121e 3a1c26 4b2832 674043 825554',
    'stocking':'110f18 1b131c 241a22 352b30 4d3940',
    'slipper':'230f16 3d1921 6c2321 a33026 d5452d',
    'lace':'b6794b d69958 f7c56a f7dc9e fff5cb',
    'throat':'311120 581b2a 892130 c92f35 f05432',
}
T='lantern_gold'
I='lace'


def measure(f,index,swatches):
    job,v,f.shoulder,f.flower=CAST[index-1]
    assert (job,v)==(f.job,f.v)
    f.abbey=13<=index<=24
    f.place=(index-1)%12
    f.badge=index
    f.onstage=True
    if index==17:
        # Linn's register predates the sisters' story.
        f.girl=True
    f.coat='inkfold' if f.abbey else 'damask' if index<=12 else 'tide'
    f.ribbon='throat' if index in (2,8,9,15,18,22,31,35) else ('tide' if index<=12 else 'damask')
    f.chest=f.shoulder*1.718
    f.waist=f.shoulder*(1.28 if f.girl else 1.386)
    f.deep=f.chest*.646
    f.depth=f.waist*.711
    f.sleeve=1.981+(f.shoulder-3.6)*.57
    f.neck=2.126+(f.shoulder-3.66)*.44
    f.palm=.866+(f.shoulder-3.66)*.15
    f.band=16.053+.138*(index%4)
    swatches[A]=(4,NIGHT if f.abbey else RED if index<=12 else LAKE)
    swatches[F]=(6,IVORY)


# Nine-stitch personal seals. Raised gilt sits just proud of the woven
# background. Wrist and border use a two-row running stitch instead.
MON = {
    'peony': (0x38,0x92,0x155,0x92,0x7c,0x92,0x155,0x92,0x38),
    'wing': (0x1f0,0x10e,0x1f1,0x88,0x76,0x42,0x3c,0x12,0xc),
    'lamp': (0x10,0x7c,0x92,0x111,0x155,0x92,0x7c,0x38,0x10),
    'wave': (0,0x1e,0x61,0x8d,0x120,0xe2,0x1d,0xe2,0),
    'bell': (0x10,0x38,0x44,0x54,0x82,0x92,0x101,0x1ff,0x10),
    'loom': (0x44,0xfe,0x44,0x1ff,0x54,0x1ff,0x44,0xfe,0x44),
    'knot': (0x38,0x44,0xee,0x1bb,0x155,0x1bb,0xee,0x44,0x38),
    'sail': (0x10,0x18,0x34,0x52,0xf7,0x10,0x1ff,0x82,0x7c),
    'wheel': (0x38,0xd6,0x92,0x139,0x1ef,0x139,0x92,0xd6,0x38),
    'key': (0x1c0,0x160,0x120,0xe2,0x1f,0xa,0x1c,0x8,0),
    'star': (0x10,0x10,0x38,0x6c,0x1c7,0x6c,0x38,0x10,0x10),
    'sun': (0x10,0x92,0x38,0x44,0x155,0x44,0x38,0x92,0x10),
    'glove': (0x20,0x70,0x78,0x7a,0xba,0x84,0xc4,0x7c,0x38),
    'petal': (0x10,0x28,0x92,0x155,0x139,0xaa,0x54,0x38,0x10),
    'ink': (0x7,0x1d,0x2a,0x74,0x48,0x70,0x40,0x80,0xfe),
    'wisp': (4,0xc,0x18,0x2a,0x4a,0x92,0x92,0x44,0x38),
    'note': (0x3f,0x21,0x21,0x21,0x27,0x27,0xe6,0xe0,0xc0),
    'coin': (0x7c,0x82,0x111,0x129,0x155,0x129,0x111,0x82,0x7c),
    'swan': (0x7,0x9,0x6,0x82,0xc2,0xb3,0x8a,0x44,0x38),
    'wire': (0x70,0x90,0x77,0x95,0x155,0x152,0x152,0xe,0),
    'mast': (0x10,0x1c,0x16,0x10,0x7c,0x92,0x111,0x82,0x7c),
    'cherry': (6,0x18,0x28,0x44,0xe,0xe9,0x12e,0x120,0xe0),
    'hour': (0x1ff,0x82,0x54,0x28,0x10,0x28,0x54,0xba,0x1ff),
    'foam': (0x60,0x90,0x66,0x9,0xc6,0x30,0x10b,0xe4,0),
}


def stitch(p,f):
    fig=MON[f.flower]
    def damask(x,y):
        if x in (0,16) or y in (0,16):
            return T,2+(x+y)%3
        if x in (1,15) or y in (1,15):
            return f.coat,2
        if abs(8-y)+abs(8-x)==7:
            return I,2
        if 4<=x<13 and 4<=y<13 and (fig[y-4]>>(12-x))&1:
            return T,4 if (x+y)%3 else 3
        if (x-y)%7==1:
            return A,3
        return A,2
    p.rig.texture('mon',17,17,damask)
    def piping(x,y):
        if x in (0,6) or y in (0,15):return T,3
        if x==3 and y%8==0:return T,4
        if abs(x-3)==abs(y%8-4)-1:return T,2
        return A,1 if x==1 else 2
    p.rig.texture('piping',7,16,piping)


def bodice(p,f):
    b=p.body
    a=p.trim
    w=f.waist
    c=f.chest
    d=f.depth
    h=f.deep
    t=f.band
    bands(b,A,R(13.821,w+1.26,d+.76,.974),R(t,w,d,.81),
          R(21.67,c,h,1.078,0,-.112),R(23.465,c+.32,h-.44,.981),
          R(24.286,4.22,3.094,.637))
    # Centre panel, collar and diagonal cross-over.
    cut(b,F,R(21.69,1.32,.452,.12,.22,-h*.487),R(24.288,3.323,1.461,.491,0,-1.044))
    cut(b,f.coat,R(23.81,3.97,3.517,.622),R(24.977,3.468,3.058,.701,0,.03))
    cut(b,T,R(24.616,3.621,3.215,.702),R(24.817,3.573,3.108,.691))
    facing=-1 if f.girl else 1
    for s in S:
        end=20.71 if f.abbey else (21.602 if s==facing else 19.637)
        col=F if f.abbey or s==facing else f.coat
        strip(b,col,(1.865*s,24.153,-1.211),(-.134*s,end,-h*.5-.171),.956,.417,end=(.723,.301))
        strip(a,T,(2.373*s,24.119,-1.281),(.203*s,end,-h*.5-.411),.214,.196)
        if f.abbey:
            panel(b,A,(s*1.281,15.437,-d*.5-.239,1.139),
                  (s*2.102,23.732,-h*.5-.186,1.397),d=.218,face='piping')
        else:
            strip(a,T,(s*(c*.5-.642),22.872,-h*.451),(s*(w*.5-.482),t,-d*.46),.199,.228)
            for k in range(3):
                x=s*(1.995-.218*k)
                y=20.943-.917*k
                strip(a,T,(x,y,-h*.501-.049+.069*k),(x-.619*s,y-.314,-h*.502-.041+.06*k),
                      .179,.191,end=(.08,.087))
    cut(b,f.ribbon,R(t-.811,w+.922,d+.833,.657),R(t+.86,w+.739,d+.65,.693))
    for v in (-.717,.672):
        cut(b,T,R(t+v-.092,w+.939,d+.857,.637),R(t+v+.11,w+.933,d+.851,.662))
    bevel(b,T,0,t,-d*.5-.451,1.318,1.318,.396,rz=45)
    bevel(a,f.coat,0,t,-d*.5-.669,.934,.934,.22,rz=45)
    bevel(a,I,0,t,-d*.5-.834,.387,.387,.217,rz=45)
    # Back crest and small badge below the collar.
    panel(b,A,(0,18.351,h*.455,3.906),(0,22.743,h*.497,4.537),d=.191,back='mon')
    bevel(b,A,0,19.302,-h*.52-.109,2.217,2.246,.257,.137,north='mon')
    if f.abbey:
        bevel(a,T,0,22.13,-h*.53-.433,.839,.84,.284,rz=45)
        strip(a,T,(0,22,-h*.53-.393),(0,20.785,-h*.54-.389),.217,.216)
    else:
        for i in range(3):
            bevel(a,I,.973*facing,21.546-i*.568,-h*.512-.3,.241,.255,.211)


def sleeve(p,f,s,side):
    b=p.arms[s]
    x=s*f.shoulder
    wrist=p.fore[s]
    d=f.sleeve
    def r(y,width,z=.012,off=0,tilt=0):
        return R(y,width,width*1.034,width*.239,x+s*off,z,s*tilt)
    hand(p,f,s,side,d)
    # Cotton catches at the elbow, then falls into a narrow wrist wrap.
    bands(b,F,r(17.768,d,.06,-.162),r(18.854,d+.814,.114),
          r(19.652,d+.732,.091,.06),r(22.34,d+.416),r(23.637,d+.021,.05,-.148))
    bands(b,A,r(22.377,d+.754,0,0,.133),r(23.635,d+.47,0,-.116),
          r(24.279,d-.736,0,-.579))
    cut(b,T,r(22.186,d+.797,0,0,.133),r(22.492,d+.832,0,0,.133))
    cut(b,f.coat,r(21.987,d+.756,0,0,.133),r(22.243,d+.723,0,0,.133))
    if f.abbey:
        # Loose ivory sleeve. A narrow pointed stole covers one side.
        bands(wrist,F,r(14.562,d+.842,-.21),r(16.638,d+.586,-.101),r(19.114,d+.453))
        cut(wrist,A,r(14.812,d+.891,-.219),r(15.484,d+.831,-.16))
        for y in (14.623,15.408):cut(wrist,T,r(y,d+.951,-.21),r(y+.182,d+.92,-.205))
        panel(b,A,(x+s*.793,18.865,1.337,1.288),(x,23.47,1.021,1.956),d=.377,face='piping',back='mon')
    else:
        bands(wrist,F,r(15.36,d*.89,-.19),r(16.599,d+.727,-.084),
              r(17.034,d+.747,-.026),r(18.793,d+.416))
        cut(wrist,f.coat,r(14.407,d*.853,-.219),r(16.243,d+.574,-.113))
        for y,k in ((14.468,.892),(15.181,1.04),(16.072,1.227)):
            cut(wrist,T,r(y,d*k+.152,-.207),r(y+.193,d*k+.171,-.172))
        if f.place%3==2:
            cut(b,A,r(20.317,d+.776,.067),r(20.791,d+.747,.062))
        for i in range(2):
            strip(b,'lace',(x-s*.418,19.125+.946*i,-d*.561),
                  (x+s*.507,19.617+.946*i,-d*.629),.18,.274,end=(.113,.152))


def boot(p,f,s,side):
    x=X*s
    thigh=p.legs[s]
    calf=p.rig.joints['shin_'+side]
    foot=p.rig.joints['foot_'+side]
    def r(y,w,d,z=0,off=0,slant=0):
        return R(y,w,d,min(w,d)*.227,x+s*off,z,s*slant)
    # Rounded knee breeches shorten to high gaiters. Leave a deep split
    # between the legs so that both feet and the full stride read in profile.
    w=3.401+.104*(f.badge%3)
    bands(thigh,'pleat',r(6.527,2.818,3.302,-.094),r(7.926,w+.413,4.745,-.147,.144),
          r(10.441,w+.429,4.723,-.085,.122),r(13.204,w,4.091,.046),r(14.991,3.267,3.442,0,-.309))
    bands(calf,'stocking',r(1.272,2.099,2.51),r(4.733,2.562,2.789,-.054),r(7.772,2.602,2.895))
    if f.abbey:
        # Separate skirts below the hips. The gold stripes meet at rest.
        bands(thigh,A,r(6.733,4.237,5.587,.103,.108),r(11.421,4.116,5.282,.084,.047),
              r(15.443,3.576,4.454,.053,-.256))
        bands(calf,A,r(.731,4.393,5.997,.103,.254),
              r(3.312,4.322,5.852,.071,.161),r(7.994,4.158,5.516,.081,.1))
        for y in (1.071,1.627):cut(calf,T,r(y,4.431,6.051,.097,.237),r(y+.191,4.451,6.038,.097,.231))
        for b,low,high,near,far in ((thigh,6.921,14.631,-2.74,-2.343),(calf,1.378,7.239,-2.98,-2.724)):
            panel(b,A,(x-s*.952,low,near,1.221),(x-s*.939,high,far,1.211),d=.18,face='piping')
            strip(b,'inkfold',(x+s*.543,low,near+.08),(x+s*.763,high,far+.081),
                  .471,.153,end=(.342,.125))
        if f.badge in (13,14,16,17,20,22,23):
            panel(thigh,F,(x+s*.429,6.585,-2.742,2.263),(x+s*.13,14.938,-2.464,2.034),
                  d=.223,fall=-.411*s)
            panel(calf,F,(x+s*.657,1.193,-2.914,2.612),(x+s*.436,7.453,-2.773,2.211),
                  d=.224,fall=-.406*s)
        panel(p.skirt,A,(s*2.148,8.196,3.014,4.111),(s*1.52,f.band,1.633,3.11),
              d=.392,fall=-.561*s,back='piping')
    else:
        for j in range(2):
            q=j*1.086-.452
            strip(thigh,'stocking',(x+q*s,7.544,-2.3),(x+(q+.39)*s,9.582,-2.416),
                  .143,.239,end=(.078,.113))
        cut(calf,'pleat',r(5.681,2.758,3.117),r(7.577,w+.165,4.142,-.129))
        for y in (2.632,4.742,5.264):
            width=2.48 if y<4 else 2.713
            cut(calf,T,r(y,width,width+.232,-.061),r(y+.214,width+.047,width+.333,-.061))
        cut(calf,f.coat,r(5.423,2.871,3.294),r(6.161,3.218,3.548))
    bands(foot,'stocking' if f.abbey else 'slipper',r(.206,2.523,4.427,-.788),
          r(.743,2.689,4.636,-.826),r(1.318,2.352,3.433,-.313),r(2.287,2.137,2.589,-.123))
    cut(foot,'stocking',r(.012,2.566,4.597,-.816),r(.347,2.727,4.69,-.819))
    bevel(foot,T,x,.851,-2.798,1.897,.299,.546,.23,rx=18)
    if f.place%2==0:
        bevel(foot,f.ribbon,x,1.039,-2.439,1.459,.419,.536,.207,rx=25)


def tails(p,f):
    from sect_anatomy import pivot
    pivot(p.cape,0,f.band,1.934)
    # Layer the back flaps so movement reveals the contrasting satin
    # lining. Side ribbons and a lifted hem open over the bent knee.
    for s in S:
        bottom=9.707-.461*(f.place%4)+.361*s
        edge=4.087+.212*(f.place%3)
        panel(p.skirt,f.coat,(2.736*s,bottom-.519,4.117,4.926),
              (1.338*s,f.band,1.887,3.476),fall=.713*s,d=.316)
        panel(p.skirt,A,(2.842*s,bottom,4.373,4.912),
              (1.442*s,f.band,1.996,3.464),fall=.713*s,d=.282,back='mon')
        panel(p.skirt,A,(edge*s,bottom-.966,.155,2.523),
              (s*f.waist*.384,f.band,-.866,2.045),d=2.451,fall=.493*s,face='piping')
        panel(p.skirt,A,(s*2.963,bottom,-2.917,3.304),
              (s*1.69,f.band-.253,-1.877,2.817),fall=-.88*s,d=.271,face='mon')
        for u in (-1,1):
            strip(p.skirt,T,(s*(2.969+u*1.562),bottom-.815*u,-3.089),
                  (s*(1.731+u*1.279),f.band-.425,-2.027),.227,.161)
        # A sash of soft silk falls behind the hip, beyond the pole.
        end=6.443+.614*((f.place+s)%3)
        panel(p.cape,f.ribbon,(s*4.73,end,8.484,1.392),
              (s*3.186,12.745,4.377,1.914),d=.213,fall=s*.64)
        panel(p.cape,f.ribbon,(s*3.186,12.745,4.377,1.914),
              (s*1.37,f.band,1.842,1.691),d=.287)
        strip(p.cape,T,(5.238*s,end+.686,8.328),(s*3.867,12.73,4.253),.126,.134)


def dress(p,f):
    stitch(p,f)
    bodice(p,f)
    for s,side in SIDES:
        sleeve(p,f,s,side)
        boot(p,f,s,side)
    if not f.abbey:
        tails(p,f)
    else:
        # Short shoulder mantle, out of the way of the singing book.
        bands(p.cape,f.coat,R(19.12,8.914,1.101,.397,0,2.307),
              R(23.658,8.58,2.081,.491,0,1.513),R(24.29,4.56,1.921,.477,0,.93))
        for s in S:
            strip(p.cape,T,(4.21*s,19.134,2.648),(s*1.801,24.183,1.743),.337,.218)
            strip(p.cape,T,(4.21*s,19.134,2.648),(.01*s,19.134,2.648),.342,.329)
        bevel(p.trim,'lace',-1.793,22.987,-1.914,.62,.667,.578,rz=42)
    # Talking portraits use these clips. In world, MasquePose drives
    # the elbows, face, movement and each carried prop in one pass.
    for name,period in (('idle',4.03),('talk',3.27),('greet',1.53)):
        a=p.rig.clip(name,period+f.badge*.009,name!='greet')
        a.sway('body',(1.33,1.49,.75),.07,(1.2,-3.8,0))
        a.sway('head',((2 if name=='idle' else 4),3.706,1.822),.187,(2,2.99,0))
        for s,k in SIDES:
            a.rot('arm_'+k,{0:(12,s*3,s*7)})
            a.sway('fore_'+k,(2.37,3.073,2.091),.05,(29,s*28,0))


def write(g):
    from folk_portraits import close_stitches
    assert len(CAST)==36
    for index,(job,v,_,_) in enumerate(CAST,1):
        person=citizen(job,v,stage=index)
        close_stitches(person)
        weave(person.rig,person.swatches).write(g)
