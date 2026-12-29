"""Basketry and bamboo for the Reedkeeper and the Sakura koi fisher."""
from math import sin, cos, radians
from carving import ring as R, bevel, cut, strip, bands
from folk_troupe import disc, line


def hat(h,mat,edge,r):
    a=h.joint('brim',0,29.457,0)
    bands(a,[edge,mat,mat],R(29.116,r*1.978,r*1.997,.575*r),
          R(29.816,r*2.026,r*2.027,.574*r),R(31.658,r*1.261,r*1.27,.346*r),
          R(33.513,r*.44,r*.461,.126*r))
    disc(a,mat,0,33.395,0,r*.539,.746)
    # Radial ribs run all the way to the crown and fold under the rim.
    for j in range(16):
        t=radians(11.25+22.5*j)
        x,z=r*sin(t),r*cos(t)
        strip(a,mat if j%2 else edge,(x*.984,29.583,z*.984),
              (x*.192,33.511,z*.192),.783,.684,end=(.241,.284))
        bevel(a,edge,x,29.377,z,1.382,.593,.804,ry=11.25+22.5*j)
    for j in range(8):
        t=radians(45*j)
        x,z=r*sin(t),r*cos(t)
        strip(a,'tea',(x*.917,29.179,z*.917),(x*.391,29.511,z*.391),.353,.269)
    return a


def basket(a,x,y,z,w,h,trim='straw'):
    # An openwork wicker creel. The interior stays hollow between hoops.
    for j in range(10):
        t=radians(j*36)
        u,v=sin(t)*w/2,cos(t)*w/2
        line(a,'tea',[(x+u*.698,y,z+v*.698),(x+u,y+h*.379,z+v),
                      (x+u*.932,y+h*.721,z+v*.932),(x+u*.709,y+h,z+v*.709)],
             .071*w,.068*w,.22)
    for j,(height,radius) in enumerate(((0,.728),(.107,.858),(.433,1.021),
                                        (.691,.983),(.884,.823),(1,.793))):
        points=[(x+sin(radians(i*36))*w*.5*radius,y+height*h,
                 z+cos(radians(i*36))*w*.5*radius) for i in range(11)]
        a.path(trim,points,.086*w if j in (0,5) else .063*w,.068*w,lap=.237)
    disc(a,'bark',x,y,z,.729*w,.687)


def fish(a,x,y,z,k,*,koi=False):
    # A whole catch, with a dorsal stripe and a forked tail.
    def r(v,w,d,u):
        return R(y+v*k,w*k,d*k,.16*k*w,x+(-u if koi else u)*k,z)
    tint='milk' if koi else 'silver'
    bands(a,tint,r(-2.863,.928,.913,-.402),r(-.016,2.34,1.936,.011),
          r(1.373,2.217,1.867,.249),r(2.376,1.126,1.117,.432))
    direction=-1 if koi else 1
    for s in (-1,1):
        strip(a,tint,(x-.391*k*direction,y-2.336*k,z),
              (x+(.89*s-.762)*k*direction,y-(4.017+s*.49)*k,z),.667*k,.931*k,end=(.531*k,.277*k))
        strip(a,tint,(x+s*.914*k,y+.602*k,z-.244*k),
              (x+s*1.862*k,y-.436*k,z-.181*k),.597*k,.641*k,end=(.314*k,.287*k))
    eye=x+.762*k*direction
    if koi:disc(a,'milk',eye,y+1.431*k,z-1.128*k,.689*k,.704*k,.506*k)
    bevel(a,'pupil',eye,y+1.444*k,z-(1.347 if koi else .921)*k,.398*k,.462*k,.251*k,rz=37)
    if koi:
        for dx,dy,w,h in [(.107,1.844,1.243,.846),(-.425,.706,.744,1.264),
                           (.666,.322,.623,.854),(.044,-.619,1.236,1.04),
                           (-.431,-1.703,.616,.667)]:
            bevel(a,'flame',x-dx*k,y+dy*k,z-.544*k,w*k,h*k,1.078*k,rz=-27)
    else:
        strip(a,'blue',(x-.871*k,y+.933*k,z-.801*k),
              (x-.749*k,y-2.173*k,z-.579*k),.312*k,.342*k)


def bamboo(a,s,bottom,bend=1):
    y=bottom
    path=[(-s*1.776,y,.487),(0,0,0),(s*1.107,9.481,-.611),
          (s*1.828,12.443,-1.143),(s*3.349,14.186,-1.434),
          (s*5.179,14.929,-1.494)]
    path=[(x*bend,h,z) for x,h,z in path]
    for j,(u,v) in enumerate(zip(path,path[1:])):
        strip(a,'bark' if j<2 else 'tea',u,v,.958-j*.144,.911-j*.11,
              end=(.917-j*.135,.841-j*.117),lap=.363)
        for t in ([.113,.371,.63,.922] if j==0 else [.486,.82] if j==1 else [.567]):
            x,y,z=[i+(k-i)*t for i,k in zip(u,v)]
            disc(a,'straw',x,y,z,1.251-.151*j,.573-.047*j,rz=-s*(4+12*j))
    return path[-1]
