"""A former market grower, carrying the first flower through the gate."""
from math import cos, sin, radians, pi
from rig_art import SIDES
from carving import ring as R, cut, bands, strip, bevel
from sect_art import C, M, Y
from sect_anatomy import HIP, SHOULDER, PALM, set_pose, stand, yarn
from sect_court_stitch import LINEN, boots, fist, lozenge
from sect_court_heads import lock, sweep
from sect_court_watch import braids
from sect_court_pose import carry, matrix, ease, place, local, mul, plus, scale
from folk_art import HAND


def colours(p):
    yarn(p,{'leaf':'1b3631 39593e 617b49 98aa6c c1c88c',
            'sedge':'1f2b27 383e2c 525d35 777b4a 9b9b5c',
            'mend':'515023 8d8b44 b0b261 d4d184 fde8a5',
            'pollen':'7c331c b75c15 e79a1a f9ce2c ffed88',
            'stem':'0c3226 12472b 236343 409c4e 8ac55e',
            'terra':'43191d 73281c a33e21 c96031 fd9550',
            'oak':'381f22 633827 8d502f ad703f d2905b',
            'bamboo':'683726 8e502a bd7c3c e4a554 f6c873',
            'rush':'8d4f2c b4763e de9f53 f6be6b ffe0a0'})
    # Sashiko stalks stitched into the front of the apron. Golden
    # thread follows the character's house rather than the green cloth.
    chart=('       1     ','      13     ','     133  13 ','     134 133 ',
           ' 133 13 133  ','  133 1133   ','   13313     ','     13   14 ',
           '     13 133  ','  34 13133   ','  133313     ','   1331      ',
           '     13      ','     13      ','     13      ','     13      ')
    def leaf(x,y):
        code=chart[y][x]
        if code!=' ':return 'mend',int(code)
        if x in (0,12):return M,3
        return 'leaf',2+int(x in (2,3))-int(x==11)
    p.rig.texture('garden',13,len(chart),leaf)
    def woven(x,y):
        across=x%5 in (0,1)
        return ('oak',2 if y%6==0 else 3) if across and y%6<3 else ('bamboo',3-(y%3==0)-(x%5==0))
    p.rig.texture('weave',20,15,woven)


def bloom(a,x,y,z,r):
    for k in range(5):
        t=radians(k*72)
        a.box('pollen',x+.48*r*sin(t),y+.48*r*cos(t),z,.596*r,.89*r,.415*r,
              rz=-72*k,rx=6 if k%2 else -9)
    bevel(a,'terra',x,y,z-.276*r,.653*r,.641*r,.397*r)
    a.box('sun',x+.107*r,y+.108*r,z-.491*r,.225*r,.246*r,.146*r)


def leaf(a,p,q,width):
    x=tuple(.46*t+.54*u for t,u in zip(p,q))
    middle=(x[0],x[1]+.473,x[2]-.193)
    strip(a,'stem',p,middle,width*.372,.311,end=(width,.467))
    strip(a,'leaf',middle,q,width,.463,end=(width*.221,.189))


def plant(p):
    # Ringed clay pot held over the palm. The thumb comes around the rim.
    x,y,z=HAND,Y,-.24
    a=p.grip[1].joint('kit_seedling',x,y,z)
    bands(a,['terra','terra','grout'],R(y+.431,2.804,2.778,.491,x,z),
          R(y+.85,2.963,2.938,.637,x,z),R(y+2.54,3.658,3.587,.63,x,z),
          R(y+2.993,3.572,3.498,.673,x,z))
    bevel(a,'terra',x,y+2.683,z,4.019,.664,3.988)
    bevel(a,'pale',x,y+2.507,z,4.091,.18,4.061)
    bevel(a,'brogue',x,y+3.034,z,3.511,.25,3.461)
    a.path('stem',[(x,y+3.103,z),(x+.471,y+4.433,z-.193),
           (x-.47,y+6.006,z),(x-.361,y+7.187,z-.164)],.266,.277)
    leaf(a,(x+.336,y+4.06,z),(x+2.632,y+5.061,z-.657),1.406)
    leaf(a,(x+.227,y+4.747,z),(x-2.33,y+5.412,z-.172),1.209)
    leaf(a,(x-.314,y+5.822,z),(x+1.719,y+6.93,z+.607),.847)
    leaf(a,(x+.17,y+3.552,z),(x-.29,y+4.368,z-1.885),1.05)
    bloom(a,x-.364,y+7.215,z-.264,1.233)


