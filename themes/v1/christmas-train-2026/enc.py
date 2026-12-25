import sys,glob
from PIL import Image
d,out,ms,q,aq=sys.argv[1],sys.argv[2],int(sys.argv[3]),int(sys.argv[4]),int(sys.argv[5])
fr=[Image.open(f).convert('RGBA') for f in sorted(glob.glob(d+'/*.png'))]
fr[0].save(out,save_all=True,append_images=fr[1:],duration=ms,loop=0,quality=q,alpha_quality=aq,method=4)
