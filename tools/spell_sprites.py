"""Particle-atlas art for rune motion.

Coordinates are hand-drawn on a 16 by 16 square. White is tinted in the
particle pass, so shading belongs in the alpha channel. Each motif must
read at small size, even if reduced flash suppresses the soft halo.
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

# One hex digit per axis, Y down. Facets (=), lights (+), half tones (~),
# cut-outs (-), ribbons (|), engraved channels (:) and tips (*).
DESIGNS = {
    "flame": "=7193a6b7c4d8dbbd8e5d3b29355765 +718477593a29355765 -7e5c5b88998bb9ab9d *c2",
    "ember": "=c1b6aa8d5e3d2a37667477 +c1b476492a37667477 -497a8b7c5b *53d9",
    "spark": "=8196e7998e691766 +81878e691766 *34c3cc",
    "crown": "=145882b8e4cd3d +145882876929 :4bbb *1381e3",
    "sun": "=6494c7ca9c6c3937 +6494b69665493937 -7696a8996958 |7172 |c3b4 |e8d8 |dccc |8e8d |3c2d |1727 |3344",
    "star": "=8195e6aabd894e591665 +81871665 +87e6aabd -76978868",
    "crescent": "=b18476799bdbad8e5d3b29264472 +b17456496c3b29264472 =b3c5e6c7b9a786a5 *dd34",
    "ring": "=6292c4e7eacd9e6e3c191633 -6494b5c7caab9c6c4a383655 +6292c49564473623 *d2",
    "flare": "=9196e4b8ec9a7e691b582476 +9196e4975876 *42cd",
    "fork": "|7e7681 |763824 |76b8d4 =22552415 =819464 =d2e6d5b5 *2bdb",
    "bolt": "=91c197d74e7737 +91a16737 +77d7884e *c4ae",
    "blade": "=c1e1e46957 +c1e16857 =3637799dadab47 |582c =2b4c3e1d *73b6",
    "arrow": "=81e8989bbe8d5e7b7828 +818728 :7898",
    "feather": "=e1d6b7c79a6a7b4c395564748473b2 +e1955a3a55648473b2 :48c3 |2da5 *ac",
    "wing": "=1875a4e1d596d6b869aa8c4d2b +1875a4e195784a :3987b6 *55",
    "shard": "=91c4ba5e37 +91875e37 ~91c487 |9138 *32cb",
    "snow": "|818e |25db |2bd5 |5285b2 |5d8abd |245636 |3c5929 |dbb9dc |d6b6c4 =85a88a58 -87988978",
    "drop": "=8195c8cbbc8e5d3b3865 +8166484b6d3b3865 ~b8bb9c7c *59",
    "wave": "=1b495573a2d3e6b5958798b9d9ecae7d5c3d +1b495573a2d3e6b595656849 -3b698aabc9bb9c6b *42e7",
    "bubble": "=6292c4d7dbbd9e6e3c292644 -6494b5c7caab9c6c4a4846 |475575 *aa",
    "fish": "=135775a4c5e8cbac7b591c38 +5775a4c5e8b78768 =7582b5a6 =7aad9a -a7b6c8b9a8 :78697a",
    "scale": "=8294d5c9ac8e5c392564 +826546496b5c392564 -5687b6a98b69 |878b",
    "thorn": "=e194736736482d6986b896 +e186482d693667 |3cb4 *44ca",
    "leaf": "=e1d6ca9c6c3a3664a3 +e1983a3664a3 :3bc3 :7764 :98b8 |2d69",
    "sprout": "=22647837 =9995c3e3d7 |7d7845 |78b6 |4dad *72",
    "seed": "=d1d7ab8d5d39466384 +d18657495d39466384 -778679998b6a *3c",
    "petal": "=7e392542627493b2d4c8 +7e392542627455 ~7e9ab5d4c8 :7b77",
    "vine": "|3d7c9995a3c3 =79482565 =9bb7d7d9 =967381a2 *574c",
    "branch": "|3d67a2 |6799c8 |4833 |83c5d3 =41543322 =b1a4d2 =99b6e6c9 *783b",
    "paw": "=87593b4d7caccdcba9 =2345462715 =5271847554 =b1c2b59593 =d4e5e7c8b6 +7a5b698796",
    "heart": "=76533315187ee7d4b3a3 +764728153353 +a4c5d7a8 -7658888aab997896",
    "shield": "=826425395c8ebcd9e5a4 +8285495b8e5c392564 ~82e5d9bc8d |868b |58b8",
    "eye": "=185483b4e8bb8c5b -386585a5c8aa8b6a =85a6a98b6966 -87988978 |7282 |7d8d *33c3",
    "bone": "=a1c1c3e3e5b66b5e3e3c1c1a4894 +a1c1b3581b1a4894 ~b66b4d5b6a *3ad4",
    "skull": "=6292c3d6caaaabad4d4a2a1633 -3657676949 -a7c6b99997 :6b6d :8b8d -798a6a +336292b4754526",
    "fang": "=235293b5b8ac7e876645 +235293b5b8967345 :66a4 *49",
    "claw": "=61351c47 =a1674e89 =e3b78ecc +61471c35 *329b",
    "spiral": "|dbe6b37234284b7dabb89566587988 *42cd",
    "rift": "=82b196c65e7949 +82b1967949 |312546 |ccdab8 *c44b",
    "orb": "=6292c4d7ca9d6d3b2835 +6292c496684a3b2835 -6598885a48 ~93b6a97b69a8 *bf",
    "gem": "=43b3e78e17 +43634717 ~b3e78ea7 :27d7 :43678e :b3a78e +6393a666",
    "block": "=81161a8eeae6 +811688e6 ~888eeae6 :1688e6 :888e :54a7",
    "rock": "=6292b4d7cbad5d3b2644 +6292b4964726 ~b4976cadcbd7 :396997 :698b",
    "dust": "=42745634 =173929 =75a69868 =c2e4d6b5 =2b596c4e =9bccab9d *88dda1",
    "chain": "|87a55527395b79 |b7d7e9cc9d7b79 |587ab9 *32b3",
    "ribbon": "=176493c4e7b6989abbdd9e6c6a875839 +176493c496775839 :7998bb *b2",
    "wisp": "=2166b4d6c98b5b8d4e293675 +2166b47747293675 -b4a868888aabc7 *d3",
    "rune": "|72344b8edbb472 |898666589ab7 |7294 *d3",
    "page": "=33c2da5d3b +33c29546 ~c2da9c96 :56b5 :58b7 :6a99 *d3",
    "hourglass": "=32b2b49799bcbd3d3b6754 -44a477 -4c79ac |22c2 |2dcd *78",
    "clock": "=6292c4d7ca9d6d3b2835 -6494a5b8aa9b6b4946 |7578a9 *8228d78d",
    "bell": "=735446392bdbb9a694 |2bdb =6c9c8e7e +7465584a3a46 =72828373 *26d6",
    "hammer": "=4562d6c9b9 +4562d6c7 =86974e2d +864d2d |4473 |c5b9 *c2",
    "pick": "=135384c6d9ecb88634 +135384c6d9b885 |a33d =2c4b4d3e *c2",
    "hook": "|b4ba9d6d4b37 =273c4976 =b1d3b693 -b2c3b4a3 *64d8",
    "torch": "=7295b4c7a959374456 +72867748374456 =59aa9e6e |49b9 :6b9b *c233",
    "coin": "=72a2c4d8baad6d4c292643 +72a2c475392643 -7494b6b89b7b5956 =76a87967 *31dc",
    "key": "=53331517496885 -4465573826 |67cd |9bb9 |bcea *b4",
    "scroll": "=33a2c4bacb4d3b4825 +33a2c4545625 =4562b3a9 :56a5 :5897 :6a99 |3c4dbbcb *d6",
    "cloud": "=3936556393a5b4d5d7e8da3b1927 +36556393a57567382917 -8bab89 *5dad",
    "banner": "=326494c3d8b9987a48 +326494c3b6967645 :467796 |322d *bb",
}


def sprite(name):
    scale = 8
    mask = Image.new("L", (16*scale, 16*scale))
    draw = ImageDraw.Draw(mask)
    for value in DESIGNS[name].split():
        op, raw = value[0], value[1:]
        if len(raw) % 2:
            raise ValueError(f"{name} has an incomplete coordinate in {value}")
        points = [tuple(int(d, 16)*scale+scale//2 for d in raw[i:i+2]) for i in range(0, len(raw), 2)]
        if op in "=+~-":
            draw.polygon(points, fill={"=": 180, "+": 255, "~": 83, "-": 0}[op])
        elif op in "|:":
            draw.line(points, fill=245 if op == "|" else 18, width=11 if op == "|" else 6, joint="curve")
        elif op == "*":
            for x, y in points:
                draw.polygon(((x, y-9), (x+7, y), (x, y+9), (x-7, y)), fill=254)
        else:
            raise ValueError(value)
    image = Image.new("RGBA", (32, 32), "white")
    image.putalpha(mask.resize((32, 32), Image.Resampling.LANCZOS))
    return image


def write(g):
    motion = Path(__file__).resolve().parents[1] / "src/main/resources/wildercord-motion.txt"
    rows = [line.split() for line in motion.read_text(encoding="utf8").splitlines() if line and not line.startswith("#")]
    assert {row[i] for row in rows for i in (1, 3)} == set(DESIGNS)
    for name in DESIGNS:
        g.save(sprite(name), g.ASSETS / "textures" / "particle" / "magic" / f"{name}.png")
