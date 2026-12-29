"""Last along the high street, a street cleaner, a shopper and a courtier."""
from math import cos,sin,radians
from carving import ring as R,cut,strip,bevel
from folk_window_cut import A,F,G,S,U,D,L,B,panel,PALM as Y
from folk_window_seams import belt,skirt,pouch,chart,goldleaf
from folk_window_caps import brass,cap
from folk_street_stalls import basket
from folk_portraits import SWEEP


def broom(b,x):
    y=Y
    z=-1.063
    strip(b,'saddle',(x,y-16.139,z),(x,y+4.263,z),1.143,1.136)
    for n in range(3):
        bevel(b,'lock',x,y-1.97+2.87*n,z,1.183,.248,1.207,.164,rz=-9+n*11)
    for j in range(19):
        t=radians(j*360/19)
        u=cos(t); v=sin(t)
        a=(x+u*.993,y-11.724+(j%3)*.793,z+v*.786)
        q=(x+u*1.676,y-16.328,z+v*1.239)
        r=(x+u*(4.417+.409*(j%3)),y-21.59+.21*cos(4*t),z+v*2.762-.751)
        strip(b,L if j%2 else 'lock',a,q,.613,.693,end=(.82,.916))
        strip(b,L if j%3 else D,q,r,.818,.948,end=(.613,.768),lap=.216)
        if j%3==0:
            strip(b,D,(x+u*2.536,y-17.964,z+v*1.666),
                  (x+u*5.693,y-19.824,z+v*2.931),.419,.491)
    for n in range(6):
        t=radians(n*60)
        strip(b,'straw',(x+.54*cos(t),y-12.029,z+.536*sin(t)),
              (x+1.034*cos(t),y-9.576,z+.979*sin(t)),.439,.496,end=(.718,.756))
    for j,k in enumerate((10.93,11.477,14.856,15.573)):
        w=2.532+.849*(j>1)+.133*j
        bevel(b,'straw' if j%2 else 'canary',x,y-k,z,w,.641,w*.86,.221,rz=4-j*4)


def bucket(p,x):
    b=p.grip[1].joint('pail',x,Y,-.659)
    q=Y-4.66
    z=-1.083
    b.hoop(D,x,q+.918,z,3.458,.563,.637,10,0,180)
    for n in range(12):
        t=radians(n*30)
        u=x+3.41*sin(t)
        v=z+2.776*cos(t)
        cut(b,L if n%2 else 'lock',R(q-5.981,1.941,.967,.217,x+(u-x)*.833,z+(v-z)*.843),
            R(q+.663,2.04,1.154,.221,u,v),ry=n*30)
    bevel(b,'gear',x,q+.156,z,6.747,.329,5.231,.234)
    bevel(b,B,x,q-5.743,z,6.464,.473,5.986,.244)
    for j in range(2):
        bevel(b,'gear',x,q-5.39+j*5.437,z,7.382+.982*j,.743,6.61+.896*j,.251)
        for s in S:
            bevel(b,'links',x+2.721*s,q-5.39+j*5.437,z-2.717,.326,.365,.411,.207)
    for n in range(4):
        u=x-.989+.674*n
        h=q-3.161+(.271 if n%2 else -.166)
        panel(b,U if n%2 else 'wash',(u-.223,h,z-4.013,1.128),
              (u,q+.949,z-3.419,.979),d=.747)
        bevel(b,U,u,q+.832,z-2.997,1.124,.741,1.719,.16,rx=-6)
    p.motion.append(('pail',(6.21,4.23,5.397),.237))


def nightcap(p,f):
    h=p.head
    cap(h,A,30.266,10.369,9.216,3.731,-22,.009)
    bevel(h,F,-.061,30.966,-.063,10.684,1.541,9.741,.24,rz=-22)
    bevel(h,A,-.037,30.521,.037,10.794,.458,9.631,.199,rz=-22)
    strip(h,A,(1.27,32.79,.612),(5.172,33.183,1.476),3.681,7.844,end=(3.122,5.324))
    strip(h,D,(3.438,32.86,.738),(4.792,33.197,1.191),4.382,6.878,end=(3.997,6.181))
    strip(h,A,(4.961,33.228,1.239),(7.833,32.012,.911),3.387,5.897,end=(2.413,3.611))
    strip(h,F,(7.631,32.146,.937),(8.681,29.946,.713),2.329,2.76,end=(1.524,2.143))
    a=h.joint('toggle',8.681,29.941,.729)
    bevel(a,B,8.693,28.431,.711,.574,4.341,.463,.168)
    for n in S:
        bevel(a,'canary',8.681,28.492+n*1.191,.728,.962,.943,1.131,.219)
    bevel(a,A,8.693,25.61,.711,.564,1.457,.431,.191)
    p.motion.append(('toggle',(11,4,9),.27))


