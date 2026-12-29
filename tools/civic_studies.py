"""Build a local comparison of Oathhold art and city-portraits captures.

Run with python tools/civic_studies.py --head 0123abcd --before 7dd0fa4d.
The gallery references unmodified local files. Keep the whole visual folder
together if moving it. Supply --review with a JSON object containing a head
and a notes object keyed by the study IDs, for observations on that build.
An optional angles object selects the closest camera per study, e.g.
{"head":"0123abcd","notes":{},"angles":{"guild_receptionist":"Reverse"}}.
If a matching city-crossings folder exists, add the same portrait subjects
at street distance and four instants during the walk. The older city-steps
suite uses different people and cannot supply these pairs.

Optional --portrait-run and --crossing-run point to the corresponding
artifacts/review/vps/<launchId> folders. These add verified display names,
rain continuity and travel from those client logs when available.
"""

import argparse
import json
import os
import re
from dataclasses import dataclass
from functools import lru_cache
from pathlib import Path
from statistics import median
from urllib.parse import quote

from PIL import Image


ROOT = Path(__file__).resolve().parents[1] / 'artifacts/review/visual'
SHEETS = ('oathhold-people', 'oathhold-people-2', 'oathhold-fish-sellers')


@dataclass(frozen=True)
class Study:
    key: str
    title: str
    first: int
    frame: tuple[int, int, int, int]
    focus: str
    angle: str = 'At rest'


# Left edge, crown, right edge and sole on each original sheet. Several
# hats cross the nominal halfway mark. Quartering the sheet clips them.
STUDIES = (
    Study('guild_receptionist', 'Guild clerk', 1, (7, 20, 383, 490),
          'The open book rests beside the waist. The blue bow and curls reach past the shoulder.'),
    Study('guild_master', 'Guild master', 0, (386, 10, 766, 490),
          'Check the weight of the fur mantle, the short boots and the lower tooth of the key.'),
    Study('blacksmith', 'Blacksmith', 0, (772, 13, 1174, 491),
          'The hammer rests on a raised shoulder. Tongs and a folded towel hang over scorched leather.'),
    Study('alchemist', 'Apothecary', 1, (1179, 12, 1535, 490),
          'One elbow cradles the bowl. A long scarf and a loose spray of wisteria trail behind the head.'),
    Study('baker', 'Baker', 1, (6, 514, 391, 1014),
          'The woven basket sits high on bare forearms, above a full skirt and a narrow wheat apron.'),
    Study('clothier', 'Clothier', 0, (395, 498, 750, 1014),
          'Long narrow shins, a bent rear elbow and a high chin give the tailor an upright silhouette.'),
    Study('fishmonger', 'Harbour fishmonger', 0, (754, 512, 1163, 1014),
          'The knitted cap tilts back. A loop of floats and netting balances one long fresh fish.'),
    Study('scholar', 'Scholar', 1, (1171, 502, 1534, 1014),
          'The book stack fits into one elbow. A low tassel hangs beside rounded curls and wire glasses.'),
    Study('banker', 'Exchange banker', 1, (4, 9, 367, 470),
          'The feather drops behind the ear. A fitted waist opens into a heavy green coat over short boots.'),
    Study('arena_promoter', 'Arena herald', 0, (371, 10, 755, 472),
          'An open palm leads the announcement. The raised horn, puffed breeches and flying cape fan out.', 'At work'),
    Study('artisan', 'Guild mason', 1, (760, 12, 1157, 472),
          'Compare the slope of the shoulders, the rolled plans and the low mallet beside the forward boot.'),
    Study('cleric', 'Cleric', 0, (1160, 3, 1534, 470),
          'The halo sits behind the turban. Broad sleeves gather at the forearm and the censer hangs free.'),
    Study('watchman', 'City watch', 1, (7, 485, 374, 1008),
          'The blue plume bends back from the helm above a long braid. The tabard tapers between staggered knees.'),
    Study('sweeper', 'Street sweeper', 0, (381, 493, 751, 1010),
          'The peaked cap hangs low at the back. Narrow knees and cropped trousers frame the pail and broom.'),
    Study('townsfolk', 'Market neighbour', 1, (755, 511, 1129, 1008),
          'Loose curls, turned sleeves and a checked cloth frame a fruit basket carried across the body.'),
    Study('noble', 'Court patron', 0, (1131, 487, 1535, 1008),
          'A tall chin, a low cane grip and a sloping ermine edge give the coat its long diagonal line.'),
    Study('quay_rain', 'Dockhand in rain gear', 0, (3, 35, 461, 869),
          'The broad teal brim and striped towel belong to the weather outfit. The saved dockhand keeps his own beard.', 'In rain'),
    Study('catch_1', 'Fan seller', 1, (462, 8, 887, 869),
          'A wide straw hat carries red knots and paired shell drops. The low fan leaves the mouth and eyes visible.'),
    Study('catch_2', 'Harbour pilot', 2, (889, 7, 1320, 870),
          'Coils of rope rise behind the high collar. A small brass balance falls below the edge of the coat.'),
    Study('catch_3', 'Crab diver', 3, (1322, 9, 1773, 869),
          'Gold goggles rest on a red scarf. The lamp hangs from the left hand and a crab pot rests behind the shoulder.'),
)


