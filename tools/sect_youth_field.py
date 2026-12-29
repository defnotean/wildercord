"""The outer courts. Each pupil keeps the wrists, stance and day tools
of the school rig. Thread, dye and metal follow their house palette.
"""
from math import cos, sin, pi
from carving import ring as R, cut, bands, bevel, strip
from rig_art import SIDES
from sect_anatomy import SHOULDER, HIP, swatch
from sect_art import C, F, M
from sect_youth_courtyard import charts, crown, lock, gloss


LINEN='rice'
HIDE='glove'
KNOT='oath'
ASH='sable'


def ribbon(p,i):
    charts(p,i,sewn=True)
    gold=p.rig.paint['copper_flight'][2]
    # Thread changes around the curve of a tightly woven tabard.
    def twist(x,y):
        dye,k=gold(x,y)
        if dye!=C:return dye,k
        if i in (1,4):dye=F
        return dye,1 if x==0 or x==39 else 3 if x in (3,7,8,28) else 2
    p.rig.texture('field_bird',40,49,twist)
    def silk(x,y):
        if y in (0,13):return LINEN,1
        if x in (0,4,12):return 'laces',3
        return LINEN,4 if x in (6,7,11) else 3
    p.rig.texture('serge',14,14,silk)
    for a in (LINEN,C,F):
        def border(x,y,dye=a):
            if y in (0,12):return 'laces' if dye==LINEN else KNOT,2
            if y in (1,10):return M,3
            u=x%16
            if (3<=u<=11 and y==4) or (u in (3,4) and 4<=y<=8) or (0<=u<=4 and y==8):return M,3
            if 9<=u<=13 and y==8 or u in (11,12) and 4<y<8:return M,3
            return dye,3 if dye==LINEN else 2
        p.rig.texture('meander_'+a,32,13,border)


def scholar_knots(p):
    crown(p,5)
    a=p.head
    hair=p.hair
    for s,_ in SIDES:
        x=s*4.491
        bands(a,'deep_locks',R(30.945,2.743,2.991,.661,x,1.116),
              R(32.421,4.397,4.328,.99,x,1.28),
              R(33.736,4.152,3.846,.928,x,1.436),
              R(34.771,2.887,2.878,.686,x,1.629),
              R(35.018,1.864,1.982,.479,x,1.743),north='tuft_1')
        # Spiral crossing at the front. The loose side travels up
        # and around the hairpin before tucking behind the ear.
        for j in range(4):
            v=j*.756
            lock(hair,(3,1,2,1)[j],
                 (s*(2.931+v),35.093-abs(1.52-j)*.208,1.317,1.28,1.962),
                 (s*(3.38+v),34.418-abs(1.52-j)*.386,-.079,1.287,1.378),
                 (s*(3.78+v),33.143-abs(1.52-j)*.396,-.828+.221*j,1.156,1.392),
                 (s*(3.712+v),32.297-abs(1.52-j)*.466,-.652+.19*j,1.003,1.117),
                 (s*(3.139+v),31.046-abs(1.52-j)*.398,.221+.128*j,.738,.916))
            lock(hair,(1,2,3,1)[j],
                 (s*(3.364+v),34.971-abs(1.316-j)*.267,1.943,1.493,1.865),
                 (s*(3.651+v),33.739-abs(1.316-j)*.292,3.094-.221*j,1.389,1.718),
                 (s*(3.197+v),32.292-abs(1.316-j)*.39,3.677-.231*j,1.196,1.814),
                 (s*(2.71+v),31.148-abs(1.316-j)*.351,2.554,.819,1.416))
        # Long cheek pieces narrow to little split ends.
        lock(a,3,(2.813*s,31.827,-2.937,1.597,1.721),
             (3.037*s,30.116,-3.142,1.217,1.229),
             (3.283*s,28.341,-3.209,.977,1.139),
             (3.127*s,26.316,-3.392,.749,.853),
             (2.995*s,25.137,-3.696,.549,.556))
        lock(hair,1,(3.383*s,32.059,-1.627,1.361,1.966),
             (3.737*s,30.17,-2.439,1.229,1.69),
             (3.901*s,28.813,-1.999,.836,1.318),
             (4.143*s,28.307,-1.558,.458,.817))
        lock(hair,2,(2.717*s,32.736,-2.621,1.117,1.489),
             (2.843*s,31.519,-3.239,1.187,1.282),
             (3.031*s,29.632,-3.521,.878,.864),
             (3.126*s,28.794,-3.376,.617,.664))
        # Wound red cord. A pair of crossed pins and a free tassel
        # are attached separately in the portrait generator.
        for depth in (1,-1):
            gloss(a,C,[(2.547*s,33.487,.269),
                  (3.198*s,32.929,.696+depth*1.477),
                  (3.905*s,32.084,.951+depth*2.082),
                  (4.824*s,31.194,.822+depth*1.983),
                  (5.137*s,30.489,.705+depth*.463)],
                  (.681,.832,.787,.806,.563))
        bevel(a,M,4.968*s,31.143,-1.297,.479,.42,.318,rz=s*24)
    for j,(x,tip) in enumerate(((-2.347,29.617),(-1.577,30.036),(-.764,30.137),
             (.059,29.851),(.817,30.091),(1.633,29.757),(2.284,29.447))):
        turn=.366 if x<0 else -.191
        z=-3.537+abs(x)*.063
        lock(hair,(1,3,1,2,1,3,1)[j],
             (x*.771+.177,33.39-.117*abs(x),-1.317,1.242,1.953),
             (x*.941+turn,32.368,-2.921,1.212,1.628),
             (x+turn*.397,31.139,z,1.141,1.139),
             (x,tip+.298,z-.094,.966,.843),
             (x-turn*.831,tip,z-.058,.717,.739))


