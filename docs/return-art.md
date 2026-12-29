# 《退信所》画面与声音制作档案

这是一段原创的湖岸故事。人物、地点、信件、邮戳和事件为本项目设计。制作使用内置 image_gen 生成绘画素材，使用 Sound 生成两段原创器乐与四段物件和环境声。游戏运行时从本地资源读取图像和声音，离线完成交互。两处旧音效沿用本工程的 `watch-wind.wav` 和 `watch-echo.wav`。

## 画面怎么组合

每一处现场用同机位两张画表现两次冬天。鼠标拉动年份时，程序沿手指所在的位置裁切第二层，并在各自的年代绘制环境、物件和可触摸的位置。暖色的老宅有一段向上漫过整屋的水线。窗口的雪、湖上水纹、气泡、围巾、钟表、红灯与小船分别绘制。

人物、物件特写和地图使用独立画面。信件上的汉字、物品提示、钟面、年份和邮戳都在运行时排版。标题由字体字形加漏墨处理绘制。值班簿的墨迹是可擦除的独立图层。纸面纹理来自簿页。物件和邮筒的遮挡让信封真正滑过投递口。没有以录像或整张界面截图充当交互。

| 现场 | 一九九九年 | 一九七九年 |
| --- | --- | --- |
| 退信所 | office | office79 |
| 旧渡口 | pier | pier79 |
| 白桦林 | forest | forest79 |
| 老宅 | cottage | memory |
| 灯塔 | tower | tower79 |
| 候船厅 | sunken | dry |

## 图像文件与最终提示词

下面是实际生成使用的英文提示词。场景和人物续画使用本项目已生成的原画作为参考。印刷风格的共同前缀只列一次，条目中以“共同前缀”标明。文件位于 `SnowValley/resources/art`。

### 原画共同前缀

> Original illustration for a mysterious 2D point-and-click narrative game about a woman returning to a remote post office by a lake in winter. Strict art direction: vintage European graphic novel and midcentury Japanese printed picture-book, entirely drawn by hand with sharply defined black-brown ink contours, selective black shapes, very flat screenprinted spot colors. Believable but delicately irregular draughtsmanship. Economical rhythmic hatching with a fine nib. Faint mottling of worn paper and delicate misregistered ink. Ancient folk surrealism, elegant and darkly melancholy, mysterious adult atmosphere, unsettling calm in the manner of an absurdist lithograph. NO painterly brushwork, gradients, concept art, digital glow, radial lighting, bloom, photorealism, plastic, 3D renders, anime or cute cartoon looks. Limited pigments only: cold verdigris and grey blue, deep ink charcoal, ivory, muted tobacco ochre, accents of sealing wax vermilion. Vivid understated shapes. All lettering and interactive elements will be added later: absolutely NO text, NO letters, NO numbers, NO logo, NO typography, NO signatures, NO icons or menu, NO borders. Image fills a WIDE 16:9 landscape frame to the very edges. No painted falling snowflakes or birds; added in engine.

### 回忆共同前缀

> Please EDIT THE FIRST REFERENCE image alone. It's the same illustration at a different time for a game with TWO REGISTERED ANIMATION CELS. Keep absolutely identical positions, edges, scale, framing, perspective and object shape placement to the FIRST reference image. It must be able to be directly overlaid with the FIRST image with no misalignment. Do not recompose OR zoom in. No added borders. First image is the EXACT artwork you are editing, further images for matching the style and characters only. Still WIDE 16:9.
Change the palette, lighting and atmosphere of the existing FIRST scene into WINTER NIGHT at seven pm 20 years earlier, the same night as the sky through the window of the second reference. Subtle printed European graphic novel woodcut, body of quiet dark prussian indigo and deep dusty blue, charcoal black-brown hand inked contours, softly stippled weathered paper tooth, old ocher gold and vermilion as tiny accents, flat pale cream moonlight with no digital glow. Raw and elegant. Beautiful soft night blues with plenty of delicate tonal detail, easily legible. Mysterious, quiet dread, melancholy and very still. No blurring, no silhouettes lost in shadows, no 3D digital or painterly art. No writing, numerals, signs, captions, UI, or text. No painted falling snow.

### 开场倒影

[post-cover.png](../resources/art/post-cover.png)

> 〔原画共同前缀〕
>
> A beautiful, haunting, instantly iconic interactive title illustration. A dark wooden dock covered with a little snow protrudes quietly from the right edge into a broad wintry mirror-still green lake. At its tip, at 69% across the picture, a single slender young ADULT East Asian woman with a short jet black pageboy bob and blunt fringe in a distinctive long VERMILION RED 1970s peacoat with black boots stands motionless in profile facing LEFT, hands in pockets. She is seen full-length from head to toe and is about 32% of picture height. Her visible reflection directly BELOW the dock in the water, upside down, is impossibly the figure of a broad-shouldered MIDDLE AGED MAN wearing a dark teal lighthouse keeper's cap and black coat, rather than the woman. The reflection is neat but interrupted with thin engraved horizontal ripples. Her boots and the horizon sit slightly below middle of frame, allow room for reflection. A single very large desaturated ivory early moon low on the horizon behind her head. Toward the very far RIGHT across the water a narrow ivory lighthouse with a dark red cap and a few small dark clapboard houses on the end of a ridge of black fir trees with white snow on the ground. Long thin bare birch branches reach in from the upper right ONLY. Distant barren mountain silhouettes are atmospheric billows of fog in three quiet colored layers, horizon about 53% frame height. THE ENTIRE LEFT 40 PERCENT must remain still, quiet, very LIGHT warm IVORY-GREEN paper sky and PALE lake, near-empty, very low contrast, for dark typesetting later. No foreground on the left. Poetic, strange, sculptural timeless composition with lots of deliberate silence. Bold negative space, understated, uncanny; not a generic postcard or landscape wallpaper. No writing of any kind, no labels.

### 退信所

[post-office.png](../resources/art/post-office.png)

