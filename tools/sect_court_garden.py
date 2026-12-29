"""A former market grower, carrying the first flower through the gate."""
from math import cos, sin, radians, pi
from rig_art import SIDES
from carving import ring as R, cut, bands, strip, bevel
from sect_art import C, M, Y
from sect_anatomy import HIP, SHOULDER, PALM, set_pose, stand, yarn
from sect_court_stitch import LINEN, boots, fist, lozenge
from sect_court_houses import plait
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
    # A bud on the bodice and a second, climbing pair of marigolds
    # below the knot. Edge thread carries the house colours.
    top=('         4         ','       44444       ','      4411144      ',
         '     441333144     ','     343333343     ','       13331       ',
         '    3   232   3    ','   341  23   34    ','   3341 23  343    ',
         '     34123 343     ','      342334       ','        23         ',
         '   4    23    4    ','    33  23  33     ','      332333       ',
         '        23         ','        23         ','        23         ')
    strands=('             3     ','            3      ','           3       ',
             '      4    34      ','    3444  1333     ','    44334 23 3     ',
             '   343233423       ','    4333413        ','     233 13  334   ',
             '      23 13 341    ','    1  3213341     ','    41   2341      ',
             '    331  23        ','     331 23        ','       3123   4    ',
             '        123  444   ','         23 43234  ','         234322344 ',
             '    34    134334   ','     341  13 34    ','      341 23 3     ',
             '       343133      ','         132       ','     3    23  34   ',
             '     43   23 343   ','      331 23341    ','       332133      ',
             '          23       ','          23       ','          23       ',
             '          23       ','          23       ','          23       ')
    def stitch(name,chart):
        def leaf(x,y):
            code=chart[y][x]
            if code!=' ':
                flower=(name=='gardens' and (4<=y<=8 and x<=9 or 15<=y<=19 and x>=11)
                        or name=='bud' and y<=5)
                return ('pollen' if flower else 'mend'),int(code)
            if x in (0,18):return M,3 if y%3 else 2
            return 'leaf',2+int(x in (3,4,13))-int(x in (1,10,16))
        assert all(len(row)==19 for row in chart)
        p.rig.texture(name,19,len(chart),leaf)
    stitch('bud',top)
    stitch('gardens',strands)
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
        # The shoulder leathers lie over the linen, then turn under
        # the apron ties. Three holes are punched above each buckle.
        x=s*2.549
        strip(p.trim,'leather',(x,24.09,3.748),(x,24.183,-1.427),.727,.699)
        strip(p.trim,'leather',(x,24.248,-1.489),(2.269*s,22.173,-2.008),.647,.631)
        strip(p.trim,'leather',(2.269*s,22.184,-2.008),(s*2.187,17.882,-1.719),.453,.53)
        for j in range(3):
            bevel(p.trim,'grout',(2.269+.062*j)*s,22.29+.317*j,-2.332+.079*j,.194,.15,.139)
        bevel(p.trim,M,x*.89,21.729,-2.235,.823,.746,.339)
        bevel(p.trim,'leather',x*.89,21.761,-2.433,.398,.328,.234)
        strip(a,'leather',(x,24.083,3.571),(x*1.54,21.33,4.116),.732,.665)


