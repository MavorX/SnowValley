# 雪谷寻星 · 美术档案

本版 27 张原创游戏图像由内置图像生成工具 image_gen 制作。文件保存在 [resources/art](../resources/art/)，下文按生成时使用的简称列出参考图和完整提示词。简称 `town` 对应 `aurora-town.png`，其他简称同理。旧版原画可在本项目最初版本 `b739ca7` 的 `resources/art/` 中查阅。保留了原有的 `mailCursors.png` 鼠标指针。游戏不需要连接图像服务。

## 游戏如何使用这些画

- 地图与现场共用 1536 × 1024 的地标坐标。宽屏额外的风景来自三幅扩展画，点击区域仍对准画里的物体。
- 邮筒、钟楼和两座桥按玩家的真实进度单独变化。信上的小照片从当前站点取景。
- 邮差和狐狸各有五个视角，每个视角四帧。对称方向共用帧，实际步态由移动路程推进。
- 题字、角色、图标、前景松枝和引灯均有透明通道。游戏使用矢量线稿绘制菜单符号，灯光和飘雪在运行时绘制。

## 图像与提示词

### 01　[封面](../resources/art/aurora-cover.png)

独立生成。

```text
Use case: stylized-concept. Create a finished full-bleed 16:9 widescreen, 2560x1440 key visual for an original, contemplative Chinese indie adventure game about a rabbit courier and a fox in a winter mountain valley. NO TYPOGRAPHY, NO MARKS, absolutely no UI. This is the actual title-screen background painting.
Art direction: masterful hand-painted cinematic animation background, an arresting, poetic festival-film still. Strong shape design, tangible dry gouache edges, confident broad and tiny angular strokes, exquisite selective detail, subtle pigment grain. Epic sense of distance and melancholy with one beacon of hope. Sophisticated and graphic like a fine-art travel print with atmosphere and depth, not cute, not concept sketches, not airbrushed AI fantasy. A concise palette of black spruce, deep petrol indigo, glacial turquoise and luminous pale apricot, a single accent of vermilion. Dramatic value grouping.
Composition is deliberately asymmetrical: leave the entire left 40% mostly dark, rich inky negative space, layered silhouettes of huge shadowed fir boughs and blue mist against deep night sky. Keep this area quiet for a menu to be added by the game. In the lower RIGHT third, standing close together upon a windcarved snowy overlook, seen from BEHIND, a very distinctive small white hare walking upright in a dark ink-blue wool cape with a brass-buckled leather crossbody mail satchel and long vivid cinnabar-red scarf caught in the wind streaming far to the LEFT, two long expressive ears, and his russet fox companion with a thick brush white-tipped tail curled to the right, fox sits realistically on four paws. The long-eared hare takes up 28% of image height, fox half that height. Clear shapes, rich fur and cloth brushwork, glancing golden rim light from the right. Footprints. They look out over a deep blue alpine valley far below, an S-shaped luminous glacial river, clusters of minute amber village lights, rain-shadow ridges, a picturesque tall old lighthouse with a warm blazing lantern on the far right clifftop, very distant. Sublime luminous aurora in a few huge, elegant, diagonal, translucent sweeping mint-and-ice ribbons across a deep starry Prussian blue sky, a bright solitary four-point north star above lighthouse. Pale golden band on the far horizon, jagged distant snowy summits. Dark snow-laden conifer branches create a natural frame at the outer edges. One single cohesive art piece. No words, no border, no ornate decorations, no humans, no hats on rabbit, no moon, no large snow particles, no 3D.
```

### 02　[封面题字](../resources/art/aurora-wordmark.png)

独立生成。

```text
Use case: logo-brand. Create just one extraordinary horizontal Chinese title wordmark, four large Chinese characters “雪谷寻星” only, in one line reading from left to right. These are simplified Chinese, exactly 雪 谷 寻 星. A master calligrapher's confident, unfussy, fluid semi-cursive xingkai ink-brush lettering with a poetic, quietly epic silhouette and subtly varying scale; precise legible forms, brisk angular tips with delicate restrained dry-brush flecks. The strokes are solid snowy ivory white, fully opaque light-colored, designed specifically for placement on a very dark sky by a game. A single fine warm gold, tiny gleaming compass star just above the last character. Sophisticated original title art for a prestige Chinese animated winter adventure film. Use entire width of a wide landscape canvas, center the brushstrokes as one cohesive wordmark, leave just enough clear margin on every side so no strokes are cut off. Isolated on TRUE TRANSPARENT ALPHA background. No shadows, no gray or black pigment, no outline, no mockup, no extra marks, no English, no other characters, no stamp, no underline, absolutely no illustration.
```

### 03　[钟楼驿站](../resources/art/aurora-town.png)

参考图按顺序为 旧版 town.png。