def pannier(p):
    a=p.pack
    z=4.744
    cut(a,'bamboo',R(13.671,6.014,3.927,.723,0,z-.192),
        R(21.644,9.761,5.379,1.158,0,z+.42),north='weave',south='weave',east='weave',west='weave')
    for j in range(4):
        t=j/3
        y=13.921+t*7.79
        w=6.62+t*3.614
        d=4.238+t*1.413
        k=z-.168+t*.578
        bevel(a,'oak',0,y,k,w,.643,d)
        bevel(a,'rush',0,y+.182,k,w+.049,.25,d+.048)
    for j in range(5):
        x=(j-2)*1.987
        bevel(a,'sedge',x*.94,21.823,z+.47,1.874,.62,4.41)
        ang=(-24,-17,6,4,26)[j]
        h=(27.598,26.853,29.849,25.788,28.93)[j]
        tip=x+(h-21.6)*sin(radians(ang))
        q=z+.51+(j%2)*1.129
        strip(a,'stem',(x,21.438,q),(tip,h,q),.392,.398)
        direction=1 if j>1 else -1
        leaf(a,((x+tip)*.5,h-3.372,q),(tip+2.048*direction,h-1.247,q+.862),1.3)
        leaf(a,((x+tip)*.5,h-2.963,q),(tip-1.628*direction,h-2.197,q-1.29),1.07)
        bloom(a,tip,h,q,1.371 if j%2==0 else 1.116)
    for s,_ in SIDES:
        x=s*3.138
        strip(p.trim,'leather',(x,23.814,3.675),(x,23.947,-1.704),.763,.724)
        strip(p.trim,'leather',(x,24.122,-1.764),(x*.894,17.872,-2.113),.671,.628)
        bevel(p.trim,M,x*.963,21.316,-2.154,.871,.791,.427)
        bevel(p.trim,'leather',x*.963,21.324,-2.483,.419,.369,.346)
        strip(a,'leather',(x,23.892,3.571),(x*1.34,21.33,4.116),.816,.771)


def apron(p):
    a=p.body
    bands(a,'sedge',R(13.653,7.439,5.121,.814),R(17.691,5.944,4.029,.726),
          R(23.57,7.817,4.51,.673),R(24.617,5.132,3.603,.689))
    cut(a,'skin',R(23.77,2.67,2.689,.523),R(26.73,2.181,2.373,.516))
    bevel(a,C,0,24.153,-.126,5.624,1.358,3.996,rz=-7)
    a=p.trim
    for s,_ in SIDES:
        strip(a,LINEN,(2.213*s,24.54,-1.37),(-s*1.323,19.37,-2.274),1.516,.911)
        strip(a,C,(2.827*s,24.183,-1.572),(-.74*s,19.088,-2.537),.269,.716)
    bevel(a,LINEN,0,17.681,-.119,6.481,1.023,4.337,rz=-4)
    bevel(a,'leaf',0,17.849,-.119,6.662,.383,4.404,rz=-4)
    cut(a,'leaf',R(17.611,5.011,.58,.106,0,-2.81),R(22.513,4.587,.571,.101,0,-2.753),north='garden')
    for s,_ in SIDES:
        bevel(a,M,s*1.847,22.408,-2.919,.393,.466,.276)
    a=p.skirt
    cut(a,'sedge',R(7.852,10.796,6.427,.869,0,.168,.083),
        R(17.617,6.041,4.217,.792))
    for j in range(5):
        u=j-2
        x=2.107*u
        y=7.427+.423*u
        q='sedge' if j%2 else 'leaf'
        cut(a,q,R(y,2.708,.897,.188,x,-3.18+.289*abs(u),.181),
            R(17.691,1.26,.82,.17,x*.596,-1.94))
        a.box('mend',x,y+.571,-3.532+.266*abs(u),2.723,.453,.349,rz=11)
    cut(a,'leaf',R(6.969,5.059,.691,.091,-.18,-3.732,.177),
        R(17.731,4.028,.441,.077,0,-2.639),north='garden')
    a.box('mend',-.183,7.18,-4.091,5.192,.373,.396,rz=10)
    bevel(a,'leather',3.164,15.744,-2.669,2.304,2.394,1.653,rz=8)
    bevel(a,'oak',3.118,16.42,-3.438,2.46,1.01,.593,rz=9)
    lozenge(a,3.079,16.117,-3.816,.767,'sedge')


def roll_up(p,s):
    a=p.arms[s]
    x=s*SHOULDER
    cut(a,'skin',R(17.838,2.143,2.314,.427,x),R(20.918,2.463,2.619,.521,x))
    bands(a,LINEN,R(19.662,3.678,3.849,.859,x),R(21.021,4.174,4.593,.817,x),
          R(23.576,3.163,3.526,.686,x),R(24.141,1.428,2.73,.354,x))
    bevel(a,'leaf',x,19.881,0,3.84,1.306,3.973,rz=-s*6)
    bevel(a,'mend',x,19.603,0,3.941,.266,4.073,rz=-s*6)
    a=p.fore[s]
    cut(a,'skin',R(13.658,1.686,1.837,.403,x,-.198),R(18.884,2.269,2.363,.49,x))
    bevel(a,'leather',x,14.992,-.156,2.177,1.04,2.322)
    bevel(a,'sedge',x,14.869,-.156,2.249,.368,2.39)
    if s<0:
        fist(p,s,.981)
        return
    a=p.rig.joints['hand_right']
    bevel(a,'skin',x,PALM,-.169,1.819,1.977,1.516)
    strip(a,'skin',(x-.461,PALM+.538,-.417),(x-1.319,PALM+.033,-.924),.661,.723)
    for j in range(4):
        u=(j-1.5)*.499
        b=a.joint('petal_'+str(j),x+u,PALM,-.82)
        width=1.179 if j in (1,2) else .913
        strip(b,'skin',(x+u,PALM-.098,-.624),(x+u*1.36,PALM+.092,-.814-width),
              .467,.454,end=(.378,.443))


