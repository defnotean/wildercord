"""Turned edges, braided rope and inlaid surfaces used at road stations."""
from math import cos,sin,pi
from carving import ring as R, cut, bands, bevel,strip
from folk_window_cut import G,B,D,S,panel
from folk_window_seams import chart


def waves(p,name='whitewater',gold=False):
    # Three different crests. Leave the material underneath visible so
    # this edge follows the resident's actual indigo, slate or black cloth.
    rows=(
        '............................',
        '.............www............',
        '............ww.ww...........',
        '......www..ww...w.....ww....',
        '.....ww.ww.ww.w.w....w.ww...',
        '....ww...w..wwww....ww..w...',
        '...ww..w.w...vv...wwwwww....',
        '.www...www.....wwwww........',
        'ww...w.....wwwww...www...www',
        '...wwwww..wwwv..ww...wwwwww.',
        'wwv....wwww...www......vv..w',
        'vvvvvvv...vvvv...vvvvvv..vvv',
    )
    if gold:rows=tuple(row.translate(str.maketrans('wv','ja')) for row in rows)
    return chart(p,name,rows)


def edging(b,ink,y,width,depth,chart,*,h=3.311,drift=0,delta=0):
    # Wrap the woven hem over four facets, orienting the image outwards.
    for s in S:
        panel(b,ink,(s*width*.207,y+drift*s,-depth*.506,width*.418),
              (s*width*.168,y+h+drift*s,-depth*.439,width*.337),
              d=.491,fall=delta,lean=delta,face=chart)
        panel(b,ink,(s*width*.207,y+drift*s,depth*.515,width*.418),
              (s*width*.168,y+h+drift*s,depth*.436,width*.337),
              d=.49,fall=delta,lean=delta,back=chart)


def vest(p,f,cloth,strap=B,badge=G):
    b=p.body
    u=f.waist*.327
    v=f.chest*.343
    for s in S:
        panel(b,cloth,(s*u,f.band-.436,-f.depth*.474,f.waist*.391),
              (s*v,23.214,-f.deep*.476,f.chest*.307),d=1.269,lean=-.11*s)
        strip(b,strap,(s*v,21.472,-f.deep*.471),(s*v,24.591,-f.deep*.289),
              1.421,1.043)
        strip(b,strap,(s*v,24.644,-f.deep*.317),(s*v,24.621,f.deep*.317),1.451,1.339)
        strip(b,strap,(s*v,24.617,f.deep*.318),(s*u,f.band,f.depth*.476),
              1.517,1.016)
        bevel(b,badge,s*v,21.563,-f.deep*.511-.606,.551,.552,.427,.116)
    panel(b,cloth,(0,f.band,-f.depth*.56,f.waist*.646),
          (0,21.579,-f.deep*.574,f.chest*.817),d=.847)


def coil(b,x,y,z,r,w,turns=2):
    for k in range(turns):
        point=None
        q=r-k*.528*w
        for n in range(13):
            t=n*pi/6
            next_point=(x+q*cos(t),y+1.183*q*sin(t),z-.378*w*k+.121*cos(3*t))
            if point:
                strip(b,'reed' if n%2 else 'bast',point,next_point,w,w)
            point=next_point
    bevel(b,D,x,y+r*1.07,z-.109,w*1.426,w*1.672,w*1.989,.24,rz=-7)


def braid(b,points,width=.78):
    for i,(start,end) in enumerate(zip(points,points[1:])):
        strip(b,'reed',start,end,width*1.6,width*1.319)
        s=(-1)**i
        x,y,z=start
        u,v,q=end
        strip(b,'bast',(x+s*width*.472,y,z-width*.328),
              (u-s*width*.473,v,q-width*.328),width*.918,width*.98)


def tassel(b,x,y,z,size=.91,thread=G,ink='canary'):
    q=size
    bevel(b,thread,x,y,z,q*.921,q*.819,q*.921,.221)
    for j in range(3):
        bevel(b,ink,x+q*(j-1)*.367,y-1.572*q,z+.083*j,.474*q,2.36*q,.694*q,.179,rz=6*(j-1))
    bevel(b,thread,x,y-.579*q,z,q*.953,q*.323,q*1.031,.219)


def ties(b,x,y,z,mat='bast',size=1):
    q=size
    for s in S:
        strip(b,mat,(x,y,z),(x+s*1.447*q,y+.611*q,z-.183),.443*q,.513*q)
        strip(b,mat,(x+s*1.451*q,y+.611*q,z-.167),(x+s*1.724*q,y+.14*q,z-.291),.459*q,.49*q)
        strip(b,mat,(x+s*1.743*q,y+.141*q,z-.302),(x,y,z-.195),.416*q,.498*q)
        strip(b,mat,(x+.12*s,y-.19,z),(x+s*.676*q,y-(2.333+s*.347)*q,z-.387),.412*q,.491*q)
        tassel(b,x+s*.676*q,y-(2.338+s*.347)*q,z-.387,.609*q,mat,mat)
    bevel(b,mat,x,y,z-.289,.872*q,.887*q,.883*q,.216,rz=17)


def basket(b,x,y,z,w,h,d,rows=4):
    def r(t,factor=1):
        q=.774+.226*t
        return R(y+h*(t-.5),w*q*factor,d*q*factor,min(w,d)*q*.17,x,z)
    bands(b,'reed',r(0),r(.81),r(1))
    for j in range(rows+1):
        t=j/rows
        cut(b,'saddle' if j%2 else 'canary',r(t-.03,1.042),r(t+.034,1.042))
    for k in (-1,0,1):
        for s in S:
            strip(b,'bast',(x+w*k*.237,y-h*.497,z+d*.391*s),
                  (x+w*k*.311,y+h*.489,z+d*.499*s),.421,.426)
    bevel(b,D,x,y-h*.491,z,w*.812,.286,d*.84,.168)
    bevel(b,'saddle',x,y+h*.509,z,w*.851,.226,d*.846,.217)


def bead(b,x,y,z,q=1,ink=G):
    bands(b,ink,R(y-.541*q,.596*q,.576*q,.131*q,x,z),
          R(y-.191*q,1.082*q,1.068*q,.292*q,x,z),
          R(y+.211*q,1.026*q,.981*q,.226*q,x,z),
          R(y+.496*q,.599*q,.588*q,.116*q,x,z))
