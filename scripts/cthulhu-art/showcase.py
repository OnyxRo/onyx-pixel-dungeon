"""Makes the page that shows the whole Cthulhu fight, from the pictures Showcase.java draws.
showcase.py <pictures folder> <page folder> <repo>"""
import os, shutil, sys
from concurrent.futures import ThreadPoolExecutor
from PIL import Image

src, out, repo = sys.argv[1:4]
os.makedirs(out + "/anim", exist_ok=True)
CROP = {"bar": (56, 20, 236, 169)}

def pack(name):
    d = f"{src}/{name}"
    fr = [Image.open(f"{d}/{f}").convert("RGB") for f in sorted(os.listdir(d))]
    if name in CROP: fr = [f.crop(CROP[name]) for f in fr]
    fr[0].save(f"{out}/anim/{name}.webp", save_all=True, append_images=fr[1:], duration=50, loop=0, lossless=True, method=2)

names = sorted(n for n in os.listdir(src) if os.path.isdir(f"{src}/{n}"))
with ThreadPoolExecutor(4) as ex: list(ex.map(pack, names))
shutil.copy(repo + "/core/src/main/assets/fonts/pixel_font.ttf", out + "/pixel_font.ttf")

PHASES = [
 ("sleep", "Phase 1", "The sleeper", 1200, 1020,
  "Walking in seals the arena. He dreams in the pit and nothing hurts him directly. You wake him by hurting his tentacles, 60 health each time.", [
  ("idle1", "At rest", "His eyes narrow and his tentacles sway. This face stays through phases 1 and 2.", ""),
  ("slam", "Slam", "A tentacle rears and marks a line of cells. Next turn it comes down for 20 to 30 and throws you back 2 cells. The floor under it breaks and falls into the void (not in this picture yet). His next roar brings a whole floor.", "Step off the marks. A slam never cuts you off from him. If it hits nobody, the tip gets stuck in the floor for about 3 turns."),
  ("strike", "Strike the stuck tip", "He feels it in his sleep. Each hit takes 60 health, calls two monsters and adds a tentacle to the next slam.", "The third hit wakes him."),
  ("summon", "Dream monsters", "Every 4 turns or so a monster rises near you, up to 10 at once.", ""),
  ("gaze", "The light", "Go invisible and his eyes lock on to you until it ends. You stay invisible, but he and nearly everything he commands can see you.", "Works in every phase."),
 ]),
 ("horde", "Phase 2", "The horde", 1020, 600,
  "He is awake and can be hurt. A new monster from anywhere in the game arrives every 2 turns, up to 18. This is the most dangerous stretch.", [
  ("roar", "Purple roar", "Every monster he can see turns into a random one and the ground becomes another world's. The first roar brings up to 8 more, later ones up to 3. He roars again every 12 turns until he dies.", ""),
  ("slam2", "Double slam", "Two tentacles at a time, one aimed at you and one beside you. They hit his own monsters for 60 to 90.", "Lead monsters into the marks. A hit on a stuck tip does double damage, at least 20."),
  ("mind", "Mind blast", "Rings of thought roll out of his head. 6 to 12 damage and 5 turns of vertigo.", ""),
  ("i_steal", "Quickslot thief", "Every 16 turns or so a tentacle takes an item out of your quickslots and uses it on you, by what kind of item it is. He throws throwables, blows up explosives, fires wands and guns, swings weapons, reads scrolls, and heals or shields himself with food, potions, armor and artifacts. Phases 2 and 3.", "Strike that tentacle to get it back. Nothing is used up or lost."),
  ("bar", "Status crush", "A tentacle wraps round his own health bar and crushes a status effect off it, about every 10 turns. He does this in phase 3 too.", ""),
 ]),
 ("eye3", "Phase 3", "The third eye", 600, 0,
  "At half health his forehead tears open and a third eye looks out. The constant horde stops. The roars go on, and he starts throwing things.", [
  ("eye", "The eye opens", "He can't be hurt for 4 turns while it opens.", "Use the turns to heal or move."),
  ("idle3", "At rest", "One open eye, and it stays that way until he dies.", ""),
  ("world", "Every roar is another world", "The floor changes to one of 18 worlds from the mods, never the same one twice in a row. Three monsters climb out of it.", ""),
  ("loot", "Thrown loot", "Every 6 turns a tentacle flings six of the dungeon's own items at marked cells, 12 to 20 each.", "One is always under your feet, so move."),
  ("beam", "Eye beam", "The eye charges and marks a purple line, then fires along it next turn for 25 to 40.", "Step off the line."),
  ("slam3", "Triple slam", "Three tentacles, one aimed at you and two near you.", "Three chances at a stuck tip."),
  ("gaze3", "The light, from the eye", "The same lock on, now from the third eye.", ""),
 ]),
 ("head", "Swallowed", "Inside his head", None, None,
  "The hit that should kill him makes him swallow you instead. You wake up behind the eye, and it wants to talk. These are pictures from the game, with borrowed art.", [
  ("talk", "The talk", "Three pages, two answers each. Then you choose.", "Say you don't want to kill it, or try."),
  ("eyefight", "Try to kill it", "500 health. Marked beams, more of them for each third it loses, rings, and two monsters at each third.", "Winning is the secret ending."),
  ("spared", "Let him sleep", "He lets you go and gives you the Eye of Yendor. Once a floor it shows the map and every monster for 20 turns, and it can walk you out to this ending.", ""),
  ("secret", "Nobody is dreaming", "The secret ending, for killing the eye. The dungeon was its dream.", "Either way you can go back and take the exit down."),
 ]),
 ("end", "The end", "His death", None, None,
  "He crumbles into the pit. The names of the mods float up out of his head, the seal breaks, and the exit opens where he was.", [
  ("death", "Death", "The way on leads to the hall of Yendor.", ""),
 ]),
 ("ideas", "Not in the game yet", "Ideas", None, None,
  "The last of the four attacks Onyx picked. The numbers are placeholders.", [
  ("i_glass", "Knock on the glass", "He knocks on your screen three times. Every cell under a crack falls away when the glass breaks.", "Read the cracks and walk to a clear cell."),
 ]),
]