> 〔原画共同前缀〕
>
> The very first playable wide tableau, inside the shuttered vintage 1960s post office. Show a FULL room dead straight on in symmetric theatre-like one-point perspective. Camera at human eye level. Center the frame carefully, horizontal and vertical lines must be drawn straight, no fish eye. A little of both return side walls (8% each), full back wall, a narrow strip of ceiling, and old worn oak floorboards converging to the center. The back wall is faded light sage green floral wallpaper with a very small delicate dark repeated pattern, dark teal wooden wainscoting below. Simple hand-inked outlines, visible paper tooth, stately clarity, objects important and readable, sparse and deliberately odd like a stage.
> DESIGN THE SPACE FOR A MYSTERY: Left quarter holds an ornate tall walnut pigeonhole postal sorting cabinet full of small cubbies with only a handful of mail envelopes and two brass drawer pulls at its base. One RED ENVELOPE prominent in one cubby. At the CENTER of the back wall is a large nearly square cream-painted divided sash window looking across an eerily quiet pale green LAKE to a distant dark line of snow and trees and a tiny lighthouse. Burgundy faded short tied-back curtains. Under it a very substantial antique POSTMASTER'S DESK facing us, ink blue-green inlay writing surface, warm tobacco wood front, brass pulls, extends across the central third of the image. Its front panel is visible and intact. On the left side of the desktop there is a highly legible old VERMILION RED rotary desk telephone with two bells and a black coiled cord; at center a prominent large single sealed ivory mail envelope with a red wax seal lies on the blotter at an angle. On the right of the desk there is one small unlit green-shaded banker's lamp. RIGHT quarter holds an imposing single solid dark petrol-blue wooden panel EXIT DOOR with a curved brass handle and a milky frosted upper glass. Above the door one small round schoolroom wall clock. Top center is a brass pendant lamp with an opaque ivory enamel shade hanging from the ceiling. Upon the floor, one faded red geometrical oriental rug in front of the desk. Some long straight stretches of pale window light on the floor. All room corners crisp, well lit, no dark vignetting. An everyday place, yet terribly still. No humans or creatures, no faces, no fantasy, NO extra props, avoid clutter and wall labels. Do NOT create an interface, arrows, any text or letters.

### 旧渡口

[post-pier.png](../resources/art/post-pier.png)

> 〔原画共同前缀〕
>
> Same game as the two references, exactly match their artistic voice. A NEW empty exterior view of the old winter ferry pier. The camera is on shore at eye level and looks straight down a broad, slightly snowy, worn wood-plank jetty tapering from BOTTOM EDGE to a destination in the CENTER of the lake. Symmetric one-point perspective. Horizon 38 percent of height, pale winter fog, a few horizontal ripples on a mirror-flat teal lake. Snowy fir covered hills on the far shore and a huge very pale ivory moon. On a peninsula at upper RIGHT x=82% the SAME slim white lighthouse with vermilion cap as the reference, dark lantern room, reachable by a low curving stone causeway leading from right edge. This tower must be clear and LARGE ENOUGH to click. On the LEFT side of the pier in the foreground a prominent weathered dark timber gallows-shaped frame with a large antique bronze FOG BELL hanging under a small protective pitched snow-covered cap, crisp black outlines, at roughly x=23 percent, y=36 percent. A tiny empty eyelet under the bell. NO rope on this bell yet. A bit of snow on the posts. Evenly spaced low wooden mooring posts along both sides of jetty. Empty teal open water in the center RIGHT (x=69%, y=55%) next to jetty for an object that will appear later. A single black iron mooring cleat on the boards near the right. On the far LEFT edge of frame, steep dark snow laden fir trees, some reeds and an exquisite cream birch with black ink contours framing just the corner at the top. Beautiful, spare, melancholy, slightly uncanny. Clear silhouettes and textured screenprint hatching. Lake is empty, NO boats, absolutely NO characters, NO birds, NO text, NO glowing lights or beam or lettering or signs of any kind. No phones, no indoor furniture.

### 白桦林

[post-forest.png](../resources/art/post-forest.png)

> 〔原画共同前缀〕
>
> Closely follow the PRINTED DRAWING STYLE of these two reference images, same fictional world. This is a completely new 16:9 game view outdoors in THE SILENT WINTER BIRCH WOODS. First person at eye level. A shroud of mist and a maze of slim pale birch trunks, elegant black scratches in their almond bark, dark blue spruce silhouettes and many layers of birches receding into a pale green fog. There is an unsettling, SPARE, very graphic composition with dark verticals contrasted against pale snowy open ground and long blue shadows. Tall shapes go off the top of the picture. A winding track in the snow begins at bottom center and goes to the OPENLY VISIBLE FRONT DOOR of a single beautifully delineated low wooden clapboard cottage in upper right quadrant, with a brick chimney, steep snow-covered roof and teal-green door and two icy silent windows on either side. Cottage large enough to click, x=72%, y=42%, total width about 37% of screen. A broken picket fence on the right. Midway on the LEFT side of the path, x=26%, y=57%, stands a large aged dark VERMILION RED free-standing vintage letterbox with a flip lid, brass horizontal letter slot, worn paint and a mound of fresh snow. Behind it a white birch has a BARREN, low BROKEN BRANCH sticking out towards the center ending at x=42%, y=36%, like a hook. Bare empty branch against a patch of light fog. No scarf, nothing tied on the tree; we will hang something on this branch later. A few misshapen silver fish hanging tail-up like natural pinecones high among the branches give a quiet surreal detail, small and subtle. Some withered tobacco ochre bracken. No other buildings, NO human or animal characters, no lighthouse, no letters, NO symbols, NO lettering or interface. No falling snow.

### 老宅

[post-cottage.png](../resources/art/post-cottage.png)

> 〔原画共同前缀〕
>
> New playable room in the EXACT game style of the first reference, same era, ink drawing and perspective. Here we see the postwoman's childhood home, a lake ferryman's cottage abandoned for TWENTY YEARS. Eye level straight on one-point perspective like a cutaway stage set. Narrow strips of the return walls, back wall and wooden floor visible. A slightly faded, moody winter blue interior, faded greyish cornflower-blue wallpaper with a tiny repeated delicate lozenge motif, wood skirting, a few streaks of damp, a narrow irregular crack here and there and a small patch of torn wallpaper. Clear silhouettes. From LEFT TO RIGHT:
> Left third, an imposing antique WALNUT GRANDFATHER CLOCK with an ivory circular face with black hands and simple tick marks only, large brass pendulum visible through its glazed body, large enough to click. Whole clock in frame. At the CENTER a square and cold window with lace curtains half drawn framing a misty snow-covered birch forest and a few distant mountains. Surreal visual detail: there is one large lifelike charcoal herring suspended motionless in the air outside this window as if it were swimming, seen in clear profile. A small plain kitchen table under the window in the middle of room, a faded patterned red and cream check tablecloth, TWO mismatched empty wooden chairs, a chipped china teacup and a saucer, abandoned. At the RIGHT a heavy dark carved FIREPLACE surround with an empty cold soot-black firebox, and a conspicuous old-fashioned kerosene railroad signal lantern with a CLEAR GLASS drum, unlit on the broad mantel. On the wall directly over the hearth one single framed 1970s sepia family portrait of a stocky man in a ferryman's hat with a little girl in a coat with black bobbed hair. A pair of small vermilion rubber rain boots set side by side on the floor. A long narrow threadbare Persian rug crosses the lower floorboards. No fisheye. A few isolated treasures, an eerie chill, restrained composition. Do NOT copy the big post office furniture. No humans or animals in the room apart from the fish in the window and faces in the photograph. Everything is cold and still, no fire. No UI, no text or alphabets anywhere.