```text
Use case: style-transfer. Image 1 is a strict LAYOUT reference of a real interactive game scene. Keep its exact landscape 3:2 ratio, full coverage, object centers/sizes and perspective. Repaint EVERYTHING from scratch with transformative cinematic art direction. The reference's pale children's picture-book rendering is disposable. We need premium hand-painted environmental art for a beautiful original indie game for adults. Treat this as a full frame of an award-winning 2D animated film with sophisticated graphic silhouettes, bold confident angular gouache brush shapes, atmospheric perspective and sumptuous detail focused around the story props. Make the props feel completely grounded in one world via long blue-violet shadows, half-buried footprints, powderbanks and strong bounce lighting. Luminous glacial blue snow; black spruce silhouettes, rich deep petrol and Prussian indigo, glowing buttery-gold, small concentrated hits of cinnabar red. Layered depth, edge framing by dramatic conifers and snow-laden boughs in foreground lower corners. Dynamic swirls of light and shadow, frosty bushes, craggy rocks, tiny lantern sparks, spindrift. High contrast artfully grouped. Avoid pastel, washed-out, flat empty planes, identical little icons, outline cartoons, plastic 3D, CGI, toys, stock clip-art, glow on everything, snow noise. Make a compelling coherent painting. No interface, no words, no speech bubbles, no watermark, no border, no main characters. Terrain remains open, easily legible and walkable with exactly the original path shapes and all interactive landmarks.
A mountaintop alpine post station after sunset on Christmas Eve. Deep intense sapphire twilight sky, lone first star, just the thinnest stripe of peach sun at horizon catching the peaks of towering distant mountains. A much more exquisite lived-in winter village with tiers of tiny lit cottages and smoking stove chimneys among rising dark forests extending across the middle distance. An elaborate old stone clocktower with charcoal steep spires, glowing intricate clockface, dark blue CLOSED arched door and wide snow steps occupies same upper-left. Same position of lonely warm lantern, rustic fence and red berries. The warmly lit great Christmas spruce on right has a spectacular spiky gold star, hundreds of twinkling gold lights, a few red baubles and deep boughs, elegant red wooden sleigh by its right foot. Red-roof birdhouse and robin, arrow signpost with robin, snowman with teal scarf, stone footbridge over dark glinting stream, metal bucket, basket, wrapped gift in teal ribbon, red stocking on small spruce, each at its exact reference location and easily recognizable. Lower middle is a jewel: a weathered ENAMEL VERMILION red cylindrical pillar postbox with old gold brass trim and snow on top, red signal flag sticking UP and a visible ivory letter envelope with wax seal in front. Warm amber light pooled on blue snow. Preserve every one of the tiny reference props. Dramatic sweep of pale S-curve snow trail connecting mailbox and tower. The postbox and clock tower must catch the eye. Full bleed detailed 3:2, high resolution.
```

### 04　[取信和钟楼开门](../resources/art/aurora-townOpen.png)

参考图按顺序为 town。

```text
Use case: precise-object-edit. Create the next gameplay state of this exact 3:2 painted scene. Camera LOCKED, exact same locations, identical light, style, layout and framing, no zoom. Make only two localized edits:
1. In the center foreground the red round brass-banded postbox is now EMPTY: remove JUST the cream envelope, reveal plain weathered cinnabar red enamel underneath, and LOWER the little red side flag so the flag lies flat along its side. Keep the distinctive mail slot and snowcap, no signs or text added.
2. On the upper left stone clock tower, the tall arched blue wooden door at the base above the stairs is now WIDE OPEN (no padlock), revealing rich golden light and a hint of a spiral stair leading into the belltower, a warm wedge of light across the top few stairs. The other tower windows, clockface and garland should stay exactly as before.
Preserve every other pixel, all props and their positions. No people, no UI. Full bleed landscape 3:2 as reference.
```

### 05　[驿站的宽屏两翼](../resources/art/aurora-townWide.png)

参考图按顺序为 town。

```text
Use case: precise-object-edit. OUTPAINT this exact 3:2 scene to a wide 16:9 landscape canvas by extending only LEFT and RIGHT equally with more snow-laden fir trees, rocks, bushes and dark branches. Do not crop. Lock the central picture, preserve the height, lighting, camera and style exactly. Keep its FULL exact painting centered from 8% to 92% of the new width. Overlay no new effects. Do not move or change anything in the central original. The central mailbox still has a visible envelope and upright flag, snowman to its left, gift below, Christmas tree with red sleigh to upper right, clock tower with a closed door at upper left, signpost, birdhouse, bucket, basket, little stream and arched bridge at lower left, stocking on the tree lower right. Maintain original distances and scale. Add only scenery on the far left and far right. Final landscape ratio 16:9. No text, no UI and no borders.
```

### 06　[白桦旧林](../resources/art/aurora-forest.png)

参考图按顺序为 旧版 forestWinter.png、town。

```text
Use case: style-transfer. Image 1 is a strict LAYOUT reference of a real interactive game scene. Keep its exact landscape 3:2 ratio, full coverage, object centers/sizes and perspective. Repaint EVERYTHING from scratch with transformative cinematic art direction. The reference's pale children's picture-book rendering is disposable. We need premium hand-painted environmental art for a beautiful original indie game for adults. Treat this as a full frame of an award-winning 2D animated film with sophisticated graphic silhouettes, bold confident angular gouache brush shapes, atmospheric perspective and sumptuous detail focused around the story props. Make the props feel completely grounded in one world via long blue-violet shadows, half-buried footprints, powderbanks and strong bounce lighting. Luminous glacial blue snow; black spruce silhouettes, rich deep petrol and Prussian indigo, glowing buttery-gold, small concentrated hits of cinnabar red. Layered depth, edge framing by dramatic conifers and snow-laden boughs in foreground lower corners. Dynamic swirls of light and shadow, frosty bushes, craggy rocks, tiny lantern sparks, spindrift. High contrast artfully grouped. Avoid pastel, washed-out, flat empty planes, identical little icons, outline cartoons, plastic 3D, CGI, toys, stock clip-art, glow on everything, snow noise. Make a compelling coherent painting. No interface, no words, no speech bubbles, no watermark, no border, no main characters. Terrain remains open, easily legible and walkable with exactly the original path shapes and all interactive landmarks.
Image 2 is the new first scene of the SAME game. Match its fine expressive paint, colors and polish exactly, do not copy any of its props. Make image 1 the second environment. Twilight deep in an ancient mountain birch forest, emerald blue winter shadows, a magical misty narrow ravine of tall silvery birch trunks and black pines receding beyond the river curving into the upper center distance. Overhanging boughs, rich dense forest. A shaft of cool turquoise moonlight on the right, an atmospheric pool of gold lamplight from an inviting rustic forest-warden log cottage at left, red front door, red stocking hanging by window and a tiny thoughtful otter ranger in a green wool coat with lantern by that door. Preserve ALL objects of image 1 in same places, distinctive: bird perched in bare white birch upper left, pinecones on little tree rooted left edge, separate stacked log pile at left of hut, axe in stump, loose white birch log, hay cart, metal brazier UNLIT beside stone bridge, right bank green scarf draped across fallen log, ancient stone arch at upper right with large hanging BRASS GOLD BELL and red ribbons. Deep turquoise dark running water down the center, EXACT CURVING BANKS as image 1. North bridge center is impassable with tall jagged crystalline blue ICE blocking the passage and many icicles below. South wooden plank bridge near lower center is visibly BROKEN, large gap in center where boards snapped off. At lower right pond in CLEARLY VISIBLE shimmering blue jade ICE with a triangular crack and a lost large brown leather satchel with brass buckle clearly trapped underneath visible. Do NOT change locations or add obstacles, no new buildings. Cinematic, rich, sophisticated intricate lighting and depth, distinct from the first scene. 3:2 landscape.
```