def paper_cuffs(p,s):
    """Both wrists turn inward at rest. The back of the pulled-up
    sleeve gathers under the elbow, away from the rolled manuscript."""
    a=p.fore[s]
    x=SHOULDER*s
    bands(a,LINEN,R(16.443,2.587,2.781,.548,x,-.06),
          R(17.204,3.216,3.269,.643,x+.12*s,.119),
          R(18.166,3.016,3.262,.69,x+.142*s,.07),
          R(19.047,2.377,2.64,.547,x-.114*s,.049),north='linen')
    for j in range(3):
        k=j-1
        z=-.318+k*.953
        u=16.251-.112*k
        v=19.268-.164*k
        bands(a,LINEN,R(u,2.879,1.231,.294,x+s*2.336,z+.051,.083*s),
              R(u+.577,3.127,1.486,.299,x+s*2.486,z,-.098*s),
              R(v-.776,3.176,1.597,.336,x+s*1.971,z-.059,-.112*s),
              R(v,2.137,1.399,.31,x+s*.783,z,.13*s),north='serge',south='serge')
    # Lining visible from the open end and the second turn of cloth.
    bevel(a,'laces',x+s*.87,16.516,-.127,4.822,.639,3.423,.213,rz=6*s)
    bevel(a,LINEN,x+s*1.001,16.754,-.127,5.411,.575,3.604,.23,rz=4*s,north='serge')
    strip(a,LINEN,(x+.171*s,18.923,-1.193),(x+s*3.222,17.718,-1.842),.476,.556)
    a=p.arms[s]
    bevel(a,'laces',x,21.61,-.011,2.743,.141,3.126,.132,rz=s*6)
    bevel(a,KNOT,x,21.213,-.031,2.837,.137,3.174,.116,rz=s*6)
    bevel(a,M,x+s*.842,21.464,-1.409,.291,.297,.21,rz=s*36)
    # Four short curled fingers show on either side. Their shape
    # follows the rolled paper in each differently rotated hand.
    a=p.rig.joints['hand_'+('left' if s<0 else 'right')]
    for j in range(4):
        if s>0:
            u,v,w=j*.379,j*.141,j*.016
            nodes=[(3.038+u,14.481+v,.173+w),(3.163+u,14.196+v,-.672+w),
                   (3.436+u,13.712+v,-.958+w)]
        else:
            u,v,w=j*.253,j*.287,j*.187
            nodes=[(-4.057-u,14.336-v,-.443+w),(-3.717-u,13.816-v,-1.141+w),
                   (-3.184-u,13.343-v,-1.117+w)]
        gloss(a,'skin',nodes,(.42,.391,.331),(.514,.426,.354))


