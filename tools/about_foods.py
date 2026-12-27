# name: (what it gives, plain words about why it is worth serving)
ABOUT={}
for line in """
Ragi porridge|Calcium,Iron,Fibre|Ragi has far more calcium than rice or wheat, which helps growing bones. It also carries iron, and it cooks into a smooth porridge that is easy to swallow.
Rice and moong dal khichdi|Protein,Energy,Folate|Rice and dal together give a fuller mix of protein than either alone. It is soft, gentle on the tummy and easy to add vegetables to.
Banana|Potassium,Energy,Vitamin B|A ready-made soft food. It gives quick energy and potassium, which muscles use, and needs no cooking.
Carrot|Vitamin A,Fibre|The orange colour is beta-carotene, which the body turns into vitamin A for eyes and immunity.
Sweet potato|Vitamin A,Fibre,Energy|Filling and naturally sweet. Orange-fleshed ones are a good source of vitamin A, and the fibre helps with hard stools.
Curd|Calcium,Protein,Probiotics|Gives calcium and protein, and live cultures that may be good for the gut. Use plain curd made from pasteurised or boiled milk.
Egg|Protein,Vitamin B12,Healthy fats|One of the most complete foods you can offer. It has protein, B12 and choline, which the brain uses as it grows.
Peanut|Protein,Healthy fats,Vitamin B|Energy-dense and rich in protein. Offering smooth peanut early and often is linked with a lower chance of peanut allergy.
Fish|Protein,Omega-3,Iodine|Soft protein, and oily fish bring omega-3 fats that support the brain and eyes. Check carefully for bones.
Suji|Energy,Vitamin B|A quick-cooking wheat porridge. It is mostly for energy, so stir in dal, curd or nut powder to make it richer.
Sesame|Calcium,Iron,Healthy fats|Tiny seeds with a lot of calcium and iron. Grind them to a fine powder and sprinkle a little on food.
Apple|Fibre,Vitamin C|Mild and familiar. Cooked soft it is easy to eat, and its fibre helps keep the tummy moving.
Grapes|Water,Vitamin K,Energy|Juicy and sweet. Always cut them lengthways into quarters, because a whole grape can block a child's airway.
Rice|Energy|Easy to digest and rarely causes trouble. On its own it is mostly energy, so pair it with dal, vegetables, egg or meat.
Jowar|Fibre,Iron,Protein|A millet with plenty of fibre and some iron. Makes a good change from rice and wheat.
Bajra|Iron,Fibre,Protein|One of the better millets for iron. It is warming and filling.
Oats|Fibre,Iron,Vitamin B|Soft, filling and helpful for constipation. Cooks in minutes and takes fruit well.
Wheat|Energy,Fibre,Protein|A daily staple with fibre and protein. Wheat is a common allergen, so introduce it on its own first.
Poha|Energy,Iron|Flattened rice that softens quickly. Add peas or peanut powder and a squeeze of lemon to help the iron absorb.
Idli|Energy,Protein,Vitamin B|Steamed, soft and fermented, so it is easy to digest. Rice and urad dal together give useful protein.
Toor dal|Protein,Folate,Fibre|The everyday dal. A good plant protein that also brings folate for new blood cells.
Masoor dal|Protein,Iron,Folate|Cooks fast and breaks down soft. Gives iron and protein for growth.
Chickpeas|Protein,Fibre,Iron|Filling and rich in fibre. Mash them well or make a smooth hummus without added salt.
Rajma|Protein,Iron,Fibre|A hearty bean with iron and protein. Cook it until very soft, and mash it.
Green peas|Protein,Vitamin C,Fibre|Sweet, with more protein than most vegetables. Squash each pea so it is not a choking risk.
Tofu (soya)|Protein,Calcium,Iron|Soft protein that needs almost no chewing. Tofu set with calcium is good for bones too.
Paneer|Protein,Calcium|Fresh cheese with plenty of protein and calcium. Soft pieces are a great first finger food.
Cow's milk|Calcium,Protein,Vitamin B12|Fine in cooking from 6 months, but not as a main drink before 12 months, as it is low in iron.
Ghee|Healthy fats,Energy|A small spoon adds energy and helps the body absorb vitamin A from vegetables.
Chicken|Protein,Iron,Zinc|Meat iron is absorbed much better than plant iron. Also gives zinc for immunity.
Mutton|Iron,Zinc,Vitamin B12|One of the best foods for iron, which babies start to run low on around 6 months.
Prawns|Protein,Iodine,Vitamin B12|Lean protein with iodine and B12. Shellfish is a common allergen, so start with a small amount.
Almond|Healthy fats,Calcium,Vitamin E|Good fats and some calcium. Never whole: use fine powder or a thin smooth butter.
Cashew|Healthy fats,Iron,Zinc|Creamy when ground, with iron and zinc. It makes porridge richer. Never give whole.
Walnut|Healthy fats,Omega-3|A plant source of omega-3 fat. Grind it fine before adding to food.
Coconut|Healthy fats,Energy,Fibre|Adds energy and flavour. Use it finely grated or as milk, not in hard pieces.
Makhana|Energy,Protein,Magnesium|Light puffed lotus seeds. Roast and powder them for porridge. Whole ones are for older children who chew well.
Potato|Energy,Potassium,Vitamin C|Soft, mild and filling. Mash with the cooking water or a little milk and ghee.
Yam|Energy,Fibre,Potassium|A starchy root that keeps a child full. Cook it right through, as it can itch when undercooked.
Pumpkin|Vitamin A,Fibre|Sweet and soft, with beta-carotene for eyes and immunity.
Bottle gourd|Water,Fibre|Very light and watery, so it is kind to the tummy, especially on hot days.
Ridge gourd|Water,Fibre|A mild vegetable that cooks soft in minutes. Peel off the tough ridges first.
Ash gourd|Water,Fibre|Cooling and very mild. Good mixed into dal or soup.
Beetroot|Folate,Fibre|Sweet and bright, with folate. Do not be surprised if it turns stool or urine red.
Spinach|Iron,Vitamin A,Folate|Leafy greens bring iron, vitamin A and folate. Cook well and chop very fine.
Amaranth leaves|Calcium,Iron,Vitamin A|Richer in calcium and iron than spinach. A very good everyday green.
Drumstick leaves|Calcium,Iron,Vitamin A|Small leaves packed with vitamin A, calcium and iron. A pinch in dal goes a long way.
Green beans|Fibre,Vitamin C,Folate|Crisp when raw but soft when cooked through. Whole soft beans are easy to hold.
Okra|Fibre,Folate|Soft when cooked, with fibre that helps with constipation.
Cauliflower|Vitamin C,Fibre|Mild, with vitamin C. A soft floret is easy for small hands to hold.
Broccoli|Vitamin C,Folate,Fibre|Gives vitamin C, which helps the body take in iron from the same meal.
Tomato|Vitamin C|Adds tang and vitamin C to dal and grains. It can redden the skin around the mouth, which is usually just the acid.
Papaya|Vitamin C,Vitamin A,Fibre|Very soft when ripe and well known for easing hard stools.
Mango|Vitamin A,Vitamin C|Sweet and soft, with vitamins A and C. Ripe mango needs no sugar at all.
Chikoo|Energy,Fibre|Very sweet and soft, with fibre. Remove every seed.
Guava|Vitamin C,Fibre|Extremely rich in vitamin C. Take out the hard seeds by sieving the pulp.
Custard apple|Vitamin C,Energy|Creamy and sweet. Pick out all the black seeds before serving.
Orange|Vitamin C,Water|A good partner for iron foods. Remove seeds and the tough skin around each piece.
Watermelon|Water,Vitamin C|Mostly water, which helps on hot days. Take out the seeds.
Muskmelon|Water,Vitamin A,Vitamin C|Soft and hydrating. Orange-fleshed melon also gives vitamin A.
Pear|Fibre,Water|Gentle and often helps with constipation. Steam it if it is firm.
Avocado|Healthy fats,Folate,Potassium|Soft, creamy and full of good fats that a growing brain uses. No cooking needed.
Dates|Energy,Iron,Fibre|A natural sweetener with fibre and some iron. Soak and blend to a paste; the fruit is sticky so avoid chunks.
Moong dal|Protein,Folate,Iron|The easiest dal to digest, so a common first protein.
Urad dal|Protein,Iron,Calcium|A rich dal with iron and protein, familiar in idli and dosa batter.
Horse gram|Protein,Iron,Calcium|A tough little pulse with plenty of iron. Soak, pressure cook and mash well.
Black-eyed peas|Protein,Folate,Fibre|Soft, mild beans with folate and fibre.
Foxtail millet|Fibre,Energy,Protein|A small millet that cooks soft. Soak it first.
Little millet|Fibre,Energy|A tiny grain that works like rice and adds variety.
Barley|Fibre,Energy|A soothing grain with lots of fibre. It contains gluten.
Quinoa|Protein,Iron,Fibre|A seed cooked like a grain, with more protein than rice. Rinse it well to remove bitterness.
Dosa|Energy,Protein,Vitamin B|Fermented rice and dal. Soft pieces are easy to pick up.
Chapati|Energy,Fibre|Everyday flatbread. Soften strips in dal or curd for little gums.
Vermicelli|Energy|Fine noodles that cook very soft. Mostly energy, so add vegetables or dal.
Bread|Energy,Vitamin B|Handy as toast fingers. Choose lower-salt bread.
Pasta|Energy,Vitamin B|Soft-cooked shapes are fun to pick up. Serve with vegetables or lentil sauce, without added salt.
Buttermilk|Calcium,Water,Probiotics|Thin, cooling and lighter than curd. Make it fresh, with no salt for babies.
Cheese|Calcium,Protein,Healthy fats|Rich in calcium. Choose pasteurised, lower-salt kinds and give only small amounts.
Salmon|Omega-3,Vitamin D,Protein|An oily fish with omega-3 fats and vitamin D.
Sardine|Omega-3,Calcium,Vitamin D|Small oily fish, low in mercury. Mashed soft bones add calcium, but check there are no hard ones.
Pistachio|Healthy fats,Protein,Potassium|Good fats and protein. Grind to a fine powder, unsalted.
Flaxseed|Omega-3,Fibre|Ground flax gives plant omega-3 and fibre. A small pinch is enough.
Pumpkin seeds|Zinc,Iron,Magnesium|Seeds with zinc and iron. Roast without salt and powder finely.
Chia seeds|Fibre,Omega-3,Calcium|Swell into a soft gel. Always soak first, never give dry.
Strawberry|Vitamin C|Bright and rich in vitamin C. Mash or cut; do not serve small ones whole.
Blueberry|Vitamin C,Fibre|Small and sweet. Flatten each berry before serving.
Kiwi|Vitamin C,Fibre|Loaded with vitamin C and helpful for hard stools.
Pineapple|Vitamin C|Tangy and juicy. The core is hard, so leave it out.
Jackfruit|Energy,Vitamin B,Fibre|Sweet and filling. Remove seeds and cut the fibrous bulbs small.
Peach|Vitamin C,Water|Soft and juicy when ripe. Remove the stone and skin.
Plum|Fibre,Vitamin C|Helps with constipation. Ripe or stewed, without the stone.
Fig|Fibre,Calcium|Soft fig gives fibre and a little calcium.
Pomegranate|Vitamin C,Fibre|The whole seeds are a choking risk for babies, so mash and strain them.
Amla|Vitamin C|One of the richest fruits in vitamin C. Very sour, so cook it and mix a little into food.
Cucumber|Water|Mostly water and cooling. Grate it, or give a long soft peeled stick under watch.
Brinjal|Fibre|Turns very soft when cooked, and takes on the flavour of dal well.
Ivy gourd|Fibre,Vitamin A|A small gourd. Cook it through and chop finely.
Cluster beans|Fibre,Calcium,Iron|A fibre-rich bean with some calcium and iron. Remove strings and cook very soft.
Colocasia|Energy,Fibre|A soft, starchy root. Cook it fully to stop any itch.
Raw banana|Energy,Fibre,Potassium|Starchy green banana, often used when stools are loose. Cook until soft.
Cabbage|Vitamin C,Vitamin K,Fibre|Cheap and full of vitamin C. Shred finely and cook soft.
Radish|Vitamin C,Water|A sharp root that turns mild when cooked.
Capsicum|Vitamin C,Vitamin A|Very high in vitamin C. Roast and peel it for a soft, sweet taste.
Zucchini|Water,Vitamin C|Mild and quick to cook. Soft sticks are easy to hold.
Fenugreek leaves|Iron,Calcium,Vitamin A|A slightly bitter green with iron and calcium. Mix a little into dal or roti dough.
""".strip().split("\n"):
    name,nutrients,text=line.split("|")
    ABOUT[name]=(nutrients,text)