### 炉火

[post-memory.png](../resources/art/post-memory.png)

> Precisely edit this supplied wide 16:9 illustrated room to depict THE EXACT SAME HOUSE TWENTY YEARS EARLIER at Christmas dusk, in perfect alignment as a second game-state plate for a vertical reveal. Keep absolutely the same viewpoint, framing, scale, locations, painted outlines, floor, clock, family portrait, table, window and hearth. No geometric redesign, camera shift or zoom. Retain the same vintage print ink style and grain, hand drawn line art, very restrained spot color, quiet unsettling surrealism. The following changes are essential:
> 1. Shift from forgotten blue daylight to the beautifully lit amber WARMTH of 1979. The wallpaper is now muted ochre or olive-gold with the same small motifs, no cracks, clean room. The window looks onto twilight blue snowy birches and an enormous cream moon. The floating fish is gone. No human character outside.
> 2. The FIREPLACE burns with rich ochre orange flames and a little firewood, hand-drawn hard edged graphic flames. The iron lamp on the mantel in exactly the same location has a RICH TRANSLUCENT VERMILION RED GLASS body with golden core. This red glass should be obvious. Keep the father and daughter portrait there, exactly as in the original. Two steaming cups with saucers on the table on the checked red cloth. Two small red boots by the hearth. Clean floor. In the exact same clock the pendulum is still there and the hands have moved to 7 o'clock.
> 3. Snowy twilight outside. No extra furniture, decorations, fantasy light rays, lens FX, no text or interface, no people in the room. Keep all the objects in exactly the same positions. A slightly magical graceful warmth from red hearths in winter, like an old-fashioned lithograph.

### 灯塔

[post-tower.png](../resources/art/post-tower.png)

> 〔原画共同前缀〕
>
> Match the game references very closely in draughtsmanship and print texture, but compose a NEW playable location at the VERY TOP OF A LIGHTHOUSE. A wide, perfectly straight-on symmetric view of a circular 1930s iron lighthouse lantern room. The camera stands inside the light room. In the CENTER a beautiful towering intact FRESNEL LENS like a huge ribbed glass beehive made of thick concentric rings of pale aquamarine glass, many brass fixtures and slender brass supports, on a sturdy dark oxidized green and brass pedestal with mechanical gears. The glass lens should be centered exactly at x=50%, y=36% and span about one quarter of the image width. Inside it the light source is TURNED OFF. On the lower right of the pedestal is one prominent, accessible RED hand crank on the side of a brass gearbox. The lantern is surrounded by large tall WINDOWS all along the curved back wall, divided by slender dark iron ribs with bolts. Through the windows: misty day over a quiet green LAKE, the thin black silhouettes of a snowy pine forest, snowy hills and distant tiny snow-covered timber cabins on the shore. A strip of outer balcony railing visible. On the left of the room near a wall stands a small freestanding brass nautical telescope aimed over the lake on a varnished walnut tripod. To the right on a small shelf sits an old rectangular tabletop weather radio with wooden case, black dials and grille and an electrical wire. A dark iron spiral stair railing delineates an open trapdoor with stairs descending, entering from the very bottom right foreground. Curving floor of worn oak planks. A rim of aged brass around the floor. A cinematic ink print, quiet deeply atmospheric, spare, carefully composed, graphics clear to click. NO clutter, no digits, no letters, no human figures or animals, no interface or border. The lamp is completely unlit, no sunbeams.

### 水下候船厅

[post-sunken.png](../resources/art/post-sunken.png)

> 〔原画共同前缀〕
>
> An unforgettable NEW location for this story. A dreamlike UNDERWATER railway-style waiting room which has sunk to the very bottom of the lake, still in service in the year 1979. Use the reference images as VISUAL STYLE ONLY, the same vintage engraved linework and colour density. Compose as a wide theatre set, straight-on eye-level one point perspective. Dark and eerie but with beautifully legible objects. Colors: muted deep GREEN TURQUOISE, pale yellowed bone, deep petrol, touches of brass and sealing wax red. The top of the image dissolves into the ripple surface of the lake overhead. Hand-inked light ribbons filtered through the water, one or two tiny silvery herring in the shadows, waterweed twined around cast iron pillars that disappear into the water's surface instead of a ceiling. Across the back wall, 3 magnificent arched windows look out into deeper murky water at an eerie and enormous OUTSIDE silhouette of a sunken passenger ferry, masts and portholes. A row of empty antique timber waiting benches on the left under the arched windows. One surreal birch tree growing through the floor at the left edge. An elegant round railway clock suspended on chains near the upper left.
> A little LEFT of center, in mid-ground in front of the benches, one single tall antique vermilion standing mail pillar box, brass mail slot. To the RIGHT the main subject is a clearly visible and approachable broad dark-wood ticket clerk's counter with a small brass desk bell, a large open pale record book on top, a green shaded desk lamp softly lit in pale yellow, and on the far right a low stack of tied paper letters. Behind the counter is the single seated figure of a broad-shouldered MIDDLE-AGED EAST ASIAN FERRYMAN IN A DARK PEACOAT AND SAILOR CAP, hands resting folded on the desk, facing towards the viewer (use father from the small portrait in second reference). Where his face should be there is only an absolutely BLACK featureless, deep ink silhouette under his hat. Gentle and very strange, not violent. The figure's chest and head clearly silhouetted against luminous green water. The foreground old encaustic checkerboard tiles with shells and seaweed growing between cracks. A few scattered undelivered envelopes on the floor. Leave clear space in water in the upper half for animated floating letters that will be added later by the engine. NO words or signs or writing or alphabet or numbers. No other people.

