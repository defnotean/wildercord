"""Sample articulated hooves and pads on the exported encounter timelines."""
from math import atan2, degrees, dist
import json
import unittest

from test_wing_balance import ASSETS, ordinate, vertices


def sampled(stem,count=48):
    family='trials' if stem=='kharvok' else 'overhaul'
    p=ASSETS/'models/entity'/family/f'{stem}.geo.json'
    q=ASSETS/'animations/entity'/family/f'{stem}.animation.json'
    bones=json.loads(p.read_bytes())['minecraft:geometry'][0]['bones']
    clips=json.loads(q.read_bytes())['animations']
    points={b['name']:[p for c in b.get('cubes',[]) for p in vertices(c)] for b in bones}
    for name,clip in clips.items():
        times={i*clip['animation_length']/count for i in range(count+1)}
        if not clip['loop']:times.update((.61,1.))
        for t in sorted(times):
            world={None:(0.,1.,0.,0.)}
            lows={}
            for b in bones:
                key=b['name']
                row=ordinate(world[b.get('parent')],b,clip['bones'].get(key,{}),t)
                world[key]=row
                a,y,c,d=row
                lows[key]=min((a*i+y*j+c*k+d for i,j,k in points[key]),default=100.)
            yield name.split('.')[-1],t,lows