### 07　[火盆和通桥](../resources/art/aurora-forestOpen.png)

参考图按顺序为 forest。

```text
Use case: precise-object-edit. In this exact painting, same locked camera, light and locations, ONLY repair both bridges, plus light the small brazier. Everything else must be retained pixel for pixel! 3:2 wide.
1. North bridge at the exact center of the picture. Remove all blue ice crystals and icicles. Preserve the original single low stone arch and its original contour, but make the snow-dusted road deck visibly cleared, FLAT, WIDE and gently arched, safe to cross from left to right, with a small golden lantern on each end. The road goes UP to y=360 at apex. The teal river flows from top to bottom under the same stone arch as before.
2. Light the unlit brazier on the left bank just to the left of this stone bridge. Give it lively warm orange fire and a small golden patch of warm light on the snow around it.
3. Lower middle of the picture: repair the small broken brown wooden plank bridge fully so it connects the banks, keeping its position, height and size exactly unchanged. A continuous horizontal path of new wooden boards for walking goes across the river left to right, with a low simple wooden rail across the front and one across the back. Preserve the 4 snow-dusted posts, unchanged bridge dimensions and perspective and exact banks.
Preserve all other elements, especially the red stocking, firewood pile and warden beside the cabin, axe in stump, trees, fallen white log, pond and the icebound satchel, scarf, brass bell, river path and hay cart. No people on bridges. Make no changes to framing.
```

### 08　[旧林的宽屏两翼](../resources/art/aurora-forestWide.png)

参考图按顺序为 forest。

```text
Use case: precise-object-edit. OUTPAINT this exact 3:2 scene to a wide 16:9 landscape canvas by extending only LEFT and RIGHT equally with more dark atmospheric birch and pine forest, snowdrifts, snow-laden branches, small red berries, an untouched winter forest edge. No cropping! Keep the exact painting centered at the same height from 8% to 92% of the new width. Preserve the full scene, exact painting style, lighting and framing. Do not move any of the original elements. Both bridges remain broken and frozen as they were, keep the obstacles and the river in their precise locations, preserve all the small objects. Only extend the sides. Do not add any buildings or new objects. No text, no borders, no UI. Output a wide 16:9 image.
```

### 09　[极光冰湖](../resources/art/aurora-lake.png)

参考图按顺序为 旧版 iceLake.png、town。

```text
Use case: style-transfer. Image 1 is a strict LAYOUT reference of a real interactive game scene. Keep its exact landscape 3:2 ratio, full coverage, object centers/sizes and perspective. Repaint EVERYTHING from scratch with transformative cinematic art direction. The reference's pale children's picture-book rendering is disposable. We need premium hand-painted environmental art for a beautiful original indie game for adults. Treat this as a full frame of an award-winning 2D animated film with sophisticated graphic silhouettes, bold confident angular gouache brush shapes, atmospheric perspective and sumptuous detail focused around the story props. Make the props feel completely grounded in one world via long blue-violet shadows, half-buried footprints, powderbanks and strong bounce lighting. Luminous glacial blue snow; black spruce silhouettes, rich deep petrol and Prussian indigo, glowing buttery-gold, small concentrated hits of cinnabar red. Layered depth, edge framing by dramatic conifers and snow-laden boughs in foreground lower corners. Dynamic swirls of light and shadow, frosty bushes, craggy rocks, tiny lantern sparks, spindrift. High contrast artfully grouped. Avoid pastel, washed-out, flat empty planes, identical little icons, outline cartoons, plastic 3D, CGI, toys, stock clip-art, glow on everything, snow noise. Make a compelling coherent painting. No interface, no words, no speech bubbles, no watermark, no border, no main characters. Terrain remains open, easily legible and walkable with exactly the original path shapes and all interactive landmarks.
Image 2 is the first scene of the SAME game. Match that premium painted style, no copying its props. Repaint image 1 completely but preserve exact interactive layout. The third scene is a breathtaking vast glacial mountain lake of crystalline deep sapphire glass at night. A towering jagged mountain range of snowcaps rimlit by a few majestic undulating curtains of mint and turquoise northern lights and stars sweeping upward diagonally across the ink blue sky. Distant pinpricks of lights from little cottages across the lake and delicate vertical reflections. A Dutch red-capped beautifully textured old stone lighthouse on upper right, NOTE: lamp room dark with NO beam, but windows in small attached cottage and lantern at door glow gold. Lake reflects mountains and luminous long aurora ribbons. Faceted cracks shape a pale curving trail on CLEAR TRANSPARENT ICE between flags in same path as image 1. EXACTLY THREE separate beautifully clear flags in same places with symbols like reference: top red flag with bright gold STAR, middle teal flag with white SNOWFLAKE, bottom amber yellow flag with dark spruce TREE silhouette; clear and easy to identify. Three stacked rocks, rope wrapped around pillared wooden pier. Rustic very warm-lit cabin with red door and a little boat beside it, single crate, fishing hole with fishing rod beside tiny red thermos and stool, red life ring on snowy right, wooden sled with folded blankets in front, keep them all in precisely same position. Important to keep the objects in their exact original spots. No mainland bridge. The lake is a new environment: magical, profound, coldest blue, ink teal glossy clear crystal reflections, dramatic deep violet blues and luminous green ribbons overhead, strong warm/cool contrast. 3:2 landscape.
```