def patch(b,x,y,z,size,mat,turn=-8):
    c=(x,y,z)
    bevel(b,mat,x,y,z,size,size*.893,.371,.121,rz=turn)
    for n in range(3):
        for s in S:
            b.box('straw',x+size*.439*s,y+size*.322*(n-1),z-.177,
                  size*.256,.119,.229,rz=turn+9*s,pivot=c)


def sweeper(p,f):
    nightcap(p,f)
    b=p.body
    for s in S:
        panel(b,A,(s*2.497,14.416,-1.071,2.694),(s*2.763,24.529,-.667,2.374),
              d=3.516,fall=-.11*s)
        strip(b,F,(s*1.258,13.729,-2.607),(s*1.393,24.131,-2.123),.547,.673)
        strip(b,A,(s*2.948,23.781,-1.336),(s*1.376,25.777,-.989),1.441,1.422)
        panel(p.skirt,A,(s*3.411,10.36,.174,4.698),(s*2.479,16.224,.129,2.944),
              d=5.237,fall=.133*s)
        x=s*f.shoulder
        bevel(p.fore[s],'wash',x,16.261,-.091,3.611,.763,3.716,.213,rz=4*s)
        bevel(p.fore[s],U,x,15.976,-.168,3.479,.653,3.842,.198,rz=7*s)
        bevel(p.legs[s],B,2.071*s,7.84,.053,3.178,1.371,3.661,.216,rz=5*s)
    belt(p,f,D,B,.21,1.337)
    for i in range(4):
        bevel(b,'straw',1.274,17.738+1.543*i,-2.974,.317,.344,.236,.167)
    bevel(b,'sorrel',.041,23.957,-.393,5.521,1.884,4.506,.247,rz=-7)
    bevel(b,'berryred',-.227,22.984,-2.936,1.217,1.069,1.223,.183,rz=-9)
    for s in S:
        strip(b,'sorrel',(-.039,23.158,-2.986),(-.173+s*.737,19.273+s*.817,-2.837),
              .843,.693,end=(1.171,.726))
    patch(p.skirt,3.391,12.664,-2.591,2.104,'saffronred',9)
    patch(p.skirt,-3.673,14.444,-2.527,1.388,'saddle',-13)
    patch(p.arms[1],f.shoulder+.346,20.935,-1.573,1.874,'saddle')
    patch(p.arms[-1],-f.shoulder-.029,22.124,-1.631,1.648,'sage',7)
    broom(p.grip[-1],-f.shoulder)
    bucket(p,f.shoulder)


def posies(p):
    return chart(p,'appleleaf',[
        '       r      p',
        '      rrr    rr',
        '    r r r     r',
        '   r rp pr   r',
        '  rpr rr      rp',
        '  prr  r     rr',
        '  r rr  r     r',
        ' rr   r  r    rp',
        ' r       r   r',
        '  r     r    rr',
        '   r   r      r',
    ])


def linen(p):
    rows=[
        'rrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrr',
        ' ',
        ' ',
        '    n        n         n          n',
        '    nu      nu         nu        nu',
        '    nun     nun       nun        nun',
        ' n  unn nn  nun   nn  nun   nn   unn   n',
        ' unn nu nu nnu    nu nnu    nun   nu nn',
        '   nnun nu nun n  nn nun  n   nnunn nn',
        '    nnu   nnun nn   nnun nn    nnu nnu',
        '   nun  nn nun nn nn  nu nn  n  nnnn',
        'nnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnnn',
        ' ',
        'rrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrr',
    ]
    def ink(x,y):
        if x>=len(rows[y]):return None
        return {'r':('berryred',2),'n':('deep',2),'u':('morning',3)}.get(rows[y][x])
    return p.rig.texture('nametape',43,len(rows),ink)