def paper_hem(p):
    from sect_youth_cloth import sail
    a=p.skirt
    for side in (-1,1):
        for j in range(5):
            x=side*(.513+j*1.032)
            y=7.339+.034*j*j
            z=-3.607+.053*j*j
            sail(a,LINEN,y,15.916,1.337,.834,x,z,top=x*.533,z1=-2.311,thick=.39,fall=.035*side*j,face='serge')
            sail(a,LINEN,y+.121,15.679,1.326,.948,x,-z-.159,top=x*.516,z1=2.198,thick=.318,fall=.031*side*j)
    for s,_ in SIDES:
        sail(a,ASH,9.299,17.476,2.749,1.696,s*4.183,2.874,top=s*1.726,z1=2.084,
             fall=.067*s,thick=.625)
        strip(p.trim,'solewrap',(s*2.177,24.432,1.659),(s*.271,18.136,2.187),.297,.346)
    # Smaller embroidery on the overlap, nearly hidden by the roll.
    sail(p.trim,F,21.093,23.863,1.812,1.494,-2.219,-2.226,top=-2.427,z1=-1.876,
         thick=.247,fall=.113,face='field_bird')
    strip(p.trim,'laces',(1.088,19.852,-2.462),(-1.622,24.638,-2.241),.184,.221)
    strip(p.trim,KNOT,(.871,19.291,-2.493),(-1.948,24.556,-2.327),.197,.191)
    for s,_ in SIDES:
        bevel(p.arms[s],F,SHOULDER*s,21.498,-.069,2.946,.866,3.193,.197,rz=-s*7)
        bevel(p.arms[s],KNOT,SHOULDER*s,21.102,-.074,2.978,.184,3.204,.205,rz=-s*7)
    # The woven bird sits proud of the central pleats.
    sail(a,F,8.762,17.739,5.143,4.017,-.679,-3.886,top=-.094,z1=-2.921,thick=.398)
    sail(a,F,9.225,15.074,4.713,4.088,-.629,-4.026,top=-.203,z1=-3.416,
         thick=.267,face='field_bird')
    sail(a,F,8.994,9.932,4.926,4.818,-.679,-4.092,top=-.58,z1=-4.001,thick=.263,face='meander_'+F)
    for s,_ in SIDES:
        strip(a,M,(-.679+s*2.379,9.102,-4.138),(-.171+s*1.842,17.361,-3.208),.11,.119)
        bevel(a,F,s*2.391,16.767,-2.426,1.54,1.421,1.006,rz=s*7)


