"""Bastion, the armoured keeper of sunrise. White ermine falls over
blackened steel. A crenellated crown repeats on the skirt and shield.
"""
from math import sin, cos, radians
from rig_art import SIDES
from carving import ring as R, bands, cut, strip, bevel
from oath_armour import shifted, star


def helm(a):
    bands(a,['iron','mail','iron'],R(30.211,6.036,5.977,1.419,0,-.634),
          R(32.418,7.299,7.036,1.664,0,-.721),R(37.283,7.756,7.847,1.896,0,-.599),
          R(38.592,6.417,6.347,1.629,0,-.529))
    # A black recessed T. The bright line is narrower and sits below
    # the shadow of the front band. Keep the luminous core unobstructed.
    bevel(a,'night',0,34.813,-4.379,5.859,2.835,1.358)
    bevel(a,'iron',0,36.508,-4.687,5.937,.627,1.323)
    for s,_ in SIDES:
        cut(a,'iron',R(32.027,2.737,1.872,.421,s*1.891,-4.196,-.123*s),
            R(34.657,2.368,1.936,.339,s*1.69,-4.171,.147*s))
        strip(a,'mail',(s*3.433,32.594,-2.737),(s*3.731,36.941,-2.831),
              1.218,2.414,end=(1.137,1.842))
        strip(a,'amber',(0,35.15,-5.229),(s*2.497,35.532,-5.155),.579,.381,end=(.26,.283))
        strip(a,'eye',(0,35.227,-5.458),(s*1.894,35.419,-5.319),.276,.148,end=(.111,.117))
        strip(a,'steel',(s*.563,32.537,-5.064),(s*.663,34.463,-5.07),.143,.254)
        bevel(a,'brass',s*3.796,34.329,-.078,.497,1.673,1.634,rx=45)
    bevel(a,'amber',0,34.476,-5.31,.499,1.917,.437)
    bevel(a,'eye',0,34.661,-5.546,.207,1.287,.167)
    # Two rings with alternating merlons and shorter teeth.
    bevel(a,'brass',0,37.296,-.524,8.313,1.268,8.301,corner=.28)
    bevel(a,'gold',0,37.527,-.531,8.391,.794,8.432,corner=.28)
    for k in range(12):
        theta=30*k
        x=3.81*sin(radians(theta))
        z=-.539-3.81*cos(radians(theta))
        h=2.562 if k%2==0 else 1.442
        w=1.569 if k%2==0 else .946
        bevel(a,'gold',x,37.333+.5*h,z,w,h,1.047,ry=-theta)
        if k%2==0:
            bevel(a,'brass',x*1.099,37.673+.417*h,-.539+(z+.539)*1.104,w*.459,1.426,.336,ry=-theta)
            bevel(a,'gold',x,37.23+h,z,w+.084,.261,1.167,ry=-theta)


def mantle(a,s):
    # Four staggered cascades. Each plume bends from the clavicle
    # towards the outer arm. Short tufts turn back over the long fur.
    for row in range(3):
        n=6 if row==0 else 5
        for j in range(n):
            f=j/(n-1)
            stagger=(j*5+row*3)%7/7
            x=s*(4.978+f*8.783-row*.713)
            y=34.791+row*.621-f*4.507+stagger*.967
            z=-3.981+row*2.161+f*f*.978
            start=(x,y,z)
            shoulder=(x+s*(1.052+f*.807),y-.141-f*.271,z-1.947-row*.324)
            edge=(x+s*(1.312+2.418*f),y-2.898+stagger*.633-f*.712,
                  z-2.922-.847*stagger)
            w=2.487-.296*row+.414*stagger
            strip(a,'snow' if row==1 else 'ermine',start,shoulder,w,1.976,
                  end=(w+.419,2.177),lap=.966)
            strip(a,'ermine' if row==1 else 'snow',shoulder,edge,w+.438,2.257,
                  end=(.661+w*.17,.826),lap=.413)
            if row!=1:
                u=shifted(shoulder,-s*.466,-.121,-.731)
                v=shifted(edge,-s*.541,-.512,-.367)
                strip(a,'ermine',u,v,w*.671,.969,end=(.519,.67),lap=.47)
    for j in range(5):
        f=j/4
        x=s*(4.494+f*8.019)
        y=34.621-f*3.346
        strip(a,'snow',(x,y,.14),(x+s*(1.234+f*1.679),y-2.274,5.798),
              3.216,3.313,end=(3.657,3.943))
        strip(a,'ermine',(x+s*(1.121+f*1.719),y-1.916,5.14),
              (x+s*(1.527+f*2.298),y-5.383,8.125),3.46,3.276,end=(1.171,1.187))
    for j in range(8):
        f=j/7
        x=4.331+f*9.992
        y=34.176-3.728*f+.871*sin(4*j)
        full=2.721-.466*cos(j*2)
        z=-5.417+.357*cos(j)
        root=(s*x,y,z)
        mid=(s*(x+full*.69),y+.114,z-.477)
        low=(s*(x+full),y-1.286-f*.814,z-1.193)
        strip(a,'ermine',root,mid,1.927,1.828,end=(1.943,1.729))
        strip(a,'ermine',mid,low,2.017,1.776,end=(.544,.813),lap=.327)
        strip(a,'snow',shifted(mid,.486*s,-1.274,.317),
              shifted(low,.84*s,-2.927+.613*sin(j*3),-.038),1.707,1.61,end=(.443,.606))
    for i in range(4):
        x=4.734+i*2.453
        z=-1.23+i*.547
        y=35.762-i*.558
        strip(a,'ermine',(s*x,y,z),(s*(x+2.137),y+.689-i*.34,z+.439),
              1.535,1.174,end=(.514,.917))


