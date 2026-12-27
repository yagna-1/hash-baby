import json,sys
sys.path.insert(0,"tools")
from new_foods import rows
# name: (Wikipedia title, Commons search)
OLD={"Ragi porridge":("Ragi porridge","ragi porridge bowl"),"Rice and moong dal khichdi":("Khichdi","khichdi bowl"),
"Banana":("Banana","ripe bananas"),"Carrot":("Carrot","carrots"),"Sweet potato":("Sweet potato","sweet potato tubers"),
"Curd":("Curd","curd bowl dahi"),"Egg":("Egg as food","boiled eggs halved"),"Peanut":("Peanut","shelled peanuts"),"Fish":("Fish as food","cooked fish fillet plate"),
"Suji":("Semolina","semolina suji"),"Sesame":("Sesame","sesame seeds"),"Apple":("Apple","red apples"),"Grapes":("Grape","bunch of grapes"),
"Rice":("Cooked rice","cooked white rice bowl"),"Jowar":("Sorghum","sorghum grains"),"Bajra":("Pearl millet","pearl millet grains"),
"Oats":("Oatmeal","oatmeal porridge bowl"),"Wheat":("Wheat","wheat grains"),"Poha":("Poha","poha dish"),"Idli":("Idli","idli plate"),
"Toor dal":("Pigeon pea","toor dal split pigeon peas"),"Masoor dal":("Lentil","red lentils masoor"),"Chickpeas":("Chickpea","chickpeas"),
"Rajma":("Kidney bean","red kidney beans"),"Green peas":("Pea","green peas pods"),"Tofu (soya)":("Tofu","tofu block"),"Paneer":("Paneer","paneer cubes"),
"Cow's milk":("Milk","glass of milk"),"Ghee":("Ghee","ghee jar"),"Chicken":("Chicken as food","cooked chicken meat plate"),"Mutton":("Lamb and mutton","mutton curry"),
"Prawns":("Shrimp and prawn as food","cooked prawns"),"Almond":("Almond","almonds"),"Cashew":("Cashew","cashew nuts"),"Walnut":("Walnut","walnuts"),
"Coconut":("Coconut","coconut halves"),"Makhana":("Euryale ferox","makhana fox nuts"),"Potato":("Potato","potatoes"),"Yam":("Amorphophallus paeoniifolius","elephant foot yam"),
"Pumpkin":("Pumpkin","pumpkin cut"),"Bottle gourd":("Calabash","bottle gourd vegetable"),"Ridge gourd":("Luffa acutangula","ridge gourd vegetable"),
"Ash gourd":("Wax gourd","ash gourd"),"Beetroot":("Beetroot","beetroots"),"Spinach":("Spinach","spinach leaves"),"Amaranth leaves":("Amaranth","amaranth leaves vegetable"),
"Drumstick leaves":("Moringa oleifera","moringa leaves"),"Green beans":("Green bean","green beans"),"Okra":("Okra","okra pods"),"Cauliflower":("Cauliflower","cauliflower"),
"Broccoli":("Broccoli","broccoli"),"Tomato":("Tomato","ripe tomatoes"),"Papaya":("Papaya","papaya cut"),"Mango":("Mango","ripe mango"),"Chikoo":("Manilkara zapota","sapodilla fruit cut"),
"Guava":("Guava","guava fruit cut"),"Custard apple":("Sugar-apple","custard apple fruit"),"Orange":("Orange (fruit)","oranges"),"Watermelon":("Watermelon","watermelon slices"),
"Muskmelon":("Muskmelon","muskmelon cut"),"Pear":("Pear","pears"),"Avocado":("Avocado","avocado halved"),"Dates":("Date palm","dates fruit")}
Q=dict(OLD)
for r in rows(): Q[r["name"]]=(r["wiki"],r["name"]+" food")