def revision(value):
    if not re.fullmatch('[a-f0-9]{7,40}', value):
        raise ValueError('Use the revision printed on the capture receipt')
    return value


def relative(path, output):
    return quote(Path(os.path.relpath(path, output.parent)).as_posix(), safe='/.')


def colour(rgb):
    return '#' + ''.join(f'{int(c):02x}' for c in rgb)


def framing(im):
    """Measure crown, sole and lateral centre without rewriting the image.

    The side cameras may include open sky, a neighbour's hat and several
    weapons. Find the contiguous shape around the central sitter before
    looking for the highest point. This includes the tip of a carried
    pole without using a neighbouring plume or spear to set the zoom.
    """
    width, height = im.size
    pixels = im.load()
    center = width//2
    step = max(1, height//220)
    span = min(center, int(height*.485))
    scan = range(center-span, center+span, step)
    wall = {x: pixels[x, height//70][:3] for x in scan}
    still = [rgb for rgb in wall.values() if rgb[2] < 192]
    base = tuple(median(axis) for axis in zip(*(still or wall.values())))

    def subject(x, y, paving):
        r, g, b = pixels[x, y][:3]
        if (r > 100 and b > 192 and b-r > 45):
            return False
        if paving and max(r, g, b) >= 67 and max(r, g, b)-min(r, g, b) <= 22:
            return False
        cr, cg, cb = base if wall[x][2] > 192 else wall[x]
        return max(abs(r-cr), abs(g-cg), abs(b-cb)) > 30

    # Ignore rain, floor seams and the shadow under the feet. Join
    # nearby fingers, straps and short gaps between a hand and a tool.
    groups = []
    rows = range(height//6, height*9//10, step*2)
    for x in scan:
        solid = 0
        for y in rows:
            if subject(x, y, True):
                solid += step*2
                if solid >= .041*height:
                    if not groups or x-groups[-1][1] > .032*height:
                        groups.append([x, x])
                    groups[-1][1] = x
                    break
    active = [(a, b) for a, b in groups if b-a > height*.12 and
              a <= center+height*.063 and b >= center-height*.063]
    left, right = max(active, key=lambda pair: pair[1]-pair[0],
                      default=(center-height*.19, center+height*.19))
    # A group running into the edge usually includes another trade.
    # Bound its contribution to the framing of the middle subject.
    if left == scan[0]:
        left = max(left, center-height*.42)
    if right == scan[-1]:
        right = min(right, center+height*.42)
    middle = max(center-height*.093, min(center+height*.093, (left+right)*.5))
    xs = [x for x in scan if left-.024*height <= x <= right+.024*height]

    def found(y, upper):
        run = 0
        for x in xs:
            if not subject(x, y, not upper):
                run = 0
                continue
            run += step
            if run >= height*(.012 if upper else .029):
                return True
        return False

    def border(rows, upper):
        run = 0
        for y in rows:
            run = run+1 if found(y, upper) else 0
            if run == 3:
                return y-2 if upper else y+3
        return 0 if upper else height

    top = border(range(0, height//3), True)
    bottom = border(range(height-1, height-height//3, -1), False)
    return top, bottom, base, round(100*middle/width, 4)


def layout(height, top, bottom):
    # Align crown and sole at 7 and 93 percent of the view. The same
    # scale applies in both dimensions, including very broad costumes.
    scale = 86 / (bottom-top)
    return round(scale*height, 4), round(7-scale*top, 4)


def artwork(source, output, index, study):
    path = source / 'reference' / (SHEETS[index//8] + '.png')
    with Image.open(path) as im:
        w, h = im.size
        # Coordinates come from the original 1536x1024 and 1774x887 sheets.
        if im.size != ((1536, 1024) if index < 16 else (1774, 887)):
            raise ValueError(f'Check the new panel boundaries in {path}')
        left, top, right, bottom = study.frame
        height, y = layout(h, top, bottom)
        corner = im.getpixel((left+5, top+3))[:3]
        clip = (100*max(0, top-3)/h, 100*(1-right/w),
                100*(1-min(h, bottom+3)/h), 100*left/w)
        return dict(src=relative(path, output), height=height, top=y,
                    x=round(50*(left+right)/w, 4), bg=colour(corner),
                    crop=' '.join(f'{n:.4f}%' for n in clip))


@lru_cache(maxsize=512)
def native(folder, key, output, wide=False):
    path = folder / f'build_city_{key}.png'
    if not path.is_file():
        raise FileNotFoundError(f'Missing city-portraits view {path}')
    if wide:
        return dict(src=relative(path, output), wide=True)
    with Image.open(path) as im:
        top, bottom, background, x = framing(im)
        height, y = layout(im.height, top, bottom)
        return dict(src=relative(path, output), height=height, top=y,
                    x=x, bg=colour(background))


def read_review(path, head, angles=None):
    if path is None:
        return {}
    raw = json.loads(path.read_text(encoding='utf-8-sig'))
    if raw['head'] != head:
        raise ValueError('The written comparison is for a different revision')
    notes = raw['notes']
    choices = raw.get('angles', {})
    if not isinstance(notes, dict) or not isinstance(choices, dict):
        raise ValueError('Use study IDs for the notes and camera choices')
    keys = set(notes) | set(choices)
    extra = keys - {study.key for study in STUDIES}
    for values in (notes, choices):
        if extra or not all(isinstance(v, str) and v.strip() for v in values.values()):
            raise ValueError(f'Check review notes and camera choices {sorted(extra)}')
    if angles is not None:
        angles.update(choices)
    return notes


def select_angle(study, cameras, angles):
    picked = angles.get(study.key, study.angle)
    if picked not in cameras:
        raise ValueError(f'{study.key} has no {picked!r} camera in this build')
    return picked


def crossing(captures, walking, output, key, head):
    if walking is None:
        return {}
    # Show the approach at street distance. Each stride sample offers a
    # close comparison as well as the complete frame in the four-image strip.
    stem = f'stride_{key}_'
    frames = [stem+'far', *(stem+str(n) for n in range(4))]
    present = [(walking / f'build_city_{name}.png').is_file() for name in frames]
    if not any(present):
        return {}
    if not all(present):
        missing = [name for name, found in zip(frames, present) if not found]
        raise ValueError(f'Incomplete crossing for {key} on {head}. Missing {missing}')
    views = {}
    for n, name in enumerate(frames):
        wide = n == 0
        label = 'From the street' if wide else f'Frame {n}'
        views[label] = dict(before=native(captures, key, output, wide),
                            after=native(walking, name, output, wide),
                            prev=f'Portrait • {head}', walk=True, actor=key)
    return views


def collect(source, output, before, head, folders, notes, angles=None, walking=None):
    angles = angles or {}
    previous, current = folders
    studies = []

    def picture(key, old=None, *, wide=False, same=False, label=None):
        pair = native(current if same else previous, old or key, output, wide)
        return dict(before=pair, after=native(current, key, output, wide),
                    prev=label or (f'Dry • {head}' if same else f'Before • {before}'))

    def has(folder, name):
        return (folder / f'build_city_{name}.png').is_file()

    for index, study in enumerate(STUDIES):
        key = study.key
        cuts = {}
        if index < 16:
            main = {'At rest': picture(key), 'At work': picture(key+'_work'),
                    'Reverse': picture(key+'_side')}
            if key == 'artisan' and has(current, key+'_repair') and has(previous, key+'_repair'):
                main['Repair'] = picture(key+'_repair')
            cuts['Reference outfit'] = main
            for n in range(4):
                if n != study.first:
                    stem = f'{key}_cut_{n}'
                    cuts[f'Neighbour • cut {n}'] = {
                        'First view': picture(stem), 'Reverse': picture(stem+'_turn')}
            cuts['All four'] = {'Street view': picture(key+'_family', wide=True)}
        elif key == 'quay_rain':
            if not has(current, key):
                if key in angles or key in notes:
                    raise ValueError(f'This build has no {key!r} sequence to review')
                continue
            cuts['Weather outfit'] = {
                title: picture('quay_'+suffix, 'quay_dry', same=True, wide=suffix == 'covered')
                for suffix, title in (('rain', 'In rain'), ('catch', 'At work'),
                                      ('covered', 'Shelter'), ('clear', 'After rain'))}
            cuts['All four'] = {'Street view': picture(
                'quay_crew', 'fishmonger_family', same=True, wide=True)}
        else:
            # The diver's leading side switches with the new lamp hand.
            turned = (key == 'catch_3' and
                      has(previous, key+'_work') != has(current, key+'_work'))
            views = {'At rest': picture(key, key+'_turn' if turned else key),
                     'Reverse': picture(key+'_turn', key if turned else key+'_turn')}
            if has(current, key+'_work'):
                if has(previous, key+'_work'):
                    views['At work'] = picture(key+'_work')
                else:
                    views['At work'] = picture(key+'_work', key+'_turn' if turned else key,
                                                label=f'At rest • {before}')
            cuts['Reference outfit'] = views
        angle = select_angle(study, next(iter(cuts.values())), angles)
        motion = crossing(current, walking, output, key, head)
        if motion:
            cuts['On foot'] = motion
        if walking and index < 16:
            for n in range(4):
                if n != study.first:
                    walk = crossing(current, walking, output, f'{key}_cut_{n}', head)
                    if walk:
                        cuts[f'Neighbour • cut {n} on foot'] = walk
        studies.append(dict(key=key, title=study.title, focus=study.focus,
                            note=notes.get(key), first=study.first, angle=angle,
                            art=artwork(source, output, index, study), cuts=cuts))
    extras = {title: relative(current / f'build_city_{key}.png', output)
              for title, key in (('Street sample', 'line'), ('Waterfront', 'stall'),
                                 ('Return view', 'return'))
              if has(current, key)}
    walks = sum('On foot' in study['cuts'] for study in studies)
    neighbours = sum(k.endswith(' on foot') for study in studies for k in study['cuts'])
    return dict(before=before, head=head, studies=studies, extras=extras,
                walks=walks, neighbours=neighbours)

def record(folder, head, suite):
    """Read a passed local client receipt without copying the game log."""
    raw = json.loads((folder/'result.json').read_text(encoding='utf-8-sig'))
    if (raw.get('suite') != suite or raw.get('status') != 'passed'
            or not raw.get('head', '').startswith(head)
            or not re.fullmatch('[a-f0-9]{40}', raw['head'])
            or raw.get('launchId') != folder.name):
        raise ValueError(f'Need a passed {suite} receipt for {head} in {folder}')
    log = (folder/'native.log').read_text(encoding='utf-8-sig').splitlines()
    return dict(suite=suite, head=raw['head'], id=folder.name), log


def harbour(log):
    # Five identity reads per seller. Rain reaches the three neighbours
    # while the first one takes shelter under the roof.
    groups = {}
    for line in log:
        match = re.search(r'\bQUAY (.+) ([0-9a-f-]{36}) wet=(true|false) rig=(\w+) style=(\d+)$', line)
        if match:
            name, actor, wet, rig, style = match.groups()
            groups.setdefault(actor, []).append((name, wet == 'true', rig, int(style)))
    if not groups:
        return {}
    people = {}
    for entries in groups.values():
        name, _, _, style = entries[0]
        cut = style & 3
        key = f'fishmonger_cut_{cut}' if cut else 'fishmonger'
        coat = f'city_fishmonger_{cut}' if cut else 'city_fishmonger'
        expected = [(name, rain, coat if cut or not rain else coat+'_rain', style)
                    for rain in (False, True, bool(cut), True, False)]
        if entries != expected or key in people:
            raise ValueError(f'Inconsistent quay records for {key}')
        people[key] = dict(name=name, style=style, weather=True)
    if len(people) != 4:
        raise ValueError('The quay sequence needs all four sellers')
    people['quay_rain'] = dict(people['fishmonger'])
    return people


# Java record output from CityDressCrossingsTest. Keep the stable wardrobe
# details. A disposable test UUID only has meaning inside its own run.
WALKER = (r'Walker\[look=Sitter\[job=[^,]+, x=-?\d+, z=-?\d+, tone=\d+, style=(\d+)\], '
          r'uuid=([0-9a-f-]{36}), network=-?\d+, name=(.+?)\]')
READING = r'Reading\[x=[^,]+, z=([^,]+), speed=([^,]+), phase=([^\]]+)\]'


def crossing_log(log, expected):
    starts = {}
    names = {}
    samples = {}
    for line in log:
        final = re.search(r'\bCITY CROSSING (\w+) '+WALKER+' '+READING+' -> '+READING+r' moving=(\d+)$', line)
        frame = re.search(r'\bCITY STEP build_city_stride_(\w+)_([0-3]) '+WALKER+' '+READING+'$', line)
        if final:
            key, style, uid, name, start, _, first, end, _, last, count = final.groups()
            if key in starts or int(count) < 15 or float(last)-float(first) <= 18:
                raise ValueError(f'Incomplete or duplicated crossing for {key}')
            starts[key] = (float(start), float(end), float(first), float(last))
        elif frame:
            key, number, style, uid, name, z, speed, phase = frame.groups()
            samples.setdefault(key, []).append((int(number), float(z), float(speed), float(phase)))
        else:
            continue
        actor = (uid, name, int(style))
        if names.setdefault(key, actor) != actor:
            raise ValueError(f'Identity changed in the crossing for {key}')
    if not expected or set(starts) != expected or set(samples) != expected:
        raise ValueError('The crossing log does not match the selected photographs')
    if 'quay_rain' in starts and names.get('fishmonger') != names['quay_rain']:
        raise ValueError('The rain walk used a different dockhand')
    people = {}
    for key, (start, end, first, last) in starts.items():
        sign = -1 if key == 'quay_rain' else 1
        _, name, style = names[key]
        clips = samples[key]
        z = [sign*(pos-start) for _, pos, _, _ in clips]
        phases = [first, *(phase for _, _, _, phase in clips), last]
        distance = sign*(end-start)
        if ([n for n, *_ in clips] != [0, 1, 2, 3] or not all(speed > .19 for _, _, speed, _ in clips)
                or not 0 < z[0] < z[1] < z[2] < z[3] < distance
                or not all(a < b for a, b in zip(phases, phases[1:]))):
            raise ValueError(f'Check the four stride samples for {key}')
        people[key] = dict(name=name, style=style, stride=[round(step, 2) for step in z],
                           distance=round(distance, 2))
    return people


def roster(log):
    people = harbour(log)
    found = {}
    for line in log:
        match = re.search(r'\bCITY SITTER (\w+) style=(\d+) name=(.+)$', line)
        if not match:
            continue
        key, style, name = match.groups()
        if key in found or name != people.get(key, {}).get('name', name):
            raise ValueError(f'Check portrait identity for {key}')
        found[key] = int(style) & 3
        if key in people and people[key]['style'] != int(style):
            raise ValueError(f'The quay outfit changed after reload for {key}')
        people.setdefault(key, {}).update(name=name, style=int(style), saved=True)
    if found:
        expected = {s.key: s.first for s in STUDIES if s.key != 'quay_rain'}
        expected.update({f'{s.key}_cut_{i}': i for s in STUDIES[:16]
                         for i in range(4) if i != s.first})
        if found != expected:
            raise ValueError('The saved portrait roster does not match the illustrated outfits')
        if 'quay_rain' in people:
            people['quay_rain']['saved'] = True
    return people


def attach(data, portrait=None, walking=None):
    people = {}
    runs = []
    if portrait:
        run, log = record(portrait, data['head'], 'city-portraits')
        people.update(roster(log))
        runs.append(run)
    if walking:
        run, log = record(walking, data['head'], 'city-crossings')
        runs.append(run)
        expected = {views['From the street']['actor'] for study in data['studies']
                    for views in study['cuts'].values() if 'From the street' in views}
        for key, walker in crossing_log(log, expected).items():
            sitter = people.setdefault(key, {})
            if sitter and (walker['name'] != sitter['name'] or walker['style'] != sitter['style']):
                raise ValueError(f'The portrait and walking trials disagree for {key}')
            sitter.update(walker)
    if len({r['head'] for r in runs}) > 1:
        raise ValueError('The two receipts refer to different builds')
    data.update(people=people, runs=runs)


TEMPLATE = r'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Oathhold wardrobe • Wildercord</title>
<style>
:root{color-scheme:dark;--bg:#151819;--line:#384044;--paper:#f3ecdf;--gold:#f0c688;
--soft:#b5bfbd;--ink:#22292b}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--paper);font:16px/1.48 "Segoe UI",system-ui,sans-serif}
main{max-width:1480px;margin:auto;padding:clamp(14px,3.2vw,46px)}
header,.row,.modes,.group,figcaption{display:flex;align-items:center;gap:12px;flex-wrap:wrap}
header{justify-content:space-between;border-bottom:1px solid var(--line);padding-bottom:16px;color:var(--soft)}
.eyebrow,.label{font:600 .76rem/1.35 "Segoe UI",sans-serif;text-transform:uppercase;letter-spacing:.135em}
.eyebrow{color:var(--gold)}
.revisions{font:14px Consolas,monospace}
.row{margin:24px 0 12px;justify-content:space-between}
h1,h2{font:normal clamp(28px,3.8vw,55px)/1.05 Georgia,serif;letter-spacing:-.027em;margin:0}
h2{font-size:1.8rem;margin:16px 0}
h1 small{font:18px Consolas,monospace;color:var(--gold);margin-right:12px;letter-spacing:0}
button,select,.switch{appearance:none;cursor:pointer;border:1px solid #465053;background:transparent;
color:var(--paper);padding:.55em .88em;min-height:40px;border-radius:5px;font:inherit}
button:hover,select:hover,.switch:hover{background:#2b3638;border-color:var(--gold)}
button[aria-pressed=true]{background:var(--gold);border-color:var(--gold);color:#171919}
select{appearance:auto;background:var(--ink);max-width:100%}
button:focus-visible,select:focus-visible,a:focus-visible{outline:3px solid #e2cd7e;outline-offset:3px}
input{accent-color:var(--gold)}
.switch{display:flex;align-items:center;gap:.4rem}
.switch input{height:1.07em;width:1.07em}
.group{gap:6px}
.modes{margin:0 0 16px}
[hidden]{display:none!important}
#inspect{display:flex;align-items:center;flex-wrap:wrap;gap:8px}
#guideY{width:clamp(96px,10vw,164px);cursor:ns-resize}
#guideY:focus-visible{outline:3px solid #e2cd7e}
.guide-on .stage::after{content:"";position:absolute;top:var(--guide);left:0;right:0;
border-top:1px dashed #ffdf8a;box-shadow:0 1px 0 #16171885;pointer-events:none}

.views{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}
figure{margin:0;min-width:0}
.stage{display:block;position:relative;overflow:hidden;aspect-ratio:1;background:#252628;border-radius:6px}
.stage img{position:absolute;width:auto;max-width:none}
figcaption{font-size:.88rem;color:var(--soft);justify-content:space-between;padding:.55rem 1px 0;gap:3px}
figcaption b{color:var(--paper);font-weight:500}
a{color:var(--gold);text-decoration:none}
a:hover{text-decoration:underline}
.current b{color:var(--gold)}
.details{display:grid;grid-template-columns:1fr 1fr;gap:20px;margin:22px 0 12px;
border-top:1px solid var(--line);padding:16px 0}
.details p{margin:.45rem 0 0;max-width:68ch}
.label{color:var(--gold)}
.views.pair{grid-template-columns:repeat(2,minmax(0,1fr))}
.pair .prior{display:none}
.pair .stage{max-height:65vh;margin:auto}
.views.wide{grid-template-columns:1fr 1fr}
.wide .reference{display:none}
.wide .stage{aspect-ratio:16/9}
.wide.pair{grid-template-columns:1fr}
#sitter{margin:-4px 0 14px;display:flex;flex-wrap:wrap;align-items:baseline;gap:6px 15px}
#sitter b{font-size:1.04rem;font-weight:550}
#sitter span{font-size:.9rem;color:var(--soft)}
#receipts{overflow-wrap:anywhere;color:var(--soft);font-size:.8rem;margin:24px 0}
#receipts p{margin:.3em 0}
#frames{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:10px}
#frames .stage{aspect-ratio:16/9}
#frames [aria-current=true] .stage{outline:2px solid var(--gold);outline-offset:1px}
#frames [aria-current=false] b{color:var(--soft)}
nav{margin-top:30px;padding:12px 0;border-top:1px solid var(--line)}
#directory{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:6px}
#directory a{color:var(--soft);padding:.45rem 0}
#directory a[aria-current=true]{color:var(--gold)}
#directory span{font:13px Consolas,monospace;color:#94aaa6;margin-right:8px}
.foot{color:var(--soft);font-size:.87rem;max-width:105ch}
@media(max-width:850px){
 #frames{grid-template-columns:repeat(2,minmax(0,1fr))}
 main{padding:15px}.row{margin-top:15px}.modes{gap:7px}
 .views:not(.wide):not(.pair){grid-template-columns:repeat(2,minmax(0,1fr))}
 .views:not(.wide):not(.pair) .prior{order:3;grid-column:1/3;width:50%;margin:auto}
 .details,.views.wide{grid-template-columns:1fr}
 .details{gap:12px}
 button,select,.switch{font-size:.91rem;padding:.5rem}
}
@media(prefers-reduced-motion:no-preference){button,a{transition:background-color .1s ease}}
</style>
</head>
<body>
<main id="start">
<header><span class="eyebrow">Wildercord &nbsp; / &nbsp; The Oathhold wardrobe</span>
<span id="revs" class="revisions"></span></header>
<noscript>Enable JavaScript to choose a study and compare the local images.</noscript>
<div class="row">
<h1 aria-live="polite"><small id="number"></small><span id="actor"></span></h1>
<div class="group"><button id="prev" aria-label="Previous study">←</button>
<select id="jump" aria-label="Study"></select>
<button id="next" aria-label="Next study">→</button></div>
</div>
<div class="modes">
<select id="cut" aria-label="Wardrobe"></select>
<div class="group" id="views" role="group" aria-label="Camera"></div>
<label class="switch"><input type="checkbox" id="compare" checked><span id="compareLabel">Before</span></label>
<div id="inspect">
<select id="zoom" aria-label="Zoom all portraits">
<option value="whole">Whole figure</option><option value="head">Face &amp; shoulders</option>
<option value="hands">Hands &amp; tools</option><option value="boots">Hem &amp; boots</option>
</select>
<label class="switch"><input type="checkbox" id="guide">Height guide</label>
<input type="range" id="guideY" min="1" max="99" value="50" aria-label="Guide position from the top of the view" hidden>
</div>
</div>
<div id="sitter" aria-live="polite" hidden></div>
<section id="plates" class="views" aria-label="Side by side"></section>
<section id="sequence" hidden aria-labelledby="strideHeading">
<h2 id="strideHeading">Four frames from one camera</h2>
<div id="frames"></div>
</section>
<div class="details">
<div><div class="label" id="subject">In the drawing</div><p id="focus"></p></div>
<div><div class="label" id="reviewLabel">Comparison</div><p id="observation"></p></div>
</div>
<p class="foot">Each image opens its untouched source. The portrait views align the crown and soles by eye or by
sampling the street backdrop. The zoom and guide stay aligned across the portraits. The guide compares
positions in the frame and includes any hats or raised weapons. Group views show the full camera frame.
A still can show a grip or pose but cannot establish motion quality.</p>
<p id="coverage" class="foot"></p>
<nav aria-label="All studies"><h2>Wardrobe index</h2><div id="directory"></div></nav>
<div id="extras" class="row"></div>
<div id="receipts" hidden></div>
</main>
<script>
const data=__EVIDENCE__;
const by=id=>document.getElementById(id);
const item=(tag,txt)=>{const el=document.createElement(tag);if(txt)el.textContent=txt;return el};
const pad=n=>String(n+1).padStart(2,"0");
const list=data.studies;
let row,cut,mode;
const lenses={whole:[1,50],head:[2.08,24],hands:[1.48,48],boots:[1.91,74]};
function line(){
  const range=by("guideY"),plates=by("plates");
  range.hidden=!by("guide").checked;
  plates.classList.toggle("guide-on",!range.hidden&&!by("inspect").hidden);
  plates.style.setProperty("--guide",range.value+"%");
  range.setAttribute("aria-valuetext",range.value+" percent from the top");
}
function picture(frame,caption,alt,kind) {
  const fig=item("figure"),stage=item("a"),img=item("img"),cap=item("figcaption");
  fig.className=kind; stage.className="stage"; stage.href=frame.src;stage.title="Open the original file";
  img.alt=alt;img.src=frame.src;
  if(frame.wide) Object.assign(img.style,{width:"100%",height:"100%",objectFit:"contain"});
  else {
    stage.style.background=frame.bg;
    const [zoom,anchor]=lenses[by("zoom").value]||lenses.whole;
    const top=50+(frame.top-anchor)*zoom;
    Object.assign(img.style,{height:(frame.height*zoom)+"%",top:top+"%",left:"50%",
      transform:"translateX(-"+frame.x+"%)"});
    if(frame.crop)img.style.clipPath="inset("+frame.crop+")";
  }
  stage.append(img);
  const src=item("a",kind==="reference"?"Sheet ↗":"PNG ↗");src.href=frame.src;
  cap.append(item("b",caption),src);
  fig.append(stage,cap);return fig;
}
function show() {
  const study=list[row],views=study.cuts[cut],pair=views[mode];
  const weather=study.key==="quay_rain",group=cut==="All four";
  const extra=cut.startsWith("Neighbour");
  const neighbour=/cut ([0-3])/.exec(cut);
  const key=neighbour?study.key+"_cut_"+neighbour[1]:study.key;
  const actor=group?null:data.people?.[key];
  const sitter=by("sitter");
  sitter.hidden=!actor;
  sitter.replaceChildren();
  if(actor){
    sitter.append(item("b",actor.name));
    if(actor.saved)sitter.append(item("span","Checked after reload"));
    if(actor.weather){
      const detail=extra?"Same outfit throughout the rain":"Dry cap, rain hat and shelter checked on one dockhand";
      sitter.append(item("span",detail));
    }
    if(pair.walk&&actor.stride){
      sitter.append(item("span",actor.distance.toFixed(2)+" blocks travelled along the street"));
    }
  }
  const stage=by("plates");
  by("views").replaceChildren(...Object.keys(views).map(key=>{
    const b=item("button",key);b.setAttribute("aria-pressed",String(key===mode));
    b.onclick=()=>{mode=key;show();by("views").querySelector('[aria-pressed=true]').focus()};
    return b;
  }));
  stage.classList.toggle("pair",!by("compare").checked);
  stage.classList.toggle("wide",!!pair.after.wide);
  by("inspect").hidden=!!pair.after.wide;
  line();
  stage.replaceChildren(
    picture(study.art,"Original drawing",study.title+" • reference","reference"),
    picture(pair.before,pair.prev,study.title+" • "+pair.prev,"prior"),
    picture(pair.after,mode+" • "+data.head,study.title+" • "+mode,"current"));
  by("sequence").hidden=!pair.walk;
  const frames=Object.entries(views).filter(([,p])=>p.walk&&!p.after.wide);
  by("frames").replaceChildren(...frames.map(([label,p],i)=>{
    const caption=actor?.stride?label+" • "+actor.stride[i].toFixed(2)+" blocks":label;
    const fig=picture({...p.after,wide:true},caption,study.title+" • "+caption+" in full","current");
    fig.setAttribute("aria-current",String(label===mode));
    return fig;
  }));
  if(pair.walk){
    by("compareLabel").textContent="Portrait";
    by("subject").textContent=pair.after.wide?"From the street":"On foot";
    by("focus").textContent=pair.after.wide?
      "The portrait and the start of the crossing are shown at their original camera distances. Look for the hat, coat and carried goods.":
      extra?"This neighbour has the same identity and wardrobe choices as the matching portrait. Watch the hem and feet across all four frames.":study.focus;
    by("reviewLabel").textContent="Reading the walk";
    by("observation").textContent="The same name and wardrobe seed appear in both scenes. The walker uses in-game navigation. The four full frames preserve the original scale and show how far the resident advances."
      +(weather?" The dockhand returns in rain, keeping the same identity as on the dry pass.":"")
      +(actor?.stride?" Distances are measured along the lane from the starting position.":"");
    return;
  }
  by("compareLabel").textContent=weather?"Dry view":"Before";
  by("subject").textContent=group?"Street view":extra?"Family resemblance":"In the drawing";
  by("focus").textContent=group?"Each group contains four outfits for one trade, seen from the same street camera.":
    extra?"The drawing establishes the trade. This neighbour has an individual face, proportions, clothing and dyes.":study.focus;
  const notes=study.note&&!group&&!extra;
  by("reviewLabel").textContent=notes?"Remaining differences • "+data.head:"Reading this view";
  by("observation").textContent=notes?study.note:
    group?"Look at the shoulders, hair, stance and carried tools. These are four residents, each with a saved appearance.":
    extra&&study.key!=="fishmonger"?"There is no separate drawing for this neighbour. Compare the change between the two game captures.":
    extra?"The waterfront studies below show each seller with the colours from the harbour sheet.":
    weather?"The same resident wears a rain hat outdoors. The other three sellers keep their own outfits.":
    "This revision has no written review yet. Compare the proportions and the placement of each garment and prop.";
}
function changeCut() {
  cut=by("cut").value;
  const study=list[row],views=study.cuts[cut];
  mode=study.angle in views?study.angle:Object.keys(views)[0];
  show();
}
function openStudy(index) {
  row=(index+list.length)%list.length;
  const study=list[row];
  by("number").textContent=pad(row);
  by("actor").textContent=study.title;
  by("jump").value=study.key;
  by("cut").replaceChildren(...Object.keys(study.cuts).map(k=>new Option(k,k)));
  by("cut").hidden=by("cut").options.length===1;
  by("directory").querySelectorAll("a").forEach((a,i)=>a.setAttribute("aria-current",String(i===row)));
  changeCut();
}
function locate(){
  const index=list.findIndex(s=>s.key===location.hash.slice(1));
  openStudy(Math.max(index,0));
}
function navigate(index) {location.hash=list[(index+list.length)%list.length].key}
by("revs").textContent="Java 26.3   /   "+data.before+" → "+data.head;
by("coverage").textContent=data.walks?
  "On foot is available for "+data.walks+" of "+list.length+" illustrated looks and "+data.neighbours+" of 48 neighbours.":
  "There are no matching street crossings in this comparison.";
list.forEach((s,i)=>{
  by("jump").add(new Option(pad(i)+"  "+s.title,s.key));
  const a=item("a");a.href="#"+s.key;
  a.append(item("span",pad(i)),s.title);by("directory").append(a);
  a.onclick=()=>window.scrollTo(0,0);
});
for (const [label,href] of Object.entries(data.extras)) {
  const a=item("a",label+" ↗");a.href=href;by("extras").append(a);
}
if(data.runs?.length){
  const node=by("receipts");node.hidden=false;
  node.append(item("p","Client records for "+data.runs[0].head));
  for(const run of data.runs)node.append(item("p",run.suite+" • "+run.id));
}
window.addEventListener("hashchange",locate);
by("jump").onchange=()=>{location.hash=by("jump").value};
by("cut").onchange=changeCut;
by("compare").onchange=show;
by("zoom").onchange=show;
by("guide").onchange=line;
by("guideY").oninput=line;
by("prev").onclick=()=>navigate(row-1);
by("next").onclick=()=>navigate(row+1);
document.addEventListener("keydown",e=>{
  if(e.target.matches("input,select,button,a")||e.altKey||e.ctrlKey||e.metaKey)return;
  if(e.key==="ArrowLeft")navigate(row-1);
  if(e.key==="ArrowRight")navigate(row+1);
});
locate();
</script>
</body>
</html>
'''

def write(output, data):
    encoded = json.dumps(data, ensure_ascii=True, separators=(',', ':')).replace('<', '\\u003c')
    html = TEMPLATE.replace('__EVIDENCE__', encoded)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(html, encoding='utf-8', newline='\n')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--head', required=True, type=revision)
    parser.add_argument('--before', default='7dd0fa4d', type=revision)
    parser.add_argument('--visual-root', type=Path, default=ROOT)
    parser.add_argument('--previous-captures', type=Path)
    parser.add_argument('--captures', type=Path)
    parser.add_argument('--crossings', type=Path, help='city-crossings folder for --head')
    parser.add_argument('--portrait-run', type=Path, help='passed city-portraits receipt folder')
    parser.add_argument('--crossing-run', type=Path, help='passed city-crossings receipt folder')
    parser.add_argument('--review', type=Path)
    parser.add_argument('--output', type=Path)
    args = parser.parse_args()
    source = args.visual_root.resolve()
    output = (args.output or source/'Civic-dress'/f'compare-{args.head}.html').resolve()
    folders = (args.previous_captures or source/args.before/'city-portraits',
               args.captures or source/args.head/'city-portraits')
    angles = {}
    notes = read_review(args.review, args.head, angles)
    walking = args.crossings or source/args.head/'city-crossings'
    if args.crossings and not walking.is_dir():
        parser.error(f'Missing city-crossings folder {walking}')
    data = collect(source, output, args.before, args.head, folders, notes, angles,
                   walking if walking.is_dir() else None)
    attach(data, args.portrait_run, args.crossing_run)
    write(output, data)
    print(f"{output} - {len(data['studies'])} studies, {len(notes)} notes, "
          f"{data['walks']} illustrated crossings and {data['neighbours']} neighbours")


if __name__ == '__main__':
    main()
