# name|local|group|wikipedia title|prep|older|allergen|choking
SOFT="Cook until very soft and mash. No salt."
ROWS = """
Moong dal|Pesara pappu|Pulses|Mung bean|S|Thick dal or soft moong pancake.|Pulses|
Urad dal|Minapappu|Pulses|Vigna mungo|S|Soft idli or dosa strips without salt.|Pulses|
Horse gram|Ulavalu|Pulses|Macrotyloma uniflorum|Cook very soft and blend.|Thick soup with rice.|Pulses|Whole beans
Black-eyed peas|Alasandalu|Pulses|Black-eyed pea|Cook very soft and mash.|Flattened soft beans.|Pulses|Whole beans
Foxtail millet|Korralu|Grains|Foxtail millet|Wash, soak and cook into a soft porridge.|Soft millet khichdi.||
Little millet|Samalu|Grains|Panicum sumatrense|Wash, soak and cook into a soft porridge.|Soft millet khichdi.||
Barley|Barli|Grains|Barley|Grind and cook into a soft porridge.|Porridge. No whole grains.|Gluten|Whole grains
Quinoa||Grains|Quinoa|Rinse well and cook very soft. Mash.|Mixed into soft food.||
Dosa|Dosa|Grains|Dosa|Soft, unsalted dosa soaked in dal or curd.|Soft strips.|Pulses|Crisp edges
Chapati|Chapathi|Grains|Chapati|Soak small pieces in dal until soft.|Soft strips with no salt.|Wheat (gluten)|Dry pieces
Vermicelli|Semiya|Grains|Vermicelli|Cook very soft and chop. No sugar.|Soft, short pieces.|Wheat (gluten)|
Bread||Grains|Bread|Choose low-salt bread. Offer soft toasted fingers.|Soft fingers with a thin spread.|Wheat (gluten)|Sticky lumps and seeded crusts
Pasta||Grains|Pasta|Cook very soft and chop.|Soft large shapes.|Wheat (gluten)|
Buttermilk|Majjiga|Dairy|Buttermilk|Plain, unsalted, from pasteurised curd, mixed into rice.|A little in a cup with meals. No salt.|Milk|
Cheese||Dairy|Cheese|Pasteurised full-fat, low-salt, grated or melted.|Thin soft strips.|Milk|Large cubes
Salmon||Protein|Salmon as food|Cook through, remove every bone, flake and mash.|Soft flakes.|Fish|Bones
Sardine|Kavallu|Protein|Sardine|Cook fresh fish through, remove all bones, mash.|Soft flakes.|Fish|Bones
Pistachio|Pista|Nuts & seeds|Pistachio|Grind unsalted nuts to a fine powder or smooth butter.|Same, or a thin spread.|Tree nut|Whole or chopped nuts
Flaxseed|Avise ginjalu|Nuts & seeds|Flax|Grind finely and stir a little into food.|Same.||Whole seeds
Pumpkin seeds||Nuts & seeds|Pumpkin seed|Grind finely and stir into food.|Same.||Whole seeds
Chia seeds||Nuts & seeds|Chia seed|Soak well until gel-like and mix into food.|Same.||Dry seeds
Strawberry||Fruits|Strawberry|Wash and mash.|Quartered lengthways or thin slices.||Whole berries
Blueberry||Fruits|Blueberry|Cook or mash well.|Flatten each berry.||Whole berries
Kiwi||Fruits|Kiwifruit|Ripe, peeled, mashed.|Soft thin slices.||
Pineapple|Anasa|Fruits|Pineapple|Very ripe or cooked, finely mashed.|Small soft pieces.||Fibrous chunks
Jackfruit|Panasa|Fruits|Jackfruit|Ripe, seed removed, cooked soft and mashed.|Finely shredded.||Fibrous pieces and seeds
Peach||Fruits|Peach|Ripe, peeled, stone removed, mashed.|Thin soft slices.||Stone
Plum||Fruits|Plum|Ripe or cooked, peeled, stone removed, mashed.|Thin soft slices.||Stone
Fig|Anjeer|Fruits|Fig|Ripe or soaked, finely mashed.|Small soft pieces.||Whole dried figs
Pomegranate|Danimma|Fruits|Pomegranate|Mash the arils and sieve out every seed.|Same.||Seeds
Amla|Usirikaya|Fruits|Phyllanthus emblica|Steam, remove stone, mash a little into food.|Same.||Whole fruit
Cucumber|Dosakaya|Vegetables|Cucumber|Peel and steam soft, or grate finely.|Thin soft strips.||Raw round slices
Brinjal|Vankaya|Vegetables|Eggplant|Cook very soft, remove skin, mash.|Soft pieces.||
Ivy gourd|Dondakaya|Vegetables|Coccinia grandis|S|Soft, finely chopped.||Raw rounds
Cluster beans|Goruchikkudu|Vegetables|Guar|Cook very soft and blend.|Finely chopped.||Fibrous strings
Colocasia|Chamadumpa|Vegetables|Taro|Cook thoroughly until very soft and mash.|Soft mashed pieces.||
Raw banana|Aratikaya|Vegetables|Cooking banana|S|Soft mashed pieces.||
Cabbage||Vegetables|Cabbage|Cook very soft and chop finely or blend.|Finely chopped.||Raw shreds
Radish|Mullangi|Vegetables|Daikon|Cook until soft and mash.|Soft pieces.||Raw chunks
Capsicum||Vegetables|Bell pepper|Cook soft, remove skin and seeds, mash.|Soft strips.||Raw pieces
Zucchini||Vegetables|Zucchini|S|Soft sticks.||
Fenugreek leaves|Menthi kura|Vegetables|Fenugreek|Cook well and blend into dal.|Finely chopped in dal.||
"""
def rows():
    for line in ROWS.strip().splitlines():
        n,l,g,w,p,o,a,c=line.split("|")
        yield dict(name=n,local=l,group=g,wiki=w,prep=SOFT if p=="S" else p,older=o,allergen=a,choking=c)
