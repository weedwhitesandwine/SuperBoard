#!/usr/bin/env python3
"""Draws SuperBoard's weather and detail icons (greys for e-ink) as SVG, then PNG with rsvg-convert.
Usage: python3 make_icons.py   (writes ../res/drawable-nodpi/*.png)"""
import pathlib, subprocess
HERE = pathlib.Path(__file__).resolve().parent
OUT = HERE.parent / "res" / "drawable-nodpi"
DEFS = '''<defs>
<path id="cloudA" d="M17 50h30a10.5 10.5 0 0 0 1.2-20.9A15 15 0 0 0 19.4 32 9 9 0 0 0 17 50z"/>
<path id="cloudB" d="M17 40h30a10.5 10.5 0 0 0 1.2-20.9A15 15 0 0 0 19.4 22 9 9 0 0 0 17 40z"/>
<g id="rays"><path d="M32 4v6M32 54v6M4 32h6M54 32h6M12.2 12.2l4.2 4.2M47.6 47.6l4.2 4.2M12.2 51.8l4.2-4.2M47.6 16.4l4.2-4.2"/></g>
</defs>'''
G = '<g stroke="#000" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round">'
WX = {
 "sun": G + '<use href="#rays"/><circle cx="32" cy="32" r="12.5" fill="#d2d2d2"/><path d="M26 28a7 7 0 0 1 6-4" fill="none" stroke="#fff"/></g>',
 "moon": G + '<path d="M46 41A20 20 0 0 1 25 13a20 20 0 1 0 21 28z" fill="#d2d2d2"/><path d="M47 14l1.2 3 3 1.2-3 1.2-1.2 3-1.2-3-3-1.2 3-1.2zM53 27l.8 2 2 .8-2 .8-.8 2-.8-2-2-.8 2-.8z" fill="#000" stroke-width="1"/></g>',
 "part": G + '<g transform="translate(1 0) scale(.62)"><use href="#rays"/><circle cx="32" cy="32" r="12.5" fill="#d2d2d2"/></g><use href="#cloudA" fill="#f2f2f2"/></g>',
 "partn": G + '<path d="M30 22A14 14 0 0 1 16 5a14 14 0 1 0 14 17z" fill="#d2d2d2"/><use href="#cloudA" fill="#f2f2f2"/></g>',
 "cloud": G + '<use href="#cloudA" fill="#c4c4c4" transform="translate(9 -9) scale(.8)"/><use href="#cloudA" fill="#f2f2f2"/></g>',
 "fog": G + '<use href="#cloudB" fill="#f2f2f2"/><path d="M12 48h40M18 55h34M10 62h26" fill="none"/></g>',
 "drizzle": G + '<use href="#cloudB" fill="#f2f2f2"/><path d="M22 48v3M32 51v3M42 48v3M27 57v3M37 57v3" fill="none"/></g>',
 "rain": G + '<use href="#cloudB" fill="#dcdcdc"/><path d="M22 46c-2 4-3 6-3 7.5a3 3 0 0 0 6 0c0-1.5-1-3.5-3-7.5zM33 50c-2 4-3 6-3 7.5a3 3 0 0 0 6 0c0-1.5-1-3.5-3-7.5zM44 46c-2 4-3 6-3 7.5a3 3 0 0 0 6 0c0-1.5-1-3.5-3-7.5z" fill="#000" stroke-width="1"/></g>',
 "heavy": G + '<use href="#cloudB" fill="#a8a8a8"/><path d="M19 45l-4 9M27 45l-5 12M35 45l-4 9M43 45l-5 12M51 45l-3 7" fill="none" stroke-width="3"/></g>',
 "storm": G + '<use href="#cloudB" fill="#8f8f8f"/><path d="M34 40l-8 12h7l-4 11 12-15h-7l4-8z" fill="#000" stroke-width="1.6"/></g>',
 "snow": G + '<use href="#cloudB" fill="#f2f2f2"/><path d="M21 46v8M17.5 48l7 4M17.5 52l7-4M42 46v8M38.5 48l7 4M38.5 52l7-4M31.5 53v8M28 55l7 4M28 59l7-4" fill="none" stroke-width="2"/></g>',
 "sleet": G + '<use href="#cloudB" fill="#dcdcdc"/><path d="M22 46l-3 7M42 46l-3 7" fill="none" stroke-width="3"/><path d="M32 49v7M28.5 51l7 3M28.5 54l7-3" fill="none" stroke-width="2"/></g>',
}
L = '<g fill="none" stroke="#000" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">'
SMALL = {
 "humidity": L + '<path d="M12 3s6 6.5 6 11a6 6 0 0 1-12 0c0-4.5 6-11 6-11z"/></g>',
 "wind": L + '<path d="M3 8h11a3 3 0 1 0-3-3M3 12h15a3 3 0 1 1-3 3M3 16h7"/></g>',
 "pressure": L + '<path d="M4.5 17a8.5 8.5 0 1 1 15 0M12 13l3.5-4.5"/><circle cx="12" cy="13.5" r="1.3"/></g>',
 "uv": L + '<circle cx="12" cy="12" r="4"/><path d="M12 2.5v2.5M12 19v2.5M2.5 12H5M19 12h2.5M5.3 5.3l1.8 1.8M16.9 16.9l1.8 1.8M5.3 18.7l1.8-1.8M16.9 7.1l1.8-1.8"/></g>',
 "sunrise": L + '<path d="M5 18a7 7 0 0 1 14 0M2.5 18h19M12 3v5M9 6l3-3 3 3M4.6 10.6l1.4 1.4M19.4 10.6 18 12"/></g>',
 "sunset": L + '<path d="M5 18a7 7 0 0 1 14 0M2.5 18h19M12 8V3M9 5l3 3 3-3M4.6 10.6l1.4 1.4M19.4 10.6 18 12"/></g>',
}
OUT.mkdir(parents=True, exist_ok=True)
tmp = HERE / "build"
tmp.mkdir(exist_ok=True)
for name, body in WX.items():
    svg = f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 64 64" width="256" height="256">{DEFS.replace("href=", "xlink:href=")}{body.replace("href=", "xlink:href=")}</svg>'
    (tmp / f"wx_{name}.svg").write_text(svg)
    subprocess.run(["rsvg-convert", "-w", "256", "-h", "256", str(tmp / f"wx_{name}.svg"), "-o", str(OUT / f"wx_{name}.png")], check=True)
for name, body in SMALL.items():
    svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="96" height="96">{body}</svg>'
    (tmp / f"ic_{name}.svg").write_text(svg)
    subprocess.run(["rsvg-convert", "-w", "96", "-h", "96", str(tmp / f"ic_{name}.svg"), "-o", str(OUT / f"ic_{name}.png")], check=True)
print("icons written to", OUT)
