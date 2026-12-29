"""The houses' signs in the street. Shaped brims, hand-plaited flowers,
clockwork lenses, feathers and embroidery stay with the turning head.
"""
from math import cos,sin,radians,pi
from carving import ring as R,bands,strip,bevel
from folk_window_cut import A,F,G,U,S,B,D,CLOTH


def bloom(b,x,y,z,q=1,light='ruby',dark='berryred'):
    # Unequal petal whorls. The centre curls back on itself.
    for i in range(6):
        t=radians(11+60*i)
        bevel(b,light if i!=4 else dark,x+.934*q*cos(t),y+.894*q*sin(t),z+.148*q*(i%2),
              1.387*q,1.223*q,1.535*q,.239,rz=i*60+14,rx=16)
    bevel(b,dark,x,y,z-.616*q,1.772*q,1.761*q,.828*q,.301,rz=25)
    for i in range(3):
        t=radians(118*i+5)
        bevel(b,light,x+.408*q*cos(t),y+.397*q*sin(t),z-.893*q,
              .981*q,.527*q,.458*q,.151,rz=118*i+64)
    bevel(b,dark,x+.047*q,y-.073*q,z-1.178*q,.458*q,.411*q,.274*q,.238,rz=18)


def leaf(b,x,y,z,w,h,a,ink='shamrock',thread='seaweed'):
    v=radians(a)
    def pt(t):return (x-t*h*sin(v),y+t*h*cos(v),z)
    strip(b,ink,pt(0),pt(.624),w*.394,w*.374,end=(w,w*.465))
    strip(b,ink,pt(.601),pt(1),w,w*.454,end=(w*.247,w*.239))
    r,s,_=pt(.889)
    b.beam(thread,(x,y,z-w*.176),(r,s,z-w*.219),w*.073,.123)


def brass(b,x,y,z,r,q=.228):
    b.hoop(G,x,y,z,r,q,.434,n=9)
    bevel(b,'marigold',x,y,z,1.41*r,1.41*r,.391,.172,rz=45)
    b.box(G,x,y+.081,z-.221,.681*r,.692*r,.166,rz=45)


def cap(b,ink,y,width,depth,height,tilt=0,dx=0):
    pt=(dx,y+.878,0)
    bands(b,ink,R(y,width*.901,depth*.941,depth*.213,dx),
          R(y+.982,width,depth,depth*.226,dx),R(y+height-.521,width*.94,depth*.911,depth*.212,dx),
          R(y+height,width*.811,depth*.763,depth*.159,dx),rz=tilt,pivot=pt)


def star(b,x,y,z,length,slant=0,ink=G):
    for i in range(4):
        b.box(ink,x,y,z+i*.009,.317*length,(2.737-.701*(i%2))*length,.194,
              rz=slant+i*45)
    bevel(b,ink,x,y,z-.136,.681*length,.602*length,.143,.233,rz=slant+9)


def rose_comb(p,f):
    h=p.head
    if f.girl:
        for x,y,z,r in ((3.168,32.685,-3.278,1.159),(4.376,31.154,-3.19,.788),
                        (1.62,33.133,-2.707,.797)):
            bloom(h,x,y,z,r)
        if f.job==CLOTH:
            leaf(h,-1.034,32.418,-3.338,.926,1.867,32,G,'marigold')
            leaf(h,-1.291,32.287,-3.129,.823,2.017,71,G,'marigold')
        a=h.joint('comb_drop',4.852,30.79,-3.372)
        a.box(G,4.841,29.991,-3.381,.236,1.649,.388)
        bevel(a,G,4.846,29.038,-3.382,.653,1.096,.637,.231,rz=-4)
        p.motion.append((a.name,(4.731,4.434,8.771),.49))
    else:
        bevel(h,A,0,31.276,.31,9.34,.677,8.149,.228,rz=-4)
        bloom(h,3.86,31.694,-3.386,.781)
        leaf(h,3.972,31.707,-2.969,.669,2.277,-34,G,'marigold')