def card(c):
    n, t, b, tip = c
    w, h = (180, 149) if n == "bar" else (280, 232)
    return f'''<figure><img src="anim/{n}.webp" width="{w}" height="{h}" alt="{t}, animated" loading="lazy">
<figcaption><h3>{t}</h3><p>{b}</p>{f'<p class="tip">{tip}</p>' if tip else ''}</figcaption></figure>'''

def section(p):
    id, k, t, a, z, blurb, cards = p
    bar = "" if a is None else f'''<div class="hp" role="img" aria-label="Health {a} to {z}"><i style="width:{a/12:.1f}%"></i><b style="left:{z/12:.1f}%;width:{(a-z)/12:.1f}%"></b><span>{a} to {z} health</span></div>'''
    return f'''<section id="{id}"><header><p class="k">{k}</p><h2>{t}</h2>{bar}<p class="lead">{blurb}</p></header><div class="grid">{"".join(map(card, cards))}</div></section>'''

nav = "".join(f'<a href="#{p[0]}">{p[2]}</a>' for p in PHASES)
html = f'''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Cthulhu, the whole fight</title>
<style>
@font-face{{font-family:Pixel;src:url(pixel_font.ttf)}}
:root{{--bg:#141013;--panel:#1f191d;--line:#3a3036;--text:#e8e0dc;--dim:#ab9fa3;--green:#8fc46a;--red:#c23b34;--purple:#b98af0}}
*{{box-sizing:border-box}}html{{scroll-behavior:smooth;scroll-padding-top:64px}}
body{{margin:0;background:var(--bg);color:var(--text);font:17px/1.5 "Segoe UI",system-ui,sans-serif}}
h1,h2,h3,.k,nav a,.hp span{{font-family:Pixel,monospace;font-weight:400}}
main,.top{{max-width:1180px;margin:auto;padding:0 20px}}
.top{{padding-top:48px;padding-bottom:20px}}h1{{font-size:48px;line-height:1.1;margin:0 0 10px;color:var(--green)}}.top p{{max-width:62ch;margin:0;color:var(--dim)}}
nav{{position:sticky;top:0;z-index:2;background:var(--bg);border-bottom:1px solid var(--line)}}nav div{{max-width:1180px;margin:auto;padding:10px 20px;display:flex;flex-wrap:wrap;gap:6px 24px}}
nav a{{color:var(--text);text-decoration:none;font-size:18px;padding:4px 0}}nav a:hover,nav a:focus-visible{{color:var(--green)}}
section{{padding:52px 0 12px}}.k{{margin:0;color:var(--purple);font-size:18px}}h2{{font-size:36px;line-height:1.15;margin:0 0 12px}}
.lead{{max-width:68ch;margin:12px 0 24px}}
.hp{{position:relative;height:26px;max-width:560px;background:#2a1517;border:2px solid #6d6467}}.hp i,.hp b{{position:absolute;top:0;bottom:0;left:0}}.hp i{{background:#5d2220}}.hp b{{background:var(--red)}}.hp span{{position:absolute;inset:0;text-align:center;line-height:22px;font-size:16px;text-shadow:1px 1px #000}}
.grid{{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,460px),1fr));gap:20px}}
figure{{margin:0;background:var(--panel);border:1px solid var(--line);display:flex;flex-direction:column}}
img{{width:100%;height:auto;aspect-ratio:280/232;image-rendering:pixelated;display:block;background:#17121a}}
figcaption{{padding:14px 18px 18px}}h3{{font-size:22px;margin:0 0 4px;color:var(--green);overflow-wrap:anywhere}}figcaption p{{margin:0}}.tip{{margin-top:8px!important;color:#f0cf7a}}
footer{{color:var(--dim);font-size:15px;padding:36px 0 60px;max-width:68ch}}
</style>
<div class="top"><h1>Cthulhu, the whole fight</h1><p>Every phase and animation in order. Yellow lines say what to do about it.</p></div>
<nav aria-label="Phases"><div>{nav}</div></nav>
<main>{"".join(map(section, PHASES))}
<footer>His face, tentacles, light, beam and rings are drawn by the game's own code. The thrown loot, the changing ground and the monsters are small re-creations with the game's art, so timing in play can differ a little.</footer></main></html>'''
open(out + "/index.html", "w", encoding="utf8").write(html)
print(len(names), "animations", sum(os.path.getsize(f"{out}/anim/{n}.webp") for n in names) // 1024, "KB")