### 来不及

[post-past.png](../resources/art/post-past.png)

> 〔原画共同前缀〕
>
> Narrative ending A for a surreal adult game. An intimate CLOSER cinematic 3/4 view of the interior in the first image, using the father in the photo on the wall as a character reference. Do not use the same wide angle. An intimate, terribly quiet evening by a lit fireplace in 1979. The right half of the frame is occupied by the grizzled FATHER, a broad-shouldered East Asian ferryman in his fifties, short thinning black hair under his charcoal seaman's cap, two-day stubble, plain dark navy peacoat, both hands wrapped around a tiny red child's knitted mitten. He sits alone on a wooden chair with his back slightly rounded at a kitchen table with the very same red gingham cloth, his head in profile looking at an empty small wooden chair opposite. His expression is stunned, tired and grieving, eyes down, subtly acted, no exaggerated tears. On the table set for two are two bowls of soup, one completely untouched, and there is a little empty child's chair. A red scarf folded neatly on the empty chair. Long case clock and window with a dark forest and snowfall in the background. The fireplace at far right is lit orange, but the room is very dark, mostly in petrol green shadows. One dramatic area of warm light carved by high contrast ink, precise faces, hand-drawn hatching. His face, the mitten and the two bowls are the absolute focus of the image. No child or other person visible. Keep entire lower left third from x=0% to x=42% in calm, dark, almost BLACK areas of shadow with minimal detail for production to overlay a letter. No text, no graphic interface.

### 等到回信

[post-today.png](../resources/art/post-today.png)

> 〔原画共同前缀〕
>
> Narrative ending B of a surreal handwritten puzzle adventure. The same woman from reference 1 at exactly the same lakeshore, but now at the first pale light of a winter dawn with turquoise sky, pale apricot sun, white birch trees, milky water like paper. New cinematic composition much closer to water level. The young adult Asian woman in her late 20s with the exact same blunt black bob and bangs and long scarlet coat as the reference sits on the very end of the snowy wooden pier, in the RIGHT third, turned in profile towards the left, black shoes dangling just above the water. Leaning forward gently, her hand extended after releasing a little folded ivory PAPER BOAT with a tiny vermilion postmark on it. Her almost smiling expression is subtle and beautiful. View from the side. A light wind tugs at her coat hem, no hat, no scarf, no other props or people. The tiny boat drifts on the still lake towards the CENTER of the picture, leaving ripples of pale gold and turquoise. In the reflection below her, for the first time there is HER OWN red coat and bob haircut, not the man. An ivory lighthouse with red cap and the suggestion of houses and snowy pine forest on the far right. NO man anywhere. Iconic silhouette, delicate woodcut hatching, negative space. The entire LEFT third of the picture is empty, very quiet, light, muted and pale, high contrast against the red coat. The calm feeling of having finally said goodbye. NO flying birds, no lettering, no text, no interface.

### 桌面

[post-desk.png](../resources/art/post-desk.png)

> 〔原画共同前缀〕
>
> Hand-drawn CLOSE-UP background for interacting with letters at the postal counter of the first reference. View EXACTLY DIRECTLY FROM ABOVE, no perspective. A richly patinated DARK TEAL leather WRITING MAT with a thin double-lined antique ochre border and small geometrical brass fittings on its corners covers almost the ENTIRE image, extending from x=9% to 91% and y=6% to y=94%. The frame edges only are the fine engraved brown grain of an old oak desk, plus a tiny fragment of a stained ivory envelope and three brass paperclips protruding from the left edge, a single dark inkwell and steel nib dip pen at far right, one piece of a red sealing wax stick and stubby used black pencil at the bottom-right extreme corner. The CENTRAL 76 PERCENT of the canvas needs to be COMPLETELY EMPTY DARK TEAL LEATHER with very fine natural scratches, subtle worn mottling and a few faded ink spots only, we are going to add in-game objects there. Inked, printed on old paper, quiet, tactile, NOT photorealistic. No page or writing on top of the mat. No telephone, no lamp. No letters, no text, no UI elements.

### 物件图集

[post-props.png](../resources/art/post-props.png)

> Make a flat PNG inventory sprite sheet for a surreal hand-inked 2D mystery game. Same EXACT vintage engraved ink outlines, restrained flat tints and worn screen print hatched style on old paper as references. TRUE fully TRANSPARENT BACKGROUND all around each item, NO horizon, NO desk or background, NO cast shadows, NO scenery. WIDE landscape 3:2, very precise THREE COLUMNS TWO ROWS of SIX entirely separate objects, each inside its own equal square about 75% filled, at least 12% truly empty space on every side. Strong antique charcoal contours at every edge, stipple and hatching. Isolated in space, not a design for a web UI.
> TOP LEFT: One ornate, beautiful big antique brass CLOCK WINDING KEY, with a handle like two round symmetrical hollow wings, a small hole in center and straight simple square hollow barrel shaft. Upright, no teeth.
> TOP CENTER: A round small disc of VERMILION ruby RED signal glass in narrow brass edging. An antique magic lantern filter, three diagonal white etched reflections on the red glass. Perfect circular form front on, not angled, no handle. No markings.
> TOP RIGHT: A single long vermilion wool scarf with two slender ochre stripes at each tasseled end, loosely folded into an elongated S-curve. White stitched details but clear readable.
> BOTTOM LEFT: Old wooden postal cancellation HAND STAMP, round turned wooden handle in dark polished cherry red, mechanically detailed thin brass ferrule, heavy wide round brass base, a little dark red ink stain. Entire stamp seen from slight angle above, handle points upward.
> BOTTOM CENTER: A worn honey tan BROWN kraft paper envelope with a tiny vermilion wax seal and two old ivory paper edges peeking out of a slit, no text, front facing.
> BOTTOM RIGHT: A pair of folded round tortoiseshell spectacles with fine brass rims, round transparent lenses and a bit of white glint.
> NO letters, no alphabets, no writing of any kind, no extraneous shapes. 6 independent isolated illustrations, large transparent margins.

### 湖岸图

[post-chart.png](../resources/art/post-chart.png)

