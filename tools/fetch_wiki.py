"""Candidates from Wikimedia Commons categories (no search API, which was throttling), openly licensed only."""
import json,os,re,time,urllib.parse,urllib.request
UA={"User-Agent":"HashBaby/0.4 (https://github.com/yagna-1/hash-baby)"}
Q="""jowar|Sorghum;Sorghum bicolor seeds;Sorghum grain
toor-dal|Pigeon pea;Split pigeon peas
chickpeas|Chickpea;Chickpeas
coconut|Coconut;Coconut meat
yam|Elephant foot yam;Yam (vegetable)
horse-gram|Macrotyloma uniflorum;Horse gram
pineapple|Pineapple;Pineapple slices
ivy-gourd|Coccinia grandis;Ivy gourd
wood-apple|Limonia;Wood apple
ragi-porridge|Ragi mudde;Finger millet;Ragi malt
chicken|Chicken as food;Roast chicken
drumstick-leaves|Moringa oleifera;Moringa
watermelon|Watermelon
muskmelon|Muskmelon;Cantaloupe
quinoa|Quinoa
sardine|Sardines as food;Sardine
flaxseed|Flax;Linseed
colocasia|Taro
cabbage|Cabbage
chana-dal|Chana dal;Dal
field-beans|Lablab purpureus;Hyacinth bean
maize|Sweet corn;Corn on the cob
barnyard-millet|Echinochloa esculenta;Japanese millet
amaranth-seed|Amaranth grain
vegetable-khichdi|Khichdi
soft-paratha|Paratha
coriander-leaves|Coriander
snake-gourd|Trichosanthes cucumerina;Snake gourd
broad-beans|Vicia faba;Broad bean
sweet-lime|Citrus limetta;Sweet lemon
jamun|Syzygium cumini;Jambul
indian-jujube|Ziziphus mauritiana
tender-coconut-flesh|Coconut water;Young coconut
raw-papaya|Green papaya salad;Papaya"""
def get(url):
    for n in range(4):
        try:
            with urllib.request.urlopen(urllib.request.Request(url,headers=UA),timeout=45) as r: return r.read()
        except Exception as e:
            print("retry",n,e,flush=True); time.sleep(10*(n+1))
def text(m,k): return re.sub(r"<[^>]+>","",m.get(k,{}).get("value","")).strip()
os.makedirs("out",exist_ok=True); meta={}; START=time.time()
for line in Q.split("\n"):
    slug,cats=line.split("|"); meta[slug]=[]; found=[]
    if time.time()-START>1200: break
    for title in cats.split(";"):
        # every photo used in the Wikipedia article on this food, lead image first
        b=get("https://en.wikipedia.org/w/api.php?"+urllib.parse.urlencode(dict(action="query",format="json",redirects=1,
            generator="images",titles=title,gimlimit=30,prop="imageinfo",iiprop="url|extmetadata|mime",iiurlwidth=500)))
        for p in (json.loads(b).get("query",{}).get("pages",{}).values() if b else []):
            if "imageinfo" not in p: continue
            i=p["imageinfo"][0]; m=i.get("extmetadata",{}); lic=text(m,"LicenseShortName")
            if i.get("mime")!="image/jpeg" or not re.match(r"(CC0|Public domain|CC BY(-SA)? )",lic): continue
            if any(x[2]["descriptionurl"]==i["descriptionurl"] for x in found): continue
            found.append((len(found),len(found),i,lic,text(m,"Artist")[:80] or "Unknown"))
        time.sleep(1)
        if len(found)>=11: break
    for _,_,i,lic,author in sorted(found,key=lambda x:x[:2])[:11]:
        data=get(i["thumburl"])
        if not data or data[:2]!=b"\xff\xd8": continue
        n=len(meta[slug]); open(f"out/{slug}--{n}.jpg","wb").write(data)
        meta[slug].append(dict(n=n,license=lic,author=author,page=i["descriptionurl"])); time.sleep(1)
    print(slug,len(found),len(meta[slug]),flush=True)
    json.dump(meta,open("out/meta.json","w"),indent=1)
