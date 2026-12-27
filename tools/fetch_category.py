"""Candidates from Wikimedia Commons categories (no search API, which was throttling), openly licensed only."""
import json,os,re,time,urllib.parse,urllib.request
UA={"User-Agent":"HashBaby/0.4 (https://github.com/yagna-1/hash-baby)"}
Q="""egg|Boiled eggs
green-peas|Green peas;Peas
ghee|Ghee
chicken|Chicken meat dishes;Cooked chicken
mutton|Mutton dishes;Mutton curry
coconut|Coconuts
makhana|Makhana;Euryale ferox seeds
yam|Amorphophallus paeoniifolius corms;Yams
drumstick-leaves|Moringa oleifera leaves
green-beans|Green beans
broccoli|Broccoli
watermelon|Cut watermelons;Watermelons
muskmelon|Cantaloupes
dates|Dates (fruit);Dried dates
horse-gram|Macrotyloma uniflorum
foxtail-millet|Foxtail millet seeds;Setaria italica
little-millet|Panicum sumatrense
quinoa|Quinoa seeds;Cooked quinoa
sardine|Sardines as food
flaxseed|Flax seeds
pineapple|Cut pineapples;Pineapples
peach|Peaches
fig|Figs
ivy-gourd|Coccinia grandis fruit;Coccinia grandis
colocasia|Taro corms
cabbage|Cabbages
fenugreek-leaves|Fenugreek leaves;Trigonella foenum-graecum
ragi-porridge|Ragi dishes;Eleusine coracana grains
peanut|Peanuts
sesame|Sesame seeds
poha|Poha
toor-dal|Pigeon peas as food;Toor dal
jowar|Sorghum grains
chana-dal|Chana dal
moth-bean|Vigna aconitifolia
dry-peas|Split peas;Dried peas
field-beans|Lablab purpureus pods
maize|Sweet corn
daliya|Bulgur
kodo-millet|Paspalum scrobiculatum
barnyard-millet|Echinochloa frumentacea
amaranth-seed|Amaranth seeds
red-rice|Red rice
curd-rice|Curd rice
dal-rice|Dal bhat
vegetable-khichdi|Khichdi
upma|Upma
pongal|Pongal (dish)
uttapam|Uttapam
idiyappam|Idiyappam
soft-paratha|Parathas
sattu|Sattu
malabar-spinach|Basella alba
gongura|Gongura;Hibiscus sabdariffa leaves
mint|Mentha leaves
coriander-leaves|Coriander leaves
colocasia-leaves|Colocasia esculenta leaves
snake-gourd|Trichosanthes cucumerina fruit
knol-khol|Kohlrabi
broad-beans|Vicia faba (food)
sweet-lime|Citrus limetta
jamun|Syzygium cumini fruit
indian-jujube|Ziziphus mauritiana fruit
litchi|Lychees
wood-apple|Limonia acidissima
tender-coconut-flesh|Tender coconuts
raisins|Raisins
raw-papaya|Green papayas
rohu|Labeo rohita
catla|Catla catla
crab|Crab dishes"""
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
    for cat in cats.split(";"):
        b=get("https://commons.wikimedia.org/w/api.php?"+urllib.parse.urlencode(dict(action="query",format="json",
            generator="categorymembers",gcmtitle="Category:"+cat,gcmtype="file",gcmlimit=50,
            prop="imageinfo",iiprop="url|extmetadata|mime",iiurlwidth=500)))
        for p in (json.loads(b).get("query",{}).get("pages",{}).values() if b else []):
            if "imageinfo" not in p: continue
            i=p["imageinfo"][0]; m=i.get("extmetadata",{}); lic=text(m,"LicenseShortName")
            if i.get("mime")!="image/jpeg" or not re.match(r"(CC0|Public domain|CC BY(-SA)? )",lic): continue
            found.append((0 if text(m,"Assessments") else 1,len(found),i,lic,text(m,"Artist")[:80] or "Unknown"))
        time.sleep(1)
        if len(found)>=8: break
    for _,_,i,lic,author in sorted(found,key=lambda x:x[:2])[:8]:
        data=get(i["thumburl"])
        if not data or data[:2]!=b"\xff\xd8": continue
        n=len(meta[slug]); open(f"out/{slug}--{n}.jpg","wb").write(data)
        meta[slug].append(dict(n=n,license=lic,author=author,page=i["descriptionurl"])); time.sleep(1)
    print(slug,len(found),len(meta[slug]),flush=True)
    json.dump(meta,open("out/meta.json","w"),indent=1)
