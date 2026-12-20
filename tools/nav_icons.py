"""Offline conversion. Arguments are NEU repository and Skyblocker checkout."""
from pathlib import Path
import base64, gzip, json, re, shutil, sys, uuid

repo, sky = map(Path, sys.argv[1:3])
resources = Path('src/main/resources')
shutil.copyfile(repo/'LICENSE', resources/'META-INF/NEU-LICENSE')
popup = (sky/'src/main/java/de/hysky/skyblocker/utils/render/gui/ItemSelectionPopup.java').read_text()
overlays = {p.stem:p for p in sorted(repo.glob('itemsOverlay/*/*.snbt'))}
pets = json.loads((repo/'constants/petnums.json').read_text())
legacy = dict(skull='player_head', fish='cod', mob_spawner='spawner', stained_hardened_clay='red_terracotta',
              monster_egg='infested_stone', firework_charge='firework_star', spawn_egg='pig_spawn_egg',
              stained_glass_pane='black_stained_glass_pane',map='map')
rows = []

def match(pattern, text, fallback=''):
    m = re.search(pattern, text, re.M)
    return m[1] if m else fallback

def add(name, key, item, value, parts, sky_id):
    if value:
        # Legacy entries may have missing Base64 padding or unquoted JSON keys.
        decoded = base64.b64decode(value+'===').decode()
        url = match(r'(https?://textures[.]minecraft[.]net/texture/[0-9a-fA-F]+)', decoded)
        if not url:
            raise ValueError(key)
        payload = json.dumps({'textures':{'SKIN':{'url':url}}}, separators=(',',':'))
        value = base64.b64encode(payload.encode()).decode()
        profile = uuid.uuid5(uuid.NAMESPACE_URL, value)
        ids = ','.join(str(int.from_bytes(profile.bytes[i:i+4], 'big', signed=True)) for i in range(0,16,4))
        parts.append('minecraft:profile={id:[I;'+ids+'],properties:[{name:"textures",value:"'+value+'"}]}')
    parts.append('minecraft:custom_data={id:'+json.dumps(sky_id)+'}')
    rows.append([name, key, item, '['+','.join(parts)+']'])

for name, texture in re.findall(r'Pair.of\("([^"]+)", "([0-9a-f]+)"\)', popup):
    data = json.dumps({'textures':{'SKIN':{'url':'http://textures.minecraft.net/texture/'+texture}}})
    add(name, '', 'minecraft:player_head', base64.b64encode(data.encode()).decode(), [], '')

head_count = len(rows)
order = {}
for path in sorted(repo.glob('items/*.json')):
    key = path.stem
    data = json.loads(path.read_text())
    name = re.sub('§.', '', data['displayname'])
    if '{LVL}' in name:
        pet, _, tier = key.partition(';')
        levels = list(pets.get(pet, {}).get(['COMMON','UNCOMMON','RARE','EPIC','LEGENDARY','MYTHIC','DIVINE','SPECIAL','VERY_SPECIAL'][int(tier)], {}))
        name = name.replace('{LVL}', levels[0]+' ➡ '+levels[-1] if levels else '1 ➡ 100')
    raw = data.get('nbttag','')
    overlay = overlays[key].read_text() if key in overlays else ''
    old = data['itemid'].split(':')[-1]
    fallback = name.lower().replace(' ','_') if old=='banner' else legacy.get(old,old)
    item = match(r'^\tid: "([^"]+)"',overlay,'minecraft:'+fallback)
    sky_id = match(r'^\t\t\tid: "([^"]+)"', overlay, match(r'\bid:"([^"]+)"',raw,key))
    value = match(r'\bvalue: "([a-zA-Z0-9+/=]+)"',overlay) if '"minecraft:profile":' in overlay else ''
    if not value and item=='minecraft:player_head':
        value = match(r'Value:"([^"]+)"',raw)
    parts = []
    model = match(r'"minecraft:item_model": "([^"]+)"',overlay) if overlay else match(r'ItemModel:"([^"]+)"',raw)
    if model:
        parts.append('minecraft:item_model="'+model+'"')
    banner = match(r'"minecraft:banner_patterns": (\[[\s\S]+?\n\t\t\])',overlay)
    if banner:
        parts.append('minecraft:banner_patterns='+re.sub(r'\s+','',banner))
    if item=='minecraft:enchanted_book' and ';' in sky_id:
        sky_id='ENCHANTED_BOOK'
    order[key]=(re.sub(r'.\d+$','',sky_id),len(sky_id),sky_id,key)
    add(name,key,item,value,parts,sky_id)

rows[head_count:] = sorted(rows[head_count:],key=lambda row: order[row[1]])

print(len(rows), 'icons')
payload = json.dumps(rows,ensure_ascii=False,separators=(',',':')).encode()
(resources/'assets/u0addons/nav.json.gz').write_bytes(gzip.compress(payload,mtime=0))
