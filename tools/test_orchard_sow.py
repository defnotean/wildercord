"""Run after python tools/orchard_sow.py to check the five orchard stages."""
import json
from math import cos,radians,sin
from pathlib import Path
import unittest
from PIL import Image
from folk_vigil import buttercup
from test_oath_steps import sample, pose

ASSETS=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'


class OrchardSowTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.pig=buttercup()
        cls.clips={n.split('.')[-1]:c.tracks for n,c in cls.pig.clips.items()}

    def test_packed_body_texture_and_clips(self):
        model=self.pig
        stem=model.stem
        self.assertEqual(stem,'folk/buttercup')
        geo=json.loads((ASSETS/'models/entity'/f'{stem}.geo.json').read_text(encoding='utf8'))
        self.assertEqual(geo['minecraft:geometry'][0]['bones'],[j.data for j in model.joints.values()])
        anim=json.loads((ASSETS/'animations/entity'/f'{stem}.animation.json').read_text(encoding='utf8'))
        self.assertEqual(anim['animations'],{n:c.export() for n,c in model.clips.items()})
        with Image.open(ASSETS/'textures/entity'/f'{stem}.png') as loaded:
            self.assertEqual(loaded.convert('RGBA').tobytes(),model.skin.textures['skin'].tobytes())

    def test_bedside_expression(self):
        self.assertEqual(set(self.clips),{'cold','awake','standing','idle','walk'})
        for pose,tracks in self.clips.items():
            eyes=list(tracks['blink']['position'].values())
            self.assertLess(min(z for _,_,z in eyes),-1)
            self.assertEqual(pose=='cold',max(z for _,_,z in eyes)<0)
            for part in ('tail','head','bell','ear_1','ear_-1','fringe_1','fringe_-1'):
                self.assertGreater(len(tracks[part]['rotation']),2,part)


    def test_first_stand_tips_toward_the_keeper_without_burying_the_eye_or_bell(self):
        # Reconstruct the actual head, eyes and ringer. An ear tilt alone
        # won't turn the muzzle or bring the gaze back toward Pella.
        model=self.pig
        for i in range(121):
            t=3.84*i/120
            def at(name,p):
                while name:
                    joint=model.joints[name]
                    keys=self.clips['standing'].get(name,{})
                    p=pose(p,joint.point,sample(keys,'position',t),sample(keys,'rotation',t))
                    name=joint.data.get('parent')
                return p
            chin=at('head',(0,6.56,-7.61))
            muzzle=at('head',(0,10.11,-13.53))
            right=at('head',(2.79,12.18,-11.21))
            left=at('head',(-2.79,12.18,-11.21))
            bell=at('bell',(0,5.49,-7.67))
            self.assertGreater(muzzle[0],1.2)
            self.assertGreater(left[1]-right[1],.91)
            self.assertGreater(right[1],muzzle[1]+.35)
            self.assertGreater(chin[1]-bell[1],1.84)

    def test_the_sleeping_jaw_rests_beside_the_two_front_feet(self):
        # Follow the chin through its full ancestry. Checking only the root
        # or one toe misses the high jaw and floating belly in the old rest.
        model=self.pig
        def height(t,part,point):
            while part:
                joint=model.joints[part]
                keys=self.clips['cold'].get(part,{})
                point=pose(point,joint.point,sample(keys,'position',t),sample(keys,'rotation',t))
                part=joint.data.get('parent')
            return point[1]
        def base(name,t):
            cube=model.joints[name].boxes[0]
            dx,dz,width,depth,cut,*_=cube['wildercord_sections'][0]
            x,y,z=cube['origin']
            x+=cube['size'][0]/2+dx
            z+=cube['size'][2]/2+dz
            return min(height(t,name,(x+s*u,y,z+j*v)) for s in (-1,1) for j in (-1,1)
                       for u,v in ((width/2-cut,depth/2),(width/2,depth/2-cut)))
        for i in range(97):
            t=2.76*i/96
            self.assertTrue(0<base('head',t)<.38)
            for s in (-1,1):
                self.assertTrue(0<base('haunch_'+str(s),t)<.21)
                toe='hoof_'+str(s)+'_0'
                self.assertLess(sample(self.clips['cold'][toe],'position',t)[2],-3.9)
                self.assertEqual(sample(self.clips['standing'][toe],'position',t)[2],0)

    def test_folded_front_claws_leave_the_nose_and_eyes_clear(self):
        # Sample every rim of each moving claw in world space, including
        # the rotations on the pastern and the breathing of the root.
        for clip in self.pig.clips.values():
            if not any(k.startswith('toe_') for k in clip.tracks):
                continue
            for s in (-1,1):
                for i in (0,1):
                    name=f'toe_{s}_{i}'
                    joint=self.pig.joints[name]
                    self.assertEqual(joint.data['parent'],f'hoof_{s}_{i}')
                    for n in range(81):
                        t=n*clip.seconds/80
                        def moved(v):
                            b=name
                            while b:
                                parent=self.pig.joints[b]
                                keys=clip.tracks.get(b,{})
                                v=pose(v,parent.point,sample(keys,'position',t),sample(keys,'rotation',t))
                                b=parent.data.get('parent')
                            return v
                        for cube in joint.boxes:
                            x,y,z=cube['origin']
                            w,h,d=cube['size']
                            vertices=[]
                            for k,(dx,dz,width,depth,edge,*_) in enumerate(cube['wildercord_sections']):
                                for a in (-1,1):
                                    for b in (-1,1):
                                        for u,v in ((width/2-edge,depth/2),(width/2,depth/2-edge)):
                                            vertices.append(moved((x+w/2+dx+a*u,y+k*h,z+d/2+dz+b*v)))
                            low=min(v[1] for v in vertices)
                            self.assertTrue(.025<low<.115,(name,n,low))
                            self.assertLess(max(v[1] for v in vertices),1.83)
                            if not i:
                                self.assertGreater(min(s*v[0] for v in vertices),3.4)
                                self.assertLess(min(v[2] for v in vertices),-13.8)
        for label in ('cold','awake'):
            self.assertTrue(all('toe_'+str(s)+'_'+str(i) in self.clips[label]
                                for i in (0,1) for s in (-1,1)))

    def test_hooves_touch_the_bed_or_road(self):
        # At rest the hind heel touches first. In bed the edge of a
        # folded upper leg can be the lowest point instead of either toe.
        for label,clip in self.clips.items():
            for name,leg in self.pig.joints.items():
                if not name.startswith('hoof_'):continue
                low=[]
                for i,rotation in enumerate(clip[name]['rotation'].values()):
                    a=radians(rotation[0])
                    y0=leg.point[1]
                    def floor(cube,k):
                        _,dz,_,depth,*_=cube['wildercord_sections'][k]
                        y=cube['origin'][1]+k*cube['size'][1]
                        z=cube['origin'][2]+cube['size'][2]*.5+dz
                        return y0+(y-y0)*cos(a)-(z-leg.point[2])*sin(a)-depth*.5*abs(sin(a))
                    toe=self.pig.joints[name.replace('hoof_', 'toe_')]
                    cubes=leg.boxes if label in ('cold','awake') else leg.boxes+toe.boxes
                    base=min(floor(cube,k) for cube in cubes for k in (0,1))
                    root=list(clip['root']['position'].values())[i*(2 if label=='walk' else 1)][1]
                    shift=list(clip[name]['position'].values())[i][1]
                    low.append(base+root+shift)
                self.assertGreater(min(low),0,(label,name))
                self.assertLess(min(low),.15,(label,name))
                if label=='walk':self.assertGreater(max(low),.67)
                else:self.assertLess(max(low),.09,(label,name))


if __name__=='__main__':
    unittest.main()
