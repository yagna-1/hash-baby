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

# Found by searching under other names (aubergine, winter melon, taro, plantain and so on).
# name: (age in months, explanation). Where a source gives no exact age we use 8 months.
OTHER = {
    "Beetroot": (6, "The US CDC names beets among foods for babies from around 6 months."),
    "Ash gourd": (6, "Hong Kong's Department of Health names it, as winter melon, among first foods at about 6 months."),
    "Brinjal": (7, "Singapore's health ministry portal, HealthHub, names it in its ideas for 7 month olds."),
    "Cucumber": (9, "Named by NHS Scotland from 9 to 12 months. The Michigan health department allows it from 6 months; we use the later age."),
    "Colocasia": (8, "Hong Kong's Department of Health names it, as taro, for finger food between 6 and 24 months. We suggest it from 8 months."),
    "Yam": (8, "NHS Scotland's weaning guide names it among starchy foods. We suggest it from 8 months."),
    "Raw banana": (8, "NHS Scotland's weaning guide names it, as plantain, among starchy foods. We suggest it from 8 months."),
    "Dates": (8, "An NHS Grampian weaning booklet purees dates as a first taste. They are sticky and very sweet, so we suggest them from 8 months."),
    "Guava": (11, "Singapore's health ministry portal, HealthHub, names it in its ideas for 11 month olds."),
    "Grapes": (12, "Singapore's HealthHub names grapes, cut and with seeds removed. Whole grapes are a serious choking risk, so we wait until 1 year."),
    "Okra": (12, "US dietary guidance names it in its list for 12 months to 2 years."),
    "Orange": (8, "Named by ICMR-NIN and the NHS from around 6 months. Singapore's HealthHub finds citrus too acidic at 7 months, so we use the later age."),
    "Sweet lime": (8, "A citrus like orange, which ICMR-NIN and the NHS name. Singapore's HealthHub finds citrus too acidic at 7 months, so we wait until 8."),
    "Crab": (8, "The NHS names shellfish from around 6 months. We use 8 months, as for fish. It is a common allergen."),
}
FAMILY_ONLY = {"Sweet lime", "Crab"}

# Mentioned by a health body, but not as a food for babies.
MENTIONED = {
    "Radish": "ICMR-NIN recommends it for the general diet, but gives no age for babies, so we hold it until 1 year.",
    "Knol khol": "ICMR-NIN recommends it for the general diet, but gives no age for babies, so we hold it until 1 year.",
    "Raisins": "We found it named as a choking risk, not as a baby food, so we hold it until 1 year. Always soak and chop.",
}

# Never earlier than this, whatever else applies.
FLOOR = {n: (8, "ICMR-NIN advises egg, fish and meat from 8 months. The NHS says they can start from around 6 months; we use the later age.")
         for n in words("Egg, Fish, Chicken, Mutton, Salmon, Sardine, Rohu, Catla, Prawns")}
FLOOR.update({n: (8, "A cooked dish with several ingredients and a firmer texture, so we suggest it from 8 months.")
              for n in words("Idli, Dosa, Vermicelli")})
FLOOR.update({n: (12, "The Indian Academy of Pediatrics advises holding this back while starting solids, so we wait until 1 year. The NHS allows it from 6 months.")
              for n in words("Bread, Cheese")})

def backing(name, months):
    """(age in months, short label, explanation) for one food."""
    if name in OTHER:
        age, why = OTHER[name]
        return age, "Its food family is named" if name in FAMILY_ONLY else "Named by a health body", why
    by = [body for body, names in (("ICMR-NIN (India)", ICMR), ("the NHS (UK)", NHS)) if name in names]
    if by:
        label, why = "Named by a health body", "Named in infant feeding advice from " + " and ".join(by) + "."
    elif name in FAMILY:
        label, why = "Its food family is named", f"ICMR-NIN or NHS advice names {FAMILY[name]}, though not this one by name."
    elif name in MADE:
        label, why = "Made from named foods", "Made from foods that ICMR-NIN or the NHS name for babies."
    else:
        return max(months, 12), "Family food from 1 year", MENTIONED.get(name, LATER)
    floor, reason = FLOOR.get(name, (0, ""))
    return max(months, floor), label, f"{why} {reason}".strip()