def pauldrons(body,s):
    x=s*10.091
    bands(body,['mail','iron','mail'],R(22.716,8.647,9.19,1.339,x+s*.35,.446,-s*.108),
          R(25.768,9.321,10.261,1.697,x,.217,-s*.162),
          R(27.164,9.673,10.526,1.741,x,.162,-s*.217),
          R(30.317,7.916,9.804,1.751,x-s*.621,.616,-s*.224))
    cut(body,'gold',R(25.072,9.518,10.39,1.639,x,.189,-s*.153),
        R(25.801,9.441,10.481,1.643,x,.187,-s*.134))
    bevel(body,'brass',x+s*3.694,25.768,-3.708,1.418,2.518,1.971,rz=-s*13)
    cut(body,'snow',R(28.452,10.721,11.874,2.417,x,.488,-s*.127),
        R(33.765,8.736,9.853,1.914,x-s*.549,.667,-s*.317))
    mantle(body,s)


def dawn(body):
    # Laminar collar floats above the leather lining. The shield bears
    # the entire chalice, while his surcoat carries only the rising arc.
    bands(body,['mail','iron','iron'],R(15.068,13.074,9.221,1.697),
          R(19.637,12.026,8.879,1.849),R(26.758,17.469,11.694,2.017),
          R(30.081,14.741,10.297,2.145))
    cut(body,'navy',R(17.761,9.267,1.126,.267,0,-4.481),R(29.987,12.481,1.477,.336,0,-6.11))
    bands(body,['mail','iron'],R(29.387,9.431,8.373,1.653,0,-.731),
          R(31.401,10.442,9.538,1.81,0,-.711),R(33.349,10.116,9.672,1.737,0,-.637))
    bevel(body,'gold',0,30.811,-.821,10.381,.611,9.774,corner=.192)
    body.box('gold',0,30.316,-5.773,.947,2.407,.964)
    body.box('brass',0,30.88,-6.163,1.562,.599,.524)
    for s,_ in SIDES:
        strip(body,'ocean',(s*4.671,20.69,-5.36),(s*4.823,28.634,-6.286),.747,.864)
        strip(body,'navy',(s*3.704,20.671,-5.625),(s*3.979,28.814,-6.511),.743,.682)
    bevel(body,'steel',0,33.124,-.71,10.252,.376,9.764,corner=.189)
    for s,_ in SIDES:
        pauldrons(body,s)
        strip(body,'brass',(4.63*s,18.169,-4.847),(6.012*s,29.089,-6.492),.821,.871)
        for k in range(5):
            v=k/4
            x=s*(6.034*v+.098)
            y=28.697+1.456*v*v
            z=-7.197+.163*v
            bevel(body,'gold' if k%2 else 'brass',x,y,z,1.616,.694,.84,rz=s*24*v)
        bevel(body,'brass',s*6.153,30.115,-7.142,3.462,3.503,.931,rz=45)
        body.hoop('gold',s*6.153,30.115,-7.774,1.626,.422,.684,n=11)
        star(body,s*6.153,30.115,-7.786,1.301,8,'gold','brass')
    for k in range(7):
        t=radians(30*k)
        x,y=cos(t),sin(t)
        strip(body,'gold',(x*2.662,23.09+y*2.671,-6.742),(x*4.322,23.091+y*4.217,-6.836),
              .647,.64,end=(.236,.549))
    body.hoop('brass',0,22.937,-6.401,2.917,.918,.856,n=10,start=0,stop=180)
    body.hoop('gold',0,22.937,-6.846,2.731,.448,.743,n=10,start=0,stop=180)
    bevel(body,'iron',0,21.719,-6.391,4.511,1.694,1.224)
    bevel(body,'gold',0,21.683,-7.029,3.987,.531,.724)