def gardener(p):
    colours(p)
    sweep(p,20)
    for s,_ in SIDES:
        lock(p.head,1.669*s,33.761,.294,3.849,2.013,3.873,-13*s,9)
        lock(p.head,3.838*s,29.421,-1.11,1.329,2.776,1.824,21*s,-8)
        braids(p,s,True)
        x=HIP*s
        bands(p.legs[s],'leather',R(6.298,3.25,3.298,.684,x),
              R(8.362,3.844,3.933,.671,x+.216*s),R(15.177,3.181,3.857,.626,x))
        boots(p,s,.93,tall=False)
        roll_up(p,s)
    bloom(p.head,3.551,31.443,-3.896,.938)
    apron(p)
    pannier(p)
    plant(p)


def spade(p):
    a=p.rig.joints['kit_trowel']
    a.boxes.clear()
    x,y,z=HAND,Y,-.24
    bevel(a,'oak',x,y-.925,z,1.106,16.014,1.174)
    bevel(a,'bamboo',x,y+7.015,z,1.337,1.141,1.374)
    bevel(a,'iron',x,y-8.269,z,1.554,2.659,1.446)
    bevel(a,M,x,y-7.473,z,1.622,.382,1.576)
    bands(a,['steel','iron'],R(y-14.041,.516,.483,.12,x,z-.611),
          R(y-12.441,3.451,.93,.236,x,z-.181),R(y-9.233,3.896,1.013,.181,x,z))
    for s,_ in SIDES:
        strip(a,'steel',(x+s*1.716,y-9.18,z-.287),
              (x+s*1.482,y-12.461,z-.68),.387,.81,end=(.283,.536))
    strip(a,'steel',(x,y-8.538,z-.66),(x,y-12.721,z-.636),.586,.591,end=(.23,.239))


def offering(p):
    plant_beds(p)
    a=ease(p,20)
    body=(-5,-12,3)
    spine=matrix(body)
    stand(a,6,14,3)
    set_pose(a,'body',body,(.541,.83,.327),.218)
    set_pose(a,'head',(-6,18,-9),(-.942,2.682,.758),.397)
    set_pose(a,'hem',(5,8,-3),(1.143,1.738,.49),.372)
    carry(a,1,spine,(4.416,17.987,-7.627),(.843,-1,.43),(0,-7,4),(0,8,-4),.37)
    carry(a,-1,spine,(-3.318,21.214,-3.31),(-1,-.61,.44),(6,-8,155),breath=.69)
    for clip in p.rig.clips.values():
        for k in range(4):
            bend=(9,13,12,6)[k] if clip is a else (56,61,66,73)[k]
            set_pose(clip,'petal_'+str(k),(bend,0,0),(.96,0,.42),.49+k*.031)


def plant_beds(p):
    """Two hands on the same shaft. Extend the spade over a furrow,
    turn it and draw a channel in the soil, lift, and repeat. Keep the
    toe of the spade ahead of either foot through the whole stroke."""
    a=p.rig.clips['animation.gardener.garden']
    stand(a,10.5,17,6)
    height=-next(iter(a.tracks['root']['position'].values()))[1]
    marks={}
    def put(name,rotation):marks.setdefault(name,{})[t]=rotation
    for k in range(49):
        t=k/48
        u=t*4*pi
        lift=max(0,sin(u))
        reach=(1-cos(u))*.5
        turn=-3.441+9.374*reach
        body=(-34.477-4.1*reach+7.491*lift,turn,-4.161-1.247*reach)
        spine=matrix(body)
        put('body',body)
        put('head',(-6.642-5*reach,-7.131-2.563*reach+1.626*lift,2.467))
        put('hem',local(spine,matrix((-2.441+1.371*lift,turn*.68,-2.167))))
        handle=matrix((8.675+10.562*reach-3.341*lift,8.617-3.481*reach,17.419+3.185*reach))
        axis=mul(handle,(0,1,0))
        y=14.04*axis[1]+height-.627+.32*reach+2.339*lift
        right=(2.812+.928*reach,y,-8.127-1.698*reach-2.657*lift)
        left=plus(right,scale(axis,5.728))
        for side,key,end,pole in ((1,'right',right,(1,-.21,.761)),
                                  (-1,'left',left,(-1,-.781,.436))):
            upper,fore=place(spine,side,end,pole)
            put('arm_'+key,local(spine,upper))
            put('fore_'+key,local(upper,fore))
            grip=local(fore,handle)
            put('grip_'+key,grip)
            put('hand_'+key,grip)
    for key,path in marks.items():
        a.tracks.setdefault(key,{}).pop('rotation',None)
        a.rot(key,path)
