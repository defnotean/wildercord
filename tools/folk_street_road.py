"""Last along the high street, a street cleaner, a shopper and a courtier."""
from math import cos,sin,radians
from carving import ring as R,bands,cut,strip,bevel
from folk_window_cut import A,F,G,S,U,D,L,B,panel,PALM as Y
from folk_window_seams import belt,skirt,pouch,chart
from folk_window_caps import brass,cap
from folk_street_stalls import basket
from folk_street_guild import planted_grip
from folk_portraits import SWEEP
from rig_art import SIDES


def broom(b,x,worn=False):
    y=Y
    z=-1.063
    top=y+(5.018 if worn else 4.263)
    strip(b,'saddle',(x,y-16.139,z),(x,top,z),1.143,1.136)
    if worn:
        bevel(b,'marl',x,top-.163,z,1.077,.413,1.137,.256,rz=-9)
        for n in (-1,1):
            strip(b,'lock',(x+n*1.487,y-14.936,z+.141),
                  (x+n*4.971,y-18.433+.261*n,z-.818),.407,.436)
            strip(b,'saddle',(x+n*4.921,y-18.408+.261*n,z-.761),
                  (x+n*5.933,y-18.967,z-.216),.396,.331)
    for n in range(3):
        bevel(b,'lock',x,y-1.97+2.87*n,z,1.183,.248,1.207,.164,rz=-9+n*11)
    for n in range(9):
        t=radians(40*n)
        foot=(x+2.811*cos(t),y-21.387+.113*sin(3*t),z+1.821*sin(t)-.426)
        strip(b,D if n%2 else 'lock',(x+.731*cos(t),y-15.211,z+.569*sin(t)),
              foot,.897,.869,end=(.851,.942),lap=.117)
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
        strip(b,'cream' if j%2 else 'crust',(x-.411*w,y-k+.221,z-.412*w),
              (x+.374*w,y-k-.143,z-.41*w),.217,.361)


def bucket(p,x):
    b=p.grip[1].joint('pail',x,Y,-.659)
    q=Y-4.613
    z=-.997
    # Twelve individually sloped staves, dark iron hoops and a soaked
    # cloth folded twice over the outside rim. Let the handle pivot in
    # the fist while the bottom swings below it.
    b.hoop(D,x,q+.917,z,3.249,.522,.683,10,0,180)
    for n in range(12):
        t=radians(n*30)
        u=x+2.896*sin(t)
        v=z+2.526*cos(t)
        cut(b,(L,'lock',D)[n%3],R(q-5.817,1.443,.858,.184,x+(u-x)*.851,z+(v-z)*.864),
            R(q+.593+.169*(n%2),1.622,.983,.211,u,v),ry=n*30)
    # The upper iron hoop follows the staves around an open mouth.
    # The dark water surface sits over a model unit below the lip.
    bevel(b,'asea',x,q-1.294,z,5.394,.327,4.733,.274)
    bevel(b,B,x,q-5.646,z,5.876,.526,5.411,.222)
    for j in range(2):
        v=q-5.347+j*5.39
        if not j:
            bevel(b,'gear',x,v,z,6.122,.719,5.819,.261)
            bevel(b,'links',x,v+.29,z,6.168,.192,5.876,.261)
        else:
            for i in range(12):
                t=radians(i*30)
                cx=x+3.172*sin(t)
                cz=z+2.824*cos(t)
                bevel(b,'gear',cx,v,cz,1.882,.732,.573,.173,ry=i*30)
                b.box('links',cx,v+.269,cz,1.853,.178,.614,ry=i*30)
        for s in S:
            bevel(b,'links',x+2.341*s,v,z-2.749-.282*j,.324,.391,.453,.212)
    for s in S:
        strip(b,D,(x+3.247*s,q+.921,z),(x+3.292*s,q-.534,z),.459,.687)
        bevel(b,'gear',x+3.397*s,q-.241,z,.691,.521,1.093,.199,rx=12)
    cloth=chart(p,'mop',[
        'q v',
        'w v',
        '  q',
        ' v ',
        ' ww',
        ' q ',
        'vv ',
        '  w',
        'w  ',
        ' w ',
        'vv ',
        ' qq'])
    for n in range(4):
        u=x-.987+.647*n
        h=q-3.182+(.283 if n%2 else -.218)-.317*n
        panel(b,U if n%2 else 'wash',(u-.337,h,z-3.637,.924),
              (u,q+.976,z-3.149,.848),d=.741,face=cloth)
        bevel(b,U,u,q+.923,z-2.738,1.087,.674,1.761,.159,rx=-6)
        bevel(b,'cream',u-.213,h+.792,z-3.932,.994,.427,.397,.17,rz=-12)
    p.motion.append(('pail',(6.21,4.23,5.397),.237))


