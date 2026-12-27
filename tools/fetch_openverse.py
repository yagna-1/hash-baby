"""Candidates from Openverse (openly licensed only) for the foods that still lack a good photo."""
import json,os,time,urllib.parse,urllib.request
UA={"User-Agent":"HashBaby/0.4 (https://github.com/yagna-1/hash-baby)"}
Q="""ragi-porridge|ragi porridge;finger millet porridge
egg|boiled egg halves
peanut|peanuts
sesame|sesame seeds
jowar|sorghum grain
poha|poha
toor-dal|toor dal;split pigeon peas
chickpeas|chickpeas
green-peas|green peas bowl
ghee|ghee
chicken|cooked chicken pieces;roast chicken
mutton|mutton curry;lamb curry
coconut|fresh coconut cut
makhana|makhana;fox nuts
yam|elephant foot yam;yam root
drumstick-leaves|moringa leaves
green-beans|green beans
broccoli|broccoli
watermelon|watermelon slices
muskmelon|cantaloupe slices
dates|dates fruit dried
horse-gram|horse gram
foxtail-millet|foxtail millet;millet grain
little-millet|little millet;millet grains
quinoa|quinoa bowl
sardine|sardines
flaxseed|flax seeds
pineapple|pineapple slices
peach|peaches
fig|fresh figs
ivy-gourd|ivy gourd;tindora
colocasia|taro root
cabbage|cabbage
fenugreek-leaves|methi leaves;fenugreek leaves"""
def get(url):
    for n in range(3):
        try:
            with urllib.request.urlopen(urllib.request.Request(url,headers=UA),timeout=45) as r: return r.read()
        except Exception as e:
            print("retry",n,e,flush=True); time.sleep(20*(n+1))
os.makedirs("out",exist_ok=True); meta={}; START=time.time()
for line in Q.split("\n"):
    slug,qs=line.split("|"); got=0; meta[slug]=[]
    for q in qs.split(";"):
        if got>=5 or time.time()-START>900: break
        b=get("https://api.openverse.org/v1/images/?"+urllib.parse.urlencode(
            dict(q=q,license="cc0,pdm,by,by-sa",category="photograph",page_size=12,mature="false")))
        time.sleep(3.5)
        for r in (json.loads(b)["results"] if b else []):
            if got>=5: break
            data=get(r["thumbnail"])
            if not data or data[:2]!=b"\xff\xd8": continue
            open(f"out/{slug}--{got}.jpg","wb").write(data)
            meta[slug].append(dict(n=got,title=(r.get("title") or "")[:80],author=(r.get("creator") or "Unknown")[:80],
                license=(r["license"]+" "+(r.get("license_version") or "")).strip(),page=r["foreign_landing_url"]))
            got+=1; time.sleep(0.5)
    print(slug,got,flush=True)
    json.dump(meta,open("out/meta.json","w"),indent=1)