### 10　[塔灯重亮后的冰湖](../resources/art/aurora-lakeLit.png)

参考图按顺序为 lake。

```text
Precise object edit: in THIS exact interactive painting light up just the stone lighthouse on the upper right. The glass lamp room below the red roof of the lighthouse now shines with a radiant warm golden light. Beautiful atmospheric volumetric beam of soft buttery light, catching a little softly falling golden snow and fading across the mountains to the LEFT. A pool of warm light falls softly down the facade of the lighthouse. A new glint of light on the frozen lake. Painterly, atmospheric with impeccable warm edge lighting. Camera locked, preserve every other element in EXACTLY the same position, including the three flags and their different colors and their different clear symbols and the path between them on the ice. No cropping, no people or characters, no UI, no borders. 3:2 landscape, exactly like input.
```

### 11　[冰湖的宽屏两翼](../resources/art/aurora-lakeWide.png)

参考图按顺序为 lake。

```text
Use case: precise-object-edit. OUTPAINT this exact 3:2 scene into widescreen landscape 16:9. Extend only the LEFT and RIGHT equally with continued rocky, snow-covered lake shores and dark pine trees etc, more night sky and mountains. No cropping! Lock this entire original composition in the center from 8% to 92% of the new width. Maintain exact same height. Preserve the same central scene absolutely unchanged including precise position of each and every element, all 3 different colored flags, symbols, the pier and the tower with no light, red-doored cabin at left and small fishing rod and thermos, boat. Do not add any other buildings or props, do not move anything. No text, no UI, no margins or borders. Finished full bleed painting at 16:9 ratio.
```

### 12　[前景松枝](../resources/art/aurora-wings.png)

参考图按顺序为 forest。

```text
Use case: stylized-concept. A single decorative FOREGROUND LAYER asset for the extreme EDGES of a widescreen 16:9 game. Paint dark navy black silhouettes of layered spruce trees and detailed shadowy snow-laden huge pine boughs, just the far left and far right vertical edges in the style of reference image. EVERYTHING ELSE IS GENUINELY TRANSPARENT. Two entirely separate dense trees, no horizon or sky or ground or distant scenery. Shape: tall asymmetrical, partially visible like framing from behind two dense black fir trees silhouetted on either side, the tree trunks cut off by the far left AND right edges, filling the extreme 7-10 percent of both the left and right edges from top to bottom with totally opaque dark winter foliage. Big branches reaching in horizontally from the upper corners and lower corners. The entire center 70 percent must be COMPLETELY EMPTY and transparent, unconnected gap. No borders, no text, no lines, no snowflakes in the void, no objects or characters. A few fine cold moonlight-blue accents on the tips and snowcaps, serene rich blue indigo twilight, almost BLACK shadows. High-quality animated film background style of painted gouache, bold brush silhouettes. Just dark forest foreground elements, isolated on true TRANSPARENT ALPHA.
```

### 13　[邮差行走图集](../resources/art/aurora-hare.png)

参考图按顺序为 cover。

```text
Create a professional, production-ready hand-painted 2D walk cycle sprite atlas for the original white HARE POSTMAN from the image provided. The illustration is the character identity and style reference ONLY. On a genuinely TRANSPARENT background render exactly 20 small full body characters arranged with precise spacing in a strict UNIFORM GRID of 4 COLUMNS by 5 ROWS. Portrait-format canvas (4:5 aspect). Each separate cell has padding around the sprite. Exactly one complete isolated sprite per equal cell including feet and ear tips. No labels, no numbers, no grid lines, no ground, no scene, no drop shadows or platform, no extra elements. All sprites the same size, centered on their cell and seen slightly from above for a 2D adventure. It is a character animation sheet, not illustrations of different characters.
IDENTITY: A graceful sturdy white snow hare standing on two legs, dark almond rabbit eyes, detailed elegant face with small triangular nose, long pink inner ears with dark tips. Heroic slim silhouette. Midnight blue hoodless short cloak, vivid vermilion scarf around neck with short tails trailing behind in the wind, brown leather satchel with gold buckle always at right hip and visible crossbody strap, two bare snowy white rabbit feet. Subtle honey rim highlights and deep blue reflected shadows. Beautiful stylized illustrated film concept painting, bold, carved gouache brush shapes, dimensional lighting, graphic edges and elegant mature charm, strong readable at small scale. NO hat. Same proportions, same outfit, NO fox.
Rows viewed from TOP to BOTTOM: first row all four face CAMERA directly, straight front. Second row all four face directly AWAY, backs toward camera like reference. Third row four exact RIGHTWARD side profiles facing RIGHT. Fourth row all facing three-quarters right TOWARD camera, both eyes visible. Fifth and final row all facing three-quarters right AWAY from camera, backs visible.
Columns from left to right depict different frames of one walking animation for each angle: Left foot reaching forward, standing still upright with feet together, right foot reaching forward, passing pose. Lively clear changes of stride, fluttering scarf and coat hem. Preserve equal heights, foot baselines, faces. All four figures in each row have precisely the same orientation. 4 columns x 5 rows. True transparent alpha.
```

### 14　[狐狸行走图集](../resources/art/aurora-fox.png)

参考图按顺序为 cover。