> 〔原画共同前缀〕
>
> A beautiful FULL FRAME ancient paper itinerary, evocative old illustrated nautical chart of the lake in the attached illustrations for the SAME game. Looking exactly straight down at the entire flat UNLABELED PAPER MAP that occupies the WHOLE frame, framed with a narrow irregular elaborate double rectangular rule and tiny hatchmark scale detailing at 3% inset on all sides. No table, no deep creases, no leather or fingers or stamps. Parchment warm ochre ivory. In its middle one large circular irregular green blue lake surrounded by ink hatched hills and occasional small clusters of dark pointed firs and low stylized ridges around the periphery only. Distant mountains on the top rim, lovely tiny compass rose in top left corner. Leaving room below icons for labeling, show exactly FIVE medium-sized distinct miniature architectural landmark illustrations, arranged around the lake, each about 11% of image width. IT IS ESSENTIAL TO FOLLOW THE GEOGRAPHY:
> AT BOTTOM MIDDLE, x50% y78%: antique post office with peaked roof, faintly red, red postal box in front.
> BOTTOM LEFT, x20% y64%: Three birches with white striped trunks, bright red pillar mailbox among them.
> TOP LEFT, x24% y26%: gabled wood FISHERMAN'S cottage with chimney.
> TOP RIGHT, x76% y23%: tall white LIGHTHOUSE with dark red cap, low rocks.
> BOTTOM RIGHT, x80% y64%: a timber PIER with the rustic hanging bronze bell from the references.
> Draw a tiny weathered almost-black dotted footpath running BETWEEN these 5 places around the edge of the lake. Center of the lake at x50% y48% is quite empty except a very small mysterious outline of a sunken old train station in the tint of the blue-green water engraved at the bottom of the lake in faint charcoal contours and hatching. Simple graphic composition, lovely confident strokes. Faint hand engraved lines in the water parallel to the curvy shore. NO text or accidental marks, no writing, no names, NO banners, NO borders except double line. Absolutely no circles for positions, no pins or arrows. No boats. No other landmarks. Less is more.

### 木船

[post-skiff.png](../resources/art/post-skiff.png)

> The old ferryman's mysterious wooden rowboat, a single separate inventory image for the surreal vintage hand drawn narrative game in the two reference images. WIDE landscape 3:2 canvas with totally TRANSPARENT background, no scenery, no shadow, no water, no ripples or wake. Only one iconic empty wooden rowing boat isolated, shown perfectly SIDE ON like a small crescent, the bow on the left, gentle curve up to the pointed prow. Flat bottom. We see into it slightly from above just enough to see one oar and the seats. The boat is about 4 times as wide as its height. Weathered flaking green-black wooden planks, brass studs, a tiny dark VERMILION gunwale stripe, warm dark ocher wood interior, one natural wooden oar resting in the boat. One tied loop of ocher rope trailing over its rim. Empty no people or luggage. Strong black-brown nib outlines and delicate meticulous black woodgrain, light stipple, very economical limited flat screen printed colors with subtle paper texture inside the silhouette ONLY. Precise early 20th century engraving. Simple readable crisp silhouette but exquisite period detailing of the wood. No dark gradient, no vector, no digital aesthetic. Front and back tips of skiff both in frame, just 6% transparent empty margin either side. No text, no writing, no numbers.

### 玻璃后的女孩

[post-call.png](../resources/art/post-call.png)

> 〔原画共同前缀〕
>
> One striking intimate closeup from this same work. In the office (the first reference interior), a young East Asian POSTMISTRESS IN HER LATE TWENTIES, in the unmistakable long vermilion winter peacoat and blunt perfectly black bob haircut of the cover, pale face in a worried, contemplative three-quarter profile facing left, holding an old red bakelite TELEPHONE HANDSET to her right ear, cord spiralling down, view from chest up in front of a frosted winter casement window. Detailed fine ink drawings of eyes, skin, hand, wool and hair. Engaging very serious mature adult face, slim weary eyes, strong nose and little lips, realistic proportions in stylized printed ink. The woman's face at x72% y38% is primary, huge, occupying the right third of the frame. Her reflection in the dark cold WINDOW GLASS just left of her (x45% y41%) is IMPOSSIBLY HER OWN 8 YEAR OLD SELF with black bob and a red scarf in soft teal tones, otherworldly pale unsmiling with one hand pressed against the other side of the glass, very clearly smaller and eerily looking out at viewer, in front of snow and winter silhouettes at the far edge of the lake. Natural hand anatomy, no extra copies of the phone or woman. A portrait about loneliness and a wrong number from the past. A single worn wooden vertical mullion and tiny ice crystals underline the reflection. ENTIRE FAR LEFT THIRD intentionally very plain, a deep dark inky green almost black unlit wall and plain curtain in shadow, reserve for light text to be added later. Subdued reflected light, dramatic close crop, a scene in a subtle suspense thriller, European graphic novel like an old naturalist tinted wood engraving. No speech bubbles, no frames.

### 值班簿

[post-book.png](../resources/art/post-book.png)

> 〔原画共同前缀〕
>
> A flat top-down closeup of the old open blank ledger lying on the ferryman's desk at the mysterious underwater station in the reference, from directly overhead. WIDE 16:9 composition as a playable hand-drawn game background plate. Show ONE HUGE OPEN, very old thick 1950s maritime registry BOOK. Its square cream yellow papers a little mottled, very worn and slightly damp but LEGIBLE, empty cream flat color surfaces with thin dark ink outlines around edges and shadow hatching along gutter. Frayed red stitched bookmark string. Wavy edges. Dark oxblood worn spine and cover just visible. The book is perfectly STRAIGHT with spine down middle, framed symmetrically from x12% to 88% and y9% to 90%, centered gutter at x50%. Gently weathered, subtle splashes and a few old faded watery ring marks. LEFT AND RIGHT PAGE BOTH ENTIRELY BLANK warm antique paper, where writing will be added later. NO lines, no rules, no ticks, absolutely NO writing or illustrations on the pages. No pen or item over the page. In the margins around the book deep dark brown ink woodcut engraved tabletop with a small bronze reception bell in upper right at the very edge of the frame, seaweed and a few very tiny underwater air bubbles along the bottom margin, ornate empty clam shell on the far left. The outside edges in shadow tinted ink-green as if submerged. Simple quiet eerie vibrant woodcut. Do not paint any letters, splashes of red, writing, text of any kind on the book.

### 落地钟

[post-dial.png](../resources/art/post-dial.png)

