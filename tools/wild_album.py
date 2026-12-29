"""The naturalists' six subjects in the field. Generate independently with
python tools/wild_album.py [species ...] or as part of wildlife_art.write.
Geometry and pixel tiles come from measured sections, never a source picture.
"""
from wild_stag import lumen_stag
from wild_hare import rimehare
from wild_hedgehog import thistle_hedgehog
from wild_moth import glimmerwing
from wild_fox import cinderfox
from wild_tortoise import mossback_tortoise

SUBJECTS=(lumen_stag,rimehare,thistle_hedgehog,glimmerwing,cinderfox,mossback_tortoise,)


def write(g,selection=()):
    missing=set(selection)-{fn.__name__ for fn in SUBJECTS}
    if missing:
        raise ValueError('Unknown animal '+', '.join(sorted(missing)))
    for fn in SUBJECTS:
        if selection and fn.__name__ not in selection:
            continue
        model=fn()
        model.write(g)
        if __name__=='__main__':
            print(model.summary())


if __name__=='__main__':
    import generate_assets
    import sys
    write(generate_assets,sys.argv[1:])