```text
Create a professional, production-ready hand-painted 2D WALK CYCLE SPRITE SHEET for the natural wild red FOX from the visual reference. The illustration is the style and fox identity reference ONLY. On a genuinely TRANSPARENT background render exactly 20 small full body FOXES arranged with precise spacing and margins in a strict UNIFORM GRID of 4 COLUMNS by 5 ROWS. Widescreen landscape canvas (3:2 aspect). Each cell has padding around the sprite. Exactly one complete isolated sprite per equal cell including paw and tail tips. No labels or numbers, no grid lines, ground or scene, no shadows, no extra elements. All at the same scale from paws to ear tips, centered in their rectangular cells and seen slightly from above for a 2D adventure. This is a character animation sheet!
IDENTITY: elegant lean red fox on all four paws, expressive black pointed ears, deep russet orange winter fur, fluffy white chest, black socks on slender legs, very distinct long bushy vermilion tail with thick cream tip. Cool ink blue bounce shadows, warm golden rim light on fur, dynamic, athletic. Natural anatomy, never wearing clothes or sitting, NOT a dog. Beautiful stylized painted animation key art, bold confident gouache strokes, dimensional lighting, graphic edges. Legible at small scale. ONLY the red fox, NO rabbit.
Rows viewed from TOP to BOTTOM: first row all four foxes face CAMERA directly, straight front. Second row all four face directly AWAY, backs toward camera. Third row four exact RIGHTWARD side profiles facing RIGHT. Fourth row all facing three-quarters right TOWARD camera. Fifth and final row all facing three-quarters right AWAY from camera, backs visible.
Columns left to right depict distinct key poses of one walking or trotting animation for each facing: front left paw reaches forward in long stride, stands still on all fours, front right paw reaches forward long stride, passing pose. Lively clear changes of stride and tail. Same four directions per column plus 5th diagonal direction. 4 columns x 5 rows. Zero overlap with adjacent cell, generous padding. Important full transparency, NO background.
```

### 15　[小禾写信](../resources/art/aurora-letter.png)

参考图按顺序为 旧版 christmasPhoto.png、cover。

```text
Use case: stylized-concept. An original, polished full-bleed background illustration, landscape widescreen 16:9. It is one still in a beautifully art-directed, emotionally resonant 2D animated adventure about a mysterious mountain valley in winter. Hand-painted with expressive gouache and restrained dry-brush, edge control, broad inky shadow shapes and exquisite fine selective detailing on the subject. Atmospheric night of luminous petrol- and glacial blue, navy shadows, honeyed orange lamplight, a touch of vermilion-red. Rim light, gorgeous, natural, a particular quiet poignant moment. Sophisticated character acting, no toy-like rendering. No CGI. Absolutely no lettering, no logo, no graphics, no UI, no watermarks or border.
Picture 1 gives the identities of the brown bear cub (golden yellow coat, red scarf, chestnut colored rich fur, thoughtful and kind eyes) and father (absent in this shot). Picture 2 gives the actual much more detailed, cinematic painted style and lighting; do not copy anything else from either image.
INSIDE the cub's little alpine house, she is writing a letter to her father late on Christmas Eve by the light of a candle, with an expression of quiet determined hope. Cozy illustrated still-life details: small wooden table, dark feather quill in her paw, a red pencil, a couple of chestnuts, thin cream stationery with no visible text, red sealing wax, little red and gold Christmas ornaments, brass candlestick, a few fir sprigs. Looking down at the paper. In the background a frost-rimmed window showing a snowstorm outside in a deep inky midnight blue mountain valley, and a distant dark lighthouse silhouette. Evocative brushwork.
IMPORTANT composition: the bear cub, candle and papers are all grouped in the far LEFT 38 percent of this widescreen image, bear face centered at x=23%,y=40% of frame. Illuminated delicate fur detail, three-quarter closeup. The entire RIGHT HALF gently falls away into very deep navy shadow with just the slightest suggestion of the rest of the darkened room, no points of interest or light. This is a UI backdrop where I need to overlay text in right half later. No rabbit, no fox.
```

### 16　[遗失的合影](../resources/art/aurora-album.png)

参考图按顺序为 旧版 christmasPhoto.png、cover、town。

```text
Use case: style-transfer. Make an exquisitely emotional wide 16:9 cinematic scene for a prestige hand-painted winter adventure game. Image 1 is the story reference for two brown bears, a father who is a lighthouse keeper in a navy heavy wool reefer jacket with a knitted cream turtleneck and navy captain cap, and a bear cub in a yellow wool coat and red scarf, whose paws meet as he gives her half of a freshly roasted chestnut. Paint the same moment from scratch in the painterly, much more detailed animated film art style and colors of image 2, keep these two bears and their expressions in a candid and moving pose. The clocktower and the great Christmas tree from image 3 belong in the far background, with warm golden lit windows and many tiny, soft, luminous fairy lights like stars. No rabbit or fox for this picture. Intimate graceful closeup, papa bear's head bent tenderly toward the bear cub, the cub smiling warmly looking up at him, natural precise proportions, mittens and fur with warm golden illuminated edges, faces and chestnut in center of frame, movement of red scarf in the wind. Sparkles of snow. Trace of starlight. Amber light against rich sapphire and indigo snow shadows. Graphic gouache shapes, exquisitely expressive and subtle nuanced faces and fur, sophisticated animation painting. A memory of last Christmas. Full bleed with no words, NO UI, NO frames, no captions or border, no other characters, no toys, no 3D, not photorealistic.
```

### 17　[壁炉边的休息时光](../resources/art/aurora-refuge.png)

参考图按顺序为 cover、forest。