def market(p,f):
    h=p.head
    printwork=posies(p)
    cap(h,U,30.934,10.832,8.379,3.369,-24,.661)
    bevel(h,'cream',2.969,31.313,.169,4.923,3.832,8.564,.209,rz=-17,north=printwork)
    bevel(h,U,3.249,31.083,-2.243,3.499,4.278,4.238,.212,rz=-31,north=printwork)
    panel(h,U,(5.31,29.474,1.537,4.916),(2.619,33.939,.931,3.774),
          d=7.459,fall=-.393,face=printwork)
    bevel(h,U,5.197,28.609,2.386,2.029,2.134,2.077,.198,rz=17)
    for n in S:
        strip(h,U,(5.383,28.891,2.514),(5.786+.576*n,26.084+.585*n,2.741),
              .751,1.613,end=(1.259,1.866))
    skirt(p,f,F,2.193,20.651,12.571,folds=12,edge='deep',fall=-.107)
    skirt(p,f,A,3.671,20.527,12.979,folds=11,edge='breadcloth',top=f.hip+1.184,depth=7.161)
    q=p.skirt
    panel(q,U,(.014,8.021,-5.817,9.881),(0,16.327,-3.866,6.462),
          d=1.287,fall=.053)
    for i in range(-2,3):
        panel(q,'wash' if i%2 else U,(1.942*i,8.121,-6.111,1.767),
              (1.158*i,16.021,-4.121,1.141),d=.838,fall=.052)
    panel(q,U,(.012,5.317,-6.341,11.527),(.029,8.979,-6.19,10.016),
          d=1.203,face=linen(p),fall=.044,lean=.049)
    b=p.body
    panel(b,F,(0,16.167,-3.476,7.971),(0,22.577,-3.066,7.413),d=1.111)
    for s in S:
        strip(b,U,(s*2.71,22.344,-3.169),(s*2.694,24.514,-2.219),2.124,1.351)
        strip(b,F,(s*3.446,21.326,-3.471),(s*3.134,24.841,-1.923),.927,1.631)
        x=f.shoulder*s
        bevel(p.arms[s],U,x,18.997,.043,4.943,1.733,4.889,.213,rz=-s*14)
        for n in range(2):
            strip(b,'canary',(s*.581,20.987+n*.833,-3.882),
                  (-.642*s,20.17+n*.832,-3.883),.323,.419)
    belt(p,f,F,'deep',.11,1.463,plain=True)
    strip(p.trim,D,(4.631,16.076,-1.739),(6.304,12.861,-4.026),.942,.816)
    pouch(p.skirt,6.674,11.787,-4.427,4.137,4.439,2.663,roll=-16)
    bevel(p.skirt,'marigold',4.503,13.183,-4.412,1.132,1.477,2.132,.169,rz=-16)
    basket(p,f,False)

def ermine(b,start,finish,w,d,count):
    x,y,z=start
    u,v,q=finish
    strip(b,U,start,finish,w,d,end=(w*.811,d*.943))
    for i in range(count):
        t=(i+.5)/count
        h=.237*w*cos(3.03*i)
        bevel(b,'gear',x+(u-x)*t+h,y+(v-y)*t,z+(q-z)*t-d*.457,
              w*.193,w*.431,.269,.146,rz=12*cos(i*4))


