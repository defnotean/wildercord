"""The pupils' faces and hair. The broad planes carry the silhouette
and the facial anchors. Only the small finish goes in fine-detail bones.
"""
from carving import bands, bevel, cut, ring as R, strip
from sect_art import C, F, M
from sect_anatomy import CHIN, swatch

HAIR='locks'
PAIR=(-1,1)
# Temple span, width of jaw, eye baseline, half eye spacing, eye width,
# eye opening, brow angle and weight, lift of smile, fall of the chin.
FEATURES={
    1:(6.54,4.28,28.16,1.55,1.69,1.23,4,.26,.11,-.39),
    2:(6.66,4.47,28.49,1.54,1.56,1.11,-6,.35,.025,.06),
    3:(6.47,4.61,28.33,1.51,1.61,1.04,14,.39,.21,-.12),
}


def planes(p,i):
    w,jaw,y,away,span,opening,slope,weight,lift,bias=FEATURES[i]
    h=p.head
    f=p.face
    cut(p.body,'skin',R(23.44,2.23,2.58,.52,0,-.24),R(26.62,1.82,2.05,.43,0,-.01))
    low=R(CHIN+bias,jaw,4.17,.63,0,-.73)
    corner=R(26.41+bias,w*.896,5.36,.82,0,-.47)
    cheek=R(27.19,w,5.93,.73,0,-.33)
    brow=R(31.64,w+.44,6.35,.72,0,-.15)
    cut(h,'skin',low,corner,north='cheek')
    cut(h,'skin',corner,cheek,north='cheek')
    cut(h,'skin',cheek,brow,north='face_light')
    eyes=p.rig.joints['still_eyes']
    for s in PAIR:
        x=s*away
        bevel(h,'skin',s*w*.511,27.89+bias,-1.14,1.25,1.52,1.38,rz=-s*8)
        bevel(f,'skin',s*w*.541,27.91+bias,-1.788,.741,.937,.39,north='ear')
        f.box('skin',s*w*.537,27.72+bias,-2.021,.46,.47,.13,north='cheek')
        eyes.box('butter',x,y,-3.35,span,opening,.116,north='white_glint')
        eyes.box('iris',x-s*.061,y,-3.434,span*.622,opening+.052,.12,north='iris_light')
        eyes.box('inkwell',x-s*.074,y+.09,-3.514,span*.337,opening*.785,.069)
        eyes.box('butter',x+.19-s*.058,y+.171,-3.581,.246,.264,.084,north='white_glint')
        f.box('butter',x-s*.37,y-.34,-3.55,.164,.148,.066,north='white_glint')
        lash=y+opening*.47
        f.box('inkwell',x,lash,-3.552,span+.23,.24,.119,rz=s*slope*.28)
        f.box('inkwell',x+s*(span*.53+.031),lash+.082,-3.479,.391,.206,.191,rz=s*19)
        if i in (1,3,5,7,8,11):
            f.box('inkwell',x+s*(span*.53+.095),lash+.217,-3.447,.172,.191,.123,rz=22*s)
        f.box(HAIR,x,lash+.528,-3.492,span+.37,weight,.291,rz=s*slope,north='brow')
        f.box(HAIR,x+s*(span*.5+.11),lash+.549+slope*.014,-3.431,.49,.21,.25,rz=s*(slope-8))
        p.lids.box('skin',x,y+1.294,-2.608,span+.58,opening+.431,.226,north='cheek')
        p.lids.box('inkwell',x,y+.81,-2.651,span+.212,.16,.163)
        if i in (1,2,3,5,7,8,11):
            for k in range(2):
                f.box('skin',x+s*(.582+.281*k),y-.829,-3.352,.184,.261,.128,rz=14,north='ear')
        if i in (1,3,5,7,8,9,10,11):
            x=s*w*.539
            if i==3:
                f.path(M,[(x,27.36,-1.98),(x,26.59,-2.021),(x+.32*s,26.48,-1.94),
                          (x+.48*s,26.77,-1.52),(x+.23*s,27.2,-1.1)],.235)
            else:
                f.box(M,x,27.28+bias,-1.901,.303,.89,.303)
                bevel(f,M,x,26.86+bias,-1.917,.43,.53,.47)
    f.box('skin',.051,27.804+bias,-3.336,.367,.21,.244,rz=8,north='cheek')
    mouth=p.mouth
    line=27.08+bias*.8
    if i in (3,5,8):
        mouth.box('lip',0,line,-3.327,1.847,.237,.123,rz=-7)
        mouth.box('butter',-.061,line+.083,-3.421,1.57,.233,.086,rz=-7,north='white_glint')
        mouth.box('lip',-.938,line+.212,-3.365,.284,.174,.119,rz=-29)
    else:
        l=1.05 if i in (2,6,9) else .88
        mouth.box('lip',.031,line,-3.339,l,.127,.127,rz=-2)
        for s in PAIR:
            mouth.box('lip',s*(.05+l*.604),line+lift*.498,-3.337,.431,.121,.128,rz=26*s*(lift/.17))
    if i==2:
        # Freckles extend across the bridge in two broken, unequal bands.
        for x,y,d in [(-2.65,27.85,.189),(-2.36,27.4,.148),(-1.84,27.58,.216),
                (-1.49,27.87,.149),(-1.18,27.49,.121),(-.66,27.83,.146),(-.291,28.11,.128),
                (.368,27.95,.152),(.82,27.73,.149),(1.31,27.48,.221),(1.79,27.79,.209),
                (1.92,27.39,.154),(2.31,27.89,.136),(2.58,27.47,.154)]:
            f.box('portrait',x,y,-3.405,d,d*.93,.09,north='freckle')


