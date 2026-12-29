"""Check airborne keepers above the podium and follow the quill through each grip."""
import json
from math import acos, cos, radians, sin, sqrt
import unittest

from test_encounter_sculpture import ASSETS,ring
from test_oath_steps import pose,sample

ZERO=(0.,0.,0.)


def quat(angles):
    a,b,c=(radians(v*.5) for v in angles)
    x,y,z=cos(a),cos(b),cos(c)
    u,v,w=sin(a),sin(b),sin(c)
    return x*y*z+u*v*w,u*y*z-x*v*w,x*v*z+u*y*w,x*y*w-u*v*z


def turn(rotation,second):
    """Use the ZYX quaternion and shortest-arc interpolation of BedrockGeoRig."""
    keys=sorted((float(t),v) for t,v in rotation.items())
    if second<=keys[0][0]:return quat(keys[0][1])
    for (t,a),(s,b) in zip(keys,keys[1:]):
        if second<=s:
            f=(second-t)/(s-t)
            p,q=quat(a),quat(b)
            dot=sum(x*y for x,y in zip(p,q))
            if dot<0:
                q=tuple(-y for y in q)
                dot=-dot
            u,v=1-f,f
            if dot<.999999:
                theta=acos(dot)
                u,v=sin(u*theta)/sin(theta),sin(v*theta)/sin(theta)
            out=tuple(x*u+y*v for x,y in zip(p,q))
            length=sqrt(sum(x*x for x in out))
            return tuple(x/length for x in out)
    return quat(keys[-1][1])


def ordinate(parent,bone,track,second):
    """Compose just the world Y row. Model geometry uses absolute pivots."""
    a,b,c,h=parent
    u,v,t=bone['pivot']
    i,j,k=sample(track,'position',second)
    w,x,y,z=turn(track.get('rotation',{'0':ZERO}),second)
    l=a*(1-2*(y*y+z*z))+2*b*(x*y+w*z)+2*c*(x*z-w*y)
    m=2*a*(x*y-w*z)+b*(1-2*(x*x+z*z))+2*c*(y*z+w*x)
    n=2*a*(x*z+w*y)+2*b*(y*z-w*x)+c*(1-2*(x*x+y*y))
    return l,m,n,h+a*(u+i)+b*(v+j)+c*(t+k)-l*u-m*v-n*t


def vertices(cube):
    x,y,z=cube['origin']
    w,h,d=cube['size']
    mid=(x+w/2,y+h/2,z+d/2)
    if 'wildercord_sections' in cube:
        low,high=cube['wildercord_sections']
        points=((a+mid[0],b+y,c+mid[2]) for a,b,c in ring(low,0)+ring(high,h))
    else:
        points=((a,b,c) for a in (x,x+w) for b in (y,y+h) for c in (z,z+d))
    for p in points:
        yield pose(p,cube.get('pivot',mid),ZERO,cube.get('rotation',ZERO))


class WingBalanceTest(unittest.TestCase):
    def test_podium_clearance(self):
        self.measure('storm_conductor')

    def test_star_and_guard_satellites(self):
        self.measure('star_eater')

    def test_nyxara_streamers_and_wings(self):
        self.measure('nyxara')

    def test_archivist_wings_and_keys(self):
        self.measure('archivist')

    def test_vaelkhor_and_his_weapon(self):
        self.measure('vaelkhor')

    def test_wyrmling_wings_and_claws(self):
        self.measure('frost_wyrmling')

    def test_herald_grip_and_wheel(self):
        self.measure('tribulation_herald')

    def test_rift_whorl(self):
        self.measure('riftcaller')

    def test_ink_and_quill(self):
        self.measure('tide_scribe')

    def measure(self,actor):
        file=('trials/' if actor in ('nyxara','vaelkhor') else 'overhaul/')+actor
        geo=ASSETS/'models/entity'/f'{file}.geo.json'
        clips=ASSETS/'animations/entity'/f'{file}.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        if actor=='storm_conductor':
            self.assertEqual(22,sum(b['name'].startswith('pipe_') for b in bones))
        if actor=='vaelkhor':
            parts={bone['name']:bone for bone in bones}
            self.assertEqual('palm_right',parts['halberd']['parent'])
            for i in range(4):
                self.assertEqual('halberd',parts[f'finger_right{i}']['parent'])
        if actor=='tribulation_herald':
            parts={bone['name']:bone for bone in bones}
            self.assertEqual('right_palm',parts['staff']['parent'])
            self.assertEqual(parts['staff']['pivot'],parts['right_palm']['pivot'])
            self.assertEqual('staff',parts['chime']['parent'])
            self.assertEqual(9,sum(b.get('parent')=='dial' for b in bones))
        if actor=='tide_scribe':
            parts={bone['name']:bone for bone in bones}
            for side,item in [('left','scroll'),('right','quill')]:
                self.assertEqual('arm_'+side+'_3_2',parts[item]['parent'])
                tip=parts['arm_'+side+'_3_3']
                self.assertEqual(item,tip['parent'])
                self.assertEqual(tip['pivot'],parts[item]['pivot'])
        points={b['name']:[p for c in b.get('cubes',[]) for p in vertices(c)] for b in bones}
        for name,action in book.items():
            # Defeat disperses the whorl and deposits the Herald's tablets.
            # The Scribe sinks below the waterline.
            if actor in ('riftcaller','tribulation_herald','tide_scribe') and name.endswith('.die'):continue
            with self.subTest(clip=name):
                for k in range(49):
                    time=k*action['animation_length']/48
                    world={None:(0.,1.,0.,0.)}
                    floor=100.
                    planted=0
                    for bone in bones:
                        key=bone['name']
                        channels=action['bones'].get(key,{})
                        row=ordinate(world[bone.get('parent')],bone,channels,time)
                        world[key]=row
                        a,b,c,d=row
                        if actor=='star_eater' and key=='pupil' and name.endswith('.idle'):
                            self.assertAlmostEqual((b*26.15-c*7.24+d)*.93/16,1.52,delta=.104)
                        if actor=='archivist' and key=='gaze' and name.endswith('.idle'):
                            self.assertAlmostEqual((b*28.67-c*6.87+d)*1.12/16,2.05,delta=.15)
                        if actor=='nyxara' and key=='mask' and name.endswith('.idle'):
                            self.assertAlmostEqual((b*34.94-c*9.47+d)/16,2.68,delta=.135)
                        low=min((a*x+b*y+c*z+d for x,y,z in points[key]),default=100.)
                        self.assertGreater(low,.01 if actor=='frost_wyrmling' else .16,(key,time))
                        if key.startswith('toe_') and low<.27:planted+=1
                        floor=min(floor,low)
                    if actor=='frost_wyrmling':
                        if name.endswith(('.idle','.bed')):self.assertEqual(planted,4)
                        if name.endswith('.walk'):self.assertGreaterEqual(planted,2)
                    if name.endswith('.idle'):
                        self.assertLess(floor,3.51,time)


if __name__=='__main__':
    unittest.main()