def longtrain(p,f):
    q=p.cape
    brocade=goldleaf(p)
    for i in range(7):
        t=i/6
        x=-6.071+18.937*t
        y=5.336-3.846*t+.617*sin(7*t)
        z=3.941+2.754*sin(5*t)-2.813*t
        u=-4.179+8.471*t
        v=1.327+1.768*sin(t*3.142)
        panel(q,F if i in (1,4) else A,(x,y,z,4.941),(u,24.543,v,3.679),
              d=3.971,fall=-.176,face=brocade if i in (5,6) else None,
              back=brocade if i%2 else None)
    panel(q,A,(9.738,4.116,-1.899,6.234),(4.614,23.842,-.172,3.246),
          d=2.941,fall=-.311,face=brocade)
    ermine(q,(13.816,1.424,-3.693),(7.641,6.194,-3.861),2.749,2.296,3)
    ermine(q,(7.65,6.071,-3.833),(4.233,19.737,-2.664),2.553,2.267,5)
    ermine(q,(13.917,1.573,-3.26),(12.181,1.967,3.021),2.671,1.981,2)
    for s in S:
        a=p.arms[s]
        x=f.shoulder*s
        bevel(a,A,x,23.713,.161,4.771,2.326,5.324,.187,rz=-13*s)
        panel(a,A,(x+.843*s,19.038,-1.167,4.983),(x,23.674,-1.138,3.743),
              d=3.041,face=brocade,fall=-.253*s)
        if s<0:
            ermine(a,(x-1.953,23.193,-2.137),(x+1.538,24.493,-1.762),2.323,2.319,3)
        wrist=p.fore[s]
        bevel(wrist,U,x,16.017,-.113,4.431,2.741,4.747,.196,rz=s*9)
        for n in range(-1,2):
            bevel(wrist,'gear',x+1.227*n,16.016+.467*cos(3*n),-2.367,
                  .431,.782,.386,.131,rz=7*s)
        bevel(wrist,'wash',x,14.967,-.231,4.162,.616,4.432,.243,rz=-s*4)


def eagle(b,x):
    # Brass shod walking-stick. A projecting brow, swept cheek and
    # sharply hooked bill form the chased bird at the end of the grip.
    z=-.797
    strip(b,'seam',(x,Y-17.94,z),(x,Y-1.024,z),.654,.802,end=(.927,.94))
    for n,v in enumerate((16.909,9.213,3.93,3.157)):
        bevel(b,G,x,Y-v,z,1.016+.109*n,1.231 if n==0 else .511,
              .988+.131*n,.192)
    bevel(b,'bellmetal',x,Y-2.04,z,1.911,2.409,1.737,.221,rz=12)
    bevel(b,G,x+.853,Y-1.317,z,2.291,1.631,1.913,.291,rz=16)
    strip(b,G,(x+1.394,Y-1.694,z),(x+2.416,Y-2.131,z),1.339,1.486,end=(.926,1.176))
    strip(b,'marigold',(x+2.406,Y-2.109,z),(x+2.723,Y-2.986,z),.938,1.133,end=(.448,.369))
    for s in S:
        bevel(b,'ink',x+.933,Y-1.494,z+s*.946,.432,.539,.237,.216,rz=13)
        strip(b,G,(x+.002,Y-.866,z+s*.817),(x+1.423,Y-1.131,z+s*.988),.324,.344)
    strip(b,G,(x-1.196,Y-.541,z),(x+.281,Y-.391,z),1.223,1.373)


def noble(p,f):
    longtrain(p,f)
    a=p.body
    for s in S:
        panel(a,'gear',(s*1.611,14.313,-1.891,3.738),(s*1.647,23.844,-1.803,3.624),
              d=1.914,fall=.263*s)
        panel(a,'gear',(s*3.311,11.044,-2.016,2.821),(s*1.536,17.526,-2.121,3.997),
              d=1.843,fall=-.687*s)
        strip(a,'seam',(s*.819,18.214,-2.57),(s*3.059,24.161,-2.624),.479,.978)
        strip(a,U,(s*.621,23.213,-2.476),(s*2.113,25.733,-1.422),1.286,1.477)
        panel(a,U,(s*.701,21.727,-2.993,1.376),(s*.246,23.761,-2.427,.845),
              d=.761,fall=.171*s)
        brass(a,2.651*s,22.397,-3.337,.614,.257)
        bevel(p.legs[s],'gear',2.094*s,8.321,-.017,2.933,3.271,3.163,.194,rz=4*s)
        bevel(p.rig.joints['shin_'+('left' if s<0 else 'right')],G,
              2.073*s,5.136,-.176,2.761,.673,2.947,.223)
    bevel(a,'wash',0,23.666,-2.896,1.511,1.137,1.419,.215,rz=6)
    for n in range(2):
        for i in range(-4,5):
            x=i*.591
            y=20.254+.253*(i*i)*.441-n*(1.964-.09*i*i)
            bevel(a,G if i%2 else 'marigold',x,y,-3.377,
                  .774,.559,.459,.224,rz=i*9)
    belt(p,f,L,D,.097,1.039,-9)
    eagle(p.grip[-1],-f.shoulder)


def road(p,f):
    (sweeper,market,noble)[f.job-SWEEP](p,f)