def handle(p,f):
    # Fingers curl down around the bucket handle across the palm.
    x=f.shoulder
    b=p.grip[1].joint('bucket_hold',x,Y,-.659)
    bevel(b,'skin',x,Y+.089,-.659,2.057,1.476,1.599,.197,rz=-7)
    for i in range(4):
        u=x+(i-1.5)*.529
        end=Y-.641-.276*(i in (1,2))
        strip(b,'skin',(u,Y+.381,-.811),(u+.043,end,-1.526),.574,.817)
        strip(b,'skin',(u+.043,end,-1.526),(u-.064,end-.139,-.834),.483,.612)
    strip(b,'skin',(x-.847,Y+.291,-.353),(x-1.019,Y-.427,-1.573),.672,.811)
    planted_grip(p,f,-1,Y,-1.063,False)


def nightcap(p,f):
    h=p.head
    cap(h,A,30.688,9.431,8.146,3.471,-19,.164)
    bevel(h,'saddle',.347,32.371,.011,9.694,1.081,8.536,.249,rz=-19)
    bevel(h,F,-.061,31.421,-.063,9.747,1.423,8.681,.24,rz=-19)
    bevel(h,A,-.037,30.907,.037,9.861,.587,8.744,.199,rz=-19)
    strip(h,F,(-3.739,32.491,-3.981),(.587,30.793,-4.393),.813,.653)
    strip(h,A,(.371,30.846,-4.383),(4.177,29.019,-3.554),
          .967,1.097,end=(1.314,1.373))
    for k in range(5):
        bevel(h,'marl',1.894+k*.432,30.591-.184*k,-4.553+.118*k,
              .217,.477,.227,.166,rz=-27)
    strip(h,A,(1.27,32.79,.612),(5.172,33.183,1.476),3.681,7.844,end=(3.122,5.324))
    strip(h,F,(3.438,32.86,.738),(4.792,33.197,1.191),4.382,6.878,end=(3.997,6.181))
    strip(h,A,(3.844,32.951,.689),(4.296,33.136,.971),4.473,7.018)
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


def tied_neckerchief(p):
    """Wind the red cotton through a knot on the left side of the placket."""
    b=p.body
    bevel(b,'sorrel',.061,23.81,-.448,5.136,1.527,4.263,.268,rz=-7)
    strip(b,'sorrel',(-1.977,24.319,-1.692),(-.357,22.919,-3.214),
          1.217,1.547,end=(.932,1.017))
    strip(b,'sorrel',(2.098,24.171,-1.773),(-.212,22.837,-3.226),
          1.284,1.563,end=(.782,.981))
    strip(b,'saddle',(1.867,24.569,-2.183),(-.33,23.109,-3.585),
          .278,.607,end=(.291,.292))
    # The short end doubles back. A crease runs down the long end,
    # whose knotted corner swings further than the end under the lapel.
    c=b.joint('neckerchief',-.347,22.741,-3.261)
    panel(c,'sorrel',(.463,20.211,-3.373,.761),(-.091,22.993,-3.189,.664),
          d=.654,fall=-.213)
    panel(c,'berryred',(.667,20.316,-3.695,.191),(-.039,22.736,-3.476,.268),
          d=.189,fall=-.264)
    panel(c,'sorrel',(-1.407,19.441,-3.858,1.282),(-.397,22.986,-3.316,.916),
          d=.715,fall=-.274)
    panel(c,'sorrel',(-1.293,19.093,-3.693,.857),(-.586,20.767,-3.471,.792),
          d=.799,fall=.197)
    panel(c,'berryred',(-1.536,19.899,-4.164,.452),(-.427,22.727,-3.647,.243),
          d=.216,fall=-.347)
    bevel(b,'sorrel',-.441,23.017,-3.384,1.408,1.076,1.286,.199,rz=-17)
    bevel(b,'berryred',-.557,23.123,-3.698,.834,1.071,.691,.193,rz=16)
    bevel(b,'saddle',-.271,23.414,-4.047,.357,.168,.196,.167,rz=18)
    p.motion.append(('neckerchief',(4.629,2.14,6.49),.38))


