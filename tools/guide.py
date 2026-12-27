# "Is this normal?" topics (from, to in months) and the age each mistake applies to.
def T(title,emoji,lo,hi,points,doctor): return dict(title=title,emoji=emoji,min=lo,max=hi,points=points,doctor=doctor)
GUIDE=[
T("Is my baby getting enough milk?","🍼",0,5,["Feeds 8 to 12 times a day in the early weeks","By about day 5, several wet nappies a day, around 6 or more","Gaining weight after the first two weeks","Seems settled after most feeds"],"Very few wet nappies, very sleepy and hard to wake for feeds, or not gaining weight."),
T("Nappies and poo","🧷",0,11,["The first poos are dark and sticky. This changes to yellow or brown within a few days","Breastfed poo is often soft, runny and yellow. It can happen after every feed or only every few days","Colour changes again when solid food starts"],"White or very pale grey poo, blood, black poo after the first few days, or watery poo many times a day."),
T("Safe sleep","🌙",0,11,["Always on the back, for naps and nights","A firm, flat mattress with no pillow, duvet, bumper or soft toys","Same room as you for the first 6 months","No smoke around your baby. Not too hot","Never sleep with your baby on a sofa or chair"],"Breathing that is hard, pauses for long, or lips that turn blue or grey. Go to a hospital at once."),
T("Fever","🌡️",0,36,["38°C or higher is a fever. Use a digital thermometer under the arm","Offer plenty of feeds and drinks. Do not wrap up too warmly","Ask a doctor or pharmacist before any medicine, and follow the dose for your child's age"],"38°C or higher under 3 months, or 39°C or higher at 3 to 6 months: visit a doctor now. Also for a fit, a rash that does not fade, or a very floppy child."),
T("Teething","🦷",3,30,["First teeth often show around 6 months, but earlier or later is fine","Drooling and chewing are common","A clean cool teething ring can help","Brush new teeth twice a day with a smear of fluoride toothpaste"],"Teething does not cause high fever or diarrhoea. Get those checked."),
T("Spitting up","💧",0,11,["Bringing up a little milk is very common","Hold upright for a while after feeds","It usually gets better as your baby starts to sit"],"Forceful vomiting, green or bloody vomit, poor weight gain or clear distress with feeds."),
T("Yellow skin in a newborn","🌼",0,0,["Mild jaundice is common in the first two weeks","Feeding often helps it clear"],"Yellow in the first 24 hours, spreading or deep yellow, a sleepy baby who will not feed, or still yellow after 2 weeks."),
T("Gagging or choking?","🥄",5,14,["Gagging is loud, with coughing and a red face. It is how babies learn to manage food","Choking is often quiet: no cough, no cry, no breath","Stay calm while your child can cough"],"Cannot breathe, cry or cough: start choking first aid and have someone get an ambulance."),
T("Fussy eating","🥦",9,36,["Refusing new food is normal around the second year","Offer it again another day with no pressure","Eat the same food together","Appetite goes up and down with growth"],"Weight loss, very few foods accepted, or gagging and distress at most meals."),
T("Tantrums","🌧️",12,36,["Big feelings come before the words for them","Stay close and calm. Keep your child safe","Name the feeling, then move on","Simple routines and two choices help"],"Tantrums with breath holding and fainting, self-injury, or loss of skills your child had."),
T("Looking after you","💛",0,12,["Tiredness and tears in the first week or two are common","Sleep when you can. Say yes to help","Eat and drink regularly"],"Low mood or worry lasting more than two weeks, or any thought of harming yourself or your baby: tell a doctor today."),
]
# months each mistake applies to, in the order of the list
AGES={"Starting solids before 6 months":(0,5),"Giving water before 6 months":(0,5),"Honey before 12 months":(0,11),"Adding salt, sugar or jaggery":(5,23),
"Only thin foods such as dal water":(5,11),"Staying on smooth purees too long":(7,12),"Delaying egg and peanut":(5,11),"Giving up after one refusal":(6,36),
"Forcing one more spoon":(6,36),"Phone or TV to get food in":(6,36),"Juice instead of fruit":(5,36),"Cereal in the feeding bottle":(0,11),"Whole nuts or whole grapes":(6,36),
"Feeding while lying down or moving":(5,36),"Keeping half-eaten food for later":(5,36),"Comparing with other children":(0,36),"Cow's milk as a drink before 12 months":(3,11)}
NEW=[
(0,11,"Putting baby to sleep on the tummy","It raises the risk of sudden infant death.","Always put your baby down on the back."),
(0,11,"Propping up the bottle","Milk can flow too fast and cause choking.","Hold your baby and the bottle, and watch."),
(0,5,"Watching the clock instead of the baby","Newborns need feeding when they are hungry, not on a timetable.","Feed at early signs: rooting and sucking hands."),
]
