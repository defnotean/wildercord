"""Painted jungle scales and the flowering cobra at the front of a 41-joint spine."""
from math import sin, cos, pi, hypot, atan2, degrees
from PIL import Image
from rig_art import Rig, ZERO, SIDES, offset, tone

MOSS={
    'jade':'091c23 0c3630 165244 288360 74ae64',
    'pine':'071b21 112827 203a29 385833 759635',
    'leaf':'0a271f 224025 4d722c 88a838 cacc45',
    'pith':'354121 5b751d 9ea52d cac746 f6df77',
    'ochre':'603114 93541e cd8834 f6b559 ffde85',
    'bark':'230f18 432221 6f3621 984821 d17a3c',
    'ink':'0e0712 210e15 34131b',
    'coral':'581225 a62135 d83d3b fc6f52 ff9680',
    'throat':'300918 5c1229 89162a 9e2536 f74239',
    'rose':'a51e28 e63f42 f95e47 ff9267 ffd379',
    'tooth':'70442b b9844e dfac73 f9d9a0 fff9cf',
    'flame':'d73b03 ff9411 ffff81',
    'spore':'9c5719 ffc13d fff98b',
}


def bark_leaf(x,y):
    d=abs(x-7)
    vein=(y-d//2+1)%5
    if d==0 and y<14:return 'pith',3 if y<8 else 2
    if (x+3*y)%43==0:return 'jade',4
    if y>=16-d:return 'pine',0
    if y>=14-d:return 'pith',2
    if x==0 or x==14:return 'jade',1
    if vein==0:return 'jade',2
    if vein==1:return 'leaf',3
    return ('leaf' if x<7 else 'jade'),2+(y<6)


def forest_scales(g):
    # Four repeating bands with a continuous yellow ventral stripe.
    # Side to back to side to belly, in joint order.
    palette={k:tone(v) for k,v in MOSS.items()}
    skin=Image.new('RGB',(128,64))
    for y in range(64):
        for x in range(128):
            u=(x-32+64)%128-64
            a=abs(u)
            if a>44:
                d=(y-a//4)%8
                mat,shade='ochre',[0,2,4,3,3,2,2,1][d]
                if a>56:shade=min(4,shade+1)
            elif a>40:
                mat,shade='pith',(3 if a>42 else 1)
            else:
                v=(y-a//4+32)%64
                row=v//8
                p=abs(((u+8*(row%2)+8)%16)-8)
                w=(v%8+p//2)
                mat=['jade','leaf','jade','pine'][(u//8+row)%4]
                shade=2+int(p<=1)-int(w>=7)
                if w==7:mat,shade='pine',0
                if w==6:mat,shade='pith',1+int(row%3==0)
                if w==3 and p<5:shade=3
                if w==2 and p<3:shade=4
            skin.putpixel((x,y),palette[mat][shade])
    g.save(skin,g.ASSETS/'textures/entity/overhaul/forest_scales.png')


def flower(j,x,y,z,w,bright):
    for i in range(5):
        t=i*2*pi/5
        u,v=sin(t),cos(t)
        for d,a,l,mat in [(4.2,4.9,6.9,'coral'),(6.58,3.1,3.4,'rose'),(3.73,2.3,4.94,'rose')]:
            off=(.97 if d<4 else .21)*w
            j.box(mat,x+u*d*w,y+v*d*w,z-off,w*a,w*l,w*1.48,rz=-72*i)
    j.box('ochre',x,y,z-2*w,4*w,4*w,3.84*w,rz=45)
    j.box(bright,x,y,z-3.91*w,2.86*w,2.13*w,1.11*w)
    for s,n in SIDES:
        j.beam('pith',(x,y,z),(x+3*s*w,y+3.1*w,z-5*w),w*.51)
        j.box('ochre',x+3*s*w,y+3.1*w,z-5*w,1.57*w,1.27*w,1.16*w)

def rootcoil_serpent():
    r=Rig('overhaul/rootcoil_serpent',MOSS,{'flame':'eyes','spore':'glow'})
    r.texture('blade',15,17,bark_leaf)
    h=r.root.joint('skull',0,0,0)
    h.box('pine',0,1,0,18.4,13.86,17.3)
    h.box('jade',0,2.13,-8.7,21.1,10.5,10.4)
    h.box('jade',0,1.48,-15.31,14.5,6.26,7.21)
    h.box('leaf',0,4.53,-15.91,13.34,2.12,7.12)
    h.box('jade',0,1.82,-18.85,11.37,4.87,4.11)
    h.box('leaf',0,3.97,-19.36,9.13,1.42,3.28)
    h.box('pith',0,0,-19.58,12.71,1.63,3.37)
    h.box('throat',0,-1.86,-12.93,13.57,1.74,14.36)
    h.box('ink',0,-2.92,-9.65,11.58,3.32,6.11)
    h.box('ink',0,-5.36,-10.35,11.61,5.4,3.89,rx=18)
    crown=h.joint('crown',0,7.66,-3.18)
    crown.box('pine',0,7.43,-2,14.24,4.14,17)
    crown.box('leaf',0,9.68,-5.32,11.88,2.81,11.53,rx=-9)
    crown.box('pith',0,8.09,-11.53,4.12,4.12,5.77,rz=45)
    crown.box('spore',0,8.13,-14.63,1.96,1.96,1.14,rz=45)
    lower=h.joint('lower',0,-3.41,-7.34)
    lower.box('jade',0,-5.93,-13.89,13.86,3.77,11.38)
    lower.box('ochre',0,-7.28,-13.06,10.46,2.62,11)
    lower.box('ochre',0,-7.01,-18.83,11.66,2.14,3.11)
    lower.box('throat',0,-4.09,-14.37,10.66,1.61,10.21)
    lower.box('ink',0,-3.83,-12.74,8.54,1.83,7.21)
    tongue=lower.joint('tongue',0,-3.16,-13)
    tongue.box('coral',0,-3.03,-15.42,2.36,1.03,8.31)
    tongue.box('rose',0,-2.8,-18.92,1.84,.87,5.11,rx=-9)
    for s,n in SIDES:
        h.box('ink',s*3.37,2.21,-21.08,2.07,1.32,.91,rz=-s*21)
        h.box('pine',s*9.62,2.77,-11.37,6.54,8.03,7.32,ry=-s*22)
        h.box('pith',s*8.84,.19,-14.91,6.72,2.19,2.56,ry=-s*22,rz=13*s)
        # Black socket, amber surround, upright thin pupil, convex glint.
        h.box('ink',s*8.58,4.4,-14.86,8.26,5.97,3.26,ry=-s*24,rz=19*s)
        h.box('coral',s*8.47,4.23,-15.94,7.17,4.04,2.59,ry=-s*24,rz=17*s)
        h.box('flame',s*8.33,4.02,-16.93,6.47,3.58,1.87,ry=-s*24,rz=16*s)
        h.box('ink',s*8.2,4.11,-18.06,1.04,3.83,1.32,ry=-s*24,rz=6*s)
        h.box('spore',s*7.05,4.62,-18.31,1.26,1.32,1.37)
        brow=h.joint('brow_'+n,s*6,6,-13.16)
        brow.box('jade',s*9.37,7.17,-14.35,11.91,2.83,6.77,ry=-s*27,rz=22*s)
        brow.box('leaf',s*9.24,7.44,-16.28,12.68,1.82,4.42,ry=-s*27,rz=24*s)
        brow.box('leaf',s*13.11,9.31,-9.47,7.23,2.82,6.91,ry=-s*27,rz=29*s)
        # Double folding fangs emerge as the jaws open.
        fang=h.joint('fang_'+n,s*5.52,-.98,-17.6)
        fang.box('tooth',s*5.74,-3.17,-17.7,3.22,4.81,4.01,rx=9,rz=s*6)
        fang.box('tooth',s*5.74,-7.41,-18.12,2.42,4.68,3.07,rz=-s*7)
        fang.box('tooth',s*5.18,-10.61,-17.32,1.54,3.26,1.98,rx=-27,rz=-s*13)
        fang.box('tooth',s*4.61,-12.48,-16.02,1,2.43,1.06,rx=-39,rz=-s*15)
        fang.box('tooth',s*7.83,-3.37,-13.26,2.37,5.68,2.74)
        fang.box('tooth',s*7.45,-6.71,-12.64,1.17,2.88,1.35,rx=-23,rz=-s*12)
        for j in range(3):
            lower.box('tooth',s*(5.34-.12*j),-3.17,-18.86+3.32*j,1.23,3.82-j*.46,1.7,rx=21,rz=s*8)
        tongue.beam('coral',(s*.41,-3.25,-21.1),(s*2.01,-4.78,-25.83),.78)
        cheek=h.joint('cheek_'+n,s*10,2,-6)
        for j in range(3):
            cheek.box('jade',s*(11.51+j*1.61),2.1-j*2.54,-8+j*2.61,6.88,8.31,2.54,
                      ry=-s*24,rz=s*27,north='blade')

        hood=h.joint('hood_'+n,s*8.5,4.93,.2)
        vein=hood.joint('rib_'+n,s*14.37,7.17,.8)
        # Lobed, overlapping leaf fans. The upper ribs extend past the
        # back of the raised neck. Lower blades fall in front like a bib.
        for k in range(5):
            a=(16-k*23)*pi/180
            shade=vein if k<3 else hood
            reach=23.28-k*.86
            x=s*(7.53+cos(a)*reach*.76)
            y=7.87+sin(a)*reach*.74
            z=.84-k*.28
            slope=s*(70-k*22)
            shade.box('pine',x,y,z+2.32,12.67,18.54,4.61,ry=-s*13,rz=slope)
            shade.box('jade',x,y,z,11.98,17.4,3.32,ry=-s*13,rz=slope,north='blade')
            shade.box('pith',x+s*4.36*cos(a),y+4.36*sin(a),z-1.1,
                      6.8,11.5,1.28,ry=-s*13,rz=slope,north='blade')
            tip=(s*(7.53+cos(a)*(reach+5.13)),6.52+sin(a)*reach,-1.34)
            shade.beam('leaf',(x,y,z),tip,3.76,2.28)
            shade.box('pith',*tip,2.26,5.17,2.17,rz=s*(37-k*12))
            shade.beam('pith',(s*9.77,6.3,-1.71),(x,y,z-2.02),1.18,1.24)
        branch=hood.joint('branch_'+n,s*18,11,1)
        branch.path('bark',[(s*x,y,z) for x,y,z in [(10,6,1),(15,15,0),(23,17,-2),(29,13,-3),(34,14,-2)]],1.85)
        branch.path('bark',[(s*24,16,-2),(s*26,21,-2),(s*29,22,0)],1.27)
        branch.box('leaf',s*30.5,21,1.6,6.21,1.88,3.66,rz=-s*27)
        tendril=branch.joint('ivy_'+n,s*33.17,15,-2)
        tendril.path('bark',[(s*x,y,z) for x,y,z in [(33,14,-2),(37,10,-1),(36,6,-4),(37,1,-4),(36,-4,-6),(34,-7,-5)]],1.28)
        for i in range(5):
            tendril.box('leaf',s*(36+(1 if i%2 else -1)),9-4*i,-4-i*.27,2.54,4.18,2.19,
                        rz=s*(26 if i%2 else -31))
        tendril.box('pith',s*34,-9,-5,2.71,3.7,1.91,rz=s*33)
        if s==1:
            bloom=branch.joint('flower',s*21,15,-4)
            flower(bloom,19,16.42,-6,1.24,'spore')
            flower(bloom,26.61,11.86,-5,.57,'spore')
        else:
            flower(hood,-20,-6,-5,.72,'spore')
            flower(tendril,-35,6,-7,.39,'spore')
        # An antler of snapped wood grows through each temple.
        points=[(s*x,y,z) for x,y,z in [(7,8,-2),(11,12,-1),(12,17,0),(17,19,2),(19,22,1)]]
        crown.path('bark',points[:3],2.81)
        crown.path('bark',points[2:],1.95)
        crown.beam('bark',points[2],(s*8,22,2),1.46)
        crown.box('jade',s*8,21.5,1,3.42,5.21,2.65,rz=s*36)
        crown.box('leaf',s*5.1,17.1,-1.2,6.83,2.33,2.11,rz=s*29)
    for name,seconds,power in [('idle',3.47,1),('walk',1.52,1.79)]:
        c=r.clip(name,seconds,True)
        c.sway('skull',(2*power,1.43,1.3*power),.3)
        c.sway('flower',(0,3,6),.25)
        c.sway('tongue',(4,2,0),.16,cycles=4)
        c.sway('tongue',(0,0,3),.11,(0,0,2.47),move=True)
        c.sway('lower',(3*power,0,0),.32,(-10,0,0))
        c.sway('crown',(3,2,1),.14)
        for s,n in SIDES:
            c.sway('hood_'+n,(3,s*4,-s*3),s*.09,(0,s*23,-4*s))
            c.sway('rib_'+n,(0,s*4,s*6),.22*s)
            c.sway('ivy_'+n,(5*power,s*6,5),.22*s)
            c.sway('branch_'+n,(s*3,1,s*3),s*.16)
            c.sway('cheek_'+n,(2,3,s*3),s*.17)
            c.sway('brow_'+n,(1,s*2,s*3),s*.16,cycles=2)
            c.sway('fang_'+n,(3,0,0),.17,(-65,0,0))
    # A separate jaw and hood curve is sampled at the pose computed by
    # SerpentSpine. The coils can be asleep, moving, striking or spent.
    for name,spread,stretch,roll in [
        ('watch',24,0,0),('sleep',41,-4,0),('lash',14,7,1),
        ('pin',29,11,-1),('spray',-11,6,0),('grasp',16,5,0),
        ('plough',53,0,-1),('wilt',47,3,1),('crown',-3,13,0)]:
        c=r.clip(name,1)
        c.rot('skull',{0:(0,0,roll*4),1:(3,-roll*3,-roll*5)})
        c.rot('lower',{0:(-2,0,0),1:(-57-stretch,0,0)})
        c.rot('crown',{0:ZERO,1:(17,0,-roll*8)})
        c.rot('flower',{0:ZERO,1:(5,0,-18)})
        c.rot('tongue',{0:ZERO,1:(16,0,0)})
        c.move('tongue',{0:(0,-1,6),1:(0,0,-5)})
        for s,n in SIDES:
            c.rot('fang_'+n,{0:(-82,0,0),.62:(-18,0,0),1:(2,0,s*4)})
            c.rot('brow_'+n,{0:ZERO,1:(-3,-s*2,s*6)})
            c.rot('hood_'+n,{0:(7,-s*spread,-4*s),1:(-9,s*(-spread+12),s*7)})
            c.rot('rib_'+n,{0:(0,-s*8,0),1:(5,s*7,s*3)})
            c.rot('cheek_'+n,{0:ZERO,1:(-9,s*16,s*13)})
            c.rot('branch_'+n,{0:ZERO,1:(4,s*3,-s*7)})
            c.rot('ivy_'+n,{0:ZERO,1:(16,s*4,-s*16)})
    return r

def rootcoil_leaf():
    # A whorl over each joint of the continuous tube. The neighbour
    # underneath stays sealed through the tightest turn.
    r=Rig('overhaul/rootcoil_leaf',MOSS,{})
    r.texture('blade',15,17,bark_leaf)
    c=r.root
    c.box('jade',0,12.97,1,15.57,3.17,15.61,rx=-11,up='blade')
    c.box('leaf',0,14.32,4.33,9.31,2.66,11.86,rx=-13,up='blade')
    c.box('pith',0,15.48,6.87,1.32,1.27,10.38,rx=-13)
    c.box('jade',0,15.21,10.52,5.91,1.73,6.17,rx=-19,ry=45)
    for s,_ in SIDES:
        c.box('pine',s*9.2,10.68,2.72,11.36,3.61,16.42,rx=-13,ry=-s*18,rz=-s*32,up='blade')
        c.box('jade',s*14.52,5.69,1.77,3.29,9.83,16.51,rx=-3,ry=-s*8,rz=s*27,east='blade',west='blade')
        c.box('leaf',s*15.74,2.42,5.15,2.4,8.28,10.61,rx=22,ry=s*7,rz=s*14,east='blade',west='blade')
        c.box('pith',s*14.28,-4.91,1.19,1.95,3.96,12.36,rx=17,rz=-s*23)
    return r


def rootcoil_bloom():
    r=Rig('overhaul/rootcoil_bloom',MOSS,{})
    c=r.root
    c.beam('bark',(-8,11,-4),(-3,16,5),2.13)
    c.beam('bark',(-3,16,5),(6,19,3),1.85)
    c.beam('bark',(-5,16,2),(-10,20,6),1.73)
    c.box('leaf',-8,18,3,12,2.69,6,rz=-17)
    c.box('pith',-11.62,19.16,3,6,2.66,3,ry=16)
    flower(c,2.78,19,3,1,'ochre')
    return r