def cap(p,front=31.2,high=33.02,wide=8.1,depth=7.3):
    h=p.head
    bands(h,HAIR,R(27.02,5.62,3.12,.69,0,1.44),R(28.4,7.49,4.83,.97,0,1.33),
          R(31.7,wide,5.57,1.09,0,.94),north='strand',south='strand')
    bands(h,HAIR,R(front-.74,wide-.53,depth,1.19),R(front+.27,wide,depth+.267,1.21),
          R(high-.531,wide-.56,depth-.287,1.26),R(high,wide-1.89,depth-1.69,1.04),
          north='strand',south='strand')
    for s in PAIR:
        cut(h,HAIR,R(28.28,1.17,2.61,.27,s*3.37,-2.27),R(front+.45,1.799,3.18,.386,s*3.26,-2.11),
            north='strand')
        h.box(HAIR,s*3.39,29.41,.56,1.54,2.81,2.12,rz=-s*7,north='strand')
    for n,sz in enumerate((2.46,3.24,3.97,4.22,3.31,2.47)):
        x=(n-2.5)*1.28
        h.box(HAIR,x,31.94-sz*.39,3.287-.31*abs(x),1.49,sz,1.61,rz=x*5,ry=6*x,south='strand')


def curl(a,x,y,z,length,roll,w=1.09,d=1.23,tilt=0):
    a.box(HAIR,x,y,z,w,length,d,rz=roll,rx=tilt,north='strand',south='strand')


def buns(p):
    cap(p,31.29,33.5,8.36)
    h=p.head
    k=p.hair
    for s in PAIR:
        x=s*4.44
        bevel(h,HAIR,x,32.688,1.32,4.22,4.42,4.5,.29,rz=s*21,north='strand')
        for dx,dy,depth,direction in [(1.24,.778,.331,35),(-.18,1.43,-.295,7),(-1.34,.71,-.334,-35),
                                       (-.952,-.339,-.89,-29),(1.29,-.197,-.33,55)]:
            curl(k,x+dx*s,32.88+dy,depth,2.28,direction*s,1.49,1.47)
        for n in range(4):
            curl(k,x+s*(n-1.45)*.895,32.64+(.48 if n in (1,2) else 0),2.98,
                 (2.31,3.86,3.99,2.5)[n],s*(28-n*6),1.16,1.47)
        # The silk lies diagonally around the root. Pins cross behind it.
        bevel(h,C,s*3.86,31.93,.26,3.642,.805,4.319,.3,rz=s*47)
        for u in (-1,1):
            strip(h,'oath',(s*4.08,31.56,-.716),(s*7.89,31.48+u*.955,-.77),.619,.646)
            h.box(C,s*7.72,31.47+u*.923,-.781,.263,.655,.741,rz=-s*u*9)
        for j in range(3):
            bead=3.002+j*.694
            bevel(k,C,s*bead,32.71-j*.68,-1.951,.84,.856,.794,rz=40)
        tag='silk_pin_'+('right' if s>0 else 'left')
        a=h.joint(tag,s*5.81,31.27,-.833)
        a.beam('oath',(s*5.83,31.27,-.833),(s*6,28.472,-.937),.19)
        bevel(a,M,s*6,28.31,-.944,.68,.806,.683,rz=25)
        a.box('sable',s*6,27.841,-.952,.342,.884,.333)
        cut(a,C,R(24.939,.793,.756,.153,s*6,-.952),R(27.528,.534,.525,.114,s*6,-.949))
        a.box(C,s*5.926,26.176,-1.311,.214,2.31,.111)
        p.motion.append((tag,(2.3,1.96,s*4.12),.29*s))
        curl(h,s*3.265,27.34,-3.432,5.319,s*2,.692,.879)
        curl(h,s*4.069,29.695,-2.166,2.796,s*11,1.219,1.68)
        curl(k,s*4.469,28.726,-.814,1.83,s*8,.849,1.61)
    for x,y,z,h0,twist,w in [(-3.16,30.319,-3.191,2.961,11,1.13),(-2.207,31.338,-3.34,2.623,9,1.134),
          (-1.42,31.887,-3.42,2.212,5,1.031),(-.163,32.099,-3.6,1.59,7,1.131),
          (.579,30.93,-3.611,2.489,-7,.879),(1.467,31.432,-3.531,2.41,-12,1.034),
          (2.254,30.979,-3.702,2.518,-9,1.05),(2.99,30.004,-3.501,2.914,-11,.937)]:
        curl(k,x,y,z,h0,twist,w,.971)
    # Thin brass hoop over the wearer's left eye with a short nose saddle.
    f=p.face
    f.hoop(M,-1.609,28.141,-4.067,1.17,.174,.181,n=12,start=15,stop=375)
    f.box('butter',-1.143,29.214,-4.173,.593,.139,.121,rz=-19,north='white_glint')
    f.box('sable',-.111,28.077,-4.062,.868,.118,.159)
    f.box('sable',.247,27.943,-4.04,.149,.337,.18,rz=21)
    f.beam(M,(-2.759,28.218,-4.04),(-3.62,28.689,-2.091),.177)


