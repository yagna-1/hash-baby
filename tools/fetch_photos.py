"""Fetch openly licensed candidate photos from Wikimedia for a person to choose from."""
import json,os,re,sys,time,urllib.parse,urllib.request
sys.path.insert(0,"tools")
from photo_queries import Q
UA={"User-Agent":"HashBaby/0.3 (https://github.com/yagna-1/hash-baby)"}
OK=re.compile(r"^(cc0|public domain|pd|cc by(-sa)? \d)",re.I)
def get(url):
    for n in range(5):
        try:
            with urllib.request.urlopen(urllib.request.Request(url,headers=UA),timeout=60) as r: return r.read()
        except Exception as e:
            print("retry",n,e); time.sleep(5*(n+1))
def api(host,**kw):
    kw.update(format="json",formatversion=2)
    b=get(f"https://{host}/w/api.php?"+urllib.parse.urlencode(kw)); return json.loads(b) if b else {}
def info(titles):
    j=api("commons.wikimedia.org",action="query",titles="|".join(titles),prop="imageinfo",iiprop="url|extmetadata|mime",iiurlwidth=640)
    return {p["title"]:p["imageinfo"][0] for p in j.get("query",{}).get("pages",[]) if "imageinfo" in p}
os.makedirs("out",exist_ok=True); meta={}
for name,(wiki,search) in Q.items():
    slug=re.sub(r"[^a-z0-9]+","-",name.lower()).strip("-")
    j=api("en.wikipedia.org",action="query",titles=wiki,prop="pageimages",piprop="name",redirects=1)
    titles=["File:"+p["pageimage"].replace("_"," ") for p in j.get("query",{}).get("pages",[]) if p.get("pageimage")]
    s=api("commons.wikimedia.org",action="query",list="search",srsearch=search+" filetype:bitmap",srnamespace=6,srlimit=8)
    titles+=[h["title"] for h in s.get("query",{}).get("search",[]) if h["title"] not in titles]
    found=info(titles); got=0; meta[slug]=[]
    for t in titles:
        i=found.get(t)
        if not i or i.get("mime") not in ("image/jpeg","image/png"): continue
        m=i.get("extmetadata",{}); lic=m.get("LicenseShortName",{}).get("value","")
        if not OK.match(lic) or re.search(r"\b(nc|nd)\b",lic,re.I): continue
        data=get(i["thumburl"])
        if not data: continue
        open(f"out/{slug}--{got}.jpg","wb").write(data)
        meta[slug].append(dict(file=t,license=lic,page=i["descriptionurl"],
            author=re.sub("<[^>]+>","",m.get("Artist",{}).get("value","Unknown")).strip()[:80]))
        got+=1; time.sleep(0.4)
        if got==4: break
    print(slug,got,flush=True)
json.dump(meta,open("out/meta.json","w"),indent=1)