def mended_coat(p,f):
    # The old patches have faded differently in the sun. Small gaps
    # between the stitches leave each patch legible at arm's length.
    patch(p.skirt,2.944,12.387,-2.791,2.224,'sorrel',9)
    panel(p.skirt,'sorrel',(2.748,11.574,-3.011,1.743),(3.127,13.469,-2.965,1.409),
          d=.179,fall=.075)
    for u,y,turn in ((2.326,13.361,21),(3.439,13.538,-11),(3.893,11.489,8)):
        p.skirt.box('marl',u,y,-3.059,.156,.419,.178,rz=turn)
    patch(p.arms[1],f.shoulder+.251,20.677,-1.733,2.431,'marl',-12)
    panel(p.arms[1],'saddle',(f.shoulder+.383,19.416,-1.944,1.737),
          (f.shoulder+.181,20.156,-1.897,1.893),d=.256,fall=-.19,lean=-.109)
    patch(p.arms[1],f.shoulder-.584,19.587,-1.513,.802,'marl',9)
    patch(p.arms[-1],-f.shoulder-.117,21.642,-1.612,1.344,'sage',12)
    patch(p.body,2.621,17.874,-2.764,1.483,'marl',-9)
    patch(p.skirt,-3.583,13.517,-2.847,1.247,'saddle',-14)
    for s in S:
        # A turned hem, narrow welt up each long trouser fold, and
        # a satin ridge where the light catches the turned linen cuff.
        x=s*2.063
        p.legs[s].box('lock',x+s*.413,9.657,-2.093,.537,3.676,.363,rz=2*s)
        p.legs[s].box('marl',x-s*.714,8.524,-2.097,.346,2.238,.216,rz=-2*s)
        panel(p.skirt,A,(s*2.373,10.361+s*.176,-2.513,1.919),
              (s*2.431,10.993,-2.562,1.893),d=.641,fall=s*.102,lean=s*.112)
        bevel(p.fore[s],'cream',s*f.shoulder,15.954,-.178,3.718,.456,3.911,.224,rz=s*7)
    bevel(p.body,'lock',-.49,16.491,-2.669,1.617,1.349,.534,.177,rz=4)
    strip(p.skirt,'marl',(-.053,16.381,-2.977),(-.913,13.276,-3.186),.501,.387)
    for y in (14.457,15.249):
        bevel(p.skirt,'crust',-.649+(y-14.639)*.221,y,-3.127,.628,.273,.512,.164,rz=7)