def toque(p,f):
    b=p.head
    # The puff is pinched inward at two low points. Its wide top falls
    # towards the back, independent of the striped lower band.
    bevel(b,'wash',0,31.259,.189,9.124,1.927,8.727,.237,rz=-8)
    bevel(b,U,0,31.38,.042,9.307,1.569,8.96,.242,rz=-8)
    for n in range(11):
        a=n*2*pi/11
        t=5.227*cos(a)
        y=33.694-.164*t+.197*sin(3*a)
        z=4.459*sin(a)+.637
        bevel(b,'flax' if n%3 else U,t+.732,y,z,4.182,2.813+.516*sin(a+1),
              3.828,.264,rx=18*sin(a),ry=n*31,rz=-16*cos(a)-8)
    bands(b,U,R(32.651,11.482,10.397,2.938,.641,.328),
          R(34.794,12.264,10.077,2.939,.891,.569),
          R(35.918,7.616,7.222,1.928,1.304,.338),rz=-9,pivot=(0,33,.3))
    for k in range(4):
        b.box('wash',-3.087+k*2.236,31.817-.328*k,-4.493,.136,1.32,.147,rz=-8)
    if f.girl:bevel(b,F,-4.216,32.02,-3.083,.709,.632,.671,rz=21)


def leaves(p,f):
    h=p.head
    for x,y,z,v,d,a in [(2.643,31.611,.331,1.569,4.348,-32),
        (3.74,31.17,.131,1.283,3.797,-63),(3.684,30.583,.242,1.528,5.695,-82),
        (4.127,30.49,.44,1.487,4.713,-124),(4.256,30.46,.121,1.598,4.861,-151),
        (3.312,30.691,-.557,1.216,4.043,-56),(3.616,30.62,-.697,1.067,3.834,-108)]:
        leaf(h,x,y,z,v,d,a)
    bevel(h,'seaweed',3.992,30.614,-.249,1.383,1.079,1.446,rz=-9)


def spectacles(p,f):
    h=p.head
    bevel(h,D,0,31.399,.172,9.817,1.551,8.407,.199,rz=5)
    bevel(h,'lock',0,31.927,.03,9.923,.273,8.448,.209,rz=5)
    for s in S:
        x,y,z=2.292*s,31.706+s*.227,-4.304
        bevel(h,B,x,y,z,3.241,3.277,1.376,.203,rz=18)
        h.hoop(G,x,y,z-.602,1.673,.487,.921,n=8)
        h.box('seaglass',x,y,z-1.031,2.34,2.34,.171,rz=7)
        h.box('glass',x-s*.312,y-.34,z-1.126,.914,.394,.119,rz=41)
        h.box('white',x+.531,y+.516,z-1.194,.641,.511,.127,rz=43)
        h.box('flax',x+.282,y+.117,z-1.227,.271,.264,.132,rz=37)
    bevel(h,'marigold',0,31.837,-4.869,1.298,.712,.786,.151,rz=7)


def cap_and_feather(p,f):
    h=p.head
    cap(h,A,30.762,9.244,8.316,3.294,-18)
    bevel(h,F,-.024,31.716,.328,10.032,.783,8.958,.245,rz=-19)
    # Swept half-moon brim. Turn the top edge up on the near side of the cap.
    path=[(-5.874,33.316,-2.456),(-4.906,34.089,-3.746),
          (-3.989,34.626,-4.211),(-2.334,34.407,-4.809),(-.311,32.341,-4.946),
          (2.596,30.294,-4.214),(4.72,29.731,-2.631),(5.911,29.963,-.932),
          (5.843,30.364,1.731),(3.739,30.714,3.836),(.294,31.647,4.807),
          (-3.537,32.486,4.169),(-5.112,32.793,2.416),(-5.652,33.041,.247)]
    for i,here in enumerate(path):
        there=path[(i+1)%len(path)]
        strip(h,A,here,there,1.768,1.891,lap=.407)
    a=h.joint('plume',2.622,31.014,-3.041)
    points=[(2.631,31.107,-3.067),(4.077,32.848,-3.366),(5.951,33.945,-3.571),
            (8.041,34.641,-3.263),(9.787,34.797,-2.789),(11.197,34.052,-2.491),
            (11.832,32.77,-2.277)]
    for i,(q,r) in enumerate(zip(points,points[1:])):
        strip(a,'flax',q,r,1.254 if i else .814,.857,lap=.367)
        a.beam('marigold',(q[0],q[1],q[2]-.47),(r[0],r[1],r[2]-.47),.231,.217)
        x,y,z=q
        leaf(a,x,y,z+.318,1.246,.958+1.313*sin(.582*i),-25-i*12,'flax','wash')
        leaf(a,x,y,z-.112,1.318,1.331+.708*sin(.61*i),-107-12*i,'linen','wash')
    p.motion.append(('plume',(4.31,.71,3.18),.32))


