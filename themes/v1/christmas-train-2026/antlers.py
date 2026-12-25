"""Reindeer antlers, ears and holly for the logo (24x19dp slot over the app icon's top). python3 antlers.py FRAMES OUTDIR"""
import math,sys,os
def frame(p):
    e=11*max(0,math.sin(2*math.pi*p*2))*(1 if p<.5 else 0)     # two quick ear flicks, then a rest
    a=2.2*math.sin(2*math.pi*p); g=.5+.5*math.sin(2*math.pi*p*2)
    side=lambda: f'''<g transform="translate(-6,106) scale(1.04,.62) translate(0,-98) rotate({a:.2f} 100 96)"><path d="M104,98 C100,72 78,66 62,44 C54,32 52,20 56,8 M82,64 C66,66 50,62 38,48 M62,44 C48,42 38,34 34,20 M92,76 C96,62 94,48 100,36" fill="none" stroke="#5E3A1C" stroke-width="17" stroke-linecap="round"/>
<path d="M104,98 C100,72 78,66 62,44 C54,32 52,20 56,8 M82,64 C66,66 50,62 38,48 M62,44 C48,42 38,34 34,20 M92,76 C96,62 94,48 100,36" fill="none" stroke="#D9A566" stroke-width="10" stroke-linecap="round"/></g>
<g transform="translate(0,8) rotate({-e:.2f} 78 100)"><path d="M84,92 C58,74 26,78 10,96 C24,118 60,120 84,108 Z" fill="#7A4C28"/><path d="M74,96 C56,86 36,86 24,96 C36,108 58,108 74,102 Z" fill="#F2B8A0"/></g>'''
    h=''.join(f'<circle cx="{x}" cy="{y}" r="11" fill="#F4C04A" stroke="#8A5B10" stroke-width="2.5"/><circle cx="{x-3}" cy="{y-4}" r="3.4" fill="#FFF8D8"/><path d="M{x-6},{y+3} l12,0" stroke="#8A5B10" stroke-width="2.4" stroke-linecap="round"/>' for x,y in ((117,112),(139,112),(128,98)))
    leaf='M128,108 C106,86 84,92 70,106 C78,110 80,116 78,124 C96,126 112,122 128,108 Z'
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="256" height="202" viewBox="0 0 256 202">{side()}<g transform="translate(256,0) scale(-1,1)">{side()}</g>
<path d="{leaf}" fill="#2FA35A" stroke="#14592F" stroke-width="3"/><path d="{leaf}" fill="#24854A" stroke="#14592F" stroke-width="3" transform="translate(256,0) scale(-1,1)"/>{h}
<path d="M128,{58-4*g:.1f} q3,12 14,14 q-11,2 -14,14 q-3,-12 -14,-14 q11,-2 14,-14 Z" fill="#FFE08A" opacity="{g:.2f}"/></svg>'''
if __name__=='__main__':
    n=int(sys.argv[1]); os.makedirs(sys.argv[2],exist_ok=True)
    for i in range(n): open(f'{sys.argv[2]}/a{i:02d}.svg','w').write(frame(i/n))
