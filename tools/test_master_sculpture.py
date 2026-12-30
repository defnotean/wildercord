"""Validate the fitted suits and their checked-in runtime assets.
Run from the checkout with python tools/test_master_sculpture.py.
"""
import json
from math import isfinite, dist
from pathlib import Path
import unittest
from PIL import Image

from master_measures import MEASURES
from master_tailor import make
from regalia_art import SCHOOLS

ASSETS=Path(__file__).resolve().parents[1]/'src/main/resources/assets/wildercord'


def ring(params,y):
    x,z,w,d,r,rise,fall=params
    w,d=w*.5,d*.5
    assert 0<r<min(w,d)
    corners=((r-w,-d),(w-r,-d),(w,r-d),(w,d-r),
             (w-r,d),(r-w,d),(-w,d-r),(-w,r-d))
    return [(x+i,y+i*rise+j*fall,z+j) for i,j in corners]


def normal(a,b,c):
    x,y,z=(b[i]-a[i] for i in range(3))
    u,v,w=(c[i]-a[i] for i in range(3))
    return y*w-z*v,z*u-x*w,x*v-y*u


def folded(row):
    # Match MasterCarving's side-face winding. A slanted end can
    # cross its neighbour even if each individual ring is well formed.
    lo,hi=ring(row[34:41],0),ring(row[41:48],row[5])
    for i,j in zip(range(8),(1,2,3,4,5,6,7,0)):
        a,b,c,d=lo[i],hi[i],hi[j],lo[j]
        p=normal(a,b,c)
        q=normal(a,c,d)
        if sum(u*v for u,v in zip(p,q))<=0:return True
    return False


class FittedTeacherTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bodies={name:make(name) for name in SCHOOLS}

    def test_roster(self):
        self.assertEqual(set(SCHOOLS),set(MEASURES))
        self.assertEqual(len(SCHOOLS),len(set(MEASURES.values())))
        for name,body in self.bodies.items():
            suit=body.pack()
            with self.subTest(name=name):
                self.assertEqual(suit.get('anatomy'),list(MEASURES[name][:11]))
                self.assertNotIn('sword',suit)
                for side in ('_l','_r'):
                    for bone in ('arm','forearm','leg','shin','coat'):
                        self.assertTrue(any(len(r)==48 for r in suit[bone+side]),bone)
                    hand=suit['hand'+side]
                    self.assertTrue(any(r[0]&16 for r in hand))
                    self.assertTrue(any(r[0]&32 for r in hand))
                    self.assertTrue(all((r[0]&48) in (16,32) for r in hand))
                if name!='iron':
                    self.assertTrue(any(r[0]&1 for r in suit['head']))
                    self.assertTrue(any(r[0]&2 for r in suit['head']))

    def test_dune_has_no_free_floating_ribbon_tips(self):
        # The three strips start together at the knot. Capsule lengths
        # already include the overlap, so every tip must belong to the
        # same connected set, even before the wind rotates that bone.
        ribbon=self.bodies['dune'].pack()['band_tails']
        centers=[[a+w*.5 for a,w in zip(box[1:4],box[4:7])] for box in ribbon]
        connected={0}
        while True:
            reached={j for j,row in enumerate(ribbon) if any(
                dist(centers[i],centers[j]) <= (row[5]+ribbon[i][5])*.5+.01
                for i in connected)}
            if reached==connected:break
            connected=reached
        self.assertEqual(set(range(len(ribbon))),connected)

    def test_closed_surfaces(self):
        for name,body in self.bodies.items():
            suit=body.pack()
            for part,rows in suit.items():
                if part=='anatomy':continue
                for j,row in enumerate(rows):
                    with self.subTest(name=name,part=part,index=j):
                        self.assertIn(len(row),(34,48))
                        self.assertTrue(all(map(isfinite,row)))
                        self.assertGreater(min(row[4:7]),0)
                        for k in range(10,34,4):
                            x,y,w,h=row[k:k+4]
                            self.assertTrue(0<=x<x+w<=512 and 0<=y<y+h<=512)
                        if len(row)==48:
                            self.assertFalse(folded(row),str(row[34:]))

    def test_generated_models_and_light_masks(self):
        cloth=ASSETS/'textures/entity/master_rig/dress'
        for name,body in self.bodies.items():
            with self.subTest(name=name):
                on_disk=json.loads((ASSETS/'rigs/dress'/f'{name}.json').read_text(encoding='utf8'))
                self.assertEqual(body.pack(),on_disk)
                for suffix,layer in (('','skin'),('_light','inlay')):
                    with Image.open(cloth/f'{name}{suffix}.png') as img:
                        self.assertEqual(img.size,(512,512))
                        self.assertIsNotNone(img.getbbox())
                        self.assertTrue(img.tobytes()==body.r.skin.textures[layer].tobytes(),suffix)


if __name__=='__main__':
    unittest.main()