def skirts(a,s):
    for j in range(3):
        u=j/2
        x=s*(4.859+3.041*u)
        y=15.681-1.259*u
        w=5.168-.631*u
        low=R(y,w,5.713,1.012,x,-2.839-2.841*s,.418*s)
        top=R(19.471,2.317,4.821,.368,(3.079+2.011*u)*s,-2.341-1.431*s,.181*s)
        cut(a,'navy' if j!=1 else 'ocean',low,top)
        strip(a,'gold',(x-2.473*s,y-1.041,low[2]-2.727),(x+2.384*s,y+.971,low[2]-2.729),.584,.728)
        strip(a,'navy',(x+.946*s,y+.782,low[2]-2.461),
              (top[1]+.471*s,top[0]-.262,top[2]-2.477),1.149,1.041,end=(.526,.941))
    cut(a,'navy',R(3.227,13.493,2.922,.665,s*8.616,7.834,.156*s),
        R(30.187,6.724,2.493,.49,s*5.578,4.328))
    for j in range(2):
        x=(8.671+5.193*j)*s
        cut(a,'ocean' if j else 'navy',R(3.281+1.201*j,5.374,1.779,.336,x,9.193,.146*s),
            R(29.081,3.812,2.049,.571,s*(4.329+2.964*j),5.351,.173*s))
    strip(a,'gold',(s*15.411,4.268,8.353),(s*8.638,29.489,4.877),.468,.894)


def bastion(r):
    a=r.root.joint('breast',0,15.5,0)
    dawn(a)
    bevel(a,'leather',0,19.914,0,13.471,2.226,9.816)
    bevel(a,'brass',0,20.794,0,13.521,.623,9.876)
    bevel(a,'navy',0,12.694,-5.299,6.988,14.463,2.266,corner=.099)
    cut(a,'navy',R(2.281,3.119,1.324,.269,0,-5.314),
        R(9.061,5.833,1.347,.271,0,-5.101))
    for s,n in SIDES:
        skirts(a.joint(n+'_fold',s*6.43,17,0),s)
        strip(a,'gold',(3.413*s,8.167,-6.391),(3.434*s,20.63,-6.146),.574,.826)
        strip(a,'gold',(1.789*s,2.738,-6.024),(.067*s,2.043,-6.123),.476,.583)
    for j in range(-2,3):
        x=j*1.596
        bevel(a,'gold',x,10.047,-6.493,.674,1.944,.846)
    bevel(a,'gold',0,9.382,-6.447,6.793,.778,.962)
    cut(r.joints['right_fold'],'navy',R(3.336,14.419,2.514,.562,0,7.794),R(30.021,9.092,1.828,.339,0,4.223))
    for s,_ in SIDES:
        strip(r.joints['right_fold'],'ocean',(s*1.793,3.943,8.741),(s*1.133,29.457,4.751),1.733,.593)
        strip(a,'gold',(s*3.453,20.924,-6.483),(s*6.788,20.717,-4.784),.792,.831)
        strip(a,'iron',(s*3.453,19.492,-6.426),(s*6.779,19.316,-4.821),2.101,.739)
        strip(a,'navy',(s*1.516,9.627,-6.397),(s*1.648,18.263,-6.487),1.237,.291)
        strip(a,'ocean',(s*1.424,3.142,-5.951),(s*1.48,8.212,-5.883),.473,.252)
    bevel(a,'brass',0,19.576,-6.456,5.577,3.467,1.767)
    bevel(a,'iron',0,19.548,-7.061,4.594,3.341,1.441)
    bevel(a,'mail',0,19.617,-7.338,2.922,3.413,1.124,rz=45)
    bevel(a,'gold',0,20.338,-7.967,1.132,1.158,.524)
    a.box('steel',0,19.37,-7.993,.784,.743,.267,rz=45)
    helm(a.joint('mask',0,30,-1))
