"""Lighthouse, assay shed, map room and the two clappers on the watch."""
from math import sin,cos,pi
from carving import ring as R,bands,strip,bevel
from folk_window_cut import A,F,G,B,D,S,panel,PALM as Y
from folk_window_seams import chart,belt,pouch,skirt
from folk_window_caps import cap
from folk_street_guild import scroll
from folk_road_seams import braid,waves,bead


def lightkeeper(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    pt=(0,30.731,0)
    bands(h,'canary',R(29.943,14.411,12.721,3.234),R(30.83,14.281,12.467,3.393),
          R(32.621,9.237,8.449,2.201),R(34.381,7.614,7.293,1.977),
          R(34.878,5.171,4.783,1.143),rz=-9,pivot=pt)
    bevel(h,'light',0,30.149,0,14.719,.576,12.924,.261,rz=-9,pivot=pt)
    for k in range(4):
        u=k-1.5
        strip(h,'reed',(u*1.429,34.321-u*.221,-3.532+u*u*.091),
              (u*2.941,30.278-u*.484,-6.067+u*u*.247),.296,.347)
    a=p.body
    waves(p)
    # The generous reefer is open in front. Two weighted coat skirts fall
    # over the knees, leaving the belt, trousers and inner facets visible.
    belt(p,f,B,D,wide=2.01)
    for s in S:
        x=4.931*s
        panel(a,A,(x,15.934,-3.288,6.257),(x,23.986,-3.267,6.136),
              d=3.043,lean=-.193*s)
        strip(a,A,(s*6.533,23.887,-.747),(s*2.981,24.938,-1.671),3.463,2.429)
        strip(a,A,(s*2.729,24.928,-2.176),(s*4.884,22.516,-4.626),2.329,1.673)
        strip(a,A,(s*4.183,22.804,-4.783),(s*.761,19.069,-4.668),2.173,1.263)
        strip(a,F,(s*4.112,22.917,-5.451),(s*.782,19.177,-5.319),.316,.233)
        bevel(p.fore[s],F,s*f.shoulder,15.497,-.081,7.132,.463,7.861,.217,rz=-s*4)
        b=p.skirt
        panel(b,A,(s*6.778,4.681,-3.117,10.382),(s*4.957,17.769,-2.843,6.229),
              d=5.133,fall=s*.149)
        panel(b,A,(s*6.634,4.919,-5.849,9.983),(s*5.739,9.354,-5.381,8.593),
              d=.719,face='whitewater',fall=s*.124,lean=s*.124)
        panel(b,A,(s*9.541,4.637,1.824,4.697),(s*6.211,17.474,1.373,3.917),d=7.031)
        panel(p.cape,A,(s*5.287,4.339,5.149,11.512),(s*2.9,23.717,3.201,6.676),d=2.384)
        panel(p.cape,A,(s*5.361,4.546,6.487,10.476),(s*5.281,8.843,6.016,9.772),
              d=.491,back='whitewater')
        for y in (18.039,14.864):
            b=a if y>16 else p.skirt
            bevel(b,'reed',s*4.321,y,-5.067 if y>16 else -5.577,1.311,1.227,.586,.166,rz=45)
            bevel(b,'canary',s*4.321,y,-5.399 if y>16 else -5.899,.864,.837,.331,.177,rz=45)
    for j in range(2):
        path=[]
        for k in range(16):
            t=k*pi*2/15
            path.append((6.286+1.393*j+1.971*cos(t),21.841+4.213*sin(t),
                         -.151+4.779*cos(t)))
        braid(p.pack,path,.718)
    x=f.shoulder
    z=-1.021
    b=p.grip[1]
    bevel(b,'marigold',x,Y,z,4.066,.457,.569,.217)
    for s in S:
        bevel(b,'brass',x+s*1.901,Y-1.387,z,.431,2.767,.487,.191)
    a=b.joint('storm_lantern',x,Y-2.193,z)
    for s in S:
        strip(a,G,(x+s*1.893,Y-2.417,z),(x+s*1.241,Y-2.711,z),.437,.479)
    # A lit six-sided core sits behind rails and a ventilated brass hood.
    bands(a,'marigold',R(Y-4.417,5.817,5.563,1.627,x,z),
          R(Y-3.868,5.684,5.344,1.566,x,z),R(Y-3.041,3.542,3.43,.886,x,z),
          R(Y-2.416,2.861,2.753,.647,x,z))
    b=a.joint('lit_wick',x,Y-6.711,z)
    bevel(b,'lantern',x,Y-6.899,z,4.369,5.27,4.338,.284)
    for s in S:
        b.box('sift',x+.344*s,Y-7.461,z-2.173,1.082,1.831,.171,rz=s*22)
    for k in range(8):
        t=pi*k/4
        bevel(a,'marigold',x+2.54*cos(t),Y-6.971,z+2.523*sin(t),.307,5.786,.37,.186)
    for y,w,h in ((-4.474,5.909,.356),(-6.717,5.166,.216),(-9.619,5.749,.449),
                  (-10.077,5.273,.74),(-10.601,3.671,.43),(-11.197,1.921,.849)):
        bevel(a,'brass' if w<4 else 'marigold',x,Y+y,z,w,h,w,.277)
    p.motion.append(('storm_lantern',(5.673,3.181,-3.928),.164))


def crystal(a,x,y,z,q=1,lean=0):
    # The point is offset from the centre of each shaft.
    pt=x,y,z
    dark='violetquartz'
    bands(a,dark,R(y,1.224*q,1.347*q,.34*q,x,z),
          R(y+1.341*q,2.143*q,2.127*q,.531*q,x,z),
          R(y+3.711*q,2.031*q,2.169*q,.499*q,x+.207*q,z),
          R(y+4.827*q,.229*q,.318*q,.097*q,x-.147*q,z+.184*q),
          rz=lean,pivot=pt)
    bevel(a,'gem',x-.413*q,y+2.524*q,z-.924*q,.591*q,2.56*q,.288*q,.124,rz=lean,pivot=pt)
    a.box('blossom',x+.451*q,y+2.767*q,z-1.021*q,.213*q,2.249*q,.171*q,rz=lean,pivot=pt)


def assayer(p,f):
    a=p.body
    strip(a,A,(3.29,24.816,-1.817),(2.023,18.043,-2.992),1.353,.849)
    strip(a,A,(-3.176,24.541,-1.771),(-2.086,18.044,-2.97),1.411,.886)
    panel(a,A,(0,15.039,-2.736,8.049),(0,21.261,-3.029,5.279),d=.979)
    bevel(a,'reed',0,20.441,-3.621,1.761,1.057,.439,.119)
    bevel(a,B,0,20.442,-3.912,1.051,.627,.279,.114)
    belt(p,f,'lock','reed',wide=1.683)
    for s in S:
        b=p.legs[s]
        bands(b,A,R(5.871,5.117,5.24,1.077,s*2.527),
              R(7.038,5.817,5.733,1.416,s*2.317),
              R(10.676,5.316,5.197,1.036,s*2.157),
              R(14.861,4.326,4.743,.781,s*2.094))
        bevel(b,B,s*2.519,6.321,0,5.518,1.037,5.687,.213,rz=s*7)
        panel(p.skirt,A,(s*4.093,7.486,-2.747,5.386),(s*2.284,16.897,-2.593,4.419),
              d=1.269,fall=.143*s)
        x=4.496*s
        pouch(p.trim,x,13.636,-3.737,4.743 if s>0 else 3.344,3.66,2.311,
              flap=False,roll=-s*11,strap=D if s>0 else 'reed')
        for k in range(3):
            u=1.771*s+.706*k*s
            bevel(p.trim,'brass',u,16.126,-3.627,.461,2.021,.519,.159)
            bevel(p.trim,G,u,15.326,-3.627,.711,.954,.697,.179)
    for k in range(3):
        crystal(p.trim,3.271+k*1.023,14.227,-4.066,.636-.161*(k%2),13*(k-1))
    b=p.pack
    bevel(b,D,3.586,19.163,4.891,7.057,10.778,5.786,.137)
    for s in S:
        strip(b,'lock',(s*2.812,24.259,-1.927),(s*2.366,24.941,3.973),1.037,1.134)
        bevel(b,'reed',3.692+s*2.596,19.026,4.941,.663,11.34,6.147,.187)
        bevel(b,'brass',3.91,19.218+s*4.579,4.843,7.711,.764,6.129,.171)
    bevel(b,B,7.117,19.721,4.857,2.873,5.871,5.036,.211)
    b.hoop('marigold',7.262,19.539,1.871,1.873,.493,.674,8)
    bevel(b,'misty',7.267,19.542,2.273,3.229,3.231,.744,.281,rz=23)
    strip(b,'brass',(7.247,21.169,1.92),(7.297,23.379,2.166),.579,.639)
    x=f.shoulder
    a=p.grip[1]
    bevel(a,B,x,Y+.681,-1.043,.571,4.643,.633,.208)
    a.hoop('marigold',x,Y+4.034,-1.049,1.241,.41,.791,10)
    a.hoop(G,x,Y+4.034,-1.351,1.038,.207,.328,10)
    a.box('sift',x+.567,Y+4.443,-1.487,.317,1.039,.188,rz=34)
    x=-x
    a=p.grip[-1].joint('lit_vein',x,Y+.891,-1.439)
    crystal(a,x-.111,Y+.327,-1.341,1.124,8)
    crystal(a,x-.61,Y+.401,-1.189,.76,36)
    crystal(a,x+.63,Y+.437,-1.891,.694,-27)


def map_sheet(p,x):
    # Draw one map over three folds. The river continues across the left
    # and right folds and the peaks and roads follow the terrain.
    grid=[['.' for _ in range(34)] for _ in range(27)]
    def set_tile(u,v,ink):
        if 0<=u<34 and 0<=v<27:grid[v][u]=ink
    for v in range(27):
        for u in range(34):
            if v in (1,25) or u in (1,32):set_tile(u,v,'road')
            if (v+3*u)%23==0:set_tile(u,v,'ridge')
    for x0,y0,n in ((5,13,4),(8,6,3),(16,7,4),(21,5,3),(27,17,4),(21,19,4),(9,22,3)):
        for k in range(n):
            for i in range(-k,k+1):set_tile(x0+i,y0+k,'grass' if i>=0 else 'hill')
        for s in S:
            set_tile(x0+s*n,y0+n,'ridge')
    for v in range(27):
        u=round(31-v*.947+2.651*sin(v*.521))
        for j in range(2):set_tile(u+j,v,'river')
    ink={'road':('reed',2),'hill':('shamrock',2),'grass':('arbor',3),
         'ridge':('canvas',1),'river':('cornflower',2),'.':('canvas',3)}
    a=p.grip[1]
    for k in range(3):
        u=x-1.586-3.739*k
        name='map_'+str(k)
        p.rig.texture(name,12,27,lambda i,j,k=k:ink[grid[j][i+11*k]])
        panel(a,'canvas',(u,Y-5.463+.571*(k%2),-.614-.843*(k%2),3.941),
              (u+.147,Y+4.253+.631*(k%2),-.491-.873*(k%2),3.871),
              d=.511,face=name,back=name,fall=.117*(-1)**k,lean=.157*(-1)**k)
        if k<2:
            strip(a,'canvas',(u-1.766,Y-5.126,-.883),
                  (u-1.667,Y+4.451,-.974),.529,1.477)


def surveyor(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    cap(h,A,30.663,9.201,8.031,2.99,6,.818)
    bevel(h,'bast',.199,31.017,-.247,9.193,.811,8.461,.217,rz=6)
    bevel(h,F,-.217,30.938,-2.218,9.593,.542,6.126,.193,rx=-3,rz=6)
    bevel(h,A,4.86,31.287,1.039,2.613,1.716,2.131,.211,rz=-16)
    a=p.body
    bevel(a,'mallard',0,24.499,.059,7.839,1.859,5.953,.204,rz=-9)
    for s in S:
        strip(a,F,(s*3.163,24.893,-1.053),(-1.269,22.936,-3.139),1.698,1.431)
        strip(a,'reed',(s*2.73,24.179,-2.149),(s*2.99,16.189,-2.691),1.127,.914)
        bevel(a,'bast',s*2.867,21.772,-3.027,1.329,1.611,.486,.122,rz=-s*6)
        bevel(a,D,s*2.861,21.727,-3.337,.833,1.013,.285,.157,rz=-s*6)
    b=p.cape
    points=[(2.946,24.518,1.461),(6.396,24.431,3.143),(8.233,25.211,4.233),
            (10.278,24.797,4.71),(11.669,22.287,5.514),(13.931,22.483,5.483),
            (15.067,21.471,4.686)]
    for k,(u,v) in enumerate(zip(points,points[1:])):
        strip(b,F,u,v,1.788,2.876,lap=.347)
    b=p.pack
    bevel(b,D,2.768,18.859,5.129,6.014,9.116,5.032,.139,rz=-11)
    for k in range(3):
        u=4.841+k*1.171
        v=16.877+k*1.411
        scroll(b,u,v,5.323-k*.214,1.179,73)
    for s in S:
        bevel(b,'lock',2.539+s*1.713,18.977,5.123,.586,9.473,5.431,.193,rz=-11)
    waves(p)
    for s in S:
        b=p.fore[s]
        x=s*f.shoulder
        panel(b,F,(x,15.139,-2.436,4.114),(x,17.337,-2.147,3.746),
              d=.544,face='whitewater')
        panel(p.skirt,A if s>0 else 'cream',(s*4.626,7.364,-2.116,6.347),
              (s*1.863,16.641,-1.762,3.873),d=2.311,fall=.257*s)
        panel(p.skirt,B,(s*5.717,7.713,2.343,4.267),
              (s*1.911,16.949,1.273,4.983),d=2.653,fall=.243*s)
    belt(p,f,D,'reed')
    a=p.trim
    strip(a,'marigold',(2.654,16.286,-3.312),(4.596,11.747,-4.316),.263,.274)
    bevel(a,'canvas',4.687,10.473,-4.273,3.034,3.017,.743,.228,rz=25)
    a.hoop(G,4.682,10.493,-4.717,1.663,.379,.711,12)
    for s in S:a.box('brass',4.678,10.439,-5.131,.251,3.154,.214,rz=s*48)
    bead(a,4.688,10.473,-5.233,.428)
    map_sheet(p,f.shoulder)
    x=-f.shoulder
    a=p.grip[-1]
    for lo,hi,w,ink in ((-5.229,-1.643,1.729,'blackstone'),(-1.817,.342,1.591,D),
                         (.329,1.753,1.294,'lock'),(1.734,2.253,1.191,'brass')):
        strip(a,ink,(x,Y+.833,lo),(x,Y+.833,hi),w,w)
        strip(a,'marigold',(x,Y+.833,lo-.24),(x,Y+.833,lo+.183),w*1.183,w*1.186)
    strip(a,G,(x,Y+.833,-5.684),(x,Y+.833,-5.211),2.677,2.67)
    strip(a,'glass',(x,Y+.833,-5.884),(x,Y+.833,-5.601),2.038,1.997)
    a.box('sift',x+.437,Y+1.271,-6.042,.297,.819,.231,rz=37)


def lookout(p,f):
    h=p.head.joint('road_hat',0,30.871,0)
    bands(h,'gear',R(29.977,12.926,11.076,2.397),R(30.536,12.787,11.032,2.392),
          R(32.44,7.751,7.144,1.431),R(33.291,5.731,4.132,.931))
    bevel(h,'links',0,30.044,-.121,13.137,.421,11.211,.193)
    for s in S:
        strip(h,'links',(s*3.914,30.188,-5.349),(s*2.261,32.918,-2.293),.29,.339)
        bevel(h,'gear',s*1.617,34.068,0,.573,1.961,2.537,.131)
    bevel(h,'blackstone',0,35.089,0,4.189,.587,3.219,.144)
    skirt(p,f,A,5.797,17.681,10.314,folds=9,fall=.073)
    for s in S:
        b=p.arms[s]
        x=s*f.shoulder
        panel(b,'gear',(x+s*1.167,21.619,-1.67,3.997),
              (x-.316*s,24.616,-1.061,3.973),d=2.688,lean=s*.246,fall=s*.272)
        bevel(b,'bast',x+s*.721,22.214,-.637,4.389,.684,4.726,.2,rz=s*14)
        bevel(b,'bast',x-s*.131,24.467,-.139,4.571,.716,4.817,.23,rz=s*14)
        a=p.body
        strip(a,B,(s*2.047,24.847,-1.241),(-1.861*s,21.699,-3.271),1.726,1.063)
        strip(a,'bast',(s*2.169,24.783,-1.717),(-2.038*s,21.497,-3.771),.429,.417)
        strip(a,F,(s*2.843,24.407,-1.617),(s*2.237,16.917,-3.329),.471,.603)
        for j in range(2):
            strip(a,B,(s*4.262,21.973-1.81*j,-1.677),(s*2.247,21.947-1.81*j,-3.174),
                  .649,.749)
        panel(p.skirt,'gear',(s*6.479,11.299,-1.118,3.291),(s*4.097,16.214,-.726,2.321),
              d=3.084,fall=s*.426,lean=s*.317)
        strip(p.skirt,'reed',(s*4.977,11.061,-2.618),(s*3.22,15.688,-2.476),.617,.549)
        strip(p.skirt,'links',(s*6.728,11.969,-2.618),(s*4.267,16.4,-2.476),.731,.553)
        panel(p.skirt,A,(s*6.979,4.664,-2.776,4.57),(s*2.271,16.83,-2.163,2.833),
              d=1.833,fall=s*.431)
    a=p.body
    bevel(a,B,0,19.812,-2.849,7.353,.781,1.177,.197)
    belt(p,f,'bunting','saddle',wide=1.343,plain=True)
    chart(p,'fire_rise',('..........','.........j','........jj','...j...jj.','..jjj.jj..','.jj.jjj..j',
                         'jj...j..jj','j..j...jjj','..jjj.jjjj','.jjjjjjjjj','jjjjjjjjjj'))
    panel(p.skirt,F,(0,5.891,-5.379,6.023),(0,10.144,-4.777,4.972),
          d=.496,face='fire_rise',fall=.035)
    panel(p.skirt,F,(0,9.894,-4.766,4.991),(0,16.297,-3.081,2.263),d=.466)
    for s in S:
        x=s*f.shoulder
        b=p.grip[s]
        # The two cords have a free central joint and are solved from
        # the shoulder ties to the actual hand knots as the arms swing.
        side='right' if s>0 else 'left'
        v=2.743*s
        start=24.221
        r=4.196
        anchor=p.body.joint('grip_lace_'+side,v,start,-2.743)
        tip=anchor.joint('thread_'+side,v,start-r,-2.743)
        for k,a in enumerate((anchor,tip)):
            y=start-k*r
            bevel(a,F,v,y-r/2,-2.743,.357,r+.156,.431,.217)
            for n in range(4):
                bevel(a,'bunting',v,y-.39-n*1.037,-2.743,.419,.27,.47,.231,rz=-s*17)
        # Faces meet when the two wrists roll inward by nine degrees.
        bevel(b,'lock',x,Y-.683,-1.037,.926,5.491,.893,.193)
        bevel(b,'reed',x,Y-4.467,-1.037,2.27,6.291,1.986,.127)
        bevel(b,'canary',x+.38*s,Y-4.477,-2.007,.781,6.323,.298,.149)
        bevel(b,'wood',x,Y-7.384,-1.043,2.331,.537,2.066,.143)
        strip(b,'bunting',(x,Y+1.237,-1.038),(x+s*.43,Y+2.217,-1.014),.713,.789)
        for k in range(2):
            bevel(b,F,x+s*.19,Y+1.357+.337*k,-1.037,1.157,.467,1.128,.222,rz=s*8)
    strip(p.cape,A,(3.117,16.649,3.681),(7.377,11.138,5.421),1.951,1.017)
    strip(p.cape,F,(7.213,11.314,5.276),(12.248,9.051,6.043),1.181,.952)