> 〔原画共同前缀〕
>
> A gorgeous tactile interactive game plate for the CLOCK in the attached room. Full cropped very very close-up of the center of the antique grandfather clock face completely surrounded by its highly ornamental carved mahogany wooden case and etched brass florals. Perfect straight-on symmetric perspective with fairly sharp architectural details, old faded walnut woodcut texture carved slender lotus relief at left and right. Exactly in CENTER of frame at x50% y50%, ONE big perfect circular antique ivory clock dial, surrounded by a thick turned golden brass ring, the ivory circle diameter approximately 72% of the IMAGE HEIGHT. A few subtle age stains and patina and printed hairline concentric circles at its edges. The face is EMPTY: NO roman numerals, NO minute divisions, NO markings, NO clock hands, NO numbers AT ALL. Pure warm creamy blank paper face. Blank dial. Beautiful engraved patina around the face. The game engine will add numbers, hands and a winding hole later. No other objects, no pendulum, no glass glare or reflection over the dial. The frame tightly cropped to the clock case left and right filling the full WIDE 16:9 frame. Emphasize worn walnut natural grain amber and dark tobacco, enormous plain ivory dial inside it. No decorative drawings on the dial itself.

### 找回的脸

[post-father.png](../resources/art/post-father.png)

> 〔原画共同前缀〕
>
> A very intimate dramatic closeup of the same MIDDLE AGED 38 year old East Asian ferryman father as from the ending image, in his black-blue wool double breasted peacoat and old dark brimmed fisherman's captain cap. At the bottom of the lake, in the underwater post office from the second reference, he sits behind the same wooden desk, upright before us, looking at his daughter, his adult daughter is the viewer. His face is FULLY VISIBLE. Black short neatly trimmed beard and moustache, fine crosshatching under his cheekbones, short black hair, his thin brass ROUND READING SPECTACLES (like third reference) reflecting a tiny red coat, his tired, tender and subtly sad smile, prominent nose, dark pupils. His left hand is stretched a bit toward the viewer, holding out a small red wool mitten for a child embroidered with a pale snowflake. He is very much alive. A single air bubble escaping from his lips. Shimmer of soft light from water above, a tiny swimming rudd fish crosses on the far right. Arched station windows and murky green ship in background, crop to chest, shoulders, head. Frame his face at x68% y39%. Bold substantial shapes, strict ink outlines. Leave the left 34 percent of the frame calm, VERY dark shadowy deep teal green with subtle textures and a few delicate near invisible vertical architectural lines submerged in darkness; text will go there in engine. No other people, no words, no text.

### 投信口

[post-box.png](../resources/art/post-box.png)

> 〔原画共同前缀〕
>
> Tactile full screen first-person extreme close up on the letter slot in the front of the very old cast iron vermilion POSTBOX in the reference, standing on a snowy lane. It is waiting to receive a letter. A glimpse of quiet winter snow and winter birches hand inked on far left and right edges only, red pillar fills central 60% of frame from top to bottom. Perfect front view, straight monumental elevation as an antique arcade cabinet, inky dark horizontal double groove bands, chipped vermilion red enamelled paint mottled patina, ornate bronze metalwork trim, old brass rivets. A prominent large simple horizontal dark black open SLOT for depositing mail with raised antique brass frame approximately HALF of the total WIDTH of screen (x 27% to 73% of frame), located 35% from top of frame. Overhanging red cast iron rain visor on its top with a thin layer of snow. The flat broad panel of the post box below the slot is simply blank weather-beaten vermilion iron in dark engraved double rule frame. Exact symmetry, dynamic dark and red. NO envelope, NO hands, NO objects in front, NO writing or numbers.

### 合影

[post-family.png](../resources/art/post-family.png)

> A single antique SEPIA photograph, FULL BLEED 4:3 horizontal landscape illustration, filling the whole frame, no border or decoration. An intimate half-length portrait posed together for a camera in front of a snow covered old wooden cottage among birches. Drawn in an EXACTLY matching hand-inked woodcut style and faces AS in the reference images, realistic midcentury European graphic novel drawn with a fine ink nib, utterly restrained, faded deeply hatched with pen and paper, very subtle foxing and tiny creases due to time, sepia warm brown and black ink ONLY (except scarf). Like the frame above the fireplace in the first reference. On the right an East Asian mature 38 year-old FATHER who works as a ferryman, short beard and moustache, weary but kind, a dark nautical cap, 1960s black wool peacoat, wearing thin round wire rimmed GLASSES. To the left, at his side is his only child a quiet sweet but very unsmiling 8 year old East Asian girl with black pageboy bob and blunt fringe as seen in the second reference, wearing a 1970s wool coat with double breasted brass buttons and thick knitted VERMILION scarf (the only bit of color) with two ochre stripes. Father rests one protective hand on his daughter's shoulder, both looking directly at the camera. They are very close together in the center. No smiles. Period precise. Snowy outdoor light. Soft aged paper, intricate engravings. Editorial natural composition. NOT photorealistic, NOT modern digital cartoon rendering, NOT anime. No words, no typography, no signature, no frame.

### 灯下的来客

[post-office79.png](../resources/art/post-office79.png)

> This is the second animation cel for the very same scene in a two-time-period hand-drawn game. EDIT THE FIRST ATTACHED SCENE IN PLACE. First image is a locked layout. EXACT same aspect ratio, camera, perspective, silhouettes and cropping, like an animator on a light table tracing the first frame absolutely precisely. EVERY OBJECT, every seam and every line at the same size and position. No new camera, do not zoom or recompose. It needs to exactly register. The OTHER references if any are for style or characters only. Mid-century European graphic novel, northern Japanese atmospheric woodcut, flat ink wash colors with worn speckled paper, hand-drawn delicate black ink etched outlines EXACTLY as references. It is now an earlier year, at WINTER BLUE HOUR, 7 pm, 20 years before the events of the first image. Deep wintry muted prussian/navy blue, eerie turquoise, creamy moon and ochre lights, very controlled subtle vermilion for small things. Still quite legible. Haunting stillness and personality, melancholy and strange, tasteful mature illustration. NO gradients, glow effects, photorealism, painterly look, digital 3D effects, UI, letters or typography. WIDE 16:9. No added falling snow. CHANGE ONLY LIGHT, TIME AND FOLLOWING STORY DETAILS. Same post office, now in the early evening. The warm honey light from the ivory ceiling pendant lamp pools down onto the wood desk, inky forest green walls richer in warm light, brighter yellow-ocher wallpaper. Brass reflections on the very same walnut desk, cabinets. In the once empty pigeonholes of the sorting cabinet on the left there are now a few more letters in their cubbies, including the original bright vermilion envelope. The EXACT same central unopened sealed ivory letter in the SAME spot, red phone, and green banker's lamp just as in the first image. Do NOT move them. A dark blue night lake outside the window with a tiny white moon on the left and the little lighthouse on the right, still visible. Important: through FROSTED glass pane of the same teal door at right one can just discern a misty dark silhouette of the FERRYMAN FATHER, a mature broad-shouldered adult man in a traditional sailor cap with short beard and black overcoat seen in PROFILE facing left through that frosted glass, like a smudged charcoal shadow. The man is OUTSIDE behind frosted glass of the door, not in the room. Very subtle, deliberately ambiguous. Clear silhouette of hat, nose, moustache and gentle beard. The clock above door pointing 7 o'clock. Room otherwise empty, no person anywhere else. Absolutely preserve composition.

