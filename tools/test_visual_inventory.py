"""Compare checked-in art with the roster and the coordinate systems used by the model builders."""
import json
import re
import unittest

from PIL import Image
import generate_assets as g
from inscription_art import drawings, marks_for
from regalia_art import RIGS, PALETTES, INSETS, OVERLAYS


class VisualInventoryTests(unittest.TestCase):
    def test_all_rune_masks_are_unique_and_visible(self):
        paths = drawings()
        self.assertEqual(set(paths), {r['path'] for r in g.read_runes()})
        seen = set()
        for name, strokes in paths.items():
            combined = set()
            for i, part in enumerate(marks_for(strokes, name in g.FUSED)):
                self.assertTrue(part, name)
                suffix = 'mark2' if i else 'mark'
                with Image.open(g.ASSETS / f'textures/particle/circle/{name}_{suffix}.png') as image:
                    pixels = {(x, y) for x in range(16) for y in range(16) if image.getpixel((x,y))[3]}
                self.assertEqual(pixels, part, name)
                combined.update(part)
            self.assertNotIn(frozenset(combined), seen, name)
            seen.add(frozenset(combined))

    def test_motion_has_original_readable_sprites_for_every_builtin(self):
        from spell_sprites import DESIGNS, sprite
        table = (g.ASSETS.parents[1] / 'wildercord-motion.txt').read_text(encoding='utf8')
        entries = [r.split() for r in table.splitlines() if r and not r.startswith('#')]
        self.assertEqual({r[0] for r in entries}, {r['path'] for r in g.read_runes()})
        self.assertEqual(len(entries), len({r[0] for r in entries}))
        self.assertEqual(len(entries), len({tuple(r[1:]) for r in entries}))
        self.assertEqual({r[i] for r in entries for i in (1, 3)}, set(DESIGNS))
        seen = set()
        for name in DESIGNS:
            with Image.open(g.ASSETS / f'textures/particle/magic/{name}.png') as image:
                self.assertEqual(sprite(name).tobytes(), image.tobytes(), name)
                self.assertEqual(image.size, (32, 32))
                shape = bytes(p >= 96 for p in image.getchannel('A').tobytes())
                self.assertNotIn(shape, seen, name)
                self.assertGreater(sum(shape), 32, name)
                self.assertLess(sum(shape), 700, name)
                seen.add(shape)

    def test_gem_pictograms_survive_inventory_scale(self):
        from inscription_art import crest
        from rune_glyphs import DESIGNS
        names = {r['path'] for r in g.read_runes()}
        self.assertFalse(DESIGNS.keys() - names)
        seen = {}
        for name in names:
            mask = crest(name)
            for size in (32,16):
                mark = mask.resize((size,size),Image.Resampling.BOX)
                bitmap = bytes(t >= 78 for t in mark.tobytes())
                self.assertGreater(sum(bitmap), 5, name)
                self.assertTrue(bitmap not in seen, f'{name} matches {seen.get(bitmap)} at {size}px')
                seen[bitmap] = name

    def test_wardrobe_uses_matching_layers(self):
        from keepsake_art import box, PARTS, MATERIALS, wardrobe
        root = g.ASSETS/'textures/entity/equipment'
        self.assertEqual({p.stem for p in (root/'humanoid').glob('*.png')}, set(MATERIALS))
        for path in root.rglob('*.png'):
            if path.stem not in MATERIALS:
                continue
            inner = path.parent.name == 'humanoid_leggings'
            with Image.open(path) as image:
                self.assertEqual(image.size,(128,64),path)
                self.assertEqual(image.tobytes(),wardrobe(path.stem,inner).tobytes(),path)
                alpha = image.getchannel('A')
                for part,uv in PARTS.items():
                    x,y,w,h = box(*uv)['front']
                    face = alpha.crop((2*x,2*y,2*(x+w),2*(y+h)))
                    if inner and part in ('helm','arm'):
                        self.assertIsNone(face.getbbox(),path)
                    if not inner and part=='helm' and face.getbbox():
                        self.assertIn(0,face.crop((3,6,13,12)).tobytes(),path)
                    if not inner and part=='leg' and path.stem!='reedwater' and face.getbbox():
                        self.assertIsNone(face.crop((0,0,8,8)).getbbox(),path)

    def test_sprites_never_cross_frame_boundaries(self):
        for path in (g.ASSETS / 'textures/item').rglob('*.png'):
            with Image.open(path) as image:
                self.assertEqual(image.width, 32, path)
                self.assertEqual(image.height % image.width, 0, path)
                self.assertEqual(path.with_suffix('.png.mcmeta').exists(), image.height>image.width, path)
                for y in range(0,image.height,image.width):
                    self.assertIsNotNone(image.crop((0,y,image.width,y+image.width)).getbbox(), path)

    def test_model_swatch_and_uv(self):
        for name in PALETTES:
            if name == 'rootcoil_serpent/skin':
                continue
            with Image.open(g.ASSETS / ('textures/entity/'+name+'.png')) as image:
                w,h = image.size
                if name in INSETS:
                    w -= 256
                    self.assertEqual(image.crop((w,0,w+256,128)).getchannel('A').getextrema(),(255,255),name)
                    h = 64 if name in ('star_eater','sandmaw_wyrm','timbermaul_bear','storm_conductor','root_guardian','tide_scribe','bramblewalker','gloomstalker','gravekeeper') else h
                    root = g.ASSETS/'textures/entity'
                    glow = root / (name.removesuffix('/skin')+('/glow.png' if '/' in name else '_glow.png'))
                    overlays = [root / (name+'_'+key+'.png') for key in OVERLAYS.get(name,())]
                    if glow.exists():
                        overlays.append(glow)
                    for layer in overlays:
                        with Image.open(layer) as other:
                            self.assertEqual(image.size,other.size,layer)
                v = 20 if name=='gravekeeper' else h-12
                swatch = image.crop((w-20,v,w,v+12))
                self.assertEqual(swatch.getchannel('A').getextrema(),(255,255),name)
        for name in RIGS:
            self.check_rig(name)

    def check_rig(self,name):
        model = json.loads((g.ASSETS / ('models/entity/'+name+'.geo.json')).read_text())
        geo = model['minecraft:geometry'][0]
        desc = geo['description']
        size = (desc['texture_width'],desc['texture_height'])
        path = g.ASSETS / ('textures/entity/'+name)
        images = {}
        masks = RIGS[name]
        for layer in ('',*masks):
            with Image.open(str(path)+('_' if layer else '')+layer+'.png') as image:
                self.assertEqual(image.size,size,name)
                images[layer]=image.getchannel('A').copy()
        lit={key:0 for key in masks}
        names=set()
        edges=0
        for bone in geo['bones']:
            if names:
                self.assertIn(bone['parent'],names,name)
            self.assertNotIn(bone['name'],names,name)
            names.add(bone['name'])
            for cube in bone.get('cubes',[]):
                self.assertGreater(min(cube['size']),0)
                self.assertEqual(len(cube['uv']),6)
                for face in cube['uv'].values():
                    u,v=face['uv']
                    w,h=face['uv_size']
                    self.assertTrue(0<=u<u+w<=size[0] and 0<=v<v+h<=size[1],name)
                    area=(u,v,u+w,v+h)
                    self.assertEqual(images[''].crop(area).getextrema(),(255,255),name)
                    for key in masks:
                        if images[key].crop(area).getbbox():
                            lit[key]+=1
                    edges+=1
        for k,v in lit.items():
            self.assertGreaterEqual(v,12,(name,k))
            self.assertLess(v,edges*.6,(name,k))
        clips=json.loads((g.ASSETS/f'animations/entity/{name}.animation.json').read_text())['animations']
        self.assertGreaterEqual(len(clips),5,name)
        moving=set()
        for clip in clips.values():
            self.assertGreater(clip['animation_length'],0,name)
            for key,paths in clip['bones'].items():
                self.assertIn(key,names,name)
                moving.add(key)
                for track in paths.values():
                    times=list(map(float,track))
                    self.assertEqual(sorted(times),times)
                    self.assertEqual(times[0],0)
                    self.assertAlmostEqual(times[-1],clip['animation_length'],places=4)
                    if clip['loop']:
                        self.assertEqual(list(track.values())[0],list(track.values())[-1],(name,key))
        self.assertGreaterEqual(len(moving),12,name)

    def test_all_sword_schools_are_equipped(self):
        from regalia_art import FITTINGS, SCHOOLS
        self.assertEqual(set(FITTINGS),set(SCHOOLS))
        source = (g.ROOT/'src/client/java/dev/wildercord/client/auraworld/MasterAttire.java').read_text(encoding='utf8')
        self.assertCountEqual(re.findall(r'case "(\w+)" ->',source), SCHOOLS)
        for name in SCHOOLS:
            with Image.open(g.ASSETS/f'textures/entity/master_regalia/{name}.png') as image:
                self.assertEqual(image.size,(256,128))
                self.assertEqual(image.getchannel('A').getextrema(),(255,255))
        for layer in ['skin','glow']:
            with Image.open(g.ASSETS/f'textures/entity/rootcoil_serpent/{layer}.png') as image:
                self.assertEqual(image.size,(384,128))

    def test_world_pieces_have_a_design(self):
        root = g.ROOT / 'src/main/java/dev/wildercord/world'
        pieces = {p.stem for p in root.rglob('*Piece.java') if 'void postProcess(' in p.read_text(encoding='utf8')}
        designs = re.findall(r'"(\w+Piece)"', (root/'ArchitecturalDetail.java').read_text(encoding='utf8'))
        # The school court paints a complete palace and lower campus from
        # two plans. Verify the renderer, dispatch and each palace builder.
        from regalia_art import SCHOOLS
        masters = root / 'sites/masters'
        court = (masters/'SchoolCourtPiece.java').read_text(encoding='utf8')
        plan = (masters/'SchoolPlan.java').read_text(encoding='utf8')
        self.assertIn('SchoolPlan.campus(school)', court)
        self.assertIn('SchoolPlan.of(school)', court)
        self.assertIn('SectCampus.build(drawing,name)', plan)
        schools = []
        for names, palace in re.findall(r'case (.+?) -> (\w+Palace)\.raise\(', plan):
            schools.extend(re.findall(r'"(\w+)"', names))
            self.assertIn('void raise(', (masters/(palace+'.java')).read_text(encoding='utf8'))
        self.assertCountEqual(schools, SCHOOLS)
        self.assertCountEqual(pieces, designs + ['OathholdAnchorPiece','OathholdSectorPiece','SchoolCourtPiece'])
        self.assertIn('ArchitecturalDetail.inlay', (root/'sites/oathhold/OathholdCanvas.java').read_text(encoding='utf8'))

    def test_inventory_sprites_and_dye_masks(self):
        root = g.ASSETS/'textures/item'
        seen = {}
        for path in sorted(root.rglob('*.png')):
            with Image.open(path) as src:
                image = src.convert('RGBA')
            name = path.relative_to(root).as_posix()
            data = image.tobytes()
            self.assertTrue(data not in seen,f"{name} duplicates {seen.get(data)}")
            seen[data] = name
            if path.stem.endswith('backpack'):
                r,green,b,_ = image.split()
                self.assertEqual(r.tobytes(),green.tobytes(),name)
                self.assertEqual(green.tobytes(),b.tobytes(),name)
            if image.height > 32:
                frames = {image.crop((0,i,32,i+32)).tobytes() for i in range(0,image.height,32)}
                self.assertGreater(len(frames),1,name)

    def test_loaded_items_and_quest_text(self):
        # A JSON in models/item alone doesn't put a model into the item registry.
        models = {p.stem for p in (g.ASSETS/'models/item').glob('*.json')
                  if not p.stem.endswith(('_held','_in_hand'))}
        defs = {p.stem for p in (g.ASSETS/'items').glob('*.json')}
        self.assertFalse(models - defs, models - defs)
        lang = json.loads((g.ASSETS/'lang/en_us.json').read_text(encoding='utf8'))
        root = g.ROOT / 'src/main/java/dev/wildercord'
        files = [*(root/'content').glob('SacredPig*.java'), root/'folk/Pella.java']
        script = '\n'.join(source.read_text(encoding='utf8') for source in files)
        # Direct translations, plus the actual keys expanded by the
        # quest's text() and Pella's ask() helpers.
        keys = set(re.findall(r'Component\.translatable\("([^"]+)"\s*[,)]', script))
        prefix = 'message.wildercord.sacred_pig.'
        self.assertIn('Component.translatable("'+prefix+'"+key,args)', script)
        suffixes = set(re.findall(r'\btext\("([^"]+)"\s*[,)]', script))
        suffixes.update('ask.' + k for k in re.findall(r'\bask\("([^"]+)"', script))
        suffixes.update(['twice','work','done','absent'])
        stages = (root/'content/Buttercup.java').read_text(encoding='utf8')
        remedies = re.findall(r'[A-Z_]+\("(\w+)",[1-9]\d*\)', stages)
        self.assertEqual(remedies, ['cold', 'awake', 'standing'])
        suffixes.update(section+key for key in remedies for section in ('','ask.','bed.'))
        suffixes.update('progress.'+key for key in remedies[:-1])
        keys.update(prefix+s for s in suffixes)
        self.assertFalse(keys-lang.keys(), sorted(keys-lang.keys()))
        self.assertTrue(all(lang[key].strip() for key in keys))
        for body in ('inventory','armor','offhand','cursor'):
            self.assertIn(body,lang['message.wildercord.sacred_pig.line3'])
        self.assertIn('30 seconds',lang['message.wildercord.sacred_pig.confirm'])
        self.assertEqual(lang['message.wildercord.sacred_pig_map.found'].count('%s'),2)

    def test_all_sixteen_handles_are_individually_built(self):
        from master_forge import Forge,DESIGNS,fit_tang
        stored=json.loads((g.ASSETS/'rigs/master_blades.json').read_text())
        bindings,weights=set(),set()
        for forge in DESIGNS:
            name=forge.__name__
            with self.subTest(school=name):
                # Compare at identical radius before the individual grip
                # lengths are applied. Dye alone cannot change these points.
                core=Forge(name)
                core.wrap(1.)
                binding=frozenset(core.points)
                self.assertNotIn(binding,bindings)
                bindings.add(binding)
                self.assertGreater(len(binding),100)
                rear=Forge(name)
                rear.pommel()
                weight=frozenset(rear.points)
                self.assertNotIn(weight,weights)
                weights.add(weight)
                self.assertLess(max(y for x,y,z in weight),-5)
                model=Forge(name)
                model.hilt(name in ('iron','stone','tide','dawn'))
                model.steel=len(model.faces)
                forge(model)
                fit_tang(model)
                mesh=stored[name]
                self.assertEqual((mesh['steel'],mesh['stop']),(model.steel,model.stop))
                self.assertTrue(all(tuple(p)==q for p,q in zip(mesh['points'],model.points,strict=True)))
                self.assertTrue(all(tuple(f)==q for f,q in zip(mesh['faces'],model.faces,strict=True)))
                self.assertGreater(min(model.points[i][1] for f in model.faces[model.steel:model.stop]
                                       for i in f[1:]),0)
        self.assertEqual(len(bindings),16)
        self.assertEqual(len(weights),16)

    def test_named_weapons_share_the_forged_surface_across_hands(self):
        from master_burnish import WIDTH
        from regalia_art import SCHOOLS
        assets=g.ASSETS
        rig=json.loads((assets/'rigs/master_blades.json').read_text())
        self.assertEqual(set(rig),set(SCHOOLS))
        with Image.open(assets/'textures/entity/master_rig/honed.png') as honed:
            for name,solid in rig.items():
                with self.subTest(name=name):
                    y=[p[1] for p in solid['points']]
                    self.assertLess(min(y),-12)
                    self.assertGreater(max(y),41)
                    model=json.loads((assets/f'models/item/master_blade/{name}_in_hand.json').read_text())
                    sprite=f'block/forge_{name}_fold'
                    self.assertEqual('wildercord:'+sprite,model['textures']['metal'])
                    used=set()
                    with Image.open(assets/f'textures/{sprite}.png') as item:
                        self.assertEqual((256,256),item.size)
                        for el in model['elements']:
                            for f in el['faces'].values():
                                self.assertEqual('#metal',f['texture'])
                                l,t,r,b=f['uv']
                                slot=int(l*16//WIDTH)
                                used.add(slot)
                                self.assertEqual(int(r*16//WIDTH),slot)
                                self.assertTrue(0<t<b<16)
                                self.assertEqual(slot in (8,9,10),el.get('light_emission',0)>0)
                        self.assertGreaterEqual(len(used),9)
                        for slot in used:
                            ox=slot*32
                            oy=solid['row']*256
                            band=honed.crop((ox,oy,ox+32,oy+256)).convert('RGBA')
                            self.assertEqual(band.resize((WIDTH,256),Image.Resampling.BOX).tobytes(),
                                item.crop((slot*WIDTH,0,(slot+1)*WIDTH,256)).convert('RGBA').tobytes())

    def test_both_hands_show_the_weapon_profile(self):
        from regalia_art import SCHOOLS, TRIM
        from armory_art import FOCUSES
        base = g.ASSETS/'models/item'
        names = ['master_blade/'+n for n in SCHOOLS]
        names += ['crucible_maul','sovereign_halberd','eclipse_twinblade','skyrend_glaive',
                  'tide_cleaver_harpoon','leviathan_glaive','tidecaller_conch','oathkeeper','bulwark_maul','lumenedge','fetchblade']
        names += [prefix+n+'_staff' for n in FOCUSES for prefix in ('','greater_')]
        for name in names:
            disp = json.loads((base/(name+'_in_hand.json')).read_text())['display']
            left, right = (disp['firstperson_'+s+'hand'] for s in ('left','right'))
            self.assertEqual(left['translation'],right['translation'],name)
            self.assertEqual(left['scale'],right['scale'],name)
            self.assertLess(abs(right['rotation'][1]),62,name)
            self.assertEqual(left['rotation'][1]-right['rotation'][1],180,name)
            self.assertEqual(left['rotation'][2],-right['rotation'][2],name)
        layers = g.ASSETS/'textures/entity/armor_trim'
        self.assertEqual(set(TRIM),{path.stem for path in layers.glob('*.png')})
        for name in TRIM:
            with Image.open(layers/(name+'.png')) as im:
                self.assertEqual(im.size,(256,128))
                self.assertEqual(im.getchannel('A').getextrema(),(255,255))

    def test_new_held_models(self):
        from regalia_art import SCHOOLS
        from armory_art import FOCUSES
        names = ['master_blade/'+n for n in SCHOOLS]
        names += ['crucible_maul','sovereign_halberd','eclipse_twinblade']
        names += [prefix+n+'_staff' for n in FOCUSES for prefix in ('','greater_')]
        seen = {}
        for name in names:
            entry = json.loads((g.ASSETS/f'items/{name}.json').read_text())['model']
            self.assertEqual(entry['fallback']['model'],f'wildercord:item/{name}_in_hand')
            model = json.loads((g.ASSETS/f'models/item/{name}_in_hand.json').read_text())
            shapes = tuple(tuple(e['from']+e['to']) for e in model['elements'])
            self.assertTrue(shapes not in seen,f"{name} duplicates {seen.get(shapes)}")
            seen[shapes] = name
            self.assertTrue(any(e.get('light_emission',0)>0 for e in model['elements']))
            for e in model['elements']:
                for a,b in zip(e['from'],e['to']):
                    self.assertTrue(-16<=a<b<=32,name)
                for face in e['faces'].values():
                    self.assertIn(face['texture'][1:],model['textures'],name)
                    self.assertTrue(all(0<=v<=16 for v in face['uv']),name)
