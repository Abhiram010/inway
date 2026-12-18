#!/usr/bin/env python3
"""pixel helpers: px.py clip PNG x1 y1 x2 y2 | blank PNG x1 y1 x2 y2 | dark PNG x1 y1 x2 y2"""
import sys
from PIL import Image
cmd, png = sys.argv[1], sys.argv[2]
x1, y1, x2, y2 = map(int, sys.argv[3:7])
im = Image.open(png).convert('RGB')
if cmd == 'clip':   # light badge bbox inside expanded box; clipped if height < 0.9*width
    pad = 30
    c = im.crop((max(0, x1-pad), max(0, y1-pad), x2+pad, y2+pad)); px = c.load()
    xs, ys = [], []
    for y in range(c.size[1]):
        for x in range(c.size[0]):
            r, g, b = px[x, y]
            if min(r, g, b) > 205: xs.append(x); ys.append(y)
    if not xs: print('none'); sys.exit()
    w = max(xs)-min(xs)+1; h = max(ys)-min(ys)+1
    print('w=%d h=%d %s' % (w, h, 'CLIPPED' if h < 0.9*w else 'ROUND'))
elif cmd == 'blank':  # luminance std-dev of region
    c = im.crop((x1, y1, x2, y2)).convert('L'); d = list(c.getdata()); m = sum(d)/len(d)
    sd = (sum((v-m)**2 for v in d)/len(d))**0.5
    print('std=%.1f %s' % (sd, 'BLANK' if sd < 6 else 'HAS_CONTENT'))
elif cmd == 'dark':   # max channel in region
    c = im.crop((x1, y1, x2, y2)); d = list(c.getdata())
    mx = max(max(p) for p in d); avg = sum(sum(p)/3 for p in d)/len(d)
    print('max=%d avg=%.1f %s' % (mx, avg, 'BLACK' if mx <= 14 else 'NOT_BLACK'))