def copper(p):
    cap(p,31.5,33.63,8.137,7.2)
    h=p.head
    k=p.hair
    for x,y,z,h0,twist,w in [(-3.53,30.37,-3.46,3.428,12,1.29),(-2.63,31.666,-3.911,2.491,23,.938),
          (-1.872,32.467,-3.646,2.378,34,1.169),(-.831,32.148,-3.249,1.789,4,1.071),
          (.438,31.343,-3.702,2.141,-1,1.297),(1.285,30.731,-3.51,3.465,-4,1.293),
          (2.131,30.928,-3.664,3.268,-16,1.114),(2.916,29.826,-3.71,3.618,-9,1.027),
          (3.619,30.048,-2.961,3.061,-24,.947),(3.841,28.238,-2.429,2.561,-3,.841)]:
        curl(k,x,y,z,h0,twist,w,1.062)
    for s in PAIR:
        for x,y,h0,w,a0 in [(4.127,28.45,1.85,1.173,19),(4.792,29.831,2.831,1.36,58),
                            (4.885,30.879,2.372,1.01,72),(4.531,31.696,2.91,.982,61),
                            (3.732,32.538,2.47,.837,64),(2.951,33.271,2.967,.776,79)]:
            curl(k,x*s,y+(s==1)*.317,-1.449,h0,a0*s,w,1.78)
        for n in range(3):
            h.box(HAIR,s*(3.489+n*.419),30.635+n*.859,1.207-n*.22,1.613,1.065,1.883,rz=-s*n*8)
    for x,y,w,tilt in [(-2.419,33.768,2.081,-4),(-.183,34.043,1.749,3),
                        (.712,34.547,1.919,6),(1.899,34.236,2.641,-8),(2.318,33.7,2.99,5)]:
        k.box(HAIR,x,y,-1.113,w,.628,1.4,rz=tilt)
    # The plait rests on the collar before it leaves the shoulder.
    b=h.joint('braid_east',3.3,27.782,-.318)
    for n,(x,y,z) in enumerate(((3.422,27.296,-.576),(3.877,26.194,-1.953),(4.59,25.069,-2.617),
                                 (5.777,24.097,-2.723),(6.856,22.81,-2.447),(7.527,21.55,-2.288),
                                 (8.051,20.227,-2.454),(8.771,18.961,-2.373))):
        bevel(b,HAIR,x,y,z,2.26-n*.114,2.113-n*.047,2.371-n*.12,.275,rz=41 if n%2 else -29,north='strand')
        curl(b,x-.313*(-1)**n,y-.143,z-.868+n*.07,1.929,47 if n%2 else -25,1.138-n*.05,.884)
    bevel(b,C,8.956,18.296,-2.287,1.627,.674,1.746,rz=16)
    for s in PAIR:b.box(C,8.987+s*.951,18.25,-2.759,1.229,.546,.812,rz=s*28)
    for x,y,tilt,v in [(8.51,16.793,22,2.296),(9.375,16.541,29,3.021),(10.17,16.629,19,2.06)]:
        curl(b,x,y,-2.384,v,tilt,.956,1.3)
    p.motion.append(('braid_east',(4.43,-3.74,4.526),.14))


