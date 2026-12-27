"""Second pass: several plain searches per food, edible form first. Logs API errors."""
import json,os,re,time,urllib.parse,urllib.request
UA={"User-Agent":"HashBaby/0.3 (https://github.com/yagna-1/hash-baby)"}
OK=re.compile(r"^(cc0|public domain|pd|cc by(-sa)? \d)",re.I)
BAD=re.compile(r"illustration|drawing|koehler|köhler|thomé|blanco|map|logo|museum|pub|inn|tree|flower|field|plantation",re.I)
Q="""almond-milk-none|
amaranth-leaves|amaranth greens bunch;red amaranth vegetable;thotakura
apple|apples fruit white background;red apple sliced
ash-gourd|ash gourd cut pieces;winter melon sliced
avocado|avocado halved;avocado cut
bajra|pearl millet grain
banana|bananas bunch yellow
barley|pearl barley
brinjal|brinjal vegetable market;eggplants
cashew|cashew kernels
cauliflower|cauliflower head white background;cauliflower
cheese|cheddar cheese block;cheese slices
chicken|boiled chicken pieces;roast chicken breast sliced
coconut|coconut halves;fresh coconut cut
colocasia|taro corms;arbi vegetable
cow-s-milk|glass of milk;milk glass drink
curd|dahi bowl;yogurt bowl plain
custard-apple|sugar apple fruit cut open;custard apple fruit
dates|dried dates fruit bowl;medjool dates
dosa|plain dosa plate
drumstick-leaves|moringa leaves bunch;moringa leaves
egg|boiled eggs halved;hard boiled egg
fenugreek-leaves|methi leaves bunch;fresh fenugreek leaves
fig|fresh figs cut
fish|steamed fish fillet;cooked fish plate
flaxseed|flax seeds;linseed close
foxtail-millet|foxtail millet grains
ghee|ghee bowl;clarified butter jar
grapes|grapes fruit bunch white background;table grapes
green-peas|green peas shelled
jackfruit|jackfruit cut bulbs;ripe jackfruit pieces
jowar|sorghum grain
kiwi|kiwifruit halved
little-millet|little millet grain;Panicum sumatrense seeds
makhana|makhana roasted;fox nuts
mango|mango sliced
masoor-dal|red lentils
moong-dal|split mung beans yellow dal
mutton|mutton curry bowl
oats|porridge oats bowl;oatmeal porridge
okra|okra pods harvested
papaya|papaya cut
peach|peaches fruit;peach halves
peanut|peanuts shelled
pineapple|pineapple sliced;pineapple fruit cut
plum|plums fruit
potato|potatoes vegetables
prawns|cooked prawns
pumpkin|pumpkin slices cut
quinoa|cooked quinoa bowl;quinoa grain
radish|white radish daikon
raw-banana|green plantains;raw bananas
rice|cooked rice bowl
ridge-gourd|ridge gourd vegetable;Luffa acutangula fruit market
salmon|salmon fillet cooked
sardine|sardines fresh;grilled sardines
sesame|sesame seeds
spinach|spinach leaves bunch
strawberry|strawberries fruit
suji|semolina;upma bowl
toor-dal|toor dal;split pigeon peas
tomato|tomatoes
watermelon|watermelon slices
wheat|wheat grains kernels
yam|elephant foot yam cut;suran vegetable
zucchini|zucchini courgettes
ivy-gourd|ivy gourd vegetable;tindora
cluster-beans|cluster beans vegetable;guar beans
amla|amla fruits;Indian gooseberry fruit
cucumber|cucumber slices
pear|pears fruit
orange|orange fruit slices
carrot|carrots"""
def get(url):
    for n in range(3):
        try:
            with urllib.request.urlopen(urllib.request.Request(url,headers=UA),timeout=60) as r: return r.read()
        except Exception as e:
            print("retry",n,e,flush=True); time.sleep(5*(n+1))
def api(**kw):
    kw.update(format="json",formatversion=2)
    for n in range(4):
        b=get("https://commons.wikimedia.org/w/api.php?"+urllib.parse.urlencode(kw))
        j=json.loads(b) if b else {}
        if "error" not in j: return j
        print("api error",j["error"],flush=True); time.sleep(15*(n+1))
    return {}
os.makedirs("out",exist_ok=True); meta={}; START=time.time()
for line in Q.split("\n"):
    slug,qs=line.split("|",1)
    if not qs: continue
    titles=[]
    for q in qs.split(";"):
        s=api(action="query",list="search",srsearch=q+" filetype:bitmap",srnamespace=6,srlimit=12)
        titles+=[h["title"] for h in s.get("query",{}).get("search",[]) if h["title"] not in titles and not BAD.search(h["title"])]
        time.sleep(1)
    found={}
    for k in range(0,len(titles[:20]),10):
        j=api(action="query",titles="|".join(titles[k:k+10]),prop="imageinfo",iiprop="url|extmetadata|mime",iiurlwidth=500); time.sleep(1)
        found.update({p["title"]:p["imageinfo"][0] for p in j.get("query",{}).get("pages",[]) if "imageinfo" in p})
    got=0; meta[slug]=[]
    for t in titles:
        i=found.get(t)
        if not i or i.get("mime")!="image/jpeg": continue
        m=i.get("extmetadata",{}); lic=m.get("LicenseShortName",{}).get("value","")
        if not OK.match(lic) or re.search(r"\b(nc|nd)\b",lic,re.I): continue
        data=get(i["thumburl"])
        if not data: continue
        open(f"out/{slug}--{got+4}.jpg","wb").write(data)
        meta[slug].append(dict(n=got+4,file=t,license=lic,page=i["descriptionurl"],
            author=re.sub("<[^>]+>","",m.get("Artist",{}).get("value","Unknown")).strip()[:80]))
        got+=1; time.sleep(1)
        if got==3: break
    print(slug,got,flush=True)
    json.dump(meta,open("out/meta2.json","w"),indent=1)
    if time.time()-START>780: print("time budget reached",flush=True); break
json.dump(meta,open("out/meta2.json","w"),indent=1)
