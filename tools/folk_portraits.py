"""Street costumes. The shapes and motifs are in model units.

The tailor's measurements, seams, poses and swatches are the inputs.
Character illustrations and camera images have no part in generation.
"""
from math import cos,sin,radians
from rig_art import SIDES, tone, vector
from folk_art import HAND as X, S, star, purse, SWATCH
from folk_motion import hold, facing
from folk_city import A,F,K,E,U,G,D,W,L,B,H,Y,flask,feather

# Hair, broad fabric, facing and trim, from the day clothes.
DEEP='131328 262642 393959 555481 8784aa'
INDIGO='1c1c36 2a3057 3e4c80 5e6fa1 9fa0bd'
CLOVER='18251b 34401d 576525 859338 c5c352'
CEDAR='291d22 432527 65392e 884d31 a76942'
PLUM='281422 431e37 672547 8b3559 b56276'
AUBURN='27121c 471e1c 712c1f 9a422a c96d42'
CHALK='745349 b18c76 e2c3a2 f6dec3 fff5dc'
LILAC='2e1d37 402548 5f3364 83477b bc78a5'
VELVET='18191f 22332b 344939 56634c 889164'
GILT='502635 965326 c38837 e5ae4d fad889'
SILK='543736 916849 c99a65 e7c48f fcdda4'
IVORY='70503f a68165 d6b38c ecd8b7 fff3d4'
STEEL='211d29 383345 544d5a 807681 ab9e99'
COLOR=(
    (AUBURN,INDIGO,DEEP),
    ('grey',DEEP,INDIGO),
    ('blond',CEDAR,'belt'),
    ('raven','1e261c 485421 748732 a1af41 d4ce57','moss'),
    (AUBURN,CHALK,INDIGO),
    ('chestnut',PLUM,LILAC),
    ('copper',VELVET,DEEP),
    ('raven',DEEP,'violet'),
    ('raven',VELVET,'sage'),
    ('chestnut','carmine','berry'),
    (AUBURN,CEDAR,INDIGO),
    ('cloud','895844 bc8b64 e7c39e fae1bf fff5dd','325051 90694a d5a66b eccfa4 ffecb1'),
    ('chestnut','1d1b46 2f3263 404e96 6372ba 99a9de',DEEP),
    (AUBURN,'sage','moss'),
    ('raven','ochre',DEEP),
    ('cloud',LILAC,PLUM),
)