```text
Use case: stylized-concept. An original, polished full-bleed background illustration, landscape widescreen 16:9. It is one still in a beautifully art-directed, emotionally resonant 2D animated adventure about a mysterious mountain valley in winter. Hand-painted with expressive gouache and restrained dry-brush, edge control, broad inky shadow shapes and exquisite fine selective detailing on the subject. Atmospheric night of luminous petrol- and glacial blue, navy shadows, honeyed orange lamplight, a touch of vermilion-red. Rim light, gorgeous, natural, a particular quiet poignant moment. Sophisticated character acting, no toy-like rendering. No CGI. Absolutely no lettering, no logo, no graphics, no UI, no watermarks or border.
Reference 1 is for character identity and style, reference 2 shows setting OUTSIDE. Create an entirely new close scene in a warm, inviting post office next to the frozen forest. The TWO companions have stopped by a crackling fire. The white hare with very long ears (ink-blue cape, vermilion red scarf and worn brown leather mail satchel) sits on a low bench, dozing, cradling a steaming ceramic mug of cocoa in two paws, fox with bushy white-tipped tail curled asleep next to his boots. An amber lantern, brass compass, old letters, blanket, a red mug, a stack of birch logs, wooden floorboards, dark timber beams. A window undraped with a glimpse of the distant snow and blue mountains. Interior firelight. Intimate character acting, natural expressions, no one looks at camera.
ASPECT 16:9. All principal figures, the window and the fire are entirely ON THE RIGHT SIDE of frame, cluster centered at x=77%,y=55%. The entire LEFT half fades into quiet dark, deep blue shadow, no areas of interest or bright spots there! This backdrop must allow a menu to be added later on left. No words or UI.
```

### 18　[守灯人和邮差](../resources/art/aurora-beacon.png)

参考图按顺序为 lake、cover、album。

```text
Use case: stylized-concept. An original, polished full-bleed background illustration, landscape widescreen 16:9. It is one still in a beautifully art-directed, emotionally resonant 2D animated adventure about a mysterious mountain valley in winter. Hand-painted with expressive gouache and restrained dry-brush, edge control, broad inky shadow shapes and exquisite fine selective detailing on the subject. Atmospheric night of luminous petrol- and glacial blue, navy shadows, honeyed orange lamplight, a touch of vermilion-red. Rim light, gorgeous, natural, a particular quiet poignant moment. Sophisticated character acting, no toy-like rendering. No CGI. Absolutely no lettering, no logo, no graphics, no UI, no watermarks or border.
Image 1 shows the stone lighthouse with an unlit red cap, companion cottage and snowy alpine peaks, image 2 shows our courier and fox heroes and mood, image 3 gives the lighthouse keeper bear's uniform and identity. This is a thrilling new cutscene seen from down on the ice looking up at the tall imposing tower on the cliff. At the top RIGHT third of the picture, the commandingly tall lighthouse with red roof dominates the shot, its glass lantern chamber at x=74%, y=23% is still completely DARK and unlit, no beam, no ray of light; this is important as the game will animate it. A very starry sky with huge luminous curling mint and teal aurora borealis and receding windswept cloud wisps, a warm glint along a distant snowy mountain horizon, a deep sense of vast empty space over to the left. A rustic pier stretches from foreground to cottage, its little golden lit windows nestled in rocks and snow. Bear keeper in warm navy cap and coat, and the smaller white hare in blue cape with red scarf, seen from behind, stand side-by-side with the red fox on the end of the dock in the lower RIGHT looking up at the lighthouse waiting for it to light. The characters make up about 18% of image height. A few tiny lanterns and shimmering reflections on the lake. Keep lower LEFT area darker and clear for type to be added by the game. Majestic and poignant. No text, no graphics, no border. Do not light the lighthouse! Only one lighthouse.
```

### 19　[两次塔灯闪光](../resources/art/aurora-lit.png)

参考图按顺序为 beacon。

```text
Use case: lighting-weather. Image 1 is frame A of a 2D animated film. Create frame B by changing ONLY THE LIGHT. Lock everything including camera, framing and every detail of the figures and landscape completely still, keep their exact outlines, scale and positions. The dark glass lantern chamber at the top of the lighthouse just below the red cap switches ON, blazing golden white from within. A beautifully painted, ethereal soft-edged, volumetric pale warm luminous beam streams leftwards from this beacon over the valley fading away into the night mountain air. Atmospheric falloff, tiny drifting golden dust motes in the light, subtle glints on the lighthouse dome and metal rails, no geometric sharp edges or obvious flare shapes. Warm amber bounce light caresses snowdrifts around tower and edges of fur on companions below. The aurora, night sky, glassy lake, pier, cottage and every person remain UNCHANGED in color and shape apart from the warm glow of the new light. It is still the same blue night with the same stars, the only change is the lantern chamber lighting up to be a beacon of home. Keep exactly this widescreen landscape composition 16:9, no text, absolutely no UI.
```

### 20　[小禾收信](../resources/art/aurora-reply.png)

参考图按顺序为 letter。

```text
Use case: stylized-concept. An original, polished full-bleed background illustration, landscape widescreen 16:9. It is one still in a beautifully art-directed, emotionally resonant 2D animated adventure about a mysterious mountain valley in winter. Hand-painted with expressive gouache and restrained dry-brush, edge control, broad inky shadow shapes and exquisite fine selective detailing on the subject. Atmospheric night of luminous petrol- and glacial blue, navy shadows, honeyed orange lamplight, a touch of vermilion-red. Rim light, gorgeous, natural, a particular quiet poignant moment. Sophisticated character acting, no toy-like rendering. No CGI. Absolutely no lettering, no logo, no graphics, no UI, no watermarks or border.
Make an emotionally rich cinematic closeup for an important story scene on Christmas Eve. Image 1 is the exact identity and costume reference for the tiny bear cub wearing a golden yellow coat and a scarlet wool scarf; keep her recognizable face, eyes and fur. New shot OUTDOORS. The little brown bear cub is cradling a sealed ivory envelope with crimson wax seal in two warm paws up to her heart. Looking off into the distance slightly to the right, relieved, eyes welling up but smiling with hope. Under a beautiful large Christmas spruce with dramatic luminous amber fairy lights and red ornaments, snow falling gently. Warm rim light illuminating the bear's fur and glancing off the paper letter. In background at dusk tiny mountain village lights and a glowing stone clocktower against dark blue mountains; a distant lighthouse sends one tiny golden ray. No other characters.
IMPORTANT: one SQUARE illustration with full bleed, a medium close up. Cub's face center at 43 percent canvas width, 39 percent height, whole letter and reaching limbs visible, the bear fills almost the entire foreground, storytelling composition. No writing anywhere.
```

