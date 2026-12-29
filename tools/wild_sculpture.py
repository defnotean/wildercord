"""Inlaid, blinkable eyes. Local X points outward on each cheek.
The fawn's eye is narrow with a swept lash, the hare's is deep and round.
"""
from math import cos, sin, radians
from carving import bands, ring as R, strip
from encounter_sculpture import taper


def side(s):
    return 'left' if s>0 else 'right'


def eye(head,s,x,y,z,h,w,bearing,iris,*,sweep=0,ring='ink',dot='glint',base='ink',slit=False):
    # Move all the way from cheek to tear film. The upper lid and gaze
    # move in the same parent joint. A solid line remains when closed.
    pivot=(s*x,y,z)
    theta=radians(bearing)
    c,sn=cos(theta),sin(theta)

    def place(u,v,q):
        return s*(x+c*u+sn*q),y+h*v,z-sn*u+c*q

    eye=head.joint('eye_'+side(s),*pivot)

    def layer(mat,d,y0,z0,a,b,rim):
        yy=y+h*y0
        zz=z+w*z0
        u=s*(x+h*(d+.068))
        half=h*a*.5
        depth=w*b
        bands(eye,mat,
              R(yy-half,.13*h,depth*.42,.03*h,u,zz),
              R(yy-half*.47,.16*h,depth,.04*h,u,zz),
              R(yy+half*.37,.16*h,depth,.04*h,u,zz),
              R(yy+half,.13*h,depth*(.92-rim),.03*h,u,zz),
              ry=s*bearing,pivot=pivot)
    layer(ring,-.23,0,0,1.13,1.05,.32)
    layer(base,-.11,.018,0,1,.97,.33)
    layer(iris,.012,-.068,-.023,.79,.71,.33)
    layer('ink',.134,.073,-.043,.76 if slit else .66,.117 if slit else .5,.36)
    eye.box(dot,*place(.262*h,.214,-.123*w),h*.107,h*.231,w*.158,ry=s*bearing)
    eye.box(dot,*place(.269*h,.098,.016*w),h*.091,h*.103,w*.076,ry=s*bearing)
    eye.box(iris,*place(.273*h,-.282,-.133*w),h*.071,h*.088,w*.121,ry=s*bearing)
    if sweep:
        # Every lash is fixed to the upper edge of the socket. It tapers
        # toward the ear while the inside corner turns toward the nose.
        taper(eye,'ink',(*place(-.04*h,.46,w*.85*sweep),.04*h),
              (*place(.097*h,.31,w*.33),.21*h),
              (*place(.114*h,.44,-.12*w),.23*h),
              (*place(.069*h,.02,-.54*w),.13*h))
    lid=head.joint('closed_'+side(s),*pivot)
    strip(lid,'ink',place(.061*h,.07,-.49*w),place(.081*h,-.061,.27*w),.192*h,.17*h)
    strip(lid,'ink',place(.088*h,-.061,.26*w),place(-.012*h,.096,.49*w),.182*h,.17*h)


def highlight(joint,ink,x,y,z,w,h,d,turn=0,roll=0):
    # Little flashes of colour in the fur. A square face with a shorter
    # stroke on its edge reads as broken pixel clusters in a profile.
    joint.box(ink,x,y,z,w,h,d,ry=turn,rz=roll)
    joint.box(ink,x+w*.32,y+h*.41,z+d*.21,w*.49,h*.42,d*.61,ry=turn,rz=roll)