def sweeper(p,f,*,custom=False):
    if not custom:nightcap(p,f)
    handle(p,f)
    b=p.body
    for s in S:
        # Worn placket pulling in at the waist. The open collar folds
        # back below the ear, well outside the knot of the red scarf.
        bands(b,A,R(14.416,2.697,3.863,.671,s*2.397,-1.069,-s*.078),
              R(16.627,2.314,3.436,.513,s*2.311,-.939,-s*.119),
              R(21.437,2.639,3.884,.709,s*2.614,-.861,s*.119),
              R(24.439,2.169,3.373,.541,s*2.563,-.591,-s*.127))
        strip(b,F,(s*1.172,14.731,-2.918),(s*1.379,23.937,-2.501),.487,.576)
        for n in range(4):
            bevel(b,A,1.231*s,16.621+n*1.834,-3.014+.086*n,.58,.546,.357,.166,rz=s*(7-n*4))
        strip(b,A,(s*2.971,23.428,-1.254),(s*1.693,25.797,-.539),1.451,1.816)
        strip(b,F,(s*2.347,23.711,-1.984),(s*1.564,25.694,-1.034),
              .687,1.123,end=(.974,1.321))
        # Cut back the outside edge on the pail side to clear the hoop.
        width,offset=(3.304,2.761) if s>0 else (4.523,3.394)
        if custom and not f.girl:
            panel(p.skirt,A,(s*4.412,10.122+s*.338,.203,3.178),
                  (s*2.618,16.122,-.271,2.691),d=4.991,fall=s*.176)
        else:
            panel(p.skirt,A,(s*offset,10.566,-.003,width),(s*2.463,16.122,-.271,2.817),
                  d=5.281,fall=.191*s)
            strip(p.skirt,F,(s*1.318,10.732,-2.621),(s*1.149,15.917,-2.849),
                  .371,.306,lap=.177)
        x=s*f.shoulder
        bevel(p.fore[s],'wash',x,16.261,-.091,3.611,.763,3.716,.213,rz=4*s)
        bevel(p.fore[s],U,x,15.976,-.168,3.479,.653,3.842,.198,rz=7*s)
        breeches='sable_ink' if custom and f.girl else 'marl' if custom else B
        bands(p.legs[s],breeches,R(6.917,3.356,3.816,.764,2.07*s),
              R(9.283,3.783,4.219,.913,2.07*s),R(13.128,3.541,3.961,.873,2.071*s))
        if not custom:
            bevel(p.legs[s],D,2.071*s,7.614,.053,3.697,1.256,4.167,.216,rz=5*s)
    belt(p,f,D,B,.21,1.337)
    for i in range(4):
        bevel(b,'marigold',1.423,17.236+1.346*i,-3.084,.443,.467,.516,.167)
    for n in range(2):
        strip(p.skirt,L,(-.141,16.147,-2.814),(-.924+.542*n,12.417+.369*n,-3.018),
              .392,.441)
        bevel(p.skirt,'straw',-.921+.541*n,12.711+.369*n,-3.083,.469,.586,.428,.181)
    original=f.first and not custom
    if original:
        tied_neckerchief(p)
    else:
        patch(p.body,2.627,17.326,-2.617,1.283,'saddle',11)
        bevel(b,'sorrel',.041,23.957,-.393,5.521,1.884,4.506,.247,rz=-7)
        bevel(b,'berryred',-.227,22.984,-2.936,1.217,1.069,1.223,.183,rz=-9)
        for s in S:
            strip(b,'sorrel',(-.039,23.158,-2.986),(-.391+s*.791,19.859+s*.498,-3.604),
                  .898,.841,end=(1.134,.821))
            strip(b,'berryred',(-.142,22.881,-3.347),(-.482+s*.821,20.016+s*.449,-3.996),
                  .29,.296,end=(.531,.354))
    if custom:
        # The lining never shows as a rectangular panel on the back.
        panel(b,A,(.003,14.386,1.864,6.628),(.069,23.617,1.913,7.369),d=1.094)
        panel(p.skirt,A,(0,10.223,2.128,8.886),(0,15.101,1.846,6.953),d=1.169)
        if f.girl:
            broom(p.grip[-1],-f.shoulder)
            bucket(p,f.shoulder)
            return
    if original:
        mended_coat(p,f)
    else:
        patch(p.skirt,2.879,12.416,-2.826,2.268,'berryred',9)
        patch(p.body,3.255,18.759,-2.779,1.252,'marl',-13)
        patch(p.arms[1],f.shoulder-.496,19.271,-1.347,1.069,'marl',19)
        patch(p.skirt,-3.482,14.013,-2.912,1.388,'saddle',-13)
        patch(p.legs[1],2.261,8.447,-1.971,1.324,'saddle',-9)
        patch(p.arms[1],f.shoulder+.346,20.935,-1.573,2.189,'marl')
        patch(p.arms[-1],-f.shoulder-.029,22.124,-1.631,1.648,'sage',7)
    broom(p.grip[-1],-f.shoulder,original)
    bucket(p,f.shoulder)