def apron(p):
    # Fit the lining from hip through the natural waist and ribcage.
    # The narrow neck rises inside a folded red kerchief.
    a=p.body
    bands(a,'sedge',R(13.989,6.883,4.381,1.043,0,.049),
          R(15.273,6.607,4.283,.939,0,.056),
          R(16.263,5.846,3.996,.832,0,.041),
          R(17.634,5.152,3.456,.841,0,.039),
          R(19.256,5.69,3.793,.864,0,-.061),
          R(21.291,6.378,4.187,1.035,0,-.112),
          R(22.547,6.582,3.871,.943,0,-.023),
          R(23.539,6.957,3.576,.919,0,.041),
          R(24.316,4.631,3.114,.701,0,.098))
    cut(a,'skin',R(23.717,2.182,2.296,.568),R(26.737,1.894,2.153,.474))
    a=p.trim
    bands(a,C,R(23.639,4.491,3.296,.687,0,-.156),
          R(24.439,3.936,3.379,.838,0,-.102,-.078),
          R(24.793,3.34,3.081,.8,0,-.046,-.136))
    for s,_ in SIDES:
        mid=(.297*s,22.311,-1.928)
        strip(a,LINEN,(1.843*s,24.268,-1.057),mid,1.213,.662)
        strip(a,LINEN,mid,(-1.519*s,20.433,-2.159),1.28,.689)
        strip(a,C,(1.711*s,24.483,-1.352),(.226*s,22.661,-2.126),.583,.433)
        strip(a,C,(.226*s,22.712,-2.123),(-.557*s,21.713,-2.332),.574,.451)
        strip(a,'mend',(2.238*s,24.041,-1.296),(.849*s,22.224,-2.19),.186,.19)
    # Let the embroidered bib hang in front of both layers. A leather
    # knot holds the tied ends off to the wearer's left.
    cut(a,'leaf',R(17.682,4.187,.381,.107,0,-1.986),
        R(21.811,3.694,.451,.117,0,-2.514,.049),north='bud')
    strip(a,'mend',(-1.892,21.741,-2.746),(1.897,21.923,-2.746),.181,.213)
    for s,_ in SIDES:
        strip(a,'leaf',(1.526*s,21.317,-2.465),(2.177*s,22.674,-1.792),.532,.419)
        bevel(a,M,1.607*s,21.686,-2.796,.312,.312,.297)
    bands(a,LINEN,R(17.064,5.933,4.303,.788,0,-.101,-.046),
          R(17.742,5.713,4.279,.869,0,-.093,-.117),
          R(18.017,5.829,4.211,.821,0,-.084,-.058))
    bevel(a,'leaf',0,17.673,-.091,5.972,.452,4.451,rz=-5)
    bevel(a,'mend',0,17.661,-.106,6.007,.123,4.469,rz=-5)
    for s,_ in SIDES:
        strip(a,'leaf',(-2.269,17.84,-1.992),(-2.293+1.099*s,18.409,-2.534),
              .384,.514,end=(.787,.57))
        strip(a,'mend',(-2.336,17.742,-2.179),(-2.591+1.074*s,18.033,-2.824),
              .216,.159,end=(.218,.114))
    bevel(a,'leaf',-2.351,17.739,-2.514,.862,.827,.731,rz=-14)
    bevel(a,M,-2.451,17.698,-2.913,.364,.432,.213,rz=-17)
    bevel(a,'leather',2.638,16.314,-1.854,1.92,2.083,1.497,rz=-13)
    bevel(a,'oak',2.661,16.897,-2.556,2.068,.86,.479,rz=-13)
    lozenge(a,2.647,16.595,-2.931,.606,'sedge')
    # The short lining stays with the hips. Below it the skirting is
    # parted, so the raised knee carries its own side instead of
    # pushing straight through a hollow cone when the gardener stoops.
    bands(p.body,'sedge',
          R(13.697,7.419,4.756,.954,0,.043),
          R(15.181,6.829,4.49,.986,0,.097),
          R(17.307,5.693,4.206,.788,0,.067))
    a=p.skirt
    cut(a,'leaf',R(7.97,5.408,.467,.114,.218,-3.481,.072),
        R(17.369,4.313,.397,.088,0,-2.441),north='gardens')
    for s,_ in SIDES:
        x=s*2.119
        cut(a,'sedge',R(8.151+.477*s,1.54,.747,.185,x*1.418,-3.087,.143*s),
            R(17.297,.696,.653,.154,x,-2.126))
        strip(a,'mend',(x*.997,17.231,-2.636),
              (.218+s*2.674,7.943+s*.193,-3.694),.137,.148)
        strip(a,'leaf',(-2.413,17.832,-2.223),
              (-2.107-s*.689,13.17-.682*s,-3.22),.419,.299,end=(.758,.367))
    strip(a,'mend',(-2.541,7.898,-3.729),(2.937,8.307,-3.729),.253,.288)
    strip(a,'sedge',(-2.479,8.422,-3.683),(2.88,8.809,-3.683),.173,.138)