def chart_cap(p,f):
    h=p.head
    bands(h,A,R(30.678,8.651,8.076,1.678),R(31.917,9.234,8.711,1.691),
        R(35.688,12.137,10.418,2.061,.334),R(36.012,12.257,10.532,2.077,.347),
        rz=-8,pivot=(0,31,0))
    bevel(h,G,0,31.359,.037,9.293,.624,8.824,.217,rz=-8)
    bevel(h,'lapis',.764,35.517,-.02,12.196,.433,10.577,.211,rz=-8)
    strip(h,G,(3.327,30.987,-4.297),(5.093,34.831,-5.193),.484,.248)
    for n in range(4):
        h.box('polish',3.262+n*.432,31.377+n*.941,-4.558-n*.211,.392,.193,.151,rz=-23)
    star(h,-1.091,33.991,-5.112,1.281,6)


def headscarf(p,f):
    h=p.head
    bands(h,'lapis',R(30.364,8.757,8.338,1.546),R(31.924,9.266,8.863,1.719),
          R(33.253,8.469,8.694,1.594,.358,.344),R(33.93,5.05,6.413,1.671,.946,.511),
          rz=-7,pivot=(0,30.364,0))
    for i in range(3):
        strip(h,'lap',(-.688-i*.613,33.298,-2.744),(2.942-i*.686,31.417,-4.096),.346,.328)
    bevel(h,'lapis',0,30.746,-.019,9.138,.767,8.364,.223,rz=-7)
    bevel(h,'lap',4.146,28.767,2.783,2.477,1.977,2.437,.26,rz=24)
    a=h.joint('kerchief',4.199,28.573,2.757)
    strip(a,'lapis',(4.411,28.651,2.853),(7.252,27.819,3.089),1.348,1.469)
    strip(a,'lapis',(7.123,27.827,3.097),(8.377,25.947,3.214),1.31,1.412,end=(.376,1.131))
    strip(a,'lapis',(4.832,28.737,3.116),(5.678,25.957,3.237),1.614,1.522)
    strip(a,'lapis',(5.671,25.963,3.227),(7.363,24.226,3.399),1.611,1.514,end=(.414,.918))
    p.motion.append(('kerchief',(4.774,5.946,8.711),.631))


def mantilla(p,f):
    h=p.head
    cap(h,A,31.743,9.479,8.237,2.322,-7,.157)
    bands(h,A,R(24.321,13.18,4.67,1.101,.463,4.471),
              R(27.336,12.907,5.846,1.338,.213,4.055),
              R(31.698,10.83,5.921,1.771,.091,2.993),
              R(33.416,8.164,4.182,1.129,0,1.487),south='wool')
    for s in S:
        for i in range(2):
            x=(5.35+i*.961)*s
            y=28.667-i*2.283
            bevel(h,A,x,y,2.569,2.966,4.132,5.383,.161,rz=s*(23-i*3))
            bevel(h,G,x+s*.936,y-1.874,2.565,3.077,.319,5.472,.171,rz=s*(23-i*3))
        for j in range(4):
            x=s*(.631+j*.921)
            y=33.713-j*j*.171
            bevel(h,G,x,y,-3.277+.024*j,.946,.464,.618,rz=-s*(7+11*j))
            if j%2:
                h.box('ruby',x,y,-3.596,.614,.601,.399,rz=26)
                h.box('rose',x+.082,y+.156,-3.846,.179,.182,.167)
    brass(h,0,33.551,-3.45,.527)


def nightcap(p,f):
    h=p.head
    bands(h,A,R(30.821,8.991,8.376,1.916),R(32.667,9.704,8.857,1.694),
          R(35.871,9.819,8.418,1.719,1.218),R(36.418,7.997,7.1,1.576,1.951),
          rz=-7,pivot=(0,31,0))
    bevel(h,F,0,31.767,.061,9.694,1.136,8.961,.194,rz=-7)
    for i in range(7):
        h.box(G,-3.257+i*1.059,32.129-i*.134,-4.461,.734,.319,.237,rz=-7)
    strip(h,A,(2.844,34.781,.34),(5.258,34.322,.123),3.108,5.939)
    strip(h,A,(5.218,34.356,.147),(8.527,31.387,-.163),3.429,5.993,end=(.871,1.312))
    bevel(h,F,8.429,31.433,-.154,1.47,1.233,1.723,.227,rz=24)
    a=h.joint('fringe',8.616,31.338,-.242)
    bevel(a,G,8.611,30.63,-.264,.484,1.541,.552)
    bevel(a,G,8.59,29.981,-.263,.842,.736,.832,.281)
    for i in range(5):
        bevel(a,G if i%2 else 'marigold',8.61+(i-2)*.451,28.348,-.273+.267*(i%2),
              .62,2.698,1.294,.281,rz=(i-2)*8)
    h.hoop(G,1.237,34.619,-4.328,1.271,.827,.521,n=10,start=208,stop=467)
    star(h,-2.216,33.741,-4.336,.726,-18)
    star(h,5.83,34.566,-2.753,.528,-32)
    p.motion.append(('fringe',(7.139,3.81,5.722),.421))