def posies(p):
    return chart(p,'appleleaf',[
        '  q       r ',
        '  q      rr ',
        '  q   r  r   ',
        '     rpr r r',
        ' rr   r  rr ',
        ' rr      r  ',
        '   rp r rpr ',
        '   rrr   r  ',
        '    r    r r',
        '   rpr   rr ',
        '    r    r  ',
        'qqqqqqqqqqqq',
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
    cap(h,U,30.619,10.267,7.863,3.046,-14,.733)
    # A square kerchief folded in two and knotted behind the near ear.
    # Carry the print over the chamfer as the panel turns away from us.
    cut(h,'cream',R(29.422,4.411,7.173,.753,5.031,1.346,-.213,.058),
        R(33.981,3.723,6.681,.814,2.617,.313,-.192,-.163),
        north=printwork,west=printwork,south=printwork,up=printwork)
    cut(h,U,R(29.468,2.553,6.749,.626,6.141,1.744,-.133,.068),
        R(33.794,2.063,5.287,.493,3.664,.083,-.257,-.128),
        north=printwork,west=printwork,south=printwork,up=printwork)
    strip(h,'pique',(2.813,33.442,-2.784),(5.923,29.019,-1.796),
          .748,.969,end=(.814,1.194))
    # Red stitches follow the diagonal front edge of the fold.
    for n in range(4):
        bevel(h,'berryred',3.312+.704*n,33.121-.94*n,-3.221+.213*n,.567,.537,.477,.126,rz=27)
    bevel(h,U,5.197,28.609,2.681,2.029,2.134,2.077,.198,rz=17)
    for n in S:
        # The short tails rest above the shoulder through the head turn.
        strip(h,U,(5.383,28.931,2.871),(5.786+.576*n,27.289+.291*n,3.438),
              .751,1.613,end=(1.259,1.712),west=printwork)
    skirt(p,f,F,3.518,18.717,12.491,folds=12,edge='deep',fall=-.062)
    skirt(p,f,A,4.664,18.631,12.983,folds=11,edge='breadcloth',
          top=f.hip+1.184,depth=7.161,off=.281,fall=-.069)
    q=p.skirt
    panel(q,U,(.014,8.021,-5.817,9.881),(0,16.327,-3.866,6.462),
          d=1.287,fall=.053)
    for i in range(-2,3):
        panel(q,'wash' if i%2 else U,(1.942*i,8.121,-6.111,1.767),
              (1.158*i,16.021,-4.121,1.141),d=.838,fall=.052)
    for s in S:
        for n in range(2):
            edge=s*(6.087+1.358*n)
            panel(q,A,(edge,4.642+.71*n,-5.709+n*.931,2.761),
                  (s*(3.576+.823*n),15.447,-2.361+.487*n,1.289),
                  d=1.471,fall=-s*.116)
            strip(q,'breadcloth',(edge-.731*s,4.766+.71*n,-6.139+n*.917),
                  (s*(3.503+.794*n),15.179,-2.551+.477*n),
                  .498,.456,end=(.251,.283))
    panel(q,U,(.012,6.213,-6.654,11.148),(.029,9.367,-6.217,10.083),
          d=1.203,face=linen(p),fall=.044,lean=.049)
    b=p.body
    panel(b,F,(0,16.167,-3.476,7.971),(0,22.867,-3.066,7.413),d=1.111)
    panel(b,U,(0,22.703,-3.017,5.561),(0,23.541,-2.887,5.311),d=1.291)
    panel(b,'skin',(0,23.262,-3.118,3.941),(0,25.23,-1.643,4.577),d=1.393,face='shell_light')
    for s,side in SIDES:
        strip(b,U,(s*2.71,22.344,-3.169),(s*2.694,24.514,-2.219),2.124,1.351)
        strip(b,F,(s*3.446,21.326,-3.471),(s*3.134,24.841,-1.923),.927,1.631)
        x=f.shoulder*s
        shin=p.rig.joints['shin_'+side]
        bevel(shin,'breadcloth',2.07*s,3.594,-.011,3.396,1.243,3.972,.219,rz=s*4)
        bevel(p.arms[s],U,x,18.997,.043,4.943,1.733,4.889,.213,rz=-s*14)
        for n in range(2):
            strip(b,'canary',(s*.581,20.987+n*.833,-3.882),
                  (-.642*s,20.17+n*.832,-3.883),.323,.419)
    belt(p,f,F,'deep',.11,1.463,plain=True)
    # Fasten the purse outside the pocket, clear of the swinging
    # willow rim. The new strap follows the raised side of the skirt.
    strip(p.trim,D,(4.631,16.076,-1.739),(7.061,12.411,-3.767),.942,.816)
    pouch(p.skirt,7.114,11.611,-4.038,4.461,4.636,2.961,roll=-14)
    bevel(p.skirt,'marigold',5.288,12.621,-4.137,1.132,1.477,2.132,.169,rz=-16)
    basket(p,f,False)

def ermine(b,start,finish,w,d,count):
    # A continuous turned strip, with a narrow shaded seam on the
    # outside. The dark ermine tails follow that strip all the way round
    # the curved corner rather than making a string of separate cuffs.
    x,y,z=start
    u,v,q=finish
    dx,dy,dz=u-x,v-y,q-z
    span=max(.001,(dx*dx+dy*dy)**.5)
    nx,ny=dy/span,-dx/span
    def at(t,r=0,depth=0):
        return (x+dx*t+r*nx*w,y+dy*t+r*ny*w,z+dz*t-depth*d)
    strip(b,'pique',at(0,0,.158),at(1,0,.164),w,d*1.113,
          end=(w*.941,d*1.084),lap=.267)
    if abs(dz)>span:
        return
    strip(b,'cream',at(.023,-.397,.3),at(.99,-.408,.29),w*.211,d*.733,
          end=(w*.148,d*.681),lap=.142)
    for i in range(count):
        t=(i+.51)/count
        h=.18*cos(2.99*i)+.043*sin(x)
        # Dark leathers are stitched into the pale fur in two ranks.
        k=.064/count
        strip(b,'gear',at(t-k*1.6,h,.715),at(t+k*1.31,h-.012,.715),
              w*.152,.218,end=(w*.212,.263),lap=.073)
        if count>2:
            strip(b,'gear',at(t+k,h,.721),at(t+2.13*k,h+.055,.701),
                  w*.157,.206,end=(w*.061,.193),lap=.046)
        if i%2==1:
            u0=.39 if i%4==1 else -.411
            strip(b,'pique',at(t-k*3,u0,.435),at(t+k*1.87,u0*.908,.423),
                  .317,.438,end=(.453,.523))


def longtrain(p,f):
    q=p.cape
    # The gilt sprigs follow the edge of each fold, leaving the broad
    # purple panels clean across the back and round the elbow.
    brocade=chart(p,'courtSprig',[
        '    2',
        '   121',
        '    1   2',
        '1   1  12',
        '21  1 1',
        ' 11 11',
        '   11',
        '    1',
        '    0    ',
        '',
        '',
        '',
        ' 2     2 ',
        ' 11   11 ',
        '  11 11  ',
        '   111',
        '    1',
        '   121',
        '    1',
        '',
        '001111100'])
    for i in range(7):
        t=i/6
        x=-6.071+18.937*t
        y=5.336-3.487*t+.584*sin(7*t)
        z=3.941+2.754*sin(5*t)-2.813*t
        u=-4.179+8.471*t
        v=1.327+1.768*sin(t*3.142)
        panel(q,F if i in (1,4) else A,(x,y,z,4.941),(u,24.543,v,3.679),
              d=3.971,fall=-.176,face=brocade if i in (5,6) else None,
              back=brocade if i%2 else None)
    if f.first:
        # The embroidered edge is turned back over a darker, hanging
        # fold. A second pleat fans out below the lifted elbow. Keep
        # the narrow shoulder and leave the belt and raised hand free.
        panel(q,F,(11.274,3.249,-.543,5.476),(7.476,19.129,-.669,3.889),
              d=2.913,fall=-.418,lean=-.146)
        panel(q,A,(10.774,4.029,-1.966,6.231),(7.518,19.739,-1.366,4.687),
              d=2.969,fall=-.392,lean=.238,face=brocade)
        panel(q,A,(9.011,6.298,-2.613,3.519),(5.147,22.124,-1.276,3.473),
              d=1.467,fall=-.484,face=brocade)
        strip(q,F,(11.943,3.826,-3.162),(8.619,17.244,-2.815),.537,.673)
        panel(q,A,(-4.171,4.232,2.746,5.611),(-2.398,16.621,2.217,4.851),
              d=1.657,fall=.206)
    else:
        panel(q,A,(9.738,4.116,-1.899,6.234),(4.614,23.842,-.172,3.246),
              d=2.941,fall=-.311,face=brocade)
    ermine(q,(13.816,1.683,-3.693),(7.641,6.194,-3.861),2.936,2.441,4)
    ermine(q,(7.61,6.119,-3.817),(6.125,12.942,-2.911),2.739,2.121,4)
    ermine(q,(6.125,12.817,-2.911),(4.563,19.036,-1.973),2.571,2.127,3)
    ermine(q,(13.917,1.937,-3.26),(12.181,2.173,3.021),2.671,1.981,2)
    # Narrow shoulders under the mantle. Leave the chain and the front
    # of the tailoring visible between the two turned-back sleeves.
    for s,side in SIDES:
        a=p.arms[s]
        x=f.shoulder*s
        bands(a,A,R(18.567,4.276,4.571,.897,x,.162,-s*.157),
              R(21.536,4.536,4.939,1.117,x,.172,-s*.124),
              R(23.617,4.062,4.438,.947,x-s*.177,.173,-s*.171),
              R(24.793,3.071,3.414,.631,x-s*.889,.164,-s*.312))
        panel(a,A,(x+.171*s,19.346,-1.971,3.719),(x,23.536,-1.594,3.331),
              d=1.373,face=brocade,fall=-.117*s)
        strip(a,F,(x-1.857*s,24.671,-1.527),(x+1.841*s,23.479,-1.127),
              .776,2.916,end=(.982,2.481))
        if s>0 and f.first:
            panel(a,A,(x+1.384,21.58,-2.563,3.691),(x-.271,24.633,-1.761,3.786),
                  d=.896,fall=-.216,lean=.294)
            strip(a,F,(x-.316,21.679,-3.022),(x+3.063,21.132,-2.882),.34,.377)
        if s<0:
            if f.first:
                # The cape turns over the shoulder. The inner part moves
                # with the clasp while the outer edge follows the arm.
                ermine(p.body,(-2.248,24.005,-1.361),(-4.777,23.241,-2.159),1.967,2.111,2)
                ermine(a,(x-1.694,21.968,-2.522),(x+.603,22.879,-2.399),1.949,2.382,2)
            else:
                ermine(a,(x-2.019,23.333,-2.148),(x+.207,23.466,-1.996),2.097,2.151,3)
        wrist=p.fore[s]
        # The cane hand is raised. Its loose cuff hangs at the wrist
        # while the other sleeve, under the mantle, turns at the elbow.
        h=18.617 if s>0 else 16.017
        cuff=(a if s>0 else wrist).joint('drape_'+side,x,h,.071)
        bottom=h-(8.106 if s>0 else 7.121)
        if s>0:
            panel(cuff,A,(x+1.173,bottom,.839,5.047 if f.first else 4.671),(x+.431,h+1.329,-.119,4.259),
                  d=3.911,fall=-.319,face=brocade)
            ermine(cuff,(x-.877,bottom+.437,-1.872),(x-1.117,h+.532,-2.041),
                   1.617,1.836,4)
        else:
            # Leave a deep fold behind the hooked beak of the cane.
            panel(cuff,A,(x+2.671,bottom,3.289,4.647),(x+.919,h+1.329,1.993,3.961),
                  d=3.147,fall=.271,face=brocade)
            ermine(cuff,(x+4.336,bottom+.437,1.623),(x+2.391,h+.417,.425),
                   1.994,1.437,4)
        bevel(wrist,U,x,16.017,-.113,3.847,2.71,4.159,.196,rz=s*9)
        for n in range(-1,2):
            bevel(wrist,'gear',x+1.116*n,16.016+.416*cos(3*n),-2.157,
                  .431,.782,.386,.131,rz=7*s)
        bevel(wrist,'wash',x,14.967,-.231,3.588,.616,3.987,.243,rz=-s*4)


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
    # The bird looks along the line of the knuckles. A tapered hook
    # leaves air beneath the upper mandible and above the brass collars.
    strip(b,'bellmetal',(x+1.171,Y-1.682,z),(x+2.414,Y-2.331,z-.122),
          1.109,1.38,end=(.578,.802))
    strip(b,G,(x+1.219,Y-1.476,z),(x+2.462,Y-1.909,z-.159),
          .922,1.385,end=(.83,1.074))
    strip(b,G,(x+2.375,Y-1.876,z-.173),(x+2.984,Y-2.483,z-.219),
          .884,1.078,end=(.502,.604))
    strip(b,'marigold',(x+2.963,Y-2.465,z-.219),(x+3.096,Y-2.911,z-.253),
          .527,.681,end=(.182,.244))
    strip(b,'light',(x+1.958,Y-1.589,z-.494),(x+2.704,Y-2.027,z-.551),
          .171,.244,end=(.124,.141))
    for s in S:
        bevel(b,'links',x+1.111,Y-1.534,z+s*.94,.656,.549,.237,.216,rz=13)
        bevel(b,'ink',x+1.124,Y-1.532,z+s*1.056,.411,.427,.164,.219,rz=13)
        bevel(b,'pique',x+1.213,Y-1.462,z+s*1.15,.116,.141,.044)
        strip(b,'light',(x+.118,Y-2.349,z+.798*s),(x+1.304,Y-1.851,z+.914*s),.291,.217,
              end=(.198,.159))
        strip(b,G,(x+.002,Y-.866,z+s*.817),(x+1.423,Y-1.131,z+s*.988),.324,.344)
    strip(b,G,(x-1.196,Y-.541,z),(x+.281,Y-.391,z),1.223,1.373)
    h=b.joint('eagle_rest',x,Y,z)
    bevel(h,'skin',x-.539,Y+.194,z+.061,2.287,1.397,2.117,.214,rz=-11)
    for n in range(4):
        u=x-1.241+n*.519
        down=Y-1.058+.184*abs(1.437-n)
        strip(h,'skin',(u,Y+.483,z+.311),(u-.167,Y+.071,z-1.281),
              .592,.694,end=(.466,.676))
        strip(h,'skin',(u-.167,Y+.071,z-1.281),(u-.236,down,z-1.237),
              .493,.583,end=(.423,.491))
    strip(h,'skin',(x+.749,Y+.437,z+.266),(x+1.318,Y-.233,z-.414),.726,.774)


def noble(p,f):
    longtrain(p,f)
    a=p.body
    for s in S:
        panel(a,'mallet',(s*1.611,14.313,-1.891,3.738),(s*1.647,23.844,-1.803,3.624),
              d=1.914,fall=.263*s)
        panel(a,'mallet',(s*2.531,11.222,-1.958,2.132),(s*1.459,17.526,-2.138,3.472),
              d=1.843,fall=-.687*s)
        strip(a,'seam',(s*.819,18.214,-2.57),(s*3.059,24.161,-2.624),.479,.978)
        strip(a,U,(s*.511,23.026,-1.988),(s*1.36,24.763,-1.147),.594,.953)
        panel(a,U,(s*.539,21.174,-2.982,.766),(s*.213,23.416,-2.46,.413),
              d=.761,fall=.171*s)
        if f.first:
            strip(a,'cream',(s*.169,23.516,-2.633),(s*1.671,25.374,-1.569),
                  .598,.483,end=(.938,.772))
            panel(a,U,(s*.535,21.843,-3.08,.879),(s*.241,23.612,-2.923,.447),
                  d=.538,fall=.261*s)
        brass(a,2.651*s,22.397,-3.337,.614,.257)
        strip(a,'links',(s*1.249,17.151,-3.088),(s*3.351,11.577,-2.936),.396,.427)
        strip(a,'gear',(s*1.504,20.813,-2.928),(s*1.583,16.188,-2.981),.463,.413)
        strip(a,'cream',(s*.348,22.971,-2.876),(s*.483,20.965,-3.213),
              .579,.553,end=(.971,.492))
        if f.first:
            strip(p.legs[s],'gear',(s*2.136,7.238,-1.515),(s*2.552,13.609,-1.717),
                  .487,.242,end=(.625,.219))
        else:
            bevel(p.legs[s],'gear',2.094*s,8.321,-.017,2.933,3.271,3.163,.194,rz=4*s)
        bevel(p.rig.joints['shin_'+('left' if s<0 else 'right')],G,
              2.073*s,5.136,-.176,2.761,.673,2.947,.223)
    bevel(a,'wash',0,23.054,-2.896,.993,.657,1.114,.215,rz=6)
    for n in range(2):
        for i in range(-4,5):
            x=i*.591
            y=20.254+.253*(i*i)*.441-n*(1.964-.09*i*i)
            bevel(a,G if i%2 else 'marigold',x,y,-3.377,
                  .774,.559,.459,.224,rz=i*9)
    belt(p,f,L,D,.097,1.039,-9)
    bevel(a,D,.063,17.023,-3.051,6.286,.881,.627,.174,rz=-7)
    bevel(a,G,-.734,17.149,-3.339,1.708,1.041,.422,.183,rz=-7)
    bevel(a,D,-.734,17.149,-3.547,1.139,.613,.207,.169,rz=-7)
    # Separate the two leaves and inlay the folded seam in gold.
    for s in S:
        strip(a,G,(s*.937,16.317,-3.079),(s*2.196,12.278,-2.934),.136,.167)
        strip(a,'gear',(s*1.317,16.319,-3.114),(s*3.249,12.11,-2.901),.436,.207)
    eagle(p.grip[-1],-f.shoulder)


def road(p,f):
    (sweeper,market,noble)[f.job-SWEEP](p,f)