### 21　[钥匙、雪橇、镜片和邮包](../resources/art/aurora-journey.png)

参考图按顺序为 cover。

```text
Create a square texture atlas of FOUR different square cinematic game illustrations arranged in a precise 2 by 2 grid, each story panel fills a quarter of the canvas edge to edge, no spacing, no lines, no words or text. One subject centered in each quadrant. Use the characters, color palette and beautiful polished hand-painted animation film art style of the reference image, golden rimlight and deep inky blues, vivid gouache brush strokes. Each scene is separate.
Top left closeup still life of an ornate antique brass key with a delicate eight-point star charm on its red ribbon gleaming in candlelight against old clockwork cogs on a dark clocktower desk, deep blue shadows.
Top right side view action: the long-eared white rabbit courier in dark blue cape with red scarf trailing behind him rides a red open wooden sleigh with his natural red fox companion in a nighttime forest, powder flying behind.
Bottom left closeup of a golden polished convex glass lens framed in brass with glints of light in snow under a golden hanging bell with red ribbon under a nighttime stone arch, turquoise birch forest in distance.
Bottom right closeup of the natural red fox pulling out a lost brown leather mail satchel frozen in luminous blue ice at a frozen pond at night, metal crampons peeping out of the open bag. Warm rim light and glowing cracks.
Precisely FOUR individual equal quadrants, no margins or lettering, square canvas.
```

### 22　[过桥与湖上灯路](../resources/art/aurora-crossing.png)

参考图按顺序为 forestOpen。

```text
Create a square atlas of exactly FOUR cinematic game paintings: a precise two-by-two grid of four equally sized square compositions. Each separate image fills one perfect quadrant, edge-to-edge, no gutters, no frames and absolutely NO lettering or graphics. Match the rich, deep indigo and luminous golden highlights of the hand-painted game in the reference. Masterful animated film lighting, gouache strokes. No people. Entirely new close-ups:
TOP LEFT: standing in front of the ancient stone arch footbridge from the reference at ground level, it leads toward the deep forest, with a flaming brazier beside it, lanterns and snow.
TOP RIGHT: new low-angle close-up view looking down the wooden plank bridge from the reference over a teal river, the path leads deep into a moonlit birch forest to a magical blue-green frozen pond.
BOTTOM LEFT: a beautiful antique glowing amber lantern with an optical lens on a wooden jetty overlooking a deep blue frozen lake at night, a thin sinuous path of magical golden light across ice leading toward an old boathouse with red door in the distance.
BOTTOM RIGHT: close up of a golden hemp rope intricately knotted around a wooden stake in the snow, frozen lake and three pennant poles in the distance under sweeping mint aurora ribbons, one red, one yellow and one teal flag.
Separate incredible distinct cinematic compositions, full bleed. 2 rows, 2 columns.
```

### 23　[钟楼中读题](../resources/art/aurora-study.png)

参考图按顺序为 cover。

```text
Use case: stylized-concept. An original, polished full-bleed background illustration, landscape widescreen 16:9. It is one still in a beautifully art-directed, emotionally resonant 2D animated adventure about a mysterious mountain valley in winter. Hand-painted with expressive gouache and restrained dry-brush, edge control, broad inky shadow shapes and exquisite fine selective detailing on the subject. Atmospheric night of luminous petrol- and glacial blue, navy shadows, honeyed orange lamplight, a touch of vermilion-red. Rim light, gorgeous, natural, a particular quiet poignant moment. Sophisticated character acting, no toy-like rendering. No CGI. Absolutely no lettering, no logo, no graphics, no UI, no watermarks or border.
This painting is for the puzzle-solving screen. Use the character design of the reference as identity ONLY, new scene and camera. In an ancient mountain clocktower, the WHITE HARE COURIER with expressive dark eyes, long pale rabbit ears, bright vermilion scarf, navy wool cloak and worn crossbody leather bag quietly studies a small old cream folded map with illegible marks in both his paws, in the amber light of a brass lantern on a wooden table. An enormous brass astrolabe gear, dark carved timbers, antique celestial globes and a glimpse of a snowy village through an arched window with stars behind him. Upper clockwork high in the dark shadows. Exquisite edge light on fine white fur, cinematic thoughtful expression, a tiny snow crystal outside. Medium portrait.
STRICT composition: Hare, lantern, table, window and all detail are ENTIRELY on the far RIGHT 35 percent of the image. Center of rabbit's face is at x=82%,y=44% of image. The entire left 60 percent of the screen is a shadowed expanse of very dark ink navy, quiet wall with only the faintest hint of hand-painted texture, no areas of contrast at all, to accommodate game UI to be added later. Preserve this extensive negative space. NO text, no UI, no numbers, no lettering, no other characters, no fox, no humans or bears. 16:9 wide.
```

### 24　[守灯人、小禾与旅伴](../resources/art/aurora-cast.png)

参考图按顺序为 album、letter、cover。

