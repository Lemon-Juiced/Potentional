# Potentional
***Wacky potions, potion mixing, and the dangers of Toxicity for Minecraft 26.3+***

Potentional adds a bunch of new, wacky potion effects, plus a new system for mixing potions together. Be careful, though: the more you mix, the more dangerous it gets.

## Features

### Wacky Potion Effects
- **Anchor** - You sink in water like a stone and can't swim up. Anchor II sinks twice as fast
- **Boom** - Hitting the ground sets off an explosion as big as the fall damage you took. It never hurts you, and Boom I doesn't break blocks, but Boom II does
- **Dramatic** - Taking a big enough hit announces your death to the whole server... (not really). Higher levels need less damage to set it off
- **Giant** - Grow bigger (1.5x, then 2x at level II)
- **Goop** - Bounce when you land (sneak to stop), slide around with no traction and leave a slime trail behind you that dries up after a few seconds. Goop is infectious: anyone who steps in your trail gets gooped too and you'll hear about it (but you can't goop yourself)
- **Incorporeal** - Walk straight through walls, but not through floors or ceilings. Watch out: if there's a hole hidden inside a wall, you'll fall in. Short, and only one level
- **Inverted** - Your controls are reversed
- **Pogo** - You can't stop jumping. Pogo II bounces higher
- **Quake** - Your field of view jumps to Quake Pro (110). Quake II cranks it to an absurd 170
- **Silly** - Everything you say in chat gets a ridiculous suffix. Rumor has it Silly II is a little... uwu
- **Sneezy** - You sneeze at random, knocking yourself back and blowing away anyone in front of you. Sneezy II sneezes more often and harder
- **Spinny** - You can't stop spinning, and your mouse can't turn you. Spinny II is absurd
- **Tiny** - Shrink down (0.6x, then 0.36x at level II)
- **Topsy Turvy** - Your screen flips upside down. At Topsy Turvy II everyone else sees you upside down too
- **Wobble** - The world wobbles like it's made of jelly. Wobble II wobbles harder
- **Zoomies** - Sprint incredibly fast while burning through hunger; you can't stand still for long

### Magic Beans
- 16 varieties of Magic Bean, one for every chat color
- Find bean pods growing on tree trunks in forests, then plant them on any log like cocoa beans
- Each world secretly ties bean varieties to potion effects, so you'll have to discover them yourself
- Every bean holds a different effect, and which is which changes from world to world

### Beanalyzer
- Use it on a bean pod, or with a Magic Bean in your other hand, to reveal the bean's effect
- Beans you've analyzed show their effect in their tooltip
- Don't bother trying it on a Cocoa Bean

### Potions
- Brew an Awkward Potion with a Magic Bean to make that bean's potion (inert beans won't brew)
- Just like vanilla: redstone makes it last longer, glowstone makes it stronger (but not both), gunpowder makes it splash and dragon's breath makes it linger
- All of them have their own creative tab

### Suspicious Potato
- Craft any potion with a potato to hide the potion inside it (you get the glass bottle back)
- It's called Potato, looks exactly like one and doesn't say what's inside, but whoever eats it gets every effect the potion had, multi-effect potions included
- Players in creative mode can see what's hidden inside
- Eating one counts as drinking the potion for Toxicity

### Potion Mixing
- Craft a **Potion Mixer**: copper ingots around a brewing stand, with glass on top
- Put two potions in and, a few seconds later, two potions come out with both of their effects. It costs nothing to run
- A potion can hold up to 3 effects. Mixing has to add a new effect, and if both potions share one, the stronger version is kept (so you can't make a potion that's both longer and stronger)
- Both potions have to be the same kind: drinkable, splash or lingering
- Works with vanilla potions too, and hoppers can feed it from the top and sides and empty it from the bottom
- JEI shows example mixes

### Toxicity
- Drinking a potion raises a hidden Toxicity meter (splash and lingering potions don't count)
- Each effect adds level x (1 + whole minutes / 4) points, at 5% per point, so every effect counts but duration only matters a little
- Mixing is the risky part: every effect past the first in the same potion adds another 5%
- It slowly drains by 5% every 2 minutes

| Potion | Toxicity |
|---|---|
| Normal (3:00) | 5% |
| Long (8:00) | 15% |
| Strong, level II (1:30) | 10% |
| Short or instant (e.g. Healing) | 5% per level |
| 2 normal potions mixed | 15% |
| 3 long potions mixed | 55% |
| 5 long potions mixed | 95% |
| 6 long potions mixed | Death |

- Reach 100% Toxicity and it kills you; dying resets it
- **Emerald Apple** - A Golden Apple that also clears all your Toxicity
- **Copper Apple** - Removes 5% Toxicity

### Breathalyzer
- Use it to check your current Toxicity level as a percentage from 0% to 100%

| Toxicity | Reading |
|---|---|
| 0% to 50% | Green: you're good |
| Above 50% to 75% | Yellow: take it easy |
| Above 75% to 90% | Orange: you should really stop |
| Above 90% | Red: you're in the danger zone! |