### 树下的小禾

[post-forest79.png](../resources/art/post-forest79.png)

> 〔回忆共同前缀〕
>
> Specific changes in THE FIRST image: the same snowy cottage seen from outside, with both windows glowing a beautiful soft amber and a thin wisp of woodsmoke above the chimney. Snow and trees turned moonlit silvery blue. The same red postbox and the same tree directly behind it with central BARE empty overhanging branch, nothing on that branch. IMPORTANT new story detail: a single small 8-year-old girl with black bob hair and a warm charcoal duffel coat, red knitted mittens, red wellington boots and black leggings seen FROM BEHIND facing away from us, standing very still on the snowy trail leading towards the cottage. She holds her mittened hands behind her back, NOT wearing any scarf. She is isolated around x=56%, her feet at y=71% of frame. About one-fifth the height of the screen. Her footprints in the snow lead toward her. Far in the upper left canopy, two or three small silver herring hang from the topmost branches like fruit, the rest unchanged and very still. No other figures, do not move any objects or trees.

### 提灯和小靴子

[post-pier79.png](../resources/art/post-pier79.png)

> 〔回忆共同前缀〕
>
> Specific changes in the FIRST image ONLY: The SAME EXACT full moon now clearly defined as very luminous flat ivory against a Prussian night blue ink sky with a few tiny cream stars. A narrow ripple path of ivory reflection on water below the moon. Distant house windows light up amber and are reflected in long slender engraved strokes on the deep blue lake, the same lighthouse up at right still unlit, dark red cap. The wooden jetty is dusted with blue-white snow, sharp black hatching and a few creamy highlights on the SAME bronze fog bell. The eyelet at the bottom of the bell remains exactly centered at x=27.8% y=50% height, NO ropes. A small brass oil lantern with ochre glass lit by a golden flame on the LEFT edge of the jetty at x=41%, feet y=67%. The little lantern casts a few angular glints on the wood. A pair of very small, red rubber boots belonging to a child stands empty next to the lantern. They stand neatly paired together. NO people, NO boats or objects in water, no extra structures or decor, make certain all the positions of original match. Stark, haunting and beautiful.

### 空中的鱼

[post-tower79.png](../resources/art/post-tower79.png)

> 〔回忆共同前缀〕
>
> Specific changes: exact same old Fresnel lens lamp at the center of the observation deck of the same lighthouse. Deep rich transparent verdigris-blue of the glass in the darkness. Engraved amber/brass trim and old warm wood. Center of the lens still at x=50% and y=35%, unlit. Same exact red crank handle just as in the first picture, same radio and telescope and spiral stairs. Radio dials glowing warm. Outside these huge dark windows the same winter sky as in the second reference, a flat small full moon in the far left window with stars in the navy sky and a golden moonpath in the ink-blue lake with distant golden windows. A small flock of SILVERY HERRING FISH against the stars in the sky, swimming as if birds in the sky, directly in front of the bright moon on the left behind the telescope, a quiet uncanny detail, not large, a ghostly, elegant image. Keep all the rest the same. NO characters, no red light in the lens (added by game). Please precisely match FIRST image.

### 候船厅

[post-dry.png](../resources/art/post-dry.png)

> 〔回忆共同前缀〕
>
> This is the ORIGINAL LAND-BASED ferry ticket office WAITING ROOM, twenty years earlier, before the flood, at winter dusk. Restore the submerged station of first reference in its EXACT original position, ONLY REMOVE WATER and underwater things. The intact arched windows show a still indigo lake and a vintage white steamship afloat at the waterline, golden cabin lights and moonrise, navy night sky. The station interior in warm old ochre-brown woodcut colors and bottle green glass, light ivory stone and checkered black floor tiles, warm lamplight pools from small lit brass lamps overhead. Red pillar mailbox, undamaged bench, round clock, brown front desk, open blank ledger, desk bell, shaded lamp, stack of letters EXACTLY in their places. The man behind the desk has yet to arrive. His dark peaked sailor's cap rests on the chairback. NO character or people. No leaks or damage. No water indoors at all. NO bubbles, no seaweed or shells. NO trees or plants. The left wall is clean. A single red knitted child's MITTEN lies on the long bench, a small beautiful detail. Hauntingly empty. Keep everything in the SAME position and do NOT move the post box, clock or ledger.

### 再添一碗

[post-home.png](../resources/art/post-home.png)

> 〔原画共同前缀〕
>
> In one alternative ending AFTER TWENTY YEARS, an intimate deeply moving quiet winter memory. Same family across twenty years in the SAME cottage residence in first reference, the pageboy bob dark-haired East Asian woman in her late 20s in the same vermilion peacoat seen in 2nd and 3rd reference, in close profile, SITS ON RIGHT WITH HER AGEING FATHER. He has aged 20 years from the first image; he is a gentle solid EAST ASIAN MAN about 60 with short GREY hair, cropped grey beard and moustache, small round brass reading glasses in a knitted fisherman's dark teal sweater (no hat on his head). He sits opposite her, studying her face as he reaches out with a ladle to serve her a second helping of soup from a steaming tureen on their recognizable old gingham table. The father's old black sailor cap rests on a hook. The adult woman has placed a small old child's red knitted mitten with an ivory snowflake on the table, two steaming bowls of soup. They smile very slightly, relieved and not used to being together. Warm and painfully tender, exquisitely inked with decisive silhouettes, no cheesy smiles. Warmth of fire, trees reflected beyond window, pale gold moon outside the window. Set both characters AND table grouped compactly in RIGHT 60% of frame, centered on x70%, intimate medium shot. Only two people: adult daughter and elderly father. The LEFTMOST 36% of picture is EMPTY DARK INKY SHADOW on the edge of the room with delicate almost imperceptible wallpaper texture and a faded demarcation of a doorway, for adding light text in game. No text, no letters on picture.