def copper(p):
    crown(p,8)
    a=p.hair
    # Wind catches the tips of the short locks. The sweep leaves the
    # freckles visible and stops before the copper braid crosses it.
    for j,(x,low,tip) in enumerate(((-2.967,29.243,-.451),(-2.043,29.953,-.371),
             (-1.058,30.307,-.32),(-.082,30.118,.271),
             (.929,29.868,.727),(1.872,29.163,.644),(2.678,28.812,.536))):
        t=j%3+1
        root=x*.766-.31
        z=-3.682+abs(x)*.089
        lock(a,t,(root-.387,33.493-abs(x)*.067,-.613,1.423,2.544),
             (root,32.887-abs(x)*.118,-2.621,1.649,1.897),
             (x-.458,31.617-abs(x)*.123,z+.079,1.471,1.319),
             (x,low+.748,z-.286,1.321,1.187),
             (x+tip*.631,low,z-.179,.753,.843),
             (x+tip,low-.259,z,.508,.476))
    for s,_ in SIDES:
        for j in range(4):
            y=32.7-j*1.087
            z=-1.148+.419*j
            x=3.038+sin((.29+j*.126)*pi)
            lock(a,(2,1,3,1)[j],(s*2.636,y+.526,z,1.399,3.241),
                 (s*x,y-.347,z,1.606,3.636),
                 (s*(x+.339),y-1.109,z-.294,1.379,2.418),
                 (s*(x+.736),y-1.4,z-.529,.819,1.82))
            gloss(a,'outer_locks',[(s*x,y-.613,z-.77),(s*(x+1.091),y-.943,z-.572),
                  (s*(x+1.538),y-.663,z-.379)],(1.169,.896,.489),(1.433,1.017,.718))
        lock(a,3,(s*3.317,30.086,-1.814,1.637,1.969),
             (s*3.74,28.693,-2.172,1.36,1.513),(s*3.406,27.383,-1.948,.871,1.236))
        lock(a,1,(s*2.406,28.861,.433,2.381,3.14),(s*3.223,27.814,.211,2.269,3.179),
             (s*3.401,26.624,.183,1.838,2.301),(s*3.669,26.378,.503,1.039,1.197))
    for j in range(4):
        x=-.313+j*1.319
        gloss(a,'outer_locks' if j%2 else 'braid_shine',
              [(x-1.641,32.686,-1.769),(x-.621,33.884-.147*j,-1.654),
               (x+.561,34.018-.124*j,-1.476),(x+.928,34.362-.14*j,-1.31)],
              (1.77,1.188,.777,.364),(1.681,1.352,1.078,.826))
    # Seat one lock behind each ear. A repeated lock at the same
    # coordinates hides the hair on the far side and fights for depth.
    for s,_ in SIDES:
        lock(a,3,(s*2.304,33.046,1.334,1.936,2.377),
             (s*3.274,31.771,1.918,1.847,2.479),
             (s*3.493,30.162,2.347,1.629,1.831),
             (s*3.261,28.768,2.148,1.337,1.432))
    b=p.head.joint('braid_east',3.3,27.782,-.318)
    def knot(q):
        u=q/7
        return 3.014+5.872*u-.376*sin(pi*2*u),27.787-7.963*u,-.349-2.068*sin(min(u*2.736,1)*pi/2)
    for i in range(7):
        x,y,z=knot(i)
        u,v,w=knot(i+1)
        r=1.018-.053*i
        k=(-1)**i
        mx=(x+u)*.5
        mz=(z+w)*.5
        lock(b,0,(x,y+.301,z,1.881*r,1.982*r),(mx,y-.516,mz,2.243*r,2.221*r),
             (u,v-.321,w,1.733*r,1.846*r))
        for s,_ in SIDES:
            # Flattened copper strands cross on the outside, returning
            # over the nape on the reverse. Preserve a continuous core.
            d=s*k*r
            l=s*r
            lock(b,1 if (s*k>0) else 2,
                 (x-.498*d,y+.589,z+.334*l,1.321*r,1.737*r),
                 (mx-.736*d,y-.196,mz+.863*l,1.734*r,1.649*r),
                 (mx-.286*d,y-.867,mz+1.072*l,1.537*r,1.528*r),
                 (u+.466*d,v-.111,w+.689*l,1.231*r,1.294*r),
                 (u+.629*d,v-.463,w+.428*l,.764*r,.936*r))
    bevel(b,KNOT,8.921,19.688,-2.441,1.97,.81,2.143,.443,rz=22)
    bevel(b,C,8.951,19.601,-2.51,2.041,.368,2.266,.396,rz=23)
    for s,_ in SIDES:
        gloss(b,C,[(8.82,19.744,-2.882),(8.771+s*1.368,20.001,-3.123),
                 (8.76+s*1.418,20.336,-3.092)],(.289,.562,.289))
    for j in range(3):
        x=8.716+j*.699
        z=-2.411+.401*(j%2)
        lock(b,j+1,(8.943,19.403,-2.411,1.148,1.311),
             (x,18.719,z,1.116,1.269),(x+.34,17.473,z-.216,1.147,1.344),
             (x+.197,16.303+.311*(2-j),z-.451,.658,.934))
    p.motion.append(('braid_east',(2.73,-2.61,3.134),.14))


