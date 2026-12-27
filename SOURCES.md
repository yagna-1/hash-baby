# Where the information comes from

Little Days is general guidance for parents. It is not medical advice, it has not been reviewed by a paediatrician, and none of the organisations below endorse it.

## The age of each food
Every food page says why it starts at that age:

- **Named by a health body:** ICMR-NIN Dietary Guidelines for Indians 2024, pages 27 to 36 (https://nin.res.in/dietaryguidelines/pdfjs/locale/DGI_2024.pdf), or the NHS [what to feed your baby](https://www.nhs.uk/best-start-in-life/baby/weaning/what-to-feed-your-baby/from-around-6-months/) pages name it.
- **Its food family is named:** for example millets or pulses.
- **Made from named foods:** cooked dishes.
- **Family food from 1 year:** we found no body naming it for babies, so it waits until the age ICMR-NIN gives for family food.

Where advice differs we take the later age: egg, fish and meat from 8 months (ICMR-NIN page 27; its sample diets and the NHS say 6), and bread and cheese from 1 year (Indian Academy of Pediatrics, seen as search excerpts only). The sorting is in [tools/backing.py](tools/backing.py). No doctor has reviewed it.

## Food and safety
- [WHO guideline on complementary feeding, 6 to 23 months](https://www.who.int/publications/i/item/9789240081864)
- [NHS: foods to avoid](https://www.nhs.uk/baby/weaning-and-feeding/foods-to-avoid-giving-babies-and-young-children/)
- [NHS: food allergies](https://www.nhs.uk/baby/weaning-and-feeding/food-allergies-in-babies-and-young-children/)
- [NHS: how to stop a child from choking](https://www.nhs.uk/baby/first-aid-and-safety/first-aid/how-to-stop-a-child-from-choking/)
- [CDC: choking hazards](https://www.cdc.gov/infant-toddler-nutrition/foods-and-drinks/choking-hazards.html)

The preparation text applies these rules to each food. It is our own wording.

## Vitamins and minerals
The notes under each food are general summaries of what the food is known for. Where a food appears in the
[Indian Food Composition Tables 2017 (ICMR-NIN)](https://www.nin.res.in/), we compared the iron, calcium, vitamin C,
protein and fibre labels against it (read through the [@ifct2017/compositions](https://www.npmjs.com/package/@ifct2017/compositions) package).
Other nutrients, and foods missing from the tables, were not checked this way. A label does not mean a serving meets a child's daily need.

## Play and milestones
- [CDC: Learn the Signs. Act Early.](https://www.cdc.gov/act-early/) milestone checklists and activity tips
- [WHO guidelines on activity, screen time and sleep under 5](https://www.who.int/publications/i/item/9789241550536)

## Newborn days and crying
- [NHS: soothing a crying baby](https://www.nhs.uk/conditions/baby/caring-for-a-newborn/soothing-a-crying-baby/)
- [NHS: colic](https://www.nhs.uk/conditions/colic/)
- [Lockhart-Bouron et al., Communications Psychology 2023](https://www.nature.com/articles/s44271-023-00022-z): cries did not reliably reveal their cause, so the app does not claim to decode them.

The first-days notes (skin to skin, early breastfeeding, safe sleep, cord care) follow common WHO and NHS newborn advice.

## "Is this normal?"
- [NHS: when to get urgent medical help for a baby or child](https://www.nhs.uk/baby/health/is-your-baby-or-toddler-seriously-ill/)
- [NHS: fever in children](https://www.nhs.uk/conditions/fever-in-children/)

The other topics (feeding, nappies, sleep, teething, jaundice, fussy eating, tantrums, parent wellbeing) are common NHS-style advice in our own words. They were not checked line by line against a source page.

## Photos and font
Photos are from Wikimedia Commons under open licences; each one is credited in [PHOTO_CREDITS.md](PHOTO_CREDITS.md) and inside the app.
Some are cropped and resized. The font is Nunito (SIL Open Font Licence).

Found something wrong? Please open an issue.
