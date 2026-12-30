# Chapter 8 · How does a message cross the ocean?

*The school ride project · 30 December 2026*  
[← Chapter 7 · How does a message leave our provider’s network?](../2026-12-29/README.md)

The yellow van in the picture had wheels bigger than its doors. Aanya wanted to ask the children who drew it what colour their school gate was.

“They're in Sri Lanka,” Kabir said, pointing to the map. “We can’t just run a cable across the railway tracks this time.”

Meera drew a tower on each shore. “Maybe the Wi-Fi jumps over the sea?”

“Try the distance on your map,” said Nisha. “Our little home Wi-Fi box barely reaches the stairs.”

A radio link can carry data, but an ordinary home Wi-Fi signal cannot cover such distances. Long-distance radio and satellites can connect some places, too. For their imaginary route, the children would follow a cable.

## A very long piece of glass

Kabir drew a line from a building near the Indian coast to another on the far shore.

“This building is a **cable landing station**,” explained Nisha. “It joins equipment connected to networks on land to a cable that crosses the water.”

They already knew how glass fibre carries patterns of light. They wondered whether they could put the same thin fibre into the sea.

Aanya fetched a drinking straw. “Let’s pretend that the straw holds the glass. The sea will never touch it.”

“Not enough,” said Meera. “What about waves, rocks and fishing boats?”

A cable has more than just glass inside. The fibres are protected by several layers of material that keep water out and help the cable withstand pulling and pressure. Near busy shores, cables often need more protection and may be buried in the seabed. Far out in deep water they can rest on the seabed. Special ships lay them along planned routes.

Their straw was a model, not a real cable. They did not need water or electricity to play.

## Why the light needs help

“Now we have a cable,” Kabir said. “Turn the light on at our end and wait for it in Sri Lanka.”

Nisha shook her head. Even very clear glass absorbs and scatters a little of the light. Far enough along, the pattern becomes too weak for the equipment to read reliably.

On many long ocean cables, machines called **repeaters** sit at intervals along the cable. Many contain an **optical amplifier** — something that makes a weak light signal stronger without first turning it into an ordinary electrical message. The light carries the data; the amplifier helps it travel farther. It cannot restore a completely lost signal.

“Who changes their batteries?” asked Aanya.

“Nobody has to swim down there with batteries. The landing stations supply electrical power through a conductor inside the cable. The glass fibres carry the information; that metal conductor supplies energy to the equipment.”

```text
 India                                      Sri Lanka
 land network                               land network
      |                                          ^
      v                                          |
 [landing station]                          [landing station]
      |                                          ^
      +====== fibre =====[repeater]===== fibre ==+
             light bits    boosts light
             electrical conductor supplies power
 ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~  sea surface
          protected cable on the seabed
```

Aanya followed the whole route on the map. A router in her provider's network sends the request toward the landing station. Equipment there puts the data onto the light in the ocean cable. The repeaters strengthen that signal. The receiving station reads the data and sends it onward through networks on land.

The reply travels back through connected networks. It might use the same cable, or a different route if those networks choose one.

## Try this on paper

Meera drew three arrows labelled with a light strength of 9, 6 and 3. She decided that her pretend receiver needed at least 4 units to understand the signal.

Can it read the last arrow? Where would you add a box that increases strength before the signal gets too weak?

<details>
<summary>Check your prediction</summary>

The last arrow is too weak in the game. Place a booster at the point labelled 6, before the next long stretch. Real engineers measure the loss along the cable and design the amplifiers, spacing and equipment accordingly. The numbers are made up for the game; the real signals are much more complicated.

</details>

“What if a cable is broken?” Meera asked.

“Then the light cannot travel through that break. A cable repair ship may be needed. If other connected routes exist and the routers choose them, messages can go around the damaged link instead. But the alternate route may be longer or crowded.”

Kabir drew two separate lines across the sea. Two routes meant more equipment and cost, but a single break might no longer stop their conversation.

**What they discovered**  
An ocean does not end the internet. Networks on either side can be joined by protected fibre cables, and long links often use powered amplifiers to keep the light readable.

A reply finally appeared: *Our gate is green!*

“Great,” said Aanya. “But which computer stored the yellow van picture? Does somebody leave a laptop running at the school all night?”

**Next chapter · Where do the computers that serve the internet live?**

*For curious adults:* [ITU-T design guidelines for optical fibre submarine cable systems (2024)](https://www.itu.int/epublications/publication/itu-t-g-suppl-41-2024-07-design-guidelines-for-optical-fibre-submarine-cable-systems).