def smock(p,s):
    x=SHOULDER*s
    a=p.arms[s]
    bands(a,LINEN,R(18.062,3.438,3.611,.779,x+.256*s,.076,.063*s),
          R(19.686,3.352,3.449,.654,x,.053),
          R(21.251,2.684,3.241,.613,x-.019*s,-.14),
          R(23.246,2.538,2.952,.536,x-.262*s,-.27),
          R(24.361,1.743,2.329,.52,x-.921*s,-.062,-s*.137),north='serge')
    bevel(a,'laces',x+.119*s,18.186,-.082,3.819,.584,3.871,.281,rz=s*7)
    bevel(a,LINEN,x+.089*s,18.974,-.118,3.873,1.233,3.97,.493,rz=s*5,north='serge')
    strip(a,LINEN,(x+.996*s,18.427,-1.409),(x+1.488*s,20.042,-1.163),.714,.717)
    strip(a,LINEN,(x+1.537*s,20.173,-.718),(x+.44*s,21.037,-1.267),.617,.582)
    strip(a,'laces',(x+.318*s,21.149,-1.63),(x+1.067*s,20.413,-1.274),.193,.219)
    bevel(a,LINEN,x+.337*s,19.749,.018,3.306,.274,3.583,.317,rz=-s*7)
    strip(p.trim,HIDE,(s*1.492,22.593,-2.621),(s*1.762,24.719,-1.127),.395,.291)
    strip(p.trim,HIDE,(s*1.729,24.737,-1.166),(s*1.759,24.717,1.427),.413,.254)
    gloss(p.trim,HIDE,[(s*1.784,24.627,1.436),(s*1.256,23.922,2.201),
          (-s*.314,19.874,2.36),(-s*.936,18.15,2.307)],(.473,.392,.388,.391),(.32,.416,.319,.297))
    from sect_youth_cloth import sail
    for j in range(3):
        sail(p.skirt,LINEN,5.609+.062*j,17.512,2.641,1.399,s*(.736+j*1.706),3.863-.14*j,
             top=s*(.447+j*.926),z1=2.437,thick=.517,fall=s*.068)
        x=2.411+.936*j
        y=6.276+.163*j
        sail(p.skirt,C,y,16.883,1.648,1.019,s*(x-.593),-3.636+.079*j,
             top=s*x*.521,z1=-2.713,fall=-s*.049*j,thick=.227)
    sail(p.skirt,LINEN,5.813,17.319,1.82,1.153,s*5.124,-3.112,
         top=s*2.716,z1=-2.251,fall=s*.224,face='serge')
    sail(p.skirt,'laces',5.939,17.177,1.264,.683,s*6.172,-2.274,
         top=s*2.839,z1=-2.037,fall=s*.146)
    for j in range(2):
        sail(p.skirt,LINEN,5.613-.143*j,15.692,1.421,.712,s*(2.096+.973*j),-3.492,
             top=s*(1.463+.638*j),z1=-2.338,thick=.261)