```text
Use case: stylized-concept. Create an in-game SPRITE SHEET of four separate full body animal characters. ONE horizontal row, exactly four equally spaced, standing alone with air between them. Each in their own equally wide column, feet all on same baseline. Wide 2.5:1 landscape transparent canvas. A truly TRANSPARENT alpha background, no ground or shadow, no overlaps, no labels or words. Character models for beautiful stylized 2D painted animation, exquisite fine fur and cloth detail simplified to rich gouache shapes, cool midnight blue shadows with warm golden rimlight. Pixel clean silhouette. Each faces slightly toward camera but looking to the LEFT. Whole bodies, show both ears, both feet and entire head on each. Use images 1 and 2 for exact brown bear family identity, image 3 for the hare and fox appearance.
From LEFT TO RIGHT, strictly:
ONE lighthouse keeper father, anthropomorphic adult brown bear with detailed muzzle and navy blue pea coat, cream sweater, navy captain's cap, standing with a glowing brass lantern in his right paw.
TWO little brown bear cub in rich golden yellow wool coat and scarlet red scarf holding a sealed ivory letter looking hopeful.
THREE small lifelike rust red fox, sits looking up left, bushy white-tipped tail curled to side, on four paws, NO clothes.
FOUR white rabbit courier with very long expressive ears, flowing vermilion scarf, dark blue cape over a brown mail bag, standing upright on two hind paws, holding an unfolded old ivory map in front reading it, map blank, head facing left, beautiful serious expression.
Evenly spaced in equal quarters. Isolated floating sprites at consistent relative scale for separate cropping. No text, no extra props. Do not include any scenery.
```

### 25　[应用图标](../resources/art/aurora-emblem.png)

参考图按顺序为 study。

```text
Use case: logo-brand. A bold, readable and beautifully refined square app icon for the original indie winter adventure in the reference. The hero is an elegant white mountain hare with long ears, facing toward the right, in profile with bright eye and uplifted muzzle, inky midnight-blue cape and its flowing vivid vermilion scarf. Only the head and neck. It gazes toward one luminous four-point golden north star in the upper right. Unified compact silhouette, sharp ear shapes and windswept scarf. On a deep Prussian blue / pine-teal, very slightly luminous dark night-sky filled disk with a single elegant thin antique-gold outline ring and 4 tiny compass ticks. A very few bold, dimensional graphic shapes, no photographic effects, painted key art with beautiful restrained gouache edge detail. Should be striking and recognizable at 32 x 32 pixels. Circular medallion almost filling the square canvas, everything inside the circle, small equal clear margin all around. Everything outside the disk fully transparent. TRUE TRANSPARENT alpha. No fox, no lettering, no borders other than disk ring, no scenery, no limbs, no extra objects or words.
```

### 26　[行囊与发现物](../resources/art/aurora-treasures.png)

参考图按顺序为 journey。

```text
Create a professional square video game sprite sheet of exactly 16 beautiful, clearly legible, intricate inventory ITEM icons in a perfect even 4-column by 4-row grid, transparent alpha canvas. Use the same costume and prop design language and palette as the painted fantasy winter adventure reference. Hand-painted concept art for desktop RPG, strong readable silhouettes at 40 px with crisp highlights and rich pigment. Highly polished warm gold brass, vermilion red cloth, glacial turquoise glass, deep navy enamel, ivory parchment, soft snowy caps. No people. Each isolated icon FLOATS on transparent with generous padding in its own equal square cell. Uniform relative size, consistent dimensional lighting from top left, a small touch of cool rim light. Absolutely NO BACKPLATES or UI, NO numbers, letters or text, NO border, NO grids visible, NO shadows outside the objects. Order from left to right as follows.
Row 1: (1) single thick gold coin with raised four-point star insignia; (2) three short birch firewood logs tied together with twine; (3) a single large glistening aquamarine-cut precious gemstone; (4) single polished brass Christmas bell tied with narrow red ribbon.
Row 2: (1) lacquered red square gift box with radiant gold ribbon bow; (2) ivory parchment scroll with a red wax seal; (3) diagonally leaning shovel with wooden handle and silver blade, (4) steaming navy ceramic cocoa mug with fluffy cream and cinnamon.
Row 3: (1) an ornate bright golden eight-point compass star medallion; (2) shiny cluster of jagged blue ICE shards; (3) ornate old brass key with red ribbon; (4) dark red wooden sleigh with gold runners.
Row 4: (1) tiny wooden cabin with red door and snowcap roof and glowing windows; (2) glistening round magnifying lens in gold with handle; (3) one sturdy brown leather winter boot with steel crampon spikes; (4) glowing gold hand lantern.
Exactly 4x4, visibly centered within each cell, no extra items. TRUE TRANSPARENT ALPHA background. No text.
```

### 27　[引灯的两种状态](../resources/art/aurora-lamps.png)

参考图按顺序为 treasures。

```text
Asset type: transparent game sprite atlas with EXACTLY TWO cutouts, identical camera and size and orientation, two states of ONE brass signal lamp, floating side by side, aligned at the base. Two columns, one row. Widescreen rectangular canvas. Reference image is the prop design and illustration style. Take ONLY the beautiful vintage golden brass lantern icon in the bottom right cell of the sheet as identity reference, ignore every other object.
LEFT half: UNLIT aged brass lighthouse lantern, circular curved handle, steel blue glass chimney almost black inside with a hint of wick, X wire protection across glass, elegant four-point compass star detail, engraved concentric brass base, just a little snow on top, reflected blue light, absolutely no flame or glow.
RIGHT half: the EXACT SAME lantern with a brilliant golden flame lit within and glowing luminous amber glass, warm light inside, gorgeous gold highlights, same X-shaped cage, same handle, same star detail and snow, strong rim lights.
Polished high-end RPG painted gouache prop art, precise metallic details, clear shapes readable at small scale. Both objects centered in separate equal halves with generous clear padding, same perspective, fully contained. No other objects. No ground, no shadows, no numbers or words, no card shapes or decorations or lines behind, no backplates, no particles, no background. TRUE TRANSPARENT ALPHA.
```
