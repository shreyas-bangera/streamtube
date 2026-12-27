"""Party hat for the logo (24x19dp slot over the app icon's top; the app hides rows 0-42 of 202). python3 hat.py FRAMES OUTDIR"""
import math,sys,os
def frame(p):
    t=5*math.sin(2*math.pi*p); g=lambda k:.5+.5*math.sin(2*math.pi*(p*2+k))
    conf=''.join(f'<rect x="{x}" y="{y+3*math.sin(2*math.pi*(p+k*.3)):.1f}" width="11" height="7" rx="2" fill="{c}" transform="rotate({40*k+30*math.sin(2*math.pi*p+k):.0f} {x+5} {y+3})"/>' for k,(x,y,c) in enumerate(((158,56,'#5FD3FF'),(186,74,'#FFD54F'),(214,54,'#6BE59A'),(236,82,'#FF9AD5'),(140,78,'#FFFFFF'))))
    pom=''.join(f'<path d="M0,0 L{17*math.cos(a+t*.03):.1f},{17*math.sin(a+t*.03):.1f}" stroke="{("#FFD54F","#FFF3B0")[k%2]}" stroke-width="7" stroke-linecap="round"/>' for k,a in enumerate(i*math.pi/5 for i in range(10)))
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="256" height="202" viewBox="0 0 256 202"><defs><clipPath id="c"><path d="M-46,30 L0,-44 L46,30 Q0,46 -46,30 Z"/></clipPath></defs>
{conf}<g transform="translate(54,100) scale(.8) rotate({-22+t:.1f})"><g clip-path="url(#c)"><rect x="-60" y="-60" width="130" height="120" fill="#2A5BD7"/>
<path d="M-60,16 L60,-14 M-60,48 L60,18 M-60,-16 L60,-46" stroke="#FFD54F" stroke-width="13"/><path d="M-60,-60 L-12,40 L-60,60 Z" fill="#fff" opacity=".18"/></g>
<path d="M-46,30 L0,-44 L46,30 Q0,46 -46,30 Z" fill="none" stroke="#14327F" stroke-width="4" stroke-linejoin="round"/>
<path d="M-46,31 Q0,48 46,31" fill="none" stroke="#FFF6DC" stroke-width="11" stroke-linecap="round"/><g transform="translate(0,-44) scale(.82)">{pom}</g></g></svg>'''
if __name__=='__main__':
    n=int(sys.argv[1]); os.makedirs(sys.argv[2],exist_ok=True)
    for i in range(n): open(f'{sys.argv[2]}/h{i:02d}.svg','w').write(frame(i/n))