def trousers(p,s):
    a=p.legs[s]
    x=HIP*s
    bands(a,'leather',R(6.359,2.672,2.962,.612,x),
          R(7.861,3.052,3.07,.687,x+.083*s),
          R(11.783,3.156,3.308,.777,x+.027*s),R(14.852,2.994,3.497,.737,x))
    bands(a,'sedge',R(8.717,4.437,4.846,.938,x+.414*s,.049,.168*s),
          R(11.377,4.016,4.643,.958,x+.192*s,.089),
          R(15.207,3.62,4.542,.972,x,.108))
    for j in range(3):
        z=(j-1)*1.532
        flared=(.596 if j==1 else .151)*s
        cut(a,'leaf' if j==1 else 'sedge',
            R(8.941+j*.219,1.244,1.713,.381,x+1.609*s+flared,z,.147*s),
            R(15.06,.797,1.249,.193,x+1.244*s+flared*.528,z*.81))
    bevel(a,'mend',x+s*.438,9.367,.078,4.548,.223,4.936,rz=9*s)
    strip(a,'leaf',(x+s*.79,14.961,2.041),(x+s*1.064,8.851,2.249),.746,.381)


def roll_up(p,s):
    a=p.arms[s]
    x=s*SHOULDER
    bands(a,'skin',R(17.75,1.477,1.57,.372,x),
          R(18.654,1.882,2.091,.441,x),R(20.884,1.973,2.17,.506,x))
    bands(a,LINEN,R(19.287,2.566,2.737,.61,x),
          R(20.627,2.981,3.18,.768,x+.084*s),
          R(21.76,2.744,2.87,.646,x+.041*s),
          R(22.689,2.736,2.959,.676,x-.046*s),
          R(23.544,2.142,2.36,.561,x-.299*s),
          R(23.991,1.41,1.658,.354,x-.617*s))
    for j in range(2):
        bevel(a,LINEN,x+.032*s,19.588+.582*j,.037,3.116+.127*j,
              .703,3.331+.132*j,rz=-s*(7-j*3))
    bevel(a,'leaf',x,19.38,0,2.964,.641,3.211,rz=-s*6)
    bevel(a,'mend',x,19.211,0,3.01,.184,3.283,rz=-s*6)
    strip(a,'leaf',(x+s*1.377,19.421,0),(x+s*1.331,21.532,.178),
          .487,.781,end=(.371,.538))
    bevel(a,M,x+s*1.51,21.064,.183,.241,.323,.384)
    a=p.fore[s]
    bands(a,'skin',R(13.658,1.538,1.672,.353,x,-.198),
          R(14.581,1.41,1.516,.388,x,-.178),
          R(16.986,1.91,2.083,.438,x,-.036),
          R(18.771,1.976,2.086,.486,x,.039))
    bevel(a,'leather',x,14.989,-.156,1.857,.864,2.031,rz=s*6)
    bevel(a,'sedge',x,14.869,-.156,1.933,.361,2.102,rz=s*6)
    bevel(a,M,x+s*.371,14.856,-1.223,.35,.376,.146,rz=s*6)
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
    for s,_ in SIDES:
        plait(p,s,True)
        trousers(p,s)
        boots(p,s,.93,tall=False)
        roll_up(p,s)
    bloom(p.head,3.17,31.543,-3.327,1.183)
    bloom(p.head,3.77,30.651,-3.259,.768)
    strip(p.head,'stem',(3.047,31.148,-3.079),(3.799,31.632,-1.347),.464,.487)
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