def mane(p):
    crown(p,5)
    a=p.head
    # Short twists cross the hairline. Only the two long ones hang free.
    for s,_ in SIDES:
        for j in range(5):
            x=s*(.43+.827*j)
            y=31.163+.223*s-.212*j*j*.548
            z=-3.459+.05*j*j
            lock(p.hair,(3,2,1,3,1)[j],
                 (x*.697+.429,y+1.596,z+.854,1.374,1.736),
                 (x-.136*s,y+.642,z+.012,1.285,1.394),
                 (x+.321*s,y-.127,z-.157,1.369,1.461),
                 (x+.488*s,y-.543,z+.109,.913,.913))
        cord=a.joint('temple_'+str(s),s*3.659,29.887,-3.158)
        for j in range(5):
            x=s*(3.397+.222*j+.148*(-1)**j)
            y=29.972-.796*j
            z=-3.123-.237*j
            w=1.094-j*.117
            lock(cord,1 if j%2 else 3,
                 (x-.197*s,y+.159,z,w,w*1.173),
                 (x+.229*s,y-.259,z-.213,w*1.035,w*1.119),
                 (x+.132*s,y-.858,z-.348,.884*w,.817*w))
        p.motion.append((cord.name,(2.75,s*3.71,s*4.15),.088*s))
    top=a.joint('high_turn',2.441,32.311,2.584)
    # A high bunch of individual curled locks. Each layer bends
    # back towards the nape. The thread stays clear at both ends.
    lock(top,0,(5.436,35.241,2.841,2.713,2.594),
         (5.193,34.379,2.429,4.827,4.226),
         (5.607,32.499,2.716,6.349,5.116),
         (6.66,30.692,2.966,5.345,5.139),
         (6.971,28.669,3.321,3.567,3.623),
         (7.076,27.883,3.617,1.822,2.813))
    for j in range(9):
        # Bend round the crown on an elliptic path. The turn-up and
        # final length differ behind and in front of the ribbon.
        ang=.71*j
        x=5.318+2.196*cos(ang)
        z=2.579+2.124*sin(ang)
        y=35.378-.254*(j%3)
        tone=(1,3,1,2,3,1,2,3,1)[j]
        lock(top,tone,(4.894+1.173*cos(ang),y,2.719+1.171*sin(ang),1.179,1.154),
             (x-.636,y-.546,z-.113,1.686,1.68),
             (x+.269,y-1.329,z+.478,1.871,1.786),
             (x-.101,y-2.369,z-.136,1.829,1.624),
             (x+.836,y-3.514,z+.232,1.802,1.731))
        if j in (4,5):continue
        lock(top,1 if j%2 else 3,(x+.789,y-3.332,z+.208,1.918,1.716),
             (x+1.611,y-4.146,z+.539,1.987,1.663),
             (x+1.099,y-4.983,z+.119,1.748,1.639),
             (x+1.831,y-5.802,z+.424,1.562,1.634),
             (x+1.228,y-6.629,z+.837,1.313,1.281),
             (x+1.061,y-7.308+.202*(j%3),z+.798,.729,.893))
    # Fine corkscrews escape the mass on its far side and below.
    for j in range(4):
        z=2.012+j*.929
        x=7.01+.283*j
        y=33.783-.443*j
        lock(top,1 if j%2 else 2,(x-1.573,y,z,1.343,1.526),
             (x-.392,y-.541,z-.329,1.172,1.441),
             (x-.127,y-1.333,z+.239,1.02,1.349),
             (x+.615,y-1.913,z-.176,.951,1.063),
             (x+.294,y-2.613,z-.125,.764,1.139),
             (x+1.032,y-3.376,z+.291,.692,.901),
             (x+.739,y-4.168,z+.418,.551,.672))
    for j in range(3):
        x=7.841-j*1.263
        z=1.959+.446*j
        y=29.869+.361*j
        lock(top,3 if j%2 else 1,(x-.337,y,z,1.629,1.549),
             (x+.278,y-.668,z-.586,1.391,1.43),
             (x-.33,y-1.686,z-.343,1.187,1.181),
             (x+.253,y-2.344,z-.571,.896,1.012),
             (x-.176,y-3.113,z-.377,.538,.574))
    for s,_ in SIDES:
        for x,dye in ((.239,KNOT),(-.056,C)):
            gloss(top,dye,[(2.679+x,34.391,1.839),
                  (3.012+x,33.921,1.883+s*1.543),
                  (3.914+x,32.714,2.124+s*2.343),
                  (4.486+x,31.466,2.462+s*1.886),
                  (4.872+x,30.872,2.638)],(.809,.842,.871,.881,.719))
    p.motion.append(('high_turn',(4.152,3.797,4.431),.16))