class BeastContactsTest(unittest.TestCase):
    def test_terrace_supports(self):
        for clip,t,low in sampled('root_guardian',96):
            with self.subTest(clip=clip,second=t):
                self.assertGreater(min(low.values()),.01,min(low,key=low.get))
                feet=[y for n,y in low.items() if n.startswith('pad_')]
                self.assertEqual(len(feet),4)
                self.assertGreaterEqual(sum(y<.38 for y in feet),2)
                if clip in ('idle','open','m3','m4','m8'):
                    self.assertLess(max(feet),.38)
                if clip in ('m2','m5') and t==.61:
                    lead,brace=('right','left') if clip=='m2' else ('left','right')
                    self.assertLess(low['pad_'+brace+'0'],.38)
                    self.assertGreater(low['pad_'+lead+'0'],6)
                if clip in ('m1','m2','m5','m6','m7','m9') and t==1:
                    self.assertLess(max(feet),.39)

    def test_barrow_lantern_and_digging_blade(self):
        for clip,t,low in sampled('gravekeeper'):
            with self.subTest(clip=clip,second=t):
                shovel=low.pop('spade')
                # A blow from above, the buried hands and the rite
                # plant only the digging edge. The chain, cage and
                # tattered silk remain above the floor as it lands.
                self.assertGreater(min(low.values()),.23,min(low,key=low.get))
                if clip in ('m7','m8','m12'):
                    if t==1:
                        self.assertLess(shovel,-1.7)
                        self.assertGreater(shovel,-2.24)
                else:self.assertGreater(shovel,.2)
                if clip=='m9' and t==1:self.assertLess(shovel,1.)
        geo=ASSETS/'models/entity/overhaul/gravekeeper.geo.json'
        clips=ASSETS/'animations/entity/overhaul/gravekeeper.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        for key,clip in book.items():
            for i in range(97):
                t=i*clip['animation_length']/96
                world={None:(0.,1.,0.,0.)}
                for b in bones:
                    name=b['name']
                    row=ordinate(world[b.get('parent')],b,clip['bones'].get(name,{}),t)
                    world[name]=row
                    if name=='censer':
                        self.assertGreater(row[1],.84,(key,t))
                    if name=='gaze' and key.endswith('.idle'):
                        a,y,c,d=row
                        self.assertAlmostEqual((32.1*y-c*7.41+d)*.98/16,2.05,delta=.124)

    def test_tripods(self):
        for clip,t,low in sampled('kharvok',96):
            with self.subTest(clip=clip,second=t):
                spikes=[y for n,y in low.items() if n.startswith('talon_')]
                self.assertEqual(len(spikes),6)
                edge=low.pop('edge')
                self.assertGreater(min(low.values()),.02,min(low,key=low.get))
                planted=sum(y<.2 for y in spikes)
                if clip=='stride':self.assertGreaterEqual(planted,3)
                elif clip=='anvil_shatter':
                    self.assertGreaterEqual(planted,4)
                    if t==1:
                        self.assertEqual(planted,6)
                        self.assertLess(edge,0)  # Head deliberately bites into the floor.
                else:self.assertEqual(planted,6)
                if clip!='anvil_shatter':self.assertGreater(edge,.1)

    def test_elder_bracing_and_stamping(self):
        for clip,t,low in sampled('giant_elder'):
            with self.subTest(clip=clip,second=t):
                self.assertGreater(min(low.values()),.01,min(low,key=low.get))
                left,right=low['roots_left'],low['roots_right']
                if clip!='die':self.assertLess(min(left,right),.2)
                if clip=='m1' and t==.61:self.assertGreater(right,6)
                if clip=='m1' and t==1:self.assertLess(right,.2)
                if clip in ('m4','m8','m9','m27') and t==1:
                    for side in ('left','right'):
                        fingers=[low[f'{side}_twig_{i}'] for i in range(4)]
                        self.assertLess(min(fingers),.21)

    def test_piston_and_heaving_knuckles(self):
        for clip,t,low in sampled('cinder_warden'):
            with self.subTest(clip=clip,second=t):
                self.assertGreaterEqual(min(low.values()),-.01,min(low,key=low.get))
                fists=[low[n+'_knuckle_'+str(i)] for n in ('left','right') for i in range(4)]
                if clip=='idle':self.assertLess(max(fists),.01)
                if clip=='walk':self.assertLess(min(fists),.01)
                if clip=='hammerfall' and t==.61:self.assertGreater(min(fists),40)
                if clip=='spent_slump' or clip=='hammerfall' and t==1:
                    self.assertLess(max(fists),.12)
                if clip in ('seam','knuckle_run') and t==1:
                    self.assertLess(max(fists[4:]),.11)

    def test_crucibles_and_boots(self):
        for clip,t,low in sampled('giant_colossus'):
            with self.subTest(clip=clip,second=t):
                self.assertGreater(min(low.values()),.01,min(low,key=low.get))
                legs=[low['sole_'+n] for n in ('left','right')]
                fists=[low['crucible_'+n] for n in ('left','right')]
                if clip!='die':self.assertLess(min(legs),.21)
                if clip=='idle':self.assertLess(max(fists),.2)
                if clip=='walk':self.assertLess(min(fists),.28)
                if clip=='m1' and t==.61:self.assertGreater(legs[1],6)
                if clip=='m1' and t==1:self.assertLess(legs[1],.2)
                if clip=='m8' and t==.61:self.assertGreater(min(fists),49.)
                if clip in ('m4','m8','m9','m27') and t==1:
                    self.assertLess(max(fists),.2)

    def test_hammer_cloud_and_lodged_knuckles(self):
        geo=ASSETS/'models/entity/overhaul/giant_colossus.geo.json'
        clips=ASSETS/'animations/entity/overhaul/giant_colossus.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        axes=((1.,0.,0.,0.),(0.,1.,0.,0.),(0.,0.,1.,0.))
        # BrambleGiantFight marks the first hit at half-width + 1.
        # The held cloud of a lodged fist is another fifth of a block out.
        for key,t in (('m8',1),('m9',.2),('m9',.79),('m9',1),('m9',1.31)):
            world={None:axes}
            tracks=book['animation.giant_colossus.'+key]['bones']
            strikes=[]
            for b in bones:
                n=b['name']
                rows=tuple(ordinate(row,b,tracks.get(n,{}),t) for row in world[b.get('parent')])
                world[n]=rows
                if n.startswith('crucible_'):
                    points=[tuple((a*x+b*y+c*z+d)*1.64/16 for a,b,c,d in rows)
                            for box in b['cubes'] for x,y,z in vertices(box)]
                    x,y,z=min(points,key=lambda p:p[1])
                    self.assertLess(abs(x),1.6)
                    self.assertLess(y,.022)
                    self.assertAlmostEqual(-z,2.625 if key=='m9' else 2.425,delta=.009)
                    strikes.append(x)
            self.assertEqual(2,len(strikes))
            self.assertLess(strikes[0]*strikes[1],0)

    def test_pride_stances(self):
        for clip,t,low in sampled('giant_matriarch'):
            with self.subTest(clip=clip,second=t):
                self.assertGreater(min(low.values()),.02,min(low,key=low.get))
                pads=[y for n,y in low.items() if n.startswith('pad_')]
                if clip in ('idle','m6','m28'):
                    self.assertLess(max(pads),.23)
                if clip=='walk':
                    self.assertGreaterEqual(sum(y<.23 for y in pads),2)
                if clip in ('m3','m26') and t==1:
                    lead,brace=('right','left') if clip=='m3' else ('left','right')
                    self.assertLess(low['pad_fore_'+brace],.23)
                    self.assertGreater(low['pad_fore_'+lead],5.7)

    def test_muzzle_sweeps_in_both_directions(self):
        geo=ASSETS/'models/entity/overhaul/giant_matriarch.geo.json'
        clips=ASSETS/'animations/entity/overhaul/giant_matriarch.animation.json'
        bones=json.loads(geo.read_bytes())['minecraft:geometry'][0]['bones']
        book=json.loads(clips.read_bytes())['animations']
        chain={'root','croup','ribs','mantle','face','jaw'}
        axes=((1.,0.,0.,0.),(0.,1.,0.,0.),(0.,0.,1.,0.))
        for side,key in ((1,'m6'),(-1,'m28')):
            tracks=book['animation.giant_matriarch.'+key]['bones']
            for tick in range(31):
                t=1+tick/20
                world={None:axes}
                for b in bones:
                    n=b['name']
                    if n in chain:
                        world[n]=tuple(ordinate(row,b,tracks.get(n,{}),t) for row in world[b.get('parent')])
                face=world['face']
                direction=degrees(atan2(-face[0][2],face[2][2]))
                mouth=tuple((18.53*b-32.53*c+d)*1.03/16 for a,b,c,d in face)
                self.assertAlmostEqual(direction,side*(3*tick-45),delta=.01)
                self.assertLess(dist(mouth,(0,2.85*.65,-1.85)),.001)
                self.assertGreater(world['jaw'][1][2]-face[1][2],.45)

    def test_stag_changing_support(self):
        high=0
        for clip,t,low in sampled('ashen_stag'):
            with self.subTest(clip=clip,second=t):
                self.assertGreater(min(low.values()),.01,min(low,key=low.get))
                hooves=[y for n,y in low.items() if n.startswith('hoof_')]
                if clip=='idle':
                    high=max(high,low['hoof_right0'])
                    self.assertGreaterEqual(sum(y<.23 for y in hooves),3)
                if clip=='walk':
                    self.assertGreaterEqual(sum(y<.24 for y in hooves),2)
                if clip=='bed':
                    self.assertLess(low['limb_left0'],.21)
                    self.assertLess(low['limb_right0'],.21)
                if clip=='m5' and t==1:
                    for side in ('left','right'):
                        self.assertLess(low['hoof_'+side+'0'],.23)
                        self.assertGreater(low['hoof_'+side+'1'],19)
                if clip=='m6' and t==.61:
                    for side in ('left','right'):
                        self.assertLess(low['hoof_'+side+'1'],.23)
                        self.assertGreater(low['hoof_'+side+'0'],17)
        self.assertGreater(high,3.7)


if __name__=='__main__':
    unittest.main()