def comb(p,f):
    h=p.head
    for n in range(3):
        bevel(h,G,3.911+n*.337,30.418+.301*n,-3.432,.439,.632,.446,.21,rz=-23+n*11)


def bonnet(p,f):
    h=p.head
    cap(h,'flax',30.621,10.489,9.078,3.328,-12,1.433)
    for i in range(7):
        bevel(h,U,5.614-i*1.44,32.414+1.068*sin(.521*i),1.046,2.281,
              2.731+.447*sin(i),8.072+.477*sin(i*.479),.143,rz=23-i*9,rx=7)
    bevel(h,'wash',1.142,31.661,.681,10.574,.874,9.241,.195,rz=-12)


def woolcap(p,f):
    h=p.head
    cap(h,A,30.441,9.192,8.021,3.565,-7,.062)
    for i in range(7):
        x=4.416-i*1.356
        bevel(h,'lap' if i%2 else A,x,30.742-x*.117,-3.686,1.353,1.821,1.296,.159,rz=-7)
    bevel(h,A,0,30.817,.063,9.533,1.792,8.014,.205,rz=-7)
    bevel(h,'lap',0,31.567,.059,9.347,.327,8.117,.2,rz=-7)


def summer(p,f):
    h=p.head
    # Separate radial wedges give the woven brim its distinct scalloped
    # edge. The underside has two wicker hoops and a ring of stitching.
    roll=-13
    org=(.737,31.696,.651)
    for j in range(24):
        t=j*15
        for v,ink in ((6.837,'straw'),(8.843,'flax')):
            x=org[0]+v
            y=31.671
            z=org[2]
            h.box(ink,x,y,z,2.343 if v>8 else 2.984,.716,2.82 if v>8 else 2.237,
                  ry=-t,rz=roll,pivot=org)
            h.box('marigold',x,31.194,z,.189,.264,2.397 if v>8 else 1.922,
                  ry=-t,rz=roll,pivot=org)
    bevel(h,'straw',.714,31.719,.659,13.284,.726,13.173,.287,rz=roll)
    cap(h,'flax',31.242,10.989,9.876,3.434,roll,.954)
    bevel(h,'seaweed',.981,32.443,.846,11.037,.81,10.019,.26,rz=roll)
    for n,(x,y,z,r) in enumerate([(3.143,33.932,-4.629,1.071),(5.162,33.251,-3.962,1.062),
                                    (1.315,34.321,-4.831,.853)]):
        bloom(h,x,y,z,r,'flax' if n==2 else 'ruby','marigold' if n==2 else 'berryred')
    leaf(h,3.461,33.441,-3.991,1.373,3.236,-24)
    leaf(h,4.713,32.521,-3.684,1.651,3.794,-58)
    leaf(h,1.264,33.914,-4.369,1.241,2.776,43)


def uniform(p,f):
    h=p.head
    cap(h,A,30.718,9.672,8.411,3.236,-6)
    bevel(h,B,.047,30.957,-.031,9.592,.81,8.717,.196,rz=-6)
    bevel(h,G,0,31.246,-.074,9.704,.292,8.819,.221,rz=-6)
    bevel(h,A,-.273,31.031,-4.317,8.868,.442,3.001,.194,rz=-6,rx=6)
    bevel(h,'lap',-.262,30.791,-4.301,8.751,.159,3.121,.196,rz=-6,rx=6)
    x,y,z=-.487,32.309,-4.327
    h.box(G,x,y,z,.639,.434,.271,rz=-14)
    for s in S:
        h.box(G,x+s*.796,y+.126,z,1.121,.286,.219,rz=s*21)
        h.box(G,x+s*.728,y+.421,z,.917,.219,.244,rz=s*33)
    bevel(h,G,3.651,30.641,-3.934,.311,.837,.484,.212,rz=-11)


def millinery(p,f):
    (toque,rose_comb,leaves,spectacles,cap_and_feather,chart_cap,headscarf,
     mantilla,nightcap,comb,bonnet,rose_comb,woolcap,summer,uniform)[f.job](p,f)