def sprint(p):
    from sect_youth_cloth import sail
    a=p.trim
    # Crossed linen is tucked under the outer layer of red silk.
    strip(a,LINEN,(.218,19.642,-2.266),(-1.514,24.7,-1.993),1.311,.594)
    strip(a,C,(2.78,19.391,-1.474),(3.022,23.217,-1.806),1.151,.973)
    for s,_ in SIDES:
        x=s*2.558
        strip(a,KNOT,(x,19.137,-1.598),(x+s*.257,23.183,-1.807),.297,.587)
        strip(a,C,(x+s*.479,23.279,-1.679),(s*1.97,24.748,-1.368),1.117,.957)
        strip(a,C,(x,19.237,1.578),(s*.931,24.379,1.618),1.201,.777)
        strip(a,M,(x,18.047,1.583),(s*.237,18.457,2.076),.304,.313)
        bevel(a,KNOT,s*.928,17.556,2.19,2.396,1.41,.676,.159,rz=s*14)
        # Pleats part at the back as well as the front.
        sail(p.skirt,C,5.083,17.374,2.372,1.337,s*3.156,2.567,top=s*1.714,z1=1.999,
             fall=s*.143,thick=.391)
        sail(p.skirt,LINEN,6.023,17.477,1.373,1.044,s*2.277,2.773,top=s*1.376,z1=2.164,
             fall=s*.268)
        sail(p.skirt,C,5.731,17.496,1.713,.937,s*5.251,-2.433,
             top=s*2.332,z1=-2.277,thick=.216,fall=.343*s)
    a=p.skirt
    sail(a,C,9.713,14.452,3.763,3.519,-.617,-3.646,top=-.665,z1=-3.274,
         thick=.217,face='field_bird')
    sail(a,LINEN,7.219,8.491,3.878,3.668,.131,-3.128,top=.143,z1=-3.046,
         thick=.204,face='meander_'+LINEN)
    for s,_ in SIDES:
        strip(a,LINEN,(s*2.354,7.873,-2.684),(s*1.478,16.549,-2.297),.38,.576)


