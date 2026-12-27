"""Why each food is offered at its age. Every food gets one of these, shown on its page.

ICMR: named in ICMR-NIN Dietary Guidelines for Indians 2024, infant feeding pages 27 to 36.
NHS:  named on the NHS "what to feed your baby" pages (from around 6 months).
"""
def words(text): return [n.strip() for n in text.split(",")]

ICMR = set(words("""Ragi porridge, Rice and moong dal khichdi, Rice, Poha, Wheat, Bajra, Maize, Jowar, Suji, Daliya,
Toor dal, Moong dal, Urad dal, Chana dal, Masoor dal, Black-eyed peas, Rajma, Chickpeas, Green peas,
Spinach, Amaranth leaves, Fenugreek leaves, Mint, Colocasia leaves, Malabar spinach, Bottle gourd, Ridge gourd,
Ivy gourd, Carrot, Tomato, Potato, Pumpkin, Peanut, Almond, Cashew, Walnut, Pistachio, Coconut, Sesame,
Egg, Fish, Chicken, Mutton, Apple, Chikoo, Watermelon, Banana, Orange, Papaya, Mango, Curd, Ghee, Cow's milk,
Vegetable khichdi"""))

NHS = set(words("""Carrot, Sweet potato, Broccoli, Cauliflower, Cabbage, Green beans, Spinach, Zucchini, Capsicum,
Green peas, Dry peas, Broad beans, Potato, Apple, Banana, Blueberry, Kiwi, Mango, Muskmelon, Watermelon, Orange,
Papaya, Peach, Pear, Pineapple, Plum, Strawberry, Avocado, Rice, Oats, Maize, Quinoa, Chapati, Bread, Pasta,
Egg, Fish, Chicken, Mutton, Toor dal, Moong dal, Urad dal, Chana dal, Masoor dal, Chickpeas, Rajma,
Black-eyed peas, Tofu (soya), Curd, Cheese, Cow's milk"""))

FAMILY = {n: family for family, names in {
    "millets": "Foxtail millet, Little millet, Kodo millet, Barnyard millet",
    "pulses and beans": "Horse gram, Moth bean, Field beans, Cluster beans",
    "nuts and oilseeds": "Flaxseed, Pumpkin seeds, Chia seeds",
    "green leafy vegetables": "Drumstick leaves, Coriander leaves",
    "fish": "Salmon, Sardine, Rohu, Catla, Prawns",
    "milk foods": "Paneer, Buttermilk",
    "wheat, barley and other cereals": "Barley, Vermicelli",
}.items() for n in words(names)}

# Cooked dishes built from foods named above.
MADE = set(words("Curd rice, Dal rice, Upma, Pongal, Uttapam, Idiyappam, Soft paratha, Sattu, Idli, Dosa, Red rice, Tender coconut flesh"))

LATER = ("No health body we checked names this food for babies, so we hold it until 1 year, "
         "when ICMR-NIN says children can start family food.")

# Never earlier than this, whatever else applies.
FLOOR = {n: (8, "ICMR-NIN advises egg, fish and meat from 8 months. The NHS says they can start from around 6 months; we use the later age.")
         for n in words("Egg, Fish, Chicken, Mutton, Salmon, Sardine, Rohu, Catla, Prawns")}
FLOOR.update({n: (8, "A cooked dish with several ingredients and a firmer texture, so we suggest it from 8 months.")
              for n in words("Idli, Dosa, Vermicelli")})
FLOOR.update({n: (12, "The Indian Academy of Pediatrics advises holding this back while starting solids, so we wait until 1 year. The NHS allows it from 6 months.")
              for n in words("Bread, Cheese")})

def backing(name, months):
    """(age in months, short label, explanation) for one food."""
    by = [body for body, names in (("ICMR-NIN (India)", ICMR), ("the NHS (UK)", NHS)) if name in names]
    if by:
        label, why = "Named by a health body", "Named in infant feeding advice from " + " and ".join(by) + "."
    elif name in FAMILY:
        label, why = "Its food family is named", f"ICMR-NIN or NHS advice names {FAMILY[name]}, though not this one by name."
    elif name in MADE:
        label, why = "Made from named foods", "Made from foods that ICMR-NIN or the NHS name for babies."
    else:
        return max(months, 12), "Family food from 1 year", LATER
    floor, reason = FLOOR.get(name, (0, ""))
    return max(months, floor), label, f"{why} {reason}".strip()
