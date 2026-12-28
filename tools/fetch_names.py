"""Round 7: full-text search of Commons by scientific and Indian names.
Candidates from Wikimedia Commons categories (no search API, which was throttling), openly licensed only."""
import json,os,re,time,urllib.parse,urllib.request
UA={"User-Agent":"HashBaby/0.4 (https://github.com/yagna-1/hash-baby)"}
Q="""jowar|Sorghum bicolor grain;jowar;white sorghum seeds;jonnalu;Sorghum panicle
watermelon|Citrullus lanatus fruit cut;watermelon cross section;red watermelon slice;tarbooj
wood-apple|Limonia acidissima fruit;Feronia elephantum;kaith fruit;velaga pandu;bael wood apple Limonia
raw-papaya|green papaya;unripe papaya fruit;Carica papaya unripe;green papaya cut"""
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
    for query in cats.split(";"):
        b=get("https://commons.wikimedia.org/w/api.php?"+urllib.parse.urlencode(dict(action="query",format="json",
            generator="search",gsrsearch=query+" filetype:bitmap",gsrnamespace=6,gsrlimit=20,
            prop="imageinfo",iiprop="url|extmetadata|mime",iiurlwidth=500)))
        for p in (json.loads(b).get("query",{}).get("pages",{}).values() if b else []):
            if "imageinfo" not in p: continue
            i=p["imageinfo"][0]; m=i.get("extmetadata",{}); lic=text(m,"LicenseShortName")
            if i.get("mime")!="image/jpeg" or not re.match(r"(CC0|Public domain|CC BY(-SA)? )",lic): continue
            if any(x[2]["descriptionurl"]==i["descriptionurl"] for x in found): continue
            found.append((p.get("index",99),len(found),i,lic,text(m,"Artist")[:80] or "Unknown"))
        time.sleep(1)
    # a few from each query, so one name cannot crowd out the others
    for _,_,i,lic,author in sorted(found,key=lambda x:x[:2])[:32]:
        data=get(i["thumburl"])
        if not data or data[:2]!=b"\xff\xd8": continue
        n=len(meta[slug]); open(f"out/{slug}--{n}.jpg","wb").write(data)
        meta[slug].append(dict(n=n,license=lic,author=author,page=i["descriptionurl"])); time.sleep(1)
    print(slug,len(found),len(meta[slug]),flush=True)
    json.dump(meta,open("out/meta.json","w"),indent=1)