def vow(p):
    from sect_youth_cloth import sail
    a=p.body
    # The clavicle rises under the prayer beads, tapering into the
    # elevated neck. The cloth crosses behind the right shoulder.
    bands(a,'skin',R(24.536,7.826,4.591,1.047),
          R(25.614,6.426,4.071,.857,.131,-.137),
          R(26.667,4.513,3.244,.764,.091,-.134),
          R(27.264,2.751,2.801,.581,.023,-.09),north='cheek')
    # The clavicle and the short plane under the rib curve are visible
    # either side of the beads. Shape the torso in profile as well.
    swatch(p,'rib_shadow','skin',['2222222222','2222222222','1111222222'])
    strip(a,'skin',(3.119,25.214,-1.596),(.119,24.773,-2.357),.363,.358)
    cut(a,'skin',R(21.998,2.12,.718,.113,1.737,-2.212,-.061),
        R(22.278,2.683,1.021,.166,1.73,-2.091,-.051),north='rib_shadow')
    cut(a,'skin',R(22.484,1.29,.784,.137,3.041,-1.546,-.211),
        R(24.129,1.239,.911,.171,3.327,-1.341,.093),north='cheek')
    cut(a,'skin',R(20.987,1.442,.916,.199,2.211,-1.469),
        R(23.377,1.998,1.082,.233,2.448,-1.512,-.106),north='cheek')
    strip(a,LINEN,(-2.372,24.897,-2.304),(-1.957,26.351,-.741),2.223,1.264)
    strip(a,LINEN,(-1.937,26.459,-.627),(-2.057,25.979,1.497),2.128,1.117)
    gloss(a,LINEN,[(3.327,19.797,-1.743),(1.521,20.447,-2.641),(-.782,22.491,-2.782),
          (-1.734,25.633,-2.075)],(.844,.873,.591,.752),(.817,.686,.592,.673))
    gloss(a,'laces',[(3.226,19.48,-1.932),(1.333,20.213,-2.926),(-.415,21.747,-2.952)],
          (.273,.182,.221),(.322,.236,.177))
    bands(a,LINEN,R(19.423,6.303,1.12,.26,-.325,1.683),
          R(21.779,5.103,1.476,.317,-1.244,1.838),
          R(25.61,2.832,1.303,.318,-2.594,1.538),south='serge')
    for depth in range(2):
        strip(a,'laces' if depth else LINEN,(1.223+depth*.741,19.724,2.342),
              (-2.712+depth*.586,24.938,2.054),.514 if depth else .818,.517)
    a=p.arms[-1]
    x=-SHOULDER
    bands(a,LINEN,R(16.218,4.37,4.619,.936,x-.097,-.011,-.175),
          R(18.821,3.894,4.047,.854,x,.031,-.041),
          R(21.443,3.471,3.719,.727,x+.217,-.097),
          R(23.811,3.114,3.719,.792,x+.349,-.09),
          R(25.606,2.626,3.273,.731,x+1.131,.013,.163),north='serge')
    bevel(a,'silkshade',x,16.45,-.063,4.447,.676,4.621,.39,rz=11)
    bevel(a,LINEN,x,16.888,-.084,4.621,.974,4.768,.31,rz=11,north='meander_'+LINEN)
    strip(a,LINEN,(x-.364,17.113,-2.024),(x-1.347,21.927,-1.071),.684,.79)
    strip(a,'laces',(x+1.294,17.415,-1.976),(x+.157,20.157,-1.821),.241,.28)
    strip(a,LINEN,(x-.784,22.534,-1.488),(x+1.816,21.443,-1.804),.487,.468)
    strip(a,LINEN,(x-.997,23.466,-1.264),(x+1.571,24.964,-1.713),.617,.596)
    for s,_ in SIDES:
        a=p.legs[s]
        x=HIP*s
        for j in (-2,-1,0,1,2):
            shift=.13*abs(j)
            gloss(a,F,[(x+j*.731,14.416,-1.822),
                  (x+j*1.017,9.924,-2.271+shift*.92),
                  (x+j*1.178,6.591,-2.563+shift),
                  (x+j*1.144,5.419,-2.456+shift)],
                  (.417,.758,.866,.507),(.415,.496,.477,.391))
            if j<2:
                gloss(a,'solewrap',[(x+(j+.5)*.843,11.679,-2.099+shift),
                      (x+(j+.5)*1.146,6.815,-2.452+shift*.721),
                      (x+(j+.5)*1.071,5.831,-2.42+shift*.561)],
                      (.051,.117,.092),(.189,.207,.168))
    a=p.skirt
    sail(a,LINEN,8.841,10.521,7.262,6.739,4.179,-3.453,top=3.724,z1=-3.319,
         fall=-.074,thick=.241,face='meander_'+LINEN)
    sail(a,LINEN,10.471,17.476,6.654,4.031,3.724,-3.319,top=2.019,z1=-2.661,
         thick=.223,face='serge')
    sail(a,'laces',8.874,17.672,1.961,1.514,6.678,-2.823,top=2.001,z1=-2.121,
         fall=.176,thick=.584)
    # A stepped return over the thigh, tucked behind the crossed ends.
    sail(a,LINEN,6.716,16.791,2.017,.981,7.977,-1.806,top=3.878,z1=-2.327,
         thick=1.157,fall=-.131)
    strip(a,'laces',(7.957,8.916,-3.33),(3.127,16.682,-2.666),.637,.544)
    sail(a,LINEN,5.923,7.854,1.493,2.214,7.437,-1.121,top=7.791,z1=-1.389,
         thick=1.428,fall=.531)
    for side,_ in SIDES:
        sail(a,LINEN,8.041+.721*side,17.712,4.181,3.383,side*3.279,2.641,
             top=side*1.641,z1=2.195,thick=.464,fall=side*.316)
        sail(a,LINEN,9.543,17.753,1.628,1.029,side*5.833,1.217,top=side*2.969,
             z1=1.817,thick=1.227,fall=.289*side)
    sail(a,C,10.471,17.863,1.071,.72,-2.377,-3.969,top=-1.092,z1=-3.37,fall=.107)
    strip(a,KNOT,(-1.492,8.09,-3.929),(-.981,17.961,-3.402),.327,.34)