def mane(p):
    cap(p,31.061,33.162,7.95,7.249)
    k=p.hair
    h=p.head
    for s in PAIR:
        for n,(x,y,z,w) in enumerate(((.484,31.423,-3.469,1.321),(1.541,31.229,-3.504,1.552),
                (2.476,30.942,-3.351,1.499),(3.34,30.334,-3.031,1.433),
                (3.747,29.479,-2.51,1.328),(3.874,29.021,-1.331,1.318))):
            bevel(h,HAIR,s*x,y+.229*s,z,w,1.432,1.476,.244,rz=s*(11+6*n),north='strand')
        cord=h.joint('temple_'+str(s),s*3.659,29.887,-3.158)
        for j in range(5):
            bevel(cord,HAIR,s*(3.667+.201*j),29.432-.807*j,-3.482-.279*j,1.061-.136*j,1.288,1.118,.173,
                  rz=s*(8+17*(j%2)))
        p.motion.append((cord.name,(2.75,s*3.71,s*4.15),.088*s))
    top=h.joint('high_turn',2.441,32.311,2.584)
    for n,(x,y,z,d) in enumerate(((3.414,32.443,3.027,3.88),(4.99,32.943,3.167,5.044),
               (6.47,32.553,3.42,4.183),(6.903,31.288,3.479,4.011),
               (7.131,29.492,3.818,3.876),(7.929,28.66,4.042,2.28))):
        bevel(top,HAIR,x,y,z,d,d*.986,d,.288,rz=23*n,north='strand')
        for q in range(3):
            bevel(top,HAIR,x+(q-1)*d*.257,y+(.5-(n+q)%2)*.946,z-d*.419,
                  d*.456,d*.428,d*.469,.231,rz=37*n-29*q,north='strand')
    for x,y,v,w,turn in [(5.731,34.804,1.877,1.105,68),(7.361,33.969,1.591,1.14,44),
                         (8.717,31.283,2.318,1.251,31),(9.168,29.539,1.394,.968,44),
                         (8.247,27.756,2.172,.932,-33),(6.779,28.317,2.41,1.314,5)]:
        curl(top,x,y,3.26,v,turn,w,1.603)
    bevel(top,C,3.794,32.167,1.627,1.091,4.921,4.642,.218,rz=36)
    p.motion.append(('high_turn',(4.152,3.797,4.431),.16))
    for tag,points in [('knot_tail',[(4,32.5,1.666),(5.2,30.251,1.988),(5.28,27.879,2.27),
                (6.39,25.919,2.618),(8.86,25.734,2.397),(9.718,23.317,2.785)]),
            ('knot_tip',[(4.2,32.11,2.274),(4.871,29.37,2.911),(5.761,26.43,2.936),
                         (7.969,25.184,3.014),(8.232,22.738,3.217)])]:
        t=h.joint(tag,*points[0])
        for n,(u,v) in enumerate(zip(points,points[1:])):
            t.beam(C,u,v,1.21+n*.112,.469,lap=.409)
            t.beam('oath',(*u[:2],u[2]-.283),(*v[:2],v[2]-.283),.38,.156)
        p.motion.append((tag,(5.39,7.19,5.71),.18 if tag=='knot_tail' else .38))


def portrait(p,i):
    swatch(p,'face_light','skin',[
        '22111111111122','22222222222222','22222222222222','22222222222222',
        '22333333333332','23333333333332','33333333333333','33333333333333',
        '33333333333333','33333333333333','33333333333333','33333333333333',
        '23333333333332','23333333333332','22333333333322'])
    swatch(p,'strand',HAIR,['22333323','22323322','22322222','22322212','22322112','22222112',
                            '22212112','22212212','22212211','21212211','21111111'])
    swatch(p,'ear','skin',['2112','2112','2222','2332'])
    swatch(p,'cheek','skin',['33333333','33333333','33333333','23333332','22222222'])
    swatch(p,'brow',HAIR,['1122222221','1111111111'])
    swatch(p,'white_glint','butter',['4444','4444','3443'])
    swatch(p,'iris_light','iris',['00000000','01111110','11111111','21111112','22111122','32222223',
                                  '33222233','33333333','23333342'])
    swatch(p,'freckle','portrait',['222','223','333'])
    planes(p,i)
    {1:buns,2:copper,3:mane}[i](p)