def palette(p,i,v):
    # Keep each garment dyeable. The ceremonial color is the first
    # swatch. The three alternate channels are independent per person.
    for mat,colour in zip((K,A,F),COLOR[i]):
        shift,dyes=p.swatches[mat]
        if mat!=K or v<2:
            ref=SWATCH.get(colour,colour)
            dyes=tuple(dict.fromkeys((ref,*dyes[1:],dyes[0])))[:4]
        p.swatches[mat]=(shift,dyes)
    for mat,colour in ((G,GILT),(W,CHALK),(L,IVORY),(D,STEEL),(H,CEDAR)):
        p.rig.skin.color[mat]=tone(colour)
    # Retain clusters of two to five texels on the broad cloth panels.
    # A tight dark seam only below a fold. Skin highlights are reserved
    # for the bridge of the nose, forearm and cheek.
    base=p.rig.skin.sample
    def sample(mat,x,y,w,h):
        if mat not in (A,F,W,L,'skin',K,B,D):return base(mat,x,y,w,h)
        code=p.rig.skin.order[mat]
        cluster=((x//3)*73+(y//2)*25+code*5+3*(y//5+x//2))%37
        if mat=='skin':
            return mat,(3 if y<h*.84 or h<4 else 2)
        c=2
        if y>h*.7 or x>=w*.89:c=1
        if x==0 and w>3 or y==0:c=3
        if y==h-1 and h>=7:c=0 if x>w/2 else 1
        if cluster<4 and c<3:c+=1
        if cluster>34 and c==2:c-=1
        return mat,c
    p.rig.skin.sample=sample

def pivoted(node,tests,move=(0,0,0),scale=(1,1,1),anchor=(0,0,0)):
    for q in node.boxes:
        origin,dims=q['origin'],q['size']
        if not tests(*(t+w/2 for t,w in zip(origin,dims))):continue
        for key in ('origin','pivot'):
            if key in q:q[key]=vector(b+(x-b)*s+d for x,s,b,d in zip(q[key],scale,anchor,move))
        q['size']=vector(w*s for w,s in zip(dims,scale))

def every(x,y,z):return True

def spread(p,i,v):
    # Let weight rest on alternate feet. The thigh still starts within
    # the belt. The ankle and toe can rotate freely under the drapery.
    span=(.42,1.82,2.04,.69,.63,1.33,1.58,.44,.68,1.12,1.55,.44,1.97,1.28,.72,1.36)[i]
    if v>=2:span*=.78
    broad=i in (1,2,6,12)
    long=i in (5,9,10,13,15)
    if broad:
        pivoted(p.body,every,scale=(1.147,1,1.064))
        pivoted(p.trim,every,scale=(1.12,1,1.05))
    for s,suffix in SIDES:
        calf=p.rig.joints['shin_'+suffix]
        boot=p.rig.joints['foot_'+suffix]
        if long:
            for part in (p.legs[s],calf):
                pivoted(part,every,scale=(.828,1,.922),anchor=(s*2.07,0,0))
            pivoted(boot,every,scale=(.926,1,.948),anchor=(s*2.07,0,0))
        p.legs[s].translate(s*(.37 if broad else .124),0,-s*(.34 if i%3 else -.37))
        for name,clip in p.rig.clips.items():
            k=name.split('.')[-1]
            if k in ('sleep','drink','study','lunch','row','cast','round'):continue
            limb='leg_'+suffix
            angle=span*s*(2.13 if k=='walk' else 4.09)
            if limb in clip.tracks and 'rotation' in clip.tracks[limb]:
                for vec in clip.tracks[limb]['rotation'].values():vec[2]=round(vec[2]+angle,5)
            else:clip.rot(limb,{0:(0,0,angle)})
            if boot.name not in clip.tracks:
                clip.rot(boot.name,{0:(0,-s*(9 if broad else 4),-angle)})
        # A cuff with a visible knuckle and four separate finger ridges.
        flesh=B if i in (1,12) or i==2 and s==1 else 'skin'
        for j in range(4):
            p.fore[s].box(flesh,6.25*s+.09*s,11.65+.463*j,-2.21,
                          2.77-.109*abs(j-1.5),.396,.64,rx=-8,rz=s*(1-j))
        p.fore[s].box(flesh,4.789*s,12.75,-2.49,1.09,1.49,1.21,rz=-s*19,rx=13)
        p.arms[s].translate(s*(1.11 if broad else .21 if long else .37),0,0)
    if i in (0,1,3,4,7,8,11,14,15):
        width=(1.239 if i!=1 else 1.27)
        pivoted(p.skirt,every,scale=(width,1.068,1.036),anchor=(0,13,0))

def setpose(p,side,angles):
    arm='right' if side==1 else 'left'
    for name,clip in p.rig.clips.items():
        if name.split('.')[-1] not in ('walk','idle'):continue
        for k,xyz in zip(('arm','fore','grip'),facing(side,angles)):
            joint=k+'_'+arm
            if joint not in clip.tracks or 'rotation' not in clip.tracks[joint]:
                clip.rot(joint,{0:xyz});continue
            values=clip.tracks[joint]['rotation'].values()
            old=tuple(sum(v[j] for v in values)/len(values) for j in range(3))
            for v in values:
                v[:]=vector(x+y-z for x,y,z in zip(xyz,v,old))

def curls(h,x,y,z,n,side,r=1,back=.21):
    for k in range(n):
        a=x+side*.8*sin(k*2.2)
        b=y-r*k*1.329
        c=z+k*back
        h.box(K,a,b,c,r*(2.56-k*.116),r*2.28,r*2.319,
              rx=17*(-1)**k,ry=side*22,rz=side*(29-47*(k%2)))
        h.box(K,a-.346*side,b+.435,c-1.066*r,1.81*r,.993*r,.686*r,rz=-side*(18-k*8))


def inward(p,side):
    setpose(p,side,hold(-14,75,6,reach=38,out=32,swing=18,roll=-13))

def tuck(p,side,arm=23):
    setpose(p,side,hold(arm,69,-4,out=9,reach=28,swing=16,turn=8))

def smile(p,wide=False):
    a=p.mouth
    a.boxes.clear()
    w=2.44 if wide else 2.21
    a.box('lip',0,25.46,-4.357,w,1.16 if wide else .872,.266)
    a.box('ink',0,25.52,-4.494,w-.255,.809 if wide else .568,.159)
    a.box(W,.033,25.798,-4.615,w-.291,.35,.167)
    a.box('blossom',-.084,25.12 if wide else 25.219,-4.577,w*.563,.284,.179)
    for s in S:
        a.box('lip',s*(w/2-.111),25.718,-4.376,.514,.678,.31,rz=-s*21)
        p.face.box('skin',s*2.49,26.182,-4.278,.734,.182,.154,rz=s*5)

def eyelids(p):
    # Smile high with crinkled lids. During speech the lids rise so
    # the eyes still answer the listener.
    plate=p.head.joint('laugh',0,27.5,-4.23)
    for s in S:
        plate.box('skin',1.91*s,27.56,-5.04,2.97,2.02,.264)
        for end in S:
            plate.box('ink',1.93*s+.529*end,27.698,-5.26,1.209,.336,.346,rz=-end*22)
    for name,c in p.rig.clips.items():
        if name.endswith(('.talk','.greet','.sleep')):
            c.move(plate,{0:(0,-.73,2.21)})

def tuck_pins(a,x,y,z,mat,w=1):
    for j in range(3):
        a.box(mat,x+(j-1)*.746*w,y+(j==1)*.192*w,z,.521*w,.582*w,.365,rz=45)

def fold(p,mat,y,trim=G,both=True):
    # Seven overlapping radial gores falling to uneven lengths. Leave
    # the front panel and its embroidery free of the side pleats.
    for s in S:
        for j in range(4):
            h=13.18-y+(.47,-.11,-.67,.24)[j]
            x=s*(3.75+(j!=0)*.67)
            z=-2.38+j*1.827
            q=p.skirt
            q.box(mat if j!=2 or both else F,x,13.01-h/2,z,2.162,h,2.55,
                  ry=-s*(21-j*12),rz=s*(16-j*2))
            if trim:
                q.box(trim,x+s*.111*h,13.311-h,z,2.23,.64,2.67,ry=-s*(19-j*12),rz=s*9)

def desk(p,v):
    a=p.grip[1]
    a.boxes.clear()
    # Readily visible gutter, two curved page blocks and gilt corners.
    for s in S:
        a.box(F,X+s*2.51,Y+2.14,-1.664,5.44,4.68,.83,ry=-s*26)
        for j in range(3):
            x=(2.299-.099*j)*s
            a.box(L if j!=2 else W,X+x,Y+2.21+j*.11,-1.008+.509*j,5.11,4.35,.639,
                  ry=-s*(24+j*3),rx=-3+j)
        for j in range(4):
            a.box(B,X+1.93*s,Y+2.21+j*.44,.78,2.114,.177,.135,ry=-s*26)
        if s<0:
            a.hoop(G,X-2.41,Y+2.52,-2.276,1.09,.272,.767,8)
            tuck_pins(a,X-2.43,Y+2.5,-2.48,G,.69)
        for y in (Y+.302,Y+4.11):
            a.box(G,X+s*4.682,y,-.554,.738,1,1.092,ry=-s*26)
    a.box(B,X,Y+2.119,-2.96,1.011,4.89,.993)
    a.box('carmine',X+.41,Y+1.088,-1.45,.59,5.17,.261,rz=4)
    p.grip[-1].translate(0,-.268,-.28)
    for j in range(4):
        a.box(G,X+2.546+1.163*cos(j*1.57),Y+2.217+1.163*sin(j*1.57),-2.45,
              .667,.719,.557,rz=45)
    a.hoop(G,X+2.548,Y+2.221,-2.525,.952,.384,.535,8)
    a.box(G,X+2.538,Y+2.233,-2.661,.573,.649,.439,rz=45)
    p.body.box(G,0,19.874,-4.619,2.717,2.863,.442,rz=45)
    p.body.box(A,0,19.874,-4.859,2.212,2.306,.434,rz=45)
    for j in range(3):
        p.body.box(G,(j-1)*.667,20.127,-5.151,.279,1.281,.311)
    p.body.box(G,0,19.641,-5.16,1.471,.282,.32)
    setpose(p,1,hold(21,68,-24,out=19,reach=14,turn=-21))
    setpose(p,-1,hold(32,75,-16,out=23,roll=-12,turn=9))
    smile(p)
    fold(p,F,3.32,None)
    for s in S:
        p.arms[s].box(A,s*X,21.19,.1,5.21,3.79,5.43,rz=s*17)
        p.arms[s].box(G,s*X,19.895,-.651,5.259,.39,5.3,rz=s*17)
        p.fore[s].box(W,s*X,15.63,0,4.61,3.71,4.81,rx=-11)
    a=p.skirt
    for j in range(2):
        a.box(L,-4.68+j*1.121,10.938+j*.588,-3.711,1.137,5.48,1.17,rz=-21)
        a.box(B,-4.741+j*1.121,11.152+j*.588,-3.711,1.351,.742,1.368,rz=-21)
    tuck_pins(a,0,8.99,-4.924,G,1.21)
    if v==1:
        h=p.head
        h.box(A,5.77,27.771,2.81,4.27,2.06,1.648,rz=-18)
        h.box(F,5.02,25.682,2.23,2.22,4.624,1.421,rz=38)
        h.box(G,4.31,27.46,2.33,1.61,1.44,1.997,rz=-15)
        curls(p.hair,-4.297,29.4,-2.821,3,-1,.921)

def mantle(p,v):
    p.body.box(B,0,13.884,-3.654,9.16,2.381,1.561)
    p.body.box(G,.6,14.001,-4.521,3.411,2.681,.624)
    p.body.box(B,.6,14.001,-4.866,2.233,1.665,.311)
    p.rig.skin.color[W]=tone('6f4a3d a77457 d6a982 eac6a3 f3ddbb')
    if v==0:
        q=p.rig.joints['knot']
        q.translate(-.46,.217,-1.287)
    for s in S:
        a=p.arms[s]
        for j in range(3):
            p.body.box(W,s*(3.594+j*1.262),23.263-.17*j,-2.921,3.099,3.672,4.121,rx=13,rz=-s*(11+j*8))
            p.trim.box(G,s*(1.922+j*.551),17.141+j*1.51,-4.762,1.124,.621,.464,rz=s*(22-j*17))
        for j in range(5):
            x=s*(3.641+1.367*j)
            y=23.228-.43*j+.39*(j%2)
            a.box(L,x,y,-.496,3.015,3.611,7.911-j*.361,rx=8,rz=-s*(11+j*7))
            a.box(W,x-.367*s,y+.663,-2.132,2.431,2.618,5.38-j*.255,rx=12,rz=s*(23+j))
            a.box(W,x+.21*s,y-.61*(j%3),-4.163,2.966-j*.14,3.327,2.693,rx=22,rz=22-j*21)
        for j in range(3):
            x=(3.55+j*1.14)*s
            a=p.cape
            a.box(A,x,12.752-j*.132,4.537-j*1.434,3.038,18.34-j*.823,3.066,rz=s*(10+j*4))
            a.box(G,x+s*(1.48+j*.464),4.399+j*.121,4.537-j*1.434,3.133,.962,3.105,rz=s*8)
        p.legs[s].box(B,s*2.09,5.446,0,4.451,1.98,4.58)
    if not v:
        for s in S:
            for j in range(3):
                p.head.box(K,(s*1.37+j*s*.73),24.254+j*.109,-4.504,2.18,3.416-j*.47,
                           2.65,rx=-12,rz=-s*(17+j*6))
            p.head.box(W,s*1.64,25.84,-5.603,3.56,.977,1.49,rz=-s*16)
            p.face.box(K,s*2.05,29.174,-4.844,2.884,.821,.922,rz=s*13)
        p.head.box(K,-1.41,31.85,-3.611,5.183,1.547,3.471,rz=-7)
    a=p.grip[1]
    a.boxes.clear()
    a.box(H,X,Y-1.377,-1.331,1.17,29.112,1.17)
    for t in (-15.171,-8.91,5.54,12.294):
        a.box(G,X,Y+t,-1.33,1.763,1.031,1.782)
    # The same three-bit ward as the seal at his hip.
    for s in S:
        for j in S:
            a.box(G,X+s*2.66,Y+16.035+j*1.299,-1.301,1.112,2.388,2.274)
            a.box(G,X+s*1.258,Y+16.035+j*2.556,-1.301,2.006,1.022,2.115)
        a.box(G,X+s*3.011,Y-12.419,-1.298,3.775,1.389,1.654)
    for j in S:
        a.box(G,X,Y+16.035+j*3.126,-1.301,2.727,1.559,2.342)
    a.box(G,X+2.496,Y-13.696,-1.298,1.689,3.18,1.86)
    a.box(G,X+1.894,Y-14.968,-1.298,2.501,1.16,2.02)
    a.box(G,X,Y+14.361,-1.273,1,2.77,1.111)
    a.box(G,X,Y+15.381,-1.273,2.54,.862,1.231)
    a.box(F,X+2.84,Y+4.774,-.314,5.73,7.98,.712,rz=-8)
    a.box(F,X+2.961,Y+1.528,-.453,5.159,3.498,.649,rz=-13)
    for j in S:
        a.box(G,X+2.798+2.505*j,Y+4.822-.388*j,-.811,.475,8.092,.415,rz=-8)
    star(a,X+2.72,Y+4.906,-.819,G,1.04)
    setpose(p,1,hold(19,71,-5,out=36,roll=-1,turn=-8))
    setpose(p,-1,hold(-6,27,-29,out=14,roll=-24))


def forge(p,v):
    for s in S:
        a=p.arms[s]
        a.box('skin',X*s,18.92,-.353,5.552,5.7,5.601,rx=8)
        a.box(L,X*s,21.391,.229,6.39,2.841,6.431,rz=23*s)
        a.box(W,X*s,20.269,.072,6.518,1.763,6.598,rz=19*s)
        q=p.fore[s]
        pivoted(q,every,scale=(1.152,1,1.169),anchor=(X*s,0,0))
        q.box(B,X*s,14.46,-.112,5.43,1.43,5.288,rx=5)
        q.box(F,X*s,15.597,-.113,5.531,1.098,5.362,rx=5)
        p.legs[s].box(B,s*2.27,7.199,-.212,4.55,4.322,4.87)
    a=p.skirt
    pivoted(a,every,scale=(1.128,1,1.059))
    a.hoop(D,1.973,12.531,-5.047,1.29,.663,.816,n=8)
    for s in S:
        a.beam(D,(1.97,11.41,-5.096),(2+s*.831,5.487,-5.092),.524,.617)
    if v==0:
        smile(p)
        p.mouth.translate(.161,.739,-1.652)
        for s in S:
            p.head.box(K,s*3.47,25.793,-3.051,1.918,3.851,2.989,rx=-11,rz=4*s)
            for j in range(2):
                a=p.arms[1]
                a.box(B,X+2.755,18.74,-.505+s*.44, .34,1.428,.416,rx=40*s)
        p.head.box(K,.76,33.178,2.323,5.788,4.197,5.39,rz=-12)
    setpose(p,1,hold(46,96,52,out=38,roll=-24,turn=25))
    setpose(p,-1,hold(-21,77,4,out=49,reach=41,swing=51))
    a=p.grip[1]
    for s in S:
        a.box('brass',X+s*2.48,Y+8.65,-2.994,.29,1.168,1.128,rz=s*11,rx=35)
        a.box('ink',X,Y+8.56,-1.13+s*3.305,5.38,4.987,.682)

def violet(a,x,y,z,n,step=.334):
    for j in range(n):
        xx=x+j*step
        yy=y-1.306*j
        zz=z-.241*j
        a.box('moss',xx,yy,zz,.413,1.771,.404,rz=-step*29)
        for s in S:
            a.box('gem' if j+2<n else 'sage',xx+s*.771,yy-.317,zz+.146,
                  1.162-j*.054,1.48,1.12,rz=37*s)
        a.box('mulberry',xx,yy-.911,zz-.431,.811,.964,.782,rz=j*34)

def herb(p,v):
    h=p.head
    h.box(A,2.416,31.417,1.334,8.445,3.171,10.629,rx=-13,rz=19)
    for j in range(5):
        h.box('sage',5.124-j*1.692,31.171+j*.47,-3.767,1.131,4.029,2.244,rz=-29,rx=-19)
    for s in S:
        curls(p.hair,4.398*s,29.34,-2.374,3,s,.93)
        a=p.skirt
        for j in range(3):
            a.box(A if j!=1 else F,s*(3.671+j*.812),9.489,-1.47+j*1.537,2.143,8.486-j*.717,3.087,rz=s*21)
            a.box(G,s*(5.129+j*.625),5.571+j*.252,-1.472+j*1.543,2.234,.533,3.141,rz=s*21)
        a=p.fore[s]
        a.box(W,X*s,16.177,.063,5.349,3.697,5.32,rz=s*8)
        a.box(L,X*s,14.814,.037,5.516,1.427,5.391,rz=-s*7)
    violet(h.rig.joints['sprig'],5.403,28.87,-3.254,6)
    a=p.pack
    violet(a,5.941,15.8,1.619,7,.477)
    violet(a,6.59,14.512,.945,6,.55)
    for j in range(4):
        a.box('sage',5.97+j*.91,14.93-.438*j,1.181-j*.43,1.7,3.581,1.448,rz=36+j*6)
        h.box(G,4.81-j*1.907,31.292+j*.381,-4.712,.679,2.761,.58,rz=21)
    a=p.grip[1]
    a.box('mist',X+.34,Y+7.44,-.31,1.673,2.043,1.777,rz=-17)
    a.box('mist',X+.11,Y+6.04,-.316,1.274,4.357,1.279,rz=-17)
    violet(p.grip[-1],-X+.797,Y+5.764,-2.171,3,.278)
    # The leaf and stem lean in from above the left elbow while the
    # opposing hand props the bowl. Rotate from the shoulder first.
    setpose(p,1,hold(18,44,-6,out=0,reach=39,swing=14,turn=5))
    setpose(p,-1,hold(74,59,-6,out=13,reach=-50,roll=11,turn=9))
    pivoted(p.grip[-1],every,scale=(.853,1.111,.843),anchor=(-X,Y,-1.1))
    for s in S:
        a=p.skirt
        a.box(L,s*2.35,4.81,-.78,4.91,5.14,5.8,rz=s*13)
        a.box(W,s*2.42,2.821,-.81,5.043,1.31,5.996,rz=s*8)
    p.skirt.box(B,0,13.27,-3.149,7.483,1.414,1.829)
    for j in range(4):
        p.skirt.box(G,2.51-j*1.163,13.19,-4.133,.417,.749,.574,rz=15)
    h.box(G,4.611,25.331,-3.564,1.228,1.688,1.241,rz=-9)

def loaves(p,v):
    a=p.rig.joints['loaves']
    pivoted(a,lambda x,y,z:y>18.5,move=(0,.743,0),scale=(1,1.117,1),anchor=(0,18,0))
    for j in range(3):
        p.head.box(W,2.724+j*.938,31.264,.759+j,2.893,5.721,8.526,rz=21-j*8)
    p.head.box(W,1.118,33.111,1.044,8.671,3.672,8.294,rz=11)
    p.head.box(W,3.112,31.746,-3.714,3.271,3.913,2.476,rz=32)
    for j in range(9):
        x=(j-4)*1.288
        a.box('straw' if j%2 else H,x,17.617,-11.438+.05*x*x,1.015,.932,.913,ry=x*4)
        for k in range(3):
            a.box('wood' if (k+j)%2 else 'brass',x,14.151+k*1.009,-11.143+.036*x*x,
                  1.213,.893,.684,ry=x*3)
    for s in S:
        a.box(G,s*3.861,17.331,-10.76,.66,2.58,1.013)
        p.head.box(A,4.22*s,30.862,1.318,3.002,4.871,6.145,rz=s*24)
        p.arms[s].box(A,X*s,20.117,.166,5.91,5.539,6.319,rx=12,rz=s*8)
        setpose(p,s,hold(36,21,-4,reach=4,out=5))
    a.translate(-.32,-1.363,-.221)
    if v==1:
        curls(p.hair,-3.636,29.314,-3.426,3,-1,.76)
        curls(p.hair,3.123,29.072,-3.016,3,1,.73)
        curls(p.hair,4.76,26.277,4.819,8,1,1.04)
    fold(p,'chestnut',3.47,None)
    p.skirt.box(L,0,8.207,-4.048,8.305,9.346,.632)
    p.skirt.box(G,0,3.871,-4.028,8.35,.482,.74)
    smile(p)
    if v<2:eyelids(p)

def scissors(p,v):
    if v==0:
        p.head.box(K,-.086,23.682,-4.21,2.182,.841,.651,rz=-3)
        for s in S:curls(p.hair,s*4.47,31.661,-1.656,3,s,.938,1.755)
        p.head.box(G,-5.104,26.279,-2.481,.263,4.778,.296,rz=9)
    a=p.skirt
    for j in range(3):
        z=-.257+j*1.288
        a.box(A if j!=1 else F,-4.296,9.147,z,3.447,11.008+j*.69,1.947,rz=-16)
        a.box(G,-5.488,4.321-j*.361,z,3.642,.498,2.005,rz=19)
    a=p.pack
    pivoted(a,every,move=(-3.393,-2.572,0))
    for j in range(2):
        x=-7.884-j*1.853
        y=9.556-j*1.797
        a.box(F if j==0 else U,x,y,4.224,3.151,13.28,3.352,rz=j*11)
        a.box(G,x-.985*j,y+6.217,4.224,3.227,.829,3.448,rz=j*11)
    a=p.grip[1]
    a.boxes.clear()
    a.box('berry',X,Y-.381,-1.187,4.993,2.613,4.01)
    for j in range(4):
        a.box('silver',X+j*.918-1.219,Y+1.612,-2.628,.151,2.79,.216,rz=34-21*j)
        a.box('gold' if j%2 else 'blossom',X+j*1.339-1.872,Y+2.989,-2.628,.571,.59,.61,rz=45)
    setpose(p,1,hold(-12,62,9,out=41,reach=48,swing=25))
    setpose(p,-1,hold(33,79,6,out=24,roll=-11,turn=2))
    pivoted(p.skirt,lambda x,y,z: x>-.24 and y<11.81,scale=(.916,.752,1),anchor=(0,12,0))

def wharf(p,v):
    if v!=0:return
    # A knitted cap, salt-grey oilskins with the rope draped over
    # one shoulder. Keep the other three maritime outfits distinct.
    p.rig.skin.color['sea']=tone(INDIGO)
    p.swatches[A]=(4,('2b242c 413a39 5c574c 877761 bda785',*p.swatches[A][1][1:]))
    p.body.box(A,0,15.736,-4.93,8.647,5.948,1.061)
    p.body.box(H,0,13.769,-5.482,9.228,.836,.966,rz=-3)
    p.head.box('lip',0,25.277,-6.316,2.761,1.133,.992)
    p.head.box('ink',0,25.43,-6.696,2.938,1.064,.645)
    p.head.box(W,0,25.611,-6.972,2.587,.423,.389)
    h=p.head
    pivoted(h,lambda x,y,z:y>=31,scale=(.862,1,.878))
    for j in range(8):
        x=(j-3.5)*1.197
        h.box(F,x+.16,31.757,-5.461+.101*x*x,1.076,2.15,.882,rz=4,ry=-x*6)
    for s in S:
        h.box(K,s*1.849,24.277,-4.415,4.151,4.339,2.951,rx=-13,rz=s*12)
        h.box(K,s*2.06,25.61,-5.659,4.332,1.453,1.866,rz=-s*16)
        h.box(K,s*2.248,29.342,-4.711,2.918,.97,.958,rz=s*9)
        h.box('lip',s*1.426,25.141,-6.283,.964,.489,.513,rz=s*27)
        a=p.body
        a.box('carmine',s*2.079,22.162,-2.664,5.943,2.083,3.11,rz=s*19)
        p.skirt.box(A,s*2.756,8.151,-4.928,5.72,9.668,1.91,rz=-s*4)
        for j in range(7):
            p.skirt.box(D,s*(.832+j*31%6*.761),4.619+j*13%5*.588,-5.953,1.13,.798,.337)
    a=p.rig.joints['cod']
    pivoted(a,every,scale=(1.191,1.384,1.135),anchor=(-X,Y,-1.191))
    for j in range(4):
        a.box(W if j==0 else 'mist',-X+.72,-.972*j+5.314,-3.239,2.448,.733,.812,rz=14)
    a=p.rig.joints['carried_net']
    pivoted(a,every,move=(-1,-2,0))
    setpose(p,-1,hold(71,73,-4,out=35,roll=11,turn=6))
    setpose(p,1,hold(5,40,-3,out=27,roll=13,turn=-18))

def books(p,v):
    fold(p,W,2.01,None)
    if v!=2:
        for s in S:
            curls(p.hair,s*5.058,29.026,-1.024,4,s,1.076)
            p.body.box(L,s*1.711,22.03,-3.687,4.848,2.66,1.828,rz=s*18)
        pivoted(p.head,lambda x,y,z:y>31.74,move=(1.655,.19,1.821))
        p.rig.joints['tassel'].translate(1.826,.651,.634)
    a=p.skirt
    for s in S:
        a.box(W,s*1.415,8.274,-4.146,3.796,9.623,1.374,rz=s*6)
        a.box(F,s*3.599,8.276,-4.778,2.236,10.072,.947,rz=s*6)
    p.rig.joints['armillary'].translate(0,-.234,-1.831)
    pivoted(p.grip[1],every,scale=(1.198,1.049,1.089),anchor=(X,Y,-1.12))
    p.skirt.box(W,0,7.511,-4.491,3.726,9.871,1.122)
    setpose(p,1,hold(22,48,-1,out=16,reach=15,swing=5,turn=17))
    setpose(p,-1,hold(44,71,-11,out=21,roll=1))


def banker(p,v):
    a=p.head
    for j in range(6):
        a.box('sage' if j%3 else A,4.63+j*1.31,33.27+2*j-.51*j*j,-4.432,1.777,3.866,1.467,rz=36-j*14)
    if v!=2:
        curls(p.hair,5.049,27.149,2.706,4,1,1.181)
        curls(p.hair,-4.459,28.916,-2.217,3,-1,.807)
    for s in S:
        a=p.arms[s]
        for j in range(5):
            x=X*s+(j-2)*.78
            a.box(G,x,20.618+abs(j-2)*.263,-2.851,.539,1.07,.652,rz=-49*(j%2*2-1))
        p.fore[s].box(W,X*s,14.728,-.29,4.971,1.777,5.117,rx=7)
        a=p.skirt
        for j in range(3):
            tuck_pins(a,s*(1.879+j*1.037),6.866+j*.617,-4.17,G,.897)
    fold(p,A,4.48)
    p.skirt.box(L,0,9.138,-4.132,3.31,7.528,.657)
    p.skirt.box(G,0,5.474,-4.32,3.71,.615,.714)
    a=p.rig.joints['shilling']
    a.translate(0,1.749,0)
    a.box(G,-X,Y+4.531,-1.61,3.237,2.793,.869,rz=45)
    for j in range(3):
        a.box('brass',-X+(j-1)*.674,Y+4.663,-2.184,.361,1.347,.413)
    for s in S:
        for j in range(3):
            p.skirt.box(G,s*(1.174+j*1.097),5.217+j*.051,-4.88,1.101,.611,.543,rz=24*(-1)**j)
    tuck(p,1,21)
    setpose(p,-1,hold(51,88,-6,out=24,turn=25))

def herald(p,v):
    a=p.head
    smile(p,True)
    if v==0:eyelids(p)
    # Wreath crosses the fringe so the gold remains visible from the stands.
    a.beam(G,(5.037,28.4,-4.59),(1.81,32.521,-5.2),.545,.578)
    for j in range(4):
        a.box(G,4.683-j*.828,29.091+j*.997,-5.03,.966,2.016,.746,rz=-45+j%2*47)
    a=p.skirt
    pivoted(a,every,move=(-1.606,1.031,-.237),scale=(.941,.92,1),anchor=(0,12,0))
    for s in S:
        a=p.legs[s]
        pivoted(a,lambda x,y,z:y>6.81,scale=(1.208,1,1.169),anchor=(2.09*s,7.7,0))
        for j in range(4):
            q=p.cape
            x=s*(3.63+j*1.138)
            z=3.861-j*1.343
            q.box(A,x,13.11,z,2.528,17.124-j*.469,2.035,rz=s*(12+2*j))
            q.box(G,x+s*1.987,5.447+j*.375,z,2.479,1.518,2.049,rz=s*16)
    p.grip[1].boxes.clear()
    p.fore[1].box(L,X,15.58,-.128,4.693,2.557,4.756)
    for j in range(4):
        p.fore[1].box('skin',X+j*.811-1.28,10.341,-.953,.683,3.431-.223*abs(j-1),1.224,
                      rx=-11,rz=6-j*4)
    setpose(p,1,hold(7,13,5,out=89,reach=7))
    setpose(p,-1,hold(67,91,14,out=31,reach=16,turn=-53))

def artisan(p,v):
    a=p.head
    if v!=2:curls(p.hair,-4.334,30.361,-3.134,4,-1,.836)
    for j in range(3):
        a.box(F,3.291,31.214+j*.924,-2.38+j,4.172-j*.277,1.987,4.671,rz=16,rx=5)
        a.box(G,4.611-j*.984,30.723+j*.939,-4.581+j*.616,.871,.828,.631,rz=37)
    p.pack.translate(4.17,-.511,.961)
    if v==1:
        curls(p.hair,-4.692,30.721,-3.731,4,-1,.853,1.417)
    pivoted(p.skirt,lambda x,y,z: x<-.9 and z< -4.116,move=(0,-.702,-.926))
    for j in range(3):
        p.skirt.box(F,5.422+j*.828,10.021,-2.834+j*1.218,1.42,6.57-j*.361,1.413,rz=22)
    for s in S:
        a=p.arms[s]
        a.box(L,X*s,19.539,.247,4.391,5.57,4.947,rz=s*5)
        a.box(W,X*s,17.718,.126,4.681,1.657,5.251,rz=11*s)
    p.grip[1].boxes.clear()
    a=p.grip[1]
    a.box('wood',X,Y+3.365,-1.04,1.237,14.129,1.214)
    a.box('mist',X,Y+9.713,-1.04,4.324,4.339,5.584)
    for s in S:
        a.box('silver',X,Y+9.713,-1.04+s*2.62,4.617,4.713,1.11)
    a.box(D,X,Y+7.529,-1.04,1.818,1.863,1.798)
    setpose(p,1,hold(3,21,-166,out=25,roll=8,turn=-17))
    inward(p,-1)

def falling_cuffs(p):
    # A hanging cope is attached below each elbow. Swing it in the
    # opposite direction from the arm so the lower edge stays down.
    from folk_motion import matrix,product
    from math import asin,atan2,degrees
    def sample(track,t):
        keys=sorted((float(k),v) for k,v in track.items())
        for (a,x),(b,y) in zip(keys,keys[1:]):
            if t<=b:
                u=max(0,(t-a)/(b-a))
                return tuple(m+(n-m)*u for m,n in zip(x,y))
        return keys[-1][1]
    for s,side in SIDES:
        upper=p.arms[s]
        upper.boxes[:]=[q for q in upper.boxes if q['origin'][1]+q['size'][1]*.5>14.1]
        x=s*X
        curtain=upper.joint('drape_'+side,x,16.827,.763)
        # Two folds taper towards the hand and a second seam runs back
        # to the shoulder. From below the lining is darker than the hem.
        for k in range(3):
            x1=x+s*(k-1)*1.34
            length=7.71+k*.775
            corner=1.68+.257*k
            curtain.box(A,x1,16.827-length*.5,corner,1.912,length,4.177,rz=s*(k-1)*5)
            curtain.box(F,x1,16.7-length*.5,corner-1.97,1.591,length-.84,.423,rz=s*(k-1)*5)
            curtain.box(G,x1+s*(k-1)*.34,17.237-length,corner,2.029,.612,4.32,rz=s*11)
            curtain.box(W,x1+s*(k-1)*.34,17.706-length,corner-2.107,1.976,.339,.417,rz=s*11)
        for name,clip in p.rig.clips.items():
            if name.endswith('sleep'):
                clip.rot(curtain,{0:(-7,s*17,-s*5)})
                continue
            track=clip.tracks.get('arm_'+side,{}).get('rotation')
            if not track:continue
            pose={}
            for fraction in [j/24 for j in range(25)]:
                time=fraction*clip.seconds
                a=sample(track,time)
                tilt=sample(track,max(0,time-.099))[0]-a[0]
                local=(2+.23*tilt+2.8*sin((fraction*2+s*.237)*3.14159),0,s*4.86)
                m=product(list(zip(*matrix(a))),matrix(local))
                angles=[degrees(t) for t in (atan2(m[2][1],m[2][2]),asin(max(-1,min(1,-m[2][0]))),atan2(m[1][0],m[0][0]))]
                if pose:
                    before=list(pose.values())[-1]
                    angles=[prev+(cur-prev+180)%360-180 for prev,cur in zip(before,angles)]
                pose[fraction]=angles
            clip.rot(curtain,pose)

def incense(p,v):
    fold(p,A,1.534)
    h=p.head
    if v==0:
        for s in S:
            h.box(W,s*1.347,23.729,-4.674,4.537,4.291,3.42,rx=13,rz=-s*11)
            h.box(W,s*.877,21.824,-5.656,2.756,3.57,2.936,rx=6,rz=-s*18)
            h.box(K,s*1.43,25.891,-6.077,3.688,1.299,1.653,rz=-s*13)
            h.box(K,s*1.837,29.344,-4.611,3.237,.806,.968,rz=-s*11)
    for s in S:
        a=p.skirt
        a.box(F,s*1.142,7.276,-3.822,1.829,11.612,1.683,rz=s*5)
        a.box(L,s*2.961,17.262,-4.844,3.716,9.152,.744,rz=s*7)
        a.box(G,s*4.675,17.121,-5.192,.493,9.35,.516,rz=s*7)
        p.fore[s].box(A,s*X,15.237,.698,5.871,4.689,6.613,rx=6)
    a=p.body
    a.box(L,0,17.772,-4.558,4.083,5.364,1.542)
    a.hoop(G,0,17.986,-5.512,1.179,.483,.816,8)
    a.box('ochre',0,17.917,-5.723,1.671,1.463,.538,rz=34)
    setpose(p,1,hold(28,64,-11,out=25,reach=-6))
    setpose(p,-1,hold(65,59,-2,out=11,reach=-58,turn=-7))
    falling_cuffs(p)
    # A long chain hung outside the sleeve. Taper the waist beneath
    # the embroidered stole so the central key-light catches the bird.
    pivoted(p.rig.joints['censer'],every,move=(-.536,-.24,-.61),
            scale=(.89,1.14,.95),anchor=(-X,Y,-1.71))
    p.rig.joints['lit_embers'].translate(-.536,-1.52,-.61)
    for j in range(4):
        p.grip[-1].box(G,-X-.144*j,Y-.197-.89*j,-2.14,.621,.991,.58,rz=-9)
    for s in S:
        p.skirt.box(W,s*.877,8.48,-3.83,1.857,8.771,.787,rz=s*2)
        for j in range(4):
            t=p.fore[s]
            t.box(G,s*(X+.18),14.78+j*.501,2.37+j*.394,5.826,.589,.571,rx=12)
    for j in range(8):
        a.box(G,0,19.35,-5.87,.383,.862,.566,rz=45*j,pivot=(0,17.917,-5.723))
    for j in range(4):
        p.fore[-1].box('skin',-X+1.153-.731*j,10.492,-1.172,
                       .664,3.164-.327*abs(j-1),1.209,rx=-21)

def gate(p,v):
    h=p.head
    a=p.rig.joints['crest']
    a.boxes.clear()
    for j in range(8):
        x=j*1.103
        y=36.52+j*2.267-j*j*.59
        z=1.74+.29*j
        a.box(A,x,y,z,2.938-.183*j,2.618-.073*j,3.085-.161*j,rz=38-j*8)
        a.box(F,x+.314,y-.846,z-.812,2.366-.126*j,2.484-.079*j,1.379,rz=34-j*6)
    if v%2:
        for j in range(7):
            h.box(K,5.294+.167*j+.44*(-1)**j,26.571-j*1.553,-2.93-.725*j,
                  2.741-j*.088,2.66-j*.093,2.629-.08*j,rx=-19,rz=29*(-1)**j)
        h.box(G,6.213,16.914,-7.347,2.283,1.199,1.991,rz=23)
        h.box(K,6.213,16.055,-7.088,1.673,1.64,1.41,rz=-26)
    for s in S:
        a=p.arms[s]
        a.box(D,X*s,22.691,-.309,6.677,2.862,7.343,rz=-s*22)
        a.box('mist',X*s,23.29,-.384,5.137,2.381,7.394,rz=-s*22)
        a.box('silver',X*s,21.292,-.34,6.958,.484,7.497,rz=-s*22)
        a=p.skirt
        for j in range(4):
            x=(2.933+j*.726)*s
            for k in range(4):
                a.box(D if j%2 else 'mist',x+s*(.126*k),12.58-k*1.244,-4.081+.807*j,
                      .984,1.517,.924,rz=s*8,ry=-s*21)
        a.box(A,s*4.441,8.314,1.023,4.01,9.671,4.89,rz=s*15)
    p.skirt.box(L,0,4.564,-4.919,5.426,1.481,.719)
    for s in S:p.skirt.box(L,s*2.14,5.756,-4.959,1.144,2.327,.637)
    a=p.grip[1]
    pivoted(a,lambda x,y,z:y>Y+12,scale=(.888,1.047,.931),anchor=(X,Y+15,-1.41))
    a.box(D,X-3.271,Y+15.637,-1.487,2.696,1.354,1.538,rz=-16)
    a.box('silver',X-4.847,Y+15.306,-1.48,1.61,.937,.961,rz=-15)
    # A palm and four folded fingers surrounding the ferrule. This
    # child is part of the glove, never part of the damaging blade.
    palm=a.joint('gauntlet_hold',X,Y,-1.36)
    palm.box(B,X+.39,Y,-.493,3.441,3.354,2.53,rx=-4)
    for j in range(4):
        palm.box(B,X+.38,Y-1.221+.823*j,-2.05,2.875,.786,1.164,ry=-8)
        palm.box('wood',X+.38,Y-1.182+.823*j,-2.652,1.782,.531,.271,ry=-8)
    palm.box(B,X-1.103,Y+.439,-1.635,1.048,2.293,1.627,rz=12)
    setpose(p,1,hold(14,56,0,out=43,reach=-34,roll=-3,turn=-43))
    setpose(p,-1,hold(-17,62,5,out=39,reach=43,swing=58))


def swept(p,v):
    for s in S:
        a=p.skirt
        a.box(A,s*4.438,11.018,-1.631,2.438,7.121,3.736,rz=s*9)
        a.box(A,s*4.292,10.847,.967,3.941,7.314,3.317,rz=s*12)
        p.body.box('carmine',s*1.267,21.662,-3.317,3.627,1.567,1.439,rz=s*26)
    a=p.body
    a.box('carmine',-.288,19.094,-4.101,1.559,4.899,.773,rz=-9)
    if v==0:curls(p.hair,-4.127,29.384,-3.072,2,-1,.73)
    a=p.grip[-1]
    for j in range(11):
        x=(j-5)*.616
        a.box('wood' if j%3 else H,-X+x,Y-12.493,-2.13+(j%3)*.553,
              .922,7.298-j%2,1.231,rx=-17+j*3,rz=x*9)
    for j in range(3):
        a.box('straw',-X,Y-7.926-j*.474,-1.22,4.313+j*.713,.489,4.114+j*.61,rz=3-j*6)
    for j in range(4):
        h=p.skirt
        h.box(A,4.018-j*2.61,9.17,-1.278,2.989,6.411,5.44,rz=7*(2-j))
    setpose(p,-1,hold(51,72,-3,out=24,roll=-6))
    setpose(p,1,hold(5,13,-2,out=22,turn=-4))

def fruit(p,v):
    smile(p,True)
    if v%2:
        for s in S:
            curls(p.hair,s*5.092,28.766,-1.044,4,s,1.083)
            curls(p.hair,s*4.935,26.115,2.482,4,s,.946)
            for j in range(3):
                p.head.box('carmine',s*(2.31+j*1.043),32.609-j*.891,-4.006+j*.701,.737,1.217,.749,rz=-s*24)
    p.head.box(L,1.192,32.18,2.29,9.826,4.892,8.351,rz=11)
    for j in range(3):
        p.head.box('carmine',5.011,32.868-j*.361,.449+j*1.217,.441,1.346,.669,rz=29)
    a=p.rig.joints['apples']
    for j in range(3):
        x=4.281-j*2.441
        y=21.871-j%2*.617
        a.box('carmine',x,y,-7.412,2.772,2.37,2.872,ry=52,rz=j*18)
        a.box(B,x+.297,y+1.813,-7.476,.322,1.471,.421,rz=-17)
        a.box('moss',x-.627,y+1.933,-7.659,1.747,.719,.82,rz=-18)
    for s in S:
        p.arms[s].box(A,s*X,19.617,.184,5.954,4.416,6.111,rz=12*s)
        setpose(p,s,hold(31,41,-8,reach=6,out=7))
        p.skirt.box(F,s*2.879,3.942,-4.111,6.774,1.691,1.984)
        a.box('straw',s*5.038,16.643,-9.853,.813,4.732,.934,rz=-s*14)
    fold(p,A,3.371,None)
    # The front check runs down over the wicker rim.
    a.box(W,-3.143,17.372,-12.278,4.103,4.21,.778,rz=11)
    for j in range(3):
        a.box('carmine',-4.69+j*1.47,17.373+j*.286,-12.736,.449,4.016,.389,rz=11)
        a.box('carmine',-3.05-j*.224,16.201+j*1.277,-12.757,4.162,.421,.406,rz=11)
    for s in S:
        p.head.hoop(G,4.91*s,25.44,-2.707,.977,.398,.427,7)
        for j in range(3):
            p.skirt.box(L,s*(.829+j*1.224),6.83,-4.623,1.517,8.287,1.18,rz=3*s)
            p.skirt.box(F,s*(.836+j*1.224),3.28,-5.229,1.566,.574,.408)
            p.skirt.box(F,s*(.946+j*1.199),4.62+j%2*.272,-5.389,.583,1.51,.541,rz=39*s)
    pivoted(a,every,move=(0,-.748,.328),scale=(1.039,1.108,.961),anchor=(0,17,-7.83))
    for name,clip in p.rig.clips.items():
        if name.split('.')[-1] not in ('walk','idle'):continue
        for value in clip.tracks['body']['rotation'].values():value[1]=round(value[1]-16,5)

def court(p,v):
    if v<2:
        curls(p.hair,4.383,31.587,-1.879,4,1,.812,1.392)
        curls(p.hair,-3.867,31.917,-1.898,3,-1,.824,1.591)
    q=p.cape
    for j in range(3):
        q.box(A,7.331+j*1.024,13.288,2.421-j*1.927,4.18,18.889-j*.732,3.96,rz=21+j*4)
    q.box(W,10.531,11.276,-1.739,2.747,16.831,4.387,rz=26)
    q.box(W,9.232,4.681,.74,10.792,3.016,7.821,rz=15)
    for j in range(7):
        x=10.287+(j-3)*1.177
        q.box('ink',x,4.282+.347*j,-3.134,.571,.867,.627,rz=19)
        q.box('coal',13.147-j*.864,5.296+j*2.262,-3.988,.61,1.181,.702,rz=11)
    for j in range(4):
        p.arms[1].box(G,X-1.36+j*.942,19.486+j*.611,-2.861,.792,1.281,.821,rz=43-52*(j%2))
    p.grip[-1].translate(0,-1.851,-.21)
    for s in S:
        q=p.rig.joints['shin_'+('right' if s==1 else 'left')]
        q.box('coal',s*2.07,4.367,-.268,3.74,4.536,4.377)
        a=p.fore[s]
        a.box(W,X*s,15.378,-.116,5.763,3.518,5.867,rz=-9*s)
        for j in range(4):
            a.box('coal',X*s+(j-2)*1.388,14.443+j%2*1.311,-3.132,.672,1.034,.421,rz=19)
    setpose(p,1,hold(-28,58,5,out=32,reach=27,swing=34))
    setpose(p,-1,hold(41,44,4,reach=4,out=24,turn=-17))

def refine(p,i,v):
    palette(p,i,v)
    (desk,mantle,forge,herb,loaves,scissors,wharf,books,banker,herald,artisan,
     incense,gate,swept,fruit,court)[i](p,v)
    spread(p,i,v)
    assert all(len(set(colours))==4 for channel,colours in p.swatches.values()),(i,v)