### 归还

[post-child.png](../resources/art/post-child.png)

> 〔原画共同前缀〕
>
> The critical last scene, just before a hidden ending. A very close face to face meeting on the same path leading to the cottage in the woods. Night, softly lit in glorious deep indigo moonlight, warm gold windows behind. In the snowy birch grove, THE GIRL HAS NOW TURNED AROUND AND IS LOOKING STRAIGHT AT US, she is the same 8 year old child from the first and second picture with blunt black bangs, shiny ink-black bob at cheek length, vintage dark charcoal duffle coat. She HAS NO SCARF. She is holding out one small open, ungloved palm as if she is waiting to get her lost mitten back. Expectant eyes, serious demeanor. She is well-defined, shown from waist up to top of head with natural anatomy. Crisp humanistic drawing in the mode of an adult graphic novel with fine fountain pen hatching. No anime proportions. To the extreme bottom right at close foreground facing her, the edge of an ADULT WOMAN'S sleeved vermilion coat cuff and an adult hand, holding a SINGLE SMALL VERMILION CHILD'S WOOLEN MITTEN with a tiny white snowflake stitched on it (as in the fourth reference) to give to the girl. The rest of adult completely out of frame, camera is from the woman's point of view. Character's FACE should be at 68% of frame width, 37% from top. Enough room for both hands in lower right quadrant. The leftmost third of the frame is intentionally in deepest forest shadow, nearly black midnight blue tree trunks with minimal texture for light text to be added later. No mailboxes, labels, no UI.

### 红手套

[post-mitten.png](../resources/art/post-mitten.png)

> One single isolated little red woolen mitten as a sprite for a vintage narrative game. One mitten, full, straight on, weathered hand-knit vermilion mitten with an ivory embroidered snowflake over center of its back and thumb sticking out right, exactly like in first reference. Hand drawn vintage engraving delicate and confident textured crisp charcoal ink hatching along wool, ribbed cuff. Flat vermilion printed pigment with grain and slightly worn at the edges, iconic simple readable silhouette. Vertical item pointing upward with cuff straight down, fills a square canvas. Isolated on TRUE TRANSPARENT background, no other objects, no hand, no shadow or ground, no other props, no writing. No glossy 3D, no photorealism.

## 声音文件与最终提示词

Sound 的原始输出为 48 kHz 立体声。游戏版调整电平及曲首曲尾，导出为 24 kHz 单声道、16 位 PCM。转动年份时，两段乐曲在支持增益调节的设备上交叠 600 毫秒。人物对话用中文文字呈现，无人声。文件位于 `SnowValley/resources/audio`。

### 一九九九年的室内乐

[post-theme.wav](../resources/audio/post-theme.wav)

> An original seamless instrumental loop for a melancholic surreal point-and-click adventure in a shuttered winter post office. Intimate European chamber music, sparse unhurried 54 bpm, warm slightly detuned felt upright piano in a quiet wooden room, with a distant breathy bass clarinet and the softest bowed cello harmonics. A mysterious, tender, unnerving atmosphere of absence and suspended memory. A tiny questioning piano figure leaves long silences, then opens into a quiet original minor melody with one unexpected bright chord, no big build. Very restrained natural dynamics, intimate 1960s analogue character, no click, no percussion, no voices, no singing, no sound effects, absolutely no quotations of familiar music. Same low musical color at both ends for a smooth looping seam.

### 一九七九年的室内乐

[post-evening.wav](../resources/audio/post-evening.wav)

> Entirely original slow instrumental cue for the 1979 memories in a surreal, quietly haunting illustrated winter mystery game. Gentle unhurried 3/4 at around 58 bpm. An intimate chamber trio: dark wooden upright piano with felt, a soft slow bowed cello in its middle register and a single warm, breathy bass clarinet. Fragile spaces between restrained piano notes, a wistful original lilting phrase of four bars over a hypnotic rocking lower string dyad, one surprising harmonic change like a light on a distant lake, understated, not saccharine, never threatening. Very soft tape dust and small room ambience of a 1970s recording. Subtle continuous texture with small changes, no big build or finale. Let the last chord decay gracefully back into the opening tonality for a loop. Absolutely no quotation of a known tune, no speech, no vocals or choir, no percussion or sound effects.

### 雾钟

[post-bell.wav](../resources/audio/post-bell.wav)

> One deep, weathered bronze harbour fog bell being struck once at the very beginning of the sound, followed by a long shimmering metallic decay across a cold still lake. Beautiful, lonely, realistic field foley. Very distinct rounded resonant attack, not harsh, massive low bell, no other strikes, faint watery air behind it. Four second natural tail to quiet. No music or voices.

### 上弦

[post-windup.wav](../resources/audio/post-windup.wav)

> Dry close-up realistic foley effect for a game. One deliberate winding of the spring of a heavy old mechanical grandfather clock with a brass square key, the distinctive brief run of fine tiny metallic ratchet teeth and a palpable spring tension, followed by a solid, resonant wooden tock at rest. Compact, crisp, immediately audible, recorded at an old wood desk. No ticking bed, no chime, no music, no human voice.

### 盖日戳

[post-punch.wav](../resources/audio/post-punch.wav)

> Isolated sound effect of an antique rubber date stamp pressed firmly down on a wooden desk. One firm deep wooden ka-thunk, followed very closely by a soft spring and paper lift. Immediate dry percussive foley attack and a tiny natural room tail, then quiet. No voice or music.

### 下潜

[post-sink.wav](../resources/audio/post-sink.wav)

> Atmospheric underwater transition sound for an uncanny adventure. It begins with the creak of an old wooden skiff at a lake, then a small swirl of splashing water as the listener slips down below the surface. Muffled low spacious underwater rumble, a few gentle small escaping bubbles close to the ear ascending upward. A natural unhurried slow fade to silence at the end. No voice, no song, no instrumental sound.
